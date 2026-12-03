package ir.zoomjo.najoom.widgets

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context

object WidgetUpdater {
    fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        update(context, manager, TodayWidgetProvider::class.java)
        update(context, manager, AgendaWidgetProvider::class.java)
    }

    private fun update(context: Context, manager: AppWidgetManager, provider: Class<*>) {
        val component = ComponentName(context, provider)
        val ids = manager.getAppWidgetIds(component)
        when (provider) {
            TodayWidgetProvider::class.java -> TodayWidgetProvider.updateAll(context, manager, ids)
            AgendaWidgetProvider::class.java -> AgendaWidgetProvider.updateAll(context, manager, ids)
        }
    }
}
