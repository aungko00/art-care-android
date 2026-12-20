package com.example.i18n

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

@Immutable
data class AppStrings(
    val appTitle: String,
    val tabToday: String,
    val tabCalendar: String,
    val tabSettings: String,
    val greetingMorning: String,
    val greetingAfternoon: String,
    val greetingEvening: String,
    val dailyDoseLabel: String,
    val onceDailyBadge: String,
    val scheduledAtPrefix: String,
    val statusTaken: String,
    val statusPending: String,
    val statusMissed: String,
    val statusFuture: String,
    val confirmDoseButton: String,
    val doseConfirmedTitle: String,
    val doseConfirmedSubtitle: String,
    val confirmedAtLabel: String,
    val undoDoseButton: String,
    val pendingBannerTitle: String,
    val pendingBannerBody: String,
    val statStreak: String,
    val statDaysUnit: String,
    val statAdherence30: String,
    val statMonthlyRate: String,
    val statTakenCount: String,
    val statMissedCount: String,
    val last7DaysTitle: String,
    val viewCalendarLink: String,
    val jumpToToday: String,
    val monthNames: List<String>,
    val weekdayShort: List<String>,
    val legendTaken: String,
    val legendMissed: String,
    val legendPending: String,
    val dayDetailMarkTaken: String,
    val dayDetailMarkMissed: String,
    val dayDetailClear: String,
    val dayDetailNoteLabel: String,
    val dayDetailNoteHint: String,
    val dayDetailSave: String,
    val dayDetailClose: String,
    val dayDetailFutureHint: String,
    val settingsSectionReminder: String,
    val settingsSectionNotification: String,
    val settingsSectionGeneral: String,
    val settingsEnableReminder: String,
    val settingsEnableReminderDesc: String,
    val settingsReminderTime: String,
    val settingsMedicationName: String,
    val settingsMedicationNameHint: String,
    val settingsPersistentTitle: String,
    val settingsPersistentDesc: String,
    val settingsSound: String,
    val settingsVibration: String,
    val settingsSnooze: String,
    val settingsMinutesUnit: String,
    val settingsTestNotification: String,
    val settingsTestNotificationSent: String,
    val settingsLanguage: String,
    val settingsPrivacyTitle: String,
    val settingsPrivacyBody: String,
    val settingsResetData: String,
    val settingsResetTitle: String,
    val settingsResetMessage: String,
    val settingsResetConfirm: String,
    val settingsCancel: String,
    val settingsSave: String,
    val permissionTitle: String,
    val permissionBody: String,
    val permissionAllowButton: String,
    val exactAlarmTitle: String,
    val exactAlarmBody: String,
    val exactAlarmAllowButton: String,
    val notifChannelName: String,
    val notifChannelDesc: String,
    val notifTitle: String,
    val notifBody: String,
    val notifActionTaken: String,
    val notifActionSnooze: String,
    val notifPersistentTag: String,
    val toastDoseSaved: String,
    val toastDoseUndone: String,
    val toastNoteSaved: String,
    val toastTimeUpdated: String,
    val toastDataCleared: String,
    val toastSnoozed: String,
    val reminderOffBanner: String,
    val emptyHistoryTip: String
)

val LocalAppStrings = staticCompositionLocalOf { stringsFor(AppLanguage.MYANMAR) }

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.MYANMAR -> myanmarStrings()
    AppLanguage.ENGLISH -> englishStrings()
    AppLanguage.THAI -> thaiStrings()
    AppLanguage.CHINESE -> chineseStrings()
    AppLanguage.JAPANESE -> japaneseStrings()
    AppLanguage.KOREAN -> koreanStrings()
    AppLanguage.HINDI -> hindiStrings()
    AppLanguage.FRENCH -> frenchStrings()
    AppLanguage.SPANISH -> spanishStrings()
    AppLanguage.MALAY -> malayStrings()
}
