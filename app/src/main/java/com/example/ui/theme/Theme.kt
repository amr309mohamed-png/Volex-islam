package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val VolexLightColorScheme = lightColorScheme(
    primary = Brand900,
    onPrimary = Color.White,
    primaryContainer = Brand100,
    onPrimaryContainer = Brand950,
    secondary = Gold600,
    onSecondary = Color.White,
    secondaryContainer = Gold100,
    onSecondaryContainer = Gold700,
    tertiary = Brand600,
    onTertiary = Color.White,
    tertiaryContainer = Brand50,
    onTertiaryContainer = Brand800,
    background = PaperLight,
    onBackground = InkStrong,
    surface = Color.White,
    onSurface = InkStrong,
    surfaceVariant = PaperLight,
    onSurfaceVariant = InkSoft,
    outline = SubtleBorderLight,
    outlineVariant = Brand100,
    error = Color(0xFFDC2626),
    onError = Color.White,
)

private val VolexDarkColorScheme = darkColorScheme(
    primary = Brand300,
    onPrimary = Brand950,
    primaryContainer = Brand800,
    onPrimaryContainer = Brand50,
    secondary = Gold400,
    onSecondary = Brand950,
    secondaryContainer = Color(0xFF452D08),
    onSecondaryContainer = Gold200,
    tertiary = Brand300,
    onTertiary = Brand950,
    background = DarkCanvas,
    onBackground = DarkInkStrong,
    surface = DarkSurface,
    onSurface = DarkInkStrong,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkInkSoft,
    outline = DarkSubtleBorder,
    outlineVariant = Color(0xFF0E3C31),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
)

val VolexShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun VolexIslamTheme(
    isArabic: Boolean = true,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) VolexDarkColorScheme else VolexLightColorScheme
    val extendedColors = if (darkTheme) DarkVolexColors else LightVolexColors
    val typography = remember(isArabic) { volexTypography(isArabic) }
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalVolexColors provides extendedColors,
        LocalLayoutDirection provides layoutDirection,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = VolexShapes,
            content = content,
        )
    }
}
