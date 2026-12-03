package ir.zoomjo.najoom.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EventRulesTest {
    @Test fun parsesValid24HourTimes() {
        assertEquals(9 to 5, EventRules.parseTime("09:05"))
        assertEquals(0 to 0, EventRules.parseTime("0:00"))
        assertEquals(23 to 59, EventRules.parseTime("23:59"))
        assertEquals(23 to 59, EventRules.parseTime("۲۳:۵۹"))
        assertEquals(23 to 59, EventRules.parseTime("٢٣:٥٩"))
    }

    @Test fun rejectsInvalidTimes() {
        assertNull(EventRules.parseTime("24:00"))
        assertNull(EventRules.parseTime("12:60"))
        assertNull(EventRules.parseTime("hello"))
        assertNull(EventRules.parseTime(""))
    }

    @Test fun reminderIsTenMinutesBeforeEvent() {
        val eventTime = 1_800_000L
        assertEquals(1_200_000L, EventRules.reminderTriggerAt(eventTime))
        assertTrue(EventRules.shouldScheduleReminder(eventTime, 1_000_000L))
        assertFalse(EventRules.shouldScheduleReminder(eventTime, 1_200_000L))
    }

    @Test fun ordersEventsByTimestamp() {
        val later = CalendarEvent("b", "Later", "", 200L, false, "شخصی")
        val earlier = CalendarEvent("a", "Earlier", "", 100L, false, "کار")
        assertEquals(listOf(earlier, later), EventRules.ordered(listOf(later, earlier)))
    }
}
