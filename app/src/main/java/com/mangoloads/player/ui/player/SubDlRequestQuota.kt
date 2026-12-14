package com.mangoloads.player.ui.player

/** Rolling allowance counts accepted reservations, even if their transfers fail or are cancelled. */
internal data class SubDlRequestQuota(
    val searches: List<Long> = emptyList(),
    val downloads: List<Long> = emptyList(),
) {
    init {
        require(valid(searches, SEARCH_CAP) && valid(downloads, DOWNLOAD_CAP))
    }

    fun reserve(operation: SubtitleOperation, nowMs: Long): SubDlReservation {
        val newest = maxOf(searches.lastOrNull() ?: 0L, downloads.lastOrNull() ?: 0L)
        if (nowMs < newest || nowMs < 0) return SubDlReservation.ClockUntrusted
        val freshSearch = searches.dropWhile { nowMs - it >= WINDOW_MS }
        val freshDownload = downloads.dropWhile { nowMs - it >= WINDOW_MS }
        val history = if (operation == SubtitleOperation.SEARCH) freshSearch else freshDownload
        val capacity = if (operation == SubtitleOperation.SEARCH) SEARCH_CAP else DOWNLOAD_CAP
        val paced = history.lastOrNull()?.let { (MIN_INTERVAL_MS - (nowMs - it)).coerceAtLeast(0L) } ?: 0L
        val window = if (history.size >= capacity) WINDOW_MS - (nowMs - history.first()) else 0L
        val retry = maxOf(paced, window)
        if (retry > 0L) return SubDlReservation.Wait(SubtitleQueueDelay(nowMs, retry))
        return SubDlReservation.Reserved(
            SubDlRequestQuota(
                searches = if (operation == SubtitleOperation.SEARCH) freshSearch + nowMs else freshSearch,
                downloads = if (operation == SubtitleOperation.DOWNLOAD) freshDownload + nowMs else freshDownload,
            ),
        )
    }

    companion object {
        // Conservative app-specific caps under the current free account limits; shared account
        // usage is still governed by the service and its Retry-After/authorization responses.
        const val SEARCH_CAP = 240
        const val DOWNLOAD_CAP = 40
        const val WINDOW_MS = 86_400_000L
        const val MIN_INTERVAL_MS = 2_000L

        private fun valid(values: List<Long>, maximum: Int): Boolean =
            values.size <= maximum && values.all { it >= 0L } &&
                values.zipWithNext().all { (a, b) -> b >= a && b - a >= MIN_INTERVAL_MS }
    }
}

internal sealed interface SubDlReservation {
    data class Reserved(val quota: SubDlRequestQuota) : SubDlReservation
    data class Wait(val delay: SubtitleQueueDelay) : SubDlReservation
    data object ClockUntrusted : SubDlReservation
    data object StaleLease : SubDlReservation
}

/** Both delays must have elapsed; never shorten a server retry on key replacement or clock rollback. */
internal fun effectiveSubtitleProviderDelay(
    recorded: SubtitleQueueDelay?,
    requested: SubtitleQueueDelay,
): SubtitleQueueDelay {
    if (recorded == null || recorded.isDue(requested.recordedAtMs)) return requested
    if (requested.recordedAtMs < recorded.recordedAtMs) return recorded
    val remaining = recorded.durationMs - (requested.recordedAtMs - recorded.recordedAtMs)
    return if (remaining >= requested.durationMs) recorded else requested
}
