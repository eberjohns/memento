package com.eberjohns.memento.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private fun lightSchemeFor(seed: ThemeSeed): ColorScheme = when (seed) {
    ThemeSeed.Sage -> lightColorScheme(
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
    ThemeSeed.Indigo -> lightColorScheme(
        primary = Color(0xFF3B5BDB),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFDCE1FF),
        onPrimaryContainer = Color(0xFF0D1B6E),
        secondary = Color(0xFF565E7D),
        onSecondary = Color(0xFFFFFFFF),
        background = Color(0xFFFAF9FD),
        onBackground = Color(0xFF1A1B21),
        surface = Color(0xFFFAF9FD),
        onSurface = Color(0xFF1A1B21),
    )
    ThemeSeed.Terracotta -> lightColorScheme(
        primary = Color(0xFFB4532A),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFDBD0),
        onPrimaryContainer = Color(0xFF3A1000),
        secondary = Color(0xFF76574C),
        onSecondary = Color(0xFFFFFFFF),
        background = Color(0xFFFFFBF9),
        onBackground = Color(0xFF201A18),
        surface = Color(0xFFFFFBF9),
        onSurface = Color(0xFF201A18),
    )
}

private fun darkSchemeFor(seed: ThemeSeed): ColorScheme = when (seed) {
    ThemeSeed.Sage -> darkColorScheme(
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
    ThemeSeed.Indigo -> darkColorScheme(
        primary = Color(0xFFB6C4FF),
        onPrimary = Color(0xFF112978),
        primaryContainer = Color(0xFF253EA0),
        onPrimaryContainer = Color(0xFFDCE1FF),
        secondary = Color(0xFFBFC5E8),
        onSecondary = Color(0xFF29304C),
        background = Color(0xFF121318),
        onBackground = Color(0xFFE3E2E9),
        surface = Color(0xFF121318),
        onSurface = Color(0xFFE3E2E9),
    )
    ThemeSeed.Terracotta -> darkColorScheme(
        primary = Color(0xFFFFB59D),
        onPrimary = Color(0xFF5F2107),
        primaryContainer = Color(0xFF883919),
        onPrimaryContainer = Color(0xFFFFDBD0),
        secondary = Color(0xFFE7BDB0),
        onSecondary = Color(0xFF442A21),
        background = Color(0xFF181210),
        onBackground = Color(0xFFEDE0DC),
        surface = Color(0xFF181210),
        onSurface = Color(0xFFEDE0DC),
    )
}

@Composable
fun LifeOsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    seed: ThemeSeed = ThemeSeed.Sage,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) darkSchemeFor(seed) else lightSchemeFor(seed),
        typography = Typography(),
        shapes = LifeOsShapes,
        content = content,
    )
}
