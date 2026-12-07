package com.arc.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.view.KeyEvent
import kotlin.math.roundToInt
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.arc.app.ArcApplication
import com.arc.app.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter

enum class FocusPhase { SETUP, WAITING, RUNNING, PAUSED }

data class FocusUiState(
    val phase: FocusPhase = FocusPhase.SETUP,
    val title: String = "",
    val subject: String = "Focus",
    val taskId: Long? = null,
    val elapsedSeconds: Int = 0,
    val startedAtMillis: Long = 0L,
    val startedLabel: String = "",
    val silenceNotifications: Boolean = true,
    val vibrateOnFlip: Boolean = true,
    val capMusicVolume: Boolean = true,
    val volumeCapPercent: Int = 35,
    val lastHapticEvent: String = ""
)

class HapticFlipController(private val context: Context) {
    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun buzzFaceDown() {
        runCatching {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            v.vibrate(VibrationEffect.createOneShot(75L, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }

    fun buzzFaceUp() {
        runCatching {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            v.vibrate(VibrationEffect.createWaveform(longArrayOf(0L, 45L, 60L, 45L), -1))
        }
    }
}

class DndController(private val context: Context) {
    private val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private var previousFilter: Int? = null

    fun hasAccess(): Boolean = nm.isNotificationPolicyAccessGranted

    fun enableFocusDnd() {
        if (!hasAccess()) return
        runCatching {
            if (previousFilter == null) previousFilter = nm.currentInterruptionFilter
            nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
        }
    }

    fun restoreDnd() {
        if (!hasAccess()) return
        runCatching {
            previousFilter?.let { nm.setInterruptionFilter(it) }
            previousFilter = null
        }
    }
}

data class NowPlayingState(
    val title: String = "",
    val artist: String = "",
    val albumArt: Bitmap? = null,
    val isPlaying: Boolean = false,
    val hasSessionAccess: Boolean = false
)

/**
 * Lightweight NotificationListenerService used solely by MediaSessionManager
 * to read live song title, artist, album cover art, and exact play/pause state
 * from Spotify / YouTube Music / any active media player.
 */
class GTaskMediaListenerService : NotificationListenerService()

/**
 * Caps Android STREAM_MUSIC volume to 30-40% while Focus Mode is active,
 * monitors accidental volume bumps, restores original volume on finish,
 * reads real MediaSession metadata (song name + cover art + real play/pause state),
 * and controls Spotify / YouTube Music / any active player accurately.
 */
class FocusAudioCapController(private val context: Context) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val sessionManager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
    private val listenerComponent = ComponentName(context, GTaskMediaListenerService::class.java)
    private var previousVolume: Int? = null
    private var activeMaxIndex: Int? = null
    private var receiverRegistered = false

    private val _nowPlaying = MutableStateFlow(NowPlayingState())
    val nowPlaying: StateFlow<NowPlayingState> = _nowPlaying.asStateFlow()

    private val volumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            val cap = activeMaxIndex ?: return
            runCatching {
                val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                if (cur > cap) {
                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, cap, 0)
                }
            }
        }
    }

    fun hasMediaSessionAccess(): Boolean = runCatching {
        val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners") ?: ""
        enabled.contains(context.packageName)
    }.getOrDefault(false)

    fun openMediaSessionAccessSettings() {
        runCatching {
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    private fun getActiveController(): MediaController? {
        if (!hasMediaSessionAccess()) return null
        return runCatching {
            val controllers = sessionManager?.getActiveSessions(listenerComponent).orEmpty()
            controllers.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING }
                ?: controllers.firstOrNull()
        }.getOrNull()
    }

    fun refreshNowPlaying(): NowPlayingState {
        val hasAccess = hasMediaSessionAccess()
        val controller = getActiveController()
        val state = if (controller != null) {
            val meta = controller.metadata
            val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
                ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
                ?: ""
            val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
                ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
                ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)
                ?: ""
            val rawArt = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
                ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
                ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
            val scaledArt = rawArt?.let { bmp ->
                runCatching {
                    if (bmp.width > 128 || bmp.height > 128) Bitmap.createScaledBitmap(bmp, 128, 128, true) else bmp
                }.getOrDefault(bmp)
            }
            val pb = controller.playbackState?.state
            val isPlaying = pb == PlaybackState.STATE_PLAYING || pb == PlaybackState.STATE_BUFFERING
            NowPlayingState(
                title = title.trim(),
                artist = artist.trim(),
                albumArt = scaledArt,
                isPlaying = isPlaying,
                hasSessionAccess = true
            )
        } else {
            NowPlayingState(
                title = "",
                artist = "",
                albumArt = null,
                isPlaying = isMusicActive(),
                hasSessionAccess = hasAccess
            )
        }
        _nowPlaying.value = state
        return state
    }

    fun togglePlayPause() {
        val controller = getActiveController()
        if (controller != null) {
            val isPlayingNow = controller.playbackState?.state == PlaybackState.STATE_PLAYING
            runCatching {
                if (isPlayingNow) controller.transportControls.pause()
                else controller.transportControls.play()
            }
            _nowPlaying.value = _nowPlaying.value.copy(isPlaying = !isPlayingNow)
            return
        }
        // Fallback when Notification Access isn't granted: send explicit PAUSE or PLAY based on real audio state
        val activeNow = isMusicActive()
        sendMediaKey(if (activeNow) KeyEvent.KEYCODE_MEDIA_PAUSE else KeyEvent.KEYCODE_MEDIA_PLAY)
        _nowPlaying.value = _nowPlaying.value.copy(isPlaying = !activeNow)
    }

    fun skipNext() {
        val controller = getActiveController()
        if (controller != null) {
            runCatching { controller.transportControls.skipToNext() }
        } else {
            sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
        }
    }

    fun skipPrevious() {
        val controller = getActiveController()
        if (controller != null) {
            runCatching { controller.transportControls.skipToPrevious() }
        } else {
            sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        }
    }

    fun enableCap(percent: Int) {
        runCatching {
            val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            if (previousVolume == null) previousVolume = curVol
            val clampedPct = percent.coerceIn(20, 50)
            val capIndex = (maxVol * (clampedPct / 100f)).roundToInt().coerceIn(1, maxVol)
            activeMaxIndex = capIndex
            if (curVol > capIndex) {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, capIndex, 0)
            }
            if (!receiverRegistered) {
                val filter = IntentFilter("android.media.VOLUME_CHANGED_ACTION")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    context.registerReceiver(volumeReceiver, filter, Context.RECEIVER_EXPORTED)
                } else {
                    @Suppress("UnspecifiedRegisterReceiverFlag")
                    context.registerReceiver(volumeReceiver, filter)
                }
                receiverRegistered = true
            }
        }
    }

    fun restoreVolume() {
        runCatching {
            if (receiverRegistered) {
                context.unregisterReceiver(volumeReceiver)
                receiverRegistered = false
            }
            activeMaxIndex = null
            previousVolume?.let { prev ->
                val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, prev.coerceIn(0, maxVol), 0)
            }
            previousVolume = null
        }
    }

    fun sendMediaKey(keyCode: Int) {
        runCatching {
            val now = SystemClock.uptimeMillis()
            audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
            audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
        }
    }

    fun isMusicActive(): Boolean = runCatching { audioManager.isMusicActive }.getOrDefault(false)

    fun launchMusicApp(packageName: String): Boolean = runCatching {
        val candidates = if (packageName == "com.spotify.music") {
            listOf("com.spotify.music", "com.spotify.lite")
        } else {
            listOf(packageName)
        }
        for (pkg in candidates) {
            val launch = context.packageManager.getLaunchIntentForPackage(pkg)
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launch)
                return true
            }
        }
        false
    }.getOrDefault(false)
}

/**
 * Monitors accelerometer Z-axis + proximity sensor to reliably detect
 * face-down (screen resting on table) vs face-up (picked up).
 */
class FaceDownDetector(
    context: Context,
    private val onStateChanged: (isFaceDown: Boolean) -> Unit
) : SensorEventListener {
    private val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val prox = sm.getDefaultSensor(Sensor.TYPE_PROXIMITY)

    private var nearProximity = true // default true if device lacks proximity sensor
    private var lastReported: Boolean? = null
    private var candidateDown: Boolean? = null
    private var candidateSince = 0L

    fun start() {
        lastReported = null
        candidateDown = null
        nearProximity = (prox == null)
        accel?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) }
        prox?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) }
    }

    fun stop() {
        sm.unregisterListener(this)
        lastReported = null
        candidateDown = null
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_PROXIMITY -> {
                val maxRange = event.sensor.maximumRange.coerceAtLeast(1f)
                nearProximity = event.values[0] < minOf(maxRange, 4f)
            }
            Sensor.TYPE_ACCELEROMETER -> {
                val ax = kotlin.math.abs(event.values[0])
                val ay = kotlin.math.abs(event.values[1])
                val az = event.values[2]
                val isDownNow = az < -7.6f && ax < 3.5f && ay < 3.5f && nearProximity
                val isUpNow = az > -4.5f || !nearProximity

                val desired = when {
                    isDownNow -> true
                    isUpNow -> false
                    else -> return
                }
                val now = System.currentTimeMillis()
                if (desired != candidateDown) {
                    candidateDown = desired
                    candidateSince = now
                } else if (now - candidateSince >= 450L && desired != lastReported) {
                    lastReported = desired
                    onStateChanged(desired)
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}

class FocusSessionManager(private val app: ArcApplication) {
    private val _state = MutableStateFlow(FocusUiState())
    val state: StateFlow<FocusUiState> = _state.asStateFlow()

    private val haptics = HapticFlipController(app)
    val dnd = DndController(app)
    val audioCap = FocusAudioCapController(app)

    fun updateDraft(
        title: String = _state.value.title,
        subject: String = _state.value.subject,
        taskId: Long? = _state.value.taskId,
        silence: Boolean = _state.value.silenceNotifications,
        vibrate: Boolean = _state.value.vibrateOnFlip,
        capVolume: Boolean = _state.value.capMusicVolume,
        capPercent: Int = _state.value.volumeCapPercent
    ) {
        if (_state.value.phase != FocusPhase.SETUP) return
        _state.value = _state.value.copy(
            title = title,
            subject = subject,
            taskId = taskId,
            silenceNotifications = silence,
            vibrateOnFlip = vibrate,
            capMusicVolume = capVolume,
            volumeCapPercent = capPercent.coerceIn(20, 50)
        )
    }

    fun armSession() {
        val cur = _state.value
        val prefs = app.preferences.settings.value
        _state.value = cur.copy(
            phase = FocusPhase.WAITING,
            title = cur.title.trim().ifBlank { "Focus session" },
            elapsedSeconds = 0,
            startedAtMillis = 0L,
            startedLabel = "",
            silenceNotifications = cur.silenceNotifications && prefs.focusSilenceNotifications,
            vibrateOnFlip = cur.vibrateOnFlip,
            capMusicVolume = cur.capMusicVolume,
            volumeCapPercent = cur.volumeCapPercent.coerceIn(20, 50),
            lastHapticEvent = ""
        )
        val i = Intent(app, FocusSessionService::class.java).apply { action = FocusSessionService.ACTION_ARM }
        ContextCompat.startForegroundService(app, i)
    }

    fun onFaceDownDetected() {
        val cur = _state.value
        if (cur.phase == FocusPhase.WAITING || cur.phase == FocusPhase.PAUSED) {
            val now = System.currentTimeMillis()
            val lbl = cur.startedLabel.ifBlank { LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) }
            _state.value = cur.copy(
                phase = FocusPhase.RUNNING,
                startedAtMillis = if (cur.startedAtMillis == 0L) now else cur.startedAtMillis,
                startedLabel = lbl,
                lastHapticEvent = "Vibrated once · Face-down started"
            )
            if (cur.silenceNotifications) dnd.enableFocusDnd()
            if (cur.capMusicVolume) audioCap.enableCap(cur.volumeCapPercent)
            if (cur.vibrateOnFlip) haptics.buzzFaceDown()
        }
    }

    fun onFaceUpDetected() {
        val cur = _state.value
        if (cur.phase == FocusPhase.RUNNING) {
            _state.value = cur.copy(
                phase = FocusPhase.PAUSED,
                lastHapticEvent = "Vibrated twice · Face-up paused"
            )
            dnd.restoreDnd()
            if (cur.vibrateOnFlip) haptics.buzzFaceUp()
        }
    }

    internal fun tickOneSecond() {
        val cur = _state.value
        if (cur.phase == FocusPhase.RUNNING) {
            _state.value = cur.copy(elapsedSeconds = cur.elapsedSeconds + 1)
        }
    }

    suspend fun finishAndSave(markTaskDone: Boolean) {
        val cur = _state.value
        stopServiceAndRestore()
        if (cur.elapsedSeconds > 0) {
            app.repository.logStudySession(
                title = cur.title.ifBlank { "Focus session" },
                subject = cur.subject.ifBlank { "Focus" },
                durationSeconds = cur.elapsedSeconds,
                taskId = cur.taskId,
                markTaskDone = markTaskDone,
                startMillis = if (cur.startedAtMillis > 0L) cur.startedAtMillis else System.currentTimeMillis()
            )
        }
        _state.value = FocusUiState(
            silenceNotifications = app.preferences.settings.value.focusSilenceNotifications,
            vibrateOnFlip = app.preferences.settings.value.focusVibrateOnFlip,
            capMusicVolume = app.preferences.settings.value.focusCapVolume,
            volumeCapPercent = app.preferences.settings.value.focusVolumeCapPercent
        )
    }

    fun discardSession() {
        stopServiceAndRestore()
        _state.value = FocusUiState(
            silenceNotifications = app.preferences.settings.value.focusSilenceNotifications,
            vibrateOnFlip = app.preferences.settings.value.focusVibrateOnFlip,
            capMusicVolume = app.preferences.settings.value.focusCapVolume,
            volumeCapPercent = app.preferences.settings.value.focusVolumeCapPercent
        )
    }

    private fun stopServiceAndRestore() {
        dnd.restoreDnd()
        audioCap.restoreVolume()
        app.stopService(Intent(app, FocusSessionService::class.java))
    }
}

class FocusSessionService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var tickerJob: Job? = null
    private var detector: FaceDownDetector? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ensureChannel()
        val app = application as ArcApplication
        val manager = app.focusManager

        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        startForeground(NOTIF_ID, buildNotification(manager.state.value))

        if (detector == null) {
            detector = FaceDownDetector(this) { isDown ->
                if (isDown) manager.onFaceDownDetected() else manager.onFaceUpDetected()
                updateNotification(manager.state.value)
            }.also { it.start() }
        }

        if (tickerJob == null) {
            tickerJob = scope.launch {
                while (isActive) {
                    delay(1000L)
                    manager.tickOneSecond()
                    val st = manager.state.value
                    if (st.phase == FocusPhase.SETUP) {
                        stopSelf()
                        break
                    }
                    updateNotification(st)
                }
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        detector?.stop()
        detector = null
        tickerJob?.cancel()
        scope.cancel()
        (application as? ArcApplication)?.focusManager?.dnd?.restoreDnd()
        super.onDestroy()
    }

    private fun ensureChannel() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Focus Mode", NotificationManager.IMPORTANCE_LOW).apply {
                    description = "Shows live elapsed focus time while face-down"
                }
            )
        }
    }

    private fun updateNotification(st: FocusUiState) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID, buildNotification(st))
    }

    private fun buildNotification(st: FocusUiState): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            putExtra(MainActivity.EXTRA_OPEN_TAB, "FOCUS")
        }
        val pi = PendingIntent.getActivity(this, 2001, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val h = st.elapsedSeconds / 3600
        val m = (st.elapsedSeconds % 3600) / 60
        val s = st.elapsedSeconds % 60
        val clock = String.format("%02d:%02d:%02d", h, m, s)
        val statusText = when (st.phase) {
            FocusPhase.WAITING -> "Place phone face-down to start"
            FocusPhase.RUNNING -> "Focusing · $clock"
            FocusPhase.PAUSED -> "Paused at $clock · Flip to resume"
            FocusPhase.SETUP -> "Focus ready"
        }
        val isPrivate = (application as? ArcApplication)?.preferences?.settings?.value?.privateLockScreenNotifications ?: true
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(if (isPrivate) "GTask Focus" else st.title.ifBlank { "GTask Focus" })
            .setContentText(statusText)
            .setOngoing(true)
            .setVisibility(if (isPrivate) NotificationCompat.VISIBILITY_PRIVATE else NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(pi)
            .build()
    }

    companion object {
        const val ACTION_ARM = "com.arc.app.focus.ACTION_ARM"
        const val ACTION_STOP = "com.arc.app.focus.ACTION_STOP"
        private const val CHANNEL_ID = "gtask_focus_channel"
        private const val NOTIF_ID = 4101
    }
}
