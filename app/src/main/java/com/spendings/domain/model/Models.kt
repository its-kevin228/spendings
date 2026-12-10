package com.spendings.domain.model

import java.time.LocalDate

const val DEFAULT_SALARY = 150_000L
const val DEFAULT_MINIMUM_SAVINGS = 60_000L
const val DEFAULT_SAVINGS_GOAL = 500_000L
const val MAX_MONEY = 999_999_999L

enum class ExpenseCategory {
    FUEL,
    FOOD,
    SUBSCRIPTIONS,
    CLOTHING,
    OUTINGS,
    HEALTH,
    LEISURE,
    PERSONAL,
    UNEXPECTED,
    OTHER,
}

enum class SavingsKind {
    RESERVED,
    EXTRA,
}

enum class BudgetStatus {
    Healthy,
    Warning,
    Over,
}

enum class SeriesKind {
    EXPENSES,
    SAVINGS,
}

data class UserSettings(
    val monthlySalary: Long = DEFAULT_SALARY,
    val minimumSavings: Long = DEFAULT_MINIMUM_SAVINGS,
    val savingsGoal: Long = DEFAULT_SAVINGS_GOAL,
    val payday: Int = 15,
    val language: String = "system",
    val trackingSince: LocalDate? = null,
)

data class Expense(
    val id: Long,
    val amount: Long,
    val category: ExpenseCategory,
    val date: LocalDate,
    val note: String,
    val cycleId: String,
)

data class SavingsEntry(
    val id: Long,
    val amount: Long,
    val date: LocalDate,
    val cycleId: String,
    val kind: SavingsKind,
)

data class ExpenseDraft(
    val amount: Long,
    val category: ExpenseCategory,
    val date: LocalDate,
    val note: String,
)

sealed interface FinanceFailure {
    data object InvalidAmount : FinanceFailure
    data object FutureDate : FinanceFailure
    data object SalaryNotPositive : FinanceFailure
    data object SavingsNegative : FinanceFailure
    data object SavingsExceedSalary : FinanceFailure
    data object GoalNotPositive : FinanceFailure
    data object InvalidPayday : FinanceFailure
    data object PaydayAlreadyReceived : FinanceFailure
}

enum class Completion {
    Expense,
    ExpenseUpdated,
    Settings,
    Savings,
    SavingsUpdated,
    Payday,
}
