package com.mangoloads.player.ui.replay

import android.content.Context
import com.mangoloads.player.data.backup.ImportedPortableHistoryStore
import com.mangoloads.player.data.backup.PortableBackupRuntime
import com.mangoloads.player.ui.player.WatchSessionArchive
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.WeekFields
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Replay is an explicit local read. It never scans the selected library or calls a service. */
internal suspend fun readLocalReplay(
    context: Context,
    period: ReplayPeriod,
    asOf: Instant = Instant.now(),
    zone: ZoneId = ZoneId.systemDefault(),
    weekStarts: DayOfWeek = WeekFields.of(Locale.getDefault()).firstDayOfWeek,
): ReplayViewingSummary {
    val app = context.applicationContext
    // Snapshot native and restored records together under the same gate as checkpoint writes.
    val (native, imported) = PortableBackupRuntime.recovery(app).withSettledStores {
        WatchSessionArchive.loadSnapshot(app) to ImportedPortableHistoryStore.read(app)
    }
    return withContext(Dispatchers.Default) {
        replayViewingSummary(native, period, asOf, zone, weekStarts, imported)
    }
}
