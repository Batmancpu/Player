package com.mangoloads.player.ui.library

import android.content.Context
import android.net.Uri
import com.mangoloads.player.ui.player.SubtitleLedgerRow
import com.mangoloads.player.ui.player.SubtitleLedgerToken
import com.mangoloads.player.ui.player.SubtitleQueueKey
import com.mangoloads.player.ui.player.WatchEditionIdentity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** Resolves only durable opaque queue entries against the current read-only local catalogue. */
internal class RestoredSubtitleSelection private constructor(
    private val app: Context,
    private val tree: String,
    private val library: LibrarySessionState,
    private val catalogue: CatalogueSnapshot,
    val media: DiscoveredLocalMedia,
    val key: SubtitleQueueKey,
) {
    suspend fun verify(): SubtitleQueueKey? {
        if (!OfflineLibraryIndex.isVisibleVideo(app, Uri.parse(tree), media.documentId)) return null
        return VerifiedCaptionScope.resolve(app, tree, media) { catalogue to library }?.key?.takeIf { it == key }
    }

    suspend fun trackFacts(): LocalTrackFacts = readLocalTrackFacts(app, tree, media, library.media, includeImported = true)

    companion object {
        suspend fun choose(
            context: Context,
            queued: List<SubtitleLedgerRow>,
            preferred: SubtitleLedgerToken?,
            now: Long,
        ): RestoredSubtitleSelection? {
            val eligible = queued.filter { !it.cancelled && it.noticedAtMs <= now && it.delay?.isDue(now) != false }
                .sortedWith(compareByDescending<SubtitleLedgerRow> { it.token == preferred }.thenBy { it.noticedAtMs })
            if (eligible.isEmpty()) return null
            val app = context.applicationContext
            val access = AndroidFolderAccessStore(app)
            val tree = access.selected()?.takeIf { access.isReadableSelection(it) } ?: return null
            val indexed = OfflineLibraryIndex.load(app, Uri.parse(tree))
            val (catalogue, byRevision) = withContext(Dispatchers.Default) {
                val caller = currentCoroutineContext()
                val needed = eligible.map { it.token.revision }.toSet()
                val filter = HashMap<String, DiscoveredLocalMedia>()
                for (record in indexed) {
                    caller.ensureActive()
                    if (record.kind != LocalMediaKind.VIDEO) continue
                    val size = record.sizeBytes ?: continue
                    val date = record.modifiedAtEpochMs ?: continue
                    val edition = WatchEditionIdentity.fromVerifiedDocument(tree, record.documentId, size, date)
                    val revision = edition?.cacheBindingToken()?.takeIf { it in needed } ?: continue
                    filter[revision] = record
                }
                CatalogueSnapshot(tree, LocalCatalogue.build(indexed) { caller.ensureActive() }, indexed) to filter
            }
            val library = LibrarySessionState(tree = tree, media = indexed)
            for (row in eligible) {
                val candidate = byRevision[row.token.revision] ?: continue
                val verified = VerifiedCaptionScope.resolve(app, tree, candidate) { catalogue to library }?.key ?: continue
                if (row.restoreFor(verified) != null) {
                    return RestoredSubtitleSelection(app, tree, library, catalogue, candidate, verified)
                }
            }
            return null
        }
    }
}
