package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.i18n.AppLanguage
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.artCareDataStore: DataStore<Preferences> by preferencesDataStore(name = "art_care_prefs")

data class UserSettings(
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val isReminderEnabled: Boolean = true,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val medicationLabel: String = "ART",
    val snoozeMinutes: Int = 5,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.SOFT_INDIGO,
    val voiceReminderEnabled: Boolean = true,
    val voiceLanguageCode: String = AppLanguage.ENGLISH.code,
    val selectedVoiceId: String = "female_warm",
    val selectedToneUri: String = "",
    val selectedToneTitle: String = "",
    val skippedVersionTag: String = "",
    val cachedReleasesJson: String = "",
    val snoozeUsedDate: String = ""
) {
    val voiceLanguage: AppLanguage
        get() = AppLanguage.fromCode(voiceLanguageCode)
}

class SettingsRepository(private val context: Context) {

    private object Keys {
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val MEDICATION_LABEL = stringPreferencesKey("medication_label")
        val SNOOZE_MINUTES = intPreferencesKey("snooze_minutes")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val VOICE_REMINDER_ENABLED = booleanPreferencesKey("voice_reminder_enabled")
        val VOICE_LANGUAGE_CODE = stringPreferencesKey("voice_language_code")
        val SELECTED_VOICE_ID = stringPreferencesKey("selected_voice_id")
        val SELECTED_TONE_URI = stringPreferencesKey("selected_tone_uri")
        val SELECTED_TONE_TITLE = stringPreferencesKey("selected_tone_title")
        val SKIPPED_VERSION_TAG = stringPreferencesKey("skipped_version_tag")
        val CACHED_RELEASES_JSON = stringPreferencesKey("cached_releases_json")
        val SNOOZE_USED_DATE = stringPreferencesKey("snooze_used_date")
    }

    val settingsFlow: Flow<UserSettings> = context.artCareDataStore.data.map { prefs ->
        val uiLang = AppLanguage.fromCode(prefs[Keys.LANGUAGE_CODE])
        UserSettings(
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 20,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0,
            isReminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: true,
            language = uiLang,
            medicationLabel = prefs[Keys.MEDICATION_LABEL] ?: "ART",
            snoozeMinutes = if (prefs[Keys.SNOOZE_MINUTES] == 10) 10 else 5,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            vibrationEnabled = true,
            themeMode = AppThemeMode.fromId(prefs[Keys.THEME_MODE]),
            voiceReminderEnabled = prefs[Keys.VOICE_REMINDER_ENABLED] ?: true,
            voiceLanguageCode = prefs[Keys.VOICE_LANGUAGE_CODE] ?: AppLanguage.ENGLISH.code,
            selectedVoiceId = prefs[Keys.SELECTED_VOICE_ID] ?: "female_warm",
            selectedToneUri = prefs[Keys.SELECTED_TONE_URI] ?: "",
            selectedToneTitle = prefs[Keys.SELECTED_TONE_TITLE] ?: "",
            skippedVersionTag = prefs[Keys.SKIPPED_VERSION_TAG] ?: "",
            cachedReleasesJson = prefs[Keys.CACHED_RELEASES_JSON] ?: "",
            snoozeUsedDate = prefs[Keys.SNOOZE_USED_DATE] ?: ""
        )
    }

    suspend fun getCurrentSettings(): UserSettings = settingsFlow.first()

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.artCareDataStore.edit { prefs ->
            prefs[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setReminderEnabled(enabled: Boolean) {
        context.artCareDataStore.edit { prefs ->
            prefs[Keys.REMINDER_ENABLED] = enabled
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.artCareDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_CODE] = language.code
        }
    }

    suspend fun setMedicationLabel(label: String) {
        context.artCareDataStore.edit { prefs ->
            prefs[Keys.MEDICATION_LABEL] = label.trim().ifEmpty { "ART" }
        }
    }

    suspend fun setSnoozeMinutes(minutes: Int) {
        context.artCareDataStore.edit { prefs ->
            prefs[Keys.SNOOZE_MINUTES] = if (minutes >= 10) 10 else 5
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.artCareDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        // Vibration is permanently locked ON for safety
        context.artCareDataStore.edit { prefs ->
            prefs[Keys.VIBRATION_ENABLED] = true
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.artCareDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.id
        }
    }

    suspend fun setVoiceReminderEnabled(enabled: Boolean) {
        context.artCareDataStore.edit { prefs ->
            prefs[Keys.VOICE_REMINDER_ENABLED] = enabled
        }
    }

    suspend fun setVoiceLanguage(language: AppLanguage) {
        context.artCareDataStore.edit { prefs ->
            prefs[Keys.VOICE_LANGUAGE_CODE] = language.code
        }
    }

    suspend fun setSelectedVoiceId(voiceId: String) {
        context.artCareDataStore.edit { prefs ->
            prefs[Keys.SELECTED_VOICE_ID] = voiceId
        }
    }

    suspend fun setSelectedTone(uriString: String, title: String) {
        context.artCareDataStore.edit { prefs ->
            prefs[Keys.SELECTED_TONE_URI] = uriString
            prefs[Keys.SELECTED_TONE_TITLE] = title
        }
    }

    suspend fun setSkippedVersionTag(tag: String) {
        context.artCareDataStore.edit { prefs ->
            prefs[Keys.SKIPPED_VERSION_TAG] = tag
        }
    }

    suspend fun setCachedReleasesJson(json: String) {
        context.artCareDataStore.edit { prefs ->
            prefs[Keys.CACHED_RELEASES_JSON] = json
        }
    }

    suspend fun setSnoozeUsedDate(dateKey: String) {
        context.artCareDataStore.edit { prefs ->
            prefs[Keys.SNOOZE_USED_DATE] = dateKey
        }
    }
}
