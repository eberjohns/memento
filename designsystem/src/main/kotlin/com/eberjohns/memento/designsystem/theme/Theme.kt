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

private val MementoTypography = Typography(
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.1).sp,
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.5.sp,
    ),
)

private fun lightSchemeFor(seed: ThemeSeed): ColorScheme = when (seed) {
    ThemeSeed.Sage -> lightColorScheme(
        primary = Color(0xFF1B6B5A),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFE3F2EE),
        onPrimaryContainer = Color(0xFF0C3B30),
        secondary = Color(0xFF4B635B),
        onSecondary = Color(0xFFFFFFFF),
        background = Color(0xFFF9FAF9),
        onBackground = Color(0xFF161A18),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF161A18),
        surfaceVariant = Color(0xFFF1F4F2),
        onSurfaceVariant = Color(0xFF5D6762),
        outlineVariant = Color(0xFFE2E7E4),
    )
    ThemeSeed.Indigo -> lightColorScheme(
        primary = Color(0xFF3B5BDB),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFE8ECFF),
        onPrimaryContainer = Color(0xFF0D1B6E),
        secondary = Color(0xFF565E7D),
        onSecondary = Color(0xFFFFFFFF),
        background = Color(0xFFFAFAFC),
        onBackground = Color(0xFF1A1B21),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF1A1B21),
        surfaceVariant = Color(0xFFF0F1F7),
        onSurfaceVariant = Color(0xFF5E6275),
        outlineVariant = Color(0xFFE2E4EE),
    )
    ThemeSeed.Terracotta -> lightColorScheme(
        primary = Color(0xFFB4532A),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFEDE6),
        onPrimaryContainer = Color(0xFF3A1000),
        secondary = Color(0xFF76574C),
        onSecondary = Color(0xFFFFFFFF),
        background = Color(0xFFFCF9F7),
        onBackground = Color(0xFF201A18),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF201A18),
        surfaceVariant = Color(0xFFF6EFEA),
        onSurfaceVariant = Color(0xFF6F5E57),
        outlineVariant = Color(0xFFEBE0DA),
    )
}

private fun darkSchemeFor(seed: ThemeSeed): ColorScheme = when (seed) {
    ThemeSeed.Sage -> darkColorScheme(
        primary = Color(0xFF7AD3BC),
        onPrimary = Color(0xFF00382D),
        primaryContainer = Color(0xFF163B32),
        onPrimaryContainer = Color(0xFFCBEFE5),
        secondary = Color(0xFFA7C1B7),
        onSecondary = Color(0xFF1D352E),
        background = Color(0xFF0E1110),
        onBackground = Color(0xFFE6EAE8),
        surface = Color(0xFF151918),
        onSurface = Color(0xFFE6EAE8),
        surfaceVariant = Color(0xFF1D2321),
        onSurfaceVariant = Color(0xFF96A39E),
        outlineVariant = Color(0xFF28302D),
    )
    ThemeSeed.Indigo -> darkColorScheme(
        primary = Color(0xFFB6C4FF),
        onPrimary = Color(0xFF112978),
        primaryContainer = Color(0xFF253EA0),
        onPrimaryContainer = Color(0xFFDCE1FF),
        secondary = Color(0xFFBFC5E8),
        onSecondary = Color(0xFF29304C),
        background = Color(0xFF101116),
        onBackground = Color(0xFFE3E2E9),
        surface = Color(0xFF171920),
        onSurface = Color(0xFFE3E2E9),
        surfaceVariant = Color(0xFF20232E),
        onSurfaceVariant = Color(0xFF9DA2B8),
        outlineVariant = Color(0xFF2C303F),
    )
    ThemeSeed.Terracotta -> darkColorScheme(
        primary = Color(0xFFFFB59D),
        onPrimary = Color(0xFF5F2107),
        primaryContainer = Color(0xFF883919),
        onPrimaryContainer = Color(0xFFFFDBD0),
        secondary = Color(0xFFE7BDB0),
        onSecondary = Color(0xFF442A21),
        background = Color(0xFF14100E),
        onBackground = Color(0xFFEDE0DC),
        surface = Color(0xFF1C1715),
        onSurface = Color(0xFFEDE0DC),
        surfaceVariant = Color(0xFF27201D),
        onSurfaceVariant = Color(0xFFB5A29B),
        outlineVariant = Color(0xFF362D29),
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
        typography = MementoTypography,
        shapes = LifeOsShapes,
        content = content,
    )
}
