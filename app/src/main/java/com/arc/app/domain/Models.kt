package com.arc.app.domain

import java.time.LocalDate
import java.time.YearMonth

enum class MainTab(val label: String) {
    TODAY("Today"),
    PLANS("Plans"),
    FOCUS("Focus"),
    STATS("Progress")
}

enum class TaskFilter(val label: String) {
    TODAY("Today"),
    UPCOMING("Upcoming"),
    ALL("All Open"),
    PLAN("Course Tasks"),
    PERSONAL("Personal"),
    DONE("Completed")
}

enum class TaskStatus { PENDING, DONE }

enum class RecurrenceRule(val label: String) {
    NONE("Never"),
    DAILY("Daily"),
    WEEKLY("Weekly"),
    WEEKDAYS("Weekdays")
}

enum class ThemePreference(
    val title: String,
    val kind: String,
    val swBg: Long,
    val swAcc: Long,
    val requiredStreakDays: Int = 0,
    val isColorBlindSafe: Boolean = false
) {
    LIVING_SKY("Live Theme", "Weather · Season · Sky", 0xFF38BDF8, 0xFFF59E0B),
    LIGHT("Warm Paper", "Light", 0xFFFBF7F0, 0xFFC2562F),
    SYSTEM("Warm Paper Auto", "Follows system", 0xFFFBF7F0, 0xFF2A2420),
    DARK("Espresso Ink", "Dark", 0xFF2A2420, 0xFFE0A04A),
    SAGE_LIGHT("Sage Linen", "Light", 0xFFF3F1E7, 0xFF2F6B4F),
    SKY_FROST("Sky Frost", "Light", 0xFFF2F6FA, 0xFF2F5BD3),
    BLOSSOM_CREAM("Sakura Cream", "Light", 0xFFFBF2F2, 0xFF8E3B6B),
    MIDNIGHT_INDIGO("Midnight Indigo", "Dark", 0xFF1C2033, 0xFF8E9BFF),
    AMOLED_OBSIDIAN("Obsidian Gold", "AMOLED", 0xFF000000, 0xFFD9B66B),
    CYBER_NEON("Cyber Neon", "Neon", 0xFF05070C, 0xFF18E6F2),
    SYNTHWAVE_NEON("Synthwave Pulse", "Neon", 0xFF170B26, 0xFFFF3DBB),
    CHRISTMAS_NOEL("Winter Noel", "Christmas ❄", 0xFF0E1B18, 0xFFD94646),
    SPRING_BLOSSOM("Spring Blossom", "Petals 🌸", 0xFFFFF5F9, 0xFFDB2777),
    MONSOON_RAIN("Monsoon Rain", "Rain 🌧", 0xFF0D171E, 0xFF38BDF8),
    AUTUMN_STUDY("Autumn Study", "Leaves 🍂", 0xFF1A110D, 0xFFEA580C),
    OKABE_DAYLIGHT("Okabe Daylight", "Color-Blind Light ♿", 0xFFFAF9F5, 0xFF0072B2, 0, true),
    OKABE_MIDNIGHT("Okabe Midnight", "Color-Blind Dark ♿", 0xFF0B101B, 0xFF56B4E9, 0, true),
    CRIMSON_EMBER("Crimson Ember", "5m Streak", 0xFF16090D, 0xFFF43F5E, 150),
    SOLSTICE_GOLD("Solstice Gold", "6m Streak", 0xFF12100B, 0xFFEAB308, 180),
    AURORA_PRISM("Aurora Prism", "9m Streak", 0xFF0B0F1A, 0xFF2DD4BF, 270),
    ETERNAL_DIAMOND("Eternal Diamond", "1y Streak", 0xFF080E1E, 0xFF38BDF8, 365)
}

enum class AppIconOption(
    val title: String,
    val subtitle: String,
    val requiredStreakDays: Int,
    val aliasClassName: String,
    val pairedTheme: ThemePreference? = null
) {
    OLED_DEFAULT("Obsidian OLED", "Default icon", 0, "MainActivityDefault", null),
    LIVING_SKY("Living Sky", "90d streak", 90, "MainActivitySky", ThemePreference.LIVING_SKY),
    CRIMSON_EMBER("Crimson Ember", "150d · +Theme", 150, "MainActivityCrimson", ThemePreference.CRIMSON_EMBER),
    SOLSTICE_GOLD("Solstice Gold", "180d · +Theme", 180, "MainActivitySolstice", ThemePreference.SOLSTICE_GOLD),
    AURORA_PRISM("Aurora Prism", "270d · +Theme", 270, "MainActivityAurora", ThemePreference.AURORA_PRISM),
    ETERNAL_DIAMOND("Eternal Diamond", "365d · +Theme", 365, "MainActivityEternal", ThemePreference.ETERNAL_DIAMOND)
}

data class UserSettings(
    val theme: ThemePreference = ThemePreference.LIVING_SKY,
    val appIcon: AppIconOption = AppIconOption.OLED_DEFAULT,
    val combineTopicAndAssignment: Boolean = true,
    val morningReminderEnabled: Boolean = true,
    val morningHour: Int = 8,
    val morningMinute: Int = 0,
    val eveningNudgeEnabled: Boolean = true,
    val eveningHour: Int = 21,
    val eveningMinute: Int = 0,
    val ringUpForDailyDigests: Boolean = false,
    val defaultRingtoneUri: String = "",
    val defaultRingtoneTitle: String = "System Alarm",
    val dailyStudyGoalMinutes: Int = 180,
    val focusSilenceNotifications: Boolean = true,
    val focusVibrateOnFlip: Boolean = true,
    val focusCapVolume: Boolean = true,
    val focusVolumeCapPercent: Int = 35,
    val focusIntervalMinutes: Int = 0,
    val secureScreenRecents: Boolean = false,
    val privateLockScreenNotifications: Boolean = true,
    val aiEndpointUrl: String = "https://api.openai.com/v1/chat/completions",
    val aiModelName: String = "gpt-4o-mini",
    val hasEncryptedApiKey: Boolean = false,
    val seenUpdateIds: Set<String> = setOf("2.8", "2.7"),
    val liveCityName: String = "",
    val liveCityLat: Double = Double.NaN,
    val liveCityLon: Double = Double.NaN,
    val liveCityPromptDismissed: Boolean = false,
    val liveWeatherCode: Int = -1,
    val liveTempC: Float = Float.NaN,
    val liveWeatherUpdatedMillis: Long = 0L,
    val lastMorningRitualEpochDay: Long = 0L,
    val autoStreakFreezeEnabled: Boolean = true,
    val smartHabitNudgeEnabled: Boolean = true,
    val lastSmartNudgeEpochDay: Long = 0L,
    val onboardingCompleted: Boolean = false,
    val fontScalePercent: Int = 100,
    val reduceMotion: Boolean = false,
    val buddyId: String = "",
    val buddyNickname: String = "",
    val buddyShareSubject: Boolean = true
) {
    override fun toString(): String =
        "UserSettings(theme=$theme, dailyGoal=$dailyStudyGoalMinutes, hasKey=$hasEncryptedApiKey)"
}

data class ArcTask(
    val id: Long = 0,
    val title: String,
    val subject: String = "Personal",
    val planId: Long? = null,
    val planName: String? = null,
    val kindLabel: String? = null,
    val notes: String = "",
    val dueEpochDay: Long = LocalDate.now().toEpochDay(),
    val timeLabel: String = "",
    val status: TaskStatus = TaskStatus.PENDING,
    val plannedMinutes: Int = 0,
    val focusedMinutes: Int = 0,
    val recurrence: RecurrenceRule = RecurrenceRule.NONE,
    val alarmEnabled: Boolean = false,
    val alarmHour: Int? = null,
    val alarmMinute: Int? = null,
    val ringtoneUri: String? = null,
    val ringtoneTitle: String? = null,
    val planOriginText: String = ""
) {
    val dueDate: LocalDate get() = LocalDate.ofEpochDay(dueEpochDay)
    val isDone: Boolean get() = status == TaskStatus.DONE
}

data class PlanGoal(val id: Long = 0, val monthId: Long = 0, val title: String, val done: Boolean = false)
data class PlanCheck(val id: Long = 0, val monthId: Long = 0, val question: String, val done: Boolean = false)
data class PlanResource(val id: Long = 0, val monthId: Long = 0, val title: String, val url: String)
data class PlanDay(val id: Long = 0, val weekId: Long = 0, val dayIndex: Int, val topic: String, val practice: String = "", val done: Boolean = false)
data class PlanWeek(val id: Long = 0, val monthId: Long = 0, val weekNumber: Int, val title: String, val days: List<PlanDay> = emptyList())
data class PlanMonth(
    val id: Long = 0,
    val planId: Long = 0,
    val monthNumber: Int,
    val title: String,
    val objective: String = "",
    val weeks: List<PlanWeek> = emptyList(),
    val goals: List<PlanGoal> = emptyList(),
    val checks: List<PlanCheck> = emptyList(),
    val resources: List<PlanResource> = emptyList()
) {
    val totalDays: Int get() = weeks.sumOf { it.days.size }
    val doneDays: Int get() = weeks.sumOf { w -> w.days.count { it.done } }
    val pct: Int get() = if (totalDays == 0) 0 else (doneDays * 100 / totalDays)
}

data class LectureForecast(
    val total: Int,
    val done: Int,
    val pct: Int,
    val remaining: Int,
    val statusKind: String, // "done" | "ahead" | "behind" | "neutral"
    val headline: String,
    val subline: String
)

data class RoadmapPlan(
    val id: Long = 0,
    val title: String,
    val sourceLabel: String = "Typed in",
    val startEpochDay: Long = LocalDate.now().toEpochDay(),
    val targetEndEpochDay: Long? = null,
    val isActive: Boolean = false,
    val keepSundaysFree: Boolean = true,
    val totalLectures: Int = 0,
    val completedLectures: Int = 0,
    val months: List<PlanMonth> = emptyList()
) {
    val startDate: LocalDate get() = LocalDate.ofEpochDay(startEpochDay)
    val targetEndDate: LocalDate? get() = targetEndEpochDay?.let { LocalDate.ofEpochDay(it) }
    val totalDays: Int get() = months.sumOf { it.totalDays }
    val doneDays: Int get() = months.sumOf { it.doneDays }
    val progressPct: Int get() = if (totalDays == 0) 0 else (doneDays * 100 / totalDays)

    fun computeLectureForecast(todayEpoch: Long = LocalDate.now().toEpochDay()): LectureForecast? {
        if (totalLectures <= 0) return null
        val safeDone = completedLectures.coerceIn(0, totalLectures)
        val pct = (safeDone * 100) / totalLectures
        val rem = (totalLectures - safeDone).coerceAtLeast(0)
        val fmt = java.time.format.DateTimeFormatter.ofPattern("MMM d", java.util.Locale.US)
        if (rem == 0) {
            return LectureForecast(
                total = totalLectures,
                done = safeDone,
                pct = 100,
                remaining = 0,
                statusKind = "done",
                headline = "✓ All $totalLectures lectures completed!",
                subline = targetEndDate?.let { "Finished ahead of ${it.format(fmt)} access expiry" } ?: "Course 100% complete"
            )
        }
        val daysElapsed = ((todayEpoch - startEpochDay) + 1L).coerceAtLeast(1L).toFloat()
        val pace = if (safeDone > 0) safeDone.toFloat() / daysElapsed else 0f
        val estDaysNeeded = if (pace > 0f) kotlin.math.ceil(rem.toDouble() / pace.toDouble()).toLong() else null
        val estFinish = estDaysNeeded?.let { LocalDate.ofEpochDay(todayEpoch + it) }

        val targetEp = targetEndEpochDay
        if (targetEp != null) {
            val daysLeft = (targetEp - todayEpoch).toInt()
            val expLabel = LocalDate.ofEpochDay(targetEp).format(fmt)
            if (daysLeft < 0) {
                return LectureForecast(
                    total = totalLectures, done = safeDone, pct = pct, remaining = rem,
                    statusKind = "behind",
                    headline = "⚠ Access expired ${-daysLeft}d ago · $rem lecture${if (rem == 1) "" else "s"} left",
                    subline = "Extend deadline if you renewed course access"
                )
            }
            if (daysLeft == 0) {
                return LectureForecast(
                    total = totalLectures, done = safeDone, pct = pct, remaining = rem,
                    statusKind = "behind",
                    headline = "⚡ Access expires today · $rem lecture${if (rem == 1) "" else "s"} left",
                    subline = "Prioritize key remaining lectures today"
                )
            }
            val reqPerDay = String.format(java.util.Locale.US, "%.1f", rem.toFloat() / daysLeft.toFloat())
            if (pace > 0f && estDaysNeeded != null && estFinish != null) {
                val margin = daysLeft - estDaysNeeded.toInt()
                val paceLbl = String.format(java.util.Locale.US, "%.1f", pace)
                return if (margin >= 0) {
                    LectureForecast(
                        total = totalLectures, done = safeDone, pct = pct, remaining = rem,
                        statusKind = "ahead",
                        headline = "At this pace ($paceLbl/day) you'll finish on ${estFinish.format(fmt)} — ${if (margin == 0) "right on expiry day!" else "${margin}d before access expires!"}",
                        subline = "$rem left · $reqPerDay/day needed before $expLabel"
                    )
                } else {
                    LectureForecast(
                        total = totalLectures, done = safeDone, pct = pct, remaining = rem,
                        statusKind = "behind",
                        headline = "At $paceLbl/day you'd finish ${estFinish.format(fmt)} (${-margin}d after expiry)",
                        subline = "Step up to $reqPerDay lectures/day to beat $expLabel expiry"
                    )
                }
            }
            return LectureForecast(
                total = totalLectures, done = safeDone, pct = pct, remaining = rem,
                statusKind = if (rem.toFloat() / daysLeft.toFloat() > 3f) "behind" else "neutral",
                headline = "Do $reqPerDay lectures/day to finish all $totalLectures before $expLabel (${daysLeft}d left)",
                subline = "Tick +1 lecture as you watch for a live finish-date forecast"
            )
        }

        if (pace > 0f && estFinish != null) {
            val paceLbl = String.format(java.util.Locale.US, "%.1f", pace)
            return LectureForecast(
                total = totalLectures, done = safeDone, pct = pct, remaining = rem,
                statusKind = "ahead",
                headline = "At $paceLbl lectures/day, estimated finish: ${estFinish.format(fmt)}",
                subline = "Pin your course expiry date below to track days-ahead buffer"
            )
        }
        return LectureForecast(
            total = totalLectures, done = safeDone, pct = pct, remaining = rem,
            statusKind = "neutral",
            headline = "$rem of $totalLectures lectures left · Tick +1 as you progress",
            subline = "Pin an access expiry date below for a live completion forecast"
        )
    }
}

data class StudySession(
    val id: Long = 0,
    val taskId: Long? = null,
    val title: String,
    val subject: String = "Focus",
    val dateEpochDay: Long = LocalDate.now().toEpochDay(),
    val startMillis: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 0,
    val pickupCount: Int = 0,
    val longestStretchSeconds: Int = 0,
    val sessionNote: String = "",
    val distractionCount: Int = 0,
    val distractionTags: String = ""
) {
    val durationMinutes: Int get() = (durationSeconds / 60).coerceAtLeast(if (durationSeconds > 0) 1 else 0)
    val effectiveLongestStretchSeconds: Int get() = if (longestStretchSeconds > 0) longestStretchSeconds else durationSeconds
    val date: LocalDate get() = LocalDate.ofEpochDay(dateEpochDay)
}

data class RoutineBlock(
    val id: Long = 0,
    val title: String,
    val category: String = "work", // "sleep" | "meal" | "work" | "break"
    val startMinutes: Int,         // 0..1439
    val endMinutes: Int,           // 0..1439 (supports overnight wrap when startMinutes > endMinutes)
    val daysMask: Int = 127,       // bit 0=Mon .. bit 6=Sun (127=Every day, 31=Mon-Fri, 96=Sat-Sun)
    val enabled: Boolean = true
) {
    val emoji: String get() = when (category) {
        "sleep" -> "😴"
        "meal" -> "🍽️"
        "break" -> "🌿"
        else -> "🎬"
    }

    fun formatTimeRange12h(): String = "${fmtMins12h(startMinutes)} – ${fmtMins12h(endMinutes)}"

    fun formatDaysLabel(): String = when (daysMask and 127) {
        127 -> "Every day"
        31 -> "Mon–Fri"
        63 -> "Mon–Sat"
        96 -> "Weekends"
        else -> {
            val names = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            names.filterIndexed { i, _ -> (daysMask and (1 shl i)) != 0 }.joinToString(", ")
        }
    }

    companion object {
        fun fmtMins12h(mins: Int): String {
            val m = ((mins % 1440) + 1440) % 1440
            val h24 = m / 60
            val mn = m % 60
            val ap = if (h24 >= 12) "PM" else "AM"
            val h12 = if (h24 % 12 == 0) 12 else (h24 % 12)
            return String.format(java.util.Locale.US, "%d:%02d %s", h12, mn, ap)
        }

        fun fmtMins24h(mins: Int): String {
            val m = ((mins % 1440) + 1440) % 1440
            return String.format(java.util.Locale.US, "%02d:%02d", m / 60, m % 60)
        }

        fun creatorStudentPreset(): List<RoutineBlock> = listOf(
            RoutineBlock(title = "Sleep", category = "sleep", startMinutes = 240, endMinutes = 600, daysMask = 127, enabled = true),
            RoutineBlock(title = "Breakfast", category = "meal", startMinutes = 600, endMinutes = 630, daysMask = 127, enabled = true),
            RoutineBlock(title = "Lunch & Power Nap", category = "meal", startMinutes = 780, endMinutes = 900, daysMask = 127, enabled = true),
            RoutineBlock(title = "Dinner", category = "meal", startMinutes = 1200, endMinutes = 1320, daysMask = 127, enabled = true),
            RoutineBlock(title = "Night Writing", category = "work", startMinutes = 1410, endMinutes = 120, daysMask = 127, enabled = true),
            RoutineBlock(title = "YouTube Recording / Editing", category = "work", startMinutes = 120, endMinutes = 240, daysMask = 127, enabled = true)
        )
    }
}

data class FreeStudyWindow(val startMinutes: Int, val endMinutes: Int) {
    val durationMinutes: Int get() = (endMinutes - startMinutes).coerceAtLeast(0)
    fun format12h(): String = "${RoutineBlock.fmtMins12h(startMinutes)}–${RoutineBlock.fmtMins12h(endMinutes)}"
}

data class AutoSchedulePlacement(
    val task: ArcTask,
    val dueEpochDay: Long,
    val startMinutes: Int,
    val durationMinutes: Int
) {
    val time24: String get() = RoutineBlock.fmtMins24h(startMinutes)
    val time12: String get() = RoutineBlock.fmtMins12h(startMinutes)
}

data class AutoScheduleResult(
    val placements: List<AutoSchedulePlacement>,
    val todayWindows: List<FreeStudyWindow>,
    val todayFreeMinutes: Int,
    val unplacedCount: Int
)

data class StudyDoubt(
    val id: Long = 0,
    val question: String,
    val subject: String = "Study",
    val sessionId: Long? = null,
    val createdEpochDay: Long = LocalDate.now().toEpochDay(),
    val resolved: Boolean = false
) {
    val createdDate: LocalDate get() = LocalDate.ofEpochDay(createdEpochDay)
}

data class DistractionEvent(
    val id: Long = 0,
    val timestampMillis: Long = System.currentTimeMillis(),
    val dateEpochDay: Long = LocalDate.now().toEpochDay(),
    val hour: Int = 12,
    val trigger: String = "Phone / Social",
    val sessionTitle: String = "Focus"
)

data class StreakShieldStatus(
    val realActiveDays: Int,
    val availableShields: Int,
    val maxHeld: Int = 3,
    val usedFreezeEpochDays: List<Long> = emptyList(),
    val daysIntoNext: Int = 0,
    val daysToNext: Int = 7,
    val repairableEpochDay: Long? = null
)

data class SmartNudgeInfo(
    val learned: Boolean,
    val sampleDays: Int,
    val habitMinuteOfDay: Int,
    val safeNudgeMinuteOfDay: Int,
    val shiftedOutOfQuiet: Boolean,
    val isQuietNow: Boolean,
    val quietBlockCount: Int
) {
    val habit12h: String get() = RoutineBlock.fmtMins12h(habitMinuteOfDay)
    val safeNudge12h: String get() = RoutineBlock.fmtMins12h(safeNudgeMinuteOfDay)
}

data class StudyBuddy(
    val id: String,
    val name: String,
    val streakDays: Int,
    val bestStreak: Int,
    val crest: String = "Spark Starter",
    val todayMinutes: Int = 0,
    val weekMinutes: Int = 0,
    val last7Minutes: List<Int> = List(7) { 0 },
    val purityPct: Int = 100,
    val subject: String = "",
    val updatedMillis: Long = System.currentTimeMillis()
)

data class MonthlyTotal(
    val yearMonth: YearMonth,
    val label: String,
    val fullLabel: String,
    val totalHours: Float
)

sealed interface RawDocumentBlock {
    data class Paragraph(val text: String, val isHeading: Boolean = false) : RawDocumentBlock
    data class TableRow(val cells: List<String>) : RawDocumentBlock
}

data class ParsedDayDraft(val dayNumber: Int, val topic: String, val practice: String = "")
data class ParsedWeekDraft(val weekNumber: Int, val title: String, val days: List<ParsedDayDraft>)
data class ParsedMonthDraft(
    val monthNumber: Int,
    val title: String,
    val objective: String = "",
    val rawSectionText: String = "",
    val weeks: List<ParsedWeekDraft> = emptyList(),
    val goals: List<String> = emptyList(),
    val checks: List<String> = emptyList(),
    val resources: List<Pair<String, String>> = emptyList(),
    val lowConfidence: Boolean = false
)

data class ParsedRoadmapDraft(
    val title: String,
    val sourceLabel: String,
    val confidencePct: Int,
    val months: List<ParsedMonthDraft>
)

data class StreakMilestone(
    val days: Int,
    val label: String,
    val shortLabel: String,
    val badgeName: String,
    val tier: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val trimHex: Long,
    val cardColorsArgb: List<IntArray>,
    val quoteFocus: String,
    val quoteRhythm: String,
    val quoteMastery: String
)

object StreakMilestones {
    val all: List<StreakMilestone> = listOf(
        StreakMilestone(
            7, "1 Full Week", "1 Week", "Spark Keeper", "Bronze Ember",
            0xFFF59E0B, 0xFFB45309, 0xFFFDE68A,
            listOf(
                intArrayOf(0xFFFFE4A3.toInt(), 0xFFF59E0B.toInt(), 0xFF9A3412.toInt(), 0xFF431407.toInt()),
                intArrayOf(0xFFFFF1C2.toInt(), 0xFFEA8A2E.toInt(), 0xFF7C2D12.toInt(), 0xFF2E1005.toInt()),
                intArrayOf(0xFFFDBA74.toInt(), 0xFFC2410C.toInt(), 0xFF581C0C.toInt(), 0xFF1C0A04.toInt())
            ),
            "Seven days of showing up turns intention into momentum.",
            "Consistency beats intensity every morning.",
            "A spark guarded for seven days becomes a flame."
        ),
        StreakMilestone(
            14, "2 Full Weeks", "2 Weeks", "Steady Flame", "Amber Torch",
            0xFFFB923C, 0xFFC2410C, 0xFFFED7AA,
            listOf(
                intArrayOf(0xFFFED7AA.toInt(), 0xFFF97316.toInt(), 0xFF9A3412.toInt(), 0xFF451A03.toInt()),
                intArrayOf(0xFFFEF08A.toInt(), 0xFFEA580C.toInt(), 0xFF7C2D12.toInt(), 0xFF2B0E05.toInt()),
                intArrayOf(0xFFFDBA74.toInt(), 0xFFDC2626.toInt(), 0xFF6B1212.toInt(), 0xFF260707.toInt())
            ),
            "Two weeks in — consistency is starting to feel natural.",
            "Your rhythm is locking in day by day.",
            "Fourteen straight days of keeping your word."
        ),
        StreakMilestone(
            28, "4 Full Weeks", "4 Weeks", "Iron Habit", "Silver Shield",
            0xFF94A3B8, 0xFF334155, 0xFFE2E8F0,
            listOf(
                intArrayOf(0xFFF1F5F9.toInt(), 0xFF94A3B8.toInt(), 0xFF334155.toInt(), 0xFF0F172A.toInt()),
                intArrayOf(0xFFE0F2FE.toInt(), 0xFF64748B.toInt(), 0xFF1E293B.toInt(), 0xFF090E1A.toInt()),
                intArrayOf(0xFFCBD5E1.toInt(), 0xFF475569.toInt(), 0xFF1E1B4B.toInt(), 0xFF090A14.toInt())
            ),
            "Four unbroken weeks. You kept your promise to yourself.",
            "Habits forged in iron do not bend easily.",
            "A full month of showing up without excuses."
        ),
        StreakMilestone(
            60, "2 Months", "2 Months", "Deep Forge", "Cobalt Gem",
            0xFF38BDF8, 0xFF1D4ED8, 0xFFBAE6FD,
            listOf(
                intArrayOf(0xFFBAE6FD.toInt(), 0xFF3B82F6.toInt(), 0xFF1E3A8A.toInt(), 0xFF0B1120.toInt()),
                intArrayOf(0xFFA5F3FC.toInt(), 0xFF0284C7.toInt(), 0xFF1E40AF.toInt(), 0xFF0C1938.toInt()),
                intArrayOf(0xFFC7D2FE.toInt(), 0xFF2563EB.toInt(), 0xFF172554.toInt(), 0xFF070D21.toInt())
            ),
            "Sixty days of focus. What felt hard at first is now who you are.",
            "Deep work compounds silently until it is undeniable.",
            "Two months forged in calm, daily focus."
        ),
        StreakMilestone(
            90, "3 Months", "3 Months", "Quarter Master", "Emerald Crest",
            0xFF34D399, 0xFF047857, 0xFFA7F3D0,
            listOf(
                intArrayOf(0xFFA7F3D0.toInt(), 0xFF10B981.toInt(), 0xFF065F46.toInt(), 0xFF022C22.toInt()),
                intArrayOf(0xFFD9F99D.toInt(), 0xFF059669.toInt(), 0xFF0F766E.toInt(), 0xFF042F2E.toInt()),
                intArrayOf(0xFF6EE7B7.toInt(), 0xFF047857.toInt(), 0xFF064E3B.toInt(), 0xFF021D17.toInt())
            ),
            "A whole season of daily progress. Small hours built something real.",
            "Ninety days turns ambition into craft.",
            "One full quarter — steady as roots."
        ),
        StreakMilestone(
            150, "5 Months", "5 Months", "Blaze Runner", "Crimson Star",
            0xFFFB7185, 0xFFBE123C, 0xFFFECDD3,
            listOf(
                intArrayOf(0xFFFECDD3.toInt(), 0xFFF43F5E.toInt(), 0xFF9F1239.toInt(), 0xFF4C0519.toInt()),
                intArrayOf(0xFFFED7AA.toInt(), 0xFFE11D48.toInt(), 0xFF881337.toInt(), 0xFF360717.toInt()),
                intArrayOf(0xFFFDA4AF.toInt(), 0xFFBE123C.toInt(), 0xFF6B0F2B.toInt(), 0xFF260410.toInt())
            ),
            "Five months unbroken. Few people stay this committed.",
            "Momentum this strong pulls the future toward you.",
            "150 straight days of relentless craft."
        ),
        StreakMilestone(
            180, "Half a Year", "6 Months", "Solstice Crown", "Gold Crown",
            0xFFFACC15, 0xFFA16207, 0xFFFEF08A,
            listOf(
                intArrayOf(0xFFFEF9C3.toInt(), 0xFFEAB308.toInt(), 0xFFA16207.toInt(), 0xFF422006.toInt()),
                intArrayOf(0xFFFDE68A.toInt(), 0xFFD97706.toInt(), 0xFF854D0E.toInt(), 0xFF331B04.toInt()),
                intArrayOf(0xFFFDE047.toInt(), 0xFFCA8A04.toInt(), 0xFF713F12.toInt(), 0xFF261403.toInt())
            ),
            "Half a year of showing up every single day. That is rare.",
            "180 sunrises, zero broken chains.",
            "Crowned by daily discipline, not luck."
        ),
        StreakMilestone(
            270, "9 Months", "9 Months", "Aurora Sentinel", "Violet Prism",
            0xFFC084FC, 0xFF6D28D9, 0xFFE9D5FF,
            listOf(
                intArrayOf(0xFFE9D5FF.toInt(), 0xFFA855F7.toInt(), 0xFF6B21A8.toInt(), 0xFF2E1065.toInt()),
                intArrayOf(0xFFF5D0FE.toInt(), 0xFF9333EA.toInt(), 0xFF581C87.toInt(), 0xFF1E0938.toInt()),
                intArrayOf(0xFFDDD6FE.toInt(), 0xFF7C3AED.toInt(), 0xFF4C1D95.toInt(), 0xFF1B0A3A.toInt())
            ),
            "Nine months strong — your discipline lights the whole path.",
            "Three quarters of a year, completely unbroken.",
            "Rare patience builds extraordinary results."
        ),
        StreakMilestone(
            365, "1 Full Year", "1 Year", "Eternal Sun", "Diamond Halo",
            0xFF38BDF8, 0xFF4F46E5, 0xFFE0F2FE,
            listOf(
                intArrayOf(0xFFE0F2FE.toInt(), 0xFF38BDF8.toInt(), 0xFF6366F1.toInt(), 0xFF1E1B4B.toInt()),
                intArrayOf(0xFFCCFBF1.toInt(), 0xFF0EA5E9.toInt(), 0xFF4338CA.toInt(), 0xFF17153B.toInt()),
                intArrayOf(0xFFBAE6FD.toInt(), 0xFF6366F1.toInt(), 0xFF312E81.toInt(), 0xFF0D0C26.toInt())
            ),
            "365 days without breaking the chain. Mastery in motion.",
            "Every season conquered. A full orbit of focus.",
            "One whole year of becoming who you promised to be."
        )
    )
}
