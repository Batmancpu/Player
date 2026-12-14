package com.mangoloads.player.ui.library

import android.content.Context
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val OpeningStoreName = "verified_local_opening_intervals_v1"
private const val OpeningStoreLimit = 96
private const val OpeningCacheMillis = 30L * 24 * 60 * 60 * 1000

/** Only an exact qualified interval is durable; no raw waveform, signature marks or names are stored. */
internal class LocalOpeningIntervalStore(context: Context, tree: String) {
    private val prefs = context.applicationContext.getSharedPreferences(
        OpeningStoreName + "_" + LocalVideoArtworkCache.treeCachePrefix(tree), Context.MODE_PRIVATE,
    )

    suspend fun clear() = withContext(Dispatchers.IO) {
        synchronized(prefs) { prefs.edit().clear().commit() }
    }

    suspend fun load(key: LocalEpisodeFingerprintKey, now: Long = System.currentTimeMillis()): RecurringEpisodeIntro? =
        withContext(Dispatchers.IO) {
            if (!key.valid) return@withContext null
            readLocalOpeningInterval(key, prefs.all[openingIntervalStorageKey(key)] as? String, now)
        }

    suspend fun save(
        value: RecurringEpisodeIntro, now: Long = System.currentTimeMillis(), permitted: () -> Boolean = { true },
    ): Boolean =
        withContext(Dispatchers.IO) {
            if (!value.key.valid || !validLocalOpeningBounds(value.startMs, value.endMs, value.key.durationMs) ||
                now < 0L
            ) return@withContext false
            val key = openingIntervalStorageKey(value.key)
            synchronized(prefs) {
                if (!permitted()) return@synchronized false
                val entries = prefs.all
                val edit = prefs.edit()
                val retained = entries.entries.mapNotNull { (k, raw) ->
                    val time = if (k.length == 64) openingIntervalTimestamp(raw as? String, now) else null
                    if (time == null) {
                        edit.remove(k)
                        null
                    } else if (k == key) null else k to time
                }.sortedWith(compareBy<Pair<String, Long>> { it.second }.thenBy { it.first })
                retained.take((retained.size - OpeningStoreLimit + 1).coerceAtLeast(0)).forEach { edit.remove(it.first) }
                edit.putString(key, "1:${value.startMs}:${value.endMs}:$now").commit()
            }
        }
}

internal fun openingIntervalStorageKey(key: LocalEpisodeFingerprintKey): String =
    MessageDigest.getInstance("SHA-256").digest(
        "local-opening-interval-v1:${key.seriesBinding}:${key.season}:${key.episode}:${key.editionRevision}:${key.durationMs}".toByteArray(Charsets.UTF_8)
    ).joinToString("") { "%02x".format(it.toInt() and 0xff) }

internal fun readLocalOpeningInterval(key: LocalEpisodeFingerprintKey, raw: String?, now: Long): RecurringEpisodeIntro? {
    if (!key.valid || openingIntervalTimestamp(raw, now) == null) return null
    val pieces = checkNotNull(raw).split(':')
    val start = pieces[1].toLongOrNull() ?: return null
    val end = pieces[2].toLongOrNull() ?: return null
    if (!validLocalOpeningBounds(start, end, key.durationMs)) return null
    return RecurringEpisodeIntro(key, start, end)
}

private fun openingIntervalTimestamp(raw: String?, now: Long): Long? {
    if (raw == null || raw.length !in 7..70 || now < 0L) return null
    val pieces = raw.split(':')
    if (pieces.size != 4 || pieces[0] != "1") return null
    val stamp = pieces[3].toLongOrNull() ?: return null
    return stamp.takeIf { it in 0..now && now - it <= OpeningCacheMillis }
}

private fun validLocalOpeningBounds(start: Long, end: Long, duration: Long): Boolean =
    start in 500L..OpeningAudioLimitUs / 1_000L && end in 500L..minOf(OpeningAudioLimitUs / 1_000L, duration / 3) &&
        start % 500L == 0L && end % 500L == 0L && end - start in 12_000L..120_000L
