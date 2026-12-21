package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FrekansDarkColorScheme = darkColorScheme(
    primary = BroadcastAmber,
    onPrimary = ObsidianBg,
    primaryContainer = BroadcastAmberContainer,
    onPrimaryContainer = BroadcastAmberLight,
    secondary = BrassGold,
    onSecondary = ObsidianBg,
    secondaryContainer = BrassGoldContainer,
    onSecondaryContainer = BrassGold,
    tertiary = SignalEmerald,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = WarmWhite,
    surface = StudioSurface,
    onSurface = WarmWhite,
    surfaceVariant = StudioSurfaceHigh,
    onSurfaceVariant = WarmSilver,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = StudioSurface,
    surfaceContainer = StudioSurfaceHigh,
    surfaceContainerHigh = StudioSurfaceHighest,
    surfaceContainerHighest = StudioBorder,
    outline = StudioBorder,
    outlineVariant = StudioSurfaceHighest,
    error = LiveCrimson,
    onError = WarmWhite
)

private val FrekansShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun FrekansTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FrekansDarkColorScheme,
        typography = FrekansTypography,
        shapes = FrekansShapes,
        content = content
    )
}
