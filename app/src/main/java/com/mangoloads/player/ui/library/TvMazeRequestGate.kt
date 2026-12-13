package com.mangoloads.player.ui.library

import java.io.IOException
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private const val RequestSpacingMs = 650L
private const val MinRetryMs = 5_000L
private const val DefaultRetryMs = 60_000L

internal class TvMazeRateLimited(retryAfter: String?, wallTimeMs: Long) : IOException("TVmaze credit lookup limited") {
    val retryAfterMs = tvMazeRetryAfterMillis(retryAfter, wallTimeMs)
}

/** Serializes just the TVmaze credit transport; no queuing work after a server cooldown begins. */
internal class TvMazeRequestGate(
    private val elapsedMillis: () -> Long,
    private val pause: suspend (Long) -> Unit = { delay(it) },
) {
    private val lane = Mutex()
    private var nextRequestAt = 0L
    private var blockedUntil = 0L

    suspend fun <T> request(block: () -> T): T = lane.withLock {
        val now = elapsedMillis()
        if (now < blockedUntil) throw IOException("TVmaze credit lookup cooling down")
        val remaining = nextRequestAt - now
        if (remaining > 0) pause(remaining)
        currentCoroutineContext().ensureActive()
        nextRequestAt = deadline(elapsedMillis(), RequestSpacingMs)
        try {
            block()
        } catch (limited: TvMazeRateLimited) {
            blockedUntil = deadline(elapsedMillis(), limited.retryAfterMs)
            throw limited
        }
    }

    private fun deadline(now: Long, duration: Long) =
        now + duration.coerceAtMost(Long.MAX_VALUE - now)
}

internal fun tvMazeRetryAfterMillis(header: String?, wallTimeMs: Long): Long {
    val value = header?.trim()?.takeIf { it.isNotEmpty() } ?: return DefaultRetryMs
    if (value.all { it in '0'..'9' }) {
        val seconds = value.toLongOrNull() ?: return Long.MAX_VALUE
        return if (seconds > Long.MAX_VALUE / 1_000L) Long.MAX_VALUE
        else (seconds * 1_000L).coerceAtLeast(MinRetryMs)
    }
    val date = runCatching {
        ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant().toEpochMilli()
    }.getOrNull() ?: return DefaultRetryMs
    return (date - wallTimeMs.coerceAtLeast(0L)).coerceAtLeast(MinRetryMs)
}
