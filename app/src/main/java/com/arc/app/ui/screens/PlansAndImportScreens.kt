package com.arc.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arc.app.ArcApplication
import com.arc.app.domain.ArcTask
import com.arc.app.domain.ParsedDayDraft
import com.arc.app.domain.ParsedMonthDraft
import com.arc.app.domain.ParsedRoadmapDraft
import com.arc.app.domain.ParsedWeekDraft
import com.arc.app.domain.RoadmapPlan
import com.arc.app.security.SafeUriLauncher
import com.arc.app.ui.components.ArcCard
import com.arc.app.ui.components.GuidePillButton
import com.arc.app.ui.components.NotificationCornerBellButton
import com.arc.app.ui.components.SectionLabel
import com.arc.app.ui.components.WavyProgressBar
import com.arc.app.ui.theme.LocalArcPalette
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun PlansScreen(
    plans: List<RoadmapPlan>,
    tasks: List<ArcTask> = emptyList(),
    onOpenPlan: (Long) -> Unit,
    onBumpPlanLecture: (planId: Long, delta: Int) -> Unit = { _, _ -> },
    onNewPlan: () -> Unit,
    unreadUpdatesCount: Int = 0,
    isUpdatesOpen: Boolean = false,
    onOpenUpdates: () -> Unit = {},
    onOpenGuide: () -> Unit = {},
    onOpenSettings: () -> Unit
) {
    val p = LocalArcPalette.current
    val todayEpoch = LocalDate.now().toEpochDay()
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(p.screenBg),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Courses & Plans", color = p.ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("Turn any syllabus or topic list into daily tasks", color = p.mute, fontSize = 13.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    GuidePillButton(onClick = onOpenGuide)
                    NotificationCornerBellButton(
                        unreadCount = unreadUpdatesCount,
                        isOpen = isUpdatesOpen,
                        onClick = onOpenUpdates
                    )
                    IconButton(onClick = onOpenSettings) { Icon(Icons.Outlined.Settings, "Settings", tint = p.mute) }
                }
            }
        }

        if (plans.isEmpty()) {
            item {
                ArcCard {
                    Text("No plans yet", color = p.ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text("Import a .docx, .pdf, .md, or .txt schedule, paste text, or start blank.", color = p.mute, fontSize = 13.5.sp)
                }
            }
        } else {
            items(plans.size) { idx ->
                val plan = plans[idx]
                val pTasks = tasks.filter { it.planId == plan.id }
                val pct = if (pTasks.isNotEmpty()) (pTasks.count { it.isDone } * 100 / pTasks.size) else plan.progressPct
                ArcCard(onClick = { onOpenPlan(plan.id) }) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text(plan.title, color = p.ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                "Starts ${plan.startDate.format(DateTimeFormatter.ofPattern("MMM d"))} · ${plan.sourceLabel}",
                                color = p.mute,
                                fontSize = 12.sp
                            )
                        }
                        Surface(
                            color = if (plan.isActive) p.okSoft else p.line,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                if (plan.isActive) "In use" else "Archived",
                                color = if (plan.isActive) p.ok else p.mute,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    WavyProgressBar(
                        progress = pct / 100f,
                        color = if (pct >= 100) p.ok else p.acc
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("$pct% done", color = p.mute, fontSize = 12.sp)
                        val targetEp = plan.targetEndEpochDay
                        if (targetEp != null) {
                            val rawDiff = (targetEp - todayEpoch).toInt()
                            val rem = pTasks.count { !it.isDone }
                            when {
                                rem == 0 -> Text("✓ Complete", color = p.ok, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                rawDiff < 0 -> Text("⚠ Expired ${-rawDiff}d ago", color = p.warn, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                rawDiff == 0 -> Text("⚡ Due today ($rem left)", color = p.warn, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                else -> {
                                    val rate = String.format(java.util.Locale.US, "%.1f", rem.toFloat() / rawDiff.toFloat())
                                    Text("🎯 ${rawDiff}d left · $rate/day", color = p.acc, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        } else {
                            Text("${plan.months.size} month${if (plan.months.size == 1) "" else "s"} · ${plan.totalDays} days", color = p.mute, fontSize = 12.sp)
                        }
                    }
                    val lec = plan.computeLectureForecast(todayEpoch)
                    if (lec != null) {
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = p.line)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "🎓 Lecture ${lec.done} of ${lec.total} (${lec.pct}%)",
                                color = p.ink,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (lec.remaining > 0) {
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable { onBumpPlanLecture(plan.id, 1) },
                                    color = p.accSoft,
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        "+1 Lecture",
                                        color = p.acc,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        val fCol = when (lec.statusKind) {
                            "behind" -> p.warn
                            "ahead", "done" -> p.ok
                            else -> p.acc
                        }
                        Text(lec.headline, color = fCol, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        item {
            Button(
                onClick = onNewPlan,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.accSoft, contentColor = p.acc)
            ) {
                Text("+ New plan", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
fun PlanDetailScreen(
    plan: RoadmapPlan?,
    planTasks: List<ArcTask> = emptyList(),
    onBack: () -> Unit,
    onSetActive: (Long) -> Unit,
    onSetTargetDeadline: (Long?) -> Unit = {},
    onBumpLectures: (delta: Int) -> Unit = {},
    onSaveLectures: (completed: Int, total: Int) -> Unit = { _, _ -> },
    onShiftPlanOneDay: () -> Unit = {},
    onSpreadPlanOverdue: () -> Unit = {},
    onOpenStoryCard: (RoadmapPlan) -> Unit = {},
    onDelete: (Long) -> Unit,
    onToggleGoal: (Long, Boolean) -> Unit,
    onToggleCheck: (Long, Boolean) -> Unit,
    onToast: (String) -> Unit
) {
    val p = LocalArcPalette.current
    val ctx = LocalContext.current
    var menuOpen by remember { mutableStateOf(false) }
    val todayEpoch = LocalDate.now().toEpochDay()

    if (plan == null) {
        Box(Modifier.fillMaxSize().background(p.bg), contentAlignment = Alignment.Center) {
            TextButton(onClick = onBack) { Text("Plan not found · Go back", color = p.acc) }
        }
        return
    }

    Column(Modifier.fillMaxSize().background(p.bg)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back", tint = p.ink) }
            Text(plan.title, color = p.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Box {
                IconButton(onClick = { menuOpen = true }) { Icon(Icons.Outlined.MoreVert, "More", tint = p.ink) }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(text = { Text("Set as plan in use") }, onClick = { menuOpen = false; onSetActive(plan.id) })
                    DropdownMenuItem(text = { Text("Delete plan") }, onClick = { menuOpen = false; onDelete(plan.id); onBack() })
                }
            }
        }

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val livePct = if (planTasks.isNotEmpty()) (planTasks.count { it.isDone } * 100 / planTasks.size) else plan.progressPct
            val remBlocks = planTasks.count { !it.isDone }
            val overdueCount = planTasks.count { !it.isDone && it.dueEpochDay < todayEpoch }

            // Unified Course Progress & Pace Card (merges 3 stacked cards into 1 calm dashboard + collapsible options)
            var doneLecInput by remember(plan.id, plan.completedLectures) { mutableStateOf(plan.completedLectures.toString()) }
            var totalLecInput by remember(plan.id, plan.totalLectures) { mutableStateOf(if (plan.totalLectures > 0) plan.totalLectures.toString() else "") }
            var showAdjustDrawer by remember(plan.id) { mutableStateOf(false) }
            val lecForecast = plan.computeLectureForecast(todayEpoch)

            ArcCard(padding = 14.dp) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "$livePct% done (${planTasks.count { it.isDone }}/${planTasks.size.coerceAtLeast(plan.totalDays)} days)",
                        color = p.ink,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (plan.isActive) "Active Course" else "Saved",
                        color = if (plan.isActive) p.ok else p.mute,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(10.dp))
                WavyProgressBar(progress = livePct / 100f, color = if (livePct >= 100) p.ok else p.acc)
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val targetEpSummary = plan.targetEndEpochDay
                    val paceText = if (targetEpSummary != null) {
                        val diff = (targetEpSummary - todayEpoch).toInt()
                        val targetFmt = LocalDate.ofEpochDay(targetEpSummary).format(DateTimeFormatter.ofPattern("MMM d"))
                        when {
                            remBlocks == 0 -> "✓ Finished ahead of $targetFmt"
                            diff < 0 -> "⚠ Target $targetFmt passed ($remBlocks left)"
                            diff == 0 -> "⚡ Target is Today ($remBlocks left)"
                            else -> "Finish by $targetFmt · ~${String.format(java.util.Locale.US, "%.1f", remBlocks.toFloat() / diff.toFloat())}/day"
                        }
                    } else {
                        "Started ${plan.startDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))}"
                    }
                    Text(paceText, color = p.mute, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onOpenStoryCard(plan) },
                        color = p.accSoft,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            "📸 Share Story",
                            color = p.acc,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                if (lecForecast != null) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = p.bg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, p.line),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(11.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "🎓 Video Lectures: ${lecForecast.done} of ${lecForecast.total} (${lecForecast.pct}%)",
                                    color = p.ink,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Surface(
                                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(enabled = plan.completedLectures > 0) { onBumpLectures(-1) },
                                        color = p.card,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, p.line)
                                    ) {
                                        Text("−1", color = p.ink, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                    }
                                    Surface(
                                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(enabled = plan.completedLectures < plan.totalLectures) { onBumpLectures(1) },
                                        color = p.acc,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("+1 Watched", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.height(7.dp))
                            WavyProgressBar(progress = lecForecast.pct / 100f, color = if (lecForecast.pct >= 100) p.ok else p.acc)
                            Spacer(Modifier.height(5.dp))
                            val fCol = when (lecForecast.statusKind) {
                                "behind" -> p.warn
                                "ahead", "done" -> p.ok
                                else -> p.acc
                            }
                            Text(lecForecast.headline, color = fCol, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showAdjustDrawer = !showAdjustDrawer },
                    color = p.bg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, p.line)
                ) {
                    Row(
                        Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "⚙️ Adjust Target Date, Video Lectures, or Catch Up",
                            color = p.ink,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            if (showAdjustDrawer) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = null,
                            tint = p.acc
                        )
                    }
                }

                AnimatedVisibility(showAdjustDrawer) {
                    Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // 1. Video Lecture Tracker
                        Column {
                            Text("1. Track Video Lectures (Optional)", color = p.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Enter watched & total lectures to see if you'll finish before course access expires.", color = p.mute, fontSize = 11.5.sp)
                            Spacer(Modifier.height(6.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = doneLecInput,
                                    onValueChange = { doneLecInput = it.filter { ch -> ch.isDigit() }.take(4) },
                                    label = { Text("Watched", fontSize = 11.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(11.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = totalLecInput,
                                    onValueChange = { totalLecInput = it.filter { ch -> ch.isDigit() }.take(4) },
                                    label = { Text("Total (e.g. 92)", fontSize = 11.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(11.dp),
                                    modifier = Modifier.weight(1.2f)
                                )
                                Button(
                                    onClick = {
                                        val tot = totalLecInput.toIntOrNull() ?: 0
                                        val dn = doneLecInput.toIntOrNull() ?: 0
                                        onSaveLectures(dn, tot)
                                    },
                                    shape = RoundedCornerShape(11.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = p.accSoft, contentColor = p.acc),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Save", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                }
                            }
                        }

                        HorizontalDivider(color = p.line)

                        // 2. Target Finish Date
                        Column {
                            Text("2. Course Expiry or Target Date", color = p.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            val targetEp = plan.targetEndEpochDay
                            if (targetEp != null) {
                                val dateFmtStr = LocalDate.ofEpochDay(targetEp).format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
                                Text("Current target: $dateFmtStr ($remBlocks tasks remaining)", color = p.mute, fontSize = 11.5.sp)
                                Spacer(Modifier.height(6.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TextButton(onClick = { onSetTargetDeadline(targetEp - 7L) }) { Text("-7 days", color = p.acc, fontSize = 12.sp) }
                                    TextButton(onClick = { onSetTargetDeadline(targetEp + 7L) }) { Text("+7 days", color = p.acc, fontSize = 12.sp) }
                                    TextButton(onClick = { onSetTargetDeadline(targetEp + 30L) }) { Text("+30 days", color = p.acc, fontSize = 12.sp) }
                                    Spacer(Modifier.weight(1f))
                                    TextButton(onClick = { onSetTargetDeadline(null) }) { Text("Clear", color = p.mute, fontSize = 12.sp) }
                                }
                            } else {
                                Text("Pick when your course or exam ends:", color = p.mute, fontSize = 11.5.sp)
                                Spacer(Modifier.height(6.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    val autoEnd = (planTasks.maxOfOrNull { it.dueEpochDay } ?: (plan.startEpochDay + plan.totalDays.coerceAtLeast(14)))
                                    listOf("Plan End" to autoEnd, "+30d" to (todayEpoch + 30L), "+60d" to (todayEpoch + 60L), "+90d" to (todayEpoch + 90L)).forEach { (lbl, ep) ->
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { onSetTargetDeadline(ep) },
                                            color = p.accSoft,
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text(
                                                lbl,
                                                color = p.acc,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(vertical = 7.dp),
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = p.line)

                        // 3. Gentle Catch-Up
                        Column {
                            Text("3. Fell Behind? Catch Up Gently", color = p.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Move unfinished tasks forward without deleting anything (supports Undo).", color = p.mute, fontSize = 11.5.sp)
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onShiftPlanOneDay,
                                    modifier = Modifier.weight(1f).height(38.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = p.acc, contentColor = Color.White)
                                ) {
                                    Text("Push Tasks +1 Day", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                if (overdueCount > 0) {
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(BorderStroke(1.dp, p.warn.copy(alpha = 0.5f)), RoundedCornerShape(10.dp))
                                            .clickable(onClick = onSpreadPlanOverdue),
                                        color = p.warnSoft,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("Spread $overdueCount Over 3d", color = p.warn, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            plan.months.forEachIndexed { mi, month ->
                var expanded by remember(month.id) { mutableStateOf(mi == 0) }
                ArcCard(padding = 14.dp) {
                    Row(
                        Modifier.fillMaxWidth().clickable { expanded = !expanded },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(month.title, color = p.ink, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                            if (month.objective.isNotBlank()) {
                                Text(month.objective, color = p.mute, fontSize = 12.5.sp)
                            }
                        }
                        Icon(if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, null, tint = p.mute)
                    }

                    AnimatedVisibility(expanded) {
                        Column(Modifier.padding(top = 10.dp)) {
                            month.weeks.forEachIndexed { wi, week ->
                                var wOpen by remember(week.id) { mutableStateOf(wi == 0 && mi == 0) }
                                HorizontalDivider(color = p.line)
                                Row(
                                    Modifier.fillMaxWidth().clickable { wOpen = !wOpen }.padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(week.title, color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    Icon(if (wOpen) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, null, tint = p.mute, modifier = Modifier.size(18.dp))
                                }
                                AnimatedVisibility(wOpen) {
                                    Column(Modifier.padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        week.days.forEach { d ->
                                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                                                Text("Day ${d.dayIndex}", color = p.mute, fontSize = 12.sp, modifier = Modifier.width(44.dp))
                                                Column(Modifier.weight(1f)) {
                                                    Text(
                                                        d.topic,
                                                        color = if (d.done) p.mute else p.ink,
                                                        fontSize = 13.5.sp,
                                                        textDecoration = if (d.done) TextDecoration.LineThrough else TextDecoration.None
                                                    )
                                                    if (d.practice.isNotBlank()) {
                                                        Text("Practice: ${d.practice}", color = p.mute, fontSize = 12.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (month.goals.isNotEmpty()) {
                                HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 8.dp))
                                Text("GOALS · ${month.goals.count { it.done }}/${month.goals.size}", color = p.mute, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                month.goals.forEach { g ->
                                    Row(
                                        Modifier.fillMaxWidth().clickable { onToggleGoal(g.id, !g.done) }.padding(vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        SquareCheck(g.done)
                                        Spacer(Modifier.width(10.dp))
                                        Text(g.title, color = p.ink, fontSize = 13.5.sp)
                                    }
                                }
                            }

                            if (month.checks.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                Text("SELF-CHECK", color = p.mute, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                month.checks.forEach { c ->
                                    Row(
                                        Modifier.fillMaxWidth().clickable { onToggleCheck(c.id, !c.done) }.padding(vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        SquareCheck(c.done)
                                        Spacer(Modifier.width(10.dp))
                                        Text(c.question, color = p.ink, fontSize = 13.5.sp)
                                    }
                                }
                            }

                            if (month.resources.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                Text("LEARNING LINKS (SAFE HTTPS)", color = p.mute, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                month.resources.forEach { r ->
                                    Text(
                                        text = r.title,
                                        color = p.acc,
                                        fontSize = 13.5.sp,
                                        textDecoration = TextDecoration.Underline,
                                        modifier = Modifier.padding(vertical = 4.dp).clickable {
                                            if (!SafeUriLauncher.openSafeWebLink(ctx, r.url)) {
                                                onToast("Blocked unsafe or unsupported link")
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SquareCheck(done: Boolean) {
    val p = LocalArcPalette.current
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(if (done) p.ok else Color.Transparent)
            .border(1.8.dp, if (done) p.ok else p.line, RoundedCornerShape(5.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (done) Icon(Icons.Outlined.Check, null, tint = Color.White, modifier = Modifier.size(13.dp))
    }
}

@Composable
fun NewPlanWizardScreen(
    app: ArcApplication,
    onBack: () -> Unit,
    onPlanCreated: () -> Unit,
    onToast: (String) -> Unit
) {
    val p = LocalArcPalette.current
    val scope = rememberCoroutineScope()
    var step by remember { mutableIntStateOf(1) }
    var isLoading by remember { mutableStateOf(false) }
    var showPaste by remember { mutableStateOf(false) }
    var showManual by remember { mutableStateOf(false) }
    var pastedText by remember { mutableStateOf("") }
    var manualTitle by remember { mutableStateOf("") }
    var manualTopic by remember { mutableStateOf("") }
    var manualPractice by remember { mutableStateOf("") }
    var draft by remember { mutableStateOf<ParsedRoadmapDraft?>(null) }
    var combineOneTask by remember { mutableStateOf(app.preferences.settings.value.combineTopicAndAssignment) }
    var keepSundaysFree by remember { mutableStateOf(true) }
    var startOffsetDays by remember { mutableIntStateOf(0) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isLoading = true; errorMsg = null
            val res = app.documentExtractor.extractFromUri(uri)
            isLoading = false
            res.onSuccess { extracted ->
                draft = app.structureParser.parse(extracted.fileName, extracted.blocks)
                step = 2
            }.onFailure { err ->
                errorMsg = err.message ?: "Could not read file."
            }
        }
    }

    Column(Modifier.fillMaxSize().background(p.bg)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back", tint = p.ink) }
            Text("New plan", color = p.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        // 3-step indicator
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("1. Choose", "2. Check", "3. Start").forEachIndexed { idx, lbl ->
                val active = idx < step
                Column(Modifier.weight(1f)) {
                    Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(99.dp)).background(if (active) p.acc else p.line))
                    Spacer(Modifier.height(4.dp))
                    Text(lbl, color = if (active) p.ink else p.mute, fontSize = 12.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = p.acc)
                    Spacer(Modifier.height(12.dp))
                    Text("Parsing offline on-device…", color = p.mute)
                }
            }
            return
        }

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            errorMsg?.let { err ->
                Surface(color = p.warnSoft, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(err, color = p.warn, fontSize = 13.sp, modifier = Modifier.padding(12.dp))
                }
            }

            when (step) {
                1 -> {
                    ArcCard(onClick = {
                        docPicker.launch(arrayOf(
                            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                            "application/pdf", "text/plain", "text/markdown"
                        ))
                    }) {
                        Text("From a file", color = p.ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text(".docx, .pdf, .txt, or .md. Parsed safely offline on your phone (15 MB max).", color = p.mute, fontSize = 13.sp)
                    }
                    ArcCard(onClick = { showPaste = !showPaste; showManual = false }) {
                        Text("Paste text", color = p.ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text("Copy your study schedule from anywhere and paste it here.", color = p.mute, fontSize = 13.sp)
                        AnimatedVisibility(showPaste) {
                            Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = pastedText,
                                    onValueChange = { pastedText = it },
                                    placeholder = { Text("Month 1: Foundations\nWeek 1: Core\nDay 1: Arrays — 3 problems") },
                                    minLines = 4,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        if (pastedText.isBlank()) { errorMsg = "Paste some schedule text first."; return@Button }
                                        val blocks = app.documentExtractor.extractFromPastedText(pastedText)
                                        draft = app.structureParser.parse("Pasted Plan", blocks)
                                        step = 2
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = p.acc),
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Parse pasted text", color = Color.White) }
                            }
                        }
                    }
                    ArcCard(onClick = { showManual = !showManual; showPaste = false }) {
                        Text("Start blank", color = p.ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text("Create a simple roadmap manually.", color = p.mute, fontSize = 13.sp)
                        AnimatedVisibility(showManual) {
                            Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = manualTitle, onValueChange = { manualTitle = it }, placeholder = { Text("Plan title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = manualTopic, onValueChange = { manualTopic = it }, placeholder = { Text("Day 1 topic") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = manualPractice, onValueChange = { manualPractice = it }, placeholder = { Text("Day 1 practice (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        if (manualTitle.isBlank()) { errorMsg = "Enter a plan title."; return@Button }
                                        draft = ParsedRoadmapDraft(
                                            title = manualTitle.trim(),
                                            sourceLabel = "Typed in",
                                            confidencePct = 100,
                                            months = listOf(
                                                ParsedMonthDraft(
                                                    monthNumber = 1,
                                                    title = "Month 1",
                                                    weeks = listOf(ParsedWeekDraft(1, "Week 1", listOf(ParsedDayDraft(1, manualTopic.ifBlank { "First study session" }, manualPractice))))
                                                )
                                            )
                                        )
                                        step = 2
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = p.acc),
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Continue", color = Color.White) }
                            }
                        }
                    }
                }
                2 -> {
                    val d = draft
                    if (d != null) {
                        val totalWeeks = d.months.sumOf { it.weeks.size }
                        val totalDays = d.months.sumOf { m -> m.weeks.sumOf { it.days.size } }
                        ArcCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("We found", color = p.mute, fontSize = 12.sp)
                                    Text("${d.months.size} mo · $totalWeeks wk · $totalDays days", color = p.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Confidence", color = p.mute, fontSize = 12.sp)
                                    Text("${d.confidencePct}%", color = if (d.confidencePct >= 75) p.ok else p.warn, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        d.months.forEachIndexed { mIdx, m ->
                            ArcCard {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(m.title, color = p.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                    if (m.lowConfidence) {
                                        TextButton(onClick = {
                                            scope.launch {
                                                isLoading = true; errorMsg = null
                                                val s = app.preferences.settings.value
                                                val res = app.aiParserClient.fixMonthWithAi(m, app.preferences.loadEncryptedApiKey(), s.aiEndpointUrl, s.aiModelName)
                                                isLoading = false
                                                res.onSuccess { fixed ->
                                                    val updated = d.months.toMutableList().apply { set(mIdx, fixed) }
                                                    draft = d.copy(months = updated, confidencePct = 92)
                                                    onToast("Month cleaned up with AI")
                                                }.onFailure { err -> errorMsg = err.message }
                                            }
                                        }) {
                                            Text("Fix with AI", color = p.acc, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Text("${m.weeks.size} weeks · ${m.weeks.sumOf { it.days.size }} days · ${m.goals.size} goals", color = p.mute, fontSize = 12.5.sp)
                            }
                        }
                        Button(
                            onClick = { step = 3 },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.acc)
                        ) { Text("Looks good", color = Color.White, fontWeight = FontWeight.SemiBold) }
                    }
                }
                3 -> {
                    val d = draft
                    val startDate = LocalDate.now().plusDays(startOffsetDays.toLong())
                    ArcCard {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Start date", color = p.mute, fontSize = 12.sp)
                                Text(startDate.format(DateTimeFormatter.ofPattern("EEE, MMM d yyyy")), color = p.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(onClick = { startOffsetDays = (startOffsetDays - 1).coerceAtLeast(-30) }) { Text("-1d", color = p.acc) }
                                TextButton(onClick = { startOffsetDays = 0 }) { Text("Today", color = p.mute) }
                                TextButton(onClick = { startOffsetDays = (startOffsetDays + 1).coerceAtMost(90) }) { Text("+1d", color = p.acc) }
                            }
                        }
                    }
                    ArcCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("One task per day", color = p.ink, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
                                Text("Off = topic and practice become 2 separate tasks.", color = p.mute, fontSize = 12.sp)
                            }
                            Switch(checked = combineOneTask, onCheckedChange = { combineOneTask = it })
                        }
                    }
                    ArcCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Keep Sundays free", color = p.ink, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
                                Text("Rest days are skipped when scheduling.", color = p.mute, fontSize = 12.sp)
                            }
                            Switch(checked = keepSundaysFree, onCheckedChange = { keepSundaysFree = it })
                        }
                    }
                    Button(
                        onClick = {
                            if (d != null) {
                                scope.launch {
                                    app.repository.commitParsedRoadmap(d, startDate, combineOneTask, keepSundaysFree)
                                    onToast("Plan scheduled!")
                                    onPlanCreated()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = p.acc)
                    ) { Text("Create plan", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.5.sp) }
                }
            }
        }
    }
}
