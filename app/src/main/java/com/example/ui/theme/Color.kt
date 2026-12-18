package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

// Optical Instrument Obsidian Palette
val ObsidianDeep = Color(0xFF0A0D12)
val ObsidianSurface = Color(0xFF12161E)
val ObsidianContainer = Color(0xFF1B222D)
val OpticalInk = Color(0xFFF8FAFC)
val OpticalInkMuted = Color(0xFF94A3B8)
val OpticalOutline = Color(0xFF2D3748)

// Thermal Spectrum Accents
val ThermalIce = Color(0xFF38BDF8)      // <= 45°F
val ThermalCool = Color(0xFF2DD4BF)     // ~60°F
val ThermalNeutral = Color(0xFFFDE68A)  // ~72°F
val ThermalWarm = Color(0xFFFB923C)     // ~92°F
val ThermalHot = Color(0xFFF43F5E)      // >= 115°F

val HudScrimDark = Color(0xCC0A0D12)
val HudScrimLight = Color(0x4D0A0D12)
val HudPillSurface = Color(0x9912161E)

/**
 * Maps a Fahrenheit temperature smoothly across a calibrated optical thermal palette.
 */
fun thermalAccentColor(fahrenheit: Float?): Color {
    if (fahrenheit == null || !fahrenheit.isFinite()) return OpticalInkMuted
    return when {
        fahrenheit <= 45f -> ThermalIce
        fahrenheit <= 62f -> lerp(ThermalIce, ThermalCool, (fahrenheit - 45f) / 17f)
        fahrenheit <= 76f -> lerp(ThermalCool, ThermalNeutral, (fahrenheit - 62f) / 14f)
        fahrenheit <= 96f -> lerp(ThermalNeutral, ThermalWarm, (fahrenheit - 76f) / 20f)
        fahrenheit <= 120f -> lerp(ThermalWarm, ThermalHot, (fahrenheit - 96f) / 24f)
        else -> ThermalHot
    }
}
