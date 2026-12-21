package com.arc.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arc.app.domain.ArcTask
import com.arc.app.domain.AutoScheduleResult
import com.arc.app.domain.FreeStudyWindow
import com.arc.app.domain.RecurrenceRule
import com.arc.app.domain.RoadmapPlan
import com.arc.app.domain.RoutineBlock
import com.arc.app.domain.StreakMilestones
import com.arc.app.domain.TaskFilter
import com.arc.app.ui.components.AnimatedSkyBadge
import com.arc.app.ui.components.ArcCard
import com.arc.app.ui.components.HighContrastChip
import com.arc.app.ui.components.LiveFlameIcon
import com.arc.app.ui.components.LivingBadgeMedallion
import com.arc.app.ui.components.NotificationCornerBellButton
import com.arc.app.ui.components.SectionLabel
import com.arc.app.ui.components.WavyProgressBar
import com.arc.app.ui.components.greetingForHour
import com.arc.app.ui.theme.LocalArcPalette
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    currentHour: Int,
    tasks: List<ArcTask>,
    activePlan: RoadmapPlan?,
    streakDays: Int,
    topSubjectSummary: String,
    onToggleTask: (ArcTask) -> Unit,
    onOpenTask: (Long) -> Unit,
    onStartFocusTask: (ArcTask) -> Unit,
    onAddTask: (ArcTask) -> Unit,
    onMoveOverdueToToday: () -> Unit,
    onShiftScheduleOneDay: () -> Unit = {},
    onSpreadOverdueThreeDays: () -> Unit = {},
    onScheduleSpacedRepetition: (ArcTask) -> Unit = {},
    onOpenStreak: () -> Unit,
    autoOpenQuickAdd: Boolean = false,
    onConsumedQuickAdd: () -> Unit = {},
    liveStatusBadge: String? = null,
    onOpenSettings: () -> Unit,
    unreadUpdatesCount: Int = 0,
    isUpdatesOpen: Boolean = false,
    onOpenUpdates: () -> Unit = {},
    dailyGoalMinutes: Int = 180,
    routineBlocks: List<RoutineBlock> = emptyList(),
    dailyFreeWindows: List<FreeStudyWindow> = emptyList(),
    autoSchedulePreview: (includeOverdue: Boolean) -> AutoScheduleResult = {
        AutoScheduleResult(emptyList(), emptyList(), 0, 0)
    },
    openDoubtsCount: Int = 0,
    ritualDoneToday: Boolean = true,
    onDismissRitualToday: () -> Unit = {},
    onCommitMorningRitual: (leftoverMode: String) -> Unit = {},
    onLoadRoutinePreset: () -> Unit = {},
    onAddRoutineBlock: (RoutineBlock) -> Unit = {},
    onToggleRoutineBlock: (Long, Boolean) -> Unit = { _, _ -> },
    onDeleteRoutineBlock: (Long) -> Unit = {},
    onAutoFitFreeSlotsNow: () -> Unit = {},
    onBumpActivePlanLecture: () -> Unit = {},
    onOpenDoubtsInbox: () -> Unit = {},
    availableShields: Int = 0,
    usedShieldsCount: Int = 0,
    autoOpenMorningRitual: Boolean = false,
    onConsumedMorningRitual: () -> Unit = {},
    onClearCompletedTasks: () -> Unit = {},
    onOpenQuickLauncher: () -> Unit = {},
    onOpenFeatureTour: () -> Unit = {}
) {
    val p = LocalArcPalette.current
    val today = LocalDate.now()
    val todayEpoch = today.toEpochDay()
    val todayTasks = tasks.filter { it.dueEpochDay == todayEpoch }
    val doneToday = todayTasks.count { it.isDone }
    val overdue = tasks.filter { it.dueEpochDay < todayEpoch && !it.isDone }
    val nextTask = todayTasks.firstOrNull { !it.isDone }
    val unlockedMile = StreakMilestones.all.lastOrNull { streakDays >= it.days }

    var filter by remember { mutableStateOf(TaskFilter.TODAY) }
    var showQuickAdd by remember { mutableStateOf(false) }
    var showMorningRitual by remember { mutableStateOf(false) }
    var showRoutineEditor by remember { mutableStateOf(false) }

    LaunchedEffect(autoOpenQuickAdd) {
        if (autoOpenQuickAdd) {
            showQuickAdd = true
            onConsumedQuickAdd()
        }
    }

    LaunchedEffect(autoOpenMorningRitual) {
        if (autoOpenMorningRitual) {
            showMorningRitual = true
            onConsumedMorningRitual()
        }
    }

    val filteredTasks = when (filter) {
        TaskFilter.ALL -> tasks.filter { !it.isDone }
        TaskFilter.TODAY -> todayTasks
        TaskFilter.UPCOMING -> tasks.filter { it.dueEpochDay > todayEpoch && !it.isDone }
        TaskFilter.PLAN -> tasks.filter { it.planId != null && !it.isDone }
        TaskFilter.PERSONAL -> tasks.filter { it.planId == null && !it.isDone }
        TaskFilter.DONE -> tasks.filter { it.isDone }
    }

    Box(Modifier.fillMaxSize().background(p.screenBg)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 96.dp)
        ) {
            // Dynamic sun/moon header
            item {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        AnimatedSkyBadge(hour = currentHour)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = greetingForHour(currentHour),
                                color = p.ink,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = today.format(DateTimeFormatter.ofPattern("EEEE, MMMM d")),
                                color = p.mute,
                                fontSize = 13.sp
                            )
                            if (!liveStatusBadge.isNullOrBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable(onClick = onOpenSettings),
                                    color = p.accSoft,
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = liveStatusBadge,
                                        color = p.acc,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenQuickLauncher),
                            color = p.card,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, p.line)
                        ) {
                            Text(
                                "⚡",
                                fontSize = 15.sp,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                            )
                        }
                        NotificationCornerBellButton(
                            unreadCount = unreadUpdatesCount,
                            isOpen = isUpdatesOpen,
                            onClick = onOpenUpdates
                        )
                        IconButton(onClick = onOpenSettings) {
                            Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = p.mute)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // Progress & Live Flame Streak card
            item {
                ArcCard {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "$doneToday of ${todayTasks.size} done today",
                            color = p.ink,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Surface(
                            modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable(onClick = onOpenStreak),
                            color = p.accSoft,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Row(
                                Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                LiveFlameIcon(17.dp)
                                val shieldTag = if (availableShields > 0 || usedShieldsCount > 0) " · 🛡️ $availableShields" else ""
                                Text("$streakDays-day streak$shieldTag", color = p.acc, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    val ratio = if (todayTasks.isEmpty()) 0f else doneToday.toFloat() / todayTasks.size
                    WavyProgressBar(progress = ratio, color = p.ok)
                    if (activePlan != null) {
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = p.line)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val planTasks = tasks.filter { it.planId == activePlan.id }
                            val livePct = if (planTasks.isNotEmpty()) (planTasks.count { it.isDone } * 100 / planTasks.size) else activePlan.progressPct
                            Text(
                                "Plan in use: ${activePlan.title} · $livePct%",
                                color = p.ink,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = if (overdue.isNotEmpty()) p.warnSoft else p.okSoft,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    if (overdue.isNotEmpty()) "${overdue.size} overdue" else "On track",
                                    color = if (overdue.isNotEmpty()) p.warn else p.ok,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        val lec = activePlan.computeLectureForecast(todayEpoch)
                        if (lec != null) {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                color = p.bg,
                                shape = RoundedCornerShape(11.dp),
                                border = BorderStroke(1.dp, p.line),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "🎓 Lecture ${lec.done} of ${lec.total} (${lec.pct}%)",
                                            color = p.ink,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (lec.remaining > 0) {
                                            Surface(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .clickable(onClick = onBumpActivePlanLecture),
                                                color = p.accSoft,
                                                shape = RoundedCornerShape(999.dp)
                                            ) {
                                                Text(
                                                    "+1 Lec",
                                                    color = p.acc,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(3.dp))
                                    val lCol = if (lec.statusKind == "behind") p.warn else p.ok
                                    Text(lec.headline, color = lCol, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        } else {
                            val targetEpoch = activePlan.targetEndEpochDay
                            if (targetEpoch != null) {
                                val rawDiff = (targetEpoch - todayEpoch).toInt()
                                val remBlocks = tasks.count { it.planId == activePlan.id && !it.isDone }
                                val targetFmt = LocalDate.ofEpochDay(targetEpoch).format(DateTimeFormatter.ofPattern("MMM d"))
                                val warnTone = remBlocks > 0 && (rawDiff <= 0 || (remBlocks.toFloat() / rawDiff.toFloat()) > 2.2f)
                                val leftLabel = when {
                                    remBlocks == 0 -> "Deadline $targetFmt"
                                    rawDiff < 0 -> "Deadline passed (${-rawDiff}d ago)"
                                    rawDiff == 0 -> "Deadline Today"
                                    else -> "Deadline $targetFmt (${rawDiff}d left)"
                                }
                                val rightLabel = when {
                                    remBlocks == 0 -> "✓ Finished ahead!"
                                    rawDiff < 0 -> "⚠ $remBlocks block${if (remBlocks == 1) "" else "s"} left"
                                    rawDiff == 0 -> "⚡ $remBlocks due today"
                                    else -> {
                                        val perDay = String.format(java.util.Locale.US, "%.1f", remBlocks.toFloat() / rawDiff.toFloat())
                                        "${if (warnTone) "⚡" else "✓"} $perDay blocks/day needed"
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        leftLabel,
                                        color = if (rawDiff < 0 && remBlocks > 0) p.warn else p.mute,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        rightLabel,
                                        color = if (warnTone) p.warn else p.ok,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    // Quick bar: Morning Ritual, Routine Auto-Fit & Open Doubts
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = p.line)
                    Spacer(Modifier.height(10.dp))
                    val activeBlockCount = routineBlocks.count { it.enabled }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { showMorningRitual = true },
                            modifier = Modifier.weight(1f).height(36.dp),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (ritualDoneToday) p.accSoft else p.acc,
                                contentColor = if (ritualDoneToday) p.acc else Color.White
                            )
                        ) {
                            Text(
                                if (ritualDoneToday) "☀️ Daily Plan" else "☀️ Morning Ritual",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = { showRoutineEditor = true },
                            modifier = Modifier.weight(1f).height(36.dp),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            border = BorderStroke(1.dp, p.line)
                        ) {
                            Text(
                                "🕒 Routine${if (activeBlockCount > 0) " ($activeBlockCount)" else ""}",
                                color = p.ink,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (openDoubtsCount > 0) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(onClick = onOpenDoubtsInbox),
                                color = p.warnSoft,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    "❓ $openDoubtsCount",
                                    color = p.warn,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // Feature #2: 2-Minute Daily Morning Ritual Card (shown once each morning until completed/dismissed)
            if (!ritualDoneToday) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = p.accSoft,
                        border = BorderStroke(1.dp, p.acc),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text("2-MINUTE DAILY RITUAL", color = p.acc, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                                    Spacer(Modifier.height(2.dp))
                                    Text("Lock in today's study load around your life blocks", color = p.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        (if (overdue.isNotEmpty()) "Handle ${overdue.size} carryover task${if (overdue.size == 1) "" else "s"} & " else "") +
                                            "Auto-fit study blocks around sleep, meals, writing & YouTube.",
                                        color = p.mute,
                                        fontSize = 12.sp
                                    )
                                }
                                TextButton(onClick = onDismissRitualToday) {
                                    Text("✕", color = p.mute, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { showMorningRitual = true },
                                    modifier = Modifier.weight(1.2f).height(38.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = p.acc, contentColor = Color.White)
                                ) {
                                    Text("☀️ Start Morning Plan", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = onAutoFitFreeSlotsNow,
                                    modifier = Modifier.weight(1f).height(38.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    border = BorderStroke(1.dp, p.line)
                                ) {
                                    Text("⚡ Auto-Fit Slots", color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            // Unlocked Holographic Milestone Pass banner
            if (unlockedMile != null) {
                item {
                    val cols = unlockedMile.cardColorsArgb[0].map { Color(it) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 14.dp, bottomStart = 14.dp, bottomEnd = 14.dp))
                            .background(Brush.linearGradient(cols))
                            .clickable(onClick = onOpenStreak),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            Modifier
                                .weight(1f)
                                .background(Brush.verticalGradient(listOf(Color(0x140F0F1C), Color(0x900C0C18))))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LivingBadgeMedallion(milestone = unlockedMile, size = 50.dp, unlocked = true)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("PASS UNLOCKED · ${unlockedMile.badgeName.uppercase()}", color = Color.White.copy(alpha = 0.88f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp)
                                Text("${unlockedMile.label} Streak!", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                                Text("$topSubjectSummary · Tap to share ›", color = Color(0xFFFEF08A), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Box(
                            Modifier.width(24.dp).height(86.dp).background(Color.White.copy(alpha = 0.88f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("G\nT\nA\nS\nK", color = Color(0xFF18181B), fontSize = 8.sp, lineHeight = 9.sp, fontWeight = FontWeight.Black)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            // Up Next highlight card
            if (nextTask != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = p.acc,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                "UP NEXT${if (nextTask.timeLabel.isNotBlank()) " · ${nextTask.timeLabel}" else ""}",
                                color = Color.White.copy(alpha = 0.82f),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                nextTask.title,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onStartFocusTask(nextTask) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = p.acc),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Outlined.PlayArrow, null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Start focus", fontWeight = FontWeight.SemiBold)
                                }
                                Button(
                                    onClick = { onOpenTask(nextTask.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.18f), contentColor = Color.White),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text("Details")
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            // Overdue section
            if (overdue.isNotEmpty() && (filter == TaskFilter.TODAY || filter == TaskFilter.ALL)) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = p.warnSoft,
                        border = BorderStroke(1.dp, p.warn.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Overdue · ${overdue.size} missed", color = p.warn, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    "Move all to today",
                                    color = p.mute,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.clickable(onClick = onMoveOverdueToToday)
                                )
                            }
                            overdue.take(3).forEach { t ->
                                Text("• ${t.title}", color = p.ink, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onShiftScheduleOneDay,
                                    modifier = Modifier.weight(1f).height(36.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = p.acc, contentColor = Color.White)
                                ) {
                                    Text("⏭ Shift Schedule +1d", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = onSpreadOverdueThreeDays,
                                    modifier = Modifier.weight(1f).height(36.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    border = BorderStroke(1.dp, p.warn.copy(alpha = 0.5f))
                                ) {
                                    Text("⚖ Spread Over 3d", color = p.ink, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            // High-contrast filter row
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TaskFilter.entries.forEach { f ->
                            HighContrastChip(text = f.label, selected = filter == f, onClick = { filter = f })
                        }
                    }
                    if (filter == TaskFilter.DONE && filteredTasks.isNotEmpty()) {
                        TextButton(onClick = onClearCompletedTasks) {
                            Text("Clear done", color = p.warn, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // Virtualized task list (O(visible) composition even on 500+ roadmap tasks)
            if (filteredTasks.isEmpty()) {
                item {
                    ArcCard(padding = 6.dp) {
                        Column(
                            Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Nothing here. Tap + to add a task.", color = p.mute, fontSize = 14.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = onOpenQuickLauncher,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, p.line),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("⚡ Quick Actions", color = p.acc, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = onOpenFeatureTour,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, p.line),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("✨ 30-Sec Tour", color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            } else {
                itemsIndexed(filteredTasks, key = { _, t -> t.id }) { idx, task ->
                    val isFirst = idx == 0
                    val isLast = idx == filteredTasks.lastIndex
                    val rowShape = when {
                        isFirst && isLast -> RoundedCornerShape(18.dp)
                        isFirst -> RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
                        isLast -> RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp)
                        else -> RoundedCornerShape(0.dp)
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = rowShape,
                        color = p.card
                    ) {
                        Column(
                            Modifier.padding(
                                start = 6.dp,
                                end = 6.dp,
                                top = if (isFirst) 6.dp else 0.dp,
                                bottom = if (isLast) 6.dp else 0.dp
                            )
                        ) {
                            TaskRowItem(
                                task = task,
                                onToggle = { onToggleTask(task) },
                                onOpen = { onOpenTask(task.id) },
                                onFocus = { onStartFocusTask(task) },
                                onRevise = { onScheduleSpacedRepetition(task) }
                            )
                            if (!isLast) {
                                HorizontalDivider(color = p.line, modifier = Modifier.padding(horizontal = 10.dp))
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showQuickAdd = true },
            containerColor = p.acc,
            contentColor = Color.White,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.align(Alignment.BottomEnd).padding(18.dp)
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Add task", modifier = Modifier.size(28.dp))
        }
    }

    if (showQuickAdd) {
        ModalBottomSheet(
            onDismissRequest = { showQuickAdd = false },
            containerColor = p.card
        ) {
            QuickAddTaskSheetContent(
                onDismiss = { showQuickAdd = false },
                onSave = { task ->
                    onAddTask(task)
                    showQuickAdd = false
                }
            )
        }
    }

    if (showMorningRitual) {
        ModalBottomSheet(
            onDismissRequest = { showMorningRitual = false },
            containerColor = p.card
        ) {
            var leftoverMode by remember { mutableStateOf("autofit") }
            val preview = remember(tasks, routineBlocks, leftoverMode) {
                autoSchedulePreview(leftoverMode == "autofit")
            }
            val todayPlacements = preview.placements.filter { it.dueEpochDay == todayEpoch }
            val futurePlacements = preview.placements.filter { it.dueEpochDay > todayEpoch }
            val activeBlocks = routineBlocks.filter { it.enabled }
            val freeHrs = String.format(java.util.Locale.US, "%.1f", preview.todayFreeMinutes / 60f)
            val goalHrs = String.format(java.util.Locale.US, "%.1f", dailyGoalMinutes / 60f).removeSuffix(".0")

            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("2-MINUTE DAILY CHECK-IN", color = p.acc, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                Text("☀️ Morning Planning Ritual", color = p.ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)

                // Step 1: Leftovers
                Surface(color = p.bg, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, p.line), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text("1. Yesterday's Leftovers (${overdue.size} missed)", color = p.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        if (overdue.isEmpty()) {
                            Text("✓ Clean slate — zero overdue tasks from yesterday!", color = p.ok, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        } else {
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                HighContrastChip("⚡ Auto-fit free slots", selected = leftoverMode == "autofit", onClick = { leftoverMode = "autofit" })
                                HighContrastChip("⚖ Spread 3d", selected = leftoverMode == "spread", onClick = { leftoverMode = "spread" })
                                HighContrastChip("Keep as-is", selected = leftoverMode == "keep", onClick = { leftoverMode = "keep" })
                            }
                        }
                    }
                }

                // Step 2: Fixed Life Blocks
                Surface(color = p.bg, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, p.line), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("2. Today's Life Blocks & Free Slots", color = p.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "Edit Blocks ›",
                                color = p.acc,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    showMorningRitual = false
                                    showRoutineEditor = true
                                }
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        if (activeBlocks.isEmpty()) {
                            Text("No life blocks saved yet. Load Sleep, Meals, Writing & 2–4 AM YouTube preset:", color = p.mute, fontSize = 12.sp)
                            Spacer(Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = onLoadRoutinePreset,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(34.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) { Text("✨ Load Human Routine Preset", color = p.acc, fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                        } else {
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                activeBlocks.forEach { b ->
                                    Surface(color = p.card, shape = RoundedCornerShape(999.dp), border = BorderStroke(1.dp, p.line)) {
                                        Text(
                                            "${b.emoji} ${b.title} · ${b.formatTimeRange12h()}",
                                            color = p.ink,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "🕒 ${freeHrs}h free today across ${preview.todayWindows.size} window${if (preview.todayWindows.size == 1) "" else "s"} (Goal: ${goalHrs}h)",
                            color = p.ok,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Step 3: Suggested Today Study Load
                Surface(color = p.bg, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, p.line), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("3. Suggested Today Study Load (${todayPlacements.size} fitted)", color = p.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        if (todayPlacements.isEmpty()) {
                            Text("All today's tasks already fit cleanly or no unscheduled tasks are waiting.", color = p.mute, fontSize = 12.sp)
                        } else {
                            todayPlacements.take(6).forEach { pl ->
                                Surface(color = p.card, shape = RoundedCornerShape(9.dp), border = BorderStroke(1.dp, p.line), modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(pl.task.title, color = p.ink, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                        Spacer(Modifier.width(8.dp))
                                        Text("${pl.time12} (${pl.durationMinutes}m)", color = p.acc, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            if (futurePlacements.isNotEmpty()) {
                                Text("+ ${futurePlacements.size} extra task${if (futurePlacements.size == 1) "" else "s"} spilled to upcoming days so today stays realistic.", color = p.mute, fontSize = 11.5.sp)
                            }
                        }
                    }
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            onDismissRitualToday()
                            showMorningRitual = false
                        },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(13.dp)
                    ) { Text("Skip today", color = p.mute) }
                    Button(
                        onClick = {
                            onCommitMorningRitual(leftoverMode)
                            showMorningRitual = false
                        },
                        modifier = Modifier.weight(1.6f).height(46.dp),
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = p.acc, contentColor = Color.White)
                    ) { Text("✨ Lock In Today's Plan", fontWeight = FontWeight.Bold) }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    if (showRoutineEditor) {
        ModalBottomSheet(
            onDismissRequest = { showRoutineEditor = false },
            containerColor = p.card
        ) {
            var rbTitle by remember { mutableStateOf("") }
            var rbCategory by remember { mutableStateOf("meal") }
            var rbStartH by remember { mutableStateOf("13") }
            var rbStartM by remember { mutableStateOf("00") }
            var rbEndH by remember { mutableStateOf("15") }
            var rbEndM by remember { mutableStateOf("00") }
            var rbDaysMask by remember { mutableIntStateOf(127) }

            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("🕒 Routine Life Blocks & Auto-Fit", color = p.ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("Protect sleep, meals, writing & YouTube editing from study tasks.", color = p.mute, fontSize = 12.5.sp)

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onLoadRoutinePreset,
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(11.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) { Text("✨ Load Preset", color = p.acc, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    Button(
                        onClick = {
                            onAutoFitFreeSlotsNow()
                            showRoutineEditor = false
                        },
                        modifier = Modifier.weight(1.2f).height(40.dp),
                        shape = RoundedCornerShape(11.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = p.acc, contentColor = Color.White)
                    ) { Text("⚡ Auto-Fit Slots Now", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                }

                if (dailyFreeWindows.isNotEmpty()) {
                    Text(
                        "Free Study Windows: ${dailyFreeWindows.joinToString(" · ") { it.format12h() }}",
                        color = p.ok,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (routineBlocks.isEmpty()) {
                    Text("No fixed blocks yet — tap 'Load Preset' or add a custom block below.", color = p.mute, fontSize = 12.5.sp)
                } else {
                    routineBlocks.forEach { b ->
                        Surface(color = p.bg, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, p.line), modifier = Modifier.fillMaxWidth()) {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text("${b.emoji} ${b.title}", color = p.ink, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                    Text("${b.formatTimeRange12h()} · ${b.formatDaysLabel()}", color = p.mute, fontSize = 11.5.sp)
                                }
                                Switch(checked = b.enabled, onCheckedChange = { onToggleRoutineBlock(b.id, it) })
                                IconButton(onClick = { onDeleteRoutineBlock(b.id) }, modifier = Modifier.size(30.dp)) {
                                    Icon(Icons.Outlined.DeleteOutline, "Remove", tint = p.mute, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = p.line)
                Text("ADD CUSTOM LIFE BLOCK", color = p.mute, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = rbTitle,
                    onValueChange = { rbTitle = it },
                    placeholder = { Text("Block name (e.g. Lunch, Gym, Editing)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("meal" to "🍽️ Meal", "sleep" to "😴 Sleep", "work" to "🎬 Work", "break" to "🌿 Break").forEach { (cat, lbl) ->
                        HighContrastChip(lbl, selected = rbCategory == cat, onClick = { rbCategory = cat })
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = rbStartH,
                        onValueChange = { rbStartH = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Start H", fontSize = 10.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = rbStartM,
                        onValueChange = { rbStartM = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Start M", fontSize = 10.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = rbEndH,
                        onValueChange = { rbEndH = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("End H", fontSize = 10.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = rbEndM,
                        onValueChange = { rbEndM = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("End M", fontSize = 10.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(127 to "Every day", 31 to "Mon–Fri", 63 to "Mon–Sat", 96 to "Weekends").forEach { (mask, lbl) ->
                        HighContrastChip(lbl, selected = rbDaysMask == mask, onClick = { rbDaysMask = mask })
                    }
                }
                Button(
                    onClick = {
                        val sh = (rbStartH.toIntOrNull() ?: 13).coerceIn(0, 23)
                        val sm = (rbStartM.toIntOrNull() ?: 0).coerceIn(0, 59)
                        val eh = (rbEndH.toIntOrNull() ?: 15).coerceIn(0, 23)
                        val em = (rbEndM.toIntOrNull() ?: 0).coerceIn(0, 59)
                        val stM = sh * 60 + sm
                        val enM = eh * 60 + em
                        if (rbTitle.isNotBlank() && stM != enM) {
                            onAddRoutineBlock(
                                RoutineBlock(
                                    title = rbTitle.trim(),
                                    category = rbCategory,
                                    startMinutes = stM,
                                    endMinutes = enM,
                                    daysMask = rbDaysMask,
                                    enabled = true
                                )
                            )
                            rbTitle = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = p.accSoft, contentColor = p.acc)
                ) { Text("+ Save Fixed Block", fontWeight = FontWeight.Bold) }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun TaskRowItem(
    task: ArcTask,
    onToggle: () -> Unit,
    onOpen: () -> Unit,
    onFocus: () -> Unit,
    onRevise: () -> Unit = {}
) {
    val p = LocalArcPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(horizontal = 10.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (task.isDone) p.ok else Color.Transparent)
                .border(2.dp, if (task.isDone) p.ok else p.line, CircleShape)
                .clickable(onClick = onToggle),
            contentAlignment = Alignment.Center
        ) {
            if (task.isDone) Icon(Icons.Outlined.Check, null, tint = Color.White, modifier = Modifier.size(15.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = task.title,
                color = if (task.isDone) p.mute else p.ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val badgeBg = if (task.planName != null) p.accSoft else p.line
                val badgeFg = if (task.planName != null) p.acc else p.mute
                val badgeTxt = if (task.planName != null) "${task.planName}${task.kindLabel?.let { " · $it" } ?: ""}" else task.subject
                Surface(color = badgeBg, shape = RoundedCornerShape(999.dp)) {
                    Text(badgeTxt, color = badgeFg, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp), maxLines = 1)
                }
                if (task.timeLabel.isNotBlank()) Text(task.timeLabel, color = p.mute, fontSize = 11.5.sp)
                if (task.alarmEnabled) {
                    Icon(Icons.Outlined.NotificationsActive, null, tint = p.acc, modifier = Modifier.size(13.dp))
                }
                if (task.recurrence != RecurrenceRule.NONE) {
                    Icon(Icons.Outlined.Repeat, null, tint = p.mute, modifier = Modifier.size(13.dp))
                }
                if (task.focusedMinutes > 0) Text("${task.focusedMinutes}m", color = p.mute, fontSize = 11.5.sp)
            }
        }
        if (!task.isDone) {
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(p.accSoft)
                    .clickable(onClick = onFocus),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.PlayArrow, contentDescription = "Focus", tint = p.acc, modifier = Modifier.size(19.dp))
            }
        } else if (task.kindLabel != "Spaced Recall") {
            Spacer(Modifier.width(6.dp))
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onRevise),
                color = p.okSoft,
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    "+Revise",
                    color = p.ok,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickAddTaskSheetContent(
    onDismiss: () -> Unit,
    onSave: (ArcTask) -> Unit
) {
    val p = LocalArcPalette.current
    var title by remember { mutableStateOf("") }
    var dayChoice by remember { mutableIntStateOf(0) } // 0 Today, 1 Tomorrow, 2 +7d
    var time by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Personal") }
    var notes by remember { mutableStateOf("") }
    var showMore by remember { mutableStateOf(false) }
    var alarmOn by remember { mutableStateOf(false) }
    var recurrence by remember { mutableStateOf(RecurrenceRule.NONE) }

    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("New task", color = p.ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            placeholder = { Text("What needs to get done?") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Today", "Tomorrow", "Next week").forEachIndexed { idx, lbl ->
                HighContrastChip(lbl, selected = dayChoice == idx, onClick = { dayChoice = idx }, modifier = Modifier.weight(1f))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = time,
                onValueChange = { time = it },
                placeholder = { Text("Time (e.g. 14:00)") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                placeholder = { Text("Subject") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            )
        }
        Text(
            text = if (showMore) "− Fewer options" else "+ More options",
            color = p.acc,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable { showMore = !showMore }
        )
        AnimatedVisibility(showMore) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    placeholder = { Text("Notes (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Repeat", color = p.ink, fontSize = 14.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RecurrenceRule.entries.forEach { r ->
                            HighContrastChip(r.label, selected = recurrence == r, onClick = { recurrence = r })
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Alarm", color = p.ink, fontSize = 14.sp)
                    Switch(checked = alarmOn, onCheckedChange = { alarmOn = it })
                }
            }
        }
        Button(
            onClick = {
                if (title.isNotBlank()) {
                    val date = when (dayChoice) {
                        1 -> LocalDate.now().plusDays(1)
                        2 -> LocalDate.now().plusDays(7)
                        else -> LocalDate.now()
                    }
                    val parts = time.trim().split(":")
                    val hr = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23)
                    val mn = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
                    onSave(
                        ArcTask(
                            title = title.trim(),
                            subject = subject.trim().ifBlank { "Personal" },
                            notes = notes.trim(),
                            dueEpochDay = date.toEpochDay(),
                            timeLabel = time.trim(),
                            recurrence = recurrence,
                            alarmEnabled = alarmOn,
                            alarmHour = if (alarmOn) (hr ?: 9) else null,
                            alarmMinute = if (alarmOn) mn else null
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = p.acc)
        ) {
            Text("Add task", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun TaskDetailScreen(
    task: ArcTask?,
    defaultRingtoneTitle: String,
    onBack: () -> Unit,
    onUpdate: (ArcTask) -> Unit,
    onToggleDone: (ArcTask) -> Unit,
    onStartFocus: (ArcTask) -> Unit,
    onScheduleSpacedRepetition: (ArcTask) -> Unit = {},
    onDelete: (Long) -> Unit
) {
    val p = LocalArcPalette.current
    if (task == null) {
        Box(Modifier.fillMaxSize().background(p.bg), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("This task no longer exists.", color = p.mute)
                TextButton(onClick = onBack) { Text("Go back", color = p.acc) }
            }
        }
        return
    }
    var notesText by remember(task.id) { mutableStateOf(task.notes) }
    var editingNotes by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(p.bg)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back", tint = p.ink) }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { onDelete(task.id); onBack() }) {
                Icon(Icons.Outlined.DeleteOutline, null, tint = p.mute, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Delete", color = p.mute)
            }
        }

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 4.dp)
        ) {
            Text(
                task.planName?.let { "$it · ${task.kindLabel ?: "Task"}" } ?: task.subject,
                color = p.acc,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(4.dp))
            Text(task.title, color = p.ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)

            SectionLabel("What to do")
            ArcCard {
                if (editingNotes) {
                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Describe what you need to achieve") }
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { onUpdate(task.copy(notes = notesText.trim())); editingNotes = false },
                        colors = ButtonDefaults.buttonColors(containerColor = p.acc),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Save note", color = Color.White) }
                } else {
                    Text(
                        task.notes.ifBlank { "No notes yet. Tap to add what you need to achieve." },
                        color = if (task.notes.isBlank()) p.mute else p.ink,
                        fontSize = 14.5.sp,
                        modifier = Modifier.fillMaxWidth().clickable { editingNotes = true }
                    )
                }
                if (task.planOriginText.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = p.line)
                    Spacer(Modifier.height(8.dp))
                    Text("From your plan: ${task.planOriginText}", color = p.mute, fontSize = 12.sp)
                }
            }

            SectionLabel("Schedule")
            ArcCard(padding = 12.dp) {
                DetailRow("Date", task.dueDate.format(DateTimeFormatter.ofPattern("EEE, MMM d")))
                HorizontalDivider(color = p.line)
                DetailRow("Time", task.timeLabel.ifBlank { "Any time" })
                HorizontalDivider(color = p.line)
                DetailRow("Repeat", task.recurrence.label)
                HorizontalDivider(color = p.line)
                DetailRow("Subject", task.subject)
            }

            SectionLabel("Focus & Spaced Recall")
            ArcCard(padding = 12.dp) {
                DetailRow("Focused so far", "${task.focusedMinutes} min")
                if (task.kindLabel != "Spaced Recall") {
                    HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 6.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f).padding(end = 8.dp)) {
                            Text("Spaced Repetition", color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("Auto-queue 15m recall check-ins in +3d & +7d", color = p.mute, fontSize = 12.sp)
                        }
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { onScheduleSpacedRepetition(task) },
                            color = p.okSoft,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                "🧠 +3d & +7d",
                                color = p.ok,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            SectionLabel("Alarm")
            ArcCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    val alarmLbl = if (task.alarmEnabled) {
                        String.format("Rings at %02d:%02d", task.alarmHour ?: 9, task.alarmMinute ?: 0)
                    } else "Off"
                    Text(alarmLbl, color = p.ink, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                    Switch(
                        checked = task.alarmEnabled,
                        onCheckedChange = { on ->
                            onUpdate(task.copy(alarmEnabled = on, alarmHour = task.alarmHour ?: 9, alarmMinute = task.alarmMinute ?: 0))
                        }
                    )
                }
                if (task.alarmEnabled) {
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(8 to "08:00", 10 to "10:00", 14 to "14:00", 18 to "18:00", 21 to "21:00").forEach { (hr, lbl) ->
                            HighContrastChip(
                                text = lbl,
                                selected = task.alarmHour == hr,
                                onClick = { onUpdate(task.copy(alarmHour = hr, alarmMinute = 0, timeLabel = lbl)) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = p.line)
                    Spacer(Modifier.height(8.dp))
                    DetailRow("Sound", task.ringtoneTitle?.takeIf { it.isNotBlank() } ?: "Default ($defaultRingtoneTitle)")
                }
            }

            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!task.isDone) {
                    Button(
                        onClick = { onStartFocus(task) },
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = p.acc)
                    ) {
                        Text("Focus on this", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
                OutlinedButton(
                    onClick = { onToggleDone(task); onBack() },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (task.isDone) "Mark not done" else "Mark done", color = p.ink, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    val p = LocalArcPalette.current
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = p.mute, fontSize = 14.sp)
        Text(value, color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
