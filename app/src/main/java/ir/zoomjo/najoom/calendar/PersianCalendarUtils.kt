package ir.zoomjo.najoom.calendar

import android.icu.util.Calendar as IcuCalendar
import android.icu.util.ULocale
import java.util.Calendar
import java.util.Locale

data class CalendarDay(
    val timestamp: Long,
    val dayNumber: Int,
    val belongsToVisibleMonth: Boolean
)

object PersianCalendarUtils {
    private fun persianCalendar(): IcuCalendar =
        IcuCalendar.getInstance(ULocale("fa_IR@calendar=persian"))

    private val monthNames = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    fun monthTitle(monthOffset: Int): String {
        val calendar = persianCalendar().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
        return "${monthNames[calendar.get(Calendar.MONTH)]} ${calendar.get(Calendar.YEAR).toString().toPersianDigits()}"
    }


    /** Month distance from the currently displayed month to the selected timestamp. */
    fun monthDeltaFromVisibleMonth(monthOffset: Int, timestamp: Long): Int {
        val visible = persianCalendar().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
        val target = persianCalendar().apply { timeInMillis = timestamp }
        return (target.get(Calendar.YEAR) - visible.get(Calendar.YEAR)) * 12 +
            target.get(Calendar.MONTH) - visible.get(Calendar.MONTH)
    }

    fun dateKey(timestamp: Long): String {
        val calendar = persianCalendar().apply { timeInMillis = timestamp }
        return String.format(
            Locale.ROOT,
            "%04d-%02d-%02d",
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun dateLabel(timestamp: Long): String {
        val calendar = persianCalendar().apply { timeInMillis = timestamp }
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val month = monthNames[calendar.get(Calendar.MONTH)]
        val year = calendar.get(Calendar.YEAR)
        return "${day.toString().toPersianDigits()} $month ${year.toString().toPersianDigits()}"
    }

    fun monthGrid(monthOffset: Int): List<CalendarDay> {
        val firstOfMonth = persianCalendar().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
        val targetMonth = firstOfMonth.get(Calendar.MONTH)
        val targetYear = firstOfMonth.get(Calendar.YEAR)

        // ICU uses Sunday=1 ... Saturday=7; Saturday-first grid needs Saturday=0.
        val leadingDays = firstOfMonth.get(Calendar.DAY_OF_WEEK) % 7
        val cursor = (firstOfMonth.clone() as IcuCalendar).apply {
            add(Calendar.DAY_OF_MONTH, -leadingDays)
        }

        return List(42) {
            val day = CalendarDay(
                timestamp = cursor.timeInMillis,
                dayNumber = cursor.get(Calendar.DAY_OF_MONTH),
                belongsToVisibleMonth = cursor.get(Calendar.MONTH) == targetMonth &&
                    cursor.get(Calendar.YEAR) == targetYear
            )
            cursor.add(Calendar.DAY_OF_MONTH, 1)
            day
        }
    }

    fun timestampForDay(monthOffset: Int, day: Int, hour: Int = 9, minute: Int = 0): Long {
        return persianCalendar().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
            set(Calendar.DAY_OF_MONTH, day.coerceAtLeast(1))
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun withTime(dateTimestamp: Long, hour: Int, minute: Int): Long =
        persianCalendar().apply {
            timeInMillis = dateTimestamp
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    fun timeLabel(timestamp: Long): String {
        val calendar = persianCalendar().apply { timeInMillis = timestamp }
        return String.format(Locale.ROOT, "%02d:%02d", calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE)).toPersianDigits()
    }

    fun dayOfMonth(timestamp: Long): Int = persianCalendar().apply { timeInMillis = timestamp }.get(Calendar.DAY_OF_MONTH)

    fun weekDayName(timestamp: Long): String {
        val names = mapOf(
            Calendar.SATURDAY to "شنبه",
            Calendar.SUNDAY to "یکشنبه",
            Calendar.MONDAY to "دوشنبه",
            Calendar.TUESDAY to "سه‌شنبه",
            Calendar.WEDNESDAY to "چهارشنبه",
            Calendar.THURSDAY to "پنجشنبه",
            Calendar.FRIDAY to "جمعه"
        )
        val dayOfWeek = persianCalendar().apply { timeInMillis = timestamp }.get(Calendar.DAY_OF_WEEK)
        return names[dayOfWeek] ?: ""
    }

    private fun String.toPersianDigits(): String = map { char ->
        if (char in '0'..'9') ('۰'.code + (char - '0')).toChar() else char
    }.joinToString("")
}
