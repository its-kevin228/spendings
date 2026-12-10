package com.spendings.ui.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spendings.R
import com.spendings.domain.finance.FinanceSnapshot
import com.spendings.domain.model.SeriesKind
import com.spendings.ui.components.ChartPoint
import com.spendings.ui.components.IconBubble
import com.spendings.ui.components.LoadingPane
import com.spendings.ui.components.MoneyText
import com.spendings.ui.components.MonthBars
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
import com.spendings.util.formatFcfa
import com.spendings.util.formatMonthShort

@Composable
fun StatisticsScreen(
    snapshot: FinanceSnapshot?,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (snapshot == null) {
        LoadingPane(modifier)
        return
    }
    val locale = currentLocale()
    val months = snapshot.cycleSeries(SeriesKind.EXPENSES).map { (cycle, amount) ->
        ChartPoint(formatMonthShort(cycle.start, locale), amount)
    }
    val savings = snapshot.cycleSeries(SeriesKind.SAVINGS).map { (cycle, amount) ->
        ChartPoint(formatMonthShort(cycle.start, locale), amount)
    }
    val categories = snapshot.categoryTotals()
    val largest = categories.maxOfOrNull { it.second } ?: 1L
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 28.dp),
    ) {
        ScreenHeader(
            title = stringResource(R.string.statistics),
            onMenu = onMenu,
            menuIcon = Icons.Outlined.MoreVert,
            menuDescription = stringResource(R.string.menu_cd),
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryTile(
                label = stringResource(R.string.total_expenses),
                value = formatFcfa(snapshot.totalExpenses),
                hint = null,
                modifier = Modifier.weight(1f),
            )
            SummaryTile(
                label = stringResource(R.string.daily_average),
                value = formatFcfa(snapshot.dailyAverage),
                hint = stringResource(R.string.daily_average_hint),
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(22.dp))
        SectionLabel(stringResource(R.string.expenses_by_month))
        Spacer(Modifier.height(12.dp))
        QuietCard {
            MonthBars(
                points = months,
                description = stringResource(R.string.chart_months_cd),
            )
        }
        Spacer(Modifier.height(22.dp))
        SectionLabel(stringResource(R.string.by_category))
        Spacer(Modifier.height(12.dp))
        QuietCard {
            if (categories.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_category_data),
                    color = SpendingsColors.TextSecondary,
                    fontFamily = Manrope,
                    fontSize = 14.sp,
                )
            } else {
                categories.forEachIndexed { index, (category, amount) ->
                    if (index > 0) Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth()) {
                        IconBubble(icon = category.icon(), bubble = 36.dp)
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Row {
                                Text(
                                    text = stringResource(category.labelRes()),
                                    modifier = Modifier.weight(1f),
                                    color = SpendingsColors.TextPrimary,
                                    fontFamily = Manrope,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                )
                                Text(
                                    text = formatFcfa(amount),
                                    color = SpendingsColors.TextPrimary,
                                    fontFamily = Manrope,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            ProgressTrack(amount.toFloat() / largest.toFloat())
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(22.dp))
        SectionLabel(stringResource(R.string.savings_evolution))
        Spacer(Modifier.height(12.dp))
        QuietCard {
            SpendingCurve(
                points = savings,
                description = stringResource(R.string.chart_savings_cd),
            )
        }
    }
}

@Composable
private fun SummaryTile(
    label: String,
    value: String,
    hint: String?,
    modifier: Modifier = Modifier,
) {
    QuietCard(modifier = modifier) {
        Text(
            text = label,
            color = SpendingsColors.TextSecondary,
            fontFamily = Manrope,
            fontSize = 12.sp,
        )
        Spacer(Modifier.height(8.dp))
        MoneyText(text = value, size = 16.sp)
        if (hint != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = hint,
                color = SpendingsColors.TextSecondary,
                fontFamily = Manrope,
                fontSize = 11.sp,
            )
        }
    }
}
