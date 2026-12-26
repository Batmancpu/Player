package com.mangoloads.player.ui.privacy

import android.content.Context
import android.media.MediaCodecList
import android.os.Debug
import coil3.SingletonImageLoader
import com.mangoloads.player.BuildConfig
import com.mangoloads.player.ui.glass.PlayerAppearance
import com.mangoloads.player.ui.glass.latestGlassDeadlineAdjustment
import java.io.File

internal const val WATER_PIN_LABEL = "v0.2.140 (ca4c25c)"

/** Explicit-tap-only A-to-Z snapshot. Never reads user media paths, filenames, URLs, or secrets. */
internal fun captureAppAtoZDiagnostic(
    context: Context,
    appearance: PlayerAppearance,
    glassEnabled: Boolean,
    adaptiveFallback: Boolean,
    reduceMotion: Boolean,
    navigationLayout: String? = null,
    catalogueCounts: CatalogueCountsSummary? = null,
): AppAtoZDiagnostic {
    val glasmio = appearance.toGlasmioAppearance(glassEnabled = glassEnabled, reduceBlurOverride = adaptiveFallback)
    val sdfFile = try {
        File(context.applicationInfo.nativeLibraryDir, "libglasmio_liquid_menu_sdf.so")
    } catch (_: Throwable) {
        null
    }
    val sdfPresent = sdfFile?.isFile
    val sdfBytes = sdfFile?.takeIf { it.isFile }?.length()
    val coil = try { SingletonImageLoader.get(context) } catch (_: Throwable) { null }
    val dbDir = try { context.getDatabasePath("placeholder").parentFile } catch (_: Throwable) { null }
    val openFds = try { File("/proc/self/fd").list()?.size } catch (_: Throwable) { null }
    val targetMimes = listOf(
        "video/avc", "video/hevc", "video/av01", "video/x-vnd.on2.vp9", "video/mp4v-es",
        "audio/mp4a-latm", "audio/ac3", "audio/eac3", "audio/opus", "audio/flac", "audio/vnd.dts",
    )
    val decoders = try {
        val infos = MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.filter { !it.isEncoder }
        targetMimes.map { mime ->
            var hw = 0
            var sw = 0
            for (codec in infos) {
                if (codec.supportedTypes.any { it.equals(mime, ignoreCase = true) }) {
                    if (codec.isHardwareAccelerated) hw++ else sw++
                }
            }
            CodecCapabilitySummary(mime, hw, sw)
        }
    } catch (_: Throwable) {
        emptyList()
    }
    fun statLong(key: String): Long? = try { Debug.getRuntimeStat(key)?.toLongOrNull() } catch (_: Throwable) { null }
    return AppAtoZDiagnostic(
        applicationId = BuildConfig.APPLICATION_ID,
        minSdk = context.applicationInfo.minSdkVersion,
        targetSdk = context.applicationInfo.targetSdkVersion,
        waterPin = WATER_PIN_LABEL,
        liquidGlassEnabled = glasmio.liquidGlassEnabled,
        reduceTransparency = glasmio.reduceTransparency,
        glassDiffusion = glasmio.glassDiffusion,
        adaptiveColorScheme = glasmio.adaptiveColorScheme,
        dockFinish = appearance.dockFinish.name,
        panelFinish = appearance.panelFinish.name,
        progressiveBlur = appearance.progressiveBlur,
        amoledBackgrounds = appearance.amoledBackgrounds,
        glassMotion = appearance.glassMotion,
        reduceMotion = reduceMotion,
        qualityBudget = appearance.qualityBudget.name,
        adaptiveCap = latestGlassDeadlineAdjustment?.cap?.name ?: "NONE",
        navigationLayout = navigationLayout,
        sdfNativePresent = sdfPresent,
        sdfNativeBytes = sdfBytes,
        gcCount = statLong("art.gc.gc-count"),
        gcTimeMs = statLong("art.gc.gc-time"),
        blockingGcCount = statLong("art.gc.blocking-gc-count"),
        blockingGcTimeMs = statLong("art.gc.blocking-gc-time"),
        bytesAllocated = statLong("art.gc.bytes-allocated"),
        bytesFreed = statLong("art.gc.bytes-freed"),
        activeThreads = try { Thread.activeCount() } catch (_: Throwable) { null },
        openFdCount = openFds,
        coilMemUsedBytes = try { coil?.memoryCache?.size } catch (_: Throwable) { null },
        coilMemMaxBytes = try { coil?.memoryCache?.maxSize } catch (_: Throwable) { null },
        coilDiskUsedBytes = try { coil?.diskCache?.size } catch (_: Throwable) { null },
        coilDiskMaxBytes = try { coil?.diskCache?.maxSize } catch (_: Throwable) { null },
        filesDirBytes = boundedDirectoryBytes(context.filesDir),
        cacheDirBytes = boundedDirectoryBytes(context.cacheDir),
        noBackupDirBytes = boundedDirectoryBytes(context.noBackupFilesDir),
        dbDirBytes = dbDir?.let(::boundedDirectoryBytes),
        catalogueCounts = catalogueCounts,
        frameStages = uiFrameStageSamples.summary(),
        decoders = decoders,
    )
}

private fun boundedDirectoryBytes(root: File, maxEntries: Int = 4_000): Long? = try {
    if (!root.exists()) 0L
    else {
        var total = 0L
        var visited = 0
        val stack = ArrayDeque<File>()
        stack.addLast(root)
        while (stack.isNotEmpty() && visited < maxEntries) {
            val current = stack.removeLast()
            val children = current.listFiles() ?: continue
            for (child in children) {
                visited++
                if (child.isDirectory) stack.addLast(child)
                else if (child.isFile) total += child.length().coerceAtLeast(0L)
                if (visited >= maxEntries) break
            }
        }
        total
    }
} catch (_: Throwable) {
    null
}
