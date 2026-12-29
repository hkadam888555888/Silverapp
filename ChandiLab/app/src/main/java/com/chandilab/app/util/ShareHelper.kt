package com.chandilab.app.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.chandilab.app.domain.AppSettings
import com.chandilab.app.domain.Calculations
import com.chandilab.app.domain.DueCustomerGroup
import com.chandilab.app.domain.Formatters
import com.chandilab.app.domain.SampleItem
import java.io.File
import kotlin.math.abs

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

    fun shareFileToWhatsApp(
        context: Context,
        file: File,
        phone: String,
        caption: String,
        mimeType: String = "application/pdf",
        title: String = "Send Certificate PDF"
    ) {
        if (!file.exists()) return
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val digits = ContactsHelper.toWhatsAppDigits(phone)
        val pm = context.packageManager
        for (pkg in listOf("com.whatsapp", "com.whatsapp.w4b")) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                setPackage(pkg)
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, caption)
                if (digits.length >= 10) {
                    putExtra("jid", "$digits@s.whatsapp.net")
                }
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            if (intent.resolveActivity(pm) != null) {
                try {
                    context.grantUriPermission(pkg, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    context.startActivity(intent)
                    return
                } catch (_: Exception) {
                    // Fall through to next package or chooser
                }
            }
        }
        val fallback = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(fallback, title))
    }

    fun shareText(context: Context, text: String, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    /**
     * Shares a certificate photo directly to the customer's WhatsApp chat (tries WhatsApp, then
     * WhatsApp Business) with the caption attached. Falls back to the Android share chooser if
     * WhatsApp is not installed. Android requires the user to tap Send once inside WhatsApp.
     */
    fun shareImageToWhatsApp(
        context: Context,
        file: File,
        phone: String,
        caption: String,
        mimeType: String = "image/jpeg"
    ) {
        if (!file.exists()) return
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val digits = ContactsHelper.toWhatsAppDigits(phone)
        val pm = context.packageManager

        val packages = listOf("com.whatsapp", "com.whatsapp.w4b")
        for (pkg in packages) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                setPackage(pkg)
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, caption)
                if (digits.length >= 10) {
                    putExtra("jid", "$digits@s.whatsapp.net")
                }
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            if (intent.resolveActivity(pm) != null) {
                try {
                    context.grantUriPermission(pkg, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    context.startActivity(intent)
                    return
                } catch (_: Exception) {
                    // Fall through to next package or generic chooser
                }
            }
        }

        val fallback = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(fallback, "Send Certificate via WhatsApp"))
    }

    fun shareTextToWhatsApp(context: Context, phone: String, text: String, title: String) {
        val digits = ContactsHelper.toWhatsAppDigits(phone)
        val pm = context.packageManager
        for (pkg in listOf("com.whatsapp", "com.whatsapp.w4b")) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                setPackage(pkg)
                putExtra(Intent.EXTRA_TEXT, text)
                if (digits.length >= 10) {
                    putExtra("jid", "$digits@s.whatsapp.net")
                }
            }
            if (intent.resolveActivity(pm) != null) {
                try {
                    context.startActivity(intent)
                    return
                } catch (_: Exception) {
                    // Fall through to next package or generic chooser
                }
            }
        }
        shareText(context, text, title)
    }

    fun buildCertificateCaption(item: SampleItem, settings: AppSettings): String = buildString {
        appendLine("*${settings.labName}* — Silver Test Certificate")
        item.sample.certificateNo?.let { appendLine("Certificate No.: *$it*") }
        appendLine("Report: ${item.sample.reportNo} (${Formatters.date(item.sample.createdAt)})")
        appendLine("Customer: ${item.customer.name}")
        appendLine("Item: ${item.sample.ornamentType} (${item.sample.pieces} pcs)")
        appendLine("Gross Weight: ${Formatters.grams(item.sample.grossWeightG)}")
        appendLine("Touch (Purity): *${Formatters.purity(item.sample.purityPercent)}*")
        appendLine("Fine Silver: ${Formatters.grams(item.sample.fineSilverG)}")
        if (item.amountDue > 0) appendLine("Balance Due: ${Formatters.rupees(item.amountDue)}")
        appendLine("_Result based on tested sample._")
    }

    fun buildSampleTextSummary(item: SampleItem, settings: AppSettings): String = buildString {
        appendLine("*${settings.labName}*")
        appendLine("Report: ${item.sample.reportNo} (${Formatters.date(item.sample.createdAt)})")
        appendLine("Customer: ${item.customer.name}")
        appendLine("Item: ${item.sample.ornamentType} (${item.sample.pieces} pcs)")
        if (item.sample.description.isNotBlank()) appendLine("Details: ${item.sample.description}")
        appendLine("Type: ${if (item.sample.certificateRequested) "With Certificate" else "Test Only"}")
        appendLine("Gross Weight: ${Formatters.grams(item.sample.grossWeightG)}")
        appendLine("Touch (Purity): *${Formatters.purity(item.sample.purityPercent)} SILVER*")
        appendLine("Fine Silver: ${Formatters.grams(item.sample.fineSilverG)}")
        if (item.sample.testingFee > 0) {
            appendLine("Fee: ${Formatters.rupees(item.sample.testingFee)} | Paid: ${Formatters.rupees(item.sample.amountPaid)}")
            if (item.amountDue > 0) appendLine("Balance Due: ${Formatters.rupees(item.amountDue)}")
        }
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
