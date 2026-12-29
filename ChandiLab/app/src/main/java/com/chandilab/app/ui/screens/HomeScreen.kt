package com.chandilab.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.chandilab.app.domain.Calculations
import com.chandilab.app.domain.Formatters
import com.chandilab.app.domain.PeriodType
import com.chandilab.app.domain.SampleItem
import com.chandilab.app.ui.components.AuroraMeshOverlay
import com.chandilab.app.ui.components.AssayCard
import com.chandilab.app.ui.components.ClayButton
import com.chandilab.app.ui.components.ClayHeroBox
import com.chandilab.app.ui.components.ClayIconBox
import com.chandilab.app.ui.components.ClayMonogramBox
import com.chandilab.app.ui.components.CustomerAvatar
import com.chandilab.app.ui.components.EmptyStateView
import com.chandilab.app.ui.components.InteractiveSparkline
import com.chandilab.app.ui.components.OdometerText
import com.chandilab.app.ui.components.PaymentBadge
import com.chandilab.app.ui.components.PurityBadge
import com.chandilab.app.ui.components.PurityScaleBar
import com.chandilab.app.ui.components.SectionHeader
import com.chandilab.app.ui.components.SpringPillTabRow
import com.chandilab.app.ui.components.SwipeActionRow
import com.chandilab.app.ui.components.animatedBorderGlow
import com.chandilab.app.ui.components.clayDarken
import com.chandilab.app.ui.components.clayLighten
import com.chandilab.app.ui.components.claySurface
import com.chandilab.app.ui.components.dialPhoneNumber
import com.chandilab.app.ui.components.maskFinancial
import com.chandilab.app.ui.components.privacyBlur
import com.chandilab.app.ui.components.rememberLabAudio
import com.chandilab.app.ui.components.rememberLabHaptics
import com.chandilab.app.ui.components.specularSweep
import com.chandilab.app.ui.components.tiltGlint
import com.chandilab.app.ui.theme.LocalAssayPalette
import com.chandilab.app.ui.theme.purityColor
import com.chandilab.app.ui.viewmodel.MainViewModel
import com.chandilab.app.util.ShareHelper
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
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
    val haptics = rememberLabHaptics()
    val audio = rememberLabAudio()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedQuickPeriod by remember { mutableStateOf(PeriodType.TODAY) }
    var showRateSheet by remember { mutableStateOf(false) }
    var showQuickCalcSheet by remember { mutableStateOf(false) }
    val p = LocalAssayPalette.current
    val hideMoney = settings.hideFinancials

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

    if (showRateSheet) {
        var rateInput by remember(settings.silverRatePerGram) {
            mutableStateOf(String.format("%.2f", settings.silverRatePerGram))
        }
        val parsedRate = rateInput.trim().toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
        ModalBottomSheet(onDismissRequest = { showRateSheet = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ClayIconBox(
                        icon = Icons.Default.CurrencyRupee,
                        color = Color(0xFFD9820B),
                        size = 42.dp,
                        cornerRadius = 13.dp
                    )
                    Column {
                        Text("Quick Silver Rate", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "Updates kept-silver earnings across all live screens",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                OutlinedTextField(
                    value = rateInput,
                    onValueChange = { raw -> rateInput = raw.filter { it.isDigit() || it == '.' } },
                    label = { Text("Silver Rate (₹ / gram)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                ClayButton(
                    onClick = {
                        parsedRate?.let { newRate ->
                            scope.launch {
                                viewModel.container.settingsStore.updateSilverRate(newRate)
                                haptics.confirm()
                                viewModel.emitToast("Silver rate updated to ₹${String.format("%.2f", newRate)}/g")
                                showRateSheet = false
                            }
                        }
                    },
                    enabled = parsedRate != null,
                    color = Color(0xFF1572F5),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Save Silver Rate", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }

    if (showQuickCalcSheet) {
        var sikaaStr by remember(settings.defaultSikaa) {
            mutableStateOf(Formatters.plainNumber(settings.defaultSikaa))
        }
        var wtStr by remember(settings.defaultSampleWeightG) {
            mutableStateOf(Formatters.plainNumber(settings.defaultSampleWeightG))
        }
        var readStr by remember { mutableStateOf("") }
        var adjStr by remember { mutableStateOf("") }
        val sikaaVal = Calculations.parseFiniteDouble(sikaaStr)
        val wtVal = Calculations.parseFiniteDouble(wtStr)
        val readVal = Calculations.parseFiniteDouble(readStr)
        val adjVal = Calculations.parseSignedAdjustment(adjStr) ?: 0.0
        val baseTouch = if (sikaaVal != null && wtVal != null && readVal != null && wtVal > 0.0 && readVal > 0.0) {
            Calculations.touchFromSikaa(sikaaVal, wtVal, readVal)
        } else 0.0
        val quickTouch = if (baseTouch > 0.0) (baseTouch + adjVal).coerceAtLeast(0.0) else 0.0
        val touchColor = if (quickTouch > 0.0) purityColor(quickTouch) else MaterialTheme.colorScheme.onSurfaceVariant

        ModalBottomSheet(onDismissRequest = { showQuickCalcSheet = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ClayIconBox(
                        icon = Icons.Default.Calculate,
                        color = Color(0xFF0EA5E9),
                        size = 42.dp,
                        cornerRadius = 13.dp
                    )
                    Column {
                        Text("Quick Sikaa Calculator", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "Touch = (Sikaa × Reading) ÷ Weight ± Adjust · decimal after 2 digits",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sikaaStr,
                        onValueChange = { sikaaStr = filterDecimal(it) },
                        label = { Text("Sikaa") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = wtStr,
                        onValueChange = { wtStr = filterDecimal(it) },
                        label = { Text("Weight") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = readStr,
                    onValueChange = { readStr = filterDecimal(it) },
                    label = { Text("Reading") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = adjStr,
                        onValueChange = { adjStr = filterSignedDecimal(it) },
                        label = { Text("Adjust (±)") },
                        placeholder = { Text("+.80 / -.40") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilterChip(
                            selected = adjStr.startsWith("+"),
                            onClick = { adjStr = "+" + adjStr.trimStart('+', '-') },
                            label = { Text("+", fontWeight = FontWeight.Bold) }
                        )
                        FilterChip(
                            selected = adjStr.startsWith("-"),
                            onClick = { adjStr = "-" + adjStr.trimStart('+', '-') },
                            label = { Text("−", fontWeight = FontWeight.Bold) }
                        )
                        if (adjStr.isNotEmpty()) {
                            FilterChip(
                                selected = false,
                                onClick = { adjStr = "" },
                                label = { Text("0") }
                            )
                        }
                    }
                }
                AssayCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Estimated Touch", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (baseTouch > 0.0 && abs(adjVal) >= 0.0001) {
                                Text(
                                    "Base ${Formatters.purity(baseTouch)} ${Calculations.formatTouchAdjustment(adjVal)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        OdometerText(
                            text = Formatters.purity(quickTouch),
                            style = MaterialTheme.typography.headlineLarge,
                            color = touchColor
                        )
                        PurityScaleBar(quickTouch)
                    }
                }
                ClayButton(
                    onClick = {
                        showQuickCalcSheet = false
                        haptics.confirm()
                        onNewTest()
                    },
                    color = Color(0xFF1572F5),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.Default.Science, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Log as Full Test", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 128.dp),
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
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ClayMonogramBox(
                        text = "Ag",
                        topColor = p.clayBlueTop,
                        bottomColor = p.clayBlueBottom,
                        textColor = p.heroGold,
                        size = 46.dp,
                        cornerRadius = 15.dp
                    )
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
                Text(
                    Formatters.date(System.currentTimeMillis()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            val quickPeriods = remember { listOf(PeriodType.TODAY, PeriodType.THIS_MONTH, PeriodType.ALL_TIME) }
            SpringPillTabRow(
                tabs = quickPeriods.map { it.label },
                selectedIndex = quickPeriods.indexOf(selectedQuickPeriod).coerceAtLeast(0),
                onSelected = { idx -> selectedQuickPeriod = quickPeriods[idx] },
                activeColor = Color(0xFF1565F5)
            )
        }

        // Full-width puffy cobalt 3D Hero Card with Aurora Mesh, Specular Sheen, Tilt Glint & Privacy Toggle
        item {
            ClayHeroBox(
                modifier = Modifier.fillMaxWidth(),
                topColor = p.heroStart,
                midColor = p.heroMid,
                bottomColor = p.heroEnd,
                cornerRadius = 24.dp,
                elevation = 14.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .tiltGlint(alpha = 0.14f)
                        .specularSweep(alpha = 0.12f, periodMs = 5200)
                ) {
                    AuroraMeshOverlay(
                        primaryGlow = Color(0xFF38BDF8),
                        secondaryGlow = Color(0xFF818CF8),
                        modifier = Modifier.matchParentSize()
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${selectedQuickPeriod.label} summary",
                                style = MaterialTheme.typography.labelLarge,
                                color = p.heroMuted,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    "Avg ${Formatters.purity(stats.weightedAvgPurity)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = p.heroGold,
                                    fontWeight = FontWeight.SemiBold
                                )
                                IconButton(
                                    onClick = {
                                        haptics.tick()
                                        audio.click()
                                        scope.launch {
                                            viewModel.container.settingsStore.setHideFinancials(!hideMoney)
                                        }
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = if (hideMoney) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (hideMoney) "Show rupee amounts" else "Hide rupee amounts",
                                        tint = Color.White.copy(alpha = 0.9f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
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
                                value = maskFinancial(Formatters.rupees(stats.retainedSilverValue), hideMoney),
                                valueColor = p.heroGold,
                                valueModifier = Modifier.privacyBlur(hideMoney),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            HeroMetric(
                                label = "Fine Silver",
                                value = if (stats.fineSilverG >= 1000.0) Formatters.kg(stats.fineSilverG) else Formatters.grams(stats.fineSilverG),
                                valueColor = p.heroInk,
                                modifier = Modifier.weight(1f)
                            )
                            HeroMetric(
                                label = "Net Profit",
                                value = maskFinancial(Formatters.rupees(stats.netProfit), hideMoney),
                                valueColor = if (stats.netProfit >= 0) p.heroPositive else p.heroNegative,
                                valueModifier = Modifier.privacyBlur(hideMoney),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "Lab Kept Silver: ${Formatters.grams(stats.retainedSilverG)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = p.heroMuted
                                )
                                Text(
                                    "Total Revenue ${maskFinancial(Formatters.rupees(stats.totalRevenue), hideMoney)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = p.heroInk,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.privacyBlur(hideMoney)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.Black.copy(alpha = 0.24f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedRetained.coerceAtLeast(if (retainedShare > 0f) 0.04f else 0f))
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(p.heroGold.clayLighten(0.32f), p.heroGold, p.heroGold.clayDarken(0.16f))
                                            )
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bento 2-column quick tools row (Live Silver Rate + Quick Sikaa Calc)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AssayCard(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        haptics.tick()
                        showRateSheet = true
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ClayIconBox(
                            icon = Icons.Default.CurrencyRupee,
                            color = Color(0xFFD9820B),
                            size = 38.dp,
                            cornerRadius = 12.dp,
                            iconSize = 20.dp,
                            elevation = 6.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Silver Rate", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            OdometerText(
                                text = "₹${String.format("%.2f", settings.silverRatePerGram)}/g",
                                style = MaterialTheme.typography.titleMedium,
                                color = p.gold
                            )
                        }
                    }
                }
                AssayCard(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        haptics.tick()
                        showQuickCalcSheet = true
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ClayIconBox(
                            icon = Icons.Default.Calculate,
                            color = Color(0xFF0EA5E9),
                            size = 38.dp,
                            cornerRadius = 12.dp,
                            iconSize = 20.dp,
                            elevation = 6.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Quick Calc", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "Sikaa Touch",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (totalPending > 0.0) {
            item {
                val amberTop = p.purityAmberBg.clayLighten(if (p.isDark) 0.06f else 0.35f)
                val amberBottom = p.purityAmberBg.clayDarken(if (p.isDark) 0.25f else 0.04f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .claySurface(
                            cornerRadius = 18.dp,
                            topColor = amberTop,
                            bottomColor = amberBottom,
                            highlightColor = if (p.isDark) p.purityAmber.copy(alpha = 0.38f) else Color.White.copy(alpha = 0.92f),
                            bevelBottomColor = p.purityAmber.copy(alpha = if (p.isDark) 0.28f else 0.24f),
                            elevation = 8.dp,
                            shadowAmbient = p.purityAmber.copy(alpha = 0.16f),
                            shadowSpot = p.shadowSpot
                        )
                        .animatedBorderGlow(
                            color = p.purityAmber,
                            cornerRadius = 18.dp,
                            active = true,
                            strokeWidth = 1.6.dp,
                            durationMs = 4200
                        )
                        .clickable { onOpenDues() }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ClayIconBox(
                            icon = Icons.Default.WarningAmber,
                            color = Color(0xFFE58C0A),
                            size = 42.dp,
                            cornerRadius = 13.dp,
                            iconSize = 21.dp,
                            elevation = 7.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Pending Dues: ${maskFinancial(Formatters.rupees(totalPending), hideMoney)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = p.purityAmber,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.privacyBlur(hideMoney)
                            )
                            Text(
                                "${dueGroups.size} customer(s) awaiting payment · Tap to collect",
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
                                "Avg ${String.format("%.1f", total14 / 14.0)}/day · Tap for Analytics",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text("${sparkline.sum()} samples", style = MaterialTheme.typography.labelLarge, color = p.gold, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(10.dp))
                    InteractiveSparkline(values = sparkline, accentColor = MaterialTheme.colorScheme.primary)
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
                val hasDue = item.amountDue > 0.001
                SwipeActionRow(
                    startIcon = if (hasDue) Icons.Default.DoneAll else Icons.AutoMirrored.Filled.Chat,
                    startLabel = if (hasDue) "Paid" else "WhatsApp",
                    startColor = Color(0xFF0E9F6E),
                    onSwipeRight = {
                        if (hasDue) viewModel.markSamplesPaid(listOf(item.id))
                        else ShareHelper.shareTextToWhatsApp(
                            context,
                            item.customer.phone,
                            ShareHelper.buildSampleTextSummary(item, settings),
                            "Share on WhatsApp"
                        )
                    },
                    endIcon = Icons.Default.Call,
                    endLabel = "Call",
                    endColor = Color(0xFF1572F5),
                    onSwipeLeft = if (item.customer.phone.isNotBlank()) {
                        { dialPhoneNumber(context, item.customer.phone) }
                    } else null
                ) {
                    SampleListRow(item = item, onClick = { onSampleClick(item.id) })
                }
            }
        }
    }
}

@Composable
private fun HeroMetric(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
    valueModifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = LocalAssayPalette.current.heroMuted)
        Spacer(Modifier.height(2.dp))
        OdometerText(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = valueColor,
            fontWeight = FontWeight.Bold,
            modifier = valueModifier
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
    val selContainer = MaterialTheme.colorScheme.primaryContainer
    Box(
        modifier = modifier
            .fillMaxWidth()
            .claySurface(
                cornerRadius = 18.dp,
                topColor = if (isSelected) selContainer.clayLighten(0.10f) else p.cardTop,
                bottomColor = if (isSelected) selContainer.clayDarken(0.10f) else p.cardBottom,
                highlightColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f) else p.cardHighlight,
                bevelBottomColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else p.cardBevelBottom,
                elevation = if (p.isDark) 8.dp else 6.dp,
                shadowAmbient = p.shadowAmbient,
                shadowSpot = p.shadowSpot,
                rimWidth = if (isSelected) 1.8.dp else 1.4.dp
            )
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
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
                        .shadow(6.dp, RoundedCornerShape(14.dp), ambientColor = p.shadowAmbient, spotColor = p.shadowSpot)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.5.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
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
                    "${item.sample.ornamentType} · ${Formatters.grams(item.sample.fineSilverG)} fine · ${item.sample.reportNo}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.hasTouchAdjustment) {
                    Text(
                        "Real ${Formatters.purity(item.realPurityPercent)} · Adj ${Calculations.formatTouchAdjustment(item.sample.touchAdjustment)} (internal)",
                        style = MaterialTheme.typography.labelSmall,
                        color = p.gold,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Kept ${String.format("%.1f", item.sample.keptByLabG)}g · ${Formatters.rupees(item.retainedSilverValue)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = p.gold,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (item.sample.certificateRequested) {
                            Text(
                                "· Certificate",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else if (item.amountDue > 0.0) {
                            Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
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
