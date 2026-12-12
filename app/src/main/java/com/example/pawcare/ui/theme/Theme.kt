package com.example.pawcare.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PawPrimary,
    onPrimary = Color.White,
    primaryContainer = PawPrimaryContainer,
    onPrimaryContainer = PawPrimaryDark,
    secondary = PawSecondary,
    onSecondary = Color.White,
    secondaryContainer = PawSecondaryContainer,
    background = PawBackgroundLight,
    surface = PawSurfaceLight,
    error = PawError
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF4DD0CB),
    onPrimary = PawPrimaryDark,
    primaryContainer = PawPrimaryDark,
    onPrimaryContainer = PawPrimaryContainer,
    secondary = Color(0xFFF5B041),
    background = PawBackgroundDark,
    surface = PawSurfaceDark,
    error = Color(0xFFEF5350)
)

@Composable
fun PawCareTheme(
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