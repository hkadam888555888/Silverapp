package com.chandilab.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chandilab.app.data.db.CustomerEntity
import com.chandilab.app.domain.Formatters
import com.chandilab.app.ui.components.AssayCard
import com.chandilab.app.ui.components.ClayActionIconButton
import com.chandilab.app.ui.components.ClayButton
import com.chandilab.app.ui.components.ConfirmDialog
import com.chandilab.app.ui.components.CustomerAvatar
import com.chandilab.app.ui.components.EmptyStateView
import com.chandilab.app.ui.components.KpiTile
import com.chandilab.app.ui.components.SectionHeader
import com.chandilab.app.ui.components.dialPhoneNumber
import com.chandilab.app.ui.components.rememberLabHaptics
import com.chandilab.app.ui.theme.LocalAssayPalette
import com.chandilab.app.ui.viewmodel.MainViewModel
import com.chandilab.app.util.ShareHelper

private enum class CustomerSort(val label: String) {
    AZ("A–Z"),
    SAMPLES("Most Samples"),
    REVENUE("Top Revenue"),
    DUES("Has Dues")
}

@Composable
fun CustomersScreen(viewModel: MainViewModel, onCustomerClick: (Long) -> Unit) {
    val summaries by viewModel.customerSummaries.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptics = rememberLabHaptics()
    var query by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf(CustomerSort.AZ) }
    val p = LocalAssayPalette.current

    val filtered = remember(summaries, query, sortMode) {
        val q = query.trim().lowercase()
        val base = if (q.isEmpty()) summaries
        else summaries.filter {
            it.customer.name.lowercase().contains(q) ||
                it.customer.phone.lowercase().contains(q) ||
                it.customer.village.lowercase().contains(q)
        }
        when (sortMode) {
            CustomerSort.AZ -> base.sortedBy { it.customer.name.lowercase() }
            CustomerSort.SAMPLES -> base.sortedByDescending { it.sampleCount }
            CustomerSort.REVENUE -> base.sortedByDescending { it.totalRevenue }
            CustomerSort.DUES -> base.filter { it.totalDues > 0.001 }.sortedByDescending { it.totalDues }
        }
    }

    val importPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) viewModel.importAllContacts(context)
        else viewModel.emitToast("Contacts permission needed to import phone contacts")
    }

    fun triggerImportContacts() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        if (granted) viewModel.importAllContacts(context)
        else importPermLauncher.launch(Manifest.permission.READ_CONTACTS)
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier.padding(16.dp, 12.dp, 16.dp, 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Customers (${filtered.size})", style = MaterialTheme.typography.headlineMedium)
                OutlinedButton(
                    onClick = { triggerImportContacts() },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Contacts, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Sync Phone", style = MaterialTheme.typography.labelMedium)
                }
            }
            Text(
                "Read-only copy across all Gmail, SIM & phone accounts · Deleting here never deletes mobile contacts.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search name, phone, village...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = if (query.isNotEmpty()) {
                    { IconButton(onClick = { query = "" }) { Icon(Icons.Default.Close, "Clear search") } }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CustomerSort.entries) { mode ->
                    FilterChip(
                        selected = sortMode == mode,
                        onClick = { sortMode = mode },
                        label = { Text(mode.label) }
                    )
                }
            }
        }
        if (filtered.isEmpty()) {
            EmptyStateView(
                if (sortMode == CustomerSort.DUES) "No customers with dues" else "No customers found",
                if (sortMode == CustomerSort.DUES) "All customers are settled!" else "Customers are added automatically when saving a test.",
                Icons.Default.People
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 112.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.customer.id }) { cs ->
                    AssayCard(onClick = { onCustomerClick(cs.customer.id) }) {
                        Row(
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CustomerAvatar(name = cs.customer.name, size = 46.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    cs.customer.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    listOf(cs.customer.phone, cs.customer.village).filter { it.isNotBlank() }
                                        .joinToString(" • ").ifBlank { "No contact details" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    "${cs.sampleCount} samples • ${Formatters.grams(cs.totalFineSilverG)} fine",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = p.silver
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    Formatters.rupees(cs.totalRevenue),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = p.gold,
                                    fontWeight = FontWeight.Bold
                                )
                                if (cs.totalDues > 0.0) {
                                    Text(
                                        "Due ${Formatters.rupees(cs.totalDues)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = p.purityRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            if (cs.customer.phone.isNotBlank()) {
                                Spacer(Modifier.width(8.dp))
                                ClayActionIconButton(
                                    onClick = {
                                        haptics.tick()
                                        dialPhoneNumber(context, cs.customer.phone)
                                    },
                                    icon = Icons.Default.Call,
                                    color = Color(0xFF0E9F6E),
                                    contentDescription = "Call ${cs.customer.name}",
                                    size = 44.dp,
                                    cornerRadius = 14.dp,
                                    iconSize = 20.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDetailScreen(
    customerId: Long,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onSampleClick: (Long) -> Unit,
    onNewTest: () -> Unit
) {
    val summaries by viewModel.customerSummaries.collectAsStateWithLifecycle()
    val allSamples by viewModel.allSamples.collectAsStateWithLifecycle()
    val summary = summaries.firstOrNull { it.customer.id == customerId }
    val samples = remember(allSamples, customerId) { allSamples.filter { it.customer.id == customerId } }
    val context = LocalContext.current
    val p = LocalAssayPalette.current
    var showEdit by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }

    if (summary == null) {
        Scaffold(topBar = { TopAppBar(title = { Text("Customer") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }) }) { pad ->
            EmptyStateView("Customer not found", "It may have been deleted.", modifier = Modifier.padding(pad))
        }
        return
    }
    if (showEdit) {
        var name by remember { mutableStateOf(summary.customer.name) }
        var phone by remember { mutableStateOf(summary.customer.phone) }
        var village by remember { mutableStateOf(summary.customer.village) }
        var notes by remember { mutableStateOf(summary.customer.notes) }
        AlertDialog(
            onDismissRequest = { showEdit = false },
            title = { Text("Edit Customer") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(value = village, onValueChange = { village = it }, label = { Text("Village / City") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, shape = RoundedCornerShape(12.dp))
                }
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank(),
                    onClick = {
                        viewModel.updateCustomer(CustomerEntity(summary.customer.id, name.trim(), phone.trim(), village.trim(), notes.trim(), summary.customer.createdAt))
                        showEdit = false
                    }
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEdit = false }) { Text("Cancel") } }
        )
    }
    if (showDelete) {
        ConfirmDialog(
            "Delete ${summary.customer.name} from ChandiLab?",
            "Removes only ChandiLab's copy and ${samples.size} app sample(s). Your mobile, SIM, and Gmail contacts are never deleted or changed. You can undo immediately.",
            onConfirm = { showDelete = false; viewModel.deleteCustomer(summary.customer, onBack) },
            onDismiss = { showDelete = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(summary.customer.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
                actions = {
                    IconButton(onClick = { showEdit = true }) { Icon(Icons.Default.Edit, "Edit") }
                    IconButton(onClick = { showDelete = true }) { Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error) }
                }
            )
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                AssayCard {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CustomerAvatar(name = summary.customer.name, size = 54.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(summary.customer.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text(
                                    listOf(summary.customer.phone, summary.customer.village).filter { it.isNotBlank() }
                                        .joinToString(" • ").ifBlank { "No contact details" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "First: ${summary.firstVisitMillis?.let { Formatters.date(it) } ?: "—"} • Last: ${summary.lastVisitMillis?.let { Formatters.date(it) } ?: "—"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (summary.customer.notes.isNotBlank()) {
                            Text(summary.customer.notes, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            ClayButton(
                                onClick = onNewTest,
                                color = Color(0xFF1572F5),
                                cornerRadius = 14.dp,
                                elevation = 7.dp,
                                modifier = Modifier.weight(1f).height(46.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("New Test", fontWeight = FontWeight.Bold)
                            }
                            if (summary.customer.phone.isNotBlank()) {
                                ClayActionIconButton(
                                    onClick = { dialPhoneNumber(context, summary.customer.phone) },
                                    icon = Icons.Default.Call,
                                    color = Color(0xFF0E9F6E),
                                    contentDescription = "Call ${summary.customer.name}",
                                    size = 46.dp,
                                    cornerRadius = 14.dp,
                                    iconSize = 20.dp
                                )
                                ClayActionIconButton(
                                    onClick = {
                                        ShareHelper.shareTextToWhatsApp(
                                            context,
                                            summary.customer.phone,
                                            "Namaste ${summary.customer.name},",
                                            "Message on WhatsApp"
                                        )
                                    },
                                    icon = Icons.AutoMirrored.Filled.Chat,
                                    color = Color(0xFF16A34A),
                                    contentDescription = "Message ${summary.customer.name} on WhatsApp",
                                    size = 46.dp,
                                    cornerRadius = 14.dp,
                                    iconSize = 20.dp
                                )
                            }
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiTile("Samples", "${summary.sampleCount}", Modifier.weight(1f), subtitle = summary.mostCommonOrnament)
                    KpiTile("Avg Purity", Formatters.purity(summary.avgPurity), Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiTile("Revenue", Formatters.rupees(summary.totalRevenue), Modifier.weight(1f), valueColor = p.gold)
                    KpiTile("Dues", Formatters.rupees(summary.totalDues), Modifier.weight(1f), valueColor = if (summary.totalDues > 0) p.purityRed else p.purityGreen)
                }
            }
            item { SectionHeader("All Samples (${samples.size})") }
            items(samples, key = { it.id }) { item -> SampleListRow(item = item, onClick = { onSampleClick(item.id) }) }
        }
    }
}
