package com.alkatel.app.data

object ContactFilters {

    /**
     * Normalises a phone number for prefix comparison:
     * strips spaces, dashes, parentheses and dots, and converts a leading
     * international "00" to "+". Numbers without an international prefix are
     * returned as plain digits (they will not match a "+<code>" filter).
     */
    fun normalizePhone(raw: String): String {
        val cleaned = raw.trim().filter { it.isDigit() || it == '+' }
        return when {
            cleaned.startsWith("+") -> "+" + cleaned.drop(1).filter { it.isDigit() }
            cleaned.startsWith("00") -> "+" + cleaned.drop(2)
            else -> cleaned
        }
    }

    /** Normalises a user-typed country code such as "44", "+44" or "0044". */
    fun normalizeCountryCode(raw: String): String? {
        val digits = raw.trim().filter { it.isDigit() }
            .removePrefix("00")
        if (digits.isEmpty() || digits.length > 4) return null
        return "+$digits"
    }

    /** Parses comma/space separated country codes, e.g. "+7, +61 +44". */
    fun parseCountryCodes(input: String): List<String> =
        input.split(',', ' ', ';', '\n')
            .mapNotNull { normalizeCountryCode(it) }
            .distinct()

    fun matchesCountryCodes(contact: ContactItem, codes: List<String>): Boolean {
        if (codes.isEmpty()) return false
        return contact.phones.any { phone ->
            val normalized = normalizePhone(phone)
            codes.any { code -> normalized.startsWith(code) }
        }
    }

    /** Parses comma separated keywords, e.g. "unknown, spam, test". */
    fun parseKeywords(input: String): List<String> =
        input.split(',', ';', '\n')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }

    /**
     * Case-insensitive keyword match on the contact name: true for an exact
     * name match or when the keyword appears anywhere inside the name.
     */
    fun matchesKeywords(contact: ContactItem, keywords: List<String>): Boolean {
        if (keywords.isEmpty()) return false
        val name = contact.displayName
        return keywords.any { keyword ->
            name.equals(keyword, ignoreCase = true) ||
                name.contains(keyword, ignoreCase = true)
        }
    }
}
