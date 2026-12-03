package ir.zoomjo.najoom.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class EventStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("najoom_store", Context.MODE_PRIVATE)

    fun load(): List<CalendarEvent> {
        return runCatching {
            val source = preferences.getString(KEY_EVENTS, "[]") ?: "[]"
            val array = JSONArray(source)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val title = item.optString("title").trim()
                    val timestamp = item.optLong("timestamp", -1L)
                    if (title.isBlank() || timestamp < 0L) continue
                    add(
                        CalendarEvent(
                            id = item.optString("id").ifBlank { "legacy-$index" },
                            title = title,
                            notes = item.optString("notes"),
                            timestamp = timestamp,
                            reminderEnabled = item.optBoolean("reminderEnabled", false),
                            category = item.optString("category", "شخصی").ifBlank { "شخصی" }
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(events: List<CalendarEvent>) {
        val array = JSONArray()
        events.forEach { event ->
            array.put(
                JSONObject()
                    .put("id", event.id)
                    .put("title", event.title)
                    .put("notes", event.notes)
                    .put("timestamp", event.timestamp)
                    .put("reminderEnabled", event.reminderEnabled)
                    .put("category", event.category)
            )
        }
        preferences.edit().putString(KEY_EVENTS, array.toString()).apply()
    }

    fun getDarkMode(): Boolean = preferences.getBoolean(KEY_DARK, false)
    fun saveDarkMode(enabled: Boolean) { preferences.edit().putBoolean(KEY_DARK, enabled).apply() }
    fun getTextScale(): Float = preferences.getFloat(KEY_TEXT_SCALE, 1f).coerceIn(0.9f, 1.5f)
    fun saveTextScale(scale: Float) {
        preferences.edit().putFloat(KEY_TEXT_SCALE, scale.coerceIn(0.9f, 1.5f)).apply()
    }

    private companion object {
        const val KEY_EVENTS = "events_json"
        const val KEY_DARK = "dark_mode"
        const val KEY_TEXT_SCALE = "text_scale"
    }
}
