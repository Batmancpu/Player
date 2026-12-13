package com.mangoloads.player.ui.player

import com.mangoloads.player.ui.library.WatchPublicIdentity
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/** An opaque local revision plus a confirmed public movie or individual episode. */
internal data class SubtitleQueueKey(val edition: WatchEditionIdentity, val identity: WatchPublicIdentity) {
    init {
        require(EnglishSubtitleSearch.forExactMatch(identity) != null)
    }
}

/** Saved delay, not a scheduled task. Clock rollback never shortens a provider-requested delay. */
internal data class SubtitleQueueDelay(val recordedAtMs: Long, val durationMs: Long) {
    init {
        require(recordedAtMs >= 0 && durationMs >= 0)
    }

    fun isDue(nowMs: Long): Boolean =
        nowMs >= recordedAtMs && nowMs - recordedAtMs >= durationMs
}

internal data class SubtitleQueueWork(
    val key: SubtitleQueueKey,
    val noticedAtMs: Long,
    val retry: SubtitleQueueDelay? = null,
    val failures: Int = 0,
)

internal enum class SubtitleOperation { SEARCH, DOWNLOAD }

internal data class SubtitleProviderRate(
    val source: SubtitleSource,
    val operation: SubtitleOperation,
    val allowedAfter: SubtitleQueueDelay,
)

internal object SubtitleQueuePolicy {
    private const val QUEUE_LIMIT = 128
    private const val MIN_SERVER_MS = 5_000L
    private const val DEFAULT_SERVER_MS = 60_000L
    private const val NEGATIVE_MS = 86_400_000L
    private const val RETRY_BASE_MS = 30_000L
    private const val RETRY_LIMIT_MS = 21_600_000L

    /** Keep the same queue entry on a duplicate. A corrected match replaces its old revision binding. */
    fun enqueue(queue: List<SubtitleQueueWork>, item: SubtitleQueueWork): List<SubtitleQueueWork> {
        if (queue.any { it.key == item.key }) return queue
        val other = queue.filter { it.key.edition != item.key.edition }
        if (other.size >= QUEUE_LIMIT) return queue
        return other + item
    }

    /** A selection does not claim a job: the eventual executor must claim atomically and recheck it. */
    fun next(
        queue: List<SubtitleQueueWork>,
        nowMs: Long,
        online: Boolean,
        saver: Boolean,
        active: SubtitleQueueKey?,
        playing: SubtitleQueueKey?,
        eligible: (SubtitleQueueKey) -> Boolean,
    ): SubtitleQueueWork? {
        if (!online || saver || active != null || queue.size > QUEUE_LIMIT) return null
        return queue.asSequence().filter {
            it.noticedAtMs in 0..nowMs && it.retry?.isDue(nowMs) != false && eligible(it.key)
        }.minWithOrNull(compareByDescending<SubtitleQueueWork> { it.key == playing }.thenBy { it.noticedAtMs })
    }

    fun canRequest(
        source: SubtitleSource,
        operation: SubtitleOperation,
        nowMs: Long,
        authorized: Set<SubtitleSource>,
        credentialsRejected: Set<SubtitleSource>,
        rates: List<SubtitleProviderRate>,
    ): Boolean = nowMs >= 0 && source in authorized && source !in credentialsRejected &&
        rates.none { it.source == source && it.operation == operation && !it.allowedAfter.isDue(nowMs) }

    /** Only a complete search with no match qualifies; transport and auth failure are not absence. */
    fun negative(nowMs: Long): SubtitleQueueDelay = SubtitleQueueDelay(nowMs, NEGATIVE_MS)

    fun transient(nowMs: Long, failures: Int, jitterPermille: Int): SubtitleQueueDelay {
        val exponential = (RETRY_BASE_MS shl failures.coerceIn(0, 10)).coerceAtMost(RETRY_LIMIT_MS)
        // Positive, bounded jitter; it cannot retry sooner than the base.
        val jitter = exponential * jitterPermille.coerceIn(0, 250) / 1000L
        return SubtitleQueueDelay(nowMs, (exponential + jitter).coerceAtMost(RETRY_LIMIT_MS))
    }

    /** Server seconds or HTTP-date. Never apply the ordinary retry cap to an explicit Retry-After. */
    fun limited(nowMs: Long, header: String?): SubtitleQueueDelay {
        require(nowMs >= 0)
        val value = header?.trim()?.takeIf { it.isNotEmpty() && it.length <= 128 }
        val millis = when {
            value == null -> DEFAULT_SERVER_MS
            value.all { it in '0'..'9' } -> {
                val seconds = value.toLongOrNull()
                if (seconds == null || seconds > Long.MAX_VALUE / 1000L) Long.MAX_VALUE
                else seconds * 1000L
            }
            else -> {
                val stop = runCatching {
                    ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant().toEpochMilli()
                }.getOrNull()
                if (stop == null) DEFAULT_SERVER_MS else (stop.coerceAtLeast(0L) - nowMs)
            }
        }
        return SubtitleQueueDelay(nowMs, millis.coerceAtLeast(MIN_SERVER_MS))
    }
}
