package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material3.HorizontalDivider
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
import com.example.ui.components.ArtPrimaryButton
import com.example.ui.components.ArtSecondaryButton
import com.example.ui.components.DoseTimePickerDialog
import com.example.ui.components.LanguageDropdownButton
import com.example.ui.components.SettingsThemeTabContent
import com.example.ui.components.SettingsToneTabContent
import com.example.ui.components.SettingsUpdatesTabContent
import com.example.ui.theme.AppThemeMode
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
            // Segmented 5-Icon Tab Bar matched to Floating Pill bottom nav bar
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                        selected = state.selectedSettingsTab == SettingsSubTab.PRIVACY,
                        icon = Icons.Rounded.Language,
                        label = upStrings.tabPrivacy,
                        onClick = { onSelectSubTab(SettingsSubTab.PRIVACY) },
                        testTag = "settings_tab_privacy",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Tab Body Content
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    AnimatedContent(
                        targetState = state.selectedSettingsTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "settings_sub_tab"
                    ) { subTab ->
                        when (subTab) {
                            SettingsSubTab.SCHEDULE -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SettingsSection(title = strings.settingsSectionReminder) {
                                    SettingsToggleRow(
                                        icon = Icons.Rounded.Alarm,
                                        title = strings.settingsEnableReminder,
                                        subtitle = null,
                                        checked = state.settings.isReminderEnabled,
                                        onCheckedChange = onToggleReminder,
                                        testTag = "settings_enable_reminder_switch"
                                    )
                                    HorizontalDivider(thickness = 1.25.dp, color = MaterialTheme.colorScheme.outline)
                                    SettingsClickableRow(
                                        icon = Icons.Rounded.Schedule,
                                        title = strings.settingsReminderTime,
                                        valueText = DateKey.formatTime12(
                                            state.settings.reminderHour,
                                            state.settings.reminderMinute,
                                            language
                                        ),
                                        onClick = { showTimePicker = true },
                                        testTag = "settings_time_row"
                                    )
                                    HorizontalDivider(thickness = 1.25.dp, color = MaterialTheme.colorScheme.outline)
                                    SettingsClickableRow(
                                        icon = Icons.Rounded.Edit,
                                        title = strings.settingsMedicationName,
                                        valueText = state.settings.medicationLabel,
                                        onClick = { showLabelDialog = true },
                                        testTag = "settings_label_row"
                                    )
                                    HorizontalDivider(thickness = 1.25.dp, color = MaterialTheme.colorScheme.outline)
                                    SettingsToggleRow(
                                        icon = Icons.Rounded.VolumeUp,
                                        title = strings.settingsSound,
                                        subtitle = null,
                                        checked = state.settings.soundEnabled,
                                        onCheckedChange = onToggleSound,
                                        testTag = "settings_sound_switch"
                                    )
                                    HorizontalDivider(thickness = 1.25.dp, color = MaterialTheme.colorScheme.outline)
                                    SettingsToggleRow(
                                        icon = Icons.Rounded.Vibration,
                                        title = strings.settingsVibration,
                                        subtitle = upStrings.vibrationLockedDesc,
                                        checked = true,
                                        onCheckedChange = {},
                                        locked = true,
                                        testTag = "settings_vibration_switch"
                                    )
                                    HorizontalDivider(thickness = 1.25.dp, color = MaterialTheme.colorScheme.outline)
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        SettingsClickableRow(
                                            icon = Icons.Rounded.Snooze,
                                            title = strings.settingsSnooze,
                                            valueText = "${state.settings.snoozeMinutes.localizeDigits(language)} ${strings.settingsMinutesUnit}",
                                            trailingIcon = Icons.Rounded.KeyboardArrowDown,
                                            onClick = { showSnoozeMenu = true },
                                            testTag = "settings_snooze_row"
                                        )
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
                                    HorizontalDivider(thickness = 1.25.dp, color = MaterialTheme.colorScheme.outline)
                                    Box(modifier = Modifier.padding(12.dp)) {
                                        ArtSecondaryButton(
                                            text = strings.settingsTestNotification,
                                            icon = Icons.Rounded.NotificationsActive,
                                            onClick = onSendTestNotification,
                                            testTag = "send_test_notification_button"
                                        )
                                    }
                                }

                                SettingsSection(title = extras.readinessSection) {
                                    ReadinessStatusRow(
                                        title = extras.notifStatusTitle,
                                        ok = state.hasNotificationPermission,
                                        okLabel = extras.permStatusGranted,
                                        missingLabel = extras.permStatusMissing,
                                        okFg = status.takenFg,
                                        okBg = status.takenBg,
                                        warnFg = status.pendingFg,
                                        warnBg = status.pendingBg,
                                        onClick = if (!state.hasNotificationPermission) onRequestNotificationPermission else null
                                    )
                                    HorizontalDivider(thickness = 1.25.dp, color = MaterialTheme.colorScheme.outline)
                                    ReadinessStatusRow(
                                        title = extras.exactAlarmStatusTitle,
                                        ok = state.canScheduleExactAlarms,
                                        okLabel = extras.permStatusGranted,
                                        missingLabel = extras.permStatusMissing,
                                        okFg = status.takenFg,
                                        okBg = status.takenBg,
                                        warnFg = status.pendingFg,
                                        warnBg = status.pendingBg,
                                        onClick = if (!state.canScheduleExactAlarms) onOpenExactAlarmSettings else null
                                    )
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

                            SettingsSubTab.PRIVACY -> SettingsSection(title = strings.settingsSectionGeneral) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Language,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            text = strings.settingsLanguage,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    LanguageDropdownButton(
                                        selectedLanguage = state.settings.language,
                                        onLanguageSelected = onLanguageSelected,
                                        expandedLabel = true
                                    )
                                }
                                HorizontalDivider(thickness = 1.25.dp, color = MaterialTheme.colorScheme.outline)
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
                                HorizontalDivider(thickness = 1.25.dp, color = MaterialTheme.colorScheme.outline)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .clickable(onClick = { showResetDialog = true })
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                        .testTag("settings_reset_row"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteForever,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = strings.settingsResetData,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.error,
                                        fontWeight = FontWeight.Medium
                                    )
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
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column { content() }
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
            .heightIn(min = 52.dp)
            .then(if (locked) Modifier else Modifier.clickable { onCheckedChange(!checked) })
            .padding(horizontal = 14.dp, vertical = 8.dp),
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
    onClick: () -> Unit,
    testTag: String,
    trailingIcon: ImageVector? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag(testTag),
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
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                if (trailingIcon != null) {
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ReadinessStatusRow(
    title: String,
    ok: Boolean,
    okLabel: String,
    missingLabel: String,
    okFg: Color,
    okBg: Color,
    warnFg: Color,
    warnBg: Color,
    onClick: (() -> Unit)?
) {
    val rowMod = if (onClick != null) {
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    } else {
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    }
    Row(
        modifier = rowMod,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = if (ok) okFg else warnFg,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = if (ok) okBg else warnBg
        ) {
            Text(
                text = if (ok) okLabel else missingLabel,
                style = MaterialTheme.typography.labelSmall,
                color = if (ok) okFg else warnFg,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}
