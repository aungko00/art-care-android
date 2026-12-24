package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.i18n.AppLanguage

// Expressive rounded display + clean friendly body pairing for Latin scripts (EN, FR, ES, MS)
val FredokaDisplayFamily = FontFamily(
    Font(R.font.fredoka, FontWeight.Normal),
    Font(R.font.fredoka, FontWeight.Medium),
    Font(R.font.fredoka, FontWeight.SemiBold),
    Font(R.font.fredoka, FontWeight.Bold)
)

val NunitoBodyFamily = FontFamily(
    Font(R.font.nunito, FontWeight.Normal),
    Font(R.font.nunito, FontWeight.Medium),
    Font(R.font.nunito, FontWeight.SemiBold),
    Font(R.font.nunito, FontWeight.Bold)
)

// Classical editorial serif Myanmar typeface for unmistakable distinction & readability
val NotoSerifMyanmarFamily = FontFamily(
    Font(R.font.noto_serif_myanmar, FontWeight.Normal),
    Font(R.font.noto_serif_myanmar, FontWeight.Medium),
    Font(R.font.noto_serif_myanmar, FontWeight.SemiBold),
    Font(R.font.noto_serif_myanmar, FontWeight.Bold)
)

// Distinct expressive fonts for all remaining app languages
val KanitThaiFamily = FontFamily(
    Font(R.font.kanit, FontWeight.Normal),
    Font(R.font.kanit, FontWeight.Medium),
    Font(R.font.kanit, FontWeight.SemiBold),
    Font(R.font.kanit, FontWeight.Bold)
)

val Baloo2HindiFamily = FontFamily(
    Font(R.font.baloo_2, FontWeight.Normal),
    Font(R.font.baloo_2, FontWeight.Medium),
    Font(R.font.baloo_2, FontWeight.SemiBold),
    Font(R.font.baloo_2, FontWeight.Bold)
)

val MPlusRoundedJapaneseFamily = FontFamily(
    Font(R.font.m_plus_rounded_1c, FontWeight.Normal),
    Font(R.font.m_plus_rounded_1c, FontWeight.Medium),
    Font(R.font.m_plus_rounded_1c, FontWeight.SemiBold),
    Font(R.font.m_plus_rounded_1c, FontWeight.Bold)
)

val GowunDodumKoreanFamily = FontFamily(
    Font(R.font.gowun_dodum, FontWeight.Normal),
    Font(R.font.gowun_dodum, FontWeight.Medium),
    Font(R.font.gowun_dodum, FontWeight.SemiBold),
    Font(R.font.gowun_dodum, FontWeight.Bold)
)

val ZcoolXiaoWeiChineseFamily = FontFamily(
    Font(R.font.zcool_xiaowei, FontWeight.Normal),
    Font(R.font.zcool_xiaowei, FontWeight.Medium),
    Font(R.font.zcool_xiaowei, FontWeight.SemiBold),
    Font(R.font.zcool_xiaowei, FontWeight.Bold)
)

// Removes Android's oversized per-font top/bottom padding and vertically centers glyphs
// so non-Latin fonts align identically with Latin icons, pills, and cards.
val ArtCarePlatformTextStyle = PlatformTextStyle(includeFontPadding = false)
val ArtCareLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

/**
 * Optical scale factor applied per language so glyphs across Myanmar, Thai, Hindi,
 * CJK, and Latin scripts appear balanced at the same visual size and container height.
 */
fun languageOpticalFontScale(language: AppLanguage): Float = when (language) {
    AppLanguage.MYANMAR -> 0.84f
    AppLanguage.THAI, AppLanguage.HINDI -> 0.91f
    AppLanguage.JAPANESE, AppLanguage.KOREAN, AppLanguage.CHINESE -> 0.94f
    AppLanguage.ENGLISH,
    AppLanguage.FRENCH,
    AppLanguage.SPANISH,
    AppLanguage.MALAY -> 1.00f
}

/**
 * Returns true if the string consists exclusively of printable ASCII characters,
 * allowing Latin tokens ("ART Care", "MY", "eg", "Default (262)") to render with
 * crisp Fredoka/Nunito metrics instead of non-Latin fallback glyph metrics.
 */
fun isPureAscii(text: String): Boolean = text.isNotEmpty() && text.all { it.code < 128 }

val LocalLanguageFontScale = compositionLocalOf { 1.0f }

private fun scaledSp(base: Float, scale: Float, minFloor: Float = 10f) =
    (base * scale).coerceAtLeast(minFloor).sp

private fun scaledLineSp(baseSize: Float, scale: Float, lineMultiplier: Float, minSizeFloor: Float = 10f) =
    ((baseSize * scale).coerceAtLeast(minSizeFloor) * lineMultiplier).sp

/**
 * Builds Material 3 Typography with distinctive, cohesive bundled Google Fonts
 * optically normalized across EVERY supported app language.
 */
fun artCareTypography(
    isMyanmar: Boolean,
    language: AppLanguage = if (isMyanmar) AppLanguage.MYANMAR else AppLanguage.ENGLISH
): Typography {
    val (displayFamily, bodyFamily) = when (language) {
        AppLanguage.MYANMAR -> NotoSerifMyanmarFamily to NotoSerifMyanmarFamily
        AppLanguage.THAI -> KanitThaiFamily to KanitThaiFamily
        AppLanguage.HINDI -> Baloo2HindiFamily to Baloo2HindiFamily
        AppLanguage.JAPANESE -> MPlusRoundedJapaneseFamily to MPlusRoundedJapaneseFamily
        AppLanguage.KOREAN -> GowunDodumKoreanFamily to GowunDodumKoreanFamily
        AppLanguage.CHINESE -> ZcoolXiaoWeiChineseFamily to ZcoolXiaoWeiChineseFamily
        AppLanguage.ENGLISH,
        AppLanguage.FRENCH,
        AppLanguage.SPANISH,
        AppLanguage.MALAY -> FredokaDisplayFamily to NunitoBodyFamily
    }

    val fontScale = languageOpticalFontScale(language)
    // Extra line-height headroom strictly prevents vertical clipping of Myanmar/Thai/Devanagari diacritics
    val lineMult = when (language) {
        AppLanguage.MYANMAR -> 1.42f
        AppLanguage.THAI, AppLanguage.HINDI -> 1.36f
        AppLanguage.JAPANESE, AppLanguage.KOREAN, AppLanguage.CHINESE -> 1.30f
        else -> 1.28f
    }

    return Typography(
        displayLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = scaledSp(40f, fontScale, 28f),
            lineHeight = scaledLineSp(40f, fontScale, 1.22f, 28f),
            letterSpacing = (-0.2).sp,
            platformStyle = ArtCarePlatformTextStyle,
            lineHeightStyle = ArtCareLineHeightStyle
        ),
        headlineLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = scaledSp(29f, fontScale, 22f),
            lineHeight = scaledLineSp(29f, fontScale, lineMult, 22f),
            letterSpacing = (-0.1).sp,
            platformStyle = ArtCarePlatformTextStyle,
            lineHeightStyle = ArtCareLineHeightStyle
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = scaledSp(22f, fontScale, 17f),
            lineHeight = scaledLineSp(22f, fontScale, lineMult, 17f),
            platformStyle = ArtCarePlatformTextStyle,
            lineHeightStyle = ArtCareLineHeightStyle
        ),
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = scaledSp(19f, fontScale, 15.5f),
            lineHeight = scaledLineSp(19f, fontScale, lineMult, 15.5f),
            platformStyle = ArtCarePlatformTextStyle,
            lineHeightStyle = ArtCareLineHeightStyle
        ),
        titleMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = scaledSp(16f, fontScale, 13f),
            lineHeight = scaledLineSp(16f, fontScale, lineMult, 13f),
            platformStyle = ArtCarePlatformTextStyle,
            lineHeightStyle = ArtCareLineHeightStyle
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = scaledSp(14f, fontScale, 11.5f),
            lineHeight = scaledLineSp(14f, fontScale, lineMult, 11.5f),
            platformStyle = ArtCarePlatformTextStyle,
            lineHeightStyle = ArtCareLineHeightStyle
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = scaledSp(16f, fontScale, 13f),
            lineHeight = scaledLineSp(16f, fontScale, lineMult, 13f),
            platformStyle = ArtCarePlatformTextStyle,
            lineHeightStyle = ArtCareLineHeightStyle
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = scaledSp(14f, fontScale, 11.5f),
            lineHeight = scaledLineSp(14f, fontScale, lineMult, 11.5f),
            platformStyle = ArtCarePlatformTextStyle,
            lineHeightStyle = ArtCareLineHeightStyle
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = scaledSp(12f, fontScale, 10.2f),
            lineHeight = scaledLineSp(12f, fontScale, lineMult, 10.2f),
            platformStyle = ArtCarePlatformTextStyle,
            lineHeightStyle = ArtCareLineHeightStyle
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Bold,
            fontSize = scaledSp(14f, fontScale, 11.5f),
            lineHeight = scaledLineSp(14f, fontScale, 1.32f, 11.5f),
            platformStyle = ArtCarePlatformTextStyle,
            lineHeightStyle = ArtCareLineHeightStyle
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = scaledSp(12f, fontScale, 10.2f),
            lineHeight = scaledLineSp(12f, fontScale, 1.30f, 10.2f),
            platformStyle = ArtCarePlatformTextStyle,
            lineHeightStyle = ArtCareLineHeightStyle
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = scaledSp(11f, fontScale, 9.6f),
            lineHeight = scaledLineSp(11f, fontScale, 1.30f, 9.6f),
            platformStyle = ArtCarePlatformTextStyle,
            lineHeightStyle = ArtCareLineHeightStyle
        )
    )
}
