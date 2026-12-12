package com.mangoloads.player.data.backup

import android.content.Context
import android.widget.Toast
import com.mangoloads.player.R
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** One transaction gate for the production process, independent of Activity or player lifetime. */
internal object PortableBackupRuntime {
    private var instance: PortableRestoreRecovery? = null
    // Final settings edits enter the same Mutex in UI event order.
    private val settingsWrites = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mutableConfirmedGlass = MutableStateFlow<Boolean?>(null)
    val confirmedGlass = mutableConfirmedGlass.asStateFlow()

    @Synchronized
    fun recovery(context: Context): PortableRestoreRecovery = instance ?: run {
        val app = context.applicationContext
        PortableRestoreRecovery(
            AndroidPortableRestoreDurability(app),
            AndroidPortableRestoreDestination(app),
        ).also { instance = it }
    }

    /** Recheck under the app gate before notifying an already-mounted screen after restore. */
    suspend fun refreshConfirmedGlass(context: Context) {
        val app = context.applicationContext
        recovery(app).withSettledStores {
            mutableConfirmedGlass.value = withContext(Dispatchers.IO) {
                PlayerUiSettingsStore(app).glassEnabled()
            }
        }
    }

    fun saveGlassEdit(context: Context, enabled: Boolean) {
        val app = context.applicationContext
        settingsWrites.launch {
            try {
                recovery(app).withSettledStores {
                    withContext(Dispatchers.IO) {
                        val settings = PlayerUiSettingsStore(app)
                        // Freeze the last valid display value before a failed commit can change memory.
                        mutableConfirmedGlass.compareAndSet(null, settings.glassEnabled())
                        settings.commitPortableGeneral(PortableGeneralSettings(enabled))
                    }
                    mutableConfirmedGlass.value = enabled
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                Toast.makeText(app, R.string.portable_glass_save_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun saveCaptionEdit(context: Context, edit: PlayerUiSettingsStore.() -> Unit) {
        val app = context.applicationContext
        settingsWrites.launch {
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
