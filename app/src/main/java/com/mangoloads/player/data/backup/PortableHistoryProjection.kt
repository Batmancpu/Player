package com.mangoloads.player.data.backup

import com.mangoloads.player.ui.player.WatchArchiveEntry
import java.io.IOException

/** Project one already authenticated local snapshot without exporting its file or edition identity. */
internal fun projectPortableHistory(entries: List<WatchArchiveEntry>): List<PortableHistoryRecord> {
    if (entries.size > PortableHistoryRecords.MAX_RECORDS) throw IOException("History exceeds the portable limit")
    return entries.map { entry ->
        val checkpoint = entry.checkpoint
        if (checkpoint.playedMs <= 0L) throw IOException("History contains an empty observation")
        PortableHistoryRecord(
            transferKey = portableHistorySessionKey(entry.sessionId),
            playedMs = checkpoint.playedMs,
            recordedAtEpochMs = checkpoint.recordedAtEpochMs,
            finalized = checkpoint.closed,
            naturallyCompleted = checkpoint.naturallyCompleted,
            title = checkpoint.episode?.identity ?: checkpoint.movie?.match?.identity,
            catalogue = checkpoint.catalogue,
        )
    }
}
