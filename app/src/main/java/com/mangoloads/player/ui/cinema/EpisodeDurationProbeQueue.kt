package com.mangoloads.player.ui.cinema

import android.content.Context
import android.net.Uri
import com.mangoloads.player.ui.library.readLocalTrackFacts
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

/**
 * Single-threaded FIFO queue that lazily probes local episode durations once per file
 * and persists results in SharedPreferences (no Room schema changes).
 */
internal object EpisodeDurationProbeQueue {
    private const val PREFS_NAME = "episode_duration_cache"

    data class ProbeItem(
        val key: String,
        val uri: Uri,
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val channel = Channel<ProbeItem>(Channel.UNLIMITED)
    private val queued = ConcurrentHashMap.newKeySet<String>()
    private val _durations = MutableStateFlow<Map<String, Long>>(emptyMap())
    val durations: StateFlow<Map<String, Long>> = _durations.asStateFlow()

    @Volatile
    private var started = false
    @Volatile
    private var prefsLoaded = false

    fun keyFor(
        treeIdentity: String,
        documentId: String,
        modifiedAtEpochMs: Long?,
        sizeBytes: Long?,
    ): String {
        val raw = "$treeIdentity\u0000$documentId\u0000${modifiedAtEpochMs ?: -1L}\u0000${sizeBytes ?: -1L}"
        return MessageDigest.getInstance("SHA-256")
            .digest(raw.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }

    fun enqueue(context: Context, key: String, uri: Uri) {
        val appContext = context.applicationContext
        ensureStarted(appContext)
        if (_durations.value.containsKey(key)) return
        if (!queued.add(key)) return
        channel.trySend(ProbeItem(key, uri))
    }

    private fun ensureStarted(appContext: Context) {
        if (!prefsLoaded) {
            synchronized(this) {
                if (!prefsLoaded) {
                    prefsLoaded = true
                    val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    val loaded = mutableMapOf<String, Long>()
                    prefs.all.forEach { (k, v) ->
                        val ms = (v as? Number)?.toLong()
                        if (ms != null && ms > 0L) loaded[k] = ms
                    }
                    if (loaded.isNotEmpty()) _durations.value = loaded
                }
            }
        }
        if (started) return
        synchronized(this) {
            if (started) return
            started = true
            scope.launch {
                val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                for (item in channel) {
                    if (_durations.value.containsKey(item.key)) continue
                    val durationMs = runCatching {
                        val retriever = android.media.MediaMetadataRetriever()
                        try {
                            appContext.contentResolver.openAssetFileDescriptor(item.uri, "r")?.use { fd ->
                                retriever.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length.takeIf { it >= 0L } ?: fd.parcelFileDescriptor.statSize)
                            }
                            retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                        } finally {
                            retriever.release()
                        }
                    }.getOrNull()?.takeIf { it > 0L }
                    if (durationMs != null) {
                        prefs.edit().putLong(item.key, durationMs).apply()
                        _durations.update { it + (item.key to durationMs) }
                    }
                }
            }
        }
    }
}
