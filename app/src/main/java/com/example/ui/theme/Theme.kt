package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StudioDarkColorScheme = darkColorScheme(
    primary = StudioChampagneGold,
    onPrimary = StudioGoldTextOnPrimary,
    primaryContainer = StudioWarmGold,
    onPrimaryContainer = StudioObsidian,
    secondary = StudioRoyalPurple,
    onSecondary = StudioIvoryText,
    secondaryContainer = StudioVelvetHigh,
    onSecondaryContainer = StudioIvoryText,
    tertiary = StudioPurpleGlow,
    onTertiary = StudioObsidian,
    background = StudioObsidian,
    onBackground = StudioIvoryText,
    surface = StudioVelvetSurface,
    onSurface = StudioIvoryText,
    surfaceVariant = StudioVelvetElevated,
    onSurfaceVariant = StudioMutedLavender,
    surfaceContainerLowest = StudioObsidian,
    surfaceContainerLow = StudioVelvetSurface,
    surfaceContainer = StudioVelvetElevated,
    surfaceContainerHigh = StudioVelvetHigh,
    outline = StudioPurpleBorder,
    outlineVariant = StudioPurpleBorder.copy(alpha = 0.45f),
    error = StudioErrorRose,
    onError = StudioObsidian,
    errorContainer = StudioErrorContainer,
    onErrorContainer = StudioIvoryText
)

val StudioShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun StudioTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StudioDarkColorScheme,
        typography = StudioTypography,
        shapes = StudioShapes,
        content = content
    )
}
