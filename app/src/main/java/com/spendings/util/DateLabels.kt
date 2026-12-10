package com.spendings.util

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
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

fun formatMonthTitle(month: YearMonth, locale: Locale): String {
    val name = month.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
    val titled = name.replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
    return "$titled ${month.year}"
}

fun formatWeekdayNarrow(day: DayOfWeek, locale: Locale): String {
    return day.getDisplayName(TextStyle.NARROW_STANDALONE, locale)
}
