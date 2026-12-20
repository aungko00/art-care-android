package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ArtCareApplication
import com.example.data.DateKey
import com.example.data.DoseRecord
import com.example.data.DoseStatus
import com.example.data.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.stringsFor
import com.example.reminder.AlarmScheduler
import com.example.reminder.NotificationHelper
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class AppTab {
    TODAY,
    CALENDAR,
    SETTINGS
}

data class MonthStats(
    val takenCount: Int = 0,
    val missedCount: Int = 0,
    val adherencePercent: Int? = null
)

data class ArtCareUiState(
    val selectedTab: AppTab = AppTab.TODAY,
    val settings: UserSettings = UserSettings(),
    val recordsByDate: Map<String, DoseRecord> = emptyMap(),
    val today: DateKey = DateKey.today(),
    val currentHour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
    val visibleYear: Int = DateKey.today().year,
    val visibleMonth: Int = DateKey.today().month,
    val selectedSheetDate: DateKey? = null,
    val hasNotificationPermission: Boolean = true,
    val canScheduleExactAlarms: Boolean = true,
    val isActiveNotificationShowing: Boolean = false,
    val currentStreak: Int = 0,
    val adherence30Days: Int? = null,
    val monthStats: MonthStats = MonthStats(),
    val last7Days: List<DateKey> = emptyList()
) {
    val todayRecord: DoseRecord?
        get() = recordsByDate[today.key]

    val isTodayTaken: Boolean
        get() = todayRecord?.parsedStatus == DoseStatus.TAKEN
}

private data class LocalNavState(
    val selectedTab: AppTab = AppTab.TODAY,
    val visibleYear: Int = DateKey.today().year,
    val visibleMonth: Int = DateKey.today().month,
    val selectedSheetDate: DateKey? = null,
    val hasNotificationPermission: Boolean = true,
    val canScheduleExactAlarms: Boolean = true,
    val isActiveNotificationShowing: Boolean = false,
    val currentHour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
    val todaySnapshot: DateKey = DateKey.today()
)

class MedicationViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as ArtCareApplication
    private val doseRepo = app.doseRepository
    private val settingsRepo = app.settingsRepository

    private val navState = MutableStateFlow(
        LocalNavState(
            hasNotificationPermission = NotificationHelper.hasNotificationPermission(application),
            canScheduleExactAlarms = AlarmScheduler.canScheduleExactAlarms(application),
            isActiveNotificationShowing = safeIsNotificationActive(application),
            currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
            todaySnapshot = DateKey.today()
        )
    )

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    val uiState: StateFlow<ArtCareUiState> = combine(
        doseRepo.allRecords,
        settingsRepo.settingsFlow,
        navState
    ) { records, settings, nav ->
        val today = nav.todaySnapshot
        val map = records.associateBy { it.dateKey }
        val streak = computeStreak(map, today)
        val adherence30 = computeRollingAdherence(map, today, days = 30)
        val monthStats = computeMonthStats(map, nav.visibleYear, nav.visibleMonth)
        val last7 = (-6..0).map { today.plusDays(it) }

        ArtCareUiState(
            selectedTab = nav.selectedTab,
            settings = settings,
            recordsByDate = map,
            today = today,
            currentHour = nav.currentHour,
            visibleYear = nav.visibleYear,
            visibleMonth = nav.visibleMonth,
            selectedSheetDate = nav.selectedSheetDate,
            hasNotificationPermission = nav.hasNotificationPermission,
            canScheduleExactAlarms = nav.canScheduleExactAlarms,
            isActiveNotificationShowing = nav.isActiveNotificationShowing,
            currentStreak = streak,
            adherence30Days = adherence30,
            monthStats = monthStats,
            last7Days = last7
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ArtCareUiState(
            hasNotificationPermission = NotificationHelper.hasNotificationPermission(application),
            canScheduleExactAlarms = AlarmScheduler.canScheduleExactAlarms(application),
            isActiveNotificationShowing = safeIsNotificationActive(application),
            last7Days = (-6..0).map { DateKey.today().plusDays(it) }
        )
    )

    init {
        viewModelScope.launch {
            val settings = settingsRepo.getCurrentSettings()
            NotificationHelper.ensureChannels(app, settings)
            if (settings.isReminderEnabled) {
                AlarmScheduler.scheduleDailyReminder(
                    app,
                    settings.reminderHour,
                    settings.reminderMinute
                )
            }
        }
    }

    fun refreshClockAndPermissions() {
        navState.value = navState.value.copy(
            hasNotificationPermission = NotificationHelper.hasNotificationPermission(app),
            canScheduleExactAlarms = AlarmScheduler.canScheduleExactAlarms(app),
            isActiveNotificationShowing = safeIsNotificationActive(app),
            currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
            todaySnapshot = DateKey.today()
        )
    }

    fun refreshClockOnly() {
        val nowHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val nowToday = DateKey.today()
        if (nowHour != navState.value.currentHour || nowToday != navState.value.todaySnapshot) {
            navState.value = navState.value.copy(
                currentHour = nowHour,
                todaySnapshot = nowToday
            )
        }
    }

    fun selectTab(tab: AppTab) {
        navState.value = navState.value.copy(selectedTab = tab)
    }

    fun prevMonth() {
        val (y, m) = DateKey.shiftMonth(navState.value.visibleYear, navState.value.visibleMonth, -1)
        navState.value = navState.value.copy(visibleYear = y, visibleMonth = m)
    }

    fun nextMonth() {
        val (y, m) = DateKey.shiftMonth(navState.value.visibleYear, navState.value.visibleMonth, 1)
        navState.value = navState.value.copy(visibleYear = y, visibleMonth = m)
    }

    fun jumpToToday() {
        val today = DateKey.today()
        navState.value = navState.value.copy(visibleYear = today.year, visibleMonth = today.month)
    }

    fun openDaySheet(date: DateKey) {
        navState.value = navState.value.copy(selectedSheetDate = date)
    }

    fun closeDaySheet() {
        navState.value = navState.value.copy(selectedSheetDate = null)
    }

    fun confirmTodayTaken() {
        viewModelScope.launch {
            val settings = settingsRepo.getCurrentSettings()
            val today = DateKey.today()
            doseRepo.markTaken(
                dateKey = today.key,
                scheduledHour = settings.reminderHour,
                scheduledMinute = settings.reminderMinute,
                confirmedAtMillis = System.currentTimeMillis()
            )
            AlarmScheduler.cancelSnooze(app)
            NotificationHelper.cancelReminder(app)
            if (settings.isReminderEnabled) {
                AlarmScheduler.scheduleDailyReminder(
                    app,
                    settings.reminderHour,
                    settings.reminderMinute,
                    forceTomorrow = true
                )
            }
            refreshClockAndPermissions()
            _toastMessage.emit(stringsFor(settings.language).toastDoseSaved)
        }
    }

    fun undoTodayDose() {
        viewModelScope.launch {
            val settings = settingsRepo.getCurrentSettings()
            doseRepo.deleteRecord(DateKey.today().key)
            if (settings.isReminderEnabled) {
                AlarmScheduler.scheduleDailyReminder(
                    app,
                    settings.reminderHour,
                    settings.reminderMinute
                )
            }
            refreshClockAndPermissions()
            _toastMessage.emit(stringsFor(settings.language).toastDoseUndone)
        }
    }

    fun saveDayEntry(date: DateKey, status: DoseStatus, note: String) {
        viewModelScope.launch {
            val settings = settingsRepo.getCurrentSettings()
            doseRepo.saveEntry(
                dateKey = date.key,
                status = status,
                scheduledHour = settings.reminderHour,
                scheduledMinute = settings.reminderMinute,
                note = note
            )
            if (date == DateKey.today() && status == DoseStatus.TAKEN) {
                AlarmScheduler.cancelSnooze(app)
                NotificationHelper.cancelReminder(app)
                if (settings.isReminderEnabled) {
                    AlarmScheduler.scheduleDailyReminder(
                        app,
                        settings.reminderHour,
                        settings.reminderMinute,
                        forceTomorrow = true
                    )
                }
            }
            refreshClockAndPermissions()
            closeDaySheet()
            _toastMessage.emit(stringsFor(settings.language).toastNoteSaved)
        }
    }

    fun deleteDayEntry(date: DateKey) {
        viewModelScope.launch {
            val settings = settingsRepo.getCurrentSettings()
            doseRepo.deleteRecord(date.key)
            refreshClockAndPermissions()
            closeDaySheet()
            _toastMessage.emit(stringsFor(settings.language).toastDoseUndone)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            settingsRepo.setLanguage(language)
            val updated = settingsRepo.getCurrentSettings()
            NotificationHelper.ensureChannels(app, updated)
            if (safeIsNotificationActive(app)) {
                NotificationHelper.showPersistentReminder(
                    context = app,
                    settings = updated,
                    isTest = false,
                    isRepost = true
                )
            }
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsRepo.setReminderTime(hour, minute)
            val updated = settingsRepo.getCurrentSettings()
            if (updated.isReminderEnabled) {
                AlarmScheduler.scheduleDailyReminder(app, hour, minute)
            }
            _toastMessage.emit(stringsFor(updated.language).toastTimeUpdated)
        }
    }

    fun setReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setReminderEnabled(enabled)
            val updated = settingsRepo.getCurrentSettings()
            if (enabled) {
                AlarmScheduler.scheduleDailyReminder(
                    app,
                    updated.reminderHour,
                    updated.reminderMinute
                )
            } else {
                AlarmScheduler.cancelAll(app)
                NotificationHelper.cancelReminder(app)
            }
            refreshClockAndPermissions()
        }
    }

    fun setMedicationLabel(label: String) {
        viewModelScope.launch {
            settingsRepo.setMedicationLabel(label)
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setSoundEnabled(enabled)
            NotificationHelper.ensureChannels(app, settingsRepo.getCurrentSettings())
        }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setVibrationEnabled(enabled)
            NotificationHelper.ensureChannels(app, settingsRepo.getCurrentSettings())
        }
    }

    fun setSnoozeMinutes(minutes: Int) {
        viewModelScope.launch {
            settingsRepo.setSnoozeMinutes(minutes)
        }
    }

    fun sendTestNotification() {
        viewModelScope.launch {
            val settings = settingsRepo.getCurrentSettings()
            if (!NotificationHelper.hasNotificationPermission(app)) {
                refreshClockAndPermissions()
                _toastMessage.emit(stringsFor(settings.language).permissionTitle)
                return@launch
            }
            NotificationHelper.showPersistentReminder(
                context = app,
                settings = settings,
                isTest = true,
                isRepost = false
            )
            refreshClockAndPermissions()
            _toastMessage.emit(stringsFor(settings.language).settingsTestNotificationSent)
        }
    }

    fun clearAllRecords() {
        viewModelScope.launch {
            val settings = settingsRepo.getCurrentSettings()
            doseRepo.clearAll()
            refreshClockAndPermissions()
            _toastMessage.emit(stringsFor(settings.language).toastDataCleared)
        }
    }

    private fun safeIsNotificationActive(appCtx: Application): Boolean {
        return try {
            NotificationHelper.isReminderCurrentlyActive(appCtx)
        } catch (_: Exception) {
            false
        }
    }

    private fun computeStreak(map: Map<String, DoseRecord>, today: DateKey): Int {
        var streak = 0
        var cursor = if (map[today.key]?.parsedStatus == DoseStatus.TAKEN) {
            today
        } else {
            today.plusDays(-1)
        }
        while (map[cursor.key]?.parsedStatus == DoseStatus.TAKEN) {
            streak++
            cursor = cursor.plusDays(-1)
        }
        return streak
    }

    private fun computeRollingAdherence(
        map: Map<String, DoseRecord>,
        today: DateKey,
        days: Int
    ): Int? {
        var taken = 0
        var recorded = 0
        for (offset in -(days - 1)..0) {
            val key = today.plusDays(offset).key
            val rec = map[key] ?: continue
            recorded++
            if (rec.parsedStatus == DoseStatus.TAKEN) taken++
        }
        return if (recorded == 0) null else ((taken * 100f) / recorded).toInt()
    }

    private fun computeMonthStats(
        map: Map<String, DoseRecord>,
        year: Int,
        month: Int
    ): MonthStats {
        val prefix = DateKey.monthPrefix(year, month)
        var taken = 0
        var missed = 0
        map.forEach { (key, record) ->
            if (key.startsWith(prefix)) {
                if (record.parsedStatus == DoseStatus.TAKEN) taken++ else missed++
            }
        }
        val total = taken + missed
        return MonthStats(
            takenCount = taken,
            missedCount = missed,
            adherencePercent = if (total == 0) null else ((taken * 100f) / total).toInt()
        )
    }
}
