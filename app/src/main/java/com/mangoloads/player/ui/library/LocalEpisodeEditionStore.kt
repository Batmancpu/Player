package com.mangoloads.player.ui.library

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Owner-confirmed presentation associations only, outside provider/portable metadata.
 * Never stores filenames, mount paths, episode watch time or media bytes.
 */
internal class LocalEpisodeEditionStore(context: Context, private val tree: String) {
    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences(
        "cinema_episode_versions_" + LocalVideoArtworkCache.treeCachePrefix(tree), Context.MODE_PRIVATE,
    )

    suspend fun load(candidates: Collection<EpisodeEditionCandidates>): Map<String, LocalEpisodeEditionConfirmation> =
        withContext(Dispatchers.IO) {
            if (candidates.isEmpty()) return@withContext emptyMap()
            val saved = prefs.all
            buildMap {
                for (slot in candidates) {
                    coroutineContext.ensureActive()
                    val proof = (saved[slot.slotKey] as? String)?.let(::parseAssociation) ?: continue
                    if (proof.activeCopies(slot).isNotEmpty()) put(slot.slotKey, proof)
                }
            }
        }

    suspend fun confirm(
        candidates: EpisodeEditionCandidates,
        checked: Set<String>,
        stillCurrent: () -> Boolean,
    ): LocalEpisodeEditionConfirmation? = candidates.explicitlyConfirm(checked)?.let { proposal ->
        write(candidates, proposal, stillCurrent, keepMembers = false)
    }

    suspend fun choose(
        candidates: EpisodeEditionCandidates,
        current: LocalEpisodeEditionConfirmation,
        media: DiscoveredLocalMedia,
        stillCurrent: () -> Boolean,
    ): LocalEpisodeEditionConfirmation? {
        val revision = indexedWatchEdition(tree, media) ?: return null
        val proposal = current.withPreferred(revision) ?: return null
        return write(candidates, proposal, stillCurrent, keepMembers = true)
    }

    suspend fun unlink(candidates: EpisodeEditionCandidates, stillCurrent: () -> Boolean): Boolean =
        withContext(Dispatchers.IO) {
            writes.withLock {
                stillCurrent() && AndroidFolderAccessStore(app).isReadableSelection(tree) &&
                    stillCurrent() && prefs.edit().remove(candidates.slotKey).commit()
            }
        }

    suspend fun clear(): Boolean = withContext(Dispatchers.IO) {
        writes.withLock { prefs.edit().clear().commit() }
    }

    private suspend fun write(
        candidates: EpisodeEditionCandidates,
        proposed: LocalEpisodeEditionConfirmation,
        stillCurrent: () -> Boolean,
        keepMembers: Boolean,
    ): LocalEpisodeEditionConfirmation? = withContext(Dispatchers.IO) {
        val access = AndroidFolderAccessStore(app)
        val files = proposed.activeCopies(candidates)
        val valid = withTimeoutOrNull(3_000L) {
            if (files.isEmpty() || !stillCurrent() || !access.isReadableSelection(tree)) return@withTimeoutOrNull false
            for (file in files) {
                coroutineContext.ensureActive()
                val token = indexedWatchEdition(tree, file)?.cacheBindingToken() ?: return@withTimeoutOrNull false
                if (token !in proposed.revisions) return@withTimeoutOrNull false
                val live = VerifiedLocalVideoRevision.read(app, Uri.parse(tree), file.documentId) ?: return@withTimeoutOrNull false
                if (live.sizeBytes != file.sizeBytes || live.modifiedAtMs != file.modifiedAtEpochMs) return@withTimeoutOrNull false
            }
            true
        } == true
        // The probe is bounded; do not start a durable commit inside that timeout and
        // accidentally report it as failed after storage has already accepted the record.
        if (!valid) return@withContext null
        writes.withLock {
            if (!stillCurrent() || !access.isReadableSelection(tree)) return@withLock null
            val key = candidates.slotKey
            val saved = prefs.all
            if (keepMembers && (saved[key] as? String)?.let(::parseAssociation)?.revisions != proposed.revisions)
                return@withLock null
            if (key !in saved && saved.size >= MAX_GROUPS) return@withLock null
            if (!stillCurrent()) return@withLock null
            val payload = "${proposed.preferredRevision.orEmpty()}:${proposed.revisions.joinToString(",")}"
            proposed.takeIf { prefs.edit().putString(key, payload).commit() }
        }
    }

    private companion object {
        val writes = Mutex()
        const val MAX_GROUPS = 4_096
        const val MAX_ASSOCIATION_BYTES = 1_110

        fun parseAssociation(raw: String): LocalEpisodeEditionConfirmation? {
            if (raw.length !in 1..MAX_ASSOCIATION_BYTES || raw.count { it == ':' } != 1) return null
            val preferred = raw.substringBefore(':').ifBlank { null }
            val members = raw.substringAfter(':').split(',')
            return LocalEpisodeEditionConfirmation(members, preferred).takeIf { it.isWellFormed() }
        }
    }
}
