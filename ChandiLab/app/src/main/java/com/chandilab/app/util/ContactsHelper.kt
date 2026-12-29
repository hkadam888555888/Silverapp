package com.chandilab.app.util

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * A read-only snapshot of a phone contact entry from ANY account on the device
 * (primary Gmail, secondary Gmail accounts, Phone/Device, SIM, WhatsApp, etc.).
 * ChandiLab never requests WRITE_CONTACTS and never modifies or deletes device contacts.
 */
data class DeviceContact(
    val name: String,
    val phone: String,
    val accountLabel: String = ""
)

object ContactsHelper {

    /**
     * Reads display name and first phone number from a Contact URI returned by
     * ActivityResultContracts.PickContact() (no READ_CONTACTS permission required on modern Android).
     * Strictly read-only.
     */
    suspend fun readSingleContact(context: Context, contactUri: Uri): Pair<String, String>? =
        withContext(Dispatchers.IO) {
            try {
                val cr = context.contentResolver
                val nameAndId = cr.query(
                    contactUri,
                    arrayOf(
                        ContactsContract.Contacts._ID,
                        ContactsContract.Contacts.DISPLAY_NAME_PRIMARY,
                        ContactsContract.Contacts.DISPLAY_NAME_ALTERNATIVE
                    ),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idIdx = cursor.getColumnIndex(ContactsContract.Contacts._ID)
                        val nameIdx = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
                        val altIdx = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_ALTERNATIVE)
                        val id = if (idIdx >= 0) cursor.getString(idIdx) else null
                        val primary = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty() else ""
                        val alt = if (altIdx >= 0) cursor.getString(altIdx).orEmpty() else ""
                        id to primary.ifBlank { alt }
                    } else null
                } ?: return@withContext null

                val (contactId, displayName) = nameAndId
                var phone = ""
                if (!contactId.isNullOrBlank()) {
                    phone = cr.query(
                        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                        arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                        "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                        arrayOf(contactId),
                        null
                    )?.use { pCursor ->
                        if (pCursor.moveToFirst()) {
                            val numIdx = pCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                            if (numIdx >= 0) pCursor.getString(numIdx).orEmpty() else ""
                        } else ""
                    }.orEmpty()
                }
                val cleanPhone = normalizeDisplayPhone(phone)
                val cleanName = displayName.trim().ifBlank { cleanPhone }
                if (cleanName.isBlank() && cleanPhone.isBlank()) null
                else cleanName to cleanPhone
            } catch (_: SecurityException) {
                null
            } catch (_: Exception) {
                null
            }
        }

    /**
     * Reads ALL phone numbers from EVERY account on the mobile (primary & secondary Gmail/Google
     * accounts, Phone/Device storage, SIM, WhatsApp, ungrouped/hidden IN_VISIBLE_GROUP=0 rows,
     * and even unnamed contacts). Strictly read-only — never writes or deletes mobile contacts.
     * Requires READ_CONTACTS runtime permission.
     */
    suspend fun readAllDeviceContacts(context: Context): List<DeviceContact> =
        withContext(Dispatchers.IO) {
            val rawEntries = mutableListOf<DeviceContact>()
            val cr = context.contentResolver

            // 1) Primary sweep: ContactsContract.Data with NO IN_VISIBLE_GROUP filter so secondary
            //    Gmail accounts and ungrouped contacts hidden by OEM dialers are always included.
            val phoneMime = ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE
            val dataWithAccountProjection = arrayOf(
                ContactsContract.Data.DISPLAY_NAME_PRIMARY,
                ContactsContract.Data.DISPLAY_NAME_ALTERNATIVE,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.NORMALIZED_NUMBER,
                ContactsContract.RawContacts.ACCOUNT_NAME,
                ContactsContract.RawContacts.ACCOUNT_TYPE
            )
            var dataQuerySucceeded = false
            try {
                cr.query(
                    ContactsContract.Data.CONTENT_URI,
                    dataWithAccountProjection,
                    "${ContactsContract.Data.MIMETYPE} = ?",
                    arrayOf(phoneMime),
                    null
                )?.use { cursor ->
                    dataQuerySucceeded = true
                    val primaryIdx = cursor.getColumnIndex(ContactsContract.Data.DISPLAY_NAME_PRIMARY)
                    val altIdx = cursor.getColumnIndex(ContactsContract.Data.DISPLAY_NAME_ALTERNATIVE)
                    val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    val normIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NORMALIZED_NUMBER)
                    val accNameIdx = cursor.getColumnIndex(ContactsContract.RawContacts.ACCOUNT_NAME)
                    val accTypeIdx = cursor.getColumnIndex(ContactsContract.RawContacts.ACCOUNT_TYPE)
                    while (cursor.moveToNext()) {
                        val rawNum = (if (numIdx >= 0) cursor.getString(numIdx).orEmpty() else "")
                            .ifBlank { if (normIdx >= 0) cursor.getString(normIdx).orEmpty() else "" }
                        val phone = normalizeDisplayPhone(rawNum)
                        if (phone.isBlank()) continue
                        val primary = if (primaryIdx >= 0) cursor.getString(primaryIdx).orEmpty().trim() else ""
                        val alt = if (altIdx >= 0) cursor.getString(altIdx).orEmpty().trim() else ""
                        val name = primary.ifBlank { alt }.ifBlank { phone }
                        val accName = if (accNameIdx >= 0) cursor.getString(accNameIdx).orEmpty().trim() else ""
                        val accType = if (accTypeIdx >= 0) cursor.getString(accTypeIdx).orEmpty().trim() else ""
                        rawEntries.add(DeviceContact(name, phone, formatAccountLabel(accName, accType)))
                    }
                }
            } catch (_: SecurityException) {
                return@withContext emptyList()
            } catch (_: IllegalArgumentException) {
                // Some strict OEM ROMs reject ACCOUNT_NAME/ACCOUNT_TYPE in Data projection; fall back below.
            } catch (_: Exception) {
                // Fall back to CommonDataKinds.Phone query below.
            }

            // 2) Complementary/fallback sweep: CommonDataKinds.Phone with no selection filter so
            //    SIM or vendor-only providers are also merged in.
            try {
                cr.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    arrayOf(
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY,
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_ALTERNATIVE,
                        ContactsContract.CommonDataKinds.Phone.NUMBER
                    ),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    val primaryIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY)
                    val altIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_ALTERNATIVE)
                    val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    while (cursor.moveToNext()) {
                        val rawNum = if (numIdx >= 0) cursor.getString(numIdx).orEmpty() else ""
                        val phone = normalizeDisplayPhone(rawNum)
                        if (phone.isBlank()) continue
                        val primary = if (primaryIdx >= 0) cursor.getString(primaryIdx).orEmpty().trim() else ""
                        val alt = if (altIdx >= 0) cursor.getString(altIdx).orEmpty().trim() else ""
                        val name = primary.ifBlank { alt }.ifBlank { phone }
                        rawEntries.add(DeviceContact(name, phone, if (dataQuerySucceeded) "" else "Phone"))
                    }
                }
            } catch (_: SecurityException) {
                if (!dataQuerySucceeded) return@withContext emptyList()
            } catch (_: Exception) {
                if (rawEntries.isEmpty()) return@withContext emptyList()
            }

            mergeAndDedupeDeviceContacts(rawEntries)
        }

    /**
     * Backwards-compatible helper returning (name, phone) pairs across all mobile accounts.
     */
    suspend fun readAllPhoneContacts(context: Context): List<Pair<String, String>> =
        readAllDeviceContacts(context).map { it.name to it.phone }

    /**
     * Formats phone for WhatsApp `jid` parameter: strips non-digits, prepends `91` for 10-digit Indian numbers.
     */
    fun toWhatsAppDigits(phone: String): String {
        val digits = phone.filter(Char::isDigit)
        return when {
            digits.length == 10 -> "91$digits"
            digits.length == 11 && digits.startsWith("0") -> "91${digits.drop(1)}"
            else -> digits
        }
    }

    internal fun phoneKey(phone: String): String {
        val digits = phone.filter(Char::isDigit)
        return if (digits.length >= 7) digits.takeLast(10) else phone.replace(Regex("\\s+"), "")
    }

    internal fun formatAccountLabel(accountName: String, accountType: String): String {
        val name = accountName.trim()
        val type = accountType.lowercase()
        return when {
            name.contains("@") -> name
            type.contains("sim") || type.contains("adn") || type.contains("icc") -> "SIM"
            type.contains("whatsapp") -> "WhatsApp"
            type.contains("telegram") -> "Telegram"
            type.contains("samsung") -> name.ifBlank { "Samsung" }
            type.contains("xiaomi") || type.contains("miui") -> name.ifBlank { "Mi Account" }
            type.contains("google") -> name.ifBlank { "Google" }
            type.isBlank() || type.contains("local") || type.contains("phone") || type.contains("device") -> "Phone"
            name.isNotBlank() && !name.equals("null", ignoreCase = true) -> name
            else -> "Phone"
        }
    }

    internal fun mergeAndDedupeDeviceContacts(rawEntries: List<DeviceContact>): List<DeviceContact> {
        // Track named contacts per phone number so unnamed duplicates don't crowd out real names.
        val namedPhones = mutableSetOf<String>()
        rawEntries.forEach { entry ->
            val pKey = phoneKey(entry.phone)
            if (pKey.isNotBlank() && !isUnnamedFallback(entry)) {
                namedPhones.add(pKey)
            }
        }

        // Deduplicate by (normalized name, phoneKey), preserving the richest account label(s).
        val merged = LinkedHashMap<String, Pair<DeviceContact, LinkedHashSet<String>>>()
        for (entry in rawEntries) {
            val cleanPhone = entry.phone.trim()
            if (cleanPhone.isBlank()) continue
            val pKey = phoneKey(cleanPhone)
            val unnamed = isUnnamedFallback(entry)
            if (unnamed && pKey in namedPhones) continue
            val cleanName = entry.name.trim().ifBlank { cleanPhone }
            val key = "${cleanName.lowercase()}|$pKey"
            val existing = merged[key]
            if (existing == null) {
                val labels = LinkedHashSet<String>()
                if (entry.accountLabel.isNotBlank()) labels.add(entry.accountLabel)
                merged[key] = DeviceContact(cleanName, cleanPhone, entry.accountLabel) to labels
            } else {
                if (entry.accountLabel.isNotBlank()) existing.second.add(entry.accountLabel)
            }
        }

        return merged.values.map { (contact, labels) ->
            val joined = labels.take(2).joinToString(" · ")
            contact.copy(accountLabel = joined)
        }.sortedWith(
            compareBy<DeviceContact> { isUnnamedFallback(it) }
                .thenBy { it.name.lowercase() }
                .thenBy { it.phone }
        )
    }

    private fun isUnnamedFallback(entry: DeviceContact): Boolean {
        val nKey = phoneKey(entry.name)
        val pKey = phoneKey(entry.phone)
        return entry.name.isBlank() || (nKey.isNotBlank() && nKey == pKey)
    }

    private fun normalizeDisplayPhone(raw: String): String {
        val cleaned = raw.replace(Regex("[^+0-9]"), "")
        return when {
            cleaned.startsWith("+91") && cleaned.length == 13 -> cleaned.drop(3)
            cleaned.startsWith("91") && cleaned.length == 12 -> cleaned.drop(2)
            cleaned.startsWith("0") && cleaned.length == 11 -> cleaned.drop(1)
            else -> cleaned
        }
    }
}
