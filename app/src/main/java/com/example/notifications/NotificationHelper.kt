package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.calc.PanchangCalculator
import com.example.data.calc.RashifalEngine
import com.example.data.model.CityLocation
import com.example.data.model.Rashi
import java.time.LocalDate
import java.util.Calendar

object NotificationHelper {

    const val CHANNEL_ID = "surya_panchang_daily"
    private const val NOTIFICATION_ID_DAILY = 1001
    private const val REQUEST_CODE_DAILY_ALARM = 2001

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
            }
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showDailyPanchangNotification(
        context: Context,
        rashi: Rashi,
        city: CityLocation
    ) {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) {
            Log.w("Notifications", "POST_NOTIFICATIONS permission not granted.")
            return
        }

        val today = LocalDate.now()
        val panchang = PanchangCalculator.calculate(today, city)
        val rashifal = RashifalEngine.compute(rashi, panchang)
        val abhijit = panchang.auspiciousMuhurats.firstOrNull { it.title == "Abhijit Muhurat" }?.timingWindow
            ?: panchang.auspiciousMuhurats.firstOrNull()?.timingWindow.orEmpty()

        val title = "${panchang.tithiName} • ${rashi.sanskritName} Rashifal"
        val shortText = "${panchang.nakshatraName} • Abhijit $abhijit • ${rashifal.moodLabel}"
        val bigText = buildString {
            append("${panchang.paksha} ${panchang.tithiName} | ${panchang.nakshatraName} (Pada ${panchang.nakshatraPada})\n")
            if (abhijit.isNotEmpty()) append("Abhijit Muhurat: $abhijit\n")
            append("Rahu Kaal: ${panchang.rahuKaal.timingWindow}\n")
            append("${rashi.sanskritName} (${rashi.englishName}): ${rashifal.overview}")
        }

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(shortText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_DAILY, notification)
        } catch (e: SecurityException) {
            Log.w("Notifications", "Notification permission denied: ${e.message}")
        }
    }

    /**
     * Play-compliant inexact daily repeating alarm (does not require SCHEDULE_EXACT_ALARM).
     */
    fun scheduleDailyReminder(
        context: Context,
        enabled: Boolean,
        hour: Int,
        minute: Int
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, DailyRashifalReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_DAILY_ALARM,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (!enabled) {
            alarmManager.cancel(pendingIntent)
            return
        }

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }
}
