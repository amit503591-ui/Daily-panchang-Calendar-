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

class PanchangWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { widgetId ->
            updateWidget(context, appWidgetManager, widgetId)
        }
    }

    companion object {
        fun refreshAll(context: Context) {
            runCatching {
                val manager = AppWidgetManager.getInstance(context)
                val ids = manager.getAppWidgetIds(
                    ComponentName(context, PanchangWidgetProvider::class.java)
                )
                ids.forEach { updateWidget(context, manager, it) }
            }
        }

        private fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val city = runCatching {
                runBlocking {
                    val saved = LocalPrefsStore(context.applicationContext).readNotificationSettings()
                    CityLocation.findByName(saved.cityName)
                }
            }.getOrDefault(CityLocation.DEFAULT)

            val panchang = PanchangCalculator.calculate(LocalDate.now(), city)
            val abhijit = panchang.auspiciousMuhurats
                .firstOrNull { it.title == "Abhijit Muhurat" }?.timingWindow
                ?: panchang.auspiciousMuhurats.firstOrNull()?.timingWindow.orEmpty()

            val views = RemoteViews(context.packageName, R.layout.widget_panchang).apply {
                setTextViewText(R.id.widget_city, panchang.city.name)
                setTextViewText(R.id.widget_tithi, "${panchang.paksha.removeSuffix(" Paksha")} ${panchang.tithiName}")
                setTextViewText(R.id.widget_nakshatra, "${panchang.nakshatraName} • Sunrise ${panchang.sunriseTime}")
                setTextViewText(R.id.widget_abhijit, abhijit)
                setTextViewText(R.id.widget_rahu, panchang.rahuKaal.timingWindow)

                val launchIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val pendingIntent = PendingIntent.getActivity(
                    context,
                    0,
                    launchIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
