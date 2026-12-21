package com.example.i18n

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val shortLabel: String,
    val englishName: String
) {
    MYANMAR("my", "မြန်မာ", "MY", "Myanmar"),
    ENGLISH("en", "English", "EN", "English"),
    THAI("th", "ไทย", "TH", "Thai"),
    CHINESE("zh", "中文", "ZH", "Chinese"),
    JAPANESE("ja", "日本語", "JA", "Japanese"),
    KOREAN("ko", "한국어", "KO", "Korean"),
    HINDI("hi", "हिन्दी", "HI", "Hindi"),
    FRENCH("fr", "Français", "FR", "French"),
    SPANISH("es", "Español", "ES", "Spanish"),
    MALAY("ms", "Bahasa Melayu", "MS", "Malay");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}
