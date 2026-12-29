package com.mangoloads.player.ui.library

import android.annotation.SuppressLint
import android.system.Os
import com.mangoloads.player.PlayerApplication
import com.mangoloads.player.network.SharedMetadataHttp
import io.github.neoruaa.glasmio.glass.internal.GlassTelemetry
import java.io.File

/**
 * Privacy-safe v8 diagnostic collectors.
 * Emits ONLY fixed bucket labels and integer/long counters — never filenames, paths,
 * URLs, API keys, raw thread names, raw exception messages, or personal data.
 */
internal object DiagnosticCollectorsV8 {
    @SuppressLint("RestrictedApi")
    fun captureGlassTelemetrySummary(): String = runCatching {
        val snap = GlassTelemetry.snapshot()
        "glass_telemetry=$snap"
    }.getOrElse { "glass_telemetry=unavailable" }

    fun captureThreadBuckets(): String {
        val counts = linkedMapOf(
            "main" to 0,
            "RenderThread" to 0,
            "hwui" to 0,
            "DefaultDispatcher" to 0,
            "OkHttp" to 0,
            "ExoPlayer" to 0,
            "MediaCodec" to 0,
            "GLThread" to 0,
            "Binder" to 0,
            "playback-metrics" to 0,
            "other" to 0,
        )
        runCatching {
            Thread.getAllStackTraces().keys.forEach { thread ->
                val n = thread.name.orEmpty()
                val bucket = when {
                    n == "main" -> "main"
                    n.startsWith("RenderThread") -> "RenderThread"
                    n.contains("hwui", ignoreCase = true) -> "hwui"
                    n.startsWith("DefaultDispatcher") -> "DefaultDispatcher"
                    n.startsWith("OkHttp") -> "OkHttp"
                    n.startsWith("ExoPlayer") -> "ExoPlayer"
                    n.contains("MediaCodec", ignoreCase = true) -> "MediaCodec"
                    n.startsWith("GLThread") -> "GLThread"
                    n.startsWith("Binder") -> "Binder"
                    n.startsWith("playback-frame-metrics") || n.startsWith("playback-metrics") -> "playback-metrics"
                    else -> "other"
                }
                counts[bucket] = (counts[bucket] ?: 0) + 1
            }
        }
        return counts.entries.joinToString(",") { "${it.key}=${it.value}" }
    }

    fun captureFdBuckets(): String {
        val counts = linkedMapOf(
            "socket" to 0,
            "pipe" to 0,
            "eventfd" to 0,
            "dmabuf_sync" to 0,
            "ashmem" to 0,
            "jar_apk_so" to 0,
            "db_sqlite" to 0,
            "saf_or_media" to 0,
            "other" to 0,
        )
        runCatching {
            val fdDir = File("/proc/self/fd")
            fdDir.listFiles()?.forEach { entry ->
                val target = runCatching { Os.readlink(entry.absolutePath) }.getOrNull().orEmpty()
                val bucket = when {
                    target.startsWith("socket:") -> "socket"
                    target.startsWith("pipe:") -> "pipe"
                    target.contains("eventfd") -> "eventfd"
                    target.contains("dmabuf") || target.contains("sync_file") -> "dmabuf_sync"
                    target.contains("ashmem") -> "ashmem"
                    target.endsWith(".apk") || target.endsWith(".jar") || target.endsWith(".so") -> "jar_apk_so"
                    target.endsWith(".db") || target.endsWith(".db-wal") || target.endsWith(".db-shm") -> "db_sqlite"
                    target.contains("/media/") || target.contains("/storage/") -> "saf_or_media"
                    else -> "other"
                }
                counts[bucket] = (counts[bucket] ?: 0) + 1
            }
        }
        return counts.entries.joinToString(",") { "${it.key}=${it.value}" }
    }

    fun captureCoilStats(): String {
        val m = PlayerApplication.CoilRuntimeMetrics
        return "coil_hits=${m.hits.get()},coil_misses=${m.misses.get()},coil_decodes=${m.decodeCount.get()}," +
            "coil_decode_ms=${m.totalDecodeMs.get()},coil_max_decode_ms=${m.maxDecodeMs.get()}," +
            "trim_count=${m.trimCount.get()},last_trim=${m.lastTrimLevel.get()}"
    }

    fun captureAddonNetStats(): String =
        SharedMetadataHttp.snapshotStats().entries
            .sortedBy { it.key }
            .joinToString(";") { (provider, s) ->
                "$provider:req=${s.requests.get()},mem=${s.memHits.get()},disk=${s.diskHits.get()}," +
                    "coal=${s.coalesced.get()},2xx=${s.http2xx.get()},4xx=${s.http4xx.get()}," +
                    "5xx=${s.http5xx.get()},to=${s.timeouts.get()},io=${s.ioErrors.get()}," +
                    "parse=${s.parseErrors.get()},bytes=${s.bytesRead.get()}"
            }

    fun captureStartupMilestones(): String {
        val s = PlayerApplication.StartupMilestones
        return "app_on_create=${s.appOnCreateMs},activity_on_create=${s.activityOnCreateMs}," +
            "first_frame=${s.firstFrameMs},index_loaded=${s.indexLoadedMs}," +
            "hero_ready=${s.heroReadyMs},first_player=${s.firstPlayerOpenMs},first_video_frame=${s.firstVideoFrameMs}"
    }
}
