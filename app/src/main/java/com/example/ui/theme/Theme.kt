package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val StarGramDarkColorScheme = darkColorScheme(
    primary = SixEyesCyan,
    onPrimary = ObsidianDeep,
    primaryContainer = SixEyesCyanDim,
    onPrimaryContainer = TextPrimary,
    secondary = HollowViolet,
    onSecondary = TextPrimary,
    secondaryContainer = HollowVioletDim,
    onSecondaryContainer = TextPrimary,
    tertiary = CursedCrimson,
    onTertiary = TextPrimary,
    background = ObsidianDeep,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianDeep,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianElevated,
    surfaceContainerHighest = Color(0xFF252840),
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF1F2237),
    error = CursedCrimson,
    onError = TextPrimary
)

private val StarGramShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun StarGramTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StarGramDarkColorScheme,
        typography = StarGramTypography,
        shapes = StarGramShapes,
        content = content
    )
}
