package com.example.ui.share

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.calc.PanchangCalculator
import com.example.data.model.CalendarSystem
import com.example.data.model.CityLocation
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

/**
 * Generates a clean printable A4 PDF Panchang sheet (single month or full year)
 * saved privately to cache/shares/ and shared via FileProvider — zero storage permissions.
 */
object PanchangPdfExporter {

    fun exportAndShare(
        context: Context,
        year: Int,
        monthOrNull: Int?,
        city: CityLocation,
        calendarSystem: CalendarSystem
    ): Result<File> = runCatching {
        val doc = PdfDocument()
        val pageWidth = 595 // A4 points @ 72dpi
        val pageHeight = 842
        val months = if (monthOrNull != null) listOf(monthOrNull) else (1..12).toList()

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(122, 31, 24)
            textSize = 16f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = 9.5f
        }
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val rowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 7.6f
        }
        val bgPaint = Paint()
        val dayFmt = DateTimeFormatter.ofPattern("dd EEE")

        months.forEachIndexed { idx, month ->
            val ym = YearMonth.of(year, month)
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, idx + 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            canvas.drawText(
                "Surya Panchang — ${ym.month.name.lowercase().replaceFirstChar { it.uppercase() }} $year",
                28f, 38f, titlePaint
            )
            canvas.drawText(
                "${city.name} (${city.region}) • ${calendarSystem.label} Calendar • Vikram Samvat ${year + 57}",
                28f, 54f, subtitlePaint
            )

            // Table header
            val topY = 66f
            val rowH = 22.5f
            bgPaint.color = Color.rgb(122, 31, 24)
            canvas.drawRect(24f, topY, pageWidth - 24f, topY + 20f, bgPaint)
            canvas.drawText("Date", 30f, topY + 13f, headerPaint)
            canvas.drawText("Tithi (Paksha)", 88f, topY + 13f, headerPaint)
            canvas.drawText("Nakshatra", 204f, topY + 13f, headerPaint)
            canvas.drawText("Sunrise/Set", 290f, topY + 13f, headerPaint)
            canvas.drawText("Rahu Kaal", 386f, topY + 13f, headerPaint)
            canvas.drawText("Festival / Vrat", 470f, topY + 13f, headerPaint)

            var y = topY + 20f
            for (day in 1..ym.lengthOfMonth()) {
                val date = LocalDate.of(year, month, day)
                val p = PanchangCalculator.calculate(date, city, calendarSystem)
                bgPaint.color = if (day % 2 == 0) Color.rgb(252, 246, 236) else Color.WHITE
                canvas.drawRect(24f, y, pageWidth - 24f, y + rowH, bgPaint)

                val pakshaShort = if (p.paksha.contains("Shukla", true)) "Sh" else "Kr"
                val festLabel = p.festivals.firstOrNull()?.name?.take(20).orEmpty()

                canvas.drawText(date.format(dayFmt), 30f, y + 14f, rowPaint)
                canvas.drawText("${p.tithiName} ($pakshaShort)", 88f, y + 14f, rowPaint)
                canvas.drawText(p.nakshatraName.take(15), 204f, y + 14f, rowPaint)
                canvas.drawText("${p.sunriseTime}/${p.sunsetTime}", 290f, y + 14f, rowPaint)
                canvas.drawText(p.rahuKaal.timingWindow.take(17), 386f, y + 14f, rowPaint)
                canvas.drawText(festLabel, 470f, y + 14f, rowPaint)
                y += rowH
            }

            canvas.drawText(
                "Generated offline by Surya Panchang • Page ${idx + 1} of ${months.size}",
                28f, pageHeight - 20f, subtitlePaint
            )
            doc.finishPage(page)
        }

        val dir = File(context.cacheDir, "shares").apply { mkdirs() }
        val suffix = if (monthOrNull != null) "${year}_${"%02d".format(monthOrNull)}" else "$year"
        val file = File(dir, "surya_panchang_${city.name.replace(" ", "_").lowercase()}_$suffix.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Surya Panchang PDF ($suffix)")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Panchang PDF"))
        file
    }
}
