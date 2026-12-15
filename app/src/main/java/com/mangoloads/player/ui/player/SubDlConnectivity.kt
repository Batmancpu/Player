package com.mangoloads.player.ui.player

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.PowerManager
import com.mangoloads.player.ui.glass.systemThermalBudget
import javax.net.ssl.HttpsURLConnection

/** Only the subtitle service uses connectivity state. Local playback never waits on this check. */
internal class SubDlConnectivity(context: Context) {
    private val app = context.applicationContext

    fun allowed(jobNetwork: Network?): Boolean {
        if (jobNetwork == null) return false
        val power = app.getSystemService(PowerManager::class.java) ?: return false
        val manager = app.getSystemService(ConnectivityManager::class.java) ?: return false
        return try {
            if (power.isPowerSaveMode || power.systemThermalBudget().deferOptionalWork) return false
            val caps = manager.getNetworkCapabilities(jobNetwork) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_SUSPENDED)
        } catch (_: SecurityException) {
            false
        }
    }

    /** Create the HTTPS adapter for the exact Network constraint Android assigned to the job. */
    fun provider(jobNetwork: Network): SubDlProvider = SubDlProvider { address ->
        jobNetwork.openConnection(address.toURL()) as HttpsURLConnection
    }
}
