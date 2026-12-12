package com.mangoloads.player.data.backup

import android.content.Context
import android.widget.Toast
import com.mangoloads.player.R
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** One transaction gate for the production process, independent of Activity or player lifetime. */
internal object PortableBackupRuntime {
    private var instance: PortableRestoreRecovery? = null
    // Final caption edits originate on main and enter the same Mutex in UI event order.
    private val captionWrites = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @Synchronized
    fun recovery(context: Context): PortableRestoreRecovery = instance ?: run {
        val app = context.applicationContext
        PortableRestoreRecovery(
            AndroidPortableRestoreDurability(app),
            AndroidPortableRestoreDestination(app),
        ).also { instance = it }
    }

    fun saveCaptionEdit(context: Context, edit: PlayerUiSettingsStore.() -> Unit) {
        val app = context.applicationContext
        captionWrites.launch {
            try {
                recovery(app).withSettledStores { PlayerUiSettingsStore(app).edit() }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                Toast.makeText(app, R.string.portable_caption_save_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
