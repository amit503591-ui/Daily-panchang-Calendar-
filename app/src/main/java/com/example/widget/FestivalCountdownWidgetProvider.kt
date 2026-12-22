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
import kotlinx.coroutines.runBlocking
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class FestivalCountdownWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { updateWidget(context, appWidgetManager, it) }
    }

    companion object {
        fun refreshAll(context: Context) {
            runCatching {
                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(ComponentName(context, FestivalCountdownWidgetProvider::class.java))
                ids.forEach { updateWidget(context, mgr, it) }
            }
        }

        private fun updateWidget(context: Context, mgr: AppWidgetManager, widgetId: Int) {
            val today = LocalDate.now()
            val city = runCatching {
                runBlocking { CityLocation.findByName(LocalPrefsStore(context.applicationContext).readNotificationSettings().cityName) }
            }.getOrDefault(CityLocation.DEFAULT)

            val thisMonth = PanchangCalculator.getFestivalsForMonth(today.year, today.monthValue, city)
            val nextMonthDate = today.plusMonths(1)
            val nextMonth = PanchangCalculator.getFestivalsForMonth(nextMonthDate.year, nextMonthDate.monthValue, city)
            val upcoming = (thisMonth + nextMonth).firstOrNull { !it.date.isBefore(today) }

            val views = RemoteViews(context.packageName, R.layout.widget_festival_countdown).apply {
                if (upcoming != null) {
                    val days = ChronoUnit.DAYS.between(today, upcoming.date)
                    setTextViewText(R.id.widget_fest_name, upcoming.name)
                    setTextViewText(
                        R.id.widget_fest_days,
                        when (days) {
                            0L -> "Today • ${upcoming.date}"
                            1L -> "Tomorrow • ${upcoming.date}"
                            else -> "In $days days • ${upcoming.date}"
                        }
                    )
                } else {
                    setTextViewText(R.id.widget_fest_name, "Ekadashi & Vrat")
                    setTextViewText(R.id.widget_fest_days, "Open app for calendar")
                }

                val intent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val pi = PendingIntent.getActivity(
                    context, 10, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_fest_root, pi)
            }
            mgr.updateAppWidget(widgetId, views)
        }
    }
}
