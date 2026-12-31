package com.eberjohns.memento.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Apple iOS HIG Typography Scale
private val AppleTypography = Typography(
    displaySmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 41.sp,
        letterSpacing = (-0.4).sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
    ),
)

private fun lightSchemeFor(seed: ThemeSeed): ColorScheme {
    val accent = when (seed) {
        ThemeSeed.Sage -> Color(0xFF007AFF)
        ThemeSeed.Indigo -> Color(0xFF5856D6)
        ThemeSeed.Terracotta -> Color(0xFFD99B00)
    }
    return lightColorScheme(
        primary = accent,
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = accent.copy(alpha = 0.12f),
        onPrimaryContainer = accent,
        secondary = Color(0xFF5856D6),
        onSecondary = Color(0xFFFFFFFF),
        background = Color(0xFFF2F2F7), // systemGroupedBackground
        onBackground = Color(0xFF000000),
        surface = Color(0xFFFFFFFF), // secondarySystemGroupedBackground
        onSurface = Color(0xFF000000),
        surfaceVariant = Color(0xFFE5E5EA), // tertiarySystemFill
        onSurfaceVariant = Color(0xFF6C6C70), // secondaryLabel
        outlineVariant = Color(0xFFC6C6C8), // separator
        error = Color(0xFFFF3B30),
    )
}

private fun darkSchemeFor(seed: ThemeSeed): ColorScheme {
    val accent = when (seed) {
        ThemeSeed.Sage -> Color(0xFF0A84FF)
        ThemeSeed.Indigo -> Color(0xFF5E5CE6)
        ThemeSeed.Terracotta -> Color(0xFFFFD60A)
    }
    return darkColorScheme(
        primary = accent,
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = accent.copy(alpha = 0.20f),
        onPrimaryContainer = accent,
        secondary = Color(0xFF5E5CE6),
        onSecondary = Color(0xFFFFFFFF),
        background = Color(0xFF000000), // true black systemGroupedBackground
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF1C1C1E), // secondarySystemGroupedBackground
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF2C2C2E), // tertiarySystemBackground
        onSurfaceVariant = Color(0xFF8E8E93), // secondaryLabel
        outlineVariant = Color(0xFF38383A), // separator
        error = Color(0xFFFF453A),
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
        typography = AppleTypography,
        shapes = LifeOsShapes,
        content = content,
    )
}
