package com.alkatel.app.data

import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.google.i18n.phonenumbers.Phonenumber
import java.util.Locale
import kotlin.math.pow
import kotlin.random.Random

/**
 * Number analysis + random sample generation built on Google libphonenumber.
 * Everything runs locally/offline; generated numbers are random samples that
 * merely follow the numbering plan of the chosen country/prefix.
 */
object NumberGenerator {

    private val util: PhoneNumberUtil get() = PhoneNumberUtil.getInstance()

    data class SampleInfo(
        /** Parsed number the generation is based on (sample or country example). */
        val phone: Phonenumber.PhoneNumber,
        val callingCode: Int,
        /** ISO region code detected for this number, e.g. "RU", "IR" (may be null). */
        val regionCode: String?,
        val countryNameFa: String,
        val flagEmoji: String,
        val typeLabelFa: String,
        /** Whether the sample itself is a valid number. */
        val isValid: Boolean,
        /** True when only a country code was given and an example number was used. */
        val fromCountryCodeOnly: Boolean,
        /** National significant number digits (after the calling code). */
        val nationalDigits: String,
        val e164: String
    ) {
        /** Default fixed digits: keep everything except the last 7 digits. */
        val defaultKeepDigits: Int
            get() = (nationalDigits.length - 7).coerceIn(0, maxKeepDigits)

        /** At least one digit must stay random. */
        val maxKeepDigits: Int
            get() = (nationalDigits.length - 1).coerceAtLeast(0)
    }

    /**
     * Analyses user input which may be a full sample number ("+79123456789")
     * or just a country calling code ("+7", "98"). Returns null when the
     * input cannot be understood at all.
     */
    fun analyze(rawInput: String): SampleInfo? {
        val input = rawInput.trim()
        if (input.isEmpty()) return null
        val digits = input.filter { it.isDigit() }
        if (digits.isEmpty()) return null

        // Pure country-code mode: short input that is a known calling code.
        if (digits.length <= 4) {
            val code = digits.toIntOrNull()
            if (code != null) {
                fromCallingCode(code)?.let { return it }
            }
            // Fall through: maybe it is a short national number; parsing will fail.
        }

        val parsed = parseInternational(input, digits) ?: return null
        return toSampleInfo(parsed, fromCountryCodeOnly = false)
    }

    private fun fromCallingCode(code: Int): SampleInfo? {
        val region = util.getRegionCodeForCountryCode(code)
        if (region.isNullOrBlank() || region == "ZZ") return null
        val example = try {
            util.getExampleNumberForType(region, PhoneNumberUtil.PhoneNumberType.MOBILE)
                ?: util.getExampleNumber(region)
        } catch (e: Exception) {
            null
        } ?: return null
        return toSampleInfo(example, fromCountryCodeOnly = true)
    }

    private fun parseInternational(input: String, digits: String): Phonenumber.PhoneNumber? {
        val candidates = listOf(
            input,
            if (input.startsWith("+")) input else "+$digits",
            if (digits.startsWith("00")) "+" + digits.drop(2) else "+$digits"
        ).distinct()
        for (candidate in candidates) {
            try {
                return util.parse(candidate, null)
            } catch (e: NumberParseException) {
                // try next candidate
            }
        }
        return null
    }

    private fun toSampleInfo(
        phone: Phonenumber.PhoneNumber,
        fromCountryCodeOnly: Boolean
    ): SampleInfo {
        val region = try {
            util.getRegionCodeForNumber(phone)
        } catch (e: Exception) {
            null
        }
        val national = try {
            util.getNationalSignificantNumber(phone)
        } catch (e: Exception) {
            phone.nationalNumber.toString()
        }
        return SampleInfo(
            phone = phone,
            callingCode = phone.countryCode,
            regionCode = region,
            countryNameFa = countryNameFa(region),
            flagEmoji = flagEmoji(region),
            typeLabelFa = typeLabelFa(util.getNumberType(phone)),
            isValid = util.isValidNumber(phone),
            fromCountryCodeOnly = fromCountryCodeOnly,
            nationalDigits = national,
            e164 = util.format(phone, PhoneNumberUtil.PhoneNumberFormat.E164)
        )
    }

    /**
     * Generates [count] unique, valid numbers keeping the calling code and
     * the first [keepDigits] national digits of the sample fixed, randomising
     * the rest. Returns E.164 strings; may return fewer than [count] if the
     * remaining digit space is smaller or validation keeps rejecting.
     * Call from a background dispatcher for large counts.
     */
    fun generate(info: SampleInfo, keepDigits: Int, count: Int): List<String> {
        val national = info.nationalDigits
        val keep = keepDigits.coerceIn(0, info.maxKeepDigits)
        val fixedPrefix = national.take(keep)
        val randomLength = national.length - keep
        if (randomLength <= 0 || count <= 0) return emptyList()

        val space = 10.0.pow(randomLength).toLong()
        val target = minOf(count.toLong(), space).toInt()
        val results = LinkedHashSet<String>(target)
        val maxAttempts = target * 100 + 5000
        var attempts = 0
        val random = Random.Default

        while (results.size < target && attempts < maxAttempts) {
            attempts++
            val suffix = buildString(randomLength) {
                repeat(randomLength) { append('0' + random.nextInt(10)) }
            }
            val candidate = "+${info.callingCode}$fixedPrefix$suffix"
            if (candidate in results) continue
            val parsed = try {
                util.parse(candidate, null)
            } catch (e: NumberParseException) {
                continue
            }
            if (util.isValidNumber(parsed)) {
                results.add(util.format(parsed, PhoneNumberUtil.PhoneNumberFormat.E164))
            }
        }
        return results.toList()
    }

    /** Flag emoji for an ISO region code ("RU" -> 🇷🇺); 🌐 when unknown. */
    fun flagEmoji(regionCode: String?): String {
        if (regionCode == null || regionCode.length != 2) return "🌐"
        val upper = regionCode.uppercase(Locale.ROOT)
        if (!upper.all { it in 'A'..'Z' }) return "🌐"
        val first = Character.toChars(0x1F1E6 + (upper[0] - 'A'))
        val second = Character.toChars(0x1F1E6 + (upper[1] - 'A'))
        return String(first) + String(second)
    }

    /** Persian country name for a region code, falling back to English/code. */
    fun countryNameFa(regionCode: String?): String {
        if (regionCode.isNullOrBlank() || regionCode == "ZZ") return "نامشخص"
        val locale = Locale.Builder().setRegion(regionCode).build()
        val fa = locale.getDisplayCountry(Locale.forLanguageTag("fa"))
        if (!fa.isNullOrBlank() && fa != regionCode) return fa
        val en = locale.getDisplayCountry(Locale.ENGLISH)
        return if (!en.isNullOrBlank()) en else regionCode
    }

    /** Flag + Persian name for a calling code, e.g. "+7" -> "🇷🇺 روسیه". */
    fun describeCallingCode(code: Int): String {
        val region = util.getRegionCodeForCountryCode(code)
        return "${flagEmoji(region)} ${countryNameFa(region)}"
    }

    fun flagForCallingCode(code: Int): String =
        flagEmoji(util.getRegionCodeForCountryCode(code))

    fun countryNameForCallingCode(code: Int): String =
        countryNameFa(util.getRegionCodeForCountryCode(code))

    /**
     * Flag for an arbitrary stored contact number, using the region
     * libphonenumber detects for that specific number (so +7 numbers show
     * 🇷🇺 or 🇰🇿 as appropriate). Returns 🌐 when undeterminable.
     */
    fun flagForPhoneNumber(rawNumber: String): String {
        val digits = rawNumber.filter { it.isDigit() }
        if (digits.isEmpty()) return "🌐"
        val candidate = when {
            rawNumber.trim().startsWith("+") -> "+$digits"
            digits.startsWith("00") -> "+" + digits.drop(2)
            else -> return "🌐"
        }
        return try {
            val parsed = util.parse(candidate, null)
            flagEmoji(util.getRegionCodeForNumber(parsed))
        } catch (e: Exception) {
            "🌐"
        }
    }

    private fun typeLabelFa(type: PhoneNumberUtil.PhoneNumberType): String = when (type) {
        PhoneNumberUtil.PhoneNumberType.MOBILE -> "موبایل"
        PhoneNumberUtil.PhoneNumberType.FIXED_LINE -> "ثابت"
        PhoneNumberUtil.PhoneNumberType.FIXED_LINE_OR_MOBILE -> "ثابت یا موبایل"
        PhoneNumberUtil.PhoneNumberType.TOLL_FREE -> "رایگان (Toll-free)"
        PhoneNumberUtil.PhoneNumberType.PREMIUM_RATE -> "با نرخ ویژه"
        PhoneNumberUtil.PhoneNumberType.SHARED_COST -> "هزینه مشترک"
        PhoneNumberUtil.PhoneNumberType.VOIP -> "اینترنتی (VoIP)"
        PhoneNumberUtil.PhoneNumberType.PERSONAL_NUMBER -> "شماره شخصی"
        PhoneNumberUtil.PhoneNumberType.PAGER -> "پیجر"
        PhoneNumberUtil.PhoneNumberType.UAN -> "شماره سازمانی"
        PhoneNumberUtil.PhoneNumberType.VOICEMAIL -> "پست صوتی"
        PhoneNumberUtil.PhoneNumberType.UNKNOWN -> "نامشخص"
    }
}
