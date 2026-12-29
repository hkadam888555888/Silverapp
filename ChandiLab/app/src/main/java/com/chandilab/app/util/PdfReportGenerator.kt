package com.chandilab.app.util

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.chandilab.app.R
import com.chandilab.app.data.db.ExpenseEntity
import com.chandilab.app.domain.AppSettings
import com.chandilab.app.domain.Calculations
import com.chandilab.app.domain.Formatters
import com.chandilab.app.domain.OrnamentStat
import com.chandilab.app.domain.PeriodStats
import com.chandilab.app.domain.PurityBand
import com.chandilab.app.domain.RegisterRow
import com.chandilab.app.domain.SampleItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

class PdfReportGenerator(private val context: Context) {
    private val reportsDir: File
        get() = File(context.cacheDir, "reports").apply { if (!exists()) mkdirs() }

    private fun paint(
        color: Int = Color.parseColor("#181D24"),
        size: Float = 10f,
        bold: Boolean = false,
        align: Paint.Align = Paint.Align.LEFT
    ) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        textSize = size
        textAlign = align
        typeface = if (bold) Typeface.create(Typeface.DEFAULT, Typeface.BOLD) else Typeface.DEFAULT
    }

    private fun fillPaint(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style = Paint.Style.FILL
    }

    private fun strokePaint(color: Int, width: Float = 1f) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style = Paint.Style.STROKE
        strokeWidth = width
    }

    /**
     * Generates a 1:1 digital PDF replica of the official SANDESH SILVER TOUCH REFINERY
     * "Silver Sample Certificate" filled dynamically with the sample details, 4-digit
     * serial number (1000..9999), date stamp, and XX.YY purity stamp.
     */
    suspend fun generateOfficialCertificate(
        item: SampleItem,
        settings: AppSettings,
        certificateNo: Int
    ): File = withContext(Dispatchers.IO) {
        val pageW = 600
        val pageH = 800
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, 1).create())
        val c = page.canvas

        val green = Color.parseColor("#1B7D48")
        val red = Color.parseColor("#B82B24")
        val sealRed = Color.parseColor("#A92622")
        val stampRed = Color.parseColor("#C42E2A")
        val inkBlue = Color.parseColor("#193A8E")
        val paper = Color.parseColor("#FAFBF9")
        val darkInk = Color.parseColor("#1B2026")

        // Paper background
        c.drawRect(0f, 0f, pageW.toFloat(), pageH.toFloat(), fillPaint(paper))

        // Classic double forest-green border
        c.drawRect(24f, 24f, 576f, 776f, strokePaint(green, 3.8f))
        c.drawRect(31.5f, 31.5f, 568.5f, 768.5f, strokePaint(green, 1.4f))

        // Top Gujarati blessings
        val mantraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = sealRed
            textSize = 13.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        c.drawText("|| સિદ્ધનાથ પ્રસન્ન ||", 46f, 58f, mantraPaint)
        mantraPaint.textAlign = Paint.Align.RIGHT
        c.drawText("|| ગણેશ પ્રસન્ન ||", 554f, 58f, mantraPaint)

        // Hero semi-circular red arch ("SANDESH")
        val cx = 300f
        val archBaseY = 232f
        val outerR = 166f
        val innerR = 114f
        val outerOval = RectF(cx - outerR, archBaseY - outerR, cx + outerR, archBaseY + outerR)
        val innerOval = RectF(cx - innerR, archBaseY - innerR, cx + innerR, archBaseY + innerR)
        val archPath = Path().apply {
            arcTo(outerOval, 180f, 180f, true)
            lineTo(cx + innerR, archBaseY)
            arcTo(innerOval, 0f, -180f, false)
            close()
        }
        c.drawPath(archPath, fillPaint(red))

        // Curved white serif letters "SANDESH" inside the arch band
        val archLetterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 44f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        drawArchLetters(c, "SANDESH", cx, archBaseY, 140f, 198f, 342f, archLetterPaint)

        // Exact extracted eagle emblem inside the arch
        try {
            val eagleOpts = BitmapFactory.Options().apply { inScaled = false }
            BitmapFactory.decodeResource(context.resources, R.drawable.str_eagle, eagleOpts)?.let { eagle ->
                val targetW = 108f
                val targetH = targetW * (eagle.height.toFloat() / eagle.width.coerceAtLeast(1).toFloat())
                val left = cx - targetW / 2f
                val top = 203f - targetH
                val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                c.drawBitmap(eagle, null, RectF(left, top, left + targetW, top + targetH), bmpPaint)
                eagle.recycle()
            }
        } catch (_: Exception) {
            // Leave arch center clean if resource decoding fails
        }

        // Crisp "STR" rectangular emblem box right under the eagle
        val strRect = RectF(268f, 206f, 332f, 231f)
        c.drawRect(strRect, fillPaint(paper))
        c.drawRect(strRect, strokePaint(red, 1.8f))
        val strPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = red
            textSize = 18.5f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        c.drawText("STR", cx, 225.5f, strPaint)

        // "SILVER TOUCH REFINERY" full red-bordered box
        val titleBox = RectF(84f, 236f, 516f, 275f)
        c.drawRect(titleBox, fillPaint(paper))
        c.drawRect(titleBox, strokePaint(red, 1.9f))
        val refineryTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = red
            textSize = 27f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.03f
        }
        c.drawText("SILVER TOUCH REFINERY", cx, 265f, refineryTitle)

        // Address line in bold forest green
        val addrPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = green
            textSize = 15.6f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        c.drawText("Sant Kabir Road, 1, Bramhaniyapara, RAJKOT-360 003.", cx, 300f, addrPaint)

        // Serial No. (1000..9999) — left
        val labelGreenBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = green
            textSize = 19.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        c.drawText("No.", 50f, 374f, labelGreenBold)

        val safeCertNo = certificateNo.coerceIn(1000, 9999)
        val serialStampPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = stampRed
            alpha = 232
            textSize = 24f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        c.drawText(safeCertNo.toString().padStart(4, '0'), 93f, 374f, serialStampPaint)

        // Center circular Rajkot Silver Touch Association Seal (vector crisp)
        drawAssociationSeal(c, cx, 366f, 54f, 34.5f, sealRed, green, paper)

        // Date stamp — right (angled slightly like real rubber stamp)
        c.drawText("Dt.", 370f, 374f, labelGreenBold)
        val dateStampText = SimpleDateFormat("d MMM yyyy", Locale.US)
            .format(Date(item.sample.createdAt))
            .uppercase(Locale.US)
        val dateStampPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = stampRed
            alpha = 228
            textSize = 21.5f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.04f
        }
        while (dateStampPaint.measureText(dateStampText) > 136f && dateStampPaint.textSize > 14f) {
            dateStampPaint.textSize -= 0.5f
        }
        c.save()
        c.rotate(4.5f, 476f, 366f)
        c.drawText(dateStampText, 476f, 373f, dateStampPaint)
        c.restore()

        // "Silver Sample Certificate" red oval pill outline
        val pillRect = RectF(108f, 434f, 492f, 469f)
        c.drawRoundRect(pillRect, 24f, 24f, strokePaint(red, 2.2f))
        val certTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = red
            textSize = 23.5f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        c.drawText("Silver Sample Certificate", cx, 459.5f, certTitlePaint)

        // Script/italic green body labels matching physical slip
        val bodyGreen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = green
            textSize = 21f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
        }
        val lineGreen = strokePaint(green, 1.4f)
        val blueInk = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkBlue
            textSize = 21.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
        }

        // Line 1: Certified that the fineness of the Sample of
        c.drawText("Certified that the fineness of the Sample of", 54f, 504f, bodyGreen)

        // Line 2 & 3: Silver described as ________________ (blue ink dynamic ornament + optional description)
        c.drawText("Silver described as", 54f, 542f, bodyGreen)
        c.drawLine(244f, 545f, 546f, 545f, lineGreen)
        c.drawLine(54f, 583f, 546f, 583f, lineGreen)

        val descText = listOf(
            item.sample.ornamentType.trim(),
            item.sample.description.trim().takeIf { it.isNotEmpty() }
        ).filterNotNull().joinToString(" - ")
            .ifBlank { "Silver Sample" }

        val (firstLine, overflowLine) = splitForLineWidth(descText, 286f, blueInk)
        c.drawText(firstLine, 256f, 540f, blueInk)
        if (overflowLine.isNotEmpty()) {
            c.drawText(overflowLine, 64f, 578f, blueInk)
        }

        // Line 4: By the tenders Shri ________________ (blue ink customer name)
        c.drawText("By the tenders Shri", 54f, 620f, bodyGreen)
        c.drawLine(238f, 623f, 546f, 623f, lineGreen)
        val custName = item.customer.name.trim().ifBlank { "—" }
        val custPaint = Paint(blueInk)
        while (custPaint.measureText(custName) > 290f && custPaint.textSize > 14f) {
            custPaint.textSize -= 0.8f
        }
        c.drawText(custName, 250f, 618f, custPaint)

        // Line 5 (left): received ________   (right): big green rounded stamp box
        c.drawText("received", 54f, 676f, bodyGreen)
        c.drawLine(140f, 679f, 276f, 679f, lineGreen)
        val touchPlain = String.format(Locale.US, "%.2f", item.sample.purityPercent.coerceAtLeast(0.0))
        val smallTouchPaint = Paint(blueInk).apply {
            textAlign = Paint.Align.CENTER
            textSize = 20.5f
        }
        c.drawText(touchPlain, 208f, 674f, smallTouchPaint)

        // Rounded green result box with authentic red "XX.YY" stamp
        val boxRect = RectF(286f, 636f, 546f, 698f)
        c.drawRoundRect(boxRect, 11f, 11f, strokePaint(green, 2.1f))
        val stampTouchText = formatStampTouch(item.sample.purityPercent)
        val bigStampPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = stampRed
            alpha = 235
            textSize = 40f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        c.drawText(stampTouchText, boxRect.centerX() - 4f, boxRect.centerY() + 14f, bigStampPaint)

        // Subtle red corner bracket mimicking physical numbering/rubber stamp edge on right
        val edgeStamp = strokePaint(stampRed, 2.2f).apply { alpha = 155 }
        c.drawLine(boxRect.right - 22f, boxRect.bottom - 12f, boxRect.right - 12f, boxRect.bottom - 12f, edgeStamp)
        c.drawLine(boxRect.right - 12f, boxRect.bottom - 38f, boxRect.right - 12f, boxRect.bottom - 12f, edgeStamp)

        // Line 6: was on assay found to be
        c.drawText("was on assay found to be", 54f, 712f, bodyGreen)

        // Footer: For, SANDESH TOUCH REFINERY
        val forPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = red
            textSize = 15.8f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        c.drawText("For, SANDESH TOUCH REFINERY", 538f, 731f, forPaint)

        // Bottom disclaimer line
        val discPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkInk
            textSize = 14.5f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        c.drawText("We are responsible our Samples not for the whole lot", cx, 756f, discPaint)

        doc.finishPage(page)
        val outFile = File(reportsDir, "Certificate_${safeCertNo}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        outFile
    }

    private fun drawArchLetters(
        canvas: android.graphics.Canvas,
        text: String,
        cx: Float,
        cy: Float,
        radius: Float,
        startDeg: Float,
        endDeg: Float,
        paint: Paint
    ) {
        if (text.isEmpty()) return
        val step = if (text.length == 1) 0f else (endDeg - startDeg) / (text.length - 1)
        val fm = paint.fontMetrics
        val textOffsetY = -(fm.ascent + fm.descent) / 2f
        text.forEachIndexed { idx, ch ->
            val deg = startDeg + idx * step
            val rad = Math.toRadians(deg.toDouble())
            val x = cx + (radius * cos(rad)).toFloat()
            val y = cy + (radius * sin(rad)).toFloat()
            canvas.save()
            canvas.translate(x, y)
            canvas.rotate(deg + 90f)
            canvas.drawText(ch.toString(), 0f, textOffsetY, paint)
            canvas.restore()
        }
    }

    private fun drawAssociationSeal(
        canvas: android.graphics.Canvas,
        cx: Float,
        cy: Float,
        outerR: Float,
        innerR: Float,
        sealRed: Int,
        flaskGreen: Int,
        paperColor: Int
    ) {
        canvas.drawCircle(cx, cy, outerR, fillPaint(sealRed))
        canvas.drawCircle(cx, cy, innerR, fillPaint(paperColor))

        // Upper arc path for curved Gujarati association name
        val textR = (outerR + innerR) / 2f - 1.5f
        val textOval = RectF(cx - textR, cy - textR, cx + textR, cy + textR)
        val textArc = Path().apply {
            addArc(textOval, 148f, 244f)
        }
        val gujSealPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 10.6f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawTextOnPath("રાજકોટ સિલ્વર ટચ એસોસીએશન", textArc, 0f, 3.2f, gujSealPaint)

        // Bottom "• 033 •" stamp number inside ring
        val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 12f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.05f
        }
        canvas.drawText("033", cx, cy + outerR - 5.2f, numPaint)
        canvas.drawCircle(cx - 18.5f, cy + outerR - 9.2f, 2.3f, fillPaint(Color.WHITE))
        canvas.drawCircle(cx + 18.5f, cy + outerR - 9.2f, 2.3f, fillPaint(Color.WHITE))

        // Inner forest-green conical lab flask with graduated lines and Y-fork dropper rod
        val fStroke = strokePaint(flaskGreen, 2.0f).apply {
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val flaskPath = Path().apply {
            moveTo(cx - 6.5f, cy - 16f)
            lineTo(cx + 6.5f, cy - 16f)
            moveTo(cx - 5f, cy - 16f)
            lineTo(cx - 5f, cy - 6f)
            lineTo(cx - 18f, cy + 16f)
            quadTo(cx - 19f, cy + 21f, cx - 13f, cy + 21f)
            lineTo(cx + 13f, cy + 21f)
            quadTo(cx + 19f, cy + 21f, cx + 18f, cy + 16f)
            lineTo(cx + 5f, cy - 6f)
            lineTo(cx + 5f, cy - 16f)
        }
        canvas.drawPath(flaskPath, fStroke)

        // Graduated liquid lines inside lower bulb
        val thinFlask = strokePaint(flaskGreen, 1.3f)
        canvas.drawLine(cx - 10.5f, cy + 5f, cx + 10.5f, cy + 5f, thinFlask)
        canvas.drawLine(cx - 13.5f, cy + 10.5f, cx + 13.5f, cy + 10.5f, thinFlask)
        canvas.drawLine(cx - 16f, cy + 15.8f, cx + 16f, cy + 15.8f, thinFlask)

        // Vertical glass stirrer rod with slight Y-fork top
        canvas.drawLine(cx, cy - 23f, cx, cy + 20.5f, strokePaint(flaskGreen, 1.8f))
        canvas.drawLine(cx - 8f, cy - 23.5f, cx, cy - 18.5f, strokePaint(flaskGreen, 1.6f))
        canvas.drawLine(cx + 8f, cy - 23.5f, cx, cy - 18.5f, strokePaint(flaskGreen, 1.6f))
    }

    private fun formatStampTouch(purityPercent: Double): String {
        val safe = if (purityPercent.isFinite()) purityPercent.coerceAtLeast(0.0) else 0.0
        val totalHundredths = (safe * 100.0).roundToInt()
        val whole = totalHundredths / 100
        val frac = totalHundredths % 100
        return "${whole.toString().padStart(2, '0')}.${frac.toString().padStart(2, '0')}"
    }

    private fun splitForLineWidth(text: String, maxWidth: Float, paint: Paint): Pair<String, String> {
        if (paint.measureText(text) <= maxWidth) return text to ""
        val words = text.split(" ")
        val first = StringBuilder()
        var idx = 0
        while (idx < words.size) {
            val candidate = if (first.isEmpty()) words[idx] else "$first ${words[idx]}"
            if (paint.measureText(candidate) <= maxWidth) {
                first.clear(); first.append(candidate)
                idx++
            } else break
        }
        return if (first.isEmpty()) {
            var cut = text.length
            while (cut > 1 && paint.measureText(text.substring(0, cut)) > maxWidth) cut--
            text.substring(0, cut) to text.substring(cut).trim()
        } else {
            first.toString() to words.subList(idx, words.size).joinToString(" ")
        }
    }

    suspend fun generateSampleReport(item: SampleItem, settings: AppSettings): File = withContext(Dispatchers.IO) {
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
        val c = page.canvas

        val royalBlue = Color.parseColor("#1D4ED8")
        val darkText = Color.parseColor("#111827")
        val mutedText = Color.parseColor("#4B5563")
        val cardBg = Color.parseColor("#F3F4F6")
        val border = Color.parseColor("#D1D5DB")
        val purityColor = when {
            item.sample.purityPercent >= 92.5 -> Color.parseColor("#15803D")
            item.sample.purityPercent >= 80.0 -> Color.parseColor("#B45309")
            else -> Color.parseColor("#B91C1C")
        }

        c.drawRect(0f, 0f, 595f, 108f, fillPaint(Color.parseColor("#141923")))
        var textStartX = 36f
        if (settings.logoPath.isNotBlank() && File(settings.logoPath).exists()) {
            try {
                BitmapFactory.decodeFile(settings.logoPath)?.let { logo ->
                    c.drawBitmap(logo, null, RectF(36f, 22f, 96f, 82f), null)
                    textStartX = 112f
                    logo.recycle()
                }
            } catch (_: Exception) {}
        }
        c.drawText(settings.labName.ifBlank { "ChandiLab" }, textStartX, 46f, paint(Color.WHITE, 20f, true))
        val subLine = listOfNotNull(
            settings.ownerName.takeIf { it.isNotBlank() },
            settings.phone.takeIf { it.isNotBlank() }?.let { "Ph: $it" }
        ).joinToString("  •  ")
        if (subLine.isNotBlank()) c.drawText(subLine, textStartX, 66f, paint(Color.parseColor("#CBD5E1"), 10f))
        if (settings.address.isNotBlank()) c.drawText(settings.address, textStartX, 82f, paint(Color.parseColor("#94A3B8"), 9f))

        c.drawText("SILVER ASSAY REPORT", 559f, 44f, paint(Color.parseColor("#E5B342"), 11f, true, Paint.Align.RIGHT))
        c.drawText(item.sample.reportNo, 559f, 64f, paint(Color.WHITE, 13f, true, Paint.Align.RIGHT))
        c.drawText(Formatters.date(item.sample.createdAt), 559f, 82f, paint(Color.parseColor("#CBD5E1"), 10f, false, Paint.Align.RIGHT))

        var y = 132f
        c.drawRoundRect(36f, y, 559f, y + 86f, 8f, 8f, fillPaint(cardBg))
        c.drawRoundRect(36f, y, 559f, y + 86f, 8f, 8f, strokePaint(border, 1f))
        c.drawText("CUSTOMER DETAILS", 52f, y + 20f, paint(royalBlue, 9f, true))
        c.drawText(item.customer.name.take(30), 52f, y + 40f, paint(darkText, 13f, true))
        if (item.customer.phone.isNotBlank()) c.drawText("Phone: ${item.customer.phone}", 52f, y + 57f, paint(mutedText, 10f))
        if (item.customer.village.isNotBlank()) c.drawText("Village/City: ${item.customer.village.take(28)}", 52f, y + 73f, paint(mutedText, 10f))

        c.drawLine(300f, y + 12f, 300f, y + 74f, strokePaint(border, 1f))
        c.drawText("ORNAMENT DETAILS", 316f, y + 20f, paint(royalBlue, 9f, true))
        c.drawText(item.sample.ornamentType.take(28), 316f, y + 40f, paint(darkText, 13f, true))
        val certLabel = if (item.sample.certificateRequested) "With Certificate" else "Test Only"
        c.drawText("Pieces: ${item.sample.pieces}  •  $certLabel", 316f, y + 57f, paint(mutedText, 10f))
        if (item.sample.description.isNotBlank()) c.drawText(item.sample.description.take(40), 316f, y + 73f, paint(mutedText, 10f))

        y += 108f
        val purityBg = when {
            item.sample.purityPercent >= 92.5 -> Color.parseColor("#ECFDF5")
            item.sample.purityPercent >= 80.0 -> Color.parseColor("#FFFBEB")
            else -> Color.parseColor("#FEF2F2")
        }
        c.drawRoundRect(36f, y, 559f, y + 114f, 10f, 10f, fillPaint(purityBg))
        c.drawRoundRect(36f, y, 559f, y + 114f, 10f, 10f, strokePaint(purityColor, 2.5f))
        c.drawText("TESTED SILVER TOUCH (PURITY)", 297.5f, y + 28f, paint(purityColor, 10f, true, Paint.Align.CENTER))
        c.drawText("${Formatters.purity(item.sample.purityPercent)} TOUCH", 297.5f, y + 70f, paint(purityColor, 34f, true, Paint.Align.CENTER))
        c.drawText(
            "Fine Silver Content: ${Formatters.grams(item.sample.fineSilverG)}   |   Sample Fine Silver: ${Formatters.grams(item.fineSilverInSampleG)}",
            297.5f, y + 96f, paint(darkText, 11f, true, Paint.Align.CENTER)
        )

        y += 138f
        c.drawText("ASSAY & WEIGHT BREAKDOWN", 36f, y, paint(royalBlue, 10f, true))
        y += 10f
        val assayRows = when (item.sample.testMode) {
            "WEIGHT_BASED" -> listOf(
                "Weight Before Test" to Formatters.grams(item.sample.beforeTestWeightG),
                "Pure Silver After Test" to Formatters.grams(item.sample.afterTestPureSilverG)
            )
            else -> emptyList()
        }
        val baseWeightRows = buildList {
            add("Gross Ornament Weight" to Formatters.grams(item.sample.grossWeightG))
            if (item.sample.testMode != "SIKAA_TITRATION" && item.sample.sampleTakenG > 0.0) {
                add("Sample Taken for Test" to Formatters.grams(item.sample.sampleTakenG))
            }
            add("Silver Retained by Lab ($certLabel)" to Formatters.grams(item.sample.keptByLabG))
            add("Returned to Customer" to Formatters.grams(item.returnedToCustomerG))
        }
        val rows = baseWeightRows + assayRows

        val rowH = 21f
        rows.forEachIndexed { idx, (label, value) ->
            val top = y + idx * rowH
            c.drawRect(36f, top, 559f, top + rowH, fillPaint(if (idx % 2 == 0) Color.WHITE else cardBg))
            c.drawRect(36f, top, 559f, top + rowH, strokePaint(border, 0.7f))
            c.drawText(label, 50f, top + 14.5f, paint(darkText, 9.8f))
            c.drawText(value, 545f, top + 14.5f, paint(darkText, 9.8f, true, Paint.Align.RIGHT))
        }
        y += rows.size * rowH + 16f

        c.drawRoundRect(36f, y, 559f, y + 52f, 8f, 8f, fillPaint(cardBg))
        c.drawRoundRect(36f, y, 559f, y + 52f, 8f, 8f, strokePaint(border, 1f))
        c.drawText("TESTING FEE", 52f, y + 18f, paint(mutedText, 8.5f, true))
        c.drawText(Formatters.rupees(item.sample.testingFee), 52f, y + 38f, paint(darkText, 12.5f, true))
        c.drawText("PAID", 200f, y + 18f, paint(mutedText, 8.5f, true))
        c.drawText(Formatters.rupees(item.sample.amountPaid), 200f, y + 38f, paint(Color.parseColor("#15803D"), 12.5f, true))
        c.drawText("BALANCE DUE", 340f, y + 18f, paint(mutedText, 8.5f, true))
        val dueColor = if (item.amountDue > 0.0) Color.parseColor("#B91C1C") else Color.parseColor("#15803D")
        c.drawText(Formatters.rupees(item.amountDue), 340f, y + 38f, paint(dueColor, 12.5f, true))
        c.drawText("STATUS", 545f, y + 18f, paint(mutedText, 8.5f, true, Paint.Align.RIGHT))
        c.drawText("${item.paymentStatus.label} (${item.paymentMode.label})", 545f, y + 38f, paint(darkText, 10.5f, true, Paint.Align.RIGHT))
        y += 66f

        val coverPath = item.coverImage?.filePath
        if (coverPath != null && File(coverPath).exists() && y < 680f) {
            try {
                BitmapFactory.decodeFile(coverPath)?.let { bmp ->
                    val maxH = (748f - y).coerceIn(60f, 125f)
                    val ratio = minOf(230f / bmp.width, maxH / bmp.height)
                    val drawW = bmp.width * ratio
                    val drawH = bmp.height * ratio
                    c.drawText("SAMPLE PHOTO", 36f, y + 10f, paint(royalBlue, 9f, true))
                    c.drawRect(34f, y + 14f, 38f + drawW, y + 18f + drawH, strokePaint(border, 1f))
                    c.drawBitmap(bmp, null, RectF(36f, y + 16f, 36f + drawW, y + 16f + drawH), null)
                    bmp.recycle()
                }
            } catch (_: Exception) {}
        }
        if (item.sample.notes.isNotBlank()) c.drawText("Notes: ${item.sample.notes.take(80)}", 300f, y + 32f, paint(mutedText, 9.5f))

        c.drawLine(375f, 768f, 559f, 768f, strokePaint(darkText, 1f))
        c.drawText("Tested By: ${item.sample.testedBy.ifBlank { settings.ownerName }}", 467f, 784f, paint(darkText, 10f, true, Paint.Align.CENTER))
        c.drawText("Authorized Signatory", 467f, 798f, paint(mutedText, 8.5f, false, Paint.Align.CENTER))
        c.drawLine(36f, 808f, 559f, 808f, strokePaint(border, 0.8f))
        c.drawText("Result based on the tested sample.", 36f, 824f, paint(mutedText, 9f, true))
        c.drawText("Generated by ${settings.labName}", 559f, 824f, paint(mutedText, 8.5f, false, Paint.Align.RIGHT))

        doc.finishPage(page)
        val outFile = File(reportsDir, "${item.sample.reportNo}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        outFile
    }

    suspend fun generateBusinessSummary(
        periodLabel: String,
        settings: AppSettings,
        stats: PeriodStats,
        registerRows: List<RegisterRow>,
        topCustomers: List<Pair<String, Double>>,
        ornamentStats: List<OrnamentStat>,
        purityCounts: Map<PurityBand, Int>,
        expenses: List<ExpenseEntity>
    ): File = withContext(Dispatchers.IO) {
        val doc = PdfDocument()
        val royalBlue = Color.parseColor("#1D4ED8")
        val darkText = Color.parseColor("#111827")
        val mutedText = Color.parseColor("#4B5563")
        val cardBg = Color.parseColor("#F3F4F6")
        val border = Color.parseColor("#D1D5DB")

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNum).create())
        var c = page.canvas

        c.drawRect(0f, 0f, 595f, 80f, fillPaint(Color.parseColor("#141923")))
        c.drawText(settings.labName, 36f, 38f, paint(Color.WHITE, 18f, true))
        c.drawText("Business Summary Report  •  $periodLabel", 36f, 58f, paint(Color.parseColor("#E5B342"), 11f, true))
        c.drawText("Generated ${Formatters.date(System.currentTimeMillis())}", 559f, 44f, paint(Color.parseColor("#CBD5E1"), 9.5f, false, Paint.Align.RIGHT))

        var y = 102f
        c.drawText("KEY PERFORMANCE SUMMARY", 36f, y, paint(royalBlue, 10f, true))
        y += 10f
        val kpis = listOf(
            "Samples Tested" to "${stats.sampleCount}",
            "Pieces" to "${stats.totalPieces}",
            "Gross Weight" to Formatters.grams(stats.grossWeightG),
            "Fine Silver" to if (stats.fineSilverG >= 1000.0) Formatters.kg(stats.fineSilverG) else Formatters.grams(stats.fineSilverG),
            "Weighted Purity" to Formatters.purity(stats.weightedAvgPurity),
            "Total Revenue" to Formatters.rupees(stats.totalRevenue),
            "Fees Collected" to Formatters.rupees(stats.feesCollected),
            "Retained Silver Val" to Formatters.rupees(stats.retainedSilverValue),
            "Expenses" to Formatters.rupees(stats.expenses),
            "Net Profit" to Formatters.rupees(stats.netProfit),
            "Dues Outstanding" to Formatters.rupees(stats.duesOutstanding),
            "Customers Served" to "${stats.customersServed}"
        )
        val colW = (523f - 18f) / 3f
        kpis.forEachIndexed { idx, (label, value) ->
            val left = 36f + (idx % 3) * (colW + 9f)
            val top = y + (idx / 3) * 48f
            c.drawRoundRect(left, top, left + colW, top + 40f, 6f, 6f, fillPaint(cardBg))
            c.drawRoundRect(left, top, left + colW, top + 40f, 6f, 6f, strokePaint(border, 0.7f))
            c.drawText(label, left + 10f, top + 14f, paint(mutedText, 8f, true))
            c.drawText(value, left + 10f, top + 31f, paint(darkText, 11.5f, true))
        }
        y += 4 * 48f + 16f
        c.drawText("REGISTER BREAKDOWN", 36f, y, paint(royalBlue, 10f, true))
        y += 10f

        val colX = floatArrayOf(36f, 130f, 182f, 250f, 320f, 392f, 455f, 559f)
        fun drawRegHeader(top: Float) {
            c.drawRect(36f, top, 559f, top + 22f, fillPaint(Color.parseColor("#1E293B")))
            c.drawText("Period", colX[0] + 6f, top + 15f, paint(Color.WHITE, 8f, true))
            c.drawText("Qty", colX[1] + 4f, top + 15f, paint(Color.WHITE, 8f, true))
            c.drawText("Gross(g)", colX[2] + 4f, top + 15f, paint(Color.WHITE, 8f, true))
            c.drawText("Fine(g)", colX[3] + 4f, top + 15f, paint(Color.WHITE, 8f, true))
            c.drawText("Fees", colX[4] + 4f, top + 15f, paint(Color.WHITE, 8f, true))
            c.drawText("Exp.", colX[5] + 4f, top + 15f, paint(Color.WHITE, 8f, true))
            c.drawText("Net / Dues", colX[7] - 6f, top + 15f, paint(Color.WHITE, 8f, true, Paint.Align.RIGHT))
        }

        drawRegHeader(y); y += 22f
        registerRows.forEachIndexed { idx, row ->
            if (y > 760f) {
                doc.finishPage(page); pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNum).create())
                c = page.canvas; y = 40f; drawRegHeader(y); y += 22f
            }
            c.drawRect(36f, y, 559f, y + 20f, fillPaint(if (idx % 2 == 0) Color.WHITE else cardBg))
            c.drawRect(36f, y, 559f, y + 20f, strokePaint(border, 0.5f))
            c.drawText(row.label.take(14), colX[0] + 6f, y + 14f, paint(darkText, 8f))
            c.drawText("${row.sampleCount}", colX[1] + 4f, y + 14f, paint(darkText, 8f))
            c.drawText(Formatters.gramsPlain(row.grossWeightG), colX[2] + 4f, y + 14f, paint(darkText, 8f))
            c.drawText(Formatters.gramsPlain(row.fineSilverG), colX[3] + 4f, y + 14f, paint(darkText, 8f))
            c.drawText(Formatters.rupees(row.feesCollected), colX[4] + 4f, y + 14f, paint(darkText, 8f))
            c.drawText(Formatters.rupees(row.expenses), colX[5] + 4f, y + 14f, paint(darkText, 8f))
            c.drawText("${Formatters.rupees(row.net)} / ${Formatters.rupees(row.dues)}", colX[7] - 6f, y + 14f, paint(darkText, 7.5f, true, Paint.Align.RIGHT))
            y += 20f
        }

        if (y > 760f) {
            doc.finishPage(page); pageNum++
            page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNum).create())
            c = page.canvas; y = 40f
        }
        c.drawRect(36f, y, 559f, y + 22f, fillPaint(Color.parseColor("#E0E7FF")))
        c.drawText("TOTAL", colX[0] + 6f, y + 15f, paint(royalBlue, 8.5f, true))
        c.drawText("${registerRows.sumOf { it.sampleCount }}", colX[1] + 4f, y + 15f, paint(darkText, 8f, true))
        c.drawText(Formatters.gramsPlain(registerRows.sumOf { it.grossWeightG }), colX[2] + 4f, y + 15f, paint(darkText, 8f, true))
        c.drawText(Formatters.gramsPlain(registerRows.sumOf { it.fineSilverG }), colX[3] + 4f, y + 15f, paint(darkText, 8f, true))
        c.drawText(Formatters.rupees(registerRows.sumOf { it.feesCollected }), colX[4] + 4f, y + 15f, paint(darkText, 8f, true))
        c.drawText(Formatters.rupees(registerRows.sumOf { it.expenses }), colX[5] + 4f, y + 15f, paint(darkText, 8f, true))
        c.drawText(Formatters.rupees(registerRows.sumOf { it.net }), colX[7] - 6f, y + 15f, paint(darkText, 8f, true, Paint.Align.RIGHT))

        doc.finishPage(page); pageNum++
        page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNum).create())
        c = page.canvas; y = 42f

        c.drawText("TOP CUSTOMERS BY REVENUE", 36f, y, paint(royalBlue, 10f, true)); y += 12f
        topCustomers.take(8).forEachIndexed { idx, (name, rev) ->
            c.drawText("${idx + 1}. $name", 42f, y + idx * 18f, paint(darkText, 9.5f))
            c.drawText(Formatters.rupees(rev), 275f, y + idx * 18f, paint(darkText, 9.5f, true, Paint.Align.RIGHT))
        }
        val pyStart = y
        c.drawText("PURITY DISTRIBUTION", 316f, pyStart - 12f, paint(royalBlue, 10f, true))
        PurityBand.entries.forEachIndexed { idx, band ->
            c.drawText(band.label, 316f, pyStart + idx * 18f, paint(darkText, 9.5f))
            c.drawText("${purityCounts[band] ?: 0} samples", 559f, pyStart + idx * 18f, paint(darkText, 9.5f, true, Paint.Align.RIGHT))
        }
        y += maxOf(topCustomers.size.coerceAtMost(8), 5) * 18f + 26f
        c.drawText("ORNAMENT MIX", 36f, y, paint(royalBlue, 10f, true)); y += 14f
        val visibleOrnaments = ornamentStats.take(10)
        visibleOrnaments.forEachIndexed { idx, st ->
            c.drawText(st.ornamentType.take(28), 42f, y + idx * 18f, paint(darkText, 9.5f))
            c.drawText("${st.count} samples  •  Avg ${Formatters.purity(st.avgPurity)}", 559f, y + idx * 18f, paint(mutedText, 9.5f, false, Paint.Align.RIGHT))
        }
        y += visibleOrnaments.size * 18f + 26f
        c.drawText("EXPENSE SUMMARY (${Formatters.rupees(expenses.sumOf { it.amount })})", 36f, y, paint(royalBlue, 10f, true)); y += 14f
        expenses.groupBy { it.category }.entries.sortedByDescending { it.value.sumOf { e -> e.amount } }
            .forEachIndexed { idx, (cat, list) ->
                c.drawText(cat, 42f, y + idx * 18f, paint(darkText, 9.5f))
                c.drawText(Formatters.rupees(list.sumOf { it.amount }), 559f, y + idx * 18f, paint(darkText, 9.5f, true, Paint.Align.RIGHT))
            }
        c.drawLine(36f, 808f, 559f, 808f, strokePaint(border, 0.8f))
        c.drawText("Result based on recorded samples • ${settings.labName}", 36f, 824f, paint(mutedText, 9f))

        doc.finishPage(page)
        val safeName = periodLabel.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val outFile = File(reportsDir, "ChandiLab_Summary_$safeName.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        outFile
    }

    suspend fun generateDaybookPdf(
        dateKey: String, openingCash: Double, feesCollected: Double, expensesTotal: Double,
        closingCash: Double?, note: String, settings: AppSettings
    ): File = withContext(Dispatchers.IO) {
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
        val c = page.canvas
        val darkText = Color.parseColor("#111827")
        val mutedText = Color.parseColor("#4B5563")
        val expectedCash = openingCash + feesCollected - expensesTotal

        c.drawRect(0f, 0f, 595f, 82f, fillPaint(Color.parseColor("#141923")))
        c.drawText(settings.labName, 36f, 38f, paint(Color.WHITE, 18f, true))
        c.drawText("Daily Daybook Summary  •  $dateKey", 36f, 58f, paint(Color.parseColor("#E5B342"), 11f, true))

        val rows = listOf(
            "Opening Cash" to Formatters.rupees(openingCash),
            "Fees Collected (+)" to Formatters.rupees(feesCollected),
            "Expenses Paid (-)" to Formatters.rupees(expensesTotal),
            "Expected Cash in Hand" to Formatters.rupees(expectedCash),
            "Actual Closing Cash" to (closingCash?.let { Formatters.rupees(it) } ?: "Open"),
            "Cash Variance" to (closingCash?.let { Formatters.rupees(it - expectedCash) } ?: "—")
        )
        var y = 120f
        rows.forEach { (l, v) ->
            c.drawText(l, 42f, y, paint(darkText, 12f))
            c.drawText(v, 553f, y, paint(darkText, 12f, true, Paint.Align.RIGHT))
            c.drawLine(36f, y + 10f, 559f, y + 10f, strokePaint(Color.parseColor("#E5E7EB"), 0.8f))
            y += 32f
        }
        if (note.isNotBlank()) c.drawText("Note: $note", 42f, y + 12f, paint(mutedText, 10.5f))
        doc.finishPage(page)
        val outFile = File(reportsDir, "Daybook_$dateKey.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        outFile
    }
}
