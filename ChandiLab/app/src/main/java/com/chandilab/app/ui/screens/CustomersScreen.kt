package com.chandilab.app.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chandilab.app.data.db.CustomerEntity
import com.chandilab.app.domain.Formatters
import com.chandilab.app.ui.components.AssayCard
import com.chandilab.app.ui.components.ConfirmDialog
import com.chandilab.app.ui.components.EmptyStateView
import com.chandilab.app.ui.components.KpiTile
import com.chandilab.app.ui.components.SectionHeader
import com.chandilab.app.ui.theme.LocalAssayPalette
import com.chandilab.app.ui.viewmodel.MainViewModel

@Composable
fun CustomersScreen(viewModel: MainViewModel, onCustomerClick: (Long) -> Unit) {
    val summaries by viewModel.customerSummaries.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    val p = LocalAssayPalette.current
    val filtered = remember(summaries, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) summaries else summaries.filter { it.customer.name.lowercase().contains(q) || it.customer.phone.lowercase().contains(q) || it.customer.village.lowercase().contains(q) }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.padding(16.dp, 12.dp, 16.dp, 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Customers (${filtered.size})", style = MaterialTheme.typography.headlineMedium)
            OutlinedTextField(
                value = query, onValueChange = { query = it }, placeholder = { Text("Search name, phone, village...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = if (query.isNotEmpty()) { { IconButton(onClick = { query = "" }) { Icon(Icons.Default.Close, null) } } } else null,
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
        }
        if (filtered.isEmpty()) EmptyStateView("No customers found", "Customers are added automatically when saving a test.", Icons.Default.People)
        else LazyColumn(contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 32.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered, key = { it.customer.id }) { cs ->
                AssayCard(onClick = { onCustomerClick(cs.customer.id) }) {
                    Row(modifier = Modifier.padding(14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cs.customer.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(listOf(cs.customer.phone, cs.customer.village).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { "No contact details" }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(4.dp))
                            Text("${cs.sampleCount} samples • ${Formatters.grams(cs.totalFineSilverG)} fine", style = MaterialTheme.typography.labelSmall, color = p.silver)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(Formatters.rupees(cs.totalRevenue), style = MaterialTheme.typography.titleMedium, color = p.gold, fontWeight = FontWeight.Bold)
                            if (cs.totalDues > 0.0) Text("Due ${Formatters.rupees(cs.totalDues)}", style = MaterialTheme.typography.labelSmall, color = p.purityRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDetailScreen(customerId: Long, viewModel: MainViewModel, onBack: () -> Unit, onSampleClick: (Long) -> Unit) {
    val summaries by viewModel.customerSummaries.collectAsStateWithLifecycle()
    val allSamples by viewModel.allSamples.collectAsStateWithLifecycle()
    val summary = summaries.firstOrNull { it.customer.id == customerId }
    val samples = remember(allSamples, customerId) { allSamples.filter { it.customer.id == customerId } }
    val p = LocalAssayPalette.current
    var showEdit by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }

    if (summary == null) {
        Scaffold(topBar = { TopAppBar(title = { Text("Customer") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }) }) { pad ->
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
            onDismissRequest = { showEdit = false }, title = { Text("Edit Customer") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
                    OutlinedTextField(value = village, onValueChange = { village = it }, label = { Text("Village / City") }, singleLine = true)
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") })
                }
            },
            confirmButton = { TextButton(enabled = name.isNotBlank(), onClick = { viewModel.updateCustomer(CustomerEntity(summary.customer.id, name.trim(), phone.trim(), village.trim(), notes.trim(), summary.customer.createdAt)); showEdit = false }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { showEdit = false }) { Text("Cancel") } }
        )
    }
    if (showDelete) ConfirmDialog("Delete ${summary.customer.name}?", "This also deletes ${samples.size} associated sample(s). You can undo immediately.", onConfirm = { showDelete = false; viewModel.deleteCustomer(summary.customer, onBack) }, onDismiss = { showDelete = false })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(summary.customer.name) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = {
                    IconButton(onClick = { showEdit = true }) { Icon(Icons.Default.Edit, "Edit") }
                    IconButton(onClick = { showDelete = true }) { Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error) }
                }
            )
        }
    ) { pad ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(pad), contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 32.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                AssayCard {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(listOf(summary.customer.phone, summary.customer.village).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { "No contact details" }, style = MaterialTheme.typography.bodyLarge)
                        Text("First visit: ${summary.firstVisitMillis?.let { Formatters.date(it) } ?: "—"}  •  Last: ${summary.lastVisitMillis?.let { Formatters.date(it) } ?: "—"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (summary.customer.notes.isNotBlank()) Text(summary.customer.notes, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            item { Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { KpiTile("Samples", "${summary.sampleCount}", Modifier.weight(1f), subtitle = summary.mostCommonOrnament); KpiTile("Avg Purity", Formatters.purity(summary.avgPurity), Modifier.weight(1f)) } }
            item { Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { KpiTile("Revenue", Formatters.rupees(summary.totalRevenue), Modifier.weight(1f), valueColor = p.gold); KpiTile("Dues", Formatters.rupees(summary.totalDues), Modifier.weight(1f), valueColor = if (summary.totalDues > 0) p.purityRed else p.purityGreen) } }
            item { SectionHeader("All Samples (${samples.size})") }
            items(samples, key = { it.id }) { item -> SampleListRow(item = item, onClick = { onSampleClick(item.id) }) }
        }
    }
}
