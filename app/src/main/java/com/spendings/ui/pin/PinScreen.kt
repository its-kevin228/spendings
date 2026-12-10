package com.spendings.ui.pin

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.spendings.R
import com.spendings.domain.security.PinRules
import com.spendings.ui.components.LoadingPane
import com.spendings.ui.components.ScreenHeader
import com.spendings.ui.theme.Manrope
import com.spendings.ui.theme.SpendingsColors

@Composable
fun PinGate(viewModel: PinLockViewModel = hiltViewModel()) {
    val configured by viewModel.configured.collectAsStateWithLifecycle()
    val awaiting by viewModel.awaitingConfirm.collectAsStateWithLifecycle()
    val pad by viewModel.pad.collectAsStateWithLifecycle()
    if (configured == null) {
        LoadingPane(Modifier.fillMaxSize())
        return
    }
    BackHandler(enabled = awaiting) { viewModel.cancelConfirm() }
    val creating = configured == false
    PinKeypad(
        title = stringResource(
            when {
                creating && awaiting -> R.string.pin_confirm_title
                creating -> R.string.pin_create_title
                else -> R.string.pin_unlock_title
            },
        ),
        subtitle = stringResource(
            when {
                creating && awaiting -> R.string.pin_confirm_subtitle
                creating -> R.string.pin_create_subtitle
                else -> R.string.pin_unlock_subtitle
            },
        ),
        digits = pad.digits,
        error = pad.error?.let { stringResource(it.messageRes()) },
        onDigit = viewModel::onDigit,
        onDelete = viewModel::onDelete,
    )
}

@Composable
fun ChangePinScreen(
    onBack: () -> Unit,
    onChanged: () -> Unit,
    viewModel: PinChangeViewModel = hiltViewModel(),
) {
    val step by viewModel.step.collectAsStateWithLifecycle()
    val pad by viewModel.pad.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.saved.collect { onChanged() }
    }
    BackHandler {
        if (!viewModel.stepBack()) onBack()
    }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = stringResource(R.string.change_pin),
            centered = true,
            onBack = { if (!viewModel.stepBack()) onBack() },
            backDescription = stringResource(R.string.back_cd),
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        PinKeypad(
            title = stringResource(
                when (step) {
                    PinChangeStep.Current -> R.string.pin_change_current_title
                    PinChangeStep.New, PinChangeStep.Done -> R.string.pin_change_new_title
                    PinChangeStep.Confirm -> R.string.pin_change_confirm_title
                },
            ),
            subtitle = stringResource(
                when (step) {
                    PinChangeStep.Current -> R.string.pin_change_current_subtitle
                    PinChangeStep.New, PinChangeStep.Done -> R.string.pin_change_new_subtitle
                    PinChangeStep.Confirm -> R.string.pin_change_confirm_subtitle
                },
            ),
            digits = pad.digits,
            error = pad.error?.let { stringResource(it.messageRes()) },
            onDigit = viewModel::onDigit,
            onDelete = viewModel::onDelete,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun PinKeypad(
    title: String,
    subtitle: String,
    digits: String,
    error: String?,
    onDigit: (Char) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .padding(bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(28.dp))
        Text(
            text = title,
            color = SpendingsColors.TextPrimary,
            fontFamily = Manrope,
            fontWeight = FontWeight.SemiBold,
            fontSize = 26.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = subtitle,
            color = SpendingsColors.TextSecondary,
            fontFamily = Manrope,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            repeat(PinRules.LENGTH) { index ->
                val filled = index < digits.length
                Box(
                    Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(if (filled) SpendingsColors.Emerald else SpendingsColors.CardSecondary)
                        .border(
                            width = 1.dp,
                            color = if (filled) SpendingsColors.Emerald else SpendingsColors.Border,
                            shape = CircleShape,
                        ),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = error.orEmpty(),
            color = SpendingsColors.Error,
            fontFamily = Manrope,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.height(20.dp),
        )
        Spacer(Modifier.weight(1f))
        Column(
            Modifier.widthIn(max = 320.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            listOf("123", "456", "789").forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    row.forEach { digit ->
                        PinKey(label = digit.toString(), onClick = { onDigit(digit) })
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Spacer(Modifier.size(72.dp))
                PinKey(label = "0", onClick = { onDigit('0') })
                PinKey(label = null, onClick = onDelete)
            }
        }
    }
}

@Composable
private fun PinKey(
    label: String?,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(SpendingsColors.Card)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (label == null) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Backspace,
                contentDescription = stringResource(R.string.pin_delete_cd),
                tint = SpendingsColors.TextPrimary,
            )
        } else {
            Text(
                text = label,
                color = SpendingsColors.TextPrimary,
                fontFamily = Manrope,
                fontWeight = FontWeight.SemiBold,
                fontSize = 26.sp,
            )
        }
    }
}

private fun PinError.messageRes(): Int = when (this) {
    PinError.Wrong -> R.string.pin_wrong
    PinError.Mismatch -> R.string.pin_mismatch
    PinError.Cooldown -> R.string.pin_cooldown
}
