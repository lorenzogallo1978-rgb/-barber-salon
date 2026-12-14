package com.barber.salon.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val BarberColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = CharcoalBackground,
    secondary = GoldDark,
    onSecondary = TextPrimary,
    background = CharcoalBackground,
    onBackground = TextPrimary,
    surface = CharcoalSurface,
    onSurface = TextPrimary,
    surfaceVariant = CharcoalSurfaceVariant,
    onSurfaceVariant = TextSecondary
)

@Composable
fun BarberSalonTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BarberColorScheme,
        typography = Typography,
        content = content
    )
}
