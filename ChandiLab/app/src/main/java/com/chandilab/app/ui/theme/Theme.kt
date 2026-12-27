package com.chandilab.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

data class AssayPalette(
    val isDark: Boolean,
    val gold: Color,
    val goldBg: Color,
    val silver: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val heroBorder: Color,
    val surfaceElevated: Color,
    val purityGreen: Color,
    val purityGreenBg: Color,
    val purityAmber: Color,
    val purityAmberBg: Color,
    val purityRed: Color,
    val purityRedBg: Color,
    val cardBorder: Color,
    val dividerSubtle: Color,
    val chartColors: List<Color>,
    val avatarColors: List<Color>
)

private val DarkAssayPalette = AssayPalette(
    isDark = true,
    gold = Color(0xFFE8B949),
    goldBg = Color(0xFF2B2210),
    silver = Color(0xFFC9D4E2),
    heroStart = Color(0xFF1D3574),
    heroEnd = Color(0xFF121826),
    heroBorder = Color(0xFF33529E),
    surfaceElevated = Color(0xFF1F2733),
    purityGreen = Color(0xFF2BD16B),
    purityGreenBg = Color(0xFF0E291A),
    purityAmber = Color(0xFFF6A81B),
    purityAmberBg = Color(0xFF2E2109),
    purityRed = Color(0xFFF25555),
    purityRedBg = Color(0xFF321316),
    cardBorder = Color(0xFF2B3544),
    dividerSubtle = Color(0xFF232C39),
    chartColors = listOf(
        Color(0xFF4285F4), Color(0xFF10B981), Color(0xFFE8B949), Color(0xFFF97316),
        Color(0xFF8B5CF6), Color(0xFF06B6D4), Color(0xFFEC4899), Color(0xFF94A3B8)
    ),
    avatarColors = listOf(
        Color(0xFF2563EB), Color(0xFF0D9488), Color(0xFFB45309),
        Color(0xFF7C3AED), Color(0xFFBE185D), Color(0xFF0369A1)
    )
)

private val LightAssayPalette = AssayPalette(
    isDark = false,
    gold = Color(0xFFA97106),
    goldBg = Color(0xFFFEF6E4),
    silver = Color(0xFF4B596A),
    heroStart = Color(0xFF1A3A8A),
    heroEnd = Color(0xFF0F2047),
    heroBorder = Color(0xFF2D55B8),
    surfaceElevated = Color(0xFFFFFFFF),
    purityGreen = Color(0xFF15803D),
    purityGreenBg = Color(0xFFE5F6EC),
    purityAmber = Color(0xFFB45309),
    purityAmberBg = Color(0xFFFEF3C7),
    purityRed = Color(0xFFB91C1C),
    purityRedBg = Color(0xFFFEE2E2),
    cardBorder = Color(0xFFD6DFE9),
    dividerSubtle = Color(0xFFE7ECF2),
    chartColors = listOf(
        Color(0xFF1D4ED8), Color(0xFF059669), Color(0xFFA97106), Color(0xFFEA580C),
        Color(0xFF7C3AED), Color(0xFF0891B2), Color(0xFFDB2777), Color(0xFF475569)
    ),
    avatarColors = listOf(
        Color(0xFF1D4ED8), Color(0xFF0F766E), Color(0xFFB45309),
        Color(0xFF6D28D9), Color(0xFF9D174D), Color(0xFF0369A1)
    )
)

val LocalAssayPalette = staticCompositionLocalOf { DarkAssayPalette }

private val DarkColors = darkColorScheme(
    primary = Color(0xFF3E74F7), onPrimary = Color.White,
    primaryContainer = Color(0xFF1B3370), onPrimaryContainer = Color(0xFFDCE6FF),
    secondary = Color(0xFFC9D4E2), onSecondary = Color(0xFF10141B),
    secondaryContainer = Color(0xFF26303E), onSecondaryContainer = Color(0xFFE8EEF5),
    tertiary = Color(0xFFE8B949), onTertiary = Color(0xFF1D1500),
    background = Color(0xFF0E1218), onBackground = Color(0xFFF3F6FA),
    surface = Color(0xFF161C24), onSurface = Color(0xFFF3F6FA),
    surfaceVariant = Color(0xFF1F2732), onSurfaceVariant = Color(0xFF9EAABA),
    outline = Color(0xFF344050), error = Color(0xFFF25555), onError = Color.White
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF1D4ED8), onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE), onPrimaryContainer = Color(0xFF0F2B72),
    secondary = Color(0xFF475569), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2E8F0), onSecondaryContainer = Color(0xFF1E293B),
    tertiary = Color(0xFFA97106), onTertiary = Color.White,
    background = Color(0xFFF1F5F9), onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE6ECF3), onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1), error = Color(0xFFB91C1C), onError = Color.White
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.6).sp, fontFeatureSettings = "tnum"),
    headlineMedium = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp, fontFeatureSettings = "tnum"),
    titleLarge = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
    titleMedium = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
    bodyLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.Normal, lineHeight = 19.sp),
    labelLarge = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
    labelMedium = TextStyle(fontSize = 11.5.sp, fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum"),
    labelSmall = TextStyle(fontSize = 10.5.sp, fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum")
)

@Composable
fun ChandiLabTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
    val palette = if (darkTheme) DarkAssayPalette else LightAssayPalette
    val colors = if (darkTheme) DarkColors else LightColors
    CompositionLocalProvider(LocalAssayPalette provides palette) {
        MaterialTheme(colorScheme = colors, typography = AppTypography, content = content)
    }
}

@Composable
fun purityColor(purityPercent: Double): Color {
    val p = LocalAssayPalette.current
    return when {
        purityPercent >= 92.5 -> p.purityGreen
        purityPercent >= 80.0 -> p.purityAmber
        else -> p.purityRed
    }
}

@Composable
fun purityBgColor(purityPercent: Double): Color {
    val p = LocalAssayPalette.current
    return when {
        purityPercent >= 92.5 -> p.purityGreenBg
        purityPercent >= 80.0 -> p.purityAmberBg
        else -> p.purityRedBg
    }
}

fun purityShortLabel(purityPercent: Double): String = when {
    purityPercent >= 99.9 -> "Fine 999"
    purityPercent >= 92.5 -> "Sterling"
    purityPercent >= 80.0 -> "Standard"
    purityPercent >= 60.0 -> "Medium"
    else -> "Low"
}
