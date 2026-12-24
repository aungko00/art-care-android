package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.shape.CircleShape
import com.example.data.DateKey
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.extraStringsFor
import com.example.i18n.localizeDigits
import com.example.i18n.upgradeStringsFor
import com.example.ui.ArtCareUiState
import com.example.ui.SettingsSubTab
import com.example.ui.components.AboutAppCard
import com.example.ui.components.ArtPrimaryButton
import com.example.ui.components.ArtSecondaryButton
import com.example.ui.components.DoseTimePickerDialog
import com.example.ui.components.LanguageDropdownButton
import com.example.ui.components.SettingsInsetRowCard
import com.example.ui.components.SettingsThemeTabContent
import com.example.ui.components.SettingsToneTabContent
import com.example.ui.components.SettingsUpdatesTabContent
import com.example.ui.components.Soft3DPillSurface
import com.example.ui.components.Soft3DValuePill
import com.example.ui.components.isArtDarkTheme
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.ArtCareLineHeightStyle
import com.example.ui.theme.ArtCarePlatformTextStyle
import com.example.ui.theme.NunitoBodyFamily
import com.example.ui.theme.isPureAscii
import com.example.ui.theme.statusColors
import com.example.voice.ReminderTone

@Composable
fun SettingsScreen(
    state: ArtCareUiState,
    onSelectSubTab: (SettingsSubTab) -> Unit,
    onToggleReminder: (Boolean) -> Unit,
    onUpdateTime: (Int, Int) -> Unit,
    onUpdateMedicationLabel: (String) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onUpdateSnooze: (Int) -> Unit,
    onSendTestNotification: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onSelectTone: (ReminderTone) -> Unit,
    onPreviewTone: (ReminderTone) -> Unit,
    onPreviewSelectedTone: () -> Unit,
    onCheckUpdates: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onClearAllRecords: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val language = state.settings.language
    val extras = remember(language) { extraStringsFor(language) }
    val upStrings = remember(language) { upgradeStringsFor(language) }
    val status = MaterialTheme.statusColors

    var showTimePicker by remember { mutableStateOf(false) }
    var showLabelDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showSnoozeMenu by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
        ) {
            // Equal-width 5-tab Floating Pill bar (Schedule, Sounds, Theme, Updates, About) — Language stays in top header bar
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SegmentedIconTab(
                        selected = state.selectedSettingsTab == SettingsSubTab.SCHEDULE,
                        icon = Icons.Rounded.Alarm,
                        label = upStrings.tabSchedule,
                        onClick = { onSelectSubTab(SettingsSubTab.SCHEDULE) },
                        testTag = "settings_tab_schedule",
                        modifier = Modifier.weight(1f)
                    )
                    SegmentedIconTab(
                        selected = state.selectedSettingsTab == SettingsSubTab.VOICE,
                        icon = Icons.Rounded.MusicNote,
                        label = upStrings.tabVoice,
                        onClick = { onSelectSubTab(SettingsSubTab.VOICE) },
                        testTag = "settings_tab_voice",
                        modifier = Modifier.weight(1f)
                    )
                    SegmentedIconTab(
                        selected = state.selectedSettingsTab == SettingsSubTab.THEME,
                        icon = Icons.Rounded.Palette,
                        label = upStrings.tabTheme,
                        onClick = { onSelectSubTab(SettingsSubTab.THEME) },
                        testTag = "settings_tab_theme",
                        modifier = Modifier.weight(1f)
                    )
                    SegmentedIconTab(
                        selected = state.selectedSettingsTab == SettingsSubTab.UPDATES,
                        icon = Icons.Rounded.Download,
                        label = upStrings.tabUpdates,
                        onClick = { onSelectSubTab(SettingsSubTab.UPDATES) },
                        testTag = "settings_tab_updates",
                        modifier = Modifier.weight(1f)
                    )
                    SegmentedIconTab(
                        selected = state.selectedSettingsTab == SettingsSubTab.ABOUT,
                        icon = Icons.Rounded.Info,
                        label = upStrings.tabAbout,
                        onClick = { onSelectSubTab(SettingsSubTab.ABOUT) },
                        testTag = "settings_tab_about",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Tab Body Content
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    AnimatedContent(
                        targetState = state.selectedSettingsTab,
                        transitionSpec = { (fadeIn() togetherWith fadeOut()) using SizeTransform(clip = false) },
                        label = "settings_sub_tab"
                    ) { subTab ->
                        when (subTab) {
                            SettingsSubTab.SCHEDULE -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SettingsSection(title = strings.settingsSectionReminder) {
                                    SettingsInsetRowCard(
                                        onClick = { onToggleReminder(!state.settings.isReminderEnabled) }
                                    ) {
                                        SettingsToggleRow(
                                            icon = Icons.Rounded.Alarm,
                                            title = strings.settingsEnableReminder,
                                            subtitle = null,
                                            checked = state.settings.isReminderEnabled,
                                            onCheckedChange = onToggleReminder,
                                            testTag = "settings_enable_reminder_switch"
                                        )
                                    }
                                    SettingsInsetRowCard(
                                        onClick = { showTimePicker = true },
                                        testTag = "settings_time_row"
                                    ) {
                                        SettingsClickableRow(
                                            icon = Icons.Rounded.Schedule,
                                            title = strings.settingsReminderTime,
                                            valueText = DateKey.formatTime12(
                                                state.settings.reminderHour,
                                                state.settings.reminderMinute,
                                                language
                                            )
                                        )
                                    }
                                    SettingsInsetRowCard(
                                        onClick = { showLabelDialog = true },
                                        testTag = "settings_label_row"
                                    ) {
                                        SettingsClickableRow(
                                            icon = Icons.Rounded.Edit,
                                            title = strings.settingsMedicationName,
                                            valueText = state.settings.medicationLabel
                                        )
                                    }
                                    SettingsInsetRowCard(
                                        onClick = { onToggleSound(!state.settings.soundEnabled) }
                                    ) {
                                        SettingsToggleRow(
                                            icon = Icons.Rounded.VolumeUp,
                                            title = strings.settingsSound,
                                            subtitle = null,
                                            checked = state.settings.soundEnabled,
                                            onCheckedChange = onToggleSound,
                                            testTag = "settings_sound_switch"
                                        )
                                    }
                                    SettingsInsetRowCard {
                                        SettingsToggleRow(
                                            icon = Icons.Rounded.Vibration,
                                            title = strings.settingsVibration,
                                            subtitle = upStrings.vibrationLockedDesc,
                                            checked = true,
                                            onCheckedChange = {},
                                            locked = true,
                                            testTag = "settings_vibration_switch"
                                        )
                                    }
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        SettingsInsetRowCard(
                                            onClick = { showSnoozeMenu = true },
                                            testTag = "settings_snooze_row"
                                        ) {
                                            SettingsClickableRow(
                                                icon = Icons.Rounded.Snooze,
                                                title = strings.settingsSnooze,
                                                valueText = "${state.settings.snoozeMinutes.localizeDigits(language)} ${strings.settingsMinutesUnit}",
                                                trailingIcon = Icons.Rounded.KeyboardArrowDown
                                            )
                                        }
                                        DropdownMenu(
                                            expanded = showSnoozeMenu,
                                            onDismissRequest = { showSnoozeMenu = false },
                                            shape = RoundedCornerShape(24.dp),
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                            shadowElevation = 6.dp
                                        ) {
                                            listOf(5, 10).forEach { minutes ->
                                                DropdownMenuItem(
                                                    text = { Text("${minutes.localizeDigits(language)} ${strings.settingsMinutesUnit}") },
                                                    onClick = {
                                                        onUpdateSnooze(minutes)
                                                        showSnoozeMenu = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                    Box(modifier = Modifier.padding(top = 4.dp)) {
                                        ArtSecondaryButton(
                                            text = strings.settingsTestNotification,
                                            icon = Icons.Rounded.NotificationsActive,
                                            onClick = onSendTestNotification,
                                            testTag = "send_test_notification_button"
                                        )
                                    }
                                }

                                SettingsSection(title = extras.readinessSection) {
                                    SettingsInsetRowCard(
                                        onClick = if (!state.hasNotificationPermission) onRequestNotificationPermission else null
                                    ) {
                                        ReadinessStatusRow(
                                            title = extras.notifStatusTitle,
                                            ok = state.hasNotificationPermission,
                                            okLabel = extras.permStatusGranted,
                                            missingLabel = extras.permStatusMissing,
                                            okFg = status.takenFg,
                                            warnFg = status.pendingFg
                                        )
                                    }
                                    SettingsInsetRowCard(
                                        onClick = if (!state.canScheduleExactAlarms) onOpenExactAlarmSettings else null
                                    ) {
                                        ReadinessStatusRow(
                                            title = extras.exactAlarmStatusTitle,
                                            ok = state.canScheduleExactAlarms,
                                            okLabel = extras.permStatusGranted,
                                            missingLabel = extras.permStatusMissing,
                                            okFg = status.takenFg,
                                            warnFg = status.pendingFg
                                        )
                                    }
                                }
                            }

                            SettingsSubTab.VOICE -> SettingsToneTabContent(
                                soundEnabled = state.settings.soundEnabled,
                                selectedToneUri = state.settings.selectedToneUri,
                                selectedToneTitle = state.settings.selectedToneTitle,
                                playingToneUri = state.playingToneUri,
                                availableTones = state.availableTones,
                                upgradeStrings = upStrings,
                                onToggleSound = onToggleSound,
                                onSelectTone = onSelectTone,
                                onPreviewTone = onPreviewTone,
                                onPreviewSelectedTone = onPreviewSelectedTone
                            )

                            SettingsSubTab.THEME -> SettingsThemeTabContent(
                                selectedTheme = state.settings.themeMode,
                                upgradeStrings = upStrings,
                                onSelectTheme = onSelectTheme
                            )

                            SettingsSubTab.UPDATES -> SettingsUpdatesTabContent(
                                isChecking = state.updateState.isChecking,
                                statusMessage = state.updateState.statusMessage,
                                statusIsError = state.updateState.statusIsError,
                                releaseHistory = state.updateState.releaseHistory,
                                upgradeStrings = upStrings,
                                onCheckUpdates = onCheckUpdates
                            )

                            SettingsSubTab.ABOUT -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                // Existing About ART Care card (all text 100% unchanged)
                                AboutAppCard(upgradeStrings = upStrings)

                                // Privacy storage note + Clear all records placed at bottom of About tab
                                Surface(
                                    shape = RoundedCornerShape(28.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    shadowElevation = 6.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        SettingsInsetRowCard {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp),
                                                verticalAlignment = Alignment.Top,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Lock,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    Text(
                                                        text = strings.settingsPrivacyTitle,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = strings.settingsPrivacyBody,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }

                                        val errColor = MaterialTheme.colorScheme.error
                                        Soft3DPillSurface(
                                            shape = RoundedCornerShape(50),
                                            elevation = 6.dp,
                                            borderWidth = 1.5.dp,
                                            tint = errColor,
                                            tintStrength = 0.045f,
                                            borderAccent = errColor,
                                            borderAccentStrength = 0.25f,
                                            onClick = { showResetDialog = true },
                                            rippleColor = errColor,
                                            testTag = "settings_reset_row",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 50.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteForever,
                                                    contentDescription = null,
                                                    tint = errColor,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = strings.settingsResetData,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = errColor,
                                                    fontWeight = FontWeight.Bold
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

    if (showLabelDialog) {
        var labelInput by remember(state.settings.medicationLabel) {
            mutableStateOf(state.settings.medicationLabel)
        }
        Dialog(
            onDismissRequest = { showLabelDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = strings.settingsMedicationName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedTextField(
                        value = labelInput,
                        onValueChange = { if (it.length <= 28) labelInput = it },
                        placeholder = { Text(strings.settingsMedicationNameHint) },
                        singleLine = true,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("medication_label_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ArtSecondaryButton(
                            text = strings.settingsCancel,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                            onClick = { showLabelDialog = false },
                            modifier = Modifier.weight(1f)
                        )
                        ArtPrimaryButton(
                            text = strings.settingsSave,
                            onClick = {
                                onUpdateMedicationLabel(labelInput)
                                showLabelDialog = false
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        Dialog(
            onDismissRequest = { showResetDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = strings.settingsResetTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = strings.settingsResetMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ArtSecondaryButton(
                            text = strings.settingsCancel,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                            onClick = { showResetDialog = false },
                            modifier = Modifier.weight(1f)
                        )
                        ArtPrimaryButton(
                            text = strings.settingsResetConfirm,
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                            onClick = {
                                onClearAllRecords()
                                showResetDialog = false
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentedIconTab(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val isDark = isArtDarkTheme()
    val fg = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    val tabLabelStyle = if (isPureAscii(label)) {
        MaterialTheme.typography.labelSmall.copy(
            fontFamily = NunitoBodyFamily,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            platformStyle = ArtCarePlatformTextStyle,
            lineHeightStyle = ArtCareLineHeightStyle
        )
    } else {
        MaterialTheme.typography.labelSmall.copy(
            platformStyle = ArtCarePlatformTextStyle,
            lineHeightStyle = ArtCareLineHeightStyle
        )
    }

    if (selected) {
        Soft3DPillSurface(
            shape = RoundedCornerShape(22.dp),
            elevation = 5.dp,
            borderWidth = 1.5.dp,
            tint = MaterialTheme.colorScheme.primary,
            tintStrength = if (isDark) 0.14f else 0.06f,
            borderAccent = MaterialTheme.colorScheme.primary,
            borderAccentStrength = if (isDark) 0.35f else 0.25f,
            onClick = onClick,
            rippleColor = fg,
            testTag = testTag,
            modifier = modifier.height(54.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 3.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = fg,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = label,
                    style = tabLabelStyle,
                    color = fg,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    } else {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.Transparent,
            modifier = modifier
                .height(54.dp)
                .clip(RoundedCornerShape(22.dp))
                .clickable(onClick = onClick)
                .testTag(testTag)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 3.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = fg,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = label,
                    style = tabLabelStyle,
                    color = fg,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    val isDark = isArtDarkTheme()
    val trayBg = if (isDark) Color(0xFF191D24) else Color(0xFFF3F5F8)
    val trayBorder = if (isDark) Color(0xFF2B313C) else Color(0xFFE1E5EC)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp)
        )
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = trayBg,
            border = BorderStroke(1.dp, trayBorder),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    locked: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (subtitle == null) Modifier.height(54.dp) else Modifier.heightIn(min = 56.dp))
            .padding(horizontal = 12.dp, vertical = if (subtitle == null) 0.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (locked) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = if (locked) null else onCheckedChange,
            enabled = !locked,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun SettingsClickableRow(
    icon: ImageVector,
    title: String,
    valueText: String,
    trailingIcon: ImageVector? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Soft3DValuePill(
            text = valueText,
            textColor = MaterialTheme.colorScheme.primary,
            trailingIcon = trailingIcon
        )
    }
}

@Composable
private fun ReadinessStatusRow(
    title: String,
    ok: Boolean,
    okLabel: String,
    missingLabel: String,
    okFg: Color,
    warnFg: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = if (ok) okFg else warnFg,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Soft3DValuePill(
            text = if (ok) okLabel else missingLabel,
            textColor = if (ok) okFg else warnFg,
            accentTint = if (ok) okFg else warnFg,
            tintStrength = 0.045f,
            borderAccent = if (ok) okFg else warnFg,
            borderAccentStrength = 0.25f
        )
    }
}
