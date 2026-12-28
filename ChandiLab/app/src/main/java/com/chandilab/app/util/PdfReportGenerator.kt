package com.chandilab.app.util

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.chandilab.app.data.db.ExpenseEntity
import com.chandilab.app.domain.AppSettings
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
            "SIKAA_TITRATION" -> listOf(
                "Sikaa Factor" to String.format("%.2f", item.sample.sikaaValue),
                "Test Weight Used" to Formatters.grams(item.sample.beforeTestWeightG.takeIf { it > 0.0 } ?: item.sample.sampleTakenG),
                "Chemical Reading" to String.format("%.3f", item.sample.chemicalReading),
                "Formula" to "Touch = (Sikaa × Weight) ÷ Reading"
            )
            "WEIGHT_BASED" -> listOf(
                "Weight Before Test" to Formatters.grams(item.sample.beforeTestWeightG),
                "Pure Silver After Test" to Formatters.grams(item.sample.afterTestPureSilverG)
            )
            else -> emptyList()
        }
        val rows = listOf(
            "Gross Ornament Weight" to Formatters.grams(item.sample.grossWeightG),
            "Sample Taken for Test" to Formatters.grams(item.sample.sampleTakenG),
            "Silver Retained by Lab ($certLabel)" to Formatters.grams(item.sample.keptByLabG),
            "Returned to Customer" to Formatters.grams(item.returnedToCustomerG)
        ) + assayRows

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
