package com.mangoloads.player.ui.privacy

import com.mangoloads.player.ui.library.GeneratedCacheUsage

/** Selected-library generated payload estimates only; no location, names or archive data. */
internal data class GeneratedCacheDiagnostic(
    val artwork: GeneratedCacheUsage?,
    val resumeFrames: GeneratedCacheUsage?,
    val titleMetadata: GeneratedCacheUsage?,
) {
    fun appendTo(output: StringBuilder) = with(output) {
        appendLine("Observed selected-library generated cache (disk, estimated):")
        appendLine("  Local artwork: ${describe(artwork, "files")}")
        appendLine("  Resume frames: ${describe(resumeFrames, "files")}")
        appendLine("  Title metadata: ${describe(titleMetadata, "records")}")
    }

    private fun describe(usage: GeneratedCacheUsage?, units: String): String =
        usage?.takeIf { it.files >= 0 && it.bytes >= 0L }?.let { "${it.files} $units; ${it.bytes} bytes" } ?: "unknown"
}
