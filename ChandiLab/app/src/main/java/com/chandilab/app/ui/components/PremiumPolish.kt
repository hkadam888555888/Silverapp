package com.chandilab.app.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.SoundEffectConstants
import android.view.View
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chandilab.app.ui.theme.LocalAssayPalette
import com.chandilab.app.ui.theme.purityColor
import com.chandilab.app.ui.theme.purityShortLabel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Concentric squircle corner math:
 * Outer container radius = Inner child radius + padding between them.
 */
object ClayRadii {
    val DockOuter = 28.dp
    val DockInner = 16.dp
    val HeroCard = 24.dp
    val StandardCard = 20.dp
    val CardPadding = 12.dp
    val NestedThumb = (StandardCard - 8.dp).coerceAtLeast(8.dp)
    val NestedChip = 10.dp
    val Pill = 999.dp
}

/** CompositionLocal controlling optional muted tactile sound cues ("earcons"). */
val LocalEarconsEnabled = compositionLocalOf { false }

/** Optional ultra-subtle audio cue paired with haptics (default Off in settings). */
class LabAudioFeedback(private val view: View, private val enabled: Boolean) {
    fun click() {
        if (!enabled) return
        try {
            view.playSoundEffect(SoundEffectConstants.CLICK)
        } catch (_: Exception) {
        }
    }

    fun navTick() {
        if (!enabled) return
        try {
            view.playSoundEffect(SoundEffectConstants.NAVIGATION_RIGHT)
        } catch (_: Exception) {
        }
    }
}

@Composable
fun rememberLabAudio(): LabAudioFeedback {
    val view = LocalView.current
    val enabled = LocalEarconsEnabled.current
    return remember(view, enabled) { LabAudioFeedback(view, enabled) }
}

/** Formats sensitive rupee strings when Discreet Counter Mode is enabled. */
fun maskFinancial(value: String, hidden: Boolean, mask: String = "₹ ••••"): String =
    if (hidden) mask else value

/**
 * Applies real OS Gaussian blur on Android 12+ (API 31+) when privacy mode is on;
 * older devices rely on `maskFinancial(...)` so numbers stay genuinely concealed everywhere.
 */
fun Modifier.privacyBlur(hidden: Boolean): Modifier =
    if (hidden && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        this.blur(10.dp)
    } else {
        this
    }

/**
 * Diagonal metallic silver-white specular light sweep across hero cards or high-purity badges.
 * Automatically pauses when system Reduce Motion is active.
 */
fun Modifier.specularSweep(
    enabled: Boolean = true,
    alpha: Float = 0.14f,
    periodMs: Int = 4600
): Modifier = composed {
    val reduceMotion = rememberReduceMotion()
    if (!enabled || reduceMotion) return@composed this

    val transition = rememberInfiniteTransition(label = "specular_sweep")
    val progress by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = periodMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep_progress"
    )

    drawWithContent {
        drawContent()
        val bandWidth = size.width * 0.42f
        val startX = size.width * progress - bandWidth
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = alpha),
                    Color.White.copy(alpha = alpha * 0.35f),
                    Color.Transparent
                ),
                start = Offset(startX, 0f),
                end = Offset(startX + bandWidth, size.height)
            )
        )
    }
}

/**
 * Animated rotating sweep-gradient perimeter glow for active input cards or overdue alert banners.
 */
fun Modifier.animatedBorderGlow(
    color: Color,
    cornerRadius: Dp = ClayRadii.HeroCard,
    active: Boolean = true,
    strokeWidth: Dp = 2.dp,
    durationMs: Int = 3400
): Modifier = composed {
    val reduceMotion = rememberReduceMotion()
    if (!active) return@composed this

    val angle = if (reduceMotion) {
        45f
    } else {
        val transition = rememberInfiniteTransition(label = "border_glow")
        val a by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = durationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "glow_angle"
        )
        a
    }

    drawWithContent {
        drawContent()
        val strokePx = strokeWidth.toPx()
        val cr = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
        rotate(degrees = angle) {
            drawRoundRect(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color.Transparent,
                        color.copy(alpha = 0.25f),
                        color.clayLighten(0.35f).copy(alpha = 0.85f),
                        Color.Transparent,
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, size.height / 2f)
                ),
                topLeft = Offset(strokePx / 2f, strokePx / 2f),
                size = Size((size.width - strokePx).coerceAtLeast(1f), (size.height - strokePx).coerceAtLeast(1f)),
                cornerRadius = cr,
                style = Stroke(width = strokePx)
            )
        }
    }
}

/**
 * Subtle hardware-accelerometer tilt-responsive glass glint for hero cards and certificate seals.
 * Automatically disables when no sensor exists or system Reduce Motion is active.
 */
fun Modifier.tiltGlint(
    enabled: Boolean = true,
    alpha: Float = 0.16f
): Modifier = composed {
    val reduceMotion = rememberReduceMotion()
    val context = LocalContext.current
    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }

    if (enabled && !reduceMotion) {
        DisposableEffect(context) {
            val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            val sensor = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val nx = (event.values[0] / 9.8f).coerceIn(-1f, 1f)
                    val ny = (event.values[1] / 9.8f).coerceIn(-1f, 1f)
                    // Gentle low-pass smoothing
                    tiltX = tiltX * 0.85f + nx * 0.15f
                    tiltY = tiltY * 0.85f + ny * 0.15f
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            if (sm != null && sensor != null) {
                try {
                    sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
                } catch (_: Exception) {
                }
            }
            onDispose {
                try {
                    sm?.unregisterListener(listener)
                } catch (_: Exception) {
                }
            }
        }
    }

    if (!enabled || reduceMotion) return@composed this

    drawWithContent {
        drawContent()
        val cx = size.width * (0.35f - tiltX * 0.35f)
        val cy = size.height * (0.28f + tiltY * 0.25f)
        val radius = size.maxDimension * 0.65f
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = alpha), Color.Transparent),
                center = Offset(cx, cy),
                radius = radius.coerceAtLeast(1f)
            )
        )
    }
}

/**
 * Slow-breathing multi-point directional gradient wash inside hero cards or lock screens.
 * Keeps top luminance bounded so foreground white text preserves >= 4.5:1 contrast.
 */
@Composable
fun AuroraMeshOverlay(
    primaryGlow: Color,
    secondaryGlow: Color,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotion()
    val shift = if (reduceMotion) {
        0.5f
    } else {
        val transition = rememberInfiniteTransition(label = "aurora_mesh")
        val s by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "aurora_shift"
        )
        s
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val c1 = Offset(size.width * (0.18f + shift * 0.24f), size.height * (0.22f + shift * 0.14f))
        val c2 = Offset(size.width * (0.85f - shift * 0.22f), size.height * (0.78f - shift * 0.18f))
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(primaryGlow.copy(alpha = 0.26f), Color.Transparent),
                center = c1,
                radius = size.maxDimension * 0.58f
            )
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(secondaryGlow.copy(alpha = 0.22f), Color.Transparent),
                center = c2,
                radius = size.maxDimension * 0.52f
            )
        )
    }
}

/**
 * Multi-stop progressive edge haze placed behind sticky top bars or the floating bottom dock
 * so scrolling list rows fade gently into the surface instead of clipping abruptly.
 */
@Composable
fun ProgressiveEdgeHaze(
    isTop: Boolean,
    surfaceColor: Color,
    height: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    val stops = if (isTop) {
        arrayOf(
            0f to surfaceColor.copy(alpha = 0.94f),
            0.42f to surfaceColor.copy(alpha = 0.55f),
            0.78f to surfaceColor.copy(alpha = 0.18f),
            1f to Color.Transparent
        )
    } else {
        arrayOf(
            0f to Color.Transparent,
            0.25f to surfaceColor.copy(alpha = 0.18f),
            0.65f to surfaceColor.copy(alpha = 0.62f),
            1f to surfaceColor.copy(alpha = 0.95f)
        )
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(Brush.verticalGradient(colorStops = stops))
    )
}

/**
 * Animated radial silver purity arc gauge (0–100% Touch) with color-band ticks
 * and spring-settled glowing indicator dot.
 */
@Composable
fun RadialPurityArcGauge(
    purityPercent: Double,
    modifier: Modifier = Modifier,
    size: Dp = 116.dp,
    strokeWidth: Dp = 10.dp,
    darkBackdrop: Boolean = true,
    label: String? = null
) {
    val clamped = purityPercent.coerceIn(0.0, 100.0).toFloat()
    val animatedPurity by animateFloatAsState(
        targetValue = clamped,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
        label = "gauge_purity"
    )
    val targetColor = if (clamped > 0f) {
        purityColor(purityPercent)
    } else if (darkBackdrop) {
        Color.White.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val arcColor by animateColorAsState(targetColor, tween(280), label = "gauge_color")
    val trackColor = if (darkBackdrop) Color.White.copy(alpha = 0.18f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
    val textColor = if (darkBackdrop) Color.White else MaterialTheme.colorScheme.onSurface
    val subColor = if (darkBackdrop) Color.White.copy(alpha = 0.80f) else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f + 4.dp.toPx()
            val arcSize = Size(
                (this.size.width - inset * 2f).coerceAtLeast(1f),
                (this.size.height - inset * 2f).coerceAtLeast(1f)
            )
            val topLeft = Offset(inset, inset)
            val startAngle = 140f
            val totalSweep = 260f

            // Subtle outer tick marks (0, 25, 50, 75, 92.5, 100)
            val ticks = listOf(0f, 0.4f, 0.6f, 0.8f, 0.925f, 1f)
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val tickOuter = (this.size.minDimension / 2f) - 1.dp.toPx()
            val tickInner = tickOuter - 4.dp.toPx()
            ticks.forEach { t ->
                val rad = (startAngle + totalSweep * t) * (PI / 180.0)
                drawLine(
                    color = trackColor.copy(alpha = (trackColor.alpha * 1.4f).coerceAtMost(0.65f)),
                    start = Offset((cx + cos(rad) * tickInner).toFloat(), (cy + sin(rad) * tickInner).toFloat()),
                    end = Offset((cx + cos(rad) * tickOuter).toFloat(), (cy + sin(rad) * tickOuter).toFloat()),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Recessed trough track
            drawArc(
                color = trackColor,
                startAngle = startAngle,
                sweepAngle = totalSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Active glossy arc sweep
            val sweep = (totalSweep * (animatedPurity / 100f)).coerceIn(0f, totalSweep)
            if (sweep > 0.5f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colorStops = arrayOf(
                            0.0f to arcColor.clayLighten(0.28f),
                            0.55f to arcColor,
                            1.0f to arcColor.clayLighten(0.35f)
                        ),
                        center = Offset(cx, cy)
                    ),
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )

                // Glowing tip bead
                val endRad = (startAngle + sweep) * (PI / 180.0)
                val r = arcSize.width / 2f
                val bx = (cx + cos(endRad) * r).toFloat()
                val by = (cy + sin(endRad) * r).toFloat()
                drawCircle(color = Color.White.copy(alpha = 0.45f), radius = strokePx * 0.78f, center = Offset(bx, by))
                drawCircle(color = Color.White, radius = strokePx * 0.40f, center = Offset(bx, by))
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (purityPercent > 0.0) "${String.format("%.1f", purityPercent)}%" else "—",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = (size.value * 0.19f).sp,
                    fontFeatureSettings = "tnum"
                ),
                fontWeight = FontWeight.ExtraBold,
                color = textColor,
                maxLines = 1
            )
            Text(
                text = label ?: if (purityPercent > 0.0) purityShortLabel(purityPercent) else "Touch",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = (size.value * 0.095f).sp),
                color = subColor,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Interactive touch-scrubbing 14-day Canvas sparkline with gradient area fill,
 * snapping vertical hairline cursor, haptic tick detents, and floating readout pill.
 */
@Composable
fun InteractiveSparkline(
    values: List<Int>,
    accentColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 74.dp,
    unitLabel: String = "tests"
) {
    if (values.size < 2) return
    val p = LocalAssayPalette.current
    val haptics = rememberLabHaptics()
    var activeIndex by remember { mutableIntStateOf(-1) }
    val maxVal = (values.maxOrNull() ?: 1).coerceAtLeast(1)

    fun indexFromX(x: Float, width: Float): Int {
        if (width <= 0f) return -1
        val step = width / (values.size - 1)
        return (x / step).roundToInt().coerceIn(0, values.lastIndex)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (activeIndex in values.indices) {
                val daysAgo = (values.lastIndex - activeIndex)
                val dayText = when (daysAgo) {
                    0 -> "Today"
                    1 -> "Yesterday"
                    else -> "$daysAgo days ago"
                }
                Box(
                    modifier = Modifier
                        .claySurface(
                            cornerRadius = 10.dp,
                            topColor = accentColor.clayLighten(0.24f),
                            bottomColor = accentColor.clayDarken(0.22f),
                            highlightColor = Color.White.copy(alpha = 0.50f),
                            bevelBottomColor = accentColor.clayDarken(0.45f),
                            elevation = 4.dp,
                            rimWidth = 1.dp
                        )
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        "$dayText · ${values[activeIndex]} $unitLabel",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Text(
                    "Touch & slide chart to inspect days",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                "Peak: $maxVal",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = accentColor,
                fontWeight = FontWeight.SemiBold
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .pointerInput(values) {
                    detectTapGestures(
                        onPress = { offset ->
                            val idx = indexFromX(offset.x, size.width.toFloat())
                            if (idx != activeIndex) {
                                activeIndex = idx
                                haptics.tick()
                            }
                            tryAwaitRelease()
                            activeIndex = -1
                        }
                    )
                }
                .pointerInput(values) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            val idx = indexFromX(offset.x, size.width.toFloat())
                            activeIndex = idx
                            haptics.tick()
                        },
                        onHorizontalDrag = { change, _ ->
                            val idx = indexFromX(change.position.x, size.width.toFloat())
                            if (idx != activeIndex) {
                                activeIndex = idx
                                haptics.tick()
                            }
                        },
                        onDragEnd = { activeIndex = -1 },
                        onDragCancel = { activeIndex = -1 }
                    )
                }
        ) {
            val topPad = 8.dp.toPx()
            val bottomPad = 6.dp.toPx()
            val usableH = (size.height - topPad - bottomPad).coerceAtLeast(1f)
            val step = size.width / (values.size - 1)

            val points = values.mapIndexed { idx, v ->
                Offset(
                    x = idx * step,
                    y = topPad + usableH * (1f - (v.toFloat() / maxVal.toFloat()))
                )
            }

            // Smooth cubic curve path
            val linePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 0 until points.lastIndex) {
                    val p0 = points[i]
                    val p1 = points[i + 1]
                    val midX = (p0.x + p1.x) / 2f
                    cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(points.last().x, size.height)
                lineTo(points.first().x, size.height)
                close()
            }

            // Faint baseline
            drawLine(
                color = p.dividerSubtle,
                start = Offset(0f, size.height - bottomPad),
                end = Offset(size.width, size.height - bottomPad),
                strokeWidth = 1.dp.toPx()
            )

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(accentColor.copy(alpha = 0.28f), accentColor.copy(alpha = 0.02f))
                )
            )
            drawPath(
                path = linePath,
                color = accentColor,
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Active cursor hairline + dot or subtle today dot
            val dotIdx = if (activeIndex in points.indices) activeIndex else points.lastIndex
            val pt = points[dotIdx]
            if (activeIndex in points.indices) {
                drawLine(
                    color = accentColor.copy(alpha = 0.45f),
                    start = Offset(pt.x, 0f),
                    end = Offset(pt.x, size.height),
                    strokeWidth = 1.4.dp.toPx()
                )
            }
            drawCircle(color = accentColor.copy(alpha = 0.28f), radius = 8.dp.toPx(), center = pt)
            drawCircle(color = Color.White, radius = 4.6.dp.toPx(), center = pt)
            drawCircle(color = accentColor, radius = 3.dp.toPx(), center = pt)
        }
    }
}

/**
 * Confetti-free radial metallic "bullion spark" burst triggered on Save or Full Paid settlement.
 */
@Composable
fun BullionSparkBurst(
    triggerKey: Int,
    color: Color = Color(0xFF10B981),
    modifier: Modifier = Modifier,
    size: Dp = 84.dp
) {
    val reduceMotion = rememberReduceMotion()
    if (reduceMotion || triggerKey <= 0) return

    val anim = remember { Animatable(0f) }
    LaunchedEffect(triggerKey) {
        anim.snapTo(0f)
        anim.animateTo(1f, animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing))
    }

    val progress = anim.value
    if (progress <= 0f || progress >= 1f) return

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val maxR = this.size.minDimension * 0.48f
        val rays = 8
        val alpha = (1f - progress).coerceIn(0f, 1f)
        val innerR = maxR * (0.36f + progress * 0.34f)
        val outerR = maxR * (0.56f + progress * 0.42f)

        for (i in 0 until rays) {
            val angle = (i * (360f / rays) + 12f) * (PI / 180.0)
            drawLine(
                color = if (i % 2 == 0) color.clayLighten(0.35f).copy(alpha = alpha) else Color(0xFFFFE066).copy(alpha = alpha),
                start = Offset((cx + cos(angle) * innerR).toFloat(), (cy + sin(angle) * innerR).toFloat()),
                end = Offset((cx + cos(angle) * outerR).toFloat(), (cy + sin(angle) * outerR).toFloat()),
                strokeWidth = (2.8.dp.toPx() * (1f - progress * 0.5f)).coerceAtLeast(1f),
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Animated icon that morphs into a drawn vector checkmark path when `checked` becomes true.
 */
@Composable
fun MorphingCheckIcon(
    checked: Boolean,
    idleIcon: ImageVector,
    tint: Color = Color.White,
    size: Dp = 19.dp,
    contentDescription: String? = null
) {
    val drawProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "morph_check"
    )

    if (!checked && drawProgress <= 0.05f) {
        Icon(idleIcon, contentDescription, tint = tint, modifier = Modifier.size(size))
    } else {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val fullPath = Path().apply {
                moveTo(w * 0.18f, h * 0.54f)
                lineTo(w * 0.41f, h * 0.76f)
                lineTo(w * 0.84f, h * 0.28f)
            }
            val pm = PathMeasure()
            pm.setPath(fullPath, false)
            val seg = Path()
            pm.getSegment(0f, pm.length * drawProgress.coerceIn(0f, 1f), seg, true)
            drawPath(
                path = seg,
                color = tint,
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

/**
 * Geometry-matched metallic skeleton shimmer placeholder for initial loads or PDF generation.
 */
@Composable
fun SkeletonShimmerBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp
) {
    val p = LocalAssayPalette.current
    val reduceMotion = rememberReduceMotion()
    val base = if (p.isDark) Color(0xFF1F2A3A) else Color(0xFFDCE4EF)
    val highlight = if (p.isDark) Color(0xFF33435A) else Color(0xFFF4F7FC)

    val offset = if (reduceMotion) {
        0.5f
    } else {
        val t = rememberInfiniteTransition(label = "skeleton_shimmer")
        val f by t.animateFloat(
            initialValue = -0.5f,
            targetValue = 1.5f,
            animationSpec = infiniteRepeatable(tween(1250, easing = LinearEasing)),
            label = "skeleton_pos"
        )
        f
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.linearGradient(
                    colors = listOf(base, highlight, base),
                    start = Offset(offset * 300f, 0f),
                    end = Offset((offset + 0.6f) * 300f, 120f)
                )
            )
    )
}

/**
 * Smooth damped-spring sliding pill tab selector matching the 3D claymorphic surface kit.
 */
@Composable
fun SpringPillTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = Color(0xFF1565F5)
) {
    if (tabs.isEmpty()) return
    val p = LocalAssayPalette.current
    val haptics = rememberLabHaptics()
    val audio = rememberLabAudio()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .claySurface(
                cornerRadius = 15.dp,
                topColor = p.wellTop,
                bottomColor = p.wellBottom,
                highlightColor = if (p.isDark) Color(0x14FFFFFF) else Color(0xAAFFFFFF),
                bevelBottomColor = if (p.isDark) Color(0x88000000) else Color(0xFFBDCAD9),
                elevation = 2.dp,
                rimWidth = 1.dp
            )
            .padding(4.dp)
    ) {
        val tabWidth = maxWidth / tabs.size
        val indicatorOffset by animateDpAsState(
            targetValue = tabWidth * selectedIndex.coerceIn(0, tabs.lastIndex),
            animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
            label = "pill_indicator"
        )

        Box(
            modifier = Modifier
                .offset { IntOffset(indicatorOffset.roundToPx(), 0) }
                .width(tabWidth)
                .fillMaxHeight()
                .claySurface(
                    cornerRadius = 11.dp,
                    topColor = activeColor.clayLighten(0.24f),
                    bottomColor = activeColor.clayDarken(0.20f),
                    highlightColor = Color.White.copy(alpha = 0.52f),
                    bevelBottomColor = activeColor.clayDarken(0.42f),
                    elevation = 5.dp,
                    shadowAmbient = activeColor.copy(alpha = 0.25f),
                    shadowSpot = activeColor.copy(alpha = 0.42f),
                    rimWidth = 1.1.dp
                )
        )

        Row(modifier = Modifier.fillMaxSize()) {
            tabs.forEachIndexed { idx, label ->
                val active = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            haptics.tick()
                            audio.navTick()
                            onSelected(idx)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
