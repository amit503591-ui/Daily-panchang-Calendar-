package com.example.ui.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.example.data.model.DailyPanchang
import com.example.data.model.DailyRashifal
import java.io.File
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Renders a festive, high-resolution shareable Panchang card PNG into the confined
 * `cache/shares/` directory and shares it via FileProvider with zero storage permissions.
 */
object PanchangShareHelper {

    fun shareDailyCard(
        context: Context,
        panchang: DailyPanchang,
        rashifal: DailyRashifal? = null
    ): Result<Unit> = runCatching {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Festive maroon & warm saffron vertical gradient background
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    Color.parseColor("#7A1E1E"),
                    Color.parseColor("#4E1313"),
                    Color.parseColor("#24110D")
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Decorative outer gold border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = Color.parseColor("#E5B75D")
        }
        canvas.drawRoundRect(RectF(44f, 44f, width - 44f, height - 44f), 42f, 42f, borderPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5CE7A")
            textSize = 44f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EAD8BA")
            textSize = 30f
            textAlign = Paint.Align.CENTER
        }
        val heroPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFF9ED")
            textSize = 68f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val sectionTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5CE7A")
            textSize = 26f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFFFFF")
            textSize = 34f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D8C6A8")
            textSize = 26f
        }
        val cardFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2AFFFFFF")
            style = Paint.Style.FILL
        }

        // Header
        canvas.drawText("☀  SURYA PANCHANG", width / 2f, 130f, titlePaint)
        val dateText = panchang.date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.US))
        canvas.drawText("$dateText  •  ${panchang.city.name}", width / 2f, 182f, subtitlePaint)

        // Hero Tithi
        canvas.drawText("${panchang.paksha} ${panchang.tithiName}", width / 2f, 290f, heroPaint)
        canvas.drawText(
            "${panchang.lunarMonthName}  •  Vikram Samvat ${panchang.vikramSamvat}",
            width / 2f,
            344f,
            subtitlePaint
        )

        // Core Panchang grid cards
        val drawInfoCard = { rect: RectF, label: String, value: String, extra: String ->
            canvas.drawRoundRect(rect, 26f, 26f, cardFillPaint)
            canvas.drawText(label.uppercase(Locale.US), rect.left + 30f, rect.top + 48f, sectionTitlePaint)
            canvas.drawText(value, rect.left + 30f, rect.top + 98f, valuePaint)
            if (extra.isNotBlank()) {
                canvas.drawText(extra, rect.left + 30f, rect.top + 138f, mutedPaint)
            }
        }

        drawInfoCard(RectF(84f, 405f, 520f, 575f), "Tithi Ends", panchang.tithiName, panchang.tithiEndTime)
        drawInfoCard(
            RectF(560f, 405f, 996f, 575f),
            "Nakshatra",
            panchang.nakshatraName,
            "Pada ${panchang.nakshatraPada} • ${panchang.nakshatraEndTime}"
        )
        drawInfoCard(RectF(84f, 605f, 520f, 775f), "Yoga & Karana", panchang.yogaName, panchang.karanaName)
        drawInfoCard(
            RectF(560f, 605f, 996f, 775f),
            "Sun Cycle",
            "↑ ${panchang.sunriseTime}",
            "↓ ${panchang.sunsetTime}"
        )

        val abhijit = panchang.auspiciousMuhurats.firstOrNull { it.title == "Abhijit Muhurat" }?.timingWindow
            ?: panchang.auspiciousMuhurats.firstOrNull()?.timingWindow.orEmpty()
        drawInfoCard(
            RectF(84f, 805f, 520f, 975f),
            "Abhijit Muhurat",
            "Auspicious",
            abhijit
        )
        drawInfoCard(
            RectF(560f, 805f, 996f, 975f),
            "Rahu Kaal",
            "Avoid New Starts",
            panchang.rahuKaal.timingWindow
        )

        // Optional Rashifal or Festival highlight strip
        val highlightRect = RectF(84f, 1015f, 996f, 1185f)
        canvas.drawRoundRect(highlightRect, 28f, 28f, cardFillPaint)
        val festivalLine = panchang.festivals.firstOrNull()?.name
        if (festivalLine != null) {
            canvas.drawText("TODAY'S OBSERVANCE", highlightRect.left + 32f, highlightRect.top + 52f, sectionTitlePaint)
            canvas.drawText(festivalLine, highlightRect.left + 32f, highlightRect.top + 104f, valuePaint)
            canvas.drawText(panchang.festivals.first().subtitle.take(48), highlightRect.left + 32f, highlightRect.top + 144f, mutedPaint)
        } else if (rashifal != null) {
            canvas.drawText("${rashifal.rashi.sanskritName.uppercase(Locale.US)} RASHIFAL", highlightRect.left + 32f, highlightRect.top + 52f, sectionTitlePaint)
            canvas.drawText("${rashifal.moodLabel} • Score ${rashifal.score}/100", highlightRect.left + 32f, highlightRect.top + 104f, valuePaint)
            canvas.drawText("Lucky: ${rashifal.luckyColor} • #${rashifal.luckyNumber} • ${rashifal.luckyTime}", highlightRect.left + 32f, highlightRect.top + 144f, mutedPaint)
        } else {
            canvas.drawText("SUBH MESSAGE", highlightRect.left + 32f, highlightRect.top + 52f, sectionTitlePaint)
            canvas.drawText("May Lord Surya bless your day", highlightRect.left + 32f, highlightRect.top + 104f, valuePaint)
            canvas.drawText("Disha Shool: Avoid travel ${panchang.dishaShool}", highlightRect.left + 32f, highlightRect.top + 144f, mutedPaint)
        }

        // Footer watermark
        canvas.drawText(
            "Generated with Surya Panchang • Daily Tithi, Muhurat & Temples",
            width / 2f,
            1268f,
            subtitlePaint
        )

        val shareDir = File(context.cacheDir, "shares").apply { mkdirs() }
        shareDir.listFiles()?.forEach { it.delete() }
        val file = File(shareDir, "panchang_${panchang.date}.png")
        file.outputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_TEXT,
                "Surya Panchang (${panchang.date}): ${panchang.paksha} ${panchang.tithiName}, ${panchang.nakshatraName}. Abhijit Muhurat: $abhijit."
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Daily Panchang Card").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }

    /**
     * Removes temporary share cards and `.ics` calendar exports from `cache/shares/`
     * and returns the total number of bytes reclaimed.
     */
    fun clearShareCache(context: Context): Long {
        val shareDir = File(context.cacheDir, "shares")
        if (!shareDir.exists()) return 0L
        var freed = 0L
        shareDir.listFiles()?.forEach { file ->
            if (file.isFile) {
                val len = file.length()
                if (file.delete()) freed += len
            }
        }
        return freed
    }
}
