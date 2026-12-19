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
import android.os.Bundle
import android.text.TextPaint
import android.text.TextUtils
import android.widget.RemoteViews
import androidx.compose.ui.graphics.toArgb
import com.arc.app.ArcApplication
import com.arc.app.MainActivity
import com.arc.app.R
import com.arc.app.domain.ArcTask
import com.arc.app.domain.StreakMilestones
import com.arc.app.domain.ThemePreference
import com.arc.app.service.LiveAmbientEffect
import com.arc.app.service.LiveWeatherService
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
import kotlin.math.sqrt

private const val WIDGET_PREFS = "arc_widgets_v217"
private const val PREF_CHART_BARS = "chart_mode_bars"
private const val PREF_AGENDA_MODE = "agenda_mode"

private enum class TextWeight { REGULAR, MEDIUM, BOLD }

private data class WidgetColors(
    val bg: Int,
    val bgTop: Int,
    val surface: Int,
    val surfaceStrong: Int,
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

/**
 * Exact native-DPI surface matched to the live launcher cell's dp width & height so circles
 * never stretch, text renders at native Retina sharpness, and padding scales in true dp units.
 */
private class WidgetSurface(
    val bmp: Bitmap,
    val canvas: Canvas,
    val w: Float,
    val h: Float,
    private val pxPerDp: Float
) {
    fun dp(value: Float): Float = value * pxPerDp
}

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
    private val tfRegular: Typeface by lazy { Typeface.create("sans-serif", Typeface.NORMAL) }
    private val tfMedium: Typeface by lazy { Typeface.create("sans-serif-medium", Typeface.NORMAL) }
    private val tfBold: Typeface by lazy { Typeface.create("sans-serif", Typeface.BOLD) }

    fun resolveColors(context: Context, app: ArcApplication): WidgetColors {
        val settings = app.preferences.settings.value
        val nightMask = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        val sysDark = nightMask == Configuration.UI_MODE_NIGHT_YES
        val curHour = LocalTime.now().hour
        val p: ArcPalette = resolvePalette(settings, curHour, sysDark)
        val hasSnowCap = settings.theme == ThemePreference.CHRISTMAS_NOEL ||
            (settings.theme == ThemePreference.LIVING_SKY &&
                LiveWeatherService.resolveAmbientEffect(settings, curHour) == LiveAmbientEffect.WINTER_SNOW &&
                LiveWeatherService.isSnowingWmo(if (LiveWeatherService.hasFreshWeather(settings)) settings.liveWeatherCode else -1))
        val bgArgb = p.bg.toArgb()
        val cardArgb = p.card.toArgb()
        val bgTop = if (p.isDark) blendArgb(cardArgb, 0xFFFFFFFF.toInt(), 0.045f) else cardArgb
        val bgBottom = if (p.isDark) blendArgb(bgArgb, cardArgb, 0.42f) else blendArgb(cardArgb, bgArgb, 0.52f)
        val surface = if (p.isDark) withAlpha(0xFFFFFFFF.toInt(), 15) else withAlpha(p.ink.toArgb(), 12)
        val surfaceStrong = if (p.isDark) withAlpha(0xFFFFFFFF.toInt(), 24) else withAlpha(p.ink.toArgb(), 19)
        val accArgb = p.acc.toArgb()
        val onAcc = if (luminance(accArgb) > 0.52f) 0xFF10141E.toInt() else 0xFFFFFFFF.toInt()
        return WidgetColors(
            bg = bgBottom,
            bgTop = bgTop,
            surface = surface,
            surfaceStrong = surfaceStrong,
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
            isNoel = hasSnowCap
        )
    }

    /**
     * Resolves the real widget cell dimensions in dp from AppWidgetManager options and allocates
     * a crisp native-density Canvas shell (up to ~900K pixels per widget, zero fitXY stretching).
     */
    fun createWidgetSurface(
        context: Context,
        mgr: AppWidgetManager,
        widgetId: Int,
        c: WidgetColors,
        defaultWdp: Float,
        defaultHdp: Float,
        minWdp: Float,
        minHdp: Float,
        cornerDp: Float = 26f
    ): WidgetSurface {
        val opts: Bundle? = runCatching { mgr.getAppWidgetOptions(widgetId) }.getOrNull()
        val isLandscape = context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

        val rawW = if (opts != null) {
            if (isLandscape) {
                opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0)
                    .takeIf { it > 0 } ?: opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
            } else {
                opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
            }
        } else 0

        val rawH = if (opts != null) {
            if (isLandscape) {
                opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
            } else {
                opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0)
                    .takeIf { it > 0 } ?: opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
            }
        } else 0

        // Preserve the exact live launcher cell aspect ratio (rawW : rawH) via uniform scaling so fitCenter never letterboxes or shifts XML hit-zones!
        var wDp = if (rawW > 0) rawW.toFloat() else defaultWdp
        var hDp = if (rawH > 0) rawH.toFloat() else defaultHdp
        val minScale = max(minWdp / wDp.coerceAtLeast(1f), minHdp / hDp.coerceAtLeast(1f))
        if (minScale > 1f) {
            wDp *= minScale
            hDp *= minScale
        }
        val maxScale = min(560f / wDp.coerceAtLeast(1f), 520f / hDp.coerceAtLeast(1f))
        if (maxScale < 1f) {
            wDp *= maxScale
            hDp *= maxScale
        }

        val displayDensity = context.resources.displayMetrics.density.coerceIn(2.0f, 3.5f)
        val maxPixels = 880_000f
        var pxPerDp = displayDensity
        if ((wDp * pxPerDp) * (hDp * pxPerDp) > maxPixels) {
            pxPerDp = sqrt(maxPixels / (wDp * hDp))
        }

        val minPxScale = max(240f / (wDp * pxPerDp), 160f / (hDp * pxPerDp))
        if (minPxScale > 1f) pxPerDp *= minPxScale

        val wPx = (wDp * pxPerDp).roundToInt().coerceAtLeast(240)
        val hPx = (hDp * pxPerDp).roundToInt().coerceAtLeast(160)
        val bmp = Bitmap.createBitmap(wPx, hPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val wf = wPx.toFloat()
        val hf = hPx.toFloat()
        val inset = max(1f, pxPerDp * 0.6f)
        val rad = cornerDp * pxPerDp
        val rect = RectF(inset, inset, wf - inset, hf - inset)

        val clipPath = Path().apply {
            addRoundRect(rect, rad, rad, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(clipPath)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            isDither = true
            shader = LinearGradient(
                0f, 0f, wf * 0.85f, hf,
                c.bgTop, c.bg,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, rad, rad, bgPaint)

        // Soft ambient top-left tint
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            isDither = true
            shader = LinearGradient(
                0f, 0f, wf * 0.5f, hf * 0.5f,
                withAlpha(c.acc, if (c.isDark) 20 else 14),
                0x00000000,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(rect, glowPaint)

        // Winter Noel subtle frosted snow-cap inside top border
        if (c.isNoel) {
            val capBase = 2.8f * pxPerDp
            val capDip = 7.4f * pxPerDp
            val snowPath = Path().apply {
                moveTo(0f, 0f)
                lineTo(wf, 0f)
                lineTo(wf, capBase)
                cubicTo(wf * 0.84f, capDip, wf * 0.70f, capBase * 0.8f, wf * 0.54f, capDip * 0.85f)
                cubicTo(wf * 0.38f, capDip, wf * 0.22f, capBase, 0f, capDip * 0.72f)
                close()
            }
            canvas.drawPath(
                snowPath,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = withAlpha(0xFFF4FAFF.toInt(), 205)
                    style = Paint.Style.FILL
                }
            )
        }
        canvas.restore()

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(c.line, if (c.isDark) 185 else 215)
            style = Paint.Style.STROKE
            strokeWidth = max(1f, pxPerDp * 0.9f)
        }
        canvas.drawRoundRect(rect, rad, rad, borderPaint)

        return WidgetSurface(bmp, canvas, wf, hf, pxPerDp)
    }

    fun textPaint(
        colorArgb: Int,
        sizePx: Float,
        weight: TextWeight = TextWeight.REGULAR,
        align: Paint.Align = Paint.Align.LEFT
    ): TextPaint = TextPaint(
        Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG or Paint.LINEAR_TEXT_FLAG
    ).apply {
        color = colorArgb
        textSize = sizePx
        textAlign = align
        hinting = Paint.HINTING_ON
        typeface = when (weight) {
            TextWeight.BOLD -> tfBold
            TextWeight.MEDIUM -> tfMedium
            TextWeight.REGULAR -> tfRegular
        }
    }

    fun ellipsize(text: String, paint: TextPaint, maxWidth: Float): String {
        if (maxWidth <= 0f) return ""
        return TextUtils.ellipsize(text, paint, maxWidth, TextUtils.TruncateAt.END).toString()
    }

    fun drawCenteredBaseline(textPaint: TextPaint, centerY: Float): Float =
        centerY - (textPaint.descent() + textPaint.ascent()) / 2f

    fun drawPillRight(
        s: WidgetSurface,
        rightX: Float,
        centerY: Float,
        text: String,
        bgColor: Int,
        textColor: Int,
        textSizeDp: Float = 11.5f,
        padHDp: Float = 11f,
        heightDp: Float = 25f
    ): RectF {
        val tp = textPaint(textColor, s.dp(textSizeDp), TextWeight.BOLD, Paint.Align.CENTER)
        val w = tp.measureText(text) + s.dp(padHDp) * 2f
        val h = s.dp(heightDp)
        val rect = RectF(rightX - w, centerY - h / 2f, rightX, centerY + h / 2f)
        s.canvas.drawRoundRect(rect, h / 2f, h / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor })
        s.canvas.drawText(text, rect.centerX(), drawCenteredBaseline(tp, centerY), tp)
        return rect
    }

    fun drawPillCenter(
        s: WidgetSurface,
        centerX: Float,
        centerY: Float,
        text: String,
        bgColor: Int,
        textColor: Int,
        textSizeDp: Float = 12f,
        padHDp: Float = 18f,
        heightDp: Float = 31f
    ): RectF {
        val tp = textPaint(textColor, s.dp(textSizeDp), TextWeight.BOLD, Paint.Align.CENTER)
        val w = tp.measureText(text) + s.dp(padHDp) * 2f
        val h = s.dp(heightDp)
        val rect = RectF(centerX - w / 2f, centerY - h / 2f, centerX + w / 2f, centerY + h / 2f)
        s.canvas.drawRoundRect(rect, h / 2f, h / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor })
        s.canvas.drawText(text, rect.centerX(), drawCenteredBaseline(tp, centerY), tp)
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
        return if (safe % 60 == 0) "${safe / 60}h" else "${safe / 60}h ${safe % 60}m"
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
 * WIDGET 1 (2×2): Focus Goal Dial — Spacious radial goal ring, clean streak pill, and floating pill CTA.
 */
class StudyCounterWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            val mgr = AppWidgetManager.getInstance(context)
            onUpdate(context, mgr, ArcWidgetUpdater.validIds(context, javaClass, null))
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        onUpdate(context, appWidgetManager, intArrayOf(appWidgetId))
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

        val openStatsPi = ArcWidgetUpdater.activityPi(context, 1101) {
            putExtra(MainActivity.EXTRA_OPEN_TAB, "STATS")
        }
        val openStreakPi = ArcWidgetUpdater.activityPi(context, 1102) {
            putExtra(MainActivity.EXTRA_OPEN_STREAK, true)
        }
        val armFocusPi = ArcWidgetUpdater.activityPi(context, 1103) {
            putExtra(MainActivity.EXTRA_ARM_FOCUS, true)
        }

        ids.forEach { widgetId ->
            val s = WidgetCanvasKit.createWidgetSurface(
                context = context,
                mgr = appWidgetManager,
                widgetId = widgetId,
                c = c,
                defaultWdp = 182f,
                defaultHdp = 182f,
                minWdp = 148f,
                minHdp = 148f,
                cornerDp = 26f
            )
            val pad = s.dp(17f)

            // Clean airy top header
            val headerCy = pad + s.dp(9f)
            val titleTp = WidgetCanvasKit.textPaint(c.mute, s.dp(12.5f), TextWeight.MEDIUM)
            s.canvas.drawText(
                "Focus Goal",
                pad,
                WidgetCanvasKit.drawCenteredBaseline(titleTp, headerCy),
                titleTp
            )

            WidgetCanvasKit.drawPillRight(
                s = s,
                rightX = s.w - pad,
                centerY = headerCy,
                text = "🔥 ${streak}d",
                bgColor = c.accSoft,
                textColor = c.acc,
                textSizeDp = 11f,
                padHDp = 9.5f,
                heightDp = 23f
            )

            // Floating compact bottom pill CTA
            val ctaCy = s.h - pad - s.dp(13f)
            WidgetCanvasKit.drawPillCenter(
                s = s,
                centerX = s.w / 2f,
                centerY = ctaCy,
                text = "▶  Flip Focus",
                bgColor = c.acc,
                textColor = c.onAcc,
                textSizeDp = 11.5f,
                padHDp = 17f,
                heightDp = 28f
            )

            // Centered radial ring with generous vertical & horizontal air
            val stageTop = headerCy + s.dp(17f)
            val stageBot = ctaCy - s.dp(19f)
            val stageH = (stageBot - stageTop).coerceAtLeast(s.dp(56f))
            val cx = s.w / 2f
            val cy = (stageTop + stageBot) / 2f
            val strokeW = s.dp(8.2f)
            val radius = (min(s.w - pad * 2.4f, stageH) / 2f - strokeW / 2f).coerceAtLeast(s.dp(26f))
            val ringRect = RectF(cx - radius, cy - radius, cx + radius, cy + radius)

            val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = c.surfaceStrong
                style = Paint.Style.STROKE
                strokeWidth = strokeW
                strokeCap = Paint.Cap.ROUND
            }
            s.canvas.drawArc(ringRect, 0f, 360f, false, trackPaint)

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
                s.canvas.drawArc(ringRect, -90f, (pctFloat * 360f).coerceIn(6f, 360f), false, arcPaint)
            }

            val valTp = WidgetCanvasKit.textPaint(c.ink, s.dp(19.5f), TextWeight.BOLD, Paint.Align.CENTER)
            val subTp = WidgetCanvasKit.textPaint(
                if (pctInt >= 100) c.ok else c.mute,
                s.dp(10f),
                TextWeight.MEDIUM,
                Paint.Align.CENTER
            )
            s.canvas.drawText(WidgetCanvasKit.formatHm(mins), cx, cy + s.dp(1.5f), valTp)
            s.canvas.drawText("$pctInt% of ${WidgetCanvasKit.formatGoalShort(goal)}", cx, cy + s.dp(15f), subTp)

            val rv = RemoteViews(context.packageName, R.layout.widget_canvas_dial)
            rv.setImageViewBitmap(R.id.widget_canvas, s.bmp)
            rv.setOnClickPendingIntent(R.id.hit_header, openStatsPi)
            rv.setOnClickPendingIntent(R.id.hit_main, openStatsPi)
            rv.setOnClickPendingIntent(R.id.hit_streak, openStreakPi)
            rv.setOnClickPendingIntent(R.id.hit_cta, armFocusPi)
            appWidgetManager.updateAppWidget(widgetId, rv)
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.arc.app.widget.STUDY_COUNTER_REFRESH"
    }
}

/**
 * WIDGET 2 (4×2): Study Rhythm Graph — Spacious 7-day capsule bar graph ⇄ Top 3 subjects bars.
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

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        onUpdate(context, appWidgetManager, intArrayOf(appWidgetId))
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
        val recentSessions = app.repository.sessions.value.filter {
            it.dateEpochDay in cutoffEpoch..todayDate.toEpochDay()
        }
        val totalMins = recentSessions.sumOf { it.durationSeconds } / 60
        val avgHours = (totalMins / 60f) / 7f

        val openStatsPi = ArcWidgetUpdater.activityPi(context, 2101) {
            putExtra(MainActivity.EXTRA_OPEN_TAB, "STATS")
        }
        val togglePi = ArcWidgetUpdater.broadcastPi(context, javaClass, 2102, ACTION_TOGGLE)

        ids.forEach { widgetId ->
            val s = WidgetCanvasKit.createWidgetSurface(
                context = context,
                mgr = appWidgetManager,
                widgetId = widgetId,
                c = c,
                defaultWdp = 348f,
                defaultHdp = 176f,
                minWdp = 250f,
                minHdp = 136f,
                cornerDp = 26f
            )
            val pad = s.dp(20f)
            val headerCy = pad + s.dp(12f)

            val pillRect = WidgetCanvasKit.drawPillRight(
                s = s,
                rightX = s.w - pad,
                centerY = headerCy,
                text = if (showBars) "Subjects ⇄" else "7-Day Bars ⇄",
                bgColor = c.accSoft,
                textColor = c.acc,
                textSizeDp = 11.5f,
                padHDp = 11.5f,
                heightDp = 26f
            )

            val bigTotal = WidgetCanvasKit.formatHm(totalMins)
            val bigTp = WidgetCanvasKit.textPaint(c.ink, s.dp(23.5f), TextWeight.BOLD)
            val bigBase = WidgetCanvasKit.drawCenteredBaseline(bigTp, headerCy)
            s.canvas.drawText(bigTotal, pad, bigBase, bigTp)

            val metaX = pad + bigTp.measureText(bigTotal) + s.dp(9f)
            if (metaX < pillRect.left - s.dp(40f)) {
                val prefix = if (showBars) "7d · " else "Top 3 · "
                val suffix = if (showBars) String.format(Locale.US, "%.1fh avg", avgHours) else "Last 7d"
                val preTp = WidgetCanvasKit.textPaint(c.mute, s.dp(12f), TextWeight.MEDIUM)
                val sufTp = WidgetCanvasKit.textPaint(c.ok, s.dp(12f), TextWeight.BOLD)
                s.canvas.drawText(prefix, metaX, bigBase - s.dp(1f), preTp)
                val sufX = metaX + preTp.measureText(prefix)
                if (sufX + sufTp.measureText(suffix) < pillRect.left - s.dp(8f)) {
                    s.canvas.drawText(suffix, sufX, bigBase - s.dp(1f), sufTp)
                }
            }

            if (showBars) {
                val dayTotals = (0..6).map { offset ->
                    val d = startDate.plusDays(offset.toLong())
                    val m = recentSessions.filter { it.dateEpochDay == d.toEpochDay() }.sumOf { it.durationSeconds } / 60
                    d to m
                }
                val maxScale = max(max(goalMins, 120), (dayTotals.maxOfOrNull { it.second } ?: 0) + 25)

                val trackTop = headerCy + s.dp(26f)
                val dayLabelBase = s.h - pad + s.dp(1f)
                val trackBot = dayLabelBase - s.dp(18f)
                val trackH = (trackBot - trackTop).coerceAtLeast(s.dp(34f))

                // Subtle dashed daily goal line
                val goalRatio = (goalMins.toFloat() / maxScale.toFloat()).coerceIn(0.18f, 0.92f)
                val goalY = trackBot - trackH * goalRatio
                val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = WidgetCanvasKit.withAlpha(c.mute, 80)
                    style = Paint.Style.STROKE
                    strokeWidth = s.dp(1.1f)
                    pathEffect = DashPathEffect(floatArrayOf(s.dp(5f), s.dp(5f)), 0f)
                }
                s.canvas.drawPath(
                    Path().apply {
                        moveTo(pad, goalY)
                        lineTo(s.w - pad, goalY)
                    },
                    dashPaint
                )

                val goalTp = WidgetCanvasKit.textPaint(c.mute, s.dp(9.8f), TextWeight.MEDIUM, Paint.Align.RIGHT)
                s.canvas.drawText(
                    "${WidgetCanvasKit.formatGoalShort(goalMins)} goal",
                    s.w - pad,
                    (goalY - s.dp(4.5f)).coerceAtLeast(headerCy + s.dp(21f)),
                    goalTp
                )

                val colW = (s.w - pad * 2f) / 7f
                val barW = min(s.dp(18f), colW * 0.44f)
                val barR = barW / 2f

                dayTotals.forEachIndexed { idx, (date, mins) ->
                    val isToday = date == todayDate
                    val cx = pad + colW * (idx + 0.5f)
                    val trackRect = RectF(cx - barW / 2f, trackTop, cx + barW / 2f, trackBot)
                    s.canvas.drawRoundRect(
                        trackRect, barR, barR,
                        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.surface }
                    )

                    if (mins > 0) {
                        val ratio = (mins.toFloat() / maxScale.toFloat()).coerceIn(0.10f, 1f)
                        val fillH = max(barW, trackH * ratio)
                        val fillRect = RectF(trackRect.left, trackBot - fillH, trackRect.right, trackBot)
                        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            if (isToday) {
                                shader = LinearGradient(
                                    0f, fillRect.top, 0f, fillRect.bottom,
                                    c.ok, c.acc,
                                    Shader.TileMode.CLAMP
                                )
                            } else {
                                color = if (mins >= goalMins) c.ok else WidgetCanvasKit.withAlpha(c.acc, 205)
                            }
                        }
                        s.canvas.drawRoundRect(fillRect, barR, barR, fillPaint)
                    }

                    val dayLetter = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.US).take(1)
                    val dayTp = WidgetCanvasKit.textPaint(
                        if (isToday) c.acc else c.mute,
                        s.dp(11f),
                        if (isToday) TextWeight.BOLD else TextWeight.MEDIUM,
                        Paint.Align.CENTER
                    )
                    s.canvas.drawText(dayLetter, cx, dayLabelBase, dayTp)
                }
            } else {
                // Top 3 spacious subject bars
                val grouped = recentSessions
                    .groupBy { it.subject.trim().ifEmpty { "Focus" } }
                    .mapValues { (_, list) -> (list.sumOf { it.durationSeconds } / 60).coerceAtLeast(1) }
                    .entries.sortedByDescending { it.value }
                    .take(3)

                val bodyTop = headerCy + s.dp(24f)
                val bodyBot = s.h - pad
                if (grouped.isEmpty()) {
                    val box = RectF(pad, bodyTop, s.w - pad, bodyBot)
                    s.canvas.drawRoundRect(box, s.dp(14f), s.dp(14f), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.surface })
                    val t1 = WidgetCanvasKit.textPaint(c.ink, s.dp(13f), TextWeight.BOLD, Paint.Align.CENTER)
                    val t2 = WidgetCanvasKit.textPaint(c.mute, s.dp(11f), TextWeight.REGULAR, Paint.Align.CENTER)
                    s.canvas.drawText("No focus sessions in the last 7 days", s.w / 2f, box.centerY() - s.dp(4f), t1)
                    s.canvas.drawText("Flip your phone face-down in Focus to track subjects", s.w / 2f, box.centerY() + s.dp(14f), t2)
                } else {
                    val maxSub = grouped.first().value.coerceAtLeast(1)
                    val cols = intArrayOf(c.acc, c.ok, 0xFF60A5FA.toInt())
                    val step = (bodyBot - bodyTop) / 3f
                    grouped.forEachIndexed { idx, entry ->
                        val rowTop = bodyTop + idx * step
                        val nameTp = WidgetCanvasKit.textPaint(c.ink, s.dp(12f), TextWeight.MEDIUM)
                        val durTp = WidgetCanvasKit.textPaint(c.mute, s.dp(11.5f), TextWeight.MEDIUM, Paint.Align.RIGHT)
                        val durStr = WidgetCanvasKit.formatHm(entry.value)
                        val safeName = WidgetCanvasKit.ellipsize(entry.key, nameTp, (s.w - pad * 2f) - durTp.measureText(durStr) - s.dp(14f))
                        s.canvas.drawText(safeName, pad, rowTop + s.dp(12f), nameTp)
                        s.canvas.drawText(durStr, s.w - pad, rowTop + s.dp(12f), durTp)

                        val barH = s.dp(6.8f)
                        val trackRect = RectF(pad, rowTop + s.dp(18f), s.w - pad, rowTop + s.dp(18f) + barH)
                        s.canvas.drawRoundRect(trackRect, barH / 2f, barH / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.surface })

                        val fillW = max(barH * 1.6f, trackRect.width() * (entry.value.toFloat() / maxSub.toFloat()))
                        val fillRect = RectF(pad, trackRect.top, pad + fillW, trackRect.bottom)
                        s.canvas.drawRoundRect(
                            fillRect, barH / 2f, barH / 2f,
                            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cols[idx % cols.size] }
                        )
                    }
                }
            }

            val rv = RemoteViews(context.packageName, R.layout.widget_canvas_chart)
            rv.setImageViewBitmap(R.id.widget_canvas, s.bmp)
            rv.setOnClickPendingIntent(R.id.hit_header, openStatsPi)
            rv.setOnClickPendingIntent(R.id.hit_main, openStatsPi)
            rv.setOnClickPendingIntent(R.id.hit_toggle, togglePi)
            appWidgetManager.updateAppWidget(widgetId, rv)
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.arc.app.widget.STUDY_BREAKDOWN_REFRESH"
        const val ACTION_TOGGLE = "com.arc.app.widget.STUDY_BREAKDOWN_TOGGLE"
    }
}

/**
 * WIDGET 3 (4×3): Up Next & Schedule Agenda — Clean elevated Up Next card + borderless hairline checklist.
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

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        onUpdate(context, appWidgetManager, intArrayOf(appWidgetId))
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

        val openTodayPi = ArcWidgetUpdater.activityPi(context, 3100) {
            putExtra(MainActivity.EXTRA_OPEN_TAB, "TODAY")
        }
        val cycleModePi = ArcWidgetUpdater.broadcastPi(context, javaClass, 3101, ACTION_CYCLE)
        val quickAddPi = ArcWidgetUpdater.activityPi(context, 3102) {
            putExtra(MainActivity.EXTRA_OPEN_QUICK_ADD, true)
        }

        ids.forEach { widgetId ->
            val s = WidgetCanvasKit.createWidgetSurface(
                context = context,
                mgr = appWidgetManager,
                widgetId = widgetId,
                c = c,
                defaultWdp = 348f,
                defaultHdp = 264f,
                minWdp = 250f,
                minHdp = 212f,
                cornerDp = 26f
            )
            val pad = s.dp(20f)

            // Header band (0..18% of height)
            val headerCy = max(pad + s.dp(8f), s.h * 0.105f)
            val plusRect = WidgetCanvasKit.drawPillRight(
                s = s,
                rightX = s.w - pad,
                centerY = headerCy,
                text = "＋",
                bgColor = c.acc,
                textColor = c.onAcc,
                textSizeDp = 13f,
                padHDp = 10f,
                heightDp = 25f
            )
            val modeRect = WidgetCanvasKit.drawPillRight(
                s = s,
                rightX = plusRect.left - s.dp(7f),
                centerY = headerCy,
                text = if (mode == 0) "Today ▾" else "Upcoming ▾",
                bgColor = c.accSoft,
                textColor = c.acc,
                textSizeDp = 11.2f,
                padHDp = 10.5f,
                heightDp = 25f
            )

            val headerLabel = if (mode == 0) "Today · $pendingCount remaining" else "Upcoming · $pendingCount scheduled"
            val headTp = WidgetCanvasKit.textPaint(c.mute, s.dp(12.5f), TextWeight.MEDIUM)
            s.canvas.drawText(
                WidgetCanvasKit.ellipsize(headerLabel, headTp, modeRect.left - pad - s.dp(10f)),
                pad,
                WidgetCanvasKit.drawCenteredBaseline(headTp, headerCy),
                headTp
            )

            // Featured Up Next card (18%..43% band)
            val featTop = s.h * 0.195f
            val featBot = s.h * 0.425f
            val featRect = RectF(pad, featTop, s.w - pad, featBot)

            if (featured != null) {
                s.canvas.drawRoundRect(
                    featRect, s.dp(15f), s.dp(15f),
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.surfaceStrong }
                )

                // Clean left accent indicator bar
                val accentBar = RectF(
                    featRect.left,
                    featRect.top + s.dp(10f),
                    featRect.left + s.dp(3.5f),
                    featRect.bottom - s.dp(10f)
                )
                s.canvas.drawRoundRect(
                    accentBar, s.dp(2f), s.dp(2f),
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (featured.isDone) c.ok else c.acc }
                )

                val chkCx = pad + s.dp(21f)
                drawCheckCircle(s, cx = chkCx, cy = featRect.centerY(), rDp = 9f, done = featured.isDone, c = c)

                val playCx = featRect.right - s.dp(25f)
                val playCy = featRect.centerY()
                val playR = s.dp(15f)
                s.canvas.drawCircle(playCx, playCy, playR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.acc })
                val playTp = WidgetCanvasKit.textPaint(c.onAcc, s.dp(11.5f), TextWeight.BOLD, Paint.Align.CENTER)
                s.canvas.drawText("▶", playCx + s.dp(0.8f), WidgetCanvasKit.drawCenteredBaseline(playTp, playCy), playTp)

                val textLeft = chkCx + s.dp(20f)
                val maxTextW = (playCx - playR - textLeft - s.dp(12f)).coerceAtLeast(s.dp(80f))

                val metaText = taskTimeOrDate(featured, todayEpoch, prefix = if (featured.isDone) "Completed" else "Up next")
                val metaTp = WidgetCanvasKit.textPaint(if (featured.isDone) c.ok else c.acc, s.dp(10.8f), TextWeight.BOLD)
                s.canvas.drawText(
                    WidgetCanvasKit.ellipsize(metaText, metaTp, maxTextW),
                    textLeft,
                    featRect.centerY() - s.dp(5.5f),
                    metaTp
                )

                val titleTp = WidgetCanvasKit.textPaint(
                    if (featured.isDone) c.mute else c.ink,
                    s.dp(13.5f),
                    TextWeight.BOLD
                ).apply { isStrikeThruText = featured.isDone }
                s.canvas.drawText(
                    WidgetCanvasKit.ellipsize(featured.title, titleTp, maxTextW),
                    textLeft,
                    featRect.centerY() + s.dp(13f),
                    titleTp
                )
            } else {
                s.canvas.drawRoundRect(
                    featRect, s.dp(15f), s.dp(15f),
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.okSoft }
                )
                val okTp = WidgetCanvasKit.textPaint(c.ok, s.dp(13.5f), TextWeight.BOLD, Paint.Align.CENTER)
                val subTp = WidgetCanvasKit.textPaint(c.mute, s.dp(11f), TextWeight.REGULAR, Paint.Align.CENTER)
                val msg = if (mode == 0) "✓ All clear for today" else "No upcoming tasks scheduled"
                s.canvas.drawText(msg, s.w / 2f, featRect.centerY() - s.dp(3f), okTp)
                s.canvas.drawText("Tap ＋ above to add a task", s.w / 2f, featRect.centerY() + s.dp(13.5f), subTp)
            }

            // 3 Clean Borderless Hairline Checklist Rows (43%..100%, 19% each)
            val listTop = s.h * 0.44f
            val listBot = s.h - pad * 0.55f
            val rowH = (listBot - listTop) / 3f
            val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = WidgetCanvasKit.withAlpha(c.line, 120)
                strokeWidth = max(1f, s.dp(0.8f))
            }

            for (idx in 0..2) {
                val rTop = listTop + idx * rowH
                val rBot = rTop + rowH
                val rCy = (rTop + rBot) / 2f
                val task = rows.getOrNull(idx)

                if (task != null) {
                    val chkCx = pad + s.dp(13f)
                    drawCheckCircle(s, cx = chkCx, cy = rCy, rDp = 8.8f, done = task.isDone, c = c)

                    val rightTime = taskShortTime(task, todayEpoch)
                    val timeTp = WidgetCanvasKit.textPaint(c.mute, s.dp(11f), TextWeight.MEDIUM, Paint.Align.RIGHT)
                    var timeW = 0f
                    if (rightTime.isNotBlank()) {
                        s.canvas.drawText(
                            rightTime,
                            s.w - pad,
                            WidgetCanvasKit.drawCenteredBaseline(timeTp, rCy),
                            timeTp
                        )
                        timeW = timeTp.measureText(rightTime) + s.dp(12f)
                    }

                    val rowLeft = chkCx + s.dp(20f)
                    val maxRowW = (s.w - pad - timeW - rowLeft).coerceAtLeast(s.dp(80f))
                    val rowTp = WidgetCanvasKit.textPaint(
                        if (task.isDone) c.mute else c.ink,
                        s.dp(12.8f),
                        if (task.isDone) TextWeight.REGULAR else TextWeight.MEDIUM
                    ).apply { isStrikeThruText = task.isDone }

                    s.canvas.drawText(
                        WidgetCanvasKit.ellipsize(task.title, rowTp, maxRowW),
                        rowLeft,
                        WidgetCanvasKit.drawCenteredBaseline(rowTp, rCy),
                        rowTp
                    )

                    if (idx < 2 && rows.getOrNull(idx + 1) != null) {
                        s.canvas.drawLine(rowLeft, rBot, s.w - pad, rBot, dividerPaint)
                    }
                } else if (featured != null && idx == 0 && rows.isEmpty()) {
                    val hintTp = WidgetCanvasKit.textPaint(c.mute, s.dp(11.5f), TextWeight.REGULAR, Paint.Align.CENTER)
                    s.canvas.drawText(
                        "No additional tasks in this list",
                        s.w / 2f,
                        WidgetCanvasKit.drawCenteredBaseline(hintTp, rCy),
                        hintTp
                    )
                }
            }

            val rv = RemoteViews(context.packageName, R.layout.widget_canvas_agenda)
            rv.setImageViewBitmap(R.id.widget_canvas, s.bmp)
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

            appWidgetManager.updateAppWidget(widgetId, rv)
        }
    }

    private fun drawCheckCircle(s: WidgetSurface, cx: Float, cy: Float, rDp: Float, done: Boolean, c: WidgetColors) {
        val r = s.dp(rDp)
        if (done) {
            s.canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.ok })
            val tp = WidgetCanvasKit.textPaint(0xFF0A1510.toInt(), r * 1.2f, TextWeight.BOLD, Paint.Align.CENTER)
            s.canvas.drawText("✓", cx, WidgetCanvasKit.drawCenteredBaseline(tp, cy), tp)
        } else {
            s.canvas.drawCircle(
                cx, cy, r,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = c.acc
                    style = Paint.Style.STROKE
                    strokeWidth = s.dp(1.8f)
                }
            )
        }
    }

    private fun taskTimeOrDate(t: ArcTask, todayEpoch: Long, prefix: String): String {
        val whenStr = taskShortTime(t, todayEpoch)
        val bell = if (t.alarmEnabled && !t.isDone) "🔔 " else ""
        return if (whenStr.isNotBlank()) "$prefix · $bell$whenStr" else "$prefix · ${t.subject}"
    }

    private fun taskShortTime(t: ArcTask, todayEpoch: Long): String {
        val dayPrefix = when {
            t.dueEpochDay < todayEpoch -> "Overdue"
            t.dueEpochDay == todayEpoch -> ""
            t.dueEpochDay == todayEpoch + 1L -> "Tmrw"
            else -> t.dueDate.format(DateTimeFormatter.ofPattern("MMM d", Locale.US))
        }
        val clock = when {
            t.timeLabel.isNotBlank() -> t.timeLabel.split("-", "–").first().trim().take(11)
            t.alarmEnabled && t.alarmHour != null && t.alarmMinute != null ->
                LocalTime.of(t.alarmHour, t.alarmMinute).format(DateTimeFormatter.ofPattern("h:mm a", Locale.US))
            else -> ""
        }
        return when {
            dayPrefix.isNotBlank() && clock.isNotBlank() -> "$dayPrefix · $clock"
            dayPrefix.isNotBlank() -> dayPrefix
            clock.isNotBlank() -> clock
            else -> t.subject.take(12)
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
 * WIDGET 4 (4×2): 35-Day Streak Heatmap — Balanced 2-column layout with true 1:1 rounded square cells.
 */
class StreakHeatmapWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            val mgr = AppWidgetManager.getInstance(context)
            onUpdate(context, mgr, ArcWidgetUpdater.validIds(context, javaClass, null))
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        onUpdate(context, appWidgetManager, intArrayOf(appWidgetId))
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

        val openStreakPi = ArcWidgetUpdater.activityPi(context, 4901) {
            putExtra(MainActivity.EXTRA_OPEN_STREAK, true)
        }

        ids.forEach { widgetId ->
            val s = WidgetCanvasKit.createWidgetSurface(
                context = context,
                mgr = appWidgetManager,
                widgetId = widgetId,
                c = c,
                defaultWdp = 348f,
                defaultHdp = 176f,
                minWdp = 250f,
                minHdp = 136f,
                cornerDp = 26f
            )
            val pad = s.dp(20f)
            val headerCy = pad + s.dp(8f)

            val headLeft = WidgetCanvasKit.textPaint(c.mute, s.dp(12.2f), TextWeight.MEDIUM)
            val headRight = WidgetCanvasKit.textPaint(c.mute, s.dp(12f), TextWeight.MEDIUM, Paint.Align.RIGHT)
            s.canvas.drawText("Consistency · Last 5 Weeks", pad, WidgetCanvasKit.drawCenteredBaseline(headLeft, headerCy), headLeft)
            s.canvas.drawText("Best ${best}d", s.w - pad, WidgetCanvasKit.drawCenteredBaseline(headRight, headerCy), headRight)

            val bodyTop = headerCy + s.dp(18f)
            val bodyBot = s.h - pad
            val bodyH = (bodyBot - bodyTop).coerceAtLeast(s.dp(70f))
            val bodyCy = (bodyTop + bodyBot) / 2f

            // Right 7x5 matrix with true 1:1 square cells
            val cols = 7
            val rowsCount = 5
            val gap = s.dp(4.8f)
            val maxGridW = (s.w - pad * 2f) * 0.54f
            val cellSize = min(
                (maxGridW - gap * (cols - 1)) / cols.toFloat(),
                (bodyH - gap * (rowsCount - 1)) / rowsCount.toFloat()
            ).coerceAtLeast(s.dp(10f))
            val actualGridW = cellSize * cols + gap * (cols - 1)
            val actualGridH = cellSize * rowsCount + gap * (rowsCount - 1)
            val gridLeft = s.w - pad - actualGridW
            val gridTop = bodyCy - actualGridH / 2f
            val cellRad = s.dp(4.8f)

            for (i in 0 until 35) {
                val dayEpoch = startEpoch + i
                val r = i / cols
                val col = i % cols
                val left = gridLeft + col * (cellSize + gap)
                val top = gridTop + r * (cellSize + gap)
                val cellRect = RectF(left, top, left + cellSize, top + cellSize)

                val mins = minsByDay[dayEpoch] ?: 0
                val doneCnt = doneTasksByDay[dayEpoch] ?: 0
                val score = mins + doneCnt * 25

                val cellColor = when {
                    score <= 0 -> c.surface
                    mins >= goalMins || score >= 140 -> c.ok
                    score >= 80 -> WidgetCanvasKit.blendArgb(c.bg, c.acc, 0.85f)
                    score >= 35 -> WidgetCanvasKit.blendArgb(c.bg, c.acc, 0.56f)
                    else -> WidgetCanvasKit.blendArgb(c.bg, c.acc, 0.32f)
                }
                s.canvas.drawRoundRect(
                    cellRect, cellRad, cellRad,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cellColor }
                )

                if (dayEpoch == todayEpoch) {
                    s.canvas.drawRoundRect(
                        cellRect, cellRad, cellRad,
                        Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = c.ink
                            style = Paint.Style.STROKE
                            strokeWidth = s.dp(1.6f)
                        }
                    )
                }
            }

            // Left hero column vertically centered
            val maxLeftW = (gridLeft - pad - s.dp(14f)).coerceAtLeast(s.dp(90f))
            val numTp = WidgetCanvasKit.textPaint(c.ink, s.dp(29f), TextWeight.BOLD)
            s.canvas.drawText("🔥 ${streak}d", pad, bodyCy - s.dp(10f), numTp)

            val subTp = WidgetCanvasKit.textPaint(c.mute, s.dp(12f), TextWeight.MEDIUM)
            s.canvas.drawText(
                if (streak == 1) "1 active day" else "Active streak",
                pad + s.dp(2f),
                bodyCy + s.dp(9f),
                subTp
            )

            val crestLabel = "✦ $crestTitle"
            val crestTp = WidgetCanvasKit.textPaint(c.ok, s.dp(11f), TextWeight.BOLD)
            val pillH = s.dp(23f)
            val pillW = min(maxLeftW, crestTp.measureText(crestLabel) + s.dp(20f))
            val pillTop = bodyCy + s.dp(19f)
            val pillRect = RectF(pad, pillTop, pad + pillW, pillTop + pillH)
            s.canvas.drawRoundRect(
                pillRect, pillH / 2f, pillH / 2f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.okSoft }
            )
            s.canvas.drawText(
                WidgetCanvasKit.ellipsize(crestLabel, crestTp, pillW - s.dp(14f)),
                pad + s.dp(10f),
                WidgetCanvasKit.drawCenteredBaseline(crestTp, pillRect.centerY()),
                crestTp
            )

            val rv = RemoteViews(context.packageName, R.layout.widget_canvas_heatmap)
            rv.setImageViewBitmap(R.id.widget_canvas, s.bmp)
            rv.setOnClickPendingIntent(R.id.hit_main, openStreakPi)
            appWidgetManager.updateAppWidget(widgetId, rv)
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.arc.app.widget.STREAK_HEATMAP_REFRESH"
    }
}

/**
 * WIDGET 5 (4×2): Active Study Roadmap — Streamlined 3-band title/pace, slim progress bar, and Next Block launcher.
 */
class ActivePlanWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            val mgr = AppWidgetManager.getInstance(context)
            onUpdate(context, mgr, ArcWidgetUpdater.validIds(context, javaClass, null))
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        onUpdate(context, appWidgetManager, intArrayOf(appWidgetId))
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

        ids.forEach { widgetId ->
            val s = WidgetCanvasKit.createWidgetSurface(
                context = context,
                mgr = appWidgetManager,
                widgetId = widgetId,
                c = c,
                defaultWdp = 348f,
                defaultHdp = 176f,
                minWdp = 250f,
                minHdp = 138f,
                cornerDp = 26f
            )
            val pad = s.dp(20f)
            val rv = RemoteViews(context.packageName, R.layout.widget_canvas_plan)

            if (activePlan == null) {
                val titleTp = WidgetCanvasKit.textPaint(c.ink, s.dp(17f), TextWeight.BOLD)
                val subTp = WidgetCanvasKit.textPaint(c.mute, s.dp(12f), TextWeight.REGULAR)
                s.canvas.drawText("No Study Roadmap Active", pad, pad + s.dp(22f), titleTp)
                s.canvas.drawText(
                    WidgetCanvasKit.ellipsize("Import a Markdown, PDF, or DOCX syllabus to auto-schedule daily study blocks.", subTp, s.w - pad * 2f),
                    pad,
                    pad + s.dp(43f),
                    subTp
                )

                val ctaRect = RectF(pad, s.h * 0.62f, s.w - pad, s.h - pad)
                s.canvas.drawRoundRect(
                    ctaRect, s.dp(14f), s.dp(14f),
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.accSoft }
                )
                val ctaTp = WidgetCanvasKit.textPaint(c.acc, s.dp(12.5f), TextWeight.BOLD, Paint.Align.CENTER)
                s.canvas.drawText(
                    "＋ Open Plans & Import Roadmap",
                    ctaRect.centerX(),
                    WidgetCanvasKit.drawCenteredBaseline(ctaTp, ctaRect.centerY()),
                    ctaTp
                )

                val openPlansPi = ArcWidgetUpdater.activityPi(context, 5100) {
                    putExtra(MainActivity.EXTRA_OPEN_TAB, "PLANS")
                }
                rv.setImageViewBitmap(R.id.widget_canvas, s.bmp)
                rv.setOnClickPendingIntent(R.id.hit_main, openPlansPi)
                rv.setOnClickPendingIntent(R.id.hit_next_body, openPlansPi)
                rv.setOnClickPendingIntent(R.id.hit_plan_play, openPlansPi)
                appWidgetManager.updateAppWidget(widgetId, rv)
                return@forEach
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

            val statusWord = when {
                pct >= 100 -> "Completed"
                nextTask != null && nextTask.dueEpochDay < todayEpoch -> "Catch-up"
                else -> "On schedule"
            }

            // Band 1: Title + Subtitle on left, % Pill on right
            val pctRect = WidgetCanvasKit.drawPillRight(
                s = s,
                rightX = s.w - pad,
                centerY = pad + s.dp(15f),
                text = "$pct%",
                bgColor = c.okSoft,
                textColor = c.ok,
                textSizeDp = 14.5f,
                padHDp = 12f,
                heightDp = 29f
            )

            val maxTitleW = (pctRect.left - pad - s.dp(12f)).coerceAtLeast(s.dp(110f))
            val titleTp = WidgetCanvasKit.textPaint(c.ink, s.dp(16.5f), TextWeight.BOLD)
            s.canvas.drawText(
                WidgetCanvasKit.ellipsize(activePlan.title, titleTp, maxTitleW),
                pad,
                pad + s.dp(15f),
                titleTp
            )

            val blocksNote = if (totalBlocks > 0) " · $doneBlocks/$totalBlocks blocks" else ""
            val subLine = "Day $elapsedDays of $totalDays · $statusWord$blocksNote"
            val subTp = WidgetCanvasKit.textPaint(c.mute, s.dp(11.5f), TextWeight.MEDIUM)
            s.canvas.drawText(
                WidgetCanvasKit.ellipsize(subLine, subTp, maxTitleW + s.dp(16f)),
                pad,
                pad + s.dp(34f),
                subTp
            )

            // Band 2: Slim capsule progress bar
            val barH = s.dp(7.2f)
            val barTop = s.h * 0.49f - barH / 2f
            val trackRect = RectF(pad, barTop, s.w - pad, barTop + barH)
            s.canvas.drawRoundRect(
                trackRect, barH / 2f, barH / 2f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.surfaceStrong }
            )
            if (pct > 0) {
                val fillW = max(barH * 1.8f, trackRect.width() * (pct.coerceIn(1, 100) / 100f))
                val fillRect = RectF(trackRect.left, trackRect.top, trackRect.left + fillW, trackRect.bottom)
                s.canvas.drawRoundRect(
                    fillRect, barH / 2f, barH / 2f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = LinearGradient(
                            fillRect.left, 0f, trackRect.right, 0f,
                            c.acc, c.ok,
                            Shader.TileMode.CLAMP
                        )
                    }
                )
            }

            // Band 3: Clean borderless Next Block surface card (62%..90% matching hit-zone)
            val nextRect = RectF(pad, s.h * 0.61f, s.w - pad, s.h - pad * 0.85f)
            s.canvas.drawRoundRect(
                nextRect, s.dp(14f), s.dp(14f),
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.surface }
            )

            val openPlanPi = ArcWidgetUpdater.activityPi(context, 5200 + (activePlan.id % 400).toInt()) {
                putExtra(MainActivity.EXTRA_OPEN_PLAN_ID, activePlan.id)
            }

            if (nextTask != null) {
                val playCx = nextRect.right - s.dp(24f)
                val playCy = nextRect.centerY()
                val playR = s.dp(14.5f)
                s.canvas.drawCircle(playCx, playCy, playR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = c.acc })
                val playTp = WidgetCanvasKit.textPaint(c.onAcc, s.dp(11f), TextWeight.BOLD, Paint.Align.CENTER)
                s.canvas.drawText("▶", playCx + s.dp(0.8f), WidgetCanvasKit.drawCenteredBaseline(playTp, playCy), playTp)

                val textLeft = nextRect.left + s.dp(14f)
                val maxNextW = (playCx - playR - textLeft - s.dp(10f)).coerceAtLeast(s.dp(90f))

                val timeChip = when {
                    nextTask.timeLabel.isNotBlank() -> "🔔 " + nextTask.timeLabel.split("-", "–").first().trim()
                    nextTask.alarmEnabled && nextTask.alarmHour != null && nextTask.alarmMinute != null ->
                        "🔔 " + LocalTime.of(nextTask.alarmHour, nextTask.alarmMinute)
                            .format(DateTimeFormatter.ofPattern("h:mm a", Locale.US))
                    nextTask.dueEpochDay == todayEpoch -> "Today"
                    nextTask.dueEpochDay == todayEpoch + 1L -> "Tomorrow"
                    else -> nextTask.dueDate.format(DateTimeFormatter.ofPattern("MMM d", Locale.US))
                }

                val nkTp = WidgetCanvasKit.textPaint(c.acc, s.dp(10.5f), TextWeight.BOLD)
                s.canvas.drawText(
                    WidgetCanvasKit.ellipsize("Next block · $timeChip", nkTp, maxNextW),
                    textLeft,
                    nextRect.centerY() - s.dp(4.5f),
                    nkTp
                )

                val ntTp = WidgetCanvasKit.textPaint(c.ink, s.dp(12.8f), TextWeight.BOLD)
                s.canvas.drawText(
                    WidgetCanvasKit.ellipsize(nextTask.title, ntTp, maxNextW),
                    textLeft,
                    nextRect.centerY() + s.dp(12.5f),
                    ntTp
                )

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
                val doneTp = WidgetCanvasKit.textPaint(c.ok, s.dp(12.5f), TextWeight.BOLD, Paint.Align.CENTER)
                s.canvas.drawText(
                    "🎉 All roadmap blocks complete!",
                    s.w / 2f,
                    WidgetCanvasKit.drawCenteredBaseline(doneTp, nextRect.centerY()),
                    doneTp
                )
                rv.setOnClickPendingIntent(R.id.hit_next_body, openPlanPi)
                rv.setOnClickPendingIntent(R.id.hit_plan_play, openPlanPi)
            }

            rv.setImageViewBitmap(R.id.widget_canvas, s.bmp)
            rv.setOnClickPendingIntent(R.id.hit_main, openPlanPi)
            appWidgetManager.updateAppWidget(widgetId, rv)
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.arc.app.widget.ACTIVE_PLAN_REFRESH"
    }
}
