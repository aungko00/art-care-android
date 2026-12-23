package com.example.reminder

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.example.ArtCareApplication
import com.example.data.DateKey
import com.example.data.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.ui.components.ConfirmDoseDialogCard
import com.example.ui.theme.ArtCareTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Lightweight translucent Activity launched from the Notification Bar "Confirm Dose Taken"
 * action so the centered themed confirmation dialog appears over whatever screen the user is on.
 *
 * The reminder alert & notification remain active until the user explicitly taps "Yes, Taken".
 */
class ConfirmDoseActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        configureDisplayFlags()
        super.onCreate(savedInstanceState)

        val isTest = intent.getBooleanExtra(NotificationHelper.EXTRA_IS_TEST, false)
        val app = application as ArtCareApplication

        setContent {
            var settingsState by remember { mutableStateOf<UserSettings?>(null) }

            LaunchedEffect(Unit) {
                settingsState = app.settingsRepository.getCurrentSettings()
            }

            val settings = settingsState ?: return@setContent
            val strings = remember(settings.language) { stringsFor(settings.language) }

            ArtCareTheme(
                themeMode = settings.themeMode,
                isMyanmar = settings.language == AppLanguage.MYANMAR,
                language = settings.language
            ) {
                CompositionLocalProvider(LocalAppStrings provides strings) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { finish() }
                            )
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ConfirmDoseDialogCard(
                            language = settings.language,
                            onConfirmYes = { handleConfirmYes(app, settings, isTest) },
                            onDismissNo = { finish() },
                            modifier = Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { /* Keep tap inside card from dismissing */ }
                            )
                        )
                    }
                }
            }
        }
    }

    private fun configureDisplayFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            keyguardManager?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
    }

    private fun handleConfirmYes(
        app: ArtCareApplication,
        settings: UserSettings,
        isTest: Boolean
    ) {
        ReminderAlertController.stopAlert(this)
        NotificationHelper.cancelReminder(this)
        if (isTest) {
            finish()
            return
        }
        lifecycleScope.launch(Dispatchers.IO) {
            val todayKey = DateKey.today().key
            app.doseRepository.markTaken(
                dateKey = todayKey,
                scheduledHour = settings.reminderHour,
                scheduledMinute = settings.reminderMinute,
                confirmedAtMillis = System.currentTimeMillis()
            )
            app.settingsRepository.setSnoozeUsedDate("")
            AlarmScheduler.cancelSnooze(this@ConfirmDoseActivity)
            if (settings.isReminderEnabled) {
                AlarmScheduler.scheduleDailyReminder(
                    this@ConfirmDoseActivity,
                    settings.reminderHour,
                    settings.reminderMinute,
                    forceTomorrow = true
                )
            }
            val savedMsg = stringsFor(settings.language).toastDoseSaved
            withContext(Dispatchers.Main) {
                Toast.makeText(this@ConfirmDoseActivity, savedMsg, Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
