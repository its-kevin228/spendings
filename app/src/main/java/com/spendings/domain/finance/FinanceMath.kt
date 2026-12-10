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
import java.time.temporal.ChronoUnit

/**
 * Spending money is salary minus the reserved minimum.
 * Extra savings are an explicit transfer out of that spending budget.
 * Reserved savings are never reduced to cover an expense.
 */
fun spendingBudget(salary: Long, reserved: Long): Long = salary - reserved

fun remaining(salary: Long, reserved: Long, expenses: Long, extraSavings: Long): Long {
    return spendingBudget(salary, reserved) - expenses - extraSavings
}

fun budgetStatus(budget: Long, balance: Long): BudgetStatus {
    if (budget <= 0L || balance < 0L) return BudgetStatus.Over
    val used = budget - balance
    if (used * 100 >= budget * 80) return BudgetStatus.Warning
    return BudgetStatus.Healthy
}

fun usedFraction(budget: Long, balance: Long): Float {
    if (budget <= 0L) return 1f
    val used = budget - balance
    return (used.toFloat() / budget.toFloat()).coerceIn(0f, 1f)
}

fun daysElapsed(cycle: SalaryCycle, today: LocalDate): Int {
    val capped = when {
        today.isBefore(cycle.start) -> cycle.start
        today.isAfter(cycle.endInclusive) -> cycle.endInclusive
        else -> today
    }
    return (ChronoUnit.DAYS.between(cycle.start, capped) + 1).toInt().coerceAtLeast(1)
}

data class FinanceSnapshot(
    val today: LocalDate,
    val settings: UserSettings,
    val currentCycle: SalaryCycle,
    val expenses: List<Expense>,
    val savings: List<SavingsEntry>,
) {
    val currentExpenses: List<Expense> =
        expenses.filter { currentCycle.includes(it.date) }

    val spent: Long = currentExpenses.sumOf { it.amount }

    val reserved: Long = savings
        .filter { it.cycleId == currentCycle.id && it.kind == SavingsKind.RESERVED }
        .sumOf { it.amount }

    val paydayReceived: Boolean = savings.any {
        it.cycleId == currentCycle.id && it.kind == SavingsKind.RESERVED
    }

    val extraThisCycle: Long = savings
        .filter { it.cycleId == currentCycle.id && it.kind == SavingsKind.EXTRA }
        .sumOf { it.amount }

    val budget: Long = if (paydayReceived) {
        spendingBudget(settings.monthlySalary, reserved)
    } else {
        0L
    }

    val balance: Long = if (paydayReceived) {
        remaining(settings.monthlySalary, reserved, spent, extraThisCycle)
    } else {
        0L
    }

    val cycleSavings: Long = reserved + extraThisCycle

    val totalSavings: Long = savings.sumOf { it.amount }

    val minimumReached: Boolean =
        settings.minimumSavings <= 0L || cycleSavings >= settings.minimumSavings

    val status: BudgetStatus = if (paydayReceived) budgetStatus(budget, balance) else BudgetStatus.Healthy

    val totalExpenses: Long = expenses.sumOf { it.amount }

    val dailyAverage: Long = spent / daysElapsed(currentCycle, today)

    fun cycleSeries(kind: SeriesKind, count: Int = 6): List<Pair<SalaryCycle, Long>> {
        return SalaryCycle.recent(today, count, settings.payday).map { cycle ->
            val amount = when (kind) {
                SeriesKind.EXPENSES -> expenses.filter { cycle.includes(it.date) }.sumOf { it.amount }
                SeriesKind.SAVINGS -> savings.filter { it.cycleId == cycle.id }.sumOf { it.amount }
            }
            cycle to amount
        }
    }

    fun categoryTotals(): List<Pair<ExpenseCategory, Long>> {
        return expenses
            .groupBy { it.category }
            .map { (category, items) -> category to items.sumOf { it.amount } }
            .filter { it.second > 0L }
            .sortedByDescending { it.second }
    }

    fun savingsByCycle(): List<CycleSavings> {
        return savings
            .groupBy { it.cycleId }
            .mapNotNull { (cycleId, entries) ->
                val cycle = SalaryCycle.fromStoredId(cycleId, settings.payday) ?: return@mapNotNull null
                CycleSavings(
                    cycle = cycle,
                    reserved = entries.filter { it.kind == SavingsKind.RESERVED }.sumOf { it.amount },
                    extra = entries.filter { it.kind == SavingsKind.EXTRA }.sumOf { it.amount },
                    extraIds = entries.filter { it.kind == SavingsKind.EXTRA }.map { it.id },
                )
            }
            .sortedByDescending { it.cycle.start }
    }
}

data class CycleSavings(
    val cycle: SalaryCycle,
    val reserved: Long,
    val extra: Long,
    val extraIds: List<Long>,
) {
    val total: Long = reserved + extra
}
