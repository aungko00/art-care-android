package com.example.reminder

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.ArtCareApplication
import com.example.data.DateKey
import com.example.data.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.localizeDigits
import com.example.i18n.stringsFor
import com.example.ui.components.ArtPrimaryButton
import com.example.ui.components.ArtSecondaryButton
import com.example.ui.components.ConfirmDoseDialog
import com.example.ui.components.confirmDoseStringsFor
import com.example.ui.theme.ArtCareTheme
import com.example.ui.theme.statusColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Full-screen persistent medication reminder alert shown over the lock screen / phone screen
 * until the user explicitly taps Confirm Taken or Snooze.
 */
class ReminderAlertActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        configureLockScreenDisplay()
        super.onCreate(savedInstanceState)

        val isTest = intent.getBooleanExtra(NotificationHelper.EXTRA_IS_TEST, false)
        val fromSnooze = intent.getBooleanExtra(NotificationHelper.EXTRA_SNOOZED, false)
        val app = application as ArtCareApplication

        setContent {
            var settingsState by remember { mutableStateOf<UserSettings?>(null) }
            var showConfirmDialog by remember { mutableStateOf(false) }
            val alertActive by ReminderAlertController.isAlertActive.collectAsStateWithLifecycle()

            LaunchedEffect(Unit) {
                settingsState = app.settingsRepository.getCurrentSettings()
            }

            // Close automatically if dismissed from the notification shade
            LaunchedEffect(alertActive) {
                if (settingsState != null && !alertActive) {
                    finish()
                }
            }

            // Block accidental back press so user must respond explicitly
            BackHandler(enabled = true) { /* Deliberate response required */ }

            val settings = settingsState ?: return@setContent
            val strings = remember(settings.language) { stringsFor(settings.language) }
            val snoozeAllowed = isTest || (!fromSnooze && settings.snoozeUsedDate != DateKey.today().key)

            ArtCareTheme(
                themeMode = settings.themeMode,
                isMyanmar = settings.language == AppLanguage.MYANMAR,
                language = settings.language
            ) {
                CompositionLocalProvider(LocalAppStrings provides strings) {
                    ReminderAlertContent(
                        settings = settings,
                        snoozeAllowed = snoozeAllowed,
                        onConfirmTaken = { showConfirmDialog = true },
                        onSnooze = { handleSnooze(app, settings, isTest) }
                    )

                    if (showConfirmDialog) {
                        ConfirmDoseDialog(
                            language = settings.language,
                            onConfirmYes = {
                                showConfirmDialog = false
                                handleConfirmTaken(app, settings, isTest)
                            },
                            onDismissNo = { showConfirmDialog = false }
                        )
                    }
                }
            }
        }
    }

    private fun configureLockScreenDisplay() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            keyguardManager?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun handleConfirmTaken(app: ArtCareApplication, settings: UserSettings, isTest: Boolean) {
        ReminderAlertController.stopAlert(this)
        NotificationHelper.cancelReminder(this)
        if (isTest) {
            finish()
            return
        }
        lifecycleScope.launch(Dispatchers.IO) {
            app.doseRepository.markTaken(
                dateKey = DateKey.today().key,
                scheduledHour = settings.reminderHour,
                scheduledMinute = settings.reminderMinute,
                confirmedAtMillis = System.currentTimeMillis()
            )
            app.settingsRepository.setSnoozeUsedDate("")
            AlarmScheduler.cancelSnooze(this@ReminderAlertActivity)
            if (settings.isReminderEnabled) {
                AlarmScheduler.scheduleDailyReminder(
                    this@ReminderAlertActivity,
                    settings.reminderHour,
                    settings.reminderMinute,
                    forceTomorrow = true
                )
            }
            finish()
        }
    }

    private fun handleSnooze(app: ArtCareApplication, settings: UserSettings, isTest: Boolean) {
        if (isTest) {
            ReminderAlertController.stopAlert(this)
            NotificationHelper.cancelReminder(this)
            finish()
            return
        }
        lifecycleScope.launch(Dispatchers.IO) {
            val todayKey = DateKey.today().key
            val current = app.settingsRepository.getCurrentSettings()
            if (current.snoozeUsedDate == todayKey) {
                // Already used once today: refuse snooze and keep alert ringing persistently
                NotificationHelper.showPersistentReminder(
                    context = this@ReminderAlertActivity,
                    settings = current,
                    isTest = false,
                    isRepost = false,
                    snoozeAllowed = false
                )
                return@launch
            }
            ReminderAlertController.stopAlert(this@ReminderAlertActivity)
            app.settingsRepository.setSnoozeUsedDate(todayKey)
            AlarmScheduler.scheduleSnooze(this@ReminderAlertActivity, current.snoozeMinutes)
            NotificationHelper.showPersistentReminder(
                context = this@ReminderAlertActivity,
                settings = current,
                isTest = false,
                isRepost = true,
                isSnoozedBanner = true,
                snoozeAllowed = false
            )
            finish()
        }
    }
}

@Composable
private fun ReminderAlertContent(
    settings: UserSettings,
    snoozeAllowed: Boolean,
    onConfirmTaken: () -> Unit,
    onSnooze: () -> Unit
) {
    val strings = LocalAppStrings.current
    val status = MaterialTheme.statusColors
    val language = settings.language
    val confirmCopy = remember(language) { confirmDoseStringsFor(language) }
    val formattedTime = DateKey.formatTime12(settings.reminderHour, settings.reminderMinute, language)
    val onTakenSolid = if (status.takenFg.luminance() > 0.45f) Color(0xFF062619) else Color.White

    val infiniteTransition = rememberInfiniteTransition(label = "alert_pulse")
    val ringScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // App badge
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = strings.appTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                // Pulsing medication emblem
                Box(
                    modifier = Modifier.size(112.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(104.dp)
                            .scale(ringScale)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                    )
                    Box(
                        modifier = Modifier
                            .size(74.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Medication,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }

                // Big readable time chip
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 38.sp),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                // Clear reminder title & body
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = strings.notifTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = strings.notifBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Prominent action buttons matching Floating Pill nav bar (22.dp corners)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ArtPrimaryButton(
                        text = strings.notifActionTaken,
                        icon = Icons.Rounded.CheckCircle,
                        containerColor = status.takenFg,
                        contentColor = onTakenSolid,
                        onClick = onConfirmTaken,
                        testTag = "alert_confirm_taken_button"
                    )
                    if (snoozeAllowed) {
                        ArtSecondaryButton(
                            text = "${strings.notifActionSnooze} (${settings.snoozeMinutes.localizeDigits(language)} ${strings.settingsMinutesUnit})",
                            icon = Icons.Rounded.Snooze,
                            onClick = onSnooze,
                            testTag = "alert_snooze_button"
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = status.pendingBg,
                            border = BorderStroke(1.dp, status.pendingBorder.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("alert_snooze_locked_note")
                        ) {
                            Text(
                                text = confirmCopy.snoozeExhaustedNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = status.pendingFg,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
