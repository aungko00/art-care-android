package com.example.voice

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.i18n.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

enum class TtsLanguageStatus {
    CHECKING,
    READY,
    MISSING_DATA,
    UNSUPPORTED
}

/**
 * Shared offline-first Text-to-Speech engine for ART Care.
 * Speaks dose alerts in any independently selected language with Male / Female / AI profiles.
 */
class VoiceReminderManager private constructor(private val appContext: Context) {

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var pendingUtterance: Triple<AppLanguage, VoiceProfile, Boolean>? = null

    private val _playingVoiceId = MutableStateFlow<String?>(null)
    val playingVoiceId: StateFlow<String?> = _playingVoiceId.asStateFlow()

    private val _engineReady = MutableStateFlow(false)
    val engineReady: StateFlow<Boolean> = _engineReady.asStateFlow()

    private val _languageStatus = MutableStateFlow<Map<AppLanguage, TtsLanguageStatus>>(emptyMap())
    val languageStatus: StateFlow<Map<AppLanguage, TtsLanguageStatus>> = _languageStatus.asStateFlow()

    @Synchronized
    private fun ensureEngine() {
        if (tts != null) return
        tts = TextToSpeech(appContext) { status ->
            isInitialized = (status == TextToSpeech.SUCCESS)
            _engineReady.value = isInitialized
            if (isInitialized) {
                tts?.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit
                    override fun onDone(utteranceId: String?) {
                        _playingVoiceId.value = null
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _playingVoiceId.value = null
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        _playingVoiceId.value = null
                    }
                })
                refreshAllLanguageStatuses()
                pendingUtterance?.let { (lang, profile, isAlarm) ->
                    pendingUtterance = null
                    speakInternal(lang, profile, isAlarm)
                }
            }
        }
    }

    fun warmup() {
        ensureEngine()
    }

    fun checkLanguageStatus(language: AppLanguage): TtsLanguageStatus {
        val engine = tts
        if (engine == null || !isInitialized) {
            ensureEngine()
            return TtsLanguageStatus.CHECKING
        }
        val locale = VoiceCatalog.localeFor(language)
        val result = try {
            engine.isLanguageAvailable(locale)
        } catch (_: Exception) {
            TextToSpeech.LANG_NOT_SUPPORTED
        }
        val status = when (result) {
            TextToSpeech.LANG_AVAILABLE,
            TextToSpeech.LANG_COUNTRY_AVAILABLE,
            TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE -> TtsLanguageStatus.READY
            TextToSpeech.LANG_MISSING_DATA -> TtsLanguageStatus.MISSING_DATA
            else -> {
                // Retry with language-only locale (e.g., "my" instead of "my-MM")
                val fallback = try {
                    engine.isLanguageAvailable(Locale(language.code))
                } catch (_: Exception) {
                    TextToSpeech.LANG_NOT_SUPPORTED
                }
                when (fallback) {
                    TextToSpeech.LANG_AVAILABLE,
                    TextToSpeech.LANG_COUNTRY_AVAILABLE,
                    TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE -> TtsLanguageStatus.READY
                    TextToSpeech.LANG_MISSING_DATA -> TtsLanguageStatus.MISSING_DATA
                    else -> TtsLanguageStatus.UNSUPPORTED
                }
            }
        }
        _languageStatus.value = _languageStatus.value + (language to status)
        return status
    }

    fun refreshAllLanguageStatuses() {
        if (!isInitialized) return
        val map = mutableMapOf<AppLanguage, TtsLanguageStatus>()
        AppLanguage.entries.forEach { lang ->
            map[lang] = checkLanguageStatus(lang)
        }
        _languageStatus.value = map
    }

    fun previewVoice(language: AppLanguage, profile: VoiceProfile) {
        if (_playingVoiceId.value == profile.id) {
            stop()
            return
        }
        speak(language = language, profile = profile, isAlarm = false)
    }

    fun speakAlarmReminder(language: AppLanguage, profileId: String) {
        val profile = VoiceCatalog.findById(profileId)
        speak(language = language, profile = profile, isAlarm = true)
    }

    private fun speak(language: AppLanguage, profile: VoiceProfile, isAlarm: Boolean) {
        ensureEngine()
        if (!isInitialized) {
            pendingUtterance = Triple(language, profile, isAlarm)
            _playingVoiceId.value = profile.id
            return
        }
        speakInternal(language, profile, isAlarm)
    }

    private fun speakInternal(language: AppLanguage, profile: VoiceProfile, isAlarm: Boolean) {
        val engine = tts ?: return
        try {
            val targetLocale = VoiceCatalog.localeFor(language)
            var langResult = engine.setLanguage(targetLocale)
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                langResult = engine.setLanguage(Locale(language.code))
            }

            // Pick best matching installed device voice for category (female/male/AI)
            val matchedVoice = selectBestVoice(engine, language, profile)
            if (matchedVoice != null) {
                engine.voice = matchedVoice
            }

            engine.setPitch(profile.pitch)
            engine.setSpeechRate(profile.speechRate)

            engine.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(if (isAlarm) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )

            val text = VoiceCatalog.spokenReminderText(language)
            val utteranceId = "art_care_${UUID.randomUUID()}"
            _playingVoiceId.value = profile.id
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)

            if (isAlarm) {
                // Repeat once politely after a brief pause so the user doesn't miss it
                engine.playSilentUtterance(900L, TextToSpeech.QUEUE_ADD, "${utteranceId}_gap")
                engine.speak(text, TextToSpeech.QUEUE_ADD, null, "${utteranceId}_repeat")
            }
        } catch (_: Exception) {
            _playingVoiceId.value = null
        }
    }

    private fun selectBestVoice(
        engine: TextToSpeech,
        language: AppLanguage,
        profile: VoiceProfile
    ): Voice? {
        val available = try {
            engine.voices?.filter { voice ->
                voice.locale.language.equals(language.code, ignoreCase = true)
            }.orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
        if (available.isEmpty()) return null

        val offline = available.filter { !it.isNetworkConnectionRequired }.ifEmpty { available }

        val maleHints = listOf("male", "-m-", "_m_", "man", "baritone", "b", "d", "f")
        val femaleHints = listOf("female", "-f-", "_f_", "woman", "soprano", "a", "c", "e")

        val preferred = offline.firstOrNull { voice ->
            val lower = voice.name.lowercase(Locale.ROOT)
            if (profile.prefersMaleHints) {
                maleHints.any { lower.contains(it) } && !lower.contains("female")
            } else {
                femaleHints.any { lower.contains(it) }
            }
        }
        return preferred ?: offline.firstOrNull()
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {
            // Safe ignore
        }
        pendingUtterance = null
        _playingVoiceId.value = null
    }

    companion object {
        @Volatile
        private var INSTANCE: VoiceReminderManager? = null

        fun getInstance(context: Context): VoiceReminderManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: VoiceReminderManager(context.applicationContext).also { INSTANCE = it }
            }
        }

        fun openInstallVoiceData(context: Context) {
            try {
                val intent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (_: Exception) {
                // Fallback to system TTS settings if install activity is unavailable
                try {
                    val fallback = Intent("com.android.settings.TTS_SETTINGS").apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(fallback)
                } catch (_: Exception) {
                    // OEM blocked settings screen
                }
            }
        }
    }
}
