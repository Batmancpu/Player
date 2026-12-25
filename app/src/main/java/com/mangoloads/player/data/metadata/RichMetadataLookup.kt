package com.mangoloads.player.data.metadata

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * IO-safe lookup helpers for cached rich metadata so composables never query Room directly.
 */
internal object RichMetadataLookup {
    suspend fun findByImdbId(context: Context, imdbId: String?): RichMetadataEntity? {
        val clean = imdbId?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return withContext(Dispatchers.IO) {
            runCatching {
                RichMetadataDatabase.get(context).dao().getMetadataByImdbId(clean)
            }.getOrNull()
        }
    }
}
