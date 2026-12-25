package com.arc.app.ui.screens

import android.view.KeyEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arc.app.domain.ArcTask
import com.arc.app.domain.StudyDoubt
import com.arc.app.domain.StudySession
import com.arc.app.service.CompletedFocusSummary
import com.arc.app.service.FocusPhase
import com.arc.app.service.FocusUiState
import com.arc.app.service.NowPlayingState
import kotlinx.coroutines.delay
import com.arc.app.ui.components.ArcCard
import com.arc.app.ui.components.GuidePillButton
import com.arc.app.ui.components.NotificationCornerBellButton
import com.arc.app.ui.components.HighContrastChip
import com.arc.app.ui.components.SectionLabel
import com.arc.app.ui.components.formatDuration
import com.arc.app.ui.theme.LocalArcPalette
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusScreen(
    focusState: FocusUiState,
    nowPlaying: NowPlayingState,
    todayOpenTasks: List<ArcTask>,
    todaySessions: List<StudySession>,
    doubts: List<StudyDoubt> = emptyList(),
    pendingReflection: CompletedFocusSummary? = null,
    onDismissReflection: () -> Unit = {},
    onSaveReflection: (sessionId: Long, note: String, doubtLines: List<String>, subject: String) -> Unit = { _, _, _, _ -> },
    onLogDistraction: (trigger: String) -> Unit = {},
    onAddDoubt: (question: String, subject: String) -> Unit = { _, _ -> },
    onToggleDoubt: (StudyDoubt) -> Unit = {},
    onDoubtToTask: (StudyDoubt) -> Unit = {},
    onDeleteDoubt: (Long) -> Unit = {},
    onUpdateDraft: (title: String, subject: String, taskId: Long?, silence: Boolean, vibrate: Boolean, capVol: Boolean, capPct: Int) -> Unit,
    onUpdateIntervalMinutes: (Int) -> Unit = {},
    onArmSession: () -> Unit,
    onManualFlipDown: () -> Unit,
    onManualPickUp: () -> Unit,
    onFinishAndSave: (markDone: Boolean) -> Unit,
    onDiscard: () -> Unit,
    onRefreshNowPlaying: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipPrev: () -> Unit,
    onSkipNext: () -> Unit,
    onGrantMediaAccess: () -> Unit,
    onLaunchMusicApp: (pkg: String, label: String) -> Unit,
    unreadUpdatesCount: Int = 0,
    isUpdatesOpen: Boolean = false,
    onOpenUpdates: () -> Unit = {},
    onOpenGuide: () -> Unit = {},
    onOpenSettings: () -> Unit
) {
    val p = LocalArcPalette.current
    if (focusState.phase == FocusPhase.SETUP) {
        FocusSetupView(
            state = focusState,
            todayOpenTasks = todayOpenTasks,
            todaySessions = todaySessions,
            doubts = doubts,
            onAddDoubt = onAddDoubt,
            onToggleDoubt = onToggleDoubt,
            onDoubtToTask = onDoubtToTask,
            onDeleteDoubt = onDeleteDoubt,
            onUpdateDraft = onUpdateDraft,
            onUpdateIntervalMinutes = onUpdateIntervalMinutes,
            onArmSession = onArmSession,
            onLaunchMusicApp = onLaunchMusicApp,
            unreadUpdatesCount = unreadUpdatesCount,
            isUpdatesOpen = isUpdatesOpen,
            onOpenUpdates = onOpenUpdates,
            onOpenGuide = onOpenGuide,
            onOpenSettings = onOpenSettings
        )
    } else {
        FocusOledDialView(
            state = focusState,
            nowPlaying = nowPlaying,
            onLogDistraction = onLogDistraction,
            onManualFlipDown = onManualFlipDown,
            onManualPickUp = onManualPickUp,
            onFinishAndSave = onFinishAndSave,
            onDiscard = onDiscard,
            onRefreshNowPlaying = onRefreshNowPlaying,
            onTogglePlayPause = onTogglePlayPause,
            onSkipPrev = onSkipPrev,
            onSkipNext = onSkipNext,
            onGrantMediaAccess = onGrantMediaAccess,
            onLaunchMusicApp = onLaunchMusicApp
        )
    }

    if (pendingReflection != null) {
        ModalBottomSheet(onDismissRequest = onDismissReflection, containerColor = p.card) {
            var noteText by remember(pendingReflection.sessionId) { mutableStateOf("") }
            var doubtsText by remember(pendingReflection.sessionId) { mutableStateOf("") }
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "SESSION SAVED · ${formatDuration(pendingReflection.durationSeconds).uppercase()}",
                    color = p.ok,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Text("📝 Quick Focus Reflection", color = p.ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(
                    "${pendingReflection.title} (${pendingReflection.subject})" +
                        if (pendingReflection.distractionCount > 0) " · ⚡ ${pendingReflection.distractionCount} distraction${if (pendingReflection.distractionCount == 1) "" else "s"}"
                        else " · ✦ Zero distractions",
                    color = p.mute,
                    fontSize = 12.5.sp
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("What did you cover?") },
                    placeholder = { Text("e.g. Finished Lecture 15 + 3 BFS problems") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = doubtsText,
                    onValueChange = { doubtsText = it },
                    label = { Text("Any doubts to revisit? (one per line)") },
                    placeholder = { Text("Goes straight to your Doubts Inbox") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onDismissReflection,
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(13.dp)
                    ) { Text("Skip", color = p.mute) }
                    Button(
                        onClick = {
                            val lines = doubtsText.lines().map { it.trim() }.filter { it.isNotEmpty() }
                            onSaveReflection(pendingReflection.sessionId, noteText.trim(), lines, pendingReflection.subject)
                        },
                        modifier = Modifier.weight(1.6f).height(46.dp),
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = p.acc, contentColor = Color.White)
                    ) { Text("Save Notes & Doubts", fontWeight = FontWeight.Bold) }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun FocusSetupView(
    state: FocusUiState,
    todayOpenTasks: List<ArcTask>,
    todaySessions: List<StudySession>,
    doubts: List<StudyDoubt> = emptyList(),
    onAddDoubt: (String, String) -> Unit = { _, _ -> },
    onToggleDoubt: (StudyDoubt) -> Unit = {},
    onDoubtToTask: (StudyDoubt) -> Unit = {},
    onDeleteDoubt: (Long) -> Unit = {},
    onUpdateDraft: (String, String, Long?, Boolean, Boolean, Boolean, Int) -> Unit,
    onUpdateIntervalMinutes: (Int) -> Unit = {},
    onArmSession: () -> Unit,
    onLaunchMusicApp: (String, String) -> Unit,
    unreadUpdatesCount: Int = 0,
    isUpdatesOpen: Boolean = false,
    onOpenUpdates: () -> Unit = {},
    onOpenGuide: () -> Unit = {},
    onOpenSettings: () -> Unit
) {
    val p = LocalArcPalette.current
    val totalSecs = todaySessions.sumOf { it.durationSeconds }
    val timeFmt = DateTimeFormatter.ofPattern("HH:mm")
    var showTimerOptions by remember { mutableStateOf(false) }
    var activePanel by remember { mutableStateOf("doubts") } // "music" | "doubts" | "sessions"
    var showResolvedDoubts by remember { mutableStateOf(false) }
    var newDoubtQ by remember { mutableStateOf("") }
    var newDoubtSubj by remember { mutableStateOf(state.subject.takeIf { it != "Focus" && it.isNotBlank() } ?: "Study") }
    val openDoubts = remember(doubts) { doubts.filter { !it.resolved } }
    val resolvedDoubts = remember(doubts) { doubts.filter { it.resolved } }
    val visibleDoubts = if (showResolvedDoubts) resolvedDoubts else openDoubts
    val dayFmt = DateTimeFormatter.ofPattern("MMM d")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(p.screenBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Focus Timer", color = p.ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("Place phone face-down to start — counts up without countdown stress", color = p.mute, fontSize = 12.5.sp)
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

        // Primary Card: Start a Study Session
        ArcCard(padding = 14.dp) {
            Text("🎯 Start a Study Session", color = p.ink, fontSize = 16.5.sp, fontWeight = FontWeight.Bold)
            Text("Type what you're studying or tap one of today's tasks below.", color = p.mute, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = state.title,
                onValueChange = { onUpdateDraft(it, "Focus", null, state.silenceNotifications, state.vibrateOnFlip, state.capMusicVolume, state.volumeCapPercent) },
                placeholder = { Text("What are you studying? (e.g. Chapter 3 Notes)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (todayOpenTasks.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text("OR PICK FROM TODAY'S TASKS", color = p.mute, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
                Spacer(Modifier.height(6.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    todayOpenTasks.forEach { t ->
                        HighContrastChip(
                            text = t.title,
                            selected = state.taskId == t.id,
                            onClick = { onUpdateDraft(t.title, t.subject, t.id, state.silenceNotifications, state.vibrateOnFlip, state.capMusicVolume, state.volumeCapPercent) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onArmSession,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.acc)
            ) {
                Text("▶ Start Focus Timer (Flip Phone)", color = Color.White, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(10.dp))
            val prefSummary = buildString {
                append(if (state.silenceNotifications) "Silent" else "Alerts on")
                append(if (state.vibrateOnFlip) " · Flip buzz" else "")
                if (state.intervalBuzzMinutes > 0) append(" · ${state.intervalBuzzMinutes}m nudge")
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showTimerOptions = !showTimerOptions },
                color = p.bg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, p.line)
            ) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⚙️ Timer Options", color = p.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "$prefSummary ${if (showTimerOptions) "▴" else "▾"}",
                        color = p.acc,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            AnimatedVisibility(showTimerOptions) {
                Column(Modifier.padding(top = 10.dp)) {
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Silence notifications", color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("Calls still ring while face-down", color = p.mute, fontSize = 11.5.sp)
                        }
                        Switch(
                            checked = state.silenceNotifications,
                            onCheckedChange = { onUpdateDraft(state.title, state.subject, state.taskId, it, state.vibrateOnFlip, state.capMusicVolume, state.volumeCapPercent) }
                        )
                    }
                    HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 4.dp))
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Vibrate on flip", color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("1 buzz face-down · 2 buzzes face-up", color = p.mute, fontSize = 11.5.sp)
                        }
                        Switch(
                            checked = state.vibrateOnFlip,
                            onCheckedChange = { onUpdateDraft(state.title, state.subject, state.taskId, state.silenceNotifications, it, state.capMusicVolume, state.volumeCapPercent) }
                        )
                    }
                    HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 4.dp))
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Cap music volume while studying", color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("Keeps music soft (${state.volumeCapPercent}%) & restores after", color = p.mute, fontSize = 11.5.sp)
                        }
                        Switch(
                            checked = state.capMusicVolume,
                            onCheckedChange = { onUpdateDraft(state.title, state.subject, state.taskId, state.silenceNotifications, state.vibrateOnFlip, it, state.volumeCapPercent) }
                        )
                    }
                    if (state.capMusicVolume) {
                        Spacer(Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(30, 35, 40).forEach { pct ->
                                HighContrastChip(
                                    text = "Max $pct%",
                                    selected = state.volumeCapPercent == pct,
                                    onClick = { onUpdateDraft(state.title, state.subject, state.taskId, state.silenceNotifications, state.vibrateOnFlip, true, pct) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 8.dp))
                    Text("Optional stretch reminder buzz", color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text(
                        if (state.intervalBuzzMinutes == 0) "Off · pure count-up timer"
                        else "Gentle buzz every ${state.intervalBuzzMinutes}m without pausing timer",
                        color = if (state.intervalBuzzMinutes == 0) p.mute else p.ok,
                        fontSize = 11.5.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0 to "Off", 25 to "25m", 45 to "45m", 50 to "50m", 60 to "60m").forEach { (mins, lbl) ->
                            HighContrastChip(
                                text = lbl,
                                selected = state.intervalBuzzMinutes == mins,
                                onClick = { onUpdateIntervalMinutes(mins) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Clean 3-Tab Companion Switcher: Doubts | Music | Today's Sessions
        ArcCard(padding = 13.dp) {
            Surface(
                color = p.bg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, p.line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(
                        "doubts" to "❓ Doubts (${openDoubts.size})",
                        "music" to "🎵 Music",
                        "sessions" to "🕒 Today (${formatDuration(totalSecs)})"
                    ).forEach { (key, lbl) ->
                        val on = activePanel == key
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .clickable { activePanel = key },
                            color = if (on) p.card else Color.Transparent,
                            shape = RoundedCornerShape(9.dp),
                            border = if (on) BorderStroke(1.dp, p.line) else null
                        ) {
                            Text(
                                lbl,
                                color = if (on) p.acc else p.mute,
                                fontSize = 11.5.sp,
                                fontWeight = if (on) FontWeight.Bold else FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            when (activePanel) {
                "music" -> {
                    Text("Background Study Music", color = p.ink, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Open your favorite music app below — once playing, GTask shows the live song & cover right inside the Focus timer.",
                        color = p.mute,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onLaunchMusicApp("com.spotify.music", "Spotify") },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, p.line)
                        ) { Text("Open Spotify ↗", color = p.ink, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold) }
                        OutlinedButton(
                            onClick = { onLaunchMusicApp("com.google.android.apps.youtube.music", "YouTube Music") },
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, p.line)
                        ) { Text("Open YT Music ↗", color = p.ink, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold) }
                    }
                }

                "sessions" -> {
                    Text("Today's Completed Sessions", color = p.ink, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    if (todaySessions.isEmpty()) {
                        Text("No sessions logged today yet. Start the Focus Timer above when you begin studying!", color = p.mute, fontSize = 12.5.sp, modifier = Modifier.padding(vertical = 8.dp))
                    } else {
                        todaySessions.forEachIndexed { idx, s ->
                            val at = Instant.ofEpochMilli(s.startMillis).atZone(ZoneId.systemDefault()).toLocalTime().format(timeFmt)
                            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(s.title, color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    Spacer(Modifier.width(8.dp))
                                    Text(formatDuration(s.durationSeconds), color = p.acc, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                }
                                val purityTag = if (s.distractionCount > 0) " · ⚡ ${s.distractionCount} distraction${if (s.distractionCount == 1) "" else "s"}" else " · ✓ Uninterrupted"
                                Text("${s.subject} · started $at$purityTag", color = p.mute, fontSize = 12.sp)
                                if (s.sessionNote.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Surface(color = p.bg, shape = RoundedCornerShape(9.dp), modifier = Modifier.fillMaxWidth()) {
                                        Text("📝 ${s.sessionNote}", color = p.ink, fontSize = 12.5.sp, modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp))
                                    }
                                }
                            }
                            if (idx < todaySessions.lastIndex) HorizontalDivider(color = p.line)
                        }
                    }
                }

                else -> {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(end = 8.dp)) {
                            Text("Saved Study Doubts", color = p.ink, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                            Text("Jot down tough questions while studying so you don't break focus", color = p.mute, fontSize = 11.5.sp)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            HighContrastChip("Open (${openDoubts.size})", selected = !showResolvedDoubts, onClick = { showResolvedDoubts = false })
                            HighContrastChip("Solved (${resolvedDoubts.size})", selected = showResolvedDoubts, onClick = { showResolvedDoubts = true })
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newDoubtQ,
                            onValueChange = { newDoubtQ = it },
                            placeholder = { Text("Write a question…", fontSize = 12.5.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(11.dp),
                            modifier = Modifier.weight(1.7f)
                        )
                        OutlinedTextField(
                            value = newDoubtSubj,
                            onValueChange = { newDoubtSubj = it },
                            placeholder = { Text("Topic", fontSize = 12.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(11.dp),
                            modifier = Modifier.weight(0.8f)
                        )
                        Button(
                            onClick = {
                                if (newDoubtQ.isNotBlank()) {
                                    onAddDoubt(newDoubtQ.trim(), newDoubtSubj.trim().ifEmpty { "Study" })
                                    newDoubtQ = ""
                                    showResolvedDoubts = false
                                }
                            },
                            shape = RoundedCornerShape(11.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.accSoft, contentColor = p.acc),
                            modifier = Modifier.height(48.dp)
                        ) { Text("+ Save", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    }

                    Spacer(Modifier.height(8.dp))
                    if (visibleDoubts.isEmpty()) {
                        Text(
                            if (showResolvedDoubts) "No solved doubts yet." else "No open doubts right now!",
                            color = p.mute,
                            fontSize = 12.5.sp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        visibleDoubts.forEachIndexed { i, d ->
                            if (i > 0) HorizontalDivider(color = p.line)
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .clickable { onToggleDoubt(d) },
                                    color = if (d.resolved) p.ok else Color.Transparent,
                                    border = BorderStroke(1.5.dp, if (d.resolved) p.ok else p.mute),
                                    shape = CircleShape
                                ) {
                                    if (d.resolved) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Outlined.Check, "Solved", tint = Color.White, modifier = Modifier.size(15.dp))
                                        }
                                    }
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(d.question, color = if (d.resolved) p.mute else p.ink, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                                    Text("${d.subject} · ${d.createdDate.format(dayFmt)}", color = p.acc, fontSize = 11.5.sp)
                                }
                                if (!d.resolved) {
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable { onDoubtToTask(d) },
                                        color = p.accSoft,
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            "+ To Today",
                                            color = p.acc,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                IconButton(onClick = { onDeleteDoubt(d.id) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Outlined.Close, "Delete doubt", tint = p.mute, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

/**
 * Full-height OLED Ambient Focus Dial synced directly to the active app theme,
 * with sweeping gradient arc, glowing tip orb, HH : MM : SS unit captions,
 * and physical vibration feedback on every face-down / face-up flip.
 */
@Composable
private fun FocusOledDialView(
    state: FocusUiState,
    nowPlaying: NowPlayingState,
    onLogDistraction: (String) -> Unit = {},
    onManualFlipDown: () -> Unit,
    onManualPickUp: () -> Unit,
    onFinishAndSave: (Boolean) -> Unit,
    onDiscard: () -> Unit,
    onRefreshNowPlaying: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipPrev: () -> Unit,
    onSkipNext: () -> Unit,
    onGrantMediaAccess: () -> Unit,
    onLaunchMusicApp: (String, String) -> Unit
) {
    var showDistractChips by remember { mutableStateOf(false) }
    val p = LocalArcPalette.current
    val isPaused = state.phase == FocusPhase.PAUSED
    val arcCol = if (isPaused) Color(0xFFF59E0B) else p.acc
    val arcCol2 = if (isPaused) Color(0xFFEA580C) else p.ok
    val haloCol = arcCol.copy(alpha = if (isPaused) 0.22f else 0.28f)

    val inf = rememberInfiniteTransition(label = "oled")
    val haloPulse by inf.animateFloat(
        0.88f, 1.06f,
        infiniteRepeatable(tween(3000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "halo"
    )

    val hh = String.format("%02d", state.elapsedSeconds / 3600)
    val mm = String.format("%02d", (state.elapsedSeconds % 3600) / 60)
    val ss = String.format("%02d", state.elapsedSeconds % 60)
    val frac = when (state.phase) {
        FocusPhase.WAITING -> 0.14f
        else -> {
            val s = state.elapsedSeconds % 60
            if (state.elapsedSeconds == 0) 0.04f else if (s == 0) 1f else s / 60f
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.radialGradient(listOf(haloCol, Color(0xFF08080D)), radius = 920f))
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("WORKING ON", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(state.title.ifBlank { "Focus session" }, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(14.dp))
            // Dynamic Island Frosted Glass Focus Music Pill (live song title, cover art, & accurate play/pause)
            DynamicFocusMusicPill(
                nowPlaying = nowPlaying,
                capEnabled = state.capMusicVolume,
                capPercent = state.volumeCapPercent,
                onRefreshNowPlaying = onRefreshNowPlaying,
                onTogglePlayPause = onTogglePlayPause,
                onSkipPrev = onSkipPrev,
                onSkipNext = onSkipNext,
                onGrantMediaAccess = onGrantMediaAccess,
                onOpenSpotify = { onLaunchMusicApp("com.spotify.music", "Spotify") }
            )
        }

        // Ambient circular dial
        Box(Modifier.size(286.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension * 0.44f
                // Soft ambient outer glow
                drawCircle(
                    brush = Brush.radialGradient(listOf(haloCol, Color.Transparent), center = c, radius = radius * 1.25f * if (state.phase == FocusPhase.RUNNING) haloPulse else 1f),
                    radius = radius * 1.25f,
                    center = c
                )
                // Matte dark charcoal face
                drawCircle(color = Color(0xFF14131B), radius = radius - 2.dp.toPx(), center = c)
                // Subtle base ring
                drawCircle(color = Color.White.copy(alpha = 0.07f), radius = radius, center = c, style = Stroke(4.dp.toPx()))
                // Sweeping theme-synced gradient arc
                val topLeft = Offset(c.x - radius, c.y - radius)
                val arcSize = Size(radius * 2f, radius * 2f)
                drawArc(
                    brush = Brush.sweepGradient(listOf(arcCol, arcCol2, arcCol), center = c),
                    startAngle = -90f,
                    sweepAngle = frac * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = 4.8.dp.toPx(), cap = StrokeCap.Round)
                )
                // Glowing tip orb
                val rad = (-90.0 + frac * 360.0) * PI / 180.0
                val tip = Offset(c.x + (radius * cos(rad)).toFloat(), c.y + (radius * sin(rad)).toFloat())
                drawCircle(arcCol.copy(alpha = 0.35f), radius = 12.dp.toPx(), center = tip)
                drawCircle(arcCol, radius = 7.dp.toPx(), center = tip)
                drawCircle(Color.White.copy(alpha = 0.92f), radius = 3.dp.toPx(), center = tip)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val statusLabel = when (state.phase) {
                    FocusPhase.WAITING -> "READY TO FLIP"
                    FocusPhase.RUNNING -> "DEEP FOCUS · LIVE"
                    FocusPhase.PAUSED -> "PAUSED"
                    FocusPhase.SETUP -> ""
                }
                Text(statusLabel, color = if (isPaused) Color(0xFFFBBF24) else Color.White.copy(alpha = 0.7f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp)
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TimeUnitCol(hh, "hours")
                    Text(":", color = Color.White.copy(alpha = 0.45f), fontSize = 32.sp, fontWeight = FontWeight.Light)
                    TimeUnitCol(mm, "min")
                    Text(":", color = Color.White.copy(alpha = 0.45f), fontSize = 32.sp, fontWeight = FontWeight.Light)
                    TimeUnitCol(ss, "sec")
                }
                Spacer(Modifier.height(16.dp))
                val subText = when (state.phase) {
                    FocusPhase.WAITING -> "⬇ Flip face-down to start"
                    FocusPhase.RUNNING -> "Started ${state.startedLabel}${if (state.intervalBuzzMinutes > 0) " · ${state.intervalBuzzMinutes}m nudge" else ""}"
                    FocusPhase.PAUSED -> "⏸ ${formatDuration(state.elapsedSeconds)} · ${state.pickupCount} pickup${if (state.pickupCount == 1) "" else "s"} · Best ${formatDuration(state.longestStretchSeconds)}"
                    FocusPhase.SETUP -> ""
                }
                Text(subText, color = arcCol, fontSize = 12.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
            }
        }

        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (state.phase == FocusPhase.RUNNING || state.phase == FocusPhase.PAUSED) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { showDistractChips = !showDistractChips },
                    color = Color(0x26F59E0B),
                    border = BorderStroke(1.dp, Color(0x61F59E0B)),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        "⚡ Got distracted${if (state.distractionCount > 0) " (${state.distractionCount})" else ""}",
                        color = Color(0xFFFCD34D),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
                if (showDistractChips) {
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "Phone / Social" to "📱 Phone",
                            "Noise / People" to "🔊 Noise",
                            "Fatigue" to "😴 Fatigue",
                            "Mind wandered" to "💭 Mind"
                        ).forEach { (trig, lbl) ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable {
                                        showDistractChips = false
                                        onLogDistraction(trig)
                                    },
                                color = Color(0xFF1C1B26),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(lbl, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp))
                            }
                        }
                    }
                }
            }

            val helper = when (state.phase) {
                FocusPhase.WAITING -> "Lay your phone face-down. It vibrates once when tracking starts."
                FocusPhase.RUNNING -> "Face-down · counting your time. Pick up anytime (vibrates twice to pause)."
                FocusPhase.PAUSED -> "Phone picked up. Flip face-down to resume, or finish and save."
                FocusPhase.SETUP -> ""
            }
            Text(helper, color = Color.White.copy(alpha = 0.62f), fontSize = 13.sp, textAlign = TextAlign.Center)

            when (state.phase) {
                FocusPhase.WAITING -> {
                    OutlinedButton(
                        onClick = onManualFlipDown,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("Start without flipping", color = Color.White) }
                    TextButton(onClick = onDiscard) { Text("Cancel", color = Color.White.copy(alpha = 0.65f)) }
                }
                FocusPhase.RUNNING -> {
                    TextButton(onClick = onManualPickUp) { Text("Pause manually", color = Color.White.copy(alpha = 0.5f)) }
                }
                FocusPhase.PAUSED -> {
                    if (state.taskId != null) {
                        Button(
                            onClick = { onFinishAndSave(true) },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5CC98C), contentColor = Color(0xFF0A2016))
                        ) { Text("Finish & mark task done", fontWeight = FontWeight.Bold) }
                    }
                    Button(
                        onClick = { onFinishAndSave(false) },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (state.taskId != null) Color.White.copy(alpha = 0.14f) else p.acc)
                    ) { Text("Finish & save (${formatDuration(state.elapsedSeconds)})", color = Color.White, fontWeight = FontWeight.SemiBold) }
                    TextButton(onClick = onDiscard) { Text("Discard session", color = Color.White.copy(alpha = 0.55f)) }
                }
                FocusPhase.SETUP -> Unit
            }
        }
    }
}

@Composable
private fun DynamicFocusMusicPill(
    nowPlaying: NowPlayingState,
    capEnabled: Boolean,
    capPercent: Int,
    onRefreshNowPlaying: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipPrev: () -> Unit,
    onSkipNext: () -> Unit,
    onGrantMediaAccess: () -> Unit,
    onOpenSpotify: () -> Unit
) {
    // Poll live MediaSession / AudioManager playback state so icon, song title & cover stay 100% accurate
    LaunchedEffect(Unit) {
        while (true) {
            onRefreshNowPlaying()
            delay(900L)
        }
    }

    val playing = nowPlaying.isPlaying
    val inf = rememberInfiniteTransition(label = "musicWave")
    val wavePhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "wave"
    )

    val trackLine = when {
        playing -> "Music playing${if (capEnabled) " · Cap $capPercent%" else ""}"
        capEnabled -> "Focus Music · Cap $capPercent%"
        else -> "Focus Music"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .height(74.dp),
        shape = RoundedCornerShape(999.dp),
        color = Color(0xCC24201B),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
    ) {
        Box(Modifier.fillMaxSize()) {
            // Animated glowing warm amber/peach audio wave ribbons along the bottom edge
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val ampScale = if (playing) 1f else 0.25f
                val layers = listOf(
                    Triple(Color(0xFFF59E0B).copy(alpha = 0.72f), 11f * ampScale, 0f),
                    Triple(Color(0xFFFDBA74).copy(alpha = 0.62f), 9f * ampScale, 1.4f),
                    Triple(Color(0xFFFB923C).copy(alpha = 0.55f), 8f * ampScale, 2.7f)
                )
                layers.forEach { (col, amp, offset) ->
                    val path = Path()
                    val startX = w * 0.16f
                    val endX = w * 0.84f
                    path.moveTo(startX, h)
                    val steps = 36
                    for (i in 0..steps) {
                        val t = i / steps.toFloat()
                        val x = startX + (endX - startX) * t
                        val env = sin(t * PI).toFloat()
                        val yOff = (sin(t * 9.0 + wavePhase + offset).toFloat() * 0.5f + 0.5f) * amp * env
                        path.lineTo(x, h - yOff - 1.5f)
                    }
                    path.lineTo(endX, h)
                    path.close()
                    drawPath(path, color = col)
                }
            }

            Row(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circular cover art (real album art when MediaSession access is granted; tap to grant or open Spotify)
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFF9A3412))))
                        .clickable { onOpenSpotify() },
                    contentAlignment = Alignment.Center
                ) {
                    if (nowPlaying.albumArt != null) {
                        Image(
                            bitmap = nowPlaying.albumArt.asImageBitmap(),
                            contentDescription = "Album cover",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(Icons.Outlined.MusicNote, "Music", tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        trackLine,
                        color = Color.White.copy(alpha = 0.94f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onSkipPrev, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.SkipPrevious, "Previous", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                        IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(34.dp)) {
                            Icon(
                                if (playing) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                if (playing) "Pause" else "Play",
                                tint = Color.White,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                        IconButton(onClick = onSkipNext, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.SkipNext, "Next", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
            }
        }
    }
}

@Composable
private fun TimeUnitCol(digits: String, unit: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(digits, color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Light)
        Text(unit, color = Color.White.copy(alpha = 0.45f), fontSize = 11.sp)
    }
}
