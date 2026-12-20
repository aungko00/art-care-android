package com.example.data

import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.i18n.extraStringsFor
import com.example.i18n.localizeDigits
import java.util.Calendar
import java.util.Locale

/**
 * Lightweight API-24-safe calendar date key formatted as YYYY-MM-DD.
 * Avoids java.time dependencies when core library desugaring is disabled.
 */
data class DateKey(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) : Comparable<DateKey> {

    val key: String
        get() = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    override fun compareTo(other: DateKey): Int = compareValuesBy(
        this,
        other,
        { it.year },
        { it.month },
        { it.day }
    )

    fun toCalendar(): Calendar = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month - 1)
        set(Calendar.DAY_OF_MONTH, day)
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    fun plusDays(days: Int): DateKey {
        val cal = toCalendar()
        cal.add(Calendar.DAY_OF_YEAR, days)
        return fromCalendar(cal)
    }

    fun dayOfWeekIndex(): Int {
        // 0 = Sunday, 6 = Saturday
        return toCalendar().get(Calendar.DAY_OF_WEEK) - 1
    }

    fun formatReadable(strings: AppStrings, language: AppLanguage = AppLanguage.MYANMAR): String {
        val monthName = strings.monthNames.getOrElse(month - 1) { month.toString() }
        val weekday = strings.weekdayShort.getOrElse(dayOfWeekIndex()) { "" }
        val dayStr = day.localizeDigits(language)
        val yearStr = year.localizeDigits(language)
        val dateBody = when (language) {
            AppLanguage.CHINESE, AppLanguage.JAPANESE -> "${yearStr}年 $monthName${dayStr}日"
            AppLanguage.KOREAN -> "${yearStr}년 $monthName ${dayStr}일"
            else -> "$dayStr $monthName $yearStr"
        }
        return if (weekday.isNotEmpty()) "$weekday, $dateBody" else dateBody
    }

    companion object {
        fun today(): DateKey = fromCalendar(Calendar.getInstance())

        fun fromCalendar(cal: Calendar): DateKey = DateKey(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )

        fun parse(key: String): DateKey? {
            val parts = key.split("-")
            if (parts.size != 3) return null
            val y = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            val d = parts[2].toIntOrNull() ?: return null
            if (m !in 1..12 || d !in 1..31) return null
            return DateKey(y, m, d)
        }

        fun daysInMonth(year: Int, month: Int): Int {
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, 1)
            }
            return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        }

        fun firstDayOfWeekIndex(year: Int, month: Int): Int {
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, 1)
            }
            return cal.get(Calendar.DAY_OF_WEEK) - 1
        }

        fun formatMonthYear(
            year: Int,
            month: Int,
            strings: AppStrings,
            language: AppLanguage
        ): String {
            val monthName = strings.monthNames.getOrElse(month - 1) { month.toString() }
            val yearStr = year.localizeDigits(language)
            return when (language) {
                AppLanguage.CHINESE, AppLanguage.JAPANESE -> "${yearStr}年 $monthName"
                AppLanguage.KOREAN -> "${yearStr}년 $monthName"
                else -> "$monthName $yearStr"
            }
        }

        fun formatTime24(hour: Int, minute: Int, language: AppLanguage = AppLanguage.ENGLISH): String =
            String.format(Locale.US, "%02d:%02d", hour, minute).localizeDigits(language)

        fun formatTime12(
            hour: Int,
            minute: Int,
            language: AppLanguage = AppLanguage.MYANMAR
        ): String {
            val extras = extraStringsFor(language)
            val period = if (language == AppLanguage.MYANMAR) {
                when (hour) {
                    in 5..11 -> "မနက်"
                    in 12..15 -> "နေ့လယ်"
                    in 16..18 -> "ညနေ"
                    else -> "ည"
                }
            } else {
                if (hour < 12) extras.am else extras.pm
            }
            val h12 = when {
                hour == 0 -> 12
                hour > 12 -> hour - 12
                else -> hour
            }
            val numeric = String.format(Locale.US, "%d:%02d", h12, minute).localizeDigits(language)
            return when (language) {
                AppLanguage.MYANMAR,
                AppLanguage.CHINESE,
                AppLanguage.JAPANESE,
                AppLanguage.KOREAN -> "$period $numeric"
                else -> "$numeric $period"
            }
        }

        fun formatMillisTime(
            millis: Long,
            language: AppLanguage = AppLanguage.MYANMAR
        ): String {
            val cal = Calendar.getInstance().apply { timeInMillis = millis }
            return formatTime12(
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                language
            )
        }

        fun monthPrefix(year: Int, month: Int): String =
            String.format(Locale.US, "%04d-%02d-", year, month)

        fun shiftMonth(year: Int, month: Int, deltaMonths: Int): Pair<Int, Int> {
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, deltaMonths)
            }
            return cal.get(Calendar.YEAR) to (cal.get(Calendar.MONTH) + 1)
        }
    }
}
