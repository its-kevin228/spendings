package com.spendings.domain.cycle

import java.time.LocalTime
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
 * Next reminder is the sooner of the 13th at 09:00 (cycle almost over)
 * and the 15th at 09:00 (payday, reserved savings are set aside).
 * An instant that is not strictly after [now] moves to the following month,
 * so a worker that runs on time does not reschedule itself for the same slot.
 */
fun planNextReminder(now: ZonedDateTime): PlannedReminder {
    val ending = nextMonthDay(now, day = 13, kind = ReminderKind.CYCLE_ENDING)
    val payday = nextMonthDay(now, day = 15, kind = ReminderKind.PAYDAY)
    return if (ending.at.isBefore(payday.at)) ending else payday
}

private fun nextMonthDay(now: ZonedDateTime, day: Int, kind: ReminderKind): PlannedReminder {
    val time = LocalTime.of(9, 0)
    var date = now.toLocalDate().withDayOfMonth(day)
    var at = ZonedDateTime.of(date, time, now.zone)
    if (!at.isAfter(now)) {
        at = at.plusMonths(1).withDayOfMonth(day).withHour(9).withMinute(0).withSecond(0).withNano(0)
    }
    return PlannedReminder(at, kind)
}
