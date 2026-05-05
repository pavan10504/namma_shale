package com.example.namma_shale.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ── Premium Light Mode Colors ──
val LightBackground = Color(0xFFF5F7FB)
val LightSurface = Color(0xFFFFFFFF)
val LightPrimary = Color(0xFF1B3A6B)        // Deep navy blue
val LightOnPrimary = Color(0xFFFFFFFF)
val LightSecondary = Color(0xFF00897B)       // Teal
val LightOnSecondary = Color(0xFFFFFFFF)
val LightTertiary = Color(0xFF7C4DFF)        // Vivid purple accent
val LightOnSurface = Color(0xFF1A1D23)
val LightOnBackground = Color(0xFF1A1D23)
val LightOutline = Color(0xFFD0D7E2)
val LightSurfaceVariant = Color(0xFFEDF1F7)
val LightPrimaryContainer = Color(0xFFDAE4F5)
val LightOnPrimaryContainer = Color(0xFF0D2344)

// ── Premium Dark Mode Colors ──
val DarkBackground = Color(0xFF0C1018)
val DarkSurface = Color(0xFF141A24)
val DarkPrimary = Color(0xFF7EB4FF)          // Soft sky blue
val DarkOnPrimary = Color(0xFF002F65)
val DarkSecondary = Color(0xFF80CBC4)
val DarkOnSecondary = Color(0xFF003733)
val DarkTertiary = Color(0xFFB388FF)
val DarkOnSurface = Color(0xFFE4EAF4)
val DarkOnBackground = Color(0xFFCDD9E5)
val DarkOutline = Color(0xFF2E3642)
val DarkSurfaceVariant = Color(0xFF1C2330)
val DarkPrimaryContainer = Color(0xFF1E3555)
val DarkOnPrimaryContainer = Color(0xFFD0E2FF)

// ── Condition Colors ──
val ConditionGreenLight = Color(0xFF1B8A4A)
val ConditionGreenDark = Color(0xFF5EC77E)
val ConditionAmberLight = Color(0xFFE5870E)
val ConditionAmberDark = Color(0xFFFFC164)
val ConditionRedLight = Color(0xFFC62828)
val ConditionRedDark = Color(0xFFEF9A9A)

// ── Stat Card Colors ──
val StatTotalLight = Color(0xFF1B3A6B)
val StatTotalDark = Color(0xFF7EB4FF)
val StatWorkingLight = Color(0xFF1B8A4A)
val StatWorkingDark = Color(0xFF5EC77E)
val StatRepairLight = Color(0xFFE5870E)
val StatRepairDark = Color(0xFFFFC164)
val StatLostLight = Color(0xFFC62828)
val StatLostDark = Color(0xFFEF9A9A)

val ErrorLight = Color(0xFFB3261E)
val ErrorDark = Color(0xFFF2B8B5)

// ── Gradient Definitions ──
val PrimaryGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF1B3A6B), Color(0xFF2B5EA7))
)

val PrimaryGradientVertical = Brush.verticalGradient(
    colors = listOf(Color(0xFF1B3A6B), Color(0xFF2B5EA7))
)

val AccentGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF00897B), Color(0xFF26A69A))
)

val WarmGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFFE5870E), Color(0xFFF4A939))
)

val DangerGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFFC62828), Color(0xFFEF5350))
)

val SplashGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF0D2344), Color(0xFF1B3A6B), Color(0xFF2B5EA7))
)

val SplashGradientDark = Brush.verticalGradient(
    colors = listOf(Color(0xFF050810), Color(0xFF0C1018), Color(0xFF141A24))
)

val CardShimmerLight = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFFF5F7FB),
        Color(0xFFFFFFFF),
        Color(0xFFF5F7FB)
    )
)

// ── Bottom Nav Tint ──
val BottomNavSelected = Color(0xFF1B3A6B)
val BottomNavUnselected = Color(0xFF8A94A6)
val BottomNavSelectedDark = Color(0xFF7EB4FF)
val BottomNavUnselectedDark = Color(0xFF5A6478)