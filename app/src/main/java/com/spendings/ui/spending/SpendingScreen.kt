package com.spendings.ui.spending

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spendings.R
import com.spendings.domain.finance.FinanceSnapshot
import com.spendings.domain.finance.usedFraction
import com.spendings.domain.model.Expense
import com.spendings.domain.model.SeriesKind
import com.spendings.ui.components.ChartPoint
import com.spendings.ui.components.IconBubble
import com.spendings.ui.components.LoadingPane
import com.spendings.ui.components.MoneyText
import com.spendings.ui.components.PrimaryButton
import com.spendings.ui.components.ProgressTrack
import com.spendings.ui.components.QuietCard
import com.spendings.ui.components.ScreenHeader
import com.spendings.ui.components.SectionLabel
import com.spendings.ui.components.SpendingCurve
import com.spendings.ui.currentLocale
import com.spendings.ui.icon
import com.spendings.ui.labelRes
import com.spendings.ui.theme.Manrope
import com.spendings.ui.theme.SpendingsColors
import com.spendings.util.formatDayMonth
import com.spendings.util.formatExpenseDate
import com.spendings.util.formatFcfa
import com.spendings.util.formatMonthShort

@Composable
fun SpendingScreen(
    snapshot: FinanceSnapshot?,
    onBack: () -> Unit,
    onMenu: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (snapshot == null) {
        LoadingPane(modifier)
        return
    }
    val locale = currentLocale()
    val points = snapshot.cycleSeries(SeriesKind.EXPENSES).map { (cycle, amount) ->
        ChartPoint(formatMonthShort(cycle.start, locale), amount)
    }
    val expenses = snapshot.expenses.sortedWith(
        compareByDescending<Expense> { it.date }.thenByDescending { it.id },
    )
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 28.dp),
    ) {
        ScreenHeader(
            title = stringResource(R.string.my_expenses),
            centered = true,
            onBack = onBack,
            backDescription = stringResource(R.string.back_cd),
            onMenu = onMenu,
            menuIcon = Icons.Outlined.MoreVert,
            menuDescription = stringResource(R.string.menu_cd),
        )
        Spacer(Modifier.height(12.dp))
        SpendingCurve(
            points = points,
            description = stringResource(R.string.chart_expenses_cd),
        )
        Spacer(Modifier.height(18.dp))
        QuietCard {
            Text(
                text = stringResource(R.string.budget_remaining),
                color = SpendingsColors.TextSecondary,
                fontFamily = Manrope,
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(8.dp))
            MoneyText(
                text = formatFcfa(snapshot.balance),
                size = 32.sp,
                color = when (snapshot.status) {
                    com.spendings.domain.model.BudgetStatus.Healthy -> SpendingsColors.TextPrimary
                    com.spendings.domain.model.BudgetStatus.Warning -> SpendingsColors.Alert
                    com.spendings.domain.model.BudgetStatus.Over -> SpendingsColors.Error
                },
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(
                    R.string.cycle_range,
                    formatDayMonth(snapshot.currentCycle.start, locale),
                    formatDayMonth(snapshot.currentCycle.endInclusive, locale),
                ),
                color = SpendingsColors.TextSecondary,
                fontFamily = Manrope,
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(14.dp))
            ProgressTrack(usedFraction(snapshot.budget, snapshot.balance))
        }
        Spacer(Modifier.height(22.dp))
        SectionLabel(stringResource(R.string.history))
        Spacer(Modifier.height(12.dp))
        if (expenses.isEmpty()) {
            QuietCard {
                Text(
                    text = stringResource(R.string.empty_expenses),
                    color = SpendingsColors.TextPrimary,
                    fontFamily = Manrope,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.empty_expenses_hint),
                    color = SpendingsColors.TextSecondary,
                    fontFamily = Manrope,
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(16.dp))
                PrimaryButton(text = stringResource(R.string.add_expense_action), onClick = onAdd)
            }
        } else {
            expenses.forEachIndexed { index, expense ->
                if (index > 0) Spacer(Modifier.height(8.dp))
                ExpenseRow(expense, locale, onEdit, onDelete)
            }
        }
    }
}

@Composable
private fun ExpenseRow(
    expense: Expense,
    locale: java.util.Locale,
    onEdit: (Long) -> Unit,
    onDelete: (Long) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(SpendingsColors.Card)
            .border(1.dp, SpendingsColors.Border, RoundedCornerShape(22.dp))
            .clickable(role = Role.Button, onClick = { onEdit(expense.id) })
            .padding(start = 12.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBubble(icon = expense.category.icon(), bubble = 42.dp)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(
                text = stringResource(expense.category.labelRes()),
                color = SpendingsColors.TextPrimary,
                fontFamily = Manrope,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = formatExpenseDate(expense.date, locale),
                color = SpendingsColors.TextSecondary,
                fontFamily = Manrope,
                fontSize = 12.sp,
            )
            if (expense.note.isNotBlank()) {
                Text(
                    text = expense.note,
                    color = SpendingsColors.TextSecondary,
                    fontFamily = Manrope,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Text(
            text = formatFcfa(expense.amount),
            color = SpendingsColors.TextPrimary,
            fontFamily = Manrope,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
        )
        Box(
            Modifier
                .padding(start = 4.dp)
                .size(40.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = { onEdit(expense.id) }),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = stringResource(R.string.edit_cd),
                tint = SpendingsColors.TextSecondary,
                modifier = Modifier.size(18.dp),
            )
        }
        Box(
            Modifier
                .padding(start = 4.dp)
                .size(40.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = { onDelete(expense.id) }),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Delete,
                contentDescription = stringResource(R.string.delete_cd),
                tint = SpendingsColors.TextSecondary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
