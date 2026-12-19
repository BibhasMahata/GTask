package com.arc.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlinx.coroutines.delay
import java.time.LocalTime
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class SnowFlake(
    var x: Float,
    var y: Float,
    val radius: Float,
    val speedY: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    val phase: Float,
    val alpha: Float
)

/**
 * Draws a natural multi-tiered evergreen pine tree silhouette (3 overlapping scalloped bough tiers + trunk)
 * rather than a flat triangle, with optional soft snow dusting on the top bough.
 */
private fun DrawScope.drawNaturalPine(
    cx: Float,
    baseY: Float,
    treeH: Float,
    color: Color,
    snowDustAlpha: Float = 0f,
    drawTrunk: Boolean = false
) {
    val topY = baseY - treeH
    val tier1W = treeH * 0.22f
    val tier2W = treeH * 0.34f
    val tier3W = treeH * 0.44f
    val t1Y = topY + treeH * 0.34f
    val t2Y = topY + treeH * 0.64f
    val t3Y = baseY - treeH * 0.06f

    if (drawTrunk) {
        val tw = (treeH * 0.075f).coerceAtLeast(4f)
        drawRect(
            color = color,
            topLeft = Offset(cx - tw / 2f, t3Y - 2f),
            size = Size(tw, baseY - t3Y + 4f)
        )
    }

    val pinePath = Path().apply {
        moveTo(cx, topY)
        // Right upper bough
        cubicTo(cx + tier1W * 0.35f, topY + treeH * 0.14f, cx + tier1W * 0.78f, t1Y - treeH * 0.06f, cx + tier1W, t1Y)
        lineTo(cx + tier1W * 0.52f, t1Y - treeH * 0.02f)
        // Right middle bough
        cubicTo(cx + tier2W * 0.56f, t1Y + treeH * 0.14f, cx + tier2W * 0.85f, t2Y - treeH * 0.06f, cx + tier2W, t2Y)
        lineTo(cx + tier2W * 0.58f, t2Y - treeH * 0.02f)
        // Right lower bough
        cubicTo(cx + tier3W * 0.68f, t2Y + treeH * 0.14f, cx + tier3W * 0.9f, t3Y - treeH * 0.06f, cx + tier3W, t3Y)
        // Scalloped bottom edge across to left
        lineTo(cx - tier3W, t3Y)
        // Left lower bough
        cubicTo(cx - tier3W * 0.9f, t3Y - treeH * 0.06f, cx - tier3W * 0.68f, t2Y + treeH * 0.14f, cx - tier2W * 0.58f, t2Y - treeH * 0.02f)
        lineTo(cx - tier2W, t2Y)
        // Left middle bough
        cubicTo(cx - tier2W * 0.85f, t2Y - treeH * 0.06f, cx - tier2W * 0.56f, t1Y + treeH * 0.14f, cx - tier1W * 0.52f, t1Y - treeH * 0.02f)
        lineTo(cx - tier1W, t1Y)
        // Left upper bough back to crown
        cubicTo(cx - tier1W * 0.78f, t1Y - treeH * 0.06f, cx - tier1W * 0.35f, topY + treeH * 0.14f, cx, topY)
        close()
    }
    drawPath(pinePath, color = color)

    if (snowDustAlpha > 0f) {
        val capPath = Path().apply {
            moveTo(cx, topY)
            cubicTo(cx + tier1W * 0.3f, topY + treeH * 0.11f, cx + tier1W * 0.62f, t1Y - treeH * 0.09f, cx + tier1W * 0.76f, t1Y - treeH * 0.04f)
            quadraticTo(cx, t1Y - treeH * 0.10f, cx - tier1W * 0.76f, t1Y - treeH * 0.04f)
            cubicTo(cx - tier1W * 0.62f, t1Y - treeH * 0.09f, cx - tier1W * 0.3f, topY + treeH * 0.11f, cx, topY)
            close()
        }
        drawPath(capPath, color = Color(0xFFDCF2EE).copy(alpha = snowDustAlpha))
    }
}

/**
 * Full-screen Winter Noel forest backdrop placed BEHIND screen content and strictly ABOVE
 * the bottom navigation bar so the 4 nav icons are never overlapped.
 */
@Composable
fun ChristmasForestBackdrop(modifier: Modifier = Modifier) {
    var twinkleTime by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    return@withFrameNanos
                }
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos
                twinkleTime += dt
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val t = twinkleTime

        // 1. Rich winter pine-night vertical sky gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF091513), Color(0xFF0E1F1C), Color(0xFF17332C)),
                startY = 0f,
                endY = h
            )
        )

        // 2. Soft moonlit mist glow in upper right + horizon mist
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFE2F4F0).copy(alpha = 0.12f), Color.Transparent),
                center = Offset(w * 0.82f, h * 0.09f),
                radius = w * 0.55f
            ),
            radius = w * 0.55f,
            center = Offset(w * 0.82f, h * 0.09f)
        )

        // 3. Distant snowy hill ridge
        val hillPath = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h - h * 0.14f)
            cubicTo(w * 0.28f, h - h * 0.21f, w * 0.62f, h - h * 0.11f, w, h - h * 0.16f)
            lineTo(w, h)
            close()
        }
        drawPath(hillPath, color = Color(0xFF16352D).copy(alpha = 0.62f))

        // 4. Back row natural multi-tiered evergreen pines (clearly visible with mist contrast)
        val backPines = listOf(
            Triple(0.13f, 0.22f, true),
            Triple(0.50f, 0.26f, true),
            Triple(0.87f, 0.23f, true)
        )
        backPines.forEach { (xFrac, hFrac, dusted) ->
            val cx = w * xFrac
            val th = h * hFrac
            drawNaturalPine(
                cx = cx,
                baseY = h - 4f,
                treeH = th,
                color = Color(0xFF1B4237).copy(alpha = 0.78f),
                snowDustAlpha = if (dusted) 0.22f else 0f,
                drawTrunk = false
            )
            val tw = (0.45f + 0.5f * sin(t * 2.2f + xFrac * 10f)).coerceIn(0.2f, 0.95f)
            drawCircle(Color(0xFFFDE68A).copy(alpha = tw), radius = 3.2f, center = Offset(cx, h - 4f - th))
        }

        // 5. Closer foreground multi-tiered evergreen pines with trunks & subtle fairy lights
        val frontPines = listOf(0.30f to 0.18f, 0.71f to 0.19f)
        frontPines.forEach { (xFrac, hFrac) ->
            val cx = w * xFrac
            val th = h * hFrac
            drawNaturalPine(
                cx = cx,
                baseY = h,
                treeH = th,
                color = Color(0xFF0E2620),
                snowDustAlpha = 0.14f,
                drawTrunk = true
            )
            val tw1 = (0.4f + 0.55f * sin(t * 2.9f + xFrac * 14f)).coerceIn(0.2f, 0.95f)
            val tw2 = (0.4f + 0.55f * sin(t * 2.4f + xFrac * 22f + 1.4f)).coerceIn(0.2f, 0.95f)
            drawCircle(Color(0xFFFDE68A).copy(alpha = tw1), radius = 2.8f, center = Offset(cx, h - th))
            drawCircle(Color(0xFFF87171).copy(alpha = tw2 * 0.85f), radius = 2.4f, center = Offset(cx - th * 0.10f, h - th * 0.52f))
            drawCircle(Color(0xFFF5C451).copy(alpha = tw1 * 0.85f), radius = 2.4f, center = Offset(cx + th * 0.12f, h - th * 0.34f))
        }

        // 6. Soft settled snow mounds along the horizon ground (strictly above bottom bar)
        val moundPath = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h - 18f)
            cubicTo(w * 0.25f, h - 32f, w * 0.55f, h - 10f, w * 0.82f, h - 24f)
            quadraticTo(w * 0.92f, h - 28f, w, h - 16f)
            lineTo(w, h)
            close()
        }
        drawPath(moundPath, color = Color(0xFFE8F6FA).copy(alpha = 0.24f))
    }
}

/**
 * Light, non-interactive foreground overlay for falling snowflakes & rare midnight Santa flyby ONLY.
 * Never blocks taps or covers bottom navigation icons.
 */
@Composable
fun ChristmasSnowAndSantaOverlay(modifier: Modifier = Modifier) {
    val flakes = remember {
        val rng = Random(20261225)
        List(40) {
            SnowFlake(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                radius = 1.5f + rng.nextFloat() * 3.0f,
                speedY = 0.032f + rng.nextFloat() * 0.052f,
                swayAmp = 0.008f + rng.nextFloat() * 0.016f,
                swayFreq = 0.8f + rng.nextFloat() * 1.4f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                alpha = 0.35f + rng.nextFloat() * 0.55f
            )
        }
    }

    var tickTime by remember { mutableFloatStateOf(0f) }
    var santaActive by remember { mutableStateOf(false) }
    var santaProgress by remember { mutableFloatStateOf(0f) }
    var lastSantaMillis by remember { mutableLongStateOf(0L) }

    // Rare midnight Santa check (strictly 23:00–02:59 local time, ~4% chance per minute, 45-min cooldown)
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            val hr = LocalTime.now().hour
            val isMidnightWindow = (hr >= 23 || hr <= 2)
            val now = System.currentTimeMillis()
            val cooldownOk = (now - lastSantaMillis) > 45L * 60L * 1000L
            if (isMidnightWindow && cooldownOk && !santaActive && Random.nextFloat() < 0.04f) {
                lastSantaMillis = now
                santaProgress = 0f
                santaActive = true
            }
        }
    }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    return@withFrameNanos
                }
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos
                tickTime += dt

                flakes.forEach { f ->
                    f.y += f.speedY * dt
                    if (f.y > 1.03f) {
                        f.y = -0.03f
                        f.x = (f.x + 0.17f) % 1f
                    }
                }

                if (santaActive) {
                    santaProgress += dt / 9.5f
                    if (santaProgress >= 1.15f) {
                        santaActive = false
                        santaProgress = 0f
                    }
                }
            }
        }
    }

    val p = com.arc.app.ui.theme.LocalArcPalette.current
    val flakeTint = if (p.isDark) Color.White else Color(0xFF0284C7)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val t = tickTime

        // Falling snowflakes (crisp white on dark skies, icy sky-blue on daytime winter frost)
        flakes.forEach { f ->
            val sx = ((f.x + sin(t * f.swayFreq + f.phase) * f.swayAmp) * w)
            val sy = f.y * h
            drawCircle(
                color = flakeTint.copy(alpha = if (p.isDark) f.alpha else (f.alpha * 0.65f)),
                radius = f.radius,
                center = Offset(sx, sy)
            )
        }

        // Rare Midnight Santa Sleigh & Reindeer Flyby
        if (santaActive) {
            val sx = -90f + (w + 220f) * santaProgress
            val sy = h * 0.14f + sin(santaProgress * PI.toFloat() * 2f) * 18f

            for (i in 1..6) {
                val tx = sx - i * 16f
                val ty = sy + sin((santaProgress * 12f) - i) * 4f
                drawCircle(
                    color = Color(0xFFFDE68A).copy(alpha = (0.55f - i * 0.08f).coerceAtLeast(0f)),
                    radius = (3.2f - i * 0.35f).coerceAtLeast(1f),
                    center = Offset(tx, ty)
                )
            }

            val sil = Color(0xFFE2E8F0).copy(alpha = 0.88f)
            drawLine(sil, Offset(sx - 18f, sy + 10f), Offset(sx + 14f, sy + 10f), strokeWidth = 2.4f, cap = StrokeCap.Round)
            drawLine(sil, Offset(sx - 12f, sy + 4f), Offset(sx + 10f, sy + 4f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawCircle(sil, radius = 4.5f, center = Offset(sx - 2f, sy - 4f))
            drawLine(sil.copy(alpha = 0.5f), Offset(sx + 12f, sy + 3f), Offset(sx + 54f, sy - 1f), strokeWidth = 1.2f)
            listOf(34f, 52f).forEach { rxOff ->
                val rx = sx + rxOff
                val ry = sy - 1f + sin(t * 9f + rxOff) * 2.2f
                drawLine(sil, Offset(rx - 5f, ry), Offset(rx + 5f, ry - 2f), strokeWidth = 3.2f, cap = StrokeCap.Round)
                drawCircle(sil, radius = 2.6f, center = Offset(rx + 6f, ry - 5f))
            }
            drawCircle(Color(0xFFEF4444), radius = 2.5f, center = Offset(sx + 61f, sy - 6f))
            drawCircle(Color(0xFFEF4444).copy(alpha = 0.35f), radius = 6f, center = Offset(sx + 61f, sy - 6f))
        }
    }
}

private data class RainDrop(
    var x: Float,
    var y: Float,
    val len: Float,
    val speed: Float,
    val alpha: Float
)

@Composable
fun MonsoonRainOverlay(modifier: Modifier = Modifier) {
    val rng = remember { Random(90210) }
    val drops = remember {
        List(44) {
            RainDrop(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                len = 0.022f + rng.nextFloat() * 0.026f,
                speed = 0.62f + rng.nextFloat() * 0.52f,
                alpha = 0.13f + rng.nextFloat() * 0.16f
            )
        }
    }
    var frameTick by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    return@withFrameNanos
                }
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos
                frameTick += dt
                drops.forEach { d ->
                    d.y += d.speed * dt
                    d.x -= 0.08f * dt
                    if (d.y > 1.05f) {
                        d.y = -0.05f
                        d.x = (d.x + 1.29f) % 1.08f
                    }
                }
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val _unused = frameTick
        drops.forEach { d ->
            val sx = d.x * w
            val sy = d.y * h
            drawLine(
                color = Color(0xFF7DD3FC).copy(alpha = d.alpha),
                start = Offset(sx, sy),
                end = Offset(sx - 6f, sy + d.len * h),
                strokeWidth = 1.6f,
                cap = StrokeCap.Round
            )
        }
    }
}

private data class AutumnLeaf(
    var x: Float,
    var y: Float,
    val sizePx: Float,
    val speedY: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    val phase: Float,
    val colorIndex: Int
)

@Composable
fun AutumnLeavesOverlay(modifier: Modifier = Modifier) {
    val rng = remember { Random(45112) }
    val leaves = remember {
        List(24) {
            AutumnLeaf(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                sizePx = 5.5f + rng.nextFloat() * 5.5f,
                speedY = 0.045f + rng.nextFloat() * 0.045f,
                swayAmp = 0.02f + rng.nextFloat() * 0.03f,
                swayFreq = 1.1f + rng.nextFloat() * 1.3f,
                phase = rng.nextFloat() * 6.28f,
                colorIndex = it % 3
            )
        }
    }
    var tickTime by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    return@withFrameNanos
                }
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos
                tickTime += dt
                leaves.forEach { lf ->
                    lf.y += lf.speedY * dt
                    if (lf.y > 1.04f) {
                        lf.y = -0.04f
                        lf.x = (lf.x + 0.23f) % 1f
                    }
                }
            }
        }
    }

    val leafColors = remember {
        listOf(
            Color(0xFFEA580C).copy(alpha = 0.34f),
            Color(0xFFF59E0B).copy(alpha = 0.30f),
            Color(0xFFB45309).copy(alpha = 0.34f)
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val t = tickTime
        leaves.forEach { lf ->
            val sx = ((lf.x + sin(t * lf.swayFreq + lf.phase) * lf.swayAmp) * w)
            val sy = lf.y * h
            val r = lf.sizePx
            val col = leafColors[lf.colorIndex]
            drawOval(
                color = col,
                topLeft = Offset(sx - r, sy - r * 0.55f),
                size = Size(r * 2f, r * 1.1f)
            )
        }
    }
}

@Composable
fun SpringPetalsOverlay(modifier: Modifier = Modifier) {
    val rng = remember { Random(77421) }
    val petals = remember {
        List(26) {
            AutumnLeaf(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                sizePx = 4.5f + rng.nextFloat() * 5.0f,
                speedY = 0.036f + rng.nextFloat() * 0.038f,
                swayAmp = 0.022f + rng.nextFloat() * 0.026f,
                swayFreq = 1.0f + rng.nextFloat() * 1.2f,
                phase = rng.nextFloat() * 6.28f,
                colorIndex = it % 3
            )
        }
    }
    var tickTime by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    return@withFrameNanos
                }
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos
                tickTime += dt
                petals.forEach { pt ->
                    pt.y += pt.speedY * dt
                    if (pt.y > 1.04f) {
                        pt.y = -0.04f
                        pt.x = (pt.x + 0.27f) % 1f
                    }
                }
            }
        }
    }

    val petalColors = remember {
        listOf(
            Color(0xFFF472B6).copy(alpha = 0.34f),
            Color(0xFFFBCFE8).copy(alpha = 0.44f),
            Color(0xFFEC4899).copy(alpha = 0.28f)
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val t = tickTime
        petals.forEach { pt ->
            val sx = ((pt.x + sin(t * pt.swayFreq + pt.phase) * pt.swayAmp) * w)
            val sy = pt.y * h
            val r = pt.sizePx
            drawOval(
                color = petalColors[pt.colorIndex],
                topLeft = Offset(sx - r, sy - r * 0.65f),
                size = Size(r * 2f, r * 1.3f)
            )
        }
    }
}

@Composable
fun SummerFirefliesOverlay(modifier: Modifier = Modifier) {
    val rng = remember { Random(31415) }
    val flies = remember {
        List(18) {
            SnowFlake(
                x = rng.nextFloat(),
                y = 0.15f + rng.nextFloat() * 0.78f,
                radius = 2.2f + rng.nextFloat() * 2.6f,
                speedY = 0.008f + rng.nextFloat() * 0.012f,
                swayAmp = 0.025f + rng.nextFloat() * 0.03f,
                swayFreq = 0.5f + rng.nextFloat() * 0.7f,
                phase = rng.nextFloat() * 6.28f,
                alpha = 0.22f + rng.nextFloat() * 0.32f
            )
        }
    }
    var tickTime by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    return@withFrameNanos
                }
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos
                tickTime += dt
                flies.forEach { f ->
                    f.y -= f.speedY * dt
                    if (f.y < 0.06f) f.y = 0.94f
                }
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val t = tickTime
        flies.forEach { f ->
            val sx = ((f.x + sin(t * f.swayFreq + f.phase) * f.swayAmp) * w)
            val sy = f.y * h
            val pulse = (0.35f + 0.65f * ((sin(t * 2.1f + f.phase) + 1f) * 0.5f)) * f.alpha
            drawCircle(
                color = Color(0xFFFDE047).copy(alpha = pulse * 0.35f),
                radius = f.radius * 2.3f,
                center = Offset(sx, sy)
            )
            drawCircle(
                color = Color(0xFFFEF08A).copy(alpha = pulse),
                radius = f.radius,
                center = Offset(sx, sy)
            )
        }
    }
}
