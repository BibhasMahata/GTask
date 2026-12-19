package com.arc.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.arc.app.domain.ArcTask
import com.arc.app.domain.MonthlyTotal
import com.arc.app.domain.ParsedRoadmapDraft
import com.arc.app.domain.PlanCheck
import com.arc.app.domain.PlanDay
import com.arc.app.domain.PlanGoal
import com.arc.app.domain.PlanMonth
import com.arc.app.domain.PlanResource
import com.arc.app.domain.PlanWeek
import com.arc.app.domain.RecurrenceRule
import com.arc.app.domain.RoadmapPlan
import com.arc.app.domain.StudySession
import com.arc.app.domain.TaskStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import java.util.zip.Deflater
import java.util.zip.Inflater
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject

private class ArcDbHelper(context: Context) : SQLiteOpenHelper(context, "gtask_v3.db", null, 2) {
    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS roadmap_plans (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                source_label TEXT NOT NULL DEFAULT 'Typed in',
                start_epoch_day INTEGER NOT NULL,
                target_end_epoch_day INTEGER,
                is_active INTEGER NOT NULL DEFAULT 0,
                keep_sundays_free INTEGER NOT NULL DEFAULT 1
            )
        """)
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS plan_months (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                plan_id INTEGER NOT NULL REFERENCES roadmap_plans(id) ON DELETE CASCADE,
                month_number INTEGER NOT NULL,
                title TEXT NOT NULL,
                objective TEXT NOT NULL DEFAULT ''
            )
        """)
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS plan_weeks (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                month_id INTEGER NOT NULL REFERENCES plan_months(id) ON DELETE CASCADE,
                week_number INTEGER NOT NULL,
                title TEXT NOT NULL
            )
        """)
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS plan_days (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                week_id INTEGER NOT NULL REFERENCES plan_weeks(id) ON DELETE CASCADE,
                day_index INTEGER NOT NULL,
                topic TEXT NOT NULL,
                practice TEXT NOT NULL DEFAULT '',
                done INTEGER NOT NULL DEFAULT 0
            )
        """)
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS plan_goals (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                month_id INTEGER NOT NULL REFERENCES plan_months(id) ON DELETE CASCADE,
                title TEXT NOT NULL,
                done INTEGER NOT NULL DEFAULT 0
            )
        """)
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS plan_checks (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                month_id INTEGER NOT NULL REFERENCES plan_months(id) ON DELETE CASCADE,
                question TEXT NOT NULL,
                done INTEGER NOT NULL DEFAULT 0
            )
        """)
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS plan_resources (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                month_id INTEGER NOT NULL REFERENCES plan_months(id) ON DELETE CASCADE,
                title TEXT NOT NULL,
                url TEXT NOT NULL
            )
        """)
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS tasks (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                subject TEXT NOT NULL DEFAULT 'Personal',
                plan_id INTEGER,
                plan_name TEXT,
                kind_label TEXT,
                notes TEXT NOT NULL DEFAULT '',
                due_epoch_day INTEGER NOT NULL,
                time_label TEXT NOT NULL DEFAULT '',
                status TEXT NOT NULL DEFAULT 'PENDING',
                planned_minutes INTEGER NOT NULL DEFAULT 0,
                focused_minutes INTEGER NOT NULL DEFAULT 0,
                recurrence TEXT NOT NULL DEFAULT 'NONE',
                alarm_enabled INTEGER NOT NULL DEFAULT 0,
                alarm_hour INTEGER,
                alarm_minute INTEGER,
                ringtone_uri TEXT,
                ringtone_title TEXT,
                plan_origin TEXT NOT NULL DEFAULT ''
            )
        """)
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS study_sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                task_id INTEGER,
                title TEXT NOT NULL,
                subject TEXT NOT NULL DEFAULT 'Focus',
                date_epoch_day INTEGER NOT NULL,
                start_millis INTEGER NOT NULL,
                duration_seconds INTEGER NOT NULL,
                pickup_count INTEGER NOT NULL DEFAULT 0,
                longest_stretch_seconds INTEGER NOT NULL DEFAULT 0
            )
        """)
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_sessions_day ON study_sessions(date_epoch_day)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_tasks_due ON tasks(due_epoch_day)")
        ensureColumns(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        onCreate(db)
        ensureColumns(db)
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        if (!db.isReadOnly) ensureColumns(db)
    }

    private fun ensureColumns(db: SQLiteDatabase) {
        runCatching {
            val planCols = tableColumns(db, "roadmap_plans")
            if ("target_end_epoch_day" !in planCols) {
                db.execSQL("ALTER TABLE roadmap_plans ADD COLUMN target_end_epoch_day INTEGER")
            }
            val sessCols = tableColumns(db, "study_sessions")
            if ("pickup_count" !in sessCols) {
                db.execSQL("ALTER TABLE study_sessions ADD COLUMN pickup_count INTEGER NOT NULL DEFAULT 0")
            }
            if ("longest_stretch_seconds" !in sessCols) {
                db.execSQL("ALTER TABLE study_sessions ADD COLUMN longest_stretch_seconds INTEGER NOT NULL DEFAULT 0")
            }
        }
    }

    private fun tableColumns(db: SQLiteDatabase, table: String): Set<String> {
        val out = HashSet<String>()
        db.rawQuery("PRAGMA table_info($table)", null).use { c ->
            val idx = c.getColumnIndex("name")
            while (c.moveToNext() && idx >= 0) {
                out.add(c.getString(idx))
            }
        }
        return out
    }
}

class ArcRepository(context: Context) {
    private val appContext = context.applicationContext
    private val helper = ArcDbHelper(appContext)

    private val _tasks = MutableStateFlow<List<ArcTask>>(emptyList())
    val tasks: StateFlow<List<ArcTask>> = _tasks.asStateFlow()

    private val _plans = MutableStateFlow<List<RoadmapPlan>>(emptyList())
    val plans: StateFlow<List<RoadmapPlan>> = _plans.asStateFlow()

    private val _sessions = MutableStateFlow<List<StudySession>>(emptyList())
    val sessions: StateFlow<List<StudySession>> = _sessions.asStateFlow()

    init {
        runCatching { reloadAll() }
    }

    fun reloadAll() {
        _tasks.value = queryTasks()
        _plans.value = queryPlans()
        _sessions.value = querySessions()
    }

    fun getTaskByIdSync(taskId: Long): ArcTask? = queryTasks().firstOrNull { it.id == taskId }

    fun getAllActiveAlarmTasksSync(): List<ArcTask> =
        queryTasks().filter { it.alarmEnabled && !it.isDone }

    suspend fun addTask(task: ArcTask): Long = withContext(Dispatchers.IO) {
        val db = helper.writableDatabase
        val id = db.insert("tasks", null, task.toValues())
        reloadAll()
        id
    }

    suspend fun updateTask(task: ArcTask) = withContext(Dispatchers.IO) {
        val db = helper.writableDatabase
        db.update("tasks", task.toValues(), "id = ?", arrayOf(task.id.toString()))
        reloadAll()
    }

    suspend fun toggleTaskDone(taskId: Long): ArcTask? = withContext(Dispatchers.IO) {
        val current = getTaskByIdSync(taskId) ?: return@withContext null
        val nextStatus = if (current.isDone) TaskStatus.PENDING else TaskStatus.DONE
        val updated = current.copy(status = nextStatus)
        val db = helper.writableDatabase
        db.update("tasks", updated.toValues(), "id = ?", arrayOf(taskId.toString()))

        // Spawn next occurrence if recurring and just marked done
        if (nextStatus == TaskStatus.DONE && current.recurrence != RecurrenceRule.NONE) {
            val nextDate = when (current.recurrence) {
                RecurrenceRule.DAILY -> current.dueDate.plusDays(1)
                RecurrenceRule.WEEKLY -> current.dueDate.plusWeeks(1)
                RecurrenceRule.WEEKDAYS -> {
                    var d = current.dueDate.plusDays(1)
                    while (d.dayOfWeek == DayOfWeek.SATURDAY || d.dayOfWeek == DayOfWeek.SUNDAY) {
                        d = d.plusDays(1)
                    }
                    d
                }
                RecurrenceRule.NONE -> current.dueDate
            }
            val nextCopy = current.copy(
                id = 0,
                dueEpochDay = nextDate.toEpochDay(),
                status = TaskStatus.PENDING,
                focusedMinutes = 0
            )
            db.insert("tasks", null, nextCopy.toValues())
        }
        reloadAll()
        updated
    }

    suspend fun deleteTask(taskId: Long) = withContext(Dispatchers.IO) {
        helper.writableDatabase.delete("tasks", "id = ?", arrayOf(taskId.toString()))
        reloadAll()
    }

    suspend fun moveOverdueTasksToToday() = withContext(Dispatchers.IO) {
        val today = LocalDate.now().toEpochDay()
        val cv = ContentValues().apply { put("due_epoch_day", today) }
        helper.writableDatabase.update(
            "tasks",
            cv,
            "status = ? AND due_epoch_day < ?",
            arrayOf(TaskStatus.PENDING.name, today.toString())
        )
        reloadAll()
    }

    /**
     * 1-Tap Smart Catch-Up: Shifts pending overdue + upcoming tasks forward cleanly while preserving
     * relative day spacing (brings earliest overdue block up to today + (days - 1) if overdue exists,
     * otherwise shifts pending schedule by +days).
     */
    suspend fun shiftScheduleForwardByDays(days: Int = 1, planId: Long? = null): Int = withContext(Dispatchers.IO) {
        val safeDays = days.coerceIn(1, 30)
        val today = LocalDate.now().toEpochDay()
        val db = helper.writableDatabase
        val candidates = queryTasks().filter { t ->
            !t.isDone && (planId == null || t.planId == planId)
        }
        if (candidates.isEmpty()) return@withContext 0
        val planSkipSunday = _plans.value.associate { it.id to it.keepSundaysFree }
        fun skipSundayIfNeeded(epochDay: Long, skipSun: Boolean): Long =
            if (skipSun && LocalDate.ofEpochDay(epochDay).dayOfWeek == java.time.DayOfWeek.SUNDAY) epochDay + 1L else epochDay
        fun addStudyDays(epochDay: Long, steps: Int, skipSun: Boolean): Long {
            var cur = epochDay
            repeat(steps) {
                cur += 1L
                if (skipSun && LocalDate.ofEpochDay(cur).dayOfWeek == java.time.DayOfWeek.SUNDAY) cur += 1L
            }
            return cur
        }

        val earliestOverdue = candidates.filter { it.dueEpochDay < today }.minOfOrNull { it.dueEpochDay }
        val overdueDelta = earliestOverdue?.let { (today - it) + (safeDays - 1) }
        db.beginTransaction()
        try {
            candidates.forEach { t ->
                val skipSun = t.planId?.let { planSkipSunday[it] } ?: false
                val nextDue = if (overdueDelta != null) {
                    skipSundayIfNeeded(t.dueEpochDay + overdueDelta, skipSun)
                } else {
                    addStudyDays(t.dueEpochDay, safeDays, skipSun)
                }
                val cv = ContentValues().apply { put("due_epoch_day", nextDue) }
                db.update("tasks", cv, "id = ?", arrayOf(t.id.toString()))
            }
            if (planId != null) {
                val plan = _plans.value.firstOrNull { it.id == planId }
                if (plan != null) {
                    val nextStart = if (overdueDelta != null) {
                        skipSundayIfNeeded(plan.startEpochDay + overdueDelta, plan.keepSundaysFree)
                    } else {
                        addStudyDays(plan.startEpochDay, safeDays, plan.keepSundaysFree)
                    }
                    val pcv = ContentValues().apply { put("start_epoch_day", nextStart) }
                    db.update("roadmap_plans", pcv, "id = ?", arrayOf(planId.toString()))
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        reloadAll()
        candidates.size
    }

    /**
     * 1-Tap Smart Catch-Up: Distributes pending overdue tasks evenly across today .. today + (spanDays - 1)
     * without shifting future milestones that are still on schedule, while respecting Keep Sundays Free.
     */
    suspend fun spreadOverdueOverNextDays(spanDays: Int = 3, planId: Long? = null): Int = withContext(Dispatchers.IO) {
        val safeSpan = spanDays.coerceIn(2, 7)
        val today = LocalDate.now().toEpochDay()
        val overdue = queryTasks()
            .filter { !it.isDone && it.dueEpochDay < today && (planId == null || it.planId == planId) }
            .sortedWith(compareBy({ it.dueEpochDay }, { it.id }))
        if (overdue.isEmpty()) return@withContext 0
        val planSkipSunday = _plans.value.associate { it.id to it.keepSundaysFree }
        fun buildSlots(skipSun: Boolean): List<Long> {
            val out = ArrayList<Long>(safeSpan)
            var cur = today
            while (out.size < safeSpan) {
                if (!(skipSun && LocalDate.ofEpochDay(cur).dayOfWeek == java.time.DayOfWeek.SUNDAY)) {
                    out.add(cur)
                }
                cur += 1L
            }
            return out
        }
        val sunFreeSlots = buildSlots(true)
        val allDaySlots = buildSlots(false)
        val db = helper.writableDatabase
        db.beginTransaction()
        try {
            overdue.forEachIndexed { idx, t ->
                val skipSun = t.planId?.let { planSkipSunday[it] } ?: false
                val slots = if (skipSun) sunFreeSlots else allDaySlots
                val targetDay = slots[idx % slots.size]
                val cv = ContentValues().apply { put("due_epoch_day", targetDay) }
                db.update("tasks", cv, "id = ?", arrayOf(t.id.toString()))
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        reloadAll()
        overdue.size
    }

    /**
     * Pins or clears a course expiry / exam target deadline on a RoadmapPlan for live daily pace tracking.
     */
    suspend fun setPlanTargetDeadline(planId: Long, targetEpochDay: Long?) = withContext(Dispatchers.IO) {
        val cv = ContentValues().apply {
            if (targetEpochDay != null) put("target_end_epoch_day", targetEpochDay)
            else putNull("target_end_epoch_day")
        }
        helper.writableDatabase.update("roadmap_plans", cv, "id = ?", arrayOf(planId.toString()))
        reloadAll()
    }

    /**
     * 1-Tap Spaced Repetition: Schedules +3d and +7d 15-minute recall check-ins for a study topic.
     */
    suspend fun scheduleSpacedRepetition(sourceTask: ArcTask): List<ArcTask> = withContext(Dispatchers.IO) {
        val baseDate = LocalDate.now()
        val cleanTitle = sourceTask.title.removePrefix("[Revise +3d] ").removePrefix("[Revise +7d] ").trim()
        val db = helper.writableDatabase
        val created = mutableListOf<ArcTask>()
        db.beginTransaction()
        try {
            listOf(3 to "+3d", 7 to "+7d").forEach { (offsetDays, tag) ->
                val recall = ArcTask(
                    title = "[Revise $tag] $cleanTitle",
                    subject = sourceTask.subject,
                    planId = sourceTask.planId,
                    planName = sourceTask.planName,
                    kindLabel = "Spaced Recall",
                    notes = "15-minute spaced repetition recall from ${baseDate}",
                    dueEpochDay = baseDate.plusDays(offsetDays.toLong()).toEpochDay(),
                    timeLabel = sourceTask.timeLabel.ifBlank { "15m recall" },
                    status = TaskStatus.PENDING,
                    plannedMinutes = 15,
                    alarmEnabled = sourceTask.alarmEnabled,
                    alarmHour = sourceTask.alarmHour,
                    alarmMinute = sourceTask.alarmMinute,
                    ringtoneUri = sourceTask.ringtoneUri,
                    ringtoneTitle = sourceTask.ringtoneTitle
                )
                val id = db.insert("tasks", null, recall.toValues())
                if (id > 0) created.add(recall.copy(id = id))
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        reloadAll()
        created
    }

    suspend fun applyRingtoneToAllTasks(uri: String, title: String) = withContext(Dispatchers.IO) {
        val cv = ContentValues().apply {
            put("ringtone_uri", uri)
            put("ringtone_title", title)
        }
        helper.writableDatabase.update("tasks", cv, null, null)
        reloadAll()
    }

    suspend fun logStudySession(
        title: String,
        subject: String,
        durationSeconds: Int,
        taskId: Long? = null,
        markTaskDone: Boolean = false,
        date: LocalDate = LocalDate.now(),
        startMillis: Long = System.currentTimeMillis(),
        pickupCount: Int = 0,
        longestStretchSeconds: Int = durationSeconds
    ) = withContext(Dispatchers.IO) {
        val safeSecs = durationSeconds.coerceAtLeast(1)
        val safeStretch = longestStretchSeconds.coerceIn(1, safeSecs)
        val db = helper.writableDatabase
        val cv = ContentValues().apply {
            if (taskId != null) put("task_id", taskId) else putNull("task_id")
            put("title", title.trim().ifEmpty { "Focus session" })
            put("subject", subject.trim().ifEmpty { "Focus" })
            put("date_epoch_day", date.toEpochDay())
            put("start_millis", startMillis)
            put("duration_seconds", safeSecs)
            put("pickup_count", pickupCount.coerceAtLeast(0))
            put("longest_stretch_seconds", safeStretch)
        }
        db.insert("study_sessions", null, cv)

        if (taskId != null) {
            val existing = getTaskByIdSync(taskId)
            if (existing != null) {
                val addMins = (safeSecs / 60).coerceAtLeast(1)
                val updated = existing.copy(
                    focusedMinutes = existing.focusedMinutes + addMins,
                    status = if (markTaskDone) TaskStatus.DONE else existing.status
                )
                db.update("tasks", updated.toValues(), "id = ?", arrayOf(taskId.toString()))
            }
        }
        reloadAll()
    }

    suspend fun toggleGoal(goalId: Long, done: Boolean) = withContext(Dispatchers.IO) {
        val cv = ContentValues().apply { put("done", if (done) 1 else 0) }
        helper.writableDatabase.update("plan_goals", cv, "id = ?", arrayOf(goalId.toString()))
        reloadAll()
    }

    suspend fun toggleCheck(checkId: Long, done: Boolean) = withContext(Dispatchers.IO) {
        val cv = ContentValues().apply { put("done", if (done) 1 else 0) }
        helper.writableDatabase.update("plan_checks", cv, "id = ?", arrayOf(checkId.toString()))
        reloadAll()
    }

    suspend fun setActivePlan(planId: Long) = withContext(Dispatchers.IO) {
        val db = helper.writableDatabase
        db.beginTransaction()
        try {
            val off = ContentValues().apply { put("is_active", 0) }
            db.update("roadmap_plans", off, null, null)
            val on = ContentValues().apply { put("is_active", 1) }
            db.update("roadmap_plans", on, "id = ?", arrayOf(planId.toString()))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        reloadAll()
    }

    suspend fun deletePlan(planId: Long) = withContext(Dispatchers.IO) {
        val db = helper.writableDatabase
        db.delete("tasks", "plan_id = ?", arrayOf(planId.toString()))
        db.delete("roadmap_plans", "id = ?", arrayOf(planId.toString()))
        reloadAll()
    }

    private data class ParsedLeadTime(
        val cleanTitle: String,
        val timeLabel: String,
        val alarmEnabled: Boolean,
        val alarmHour: Int?,
        val alarmMinute: Int?,
        val plannedMinutes: Int
    )

    private val leadTimeRx = Regex(
        """^\s*\[?\s*(\d{1,2})(?::(\d{2}))?\s*(am|pm)?(?:\s*[-–—]\s*(\d{1,2})(?::(\d{2}))?\s*(am|pm)?)?\s*\]?\s+(.+)$""",
        RegexOption.IGNORE_CASE
    )

    private fun to24Hour(rawHour: Int, ampm: String?): Int? {
        val ap = ampm?.lowercase()
        return when {
            ap == "am" -> if (rawHour !in 1..12) null else if (rawHour == 12) 0 else rawHour
            ap == "pm" -> if (rawHour !in 1..12) null else if (rawHour == 12) 12 else rawHour + 12
            rawHour in 0..23 -> rawHour
            else -> null
        }
    }

    private fun parseLeadingTimeSpec(rawText: String, fallbackMins: Int): ParsedLeadTime {
        val trimmed = rawText.trim()
        val m = leadTimeRx.matchEntire(trimmed)
            ?: return ParsedLeadTime(trimmed, "", false, null, null, fallbackMins)

        val h1Raw = m.groupValues[1].toIntOrNull()
        val m1Str = m.groupValues[2]
        val ap1 = m.groupValues[3].takeIf { it.isNotBlank() }
        // Require explicit ":MM" or "am/pm" so numbered module titles like "4 Python..." never match
        if (h1Raw == null || (m1Str.isEmpty() && ap1 == null)) {
            return ParsedLeadTime(trimmed, "", false, null, null, fallbackMins)
        }
        val min1 = if (m1Str.isEmpty()) 0 else (m1Str.toIntOrNull() ?: return ParsedLeadTime(trimmed, "", false, null, null, fallbackMins))
        if (min1 !in 0..59) return ParsedLeadTime(trimmed, "", false, null, null, fallbackMins)
        val hr1 = to24Hour(h1Raw, ap1) ?: return ParsedLeadTime(trimmed, "", false, null, null, fallbackMins)

        val cleanRest = m.groupValues[7].trim().ifBlank { trimmed }
        val startFmt = "%02d:%02d".format(hr1, min1)

        val h2Raw = m.groupValues[4].toIntOrNull()
        val m2Str = m.groupValues[5]
        val ap2 = m.groupValues[6].takeIf { it.isNotBlank() }
        var label = startFmt
        var dur = fallbackMins

        if (h2Raw != null) {
            val min2 = if (m2Str.isEmpty()) 0 else (m2Str.toIntOrNull() ?: 0)
            val hr2 = to24Hour(h2Raw, ap2 ?: ap1)
            if (hr2 != null && min2 in 0..59) {
                label = "$startFmt – %02d:%02d".format(hr2, min2)
                val diff = ((hr2 * 60 + min2) - (hr1 * 60 + min1) + 1440) % 1440
                if (diff in 15..720) dur = diff
            }
        }

        return ParsedLeadTime(
            cleanTitle = cleanRest,
            timeLabel = label,
            alarmEnabled = true,
            alarmHour = hr1,
            alarmMinute = min1,
            plannedMinutes = dur
        )
    }

    suspend fun commitParsedRoadmap(
        draft: ParsedRoadmapDraft,
        startDate: LocalDate,
        combineTopicAndPractice: Boolean,
        keepSundaysFree: Boolean
    ): Long = withContext(Dispatchers.IO) {
        val db = helper.writableDatabase
        db.beginTransaction()
        var planId = -1L
        try {
            // Deactivate others
            db.update("roadmap_plans", ContentValues().apply { put("is_active", 0) }, null, null)
            planId = db.insert("roadmap_plans", null, ContentValues().apply {
                put("title", draft.title.ifBlank { "My Study Plan" })
                put("source_label", draft.sourceLabel.ifBlank { "Imported" })
                put("start_epoch_day", startDate.toEpochDay())
                put("is_active", 1)
                put("keep_sundays_free", if (keepSundaysFree) 1 else 0)
            })

            var cursorDate = startDate
            for (m in draft.months) {
                val monthId = db.insert("plan_months", null, ContentValues().apply {
                    put("plan_id", planId)
                    put("month_number", m.monthNumber)
                    put("title", m.title)
                    put("objective", m.objective)
                })
                for (g in m.goals) {
                    db.insert("plan_goals", null, ContentValues().apply {
                        put("month_id", monthId); put("title", g); put("done", 0)
                    })
                }
                for (c in m.checks) {
                    db.insert("plan_checks", null, ContentValues().apply {
                        put("month_id", monthId); put("question", c); put("done", 0)
                    })
                }
                for ((rTitle, rUrl) in m.resources) {
                    db.insert("plan_resources", null, ContentValues().apply {
                        put("month_id", monthId); put("title", rTitle); put("url", rUrl)
                    })
                }
                for (w in m.weeks) {
                    val weekId = db.insert("plan_weeks", null, ContentValues().apply {
                        put("month_id", monthId); put("week_number", w.weekNumber); put("title", w.title)
                    })
                    for (d in w.days) {
                        if (keepSundaysFree && cursorDate.dayOfWeek == DayOfWeek.SUNDAY) {
                            cursorDate = cursorDate.plusDays(1)
                        }
                        db.insert("plan_days", null, ContentValues().apply {
                            put("week_id", weekId)
                            put("day_index", d.dayNumber)
                            put("topic", d.topic)
                            put("practice", d.practice)
                            put("done", 0)
                        })
                        val origin = "${m.title} · ${w.title} · Day ${d.dayNumber}"
                        val tSpec = parseLeadingTimeSpec(d.topic, 45)
                        val pSpec = parseLeadingTimeSpec(d.practice, 30)
                        if (combineTopicAndPractice || d.practice.isBlank()) {
                            db.insert("tasks", null, ArcTask(
                                title = tSpec.cleanTitle,
                                subject = draft.title.take(18),
                                planId = planId,
                                planName = draft.title,
                                kindLabel = "Topic",
                                notes = if (d.practice.isNotBlank()) "Practice: ${d.practice}" else "",
                                dueEpochDay = cursorDate.toEpochDay(),
                                timeLabel = tSpec.timeLabel,
                                plannedMinutes = tSpec.plannedMinutes,
                                alarmEnabled = tSpec.alarmEnabled,
                                alarmHour = tSpec.alarmHour,
                                alarmMinute = tSpec.alarmMinute,
                                planOriginText = origin
                            ).toValues())
                        } else {
                            db.insert("tasks", null, ArcTask(
                                title = tSpec.cleanTitle,
                                subject = draft.title.take(18),
                                planId = planId,
                                planName = draft.title,
                                kindLabel = "Topic",
                                dueEpochDay = cursorDate.toEpochDay(),
                                timeLabel = tSpec.timeLabel,
                                plannedMinutes = tSpec.plannedMinutes,
                                alarmEnabled = tSpec.alarmEnabled,
                                alarmHour = tSpec.alarmHour,
                                alarmMinute = tSpec.alarmMinute,
                                planOriginText = origin
                            ).toValues())
                            db.insert("tasks", null, ArcTask(
                                title = pSpec.cleanTitle,
                                subject = draft.title.take(18),
                                planId = planId,
                                planName = draft.title,
                                kindLabel = "Practice",
                                dueEpochDay = cursorDate.toEpochDay(),
                                timeLabel = pSpec.timeLabel,
                                plannedMinutes = pSpec.plannedMinutes,
                                alarmEnabled = pSpec.alarmEnabled,
                                alarmHour = pSpec.alarmHour,
                                alarmMinute = pSpec.alarmMinute,
                                planOriginText = origin
                            ).toValues())
                        }
                        cursorDate = cursorDate.plusDays(1)
                    }
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        reloadAll()
        planId
    }

    fun computeCurrentStreak(sessionsList: List<StudySession> = _sessions.value, tasksList: List<ArcTask> = _tasks.value): Int {
        val activeDays = buildSet {
            sessionsList.filter { it.durationSeconds >= 60 }.forEach { add(it.dateEpochDay) }
            tasksList.filter { it.isDone }.forEach { add(it.dueEpochDay) }
        }
        if (activeDays.isEmpty()) return 0
        var day = LocalDate.now()
        if (!activeDays.contains(day.toEpochDay())) {
            day = day.minusDays(1)
        }
        var streak = 0
        while (activeDays.contains(day.toEpochDay())) {
            streak++
            day = day.minusDays(1)
        }
        return streak
    }

    fun computeBestStreak(sessionsList: List<StudySession> = _sessions.value, tasksList: List<ArcTask> = _tasks.value): Int {
        val days = buildSet {
            sessionsList.filter { it.durationSeconds >= 60 }.forEach { add(it.dateEpochDay) }
            tasksList.filter { it.isDone }.forEach { add(it.dueEpochDay) }
        }.sorted()
        if (days.isEmpty()) return 0
        var best = 1
        var cur = 1
        for (i in 1 until days.size) {
            if (days[i] == days[i - 1] + 1L) {
                cur++
                if (cur > best) best = cur
            } else {
                cur = 1
            }
        }
        return best
    }

    fun computeMonthlyTotals(sessionsList: List<StudySession> = _sessions.value): List<MonthlyTotal> {
        val nowYm = YearMonth.now()
        val grouped = sessionsList.groupBy { YearMonth.from(it.date) }
        val earliest = grouped.keys.minOrNull()?.let { if (it.isBefore(nowYm.minusMonths(5))) it else nowYm.minusMonths(5) }
            ?: nowYm.minusMonths(5)
        val out = mutableListOf<MonthlyTotal>()
        var ym = earliest
        while (!ym.isAfter(nowYm)) {
            val totalSecs = grouped[ym]?.sumOf { it.durationSeconds } ?: 0
            val short = ym.month.getDisplayName(TextStyle.SHORT, Locale.US)
            val full = "${ym.month.getDisplayName(TextStyle.FULL, Locale.US)} ${ym.year}" +
                if (ym == nowYm) " (so far)" else ""
            out.add(MonthlyTotal(ym, short, full, totalSecs / 3600f))
            ym = ym.plusMonths(1)
        }
        return out
    }

    suspend fun clearAllLocalData() = withContext(Dispatchers.IO) {
        val db = helper.writableDatabase
        db.beginTransaction()
        try {
            db.delete("study_sessions", null, null)
            db.delete("tasks", null, null)
            db.delete("plan_days", null, null)
            db.delete("plan_weeks", null, null)
            db.delete("plan_goals", null, null)
            db.delete("plan_checks", null, null)
            db.delete("plan_resources", null, null)
            db.delete("plan_months", null, null)
            db.delete("roadmap_plans", null, null)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        runCatching { appContext.deleteDatabase("arc_planner.db") }
        runCatching { appContext.deleteDatabase("gtask_v2.db") }
        reloadAll()
    }

    private fun queryTasks(): List<ArcTask> {
        val list = mutableListOf<ArcTask>()
        helper.readableDatabase.rawQuery("SELECT * FROM tasks ORDER BY due_epoch_day ASC, id ASC", null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    ArcTask(
                        id = c.getLong(c.getColumnIndexOrThrow("id")),
                        title = c.getString(c.getColumnIndexOrThrow("title")) ?: "",
                        subject = c.getString(c.getColumnIndexOrThrow("subject")) ?: "Personal",
                        planId = if (c.isNull(c.getColumnIndexOrThrow("plan_id"))) null else c.getLong(c.getColumnIndexOrThrow("plan_id")),
                        planName = if (c.isNull(c.getColumnIndexOrThrow("plan_name"))) null else c.getString(c.getColumnIndexOrThrow("plan_name")),
                        kindLabel = if (c.isNull(c.getColumnIndexOrThrow("kind_label"))) null else c.getString(c.getColumnIndexOrThrow("kind_label")),
                        notes = c.getString(c.getColumnIndexOrThrow("notes")) ?: "",
                        dueEpochDay = c.getLong(c.getColumnIndexOrThrow("due_epoch_day")),
                        timeLabel = c.getString(c.getColumnIndexOrThrow("time_label")) ?: "",
                        status = runCatching { TaskStatus.valueOf(c.getString(c.getColumnIndexOrThrow("status")) ?: "PENDING") }.getOrDefault(TaskStatus.PENDING),
                        plannedMinutes = c.getInt(c.getColumnIndexOrThrow("planned_minutes")),
                        focusedMinutes = c.getInt(c.getColumnIndexOrThrow("focused_minutes")),
                        recurrence = runCatching { RecurrenceRule.valueOf(c.getString(c.getColumnIndexOrThrow("recurrence")) ?: "NONE") }.getOrDefault(RecurrenceRule.NONE),
                        alarmEnabled = c.getInt(c.getColumnIndexOrThrow("alarm_enabled")) == 1,
                        alarmHour = if (c.isNull(c.getColumnIndexOrThrow("alarm_hour"))) null else c.getInt(c.getColumnIndexOrThrow("alarm_hour")),
                        alarmMinute = if (c.isNull(c.getColumnIndexOrThrow("alarm_minute"))) null else c.getInt(c.getColumnIndexOrThrow("alarm_minute")),
                        ringtoneUri = if (c.isNull(c.getColumnIndexOrThrow("ringtone_uri"))) null else c.getString(c.getColumnIndexOrThrow("ringtone_uri")),
                        ringtoneTitle = if (c.isNull(c.getColumnIndexOrThrow("ringtone_title"))) null else c.getString(c.getColumnIndexOrThrow("ringtone_title")),
                        planOriginText = c.getString(c.getColumnIndexOrThrow("plan_origin")) ?: ""
                    )
                )
            }
        }
        return list
    }

    private fun querySessions(): List<StudySession> {
        val list = mutableListOf<StudySession>()
        helper.readableDatabase.rawQuery("SELECT * FROM study_sessions ORDER BY start_millis DESC", null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    StudySession(
                        id = c.getLong(c.getColumnIndexOrThrow("id")),
                        taskId = if (c.isNull(c.getColumnIndexOrThrow("task_id"))) null else c.getLong(c.getColumnIndexOrThrow("task_id")),
                        title = c.getString(c.getColumnIndexOrThrow("title")),
                        subject = c.getString(c.getColumnIndexOrThrow("subject")),
                        dateEpochDay = c.getLong(c.getColumnIndexOrThrow("date_epoch_day")),
                        startMillis = c.getLong(c.getColumnIndexOrThrow("start_millis")),
                        durationSeconds = c.getInt(c.getColumnIndexOrThrow("duration_seconds")),
                        pickupCount = c.getColumnIndex("pickup_count").let { idx -> if (idx >= 0 && !c.isNull(idx)) c.getInt(idx) else 0 },
                        longestStretchSeconds = c.getColumnIndex("longest_stretch_seconds").let { idx -> if (idx >= 0 && !c.isNull(idx)) c.getInt(idx) else 0 }
                    )
                )
            }
        }
        return list
    }

    private fun queryPlans(): List<RoadmapPlan> {
        val db = helper.readableDatabase

        // Batch-load all child tables in 6 flat queries (O(N) in-memory grouping instead of 100+ nested N+1 cursors)
        val daysByWeek = HashMap<Long, MutableList<PlanDay>>()
        db.rawQuery("SELECT id, week_id, day_index, topic, practice, done FROM plan_days ORDER BY day_index ASC, id ASC", null).use { dc ->
            while (dc.moveToNext()) {
                val weekId = dc.getLong(1)
                daysByWeek.getOrPut(weekId) { mutableListOf() }.add(
                    PlanDay(
                        id = dc.getLong(0),
                        weekId = weekId,
                        dayIndex = dc.getInt(2),
                        topic = dc.getString(3) ?: "",
                        practice = dc.getString(4) ?: "",
                        done = dc.getInt(5) == 1
                    )
                )
            }
        }

        val weeksByMonth = HashMap<Long, MutableList<PlanWeek>>()
        db.rawQuery("SELECT id, month_id, week_number, title FROM plan_weeks ORDER BY week_number ASC, id ASC", null).use { wc ->
            while (wc.moveToNext()) {
                val wId = wc.getLong(0)
                val mId = wc.getLong(1)
                weeksByMonth.getOrPut(mId) { mutableListOf() }.add(
                    PlanWeek(
                        id = wId,
                        monthId = mId,
                        weekNumber = wc.getInt(2),
                        title = wc.getString(3) ?: "",
                        days = daysByWeek[wId] ?: emptyList()
                    )
                )
            }
        }

        val goalsByMonth = HashMap<Long, MutableList<PlanGoal>>()
        db.rawQuery("SELECT id, month_id, title, done FROM plan_goals ORDER BY id ASC", null).use { gc ->
            while (gc.moveToNext()) {
                val mId = gc.getLong(1)
                goalsByMonth.getOrPut(mId) { mutableListOf() }.add(
                    PlanGoal(gc.getLong(0), mId, gc.getString(2) ?: "", gc.getInt(3) == 1)
                )
            }
        }

        val checksByMonth = HashMap<Long, MutableList<PlanCheck>>()
        db.rawQuery("SELECT id, month_id, question, done FROM plan_checks ORDER BY id ASC", null).use { cc ->
            while (cc.moveToNext()) {
                val mId = cc.getLong(1)
                checksByMonth.getOrPut(mId) { mutableListOf() }.add(
                    PlanCheck(cc.getLong(0), mId, cc.getString(2) ?: "", cc.getInt(3) == 1)
                )
            }
        }

        val resourcesByMonth = HashMap<Long, MutableList<PlanResource>>()
        db.rawQuery("SELECT id, month_id, title, url FROM plan_resources ORDER BY id ASC", null).use { rc ->
            while (rc.moveToNext()) {
                val mId = rc.getLong(1)
                resourcesByMonth.getOrPut(mId) { mutableListOf() }.add(
                    PlanResource(rc.getLong(0), mId, rc.getString(2) ?: "", rc.getString(3) ?: "")
                )
            }
        }

        val monthsByPlan = HashMap<Long, MutableList<PlanMonth>>()
        db.rawQuery("SELECT id, plan_id, month_number, title, objective FROM plan_months ORDER BY month_number ASC, id ASC", null).use { mc ->
            while (mc.moveToNext()) {
                val mId = mc.getLong(0)
                val pId = mc.getLong(1)
                monthsByPlan.getOrPut(pId) { mutableListOf() }.add(
                    PlanMonth(
                        id = mId,
                        planId = pId,
                        monthNumber = mc.getInt(2),
                        title = mc.getString(3) ?: "",
                        objective = mc.getString(4) ?: "",
                        weeks = weeksByMonth[mId] ?: emptyList(),
                        goals = goalsByMonth[mId] ?: emptyList(),
                        checks = checksByMonth[mId] ?: emptyList(),
                        resources = resourcesByMonth[mId] ?: emptyList()
                    )
                )
            }
        }

        val plans = mutableListOf<RoadmapPlan>()
        db.rawQuery("SELECT * FROM roadmap_plans ORDER BY is_active DESC, id DESC", null).use { pc ->
            while (pc.moveToNext()) {
                val planId = pc.getLong(pc.getColumnIndexOrThrow("id"))
                plans.add(
                    RoadmapPlan(
                        id = planId,
                        title = pc.getString(pc.getColumnIndexOrThrow("title")),
                        sourceLabel = pc.getString(pc.getColumnIndexOrThrow("source_label")),
                        startEpochDay = pc.getLong(pc.getColumnIndexOrThrow("start_epoch_day")),
                        targetEndEpochDay = pc.getColumnIndex("target_end_epoch_day").let { idx ->
                            if (idx >= 0 && !pc.isNull(idx)) pc.getLong(idx) else null
                        },
                        isActive = pc.getInt(pc.getColumnIndexOrThrow("is_active")) == 1,
                        keepSundaysFree = pc.getInt(pc.getColumnIndexOrThrow("keep_sundays_free")) == 1,
                        months = monthsByPlan[planId] ?: emptyList()
                    )
                )
            }
        }
        return plans
    }

    private fun ArcTask.toValues(): ContentValues = ContentValues().apply {
        put("title", title)
        put("subject", subject)
        if (planId != null) put("plan_id", planId) else putNull("plan_id")
        if (planName != null) put("plan_name", planName) else putNull("plan_name")
        if (kindLabel != null) put("kind_label", kindLabel) else putNull("kind_label")
        put("notes", notes)
        put("due_epoch_day", dueEpochDay)
        put("time_label", timeLabel)
        put("status", status.name)
        put("planned_minutes", plannedMinutes)
        put("focused_minutes", focusedMinutes)
        put("recurrence", recurrence.name)
        put("alarm_enabled", if (alarmEnabled) 1 else 0)
        if (alarmHour != null) put("alarm_hour", alarmHour) else putNull("alarm_hour")
        if (alarmMinute != null) put("alarm_minute", alarmMinute) else putNull("alarm_minute")
        if (ringtoneUri != null) put("ringtone_uri", ringtoneUri) else putNull("ringtone_uri")
        if (ringtoneTitle != null) put("ringtone_title", ringtoneTitle) else putNull("ringtone_title")
        put("plan_origin", planOriginText)
    }

    /**
     * Exports a 100% cross-platform .gtask / .json bundle directly compatible with both
     * GTask Web App (PWA) and GTask Android (zero cloud servers).
     */
    fun exportUniversalSyncJson(themeTitle: String, dailyGoalMinutes: Int): String {
        val root = JSONObject()
        root.put("gtaskSyncVersion", 2)
        root.put("exportedAt", System.currentTimeMillis())

        val settingsObj = JSONObject().apply {
            put("theme", themeTitle)
            put("dailyGoalMins", dailyGoalMinutes)
        }
        root.put("settings", settingsObj)

        val plansArr = JSONArray()
        _plans.value.forEach { pl ->
            val mArr = JSONArray()
            pl.months.forEach { m ->
                val wArr = JSONArray()
                m.weeks.forEach { w ->
                    val dArr = JSONArray()
                    w.days.forEach { d ->
                        dArr.put(JSONObject().apply {
                            put("id", d.id)
                            put("idx", d.dayIndex)
                            put("topic", d.topic)
                            put("practice", d.practice)
                            put("done", d.done)
                        })
                    }
                    wArr.put(JSONObject().apply {
                        put("id", w.id)
                        put("num", w.weekNumber)
                        put("title", w.title)
                        put("days", dArr)
                    })
                }
                val gArr = JSONArray().apply {
                    m.goals.forEach { g -> put(JSONObject().put("id", g.id).put("title", g.title).put("done", g.done)) }
                }
                val cArr = JSONArray().apply {
                    m.checks.forEach { c -> put(JSONObject().put("id", c.id).put("question", c.question).put("done", c.done)) }
                }
                val rArr = JSONArray().apply {
                    m.resources.forEach { r -> put(JSONObject().put("title", r.title).put("url", r.url)) }
                }
                mArr.put(JSONObject().apply {
                    put("id", m.id)
                    put("num", m.monthNumber)
                    put("title", m.title)
                    put("objective", m.objective)
                    put("weeks", wArr)
                    put("goals", gArr)
                    put("checks", cArr)
                    put("resources", rArr)
                })
            }
            plansArr.put(JSONObject().apply {
                put("id", pl.id)
                put("title", pl.title)
                put("sourceLabel", pl.sourceLabel)
                put("startDay", pl.startDate.toString())
                if (pl.targetEndDate != null) put("targetDay", pl.targetEndDate.toString())
                put("active", pl.isActive)
                put("keepSundaysFree", pl.keepSundaysFree)
                put("months", mArr)
            })
        }
        root.put("plans", plansArr)

        val tasksArr = JSONArray()
        _tasks.value.forEach { t ->
            val hhmm = if (t.alarmHour != null && t.alarmMinute != null) {
                String.format(Locale.US, "%02d:%02d", t.alarmHour, t.alarmMinute)
            } else if (Regex("^\\d{2}:\\d{2}$").matches(t.timeLabel.trim())) {
                t.timeLabel.trim()
            } else ""
            tasksArr.put(JSONObject().apply {
                put("id", t.id)
                put("title", t.title)
                put("subject", t.subject)
                if (t.planId != null) put("planId", t.planId) else put("planId", JSONObject.NULL)
                if (t.planName != null) put("planName", t.planName)
                if (t.kindLabel != null) put("kindLabel", t.kindLabel)
                put("notes", t.notes)
                put("dueDay", t.dueDate.toString())
                put("time", hhmm)
                put("timeLabel", t.timeLabel)
                put("done", t.isDone)
                put("plannedMins", t.plannedMinutes)
                put("focusedMins", t.focusedMinutes)
                put("recur", t.recurrence.label)
                put("alarm", t.alarmEnabled)
            })
        }
        root.put("tasks", tasksArr)

        val sessArr = JSONArray()
        _sessions.value.forEach { s ->
            sessArr.put(JSONObject().apply {
                put("id", s.id)
                put("title", s.title)
                put("subject", s.subject)
                put("dayKey", s.date.toString())
                put("startMs", s.startMillis)
                put("secs", s.durationSeconds)
                put("pickups", s.pickupCount)
                put("longestSecs", s.effectiveLongestStretchSeconds)
            })
        }
        root.put("sessions", sessArr)
        return root.toString(2)
    }

    /**
     * Imports a .gtask / .json bundle from GTask Web App or Android, safely deduplicating
     * existing entries when merge = true. Returns Triple(plansImported, tasksImported, sessionsImported).
     */
    suspend fun importUniversalSyncJson(rawJson: String, merge: Boolean = true): Triple<Int, Int, Int> = withContext(Dispatchers.IO) {
        if (rawJson.length > 6 * 1024 * 1024) throw IllegalArgumentException("Sync file exceeds safe 6 MB limit")
        val root = JSONObject(rawJson)
        val db = helper.writableDatabase
        var plansAdded = 0
        var tasksAdded = 0
        var sessionsAdded = 0

        db.beginTransaction()
        try {
            if (!merge) {
                db.delete("study_sessions", null, null)
                db.delete("tasks", null, null)
                db.delete("plan_days", null, null)
                db.delete("plan_weeks", null, null)
                db.delete("plan_goals", null, null)
                db.delete("plan_checks", null, null)
                db.delete("plan_resources", null, null)
                db.delete("plan_months", null, null)
                db.delete("roadmap_plans", null, null)
            }

            val existingPlanTitles = queryPlans().map { it.title.lowercase(Locale.US) }.toMutableSet()
            val planIdMap = HashMap<Long, Long>()
            val plansArr = root.optJSONArray("plans") ?: JSONArray()

            for (i in 0 until minOf(plansArr.length(), 100)) {
                val pl = plansArr.optJSONObject(i) ?: continue
                val title = pl.optString("title", "Study Plan").take(160).trim().ifEmpty { "Study Plan" }
                val oldId = pl.optLong("id", -1L)
                if (merge && title.lowercase(Locale.US) in existingPlanTitles) {
                    val match = _plans.value.firstOrNull { it.title.equals(title, ignoreCase = true) }
                    if (match != null && oldId > 0) planIdMap[oldId] = match.id
                    continue
                }
                val startDay = runCatching { LocalDate.parse(pl.optString("startDay")).toEpochDay() }
                    .getOrDefault(LocalDate.now().toEpochDay())
                val targetDay = pl.optString("targetDay", "").takeIf { it.isNotBlank() }?.let {
                    runCatching { LocalDate.parse(it).toEpochDay() }.getOrNull()
                }
                val pcv = ContentValues().apply {
                    put("title", title)
                    put("source_label", pl.optString("sourceLabel", "Synced").take(80))
                    put("start_epoch_day", startDay)
                    if (targetDay != null) put("target_end_epoch_day", targetDay) else putNull("target_end_epoch_day")
                    put("is_active", if (pl.optBoolean("active", false) && existingPlanTitles.isEmpty()) 1 else 0)
                    put("keep_sundays_free", if (pl.optBoolean("keepSundaysFree", false)) 1 else 0)
                }
                val newPlanId = db.insert("roadmap_plans", null, pcv)
                if (newPlanId <= 0) continue
                if (oldId > 0) planIdMap[oldId] = newPlanId
                existingPlanTitles.add(title.lowercase(Locale.US))
                plansAdded++

                val monthsArr = pl.optJSONArray("months") ?: JSONArray()
                for (mi in 0 until minOf(monthsArr.length(), 36)) {
                    val m = monthsArr.optJSONObject(mi) ?: continue
                    val mId = db.insert("plan_months", null, ContentValues().apply {
                        put("plan_id", newPlanId)
                        put("month_number", m.optInt("num", mi + 1))
                        put("title", m.optString("title", "Month ${mi + 1}").take(160))
                        put("objective", m.optString("objective", "").take(500))
                    })
                    if (mId <= 0) continue

                    val weeksArr = m.optJSONArray("weeks") ?: JSONArray()
                    for (wi in 0 until minOf(weeksArr.length(), 12)) {
                        val w = weeksArr.optJSONObject(wi) ?: continue
                        val wId = db.insert("plan_weeks", null, ContentValues().apply {
                            put("month_id", mId)
                            put("week_number", w.optInt("num", wi + 1))
                            put("title", w.optString("title", "Week ${wi + 1}").take(160))
                        })
                        if (wId <= 0) continue
                        val daysArr = w.optJSONArray("days") ?: JSONArray()
                        for (di in 0 until minOf(daysArr.length(), 14)) {
                            val d = daysArr.optJSONObject(di) ?: continue
                            db.insert("plan_days", null, ContentValues().apply {
                                put("week_id", wId)
                                put("day_index", d.optInt("idx", di + 1))
                                put("topic", d.optString("topic", "").take(260))
                                put("practice", d.optString("practice", "").take(400))
                                put("done", if (d.optBoolean("done", false)) 1 else 0)
                            })
                        }
                    }

                    val goalsArr = m.optJSONArray("goals") ?: JSONArray()
                    for (gi in 0 until minOf(goalsArr.length(), 40)) {
                        val g = goalsArr.optJSONObject(gi) ?: continue
                        db.insert("plan_goals", null, ContentValues().apply {
                            put("month_id", mId)
                            put("title", g.optString("title", "").take(240))
                            put("done", if (g.optBoolean("done", false)) 1 else 0)
                        })
                    }

                    val checksArr = m.optJSONArray("checks") ?: JSONArray()
                    for (ci in 0 until minOf(checksArr.length(), 40)) {
                        val c = checksArr.optJSONObject(ci) ?: continue
                        db.insert("plan_checks", null, ContentValues().apply {
                            put("month_id", mId)
                            put("question", c.optString("question", "").take(320))
                            put("done", if (c.optBoolean("done", false)) 1 else 0)
                        })
                    }
                }
            }

            val existingTaskKeys = queryTasks().map { "${it.dueEpochDay}|${it.title.lowercase(Locale.US)}" }.toMutableSet()
            val tasksArr = root.optJSONArray("tasks") ?: JSONArray()
            for (ti in 0 until minOf(tasksArr.length(), 5000)) {
                val t = tasksArr.optJSONObject(ti) ?: continue
                val title = t.optString("title", "").take(240).trim()
                if (title.isEmpty()) continue
                val dueEpoch = runCatching { LocalDate.parse(t.optString("dueDay")).toEpochDay() }
                    .getOrDefault(LocalDate.now().toEpochDay())
                val dedupeKey = "$dueEpoch|${title.lowercase(Locale.US)}"
                if (merge && dedupeKey in existingTaskKeys) continue

                val timeRaw = t.optString("time", "").trim()
                val hmParts = timeRaw.split(":")
                val hr = hmParts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23)
                val mn = hmParts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59)
                val timeLabel = t.optString("timeLabel", timeRaw).take(32)
                val oldPlanId = if (t.isNull("planId")) -1L else t.optLong("planId", -1L)
                val mappedPlanId = if (oldPlanId > 0) planIdMap[oldPlanId] else null
                val recur = when (t.optString("recur", "Never")) {
                    "Daily" -> RecurrenceRule.DAILY
                    "Weekly" -> RecurrenceRule.WEEKLY
                    "Weekdays" -> RecurrenceRule.WEEKDAYS
                    else -> RecurrenceRule.NONE
                }
                val alarmOn = t.optBoolean("alarm", false) && hr != null
                val arcTask = ArcTask(
                    title = title,
                    subject = t.optString("subject", "Personal").take(80).ifBlank { "Personal" },
                    planId = mappedPlanId,
                    planName = t.optString("planName", "").takeIf { it.isNotBlank() },
                    kindLabel = t.optString("kindLabel", "").takeIf { it.isNotBlank() },
                    notes = t.optString("notes", "").take(2000),
                    dueEpochDay = dueEpoch,
                    timeLabel = timeLabel,
                    status = if (t.optBoolean("done", false)) TaskStatus.DONE else TaskStatus.PENDING,
                    plannedMinutes = t.optInt("plannedMins", 0).coerceIn(0, 1440),
                    focusedMinutes = t.optInt("focusedMins", 0).coerceIn(0, 100000),
                    recurrence = recur,
                    alarmEnabled = alarmOn,
                    alarmHour = if (alarmOn) hr else null,
                    alarmMinute = if (alarmOn) (mn ?: 0) else null
                )
                if (db.insert("tasks", null, arcTask.toValues()) > 0) {
                    existingTaskKeys.add(dedupeKey)
                    tasksAdded++
                }
            }

            val existingSessionStarts = querySessions().map { it.startMillis }.toMutableSet()
            val sessArr = root.optJSONArray("sessions") ?: JSONArray()
            for (si in 0 until minOf(sessArr.length(), 10000)) {
                val s = sessArr.optJSONObject(si) ?: continue
                val startMs = s.optLong("startMs", 0L).let { if (it > 0L) it else System.currentTimeMillis() + si }
                if (merge && startMs in existingSessionStarts) continue
                val dayEpoch = runCatching { LocalDate.parse(s.optString("dayKey")).toEpochDay() }
                    .getOrDefault(LocalDate.now().toEpochDay())
                val secs = s.optInt("secs", 0).coerceIn(1, 86400)
                val pickups = s.optInt("pickups", 0).coerceAtLeast(0)
                val longest = s.optInt("longestSecs", secs).coerceIn(1, secs)
                val scv = ContentValues().apply {
                    putNull("task_id")
                    put("title", s.optString("title", "Focus session").take(240))
                    put("subject", s.optString("subject", "Focus").take(80))
                    put("date_epoch_day", dayEpoch)
                    put("start_millis", startMs)
                    put("duration_seconds", secs)
                    put("pickup_count", pickups)
                    put("longest_stretch_seconds", longest)
                }
                if (db.insert("study_sessions", null, scv) > 0) {
                    existingSessionStarts.add(startMs)
                    sessionsAdded++
                }
            }

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        reloadAll()
        Triple(plansAdded, tasksAdded, sessionsAdded)
    }

    /**
     * Generates a compact Deflate+Base64URL Quick-Beam string (`GTASK1:...`, <= ~360 chars) containing
     * active today/upcoming tasks + recent streak sessions so it fits cleanly inside a single offline QR code!
     */
    private fun sliceUtf8Safe(input: String, maxBytes: Int): String {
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

    private fun deflateToGtask1(obj: JSONObject): String {
        val rawBytes = obj.toString().toByteArray(Charsets.UTF_8)
        val deflater = Deflater(Deflater.BEST_COMPRESSION, true)
        deflater.setInput(rawBytes)
        deflater.finish()
        val out = java.io.ByteArrayOutputStream(rawBytes.size + 64)
        val chunk = ByteArray(1024)
        while (!deflater.finished()) {
            val count = deflater.deflate(chunk)
            if (count <= 0) break
            out.write(chunk, 0, count)
        }
        deflater.end()
        val b64 = Base64.encodeToString(out.toByteArray(), Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        return "GTASK1:$b64"
    }

    fun exportQuickBeamCode(dailyGoalMinutes: Int): String {
        val today = LocalDate.now().toEpochDay()
        val allCandidates = _tasks.value
            .filter { !it.isDone && it.dueEpochDay >= today - 2L }
            .sortedWith(compareBy({ it.dueEpochDay }, { it.alarmHour ?: 99 }, { it.id }))
        val allSessions = _sessions.value.take(7)

        // Adaptively guarantee Smart Link + GTASK1 fits within QR Version 20 (858 bytes) even for multi-byte UTF-8 scripts
        val budgets = listOf(
            intArrayOf(6, 7, 48, 20),
            intArrayOf(5, 6, 40, 18),
            intArrayOf(4, 5, 34, 16),
            intArrayOf(3, 4, 28, 14),
            intArrayOf(2, 3, 24, 12)
        )
        var lastCode = ""
        for (b in budgets) {
            val maxT = b[0]; val maxS = b[1]; val titleBytes = b[2]; val subjBytes = b[3]
            val obj = JSONObject()
            obj.put("g", dailyGoalMinutes)
            val ta = JSONArray()
            allCandidates.take(maxT).forEach { t ->
                ta.put(JSONArray().apply {
                    put(sliceUtf8Safe(t.title, titleBytes))
                    put(sliceUtf8Safe(t.subject, subjBytes))
                    put(t.dueDate.toString())
                    val hhmm = if (t.alarmHour != null && t.alarmMinute != null) {
                        String.format(Locale.US, "%02d:%02d", t.alarmHour, t.alarmMinute)
                    } else ""
                    put(hhmm)
                })
            }
            obj.put("t", ta)
            val sa = JSONArray()
            allSessions.take(maxS).forEach { s ->
                sa.put(JSONArray().apply {
                    put(s.date.toString())
                    put(s.durationSeconds)
                    put(sliceUtf8Safe(s.subject, 16))
                })
            }
            obj.put("s", sa)
            lastCode = deflateToGtask1(obj)
            if (43 + lastCode.length <= 845) return lastCode
        }
        return lastCode
    }

    /**
     * Imports either a `GTASK1:` compressed Quick-Beam QR code, a `#beam=GTASK1:...` / `gtask://beam?code=...`
     * Smart Link URL, OR raw `.gtask` JSON text!
     */
    suspend fun importQuickBeamOrJson(codeOrJson: String): Triple<Int, Int, Int> = withContext(Dispatchers.IO) {
        val trimmed = codeOrJson.trim()
        if (trimmed.startsWith("{")) {
            return@withContext importUniversalSyncJson(trimmed, merge = true)
        }
        val decodedCandidate = if (trimmed.contains("%3A", ignoreCase = true)) {
            runCatching { java.net.URLDecoder.decode(trimmed, "UTF-8") }.getOrDefault(trimmed)
        } else trimmed
        val extracted = Regex("GTASK1:[A-Za-z0-9_-]+").find(decodedCandidate)?.value ?: decodedCandidate
        if (!extracted.startsWith("GTASK1:")) {
            throw IllegalArgumentException("Unrecognized sync code — expected GTASK1:... or .gtask JSON")
        }
        val b64 = extracted.removePrefix("GTASK1:").trim()
        val compressed = Base64.decode(b64, Base64.URL_SAFE)
        val inflater = Inflater(true)
        inflater.setInput(compressed)
        val outStream = java.io.ByteArrayOutputStream(2048)
        val chunk = ByteArray(2048)
        try {
            while (!inflater.finished()) {
                val count = inflater.inflate(chunk)
                if (count <= 0) {
                    if (inflater.needsInput()) break
                } else {
                    outStream.write(chunk, 0, count)
                    if (outStream.size() > 256 * 1024) throw IllegalArgumentException("Quick-Beam payload too large")
                }
            }
        } finally {
            inflater.end()
        }
        val jsonStr = String(outStream.toByteArray(), Charsets.UTF_8)
        val obj = JSONObject(jsonStr)

        // Expand compact arrays into standard universal sync JSON and merge
        val expanded = JSONObject()
        val tasksArr = JSONArray()
        val ta = obj.optJSONArray("t") ?: JSONArray()
        for (i in 0 until ta.length()) {
            val row = ta.optJSONArray(i) ?: continue
            val timeStr = row.optString(3, "")
            tasksArr.put(JSONObject().apply {
                put("title", row.optString(0, "Study task"))
                put("subject", row.optString(1, "Study"))
                put("dueDay", row.optString(2, LocalDate.now().toString()))
                put("time", timeStr)
                put("alarm", timeStr.isNotBlank())
                put("done", false)
            })
        }
        expanded.put("tasks", tasksArr)

        val sessArr = JSONArray()
        val sa = obj.optJSONArray("s") ?: JSONArray()
        for (i in 0 until sa.length()) {
            val row = sa.optJSONArray(i) ?: continue
            val dayStr = row.optString(0, LocalDate.now().toString())
            val secs = row.optInt(1, 60)
            sessArr.put(JSONObject().apply {
                put("title", "Synced Focus")
                put("subject", row.optString(2, "Focus"))
                put("dayKey", dayStr)
                put("startMs", LocalDate.parse(dayStr).toEpochDay() * 86400_000L + i * 1000L + secs)
                put("secs", secs)
            })
        }
        expanded.put("sessions", sessArr)
        expanded.put("plans", JSONArray())
        importUniversalSyncJson(expanded.toString(), merge = true)
    }
}
