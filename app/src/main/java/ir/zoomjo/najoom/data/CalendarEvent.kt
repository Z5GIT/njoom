package ir.zoomjo.najoom.data

data class CalendarEvent(
    val id: String,
    val title: String,
    val notes: String,
    val timestamp: Long,
    val reminderEnabled: Boolean,
    val category: String
)
