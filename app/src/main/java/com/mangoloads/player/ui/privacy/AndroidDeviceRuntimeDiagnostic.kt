package com.mangoloads.player.ui.privacy

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.view.WindowInsets

/** Invoked on the UI thread only by the Copy action; never polls or initializes a renderer. */
internal fun captureDeviceRuntimeDiagnostic(
    context: Context,
    sourceCommit: String?,
    effectiveReducedMotion: Boolean? = null,
): DeviceRuntimeDiagnostic {
    val decor = diagnosticActivity(context)?.window?.decorView
    val display = decor?.display
    val measuredInsets = decor?.rootWindowInsets?.let {
        if (Build.VERSION.SDK_INT >= 30) {
            val m = it.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
            DiagnosticInsets(m.left, m.top, m.right, m.bottom)
        } else {
            @Suppress("DEPRECATION")
            DiagnosticInsets(it.systemWindowInsetLeft, it.systemWindowInsetTop, it.systemWindowInsetRight, it.systemWindowInsetBottom)
        }
    }
    val power = context.getSystemService(PowerManager::class.java)
    val heap = Runtime.getRuntime()
    val systemScale = try {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE)
    } catch (_: Settings.SettingNotFoundException) {
        null
    } catch (_: SecurityException) {
        null
    }
    val thermal = when (power?.currentThermalStatus) {
        PowerManager.THERMAL_STATUS_NONE -> DiagnosticThermal.NONE
        PowerManager.THERMAL_STATUS_LIGHT -> DiagnosticThermal.LIGHT
        PowerManager.THERMAL_STATUS_MODERATE -> DiagnosticThermal.MODERATE
        PowerManager.THERMAL_STATUS_SEVERE -> DiagnosticThermal.SEVERE
        PowerManager.THERMAL_STATUS_CRITICAL -> DiagnosticThermal.CRITICAL
        PowerManager.THERMAL_STATUS_EMERGENCY -> DiagnosticThermal.EMERGENCY
        PowerManager.THERMAL_STATUS_SHUTDOWN -> DiagnosticThermal.SHUTDOWN
        else -> null
    }
    val activityManager = context.getSystemService(android.app.ActivityManager::class.java)
    val memInfo = try {
        android.app.ActivityManager.MemoryInfo().also { activityManager?.getMemoryInfo(it) }
    } catch (_: Throwable) { null }
    val storage = try {
        val stat = android.os.StatFs(context.filesDir.absolutePath)
        stat.availableBytes to stat.totalBytes
    } catch (_: Throwable) { null }
    val network = try {
        val cm = context.getSystemService(android.net.ConnectivityManager::class.java)
        val active = cm?.activeNetwork
        val caps = active?.let { cm.getNetworkCapabilities(it) }
        val transport = when {
            caps == null -> "NONE"
            caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) -> "WIFI"
            caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_CELLULAR) -> "CELLULAR"
            caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_ETHERNET) -> "ETHERNET"
            caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
            else -> "OTHER"
        }
        val metered = cm?.isActiveNetworkMetered
        transport to metered
    } catch (_: Throwable) { null }
    val supportedRates = try {
        display?.supportedModes?.map { it.refreshRate }
    } catch (_: Throwable) { null }
    val nightMode = try {
        (context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES
    } catch (_: Throwable) { null }
    val recentExits = if (Build.VERSION.SDK_INT >= 30) {
        try {
            val now = System.currentTimeMillis()
            activityManager?.getHistoricalProcessExitReasons(context.packageName, 0, 6)?.map { info ->
                val reason = when (info.reason) {
                    android.app.ApplicationExitInfo.REASON_CRASH -> "CRASH"
                    android.app.ApplicationExitInfo.REASON_CRASH_NATIVE -> "NATIVE_CRASH"
                    android.app.ApplicationExitInfo.REASON_ANR -> "ANR"
                    android.app.ApplicationExitInfo.REASON_LOW_MEMORY -> "LOW_MEMORY"
                    android.app.ApplicationExitInfo.REASON_SIGNALED -> "SIGNALED"
                    android.app.ApplicationExitInfo.REASON_USER_REQUESTED -> "USER_REQUESTED"
                    android.app.ApplicationExitInfo.REASON_USER_STOPPED -> "USER_STOPPED"
                    android.app.ApplicationExitInfo.REASON_PACKAGE_UPDATED -> "PACKAGE_UPDATED"
                    android.app.ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE -> "EXCESSIVE_RESOURCE"
                    android.app.ApplicationExitInfo.REASON_EXIT_SELF -> "EXIT_SELF"
                    android.app.ApplicationExitInfo.REASON_OTHER -> "OTHER"
                    else -> "REASON_${info.reason}"
                }
                val isMain = if (info.processName == context.packageName) "yes" else "no"
                val ageSec = ((now - info.timestamp) / 1000L).coerceAtLeast(0L)
                "$reason main=$isMain status=${info.status.coerceIn(0, 255)} " +
                    "importance=${info.importance.coerceIn(0, 1000)} " +
                    "pss=${info.pss.coerceAtLeast(0L)}kB rss=${info.rss.coerceAtLeast(0L)}kB age=${ageSec}s"
            }
        } catch (_: Throwable) { null }
    } else null
    val uptimeMs = if (Build.VERSION.SDK_INT >= 24) {
        (android.os.SystemClock.elapsedRealtime() - android.os.Process.getStartElapsedRealtime()).coerceAtLeast(0L)
    } else null
    return DeviceRuntimeDiagnostic(
        sourceCommit,
        display?.mode?.let { DiagnosticPixels(it.physicalWidth, it.physicalHeight) },
        decor?.let { DiagnosticPixels(it.width, it.height) },
        measuredInsets, display?.refreshRate, context.resources.displayMetrics.densityDpi,
        power?.isPowerSaveMode, systemScale, effectiveReducedMotion, thermal,
        heap.totalMemory() - heap.freeMemory(), heap.maxMemory(),
        // Device-class build properties only; never device name, serial, fingerprint or account data.
        Build.MANUFACTURER, Build.MODEL,
        if (Build.VERSION.SDK_INT >= 31) Build.SOC_MANUFACTURER else null,
        if (Build.VERSION.SDK_INT >= 31) Build.SOC_MODEL else null,
        android.os.Debug.getNativeHeapAllocatedSize(),
        android.os.Debug.getNativeHeapSize(),
        Build.VERSION.RELEASE,
        Build.VERSION.SECURITY_PATCH,
        Build.SUPPORTED_ABIS?.toList(),
        supportedRates,
        context.resources.configuration.fontScale,
        nightMode,
        memInfo?.totalMem,
        memInfo?.availMem,
        memInfo?.lowMemory,
        storage?.first,
        storage?.second,
        network?.first,
        network?.second,
        uptimeMs,
        recentExits,
    )
}

private fun diagnosticActivity(context: Context): Activity? {
    var look = context
    repeat(12) {
        if (look is Activity) return look as Activity
        val base = (look as? ContextWrapper)?.baseContext ?: return null
        if (base === look) return null
        look = base
    }
    return null
}
