package com.mangoloads.player.ui.library

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** A private per-library display preference. Persist only a known public grouping and opaque revision token. */
internal class PreferredLocalEditionStore(context: Context, private val tree: String) {
    private val app = context.applicationContext
    private val preferences = app.getSharedPreferences(
        "cinema_editions_" + LocalVideoArtworkCache.treeCachePrefix(tree), Context.MODE_PRIVATE,
    )

    suspend fun load(groups: List<ConfirmedEditionGroup>): Map<WatchPublicIdentity, String> =
        withContext(Dispatchers.IO) {
            if (groups.isEmpty()) return@withContext emptyMap()
            val saved = preferences.all
            buildMap {
                for (group in groups) {
                    val token = saved[group.identity.key] as? String ?: continue
                    if (OPAQUE.matches(token)) put(group.identity, token)
                }
            }
        }

    suspend fun save(group: ConfirmedEditionGroup, selected: DiscoveredLocalMedia): String? =
        withContext(Dispatchers.IO) {
            if (selected !in group.copies) return@withContext null
            val expected = indexedWatchEdition(tree, selected) ?: return@withContext null
            val token = expected.cacheBindingToken()
            val access = AndroidFolderAccessStore(app)
            if (!access.isReadableSelection(tree)) return@withContext null
            val live = VerifiedLocalVideoRevision.read(app, Uri.parse(tree), selected.documentId) ?: return@withContext null
            if (live.sizeBytes != selected.sizeBytes || live.modifiedAtMs != selected.modifiedAtEpochMs) return@withContext null
            writes.withLock {
                val key = group.identity.key
                if (!preferences.contains(key) && preferences.all.size >= MAX_CHOICES) return@withLock null
                if (!access.isReadableSelection(tree)) return@withLock null
                token.takeIf { preferences.edit().putString(key, token).commit() }
            }
        }

    suspend fun clear(): Boolean = withContext(Dispatchers.IO) {
        writes.withLock { preferences.edit().clear().commit() }
    }

    private companion object {
        val OPAQUE = Regex("[a-f0-9]{64}")
        val writes = Mutex()
        const val MAX_CHOICES = 8_192
    }
}
