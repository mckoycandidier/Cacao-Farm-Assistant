package com.cacaofarm.assistant.util

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

fun newUuid(): String = UUID.randomUUID().toString()

fun nowMillis(): Long = System.currentTimeMillis()

fun formatDate(millis: Long, pattern: String = "MMM d, yyyy"): String {
    if (millis <= 0L) return "—"
    return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(millis))
}

fun formatShortDate(millis: Long): String = formatDate(millis, "MMM d")

fun formatMonthYear(millis: Long): String = formatDate(millis, "MMM yyyy")

fun formatDateTime(millis: Long): String = formatDate(millis, "MMM d, yyyy h:mm a")

fun startOfMonthMillis(year: Int, monthZeroBased: Int): Long {
    return Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, monthZeroBased)
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

fun endOfMonthMillis(year: Int, monthZeroBased: Int): Long {
    return Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, monthZeroBased)
        set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
    }.timeInMillis
}

fun currentYearAndMonth(): Pair<Int, Int> {
    val cal = Calendar.getInstance()
    return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
}

fun formatDecimal(value: Double, decimals: Int = 2): String {
    if (value.isNaN() || value.isInfinite()) return "0"
    val pattern = if (decimals <= 0) "#,##0" else "#,##0." + "#".repeat(decimals)
    return DecimalFormat(pattern).format(value)
}

fun formatFixed(value: Double, decimals: Int = 2): String {
    if (value.isNaN() || value.isInfinite()) return "0.00"
    return String.format(Locale.US, "%.${decimals}f", value)
}

fun currencySymbol(code: String): String = when (code.uppercase(Locale.US)) {
    "PHP" -> "₱"
    "USD" -> "$"
    "EUR" -> "€"
    "GBP" -> "£"
    "IDR" -> "Rp"
    "MYR" -> "RM"
    "SGD" -> "S$"
    else -> "$code "
}

/**
 * Formats integer minor currency units (centavos) safely without floating-point errors.
 */
fun formatMoney(minorUnits: Long, currencyCode: String = "PHP", showDecimals: Boolean = true): String {
    val symbol = currencySymbol(currencyCode)
    val negative = minorUnits < 0
    val absUnits = kotlin.math.abs(minorUnits)
    val major = absUnits / 100L
    val minor = absUnits % 100L
    val majorStr = DecimalFormat("#,##0").format(major)
    val sign = if (negative) "-" else ""
    return if (showDecimals) {
        "$sign$symbol$majorStr.${minor.toString().padStart(2, '0')}"
    } else {
        "$sign$symbol$majorStr"
    }
}

fun parseMoneyToMinor(input: String): Long? {
    val cleaned = input.trim().replace(",", "").replace(" ", "")
    if (cleaned.isEmpty()) return null
    val bd = cleaned.toBigDecimalOrNull() ?: return null
    return bd.multiply(java.math.BigDecimal(100)).setScale(0, java.math.RoundingMode.HALF_UP).toLong()
}

fun safeDiv(numerator: Double, denominator: Double): Double =
    if (denominator == 0.0 || numerator.isNaN() || denominator.isNaN()) 0.0 else numerator / denominator

fun safePercent(part: Double, total: Double): Double =
    if (total <= 0.0) 0.0 else (part / total) * 100.0
