package com.example.model

import java.util.Calendar
import java.util.Locale

data class YearMonthKey(
    val year: Int,
    val month: Int, // 1..12
) : Comparable<YearMonthKey> {
    override fun compareTo(other: YearMonthKey): Int =
        if (year != other.year) year.compareTo(other.year) else month.compareTo(other.month)

    fun plusMonths(delta: Int): YearMonthKey {
        val total = year * 12 + (month - 1) + delta
        val newYear = Math.floorDiv(total, 12)
        val newMonth = Math.floorMod(total, 12) + 1
        return YearMonthKey(newYear, newMonth)
    }

    fun daysInMonth(): Int {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year, month - 1, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    /** 0 = Monday .. 6 = Sunday */
    fun firstDayOfWeekMondayFirst(): Int {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year, month - 1, 1)
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            else -> 6
        }
    }

    fun formatFrenchMonthYear(): String {
        val monthName = FRENCH_MONTHS.getOrElse(month - 1) { "" }
        return "$monthName $year"
    }

    fun formatFrenchShortMonth(): String = FRENCH_MONTHS_SHORT.getOrElse(month - 1) { "" }

    fun toPrefix(): String = String.format(Locale.US, "%04d-%02d", year, month)

    companion object {
        private val FRENCH_MONTHS = listOf(
            "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
            "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre",
        )
        private val FRENCH_MONTHS_SHORT = listOf(
            "janv.", "févr.", "mars", "avr.", "mai", "juin",
            "juil.", "août", "sept.", "oct.", "nov.", "déc.",
        )

        fun current(): YearMonthKey {
            val cal = Calendar.getInstance()
            return YearMonthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
        }
    }
}

data class CalendarDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int,   // 1..31
) : Comparable<CalendarDate> {
    override fun compareTo(other: CalendarDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    val yearMonth: YearMonthKey
        get() = YearMonthKey(year, month)

    fun toIsoString(): String = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    fun plusDays(delta: Int): CalendarDate {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year, month - 1, day)
        cal.add(Calendar.DAY_OF_MONTH, delta)
        return CalendarDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    fun toEpochMillisUtc(): Long {
        val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        cal.clear()
        cal.set(year, month - 1, day, 12, 0, 0)
        return cal.timeInMillis
    }

    fun dayOfWeekMondayFirst(): Int {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year, month - 1, day)
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            else -> 6
        }
    }

    fun formatFrenchLong(): String {
        val weekday = FRENCH_WEEKDAYS_LONG.getOrElse(dayOfWeekMondayFirst()) { "" }
        val monthShort = yearMonth.formatFrenchShortMonth()
        return "$weekday $day $monthShort"
    }

    fun formatFrenchFull(): String {
        val monthName = yearMonth.formatFrenchMonthYear().lowercase(Locale.FRANCE)
        return "$day $monthName"
    }

    fun formatFrenchShort(): String = "$day ${yearMonth.formatFrenchShortMonth()}"

    companion object {
        private val FRENCH_WEEKDAYS_LONG = listOf(
            "Lun.", "Mar.", "Mer.", "Jeu.", "Ven.", "Sam.", "Dim.",
        )

        fun today(): CalendarDate {
            val cal = Calendar.getInstance()
            return CalendarDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH),
            )
        }

        fun fromEpochMillisUtc(millis: Long): CalendarDate {
            val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
            cal.timeInMillis = millis
            return CalendarDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH),
            )
        }

        fun parseIso(value: String): CalendarDate? {
            val parts = value.trim().split("-")
            if (parts.size != 3) return null
            val y = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            val d = parts[2].toIntOrNull() ?: return null
            if (m !in 1..12 || d !in 1..31) return null
            val maxDay = YearMonthKey(y, m).daysInMonth()
            if (d > maxDay) return null
            return CalendarDate(y, m, d)
        }
    }
}
