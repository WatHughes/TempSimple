package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ThermoSpotDarkColorScheme = darkColorScheme(
    primary = ThermalWarm,
    onPrimary = ObsidianDeep,
    primaryContainer = ObsidianContainer,
    onPrimaryContainer = OpticalInk,
    secondary = ThermalCool,
    onSecondary = ObsidianDeep,
    tertiary = ThermalHot,
    background = ObsidianDeep,
    onBackground = OpticalInk,
    surface = ObsidianSurface,
    onSurface = OpticalInk,
    surfaceVariant = ObsidianContainer,
    onSurfaceVariant = OpticalInkMuted,
    outline = OpticalOutline
)

@Composable
fun ThermoSpotTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ThermoSpotDarkColorScheme,
        typography = ThermoSpotTypography,
        content = content
    )
}
