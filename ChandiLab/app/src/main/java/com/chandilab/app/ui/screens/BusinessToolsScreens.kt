package com.chandilab.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chandilab.app.data.db.DaybookEntity
import com.chandilab.app.data.db.ExpenseEntity
import com.chandilab.app.domain.AgeingBucket
import com.chandilab.app.domain.Calculations
import com.chandilab.app.domain.ExpenseCategories
import com.chandilab.app.domain.Formatters
import com.chandilab.app.domain.PeriodType
import com.chandilab.app.domain.PurityBand
import com.chandilab.app.ui.components.AssayCard
import com.chandilab.app.ui.components.ClayActionIconButton
import com.chandilab.app.ui.components.ClayButton
import com.chandilab.app.ui.components.ClayHeroBox
import com.chandilab.app.ui.components.ClayIconBox
import com.chandilab.app.ui.components.ConfirmDialog
import com.chandilab.app.ui.components.CustomerAvatar
import com.chandilab.app.ui.components.DailyBarChart
import com.chandilab.app.ui.components.DateRangePickerModal
import com.chandilab.app.ui.components.DonutChart
import com.chandilab.app.ui.components.DonutSlice
import com.chandilab.app.ui.components.DualSeriesLineChart
import com.chandilab.app.ui.components.EmptyStateView
import com.chandilab.app.ui.components.KpiTile
import com.chandilab.app.ui.components.OrnamentHorizontalBars
import com.chandilab.app.ui.components.ProgressRing
import com.chandilab.app.ui.components.SectionHeader
import com.chandilab.app.ui.components.SingleDatePickerModal
import com.chandilab.app.ui.components.SwipeActionRow
import com.chandilab.app.ui.components.WeekdayHourHeatmap
import com.chandilab.app.ui.components.clayDarken
import com.chandilab.app.ui.components.clayLighten
import com.chandilab.app.ui.components.claySurface
import com.chandilab.app.ui.components.dialPhoneNumber
import com.chandilab.app.ui.theme.LocalAssayPalette
import com.chandilab.app.ui.viewmodel.MainViewModel
import com.chandilab.app.util.ShareHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val period by viewModel.businessPeriod.collectAsStateWithLifecycle()
    val allSamples by viewModel.allSamples.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val range by viewModel.activeDateRange.collectAsStateWithLifecycle()
    val summaries by viewModel.customerSummaries.collectAsStateWithLifecycle()
    val p = LocalAssayPalette.current

    var subTab by rememberSaveable { mutableIntStateOf(0) }
    var showCustomRange by remember { mutableStateOf(false) }

    if (showCustomRange) {
        DateRangePickerModal(
            onRangeSelected = { s, e -> viewModel.setBusinessPeriod(PeriodType.CUSTOM, s, e) },
            onDismiss = { showCustomRange = false }
        )
    }

    val (curr, prev) = remember(range, allSamples, expenses, settings.silverRatePerGram) {
        viewModel.computePeriodStatsFor(range)
    }
    val monthStats = remember(allSamples, expenses, settings.silverRatePerGram) {
        viewModel.computePeriodStatsFor(Formatters.periodRange(PeriodType.THIS_MONTH)).first
    }
    val insight = if (prev != null) Calculations.buildPlainLanguageInsight(range.label, curr, prev)
    else "${range.label}: ${curr.sampleCount} samples, ${Formatters.rupees(curr.retainedSilverValue)} retained silver, ${Formatters.rupees(curr.duesOutstanding)} pending."

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Business Analytics", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background)) {
            TabRow(selectedTabIndex = subTab) {
                Tab(selected = subTab == 0, onClick = { subTab = 0 }, text = { Text("Overview") })
                Tab(selected = subTab == 1, onClick = { subTab = 1 }, text = { Text("Trends & Charts") })
            }
            if (subTab == 0) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(PeriodType.entries) { pt ->
                        FilterChip(
                            selected = period == pt,
                            onClick = {
                                if (pt == PeriodType.CUSTOM) showCustomRange = true
                                else viewModel.setBusinessPeriod(pt)
                            },
                            label = { Text(pt.label) }
                        )
                    }
                }
                LazyColumn(contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 32.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .claySurface(
                                    cornerRadius = 18.dp,
                                    topColor = p.cardTop,
                                    bottomColor = p.cardBottom,
                                    highlightColor = p.cardHighlight,
                                    bevelBottomColor = p.cardBevelBottom,
                                    elevation = 8.dp,
                                    shadowAmbient = p.shadowAmbient,
                                    shadowSpot = p.shadowSpot
                                )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ClayIconBox(
                                    icon = Icons.Default.TrendingUp,
                                    color = Color(0xFF1572F5),
                                    size = 38.dp,
                                    cornerRadius = 12.dp,
                                    iconSize = 20.dp,
                                    elevation = 6.dp
                                )
                                Text(insight, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                    item {
                        AssayCard {
                            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                                ProgressRing(
                                    monthStats.sampleCount.toFloat() / settings.monthlySampleTarget.coerceAtLeast(1),
                                    "Monthly Samples",
                                    "${monthStats.sampleCount} / ${settings.monthlySampleTarget}",
                                    "This Month",
                                    MaterialTheme.colorScheme.primary
                                )
                                ProgressRing(
                                    (monthStats.totalRevenue / settings.monthlyRevenueTarget.coerceAtLeast(1.0)).toFloat(),
                                    "Monthly Revenue",
                                    Formatters.rupees(monthStats.totalRevenue),
                                    "Goal ${Formatters.rupees(settings.monthlyRevenueTarget)}",
                                    p.gold
                                )
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiTile("Samples", "${curr.sampleCount}", Modifier.weight(1f), growth = prev?.let { Calculations.growthPercent(curr.sampleCount.toDouble(), it.sampleCount.toDouble()) }, icon = Icons.Default.Science)
                            KpiTile("Pieces", "${curr.totalPieces}", Modifier.weight(1f), growth = prev?.let { Calculations.growthPercent(curr.totalPieces.toDouble(), it.totalPieces.toDouble()) }, icon = Icons.Default.Inventory2)
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiTile("Gross Weight", Formatters.grams(curr.grossWeightG), Modifier.weight(1f), icon = Icons.Default.Scale)
                            KpiTile("Fine Silver", if (curr.fineSilverG >= 1000.0) Formatters.kg(curr.fineSilverG) else Formatters.grams(curr.fineSilverG), Modifier.weight(1f), icon = Icons.Default.Verified)
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiTile("Retained Silver", Formatters.rupees(curr.retainedSilverValue), Modifier.weight(1f), valueColor = p.gold, subtitle = Formatters.grams(curr.retainedSilverG))
                            KpiTile("Total Revenue", Formatters.rupees(curr.totalRevenue), Modifier.weight(1f), valueColor = p.gold, growth = prev?.let { Calculations.growthPercent(curr.totalRevenue, it.totalRevenue) }, icon = Icons.Default.CurrencyRupee)
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiTile("Expenses", Formatters.rupees(curr.expenses), Modifier.weight(1f), valueColor = p.purityRed, icon = Icons.Default.ReceiptLong)
                            KpiTile("Net Profit", Formatters.rupees(curr.netProfit), Modifier.weight(1f), valueColor = if (curr.netProfit >= 0) p.purityGreen else p.purityRed, growth = prev?.let { Calculations.growthPercent(curr.netProfit, it.netProfit) }, icon = Icons.Default.TrendingUp)
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiTile("Weighted Touch", Formatters.purity(curr.weightedAvgPurity), Modifier.weight(1f), subtitle = "Simple ${Formatters.purity(curr.simpleAvgPurity)}")
                            KpiTile("Dues Pending", Formatters.rupees(curr.duesOutstanding), Modifier.weight(1f), valueColor = p.purityAmber, icon = Icons.Default.AccountBalanceWallet)
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiTile("Customers", "${curr.customersServed}", Modifier.weight(1f), subtitle = "${curr.newCustomers} new • ${curr.returningCustomers} repeat", icon = Icons.Default.Groups)
                            KpiTile("Repeat Rate", "${String.format("%.1f", curr.repeatCustomerRate)}%", Modifier.weight(1f), subtitle = "${String.format("%.1f", curr.avgSamplesPerCustomer)} samp/cust", icon = Icons.Default.Repeat)
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiTile("Extra Fees", Formatters.rupees(curr.feesBilled), Modifier.weight(1f), valueColor = p.gold)
                            KpiTile("Fees Collected", Formatters.rupees(curr.feesCollected), Modifier.weight(1f), valueColor = p.purityGreen, icon = Icons.Default.Payments)
                        }
                    }
                }
            } else {
                val daily30 = remember(allSamples, expenses) { viewModel.computeLast30DayBuckets() }
                val monthly12 = remember(allSamples, expenses) { viewModel.computeLast12MonthBuckets() }
                val ornamentStats = remember(allSamples) { viewModel.computeOrnamentStats(allSamples) }
                val heatmap = remember(allSamples) { viewModel.computeHeatmap(allSamples) }
                val puritySlices = remember(allSamples, p) {
                    val counts = PurityBand.entries.associateWith { b -> allSamples.count { it.purityBand == b } }
                    listOf(
                        DonutSlice("≥99.9%", (counts[PurityBand.FINE] ?: 0).toDouble(), p.chartColors[1], "${counts[PurityBand.FINE] ?: 0}"),
                        DonutSlice("92.5–99.8", (counts[PurityBand.STERLING] ?: 0).toDouble(), p.purityGreen, "${counts[PurityBand.STERLING] ?: 0}"),
                        DonutSlice("80–92.49", (counts[PurityBand.HIGH] ?: 0).toDouble(), p.purityAmber, "${counts[PurityBand.HIGH] ?: 0}"),
                        DonutSlice("60–79.99", (counts[PurityBand.MEDIUM] ?: 0).toDouble(), p.chartColors[3], "${counts[PurityBand.MEDIUM] ?: 0}"),
                        DonutSlice("<60%", (counts[PurityBand.LOW] ?: 0).toDouble(), p.purityRed, "${counts[PurityBand.LOW] ?: 0}")
                    )
                }
                val topBySamples = remember(summaries) { summaries.filter { it.sampleCount > 0 }.sortedByDescending { it.sampleCount }.take(10) }
                val topByRevenue = remember(summaries) { summaries.filter { it.totalRevenue > 0 }.sortedByDescending { it.totalRevenue }.take(10) }

                LazyColumn(contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 32.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item { AssayCard { Column(Modifier.padding(14.dp)) { SectionHeader("Last 30 Days — Samples / Day"); DailyBarChart(daily30) } } }
                    item { AssayCard { Column(Modifier.padding(14.dp)) { SectionHeader("Last 12 Months — Samples & Revenue"); DualSeriesLineChart(monthly12) } } }
                    item { AssayCard { Column(Modifier.padding(14.dp)) { SectionHeader("Touch Distribution"); DonutChart(puritySlices, "Total", "${allSamples.size}") } } }
                    item { AssayCard { Column(Modifier.padding(14.dp)) { SectionHeader("Ornament Mix & Avg Touch"); OrnamentHorizontalBars(ornamentStats) } } }
                    item { AssayCard { Column(Modifier.padding(14.dp)) { SectionHeader("Busiest Days & Peak Hours"); WeekdayHourHeatmap(heatmap) } } }
                    item {
                        AssayCard {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SectionHeader("Top Customers (by Samples)")
                                if (topBySamples.isEmpty()) Text("No data yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                topBySamples.forEachIndexed { i, cs ->
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${i + 1}. ${cs.customer.name}", style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                        Text("${cs.sampleCount} samples", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        AssayCard {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SectionHeader("Top Customers (by Revenue)")
                                if (topByRevenue.isEmpty()) Text("No data yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                topByRevenue.forEachIndexed { i, cs ->
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${i + 1}. ${cs.customer.name}", style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                        Text(Formatters.rupees(cs.totalRevenue), fontWeight = FontWeight.Bold, color = p.gold, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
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
fun RegisterSummaryScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onDrillDownDateRange: (Long, Long) -> Unit
) {
    val period by viewModel.businessPeriod.collectAsStateWithLifecycle()
    val allSamples by viewModel.allSamples.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val range by viewModel.activeDateRange.collectAsStateWithLifecycle()
    var byMonth by remember { mutableStateOf(false) }
    var showCustomRange by remember { mutableStateOf(false) }
    val rows = remember(range, byMonth, allSamples, expenses) { viewModel.computeRegisterRows(range, byMonth) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val p = LocalAssayPalette.current

    if (showCustomRange) {
        DateRangePickerModal(
            onRangeSelected = { s, e -> viewModel.setBusinessPeriod(PeriodType.CUSTOM, s, e) },
            onDismiss = { showCustomRange = false }
        )
    }

    val csvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) scope.launch {
            context.contentResolver.openOutputStream(uri)?.use { it.write(viewModel.container.csvExporter.registerToCsv(rows).toByteArray()) }
            viewModel.emitToast("Register CSV exported")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Register Summary", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
                actions = {
                    IconButton(onClick = { csvLauncher.launch("register_${range.label}.csv") }) { Icon(Icons.Default.FileDownload, "CSV") }
                    IconButton(onClick = {
                        scope.launch {
                            val stats = viewModel.computePeriodStatsFor(range).first
                            val pSamples = allSamples.filter { it.sample.createdAt in range.startMillis..range.endMillis }
                            val pExp = expenses.filter { it.dateMillis in range.startMillis..range.endMillis }
                            val topC = pSamples.groupBy { it.customer.name }.map { (n, l) -> n to l.sumOf { it.sampleRevenue } }.sortedByDescending { it.second }
                            val pCounts = PurityBand.entries.associateWith { b -> pSamples.count { it.purityBand == b } }
                            val pdf = viewModel.container.pdfGenerator.generateBusinessSummary(range.label, settings, stats, rows, topC, viewModel.computeOrnamentStats(pSamples), pCounts, pExp)
                            ShareHelper.shareFile(context, pdf, "application/pdf", "Share Business Summary")
                        }
                    }) { Icon(Icons.Default.PictureAsPdf, "PDF") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background)) {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PeriodType.entries) { pt ->
                    FilterChip(
                        selected = period == pt,
                        onClick = {
                            if (pt == PeriodType.CUSTOM) showCustomRange = true
                            else viewModel.setBusinessPeriod(pt)
                        },
                        label = { Text(pt.label) }
                    )
                }
            }
            LazyColumn(contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 32.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !byMonth, onClick = { byMonth = false }, label = { Text("Day-wise") })
                        FilterChip(selected = byMonth, onClick = { byMonth = true }, label = { Text("Month-wise") })
                    }
                }
                item {
                    ClayHeroBox(
                        topColor = p.heroStart,
                        midColor = p.heroMid,
                        bottomColor = p.heroEnd,
                        cornerRadius = 18.dp,
                        elevation = 10.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("TOTALS (${rows.sumOf { it.sampleCount }} samples)", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                                Text("Gross ${Formatters.grams(rows.sumOf { it.grossWeightG })} · Fine ${Formatters.grams(rows.sumOf { it.fineSilverG })}", style = MaterialTheme.typography.labelSmall, color = p.heroMuted)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Net ${Formatters.rupees(rows.sumOf { it.net })}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = p.heroGold)
                                Text("Dues ${Formatters.rupees(rows.sumOf { it.dues })}", style = MaterialTheme.typography.labelSmall, color = p.heroNegative)
                            }
                        }
                    }
                }
                if (rows.isEmpty()) item { EmptyStateView("No register entries", "No samples or expenses in this range.") }
                else items(rows, key = { it.key }) { row ->
                    AssayCard(onClick = { onDrillDownDateRange(row.startMillis, row.endMillis) }) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(row.label, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("${row.sampleCount} samples", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                            Text("Gross ${Formatters.grams(row.grossWeightG)} • Fine ${Formatters.grams(row.fineSilverG)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Fees ${Formatters.rupees(row.feesCollected)} + Ret ${Formatters.rupees(row.retainedSilverValue)}", style = MaterialTheme.typography.labelSmall)
                                Text("Exp ${Formatters.rupees(row.expenses)} • Net ${Formatters.rupees(row.net)}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = p.gold)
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
fun DuesScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val groups by viewModel.dueGroups.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val p = LocalAssayPalette.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pending Dues", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp, 10.dp, 16.dp, 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KpiTile("0–7 days", Formatters.rupees(groups.filter { it.bucket == AgeingBucket.DAYS_0_7 }.sumOf { it.totalDue }), Modifier.weight(1f), valueColor = p.purityGreen)
                    KpiTile("8–30 days", Formatters.rupees(groups.filter { it.bucket == AgeingBucket.DAYS_8_30 }.sumOf { it.totalDue }), Modifier.weight(1f), valueColor = p.purityAmber)
                    KpiTile("30+ days", Formatters.rupees(groups.filter { it.bucket == AgeingBucket.DAYS_30_PLUS }.sumOf { it.totalDue }), Modifier.weight(1f), valueColor = p.purityRed)
                }
            }
            item {
                Text(
                    "Total Outstanding: ${Formatters.rupees(groups.sumOf { it.totalDue })}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = p.gold
                )
            }
            if (groups.isEmpty()) item { EmptyStateView("All dues collected!", "Zero pending or partial payments.") }
            else items(groups, key = { it.customer.id }) { g ->
                SwipeActionRow(
                    startIcon = Icons.Default.DoneAll,
                    startLabel = "Paid",
                    startColor = Color(0xFF0E9F6E),
                    onSwipeRight = { viewModel.markSamplesPaid(g.samples.map { it.id }) },
                    endIcon = Icons.Default.Call,
                    endLabel = "Call",
                    endColor = Color(0xFF1572F5),
                    onSwipeLeft = if (g.customer.phone.isNotBlank()) {
                        { dialPhoneNumber(context, g.customer.phone) }
                    } else null
                ) {
                    AssayCard {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                CustomerAvatar(name = g.customer.name, size = 44.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(g.customer.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${g.samples.size} pending · Oldest ${g.oldestDays}d (${g.bucket.label})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(Formatters.rupees(g.totalDue), style = MaterialTheme.typography.titleLarge, color = p.purityRed, fontWeight = FontWeight.Bold)
                            }
                            Text(g.samples.joinToString(", ") { it.sample.reportNo }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                ClayButton(
                                    onClick = { viewModel.markSamplesPaid(g.samples.map { it.id }) },
                                    color = Color(0xFF0E9F6E),
                                    cornerRadius = 12.dp,
                                    elevation = 6.dp,
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                                ) {
                                    Icon(Icons.Default.DoneAll, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Mark Paid", maxLines = 1, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        ShareHelper.shareTextToWhatsApp(
                                            context,
                                            g.customer.phone,
                                            ShareHelper.buildDueReminderText(g, settings),
                                            "Send Reminder"
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Chat, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("WhatsApp", maxLines = 1)
                                }
                                if (g.customer.phone.isNotBlank()) {
                                    ClayActionIconButton(
                                        onClick = { dialPhoneNumber(context, g.customer.phone) },
                                        icon = Icons.Default.Call,
                                        color = Color(0xFF0E9F6E),
                                        contentDescription = "Call ${g.customer.name}",
                                        size = 44.dp,
                                        cornerRadius = 14.dp,
                                        iconSize = 19.dp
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensesScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val period by viewModel.businessPeriod.collectAsStateWithLifecycle()
    val allExpenses by viewModel.expenses.collectAsStateWithLifecycle()
    val range by viewModel.activeDateRange.collectAsStateWithLifecycle()
    val filtered = remember(range, allExpenses) { allExpenses.filter { it.dateMillis in range.startMillis..range.endMillis } }
    val p = LocalAssayPalette.current

    var editing by remember { mutableStateOf<ExpenseEntity?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<ExpenseEntity?>(null) }
    var showCustomRange by remember { mutableStateOf(false) }

    if (showCustomRange) {
        DateRangePickerModal(
            onRangeSelected = { s, e -> viewModel.setBusinessPeriod(PeriodType.CUSTOM, s, e) },
            onDismiss = { showCustomRange = false }
        )
    }
    if (showDialog) ExpenseFormDialog(editing, { viewModel.upsertExpense(it); showDialog = false; editing = null }, { showDialog = false; editing = null })
    deleting?.let { e -> ConfirmDialog("Delete Expense?", "${e.category} • ${Formatters.rupees(e.amount)}", onConfirm = { viewModel.deleteExpense(e); deleting = null }, onDismiss = { deleting = null }) }

    val slices = remember(filtered, p) {
        filtered.groupBy { it.category }.entries.mapIndexed { idx, (cat, list) ->
            val sum = list.sumOf { it.amount }
            DonutSlice(cat, sum, p.chartColors[idx % p.chartColors.size], Formatters.rupees(sum))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Expenses", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background)) {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PeriodType.entries) { pt ->
                    FilterChip(
                        selected = period == pt,
                        onClick = {
                            if (pt == PeriodType.CUSTOM) showCustomRange = true
                            else viewModel.setBusinessPeriod(pt)
                        },
                        label = { Text(pt.label) }
                    )
                }
            }
            LazyColumn(contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 32.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    ClayButton(
                        onClick = { editing = null; showDialog = true },
                        color = Color(0xFF1572F5),
                        cornerRadius = 14.dp,
                        elevation = 8.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Add Expense", fontWeight = FontWeight.Bold)
                    }
                }
                item { AssayCard { Column(Modifier.padding(14.dp)) { SectionHeader("${range.label} Expense Mix"); DonutChart(slices, "Total", Formatters.rupees(filtered.sumOf { it.amount })) } } }
                if (filtered.isEmpty()) item { EmptyStateView("No expenses logged", "Add shop costs to calculate true net profit.") }
                else items(filtered, key = { it.id }) { exp ->
                    AssayCard {
                        Row(Modifier.padding(12.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            ClayIconBox(
                                icon = Icons.Default.ReceiptLong,
                                color = Color(0xFFEA6B0C),
                                size = 38.dp,
                                cornerRadius = 12.dp,
                                iconSize = 19.dp,
                                elevation = 5.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(exp.category, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(Formatters.date(exp.dateMillis) + if (exp.note.isNotBlank()) " · ${exp.note}" else "", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(Formatters.rupees(exp.amount), style = MaterialTheme.typography.titleMedium, color = p.purityRed, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { editing = exp; showDialog = true }) { Icon(Icons.Default.Edit, "Edit expense") }
                            IconButton(onClick = { deleting = exp }) { Icon(Icons.Default.Delete, "Delete expense", tint = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpenseFormDialog(initial: ExpenseEntity?, onSave: (ExpenseEntity) -> Unit, onDismiss: () -> Unit) {
    var category by remember { mutableStateOf(initial?.category ?: ExpenseCategories.ALL.first()) }
    var amountStr by remember { mutableStateOf(initial?.amount?.toInt()?.toString() ?: "") }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var dateMillis by remember { mutableStateOf(initial?.dateMillis ?: System.currentTimeMillis()) }
    var catMenu by remember { mutableStateOf(false) }
    var pickDate by remember { mutableStateOf(false) }
    if (pickDate) SingleDatePickerModal(dateMillis, { dateMillis = it }, { pickDate = false })

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Expense" else "Edit Expense") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ExposedDropdownMenuBox(expanded = catMenu, onExpandedChange = { catMenu = it }) {
                    OutlinedTextField(
                        value = category, onValueChange = {}, readOnly = true, label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catMenu) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = catMenu, onDismissRequest = { catMenu = false }) {
                        ExpenseCategories.ALL.forEach { c -> DropdownMenuItem(text = { Text(c) }, onClick = { category = c; catMenu = false }) }
                    }
                }
                OutlinedTextField(value = amountStr, onValueChange = { amountStr = it }, label = { Text("Amount (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                TextButton(onClick = { pickDate = true }) { Text("Date: ${Formatters.date(dateMillis)}") }
            }
        },
        confirmButton = {
            val parsedAmount = amountStr.trim().toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
            TextButton(
                enabled = parsedAmount != null,
                onClick = { parsedAmount?.let { amt -> onSave(ExpenseEntity(initial?.id ?: 0L, category, amt, note.trim(), dateMillis)) } }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaybookScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val daybooks by viewModel.daybooks.collectAsStateWithLifecycle()
    val allSamples by viewModel.allSamples.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val p = LocalAssayPalette.current

    val todayKey = Formatters.dayKey(System.currentTimeMillis())
    val todayDb = daybooks.firstOrNull { it.dateKey == todayKey }
    val tStart = Formatters.startOfDay(System.currentTimeMillis()); val tEnd = Formatters.endOfDay(System.currentTimeMillis())
    val todayFees = allSamples.filter { it.sample.createdAt in tStart..tEnd }.sumOf { it.sample.amountPaid }
    val todayExp = expenses.filter { it.dateMillis in tStart..tEnd }.sumOf { it.amount }

    var openingStr by remember(todayDb) { mutableStateOf(todayDb?.openingCash?.toInt()?.toString() ?: "") }
    var closingStr by remember(todayDb) { mutableStateOf(todayDb?.closingCash?.toInt()?.toString() ?: "") }
    var noteStr by remember(todayDb) { mutableStateOf(todayDb?.note ?: "") }
    val opening = openingStr.toDoubleOrNull() ?: 0.0
    val expected = opening + todayFees - todayExp
    val closing = closingStr.toDoubleOrNull()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daily Daybook", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp, 10.dp, 16.dp, 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AssayCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Today's Daybook", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Surface(shape = RoundedCornerShape(8.dp), color = if (todayDb?.isClosed == true) p.purityGreenBg else p.goldBg) {
                                Text(
                                    if (todayDb?.isClosed == true) "Closed" else todayKey,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (todayDb?.isClosed == true) p.purityGreen else p.gold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CashFlowBox("Opening", Formatters.rupees(opening), p.silver, Modifier.weight(1f))
                            CashFlowBox("+ Fees", Formatters.rupees(todayFees), p.purityGreen, Modifier.weight(1f))
                            CashFlowBox("− Expense", Formatters.rupees(todayExp), p.purityRed, Modifier.weight(1f))
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = p.goldBg,
                            border = BorderStroke(1.dp, p.gold.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Expected Cash in Hand", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                Text(Formatters.rupees(expected), color = p.gold, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                        OutlinedTextField(value = openingStr, onValueChange = { openingStr = it }, label = { Text("Opening Cash (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = closingStr, onValueChange = { closingStr = it }, label = { Text("Actual Closing Cash (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                        if (closing != null) {
                            val variance = closing - expected
                            Text("Variance: ${Formatters.rupees(variance)}", color = if (variance == 0.0) p.purityGreen else p.purityAmber, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedTextField(value = noteStr, onValueChange = { noteStr = it }, label = { Text("Note") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { viewModel.upsertDaybook(DaybookEntity(todayKey, opening, closing, noteStr.trim(), false)) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(46.dp)) { Text("Save Open") }
                            ClayButton(
                                onClick = { viewModel.upsertDaybook(DaybookEntity(todayKey, opening, closing ?: expected, noteStr.trim(), true)) },
                                color = Color(0xFF1565F5),
                                cornerRadius = 14.dp,
                                elevation = 8.dp,
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) { Text("Close Day", fontWeight = FontWeight.Bold) }
                        }
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    ShareHelper.shareFile(
                                        context,
                                        viewModel.container.pdfGenerator.generateDaybookPdf(todayKey, opening, todayFees, todayExp, closing, noteStr, settings),
                                        "application/pdf",
                                        "Share Daybook PDF"
                                    )
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PictureAsPdf, null)
                            Spacer(Modifier.width(6.dp))
                            Text("Share Daybook PDF")
                        }
                    }
                }
            }
            item { SectionHeader("Past Daybooks") }
            items(daybooks.filter { it.dateKey != todayKey }, key = { it.dateKey }) { db ->
                AssayCard {
                    Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(db.dateKey, fontWeight = FontWeight.Bold)
                            Text("Open ${Formatters.rupees(db.openingCash)} • Close ${db.closingCash?.let { Formatters.rupees(it) } ?: "Open"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(shape = RoundedCornerShape(6.dp), color = if (db.isClosed) p.purityGreenBg else p.purityAmberBg) {
                            Text(
                                if (db.isClosed) "Closed" else "Open",
                                color = if (db.isClosed) p.purityGreen else p.purityAmber,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CashFlowBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    val p = LocalAssayPalette.current
    Box(
        modifier = modifier
            .claySurface(
                cornerRadius = 12.dp,
                topColor = p.wellBottom,
                bottomColor = p.wellTop,
                highlightColor = p.cardHighlight,
                bevelBottomColor = p.cardBevelBottom,
                elevation = 3.dp,
                shadowAmbient = p.shadowAmbient,
                shadowSpot = p.shadowSpot,
                rimWidth = 1.dp
            )
            .padding(horizontal = 9.dp, vertical = 9.dp)
    ) {
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Text(value, style = MaterialTheme.typography.labelLarge, color = color, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
