package com.chandilab.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.chandilab.app.domain.AppSettings
import com.chandilab.app.domain.Formatters
import com.chandilab.app.domain.SampleItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Generates a studio-lit, perforated digital silver assay receipt card (PNG)
 * completely offline for sharing crisp, trustworthy test results via WhatsApp.
 */
object ReceiptShareCard {

    suspend fun generateCardPng(
        context: Context,
        item: SampleItem,
        settings: AppSettings
    ): File = withContext(Dispatchers.IO) {
        val w = 1080
        val h = 1380
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        // Studio cool-slate backdrop gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(Color.parseColor("#DDE8F7"), Color.parseColor("#C7D8EE")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // Perforated paper card bounds
        val left = 84f
        val top = 90f
        val right = w - 84f
        val bottom = h - 100f
        val toothW = 36f
        val toothH = 20f

        val cardPath = Path().apply {
            val cr = 44f
            moveTo(left + cr, top)
            lineTo(right - cr, top)
            quadTo(right, top, right, top + cr)
            lineTo(right, bottom - toothH)
            // Zig-zag perforated thermal receipt bottom edge
            var x = right
            while (x > left + toothW / 2f) {
                lineTo((x - toothW / 2f).coerceAtLeast(left), bottom)
                lineTo((x - toothW).coerceAtLeast(left), bottom - toothH)
                x -= toothW
            }
            lineTo(left, top + cr)
            quadTo(left, top, left + cr, top)
            close()
        }

        // Soft floating shadow
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2E143266")
            setShadowLayer(42f, 0f, 22f, Color.parseColor("#400E2A5C"))
        }
        c.drawPath(cardPath, shadowPaint)

        // Crisp white card body
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFFFFF") }
        c.drawPath(cardPath, cardPaint)

        // Clip inside card for top cobalt metallic banner
        c.save()
        c.clipPath(cardPath)
        val bannerBottom = top + 270f
        val bannerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                left, top, right, bannerBottom,
                intArrayOf(Color.parseColor("#1D84FF"), Color.parseColor("#104BC0"), Color.parseColor("#0D2E80")),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        c.drawRect(left, top, right, bannerBottom, bannerPaint)

        // Subtle metallic specular sheen across banner
        val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                left + 120f, top, left + 460f, bannerBottom,
                intArrayOf(Color.TRANSPARENT, Color.argb(42, 255, 255, 255), Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP
            )
        }
        c.drawRect(left, top, right, bannerBottom, sheenPaint)

        // Monogram Ag squircle badge
        val badgeRect = RectF(left + 56f, top + 56f, left + 162f, top + 162f)
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(48, 255, 255, 255) }
        c.drawRoundRect(badgeRect, 28f, 28f, badgePaint)
        val badgeStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.argb(110, 255, 255, 255)
        }
        c.drawRoundRect(badgeRect, 28f, 28f, badgeStroke)

        val monoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 48f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        c.drawText("Ag", badgeRect.centerX(), badgeRect.centerY() + 17f, monoPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 44f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        c.drawText(settings.labName.take(28), left + 190f, top + 104f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DCEBFF")
            textSize = 27f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        c.drawText("Silver Purity Assay Receipt  ·  ${item.sample.reportNo}", left + 190f, top + 148f, subPaint)

        val datePillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(40, 255, 255, 255) }
        val dateRect = RectF(left + 56f, top + 194f, left + 430f, top + 242f)
        c.drawRoundRect(dateRect, 14f, 14f, datePillPaint)
        val dateTxt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        c.drawText(Formatters.dateTime(item.sample.createdAt), dateRect.left + 22f, dateRect.centerY() + 9f, dateTxt)
        c.restore()

        // Purity hero medallion strip
        val purity = item.sample.purityPercent
        val purityHex = when {
            purity >= 92.5 -> "#146C34"
            purity >= 80.0 -> "#B45309"
            else -> "#B91C1C"
        }
        val purityBgHex = when {
            purity >= 92.5 -> "#E8F5ED"
            purity >= 80.0 -> "#FEF4DC"
            else -> "#FEE8E8"
        }
        val heroRect = RectF(left + 56f, bannerBottom + 44f, right - 56f, bannerBottom + 236f)
        val heroFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor(purityBgHex) }
        c.drawRoundRect(heroRect, 30f, 30f, heroFill)
        val heroBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.parseColor(purityHex).let { Color.argb(80, Color.red(it), Color.green(it), Color.blue(it)) }
        }
        c.drawRoundRect(heroRect, 30f, 30f, heroBorder)

        val pLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#445063")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        c.drawText("TESTED SILVER TOUCH (PURITY)", heroRect.left + 38f, heroRect.top + 66f, pLabelPaint)

        val pValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(purityHex)
            textSize = 86f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        c.drawText(Formatters.purity(purity), heroRect.left + 38f, heroRect.top + 158f, pValuePaint)

        val gradeLabel = when {
            purity >= 99.5 -> "FINE 999"
            purity >= 92.5 -> "STERLING 925"
            purity >= 80.0 -> "STANDARD"
            purity >= 60.0 -> "MEDIUM"
            else -> "LOW GRADE"
        }
        val chipW = 228f
        val chipRect = RectF(heroRect.right - chipW - 32f, heroRect.centerY() - 32f, heroRect.right - 32f, heroRect.centerY() + 32f)
        val chipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor(purityHex) }
        c.drawRoundRect(chipRect, 18f, 18f, chipPaint)
        val chipTxt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 25f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        c.drawText(gradeLabel, chipRect.centerX(), chipRect.centerY() + 9f, chipTxt)

        // Detail rows
        val rows = buildList {
            add("Customer" to item.customer.name)
            add("Ornament" to "${item.sample.ornamentType} (${item.sample.pieces} pcs)")
            add("Gross Weight" to Formatters.grams(item.sample.grossWeightG))
            add("Fine Silver" to Formatters.grams(item.sample.fineSilverG))
            if (item.sample.testMode == "SIKAA_TITRATION") {
                val tw = item.sample.beforeTestWeightG.takeIf { it > 0.0 } ?: item.sample.sampleTakenG
                add("Sikaa / Wt / Reading" to "${String.format("%.2f", item.sample.sikaaValue)} · ${Formatters.gramsPlain(tw)}g · ${String.format("%.3f", item.sample.chemicalReading)}")
            }
            add("Report Type" to if (item.sample.certificateRequested) "With Certificate" else "Test Only")
            if (item.sample.testingFee > 0.0) {
                add("Testing Fee" to Formatters.rupees(item.sample.testingFee))
                add("Paid / Balance" to "${Formatters.rupees(item.sample.amountPaid)}  ·  Due ${Formatters.rupees(item.amountDue)}")
            }
        }

        val kPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#546275")
            textSize = 29f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val vPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E3EAF3")
            strokeWidth = 2f
        }

        var y = heroRect.bottom + 90f
        rows.forEachIndexed { idx, (k, v) ->
            c.drawText(k, left + 56f, y, kPaint)
            c.drawText(v.take(32), right - 56f, y, vPaint)
            if (idx < rows.lastIndex) {
                c.drawLine(left + 56f, y + 26f, right - 56f, y + 26f, divPaint)
            }
            y += 72f
        }

        // Verified seal footer bar
        val sealLineY = bottom - 150f
        val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 2.5f
            pathEffect = android.graphics.DashPathEffect(floatArrayOf(12f, 10f), 0f)
        }
        c.drawLine(left + 56f, sealLineY, right - 56f, sealLineY, dashPaint)

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 25f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val contact = settings.phone.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()
        c.drawText("Assay result based on the tested sample$contact", left + 56f, sealLineY + 54f, footerPaint)
        c.drawText("Verified offline record · ${settings.ownerName}", left + 56f, sealLineY + 92f, footerPaint)

        // Small cobalt verified stamp circle on bottom right
        val stampCx = right - 102f
        val stampCy = sealLineY + 68f
        val stampFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1462D8") }
        c.drawCircle(stampCx, stampCy, 42f, stampFill)
        val checkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 7f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val checkPath = Path().apply {
            moveTo(stampCx - 16f, stampCy + 2f)
            lineTo(stampCx - 4f, stampCy + 14f)
            lineTo(stampCx + 18f, stampCy - 12f)
        }
        c.drawPath(checkPath, checkPaint)

        val dir = File(context.cacheDir, "shared_receipts").apply { mkdirs() }
        val safeNo = item.sample.reportNo.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val out = File(dir, "receipt_${safeNo}.png")
        FileOutputStream(out).use { fos ->
            bmp.compress(Bitmap.CompressFormat.PNG, 95, fos)
        }
        bmp.recycle()
        out
    }
}
