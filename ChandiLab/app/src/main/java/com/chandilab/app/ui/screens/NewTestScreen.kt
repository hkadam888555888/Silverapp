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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.chandilab.app.data.db.CustomerEntity
import com.chandilab.app.domain.Calculations
import com.chandilab.app.domain.Formatters
import com.chandilab.app.domain.OrnamentTypes
import com.chandilab.app.domain.PaymentMode
import com.chandilab.app.domain.SampleItem
import com.chandilab.app.ui.components.AssayCard
import com.chandilab.app.ui.components.BullionSparkBurst
import com.chandilab.app.ui.components.ClayButton
import com.chandilab.app.ui.components.ClayHeroBox
import com.chandilab.app.ui.components.ClayIconBox
import com.chandilab.app.ui.components.ClayStepBadge
import com.chandilab.app.ui.components.OdometerText
import com.chandilab.app.ui.components.PurityBadge
import com.chandilab.app.ui.components.PurityScaleBar
import com.chandilab.app.ui.components.RadialPurityArcGauge
import com.chandilab.app.ui.components.animatedBorderGlow
import com.chandilab.app.ui.components.clayDarken
import com.chandilab.app.ui.components.clayLighten
import com.chandilab.app.ui.components.claySurface
import com.chandilab.app.ui.components.rememberLabHaptics
import com.chandilab.app.ui.components.specularSweep
import com.chandilab.app.ui.theme.LocalAssayPalette
import com.chandilab.app.ui.theme.purityBgColor
import com.chandilab.app.ui.theme.purityColor
import com.chandilab.app.ui.viewmodel.MainViewModel
import com.chandilab.app.ui.viewmodel.NewTestViewModel
import com.chandilab.app.util.ContactsHelper
import com.chandilab.app.util.DeviceContact
import com.chandilab.app.util.ShareHelper
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.abs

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
    val haptics = rememberLabHaptics()
    val p = LocalAssayPalette.current

    var showCustomerSuggestions by remember { mutableStateOf(false) }
    var ornamentMenuExpanded by remember { mutableStateOf(false) }
    var tempCameraFile by remember { mutableStateOf<File?>(null) }
    var tempCameraIsCert by remember { mutableStateOf(false) }
    var autoSendCertAfterCapture by remember { mutableStateOf<SampleItem?>(null) }
    var showOptionalFee by remember { mutableStateOf(false) }
    var showAllContactsSheet by remember { mutableStateOf(false) }
    var deviceContacts by remember { mutableStateOf<List<DeviceContact>>(emptyList()) }
    var loadingContacts by remember { mutableStateOf(false) }
    var contactQuery by remember { mutableStateOf("") }
    var selectedAccountFilter by remember { mutableStateOf<String?>(null) }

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
        } else {
            file?.delete()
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

    fun openAllContactsSheet() {
        showAllContactsSheet = true
        contactQuery = ""
        selectedAccountFilter = null
        loadingContacts = true
        scope.launch {
            deviceContacts = ContactsHelper.readAllDeviceContacts(context)
            loadingContacts = false
        }
    }

    val contactsPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            openAllContactsSheet()
        } else {
            mainViewModel.emitToast("Opening system picker — allow Contacts to search all Gmail accounts")
            contactPicker.launch(null)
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
        if (granted) openAllContactsSheet()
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .claySurface(
                        cornerRadius = 22.dp,
                        topColor = p.cardTop,
                        bottomColor = p.cardBottom,
                        highlightColor = p.cardHighlight,
                        bevelBottomColor = p.cardBevelBottom,
                        elevation = 14.dp,
                        shadowAmbient = p.shadowAmbient,
                        shadowSpot = p.shadowSpot,
                        rimWidth = 1.5.dp
                    )
                    .padding(horizontal = 16.dp, vertical = 11.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        OdometerText(
                            text = if (st.liveResult.purityPercent > 0) "Touch ${Formatters.purity(st.liveResult.purityPercent)}" else "Enter Sikaa test",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (st.liveResult.purityPercent > 0) purityColor(st.liveResult.purityPercent) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Lab keeps ${st.keptByLabStr.ifBlank { "0" }}g  ·  ${Formatters.rupees(st.liveResult.retainedSilverValue)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = p.gold
                        )
                    }
                    ClayButton(
                        onClick = {
                            haptics.confirm()
                            viewModel.save()
                        },
                        enabled = !st.isSaving,
                        color = Color(0xFF1572F5),
                        cornerRadius = 15.dp,
                        elevation = 8.dp,
                        modifier = Modifier.height(48.dp),
                        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 10.dp)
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
            // Live Sikaa Assay Preview (3D ClayHeroBox)
            item {
                val r = st.liveResult
                val baseHero = when {
                    r.purityPercent >= 92.5 -> Color(0xFF0E8F5B)
                    r.purityPercent >= 80.0 -> Color(0xFFC77708)
                    r.purityPercent > 0.0 -> Color(0xFFC9303E)
                    else -> p.heroMid
                }
                ClayHeroBox(
                    topColor = baseHero.clayLighten(0.18f),
                    midColor = baseHero,
                    bottomColor = baseHero.clayDarken(0.28f),
                    cornerRadius = 22.dp,
                    elevation = 12.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .animatedBorderGlow(
                            color = if (r.purityPercent > 0) baseHero.clayLighten(0.45f) else p.heroBorder,
                            cornerRadius = 22.dp,
                            active = r.purityPercent > 0,
                            strokeWidth = 2.dp
                        )
                        .specularSweep(enabled = r.purityPercent >= 92.5, alpha = 0.14f, periodMs = 4400)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                RadialPurityArcGauge(
                                    purityPercent = r.purityPercent,
                                    size = 78.dp,
                                    strokeWidth = 7.dp,
                                    darkBackdrop = true
                                )
                                Column {
                                    Text(
                                        if (st.certificateRequested) "Certificate test" else "Test only",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.88f),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    OdometerText(
                                        text = Formatters.purity(r.purityPercent),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White
                                    )
                                    if (r.basePurityPercent > 0.0 && abs(r.touchAdjustment) >= 0.0001) {
                                        Text(
                                            "Base ${Formatters.purity(r.basePurityPercent)} ${Calculations.formatTouchAdjustment(r.touchAdjustment)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Fine Silver", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.82f))
                                OdometerText(
                                    text = Formatters.grams(r.fineSilverG),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(2.dp))
                                Text("Kept ${Formatters.rupees(r.retainedSilverValue)}", style = MaterialTheme.typography.labelSmall, color = p.heroGold, fontWeight = FontWeight.SemiBold)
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
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                tonalElevation = 0.dp,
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
                        val allOrnamentOptions = remember(allSamples) {
                            val seen = LinkedHashMap<String, String>()
                            allSamples
                                .map { it.sample.ornamentType.trim() }
                                .filter { it.isNotEmpty() && !it.equals("Other", ignoreCase = true) }
                                .groupingBy { it.lowercase() }
                                .eachCount()
                                .entries
                                .sortedByDescending { it.value }
                                .forEach { (key, _) ->
                                    val display = allSamples.firstOrNull { it.sample.ornamentType.trim().equals(key, ignoreCase = true) }
                                        ?.sample?.ornamentType?.trim().orEmpty()
                                    if (display.isNotEmpty()) seen.putIfAbsent(key, display)
                                }
                            OrnamentTypes.PRESETS.forEach { preset ->
                                seen.putIfAbsent(preset.lowercase(), preset)
                            }
                            seen.values.toList()
                        }
                        val filteredOrnamentMenu = remember(st.ornamentType, allOrnamentOptions) {
                            val q = st.ornamentType.trim()
                            if (q.isEmpty()) allOrnamentOptions
                            else allOrnamentOptions.filter { it.contains(q, ignoreCase = true) }
                        }
                        ExposedDropdownMenuBox(
                            expanded = ornamentMenuExpanded && filteredOrnamentMenu.isNotEmpty(),
                            onExpandedChange = { ornamentMenuExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = st.ornamentType,
                                onValueChange = { typed ->
                                    viewModel.updateField { s -> s.copy(ornamentType = typed, customOrnamentType = "") }
                                    ornamentMenuExpanded = true
                                },
                                label = { Text("Ornament Name *") },
                                placeholder = { Text("Type any name (e.g. Payal, Kardhani, Coin)") },
                                isError = st.showValidation && st.errors.ornamentType != null,
                                supportingText = if (st.showValidation && st.errors.ornamentType != null) {
                                    { Text(st.errors.ornamentType!!) }
                                } else null,
                                trailingIcon = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (st.ornamentType.isNotEmpty()) {
                                            IconButton(onClick = {
                                                viewModel.updateField { s -> s.copy(ornamentType = "", customOrnamentType = "") }
                                                ornamentMenuExpanded = true
                                            }) {
                                                Icon(Icons.Default.Close, "Clear ornament name", modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        ExposedDropdownMenuDefaults.TrailingIcon(ornamentMenuExpanded)
                                    }
                                },
                                singleLine = true,
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable).fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = ornamentMenuExpanded && filteredOrnamentMenu.isNotEmpty(),
                                onDismissRequest = { ornamentMenuExpanded = false }
                            ) {
                                filteredOrnamentMenu.take(12).forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            viewModel.updateField { s -> s.copy(ornamentType = option, customOrnamentType = "") }
                                            ornamentMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(allOrnamentOptions.take(10), key = { it.lowercase() }) { option ->
                                FilterChip(
                                    selected = st.ornamentType.trim().equals(option, ignoreCase = true),
                                    onClick = {
                                        viewModel.updateField { s -> s.copy(ornamentType = option, customOrnamentType = "") }
                                        ornamentMenuExpanded = false
                                    },
                                    label = { Text(option) }
                                )
                            }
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
                                    .claySurface(
                                        cornerRadius = 14.dp,
                                        topColor = p.wellBottom,
                                        bottomColor = p.wellTop,
                                        highlightColor = p.cardHighlight,
                                        bevelBottomColor = p.cardBevelBottom,
                                        elevation = 4.dp,
                                        shadowAmbient = p.shadowAmbient,
                                        shadowSpot = p.shadowSpot,
                                        rimWidth = 1.dp
                                    )
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        if (st.pieces > 1) {
                                            haptics.tick()
                                            viewModel.updateField { s -> s.copy(pieces = s.pieces - 1) }
                                        }
                                    },
                                    modifier = Modifier.size(44.dp)
                                ) { Icon(Icons.Default.Remove, "Decrease", modifier = Modifier.size(18.dp)) }
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 4.dp)) {
                                    Text("${st.pieces}", fontWeight = FontWeight.Bold)
                                    Text("pcs", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(
                                    onClick = {
                                        haptics.tick()
                                        viewModel.updateField { s -> s.copy(pieces = s.pieces + 1) }
                                    },
                                    modifier = Modifier.size(44.dp)
                                ) { Icon(Icons.Default.Add, "Increase", modifier = Modifier.size(18.dp)) }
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
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            val testOnlySelected = !st.certificateRequested
                            val modeBlue = Color(0xFF1572F5)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .claySurface(
                                        cornerRadius = 16.dp,
                                        topColor = if (testOnlySelected) modeBlue.clayLighten(0.24f) else p.wellBottom,
                                        bottomColor = if (testOnlySelected) modeBlue.clayDarken(0.22f) else p.wellTop,
                                        highlightColor = if (testOnlySelected) Color.White.copy(alpha = 0.58f) else p.cardHighlight,
                                        bevelBottomColor = if (testOnlySelected) modeBlue.clayDarken(0.45f) else p.cardBevelBottom,
                                        elevation = if (testOnlySelected) 8.dp else 3.dp,
                                        shadowAmbient = if (testOnlySelected) modeBlue.copy(alpha = 0.35f) else p.shadowAmbient,
                                        shadowSpot = if (testOnlySelected) modeBlue.copy(alpha = 0.50f) else p.shadowSpot
                                    )
                                    .clickable {
                                        haptics.tick()
                                        viewModel.setCertificateRequested(false)
                                    }
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Test Only", fontWeight = FontWeight.Bold, color = if (testOnlySelected) Color.White else MaterialTheme.colorScheme.onSurface)
                                    Text("Keep 2.5–3.0 g", style = MaterialTheme.typography.labelSmall, color = if (testOnlySelected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .claySurface(
                                        cornerRadius = 16.dp,
                                        topColor = if (!testOnlySelected) modeBlue.clayLighten(0.24f) else p.wellBottom,
                                        bottomColor = if (!testOnlySelected) modeBlue.clayDarken(0.22f) else p.wellTop,
                                        highlightColor = if (!testOnlySelected) Color.White.copy(alpha = 0.58f) else p.cardHighlight,
                                        bevelBottomColor = if (!testOnlySelected) modeBlue.clayDarken(0.45f) else p.cardBevelBottom,
                                        elevation = if (!testOnlySelected) 8.dp else 3.dp,
                                        shadowAmbient = if (!testOnlySelected) modeBlue.copy(alpha = 0.35f) else p.shadowAmbient,
                                        shadowSpot = if (!testOnlySelected) modeBlue.copy(alpha = 0.50f) else p.shadowSpot
                                    )
                                    .clickable {
                                        haptics.tick()
                                        viewModel.setCertificateRequested(true)
                                    }
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Default.Verified, null, modifier = Modifier.size(14.dp), tint = if (!testOnlySelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Certificate", fontWeight = FontWeight.Bold, color = if (!testOnlySelected) Color.White else MaterialTheme.colorScheme.onSurface)
                                    }
                                    Text("Keep 4.5–5.0 g", style = MaterialTheme.typography.labelSmall, color = if (!testOnlySelected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant)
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
                        AnimatedVisibility(visible = st.certificateRequested) {
                            val certParsed = st.certificateNoStr.toIntOrNull()
                            val certInvalid = st.certificateNoStr.isNotEmpty() && (certParsed == null || certParsed !in 1000..9999)
                            OutlinedTextField(
                                value = st.certificateNoStr,
                                onValueChange = { raw ->
                                    val digits = raw.filter(Char::isDigit).take(4)
                                    viewModel.updateField { s -> s.copy(certificateNoStr = digits) }
                                },
                                label = { Text("Certificate Serial No. (1000–9999)") },
                                placeholder = { Text("Auto: ${settings.nextCertificateNo}") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                isError = certInvalid,
                                supportingText = {
                                    Text(
                                        if (certInvalid) "Enter a 4-digit serial number between 1000 and 9999"
                                        else "1000–9999 series · leave blank for auto (${settings.nextCertificateNo})"
                                    )
                                },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // 4. Unit-less Sikaa Touch Calculator with Adjustment (+ / -)
            item {
                AssayCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StepHeader("4", "Sikaa Touch Calculation")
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
                                label = { Text("Weight *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                isError = st.showValidation && st.errors.testWeight != null,
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = st.chemicalReadingStr,
                            onValueChange = { viewModel.updateField { s -> s.copy(chemicalReadingStr = filterDecimal(it)) } },
                            label = { Text("Reading *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            isError = st.showValidation && (st.errors.chemicalReading != null || st.errors.purityRange != null),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = st.touchAdjustmentStr,
                                onValueChange = { viewModel.updateField { s -> s.copy(touchAdjustmentStr = filterSignedDecimal(it)) } },
                                label = { Text("Adjust (±)") },
                                placeholder = { Text("+.80 / -.40") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                isError = st.showValidation && st.errors.touchAdjustment != null,
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                FilterChip(
                                    selected = st.touchAdjustmentStr.startsWith("+"),
                                    onClick = {
                                        viewModel.updateField { s ->
                                            val body = s.touchAdjustmentStr.trimStart('+', '-')
                                            s.copy(touchAdjustmentStr = "+$body")
                                        }
                                    },
                                    label = { Text("+", fontWeight = FontWeight.Bold) }
                                )
                                FilterChip(
                                    selected = st.touchAdjustmentStr.startsWith("-"),
                                    onClick = {
                                        viewModel.updateField { s ->
                                            val body = s.touchAdjustmentStr.trimStart('+', '-')
                                            s.copy(touchAdjustmentStr = "-$body")
                                        }
                                    },
                                    label = { Text("−", fontWeight = FontWeight.Bold) }
                                )
                                if (st.touchAdjustmentStr.isNotEmpty()) {
                                    FilterChip(
                                        selected = false,
                                        onClick = { viewModel.updateField { s -> s.copy(touchAdjustmentStr = "") } },
                                        label = { Text("0") }
                                    )
                                }
                            }
                        }
                        val formulaErr = if (st.showValidation) {
                            st.errors.chemicalReading ?: st.errors.touchAdjustment ?: st.errors.purityRange
                        } else null
                        if (formulaErr != null) {
                            Text(formulaErr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        } else {
                            val adjPart = if (abs(st.liveResult.touchAdjustment) >= 0.0001) {
                                " ${Calculations.formatTouchAdjustment(st.liveResult.touchAdjustment)}"
                            } else ""
                            Text(
                                "Touch = (${st.sikaaStr.ifBlank { "Sikaa" }} × ${st.chemicalReadingStr.ifBlank { "Reading" }}) ÷ ${st.testWeightStr.ifBlank { "Weight" }}$adjPart = ${Formatters.purity(st.liveResult.purityPercent)}  ·  decimal after 2 digits",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (st.liveResult.purityPercent > 0) purityColor(st.liveResult.purityPercent) else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (st.liveResult.purityPercent > 0) FontWeight.SemiBold else FontWeight.Normal
                            )
                            if (abs(st.liveResult.touchAdjustment) >= 0.0001) {
                                Text(
                                    "Internal only: Real ${Formatters.purity(st.liveResult.basePurityPercent)}  →  ${Calculations.formatTouchAdjustment(st.liveResult.touchAdjustment)}  →  Issued ${Formatters.purity(st.liveResult.purityPercent)} (never shown on certificate or shares)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = p.gold,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // 5. Certificate Photo & Ornament Photos
            item {
                AssayCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        StepHeader("5", "Certificate & Photos")
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ClayButton(
                                onClick = { launchCamera(isCertificate = true) },
                                color = Color(0xFF1572F5),
                                cornerRadius = 14.dp,
                                elevation = 7.dp,
                                modifier = Modifier.weight(1f).height(46.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Default.CameraAlt, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Certificate Photo", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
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
            icon = {
                Box(contentAlignment = Alignment.Center) {
                    BullionSparkBurst(triggerKey = savedId.toInt().coerceAtLeast(1), color = Color(0xFF10B981), size = 92.dp)
                    ClayIconBox(
                        icon = Icons.Default.CheckCircle,
                        color = Color(0xFF0E9F6E),
                        size = 54.dp,
                        cornerRadius = 18.dp,
                        iconSize = 28.dp,
                        elevation = 10.dp
                    )
                }
            },
            title = { Text("Saved · ${savedItem?.sample?.reportNo ?: ""}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Touch: ${Formatters.purity(st.liveResult.purityPercent)}  ·  Fine: ${Formatters.grams(st.liveResult.fineSilverG)}",
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Retained by lab: ${st.keptByLabStr}g (${Formatters.rupees(st.liveResult.retainedSilverValue)})",
                        color = p.gold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (abs(st.liveResult.touchAdjustment) >= 0.0001) {
                        Text(
                            "Internal: Real ${Formatters.purity(st.liveResult.basePurityPercent)} → ${Calculations.formatTouchAdjustment(st.liveResult.touchAdjustment)} → Issued ${Formatters.purity(st.liveResult.purityPercent)} (private)",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    val assignedCertNo = savedItem?.sample?.certificateNo ?: st.certificateNoStr.toIntOrNull()?.takeIf { it in 1000..9999 }
                    if (assignedCertNo != null) {
                        Text(
                            "Certificate No. $assignedCertNo",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ClayButton(
                            onClick = {
                                savedItem?.let { item ->
                                    scope.launch {
                                        val pdf = mainViewModel.generateOfficialCertificatePdf(item)
                                        ShareHelper.shareFile(context, pdf, "application/pdf", "Official Certificate PDF")
                                    }
                                }
                            },
                            color = Color(0xFF1B7D48),
                            cornerRadius = 12.dp,
                            modifier = Modifier.weight(1f).height(44.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Cert PDF", maxLines = 1, fontWeight = FontWeight.Bold)
                        }
                        ClayButton(
                            onClick = {
                                savedItem?.let { item ->
                                    scope.launch {
                                        val pdf = mainViewModel.generateOfficialCertificatePdf(item)
                                        val resolvedCertNo = pdf.nameWithoutExtension.removePrefix("Certificate_").toIntOrNull()
                                        val certItem = item.copy(
                                            sample = item.sample.copy(
                                                certificateNo = resolvedCertNo ?: item.sample.certificateNo ?: assignedCertNo
                                            )
                                        )
                                        ShareHelper.shareFileToWhatsApp(
                                            context = context,
                                            file = pdf,
                                            phone = item.customer.phone,
                                            caption = ShareHelper.buildCertificateCaption(certItem, settings),
                                            mimeType = "application/pdf",
                                            title = "Send Certificate PDF"
                                        )
                                    }
                                }
                            },
                            color = Color(0xFF0E9F6E),
                            cornerRadius = 12.dp,
                            modifier = Modifier.weight(1f).height(44.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("WA PDF", maxLines = 1, fontWeight = FontWeight.Bold)
                        }
                    }
                    OutlinedButton(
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
                        Icon(if (existingCertFile != null) Icons.AutoMirrored.Filled.Chat else Icons.Default.CameraAlt, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (existingCertFile != null) "Send Certificate Photo" else "Capture & Send Photo")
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
    // All-Account Read-Only Mobile Contacts Sheet (includes secondary Gmail, Phone, SIM & unnamed numbers)
    if (showAllContactsSheet) {
        val accountOptions = remember(deviceContacts) {
            deviceContacts
                .flatMap { it.accountLabel.split(" · ") }
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .sorted()
        }
        val filteredContacts = remember(deviceContacts, contactQuery, selectedAccountFilter) {
            val q = contactQuery.trim().lowercase()
            deviceContacts.filter { c ->
                val matchesAcc = selectedAccountFilter == null || c.accountLabel.contains(selectedAccountFilter!!, ignoreCase = true)
                val matchesQ = q.isEmpty() ||
                    c.name.lowercase().contains(q) ||
                    c.phone.lowercase().contains(q) ||
                    c.accountLabel.lowercase().contains(q)
                matchesAcc && matchesQ
            }
        }
        ModalBottomSheet(onDismissRequest = { showAllContactsSheet = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "All Mobile Contacts (${filteredContacts.size})",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Read-only · All Gmail, SIM & phone accounts · Never edits mobile",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = {
                        showAllContactsSheet = false
                        contactPicker.launch(null)
                    }) {
                        Text("System")
                    }
                }
                OutlinedTextField(
                    value = contactQuery,
                    onValueChange = { contactQuery = it },
                    placeholder = { Text("Search name, number, or Gmail account...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    trailingIcon = if (contactQuery.isNotEmpty()) {
                        { IconButton(onClick = { contactQuery = "" }) { Icon(Icons.Default.Close, "Clear") } }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (accountOptions.size > 1) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = selectedAccountFilter == null,
                                onClick = { selectedAccountFilter = null },
                                label = { Text("All (${deviceContacts.size})", maxLines = 1) }
                            )
                        }
                        items(accountOptions) { acc ->
                            FilterChip(
                                selected = selectedAccountFilter == acc,
                                onClick = { selectedAccountFilter = if (selectedAccountFilter == acc) null else acc },
                                label = { Text(acc, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                        }
                    }
                }
                when {
                    loadingContacts -> {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    filteredContacts.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(140.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (deviceContacts.isEmpty()) "No mobile numbers found across accounts." else "No contacts match \"$contactQuery\".",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().height(360.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items(filteredContacts, key = { "${it.name}|${it.phone}|${it.accountLabel}" }) { c ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            viewModel.selectContact(c.name, c.phone)
                                            showCustomerSuggestions = false
                                            showAllContactsSheet = false
                                        }
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            c.name,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            c.phone,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (c.accountLabel.isNotBlank()) {
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            c.accountLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                HorizontalDivider(color = p.dividerSubtle)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun StepHeader(step: String, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ClayStepBadge(step = step)
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

internal fun filterDecimal(input: String): String {
    val cleaned = input.filter { it.isDigit() || it == '.' }
    val firstDot = cleaned.indexOf('.')
    return if (firstDot == -1) cleaned else cleaned.substring(0, firstDot + 1) + cleaned.substring(firstDot + 1).replace(".", "")
}

internal fun filterSignedDecimal(input: String): String {
    val trimmed = input.trim()
    val sign = when {
        trimmed.startsWith("+") -> "+"
        trimmed.startsWith("-") -> "-"
        else -> ""
    }
    val unsigned = trimmed.drop(sign.length)
    return sign + filterDecimal(unsigned)
}
