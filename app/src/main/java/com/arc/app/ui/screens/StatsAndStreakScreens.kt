package com.arc.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.arc.app.R
import com.arc.app.domain.AppIconOption
import com.arc.app.domain.ArcTask
import com.arc.app.domain.DistractionEvent
import com.arc.app.domain.MonthlyTotal
import com.arc.app.domain.RoadmapPlan
import com.arc.app.domain.RoutineBlock
import com.arc.app.domain.StreakMilestone
import com.arc.app.domain.StreakMilestones
import com.arc.app.domain.StreakShieldStatus
import com.arc.app.domain.StudyBuddy
import com.arc.app.domain.StudySession
import com.arc.app.security.QrMatrixGenerator
import com.arc.app.security.StoryCardExporter
import com.arc.app.security.StreakCardExporter
import com.arc.app.security.StudyBuddyCodec
import com.arc.app.security.WeeklyWrappedExporter
import com.arc.app.ui.components.ArcCard
import com.arc.app.ui.components.GuidePillButton
import com.arc.app.ui.components.HighContrastChip
import com.arc.app.ui.components.LiveFlameIcon
import com.arc.app.ui.components.LivingBadgeMedallion
import com.arc.app.ui.components.NotificationCornerBellButton
import com.arc.app.ui.components.SectionLabel
import com.arc.app.ui.components.WavyProgressBar
import com.arc.app.ui.components.formatDuration
import com.arc.app.ui.theme.LocalArcPalette
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    sessions: List<StudySession>,
    monthlyTotals: List<MonthlyTotal>,
    activePlan: RoadmapPlan?,
    streakDays: Int,
    bestStreak: Int,
    dailyGoalMinutes: Int,
    distractions: List<DistractionEvent> = emptyList(),
    freezeDays: Set<Long> = emptySet(),
    onOpenDay: (LocalDate) -> Unit,
    onOpenStreak: () -> Unit,
    onLogStudyTime: (title: String, subject: String, minutes: Int) -> Unit,
    onOpenStoryCard: () -> Unit = {},
    onShareStudyPdf: () -> Unit = {},
    onSaveStudyPdf: () -> Unit = {},
    unreadUpdatesCount: Int = 0,
    isUpdatesOpen: Boolean = false,
    onOpenUpdates: () -> Unit = {},
    onOpenGuide: () -> Unit = {},
    onOpenSettings: () -> Unit
) {
    val p = LocalArcPalette.current
    val ctx = LocalContext.current
    val today = LocalDate.now()
    val todayEpoch = today.toEpochDay()
    val todaySecs = sessions.filter { it.dateEpochDay == todayEpoch }.sumOf { it.durationSeconds }
    var showLogSheet by remember { mutableStateOf(false) }

    // Last 7 days data
    val last7 = remember(sessions, todayEpoch) {
        (6 downTo 0).map { offset ->
            val d = today.minusDays(offset.toLong())
            val mins = sessions.filter { it.dateEpochDay == d.toEpochDay() }.sumOf { it.durationSeconds } / 60
            d to mins
        }
    }
    val max7 = (last7.maxOfOrNull { it.second } ?: 60).coerceAtLeast(30)

    // Subject breakdown (last 14 days)
    val cutoff14 = today.minusDays(13).toEpochDay()
    val subjectTotals = remember(sessions, cutoff14) {
        sessions.filter { it.dateEpochDay >= cutoff14 }
            .groupBy { it.subject.ifBlank { "Focus" } }
            .mapValues { (_, list) -> list.sumOf { it.durationSeconds } }
            .entries.sortedByDescending { it.value }
            .take(5)
    }
    val maxSubjSecs = (subjectTotals.firstOrNull()?.value ?: 60).coerceAtLeast(60)

    // Pick-Up Discipline & Weekly Study Wrapped metrics
    val cutoff7 = today.minusDays(6).toEpochDay()
    val weekSessions = remember(sessions, cutoff7) { sessions.filter { it.dateEpochDay >= cutoff7 } }
    val weekTotalMins = remember(weekSessions) { weekSessions.sumOf { it.durationSeconds } / 60 }
    val longestUnbrokenSecs = remember(sessions) {
        sessions.maxOfOrNull { it.effectiveLongestStretchSeconds } ?: 0
    }
    val avgPickups = remember(weekSessions) {
        if (weekSessions.isEmpty()) 0f else weekSessions.sumOf { it.pickupCount }.toFloat() / weekSessions.size.toFloat()
    }
    val zeroPickupPct = remember(weekSessions) {
        if (weekSessions.isEmpty()) 100 else (weekSessions.count { it.pickupCount == 0 } * 100 / weekSessions.size)
    }
    val crestName = remember(streakDays, bestStreak) {
        StreakMilestones.all.lastOrNull { maxOf(streakDays, bestStreak) >= it.days }?.badgeName ?: "Spark Starter"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(p.screenBg),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Progress & Reports", color = p.ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("Study hours, consistency calendar & PDF reports", color = p.mute, fontSize = 12.5.sp)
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

        // Top 3 stat cards
        item {
            val goalLbl = when {
                dailyGoalMinutes % 60 == 0 -> "${dailyGoalMinutes / 60}h"
                dailyGoalMinutes > 60 -> String.format(Locale.US, "%.1fh", dailyGoalMinutes / 60f)
                else -> "${dailyGoalMinutes}m"
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ArcCard(modifier = Modifier.weight(1f), padding = 12.dp, onClick = { onOpenDay(today) }) {
                    Text("TODAY", color = p.mute, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp, maxLines = 1)
                    Spacer(Modifier.height(6.dp))
                    Text(formatDuration(todaySecs), color = p.ink, fontSize = 18.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Goal $goalLbl", color = p.mute, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                ArcCard(modifier = Modifier.weight(1f), padding = 12.dp, onClick = onOpenStreak) {
                    Text("STREAK", color = p.mute, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp, maxLines = 1)
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LiveFlameIcon(size = 17.dp)
                        Spacer(Modifier.width(3.dp))
                        Text("${streakDays}d", color = p.acc, fontSize = 18.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text("Tap pass ›", color = p.acc, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                }
                ArcCard(modifier = Modifier.weight(1f), padding = 12.dp) {
                    Text("BEST", color = p.mute, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp, maxLines = 1)
                    Spacer(Modifier.height(6.dp))
                    Text("${bestStreak}d", color = p.ink, fontSize = 18.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("All time", color = p.mute, fontSize = 11.sp, maxLines = 1)
                }
            }
        }

        item {
            ArcCard(padding = 13.dp) {
                Text("📤 Share Progress or Export Report", color = p.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Create a 9:16 story image for WhatsApp/Instagram or export a printable 30-day PDF report.", color = p.mute, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onOpenStoryCard,
                        modifier = Modifier.weight(1.1f).height(40.dp),
                        shape = RoundedCornerShape(11.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = p.acc, contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text("📸 9:16 Story", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onShareStudyPdf,
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(11.dp),
                        border = BorderStroke(1.dp, p.line),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text("📄 Report PDF", color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showLogSheet = true },
                        modifier = Modifier.weight(0.95f).height(40.dp),
                        shape = RoundedCornerShape(11.dp),
                        border = BorderStroke(1.dp, p.line),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text("+ Log Hours", color = p.acc, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }

        // Tappable Last 7 Days Bar Chart
        item {
            ArcCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Last 7 days", color = p.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Tap any bar ›", color = p.acc, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    Modifier.fillMaxWidth().height(132.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    last7.forEach { (date, mins) ->
                        val isToday = date == today
                        val frac = (mins.toFloat() / max7.toFloat()).coerceIn(0.06f, 1f)
                        val dayLbl = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.US).take(2)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenDay(date) }
                                .padding(top = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            if (mins > 0) {
                                Text(
                                    if (mins >= 60) "${mins / 60}h" else "${mins}m",
                                    color = if (isToday) p.acc else p.mute,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(4.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.72f)
                                    .fillMaxHeight(frac * 0.72f)
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                    .background(
                                        if (mins == 0) p.line
                                        else if (isToday) p.acc
                                        else p.acc.copy(alpha = 0.58f)
                                    )
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                dayLbl,
                                color = if (isToday) p.ink else p.mute,
                                fontSize = 11.5.sp,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        // Swipeable Activity Heatmap <-> Monthly Comparison Curved Line Graph (identical height/size)
        item {
            SwipeableActivityAndMonthlyCard(
                sessions = sessions,
                monthlyTotals = monthlyTotals,
                freezeDays = freezeDays,
                onOpenDay = onOpenDay
            )
        }

        // Pick-Up Discipline & Weekly "Study Wrapped" PNG Share Card
        item {
            ArcCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Uninterrupted Focus", color = p.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Sessions completed without picking up your phone", color = p.mute, fontSize = 12.sp)
                    }
                    Surface(color = p.okSoft, shape = RoundedCornerShape(999.dp)) {
                        Text(
                            "$zeroPickupPct% uninterrupted",
                            color = p.ok,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = p.bg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, p.line)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text("LONGEST UNBROKEN", color = p.mute, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(formatDuration(longestUnbrokenSecs), color = p.ok, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Text("Single face-down stretch", color = p.mute, fontSize = 11.sp)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = p.bg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, p.line)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text("AVG PICKUPS (7D)", color = p.mute, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(String.format(Locale.US, "%.1f", avgPickups), color = p.acc, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Text("Per focus session", color = p.mute, fontSize = 11.sp)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = p.line)
                Spacer(Modifier.height(12.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).padding(end = 8.dp)) {
                        Text("Weekly Study Wrapped", color = p.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "${formatDuration(weekTotalMins * 60)} focused · 🔥 ${streakDays}d streak · ✦ $crestName",
                            color = p.mute,
                            fontSize = 12.sp
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val topSubName = subjectTotals.firstOrNull()?.key ?: "Deep Focus"
                    val topSubMins = (subjectTotals.firstOrNull()?.value ?: (weekTotalMins * 60)) / 60
                    Button(
                        onClick = {
                            val bmp = WeeklyWrappedExporter.renderWeeklyWrappedBitmap(
                                palette = p,
                                last7Days = last7,
                                totalMinutes7d = weekTotalMins,
                                dailyGoalMinutes = dailyGoalMinutes,
                                streakDays = streakDays,
                                crestName = crestName,
                                topSubject = topSubName,
                                topSubjectMinutes = topSubMins,
                                longestUnbrokenMinutes = (longestUnbrokenSecs / 60).coerceAtLeast(if (longestUnbrokenSecs > 0) 1 else 0),
                                avgPickups = avgPickups
                            )
                            WeeklyWrappedExporter.shareWrapped(ctx, bmp, streakDays, weekTotalMins)
                        },
                        modifier = Modifier.weight(1f).height(42.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = p.acc, contentColor = Color.White)
                    ) {
                        Icon(Icons.Outlined.Share, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share Wrapped", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            val bmp = WeeklyWrappedExporter.renderWeeklyWrappedBitmap(
                                palette = p,
                                last7Days = last7,
                                totalMinutes7d = weekTotalMins,
                                dailyGoalMinutes = dailyGoalMinutes,
                                streakDays = streakDays,
                                crestName = crestName,
                                topSubject = topSubName,
                                topSubjectMinutes = topSubMins,
                                longestUnbrokenMinutes = (longestUnbrokenSecs / 60).coerceAtLeast(if (longestUnbrokenSecs > 0) 1 else 0),
                                avgPickups = avgPickups
                            )
                            StreakCardExporter.saveToGallery(ctx, bmp, "GTask_Weekly_Wrapped_${LocalDate.now()}")
                        },
                        modifier = Modifier.height(42.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, p.line)
                    ) {
                        Icon(Icons.Outlined.Download, null, tint = p.ink, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Save PNG", color = p.ink, fontSize = 12.5.sp)
                    }
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = p.line)
                Spacer(Modifier.height(10.dp))
                Text("9:16 Progress Story & Study Report (PDF)", color = p.ink, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Share a 1080×1920 'Day X of Course' story card or export a formal multi-section PDF report for mentors & parents.",
                    color = p.mute,
                    fontSize = 11.5.sp
                )
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onOpenStoryCard,
                        modifier = Modifier.weight(1.15f).height(40.dp),
                        shape = RoundedCornerShape(11.dp),
                        border = BorderStroke(1.dp, p.acc.copy(alpha = 0.55f)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("📸 Day X Story", color = p.acc, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onShareStudyPdf,
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(11.dp),
                        border = BorderStroke(1.dp, p.line),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("📄 Share PDF", color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onSaveStudyPdf,
                        modifier = Modifier.height(40.dp),
                        shape = RoundedCornerShape(11.dp),
                        border = BorderStroke(1.dp, p.line),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("💾 PDF", color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
            }
        }

        // Feature #5: Distraction Log & Focus Purity Analytics
        item {
            val logs7 = remember(distractions, cutoff7) { distractions.filter { it.dateEpochDay >= cutoff7 } }
            val pureSessCount = remember(weekSessions) {
                weekSessions.count { it.distractionCount == 0 && it.pickupCount == 0 }
            }
            val purityPct = if (weekSessions.isEmpty()) 100 else (pureSessCount * 100 / weekSessions.size)
            val triggerCounts = remember(logs7) {
                logs7.groupBy { it.trigger.ifBlank { "Phone / Social" } }
                    .mapValues { it.value.size }
                    .entries.sortedByDescending { it.value }
                    .take(4)
            }
            val worstWindowLbl = remember(logs7) {
                if (logs7.isEmpty()) "None logged (100% clean)"
                else {
                    val hrCounts = IntArray(24)
                    logs7.forEach { hrCounts[it.hour.coerceIn(0, 23)]++ }
                    var bestStart = 0
                    var bestSum = 0
                    for (h in 0 until 24) {
                        val s2 = hrCounts[h] + hrCounts[(h + 1) % 24]
                        if (s2 > bestSum) { bestSum = s2; bestStart = h }
                    }
                    "${RoutineBlock.fmtMins12h(bestStart * 60).replace(":00 ", " ")} – ${RoutineBlock.fmtMins12h(((bestStart + 2) % 24) * 60).replace(":00 ", " ")} (${bestSum}x)"
                }
            }

            ArcCard {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f).padding(end = 8.dp)) {
                        Text("⚡ Distraction & Focus Purity", color = p.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Worst hours & triggers logged during Focus (7d)", color = p.mute, fontSize = 12.sp)
                    }
                    Surface(
                        color = if (purityPct >= 75) p.okSoft else p.warnSoft,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            "$purityPct% Pure Flow",
                            color = if (purityPct >= 75) p.ok else p.warn,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        color = p.bg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, p.line),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(Modifier.padding(10.dp)) {
                            Text("7-DAY LOGS", color = p.mute, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(3.dp))
                            Text("${logs7.size}", color = if (logs7.isNotEmpty()) p.warn else p.ok, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        color = p.bg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, p.line),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Column(Modifier.padding(10.dp)) {
                            Text("WORST WINDOW", color = p.mute, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(5.dp))
                            Text(worstWindowLbl, color = p.ink, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                if (triggerCounts.isEmpty()) {
                    Text(
                        "Tap '⚡ Got distracted' inside the Focus Dial anytime your mind wanders to uncover your worst hours & triggers.",
                        color = p.mute,
                        fontSize = 12.sp
                    )
                } else {
                    val maxTrig = triggerCounts.first().value.coerceAtLeast(1)
                    triggerCounts.forEachIndexed { idx, (trig, cnt) ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(trig, color = p.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("${cnt}x", color = p.mute, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(4.dp))
                        WavyProgressBar(progress = cnt.toFloat() / maxTrig.toFloat(), color = p.warn)
                        if (idx < triggerCounts.lastIndex) Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }

        // Time by subject (wavy bars)
        item {
            ArcCard {
                Text("Time by subject", color = p.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("Last 14 days", color = p.mute, fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))
                if (subjectTotals.isEmpty()) {
                    Text("Complete a focus session to see your subject mix.", color = p.mute, fontSize = 13.sp)
                } else {
                    subjectTotals.forEachIndexed { i, (subj, secs) ->
                        val col = when (i % 3) {
                            0 -> p.acc
                            1 -> p.ok
                            else -> p.warn
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(subj, color = p.ink, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                            Text(formatDuration(secs), color = p.mute, fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(4.dp))
                        WavyProgressBar(progress = secs.toFloat() / maxSubjSecs.toFloat(), color = col)
                        if (i < subjectTotals.lastIndex) Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }

        // Monthly Plan Progress
        if (activePlan != null) {
            item {
                ArcCard {
                    Text("Plan progress · ${activePlan.title}", color = p.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    activePlan.months.forEachIndexed { idx, m ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(m.title, color = p.ink, fontSize = 13.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            Text("${m.pct}%", color = p.acc, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(4.dp))
                        WavyProgressBar(progress = m.pct / 100f, color = if (m.pct >= 100) p.ok else p.acc)
                        if (idx < activePlan.months.lastIndex) Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }
    }

    if (showLogSheet) {
        ModalBottomSheet(onDismissRequest = { showLogSheet = false }, containerColor = p.card) {
            LogStudyTimeSheetContent(
                onDismiss = { showLogSheet = false },
                onSave = { title, subj, mins ->
                    onLogStudyTime(title, subj, mins)
                    showLogSheet = false
                }
            )
        }
    }
}

/**
 * Swipeable sliding card swapping between the theme-synced 5-week Activity Heatmap
 * and the ever-growing Monthly Comparison Curved Line Graph in the exact same frame dimensions.
 */
@Composable
private fun SwipeableActivityAndMonthlyCard(
    sessions: List<StudySession>,
    monthlyTotals: List<MonthlyTotal>,
    freezeDays: Set<Long> = emptySet(),
    onOpenDay: (LocalDate) -> Unit
) {
    val p = LocalArcPalette.current
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    val today = LocalDate.now()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = p.card,
        border = BorderStroke(1.dp, p.line)
    ) {
        Column {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth().height(294.dp)
            ) { page ->
                if (page == 0) {
                    // Slide 0: Theme-synced 5-Week Activity Heatmap
                    Column(
                        Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Activity · last 5 weeks", color = p.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Tap a day", color = p.mute, fontSize = 12.sp)
                        }

                        // 5 rows x 7 columns = 35 days ending today
                        val daySecsMap = remember(sessions) {
                            sessions.groupBy { it.dateEpochDay }.mapValues { (_, l) -> l.sumOf { it.durationSeconds } }
                        }
                        val c0 = p.line.copy(alpha = if (p.isDark) 0.55f else 0.75f)
                        val c1 = lerp(c0, p.acc, 0.34f)
                        val c2 = lerp(c0, p.acc, 0.66f)
                        val c3 = p.acc

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (row in 0 until 5) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    for (col in 0 until 7) {
                                        val idx = row * 7 + col // 0..34
                                        val daysAgo = 34 - idx
                                        val d = today.minusDays(daysAgo.toLong())
                                        val ep = d.toEpochDay()
                                        val mins = (daySecsMap[ep] ?: 0) / 60
                                        val shielded = ep in freezeDays
                                        val lvl = when {
                                            mins <= 0 -> 0
                                            mins < 45 -> 1
                                            mins < 110 -> 2
                                            else -> 3
                                        }
                                        val fill = when (lvl) {
                                            0 -> c0
                                            1 -> c1
                                            2 -> c2
                                            else -> c3
                                        }
                                        val a11yDesc = "$d: $mins minutes focused" + if (shielded) ", Streak Shield protected" else ""
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(32.dp)
                                                .clip(RoundedCornerShape(7.dp))
                                                .background(fill)
                                                .then(
                                                    if (shielded) Modifier.border(2.dp, Color(0xFF38BDF8), RoundedCornerShape(7.dp))
                                                    else Modifier
                                                )
                                                .semantics { contentDescription = a11yDesc }
                                                .clickable { onOpenDay(d) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (p.isColorBlindSafe && lvl > 0) {
                                                val glyph = when (lvl) {
                                                    1 -> "·"
                                                    2 -> "•"
                                                    else -> "✦"
                                                }
                                                Text(
                                                    glyph,
                                                    color = if (lvl >= 2) Color.White else p.ink,
                                                    fontSize = if (lvl == 3) 10.sp else 12.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Less", color = p.mute, fontSize = 11.sp)
                            Spacer(Modifier.width(6.dp))
                            listOf(c0, c1, c2, c3).forEach { sw ->
                                Box(Modifier.size(11.dp).clip(RoundedCornerShape(3.dp)).background(sw))
                                Spacer(Modifier.width(4.dp))
                            }
                            Text("More", color = p.mute, fontSize = 11.sp)
                        }
                    }
                } else {
                    // Slide 1: Monthly Comparison Curved Line Graph (same dimensions, auto-grows every month)
                    var selectedIdx by remember(monthlyTotals.size) {
                        mutableIntStateOf((monthlyTotals.size - 1).coerceAtLeast(0))
                    }
                    val sel = monthlyTotals.getOrNull(selectedIdx)
                    val prev = monthlyTotals.getOrNull(selectedIdx - 1)
                    val deltaText = if (sel != null && prev != null && prev.totalHours > 0.1f) {
                        val pct = (((sel.totalHours - prev.totalHours) / prev.totalHours) * 100f).roundToInt()
                        if (pct >= 0) "+$pct% vs ${prev.label}" else "$pct% vs ${prev.label}"
                    } else if (sel != null) {
                        "First tracked month"
                    } else ""
                    val deltaColor = if (deltaText.startsWith("-")) p.warn else p.ok

                    Column(
                        Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                            Column {
                                Text("Monthly comparison", color = p.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    if (sel != null) "${sel.fullLabel} · ${String.format(Locale.US, "%.1fh", sel.totalHours)}" else "No monthly data yet",
                                    color = p.mute,
                                    fontSize = 12.sp
                                )
                            }
                            if (deltaText.isNotEmpty()) {
                                Surface(color = deltaColor.copy(alpha = 0.15f), shape = RoundedCornerShape(999.dp)) {
                                    Text(deltaText, color = deltaColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                }
                            }
                        }

                        if (monthlyTotals.isEmpty()) {
                            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text("Focus sessions build your monthly trend here.", color = p.mute, fontSize = 13.sp)
                            }
                        } else {
                            val maxH = (monthlyTotals.maxOf { it.totalHours }).coerceAtLeast(10f)
                            val scrollState = rememberScrollState()
                            val pointWidth = 58.dp
                            val chartWidth = (pointWidth * monthlyTotals.size).coerceAtLeast(280.dp)

                            Column(Modifier.fillMaxWidth()) {
                                Box(Modifier.fillMaxWidth().horizontalScroll(scrollState)) {
                                    Column(Modifier.width(chartWidth)) {
                                        Canvas(Modifier.fillMaxWidth().height(142.dp)) {
                                            val padX = 24.dp.toPx()
                                            val topY = 18.dp.toPx()
                                            val botY = size.height - 14.dp.toPx()
                                            val usableH = (botY - topY).coerceAtLeast(20f)
                                            val stepX = if (monthlyTotals.size <= 1) 0f else (size.width - padX * 2) / (monthlyTotals.size - 1)

                                            // Horizontal subtle guide lines
                                            for (g in 0..2) {
                                                val gy = topY + usableH * (g / 2f)
                                                drawLine(p.line.copy(alpha = 0.65f), Offset(0f, gy), Offset(size.width, gy), 1.dp.toPx())
                                            }

                                            val pts = monthlyTotals.mapIndexed { i, m ->
                                                val x = if (monthlyTotals.size == 1) size.width / 2f else padX + stepX * i
                                                val y = botY - (m.totalHours / maxH).coerceIn(0f, 1f) * usableH
                                                Offset(x, y)
                                            }

                                            if (pts.size >= 2) {
                                                val curve = Path().apply {
                                                    moveTo(pts.first().x, pts.first().y)
                                                    for (i in 0 until pts.lastIndex) {
                                                        val p0 = pts[i]
                                                        val p1 = pts[i + 1]
                                                        val cx = (p0.x + p1.x) / 2f
                                                        cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                                                    }
                                                }
                                                val fill = Path().apply {
                                                    addPath(curve)
                                                    lineTo(pts.last().x, botY)
                                                    lineTo(pts.first().x, botY)
                                                    close()
                                                }
                                                drawPath(
                                                    fill,
                                                    Brush.verticalGradient(listOf(p.acc.copy(alpha = 0.30f), Color.Transparent), startY = topY, endY = botY)
                                                )
                                                drawPath(curve, color = p.acc, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                                            }

                                            pts.forEachIndexed { idx, pt ->
                                                val isSel = idx == selectedIdx
                                                if (isSel) {
                                                    drawCircle(p.acc.copy(alpha = 0.24f), 11.dp.toPx(), pt)
                                                    drawCircle(p.acc, 6.dp.toPx(), pt)
                                                    drawCircle(p.card, 2.5.dp.toPx(), pt)
                                                } else {
                                                    drawCircle(p.acc, 4.dp.toPx(), pt)
                                                    drawCircle(p.card, 1.8.dp.toPx(), pt)
                                                }
                                            }
                                        }
                                        // Tappable month labels row aligned below points
                                        Row(Modifier.fillMaxWidth()) {
                                            monthlyTotals.forEachIndexed { idx, m ->
                                                val isSel = idx == selectedIdx
                                                Column(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .clickable { selectedIdx = idx }
                                                        .padding(vertical = 4.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(
                                                        m.label,
                                                        color = if (isSel) p.acc else p.mute,
                                                        fontSize = 11.5.sp,
                                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                                    )
                                                    Text(
                                                        "${m.totalHours.roundToInt()}h",
                                                        color = if (isSel) p.ink else p.mute.copy(alpha = 0.75f),
                                                        fontSize = 10.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            "Each new month appends automatically · Tap a month",
                            color = p.mute,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Shared bottom footer inside card with live slide dots
            HorizontalDivider(color = p.line)
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (pagerState.currentPage == 0) "Swipe card for monthly trend" else "Swipe back for 5-week heatmap",
                    color = p.mute,
                    fontSize = 11.5.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    repeat(2) { i ->
                        val active = pagerState.currentPage == i
                        val dotW by animateDpAsState(if (active) 20.dp else 6.dp, label = "dotW")
                        Box(
                            Modifier
                                .height(6.dp)
                                .width(dotW)
                                .clip(CircleShape)
                                .background(if (active) p.acc else p.line)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LogStudyTimeSheetContent(
    onDismiss: () -> Unit,
    onSave: (title: String, subject: String, minutes: Int) -> Unit
) {
    val p = LocalArcPalette.current
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Study") }
    var minsText by remember { mutableStateOf("45") }
    val presets = listOf("Study", "Work", "Reading", "Project", "Personal")

    Column(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Log study time", color = p.ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            placeholder = { Text("What did you work on?") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            presets.forEach { s ->
                HighContrastChip(s, selected = subject == s, onClick = { subject = s })
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = minsText,
                onValueChange = { minsText = it.filter { ch -> ch.isDigit() }.take(4) },
                label = { Text("Minutes") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
            listOf(25, 45, 60, 90).forEach { m ->
                HighContrastChip("${m}m", selected = minsText == m.toString(), onClick = { minsText = m.toString() })
            }
        }
        Button(
            onClick = {
                val mins = (minsText.toIntOrNull() ?: 30).coerceIn(1, 720)
                onSave(title.ifBlank { "$subject study" }, subject, mins)
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = p.acc)
        ) {
            Text("Save session", color = Color.White, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(14.dp))
    }
}

/**
 * Day Breakdown Screen: opened by tapping any bar in Last 7 Days or cell in the 5-Week Heatmap.
 */
@Composable
fun DayBreakdownScreen(
    date: LocalDate,
    sessions: List<StudySession>,
    dailyGoalMinutes: Int,
    onChangeDate: (LocalDate) -> Unit,
    onBack: () -> Unit
) {
    val p = LocalArcPalette.current
    val today = LocalDate.now()
    val daySessions = remember(sessions, date) {
        sessions.filter { it.dateEpochDay == date.toEpochDay() }.sortedBy { it.startMillis }
    }
    val totalSecs = daySessions.sumOf { it.durationSeconds }
    val longestSecs = daySessions.maxOfOrNull { it.durationSeconds } ?: 0
    val goalPct = ((totalSecs / 60f) / dailyGoalMinutes.coerceAtLeast(1) * 100f).roundToInt().coerceIn(0, 100)

    // 6 AM (6) .. 11 PM (23) hourly buckets
    val hourlyMins = remember(daySessions) {
        val buckets = IntArray(24)
        for (s in daySessions) {
            val h = Instant.ofEpochMilli(s.startMillis).atZone(ZoneId.systemDefault()).hour.coerceIn(0, 23)
            buckets[h] += s.durationMinutes
        }
        (6..23).map { h -> h to buckets[h] }
    }
    val maxHourMins = (hourlyMins.maxOfOrNull { it.second } ?: 60).coerceAtLeast(30)
    var selectedHour by remember(date) {
        mutableStateOf(hourlyMins.maxByOrNull { it.second }?.takeIf { it.second > 0 }?.first ?: 9)
    }
    val subjectSplit = remember(daySessions) {
        daySessions.groupBy { it.subject.ifBlank { "Focus" } }
            .mapValues { (_, l) -> l.sumOf { it.durationSeconds } }
            .entries.sortedByDescending { it.value }
    }
    val timeFmt = DateTimeFormatter.ofPattern("HH:mm")

    Column(Modifier.fillMaxSize().background(p.bg)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back", tint = p.ink) }
            Column(Modifier.weight(1f)) {
                Text(
                    if (date == today) "Today" else date.format(DateTimeFormatter.ofPattern("EEEE, MMM d")),
                    color = p.ink,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("Hourly breakdown", color = p.mute, fontSize = 12.sp)
            }
            IconButton(onClick = { onChangeDate(date.minusDays(1)) }) {
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, "Previous day", tint = p.ink)
            }
            IconButton(
                onClick = { if (date.isBefore(today)) onChangeDate(date.plusDays(1)) },
                enabled = date.isBefore(today)
            ) {
                Icon(
                    Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    "Next day",
                    tint = if (date.isBefore(today)) p.ink else p.line
                )
            }
        }

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ArcCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Column {
                        Text("TOTAL WORKED", color = p.mute, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text(formatDuration(totalSecs), color = p.ink, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("$goalPct% of ${dailyGoalMinutes / 60}h goal", color = if (goalPct >= 100) p.ok else p.acc, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(10.dp))
                WavyProgressBar(progress = goalPct / 100f, color = if (goalPct >= 100) p.ok else p.acc)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${daySessions.size} session${if (daySessions.size == 1) "" else "s"}", color = p.mute, fontSize = 12.5.sp)
                    Text("Longest block · ${formatDuration(longestSecs)}", color = p.mute, fontSize = 12.5.sp)
                }
            }

            // Interactive 6 AM - 11 PM Hourly Graph
            ArcCard {
                val selMins = hourlyMins.firstOrNull { it.first == selectedHour }?.second ?: 0
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Hour by hour", color = p.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(
                        String.format(Locale.US, "%02d:00–%02d:00 · %d min", selectedHour, (selectedHour + 1) % 24, selMins),
                        color = p.acc,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    Modifier.fillMaxWidth().height(120.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    hourlyMins.forEach { (h, mins) ->
                        val isSel = h == selectedHour
                        val frac = (mins.toFloat() / maxHourMins.toFloat()).coerceIn(if (mins > 0) 0.12f else 0.04f, 1f)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable { selectedHour = h },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(frac * 0.8f)
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(
                                        when {
                                            mins == 0 -> p.line.copy(alpha = 0.65f)
                                            isSel -> p.acc
                                            else -> p.acc.copy(alpha = 0.45f)
                                        }
                                    )
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                if (h % 3 == 0) "$h" else "",
                                color = if (isSel) p.ink else p.mute,
                                fontSize = 9.5.sp
                            )
                        }
                    }
                }
            }

            if (subjectSplit.isNotEmpty()) {
                ArcCard {
                    Text("By subject", color = p.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    val topSecs = subjectSplit.first().value.coerceAtLeast(1)
                    subjectSplit.forEachIndexed { i, (subj, secs) ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(subj, color = p.ink, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                            Text(formatDuration(secs), color = p.mute, fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(4.dp))
                        WavyProgressBar(progress = secs.toFloat() / topSecs.toFloat(), color = if (i == 0) p.acc else p.ok)
                        if (i < subjectSplit.lastIndex) Spacer(Modifier.height(8.dp))
                    }
                }
            }

            ArcCard {
                Text("Session log", color = p.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                if (daySessions.isEmpty()) {
                    Text("No sessions logged on this day.", color = p.mute, fontSize = 13.5.sp)
                } else {
                    daySessions.forEachIndexed { idx, s ->
                        val start = Instant.ofEpochMilli(s.startMillis).atZone(ZoneId.systemDefault()).toLocalTime()
                        val end = start.plusSeconds(s.durationSeconds.toLong())
                        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(s.title, color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                val distTag = if (s.distractionCount > 0) " · ⚡ ${s.distractionCount}x" else ""
                                Text("${s.subject} · ${start.format(timeFmt)} – ${end.format(timeFmt)}$distTag", color = p.mute, fontSize = 12.sp)
                                if (s.sessionNote.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Surface(color = p.bg, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Text("📝 ${s.sessionNote}", color = p.ink, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                                    }
                                }
                            }
                            Text(formatDuration(s.durationSeconds), color = p.acc, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                        if (idx < daySessions.lastIndex) HorizontalDivider(color = p.line)
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

/**
 * Streak & Badges Screen with interactive swipeable 3-Card Holographic Collector Pass
 * (peeking filled back cards, no pill switcher buttons, sticky top bar, 9 living medallions).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StreakAndBadgesScreen(
    streakDays: Int,
    bestStreak: Int,
    currentAppIcon: AppIconOption,
    tasks: List<ArcTask>,
    sessions: List<StudySession>,
    shieldStatus: StreakShieldStatus? = null,
    autoStreakFreezeEnabled: Boolean = true,
    onToggleAutoStreakFreeze: (Boolean) -> Unit = {},
    onRepairMissedDay: (Long) -> Unit = {},
    myBuddySnapshot: StudyBuddy? = null,
    buddies: List<StudyBuddy> = emptyList(),
    buddyShareSubject: Boolean = true,
    onUpdateBuddyProfile: (nickname: String, shareSubject: Boolean) -> Unit = { _, _ -> },
    onImportStudyBuddyCode: (String) -> Unit = {},
    onRemoveStudyBuddy: (StudyBuddy) -> Unit = {},
    autoOpenStudyBuddyQr: Boolean = false,
    onConsumedStudyBuddyQr: () -> Unit = {},
    onSelectAppIcon: (AppIconOption) -> Unit,
    onBack: () -> Unit,
    onToast: (String) -> Unit
) {
    val p = LocalArcPalette.current
    val ctx = LocalContext.current

    val highestUnlocked = remember(streakDays) {
        StreakMilestones.all.lastOrNull { streakDays >= it.days } ?: StreakMilestones.all.first()
    }
    val nextMilestone = remember(streakDays) {
        StreakMilestones.all.firstOrNull { streakDays < it.days }
    }

    var selectedMilestone by remember(highestUnlocked) { mutableStateOf(highestUnlocked) }
    var cardSlot by remember { mutableIntStateOf(0) } // 0 = Focus, 1 = Rhythm, 2 = Mastery
    var showShareSheet by remember { mutableStateOf(false) }
    var showBuddyQrDialog by remember { mutableStateOf(false) }

    LaunchedEffect(autoOpenStudyBuddyQr) {
        if (autoOpenStudyBuddyQr) {
            showBuddyQrDialog = true
            onConsumedStudyBuddyQr()
        }
    }

    // Real stats for the 3 pass card variants
    val topSubjectEntry = remember(sessions) {
        sessions.groupBy { it.subject.ifBlank { "Focus" } }
            .mapValues { (_, l) -> l.sumOf { it.durationSeconds } }
            .maxByOrNull { it.value }
    }
    val totalSecs = remember(sessions) { sessions.sumOf { it.durationSeconds } }
    val bestDayEntry = remember(sessions) {
        sessions.groupBy { it.dateEpochDay }
            .mapValues { (_, l) -> l.sumOf { it.durationSeconds } }
            .maxByOrNull { it.value }
    }
    val avgDailySecs = remember(sessions) {
        val activeDays = sessions.map { it.dateEpochDay }.distinct().size.coerceAtLeast(1)
        totalSecs / activeDays
    }
    val doneTaskCount = remember(tasks) { tasks.count { it.isDone } }
    val subjectCount = remember(sessions) { sessions.map { it.subject }.distinct().size }

    data class PassCardData(
        val edition: String,
        val s1Lbl: String, val s1Val: String, val s1Sub: String,
        val s2Lbl: String, val s2Val: String, val s2Sub: String,
        val quote: String
    )

    val cardData = remember(selectedMilestone, topSubjectEntry, totalSecs, bestDayEntry, avgDailySecs, doneTaskCount, subjectCount) {
        listOf(
            PassCardData(
                edition = "FOCUS EDITION",
                s1Lbl = "LONGEST ACTIVITY",
                s1Val = topSubjectEntry?.key ?: "No sessions yet",
                s1Sub = formatDuration(topSubjectEntry?.value ?: 0),
                s2Lbl = "TOTAL FOCUSED",
                s2Val = "${(totalSecs / 3600f).roundToInt()}h",
                s2Sub = "${sessions.size} deep blocks",
                quote = selectedMilestone.quoteFocus
            ),
            PassCardData(
                edition = "RHYTHM EDITION",
                s1Lbl = "BEST DAY",
                s1Val = formatDuration(bestDayEntry?.value ?: 0),
                s1Sub = "Peak focus block",
                s2Lbl = "DAILY AVERAGE",
                s2Val = formatDuration(avgDailySecs),
                s2Sub = "Best streak ${bestStreak}d",
                quote = selectedMilestone.quoteRhythm
            ),
            PassCardData(
                edition = "MASTERY EDITION",
                s1Lbl = "TASKS DONE",
                s1Val = "$doneTaskCount",
                s1Sub = "Completed cleanly",
                s2Lbl = "SUBJECTS",
                s2Val = "$subjectCount active",
                s2Sub = "${selectedMilestone.tier} tier",
                quote = selectedMilestone.quoteMastery
            )
        )
    }

    val activeData = cardData[cardSlot]

    Column(Modifier.fillMaxSize().background(p.bg)) {
        // Sticky top header with higher zIndex so cards stay cleanly below it on scroll
        Surface(
            modifier = Modifier.fillMaxWidth().zIndex(10f),
            color = p.bg,
            shadowElevation = 2.dp
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back", tint = p.ink) }
                Column(Modifier.weight(1f)) {
                    Text("Streak & Badges", color = p.ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("$streakDays-day streak · Swipe the pass", color = p.mute, fontSize = 12.sp)
                }
                Row(
                    Modifier
                        .padding(end = 10.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(p.accSoft)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiveFlameIcon(size = 16.dp)
                    Spacer(Modifier.width(4.dp))
                    Text("${streakDays}d", color = p.acc, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Interactive Swipeable 3-Card Holographic Collector Pass Deck
            var dragAccum by remember { mutableFloatStateOf(0f) }
            val leftSlot = (cardSlot + 2) % 3
            val rightSlot = (cardSlot + 1) % 3

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(412.dp)
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                if (dragAccum < -55f) cardSlot = (cardSlot + 1) % 3
                                else if (dragAccum > 55f) cardSlot = (cardSlot + 2) % 3
                                dragAccum = 0f
                            },
                            onDragCancel = { dragAccum = 0f },
                            onHorizontalDrag = { _, dragAmount -> dragAccum += dragAmount }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                // Left peeking card (real softly faded pass details, tappable to bring forward)
                HolographicPassCard(
                    milestone = selectedMilestone,
                    slot = leftSlot,
                    edition = cardData[leftSlot].edition,
                    s1Lbl = cardData[leftSlot].s1Lbl, s1Val = cardData[leftSlot].s1Val, s1Sub = cardData[leftSlot].s1Sub,
                    s2Lbl = cardData[leftSlot].s2Lbl, s2Val = cardData[leftSlot].s2Val, s2Sub = cardData[leftSlot].s2Sub,
                    quote = cardData[leftSlot].quote,
                    unlocked = streakDays >= selectedMilestone.days,
                    isFront = false,
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .height(380.dp)
                        .offset(x = (-32).dp, y = 10.dp)
                        .rotate(-4.5f)
                        .alpha(0.76f)
                        .zIndex(1f)
                        .clickable { cardSlot = leftSlot }
                )

                // Right peeking card (real softly faded pass details, tappable to bring forward)
                HolographicPassCard(
                    milestone = selectedMilestone,
                    slot = rightSlot,
                    edition = cardData[rightSlot].edition,
                    s1Lbl = cardData[rightSlot].s1Lbl, s1Val = cardData[rightSlot].s1Val, s1Sub = cardData[rightSlot].s1Sub,
                    s2Lbl = cardData[rightSlot].s2Lbl, s2Val = cardData[rightSlot].s2Val, s2Sub = cardData[rightSlot].s2Sub,
                    quote = cardData[rightSlot].quote,
                    unlocked = streakDays >= selectedMilestone.days,
                    isFront = false,
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .height(380.dp)
                        .offset(x = 32.dp, y = 10.dp)
                        .rotate(4.5f)
                        .alpha(0.76f)
                        .zIndex(2f)
                        .clickable { cardSlot = rightSlot }
                )

                // Active Front Pass Card
                val dragOffsetDp by animateFloatAsState((dragAccum * 0.25f).coerceIn(-36f, 36f), tween(90), label = "drag")
                HolographicPassCard(
                    milestone = selectedMilestone,
                    slot = cardSlot,
                    edition = activeData.edition,
                    s1Lbl = activeData.s1Lbl, s1Val = activeData.s1Val, s1Sub = activeData.s1Sub,
                    s2Lbl = activeData.s2Lbl, s2Val = activeData.s2Val, s2Sub = activeData.s2Sub,
                    quote = activeData.quote,
                    unlocked = streakDays >= selectedMilestone.days,
                    isFront = true,
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .height(398.dp)
                        .graphicsLayer {
                            translationX = dragOffsetDp
                            rotationZ = dragOffsetDp * 0.08f
                        }
                        .zIndex(5f)
                )
            }

            // Minimalist pagination dots only (no pill switcher buttons)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                repeat(3) { i ->
                    val active = i == cardSlot
                    val w by animateDpAsState(if (active) 22.dp else 7.dp, label = "pw")
                    Box(
                        Modifier
                            .padding(horizontal = 3.dp)
                            .height(7.dp)
                            .width(w)
                            .clip(CircleShape)
                            .background(if (active) p.acc else p.line)
                            .clickable { cardSlot = i }
                    )
                }
            }

            // Share & Save buttons
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { showShareSheet = true },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = p.acc)
                ) {
                    Icon(Icons.Outlined.Share, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share this pass", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = {
                        val bmp = StreakCardExporter.renderPassBitmap(
                            milestone = selectedMilestone,
                            cardSlot = cardSlot,
                            stat1Label = activeData.s1Lbl, stat1Value = activeData.s1Val, stat1Sub = activeData.s1Sub,
                            stat2Label = activeData.s2Lbl, stat2Value = activeData.s2Val, stat2Sub = activeData.s2Sub,
                            quote = activeData.quote,
                            edition = activeData.edition
                        )
                        val ok = StreakCardExporter.saveToGallery(ctx, bmp, "GTask_${selectedMilestone.days}d_${cardSlot + 1}")
                        onToast(if (ok) "Saved to Pictures/GTask" else "Could not save image")
                    },
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, p.line)
                ) {
                    Icon(Icons.Outlined.Download, null, tint = p.ink, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save", color = p.ink)
                }
            }

            // Feature #7: Streak Freeze Shields Card
            if (shieldStatus != null) {
                val shieldCyan = Color(0xFF38BDF8)
                val dayFmt = remember { DateTimeFormatter.ofPattern("MMM d", Locale.US) }
                ArcCard {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🛡️ Streak Freeze Shields", color = p.ink, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                        Surface(color = shieldCyan.copy(alpha = 0.16f), shape = RoundedCornerShape(999.dp)) {
                            Text(
                                "${shieldStatus.availableShields} / ${shieldStatus.maxHeld} Ready",
                                color = shieldCyan,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Earn 1 shield every 7 real study days (${shieldStatus.daysIntoNext}/7 toward next). Bridges a 1-day missed slip without adding fake study hours.",
                        color = p.mute,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    WavyProgressBar(progress = (shieldStatus.daysIntoNext / 7f).coerceIn(0f, 1f), color = shieldCyan)
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = p.line)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f).padding(end = 10.dp)) {
                            Text("Auto-protect 1-day slip", color = p.ink, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                            Text("Spends 1 shield automatically if yesterday was missed", color = p.mute, fontSize = 11.5.sp)
                        }
                        Switch(checked = autoStreakFreezeEnabled, onCheckedChange = onToggleAutoStreakFreeze)
                    }
                    val repDay = shieldStatus.repairableEpochDay
                    if (repDay != null && shieldStatus.availableShields > 0) {
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { onRepairMissedDay(repDay) },
                            modifier = Modifier.fillMaxWidth().height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.acc, contentColor = Color.White)
                        ) {
                            Text(
                                "🛡️ Repair Missed Day (${LocalDate.ofEpochDay(repDay).format(dayFmt)})",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (shieldStatus.usedFreezeEpochDays.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            shieldStatus.usedFreezeEpochDays.take(6).forEach { ep ->
                                Surface(color = shieldCyan.copy(alpha = 0.14f), shape = RoundedCornerShape(999.dp)) {
                                    Text(
                                        "🛡️ ${LocalDate.ofEpochDay(ep).format(dayFmt)}",
                                        color = shieldCyan,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Feature #11: Offline Study Buddies Comparison Card (Zero tasks/notes shared)
            if (myBuddySnapshot != null) {
                fun fmtBuddyHrs(m: Int): String =
                    if (m >= 60) String.format(Locale.US, "%.1fh", m / 60f).removeSuffix(".0h").let { if (it.endsWith("h")) it else "${it}h" }
                    else "${m}m"

                ArcCard {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f).padding(end = 8.dp)) {
                            Text("🤝 Study Buddies (Offline QR)", color = p.ink, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                            Text("Swap streak, crest & hours only — zero tasks or server", color = p.mute, fontSize = 11.5.sp)
                        }
                        Button(
                            onClick = { showBuddyQrDialog = true },
                            shape = RoundedCornerShape(11.dp),
                            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.acc, contentColor = Color.White)
                        ) {
                            Text("Swap QR", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = p.accSoft,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, p.acc.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                                Text("👤 ${myBuddySnapshot.name} (You)", color = p.ink, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                val subjTxt = if (myBuddySnapshot.subject.isNotBlank()) " · ${myBuddySnapshot.subject}" else ""
                                Text("✦ ${myBuddySnapshot.crest}$subjTxt · ${myBuddySnapshot.purityPct}% Pure", color = p.mute, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("🔥 ${myBuddySnapshot.streakDays}d", color = p.acc, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                Text("${fmtBuddyHrs(myBuddySnapshot.weekMinutes)} / 7d", color = p.mute, fontSize = 11.sp)
                            }
                        }
                    }

                    if (buddies.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        buddies.forEach { b ->
                            val maxB = (b.last7Minutes.maxOrNull() ?: 60).coerceAtLeast(60)
                            val daysAgo = ((System.currentTimeMillis() - b.updatedMillis) / 86_400_000L).coerceAtLeast(0L)
                            val syncLbl = when (daysAgo) {
                                0L -> "Synced today"
                                1L -> "Synced yesterday"
                                else -> "Synced ${daysAgo}d ago"
                            }
                            Surface(
                                color = p.bg,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, p.line),
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                            ) {
                                Row(
                                    Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(Modifier.weight(1f).padding(end = 8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(b.name, color = p.ink, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                            Surface(color = p.okSoft, shape = RoundedCornerShape(999.dp)) {
                                                Text("✦ ${b.crest}", color = p.ok, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
                                            }
                                        }
                                        val sbPart = if (b.subject.isNotBlank()) "${b.subject} · " else ""
                                        Text("${sbPart}7d ${fmtBuddyHrs(b.weekMinutes)} · ${b.purityPct}% Pure · $syncLbl", color = p.mute, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Row(
                                        Modifier.height(22.dp).padding(end = 8.dp),
                                        verticalAlignment = Alignment.Bottom,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        b.last7Minutes.take(7).forEach { m ->
                                            val hDp = if (m > 0) (5 + ((m.toFloat() / maxB.toFloat()) * 17f).toInt()).coerceIn(5, 22).dp else 3.dp
                                            Box(
                                                Modifier
                                                    .width(4.dp)
                                                    .height(hDp)
                                                    .clip(RoundedCornerShape(2.dp))
                                                    .background(if (m > 0) p.acc else p.line)
                                            )
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("🔥 ${b.streakDays}d", color = p.acc, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                                        IconButton(
                                            onClick = { onRemoveStudyBuddy(b) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Outlined.Close, contentDescription = "Remove ${b.name}", tint = p.mute, modifier = Modifier.size(15.dp))
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "No study buddies added yet. Tap 'Swap QR' with a friend to keep each other accountable offline!",
                            color = p.mute,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Next crest progress card
            if (nextMilestone != null) {
                ArcCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Next crest · ${nextMilestone.badgeName}", color = p.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("$streakDays / ${nextMilestone.days} days", color = p.acc, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(10.dp))
                    WavyProgressBar(progress = (streakDays.toFloat() / nextMilestone.days.toFloat()).coerceIn(0f, 1f), color = p.acc)
                    Spacer(Modifier.height(6.dp))
                    Text("${nextMilestone.days - streakDays} more unbroken days to unlock ${nextMilestone.label}.", color = p.mute, fontSize = 12.sp)
                }
            }

            // Milestone Icon & Exclusive Theme Reward Preview Card (visible for 90d, 150d, 180d, 270d, 365d even while locked!)
            val milestoneRewardOption = remember(selectedMilestone.days) {
                AppIconOption.entries.firstOrNull { it.requiredStreakDays == selectedMilestone.days && it.requiredStreakDays > 0 }
            }
            if (milestoneRewardOption != null) {
                val reqDays = milestoneRewardOption.requiredStreakDays
                val effectiveBest = maxOf(bestStreak, streakDays)
                val rewardUnlocked = effectiveBest >= reqDays
                val usingThis = currentAppIcon == milestoneRewardOption && rewardUnlocked
                val previewRes = when (milestoneRewardOption) {
                    AppIconOption.LIVING_SKY -> R.drawable.ic_logo_sky_preview
                    AppIconOption.CRIMSON_EMBER -> R.drawable.ic_logo_crimson_preview
                    AppIconOption.SOLSTICE_GOLD -> R.drawable.ic_logo_solstice_preview
                    AppIconOption.AURORA_PRISM -> R.drawable.ic_logo_aurora_preview
                    AppIconOption.ETERNAL_DIAMOND -> R.drawable.ic_logo_eternal_preview
                    AppIconOption.OLED_DEFAULT -> R.drawable.ic_logo_oled_preview
                }
                val hasExclusiveTheme = milestoneRewardOption.pairedTheme != null && milestoneRewardOption.pairedTheme.requiredStreakDays > 0
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = p.accSoft,
                    border = BorderStroke(1.5.dp, if (rewardUnlocked) p.ok else p.acc)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(previewRes),
                                contentDescription = milestoneRewardOption.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(RoundedCornerShape(15.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (rewardUnlocked) "UNLOCKED REWARD" else "${selectedMilestone.shortLabel.uppercase()} REWARD PREVIEW",
                                    color = if (rewardUnlocked) p.ok else p.acc,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.7.sp
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    if (hasExclusiveTheme) "${milestoneRewardOption.title} Logo + Theme" else "${milestoneRewardOption.title} Logo",
                                    color = p.ink,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    if (hasExclusiveTheme)
                                        "Complete a $reqDays-day streak to unlock the ${milestoneRewardOption.title} app logo and its exclusive matching theme."
                                    else
                                        "Complete a $reqDays-day streak to unlock this alternate GTask app logo across your phone.",
                                    color = p.mute,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                        val pt = milestoneRewardOption.pairedTheme
                        if (pt != null) {
                            Spacer(Modifier.height(10.dp))
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(pt.swBg))
                                    .border(1.dp, Color(pt.swAcc).copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(14.dp).clip(CircleShape).background(Color(pt.swAcc)))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Exclusive Theme · ${pt.title}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Text(if (rewardUnlocked) "Unlocked" else "Locked", color = Color(pt.swAcc), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        if (rewardUnlocked) {
                            Button(
                                onClick = {
                                    onSelectAppIcon(if (usingThis) AppIconOption.OLED_DEFAULT else milestoneRewardOption)
                                },
                                modifier = Modifier.fillMaxWidth().height(44.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (usingThis) p.card else p.acc,
                                    contentColor = if (usingThis) p.ink else Color.White
                                )
                            ) {
                                Text(
                                    if (usingThis) "Active · Switch back to Obsidian OLED"
                                    else if (hasExclusiveTheme) "Use ${milestoneRewardOption.title} Logo & Theme"
                                    else "Use ${milestoneRewardOption.title} Logo",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        } else {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Progress to unlock", color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text("${effectiveBest.coerceAtMost(reqDays)} / $reqDays days", color = p.acc, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(6.dp))
                            WavyProgressBar(progress = (effectiveBest.toFloat() / reqDays.toFloat()).coerceIn(0f, 1f), color = p.acc)
                        }
                    }
                }
            }

            // All 9 Living Timepiece Medallions (3x3 grid)
            SectionLabel("All 9 crests · Tap any badge to preview rewards")
            val rows = StreakMilestones.all.chunked(3)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { rowItems ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowItems.forEach { m ->
                            val isUnlocked = streakDays >= m.days
                            val isSelected = selectedMilestone.days == m.days
                            val rewardBadge = AppIconOption.entries.firstOrNull { it.requiredStreakDays == m.days && it.requiredStreakDays > 0 }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { selectedMilestone = m },
                                shape = RoundedCornerShape(16.dp),
                                color = p.card,
                                border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) p.acc else p.line)
                            ) {
                                Column(
                                    Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    LivingBadgeMedallion(milestone = m, size = 60.dp, unlocked = isUnlocked)
                                    Spacer(Modifier.height(8.dp))
                                    Text(m.shortLabel, color = p.ink, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text(
                                        m.badgeName,
                                        color = if (isUnlocked) p.acc else p.mute,
                                        fontSize = 10.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (rewardBadge != null) {
                                        Spacer(Modifier.height(4.dp))
                                        Surface(color = p.accSoft, shape = RoundedCornerShape(999.dp)) {
                                            Text(
                                                if (rewardBadge.requiredStreakDays >= 150) "★ Icon+Theme" else "★ Logo",
                                                color = p.acc,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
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

    if (showShareSheet) {
        ModalBottomSheet(onDismissRequest = { showShareSheet = false }, containerColor = p.card) {
            SharePassBottomSheetContent(
                milestone = selectedMilestone,
                slot = cardSlot,
                edition = activeData.edition,
                s1Lbl = activeData.s1Lbl, s1Val = activeData.s1Val, s1Sub = activeData.s1Sub,
                s2Lbl = activeData.s2Lbl, s2Val = activeData.s2Val, s2Sub = activeData.s2Sub,
                quote = activeData.quote,
                streakDays = streakDays,
                onToast = onToast
            )
        }
    }

    if (showBuddyQrDialog && myBuddySnapshot != null) {
        var nickInput by remember(myBuddySnapshot.name) {
            mutableStateOf(if (myBuddySnapshot.name == "Study Scholar") "" else myBuddySnapshot.name)
        }
        var shareSubj by remember(buddyShareSubject) { mutableStateOf(buddyShareSubject) }
        var smartLinkMode by remember { mutableStateOf(true) }
        var pasteCode by remember { mutableStateOf("") }

        val liveSnapshot = remember(myBuddySnapshot, nickInput, shareSubj) {
            myBuddySnapshot.copy(
                name = nickInput.trim().ifBlank { "Study Scholar" }.take(28),
                subject = if (shareSubj) myBuddySnapshot.subject else ""
            )
        }
        val buddyCode = remember(liveSnapshot) { StudyBuddyCodec.encodeBuddyCode(liveSnapshot) }
        val qrPayload = remember(buddyCode, smartLinkMode) {
            if (smartLinkMode) StudyBuddyCodec.buildSmartBuddyUrl(buddyCode) else buddyCode
        }
        val qrBmp = remember(qrPayload) {
            runCatching { QrMatrixGenerator.encodeToBitmap(qrPayload, 460) }.getOrNull()
        }

        AlertDialog(
            onDismissRequest = {
                onUpdateBuddyProfile(nickInput.trim().take(28), shareSubj)
                showBuddyQrDialog = false
            },
            containerColor = p.card,
            title = { Text("🤝 Study Buddy via Offline QR", color = p.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    OutlinedTextField(
                        value = nickInput,
                        onValueChange = { nickInput = it.take(28) },
                        label = { Text("Your display nickname") },
                        placeholder = { Text("e.g. Bibhas") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Share active course/subject name", color = p.mute, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Switch(checked = shareSubj, onCheckedChange = { shareSubj = it })
                    }
                    Text(
                        "🔒 Shares ONLY nickname, ${liveSnapshot.streakDays}d streak, ${liveSnapshot.crest} crest & weekly hours — zero tasks or notes.",
                        color = p.ok,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HighContrastChip("✨ 1-Tap Camera Link", selected = smartLinkMode, onClick = { smartLinkMode = true })
                        HighContrastChip("🔒 Raw GBUDDY1", selected = !smartLinkMode, onClick = { smartLinkMode = false })
                    }
                    if (qrBmp != null) {
                        Image(
                            bitmap = qrBmp.asImageBitmap(),
                            contentDescription = "Study Buddy QR Code",
                            modifier = Modifier
                                .size(196.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, p.line, RoundedCornerShape(14.dp))
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                onUpdateBuddyProfile(nickInput.trim().take(28), shareSubj)
                                val cb = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cb?.setPrimaryClip(ClipData.newPlainText("GTask Study Buddy", qrPayload))
                                onToast("Study Buddy link copied!")
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("📋 Copy Link", color = p.acc, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                val cb = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                val clip = cb?.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(ctx)?.toString()?.trim().orEmpty()
                                if (clip.isBlank()) {
                                    onToast("Clipboard is empty — copy friend's GBUDDY1 link first")
                                } else {
                                    onUpdateBuddyProfile(nickInput.trim().take(28), shareSubj)
                                    onImportStudyBuddyCode(clip)
                                    showBuddyQrDialog = false
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("⚡ Paste Buddy", color = p.ok, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    HorizontalDivider(color = p.line)
                    OutlinedTextField(
                        value = pasteCode,
                        onValueChange = { pasteCode = it },
                        label = { Text("Or paste friend's GBUDDY1 / #buddy link") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                if (pasteCode.isNotBlank()) {
                    TextButton(onClick = {
                        onUpdateBuddyProfile(nickInput.trim().take(28), shareSubj)
                        onImportStudyBuddyCode(pasteCode.trim())
                        pasteCode = ""
                        showBuddyQrDialog = false
                    }) {
                        Text("Add Buddy", color = p.ok, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onUpdateBuddyProfile(nickInput.trim().take(28), shareSubj)
                    showBuddyQrDialog = false
                }) {
                    Text("Done", color = p.ink)
                }
            }
        )
    }
}

@Composable
private fun HolographicPassCard(
    milestone: StreakMilestone,
    slot: Int,
    edition: String,
    s1Lbl: String, s1Val: String, s1Sub: String,
    s2Lbl: String, s2Val: String, s2Sub: String,
    quote: String,
    unlocked: Boolean,
    isFront: Boolean,
    modifier: Modifier = Modifier
) {
    val paletteColors = milestone.cardColorsArgb[slot.coerceIn(0, 2)].map { Color(it) }
    val shape = RoundedCornerShape(topStart = 54.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp)

    Surface(
        modifier = modifier,
        shape = shape,
        shadowElevation = if (isFront) 14.dp else 4.dp,
        border = BorderStroke(1.2.dp, Color.White.copy(alpha = if (isFront) 0.45f else 0.2f))
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(paletteColors))
        ) {
            // Soft readability scrim at bottom
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.06f), Color.Black.copy(alpha = 0.56f))))
            )

            Row(Modifier.fillMaxSize()) {
                // Main Pass Body
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight().padding(start = 18.dp, end = 12.dp, top = 16.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Medallion + Badge Name
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        LivingBadgeMedallion(milestone = milestone, size = 86.dp, unlocked = unlocked)
                        Spacer(Modifier.height(8.dp))
                        Surface(color = Color.Black.copy(alpha = 0.34f), shape = RoundedCornerShape(999.dp)) {
                            Row(Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                LiveFlameIcon(size = 13.dp)
                                Spacer(Modifier.width(4.dp))
                                Text(milestone.badgeName.uppercase(), color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                            }
                        }
                    }

                    // Milestone headline
                    Column {
                        Text(milestone.label, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(
                            if (unlocked) "${milestone.days} days unbroken · GTask" else "Unlocks at ${milestone.days} days",
                            color = Color.White.copy(alpha = 0.84f),
                            fontSize = 12.sp
                        )
                    }

                    // 2 Stat columns
                    Column {
                        HorizontalDivider(color = Color.White.copy(alpha = 0.25f))
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(Modifier.weight(1f)) {
                                Text(s1Lbl, color = Color.White.copy(alpha = 0.72f), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
                                Text(s1Val, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(s1Sub, color = Color(0xFFFEF08A), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }
                            Column(Modifier.weight(1f)) {
                                Text(s2Lbl, color = Color.White.copy(alpha = 0.72f), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
                                Text(s2Val, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(s2Sub, color = Color.White.copy(alpha = 0.86f), fontSize = 11.sp, maxLines = 1)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.25f))
                        Spacer(Modifier.height(6.dp))
                        Text("“$quote”", color = Color.White.copy(alpha = 0.92f), fontSize = 11.5.sp, fontStyle = FontStyle.Italic, lineHeight = 15.sp, maxLines = 2)
                    }
                }

                // Frosted vertical right collector spine
                Column(
                    modifier = Modifier
                        .width(34.dp)
                        .fillMaxHeight()
                        .background(Color.White.copy(alpha = 0.88f))
                        .padding(vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "2026",
                        color = Color(0xFF18181B),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        "GTASK",
                        color = Color(0xFF18181B),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.rotate(90f),
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        "${slot + 1}/3",
                        color = Color(0xFF18181B),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun SharePassBottomSheetContent(
    milestone: StreakMilestone,
    slot: Int,
    edition: String,
    s1Lbl: String, s1Val: String, s1Sub: String,
    s2Lbl: String, s2Val: String, s2Sub: String,
    quote: String,
    streakDays: Int,
    onToast: (String) -> Unit
) {
    val p = LocalArcPalette.current
    val ctx = LocalContext.current
    var vibe by remember { mutableIntStateOf(0) } // 0 Hype, 1 Chill, 2 Minimal

    val isUnlocked = streakDays >= milestone.days
    val dayWord = if (streakDays == 1) "day" else "days"
    val caption = if (isUnlocked) {
        when (vibe) {
            0 -> "Unlocked ${milestone.badgeName} (${milestone.label}) on GTask! $streakDays unbroken $dayWord — $s1Val ($s1Sub) & $s2Val. #GTask #DeepFocus"
            1 -> "$streakDays quiet $dayWord in a row. Earned ${milestone.badgeName} · ${milestone.label}. “$quote”"
            else -> "${milestone.badgeName} · ${milestone.label} · $streakDays $dayWord unbroken."
        }
    } else {
        when (vibe) {
            0 -> "Chasing ${milestone.badgeName} (${milestone.label}) on GTask! $streakDays/${milestone.days} unbroken $dayWord — $s1Val ($s1Sub) & $s2Val. #GTask #DeepFocus"
            1 -> "$streakDays quiet $dayWord in a row toward ${milestone.badgeName} (${milestone.days}d). “$quote”"
            else -> "Road to ${milestone.badgeName} (${milestone.label}) · $streakDays/${milestone.days} $dayWord on GTask."
        }
    }

    fun exportAndShare(pkg: String?) {
        val bmp = StreakCardExporter.renderPassBitmap(
            milestone = milestone,
            cardSlot = slot,
            stat1Label = s1Lbl, stat1Value = s1Val, stat1Sub = s1Sub,
            stat2Label = s2Lbl, stat2Value = s2Val, stat2Sub = s2Sub,
            quote = quote,
            edition = edition
        )
        val ok = StreakCardExporter.sharePass(ctx, bmp, caption, pkg)
        if (!ok) onToast("Could not open share sheet")
    }

    Column(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Share your pass", color = p.ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)

        // Vibrant high-contrast caption card (gradient border + solid p.card interior + p.ink text)
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(listOf(Color(milestone.primaryHex), Color(milestone.secondaryHex), p.acc)))
                .padding(2.dp)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(p.card)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Hype", "Chill", "Minimal").forEachIndexed { idx, lbl ->
                            HighContrastChip(lbl, selected = vibe == idx, onClick = { vibe = idx })
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable {
                                val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("GTask caption", caption))
                                onToast("Caption copied")
                            },
                        shape = RoundedCornerShape(999.dp),
                        color = p.ink
                    ) {
                        Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.ContentCopy, null, tint = p.bg, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Copy", color = p.bg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Text(caption, color = p.ink, fontSize = 13.5.sp, lineHeight = 19.sp)
            }
        }

        // Social share platform grid
        val targets = listOf(
            Triple("Instagram", "com.instagram.android", Color(0xFFE1306C)),
            Triple("WhatsApp", "com.whatsapp", Color(0xFF25D366)),
            Triple("X", "com.twitter.android", Color(0xFF18181B)),
            Triple("LinkedIn", "com.linkedin.android", Color(0xFF0A66C2)),
            Triple("Snapchat", "com.snapchat.android", Color(0xFFEAB308)),
            Triple("More apps", null, p.acc)
        )
        targets.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (name, pkg, col) ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { exportAndShare(pkg) },
                        shape = RoundedCornerShape(14.dp),
                        color = col.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, col.copy(alpha = 0.35f))
                    ) {
                        Column(Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(name, color = p.ink, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

/**
 * Feature #12: 1080×1920 (9:16) "Day X of [Course/Subject]" Story Card Customizer Dialog.
 */
@Composable
fun StoryCardCustomizerDialog(
    initialDayNumber: Int,
    initialCourseTitle: String,
    initialMilestoneLine: String,
    sessions: List<StudySession>,
    streakDays: Int,
    bestStreak: Int,
    dailyGoalMinutes: Int,
    onDismiss: () -> Unit,
    onToast: (String) -> Unit
) {
    val p = LocalArcPalette.current
    val ctx = LocalContext.current
    var dayText by remember(initialDayNumber) { mutableStateOf(initialDayNumber.coerceAtLeast(1).toString()) }
    var courseTitle by remember(initialCourseTitle) { mutableStateOf(initialCourseTitle.take(44)) }
    var milestoneLine by remember(initialMilestoneLine) { mutableStateOf(initialMilestoneLine.take(72)) }
    var vibe by remember { mutableIntStateOf(0) }

    val today = LocalDate.now()
    val last7 = remember(sessions, today) {
        (6 downTo 0).map { off ->
            val d = today.minusDays(off.toLong())
            val mins = sessions.filter { it.dateEpochDay == d.toEpochDay() }.sumOf { it.durationSeconds } / 60
            d to mins
        }
    }
    val cut7 = today.minusDays(6).toEpochDay()
    val wkSess = remember(sessions, cut7) { sessions.filter { it.dateEpochDay >= cut7 } }
    val purityPct = if (wkSess.isEmpty()) 100 else (wkSess.count { it.distractionCount == 0 && it.pickupCount == 0 } * 100 / wkSess.size)
    val crestName = remember(streakDays, bestStreak) {
        StreakMilestones.all.lastOrNull { maxOf(streakDays, bestStreak) >= it.days }?.badgeName ?: "Spark Starter"
    }

    val safeDay = (dayText.toIntOrNull() ?: 1).coerceIn(1, 9999)
    val previewBmp = remember(p, safeDay, courseTitle, milestoneLine, vibe, last7, streakDays, bestStreak, dailyGoalMinutes, purityPct) {
        StoryCardExporter.renderStoryBitmap(
            palette = p,
            dayNumber = safeDay,
            courseTitle = courseTitle.ifBlank { "Deep Work" },
            milestoneLine = milestoneLine,
            vibe = vibe,
            last7Days = last7,
            streakDays = streakDays,
            bestStreak = bestStreak,
            crestName = crestName,
            dailyGoalMinutes = dailyGoalMinutes,
            purityPct = purityPct
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.card,
        title = {
            Column {
                Text("1080×1920 · 9:16 STORY CARD", color = p.acc, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp)
                Text("📸 “Day X of Course” Card", color = p.ink, fontSize = 17.5.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Image(
                    bitmap = previewBmp.asImageBitmap(),
                    contentDescription = "9:16 Story Card Preview",
                    modifier = Modifier
                        .width(162.dp)
                        .aspectRatio(9f / 16f)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, p.line, RoundedCornerShape(14.dp))
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dayText,
                        onValueChange = { dayText = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text("Day #") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(11.dp),
                        modifier = Modifier.weight(0.38f)
                    )
                    OutlinedTextField(
                        value = courseTitle,
                        onValueChange = { courseTitle = it.take(44) },
                        label = { Text("Course / Subject") },
                        singleLine = true,
                        shape = RoundedCornerShape(11.dp),
                        modifier = Modifier.weight(0.62f)
                    )
                }
                OutlinedTextField(
                    value = milestoneLine,
                    onValueChange = { milestoneLine = it.take(72) },
                    label = { Text("Today's highlight") },
                    singleLine = true,
                    shape = RoundedCornerShape(11.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("✨ Theme Glow", "🖤 Obsidian Gold", "🌌 Aurora Night").forEachIndexed { idx, lbl ->
                        HighContrastChip(lbl, selected = vibe == idx, onClick = { vibe = idx })
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val ok = StoryCardExporter.shareStory(ctx, previewBmp, safeDay, courseTitle, milestoneLine)
                            if (!ok) onToast("Could not open share sheet")
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(11.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = p.acc, contentColor = Color.White)
                    ) {
                        Text("📤 Share 9:16", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            val ok = StoryCardExporter.saveStory(ctx, previewBmp, safeDay, courseTitle)
                            onToast(if (ok) "Saved 1080×1920 Story to Pictures/GTask!" else "Could not save PNG")
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(11.dp),
                        border = BorderStroke(1.dp, p.line)
                    ) {
                        Text("💾 Save PNG", color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val cap = StoryCardExporter.buildCaption(safeDay, courseTitle, milestoneLine)
                val cb = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cb?.setPrimaryClip(ClipData.newPlainText("GTask Story Caption", cap))
                onToast("Story caption copied!")
            }) {
                Text("📋 Copy Caption", color = p.acc, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = p.ink) }
        }
    )
}
