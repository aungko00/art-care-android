package com.example.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.DateKey
import com.example.data.UserSettings
import com.example.i18n.localizeDigits
import com.example.i18n.stringsFor
import com.example.ui.components.confirmDoseStringsFor

object NotificationHelper {

    const val NOTIFICATION_ID = 4102
    const val CHANNEL_SOUND_VIB = "art_care_reminder_sv_v2"
    const val CHANNEL_VIB_ONLY = "art_care_reminder_v_v2"
    const val CHANNEL_SOUND_ONLY = "art_care_reminder_s_v2"
    const val CHANNEL_QUIET = "art_care_reminder_q_v2"

    const val ACTION_CONFIRM_TAKEN = "com.example.action.CONFIRM_TAKEN"
    const val ACTION_SNOOZE = "com.example.action.SNOOZE"
    const val ACTION_REPOST = "com.example.action.REPOST_IF_UNCONFIRMED"
    const val EXTRA_IS_TEST = "extra_is_test"
    const val EXTRA_SNOOZED = "extra_snoozed"

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun canUseFullScreenIntent(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.canUseFullScreenIntent()
        } else {
            true
        }
    }

    fun channelIdFor(soundEnabled: Boolean, vibrationEnabled: Boolean): String = when {
        soundEnabled && vibrationEnabled -> CHANNEL_SOUND_VIB
        !soundEnabled && vibrationEnabled -> CHANNEL_VIB_ONLY
        soundEnabled && !vibrationEnabled -> CHANNEL_SOUND_ONLY
        else -> CHANNEL_QUIET
    }

    fun ensureChannels(context: Context, settings: UserSettings) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val strings = stringsFor(settings.language)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val configs = listOf(
            Triple(CHANNEL_SOUND_VIB, true, true),
            Triple(CHANNEL_VIB_ONLY, false, true),
            Triple(CHANNEL_SOUND_ONLY, true, false),
            Triple(CHANNEL_QUIET, false, false)
        )

        configs.forEach { (id, sound, vib) ->
            val channel = NotificationChannel(
                id,
                strings.notifChannelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = strings.notifChannelDesc
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
                enableVibration(vib)
                if (vib) {
                    vibrationPattern = longArrayOf(0, 650, 350, 650, 900)
                }
                if (sound) {
                    setSound(alarmUri, audioAttributes)
                } else {
                    setSound(null, null)
                }
                setBypassDnd(false)
                setShowBadge(true)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun buildAlertActivityIntent(
        context: Context,
        isTest: Boolean,
        fromSnooze: Boolean = false
    ): Intent {
        return Intent(context, ReminderAlertActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_IS_TEST, isTest)
            putExtra(EXTRA_SNOOZED, fromSnooze)
        }
    }

    fun showPersistentReminder(
        context: Context,
        settings: UserSettings,
        isTest: Boolean = false,
        isRepost: Boolean = false,
        isSnoozedBanner: Boolean = false,
        snoozeAllowed: Boolean = true
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context, settings)

        val strings = stringsFor(settings.language)
        val channelId = channelIdFor(settings.soundEnabled, vibrationEnabled = true)
        val formattedTime = DateKey.formatTime12(
            settings.reminderHour,
            settings.reminderMinute,
            settings.language
        )

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            100,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            104,
            buildAlertActivityIntent(context, isTest, fromSnooze = !snoozeAllowed),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Launch centered themed confirmation dialog instead of confirming immediately
        val confirmDialogIntent = Intent(context, ConfirmDoseActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_IS_TEST, isTest)
        }
        val confirmPendingIntent = PendingIntent.getActivity(
            context,
            101,
            confirmDialogIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, DoseActionReceiver::class.java).apply {
            action = ACTION_SNOOZE
            putExtra(EXTRA_IS_TEST, isTest)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            102,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val deleteIntent = Intent(context, DoseActionReceiver::class.java).apply {
            action = ACTION_REPOST
            putExtra(EXTRA_IS_TEST, isTest)
            putExtra(EXTRA_SNOOZED, !snoozeAllowed)
        }
        val deletePendingIntent = PendingIntent.getBroadcast(
            context,
            103,
            deleteIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val copy = confirmDoseStringsFor(settings.language)
        val bodyText = when {
            isSnoozedBanner -> strings.toastSnoozed
            !snoozeAllowed -> copy.notifSnoozeLockedBody
            else -> strings.notifBody
        }
        val showSnoozeButton = snoozeAllowed && !isSnoozedBanner
        val snoozeLabel = "${strings.notifActionSnooze} (${settings.snoozeMinutes.localizeDigits(settings.language)} ${strings.settingsMinutesUnit})"

        val compactViews = RemoteViews(context.packageName, R.layout.notification_reminder_compact).apply {
            setTextViewText(R.id.notif_title, strings.notifTitle)
            setTextViewText(R.id.notif_time_badge, formattedTime)
            setTextViewText(R.id.notif_body, bodyText)
        }

        val expandedViews = RemoteViews(context.packageName, R.layout.notification_reminder_expanded).apply {
            setTextViewText(R.id.notif_title, strings.notifTitle)
            setTextViewText(R.id.notif_time_badge, formattedTime)
            setTextViewText(R.id.notif_body, bodyText)
            setTextViewText(R.id.notif_btn_confirm, strings.notifActionTaken)
            setOnClickPendingIntent(R.id.notif_btn_confirm, confirmPendingIntent)
            if (showSnoozeButton) {
                setViewVisibility(R.id.notif_btn_snooze, View.VISIBLE)
                setTextViewText(R.id.notif_btn_snooze, snoozeLabel)
                setOnClickPendingIntent(R.id.notif_btn_snooze, snoozePendingIntent)
            } else {
                setViewVisibility(R.id.notif_btn_snooze, View.GONE)
            }
        }

        val largeIconBitmap = try {
            android.graphics.BitmapFactory.decodeResource(context.resources, R.drawable.img_launcher_emblem)
        } catch (_: Exception) {
            null
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_medication)
            .setLargeIcon(largeIconBitmap)
            .setColor(settings.themeMode.notifAccentArgb)
            .setContentTitle(strings.notifTitle)
            .setContentText(bodyText)
            .setCustomContentView(compactViews)
            .setCustomBigContentView(expandedViews)
            .setCustomHeadsUpContentView(expandedViews)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setOnlyAlertOnce(isRepost || isSnoozedBanner)
            .setSilent(isRepost || isSnoozedBanner)
            .setContentIntent(if (isSnoozedBanner) contentPendingIntent else fullScreenPendingIntent)
            .setDeleteIntent(deletePendingIntent)

        if (!isRepost && !isSnoozedBanner) {
            builder.setFullScreenIntent(fullScreenPendingIntent, true)
        }

        val notification = builder.build()

        // Ensure ongoing / no-clear flags (and FLAG_INSISTENT when actively alerting)
        notification.flags = notification.flags or
            NotificationCompat.FLAG_ONGOING_EVENT or
            NotificationCompat.FLAG_NO_CLEAR
        if (!isRepost && !isSnoozedBanner) {
            notification.flags = notification.flags or NotificationCompat.FLAG_INSISTENT
        }

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission revoked concurrently; gracefully ignore.
        }
    }

    fun cancelReminder(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }

    fun isReminderCurrentlyActive(context: Context): Boolean {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        return manager.activeNotifications.any { it.id == NOTIFICATION_ID }
    }
}
