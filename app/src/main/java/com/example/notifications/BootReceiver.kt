package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.SakeenaDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = SakeenaDatabase.getInstance(context).sakeenaDao()
                val enabled = dao.getEnabledRemindersOnce()
                enabled.forEach { ReminderScheduler.scheduleReminder(context, it) }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
