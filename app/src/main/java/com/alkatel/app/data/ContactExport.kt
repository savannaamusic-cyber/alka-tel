package com.alkatel.app.data

/** Builds CSV / VCF backup content. Writing is done via the Storage Access
 *  Framework by the UI layer, so no storage permission is needed. */
object ContactExport {

    fun toCsv(contacts: List<ContactItem>): String {
        val builder = StringBuilder()
        builder.appendLine("Name,Phone,All Phones,Account,Account Type,Raw Contact ID")
        contacts.forEach { contact ->
            builder.appendLine(
                listOf(
                    contact.displayName,
                    contact.primaryPhone,
                    contact.phones.joinToString(" | "),
                    contact.accountName.orEmpty(),
                    contact.accountType.orEmpty(),
                    contact.rawContactId.toString()
                ).joinToString(",") { csvEscape(it) }
            )
        }
        return builder.toString()
    }

    fun toVcf(contacts: List<ContactItem>): String {
        val builder = StringBuilder()
        contacts.forEach { contact ->
            builder.appendLine("BEGIN:VCARD")
            builder.appendLine("VERSION:3.0")
            builder.appendLine("FN:${vcfEscape(contact.displayName)}")
            builder.appendLine("N:${vcfEscape(contact.displayName)};;;;")
            contact.phones.forEach { phone ->
                builder.appendLine("TEL;TYPE=CELL:${vcfEscape(phone)}")
            }
            builder.appendLine("END:VCARD")
        }
        return builder.toString()
    }

    /** CSV for generated numbers: name prefix + index, e.g. "ALKA 1". */
    fun generatedToCsv(namePrefix: String, numbers: List<String>): String {
        val builder = StringBuilder()
        builder.appendLine("Name,Phone")
        numbers.forEachIndexed { index, number ->
            builder.appendLine(
                listOf("$namePrefix ${index + 1}", number)
                    .joinToString(",") { csvEscape(it) }
            )
        }
        return builder.toString()
    }

    /** VCF for generated numbers: name prefix + index, e.g. "ALKA 1". */
    fun generatedToVcf(namePrefix: String, numbers: List<String>): String {
        val builder = StringBuilder()
        numbers.forEachIndexed { index, number ->
            val name = "$namePrefix ${index + 1}"
            builder.appendLine("BEGIN:VCARD")
            builder.appendLine("VERSION:3.0")
            builder.appendLine("FN:${vcfEscape(name)}")
            builder.appendLine("N:${vcfEscape(name)};;;;")
            builder.appendLine("TEL;TYPE=CELL:${vcfEscape(number)}")
            builder.appendLine("END:VCARD")
        }
        return builder.toString()
    }

    private fun csvEscape(value: String): String =
        if (value.any { it == ',' || it == '"' || it == '\n' }) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }

    private fun vcfEscape(value: String): String =
        value.replace("\\", "\\\\")
            .replace("\n", "\\n")
            .replace(",", "\\,")
            .replace(";", "\\;")
}
