package com.spendings.ui.addexpense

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spendings.R
import com.spendings.domain.model.Expense
import com.spendings.domain.model.ExpenseCategory
import com.spendings.domain.model.ExpenseDraft
import com.spendings.ui.components.IconBubble
import com.spendings.ui.components.PrimaryButton
import com.spendings.ui.components.ScreenHeader
import com.spendings.ui.currentLocale
import com.spendings.ui.icon
import com.spendings.ui.labelRes
import com.spendings.ui.theme.Manrope
import com.spendings.ui.theme.SpendingsColors
import com.spendings.util.digitsToAmount
import com.spendings.util.formatExpenseDate
import com.spendings.util.formatGroupedDigits
import com.spendings.util.normalizeDigits
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    balance: Long,
    saving: Boolean,
    onBack: () -> Unit,
    onSave: (ExpenseDraft) -> Unit,
    initial: Expense? = null,
    presetEpochDay: Long = -1L,
    modifier: Modifier = Modifier,
) {
    var digits by rememberSaveable { mutableStateOf(initial?.amount?.toString().orEmpty()) }
    var categoryName by rememberSaveable { mutableStateOf(initial?.category?.name) }
    var note by rememberSaveable { mutableStateOf(initial?.note.orEmpty()) }
    var epochDay by rememberSaveable {
        mutableLongStateOf(
            initial?.date?.toEpochDay()
                ?: presetEpochDay.takeIf { it >= 0L }
                ?: LocalDate.now().toEpochDay(),
        )
    }
    var showDate by rememberSaveable { mutableStateOf(false) }
    val category = categoryName?.let { runCatching { ExpenseCategory.valueOf(it) }.getOrNull() }
    val amount = digitsToAmount(digits)
    val date = LocalDate.ofEpochDay(epochDay)
    val locale = currentLocale()
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    val amountSize = when {
        digits.length >= 8 -> 34.sp
        digits.length >= 6 -> 42.sp
        else -> 52.sp
    }

    Column(
        modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 12.dp),
    ) {
        ScreenHeader(
            title = stringResource(if (initial == null) R.string.add_expense_action else R.string.edit_expense),
            centered = true,
            onBack = onBack,
            backDescription = stringResource(R.string.back_cd),
        )
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.amount),
                color = SpendingsColors.TextSecondary,
                fontFamily = Manrope,
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(8.dp))
            BasicTextField(
                value = formatGroupedDigits(digits),
                onValueChange = { digits = normalizeDigits(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                textStyle = TextStyle(
                    color = SpendingsColors.TextPrimary,
                    fontFamily = Manrope,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = amountSize,
                    textAlign = TextAlign.Center,
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                singleLine = true,
                cursorBrush = SolidColor(SpendingsColors.Emerald),
                decorationBox = { inner ->
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(contentAlignment = Alignment.Center) {
                            if (digits.isEmpty()) {
                                Text(
                                    text = "0",
                                    color = SpendingsColors.TextSecondary.copy(alpha = 0.4f),
                                    fontFamily = Manrope,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = amountSize,
                                )
                            }
                            inner()
                        }
                        Text(
                            text = stringResource(R.string.currency_code),
                            color = SpendingsColors.TextSecondary,
                            fontFamily = Manrope,
                            fontSize = 14.sp,
                        )
                    }
                },
            )
            if (amount > balance && balance >= 0L) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.over_budget_warning),
                    modifier = Modifier.fillMaxWidth(),
                    color = SpendingsColors.Alert,
                    fontFamily = Manrope,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(22.dp))
            Text(
                text = stringResource(R.string.category),
                color = SpendingsColors.TextSecondary,
                fontFamily = Manrope,
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(12.dp))
            CategoryGrid(selected = category, onSelect = { categoryName = it.name })
            if (category == null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.select_category),
                    color = SpendingsColors.TextSecondary,
                    fontFamily = Manrope,
                    fontSize = 12.sp,
                )
            }
            Spacer(Modifier.height(18.dp))
            DateRow(
                label = formatExpenseDate(date, locale),
                onClick = { showDate = true },
            )
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(140) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.description), fontFamily = Manrope) },
                placeholder = { Text(stringResource(R.string.description_hint)) },
                singleLine = false,
                maxLines = 2,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SpendingsColors.Emerald,
                    unfocusedBorderColor = SpendingsColors.Border,
                    focusedTextColor = SpendingsColors.TextPrimary,
                    unfocusedTextColor = SpendingsColors.TextPrimary,
                    cursorColor = SpendingsColors.Emerald,
                    focusedLabelColor = SpendingsColors.Emerald,
                    unfocusedLabelColor = SpendingsColors.TextSecondary,
                    focusedContainerColor = SpendingsColors.Card,
                    unfocusedContainerColor = SpendingsColors.Card,
                ),
            )
            Spacer(Modifier.height(16.dp))
        }
        PrimaryButton(
            text = stringResource(R.string.save),
            enabled = amount > 0L && category != null && !saving,
            onClick = {
                val selected = category ?: return@PrimaryButton
                onSave(ExpenseDraft(amount, selected, date, note))
            },
        )
    }

    if (showDate) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val picked = Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneOffset.UTC).toLocalDate()
                    return !picked.isAfter(LocalDate.now())
                }
            },
        )
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            epochDay = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()
                        }
                        showDate = false
                    },
                ) {
                    Text(stringResource(R.string.save), color = SpendingsColors.Emerald)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDate = false }) {
                    Text(stringResource(R.string.cancel), color = SpendingsColors.TextSecondary)
                }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun CategoryGrid(
    selected: ExpenseCategory?,
    onSelect: (ExpenseCategory) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ExpenseCategory.entries.chunked(4).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { category ->
                    CategoryChoice(
                        category = category,
                        selected = category == selected,
                        onClick = { onSelect(category) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(4 - row.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CategoryChoice(
    category: ExpenseCategory,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (selected) SpendingsColors.Emerald else SpendingsColors.CardSecondary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = category.icon(),
                contentDescription = null,
                tint = if (selected) SpendingsColors.OnEmerald else SpendingsColors.TextPrimary,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(category.labelRes()),
            color = if (selected) SpendingsColors.Emerald else SpendingsColors.TextSecondary,
            fontFamily = Manrope,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DateRow(label: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SpendingsColors.Card)
            .border(1.dp, SpendingsColors.Border, RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBubble(icon = Icons.Outlined.CalendarMonth, bubble = 40.dp)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(
                text = stringResource(R.string.date),
                color = SpendingsColors.TextSecondary,
                fontFamily = Manrope,
                fontSize = 12.sp,
            )
            Text(
                text = label,
                color = SpendingsColors.TextPrimary,
                fontFamily = Manrope,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
            )
        }
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = SpendingsColors.TextSecondary,
        )
    }
}
