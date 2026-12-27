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
    val silver: Color,
    val purityGreen: Color,
    val purityGreenBg: Color,
    val purityAmber: Color,
    val purityAmberBg: Color,
    val purityRed: Color,
    val purityRedBg: Color,
    val cardBorder: Color,
    val chartColors: List<Color>
)

private val DarkAssayPalette = AssayPalette(
    isDark = true, gold = Color(0xFFE5B342), silver = Color(0xFFC7D0DB),
    purityGreen = Color(0xFF22C55E), purityGreenBg = Color(0xFF102A1E),
    purityAmber = Color(0xFFF59E0B), purityAmberBg = Color(0xFF2D220D),
    purityRed = Color(0xFFEF4444), purityRedBg = Color(0xFF311417),
    cardBorder = Color(0xFF2E3846),
    chartColors = listOf(Color(0xFF3B82F6), Color(0xFF10B981), Color(0xFFE5B342), Color(0xFFF97316), Color(0xFF8B5CF6), Color(0xFF06B6D4), Color(0xFFEC4899), Color(0xFF94A3B8))
)

private val LightAssayPalette = AssayPalette(
    isDark = false, gold = Color(0xFFB47B09), silver = Color(0xFF526071),
    purityGreen = Color(0xFF15803D), purityGreenBg = Color(0xFFE6F6EC),
    purityAmber = Color(0xFFB45309), purityAmberBg = Color(0xFFFEF3C7),
    purityRed = Color(0xFFB91C1C), purityRedBg = Color(0xFFFEE2E2),
    cardBorder = Color(0xFFD3DCE6),
    chartColors = listOf(Color(0xFF1D4ED8), Color(0xFF059669), Color(0xFFB47B09), Color(0xFFEA580C), Color(0xFF7C3AED), Color(0xFF0891B2), Color(0xFFDB2777), Color(0xFF475569))
)

val LocalAssayPalette = staticCompositionLocalOf { DarkAssayPalette }

private val DarkColors = darkColorScheme(
    primary = Color(0xFF3B6EF5), onPrimary = Color.White,
    primaryContainer = Color(0xFF1C3473), onPrimaryContainer = Color(0xFFDCE5FF),
    secondary = Color(0xFFC7D0DB), onSecondary = Color(0xFF111419),
    secondaryContainer = Color(0xFF28313D), onSecondaryContainer = Color(0xFFE6ECF3),
    tertiary = Color(0xFFE5B342), onTertiary = Color(0xFF1D1500),
    background = Color(0xFF111419), onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF181D24), onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF222933), onSurfaceVariant = Color(0xFFA6B2C1),
    outline = Color(0xFF374352), error = Color(0xFFEF4444), onError = Color.White
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF1D4ED8), onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE), onPrimaryContainer = Color(0xFF0F2B72),
    secondary = Color(0xFF475569), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2E8F0), onSecondaryContainer = Color(0xFF1E293B),
    tertiary = Color(0xFFB47B09), onTertiary = Color.White,
    background = Color(0xFFF3F6FA), onBackground = Color(0xFF111827),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFE9EEF5), onSurfaceVariant = Color(0xFF4B5563),
    outline = Color(0xFFCBD5E1), error = Color(0xFFB91C1C), onError = Color.White
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 11.5.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 10.5.sp, fontWeight = FontWeight.Medium)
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
