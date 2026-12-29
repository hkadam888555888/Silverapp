package com.chandilab.app.util

import com.chandilab.app.domain.Formatters
import com.chandilab.app.domain.RegisterRow
import com.chandilab.app.domain.SampleItem

class CsvExporter {
    private fun escape(value: String): String {
        val cleaned = value.replace("\"", "\"\"")
        return if (cleaned.contains(',') || cleaned.contains('"') || cleaned.contains('\n') || cleaned.contains('\r')) "\"$cleaned\"" else cleaned
    }

    fun samplesToCsv(samples: List<SampleItem>): String = buildString {
        appendLine(
            "ReportNo,CertificateNo,Date,Customer,Phone,Village,OrnamentType,Description,Pieces,CertificateRequested," +
                "GrossWeightG,SampleTakenG,KeptByLabG,ReturnedG,TestMode,Sikaa,ChemicalReading,RealTouchPercent,TouchAdjustment," +
                "TouchPercent,FineSilverG,RetainedSilverValue,TestingFee,AmountPaid,AmountDue,PaymentMode,TestedBy,Notes"
        )
        samples.forEach { item ->
            val s = item.sample
            val c = item.customer
            appendLine(
                listOf(
                    s.reportNo, s.certificateNo?.toString() ?: "", Formatters.date(s.createdAt), c.name, c.phone, c.village,
                    s.ornamentType, s.description, s.pieces.toString(),
                    if (s.certificateRequested) "Yes" else "No",
                    Formatters.gramsPlain(s.grossWeightG), Formatters.gramsPlain(s.sampleTakenG),
                    Formatters.gramsPlain(s.keptByLabG), Formatters.gramsPlain(item.returnedToCustomerG),
                    s.testMode, Formatters.plainNumber(s.sikaaValue), Formatters.plainNumber(s.chemicalReading),
                    String.format("%.2f", item.realPurityPercent),
                    String.format("%.2f", s.touchAdjustment),
                    String.format("%.2f", s.purityPercent), Formatters.gramsPlain(s.fineSilverG),
                    String.format("%.2f", item.retainedSilverValue),
                    String.format("%.2f", s.testingFee), String.format("%.2f", s.amountPaid),
                    String.format("%.2f", item.amountDue), s.paymentMode, s.testedBy, s.notes
                ).joinToString(",") { escape(it) }
            )
        }
    }

    fun registerToCsv(rows: List<RegisterRow>): String = buildString {
        appendLine("Period,Samples,GrossWeightG,FineSilverG,FeesCollected,RetainedSilverValue,Expenses,Net,Dues")
        rows.forEach { r ->
            appendLine(
                listOf(
                    r.label, r.sampleCount.toString(), Formatters.gramsPlain(r.grossWeightG),
                    Formatters.gramsPlain(r.fineSilverG), String.format("%.2f", r.feesCollected),
                    String.format("%.2f", r.retainedSilverValue), String.format("%.2f", r.expenses),
                    String.format("%.2f", r.net), String.format("%.2f", r.dues)
                ).joinToString(",") { escape(it) }
            )
        }
    }
}
