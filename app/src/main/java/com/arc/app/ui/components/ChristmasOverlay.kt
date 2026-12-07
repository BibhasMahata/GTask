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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
 * Serene, non-interactive Christmas Winter overlay:
 * - Constant gentle snowflakes drifting downward with soft wind sway
 * - Soft frosted snowdrifts settling along the bottom edge
 * - Rare midnight-only (23:00–02:59) Santa sleigh & reindeer flyby with a 45-min cooldown
 */
@Composable
fun ChristmasSnowAndSantaOverlay(modifier: Modifier = Modifier) {
    val flakes = remember {
        val rng = Random(20261225)
        List(44) {
            SnowFlake(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                radius = 1.6f + rng.nextFloat() * 3.4f,
                speedY = 0.032f + rng.nextFloat() * 0.055f,
                swayAmp = 0.008f + rng.nextFloat() * 0.018f,
                swayFreq = 0.8f + rng.nextFloat() * 1.4f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                alpha = 0.35f + rng.nextFloat() * 0.55f
            )
        }
    }

    var tickTime by remember { mutableFloatStateOf(0f) }
    var driftHeightFrac by remember { mutableFloatStateOf(0.35f) } // grows gently to 1.0 as snow settles
    var santaActive by remember { mutableStateOf(false) }
    var santaProgress by remember { mutableFloatStateOf(0f) }
    var lastSantaMillis by remember { mutableLongStateOf(0L) }

    // Rare midnight Santa check (only between 23:00 and 02:59, ~4% chance per minute, 45-min cooldown)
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

    // 60fps animation loop for snow + settling + rare Santa glide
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
                        if (driftHeightFrac < 1f) {
                            driftHeightFrac = (driftHeightFrac + 0.0025f).coerceAtMost(1f)
                        }
                    }
                }

                if (santaActive) {
                    santaProgress += dt / 9.5f // graceful 9.5-second sky crossing
                    if (santaProgress >= 1.15f) {
                        santaActive = false
                        santaProgress = 0f
                    }
                }
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val t = tickTime

        // 1. Falling snowflakes
        flakes.forEach { f ->
            val sx = ((f.x + sin(t * f.swayFreq + f.phase) * f.swayAmp) * w)
            val sy = f.y * h
            drawCircle(
                color = Color.White.copy(alpha = f.alpha),
                radius = f.radius,
                center = Offset(sx, sy)
            )
        }

        // 1.5 Layered Christmas Pine Tree Silhouettes with warm twinkling lights along the lower horizon
        val backTrees = listOf(0.08f to 0.14f, 0.26f to 0.17f, 0.50f to 0.15f, 0.74f to 0.18f, 0.92f to 0.14f)
        backTrees.forEach { (cxFrac, heightFrac) ->
            val cx = w * cxFrac
            val treeH = h * heightFrac
            val halfW = treeH * 0.34f
            val treePath = Path().apply {
                moveTo(cx, h - treeH)
                lineTo(cx + halfW, h)
                lineTo(cx - halfW, h)
                close()
            }
            drawPath(treePath, color = Color(0xFF132822).copy(alpha = 0.42f))
            // Subtle warm star tip on each distant pine
            val twinkle = (0.45f + 0.45f * sin(t * 2.4f + cxFrac * 12f)).coerceIn(0.15f, 0.9f)
            drawCircle(Color(0xFFFDE68A).copy(alpha = twinkle * 0.65f), radius = 2.6f, center = Offset(cx, h - treeH))
        }
        val frontTrees = listOf(0.16f to 0.11f, 0.40f to 0.12f, 0.64f to 0.11f, 0.85f to 0.125f)
        frontTrees.forEach { (cxFrac, heightFrac) ->
            val cx = w * cxFrac
            val treeH = h * heightFrac
            val halfW = treeH * 0.38f
            val treePath = Path().apply {
                moveTo(cx, h - treeH)
                lineTo(cx + halfW, h)
                lineTo(cx - halfW, h)
                close()
            }
            drawPath(treePath, color = Color(0xFF0A1613).copy(alpha = 0.55f))
            val ornamentTwinkle = (0.4f + 0.5f * sin(t * 3.1f + cxFrac * 18f)).coerceIn(0.15f, 0.9f)
            drawCircle(Color(0xFFEF4444).copy(alpha = ornamentTwinkle * 0.55f), radius = 2.2f, center = Offset(cx - halfW * 0.2f, h - treeH * 0.48f))
            drawCircle(Color(0xFFF5C451).copy(alpha = ornamentTwinkle * 0.55f), radius = 2.2f, center = Offset(cx + halfW * 0.22f, h - treeH * 0.32f))
        }

        // 2. Soft settled snowdrifts along the bottom edge (tapered, never blocks touch)
        val maxDrift = 22f * driftHeightFrac
        val driftPath = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h - maxDrift * 0.65f)
            cubicTo(
                w * 0.22f, h - maxDrift * 1.25f,
                w * 0.42f, h - maxDrift * 0.25f,
                w * 0.64f, h - maxDrift * 0.95f
            )
            cubicTo(
                w * 0.80f, h - maxDrift * 1.35f,
                w * 0.92f, h - maxDrift * 0.5f,
                w, h - maxDrift * 0.85f
            )
            lineTo(w, h)
            close()
        }
        drawPath(
            path = driftPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFE8F4F8).copy(alpha = 0.28f),
                    Color.White.copy(alpha = 0.12f)
                ),
                startY = h - maxDrift * 1.4f,
                endY = h
            )
        )

        // 3. Rare Midnight Santa Sleigh & Reindeer Flyby
        if (santaActive) {
            val sx = -90f + (w + 220f) * santaProgress
            val sy = h * 0.14f + sin(santaProgress * PI.toFloat() * 2f) * 18f

            // Subtle golden stardust trail behind sleigh
            for (i in 1..6) {
                val tx = sx - i * 16f
                val ty = sy + sin((santaProgress * 12f) - i) * 4f
                drawCircle(
                    color = Color(0xFFFDE68A).copy(alpha = (0.55f - i * 0.08f).coerceAtLeast(0f)),
                    radius = (3.2f - i * 0.35f).coerceAtLeast(1f),
                    center = Offset(tx, ty)
                )
            }

            val sil = Color(0xFFE2E8F0).copy(alpha = 0.85f)
            // Sleigh runner & body
            drawLine(sil, Offset(sx - 18f, sy + 10f), Offset(sx + 14f, sy + 10f), strokeWidth = 2.4f, cap = StrokeCap.Round)
            drawLine(sil, Offset(sx - 12f, sy + 4f), Offset(sx + 10f, sy + 4f), strokeWidth = 5f, cap = StrokeCap.Round)
            // Santa silhouette
            drawCircle(sil, radius = 4.5f, center = Offset(sx - 2f, sy - 4f))
            // Reins to reindeer
            drawLine(sil.copy(alpha = 0.5f), Offset(sx + 12f, sy + 3f), Offset(sx + 54f, sy - 1f), strokeWidth = 1.2f)
            // 2 Reindeer silhouettes
            listOf(34f, 52f).forEach { rxOff ->
                val rx = sx + rxOff
                val ry = sy - 1f + sin(t * 9f + rxOff) * 2.2f
                drawLine(sil, Offset(rx - 5f, ry), Offset(rx + 5f, ry - 2f), strokeWidth = 3.2f, cap = StrokeCap.Round)
                drawCircle(sil, radius = 2.6f, center = Offset(rx + 6f, ry - 5f))
            }
            // Rudolph's tiny glowing red nose!
            drawCircle(Color(0xFFEF4444), radius = 2.5f, center = Offset(sx + 61f, sy - 6f))
            drawCircle(Color(0xFFEF4444).copy(alpha = 0.35f), radius = 6f, center = Offset(sx + 61f, sy - 6f))
        }
    }
}
