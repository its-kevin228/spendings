package com.spendings.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spendings.R
import com.spendings.domain.model.UserSettings
import com.spendings.ui.components.DigitField
import com.spendings.ui.components.LoadingPane
import com.spendings.ui.components.PrimaryButton
import com.spendings.ui.components.ScreenHeader
import com.spendings.ui.theme.Manrope
import com.spendings.ui.theme.SpendingsColors
import com.spendings.util.digitsToAmount

@Composable
fun SettingsScreen(
    settings: UserSettings?,
    saving: Boolean,
    onBack: () -> Unit,
    onSave: (salary: Long, minimum: Long, goal: Long, language: String) -> Unit,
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
    var language by rememberSaveable { mutableStateOf(settings.language) }
    val salaryAmount = digitsToAmount(salary)
    val minimumAmount = digitsToAmount(minimum)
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
        Text(
            text = stringResource(R.string.payday_rule),
            color = SpendingsColors.TextSecondary,
            fontFamily = Manrope,
            fontSize = 13.sp,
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
            onClick = { onSave(salaryAmount, minimumAmount, digitsToAmount(goal), language) },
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
