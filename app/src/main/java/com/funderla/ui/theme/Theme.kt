package com.funderla.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class FunderlaExtendedColors(
    val primary: Color,
    val primaryDark: Color,
    val primarySoft: Color,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val pink: Color,
    val yellow: Color,
    val teal: Color,
    val lightBlue: Color,
    val greenInvest: Color,
    val greenInvestDark: Color,
    val glassOverlay: Color,
    val glassBorder: Color,
    val danger: Color,
    val divider: Color,
    val isDark: Boolean
)

private val LightExtendedColors = FunderlaExtendedColors(
    primary = Primary,
    primaryDark = PrimaryDark,
    primarySoft = PrimarySoft,
    background = BackgroundLight,
    surface = SurfaceLight,
    surfaceVariant = Color(0xFFF6F2FF),
    textPrimary = TextPrimaryLight,
    textSecondary = TextSecondaryLight,
    pink = PastelPink,
    yellow = PastelYellow,
    teal = PastelTeal,
    lightBlue = PastelLightBlue,
    greenInvest = GreenInvest,
    greenInvestDark = GreenInvestDark,
    glassOverlay = GlassOverlayLight,
    glassBorder = GlassBorderLight,
    danger = DangerRed,
    divider = Color(0xFFE9E1F8),
    isDark = false
)

private val DarkExtendedColors = FunderlaExtendedColors(
    primary = Primary,
    primaryDark = PrimaryDark,
    primarySoft = PrimarySoftDark,
    background = BackgroundDark,
    surface = SurfaceDark,
    surfaceVariant = Color(0xFF2B1F4A),
    textPrimary = TextPrimaryDark,
    textSecondary = TextSecondaryDark,
    pink = PastelPinkDark,
    yellow = PastelYellowDark,
    teal = PastelTealDark,
    lightBlue = PastelLightBlueDark,
    greenInvest = GreenInvest,
    greenInvestDark = GreenInvestDark,
    glassOverlay = GlassOverlayDark,
    glassBorder = GlassBorderDark,
    danger = DangerRedDark,
    divider = Color(0xFF342756),
    isDark = true
)

val LocalFunderlaColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    primaryContainer = PrimarySoft,
    onPrimaryContainer = PrimaryDark,
    secondary = PrimaryDark,
    onSecondary = Color.White,
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = Color(0xFFF6F2FF),
    onSurfaceVariant = TextSecondaryLight,
    error = DangerRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    primaryContainer = PrimarySoftDark,
    onPrimaryContainer = TextPrimaryDark,
    secondary = PrimarySoft,
    onSecondary = PrimaryDark,
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = Color(0xFF2B1F4A),
    onSurfaceVariant = TextSecondaryDark,
    error = DangerRedDark,
    onError = Color.Black
)

object FunderlaTheme {
    val colors: FunderlaExtendedColors
        @Composable
        get() = LocalFunderlaColors.current
}

@Composable
fun FunderlaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    language: String = "Bahasa Indonesia",
    content: @Composable () -> Unit
) {
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val strings = stringsForLanguage(language)

    CompositionLocalProvider(
        LocalFunderlaColors provides extendedColors,
        LocalAppStrings provides strings
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FunderlaTypography,
            shapes = FunderlaShapes,
            content = content
        )
    }
}
