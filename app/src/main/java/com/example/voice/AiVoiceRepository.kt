package com.example.voice

import com.example.i18n.AppLanguage

/**
 * Abstraction for cloud-based Gemini AI Text-to-Speech synthesis.
 * Routing through a single repository keeps the app ready to swap in
 * Firebase AI Logic (gemini-3.1-flash-tts-preview) once Firebase is enabled.
 */
interface AiVoiceRepository {
    val isCloudAvailable: Boolean

    suspend fun synthesizeReminderSpeech(
        text: String,
        language: AppLanguage,
        profile: VoiceProfile
    ): AiVoiceSynthesisResult
}

sealed interface AiVoiceSynthesisResult {
    data class SynthesizedAudio(val audioBytes: ByteArray, val mimeType: String) : AiVoiceSynthesisResult
    data class Placeholder(val reason: String) : AiVoiceSynthesisResult
}

/**
 * Default fallback used when Firebase has not been enabled.
 * Returns a clearly labeled placeholder result instead of calling any remote API
 * or embedding API keys.
 */
class PlaceholderAiVoiceRepository : AiVoiceRepository {
    override val isCloudAvailable: Boolean = false

    override suspend fun synthesizeReminderSpeech(
        text: String,
        language: AppLanguage,
        profile: VoiceProfile
    ): AiVoiceSynthesisResult {
        return AiVoiceSynthesisResult.Placeholder(
            reason = "Cloud Gemini AI voice requires Firebase. Using on-device voice preview as placeholder."
        )
    }
}
