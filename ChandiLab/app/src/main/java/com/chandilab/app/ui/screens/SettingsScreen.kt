package com.chandilab.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.chandilab.app.domain.Formatters
import com.chandilab.app.ui.components.AssayCard
import com.chandilab.app.ui.components.ClayButton
import com.chandilab.app.ui.components.ClayIconBox
import com.chandilab.app.ui.components.ClayMonogramBox
import com.chandilab.app.ui.components.ConfirmDialog
import com.chandilab.app.ui.theme.LocalAssayPalette
import com.chandilab.app.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: MainViewModel, onBack: () -> Unit = {}) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val allSamples by viewModel.allSamples.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val p = LocalAssayPalette.current

    var labName by remember(settings.labName) { mutableStateOf(settings.labName) }
    var ownerName by remember(settings.ownerName) { mutableStateOf(settings.ownerName) }
    var phone by remember(settings.phone) { mutableStateOf(settings.phone) }
    var address by remember(settings.address) { mutableStateOf(settings.address) }
    var defaultSikaa by remember(settings.defaultSikaa) {
        mutableStateOf(if (settings.defaultSikaa % 1.0 == 0.0) settings.defaultSikaa.toInt().toString() else String.format("%.2f", settings.defaultSikaa))
    }
    var defaultKeptTestOnly by remember(settings.defaultKeptTestOnlyG) { mutableStateOf(Formatters.gramsPlain(settings.defaultKeptTestOnlyG)) }
    var defaultKeptWithCert by remember(settings.defaultKeptWithCertG) { mutableStateOf(Formatters.gramsPlain(settings.defaultKeptWithCertG)) }
    var defaultFee by remember(settings.defaultTestingFee) { mutableStateOf(settings.defaultTestingFee.toInt().toString()) }
    var defaultSample by remember(settings.defaultSampleWeightG) { mutableStateOf(Formatters.plainNumber(settings.defaultSampleWeightG)) }
    var silverRate by remember(settings.silverRatePerGram) { mutableStateOf(String.format("%.2f", settings.silverRatePerGram)) }
    var sampleTarget by remember(settings.monthlySampleTarget) { mutableStateOf(settings.monthlySampleTarget.toString()) }
    var revenueTarget by remember(settings.monthlyRevenueTarget) { mutableStateOf(settings.monthlyRevenueTarget.toInt().toString()) }
    var nextCertNo by remember(settings.nextCertificateNo) { mutableStateOf(settings.nextCertificateNo.toString()) }
    var showPinDialog by remember { mutableStateOf(false) }
    var newPin by remember { mutableStateOf("") }
    var showClearConfirm by remember { mutableStateOf(false) }

    val importContactsPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) viewModel.importAllContacts(context)
        else viewModel.emitToast("Contacts permission needed to import phone contacts")
    }

    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            viewModel.container.imageStorage.saveLogoFromUri(uri)?.let {
                viewModel.container.settingsStore.updateLogoPath(it)
                viewModel.emitToast("Lab logo updated")
            }
        }
    }
    val backupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) scope.launch {
            viewModel.container.backupManager.exportBackupToUri(uri)
                .onSuccess { viewModel.emitToast("Backup saved ($it photos included)") }
                .onFailure { viewModel.emitToast("Backup failed: ${it.message}") }
        }
    }
    val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            viewModel.container.backupManager.restoreBackupFromUri(uri)
                .onSuccess { viewModel.emitToast("Restored $it samples & photos") }
                .onFailure { viewModel.emitToast("Restore failed: ${it.message}") }
        }
    }
    val csvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) scope.launch {
            context.contentResolver.openOutputStream(uri)?.use { it.write(viewModel.container.csvExporter.samplesToCsv(allSamples).toByteArray()) }
            viewModel.emitToast("Exported all ${allSamples.size} records to CSV")
        }
    }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Set 4-Digit App PIN") },
            text = {
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) newPin = it },
                    label = { Text("4-digit PIN") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                TextButton(
                    enabled = newPin.length == 4,
                    onClick = {
                        scope.launch {
                            viewModel.container.settingsStore.setPin(true, newPin)
                            newPin = ""
                            showPinDialog = false
                            viewModel.emitToast("PIN lock enabled")
                        }
                    }
                ) { Text("Enable") }
            },
            dismissButton = { TextButton(onClick = { showPinDialog = false }) { Text("Cancel") } }
        )
    }
    if (showClearConfirm) {
        ConfirmDialog(
            "Clear All Data?",
            "This permanently deletes all customers, samples, photos, expenses, and daybooks.",
            "Clear Everything",
            onConfirm = { viewModel.clearAllDemoData(); showClearConfirm = false },
            onDismiss = { showClearConfirm = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Defaults", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                }
            )
        }
    ) { padding ->
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {
            AssayCard {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsSectionTitle(Icons.Default.Store, "Lab Identity (PDF Reports)", Color(0xFF1572F5))

                    // Intentionally fixed print-paper palette so preview matches the exported white PDF sheet
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (settings.logoPath.isNotBlank() && File(settings.logoPath).exists()) {
                                AsyncImage(
                                    model = File(settings.logoPath),
                                    contentDescription = "Lab Logo Preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp))
                                )
                            } else {
                                ClayMonogramBox(
                                    text = "Ag",
                                    topColor = Color(0xFF28B3FF),
                                    bottomColor = Color(0xFF145CE8),
                                    textColor = Color(0xFFFFE47A),
                                    size = 44.dp,
                                    cornerRadius = 13.dp,
                                    elevation = 6.dp
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "PDF header preview",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF64748B)
                                )
                                Text(
                                    labName.ifBlank { "ChandiLab Silver Testing" },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF0F172A),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val sub = listOf(ownerName, phone, address).filter { it.isNotBlank() }.joinToString(" · ")
                                if (sub.isNotBlank()) {
                                    Text(
                                        sub,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF475569),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = { logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Image, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (settings.logoPath.isNotBlank()) "Change Logo" else "Pick Lab Logo")
                        }
                    }

                    OutlinedTextField(value = labName, onValueChange = { labName = it }, label = { Text("Lab Name") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = ownerName, onValueChange = { ownerName = it }, label = { Text("Owner Name") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    ClayButton(
                        onClick = {
                            scope.launch {
                                viewModel.container.settingsStore.updateLabProfile(labName, ownerName, phone, address)
                                viewModel.emitToast("Lab profile saved")
                            }
                        },
                        color = Color(0xFF1572F5),
                        cornerRadius = 14.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save Lab Profile", fontWeight = FontWeight.Bold) }
                }
            }
        }

        item {
            AssayCard {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsSectionTitle(Icons.Default.Tune, "Sikaa Test, Rates & Defaults", Color(0xFFD9820B))
                    OutlinedTextField(
                        value = silverRate,
                        onValueChange = { silverRate = it },
                        label = { Text("Silver Rate (₹ / gram)") },
                        supportingText = { Text("Updated: ${Formatters.date(settings.silverRateUpdatedAt)}") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = defaultSikaa, onValueChange = { defaultSikaa = it }, label = { Text("Default Sikaa") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = defaultSample, onValueChange = { defaultSample = it }, label = { Text("Default Weight") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = defaultKeptTestOnly, onValueChange = { defaultKeptTestOnly = it }, label = { Text("Test Only Kept (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = defaultKeptWithCert, onValueChange = { defaultKeptWithCert = it }, label = { Text("Certificate Kept (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = defaultFee, onValueChange = { defaultFee = it }, label = { Text("Optional Extra Fee (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    val certParsed = nextCertNo.toIntOrNull()
                    val certError = nextCertNo.isNotBlank() && (certParsed == null || certParsed !in 1000..9999)
                    OutlinedTextField(
                        value = nextCertNo,
                        onValueChange = { raw -> nextCertNo = raw.filter(Char::isDigit).take(4) },
                        label = { Text("Next Certificate No. (1000–9999)") },
                        isError = certError,
                        supportingText = {
                            Text(
                                if (certError) "Enter a number between 1000 and 9999"
                                else "Used automatically for each new certificate PDF (wraps 9999 → 1000)"
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = sampleTarget, onValueChange = { sampleTarget = it }, label = { Text("Monthly Samples Goal") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = revenueTarget, onValueChange = { revenueTarget = it }, label = { Text("Monthly Rev Goal (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
                    }
                    ClayButton(
                        onClick = {
                            scope.launch {
                                val parsedCert = nextCertNo.toIntOrNull()
                                if (nextCertNo.isNotBlank() && (parsedCert == null || parsedCert !in 1000..9999)) {
                                    viewModel.emitToast("Next Certificate No. must be between 1000 and 9999")
                                    return@launch
                                }
                                silverRate.toDoubleOrNull()?.let { viewModel.container.settingsStore.updateSilverRate(it) }
                                viewModel.container.settingsStore.updateLabDefaults(
                                    sikaa = defaultSikaa.toDoubleOrNull() ?: 100.0,
                                    keptTestOnlyG = defaultKeptTestOnly.toDoubleOrNull() ?: 2.5,
                                    keptWithCertG = defaultKeptWithCert.toDoubleOrNull() ?: 4.5,
                                    fee = defaultFee.toDoubleOrNull() ?: 0.0,
                                    sampleWeightG = defaultSample.toDoubleOrNull() ?: 1.0
                                )
                                parsedCert?.takeIf { it in 1000..9999 }?.let {
                                    viewModel.container.settingsStore.setNextCertificateNo(it)
                                }
                                viewModel.container.settingsStore.updateTargets(sampleTarget.toIntOrNull() ?: 150, revenueTarget.toDoubleOrNull() ?: 25000.0)
                                viewModel.emitToast("Sikaa defaults, rates & certificate series saved")
                            }
                        },
                        color = Color(0xFF1572F5),
                        cornerRadius = 14.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save Rates & Defaults", fontWeight = FontWeight.Bold) }
                }
            }
        }

        item {
            AssayCard {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsSectionTitle(Icons.Default.Security, "Appearance & Security", Color(0xFF6366F1))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dark Theme", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            Text("Charcoal & silver shop theme", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = settings.isDarkTheme, onCheckedChange = { dark -> scope.launch { viewModel.container.settingsStore.setDarkTheme(dark) } })
                    }
                    HorizontalDivider(color = p.dividerSubtle)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("PIN App Lock", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            Text("Require 4-digit PIN when opening app", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = settings.pinEnabled,
                            onCheckedChange = { on ->
                                if (on) showPinDialog = true
                                else scope.launch {
                                    viewModel.container.settingsStore.setPin(false)
                                    viewModel.emitToast("PIN lock disabled")
                                }
                            }
                        )
                    }
                }
            }
        }

        item {
            AssayCard {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsSectionTitle(Icons.Default.Storage, "Backup, Export & Data", Color(0xFF0E9F6E))
                    OutlinedButton(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
                            if (granted) viewModel.importAllContacts(context)
                            else importContactsPermLauncher.launch(Manifest.permission.READ_CONTACTS)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Contacts, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Import All Mobile Contacts (Read-Only)")
                    }
                    Text(
                        "Reads all Gmail, SIM & phone accounts. Deleting a customer inside ChandiLab never affects your mobile contacts.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ClayButton(
                        onClick = { backupLauncher.launch("ChandiLab_Backup_${Formatters.dayKey(System.currentTimeMillis())}.zip") },
                        color = Color(0xFF0E9F6E),
                        cornerRadius = 14.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Backup, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Backup Data + Photos (ZIP)", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { restoreLauncher.launch(arrayOf("application/zip", "application/octet-stream")) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Restore, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Restore from Backup ZIP")
                    }
                    OutlinedButton(
                        onClick = { csvLauncher.launch("ChandiLab_All_${Formatters.dayKey(System.currentTimeMillis())}.csv") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.FileDownload, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Export All Records (CSV)")
                    }
                    OutlinedButton(
                        onClick = { showClearConfirm = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.DeleteForever, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Clear Demo / All Data")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Lock, null, tint = p.silver, modifier = Modifier.size(14.dp))
                        Text(
                            "100% Offline • All data & photos stay private on your phone",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun SettingsSectionTitle(icon: ImageVector, title: String, color: Color = Color(0xFF1572F5)) {
    val p = LocalAssayPalette.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ClayIconBox(
            icon = icon,
            color = color,
            size = 34.dp,
            cornerRadius = 11.dp,
            iconSize = 18.dp,
            elevation = 5.dp
        )
        Text(title, style = MaterialTheme.typography.titleMedium, color = p.silver, fontWeight = FontWeight.SemiBold)
    }
}
