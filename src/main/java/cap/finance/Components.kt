package cap.finance

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

val FR: Locale = Locale.FRANCE
val monthTitle: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", FR)
val dayTitle: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE d MMMM", FR)
val shortDay: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM", FR)

fun cap(s: String) = s.replaceFirstChar { it.titlecase(FR) }
fun YearMonth.label() = cap(format(monthTitle))

fun euros(cents: Long, hidden: Boolean = false, sign: Boolean = false): String {
    if (hidden) return "••••"
    val f = NumberFormat.getCurrencyInstance(FR)
    f.minimumFractionDigits = if (cents % 100 == 0L) 0 else 2
    val text = f.format(BigDecimal.valueOf(cents, 2))
    return if (sign && cents > 0) "+$text" else text
}

@Composable
fun motion() = LocalExtra.current.motion

/** Montant qui défile jusqu’à sa valeur. */
@Composable
fun AnimatedMoney(
    cents: Long,
    hidden: Boolean,
    style: androidx.compose.ui.text.TextStyle,
    color: Color = Color.Unspecified,
    modifier: Modifier = Modifier,
    sign: Boolean = false,
) {
    val animate = motion()
    val anim = remember { Animatable(if (animate) 0f else cents.toFloat()) }
    LaunchedEffect(cents) {
        if (animate) anim.animateTo(cents.toFloat(), tween(700, easing = FastOutSlowInEasing)) else anim.snapTo(cents.toFloat())
    }
    val shown = if (anim.isRunning) Math.round(anim.value / 100.0) * 100 else cents
    Text(euros(shown, hidden, sign), style = style, color = color, modifier = modifier, maxLines = 1)
}

/** Carte de contenu standard. */
@Composable
fun Panel(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed && motion()) 0.98f else 1f, spring(stiffness = Spring.StiffnessMedium), label = "press")
    val haptic = LocalHapticFeedback.current
    Surface(
        modifier = modifier.fillMaxWidth().scale(scale),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp,
        shadowElevation = 1.dp,
    ) {
        Column(
            Modifier
                .then(if (onClick != null) Modifier.clickable(interactionSource = source, indication = androidx.compose.material3.ripple()) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onClick()
                } else Modifier)
                .padding(padding),
            content = content,
        )
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        if (action != null && onAction != null) TextButton(onClick = onAction) { Text(action) }
    }
}

@Composable
fun Muted(text: String, modifier: Modifier = Modifier, align: TextAlign? = null) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = LocalExtra.current.muted, modifier = modifier, textAlign = align)
}

/** Pastille ronde colorée avec l’émoji de la catégorie. */
@Composable
fun CategoryBadge(name: String, size: Dp = 42.dp) {
    val color = Categories.color(name)
    Box(
        Modifier.size(size).clip(CircleShape).background(color.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center,
    ) { Text(Categories.emoji(name), fontSize = (size.value * 0.46f).sp) }
}

/** Jauge horizontale animée. */
@Composable
fun Gauge(used: Long, total: Long, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary, height: Dp = 10.dp) {
    val ratio = if (total <= 0) 0f else (used.toFloat() / total).coerceIn(0f, 1f)
    val over = used > total && total > 0
    val target by animateFloatAsState(ratio, if (motion()) tween(900, easing = FastOutSlowInEasing) else tween(0), label = "gauge")
    val tint by animateColorAsState(if (over) LocalExtra.current.negative else color, label = "tint")
    val track = LocalExtra.current.track
    Canvas(modifier.fillMaxWidth().height(height)) {
        val r = size.height / 2
        drawRoundRect(track, cornerRadius = androidx.compose.ui.geometry.CornerRadius(r, r))
        if (target > 0f) drawRoundRect(
            tint, size = Size(size.width * target, size.height),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(r, r),
        )
    }
}

/** Anneau de répartition animé. */
@Composable
fun Donut(parts: List<Pair<Long, Color>>, modifier: Modifier = Modifier, thickness: Dp = 22.dp, selected: Int = -1, center: @Composable () -> Unit = {}) {
    val total = parts.sumOf { it.first }.coerceAtLeast(1)
    val key = parts.map { it.first }
    val progress = remember(key) { Animatable(0f) }
    val animate = motion()
    LaunchedEffect(key) { if (animate) progress.animateTo(1f, tween(1000, easing = FastOutSlowInEasing)) else progress.snapTo(1f) }
    val track = LocalExtra.current.track
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val stroke = thickness.toPx()
            val d = size.minDimension - stroke - 8.dp.toPx()
            val topLeft = Offset((size.width - d) / 2, (size.height - d) / 2)
            drawArc(track, 0f, 360f, false, topLeft, Size(d, d), style = Stroke(stroke))
            var start = -90f
            val sweepTotal = 360f * progress.value
            parts.forEachIndexed { i, (value, color) ->
                val sweep = sweepTotal * value / total
                val gap = if (parts.size > 1) 1.6f else 0f
                val extra = if (i == selected) 6.dp.toPx() else 0f
                if (sweep > gap) drawArc(
                    color, start + gap / 2, sweep - gap, false,
                    Offset(topLeft.x - extra / 2, topLeft.y - extra / 2), Size(d + extra, d + extra),
                    style = Stroke(stroke + extra, cap = StrokeCap.Butt),
                    alpha = if (selected < 0 || i == selected) 1f else 0.35f,
                )
                start += sweep
            }
        }
        center()
    }
}

/** Anneau de progression d’un objectif. */
@Composable
fun Ring(ratio: Float, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary, thickness: Dp = 10.dp, center: @Composable () -> Unit = {}) {
    val target by animateFloatAsState(ratio.coerceIn(0f, 1f), if (motion()) tween(1100, easing = FastOutSlowInEasing) else tween(0), label = "ring")
    val track = LocalExtra.current.track
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val stroke = thickness.toPx()
            val d = size.minDimension - stroke
            val tl = Offset((size.width - d) / 2, (size.height - d) / 2)
            drawArc(track, 0f, 360f, false, tl, Size(d, d), style = Stroke(stroke))
            drawArc(color, -90f, 360f * target, false, tl, Size(d, d), style = Stroke(stroke, cap = StrokeCap.Round))
        }
        center()
    }
}

/** Histogramme simple pour l’évolution mensuelle. */
@Composable
fun Bars(values: List<Pair<String, Long>>, highlight: Int, modifier: Modifier = Modifier, onPick: (Int) -> Unit = {}) {
    val max = values.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1
    val primary = MaterialTheme.colorScheme.primary
    val track = LocalExtra.current.track
    Row(modifier.fillMaxWidth().height(130.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
        values.forEachIndexed { i, (label, v) ->
            val h by animateFloatAsState((v.toFloat() / max).coerceIn(0.02f, 1f), if (motion()) tween(800, delayMillis = i * 60) else tween(0), label = "bar")
            Column(Modifier.weight(1f).clickable { onPick(i) }, horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.BottomCenter) {
                    Box(
                        Modifier.fillMaxWidth().fillMaxHeight(h).clip(RoundedCornerShape(8.dp))
                            .background(if (i == highlight) primary else primary.copy(alpha = 0.28f))
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(label, style = MaterialTheme.typography.bodySmall, color = if (i == highlight) primary else LocalExtra.current.muted, maxLines = 1)
            }
        }
    }
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    Button(
        onClick = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onClick() },
        modifier = modifier.height(52.dp), enabled = enabled, shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(horizontal = 18.dp),
    ) { Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis) }
}

@Composable
fun SoftButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    FilledTonalButton(
        onClick = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onClick() },
        modifier = modifier.height(52.dp), enabled = enabled, shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        colors = ButtonDefaults.filledTonalButtonColors(),
    ) { Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis) }
}

/** Ligne libellé / montant cliquable. */
@Composable
fun AmountLine(title: String, value: String, color: Color = MaterialTheme.colorScheme.onSurface, sub: String? = null, lead: @Composable (() -> Unit)? = null, onClick: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (lead != null) { lead(); Spacer(Modifier.width(12.dp)) }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = LocalExtra.current.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.SemiBold)
        if (onClick != null) Text("  ›", color = LocalExtra.current.muted)
    }
}

/** Petite étiquette d’alerte ou d’information. */
@Composable
fun Tag(text: String, color: Color, onClick: (() -> Unit)? = null) {
    Surface(
        shape = RoundedCornerShape(50), color = color.copy(alpha = 0.16f),
        modifier = if (onClick != null) Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onClick) else Modifier,
    ) {
        Text(text, color = color, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
    }
}

/** Fond dégradé de la carte principale, avec une houle discrète. */
fun heroBrush(start: Color, end: Color) = Brush.linearGradient(listOf(start, end), Offset.Zero, Offset(900f, 700f))

@Composable
fun RowScope.Metric(title: String, cents: Long, hidden: Boolean, onClick: () -> Unit) {
    Column(Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(8.dp)) {
        Text(title, color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.labelMedium)
        AnimatedMoney(cents, hidden, MaterialTheme.typography.titleLarge, Color.White)
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun segmentColors() = androidx.compose.material3.SegmentedButtonDefaults.colors(
    activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
    activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    inactiveContainerColor = MaterialTheme.colorScheme.surfaceContainer,
)
