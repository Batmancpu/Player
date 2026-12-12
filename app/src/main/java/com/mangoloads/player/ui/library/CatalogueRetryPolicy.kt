package com.mangoloads.player.ui.library

internal object CatalogueRetryPolicy {
    const val LOOKUP_TTL_MS = 86_400_000L
    const val PROVIDER_BACKOFF_MS = 300_000L

    /** A missing stamp or clock rollback must not turn a short retry delay into an indefinite block. */
    fun isRecent(nowMs: Long, recordedMs: Long, ttlMs: Long): Boolean =
        recordedMs > 0 && nowMs >= recordedMs && nowMs - recordedMs < ttlMs
}
