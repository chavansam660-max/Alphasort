package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = PrimarySoftLight,
    onPrimaryContainer = BrandNavy,
    secondary = BrandIndigo,
    onSecondary = Color.White,
    tertiary = OkGreen,
    onTertiary = Color.White,
    background = BgLight,
    onBackground = InkLight,
    surface = CardLight,
    onSurface = InkLight,
    surfaceVariant = SubtleSurfaceLight,
    onSurfaceVariant = MutedLight,
    outline = BorderLight,
    outlineVariant = BorderStrongLight,
    error = BadRed,
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF3B82F6),
    onPrimary = Color.White,
    primaryContainer = PrimarySoftDark,
    onPrimaryContainer = Color(0xFFBFDBFE),
    secondary = Color(0xFF6366F1),
    onSecondary = Color.White,
    tertiary = Color(0xFF22C55E),
    onTertiary = Color.White,
    background = BgDark,
    onBackground = InkDark,
    surface = CardDark,
    onSurface = InkDark,
    surfaceVariant = SubtleSurfaceDark,
    onSurfaceVariant = MutedDark,
    outline = BorderDark,
    outlineVariant = BorderStrongDark,
    error = Color(0xFFEF4444),
    onError = Color.White,
)

val AlphaSortShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

object AlphaSortThemeTokens {
    val colors: AlphaSortColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAlphaSortColors.current
}

@Composable
fun AlphaSortTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkAlphaSortColors else LightAlphaSortColors

    CompositionLocalProvider(LocalAlphaSortColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AlphaSortTypography,
            shapes = AlphaSortShapes,
            content = content,
        )
    }
}
