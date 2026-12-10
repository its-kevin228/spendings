package com.spendings.ui

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Nightlife
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.ui.graphics.vector.ImageVector
import com.spendings.R
import com.spendings.domain.model.ExpenseCategory
import com.spendings.domain.model.FinanceFailure

@StringRes
fun ExpenseCategory.labelRes(): Int = when (this) {
    ExpenseCategory.FUEL -> R.string.cat_fuel
    ExpenseCategory.FOOD -> R.string.cat_food
    ExpenseCategory.SUBSCRIPTIONS -> R.string.cat_subscriptions
    ExpenseCategory.CLOTHING -> R.string.cat_clothing
    ExpenseCategory.OUTINGS -> R.string.cat_outings
    ExpenseCategory.HEALTH -> R.string.cat_health
    ExpenseCategory.LEISURE -> R.string.cat_leisure
    ExpenseCategory.PERSONAL -> R.string.cat_personal
    ExpenseCategory.UNEXPECTED -> R.string.cat_unexpected
    ExpenseCategory.OTHER -> R.string.cat_other
}

fun ExpenseCategory.icon(): ImageVector = when (this) {
    ExpenseCategory.FUEL -> Icons.Outlined.LocalGasStation
    ExpenseCategory.FOOD -> Icons.Outlined.Restaurant
    ExpenseCategory.SUBSCRIPTIONS -> Icons.Outlined.Subscriptions
    ExpenseCategory.CLOTHING -> Icons.Outlined.Checkroom
    ExpenseCategory.OUTINGS -> Icons.Outlined.Nightlife
    ExpenseCategory.HEALTH -> Icons.Outlined.MedicalServices
    ExpenseCategory.LEISURE -> Icons.Outlined.SportsEsports
    ExpenseCategory.PERSONAL -> Icons.Outlined.ShoppingBag
    ExpenseCategory.UNEXPECTED -> Icons.Outlined.ReportProblem
    ExpenseCategory.OTHER -> Icons.Outlined.Category
}

@StringRes
fun FinanceFailure.messageRes(): Int = when (this) {
    FinanceFailure.InvalidAmount -> R.string.invalid_amount
    FinanceFailure.FutureDate -> R.string.future_date
    FinanceFailure.SalaryNotPositive -> R.string.salary_not_positive
    FinanceFailure.SavingsNegative -> R.string.savings_negative
    FinanceFailure.SavingsExceedSalary -> R.string.savings_exceed_salary
    FinanceFailure.GoalNotPositive -> R.string.goal_not_positive
    FinanceFailure.InvalidPayday -> R.string.invalid_payday
    FinanceFailure.PaydayAlreadyReceived -> R.string.payday_already
}
