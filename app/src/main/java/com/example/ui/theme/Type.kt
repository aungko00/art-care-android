package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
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

/**
 * Builds Material 3 Typography with distinctive, cohesive bundled Google Fonts
 * tailored to EVERY supported app language.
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

    val lineBoost = when (language) {
        AppLanguage.MYANMAR -> 1.18f
        AppLanguage.THAI, AppLanguage.HINDI -> 1.10f
        else -> 1.02f
    }

    return Typography(
        displayLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 40.sp,
            lineHeight = (48 * lineBoost).sp,
            letterSpacing = (-0.2).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 29.sp,
            lineHeight = (36 * lineBoost).sp,
            letterSpacing = (-0.1).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            lineHeight = (29 * lineBoost).sp
        ),
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 19.sp,
            lineHeight = (26 * lineBoost).sp
        ),
        titleMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = (23 * lineBoost).sp
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = (20 * lineBoost).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = (24 * lineBoost).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = (21 * lineBoost).sp
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = (18 * lineBoost).sp
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            lineHeight = (20 * lineBoost).sp
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = (17 * lineBoost).sp
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            lineHeight = (15 * lineBoost).sp
        )
    )
}
