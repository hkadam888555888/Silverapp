package com.chandilab.app.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.chandilab.app.domain.AppSettings
import com.chandilab.app.domain.DueCustomerGroup
import com.chandilab.app.domain.Formatters
import com.chandilab.app.domain.SampleItem
import java.io.File

object ShareHelper {
    fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    fun shareText(context: Context, text: String, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    fun buildSampleTextSummary(item: SampleItem, settings: AppSettings): String = buildString {
        appendLine("*${settings.labName}*")
        appendLine("Report: ${item.sample.reportNo} (${Formatters.date(item.sample.createdAt)})")
        appendLine("Customer: ${item.customer.name}")
        appendLine("Item: ${item.sample.ornamentType} (${item.sample.pieces} pcs)")
        if (item.sample.description.isNotBlank()) appendLine("Details: ${item.sample.description}")
        appendLine("Gross Weight: ${Formatters.grams(item.sample.grossWeightG)}")
        appendLine("Purity: *${Formatters.purity(item.sample.purityPercent)} SILVER*")
        appendLine("Fine Silver: ${Formatters.grams(item.sample.fineSilverG)}")
        appendLine("Fee: ${Formatters.rupees(item.sample.testingFee)} | Paid: ${Formatters.rupees(item.sample.amountPaid)}")
        if (item.amountDue > 0) appendLine("Balance Due: ${Formatters.rupees(item.amountDue)}")
        appendLine("_Result based on the tested sample._")
    }

    fun buildDueReminderText(group: DueCustomerGroup, settings: AppSettings): String = buildString {
        val reports = group.samples.joinToString(", ") { it.sample.reportNo }
        appendLine("Namaste ${group.customer.name},")
        appendLine("Gentle reminder from *${settings.labName}*.")
        appendLine("Pending silver testing fee: *${Formatters.rupees(group.totalDue)}*")
        appendLine("Report(s): $reports")
        if (settings.phone.isNotBlank()) appendLine("Contact: ${settings.phone}")
        appendLine("Thank you!")
    }
}
