package com.mangoloads.player.ui.glass

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/** System state only. Do not infer Battery Saver from a battery percentage. */
@Composable
internal fun rememberSystemPowerSaver(): Boolean {
    val application = LocalContext.current.applicationContext
    val manager = remember(application) { application.getSystemService(PowerManager::class.java) }
    var saver by remember(manager) { mutableStateOf(manager?.isPowerSaveMode == true) }
    DisposableEffect(application, manager) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action == PowerManager.ACTION_POWER_SAVE_MODE_CHANGED) {
                    saver = manager?.isPowerSaveMode == true
                }
            }
        }
        ContextCompat.registerReceiver(application, receiver,
            IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED), ContextCompat.RECEIVER_NOT_EXPORTED)
        // Read again after registration so a transition between composition and registration isn't missed.
        saver = manager?.isPowerSaveMode == true
        onDispose { application.unregisterReceiver(receiver) }
    }
    return saver
}

/** Saver only selects the existing inexpensive material; never persist this ephemeral view. */
internal fun PlayerAppearance.forSystemPowerSaver(enabled: Boolean): PlayerAppearance =
    if (enabled && !reduceBlur) copy(reduceBlur = true) else this
