package com.spendings.domain.cycle

import java.time.LocalDate

/**
 * A salary cycle runs from the 15th of a month through the 14th of the next month.
 * The 15th belongs to the new cycle. The 14th closes the previous one.
 */
data class SalaryCycle(
    val start: LocalDate,
    val endInclusive: LocalDate,
) {
    val id: String = start.toString()

    fun shift(months: Int): SalaryCycle = containing(start.plusMonths(months.toLong()))

    companion object {
        const val PAYDAY = 15

        fun containing(date: LocalDate): SalaryCycle {
            val start = if (date.dayOfMonth >= PAYDAY) {
                date.withDayOfMonth(PAYDAY)
            } else {
                date.minusMonths(1).withDayOfMonth(PAYDAY)
            }
            val endInclusive = start.plusMonths(1).withDayOfMonth(PAYDAY - 1)
            return SalaryCycle(start, endInclusive)
        }

        fun cyclesBetween(origin: LocalDate, until: LocalDate): List<SalaryCycle> {
            if (until.isBefore(origin)) return emptyList()
            val result = ArrayList<SalaryCycle>()
            var cycle = containing(origin)
            val last = containing(until)
            var guard = 0
            while (!cycle.start.isAfter(last.start) && guard < 60) {
                result += cycle
                cycle = cycle.shift(1)
                guard++
            }
            return result
        }

        fun recent(today: LocalDate, count: Int): List<SalaryCycle> {
            require(count > 0)
            val current = containing(today)
            return List(count) { index -> current.shift(index - (count - 1)) }
        }
    }
}
