package com.spendings.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

fun formatDayMonth(date: LocalDate, locale: Locale): String {
    return date.format(DateTimeFormatter.ofPattern("d MMMM", locale))
}

fun formatExpenseDate(date: LocalDate, locale: Locale): String {
    return date.format(DateTimeFormatter.ofPattern("d MMM yyyy", locale))
}

fun formatMonthShort(date: LocalDate, locale: Locale): String {
    return date.format(DateTimeFormatter.ofPattern("MMM", locale)).replace(".", "")
}
