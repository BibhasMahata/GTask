package com.arc.app.security

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.text.TextPaint
import android.text.TextUtils
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import com.arc.app.BuildConfig
import com.arc.app.domain.ArcTask
import com.arc.app.domain.DistractionEvent
import com.arc.app.domain.RoadmapPlan
import com.arc.app.domain.StreakMilestones
import com.arc.app.domain.StreakShieldStatus
import com.arc.app.domain.StudyBuddy
import com.arc.app.domain.StudySession
import com.arc.app.domain.UserSettings
import com.arc.app.ui.theme.ArcPalette
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.URLDecoder
import java.net.URLEncoder
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Base64
import java.util.Locale
import kotlin.math.max

/**
 * Feature #11: Cross-platform offline Study Buddy QR codec (`GBUDDY1:<base64url>`).
 * Swaps ONLY nickname, streak, crest, 7-day daily minutes, and optional active subject —
 * zero tasks, notes, doubts, or cloud servers.
 */
object StudyBuddyCodec {
    private const val PREFIX = "GBUDDY1:"
    private const val SMART_BASE = "https://bibhasmahata.github.io/GTask/#buddy="
    private val ID_REGEX = Regex("^[A-Za-z0-9_-]{4,28}$")
    private val TOKEN_REGEX = Regex("GBUDDY1:[A-Za-z0-9_-]+")

    fun sliceUtf8Safe(input: String, maxBytes: Int): String {
        if (input.toByteArray(Charsets.UTF_8).size <= maxBytes) return input
        val sb = StringBuilder()
        var used = 0
        var i = 0
        while (i < input.length) {
            val cp = input.codePointAt(i)
            val chStr = String(Character.toChars(cp))
            val bLen = chStr.toByteArray(Charsets.UTF_8).size
            if (used + bLen > maxBytes) break
            sb.append(chStr)
            used += bLen
            i += Character.charCount(cp)
        }
        return sb.toString()
    }

    fun encodeBuddyCode(buddy: StudyBuddy): String {
        val safeId = if (ID_REGEX.matches(buddy.id)) buddy.id else "bd_anon"
        val d7Arr = JSONArray()
        val padded7 = (0 until 7).map { idx -> buddy.last7Minutes.getOrElse(idx) { 0 }.coerceIn(0, 1440) }
        padded7.forEach { d7Arr.put(it) }
        val obj = JSONObject().apply {
            put("v", 1)
            put("id", safeId)
            put("n", sliceUtf8Safe(buddy.name.trim().ifBlank { "Study Scholar" }, 28))
            put("st", buddy.streakDays.coerceIn(0, 9999))
            put("bs", max(buddy.streakDays, buddy.bestStreak).coerceIn(0, 9999))
            put("cr", sliceUtf8Safe(buddy.crest.trim().ifBlank { "Spark Starter" }, 32))
            put("tm", buddy.todayMinutes.coerceIn(0, 1440))
            put("wm", buddy.weekMinutes.coerceIn(0, 10080))
            put("d7", d7Arr)
            put("pu", buddy.purityPct.coerceIn(0, 100))
            put("sb", sliceUtf8Safe(buddy.subject.trim(), 28))
            put("ts", buddy.updatedMillis)
        }
        val b64 = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(obj.toString().toByteArray(Charsets.UTF_8))
        return "$PREFIX$b64"
    }

    fun buildSmartBuddyUrl(buddyCode: String): String = "$SMART_BASE$buddyCode"

    fun extractPayload(rawInput: String): String {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return ""
        val decoded = if (trimmed.contains("%3A", ignoreCase = true)) {
            runCatching { URLDecoder.decode(trimmed, "UTF-8") }.getOrDefault(trimmed)
        } else trimmed
        return TOKEN_REGEX.find(decoded)?.value ?: ""
    }

    fun decodeBuddyCode(rawInput: String): StudyBuddy {
        val token = extractPayload(rawInput)
        require(token.startsWith(PREFIX)) { "Expected a GBUDDY1:... Study Buddy QR code or link" }
        val b64 = token.removePrefix(PREFIX).trim()
        val jsonStr = runCatching {
            String(Base64.getUrlDecoder().decode(b64), Charsets.UTF_8)
        }.getOrElse {
            throw IllegalArgumentException("Invalid or corrupted Study Buddy QR code")
        }
        val obj = runCatching { JSONObject(jsonStr) }.getOrElse {
            throw IllegalArgumentException("Invalid Study Buddy JSON payload")
        }
        require(obj.optInt("v", 0) == 1) { "Unsupported Study Buddy QR version" }
        val name = obj.optString("n", "").trim().take(28)
        require(name.isNotEmpty()) { "Study Buddy card is missing a nickname" }

        val d7Json = obj.optJSONArray("d7")
        val d7 = (0 until 7).map { i ->
            (d7Json?.optInt(i, 0) ?: 0).coerceIn(0, 1440)
        }
        val rawId = obj.optString("id", "").trim()
        val safeId = if (ID_REGEX.matches(rawId)) {
            rawId
        } else {
            val fallback = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(name.lowercase(Locale.US).toByteArray(Charsets.UTF_8))
                .take(12)
            "bd_$fallback"
        }
        val st = obj.optInt("st", 0).coerceIn(0, 9999)
        val bs = max(st, obj.optInt("bs", st)).coerceIn(0, 9999)
        return StudyBuddy(
            id = safeId,
            name = name,
            streakDays = st,
            bestStreak = bs,
            crest = obj.optString("cr", "Spark Starter").trim().take(36).ifBlank { "Spark Starter" },
            todayMinutes = obj.optInt("tm", d7.last()).coerceIn(0, 1440),
            weekMinutes = obj.optInt("wm", d7.sum()).coerceIn(0, 10080),
            last7Minutes = d7,
            purityPct = obj.optInt("pu", 100).coerceIn(0, 100),
            subject = obj.optString("sb", "").trim().take(32),
            updatedMillis = System.currentTimeMillis()
        )
    }
}

/**
 * Feature #12: Instagram/WhatsApp Story-sized (1080×1920, 9:16) "Day X of [Course/Subject]"
 * organic progress cards.
 */
object StoryCardExporter {

    private data class StoryVibeColors(
        val bg1: Int,
        val bg2: Int,
        val cardFill: Int,
        val lineStroke: Int,
        val ink: Int,
        val mute: Int,
        val acc: Int,
        val ok: Int
    )

    fun renderStoryBitmap(
        palette: ArcPalette,
        dayNumber: Int,
        courseTitle: String,
        milestoneLine: String,
        vibe: Int,
        last7Days: List<Pair<LocalDate, Int>>,
        streakDays: Int,
        bestStreak: Int,
        crestName: String,
        dailyGoalMinutes: Int,
        purityPct: Int
    ): Bitmap {
        val w = 1080
        val h = 1920
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        val vc = when (vibe % 3) {
            1 -> StoryVibeColors(
                bg1 = Color.parseColor("#050505"),
                bg2 = Color.parseColor("#17130B"),
                cardFill = Color.argb(22, 217, 182, 107),
                lineStroke = Color.argb(85, 217, 182, 107),
                ink = Color.parseColor("#FAF6EC"),
                mute = Color.parseColor("#B6AC99"),
                acc = Color.parseColor("#EAB308"),
                ok = Color.parseColor("#4ADE80")
            )
            2 -> StoryVibeColors(
                bg1 = Color.parseColor("#070D1F"),
                bg2 = Color.parseColor("#1A1136"),
                cardFill = Color.argb(22, 56, 189, 248),
                lineStroke = Color.argb(76, 56, 189, 248),
                ink = Color.parseColor("#F0F9FF"),
                mute = Color.parseColor("#93B4D4"),
                acc = Color.parseColor("#38BDF8"),
                ok = Color.parseColor("#2DD4BF")
            )
            else -> StoryVibeColors(
                bg1 = if (palette.isDark) palette.bg.toArgb() else Color.parseColor("#0F172A"),
                bg2 = if (palette.isDark) palette.card.toArgb() else Color.parseColor("#1E293B"),
                cardFill = Color.argb(18, 255, 255, 255),
                lineStroke = Color.argb(46, 255, 255, 255),
                ink = Color.parseColor("#F8FAFC"),
                mute = Color.parseColor("#94A3B8"),
                acc = palette.acc.toArgb(),
                ok = palette.ok.toArgb()
            )
        }

        // Ambient vertical background + radial accent glow
        c.drawRect(
            0f, 0f, w.toFloat(), h.toFloat(),
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), vc.bg1, vc.bg2, Shader.TileMode.CLAMP)
            }
        )
        c.drawRect(
            0f, 0f, w.toFloat(), h.toFloat(),
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                val glowCol = (vc.acc and 0x00FFFFFF) or (0x44 shl 24)
                shader = RadialGradient(840f, 340f, 620f, glowCol, Color.TRANSPARENT, Shader.TileMode.CLAMP)
            }
        )

        // Framed 9:16 inner shell
        val shell = RectF(56f, 72f, w - 56f, h - 72f)
        c.drawRoundRect(shell, 56f, 56f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(108, 10, 14, 24) })
        c.drawRoundRect(
            shell, 56f, 56f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = vc.lineStroke
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
        )

        // Top pill + Today date
        val pill = RectF(112f, 136f, 558f, 192f)
        c.drawRoundRect(pill, 28f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = vc.cardFill })
        c.drawRoundRect(
            pill, 28f, 28f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = vc.lineStroke; style = Paint.Style.STROKE; strokeWidth = 1.5f }
        )
        c.drawText("✦ GTASK · DAILY PROOF OF WORK", 140f, 172f, tp(vc.acc, 22.5f, bold = true))

        val dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US))
        c.drawText(dateStr, 968f, 173f, tp(vc.mute, 25f, bold = true, align = Paint.Align.RIGHT))

        // Giant "Day X" Hero
        c.drawText("CONSISTENCY LOG", 116f, 304f, tp(vc.acc, 38f, bold = true).apply { letterSpacing = 0.08f })
        c.drawText("Day ${dayNumber.coerceAtLeast(1)}", 110f, 466f, tp(vc.ink, 162f, bold = true))

        // Wrapped "of [Course / Subject]"
        val coursePaint = tp(vc.acc, 58f, bold = true)
        val safeCourse = courseTitle.trim().ifBlank { "Deep Work" }
        val words = "of $safeCourse".split(Regex("\\s+"))
        var line = ""
        var ty = 556f
        var linesDrawn = 0
        for (word in words) {
            val test = if (line.isEmpty()) word else "$line $word"
            if (coursePaint.measureText(test) > 840f && line.isNotEmpty()) {
                c.drawText(line, 116f, ty, coursePaint)
                line = word
                ty += 70f
                linesDrawn++
                if (linesDrawn >= 2) break
            } else {
                line = test
            }
        }
        if (line.isNotEmpty() && linesDrawn < 2) {
            c.drawText(ellipsize(line, coursePaint, 840f), 116f, ty, coursePaint)
            ty += 70f
        }

        val padded7 = if (last7Days.size == 7) last7Days else {
            val today = LocalDate.now()
            (6 downTo 0).map { off -> today.minusDays(off.toLong()) to 0 }
        }
        val weekMins = padded7.sumOf { it.second }
        val todayMins = padded7.last().second

        // Highlight Milestone Card
        val mileTop = max(664f, ty + 16f)
        val mileRect = RectF(112f, mileTop, 968f, mileTop + 146f)
        c.drawRoundRect(mileRect, 30f, 30f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = vc.cardFill })
        c.drawRoundRect(
            mileRect, 30f, 30f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = vc.lineStroke; style = Paint.Style.STROKE; strokeWidth = 2f }
        )
        c.drawText("TODAY’S HIGHLIGHT", 148f, mileTop + 48f, tp(vc.ok, 22f, bold = true))
        val hlPaint = tp(vc.ink, 32f, bold = true)
        val hlText = milestoneLine.trim().ifBlank { "${formatHm(todayMins)} focused today · Zero shortcuts" }
        c.drawText(ellipsize(hlText, hlPaint, 780f), 148f, mileTop + 102f, hlPaint)

        // 7-Day Rhythm Chart Box
        val chartTop = mileTop + 184f
        val chartRect = RectF(112f, chartTop, 968f, chartTop + 470f)
        c.drawRoundRect(chartRect, 36f, 36f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = vc.cardFill })
        c.drawText(
            "LAST 7 DAYS RHYTHM · ${formatHm(weekMins).uppercase(Locale.US)} TOTAL",
            152f,
            chartTop + 58f,
            tp(vc.mute, 24f, bold = true)
        )

        val maxM = max(max(dailyGoalMinutes, 90), (padded7.maxOfOrNull { it.second } ?: 0) + 15)
        val colW = (856f - 80f) / 7f
        val barTop = chartTop + 108f
        val barH = 268f
        padded7.forEachIndexed { idx, (d, mins) ->
            val cx = 152f + colW * (idx + 0.5f)
            val track = RectF(cx - 25f, barTop, cx + 25f, barTop + barH)
            c.drawRoundRect(track, 25f, 25f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(20, 255, 255, 255) })
            if (mins > 0) {
                val fh = max(50f, barH * (mins.toFloat() / maxM.toFloat()).coerceIn(0f, 1f))
                val fill = RectF(cx - 25f, barTop + barH - fh, cx + 25f, barTop + barH)
                c.drawRoundRect(
                    fill, 25f, 25f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = LinearGradient(0f, fill.top, 0f, fill.bottom, vc.ok, vc.acc, Shader.TileMode.CLAMP)
                    }
                )
            }
            val lbl = d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.US).take(3)
            val isToday = idx == 6
            c.drawText(lbl, cx, barTop + barH + 48f, tp(if (isToday) vc.acc else vc.mute, 25f, bold = isToday, align = Paint.Align.CENTER))
        }

        // 3 KPI Tiles
        val kpiTop = chartTop + 508f
        val tiles = listOf(
            arrayOf("STREAK", "${streakDays}d", "Best ${max(streakDays, bestStreak)}d"),
            arrayOf("TODAY FLOW", formatHm(todayMins), "Goal ${(dailyGoalMinutes / 60).coerceAtLeast(1)}h"),
            arrayOf("CREST TIER", crestName.take(12), "$purityPct% Pure Flow")
        )
        tiles.forEachIndexed { idx, arr ->
            val tx = 112f + idx * 294f
            val tr = RectF(tx, kpiTop, tx + 268f, kpiTop + 224f)
            c.drawRoundRect(tr, 30f, 30f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = vc.cardFill })
            c.drawRoundRect(
                tr, 30f, 30f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = vc.lineStroke; style = Paint.Style.STROKE; strokeWidth = 1.5f }
            )
            val col = if (idx == 1) vc.ok else vc.acc
            c.drawText(arr[0], tx + 24f, kpiTop + 50f, tp(col, 21f, bold = true))
            val vPaint = tp(vc.ink, 38f, bold = true)
            c.drawText(ellipsize(arr[1], vPaint, 220f), tx + 24f, kpiTop + 116f, vPaint)
            c.drawText(ellipsize(arr[2], tp(vc.mute, 22f, false), 220f), tx + 24f, kpiTop + 168f, tp(vc.mute, 22f, bold = false))
        }

        // Organic Footer Watermark
        c.drawText("GTask · Offline Study Planner & Flip-to-Focus", 112f, 1756f, tp(vc.ink, 28f, bold = true))
        c.drawText("bibhasmahata.github.io/GTask  ·  Zero ads · Zero cloud tracking", 112f, 1796f, tp(vc.mute, 23f, bold = false))

        return bmp
    }

    fun buildCaption(dayNumber: Int, courseTitle: String, milestoneLine: String): String {
        val hl = if (milestoneLine.isNotBlank()) " — ${milestoneLine.trim()}" else ""
        return "Day $dayNumber of ${courseTitle.trim().ifBlank { "Deep Work" }}$hl. Tracked 100% offline on GTask! #GTask #100DaysOfCode #StudyWithMe"
    }

    fun shareStory(context: Context, bitmap: Bitmap, dayNumber: Int, courseTitle: String, milestoneLine: String): Boolean {
        return StreakCardExporter.sharePass(context, bitmap, buildCaption(dayNumber, courseTitle, milestoneLine))
    }

    fun saveStory(context: Context, bitmap: Bitmap, dayNumber: Int, courseTitle: String): Boolean {
        val slug = courseTitle.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_").trim('_').take(20).ifBlank { "study" }
        return StreakCardExporter.saveToGallery(context, bitmap, "GTask_Day_${dayNumber}_${slug}_Story")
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

    private fun tp(colorArgb: Int, sizePx: Float, bold: Boolean, align: Paint.Align = Paint.Align.LEFT): TextPaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            color = colorArgb
            textSize = sizePx
            textAlign = align
            typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
        }

    private fun ellipsize(text: String, paint: TextPaint, maxW: Float): String =
        TextUtils.ellipsize(text, paint, maxW.coerceAtLeast(24f), TextUtils.TruncateAt.END).toString()
}

/**
 * Feature #13: Native multi-page A4 vector Study Accountability Report PDF generator
 * using `android.graphics.pdf.PdfDocument` (zero external runtime libraries).
 */
object StudyReportPdfExporter {
    private const val PAGE_W = 595
    private const val PAGE_H = 842

    fun generateReportPdfFile(
        context: Context,
        settings: UserSettings,
        plans: List<RoadmapPlan>,
        tasks: List<ArcTask>,
        sessions: List<StudySession>,
        distractions: List<DistractionEvent>,
        buddies: List<StudyBuddy>,
        streakDays: Int,
        bestStreak: Int,
        shieldStatus: StreakShieldStatus,
        periodDays: Int = 30
    ): File {
        val today = LocalDate.now()
        val todayEp = today.toEpochDay()
        val cutDate = today.minusDays((periodDays.coerceAtLeast(7) - 1).toLong())
        val cutEp = cutDate.toEpochDay()

        val periodSessions = sessions.filter { it.dateEpochDay >= cutEp }.sortedByDescending { it.startMillis }
        val totalSecs = periodSessions.sumOf { it.durationSeconds }
        val totalHrsStr = String.format(Locale.US, "%.1f hrs", totalSecs / 3600f)
        val activeDaysInPeriod = periodSessions.filter { it.durationSeconds >= 60 }.map { it.dateEpochDay }.distinct().size
        val doneTasksPeriod = tasks.count { it.isDone && it.dueEpochDay in cutEp..todayEp }
        val openTasksCount = tasks.count { !it.isDone }

        val cut7Ep = today.minusDays(6).toEpochDay()
        val wkSess = sessions.filter { it.dateEpochDay >= cut7Ep }
        val purityPct = if (wkSess.isEmpty()) 100 else (wkSess.count { it.distractionCount == 0 && it.pickupCount == 0 } * 100 / wkSess.size)
        val dist7Count = distractions.count { it.dateEpochDay >= cut7Ep }
        val crestName = StreakMilestones.all.lastOrNull { max(streakDays, bestStreak) >= it.days }?.badgeName ?: "Spark Starter"

        val last14 = (13 downTo 0).map { off ->
            val d = today.minusDays(off.toLong())
            val mins = sessions.filter { it.dateEpochDay == d.toEpochDay() }.sumOf { it.durationSeconds } / 60
            d.format(DateTimeFormatter.ofPattern("MM-dd", Locale.US)) to mins
        }

        val subjRows = periodSessions
            .groupBy { it.subject.ifBlank { "Focus" } }
            .mapValues { (_, list) -> list.sumOf { it.durationSeconds } }
            .entries.sortedByDescending { it.value }
            .take(6)

        val doc = PdfDocument()
        var pageNum = 1
        var currentPage = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
        var c = currentPage.canvas
        var curY = 34f

        fun drawPageFooter(canvas: Canvas, pNo: Int) {
            val lineP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D8E0EC"); strokeWidth = 0.8f }
            canvas.drawLine(38f, PAGE_H - 42f, PAGE_W - 38f, PAGE_H - 42f, lineP)
            val footP = pdfTp(Color.parseColor("#6B788C"), 8f, false)
            canvas.drawText(
                "Page $pNo  ·  GTask v${BuildConfig.VERSION_NAME} Offline-First Study Accountability Report  ·  https://bibhasmahata.github.io/GTask/",
                38f,
                PAGE_H - 26f,
                footP
            )
        }

        fun ensureSpace(needed: Float) {
            if (curY + needed > PAGE_H - 56f) {
                drawPageFooter(c, pageNum)
                doc.finishPage(currentPage)
                pageNum++
                currentPage = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
                c = currentPage.canvas
                curY = 44f
            }
        }

        // Header Banner
        val hdrRect = RectF(38f, curY, PAGE_W - 38f, curY + 76f)
        c.drawRoundRect(hdrRect, 10f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#121B2F") })
        c.drawText("GTask Study Accountability Report", 54f, curY + 28f, pdfTp(Color.WHITE, 17.5f, true))
        val studentPart = settings.buddyNickname.trim().takeIf { it.isNotEmpty() }?.let { "Student: $it  |  " } ?: ""
        c.drawText(
            "${studentPart}Window: $cutDate to $today (${periodDays}d)  |  Generated offline v${BuildConfig.VERSION_NAME}",
            54f,
            curY + 48f,
            pdfTp(Color.parseColor("#B8CCE8"), 9.2f, false)
        )
        c.drawText(
            "Verified Local-First Study Log (Flip-to-Focus Timer, Tasks, Roadmaps & Streak Shields)",
            54f,
            curY + 64f,
            pdfTp(Color.parseColor("#57D49A"), 8.5f, true)
        )
        curY += 92f

        // 4 KPI Boxes
        val boxW = (PAGE_W - 76f - 24f) / 4f
        val kpis = listOf(
            arrayOf("FOCUS LOGGED", totalHrsStr, "${periodSessions.size} sess / $activeDaysInPeriod active d"),
            arrayOf("UNBROKEN STREAK", "$streakDays days", "Best ${max(streakDays, bestStreak)}d · $crestName"),
            arrayOf("TASKS COMPLETED", "$doneTasksPeriod done", "$openTasksCount open · Shields ${shieldStatus.availableShields}/${shieldStatus.maxHeld}"),
            arrayOf("FOCUS PURITY", "$purityPct% pure", "$dist7Count distract (7d) · Goal ${settings.dailyStudyGoalMinutes / 60}h/d")
        )
        kpis.forEachIndexed { idx, arr ->
            val bx = 38f + idx * (boxW + 8f)
            val br = RectF(bx, curY, bx + boxW, curY + 62f)
            c.drawRoundRect(br, 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F6F8FC") })
            c.drawRoundRect(
                br, 8f, 8f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D6DFEC"); style = Paint.Style.STROKE; strokeWidth = 0.8f }
            )
            c.drawText(arr[0], bx + 9f, curY + 16f, pdfTp(Color.parseColor("#0573B2"), 7.5f, true))
            c.drawText(arr[1], bx + 9f, curY + 37f, pdfTp(Color.parseColor("#141C2E"), 14.5f, true))
            val subP = pdfTp(Color.parseColor("#5C6B80"), 7.2f, false)
            c.drawText(TextUtils.ellipsize(arr[2], subP, boxW - 16f, TextUtils.TruncateAt.END).toString(), bx + 9f, curY + 52f, subP)
        }
        curY += 80f

        // Section 1: 14-Day Focus Bar Chart
        ensureSpace(136f)
        c.drawText("1. Daily Focus Rhythm (Last 14 Days)", 38f, curY + 12f, pdfTp(Color.parseColor("#141C2E"), 11.5f, true))
        curY += 20f
        val chartR = RectF(38f, curY, PAGE_W - 38f, curY + 104f)
        c.drawRoundRect(chartR, 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F9FBFE") })
        c.drawRoundRect(
            chartR, 8f, 8f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D9E1EE"); style = Paint.Style.STROKE; strokeWidth = 0.8f }
        )
        val max14 = max(max(settings.dailyStudyGoalMinutes, 60), last14.maxOfOrNull { it.second } ?: 60)
        val slotW = (PAGE_W - 104f) / 14f
        val barBaseY = curY + 82f
        last14.forEachIndexed { idx, (lbl, mins) ->
            val cx = 52f + idx * slotW
            val bh = if (mins > 0) max(4f, (mins.toFloat() / max14.toFloat()) * 60f) else 2f
            val fillCol = if (mins > 0) Color.parseColor("#0573B2") else Color.parseColor("#D1D9E6")
            c.drawRoundRect(
                RectF(cx + 3f, barBaseY - bh, cx + slotW - 5f, barBaseY),
                3f, 3f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillCol }
            )
            if (mins > 0) {
                c.drawText("${mins}m", cx + 2f, barBaseY - bh - 3f, pdfTp(Color.parseColor("#24344D"), 6.4f, true))
            }
            c.drawText(lbl, cx + 2f, curY + 95f, pdfTp(Color.parseColor("#617085"), 6.6f, false))
        }
        curY += 120f

        // Section 2: Study Roadmaps & Course Lecture Forecasts
        ensureSpace(64f)
        c.drawText("2. Study Roadmaps & Course Lecture Forecasts", 38f, curY + 12f, pdfTp(Color.parseColor("#141C2E"), 11.5f, true))
        curY += 20f
        if (plans.isNotEmpty()) {
            plans.take(5).forEach { pl ->
                ensureSpace(44f)
                val pr = RectF(38f, curY, PAGE_W - 38f, curY + 38f)
                c.drawRoundRect(pr, 7f, 7f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F7F9FD") })
                c.drawRoundRect(
                    pr, 7f, 7f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#DCE3F0"); style = Paint.Style.STROKE; strokeWidth = 0.7f }
                )
                val lec = pl.computeLectureForecast(todayEp)
                c.drawText(
                    "${pl.title.take(50)} (${pl.progressPct}% roadmap${if (pl.isActive) " · Active" else ""})",
                    48f, curY + 15f, pdfTp(Color.parseColor("#141C2E"), 9.8f, true)
                )
                val detail = if (lec != null) {
                    "Lectures: ${lec.done}/${lec.total} (${lec.pct}%) · ${lec.headline}"
                } else {
                    "Days completed: ${pl.doneDays}/${pl.totalDays}" + (pl.targetEndDate?.let { " · Target deadline: $it" } ?: "")
                }
                val detP = pdfTp(Color.parseColor("#4E5D73"), 8.2f, false)
                c.drawText(TextUtils.ellipsize(detail, detP, PAGE_W - 98f, TextUtils.TruncateAt.END).toString(), 48f, curY + 30f, detP)
                curY += 44f
            }
        } else {
            c.drawText("No structured study roadmaps imported yet.", 44f, curY + 12f, pdfTp(Color.parseColor("#66758A"), 9.2f, false))
            curY += 22f
        }
        curY += 8f

        // Section 3: Time by Subject
        ensureSpace(64f)
        c.drawText("3. Time by Subject (Last $periodDays Days)", 38f, curY + 12f, pdfTp(Color.parseColor("#141C2E"), 11.5f, true))
        curY += 20f
        if (subjRows.isNotEmpty()) {
            val maxSub = max(60, subjRows.first().value)
            subjRows.forEach { (subj, secs) ->
                ensureSpace(22f)
                c.drawText(subj.take(28), 44f, curY + 11f, pdfTp(Color.parseColor("#1E293B"), 9.2f, true))
                val track = RectF(206f, curY + 3f, 476f, curY + 12f)
                c.drawRoundRect(track, 4f, 4f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E5EBF5") })
                val fw = max(6f, (secs.toFloat() / maxSub.toFloat()) * 270f)
                c.drawRoundRect(
                    RectF(206f, curY + 3f, 206f + fw, curY + 12f),
                    4f, 4f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#009E73") }
                )
                c.drawText(fmtDurationShort(secs), 488f, curY + 11f, pdfTp(Color.parseColor("#334155"), 9f, true))
                curY += 19f
            }
        } else {
            c.drawText("No focus sessions logged in this reporting window.", 44f, curY + 12f, pdfTp(Color.parseColor("#66758A"), 9.2f, false))
            curY += 22f
        }
        curY += 8f

        // Section 4: Offline Study Buddies Snapshot (if any)
        var nextSectionNo = 4
        if (buddies.isNotEmpty()) {
            ensureSpace(52f)
            c.drawText("4. Offline Study Buddies Accountability", 38f, curY + 12f, pdfTp(Color.parseColor("#141C2E"), 11.5f, true))
            curY += 20f
            buddies.take(5).forEach { b ->
                ensureSpace(18f)
                val line = "${b.name}: ${b.streakDays}d streak (Best ${b.bestStreak}d) · Crest: ${b.crest} · 7d Focus: ${String.format(Locale.US, "%.1fh", b.weekMinutes / 60f)} · ${b.purityPct}% Pure"
                c.drawText(line.take(102), 44f, curY + 11f, pdfTp(Color.parseColor("#2A364B"), 8.8f, false))
                curY += 17f
            }
            curY += 8f
            nextSectionNo = 5
        }

        // Section 4/5: Recent Focus Sessions & Reflections
        ensureSpace(56f)
        c.drawText("$nextSectionNo. Recent Focus Sessions & Reflection Notes", 38f, curY + 12f, pdfTp(Color.parseColor("#141C2E"), 11.5f, true))
        curY += 20f
        if (periodSessions.isNotEmpty()) {
            val timeFmt = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
            periodSessions.take(24).forEach { s ->
                val hasNote = s.sessionNote.isNotBlank()
                ensureSpace(if (hasNote) 30f else 17f)
                val st = Instant.ofEpochMilli(s.startMillis).atZone(ZoneId.systemDefault()).toLocalTime().format(timeFmt)
                val distPart = if (s.distractionCount > 0) " (${s.distractionCount}x distracted)" else ""
                val row = "${s.date} $st  |  ${fmtDurationShort(s.durationSeconds).padEnd(7, ' ')}  |  [${s.subject.take(16)}] ${s.title.take(44)}$distPart"
                val rowP = pdfTp(Color.parseColor("#1E293B"), 8.5f, false)
                c.drawText(TextUtils.ellipsize(row, rowP, PAGE_W - 86f, TextUtils.TruncateAt.END).toString(), 44f, curY + 10f, rowP)
                curY += 15f
                if (hasNote) {
                    val noteP = pdfTp(Color.parseColor("#57667D"), 8.0f, false)
                    c.drawText(
                        TextUtils.ellipsize("Note: ${s.sessionNote.trim()}", noteP, PAGE_W - 102f, TextUtils.TruncateAt.END).toString(),
                        58f, curY + 9f, noteP
                    )
                    curY += 14f
                }
            }
        } else {
            c.drawText("Complete a Flip-to-Focus session or log study time to populate the session log.", 44f, curY + 12f, pdfTp(Color.parseColor("#66758A"), 9.2f, false))
        }

        drawPageFooter(c, pageNum)
        doc.finishPage(currentPage)

        val dir = File(context.cacheDir, "shared_passes").apply { mkdirs() }
        val outFile = File(dir, "GTask_Study_Report_${LocalDate.now()}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        return outFile
    }

    fun shareReportPdf(context: Context, pdfFile: File): Boolean = runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "GTask Study Accountability Report (${LocalDate.now()})")
            putExtra(Intent.EXTRA_TEXT, "Attached: GTask offline-verified Study Accountability Report PDF.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(send, "Share Study Accountability Report (PDF)").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        true
    }.getOrDefault(false)

    fun saveReportPdfToUri(context: Context, pdfFile: File, targetUri: Uri): Boolean = runCatching {
        context.contentResolver.openOutputStream(targetUri)?.use { out ->
            pdfFile.inputStream().use { inp -> inp.copyTo(out) }
        } ?: return false
        true
    }.getOrDefault(false)

    private fun fmtDurationShort(secs: Int): String {
        val m = (secs.coerceAtLeast(0)) / 60
        if (m < 1) return "${secs.coerceAtLeast(0)}s"
        val h = m / 60
        val r = m % 60
        return if (h > 0) (if (r > 0) "${h}h ${r}m" else "${h}h") else "${m}m"
    }

    private fun pdfTp(colorArgb: Int, sizePt: Float, bold: Boolean): TextPaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorArgb
            textSize = sizePt
            typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
        }
}

/**
 * Feature #15: 100% Local Crash & Error Diagnostic Ring Buffer (Zero Telemetry, Zero Network).
 * Stores up to 40 sanitized diagnostic events on-device so users can inspect them or voluntarily
 * copy/attach them to a prefilled GitHub Bug Report.
 */
object LocalDiagnosticsLogger {
    private const val FILE_NAME = "gtask_diag_log.jsonl"
    private const val MAX_ENTRIES = 40
    private val BEARER_REGEX = Regex("Bearer\\s+[A-Za-z0-9._~+/-]+=*", RegexOption.IGNORE_CASE)
    private val SK_KEY_REGEX = Regex("\\bsk-[A-Za-z0-9_-]{12,}\\b")
    private val EMAIL_REGEX = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")

    data class DiagnosticEntry(
        val isoTime: String,
        val kind: String,
        val source: String,
        val message: String,
        val stackPreview: String
    )

    fun sanitizeText(raw: String?, maxLen: Int = 260): String {
        if (raw.isNullOrBlank()) return ""
        return raw
            .replace(BEARER_REGEX, "Bearer [REDACTED]")
            .replace(SK_KEY_REGEX, "sk-[REDACTED]")
            .replace(EMAIL_REGEX, "[EMAIL]")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(maxLen)
    }

    @Volatile
    private var handlerInstalled = false

    fun installCrashHandler(context: Context) {
        if (handlerInstalled) return
        handlerInstalled = true
        val appCtx = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                record(
                    context = appCtx,
                    kind = "crash",
                    source = "Thread:${thread.name}",
                    message = "${throwable::class.java.simpleName}: ${throwable.message ?: "Uncaught exception"}",
                    throwable = throwable
                )
            }
            previous?.uncaughtException(thread, throwable)
        }
    }

    @Synchronized
    fun record(
        context: Context,
        kind: String,
        source: String,
        message: String,
        throwable: Throwable? = null
    ) {
        runCatching {
            val file = File(context.filesDir, FILE_NAME)
            val existing = if (file.exists()) {
                file.readLines(Charsets.UTF_8).filter { it.isNotBlank() }
            } else emptyList()

            val topFrames = throwable?.stackTrace
                ?.take(5)
                ?.joinToString(" <- ") { "${it.className.substringAfterLast('.')}.${it.methodName}:${it.lineNumber}" }
                .orEmpty()

            val obj = JSONObject().apply {
                put("iso", Instant.now().toString())
                put("kind", sanitizeText(kind, 24).ifBlank { "error" })
                put("src", sanitizeText(source, 80))
                put("msg", sanitizeText(message, 260))
                put("stk", sanitizeText(topFrames, 340))
            }
            val updated = (listOf(obj.toString()) + existing).take(MAX_ENTRIES)
            file.writeText(updated.joinToString("\n"), Charsets.UTF_8)
        }
    }

    @Synchronized
    fun readEntries(context: Context): List<DiagnosticEntry> = runCatching {
        val file = File(context.filesDir, FILE_NAME)
        if (!file.exists()) return emptyList()
        file.readLines(Charsets.UTF_8)
            .filter { it.isNotBlank() }
            .take(MAX_ENTRIES)
            .mapNotNull { line ->
                runCatching {
                    val o = JSONObject(line)
                    DiagnosticEntry(
                        isoTime = o.optString("iso", ""),
                        kind = o.optString("kind", "error"),
                        source = o.optString("src", ""),
                        message = o.optString("msg", ""),
                        stackPreview = o.optString("stk", "")
                    )
                }.getOrNull()
            }
    }.getOrDefault(emptyList())

    @Synchronized
    fun clear(context: Context) {
        runCatching { File(context.filesDir, FILE_NAME).delete() }
    }

    fun buildBugReportMarkdown(
        context: Context,
        settings: UserSettings,
        plansCount: Int,
        tasksCount: Int,
        sessionsCount: Int,
        buddiesCount: Int
    ): String {
        val entries = readEntries(context).take(15)
        return buildString {
            appendLine("### Describe what happened")
            appendLine("_(Briefly describe what you expected vs. what occurred)_")
            appendLine()
            appendLine("### Sanitized Local Environment (Zero personal tasks/notes included)")
            appendLine("- **GTask Android Version:** v${BuildConfig.VERSION_NAME} (code ${BuildConfig.VERSION_CODE})")
            appendLine("- **Android SDK / Device:** API ${Build.VERSION.SDK_INT} (${Build.MANUFACTURER} ${Build.MODEL})")
            appendLine("- **Theme / Font Scale / Reduce Motion:** ${settings.theme.title} / ${settings.fontScalePercent}% / ${settings.reduceMotion}")
            appendLine("- **Aggregate Counts:** $plansCount plans, $tasksCount tasks, $sessionsCount sessions, $buddiesCount buddies")
            appendLine()
            appendLine("### Local Diagnostic Ring Buffer (Last 15 sanitized events)")
            appendLine("```text")
            if (entries.isEmpty()) {
                appendLine("No crashes or runtime errors recorded in local ring buffer.")
            } else {
                entries.forEach { e ->
                    appendLine("[${e.isoTime}] ${e.kind.uppercase(Locale.US)} (${e.source.ifBlank { "app" }}): ${e.message}")
                    if (e.stackPreview.isNotBlank()) appendLine("  frames: ${e.stackPreview}")
                }
            }
            appendLine("```")
        }
    }

    fun buildGitHubIssueUrl(reportMarkdown: String): String {
        val title = URLEncoder.encode("[Bug Report Android v${BuildConfig.VERSION_NAME}] ", "UTF-8")
        val body = URLEncoder.encode(reportMarkdown.take(3500), "UTF-8")
        return "https://github.com/BibhasMahata/GTask/issues/new?title=$title&body=$body"
    }
}
