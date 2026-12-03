package ir.zoomjo.najoom

import androidx.test.ext.junit.runners.AndroidJUnit4
import android.icu.util.Calendar as IcuCalendar
import android.icu.util.ULocale
import ir.zoomjo.najoom.calendar.PersianCalendarUtils
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PersianCalendarLogicTest {
    @Test
    fun monthGridContainsSixWeeksWithoutDuplicateDates() {
        val grid = PersianCalendarUtils.monthGrid(0)
        assertEquals(42, grid.size)
        assertEquals(42, grid.map { PersianCalendarUtils.dateKey(it.timestamp) }.distinct().size)
        val firstWeekday = IcuCalendar.getInstance(ULocale("fa_IR@calendar=persian")).apply { timeInMillis = grid.first().timestamp }.get(Calendar.DAY_OF_WEEK)
        assertEquals(Calendar.SATURDAY, firstWeekday)
        assertTrue(grid.any { it.belongsToVisibleMonth })
    }

    @Test
    fun visibleMonthContainsOnlyOneMonthOfDates() {
        val days = PersianCalendarUtils.monthGrid(0).filter { it.belongsToVisibleMonth }
        assertTrue(days.size in 29..31)
    }

    @Test
    fun adjacentGridDatesResolveToAdjacentMonth() {
        val adjacentDates = PersianCalendarUtils.monthGrid(0).filter { !it.belongsToVisibleMonth }
        assertTrue(adjacentDates.isNotEmpty())
        adjacentDates.forEach { day ->
            val delta = PersianCalendarUtils.monthDeltaFromVisibleMonth(0, day.timestamp)
            assertTrue("Expected adjacent month, got delta=$delta", delta == -1 || delta == 1)
        }
    }
}
