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
