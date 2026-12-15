package com.mangoloads.player.ui.glass

import android.os.Build
import android.os.PowerManager
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/** OS-reported protection state, not temperature telemetry, a battery threshold, or a new user setting. */
internal enum class SystemThermalBudget(val deferOptionalWork: Boolean) {
    NORMAL(false), WARM(true), HOT(true);

    companion object {
        fun fromStatus(status: Int): SystemThermalBudget = when (status) {
            PowerManager.THERMAL_STATUS_MODERATE -> WARM
            PowerManager.THERMAL_STATUS_SEVERE, PowerManager.THERMAL_STATUS_CRITICAL,
            PowerManager.THERMAL_STATUS_EMERGENCY, PowerManager.THERMAL_STATUS_SHUTDOWN -> HOT
            else -> NORMAL
        }
    }
}

internal fun PowerManager?.systemThermalBudget(): SystemThermalBudget =
    if (this == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) SystemThermalBudget.NORMAL
    else SystemThermalBudget.fromStatus(currentThermalStatus)

@Composable
internal fun rememberSystemThermalBudget(): SystemThermalBudget {
    val application = LocalContext.current.applicationContext
    val manager = remember(application) { application.getSystemService(PowerManager::class.java) }
    if (manager == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return SystemThermalBudget.NORMAL
    return observeSystemThermalBudget(manager)
}

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
private fun observeSystemThermalBudget(power: PowerManager): SystemThermalBudget {
    var budget by remember(power) { mutableStateOf(power.systemThermalBudget()) }
    DisposableEffect(power) {
        // Android delivers the one-argument listener on the main thread. Keep no polling loop.
        val listener = PowerManager.OnThermalStatusChangedListener { status ->
            budget = SystemThermalBudget.fromStatus(status)
        }
        power.addThermalStatusListener(listener)
        budget = power.systemThermalBudget()
        onDispose { power.removeThermalStatusListener(listener) }
    }
    return budget
}

/** Effective view only; never persist the transient cap or change a source/decoder setting. */
internal fun PlayerAppearance.forSystemThermalBudget(budget: SystemThermalBudget): PlayerAppearance =
    when (budget) {
        SystemThermalBudget.NORMAL -> this
        SystemThermalBudget.WARM -> {
            val saved = this[GlassAdjustment.GRAPHICS_QUALITY]
            if (saved <= .5f) this else with(GlassAdjustment.GRAPHICS_QUALITY, .5f)
        }
        SystemThermalBudget.HOT -> if (reduceBlur) this else copy(reduceBlur = true)
    }
