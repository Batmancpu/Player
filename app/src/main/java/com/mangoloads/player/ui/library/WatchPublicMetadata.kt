package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.player.WatchEditionIdentity
import java.net.URI

internal enum class WatchMatchEvidence { USER_CONFIRMED, CACHED_LOCAL_SIDECAR, CACHED_CATALOGUE_MATCH }

/** Public identifiers stay separate from locally opaque edition IDs. */
internal data class WatchPublicIdentity private constructor(
    val imdbId: String,
    val isSeries: Boolean,
    val season: Int?,
    val episode: Int?,
) {
    init {
        require(IMDB.matches(imdbId))
        require((season == null) == (episode == null))
        require(isSeries || season == null)
        require(season == null || season in 0..999)
        require(episode == null || episode in 1..9999)
    }

    // A series-level ID and all of its episodes intentionally share the series grouping key.
    val groupKey: String get() = if (isSeries) "imdb:series:$imdbId" else "imdb:movie:$imdbId"
    val key: String get() = if (season == null) groupKey else "$groupKey:$season:$episode"

    companion object {
        private val IMDB = Regex("tt[0-9]{7,12}")
        fun fromMatch(id: String, isSeries: Boolean, season: Int? = null, episode: Int? = null): WatchPublicIdentity? {
            if (!IMDB.matches(id) || (season == null) != (episode == null) ||
                (!isSeries && season != null) || (season != null && season !in 0..999) ||
                (episode != null && episode !in 1..9999)
            ) return null
            return WatchPublicIdentity(id, isSeries, season, episode)
        }
    }
}

internal data class WatchPublicMatch(val identity: WatchPublicIdentity, val provenance: WatchMatchEvidence)

/**
 * Merely suggest a public grouping from existing evidence; no URL parsing to guess an ID,
 * no filename-only public match, and conflicts remain unknown unless the user chose a match.
 */
internal fun chooseArchivedPublicMatch(
    isSeries: Boolean,
    season: Int?,
    episode: Int?,
    cachedImdbId: String?,
    cacheIsManual: Boolean?,
    cachedSidecarImdbId: String?,
): WatchPublicMatch? {
    fun ref(id: String?): WatchPublicIdentity? =
        id?.let { WatchPublicIdentity.fromMatch(it, isSeries, season, episode) }
    val fromCache = ref(cachedImdbId)
    if (cacheIsManual == true) {
        return fromCache?.let { WatchPublicMatch(it, WatchMatchEvidence.USER_CONFIRMED) }
    }
    val fromSidecar = ref(cachedSidecarImdbId)
    if (fromSidecar != null) {
        if (fromCache != null && fromCache != fromSidecar) return null
        return WatchPublicMatch(fromSidecar, WatchMatchEvidence.CACHED_LOCAL_SIDECAR)
    }
    if (cacheIsManual == false && fromCache != null) {
        return WatchPublicMatch(fromCache, WatchMatchEvidence.CACHED_CATALOGUE_MATCH)
    }
    return null
}

internal enum class WatchPublicArtworkSource { METAHUB, CINEMETA, METAHUB_EPISODES }

/** Only previously approved, credential-free public hosts; archive references never trigger a fetch. */
internal class WatchPublicArtwork private constructor(val url: String, val source: WatchPublicArtworkSource) {
    override fun equals(other: Any?): Boolean = other is WatchPublicArtwork && url == other.url && source == other.source
    override fun hashCode(): Int = 31 * url.hashCode() + source.hashCode()
    override fun toString(): String = "WatchPublicArtwork($source)"

    /** A well-formed public URL is not proof it belongs to this title. */
    fun belongsTo(identity: WatchPublicIdentity): Boolean =
        PUBLIC_TITLE.findAll(URI(url).rawPath).map { it.groupValues[1] }.toList() == listOf(identity.imdbId)


    companion object {
        private val PUBLIC_PATH = Regex("/[a-zA-Z0-9._:/-]{1,250}")
        private val PUBLIC_TITLE = Regex("(?:^|/)(tt[0-9]{7,12})(?=/|[.:]|$)")

        fun fromCachedReference(raw: String): WatchPublicArtwork? {
            if (raw.length !in 1..512 || raw.any { it.isISOControl() }) return null
            val uri = runCatching { URI(raw) }.getOrNull() ?: return null
            if (uri.scheme != "https" || uri.port != -1 || uri.rawUserInfo != null ||
                uri.rawQuery != null || uri.rawFragment != null || !PUBLIC_PATH.matches(uri.rawPath.orEmpty()) ||
                !PUBLIC_TITLE.containsMatchIn(uri.rawPath.orEmpty()) ||
                uri.rawPath.orEmpty().split('/').any { it == ".." || it == "." }
            ) return null
            val source = when (uri.host) {
                "images.metahub.space" -> WatchPublicArtworkSource.METAHUB
                "images.cinemeta.strem.io" -> WatchPublicArtworkSource.CINEMETA
                "episodes.metahub.space" -> WatchPublicArtworkSource.METAHUB_EPISODES
                else -> return null
            }
            return WatchPublicArtwork(raw, source)
        }
    }
}


/** Archive-only snapshot; the ordinary catalogue remains free to render older cached art. */
internal data class RevisionBoundMovieWatchMetadata(
    val match: WatchPublicMatch,
    val poster: WatchPublicArtwork?,
    val backdrop: WatchPublicArtwork?,
    val logo: WatchPublicArtwork?,
)

internal fun revisionBoundMovieWatchMetadata(
    edition: WatchEditionIdentity,
    cachedBinding: String?,
    id: String?,
    manual: Boolean?,
    poster: String,
    backdrop: String,
    logo: String,
): RevisionBoundMovieWatchMetadata? {
    if (cachedBinding != edition.cacheBindingToken()) return null
    val match = chooseArchivedPublicMatch(false, null, null, id, manual, null) ?: return null
    fun matchingArt(raw: String) = WatchPublicArtwork.fromCachedReference(raw)?.takeIf { it.belongsTo(match.identity) }
    return RevisionBoundMovieWatchMetadata(match, matchingArt(poster), matchingArt(backdrop), matchingArt(logo))
}
