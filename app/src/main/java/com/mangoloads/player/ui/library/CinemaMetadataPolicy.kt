package com.mangoloads.player.ui.library

import java.net.URI
import java.util.Locale

internal data class CinemaMetadata(val listing: StoreListing?, val genres: List<String>, val score: AudienceScore?)

internal fun cinemaMetadata(listing: StoreListing?, snapshot: RatingsSnapshot?): CinemaMetadata =
    CinemaMetadata(listing, listing?.genre.orEmpty().split(Regex("[·,]"))
        .map(String::trim).filter(String::isNotEmpty).distinctBy { it.lowercase(Locale.ROOT) },
        listing?.displayAudienceScore(snapshot))

/** Only catalogue artwork hosts are eligible for remote image requests. */
internal fun approvedCatalogueArtwork(raw: String?, logo: Boolean = false): String? {
    if (raw.isNullOrBlank() || raw.length > 2048) return null
    val uri = runCatching { URI(raw) }.getOrNull() ?: return null
    val hosts = if (logo) setOf("images.metahub.space", "images.cinemeta.strem.io") else setOf("images.metahub.space")
    return raw.takeIf { uri.scheme == "https" && uri.host in hosts && uri.rawUserInfo == null &&
        (uri.port == -1 || uri.port == 443) && uri.rawFragment == null &&
        !uri.rawPath.isNullOrBlank() && uri.rawPath != "/" }
}

internal fun localEditionLabel(fileName: String): String {
    val extension = LocalMediaFileTypes.extensionOf(fileName)
    val stem = if (extension in LocalMediaFileTypes.videoExtensions) fileName.dropLast(extension.length + 1) else fileName
    return stem.replace(Regex("[._]+"), " ").replace(Regex("\\s+"), " ").trim().ifBlank { fileName }
}

internal fun editionTrackSummary(facts: LocalTrackFacts): List<String> = buildList {
    fun labels(values: List<String>) = values.map(String::trim).filter(String::isNotEmpty).distinct().take(4).joinToString(", ")
    labels(facts.audio).takeIf(String::isNotEmpty)?.let { add("Audio: $it") }
    labels(facts.subtitles).takeIf(String::isNotEmpty)?.let { add("Subtitles: $it") }
    if (facts.complete && facts.subtitles.isEmpty()) add("No local subtitles detected")
}
