package com.arc.app.ui.screens

import android.view.KeyEvent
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
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.arc.app.domain.StudySession
import com.arc.app.service.FocusPhase
import com.arc.app.service.FocusUiState
import com.arc.app.service.NowPlayingState
import kotlinx.coroutines.delay
import com.arc.app.ui.components.ArcCard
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

@Composable
fun FocusScreen(
    focusState: FocusUiState,
    nowPlaying: NowPlayingState,
    todayOpenTasks: List<ArcTask>,
    todaySessions: List<StudySession>,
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
    onOpenSettings: () -> Unit
) {
    if (focusState.phase == FocusPhase.SETUP) {
        FocusSetupView(
            state = focusState,
            todayOpenTasks = todayOpenTasks,
            todaySessions = todaySessions,
            onUpdateDraft = onUpdateDraft,
            onUpdateIntervalMinutes = onUpdateIntervalMinutes,
            onArmSession = onArmSession,
            onLaunchMusicApp = onLaunchMusicApp,
            unreadUpdatesCount = unreadUpdatesCount,
            isUpdatesOpen = isUpdatesOpen,
            onOpenUpdates = onOpenUpdates,
            onOpenSettings = onOpenSettings
        )
    } else {
        FocusOledDialView(
            state = focusState,
            nowPlaying = nowPlaying,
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
}

@Composable
private fun FocusSetupView(
    state: FocusUiState,
    todayOpenTasks: List<ArcTask>,
    todaySessions: List<StudySession>,
    onUpdateDraft: (String, String, Long?, Boolean, Boolean, Boolean, Int) -> Unit,
    onUpdateIntervalMinutes: (Int) -> Unit = {},
    onArmSession: () -> Unit,
    onLaunchMusicApp: (String, String) -> Unit,
    unreadUpdatesCount: Int = 0,
    isUpdatesOpen: Boolean = false,
    onOpenUpdates: () -> Unit = {},
    onOpenSettings: () -> Unit
) {
    val p = LocalArcPalette.current
    val totalSecs = todaySessions.sumOf { it.durationSeconds }
    val timeFmt = DateTimeFormatter.ofPattern("HH:mm")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(p.screenBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Focus", color = p.ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("Flip your phone and work as long as you want", color = p.mute, fontSize = 13.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                NotificationCornerBellButton(
                    unreadCount = unreadUpdatesCount,
                    isOpen = isUpdatesOpen,
                    onClick = onOpenUpdates
                )
                IconButton(onClick = onOpenSettings) { Icon(Icons.Outlined.Settings, "Settings", tint = p.mute) }
            }
        }

        SectionLabel("What are you going to do?")
        OutlinedTextField(
            value = state.title,
            onValueChange = { onUpdateDraft(it, "Focus", null, state.silenceNotifications, state.vibrateOnFlip, state.capMusicVolume, state.volumeCapPercent) },
            placeholder = { Text("e.g. Finish chapter 3 notes") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        if (todayOpenTasks.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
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

        Spacer(Modifier.height(16.dp))
        ArcCard(padding = 12.dp) {
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Silence notifications", color = p.ink, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                    Text("Calls still ring while face-down", color = p.mute, fontSize = 12.sp)
                }
                Switch(
                    checked = state.silenceNotifications,
                    onCheckedChange = { onUpdateDraft(state.title, state.subject, state.taskId, it, state.vibrateOnFlip, state.capMusicVolume, state.volumeCapPercent) }
                )
            }
            HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 4.dp))
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Vibrate on flip", color = p.ink, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                    Text("1 buzz face-down · 2 buzzes face-up", color = p.mute, fontSize = 12.sp)
                }
                Switch(
                    checked = state.vibrateOnFlip,
                    onCheckedChange = { onUpdateDraft(state.title, state.subject, state.taskId, state.silenceNotifications, it, state.capMusicVolume, state.volumeCapPercent) }
                )
            }
            HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 4.dp))
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Focus music volume cap", color = p.ink, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                    Text("Caps Spotify / YT Music at ${state.volumeCapPercent}% & restores after", color = p.mute, fontSize = 12.sp)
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
            Column(Modifier.fillMaxWidth()) {
                Text("Gentle interval buzz", color = p.ink, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                Text(
                    if (state.intervalBuzzMinutes == 0) "Off · pure open-ended count-up"
                    else "Soft double-pulse every ${state.intervalBuzzMinutes}m without pausing timer",
                    color = if (state.intervalBuzzMinutes == 0) p.mute else p.ok,
                    fontSize = 12.sp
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
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onLaunchMusicApp("com.spotify.music", "Spotify") },
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, p.line)
                ) { Text("Spotify ↗", color = p.ink, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold) }
                OutlinedButton(
                    onClick = { onLaunchMusicApp("com.google.android.apps.youtube.music", "YouTube Music") },
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, p.line)
                ) { Text("YT Music ↗", color = p.ink, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold) }
            }
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onArmSession,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = p.acc)
        ) {
            Text("Ready – flip phone to start", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "No time limit. Work as long as you want, then pick up your phone to see how long you worked.",
            color = p.mute,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
        )

        SectionLabel("Today · ${formatDuration(totalSecs)} worked")
        ArcCard(padding = 12.dp) {
            if (todaySessions.isEmpty()) {
                Text("No sessions logged today yet.", color = p.mute, fontSize = 13.5.sp, modifier = Modifier.padding(8.dp))
            } else {
                todaySessions.forEachIndexed { idx, s ->
                    val at = Instant.ofEpochMilli(s.startMillis).atZone(ZoneId.systemDefault()).toLocalTime().format(timeFmt)
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(s.title, color = p.ink, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Text("${formatDuration(s.durationSeconds)} · $at", color = p.mute, fontSize = 13.sp)
                    }
                    if (idx < todaySessions.lastIndex) HorizontalDivider(color = p.line)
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
