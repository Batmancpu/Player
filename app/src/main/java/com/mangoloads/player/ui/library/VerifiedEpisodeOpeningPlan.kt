package com.mangoloads.player.ui.library

import android.content.Context
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

internal data class ScopedOpeningEpisode(
    val file: DiscoveredLocalMedia,
    val key: LocalEpisodeFingerprintKey,
)

internal data class VerifiedEpisodeOpeningPlan(
    val target: ScopedOpeningEpisode,
    val peers: List<ScopedOpeningEpisode>,
)

/**
 * Reuse existing offline, revision-bound episode corroboration. Filenames nominate
 * a small peer shortlist but cannot supply an episode identity or trigger a decoder.
 */
internal suspend fun verifiedEpisodeOpeningPlan(
    context: Context,
    tree: String,
    target: DiscoveredLocalMedia,
    state: () -> Pair<CatalogueSnapshot, LibrarySessionState>,
    permit: () -> Boolean,
): VerifiedEpisodeOpeningPlan? = withContext(Dispatchers.IO) {
    val caller = currentCoroutineContext()
    val (catalogue, library) = state()
    val generation = catalogue.enrichmentRevision(library) ?: return@withContext null
    fun stillCurrent(): Boolean {
        caller.ensureActive()
        val (latest, latestLibrary) = state()
        return permit() && latest === catalogue && latest.enrichmentRevision(latestLibrary) == generation
    }
    if (!stillCurrent() || catalogue.tree != tree || target.kind != LocalMediaKind.VIDEO)
        return@withContext null
    val title = catalogue.titles.singleOrNull { it.isSeries && target in it.files }
        ?.takeIf { it.files.size in 3..5_000 } ?: return@withContext null

    suspend fun bind(media: DiscoveredLocalMedia): Pair<WatchPublicIdentity, ScopedOpeningEpisode>? {
        if (!stillCurrent()) return null
        val verified = VerifiedCaptionScope.resolve(context, tree, media, state)?.key ?: return null
        val id = verified.identity
        val season = id.season ?: return null
        val episode = id.episode ?: return null
        if (!id.isSeries || season == 0) return null
        val runtime = readLocalTrackFacts(context, tree, media, emptyList()).videoDurationMs ?: return null
        if (!stillCurrent()) return null
        val series = localOpeningSeriesBinding(tree, id.groupKey, season)
        val key = LocalEpisodeFingerprintKey(series, season, episode, verified.edition.cacheBindingToken(), runtime)
        return if (key.valid) id to ScopedOpeningEpisode(media, key) else null
    }

    val (identity, selected) = bind(target) ?: return@withContext null
    val slots = title.files.mapNotNull { file ->
        val parsed = MediaNameParser.parse(file.displayName) as? ParsedMediaName.Episode ?: return@mapNotNull null
        if (parsed.season != identity.season || parsed.episode == identity.episode) return@mapNotNull null
        parsed.episode to file
    }.groupBy({ it.first }, { it.second })
    val candidates = slots.toSortedMap().values.mapNotNull { it.singleOrNull() }.take(6)
    val peers = mutableListOf<ScopedOpeningEpisode>()
    for (media in candidates) {
        val (peer, bound) = bind(media) ?: continue
        if (peer.groupKey == identity.groupKey && peer.season == identity.season &&
            bound.key.episode != selected.key.episode && peers.none { it.key.episode == bound.key.episode }
        ) peers += bound
        if (peers.size == 2) break
    }
    if (!stillCurrent() || peers.size != 2) return@withContext null
    VerifiedEpisodeOpeningPlan(selected, peers)
}

internal fun localOpeningSeriesBinding(tree: String, groupKey: String, season: Int): String =
    MessageDigest.getInstance("SHA-256").digest(
        "local-opening-series-v1\u0000$tree\u0000$groupKey\u0000$season".toByteArray(Charsets.UTF_8)
    ).joinToString("") { "%02x".format(it.toInt() and 255) }
