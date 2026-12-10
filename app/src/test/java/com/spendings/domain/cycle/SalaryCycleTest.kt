package com.spendings.domain.cycle

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SalaryCycleTest {
    @Test
    fun decemberTenthBelongsToTheNovemberCycle() {
        val cycle = SalaryCycle.containing(LocalDate.of(2026, 12, 10))
        assertEquals(LocalDate.of(2026, 11, 15), cycle.start)
        assertEquals(LocalDate.of(2026, 12, 14), cycle.endInclusive)
    }

    @Test
    fun paydayOpensTheNewCycle() {
        val cycle = SalaryCycle.containing(LocalDate.of(2026, 12, 15))
        assertEquals(LocalDate.of(2026, 12, 15), cycle.start)
        assertEquals(LocalDate.of(2027, 1, 14), cycle.endInclusive)
    }

    @Test
    fun fourteenthClosesThePreviousCycleAcrossTheYear() {
        val cycle = SalaryCycle.containing(LocalDate.of(2027, 1, 14))
        assertEquals(LocalDate.of(2026, 12, 15), cycle.start)
        assertEquals(LocalDate.of(2027, 1, 14), cycle.endInclusive)
    }

    @Test
    fun februaryIsCoveredInALeapYear() {
        val before = SalaryCycle.containing(LocalDate.of(2028, 2, 14))
        assertEquals(LocalDate.of(2028, 1, 15), before.start)
        assertEquals(LocalDate.of(2028, 2, 14), before.endInclusive)

        val leapDay = SalaryCycle.containing(LocalDate.of(2028, 2, 29))
        assertEquals(LocalDate.of(2028, 2, 15), leapDay.start)
        assertEquals(LocalDate.of(2028, 3, 14), leapDay.endInclusive)
    }

    @Test
    fun cyclesBetweenIncludesEveryPaydayUntilToday() {
        val cycles = SalaryCycle.cyclesBetween(
            LocalDate.of(2026, 11, 20),
            LocalDate.of(2027, 1, 20),
        )
        assertEquals(
            listOf(
                LocalDate.of(2026, 11, 15),
                LocalDate.of(2026, 12, 15),
                LocalDate.of(2027, 1, 15),
            ),
            cycles.map { it.start },
        )
    }

    @Test
    fun recentCyclesEndOnTheCurrentCycle() {
        val cycles = SalaryCycle.recent(LocalDate.of(2026, 12, 10), 6)
        assertEquals(6, cycles.size)
        assertEquals(LocalDate.of(2026, 6, 15), cycles.first().start)
        assertEquals(LocalDate.of(2026, 11, 15), cycles.last().start)
        assertTrue(cycles.zipWithNext().all { (previous, next) -> next.start.isAfter(previous.start) })
    }
}
