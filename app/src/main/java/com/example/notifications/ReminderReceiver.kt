package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.util.Calendar

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getIntExtra(ReminderScheduler.EXTRA_REMINDER_ID, 0)
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: "Sakeena Reminder"
        val message = intent.getStringExtra(ReminderScheduler.EXTRA_MESSAGE)
            ?: "Take a quiet moment for Quran or Athkar."
        val category = intent.getStringExtra(ReminderScheduler.EXTRA_CATEGORY) ?: "custom"
        val daysCsv = intent.getStringExtra(ReminderScheduler.EXTRA_DAYS_CSV) ?: "1,2,3,4,5,6,7"
        val vibrate = intent.getBooleanExtra(ReminderScheduler.EXTRA_VIBRATE, true)
        val playSound = intent.getBooleanExtra(ReminderScheduler.EXTRA_PLAY_SOUND, true)

        // Calendar.MONDAY=2 .. SUNDAY=1 -> map to ISO 1..7 (Mon=1 .. Sun=7)
        val calDay = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        val isoDay = if (calDay == Calendar.SUNDAY) 7 else calDay - 1
        val allowedDays = daysCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()

        if (allowedDays.isEmpty() || allowedDays.contains(isoDay)) {
            ReminderScheduler.postNotification(
                context = context,
                notificationId = if (reminderId == 0) 999 else reminderId,
                title = title,
                message = message,
                category = category,
                vibrate = vibrate,
                playSound = playSound
            )
        }
    }
}
