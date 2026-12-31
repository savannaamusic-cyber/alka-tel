package com.alkatel.app.data

import android.content.ContentProviderOperation
import android.content.Context
import android.provider.ContactsContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * All contact access goes through the Android Contacts Provider and stays
 * on-device. Nothing is uploaded anywhere.
 */
class ContactsRepository(private val context: Context) {

    /** Reads every raw contact that has at least one phone number. */
    suspend fun loadContacts(): List<ContactItem> = withContext(Dispatchers.IO) {
        val accounts = loadRawContactAccounts()
        val byRawId = linkedMapOf<Long, MutableContact>()

        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.RAW_CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )
        context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            null,
            null,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " COLLATE NOCASE ASC"
        )?.use { cursor ->
            val contactIdIdx = cursor.getColumnIndexOrThrow(
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID
            )
            val rawIdIdx = cursor.getColumnIndexOrThrow(
                ContactsContract.CommonDataKinds.Phone.RAW_CONTACT_ID
            )
            val lookupIdx = cursor.getColumnIndexOrThrow(
                ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY
            )
            val nameIdx = cursor.getColumnIndexOrThrow(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME
            )
            val numberIdx = cursor.getColumnIndexOrThrow(
                ContactsContract.CommonDataKinds.Phone.NUMBER
            )
            while (cursor.moveToNext()) {
                val rawId = cursor.getLong(rawIdIdx)
                val number = cursor.getString(numberIdx)?.trim().orEmpty()
                if (number.isEmpty()) continue
                val entry = byRawId.getOrPut(rawId) {
                    MutableContact(
                        contactId = cursor.getLong(contactIdIdx),
                        rawContactId = rawId,
                        lookupKey = cursor.getString(lookupIdx),
                        displayName = cursor.getString(nameIdx)?.trim()
                            ?.takeIf { it.isNotEmpty() } ?: "(بدون نام)"
                    )
                }
                if (number !in entry.phones) entry.phones.add(number)
            }
        }

        byRawId.values.map { entry ->
            val account = accounts[entry.rawContactId]
            ContactItem(
                contactId = entry.contactId,
                rawContactId = entry.rawContactId,
                lookupKey = entry.lookupKey,
                displayName = entry.displayName,
                phones = entry.phones.toList(),
                accountType = account?.first,
                accountName = account?.second
            )
        }.sortedBy { it.displayName.lowercase() }
    }

    /** rawContactId -> (accountType, accountName), covering Google/SIM/device. */
    private fun loadRawContactAccounts(): Map<Long, Pair<String?, String?>> {
        val result = mutableMapOf<Long, Pair<String?, String?>>()
        val projection = arrayOf(
            ContactsContract.RawContacts._ID,
            ContactsContract.RawContacts.ACCOUNT_TYPE,
            ContactsContract.RawContacts.ACCOUNT_NAME
        )
        context.contentResolver.query(
            ContactsContract.RawContacts.CONTENT_URI,
            projection,
            ContactsContract.RawContacts.DELETED + " = 0",
            null,
            null
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(ContactsContract.RawContacts._ID)
            val typeIdx = cursor.getColumnIndexOrThrow(
                ContactsContract.RawContacts.ACCOUNT_TYPE
            )
            val nameIdx = cursor.getColumnIndexOrThrow(
                ContactsContract.RawContacts.ACCOUNT_NAME
            )
            while (cursor.moveToNext()) {
                result[cursor.getLong(idIdx)] =
                    cursor.getString(typeIdx) to cursor.getString(nameIdx)
            }
        }
        return result
    }

    /**
     * Deletes the given raw contacts from the real address book, one batch
     * operation per contact so each success/failure is reported separately.
     * Callers must confirm with the user before invoking this.
     */
    suspend fun deleteContacts(contacts: List<ContactItem>): DeletionReport =
        withContext(Dispatchers.IO) {
            val results = contacts.map { contact ->
                try {
                    val operation = ContentProviderOperation
                        .newDelete(ContactsContract.RawContacts.CONTENT_URI)
                        .withSelection(
                            ContactsContract.RawContacts._ID + " = ?",
                            arrayOf(contact.rawContactId.toString())
                        )
                        .build()
                    val applied = context.contentResolver.applyBatch(
                        ContactsContract.AUTHORITY,
                        arrayListOf(operation)
                    )
                    val deletedRows = applied.firstOrNull()?.count ?: 0
                    if (deletedRows > 0) {
                        DeletionResult(contact, success = true)
                    } else {
                        DeletionResult(
                            contact,
                            success = false,
                            error = "مخاطب دیگر وجود ندارد یا حذف نشد."
                        )
                    }
                } catch (e: Exception) {
                    DeletionResult(
                        contact,
                        success = false,
                        error = e.message ?: e.javaClass.simpleName
                    )
                }
            }
            DeletionReport(results)
        }

    data class InsertReport(val successCount: Int, val failureCount: Int)

    /**
     * Inserts generated numbers as new device contacts named
     * "<namePrefix> 1", "<namePrefix> 2", … using Contacts Provider batch
     * operations (chunked). [onProgress] is called with (done, total) after
     * each chunk. Callers must confirm with the user before invoking this.
     */
    suspend fun insertGeneratedContacts(
        namePrefix: String,
        numbers: List<String>,
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> }
    ): InsertReport = withContext(Dispatchers.IO) {
        var success = 0
        var failure = 0
        val chunkSize = 100
        numbers.chunked(chunkSize).forEachIndexed { chunkIndex, chunk ->
            val operations = ArrayList<ContentProviderOperation>(chunk.size * 3)
            chunk.forEachIndexed { indexInChunk, number ->
                val globalIndex = chunkIndex * chunkSize + indexInChunk
                val rawContactIndex = operations.size
                operations.add(
                    ContentProviderOperation
                        .newInsert(ContactsContract.RawContacts.CONTENT_URI)
                        .withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, null)
                        .withValue(ContactsContract.RawContacts.ACCOUNT_NAME, null)
                        .build()
                )
                operations.add(
                    ContentProviderOperation
                        .newInsert(ContactsContract.Data.CONTENT_URI)
                        .withValueBackReference(
                            ContactsContract.Data.RAW_CONTACT_ID,
                            rawContactIndex
                        )
                        .withValue(
                            ContactsContract.Data.MIMETYPE,
                            ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE
                        )
                        .withValue(
                            ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME,
                            "$namePrefix ${globalIndex + 1}"
                        )
                        .build()
                )
                operations.add(
                    ContentProviderOperation
                        .newInsert(ContactsContract.Data.CONTENT_URI)
                        .withValueBackReference(
                            ContactsContract.Data.RAW_CONTACT_ID,
                            rawContactIndex
                        )
                        .withValue(
                            ContactsContract.Data.MIMETYPE,
                            ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE
                        )
                        .withValue(
                            ContactsContract.CommonDataKinds.Phone.NUMBER,
                            number
                        )
                        .withValue(
                            ContactsContract.CommonDataKinds.Phone.TYPE,
                            ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE
                        )
                        .build()
                )
            }
            try {
                context.contentResolver.applyBatch(
                    ContactsContract.AUTHORITY,
                    operations
                )
                success += chunk.size
            } catch (e: Exception) {
                failure += chunk.size
            }
            onProgress(success + failure, numbers.size)
        }
        InsertReport(successCount = success, failureCount = failure)
    }

    private class MutableContact(
        val contactId: Long,
        val rawContactId: Long,
        val lookupKey: String?,
        val displayName: String,
        val phones: MutableList<String> = mutableListOf()
    )
}
