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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class JaapQuickWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_INCREMENT_JAAP) {
            runCatching {
                runBlocking {
                    LocalPrefsStore(context.applicationContext).incrementJaap(108)
                }
            }
            refreshAll(context)
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { updateWidget(context, appWidgetManager, it) }
    }

    companion object {
        const val ACTION_INCREMENT_JAAP = "com.example.widget.ACTION_INCREMENT_JAAP"

        fun refreshAll(context: Context) {
            runCatching {
                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(ComponentName(context, JaapQuickWidgetProvider::class.java))
                ids.forEach { updateWidget(context, mgr, it) }
            }
        }

        private fun updateWidget(context: Context, mgr: AppWidgetManager, widgetId: Int) {
            val prefs = LocalPrefsStore(context.applicationContext)
            val total = runCatching { runBlocking { prefs.jaapTotalCount.first() } }.getOrDefault(0)
            val malas = runCatching { runBlocking { prefs.jaapCompletedMalas.first() } }.getOrDefault(0)
            val bead = total % 108

            val views = RemoteViews(context.packageName, R.layout.widget_jaap_quick).apply {
                setTextViewText(R.id.widget_jaap_count, "$bead / 108")
                setTextViewText(R.id.widget_jaap_malas, "$malas Malas • Total $total")

                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val openPi = PendingIntent.getActivity(
                    context, 20, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_jaap_root, openPi)

                val tapIntent = Intent(context, JaapQuickWidgetProvider::class.java).apply {
                    action = ACTION_INCREMENT_JAAP
                }
                val tapPi = PendingIntent.getBroadcast(
                    context, 21, tapIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_jaap_tap, tapPi)
            }
            mgr.updateAppWidget(widgetId, views)
        }
    }
}
