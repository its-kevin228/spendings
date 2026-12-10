package com.spendings.domain.cycle

import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZonedDateTime

enum class ReminderKind {
    CYCLE_ENDING,
    PAYDAY,
}

data class PlannedReminder(
    val at: ZonedDateTime,
    val kind: ReminderKind,
)

/**
 * Next reminder is the sooner of 09:00 on the day before the cycle ends
 * and 09:00 on payday, when the reserved savings are set aside.
 * An instant that is not strictly after [now] moves forward,
 * so a worker that runs on time does not reschedule itself for the same slot.
 */
fun planNextReminder(
    now: ZonedDateTime,
    payday: Int = SalaryCycle.DEFAULT_PAYDAY,
): PlannedReminder {
    val ending = nextCycleEnding(now, payday)
    val paydayReminder = nextPayday(now, payday)
    return if (ending.at.isBefore(paydayReminder.at)) ending else paydayReminder
}

private fun nextPayday(now: ZonedDateTime, payday: Int): PlannedReminder {
    var month = YearMonth.from(now)
    var at = atNine(SalaryCycle.payDate(month, payday), now)
    repeat(36) {
        if (at.isAfter(now)) return PlannedReminder(at, ReminderKind.PAYDAY)
        month = month.plusMonths(1)
        at = atNine(SalaryCycle.payDate(month, payday), now)
    }
    return PlannedReminder(at, ReminderKind.PAYDAY)
}

private fun nextCycleEnding(now: ZonedDateTime, payday: Int): PlannedReminder {
    var cycle = SalaryCycle.containing(now.toLocalDate(), payday)
    var at = atNine(cycle.endInclusive.minusDays(1), now)
    repeat(36) {
        if (at.isAfter(now)) return PlannedReminder(at, ReminderKind.CYCLE_ENDING)
        cycle = cycle.shift(1, payday)
        at = atNine(cycle.endInclusive.minusDays(1), now)
    }
    return PlannedReminder(at, ReminderKind.CYCLE_ENDING)
}

private fun atNine(date: LocalDate, now: ZonedDateTime): ZonedDateTime {
    return ZonedDateTime.of(date, LocalTime.of(9, 0), now.zone)
}
