package com.spendings.domain.cycle

import java.time.LocalDate
import java.time.YearMonth

/**
 * A salary cycle starts on payday and ends the day before the next payday.
 * When the month is shorter than the chosen day, payday is the last day of that month.
 */
data class SalaryCycle(
    val start: LocalDate,
    val endInclusive: LocalDate,
) {
    val id: String = start.toString()

    fun includes(date: LocalDate): Boolean {
        return !date.isBefore(start) && !date.isAfter(endInclusive)
    }

    fun shift(months: Int, payday: Int): SalaryCycle {
        val month = YearMonth.from(start).plusMonths(months.toLong())
        return fromStart(payDate(month, payday), payday)
    }

    companion object {
        const val DEFAULT_PAYDAY = 15
        const val MIN_PAYDAY = 1
        const val MAX_PAYDAY = 31

        fun containing(date: LocalDate, payday: Int = DEFAULT_PAYDAY): SalaryCycle {
            val day = normalize(payday)
            val thisStart = payDate(YearMonth.from(date), day)
            val start = if (!date.isBefore(thisStart)) {
                thisStart
            } else {
                payDate(YearMonth.from(date).minusMonths(1), day)
            }
            return fromStart(start, day)
        }

        fun cyclesBetween(
            origin: LocalDate,
            until: LocalDate,
            payday: Int = DEFAULT_PAYDAY,
        ): List<SalaryCycle> {
            if (until.isBefore(origin)) return emptyList()
            val result = ArrayList<SalaryCycle>()
            var cycle = containing(origin, payday)
            val last = containing(until, payday)
            var guard = 0
            while (!cycle.start.isAfter(last.start) && guard < 60) {
                result += cycle
                cycle = cycle.shift(1, payday)
                guard++
            }
            return result
        }

        fun recent(today: LocalDate, count: Int, payday: Int = DEFAULT_PAYDAY): List<SalaryCycle> {
            require(count > 0)
            val current = containing(today, payday)
            return List(count) { index -> current.shift(index - (count - 1), payday) }
        }

        /**
         * Rebuilds a cycle from a stored start date.
         * A start that still matches the current payday keeps the real range.
         * An older start keeps its own first day and closes with the cycle that contains it.
         */
        fun fromStoredId(cycleId: String, payday: Int = DEFAULT_PAYDAY): SalaryCycle? {
            val start = runCatching { LocalDate.parse(cycleId) }.getOrNull() ?: return null
            val aligned = containing(start, payday)
            if (aligned.start == start) return aligned
            val end = if (!start.isAfter(aligned.endInclusive)) aligned.endInclusive else start
            return SalaryCycle(start, end)
        }

        fun payDate(month: YearMonth, payday: Int): LocalDate {
            val day = normalize(payday)
            return month.atDay(minOf(day, month.lengthOfMonth()))
        }

        private fun fromStart(start: LocalDate, payday: Int): SalaryCycle {
            val next = payDate(YearMonth.from(start).plusMonths(1), payday)
            return SalaryCycle(start, next.minusDays(1))
        }

        private fun normalize(payday: Int): Int = payday.coerceIn(MIN_PAYDAY, MAX_PAYDAY)
    }
}
