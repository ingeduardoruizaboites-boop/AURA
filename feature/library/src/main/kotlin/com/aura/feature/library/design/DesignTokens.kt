package com.aura.feature.library.design

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object AuraColors {

    val DarkBackground = Color(0xFF0A0A0A)
    val DarkSurface = Color(0xFF1A1A1A)
    val DarkGlassSurface = Color.White.copy(alpha = 0.08f)
    val DarkGlassBorder = Color.White.copy(alpha = 0.12f)
    val DarkTextPrimary = Color(0xFFFFFFFF)
    val DarkTextSecondary = Color(0xFF9E9E9E)

    val LightBackground = Color(0xFFFFFFFF)
    val LightSurface = Color(0xFFF5F5F5)
    val LightGlassSurface = Color.Black.copy(alpha = 0.06f)
    val LightGlassBorder = Color.Black.copy(alpha = 0.08f)
    val LightTextPrimary = Color(0xFF121212)
    val LightTextSecondary = Color(0xFF6F6F6F)

    val Accent = Color(0xFF3B82F6)
    val Error = Color(0xFFEF4444)
}

object AuraSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
}

object AuraRadii {
    val Small = 12.dp
    val Medium = 16.dp
    val Large = 24.dp
    val Pill = 999.dp
}

object AuraMotion {
    const val MicroInteractionMs = 200
    const val ScreenTransitionMs = 350
    const val PlayerExpansionMs = 400
    const val BounceMs = 500
    val MicroEasing = FastOutSlowInEasing
    val ScreenEasing = FastOutSlowInEasing
    val BounceEasing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1.0f)
}
