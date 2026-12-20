package com.example.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.ArtCareApplication
import com.example.data.DateKey
import com.example.data.DoseStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val validActions = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            "android.intent.action.QUICKBOOT_POWERON",
            "com.htc.intent.action.QUICKBOOT_POWERON"
        )
        if (intent.action !in validActions) return

        val pendingResult = goAsync()
        val app = context.applicationContext as ArtCareApplication

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = app.settingsRepository.getCurrentSettings()
                if (!settings.isReminderEnabled) return@launch

                AlarmScheduler.scheduleDailyReminder(
                    context,
                    settings.reminderHour,
                    settings.reminderMinute
                )

                // If today's scheduled time has already passed and dose is unconfirmed, restore alert
                val now = Calendar.getInstance()
                val scheduledMinutes = settings.reminderHour * 60 + settings.reminderMinute
                val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
                if (nowMinutes >= scheduledMinutes) {
                    val todayRecord = app.doseRepository.getRecord(DateKey.today().key)
                    if (todayRecord?.parsedStatus != DoseStatus.TAKEN) {
                        NotificationHelper.showPersistentReminder(
                            context = context,
                            settings = settings,
                            isTest = false,
                            isRepost = true
                        )
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
