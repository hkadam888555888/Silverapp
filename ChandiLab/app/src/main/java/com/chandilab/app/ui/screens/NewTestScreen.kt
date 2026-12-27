package com.chandilab.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.chandilab.app.data.db.CustomerEntity
import com.chandilab.app.domain.Formatters
import com.chandilab.app.domain.OrnamentTypes
import com.chandilab.app.domain.PaymentMode
import com.chandilab.app.domain.SampleItem
import com.chandilab.app.ui.components.AssayCard
import com.chandilab.app.ui.components.PurityBadge
import com.chandilab.app.ui.components.PurityScaleBar
import com.chandilab.app.ui.theme.LocalAssayPalette
import com.chandilab.app.ui.theme.purityBgColor
import com.chandilab.app.ui.theme.purityColor
import com.chandilab.app.ui.viewmodel.MainViewModel
import com.chandilab.app.ui.viewmodel.NewTestViewModel
import com.chandilab.app.util.ContactsHelper
import com.chandilab.app.util.ShareHelper
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewTestScreen(
    viewModel: NewTestViewModel,
    mainViewModel: MainViewModel,
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    val st by viewModel.state.collectAsStateWithLifecycle()
    val refHint by viewModel.referenceHint.collectAsStateWithLifecycle()
    val existingCustomers by mainViewModel.customers.collectAsStateWithLifecycle()
    val allSamples by mainViewModel.allSamples.collectAsStateWithLifecycle()
    val settings by mainViewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val p = LocalAssayPalette.current

    var showCustomerSuggestions by remember { mutableStateOf(false) }
    var ornamentMenuExpanded by remember { mutableStateOf(false) }
    var tempCameraFile by remember { mutableStateOf<File?>(null) }
    var tempCameraIsCert by remember { mutableStateOf(false) }
    var autoSendCertAfterCapture by remember { mutableStateOf<SampleItem?>(null) }
    var showOptionalFee by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val file = tempCameraFile
        val isCert = tempCameraIsCert
        val sendTarget = autoSendCertAfterCapture
        if (ok && file != null) {
            if (sendTarget != null) {
                mainViewModel.addCameraPhotoToSample(sendTarget.id, file, isCertificate = true) { savedPath ->
                    ShareHelper.shareImageToWhatsApp(
                        context = context,
                        file = File(savedPath),
                        phone = sendTarget.customer.phone,
                        caption = ShareHelper.buildCertificateCaption(sendTarget, settings)
                    )
                }
            } else {
                viewModel.addPhotoFromCameraFile(file, isCertificate = isCert)
            }
        }
        autoSendCertAfterCapture = null
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia()) { uris ->
        uris.forEach { viewModel.addPhotoFromUri(it, isCertificate = false) }
    }

    val certPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.addPhotoFromUri(uri, isCertificate = true)
    }

    val contactPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickContact()) { uri ->
        if (uri != null) {
            scope.launch {
                val pair = ContactsHelper.readSingleContact(context, uri)
                if (pair != null) {
                    viewModel.selectContact(pair.first, pair.second)
                    showCustomerSuggestions = false
                } else {
                    mainViewModel.emitToast("Could not read phone number from contact")
                }
            }
        }
    }

    val contactsPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            contactPicker.launch(null)
        } else {
            mainViewModel.emitToast("Contacts permission needed to load phone numbers")
        }
    }

    fun launchCamera(isCertificate: Boolean, postSaveTarget: SampleItem? = null) {
        val (uri, file) = mainViewModel.container.imageStorage.createCameraTempUri()
        tempCameraFile = file
        tempCameraIsCert = isCertificate
        autoSendCertAfterCapture = postSaveTarget
        cameraLauncher.launch(uri)
    }

    fun launchContactPicker() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        if (granted) contactPicker.launch(null)
        else contactsPermLauncher.launch(Manifest.permission.READ_CONTACTS)
    }

    val matchedCustomers: List<CustomerEntity> = remember(st.customerName, existingCustomers) {
        if (st.customerName.length < 2) emptyList()
        else existingCustomers.filter {
            it.name.contains(st.customerName.trim(), ignoreCase = true) ||
                it.phone.contains(st.customerName.trim())
        }.take(5)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (st.editingSampleId != null) "Edit Sample" else "New Silver Test", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                },
                actions = {
                    if (st.editingSampleId == null) {
                        TextButton(onClick = { viewModel.resetForAnother() }) { Text("Clear") }
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 4.dp, shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (st.liveResult.purityPercent > 0) "Touch ${Formatters.purity(st.liveResult.purityPercent)}" else "Enter Sikaa test",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (st.liveResult.purityPercent > 0) purityColor(st.liveResult.purityPercent) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Lab keeps ${st.keptByLabStr.ifBlank { "0" }}g  •  ${Formatters.rupees(st.liveResult.retainedSilverValue)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = p.gold
                        )
                    }
                    Button(
                        onClick = { viewModel.save() },
                        enabled = !st.isSaving,
                        modifier = Modifier.height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp)
                    ) {
                        Text(if (st.editingSampleId != null) "Update" else "Save Test", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Sikaa Assay Preview
            item {
                val r = st.liveResult
                val borderColor = if (r.purityPercent > 0) purityColor(r.purityPercent).copy(alpha = 0.55f) else p.cardBorder
                val cardBg = if (r.purityPercent > 0) purityBgColor(r.purityPercent).copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = cardBg,
                    border = BorderStroke(1.2.dp, borderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(
                                    if (st.certificateRequested) "CERTIFICATE TEST" else "TEST ONLY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (st.certificateRequested) MaterialTheme.colorScheme.primary else p.gold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    Formatters.purity(r.purityPercent),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = if (r.purityPercent > 0) purityColor(r.purityPercent) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Fine Silver", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(Formatters.grams(r.fineSilverG), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(2.dp))
                                Text("Kept value ${Formatters.rupees(r.retainedSilverValue)}", style = MaterialTheme.typography.labelSmall, color = p.gold, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        PurityScaleBar(r.purityPercent)
                    }
                }
            }

            // 1. Customer with Phone Contact Picker
            item {
                AssayCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StepHeader("1", "Customer")
                            OutlinedButton(
                                onClick = { launchContactPicker() },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(Icons.Default.Contacts, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Contacts", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        OutlinedTextField(
                            value = st.customerName,
                            onValueChange = {
                                viewModel.updateField { s -> s.copy(customerName = it) }
                                showCustomerSuggestions = true
                            },
                            label = { Text("Customer Name *") },
                            isError = st.showValidation && st.errors.customerName != null,
                            supportingText = if (st.showValidation && st.errors.customerName != null) {
                                { Text(st.errors.customerName!!) }
                            } else null,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (showCustomerSuggestions && matchedCustomers.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                tonalElevation = 3.dp,
                                border = BorderStroke(1.dp, p.cardBorder)
                            ) {
                                Column {
                                    matchedCustomers.forEach { cust ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth().clickable {
                                                viewModel.updateField { s ->
                                                    s.copy(customerName = cust.name, customerPhone = cust.phone, customerVillage = cust.village)
                                                }
                                                showCustomerSuggestions = false
                                            }.padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(cust.name, fontWeight = FontWeight.SemiBold)
                                            Text(
                                                listOf(cust.phone, cust.village).filter { it.isNotBlank() }.joinToString(" • "),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        HorizontalDivider(color = p.dividerSubtle)
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = st.customerPhone,
                                onValueChange = { viewModel.updateField { s -> s.copy(customerPhone = it) } },
                                label = { Text("WhatsApp / Phone") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = st.customerVillage,
                                onValueChange = { viewModel.updateField { s -> s.copy(customerVillage = it) } },
                                label = { Text("Village / City") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 2. Ornament Details
            item {
                AssayCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        StepHeader("2", "Ornament")
                        ExposedDropdownMenuBox(expanded = ornamentMenuExpanded, onExpandedChange = { ornamentMenuExpanded = it }) {
                            OutlinedTextField(
                                value = st.ornamentType,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Ornament Type *") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(ornamentMenuExpanded) },
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = ornamentMenuExpanded, onDismissRequest = { ornamentMenuExpanded = false }) {
                                OrnamentTypes.PRESETS.forEach { preset ->
                                    DropdownMenuItem(
                                        text = { Text(preset) },
                                        onClick = {
                                            viewModel.updateField { s -> s.copy(ornamentType = preset) }
                                            ornamentMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        if (st.ornamentType == "Other") {
                            OutlinedTextField(
                                value = st.customOrnamentType,
                                onValueChange = { viewModel.updateField { s -> s.copy(customOrnamentType = it) } },
                                label = { Text("Custom Ornament Type *") },
                                isError = st.showValidation && st.errors.ornamentType != null,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = st.grossWeightStr,
                                onValueChange = { viewModel.updateField { s -> s.copy(grossWeightStr = filterDecimal(it)) } },
                                label = { Text("Gross Wt (g) *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                isError = st.showValidation && st.errors.grossWeight != null,
                                supportingText = if (st.showValidation && st.errors.grossWeight != null) {
                                    { Text(st.errors.grossWeight!!) }
                                } else null,
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Row(
                                modifier = Modifier
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { if (st.pieces > 1) viewModel.updateField { s -> s.copy(pieces = s.pieces - 1) } },
                                    modifier = Modifier.size(34.dp)
                                ) { Icon(Icons.Default.Remove, "Decrease", modifier = Modifier.size(16.dp)) }
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 4.dp)) {
                                    Text("${st.pieces}", fontWeight = FontWeight.Bold)
                                    Text("pcs", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(
                                    onClick = { viewModel.updateField { s -> s.copy(pieces = s.pieces + 1) } },
                                    modifier = Modifier.size(34.dp)
                                ) { Icon(Icons.Default.Add, "Increase", modifier = Modifier.size(16.dp)) }
                            }
                        }
                        OutlinedTextField(
                            value = st.description,
                            onValueChange = { viewModel.updateField { s -> s.copy(description = it) } },
                            label = { Text("Description (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Reference Panel for Repeat Customer
            item {
                AnimatedVisibility(visible = refHint != null) {
                    refHint?.let { hint ->
                        AssayCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.History, null, tint = p.gold, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Past History • ${hint.hintText}", style = MaterialTheme.typography.labelLarge, color = p.gold)
                                    }
                                }
                                hint.samples.take(3).forEach { old ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("${Formatters.date(old.sample.createdAt)} • ${Formatters.grams(old.sample.grossWeightG)}", style = MaterialTheme.typography.bodySmall)
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            PurityBadge(old.sample.purityPercent)
                                            TextButton(
                                                onClick = { viewModel.reuseReferenceSample(old) },
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                            ) { Text("Reuse", style = MaterialTheme.typography.labelSmall) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Test Type & Retained Silver (Earnings)
            item {
                AssayCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        StepHeader("3", "Test Type & Kept Sample")
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val testOnlySelected = !st.certificateRequested
                            Surface(
                                onClick = { viewModel.setCertificateRequested(false) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (testOnlySelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    if (testOnlySelected) 1.5.dp else 1.dp,
                                    if (testOnlySelected) MaterialTheme.colorScheme.primary else p.cardBorder
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Test Only", fontWeight = FontWeight.Bold, color = if (testOnlySelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
                                    Text("Keep 2.5–3.0 g", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Surface(
                                onClick = { viewModel.setCertificateRequested(true) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (!testOnlySelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    if (!testOnlySelected) 1.5.dp else 1.dp,
                                    if (!testOnlySelected) MaterialTheme.colorScheme.primary else p.cardBorder
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Default.Verified, null, modifier = Modifier.size(14.dp), tint = if (!testOnlySelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Certificate", fontWeight = FontWeight.Bold, color = if (!testOnlySelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
                                    }
                                    Text("Keep 4.5–5.0 g", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        // Quick preset chips for kept weight (still freely editable!)
                        val presets = if (st.certificateRequested) {
                            listOf(st.defaultKeptWithCertG, 4.5, 5.0).distinct().sorted()
                        } else {
                            listOf(st.defaultKeptTestOnlyG, 2.5, 3.0).distinct().sorted()
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Quick:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            presets.forEach { preset ->
                                val presetStr = Formatters.gramsPlain(preset)
                                FilterChip(
                                    selected = st.keptByLabStr.toDoubleOrNull() == preset,
                                    onClick = { viewModel.updateField { s -> s.copy(keptByLabStr = presetStr) } },
                                    label = { Text("${String.format("%.1f", preset)} g") }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = st.keptByLabStr,
                            onValueChange = { viewModel.updateField { s -> s.copy(keptByLabStr = filterDecimal(it)) } },
                            label = { Text("Sample Kept by Lab (g) — editable") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            isError = st.showValidation && st.errors.keptByLab != null,
                            supportingText = {
                                val err = if (st.showValidation) st.errors.keptByLab else null
                                Text(
                                    err ?: "Returned: ${Formatters.grams(st.liveResult.returnedToCustomerG)}  •  Earning: ${Formatters.rupees(st.liveResult.retainedSilverValue)} (@ ₹${String.format("%.2f", st.silverRatePerGram)}/g)",
                                    color = if (err != null) MaterialTheme.colorScheme.error else p.gold
                                )
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // 4. Single Sikaa Purity Calculation Card
            item {
                AssayCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StepHeader("4", "Sikaa Purity Test")
                            Icon(Icons.Default.Science, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = st.sikaaStr,
                                onValueChange = { viewModel.updateField { s -> s.copy(sikaaStr = filterDecimal(it)) } },
                                label = { Text("Sikaa *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                isError = st.showValidation && st.errors.sikaa != null,
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = st.testWeightStr,
                                onValueChange = { viewModel.updateField { s -> s.copy(testWeightStr = filterDecimal(it)) } },
                                label = { Text("Test Wt (g) *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                isError = st.showValidation && st.errors.testWeight != null,
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = st.chemicalReadingStr,
                            onValueChange = { viewModel.updateField { s -> s.copy(chemicalReadingStr = filterDecimal(it)) } },
                            label = { Text("Chemical Reading *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            isError = st.showValidation && (st.errors.chemicalReading != null || st.errors.purityRange != null),
                            supportingText = {
                                val err = if (st.showValidation) st.errors.chemicalReading ?: st.errors.purityRange else null
                                if (err != null) {
                                    Text(err, color = MaterialTheme.colorScheme.error)
                                } else {
                                    Text(
                                        "Touch = (${st.sikaaStr.ifBlank { "Sikaa" }} × ${st.testWeightStr.ifBlank { "Weight" }}) ÷ ${st.chemicalReadingStr.ifBlank { "Reading" }} = ${Formatters.purity(st.liveResult.purityPercent)}",
                                        color = if (st.liveResult.purityPercent > 0) purityColor(st.liveResult.purityPercent) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (st.liveResult.purityPercent > 0) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                }
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // 5. Certificate Photo & Ornament Photos
            item {
                AssayCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        StepHeader("5", "Certificate & Photos")
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { launchCamera(isCertificate = true) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Default.CameraAlt, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Certificate Photo", style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = { certPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Verified, null, modifier = Modifier.size(16.dp))
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { launchCamera(isCertificate = false) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.CameraAlt, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Ornament Photo", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.PhotoLibrary, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Gallery", style = MaterialTheme.typography.labelMedium)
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
                                                .clip(RoundedCornerShape(10.dp))
                                                .border(
                                                    width = if (img.isCertificate) 2.dp else if (img.isCover) 2.dp else 1.dp,
                                                    color = when {
                                                        img.isCertificate -> MaterialTheme.colorScheme.primary
                                                        img.isCover -> p.gold
                                                        else -> p.cardBorder
                                                    },
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .clickable { if (!img.isCertificate) viewModel.setCoverPhoto(idx) }
                                        )
                                        if (img.isCertificate) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomStart)
                                                    .padding(4.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(MaterialTheme.colorScheme.primary)
                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                            ) {
                                                Text("CERT", color = Color.White, style = MaterialTheme.typography.labelSmall)
                                            }
                                        } else if (img.isCover) {
                                            Icon(
                                                Icons.Default.Star,
                                                "Cover",
                                                tint = p.gold,
                                                modifier = Modifier.align(Alignment.BottomStart).padding(4.dp).size(16.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { viewModel.removePhoto(idx) },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(2.dp)
                                                .size(22.dp)
                                                .background(Color.Black.copy(alpha = 0.65f), CircleShape)
                                        ) {
                                            Icon(Icons.Default.Close, "Remove", tint = Color.White, modifier = Modifier.size(13.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. Optional Extra Fee & Notes (collapsible so New Test stays clean)
            item {
                AssayCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { showOptionalFee = !showOptionalFee },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StepHeader("6", "Extra Fee & Notes (Optional)")
                            Text(if (showOptionalFee) "Hide" else "Show", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                        }
                        AnimatedVisibility(visible = showOptionalFee || (st.testingFeeStr.toDoubleOrNull() ?: 0.0) > 0.0) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = st.testingFeeStr,
                                        onValueChange = { viewModel.updateField { s -> s.copy(testingFeeStr = filterDecimal(it)) } },
                                        label = { Text("Extra Fee (₹)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = st.amountPaidStr,
                                        onValueChange = { viewModel.updateField { s -> s.copy(amountPaidStr = filterDecimal(it)) } },
                                        label = { Text("Paid (₹)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        isError = st.showValidation && st.errors.amountPaid != null,
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    PaymentMode.entries.forEach { mode ->
                                        FilterChip(
                                            selected = st.paymentMode == mode,
                                            onClick = { viewModel.selectPaymentMode(mode) },
                                            label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = st.testedBy,
                                        onValueChange = { viewModel.updateField { s -> s.copy(testedBy = it) } },
                                        label = { Text("Tested By") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = st.notes,
                                        onValueChange = { viewModel.updateField { s -> s.copy(notes = it) } },
                                        label = { Text("Notes") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Post-Save Success Dialog with instant Certificate Capture -> WhatsApp flow
    st.savedSampleId?.let { savedId ->
        val savedItem = allSamples.firstOrNull { it.id == savedId }
        val existingCertFile = savedItem?.certificateImages?.lastOrNull()?.filePath?.let(::File)?.takeIf { it.exists() }
        AlertDialog(
            onDismissRequest = onDone,
            icon = { Icon(Icons.Default.CheckCircle, null, tint = p.purityGreen, modifier = Modifier.size(36.dp)) },
            title = { Text("Saved • ${savedItem?.sample?.reportNo ?: ""}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Touch: ${Formatters.purity(st.liveResult.purityPercent)}  •  Fine: ${Formatters.grams(st.liveResult.fineSilverG)}",
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Retained by lab: ${st.keptByLabStr}g (${Formatters.rupees(st.liveResult.retainedSilverValue)})",
                        color = p.gold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = {
                            if (savedItem != null) {
                                if (existingCertFile != null) {
                                    ShareHelper.shareImageToWhatsApp(
                                        context,
                                        existingCertFile,
                                        savedItem.customer.phone,
                                        ShareHelper.buildCertificateCaption(savedItem, settings)
                                    )
                                } else {
                                    launchCamera(isCertificate = true, postSaveTarget = savedItem)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(if (existingCertFile != null) Icons.AutoMirrored.Filled.Chat else Icons.Default.CameraAlt, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (existingCertFile != null) "Send Certificate on WhatsApp" else "Capture & Send Certificate")
                    }
                    OutlinedButton(
                        onClick = {
                            savedItem?.let { item ->
                                scope.launch {
                                    val pdf = mainViewModel.container.pdfGenerator.generateSampleReport(item, settings)
                                    ShareHelper.shareFile(context, pdf, "application/pdf", "Share Silver Report")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Share, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share PDF Report")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.resetForAnother() }) { Text("New Test", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = onDone) { Text("Done") }
            }
        )
    }
}

@Composable
private fun StepHeader(step: String, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(step, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

private fun filterDecimal(input: String): String {
    val cleaned = input.filter { it.isDigit() || it == '.' }
    val firstDot = cleaned.indexOf('.')
    return if (firstDot == -1) cleaned else cleaned.substring(0, firstDot + 1) + cleaned.substring(firstDot + 1).replace(".", "")
}
