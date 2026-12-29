package com.mangoloads.player.ui.privacy

import android.content.Context
import android.os.Process
import android.os.SystemClock
import com.mangoloads.player.BuildConfig
import java.io.File

/**
 * Records strictly non-sensitive uncaught Java/Kotlin crash metadata to noBackupFilesDir:
 * versionCode, uptime, sanitized thread name, exception class names, and top stack frames.
 * Never writes throwable messages, file paths, media names, URLs, or secrets.
 */
internal object AppCrashRecorder {
    private const val FILE_NAME = "last_crash.txt"
    private const val MAX_FRAMES = 10
    private const val MAX_FILE_BYTES = 8 * 1024
    @Volatile
    private var installed = false

    fun install(context: Context) {
        if (installed) return
        synchronized(this) {
            if (installed) return
            val appContext = context.applicationContext
            val previous = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                try {
                    val uptimeSec = ((SystemClock.elapsedRealtime() - Process.getStartElapsedRealtime()) / 1000L)
                        .coerceAtLeast(0L)
                    val summary = formatCrashSummary(
                        versionCode = BuildConfig.VERSION_CODE,
                        uptimeSec = uptimeSec,
                        threadName = thread.name,
                        throwable = throwable,
                    )
                    File(appContext.noBackupFilesDir, FILE_NAME).writeText(summary, Charsets.UTF_8)
                } catch (_: Throwable) {
                    // Never interfere with default crash handling.
                } finally {
                    previous?.uncaughtException(thread, throwable)
                }
            }
            installed = true
        }
    }

    fun readLastCrashSummary(context: Context): String? = try {
        val file = File(context.noBackupFilesDir, FILE_NAME)
        if (!file.isFile || file.length() <= 0L || file.length() > MAX_FILE_BYTES) null
        else sanitizeCrashLines(file.readLines(Charsets.UTF_8))
    } catch (_: Throwable) {
        null
    }

    internal fun formatCrashSummary(
        versionCode: Int,
        uptimeSec: Long,
        threadName: String?,
        throwable: Throwable,
        maxFrames: Int = MAX_FRAMES,
    ): String = buildString {
        val thread = sanitizeToken(threadName, threadPattern, "unknown")
        val type = sanitizeToken(throwable.javaClass.name, classPattern, "unknown")
        val cause = throwable.cause?.javaClass?.name?.let { sanitizeToken(it, classPattern, "unknown") }
        append("build=").append(versionCode.coerceAtLeast(0))
            .append(" uptime=").append(uptimeSec.coerceAtLeast(0L)).append('s')
            .append(" thread=").append(thread)
            .append(" type=").append(type)
        if (cause != null && cause != type) append(" cause=").append(cause)
        appendLine()
        throwable.stackTrace.take(maxFrames.coerceIn(1, MAX_FRAMES)).forEach { frame ->
            val cls = sanitizeToken(frame.className, classPattern, "unknown")
            val method = sanitizeToken(frame.methodName, methodPattern, "unknown")
            val line = frame.lineNumber.takeIf { it >= 0 } ?: 0
            append("  at ").append(cls).append('.').append(method).append(':').append(line).appendLine()
        }
    }.trimEnd()

    internal fun sanitizeCrashLines(lines: List<String>): String? {
        if (lines.isEmpty()) return null
        val header = lines.first().takeIf(headerPattern::matches) ?: return null
        val frames = lines.drop(1).take(MAX_FRAMES).filter(framePattern::matches)
        return buildString {
            append(header)
            frames.forEach { append('\n').append(it) }
        }
    }

    private fun sanitizeToken(raw: String?, pattern: Regex, fallback: String): String {
        val cleaned = raw?.trim().orEmpty()
        return cleaned.takeIf(pattern::matches) ?: fallback
    }

    private val threadPattern = Regex("[A-Za-z0-9._-]{1,40}")
    private val classPattern = Regex("[A-Za-z0-9.\$_]{1,96}")
    private val methodPattern = Regex("[A-Za-z0-9\$_<>]{1,64}")
    private val headerPattern = Regex("build=[0-9]{1,10} uptime=[0-9]{1,12}s thread=[A-Za-z0-9._-]{1,40} type=[A-Za-z0-9.\$_]{1,96}( cause=[A-Za-z0-9.\$_]{1,96})?")
    private val framePattern = Regex("  at [A-Za-z0-9.\$_]{1,96}\\.[A-Za-z0-9\$_<>]{1,64}:[0-9]{1,8}")
}
