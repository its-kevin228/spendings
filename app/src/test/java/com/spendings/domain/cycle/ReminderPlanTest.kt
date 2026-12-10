package com.spendings.domain.cycle

import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderPlanTest {
    private val zone = ZoneId.of("UTC")

    @Test
    fun beforeTheThirteenthSchedulesTheCycleEndingReminder() {
        val plan = planNextReminder(at(2026, 12, 10, 5, 0))
        assertEquals(ReminderKind.CYCLE_ENDING, plan.kind)
        assertEquals(at(2026, 12, 13, 9, 0), plan.at)
    }

    @Test
    fun justBeforeNineOnTheThirteenthStaysOnThatMorning() {
        val plan = planNextReminder(at(2026, 12, 13, 8, 59))
        assertEquals(ReminderKind.CYCLE_ENDING, plan.kind)
        assertEquals(at(2026, 12, 13, 9, 0), plan.at)
    }

    @Test
    fun atNineOnTheThirteenthMovesToPayday() {
        val plan = planNextReminder(at(2026, 12, 13, 9, 0))
        assertEquals(ReminderKind.PAYDAY, plan.kind)
        assertEquals(at(2026, 12, 15, 9, 0), plan.at)
    }

    @Test
    fun theFourteenthPointsAtPayday() {
        val plan = planNextReminder(at(2026, 12, 14, 12, 0))
        assertEquals(ReminderKind.PAYDAY, plan.kind)
        assertEquals(at(2026, 12, 15, 9, 0), plan.at)
    }

    @Test
    fun paydayOnTheFirstRemindsOnThePenultimateDay() {
        val plan = planNextReminder(at(2026, 12, 10, 5, 0), payday = 1)
        assertEquals(ReminderKind.CYCLE_ENDING, plan.kind)
        assertEquals(at(2026, 12, 30, 9, 0), plan.at)
    }

    @Test
    fun paydayThirtyOneInFebruaryUsesTheRealLastDay() {
        val plan = planNextReminder(at(2026, 2, 10, 8, 0), payday = 31)
        assertEquals(ReminderKind.CYCLE_ENDING, plan.kind)
        assertEquals(at(2026, 2, 26, 9, 0), plan.at)
    }

    @Test
    fun afterPaydayTheNextReminderIsTheFollowingThirteenth() {
        val plan = planNextReminder(at(2026, 12, 15, 9, 0))
        assertEquals(ReminderKind.CYCLE_ENDING, plan.kind)
        assertEquals(at(2027, 1, 13, 9, 0), plan.at)
    }

    private fun at(year: Int, month: Int, day: Int, hour: Int, minute: Int): ZonedDateTime {
        return ZonedDateTime.of(year, month, day, hour, minute, 0, 0, zone)
    }
}
