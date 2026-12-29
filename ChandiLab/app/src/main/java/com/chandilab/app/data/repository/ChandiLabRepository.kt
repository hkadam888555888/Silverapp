package com.chandilab.app.data.repository

import androidx.room.withTransaction
import com.chandilab.app.data.db.ChandiLabDatabase
import com.chandilab.app.data.db.CustomerEntity
import com.chandilab.app.data.db.DaybookEntity
import com.chandilab.app.data.db.ExpenseEntity
import com.chandilab.app.data.db.SampleEntity
import com.chandilab.app.data.db.SampleImageEntity
import com.chandilab.app.data.db.SavedViewEntity
import com.chandilab.app.data.db.SeedDataGenerator
import com.chandilab.app.data.prefs.SettingsStore
import com.chandilab.app.domain.AppSettings
import com.chandilab.app.domain.SampleItem
import com.chandilab.app.util.ImageStorageManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.Calendar

class ChandiLabRepository(
    private val db: ChandiLabDatabase,
    private val settingsStore: SettingsStore,
    private val imageStorage: ImageStorageManager
) {
    private val customerDao = db.customerDao()
    private val sampleDao = db.sampleDao()
    private val imageDao = db.sampleImageDao()
    private val expenseDao = db.expenseDao()
    private val daybookDao = db.daybookDao()
    private val savedViewDao = db.savedViewDao()

    val settingsFlow: Flow<AppSettings> = settingsStore.settingsFlow
    val customersFlow: Flow<List<CustomerEntity>> = customerDao.observeAll()
    val expensesFlow: Flow<List<ExpenseEntity>> = expenseDao.observeAll()
    val daybooksFlow: Flow<List<DaybookEntity>> = daybookDao.observeAll()
    val savedViewsFlow: Flow<List<SavedViewEntity>> = savedViewDao.observeAll()

    val sampleItemsFlow: Flow<List<SampleItem>> = combine(
        sampleDao.observeAll(),
        customerDao.observeAll(),
        imageDao.observeAll(),
        settingsStore.settingsFlow
    ) { samples, customers, images, settings ->
        val customerMap = customers.associateBy { it.id }
        val imagesBySample = images.groupBy { it.sampleId }
        samples.mapNotNull { s ->
            val c = customerMap[s.customerId] ?: return@mapNotNull null
            SampleItem(s, c, imagesBySample[s.id].orEmpty(), settings.silverRatePerGram)
        }
    }

    suspend fun ensureSeedDataIfFirstLaunch() {
        val settings = settingsStore.getSnapshot()
        if (settings.seedInitialized) return
        if (customerDao.getAll().isNotEmpty() || sampleDao.getAll().isNotEmpty()) {
            settingsStore.markSeedInitialized()
            return
        }
        val (customers, samples, expAndDb) = SeedDataGenerator.generate()
        db.withTransaction {
            customerDao.insertAll(customers)
            sampleDao.insertAll(samples)
            expenseDao.insertAll(expAndDb.first)
            daybookDao.insertAll(expAndDb.second)
        }
        settingsStore.markSeedInitialized()
    }

    suspend fun generateNextReportNo(nowMillis: Long = System.currentTimeMillis()): String {
        val year = Calendar.getInstance().apply { timeInMillis = nowMillis }.get(Calendar.YEAR)
        val prefix = "CL-$year-"
        val maxNum = sampleDao.getReportNosWithPrefix(prefix)
            .mapNotNull { it.removePrefix(prefix).toIntOrNull() }.maxOrNull() ?: 0
        return "$prefix${(maxNum + 1).toString().padStart(4, '0')}"
    }

    /**
     * Picks the next unused 4-digit certificate serial number in the 1000..9999 series,
     * starting from SettingsStore.nextCertificateNo (wrapping 9999 -> 1000 if needed).
     */
    private suspend fun pickNextUnusedCertificateNo(): Int {
        val used = sampleDao.getAllCertificateNos().toSet()
        val start = settingsStore.getSnapshot().nextCertificateNo.coerceIn(1000, 9999)
        var candidate = start
        repeat(9000) {
            if (candidate !in used) return candidate
            candidate = if (candidate >= 9999) 1000 else candidate + 1
        }
        return start
    }

    private fun advanceCertSeries(assigned: Int): Int =
        if (assigned >= 9999) 1000 else assigned + 1

    /**
     * Ensures a saved sample has a persistent certificate serial number in 1000..9999.
     * Idempotent: if the sample already has a valid serial number and no preferred override is
     * supplied, returns the existing number so regenerating/resending keeps the exact same slip no.
     */
    suspend fun ensureCertificateNo(sampleId: Long, preferredNo: Int? = null): Int {
        val assigned = db.withTransaction {
            val sample = sampleDao.getById(sampleId)
            val currentNext = settingsStore.getSnapshot().nextCertificateNo.coerceIn(1000, 9999)
            val finalNo = when {
                preferredNo != null && preferredNo in 1000..9999 -> preferredNo
                sample?.certificateNo != null && sample.certificateNo in 1000..9999 -> return@withTransaction sample.certificateNo
                else -> pickNextUnusedCertificateNo()
            }
            sampleDao.setCertificateNo(sampleId, finalNo)
            if (finalNo >= currentNext || (currentNext == 9999 && finalNo == 1000)) {
                settingsStore.setNextCertificateNo(advanceCertSeries(finalNo))
            }
            finalNo
        }
        return assigned
    }

    suspend fun updateCertificateNo(sampleId: Long, certNo: Int) {
        val safeNo = certNo.coerceIn(1000, 9999)
        db.withTransaction {
            sampleDao.setCertificateNo(sampleId, safeNo)
            val currentNext = settingsStore.getSnapshot().nextCertificateNo.coerceIn(1000, 9999)
            if (safeNo >= currentNext) {
                settingsStore.setNextCertificateNo(advanceCertSeries(safeNo))
            }
        }
    }

    suspend fun upsertCustomerByName(name: String, phone: String, village: String): Long {
        val trimmed = name.trim()
        val existing = customerDao.findByExactName(trimmed)
        return if (existing != null) {
            val updated = existing.copy(
                phone = phone.trim().ifBlank { existing.phone },
                village = village.trim().ifBlank { existing.village }
            )
            if (updated != existing) customerDao.update(updated)
            existing.id
        } else {
            customerDao.insert(CustomerEntity(name = trimmed, phone = phone.trim(), village = village.trim()))
        }
    }

    suspend fun saveSampleWithImages(
        existingSampleId: Long?,
        existingReportNo: String?,
        existingCreatedAt: Long?,
        customerName: String,
        customerPhone: String,
        customerVillage: String,
        sampleBuilder: (customerId: Long, reportNo: String, createdAt: Long) -> SampleEntity,
        pendingImages: List<PendingImageDraft>
    ): Long = db.withTransaction {
        val custId = upsertCustomerByName(customerName, customerPhone, customerVillage)
        val sampleId: Long
        if (existingSampleId != null && existingSampleId > 0L) {
            val reportNo = existingReportNo ?: generateNextReportNo()
            val createdAt = existingCreatedAt ?: System.currentTimeMillis()
            sampleDao.update(sampleBuilder(custId, reportNo, createdAt).copy(id = existingSampleId))
            sampleId = existingSampleId
            val oldImages = imageDao.getForSample(sampleId)
            val keepIds = pendingImages.mapNotNull { it.existingId }.toSet()
            oldImages.filter { it.id !in keepIds }.forEach { imageDao.deleteById(it.id) }
            pendingImages.forEachIndexed { idx, img ->
                val isCover = img.isCover || (pendingImages.none { it.isCover } && idx == 0)
                if (img.existingId != null) {
                    oldImages.firstOrNull { it.id == img.existingId }?.let {
                        imageDao.insert(it.copy(caption = img.caption, isCover = isCover, isCertificate = img.isCertificate))
                    }
                } else {
                    imageDao.insert(SampleImageEntity(sampleId = sampleId, filePath = img.filePath, caption = img.caption, isCover = isCover, isCertificate = img.isCertificate))
                }
            }
        } else {
            val now = System.currentTimeMillis()
            sampleId = sampleDao.insert(sampleBuilder(custId, generateNextReportNo(now), now))
            pendingImages.forEachIndexed { idx, img ->
                val isCover = img.isCover || (pendingImages.none { it.isCover } && idx == 0)
                imageDao.insert(SampleImageEntity(sampleId = sampleId, filePath = img.filePath, caption = img.caption, isCover = isCover, isCertificate = img.isCertificate))
            }
        }
        sampleId
    }

    suspend fun importContacts(contacts: List<Pair<String, String>>): Int = db.withTransaction {
        val existing = customerDao.getAll()
        val existingNamesWithoutPhone = existing
            .filter { it.phone.filter(Char::isDigit).length < 7 }
            .map { it.name.trim().lowercase() }
            .toMutableSet()
        val existingPhones = existing
            .mapNotNull { it.phone.filter(Char::isDigit).takeLast(10).takeIf { p -> p.length >= 7 } }
            .toMutableSet()
        var added = 0
        contacts.forEach { (rawName, rawPhone) ->
            val phone = rawPhone.trim()
            val name = rawName.trim().ifBlank { phone }
            if (name.isBlank()) return@forEach
            val normName = name.lowercase()
            val normPhone = phone.filter(Char::isDigit).takeLast(10).takeIf { it.length >= 7 }
            val isDuplicate = if (normPhone != null) {
                normPhone in existingPhones
            } else {
                normName in existingNamesWithoutPhone
            }
            if (isDuplicate) return@forEach
            customerDao.insert(CustomerEntity(name = name, phone = phone))
            if (normPhone != null) existingPhones.add(normPhone) else existingNamesWithoutPhone.add(normName)
            added++
        }
        added
    }

    suspend fun addImageToSample(sampleId: Long, filePath: String, caption: String = "", isCertificate: Boolean = false) {
        val current = imageDao.getForSample(sampleId)
        imageDao.insert(
            SampleImageEntity(
                sampleId = sampleId,
                filePath = filePath,
                caption = if (isCertificate && caption.isBlank()) "Certificate" else caption,
                isCover = !isCertificate && current.none { !it.isCertificate },
                isCertificate = isCertificate
            )
        )
    }

    suspend fun setCoverImage(sampleId: Long, imageId: Long) = db.withTransaction {
        imageDao.clearCoverForSample(sampleId)
        imageDao.setCoverImage(imageId)
    }

    suspend fun updateImageCaption(imageId: Long, caption: String) = imageDao.updateCaption(imageId, caption)

    suspend fun deleteImage(image: SampleImageEntity) = db.withTransaction {
        imageDao.deleteById(image.id)
        if (image.isCover) {
            val remaining = imageDao.getForSample(image.sampleId)
            val nextCover = remaining.firstOrNull { !it.isCertificate } ?: remaining.firstOrNull()
            nextCover?.let { imageDao.setCoverImage(it.id) }
        }
    }

    suspend fun markSamplesPaid(ids: List<Long>) {
        if (ids.isEmpty()) return
        db.withTransaction {
            // SQLite limits bind parameters to 999 per query; chunk large bulk selections
            ids.distinct().chunked(500).forEach { chunk ->
                sampleDao.markPaidByIds(chunk)
            }
        }
    }

    suspend fun deleteSamplesWithBackup(ids: List<Long>): Pair<List<SampleEntity>, List<SampleImageEntity>> {
        val backupSamples = mutableListOf<SampleEntity>()
        val backupImages = mutableListOf<SampleImageEntity>()
        val uniqueIds = ids.distinct()
        if (uniqueIds.isEmpty()) return backupSamples to backupImages
        db.withTransaction {
            uniqueIds.forEach { id ->
                sampleDao.getById(id)?.let { backupSamples.add(it) }
                backupImages.addAll(imageDao.getForSample(id))
            }
            // SQLite limits bind parameters to 999 per query; chunk large bulk deletes
            uniqueIds.chunked(500).forEach { chunk ->
                sampleDao.deleteByIds(chunk)
            }
        }
        return backupSamples to backupImages
    }

    suspend fun restoreSamples(samples: List<SampleEntity>, images: List<SampleImageEntity>) = db.withTransaction {
        samples.chunked(500).forEach { sampleDao.insertAll(it) }
        images.chunked(500).forEach { imageDao.insertAll(it) }
    }

    suspend fun updateCustomer(customer: CustomerEntity) = customerDao.update(customer)

    suspend fun deleteCustomerWithBackup(customer: CustomerEntity): Triple<CustomerEntity, List<SampleEntity>, List<SampleImageEntity>> =
        db.withTransaction {
            val samples = sampleDao.getByCustomerId(customer.id)
            val images = mutableListOf<SampleImageEntity>()
            samples.forEach { images.addAll(imageDao.getForSample(it.id)) }
            customerDao.delete(customer)
            Triple(customer, samples, images)
        }

    suspend fun restoreCustomerBundle(customer: CustomerEntity, samples: List<SampleEntity>, images: List<SampleImageEntity>) =
        db.withTransaction {
            customerDao.insert(customer)
            samples.chunked(500).forEach { sampleDao.insertAll(it) }
            images.chunked(500).forEach { imageDao.insertAll(it) }
        }

    suspend fun upsertExpense(expense: ExpenseEntity): Long =
        if (expense.id == 0L) expenseDao.insert(expense) else { expenseDao.update(expense); expense.id }

    suspend fun deleteExpense(expense: ExpenseEntity) = expenseDao.delete(expense)
    suspend fun upsertDaybook(daybook: DaybookEntity) = daybookDao.upsert(daybook)
    suspend fun saveView(view: SavedViewEntity): Long = savedViewDao.insert(view)
    suspend fun deleteSavedView(id: Long) = savedViewDao.deleteById(id)

    suspend fun clearAllData() {
        db.withTransaction {
            imageDao.deleteAll()
            sampleDao.deleteAll()
            customerDao.deleteAll()
            expenseDao.deleteAll()
            daybookDao.deleteAll()
            savedViewDao.deleteAll()
        }
        imageStorage.clearAllImages()
        settingsStore.markSeedInitialized()
    }
}

data class PendingImageDraft(
    val existingId: Long? = null,
    val filePath: String,
    val caption: String = "",
    val isCover: Boolean = false,
    val isCertificate: Boolean = false
)
