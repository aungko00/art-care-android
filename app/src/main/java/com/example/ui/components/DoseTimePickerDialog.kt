package com.example.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DateKey
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import java.util.Locale

/**
 * Clean clock-dial-only dose time picker dialog localized to the selected app language.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoseTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    language: AppLanguage,
    onConfirm: (hour24: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val baseContext = LocalContext.current
    val baseConfig = LocalConfiguration.current

    val locale = remember(language) { localeForLanguage(language) }
    val localizedConfig = remember(baseConfig, locale) {
        Configuration(baseConfig).apply {
            setLocale(locale)
        }
    }
    val localizedContext = remember(baseContext, localizedConfig) {
        baseContext.createConfigurationContext(localizedConfig)
    }

    val clockState = rememberTimePickerState(
        initialHour = initialHour.coerceIn(0, 23),
        initialMinute = initialMinute.coerceIn(0, 59),
        is24Hour = false
    )

    val liveLocalizedPreview = DateKey.formatTime12(clockState.hour, clockState.minute, language)

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = strings.settingsReminderTime,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = liveLocalizedPreview,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
                    )
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    key(language) {
                        CompositionLocalProvider(
                            LocalConfiguration provides localizedConfig,
                            LocalContext provides localizedContext
                        ) {
                            TimePicker(
                                state = clockState,
                                colors = TimePickerDefaults.colors(
                                    clockDialColor = MaterialTheme.colorScheme.surfaceVariant,
                                    selectorColor = MaterialTheme.colorScheme.primary,
                                    periodSelectorSelectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    periodSelectorSelectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    timeSelectorSelectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    timeSelectorSelectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    timeSelectorUnselectedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    timeSelectorUnselectedContentColor = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                }

                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ArtSecondaryButton(
                        text = strings.settingsCancel,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )
                    ArtPrimaryButton(
                        text = strings.settingsSave,
                        onClick = { onConfirm(clockState.hour, clockState.minute) },
                        testTag = "time_picker_save_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

private fun localeForLanguage(language: AppLanguage): Locale = when (language) {
    AppLanguage.MYANMAR -> Locale("my", "MM")
    AppLanguage.ENGLISH -> Locale("en", "US")
    AppLanguage.THAI -> Locale("th", "TH")
    AppLanguage.CHINESE -> Locale("zh", "CN")
    AppLanguage.JAPANESE -> Locale("ja", "JP")
    AppLanguage.KOREAN -> Locale("ko", "KR")
    AppLanguage.HINDI -> Locale("hi", "IN")
    AppLanguage.FRENCH -> Locale("fr", "FR")
    AppLanguage.SPANISH -> Locale("es", "ES")
    AppLanguage.MALAY -> Locale("ms", "MY")
}
