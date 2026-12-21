package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.model.CityLocation
import com.example.data.model.Rashi
import com.example.data.repository.LocalPrefsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DailyRashifalReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val cached = LocalPrefsStore(context.applicationContext).readNotificationSettings()
                if (cached.enabled) {
                    NotificationHelper.showDailyPanchangNotification(
                        context = context.applicationContext,
                        rashi = Rashi.fromCode(cached.rashiCode),
                        city = CityLocation.findByName(cached.cityName)
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
