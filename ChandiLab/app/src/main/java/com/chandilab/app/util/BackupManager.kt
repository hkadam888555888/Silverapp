package com.chandilab.app.util

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.chandilab.app.data.db.ChandiLabDatabase
import com.chandilab.app.data.db.CustomerEntity
import com.chandilab.app.data.db.DaybookEntity
import com.chandilab.app.data.db.ExpenseEntity
import com.chandilab.app.data.db.SampleEntity
import com.chandilab.app.data.db.SampleImageEntity
import com.chandilab.app.data.db.SavedViewEntity
import com.chandilab.app.data.prefs.SettingsStore
import com.chandilab.app.domain.AppSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class BackupManager(
    private val context: Context,
    private val db: ChandiLabDatabase,
    private val settingsStore: SettingsStore,
    private val imageStorage: ImageStorageManager
) {
    suspend fun exportBackupToUri(targetUri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val customers = db.customerDao().getAll()
            val samples = db.sampleDao().getAll()
            val images = db.sampleImageDao().getAll()
            val expenses = db.expenseDao().getAll()
            val daybooks = db.daybookDao().getAll()
            val savedViews = db.savedViewDao().getAll()
            val settings = settingsStore.getSnapshot()

            val dbJson = JSONObject().apply {
                put("version", 1); put("exportedAt", System.currentTimeMillis())
                put("customers", JSONArray().apply {
                    customers.forEach { put(JSONObject().apply { put("id", it.id); put("name", it.name); put("phone", it.phone); put("village", it.village); put("notes", it.notes); put("createdAt", it.createdAt) }) }
                })
                put("samples", JSONArray().apply {
                    samples.forEach {
                        put(JSONObject().apply {
                            put("id", it.id); put("reportNo", it.reportNo); put("customerId", it.customerId)
                            put("ornamentType", it.ornamentType); put("description", it.description); put("pieces", it.pieces)
                            put("grossWeightG", it.grossWeightG); put("sampleTakenG", it.sampleTakenG); put("keptByLabG", it.keptByLabG)
                            put("testMode", it.testMode); put("beforeTestWeightG", it.beforeTestWeightG); put("afterTestPureSilverG", it.afterTestPureSilverG)
                            put("purityPercent", it.purityPercent); put("fineSilverG", it.fineSilverG)
                            put("testingFee", it.testingFee); put("amountPaid", it.amountPaid); put("paymentMode", it.paymentMode)
                            put("testedBy", it.testedBy); put("notes", it.notes); put("createdAt", it.createdAt)
                            put("sikaaValue", it.sikaaValue); put("chemicalReading", it.chemicalReading)
                            put("certificateRequested", it.certificateRequested)
                            put("touchAdjustment", it.touchAdjustment)
                            if (it.certificateNo != null) put("certificateNo", it.certificateNo)
                        })
                    }
                })
                put("images", JSONArray().apply {
                    images.forEach { put(JSONObject().apply { put("id", it.id); put("sampleId", it.sampleId); put("fileName", File(it.filePath).name); put("caption", it.caption); put("isCover", it.isCover); put("createdAt", it.createdAt); put("isCertificate", it.isCertificate) }) }
                })
                put("expenses", JSONArray().apply {
                    expenses.forEach { put(JSONObject().apply { put("id", it.id); put("category", it.category); put("amount", it.amount); put("note", it.note); put("dateMillis", it.dateMillis) }) }
                })
                put("daybooks", JSONArray().apply {
                    daybooks.forEach { put(JSONObject().apply { put("dateKey", it.dateKey); put("openingCash", it.openingCash); if (it.closingCash != null) put("closingCash", it.closingCash); put("note", it.note); put("isClosed", it.isClosed) }) }
                })
                put("savedViews", JSONArray().apply {
                    savedViews.forEach {
                        put(JSONObject().apply {
                            put("id", it.id); put("name", it.name); put("query", it.query)
                            if (it.customerId != null) put("customerId", it.customerId)
                            if (it.ornamentType != null) put("ornamentType", it.ornamentType)
                            if (it.dateStartMillis != null) put("dateStartMillis", it.dateStartMillis)
                            if (it.dateEndMillis != null) put("dateEndMillis", it.dateEndMillis)
                            if (it.purityBand != null) put("purityBand", it.purityBand)
                            if (it.paymentStatus != null) put("paymentStatus", it.paymentStatus)
                            put("sortOption", it.sortOption)
                        })
                    }
                })
            }

            val settingsJson = JSONObject().apply {
                put("labName", settings.labName); put("ownerName", settings.ownerName)
                put("phone", settings.phone); put("address", settings.address)
                put("logoFileName", settings.logoPath.takeIf { it.isNotBlank() }?.let { File(it).name } ?: "")
                put("defaultSikaa", settings.defaultSikaa)
                put("defaultKeptTestOnlyG", settings.defaultKeptTestOnlyG)
                put("defaultKeptWithCertG", settings.defaultKeptWithCertG)
                put("defaultTestingFee", settings.defaultTestingFee); put("defaultSampleWeightG", settings.defaultSampleWeightG)
                put("silverRatePerGram", settings.silverRatePerGram); put("silverRateUpdatedAt", settings.silverRateUpdatedAt)
                put("monthlySampleTarget", settings.monthlySampleTarget); put("monthlyRevenueTarget", settings.monthlyRevenueTarget)
                put("isDarkTheme", settings.isDarkTheme); put("pinEnabled", settings.pinEnabled)
                put("pinHash", settings.pinHash); put("pinSalt", settings.pinSalt)
                put("nextCertificateNo", settings.nextCertificateNo)
            }

            var photoCount = 0
            val out = context.contentResolver.openOutputStream(targetUri) ?: error("Could not open backup destination")
            ZipOutputStream(out).use { zip ->
                zip.putNextEntry(ZipEntry("database.json")); zip.write(dbJson.toString().toByteArray(Charsets.UTF_8)); zip.closeEntry()
                zip.putNextEntry(ZipEntry("settings.json")); zip.write(settingsJson.toString().toByteArray(Charsets.UTF_8)); zip.closeEntry()
                images.forEach { img ->
                    val file = File(img.filePath)
                    if (file.exists()) {
                        zip.putNextEntry(ZipEntry("images/${file.name}"))
                        FileInputStream(file).use { it.copyTo(zip) }
                        zip.closeEntry(); photoCount++
                    }
                }
                if (settings.logoPath.isNotBlank()) {
                    val logoFile = File(settings.logoPath)
                    if (logoFile.exists()) {
                        zip.putNextEntry(ZipEntry("logo/${logoFile.name}"))
                        FileInputStream(logoFile).use { it.copyTo(zip) }
                        zip.closeEntry()
                    }
                }
            }
            photoCount
        }
    }

    suspend fun restoreBackupFromUri(sourceUri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val input = context.contentResolver.openInputStream(sourceUri) ?: error("Could not read backup file")
            var dbText: String? = null
            var settingsText: String? = null
            val targetImgDir = imageStorage.imagesDir.canonicalFile
            val targetLogoDir = imageStorage.assetsDir.canonicalFile
            targetImgDir.listFiles()?.forEach { it.delete() }

            ZipInputStream(input).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    val name = entry.name
                    when {
                        name == "database.json" -> dbText = zip.readBytes().toString(Charsets.UTF_8)
                        name == "settings.json" -> settingsText = zip.readBytes().toString(Charsets.UTF_8)
                        name.startsWith("images/") && !entry.isDirectory -> {
                            val dest = File(targetImgDir, File(name).name).canonicalFile
                            if (dest.path.startsWith(targetImgDir.path)) FileOutputStream(dest).use { zip.copyTo(it) }
                        }
                        name.startsWith("logo/") && !entry.isDirectory -> {
                            val dest = File(targetLogoDir, File(name).name).canonicalFile
                            if (dest.path.startsWith(targetLogoDir.path)) FileOutputStream(dest).use { zip.copyTo(it) }
                        }
                    }
                    zip.closeEntry(); entry = zip.nextEntry
                }
            }

            val root = JSONObject(dbText ?: error("Backup missing database.json"))
            val customers = mutableListOf<CustomerEntity>()
            root.optJSONArray("customers")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    customers.add(CustomerEntity(o.getLong("id"), o.getString("name"), o.optString("phone"), o.optString("village"), o.optString("notes"), o.optLong("createdAt")))
                }
            }
            val samples = mutableListOf<SampleEntity>()
            root.optJSONArray("samples")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    samples.add(
                        SampleEntity(
                            id = o.getLong("id"),
                            reportNo = o.getString("reportNo"),
                            customerId = o.getLong("customerId"),
                            ornamentType = o.getString("ornamentType"),
                            description = o.optString("description"),
                            pieces = o.optInt("pieces", 1),
                            grossWeightG = o.getDouble("grossWeightG"),
                            sampleTakenG = o.getDouble("sampleTakenG"),
                            keptByLabG = o.getDouble("keptByLabG"),
                            testMode = o.getString("testMode"),
                            beforeTestWeightG = o.optDouble("beforeTestWeightG", 0.0),
                            afterTestPureSilverG = o.optDouble("afterTestPureSilverG", 0.0),
                            purityPercent = o.getDouble("purityPercent"),
                            fineSilverG = o.getDouble("fineSilverG"),
                            testingFee = o.getDouble("testingFee"),
                            amountPaid = o.getDouble("amountPaid"),
                            paymentMode = o.getString("paymentMode"),
                            testedBy = o.optString("testedBy"),
                            notes = o.optString("notes"),
                            createdAt = o.optLong("createdAt"),
                            sikaaValue = o.optDouble("sikaaValue", 100.0),
                            chemicalReading = o.optDouble("chemicalReading", 0.0),
                            certificateRequested = o.optBoolean("certificateRequested", false),
                            touchAdjustment = o.optDouble("touchAdjustment", 0.0),
                            certificateNo = if (o.has("certificateNo") && !o.isNull("certificateNo")) {
                                o.getInt("certificateNo").takeIf { n -> n in 1000..9999 }
                            } else null
                        )
                    )
                }
            }
            val images = mutableListOf<SampleImageEntity>()
            root.optJSONArray("images")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val safeImgName = File(o.getString("fileName")).name
                    images.add(SampleImageEntity(o.getLong("id"), o.getLong("sampleId"), File(targetImgDir, safeImgName).absolutePath, o.optString("caption"), o.optBoolean("isCover"), o.optLong("createdAt"), o.optBoolean("isCertificate", false)))
                }
            }
            val expenses = mutableListOf<ExpenseEntity>()
            root.optJSONArray("expenses")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    expenses.add(ExpenseEntity(o.getLong("id"), o.getString("category"), o.getDouble("amount"), o.optString("note"), o.optLong("dateMillis")))
                }
            }
            val daybooks = mutableListOf<DaybookEntity>()
            root.optJSONArray("daybooks")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    daybooks.add(DaybookEntity(o.getString("dateKey"), o.optDouble("openingCash"), if (o.has("closingCash")) o.getDouble("closingCash") else null, o.optString("note"), o.optBoolean("isClosed")))
                }
            }
            val savedViews = mutableListOf<SavedViewEntity>()
            root.optJSONArray("savedViews")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    savedViews.add(
                        SavedViewEntity(
                            o.getLong("id"), o.getString("name"), o.optString("query"),
                            if (o.has("customerId")) o.getLong("customerId") else null,
                            if (o.has("ornamentType")) o.getString("ornamentType") else null,
                            if (o.has("dateStartMillis")) o.getLong("dateStartMillis") else null,
                            if (o.has("dateEndMillis")) o.getLong("dateEndMillis") else null,
                            if (o.has("purityBand")) o.getString("purityBand") else null,
                            if (o.has("paymentStatus")) o.getString("paymentStatus") else null,
                            o.optString("sortOption", "NEWEST")
                        )
                    )
                }
            }

            db.withTransaction {
                db.sampleImageDao().deleteAll(); db.sampleDao().deleteAll(); db.customerDao().deleteAll()
                db.expenseDao().deleteAll(); db.daybookDao().deleteAll(); db.savedViewDao().deleteAll()
                db.customerDao().insertAll(customers); db.sampleDao().insertAll(samples)
                db.sampleImageDao().insertAll(images); db.expenseDao().insertAll(expenses)
                db.daybookDao().insertAll(daybooks); db.savedViewDao().insertAll(savedViews)
            }

            settingsText?.let { txt ->
                val s = JSONObject(txt)
                val logoName = s.optString("logoFileName", "")
                val safeLogoName = if (logoName.isNotBlank()) File(logoName).name else ""
                val logoPath = if (safeLogoName.isNotBlank()) File(targetLogoDir, safeLogoName).absolutePath else ""
                settingsStore.restoreAll(
                    AppSettings(
                        labName = s.optString("labName", "ChandiLab Silver Testing"),
                        ownerName = s.optString("ownerName", "Lab Owner"),
                        phone = s.optString("phone"), address = s.optString("address"), logoPath = logoPath,
                        defaultSikaa = s.optDouble("defaultSikaa", 100.0),
                        defaultKeptTestOnlyG = s.optDouble("defaultKeptTestOnlyG", 2.5),
                        defaultKeptWithCertG = s.optDouble("defaultKeptWithCertG", 4.5),
                        defaultTestingFee = s.optDouble("defaultTestingFee", 0.0),
                        defaultSampleWeightG = s.optDouble("defaultSampleWeightG", 1.0),
                        silverRatePerGram = s.optDouble("silverRatePerGram", 98.5),
                        silverRateUpdatedAt = s.optLong("silverRateUpdatedAt", System.currentTimeMillis()),
                        monthlySampleTarget = s.optInt("monthlySampleTarget", 150),
                        monthlyRevenueTarget = s.optDouble("monthlyRevenueTarget", 25000.0),
                        isDarkTheme = s.optBoolean("isDarkTheme", true),
                        pinEnabled = s.optBoolean("pinEnabled", false),
                        pinHash = s.optString("pinHash"), pinSalt = s.optString("pinSalt"),
                        seedInitialized = true,
                        nextCertificateNo = s.optInt("nextCertificateNo", 1000).coerceIn(1000, 9999)
                    )
                )
            }
            samples.size
        }
    }
}
