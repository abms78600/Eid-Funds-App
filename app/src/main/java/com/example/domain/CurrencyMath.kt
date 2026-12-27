package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Exact integer-paisa financial arithmetic (1 PKR = 100 paisas).
 * Avoids floating-point rounding drift across sums, edits, exports, and accounting summaries.
 */
object CurrencyMath {
    const val MAX_SINGLE_AMOUNT_PAISA = 100_000_000_000L // Rs 1,000,000,000.00
    private val HUNDRED = BigDecimal(100)
    private val integerFormatter = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US))
    private val decimalFormatter = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US))

    fun safeAdd(a: Long, b: Long): Long =
        try {
            Math.addExact(a, b)
        } catch (_: ArithmeticException) {
            MAX_SINGLE_AMOUNT_PAISA * 4
        }

    /**
     * Parses a user-entered PKR string into exact Long paisas.
     * Blank string resolves to 0L (zero amounts are valid).
     * Returns null when invalid, negative, more than 2 decimals, or above max bound.
     */
    fun parsePkrToPaisa(raw: String): Long? {
        val cleaned = raw.trim().replace(",", "").replace(" ", "")
        if (cleaned.isEmpty()) return 0L
        return try {
            val bd = BigDecimal(cleaned)
            if (bd.signum() < 0) return null
            if (bd.scale() > 2) return null
            val paisa = bd.multiply(HUNDRED).setScale(0, RoundingMode.UNNECESSARY).longValueExact()
            if (paisa > MAX_SINGLE_AMOUNT_PAISA) null else paisa
        } catch (_: Exception) {
            null
        }
    }

    /** Formats exact paisas as readable PKR text, e.g. `Rs 1,500` or `Rs 1,500.50`. */
    fun formatPkr(paisa: Long): String {
        val safePaisa = paisa.coerceAtLeast(0L)
        val whole = safePaisa / 100L
        val remainder = safePaisa % 100L
        return if (remainder == 0L) {
            "Rs ${integerFormatter.format(whole)}"
        } else {
            val bd = BigDecimal.valueOf(safePaisa).divide(HUNDRED, 2, RoundingMode.UNNECESSARY)
            "Rs ${decimalFormatter.format(bd)}"
        }
    }

    /** Formats exact paisas into plain editable numeric input string (no currency symbol or commas). */
    fun formatForInput(paisa: Long): String {
        if (paisa <= 0L) return ""
        val whole = paisa / 100L
        val remainder = paisa % 100L
        return if (remainder == 0L) {
            whole.toString()
        } else {
            BigDecimal.valueOf(paisa).divide(HUNDRED, 2, RoundingMode.UNNECESSARY).toPlainString()
        }
    }

    /** Formats exact paisas for CSV/PDF numeric cells. */
    fun formatPlainDecimal(paisa: Long): String {
        val whole = paisa / 100L
        val remainder = paisa % 100L
        return if (remainder == 0L) {
            whole.toString()
        } else {
            BigDecimal.valueOf(paisa).divide(HUNDRED, 2, RoundingMode.UNNECESSARY).toPlainString()
        }
    }

    /** Exact percentage using BigDecimal, rounded to 1 decimal place purely for display. */
    fun percentage(partPaisa: Long, totalPaisa: Long): Double {
        if (totalPaisa <= 0L || partPaisa <= 0L) return 0.0
        return BigDecimal.valueOf(partPaisa)
            .multiply(HUNDRED)
            .divide(BigDecimal.valueOf(totalPaisa), 1, RoundingMode.HALF_UP)
            .toDouble()
    }

    fun formatPercent(percent: Double): String {
        val bd = BigDecimal.valueOf(percent).setScale(1, RoundingMode.HALF_UP)
        val text = if (bd.remainder(BigDecimal.ONE).compareTo(BigDecimal.ZERO) == 0) {
            bd.toInt().toString()
        } else {
            bd.toPlainString()
        }
        return "$text%"
    }

    /** Computes complete AccountingSummary directly from live database records. */
    fun calculateSummary(records: List<ContributionRecord>): AccountingSummary {
        var masjid = 0L
        var qari = 0L
        var sufi = 0L
        var niamat = 0L
        var masjidDonors = 0
        var qariDonors = 0
        var sufiDonors = 0
        var niamatDonors = 0

        for (record in records) {
            masjid = safeAdd(masjid, record.masjidPaisa)
            qari = safeAdd(qari, record.qariPaisa)
            sufi = safeAdd(sufi, record.sufiRafiqPaisa)
            niamat = safeAdd(niamat, record.niamatPaisa)
            if (record.masjidPaisa > 0L) masjidDonors++
            if (record.qariPaisa > 0L) qariDonors++
            if (record.sufiRafiqPaisa > 0L) sufiDonors++
            if (record.niamatPaisa > 0L) niamatDonors++
        }

        val grandTotal = safeAdd(safeAdd(masjid, qari), safeAdd(sufi, niamat))

        val categories = listOf(
            CategorySummary(
                category = FundCategory.MASJID,
                amountPaisa = masjid,
                percentage = percentage(masjid, grandTotal),
                donorCount = masjidDonors
            ),
            CategorySummary(
                category = FundCategory.QARI,
                amountPaisa = qari,
                percentage = percentage(qari, grandTotal),
                donorCount = qariDonors
            ),
            CategorySummary(
                category = FundCategory.SUFI_RAFIQ,
                amountPaisa = sufi,
                percentage = percentage(sufi, grandTotal),
                donorCount = sufiDonors
            ),
            CategorySummary(
                category = FundCategory.NIAMAT,
                amountPaisa = niamat,
                percentage = percentage(niamat, grandTotal),
                donorCount = niamatDonors
            )
        )

        return AccountingSummary(
            masjidTotalPaisa = masjid,
            qariTotalPaisa = qari,
            sufiRafiqTotalPaisa = sufi,
            niamatTotalPaisa = niamat,
            grandTotalPaisa = grandTotal,
            totalPeople = records.size,
            categories = categories
        )
    }
}
