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
import com.example.data.repository.LocalPrefsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class JaapQuickWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_INCREMENT_JAAP) {
            val appContext = context.applicationContext
            val pendingResult = goAsync()
            widgetScope.launch {
                try {
                    runCatching {
                        LocalPrefsStore(appContext).incrementJaap(108)
                    }
                    val mgr = AppWidgetManager.getInstance(appContext)
                    val ids = mgr.getAppWidgetIds(ComponentName(appContext, JaapQuickWidgetProvider::class.java))
                    if (ids.isNotEmpty()) {
                        updateWidgetsAsync(appContext, mgr, ids)
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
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
        const val ACTION_INCREMENT_JAAP = "com.example.widget.ACTION_INCREMENT_JAAP"
        private val widgetScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun refreshAll(context: Context) {
            val appContext = context.applicationContext
            widgetScope.launch {
                runCatching {
                    val mgr = AppWidgetManager.getInstance(appContext)
                    val ids = mgr.getAppWidgetIds(ComponentName(appContext, JaapQuickWidgetProvider::class.java))
                    if (ids.isNotEmpty()) {
                        updateWidgetsAsync(appContext, mgr, ids)
                    }
                }
            }
        }

        private suspend fun updateWidgetsAsync(context: Context, mgr: AppWidgetManager, widgetIds: IntArray) {
            val prefs = LocalPrefsStore(context)
            val total = runCatching { prefs.jaapTotalCount.first() }.getOrDefault(0)
            val malas = runCatching { prefs.jaapCompletedMalas.first() }.getOrDefault(0)
            val bead = total % 108

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPi = PendingIntent.getActivity(
                context, 20, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val tapIntent = Intent(context, JaapQuickWidgetProvider::class.java).apply {
                action = ACTION_INCREMENT_JAAP
            }
            val tapPi = PendingIntent.getBroadcast(
                context, 21, tapIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val views = RemoteViews(context.packageName, R.layout.widget_jaap_quick).apply {
                setTextViewText(R.id.widget_jaap_count, "$bead / 108")
                setTextViewText(R.id.widget_jaap_malas, "$malas Malas • Total $total")
                setOnClickPendingIntent(R.id.widget_jaap_root, openPi)
                setOnClickPendingIntent(R.id.widget_jaap_tap, tapPi)
            }
            widgetIds.forEach { widgetId ->
                mgr.updateAppWidget(widgetId, views)
            }
        }
    }
}
