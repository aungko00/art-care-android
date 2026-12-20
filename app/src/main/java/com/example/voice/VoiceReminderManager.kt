package com.example.voice

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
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
 * Shared on-device Text-to-Speech engine for ART Care.
 * Prefers Google Speech Services neural/natural voices, applies natural vocal cadence,
 * and never reads non-English text using a mismatched English voice.
 */
class VoiceReminderManager private constructor(
    private val appContext: Context,
    val aiVoiceRepository: AiVoiceRepository = PlaceholderAiVoiceRepository()
) {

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
        val preferredEngine = resolvePreferredEngine()
        val initListener = TextToSpeech.OnInitListener { status ->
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
        tts = if (preferredEngine != null) {
            TextToSpeech(appContext, initListener, preferredEngine)
        } else {
            TextToSpeech(appContext, initListener)
        }
    }

    private fun resolvePreferredEngine(): String? {
        return try {
            val googlePkg = "com.google.android.tts"
            appContext.packageManager.getPackageInfo(googlePkg, 0)
            googlePkg
        } catch (_: Exception) {
            null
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

            // Never speak Burmese/Asian text using a mismatched default English voice
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                _languageStatus.value = _languageStatus.value + (
                    language to if (langResult == TextToSpeech.LANG_MISSING_DATA) {
                        TtsLanguageStatus.MISSING_DATA
                    } else {
                        TtsLanguageStatus.UNSUPPORTED
                    }
                )
                _playingVoiceId.value = null
                if (isAlarm) {
                    playGentleFallbackChime()
                }
                return
            }

            val matchedVoice = selectBestNaturalVoice(engine, language, profile)
            if (matchedVoice != null) {
                engine.voice = matchedVoice
                // When a real distinct voice is selected, keep pitch very natural
                engine.setPitch(profile.pitch.coerceIn(0.92f, 1.06f))
            } else {
                engine.setPitch(profile.pitch)
            }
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
                engine.playSilentUtterance(1100L, TextToSpeech.QUEUE_ADD, "${utteranceId}_gap")
                engine.speak(text, TextToSpeech.QUEUE_ADD, null, "${utteranceId}_repeat")
            }
        } catch (_: Exception) {
            _playingVoiceId.value = null
        }
    }

    private fun selectBestNaturalVoice(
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

        // Score higher for natural/high-quality Google neural/wavenet voices matching gender hints
        val maleHints = listOf("male", "-m-", "_m_", "man", "baritone")
        val femaleHints = listOf("female", "-f-", "_f_", "woman", "soprano")

        return available.maxByOrNull { voice ->
            val lower = voice.name.lowercase(Locale.ROOT)
            var score = voice.quality
            if (lower.contains("neural") || lower.contains("wavenet") || lower.contains("studio")) {
                score += 200
            }
            if (!voice.isNetworkConnectionRequired) {
                score += 80
            }
            val matchesGender = if (profile.prefersMaleHints) {
                maleHints.any { lower.contains(it) } && !lower.contains("female")
            } else {
                femaleHints.any { lower.contains(it) }
            }
            if (matchesGender) score += 120
            score
        }
    }

    private fun playGentleFallbackChime() {
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            RingtoneManager.getRingtone(appContext, uri)?.play()
        } catch (_: Exception) {
            // Safe ignore
        }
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
