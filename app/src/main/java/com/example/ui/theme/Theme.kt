package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PoseLensDarkColorScheme = darkColorScheme(
    primary = ElectricLime,
    onPrimary = ObsidianBlack,
    primaryContainer = ElectricLimeDim,
    onPrimaryContainer = ObsidianBlack,
    secondary = SignalAmber,
    onSecondary = ObsidianBlack,
    secondaryContainer = SignalAmberMuted,
    onSecondaryContainer = ObsidianBlack,
    tertiary = WarmGrayPrimary,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = CrispOffWhite,
    surface = ObsidianSurface,
    onSurface = CrispOffWhite,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = WarmGrayPrimary,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianElevated,
    surfaceContainerHigh = ObsidianCard,
    outline = ObsidianHairline,
    outlineVariant = HudBorderSubtle,
    error = ShutterCrimson,
    onError = CrispOffWhite
)

private val PoseLensShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PoseLensTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PoseLensDarkColorScheme,
        typography = PoseLensTypography,
        shapes = PoseLensShapes,
        content = content
    )
}
