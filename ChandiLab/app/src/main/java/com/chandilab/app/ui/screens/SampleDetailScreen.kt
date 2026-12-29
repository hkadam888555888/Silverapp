package com.chandilab.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.chandilab.app.data.db.SampleImageEntity
import com.chandilab.app.domain.Calculations
import com.chandilab.app.domain.Formatters
import com.chandilab.app.ui.components.AssayCard
import com.chandilab.app.ui.components.ClayActionIconButton
import com.chandilab.app.ui.components.ClayButton
import com.chandilab.app.ui.components.ClayHeroBox
import com.chandilab.app.ui.components.ClayIconBox
import com.chandilab.app.ui.components.ConfirmDialog
import com.chandilab.app.ui.components.CustomerAvatar
import com.chandilab.app.ui.components.EmptyStateView
import com.chandilab.app.ui.components.MorphingCheckIcon
import com.chandilab.app.ui.components.OdometerText
import com.chandilab.app.ui.components.PaymentBadge
import com.chandilab.app.ui.components.PurityScaleBar
import com.chandilab.app.ui.components.RadialPurityArcGauge
import com.chandilab.app.ui.components.clayDarken
import com.chandilab.app.ui.components.clayLighten
import com.chandilab.app.ui.components.dialPhoneNumber
import com.chandilab.app.ui.components.rememberLabAudio
import com.chandilab.app.ui.components.rememberLabHaptics
import com.chandilab.app.ui.components.specularSweep
import com.chandilab.app.ui.components.tiltGlint
import com.chandilab.app.ui.theme.LocalAssayPalette
import com.chandilab.app.ui.theme.purityBgColor
import com.chandilab.app.ui.theme.purityColor
import com.chandilab.app.ui.theme.purityShortLabel
import com.chandilab.app.ui.viewmodel.MainViewModel
import com.chandilab.app.util.ReceiptShareCard
import com.chandilab.app.util.ShareHelper
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SampleDetailScreen(
    sampleId: Long,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onDuplicate: (Long) -> Unit,
    onOpenCustomer: (Long) -> Unit,
    onOpenImageViewer: (Long, Int) -> Unit
) {
    val allSamples by viewModel.allSamples.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val item = allSamples.firstOrNull { it.id == sampleId }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberLabHaptics()
    val audio = rememberLabAudio()
    val p = LocalAssayPalette.current

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var markedPaidFeedback by remember { mutableStateOf(false) }
    var imageToDelete by remember { mutableStateOf<SampleImageEntity?>(null) }
    var captionImage by remember { mutableStateOf<SampleImageEntity?>(null) }
    var captionText by remember { mutableStateOf("") }
    var tempCameraFile by remember { mutableStateOf<File?>(null) }
    var captureAsCertificate by remember { mutableStateOf(false) }
    var showCertNoDialog by remember { mutableStateOf(false) }
    var certNoInput by remember { mutableStateOf("") }

    val camLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val file = tempCameraFile
        val isCert = captureAsCertificate
        val currentItem = item
        if (ok && file != null) {
            if (isCert && currentItem != null) {
                viewModel.addCameraPhotoToSample(sampleId, file, isCertificate = true) { savedPath ->
                    ShareHelper.shareImageToWhatsApp(
                        context = context,
                        file = File(savedPath),
                        phone = currentItem.customer.phone,
                        caption = ShareHelper.buildCertificateCaption(currentItem, settings)
                    )
                }
            } else {
                viewModel.addCameraPhotoToSample(sampleId, file, isCertificate = false)
            }
        }
        captureAsCertificate = false
    }
    val pickLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia()) { uris ->
        uris.forEach { viewModel.addPhotoToSample(sampleId, it, isCertificate = false) }
    }

    if (item == null) {
        Scaffold(topBar = { TopAppBar(title = { Text("Sample") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }) }) { pad ->
            EmptyStateView("Sample not found", "It may have been deleted.", modifier = Modifier.padding(pad))
        }
        return
    }
    if (showDeleteConfirm) {
        ConfirmDialog(
            "Delete ${item.sample.reportNo}?",
            "You can undo immediately from the snackbar.",
            onConfirm = { showDeleteConfirm = false; viewModel.deleteSamples(listOf(item.id)); onBack() },
            onDismiss = { showDeleteConfirm = false }
        )
    }
    imageToDelete?.let { img ->
        ConfirmDialog(
            "Delete Photo?",
            "This removes the photo from the report.",
            onConfirm = { viewModel.deleteImage(img); imageToDelete = null },
            onDismiss = { imageToDelete = null }
        )
    }
    captionImage?.let { img ->
        AlertDialog(
            onDismissRequest = { captionImage = null },
            title = { Text("Edit Caption") },
            text = { OutlinedTextField(value = captionText, onValueChange = { captionText = it }, label = { Text("Caption") }, singleLine = true, shape = RoundedCornerShape(12.dp)) },
            confirmButton = { TextButton(onClick = { viewModel.updateImageCaption(img.id, captionText); captionImage = null }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { captionImage = null }) { Text("Cancel") } }
        )
    }
    if (showCertNoDialog) {
        val parsedNo = certNoInput.toIntOrNull()
        val isValidNo = parsedNo != null && parsedNo in 1000..9999
        AlertDialog(
            onDismissRequest = { showCertNoDialog = false },
            title = { Text("Certificate Serial No.") },
            text = {
                OutlinedTextField(
                    value = certNoInput,
                    onValueChange = { raw -> certNoInput = raw.filter(Char::isDigit).take(4) },
                    label = { Text("Serial No. (1000–9999)") },
                    placeholder = { Text("Auto: ${settings.nextCertificateNo}") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = certNoInput.isNotEmpty() && !isValidNo,
                    supportingText = {
                        Text(
                            if (certNoInput.isNotEmpty() && !isValidNo) "Must be between 1000 and 9999"
                            else "Business series: 1000 to 9999"
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = isValidNo,
                    onClick = {
                        parsedNo?.let { viewModel.updateSampleCertificateNo(item.id, it) }
                        showCertNoDialog = false
                    }
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showCertNoDialog = false }) { Text("Cancel") } }
        )
    }

    val pColor = purityColor(item.sample.purityPercent)
    val pBg = purityBgColor(item.sample.purityPercent)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(item.sample.reportNo) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
                actions = {
                    IconButton(onClick = { onEdit(item.id) }) { Icon(Icons.Default.Edit, "Edit") }
                    IconButton(onClick = { onDuplicate(item.id) }) { Icon(Icons.Default.ContentCopy, "Duplicate") }
                    IconButton(onClick = { showDeleteConfirm = true }) { Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error) }
                }
            )
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 40.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                val heroBase = when {
                    item.sample.purityPercent >= 92.5 -> Color(0xFF0E8F5B)
                    item.sample.purityPercent >= 80.0 -> Color(0xFFC77708)
                    else -> Color(0xFFC9303E)
                }
                ClayHeroBox(
                    topColor = heroBase.clayLighten(0.18f),
                    midColor = heroBase,
                    bottomColor = heroBase.clayDarken(0.30f),
                    cornerRadius = 24.dp,
                    elevation = 14.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .tiltGlint(alpha = 0.14f)
                            .specularSweep(enabled = item.sample.purityPercent >= 92.5, alpha = 0.14f, periodMs = 4600)
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "${item.sample.ornamentType} · ${item.sample.pieces} pcs · ${purityShortLabel(item.sample.purityPercent)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.88f),
                            fontWeight = FontWeight.SemiBold
                        )
                        RadialPurityArcGauge(
                            purityPercent = item.sample.purityPercent,
                            size = 132.dp,
                            strokeWidth = 11.dp,
                            darkBackdrop = true,
                            label = "Silver Touch"
                        )
                        OdometerText(
                            text = "Fine Silver: ${Formatters.grams(item.sample.fineSilverG)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = p.heroGold,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(2.dp))
                        PurityScaleBar(purityPercent = item.sample.purityPercent)
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ClayButton(
                            onClick = {
                                haptics.confirm()
                                audio.click()
                                scope.launch {
                                    ShareHelper.shareFile(
                                        context,
                                        viewModel.container.pdfGenerator.generateSampleReport(item, settings),
                                        "application/pdf",
                                        "Share PDF Report"
                                    )
                                }
                            },
                            color = Color(0xFF1572F5),
                            cornerRadius = 14.dp,
                            elevation = 7.dp,
                            modifier = Modifier.weight(1f).height(46.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("PDF", maxLines = 1, fontWeight = FontWeight.Bold)
                        }
                        ClayButton(
                            onClick = {
                                haptics.confirm()
                                audio.click()
                                scope.launch {
                                    val png = ReceiptShareCard.generateCardPng(context, item, settings)
                                    ShareHelper.shareImageToWhatsApp(
                                        context = context,
                                        file = png,
                                        phone = item.customer.phone,
                                        caption = ShareHelper.buildSampleTextSummary(item, settings),
                                        mimeType = "image/png"
                                    )
                                }
                            },
                            color = Color(0xFF0E9F6E),
                            cornerRadius = 14.dp,
                            elevation = 7.dp,
                            modifier = Modifier.weight(1.35f).height(46.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Receipt Card", maxLines = 1, fontWeight = FontWeight.Bold)
                        }
                        if (item.amountDue > 0.001 || markedPaidFeedback) {
                            OutlinedButton(
                                onClick = {
                                    haptics.confirm()
                                    audio.click()
                                    markedPaidFeedback = true
                                    viewModel.markSamplesPaid(listOf(item.id))
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(0.95f).height(46.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                MorphingCheckIcon(
                                    checked = markedPaidFeedback,
                                    idleIcon = Icons.Default.DoneAll,
                                    tint = if (markedPaidFeedback) p.purityGreen else MaterialTheme.colorScheme.primary,
                                    size = 16.dp
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Paid", maxLines = 1)
                            }
                        }
                    }
                }
            }

            item {
                AssayCard(onClick = { onOpenCustomer(item.customer.id) }) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CustomerAvatar(name = item.customer.name, size = 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.customer.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                listOf(item.customer.phone, item.customer.village).filter { it.isNotBlank() }
                                    .joinToString(" • ").ifBlank { "Tap to view customer history" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (item.customer.phone.isNotBlank()) {
                            ClayActionIconButton(
                                onClick = {
                                    haptics.tick()
                                    dialPhoneNumber(context, item.customer.phone)
                                },
                                icon = Icons.Default.Call,
                                color = Color(0xFF0E9F6E),
                                contentDescription = "Call customer",
                                size = 44.dp,
                                cornerRadius = 14.dp,
                                iconSize = 20.dp
                            )
                        } else {
                            Text("Profile", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            // Certificate Capture & Auto-WhatsApp Card
            item {
                AssayCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ClayIconBox(
                                    icon = Icons.Default.Verified,
                                    color = Color(0xFF1572F5),
                                    size = 34.dp,
                                    cornerRadius = 11.dp,
                                    iconSize = 18.dp,
                                    elevation = 5.dp
                                )
                                Text("Certificate & WhatsApp", style = MaterialTheme.typography.titleMedium, color = p.silver)
                            }
                            Text(
                                if (item.sample.certificateRequested) "Requested" else "Test Only",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (item.sample.certificateRequested) MaterialTheme.colorScheme.primary else p.gold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "Certificate No.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    item.sample.certificateNo?.toString() ?: "Auto (Next: ${settings.nextCertificateNo})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.sample.certificateNo != null) Color(0xFFB82B24) else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            TextButton(
                                onClick = {
                                    certNoInput = item.sample.certificateNo?.toString() ?: ""
                                    showCertNoDialog = true
                                }
                            ) {
                                Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Edit")
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ClayButton(
                                onClick = {
                                    haptics.confirm()
                                    audio.click()
                                    scope.launch {
                                        val pdf = viewModel.generateOfficialCertificatePdf(item)
                                        ShareHelper.shareFile(context, pdf, "application/pdf", "Official Certificate PDF")
                                    }
                                },
                                color = Color(0xFF1B7D48),
                                cornerRadius = 14.dp,
                                elevation = 7.dp,
                                modifier = Modifier.weight(1f).height(48.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Default.PictureAsPdf, null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Certificate PDF", maxLines = 1, fontWeight = FontWeight.Bold)
                            }
                            ClayButton(
                                onClick = {
                                    haptics.confirm()
                                    audio.click()
                                    scope.launch {
                                        val pdf = viewModel.generateOfficialCertificatePdf(item)
                                        val resolvedCertNo = pdf.nameWithoutExtension.removePrefix("Certificate_").toIntOrNull()
                                        val certItem = if (resolvedCertNo != null) {
                                            item.copy(sample = item.sample.copy(certificateNo = resolvedCertNo))
                                        } else item
                                        ShareHelper.shareFileToWhatsApp(
                                            context = context,
                                            file = pdf,
                                            phone = item.customer.phone,
                                            caption = ShareHelper.buildCertificateCaption(certItem, settings),
                                            mimeType = "application/pdf",
                                            title = "Send Certificate PDF"
                                        )
                                    }
                                },
                                color = Color(0xFF0E9F6E),
                                cornerRadius = 14.dp,
                                elevation = 7.dp,
                                modifier = Modifier.weight(1f).height(48.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Chat, null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("WhatsApp PDF", maxLines = 1, fontWeight = FontWeight.Bold)
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                haptics.confirm()
                                val (uri, f) = viewModel.container.imageStorage.createCameraTempUri()
                                tempCameraFile = f
                                captureAsCertificate = true
                                camLauncher.launch(uri)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(44.dp)
                        ) {
                            Icon(Icons.Default.CameraAlt, null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Take & send certificate photo")
                        }
                        if (item.certificateImages.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                itemsIndexed(item.certificateImages) { _, cert ->
                                    Column(modifier = Modifier.width(120.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        val globalIdx = item.images.indexOfFirst { it.id == cert.id }.coerceAtLeast(0)
                                        AsyncImage(
                                            model = File(cert.filePath),
                                            contentDescription = "Certificate",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(120.dp, 88.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { onOpenImageViewer(item.id, globalIdx) }
                                        )
                                        TextButton(
                                            onClick = {
                                                ShareHelper.shareImageToWhatsApp(
                                                    context,
                                                    File(cert.filePath),
                                                    item.customer.phone,
                                                    ShareHelper.buildCertificateCaption(item, settings)
                                                )
                                            },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.Chat, null, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Resend", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                AssayCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Assay & Weight Breakdown", style = MaterialTheme.typography.titleMedium, color = p.silver)
                        DetailRow("Date", Formatters.dateTime(item.sample.createdAt))
                        DetailRow("Test Type", if (item.sample.certificateRequested) "With Certificate" else "Test Only")
                        DetailRow("Description", item.sample.description.ifBlank { "—" })
                        DetailRow("Gross Weight", Formatters.grams(item.sample.grossWeightG))
                        DetailRow("Kept by Lab", Formatters.grams(item.sample.keptByLabG), p.gold)
                        DetailRow("Returned to Customer", Formatters.grams(item.returnedToCustomerG))
                        DetailRow("Test Method", item.testMode.label)
                        if (item.sample.testMode == "SIKAA_TITRATION") {
                            val testWt = item.sample.beforeTestWeightG.takeIf { it > 0.0 } ?: item.sample.sampleTakenG
                            DetailRow("Sikaa", Formatters.plainNumber(item.sample.sikaaValue))
                            DetailRow("Weight", Formatters.plainNumber(testWt))
                            DetailRow("Reading", Formatters.plainNumber(item.sample.chemicalReading))
                            DetailRow("Real Touch (Original)", Formatters.purity(item.realPurityPercent))
                            if (item.hasTouchAdjustment) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = p.gold.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, p.gold.copy(alpha = 0.40f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(Icons.Default.Lock, null, tint = p.gold, modifier = Modifier.size(13.dp))
                                            Text(
                                                "Internal Lab Record · Never on Certificate or Shares",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = p.gold,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        DetailRow("Old Real Touch", Formatters.purity(item.realPurityPercent))
                                        DetailRow("Changed By", Calculations.formatTouchAdjustment(item.sample.touchAdjustment), p.gold)
                                        DetailRow("Issued Final Touch", Formatters.purity(item.sample.purityPercent), pColor)
                                    }
                                }
                            }
                            DetailRow("Formula", "Touch = (Sikaa × Reading) ÷ Weight ± Adjust")
                        } else if (item.sample.testMode == "WEIGHT_BASED") {
                            DetailRow("Before Test", Formatters.grams(item.sample.beforeTestWeightG))
                            DetailRow("Pure Silver After", Formatters.grams(item.sample.afterTestPureSilverG))
                            if (item.hasTouchAdjustment) {
                                DetailRow("Old Real Touch", Formatters.purity(item.realPurityPercent))
                                DetailRow("Changed By (Internal)", Calculations.formatTouchAdjustment(item.sample.touchAdjustment), p.gold)
                            }
                        }
                        DetailRow("Sample Fine Silver", Formatters.grams(item.fineSilverInSampleG))
                        DetailRow("Retained Silver Value", Formatters.rupees(item.retainedSilverValue, true), p.gold)
                        DetailRow("Tested By", item.sample.testedBy.ifBlank { "—" })
                        if (item.sample.notes.isNotBlank()) DetailRow("Notes", item.sample.notes)
                    }
                }
            }

            item {
                AssayCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Payment", style = MaterialTheme.typography.titleMedium, color = p.silver)
                            PaymentBadge(item.paymentStatus, item.amountDue)
                        }
                        DetailRow("Testing Fee", Formatters.rupees(item.sample.testingFee), p.gold)
                        DetailRow("Amount Paid", Formatters.rupees(item.sample.amountPaid), p.purityGreen)
                        DetailRow("Balance Due", Formatters.rupees(item.amountDue), if (item.amountDue > 0) p.purityRed else p.purityGreen)
                        DetailRow("Payment Mode", item.paymentMode.label)
                    }
                }
            }

            item {
                AssayCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Photos (${item.images.size})", style = MaterialTheme.typography.titleMedium, color = p.silver)
                            Row {
                                IconButton(onClick = { val (uri, f) = viewModel.container.imageStorage.createCameraTempUri(); tempCameraFile = f; captureAsCertificate = false; camLauncher.launch(uri) }) {
                                    Icon(Icons.Default.CameraAlt, "Camera")
                                }
                                IconButton(onClick = { pickLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                                    Icon(Icons.Default.PhotoLibrary, "Gallery")
                                }
                            }
                        }
                        if (item.images.isEmpty()) Text("No photos attached yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        else LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            itemsIndexed(item.images) { idx, img ->
                                Column(modifier = Modifier.width(116.dp)) {
                                    Box(modifier = Modifier.size(116.dp)) {
                                        AsyncImage(
                                            model = File(img.filePath),
                                            contentDescription = img.caption,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)).clickable { onOpenImageViewer(item.id, idx) }
                                        )
                                        IconButton(
                                            onClick = { viewModel.setCoverImage(item.id, img.id) },
                                            modifier = Modifier.align(Alignment.TopStart).size(28.dp).background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f), CircleShape)
                                        ) {
                                            Icon(if (img.isCover) Icons.Default.Star else Icons.Outlined.StarBorder, null, tint = p.gold, modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            onClick = { imageToDelete = img },
                                            modifier = Modifier.align(Alignment.TopEnd).size(28.dp).background(MaterialTheme.colorScheme.error.copy(alpha = 0.85f), CircleShape)
                                        ) {
                                            Icon(Icons.Default.Delete, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                    Text(
                                        img.caption.ifBlank { "Tap to caption" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        modifier = Modifier.padding(top = 4.dp).clickable { captionImage = img; captionText = img.caption }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}

@Composable
fun FullScreenImageViewer(sampleId: Long, initialIndex: Int, viewModel: MainViewModel, onClose: () -> Unit) {
    val samples by viewModel.allSamples.collectAsStateWithLifecycle()
    val images = samples.firstOrNull { it.id == sampleId }?.images.orEmpty()
    if (images.isEmpty()) { onClose(); return }
    val pagerState = rememberPagerState(initialPage = initialIndex.coerceIn(0, images.lastIndex)) { images.size }
    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            var scale by remember { mutableFloatStateOf(1f) }
            var offsetX by remember { mutableFloatStateOf(0f) }
            var offsetY by remember { mutableFloatStateOf(0f) }
            Box(
                modifier = Modifier.fillMaxSize()
                    .pointerInput(Unit) { detectTapGestures(onDoubleTap = { if (scale > 1.2f) { scale = 1f; offsetX = 0f; offsetY = 0f } else scale = 2.5f }) }
                    .pointerInput(Unit) { detectTransformGestures { _, pan, zoom, _ -> scale = (scale * zoom).coerceIn(1f, 4f); if (scale > 1f) { offsetX += pan.x; offsetY += pan.y } else { offsetX = 0f; offsetY = 0f } } },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = File(images[page].filePath),
                    contentDescription = images[page].caption,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().graphicsLayer(scaleX = scale, scaleY = scale, translationX = offsetX, translationY = offsetY)
                )
            }
        }
        IconButton(
            onClick = onClose,
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp).background(Color.Black.copy(alpha = 0.5f), CircleShape)
        ) { Icon(Icons.Default.Close, "Close", tint = Color.White) }
        val cap = images.getOrNull(pagerState.currentPage)?.caption.orEmpty()
        Surface(color = Color.Black.copy(alpha = 0.6f), modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
            Text("${pagerState.currentPage + 1}/${images.size}" + if (cap.isNotBlank()) " • $cap" else "", color = Color.White, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(16.dp))
        }
    }
}
