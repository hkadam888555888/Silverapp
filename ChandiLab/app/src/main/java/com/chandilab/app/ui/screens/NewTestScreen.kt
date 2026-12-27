package com.chandilab.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.chandilab.app.domain.Formatters
import com.chandilab.app.domain.OrnamentTypes
import com.chandilab.app.domain.PaymentMode
import com.chandilab.app.domain.TestMode
import com.chandilab.app.ui.components.AssayCard
import com.chandilab.app.ui.components.PurityBadge
import com.chandilab.app.ui.components.PurityScaleBar
import com.chandilab.app.ui.theme.LocalAssayPalette
import com.chandilab.app.ui.theme.purityBgColor
import com.chandilab.app.ui.theme.purityColor
import com.chandilab.app.ui.theme.purityShortLabel
import com.chandilab.app.ui.viewmodel.MainViewModel
import com.chandilab.app.ui.viewmodel.NewTestViewModel
import com.chandilab.app.util.ShareHelper
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NewTestScreen(
    viewModel: NewTestViewModel,
    mainViewModel: MainViewModel,
    onDone: () -> Unit
) {
    val st by viewModel.state.collectAsStateWithLifecycle()
    val refHint by viewModel.referenceHint.collectAsStateWithLifecycle()
    val customers by mainViewModel.customers.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val p = LocalAssayPalette.current

    var customerMenuExpanded by remember { mutableStateOf(false) }
    var ornamentMenuExpanded by remember { mutableStateOf(false) }
    var tempCameraFile by remember { mutableStateOf<File?>(null) }
    var captionDialogIdx by remember { mutableStateOf<Int?>(null) }
    var captionText by remember { mutableStateOf("") }

    val takePictureLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) tempCameraFile?.let { viewModel.addPhotoFromCameraFile(it) }
    }
    val pickPhotosLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia()) { uris ->
        uris.forEach { viewModel.addPhotoFromUri(it) }
    }

    val matchingCustomers = remember(st.customerName, customers) {
        val q = st.customerName.trim().lowercase()
        if (q.isEmpty()) customers.take(5)
        else customers.filter { it.name.lowercase().contains(q) || it.phone.contains(q) }.take(6)
    }

    val validationSummary = remember(st.errors, st.showValidation) {
        if (!st.showValidation) emptyList()
        else listOfNotNull(
            st.errors.customerName,
            st.errors.ornamentType,
            st.errors.pieces,
            st.errors.grossWeight,
            st.errors.sampleTaken,
            st.errors.keptByLab,
            st.errors.beforeTest,
            st.errors.afterTest,
            st.errors.directPurity,
            st.errors.testingFee,
            st.errors.amountPaid
        )
    }

    if (st.savedSampleId != null) {
        AlertDialog(
            onDismissRequest = onDone,
            icon = { Icon(Icons.Default.CheckCircle, null, tint = p.purityGreen, modifier = Modifier.size(44.dp)) },
            title = { Text(if (st.editingSampleId != null) "Test Updated!" else "Test Saved!") },
            text = {
                Text(
                    "Purity: ${Formatters.purity(st.liveResult.purityPercent)} (${purityShortLabel(st.liveResult.purityPercent)})\nFine Silver: ${Formatters.grams(st.liveResult.fineSilverG)}"
                )
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        val id = st.savedSampleId ?: return@launch
                        val saved = mainViewModel.container.repository.sampleItemsFlow.first().firstOrNull { it.id == id } ?: return@launch
                        val pdf = mainViewModel.container.pdfGenerator.generateSampleReport(saved, mainViewModel.container.settingsStore.getSnapshot())
                        ShareHelper.shareFile(context, pdf, "application/pdf", "Share Assay Report")
                    }
                }) { Text("Share Report") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { viewModel.resetForAnother() }) { Text("New Test") }
                    TextButton(onClick = onDone) { Text("Done") }
                }
            }
        )
    }

    captionDialogIdx?.let { idx ->
        AlertDialog(
            onDismissRequest = { captionDialogIdx = null },
            title = { Text("Photo Caption") },
            text = {
                OutlinedTextField(
                    value = captionText,
                    onValueChange = { captionText = it },
                    label = { Text("Caption") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updatePhotoCaption(idx, captionText)
                    captionDialogIdx = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { captionDialogIdx = null }) { Text("Cancel") } }
        )
    }

    val r = st.liveResult
    val targetColor = if (r.purityPercent > 0) purityColor(r.purityPercent) else p.silver
    val targetBg = if (r.purityPercent > 0) purityBgColor(r.purityPercent) else MaterialTheme.colorScheme.surfaceVariant
    val animPurityColor by animateColorAsState(targetValue = targetColor, animationSpec = tween(320), label = "live_fg")
    val animPurityBg by animateColorAsState(targetValue = targetBg, animationSpec = tween(320), label = "live_bg")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            if (st.editingSampleId != null) "Edit Test (${st.editingReportNo ?: ""})" else "New Silver Test",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            "Live silver rate ₹${String.format("%.2f", st.silverRatePerGram)}/g",
                            style = MaterialTheme.typography.labelSmall,
                            color = p.gold
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, p.cardBorder),
                tonalElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (validationSummary.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = p.purityRedBg,
                            border = BorderStroke(1.dp, p.purityRed.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.ErrorOutline, null, tint = p.purityRed, modifier = Modifier.size(16.dp))
                                Text(
                                    validationSummary.first(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = p.purityRed,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (validationSummary.size > 1) {
                                    Text(
                                        "+${validationSummary.size - 1} more",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = p.purityRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (r.purityPercent > 0) "${Formatters.purity(r.purityPercent)} • ${purityShortLabel(r.purityPercent)}"
                                else "Enter weights",
                                style = MaterialTheme.typography.labelLarge,
                                color = animPurityColor,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                if (r.amountDue > 0) "Due ${Formatters.rupees(r.amountDue)}"
                                else "Fee ${Formatters.rupees(st.testingFeeStr.toDoubleOrNull() ?: 0.0)} • Paid",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (r.amountDue > 0) p.purityAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.save()
                            },
                            enabled = !st.isSaving,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Default.Save, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (st.editingSampleId != null) "Update Test" else "Save Test",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = animPurityBg,
                    border = BorderStroke(1.5.dp, animPurityColor.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        "LIVE PURITY RESULT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = animPurityColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (r.purityPercent > 0) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = animPurityColor.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                purityShortLabel(r.purityPercent),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = animPurityColor,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    Formatters.purity(r.purityPercent),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = animPurityColor
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "Fine Silver",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    Formatters.grams(r.fineSilverG),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        PurityScaleBar(purityPercent = r.purityPercent)

                        HorizontalDivider(color = animPurityColor.copy(alpha = 0.2f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MiniResult("Sample Fine", Formatters.grams(r.fineSilverInSampleG))
                            MiniResult("Returned", Formatters.grams(r.returnedToCustomerG))
                            MiniResult("Retained Val", Formatters.rupees(r.retainedSilverValue, true), p.gold)
                            MiniResult("Due", Formatters.rupees(r.amountDue), if (r.amountDue > 0) p.purityRed else p.purityGreen)
                        }
                    }
                }
            }

            item {
                AssayCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumberedSectionTitle(1, "Customer")
                        ExposedDropdownMenuBox(
                            expanded = customerMenuExpanded && matchingCustomers.isNotEmpty(),
                            onExpandedChange = { customerMenuExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = st.customerName,
                                onValueChange = { name ->
                                    viewModel.updateField { it.copy(customerName = name) }
                                    customerMenuExpanded = true
                                },
                                label = { Text("Customer Name *") },
                                isError = st.showValidation && st.errors.customerName != null,
                                supportingText = st.errors.customerName?.takeIf { st.showValidation }?.let { err -> { Text(err) } },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryEditable)
                            )
                            ExposedDropdownMenu(
                                expanded = customerMenuExpanded && matchingCustomers.isNotEmpty(),
                                onDismissRequest = { customerMenuExpanded = false }
                            ) {
                                matchingCustomers.forEach { c ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(c.name, fontWeight = FontWeight.SemiBold)
                                                Text(
                                                    listOf(c.phone, c.village).filter { it.isNotBlank() }.joinToString(" • "),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        },
                                        onClick = {
                                            viewModel.updateField {
                                                it.copy(customerName = c.name, customerPhone = c.phone, customerVillage = c.village)
                                            }
                                            customerMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = st.customerPhone,
                                onValueChange = { v -> viewModel.updateField { it.copy(customerPhone = v) } },
                                label = { Text("Phone") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = st.customerVillage,
                                onValueChange = { v -> viewModel.updateField { it.copy(customerVillage = v) } },
                                label = { Text("Village / City") },
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                AssayCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumberedSectionTitle(2, "Ornament Details")
                        ExposedDropdownMenuBox(
                            expanded = ornamentMenuExpanded,
                            onExpandedChange = { ornamentMenuExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = st.ornamentType,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Ornament Type *") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(ornamentMenuExpanded) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            )
                            ExposedDropdownMenu(
                                expanded = ornamentMenuExpanded,
                                onDismissRequest = { ornamentMenuExpanded = false }
                            ) {
                                OrnamentTypes.PRESETS.forEach { t ->
                                    DropdownMenuItem(
                                        text = { Text(t) },
                                        onClick = {
                                            viewModel.updateField { it.copy(ornamentType = t) }
                                            ornamentMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        if (st.ornamentType == "Other") {
                            OutlinedTextField(
                                value = st.customOrnamentType,
                                onValueChange = { v -> viewModel.updateField { it.copy(customOrnamentType = v) } },
                                label = { Text("Custom Ornament Type *") },
                                isError = st.showValidation && st.errors.ornamentType != null,
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        OutlinedTextField(
                            value = st.description,
                            onValueChange = { v -> viewModel.updateField { it.copy(description = v) } },
                            label = { Text("Description (optional)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Pieces", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.updateField { it.copy(pieces = (it.pieces - 1).coerceAtLeast(1)) }
                                    },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) { Icon(Icons.Default.Remove, "Decrease") }
                                Text("${st.pieces}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                IconButton(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.updateField { it.copy(pieces = it.pieces + 1) }
                                    },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                ) { Icon(Icons.Default.Add, "Increase") }
                            }
                        }
                    }
                }
            }

            refHint?.let { hint ->
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.History, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                    Text(
                                        "History Reference (${hint.samples.size} prev)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    "Avg ${Formatters.purity(hint.avgPurity)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = purityColor(hint.avgPurity),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(hint.hintText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            hint.samples.forEach { prev ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${Formatters.date(prev.sample.createdAt)} • ${Formatters.grams(prev.sample.grossWeightG)}",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                    PurityBadge(prev.sample.purityPercent)
                                }
                            }
                            TextButton(
                                onClick = { viewModel.reuseReferenceSample(hint.samples.first()) },
                                contentPadding = PaddingValues(0.dp)
                            ) { Text("Reuse weights & description") }
                        }
                    }
                }
            }

            item {
                AssayCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumberedSectionTitle(3, "Weights & Purity Test")
                        OutlinedTextField(
                            value = st.grossWeightStr,
                            onValueChange = { v -> viewModel.updateField { it.copy(grossWeightStr = v) } },
                            label = { Text("Gross Ornament Weight (g) *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                            isError = st.showValidation && st.errors.grossWeight != null,
                            supportingText = st.errors.grossWeight?.takeIf { st.showValidation }?.let { err -> { Text(err) } },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = st.sampleTakenStr,
                                onValueChange = { v ->
                                    viewModel.updateField {
                                        it.copy(sampleTakenStr = v, beforeTestStr = if (it.editingSampleId == null) v else it.beforeTestStr)
                                    }
                                },
                                label = { Text("Sample Taken (g)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                isError = st.errors.sampleTaken != null,
                                supportingText = st.errors.sampleTaken?.let { err -> { Text(err) } },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = st.keptByLabStr,
                                onValueChange = { v -> viewModel.updateField { it.copy(keptByLabStr = v) } },
                                label = { Text("Kept by Lab (g)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                isError = st.errors.keptByLab != null,
                                supportingText = st.errors.keptByLab?.let { err -> { Text(err) } },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "Sample:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                            listOf("0.500", "1.000", "2.000").forEach { preset ->
                                FilterChip(
                                    selected = st.sampleTakenStr == preset,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.updateField {
                                            it.copy(sampleTakenStr = preset, beforeTestStr = if (it.editingSampleId == null) preset else it.beforeTestStr)
                                        }
                                    },
                                    label = { Text("${preset}g") }
                                )
                            }
                        }

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "Kept:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                            listOf("0.000", "0.100", "0.250", "0.500").forEach { preset ->
                                FilterChip(
                                    selected = st.keptByLabStr == preset,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.updateField { it.copy(keptByLabStr = preset) }
                                    },
                                    label = { Text("${preset}g") }
                                )
                            }
                        }

                        HorizontalDivider(color = p.dividerSubtle)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TestMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = st.testMode == mode,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.updateField { it.copy(testMode = mode) }
                                    },
                                    label = { Text(mode.label) }
                                )
                            }
                        }
                        if (st.testMode == TestMode.WEIGHT_BASED) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = st.beforeTestStr,
                                    onValueChange = { v -> viewModel.updateField { it.copy(beforeTestStr = v) } },
                                    label = { Text("Before Test (g) *") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                    isError = st.showValidation && st.errors.beforeTest != null,
                                    supportingText = st.errors.beforeTest?.takeIf { st.showValidation }?.let { err -> { Text(err) } },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = st.afterTestStr,
                                    onValueChange = { v -> viewModel.updateField { it.copy(afterTestStr = v) } },
                                    label = { Text("Pure After Test (g) *") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                    isError = (st.showValidation && st.errors.afterTest != null) || (st.afterTestStr.isNotBlank() && st.errors.afterTest != null),
                                    supportingText = st.errors.afterTest?.takeIf { st.showValidation || st.afterTestStr.isNotBlank() }?.let { err -> { Text(err) } },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            OutlinedTextField(
                                value = st.directPurityStr,
                                onValueChange = { v -> viewModel.updateField { it.copy(directPurityStr = v) } },
                                label = { Text("Purity % (0–100) *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                isError = (st.showValidation && st.errors.directPurity != null) || (st.directPurityStr.isNotBlank() && st.errors.directPurity != null),
                                supportingText = st.errors.directPurity?.takeIf { st.showValidation || st.directPurityStr.isNotBlank() }?.let { err -> { Text(err) } },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            item {
                AssayCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumberedSectionTitle(4, "Fee & Payment")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("50", "80", "100", "150", "200").forEach { feePreset ->
                                FilterChip(
                                    selected = st.testingFeeStr == feePreset,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.updateField { cur ->
                                            cur.copy(
                                                testingFeeStr = feePreset,
                                                amountPaidStr = if (cur.paymentMode == PaymentMode.CASH || cur.paymentMode == PaymentMode.UPI) feePreset else cur.amountPaidStr
                                            )
                                        }
                                    },
                                    label = { Text("₹$feePreset") }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = st.testingFeeStr,
                                onValueChange = { v ->
                                    viewModel.updateField { cur ->
                                        cur.copy(
                                            testingFeeStr = v,
                                            amountPaidStr = if (cur.paymentMode == PaymentMode.CASH || cur.paymentMode == PaymentMode.UPI) v else cur.amountPaidStr
                                        )
                                    }
                                },
                                label = { Text("Testing Fee (₹)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                isError = st.errors.testingFee != null,
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = st.amountPaidStr,
                                onValueChange = { v -> viewModel.updateField { it.copy(amountPaidStr = v) } },
                                label = { Text("Amount Paid (₹)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                isError = st.errors.amountPaid != null,
                                supportingText = st.errors.amountPaid?.let { err -> { Text(err) } },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PaymentMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = st.paymentMode == mode,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.selectPaymentMode(mode)
                                    },
                                    label = { Text(mode.label) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = st.testedBy,
                                onValueChange = { v -> viewModel.updateField { it.copy(testedBy = v) } },
                                label = { Text("Tested By") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = st.notes,
                                onValueChange = { v -> viewModel.updateField { it.copy(notes = v) } },
                                label = { Text("Notes") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                AssayCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumberedSectionTitle(5, "Photos (${st.images.size})")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val (uri, file) = mainViewModel.container.imageStorage.createCameraTempUri()
                                    tempCameraFile = file
                                    takePictureLauncher.launch(uri)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CameraAlt, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Camera")
                            }
                            OutlinedButton(
                                onClick = {
                                    pickPhotosLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PhotoLibrary, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Gallery")
                            }
                        }
                        if (st.images.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                itemsIndexed(st.images) { idx, img ->
                                    Box(modifier = Modifier.size(92.dp)) {
                                        AsyncImage(
                                            model = File(img.filePath),
                                            contentDescription = img.caption,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable {
                                                    captionText = img.caption
                                                    captionDialogIdx = idx
                                                }
                                        )
                                        IconButton(
                                            onClick = { viewModel.setCoverPhoto(idx) },
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .size(26.dp)
                                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f), CircleShape)
                                        ) {
                                            Icon(
                                                if (img.isCover) Icons.Default.Star else Icons.Outlined.StarBorder,
                                                null,
                                                tint = p.gold,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { viewModel.removePhoto(idx) },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(26.dp)
                                                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.88f), CircleShape)
                                        ) {
                                            Icon(
                                                Icons.Default.Close,
                                                null,
                                                tint = MaterialTheme.colorScheme.onError,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                "Tap a photo to add a caption • Star sets cover photo",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberedSectionTitle(number: Int, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "$number",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            color = LocalAssayPalette.current.silver,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun MiniResult(label: String, value: String, color: Color = MaterialTheme.colorScheme.onSurface) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge, color = color, fontWeight = FontWeight.Bold)
    }
}
