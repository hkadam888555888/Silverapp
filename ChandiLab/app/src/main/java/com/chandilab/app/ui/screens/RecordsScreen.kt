package com.chandilab.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chandilab.app.domain.Formatters
import com.chandilab.app.domain.OrnamentTypes
import com.chandilab.app.domain.PaymentStatus
import com.chandilab.app.domain.PurityBand
import com.chandilab.app.domain.SortOption
import com.chandilab.app.ui.components.ConfirmDialog
import com.chandilab.app.ui.components.DateRangePickerModal
import com.chandilab.app.ui.components.EmptyStateView
import com.chandilab.app.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecordsScreen(viewModel: MainViewModel, onSampleClick: (Long) -> Unit) {
    val samples by viewModel.filteredSamples.collectAsStateWithLifecycle()
    val filter by viewModel.recordsFilter.collectAsStateWithLifecycle()
    val savedViews by viewModel.savedViews.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showFilterSheet by remember { mutableStateOf(false) }
    var showDateRange by remember { mutableStateOf(false) }
    var showSaveViewDialog by remember { mutableStateOf(false) }
    var viewName by remember { mutableStateOf("") }
    var confirmBulkDelete by remember { mutableStateOf(false) }
    val selectedIds = remember { mutableStateListOf<Long>() }

    val csvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            scope.launch {
                val target = if (selectedIds.isEmpty()) samples else samples.filter { it.id in selectedIds }
                val csv = viewModel.container.csvExporter.samplesToCsv(target)
                context.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray(Charsets.UTF_8)) }
                viewModel.emitToast("Exported ${target.size} rows to CSV")
                selectedIds.clear()
            }
        }
    }

    if (showDateRange) DateRangePickerModal({ s, e -> viewModel.updateFilter { it.copy(dateStartMillis = s, dateEndMillis = e) } }, { showDateRange = false })
    if (showSaveViewDialog) {
        AlertDialog(
            onDismissRequest = { showSaveViewDialog = false },
            title = { Text("Save Filter View") },
            text = { OutlinedTextField(value = viewName, onValueChange = { viewName = it }, label = { Text("View Name") }, singleLine = true) },
            confirmButton = { TextButton(onClick = { viewModel.saveCurrentFilterView(viewName); viewName = ""; showSaveViewDialog = false }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { showSaveViewDialog = false }) { Text("Cancel") } }
        )
    }
    if (confirmBulkDelete) {
        ConfirmDialog("Delete ${selectedIds.size} Sample(s)?", "You can undo immediately after deleting.", onConfirm = { viewModel.deleteSamples(selectedIds.toList()); selectedIds.clear(); confirmBulkDelete = false }, onDismiss = { confirmBulkDelete = false })
    }
    if (showFilterSheet) {
        ModalBottomSheet(onDismissRequest = { showFilterSheet = false }) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Filter & Sort", style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = { viewModel.resetFilter() }) { Text("Clear All") }
                }
                Text("Sort By", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SortOption.entries.forEach { s -> FilterChip(selected = filter.sort == s, onClick = { viewModel.updateFilter { it.copy(sort = s) } }, label = { Text(s.label) }) }
                }
                Text("Payment Status", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaymentStatus.entries.forEach { ps -> FilterChip(selected = filter.paymentStatus == ps, onClick = { viewModel.updateFilter { it.copy(paymentStatus = if (it.paymentStatus == ps) null else ps) } }, label = { Text(ps.label) }) }
                }
                Text("Purity Band", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PurityBand.entries.forEach { pb -> FilterChip(selected = filter.purityBand == pb, onClick = { viewModel.updateFilter { it.copy(purityBand = if (it.purityBand == pb) null else pb) } }, label = { Text(pb.label) }) }
                }
                Text("Ornament Type", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OrnamentTypes.PRESETS.filter { it != "Other" }.forEach { orn -> FilterChip(selected = filter.ornamentType == orn, onClick = { viewModel.updateFilter { it.copy(ornamentType = if (it.ornamentType == orn) null else orn) } }, label = { Text(orn) }) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { showFilterSheet = false; showDateRange = true }) {
                        Text(if (filter.dateStartMillis != null && filter.dateEndMillis != null) "${Formatters.dateShort(filter.dateStartMillis!!)} – ${Formatters.dateShort(filter.dateEndMillis!!)}" else "Pick Date Range")
                    }
                    Spacer(Modifier.weight(1f))
                    Button(onClick = { showFilterSheet = false }) { Text("Done") }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (selectedIds.isNotEmpty()) {
            Surface(color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { selectedIds.clear() }) { Icon(Icons.Default.Close, null) }
                    Text("${selectedIds.size} selected", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    IconButton(onClick = { viewModel.markSamplesPaid(selectedIds.toList()); selectedIds.clear() }) { Icon(Icons.Default.DoneAll, "Mark Paid") }
                    IconButton(onClick = { csvLauncher.launch("chandilab_selected.csv") }) { Icon(Icons.Default.FileDownload, "Export CSV") }
                    IconButton(onClick = { confirmBulkDelete = true }) { Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error) }
                }
            }
        } else {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Register (${samples.size})", style = MaterialTheme.typography.headlineMedium)
                    Row {
                        IconButton(onClick = { showSaveViewDialog = true }) { Icon(Icons.Default.BookmarkAdd, "Save View") }
                        IconButton(onClick = { showFilterSheet = true }) { Icon(Icons.Default.FilterList, "Filters") }
                    }
                }
                OutlinedTextField(
                    value = filter.query, onValueChange = { q -> viewModel.updateFilter { it.copy(query = q) } },
                    placeholder = { Text("Search name, phone, village, report #...") }, leadingIcon = { Icon(Icons.Default.Search, null) },
                    trailingIcon = if (filter.query.isNotEmpty()) { { IconButton(onClick = { viewModel.updateFilter { it.copy(query = "") } }) { Icon(Icons.Default.Close, null) } } } else null,
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                if (savedViews.isNotEmpty() || filter.activeFilterCount > 0) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (filter.activeFilterCount > 0) item { FilterChip(selected = true, onClick = { viewModel.resetFilter() }, label = { Text("Clear (${filter.activeFilterCount})") }) }
                        items(savedViews, key = { it.id }) { sv -> FilterChip(selected = false, onClick = { viewModel.applySavedView(sv) }, label = { Text(sv.name) }) }
                    }
                }
            }
        }
        if (samples.isEmpty()) EmptyStateView("No matching records", "Try clearing your search or filters.")
        else LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(samples, key = { it.id }) { item ->
                val isSel = item.id in selectedIds
                SampleListRow(
                    item = item, isSelected = isSel,
                    onClick = { if (selectedIds.isNotEmpty()) { if (isSel) selectedIds.remove(item.id) else selectedIds.add(item.id) } else onSampleClick(item.id) },
                    onLongClick = { if (!isSel) selectedIds.add(item.id) }
                )
            }
        }
    }
}
