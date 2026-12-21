package com.arc.app

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.arc.app.domain.AppIconOption
import com.arc.app.domain.MainTab
import com.arc.app.domain.ThemePreference
import com.arc.app.service.AppUpdateInfo
import com.arc.app.service.AppUpdater
import com.arc.app.service.FocusPhase
import com.arc.app.service.LiveAmbientEffect
import com.arc.app.service.LiveWeatherService
import com.arc.app.ui.components.AutumnLeavesOverlay
import com.arc.app.ui.components.ChristmasForestBackdrop
import com.arc.app.ui.components.ChristmasSnowAndSantaOverlay
import com.arc.app.ui.components.ConfettiController
import com.arc.app.ui.components.ConfettiOverlay
import com.arc.app.ui.components.MonsoonRainOverlay
import com.arc.app.ui.components.SpringPetalsOverlay
import com.arc.app.ui.components.SummerFirefliesOverlay
import com.arc.app.ui.components.AppUpdateNote
import com.arc.app.ui.components.GTaskUpdateNotes
import com.arc.app.ui.components.UpdatesNotificationBottomSheet
import com.arc.app.ui.components.formatDuration
import com.arc.app.ui.screens.DayBreakdownScreen
import com.arc.app.ui.screens.FocusScreen
import com.arc.app.ui.screens.NewPlanWizardScreen
import com.arc.app.ui.screens.PlanDetailScreen
import com.arc.app.ui.screens.PlansScreen
import com.arc.app.ui.screens.SettingsScreen
import com.arc.app.ui.screens.StatsScreen
import com.arc.app.ui.screens.StreakAndBadgesScreen
import com.arc.app.ui.screens.TaskDetailScreen
import com.arc.app.ui.screens.TodayScreen
import com.arc.app.ui.theme.GTaskTheme
import com.arc.app.ui.theme.LocalArcPalette
import com.arc.app.widget.ArcWidgetUpdater
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private sealed interface AppRoute {
    data class Tab(val tab: MainTab) : AppRoute
    data class TaskDetail(val taskId: Long) : AppRoute
    data class PlanDetail(val planId: Long) : AppRoute
    data object NewPlan : AppRoute
    data class DayBreakdown(val date: LocalDate) : AppRoute
    data object Streak : AppRoute
    data object Settings : AppRoute
}

class MainActivity : ComponentActivity() {
    private val deepLinkEvents = MutableStateFlow<Intent?>(null)

    private val notifPermLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Defend against tapjacking / malicious screen overlay attacks on sensitive controls
        runCatching { window.decorView.filterTouchesWhenObscured = true }
        runCatching { enableEdgeToEdge() }
        runCatching { requestNotificationPermissionIfNeeded() }
        deepLinkEvents.value = intent

        val app = application as ArcApplication
        setContent {
            val settings by app.preferences.settings.collectAsState()
            var currentHour by remember { mutableIntStateOf(LocalTime.now().hour) }

            // Keep Living Sky & sun/moon badge synced to wall clock
            LaunchedEffect(Unit) {
                while (true) {
                    currentHour = LocalTime.now().hour
                    delay(30_000L)
                }
            }

            // Dynamic FLAG_SECURE hardening
            LaunchedEffect(settings.secureScreenRecents) {
                if (settings.secureScreenRecents) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            GTaskTheme(preference = settings.theme, currentHour = currentHour, settings = settings) {
                val p = LocalArcPalette.current
                LaunchedEffect(p.isDark) {
                    runCatching {
                        val style = if (p.isDark) {
                            SystemBarStyle.dark(Color.Transparent.toArgb())
                        } else {
                            SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
                        }
                        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                    }
                }

                GTaskRootApp(
                    app = app,
                    currentHour = currentHour,
                    deepLinkFlow = deepLinkEvents
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deepLinkEvents.value = intent
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    companion object {
        const val EXTRA_OPEN_TAB = "extra_open_tab"
        const val EXTRA_OPEN_TASK_DETAIL_ID = "extra_open_task_detail_id"
        const val EXTRA_OPEN_FOCUS_TASK_ID = "extra_open_focus_task_id"
        const val EXTRA_OPEN_UPDATES_SHEET = "extra_open_updates_sheet"
        const val EXTRA_OPEN_STREAK = "extra_open_streak"
        const val EXTRA_OPEN_PLAN_ID = "extra_open_plan_id"
        const val EXTRA_ARM_FOCUS = "extra_arm_focus"
        const val EXTRA_OPEN_QUICK_ADD = "extra_open_quick_add"
        const val EXTRA_OPEN_MORNING_RITUAL = "extra_open_morning_ritual"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GTaskRootApp(
    app: ArcApplication,
    currentHour: Int,
    deepLinkFlow: MutableStateFlow<Intent?>
) {
    val p = LocalArcPalette.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val confetti = remember { ConfettiController() }

    val settings by app.preferences.settings.collectAsState()
    val tasks by app.repository.tasks.collectAsState()
    val plans by app.repository.plans.collectAsState()
    val sessions by app.repository.sessions.collectAsState()
    val routineBlocks by app.repository.routineBlocks.collectAsState()
    val doubts by app.repository.doubts.collectAsState()
    val distractions by app.repository.distractions.collectAsState()
    val freezeDays by app.repository.freezeDays.collectAsState()
    val focusState by app.focusManager.state.collectAsState()
    val pendingReflection by app.focusManager.pendingReflection.collectAsState()
    val pendingIntent by deepLinkFlow.collectAsState()

    var currentTab by remember { mutableStateOf(MainTab.TODAY) }
    var route by remember { mutableStateOf<AppRoute>(AppRoute.Tab(MainTab.TODAY)) }
    var showUpdatesSheet by remember { mutableStateOf(false) }
    var autoOpenQuickAdd by remember { mutableStateOf(false) }
    var autoOpenMorningRitual by remember { mutableStateOf(false) }
    var showQuickLauncherSheet by remember { mutableStateOf(false) }
    var showOnboardingTour by remember { mutableStateOf(false) }
    var onboardingStep by remember { mutableIntStateOf(0) }
    var liveUpdateInfo by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var remoteUpdateNotes by remember { mutableStateOf<List<AppUpdateNote>>(emptyList()) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        // Feature #7: Auto-protect yesterday's 1-day slip if Auto Streak Shield is active
        val protectedYesterday = app.repository.autoProtectStreakWithFreezeIfNeeded(
            app.preferences.settings.value.autoStreakFreezeEnabled
        )
        if (protectedYesterday) {
            ArcWidgetUpdater.refreshAll(app)
            snackbarHostState.showSnackbar("🛡️ Auto Streak Shield protected yesterday's missed day!")
        }

        // Feature #10: Auto-open 3-Screen Feature Tour strictly on a fresh empty install
        val curSettings = app.preferences.settings.value
        if (!curSettings.onboardingCompleted) {
            val isFreshEmpty = app.repository.tasks.value.isEmpty() &&
                app.repository.plans.value.isEmpty() &&
                app.repository.sessions.value.isEmpty()
            if (isFreshEmpty) {
                onboardingStep = 0
                showOnboardingTour = true
            } else {
                app.preferences.update { it.copy(onboardingCompleted = true) }
            }
        }

        val upd = AppUpdater.checkForUpdate(app).getOrNull()
        if (upd != null) {
            liveUpdateInfo = upd
            if (upd.hasUpdate) {
                AppUpdater.notifyNewUpdateIfUnseen(app, upd)
            }
        }
        AppUpdater.fetchLiveAnnouncements().onSuccess { feed ->
            remoteUpdateNotes = feed.items
            if (upd?.hasUpdate != true) {
                AppUpdater.notifyNewAnnouncementIfUnseen(app, feed)
            }
        }
    }

    // Quiet 45-minute Live Weather refresh — runs STRICTLY ONLY when Live Theme + a city are active
    LaunchedEffect(settings.theme, settings.liveCityName) {
        if (settings.theme == ThemePreference.LIVING_SKY && settings.liveCityName.isNotBlank()) {
            while (true) {
                val cur = app.preferences.settings.value
                val snap = LiveWeatherService.refreshIfDue(cur)
                if (snap != null) {
                    app.preferences.update {
                        it.copy(
                            liveWeatherCode = snap.weatherCode,
                            liveTempC = snap.tempC,
                            liveWeatherUpdatedMillis = snap.updatedAtMillis
                        )
                    }
                    ArcWidgetUpdater.refreshAll(app)
                }
                delay(15L * 60L * 1000L)
            }
        }
    }

    val mergedUpdateNotes = remember(remoteUpdateNotes) {
        val seen = HashSet<String>()
        buildList {
            for (n in remoteUpdateNotes + GTaskUpdateNotes) {
                if (seen.add(n.id)) add(n)
            }
        }
    }

    val unreadUpdatesCount = remember(settings.seenUpdateIds, liveUpdateInfo, mergedUpdateNotes) {
        mergedUpdateNotes.count { it.id !in settings.seenUpdateIds } +
            if (liveUpdateInfo?.hasUpdate == true) 1 else 0
    }

    fun toast(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun captureUndoSnapshot(): String = runCatching {
        app.repository.exportUniversalSyncJson(
            themeTitle = settings.theme.title,
            dailyGoalMinutes = settings.dailyStudyGoalMinutes
        )
    }.getOrDefault("")

    fun toastWithUndo(msg: String, snapshotJson: String, prevRitualEpochDay: Long? = null) {
        if (snapshotJson.isBlank()) {
            toast(msg)
            return
        }
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = withTimeoutOrNull(5500L) {
                snackbarHostState.showSnackbar(
                    message = msg,
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Indefinite
                )
            }
            if (result == null) {
                snackbarHostState.currentSnackbarData?.dismiss()
            } else if (result == SnackbarResult.ActionPerformed) {
                runCatching {
                    app.repository.importUniversalSyncJson(snapshotJson, merge = false)
                    if (prevRitualEpochDay != null) {
                        app.preferences.update { it.copy(lastMorningRitualEpochDay = prevRitualEpochDay) }
                    }
                    app.alarmScheduler.rescheduleAll(app.repository.getAllActiveAlarmTasksSync())
                    ArcWidgetUpdater.refreshAll(app)
                    snackbarHostState.showSnackbar("↺ Action undone")
                }
            }
        }
    }

    // Validated deep link handler
    LaunchedEffect(pendingIntent, tasks.size, plans.size) {
        val i = pendingIntent ?: return@LaunchedEffect
        deepLinkFlow.value = null
        val dataUri = i.data
        if (dataUri != null && dataUri.scheme == "gtask" && dataUri.host == "beam") {
            val rawBeam = dataUri.getQueryParameter("code") ?: dataUri.toString()
            currentTab = MainTab.TODAY
            route = AppRoute.Tab(MainTab.TODAY)
            val snap = captureUndoSnapshot()
            runCatching {
                val (pl, tk, ss) = app.repository.importQuickBeamOrJson(rawBeam)
                app.alarmScheduler.rescheduleAll(app.repository.getAllActiveAlarmTasksSync())
                ArcWidgetUpdater.refreshAll(app)
                toastWithUndo("Quick-Beam synced +$pl plans, +$tk tasks, +$ss sessions!", snap)
            }.onFailure { err ->
                toast(err.message ?: "Invalid Quick-Beam QR bundle")
            }
            return@LaunchedEffect
        }

        val focusTaskId = i.getLongExtra(MainActivity.EXTRA_OPEN_FOCUS_TASK_ID, -1L)
        val detailTaskId = i.getLongExtra(MainActivity.EXTRA_OPEN_TASK_DETAIL_ID, -1L)
        val openPlanId = i.getLongExtra(MainActivity.EXTRA_OPEN_PLAN_ID, -1L)
        val openTab = i.getStringExtra(MainActivity.EXTRA_OPEN_TAB)
        val openUpdates = i.getBooleanExtra(MainActivity.EXTRA_OPEN_UPDATES_SHEET, false)
        val openStreak = i.getBooleanExtra(MainActivity.EXTRA_OPEN_STREAK, false)
        val armFocus = i.getBooleanExtra(MainActivity.EXTRA_ARM_FOCUS, false)
        val openQuickAdd = i.getBooleanExtra(MainActivity.EXTRA_OPEN_QUICK_ADD, false)
        val openMorningRitual = i.getBooleanExtra(MainActivity.EXTRA_OPEN_MORNING_RITUAL, false)

        if (openUpdates) {
            showUpdatesSheet = true
        }

        when {
            focusTaskId > 0 -> {
                val found = app.repository.getTaskByIdSync(focusTaskId)
                if (found != null) {
                    app.focusManager.updateDraft(
                        title = found.title,
                        subject = found.subject,
                        taskId = found.id,
                        silence = settings.focusSilenceNotifications,
                        vibrate = settings.focusVibrateOnFlip
                    )
                    currentTab = MainTab.FOCUS
                    route = AppRoute.Tab(MainTab.FOCUS)
                    if (armFocus && focusState.phase == FocusPhase.SETUP) {
                        app.focusManager.armSession()
                    }
                }
            }
            armFocus -> {
                currentTab = MainTab.FOCUS
                route = AppRoute.Tab(MainTab.FOCUS)
                if (focusState.phase == FocusPhase.SETUP) {
                    app.focusManager.armSession()
                }
            }
            openQuickAdd -> {
                currentTab = MainTab.TODAY
                route = AppRoute.Tab(MainTab.TODAY)
                autoOpenQuickAdd = true
            }
            openMorningRitual -> {
                currentTab = MainTab.TODAY
                route = AppRoute.Tab(MainTab.TODAY)
                autoOpenMorningRitual = true
            }
            openStreak -> {
                route = AppRoute.Streak
            }
            openPlanId > 0 -> {
                if (plans.any { it.id == openPlanId }) {
                    currentTab = MainTab.PLANS
                    route = AppRoute.PlanDetail(openPlanId)
                } else {
                    currentTab = MainTab.PLANS
                    route = AppRoute.Tab(MainTab.PLANS)
                }
            }
            detailTaskId > 0 -> {
                if (app.repository.getTaskByIdSync(detailTaskId) != null) {
                    route = AppRoute.TaskDetail(detailTaskId)
                }
            }
            !openTab.isNullOrBlank() -> {
                val target = runCatching { MainTab.valueOf(openTab) }.getOrNull()
                if (target != null) {
                    currentTab = target
                    route = AppRoute.Tab(target)
                }
            }
        }
    }

    val activePlan = remember(plans) { plans.firstOrNull { it.isActive } ?: plans.firstOrNull() }
    val streakDays = remember(sessions, tasks, freezeDays) { app.repository.computeCurrentStreak(sessions, tasks, freezeDays) }
    val bestStreak = remember(sessions, tasks, freezeDays) { app.repository.computeBestStreak(sessions, tasks, freezeDays) }
    val shieldStatus = remember(sessions, tasks, freezeDays) { app.repository.computeStreakShieldStatusSync(sessions, tasks, freezeDays) }
    val monthlyTotals = remember(sessions) { app.repository.computeMonthlyTotals(sessions) }
    val topSubjectSummary = remember(sessions) {
        val top = sessions.groupBy { it.subject.ifBlank { "Focus" } }
            .mapValues { (_, l) -> l.sumOf { it.durationSeconds } }
            .maxByOrNull { it.value }
        if (top != null) "${top.key} · ${formatDuration(top.value)}" else "Focus ready"
    }

    val isFullScreenFocus = (route is AppRoute.Tab && (route as AppRoute.Tab).tab == MainTab.FOCUS && focusState.phase != FocusPhase.SETUP)
    val showBottomBar = route is AppRoute.Tab && !isFullScreenFocus

    // Handle Android hardware/gesture Back cleanly instead of closing the app immediately
    BackHandler(enabled = isFullScreenFocus || route !is AppRoute.Tab || currentTab != MainTab.TODAY) {
        when {
            isFullScreenFocus -> {
                when (focusState.phase) {
                    FocusPhase.WAITING -> app.focusManager.discardSession()
                    FocusPhase.RUNNING -> app.focusManager.onFaceUpDetected()
                    FocusPhase.PAUSED -> toast("Tap Finish or Discard to exit focus")
                    FocusPhase.SETUP -> Unit
                }
            }
            route is AppRoute.DayBreakdown -> {
                currentTab = MainTab.STATS
                route = AppRoute.Tab(MainTab.STATS)
            }
            route is AppRoute.PlanDetail || route is AppRoute.NewPlan -> {
                currentTab = MainTab.PLANS
                route = AppRoute.Tab(MainTab.PLANS)
            }
            route !is AppRoute.Tab -> {
                route = AppRoute.Tab(currentTab)
            }
            currentTab != MainTab.TODAY -> {
                currentTab = MainTab.TODAY
                route = AppRoute.Tab(MainTab.TODAY)
            }
        }
    }

    Box(Modifier.fillMaxSize().background(if (isFullScreenFocus) Color(0xFF08080D) else p.bg)) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = if (isFullScreenFocus) Color(0xFF08080D) else p.bg,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showBottomBar) {
                    ArcBottomBar(
                        currentTab = currentTab,
                        onSelect = { tab ->
                            currentTab = tab
                            route = AppRoute.Tab(tab)
                        }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .then(if (isFullScreenFocus) Modifier.statusBarsPadding().navigationBarsPadding() else Modifier)
            ) {
                // Winter Noel multi-tiered pine forest backdrop: strictly BEHIND screens and ABOVE the bottom 4 nav icons
                if (!isFullScreenFocus && settings.theme == ThemePreference.CHRISTMAS_NOEL) {
                    ChristmasForestBackdrop(modifier = Modifier.fillMaxSize())
                }

                AnimatedContent(
                    targetState = route,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "route"
                ) { activeRoute ->
                    when (activeRoute) {
                        is AppRoute.Tab -> when (activeRoute.tab) {
                            MainTab.TODAY -> TodayScreen(
                                currentHour = currentHour,
                                tasks = tasks,
                                activePlan = activePlan,
                                streakDays = streakDays,
                                topSubjectSummary = topSubjectSummary,
                                onToggleTask = { task ->
                                    scope.launch {
                                        val updated = app.repository.toggleTaskDone(task.id)
                                        if (updated != null) {
                                            if (updated.isDone) {
                                                confetti.pop()
                                                app.alarmScheduler.cancelTaskAlarm(updated.id)
                                            } else if (updated.alarmEnabled) {
                                                app.alarmScheduler.scheduleTaskAlarm(updated)
                                            }
                                            ArcWidgetUpdater.refreshAll(app)
                                        }
                                    }
                                },
                                onOpenTask = { id -> route = AppRoute.TaskDetail(id) },
                                onStartFocusTask = { t ->
                                    app.focusManager.updateDraft(
                                        title = t.title,
                                        subject = t.subject,
                                        taskId = t.id,
                                        silence = settings.focusSilenceNotifications,
                                        vibrate = settings.focusVibrateOnFlip
                                    )
                                    currentTab = MainTab.FOCUS
                                    route = AppRoute.Tab(MainTab.FOCUS)
                                },
                                onAddTask = { newTask ->
                                    scope.launch {
                                        val id = app.repository.addTask(newTask)
                                        val saved = newTask.copy(id = id)
                                        if (saved.alarmEnabled) app.alarmScheduler.scheduleTaskAlarm(saved)
                                        ArcWidgetUpdater.refreshAll(app)
                                        toast("Task added")
                                    }
                                },
                                onMoveOverdueToToday = {
                                    scope.launch {
                                        val snap = captureUndoSnapshot()
                                        app.repository.moveOverdueTasksToToday()
                                        app.alarmScheduler.rescheduleAll(app.repository.getAllActiveAlarmTasksSync())
                                        ArcWidgetUpdater.refreshAll(app)
                                        toastWithUndo("Overdue tasks moved to today", snap)
                                    }
                                },
                                onShiftScheduleOneDay = {
                                    scope.launch {
                                        val snap = captureUndoSnapshot()
                                        val shifted = app.repository.shiftScheduleForwardByDays(days = 1, planId = activePlan?.id)
                                        app.alarmScheduler.rescheduleAll(app.repository.getAllActiveAlarmTasksSync())
                                        ArcWidgetUpdater.refreshAll(app)
                                        toastWithUndo("Shifted $shifted pending study blocks forward cleanly", snap)
                                    }
                                },
                                onSpreadOverdueThreeDays = {
                                    scope.launch {
                                        val snap = captureUndoSnapshot()
                                        val count = app.repository.spreadOverdueOverNextDays(spanDays = 3)
                                        app.alarmScheduler.rescheduleAll(app.repository.getAllActiveAlarmTasksSync())
                                        ArcWidgetUpdater.refreshAll(app)
                                        toastWithUndo("Balanced $count overdue blocks across the next 3 days", snap)
                                    }
                                },
                                onScheduleSpacedRepetition = { task ->
                                    scope.launch {
                                        val created = app.repository.scheduleSpacedRepetition(task)
                                        created.filter { it.alarmEnabled }.forEach { app.alarmScheduler.scheduleTaskAlarm(it) }
                                        ArcWidgetUpdater.refreshAll(app)
                                        toast("Queued 15m spaced recall for +3d & +7d")
                                    }
                                },
                                onOpenStreak = { route = AppRoute.Streak },
                                autoOpenQuickAdd = autoOpenQuickAdd,
                                onConsumedQuickAdd = { autoOpenQuickAdd = false },
                                liveStatusBadge = if (settings.theme == ThemePreference.LIVING_SKY) {
                                    val base = LiveWeatherService.statusBadgeForToday(settings)
                                    if (settings.liveCityName.isBlank()) "$base · Set city ›" else base
                                } else null,
                                onOpenSettings = { route = AppRoute.Settings },
                                unreadUpdatesCount = unreadUpdatesCount,
                                isUpdatesOpen = showUpdatesSheet,
                                onOpenUpdates = { showUpdatesSheet = true },
                                dailyGoalMinutes = settings.dailyStudyGoalMinutes,
                                routineBlocks = routineBlocks,
                                dailyFreeWindows = remember(routineBlocks, tasks) {
                                    app.repository.computeFreeStudyWindowsSync(LocalDate.now().toEpochDay(), respectClockNow = false)
                                },
                                autoSchedulePreview = { includeOverdue ->
                                    app.repository.previewRoutineAutoScheduleSync(
                                        includeOverdue = includeOverdue,
                                        capPerDayToGoal = true,
                                        dailyGoalMinutes = settings.dailyStudyGoalMinutes
                                    )
                                },
                                openDoubtsCount = doubts.count { !it.resolved },
                                ritualDoneToday = settings.lastMorningRitualEpochDay == LocalDate.now().toEpochDay(),
                                onDismissRitualToday = {
                                    app.preferences.update { it.copy(lastMorningRitualEpochDay = LocalDate.now().toEpochDay()) }
                                },
                                onCommitMorningRitual = { leftoverMode ->
                                    scope.launch {
                                        val prevRitual = settings.lastMorningRitualEpochDay
                                        val snap = captureUndoSnapshot()
                                        val todayEp = LocalDate.now().toEpochDay()
                                        if (leftoverMode == "spread") {
                                            app.repository.spreadOverdueOverNextDays(spanDays = 3)
                                        }
                                        val res = app.repository.applyRoutineAutoSchedule(
                                            includeOverdue = leftoverMode == "autofit",
                                            capPerDayToGoal = true,
                                            dailyGoalMinutes = settings.dailyStudyGoalMinutes
                                        )
                                        app.preferences.update { it.copy(lastMorningRitualEpochDay = todayEp) }
                                        app.alarmScheduler.rescheduleAll(app.repository.getAllActiveAlarmTasksSync())
                                        ArcWidgetUpdater.refreshAll(app)
                                        confetti.pop()
                                        val todayCnt = res.placements.count { it.dueEpochDay == todayEp }
                                        toastWithUndo(
                                            "Locked in today's plan ($todayCnt block${if (todayCnt == 1) "" else "s"} fitted to free slots)!",
                                            snap,
                                            prevRitualEpochDay = prevRitual
                                        )
                                    }
                                },
                                onLoadRoutinePreset = {
                                    scope.launch {
                                        app.repository.loadCreatorStudentRoutinePreset()
                                        toast("Loaded Sleep, Meals, Writing & 2–4 AM YouTube routine blocks!")
                                    }
                                },
                                onAddRoutineBlock = { rb ->
                                    scope.launch {
                                        app.repository.addRoutineBlock(rb)
                                        toast("Saved fixed block: ${rb.title}")
                                    }
                                },
                                onToggleRoutineBlock = { id, en ->
                                    scope.launch { app.repository.toggleRoutineBlock(id, en) }
                                },
                                onDeleteRoutineBlock = { id ->
                                    scope.launch {
                                        val snap = captureUndoSnapshot()
                                        app.repository.deleteRoutineBlock(id)
                                        toastWithUndo("Routine block removed", snap)
                                    }
                                },
                                onAutoFitFreeSlotsNow = {
                                    scope.launch {
                                        val snap = captureUndoSnapshot()
                                        val res = app.repository.applyRoutineAutoSchedule(
                                            includeOverdue = true,
                                            capPerDayToGoal = true,
                                            dailyGoalMinutes = settings.dailyStudyGoalMinutes
                                        )
                                        app.alarmScheduler.rescheduleAll(app.repository.getAllActiveAlarmTasksSync())
                                        ArcWidgetUpdater.refreshAll(app)
                                        if (res.placements.isNotEmpty()) {
                                            toastWithUndo(
                                                "Auto-scheduled ${res.placements.size} task${if (res.placements.size == 1) "" else "s"} into free slots!",
                                                snap
                                            )
                                        } else {
                                            toast("All pending tasks are already fitted cleanly!")
                                        }
                                    }
                                },
                                onBumpActivePlanLecture = {
                                    val ap = activePlan ?: return@TodayScreen
                                    scope.launch {
                                        val updated = app.repository.bumpPlanLecture(ap.id, 1)
                                        confetti.pop()
                                        ArcWidgetUpdater.refreshAll(app)
                                        if (updated != null) {
                                            toast("Lecture ${updated.completedLectures}/${updated.totalLectures} logged!")
                                        }
                                    }
                                },
                                onOpenDoubtsInbox = {
                                    currentTab = MainTab.FOCUS
                                    route = AppRoute.Tab(MainTab.FOCUS)
                                },
                                availableShields = shieldStatus.availableShields,
                                usedShieldsCount = shieldStatus.usedFreezeEpochDays.size,
                                autoOpenMorningRitual = autoOpenMorningRitual,
                                onConsumedMorningRitual = { autoOpenMorningRitual = false },
                                onClearCompletedTasks = {
                                    scope.launch {
                                        val snap = captureUndoSnapshot()
                                        val cnt = app.repository.clearCompletedTasks()
                                        if (cnt > 0) {
                                            ArcWidgetUpdater.refreshAll(app)
                                            toastWithUndo("Cleared $cnt completed task${if (cnt == 1) "" else "s"}", snap)
                                        }
                                    }
                                },
                                onOpenQuickLauncher = { showQuickLauncherSheet = true },
                                onOpenFeatureTour = {
                                    onboardingStep = 0
                                    showOnboardingTour = true
                                }
                            )

                            MainTab.PLANS -> PlansScreen(
                                plans = plans,
                                tasks = tasks,
                                onOpenPlan = { id -> route = AppRoute.PlanDetail(id) },
                                onBumpPlanLecture = { planId, delta ->
                                    scope.launch {
                                        val updated = app.repository.bumpPlanLecture(planId, delta)
                                        if (delta > 0) confetti.pop()
                                        ArcWidgetUpdater.refreshAll(app)
                                        if (updated != null) {
                                            toast("Lecture ${updated.completedLectures}/${updated.totalLectures} logged!")
                                        }
                                    }
                                },
                                onNewPlan = { route = AppRoute.NewPlan },
                                unreadUpdatesCount = unreadUpdatesCount,
                                isUpdatesOpen = showUpdatesSheet,
                                onOpenUpdates = { showUpdatesSheet = true },
                                onOpenSettings = { route = AppRoute.Settings }
                            )

                            MainTab.FOCUS -> {
                                val todayEpoch = LocalDate.now().toEpochDay()
                                val nowPlaying by app.focusManager.audioCap.nowPlaying.collectAsState()
                                FocusScreen(
                                    focusState = focusState,
                                    nowPlaying = nowPlaying,
                                    todayOpenTasks = tasks.filter { it.dueEpochDay == todayEpoch && !it.isDone },
                                    todaySessions = sessions.filter { it.dateEpochDay == todayEpoch },
                                    doubts = doubts,
                                    pendingReflection = pendingReflection,
                                    onDismissReflection = { app.focusManager.dismissPendingReflection() },
                                    onSaveReflection = { sessId, note, doubtLines, subj ->
                                        scope.launch {
                                            app.repository.saveSessionReflectionAndDoubts(sessId, note, doubtLines, subj)
                                            app.focusManager.dismissPendingReflection()
                                            toast(
                                                if (doubtLines.isNotEmpty())
                                                    "Saved reflection & added ${doubtLines.size} doubt${if (doubtLines.size == 1) "" else "s"} to Inbox!"
                                                else "Session reflection saved!"
                                            )
                                        }
                                    },
                                    onLogDistraction = { trig ->
                                        scope.launch {
                                            app.focusManager.logDistraction(trig)
                                            toast("Logged ($trig) · Eyes back on flow")
                                        }
                                    },
                                    onAddDoubt = { q, subj ->
                                        scope.launch {
                                            app.repository.addDoubt(q, subj)
                                            toast("Parked in Doubts Inbox")
                                        }
                                    },
                                    onToggleDoubt = { d ->
                                        scope.launch {
                                            app.repository.toggleDoubtResolved(d.id, !d.resolved)
                                            if (!d.resolved) confetti.pop()
                                        }
                                    },
                                    onDoubtToTask = { d ->
                                        scope.launch {
                                            val scheduled = app.repository.scheduleDoubtAsTodayTask(d)
                                            if (scheduled.alarmEnabled) app.alarmScheduler.scheduleTaskAlarm(scheduled)
                                            ArcWidgetUpdater.refreshAll(app)
                                            toast(
                                                if (scheduled.timeLabel.isNotBlank())
                                                    "Scheduled 25m doubt review today at ${scheduled.timeLabel}"
                                                else "Added 25m doubt review task to Today"
                                            )
                                        }
                                    },
                                    onDeleteDoubt = { id ->
                                        scope.launch {
                                            val snap = captureUndoSnapshot()
                                            app.repository.deleteDoubt(id)
                                            toastWithUndo("Doubt deleted", snap)
                                        }
                                    },
                                    onUpdateDraft = { title, subj, taskId, silence, vib, capVol, capPct ->
                                        app.focusManager.updateDraft(title, subj, taskId, silence, vib, capVol, capPct)
                                        app.preferences.update { it.copy(focusCapVolume = capVol, focusVolumeCapPercent = capPct) }
                                    },
                                    onUpdateIntervalMinutes = { mins ->
                                        app.focusManager.updateDraft(intervalMinutes = mins)
                                        app.preferences.update { it.copy(focusIntervalMinutes = mins) }
                                    },
                                    onArmSession = { app.focusManager.armSession() },
                                    onManualFlipDown = { app.focusManager.onFaceDownDetected() },
                                    onManualPickUp = { app.focusManager.onFaceUpDetected() },
                                    onFinishAndSave = { markDone ->
                                        scope.launch {
                                            app.focusManager.finishAndSave(markDone)
                                            if (markDone) confetti.pop()
                                            ArcWidgetUpdater.refreshAll(app)
                                            toast(if (markDone) "Focus saved & task marked done" else "Focus session saved")
                                        }
                                    },
                                    onDiscard = {
                                        app.focusManager.discardSession()
                                        toast("Focus session discarded")
                                    },
                                    onRefreshNowPlaying = { app.focusManager.audioCap.refreshNowPlaying() },
                                    onTogglePlayPause = { app.focusManager.audioCap.togglePlayPause() },
                                    onSkipPrev = { app.focusManager.audioCap.skipPrevious() },
                                    onSkipNext = { app.focusManager.audioCap.skipNext() },
                                    onGrantMediaAccess = {
                                        toast("Enable 'GTask Focus Music Island' to show live song title & album cover")
                                        app.focusManager.audioCap.openMediaSessionAccessSettings()
                                    },
                                    onLaunchMusicApp = { pkg, label ->
                                        val ok = app.focusManager.audioCap.launchMusicApp(pkg)
                                        if (!ok) toast("$label is not installed on this device")
                                    },
                                    unreadUpdatesCount = unreadUpdatesCount,
                                    isUpdatesOpen = showUpdatesSheet,
                                    onOpenUpdates = { showUpdatesSheet = true },
                                    onOpenSettings = { route = AppRoute.Settings }
                                )
                            }

                            MainTab.STATS -> StatsScreen(
                                sessions = sessions,
                                monthlyTotals = monthlyTotals,
                                activePlan = activePlan,
                                streakDays = streakDays,
                                bestStreak = bestStreak,
                                dailyGoalMinutes = settings.dailyStudyGoalMinutes,
                                distractions = distractions,
                                freezeDays = freezeDays,
                                onOpenDay = { d -> route = AppRoute.DayBreakdown(d) },
                                onOpenStreak = { route = AppRoute.Streak },
                                onLogStudyTime = { title, subj, mins ->
                                    scope.launch {
                                        app.repository.logStudySession(title, subj, mins * 60)
                                        ArcWidgetUpdater.refreshAll(app)
                                        toast("Logged ${mins}m of $subj")
                                    }
                                },
                                unreadUpdatesCount = unreadUpdatesCount,
                                isUpdatesOpen = showUpdatesSheet,
                                onOpenUpdates = { showUpdatesSheet = true },
                                onOpenSettings = { route = AppRoute.Settings }
                            )
                        }

                        is AppRoute.TaskDetail -> TaskDetailScreen(
                            task = tasks.firstOrNull { it.id == activeRoute.taskId },
                            defaultRingtoneTitle = settings.defaultRingtoneTitle,
                            onBack = { route = AppRoute.Tab(currentTab) },
                            onUpdate = { updated ->
                                scope.launch {
                                    app.repository.updateTask(updated)
                                    if (updated.alarmEnabled && !updated.isDone) app.alarmScheduler.scheduleTaskAlarm(updated)
                                    else app.alarmScheduler.cancelTaskAlarm(updated.id)
                                    ArcWidgetUpdater.refreshAll(app)
                                }
                            },
                            onToggleDone = { t ->
                                scope.launch {
                                    val next = app.repository.toggleTaskDone(t.id)
                                    if (next?.isDone == true) confetti.pop()
                                    ArcWidgetUpdater.refreshAll(app)
                                }
                            },
                            onStartFocus = { t ->
                                app.focusManager.updateDraft(t.title, t.subject, t.id, settings.focusSilenceNotifications, settings.focusVibrateOnFlip)
                                currentTab = MainTab.FOCUS
                                route = AppRoute.Tab(MainTab.FOCUS)
                            },
                            onScheduleSpacedRepetition = { t ->
                                scope.launch {
                                    val created = app.repository.scheduleSpacedRepetition(t)
                                    created.filter { it.alarmEnabled }.forEach { app.alarmScheduler.scheduleTaskAlarm(it) }
                                    ArcWidgetUpdater.refreshAll(app)
                                    toast("Queued 15m spaced recall for +3d & +7d")
                                }
                            },
                            onDelete = { id ->
                                scope.launch {
                                    val snap = captureUndoSnapshot()
                                    app.alarmScheduler.cancelTaskAlarm(id)
                                    app.repository.deleteTask(id)
                                    ArcWidgetUpdater.refreshAll(app)
                                    toastWithUndo("Task deleted", snap)
                                }
                            }
                        )

                        is AppRoute.PlanDetail -> PlanDetailScreen(
                            plan = plans.firstOrNull { it.id == activeRoute.planId },
                            planTasks = tasks.filter { it.planId == activeRoute.planId },
                            onBack = { route = AppRoute.Tab(MainTab.PLANS) },
                            onSetActive = { id ->
                                scope.launch {
                                    app.repository.setActivePlan(id)
                                    ArcWidgetUpdater.refreshAll(app)
                                    toast("Plan set as active")
                                }
                            },
                            onSetTargetDeadline = { targetEp ->
                                scope.launch {
                                    app.repository.setPlanTargetDeadline(activeRoute.planId, targetEp)
                                    ArcWidgetUpdater.refreshAll(app)
                                    toast(if (targetEp != null) "Target deadline pinned" else "Target deadline cleared")
                                }
                            },
                            onBumpLectures = { delta ->
                                scope.launch {
                                    val updated = app.repository.bumpPlanLecture(activeRoute.planId, delta)
                                    if (delta > 0) confetti.pop()
                                    ArcWidgetUpdater.refreshAll(app)
                                    if (updated != null) {
                                        toast("Lecture ${updated.completedLectures}/${updated.totalLectures} logged!")
                                    }
                                }
                            },
                            onSaveLectures = { doneCnt, totalCnt ->
                                scope.launch {
                                    app.repository.setPlanLectures(activeRoute.planId, doneCnt, totalCnt)
                                    ArcWidgetUpdater.refreshAll(app)
                                    toast(
                                        if (totalCnt > 0) "Tracking $doneCnt / $totalCnt lectures with live expiry forecast"
                                        else "Lecture counter cleared"
                                    )
                                }
                            },
                            onShiftPlanOneDay = {
                                scope.launch {
                                    val snap = captureUndoSnapshot()
                                    val cnt = app.repository.shiftScheduleForwardByDays(days = 1, planId = activeRoute.planId)
                                    app.alarmScheduler.rescheduleAll(app.repository.getAllActiveAlarmTasksSync())
                                    ArcWidgetUpdater.refreshAll(app)
                                    toastWithUndo("Shifted $cnt roadmap blocks forward +1 day", snap)
                                }
                            },
                            onSpreadPlanOverdue = {
                                scope.launch {
                                    val snap = captureUndoSnapshot()
                                    val cnt = app.repository.spreadOverdueOverNextDays(spanDays = 3, planId = activeRoute.planId)
                                    app.alarmScheduler.rescheduleAll(app.repository.getAllActiveAlarmTasksSync())
                                    ArcWidgetUpdater.refreshAll(app)
                                    toastWithUndo("Spread $cnt overdue blocks across the next 3 days", snap)
                                }
                            },
                            onDelete = { id ->
                                scope.launch {
                                    val snap = captureUndoSnapshot()
                                    tasks.filter { it.planId == id }.forEach { app.alarmScheduler.cancelTaskAlarm(it.id) }
                                    app.repository.deletePlan(id)
                                    app.alarmScheduler.rescheduleAll(app.repository.getAllActiveAlarmTasksSync())
                                    ArcWidgetUpdater.refreshAll(app)
                                    toastWithUndo("Plan deleted", snap)
                                }
                            },
                            onToggleGoal = { goalId, done ->
                                scope.launch {
                                    app.repository.toggleGoal(goalId, done)
                                    if (done) confetti.pop()
                                }
                            },
                            onToggleCheck = { checkId, done ->
                                scope.launch {
                                    app.repository.toggleCheck(checkId, done)
                                    if (done) confetti.pop()
                                }
                            },
                            onToast = ::toast
                        )

                        AppRoute.NewPlan -> NewPlanWizardScreen(
                            app = app,
                            onBack = { route = AppRoute.Tab(MainTab.PLANS) },
                            onPlanCreated = {
                                scope.launch {
                                    app.alarmScheduler.rescheduleAll(app.repository.getAllActiveAlarmTasksSync())
                                }
                                confetti.pop()
                                ArcWidgetUpdater.refreshAll(app)
                                currentTab = MainTab.TODAY
                                route = AppRoute.Tab(MainTab.TODAY)
                                toast("Study plan & timestamped alarms scheduled")
                            },
                            onToast = ::toast
                        )

                        is AppRoute.DayBreakdown -> DayBreakdownScreen(
                            date = activeRoute.date,
                            sessions = sessions,
                            dailyGoalMinutes = settings.dailyStudyGoalMinutes,
                            onChangeDate = { newDate -> route = AppRoute.DayBreakdown(newDate) },
                            onBack = { route = AppRoute.Tab(MainTab.STATS) }
                        )

                        AppRoute.Streak -> StreakAndBadgesScreen(
                            streakDays = streakDays,
                            bestStreak = bestStreak,
                            currentAppIcon = settings.appIcon,
                            tasks = tasks,
                            sessions = sessions,
                            shieldStatus = shieldStatus,
                            autoStreakFreezeEnabled = settings.autoStreakFreezeEnabled,
                            onToggleAutoStreakFreeze = { enabled ->
                                app.preferences.update { it.copy(autoStreakFreezeEnabled = enabled) }
                                toast(if (enabled) "Auto Streak Shield enabled" else "Auto Streak Shield paused")
                            },
                            onRepairMissedDay = { epDay ->
                                scope.launch {
                                    val snap = captureUndoSnapshot()
                                    val ok = app.repository.useStreakShieldOnDay(epDay)
                                    if (ok) {
                                        confetti.pop()
                                        ArcWidgetUpdater.refreshAll(app)
                                        val lbl = LocalDate.ofEpochDay(epDay).format(DateTimeFormatter.ofPattern("MMM d", Locale.US))
                                        toastWithUndo("🛡️ Streak Shield protected $lbl!", snap)
                                    } else {
                                        toast("No Streak Shield available right now")
                                    }
                                }
                            },
                            onSelectAppIcon = { option ->
                                val unlocked = maxOf(bestStreak, streakDays) >= option.requiredStreakDays
                                if (!unlocked) {
                                    toast("Complete a ${option.requiredStreakDays}-day streak to unlock ${option.title}")
                                } else {
                                    app.preferences.update { cur ->
                                        cur.copy(
                                            appIcon = option,
                                            theme = option.pairedTheme ?: cur.theme
                                        )
                                    }
                                    applyLauncherIcon(app, option)
                                    ArcWidgetUpdater.refreshAll(app)
                                    val themeNote = option.pairedTheme?.let { " + ${it.title} theme" } ?: ""
                                    toast("Applied ${option.title} icon$themeNote")
                                }
                            },
                            onBack = { route = AppRoute.Tab(currentTab) },
                            onToast = ::toast
                        )

                        AppRoute.Settings -> SettingsScreen(
                            app = app,
                            settings = settings,
                            bestStreak = maxOf(bestStreak, streakDays),
                            onUpdateSettings = { transform ->
                                app.preferences.update(transform)
                                app.reminderScheduler.syncSchedule()
                                ArcWidgetUpdater.refreshAll(app)
                            },
                            onSelectAppIcon = { option ->
                                val unlocked = maxOf(bestStreak, streakDays) >= option.requiredStreakDays
                                if (!unlocked) {
                                    toast("Complete a ${option.requiredStreakDays}-day streak to unlock ${option.title}")
                                } else {
                                    app.preferences.update { cur ->
                                        cur.copy(
                                            appIcon = option,
                                            theme = option.pairedTheme ?: cur.theme
                                        )
                                    }
                                    applyLauncherIcon(app, option)
                                    ArcWidgetUpdater.refreshAll(app)
                                    val themeNote = option.pairedTheme?.let { " + ${it.title} theme" } ?: ""
                                    toast("Applied ${option.title} icon$themeNote")
                                }
                            },
                            onApplyRingtoneToAll = { uri, title ->
                                scope.launch {
                                    app.repository.applyRingtoneToAllTasks(uri, title)
                                    toast("Applied $title to all tasks")
                                }
                            },
                            onSaveApiKey = { key -> app.preferences.saveEncryptedApiKey(key) },
                            onClearApiKey = {
                                app.preferences.clearEncryptedApiKey()
                                toast("Encrypted API key cleared")
                            },
                            onClearAllData = {
                                scope.launch {
                                    tasks.forEach { app.alarmScheduler.cancelTaskAlarm(it.id) }
                                    app.preferences.clearEncryptedApiKey()
                                    app.repository.clearAllLocalData()
                                    app.preferences.update { it.copy(onboardingCompleted = true) }
                                    ArcWidgetUpdater.refreshAll(app)
                                    toast("All local data cleared permanently")
                                }
                            },
                            onOpenQuickLauncher = { showQuickLauncherSheet = true },
                            onOpenFeatureTour = {
                                onboardingStep = 0
                                showOnboardingTour = true
                            },
                            onBack = { route = AppRoute.Tab(currentTab) },
                            onToast = ::toast
                        )
                    }
                }
            }
        }

        // Paper-pop confetti celebration overlay
        ConfettiOverlay(controller = confetti)

        // Live & Seasonal ambient overlays (driven automatically by Live Theme weather/season OR pinned seasonal themes)
        when (LiveWeatherService.resolveAmbientEffect(settings, currentHour)) {
            LiveAmbientEffect.WINTER_SNOW -> ChristmasSnowAndSantaOverlay(modifier = Modifier.fillMaxSize())
            LiveAmbientEffect.MONSOON_RAIN -> MonsoonRainOverlay(modifier = Modifier.fillMaxSize())
            LiveAmbientEffect.AUTUMN_LEAVES -> AutumnLeavesOverlay(modifier = Modifier.fillMaxSize())
            LiveAmbientEffect.SPRING_PETALS -> SpringPetalsOverlay(modifier = Modifier.fillMaxSize())
            LiveAmbientEffect.SUMMER_FIREFLIES -> SummerFirefliesOverlay(modifier = Modifier.fillMaxSize())
            LiveAmbientEffect.NONE -> Unit
        }

        // Updates Notification Corner Bottom Sheet
        if (showUpdatesSheet) {
            UpdatesNotificationBottomSheet(
                notes = mergedUpdateNotes,
                seenIds = settings.seenUpdateIds,
                liveUpdate = liveUpdateInfo,
                isDownloadingUpdate = isDownloadingUpdate,
                downloadProgress = downloadProgress,
                onDismiss = { showUpdatesSheet = false },
                onMarkOneRead = { noteId ->
                    app.preferences.update { cur ->
                        cur.copy(seenUpdateIds = cur.seenUpdateIds + noteId)
                    }
                },
                onMarkAllRead = {
                    app.preferences.update { cur ->
                        cur.copy(seenUpdateIds = cur.seenUpdateIds + mergedUpdateNotes.map { it.id })
                    }
                    toast("All update notes marked read")
                },
                onStartInPlaceUpdate = { info ->
                    val url = info.apkDownloadUrl
                    if (url.isNullOrBlank()) {
                        toast("No APK found on release ${info.latestTag}")
                    } else if (!AppUpdater.canRequestPackageInstalls(app)) {
                        toast("Allow GTask to install app updates, then tap Update now again")
                        AppUpdater.installPermissionIntent(app)?.let { intent ->
                            runCatching { app.startActivity(intent) }
                        }
                    } else if (!isDownloadingUpdate) {
                        isDownloadingUpdate = true
                        downloadProgress = 0
                        scope.launch {
                            val result = AppUpdater.downloadApk(
                                context = app,
                                apkUrl = url,
                                versionTag = info.latestTag,
                                onProgress = { pct -> downloadProgress = pct }
                            )
                            isDownloadingUpdate = false
                            result.onSuccess { apkFile ->
                                showUpdatesSheet = false
                                val ok = AppUpdater.launchInPlaceInstaller(app, apkFile)
                                if (!ok) toast("Could not launch Android installer")
                            }.onFailure { err ->
                                toast(err.message ?: "Update download failed")
                            }
                        }
                    }
                }
            )
        }

        // Feature #6: 1-Tap Quick Actions Command Sheet
        if (showQuickLauncherSheet) {
            val openDoubtsCnt = doubts.count { !it.resolved }
            ModalBottomSheet(
                onDismissRequest = { showQuickLauncherSheet = false },
                containerColor = p.card
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .padding(bottom = 26.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("QUICK LAUNCHER", color = p.acc, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp)
                    Text("⚡ Jump anywhere in 1 tap", color = p.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(2.dp))
                    val actions: List<Triple<String, String, () -> Unit>> = listOf(
                        Triple("🎯 Start Focus Session", "Open Flip-to-Focus Dial, Music Island & Distraction Log") {
                            currentTab = MainTab.FOCUS
                            route = AppRoute.Tab(MainTab.FOCUS)
                        },
                        Triple("➕ Add New Task", "Schedule a timestamped study block or alarm") {
                            currentTab = MainTab.TODAY
                            route = AppRoute.Tab(MainTab.TODAY)
                            autoOpenQuickAdd = true
                        },
                        Triple("☀️ 2-Min Morning Ritual", "Handle carryovers & fit blocks around your routine") {
                            currentTab = MainTab.TODAY
                            route = AppRoute.Tab(MainTab.TODAY)
                            autoOpenMorningRitual = true
                        },
                        Triple("❓ Doubts Inbox${if (openDoubtsCnt > 0) " ($openDoubtsCnt open)" else ""}", "Review parked study questions on Focus tab") {
                            currentTab = MainTab.FOCUS
                            route = AppRoute.Tab(MainTab.FOCUS)
                        },
                        Triple("🛡️ Streak Freeze Shields (${shieldStatus.availableShields}/${shieldStatus.maxHeld})", "Check shield progress, auto-protect slips & crests") {
                            route = AppRoute.Streak
                        },
                        Triple("📷 Offline Sync & Settings", "Quick-Beam QR code, themes, widgets & Smart Nudge") {
                            route = AppRoute.Settings
                        },
                        Triple("✨ 30-Sec Feature Tour", "Interactive walkthrough of Focus, Roadmaps & Shields") {
                            onboardingStep = 0
                            showOnboardingTour = true
                        }
                    )
                    actions.forEach { (title, sub, run) ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(13.dp))
                                .clickable {
                                    showQuickLauncherSheet = false
                                    run()
                                },
                            color = p.bg,
                            shape = RoundedCornerShape(13.dp),
                            border = BorderStroke(1.dp, p.line)
                        ) {
                            Row(
                                Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(title, color = p.ink, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                    Text(sub, color = p.mute, fontSize = 11.5.sp)
                                }
                                Text("›", color = p.mute, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text(
                        "Tip: Long-press the GTask home-screen icon anytime for Android App Shortcuts.",
                        color = p.mute,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        // Feature #10: First-Run / On-Demand 3-Screen Interactive Onboarding Tour
        if (showOnboardingTour) {
            val step = onboardingStep.coerceIn(0, 2)
            data class TourSlide(val tag: String, val icon: String, val title: String, val desc: String, val bullets: List<String>)
            val slides = listOf(
                TourSlide(
                    tag = "STEP 1 OF 3 · DEEP FOCUS & FLOW",
                    icon = "🎯",
                    title = "Flip to Focus, Music Island & Doubts Inbox",
                    desc = "Start any study block in the OLED Focus Dial. Flip your phone face-down to start the timer, silence distractions & cap volume automatically.",
                    bullets = listOf(
                        "🎵 Live Dynamic Music Island shows song title & album art",
                        "⚡ 1-tap 'Got distracted' logger tracks Focus Purity & worst hours",
                        "📝 Post-Focus reflection parks tough questions in your Doubts Inbox"
                    )
                ),
                TourSlide(
                    tag = "STEP 2 OF 3 · SMART COURSE & HUMAN SCHEDULING",
                    icon = "☀️",
                    title = "Course Expiry Forecast & Routine Auto-Fit",
                    desc = "Import any Markdown/.docx/PDF syllabus and pin your course expiry date — GTask forecasts your exact finish date and daily lecture pace.",
                    bullets = listOf(
                        "🕒 Save fixed Life Blocks (Sleep, Meals, Night Writing, YouTube) once",
                        "☀️ 2-Minute Morning Ritual places study blocks into real free slots",
                        "🧠 Smart Habit Nudge reminds you 5m early & stays silent in Quiet Hours"
                    )
                ),
                TourSlide(
                    tag = "STEP 3 OF 3 · OFFLINE PRIVACY, SHIELDS & WIDGETS",
                    icon = "🛡️",
                    title = "100% Local-First, QR Sync, 5 HD Widgets & Shields",
                    desc = "Zero accounts, zero cloud servers, zero tracking. Everything stays private on your phone with 5.5s Undo on bulk or delete actions.",
                    bullets = listOf(
                        "📷 Quick-Beam QR Sync moves plans, tasks & streaks Phone ↔ Laptop offline",
                        "🛡️ Earn 1 Streak Freeze Shield every 7 active days to protect 1-day slips",
                        "📱 Pin 5 crisp theme-synced Home Widgets + long-press icon for Quick Shortcuts"
                    )
                )
            )
            val cur = slides[step]
            val finishTour = {
                app.preferences.update { it.copy(onboardingCompleted = true) }
                showOnboardingTour = false
            }
            AlertDialog(
                onDismissRequest = finishTour,
                containerColor = p.card,
                title = {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = p.accSoft, shape = RoundedCornerShape(999.dp)) {
                            Text(
                                cur.tag,
                                color = p.acc,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                        TextButton(onClick = finishTour) {
                            Text("Skip", color = p.mute, fontSize = 12.sp)
                        }
                    }
                },
                text = {
                    Column(
                        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = p.bg,
                            shape = RoundedCornerShape(15.dp),
                            border = BorderStroke(1.dp, p.line),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(p.accSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(cur.icon, fontSize = 22.sp)
                                }
                                Text(cur.title, color = p.ink, fontSize = 17.5.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 22.sp)
                                Text(cur.desc, color = p.mute, fontSize = 12.5.sp, lineHeight = 18.sp)
                                HorizontalDivider(color = p.line)
                                cur.bullets.forEach { b ->
                                    Text(b, color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, lineHeight = 17.sp)
                                }
                            }
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(3) { i ->
                                Box(
                                    Modifier
                                        .padding(horizontal = 3.dp)
                                        .height(7.dp)
                                        .width(if (i == step) 22.dp else 7.dp)
                                        .clip(CircleShape)
                                        .background(if (i == step) p.acc else p.line)
                                        .clickable { onboardingStep = i }
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (step < 2) onboardingStep = step + 1 else finishTour()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = p.acc, contentColor = Color.White)
                    ) {
                        Text(if (step < 2) "Next →" else "Start Using GTask ✨", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    if (step > 0) {
                        OutlinedButton(
                            onClick = { onboardingStep = step - 1 },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, p.line)
                        ) {
                            Text("Back", color = p.ink)
                        }
                    }
                }
            )
        }
    }
}

private fun applyLauncherIcon(context: Context, option: AppIconOption) {
    runCatching {
        val pm = context.packageManager
        val pkg = context.packageName
        val targetEnable = ComponentName(pkg, "$pkg.${option.aliasClassName}")

        // Enable target launcher alias first so Android always has an active launcher entry
        pm.setComponentEnabledSetting(
            targetEnable,
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )
        AppIconOption.entries.forEach { other ->
            if (other != option) {
                pm.setComponentEnabledSetting(
                    ComponentName(pkg, "$pkg.${other.aliasClassName}"),
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
            }
        }
    }
}

@Composable
private fun ArcBottomBar(
    currentTab: MainTab,
    onSelect: (MainTab) -> Unit
) {
    val p = LocalArcPalette.current
    Column(
        Modifier
            .fillMaxWidth()
            .background(p.card)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = p.line)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            val items: List<Pair<MainTab, ImageVector>> = listOf(
                MainTab.TODAY to Icons.Outlined.CheckCircle,
                MainTab.PLANS to Icons.Outlined.Map,
                MainTab.FOCUS to Icons.Outlined.Timer,
                MainTab.STATS to Icons.Outlined.BarChart
            )
            items.forEach { (tab, icon) ->
                val active = tab == currentTab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelect(tab) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label,
                        tint = if (active) p.acc else p.mute,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = tab.label,
                        color = if (active) p.acc else p.mute,
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}
