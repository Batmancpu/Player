package com.mangoloads.player.ui.library

import android.content.Context
import com.mangoloads.player.ui.player.WatchEditionIdentity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Local owner marks only. No stored time, provider identifiers or write permission to media. */
internal class LocalWatchMarkStore(context: Context, tree: String) {
    private val preferences = context.applicationContext.getSharedPreferences(
        "cinema_marks_" + LocalVideoArtworkCache.treeCachePrefix(tree), Context.MODE_PRIVATE,
    )

    suspend fun load(): LocalWatchMarks = withContext(Dispatchers.IO) { writes.withLock { read() } }

    suspend fun set(
        editions: Set<WatchEditionIdentity>,
        state: LocalWatchMark,
        stillCurrent: () -> Boolean,
    ): LocalWatchMarks? = withContext(Dispatchers.IO) {
        writes.withLock {
            if (editions.isEmpty() || !stillCurrent()) return@withLock null
            val next = read().withExplicitMark(editions, state)
            if (next.watched.size + next.unwatched.size > MAX_MARKS || !stillCurrent()) return@withLock null
            if (preferences.edit().putStringSet(WATCHED_V1, next.watched)
                    .putStringSet(UNWATCHED_V1, next.unwatched).commit()) next else null
        }
    }

    suspend fun setContinueHidden(edition: WatchEditionIdentity, hidden: Boolean, stillCurrent: () -> Boolean): Boolean =
        withContext(Dispatchers.IO) {
            writes.withLock {
                if (!stillCurrent()) return@withLock false
                val previous = read().hiddenContinue
                val token = edition.cacheBindingToken()
                if (hidden == (token in previous)) return@withLock false
                val next = if (hidden) previous + token else previous - token
                if (next.size > MAX_MARKS || !stillCurrent()) return@withLock false
                preferences.edit().putStringSet(HIDDEN_CONTINUE_V1, next).commit()
            }
        }

    private fun read(): LocalWatchMarks {
        val snapshot = preferences.all
        fun readKeys(key: String) =
            (snapshot[key] as? Set<*>)?.mapNotNull { (it as? String)?.takeIf(OPAQUE::matches) }?.toSet().orEmpty()
        return LocalWatchMarks(readKeys(WATCHED_V1), readKeys(UNWATCHED_V1), readKeys(HIDDEN_CONTINUE_V1))
    }

    private companion object {
        const val MAX_MARKS = 16_384
        const val WATCHED_V1 = "watched-editions-v1"
        const val UNWATCHED_V1 = "unwatched-editions-v1"
        const val HIDDEN_CONTINUE_V1 = "hidden-continue-editions-v1"
        val OPAQUE = Regex("[a-f0-9]{64}")
        val writes = Mutex()
    }
}
