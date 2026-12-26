package com.shafin.spendr.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DateRange(val start: Long, val end: Long)

/** Week starts on Saturday (Bangladesh). */
object DateRanges {
    private fun startOfToday(): Calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    private fun range(start: Calendar, field: Int, amount: Int): DateRange {
        val end = (start.clone() as Calendar).apply {
            add(field, amount)
            add(Calendar.MILLISECOND, -1)
        }
        return DateRange(start.timeInMillis, end.timeInMillis)
    }

    fun today(): DateRange = range(startOfToday(), Calendar.DAY_OF_YEAR, 1)

    fun thisWeek(): DateRange {
        val s = startOfToday()
        val diff = (s.get(Calendar.DAY_OF_WEEK) - Calendar.SATURDAY + 7) % 7
        s.add(Calendar.DAY_OF_YEAR, -diff)
        return range(s, Calendar.DAY_OF_YEAR, 7)
    }

    fun thisMonth(): DateRange {
        val s = startOfToday().apply { set(Calendar.DAY_OF_MONTH, 1) }
        return range(s, Calendar.MONTH, 1)
    }

    fun last7Days(): DateRange {
        val s = startOfToday()
        s.add(Calendar.DAY_OF_YEAR, -6)
        return range(s, Calendar.DAY_OF_YEAR, 7)
    }

    fun last7DayStarts(): List<Long> {
        val c = startOfToday()
        c.add(Calendar.DAY_OF_YEAR, -6)
        return List(7) {
            val t = c.timeInMillis
            c.add(Calendar.DAY_OF_YEAR, 1)
            t
        }
    }

    /** Same number of days from the start of last month, to compare fairly with this month so far. */
    fun lastMonthSamePeriod(): DateRange {
        val s = startOfToday().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, -1)
        }
        val elapsed = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
        val days = minOf(elapsed, s.getActualMaximum(Calendar.DAY_OF_MONTH))
        return range(s, Calendar.DAY_OF_YEAR, days)
    }

    fun allTime(): DateRange = DateRange(0L, Long.MAX_VALUE)

    fun startOfDay(ms: Long): Long = Calendar.getInstance().apply {
        timeInMillis = ms
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun daysElapsedInWeek(): Int =
        (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - Calendar.SATURDAY + 7) % 7 + 1

    fun daysElapsedInMonth(): Int = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)

    fun monthKey(): String = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
}
