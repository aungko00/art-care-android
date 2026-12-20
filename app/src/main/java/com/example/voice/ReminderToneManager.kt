package com.example.voice

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

enum class ToneCategory {
    ALL,
    NOTIFICATION,
    ALARM
}

data class ReminderTone(
    val uriString: String,
    val title: String,
    val category: ToneCategory,
    val isDefault: Boolean = false
)

/**
 * Loads real device Notification and Alarm ringtones via Android RingtoneManager
 * and handles live preview + alarm playback with zero extra permissions.
 */
class ReminderToneManager private constructor(private val appContext: Context) {

    private var mediaPlayer: MediaPlayer? = null

    private val _playingToneUri = MutableStateFlow<String?>(null)
    val playingToneUri: StateFlow<String?> = _playingToneUri.asStateFlow()

    private val _tones = MutableStateFlow<List<ReminderTone>>(emptyList())
    val tones: StateFlow<List<ReminderTone>> = _tones.asStateFlow()

    suspend fun loadTones(defaultNotifLabel: String, defaultAlarmLabel: String): List<ReminderTone> {
        val loaded = withContext(Dispatchers.IO) {
            val result = mutableListOf<ReminderTone>()
            val seen = mutableSetOf<String>()

            // Default Notification tone
            val defaultNotifUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            if (defaultNotifUri != null) {
                val uriStr = defaultNotifUri.toString()
                val resolvedTitle = safeToneTitle(defaultNotifUri) ?: defaultNotifLabel
                if (seen.add(uriStr)) {
                    result.add(
                        ReminderTone(
                            uriString = uriStr,
                            title = resolvedTitle,
                            category = ToneCategory.NOTIFICATION,
                            isDefault = true
                        )
                    )
                }
            }

            // Default Alarm tone
            val defaultAlarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            if (defaultAlarmUri != null) {
                val uriStr = defaultAlarmUri.toString()
                val resolvedTitle = safeToneTitle(defaultAlarmUri) ?: defaultAlarmLabel
                if (seen.add(uriStr)) {
                    result.add(
                        ReminderTone(
                            uriString = uriStr,
                            title = resolvedTitle,
                            category = ToneCategory.ALARM,
                            isDefault = true
                        )
                    )
                }
            }

            // Device Notification songs
            readCategoryTones(RingtoneManager.TYPE_NOTIFICATION, ToneCategory.NOTIFICATION, seen, result)
            // Device Alarm songs
            readCategoryTones(RingtoneManager.TYPE_ALARM, ToneCategory.ALARM, seen, result)

            result.toList()
        }
        _tones.value = loaded
        return loaded
    }

    private fun readCategoryTones(
        ringtoneType: Int,
        category: ToneCategory,
        seen: MutableSet<String>,
        out: MutableList<ReminderTone>
    ) {
        try {
            val manager = RingtoneManager(appContext).apply { setType(ringtoneType) }
            val cursor = manager.cursor ?: return
            cursor.use { c ->
                while (c.moveToNext()) {
                    val uri = manager.getRingtoneUri(c.position) ?: continue
                    val uriStr = uri.toString()
                    if (!seen.add(uriStr)) continue
                    val title = c.getString(RingtoneManager.TITLE_COLUMN_INDEX)
                        ?.trim()
                        .orEmpty()
                        .ifEmpty { safeToneTitle(uri) ?: "Tone ${out.size + 1}" }
                    out.add(
                        ReminderTone(
                            uriString = uriStr,
                            title = title,
                            category = category,
                            isDefault = false
                        )
                    )
                }
            }
        } catch (_: Exception) {
            // Gracefully keep defaults if OEM restricts cursor access
        }
    }

    private fun safeToneTitle(uri: Uri): String? {
        return try {
            RingtoneManager.getRingtone(appContext, uri)?.getTitle(appContext)?.takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }

    fun resolveEffectiveUri(savedUriString: String): Uri? {
        if (savedUriString.isNotBlank()) {
            return try {
                Uri.parse(savedUriString)
            } catch (_: Exception) {
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            }
        }
        return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
    }

    fun previewTone(tone: ReminderTone) {
        if (_playingToneUri.value == tone.uriString) {
            stop()
            return
        }
        playInternal(
            uriString = tone.uriString,
            isAlarm = false,
            activeKey = tone.uriString
        )
    }

    fun playReminderTone(savedUriString: String, loop: Boolean = false) {
        val uri = resolveEffectiveUri(savedUriString) ?: return
        playInternal(
            uriString = uri.toString(),
            isAlarm = true,
            activeKey = uri.toString(),
            loop = loop
        )
    }

    private fun playInternal(uriString: String, isAlarm: Boolean, activeKey: String, loop: Boolean = false) {
        stop()
        val uri = resolveEffectiveUri(uriString) ?: return
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(if (isAlarm) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(appContext, uri)
                isLooping = loop
                if (!loop) {
                    setOnCompletionListener {
                        stop()
                    }
                }
                setOnErrorListener { _, _, _ ->
                    stop()
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = player
            _playingToneUri.value = activeKey
        } catch (_: Exception) {
            // Fallback to Ringtone API if MediaPlayer rejects a provider URI
            try {
                RingtoneManager.getRingtone(appContext, uri)?.apply {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                        isLooping = loop
                    }
                    play()
                }
            } catch (_: Exception) {
                // Safe ignore
            }
            _playingToneUri.value = null
        }
    }

    fun stop() {
        try {
            mediaPlayer?.let { player ->
                if (player.isPlaying) player.stop()
                player.reset()
                player.release()
            }
        } catch (_: Exception) {
            // Safe ignore
        }
        mediaPlayer = null
        _playingToneUri.value = null
    }

    companion object {
        @Volatile
        private var INSTANCE: ReminderToneManager? = null

        fun getInstance(context: Context): ReminderToneManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ReminderToneManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
