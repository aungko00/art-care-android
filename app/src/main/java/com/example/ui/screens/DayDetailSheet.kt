package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DateKey
import com.example.data.DoseRecord
import com.example.data.DoseStatus
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.components.ArtPrimaryButton
import com.example.ui.components.ArtSecondaryButton
import com.example.ui.components.Soft3DPillSurface
import com.example.ui.components.hoverScaleAndCursor
import com.example.ui.components.isArtDarkTheme
import com.example.ui.components.rememberHoverPressState
import com.example.ui.theme.statusColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailSheet(
    dateKey: DateKey,
    today: DateKey,
    language: AppLanguage,
    existingRecord: DoseRecord?,
    onSave: (DoseStatus, String) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val statusColors = MaterialTheme.statusColors
    val isFuture = dateKey > today
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedStatus by remember(dateKey, existingRecord) {
        mutableStateOf(existingRecord?.parsedStatus ?: DoseStatus.TAKEN)
    }
    var noteText by remember(dateKey, existingRecord) {
        mutableStateOf(existingRecord?.note.orEmpty())
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = dateKey.formatReadable(strings, language),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                existingRecord?.confirmedAtMillis?.let { millis ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = statusColors.takenFg,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${strings.confirmedAtLabel}: ${DateKey.formatMillisTime(millis, language)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = statusColors.takenFg,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            if (isFuture) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = strings.dayDetailFutureHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                ArtSecondaryButton(
                    text = strings.dayDetailClose,
                    onClick = onDismiss
                )
            } else {
                // Status selector pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatusChoiceCard(
                        selected = selectedStatus == DoseStatus.TAKEN,
                        label = strings.dayDetailMarkTaken,
                        icon = Icons.Rounded.CheckCircle,
                        activeBg = statusColors.takenFg,
                        activeFg = if (statusColors.takenFg.luminance() > 0.45f) Color(0xFF062619) else Color.White,
                        activeBorder = statusColors.takenFg,
                        onClick = { selectedStatus = DoseStatus.TAKEN },
                        testTag = "sheet_mark_taken",
                        modifier = Modifier.weight(1f)
                    )
                    StatusChoiceCard(
                        selected = selectedStatus == DoseStatus.MISSED,
                        label = strings.dayDetailMarkMissed,
                        icon = Icons.Rounded.Close,
                        activeBg = statusColors.missedFg,
                        activeFg = if (statusColors.missedFg.luminance() > 0.45f) Color(0xFF330A13) else Color.White,
                        activeBorder = statusColors.missedFg,
                        onClick = { selectedStatus = DoseStatus.MISSED },
                        testTag = "sheet_mark_missed",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Personal Note input
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { if (it.length <= 160) noteText = it },
                    label = { Text(strings.dayDetailNoteLabel) },
                    placeholder = { Text(strings.dayDetailNoteHint) },
                    singleLine = false,
                    maxLines = 3,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sheet_note_input")
                )

                // Action buttons
                ArtPrimaryButton(
                    text = strings.dayDetailSave,
                    icon = Icons.Rounded.CheckCircle,
                    onClick = { onSave(selectedStatus, noteText) },
                    testTag = "sheet_save_button"
                )

                if (existingRecord != null) {
                    val delInk = MaterialTheme.colorScheme.error
                    Soft3DPillSurface(
                        shape = RoundedCornerShape(50),
                        elevation = 4.dp,
                        borderWidth = 1.4.dp,
                        tint = delInk,
                        tintStrength = 0.045f,
                        borderAccent = delInk,
                        borderAccentStrength = 0.22f,
                        onClick = onDelete,
                        rippleColor = delInk,
                        testTag = "sheet_delete_button",
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = delInk,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.dayDetailClear,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = delInk
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusChoiceCard(
    selected: Boolean,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    activeBg: Color,
    activeFg: Color,
    activeBorder: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val isDark = isArtDarkTheme()
    val hover = rememberHoverPressState(hoverScale = 1.02f, pressScale = 0.97f)
    val fgColor = if (selected) {
        if (isDark && activeBorder.luminance() < 0.35f) Color.White else activeBorder
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Soft3DPillSurface(
        modifier = modifier
            .heightIn(min = 54.dp)
            .hoverScaleAndCursor(hover),
        shape = RoundedCornerShape(50),
        elevation = if (selected) 6.dp else 3.dp,
        borderWidth = if (selected) 1.9.dp else 1.3.dp,
        tint = if (selected) activeBorder else null,
        tintStrength = if (selected) (if (isDark) 0.12f else 0.06f) else 0f,
        borderAccent = if (selected) activeBorder else null,
        borderAccentStrength = if (selected) 0.65f else 0f,
        onClick = onClick,
        rippleColor = fgColor,
        testTag = testTag
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = fgColor,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
            )
        }
    }
}
