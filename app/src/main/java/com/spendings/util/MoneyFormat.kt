package com.spendings.util

fun formatFcfa(amount: Long): String {
    val sign = if (amount < 0) "-" else ""
    val digits = kotlin.math.abs(amount).toString()
    val grouped = digits.reversed().chunked(3).joinToString(" ").reversed()
    return "$sign$grouped FCFA"
}

fun formatGroupedDigits(digits: String): String {
    if (digits.isEmpty()) return ""
    return digits.reversed().chunked(3).joinToString(" ").reversed()
}

fun formatCompact(amount: Long): String {
    val sign = if (amount < 0) "-" else ""
    val abs = kotlin.math.abs(amount)
    return when {
        abs >= 1_000_000L -> "$sign${abs / 1_000_000L} M"
        abs >= 1_000L -> "$sign${abs / 1_000L}k"
        else -> "$sign$abs"
    }
}

fun normalizeDigits(input: String, maxDigits: Int = 9): String {
    return input.filter(Char::isDigit).take(maxDigits).trimStart('0')
}

fun digitsToAmount(digits: String): Long = digits.toLongOrNull() ?: 0L
