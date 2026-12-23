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
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

enum class CardThemePreset(
    val label: String,
    val startColor: Int,
    val endColor: Int,
    val accentColor: Int,
    val textColor: Int
) {
    SAFFRON("Saffron Dawn", 0xFFFFE0B2.toInt(), 0xFFFFB74D.toInt(), 0xFF8E2400.toInt(), 0xFF3E1900.toInt()),
    LOTUS("Sacred Lotus", 0xFFFCE4EC.toInt(), 0xFFF48FB1.toInt(), 0xFF880E4F.toInt(), 0xFF3B0622.toInt()),
    MIDNIGHT("Starlight Indigo", 0xFF1A237E.toInt(), 0xFF3949AB.toInt(), 0xFFFFD54F.toInt(), 0xFFFFFFFF.toInt()),
    FOREST("Vrindavan Sage", 0xFFE8F5E9.toInt(), 0xFFA5D6A7.toInt(), 0xFF1B5E20.toInt(), 0xFF0D2E10.toInt())
}

object GreetingCardHelper {

    fun renderCardBitmap(
        theme: CardThemePreset,
        occasionTitle: String,
        quote: String,
        dateSummary: String,
        familyName: String
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                theme.startColor, theme.endColor, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Inner ornamental frame
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = theme.accentColor
            alpha = 180
        }
        canvas.drawRoundRect(RectF(48f, 48f, width - 48f, height - 48f), 42f, 42f, borderPaint)
        borderPaint.strokeWidth = 2f
        borderPaint.alpha = 110
        canvas.drawRoundRect(RectF(68f, 68f, width - 68f, height - 68f), 32f, 32f, borderPaint)

        // Sun motif
        val sunPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            alpha = 38
        }
        canvas.drawCircle(width / 2f, 240f, 115f, sunPaint)
        sunPaint.alpha = 230
        val omPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            textSize = 96f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("ॐ", width / 2f, 272f, omPaint)

        // Occasion Title
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            textSize = 68f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        drawCenteredTextBlock(canvas, occasionTitle.trim().ifBlank { "Shubh Suprabhat" }, titlePaint, width - 160, 410f)

        // Quote body
        val quotePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.textColor
            textSize = 44f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        drawCenteredTextBlock(canvas, quote.trim(), quotePaint, width - 200, 620f)

        // Date / Tithi badge
        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.textColor
            textSize = 34f
            alpha = 210
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        drawCenteredTextBlock(canvas, dateSummary, metaPaint, width - 180, 990f)

        // Family sender signoff
        if (familyName.isNotBlank()) {
            val senderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.accentColor
                textSize = 40f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
            }
            canvas.drawText("— ${familyName.trim().take(40)}", width / 2f, 1140f, senderPaint)
        }

        // Subtle footer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(170, Color.red(theme.textColor), Color.green(theme.textColor), Color.blue(theme.textColor))
            textSize = 28f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Surya Panchang", width / 2f, 1255f, footerPaint)

        return bmp
    }

    private fun drawCenteredTextBlock(
        canvas: Canvas,
        text: String,
        paint: TextPaint,
        maxWidth: Int,
        topY: Float
    ) {
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, maxWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(10f, 1.15f)
            .build()
        canvas.save()
        canvas.translate((canvas.width - maxWidth) / 2f, topY)
        layout.draw(canvas)
        canvas.restore()
    }

    fun shareCardPng(
        context: Context,
        theme: CardThemePreset,
        occasionTitle: String,
        quote: String,
        dateSummary: String,
        familyName: String
    ) {
        val dir = File(context.cacheDir, "shares").apply { mkdirs() }
        val file = File(dir, "surya_greeting_${System.currentTimeMillis()}.png")
        val bmp = renderCardBitmap(theme, occasionTitle, quote, dateSummary, familyName)
        try {
            FileOutputStream(file).use { out ->
                bmp.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
        } finally {
            bmp.recycle()
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "$occasionTitle\n$dateSummary")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Greeting Card"))
    }
}
