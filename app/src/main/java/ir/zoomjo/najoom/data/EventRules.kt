package ir.zoomjo.najoom.data

/** Small, platform-independent rules shared by the app and JVM tests. */
object EventRules {
    private const val TEN_MINUTES_MS = 10 * 60 * 1000L

    fun parseTime(value: String): Pair<Int, Int>? {
        val normalized = value.trim().map { char ->
            when (char) {
                in '۰'..'۹' -> ('0'.code + (char - '۰')).toChar()
                in '٠'..'٩' -> ('0'.code + (char - '٠')).toChar()
                else -> char
            }
        }.joinToString("")
        val match = Regex("^(\\d{1,2}):(\\d{2})$").matchEntire(normalized) ?: return null
        val hour = match.groupValues[1].toIntOrNull() ?: return null
        val minute = match.groupValues[2].toIntOrNull() ?: return null
        if (hour !in 0..23 || minute !in 0..59) return null
        return hour to minute
    }

    fun reminderTriggerAt(eventTimestamp: Long): Long = eventTimestamp - TEN_MINUTES_MS

    fun shouldScheduleReminder(eventTimestamp: Long, now: Long): Boolean =
        reminderTriggerAt(eventTimestamp) > now

    fun ordered(events: List<CalendarEvent>): List<CalendarEvent> =
        events.sortedWith(compareBy<CalendarEvent> { it.timestamp }.thenBy { it.title.lowercase() })
}
