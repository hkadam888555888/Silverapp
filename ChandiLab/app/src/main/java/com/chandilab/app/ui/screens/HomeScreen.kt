package com.chandilab.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.chandilab.app.domain.Formatters
import com.chandilab.app.domain.PeriodType
import com.chandilab.app.domain.SampleItem
import com.chandilab.app.ui.components.AssayCard
import com.chandilab.app.ui.components.EmptyStateView
import com.chandilab.app.ui.components.PaymentBadge
import com.chandilab.app.ui.components.PurityBadge
import com.chandilab.app.ui.components.SectionHeader
import com.chandilab.app.ui.components.SparklineChart
import com.chandilab.app.ui.theme.LocalAssayPalette
import com.chandilab.app.ui.viewmodel.MainViewModel
import java.io.File

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNewTest: () -> Unit,
    onSampleClick: (Long) -> Unit,
    onOpenDues: () -> Unit,
    onOpenRecords: () -> Unit
) {
    val allSamples by viewModel.allSamples.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val dueGroups by viewModel.dueGroups.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()

    var selectedQuickPeriod by remember { mutableStateOf(PeriodType.TODAY) }
    val p = LocalAssayPalette.current

    val range = remember(selectedQuickPeriod, allSamples.size) { Formatters.periodRange(selectedQuickPeriod) }
    val stats = remember(selectedQuickPeriod, allSamples, expenses, settings.silverRatePerGram) {
        viewModel.computePeriodStatsFor(range).first
    }
    val sparkline = remember(allSamples) { viewModel.computeLast14DaysSparkline() }
    val totalPending = remember(dueGroups) { dueGroups.sumOf { it.totalDue } }
    val recent10 = remember(allSamples) { allSamples.take(10) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(Formatters.greetingForHour(), style = MaterialTheme.typography.labelLarge, color = p.silver)
                    Text(settings.labName, style = MaterialTheme.typography.headlineMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                    Text(Formatters.date(System.currentTimeMillis()), style = MaterialTheme.typography.labelMedium, color = p.silver, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(PeriodType.TODAY, PeriodType.THIS_MONTH, PeriodType.ALL_TIME).forEach { pt ->
                    FilterChip(selected = selectedQuickPeriod == pt, onClick = { selectedQuickPeriod = pt }, label = { Text(pt.label) })
                }
            }
        }
        item {
            Box(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF1A2D63), Color(0xFF151C28))))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(selectedQuickPeriod.label.uppercase(), style = MaterialTheme.typography.labelMedium, color = Color(0xFF93C5FD), fontWeight = FontWeight.Bold)
                        Text("Silver ₹${String.format("%.2f", settings.silverRatePerGram)}/g", style = MaterialTheme.typography.labelSmall, color = Color(0xFFE5B342))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        HeroMetric("Samples Tested", "${stats.sampleCount}", Color.White)
                        HeroMetric("Fees Collected", Formatters.rupees(stats.feesCollected), Color(0xFFE5B342))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        HeroMetric("Fine Silver", if (stats.fineSilverG >= 1000.0) Formatters.kg(stats.fineSilverG) else Formatters.grams(stats.fineSilverG), Color(0xFFCBD5E1))
                        HeroMetric("Net Profit", Formatters.rupees(stats.netProfit), if (stats.netProfit >= 0) Color(0xFF4ADE80) else Color(0xFFF87171))
                    }
                }
            }
        }
        item {
            Button(
                onClick = onNewTest, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text("New Silver Test", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
        if (totalPending > 0.0) {
            item {
                Surface(shape = RoundedCornerShape(12.dp), color = p.purityAmberBg, modifier = Modifier.fillMaxWidth().clickable { onOpenDues() }) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WarningAmber, null, tint = p.purityAmber)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Pending Dues: ${Formatters.rupees(totalPending)}", style = MaterialTheme.typography.titleMedium, color = p.purityAmber, fontWeight = FontWeight.Bold)
                            Text("${dueGroups.size} customer(s) awaiting payment • Tap to collect", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = p.purityAmber)
                    }
                }
            }
        }
        item {
            AssayCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("14-Day Activity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("${sparkline.sum()} samples", style = MaterialTheme.typography.labelLarge, color = p.gold)
                    }
                    Spacer(Modifier.height(8.dp))
                    SparklineChart(values = sparkline)
                }
            }
        }
        item { SectionHeader("Recent Tests", "See All", onOpenRecords) }
        if (recent10.isEmpty()) {
            item { EmptyStateView("No tests recorded yet", "Tap New Silver Test to log your first sample.", Icons.Default.Science) }
        } else {
            items(recent10, key = { it.id }) { item ->
                SampleListRow(item = item, onClick = { onSampleClick(item.id) })
            }
        }
    }
}

@Composable
private fun HeroMetric(label: String, value: String, valueColor: Color) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.headlineMedium, color = valueColor, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SampleListRow(
    item: SampleItem,
    isSelected: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    val p = LocalAssayPalette.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else p.cardBorder)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            val cover = item.coverImage?.filePath
            if (cover != null && File(cover).exists()) {
                AsyncImage(model = File(cover), contentDescription = item.sample.ornamentType, contentScale = ContentScale.Crop, modifier = Modifier.size(50.dp).clip(RoundedCornerShape(10.dp)))
            } else {
                Box(modifier = Modifier.size(50.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Science, null, tint = p.silver, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(item.customer.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    PurityBadge(item.sample.purityPercent)
                }
                Spacer(Modifier.height(2.dp))
                Text("${item.sample.ornamentType} • ${Formatters.grams(item.sample.fineSilverG)} fine • ${item.sample.reportNo}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(5.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(Formatters.rupees(item.sample.testingFee), style = MaterialTheme.typography.labelLarge, color = p.gold, fontWeight = FontWeight.Bold)
                        PaymentBadge(item.paymentStatus, item.amountDue)
                    }
                    Text(Formatters.date(item.sample.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
