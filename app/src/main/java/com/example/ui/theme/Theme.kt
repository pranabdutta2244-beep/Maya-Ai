package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MayaLightColorScheme = lightColorScheme(
    primary = IceBlueDeep,
    onPrimary = Color.White,
    primaryContainer = IceChipBlueBg,
    onPrimaryContainer = IceInkPrimary,
    secondary = IceBlueAccent,
    onSecondary = Color.White,
    background = IceBackground,
    onBackground = IceInkPrimary,
    surface = IceCardSurface,
    onSurface = IceInkPrimary,
    surfaceVariant = IceBackgroundBottom,
    onSurfaceVariant = IceInkSecondary,
    error = CoralAlert,
    onError = Color.White
)

private val MayaDarkColorScheme = darkColorScheme(
    primary = MidnightGlowBlue,
    onPrimary = MidnightDeep,
    primaryContainer = MidnightSurface,
    onPrimaryContainer = Color.White,
    secondary = MidnightGlowCyan,
    onSecondary = MidnightDeep,
    background = MidnightDeep,
    onBackground = Color.White,
    surface = MidnightSurface,
    onSurface = Color.White,
    surfaceVariant = MidnightCardGlass,
    onSurfaceVariant = Color(0xFFC2D4F2),
    error = CoralAlert,
    onError = Color.White
)

val MayaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MayaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) MayaDarkColorScheme else MayaLightColorScheme,
        typography = MayaTypography,
        shapes = MayaShapes,
        content = content
    )
}
