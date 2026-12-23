package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.calc.PanchangCalculator
import com.example.data.model.CityLocation
import com.example.data.repository.LocalPrefsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class SunriseCountdownWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val appContext = context.applicationContext
        val pendingResult = goAsync()
        widgetScope.launch {
            try {
                updateWidgetsAsync(appContext, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private val widgetScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        private val TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a", Locale.US)

        fun refreshAll(context: Context) {
            val appContext = context.applicationContext
            widgetScope.launch {
                runCatching {
                    val manager = AppWidgetManager.getInstance(appContext)
                    val ids = manager.getAppWidgetIds(
                        ComponentName(appContext, SunriseCountdownWidgetProvider::class.java)
                    )
                    if (ids.isNotEmpty()) updateWidgetsAsync(appContext, manager, ids)
                }
            }
        }

        private suspend fun updateWidgetsAsync(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val city = runCatching {
                CityLocation.findByName(LocalPrefsStore(context).readNotificationSettings().cityName)
            }.getOrDefault(CityLocation.DEFAULT)

            val today = LocalDate.now()
            val now = LocalTime.now()
            val pToday = PanchangCalculator.calculate(today, city)
            val sunriseToday = runCatching { LocalTime.parse(pToday.sunriseTime, TIME_FMT) }.getOrNull()
            val sunsetToday = runCatching { LocalTime.parse(pToday.sunsetTime, TIME_FMT) }.getOrNull()

            val (eventLabel, targetLabel, etaText) = when {
                sunriseToday != null && now.isBefore(sunriseToday) -> {
                    val mins = Duration.between(now, sunriseToday).toMinutes().coerceAtLeast(1)
                    Triple("NEXT SUNRISE", pToday.sunriseTime, formatDuration(mins))
                }
                sunsetToday != null && now.isBefore(sunsetToday) -> {
                    val mins = Duration.between(now, sunsetToday).toMinutes().coerceAtLeast(1)
                    Triple("NEXT SUNSET", pToday.sunsetTime, formatDuration(mins))
                }
                else -> {
                    val pTomorrow = PanchangCalculator.calculate(today.plusDays(1), city)
                    val srTomorrow = runCatching { LocalTime.parse(pTomorrow.sunriseTime, TIME_FMT) }.getOrNull()
                    val minsLeftToday = Duration.between(now, LocalTime.MAX).toMinutes() + 1
                    val minsAfterMidnight = srTomorrow?.let { it.hour * 60L + it.minute } ?: 360L
                    Triple("NEXT SUNRISE", pTomorrow.sunriseTime, formatDuration((minsLeftToday + minsAfterMidnight).coerceAtLeast(1)))
                }
            }

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                102,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val views = RemoteViews(context.packageName, R.layout.widget_sunrise_countdown).apply {
                setTextViewText(R.id.widget_sunrise_label, eventLabel)
                setTextViewText(R.id.widget_sunrise_city, city.name)
                setTextViewText(R.id.widget_sunrise_countdown, etaText)
                setTextViewText(R.id.widget_sunrise_times, "At $targetLabel • ${pToday.paksha.removeSuffix(" Paksha")} ${pToday.tithiName}")
                setOnClickPendingIntent(R.id.widget_sunrise_root, pendingIntent)
            }
            appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
        }

        private fun formatDuration(totalMinutes: Long): String {
            val h = totalMinutes / 60
            val m = totalMinutes % 60
            return if (h > 0) "in ${h}h ${m}m" else "in ${m}m"
        }
    }
}
