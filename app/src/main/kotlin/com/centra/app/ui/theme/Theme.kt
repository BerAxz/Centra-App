package com.centra.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = AccentPrimary,
    onPrimary = AccentOnPrimary,
    background = NeutralBackground,
    onBackground = NeutralText,
    surface = NeutralSurface,
    onSurface = NeutralText,
    surfaceVariant = NeutralSurfaceVariant,
    onSurfaceVariant = NeutralTextSecondary,
    outline = NeutralOutline,
    secondary = NeutralTextSecondary
)

private val DarkColorScheme = darkColorScheme(
    primary = CategoryUniversity,
    background = Color(0xFF171614),
    surface = Color(0xFF1F1E1B),
    onSurface = Color(0xFFE8E6E2),
    onBackground = Color(0xFFE8E6E2),
    surfaceVariant = Color(0xFF2A2824),
    onSurfaceVariant = Color(0xFFA6A096),
    outline = Color(0xFF4A4844)
)

@Composable
fun CentraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}