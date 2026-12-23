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

class DoseActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val app = context.applicationContext as ArtCareApplication
        val action = intent.action
        val isTest = intent.getBooleanExtra(NotificationHelper.EXTRA_IS_TEST, false)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = app.settingsRepository.getCurrentSettings()
                val todayKey = DateKey.today().key

                when (action) {
                    NotificationHelper.ACTION_CONFIRM_TAKEN -> {
                        ReminderAlertController.stopAlert(context)
                        NotificationHelper.cancelReminder(context)
                        if (!isTest) {
                            app.doseRepository.markTaken(
                                dateKey = todayKey,
                                scheduledHour = settings.reminderHour,
                                scheduledMinute = settings.reminderMinute,
                                confirmedAtMillis = System.currentTimeMillis()
                            )
                            app.settingsRepository.setSnoozeUsedDate("")
                            AlarmScheduler.cancelSnooze(context)
                            if (settings.isReminderEnabled) {
                                AlarmScheduler.scheduleDailyReminder(
                                    context,
                                    settings.reminderHour,
                                    settings.reminderMinute,
                                    forceTomorrow = true
                                )
                            }
                        }
                    }

                    NotificationHelper.ACTION_SNOOZE -> {
                        if (isTest) {
                            ReminderAlertController.stopAlert(context)
                            NotificationHelper.cancelReminder(context)
                        } else if (settings.snoozeUsedDate == todayKey) {
                            // Strict one-time snooze already used today: reject snooze and keep alert ringing persistently
                            NotificationHelper.showPersistentReminder(
                                context = context,
                                settings = settings,
                                isTest = false,
                                isRepost = false,
                                isSnoozedBanner = false,
                                snoozeAllowed = false
                            )
                            ReminderAlertController.startAlert(context, settings)
                        } else {
                            // Allow the single 5 or 10 minute snooze for today and lock out further snoozes
                            ReminderAlertController.stopAlert(context)
                            app.settingsRepository.setSnoozeUsedDate(todayKey)
                            AlarmScheduler.scheduleSnooze(context, settings.snoozeMinutes)
                            NotificationHelper.showPersistentReminder(
                                context = context,
                                settings = settings,
                                isTest = false,
                                isRepost = true,
                                isSnoozedBanner = true,
                                snoozeAllowed = false
                            )
                        }
                    }

                    NotificationHelper.ACTION_REPOST -> {
                        // On Android 14+, users can manually swipe away ongoing notifications.
                        // Re-post silently if today's dose is still unconfirmed (or an unconfirmed test).
                        val todayRecord = app.doseRepository.getRecord(todayKey)
                        if (todayRecord?.parsedStatus != DoseStatus.TAKEN || isTest) {
                            if (settings.isReminderEnabled || isTest) {
                                val snoozeAllowed = isTest || settings.snoozeUsedDate != todayKey
                                NotificationHelper.showPersistentReminder(
                                    context = context,
                                    settings = settings,
                                    isTest = isTest,
                                    isRepost = true,
                                    snoozeAllowed = snoozeAllowed
                                )
                            }
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
