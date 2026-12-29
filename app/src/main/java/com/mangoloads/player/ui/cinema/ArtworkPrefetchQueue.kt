package com.mangoloads.player.ui.cinema

import android.content.Context
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.size.Size
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

/**
 * Low-priority single-worker FIFO queue that prefetches upcoming episode stills,
 * cast portraits, and hero posters at explicit pixel dimensions.
 */
internal object ArtworkPrefetchQueue {
    private data class PrefetchItem(
        val url: String,
        val widthPx: Int,
        val heightPx: Int,
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val channel = Channel<PrefetchItem>(capacity = 64)
    private val seen = ConcurrentHashMap.newKeySet<String>()

    @Volatile
    private var started = false

    fun enqueue(context: Context, url: String?, widthPx: Int, heightPx: Int) {
        val clean = url?.takeIf { it.startsWith("https://") } ?: return
        if (widthPx <= 0 || heightPx <= 0) return
        val key = "$clean#${widthPx}x${heightPx}"
        if (seen.size > 512) seen.clear()
        if (!seen.add(key)) return
        ensureStarted(context.applicationContext)
        channel.trySend(PrefetchItem(clean, widthPx, heightPx))
    }

    private fun ensureStarted(appContext: Context) {
        if (started) return
        synchronized(this) {
            if (started) return
            started = true
            scope.launch {
                val loader = appContext.imageLoader
                for (item in channel) {
                    runCatching {
                        val req = ImageRequest.Builder(appContext)
                            .data(item.url)
                            .size(Size(item.widthPx, item.heightPx))
                            .build()
                        loader.enqueue(req)
                    }
                }
            }
        }
    }
}
