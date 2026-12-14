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

internal data class ExternalCatalogueTrailer(
    val url: String,
    val title: String,
    val explanation: String,
)

private val TrailerPublicId = Regex("tt[0-9]{7,12}")
private val TrailerVideoId = Regex("[A-Za-z0-9_-]{11}")

/** Explicit navigation only. A catalogue hint does not establish the uploader or media rights. */
internal fun externalCatalogueTrailer(publicId: String?, videoHint: String?): ExternalCatalogueTrailer? {
    val id = publicId?.takeIf(TrailerPublicId::matches) ?: return null
    val video = videoHint?.takeIf(TrailerVideoId::matches)
    return if (video != null) {
        ExternalCatalogueTrailer(
            "https://www.youtube.com/watch?v=$video",
            "Open linked trailer on YouTube",
            "Opens another app. The uploader has not been verified.",
        )
    } else {
        ExternalCatalogueTrailer(
            "https://www.youtube.com/results?search_query=${id}%20trailer",
            "Find trailer on YouTube",
            "Opens another app using the public title ID only.",
        )
    }
}

internal fun localResumeAvailable(positionMs: Long?): Boolean = positionMs != null && positionMs > 0
