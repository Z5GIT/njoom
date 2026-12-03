package ir.zoomjo.najoom.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import ir.zoomjo.najoom.data.EventStore
import ir.zoomjo.najoom.widgets.WidgetUpdater

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        EventStore(context).load()
            .filter { it.reminderEnabled }
            .forEach { ReminderScheduler.schedule(context, it) }
        WidgetUpdater.updateAll(context)
    }
}
