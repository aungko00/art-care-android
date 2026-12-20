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
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import com.example.ui.components.hoverScaleAndCursor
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
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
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
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sheet_note_input")
                )

                // Action buttons
                ArtPrimaryButton(
                    text = strings.dayDetailSave,
                    icon = Icons.Rounded.CheckCircle,
                    containerColor = if (selectedStatus == DoseStatus.TAKEN) statusColors.takenFg else MaterialTheme.colorScheme.primary,
                    contentColor = if (selectedStatus == DoseStatus.TAKEN && statusColors.takenFg.luminance() > 0.45f) {
                        Color(0xFF062619)
                    } else {
                        Color.White
                    },
                    onClick = { onSave(selectedStatus, noteText) },
                    testTag = "sheet_save_button"
                )

                if (existingRecord != null) {
                    TextButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("sheet_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.dayDetailClear,
                            color = MaterialTheme.colorScheme.error
                        )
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
    val hover = rememberHoverPressState(hoverScale = 1.03f, pressScale = 0.96f)
    Surface(
        modifier = modifier
            .heightIn(min = 56.dp)
            .hoverScaleAndCursor(hover)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = hover.interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) activeBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) activeBorder else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) activeFg else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) activeFg else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}
