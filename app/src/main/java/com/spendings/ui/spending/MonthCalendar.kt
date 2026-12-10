package com.spendings.ui.spending

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spendings.R
import com.spendings.ui.components.CircleIconButton
import com.spendings.ui.theme.Manrope
import com.spendings.ui.theme.SpendingsColors
import com.spendings.util.formatFcfa
import com.spendings.util.formatMonthTitle
import com.spendings.util.formatWeekdayNarrow
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.WeekFields
import java.util.Locale

@Composable
fun MonthCalendar(
    month: YearMonth,
    selected: LocalDate,
    today: LocalDate,
    totals: Map<LocalDate, Long>,
    locale: Locale,
    onMonth: (YearMonth) -> Unit,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val first = WeekFields.of(locale).firstDayOfWeek
    val weekdays = List(7) { index -> first.plus(index.toLong()) }
    val leading = (month.atDay(1).dayOfWeek.value - first.value + 7) % 7
    val days = month.lengthOfMonth()
    val rows = (leading + days + 6) / 7
    val monthTotal = totals.values.sum()
    val canGoForward = month < YearMonth.from(today)
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleIconButton(
                icon = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                description = stringResource(R.string.previous_month),
                onClick = { onMonth(month.minusMonths(1)) },
            )
            Column(
                Modifier.weight(1f).padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = formatMonthTitle(month, locale),
                    color = SpendingsColors.TextPrimary,
                    fontFamily = Manrope,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                )
                Text(
                    text = stringResource(R.string.month_total, formatFcfa(monthTotal)),
                    color = if (monthTotal > 0L) SpendingsColors.Emerald else SpendingsColors.TextSecondary,
                    fontFamily = Manrope,
                    fontSize = 12.sp,
                )
            }
            if (canGoForward) {
                CircleIconButton(
                    icon = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    description = stringResource(R.string.next_month),
                    onClick = { onMonth(month.plusMonths(1)) },
                )
            } else {
                Box(Modifier.size(44.dp))
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp)) {
            weekdays.forEach { day ->
                Text(
                    text = formatWeekdayNarrow(day, locale),
                    modifier = Modifier.weight(1f),
                    color = SpendingsColors.TextSecondary,
                    fontFamily = Manrope,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
        repeat(rows) { row ->
            Row(Modifier.fillMaxWidth()) {
                repeat(7) { column ->
                    val dayNumber = row * 7 + column - leading + 1
                    Box(Modifier.weight(1f).height(52.dp).padding(2.dp)) {
                        if (dayNumber in 1..days) {
                            val date = month.atDay(dayNumber)
                            DayCell(
                                date = date,
                                amount = totals[date] ?: 0L,
                                selected = date == selected,
                                today = date == today,
                                future = date.isAfter(today),
                                onSelect = onSelect,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    amount: Long,
    selected: Boolean,
    today: Boolean,
    future: Boolean,
    onSelect: (LocalDate) -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    val background = if (selected) SpendingsColors.Emerald else SpendingsColors.BackgroundSecondary
    val numberColor = when {
        selected -> SpendingsColors.OnEmerald
        future -> SpendingsColors.TextSecondary.copy(alpha = 0.4f)
        else -> SpendingsColors.TextPrimary
    }
    val amountColor = if (selected) SpendingsColors.OnEmerald else SpendingsColors.Emerald
    Box(
        Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .background(background)
            .then(
                if (today && !selected) {
                    Modifier.border(1.dp, SpendingsColors.Emerald, shape)
                } else {
                    Modifier
                },
            )
            .semantics { this.selected = selected }
            .clickable(enabled = !future, role = Role.Button) { onSelect(date) },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = date.dayOfMonth.toString(),
                color = numberColor,
                fontFamily = Manrope,
                fontWeight = if (selected || today) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 13.sp,
            )
            if (amount > 0L) {
                Text(
                    text = compactAmount(amount),
                    color = amountColor,
                    fontFamily = Manrope,
                    fontWeight = FontWeight.Medium,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun compactAmount(amount: Long): String {
    if (amount < 1_000L) return amount.toString()
    val thousands = amount / 1_000L
    val tenth = (amount % 1_000L) / 100L
    return if (tenth == 0L) "${thousands}k" else "$thousands.${tenth}k"
}
