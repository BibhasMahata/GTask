package com.arc.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.arc.app.ArcApplication
import com.arc.app.MainActivity
import com.arc.app.R
import java.time.LocalDate

object ArcWidgetUpdater {
    fun refreshAll(context: Context) {
        val mgr = AppWidgetManager.getInstance(context)
        listOf(
            StudyCounterWidgetProvider::class.java,
            StudyBreakdownWidgetProvider::class.java,
            TaskReminderWidgetProvider::class.java
        ).forEach { cls ->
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

    internal fun buildBaseViews(
        context: Context,
        title: String,
        headline: String,
        body: String,
        openTab: String,
        refreshAction: String,
        cls: Class<*>
    ): RemoteViews {
        val rv = RemoteViews(context.packageName, R.layout.widget_gtask_card)
        rv.setTextViewText(R.id.widget_title, title)
        rv.setTextViewText(R.id.widget_headline, headline)
        rv.setTextViewText(R.id.widget_body, body)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_TAB, openTab)
        }
        val openPi = PendingIntent.getActivity(context, openTab.hashCode(), openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        rv.setOnClickPendingIntent(R.id.widget_root, openPi)

        val refIntent = Intent(context, cls).apply { action = refreshAction }
        val refPi = PendingIntent.getBroadcast(context, refreshAction.hashCode(), refIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        rv.setOnClickPendingIntent(R.id.widget_action, refPi)
        return rv
    }

    internal fun validIds(context: Context, cls: Class<*>, incoming: IntArray?): IntArray {
        val owned = AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, cls))
        if (incoming == null || incoming.isEmpty()) return owned
        val ownedSet = owned.toSet()
        return incoming.filter { it in ownedSet }.toIntArray()
    }
}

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
        val today = LocalDate.now().toEpochDay()
        val mins = app.repository.sessions.value.filter { it.dateEpochDay == today }.sumOf { it.durationSeconds } / 60
        val goal = app.preferences.settings.value.dailyStudyGoalMinutes
        val streak = app.repository.computeCurrentStreak()
        val headline = if (mins >= 60) "${mins / 60}h ${mins % 60}m" else "${mins}m"
        val body = "Goal ${goal / 60}h · ${streak}-day streak"
        val rv = ArcWidgetUpdater.buildBaseViews(context, "Study Time", headline, body, "STATS", ACTION_REFRESH, javaClass)
        ArcWidgetUpdater.validIds(context, javaClass, appWidgetIds).forEach { appWidgetManager.updateAppWidget(it, rv) }
    }

    companion object {
        const val ACTION_REFRESH = "com.arc.app.widget.STUDY_COUNTER_REFRESH"
    }
}

class StudyBreakdownWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH || intent.action == ACTION_TOGGLE) {
            val mgr = AppWidgetManager.getInstance(context)
            onUpdate(context, mgr, ArcWidgetUpdater.validIds(context, javaClass, null))
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val app = context.applicationContext as? ArcApplication ?: return
        val cutoff = LocalDate.now().minusDays(6).toEpochDay()
        val grouped = app.repository.sessions.value.filter { it.dateEpochDay >= cutoff }
            .groupBy { it.subject }
            .mapValues { (_, list) -> list.sumOf { it.durationSeconds } / 60 }
            .entries.sortedByDescending { it.value }.take(3)
        val totalMins = grouped.sumOf { it.value }
        val headline = "${totalMins / 60}h ${totalMins % 60}m (7d)"
        val body = if (grouped.isEmpty()) "No sessions yet" else grouped.joinToString("\n") { "${it.key}: ${it.value}m" }
        val rv = ArcWidgetUpdater.buildBaseViews(context, "Subjects", headline, body, "STATS", ACTION_REFRESH, javaClass)
        ArcWidgetUpdater.validIds(context, javaClass, appWidgetIds).forEach { appWidgetManager.updateAppWidget(it, rv) }
    }

    companion object {
        const val ACTION_REFRESH = "com.arc.app.widget.STUDY_BREAKDOWN_REFRESH"
        const val ACTION_TOGGLE = "com.arc.app.widget.STUDY_BREAKDOWN_TOGGLE"
    }
}

class TaskReminderWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH || intent.action == ACTION_CYCLE) {
            val mgr = AppWidgetManager.getInstance(context)
            onUpdate(context, mgr, ArcWidgetUpdater.validIds(context, javaClass, null))
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val app = context.applicationContext as? ArcApplication ?: return
        val today = LocalDate.now().toEpochDay()
        val openToday = app.repository.tasks.value.filter { it.dueEpochDay <= today && !it.isDone }
        val headline = "${openToday.size} pending"
        val body = if (openToday.isEmpty()) "All clear for today!" else openToday.take(3).joinToString("\n") { "• ${it.title}" }
        val rv = ArcWidgetUpdater.buildBaseViews(context, "Today & Upcoming", headline, body, "TODAY", ACTION_REFRESH, javaClass)
        ArcWidgetUpdater.validIds(context, javaClass, appWidgetIds).forEach { appWidgetManager.updateAppWidget(it, rv) }
    }

    companion object {
        const val ACTION_REFRESH = "com.arc.app.widget.REMINDERS_REFRESH"
        const val ACTION_CYCLE = "com.arc.app.widget.REMINDERS_CYCLE_MODE"
    }
}
