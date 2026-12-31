package com.lifeos.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Placeholder palette until spike S04 finalizes design tokens.
private val LightColors = lightColorScheme(
    primary = Color(0xFF1B6B5A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFA7F2DE),
    onPrimaryContainer = Color(0xFF00201A),
    secondary = Color(0xFF4B635B),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFFBFDFB),
    onBackground = Color(0xFF191C1B),
    surface = Color(0xFFFBFDFB),
    onSurface = Color(0xFF191C1B),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8CD5C2),
    onPrimary = Color(0xFF00382D),
    primaryContainer = Color(0xFF005143),
    onPrimaryContainer = Color(0xFFA7F2DE),
    secondary = Color(0xFFB2CCC2),
    onSecondary = Color(0xFF1D352E),
    background = Color(0xFF111413),
    onBackground = Color(0xFFE1E3E0),
    surface = Color(0xFF111413),
    onSurface = Color(0xFFE1E3E0),
)

@Composable
fun LifeOsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content,
    )
}
