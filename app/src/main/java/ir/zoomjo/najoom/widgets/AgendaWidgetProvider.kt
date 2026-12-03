package ir.zoomjo.najoom.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import ir.zoomjo.najoom.MainActivity
import ir.zoomjo.najoom.R
import ir.zoomjo.najoom.calendar.PersianCalendarUtils
import ir.zoomjo.najoom.data.EventRules
import ir.zoomjo.najoom.data.EventStore

class AgendaWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        updateAll(context, manager, appWidgetIds)
    }

    companion object {
        fun updateAll(context: Context, manager: AppWidgetManager, ids: IntArray) {
            val upcoming = EventRules.ordered(
                EventStore(context).load().filter { it.timestamp >= System.currentTimeMillis() }
            ).take(3)

            ids.forEach { id ->
                val views = RemoteViews(context.packageName, R.layout.widget_agenda)
                views.setOnClickPendingIntent(R.id.widget_agenda_root, openApp(context))
                val rowIds = listOf(
                    Triple(R.id.widget_agenda_row_1, R.id.widget_agenda_title_1, R.id.widget_agenda_date_1),
                    Triple(R.id.widget_agenda_row_2, R.id.widget_agenda_title_2, R.id.widget_agenda_date_2),
                    Triple(R.id.widget_agenda_row_3, R.id.widget_agenda_title_3, R.id.widget_agenda_date_3)
                )

                rowIds.forEachIndexed { index, idsForRow ->
                    val event = upcoming.getOrNull(index)
                    views.setViewVisibility(idsForRow.first, if (event == null) View.GONE else View.VISIBLE)
                    if (event != null) {
                        views.setTextViewText(idsForRow.second, event.title)
                        views.setTextViewText(idsForRow.third, "${PersianCalendarUtils.dateLabel(event.timestamp)} · ${PersianCalendarUtils.timeLabel(event.timestamp)}")
                    }
                }
                views.setViewVisibility(R.id.widget_agenda_empty, if (upcoming.isEmpty()) View.VISIBLE else View.GONE)
                views.setTextViewText(R.id.widget_agenda_count, "${upcoming.size.toString().toPersianDigits()} برنامه نزدیک")
                manager.updateAppWidget(id, views)
            }
        }

        private fun openApp(context: Context): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            return PendingIntent.getActivity(context, 8102, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }

        private fun String.toPersianDigits(): String = map { char ->
            if (char in '0'..'9') ('۰'.code + (char - '0')).toChar() else char
        }.joinToString("")
    }
}
