package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DateKey
import com.example.data.DoseStatus
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.extraStringsFor
import com.example.i18n.localizeDigits
import com.example.ui.ArtCareUiState
import com.example.ui.components.ArtPrimaryButton
import com.example.ui.components.DoseTimePickerDialog
import com.example.ui.theme.statusColors
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale

@Composable
fun TodayScreen(
    state: ArtCareUiState,
    onConfirmTaken: () -> Unit,
    onUndoToday: () -> Unit,
    onUpdateTime: (Int, Int) -> Unit,
    onDayTap: (DateKey) -> Unit,
    onOpenCalendar: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val language = state.settings.language
    val extras = remember(language) { extraStringsFor(language) }
    val status = MaterialTheme.statusColors
    var showTimePicker by remember { mutableStateOf(false) }

    val greeting = when (state.currentHour) {
        in 5..11 -> strings.greetingMorning
        in 12..15 -> strings.greetingAfternoon
        in 16..18 -> strings.greetingEvening
        else -> strings.greetingNight
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Compact Greeting + Pulsing Readiness Status Banner
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = state.today.formatReadable(strings, language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    if (state.hasNotificationPermission && state.settings.isReminderEnabled) {
                        val pulseTransition = rememberInfiniteTransition(label = "readiness_pulse")
                        val pulseAlpha by pulseTransition.animateFloat(
                            initialValue = 1f,
                            targetValue = 0.28f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "readiness_alpha"
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = status.takenBg,
                            border = BorderStroke(1.dp, status.takenBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("alerts_active_pill")
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                                    .alpha(pulseAlpha),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(status.takenFg)
                                )
                                Text(
                                    text = extras.alertsActiveLabel,
                                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
                                    color = status.takenFg,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Notification permission helper (hidden once granted)
            item {
                AnimatedVisibility(visible = !state.hasNotificationPermission) {
                    PermissionBannerCard(
                        icon = Icons.Rounded.NotificationsActive,
                        title = strings.permissionTitle,
                        body = strings.permissionBody,
                        buttonText = strings.permissionAllowButton,
                        onAction = onRequestNotificationPermission,
                        testTag = "allow_notification_button"
                    )
                }
            }

            // Exact alarm permission helper (Android 12+)
            item {
                AnimatedVisibility(visible = state.hasNotificationPermission && !state.canScheduleExactAlarms && state.settings.isReminderEnabled) {
                    PermissionBannerCard(
                        icon = Icons.Rounded.Alarm,
                        title = strings.exactAlarmTitle,
                        body = strings.exactAlarmBody,
                        buttonText = strings.exactAlarmAllowButton,
                        onAction = onOpenExactAlarmSettings,
                        testTag = "allow_exact_alarm_button"
                    )
                }
            }

            // Paused reminder subtle pill
            if (!state.settings.isReminderEnabled) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = status.pendingBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsOff,
                                contentDescription = null,
                                tint = status.pendingFg,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = strings.reminderOffBanner,
                                style = MaterialTheme.typography.bodyMedium,
                                color = status.pendingFg,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Borderless Soft-Gradient Hero Dose Card (no boxy text frames!)
            item {
                HeroDoseCard(
                    state = state,
                    onEditTime = { showTimePicker = true },
                    onConfirmTaken = onConfirmTaken,
                    onUndoToday = onUndoToday
                )
            }

            // Soft borderless side-by-side stat pills
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatTileCard(
                        icon = Icons.Rounded.LocalFireDepartment,
                        label = strings.statStreak,
                        value = "${state.currentStreak.localizeDigits(language)} ${strings.statDaysUnit}",
                        accentColor = status.pendingFg,
                        accentBg = status.pendingBg,
                        modifier = Modifier.weight(1f)
                    )
                    StatTileCard(
                        icon = Icons.Rounded.Verified,
                        label = strings.statAdherence30,
                        value = state.adherence30Days?.let { "${it.localizeDigits(language)}%" } ?: "—",
                        accentColor = status.takenFg,
                        accentBg = status.takenBg,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Soft circular 7-day adherence strip
            item {
                SevenDayStripCard(
                    state = state,
                    onDayTap = onDayTap,
                    onOpenCalendar = onOpenCalendar
                )
            }
        }
    }

    if (showTimePicker) {
        DoseTimePickerDialog(
            initialHour = state.settings.reminderHour,
            initialMinute = state.settings.reminderMinute,
            language = language,
            onConfirm = { h, m ->
                onUpdateTime(h, m)
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false }
        )
    }
}

@Composable
private fun HeroDoseCard(
    state: ArtCareUiState,
    onEditTime: () -> Unit,
    onConfirmTaken: () -> Unit,
    onUndoToday: () -> Unit
) {
    val strings = LocalAppStrings.current
    val language = state.settings.language
    val extras = remember(language) { extraStringsFor(language) }
    val status = MaterialTheme.statusColors
    val isTaken = state.isTodayTaken
    val formattedTime = DateKey.formatTime12(
        state.settings.reminderHour,
        state.settings.reminderMinute,
        language
    )

    // Live per-second countdown synced to the next scheduled dose time
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(state.settings.reminderHour, state.settings.reminderMinute, isTaken) {
        while (true) {
            val current = System.currentTimeMillis()
            nowMillis = current
            val sleepMs = 1000L - (current % 1000L)
            delay(sleepMs.coerceIn(100L, 1000L))
        }
    }
    val countdownText = remember(
        nowMillis,
        state.settings.reminderHour,
        state.settings.reminderMinute,
        isTaken,
        language
    ) {
        formatLiveCountdown(
            nowMillis = nowMillis,
            targetHour = state.settings.reminderHour,
            targetMinute = state.settings.reminderMinute,
            isTodayTaken = isTaken,
            language = language
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("today_hero_card"),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isTaken) {
                status.takenBorder.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        shadowElevation = 2.dp,
        tonalElevation = 1.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            status.heroTintStart,
                            status.heroTintEnd
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Compact balanced header row (no dead gap above the time!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isTaken) status.takenFg.copy(alpha = 0.16f)
                                    else MaterialTheme.colorScheme.primaryContainer
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Medication,
                                contentDescription = null,
                                tint = if (isTaken) status.takenFg else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = strings.scheduledAtPrefix,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    val onTakenSolid = if (status.takenFg.luminance() > 0.45f) Color(0xFF062619) else Color.White
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isTaken) status.takenFg else status.pendingBg,
                        modifier = Modifier.testTag("today_status_badge")
                    ) {
                        Text(
                            text = if (isTaken) strings.statusTaken else strings.statusPending,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isTaken) onTakenSolid else status.pendingFg,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                // Theme-harmonized dose-time panel with full live countdown right beneath the time
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onEditTime)
                        .testTag("today_time_edit_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Alarm,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = formattedTime,
                                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 27.sp),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (state.settings.isReminderEnabled) {
                                val countdownBg = if (isTaken) {
                                    status.takenBg
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                                }
                                val countdownFg = if (isTaken) {
                                    status.takenFg
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = countdownBg,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isTaken) {
                                            status.takenBorder.copy(alpha = 0.45f)
                                        } else {
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                        }
                                    ),
                                    modifier = Modifier.testTag("today_live_countdown")
                                ) {
                                    Text(
                                        text = countdownText,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontSize = 13.5.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = countdownFg,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier.size(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = extras.tapToChangeTime,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Action Area: Confirm Button <-> Stacked Full-Width Confirmed Card
                AnimatedContent(
                    targetState = isTaken,
                    transitionSpec = {
                        (fadeIn() + scaleIn(initialScale = 0.96f)) togetherWith fadeOut()
                    },
                    label = "dose_action_transition"
                ) { taken ->
                    if (taken) {
                        val confirmedTime = state.todayRecord?.confirmedAtMillis?.let {
                            DateKey.formatMillisTime(it, language)
                        }
                        val onTakenSolid = if (status.takenFg.luminance() > 0.45f) Color(0xFF062619) else Color.White
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = status.takenBg,
                            border = BorderStroke(1.2.dp, status.takenBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(status.takenFg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = onTakenSolid,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = strings.doseConfirmedTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = status.takenFg,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2
                                        )
                                        Text(
                                            text = if (confirmedTime != null) {
                                                "${strings.confirmedAtLabel}: $confirmedTime"
                                            } else {
                                                strings.doseConfirmedSubtitle
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, status.takenBorder.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable(onClick = onUndoToday)
                                        .heightIn(min = 48.dp)
                                        .testTag("undo_today_button")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Replay,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = strings.undoDoseButton,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        ArtPrimaryButton(
                            text = strings.confirmDoseButton,
                            icon = Icons.Rounded.CheckCircle,
                            onClick = onConfirmTaken,
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            testTag = "confirm_dose_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTileCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    accentColor: Color,
    accentBg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accentBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SevenDayStripCard(
    state: ArtCareUiState,
    onDayTap: (DateKey) -> Unit,
    onOpenCalendar: () -> Unit
) {
    val strings = LocalAppStrings.current
    val language = state.settings.language
    val status = MaterialTheme.statusColors

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.last7DaysTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(
                    onClick = onOpenCalendar,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("open_calendar_link")
                ) {
                    Text(
                        text = strings.viewCalendarLink,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                state.last7Days.forEach { day ->
                    val record = state.recordsByDate[day.key]
                    val isToday = day == state.today
                    val bgColor = when (record?.parsedStatus) {
                        DoseStatus.TAKEN -> status.takenFg
                        DoseStatus.MISSED -> status.missedFg
                        null -> if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                    }
                    val onTakenSolid = if (status.takenFg.luminance() > 0.45f) Color(0xFF062619) else Color.White
                    val onMissedSolid = if (status.missedFg.luminance() > 0.45f) Color(0xFF330A13) else Color.White
                    val fgColor = when (record?.parsedStatus) {
                        DoseStatus.TAKEN -> onTakenSolid
                        DoseStatus.MISSED -> onMissedSolid
                        null -> if (isToday) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onDayTap(day) }
                            .padding(vertical = 4.dp)
                            .testTag("strip_day_${day.key}")
                    ) {
                        Text(
                            text = strings.weekdayShort.getOrElse(day.dayOfWeekIndex()) { "" },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(bgColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day.day.localizeDigits(language),
                                style = MaterialTheme.typography.labelLarge,
                                color = fgColor,
                                fontWeight = if (isToday || record != null) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionBannerCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String,
    buttonText: String,
    onAction: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            ArtPrimaryButton(
                text = buttonText,
                fullWidth = false,
                onClick = onAction,
                testTag = testTag
            )
        }
    }
}

private fun formatLiveCountdown(
    nowMillis: Long,
    targetHour: Int,
    targetMinute: Int,
    isTodayTaken: Boolean,
    language: AppLanguage
): String {
    val target = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, targetHour)
        set(Calendar.MINUTE, targetMinute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (isTodayTaken || timeInMillis <= nowMillis) {
            add(Calendar.DAY_OF_YEAR, 1)
        }
    }
    val remainingSec = ((target.timeInMillis - nowMillis) / 1000L).coerceAtLeast(0L)
    val hours = (remainingSec / 3600L).toInt()
    val minutes = ((remainingSec % 3600L) / 60L).toInt()
    val seconds = (remainingSec % 60L).toInt()

    val hStr = hours.localizeDigits(language)
    val mStr = String.format(Locale.US, "%02d", minutes).localizeDigits(language)
    val sStr = String.format(Locale.US, "%02d", seconds).localizeDigits(language)

    return when (language) {
        AppLanguage.MYANMAR -> "$hStr နာရီ $mStr မိနစ် $sStr စက္ကန့်"
        AppLanguage.THAI -> "$hStr ชั่วโมง $mStr นาที $sStr วินาที"
        AppLanguage.CHINESE -> "$hStr 小时 $mStr 分钟 $sStr 秒"
        AppLanguage.JAPANESE -> "$hStr 時間 $mStr 分 $sStr 秒"
        AppLanguage.KOREAN -> "$hStr 시간 $mStr 분 $sStr 초"
        AppLanguage.HINDI -> "$hStr घंटे $mStr मिनट $sStr सेकंड"
        AppLanguage.FRENCH -> "$hStr h $mStr min $sStr s"
        AppLanguage.SPANISH -> "$hStr h $mStr min $sStr s"
        AppLanguage.MALAY -> "$hStr jam $mStr min $sStr saat"
        else -> "$hStr hr $mStr min $sStr sec"
    }
}

