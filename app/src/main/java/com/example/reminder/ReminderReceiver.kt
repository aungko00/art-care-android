package com.example.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import com.example.ArtCareApplication
import com.example.data.DateKey
import com.example.data.DoseStatus
import com.example.voice.ReminderToneManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val app = context.applicationContext as ArtCareApplication
        val isSnoozed = intent.getBooleanExtra(NotificationHelper.EXTRA_SNOOZED, false)

        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val wakeLock = powerManager?.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "artcare:reminder_wake"
        )?.apply {
            setReferenceCounted(false)
            acquire(15_000L)
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = app.settingsRepository.getCurrentSettings()
                if (!settings.isReminderEnabled && !isSnoozed) return@launch

                val todayKey = DateKey.today().key

                // Always keep tomorrow's daily alarm chained even when app is closed
                if (!isSnoozed && settings.isReminderEnabled) {
                    app.settingsRepository.setSnoozeUsedDate("")
                    AlarmScheduler.scheduleDailyReminder(
                        context,
                        settings.reminderHour,
                        settings.reminderMinute,
                        forceTomorrow = true
                    )
                } else if (isSnoozed) {
                    // Defensively lock out any further snooze for today
                    app.settingsRepository.setSnoozeUsedDate(todayKey)
                }

                val todayRecord = app.doseRepository.getRecord(todayKey)
                if (todayRecord?.parsedStatus != DoseStatus.TAKEN) {
                    val snoozeAllowed = !isSnoozed
                    NotificationHelper.showPersistentReminder(
                        context = context,
                        settings = settings,
                        isTest = false,
                        isRepost = false,
                        snoozeAllowed = snoozeAllowed
                    )
                    ReminderAlertController.startAlert(context, settings)
                }
            } finally {
                try {
                    if (wakeLock?.isHeld == true) wakeLock.release()
                } catch (_: Exception) {
                    // Safe ignore
                }
                pendingResult.finish()
            }
        }
    }
}
