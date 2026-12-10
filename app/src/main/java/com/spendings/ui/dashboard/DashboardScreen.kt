package com.spendings.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spendings.R
import com.spendings.domain.finance.FinanceSnapshot
import com.spendings.domain.finance.usedFraction
import com.spendings.domain.model.BudgetStatus
import com.spendings.ui.currentLocale
import com.spendings.ui.components.IconBubble
import com.spendings.ui.components.LeafMark
import com.spendings.ui.components.MoneyText
import com.spendings.ui.components.ProgressTrack
import com.spendings.ui.components.QuietCard
import com.spendings.ui.components.ScreenHeader
import com.spendings.ui.components.SectionLabel
import com.spendings.ui.theme.Manrope
import com.spendings.ui.theme.SpendingsColors
import com.spendings.util.formatDayMonth
import com.spendings.util.formatFcfa

@Composable
fun DashboardScreen(
    snapshot: FinanceSnapshot?,
    onDetails: () -> Unit,
    onMenu: () -> Unit,
    onSalary: () -> Unit,
    onSavings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (snapshot == null) {
        com.spendings.ui.components.LoadingPane(modifier)
        return
    }
    val locale = currentLocale()
    val cycle = stringResource(
        R.string.cycle_range,
        formatDayMonth(snapshot.currentCycle.start, locale),
        formatDayMonth(snapshot.currentCycle.endInclusive, locale),
    )
    val amountSize = if (LocalConfiguration.current.screenWidthDp < 360) 32.sp else 40.sp
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 28.dp),
    ) {
        ScreenHeader(
            title = stringResource(R.string.dashboard_title),
            onMenu = onMenu,
            menuIcon = Icons.Outlined.MoreVert,
            menuDescription = stringResource(R.string.menu_cd),
        )
        Spacer(Modifier.height(18.dp))
        BalanceCard(
            amount = formatFcfa(snapshot.balance),
            amountSize = amountSize,
            amountColor = snapshot.status.color(),
            cycle = cycle,
            onDetails = onDetails,
        )
        Spacer(Modifier.height(12.dp))
        BudgetCard(
            cycle = cycle,
            remaining = formatFcfa(snapshot.balance),
            spentLine = stringResource(
                R.string.spent_of,
                formatFcfa(snapshot.spent + snapshot.extraThisCycle),
                formatFcfa(snapshot.budget),
            ),
            fraction = usedFraction(snapshot.budget, snapshot.balance),
        )
        Spacer(Modifier.height(12.dp))
        SavingsCard(snapshot, onClick = onSavings)
        Spacer(Modifier.height(22.dp))
        SectionLabel(stringResource(R.string.distribution))
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            IncomeTile(
                amount = formatFcfa(snapshot.settings.monthlySalary),
                onClick = onSalary,
                modifier = Modifier.weight(1f),
            )
            SpentTile(
                amount = formatFcfa(snapshot.spent),
                onClick = onDetails,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BalanceCard(
    amount: String,
    amountSize: androidx.compose.ui.unit.TextUnit,
    amountColor: androidx.compose.ui.graphics.Color,
    cycle: String,
    onDetails: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(SpendingsColors.Card)
            .border(1.dp, SpendingsColors.Border, RoundedCornerShape(28.dp))
            .padding(20.dp),
    ) {
        LeafMark(
            Modifier
                .align(Alignment.CenterEnd)
                .size(width = 120.dp, height = 116.dp),
        )
        Column(Modifier.fillMaxWidth().padding(end = 72.dp)) {
                Text(
                    text = stringResource(R.string.available_balance),
                    color = SpendingsColors.TextSecondary,
                    fontFamily = Manrope,
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(8.dp))
                MoneyText(text = amount, color = amountColor, size = amountSize)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = cycle,
                    color = SpendingsColors.TextSecondary,
                    fontFamily = Manrope,
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    Modifier.clickable(role = Role.Button, onClick = onDetails),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.see_details),
                        color = SpendingsColors.Emerald,
                        fontFamily = Manrope,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                    )
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = SpendingsColors.Emerald,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
}

@Composable
private fun BudgetCard(
    cycle: String,
    remaining: String,
    spentLine: String,
    fraction: Float,
) {
    QuietCard {
        Text(
            text = stringResource(R.string.spending_budget),
            color = SpendingsColors.TextPrimary,
            fontFamily = Manrope,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = cycle,
            color = SpendingsColors.TextSecondary,
            fontFamily = Manrope,
            fontSize = 13.sp,
        )
        Spacer(Modifier.height(12.dp))
        MoneyText(text = remaining, size = 26.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            text = spentLine,
            color = SpendingsColors.TextSecondary,
            fontFamily = Manrope,
            fontSize = 12.sp,
        )
        Spacer(Modifier.height(14.dp))
        ProgressTrack(fraction)
    }
}

@Composable
private fun SavingsCard(snapshot: FinanceSnapshot, onClick: () -> Unit) {
    val minimumFraction = if (snapshot.settings.minimumSavings <= 0L) {
        1f
    } else {
        (snapshot.cycleSavings.toFloat() / snapshot.settings.minimumSavings.toFloat()).coerceIn(0f, 1f)
    }
    QuietCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.my_savings),
                modifier = Modifier.weight(1f),
                color = SpendingsColors.TextPrimary,
                fontFamily = Manrope,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
            )
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = stringResource(R.string.edit_savings_cd),
                tint = SpendingsColors.TextSecondary,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        MoneyText(text = formatFcfa(snapshot.cycleSavings), size = 26.sp)
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (snapshot.minimumReached) {
                stringResource(R.string.minimum_reached)
            } else {
                stringResource(
                    R.string.minimum_remaining,
                    formatFcfa(snapshot.settings.minimumSavings - snapshot.cycleSavings),
                )
            },
            color = if (snapshot.minimumReached) SpendingsColors.Emerald else SpendingsColors.TextSecondary,
            fontFamily = Manrope,
            fontSize = 13.sp,
        )
        if (snapshot.totalSavings != snapshot.cycleSavings) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.total_saved_line, formatFcfa(snapshot.totalSavings)),
                color = SpendingsColors.TextSecondary,
                fontFamily = Manrope,
                fontSize = 12.sp,
            )
        }
        Spacer(Modifier.height(14.dp))
        ProgressTrack(minimumFraction)
    }
}

@Composable
private fun IncomeTile(
    amount: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    QuietCard(
        modifier = modifier,
        container = SpendingsColors.Emerald,
        bordered = false,
        onClick = onClick,
    ) {
        IconBubble(
            icon = Icons.Outlined.AccountBalance,
            container = SpendingsColors.EmeraldDark,
            tint = SpendingsColors.Emerald,
            bubble = 36.dp,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = amount,
            color = SpendingsColors.OnEmerald,
            fontFamily = Manrope,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 20.sp,
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.income),
                modifier = Modifier.weight(1f),
                color = SpendingsColors.OnEmerald.copy(alpha = 0.72f),
                fontFamily = Manrope,
                fontSize = 12.sp,
            )
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = stringResource(R.string.edit_salary_cd),
                tint = SpendingsColors.OnEmerald.copy(alpha = 0.72f),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun SpentTile(
    amount: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    QuietCard(modifier = modifier, onClick = onClick) {
        IconBubble(
            icon = Icons.Outlined.AccountBalanceWallet,
            bubble = 36.dp,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = amount,
            color = SpendingsColors.TextPrimary,
            fontFamily = Manrope,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 20.sp,
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.expenses_label),
                modifier = Modifier.weight(1f),
                color = SpendingsColors.TextSecondary,
                fontFamily = Manrope,
                fontSize = 12.sp,
            )
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = stringResource(R.string.edit_expenses_cd),
                tint = SpendingsColors.TextSecondary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

private fun BudgetStatus.color() = when (this) {
    BudgetStatus.Healthy -> SpendingsColors.TextPrimary
    BudgetStatus.Warning -> SpendingsColors.Alert
    BudgetStatus.Over -> SpendingsColors.Error
}

