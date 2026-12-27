package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Core Volex Islam Emerald & Gold Palette
val Brand50 = Color(0xFFECFDF5)
val Brand100 = Color(0xFFD1FAE5)
val Brand200 = Color(0xFFA7F3D0)
val Brand300 = Color(0xFF6EE7B7)
val Brand600 = Color(0xFF059669)
val Brand700 = Color(0xFF047857)
val Brand800 = Color(0xFF065F46)
val Brand900 = Color(0xFF064E3B)
val Brand950 = Color(0xFF022C22)

val Gold50 = Color(0xFFFFFBEB)
val Gold100 = Color(0xFFFEF3C7)
val Gold200 = Color(0xFFFDE68A)
val Gold300 = Color(0xFFFCD34D)
val Gold400 = Color(0xFFFBBF24)
val Gold500 = Color(0xFFF59E0B)
val Gold600 = Color(0xFFD97706)
val Gold700 = Color(0xFFB45309)

val PaperLight = Color(0xFFF7FAF8)
val PaperDoneLight = Color(0xFFF4FBF7)
val InkStrong = Color(0xFF1F2937)
val InkDefault = Color(0xFF374151)
val InkSoft = Color(0xFF6B7280)
val SubtleBorderLight = Color(0xFFE5ECE8)

// Serene Dark Emerald Palette
val DarkCanvas = Color(0xFF031914)
val DarkSurface = Color(0xFF06251E)
val DarkSurfaceElevated = Color(0xFF093229)
val DarkSurfaceDone = Color(0xFF073A2C)
val DarkInkStrong = Color(0xFFF0FDF4)
val DarkInkSoft = Color(0xFFA7C4B8)
val DarkSubtleBorder = Color(0xFF13483B)

@Immutable
data class VolexExtendedColors(
    val heroDeep: Color,
    val heroMid: Color,
    val heroGlowEmerald: Color,
    val heroGlowGold: Color,
    val goldAccent: Color,
    val goldBright: Color,
    val goldSoftContainer: Color,
    val goldOnSoftContainer: Color,
    val emeraldSoftContainer: Color,
    val emeraldOnSoftContainer: Color,
    val dhikrDoneBackground: Color,
    val cardBorder: Color,
    val patternOnDark: Color,
    val patternOnLight: Color,
    val shimmerBase: Color,
    val shimmerHighlight: Color,
    val activeCounterRing: Color,
    val trackCounterRing: Color,
    val doneCounterRing: Color,
)

val LightVolexColors = VolexExtendedColors(
    heroDeep = Brand950,
    heroMid = Brand900,
    heroGlowEmerald = Brand700,
    heroGlowGold = Gold600,
    goldAccent = Gold600,
    goldBright = Gold400,
    goldSoftContainer = Gold50,
    goldOnSoftContainer = Gold700,
    emeraldSoftContainer = Brand50,
    emeraldOnSoftContainer = Brand800,
    dhikrDoneBackground = PaperDoneLight,
    cardBorder = SubtleBorderLight,
    patternOnDark = Gold600.copy(alpha = 0.14f),
    patternOnLight = Brand900.copy(alpha = 0.055f),
    shimmerBase = Color(0xFFEEF2F0),
    shimmerHighlight = Color(0xFFF7FAF8),
    activeCounterRing = Gold600,
    trackCounterRing = Brand100,
    doneCounterRing = Brand600,
)

val DarkVolexColors = VolexExtendedColors(
    heroDeep = Color(0xFF011B15),
    heroMid = Brand950,
    heroGlowEmerald = Brand800,
    heroGlowGold = Gold600,
    goldAccent = Gold400,
    goldBright = Gold300,
    goldSoftContainer = Color(0xFF332609),
    goldOnSoftContainer = Gold300,
    emeraldSoftContainer = Color(0xFF0B3B2E),
    emeraldOnSoftContainer = Brand200,
    dhikrDoneBackground = DarkSurfaceDone,
    cardBorder = DarkSubtleBorder,
    patternOnDark = Gold500.copy(alpha = 0.14f),
    patternOnLight = Brand300.copy(alpha = 0.06f),
    shimmerBase = Color(0xFF0A2E25),
    shimmerHighlight = Color(0xFF103F33),
    activeCounterRing = Gold400,
    trackCounterRing = Color(0xFF114436),
    doneCounterRing = Brand300,
)

val LocalVolexColors = staticCompositionLocalOf { LightVolexColors }
