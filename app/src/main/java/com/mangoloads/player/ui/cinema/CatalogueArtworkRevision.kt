package com.mangoloads.player.ui.cinema

import android.net.Uri
import android.provider.DocumentsContract
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Local documents may retain the same URI despite changed bytes. */
internal val LocalCatalogueArtworkRevision = staticCompositionLocalOf { 0L }

private data class ArtworkStamp(val modified: Long, val bytes: Long)
private object ArtworkStamps {
    private val stamps = LinkedHashMap<Uri, ArtworkStamp>(32, .75f, true)
    @Synchronized fun get(uri: Uri) = stamps[uri]
    @Synchronized fun put(uri: Uri, stamp: ArtworkStamp) {
        stamps[uri] = stamp
        while (stamps.size > 128) stamps.remove(stamps.keys.first())
    }
}

@Composable
internal fun catalogueArtworkRequest(model: Any?): Any? {
    val revision = LocalCatalogueArtworkRevision.current
    val context = LocalContext.current.applicationContext
    if (model !is Uri || model.scheme != "content") return model
    return key(context, model) {
        var stamp by remember { mutableStateOf(ArtworkStamps.get(model)) }
        var unknownRevision by remember { mutableStateOf<Long?>(null) }
        LaunchedEffect(revision) {
            val observed = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.query(model, arrayOf(
                        DocumentsContract.Document.COLUMN_LAST_MODIFIED, DocumentsContract.Document.COLUMN_SIZE,
                    ), null, null, null)?.use { cursor ->
                        if (!cursor.moveToFirst() || cursor.isNull(0) || cursor.isNull(1)) null
                        else ArtworkStamp(cursor.getLong(0), cursor.getLong(1)).takeIf { it.modified > 0 && it.bytes >= 0 }
                    }
                }.getOrNull()
            }
            if (observed != null) {
                ArtworkStamps.put(model, observed)
                stamp = observed
                unknownRevision = null
            } else unknownRevision = revision
        }
        remember(context, model, stamp, unknownRevision) {
            val version = unknownRevision?.let { "scan:$it" } ?: stamp?.let { "${it.modified}:${it.bytes}" } ?: "initial"
            ImageRequest.Builder(context).data(model)
                .memoryCacheKey("$model:catalogue:$version")
                .diskCachePolicy(CachePolicy.DISABLED).build()
        }
    }
}
