package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class StudyPlannerColors(
    val isDark: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val card: Color,
    val cardBorder: Color,
    val bannerStart: Color,
    val bannerEnd: Color,
    val pillTrack: Color,
    val inkPrimary: Color,
    val inkMuted: Color,
    val inkSubtle: Color,
    val accent: Color,
    val accentSoft: Color,
    val sparkle: Color,
    val ribbon: Color,
    val navBackground: Color,
    val danger: Color,
    val dangerSoft: Color,
    val success: Color,
    val successSoft: Color,
    val exam: Color,
    val examSoft: Color,
)

private val LightPlannerColors = StudyPlannerColors(
    isDark = false,
    bgTop = GreenMistTop,
    bgMid = GreenMistMid,
    bgBottom = GreenMistBottom,
    card = CardWhite,
    cardBorder = GreenBorder,
    bannerStart = GreenSoftDeep,
    bannerEnd = GreenSoft,
    pillTrack = GreenGlow,
    inkPrimary = ForestInk,
    inkMuted = ForestMuted,
    inkSubtle = ForestSubtle,
    accent = GreenPrimary,
    accentSoft = GreenSoft,
    sparkle = Color(0xFF9AC9AE),
    ribbon = Color(0xFF8EC0A3),
    navBackground = PureWhite,
    danger = RoseDanger,
    dangerSoft = RoseDangerSoft,
    success = MintSuccess,
    successSoft = MintSuccessSoft,
    exam = AmberExam,
    examSoft = AmberExamSoft,
)

private val DarkPlannerColors = StudyPlannerColors(
    isDark = true,
    bgTop = DarkBackground,
    bgMid = DarkBackgroundMid,
    bgBottom = DarkBackground,
    card = DarkSurface,
    cardBorder = DarkBorder,
    bannerStart = Color(0xFF254536),
    bannerEnd = Color(0xFF1C3629),
    pillTrack = DarkSurfaceVariant,
    inkPrimary = DarkInk,
    inkMuted = DarkMuted,
    inkSubtle = Color(0xFF799D89),
    accent = DarkPrimary,
    accentSoft = DarkSurfaceVariant,
    sparkle = Color(0xFF5D9A7A),
    ribbon = Color(0xFF548A6E),
    navBackground = Color(0xFF15251E),
    danger = Color(0xFFF09AB6),
    dangerSoft = Color(0xFF442535),
    success = Color(0xFF8CD3BA),
    successSoft = Color(0xFF1E3C31),
    exam = Color(0xFFF0BA80),
    examSoft = Color(0xFF433223),
)

val LocalPlannerColors = staticCompositionLocalOf { LightPlannerColors }

private val LightColorScheme = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = PureWhite,
    primaryContainer = GreenSoft,
    onPrimaryContainer = ForestInk,
    secondary = GreenPrimaryDark,
    onSecondary = PureWhite,
    secondaryContainer = GreenPill,
    onSecondaryContainer = ForestInk,
    background = GreenMistTop,
    onBackground = ForestInk,
    surface = PureWhite,
    onSurface = ForestInk,
    surfaceVariant = GreenGlow,
    onSurfaceVariant = ForestMuted,
    outline = GreenBorder,
    error = RoseDanger,
    onError = PureWhite,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkSurfaceVariant,
    onPrimaryContainer = DarkInk,
    secondary = Color(0xFFA7DFC0),
    onSecondary = DarkOnPrimary,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkInk,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMuted,
    outline = DarkBorder,
    error = Color(0xFFF09AB6),
    onError = Color(0xFF3E1222),
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun StudyPlannerTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val plannerColors = if (darkTheme) DarkPlannerColors else LightPlannerColors
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalPlannerColors provides plannerColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
