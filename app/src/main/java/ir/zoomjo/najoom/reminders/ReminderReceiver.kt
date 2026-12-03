package ir.zoomjo.najoom.reminders

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import ir.zoomjo.najoom.MainActivity
import ir.zoomjo.najoom.R

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE).orEmpty().ifBlank { "رویداد شما" }
        createChannel(context)

        val openApp = PendingIntent.getActivity(
            context,
            7001,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_najoom)
            .setContentTitle("یادآوری نجوم")
            .setContentText("۱۰ دقیقه تا «$title» باقی مانده است.")
            .setStyle(NotificationCompat.BigTextStyle().bigText("۱۰ دقیقه تا «$title» باقی مانده است."))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(intent.getStringExtra(ReminderScheduler.EXTRA_EVENT_ID).orEmpty().hashCode(), notification)
        }
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "یادآورهای نجوم", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "یادآوری رویدادهای ثبت‌شده در نجوم"
            }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private companion object {
        const val CHANNEL_ID = "najoom_event_reminders"
    }
}
