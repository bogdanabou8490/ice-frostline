package com.Fumdami8.Qiwqum.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val FrostlineColorScheme = lightColorScheme(
    primary = FrostCyan,
    onPrimary = SnowWhite,
    primaryContainer = DeepHarbor,
    onPrimaryContainer = SnowWhite,
    secondary = DeepHarbor,
    onSecondary = SnowWhite,
    secondaryContainer = IceSurface,
    onSecondaryContainer = InkDeep,
    tertiary = EmberLure,
    onTertiary = NightIce,
    background = IceCanvas,
    onBackground = InkDeep,
    surface = SnowWhite,
    onSurface = InkDeep,
    surfaceVariant = IceSurface,
    onSurfaceVariant = InkMuted,
    outline = IceEdge,
    outlineVariant = IceSurfaceAlt,
    error = AlertRust,
    onError = SnowWhite
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FrostlineColorScheme,
        typography = FrostlineTypography,
        content = content
    )
}
