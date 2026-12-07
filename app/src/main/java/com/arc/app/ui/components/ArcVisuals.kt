package com.arc.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arc.app.R
import com.arc.app.domain.StreakMilestone
import com.arc.app.ui.theme.LocalArcPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

fun formatDuration(seconds: Int): String {
    val mins = seconds / 60
    if (mins < 1) return "${seconds}s"
    val h = mins / 60
    val r = mins % 60
    return when {
        h > 0 && r > 0 -> "${h}h ${r}m"
        h > 0 -> "${h}h"
        else -> "$mins min"
    }
}

fun greetingForHour(hour: Int): String = when {
    hour in 5..6 -> "Good dawn"
    hour in 7..11 -> "Good morning"
    hour in 12..16 -> "Good afternoon"
    hour in 17..19 -> "Good evening"
    hour >= 20 -> "Good night"
    else -> "Midnight"
}

@Composable
fun ArcCard(
    modifier: Modifier = Modifier,
    padding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalArcPalette.current
    val isWinterNoel = p.bg == Color(0xFF0E1B18)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(18.dp),
        color = p.card,
        border = BorderStroke(1.dp, if (isWinterNoel) Color(0x55E2F1F8) else p.line)
    ) {
        Box {
            Column(Modifier.padding(padding), content = content)
            if (isWinterNoel) {
                // Sculpted settled snow cap along the top edge of every card in Winter Noel
                Canvas(
                    Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .align(Alignment.TopCenter)
                ) {
                    val w = size.width
                    val h = size.height
                    val snowPath = Path().apply {
                        moveTo(w * 0.03f, 0f)
                        lineTo(w * 0.97f, 0f)
                        lineTo(w * 0.97f, h * 0.28f)
                        cubicTo(w * 0.86f, h * 0.95f, w * 0.76f, h * 0.15f, w * 0.62f, h * 0.75f)
                        cubicTo(w * 0.48f, h * 1.05f, w * 0.34f, h * 0.2f, w * 0.20f, h * 0.72f)
                        cubicTo(w * 0.12f, h * 0.95f, w * 0.06f, h * 0.55f, w * 0.03f, h * 0.25f)
                        close()
                    }
                    drawPath(snowPath, color = Color(0xFFF4FAFF).copy(alpha = 0.84f))
                }
            }
        }
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    val p = LocalArcPalette.current
    Text(
        text = text.uppercase(),
        color = p.mute,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.6.sp,
        modifier = modifier.padding(top = 14.dp, bottom = 6.dp, start = 2.dp)
    )
}

@Composable
fun HighContrastChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalArcPalette.current
    val bg = if (selected) p.ink else p.card
    val fg = if (selected) p.bg else p.mute
    val border = if (selected) p.ink else p.line
    Surface(
        modifier = modifier.clip(RoundedCornerShape(999.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Text(
            text = text,
            color = fg,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
        )
    }
}

/**
 * Animated Sun / Moon badge that reflects the 6 phases of the day on the user's phone.
 */
@Composable
fun AnimatedSkyBadge(hour: Int, modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "sky")
    val spin by inf.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(18_000, easing = LinearEasing)), label = "spin"
    )
    val bob by inf.animateFloat(
        initialValue = -2f, targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bob"
    )
    val twinkle by inf.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "twinkle"
    )
    val bgBrush = when {
        hour in 5..6 -> Brush.linearGradient(listOf(Color(0xFFFDE2B8), Color(0xFFF5A382)))
        hour in 7..11 -> Brush.linearGradient(listOf(Color(0xFFFFF1C1), Color(0xFFFFD27D)))
        hour in 12..16 -> Brush.linearGradient(listOf(Color(0xFFFFE49E), Color(0xFFFFA94D)))
        hour in 17..19 -> Brush.linearGradient(listOf(Color(0xFFF29F74), Color(0xFF6B5B95)))
        hour >= 20 -> Brush.linearGradient(listOf(Color(0xFF2C3554), Color(0xFF1A1F36)))
        else -> Brush.linearGradient(listOf(Color(0xFF17192B), Color(0xFF0B0D17)))
    }
    Box(
        modifier = modifier
            .size(46.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(bgBrush),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(34.dp)) {
            val c = Offset(size.width / 2f, size.height / 2f)
            when {
                hour in 5..6 -> { // Dawn rising sun
                    drawCircle(Color(0xFFFF9F43), radius = size.minDimension * 0.23f, center = Offset(c.x, c.y + 4.dp.toPx() + bob))
                    drawLine(Color(0xFF9A4A2E), Offset(4f, c.y + 7.dp.toPx()), Offset(size.width - 4f, c.y + 7.dp.toPx()), 2.2.dp.toPx(), StrokeCap.Round)
                }
                hour in 7..16 -> { // Morning / Afternoon radiant sun
                    val rayColor = if (hour < 12) Color(0xFFE67E22) else Color(0xFFD95D24)
                    val sunColor = if (hour < 12) Color(0xFFF59E0B) else Color(0xFFF97316)
                    if (hour >= 12) drawCircle(sunColor.copy(alpha = 0.25f), radius = size.minDimension * 0.36f + bob * 0.5f, center = c)
                    rotate(spin, pivot = c) {
                        for (i in 0 until 8) {
                            val a = i * (PI / 4.0)
                            val p1 = Offset(c.x + (cos(a) * size.minDimension * 0.30f).toFloat(), c.y + (sin(a) * size.minDimension * 0.30f).toFloat())
                            val p2 = Offset(c.x + (cos(a) * size.minDimension * 0.43f).toFloat(), c.y + (sin(a) * size.minDimension * 0.43f).toFloat())
                            drawLine(rayColor, p1, p2, 2.dp.toPx(), StrokeCap.Round)
                        }
                    }
                    drawCircle(sunColor, radius = size.minDimension * 0.21f, center = c)
                }
                hour in 17..19 -> { // Evening sunset
                    drawCircle(Color(0xFFFFF3C4).copy(alpha = twinkle.coerceIn(0f, 1f)), 2.dp.toPx(), Offset(size.width * 0.78f, size.height * 0.24f))
                    drawCircle(Color(0xFFFF7B54), radius = size.minDimension * 0.23f, center = Offset(c.x, c.y + 3.dp.toPx() + bob))
                    drawLine(Color(0xFF3D2C5E), Offset(4f, c.y + 6.5.dp.toPx()), Offset(size.width - 4f, c.y + 6.5.dp.toPx()), 2.2.dp.toPx(), StrokeCap.Round)
                }
                else -> { // Night & Midnight moon + twinkling stars
                    val moonColor = if (hour >= 20) Color(0xFFFDE68A) else Color(0xFFE0E7FF)
                    val maskColor = if (hour >= 20) Color(0xFF212844) else Color(0xFF101322)
                    if (hour < 5) drawCircle(Color(0xFF93C5FD).copy(alpha = 0.16f), size.minDimension * 0.35f, c)
                    rotate(bob * 3.5f, pivot = c) {
                        drawCircle(moonColor, size.minDimension * 0.27f, c)
                        drawCircle(maskColor, size.minDimension * 0.23f, Offset(c.x + 5.dp.toPx(), c.y - 3.dp.toPx()))
                    }
                    drawCircle(moonColor.copy(alpha = twinkle.coerceIn(0f, 1f)), 1.8.dp.toPx(), Offset(size.width * 0.78f, size.height * 0.25f))
                    drawCircle(moonColor.copy(alpha = (1.25f - twinkle).coerceIn(0f, 1f)), 1.3.dp.toPx(), Offset(size.width * 0.22f, size.height * 0.28f))
                }
            }
        }
    }
}

/**
 * Live flickering flame icon replacing static fire emojis.
 */
@Composable
fun LiveFlameIcon(size: Dp = 18.dp, modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "flame")
    val sway by inf.animateFloat(
        initialValue = -0.07f, targetValue = 0.07f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "sway"
    )
    val flicker by inf.animateFloat(
        initialValue = 0.90f, targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "flicker"
    )
    val sparkY by inf.animateFloat(
        initialValue = 0.35f, targetValue = 0.05f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing)), label = "spark"
    )
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawCircle(
            color = Color(0xFFFDE047).copy(alpha = (1f - (0.35f - sparkY) * 2.8f).coerceIn(0f, 1f)),
            radius = w * 0.06f,
            center = Offset(w * 0.65f, h * sparkY)
        )
        val outer = Path().apply {
            moveTo(w * 0.5f, h * 0.94f)
            cubicTo(w * 0.16f, h * 0.88f, w * 0.15f, h * 0.50f, w * (0.50f + sway), h * (0.10f * (2f - flicker)))
            cubicTo(w * 0.84f, h * 0.45f, w * 0.85f, h * 0.88f, w * 0.5f, h * 0.94f)
            close()
        }
        drawPath(outer, Brush.verticalGradient(listOf(Color(0xFFFB923C), Color(0xFFEA580C))))
        val inner = Path().apply {
            moveTo(w * 0.5f, h * 0.90f)
            cubicTo(w * 0.32f, h * 0.85f, w * 0.32f, h * 0.60f, w * (0.50f - sway * 0.6f), h * (0.38f * (2f - flicker)))
            cubicTo(w * 0.68f, h * 0.60f, w * 0.68f, h * 0.85f, w * 0.5f, h * 0.90f)
            close()
        }
        drawPath(inner, Color(0xFFFDE047))
    }
}

/**
 * Material-3-style animated flowing waveform progress bar with clean leading dot
 * and non-overlapping remaining track.
 */
@Composable
fun WavyProgressBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    trackColor: Color = LocalArcPalette.current.line,
    strokeWidth: Dp = 3.2.dp
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(clamped, tween(450, easing = FastOutSlowInEasing), label = "prog")
    val inf = rememberInfiniteTransition(label = "wave")
    val phase by inf.animateFloat(
        initialValue = 0f, targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing)), label = "phase"
    )

    Canvas(modifier.fillMaxWidth().height(12.dp)) {
        val midY = size.height / 2f
        val splitX = size.width * animatedProgress
        val gap = if (animatedProgress in 0.01f..0.99f) 7.dp.toPx() else 0f
        val trackStart = (splitX + gap).coerceAtMost(size.width)

        // Remaining muted straight track (ONLY after the wave, never overlapping behind it)
        if (animatedProgress < 0.995f) {
            drawLine(
                color = trackColor,
                start = Offset(trackStart, midY),
                end = Offset(size.width, midY),
                strokeWidth = 3.2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Flowing active sine wave
        if (animatedProgress > 0.005f) {
            val waveEnd = (splitX - if (animatedProgress < 0.995f) 3.dp.toPx() else 0f).coerceAtLeast(1f)
            val wavelength = 24.dp.toPx()
            val amp = 3.4.dp.toPx()
            val path = Path()
            var x = 0f
            var first = true
            while (x <= waveEnd) {
                val y = midY + sin((x / wavelength) * 2 * PI + phase).toFloat() * amp
                if (first) { path.moveTo(x, y); first = false } else path.lineTo(x, y)
                x += 2f
            }
            val endY = midY + sin((waveEnd / wavelength) * 2 * PI + phase).toFloat() * amp
            path.lineTo(waveEnd, endY)
            drawPath(path, color = color, style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round))

            // Crisp glowing leading dot
            if (animatedProgress < 0.995f) {
                drawCircle(color.copy(alpha = 0.28f), radius = 5.5.dp.toPx(), center = Offset(splitX, midY))
                drawCircle(color, radius = 3.2.dp.toPx(), center = Offset(splitX, midY))
            }
        }
    }
}

/**
 * Confetti paper-pop controller & overlay triggered whenever tasks/goals are marked done.
 */
class ConfettiController {
    var burstId by mutableLongStateOf(0L)
        private set
    var originFraction by mutableStateOf(Offset(0.5f, 0.42f))
        private set

    fun pop(fraction: Offset = Offset(0.5f, 0.42f)) {
        originFraction = fraction
        burstId = System.nanoTime()
    }
}

private data class ConfettiPiece(val angle: Float, val speed: Float, val size: Float, val color: Color, val spin: Float, val round: Boolean)

@Composable
fun ConfettiOverlay(controller: ConfettiController, modifier: Modifier = Modifier) {
    val burstId = controller.burstId
    if (burstId == 0L) return
    val progress = remember(burstId) { Animatable(0f) }
    val pieces = remember(burstId) {
        val cols = listOf(
            Color(0xFFF59E0B), Color(0xFFF97316), Color(0xFF10B981),
            Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFFF43F5E), Color(0xFFFDE047)
        )
        List(26) { i ->
            ConfettiPiece(
                angle = (2 * PI * i / 26.0).toFloat() + Random.nextFloat() * 0.4f,
                speed = 90f + Random.nextFloat() * 170f,
                size = 5f + Random.nextFloat() * 5f,
                color = cols[i % cols.size],
                spin = (Random.nextFloat() - 0.5f) * 520f,
                round = i % 3 == 0
            )
        }
    }
    LaunchedEffect(burstId) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(850, easing = FastOutSlowInEasing))
    }
    val t = progress.value
    if (t >= 0.99f) return

    Canvas(modifier.fillMaxSize()) {
        val ox = size.width * controller.originFraction.x
        val oy = size.height * controller.originFraction.y
        val alpha = (1f - t).coerceIn(0f, 1f)
        for (p in pieces) {
            val px = ox + cos(p.angle) * p.speed * t
            val py = oy + sin(p.angle) * p.speed * t + 110f * t * t - 36f * t
            rotate(p.spin * t, Offset(px, py)) {
                if (p.round) {
                    drawCircle(p.color.copy(alpha = alpha), p.size * 0.6f, Offset(px, py))
                } else {
                    drawRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(px - p.size / 2f, py - p.size * 0.35f),
                        size = androidx.compose.ui.geometry.Size(p.size, p.size * 0.7f)
                    )
                }
            }
        }
    }
}

/**
 * Living timepiece medallion with rotating sunburst rays, counter-rotating engraved dial ticks,
 * breathing aura, sapphire glass sheen, and floating brushed-metal crest.
 */
@Composable
fun LivingBadgeMedallion(
    milestone: StreakMilestone,
    size: Dp,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    val c1 = Color(milestone.primaryHex)
    val c2 = Color(milestone.secondaryHex)
    val trim = Color(milestone.trimHex)

    val inf = rememberInfiniteTransition(label = "med")
    val spin by inf.animateFloat(0f, 360f, infiniteRepeatable(tween(24_000, easing = LinearEasing)), label = "rays")
    val ringSpin by inf.animateFloat(360f, 0f, infiniteRepeatable(tween(36_000, easing = LinearEasing)), label = "ring")
    val floatY by inf.animateFloat(
        -3f, 3f, infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "float"
    )

    val drawableId = when (milestone.days) {
        14 -> R.drawable.badge_14
        28 -> R.drawable.badge_28
        60 -> R.drawable.badge_60
        180 -> R.drawable.badge_180
        else -> null
    }
    val grayFilter = remember { ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) }

    Box(
        modifier = modifier
            .size(size)
            .alpha(if (unlocked) 1f else 0.45f)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(c1.copy(alpha = 0.55f), c2.copy(alpha = 0.88f), Color(0xFF0E0F17))))
            .border(1.5.dp, if (unlocked) trim.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.25f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        // Rotating subtle sunburst rays + counter-rotating precision watch-dial ring
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            if (unlocked) {
                rotate(spin, center) {
                    val count = 12
                    for (i in 0 until count) {
                        val a = i * (360f / count)
                        drawArc(
                            color = trim.copy(alpha = 0.16f),
                            startAngle = a,
                            sweepAngle = 11f,
                            useCenter = true
                        )
                    }
                }
            }
            if (size >= 48.dp) {
                rotate(ringSpin, center) {
                    drawCircle(
                        color = trim.copy(alpha = 0.45f),
                        radius = this.size.minDimension * 0.43f,
                        style = Stroke(
                            width = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 8f))
                        )
                    )
                }
            }
        }

        // Floating brushed-metal crest
        Box(
            modifier = Modifier
                .fillMaxSize(0.78f)
                .graphicsLayer { translationY = if (unlocked) floatY else 0f },
            contentAlignment = Alignment.Center
        ) {
            if (drawableId != null) {
                Image(
                    painter = painterResource(drawableId),
                    contentDescription = milestone.badgeName,
                    contentScale = ContentScale.Fit,
                    colorFilter = if (unlocked) null else grayFilter,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                BrushedMetalCrestCanvas(milestone = milestone, unlocked = unlocked)
            }
        }

        // Subtle sapphire-glass sheen
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.22f), Color.Transparent, Color.Black.copy(alpha = 0.28f))))
        )
    }
}

@Composable
private fun BrushedMetalCrestCanvas(milestone: StreakMilestone, unlocked: Boolean) {
    val mt1 = if (unlocked) Color(milestone.trimHex) else Color(0xFFB0B4BC)
    val mt2 = if (unlocked) Color(milestone.primaryHex) else Color(0xFF7B808A)
    val mt3 = if (unlocked) Color(milestone.secondaryHex) else Color(0xFF454952)
    val en1 = if (unlocked) Color(milestone.secondaryHex).copy(alpha = 0.92f) else Color(0xFF333740)
    val en2 = Color(0xFF141218)

    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val metalBrush = Brush.linearGradient(listOf(mt1, mt2, mt3))
        val enamelBrush = Brush.linearGradient(listOf(en1, en2))

        val outer = Path().apply {
            moveTo(w * 0.18f, h * 0.12f)
            lineTo(w * 0.82f, h * 0.12f)
            lineTo(w * 0.82f, h * 0.68f)
            quadraticTo(w * 0.82f, h * 0.78f, w * 0.50f, h * 0.92f)
            quadraticTo(w * 0.18f, h * 0.78f, w * 0.18f, h * 0.68f)
            close()
        }
        drawPath(outer, metalBrush)

        val inner = Path().apply {
            moveTo(w * 0.24f, h * 0.17f)
            lineTo(w * 0.76f, h * 0.17f)
            lineTo(w * 0.76f, h * 0.65f)
            quadraticTo(w * 0.76f, h * 0.74f, w * 0.50f, h * 0.86f)
            quadraticTo(w * 0.24f, h * 0.74f, w * 0.24f, h * 0.65f)
            close()
        }
        drawPath(inner, enamelBrush)
        drawPath(inner, Color.White.copy(alpha = 0.22f), style = Stroke(width = 1.dp.toPx()))

        // Chamfered crossbar + finials
        drawLine(metalBrush, Offset(w * 0.10f, h * 0.29f), Offset(w * 0.90f, h * 0.29f), strokeWidth = h * 0.08f, cap = StrokeCap.Round)
        drawCircle(mt1, radius = w * 0.04f, center = Offset(w * 0.10f, h * 0.29f))
        drawCircle(mt1, radius = w * 0.04f, center = Offset(w * 0.90f, h * 0.29f))

        // Crisp center emblem (4-point compass spark / solar ring / bolt)
        val cx = w * 0.50f
        val cy = h * 0.58f
        if (milestone.days == 365) {
            drawCircle(metalBrush, radius = w * 0.17f, center = Offset(cx, cy), style = Stroke(width = 2.dp.toPx()))
            drawCircle(mt1, radius = w * 0.09f, center = Offset(cx, cy))
        } else {
            val star = Path().apply {
                moveTo(cx, cy - h * 0.19f)
                lineTo(cx + w * 0.055f, cy - h * 0.045f)
                lineTo(cx + w * 0.19f, cy)
                lineTo(cx + w * 0.055f, cy + h * 0.045f)
                lineTo(cx, cy + h * 0.19f)
                lineTo(cx - w * 0.055f, cy + h * 0.045f)
                lineTo(cx - w * 0.19f, cy)
                lineTo(cx - w * 0.055f, cy - h * 0.045f)
                close()
            }
            drawPath(star, Brush.linearGradient(listOf(Color(0xFFFFFBEB), mt1, mt2)))
        }
    }
}
