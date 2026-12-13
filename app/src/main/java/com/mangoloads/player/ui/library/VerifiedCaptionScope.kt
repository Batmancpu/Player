package com.mangoloads.player.ui.library

import android.content.Context
import android.net.Uri
import com.mangoloads.player.ui.player.EnglishSubtitleSearch
import com.mangoloads.player.ui.player.SubtitleQueueKey
import com.mangoloads.player.ui.player.WatchEditionIdentity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** The only source fields permitted to become a provider request are in [EnglishSubtitleSearch]. */
internal class VerifiedCaptionScope private constructor(val key: SubtitleQueueKey) {
    val search: EnglishSubtitleSearch get() = requireNotNull(EnglishSubtitleSearch.forExactMatch(key.identity))

    companion object {
        /**
         * Call again immediately before accepting deferred bytes. Does not fetch, upload, acquire
         * grants, reopen playback, update metadata, or wait on the player's startup path.
         */
        suspend fun resolve(
            context: Context,
            tree: String,
            media: DiscoveredLocalMedia,
            state: () -> Pair<CatalogueSnapshot, LibrarySessionState>,
        ): VerifiedCaptionScope? = withTimeoutOrNull(1_200L) {
            if (media.kind != LocalMediaKind.VIDEO) return@withTimeoutOrNull null
            val access = AndroidFolderAccessStore(context)
            if (!access.isReadableSelection(tree)) return@withTimeoutOrNull null
            val (catalogue, library) = state()
            val scope = withContext(Dispatchers.Default) {
                val generation = catalogue.enrichmentRevision(library) ?: return@withContext null
                if (catalogue.tree != tree) return@withContext null
                val title = catalogue.titles.singleOrNull { candidate ->
                    coroutineContext.ensureActive()
                    candidate.files.any { it == media }
                } ?: return@withContext null
                title to generation
            } ?: return@withTimeoutOrNull null
            val (title, generation) = scope
            val granted = VerifiedLocalVideoRevision.read(context, Uri.parse(tree), media.documentId)
                ?: return@withTimeoutOrNull null
            val edition = WatchEditionIdentity.fromVerifiedDocument(
                granted.tree, granted.documentId, granted.sizeBytes, granted.modifiedAtMs,
            ) ?: return@withTimeoutOrNull null
            val match = if (title.isSeries) {
                readRevisionBoundEpisodeWatchMetadata(context, tree, title, media, edition)
            } else {
                readRevisionBoundMovieWatchMetadata(context, tree, title, edition)?.match
            } ?: return@withTimeoutOrNull null
            if (EnglishSubtitleSearch.forExactMatch(match.identity) == null || !access.isReadableSelection(tree)) {
                return@withTimeoutOrNull null
            }
            val (latestCatalogue, latestLibrary) = state()
            val stillCurrent = withContext(Dispatchers.Default) {
                latestCatalogue === catalogue && latestCatalogue.enrichmentRevision(latestLibrary) == generation
            }
            if (!stillCurrent) return@withTimeoutOrNull null
            VerifiedCaptionScope(SubtitleQueueKey(edition, match.identity))
        }
    }
}
