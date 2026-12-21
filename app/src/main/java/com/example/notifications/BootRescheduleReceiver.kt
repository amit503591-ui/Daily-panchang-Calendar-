package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.repository.LocalPrefsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val cached = LocalPrefsStore(context.applicationContext).readNotificationSettings()
                NotificationHelper.scheduleDailyReminder(
                    context = context.applicationContext,
                    enabled = cached.enabled,
                    hour = cached.hour,
                    minute = cached.minute
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
