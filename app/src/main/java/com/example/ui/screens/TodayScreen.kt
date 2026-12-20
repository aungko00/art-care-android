package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DateKey
import com.example.data.DoseStatus
import com.example.i18n.LocalAppStrings
import com.example.i18n.extraStringsFor
import com.example.i18n.localizeDigits
import com.example.ui.ArtCareUiState
import com.example.ui.components.DoseTimePickerDialog
import com.example.ui.components.hoverScaleAndCursor
import com.example.ui.components.rememberHoverPressState
import com.example.ui.theme.statusColors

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

    val greeting = when {
        state.currentHour < 12 -> strings.greetingMorning
        state.currentHour < 17 -> strings.greetingAfternoon
        else -> strings.greetingEvening
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Airy, borderless Dynamic Greeting & Active Status Pill
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = state.today.formatReadable(strings, language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (state.hasNotificationPermission && state.settings.isReminderEnabled) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = status.takenBg,
                            modifier = Modifier.testTag("alerts_active_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(status.takenFg)
                                )
                                Text(
                                    text = extras.alertsActiveLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = status.takenFg,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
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

            item { Spacer(modifier = Modifier.height(6.dp)) }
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

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("today_hero_card"),
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
        tonalElevation = 1.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            if (isTaken) status.takenBg.copy(alpha = 0.55f) else status.heroTintStart,
                            if (isTaken) MaterialTheme.colorScheme.surface else status.heroTintEnd
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Subtle pill chips row (borderless)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Medication,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "${state.settings.medicationLabel} · ${strings.onceDailyBadge}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isTaken) status.takenBg else status.pendingBg,
                        modifier = Modifier.testTag("today_status_badge")
                    ) {
                        Text(
                            text = if (isTaken) strings.statusTaken else strings.statusPending,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isTaken) status.takenFg else status.pendingFg,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Clean open typography for dose time (NO boxy card wrapping it!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onEditTime)
                        .padding(vertical = 4.dp)
                        .testTag("today_time_edit_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = strings.dailyDoseLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = extras.tapToChangeTime,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = extras.tapToChangeTime,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Sleek Full-Pill Action Button <-> Soft Confirmation Row
                AnimatedContent(
                    targetState = isTaken,
                    transitionSpec = {
                        (fadeIn() + scaleIn(initialScale = 0.95f)) togetherWith fadeOut()
                    },
                    label = "dose_action_transition"
                ) { taken ->
                    if (taken) {
                        val confirmedTime = state.todayRecord?.confirmedAtMillis?.let {
                            DateKey.formatMillisTime(it, language)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(50))
                                .background(status.takenBg)
                                .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = status.takenFg,
                                modifier = Modifier.size(26.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.doseConfirmedTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = status.takenFg,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (confirmedTime != null) {
                                        "${strings.confirmedAtLabel}: $confirmedTime"
                                    } else {
                                        strings.doseConfirmedSubtitle
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = status.takenFg.copy(alpha = 0.85f)
                                )
                            }
                            TextButton(
                                onClick = onUndoToday,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("undo_today_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Replay,
                                    contentDescription = null,
                                    tint = status.takenFg,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = strings.undoDoseButton,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = status.takenFg,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    } else {
                        val confirmHover = rememberHoverPressState(
                            baseElevation = 4.dp,
                            hoverElevation = 10.dp,
                            hoverScale = 1.015f,
                            pressScale = 0.96f
                        )
                        Button(
                            onClick = onConfirmTaken,
                            interactionSource = confirmHover.interactionSource,
                            shape = RoundedCornerShape(50),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = confirmHover.elevation,
                                pressedElevation = 1.dp,
                                hoveredElevation = 10.dp
                            ),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .hoverScaleAndCursor(confirmHover)
                                .testTag("confirm_dose_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = strings.confirmDoseButton,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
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
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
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
                    maxLines = 1,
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
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    shape = RoundedCornerShape(50),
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
                        DoseStatus.TAKEN -> status.takenBg
                        DoseStatus.MISSED -> status.missedBg
                        null -> if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    }
                    val fgColor = when (record?.parsedStatus) {
                        DoseStatus.TAKEN -> status.takenFg
                        DoseStatus.MISSED -> status.missedFg
                        null -> if (isToday) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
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
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag(testTag)
            ) {
                Text(text = buttonText, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
