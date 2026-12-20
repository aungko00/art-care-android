package com.example.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.ArtCareApplication
import com.example.data.DateKey
import com.example.data.DoseStatus
import com.example.voice.VoiceReminderManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val app = context.applicationContext as ArtCareApplication
        val isSnoozed = intent.getBooleanExtra(NotificationHelper.EXTRA_SNOOZED, false)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = app.settingsRepository.getCurrentSettings()
                if (!settings.isReminderEnabled && !isSnoozed) return@launch

                // Always keep tomorrow's daily alarm chained
                if (!isSnoozed && settings.isReminderEnabled) {
                    AlarmScheduler.scheduleDailyReminder(
                        context,
                        settings.reminderHour,
                        settings.reminderMinute,
                        forceTomorrow = true
                    )
                }

                val todayRecord = app.doseRepository.getRecord(DateKey.today().key)
                if (todayRecord?.parsedStatus != DoseStatus.TAKEN) {
                    NotificationHelper.showPersistentReminder(
                        context = context,
                        settings = settings,
                        isTest = false,
                        isRepost = false
                    )
                    if (settings.voiceReminderEnabled) {
                        VoiceReminderManager.getInstance(context).speakAlarmReminder(
                            language = settings.voiceLanguage,
                            profileId = settings.selectedVoiceId
                        )
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
