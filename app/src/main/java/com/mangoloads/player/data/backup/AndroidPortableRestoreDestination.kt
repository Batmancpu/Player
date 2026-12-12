package com.mangoloads.player.data.backup

import android.content.Context
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import com.mangoloads.player.ui.player.WatchSessionArchive
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Bind roll-forward to actual stores. Only the app-owned recovery gate may invoke these writes. */
internal class AndroidPortableRestoreDestination(context: Context) : PortableRestoreDestination {
    private val app = context.applicationContext
    private val settings = PlayerUiSettingsStore(app)

    override suspend fun snapshot(): PortableBackupBundle = withContext(Dispatchers.IO) {
        val captions = settings.portableCaptionSnapshot() ?: throw IOException("Unsupported current caption settings")
        PortableBackupBundle(captions, combinePortableHistory(nativeHistory(), ImportedPortableHistoryStore.read(app)))
    }

    override suspend fun writeCaptions(captions: PortableCaptions) = withContext(Dispatchers.IO) {
        settings.commitPortableCaptions(captions)
    }

    override suspend fun mergeHistory(records: List<PortableHistoryRecord>) {
        ImportedPortableHistoryStore.merge(app, nativeHistory(), records)
    }

    private suspend fun nativeHistory() = projectPortableHistory(WatchSessionArchive.loadSnapshot(app))
}
