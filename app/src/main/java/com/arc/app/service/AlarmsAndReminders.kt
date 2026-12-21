package com.arc.app.service

import android.app.AlarmManager
import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.arc.app.ArcApplication
import com.arc.app.MainActivity
import com.arc.app.domain.ArcTask
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

class TaskRingScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canScheduleExactAlarms(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) alarmManager.canScheduleExactAlarms() else true

    fun exactAlarmSettingsIntent(): Intent? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else null

    fun scheduleTaskAlarm(task: ArcTask) {
        if (!task.alarmEnabled || task.isDone || task.alarmHour == null || task.alarmMinute == null) {
            cancelTaskAlarm(task.id)
            return
        }
        val now = LocalDateTime.now()
        val time = LocalTime.of(task.alarmHour.coerceIn(0, 23), task.alarmMinute.coerceIn(0, 59))
        val targetDate = when {
            task.dueDate.atTime(time).isAfter(now) -> task.dueDate
            task.recurrence == com.arc.app.domain.RecurrenceRule.NONE -> {
                // Missed one-time task timestamp has already passed — do NOT re-arm it for tomorrow
                cancelTaskAlarm(task.id)
                return
            }
            task.recurrence == com.arc.app.domain.RecurrenceRule.WEEKDAYS -> {
                var cand = if (now.toLocalDate().atTime(time).isAfter(now)) now.toLocalDate() else now.toLocalDate().plusDays(1)
                while (cand.dayOfWeek == java.time.DayOfWeek.SATURDAY || cand.dayOfWeek == java.time.DayOfWeek.SUNDAY) {
                    cand = cand.plusDays(1)
                }
                cand
            }
            task.recurrence == com.arc.app.domain.RecurrenceRule.WEEKLY -> {
                var cand = task.dueDate
                while (!cand.atTime(time).isAfter(now)) cand = cand.plusDays(7)
                cand
            }
            else -> {
                if (now.toLocalDate().atTime(time).isAfter(now)) now.toLocalDate() else now.toLocalDate().plusDays(1)
            }
        }
        val triggerAt = targetDate.atTime(time).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        // Hardened: pass only trusted taskId — service loads title/notes/ringtone from local DB
        val intent = Intent(context, TaskRingAlarmReceiver::class.java).apply {
            action = TaskRingAlarmReceiver.ACTION_TASK_RING_ALARM
            putExtra(EXTRA_TASK_ID, task.id)
        }
        val reqCode = requestCodeForTask(task.id)
        val pi = PendingIntent.getBroadcast(context, reqCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val showIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_TASK_DETAIL_ID, task.id)
        }
        val showPi = PendingIntent.getActivity(context, reqCode + 50_000, showIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        if (canScheduleExactAlarms()) {
            runCatching {
                alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAt, showPi), pi)
                return
            }
        }
        runCatching {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    fun scheduleSnooze(taskId: Long, minutes: Int = 10) {
        val triggerAt = System.currentTimeMillis() + minutes.coerceIn(1, 60) * 60_000L
        val intent = Intent(context, TaskRingAlarmReceiver::class.java).apply {
            action = TaskRingAlarmReceiver.ACTION_TASK_RING_ALARM
            putExtra(EXTRA_TASK_ID, taskId)
            putExtra(EXTRA_IS_SNOOZE, true)
        }
        val reqCode = requestCodeForSnooze(taskId)
        val pi = PendingIntent.getBroadcast(context, reqCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
    }

    fun cancelTaskAlarm(taskId: Long) {
        for (rc in listOf(requestCodeForTask(taskId), requestCodeForSnooze(taskId))) {
            val i = Intent(context, TaskRingAlarmReceiver::class.java).apply { action = TaskRingAlarmReceiver.ACTION_TASK_RING_ALARM }
            val pi = PendingIntent.getBroadcast(context, rc, i, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
            if (pi != null) {
                alarmManager.cancel(pi)
                pi.cancel()
            }
        }
    }

    fun rescheduleAll(tasks: List<ArcTask>) {
        // Schedule a rolling 21-day window (max 80 nearest upcoming alarms) so large multi-month roadmaps
        // never hit Android's 500-concurrent-alarms-per-UID limit, while rolling forward automatically each day
        val todayEpoch = java.time.LocalDate.now().toEpochDay()
        val horizonEpoch = todayEpoch + 21L
        val eligible = tasks
            .filter {
                it.alarmEnabled && !it.isDone && it.alarmHour != null && it.alarmMinute != null &&
                    it.dueEpochDay <= horizonEpoch &&
                    (it.recurrence != com.arc.app.domain.RecurrenceRule.NONE || it.dueEpochDay >= todayEpoch)
            }
            .sortedWith(compareBy<ArcTask> { it.dueEpochDay }.thenBy { it.alarmHour ?: 0 }.thenBy { it.alarmMinute ?: 0 })
            .take(80)
        val scheduledIds = eligible.map { it.id }.toSet()
        tasks.forEach { t ->
            if (t.id !in scheduledIds) cancelTaskAlarm(t.id)
        }
        eligible.forEach { scheduleTaskAlarm(it) }
    }

    private fun requestCodeForTask(taskId: Long): Int = 41_000 + ((taskId % 20_000L).toInt().coerceAtLeast(0))
    private fun requestCodeForSnooze(taskId: Long): Int = 71_000 + ((taskId % 20_000L).toInt().coerceAtLeast(0))

    companion object {
        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_IS_SNOOZE = "extra_is_snooze"
        const val EXTRA_IS_PREVIEW = "extra_is_preview"
    }
}

class TaskRingAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_TASK_RING_ALARM -> {
                val taskId = intent.getLongExtra(TaskRingScheduler.EXTRA_TASK_ID, -1L)
                val svc = Intent(context, TaskRingService::class.java).apply {
                    action = TaskRingService.ACTION_START_RING
                    putExtra(TaskRingScheduler.EXTRA_TASK_ID, taskId)
                    putExtra(TaskRingScheduler.EXTRA_IS_SNOOZE, intent.getBooleanExtra(TaskRingScheduler.EXTRA_IS_SNOOZE, false))
                }
                ContextCompat.startForegroundService(context, svc)
            }
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED" -> {
                val pending = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val app = context.applicationContext as? ArcApplication ?: return@launch
                        app.alarmScheduler.rescheduleAll(app.repository.getAllActiveAlarmTasksSync())
                    } finally {
                        pending.finish()
                    }
                }
            }
        }
    }

    companion object {
        const val ACTION_TASK_RING_ALARM = "com.arc.app.ring.ACTION_TASK_RING_ALARM"
    }
}

class TaskRingService : Service() {
    private var ringtone: Ringtone? = null
    private var vibrator: Vibrator? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_RING) {
            stopAlarmPlayback()
            stopSelf()
            return START_NOT_STICKY
        }
        ensureChannel()
        val app = application as ArcApplication
        val taskId = intent?.getLongExtra(TaskRingScheduler.EXTRA_TASK_ID, -1L) ?: -1L
        val isPreview = intent?.getBooleanExtra(TaskRingScheduler.EXTRA_IS_PREVIEW, false) ?: false
        val isSnooze = intent?.getBooleanExtra(TaskRingScheduler.EXTRA_IS_SNOOZE, false) ?: false

        // Hardened: resolve title/notes/ringtone strictly from local trusted DB (or safe preview defaults)
        val dbTask = if (taskId > 0) app.repository.getTaskByIdSync(taskId) else null
        val title = when {
            isPreview -> "Alarm Test"
            dbTask != null -> dbTask.title
            else -> "GTask Reminder"
        }
        val notes = when {
            isPreview -> "Your custom GTask alarm sound is working."
            dbTask != null -> dbTask.notes.ifBlank { dbTask.subject }
            else -> "Time to focus"
        }
        val ringtoneUriStr = dbTask?.ringtoneUri?.takeIf { it.isNotBlank() }
            ?: app.preferences.settings.value.defaultRingtoneUri

        startForeground(NOTIF_ID, buildAlarmNotification(taskId, title, notes, isPreview, isSnooze))
        startAlarmPlayback(ringtoneUriStr)

        val actIntent = Intent(this, TaskRingActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(TaskRingScheduler.EXTRA_TASK_ID, taskId)
            putExtra(EXTRA_DISPLAY_TITLE, title)
            putExtra(EXTRA_DISPLAY_NOTES, notes)
            putExtra(TaskRingScheduler.EXTRA_IS_PREVIEW, isPreview)
            putExtra(TaskRingScheduler.EXTRA_IS_SNOOZE, isSnooze)
        }
        runCatching { startActivity(actIntent) }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        stopAlarmPlayback()
        super.onDestroy()
    }

    private fun startAlarmPlayback(uriString: String) {
        stopAlarmPlayback()
        runCatching {
            val uri = if (uriString.isNotBlank()) Uri.parse(uriString)
            else RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ringtone = RingtoneManager.getRingtone(this, uri)?.apply {
                audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) isLooping = true
                play()
            }
        }
        runCatching {
            vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 500, 400), 0))
        }
    }

    private fun stopAlarmPlayback() {
        runCatching { ringtone?.stop() }
        ringtone = null
        runCatching { vibrator?.cancel() }
    }

    private fun ensureChannel() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Task Alarms", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Full-screen task alarms"
                    lockscreenVisibility = Notification.VISIBILITY_PRIVATE
                }
            )
        }
    }

    private fun buildAlarmNotification(taskId: Long, title: String, notes: String, isPreview: Boolean, isSnooze: Boolean): Notification {
        val fullIntent = Intent(this, TaskRingActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(TaskRingScheduler.EXTRA_TASK_ID, taskId)
            putExtra(EXTRA_DISPLAY_TITLE, title)
            putExtra(EXTRA_DISPLAY_NOTES, notes)
            putExtra(TaskRingScheduler.EXTRA_IS_PREVIEW, isPreview)
            putExtra(TaskRingScheduler.EXTRA_IS_SNOOZE, isSnooze)
        }
        val fullPi = PendingIntent.getActivity(this, 3001, fullIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val stopIntent = Intent(this, TaskRingService::class.java).apply { action = ACTION_STOP_RING }
        val stopPi = PendingIntent.getService(this, 3002, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(notes)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setFullScreenIntent(fullPi, true)
            .addAction(0, "Dismiss", stopPi)
            .setOngoing(true)
            .build()
    }

    companion object {
        const val ACTION_START_RING = "com.arc.app.ring.START"
        const val ACTION_STOP_RING = "com.arc.app.ring.STOP"
        const val EXTRA_DISPLAY_TITLE = "extra_display_title"
        const val EXTRA_DISPLAY_NOTES = "extra_display_notes"
        private const val CHANNEL_ID = "gtask_alarm_channel"
        private const val NOTIF_ID = 4201

        fun triggerPreview(context: Context) {
            val i = Intent(context, TaskRingService::class.java).apply {
                action = ACTION_START_RING
                putExtra(TaskRingScheduler.EXTRA_IS_PREVIEW, true)
            }
            ContextCompat.startForegroundService(context, i)
        }
    }
}

class TaskRingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            (getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager)?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }

        val taskId = intent.getLongExtra(TaskRingScheduler.EXTRA_TASK_ID, -1L)
        val title = intent.getStringExtra(TaskRingService.EXTRA_DISPLAY_TITLE) ?: "GTask Alarm"
        val notes = intent.getStringExtra(TaskRingService.EXTRA_DISPLAY_NOTES) ?: ""
        val isPreview = intent.getBooleanExtra(TaskRingScheduler.EXTRA_IS_PREVIEW, false)
        val isSnooze = intent.getBooleanExtra(TaskRingScheduler.EXTRA_IS_SNOOZE, false)

        setContent {
            AlarmRingScreen(
                badgeText = when {
                    isPreview -> "ALARM PREVIEW"
                    isSnooze -> "SNOOZED ALARM"
                    else -> "GTASK ALARM"
                },
                title = title,
                notes = notes,
                isPreview = isPreview,
                onStartFocus = {
                    stopRingService()
                    val open = Intent(this, MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        putExtra(MainActivity.EXTRA_OPEN_FOCUS_TASK_ID, taskId)
                    }
                    startActivity(open)
                    finish()
                },
                onSnooze = {
                    stopRingService()
                    if (taskId > 0) (application as ArcApplication).alarmScheduler.scheduleSnooze(taskId, 10)
                    finish()
                },
                onDismiss = {
                    stopRingService()
                    finish()
                }
            )
        }
    }

    private fun stopRingService() {
        startService(Intent(this, TaskRingService::class.java).apply { action = TaskRingService.ACTION_STOP_RING })
    }
}

@Composable
private fun AlarmRingScreen(
    badgeText: String,
    title: String,
    notes: String,
    isPreview: Boolean,
    onStartFocus: () -> Unit,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF141827), Color(0xFF09090E))))
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(Modifier.height(24.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(badgeText, color = Color(0xFFF59E0B), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(Modifier.height(16.dp))
            Text(title, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            if (notes.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(notes, color = Color(0xFFCBD5E1), fontSize = 15.sp, textAlign = TextAlign.Center)
            }
        }
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (!isPreview) {
                Button(
                    onClick = onStartFocus,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
                ) {
                    Text("Start Focus Now", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onSnooze,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Snooze 10m", color = Color.White, fontSize = 15.sp)
                }
            }
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF27272A))
            ) {
                Text(if (isPreview) "Stop Preview" else "Dismiss Alarm", color = Color.White, fontSize = 15.sp)
            }
        }
    }
}

class ReminderScheduler(private val context: Context) {
    fun syncSchedule() {
        val req = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.HOURS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "gtask_daily_reminders",
            ExistingPeriodicWorkPolicy.UPDATE,
            req
        )
    }
}

class ReminderWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as? ArcApplication ?: return Result.success()
        // Background check for newly pushed GitHub Releases & cross-platform Web/ecosystem announcements
        runCatching {
            val upd = AppUpdater.checkForUpdate(applicationContext).getOrNull()
            if (upd?.hasUpdate == true) {
                AppUpdater.notifyNewUpdateIfUnseen(applicationContext, upd)
            } else {
                AppUpdater.fetchLiveAnnouncements().onSuccess { feed ->
                    AppUpdater.notifyNewAnnouncementIfUnseen(applicationContext, feed)
                }
            }
        }
        val settings = app.preferences.settings.value
        val nudge = app.repository.computeSmartStudyNudgeSync()
        // Feature #8: Never disturb during enabled Sleep or Creator/Work Quiet Windows
        if (nudge.isQuietNow) return Result.success()

        val now = LocalTime.now()
        val hour = now.hour
        val nowMins = hour * 60 + now.minute
        val today = LocalDate.now().toEpochDay()
        val pendingTodayTasks = app.repository.tasks.value.filter { it.dueEpochDay <= today && !it.isDone }
        val pendingToday = pendingTodayTasks.size

        val shouldSmartNudge = settings.smartHabitNudgeEnabled &&
            settings.lastSmartNudgeEpochDay != today &&
            pendingToday > 0 &&
            kotlin.math.abs(nowMins - nudge.safeNudgeMinuteOfDay) <= 45
        val shouldMorning = settings.morningReminderEnabled && hour in settings.morningHour..(settings.morningHour + 1)
        val shouldEvening = settings.eveningNudgeEnabled && hour in settings.eveningHour..(settings.eveningHour + 1) && pendingToday > 0

        if (!shouldSmartNudge && !shouldMorning && !shouldEvening) return Result.success()

        if (shouldSmartNudge) {
            app.preferences.update { it.copy(lastSmartNudgeEpochDay = today) }
        }

        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val chId = "gtask_digest_channel"
        if (nm.getNotificationChannel(chId) == null) {
            nm.createNotificationChannel(NotificationChannel(chId, "Daily Summaries", NotificationManager.IMPORTANCE_DEFAULT))
        }
        val title = when {
            shouldSmartNudge -> "Smart Study Nudge"
            shouldMorning -> "Morning summary"
            else -> "Evening check-in"
        }
        val body = when {
            settings.privateLockScreenNotifications -> "Open GTask to check your study schedule."
            shouldSmartNudge -> "Up next: ${pendingTodayTasks.first().title} ($pendingToday task${if (pendingToday == 1) "" else "s"} ready)"
            else -> "You have $pendingToday task${if (pendingToday == 1) "" else "s"} left today."
        }
        val pi = PendingIntent.getActivity(
            applicationContext, 4301,
            Intent(applicationContext, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(applicationContext, chId)
            .setSmallIcon(android.R.drawable.ic_menu_today)
            .setContentTitle(title)
            .setContentText(body)
            .setVisibility(if (settings.privateLockScreenNotifications) NotificationCompat.VISIBILITY_PRIVATE else NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        runCatching { nm.notify(4301, notif) }
        return Result.success()
    }
}
