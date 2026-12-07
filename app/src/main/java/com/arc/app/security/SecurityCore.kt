package com.arc.app.security

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.core.content.FileProvider
import com.arc.app.domain.StreakMilestone
import java.io.File
import java.io.FileOutputStream
import java.io.FilterInputStream
import java.io.IOException
import java.io.InputStream
import java.net.InetAddress
import java.net.URI
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object SafeDocumentLimits {
    const val MAX_INPUT_FILE_BYTES: Long = 15L * 1024 * 1024 // 15 MB
    const val MAX_TEXT_BYTES: Long = 2L * 1024 * 1024        // 2 MB
    const val MAX_DOCX_XML_BYTES: Long = 10L * 1024 * 1024   // 10 MB decompressed XML
    const val MAX_ZIP_ENTRIES: Int = 200
    const val MAX_PDF_PAGES: Int = 300
    const val MAX_AI_RESPONSE_BYTES: Long = 512L * 1024      // 512 KB
}

class BoundedInputStream(
    input: InputStream,
    private val maxBytes: Long
) : FilterInputStream(input) {
    private var readSoFar: Long = 0

    override fun read(): Int {
        if (readSoFar >= maxBytes) {
            throw IOException("File exceeds safe size limit (${maxBytes / (1024 * 1024)} MB).")
        }
        val b = super.read()
        if (b >= 0) readSoFar++
        return b
    }

    override fun read(b: ByteArray, off: Int, len: Int): Int {
        if (readSoFar >= maxBytes) {
            throw IOException("File exceeds safe size limit (${maxBytes / (1024 * 1024)} MB).")
        }
        val allowed = minOf(len.toLong(), maxBytes - readSoFar).toInt()
        val count = super.read(b, off, allowed)
        if (count > 0) readSoFar += count
        return count
    }
}

/**
 * Encrypts sensitive local secrets (AI API key) using Android Keystore AES-256-GCM
 * with a fresh random 12-byte IV on every write. Stored in a backup-excluded prefs file.
 */
class SecureKeyStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun getOrCreateKey(): SecretKey {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (ks.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }

        val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGen.init(spec)
        return keyGen.generateKey()
    }

    fun saveApiKey(plainKey: String) {
        val trimmed = plainKey.trim()
        if (trimmed.isEmpty()) {
            clearApiKey()
            return
        }
        runCatching {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
            val iv = cipher.iv
            val encrypted = cipher.doFinal(trimmed.toByteArray(Charsets.UTF_8))
            val combined = ByteArray(1 + iv.size + encrypted.size)
            combined[0] = iv.size.toByte()
            System.arraycopy(iv, 0, combined, 1, iv.size)
            System.arraycopy(encrypted, 0, combined, 1 + iv.size, encrypted.size)
            prefs.edit().putString(KEY_API_BLOB, Base64.encodeToString(combined, Base64.NO_WRAP)).apply()
        }
    }

    fun loadApiKey(): String {
        val blob = prefs.getString(KEY_API_BLOB, null) ?: return ""
        return runCatching {
            val raw = Base64.decode(blob, Base64.NO_WRAP)
            if (raw.size < 14) return ""
            val ivLen = raw[0].toInt() and 0xFF
            if (ivLen < 12 || raw.size <= 1 + ivLen) return ""
            val iv = raw.copyOfRange(1, 1 + ivLen)
            val ct = raw.copyOfRange(1 + ivLen, raw.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(ct), Charsets.UTF_8)
        }.getOrDefault("")
    }

    fun hasApiKey(): Boolean = !prefs.getString(KEY_API_BLOB, null).isNullOrBlank()

    fun clearApiKey() {
        prefs.edit().remove(KEY_API_BLOB).apply()
    }

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "gtask_aes256_gcm_v1"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val PREFS_NAME = "arc_secrets"
        private const val KEY_API_BLOB = "ai_api_key_gcm"
    }
}

/**
 * Validates URLs before launching external browsers or issuing AI HTTP requests.
 */
object SafeUriLauncher {
    fun isSafeWebUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty() || trimmed.length > 2048) return false
        return runCatching {
            val uri = URI(trimmed)
            val scheme = uri.scheme?.lowercase()
            (scheme == "https" || scheme == "http") &&
                !uri.host.isNullOrBlank() &&
                uri.rawUserInfo.isNullOrBlank()
        }.getOrDefault(false)
    }

    fun validateHttpsEndpoint(rawUrl: String): URI {
        val uri = URI(rawUrl.trim())
        if (!uri.scheme.equals("https", ignoreCase = true)) {
            throw SecurityException("AI endpoint must use HTTPS for API key protection.")
        }
        if (!uri.rawUserInfo.isNullOrBlank()) {
            throw SecurityException("Embedded credentials in URLs are blocked for security.")
        }
        val host = uri.host ?: throw SecurityException("AI endpoint is missing a valid host.")
        if (host.equals("localhost", ignoreCase = true) ||
            host.endsWith(".local", ignoreCase = true) ||
            host.endsWith(".internal", ignoreCase = true)
        ) {
            throw SecurityException("Local or private network AI endpoints are blocked.")
        }
        val addresses = InetAddress.getAllByName(host)
        for (addr in addresses) {
            if (addr.isLoopbackAddress ||
                addr.isLinkLocalAddress ||
                addr.isSiteLocalAddress ||
                addr.isAnyLocalAddress ||
                addr.isMulticastAddress ||
                isPrivateOrReservedBytes(addr.address)
            ) {
                throw SecurityException("Private/internal network addresses are blocked for security.")
            }
        }
        return uri
    }

    private fun isPrivateOrReservedBytes(raw: ByteArray): Boolean {
        if (raw.size == 4) {
            val b0 = raw[0].toInt() and 0xFF
            val b1 = raw[1].toInt() and 0xFF
            // Block CGNAT 100.64.0.0/10, 0.0.0.0/8, 127.0.0.0/8, 169.254.0.0/16
            if (b0 == 0 || b0 == 127) return true
            if (b0 == 100 && b1 in 64..127) return true
            if (b0 == 169 && b1 == 254) return true
        } else if (raw.size == 16) {
            val b0 = raw[0].toInt() and 0xFF
            // Block IPv6 Unique Local Addresses (fc00::/7)
            if ((b0 and 0xFE) == 0xFC) return true
        }
        return false
    }

    fun openSafeWebLink(context: Context, rawUrl: String): Boolean {
        if (!isSafeWebUrl(rawUrl)) return false
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl.trim())).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}

/**
 * Renders a crisp holographic Streak Pass PNG and shares it via scoped FileProvider
 * (never file:// URIs) or saves it to Photos via MediaStore.
 */
object StreakCardExporter {
    private const val SUBDIR = "shared_passes"

    fun cleanupStaleExports(context: Context) {
        runCatching {
            val dir = File(context.cacheDir, SUBDIR)
            if (!dir.exists()) return
            val cutoff = System.currentTimeMillis() - 24L * 3600L * 1000L
            dir.listFiles()?.filter { it.lastModified() < cutoff }?.forEach { it.delete() }
        }
    }

    fun renderPassBitmap(
        milestone: StreakMilestone,
        cardSlot: Int,
        stat1Label: String,
        stat1Value: String,
        stat1Sub: String,
        stat2Label: String,
        stat2Value: String,
        stat2Sub: String,
        quote: String,
        edition: String
    ): Bitmap {
        val w = 1080
        val h = 1480
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        // Background canvas
        c.drawColor(Color.parseColor("#0B0E18"))

        val cardRect = RectF(64f, 80f, w - 64f, h - 80f)
        val radii = floatArrayOf(160f, 160f, 44f, 44f, 44f, 44f, 44f, 44f)
        val path = android.graphics.Path().apply { addRoundRect(cardRect, radii, android.graphics.Path.Direction.CW) }

        val colors = milestone.cardColorsArgb[cardSlot.coerceIn(0, 2)]
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cardRect.left, cardRect.top, cardRect.right, cardRect.bottom,
                colors, null, Shader.TileMode.CLAMP
            )
        }
        c.save()
        c.clipPath(path)
        c.drawRect(cardRect, bgPaint)

        // Subtle dark vignette for razor-sharp contrast
        val vig = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, cardRect.top, 0f, cardRect.bottom,
                intArrayOf(Color.argb(30, 12, 12, 24), Color.argb(175, 10, 10, 20)),
                null, Shader.TileMode.CLAMP
            )
        }
        c.drawRect(cardRect, vig)

        // Frosted vertical right spine
        val spineLeft = cardRect.right - 118f
        val spinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(228, 255, 255, 255) }
        c.drawRect(spineLeft, cardRect.top, cardRect.right, cardRect.bottom, spinePaint)

        val spineText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#18181B")
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.18f
        }
        c.save()
        c.rotate(90f, spineLeft + 46f, cardRect.top + 80f)
        c.drawText("2026 GTASK", spineLeft + 46f, cardRect.top + 80f, spineText)
        c.restore()

        val spineSub = Paint(spineText).apply { textSize = 26f; alpha = 185 }
        c.save()
        c.rotate(90f, spineLeft + 48f, cardRect.centerY() - 90f)
        c.drawText(edition, spineLeft + 48f, cardRect.centerY() - 90f, spineSub)
        c.restore()

        val spineNum = Paint(spineText).apply { textSize = 30f; textAlign = Paint.Align.CENTER }
        c.drawText("${cardSlot + 1}/3", (spineLeft + cardRect.right) / 2f, cardRect.bottom - 52f, spineNum)

        // Medallion circle
        val contentCenterX = (cardRect.left + spineLeft) / 2f
        val medY = cardRect.top + 290f
        val medPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = android.graphics.RadialGradient(
                contentCenterX, medY, 170f,
                intArrayOf(colors[0], colors[1], Color.parseColor("#0E0F17")),
                null, Shader.TileMode.CLAMP
            )
        }
        c.drawCircle(contentCenterX, medY, 155f, medPaint)
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 5f
            color = Color.argb(210, 254, 240, 138)
        }
        c.drawCircle(contentCenterX, medY, 155f, rimPaint)

        // Crest shield inside medallion
        val crestPath = android.graphics.Path().apply {
            moveTo(contentCenterX - 66f, medY - 78f)
            lineTo(contentCenterX + 66f, medY - 78f)
            lineTo(contentCenterX + 66f, medY + 34f)
            quadTo(contentCenterX, medY + 95f, contentCenterX, medY + 95f)
            quadTo(contentCenterX, medY + 95f, contentCenterX - 66f, medY + 34f)
            close()
        }
        val crestFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colors[1] }
        c.drawPath(crestPath, crestFill)
        c.drawPath(crestPath, rimPaint)
        c.drawLine(contentCenterX - 84f, medY - 46f, contentCenterX + 84f, medY - 46f, Paint(rimPaint).apply { strokeWidth = 10f })

        // Center star inside crest
        val star = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FEF3C7")
            textSize = 72f
            textAlign = Paint.Align.CENTER
        }
        c.drawText("✦", contentCenterX, medY + 34f, star)

        // Badge pill
        val pillText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        c.drawText("🔥 ${milestone.badgeName.uppercase()}", contentCenterX, medY + 215f, pillText)

        // Bold title
        val leftX = cardRect.left + 64f
        val titleP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 86f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        c.drawText(milestone.label, leftX, medY + 365f, titleP)

        val subP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(225, 255, 255, 255)
            textSize = 34f
        }
        c.drawText("${milestone.days} days unbroken · GTask", leftX, medY + 420f, subP)

        // Divider + 2 columns
        val divY = medY + 475f
        val divP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(100, 255, 255, 255); strokeWidth = 2.5f }
        c.drawLine(leftX, divY, spineLeft - 56f, divY, divP)

        val lblP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(215, 255, 255, 255)
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 48f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val accP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FEF08A")
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val col2X = leftX + 410f
        c.drawText(stat1Label.uppercase(), leftX, divY + 56f, lblP)
        c.drawText(stat1Value.take(15), leftX, divY + 118f, valP)
        c.drawText(stat1Sub.take(22), leftX, divY + 166f, accP)

        c.drawText(stat2Label.uppercase(), col2X, divY + 56f, lblP)
        c.drawText(stat2Value.take(15), col2X, divY + 118f, valP)
        c.drawText(stat2Sub.take(22), col2X, divY + 166f, subP)

        // Quote
        val qDivY = divY + 215f
        c.drawLine(leftX, qDivY, spineLeft - 56f, qDivY, divP)
        val qP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(235, 255, 255, 255)
            textSize = 34f
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        }
        val words = "“$quote”".split(" ")
        var line = ""
        var qy = qDivY + 62f
        for (word in words) {
            val test = if (line.isEmpty()) word else "$line $word"
            if (qP.measureText(test) > (spineLeft - leftX - 64f)) {
                c.drawText(line, leftX, qy, qP)
                line = word
                qy += 46f
            } else {
                line = test
            }
        }
        if (line.isNotEmpty()) c.drawText(line, leftX, qy, qP)

        c.restore()
        return bmp
    }

    fun sharePass(context: Context, bitmap: Bitmap, caption: String, targetPackage: String? = null): Boolean {
        return runCatching {
            val dir = File(context.cacheDir, SUBDIR).apply { mkdirs() }
            val outFile = File(dir, "gtask_streak_${System.currentTimeMillis()}.png")
            FileOutputStream(outFile).use { bitmap.compress(Bitmap.CompressFormat.PNG, 95, it) }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, caption)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                if (!targetPackage.isNullOrBlank()) {
                    setPackage(targetPackage)
                }
            }
            val chooser = if (targetPackage == null || context.packageManager.resolveActivity(sendIntent, 0) == null) {
                sendIntent.setPackage(null)
                Intent.createChooser(sendIntent, "Share GTask Streak Pass")
            } else {
                sendIntent
            }
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }

    fun saveToGallery(context: Context, bitmap: Bitmap, fileName: String): Boolean {
        return runCatching {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "$fileName.png")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/GTask")
                }
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
            context.contentResolver.openOutputStream(uri)?.use {
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, it)
            }
            true
        }.getOrDefault(false)
    }
}
