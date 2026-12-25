package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream
import kotlin.math.max

object MediaUtils {
    private const val MAX_DIMENSION = 420
    private const val MAX_BASE64_CHARS = 180_000
    private const val DATA_URL_PREFIX = "data:image/jpeg;base64,"

    fun encodeUriToDataUrl(context: Context, uri: Uri): String? {
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val srcMax = max(boundsOpts.outWidth, boundsOpts.outHeight).coerceAtLeast(1)
            var sampleSize = 1
            while (srcMax / sampleSize > MAX_DIMENSION * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val scale = (MAX_DIMENSION.toFloat() / max(decoded.width, decoded.height).coerceAtLeast(1))
                .coerceAtMost(1f)
            val target = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * scale).toInt().coerceAtLeast(1),
                    (decoded.height * scale).toInt().coerceAtLeast(1),
                    true,
                ).also { if (it !== decoded) decoded.recycle() }
            } else {
                decoded
            }

            var quality = 72
            var encoded: String
            do {
                val out = ByteArrayOutputStream()
                target.compress(Bitmap.CompressFormat.JPEG, quality, out)
                encoded = DATA_URL_PREFIX + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                quality -= 12
            } while (encoded.length > MAX_BASE64_CHARS && quality >= 28)

            target.recycle()
            if (encoded.length <= MAX_BASE64_CHARS) encoded else null
        } catch (_: Exception) {
            null
        }
    }

    fun decodeDataUrl(dataUrl: String?): ImageBitmap? {
        if (dataUrl.isNullOrBlank()) return null
        return try {
            val clean = if (dataUrl.startsWith(DATA_URL_PREFIX)) {
                dataUrl.removePrefix(DATA_URL_PREFIX)
            } else {
                val idx = dataUrl.indexOf(',')
                if (idx >= 0) dataUrl.substring(idx + 1) else dataUrl
            }
            val bytes = Base64.decode(clean, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    fun firstInitial(name: String, fallback: String = "ت"): String {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return fallback
        return trimmed.substring(0, trimmed.offsetByCodePoints(0, 1))
    }

    fun formatRelativeArabic(timestamp: com.google.firebase.Timestamp?): String {
        return formatRelative(timestamp, isEnglish = false)
    }

    fun formatRelative(timestamp: com.google.firebase.Timestamp?, isEnglish: Boolean): String {
        if (timestamp == null) return if (isEnglish) "now" else "الآن"
        val nowMs = System.currentTimeMillis()
        val diffSec = ((nowMs - timestamp.toDate().time) / 1000L).coerceAtLeast(0L)
        return if (isEnglish) {
            when {
                diffSec < 60L -> "now"
                diffSec < 3600L -> "${diffSec / 60L}m"
                diffSec < 86400L -> "${diffSec / 3600L}h"
                else -> "${diffSec / 86400L}d"
            }
        } else {
            when {
                diffSec < 60L -> "الآن"
                diffSec < 3600L -> "منذ ${diffSec / 60L} د"
                diffSec < 86400L -> "منذ ${diffSec / 3600L} س"
                else -> "منذ ${diffSec / 86400L} ي"
            }
        }
    }
}
