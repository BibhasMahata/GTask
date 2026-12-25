package com.arc.app.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arc.app.BuildConfig
import com.arc.app.service.AppUpdateInfo
import com.arc.app.service.AppUpdater
import com.arc.app.ui.theme.LocalArcPalette

enum class UpdateNoteKind(val label: String) {
    NEW("New"),
    FIX("Fixed"),
    SECURITY("Security")
}

data class AppUpdateNote(
    val id: String,
    val version: String,
    val kind: UpdateNoteKind,
    val title: String,
    val description: String
)

val GTaskUpdateNotes: List<AppUpdateNote> = listOf(
    AppUpdateNote(
        id = "2.22",
        version = "v2.22",
        kind = UpdateNoteKind.NEW,
        title = "Clean Self-Explanatory UI Revamp, Study Buddy QR, 9:16 Story Cards & PDF Report",
        description = "Decluttered every screen with plain-English labels, added a built-in '? Guide' explaining what every feature does, tabbed Focus & Settings views, offline Friend Streak QR, 9:16 Story Cards, printable 30-day PDF report, local error log, and Okabe-Ito color-blind themes."
    ),
    AppUpdateNote(
        id = "2.21",
        version = "v2.21",
        kind = UpdateNoteKind.NEW,
        title = "Quick Actions, Streak Freeze Shields, Smart Habit Nudges, Undo Everywhere & Feature Tour",
        description = "5 medium-impact polish upgrades: Home-screen App Shortcuts & Ctrl+K Quick Launcher, Streak Freeze Shields (earned every 7 active days to protect 1-day slips), Habit-Learned Study Nudges that stay quiet during Sleep & Creator blocks, 5.5s interactive Undo across bulk/delete actions, and a 30-second interactive Onboarding Tour."
    ),
    AppUpdateNote(
        id = "2.20",
        version = "v2.20",
        kind = UpdateNoteKind.NEW,
        title = "Course Lecture Forecast, Morning Ritual, Routine Auto-Scheduler, Doubts Inbox & Distraction Log",
        description = "5 high-impact study upgrades: Lecture-level progress & access-expiry forecast on Plans, 2-minute Morning Planning Ritual, Routine-aware life blocks (Sleep/Meals/Writing/YouTube) with 1-tap Free-Slot Auto-Scheduling, Post-Focus Session Notes & Doubts Inbox, and 1-tap Focus Distraction Logger with peak-hour trigger analytics."
    ),
    AppUpdateNote(
        id = "2.19.3",
        version = "v2.19.3",
        kind = UpdateNoteKind.FIX,
        title = "Stress-Test & Pixel-Alignment Hardening (500+ Tasks, Multi-Byte QR & Breakpoints)",
        description = "Expanded Quick-Beam QR to Version 20 (858 bytes) with UTF-8 byte-safe adaptive bundling so emojis/Hindi/Devanagari never truncate, fixed unbroken-URL overflow, separated Music Island from mobile FAB, refined 320px–1100px breakpoints, virtualized 500+ task lists, and aligned Android widget hit-zones."
    ),
    AppUpdateNote(
        id = "2.19.2",
        version = "v2.19.2",
        kind = UpdateNoteKind.FIX,
        title = "Mobile Layout, Smart Sunday Catch-Up, Alarm & Stability Polish",
        description = "Fixed mobile horizontal overflow on Today/Stats/Streak, clamped Floating Music Island on window resize, prevented missed one-time Android alarms from re-ringing the next day, respected Keep Sundays Free during Smart Catch-Up, and fixed past-deadline Exam Pace & locked-crest share captions."
    ),
    AppUpdateNote(
        id = "2.19.1",
        version = "v2.19.1",
        kind = UpdateNoteKind.FIX,
        title = "Web App Quick-Beam QR Code & 1-Tap Phone Camera Sync",
        description = "Added a live 100% offline Quick-Beam QR code generator and webcam/image QR scanner directly inside the Web App, plus 1-tap phone camera deep-link handoff (gtask://beam) into GTask Android with zero Android camera permission."
    ),
    AppUpdateNote(
        id = "2.19",
        version = "v2.19",
        kind = UpdateNoteKind.NEW,
        title = "Live Theme: Real-Time Weather, 4 Seasons & Day/Night Sky",
        description = "Living Sky is now Live Theme! Type your city once (zero GPS permission, asked only when picking Live Theme) and GTask automatically adapts to live Rain, Storms & Snow, cycles through Spring Blossoms, Summer Fireflies, Monsoon Rain, Autumn Leaves & Winter Snow, and keeps standalone seasonal themes pinnable."
    ),
    AppUpdateNote(
        id = "2.18",
        version = "v2.18",
        kind = UpdateNoteKind.NEW,
        title = "Study Superpowers, Offline Phone↔Laptop Sync & Weekly Wrapped",
        description = "8 major additions across Android & Web: 1-tap Smart Catch-Up Rescheduler, Course Expiry / Exam Pace Tracker, +3d/+7d Spaced Repetition, Android Quick Settings Flip-to-Focus Tile, Gentle Interval Buzz, Pick-Up Discipline Stats, 100% offline .gtask & QR Quick-Beam sync, Weekly Study Wrapped PNG share cards, and Monsoon Rain & Autumn Study ambient themes!"
    ),
    AppUpdateNote(
        id = "2.17.1",
        version = "v2.17.1",
        kind = UpdateNoteKind.FIX,
        title = "Crisp Native-DPI & De-Cluttered Home Widgets",
        description = "Fixed blurry/stretched widget rendering by drawing each widget at your phone's exact pixel density & launcher cell aspect ratio, increased outer breathing room to 20dp, and replaced nested boxes with clean hairlines & capsule bars."
    ),
    AppUpdateNote(
        id = "2.17",
        version = "v2.17",
        kind = UpdateNoteKind.NEW,
        title = "5 Redesigned Theme-Synced Home-Screen Widgets",
        description = "All-new distinct Android widgets synced to your live GTask theme: 2×2 Focus Goal Dial with 1-tap Flip Focus, 4×2 interactive 7-Day Rhythm Bar Graph ⇄ Subjects chart, 4×3 checkable Up Next Agenda, 4×2 35-Day Streak Heatmap, and 4×2 Active Study Roadmap tracker."
    ),
    AppUpdateNote(
        id = "2.16.6",
        version = "v2.16.6",
        kind = UpdateNoteKind.NEW,
        title = "Cross-Platform Live Update Feed",
        description = "Android and Web now share a live update feed so Android phones also get notified about Web & ecosystem updates automatically."
    ),
    AppUpdateNote(
        id = "2.16.5",
        version = "v2.16.5 (Web)",
        kind = UpdateNoteKind.FIX,
        title = "Web UI & Winter Noel Visual Polish",
        description = "Fixed Winter Noel card snow-caps protruding outside rounded borders, stopped pine forest & snowdrifts from bleeding across the sidebar, and aligned responsive headers & toasts."
    ),
    AppUpdateNote(
        id = "2.16.4",
        version = "v2.16.4",
        kind = UpdateNoteKind.NEW,
        title = "Live Update Notifications & Release Fixes",
        description = "Automatically alerts you when a new patch is pushed and displays live 'What's Fixed' release notes directly from GitHub before updating."
    ),
    AppUpdateNote(
        id = "2.16.3",
        version = "v2.16.3",
        kind = UpdateNoteKind.FIX,
        title = "Direct In-App Self-Updater & Timestamp Alarms",
        description = "Restored direct in-app APK download/install with smooth Play Protect compatibility, plus automatic task alarms from imported roadmap timestamps."
    ),
    AppUpdateNote(
        id = "2.15.1",
        version = "v2.15.1",
        kind = UpdateNoteKind.FIX,
        title = "Flip-to-Focus Sensor Patch",
        description = "Removed the proximity sensor block that prevented face-down detection with cases or dark desks, added gravity filtering, WakeLock support, and accurate elapsed timing."
    ),
    AppUpdateNote(
        id = "2.15",
        version = "v2.15",
        kind = UpdateNoteKind.NEW,
        title = "Updates Notification Corner",
        description = "Tap the bell icon anytime to see what changed in each release, filter by New/Fixes/Security, and trigger 1-tap in-place updates."
    ),
    AppUpdateNote(
        id = "2.14",
        version = "v2.14",
        kind = UpdateNoteKind.NEW,
        title = "Winter Noel Pine Forest & Card Snow",
        description = "Natural multi-tiered evergreen pines behind your workspace (clear of bottom nav icons), sculpted snow on card edges & rare midnight Santa."
    ),
    AppUpdateNote(
        id = "2.11",
        version = "v2.11",
        kind = UpdateNoteKind.FIX,
        title = "Focus Music Island Upgrades",
        description = "Live song title & album cover art on Android & Web, fixed Android Play/Pause sync, plus draggable & minimizable Web island."
    ),
    AppUpdateNote(
        id = "2.8",
        version = "v2.8",
        kind = UpdateNoteKind.SECURITY,
        title = "Security Hardening Update",
        description = "SHA-256 APK signing cert pinning, anti-downgrade protection, tapjacking guard, strict CSP & backup sanitization."
    ),
    AppUpdateNote(
        id = "2.7",
        version = "v2.7",
        kind = UpdateNoteKind.NEW,
        title = "In-Place Self-Updater",
        description = "Update directly without losing tasks, study plans, streaks, themes, or encrypted keys."
    )
)

@Composable
fun NotificationCornerBellButton(
    unreadCount: Int,
    isOpen: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalArcPalette.current
    val pulse = rememberInfiniteTransition(label = "notifPulse")
    val badgeScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (unreadCount > 0) 1.12f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badgeScale"
    )

    Box(
        modifier = modifier.padding(end = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isOpen) p.accSoft else p.card)
                .border(
                    width = 1.dp,
                    color = if (isOpen) p.acc else p.line,
                    shape = RoundedCornerShape(12.dp)
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = "What's new and updates",
                tint = if (isOpen) p.acc else p.ink,
                modifier = Modifier.size(20.dp)
            )
        }
        if (unreadCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp)
                    .scale(badgeScale)
                    .clip(CircleShape)
                    .background(Color(0xFFEF4444))
                    .border(1.5.dp, p.bg, CircleShape)
                    .padding(horizontal = 5.dp, vertical = 1.5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                    color = Color.White,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 11.sp
                )
            }
        }
    }
}

@Composable
fun GuidePillButton(onClick: () -> Unit) {
    val p = LocalArcPalette.current
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = p.card,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, p.line)
    ) {
        Row(
            Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                Modifier
                    .size(17.dp)
                    .clip(CircleShape)
                    .background(p.accSoft),
                contentAlignment = Alignment.Center
            ) {
                Text("?", color = p.acc, fontSize = 11.sp, fontWeight = FontWeight.Black)
            }
            Text("Guide", color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdatesNotificationBottomSheet(
    notes: List<AppUpdateNote> = GTaskUpdateNotes,
    seenIds: Set<String>,
    liveUpdate: AppUpdateInfo?,
    isDownloadingUpdate: Boolean,
    downloadProgress: Int,
    onDismiss: () -> Unit,
    onMarkOneRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onStartInPlaceUpdate: (AppUpdateInfo) -> Unit
) {
    val p = LocalArcPalette.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedFilter by remember { mutableStateOf<UpdateNoteKind?>(null) }

    val filteredNotes = remember(selectedFilter, notes) {
        if (selectedFilter == null) notes
        else notes.filter { it.kind == selectedFilter }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = p.card,
        contentColor = p.ink,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "What’s New",
                        color = p.ink,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Surface(
                        color = p.accSoft,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "v${BuildConfig.VERSION_NAME}",
                            color = p.acc,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                TextButton(onClick = onMarkAllRead) {
                    Text(
                        text = "Mark all read",
                        color = p.acc,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            // Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val chips: List<Pair<UpdateNoteKind?, String>> = listOf(
                    null to "All",
                    UpdateNoteKind.NEW to "New",
                    UpdateNoteKind.FIX to "Fixes",
                    UpdateNoteKind.SECURITY to "Security"
                )
                chips.forEach { (kind, label) ->
                    val active = selectedFilter == kind
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { selectedFilter = kind },
                        color = if (active) p.ink else Color.Transparent,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, if (active) p.ink else p.line)
                    ) {
                        Text(
                            text = label,
                            color = if (active) p.bg else p.mute,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = p.line)
            Spacer(Modifier.height(10.dp))

            // Live Update Available Banner + Live "What's Fixed" GitHub Release Notes
            if (liveUpdate?.hasUpdate == true) {
                val releaseBullets = remember(liveUpdate.releaseNotes) {
                    AppUpdater.summarizeReleaseNotes(liveUpdate.releaseNotes, maxItems = 4)
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = p.accSoft,
                    shape = RoundedCornerShape(15.dp),
                    border = BorderStroke(1.dp, p.acc.copy(alpha = 0.48f))
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f).padding(end = 10.dp)) {
                                Text(
                                    text = "Update ${liveUpdate.latestTag} available",
                                    color = p.acc,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Fetched live from GitHub Releases · Keeps all local data",
                                    color = p.mute,
                                    fontSize = 11.sp
                                )
                            }
                            Surface(
                                color = p.acc,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = "NEW PATCH",
                                    color = Color(0xFF111522),
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        if (releaseBullets.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = p.bg.copy(alpha = 0.72f),
                                shape = RoundedCornerShape(11.dp),
                                border = BorderStroke(1.dp, p.line)
                            ) {
                                Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                    Text(
                                        text = "WHAT’S FIXED IN THIS UPDATE:",
                                        color = p.acc,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.5.sp
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    releaseBullets.forEach { bullet ->
                                        Text(
                                            text = "• $bullet",
                                            color = p.ink,
                                            fontSize = 11.5.sp,
                                            lineHeight = 16.sp,
                                            modifier = Modifier.padding(vertical = 1.5.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(9.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "In-app verified update",
                                color = p.mute,
                                fontSize = 11.sp
                            )
                            Button(
                                onClick = { onStartInPlaceUpdate(liveUpdate) },
                                enabled = !isDownloadingUpdate,
                                colors = ButtonDefaults.buttonColors(containerColor = p.acc),
                                shape = RoundedCornerShape(999.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                    horizontal = 14.dp,
                                    vertical = 6.dp
                                )
                            ) {
                                Text(
                                    text = if (isDownloadingUpdate) "${downloadProgress}%" else "Update now",
                                    color = Color.White,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        if (isDownloadingUpdate) {
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { (downloadProgress / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(99.dp)),
                                color = p.acc,
                                trackColor = p.line
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            // Notification Feed
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredNotes, key = { it.id }) { note ->
                    val isUnread = note.id !in seenIds
                    val (tagBg, tagFg) = when (note.kind) {
                        UpdateNoteKind.NEW -> p.okSoft to p.ok
                        UpdateNoteKind.FIX -> p.accSoft to p.acc
                        UpdateNoteKind.SECURITY -> Color(0x2660A5FA) to Color(0xFF60A5FA)
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onMarkOneRead(note.id) },
                        color = if (isUnread) p.accSoft.copy(alpha = 0.22f) else p.bg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isUnread) p.acc.copy(alpha = 0.42f) else p.line
                        )
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (isUnread) {
                                        Box(
                                            Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(p.acc)
                                        )
                                    }
                                    Surface(color = tagBg, shape = RoundedCornerShape(999.dp)) {
                                        Text(
                                            text = note.kind.label.uppercase(),
                                            color = tagFg,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.4.sp,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = note.version,
                                    color = p.mute,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = note.title,
                                color = p.ink,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = note.description,
                                color = p.mute,
                                fontSize = 12.sp,
                                lineHeight = 16.5.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = p.line)
            Spacer(Modifier.height(10.dp))

            // Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (liveUpdate?.hasUpdate == true) "New release ready" else "Synced with GitHub Releases",
                    color = p.mute,
                    fontSize = 11.5.sp
                )
                Text(
                    text = "Full Changelog ↗",
                    color = p.acc,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            runCatching {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://github.com/BibhasMahata/GTask/blob/main/CHANGELOG.md")
                                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }
                        }
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
        }
    }
}
