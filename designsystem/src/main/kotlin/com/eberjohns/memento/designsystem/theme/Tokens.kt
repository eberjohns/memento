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
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
)

object LifeOsStatusColors {
    val successLight = Color(0xFF1E7A4C)
    val successDark = Color(0xFF6DD59C)
    val warningLight = Color(0xFFB26A00)
    val warningDark = Color(0xFFFFB74D)
}

enum class ThemeSeed(val label: String) {
    Sage("Sage"),
    Indigo("Indigo"),
    Terracotta("Terracotta"),
}
