package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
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
import com.example.ui.components.ConfirmDoseDialog
import com.example.ui.components.DoseTimePickerDialog
import com.example.ui.components.Soft3DPillSurface
import com.example.ui.components.isArtDarkTheme
import com.example.ui.theme.ArtCareLineHeightStyle
import com.example.ui.theme.ArtCarePlatformTextStyle
import com.example.ui.theme.LocalLanguageFontScale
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
    var showConfirmDialog by remember { mutableStateOf(false) }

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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Compact Greeting + Pulsing Readiness Status Banner
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(26.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            AutoFitSingleLineText(
                                text = greeting,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold,
                                maxFontSize = 20.sp,
                                minFontSize = 14.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(18.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            AutoFitSingleLineText(
                                text = state.today.formatReadable(strings, language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium,
                                maxFontSize = 12.sp,
                                minFontSize = 9.sp
                            )
                        }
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
                            shape = RoundedCornerShape(22.dp),
                            color = status.takenBg,
                            border = BorderStroke(1.dp, status.takenBorder),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(32.dp)
                                .testTag("alerts_active_pill")
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 12.dp)
                                    .alpha(pulseAlpha),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(status.takenFg)
                                )
                                AutoFitSingleLineText(
                                    text = extras.alertsActiveLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = status.takenFg,
                                    fontWeight = FontWeight.Bold,
                                    maxFontSize = 13.sp,
                                    minFontSize = 9.sp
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
                        shape = RoundedCornerShape(28.dp),
                        color = status.pendingBg,
                        border = BorderStroke(1.dp, status.pendingBorder.copy(alpha = 0.7f)),
                        shadowElevation = 6.dp,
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

            // Version 1.0.18 Two-Column Hero Dose Card with Solid Royal Indigo / Deep Emerald Clock Ring
            item {
                HeroDoseCard(
                    state = state,
                    onEditTime = { showTimePicker = true },
                    onConfirmTaken = { showConfirmDialog = true },
                    onUndoToday = onUndoToday
                )
            }

            // Uniform equal-height side-by-side stat pills across all 10 languages
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTileCard(
                        icon = Icons.Rounded.LocalFireDepartment,
                        label = strings.statStreak,
                        value = "${state.currentStreak.localizeDigits(language)} ${strings.statDaysUnit}",
                        accentColor = status.pendingFg,
                        accentBg = status.pendingBg,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    StatTileCard(
                        icon = Icons.Rounded.Verified,
                        label = strings.statAdherence30,
                        value = state.adherence30Days?.let { "${it.localizeDigits(language)}%" } ?: "—",
                        accentColor = status.takenFg,
                        accentBg = status.takenBg,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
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

    if (showConfirmDialog) {
        ConfirmDoseDialog(
            language = language,
            onConfirmYes = {
                showConfirmDialog = false
                onConfirmTaken()
            },
            onDismissNo = { showConfirmDialog = false }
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
    val countdownInfo = remember(
        nowMillis,
        state.settings.reminderHour,
        state.settings.reminderMinute,
        isTaken,
        language
    ) {
        computeCountdownInfo(
            nowMillis = nowMillis,
            targetHour = state.settings.reminderHour,
            targetMinute = state.settings.reminderMinute,
            isTodayTaken = isTaken,
            language = language
        )
    }

    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.4f
    val accentDeep = if (isTaken) status.heroDeepTaken else status.heroDeepPending
    val cardBg = if (isTaken) {
        if (isDarkTheme) status.takenBg.copy(alpha = 0.75f) else status.takenBg.copy(alpha = 0.42f)
    } else {
        status.heroCardBgPending
    }

    val dialNumeric = remember(state.settings.reminderHour, state.settings.reminderMinute, language) {
        val h12 = when {
            state.settings.reminderHour == 0 -> 12
            state.settings.reminderHour > 12 -> state.settings.reminderHour - 12
            else -> state.settings.reminderHour
        }
        String.format(Locale.US, "%d:%02d", h12, state.settings.reminderMinute).localizeDigits(language)
    }
    val dialPeriod = remember(state.settings.reminderHour, language, extras) {
        if (language == AppLanguage.MYANMAR) {
            when (state.settings.reminderHour) {
                in 5..11 -> "မနက်"
                in 12..15 -> "နေ့လယ်"
                in 16..18 -> "ညနေ"
                else -> "ည"
            }
        } else {
            if (state.settings.reminderHour < 12) extras.am else extras.pm
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("today_hero_card"),
        shape = RoundedCornerShape(28.dp),
        color = cardBg,
        border = BorderStroke(width = 1.6.dp, color = accentDeep),
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header row: Scheduled icon + label on left, status badge on right (fixed 28.dp height)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(accentDeep.copy(alpha = if (isDarkTheme) 0.38f else 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Medication,
                            contentDescription = null,
                            tint = if (isDarkTheme) Color.White else accentDeep,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    AutoFitSingleLineText(
                        text = strings.scheduledAtPrefix,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        maxFontSize = 14.sp,
                        minFontSize = 9.5.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isTaken) status.heroDeepTaken else status.pendingBg,
                    border = if (isTaken) null else BorderStroke(1.dp, status.pendingBorder.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .height(26.dp)
                        .testTag("today_status_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (isTaken) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(status.pendingFg)
                            )
                        }
                        Text(
                            text = if (isTaken) strings.statusTaken else strings.statusPending,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isTaken) Color.White else status.pendingFg,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Main two-column layout: Left circular time + solid progress ring, Right info + button stack
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DoseClockRing(
                    timeNumeric = dialNumeric,
                    timePeriod = dialPeriod,
                    isTaken = isTaken,
                    progressFraction = if (isTaken) 1f else countdownInfo.progressFraction,
                    ringColor = if (isTaken) status.heroDeepTaken else status.heroRingStart,
                    dialColor = if (isTaken) status.heroDeepTaken else status.heroRingStart,
                    trackColor = if (isTaken) {
                        if (isDarkTheme) Color(0xFF174E3B) else Color(0xFFBCEAD8)
                    } else {
                        status.heroTrackPending
                    },
                    gapColor = cardBg,
                    editBadgeBg = when {
                        isTaken -> status.heroDeepTaken
                        isDarkTheme -> Color(0xFFE2E7EF)
                        else -> status.heroRingStart
                    },
                    editBadgeIconTint = when {
                        isTaken -> Color.White
                        isDarkTheme -> Color(0xFF181B20)
                        else -> Color.White
                    },
                    editContentDescription = extras.tapToChangeTime,
                    onEditClick = onEditTime
                )

                AnimatedContent(
                    targetState = isTaken,
                    transitionSpec = {
                        (fadeIn() + scaleIn(initialScale = 0.96f)) togetherWith fadeOut()
                    },
                    modifier = Modifier.weight(1f),
                    label = "hero_right_column_transition"
                ) { taken ->
                    if (taken) {
                        val confirmedTime = state.todayRecord?.confirmedAtMillis?.let {
                            DateKey.formatMillisTime(it, language)
                        }
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            // Deep Emerald confirmation card (fixed 72.dp height matching Pending box)
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = status.heroDeepTaken,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(72.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        AutoFitSingleLineText(
                                            text = strings.doseConfirmedTitle,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            maxFontSize = 13.sp,
                                            minFontSize = 8.sp
                                        )
                                        AutoFitSingleLineText(
                                            text = if (confirmedTime != null) {
                                                "${strings.confirmedAtLabel}: $confirmedTime"
                                            } else {
                                                strings.doseConfirmedSubtitle
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.90f),
                                            fontWeight = FontWeight.Medium,
                                            maxFontSize = 11.5.sp,
                                            minFontSize = 8.sp
                                        )
                                    }
                                }
                            }

                            // Soft-3D Embossed Pearl Undo button
                            val undoAccent = if (isDarkTheme) Color(0xFFE6ECF5) else status.heroDeepPending
                            Soft3DPillSurface(
                                shape = RoundedCornerShape(50),
                                elevation = 6.dp,
                                borderWidth = 1.5.dp,
                                tint = undoAccent,
                                tintStrength = if (isDarkTheme) 0.06f else 0.03f,
                                borderAccent = undoAccent,
                                borderAccentStrength = if (isDarkTheme) 0.16f else 0.14f,
                                onClick = onUndoToday,
                                rippleColor = undoAccent,
                                testTag = "undo_today_button",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Replay,
                                        contentDescription = null,
                                        tint = undoAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    AutoFitSingleLineText(
                                        text = strings.undoDoseButton,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = undoAccent,
                                        fontWeight = FontWeight.Bold,
                                        maxFontSize = 13.sp,
                                        minFontSize = 8.sp
                                    )
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            // Deep Theme Pending info card with fixed 72.dp height across all languages
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = status.heroDeepPending,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(72.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.height(20.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Schedule,
                                            contentDescription = null,
                                            tint = status.heroDeepPendingOn,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        AutoFitSingleLineText(
                                            text = timeRemainingLabel(language),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = status.heroDeepPendingOn,
                                            fontWeight = FontWeight.Bold,
                                            maxFontSize = 13.sp,
                                            minFontSize = 8.5.sp
                                        )
                                    }
                                    if (state.settings.isReminderEnabled) {
                                        Surface(
                                            shape = RoundedCornerShape(22.dp),
                                            color = Color.White.copy(alpha = 0.16f),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(30.dp)
                                                .testTag("today_live_countdown")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                AutoFitSingleLineText(
                                                    text = countdownInfo.text,
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontFeatureSettings = "tnum"
                                                    ),
                                                    color = Color.White,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxFontSize = 11.5.sp,
                                                    minFontSize = 8.sp,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Soft-3D Embossed Pearl Confirm Dose Taken button
                            val confirmAccent = if (isDarkTheme) Color(0xFF4BE0A8) else status.heroDeepPending
                            Soft3DPillSurface(
                                shape = RoundedCornerShape(50),
                                elevation = 6.dp,
                                borderWidth = 1.6.dp,
                                tint = confirmAccent,
                                tintStrength = if (isDarkTheme) 0.08f else 0.04f,
                                borderAccent = confirmAccent,
                                borderAccentStrength = if (isDarkTheme) 0.22f else 0.16f,
                                onClick = onConfirmTaken,
                                rippleColor = confirmAccent,
                                testTag = "confirm_dose_button",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = confirmAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    AutoFitSingleLineText(
                                        text = strings.confirmDoseButton,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = confirmAccent,
                                        fontWeight = FontWeight.Bold,
                                        maxFontSize = 13.sp,
                                        minFontSize = 8.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DoseClockRing(
    timeNumeric: String,
    timePeriod: String,
    isTaken: Boolean,
    progressFraction: Float,
    ringColor: Color,
    dialColor: Color,
    trackColor: Color,
    gapColor: Color,
    editBadgeBg: Color,
    editBadgeIconTint: Color,
    editContentDescription: String,
    onEditClick: () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction.coerceIn(0.03f, 1f),
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "dose_ring_sweep"
    )

    Box(
        modifier = Modifier
            .size(108.dp)
            .testTag("today_time_edit_button"),
        contentAlignment = Alignment.Center
    ) {
        // Clickable circular dial area (clipped here so the floating Edit badge is never clipped)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .clickable(onClick = onEditClick),
            contentAlignment = Alignment.Center
        ) {
            // Flat solid progress ring track + solid active sweep arc (zero gradients)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokePx = 6.5.dp.toPx()
                val inset = strokePx / 2f + 2.dp.toPx()
                val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                val topLeft = Offset(inset, inset)

                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )

                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }

            // Card-matched gap spacer ring around the solid inner circle
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(gapColor),
                contentAlignment = Alignment.Center
            ) {
                // Solid deep circular dial holding icon + bold time + period (unclipped in all scripts)
                val isNonAsciiDial = timeNumeric.any { it.code >= 128 } || timePeriod.any { it.code >= 128 }
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(dialColor)
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically)
                    ) {
                        Icon(
                            imageVector = if (isTaken) Icons.Rounded.CheckCircle else Icons.Rounded.Alarm,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.94f),
                            modifier = Modifier.size(15.dp)
                        )
                        Box(
                            modifier = Modifier.height(22.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = timeNumeric,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = if (isNonAsciiDial) 16.sp else 19.sp,
                                    lineHeight = if (isNonAsciiDial) 20.sp else 21.sp,
                                    fontFeatureSettings = "tnum",
                                    platformStyle = ArtCarePlatformTextStyle,
                                    lineHeightStyle = ArtCareLineHeightStyle
                                ),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                textAlign = TextAlign.Center
                            )
                        }
                        Box(
                            modifier = Modifier.height(14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = timePeriod,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = if (isNonAsciiDial) 10.sp else 10.5.sp,
                                    lineHeight = if (isNonAsciiDial) 13.sp else 12.sp,
                                    platformStyle = ArtCarePlatformTextStyle,
                                    lineHeightStyle = ArtCareLineHeightStyle
                                ),
                                color = Color.White.copy(alpha = 0.92f),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Prominent unclipped solid Edit badge at top-right edge (48.dp minimum touch target)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 6.dp, y = (-6).dp)
                .size(48.dp)
                .clickable(onClick = onEditClick),
            contentAlignment = Alignment.TopEnd
        ) {
            Surface(
                shape = CircleShape,
                color = editBadgeBg,
                border = BorderStroke(2.2.dp, gapColor),
                shadowElevation = 5.dp,
                modifier = Modifier
                    .padding(top = 2.dp, end = 2.dp)
                    .size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = editContentDescription,
                        tint = editBadgeIconTint,
                        modifier = Modifier.size(17.dp)
                    )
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
        modifier = modifier.fillMaxHeight(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accentBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    AutoFitSingleLineText(
                        text = value,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxFontSize = 18.sp,
                        minFontSize = 10.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    AutoFitSingleLineText(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                        maxFontSize = 11.sp,
                        minFontSize = 7.5.sp
                    )
                }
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
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AutoFitSingleLineText(
                    text = strings.last7DaysTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxFontSize = 13.5.sp,
                    minFontSize = 9.sp,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )
                val calLinkInk = if (isArtDarkTheme()) Color(0xFFF0F3F8) else MaterialTheme.colorScheme.primary
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onOpenCalendar)
                        .testTag("open_calendar_link"),
                    contentAlignment = Alignment.Center
                ) {
                    Soft3DPillSurface(
                        shape = RoundedCornerShape(50),
                        elevation = 5.dp,
                        borderWidth = 1.4.dp,
                        modifier = Modifier.height(32.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AutoFitSingleLineText(
                                text = strings.viewCalendarLink,
                                style = MaterialTheme.typography.labelMedium,
                                color = calLinkInk,
                                fontWeight = FontWeight.Bold,
                                maxFontSize = 11.5.sp,
                                minFontSize = 8.sp
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = calLinkInk,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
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
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onDayTap(day) }
                            .padding(vertical = 2.dp, horizontal = 1.dp)
                            .testTag("strip_day_${day.key}")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AutoFitSingleLineText(
                                text = strings.weekdayShort.getOrElse(day.dayOfWeekIndex()) { "" },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                maxFontSize = 11.sp,
                                minFontSize = 7.5.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .aspectRatio(1f)
                                .clip(CircleShape)
                                .background(bgColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day.day.localizeDigits(language),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    platformStyle = ArtCarePlatformTextStyle,
                                    lineHeightStyle = ArtCareLineHeightStyle
                                ),
                                color = fgColor,
                                fontWeight = if (isToday || record != null) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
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
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 6.dp,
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

private data class CountdownInfo(
    val text: String,
    val progressFraction: Float
)

private fun computeCountdownInfo(
    nowMillis: Long,
    targetHour: Int,
    targetMinute: Int,
    isTodayTaken: Boolean,
    language: AppLanguage
): CountdownInfo {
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
    val daySeconds = 86_400f
    val elapsedFraction = ((daySeconds - remainingSec.toFloat()) / daySeconds).coerceIn(0.04f, 1f)

    val hours = (remainingSec / 3600L).toInt()
    val minutes = ((remainingSec % 3600L) / 60L).toInt()
    val seconds = (remainingSec % 60L).toInt()

    val hStr = hours.localizeDigits(language)
    val mStr = String.format(Locale.US, "%02d", minutes).localizeDigits(language)
    val sStr = String.format(Locale.US, "%02d", seconds).localizeDigits(language)

    val text = when (language) {
        AppLanguage.MYANMAR -> "$hStr နာရီ $mStr မိနစ် $sStr စက္ကန့်"
        AppLanguage.THAI -> "$hStr ชั่วโมง $mStr นาที $sStr วินาที"
        AppLanguage.CHINESE -> "$hStr 小时 $mStr 分钟 $sStr 秒"
        AppLanguage.JAPANESE -> "$hStr 時間 $mStr 分 $sStr 秒"
        AppLanguage.KOREAN -> "$hStr 시간 $mStr 분 $sStr 초"
        AppLanguage.HINDI -> "$hStr घंटे $mStr मिनट $sStr सेकंड"
        AppLanguage.FRENCH -> "$hStr h $mStr min $sStr s"
        AppLanguage.SPANISH -> "$hStr h $mStr min $sStr s"
        AppLanguage.MALAY -> "$hStr jam $mStr min $sStr saat"
        else -> "$hStr hr $mStr min $sStr sec remaining"
    }
    return CountdownInfo(text = text, progressFraction = elapsedFraction)
}

@Composable
private fun AutoFitSingleLineText(
    text: String,
    style: TextStyle,
    color: Color,
    fontWeight: FontWeight,
    maxFontSize: TextUnit,
    minFontSize: TextUnit = 8.sp,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start
) {
    val scale = LocalLanguageFontScale.current
    val effectiveMax = (maxFontSize.value * scale).coerceAtLeast(minFontSize.value).sp
    val effectiveMin = (minFontSize.value * scale).coerceAtLeast(7.5f).sp
    var fontSize by remember(text, effectiveMax, effectiveMin) { mutableStateOf(effectiveMax) }
    var readyToDraw by remember(text, effectiveMax, effectiveMin) { mutableStateOf(false) }
    val lineFactor = if (scale < 0.9f) 1.30f else 1.22f

    Text(
        text = text,
        style = style.copy(
            fontSize = fontSize,
            lineHeight = (fontSize.value * lineFactor).sp,
            platformStyle = ArtCarePlatformTextStyle,
            lineHeightStyle = ArtCareLineHeightStyle
        ),
        color = color,
        fontWeight = fontWeight,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
        textAlign = textAlign,
        onTextLayout = { result ->
            if (result.hasVisualOverflow && fontSize > effectiveMin) {
                val next = (fontSize.value - 0.5f).coerceAtLeast(effectiveMin.value)
                if (next < fontSize.value) {
                    fontSize = next.sp
                } else {
                    readyToDraw = true
                }
            } else {
                readyToDraw = true
            }
        },
        modifier = modifier.drawWithContent {
            if (readyToDraw) {
                drawContent()
            }
        }
    )
}

private fun timeRemainingLabel(language: AppLanguage): String = when (language) {
    AppLanguage.MYANMAR -> "ဆေးသောက်ရန်ကျန်ချိန်"
    AppLanguage.THAI -> "เวลาที่เหลือก่อนทานยา"
    AppLanguage.CHINESE -> "距下次服药剩余"
    AppLanguage.JAPANESE -> "次の服用まであと"
    AppLanguage.KOREAN -> "다음 복용까지 남은 시간"
    AppLanguage.HINDI -> "अगली खुराक में शेष समय"
    AppLanguage.FRENCH -> "Temps restant"
    AppLanguage.SPANISH -> "Tiempo restante"
    AppLanguage.MALAY -> "Masa berbaki"
    else -> "Time Remaining"
}
