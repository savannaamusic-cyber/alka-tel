package com.alkatel.app.data

/** One raw contact (one account entry) with all of its phone numbers. */
data class ContactItem(
    val contactId: Long,
    val rawContactId: Long,
    val lookupKey: String?,
    val displayName: String,
    val phones: List<String>,
    val accountType: String?,
    val accountName: String?
) {
    val primaryPhone: String get() = phones.firstOrNull().orEmpty()
    val accountLabel: String
        get() = when {
            accountType.isNullOrBlank() && accountName.isNullOrBlank() -> "حافظه گوشی"
            accountType == "com.google" ->
                if (accountName.isNullOrBlank()) "گوگل" else "گوگل: $accountName"
            accountName.isNullOrBlank() -> accountType.orEmpty()
            accountType.isNullOrBlank() -> accountName.orEmpty()
            else -> "$accountName ($accountType)"
        }
}

data class DeletionResult(
    val contact: ContactItem,
    val success: Boolean,
    val error: String? = null
)

data class DeletionReport(
    val results: List<DeletionResult>
) {
    val successCount: Int get() = results.count { it.success }
    val failureCount: Int get() = results.count { !it.success }
}

enum class ThemeMode { SYSTEM, LIGHT, DARK }
