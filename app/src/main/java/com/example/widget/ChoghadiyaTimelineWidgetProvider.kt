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

/**
 * Resizable rolling home-screen Choghadiya timeline widget displaying active slot + next 3 upcoming slots.
 * Uses goAsync() + Dispatchers.IO so broadcasts never block the main thread.
 */
class ChoghadiyaTimelineWidgetProvider : AppWidgetProvider() {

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
                        ComponentName(appContext, ChoghadiyaTimelineWidgetProvider::class.java)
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

            val p = PanchangCalculator.calculate(LocalDate.now(), city)
            val all = p.dayChoghadiya + p.nightChoghadiya
            val active = VedicExtrasCalculator.findActiveChoghadiya(all)
            val activeIdx = all.indexOfFirst { it.name == active?.title }.coerceAtLeast(0)
            val upcomingText = all.drop(activeIdx + 1).take(3)
                .joinToString("  →  ") { slot ->
                    val tag = if (slot.quality.isFavorable) "✓" else "!"
                    "${slot.name} $tag (${slot.timingWindow.substringBefore(" –")})"
                }

            val pendingIntent = PendingIntent.getActivity(
                context,
                42,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val views = RemoteViews(context.packageName, R.layout.widget_choghadiya_timeline).apply {
                setTextViewText(R.id.timeline_widget_header, "CHOGHADIYA TIMELINE • ${city.name.uppercase()}")
                setTextViewText(
                    R.id.timeline_widget_current,
                    active?.let {
                        "${if (it.favorable) "SHUBH" else "CAUTION"} • ${it.title} (${it.remainingMinutes}m left)"
                    } ?: "Daily Choghadiya"
                )
                setTextViewText(
                    R.id.timeline_widget_slots,
                    if (upcomingText.isNotBlank()) "Next: $upcomingText" else "Tap to view full Muhurat timeline"
                )
                setOnClickPendingIntent(R.id.timeline_widget_root, pendingIntent)
            }
            appWidgetIds.forEach { id -> appWidgetManager.updateAppWidget(id, views) }
        }
    }
}
