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
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RecordVoiceOver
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
import com.example.data.DateKey
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.extraStringsFor
import com.example.i18n.localizeDigits
import com.example.i18n.upgradeStringsFor
import com.example.ui.ArtCareUiState
import com.example.ui.SettingsSubTab
import com.example.ui.components.DoseTimePickerDialog
import com.example.ui.components.LanguageDropdownButton
import com.example.ui.components.SettingsThemeTabContent
import com.example.ui.components.SettingsUpdatesTabContent
import com.example.ui.components.SettingsVoiceTabContent
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.statusColors
import com.example.voice.VoiceProfile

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
    onToggleVoiceReminder: (Boolean) -> Unit,
    onSelectVoiceLanguage: (AppLanguage) -> Unit,
    onSelectVoice: (String) -> Unit,
    onPreviewVoice: (VoiceProfile) -> Unit,
    onTestSpokenReminder: () -> Unit,
    onInstallVoiceData: () -> Unit,
    onCheckUpdates: () -> Unit,
    onToggleAutoCheckUpdates: (Boolean) -> Unit,
    onSaveGithubToken: (String) -> Unit,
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
            // Segmented 5-Icon Tab Bar styled after screenshot 2
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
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
                        icon = Icons.Rounded.RecordVoiceOver,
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
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    AnimatedContent(
                        targetState = state.selectedSettingsTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "settings_sub_tab"
                    ) { subTab ->
                        when (subTab) {
                            SettingsSubTab.SCHEDULE -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SettingsSection(title = strings.settingsSectionReminder) {
                                    SettingsToggleRow(
                                        icon = Icons.Rounded.Alarm,
                                        title = strings.settingsEnableReminder,
                                        subtitle = null,
                                        checked = state.settings.isReminderEnabled,
                                        onCheckedChange = onToggleReminder,
                                        testTag = "settings_enable_reminder_switch"
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    SettingsClickableRow(
                                        icon = Icons.Rounded.Edit,
                                        title = strings.settingsMedicationName,
                                        valueText = state.settings.medicationLabel,
                                        onClick = { showLabelDialog = true },
                                        testTag = "settings_label_row"
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    SettingsToggleRow(
                                        icon = Icons.Rounded.VolumeUp,
                                        title = strings.settingsSound,
                                        subtitle = null,
                                        checked = state.settings.soundEnabled,
                                        onCheckedChange = onToggleSound,
                                        testTag = "settings_sound_switch"
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    SettingsToggleRow(
                                        icon = Icons.Rounded.Vibration,
                                        title = strings.settingsVibration,
                                        subtitle = null,
                                        checked = state.settings.vibrationEnabled,
                                        onCheckedChange = onToggleVibration,
                                        testTag = "settings_vibration_switch"
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
                                            onDismissRequest = { showSnoozeMenu = false }
                                        ) {
                                            listOf(5, 10, 15, 20, 30, 60).forEach { minutes ->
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
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    Box(modifier = Modifier.padding(12.dp)) {
                                        OutlinedButton(
                                            onClick = onSendTestNotification,
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("send_test_notification_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.NotificationsActive,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = strings.settingsTestNotification,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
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
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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

                            SettingsSubTab.VOICE -> SettingsVoiceTabContent(
                                voiceReminderEnabled = state.settings.voiceReminderEnabled,
                                voiceLanguage = state.settings.voiceLanguage,
                                selectedVoiceId = state.settings.selectedVoiceId,
                                playingVoiceId = state.playingVoiceId,
                                languageStatus = state.voiceLanguageStatus,
                                upgradeStrings = upStrings,
                                onToggleVoiceReminder = onToggleVoiceReminder,
                                onSelectVoiceLanguage = onSelectVoiceLanguage,
                                onSelectVoice = onSelectVoice,
                                onPreviewVoice = onPreviewVoice,
                                onInstallVoiceData = onInstallVoiceData,
                                onTestSpokenReminder = onTestSpokenReminder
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
                                autoCheckEnabled = state.settings.autoCheckUpdates,
                                savedToken = state.settings.githubToken,
                                releaseHistory = state.updateState.releaseHistory,
                                upgradeStrings = upStrings,
                                onCheckUpdates = onCheckUpdates,
                                onToggleAutoCheck = onToggleAutoCheckUpdates,
                                onSaveToken = onSaveGithubToken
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
                                                .clip(RoundedCornerShape(10.dp))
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
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
                                            .clip(RoundedCornerShape(10.dp))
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
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
                item { Spacer(modifier = Modifier.height(10.dp)) }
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
        AlertDialog(
            onDismissRequest = { showLabelDialog = false },
            title = { Text(strings.settingsMedicationName) },
            text = {
                OutlinedTextField(
                    value = labelInput,
                    onValueChange = { if (it.length <= 28) labelInput = it },
                    placeholder = { Text(strings.settingsMedicationNameHint) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("medication_label_input")
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateMedicationLabel(labelInput)
                    showLabelDialog = false
                }) { Text(strings.settingsSave) }
            },
            dismissButton = {
                TextButton(onClick = { showLabelDialog = false }) { Text(strings.settingsCancel) }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(strings.settingsResetTitle) },
            text = { Text(strings.settingsResetMessage) },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllRecords()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) { Text(strings.settingsResetConfirm) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text(strings.settingsCancel) }
            }
        )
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
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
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
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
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
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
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
            onCheckedChange = onCheckedChange,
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
                .clip(RoundedCornerShape(10.dp))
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
            shape = RoundedCornerShape(10.dp),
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
            shape = RoundedCornerShape(8.dp),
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
