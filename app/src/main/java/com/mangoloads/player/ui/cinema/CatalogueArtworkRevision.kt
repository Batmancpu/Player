package com.mangoloads.player.ui.cinema

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest

/** Local documents may retain the same URI despite changed bytes. */
internal val LocalCatalogueArtworkRevision = staticCompositionLocalOf { 0L }

@Composable
internal fun catalogueArtworkRequest(model: Any?): Any? {
    val revision = LocalCatalogueArtworkRevision.current
    val context = LocalContext.current
    // Remote caching/consent remains unchanged. Only the selected SAF document
    // request receives a generation key; older decoded images remain available.
    return remember(context, model, revision) {
        if (model is Uri && model.scheme == "content") ImageRequest.Builder(context)
            .data(model)
            .memoryCacheKey("${model}:catalogue-revision:$revision")
            .diskCachePolicy(CachePolicy.DISABLED)
            .build()
        else model
    }
}
