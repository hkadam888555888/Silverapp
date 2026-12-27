package com.chandilab.app.util

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ContactsHelper {

    /**
     * Reads display name and first phone number from a Contact URI returned by
     * ActivityResultContracts.PickContact() (no READ_CONTACTS permission required on modern Android,
     * though querying CommonDataKinds.Phone works reliably when granted or scoped).
     */
    suspend fun readSingleContact(context: Context, contactUri: Uri): Pair<String, String>? =
        withContext(Dispatchers.IO) {
            try {
                val cr = context.contentResolver
                val nameAndId = cr.query(
                    contactUri,
                    arrayOf(
                        ContactsContract.Contacts._ID,
                        ContactsContract.Contacts.DISPLAY_NAME_PRIMARY
                    ),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idIdx = cursor.getColumnIndex(ContactsContract.Contacts._ID)
                        val nameIdx = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
                        val id = if (idIdx >= 0) cursor.getString(idIdx) else null
                        val name = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty() else ""
                        id to name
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
                val cleanName = displayName.trim()
                val cleanPhone = normalizeDisplayPhone(phone)
                if (cleanName.isBlank() && cleanPhone.isBlank()) null
                else cleanName to cleanPhone
            } catch (_: SecurityException) {
                null
            } catch (_: Exception) {
                null
            }
        }

    /**
     * Reads all phone contacts (name + number pairs) for bulk import into Room customers.
     * Requires READ_CONTACTS runtime permission.
     */
    suspend fun readAllPhoneContacts(context: Context): List<Pair<String, String>> =
        withContext(Dispatchers.IO) {
            val result = mutableListOf<Pair<String, String>>()
            val seen = mutableSetOf<String>()
            try {
                context.contentResolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    arrayOf(
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY,
                        ContactsContract.CommonDataKinds.Phone.NUMBER
                    ),
                    null,
                    null,
                    "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY} ASC"
                )?.use { cursor ->
                    val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY)
                    val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    while (cursor.moveToNext()) {
                        val name = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty().trim() else ""
                        val rawNum = if (numIdx >= 0) cursor.getString(numIdx).orEmpty() else ""
                        val phone = normalizeDisplayPhone(rawNum)
                        if (name.isBlank()) continue
                        val key = "${name.lowercase()}|${phone.filter(Char::isDigit).takeLast(10)}"
                        if (seen.add(key)) {
                            result.add(name to phone)
                        }
                    }
                }
            } catch (_: Exception) {
                return@withContext emptyList()
            }
            result
        }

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
