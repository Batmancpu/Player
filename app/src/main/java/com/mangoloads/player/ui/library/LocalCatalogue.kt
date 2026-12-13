package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.player.PlaybackResumePoint

internal enum class CatalogueFilter { ALL, MOVIES, SERIES }
internal data class LocalTitle(
    val key: String,
    val title: String,
    val year: Int?,
    val isSeries: Boolean,
    val files: List<DiscoveredLocalMedia>,
)
internal data class CatalogueSnapshot(
    val tree: String? = null,
    val titles: List<LocalTitle> = emptyList(),
    val sourceMedia: List<DiscoveredLocalMedia> = emptyList(),
) {
    /** Do not enrich an old projection while a newer committed index is being mapped. */
    fun enrichmentRevision(state: LibrarySessionState): Long? {
        if (tree == null || tree != state.tree || state.isLoading || state.isScanning ||
            state.isRefreshing || state.isMutating || state.hasError || state.refreshFailed ||
            state.wasCancelled || state.mutationFailed || sourceMedia != state.media
        ) return null
        return state.committedScanRevision
    }
}
internal data class EpisodeNeighbours(val previousDocumentId: String?, val nextDocumentId: String?)
internal data class ContinueWatchingEntry(
    val title: LocalTitle,
    val media: DiscoveredLocalMedia,
    val resume: PlaybackResumePoint,
)

/** Deterministic local filename interpretation, without an external identity provider. */
internal object LocalCatalogue {
    fun build(media: List<DiscoveredLocalMedia>, checkActive: () -> Unit = {}): List<LocalTitle> {
        val movies = mutableListOf<LocalTitle>()
        val series = linkedMapOf<String, MutableList<Pair<DiscoveredLocalMedia, ParsedMediaName.Episode>>>()
        for ((index, file) in media.withIndex()) {
            if ((index and CANCELLATION_CHECK_MASK) == 0) checkActive()
            if (file.kind != LocalMediaKind.VIDEO) continue
            when (val parsed = MediaNameParser.parse(file.displayName)) {
                is ParsedMediaName.Episode -> series.getOrPut(parsed.series.lowercase()) { mutableListOf() }.add(file to parsed)
                is ParsedMediaName.Movie -> movies.add(LocalTitle("file:${file.documentId}", parsed.title, parsed.year, false, listOf(file)))
                is ParsedMediaName.Unrecognized -> movies.add(LocalTitle("file:${file.documentId}", file.displayName, null, false, listOf(file)))
            }
        }
        return (movies + series.map { (key, episodes) ->
            checkActive()
            val ordered = episodes.sortedWith(compareBy({ it.second.season }, { it.second.episode }, { it.first.displayName }))
            val year = ordered.mapNotNull { it.second.year }.distinct().singleOrNull()
                LocalTitle("series:$key", ordered.first().second.series, year, true, ordered.map { it.first })
        }).sortedWith(compareBy({ it.title.lowercase() }, { it.year ?: 0 }, { it.key }))
    }

    fun search(titles: List<LocalTitle>, query: String, filter: CatalogueFilter): List<LocalTitle> {
        val tokens = query.trim().split(Regex("\\s+")).filter(String::isNotBlank)
        return titles.filter { title ->
            val kindMatches = filter == CatalogueFilter.ALL ||
                (filter == CatalogueFilter.SERIES) == title.isSeries
            kindMatches && tokens.all { token ->
                title.title.contains(token, true) || title.year?.toString()?.contains(token) == true ||
                    title.files.any { it.displayName.contains(token, true) }
            }
        }
    }

    /** Adjacent unambiguous episode slots, not another copy of the current episode. Edges never wrap. */
    fun episodeNeighbours(
        current: DiscoveredLocalMedia,
        library: List<DiscoveredLocalMedia>,
        checkActive: () -> Unit = {},
    ): EpisodeNeighbours {
        if (current.kind != LocalMediaKind.VIDEO) return EpisodeNeighbours(null, null)
        val currentEpisode = MediaNameParser.parse(current.displayName) as? ParsedMediaName.Episode
            ?: return EpisodeNeighbours(null, null)
        val episodes = mutableListOf<Pair<DiscoveredLocalMedia, ParsedMediaName.Episode>>()
        val seenDocuments = HashSet<String>()
        library.forEachIndexed { row, media ->
            if ((row and CANCELLATION_CHECK_MASK) == 0) checkActive()
            if (media.kind != LocalMediaKind.VIDEO) return@forEachIndexed
            val episode = MediaNameParser.parse(media.displayName) as? ParsedMediaName.Episode ?: return@forEachIndexed
            if (episode.series.equals(currentEpisode.series, ignoreCase = true) && seenDocuments.add(media.documentId)) {
                episodes += media to episode
            }
        }
        if (episodes.none { it.first.documentId == current.documentId && it.second == currentEpisode }) {
            return EpisodeNeighbours(null, null)
        }
        val years = episodes.mapNotNull { it.second.year }.toSet()
        // If remakes are present, an undated file has no safe neighbouring series identity.
        if (years.size > 1 && currentEpisode.year == null) return EpisodeNeighbours(null, null)
        val sameSeries = if (years.size <= 1) episodes else episodes.filter { it.second.year == currentEpisode.year }
        val slots = sameSeries
            .groupBy { (_, episode) -> episode.season to episode.episode }
            .toSortedMap(compareBy<Pair<Int, Int>>({ it.first }, { it.second }))
            .entries.toList()
        val slot = currentEpisode.season to currentEpisode.episode
        val index = slots.indexOfFirst { it.key == slot }
        if (index < 0) return EpisodeNeighbours(null, null)
        // Do not jump past an ambiguous episode or silently pick a different edition.
        return EpisodeNeighbours(
            previousDocumentId = slots.getOrNull(index - 1)?.value?.singleOrNull()?.first?.documentId,
            nextDocumentId = slots.getOrNull(index + 1)?.value?.singleOrNull()?.first?.documentId,
        )
    }

    /** One resumable item per title; legacy positions without dates use latest parsed episode order. */
    fun continueWatching(
        titles: List<LocalTitle>,
        positions: Map<String, PlaybackResumePoint>,
    ): List<ContinueWatchingEntry> = titles.mapNotNull { title ->
        val entry = title.files.mapNotNull { media ->
            positions[media.documentId]
                ?.takeIf { it.positionMs > 0L }
                ?.let { media to it }
        }.maxWithOrNull(
            compareBy<Pair<DiscoveredLocalMedia, PlaybackResumePoint>>(
                { it.second.updatedAtEpochMs },
                { (MediaNameParser.parse(it.first.displayName) as? ParsedMediaName.Episode)?.season ?: 0 },
                { (MediaNameParser.parse(it.first.displayName) as? ParsedMediaName.Episode)?.episode ?: 0 },
                { it.first.documentId },
            ),
        ) ?: return@mapNotNull null
        ContinueWatchingEntry(title, entry.first, entry.second)
    }.sortedWith(
        compareByDescending<ContinueWatchingEntry> { it.resume.updatedAtEpochMs }
            .thenBy { it.title.title.lowercase() }
            .thenBy { it.media.documentId },
    )
    private const val CANCELLATION_CHECK_MASK = 255
}
