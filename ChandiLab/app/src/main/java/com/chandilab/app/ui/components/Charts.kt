package com.chandilab.app.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chandilab.app.domain.DailyBucket
import com.chandilab.app.domain.Formatters
import com.chandilab.app.domain.MonthlyBucket
import com.chandilab.app.domain.OrnamentStat
import com.chandilab.app.ui.theme.LocalAssayPalette
import com.chandilab.app.ui.theme.purityColor
import kotlin.math.PI
import kotlin.math.atan2

@Composable
fun SparklineChart(values: List<Int>, modifier: Modifier = Modifier) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(values) { anim.snapTo(0f); anim.animateTo(1f, tween(700, easing = FastOutSlowInEasing)) }
    val lineColor = MaterialTheme.colorScheme.primary
    val gold = LocalAssayPalette.current.gold
    val gridColor = LocalAssayPalette.current.cardBorder
    if (values.isEmpty() || values.all { it == 0 }) {
        Box(modifier = modifier.fillMaxWidth().height(64.dp), contentAlignment = Alignment.Center) {
            Text("No activity in last 14 days", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    Canvas(modifier = modifier.fillMaxWidth().height(68.dp)) {
        val maxVal = (values.maxOrNull() ?: 1).coerceAtLeast(1).toFloat()
        val padH = 8.dp.toPx(); val padV = 10.dp.toPx()
        val w = size.width - padH * 2; val h = size.height - padV * 2
        val step = if (values.size > 1) w / (values.size - 1) else w
        drawLine(gridColor, Offset(padH, size.height - padV), Offset(size.width - padH, size.height - padV), 1.dp.toPx())
        val pts = values.mapIndexed { i, v -> Offset(padH + i * step, padV + h - (v / maxVal) * h * anim.value) }
        val linePath = Path().apply { moveTo(pts.first().x, pts.first().y); pts.drop(1).forEach { lineTo(it.x, it.y) } }
        val fillPath = Path().apply { addPath(linePath); lineTo(pts.last().x, size.height - padV); lineTo(pts.first().x, size.height - padV); close() }
        drawPath(fillPath, Brush.verticalGradient(listOf(lineColor.copy(alpha = 0.35f), Color.Transparent)))
        drawPath(linePath, lineColor, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
        drawCircle(gold, radius = 4.5.dp.toPx(), center = pts.last())
    }
}

@Composable
fun ProgressRing(progress: Float, title: String, valueText: String, subtitle: String, color: Color, modifier: Modifier = Modifier, size: Dp = 96.dp) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(progress) { anim.animateTo(progress.coerceIn(0f, 1f), tween(800, easing = FastOutSlowInEasing)) }
    val track = LocalAssayPalette.current.cardBorder
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size)) {
            Canvas(modifier = Modifier.size(size)) {
                val stroke = 9.dp.toPx()
                drawArc(track, 0f, 360f, false, style = Stroke(stroke, cap = StrokeCap.Round))
                drawArc(color, -90f, 360f * anim.value, false, style = Stroke(stroke, cap = StrokeCap.Round))
            }
            Text("${(progress * 100).toInt().coerceAtLeast(0)}%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        Text(title, style = MaterialTheme.typography.labelLarge)
        Text(valueText, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.SemiBold)
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun DailyBarChart(buckets: List<DailyBucket>, modifier: Modifier = Modifier) {
    if (buckets.isEmpty() || buckets.all { it.sampleCount == 0 }) {
        EmptyStateView("No daily data", "Record tests to populate the 30-day activity chart."); return
    }
    val anim = remember { Animatable(0f) }
    LaunchedEffect(buckets) { anim.snapTo(0f); anim.animateTo(1f, tween(700, easing = FastOutSlowInEasing)) }
    var selectedIdx by remember { mutableIntStateOf(-1) }
    val barColor = MaterialTheme.colorScheme.primary
    val gold = LocalAssayPalette.current.gold
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            if (selectedIdx in buckets.indices) {
                val b = buckets[selectedIdx]
                "${b.label}: ${b.sampleCount} samples • ${Formatters.rupees(b.feesBilled)} billed • ${Formatters.grams(b.fineSilverG)} fine"
            } else "Tap any bar for exact figures",
            style = MaterialTheme.typography.labelMedium,
            color = if (selectedIdx in buckets.indices) gold else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selectedIdx in buckets.indices) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Canvas(
            modifier = Modifier.fillMaxWidth().height(176.dp).pointerInput(buckets) {
                detectTapGestures { off ->
                    val slot = size.width.toFloat() / buckets.size.coerceAtLeast(1)
                    selectedIdx = (off.x / slot).toInt().coerceIn(0, buckets.lastIndex)
                }
            }
        ) {
            val maxV = (buckets.maxOfOrNull { it.sampleCount } ?: 1).coerceAtLeast(1).toFloat()
            val topPad = 20.dp.toPx(); val botPad = 24.dp.toPx()
            val chartH = size.height - topPad - botPad
            val slot = size.width / buckets.size
            val barW = (slot * 0.65f).coerceAtLeast(3.dp.toPx())
            val pText = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = labelColor; textSize = 9.dp.toPx(); textAlign = Paint.Align.CENTER }
            val valText = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = labelColor; textSize = 8.5.dp.toPx(); textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD }
            buckets.forEachIndexed { idx, b ->
                val x = idx * slot + (slot - barW) / 2f
                val h = (b.sampleCount / maxV) * chartH * anim.value
                val y = topPad + chartH - h
                drawRoundRect(if (idx == selectedIdx) gold else barColor, Offset(x, y), Size(barW, h.coerceAtLeast(if (b.sampleCount > 0) 3f else 0f)), CornerRadius(3.dp.toPx(), 3.dp.toPx()))
                if (b.sampleCount > 0 && (idx == selectedIdx || idx % 5 == 0 || b.sampleCount == maxV.toInt())) {
                    drawContext.canvas.nativeCanvas.drawText("${b.sampleCount}", x + barW / 2f, y - 4.dp.toPx(), valText)
                }
                if (idx == 0 || idx == buckets.lastIndex || idx % 6 == 0) {
                    drawContext.canvas.nativeCanvas.drawText(b.label, x + barW / 2f, size.height - 6.dp.toPx(), pText)
                }
            }
        }
    }
}

@Composable
fun DualSeriesLineChart(buckets: List<MonthlyBucket>, modifier: Modifier = Modifier) {
    if (buckets.isEmpty() || buckets.all { it.sampleCount == 0 && it.totalRevenue == 0.0 }) {
        EmptyStateView("No monthly trends yet", "12-month samples and revenue will appear here."); return
    }
    val anim = remember { Animatable(0f) }
    LaunchedEffect(buckets) { anim.snapTo(0f); anim.animateTo(1f, tween(800, easing = FastOutSlowInEasing)) }
    var selectedIdx by remember { mutableIntStateOf(-1) }
    val sampleColor = MaterialTheme.colorScheme.primary
    val revColor = LocalAssayPalette.current.gold
    val gridColor = LocalAssayPalette.current.cardBorder
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()

    Column(modifier = modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            LegendDot("Samples", sampleColor); LegendDot("Revenue (₹)", revColor)
        }
        if (selectedIdx in buckets.indices) {
            val m = buckets[selectedIdx]
            Text("${m.label}: ${m.sampleCount} samples • ${Formatters.rupees(m.totalRevenue)} revenue", style = MaterialTheme.typography.labelMedium, color = revColor, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
        }
        Spacer(Modifier.height(6.dp))
        Canvas(
            modifier = Modifier.fillMaxWidth().height(185.dp).pointerInput(buckets) {
                detectTapGestures { off ->
                    val pad = 20.dp.toPx(); val w = (size.width - pad * 2).coerceAtLeast(1f)
                    val step = if (buckets.size > 1) w / (buckets.size - 1) else w
                    selectedIdx = ((off.x - pad) / step).toInt().coerceIn(0, buckets.lastIndex)
                }
            }
        ) {
            val maxS = (buckets.maxOfOrNull { it.sampleCount } ?: 1).coerceAtLeast(1).toFloat()
            val maxR = (buckets.maxOfOrNull { it.totalRevenue } ?: 1.0).coerceAtLeast(1.0).toFloat()
            val padH = 22.dp.toPx(); val topPad = 18.dp.toPx(); val botPad = 24.dp.toPx()
            val chartW = size.width - padH * 2; val chartH = size.height - topPad - botPad
            val step = if (buckets.size > 1) chartW / (buckets.size - 1) else chartW
            for (g in 0..3) {
                val gy = topPad + (chartH / 3f) * g
                drawLine(gridColor.copy(alpha = 0.6f), Offset(padH, gy), Offset(size.width - padH, gy), 1.dp.toPx())
            }
            val sPts = buckets.mapIndexed { i, b -> Offset(padH + i * step, topPad + chartH - (b.sampleCount / maxS) * chartH * anim.value) }
            val rPts = buckets.mapIndexed { i, b -> Offset(padH + i * step, topPad + chartH - (b.totalRevenue.toFloat() / maxR) * chartH * anim.value) }
            drawPath(Path().apply { moveTo(sPts.first().x, sPts.first().y); sPts.drop(1).forEach { lineTo(it.x, it.y) } }, sampleColor, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
            drawPath(Path().apply { moveTo(rPts.first().x, rPts.first().y); rPts.drop(1).forEach { lineTo(it.x, it.y) } }, revColor, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
            val tPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = labelColor; textSize = 9.dp.toPx(); textAlign = Paint.Align.CENTER }
            buckets.forEachIndexed { idx, b ->
                drawCircle(sampleColor, if (idx == selectedIdx) 5.dp.toPx() else 3.dp.toPx(), sPts[idx])
                drawCircle(revColor, if (idx == selectedIdx) 5.dp.toPx() else 3.dp.toPx(), rPts[idx])
                if (idx % 2 == 0 || idx == buckets.lastIndex) drawContext.canvas.nativeCanvas.drawText(b.label.take(3), sPts[idx].x, size.height - 6.dp.toPx(), tPaint)
            }
        }
    }
}

data class DonutSlice(val label: String, val value: Double, val color: Color, val valueText: String)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DonutChart(slices: List<DonutSlice>, centerTitle: String, centerValue: String, modifier: Modifier = Modifier) {
    val nonZero = slices.filter { it.value > 0.0 }
    if (nonZero.isEmpty()) { EmptyStateView("No distribution data", "Entries for this period will appear as slices."); return }
    val total = nonZero.sumOf { it.value }
    val anim = remember { Animatable(0f) }
    LaunchedEffect(slices) { anim.snapTo(0f); anim.animateTo(1f, tween(800, easing = FastOutSlowInEasing)) }
    var selected by remember { mutableStateOf<DonutSlice?>(null) }

    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(176.dp)) {
            Canvas(
                modifier = Modifier.size(176.dp).pointerInput(nonZero) {
                    detectTapGestures { off ->
                        val ang = ((atan2(off.y - size.height / 2f, off.x - size.width / 2f) * 180.0 / PI) + 450.0) % 360.0
                        var acc = 0.0
                        selected = nonZero.firstOrNull { s ->
                            val sw = (s.value / total) * 360.0
                            val hit = ang >= acc && ang < acc + sw; acc += sw; hit
                        }
                    }
                }
            ) {
                val stroke = 26.dp.toPx(); var start = -90f
                nonZero.forEach { s ->
                    val sweep = ((s.value / total) * 360.0).toFloat() * anim.value
                    drawArc(s.color, start, (sweep - 1.5f).coerceAtLeast(0.5f), false, style = Stroke(if (selected == s) stroke + 6.dp.toPx() else stroke))
                    start += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(selected?.label ?: centerTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(selected?.valueText ?: centerValue, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(12.dp))
        FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            nonZero.forEach { s ->
                val pct = (s.value / total * 100.0).toInt()
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable { selected = s }.padding(horizontal = 4.dp, vertical = 2.dp)) {
                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(s.color))
                    Spacer(Modifier.width(5.dp))
                    Text("${s.label}: ${s.valueText} ($pct%)", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
fun OrnamentHorizontalBars(stats: List<OrnamentStat>, modifier: Modifier = Modifier) {
    if (stats.isEmpty()) { EmptyStateView("No ornament data", "Mix of tested ornaments will appear here."); return }
    val maxCount = (stats.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)
    val palette = LocalAssayPalette.current.chartColors
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        stats.forEachIndexed { idx, st ->
            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(st.ornamentType, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${st.count} samples", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Formatters.purity(st.avgPurity), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = purityColor(st.avgPurity))
                    }
                }
                Spacer(Modifier.height(4.dp))
                Box(modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
                    Box(modifier = Modifier.fillMaxWidth((st.count.toFloat() / maxCount).coerceAtLeast(0.04f)).height(10.dp).clip(RoundedCornerShape(5.dp)).background(palette[idx % palette.size]))
                }
            }
        }
    }
}

@Composable
fun WeekdayHourHeatmap(matrix: Array<IntArray>, modifier: Modifier = Modifier) {
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val slots = listOf("6-9", "9-12", "12-15", "15-18", "18-21", "21-24")
    val maxVal = matrix.maxOfOrNull { r -> r.maxOrNull() ?: 0 } ?: 0
    if (maxVal == 0) { EmptyStateView("No timing data yet", "Peak weekdays and hours appear after tests are logged."); return }
    var selectedCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    val baseColor = MaterialTheme.colorScheme.primary
    val emptyColor = MaterialTheme.colorScheme.surfaceVariant
    Column(modifier = modifier.fillMaxWidth()) {
        selectedCell?.let { (d, h) ->
            Text("${days[d]} ${slots[h]}h: ${matrix[d][h]} samples", style = MaterialTheme.typography.labelMedium, color = LocalAssayPalette.current.gold, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 6.dp))
        }
        Row(modifier = Modifier.fillMaxWidth().padding(start = 36.dp)) {
            slots.forEach { Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f)) }
        }
        Spacer(Modifier.height(4.dp))
        days.forEachIndexed { d, dayLabel ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(dayLabel, style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(34.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                for (h in 0 until 6) {
                    val v = matrix[d][h]
                    Box(
                        modifier = Modifier.weight(1f).height(26.dp).padding(horizontal = 2.dp).clip(RoundedCornerShape(4.dp))
                            .background(if (v == 0) emptyColor else baseColor.copy(alpha = 0.22f + 0.78f * (v.toFloat() / maxVal)))
                            .clickable { selectedCell = d to h },
                        contentAlignment = Alignment.Center
                    ) { if (v > 0) Text("$v", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
