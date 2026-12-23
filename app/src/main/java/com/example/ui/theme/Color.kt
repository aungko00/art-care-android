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

val InkPrimary = Color(0xFF0E1116)
val InkSecondary = Color(0xFF343B46)
val OutlineSoft = Color(0xFFD0D6DF)
val OutlineStrong = Color(0xFF8F9AA9)

// Matching Graphite & Silver Dark Palette
val DarkSilverPrimary = Color(0xFFE5EAF0)
val DarkOnSilverPrimary = Color(0xFF14171C)
val DarkGrayContainer = Color(0xFF292E36)
val DarkOnGrayContainer = Color(0xFFF1F4F8)
val DarkBackground = Color(0xFF111317)
val DarkSurface = Color(0xFF1A1D22)
val DarkSurfaceMuted = Color(0xFF22262D)
val DarkSurfaceHigh = Color(0xFF2B3038)
val DarkInkPrimary = Color(0xFFF5F7FA)
val DarkInkSecondary = Color(0xFFC4CBD6)
val DarkOutline = Color(0xFF566070)

// Warm Olive & Cream Palette (editorial paper aesthetic)
val OlivePrimary = Color(0xFF474C34)
val OliveDeep = Color(0xFF323624)
val OliveBright = Color(0xFF62694A)
val OliveContainer = Color(0xFFE7E8DB)
val OliveContainerStrong = Color(0xFFD6D8C0)
val OliveBackground = Color(0xFFF4F2EC)
val OliveSurfaceMuted = Color(0xFFECE9E1)
val OliveInkPrimary = Color(0xFF151710)
val OliveInkSecondary = Color(0xFF393C2F)
val OliveOutline = Color(0xFFCFCABA)

// Soft Indigo Palette (airy modern calm)
val IndigoPrimary = Color(0xFF303F9F)
val IndigoDeep = Color(0xFF1F2B78)
val IndigoBright = Color(0xFF4E5EC4)
val IndigoContainer = Color(0xFFE3E8FC)
val IndigoContainerStrong = Color(0xFFCED6F5)
val IndigoBackground = Color(0xFFF3F5FC)
val IndigoSurfaceMuted = Color(0xFFE6EBF8)
val IndigoInkPrimary = Color(0xFF101326)
val IndigoInkSecondary = Color(0xFF2E3452)
val IndigoOutline = Color(0xFFC7CFE8)

// Calm Teal Palette (serene clinical calm)
val TealPrimary = Color(0xFF0A6962)
val TealDeep = Color(0xFF064A45)
val TealBright = Color(0xFF1E8D84)
val TealContainer = Color(0xFFD7EEEC)
val TealContainerStrong = Color(0xFFBCDFDC)
val TealBackground = Color(0xFFF4FAF9)
val TealSurfaceMuted = Color(0xFFE2EFED)
val TealInkPrimary = Color(0xFF0C1D1B)
val TealInkSecondary = Color(0xFF2B4341)
val TealOutline = Color(0xFFC0D8D4)

// Semantic adherence status colors tuned per theme (zero gradients, solid Royal Indigo & Emerald rings)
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
    val heroTintEnd: Color,
    val heroCardBgPending: Color,
    val heroDeepPending: Color,
    val heroDeepPendingOn: Color,
    val heroRingStart: Color,
    val heroRingEnd: Color,
    val heroTrackPending: Color,
    val heroDeepTaken: Color,
    val heroRingTakenStart: Color,
    val heroRingTakenEnd: Color
)

val LightStatusPalette = StatusPalette(
    takenFg = Color(0xFF057A55),
    takenBg = Color(0xFFCCF5E3),
    takenBorder = Color(0xFF57C998),
    pendingFg = Color(0xFF7A4B00),
    pendingBg = Color(0xFFFDF0D5),
    pendingBorder = Color(0xFFE8BE6D),
    missedFg = Color(0xFF9B1C31),
    missedBg = Color(0xFFFDE4E8),
    missedBorder = Color(0xFFE99AA7),
    hoverTint = Color(0x142E343B),
    heroTintStart = Color(0xFFFFFFFF),
    heroTintEnd = Color(0xFFE8EBF0),
    heroCardBgPending = Color(0xFFF0F3F8),
    heroDeepPending = Color(0xFF1F2B3D),
    heroDeepPendingOn = Color.White,
    heroRingStart = Color(0xFF23389A),
    heroRingEnd = Color(0xFF23389A),
    heroTrackPending = Color(0xFFD9E0E8),
    heroDeepTaken = Color(0xFF066E51),
    heroRingTakenStart = Color(0xFF066E51),
    heroRingTakenEnd = Color(0xFF066E51)
)

val DarkStatusPalette = StatusPalette(
    takenFg = Color(0xFF5CE1A8),
    takenBg = Color(0xFF0D3D2A),
    takenBorder = Color(0xFF28A472),
    pendingFg = Color(0xFFF6CF7B),
    pendingBg = Color(0xFF332613),
    pendingBorder = Color(0xFF7A5B21),
    missedFg = Color(0xFFFF9AAD),
    missedBg = Color(0xFF3B1A22),
    missedBorder = Color(0xFF833446),
    hoverTint = Color(0x22D9DEE5),
    heroTintStart = Color(0xFF1E2228),
    heroTintEnd = Color(0xFF16191D),
    heroCardBgPending = Color(0xFF1C1F24),
    heroDeepPending = Color(0xFF3B424D),
    heroDeepPendingOn = Color.White,
    heroRingStart = Color(0xFF23389A),
    heroRingEnd = Color(0xFF23389A),
    heroTrackPending = Color(0xFF2C313A),
    heroDeepTaken = Color(0xFF066E51),
    heroRingTakenStart = Color(0xFF066E51),
    heroRingTakenEnd = Color(0xFF066E51)
)

val OliveStatusPalette = StatusPalette(
    takenFg = Color(0xFF067A50),
    takenBg = Color(0xFFCAF4E1),
    takenBorder = Color(0xFF53C894),
    pendingFg = Color(0xFF7D4E00),
    pendingBg = Color(0xFFFCF0D4),
    pendingBorder = Color(0xFFE5BC6B),
    missedFg = Color(0xFF9B2226),
    missedBg = Color(0xFFFDE6E6),
    missedBorder = Color(0xFFE89B9B),
    hoverTint = Color(0x14585D43),
    heroTintStart = Color(0xFFFFFFFF),
    heroTintEnd = Color(0xFFEBE8DE),
    heroCardBgPending = Color(0xFFF2F1E8),
    heroDeepPending = Color(0xFF3A4326),
    heroDeepPendingOn = Color.White,
    heroRingStart = Color(0xFF23389A),
    heroRingEnd = Color(0xFF23389A),
    heroTrackPending = Color(0xFFDFDEC9),
    heroDeepTaken = Color(0xFF066E51),
    heroRingTakenStart = Color(0xFF066E51),
    heroRingTakenEnd = Color(0xFF066E51)
)

val IndigoStatusPalette = StatusPalette(
    takenFg = Color(0xFF047857),
    takenBg = Color(0xFFC7F5E2),
    takenBorder = Color(0xFF47C794),
    pendingFg = Color(0xFF7A4B00),
    pendingBg = Color(0xFFFDF0D5),
    pendingBorder = Color(0xFFE8BE6D),
    missedFg = Color(0xFF9F1239),
    missedBg = Color(0xFFFDE4EC),
    missedBorder = Color(0xFFEB98B2),
    hoverTint = Color(0x14303F9F),
    heroTintStart = Color(0xFFFFFFFF),
    heroTintEnd = Color(0xFFE4E9FA),
    heroCardBgPending = Color(0xFFF1F4FE),
    heroDeepPending = Color(0xFF23389A),
    heroDeepPendingOn = Color.White,
    heroRingStart = Color(0xFF23389A),
    heroRingEnd = Color(0xFF23389A),
    heroTrackPending = Color(0xFFDCE4FA),
    heroDeepTaken = Color(0xFF066E51),
    heroRingTakenStart = Color(0xFF066E51),
    heroRingTakenEnd = Color(0xFF066E51)
)

val TealStatusPalette = StatusPalette(
    takenFg = Color(0xFF047857),
    takenBg = Color(0xFFC5F4E2),
    takenBorder = Color(0xFF44C595),
    pendingFg = Color(0xFF7A4B00),
    pendingBg = Color(0xFFFDF0D5),
    pendingBorder = Color(0xFFE8BE6D),
    missedFg = Color(0xFF9B1C31),
    missedBg = Color(0xFFFDE4E8),
    missedBorder = Color(0xFFE99AA7),
    hoverTint = Color(0x140A6962),
    heroTintStart = Color(0xFFFFFFFF),
    heroTintEnd = Color(0xFFE1F0EE),
    heroCardBgPending = Color(0xFFECF7F6),
    heroDeepPending = Color(0xFF075450),
    heroDeepPendingOn = Color.White,
    heroRingStart = Color(0xFF23389A),
    heroRingEnd = Color(0xFF23389A),
    heroTrackPending = Color(0xFFCDEAE7),
    heroDeepTaken = Color(0xFF066E51),
    heroRingTakenStart = Color(0xFF066E51),
    heroRingTakenEnd = Color(0xFF066E51)
)

val LocalStatusPalette = staticCompositionLocalOf { LightStatusPalette }
