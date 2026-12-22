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
import java.time.LocalDate

class PanchangWidgetProvider : AppWidgetProvider() {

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

        fun refreshAll(context: Context) {
            val appContext = context.applicationContext
            widgetScope.launch {
                runCatching {
                    val manager = AppWidgetManager.getInstance(appContext)
                    val ids = manager.getAppWidgetIds(
                        ComponentName(appContext, PanchangWidgetProvider::class.java)
                    )
                    if (ids.isNotEmpty()) {
                        updateWidgetsAsync(appContext, manager, ids)
                    }
                }
            }
        }

        private suspend fun updateWidgetsAsync(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val city = runCatching {
                val saved = LocalPrefsStore(context).readNotificationSettings()
                CityLocation.findByName(saved.cityName)
            }.getOrDefault(CityLocation.DEFAULT)

            val panchang = PanchangCalculator.calculate(LocalDate.now(), city)
            val abhijit = panchang.auspiciousMuhurats
                .firstOrNull { it.title == "Abhijit Muhurat" }?.timingWindow
                ?: panchang.auspiciousMuhurats.firstOrNull()?.timingWindow.orEmpty()

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val views = RemoteViews(context.packageName, R.layout.widget_panchang).apply {
                setTextViewText(R.id.widget_city, panchang.city.name)
                setTextViewText(R.id.widget_tithi, "${panchang.paksha.removeSuffix(" Paksha")} ${panchang.tithiName}")
                setTextViewText(R.id.widget_nakshatra, "${panchang.nakshatraName} • Sunrise ${panchang.sunriseTime}")
                setTextViewText(R.id.widget_abhijit, abhijit)
                setTextViewText(R.id.widget_rahu, panchang.rahuKaal.timingWindow)
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            }
            appWidgetIds.forEach { widgetId ->
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }
    }
}
