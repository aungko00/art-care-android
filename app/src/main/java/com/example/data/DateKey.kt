package com.example.data

import com.example.i18n.AppStrings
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

    fun formatReadable(strings: AppStrings): String {
        val monthName = strings.monthNames.getOrElse(month - 1) { month.toString() }
        val weekday = strings.weekdayShort.getOrElse(dayOfWeekIndex()) { "" }
        return if (weekday.isNotEmpty()) "$weekday, $day $monthName $year" else "$day $monthName $year"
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

        fun formatTime24(hour: Int, minute: Int): String =
            String.format(Locale.US, "%02d:%02d", hour, minute)

        fun formatTime12(hour: Int, minute: Int): String {
            val period = if (hour < 12) "AM" else "PM"
            val h12 = when {
                hour == 0 -> 12
                hour > 12 -> hour - 12
                else -> hour
            }
            return String.format(Locale.US, "%d:%02d %s", h12, minute, period)
        }

        fun formatMillisTime(millis: Long): String {
            val cal = Calendar.getInstance().apply { timeInMillis = millis }
            return formatTime12(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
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
