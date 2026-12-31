package com.eberjohns.memento.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object LifeOsSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
    val xxl = 48.dp
}

val LifeOsShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(18.dp),
)

object AppleColors {
    val systemBlueLight = Color(0xFF007AFF)
    val systemBlueDark = Color(0xFF0A84FF)
    val systemRedLight = Color(0xFFFF3B30)
    val systemRedDark = Color(0xFFFF453A)
    val systemGreenLight = Color(0xFF34C759)
    val systemGreenDark = Color(0xFF30D158)
    val systemOrangeLight = Color(0xFFFF9500)
    val systemOrangeDark = Color(0xFFFF9F0A)
}

enum class ThemeSeed(val label: String) {
    Sage("iOS Blue"),
    Indigo("Indigo"),
    Terracotta("Notes Gold"),
}
