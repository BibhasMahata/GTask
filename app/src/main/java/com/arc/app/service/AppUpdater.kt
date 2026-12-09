package com.arc.app.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.content.FileProvider
import com.arc.app.MainActivity
import com.arc.app.ui.components.AppUpdateNote
import com.arc.app.ui.components.UpdateNoteKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

data class AppUpdateInfo(
    val latestTag: String,
    val latestVersion: String,
    val currentVersion: String,
    val hasUpdate: Boolean,
    val apkDownloadUrl: String?,
    val releasePageUrl: String,
    val releaseNotes: String
)

data class LiveAnnouncementFeed(
    val latestTag: String,
    val notes: List<String>,
    val items: List<AppUpdateNote>
)

object AppUpdater {
    private const val LATEST_RELEASE_API = "https://api.github.com/repos/BibhasMahata/GTask/releases/latest"
    private const val LIVE_MANIFEST_RAW_URL = "https://raw.githubusercontent.com/BibhasMahata/GTask/main/docs/version.json"
    private const val LIVE_MANIFEST_PAGES_URL = "https://bibhasmahata.github.io/GTask/version.json"
    private const val RELEASES_PAGE = "https://github.com/BibhasMahata/GTask/releases"
    private const val EXPECTED_REPO_PREFIX = "https://github.com/BibhasMahata/GTask/releases/download/"
    private const val MAX_APK_BYTES = 50L * 1024L * 1024L // 50 MB hard cap against storage DoS
    private const val UPDATES_CHANNEL_ID = "gtask_updates_channel"
    private const val UPDATE_NOTIF_ID = 4390

    /**
     * Parses raw GitHub Release markdown into 1–5 clean human-readable bullet strings
     * showing what was fixed/added in the newly pushed release.
     */
    fun summarizeReleaseNotes(rawNotes: String, maxItems: Int = 4): List<String> {
        if (rawNotes.isBlank()) return emptyList()
        return rawNotes.lineSequence()
            .map { it.trim() }
            .filter { line ->
                line.isNotEmpty() &&
                    !line.startsWith("#") &&
                    !line.startsWith("*(") &&
                    !line.startsWith("---")
            }
            .map { line ->
                line.removePrefix("- ")
                    .removePrefix("* ")
                    .removePrefix("• ")
                    .replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
                    .replace(Regex("`([^`]+)`"), "$1")
                    .replace(Regex("\\[([^\\]]+)]\\([^)]+\\)"), "$1")
                    .trim()
            }
            .filter { it.length >= 6 }
            .take(maxItems)
            .toList()
    }

    /**
     * Posts an Android status-bar notification (once per new release tag) showing
     * what was fixed in the newly pushed update; tapping opens GTask directly into
     * the Notification Corner bottom sheet.
     */
    fun notifyNewUpdateIfUnseen(context: Context, info: AppUpdateInfo) {
        if (!info.hasUpdate || info.latestTag.isBlank()) return
        runCatching {
            val prefs = context.applicationContext.getSharedPreferences("arc_settings", Context.MODE_PRIVATE)
            val lastTag = prefs.getString("last_notified_update_tag", "") ?: ""
            if (lastTag == info.latestTag) return

            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(UPDATES_CHANNEL_ID) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(
                        UPDATES_CHANNEL_ID,
                        "App Updates",
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = "Notifies when a new GTask update is pushed with release fixes"
                    }
                )
            }

            val bullets = summarizeReleaseNotes(info.releaseNotes, maxItems = 4)
            val shortText = bullets.firstOrNull()
                ?: "Tap to see what was fixed and update in-app (all local data stays intact)."
            val bigText = if (bullets.isNotEmpty()) {
                bullets.joinToString("\n") { "• $it" }
            } else {
                shortText
            }

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(MainActivity.EXTRA_OPEN_UPDATES_SHEET, true)
            }
            val pi = PendingIntent.getActivity(
                context,
                4391,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notif = NotificationCompat.Builder(context, UPDATES_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle("GTask ${info.latestTag} Update Available")
                .setContentText(shortText)
                .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
                .setAutoCancel(true)
                .setContentIntent(pi)
                .addAction(0, "See What's Fixed & Update", pi)
                .build()

            nm.notify(UPDATE_NOTIF_ID, notif)
            prefs.edit()
                .putString("last_notified_update_tag", info.latestTag)
                .putString("last_notified_announcement_tag", info.latestTag)
                .apply()
        }
    }

    /**
     * Fetches the shared cross-platform announcements manifest (docs/version.json)
     * so Android users also get notified about Web & ecosystem updates even when
     * no new Android APK reinstall is required.
     */
    suspend fun fetchLiveAnnouncements(): Result<LiveAnnouncementFeed> = withContext(Dispatchers.IO) {
        runCatching {
            var body: String? = null
            for (endpoint in listOf(LIVE_MANIFEST_RAW_URL, LIVE_MANIFEST_PAGES_URL)) {
                val res = runCatching {
                    val conn = (URL("$endpoint?t=${System.currentTimeMillis()}").openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        instanceFollowRedirects = false
                        connectTimeout = 8_000
                        readTimeout = 8_000
                        setRequestProperty("Accept", "application/json")
                        setRequestProperty("User-Agent", "GTask-Android")
                    }
                    val code = conn.responseCode
                    if (code in 200..299) {
                        val txt = conn.inputStream.bufferedReader().use { it.readText() }
                        conn.disconnect()
                        txt
                    } else {
                        conn.disconnect()
                        null
                    }
                }.getOrNull()
                if (!res.isNullOrBlank()) {
                    body = res
                    break
                }
            }
            val raw = body ?: throw IllegalStateException("Could not load version manifest")
            val json = JSONObject(raw)
            val tag = json.optString("tag", json.optString("webVersion", "")).trim()

            val notesList = mutableListOf<String>()
            val notesArr = json.optJSONArray("notes")
            if (notesArr != null) {
                for (i in 0 until minOf(notesArr.length(), 5)) {
                    val line = notesArr.optString(i, "").trim()
                    if (line.isNotBlank()) notesList.add(line)
                }
            }

            val itemsList = mutableListOf<AppUpdateNote>()
            val annArr = json.optJSONArray("announcements")
            if (annArr != null) {
                for (i in 0 until minOf(annArr.length(), 20)) {
                    val obj = annArr.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "").trim().take(24)
                    val ver = obj.optString("version", "").trim().take(24)
                    val title = obj.optString("title", "").trim().take(120)
                    val desc = obj.optString("description", "").trim().take(360)
                    val kindRaw = obj.optString("kind", "NEW").uppercase()
                    val kind = when {
                        kindRaw.startsWith("FIX") -> UpdateNoteKind.FIX
                        kindRaw.startsWith("SEC") -> UpdateNoteKind.SECURITY
                        else -> UpdateNoteKind.NEW
                    }
                    if (id.isNotBlank() && title.isNotBlank() && desc.isNotBlank()) {
                        itemsList.add(AppUpdateNote(id = id, version = ver.ifBlank { "v$id" }, kind = kind, title = title, description = desc))
                    }
                }
            }

            LiveAnnouncementFeed(
                latestTag = tag,
                notes = notesList,
                items = itemsList
            )
        }
    }

    /**
     * Posts a one-time Android status-bar notification when a new ecosystem/Web update
     * is published in docs/version.json (without prompting an unnecessary APK download
     * if the installed Android version is already current).
     */
    fun notifyNewAnnouncementIfUnseen(context: Context, feed: LiveAnnouncementFeed) {
        val tag = feed.latestTag.trim()
        if (tag.isBlank()) return
        runCatching {
            val installedVer = currentVersionName(context)
            val cleanTagVer = tag.removePrefix("v").removePrefix("V").substringBefore(' ').trim()
            // Only push a status-bar alert if the announcement tag is newer than the installed Android version
            if (cleanTagVer.isNotBlank() && compareVersions(cleanTagVer, installedVer) <= 0) return

            val prefs = context.applicationContext.getSharedPreferences("arc_settings", Context.MODE_PRIVATE)
            val lastAnn = prefs.getString("last_notified_announcement_tag", "") ?: ""
            val lastUpd = prefs.getString("last_notified_update_tag", "") ?: ""
            if (tag == lastAnn || tag == lastUpd) return

            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(UPDATES_CHANNEL_ID) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(
                        UPDATES_CHANNEL_ID,
                        "App Updates",
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = "Notifies when a new GTask update is pushed with release fixes"
                    }
                )
            }

            val bullets = feed.notes.ifEmpty {
                feed.items.firstOrNull()?.let { listOf("${it.title}: ${it.description}") } ?: emptyList()
            }
            val shortText = bullets.firstOrNull() ?: "New GTask update published — tap to see what changed."
            val bigText = if (bullets.isNotEmpty()) bullets.joinToString("\n") { "• $it" } else shortText

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(MainActivity.EXTRA_OPEN_UPDATES_SHEET, true)
            }
            val pi = PendingIntent.getActivity(
                context,
                4392,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notif = NotificationCompat.Builder(context, UPDATES_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle("GTask Update · $tag")
                .setContentText(shortText)
                .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
                .setAutoCancel(true)
                .setContentIntent(pi)
                .addAction(0, "See What Changed", pi)
                .build()

            nm.notify(UPDATE_NOTIF_ID + 1, notif)
            prefs.edit().putString("last_notified_announcement_tag", tag).apply()
        }
    }

    fun currentVersionName(context: Context): String = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "2.8"
    }.getOrDefault("2.8")

    fun currentVersionCode(context: Context): Long = runCatching {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode
        else @Suppress("DEPRECATION") info.versionCode.toLong()
    }.getOrDefault(0L)

    fun cleanupStaleUpdates(context: Context) {
        runCatching {
            val dir = File(context.cacheDir, "updates")
            if (dir.exists()) {
                dir.listFiles()?.forEach { runCatching { it.delete() } }
            }
        }
    }

    fun canRequestPackageInstalls(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun installPermissionIntent(context: Context): Intent? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } else {
            null
        }
    }

    suspend fun checkForUpdate(context: Context): Result<AppUpdateInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val current = currentVersionName(context)
            val conn = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = false
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "GTask-Android/$current")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                conn.disconnect()
                throw IllegalStateException("GitHub API returned HTTP $code")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val json = JSONObject(body)
            val tag = json.optString("tag_name", "").trim()
            val latestVer = tag.removePrefix("v").removePrefix("V").ifBlank { current }
            val htmlUrl = json.optString("html_url", RELEASES_PAGE)
            val notes = json.optString("body", "").trim()

            var apkUrl: String? = null
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name", "")
                    val url = asset.optString("browser_download_url", "")
                    if (name.endsWith(".apk", ignoreCase = true) && isTrustedInitialReleaseUrl(url)) {
                        apkUrl = url
                        break
                    }
                }
            }

            AppUpdateInfo(
                latestTag = tag.ifBlank { "v$latestVer" },
                latestVersion = latestVer,
                currentVersion = current,
                hasUpdate = compareVersions(latestVer, current) > 0 && !apkUrl.isNullOrBlank(),
                apkDownloadUrl = apkUrl,
                releasePageUrl = htmlUrl,
                releaseNotes = notes
            )
        }
    }

    suspend fun downloadApk(
        context: Context,
        apkUrl: String,
        versionTag: String,
        onProgress: (Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            require(isTrustedInitialReleaseUrl(apkUrl)) { "Untrusted update download URL" }

            // Clean old cached APKs so cache never bloats
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            updatesDir.listFiles()?.forEach { runCatching { it.delete() } }

            val safeTag = versionTag.replace(Regex("[^A-Za-z0-9._-]"), "")
            val outFile = File(updatesDir, "GTask-${safeTag.ifBlank { "latest" }}.apk")

            // Follow HTTPS redirects strictly within GitHub / GitHub CDN (max 5 hops, zero credentials)
            var currentUrl = apkUrl
            var conn: HttpURLConnection? = null
            for (hop in 0..5) {
                require(if (hop == 0) isTrustedInitialReleaseUrl(currentUrl) else isTrustedGithubRedirectUrl(currentUrl)) {
                    "Redirected to untrusted host"
                }
                val nextConn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    requestMethod = "GET"
                    connectTimeout = 15_000
                    readTimeout = 30_000
                    setRequestProperty("User-Agent", "GTask-Android")
                }
                val code = nextConn.responseCode
                if (code in 301..308) {
                    val loc = nextConn.getHeaderField("Location")
                    nextConn.disconnect()
                    require(!loc.isNullOrBlank()) { "Empty redirect location" }
                    currentUrl = loc
                    continue
                }
                if (code !in 200..299) {
                    nextConn.disconnect()
                    throw IllegalStateException("Download failed with HTTP $code")
                }
                conn = nextConn
                break
            }

            val activeConn = conn ?: throw IllegalStateException("Too many redirects")
            try {
                val totalBytes = activeConn.contentLengthLong
                if (totalBytes > MAX_APK_BYTES) {
                    throw SecurityException("Update APK exceeds 50 MB safety limit")
                }
                var downloaded = 0L
                var lastPct = -1
                activeConn.inputStream.use { input ->
                    FileOutputStream(outFile).use { output ->
                        val buf = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buf)
                            if (read <= 0) break
                            downloaded += read
                            if (downloaded > MAX_APK_BYTES) {
                                throw SecurityException("Update APK exceeded 50 MB safety limit")
                            }
                            output.write(buf, 0, read)
                            if (totalBytes > 0) {
                                val pct = ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                                if (pct != lastPct) {
                                    lastPct = pct
                                    onProgress(pct)
                                }
                            }
                        }
                        output.flush()
                    }
                }
                onProgress(100)
            } finally {
                activeConn.disconnect()
            }

            // Mandatory cryptographic integrity, package ID, & anti-downgrade verification
            try {
                verifyDownloadedApk(context, outFile)
            } catch (sec: Throwable) {
                runCatching { outFile.delete() }
                throw sec
            }

            outFile
        }
    }

    /**
     * Verifies the downloaded APK before invoking Android's Package Installer:
     * 1. Package ID must match com.arc.app exactly (prevents package swap attacks)
     * 2. Version code must be >= installed versionCode (prevents downgrade attacks)
     * 3. SHA-256 signing certificate fingerprint must match the currently installed app's certificate
     */
    private fun verifyDownloadedApk(context: Context, apkFile: File) {
        if (!apkFile.exists() || apkFile.length() < 100_000L) {
            throw SecurityException("Downloaded APK looks incomplete")
        }
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            @Suppress("DEPRECATION")
            PackageManager.GET_SIGNATURES
        }

        val archiveInfo: PackageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.PackageInfoFlags.of(flags.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageArchiveInfo(apkFile.absolutePath, flags)
        } ?: throw SecurityException("Downloaded file is not a valid Android APK")

        if (archiveInfo.packageName != context.packageName) {
            throw SecurityException("APK package mismatch (${archiveInfo.packageName}) — update blocked")
        }

        val archiveVersionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            archiveInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            archiveInfo.versionCode.toLong()
        }
        val installedCode = currentVersionCode(context)
        if (archiveVersionCode < installedCode) {
            throw SecurityException("Downgrade blocked (APK vCode $archiveVersionCode < installed $installedCode)")
        }

        val installedInfo: PackageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(context.packageName, flags)
        }

        val installedCerts = extractCertSha256Set(installedInfo)
        val archiveCerts = extractCertSha256Set(archiveInfo)
        if (installedCerts.isEmpty() || archiveCerts.isEmpty() || installedCerts != archiveCerts) {
            throw SecurityException("APK signing certificate does not match GTask — update aborted")
        }
    }

    private fun extractCertSha256Set(info: PackageInfo): Set<String> {
        val sigBytes: List<ByteArray> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val sInfo = info.signingInfo ?: return emptySet()
            val arr = if (sInfo.hasMultipleSigners()) sInfo.apkContentsSigners else sInfo.signingCertificateHistory
            arr?.map { it.toByteArray() } ?: emptyList()
        } else {
            @Suppress("DEPRECATION")
            info.signatures?.map { it.toByteArray() } ?: emptyList()
        }
        val md = MessageDigest.getInstance("SHA-256")
        return sigBytes.map { bytes ->
            md.reset()
            md.digest(bytes).joinToString("") { "%02x".format(it) }
        }.toSet()
    }

    fun launchInPlaceInstaller(context: Context, apkFile: File): Boolean = runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    private fun isTrustedInitialReleaseUrl(raw: String): Boolean = runCatching {
        val u = URL(raw.trim())
        u.protocol.equals("https", ignoreCase = true) &&
            u.userInfo.isNullOrBlank() &&
            raw.trim().startsWith(EXPECTED_REPO_PREFIX, ignoreCase = false)
    }.getOrDefault(false)

    private fun isTrustedGithubRedirectUrl(raw: String): Boolean = runCatching {
        val u = URL(raw.trim())
        if (!u.protocol.equals("https", ignoreCase = true) || !u.userInfo.isNullOrBlank()) return false
        val h = u.host.lowercase()
        h == "objects.githubusercontent.com" ||
            h == "release-assets.githubusercontent.com" ||
            h.endsWith(".githubusercontent.com")
    }.getOrDefault(false)

    private fun compareVersions(a: String, b: String): Int {
        val pa = a.split('.').map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val pb = b.split('.').map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val maxLen = maxOf(pa.size, pb.size)
        for (i in 0 until maxLen) {
            val va = pa.getOrElse(i) { 0 }
            val vb = pb.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }
}
