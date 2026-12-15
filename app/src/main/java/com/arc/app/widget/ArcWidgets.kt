package com.arc.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import android.widget.RemoteViews
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.arc.app.ArcApplication
import com.arc.app.MainActivity
import com.arc.app.R
import com.arc.app.domain.ArcTask
import com.arc.app.domain.StreakMilestones
import com.arc.app.domain.ThemePreference
import com.arc.app.ui.theme.ArcPalette
import com.arc.app.ui.theme.resolvePalette
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private const val WIDGET_PREFS = "arc_widgets_v217"
private const val PREF_CHART_BARS = "chart_mode_bars"
private const val PREF_AGENDA_MODE = "agenda_mode"

private data class WidgetColors(
    val bg: Int,
    val bgTop: Int,
    val surface: Int,
    val ink: Int,
    val mute: Int,
    val line: Int,
    val acc: Int,
    val accSoft: Int,
    val ok: Int,
    val okSoft: Int,
    val warn: Int,
    val onAcc: Int,
    val isDark: Boolean,
    val isNoel: Boolean
)

object ArcWidgetUpdater {
    private val providers = listOf(
        StudyCounterWidgetProvider::class.java,
        StudyBreakdownWidgetProvider::class.java,
        TaskReminderWidgetProvider::class.java,
        StreakHeatmapWidgetProvider::class.java,
        ActivePlanWidgetProvider::class.java
    )

    fun refreshAll(context: Context) {
        val mgr = AppWidgetManager.getInstance(context)
        providers.forEach { cls ->
            val ids = mgr.getAppWidgetIds(ComponentName(context, cls))
            if (ids.isNotEmpty()) {
                val i = Intent(context, cls).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(i)
            }
        }
    }

    internal fun validIds(context: Context, cls: Class<*>, incoming: IntArray?): IntArray {
        val owned = AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, cls))
        if (incoming == null || incoming.isEmpty()) return owned
        val ownedSet = owned.toSet()
        return incoming.filter { it in ownedSet }.toIntArray()
    }

    internal fun activityPi(
        context: Context,
        reqCode: Int,
        configure: Intent.() -> Unit
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            configure()
        }
        return PendingIntent.getActivity(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    internal fun broadcastPi(
        context: Context,
        cls: Class<*>,
        reqCode: Int,
        actionName: String,
        configure: Intent.() -> Unit = {}
    ): PendingIntent {
        val intent = Intent(context, cls).apply {
            action = actionName
            configure()
        }
        return PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

private object WidgetCanvasKit {
    fun resolveColors(context: Context, app: ArcApplication): WidgetColors {
        val settings = app.preferences.settings.value
        val nightMask = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        val sysDark = nightMask == Configuration.UI_MODE_NIGHT_YES
        val p: ArcPalette = resolvePalette(settings.theme, LocalTime.now().hour, sysDark)
        val bgArgb = p.bg.toArgb()
        val cardArgb = p.card.toArgb()
        val bgTop = if (p.isDark) blendArgb(cardArgb, 0xFFFFFFFF.toInt(), 0.04f) else cardArgb
        val bgBottom = if (p.isDark) blendArgb(bgArgb, cardArgb, 0.45f) else blendArgb(cardArgb, bgArgb, 0.55f)
        val surface = if (p.isDark) withAlpha(0xFFFFFFFF.toInt(), 16) else withAlpha(p.ink.toArgb(), 13)
        val accArgb = p.acc.toArgb()
        val onAcc = if (luminance(accArgb) > 0.52f) 0xFF10141E.toInt() else 0xFFFFFFFF.toInt()
        return WidgetColors(
            bg = bgBottom,
            bgTop = bgTop,
            surface = surface,
            ink = p.ink.toArgb(),
            mute = p.mute.toArgb(),
            line = p.line.toArgb(),
            acc = accArgb,
            accSoft = p.accSoft.toArgb(),
            ok = p.ok.toArgb(),
            okSoft = p.okSoft.toArgb(),
            warn = p.warn.toArgb(),
            onAcc = onAcc,
            isDark = p.isDark,
            isNoel = settings.theme == ThemePreference.CHRISTMAS_NOEL
        )
    }

    fun createShellBitmap(w: Int, h: Int, c: WidgetColors, cornerRadius: Float = 36f): Pair<Bitmap, Canvas> {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val rect = RectF(1.5f, 1.5f, w - 1.5f, h - 1.5f)

        val clipPath = Path().apply {
            addRoundRect(rect, cornerRadius, cornerRadius, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(clipPath)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w * 0.85f, h.toFloat(),
                c.bgTop, c.bg,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, bgPaint)

        // Subtle ambient corner glow matching theme accent
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w * 0.55f, h * 0.55f,
                withAlpha(c.acc, if (c.isDark) 26 else 18),
                0x00000000,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(rect, glowPaint)

        // Winter Noel scalloped top snow-cap inside rounded shell
        if (c.isNoel) {
            val snowPath = Path().apply {
                moveTo(0f, 0f)
                lineTo(w.toFloat(), 0f)
                lineTo(w.toFloat(), 5f)
                cubicTo(w * 0.84f, 13f, w * 0.70f, 4f, w * 0.54f, 10.5f)
                cubicTo(w * 0.38f, 14f, w * 0.22f, 4.5f, 0f, 9f)
                close()
            }
            val snowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(0xFFF4FAFF.toInt(), 214)
                style = Paint.Style.FILL
            }
            canvas.drawPath(snowPath, snowPaint)
        }
        canvas.restore()

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = c.line
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, borderPaint)
        return bmp to canvas
    }

    fun textPaint(
        colorArgb: Int,
        sizePx: Float,
        bold: Boolean = false,
        align: Paint.Align = Paint.Align.LEFT
    ): TextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
        color = colorArgb
        textSize = sizePx
        textAlign = align
        typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
    }

    fun ellipsize(text: String, paint: TextPaint, maxWidth: Float): String {
        if (maxWidth <= 0f) return ""
        return TextUtils.ellipsize(text, paint, maxWidth, TextUtils.TruncateAt.END).toString()
    }

    fun drawPill(
        canvas: Canvas,
        rightX: Float,
        centerY: Float,
        text: String,
        bgColor: Int,
        textColor: Int,
        borderColor: Int? = null,
        textSize: Float = 16.5f,
        padH: Float = 14f,
        height: Float = 30f
    ): RectF {
        val tp = textPaint(textColor, textSize, bold = true, align = Paint.Align.CENTER)
        val tw = tp.measureText(text)
        val w = tw + padH * 2f
        val rect = RectF(rightX - w, centerY - height / 2f, rightX, centerY + height / 2f)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor }
        canvas.drawRoundRect(rect, height / 2f, height / 2f, fill)
        if (borderColor != null) {
            val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = borderColor
                style = Paint.Style.STROKE
                strokeWidth = 1.4f
            }
            canvas.drawRoundRect(rect, height / 2f, height / 2f, stroke)
        }
        val baseline = centerY - (tp.descent() + tp.ascent()) / 2f
        canvas.drawText(text, rect.centerX(), baseline, tp)
        return rect
    }

    fun formatHm(mins: Int): String {
        val safe = mins.coerceAtLeast(0)
        val h = safe / 60
        val m = safe % 60
        return when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0 -> "${h}h"
            else -> "${m}m"
        }
    }

    fun formatGoalShort(mins: Int): String {
        val safe = mins.coerceAtLeast(15)
        return if (safe % 60 == 0) "${safe / 60}h" else "${safe / 60}h${safe % 60}m"
    }

    fun withAlpha(argb: Int, alpha: Int): Int =
        (argb and 0x00FFFFFF) or ((alpha.coerceIn(0, 255)) shl 24)

    fun blendArgb(c1: Int, c2: Int, ratio: Float): Int {
        val t = ratio.coerceIn(0f, 1f)
        val inv = 1f - t
        val a = ((c1 ushr 24 and 0xFF) * inv + (c2 ushr 24 and 0xFF) * t).roundToInt()
        val r = ((c1 ushr 16 and 0xFF) * inv + (c2 ushr 16 and 0xFF) * t).roundToInt()
        val g = ((c1 ushr 8 and 0xFF) * inv + (c2 ushr 8 and 0xFF) * t).roundToInt()
        val b = ((c1 and 0xFF) * inv + (c2 and 0xFF) * t).roundToInt()
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    private fun luminance(argb: Int): Float {
        val r = (argb ushr 16 and 0xFF) / 255f
        val g = (argb ushr 8 and 0xFF) / 255f
        val b = (argb and 0xFF) / 255f
        return 0.2126f * r + 0.7152f * g + 0.0722f * b
    }
}

/**
 * WIDGET 1 (2×2): Focus Goal Dial — Radial goal progress arc, live streak pill, and 1-tap Flip-to-Focus CTA.
 */
class StudyCounterWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            val mgr = AppWidgetManager.getInstance(context)
            onUpdate(context, mgr, ArcWidgetUpdater.validIds(context, javaClass, null))
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val app = context.applicationContext as? ArcApplication ?: return
        val ids = ArcWidgetUpdater.validIds(context, javaClass, appWidgetIds)
        if (ids.isEmpty()) return

        val c = WidgetCanvasKit.resolveColors(context, app)
        val today = LocalDate.now().toEpochDay()
        val mins = app.repository.sessions.value.filter { it.dateEpochDay == today }.sumOf { it.durationSeconds } / 60
        val goal = app.preferences.settings.value.dailyStudyGoalMinutes.coerceAtLeast(15)
        val pctFloat = (mins.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
        val pctInt = ((mins * 100f) / goal.toFloat()).roundToInt().coerceAtLeast(0)
        val streak = app.repository.computeCurrentStreak()

        val w = 320
        val h = 320
        val (bmp, canvas) = WidgetCanvasKit.createShellBitmap(w, h, c, cornerRadius = 38f)

        // Header row (y ~ 38)
        val kickerPaint = WidgetCanvasKit.textPaint(c.mute, 16f, bold = true).apply { letterSpacing = 0.06f }
        canvas.drawText("FOCUS GOAL", 24f, 43f, kickerPaint)
        WidgetCanvasKit.drawPill(
            canvas = canvas,
            rightX = w - 22f,
            centerY = 37f,
            text = "🔥 ${streak}d",
            bgColor = c.accSoft,
            textColor = c.acc,
            borderColor = c.line,
            textSize = 16.5f,
            padH = 13f,
            height = 30f
        )

        // Center radial goal dial (cx = 160, cy = 152)
        val cx = 160f
        val cy = 152f
        val radius = 67f
        val strokeW = 15.5f
        val ringRect = RectF(cx - radius, cy - radius, cx + radius, cy + radius)

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = c.surface
            style = Paint.Style.STROKE
            strokeWidth = strokeW
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawArc(ringRect, 0f, 360f, false, trackPaint)

        if (pctFloat > 0.005f) {
            val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = strokeW
                strokeCap = Paint.Cap.ROUND
                shader = LinearGradient(
                    ringRect.left, ringRect.top, ringRect.right, ringRect.bottom,
                    c.acc, c.ok,
                    Shader.TileMode.CLAMP
                )
            }
            val sweep = (pctFloat * 360f).coerceIn(6f, 360f)
            canvas.drawArc(ringRect, -90f, sweep, false, arcPaint)
        }

        val timePaint = WidgetCanvasKit.textPaint(c.ink, 33f, bold = true, align = Paint.Align.CENTER)
        canvas.drawText(WidgetCanvasKit.formatHm(mins), cx, cy + 4f, timePaint)

        val subPaint = WidgetCanvasKit.textPaint(
            if (pctInt >= 100) c.ok else c.mute,
            15.5f,
            bold = true,
            align = Paint.Align.CENTER
        )
        val subLabel = "$pctInt% of ${WidgetCanvasKit.formatGoalShort(goal)}"
        canvas.drawText(subLabel, cx, cy + 27f, subPaint)

        // Bottom CTA button (y: 250..298)
        val ctaRect = RectF(22f, 250f, w - 22f, 298f)
        val ctaBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.acc }
        canvas.drawRoundRect(ctaRect, 18f, 18f, ctaBg)

        val ctaTextPaint = WidgetCanvasKit.textPaint(c.onAcc, 18.5f, bold = true, align = Paint.Align.CENTER)
        val ctaBase = ctaRect.centerY() - (ctaTextPaint.descent() + ctaTextPaint.ascent()) / 2f
        canvas.drawText("▶  Start Flip Focus", ctaRect.centerX(), ctaBase, ctaTextPaint)

        val rv = RemoteViews(context.packageName, R.layout.widget_canvas_dial)
        rv.setImageViewBitmap(R.id.widget_canvas, bmp)

        val openStatsPi = ArcWidgetUpdater.activityPi(context, 1101) {
            putExtra(MainActivity.EXTRA_OPEN_TAB, "STATS")
        }
        val openStreakPi = ArcWidgetUpdater.activityPi(context, 1102) {
            putExtra(MainActivity.EXTRA_OPEN_STREAK, true)
        }
        val armFocusPi = ArcWidgetUpdater.activityPi(context, 1103) {
            putExtra(MainActivity.EXTRA_ARM_FOCUS, true)
        }

        rv.setOnClickPendingIntent(R.id.hit_header, openStatsPi)
        rv.setOnClickPendingIntent(R.id.hit_main, openStatsPi)
        rv.setOnClickPendingIntent(R.id.hit_streak, openStreakPi)
        rv.setOnClickPendingIntent(R.id.hit_cta, armFocusPi)

        ids.forEach { appWidgetManager.updateAppWidget(it, rv) }
    }

    companion object {
        const val ACTION_REFRESH = "com.arc.app.widget.STUDY_COUNTER_REFRESH"
    }
}

/**
 * WIDGET 2 (4×2): Study Rhythm Graph — Interactive 7-Day Focus Bar Graph ⇄ Top Subjects Horizontal Bars.
 */
class StudyBreakdownWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_TOGGLE -> {
                val sp = context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
                val cur = sp.getBoolean(PREF_CHART_BARS, true)
                sp.edit().putBoolean(PREF_CHART_BARS, !cur).apply()
                val mgr = AppWidgetManager.getInstance(context)
                onUpdate(context, mgr, ArcWidgetUpdater.validIds(context, javaClass, null))
            }
            ACTION_REFRESH -> {
                val mgr = AppWidgetManager.getInstance(context)
                onUpdate(context, mgr, ArcWidgetUpdater.validIds(context, javaClass, null))
            }
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val app = context.applicationContext as? ArcApplication ?: return
        val ids = ArcWidgetUpdater.validIds(context, javaClass, appWidgetIds)
        if (ids.isEmpty()) return

        val sp = context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
        val showBars = sp.getBoolean(PREF_CHART_BARS, true)
        val c = WidgetCanvasKit.resolveColors(context, app)

        val todayDate = LocalDate.now()
        val startDate = todayDate.minusDays(6)
        val cutoffEpoch = startDate.toEpochDay()
        val goalMins = app.preferences.settings.value.dailyStudyGoalMinutes.coerceAtLeast(30)
        val recentSessions = app.repository.sessions.value.filter { it.dateEpochDay in cutoffEpoch..todayDate.toEpochDay() }
        val totalMins = recentSessions.sumOf { it.durationSeconds } / 60
        val avgHours = (totalMins / 60f) / 7f

        val w = 480
        val h = 250
        val (bmp, canvas) = WidgetCanvasKit.createShellBitmap(w, h, c, cornerRadius = 36f)

        // Header
        val kicker = if (showBars) "7-DAY STUDY RHYTHM" else "TOP SUBJECTS · LAST 7 DAYS"
        val kickerPaint = WidgetCanvasKit.textPaint(c.mute, 14.5f, bold = true).apply { letterSpacing = 0.06f }
        canvas.drawText(kicker, 24f, 34f, kickerPaint)

        val bigTotal = WidgetCanvasKit.formatHm(totalMins)
        val bigPaint = WidgetCanvasKit.textPaint(c.ink, 29f, bold = true)
        canvas.drawText(bigTotal, 24f, 66f, bigPaint)

        val avgText = String.format(Locale.US, "▲ %.1fh / day avg", avgHours)
        val avgPaint = WidgetCanvasKit.textPaint(c.ok, 16f, bold = true)
        canvas.drawText(avgText, 24f + bigPaint.measureText(bigTotal) + 12f, 65f, avgPaint)

        WidgetCanvasKit.drawPill(
            canvas = canvas,
            rightX = w - 22f,
            centerY = 44f,
            text = if (showBars) "⇄ Subjects" else "⇄ 7-Day Bars",
            bgColor = c.accSoft,
            textColor = c.acc,
            borderColor = c.line,
            textSize = 15.5f,
            padH = 14f,
            height = 32f
        )

        if (showBars) {
            val dayTotals = (0..6).map { offset ->
                val d = startDate.plusDays(offset.toLong())
                val m = recentSessions.filter { it.dateEpochDay == d.toEpochDay() }.sumOf { it.durationSeconds } / 60
                d to m
            }
            val maxScale = max(max(goalMins, 120), (dayTotals.maxOfOrNull { it.second } ?: 0) + 20)

            val trackTop = 98f
            val trackBottom = 206f
            val trackH = trackBottom - trackTop

            // Dashed daily goal reference line
            val goalRatio = (goalMins.toFloat() / maxScale.toFloat()).coerceIn(0.15f, 0.95f)
            val goalY = trackBottom - trackH * goalRatio
            val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = WidgetCanvasKit.withAlpha(c.mute, 110)
                style = Paint.Style.STROKE
                strokeWidth = 1.6f
                pathEffect = DashPathEffect(floatArrayOf(7f, 6f), 0f)
            }
            val dashPath = Path().apply {
                moveTo(24f, goalY)
                lineTo(w - 24f, goalY)
            }
            canvas.drawPath(dashPath, dashPaint)

            val goalLblPaint = WidgetCanvasKit.textPaint(c.mute, 12.5f, bold = true, align = Paint.Align.RIGHT)
            canvas.drawText("${WidgetCanvasKit.formatGoalShort(goalMins)} goal", w - 24f, (goalY - 5f).coerceAtLeast(88f), goalLblPaint)

            val areaLeft = 26f
            val areaRight = w - 26f
            val colW = (areaRight - areaLeft) / 7f
            val barW = 30f

            dayTotals.forEachIndexed { idx, (date, mins) ->
                val isToday = date == todayDate
                val cx = areaLeft + colW * (idx + 0.5f)
                val trackRect = RectF(cx - barW / 2f, trackTop, cx + barW / 2f, trackBottom)
                val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.surface }
                canvas.drawRoundRect(trackRect, 9f, 9f, trackPaint)

                if (mins > 0) {
                    val ratio = (mins.toFloat() / maxScale.toFloat()).coerceIn(0.08f, 1f)
                    val fillH = max(10f, trackH * ratio)
                    val fillRect = RectF(trackRect.left, trackBottom - fillH, trackRect.right, trackBottom)
                    val topCol = when {
                        isToday -> c.ok
                        mins >= goalMins -> c.ok
                        else -> WidgetCanvasKit.blendArgb(c.acc, c.warn, 0.35f)
                    }
                    val botCol = c.acc
                    val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = LinearGradient(
                            0f, fillRect.top, 0f, fillRect.bottom,
                            topCol, botCol,
                            Shader.TileMode.CLAMP
                        )
                    }
                    canvas.drawRoundRect(fillRect, 9f, 9f, barPaint)
                }

                // Value label above track
                val valStr = when {
                    mins >= 60 -> String.format(Locale.US, "%.1fh", mins / 60f)
                    mins > 0 -> "${mins}m"
                    else -> "–"
                }
                val valPaint = WidgetCanvasKit.textPaint(
                    if (isToday) c.ink else c.mute,
                    12.5f,
                    bold = isToday,
                    align = Paint.Align.CENTER
                )
                canvas.drawText(valStr, cx, trackTop - 7f, valPaint)

                // Day label below track
                val dayName = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.US).take(3)
                val dayPaint = WidgetCanvasKit.textPaint(
                    if (isToday) c.acc else c.mute,
                    14f,
                    bold = isToday,
                    align = Paint.Align.CENTER
                )
                canvas.drawText(dayName, cx, 229f, dayPaint)
            }
        } else {
            val grouped = recentSessions
                .groupBy { it.subject.trim().ifEmpty { "Focus" } }
                .mapValues { (_, list) -> (list.sumOf { it.durationSeconds } / 60).coerceAtLeast(1) }
                .entries.sortedByDescending { it.value }
                .take(4)

            if (grouped.isEmpty()) {
                val emptyBox = RectF(24f, 96f, w - 24f, 224f)
                canvas.drawRoundRect(emptyBox, 18f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.surface })
                val ep = WidgetCanvasKit.textPaint(c.ink, 17f, bold = true, align = Paint.Align.CENTER)
                val es = WidgetCanvasKit.textPaint(c.mute, 14.5f, bold = false, align = Paint.Align.CENTER)
                canvas.drawText("No focus sessions in the last 7 days", w / 2f, 152f, ep)
                canvas.drawText("Flip your phone face-down in Focus to populate subject bars", w / 2f, 178f, es)
            } else {
                val maxSub = grouped.first().value.coerceAtLeast(1)
                val barColors = intArrayOf(c.acc, c.ok, 0xFF60A5FA.toInt(), 0xFFC084FC.toInt())
                val startY = 92f
                val rowStep = 37f
                grouped.forEachIndexed { idx, entry ->
                    val y = startY + idx * rowStep
                    val namePaint = WidgetCanvasKit.textPaint(c.ink, 15f, bold = true)
                    val durText = WidgetCanvasKit.formatHm(entry.value)
                    val durPaint = WidgetCanvasKit.textPaint(c.mute, 14.5f, bold = true, align = Paint.Align.RIGHT)
                    val safeName = WidgetCanvasKit.ellipsize(entry.key, namePaint, w - 130f)
                    canvas.drawText(safeName, 24f, y + 12f, namePaint)
                    canvas.drawText(durText, w - 24f, y + 12f, durPaint)

                    val trackRect = RectF(24f, y + 19f, w - 24f, y + 29f)
                    canvas.drawRoundRect(trackRect, 5f, 5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.surface })

                    val fillW = max(14f, trackRect.width() * (entry.value.toFloat() / maxSub.toFloat()))
                    val fillRect = RectF(24f, trackRect.top, 24f + fillW, trackRect.bottom)
                    val col = barColors[idx % barColors.size]
                    canvas.drawRoundRect(fillRect, 5f, 5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = col })
                }
            }
        }

        val rv = RemoteViews(context.packageName, R.layout.widget_canvas_chart)
        rv.setImageViewBitmap(R.id.widget_canvas, bmp)

        val openStatsPi = ArcWidgetUpdater.activityPi(context, 2101) {
            putExtra(MainActivity.EXTRA_OPEN_TAB, "STATS")
        }
        val togglePi = ArcWidgetUpdater.broadcastPi(context, javaClass, 2102, ACTION_TOGGLE)

        rv.setOnClickPendingIntent(R.id.hit_header, openStatsPi)
        rv.setOnClickPendingIntent(R.id.hit_main, openStatsPi)
        rv.setOnClickPendingIntent(R.id.hit_toggle, togglePi)

        ids.forEach { appWidgetManager.updateAppWidget(it, rv) }
    }

    companion object {
        const val ACTION_REFRESH = "com.arc.app.widget.STUDY_BREAKDOWN_REFRESH"
        const val ACTION_TOGGLE = "com.arc.app.widget.STUDY_BREAKDOWN_TOGGLE"
    }
}

/**
 * WIDGET 3 (4×3): Up Next & Schedule Agenda — Direct home-screen task check-off, Today/Upcoming switch, Quick-Add, and 1-tap Focus play.
 */
class TaskReminderWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_CYCLE -> {
                val sp = context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
                val next = 1 - sp.getInt(PREF_AGENDA_MODE, 0)
                sp.edit().putInt(PREF_AGENDA_MODE, next).apply()
                val mgr = AppWidgetManager.getInstance(context)
                onUpdate(context, mgr, ArcWidgetUpdater.validIds(context, javaClass, null))
            }
            ACTION_TOGGLE_TASK -> {
                val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
                val app = context.applicationContext as? ArcApplication
                if (taskId > 0L && app != null) {
                    val pendingResult = goAsync()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val updated = app.repository.toggleTaskDone(taskId)
                            if (updated != null) {
                                if (updated.isDone) {
                                    app.alarmScheduler.cancelTaskAlarm(updated.id)
                                } else if (updated.alarmEnabled) {
                                    app.alarmScheduler.scheduleTaskAlarm(updated)
                                }
                            }
                            ArcWidgetUpdater.refreshAll(app)
                        } finally {
                            pendingResult.finish()
                        }
                    }
                }
            }
            ACTION_REFRESH -> {
                val mgr = AppWidgetManager.getInstance(context)
                onUpdate(context, mgr, ArcWidgetUpdater.validIds(context, javaClass, null))
            }
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val app = context.applicationContext as? ArcApplication ?: return
        val ids = ArcWidgetUpdater.validIds(context, javaClass, appWidgetIds)
        if (ids.isEmpty()) return

        val sp = context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
        val mode = sp.getInt(PREF_AGENDA_MODE, 0) // 0 = Today & Overdue, 1 = Upcoming
        val c = WidgetCanvasKit.resolveColors(context, app)

        val todayEpoch = LocalDate.now().toEpochDay()
        val allTasks = app.repository.tasks.value

        val orderedList: List<ArcTask>
        val pendingCount: Int
        if (mode == 0) {
            val pendingToday = allTasks
                .filter { it.dueEpochDay <= todayEpoch && !it.isDone }
                .sortedWith(compareBy<ArcTask>({ it.dueEpochDay }, { it.alarmHour ?: 99 }, { it.alarmMinute ?: 99 }, { it.id }))
            val doneToday = allTasks
                .filter { it.dueEpochDay == todayEpoch && it.isDone }
                .sortedByDescending { it.id }
            pendingCount = pendingToday.size
            orderedList = pendingToday + doneToday
        } else {
            val upcoming = allTasks
                .filter { it.dueEpochDay > todayEpoch && !it.isDone }
                .sortedWith(compareBy<ArcTask>({ it.dueEpochDay }, { it.alarmHour ?: 99 }, { it.alarmMinute ?: 99 }, { it.id }))
            pendingCount = upcoming.size
            orderedList = upcoming
        }

        val featured = orderedList.firstOrNull { !it.isDone } ?: orderedList.firstOrNull()
        val rows = orderedList.filter { it.id != featured?.id }.take(3)

        val w = 480
        val h = 330
        val (bmp, canvas) = WidgetCanvasKit.createShellBitmap(w, h, c, cornerRadius = 36f)

        // Header band (0..56, 17%)
        val kickerText = if (mode == 0) {
            "TODAY'S AGENDA · $pendingCount LEFT"
        } else {
            "UPCOMING WORK · $pendingCount SCHEDULED"
        }
        val kickerPaint = WidgetCanvasKit.textPaint(c.mute, 14.5f, bold = true).apply { letterSpacing = 0.05f }
        canvas.drawText(WidgetCanvasKit.ellipsize(kickerText, kickerPaint, 255f), 22f, 36f, kickerPaint)

        // Quick-add "+" pill on far right, mode toggle pill next to it
        val plusRect = WidgetCanvasKit.drawPill(
            canvas = canvas,
            rightX = w - 20f,
            centerY = 31f,
            text = "＋",
            bgColor = c.acc,
            textColor = c.onAcc,
            textSize = 18f,
            padH = 13f,
            height = 31f
        )
        WidgetCanvasKit.drawPill(
            canvas = canvas,
            rightX = plusRect.left - 8f,
            centerY = 31f,
            text = if (mode == 0) "Today ⇄" else "Upcoming ⇄",
            bgColor = c.accSoft,
            textColor = c.acc,
            borderColor = c.line,
            textSize = 14.5f,
            padH = 12f,
            height = 31f
        )

        // Featured UP NEXT card (56..139, 25%)
        val featRect = RectF(20f, 60f, w - 20f, 134f)
        if (featured != null) {
            val cardBg = if (featured.isDone) c.surface else c.accSoft
            canvas.drawRoundRect(featRect, 18f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardBg })
            canvas.drawRoundRect(
                featRect, 18f, 18f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = c.line
                    style = Paint.Style.STROKE
                    strokeWidth = 1.4f
                }
            )
            // Left accent bar
            val barRect = RectF(featRect.left, featRect.top + 11f, featRect.left + 5.5f, featRect.bottom - 11f)
            canvas.drawRoundRect(
                barRect, 3f, 3f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (featured.isDone) c.ok else c.acc }
            )

            // Check circle on left (x = 46)
            drawCheckCircle(canvas, cx = 46f, cy = featRect.centerY(), r = 12f, done = featured.isDone, c = c)

            // Play button on right (cx = w - 48)
            val playCx = w - 48f
            val playCy = featRect.centerY()
            canvas.drawCircle(playCx, playCy, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.acc })
            val playTp = WidgetCanvasKit.textPaint(c.onAcc, 15.5f, bold = true, align = Paint.Align.CENTER)
            canvas.drawText("▶", playCx + 1f, playCy - (playTp.descent() + playTp.ascent()) / 2f, playTp)

            val badgeTime = taskBadgeLabel(featured, todayEpoch, includePrefix = true)
            val badgeTp = WidgetCanvasKit.textPaint(if (featured.isDone) c.ok else c.acc, 13f, bold = true)
            canvas.drawText(
                WidgetCanvasKit.ellipsize(badgeTime, badgeTp, w - 160f),
                70f,
                featRect.top + 27f,
                badgeTp
            )

            val titleTp = WidgetCanvasKit.textPaint(
                if (featured.isDone) c.mute else c.ink,
                17.5f,
                bold = true
            ).apply {
                isStrikeThruText = featured.isDone
            }
            canvas.drawText(
                WidgetCanvasKit.ellipsize(featured.title, titleTp, w - 155f),
                70f,
                featRect.top + 54f,
                titleTp
            )
        } else {
            canvas.drawRoundRect(featRect, 18f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.okSoft })
            val okTp = WidgetCanvasKit.textPaint(c.ok, 17.5f, bold = true, align = Paint.Align.CENTER)
            val subTp = WidgetCanvasKit.textPaint(c.mute, 14f, bold = false, align = Paint.Align.CENTER)
            val msg = if (mode == 0) "✓ All clear for today!" else "No upcoming tasks scheduled"
            canvas.drawText(msg, w / 2f, featRect.top + 33f, okTp)
            canvas.drawText("Tap ＋ above to add a task or switch Today ⇄ Upcoming", w / 2f, featRect.top + 56f, subTp)
        }

        // 3 Secondary Task Rows matching 19%, 19%, 20% vertical bands
        val rowBands = listOf(143f to 198f, 205f to 260f, 267f to 322f)
        rowBands.forEachIndexed { idx, (topY, botY) ->
            val rowRect = RectF(20f, topY, w - 20f, botY)
            val task = rows.getOrNull(idx)
            if (task != null) {
                canvas.drawRoundRect(rowRect, 15f, 15f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.surface })
                drawCheckCircle(canvas, cx = 46f, cy = rowRect.centerY(), r = 11f, done = task.isDone, c = c)

                val chip = taskBadgeLabel(task, todayEpoch, includePrefix = false)
                var maxTitleW = w - 114f
                if (chip.isNotBlank()) {
                    val chipRect = WidgetCanvasKit.drawPill(
                        canvas = canvas,
                        rightX = rowRect.right - 12f,
                        centerY = rowRect.centerY(),
                        text = chip,
                        bgColor = if (task.isDone) c.okSoft else c.accSoft,
                        textColor = if (task.isDone) c.ok else c.acc,
                        textSize = 12.5f,
                        padH = 10f,
                        height = 24f
                    )
                    maxTitleW = (chipRect.left - 80f).coerceAtLeast(110f)
                }

                val rowTp = WidgetCanvasKit.textPaint(
                    if (task.isDone) c.mute else c.ink,
                    15.5f,
                    bold = !task.isDone
                ).apply {
                    isStrikeThruText = task.isDone
                }
                val base = rowRect.centerY() - (rowTp.descent() + rowTp.ascent()) / 2f
                canvas.drawText(WidgetCanvasKit.ellipsize(task.title, rowTp, maxTitleW), 70f, base, rowTp)
            } else if (featured != null && idx == 0 && rows.isEmpty()) {
                val hintTp = WidgetCanvasKit.textPaint(c.mute, 14f, bold = false, align = Paint.Align.CENTER)
                canvas.drawText("No more tasks in this list · Tap circle to mark done", w / 2f, rowRect.centerY() + 5f, hintTp)
            }
        }

        val rv = RemoteViews(context.packageName, R.layout.widget_canvas_agenda)
        rv.setImageViewBitmap(R.id.widget_canvas, bmp)

        val openTodayPi = ArcWidgetUpdater.activityPi(context, 3100) {
            putExtra(MainActivity.EXTRA_OPEN_TAB, "TODAY")
        }
        val cycleModePi = ArcWidgetUpdater.broadcastPi(context, javaClass, 3101, ACTION_CYCLE)
        val quickAddPi = ArcWidgetUpdater.activityPi(context, 3102) {
            putExtra(MainActivity.EXTRA_OPEN_QUICK_ADD, true)
        }

        rv.setOnClickPendingIntent(R.id.hit_header_main, openTodayPi)
        rv.setOnClickPendingIntent(R.id.hit_mode_toggle, cycleModePi)
        rv.setOnClickPendingIntent(R.id.hit_quick_add, quickAddPi)

        if (featured != null) {
            rv.setOnClickPendingIntent(
                R.id.hit_feat_chk,
                ArcWidgetUpdater.broadcastPi(context, javaClass, 3200 + (featured.id % 500).toInt(), ACTION_TOGGLE_TASK) {
                    putExtra(EXTRA_TASK_ID, featured.id)
                }
            )
            rv.setOnClickPendingIntent(
                R.id.hit_feat_body,
                ArcWidgetUpdater.activityPi(context, 3300 + (featured.id % 500).toInt()) {
                    putExtra(MainActivity.EXTRA_OPEN_TASK_DETAIL_ID, featured.id)
                }
            )
            rv.setOnClickPendingIntent(
                R.id.hit_feat_play,
                ArcWidgetUpdater.activityPi(context, 3400 + (featured.id % 500).toInt()) {
                    putExtra(MainActivity.EXTRA_OPEN_FOCUS_TASK_ID, featured.id)
                }
            )
        } else {
            rv.setOnClickPendingIntent(R.id.hit_feat_chk, openTodayPi)
            rv.setOnClickPendingIntent(R.id.hit_feat_body, openTodayPi)
            rv.setOnClickPendingIntent(R.id.hit_feat_play, quickAddPi)
        }

        val chkIds = intArrayOf(R.id.hit_chk_1, R.id.hit_chk_2, R.id.hit_chk_3)
        val rowIds = intArrayOf(R.id.hit_row_1, R.id.hit_row_2, R.id.hit_row_3)
        for (i in 0..2) {
            val t = rows.getOrNull(i)
            if (t != null) {
                rv.setOnClickPendingIntent(
                    chkIds[i],
                    ArcWidgetUpdater.broadcastPi(context, javaClass, 3500 + i * 200 + (t.id % 190).toInt(), ACTION_TOGGLE_TASK) {
                        putExtra(EXTRA_TASK_ID, t.id)
                    }
                )
                rv.setOnClickPendingIntent(
                    rowIds[i],
                    ArcWidgetUpdater.activityPi(context, 4200 + i * 200 + (t.id % 190).toInt()) {
                        putExtra(MainActivity.EXTRA_OPEN_TASK_DETAIL_ID, t.id)
                    }
                )
            } else {
                rv.setOnClickPendingIntent(chkIds[i], openTodayPi)
                rv.setOnClickPendingIntent(rowIds[i], openTodayPi)
            }
        }

        ids.forEach { appWidgetManager.updateAppWidget(it, rv) }
    }

    private fun drawCheckCircle(canvas: Canvas, cx: Float, cy: Float, r: Float, done: Boolean, c: WidgetColors) {
        if (done) {
            canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.ok })
            val tp = WidgetCanvasKit.textPaint(0xFF0A1510.toInt(), r * 1.25f, bold = true, align = Paint.Align.CENTER)
            canvas.drawText("✓", cx, cy - (tp.descent() + tp.ascent()) / 2f, tp)
        } else {
            canvas.drawCircle(
                cx, cy, r,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = c.acc
                    style = Paint.Style.STROKE
                    strokeWidth = 2.4f
                }
            )
        }
    }

    private fun taskBadgeLabel(t: ArcTask, todayEpoch: Long, includePrefix: Boolean): String {
        val dayPart = when {
            t.dueEpochDay < todayEpoch -> "Overdue"
            t.dueEpochDay == todayEpoch -> if (includePrefix) "UP NEXT" else ""
            t.dueEpochDay == todayEpoch + 1L -> "Tomorrow"
            else -> t.dueDate.format(DateTimeFormatter.ofPattern("MMM d", Locale.US))
        }
        val timePart = when {
            t.timeLabel.isNotBlank() -> t.timeLabel.take(15)
            t.alarmEnabled && t.alarmHour != null && t.alarmMinute != null ->
                LocalTime.of(t.alarmHour, t.alarmMinute).format(DateTimeFormatter.ofPattern("h:mm a", Locale.US))
            else -> t.subject.take(12)
        }
        val bell = if (t.alarmEnabled) "🔔 " else ""
        return when {
            dayPart.isNotBlank() && timePart.isNotBlank() -> "$dayPart · $bell$timePart"
            dayPart.isNotBlank() -> dayPart
            else -> "$bell$timePart"
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.arc.app.widget.REMINDERS_REFRESH"
        const val ACTION_CYCLE = "com.arc.app.widget.REMINDERS_CYCLE_MODE"
        const val ACTION_TOGGLE_TASK = "com.arc.app.widget.REMINDERS_TOGGLE_TASK"
        const val EXTRA_TASK_ID = "extra_widget_task_id"
    }
}

/**
 * WIDGET 4 (4×2): 35-Day Streak Heatmap — GitHub-style 5-week focus consistency matrix + live collector crest.
 */
class StreakHeatmapWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            val mgr = AppWidgetManager.getInstance(context)
            onUpdate(context, mgr, ArcWidgetUpdater.validIds(context, javaClass, null))
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val app = context.applicationContext as? ArcApplication ?: return
        val ids = ArcWidgetUpdater.validIds(context, javaClass, appWidgetIds)
        if (ids.isEmpty()) return

        val c = WidgetCanvasKit.resolveColors(context, app)
        val sessions = app.repository.sessions.value
        val tasks = app.repository.tasks.value
        val streak = app.repository.computeCurrentStreak(sessions, tasks)
        val best = max(streak, app.repository.computeBestStreak(sessions, tasks))
        val goalMins = app.preferences.settings.value.dailyStudyGoalMinutes.coerceAtLeast(30)
        val milestone = StreakMilestones.all.lastOrNull { max(streak, best) >= it.days }
        val crestTitle = milestone?.badgeName ?: if (streak > 0) "Spark Starter" else "Begin Today"

        val w = 480
        val h = 250
        val (bmp, canvas) = WidgetCanvasKit.createShellBitmap(w, h, c, cornerRadius = 36f)

        // Header
        val kickerPaint = WidgetCanvasKit.textPaint(c.mute, 14.5f, bold = true).apply { letterSpacing = 0.06f }
        canvas.drawText("CONSISTENCY MATRIX · LAST 35 DAYS", 24f, 36f, kickerPaint)

        WidgetCanvasKit.drawPill(
            canvas = canvas,
            rightX = w - 22f,
            centerY = 31f,
            text = "Best: ${best}d",
            bgColor = c.accSoft,
            textColor = c.acc,
            borderColor = c.line,
            textSize = 15f,
            padH = 13f,
            height = 29f
        )

        // Left streak hero column
        val bigStreakPaint = WidgetCanvasKit.textPaint(c.acc, 42f, bold = true)
        canvas.drawText("🔥 ${streak}d", 24f, 118f, bigStreakPaint)

        val subPaint = WidgetCanvasKit.textPaint(c.mute, 15.5f, bold = true)
        canvas.drawText(if (streak == 1) "1 active day" else "Active study streak", 26f, 145f, subPaint)

        // Collector crest pill aligned left
        val crestText = "✦ $crestTitle"
        val crestTp = WidgetCanvasKit.textPaint(c.ok, 14.5f, bold = true)
        val crestW = min(168f, crestTp.measureText(crestText) + 24f)
        val crestRect = RectF(24f, 168f, 24f + crestW, 198f)
        canvas.drawRoundRect(crestRect, 15f, 15f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.okSoft })
        canvas.drawText(
            WidgetCanvasKit.ellipsize(crestText, crestTp, crestW - 18f),
            33f,
            crestRect.centerY() - (crestTp.descent() + crestTp.ascent()) / 2f,
            crestTp
        )

        // Right 7x5 35-day intensity matrix
        val todayEpoch = LocalDate.now().toEpochDay()
        val startEpoch = todayEpoch - 34L
        val minsByDay = sessions
            .filter { it.dateEpochDay in startEpoch..todayEpoch }
            .groupBy { it.dateEpochDay }
            .mapValues { (_, l) -> l.sumOf { it.durationSeconds } / 60 }
        val doneTasksByDay = tasks
            .filter { it.isDone && it.dueEpochDay in startEpoch..todayEpoch }
            .groupingBy { it.dueEpochDay }
            .eachCount()

        val gridLeft = 206f
        val gridTop = 64f
        val cols = 7
        val rowsCount = 5
        val gap = 6.5f
        val cellW = ((w - 24f) - gridLeft - gap * (cols - 1)) / cols.toFloat()
        val cellH = ((h - 24f) - gridTop - gap * (rowsCount - 1)) / rowsCount.toFloat()

        for (i in 0 until 35) {
            val dayEpoch = startEpoch + i
            val r = i / cols
            val col = i % cols
            val left = gridLeft + col * (cellW + gap)
            val top = gridTop + r * (cellH + gap)
            val cellRect = RectF(left, top, left + cellW, top + cellH)

            val mins = minsByDay[dayEpoch] ?: 0
            val doneCnt = doneTasksByDay[dayEpoch] ?: 0
            val effectiveScore = mins + doneCnt * 25

            val cellColor = when {
                effectiveScore <= 0 -> c.surface
                mins >= goalMins || effectiveScore >= 140 -> c.ok
                effectiveScore >= 80 -> WidgetCanvasKit.blendArgb(c.bg, c.acc, 0.86f)
                effectiveScore >= 35 -> WidgetCanvasKit.blendArgb(c.bg, c.acc, 0.58f)
                else -> WidgetCanvasKit.blendArgb(c.bg, c.acc, 0.34f)
            }
            canvas.drawRoundRect(cellRect, 7f, 7f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cellColor })

            if (dayEpoch == todayEpoch) {
                canvas.drawRoundRect(
                    cellRect, 7f, 7f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = c.ink
                        style = Paint.Style.STROKE
                        strokeWidth = 2f
                    }
                )
            }
        }

        val rv = RemoteViews(context.packageName, R.layout.widget_canvas_heatmap)
        rv.setImageViewBitmap(R.id.widget_canvas, bmp)
        rv.setOnClickPendingIntent(
            R.id.hit_main,
            ArcWidgetUpdater.activityPi(context, 4901) {
                putExtra(MainActivity.EXTRA_OPEN_STREAK, true)
            }
        )

        ids.forEach { appWidgetManager.updateAppWidget(it, rv) }
    }

    companion object {
        const val ACTION_REFRESH = "com.arc.app.widget.STREAK_HEATMAP_REFRESH"
    }
}

/**
 * WIDGET 5 (4×2): Active Study Roadmap — Course milestone progress bar, completion %, and 1-tap Next Block Focus launcher.
 */
class ActivePlanWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            val mgr = AppWidgetManager.getInstance(context)
            onUpdate(context, mgr, ArcWidgetUpdater.validIds(context, javaClass, null))
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val app = context.applicationContext as? ArcApplication ?: return
        val ids = ArcWidgetUpdater.validIds(context, javaClass, appWidgetIds)
        if (ids.isEmpty()) return

        val c = WidgetCanvasKit.resolveColors(context, app)
        val plans = app.repository.plans.value
        val activePlan = plans.firstOrNull { it.isActive } ?: plans.firstOrNull()
        val allTasks = app.repository.tasks.value
        val todayEpoch = LocalDate.now().toEpochDay()

        val w = 480
        val h = 250
        val (bmp, canvas) = WidgetCanvasKit.createShellBitmap(w, h, c, cornerRadius = 36f)
        val rv = RemoteViews(context.packageName, R.layout.widget_canvas_plan)

        if (activePlan == null) {
            val kickerPaint = WidgetCanvasKit.textPaint(c.mute, 14.5f, bold = true).apply { letterSpacing = 0.06f }
            canvas.drawText("ACTIVE STUDY ROADMAP", 24f, 38f, kickerPaint)

            val titlePaint = WidgetCanvasKit.textPaint(c.ink, 23f, bold = true)
            canvas.drawText("No Study Roadmap Active Yet", 24f, 88f, titlePaint)

            val subPaint = WidgetCanvasKit.textPaint(c.mute, 15.5f, bold = false)
            canvas.drawText("Import a Markdown, PDF, or DOCX syllabus to auto-schedule daily blocks.", 24f, 118f, subPaint)

            val ctaRect = RectF(24f, 168f, w - 24f, 222f)
            canvas.drawRoundRect(ctaRect, 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.accSoft })
            canvas.drawRoundRect(
                ctaRect, 16f, 16f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = c.line
                    style = Paint.Style.STROKE
                    strokeWidth = 1.5f
                }
            )
            val ctaTp = WidgetCanvasKit.textPaint(c.acc, 16.5f, bold = true, align = Paint.Align.CENTER)
            canvas.drawText("＋ Open Plans & Import Roadmap", ctaRect.centerX(), ctaRect.centerY() + 6f, ctaTp)

            val openPlansPi = ArcWidgetUpdater.activityPi(context, 5100) {
                putExtra(MainActivity.EXTRA_OPEN_TAB, "PLANS")
            }
            rv.setImageViewBitmap(R.id.widget_canvas, bmp)
            rv.setOnClickPendingIntent(R.id.hit_main, openPlansPi)
            rv.setOnClickPendingIntent(R.id.hit_next_body, openPlansPi)
            rv.setOnClickPendingIntent(R.id.hit_plan_play, openPlansPi)
            ids.forEach { appWidgetManager.updateAppWidget(it, rv) }
            return
        }

        val planTasks = allTasks.filter { it.planId == activePlan.id }
            .sortedWith(compareBy<ArcTask>({ it.dueEpochDay }, { it.alarmHour ?: 99 }, { it.alarmMinute ?: 99 }, { it.id }))
        val totalBlocks = planTasks.size
        val doneBlocks = planTasks.count { it.isDone }
        val pct = if (totalBlocks > 0) ((doneBlocks * 100f) / totalBlocks.toFloat()).roundToInt() else activePlan.progressPct
        val totalDays = activePlan.totalDays.coerceAtLeast(1)
        val elapsedDays = ((todayEpoch - activePlan.startEpochDay).toInt() + 1).coerceIn(1, totalDays)

        val nextTask = planTasks.firstOrNull { !it.isDone && it.dueEpochDay >= todayEpoch }
            ?: planTasks.firstOrNull { !it.isDone }

        // Header
        val statusWord = when {
            pct >= 100 -> "COMPLETED"
            nextTask != null && nextTask.dueEpochDay < todayEpoch -> "CATCH-UP"
            else -> "ON SCHEDULE"
        }
        val kickerPaint = WidgetCanvasKit.textPaint(c.mute, 14f, bold = true).apply { letterSpacing = 0.06f }
        canvas.drawText("ACTIVE ROADMAP · $statusWord", 24f, 35f, kickerPaint)

        WidgetCanvasKit.drawPill(
            canvas = canvas,
            rightX = w - 22f,
            centerY = 30f,
            text = "Day $elapsedDays of $totalDays",
            bgColor = c.accSoft,
            textColor = c.acc,
            borderColor = c.line,
            textSize = 14.5f,
            padH = 12f,
            height = 28f
        )

        // Percentage badge on right
        val pctBadgeText = "$pct%"
        val pctTp = WidgetCanvasKit.textPaint(c.ok, 24f, bold = true, align = Paint.Align.CENTER)
        val pctW = max(72f, pctTp.measureText(pctBadgeText) + 26f)
        val pctRect = RectF(w - 22f - pctW, 56f, w - 22f, 106f)
        canvas.drawRoundRect(pctRect, 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.okSoft })
        canvas.drawText(pctBadgeText, pctRect.centerX(), pctRect.centerY() - (pctTp.descent() + pctTp.ascent()) / 2f, pctTp)

        // Plan title & current milestone subtitle
        val maxHeroW = pctRect.left - 38f
        val titleTp = WidgetCanvasKit.textPaint(c.ink, 22f, bold = true)
        canvas.drawText(WidgetCanvasKit.ellipsize(activePlan.title, titleTp, maxHeroW), 24f, 77f, titleTp)

        val phaseLabel = nextTask?.let {
            val parts = listOfNotNull(
                it.subject.takeIf { s -> s.isNotBlank() },
                if (totalBlocks > 0) "$doneBlocks/$totalBlocks blocks done" else null
            )
            parts.joinToString(" · ")
        } ?: "${activePlan.months.size} months · $doneBlocks/$totalBlocks blocks completed"
        val phaseTp = WidgetCanvasKit.textPaint(c.mute, 15f, bold = false)
        canvas.drawText(WidgetCanvasKit.ellipsize(phaseLabel, phaseTp, maxHeroW), 24f, 102f, phaseTp)

        // Horizontal progress track (y: 122..135)
        val trackRect = RectF(24f, 122f, w - 24f, 135f)
        canvas.drawRoundRect(trackRect, 7f, 7f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.surface })
        if (pct > 0) {
            val fillW = max(14f, trackRect.width() * (pct.coerceIn(1, 100) / 100f))
            val fillRect = RectF(trackRect.left, trackRect.top, trackRect.left + fillW, trackRect.bottom)
            val progPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    fillRect.left, 0f, trackRect.right, 0f,
                    c.acc, c.ok,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(fillRect, 7f, 7f, progPaint)
        }

        // Bottom Next Block card (y: 152..228, matches bottom 34% hit zone)
        val nextRect = RectF(22f, 152f, w - 22f, 228f)
        canvas.drawRoundRect(nextRect, 17f, 17f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.surface })
        canvas.drawRoundRect(
            nextRect, 17f, 17f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = c.line
                style = Paint.Style.STROKE
                strokeWidth = 1.4f
            }
        )

        val openPlanPi = ArcWidgetUpdater.activityPi(context, 5200 + (activePlan.id % 400).toInt()) {
            putExtra(MainActivity.EXTRA_OPEN_PLAN_ID, activePlan.id)
        }

        if (nextTask != null) {
            val timeChip = when {
                nextTask.timeLabel.isNotBlank() -> "🔔 ${nextTask.timeLabel}"
                nextTask.alarmEnabled && nextTask.alarmHour != null && nextTask.alarmMinute != null ->
                    "🔔 " + LocalTime.of(nextTask.alarmHour, nextTask.alarmMinute)
                        .format(DateTimeFormatter.ofPattern("h:mm a", Locale.US))
                nextTask.dueEpochDay == todayEpoch -> "TODAY"
                nextTask.dueEpochDay == todayEpoch + 1L -> "TOMORROW"
                else -> nextTask.dueDate.format(DateTimeFormatter.ofPattern("MMM d", Locale.US))
            }
            val nkTp = WidgetCanvasKit.textPaint(c.acc, 13f, bold = true)
            canvas.drawText(
                WidgetCanvasKit.ellipsize("NEXT BLOCK · $timeChip", nkTp, w - 130f),
                38f,
                nextRect.top + 27f,
                nkTp
            )

            val ntTp = WidgetCanvasKit.textPaint(c.ink, 16.5f, bold = true)
            canvas.drawText(
                WidgetCanvasKit.ellipsize(nextTask.title, ntTp, w - 130f),
                38f,
                nextRect.top + 54f,
                ntTp
            )

            val playCx = w - 52f
            val playCy = nextRect.centerY()
            canvas.drawCircle(playCx, playCy, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.acc })
            val playTp = WidgetCanvasKit.textPaint(c.onAcc, 15.5f, bold = true, align = Paint.Align.CENTER)
            canvas.drawText("▶", playCx + 1f, playCy - (playTp.descent() + playTp.ascent()) / 2f, playTp)

            rv.setOnClickPendingIntent(
                R.id.hit_next_body,
                ArcWidgetUpdater.activityPi(context, 5600 + (nextTask.id % 400).toInt()) {
                    putExtra(MainActivity.EXTRA_OPEN_TASK_DETAIL_ID, nextTask.id)
                }
            )
            rv.setOnClickPendingIntent(
                R.id.hit_plan_play,
                ArcWidgetUpdater.activityPi(context, 6000 + (nextTask.id % 400).toInt()) {
                    putExtra(MainActivity.EXTRA_OPEN_FOCUS_TASK_ID, nextTask.id)
                }
            )
        } else {
            val doneTp = WidgetCanvasKit.textPaint(c.ok, 16.5f, bold = true, align = Paint.Align.CENTER)
            canvas.drawText("🎉 All blocks in this study roadmap are complete!", w / 2f, nextRect.centerY() + 6f, doneTp)
            rv.setOnClickPendingIntent(R.id.hit_next_body, openPlanPi)
            rv.setOnClickPendingIntent(R.id.hit_plan_play, openPlanPi)
        }

        rv.setImageViewBitmap(R.id.widget_canvas, bmp)
        rv.setOnClickPendingIntent(R.id.hit_main, openPlanPi)

        ids.forEach { appWidgetManager.updateAppWidget(it, rv) }
    }

    companion object {
        const val ACTION_REFRESH = "com.arc.app.widget.ACTIVE_PLAN_REFRESH"
    }
}
