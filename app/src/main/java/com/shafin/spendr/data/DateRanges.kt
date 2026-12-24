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

    fun monthKey(): String = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
}
