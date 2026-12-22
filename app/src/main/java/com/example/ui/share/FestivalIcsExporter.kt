package com.example.ui.share

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.calc.PanchangCalculator
import com.example.data.model.CalendarSystem
import com.example.data.model.CityLocation
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Generates an RFC 5545 `.ics` calendar file containing the next 12 months of
 * Hindu festivals, Ekadashi, Pradosh, Purnima, Amavasya, and Sankranti observances,
 * and shares it via FileProvider with zero storage permissions.
 */
object FestivalIcsExporter {
    private val ICS_DATE = DateTimeFormatter.ofPattern("yyyyMMdd")

    fun buildIcsContent(
        startDate: LocalDate = LocalDate.now(),
        monthsAhead: Int = 12,
        city: CityLocation = CityLocation.DEFAULT,
        calendarSystem: CalendarSystem = CalendarSystem.PURNIMANTA
    ): String {
        val sb = StringBuilder()
        sb.appendLine("BEGIN:VCALENDAR")
        sb.appendLine("VERSION:2.0")
        sb.appendLine("PRODID:-//Surya Panchang//Vedic Festival Calendar//EN")
        sb.appendLine("CALSCALE:GREGORIAN")
        sb.appendLine("X-WR-CALNAME:Surya Panchang Festivals")

        val baseMonth = startDate.withDayOfMonth(1)
        for (m in 0 until monthsAhead) {
            val target = baseMonth.plusMonths(m.toLong())
            val festivals = PanchangCalculator.getFestivalsForMonth(
                year = target.year,
                month = target.monthValue,
                city = city,
                calendarSystem = calendarSystem
            )
            festivals.forEachIndexed { idx, fest ->
                val ds = fest.date.format(ICS_DATE)
                val endDs = fest.date.plusDays(1).format(ICS_DATE)
                val summary = escapeIcs(fest.name)
                val desc = escapeIcs(fest.subtitle)
                sb.appendLine("BEGIN:VEVENT")
                sb.appendLine("UID:${fest.date}-$idx@suryapanchang.app")
                sb.appendLine("DTSTAMP:${startDate.format(ICS_DATE)}T060000Z")
                sb.appendLine("DTSTART;VALUE=DATE:$ds")
                sb.appendLine("DTEND;VALUE=DATE:$endDs")
                sb.appendLine("SUMMARY:$summary")
                sb.appendLine("DESCRIPTION:$desc")
                sb.appendLine("END:VEVENT")
            }
        }
        sb.appendLine("END:VCALENDAR")
        return sb.toString()
    }

    fun exportAndShare(
        context: Context,
        city: CityLocation,
        calendarSystem: CalendarSystem
    ): Boolean {
        return runCatching {
            val content = buildIcsContent(LocalDate.now(), 12, city, calendarSystem)
            val shareDir = File(context.cacheDir, "shares").apply { mkdirs() }
            shareDir.listFiles { f -> f.name.endsWith(".ics", ignoreCase = true) }?.forEach { it.delete() }
            val file = File(shareDir, "surya_panchang_festivals_${LocalDate.now().year}.ics")
            file.writeText(content, Charsets.UTF_8)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/calendar"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Surya Panchang Yearly Festival Calendar")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(
                Intent.createChooser(intent, "Export Yearly Festival Calendar (.ics)").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
            true
        }.getOrDefault(false)
    }

    private fun escapeIcs(raw: String): String = raw
        .replace("\\", "\\\\")
        .replace(",", "\\,")
        .replace(";", "\\;")
        .replace("\n", "\\n")
}
