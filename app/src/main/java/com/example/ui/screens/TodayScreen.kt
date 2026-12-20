package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DateKey
import com.example.data.DoseStatus
import com.example.i18n.LocalAppStrings
import com.example.i18n.extraStringsFor
import com.example.i18n.localizeDigits
import com.example.ui.ArtCareUiState
import com.example.ui.components.DoseTimePickerDialog
import com.example.ui.components.animatedBorder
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
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Dynamic Greeting, Date & Compact Active Status Indicator
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = greeting,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = state.today.formatReadable(strings, language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Compact active status pill when permissions are granted
                        if (state.hasNotificationPermission && state.settings.isReminderEnabled) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = status.takenBg,
                                border = BorderStroke(1.dp, status.takenBorder),
                                modifier = Modifier.testTag("alerts_active_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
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
            }

            // Notification permission helper card (hidden once granted)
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

            // Exact alarm permission helper card (Android 12+)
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

            // Paused reminder banner
            if (!state.settings.isReminderEnabled) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = status.pendingBg,
                        border = BorderStroke(1.dp, status.pendingBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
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

            // Hero Dose Card with directly clickable Dose Time picker
            item {
                HeroDoseCard(
                    state = state,
                    onEditTime = { showTimePicker = true },
                    onConfirmTaken = onConfirmTaken,
                    onUndoToday = onUndoToday
                )
            }

            // Persistent reminder status callout
            if (!state.isTodayTaken && state.settings.isReminderEnabled) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.pendingBannerTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = strings.pendingBannerBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Quick Adherence Stats Row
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

            // 7-day quick strip card
            item {
                SevenDayStripCard(
                    state = state,
                    onDayTap = onDayTap,
                    onOpenCalendar = onOpenCalendar
                )
            }

            item { Spacer(modifier = Modifier.height(4.dp)) }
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
    val timeHover = rememberHoverPressState(
        baseElevation = 0.dp,
        hoverElevation = 3.dp,
        hoverScale = 1.02f,
        pressScale = 0.97f
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("today_hero_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (isTaken) status.takenBorder else MaterialTheme.colorScheme.outlineVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle architectural backdrop
            Image(
                painter = painterResource(id = R.drawable.img_calm_hero),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(if (isTaken) 0.55f else 0.85f)
            )
            // Soft overlay keeping crisp text contrast in both light & dark modes
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top chips row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Medication,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${state.settings.medicationLabel} · ${strings.onceDailyBadge}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isTaken) status.takenBg else status.pendingBg,
                        border = BorderStroke(
                            1.dp,
                            if (isTaken) status.takenBorder else status.pendingBorder
                        ),
                        modifier = Modifier.testTag("today_status_badge")
                    ) {
                        Text(
                            text = if (isTaken) strings.statusTaken else strings.statusPending,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isTaken) status.takenFg else status.pendingFg,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Tappable Time & Title (opens DoseTimePickerDialog right from Today!)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = strings.dailyDoseLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (timeHover.isHovered) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
                        },
                        border = timeHover.animatedBorder(),
                        modifier = Modifier
                            .hoverScaleAndCursor(timeHover)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(
                                interactionSource = timeHover.interactionSource,
                                indication = androidx.compose.material3.ripple(),
                                onClick = onEditTime
                            )
                            .testTag("today_time_edit_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = formattedTime,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = extras.tapToChangeTime,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = extras.tapToChangeTime,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Animated Primary Confirm Action <-> Taken Confirmation
                AnimatedContent(
                    targetState = isTaken,
                    transitionSpec = {
                        (fadeIn() + scaleIn(initialScale = 0.94f)) togetherWith fadeOut()
                    },
                    label = "dose_action_transition"
                ) { taken ->
                    if (taken) {
                        val confirmedTime = state.todayRecord?.confirmedAtMillis?.let {
                            DateKey.formatMillisTime(it, language)
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = status.takenBg.copy(alpha = 0.94f),
                            border = BorderStroke(1.dp, status.takenBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = status.takenFg,
                                        modifier = Modifier.size(28.dp)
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
                                                "${strings.confirmedAtLabel}: $confirmedTime · ${strings.doseConfirmedSubtitle}"
                                            } else {
                                                strings.doseConfirmedSubtitle
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = status.takenFg.copy(alpha = 0.88f)
                                        )
                                    }
                                }

                                val undoHover = rememberHoverPressState(
                                    hoverScale = 1.03f,
                                    baseBorderColor = Color.Transparent,
                                    hoverBorderColor = Color.Transparent
                                )
                                TextButton(
                                    onClick = onUndoToday,
                                    interactionSource = undoHover.interactionSource,
                                    modifier = Modifier
                                        .hoverScaleAndCursor(undoHover)
                                        .heightIn(min = 48.dp)
                                        .testTag("undo_today_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Replay,
                                        contentDescription = null,
                                        tint = status.takenFg,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.undoDoseButton,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = status.takenFg
                                    )
                                }
                            }
                        }
                    } else {
                        val confirmHover = rememberHoverPressState(
                            baseElevation = 3.dp,
                            hoverElevation = 10.dp,
                            hoverScale = 1.02f,
                            pressScale = 0.96f
                        )
                        Button(
                            onClick = onConfirmTaken,
                            interactionSource = confirmHover.interactionSource,
                            shape = RoundedCornerShape(20.dp),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = confirmHover.elevation,
                                pressedElevation = 1.dp,
                                hoveredElevation = 10.dp
                            ),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (confirmHover.isHovered) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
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
    val hoverState = rememberHoverPressState(
        baseElevation = 0.dp,
        hoverElevation = 4.dp,
        hoverScale = 1.015f
    )
    Surface(
        modifier = modifier.hoverScaleAndCursor(hoverState),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = hoverState.animatedBorder(),
        shadowElevation = hoverState.elevation
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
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
                    style = MaterialTheme.typography.bodySmall,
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
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.last7DaysTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(
                    onClick = onOpenCalendar,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("open_calendar_link")
                ) {
                    Text(
                        text = strings.viewCalendarLink,
                        style = MaterialTheme.typography.labelLarge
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
                    val hover = rememberHoverPressState(
                        hoverScale = 1.07f,
                        pressScale = 0.92f
                    )
                    val bgColor = when (record?.parsedStatus) {
                        DoseStatus.TAKEN -> status.takenBg
                        DoseStatus.MISSED -> status.missedBg
                        null -> if (isToday) status.pendingBg else MaterialTheme.colorScheme.surfaceVariant
                    }
                    val fgColor = when (record?.parsedStatus) {
                        DoseStatus.TAKEN -> status.takenFg
                        DoseStatus.MISSED -> status.missedFg
                        null -> if (isToday) status.pendingFg else MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    val border = when {
                        isToday && record == null -> BorderStroke(1.5.dp, status.pendingBorder)
                        record?.parsedStatus == DoseStatus.TAKEN -> BorderStroke(1.dp, status.takenBorder)
                        record?.parsedStatus == DoseStatus.MISSED -> BorderStroke(1.dp, status.missedBorder)
                        else -> BorderStroke(1.dp, Color.Transparent)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .hoverScaleAndCursor(hover)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(
                                interactionSource = hover.interactionSource,
                                indication = androidx.compose.material3.ripple(),
                                onClick = { onDayTap(day) }
                            )
                            .padding(vertical = 6.dp)
                            .testTag("strip_day_${day.key}")
                    ) {
                        Text(
                            text = strings.weekdayShort.getOrElse(day.dayOfWeekIndex()) { "" },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )
                        Surface(
                            modifier = Modifier.size(38.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = bgColor,
                            border = border
                        ) {
                            Box(contentAlignment = Alignment.Center) {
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
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp)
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
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag(testTag)
            ) {
                Text(text = buttonText, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
