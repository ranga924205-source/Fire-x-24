package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

private val KhelGalliDarkColorScheme = darkColorScheme(
    primary = KgPurple,
    onPrimary = KgWhite,
    primaryContainer = KgSurfaceCard,
    onPrimaryContainer = KgWhite,
    secondary = KgIndigo,
    onSecondary = KgWhite,
    secondaryContainer = KgSurfaceBar,
    onSecondaryContainer = KgTextSecondary,
    tertiary = KgAmber,
    onTertiary = KgTextDark,
    background = KgBackground,
    onBackground = KgTextPrimary,
    surface = KgSurface,
    onSurface = KgTextPrimary,
    surfaceVariant = KgSurfaceCard,
    onSurfaceVariant = KgTextMuted,
    outline = KgBorder,
    outlineVariant = KgBorderLight,
    error = KgRose,
    onError = KgWhite
)

private val KhelGalliShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun KhelGalliTheme(
    content: @Composable () -> Unit
) {
    val currentDensity = LocalDensity.current
    val refinedDensity = Density(
        density = currentDensity.density,
        fontScale = (currentDensity.fontScale * 1.00f).coerceAtMost(1.30f)
    )
    CompositionLocalProvider(LocalDensity provides refinedDensity) {
        MaterialTheme(
            colorScheme = KhelGalliDarkColorScheme,
            typography = KhelGalliTypography,
            shapes = KhelGalliShapes,
            content = content
        )
    }
}
