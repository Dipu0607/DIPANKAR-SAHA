package com.example.util

import com.example.model.PhoneRecord
import com.example.model.WarrantyState
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object ImeiValidator {
    private val FIFTEEN_DIGIT_REGEX = Regex("(?<!\\d)(\\d{15})(?!\\d)")

    fun sanitizeDigits(input: String): String = input.filter { it.isDigit() }.take(15)

    fun isExactFifteenDigits(imei: String): Boolean =
        imei.length == 15 && imei.all { it.isDigit() }

    /**
     * Verifies standard 3GPP GSM IMEI Luhn check digit (15th digit).
     */
    fun isValidLuhn(imei: String): Boolean {
        if (!isExactFifteenDigits(imei)) return false
        var sum = 0
        for (i in 0 until 15) {
            var digit = imei[i] - '0'
            if (i % 2 == 1) {
                digit *= 2
                if (digit > 9) digit -= 9
            }
            sum += digit
        }
        return sum % 10 == 0
    }

    /**
     * Extracts a 15-digit IMEI from a raw scanned barcode payload (e.g. "IMEI: 356938035643809").
     * Prefers Luhn-valid 15-digit sequences when multiple candidates exist.
     */
    fun extractImeiFromBarcode(rawPayload: String?): String? {
        if (rawPayload.isNullOrBlank()) return null
        val cleaned = rawPayload.trim()
        val matches = FIFTEEN_DIGIT_REGEX.findAll(cleaned).map { it.groupValues[1] }.toList()
        if (matches.isNotEmpty()) {
            return matches.firstOrNull { isValidLuhn(it) } ?: matches.first()
        }
        val digitsOnly = cleaned.filter { it.isDigit() }
        if (digitsOnly.length == 15) return digitsOnly
        return null
    }

    fun formatImeiDisplay(imei: String): String {
        if (imei.length != 15) return imei
        return "${imei.substring(0, 6)} ${imei.substring(6, 8)} ${imei.substring(8, 14)} ${imei.substring(14, 15)}"
    }
}

object DateAndWarrantyUtils {
    private const val ISO_PATTERN = "yyyy-MM-dd"
    private const val DISPLAY_DATE_TIME = "dd MMM yyyy, hh:mm a"

    fun todayIso(): String {
        val sdf = SimpleDateFormat(ISO_PATTERN, Locale.US)
        return sdf.format(Date())
    }

    fun nowDisplayDateTime(): String {
        val sdf = SimpleDateFormat(DISPLAY_DATE_TIME, Locale.US)
        return sdf.format(Date())
    }

    fun formatTimestamp(timestamp: Timestamp?): String {
        val date = timestamp?.toDate() ?: return "Just now"
        val sdf = SimpleDateFormat(DISPLAY_DATE_TIME, Locale.US)
        return sdf.format(date)
    }

    fun addMonthsToIsoDate(startIso: String, months: Int): String? {
        val parsed = parseIsoDate(startIso) ?: return null
        val cal = Calendar.getInstance().apply {
            time = parsed
            add(Calendar.MONTH, months)
        }
        val sdf = SimpleDateFormat(ISO_PATTERN, Locale.US)
        return sdf.format(cal.time)
    }

    fun isValidIsoDateOrBlank(value: String): Boolean {
        if (value.isBlank()) return true
        return parseIsoDate(value.trim()) != null
    }

    fun evaluateWarranty(expiryDateIso: String?): Pair<WarrantyState, String> {
        if (expiryDateIso.isNullOrBlank()) {
            return WarrantyState.UNSPECIFIED to "Not recorded"
        }
        val expiry = parseIsoDate(expiryDateIso.trim())
            ?: return WarrantyState.UNSPECIFIED to expiryDateIso
        val todayCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffMillis = expiry.time - todayCal.timeInMillis
        val daysLeft = TimeUnit.MILLISECONDS.toDays(diffMillis)
        return when {
            daysLeft < 0 -> WarrantyState.EXPIRED to "Expired ${-daysLeft}d ago"
            daysLeft <= 30 -> WarrantyState.EXPIRING_SOON to "${daysLeft}d remaining"
            else -> WarrantyState.ACTIVE to "${daysLeft}d remaining"
        }
    }

    private fun parseIsoDate(raw: String): Date? {
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(raw)) return null
        return try {
            val sdf = SimpleDateFormat(ISO_PATTERN, Locale.US).apply { isLenient = false }
            sdf.parse(raw)
        } catch (_: Exception) {
            null
        }
    }
}

object CsvExporter {
    fun buildPhonesCsv(records: List<PhoneRecord>): String {
        val sb = StringBuilder()
        sb.appendLine(
            "IMEI,Brand,Model,Activation Status,Activation Date,Warranty Start Date,Warranty Expiry Date,Warranty Months,Information Source,Customer Name,Notes,Updated By"
        )
        records.forEach { rec ->
            sb.appendLine(
                listOf(
                    rec.imei,
                    rec.brand,
                    rec.model,
                    rec.resolvedStatus.displayLabel,
                    rec.activationDate.orEmpty(),
                    rec.warrantyStartDate.orEmpty(),
                    rec.warrantyExpiryDate.orEmpty(),
                    rec.warrantyMonths?.toString().orEmpty(),
                    rec.informationSource,
                    rec.customerName.orEmpty(),
                    rec.notes.orEmpty(),
                    rec.updatedByEmail.orEmpty()
                ).joinToString(",") { escapeCsv(it) }
            )
        }
        return sb.toString()
    }

    private fun escapeCsv(value: String): String {
        val clean = value.replace("\r", " ").replace("\n", " ")
        return if (clean.contains(",") || clean.contains("\"")) {
            "\"${clean.replace("\"", "\"\"")}\""
        } else {
            clean
        }
    }
}
