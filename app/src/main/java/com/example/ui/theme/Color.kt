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

// Warm Olive & Cream Palette (editorial paper aesthetic)
val OlivePrimary = Color(0xFF585D43)
val OliveDeep = Color(0xFF3E422E)
val OliveBright = Color(0xFF727858)
val OliveContainer = Color(0xFFECECE2)
val OliveContainerStrong = Color(0xFFDDDEC9)
val OliveBackground = Color(0xFFF4F2EC)
val OliveSurfaceMuted = Color(0xFFECE9E1)
val OliveInkPrimary = Color(0xFF24261D)
val OliveInkSecondary = Color(0xFF666959)
val OliveOutline = Color(0xFFDCD8CC)

// Soft Indigo Palette (airy modern calm)
val IndigoPrimary = Color(0xFF3949AB)
val IndigoDeep = Color(0xFF263385)
val IndigoBright = Color(0xFF5C6BC0)
val IndigoContainer = Color(0xFFE8ECFB)
val IndigoContainerStrong = Color(0xFFD5DDF7)
val IndigoBackground = Color(0xFFF3F5FC)
val IndigoSurfaceMuted = Color(0xFFE9EDF8)
val IndigoInkPrimary = Color(0xFF1A1E33)
val IndigoInkSecondary = Color(0xFF5A617B)
val IndigoOutline = Color(0xFFD8DDF0)

// Calm Teal Palette (serene clinical calm)
val TealPrimary = Color(0xFF0D7A72)
val TealDeep = Color(0xFF075650)
val TealBright = Color(0xFF2A9B92)
val TealContainer = Color(0xFFE1F2F0)
val TealContainerStrong = Color(0xFFCAE6E2)
val TealBackground = Color(0xFFF4FAF9)
val TealSurfaceMuted = Color(0xFFE6F1EF)
val TealInkPrimary = Color(0xFF142927)
val TealInkSecondary = Color(0xFF526A68)
val TealOutline = Color(0xFFD0E3E0)

// Semantic adherence status colors tuned per theme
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

val OliveStatusPalette = StatusPalette(
    takenFg = Color(0xFF2A6647),
    takenBg = Color(0xFFE8F1EA),
    takenBorder = Color(0xFFBDD4C3),
    pendingFg = Color(0xFF8A5E1E),
    pendingBg = Color(0xFFF7EFE1),
    pendingBorder = Color(0xFFE2CFAF),
    missedFg = Color(0xFF963B3B),
    missedBg = Color(0xFFF7EAEA),
    missedBorder = Color(0xFFE5C4C4),
    hoverTint = Color(0x14585D43),
    heroTintStart = Color(0xFFFFFFFF),
    heroTintEnd = Color(0xFFEEECE3)
)

val IndigoStatusPalette = StatusPalette(
    takenFg = Color(0xFF1B6B51),
    takenBg = Color(0xFFE8F4EF),
    takenBorder = Color(0xFFB9DCCE),
    pendingFg = Color(0xFF7B571A),
    pendingBg = Color(0xFFF7F0E3),
    pendingBorder = Color(0xFFE0CFAF),
    missedFg = Color(0xFF9B2F4A),
    missedBg = Color(0xFFF8EAEF),
    missedBorder = Color(0xFFE6C2CE),
    hoverTint = Color(0x143949AB),
    heroTintStart = Color(0xFFFFFFFF),
    heroTintEnd = Color(0xFFEAEEFA)
)

val TealStatusPalette = StatusPalette(
    takenFg = Color(0xFF0D7A72),
    takenBg = Color(0xFFE1F3F1),
    takenBorder = Color(0xFFB2DCD7),
    pendingFg = Color(0xFF805B1D),
    pendingBg = Color(0xFFF6F1E6),
    pendingBorder = Color(0xFFDFD2B8),
    missedFg = Color(0xFF963442),
    missedBg = Color(0xFFF7ECEE),
    missedBorder = Color(0xFFE4C4C9),
    hoverTint = Color(0x140D7A72),
    heroTintStart = Color(0xFFFFFFFF),
    heroTintEnd = Color(0xFFE7F2F0)
)

val LocalStatusPalette = staticCompositionLocalOf { LightStatusPalette }
