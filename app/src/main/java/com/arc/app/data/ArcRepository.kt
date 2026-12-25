package com.arc.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.arc.app.domain.ArcTask
import com.arc.app.domain.AutoSchedulePlacement
import com.arc.app.domain.AutoScheduleResult
import com.arc.app.domain.DistractionEvent
import com.arc.app.domain.FreeStudyWindow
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
import com.arc.app.domain.RoutineBlock
import com.arc.app.domain.SmartNudgeInfo
import com.arc.app.domain.StreakMilestones
import com.arc.app.domain.StreakShieldStatus
import com.arc.app.domain.StudyBuddy
import com.arc.app.domain.StudyDoubt
import com.arc.app.domain.StudySession
import com.arc.app.domain.TaskStatus
import com.arc.app.domain.UserSettings
import com.arc.app.security.StudyBuddyCodec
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

private class ArcDbHelper(context: Context) : SQLiteOpenHelper(context, "gtask_v3.db", null, 5) {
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
            if ("total_lectures" !in planCols) {
                db.execSQL("ALTER TABLE roadmap_plans ADD COLUMN total_lectures INTEGER NOT NULL DEFAULT 0")
            }
            if ("completed_lectures" !in planCols) {
                db.execSQL("ALTER TABLE roadmap_plans ADD COLUMN completed_lectures INTEGER NOT NULL DEFAULT 0")
            }
            val sessCols = tableColumns(db, "study_sessions")
            if ("pickup_count" !in sessCols) {
                db.execSQL("ALTER TABLE study_sessions ADD COLUMN pickup_count INTEGER NOT NULL DEFAULT 0")
            }
            if ("longest_stretch_seconds" !in sessCols) {
                db.execSQL("ALTER TABLE study_sessions ADD COLUMN longest_stretch_seconds INTEGER NOT NULL DEFAULT 0")
            }
            if ("session_note" !in sessCols) {
                db.execSQL("ALTER TABLE study_sessions ADD COLUMN session_note TEXT NOT NULL DEFAULT ''")
            }
            if ("distraction_count" !in sessCols) {
                db.execSQL("ALTER TABLE study_sessions ADD COLUMN distraction_count INTEGER NOT NULL DEFAULT 0")
            }
            if ("distraction_tags" !in sessCols) {
                db.execSQL("ALTER TABLE study_sessions ADD COLUMN distraction_tags TEXT NOT NULL DEFAULT ''")
            }
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS routine_blocks (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL,
                    category TEXT NOT NULL DEFAULT 'work',
                    start_minutes INTEGER NOT NULL,
                    end_minutes INTEGER NOT NULL,
                    days_mask INTEGER NOT NULL DEFAULT 127,
                    enabled INTEGER NOT NULL DEFAULT 1
                )
            """)
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS study_doubts (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    question TEXT NOT NULL,
                    subject TEXT NOT NULL DEFAULT 'Study',
                    session_id INTEGER,
                    created_epoch_day INTEGER NOT NULL,
                    resolved INTEGER NOT NULL DEFAULT 0
                )
            """)
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS distraction_logs (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    timestamp_millis INTEGER NOT NULL,
                    date_epoch_day INTEGER NOT NULL,
                    hour INTEGER NOT NULL DEFAULT 12,
                    trigger_label TEXT NOT NULL DEFAULT 'Phone / Social',
                    session_title TEXT NOT NULL DEFAULT 'Focus'
                )
            """)
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS streak_freezes (
                    epoch_day INTEGER PRIMARY KEY
                )
            """)
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS study_buddies (
                    id TEXT PRIMARY KEY,
                    name TEXT NOT NULL,
                    streak_days INTEGER NOT NULL DEFAULT 0,
                    best_streak INTEGER NOT NULL DEFAULT 0,
                    crest TEXT NOT NULL DEFAULT 'Spark Starter',
                    today_minutes INTEGER NOT NULL DEFAULT 0,
                    week_minutes INTEGER NOT NULL DEFAULT 0,
                    d7_csv TEXT NOT NULL DEFAULT '0,0,0,0,0,0,0',
                    purity_pct INTEGER NOT NULL DEFAULT 100,
                    subject TEXT NOT NULL DEFAULT '',
                    updated_millis INTEGER NOT NULL
                )
            """)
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

    private val _routineBlocks = MutableStateFlow<List<RoutineBlock>>(emptyList())
    val routineBlocks: StateFlow<List<RoutineBlock>> = _routineBlocks.asStateFlow()

    private val _doubts = MutableStateFlow<List<StudyDoubt>>(emptyList())
    val doubts: StateFlow<List<StudyDoubt>> = _doubts.asStateFlow()

    private val _distractions = MutableStateFlow<List<DistractionEvent>>(emptyList())
    val distractions: StateFlow<List<DistractionEvent>> = _distractions.asStateFlow()

    private val _freezeDays = MutableStateFlow<Set<Long>>(emptySet())
    val freezeDays: StateFlow<Set<Long>> = _freezeDays.asStateFlow()

    private val _buddies = MutableStateFlow<List<StudyBuddy>>(emptyList())
    val buddies: StateFlow<List<StudyBuddy>> = _buddies.asStateFlow()

    init {
        runCatching { reloadAll() }
    }

    fun reloadAll() {
        _tasks.value = queryTasks()
        _plans.value = queryPlans()
        _sessions.value = querySessions()
        _routineBlocks.value = queryRoutineBlocks()
        _doubts.value = queryDoubts()
        _distractions.value = queryDistractions()
        _freezeDays.value = queryFreezeDays()
        _buddies.value = queryBuddies()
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

    suspend fun clearCompletedTasks(): Int = withContext(Dispatchers.IO) {
        val deleted = helper.writableDatabase.delete("tasks", "status = ?", arrayOf(TaskStatus.DONE.name))
        reloadAll()
        deleted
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

    suspend fun setPlanLectures(planId: Long, completed: Int, total: Int) = withContext(Dispatchers.IO) {
        val safeTotal = total.coerceIn(0, 5000)
        val safeDone = completed.coerceIn(0, if (safeTotal > 0) safeTotal else 5000)
        val cv = ContentValues().apply {
            put("total_lectures", safeTotal)
            put("completed_lectures", safeDone)
        }
        helper.writableDatabase.update("roadmap_plans", cv, "id = ?", arrayOf(planId.toString()))
        reloadAll()
    }

    suspend fun bumpPlanLecture(planId: Long, delta: Int): RoadmapPlan? = withContext(Dispatchers.IO) {
        val cur = _plans.value.firstOrNull { it.id == planId } ?: return@withContext null
        val tot = cur.totalLectures.coerceAtLeast(0)
        val nextDone = if (tot > 0) (cur.completedLectures + delta).coerceIn(0, tot) else (cur.completedLectures + delta).coerceAtLeast(0)
        val cv = ContentValues().apply { put("completed_lectures", nextDone) }
        helper.writableDatabase.update("roadmap_plans", cv, "id = ?", arrayOf(planId.toString()))
        reloadAll()
        _plans.value.firstOrNull { it.id == planId }
    }

    /* ==================== ROUTINE LIFE BLOCKS & FREE-SLOT AUTO-SCHEDULER ==================== */
    suspend fun loadCreatorStudentRoutinePreset() = withContext(Dispatchers.IO) {
        val db = helper.writableDatabase
        db.beginTransaction()
        try {
            db.delete("routine_blocks", null, null)
            RoutineBlock.creatorStudentPreset().forEach { b ->
                db.insert("routine_blocks", null, ContentValues().apply {
                    put("title", b.title)
                    put("category", b.category)
                    put("start_minutes", b.startMinutes)
                    put("end_minutes", b.endMinutes)
                    put("days_mask", b.daysMask)
                    put("enabled", if (b.enabled) 1 else 0)
                })
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        reloadAll()
    }

    suspend fun addRoutineBlock(block: RoutineBlock) = withContext(Dispatchers.IO) {
        helper.writableDatabase.insert("routine_blocks", null, ContentValues().apply {
            put("title", block.title.take(80).trim().ifEmpty { "Routine Block" })
            put("category", block.category)
            put("start_minutes", ((block.startMinutes % 1440) + 1440) % 1440)
            put("end_minutes", ((block.endMinutes % 1440) + 1440) % 1440)
            put("days_mask", (block.daysMask and 127).let { if (it == 0) 127 else it })
            put("enabled", if (block.enabled) 1 else 0)
        })
        reloadAll()
    }

    suspend fun toggleRoutineBlock(blockId: Long, enabled: Boolean) = withContext(Dispatchers.IO) {
        val cv = ContentValues().apply { put("enabled", if (enabled) 1 else 0) }
        helper.writableDatabase.update("routine_blocks", cv, "id = ?", arrayOf(blockId.toString()))
        reloadAll()
    }

    suspend fun deleteRoutineBlock(blockId: Long) = withContext(Dispatchers.IO) {
        helper.writableDatabase.delete("routine_blocks", "id = ?", arrayOf(blockId.toString()))
        reloadAll()
    }

    private fun extractTaskStartMinutes(task: ArcTask): Int? {
        if (task.alarmHour != null && task.alarmMinute != null) {
            return (task.alarmHour * 60 + task.alarmMinute).coerceIn(0, 1439)
        }
        val m = Regex("^(\\d{1,2}):(\\d{2})").find(task.timeLabel.trim()) ?: return null
        val h = m.groupValues[1].toIntOrNull() ?: return null
        val mn = m.groupValues[2].toIntOrNull() ?: return null
        return if (h in 0..23 && mn in 0..59) h * 60 + mn else null
    }

    private fun dayBitForEpochDay(epochDay: Long): Int =
        LocalDate.ofEpochDay(epochDay).dayOfWeek.value - 1 // 0=Mon .. 6=Sun

    private fun buildDayBusyTimeline(epochDay: Long, blocks: List<RoutineBlock>, fixedTasks: List<ArcTask>): IntArray {
        val busy = IntArray(1440)
        val bitToday = dayBitForEpochDay(epochDay)
        val bitPrev = dayBitForEpochDay(epochDay - 1L)
        for (rb in blocks) {
            if (!rb.enabled) continue
            val mask = (rb.daysMask and 127).let { if (it == 0) 127 else it }
            val st = ((rb.startMinutes % 1440) + 1440) % 1440
            val en = ((rb.endMinutes % 1440) + 1440) % 1440
            if (st == en) continue
            if (st < en) {
                if ((mask and (1 shl bitToday)) != 0) {
                    for (m in st until en) busy[m] = 1
                }
            } else {
                if ((mask and (1 shl bitToday)) != 0) {
                    for (m in st until 1440) busy[m] = 1
                }
                if ((mask and (1 shl bitPrev)) != 0) {
                    for (m in 0 until en) busy[m] = 1
                }
            }
        }
        for (t in fixedTasks) {
            val st = extractTaskStartMinutes(t) ?: continue
            val dur = (if (t.plannedMinutes > 0) t.plannedMinutes else 45).coerceIn(20, 240)
            val end = (st + dur + 10).coerceAtMost(1440)
            for (m in st until end) busy[m] = 2
        }
        return busy
    }

    private fun isTaskCollidingWithRoutine(task: ArcTask, epochDay: Long, blocks: List<RoutineBlock>): Boolean {
        val st = extractTaskStartMinutes(task) ?: return false
        val busy = buildDayBusyTimeline(epochDay, blocks, emptyList())
        val dur = (if (task.plannedMinutes > 0) task.plannedMinutes else 45).coerceIn(20, 180)
        for (m in st until (st + dur).coerceAtMost(1440)) {
            if (busy[m] == 1) return true
        }
        return false
    }

    fun computeFreeStudyWindowsSync(
        epochDay: Long,
        respectClockNow: Boolean = true,
        fixedTasks: List<ArcTask> = emptyList(),
        blocks: List<RoutineBlock> = _routineBlocks.value
    ): List<FreeStudyWindow> {
        val today = LocalDate.now().toEpochDay()
        val busy = buildDayBusyTimeline(epochDay, blocks, fixedTasks)
        var minStart = 0
        if (respectClockNow && epochDay == today) {
            val now = LocalTime.now()
            val rawNow = now.hour * 60 + now.minute + 10
            minStart = (((rawNow + 14) / 15) * 15).coerceAtMost(1440)
        } else if (blocks.none { it.enabled }) {
            minStart = maxOf(minStart, 510)
            for (m in 1350 until 1440) busy[m] = 1
        }
        val windows = mutableListOf<FreeStudyWindow>()
        var i = minStart
        while (i < 1440) {
            while (i < 1440 && busy[i] != 0) i++
            if (i >= 1440) break
            val winStart = ((i + 4) / 5) * 5
            var j = winStart
            while (j < 1440 && busy[j] == 0) j++
            if (j - winStart >= 25) {
                windows.add(FreeStudyWindow(winStart, j))
            }
            i = j + 1
        }
        return windows
    }

    fun previewRoutineAutoScheduleSync(
        includeOverdue: Boolean = true,
        capPerDayToGoal: Boolean = true,
        dailyGoalMinutes: Int = 180
    ): AutoScheduleResult {
        val today = LocalDate.now().toEpochDay()
        val allTasks = _tasks.value
        val blocks = _routineBlocks.value
        val planSkipSun = _plans.value.associate { it.id to it.keepSundaysFree }

        val candidates = allTasks.filter { t ->
            if (t.isDone) return@filter false
            if (includeOverdue && t.dueEpochDay < today) return@filter true
            if (t.dueEpochDay == today) {
                extractTaskStartMinutes(t) == null || isTaskCollidingWithRoutine(t, today, blocks)
            } else false
        }.sortedWith(compareBy({ it.dueEpochDay }, { it.planId == null }, { it.id }))

        val candidateIds = candidates.map { it.id }.toHashSet()
        val fixedToday = allTasks.filter { !it.isDone && it.dueEpochDay == today && it.id !in candidateIds && extractTaskStartMinutes(it) != null }
        val todayWindows = computeFreeStudyWindowsSync(today, respectClockNow = true, fixedTasks = fixedToday, blocks = blocks)
        val todayFreeMins = todayWindows.sumOf { it.durationMinutes }

        val maxDailyMins = if (capPerDayToGoal) (dailyGoalMinutes + 30).coerceAtLeast(90) else 480
        val placements = mutableListOf<AutoSchedulePlacement>()
        val remaining = candidates.toMutableList()

        data class MutableWin(var cursor: Int, val endMins: Int)

        for (dayOffset in 0 until 21) {
            if (remaining.isEmpty()) break
            val curDay = today + dayOffset.toLong()
            val isSunday = LocalDate.ofEpochDay(curDay).dayOfWeek == DayOfWeek.SUNDAY
            val fixedOnDay = allTasks.filter { !it.isDone && it.dueEpochDay == curDay && it.id !in candidateIds && extractTaskStartMinutes(it) != null }
            var usedTodayMins = fixedOnDay.sumOf { if (it.plannedMinutes > 0) it.plannedMinutes else 45 }
            val windows = computeFreeStudyWindowsSync(curDay, respectClockNow = dayOffset == 0, fixedTasks = fixedOnDay, blocks = blocks)
                .map { MutableWin(it.startMinutes, it.endMinutes) }

            var ri = 0
            while (ri < remaining.size) {
                val task = remaining[ri]
                val skipSun = task.planId?.let { planSkipSun[it] } ?: false
                if (isSunday && skipSun) {
                    ri++
                    continue
                }
                val dur = (if (task.plannedMinutes > 0) task.plannedMinutes else 45).coerceIn(25, 180)
                if (usedTodayMins + dur > maxDailyMins && dayOffset < 20) break
                val win = windows.firstOrNull { (it.endMins - it.cursor) >= dur }
                if (win == null) {
                    ri++
                    continue
                }
                val startM = win.cursor
                win.cursor = ((startM + dur + 10 + 4) / 5) * 5
                usedTodayMins += dur
                placements.add(AutoSchedulePlacement(task, curDay, startM, dur))
                remaining.removeAt(ri)
            }
        }
        return AutoScheduleResult(placements, todayWindows, todayFreeMins, remaining.size)
    }

    suspend fun applyRoutineAutoSchedule(
        includeOverdue: Boolean = true,
        capPerDayToGoal: Boolean = true,
        dailyGoalMinutes: Int = 180
    ): AutoScheduleResult = withContext(Dispatchers.IO) {
        val preview = previewRoutineAutoScheduleSync(includeOverdue, capPerDayToGoal, dailyGoalMinutes)
        if (preview.placements.isNotEmpty()) {
            val db = helper.writableDatabase
            db.beginTransaction()
            try {
                preview.placements.forEach { p ->
                    val hr = (p.startMinutes / 60).coerceIn(0, 23)
                    val mn = (p.startMinutes % 60).coerceIn(0, 59)
                    val updated = p.task.copy(
                        dueEpochDay = p.dueEpochDay,
                        timeLabel = p.time24,
                        plannedMinutes = if (p.task.plannedMinutes > 0) p.task.plannedMinutes else p.durationMinutes,
                        alarmEnabled = true,
                        alarmHour = hr,
                        alarmMinute = mn
                    )
                    db.update("tasks", updated.toValues(), "id = ?", arrayOf(p.task.id.toString()))
                }
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
            reloadAll()
        }
        preview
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
        longestStretchSeconds: Int = durationSeconds,
        sessionNote: String = "",
        distractionCount: Int = 0,
        distractionTags: String = ""
    ): Long = withContext(Dispatchers.IO) {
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
            put("session_note", sessionNote.take(600))
            put("distraction_count", distractionCount.coerceAtLeast(0))
            put("distraction_tags", distractionTags.take(200))
        }
        val sessionId = db.insert("study_sessions", null, cv)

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
        sessionId
    }

    suspend fun saveSessionReflectionAndDoubts(
        sessionId: Long,
        note: String,
        doubtQuestions: List<String>,
        subject: String
    ) = withContext(Dispatchers.IO) {
        val db = helper.writableDatabase
        val today = LocalDate.now().toEpochDay()
        db.beginTransaction()
        try {
            if (sessionId > 0 && note.isNotBlank()) {
                val cv = ContentValues().apply { put("session_note", note.trim().take(600)) }
                db.update("study_sessions", cv, "id = ?", arrayOf(sessionId.toString()))
            }
            doubtQuestions.map { it.trim() }.filter { it.isNotEmpty() }.take(20).forEach { q ->
                db.insert("study_doubts", null, ContentValues().apply {
                    put("question", q.take(400))
                    put("subject", subject.ifBlank { "Study" }.take(80))
                    if (sessionId > 0) put("session_id", sessionId) else putNull("session_id")
                    put("created_epoch_day", today)
                    put("resolved", 0)
                })
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        reloadAll()
    }

    suspend fun addDoubt(question: String, subject: String, sessionId: Long? = null) = withContext(Dispatchers.IO) {
        val clean = question.trim().take(400)
        if (clean.isEmpty()) return@withContext
        helper.writableDatabase.insert("study_doubts", null, ContentValues().apply {
            put("question", clean)
            put("subject", subject.trim().ifEmpty { "Study" }.take(80))
            if (sessionId != null) put("session_id", sessionId) else putNull("session_id")
            put("created_epoch_day", LocalDate.now().toEpochDay())
            put("resolved", 0)
        })
        reloadAll()
    }

    suspend fun toggleDoubtResolved(doubtId: Long, resolved: Boolean) = withContext(Dispatchers.IO) {
        val cv = ContentValues().apply { put("resolved", if (resolved) 1 else 0) }
        helper.writableDatabase.update("study_doubts", cv, "id = ?", arrayOf(doubtId.toString()))
        reloadAll()
    }

    suspend fun deleteDoubt(doubtId: Long) = withContext(Dispatchers.IO) {
        helper.writableDatabase.delete("study_doubts", "id = ?", arrayOf(doubtId.toString()))
        reloadAll()
    }

    suspend fun scheduleDoubtAsTodayTask(doubt: StudyDoubt): ArcTask = withContext(Dispatchers.IO) {
        val today = LocalDate.now().toEpochDay()
        val fixedToday = _tasks.value.filter { !it.isDone && it.dueEpochDay == today && extractTaskStartMinutes(it) != null }
        val slot = computeFreeStudyWindowsSync(today, respectClockNow = true, fixedTasks = fixedToday)
            .firstOrNull { it.durationMinutes >= 25 }
        val hr = slot?.let { (it.startMinutes / 60).coerceIn(0, 23) }
        val mn = slot?.let { (it.startMinutes % 60).coerceIn(0, 59) }
        val timeLbl = if (hr != null && mn != null) String.format(Locale.US, "%02d:%02d", hr, mn) else ""
        val task = ArcTask(
            title = "[Clear Doubt] ${doubt.question}".take(220),
            subject = doubt.subject.ifBlank { "Study" },
            kindLabel = "Doubt Review",
            notes = "Created from Doubts Inbox (${doubt.createdDate})",
            dueEpochDay = today,
            timeLabel = timeLbl,
            plannedMinutes = 25,
            alarmEnabled = hr != null,
            alarmHour = hr,
            alarmMinute = mn
        )
        val id = helper.writableDatabase.insert("tasks", null, task.toValues())
        reloadAll()
        task.copy(id = id)
    }

    suspend fun logDistractionEvent(trigger: String, sessionTitle: String) = withContext(Dispatchers.IO) {
        val nowMs = System.currentTimeMillis()
        val nowHour = LocalTime.now().hour
        helper.writableDatabase.insert("distraction_logs", null, ContentValues().apply {
            put("timestamp_millis", nowMs)
            put("date_epoch_day", LocalDate.now().toEpochDay())
            put("hour", nowHour)
            put("trigger_label", trigger.take(60).ifBlank { "Phone / Social" })
            put("session_title", sessionTitle.take(140).ifBlank { "Focus" })
        })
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

    fun computeRealActiveDaysSync(
        sessionsList: List<StudySession> = _sessions.value,
        tasksList: List<ArcTask> = _tasks.value
    ): Set<Long> = buildSet {
        sessionsList.filter { it.durationSeconds >= 60 }.forEach { add(it.dateEpochDay) }
        tasksList.filter { it.isDone }.forEach { add(it.dueEpochDay) }
    }

    fun computeStreakShieldStatusSync(
        sessionsList: List<StudySession> = _sessions.value,
        tasksList: List<ArcTask> = _tasks.value,
        freezes: Set<Long> = _freezeDays.value
    ): StreakShieldStatus {
        val realDays = computeRealActiveDaysSync(sessionsList, tasksList)
        val realCount = realDays.size
        val earnedTotal = realCount / 7
        val used = freezes.sortedDescending()
        val available = (earnedTotal - used.size).coerceIn(0, 3)
        val daysIntoNext = realCount % 7
        val daysToNext = 7 - daysIntoNext
        val effective = realDays + freezes
        val today = LocalDate.now().toEpochDay()
        val repairable = (1..7).map { today - it.toLong() }.firstOrNull { cand ->
            cand !in effective && (cand - 1L) in effective
        }
        return StreakShieldStatus(
            realActiveDays = realCount,
            availableShields = available,
            maxHeld = 3,
            usedFreezeEpochDays = used,
            daysIntoNext = daysIntoNext,
            daysToNext = daysToNext,
            repairableEpochDay = repairable
        )
    }

    suspend fun autoProtectStreakWithFreezeIfNeeded(autoEnabled: Boolean): Boolean = withContext(Dispatchers.IO) {
        if (!autoEnabled) return@withContext false
        val st = computeStreakShieldStatusSync()
        if (st.availableShields <= 0) return@withContext false
        val today = LocalDate.now().toEpochDay()
        val yesterday = today - 1L
        val twoDaysAgo = today - 2L
        val effective = computeRealActiveDaysSync() + _freezeDays.value
        if (yesterday !in effective && twoDaysAgo in effective) {
            helper.writableDatabase.insertWithOnConflict(
                "streak_freezes",
                null,
                ContentValues().apply { put("epoch_day", yesterday) },
                SQLiteDatabase.CONFLICT_IGNORE
            )
            reloadAll()
            return@withContext true
        }
        false
    }

    suspend fun useStreakShieldOnDay(epochDay: Long): Boolean = withContext(Dispatchers.IO) {
        val st = computeStreakShieldStatusSync()
        if (st.availableShields <= 0) return@withContext false
        helper.writableDatabase.insertWithOnConflict(
            "streak_freezes",
            null,
            ContentValues().apply { put("epoch_day", epochDay) },
            SQLiteDatabase.CONFLICT_IGNORE
        )
        reloadAll()
        true
    }

    /* ==================== FEATURE #11: STUDY BUDDIES (OFFLINE QR) ==================== */
    fun buildMyStudyBuddySnapshotSync(settings: UserSettings): StudyBuddy {
        val today = LocalDate.now()
        val streak = computeCurrentStreak()
        val best = maxOf(streak, computeBestStreak())
        val crest = StreakMilestones.all.lastOrNull { best >= it.days }?.badgeName ?: "Spark Starter"
        val d7 = (6 downTo 0).map { off ->
            val ep = today.minusDays(off.toLong()).toEpochDay()
            (_sessions.value.filter { it.dateEpochDay == ep }.sumOf { it.durationSeconds } / 60).coerceIn(0, 1440)
        }
        val cut7 = today.minusDays(6).toEpochDay()
        val wkSess = _sessions.value.filter { it.dateEpochDay >= cut7 }
        val purity = if (wkSess.isEmpty()) 100 else (wkSess.count { it.distractionCount == 0 && it.pickupCount == 0 } * 100 / wkSess.size)
        val activePlan = _plans.value.firstOrNull { it.isActive } ?: _plans.value.firstOrNull()
        val topSubj = activePlan?.title
            ?: _sessions.value.take(30).groupBy { it.subject.ifBlank { "Focus" } }
                .maxByOrNull { (_, l) -> l.sumOf { it.durationSeconds } }?.key
            ?: ""
        return StudyBuddy(
            id = settings.buddyId.ifBlank { "bd_local" },
            name = settings.buddyNickname.trim().ifBlank { "Study Scholar" }.take(28),
            streakDays = streak,
            bestStreak = best,
            crest = crest,
            todayMinutes = d7.last(),
            weekMinutes = d7.sum(),
            last7Minutes = d7,
            purityPct = purity,
            subject = if (settings.buddyShareSubject) StudyBuddyCodec.sliceUtf8Safe(topSubj, 28) else "",
            updatedMillis = System.currentTimeMillis()
        )
    }

    suspend fun upsertStudyBuddy(buddy: StudyBuddy): Boolean = withContext(Dispatchers.IO) {
        val db = helper.writableDatabase
        val existingByName = _buddies.value.firstOrNull {
            it.id == buddy.id || it.name.equals(buddy.name, ignoreCase = true)
        }
        val targetId = existingByName?.id ?: buddy.id
        val isUpdate = existingByName != null
        val d7Csv = (0 until 7).joinToString(",") { i -> buddy.last7Minutes.getOrElse(i) { 0 }.coerceIn(0, 1440).toString() }
        db.insertWithOnConflict(
            "study_buddies",
            null,
            ContentValues().apply {
                put("id", targetId)
                put("name", buddy.name.trim().take(28).ifBlank { "Study Buddy" })
                put("streak_days", buddy.streakDays.coerceIn(0, 9999))
                put("best_streak", maxOf(buddy.streakDays, buddy.bestStreak).coerceIn(0, 9999))
                put("crest", buddy.crest.trim().take(36).ifBlank { "Spark Starter" })
                put("today_minutes", buddy.todayMinutes.coerceIn(0, 1440))
                put("week_minutes", buddy.weekMinutes.coerceIn(0, 10080))
                put("d7_csv", d7Csv)
                put("purity_pct", buddy.purityPct.coerceIn(0, 100))
                put("subject", buddy.subject.trim().take(32))
                put("updated_millis", System.currentTimeMillis())
            },
            SQLiteDatabase.CONFLICT_REPLACE
        )
        reloadAll()
        isUpdate
    }

    suspend fun deleteStudyBuddy(buddyId: String) = withContext(Dispatchers.IO) {
        helper.writableDatabase.delete("study_buddies", "id = ?", arrayOf(buddyId))
        reloadAll()
    }

    fun computeSmartStudyNudgeSync(
        sessionsList: List<StudySession> = _sessions.value,
        blocks: List<RoutineBlock> = _routineBlocks.value
    ): SmartNudgeInfo {
        val today = LocalDate.now().toEpochDay()
        val cut14 = today - 13L
        val zone = ZoneId.systemDefault()
        val dayFirstMap = HashMap<Long, Int>()
        sessionsList.forEach { s ->
            if (s.durationSeconds < 300 || s.startMillis <= 0L || s.dateEpochDay < cut14) return@forEach
            val lt = Instant.ofEpochMilli(s.startMillis).atZone(zone).toLocalTime()
            val mins = lt.hour * 60 + lt.minute
            val prev = dayFirstMap[s.dateEpochDay]
            if (prev == null || mins < prev) dayFirstMap[s.dateEpochDay] = mins
        }
        val firstMins = dayFirstMap.values.sorted()
        val learned = firstMins.size >= 2
        val habitMins = when {
            learned -> firstMins[firstMins.size / 2]
            firstMins.size == 1 -> firstMins[0]
            else -> 930 // default 3:30 PM
        }
        val rawNudge = (habitMins - 5 + 1440) % 1440

        val quietMask = BooleanArray(1440)
        val bitToday = dayBitForEpochDay(today)
        val bitPrev = dayBitForEpochDay(today - 1L)
        var quietBlockCount = 0
        for (rb in blocks) {
            if (!rb.enabled || (rb.category != "sleep" && rb.category != "work")) continue
            val mask = (rb.daysMask and 127).let { if (it == 0) 127 else it }
            val st = ((rb.startMinutes % 1440) + 1440) % 1440
            val en = ((rb.endMinutes % 1440) + 1440) % 1440
            if (st == en) continue
            if ((mask and (1 shl bitToday)) != 0) {
                quietBlockCount++
                if (st < en) {
                    for (m in st until en) quietMask[m] = true
                } else {
                    for (m in st until 1440) quietMask[m] = true
                }
            }
            if (st > en && (mask and (1 shl bitPrev)) != 0) {
                for (m in 0 until en) quietMask[m] = true
            }
        }

        val now = LocalTime.now()
        val nowMins = now.hour * 60 + now.minute
        val isQuietNow = quietMask[nowMins]
        var safeNudge = rawNudge
        var shifted = false
        if (quietMask[safeNudge]) {
            var guard = 0
            while (quietMask[safeNudge] && guard < 1440) {
                safeNudge = (safeNudge + 1) % 1440
                guard++
            }
            if (guard < 1440) {
                val padded = (safeNudge + 5) % 1440
                if (!quietMask[padded]) safeNudge = padded
                shifted = true
            }
        }
        return SmartNudgeInfo(
            learned = learned,
            sampleDays = firstMins.size,
            habitMinuteOfDay = habitMins,
            safeNudgeMinuteOfDay = safeNudge,
            shiftedOutOfQuiet = shifted,
            isQuietNow = isQuietNow,
            quietBlockCount = quietBlockCount
        )
    }

    fun computeCurrentStreak(
        sessionsList: List<StudySession> = _sessions.value,
        tasksList: List<ArcTask> = _tasks.value,
        freezes: Set<Long> = _freezeDays.value
    ): Int {
        val activeDays = computeRealActiveDaysSync(sessionsList, tasksList) + freezes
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

    fun computeBestStreak(
        sessionsList: List<StudySession> = _sessions.value,
        tasksList: List<ArcTask> = _tasks.value,
        freezes: Set<Long> = _freezeDays.value
    ): Int {
        val days = (computeRealActiveDaysSync(sessionsList, tasksList) + freezes).sorted()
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
            db.delete("study_buddies", null, null)
            db.delete("streak_freezes", null, null)
            db.delete("distraction_logs", null, null)
            db.delete("study_doubts", null, null)
            db.delete("routine_blocks", null, null)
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
                        longestStretchSeconds = c.getColumnIndex("longest_stretch_seconds").let { idx -> if (idx >= 0 && !c.isNull(idx)) c.getInt(idx) else 0 },
                        sessionNote = c.getColumnIndex("session_note").let { idx -> if (idx >= 0 && !c.isNull(idx)) c.getString(idx) ?: "" else "" },
                        distractionCount = c.getColumnIndex("distraction_count").let { idx -> if (idx >= 0 && !c.isNull(idx)) c.getInt(idx) else 0 },
                        distractionTags = c.getColumnIndex("distraction_tags").let { idx -> if (idx >= 0 && !c.isNull(idx)) c.getString(idx) ?: "" else "" }
                    )
                )
            }
        }
        return list
    }

    private fun queryRoutineBlocks(): List<RoutineBlock> {
        val list = mutableListOf<RoutineBlock>()
        runCatching {
            helper.readableDatabase.rawQuery("SELECT * FROM routine_blocks ORDER BY start_minutes ASC, id ASC", null).use { c ->
                while (c.moveToNext()) {
                    list.add(
                        RoutineBlock(
                            id = c.getLong(c.getColumnIndexOrThrow("id")),
                            title = c.getString(c.getColumnIndexOrThrow("title")) ?: "Routine Block",
                            category = c.getString(c.getColumnIndexOrThrow("category")) ?: "work",
                            startMinutes = c.getInt(c.getColumnIndexOrThrow("start_minutes")),
                            endMinutes = c.getInt(c.getColumnIndexOrThrow("end_minutes")),
                            daysMask = c.getInt(c.getColumnIndexOrThrow("days_mask")),
                            enabled = c.getInt(c.getColumnIndexOrThrow("enabled")) == 1
                        )
                    )
                }
            }
        }
        return list
    }

    private fun queryDoubts(): List<StudyDoubt> {
        val list = mutableListOf<StudyDoubt>()
        runCatching {
            helper.readableDatabase.rawQuery("SELECT * FROM study_doubts ORDER BY resolved ASC, id DESC", null).use { c ->
                while (c.moveToNext()) {
                    list.add(
                        StudyDoubt(
                            id = c.getLong(c.getColumnIndexOrThrow("id")),
                            question = c.getString(c.getColumnIndexOrThrow("question")) ?: "",
                            subject = c.getString(c.getColumnIndexOrThrow("subject")) ?: "Study",
                            sessionId = c.getColumnIndex("session_id").let { idx -> if (idx >= 0 && !c.isNull(idx)) c.getLong(idx) else null },
                            createdEpochDay = c.getLong(c.getColumnIndexOrThrow("created_epoch_day")),
                            resolved = c.getInt(c.getColumnIndexOrThrow("resolved")) == 1
                        )
                    )
                }
            }
        }
        return list
    }

    private fun queryDistractions(): List<DistractionEvent> {
        val list = mutableListOf<DistractionEvent>()
        runCatching {
            helper.readableDatabase.rawQuery("SELECT * FROM distraction_logs ORDER BY timestamp_millis DESC LIMIT 2000", null).use { c ->
                while (c.moveToNext()) {
                    list.add(
                        DistractionEvent(
                            id = c.getLong(c.getColumnIndexOrThrow("id")),
                            timestampMillis = c.getLong(c.getColumnIndexOrThrow("timestamp_millis")),
                            dateEpochDay = c.getLong(c.getColumnIndexOrThrow("date_epoch_day")),
                            hour = c.getInt(c.getColumnIndexOrThrow("hour")),
                            trigger = c.getString(c.getColumnIndexOrThrow("trigger_label")) ?: "Phone / Social",
                            sessionTitle = c.getString(c.getColumnIndexOrThrow("session_title")) ?: "Focus"
                        )
                    )
                }
            }
        }
        return list
    }

    private fun queryFreezeDays(): Set<Long> {
        val out = HashSet<Long>()
        runCatching {
            helper.readableDatabase.rawQuery("SELECT epoch_day FROM streak_freezes", null).use { c ->
                while (c.moveToNext()) {
                    out.add(c.getLong(0))
                }
            }
        }
        return out
    }

    private fun queryBuddies(): List<StudyBuddy> {
        val list = mutableListOf<StudyBuddy>()
        runCatching {
            helper.readableDatabase.rawQuery("SELECT * FROM study_buddies ORDER BY streak_days DESC, week_minutes DESC, updated_millis DESC LIMIT 25", null).use { c ->
                while (c.moveToNext()) {
                    val csv = c.getString(c.getColumnIndexOrThrow("d7_csv")) ?: ""
                    val parsed = csv.split(",").mapNotNull { it.trim().toIntOrNull()?.coerceIn(0, 1440) }
                    val d7 = (0 until 7).map { i -> parsed.getOrElse(i) { 0 } }
                    list.add(
                        StudyBuddy(
                            id = c.getString(c.getColumnIndexOrThrow("id")) ?: "bd_unknown",
                            name = c.getString(c.getColumnIndexOrThrow("name")) ?: "Study Buddy",
                            streakDays = c.getInt(c.getColumnIndexOrThrow("streak_days")),
                            bestStreak = c.getInt(c.getColumnIndexOrThrow("best_streak")),
                            crest = c.getString(c.getColumnIndexOrThrow("crest")) ?: "Spark Starter",
                            todayMinutes = c.getInt(c.getColumnIndexOrThrow("today_minutes")),
                            weekMinutes = c.getInt(c.getColumnIndexOrThrow("week_minutes")),
                            last7Minutes = d7,
                            purityPct = c.getInt(c.getColumnIndexOrThrow("purity_pct")),
                            subject = c.getString(c.getColumnIndexOrThrow("subject")) ?: "",
                            updatedMillis = c.getLong(c.getColumnIndexOrThrow("updated_millis"))
                        )
                    )
                }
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
                        totalLectures = pc.getColumnIndex("total_lectures").let { idx -> if (idx >= 0 && !pc.isNull(idx)) pc.getInt(idx) else 0 },
                        completedLectures = pc.getColumnIndex("completed_lectures").let { idx -> if (idx >= 0 && !pc.isNull(idx)) pc.getInt(idx) else 0 },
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
                put("totalLectures", pl.totalLectures)
                put("completedLectures", pl.completedLectures)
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
                put("note", s.sessionNote)
                put("distractions", s.distractionCount)
                put("distractionTags", s.distractionTags)
            })
        }
        root.put("sessions", sessArr)

        val rbArr = JSONArray()
        _routineBlocks.value.forEach { rb ->
            rbArr.put(JSONObject().apply {
                put("id", rb.id)
                put("title", rb.title)
                put("category", rb.category)
                put("startMins", rb.startMinutes)
                put("endMins", rb.endMinutes)
                put("daysMask", rb.daysMask)
                put("enabled", rb.enabled)
            })
        }
        root.put("routineBlocks", rbArr)

        val dbtArr = JSONArray()
        _doubts.value.forEach { d ->
            dbtArr.put(JSONObject().apply {
                put("id", d.id)
                put("question", d.question)
                put("subject", d.subject)
                if (d.sessionId != null) put("sessionId", d.sessionId)
                put("dayKey", d.createdDate.toString())
                put("resolved", d.resolved)
            })
        }
        root.put("doubts", dbtArr)

        val distArr = JSONArray()
        _distractions.value.forEach { x ->
            distArr.put(JSONObject().apply {
                put("id", x.id)
                put("ts", x.timestampMillis)
                put("dayKey", LocalDate.ofEpochDay(x.dateEpochDay).toString())
                put("hour", x.hour)
                put("trigger", x.trigger)
                put("sessionTitle", x.sessionTitle)
            })
        }
        root.put("distractions", distArr)

        val freezeArr = JSONArray()
        _freezeDays.value.sorted().forEach { ep ->
            freezeArr.put(LocalDate.ofEpochDay(ep).toString())
        }
        root.put("freezeDays", freezeArr)

        val buddiesArr = JSONArray()
        _buddies.value.forEach { b ->
            val d7Arr = JSONArray().apply { b.last7Minutes.forEach { put(it) } }
            buddiesArr.put(JSONObject().apply {
                put("id", b.id)
                put("name", b.name)
                put("streakDays", b.streakDays)
                put("bestStreak", b.bestStreak)
                put("crest", b.crest)
                put("todayMins", b.todayMinutes)
                put("weekMins", b.weekMinutes)
                put("d7", d7Arr)
                put("purityPct", b.purityPct)
                put("subject", b.subject)
                put("updatedMs", b.updatedMillis)
            })
        }
        root.put("buddies", buddiesArr)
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
                db.delete("study_buddies", null, null)
                db.delete("streak_freezes", null, null)
                db.delete("distraction_logs", null, null)
                db.delete("study_doubts", null, null)
                db.delete("routine_blocks", null, null)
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
                    put("is_active", if (pl.optBoolean("active", false) && (!merge || existingPlanTitles.isEmpty())) 1 else 0)
                    put("keep_sundays_free", if (pl.optBoolean("keepSundaysFree", false)) 1 else 0)
                    put("total_lectures", pl.optInt("totalLectures", 0).coerceIn(0, 5000))
                    put("completed_lectures", pl.optInt("completedLectures", 0).coerceIn(0, 5000))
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

                    val resArr = m.optJSONArray("resources") ?: JSONArray()
                    for (ri in 0 until minOf(resArr.length(), 40)) {
                        val r = resArr.optJSONObject(ri) ?: continue
                        val rUrl = r.optString("url", "").take(400).trim()
                        if (rUrl.isEmpty()) continue
                        db.insert("plan_resources", null, ContentValues().apply {
                            put("month_id", mId)
                            put("title", r.optString("title", rUrl).take(160))
                            put("url", rUrl)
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
                    put("session_note", s.optString("note", "").take(600))
                    put("distraction_count", s.optInt("distractions", 0).coerceAtLeast(0))
                    put("distraction_tags", s.optString("distractionTags", "").take(200))
                }
                if (db.insert("study_sessions", null, scv) > 0) {
                    existingSessionStarts.add(startMs)
                    sessionsAdded++
                }
            }

            val rbArr = root.optJSONArray("routineBlocks") ?: JSONArray()
            if (rbArr.length() > 0) {
                val existRb = queryRoutineBlocks().map { "${it.title.lowercase(Locale.US)}|${it.startMinutes}|${it.endMinutes}" }.toMutableSet()
                for (ri in 0 until minOf(rbArr.length(), 60)) {
                    val rb = rbArr.optJSONObject(ri) ?: continue
                    val rTitle = rb.optString("title", "").take(80).trim()
                    if (rTitle.isEmpty()) continue
                    val stM = ((rb.optInt("startMins", 0) % 1440) + 1440) % 1440
                    val enM = ((rb.optInt("endMins", 60) % 1440) + 1440) % 1440
                    val key = "${rTitle.lowercase(Locale.US)}|$stM|$enM"
                    if (merge && key in existRb) continue
                    db.insert("routine_blocks", null, ContentValues().apply {
                        put("title", rTitle)
                        put("category", rb.optString("category", "work").take(24))
                        put("start_minutes", stM)
                        put("end_minutes", enM)
                        put("days_mask", (rb.optInt("daysMask", 127) and 127).let { if (it == 0) 127 else it })
                        put("enabled", if (rb.optBoolean("enabled", true)) 1 else 0)
                    })
                    existRb.add(key)
                }
            }

            val dbtArr = root.optJSONArray("doubts") ?: JSONArray()
            if (dbtArr.length() > 0) {
                val existDq = queryDoubts().map { it.question.lowercase(Locale.US) }.toMutableSet()
                for (di in 0 until minOf(dbtArr.length(), 2000)) {
                    val d = dbtArr.optJSONObject(di) ?: continue
                    val q = d.optString("question", "").take(400).trim()
                    if (q.isEmpty() || (merge && q.lowercase(Locale.US) in existDq)) continue
                    val dDay = runCatching { LocalDate.parse(d.optString("dayKey")).toEpochDay() }
                        .getOrDefault(LocalDate.now().toEpochDay())
                    db.insert("study_doubts", null, ContentValues().apply {
                        put("question", q)
                        put("subject", d.optString("subject", "Study").take(80))
                        putNull("session_id")
                        put("created_epoch_day", dDay)
                        put("resolved", if (d.optBoolean("resolved", false)) 1 else 0)
                    })
                    existDq.add(q.lowercase(Locale.US))
                }
            }

            val distArr = root.optJSONArray("distractions") ?: JSONArray()
            if (distArr.length() > 0) {
                val existTs = queryDistractions().map { it.timestampMillis }.toMutableSet()
                for (xi in 0 until minOf(distArr.length(), 5000)) {
                    val x = distArr.optJSONObject(xi) ?: continue
                    val ts = x.optLong("ts", 0L)
                    if (ts <= 0L || (merge && ts in existTs)) continue
                    val xDay = runCatching { LocalDate.parse(x.optString("dayKey")).toEpochDay() }
                        .getOrDefault(LocalDate.now().toEpochDay())
                    db.insert("distraction_logs", null, ContentValues().apply {
                        put("timestamp_millis", ts)
                        put("date_epoch_day", xDay)
                        put("hour", x.optInt("hour", 12).coerceIn(0, 23))
                        put("trigger_label", x.optString("trigger", "Phone / Social").take(60))
                        put("session_title", x.optString("sessionTitle", "Focus").take(140))
                    })
                    existTs.add(ts)
                }
            }

            val freezeArr = root.optJSONArray("freezeDays") ?: JSONArray()
            for (fi in 0 until minOf(freezeArr.length(), 400)) {
                val rawDay = freezeArr.optString(fi, "").trim()
                val ep = runCatching { LocalDate.parse(rawDay).toEpochDay() }.getOrNull() ?: continue
                db.insertWithOnConflict(
                    "streak_freezes",
                    null,
                    ContentValues().apply { put("epoch_day", ep) },
                    SQLiteDatabase.CONFLICT_IGNORE
                )
            }

            val buddiesArr = root.optJSONArray("buddies") ?: JSONArray()
            for (bi in 0 until minOf(buddiesArr.length(), 25)) {
                val b = buddiesArr.optJSONObject(bi) ?: continue
                val bName = b.optString("name", "").trim().take(28)
                if (bName.isEmpty()) continue
                val bId = b.optString("id", "").trim().takeIf { Regex("^[A-Za-z0-9_-]{4,28}$").matches(it) } ?: "bd_imp_$bi"
                val d7Json = b.optJSONArray("d7")
                val d7Csv = (0 until 7).joinToString(",") { i -> (d7Json?.optInt(i, 0) ?: 0).coerceIn(0, 1440).toString() }
                db.insertWithOnConflict(
                    "study_buddies",
                    null,
                    ContentValues().apply {
                        put("id", bId)
                        put("name", bName)
                        put("streak_days", b.optInt("streakDays", 0).coerceIn(0, 9999))
                        put("best_streak", b.optInt("bestStreak", 0).coerceIn(0, 9999))
                        put("crest", b.optString("crest", "Spark Starter").take(36))
                        put("today_minutes", b.optInt("todayMins", 0).coerceIn(0, 1440))
                        put("week_minutes", b.optInt("weekMins", 0).coerceIn(0, 10080))
                        put("d7_csv", d7Csv)
                        put("purity_pct", b.optInt("purityPct", 100).coerceIn(0, 100))
                        put("subject", b.optString("subject", "").take(32))
                        put("updated_millis", b.optLong("updatedMs", System.currentTimeMillis()))
                    },
                    SQLiteDatabase.CONFLICT_REPLACE
                )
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
