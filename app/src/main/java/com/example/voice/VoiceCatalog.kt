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

    // Kept within natural human vocal range (0.90–1.08 pitch, 0.88–0.98 rate)
    // to avoid harsh/robotic pitch distortion on Android TTS engines.
    val profiles: List<VoiceProfile> = listOf(
        // Female voices
        VoiceProfile(
            id = "female_warm",
            displayName = "Thidar",
            descriptorKey = "warm",
            category = VoiceCategory.FEMALE,
            pitch = 1.02f,
            speechRate = 0.90f,
            isDefault = true,
            prefersFemaleHints = true
        ),
        VoiceProfile(
            id = "female_bright",
            displayName = "Maya",
            descriptorKey = "bright",
            category = VoiceCategory.FEMALE,
            pitch = 1.06f,
            speechRate = 0.95f,
            prefersFemaleHints = true
        ),
        VoiceProfile(
            id = "female_gentle",
            displayName = "Elena",
            descriptorKey = "gentle",
            category = VoiceCategory.FEMALE,
            pitch = 0.99f,
            speechRate = 0.86f,
            prefersFemaleHints = true
        ),
        // Male voices
        VoiceProfile(
            id = "male_calm",
            displayName = "Aung",
            descriptorKey = "calm",
            category = VoiceCategory.MALE,
            pitch = 0.92f,
            speechRate = 0.90f,
            prefersMaleHints = true
        ),
        VoiceProfile(
            id = "male_clear",
            displayName = "David",
            descriptorKey = "clear",
            category = VoiceCategory.MALE,
            pitch = 0.90f,
            speechRate = 0.95f,
            prefersMaleHints = true
        ),
        VoiceProfile(
            id = "male_steady",
            displayName = "Kenji",
            descriptorKey = "steady",
            category = VoiceCategory.MALE,
            pitch = 0.94f,
            speechRate = 0.87f,
            prefersMaleHints = true
        ),
        // AI-style natural cadence presets (uses highest-quality installed neural/local voice)
        VoiceProfile(
            id = "ai_aura",
            displayName = "Aura AI",
            descriptorKey = "ai_crisp",
            category = VoiceCategory.AI,
            pitch = 1.00f,
            speechRate = 0.92f,
            prefersFemaleHints = true
        ),
        VoiceProfile(
            id = "ai_nova",
            displayName = "Nova AI",
            descriptorKey = "ai_warm",
            category = VoiceCategory.AI,
            pitch = 1.04f,
            speechRate = 0.89f,
            prefersFemaleHints = true
        ),
        VoiceProfile(
            id = "ai_atlas",
            displayName = "Atlas AI",
            descriptorKey = "ai_deep",
            category = VoiceCategory.AI,
            pitch = 0.91f,
            speechRate = 0.90f,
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
     * Exact spoken medication reminder message formatted with natural breathing pauses
     * for clearer prosody and intonation in the selected voice language.
     */
    fun spokenReminderText(language: AppLanguage): String = when (language) {
        AppLanguage.MYANMAR -> "လူကြီးမင်း၊ ဆေးသောက်ရမယ့် အချိန် ရောက်ပါပြီ။"
        AppLanguage.ENGLISH -> "Hello, it is time to take your medication."
        AppLanguage.THAI -> "สวัสดีค่ะ ถึงเวลาทานยาของคุณแล้วค่ะ"
        AppLanguage.CHINESE -> "您好，现在是您服药的时间了。"
        AppLanguage.JAPANESE -> "お薬を飲む時間になりました。"
        AppLanguage.KOREAN -> "안녕하세요, 약 복용 시간입니다."
        AppLanguage.HINDI -> "नमस्ते, आपकी दवा लेने का समय हो गया है।"
        AppLanguage.FRENCH -> "Bonjour, il est temps de prendre votre médicament."
        AppLanguage.SPANISH -> "Hola, es hora de tomar su medicamento."
        AppLanguage.MALAY -> "Hai, sudah tiba masanya untuk mengambil ubat anda."
    }
}
