package com.arc.app.ui.screens

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arc.app.ArcApplication
import com.arc.app.R
import com.arc.app.domain.AppIconOption
import com.arc.app.domain.ThemePreference
import com.arc.app.domain.UserSettings
import com.arc.app.security.LocalDiagnosticsLogger
import com.arc.app.security.QrMatrixGenerator
import com.arc.app.security.SafeUriLauncher
import com.arc.app.service.AppUpdateInfo
import com.arc.app.service.AppUpdater
import com.arc.app.service.LiveWeatherService
import com.arc.app.service.TaskRingService
import kotlinx.coroutines.launch
import com.arc.app.ui.components.ArcCard
import com.arc.app.ui.components.GuidePillButton
import com.arc.app.ui.components.HighContrastChip
import com.arc.app.ui.components.SectionLabel
import com.arc.app.ui.theme.LocalArcPalette
import com.arc.app.widget.ActivePlanWidgetProvider
import com.arc.app.widget.ArcWidgetUpdater
import com.arc.app.widget.StreakHeatmapWidgetProvider
import com.arc.app.widget.StudyBreakdownWidgetProvider
import com.arc.app.widget.StudyCounterWidgetProvider
import com.arc.app.widget.TaskReminderWidgetProvider
import java.time.LocalDate

@Composable
fun SettingsScreen(
    app: ArcApplication,
    settings: UserSettings,
    bestStreak: Int,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onSelectAppIcon: (AppIconOption) -> Unit,
    onApplyRingtoneToAll: (uri: String, title: String) -> Unit,
    onSaveApiKey: (String) -> Unit,
    onClearApiKey: () -> Unit,
    onClearAllData: () -> Unit,
    onOpenQuickLauncher: () -> Unit = {},
    onOpenFeatureTour: () -> Unit = {},
    onShareStudyPdf: () -> Unit = {},
    onSaveStudyPdf: () -> Unit = {},
    onOpenStudyBuddyQr: () -> Unit = {},
    onOpenGuide: () -> Unit = {},
    onBack: () -> Unit,
    onToast: (String) -> Unit
) {
    val p = LocalArcPalette.current
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val sessions by app.repository.sessions.collectAsState()
    val routineBlocks by app.repository.routineBlocks.collectAsState()
    val smartNudge = remember(sessions, routineBlocks) {
        app.repository.computeSmartStudyNudgeSync(sessions, routineBlocks)
    }
    val installedVersion = remember { AppUpdater.currentVersionName(ctx) }
    var checkingUpdate by remember { mutableStateOf(false) }
    var downloadingUpdate by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableIntStateOf(0) }
    var updateInfo by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var updateStatusMsg by remember { mutableStateOf("Installed v$installedVersion · Keeps all your tasks, plans & streaks") }
    var showAiSection by remember { mutableStateOf(false) }
    var aiEndpoint by remember(settings.aiEndpointUrl) { mutableStateOf(settings.aiEndpointUrl) }
    var aiModel by remember(settings.aiModelName) { mutableStateOf(settings.aiModelName) }
    var aiApiKeyInput by remember { mutableStateOf("") }
    var confirmClearData by remember { mutableStateOf(false) }
    var showQrBeamDialog by remember { mutableStateOf(false) }
    var qrBeamPasteInput by remember { mutableStateOf("") }
    var showLiveCityDialog by remember { mutableStateOf(false) }
    var liveCityInput by remember(settings.liveCityName) { mutableStateOf(settings.liveCityName) }
    var savingLiveCity by remember { mutableStateOf(false) }
    var showDiagnosticsDialog by remember { mutableStateOf(false) }
    var diagRefreshTick by remember { mutableIntStateOf(0) }
    var activeSettingsTab by remember { mutableStateOf("appearance") } // "appearance" | "schedule" | "sync" | "help" | "privacy"

    val exportSyncLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val json = app.repository.exportUniversalSyncJson(
                    themeTitle = settings.theme.title,
                    dailyGoalMinutes = settings.dailyStudyGoalMinutes
                )
                ctx.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                onToast("Exported .gtask sync bundle (ready for Web or Android)")
            }.onFailure { err ->
                onToast("Export failed: ${err.message ?: "storage error"}")
            }
        }
    }

    val importSyncLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val raw = ctx.contentResolver.openInputStream(uri)?.use { inp ->
                        inp.readBytes().let { bytes ->
                            if (bytes.size > 6 * 1024 * 1024) throw IllegalArgumentException("File exceeds 6 MB limit")
                            String(bytes, Charsets.UTF_8)
                        }
                    } ?: throw IllegalArgumentException("Could not read sync file")
                    val (pl, tk, ss) = app.repository.importUniversalSyncJson(raw, merge = true)
                    app.alarmScheduler.rescheduleAll(app.repository.getAllActiveAlarmTasksSync())
                    ArcWidgetUpdater.refreshAll(app)
                    onToast("Synced +$pl plans, +$tk tasks, +$ss sessions!")
                }.onFailure { err ->
                    onToast("Import failed: ${err.message ?: "invalid .gtask/.json file"}")
                }
            }
        }
    }

    val ringtoneLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val uri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                res.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                res.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            }
            if (uri != null) {
                val title = runCatching { RingtoneManager.getRingtone(ctx, uri)?.getTitle(ctx) }.getOrNull() ?: "Custom Alarm"
                onUpdateSettings { it.copy(defaultRingtoneUri = uri.toString(), defaultRingtoneTitle = title) }
                onToast("Default alarm sound: $title")
            }
        }
    }

    fun requestPinWidget(cls: Class<*>, label: String) {
        val mgr = AppWidgetManager.getInstance(ctx)
        if (mgr.isRequestPinAppWidgetSupported) {
            val ok = mgr.requestPinAppWidget(ComponentName(ctx, cls), null, null)
            if (ok) onToast("Confirm $label widget on your home screen")
            else onToast("Add $label from your launcher widget picker")
        } else {
            onToast("Long-press your home screen to add $label widget")
        }
    }

    Column(Modifier.fillMaxSize().background(p.screenBg)) {
        Row(
            Modifier.fillMaxWidth().padding(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back", tint = p.ink) }
                Column {
                    Text("Settings", color = p.ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("5 clean sections — tap a tab below", color = p.mute, fontSize = 11.5.sp)
                }
            }
            GuidePillButton(onClick = onOpenGuide)
        }

        // Clean 5-Category Segmented Tab Bar (matches revamped Web App Settings)
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            listOf(
                "appearance" to "🎨 Appearance",
                "schedule" to "⏰ Alarms & Focus",
                "sync" to "🔄 Sync & Widgets",
                "help" to "❓ Help & Updates",
                "privacy" to "🔒 Privacy & AI"
            ).forEach { (key, lbl) ->
                HighContrastChip(
                    text = lbl,
                    selected = activeSettingsTab == key,
                    onClick = { activeSettingsTab = key }
                )
            }
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (activeSettingsTab == "help") {
            // IN-APP UPDATES (In-place upgrade preserving all local data)
            SectionLabel("App Updates")
            ArcCard(padding = 14.dp) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(Modifier.weight(1f).padding(end = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.SystemUpdate, null, tint = p.acc, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                if (updateInfo?.hasUpdate == true) "GTask ${updateInfo!!.latestTag} ready" else "GTask v$installedVersion",
                                color = p.ink,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(updateStatusMsg, color = p.mute, fontSize = 12.sp)
                        }
                    }
                    Surface(
                        color = if (updateInfo?.hasUpdate == true) p.accSoft else p.okSoft,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            if (updateInfo?.hasUpdate == true) "Update" else "v$installedVersion",
                            color = if (updateInfo?.hasUpdate == true) p.acc else p.ok,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                if (updateInfo?.hasUpdate == true && !updateInfo?.releaseNotes.isNullOrBlank()) {
                    val bullets = remember(updateInfo?.releaseNotes) {
                        AppUpdater.summarizeReleaseNotes(updateInfo?.releaseNotes.orEmpty(), maxItems = 4)
                    }
                    if (bullets.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = p.bg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, p.line)
                        ) {
                            Column(Modifier.padding(10.dp)) {
                                Text(
                                    "WHAT’S FIXED IN ${updateInfo?.latestTag?.uppercase() ?: "THIS UPDATE"}:",
                                    color = p.acc,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(Modifier.height(4.dp))
                                bullets.forEach { b ->
                                    Text("• $b", color = p.ink, fontSize = 11.5.sp, lineHeight = 16.sp)
                                }
                            }
                        }
                    }
                }
                if (downloadingUpdate) {
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (downloadProgress / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                        color = p.acc,
                        trackColor = p.line
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        enabled = !checkingUpdate && !downloadingUpdate,
                        onClick = {
                            checkingUpdate = true
                            updateStatusMsg = "Checking GitHub Releases..."
                            scope.launch {
                                val res = AppUpdater.checkForUpdate(ctx)
                                checkingUpdate = false
                                res.onSuccess { info ->
                                    updateInfo = info
                                    updateStatusMsg = if (info.hasUpdate) {
                                        "New ${info.latestTag} available — tap Update now (all data stays intact)"
                                    } else {
                                        "You're on the latest version (v${info.currentVersion})"
                                    }
                                }.onFailure { err ->
                                    updateStatusMsg = "Could not check updates (${err.message ?: "offline"})"
                                    onToast("Update check failed — check internet connection")
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, p.line)
                    ) {
                        Text(
                            if (checkingUpdate) "Checking..." else "Check for updates",
                            color = p.ink,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (updateInfo?.hasUpdate == true && !updateInfo?.apkDownloadUrl.isNullOrBlank()) {
                        Button(
                            enabled = !downloadingUpdate,
                            onClick = {
                                if (!AppUpdater.canRequestPackageInstalls(ctx)) {
                                    onToast("Allow 'Install unknown apps' for GTask, then tap Update now again")
                                    AppUpdater.installPermissionIntent(ctx)?.let { runCatching { ctx.startActivity(it) } }
                                    return@Button
                                }
                                val info = updateInfo ?: return@Button
                                val url = info.apkDownloadUrl ?: return@Button
                                downloadingUpdate = true
                                downloadProgress = 0
                                updateStatusMsg = "Downloading ${info.latestTag}..."
                                scope.launch {
                                    val res = AppUpdater.downloadApk(ctx, url, info.latestTag) { pct ->
                                        downloadProgress = pct
                                        updateStatusMsg = "Downloading ${info.latestTag} · $pct%"
                                    }
                                    downloadingUpdate = false
                                    res.onSuccess { apkFile ->
                                        updateStatusMsg = "Signature verified ✓ — tap Update in Android installer"
                                        val launched = AppUpdater.launchInPlaceInstaller(ctx, apkFile)
                                        if (!launched) onToast("Could not launch Android installer")
                                    }.onFailure { err ->
                                        updateStatusMsg = err.message ?: "Download or signature verification failed"
                                        onToast(err.message ?: "Update blocked for security")
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.acc)
                        ) {
                            Text(
                                if (downloadingUpdate) "${downloadProgress}%" else "Update now",
                                color = Color.White,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            }

            if (activeSettingsTab == "sync") {
            // PHONE <-> LAPTOP OFFLINE SYNC (.gtask & QR Quick-Beam)
            SectionLabel("Sync My Phone & Laptop")
            ArcCard(padding = 14.dp) {
                Text("100% Offline Transfer (Zero Cloud)", color = p.ink, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "Move full roadmaps, timestamped tasks & streaks between GTask Web App and Android via a .gtask bundle or Quick-Beam QR code.",
                    color = p.mute,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { exportSyncLauncher.launch("gtask-sync-${LocalDate.now()}.gtask.json") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = p.acc)
                    ) {
                        Text("Export .gtask", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = { importSyncLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, p.line)
                    ) {
                        Text("Import .gtask", color = p.ink, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { showQrBeamDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, p.acc.copy(alpha = 0.45f))
                ) {
                    Text("📷 Quick-Beam QR & Sync Code", color = p.acc, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            }

            }

            if (activeSettingsTab == "help") {
            // QUICK LAUNCHER, SHORTCUTS &PLAIN-ENGLISH GUIDE
            SectionLabel("What Does What & Quick Menu")
            ArcCard(padding = 14.dp) {
                Text("Plain-English Feature Guide & Shortcuts", color = p.ink, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "Tap Feature Guide to see what every button in GTask does in plain English, or long-press the GTask home-screen icon for instant shortcuts.",
                    color = p.mute,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onOpenGuide,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = p.acc, contentColor = Color.White)
                ) {
                    Text("📖 Open Plain-English Feature Guide", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onOpenQuickLauncher,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, p.line)
                    ) {
                        Text("⚡ Quick Menu", color = p.ink, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = onOpenFeatureTour,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, p.line)
                    ) {
                        Text("✨ 3-Slide Tour", color = p.ink, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
            }

            if (activeSettingsTab == "appearance") {
            // LOOK — all 21 themes (Live Theme + 16 core/seasonal/accessibility incl. Okabe Daylight & Okabe Midnight + 4 streak-unlock themes)
            SectionLabel("Color Theme · Active: ${settings.theme.title}")
            val themes = ThemePreference.entries
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                themes.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { t ->
                            val unlocked = bestStreak >= t.requiredStreakDays
                            val selected = settings.theme == t && unlocked
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        if (unlocked) {
                                            onUpdateSettings { it.copy(theme = t) }
                                            if (t == ThemePreference.LIVING_SKY && settings.liveCityName.isBlank()) {
                                                liveCityInput = ""
                                                showLiveCityDialog = true
                                            }
                                        } else {
                                            onToast("Complete a ${t.requiredStreakDays}-day streak to unlock ${t.title} theme")
                                        }
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = p.card,
                                border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) p.acc else p.line)
                            ) {
                                Row(Modifier.padding(11.dp).alpha(if (unlocked) 1f else 0.62f), verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(Color(t.swBg))
                                            .border(1.dp, p.line, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (unlocked) {
                                            Box(Modifier.size(13.dp).clip(CircleShape).background(Color(t.swAcc)))
                                        } else {
                                            Icon(Icons.Outlined.Lock, null, tint = Color(t.swAcc), modifier = Modifier.size(14.dp))
                                        }
                                    }
                                    Spacer(Modifier.width(9.dp))
                                    Column {
                                        Text(t.title, color = p.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                        Text(
                                            if (unlocked) t.kind else "${bestStreak.coerceAtMost(t.requiredStreakDays)}/${t.requiredStreakDays}d",
                                            color = if (selected) p.acc else p.mute,
                                            fontSize = 11.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            // Conditional Live Weather City Card — shown STRICTLY ONLY when Live Theme is active!
            if (settings.theme == ThemePreference.LIVING_SKY) {
                ArcCard(padding = 13.dp) {
                    val liveSummary = LiveWeatherService.statusBadgeForToday(settings) ?: "Season & Day/Night Sky"
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                if (settings.liveCityName.isNotBlank()) "📍 Live Weather City: ${settings.liveCityName}"
                                else "📍 Live Weather City: Not set",
                                color = p.ink,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (settings.liveCityName.isNotBlank()) "$liveSummary · Checked every 45m (no GPS permission)"
                                else "$liveSummary · Add your city so Live Theme reacts to real rain & snow",
                                color = p.mute,
                                fontSize = 11.5.sp
                            )
                        }
                        TextButton(onClick = {
                            liveCityInput = settings.liveCityName
                            showLiveCityDialog = true
                        }) {
                            Text(if (settings.liveCityName.isBlank()) "Set city" else "Change", color = p.acc, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // FEATURE #17: ACCESSIBILITY & DISPLAY COMFORT
            SectionLabel("♿ Accessibility & Display Comfort")
            ArcCard(padding = 14.dp) {
                Text("Display text size", color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("Scales typography across all GTask screens without clipping", color = p.mute, fontSize = 11.5.sp)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(100 to "100% Default", 115 to "115% Large", 130 to "130% XL").forEach { (sc, lbl) ->
                        HighContrastChip(
                            text = lbl,
                            selected = settings.fontScalePercent == sc,
                            onClick = {
                                onUpdateSettings { it.copy(fontScalePercent = sc) }
                                onToast("Display text size set to $sc%")
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 8.dp))
                SettingsSwitchRow(
                    title = "Reduce ambient motion & confetti",
                    subtitle = "Pauses falling weather particles, transitions & confetti bursts",
                    checked = settings.reduceMotion,
                    onCheckedChange = { v ->
                        onUpdateSettings { it.copy(reduceMotion = v) }
                        onToast(if (v) "Reduced motion enabled" else "Ambient animations enabled")
                    }
                )
                HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 8.dp))
                Text("Okabe-Ito color-blind-safe high-contrast palettes", color = p.mute, fontSize = 11.5.sp)
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HighContrastChip(
                        text = "♿ Okabe Daylight",
                        selected = settings.theme == ThemePreference.OKABE_DAYLIGHT,
                        onClick = { onUpdateSettings { it.copy(theme = ThemePreference.OKABE_DAYLIGHT) } },
                        modifier = Modifier.weight(1f)
                    )
                    HighContrastChip(
                        text = "♿ Okabe Midnight",
                        selected = settings.theme == ThemePreference.OKABE_MIDNIGHT,
                        onClick = { onUpdateSettings { it.copy(theme = ThemePreference.OKABE_MIDNIGHT) } },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // APP ICON (Default OLED + 5 Streak-Unlockable Icons & Paired Themes)
            SectionLabel("App Icons · Streak Unlocks")
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AppIconOption.entries.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { option ->
                            val unlocked = bestStreak >= option.requiredStreakDays
                            val selected = settings.appIcon == option && unlocked
                            val previewRes = when (option) {
                                AppIconOption.OLED_DEFAULT -> R.drawable.ic_logo_oled_preview
                                AppIconOption.LIVING_SKY -> R.drawable.ic_logo_sky_preview
                                AppIconOption.CRIMSON_EMBER -> R.drawable.ic_logo_crimson_preview
                                AppIconOption.SOLSTICE_GOLD -> R.drawable.ic_logo_solstice_preview
                                AppIconOption.AURORA_PRISM -> R.drawable.ic_logo_aurora_preview
                                AppIconOption.ETERNAL_DIAMOND -> R.drawable.ic_logo_eternal_preview
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectAppIcon(option) },
                                shape = RoundedCornerShape(16.dp),
                                color = p.card,
                                border = BorderStroke(
                                    if (selected) 2.dp else 1.dp,
                                    if (selected) p.acc else p.line
                                )
                            ) {
                                Column(
                                    Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(contentAlignment = Alignment.BottomEnd) {
                                        Image(
                                            painter = painterResource(previewRes),
                                            contentDescription = option.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .alpha(if (unlocked) 1f else 0.55f)
                                        )
                                        if (!unlocked) {
                                            Surface(
                                                color = p.card,
                                                shape = CircleShape,
                                                border = BorderStroke(1.dp, p.line),
                                                modifier = Modifier.size(22.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        Icons.Outlined.Lock,
                                                        contentDescription = "Locked",
                                                        tint = p.acc,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        option.title,
                                        color = p.ink,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    val statusText = when {
                                        selected -> "Active"
                                        unlocked -> "Tap to apply"
                                        else -> "${bestStreak.coerceAtMost(option.requiredStreakDays)} / ${option.requiredStreakDays}d"
                                    }
                                    Text(
                                        statusText,
                                        color = when {
                                            selected -> p.acc
                                            unlocked -> p.ok
                                            else -> p.mute
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            }

            if (activeSettingsTab == "schedule") {
            // REMINDERS & ALARMS
            SectionLabel("Reminders & Alarms")
            ArcCard(padding = 14.dp) {
                SettingsSwitchRow(
                    title = "Morning summary",
                    subtitle = String.format("Daily around %02d:%02d", settings.morningHour, settings.morningMinute),
                    checked = settings.morningReminderEnabled,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(morningReminderEnabled = v) } }
                )
                HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 6.dp))
                SettingsSwitchRow(
                    title = "Evening check-in",
                    subtitle = String.format("Nudge around %02d:%02d if tasks remain", settings.eveningHour, settings.eveningMinute),
                    checked = settings.eveningNudgeEnabled,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(eveningNudgeEnabled = v) } }
                )
                HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 6.dp))
                SettingsSwitchRow(
                    title = "🧠 Smart Habit Nudge & Quiet Hours",
                    subtitle = "Nudges 5m before your usual focus slot · Silent during Sleep & Work blocks",
                    checked = settings.smartHabitNudgeEnabled,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(smartHabitNudgeEnabled = v) } }
                )
                Spacer(Modifier.height(6.dp))
                Surface(
                    color = p.bg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, p.line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val learnedPart = if (smartNudge.learned) {
                        "Learned median start ${smartNudge.habit12h} (${smartNudge.sampleDays}d)"
                    } else {
                        "Default slot (auto-learns after 2+ study days)"
                    }
                    val shiftedPart = if (smartNudge.shiftedOutOfQuiet) " (shifted past Quiet Window)" else ""
                    val quietPart = if (smartNudge.quietBlockCount > 0) {
                        " · Quiet in ${smartNudge.quietBlockCount} block${if (smartNudge.quietBlockCount == 1) "" else "s"}" +
                            if (smartNudge.isQuietNow) " (Quiet now)" else ""
                    } else ""
                    Text(
                        "$learnedPart → Next nudge: ${smartNudge.safeNudge12h}$shiftedPart$quietPart",
                        color = p.mute,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
                HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 6.dp))
                SettingsSwitchRow(
                    title = "Ring full-screen for summaries",
                    subtitle = "Use alarm audio instead of quiet notification",
                    checked = settings.ringUpForDailyDigests,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(ringUpForDailyDigests = v) } }
                )
                HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 8.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable {
                            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Default GTask Alarm Sound")
                                if (settings.defaultRingtoneUri.isNotBlank()) {
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(settings.defaultRingtoneUri))
                                }
                            }
                            runCatching { ringtoneLauncher.launch(intent) }
                                .onFailure { onToast("No system ringtone picker found") }
                        }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Default alarm sound", color = p.ink, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                        Text(settings.defaultRingtoneTitle, color = p.acc, fontSize = 12.5.sp)
                    }
                    Text("Change ›", color = p.mute, fontSize = 12.5.sp)
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onApplyRingtoneToAll(settings.defaultRingtoneUri, settings.defaultRingtoneTitle) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, p.line)
                    ) { Text("Apply to all tasks", color = p.ink, fontSize = 12.5.sp) }
                    Button(
                        onClick = { TaskRingService.triggerPreview(ctx) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = p.accSoft, contentColor = p.acc)
                    ) {
                        Icon(Icons.Outlined.NotificationsActive, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Test alarm", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // FOCUS & DND
            SectionLabel("Focus & Flip Haptics")
            ArcCard(padding = 14.dp) {
                SettingsSwitchRow(
                    title = "Silence notifications by default",
                    subtitle = "Turns on Do Not Disturb while face-down",
                    checked = settings.focusSilenceNotifications,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(focusSilenceNotifications = v) } }
                )
                HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 6.dp))
                SettingsSwitchRow(
                    title = "Vibrate on every flip",
                    subtitle = "1 buzz face-down · 2 buzzes face-up",
                    checked = settings.focusVibrateOnFlip,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(focusVibrateOnFlip = v) } }
                )
                HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 8.dp))
                val hasDnd = app.focusManager.dnd.hasAccess()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Do Not Disturb access", color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text(if (hasDnd) "Granted" else "Needed to silence notifications automatically", color = if (hasDnd) p.ok else p.mute, fontSize = 12.sp)
                    }
                    TextButton(onClick = {
                        runCatching {
                            ctx.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        }
                    }) { Text(if (hasDnd) "Manage" else "Grant", color = p.acc) }
                }
                HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 8.dp))
                Text("Daily study goal", color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(60, 120, 180, 240, 360).forEach { mins ->
                        HighContrastChip(
                            text = "${mins / 60}h",
                            selected = settings.dailyStudyGoalMinutes == mins,
                            onClick = { onUpdateSettings { it.copy(dailyStudyGoalMinutes = mins) } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // PLANNING & EXACT ALARMS
            SectionLabel("Planning & Permissions")
            ArcCard(padding = 14.dp) {
                SettingsSwitchRow(
                    title = "One task per plan day",
                    subtitle = "Combine topic + practice into a single daily card",
                    checked = settings.combineTopicAndAssignment,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(combineTopicAndAssignment = v) } }
                )
                HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 8.dp))
                val exactOk = app.alarmScheduler.canScheduleExactAlarms()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Exact task alarms", color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text(if (exactOk) "Allowed — alarms ring on the minute" else "Tap to allow exact alarm timing", color = if (exactOk) p.ok else p.warn, fontSize = 12.sp)
                    }
                    if (!exactOk) {
                        TextButton(onClick = {
                            app.alarmScheduler.exactAlarmSettingsIntent()?.let { runCatching { ctx.startActivity(it) } }
                        }) { Text("Allow", color = p.acc) }
                    }
                }
            }

            }

            if (activeSettingsTab == "sync") {
            // HOME SCREEN WIDGETS
            SectionLabel("Home Screen Widgets · 5 Styles")
            ArcCard(padding = 14.dp) {
                WidgetRow("Focus Goal Dial (2×2)", "Radial goal progress + 1-tap Flip Focus") { requestPinWidget(StudyCounterWidgetProvider::class.java, "Focus Goal Dial") }
                HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 6.dp))
                WidgetRow("Study Rhythm Graph (4×2)", "Interactive 7-day bars ⇄ Top 3 subjects") { requestPinWidget(StudyBreakdownWidgetProvider::class.java, "Study Rhythm Graph") }
                HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 6.dp))
                WidgetRow("Up Next & Agenda (4×3)", "Checkable home-screen task list & Focus play") { requestPinWidget(TaskReminderWidgetProvider::class.java, "Up Next Agenda") }
                HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 6.dp))
                WidgetRow("35-Day Streak Heatmap (4×2)", "5-week consistency matrix + active crest") { requestPinWidget(StreakHeatmapWidgetProvider::class.java, "Streak Heatmap") }
                HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 6.dp))
                WidgetRow("Active Study Roadmap (4×2)", "Course milestone bar + next scheduled block") { requestPinWidget(ActivePlanWidgetProvider::class.java, "Active Study Roadmap") }
            }

            }

            if (activeSettingsTab == "privacy") {
            // PRIVACY & SECURITY
            SectionLabel("Privacy & Security")
            ArcCard(padding = 14.dp) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.weight(1f).padding(end = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.VerifiedUser, null, tint = p.ok, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Keystore AES-256-GCM", color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("APK cert pinning · Tapjacking guard · No cloud backup", color = p.mute, fontSize = 11.5.sp)
                        }
                    }
                    Surface(color = p.okSoft, shape = RoundedCornerShape(999.dp)) {
                        Text(
                            "Active",
                            color = p.ok,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 8.dp))
                SettingsSwitchRow(
                    title = "Hide screen in Recents",
                    subtitle = "Applies Android FLAG_SECURE to block previews & screenshots",
                    checked = settings.secureScreenRecents,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(secureScreenRecents = v) } }
                )
                HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 6.dp))
                SettingsSwitchRow(
                    title = "Hide details on lock screen",
                    subtitle = "Redacts task titles in focus & summary notifications",
                    checked = settings.privateLockScreenNotifications,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(privateLockScreenNotifications = v) } }
                )
                HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onShareStudyPdf,
                        modifier = Modifier.weight(1.1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = p.accSoft, contentColor = p.acc)
                    ) { Text("📄 Share Report PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    OutlinedButton(
                        onClick = onSaveStudyPdf,
                        modifier = Modifier.weight(0.8f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, p.line)
                    ) { Text("💾 Save PDF", color = p.ink, fontSize = 12.sp) }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onOpenStudyBuddyQr,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, p.line)
                    ) { Text("🤝 Study Buddy QR", color = p.ink, fontSize = 12.sp) }
                    OutlinedButton(
                        onClick = { showDiagnosticsDialog = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, p.line)
                    ) { Text("🩺 Error Log & Bug", color = p.ink, fontSize = 12.sp) }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        SafeUriLauncher.openSafeWebLink(ctx, "https://bibhasmahata.github.io/GTask/privacy.html")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, p.line)
                ) { Text("📜 Hosted Privacy Policy (Zero Telemetry) ↗", color = p.acc, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                HorizontalDivider(color = p.line, modifier = Modifier.padding(vertical = 8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onClearApiKey(); aiApiKeyInput = "" },
                        enabled = settings.hasEncryptedApiKey,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, p.line)
                    ) { Text("Clear API key", color = if (settings.hasEncryptedApiKey) p.ink else p.mute, fontSize = 12.5.sp) }
                    OutlinedButton(
                        onClick = { confirmClearData = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, p.warn.copy(alpha = 0.6f))
                    ) { Text("Clear local data", color = p.warn, fontSize = 12.5.sp) }
                }
            }

            // AI IMPORT (OPTIONAL, ENCRYPTED & HTTPS-ONLY)
            SectionLabel("AI Import (Optional)")
            ArcCard(padding = 14.dp) {
                Row(
                    Modifier.fillMaxWidth().clickable { showAiSection = !showAiSection },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Lock, null, tint = p.acc, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Optional HTTPS AI Cleanup", color = p.ink, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (settings.hasEncryptedApiKey) "Encrypted key saved in Android Keystore" else "Off — GTask parses roadmaps offline by default",
                                color = p.mute,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Icon(if (showAiSection) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, null, tint = p.mute)
                }

                AnimatedVisibility(showAiSection) {
                    Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = aiEndpoint,
                            onValueChange = { aiEndpoint = it },
                            label = { Text("HTTPS Endpoint URL") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = aiModel,
                            onValueChange = { aiModel = it },
                            label = { Text("Model name") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = aiApiKeyInput,
                            onValueChange = { aiApiKeyInput = it },
                            label = { Text(if (settings.hasEncryptedApiKey) "Replace API key (encrypted)" else "API key (stored encrypted)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                val trimmedUrl = aiEndpoint.trim()
                                if (!trimmedUrl.startsWith("https://", ignoreCase = true) || !SafeUriLauncher.isSafeWebUrl(trimmedUrl)) {
                                    onToast("Endpoint must be a valid https:// URL")
                                    return@Button
                                }
                                onUpdateSettings {
                                    it.copy(
                                        aiEndpointUrl = trimmedUrl,
                                        aiModelName = aiModel.trim().ifBlank { "gpt-4o-mini" }
                                    )
                                }
                                if (aiApiKeyInput.isNotBlank()) {
                                    onSaveApiKey(aiApiKeyInput)
                                    aiApiKeyInput = ""
                                }
                                onToast("AI settings saved securely")
                            },
                            modifier = Modifier.fillMaxWidth().height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.acc)
                        ) { Text("Save securely", color = Color.White, fontWeight = FontWeight.SemiBold) }
                    }
                }
            }
            }

            Spacer(Modifier.height(28.dp))
        }
    }

    if (showLiveCityDialog) {
        AlertDialog(
            onDismissRequest = { if (!savingLiveCity) showLiveCityDialog = false },
            containerColor = p.card,
            title = { Text("🌍 Set Your City for Live Theme", color = p.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Type your city once so Live Theme automatically switches to Rain when it rains outside, Snow when it snows, and matches your local season — with zero GPS permission.",
                        color = p.mute,
                        fontSize = 12.5.sp
                    )
                    OutlinedTextField(
                        value = liveCityInput,
                        onValueChange = { liveCityInput = it },
                        label = { Text("City name (e.g. Bhubaneswar, Kolkata, Delhi)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Bhubaneswar", "Kolkata", "Delhi").forEach { sample ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { liveCityInput = sample },
                                color = p.accSoft,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    sample,
                                    color = p.acc,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !savingLiveCity && liveCityInput.isNotBlank(),
                    onClick = {
                        val query = liveCityInput.trim()
                        savingLiveCity = true
                        scope.launch {
                            val res = LiveWeatherService.geocodeAndFetchWeather(query)
                            savingLiveCity = false
                            res.onSuccess { snap ->
                                onUpdateSettings {
                                    it.copy(
                                        liveCityName = snap.cityDisplay,
                                        liveCityLat = snap.latitude,
                                        liveCityLon = snap.longitude,
                                        liveCityPromptDismissed = true,
                                        liveWeatherCode = snap.weatherCode,
                                        liveTempC = snap.tempC,
                                        liveWeatherUpdatedMillis = snap.updatedAtMillis
                                    )
                                }
                                showLiveCityDialog = false
                                onToast("Live weather synced for ${snap.cityDisplay} (${snap.tempC.toInt()}°C)")
                            }.onFailure { err ->
                                onToast(err.message ?: "Could not look up city — check internet or skip")
                            }
                        }
                    }
                ) {
                    Text(if (savingLiveCity) "Checking..." else "Save City", color = p.acc, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !savingLiveCity,
                    onClick = {
                        onUpdateSettings {
                            it.copy(
                                liveCityName = if (liveCityInput.isBlank()) "" else it.liveCityName,
                                liveCityPromptDismissed = true
                            )
                        }
                        showLiveCityDialog = false
                    }
                ) {
                    Text(if (settings.liveCityName.isBlank()) "Skip (Season only)" else "Cancel", color = p.mute)
                }
            }
        )
    }

    if (showQrBeamDialog) {
        var smartLinkQrMode by remember { mutableStateOf(true) }
        val beamCode = remember(showQrBeamDialog) {
            app.repository.exportQuickBeamCode(settings.dailyStudyGoalMinutes)
        }
        val qrPayload = remember(beamCode, smartLinkQrMode) {
            if (smartLinkQrMode) "https://bibhasmahata.github.io/GTask/#beam=$beamCode" else beamCode
        }
        val qrBitmap = remember(qrPayload) {
            runCatching { QrMatrixGenerator.encodeToBitmap(qrPayload, 480) }.getOrNull()
        }
        AlertDialog(
            onDismissRequest = { showQrBeamDialog = false },
            containerColor = p.card,
            title = { Text("Quick-Beam QR & Offline Sync", color = p.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HighContrastChip(
                            text = "✨ 1-Tap Smart Link",
                            selected = smartLinkQrMode,
                            onClick = { smartLinkQrMode = true }
                        )
                        HighContrastChip(
                            text = "🔒 Raw GTASK1",
                            selected = !smartLinkQrMode,
                            onClick = { smartLinkQrMode = false }
                        )
                    }
                    Text(
                        if (smartLinkQrMode) {
                            "Scan this QR from GTask Web (Settings → Quick-Beam → Scan Camera) or any phone/tablet camera — or point your phone camera at the Web App's QR for 1-tap auto-sync!"
                        } else {
                            "Raw offline GTASK1 payload (zero URL prefix) for air-gapped QR scanners & direct paste."
                        },
                        color = p.mute,
                        fontSize = 12.sp
                    )
                    if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "Quick-Beam QR Code",
                            modifier = Modifier
                                .size(204.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, p.line, RoundedCornerShape(14.dp))
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val cb = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cb?.setPrimaryClip(ClipData.newPlainText("GTask Sync Code", qrPayload))
                                onToast("Quick-Beam code copied to clipboard")
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("📋 Copy Code", color = p.acc, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                val cb = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                val clipText = cb?.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(ctx)?.toString()?.trim().orEmpty()
                                if (clipText.isBlank()) {
                                    onToast("Clipboard is empty — copy a sync code first")
                                } else {
                                    scope.launch {
                                        runCatching {
                                            val (pl, tk, ss) = app.repository.importQuickBeamOrJson(clipText)
                                            app.alarmScheduler.rescheduleAll(app.repository.getAllActiveAlarmTasksSync())
                                            ArcWidgetUpdater.refreshAll(app)
                                            qrBeamPasteInput = ""
                                            showQrBeamDialog = false
                                            onToast("Beamed +$pl plans, +$tk tasks, +$ss sessions!")
                                        }.onFailure { err ->
                                            qrBeamPasteInput = clipText
                                            onToast(err.message ?: "Clipboard doesn't contain a GTASK1 code")
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("⚡ Paste & Merge", color = p.ok, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    HorizontalDivider(color = p.line)
                    OutlinedTextField(
                        value = qrBeamPasteInput,
                        onValueChange = { qrBeamPasteInput = it },
                        label = { Text("Or paste GTASK1:... / #beam=... link") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                if (qrBeamPasteInput.isNotBlank()) {
                    TextButton(onClick = {
                        val code = qrBeamPasteInput.trim()
                        scope.launch {
                            runCatching {
                                val (pl, tk, ss) = app.repository.importQuickBeamOrJson(code)
                                app.alarmScheduler.rescheduleAll(app.repository.getAllActiveAlarmTasksSync())
                                ArcWidgetUpdater.refreshAll(app)
                                qrBeamPasteInput = ""
                                showQrBeamDialog = false
                                onToast("Beamed +$pl plans, +$tk tasks, +$ss sessions!")
                            }.onFailure { err ->
                                onToast(err.message ?: "Invalid Quick-Beam code")
                            }
                        }
                    }) { Text("Import Code", color = p.ok, fontWeight = FontWeight.Bold) }
                }
            },
            dismissButton = {
                TextButton(onClick = { showQrBeamDialog = false }) { Text("Close", color = p.ink) }
            }
        )
    }

    if (showDiagnosticsDialog) {
        val entries = remember(showDiagnosticsDialog, diagRefreshTick) {
            LocalDiagnosticsLogger.readEntries(ctx)
        }
        val tasks by app.repository.tasks.collectAsState()
        val plans by app.repository.plans.collectAsState()
        val buddies by app.repository.buddies.collectAsState()
        val reportMd = remember(entries, settings, plans.size, tasks.size, sessions.size, buddies.size) {
            LocalDiagnosticsLogger.buildBugReportMarkdown(
                context = ctx,
                settings = settings,
                plansCount = plans.size,
                tasksCount = tasks.size,
                sessionsCount = sessions.size,
                buddiesCount = buddies.size
            )
        }
        AlertDialog(
            onDismissRequest = { showDiagnosticsDialog = false },
            containerColor = p.card,
            title = {
                Column {
                    Text("ZERO TELEMETRY · LOCAL RING BUFFER", color = p.ok, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp)
                    Text("🩺 Local Diagnostics & Report a Bug", color = p.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "GTask never sends background crash reports or analytics. Up to 40 sanitized events stay strictly on your phone so you can inspect them or attach them when reporting a bug.",
                        color = p.mute,
                        fontSize = 12.sp
                    )
                    Surface(
                        color = p.bg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, p.line),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (entries.isEmpty()) {
                                Text("✓ Zero crashes or runtime errors recorded on this device!", color = p.ok, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            } else {
                                entries.take(12).forEach { e ->
                                    Column {
                                        Text("[${e.isoTime}] ${e.kind.uppercase()} · ${e.source}", color = p.acc, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                        Text(e.message, color = p.ink, fontSize = 11.5.sp)
                                    }
                                    HorizontalDivider(color = p.line)
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val cb = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cb?.setPrimaryClip(ClipData.newPlainText("GTask Bug Report", reportMd))
                                onToast("Sanitized bug report copied!")
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(11.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.acc, contentColor = Color.White)
                        ) { Text("📋 Copy Report", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                        OutlinedButton(
                            onClick = {
                                SafeUriLauncher.openSafeWebLink(ctx, LocalDiagnosticsLogger.buildGitHubIssueUrl(reportMd))
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(11.dp),
                            border = BorderStroke(1.dp, p.line)
                        ) { Text("🐞 GitHub Issue ↗", color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                    }
                    if (entries.isNotEmpty()) {
                        TextButton(
                            onClick = {
                                LocalDiagnosticsLogger.clear(ctx)
                                diagRefreshTick++
                                onToast("Local error log cleared")
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Clear Local Error Log (${entries.size})", color = p.warn, fontSize = 12.sp) }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDiagnosticsDialog = false }) { Text("Close", color = p.ink) }
            }
        )
    }

    if (confirmClearData) {
        AlertDialog(
            onDismissRequest = { confirmClearData = false },
            containerColor = p.card,
            title = { Text("Clear all local data?", color = p.ink) },
            text = { Text("This removes all tasks, study plans, and focus history stored on this device. Your encrypted API key is also cleared.", color = p.mute) },
            confirmButton = {
                TextButton(onClick = {
                    confirmClearData = false
                    onClearAllData()
                }) { Text("Clear everything", color = p.warn, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearData = false }) { Text("Cancel", color = p.ink) }
            }
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val p = LocalArcPalette.current
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, color = p.ink, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = p.mute, fontSize = 12.sp)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun WidgetRow(title: String, subtitle: String, onAdd: () -> Unit) {
    val p = LocalArcPalette.current
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = p.mute, fontSize = 12.sp)
        }
        TextButton(onClick = onAdd) { Text("+ Add", color = p.acc, fontWeight = FontWeight.SemiBold) }
    }
}
