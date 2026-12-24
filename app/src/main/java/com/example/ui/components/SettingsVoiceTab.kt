package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.UpgradeStrings
import com.example.ui.theme.ArtCareLineHeightStyle
import com.example.ui.theme.ArtCarePlatformTextStyle
import com.example.ui.theme.NunitoBodyFamily
import com.example.ui.theme.isPureAscii
import com.example.ui.theme.statusColors
import com.example.voice.ReminderTone
import com.example.voice.ToneCategory

@Composable
fun SettingsToneTabContent(
    soundEnabled: Boolean,
    selectedToneUri: String,
    selectedToneTitle: String,
    playingToneUri: String?,
    availableTones: List<ReminderTone>,
    upgradeStrings: UpgradeStrings,
    onToggleSound: (Boolean) -> Unit,
    onSelectTone: (ReminderTone) -> Unit,
    onPreviewTone: (ReminderTone) -> Unit,
    onPreviewSelectedTone: () -> Unit
) {
    val status = MaterialTheme.statusColors
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(ToneCategory.ALL) }

    val effectiveSelectedTitle = remember(selectedToneUri, selectedToneTitle, availableTones, upgradeStrings) {
        availableTones.firstOrNull { it.uriString == selectedToneUri }?.title
            ?: selectedToneTitle.ifBlank {
                availableTones.firstOrNull()?.title ?: upgradeStrings.toneDefaultNotifLabel
            }
    }

    val filteredTones = remember(availableTones, searchQuery, selectedFilter) {
        availableTones.filter { tone ->
            val matchesCategory = selectedFilter == ToneCategory.ALL || tone.category == selectedFilter
            val matchesQuery = searchQuery.isBlank() ||
                tone.title.contains(searchQuery.trim(), ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }

    val isSelectedPlaying = playingToneUri != null &&
        (playingToneUri == selectedToneUri || (selectedToneUri.isBlank() && availableTones.firstOrNull()?.uriString == playingToneUri))

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Sound Alert Master Card & Preview Button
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onToggleSound(!soundEnabled) }
                        .padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = upgradeStrings.voiceEnableTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = upgradeStrings.toneSectionSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = onToggleSound,
                        modifier = Modifier.testTag("settings_tone_sound_toggle")
                    )
                }

                // Active Selected Song Summary Pill
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = upgradeStrings.toneSelectedLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = effectiveSelectedTitle,
                            style = if (isPureAscii(effectiveSelectedTitle)) {
                                MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = NunitoBodyFamily,
                                    fontSize = 14.sp,
                                    lineHeight = 18.sp,
                                    platformStyle = ArtCarePlatformTextStyle,
                                    lineHeightStyle = ArtCareLineHeightStyle
                                )
                            } else {
                                MaterialTheme.typography.titleSmall
                            },
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                ArtPrimaryButton(
                    text = if (isSelectedPlaying) upgradeStrings.toneTestStopButton else upgradeStrings.toneTestPlayButton,
                    icon = if (isSelectedPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                    onClick = onPreviewSelectedTone,
                    containerColor = if (isSelectedPlaying) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    contentColor = if (isSelectedPlaying) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary,
                    testTag = "preview_selected_tone_button"
                )
            }
        }

        // Searchable Notification & Alarm Songs Library
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    textStyle = MaterialTheme.typography.bodyMedium,
                    placeholder = {
                        Text(
                            text = upgradeStrings.toneSearchHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tone_search_input")
                )

                // Category filter chips: All | Notification | Alarm
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 2.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ToneCategory.entries.forEach { category ->
                        val active = category == selectedFilter
                        val isDark = isArtDarkTheme()
                        val label = when (category) {
                            ToneCategory.ALL -> upgradeStrings.voiceFilterAll
                            ToneCategory.NOTIFICATION -> upgradeStrings.toneFilterNotification
                            ToneCategory.ALARM -> upgradeStrings.toneFilterAlarm
                        }
                        val fg = if (active) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            if (isDark) Color(0xFFD6DCE6) else Color(0xFF28303D)
                        }
                        Soft3DPillSurface(
                            shape = RoundedCornerShape(50),
                            elevation = if (active) 5.dp else 3.dp,
                            borderWidth = if (active) 1.7.dp else 1.3.dp,
                            tint = if (active) MaterialTheme.colorScheme.primary else null,
                            tintStrength = if (active) (if (isDark) 0.14f else 0.06f) else 0f,
                            borderAccent = if (active) MaterialTheme.colorScheme.primary else null,
                            borderAccentStrength = if (active) 0.45f else 0f,
                            onClick = { selectedFilter = category },
                            rippleColor = fg,
                            testTag = "tone_filter_${category.name.lowercase()}",
                            modifier = Modifier.height(48.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Icon(
                                    imageVector = when (category) {
                                        ToneCategory.ALL -> Icons.Rounded.MusicNote
                                        ToneCategory.NOTIFICATION -> Icons.Rounded.NotificationsActive
                                        ToneCategory.ALARM -> Icons.Rounded.Alarm
                                    },
                                    contentDescription = null,
                                    tint = fg,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = label,
                                    style = if (isPureAscii(label)) {
                                        MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = NunitoBodyFamily,
                                            fontSize = 13.5.sp,
                                            lineHeight = 16.sp,
                                            platformStyle = ArtCarePlatformTextStyle,
                                            lineHeightStyle = ArtCareLineHeightStyle
                                        )
                                    } else {
                                        MaterialTheme.typography.labelLarge
                                    },
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                                    color = fg,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                // Song Rows
                if (filteredTones.isEmpty()) {
                    Text(
                        text = upgradeStrings.toneEmptySearch,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp)
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        filteredTones.forEachIndexed { index, tone ->
                            val isSelected = tone.uriString == selectedToneUri ||
                                (selectedToneUri.isBlank() && index == 0)
                            val isPlaying = tone.uriString == playingToneUri
                            ToneRowCard(
                                tone = tone,
                                categoryLabel = if (tone.category == ToneCategory.ALARM) {
                                    upgradeStrings.toneFilterAlarm
                                } else {
                                    upgradeStrings.toneFilterNotification
                                },
                                defaultLabel = upgradeStrings.voiceDefaultBadge,
                                playDesc = if (isPlaying) upgradeStrings.toneTestStopButton else upgradeStrings.voicePlayDesc,
                                isSelected = isSelected,
                                isPlaying = isPlaying,
                                onSelect = { onSelectTone(tone) },
                                onPlayClick = { onPreviewTone(tone) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToneRowCard(
    tone: ReminderTone,
    categoryLabel: String,
    defaultLabel: String,
    playDesc: String,
    isSelected: Boolean,
    isPlaying: Boolean,
    onSelect: () -> Unit,
    onPlayClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = if (isSelected) {
            BorderStroke(1.8.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        },
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onSelect)
            .testTag("tone_row_${tone.category.name.lowercase()}_${tone.title.take(12)}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (tone.category == ToneCategory.ALARM) {
                        Icons.Rounded.Alarm
                    } else {
                        Icons.Rounded.NotificationsActive
                    },
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(19.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = tone.title,
                        style = if (isPureAscii(tone.title)) {
                            MaterialTheme.typography.titleSmall.copy(
                                fontFamily = NunitoBodyFamily,
                                fontSize = 14.sp,
                                lineHeight = 18.sp,
                                platformStyle = ArtCarePlatformTextStyle,
                                lineHeightStyle = ArtCareLineHeightStyle
                            )
                        } else {
                            MaterialTheme.typography.titleSmall
                        },
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = categoryLabel,
                        style = if (isPureAscii(categoryLabel)) {
                            MaterialTheme.typography.labelSmall.copy(
                                fontFamily = NunitoBodyFamily,
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                platformStyle = ArtCarePlatformTextStyle,
                                lineHeightStyle = ArtCareLineHeightStyle
                            )
                        } else {
                            MaterialTheme.typography.labelSmall
                        },
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    if (tone.isDefault) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.height(20.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 7.dp)
                            ) {
                                Text(
                                    text = defaultLabel,
                                    style = if (isPureAscii(defaultLabel)) {
                                        MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = NunitoBodyFamily,
                                            fontSize = 10.5.sp,
                                            lineHeight = 12.sp,
                                            platformStyle = ArtCarePlatformTextStyle,
                                            lineHeightStyle = ArtCareLineHeightStyle
                                        )
                                    } else {
                                        MaterialTheme.typography.labelSmall
                                    },
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Soft3DCircleIconButton(
                icon = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                contentDescription = playDesc,
                onClick = onPlayClick,
                visualSize = 38.dp,
                iconSize = 20.dp,
                iconTint = if (isPlaying) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                tint = if (isPlaying) MaterialTheme.colorScheme.error else if (isSelected) MaterialTheme.colorScheme.primary else null,
                tintStrength = if (isPlaying) 0.08f else if (isSelected) 0.05f else 0f,
                borderAccent = if (isPlaying) MaterialTheme.colorScheme.error else if (isSelected) MaterialTheme.colorScheme.primary else null,
                borderAccentStrength = if (isPlaying) 0.35f else if (isSelected) 0.25f else 0f,
                testTag = "tone_play_${tone.title.take(12)}"
            )
        }
    }
}
