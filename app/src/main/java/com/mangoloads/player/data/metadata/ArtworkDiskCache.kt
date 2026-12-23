package com.mangoloads.player.data.metadata

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class ArtworkPaletteColors(
    val dominantColorInt: Int?,
    val vibrantColorInt: Int?,
    val darkMutedColorInt: Int?,
)

/**
 * Persistent artwork cache stored in context.filesDir/artwork/ (never purged by OS like cacheDir).
 */
internal object ArtworkDiskCache {
    private const val ROOT = "artwork"
    private const val TIMEOUT_MS = 15_000

    fun fileFor(context: Context, category: String, key: String, ext: String = "jpg"): File {
        val dir = File(File(context.filesDir, ROOT), category)
        if (!dir.exists()) dir.mkdirs()
        val safeKey = key.replace(Regex("[^A-Za-z0-9._-]"), "_")
        return File(dir, "$safeKey.$ext")
    }

    suspend fun downloadIfMissing(
        context: Context,
        category: String,
        key: String,
        url: String?,
        force: Boolean = false,
    ): String? = withContext(Dispatchers.IO) {
        if (url.isNullOrBlank()) return@withContext null
        val ext = when {
            url.contains(".png", ignoreCase = true) -> "png"
            url.contains(".webp", ignoreCase = true) -> "webp"
            url.contains(".svg", ignoreCase = true) -> "svg"
            else -> "jpg"
        }
        val target = fileFor(context, category, key, ext)
        if (!force && target.isFile && target.length() > 0L) {
            return@withContext target.absolutePath
        }
        runCatching {
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
            }
            try {
                if (conn.responseCode !in 200..299) return@withContext null
                val tmp = File(target.parentFile, "${target.name}.tmp")
                conn.inputStream.use { input ->
                    tmp.outputStream().use { output -> input.copyTo(output) }
                }
                if (tmp.length() > 0L) {
                    if (target.exists()) target.delete()
                    tmp.renameTo(target)
                    target.absolutePath
                } else {
                    tmp.delete()
                    null
                }
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    /** Lightweight deterministic palette sampling without extra AndroidX Palette dependency. */
    suspend fun extractPaletteColors(localPath: String?): ArtworkPaletteColors =
        withContext(Dispatchers.Default) {
            if (localPath.isNullOrBlank()) return@withContext ArtworkPaletteColors(null, null, null)
            val file = File(localPath)
            if (!file.isFile || file.length() == 0L) return@withContext ArtworkPaletteColors(null, null, null)
            runCatching {
                val opts = BitmapFactory.Options().apply { inSampleSize = 16 }
                val bmp = BitmapFactory.decodeFile(localPath, opts)
                    ?: return@withContext ArtworkPaletteColors(null, null, null)
                var rSum = 0L
                var gSum = 0L
                var bSum = 0L
                var count = 0L
                var bestSat = -1f
                var vibrant = Color.rgb(32, 32, 40)
                val hsv = FloatArray(3)
                for (y in 0 until bmp.height step 2) {
                    for (x in 0 until bmp.width step 2) {
                        val px = bmp.getPixel(x, y)
                        val r = Color.red(px)
                        val g = Color.green(px)
                        val b = Color.blue(px)
                        rSum += r
                        gSum += g
                        bSum += b
                        count++
                        Color.RGBToHSV(r, g, b, hsv)
                        if (hsv[1] > bestSat && hsv[2] in 0.25f..0.95f) {
                            bestSat = hsv[1]
                            vibrant = px
                        }
                    }
                }
                bmp.recycle()
                if (count == 0L) return@withContext ArtworkPaletteColors(null, null, null)
                val avgR = (rSum / count).toInt()
                val avgG = (gSum / count).toInt()
                val avgB = (bSum / count).toInt()
                val dominant = Color.rgb(avgR, avgG, avgB)
                val darkMuted = Color.rgb((avgR * 0.22f).toInt(), (avgG * 0.22f).toInt(), (avgB * 0.22f).toInt())
                ArtworkPaletteColors(dominant, vibrant, darkMuted)
            }.getOrDefault(ArtworkPaletteColors(null, null, null))
        }
}
