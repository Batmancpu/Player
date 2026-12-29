package com.mangoloads.player.ui.library

import java.net.URI
import java.util.Locale

internal data class CinemaMetadata(
    val listing: StoreListing?, val genres: List<String>, val score: AudienceScore?,
    val synopsis: String?, val release: String?, val runtime: String?,
    val certificate: String?, val studio: String?, val regions: String?,
)

private fun usefulFact(raw: String?): String? = raw?.trim()?.replace(Regex("\\s+"), " ")
    ?.takeUnless { it.isBlank() || it.equals("unknown", true) || it.equals("N/A", true) || it == "\\N" }

internal fun cinemaMetadata(listing: StoreListing?, snapshot: RatingsSnapshot?): CinemaMetadata =
    CinemaMetadata(listing, listing?.genre.orEmpty().split(Regex("[·,]"))
        .mapNotNull(::usefulFact).distinctBy { it.lowercase(Locale.ROOT) },
        listing?.displayAudienceScore(snapshot), usefulFact(listing?.summary), usefulFact(listing?.released),
        usefulFact(listing?.runtime), usefulFact(listing?.rating), usefulFact(listing?.studio), usefulFact(listing?.countries))

/** Only catalogue artwork hosts are eligible for remote image requests. */
internal fun approvedCatalogueArtwork(raw: String?, logo: Boolean = false): String? {
    if (raw.isNullOrBlank() || raw.length > 2048) return null
    val uri = runCatching { URI(raw) }.getOrNull() ?: return null
    val hosts = if (logo) setOf("images.metahub.space", "images.cinemeta.strem.io") else setOf("images.metahub.space")
    return raw.takeIf { uri.scheme == "https" && uri.host in hosts && uri.rawUserInfo == null &&
        (uri.port == -1 || uri.port == 443) && uri.rawFragment == null &&
        !uri.rawPath.isNullOrBlank() && uri.rawPath != "/" }
}

/** A catalogue image must belong to the same public title as the listing. */
internal fun boundCatalogueArtwork(raw: String?, id: String?, logo: Boolean = false): String? {
    if (id == null || !Regex("tt[0-9]{5,12}").matches(id)) return null
    val approved = approvedCatalogueArtwork(raw, logo) ?: return null
    val uri = runCatching { URI(approved) }.getOrNull() ?: return null
    if (uri.rawQuery != null || uri.normalize().rawPath != uri.rawPath) return null
    val segments = uri.rawPath.split('/')
    if (segments.count { it == id } != 1 || segments.any { it.contains('%') }) return null
    return approved
}

/** Upgrades MetaHub small/medium poster paths to large high-resolution art when valid. */
internal fun upgradeMetaHubPosterUrl(raw: String?): String? {
    val approved = approvedCatalogueArtwork(raw) ?: return raw
    return if (approved.startsWith("https://images.metahub.space/poster/small/")) {
        approved.replaceFirst("/poster/small/", "/poster/large/")
    } else if (approved.startsWith("https://images.metahub.space/poster/medium/")) {
        approved.replaceFirst("/poster/medium/", "/poster/large/")
    } else {
        approved
    }
}

/** Permits HTTPS artwork returned by user-configured Fanart.tv / TMDB addons. */
internal fun approvedAddonArtwork(raw: String?): String? {
    if (raw.isNullOrBlank() || raw.length > 2048) return null
    val uri = runCatching { URI(raw) }.getOrNull() ?: return null
    val hosts = setOf("assets.fanart.tv", "image.tmdb.org", "images.metahub.space", "images.cinemeta.strem.io")
    return raw.takeIf {
        uri.scheme == "https" && uri.host in hosts && uri.rawUserInfo == null &&
            (uri.port == -1 || uri.port == 443) && uri.rawFragment == null &&
            !uri.rawPath.isNullOrBlank() && uri.rawPath != "/"
    }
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

/** Automatic matches may not replace a known release with a different year's work. */
internal fun catalogueYearCompatible(localYear: Int?, released: String?, ownerConfirmed: Boolean): Boolean {
    if (ownerConfirmed || localYear == null) return true
    val remoteYear = released?.trim()?.takeIf { it.length >= 4 }?.take(4)?.toIntOrNull()
        ?.takeIf { it in 1888..2100 } ?: return true
    return localYear == remoteYear
}
