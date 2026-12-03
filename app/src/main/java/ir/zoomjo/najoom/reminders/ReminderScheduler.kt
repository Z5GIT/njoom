package ir.zoomjo.najoom.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import ir.zoomjo.najoom.data.CalendarEvent
import ir.zoomjo.najoom.data.EventRules

object ReminderScheduler {
    fun schedule(context: Context, event: CalendarEvent) {
        cancel(context, event.id)
        if (!event.reminderEnabled || !EventRules.shouldScheduleReminder(event.timestamp, System.currentTimeMillis())) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = reminderPendingIntent(context, event.id, event.title)
        val triggerAt = EventRules.reminderTriggerAt(event.timestamp)

        // Inexact, idle-friendly alarm: no special exact-alarm permission is required.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        } else {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }
    }

    fun cancel(context: Context, eventId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply { action = ACTION_REMINDER }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            eventId.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) alarmManager.cancel(pendingIntent)
    }

    private fun reminderPendingIntent(context: Context, eventId: String, title: String): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_REMINDER
            putExtra(EXTRA_EVENT_ID, eventId)
            putExtra(EXTRA_TITLE, title)
        }
        return PendingIntent.getBroadcast(
            context,
            eventId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    const val ACTION_REMINDER = "ir.zoomjo.najoom.ACTION_EVENT_REMINDER"
    const val EXTRA_EVENT_ID = "event_id"
    const val EXTRA_TITLE = "event_title"
}
