package ir.zoomjo.najoom.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import ir.zoomjo.najoom.MainActivity
import ir.zoomjo.najoom.R
import ir.zoomjo.najoom.calendar.PersianCalendarUtils

class TodayWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        updateAll(context, manager, appWidgetIds)
    }

    companion object {
        fun updateAll(context: Context, manager: AppWidgetManager, ids: IntArray) {
            ids.forEach { id ->
                val views = RemoteViews(context.packageName, R.layout.widget_today)
                val now = System.currentTimeMillis()
                views.setTextViewText(R.id.widget_weekday, PersianCalendarUtils.weekDayName(now))
                views.setTextViewText(R.id.widget_day, PersianCalendarUtils.dayOfMonth(now).toString().toPersianDigits())
                views.setTextViewText(R.id.widget_month_year, PersianCalendarUtils.monthTitle(0))
                views.setTextViewText(R.id.widget_today_hint, "تقویم نجوم")
                views.setOnClickPendingIntent(R.id.widget_today_root, openApp(context, 8101))
                manager.updateAppWidget(id, views)
            }
        }

        private fun openApp(context: Context, requestCode: Int): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            return PendingIntent.getActivity(context, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }

        private fun String.toPersianDigits(): String = map { char ->
            if (char in '0'..'9') ('۰'.code + (char - '0')).toChar() else char
        }.joinToString("")
    }
}
