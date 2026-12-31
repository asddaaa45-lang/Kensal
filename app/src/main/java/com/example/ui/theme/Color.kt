package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Core CINAR Quiet-Luxury Editorial Palette (Matte Obsidian Black + Rich Faded Olive + Warm Ivory + Brushed Stone)
val CinarPitchBlack = Color(0xFF050605)
val CinarObsidianSurface = Color(0xFF0B0C0B)
val CinarCardDark = Color(0xFF121412)
val CinarCardElevatedDark = Color(0xFF191C18)
val CinarGlassObsidian = Color(0xF0070807)
val CinarBorderLuxury = Color(0x28ECEAE3)

// Warm Ivory Typography & Velvet Deep Olive Signature Accents
val CinarPureWhite = Color(0xFFECEAE3)
val CinarRoyalYellow = Color(0xFFB8B3A6) // Brushed warm stone (calm & crisp)
val CinarRoyalGold = CinarRoyalYellow
val CinarBrightGold = Color(0xFFC8C3B6) // Soft parchment stone highlight
val CinarChampagneGold = Color(0xFFDCD8CE) // Warm alabaster stone
val CinarRoseGold = Color(0xFFA09C92)
val CinarBronzeGold = Color(0xFF7D7B72)
val CinarCrimson = Color(0xFF6F7E62) // Rich velvet faded olive green (signature CINAR accent)
val CinarCrimsonGlow = Color(0xFF8FA37D) // Luminous smoked sage-olive highlight
val CinarDeepCrimson = Color(0xFF2A3324) // Deep forest olive shadow
val CinarOliveMuted = Color(0xFF6F7E62)
val CinarOliveSoft = Color(0xFF8FA37D) // Crisp readable sage-olive
val CinarOliveDeep = Color(0xFF2A3324)
val CinarWarmStone = Color(0xFFB8B3A6)
val CinarWarmIvory = Color(0xFFECEAE3)

// Semantic Aliases aligned with Velvet Obsidian + Deep Olive & Warm Stone
val CinarBgPrimary = CinarPitchBlack
val CinarBgSecondary = CinarObsidianSurface
val CinarCard = CinarCardDark
val CinarCardElevated = CinarCardElevatedDark
val CinarBorderSubtle = CinarBorderLuxury
val CinarPrimaryViolet = CinarPureWhite
val CinarSecondaryCyan = CinarCrimson
val CinarTextPrimary = Color(0xFFECEAE3)
val CinarTextSecondary = Color(0xFFB2ADA1)

// Light Mode Palette (Warm Alabaster Paper + Deep Charcoal + Faded Olive & Stone)
val CinarLightBgPrimary = Color(0xFFF6F5F0)
val CinarLightBgSecondary = Color(0xFFECEAE3)
val CinarLightCard = Color(0xFFE3E0D7)
val CinarLightBorder = Color(0xFFD2CFC4)
val CinarLightTextPrimary = Color(0xFF121311)
val CinarLightTextSecondary = Color(0xFF56544D)

// Muted Status & Indicator Tokens (calibrated for crisp readability on matte obsidian)
val CinarSuccess = Color(0xFF7FA388) // Calm moss-sage green
val CinarWarning = Color(0xFFC4B99A) // Muted sand-khaki
val CinarDanger = Color(0xFFC48383) // Smoked soft rose
val CinarGold = CinarRoyalYellow

// Quiet-Luxury Personal Theme Presets
val CrimsonPrimary = CinarPureWhite
val CrimsonSecondary = CinarCrimson
val EmeraldPrimary = Color(0xFF7FA388)
val EmeraldSecondary = CinarRoyalYellow
val AmberPrimary = CinarRoyalYellow
val AmberSecondary = CinarCrimson

/** Ensures high-contrast ink over any dynamic or themed background color. */
fun cinarOnColor(background: Color): Color =
    if (background.luminance() > 0.44f) Color(0xFF0A0B0A) else CinarPureWhite
