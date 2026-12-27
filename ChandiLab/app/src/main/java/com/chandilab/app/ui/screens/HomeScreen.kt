package com.chandilab.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.chandilab.app.domain.Formatters
import com.chandilab.app.domain.PeriodType
import com.chandilab.app.domain.SampleItem
import com.chandilab.app.ui.components.AssayCard
import com.chandilab.app.ui.components.CustomerAvatar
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
    onOpenRecords: () -> Unit,
    onOpenAnalytics: () -> Unit
) {
    val allSamples by viewModel.allSamples.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val dueGroups by viewModel.dueGroups.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current

    var selectedQuickPeriod by remember { mutableStateOf(PeriodType.TODAY) }
    val p = LocalAssayPalette.current

    val range = remember(selectedQuickPeriod, allSamples.size) { Formatters.periodRange(selectedQuickPeriod) }
    val stats = remember(selectedQuickPeriod, allSamples, expenses, settings.silverRatePerGram) {
        viewModel.computePeriodStatsFor(range).first
    }
    val sparkline = remember(allSamples) { viewModel.computeLast14DaysSparkline() }
    val totalPending = remember(dueGroups) { dueGroups.sumOf { it.totalDue } }
    val recent8 = remember(allSamples) { allSamples.take(8) }

    val retainedShare = remember(stats.retainedSilverValue, stats.totalRevenue) {
        if (stats.totalRevenue > 0.0) (stats.retainedSilverValue / stats.totalRevenue).toFloat().coerceIn(0f, 1f) else 0f
    }
    val animatedRetained by animateFloatAsState(
        targetValue = retainedShare,
        animationSpec = tween(550),
        label = "retained_share"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(p.heroStart, p.heroEnd)))
                            .border(1.dp, p.heroBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Ag",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFE8B949),
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            Formatters.greetingForHour(),
                            style = MaterialTheme.typography.labelMedium,
                            color = p.silver
                        )
                        Text(
                            settings.labName,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = p.goldBg,
                        border = BorderStroke(1.dp, p.gold.copy(alpha = 0.35f))
                    ) {
                        Text(
                            "₹${String.format("%.2f", settings.silverRatePerGram)}/g",
                            style = MaterialTheme.typography.labelSmall,
                            color = p.gold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        Formatters.date(System.currentTimeMillis()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(PeriodType.TODAY, PeriodType.THIS_MONTH, PeriodType.ALL_TIME).forEach { pt ->
                    FilterChip(
                        selected = selectedQuickPeriod == pt,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedQuickPeriod = pt
                        },
                        label = { Text(pt.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, p.heroBorder),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(p.heroStart, p.heroEnd)))
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF4ADE80))
                                )
                                Text(
                                    "${selectedQuickPeriod.label.uppercase()} SUMMARY",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFB8D0FF),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                "Avg ${Formatters.purity(stats.weightedAvgPurity)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFE8B949),
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth()) {
                            HeroMetric(
                                label = "Samples Tested",
                                value = "${stats.sampleCount}",
                                valueColor = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            HeroMetric(
                                label = "Retained Silver",
                                value = Formatters.rupees(stats.retainedSilverValue),
                                valueColor = Color(0xFFE8B949),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            HeroMetric(
                                label = "Fine Silver",
                                value = if (stats.fineSilverG >= 1000.0) Formatters.kg(stats.fineSilverG) else Formatters.grams(stats.fineSilverG),
                                valueColor = Color(0xFFE2E8F0),
                                modifier = Modifier.weight(1f)
                            )
                            HeroMetric(
                                label = "Net Profit",
                                value = Formatters.rupees(stats.netProfit),
                                valueColor = if (stats.netProfit >= 0) Color(0xFF4ADE80) else Color(0xFFF87171),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "Lab Kept Silver: ${Formatters.grams(stats.retainedSilverG)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFCBD5E1)
                                )
                                Text(
                                    "Total Revenue ${Formatters.rupees(stats.totalRevenue)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFE2E8F0),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Color.White.copy(alpha = 0.16f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedRetained.coerceAtLeast(if (retainedShare > 0f) 0.04f else 0f))
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Color(0xFFE8B949))
                                )
                            }
                        }
                    }
                }
            }
        }

        if (totalPending > 0.0) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = p.purityAmberBg,
                    border = BorderStroke(1.dp, p.purityAmber.copy(alpha = 0.38f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenDues() }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(p.purityAmber.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.WarningAmber, null, tint = p.purityAmber, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Pending Dues: ${Formatters.rupees(totalPending)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = p.purityAmber,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "${dueGroups.size} customer(s) awaiting payment • Tap to collect",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = p.purityAmber)
                    }
                }
            }
        }

        item {
            AssayCard(onClick = onOpenAnalytics) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("14-Day Activity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            val total14 = sparkline.sum()
                            Text(
                                "Avg ${String.format("%.1f", total14 / 14.0)}/day • Tap for Analytics",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text("${sparkline.sum()} samples", style = MaterialTheme.typography.labelLarge, color = p.gold, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(10.dp))
                    SparklineChart(values = sparkline)
                }
            }
        }

        item { SectionHeader("Recent Tests", "See All", onOpenRecords) }
        if (recent8.isEmpty()) {
            item {
                EmptyStateView(
                    "No tests recorded yet",
                    "Tap New Test to log your first silver sample.",
                    Icons.Default.Science
                )
            }
        } else {
            items(recent8, key = { it.id }) { item ->
                SampleListRow(item = item, onClick = { onSampleClick(item.id) })
            }
        }
    }
}

@Composable
private fun HeroMetric(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFA8B9D0))
        Spacer(Modifier.height(2.dp))
        Text(
            value,
            style = MaterialTheme.typography.headlineMedium,
            color = valueColor,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else p.cardBorder),
        tonalElevation = 1.dp
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            val cover = item.coverImage?.filePath
            if (cover != null && File(cover).exists()) {
                AsyncImage(
                    model = File(cover),
                    contentDescription = item.sample.ornamentType,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, p.cardBorder, RoundedCornerShape(12.dp))
                )
            } else {
                CustomerAvatar(name = item.customer.name, size = 48.dp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        item.customer.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    PurityBadge(item.sample.purityPercent)
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    "${item.sample.ornamentType} • ${Formatters.grams(item.sample.fineSilverG)} fine • ${item.sample.reportNo}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Kept ${String.format("%.1f", item.sample.keptByLabG)}g • ${Formatters.rupees(item.retainedSilverValue)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = p.gold,
                            fontWeight = FontWeight.Bold
                        )
                        if (item.sample.certificateRequested) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(Icons.Default.Verified, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(11.dp))
                                    Text("Cert", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else if (item.amountDue > 0.0) {
                            PaymentBadge(item.paymentStatus, item.amountDue)
                        }
                    }
                    Text(
                        Formatters.date(item.sample.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
