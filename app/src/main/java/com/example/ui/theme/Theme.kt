package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val VglDarkColorScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = VoidBlack,
    primaryContainer = DarkGreenAccent,
    onPrimaryContainer = NeonGreenBright,
    secondary = StatusInfo,
    onSecondary = VoidBlack,
    secondaryContainer = DeepEmerald,
    onSecondaryContainer = TerminalTextPrimary,
    tertiary = NeonGreenMid,
    onTertiary = VoidBlack,
    background = DeepBlack,
    onBackground = TerminalTextPrimary,
    surface = ObsidianSurface,
    onSurface = TerminalTextPrimary,
    surfaceVariant = PanelSurface,
    onSurfaceVariant = TerminalTextSecondary,
    surfaceContainerLowest = VoidBlack,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = PanelSurface,
    surfaceContainerHigh = PanelSurfaceHigh,
    surfaceContainerHighest = DeepEmerald,
    outline = TerminalBorder,
    outlineVariant = NeonGreenSoft,
    error = StatusMissing,
    onError = VoidBlack,
    errorContainer = StatusMissingContainer,
    onErrorContainer = TerminalTextPrimary,
)

val VglShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun VglPanelTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VglDarkColorScheme,
        typography = VglTypography,
        shapes = VglShapes,
        content = content,
    )
}
