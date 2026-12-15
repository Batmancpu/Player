package com.mangoloads.player.ui.replay

import android.content.Context
import com.mangoloads.player.data.backup.ImportedPortableHistoryStore
import com.mangoloads.player.data.backup.PortableBackupRuntime
import com.mangoloads.player.data.backup.PortableHistoryRecord
import com.mangoloads.player.ui.player.WatchArchiveEntry
import com.mangoloads.player.ui.player.WatchSessionArchive
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.WeekFields
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** One bounded authenticated read while Replay is mounted. No media access or provider lookup. */
internal class LocalReplaySnapshot(
    private val native: List<WatchArchiveEntry>,
    private val imported: List<PortableHistoryRecord>,
) {
    suspend fun project(
        period: ReplayPeriod,
        asOf: Instant = Instant.now(),
        zone: ZoneId = ZoneId.systemDefault(),
        weekStarts: DayOfWeek = WeekFields.of(Locale.getDefault()).firstDayOfWeek,
    ): ReplayViewingSummary = withContext(Dispatchers.Default) {
        replayViewingSummary(native, period, asOf, zone, weekStarts, imported)
    }
}

internal suspend fun loadLocalReplaySnapshot(context: Context): LocalReplaySnapshot {
    val app = context.applicationContext
    return PortableBackupRuntime.recovery(app).withSettledStores {
        LocalReplaySnapshot(WatchSessionArchive.loadSnapshot(app), ImportedPortableHistoryStore.read(app))
    }
}

internal suspend fun readLocalReplay(
    context: Context,
    period: ReplayPeriod,
    asOf: Instant = Instant.now(),
    zone: ZoneId = ZoneId.systemDefault(),
    weekStarts: DayOfWeek = WeekFields.of(Locale.getDefault()).firstDayOfWeek,
): ReplayViewingSummary = loadLocalReplaySnapshot(context).project(period, asOf, zone, weekStarts)
