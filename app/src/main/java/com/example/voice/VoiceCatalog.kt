package com.example.voice

import com.example.i18n.AppLanguage
import java.util.Locale

enum class VoiceCategory {
    ALL,
    FEMALE,
    MALE,
    AI
}

data class VoiceProfile(
    val id: String,
    val displayName: String,
    val descriptorKey: String,
    val category: VoiceCategory,
    val pitch: Float,
    val speechRate: Float,
    val isDefault: Boolean = false,
    val prefersMaleHints: Boolean = false,
    val prefersFemaleHints: Boolean = false
)

object VoiceCatalog {

    val profiles: List<VoiceProfile> = listOf(
        // Female voices
        VoiceProfile(
            id = "female_warm",
            displayName = "Thidar",
            descriptorKey = "warm",
            category = VoiceCategory.FEMALE,
            pitch = 1.12f,
            speechRate = 0.94f,
            isDefault = true,
            prefersFemaleHints = true
        ),
        VoiceProfile(
            id = "female_bright",
            displayName = "Maya",
            descriptorKey = "bright",
            category = VoiceCategory.FEMALE,
            pitch = 1.24f,
            speechRate = 1.00f,
            prefersFemaleHints = true
        ),
        VoiceProfile(
            id = "female_gentle",
            displayName = "Elena",
            descriptorKey = "gentle",
            category = VoiceCategory.FEMALE,
            pitch = 1.05f,
            speechRate = 0.88f,
            prefersFemaleHints = true
        ),
        // Male voices
        VoiceProfile(
            id = "male_calm",
            displayName = "Aung",
            descriptorKey = "calm",
            category = VoiceCategory.MALE,
            pitch = 0.82f,
            speechRate = 0.94f,
            prefersMaleHints = true
        ),
        VoiceProfile(
            id = "male_clear",
            displayName = "David",
            descriptorKey = "clear",
            category = VoiceCategory.MALE,
            pitch = 0.74f,
            speechRate = 0.98f,
            prefersMaleHints = true
        ),
        VoiceProfile(
            id = "male_steady",
            displayName = "Kenji",
            descriptorKey = "steady",
            category = VoiceCategory.MALE,
            pitch = 0.88f,
            speechRate = 0.89f,
            prefersMaleHints = true
        ),
        // AI / Studio voices
        VoiceProfile(
            id = "ai_aura",
            displayName = "Aura AI",
            descriptorKey = "ai_crisp",
            category = VoiceCategory.AI,
            pitch = 1.00f,
            speechRate = 0.96f,
            prefersFemaleHints = true
        ),
        VoiceProfile(
            id = "ai_nova",
            displayName = "Nova AI",
            descriptorKey = "ai_warm",
            category = VoiceCategory.AI,
            pitch = 1.10f,
            speechRate = 0.92f,
            prefersFemaleHints = true
        ),
        VoiceProfile(
            id = "ai_atlas",
            displayName = "Atlas AI",
            descriptorKey = "ai_deep",
            category = VoiceCategory.AI,
            pitch = 0.78f,
            speechRate = 0.93f,
            prefersMaleHints = true
        )
    )

    fun findById(id: String?): VoiceProfile =
        profiles.firstOrNull { it.id == id } ?: profiles.first()

    fun localeFor(language: AppLanguage): Locale = when (language) {
        AppLanguage.MYANMAR -> Locale("my", "MM")
        AppLanguage.ENGLISH -> Locale("en", "US")
        AppLanguage.THAI -> Locale("th", "TH")
        AppLanguage.CHINESE -> Locale("zh", "CN")
        AppLanguage.JAPANESE -> Locale("ja", "JP")
        AppLanguage.KOREAN -> Locale("ko", "KR")
        AppLanguage.HINDI -> Locale("hi", "IN")
        AppLanguage.FRENCH -> Locale("fr", "FR")
        AppLanguage.SPANISH -> Locale("es", "ES")
        AppLanguage.MALAY -> Locale("ms", "MY")
    }

    /**
     * Exact spoken medication reminder message in the independently selected voice language.
     */
    fun spokenReminderText(language: AppLanguage): String = when (language) {
        AppLanguage.MYANMAR -> "လူကြီးမင်း ဆေးသောက်ရမယ့်အချိန်ရောက်ပါပြီ"
        AppLanguage.ENGLISH -> "It is time to take your medication."
        AppLanguage.THAI -> "ถึงเวลาทานยาของคุณแล้วค่ะ"
        AppLanguage.CHINESE -> "您好，现在是您服药的时间了。"
        AppLanguage.JAPANESE -> "お薬を飲む時間になりました。"
        AppLanguage.KOREAN -> "약 복용 시간입니다."
        AppLanguage.HINDI -> "कृपया ध्यान दें, आपकी दवा लेने का समय हो गया है।"
        AppLanguage.FRENCH -> "Il est temps de prendre votre médicament."
        AppLanguage.SPANISH -> "Es hora de tomar su medicamento."
        AppLanguage.MALAY -> "Sudah tiba masanya untuk mengambil ubat anda."
    }
}
