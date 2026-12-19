package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.ReminderEntity
import java.util.Calendar

object ReminderScheduler {

    const val CHANNEL_MORNING = "sakeena_morning_athkar"
    const val CHANNEL_EVENING = "sakeena_evening_athkar"
    const val CHANNEL_QURAN = "sakeena_daily_quran"
    const val CHANNEL_CUSTOM = "sakeena_custom_reminders"

    const val EXTRA_REMINDER_ID = "extra_reminder_id"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_MESSAGE = "extra_message"
    const val EXTRA_CATEGORY = "extra_category"
    const val EXTRA_DAYS_CSV = "extra_days_csv"
    const val EXTRA_VIBRATE = "extra_vibrate"
    const val EXTRA_PLAY_SOUND = "extra_play_sound"

    fun ensureNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_MORNING,
                    context.getString(R.string.notification_channel_morning),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "Scheduled reminders for Morning Athkar" },
                NotificationChannel(
                    CHANNEL_EVENING,
                    context.getString(R.string.notification_channel_evening),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "Scheduled reminders for Evening Athkar" },
                NotificationChannel(
                    CHANNEL_QURAN,
                    context.getString(R.string.notification_channel_quran),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "Daily Quran reading reminders" },
                NotificationChannel(
                    CHANNEL_CUSTOM,
                    context.getString(R.string.notification_channel_custom),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "Your custom spiritual reminders" }
            )
            nm.createNotificationChannels(channels)
        }
    }

    fun channelForCategory(category: String): String = when (category) {
        "morning" -> CHANNEL_MORNING
        "evening" -> CHANNEL_EVENING
        "quran" -> CHANNEL_QURAN
        else -> CHANNEL_CUSTOM
    }

    fun scheduleReminder(context: Context, reminder: ReminderEntity) {
        cancelReminder(context, reminder.id)
        if (!reminder.isEnabled) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_ID, reminder.id)
            putExtra(EXTRA_TITLE, reminder.title)
            putExtra(EXTRA_MESSAGE, reminder.message)
            putExtra(EXTRA_CATEGORY, reminder.category)
            putExtra(EXTRA_DAYS_CSV, reminder.daysCsv)
            putExtra(EXTRA_VIBRATE, reminder.vibrate)
            putExtra(EXTRA_PLAY_SOUND, reminder.playSound)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerAt = nextTriggerTimeMillis(reminder.hour, reminder.minute)
        // Use inexact repeating alarm for Play Policy & battery compliance without restricted permissions.
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun cancelReminder(context: Context, reminderId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun nextTriggerTimeMillis(hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(now) || timeInMillis <= now.timeInMillis) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }.timeInMillis
    }

    fun postNotification(
        context: Context,
        notificationId: Int,
        title: String,
        message: String,
        category: String,
        vibrate: Boolean,
        playSound: Boolean
    ): Boolean {
        ensureNotificationChannels(context)
        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val defaults = (if (playSound) NotificationCompat.DEFAULT_SOUND else 0) or
            (if (vibrate) NotificationCompat.DEFAULT_VIBRATE else 0) or
            NotificationCompat.DEFAULT_LIGHTS

        val notification = NotificationCompat.Builder(context, channelForCategory(category))
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .setDefaults(defaults)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
