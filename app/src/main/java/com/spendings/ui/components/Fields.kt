package com.spendings.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spendings.ui.theme.Manrope
import com.spendings.ui.theme.SpendingsColors
import com.spendings.util.formatGroupedDigits
import com.spendings.util.normalizeDigits

@Composable
fun DigitField(
    label: String,
    digits: String,
    onDigits: (String) -> Unit,
    modifier: Modifier = Modifier,
    suffix: String? = null,
) {
    OutlinedTextField(
        value = formatGroupedDigits(digits),
        onValueChange = { onDigits(normalizeDigits(it)) },
        modifier = modifier.fillMaxWidth(),
        label = { Text(label, fontFamily = Manrope) },
        suffix = suffix?.let { value ->
            { Text(value, fontFamily = Manrope, color = SpendingsColors.TextSecondary) }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(16.dp),
        textStyle = TextStyle(
            fontFamily = Manrope,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            color = SpendingsColors.TextPrimary,
        ),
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
}
