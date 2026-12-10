package com.spendings.domain.finance

import com.spendings.domain.cycle.SalaryCycle
import com.spendings.domain.model.BudgetStatus
import com.spendings.domain.model.Expense
import com.spendings.domain.model.ExpenseCategory
import com.spendings.domain.model.SavingsEntry
import com.spendings.domain.model.SavingsKind
import com.spendings.domain.model.SeriesKind
import com.spendings.domain.model.UserSettings
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class FinanceMathTest {
    private val today = LocalDate.of(2026, 12, 10)
    private val cycle = SalaryCycle.containing(today)

    @Test
    fun balanceStaysAtZeroUntilPaydayIsReceived() {
        val snapshot = snapshot(expenses = emptyList(), savings = emptyList())
        assertEquals(false, snapshot.paydayReceived)
        assertEquals(0L, snapshot.budget)
        assertEquals(0L, snapshot.balance)
        assertEquals(BudgetStatus.Healthy, snapshot.status)
    }

    @Test
    fun openingBalanceIsSalaryMinusReservedSavings() {
        val snapshot = snapshot(expenses = emptyList(), savings = listOf(reserved(60_000)))
        assertEquals(90_000L, snapshot.budget)
        assertEquals(90_000L, snapshot.balance)
        assertEquals(60_000L, snapshot.totalSavings)
        assertEquals(60_000L, snapshot.cycleSavings)
        assertEquals(true, snapshot.minimumReached)
        assertEquals(BudgetStatus.Healthy, snapshot.status)
    }

    @Test
    fun expensesReduceTheBalanceAndLeaveReservedSavingsUntouched() {
        val snapshot = snapshot(
            expenses = listOf(expense(35_000, LocalDate.of(2026, 12, 2))),
            savings = listOf(reserved(60_000)),
        )
        assertEquals(35_000L, snapshot.spent)
        assertEquals(55_000L, snapshot.balance)
        assertEquals(60_000L, snapshot.reserved)
        assertEquals(60_000L, snapshot.totalSavings)
    }

    @Test
    fun extraSavingsLeaveTheSpendingBudgetAndIncreaseTotalSavings() {
        val snapshot = snapshot(
            expenses = emptyList(),
            savings = listOf(reserved(60_000), extra(10_000)),
        )
        assertEquals(90_000L, snapshot.budget)
        assertEquals(80_000L, snapshot.balance)
        assertEquals(true, snapshot.paydayReceived)
        assertEquals(60_000L, snapshot.reserved)
        assertEquals(70_000L, snapshot.totalSavings)
        assertEquals(10_000L, snapshot.extraThisCycle)
    }

    @Test
    fun overspendingDoesNotConsumeReservedSavings() {
        val snapshot = snapshot(
            expenses = listOf(expense(100_000, LocalDate.of(2026, 12, 8))),
            savings = listOf(reserved(60_000)),
        )
        assertEquals(-10_000L, snapshot.balance)
        assertEquals(BudgetStatus.Over, snapshot.status)
        assertEquals(60_000L, snapshot.reserved)
    }

    @Test
    fun warningStartsWhenEightyPercentOfTheBudgetIsUsed() {
        val warning = snapshot(
            expenses = listOf(expense(72_000, today)),
            savings = listOf(reserved(60_000)),
        )
        val healthy = snapshot(
            expenses = listOf(expense(71_999, today)),
            savings = listOf(reserved(60_000)),
        )
        assertEquals(18_000L, warning.balance)
        assertEquals(BudgetStatus.Warning, warning.status)
        assertEquals(BudgetStatus.Healthy, healthy.status)
    }

    @Test
    fun dailyAverageUsesElapsedDaysOfTheCurrentCycle() {
        val snapshot = snapshot(
            expenses = listOf(expense(26_000, today)),
            savings = listOf(reserved(60_000)),
        )
        assertEquals(26, daysElapsed(cycle, today))
        assertEquals(1_000L, snapshot.dailyAverage)
    }

    @Test
    fun anExpenseCountsFromItsDateWhenTheStoredCycleIsStale() {
        val stale = expense(2_000, LocalDate.of(2026, 12, 2)).copy(cycleId = "1999-01-01")
        val snapshot = snapshot(expenses = listOf(stale), savings = listOf(reserved(60_000)))
        assertEquals(2_000L, snapshot.spent)
        assertEquals(88_000L, snapshot.balance)
    }

    @Test
    fun seriesKeepsTheCurrentCycleLast() {
        val older = SalaryCycle.containing(LocalDate.of(2026, 10, 20))
        val snapshot = snapshot(
            expenses = listOf(
                expense(9_000, today),
                expense(4_000, older.start.plusDays(2)).copy(cycleId = older.id),
            ),
            savings = listOf(reserved(60_000)),
        )
        val series = snapshot.cycleSeries(SeriesKind.EXPENSES)
        assertEquals(6, series.size)
        assertEquals(cycle.id, series.last().first.id)
        assertEquals(9_000L, series.last().second)
        assertEquals(4_000L, series.first { it.first.id == older.id }.second)
    }

    private fun snapshot(expenses: List<Expense>, savings: List<SavingsEntry>): FinanceSnapshot {
        return FinanceSnapshot(
            today = today,
            settings = UserSettings(),
            currentCycle = cycle,
            expenses = expenses,
            savings = savings,
        )
    }

    private fun reserved(amount: Long) = SavingsEntry(
        id = 1,
        amount = amount,
        date = cycle.start,
        cycleId = cycle.id,
        kind = SavingsKind.RESERVED,
    )

    private fun extra(amount: Long) = SavingsEntry(
        id = 2,
        amount = amount,
        date = today,
        cycleId = cycle.id,
        kind = SavingsKind.EXTRA,
    )

    private fun expense(amount: Long, date: LocalDate) = Expense(
        id = amount,
        amount = amount,
        category = ExpenseCategory.FOOD,
        date = date,
        note = "",
        cycleId = SalaryCycle.containing(date).id,
    )
}
