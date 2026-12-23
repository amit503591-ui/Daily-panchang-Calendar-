package com.example.ui.share

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import java.time.LocalDate
import java.time.ZoneId

/**
 * Zero-permission native calendar insertion via Android's ACTION_INSERT intent.
 * Requires no READ_CALENDAR or WRITE_CALENDAR permissions.
 */
object NativeCalendarHelper {

    fun openInsertEvent(
        context: Context,
        date: LocalDate,
        title: String,
        description: String,
        location: String = ""
    ) {
        val zone = ZoneId.systemDefault()
        val startMs = date.atTime(8, 0).atZone(zone).toInstant().toEpochMilli()
        val endMs = date.atTime(9, 0).atZone(zone).toInstant().toEpochMilli()
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, title.take(120))
            putExtra(CalendarContract.Events.DESCRIPTION, description.take(500))
            if (location.isNotBlank()) putExtra(CalendarContract.Events.EVENT_LOCATION, location.take(80))
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMs)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMs)
        }
        runCatching { context.startActivity(intent) }
    }
}
