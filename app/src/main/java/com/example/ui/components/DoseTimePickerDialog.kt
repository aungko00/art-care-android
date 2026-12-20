package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.DateKey
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.extraStringsFor
import com.example.i18n.localizeDigits
import java.util.Locale

/**
 * Reliable, fully localized dose time picker dialog that works cleanly on every screen size.
 * Defaults to tactile Hour / Minute / AM-PM steppers + quick presets, with optional clock dial mode.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DoseTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    language: AppLanguage,
    onConfirm: (hour24: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val extras = remember(language) { extraStringsFor(language) }

    var useClockDial by remember { mutableStateOf(false) }
    var isPm by remember(initialHour) { mutableStateOf(initialHour >= 12) }
    var hour12 by remember(initialHour) {
        mutableIntStateOf(
            when {
                initialHour == 0 -> 12
                initialHour > 12 -> initialHour - 12
                else -> initialHour
            }
        )
    }
    var minute by remember(initialMinute) { mutableIntStateOf(initialMinute) }

    val clockState = rememberTimePickerState(
        initialHour = toHour24(hour12, isPm),
        initialMinute = minute,
        is24Hour = false
    )

    val selectedHour24 = if (useClockDial) clockState.hour else toHour24(hour12, isPm)
    val selectedMinute = if (useClockDial) clockState.minute else minute

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.settingsReminderTime,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (useClockDial) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        TimePicker(state = clockState)
                    }
                } else {
                    // Big live localized preview
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = DateKey.formatTime12(selectedHour24, selectedMinute, language),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 14.dp, horizontal = 12.dp)
                        )
                    }

                    // Hour / Minute / AM-PM steppers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StepperColumn(
                            label = extras.hourLabel,
                            valueText = String.format(Locale.US, "%02d", hour12).localizeDigits(language),
                            onIncrement = { hour12 = if (hour12 >= 12) 1 else hour12 + 1 },
                            onDecrement = { hour12 = if (hour12 <= 1) 12 else hour12 - 1 },
                            incTag = "time_hour_inc",
                            decTag = "time_hour_dec",
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = ":",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 18.dp)
                        )
                        StepperColumn(
                            label = extras.minuteLabel,
                            valueText = String.format(Locale.US, "%02d", minute).localizeDigits(language),
                            onIncrement = { minute = (minute + 5) % 60 },
                            onDecrement = { minute = (minute - 5 + 60) % 60 },
                            incTag = "time_min_inc",
                            decTag = "time_min_dec",
                            modifier = Modifier.weight(1f)
                        )
                        // AM / PM Toggle Column
                        Column(
                            modifier = Modifier
                                .padding(top = 20.dp)
                                .width(72.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PeriodPill(
                                label = extras.am,
                                selected = !isPm,
                                onClick = { isPm = false },
                                testTag = "time_am_button"
                            )
                            PeriodPill(
                                label = extras.pm,
                                selected = isPm,
                                onClick = { isPm = true },
                                testTag = "time_pm_button"
                            )
                        }
                    }

                    // Quick 1-minute fine tune chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(-1, 1).forEach { delta ->
                            TextButton(
                                onClick = { minute = (minute + delta + 60) % 60 },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .padding(horizontal = 4.dp)
                            ) {
                                val sign = if (delta > 0) "+" else ""
                                Text(
                                    text = "$sign${delta.localizeDigits(language)} ${strings.settingsMinutesUnit}",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }

                    // Quick presets
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = extras.quickPresets,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        val presets = listOf(7 to 0, 8 to 0, 12 to 0, 19 to 0, 20 to 0, 21 to 0, 22 to 0)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            presets.forEach { (ph, pm) ->
                                val active = selectedHour24 == ph && selectedMinute == pm
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            isPm = ph >= 12
                                            hour12 = when {
                                                ph == 0 -> 12
                                                ph > 12 -> ph - 12
                                                else -> ph
                                            }
                                            minute = pm
                                        }
                                        .testTag("time_preset_${ph}_$pm")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = DateKey.formatTime12(ph, pm, language),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (active) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Switch between quick stepper & clock dial
                TextButton(
                    onClick = {
                        if (useClockDial) {
                            isPm = clockState.hour >= 12
                            hour12 = when {
                                clockState.hour == 0 -> 12
                                clockState.hour > 12 -> clockState.hour - 12
                                else -> clockState.hour
                            }
                            minute = clockState.minute
                        }
                        useClockDial = !useClockDial
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = if (useClockDial) Icons.Rounded.Tune else Icons.Rounded.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (useClockDial) extras.useQuickPicker else extras.useClockDial,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedHour24, selectedMinute) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("time_picker_save_button")
            ) {
                Text(strings.settingsSave)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(strings.settingsCancel)
            }
        }
    )
}

@Composable
private fun StepperColumn(
    label: String,
    valueText: String,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    incTag: String,
    decTag: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier.testTag(incTag)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Increase $label",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
                IconButton(
                    onClick = onDecrement,
                    modifier = Modifier.testTag(decTag)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Decrease $label",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun PeriodPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

private fun toHour24(hour12: Int, isPm: Boolean): Int = when {
    !isPm && hour12 == 12 -> 0
    !isPm -> hour12
    isPm && hour12 == 12 -> 12
    else -> hour12 + 12
}
