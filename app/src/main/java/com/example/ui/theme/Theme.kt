package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = HighDensityPrimary,
    onPrimary = HighDensityOnPrimary,
    secondary = HighDensityReadyBg,
    onSecondary = HighDensityReadyText,
    tertiary = HighDensityStatsBg,
    onTertiary = HighDensityTextPrimary,
    background = HighDensityBg,
    onBackground = HighDensityTextPrimary,
    surface = HighDensityCard,
    onSurface = HighDensityTextPrimary,
    error = HighDensityError,
    onError = Color.Black,
    surfaceVariant = HighDensityBorder,
    onSurfaceVariant = HighDensityTextSecondary
)

private val LightColorScheme = lightColorScheme(
    primary = HighDensityPrimary,
    onPrimary = HighDensityOnPrimary,
    secondary = HighDensityReadyBg,
    onSecondary = HighDensityReadyText,
    tertiary = HighDensityStatsBg,
    onTertiary = HighDensityTextPrimary,
    background = HighDensityBg,
    onBackground = HighDensityTextPrimary,
    surface = HighDensityCard,
    onSurface = HighDensityTextPrimary,
    error = HighDensityError,
    onError = Color.Black,
    surfaceVariant = HighDensityBorder,
    onSurfaceVariant = HighDensityTextSecondary
)

@Composable
fun MinecraftVoteReminderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
