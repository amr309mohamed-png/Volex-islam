package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Lush Islamic Green Oasis Palette
val Brand50 = Color(0xFFEAF7EE)
val Brand100 = Color(0xFFCEEBD9)
val Brand200 = Color(0xFFA0DAC0)
val Brand300 = Color(0xFF67C9A4)
val Brand600 = Color(0xFF0B8A5F)
val Brand700 = Color(0xFF0A6D4C)
val Brand800 = Color(0xFF09563D)
val Brand900 = Color(0xFF064431)
val Brand950 = Color(0xFF03261C)

// Oasis Spring Water Teal
val OasisTeal50 = Color(0xFFE2F7F4)
val OasisTeal400 = Color(0xFF2DD4BF)
val OasisTeal600 = Color(0xFF0D9488)
val OasisTeal800 = Color(0xFF115E59)

// Warm Lantern & Desert Gold
val Gold50 = Color(0xFFFFFBEB)
val Gold100 = Color(0xFFFEF3C7)
val Gold200 = Color(0xFFFDE68A)
val Gold300 = Color(0xFFFCD34D)
val Gold400 = Color(0xFFFBBF24)
val Gold500 = Color(0xFFF59E0B)
val Gold600 = Color(0xFFD4880F)
val Gold700 = Color(0xFFA66308)

// Light Oasis Botanical Mist & Warm Parchment Surfaces
val OasisCanvasTop = Color(0xFFE8F4EC)
val OasisCanvasBottom = Color(0xFFD8EBE0)
val OasisCardLight = Color(0xFFF6FBF7)
val OasisParchmentLight = Color(0xFFFAFDF9)
val OasisDoneLight = Color(0xFFE5F6EC)
val OasisBorderLight = Color(0xFFC1DFCB)
val InkStrong = Color(0xFF102A20)
val InkDefault = Color(0xFF234235)
val InkSoft = Color(0xFF4F6F60)

// Dark Twilight Palm-Oasis Palette
val DarkOasisTop = Color(0xFF021912)
val DarkOasisBottom = Color(0xFF06291F)
val DarkSurface = Color(0xFF093125)
val DarkSurfaceElevated = Color(0xFF0D3D2F)
val DarkSurfaceDone = Color(0xFF0D4433)
val DarkInkStrong = Color(0xFFECFDF5)
val DarkInkSoft = Color(0xFF9AC5B2)
val DarkSubtleBorder = Color(0xFF1A5745)

@Immutable
data class VolexExtendedColors(
    val canvasGradientTop: Color,
    val canvasGradientBottom: Color,
    val parchmentSurface: Color,
    val heroDeep: Color,
    val heroMid: Color,
    val heroGlowEmerald: Color,
    val heroGlowGold: Color,
    val oasisWater: Color,
    val oasisWaterSoft: Color,
    val goldAccent: Color,
    val goldBright: Color,
    val goldSoftContainer: Color,
    val goldOnSoftContainer: Color,
    val emeraldSoftContainer: Color,
    val emeraldOnSoftContainer: Color,
    val dhikrDoneBackground: Color,
    val cardBorder: Color,
    val mihrabGoldStroke: Color,
    val palmSilhouette: Color,
    val patternOnDark: Color,
    val patternOnLight: Color,
    val shimmerBase: Color,
    val shimmerHighlight: Color,
    val activeCounterRing: Color,
    val trackCounterRing: Color,
    val doneCounterRing: Color,
    val navBarSurface: Color,
)

val LightVolexColors = VolexExtendedColors(
    canvasGradientTop = OasisCanvasTop,
    canvasGradientBottom = OasisCanvasBottom,
    parchmentSurface = OasisParchmentLight,
    heroDeep = Brand950,
    heroMid = Brand900,
    heroGlowEmerald = Brand700,
    heroGlowGold = Gold500,
    oasisWater = OasisTeal600,
    oasisWaterSoft = OasisTeal50,
    goldAccent = Gold600,
    goldBright = Gold400,
    goldSoftContainer = Gold50,
    goldOnSoftContainer = Gold700,
    emeraldSoftContainer = Brand50,
    emeraldOnSoftContainer = Brand800,
    dhikrDoneBackground = OasisDoneLight,
    cardBorder = OasisBorderLight,
    mihrabGoldStroke = Gold500.copy(alpha = 0.34f),
    palmSilhouette = Brand800.copy(alpha = 0.08f),
    patternOnDark = Gold400.copy(alpha = 0.14f),
    patternOnLight = Brand900.copy(alpha = 0.055f),
    shimmerBase = Color(0xFFD8EBE0),
    shimmerHighlight = Color(0xFFEEF7F1),
    activeCounterRing = Gold600,
    trackCounterRing = Brand100,
    doneCounterRing = Brand600,
    navBarSurface = Color(0xFFF2FAF5),
)

val DarkVolexColors = VolexExtendedColors(
    canvasGradientTop = DarkOasisTop,
    canvasGradientBottom = DarkOasisBottom,
    parchmentSurface = DarkSurfaceElevated,
    heroDeep = Color(0xFF01150F),
    heroMid = Brand950,
    heroGlowEmerald = Brand800,
    heroGlowGold = Gold500,
    oasisWater = OasisTeal400,
    oasisWaterSoft = Color(0xFF093A35),
    goldAccent = Gold400,
    goldBright = Gold300,
    goldSoftContainer = Color(0xFF332609),
    goldOnSoftContainer = Gold300,
    emeraldSoftContainer = Color(0xFF0D4031),
    emeraldOnSoftContainer = Brand200,
    dhikrDoneBackground = DarkSurfaceDone,
    cardBorder = DarkSubtleBorder,
    mihrabGoldStroke = Gold400.copy(alpha = 0.32f),
    palmSilhouette = Brand300.copy(alpha = 0.07f),
    patternOnDark = Gold400.copy(alpha = 0.14f),
    patternOnLight = Brand300.copy(alpha = 0.06f),
    shimmerBase = Color(0xFF0A3024),
    shimmerHighlight = Color(0xFF124434),
    activeCounterRing = Gold400,
    trackCounterRing = Color(0xFF134838),
    doneCounterRing = Brand300,
    navBarSurface = Color(0xFF05241B),
)

val LocalVolexColors = staticCompositionLocalOf { LightVolexColors }
