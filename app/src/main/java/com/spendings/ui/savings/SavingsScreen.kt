package com.spendings.ui.savings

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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spendings.R
import com.spendings.domain.finance.CycleSavings
import com.spendings.domain.finance.FinanceSnapshot
import com.spendings.ui.components.DigitField
import com.spendings.ui.components.LoadingPane
import com.spendings.ui.components.MoneyText
import com.spendings.ui.components.PrimaryButton
import com.spendings.ui.components.ProgressTrack
import com.spendings.ui.components.QuietCard
import com.spendings.ui.components.ScreenHeader
import com.spendings.ui.components.SectionLabel
import com.spendings.ui.currentLocale
import com.spendings.ui.theme.Manrope
import com.spendings.ui.theme.SpendingsColors
import com.spendings.util.digitsToAmount
import com.spendings.util.formatDayMonth
import com.spendings.util.formatFcfa
import com.spendings.util.formatGroupedDigits
import com.spendings.util.normalizeDigits

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsScreen(
    snapshot: FinanceSnapshot?,
    onMenu: () -> Unit,
    onAdd: (Long) -> Unit,
    onDeleteExtra: (Long) -> Unit,
    onSaveAmounts: (cycleId: String, reserved: Long, extra: Long) -> Unit,
    onPayday: () -> Unit,
    saving: Boolean,
    modifier: Modifier = Modifier,
) {
    if (snapshot == null) {
        LoadingPane(modifier)
        return
    }
    var sheetOpen by rememberSaveable { mutableStateOf(false) }
    var editingCycleId by rememberSaveable { mutableStateOf<String?>(null) }
    val locale = currentLocale()
    val goalFraction = if (snapshot.settings.savingsGoal <= 0L) {
        0f
    } else {
        (snapshot.totalSavings.toFloat() / snapshot.settings.savingsGoal.toFloat()).coerceIn(0f, 1f)
    }
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 28.dp),
    ) {
        ScreenHeader(
            title = stringResource(R.string.my_savings),
            onMenu = onMenu,
            menuIcon = Icons.Outlined.MoreVert,
            menuDescription = stringResource(R.string.menu_cd),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.saved_money),
            color = SpendingsColors.TextSecondary,
            fontFamily = Manrope,
            fontSize = 13.sp,
        )
        Spacer(Modifier.height(6.dp))
        MoneyText(text = formatFcfa(snapshot.totalSavings), size = 40.sp, color = SpendingsColors.Emerald)
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (snapshot.totalSavings >= snapshot.settings.savingsGoal) {
                stringResource(R.string.goal_reached)
            } else {
                stringResource(R.string.savings_goal, formatFcfa(snapshot.settings.savingsGoal))
            },
            color = if (snapshot.totalSavings >= snapshot.settings.savingsGoal) {
                SpendingsColors.Emerald
            } else {
                SpendingsColors.TextSecondary
            },
            fontFamily = Manrope,
            fontSize = 14.sp,
        )
        Spacer(Modifier.height(18.dp))
        QuietCard {
            AmountLine(stringResource(R.string.minimum_monthly), formatFcfa(snapshot.reserved))
            Spacer(Modifier.height(14.dp))
            AmountLine(stringResource(R.string.extra_savings), formatFcfa(snapshot.extraThisCycle))
            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.goal_progress),
                color = SpendingsColors.TextSecondary,
                fontFamily = Manrope,
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(10.dp))
            ProgressTrack(goalFraction)
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.reserved_note),
                color = SpendingsColors.TextSecondary,
                fontFamily = Manrope,
                fontSize = 12.sp,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.edit_amounts),
                modifier = Modifier.clickable(role = Role.Button) {
                    editingCycleId = snapshot.currentCycle.id
                },
                color = SpendingsColors.Emerald,
                fontFamily = Manrope,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
            )
        }
        Spacer(Modifier.height(14.dp))
        if (!snapshot.paydayReceived) {
            val salary = snapshot.settings.monthlySalary
            val contribution = snapshot.settings.minimumSavings.coerceAtMost(salary)
            PrimaryButton(
                text = stringResource(R.string.payday_action),
                enabled = !saving,
                onClick = onPayday,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(
                    R.string.payday_credit_hint,
                    formatFcfa(salary),
                    formatFcfa(contribution),
                    formatFcfa(salary - contribution),
                ),
                color = SpendingsColors.TextSecondary,
                fontFamily = Manrope,
                fontSize = 12.sp,
            )
            Spacer(Modifier.height(14.dp))
        }
        PrimaryButton(
            text = stringResource(R.string.add_to_savings),
            onClick = { sheetOpen = true },
        )
        Spacer(Modifier.height(22.dp))
        SectionLabel(stringResource(R.string.savings_history))
        Spacer(Modifier.height(12.dp))
        val history = snapshot.savingsByCycle()
        if (history.isEmpty()) {
            Text(
                text = stringResource(R.string.empty_savings_history),
                color = SpendingsColors.TextSecondary,
                fontFamily = Manrope,
                fontSize = 14.sp,
            )
        } else {
            history.forEachIndexed { index, cycle ->
                if (index > 0) Spacer(Modifier.height(8.dp))
                CycleRow(
                    item = cycle,
                    current = cycle.cycle.id == snapshot.currentCycle.id,
                    locale = locale,
                    onDeleteExtra = onDeleteExtra,
                    onEdit = { editingCycleId = cycle.cycle.id },
                )
            }
        }
    }
    val editing = snapshot.savingsByCycle().firstOrNull { it.cycle.id == editingCycleId }
        ?: if (editingCycleId == snapshot.currentCycle.id) {
            CycleSavings(
                cycle = snapshot.currentCycle,
                reserved = snapshot.reserved,
                extra = snapshot.extraThisCycle,
                extraIds = emptyList(),
            )
        } else {
            null
        }
    if (editing != null) {
        EditCycleSheet(
            item = editing,
            saving = saving,
            onDismiss = { editingCycleId = null },
            onConfirm = { reserved, extra ->
                val cycleId = editing.cycle.id
                editingCycleId = null
                onSaveAmounts(cycleId, reserved, extra)
            },
        )
    }
    if (sheetOpen) {
        AddSavingsSheet(
            balance = snapshot.balance,
            onDismiss = { sheetOpen = false },
            onConfirm = { amount ->
                sheetOpen = false
                onAdd(amount)
            },
        )
    }
}

@Composable
private fun AmountLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = SpendingsColors.TextSecondary,
            fontFamily = Manrope,
            fontSize = 14.sp,
        )
        Text(
            text = value,
            color = SpendingsColors.TextPrimary,
            fontFamily = Manrope,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
        )
    }
}

@Composable
private fun CycleRow(
    item: CycleSavings,
    current: Boolean,
    locale: java.util.Locale,
    onDeleteExtra: (Long) -> Unit,
    onEdit: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(SpendingsColors.Card)
            .border(1.dp, SpendingsColors.Border, RoundedCornerShape(22.dp))
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(
                    R.string.cycle_range,
                    formatDayMonth(item.cycle.start, locale),
                    formatDayMonth(item.cycle.endInclusive, locale),
                ),
                modifier = Modifier.weight(1f),
                color = SpendingsColors.TextPrimary,
                fontFamily = Manrope,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
            )
            if (current) {
                Text(
                    text = stringResource(R.string.current_cycle),
                    color = SpendingsColors.Emerald,
                    fontFamily = Manrope,
                    fontSize = 11.sp,
                )
            }
            Box(
                Modifier
                    .padding(start = 8.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onEdit),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = stringResource(R.string.edit_cd),
                    tint = SpendingsColors.TextSecondary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.reserved_line, formatFcfa(item.reserved)),
            color = SpendingsColors.TextSecondary,
            fontFamily = Manrope,
            fontSize = 13.sp,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.extra_line, formatFcfa(item.extra)),
                modifier = Modifier.weight(1f),
                color = SpendingsColors.TextSecondary,
                fontFamily = Manrope,
                fontSize = 13.sp,
            )
            if (item.extraIds.isNotEmpty()) {
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button) {
                            item.extraIds.forEach(onDeleteExtra)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = stringResource(R.string.delete_cd),
                        tint = SpendingsColors.TextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = formatFcfa(item.total),
            color = SpendingsColors.TextPrimary,
            fontFamily = Manrope,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditCycleSheet(
    item: CycleSavings,
    saving: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (reserved: Long, extra: Long) -> Unit,
) {
    var reservedDigits by rememberSaveable(item.cycle.id) {
        mutableStateOf(if (item.reserved > 0L) item.reserved.toString() else "")
    }
    var extraDigits by rememberSaveable(item.cycle.id) {
        mutableStateOf(if (item.extra > 0L) item.extra.toString() else "")
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SpendingsColors.Card,
        contentColor = SpendingsColors.TextPrimary,
    ) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.edit_amounts),
                    modifier = Modifier.weight(1f),
                    color = SpendingsColors.TextPrimary,
                    fontFamily = Manrope,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                )
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SpendingsColors.CardSecondary)
                        .clickable(role = Role.Button, onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.close_cd),
                        tint = SpendingsColors.TextPrimary,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.zero_amount_hint),
                color = SpendingsColors.TextSecondary,
                fontFamily = Manrope,
                fontSize = 12.sp,
            )
            Spacer(Modifier.height(16.dp))
            DigitField(
                label = stringResource(R.string.minimum_monthly),
                digits = reservedDigits,
                onDigits = { reservedDigits = it },
                suffix = stringResource(R.string.currency_code),
            )
            Spacer(Modifier.height(12.dp))
            DigitField(
                label = stringResource(R.string.extra_savings),
                digits = extraDigits,
                onDigits = { extraDigits = it },
                suffix = stringResource(R.string.currency_code),
            )
            Spacer(Modifier.height(18.dp))
            PrimaryButton(
                text = stringResource(R.string.save),
                enabled = !saving,
                onClick = { onConfirm(digitsToAmount(reservedDigits), digitsToAmount(extraDigits)) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddSavingsSheet(
    balance: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit,
) {
    var digits by rememberSaveable { mutableStateOf("") }
    val amount = digitsToAmount(digits)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SpendingsColors.Card,
        contentColor = SpendingsColors.TextPrimary,
    ) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.add_to_savings),
                    modifier = Modifier.weight(1f),
                    color = SpendingsColors.TextPrimary,
                    fontFamily = Manrope,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                )
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SpendingsColors.CardSecondary)
                        .clickable(role = Role.Button, onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.close_cd),
                        tint = SpendingsColors.TextPrimary,
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            BasicTextField(
                value = formatGroupedDigits(digits),
                onValueChange = { digits = normalizeDigits(it) },
                textStyle = TextStyle(
                    color = SpendingsColors.TextPrimary,
                    fontFamily = Manrope,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 36.sp,
                    textAlign = TextAlign.Center,
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                cursorBrush = SolidColor(SpendingsColors.Emerald),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        if (digits.isEmpty()) {
                            Text(
                                text = "0",
                                color = SpendingsColors.TextSecondary.copy(alpha = 0.45f),
                                fontFamily = Manrope,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 36.sp,
                            )
                        }
                        inner()
                    }
                },
            )
            Text(
                text = stringResource(R.string.currency_code),
                modifier = Modifier.fillMaxWidth(),
                color = SpendingsColors.TextSecondary,
                fontFamily = Manrope,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
            )
            if (amount > balance) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.over_budget_warning),
                    color = SpendingsColors.Alert,
                    fontFamily = Manrope,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(18.dp))
            PrimaryButton(
                text = stringResource(R.string.add),
                enabled = amount > 0L,
                onClick = { onConfirm(amount) },
            )
        }
    }
}
