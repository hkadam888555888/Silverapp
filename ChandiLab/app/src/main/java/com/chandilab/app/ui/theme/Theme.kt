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
    val heroMid: Color,
    val heroEnd: Color,
    val heroBorder: Color,
    val heroInk: Color,
    val heroMuted: Color,
    val heroGold: Color,
    val heroPositive: Color,
    val heroNegative: Color,
    val surfaceElevated: Color,
    val cardTop: Color,
    val cardBottom: Color,
    val cardHighlight: Color,
    val cardBevelBottom: Color,
    val wellTop: Color,
    val wellBottom: Color,
    val shadowAmbient: Color,
    val shadowSpot: Color,
    val clayBlueTop: Color,
    val clayBlueBottom: Color,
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
    goldBg = Color(0xFF28200F),
    silver = Color(0xFFC5D0DE),
    heroStart = Color(0xFF1462D8),
    heroMid = Color(0xFF124BB8),
    heroEnd = Color(0xFF0E2F82),
    heroBorder = Color(0xFF5FA8FF),
    heroInk = Color(0xFFF1F5F9),
    heroMuted = Color(0xFFDCEBFF),
    heroGold = Color(0xFFFFE066),
    heroPositive = Color(0xFF6EE7B7),
    heroNegative = Color(0xFFFCA5A5),
    surfaceElevated = Color(0xFF1E2836),
    cardTop = Color(0xFF212C3B),
    cardBottom = Color(0xFF141B25),
    cardHighlight = Color(0x38FFFFFF),
    cardBevelBottom = Color(0xA805080D),
    wellTop = Color(0xFF0E141C),
    wellBottom = Color(0xFF1A2330),
    shadowAmbient = Color(0x8A000000),
    shadowSpot = Color(0xB3000000),
    clayBlueTop = Color(0xFF22A6FF),
    clayBlueBottom = Color(0xFF1355E8),
    purityGreen = Color(0xFF34D399),
    purityGreenBg = Color(0xFF0E261C),
    purityAmber = Color(0xFFF5A623),
    purityAmberBg = Color(0xFF2B1F0A),
    purityRed = Color(0xFFF26666),
    purityRedBg = Color(0xFF2E1416),
    cardBorder = Color(0xFF2D3A4D),
    dividerSubtle = Color(0xFF232F3F),
    chartColors = listOf(
        Color(0xFF60A5FA), Color(0xFF10B981), Color(0xFFE8B949), Color(0xFFF97316),
        Color(0xFF8B5CF6), Color(0xFF06B6D4), Color(0xFFEC4899), Color(0xFF94A3B8)
    ),
    avatarColors = listOf(
        Color(0xFF2563EB), Color(0xFF0D9488), Color(0xFFD97706),
        Color(0xFF7C3AED), Color(0xFFDB2777), Color(0xFF0284C7)
    )
)

private val LightAssayPalette = AssayPalette(
    isDark = false,
    gold = Color(0xFF8F5B02),
    goldBg = Color(0xFFFCF4E3),
    silver = Color(0xFF475569),
    heroStart = Color(0xFF1263DA),
    heroMid = Color(0xFF104EC0),
    heroEnd = Color(0xFF0E3491),
    heroBorder = Color(0xFF7AC4FF),
    heroInk = Color(0xFFF8FAFC),
    heroMuted = Color(0xFFE0EEFF),
    heroGold = Color(0xFFFFE47A),
    heroPositive = Color(0xFF6EE7B7),
    heroNegative = Color(0xFFFECACA),
    surfaceElevated = Color(0xFFFFFFFF),
    cardTop = Color(0xFFFFFFFF),
    cardBottom = Color(0xFFEFF4FB),
    cardHighlight = Color(0xF5FFFFFF),
    cardBevelBottom = Color(0xFFC6D3E3),
    wellTop = Color(0xFFD8E1EC),
    wellBottom = Color(0xFFF2F6FC),
    shadowAmbient = Color(0x384A607A),
    shadowSpot = Color(0x47283D56),
    clayBlueTop = Color(0xFF28B3FF),
    clayBlueBottom = Color(0xFF145CE8),
    purityGreen = Color(0xFF146C34),
    purityGreenBg = Color(0xFFE8F5ED),
    purityAmber = Color(0xFFB45309),
    purityAmberBg = Color(0xFFFEF4DC),
    purityRed = Color(0xFFB91C1C),
    purityRedBg = Color(0xFFFEE8E8),
    cardBorder = Color(0xFFD5DFEC),
    dividerSubtle = Color(0xFFE3EAF3),
    chartColors = listOf(
        Color(0xFF1D4ED8), Color(0xFF059669), Color(0xFF8F5B02), Color(0xFFEA580C),
        Color(0xFF7C3AED), Color(0xFF0891B2), Color(0xFFDB2777), Color(0xFF475569)
    ),
    avatarColors = listOf(
        Color(0xFF1D4ED8), Color(0xFF0F766E), Color(0xFFB45309),
        Color(0xFF6D28D9), Color(0xFF9D174D), Color(0xFF0369A1)
    )
)

val LocalAssayPalette = staticCompositionLocalOf { DarkAssayPalette }

private val DarkColors = darkColorScheme(
    primary = Color(0xFF60A5FA), onPrimary = Color(0xFF0B1220),
    primaryContainer = Color(0xFF1A3570), onPrimaryContainer = Color(0xFFDCE8FF),
    secondary = Color(0xFFC5D0DE), onSecondary = Color(0xFF0F141A),
    secondaryContainer = Color(0xFF222D3D), onSecondaryContainer = Color(0xFFE8EEF5),
    tertiary = Color(0xFFE8B949), onTertiary = Color(0xFF1D1500),
    background = Color(0xFF0A0F17), onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF17202C), onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E2836), onSurfaceVariant = Color(0xFFA2B0C4),
    outline = Color(0xFF5D6E84), error = Color(0xFFF26666), onError = Color(0xFF2A0808)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF1554D6), onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFF), onPrimaryContainer = Color(0xFF0E2C73),
    secondary = Color(0xFF475569), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE1E8F2), onSecondaryContainer = Color(0xFF1E293B),
    tertiary = Color(0xFF8F5B02), onTertiary = Color.White,
    background = Color(0xFFE6ECF4), onBackground = Color(0xFF0F172A),
    surface = Color(0xFFF8FAFD), onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFDDE5F0), onSurfaceVariant = Color(0xFF445063),
    outline = Color(0xFF6E7F94), error = Color(0xFFB91C1C), onError = Color.White
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp, fontFeatureSettings = "tnum"),
    headlineMedium = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.25).sp, fontFeatureSettings = "tnum"),
    titleLarge = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.1).sp, fontFeatureSettings = "tnum"),
    titleMedium = TextStyle(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.05.sp, fontFeatureSettings = "tnum"),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.1.sp),
    bodyMedium = TextStyle(fontSize = 13.5.sp, lineHeight = 19.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.1.sp),
    labelLarge = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp, fontFeatureSettings = "tnum"),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.15.sp, fontFeatureSettings = "tnum"),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 15.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.15.sp, fontFeatureSettings = "tnum")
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
