package com.chandilab.app.ui.components

import android.animation.ValueAnimator
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chandilab.app.domain.Formatters
import com.chandilab.app.domain.GrowthResult
import com.chandilab.app.domain.PaymentStatus
import com.chandilab.app.ui.theme.LocalAssayPalette
import com.chandilab.app.ui.theme.purityColor
import com.chandilab.app.ui.theme.purityShortLabel

fun dialPhoneNumber(context: Context, rawPhone: String) {
    val clean = rawPhone.filter { it.isDigit() || it == '+' }
    if (clean.isBlank()) return
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
    context.startActivity(intent)
}

/** Shifts a color cleanly toward bright sky-white for soft 3D top highlights. */
fun Color.clayLighten(fraction: Float): Color = lerp(this, Color.White, fraction.coerceIn(0f, 1f))

/** Shifts a color toward rich deep midnight-slate so 3D bottoms stay saturated rather than muddy. */
fun Color.clayDarken(fraction: Float): Color = lerp(this, Color(0xFF071226), fraction.coerceIn(0f, 1f))

/**
 * Reusable soft 3D claymorphic rounded-rectangle modifier.
 * Combines a floating colored drop shadow, vertical top-to-bottom cushion gradient,
 * luminous top specular bevel, and subtle shaded bottom thickness edge.
 */
fun Modifier.claySurface(
    cornerRadius: Dp,
    topColor: Color,
    bottomColor: Color,
    highlightColor: Color,
    bevelBottomColor: Color,
    elevation: Dp = 8.dp,
    shadowAmbient: Color = Color.Black.copy(alpha = 0.22f),
    shadowSpot: Color = Color.Black.copy(alpha = 0.30f),
    rimWidth: Dp = 1.4.dp
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
            ambientColor = shadowAmbient,
            spotColor = shadowSpot
        )
        .clip(shape)
        .drawBehind {
            val cr = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
            // 1. Puffy vertical gradient body
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(topColor, bottomColor)),
                cornerRadius = cr
            )
            // 2. Soft top dome gloss (echoes reference puffy sky squircle)
            drawRoundRect(
                brush = Brush.verticalGradient(
                    0.0f to Color.White.copy(alpha = 0.16f),
                    0.46f to Color.Transparent,
                    1.0f to Color.Black.copy(alpha = 0.08f)
                ),
                cornerRadius = cr
            )
            // 3. Soft inner bevel rim (bright highlight on top, deeper lip underneath)
            val strokePx = rimWidth.toPx()
            val inset = strokePx / 2f
            val innerSize = Size(size.width - strokePx, size.height - strokePx)
            val innerCr = CornerRadius((cornerRadius.toPx() - inset).coerceAtLeast(0f))
            drawRoundRect(
                brush = Brush.verticalGradient(
                    0.0f to highlightColor,
                    0.35f to highlightColor.copy(alpha = highlightColor.alpha * 0.28f),
                    0.68f to Color.Transparent,
                    1.0f to bevelBottomColor
                ),
                topLeft = Offset(inset, inset),
                size = innerSize,
                cornerRadius = innerCr,
                style = Stroke(width = strokePx)
            )
        }
}

/** Soft 3D puffy sphere/circle modifier for avatars, keypad buttons, and round badges. */
fun Modifier.clayCircleSurface(
    topColor: Color,
    bottomColor: Color,
    highlightColor: Color,
    bevelBottomColor: Color,
    elevation: Dp = 8.dp,
    shadowAmbient: Color = Color.Black.copy(alpha = 0.22f),
    shadowSpot: Color = Color.Black.copy(alpha = 0.30f),
    rimWidth: Dp = 1.4.dp
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = CircleShape,
        clip = false,
        ambientColor = shadowAmbient,
        spotColor = shadowSpot
    )
    .clip(CircleShape)
    .drawBehind {
        val r = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(topColor, bottomColor),
                center = Offset(size.width * 0.34f, size.height * 0.24f),
                radius = r * 1.45f
            ),
            radius = r,
            center = center
        )
        // Subtle glossy inner rim
        val strokePx = rimWidth.toPx()
        drawCircle(
            brush = Brush.verticalGradient(
                0.0f to highlightColor,
                0.38f to highlightColor.copy(alpha = highlightColor.alpha * 0.25f),
                0.70f to Color.Transparent,
                1.0f to bevelBottomColor
            ),
            radius = (r - strokePx / 2f).coerceAtLeast(0f),
            center = center,
            style = Stroke(width = strokePx)
        )
    }

/** Vibrant glossy 3D squircle icon container matching the reference clay icon style. */
@Composable
fun ClayIconBox(
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    cornerRadius: Dp = (size.value * 0.31f).dp,
    iconSize: Dp = (size.value * 0.50f).dp,
    iconTint: Color = Color.White,
    elevation: Dp = 8.dp,
    contentDescription: String? = null
) {
    val top = color.clayLighten(0.32f)
    val mid = color
    val bottom = color.clayDarken(0.28f)
    val shadowTone = color.clayDarken(0.40f)
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = elevation,
                shape = shape,
                clip = false,
                ambientColor = shadowTone.copy(alpha = 0.42f),
                spotColor = shadowTone.copy(alpha = 0.58f)
            )
            .clip(shape)
            .drawBehind {
                val cr = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0.0f to top,
                        0.48f to mid,
                        1.0f to bottom
                    ),
                    cornerRadius = cr
                )
                // Soft top glossy pillow sheen
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.42f), Color.Transparent),
                        center = Offset(this.size.width * 0.38f, this.size.height * 0.08f),
                        radius = this.size.maxDimension * 0.85f
                    ),
                    cornerRadius = cr
                )
                // Thick rounded bevel highlight + bottom lip shadow
                val strokePx = 1.6.dp.toPx()
                val inset = strokePx / 2f
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color.White.copy(alpha = 0.62f),
                        0.32f to Color.White.copy(alpha = 0.14f),
                        0.68f to Color.Transparent,
                        1.0f to color.clayDarken(0.55f).copy(alpha = 0.55f)
                    ),
                    topLeft = Offset(inset, inset),
                    size = Size(this.size.width - strokePx, this.size.height - strokePx),
                    cornerRadius = CornerRadius((cornerRadius.toPx() - inset).coerceAtLeast(0f)),
                    style = Stroke(width = strokePx)
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // Soft inner drop-shadow copy gives foreground glyph tactile 3D relief
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.Black.copy(alpha = 0.24f),
            modifier = Modifier
                .size(iconSize)
                .offset(y = (iconSize.value * 0.065f).dp)
        )
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/** Tactile 3D monogram badge (e.g. "Ag" silver emblem) in glossy squircle style. */
@Composable
fun ClayMonogramBox(
    text: String,
    topColor: Color,
    bottomColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    cornerRadius: Dp = 14.dp,
    elevation: Dp = 10.dp
) {
    val shape = RoundedCornerShape(cornerRadius)
    val shadowTone = bottomColor.clayDarken(0.35f)
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = elevation,
                shape = shape,
                clip = false,
                ambientColor = shadowTone.copy(alpha = 0.45f),
                spotColor = shadowTone.copy(alpha = 0.60f)
            )
            .clip(shape)
            .drawBehind {
                val cr = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(topColor, bottomColor)),
                    cornerRadius = cr
                )
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.36f), Color.Transparent),
                        center = Offset(this.size.width * 0.32f, this.size.height * 0.08f),
                        radius = this.size.maxDimension * 0.90f
                    ),
                    cornerRadius = cr
                )
                val strokePx = 1.6.dp.toPx()
                val inset = strokePx / 2f
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color.White.copy(alpha = 0.68f),
                        0.38f to Color.White.copy(alpha = 0.14f),
                        0.72f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.32f)
                    ),
                    topLeft = Offset(inset, inset),
                    size = Size(this.size.width - strokePx, this.size.height - strokePx),
                    cornerRadius = CornerRadius((cornerRadius.toPx() - inset).coerceAtLeast(0f)),
                    style = Stroke(width = strokePx)
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = (size.value * 0.39f).sp,
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.32f),
                    offset = Offset(0f, 3f),
                    blurRadius = 6f
                )
            ),
            color = textColor,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

/** Pressable puffy 3D square icon button (e.g., Call, WhatsApp, Add). */
@Composable
fun ClayActionIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    color: Color,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    cornerRadius: Dp = 14.dp,
    iconSize: Dp = 21.dp,
    iconTint: Color = Color.White
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.91f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "clay_icon_press"
    )
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .semantics { this.contentDescription = contentDescription }
    ) {
        ClayIconBox(
            icon = icon,
            color = color,
            size = size,
            cornerRadius = cornerRadius,
            iconSize = iconSize,
            iconTint = iconTint,
            elevation = if (pressed) 3.dp else 7.dp
        )
    }
}

/** Puffy 3D primary/accent pill or squircle button with tactile press bounce. */
@Composable
fun ClayButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF1565F5),
    contentColor: Color = Color.White,
    cornerRadius: Dp = 16.dp,
    elevation: Dp = 10.dp,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium),
        label = "clay_btn_press"
    )
    val base = if (enabled) color else color.copy(alpha = 0.45f)
    val top = base.clayLighten(0.26f)
    val bottom = base.clayDarken(0.25f)
    val shadowTone = base.clayDarken(0.45f)

    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .claySurface(
                cornerRadius = cornerRadius,
                topColor = top,
                bottomColor = bottom,
                highlightColor = Color.White.copy(alpha = if (enabled) 0.58f else 0.25f),
                bevelBottomColor = shadowTone.copy(alpha = if (enabled) 0.55f else 0.20f),
                elevation = if (!enabled) 0.dp else if (pressed) 3.dp else elevation,
                shadowAmbient = shadowTone.copy(alpha = 0.38f),
                shadowSpot = shadowTone.copy(alpha = 0.52f),
                rimWidth = 1.5.dp
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides if (enabled) contentColor else contentColor.copy(alpha = 0.7f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

/** Deep glossy 3D cushion container for hero metrics (Home summary, Sample purity, Live Touch). */
@Composable
fun ClayHeroBox(
    modifier: Modifier = Modifier,
    topColor: Color,
    midColor: Color = lerp(topColor, Color(0xFF0A2463), 0.38f),
    bottomColor: Color,
    cornerRadius: Dp = 24.dp,
    elevation: Dp = 14.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val shadowTone = bottomColor.clayDarken(0.45f)
    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                clip = false,
                ambientColor = shadowTone.copy(alpha = 0.42f),
                spotColor = shadowTone.copy(alpha = 0.58f)
            )
            .clip(shape)
            .drawBehind {
                val cr = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0.0f to topColor,
                        0.52f to midColor,
                        1.0f to bottomColor
                    ),
                    cornerRadius = cr
                )
                // Soft upper-left cushion glow
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(size.width * 0.22f, size.height * 0.04f),
                        radius = size.maxDimension * 0.78f
                    ),
                    cornerRadius = cr
                )
                // Soft sculpted inner bevel rim
                val strokePx = 1.8.dp.toPx()
                val inset = strokePx / 2f
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color.White.copy(alpha = 0.55f),
                        0.28f to Color.White.copy(alpha = 0.14f),
                        0.68f to Color.Transparent,
                        1.0f to bottomColor.clayDarken(0.55f).copy(alpha = 0.55f)
                    ),
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - strokePx, size.height - strokePx),
                    cornerRadius = CornerRadius((cornerRadius.toPx() - inset).coerceAtLeast(0f)),
                    style = Stroke(width = strokePx)
                )
            },
        content = content
    )
}

/** Tactile 3D recessed-trough pill / stepper button surface. */
@Composable
fun ClayCircleKey(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 66.dp,
    tint: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalAssayPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "clay_key_press"
    )
    val top = tint?.clayLighten(0.24f) ?: p.cardTop
    val bottom = tint?.clayDarken(0.22f) ?: p.cardBottom
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clayCircleSurface(
                topColor = top,
                bottomColor = bottom,
                highlightColor = if (tint != null) Color.White.copy(alpha = 0.58f) else p.cardHighlight,
                bevelBottomColor = if (tint != null) tint.clayDarken(0.45f) else p.cardBevelBottom,
                elevation = if (pressed) 3.dp else 9.dp,
                shadowAmbient = p.shadowAmbient,
                shadowSpot = p.shadowSpot,
                rimWidth = 1.6.dp
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
fun CustomerAvatar(name: String, size: Dp = 44.dp, modifier: Modifier = Modifier) {
    val palette = LocalAssayPalette.current.avatarColors
    val initials = name.trim().split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "?" }
    val bg = palette[(name.hashCode() and 0x7FFFFFFF) % palette.size]
    val shadowTone = bg.clayDarken(0.42f)
    Box(
        modifier = modifier
            .size(size)
            .clayCircleSurface(
                topColor = bg.clayLighten(0.32f),
                bottomColor = bg.clayDarken(0.24f),
                highlightColor = Color.White.copy(alpha = 0.62f),
                bevelBottomColor = bg.clayDarken(0.48f).copy(alpha = 0.52f),
                elevation = 7.dp,
                shadowAmbient = shadowTone.copy(alpha = 0.36f),
                shadowSpot = shadowTone.copy(alpha = 0.48f),
                rimWidth = 1.5.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = Color.White,
            style = (if (size >= 44.dp) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelLarge).copy(
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.25f),
                    offset = Offset(0f, 2f),
                    blurRadius = 4f
                )
            ),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PurityBadge(purityPercent: Double, modifier: Modifier = Modifier) {
    val fg = purityColor(purityPercent)
    val band = purityShortLabel(purityPercent)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = Formatters.purity(purityPercent),
            color = fg,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Text(
            text = "· $band",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1
        )
    }
}

@Composable
fun PurityScaleBar(purityPercent: Double, modifier: Modifier = Modifier) {
    val p = LocalAssayPalette.current
    val anim by animateFloatAsState(
        targetValue = (purityPercent / 100.0).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(450),
        label = "purity_bar"
    )
    val fg = purityColor(purityPercent)
    Column(modifier = modifier.fillMaxWidth()) {
        // Recessed 3D trough track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(Brush.verticalGradient(listOf(p.wellTop, p.wellBottom)))
        ) {
            // Glossy 3D capsule fill
            Box(
                modifier = Modifier
                    .fillMaxWidth(anim.coerceAtLeast(if (purityPercent > 0) 0.03f else 0f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(5.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(fg.clayLighten(0.30f), fg, fg.clayDarken(0.18f))
                        )
                    )
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("0%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("80% Standard", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("92.5% Sterling", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("100%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun PaymentBadge(status: PaymentStatus, amountDue: Double, modifier: Modifier = Modifier) {
    val p = LocalAssayPalette.current
    val (label, fg) = when (status) {
        PaymentStatus.PAID -> "Paid" to p.purityGreen
        PaymentStatus.PARTIAL -> "Due ${Formatters.rupees(amountDue)}" to p.purityAmber
        PaymentStatus.PENDING -> "Due ${Formatters.rupees(amountDue)}" to p.purityRed
    }
    Text(
        text = label,
        color = fg,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        modifier = modifier
    )
}

@Composable
fun AssayCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    val p = LocalAssayPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.985f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "assay_card_press"
    )
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .claySurface(
                cornerRadius = 20.dp,
                topColor = p.cardTop,
                bottomColor = p.cardBottom,
                highlightColor = p.cardHighlight,
                bevelBottomColor = p.cardBevelBottom,
                elevation = if (pressed && onClick != null) 3.dp else if (p.isDark) 9.dp else 7.dp,
                shadowAmbient = p.shadowAmbient,
                shadowSpot = p.shadowSpot,
                rimWidth = 1.4.dp
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            )
    ) {
        content()
    }
}

@Composable
fun KpiTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    subtitle: String? = null,
    growth: GrowthResult? = null,
    icon: ImageVector? = null
) {
    val p = LocalAssayPalette.current
    AssayCard(modifier = modifier) {
        Column(modifier = Modifier.padding(13.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (icon != null) {
                    Spacer(Modifier.width(6.dp))
                    val iconAccent = if (valueColor == MaterialTheme.colorScheme.onSurface) {
                        MaterialTheme.colorScheme.primary
                    } else valueColor
                    ClayIconBox(
                        icon = icon,
                        color = if (p.isDark) iconAccent.clayDarken(0.18f) else iconAccent,
                        size = 28.dp,
                        cornerRadius = 9.dp,
                        iconSize = 15.dp,
                        elevation = 5.dp
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                color = valueColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (growth != null) {
                Spacer(Modifier.height(4.dp))
                val (gColor, gIcon) = when (growth) {
                    is GrowthResult.Percent -> if (growth.value >= 0) p.purityGreen to Icons.Default.ArrowUpward else p.purityRed to Icons.Default.ArrowDownward
                    GrowthResult.New -> MaterialTheme.colorScheme.primary to Icons.Default.ArrowUpward
                    GrowthResult.Flat -> MaterialTheme.colorScheme.onSurfaceVariant to null
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (gIcon != null) {
                        Icon(gIcon, null, tint = gColor, modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(2.dp))
                    }
                    Text("${Formatters.growthText(growth)} vs prev", style = MaterialTheme.typography.labelSmall, color = gColor)
                }
            } else if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) { Text(actionLabel, style = MaterialTheme.typography.labelLarge) }
        }
    }
}

@Composable
fun EmptyStateView(title: String, subtitle: String, icon: ImageVector = Icons.Default.Inbox, modifier: Modifier = Modifier) {
    val p = LocalAssayPalette.current
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 32.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ClayIconBox(
            icon = icon,
            color = if (p.isDark) Color(0xFF2563EB) else Color(0xFF2196F3),
            size = 68.dp,
            cornerRadius = 22.dp,
            iconSize = 34.dp,
            elevation = 12.dp
        )
        Spacer(Modifier.height(14.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Composable
fun ConfirmDialog(
    title: String, message: String, confirmText: String = "Delete",
    isDestructive: Boolean = true, onConfirm: () -> Unit, onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss, title = { Text(title) }, text = { Text(message) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = if (isDestructive) ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error) else ButtonDefaults.textButtonColors()
            ) {
                Text(confirmText, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SingleDatePickerModal(initialMillis: Long, onSelected: (Long) -> Unit, onDismiss: () -> Unit) {
    val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = { state.selectedDateMillis?.let(onSelected); onDismiss() }) { Text("Select date") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    ) { DatePicker(state = state) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangePickerModal(onRangeSelected: (Long, Long) -> Unit, onDismiss: () -> Unit) {
    val state = rememberDateRangePickerState()
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = state.selectedStartDateMillis != null && state.selectedEndDateMillis != null,
                onClick = {
                    val s = state.selectedStartDateMillis; val e = state.selectedEndDateMillis
                    if (s != null && e != null) onRangeSelected(s, e)
                    onDismiss()
                }
            ) { Text("Apply") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    ) { DateRangePicker(state = state, modifier = Modifier.height(460.dp)) }
}

/** Returns true when system animator duration scale is turned off (accessibility / battery saver). */
@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                !ValueAnimator.areAnimatorsEnabled()
            } else {
                Settings.Global.getFloat(
                    context.contentResolver,
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1f
                ) == 0f
            }
        } catch (_: Exception) {
            false
        }
    }
}

/** Contextual tactile feedback helper with safe API 24+ fallbacks. */
class LabHaptics(private val view: android.view.View) {
    fun tick() {
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }

    fun confirm() {
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.VIRTUAL_KEY
        }
        view.performHapticFeedback(code)
    }

    fun warning() {
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.REJECT
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        view.performHapticFeedback(code)
    }
}

@Composable
fun rememberLabHaptics(): LabHaptics {
    val view = LocalView.current
    return remember(view) { LabHaptics(view) }
}

/**
 * Smooth vertical odometer-style rollover text for numeric KPIs and purity figures.
 * Falls back to instant text swap when system reduced-motion is enabled.
 */
@Composable
fun OdometerText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineMedium,
    color: Color = MaterialTheme.colorScheme.onSurface,
    fontWeight: FontWeight = FontWeight.Bold,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis
) {
    val reduceMotion = rememberReduceMotion()
    if (reduceMotion) {
        Text(
            text = text,
            modifier = modifier,
            style = style,
            color = color,
            fontWeight = fontWeight,
            maxLines = maxLines,
            overflow = overflow
        )
    } else {
        AnimatedContent(
            targetState = text,
            modifier = modifier.clipToBounds(),
            transitionSpec = {
                val rising = targetState.length >= initialState.length && targetState >= initialState
                (slideInVertically(animationSpec = tween(220)) { h -> if (rising) h / 2 else -h / 2 } + fadeIn(tween(180))) togetherWith
                    (slideOutVertically(animationSpec = tween(200)) { h -> if (rising) -h / 2 else h / 2 } + fadeOut(tween(150)))
            },
            label = "odometer_text"
        ) { value ->
            Text(
                text = value,
                style = style,
                color = color,
                fontWeight = fontWeight,
                maxLines = maxLines,
                overflow = overflow
            )
        }
    }
}

/** Glossy 3D numbered squircle badge for multi-step form sections. */
@Composable
fun ClayStepBadge(
    step: String,
    color: Color = Color(0xFF1572F5),
    size: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    ClayMonogramBox(
        text = step,
        topColor = color.clayLighten(0.32f),
        bottomColor = color.clayDarken(0.24f),
        textColor = Color.White,
        size = size,
        cornerRadius = 9.dp,
        elevation = 5.dp,
        modifier = modifier
    )
}

/**
 * Reusable swipe-to-act list wrapper that snaps back cleanly after triggering
 * an instant action (e.g., Mark Paid, WhatsApp, Call, or Confirm Delete).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeActionRow(
    startIcon: ImageVector,
    startLabel: String,
    startColor: Color,
    onSwipeRight: (() -> Unit)?,
    endIcon: ImageVector,
    endLabel: String,
    endColor: Color,
    onSwipeLeft: (() -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    val haptics = rememberLabHaptics()
    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    if (onSwipeRight != null) {
                        haptics.confirm()
                        onSwipeRight()
                    }
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    if (onSwipeLeft != null) {
                        haptics.warning()
                        onSwipeLeft()
                    }
                    false
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    SwipeToDismissBox(
        state = state,
        modifier = modifier,
        enableDismissFromStartToEnd = onSwipeRight != null,
        enableDismissFromEndToStart = onSwipeLeft != null,
        backgroundContent = {
            val dir = state.dismissDirection
            val isStart = dir == SwipeToDismissBoxValue.StartToEnd && onSwipeRight != null
            val isEnd = dir == SwipeToDismissBoxValue.EndToStart && onSwipeLeft != null
            val bg = when {
                isStart -> startColor
                isEnd -> endColor
                else -> Color.Transparent
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(bg.copy(alpha = if (isStart || isEnd) 0.92f else 0f))
                    .padding(horizontal = 20.dp),
                contentAlignment = if (isStart) Alignment.CenterStart else Alignment.CenterEnd
            ) {
                if (isStart) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(startIcon, startLabel, tint = Color.White, modifier = Modifier.size(22.dp))
                        Text(startLabel, color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                } else if (isEnd) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(endLabel, color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Icon(endIcon, endLabel, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                }
            }
        },
        content = content
    )
}

