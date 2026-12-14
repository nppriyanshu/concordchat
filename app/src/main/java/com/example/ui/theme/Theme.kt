package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ConcordDarkColorScheme = darkColorScheme(
    primary = ConcordBlurple,
    onPrimary = Color.White,
    primaryContainer = ConcordBlurpleDark,
    onPrimaryContainer = Color(0xFFE0E3FF),
    secondary = ElectricCyan,
    onSecondary = Color(0xFF04202D),
    secondaryContainer = Color(0xFF153243),
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = VioletSpark,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF3B1F5C),
    onTertiaryContainer = Color(0xFFF3E8FF),
    background = ChatCanvasBg,
    onBackground = TextPrimary,
    surface = ChannelSidebarBg,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianRail,
    surfaceContainerLow = ChannelSidebarBg,
    surfaceContainer = ChatCanvasBg,
    surfaceContainerHigh = ElevatedSurface,
    surfaceContainerHighest = HighestSurface,
    outline = SubtleOutline,
    outlineVariant = Color(0xFF232838),
    error = DangerRed,
    onError = Color.White
)

private val ConcordShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ConcordTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ConcordDarkColorScheme,
        typography = ConcordTypography,
        shapes = ConcordShapes,
        content = content
    )
}
