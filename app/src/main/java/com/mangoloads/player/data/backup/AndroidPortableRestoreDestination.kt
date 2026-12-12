package com.mangoloads.player.data.backup

import android.content.Context
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import com.mangoloads.player.ui.player.WatchSessionArchive
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Bind roll-forward to actual stores. Only the app-owned recovery gate may invoke these writes. */
internal class AndroidPortableRestoreDestination(context: Context) : PortableRestoreDestination {
    private val app = context.applicationContext
    private val settings = PlayerUiSettingsStore(app)

    override suspend fun snapshot(): PortableBackupBundle = withContext(Dispatchers.IO) {
        val (captions, general) = settings.portableSettingsSnapshot()
        PortableBackupBundle(
            captions, combinePortableHistory(nativeHistory(), ImportedPortableHistoryStore.read(app)), general,
            ImportedPortableManualMatches.read(app),
        )
    }

    override suspend fun writeCaptions(captions: PortableCaptions) = withContext(Dispatchers.IO) {
        settings.commitPortableCaptions(captions)
    }

    override suspend fun writeGeneral(general: PortableGeneralSettings) = withContext(Dispatchers.IO) {
        settings.commitPortableGeneral(general)
    }

    override suspend fun writeSettings(captions: PortableCaptions, general: PortableGeneralSettings?) =
        withContext(Dispatchers.IO) { settings.commitPortableSettings(captions, general) }

    override suspend fun mergeHistory(records: List<PortableHistoryRecord>) {
        ImportedPortableHistoryStore.merge(app, nativeHistory(), records)
    }

    override suspend fun mergeManualMatches(matches: List<PortableManualMatch>) {
        ImportedPortableManualMatches.merge(app, matches)
    }

    private suspend fun nativeHistory() = projectPortableHistory(WatchSessionArchive.loadSnapshot(app))
}
