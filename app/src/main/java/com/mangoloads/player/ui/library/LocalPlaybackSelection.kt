package com.mangoloads.player.ui.library

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** The immutable part of a playback request derived from the indexed library. */
internal data class LocalPlaybackSelection(
    val media: DiscoveredLocalMedia,
    val subtitles: List<DiscoveredLocalMedia>,
    val neighbours: EpisodeNeighbours,
)

/**
 * Resolves the selected video, adjacent captions and recognized episode neighbors away from
 * Compose's main thread. The large-library scans periodically observe coroutine cancellation.
 */
internal suspend fun resolveLocalPlaybackSelection(
    documentId: String,
    library: List<DiscoveredLocalMedia>,
): LocalPlaybackSelection? = withContext(Dispatchers.Default) {
    val context = currentCoroutineContext()
    resolveLocalPlaybackSelection(documentId, library) { context.ensureActive() }
}

/** Synchronous core exposed internally so cancellation checkpoints can be regression-tested. */
internal fun resolveLocalPlaybackSelection(
    documentId: String,
    library: List<DiscoveredLocalMedia>,
    checkActive: () -> Unit,
): LocalPlaybackSelection? {
    var video: DiscoveredLocalMedia? = null
    for (index in library.indices) {
        if ((index and CANCELLATION_CHECK_MASK) == 0) checkActive()
        val candidate = library[index]
        if (candidate.documentId == documentId && candidate.kind == LocalMediaKind.VIDEO) {
            video = candidate
            break
        }
    }
    val selected = video ?: return null
    return LocalPlaybackSelection(
        media = selected,
        subtitles = LocalSubtitleMatcher.forVideo(selected, library, checkActive = checkActive),
        neighbours = LocalCatalogue.episodeNeighbours(selected, library, checkActive),
    ).also { checkActive() }
}

private const val CANCELLATION_CHECK_MASK = 255
