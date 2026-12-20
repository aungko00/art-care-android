package com.example.reminder

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.UserSettings
import com.example.voice.ReminderToneManager
import com.example.voice.VoiceReminderManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Coordinates continuous looping vibration + looping reminder tone until the user
 * explicitly responds (Confirm Taken or Snooze). Also exposes an active alert signal
 * so ReminderAlertActivity closes immediately when dismissed from the notification shade.
 */
object ReminderAlertController {

    private val CONTINUOUS_VIBRATION_PATTERN = longArrayOf(0L, 650L, 350L, 650L, 900L)

    private val _isAlertActive = MutableStateFlow(false)
    val isAlertActive: StateFlow<Boolean> = _isAlertActive.asStateFlow()

    @Volatile
    private var vibratorRef: Vibrator? = null

    fun startAlert(context: Context, settings: UserSettings) {
        val appContext = context.applicationContext
        _isAlertActive.value = true

        if (settings.vibrationEnabled) {
            startContinuousVibration(appContext)
        } else {
            stopVibration(appContext)
        }

        if (settings.soundEnabled) {
            ReminderToneManager.getInstance(appContext).playReminderTone(
                savedUriString = settings.selectedToneUri,
                loop = true
            )
        }
    }

    fun stopAlert(context: Context) {
        val appContext = context.applicationContext
        _isAlertActive.value = false
        stopVibration(appContext)
        ReminderToneManager.getInstance(appContext).stop()
        VoiceReminderManager.getInstance(appContext).stop()
    }

    private fun startContinuousVibration(context: Context) {
        try {
            val vibrator = obtainVibrator(context) ?: return
            if (!vibrator.hasVibrator()) return
            vibrator.cancel()
            vibratorRef = vibrator

            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = VibrationEffect.createWaveform(CONTINUOUS_VIBRATION_PATTERN, 0)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val vibAttrs = android.os.VibrationAttributes.Builder()
                        .setUsage(android.os.VibrationAttributes.USAGE_ALARM)
                        .build()
                    vibrator.vibrate(effect, vibAttrs)
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(effect, audioAttributes)
                }
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(CONTINUOUS_VIBRATION_PATTERN, 0, audioAttributes)
            }
        } catch (_: Exception) {
            // Gracefully ignore if OEM blocks vibrator temporarily
        }
    }

    private fun stopVibration(context: Context) {
        try {
            vibratorRef?.cancel()
            obtainVibrator(context)?.cancel()
        } catch (_: Exception) {
            // Safe ignore
        }
        vibratorRef = null
    }

    private fun obtainVibrator(context: Context): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }
}
