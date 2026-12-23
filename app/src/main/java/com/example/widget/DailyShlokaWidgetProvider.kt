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
import com.example.data.model.BhagavadGitaLibrary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDate

class DailyShlokaWidgetProvider : AppWidgetProvider() {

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
                        ComponentName(appContext, DailyShlokaWidgetProvider::class.java)
                    )
                    if (ids.isNotEmpty()) updateWidgetsAsync(appContext, manager, ids)
                }
            }
        }

        private fun updateWidgetsAsync(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val ch = BhagavadGitaLibrary.shlokaFor(LocalDate.now())
            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                103,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val views = RemoteViews(context.packageName, R.layout.widget_daily_shloka).apply {
                setTextViewText(R.id.widget_shloka_ref, "GITA ${ch.keyVerseRef} • ${ch.titleEn.uppercase()}")
                setTextViewText(R.id.widget_shloka_sanskrit, ch.shloka)
                setTextViewText(R.id.widget_shloka_meaning, ch.meaningEn)
                setOnClickPendingIntent(R.id.widget_shloka_root, pendingIntent)
            }
            appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
        }
    }
}
