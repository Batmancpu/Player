package com.mangoloads.player.ui.cinema

/** Metadata from online listings must not be presented as measured local file facts. */
internal fun localRuntimeLabel(minutes: Long?, reading: Boolean): String =
    when {
        reading -> "Checking…"
        minutes == null || minutes <= 0L -> "Unavailable"
        minutes >= 60L -> "${minutes / 60}h ${minutes % 60}m"
        else -> "${minutes}m"
    }

internal fun localTrackLabel(tracks: List<String>?, complete: Boolean, reading: Boolean): String =
    when {
        reading -> "Checking…"
        !tracks.isNullOrEmpty() -> tracks.joinToString()
        complete -> "None detected"
        else -> "Unavailable"
    }

/** A frame is not a trailer; a trailer is explicitly an external destination. */
internal fun externalTrailerLabel(hasTrailer: Boolean): String =
    if (hasTrailer) "Open trailer on YouTube" else "Find trailer on YouTube"

internal fun localResumeAvailable(positionMs: Long?): Boolean = positionMs != null && positionMs > 0
