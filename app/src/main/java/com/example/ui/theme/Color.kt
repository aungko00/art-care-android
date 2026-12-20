package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Minimalist Light & Slate Gray Palette
val SlatePrimary = Color(0xFF2E343B)
val SlateDeep = Color(0xFF1B1F24)
val SlateBright = Color(0xFF525A64)
val GrayContainer = Color(0xFFE9ECEF)
val GrayContainerStrong = Color(0xFFDCE1E6)
val OnGrayContainer = Color(0xFF23282E)

val LightGrayBackground = Color(0xFFF3F4F6)
val CardWhite = Color(0xFFFFFFFF)
val SurfaceMuted = Color(0xFFECEEF1)
val SurfaceHigh = Color(0xFFE3E6EB)

val InkPrimary = Color(0xFF1A1E23)
val InkSecondary = Color(0xFF636B76)
val OutlineSoft = Color(0xFFDFE3E8)
val OutlineStrong = Color(0xFFC3C9D2)

// Matching Graphite & Silver Dark Palette
val DarkSilverPrimary = Color(0xFFD9DEE5)
val DarkOnSilverPrimary = Color(0xFF191C21)
val DarkGrayContainer = Color(0xFF292E36)
val DarkOnGrayContainer = Color(0xFFE6EAF0)
val DarkBackground = Color(0xFF111317)
val DarkSurface = Color(0xFF1A1D22)
val DarkSurfaceMuted = Color(0xFF22262D)
val DarkSurfaceHigh = Color(0xFF2B3038)
val DarkInkPrimary = Color(0xFFECEFF3)
val DarkInkSecondary = Color(0xFF9BA3AE)
val DarkOutline = Color(0xFF343A44)

// Restrained semantic adherence status colors tuned for monochrome gray UI
@Immutable
data class StatusPalette(
    val takenFg: Color,
    val takenBg: Color,
    val takenBorder: Color,
    val pendingFg: Color,
    val pendingBg: Color,
    val pendingBorder: Color,
    val missedFg: Color,
    val missedBg: Color,
    val missedBorder: Color,
    val hoverTint: Color,
    val heroTintStart: Color,
    val heroTintEnd: Color
)

val LightStatusPalette = StatusPalette(
    takenFg = Color(0xFF216446),
    takenBg = Color(0xFFECF4EF),
    takenBorder = Color(0xFFBDDBCA),
    pendingFg = Color(0xFF7D581F),
    pendingBg = Color(0xFFF5F1E9),
    pendingBorder = Color(0xFFDFD2BC),
    missedFg = Color(0xFF913241),
    missedBg = Color(0xFFF6ECEE),
    missedBorder = Color(0xFFE3C4C9),
    hoverTint = Color(0x122E343B),
    heroTintStart = Color(0xFFFFFFFF),
    heroTintEnd = Color(0xFFECEEF1)
)

val DarkStatusPalette = StatusPalette(
    takenFg = Color(0xFF91CFAF),
    takenBg = Color(0xFF172D23),
    takenBorder = Color(0xFF2A523F),
    pendingFg = Color(0xFFE2C692),
    pendingBg = Color(0xFF2E261A),
    pendingBorder = Color(0xFF59482E),
    missedFg = Color(0xFFE5A4AF),
    missedBg = Color(0xFF321B20),
    missedBorder = Color(0xFF5D2E37),
    hoverTint = Color(0x1ED9DEE5),
    heroTintStart = Color(0xFF1E2228),
    heroTintEnd = Color(0xFF16191D)
)

val LocalStatusPalette = staticCompositionLocalOf { LightStatusPalette }
