package com.spendings.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.spendings.R

// Manrope is bundled under the SIL Open Font License. See third_party/manrope/OFL.txt.
val Manrope = FontFamily(
    Font(R.font.manrope_regular, FontWeight.Normal),
    Font(R.font.manrope_medium, FontWeight.Medium),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold),
)

private fun style(
    weight: FontWeight,
    size: Int,
    line: Int,
    tracking: Float = 0f,
) = TextStyle(
    fontFamily = Manrope,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking.sp,
    fontFeatureSettings = "tnum",
)

val SpendingsTypography = Typography(
    displayLarge = style(FontWeight.SemiBold, 42, 48, -0.8f),
    displayMedium = style(FontWeight.SemiBold, 36, 42, -0.6f),
    displaySmall = style(FontWeight.SemiBold, 30, 36, -0.4f),
    headlineLarge = style(FontWeight.SemiBold, 26, 32, -0.3f),
    headlineMedium = style(FontWeight.Medium, 22, 28),
    headlineSmall = style(FontWeight.Medium, 18, 24),
    titleLarge = style(FontWeight.SemiBold, 18, 24),
    titleMedium = style(FontWeight.SemiBold, 16, 22),
    titleSmall = style(FontWeight.Medium, 14, 20),
    bodyLarge = style(FontWeight.Normal, 16, 22),
    bodyMedium = style(FontWeight.Normal, 14, 20),
    bodySmall = style(FontWeight.Normal, 12, 16),
    labelLarge = style(FontWeight.SemiBold, 14, 18),
    labelMedium = style(FontWeight.Medium, 12, 16),
    labelSmall = style(FontWeight.Medium, 11, 14),
)
