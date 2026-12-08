package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = ChakraNavy,
    onPrimary = Color.White,
    primaryContainer = ChakraNavyContainer,
    onPrimaryContainer = ChakraNavyDark,
    secondary = SaffronPrimary,
    onSecondary = Color.White,
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = SaffronOnContainer,
    tertiary = EmeraldGreen,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldOnContainer,
    background = IvoryBackground,
    onBackground = TextPrimaryLight,
    surface = WarmPaperSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = SoftParchmentVariant,
    onSurfaceVariant = TextSecondaryLight,
    outline = OutlineWarm,
    error = AlertCrimson,
    onError = Color.White,
    errorContainer = AlertCrimsonContainer,
    onErrorContainer = Color(0xFF410002)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9AC2F5),
    onPrimary = ChakraNavyDark,
    primaryContainer = ChakraNavyLight,
    onPrimaryContainer = Color(0xFFE6F0FF),
    secondary = SaffronBright,
    onSecondary = Color(0xFF3A1500),
    secondaryContainer = Color(0xFF6B2D05),
    onSecondaryContainer = SaffronContainer,
    tertiary = EmeraldBright,
    onTertiary = Color(0xFF003819),
    tertiaryContainer = Color(0xFF0C5228),
    onTertiaryContainer = EmeraldContainer,
    background = MidnightBackground,
    onBackground = TextPrimaryDark,
    surface = MidnightSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    outline = MidnightOutline,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ViksitBharatTheme(
    darkThemeMode: Int = 0, // 0 = System, 1 = Light, 2 = Dark
    fontScale: Float = 1.0f,
    isRtl: Boolean = false,
    content: @Composable () -> Unit
) {
    val useDark = when (darkThemeMode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = if (useDark) DarkColors else LightColors,
            typography = buildAppTypography(fontScale),
            shapes = AppShapes,
            content = content
        )
    }
}
