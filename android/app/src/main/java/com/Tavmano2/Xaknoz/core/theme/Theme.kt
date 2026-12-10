package com.Tavmano2.Xaknoz.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val NeonScheme = darkColorScheme(
    primary = AccentPrimary,
    onPrimary = BgDeep,
    primaryContainer = SurfaceAlt,
    onPrimaryContainer = TextPrimary,
    secondary = AccentSecondary,
    onSecondary = BgDeep,
    secondaryContainer = SurfaceGlass,
    onSecondaryContainer = TextPrimary,
    tertiary = AccentChip,
    onTertiary = BgDeep,
    background = BgDeep,
    onBackground = TextPrimary,
    surface = SurfaceGlass,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceAlt,
    onSurfaceVariant = TextSecondary,
    outline = TextMuted,
    outlineVariant = BgRaise,
    error = AccentPrimary,
    onError = BgDeep
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NeonScheme,
        typography = AppTypography,
        content = content
    )
}
