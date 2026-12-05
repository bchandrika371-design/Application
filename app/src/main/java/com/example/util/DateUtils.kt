package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtils {

    fun todayEpochDay(): Long {
        val cal = Calendar.getInstance()
        return calendarToEpochDay(cal)
    }

    fun calendarToEpochDay(cal: Calendar): Long {
        val c = cal.clone() as Calendar
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        // Offset by timezone so local midnight maps cleanly to local day index
        val localMillis = c.timeInMillis + c.timeZone.getOffset(c.timeInMillis)
        return TimeUnit.MILLISECONDS.toDays(localMillis)
    }

    fun epochDayToCalendar(epochDay: Long): Calendar {
        val cal = Calendar.getInstance()
        cal.timeInMillis = TimeUnit.DAYS.toMillis(epochDay)
        // Normalize using UTC offset difference so date aligns with local calendar date
        val utcCal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        utcCal.timeInMillis = TimeUnit.DAYS.toMillis(epochDay)
        cal.set(
            utcCal.get(Calendar.YEAR),
            utcCal.get(Calendar.MONTH),
            utcCal.get(Calendar.DAY_OF_MONTH),
            0, 0, 0
        )
        cal.set(Calendar.MILLISECOND, 0)
        return cal
    }

    fun formatShortDate(epochDay: Long): String {
        val cal = epochDayToCalendar(epochDay)
        val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
        return sdf.format(cal.time)
    }

    fun formatMonthYear(year: Int, monthZeroBased: Int): String {
        val cal = Calendar.getInstance()
        cal.set(year, monthZeroBased, 1, 0, 0, 0)
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        return sdf.format(cal.time)
    }

    fun daysInMonth(year: Int, monthZeroBased: Int): Int {
        val cal = Calendar.getInstance()
        cal.set(year, monthZeroBased, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    /** Returns 0 = Sunday .. 6 = Saturday for the 1st day of the given month */
    fun firstDayOfWeekInMonth(year: Int, monthZeroBased: Int): Int {
        val cal = Calendar.getInstance()
        cal.set(year, monthZeroBased, 1)
        return cal.get(Calendar.DAY_OF_WEEK) - 1
    }

    fun epochDayFor(year: Int, monthZeroBased: Int, dayOfMonth: Int): Long {
        val cal = Calendar.getInstance()
        cal.set(year, monthZeroBased, dayOfMonth, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return calendarToEpochDay(cal)
    }
}
