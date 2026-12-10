package com.spendings.ui.settings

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spendings.R
import com.spendings.domain.cycle.SalaryCycle
import com.spendings.domain.model.UserSettings
import com.spendings.ui.components.DigitField
import com.spendings.ui.components.LoadingPane
import com.spendings.ui.components.PrimaryButton
import com.spendings.ui.components.ScreenHeader
import com.spendings.ui.currentLocale
import com.spendings.ui.theme.Manrope
import com.spendings.ui.theme.SpendingsColors
import com.spendings.util.digitsToAmount
import com.spendings.util.formatDayMonth
import java.time.LocalDate

@Composable
fun SettingsScreen(
    settings: UserSettings?,
    saving: Boolean,
    onBack: () -> Unit,
    onSave: (salary: Long, minimum: Long, goal: Long, payday: Int, language: String) -> Unit,
    onChangePin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (settings == null) {
        LoadingPane(modifier)
        return
    }
    var salary by rememberSaveable { mutableStateOf(settings.monthlySalary.toString()) }
    var minimum by rememberSaveable { mutableStateOf(settings.minimumSavings.toString()) }
    var goal by rememberSaveable { mutableStateOf(settings.savingsGoal.toString()) }
    var payday by rememberSaveable {
        mutableIntStateOf(settings.payday.coerceIn(SalaryCycle.MIN_PAYDAY, SalaryCycle.MAX_PAYDAY))
    }
    var language by rememberSaveable { mutableStateOf(settings.language) }
    val salaryAmount = digitsToAmount(salary)
    val minimumAmount = digitsToAmount(minimum)
    val locale = currentLocale()
    val preview = SalaryCycle.containing(LocalDate.now(), payday)
    Column(
        modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 24.dp),
    ) {
        ScreenHeader(
            title = stringResource(R.string.settings),
            centered = true,
            onBack = onBack,
            backDescription = stringResource(R.string.back_cd),
        )
        Spacer(Modifier.height(8.dp))
        PaydayStepper(
            day = payday,
            onDay = { payday = it },
            range = stringResource(
                R.string.cycle_range,
                formatDayMonth(preview.start, locale),
                formatDayMonth(preview.endInclusive, locale),
            ),
        )
        Spacer(Modifier.height(18.dp))
        DigitField(
            label = stringResource(R.string.monthly_salary),
            digits = salary,
            onDigits = { salary = it },
            suffix = stringResource(R.string.currency_code),
        )
        Spacer(Modifier.height(12.dp))
        DigitField(
            label = stringResource(R.string.minimum_savings),
            digits = minimum,
            onDigits = { minimum = it },
            suffix = stringResource(R.string.currency_code),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.minimum_applies_current),
            color = SpendingsColors.TextSecondary,
            fontFamily = Manrope,
            fontSize = 12.sp,
        )
        if (salaryAmount > 0L && minimumAmount == salaryAmount) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.zero_budget_warning),
                color = SpendingsColors.Alert,
                fontFamily = Manrope,
                fontSize = 12.sp,
            )
        }
        Spacer(Modifier.height(12.dp))
        DigitField(
            label = stringResource(R.string.savings_goal_label),
            digits = goal,
            onDigits = { goal = it },
            suffix = stringResource(R.string.currency_code),
        )
        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.language),
            color = SpendingsColors.TextSecondary,
            fontFamily = Manrope,
            fontSize = 13.sp,
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LanguageChip("system", stringResource(R.string.language_system), language) { language = it }
            LanguageChip("fr", stringResource(R.string.language_french), language) { language = it }
            LanguageChip("en", stringResource(R.string.language_english), language) { language = it }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.change_pin),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SpendingsColors.CardSecondary)
                .clickable(role = Role.Button, onClick = onChangePin)
                .padding(16.dp),
            color = SpendingsColors.TextPrimary,
            fontFamily = Manrope,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
        )
        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = stringResource(R.string.save),
            enabled = !saving,
            onClick = { onSave(salaryAmount, minimumAmount, digitsToAmount(goal), payday, language) },
        )
    }
}

@Composable
private fun PaydayStepper(
    day: Int,
    onDay: (Int) -> Unit,
    range: String,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(SpendingsColors.Card)
            .border(1.dp, SpendingsColors.Border, RoundedCornerShape(22.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.payday_label),
                color = SpendingsColors.TextSecondary,
                fontFamily = Manrope,
                fontSize = 13.sp,
            )
            Text(
                text = day.toString(),
                color = SpendingsColors.Emerald,
                fontFamily = Manrope,
                fontWeight = FontWeight.SemiBold,
                fontSize = 28.sp,
            )
            Text(
                text = range,
                color = SpendingsColors.TextSecondary,
                fontFamily = Manrope,
                fontSize = 12.sp,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StepButton(
                icon = Icons.Outlined.Remove,
                description = stringResource(R.string.payday_decrease),
                enabled = day > SalaryCycle.MIN_PAYDAY,
                onClick = { onDay(day - 1) },
            )
            StepButton(
                icon = Icons.Outlined.Add,
                description = stringResource(R.string.payday_increase),
                enabled = day < SalaryCycle.MAX_PAYDAY,
                onClick = { onDay(day + 1) },
            )
        }
    }
    Spacer(Modifier.height(8.dp))
    Text(
        text = stringResource(R.string.payday_rule),
        color = SpendingsColors.TextSecondary,
        fontFamily = Manrope,
        fontSize = 12.sp,
    )
}

@Composable
private fun StepButton(
    icon: ImageVector,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .clip(CircleShape)
            .background(SpendingsColors.CardSecondary)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = if (enabled) SpendingsColors.TextPrimary else SpendingsColors.TextSecondary,
        )
    }
}

@Composable
private fun LanguageChip(
    value: String,
    label: String,
    selectedValue: String,
    onSelect: (String) -> Unit,
) {
    val selected = value == selectedValue
    Text(
        text = label,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) SpendingsColors.Emerald else SpendingsColors.CardSecondary)
            .clickable(role = Role.Button) { onSelect(value) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        color = if (selected) SpendingsColors.OnEmerald else SpendingsColors.TextSecondary,
        fontFamily = Manrope,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        fontSize = 13.sp,
    )
}
