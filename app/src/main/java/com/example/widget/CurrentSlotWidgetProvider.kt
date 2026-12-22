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
import com.example.data.calc.VedicExtrasCalculator
import com.example.data.model.CityLocation
import com.example.data.repository.LocalPrefsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDate

class CurrentSlotWidgetProvider : AppWidgetProvider() {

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
                        ComponentName(appContext, CurrentSlotWidgetProvider::class.java)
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
            val allChoghadiya = panchang.dayChoghadiya + panchang.nightChoghadiya
            val activeChog = VedicExtrasCalculator.findActiveChoghadiya(allChoghadiya)
            val activeHora = VedicExtrasCalculator.findActiveHora(panchang.horaSlots)

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                1,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val views = RemoteViews(context.packageName, R.layout.widget_current_slot).apply {
                setTextViewText(
                    R.id.slot_widget_status,
                    if (activeChog?.favorable != false) "SHUBH" else "CAUTION"
                )
                setTextViewText(
                    R.id.slot_widget_name,
                    activeChog?.title ?: "Choghadiya"
                )
                setTextViewText(
                    R.id.slot_widget_countdown,
                    buildString {
                        if (activeChog != null) append("${activeChog.remainingMinutes} min left")
                        if (activeHora != null) {
                            if (isNotEmpty()) append(" • ")
                            append(activeHora.title.substringBefore(" ("))
                            append(" Hora")
                        }
                    }.ifBlank { city.name }
                )
                setTextViewText(
                    R.id.slot_widget_next,
                    if (activeChog?.nextFavorableTitle != null) {
                        "Next Shubh: ${activeChog.nextFavorableTitle}"
                    } else {
                        "Abhijit: ${panchang.auspiciousMuhurats.firstOrNull { it.title == "Abhijit Muhurat" }?.timingWindow.orEmpty()}"
                    }
                )
                setOnClickPendingIntent(R.id.slot_widget_root, pendingIntent)
            }
            appWidgetIds.forEach { widgetId ->
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }
    }
}
