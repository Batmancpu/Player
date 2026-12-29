package com.mangoloads.player.ui.privacy

import android.app.Activity
import android.app.ActivityManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.media.MediaCodecList
import android.os.Build
import android.os.Debug
import android.os.PowerManager
import android.view.Display
import coil3.SingletonImageLoader
import com.mangoloads.player.BuildConfig
import com.mangoloads.player.data.addons.ApiKeyStore
import com.mangoloads.player.ui.glass.PlayerAppearance
import com.mangoloads.player.ui.glass.latestGlassDeadlineAdjustment
import com.mangoloads.player.ui.glass.recentGlassBudgetTransitions
import java.io.File
import java.util.Locale
import java.util.zip.ZipFile

internal const val WATER_PIN_LABEL = "v0.2.140 (ca4c25c)"

/** Capture display/window flags on the UI thread before dispatching heavy diagnostic work to IO. */
internal fun captureDiagnosticWindowInfo(context: Context): DiagnosticWindowInfo? {
    val activity = findDiagnosticActivity(context) ?: return null
    val window = activity.window ?: return null
    val decor = window.decorView
    val colorMode = when (window.colorMode) {
        ActivityInfo.COLOR_MODE_WIDE_COLOR_GAMUT -> "WIDE_COLOR_GAMUT"
        ActivityInfo.COLOR_MODE_HDR -> "HDR"
        else -> "DEFAULT"
    }
    @Suppress("DEPRECATION")
    val hdrTypes = try {
        val raw = decor.display?.hdrCapabilities?.supportedHdrTypes ?: IntArray(0)
        if (raw.isEmpty()) "NONE"
        else raw.map { type ->
            when (type) {
                Display.HdrCapabilities.HDR_TYPE_DOLBY_VISION -> "DOLBY_VISION"
                Display.HdrCapabilities.HDR_TYPE_HDR10 -> "HDR10"
                Display.HdrCapabilities.HDR_TYPE_HLG -> "HLG"
                Display.HdrCapabilities.HDR_TYPE_HDR10_PLUS -> "HDR10_PLUS"
                else -> "HDR_$type"
            }
        }.distinct().joinToString(",")
    } catch (_: Throwable) {
        null
    }
    val cutout = try {
        decor.rootWindowInsets?.displayCutout != null
    } catch (_: Throwable) {
        null
    }
    return DiagnosticWindowInfo(
        hardwareAccelerated = decor.isHardwareAccelerated,
        colorMode = colorMode,
        hdrSupportedTypes = hdrTypes,
        cutoutPresent = cutout,
    )
}

/** Explicit-tap-only A-to-Z snapshot. Never reads user media paths, filenames, URLs, or secrets. */
internal fun captureAppAtoZDiagnostic(
    context: Context,
    appearance: PlayerAppearance,
    glassEnabled: Boolean,
    adaptiveFallback: Boolean,
    reduceMotion: Boolean,
    navigationLayout: String? = null,
    catalogueCounts: CatalogueCountsSummary? = null,
    userAppearance: PlayerAppearance? = null,
    systemPowerSaver: Boolean? = null,
    thermalGate: String? = null,
    windowBudget: String? = null,
    windowInfo: DiagnosticWindowInfo? = null,
): AppAtoZDiagnostic {
    val glasmio = appearance.toGlasmioAppearance(glassEnabled = glassEnabled, reduceBlurOverride = adaptiveFallback)
    val extractNativeLibs = try {
        (context.applicationInfo.flags and ApplicationInfo.FLAG_EXTRACT_NATIVE_LIBS) != 0
    } catch (_: Throwable) {
        null
    }
    val nativeLibs = scanPackagedNativeLibraries(context)
    val sdfLib = nativeLibs.firstOrNull { it.name == "libglasmio_liquid_menu_sdf.so" }
    val coil = try { SingletonImageLoader.get(context) } catch (_: Throwable) { null }
    val dbDir = try { context.getDatabasePath("placeholder").parentFile } catch (_: Throwable) { null }
    val openFds = try { File("/proc/self/fd").list()?.size } catch (_: Throwable) { null }
    val activityManager = try { context.getSystemService(ActivityManager::class.java) } catch (_: Throwable) { null }
    val powerManager = try { context.getSystemService(PowerManager::class.java) } catch (_: Throwable) { null }
    val usageStats = try { context.getSystemService(UsageStatsManager::class.java) } catch (_: Throwable) { null }
    val standbyBucket = try {
        usageStats?.appStandbyBucket?.let { bucket ->
            when (bucket) {
                5 -> "EXEMPTED"
                UsageStatsManager.STANDBY_BUCKET_ACTIVE -> "ACTIVE"
                UsageStatsManager.STANDBY_BUCKET_WORKING_SET -> "WORKING_SET"
                UsageStatsManager.STANDBY_BUCKET_FREQUENT -> "FREQUENT"
                UsageStatsManager.STANDBY_BUCKET_RARE -> "RARE"
                UsageStatsManager.STANDBY_BUCKET_RESTRICTED -> "RESTRICTED"
                else -> "BUCKET_$bucket"
            }
        }
    } catch (_: Throwable) {
        null
    }
    val processMemory = try {
        val info = Debug.MemoryInfo()
        Debug.getMemoryInfo(info)
        ProcessMemorySummary(
            totalPssKiB = info.totalPss,
            dalvikPssKiB = info.dalvikPss,
            nativePssKiB = info.nativePss,
            graphicsPssKiB = info.getMemoryStat("summary.graphics")?.toIntOrNull(),
            codePssKiB = info.getMemoryStat("summary.code")?.toIntOrNull(),
            stackPssKiB = info.getMemoryStat("summary.stack")?.toIntOrNull(),
            otherPssKiB = info.otherPss,
            totalPrivateDirtyKiB = info.totalPrivateDirty,
        )
    } catch (_: Throwable) {
        null
    }
    val glEsVersion = try {
        activityManager?.deviceConfigurationInfo?.glEsVersion
    } catch (_: Throwable) {
        null
    }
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
    val addonSnapshot = try {
        ApiKeyStore.snapshot()
    } catch (_: Throwable) {
        null
    }
    val addonFlags = addonSnapshot?.let { cfg ->
        AddonFlagsSummary(
            cinemetaEnabled = cfg.cinemetaEnabled,
            tvmazeEnabled = cfg.tvmazeEnabled,
            wikipediaEnabled = cfg.wikipediaEnabled,
            tmdbEnabled = cfg.tmdbEnabled,
            tmdbConfigured = cfg.tmdbKey.isNotBlank(),
            fanartEnabled = cfg.fanartEnabled,
            fanartConfigured = cfg.fanartPersonalKey.isNotBlank(),
            mdblistEnabled = cfg.mdblistEnabled,
            mdblistConfigured = cfg.mdblistKey.isNotBlank(),
            traktEnabled = cfg.traktEnabled,
            traktConfigured = cfg.traktKey.isNotBlank(),
            omdbEnabled = cfg.omdbEnabled,
            omdbConfigured = cfg.omdbKey.isNotBlank(),
            subdlEnabled = cfg.subdlEnabled,
            subdlConfigured = cfg.subdlKey.isNotBlank(),
            trailersAutoplayEnabled = cfg.trailersAutoplayEnabled,
            trailersWifiOnly = cfg.trailersWifiOnly,
            offlineLocalPreviewEnabled = cfg.offlineLocalPreviewEnabled,
        )
    }
    val transitions = recentGlassBudgetTransitions().map { t ->
        "${(t.uptimeMs / 1000L).coerceAtLeast(0L)}s:${t.from.name}->${t.to.name}(${t.missedInWindow}/${t.windowSize})"
    }
    val rawUser = userAppearance ?: appearance
    val resolvedSaver = systemPowerSaver ?: try { powerManager?.isPowerSaveMode } catch (_: Throwable) { null }
    val resolvedThermal = thermalGate ?: try {
        when (powerManager?.currentThermalStatus) {
            PowerManager.THERMAL_STATUS_NONE -> "NONE"
            PowerManager.THERMAL_STATUS_LIGHT -> "LIGHT"
            PowerManager.THERMAL_STATUS_MODERATE -> "MODERATE"
            PowerManager.THERMAL_STATUS_SEVERE -> "SEVERE"
            PowerManager.THERMAL_STATUS_CRITICAL -> "CRITICAL"
            PowerManager.THERMAL_STATUS_EMERGENCY -> "EMERGENCY"
            PowerManager.THERMAL_STATUS_SHUTDOWN -> "SHUTDOWN"
            else -> null
        }
    } catch (_: Throwable) {
        null
    }
    val accentHex = String.format(Locale.ROOT, "#%06X", (rawUser.accent.argb and 0xFFFFFFL))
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
        sdfNativePresent = sdfLib != null,
        sdfNativeBytes = sdfLib?.bytes,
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
        userGlassEnabled = glassEnabled,
        userReduceBlur = rawUser.reduceBlur,
        systemPowerSaver = resolvedSaver,
        thermalGate = resolvedThermal,
        windowBudget = windowBudget ?: latestGlassDeadlineAdjustment?.cap?.name ?: "FULL",
        adaptiveFallback = adaptiveFallback,
        effectiveUsesBackdrop = glasmio.usesBackdrop,
        effectiveUsesRefraction = glasmio.usesRefraction,
        activeAccent = "${rawUser.accent.name}_$accentHex",
        glassBudgetTransitions = transitions,
        isLowRamDevice = try { activityManager?.isLowRamDevice } catch (_: Throwable) { null },
        backgroundRestricted = try { activityManager?.isBackgroundRestricted } catch (_: Throwable) { null },
        ignoringBatteryOptimizations = try { powerManager?.isIgnoringBatteryOptimizations(context.packageName) } catch (_: Throwable) { null },
        appStandbyBucket = standbyBucket,
        extractNativeLibs = extractNativeLibs,
        nativeLibraries = nativeLibs,
        processMemory = processMemory,
        glEsVersion = glEsVersion,
        windowInfo = windowInfo,
        lastCrashSummary = AppCrashRecorder.readLastCrashSummary(context),
        addonFlags = addonFlags,
    )
}

/**
 * Inspects nativeLibraryDir first, then APK zip entries (`lib/<abi>/<name>.so`) so unextracted
 * 16 KiB-aligned libraries (`extractNativeLibs=false`) are accurately detected and sized.
 */
private fun scanPackagedNativeLibraries(context: Context): List<NativeLibrarySummary> {
    val found = linkedMapOf<String, NativeLibrarySummary>()
    try {
        val dir = context.applicationInfo.nativeLibraryDir?.let(::File)
        val abi = dir?.name?.takeIf { it.isNotBlank() } ?: (Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown")
        dir?.listFiles()?.filter { it.isFile && it.name.endsWith(".so") }?.forEach { file ->
            found[file.name] = NativeLibrarySummary(file.name, abi, file.length().coerceAtLeast(0L))
        }
    } catch (_: Throwable) {
    }
    try {
        val sourceApk = context.applicationInfo.sourceDir
        if (!sourceApk.isNullOrBlank()) {
            ZipFile(sourceApk).use { zip ->
                val entries = zip.entries()
                while (entries.hasMoreElements() && found.size < 32) {
                    val entry = entries.nextElement()
                    val name = entry.name
                    if (!entry.isDirectory && name.startsWith("lib/") && name.endsWith(".so")) {
                        val parts = name.split('/')
                        if (parts.size == 3) {
                            val abi = parts[1]
                            val libName = parts[2]
                            found.putIfAbsent(libName, NativeLibrarySummary(libName, abi, entry.size.coerceAtLeast(0L)))
                        }
                    }
                }
            }
        }
    } catch (_: Throwable) {
    }
    return found.values.sortedBy { it.name }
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

private fun findDiagnosticActivity(context: Context): Activity? {
    var look = context
    repeat(12) {
        if (look is Activity) return look
        val base = (look as? ContextWrapper)?.baseContext ?: return null
        if (base === look) return null
        look = base
    }
    return null
}
