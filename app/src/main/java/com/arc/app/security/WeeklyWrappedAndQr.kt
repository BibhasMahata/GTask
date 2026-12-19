package com.arc.app.security

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import androidx.compose.ui.graphics.toArgb
import com.arc.app.ui.theme.ArcPalette
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Generates high-DPI (1080×1350) Weekly "Study Wrapped" PNG share cards synced to the user's
 * active GTask theme palette, shared strictly via scoped FileProvider or saved to Photos.
 */
object WeeklyWrappedExporter {

    fun renderWeeklyWrappedBitmap(
        palette: ArcPalette,
        last7Days: List<Pair<LocalDate, Int>>,
        totalMinutes7d: Int,
        dailyGoalMinutes: Int,
        streakDays: Int,
        crestName: String,
        topSubject: String,
        topSubjectMinutes: Int,
        longestUnbrokenMinutes: Int,
        avgPickups: Float
    ): Bitmap {
        val w = 1080
        val h = 1350
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        val bg = palette.bg.toArgb()
        val card = palette.card.toArgb()
        val ink = palette.ink.toArgb()
        val mute = palette.mute.toArgb()
        val acc = palette.acc.toArgb()
        val accSoft = palette.accSoft.toArgb()
        val ok = palette.ok.toArgb()
        val okSoft = palette.okSoft.toArgb()
        val line = palette.line.toArgb()

        c.drawColor(bg)

        // Outer Ambient Gradient Backdrop
        val backdropPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            isDither = true
            shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), card, bg, Shader.TileMode.CLAMP)
        }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), backdropPaint)

        // Main Framed Wrapped Card
        val shell = RectF(64f, 68f, w - 64f, h - 68f)
        c.drawRoundRect(shell, 54f, 54f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = card })
        c.drawRoundRect(
            shell, 54f, 54f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = acc
                style = Paint.Style.STROKE
                strokeWidth = 3.5f
            }
        )

        val padX = 122f
        val rightX = w - 122f

        // Header Kicker + Date Range
        val kickerTp = tp(acc, 25f, bold = true).apply { letterSpacing = 0.10f }
        c.drawText("GTASK · WEEKLY STUDY WRAPPED", padX, 154f, kickerTp)

        val rangeStr = if (last7Days.size >= 2) {
            val fmt = DateTimeFormatter.ofPattern("MMM d", Locale.US)
            "${last7Days.first().first.format(fmt)} – ${last7Days.last().first.format(fmt)}"
        } else LocalDate.now().toString()
        val dateTp = tp(mute, 25f, bold = false, align = Paint.Align.RIGHT)
        c.drawText(rangeStr, rightX, 154f, dateTp)

        // Hero Focused Hours
        val heroStr = formatHm(totalMinutes7d)
        val heroTp = tp(ink, 96f, bold = true)
        c.drawText(heroStr, padX, 276f, heroTp)

        val avgPerDay = String.format(Locale.US, "Focused this week · %.1fh / day avg", (totalMinutes7d / 60f) / 7f)
        c.drawText(avgPerDay, padX, 326f, tp(mute, 29f, bold = false))

        // Streak & Crest Pill Row
        val streakPillText = "🔥 ${streakDays}-Day Streak  ·  ✦ $crestName"
        val pillTp = tp(ok, 27f, bold = true)
        val pillW = (pillTp.measureText(streakPillText) + 56f).coerceAtMost(rightX - padX)
        val pillRect = RectF(padX, 362f, padX + pillW, 424f)
        c.drawRoundRect(pillRect, 31f, 31f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = okSoft })
        c.drawText(
            ellipsize(streakPillText, pillTp, pillW - 40f),
            padX + 28f,
            pillRect.centerY() - (pillTp.descent() + pillTp.ascent()) / 2f,
            pillTp
        )

        // 7-Day Bar Chart Stage
        val chartBox = RectF(padX, 466f, rightX, 860f)
        c.drawRoundRect(
            chartBox, 36f, 36f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(if (palette.isDark) 0xFFFFFFFF.toInt() else ink, 14)
            }
        )

        val goalShort = when {
            dailyGoalMinutes % 60 == 0 -> "${dailyGoalMinutes / 60}H"
            dailyGoalMinutes > 60 -> String.format(Locale.US, "%.1fH", dailyGoalMinutes / 60f)
            else -> "${dailyGoalMinutes}M"
        }
        val chartTitleTp = tp(mute, 23f, bold = true).apply { letterSpacing = 0.06f }
        c.drawText("7-DAY RHYTHM (GOAL $goalShort/DAY)", chartBox.left + 36f, chartBox.top + 52f, chartTitleTp)

        val maxM = max(max(dailyGoalMinutes, 120), (last7Days.maxOfOrNull { it.second } ?: 0) + 25)
        val barTop = chartBox.top + 92f
        val barBot = chartBox.bottom - 68f
        val barH = barBot - barTop
        val colW = (chartBox.width() - 72f) / 7f
        val barW = 46f

        last7Days.forEachIndexed { idx, (date, mins) ->
            val cx = chartBox.left + 36f + colW * (idx + 0.5f)
            val tr = RectF(cx - barW / 2f, barTop, cx + barW / 2f, barBot)
            c.drawRoundRect(
                tr, 23f, 23f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = withAlpha(if (palette.isDark) 0xFFFFFFFF.toInt() else ink, 18)
                }
            )
            if (mins > 0) {
                val fillH = max(barW, barH * (mins.toFloat() / maxM.toFloat()).coerceIn(0.08f, 1f))
                val fr = RectF(tr.left, barBot - fillH, tr.right, barBot)
                val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(0f, fr.top, 0f, fr.bottom, ok, acc, Shader.TileMode.CLAMP)
                }
                c.drawRoundRect(fr, 23f, 23f, bp)
            }
            val dayLbl = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.US).take(3)
            val isLast = idx == last7Days.lastIndex
            val dTp = tp(if (isLast) acc else mute, 24f, bold = isLast, align = Paint.Align.CENTER)
            c.drawText(dayLbl, cx, chartBox.bottom - 24f, dTp)
        }

        // Bottom 2 Stat Tiles: Top Subject & Pick-Up Discipline
        val tileTop = 898f
        val tileBot = 1136f
        val gap = 28f
        val tileW = (rightX - padX - gap) / 2f

        val t1 = RectF(padX, tileTop, padX + tileW, tileBot)
        val t2 = RectF(padX + tileW + gap, tileTop, rightX, tileBot)

        listOf(t1, t2).forEach { r ->
            c.drawRoundRect(r, 32f, 32f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accSoft })
            c.drawRoundRect(
                r, 32f, 32f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = line
                    style = Paint.Style.STROKE
                    strokeWidth = 2f
                }
            )
        }

        // Tile 1: Top Subject
        c.drawText("TOP SUBJECT", t1.left + 32f, t1.top + 54f, tp(acc, 22f, bold = true))
        val subjTp = tp(ink, 36f, bold = true)
        c.drawText(ellipsize(topSubject.ifBlank { "Deep Focus" }, subjTp, t1.width() - 64f), t1.left + 32f, t1.top + 116f, subjTp)
        c.drawText("${formatHm(topSubjectMinutes)} logged", t1.left + 32f, t1.top + 168f, tp(mute, 26f, bold = false))

        // Tile 2: Pick-Up Discipline
        c.drawText("UNBROKEN FLOW", t2.left + 32f, t2.top + 54f, tp(ok, 22f, bold = true))
        c.drawText(formatHm(longestUnbrokenMinutes), t2.left + 32f, t2.top + 116f, tp(ink, 38f, bold = true))
        val pickupLabel = String.format(Locale.US, "%.1f avg pickups / session", avgPickups)
        c.drawText(ellipsize(pickupLabel, tp(mute, 25f, false), t2.width() - 64f), t2.left + 32f, t2.top + 168f, tp(mute, 25f, bold = false))

        // Footer watermark
        c.drawLine(padX, 1184f, rightX, 1184f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = line; strokeWidth = 2f })
        c.drawText("GTask · Calm Offline-First Study Planner & Flip-to-Focus", padX, 1236f, tp(mute, 24f, bold = true))

        return bmp
    }

    fun shareWrapped(context: Context, bitmap: Bitmap, streakDays: Int, totalMinutes7d: Int): Boolean {
        val caption = "My GTask Weekly Study Wrapped: ${formatHm(totalMinutes7d)} focused · 🔥 ${streakDays}-day streak!"
        return StreakCardExporter.sharePass(context, bitmap, caption)
    }

    private fun formatHm(mins: Int): String {
        val safe = mins.coerceAtLeast(0)
        val h = safe / 60
        val m = safe % 60
        return when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0 -> "${h}h"
            else -> "${m}m"
        }
    }

    private fun withAlpha(argb: Int, alpha: Int): Int =
        (argb and 0x00FFFFFF) or ((alpha.coerceIn(0, 255)) shl 24)

    private fun tp(
        colorArgb: Int,
        sizePx: Float,
        bold: Boolean,
        align: Paint.Align = Paint.Align.LEFT
    ): TextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
        color = colorArgb
        textSize = sizePx
        textAlign = align
        typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
    }

    private fun ellipsize(text: String, paint: TextPaint, maxW: Float): String =
        TextUtils.ellipsize(text, paint, maxW.coerceAtLeast(20f), TextUtils.TruncateAt.END).toString()
}

/**
 * Pure-Kotlin ISO/IEC 18004 QR Code Matrix Generator (Byte Mode, ECC Level L, Versions 1..13).
 * Renders standard camera-scannable QR codes 100% offline with zero external dependencies.
 */
object QrMatrixGenerator {
    // Version 1..13 total codewords & ECC Level-L block tables: (totalDataCodewords, ecCodewordsPerBlock, numBlocks1, dataPerBlock1, numBlocks2, dataPerBlock2)
    private data class VerSpec(
        val ver: Int,
        val dataBytes: Int,
        val ecPerBlock: Int,
        val b1Count: Int,
        val b1Data: Int,
        val b2Count: Int = 0,
        val b2Data: Int = 0,
        val alignCenters: IntArray = intArrayOf()
    )

    private val SPECS = listOf(
        VerSpec(1, 19, 7, 1, 19),
        VerSpec(2, 34, 10, 1, 34, alignCenters = intArrayOf(6, 18)),
        VerSpec(3, 55, 15, 1, 55, alignCenters = intArrayOf(6, 22)),
        VerSpec(4, 80, 20, 1, 80, alignCenters = intArrayOf(6, 26)),
        VerSpec(5, 108, 26, 1, 108, alignCenters = intArrayOf(6, 30)),
        VerSpec(6, 136, 18, 2, 68, alignCenters = intArrayOf(6, 34)),
        VerSpec(7, 156, 20, 2, 78, alignCenters = intArrayOf(6, 22, 38)),
        VerSpec(8, 194, 24, 2, 97, alignCenters = intArrayOf(6, 24, 42)),
        VerSpec(9, 232, 30, 2, 116, alignCenters = intArrayOf(6, 26, 46)),
        VerSpec(10, 274, 18, 2, 68, 2, 69, intArrayOf(6, 28, 50)),
        VerSpec(11, 324, 20, 4, 81, alignCenters = intArrayOf(6, 30, 54)),
        VerSpec(12, 370, 24, 2, 92, 2, 93, intArrayOf(6, 32, 58)),
        VerSpec(13, 428, 26, 4, 107, alignCenters = intArrayOf(6, 34, 62)),
        VerSpec(14, 461, 30, 3, 115, 1, 116, intArrayOf(6, 26, 46, 66)),
        VerSpec(15, 523, 22, 5, 87, 1, 88, intArrayOf(6, 26, 48, 70)),
        VerSpec(16, 589, 24, 5, 98, 1, 99, intArrayOf(6, 26, 50, 74)),
        VerSpec(17, 647, 28, 1, 107, 5, 108, intArrayOf(6, 30, 54, 78)),
        VerSpec(18, 721, 30, 5, 120, 1, 121, intArrayOf(6, 30, 56, 82)),
        VerSpec(19, 795, 28, 3, 113, 4, 114, intArrayOf(6, 30, 58, 86)),
        VerSpec(20, 861, 28, 3, 107, 5, 108, intArrayOf(6, 34, 62, 90))
    )

    fun encodeToBitmap(payload: String, sizePx: Int = 520): Bitmap {
        val matrix = encode(payload.toByteArray(Charsets.UTF_8))
        val quiet = 3
        val modules = matrix.size + quiet * 2
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(0xFFFFFFFF.toInt())
        val cell = sizePx.toFloat() / modules.toFloat()
        val darkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0E1320.toInt() }
        for (y in matrix.indices) {
            for (x in matrix[y].indices) {
                if (matrix[y][x]) {
                    val l = (x + quiet) * cell
                    val t = (y + quiet) * cell
                    c.drawRect(l, t, l + cell + 0.4f, t + cell + 0.4f, darkPaint)
                }
            }
        }
        return bmp
    }

    fun encode(raw: ByteArray): Array<BooleanArray> {
        val maxCap = SPECS.last().dataBytes - 3
        require(raw.size <= maxCap) {
            "Sync bundle (${raw.size} bytes) exceeds offline QR capacity ($maxCap bytes) — use Export .gtask Bundle"
        }
        val data = raw
        val spec = SPECS.first { data.size + 3 <= it.dataBytes }
        val ver = spec.ver
        val size = ver * 4 + 17

        // 1. Pack Byte-mode bit stream
        val bits = ArrayList<Int>(spec.dataBytes * 8)
        fun pushBits(value: Int, count: Int) {
            for (i in count - 1 downTo 0) bits.add((value ushr i) and 1)
        }
        pushBits(0b0100, 4) // Byte mode
        pushBits(data.size, if (ver <= 9) 8 else 16)
        for (b in data) pushBits(b.toInt() and 0xFF, 8)
        val capBits = spec.dataBytes * 8
        pushBits(0, minOf(4, capBits - bits.size))
        while (bits.size % 8 != 0) bits.add(0)
        val padBytes = intArrayOf(0xEC, 0x11)
        var padIdx = 0
        while (bits.size < capBits) {
            pushBits(padBytes[padIdx % 2], 8)
            padIdx++
        }

        val dataCw = ByteArray(spec.dataBytes) { idx ->
            var v = 0
            for (b in 0..7) v = (v shl 1) or bits[idx * 8 + b]
            v.toByte()
        }

        // 2. Split into blocks & compute Reed-Solomon ECC
        val blocksData = ArrayList<ByteArray>()
        val blocksEc = ArrayList<ByteArray>()
        var offset = 0
        repeat(spec.b1Count) {
            val blk = dataCw.copyOfRange(offset, offset + spec.b1Data)
            offset += spec.b1Data
            blocksData.add(blk)
            blocksEc.add(rsComputeRemainder(blk, spec.ecPerBlock))
        }
        repeat(spec.b2Count) {
            val blk = dataCw.copyOfRange(offset, offset + spec.b2Data)
            offset += spec.b2Data
            blocksData.add(blk)
            blocksEc.add(rsComputeRemainder(blk, spec.ecPerBlock))
        }

        val interleaved = ArrayList<Int>()
        val maxDataLen = max(spec.b1Data, spec.b2Data)
        for (i in 0 until maxDataLen) {
            for (blk in blocksData) if (i < blk.size) interleaved.add(blk[i].toInt() and 0xFF)
        }
        for (i in 0 until spec.ecPerBlock) {
            for (ec in blocksEc) interleaved.add(ec[i].toInt() and 0xFF)
        }

        // 3. Build module grid & function patterns
        val modules = Array(size) { BooleanArray(size) }
        val isFunc = Array(size) { BooleanArray(size) }

        fun setFunc(x: Int, y: Int, dark: Boolean) {
            if (x in 0 until size && y in 0 until size) {
                modules[y][x] = dark
                isFunc[y][x] = true
            }
        }

        fun drawFinder(cx: Int, cy: Int) {
            for (dy in -4..4) {
                for (dx in -4..4) {
                    val dist = max(kotlin.math.abs(dx), kotlin.math.abs(dy))
                    setFunc(cx + dx, cy + dy, dist != 2 && dist != 4)
                }
            }
        }

        drawFinder(3, 3)
        drawFinder(size - 4, 3)
        drawFinder(3, size - 4)

        for (i in 0 until size) {
            if (!isFunc[6][i]) setFunc(i, 6, i % 2 == 0)
            if (!isFunc[i][6]) setFunc(6, i, i % 2 == 0)
        }

        val centers = spec.alignCenters
        for (cy in centers) {
            for (cx in centers) {
                if ((cx == 6 && cy == 6) || (cx == 6 && cy == size - 7) || (cx == size - 7 && cy == 6)) continue
                for (dy in -2..2) {
                    for (dx in -2..2) {
                        setFunc(cx + dx, cy + dy, max(kotlin.math.abs(dx), kotlin.math.abs(dy)) != 1)
                    }
                }
            }
        }

        // Reserve format bits & dark module
        for (i in 0..8) {
            if (i != 6) {
                setFunc(8, i, false)
                setFunc(i, 8, false)
            }
        }
        for (i in 0..7) {
            setFunc(size - 1 - i, 8, false)
            setFunc(8, size - 1 - i, false)
        }
        setFunc(8, size - 8, true)

        if (ver >= 7) {
            var rem = ver
            for (i in 0 until 12) rem = (rem shl 1) xor ((rem ushr 11) * 0x1F25)
            val vBits = (ver shl 12) or rem
            for (i in 0 until 18) {
                val bit = ((vBits ushr i) and 1) != 0
                val a = size - 11 + (i % 3)
                val b = i / 3
                setFunc(a, b, bit)
                setFunc(b, a, bit)
            }
        }

        // 4. Zigzag data placement
        var bitIdx = 0
        val totalBits = interleaved.size * 8
        var right = size - 1
        var upward = true
        while (right >= 1) {
            if (right == 6) right = 5
            for (vert in 0 until size) {
                val y = if (upward) size - 1 - vert else vert
                for (j in 0..1) {
                    val x = right - j
                    if (!isFunc[y][x]) {
                        val dark = if (bitIdx < totalBits) {
                            ((interleaved[bitIdx ushr 3] ushr (7 - (bitIdx and 7))) and 1) != 0
                        } else false
                        modules[y][x] = dark
                        bitIdx++
                    }
                }
            }
            upward = !upward
            right -= 2
        }

        // 5. Apply Mask 0 ((x + y) % 2 == 0) & write Format Info (Level L = 01, Mask 0 = 000)
        for (y in 0 until size) {
            for (x in 0 until size) {
                if (!isFunc[y][x] && (x + y) % 2 == 0) {
                    modules[y][x] = !modules[y][x]
                }
            }
        }

        val formatData = (0b01 shl 3) or 0b000
        var fRem = formatData
        for (i in 0 until 10) fRem = (fRem shl 1) xor ((fRem ushr 9) * 0x537)
        val fBits = ((formatData shl 10) or fRem) xor 0x5412

        for (i in 0..5) setFunc(8, i, ((fBits ushr i) and 1) != 0)
        setFunc(8, 7, ((fBits ushr 6) and 1) != 0)
        setFunc(8, 8, ((fBits ushr 7) and 1) != 0)
        setFunc(7, 8, ((fBits ushr 8) and 1) != 0)
        for (i in 9..14) setFunc(14 - i, 8, ((fBits ushr i) and 1) != 0)

        for (i in 0..7) setFunc(size - 1 - i, 8, ((fBits ushr i) and 1) != 0)
        for (i in 8..14) setFunc(8, size - 15 + i, ((fBits ushr i) and 1) != 0)
        setFunc(8, size - 8, true)

        return modules
    }

    private fun gfMul(x: Int, y: Int): Int {
        var res = 0
        var a = x
        var b = y
        for (i in 7 downTo 0) {
            res = (res shl 1) xor ((res ushr 7) * 0x11D)
            res = res xor (((b ushr i) and 1) * a)
        }
        return res
    }

    private fun rsComputeRemainder(data: ByteArray, degree: Int): ByteArray {
        val gen = ByteArray(degree)
        gen[degree - 1] = 1
        var root = 1
        for (i in 0 until degree) {
            for (j in 0 until degree) {
                gen[j] = (gfMul(gen[j].toInt() and 0xFF, root) xor (if (j + 1 < degree) (gen[j + 1].toInt() and 0xFF) else 0)).toByte()
            }
            root = gfMul(root, 0x02)
        }
        val res = ByteArray(degree)
        for (b in data) {
            val factor = (b.toInt() xor res[0].toInt()) and 0xFF
            System.arraycopy(res, 1, res, 0, degree - 1)
            res[degree - 1] = 0
            for (j in 0 until degree) {
                res[j] = (res[j].toInt() xor gfMul(gen[j].toInt() and 0xFF, factor)).toByte()
            }
        }
        return res
    }
}
