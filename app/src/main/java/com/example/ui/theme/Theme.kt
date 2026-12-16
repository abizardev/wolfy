package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val WorthfulColorScheme = lightColorScheme(
    primary = ObsidianInk,
    onPrimary = Color.White,
    primaryContainer = SubtleSurface,
    onPrimaryContainer = ObsidianInk,
    secondary = TallyOrange,
    onSecondary = Color.White,
    secondaryContainer = TallyOrangeSoft,
    onSecondaryContainer = TallyOrange,
    tertiary = PositiveGreen,
    onTertiary = Color.White,
    tertiaryContainer = PositivePillBg,
    onTertiaryContainer = PositiveGreen,
    background = CanvasBackground,
    onBackground = ObsidianInk,
    surface = CardSurface,
    onSurface = ObsidianInk,
    surfaceVariant = SubtleSurface,
    onSurfaceVariant = MutedInk,
    outline = HairlineDivider,
    outlineVariant = DashedBorderGray,
    error = NegativeRed,
    onError = Color.White,
    errorContainer = NegativePillBg,
    onErrorContainer = NegativeRed
)

private val WorthfulShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun WorthfulTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = WorthfulColorScheme,
        typography = WorthfulTypography,
        shapes = WorthfulShapes,
        content = content
    )
}
