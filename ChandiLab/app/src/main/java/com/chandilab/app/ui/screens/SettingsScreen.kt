package com.chandilab.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.chandilab.app.domain.Formatters
import com.chandilab.app.ui.components.AssayCard
import com.chandilab.app.ui.components.ConfirmDialog
import com.chandilab.app.ui.theme.LocalAssayPalette
import com.chandilab.app.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val allSamples by viewModel.allSamples.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val p = LocalAssayPalette.current

    var labName by remember(settings.labName) { mutableStateOf(settings.labName) }
    var ownerName by remember(settings.ownerName) { mutableStateOf(settings.ownerName) }
    var phone by remember(settings.phone) { mutableStateOf(settings.phone) }
    var address by remember(settings.address) { mutableStateOf(settings.address) }
    var defaultFee by remember(settings.defaultTestingFee) { mutableStateOf(settings.defaultTestingFee.toInt().toString()) }
    var defaultSample by remember(settings.defaultSampleWeightG) { mutableStateOf(Formatters.gramsPlain(settings.defaultSampleWeightG)) }
    var silverRate by remember(settings.silverRatePerGram) { mutableStateOf(String.format("%.2f", settings.silverRatePerGram)) }
    var sampleTarget by remember(settings.monthlySampleTarget) { mutableStateOf(settings.monthlySampleTarget.toString()) }
    var revenueTarget by remember(settings.monthlyRevenueTarget) { mutableStateOf(settings.monthlyRevenueTarget.toInt().toString()) }
    var showPinDialog by remember { mutableStateOf(false) }
    var newPin by remember { mutableStateOf("") }
    var showClearConfirm by remember { mutableStateOf(false) }

    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            viewModel.container.imageStorage.saveLogoFromUri(uri)?.let {
                viewModel.container.settingsStore.updateLogoPath(it); viewModel.emitToast("Lab logo updated")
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
            onDismissRequest = { showPinDialog = false }, title = { Text("Set 4-Digit App PIN") },
            text = { OutlinedTextField(value = newPin, onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) newPin = it }, label = { Text("4-digit PIN") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), singleLine = true) },
            confirmButton = { TextButton(enabled = newPin.length == 4, onClick = { scope.launch { viewModel.container.settingsStore.setPin(true, newPin); newPin = ""; showPinDialog = false; viewModel.emitToast("PIN lock enabled") } }) { Text("Enable") } },
            dismissButton = { TextButton(onClick = { showPinDialog = false }) { Text("Cancel") } }
        )
    }
    if (showClearConfirm) ConfirmDialog("Clear All Data?", "This permanently deletes all customers, samples, photos, expenses, and daybooks.", "Clear Everything", onConfirm = { viewModel.clearAllDemoData(); showClearConfirm = false }, onDismiss = { showClearConfirm = false })

    LazyColumn(contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 32.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Settings", style = MaterialTheme.typography.headlineMedium) }
        item {
            AssayCard {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Lab Identity (PDF Headers)", style = MaterialTheme.typography.titleMedium, color = p.silver)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (settings.logoPath.isNotBlank() && File(settings.logoPath).exists()) {
                            AsyncImage(model = File(settings.logoPath), contentDescription = "Lab Logo", contentScale = ContentScale.Crop, modifier = Modifier.size(56.dp).clip(RoundedCornerShape(10.dp)))
                        }
                        OutlinedButton(onClick = { logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) { Icon(Icons.Default.Image, null); Spacer(Modifier.width(6.dp)); Text("Pick Lab Logo") }
                    }
                    OutlinedTextField(value = labName, onValueChange = { labName = it }, label = { Text("Lab Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = ownerName, onValueChange = { ownerName = it }, label = { Text("Owner Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = { scope.launch { viewModel.container.settingsStore.updateLabProfile(labName, ownerName, phone, address); viewModel.emitToast("Lab profile saved") } }, modifier = Modifier.fillMaxWidth()) { Text("Save Lab Profile") }
                }
            }
        }
        item {
            AssayCard {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Rates & Defaults", style = MaterialTheme.typography.titleMedium, color = p.silver)
                    OutlinedTextField(value = silverRate, onValueChange = { silverRate = it }, label = { Text("Silver Rate (₹ / gram)") }, supportingText = { Text("Updated: ${Formatters.date(settings.silverRateUpdatedAt)}") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = defaultFee, onValueChange = { defaultFee = it }, label = { Text("Default Fee (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = defaultSample, onValueChange = { defaultSample = it }, label = { Text("Default Sample (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = sampleTarget, onValueChange = { sampleTarget = it }, label = { Text("Monthly Samples Goal") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = revenueTarget, onValueChange = { revenueTarget = it }, label = { Text("Monthly Rev Goal (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Button(onClick = {
                        scope.launch {
                            silverRate.toDoubleOrNull()?.let { viewModel.container.settingsStore.updateSilverRate(it) }
                            viewModel.container.settingsStore.updateDefaults(defaultFee.toDoubleOrNull() ?: 100.0, defaultSample.toDoubleOrNull() ?: 1.0)
                            viewModel.container.settingsStore.updateTargets(sampleTarget.toIntOrNull() ?: 150, revenueTarget.toDoubleOrNull() ?: 25000.0)
                            viewModel.emitToast("Rates & goals saved")
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Save Rates & Goals") }
                }
            }
        }
        item {
            AssayCard {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Appearance & Security", style = MaterialTheme.typography.titleMedium, color = p.silver)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Dark Theme (Charcoal / Silver)")
                        Switch(checked = settings.isDarkTheme, onCheckedChange = { dark -> scope.launch { viewModel.container.settingsStore.setDarkTheme(dark) } })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("PIN App Lock")
                        Switch(checked = settings.pinEnabled, onCheckedChange = { on -> if (on) showPinDialog = true else scope.launch { viewModel.container.settingsStore.setPin(false); viewModel.emitToast("PIN lock disabled") } })
                    }
                }
            }
        }
        item {
            AssayCard {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Backup, Export & Data", style = MaterialTheme.typography.titleMedium, color = p.silver)
                    Button(onClick = { backupLauncher.launch("ChandiLab_Backup_${Formatters.dayKey(System.currentTimeMillis())}.zip") }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Backup, null); Spacer(Modifier.width(6.dp)); Text("Backup Data + Photos (ZIP)") }
                    OutlinedButton(onClick = { restoreLauncher.launch(arrayOf("application/zip", "application/octet-stream")) }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Restore, null); Spacer(Modifier.width(6.dp)); Text("Restore from Backup ZIP") }
                    OutlinedButton(onClick = { csvLauncher.launch("ChandiLab_All_${Formatters.dayKey(System.currentTimeMillis())}.csv") }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.FileDownload, null); Spacer(Modifier.width(6.dp)); Text("Export All Records (CSV)") }
                    OutlinedButton(onClick = { showClearConfirm = true }, colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error), modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.DeleteForever, null); Spacer(Modifier.width(6.dp)); Text("Clear Demo / All Data") }
                    Text("100% Offline • Stored privately on your phone", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
