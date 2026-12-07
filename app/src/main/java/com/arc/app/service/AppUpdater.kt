package com.arc.app.service

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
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

object AppUpdater {
    private const val LATEST_RELEASE_API = "https://api.github.com/repos/BibhasMahata/GTask/releases/latest"
    private const val RELEASES_PAGE = "https://github.com/BibhasMahata/GTask/releases"
    private const val EXPECTED_REPO_PREFIX = "https://github.com/BibhasMahata/GTask/releases/download/"
    private const val MAX_APK_BYTES = 50L * 1024L * 1024L // 50 MB hard cap against storage DoS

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

    fun openUpdateDownloadInBrowser(context: Context, info: AppUpdateInfo): Boolean = runCatching {
        val rawTarget = info.apkDownloadUrl?.takeIf { isTrustedInitialReleaseUrl(it) }
            ?: info.releasePageUrl.takeIf { it.startsWith(RELEASES_PAGE) }
            ?: RELEASES_PAGE
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(rawTarget)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    fun canRequestPackageInstalls(context: Context): Boolean = false

    fun installPermissionIntent(context: Context): Intent? = null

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
