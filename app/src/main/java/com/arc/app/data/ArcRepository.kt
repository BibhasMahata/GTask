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

private class ArcDbHelper(context: Context) : SQLiteOpenHelper(context, "gtask_v2.db", null, 1) {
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
                duration_seconds INTEGER NOT NULL
            )
        """)
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_sessions_day ON study_sessions(date_epoch_day)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_tasks_due ON tasks(due_epoch_day)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        onCreate(db)
    }
}

class ArcRepository(context: Context) {
    private val helper = ArcDbHelper(context.applicationContext)

    private val _tasks = MutableStateFlow<List<ArcTask>>(emptyList())
    val tasks: StateFlow<List<ArcTask>> = _tasks.asStateFlow()

    private val _plans = MutableStateFlow<List<RoadmapPlan>>(emptyList())
    val plans: StateFlow<List<RoadmapPlan>> = _plans.asStateFlow()

    private val _sessions = MutableStateFlow<List<StudySession>>(emptyList())
    val sessions: StateFlow<List<StudySession>> = _sessions.asStateFlow()

    init {
        runCatching { seedStarterIfEmpty() }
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
        startMillis: Long = System.currentTimeMillis()
    ) = withContext(Dispatchers.IO) {
        val safeSecs = durationSeconds.coerceAtLeast(1)
        val db = helper.writableDatabase
        val cv = ContentValues().apply {
            if (taskId != null) put("task_id", taskId) else putNull("task_id")
            put("title", title.trim().ifEmpty { "Focus session" })
            put("subject", subject.trim().ifEmpty { "Focus" })
            put("date_epoch_day", date.toEpochDay())
            put("start_millis", startMillis)
            put("duration_seconds", safeSecs)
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
                        if (combineTopicAndPractice || d.practice.isBlank()) {
                            db.insert("tasks", null, ArcTask(
                                title = d.topic,
                                subject = draft.title.take(18),
                                planId = planId,
                                planName = draft.title,
                                kindLabel = "Topic",
                                notes = if (d.practice.isNotBlank()) "Practice: ${d.practice}" else "",
                                dueEpochDay = cursorDate.toEpochDay(),
                                plannedMinutes = 45,
                                planOriginText = origin
                            ).toValues())
                        } else {
                            db.insert("tasks", null, ArcTask(
                                title = d.topic,
                                subject = draft.title.take(18),
                                planId = planId,
                                planName = draft.title,
                                kindLabel = "Topic",
                                dueEpochDay = cursorDate.toEpochDay(),
                                plannedMinutes = 45,
                                planOriginText = origin
                            ).toValues())
                            db.insert("tasks", null, ArcTask(
                                title = d.practice,
                                subject = draft.title.take(18),
                                planId = planId,
                                planName = draft.title,
                                kindLabel = "Practice",
                                dueEpochDay = cursorDate.toEpochDay(),
                                plannedMinutes = 30,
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
        db.delete("study_sessions", null, null)
        db.delete("tasks", null, null)
        db.delete("roadmap_plans", null, null)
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
                        durationSeconds = c.getInt(c.getColumnIndexOrThrow("duration_seconds"))
                    )
                )
            }
        }
        return list
    }

    private fun queryPlans(): List<RoadmapPlan> {
        val db = helper.readableDatabase
        val plans = mutableListOf<RoadmapPlan>()
        db.rawQuery("SELECT * FROM roadmap_plans ORDER BY is_active DESC, id DESC", null).use { pc ->
            while (pc.moveToNext()) {
                val planId = pc.getLong(pc.getColumnIndexOrThrow("id"))
                val months = mutableListOf<PlanMonth>()
                db.rawQuery("SELECT * FROM plan_months WHERE plan_id = ? ORDER BY month_number ASC", arrayOf(planId.toString())).use { mc ->
                    while (mc.moveToNext()) {
                        val monthId = mc.getLong(mc.getColumnIndexOrThrow("id"))
                        val weeks = mutableListOf<PlanWeek>()
                        db.rawQuery("SELECT * FROM plan_weeks WHERE month_id = ? ORDER BY week_number ASC", arrayOf(monthId.toString())).use { wc ->
                            while (wc.moveToNext()) {
                                val weekId = wc.getLong(wc.getColumnIndexOrThrow("id"))
                                val days = mutableListOf<PlanDay>()
                                db.rawQuery("SELECT * FROM plan_days WHERE week_id = ? ORDER BY day_index ASC", arrayOf(weekId.toString())).use { dc ->
                                    while (dc.moveToNext()) {
                                        days.add(
                                            PlanDay(
                                                id = dc.getLong(dc.getColumnIndexOrThrow("id")),
                                                weekId = weekId,
                                                dayIndex = dc.getInt(dc.getColumnIndexOrThrow("day_index")),
                                                topic = dc.getString(dc.getColumnIndexOrThrow("topic")),
                                                practice = dc.getString(dc.getColumnIndexOrThrow("practice")),
                                                done = dc.getInt(dc.getColumnIndexOrThrow("done")) == 1
                                            )
                                        )
                                    }
                                }
                                weeks.add(PlanWeek(weekId, monthId, wc.getInt(wc.getColumnIndexOrThrow("week_number")), wc.getString(wc.getColumnIndexOrThrow("title")), days))
                            }
                        }
                        val goals = mutableListOf<PlanGoal>()
                        db.rawQuery("SELECT * FROM plan_goals WHERE month_id = ?", arrayOf(monthId.toString())).use { gc ->
                            while (gc.moveToNext()) {
                                goals.add(PlanGoal(gc.getLong(0), monthId, gc.getString(2), gc.getInt(3) == 1))
                            }
                        }
                        val checks = mutableListOf<PlanCheck>()
                        db.rawQuery("SELECT * FROM plan_checks WHERE month_id = ?", arrayOf(monthId.toString())).use { cc ->
                            while (cc.moveToNext()) {
                                checks.add(PlanCheck(cc.getLong(0), monthId, cc.getString(2), cc.getInt(3) == 1))
                            }
                        }
                        val resources = mutableListOf<PlanResource>()
                        db.rawQuery("SELECT * FROM plan_resources WHERE month_id = ?", arrayOf(monthId.toString())).use { rc ->
                            while (rc.moveToNext()) {
                                resources.add(PlanResource(rc.getLong(0), monthId, rc.getString(2), rc.getString(3)))
                            }
                        }
                        months.add(
                            PlanMonth(
                                id = monthId,
                                planId = planId,
                                monthNumber = mc.getInt(mc.getColumnIndexOrThrow("month_number")),
                                title = mc.getString(mc.getColumnIndexOrThrow("title")),
                                objective = mc.getString(mc.getColumnIndexOrThrow("objective")),
                                weeks = weeks,
                                goals = goals,
                                checks = checks,
                                resources = resources
                            )
                        )
                    }
                }
                plans.add(
                    RoadmapPlan(
                        id = planId,
                        title = pc.getString(pc.getColumnIndexOrThrow("title")),
                        sourceLabel = pc.getString(pc.getColumnIndexOrThrow("source_label")),
                        startEpochDay = pc.getLong(pc.getColumnIndexOrThrow("start_epoch_day")),
                        isActive = pc.getInt(pc.getColumnIndexOrThrow("is_active")) == 1,
                        keepSundaysFree = pc.getInt(pc.getColumnIndexOrThrow("keep_sundays_free")) == 1,
                        months = months
                    )
                )
            }
        }
        return plans
    }

    private fun seedStarterIfEmpty() {
        val db = helper.writableDatabase
        val count = db.rawQuery("SELECT COUNT(*) FROM tasks", null).use { if (it.moveToFirst()) it.getInt(0) else 0 }
        if (count > 0) return

        val today = LocalDate.now()
        val zone = ZoneId.systemDefault()
        fun millisAt(d: LocalDate, h: Int, m: Int): Long = d.atTime(LocalTime.of(h, m)).atZone(zone).toInstant().toEpochMilli()

        db.beginTransaction()
        try {
            val planId = db.insert("roadmap_plans", null, ContentValues().apply {
                put("title", "AI Roadmap")
                put("source_label", "Starter plan")
                put("start_epoch_day", today.minusDays(6).toEpochDay())
                put("is_active", 1)
                put("keep_sundays_free", 1)
            })
            val m1 = db.insert("plan_months", null, ContentValues().apply {
                put("plan_id", planId); put("month_number", 1); put("title", "Month 1 · Foundations"); put("objective", "Master core data structures and linear algebra")
            })
            val w1 = db.insert("plan_weeks", null, ContentValues().apply { put("month_id", m1); put("week_number", 1); put("title", "Week 1 · Data structures") })
            db.insert("plan_days", null, ContentValues().apply { put("week_id", w1); put("day_index", 1); put("topic", "Arrays & Hashing"); put("practice", "3 easy problems"); put("done", 1) })
            db.insert("plan_days", null, ContentValues().apply { put("week_id", w1); put("day_index", 2); put("topic", "Two-pointer practice set"); put("practice", "Solve 5 pattern problems"); put("done", 0) })
            db.insert("plan_days", null, ContentValues().apply { put("week_id", w1); put("day_index", 3); put("topic", "Sliding window"); put("practice", "2 medium problems"); put("done", 0) })
            db.insert("plan_goals", null, ContentValues().apply { put("month_id", m1); put("title", "Solve 30 array problems"); put("done", 1) })
            db.insert("plan_goals", null, ContentValues().apply { put("month_id", m1); put("title", "Finish maths refresher notes"); put("done", 0) })
            db.insert("plan_checks", null, ContentValues().apply { put("month_id", m1); put("question", "Can I explain how a hash map resolves collisions?"); put("done", 0) })
            db.insert("plan_resources", null, ContentValues().apply { put("month_id", m1); put("title", "NeetCode Roadmap"); put("url", "https://neetcode.io/roadmap") })
            db.insert("plan_resources", null, ContentValues().apply { put("month_id", m1); put("title", "3Blue1Brown · Linear Algebra"); put("url", "https://www.3blue1brown.com/topics/linear-algebra") })

            val starterTasks = listOf(
                ArcTask(title = "Arrays & Hashing", subject = "Algorithms", planId = planId, planName = "AI Roadmap", kindLabel = "Topic", notes = "Read chapter 2 and solve 3 easy problems.", dueEpochDay = today.toEpochDay(), timeLabel = "10:00", status = TaskStatus.DONE, plannedMinutes = 45, focusedMinutes = 45, planOriginText = "Month 1 · Week 1 · Day 1"),
                ArcTask(title = "Two-pointer practice set", subject = "Algorithms", planId = planId, planName = "AI Roadmap", kindLabel = "Practice", notes = "Solve 5 problems from the practice sheet.", dueEpochDay = today.toEpochDay(), timeLabel = "14:00", plannedMinutes = 60, alarmEnabled = true, alarmHour = 14, alarmMinute = 0, planOriginText = "Month 1 · Week 1 · Day 2"),
                ArcTask(title = "Buy groceries", subject = "Home", dueEpochDay = today.toEpochDay(), timeLabel = "18:00", recurrence = RecurrenceRule.WEEKLY),
                ArcTask(title = "Linear algebra recap", subject = "Maths", planId = planId, planName = "AI Roadmap", kindLabel = "Topic", notes = "Vectors, dot product, matrix multiply.", dueEpochDay = today.minusDays(1).toEpochDay(), plannedMinutes = 30, planOriginText = "Month 1 · Week 2 · Day 1"),
                ArcTask(title = "Sliding window", subject = "Algorithms", planId = planId, planName = "AI Roadmap", kindLabel = "Topic", dueEpochDay = today.plusDays(1).toEpochDay(), timeLabel = "10:00", plannedMinutes = 45, planOriginText = "Month 1 · Week 1 · Day 3")
            )
            starterTasks.forEach { db.insert("tasks", null, it.toValues()) }

            // Seed 7-day streak + past monthly points so Stats, Hourly Breakdown, Monthly Line Graph, and 1-Week Pass work right away
            val recentSessions = listOf(
                StudySession(title = "Arrays & Hashing", subject = "Algorithms", dateEpochDay = today.toEpochDay(), startMillis = millisAt(today, 8, 10), durationSeconds = 45 * 60),
                StudySession(title = "Technical Reading", subject = "Reading", dateEpochDay = today.toEpochDay(), startMillis = millisAt(today, 13, 0), durationSeconds = 35 * 60),
                StudySession(title = "Weekly Recap", subject = "Algorithms", dateEpochDay = today.minusDays(1).toEpochDay(), startMillis = millisAt(today.minusDays(1), 10, 0), durationSeconds = 60 * 60),
                StudySession(title = "Sliding Window", subject = "Algorithms", dateEpochDay = today.minusDays(2).toEpochDay(), startMillis = millisAt(today.minusDays(2), 9, 15), durationSeconds = 90 * 60),
                StudySession(title = "Vectors & Matrices", subject = "Maths", dateEpochDay = today.minusDays(2).toEpochDay(), startMillis = millisAt(today.minusDays(2), 15, 0), durationSeconds = 60 * 60),
                StudySession(title = "Two-Pointer Patterns", subject = "Algorithms", dateEpochDay = today.minusDays(3).toEpochDay(), startMillis = millisAt(today.minusDays(3), 8, 0), durationSeconds = 105 * 60),
                StudySession(title = "Probability Basics", subject = "Maths", dateEpochDay = today.minusDays(3).toEpochDay(), startMillis = millisAt(today.minusDays(3), 14, 0), durationSeconds = 75 * 60),
                StudySession(title = "Matrix Review", subject = "Maths", dateEpochDay = today.minusDays(4).toEpochDay(), startMillis = millisAt(today.minusDays(4), 20, 10), durationSeconds = 30 * 60),
                StudySession(title = "Hash Maps", subject = "Algorithms", dateEpochDay = today.minusDays(5).toEpochDay(), startMillis = millisAt(today.minusDays(5), 8, 30), durationSeconds = 120 * 60),
                StudySession(title = "Core Foundations", subject = "Algorithms", dateEpochDay = today.minusDays(6).toEpochDay(), startMillis = millisAt(today.minusDays(6), 9, 0), durationSeconds = 90 * 60),
                // Prior months so Monthly Comparison line graph shows real multi-month trend
                StudySession(title = "Monthly Study Archive", subject = "Algorithms", dateEpochDay = today.minusMonths(1).withDayOfMonth(15).toEpochDay(), startMillis = millisAt(today.minusMonths(1).withDayOfMonth(15), 10, 0), durationSeconds = 52 * 3600),
                StudySession(title = "Monthly Study Archive", subject = "Maths", dateEpochDay = today.minusMonths(2).withDayOfMonth(15).toEpochDay(), startMillis = millisAt(today.minusMonths(2).withDayOfMonth(15), 10, 0), durationSeconds = 44 * 3600),
                StudySession(title = "Monthly Study Archive", subject = "Algorithms", dateEpochDay = today.minusMonths(3).withDayOfMonth(15).toEpochDay(), startMillis = millisAt(today.minusMonths(3).withDayOfMonth(15), 10, 0), durationSeconds = 32 * 3600),
                StudySession(title = "Monthly Study Archive", subject = "Reading", dateEpochDay = today.minusMonths(4).withDayOfMonth(15).toEpochDay(), startMillis = millisAt(today.minusMonths(4).withDayOfMonth(15), 10, 0), durationSeconds = 36 * 3600)
            )
            recentSessions.forEach { s ->
                db.insert("study_sessions", null, ContentValues().apply {
                    putNull("task_id")
                    put("title", s.title)
                    put("subject", s.subject)
                    put("date_epoch_day", s.dateEpochDay)
                    put("start_millis", s.startMillis)
                    put("duration_seconds", s.durationSeconds)
                })
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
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
}
