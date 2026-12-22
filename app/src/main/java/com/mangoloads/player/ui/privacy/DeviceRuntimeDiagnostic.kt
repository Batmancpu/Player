package com.mangoloads.player.ui.privacy

import java.util.Locale

internal data class DiagnosticPixels(val width: Int, val height: Int)
internal data class DiagnosticInsets(val left: Int, val top: Int, val right: Int, val bottom: Int)
internal enum class DiagnosticThermal { NONE, LIGHT, MODERATE, SEVERE, CRITICAL, EMERGENCY, SHUTDOWN }

/** Only observations safe to include in the explicitly copied local report. */
internal data class DeviceRuntimeDiagnostic(
    val sourceCommit: String?,
    val displayMode: DiagnosticPixels?,
    val renderedWindow: DiagnosticPixels?,
    val insets: DiagnosticInsets?,
    val refreshHz: Float?,
    val densityDpi: Int?,
    val powerSaver: Boolean?,
    val systemAnimationScale: Float?,
    val effectiveReducedMotion: Boolean?,
    val thermal: DiagnosticThermal?,
    val heapUsedBytes: Long?,
    val heapLimitBytes: Long?,
    val deviceManufacturer: String? = null,
    val deviceModel: String? = null,
    val chipsetVendor: String? = null,
    val chipsetModel: String? = null,
    val nativeHeapBytes: Long? = null,
    val nativeHeapReservedBytes: Long? = null,
    val androidRelease: String? = null,
    val securityPatch: String? = null,
    val supportedAbis: List<String>? = null,
    val supportedRefreshRatesHz: List<Float>? = null,
    val fontScale: Float? = null,
    val nightMode: Boolean? = null,
    val deviceRamTotalBytes: Long? = null,
    val deviceRamAvailBytes: Long? = null,
    val deviceLowMemory: Boolean? = null,
    val internalFreeBytes: Long? = null,
    val internalTotalBytes: Long? = null,
    val networkTransport: String? = null,
    val networkMetered: Boolean? = null,
    val processUptimeMs: Long? = null,
    val recentExits: List<String>? = null,
) {
    fun appendTo(output: StringBuilder) = with(output) {
        appendLine("Observed runtime:")
        appendLine("  Source commit: ${sourceCommit?.takeIf(sha::matches) ?: UNKNOWN}")
        appendLine("  Android release / patch: ${safeToken(androidRelease)} / ${safeToken(securityPatch)}")
        appendLine("  Build hardware class: ${hardware(deviceManufacturer)} / ${hardware(deviceModel)}")
        appendLine("  Chipset class: ${hardware(chipsetVendor)} / ${hardware(chipsetModel)}")
        val abis = supportedAbis?.filter(abiPattern::matches)?.take(6)
        appendLine("  Supported ABIs: ${if (abis.isNullOrEmpty()) UNKNOWN else abis.joinToString(", ")}")
        appendLine("  Display mode: ${pixels(displayMode)}")
        appendLine("  Rendered window: ${pixels(renderedWindow)}")
        val margins = insets?.takeIf { listOf(it.left, it.top, it.right, it.bottom).all { n -> n in 0..MAX_PX } }
        appendLine("  System/cutout insets (left/top/right/bottom px): ${margins?.let { "${it.left}/${it.top}/${it.right}/${it.bottom}" } ?: UNKNOWN}")
        appendLine("  Display refresh (not rendered FPS): ${decimal(refreshHz, 1f..1_000f, " Hz")}")
        val rates = supportedRefreshRatesHz?.filter { it.isFinite() && it in 1f..1_000f }
            ?.distinct()?.sorted()?.take(8)
        appendLine("  Supported refresh modes: ${if (rates.isNullOrEmpty()) UNKNOWN else rates.joinToString("/") { String.format(Locale.ROOT, "%.0f", it) } + " Hz"}")
        appendLine("  Logical density / font scale: ${densityDpi?.takeIf { it in 1..3_000 }?.let { "$it dpi" } ?: UNKNOWN} / ${decimal(fontScale, 0.25f..5f, "x")}")
        appendLine("  Dark mode: ${flag(nightMode)}")
        appendLine("  System battery saver: ${flag(powerSaver)}")
        appendLine("  System animator scale: ${decimal(systemAnimationScale, 0f..100f, "x")}")
        appendLine("  App reduced motion: ${flag(effectiveReducedMotion)}")
        appendLine("  Thermal status: ${thermal?.name ?: UNKNOWN}")
        val maximum = heapLimitBytes?.takeIf { it > 0 }
        val used = heapUsedBytes?.takeIf { maximum != null && it in 0..maximum }
        appendLine("  JVM heap used / limit: ${used?.let { "${it / MIB} MiB" } ?: UNKNOWN} / ${maximum?.let { "${it / MIB} MiB" } ?: UNKNOWN}")
        appendLine("  Native heap allocated / reserved: ${nativeHeapBytes?.takeIf { it >= 0 }?.let { "${it / MIB} MiB" } ?: UNKNOWN} / ${nativeHeapReservedBytes?.takeIf { it >= 0 }?.let { "${it / MIB} MiB" } ?: UNKNOWN}")
        val ramTotal = deviceRamTotalBytes?.takeIf { it > 0 }
        val ramAvail = deviceRamAvailBytes?.takeIf { ramTotal != null && it in 0..ramTotal }
        appendLine("  Device RAM avail / total (lowMemory): ${ramAvail?.let { "${it / MIB} MiB" } ?: UNKNOWN} / ${ramTotal?.let { "${it / MIB} MiB" } ?: UNKNOWN} (${flag(deviceLowMemory)})")
        val diskTotal = internalTotalBytes?.takeIf { it > 0 }
        val diskFree = internalFreeBytes?.takeIf { diskTotal != null && it in 0..diskTotal }
        appendLine("  App storage free / total: ${diskFree?.let { "${it / MIB} MiB" } ?: UNKNOWN} / ${diskTotal?.let { "${it / MIB} MiB" } ?: UNKNOWN}")
        val transport = networkTransport?.takeIf { it in allowedTransports } ?: UNKNOWN
        appendLine("  Network transport (metered): $transport (${flag(networkMetered)})")
        appendLine("  Process uptime: ${processUptimeMs?.takeIf { it >= 0 }?.let { "${it / 1000L} s" } ?: UNKNOWN}")
        val exits = recentExits?.filter(exitLinePattern::matches)?.take(6)
        if (!exits.isNullOrEmpty()) {
            appendLine("Recent process exits (newest first):")
            exits.forEach { appendLine("  $it") }
        }
    }

    private companion object {
        const val UNKNOWN = "unknown"
        const val MAX_PX = 65_536
        const val MIB = 1_048_576L
        val sha = Regex("[a-f0-9]{40}")
        val modelLabel = Regex("[A-Za-z0-9][A-Za-z0-9 ._+()-]{0,47}")
        val tokenPattern = Regex("[A-Za-z0-9._-]{1,24}")
        val abiPattern = Regex("[a-z0-9_-]{2,20}")
        val exitLinePattern = Regex("[A-Z0-9_]+ main=(yes|no) status=[0-9]{1,3} importance=[0-9]{1,4} pss=[0-9]+kB rss=[0-9]+kB age=[0-9]+s")
        val allowedTransports = setOf("NONE", "WIFI", "CELLULAR", "ETHERNET", "VPN", "OTHER")
        fun hardware(value: String?): String =
            value?.takeIf { modelLabel.matches(it) && !it.equals(UNKNOWN, true) } ?: UNKNOWN
        fun safeToken(value: String?): String =
            value?.takeIf { tokenPattern.matches(it) && !it.equals(UNKNOWN, true) } ?: UNKNOWN
        fun pixels(value: DiagnosticPixels?): String = value
            ?.takeIf { it.width in 1..MAX_PX && it.height in 1..MAX_PX }
            ?.let { "${it.width}x${it.height} px" } ?: UNKNOWN
        fun decimal(value: Float?, range: ClosedFloatingPointRange<Float>, unit: String): String =
            value?.takeIf { it.isFinite() && it in range }
                ?.let { String.format(Locale.ROOT, "%.2f", it) + unit } ?: UNKNOWN
        fun flag(value: Boolean?): String = when (value) {
            true -> "on"
            false -> "off"
            null -> UNKNOWN
        }
    }
}
