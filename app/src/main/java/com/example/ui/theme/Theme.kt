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

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = AmberSecondary,
    onSecondary = Color.White,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = OnAmberContainer,
    tertiary = SkyTertiary,
    onTertiary = Color.White,
    tertiaryContainer = SkyContainer,
    onTertiaryContainer = OnSkyContainer,
    error = CoralAlert,
    onError = Color.White,
    errorContainer = CoralContainer,
    onErrorContainer = OnCoralContainer,
    background = CreamBackground,
    onBackground = InkPrimary,
    surface = SoftCardSurface,
    onSurface = InkPrimary,
    surfaceVariant = SoftMintSurface,
    onSurfaceVariant = InkSecondary,
    outline = WarmSandBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldBrightDark,
    onPrimary = OnEmeraldContainer,
    primaryContainer = EmeraldDark,
    onPrimaryContainer = EmeraldContainer,
    secondary = AmberBrightDark,
    onSecondary = OnAmberContainer,
    secondaryContainer = Color(0xFF4B3204),
    onSecondaryContainer = AmberContainer,
    tertiary = SkyBrightDark,
    onTertiary = OnSkyContainer,
    tertiaryContainer = Color(0xFF0C3A52),
    onTertiaryContainer = SkyContainer,
    error = CoralBrightDark,
    onError = OnCoralContainer,
    errorContainer = Color(0xFF5A1123),
    onErrorContainer = CoralContainer,
    background = MidnightTealBg,
    onBackground = CreamTextDark,
    surface = MidnightTealSurface,
    onSurface = CreamTextDark,
    surfaceVariant = MidnightTealCard,
    onSurfaceVariant = MutedMintDark,
    outline = Color(0xFF2D4F43)
)

private val MasarShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun MasarAlQiyamTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MasarTypography,
            shapes = MasarShapes,
            content = content
        )
    }
}
