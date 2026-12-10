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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun SpendingScreen(
    snapshot: FinanceSnapshot?,
    onBack: () -> Unit,
    onMenu: () -> Unit,
    onAdd: (LocalDate) -> Unit,
    onEdit: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onSelectedDay: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var monthId by rememberSaveable { mutableStateOf(YearMonth.now().toString()) }
    var selectedEpoch by rememberSaveable { mutableLongStateOf(LocalDate.now().toEpochDay()) }
    LaunchedEffect(selectedEpoch) { onSelectedDay(selectedEpoch) }
    if (snapshot == null) {
        LoadingPane(modifier)
        return
    }
    val today = snapshot.today
    val locale = currentLocale()
    val selected = LocalDate.ofEpochDay(selectedEpoch).let { day ->
        if (day.isAfter(today)) today else day
    }
    val month = runCatching { YearMonth.parse(monthId) }.getOrDefault(YearMonth.from(today))
        .let { shown -> if (shown.isAfter(YearMonth.from(today))) YearMonth.from(today) else shown }
    val dayExpenses = snapshot.expenses
        .filter { it.date == selected }
        .sortedByDescending { it.id }
    val points = snapshot.cycleSeries(SeriesKind.EXPENSES).map { (cycle, amount) ->
        ChartPoint(formatMonthShort(cycle.start, locale), amount)
    }
    val totals = snapshot.expenses
        .filter { YearMonth.from(it.date) == month }
        .groupBy { it.date }
        .mapValues { (_, items) -> items.sumOf { it.amount } }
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
        Spacer(Modifier.height(8.dp))
        QuietCard {
            MonthCalendar(
                month = month,
                selected = selected,
                today = today,
                totals = totals,
                locale = locale,
                onMonth = { next ->
                    monthId = next.toString()
                    val inMonth = YearMonth.from(selected) == next
                    val nextDay = when {
                        inMonth -> selected
                        next == YearMonth.from(today) -> today
                        else -> next.atEndOfMonth()
                    }
                    selectedEpoch = nextDay.toEpochDay()
                },
                onSelect = { selectedEpoch = it.toEpochDay() },
            )
        }
        Spacer(Modifier.height(16.dp))
        SectionLabel(formatExpenseDate(selected, locale))
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.day_spent, formatFcfa(dayExpenses.sumOf { it.amount })),
            color = SpendingsColors.TextSecondary,
            fontFamily = Manrope,
            fontSize = 13.sp,
        )
        Spacer(Modifier.height(12.dp))
        if (dayExpenses.isEmpty()) {
            QuietCard {
                Text(
                    text = stringResource(R.string.no_expenses_day),
                    color = SpendingsColors.TextPrimary,
                    fontFamily = Manrope,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.no_expenses_day_hint),
                    color = SpendingsColors.TextSecondary,
                    fontFamily = Manrope,
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(16.dp))
                PrimaryButton(
                    text = stringResource(R.string.add_expense_action),
                    onClick = { onAdd(selected) },
                )
            }
        } else {
            PrimaryButton(
                text = stringResource(R.string.add_expense_action),
                onClick = { onAdd(selected) },
            )
            Spacer(Modifier.height(12.dp))
            dayExpenses.forEachIndexed { index, expense ->
                if (index > 0) Spacer(Modifier.height(8.dp))
                ExpenseRow(expense, locale, onEdit, onDelete)
            }
        }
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
        Spacer(Modifier.height(18.dp))
        SpendingCurve(
            points = points,
            description = stringResource(R.string.chart_expenses_cd),
        )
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
