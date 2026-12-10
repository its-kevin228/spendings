package com.spendings.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val Scheme = darkColorScheme(
    primary = SpendingsColors.Emerald,
    onPrimary = SpendingsColors.OnEmerald,
    primaryContainer = SpendingsColors.EmeraldDark,
    onPrimaryContainer = SpendingsColors.Emerald,
    secondary = SpendingsColors.Emerald,
    onSecondary = SpendingsColors.OnEmerald,
    secondaryContainer = SpendingsColors.EmeraldDark,
    onSecondaryContainer = SpendingsColors.Emerald,
    background = SpendingsColors.Background,
    onBackground = SpendingsColors.TextPrimary,
    surface = SpendingsColors.Card,
    onSurface = SpendingsColors.TextPrimary,
    surfaceVariant = SpendingsColors.CardSecondary,
    onSurfaceVariant = SpendingsColors.TextSecondary,
    surfaceContainerLowest = SpendingsColors.Background,
    surfaceContainerLow = SpendingsColors.BackgroundSecondary,
    surfaceContainer = SpendingsColors.Card,
    surfaceContainerHigh = SpendingsColors.CardSecondary,
    surfaceContainerHighest = SpendingsColors.CardSecondary,
    outline = SpendingsColors.Border,
    outlineVariant = SpendingsColors.Border,
    error = SpendingsColors.Error,
    onError = SpendingsColors.TextPrimary,
    inverseSurface = SpendingsColors.Emerald,
    inverseOnSurface = SpendingsColors.OnEmerald,
)

@Composable
fun SpendingsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Scheme,
        typography = SpendingsTypography,
        content = content,
    )
}
