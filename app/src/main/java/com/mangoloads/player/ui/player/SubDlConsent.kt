package com.mangoloads.player.ui.player

import android.content.Context
import android.content.SharedPreferences
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal enum class SubDlConfiguration { OFF, READY, KEY_REQUIRED, KEY_REJECTED, UNAVAILABLE }

/** A worker captures one non-secret generation. It may not keep using a replaced or disabled key. */
internal class AuthorizedSubDlKey(val generation: String, val key: SubDlKey) {
    override fun toString() = "SubDL authorization (redacted)"
}

/** Store only mode and a random generation here. The key exists solely in the private vault. */
internal class SubDlConsent(
    context: Context,
    private val settingsName: String = "optional-subdl-v1",
    private val ownedTestVault: SubDlKeyVault? = null,
) {
    private val app = context.applicationContext
    private companion object {
        const val ENABLED = "subtitle_downloads_enabled"
        const val GENERATION = "consent_generation"
        const val REJECTED = "credential_rejected_for_generation"
        val lock = Mutex()
    }

    suspend fun state(): SubDlConfiguration = locked { prefs ->
        val generation = prefs.getString(GENERATION, null)
        val hasKey = try {
            readKey() != null
        } catch (_: IOException) {
            return@locked SubDlConfiguration.UNAVAILABLE
        }
        when {
            !hasKey || generation == null -> SubDlConfiguration.KEY_REQUIRED
            prefs.getString(REJECTED, null) == generation -> SubDlConfiguration.KEY_REJECTED
            prefs.getBoolean(ENABLED, false) -> SubDlConfiguration.READY
            else -> SubDlConfiguration.OFF
        }
    }

    suspend fun replaceKey(key: SubDlKey) = locked { prefs ->
        // Disable first so a crash during replacement can never start requests under older consent.
        prefs.edit().putBoolean(ENABLED, false).remove(GENERATION).remove(REJECTED).commitChecked()
        saveKey(key)
        prefs.edit().putString(GENERATION, UUID.randomUUID().toString()).commitChecked()
    }

    suspend fun clearKey() = locked { prefs ->
        prefs.edit().putBoolean(ENABLED, false).remove(GENERATION).remove(REJECTED).commitChecked()
        removeKey()
    }

    suspend fun enable(enabled: Boolean): Boolean = locked { prefs ->
        val generation = prefs.getString(GENERATION, null)
        if (enabled && (generation == null || prefs.getString(REJECTED, null) == generation ||
                readKey() == null)
        ) return@locked false
        // Changing consent invalidates old work even if it is quickly toggled back on.
        val next = prefs.edit().putBoolean(ENABLED, enabled)
        if (generation != null && prefs.getString(REJECTED, null) != generation) {
            next.putString(GENERATION, UUID.randomUUID().toString())
        }
        if (!next.commit()) {
            // SharedPreferences can update its in-memory value before a failed disk commit.
            prefs.edit().putBoolean(ENABLED, false).commit()
            throw IOException("Subtitle preferences could not be saved")
        }
        true
    }

    suspend fun authorized(): AuthorizedSubDlKey? = locked { prefs ->
        val generation = prefs.getString(GENERATION, null) ?: return@locked null
        if (!prefs.isCurrent(generation)) return@locked null
        readKey()?.let { AuthorizedSubDlKey(generation, it) }
    }

    suspend fun isCurrent(generation: String): Boolean =
        locked { prefs -> prefs.isCurrent(generation) }

    suspend fun markRejected(generation: String) = locked { prefs ->
        if (prefs.getString(GENERATION, null) == generation) {
            prefs.edit().putBoolean(ENABLED, false).putString(REJECTED, generation).commitChecked()
        }
    }

    private fun SharedPreferences.isCurrent(generation: String): Boolean =
        getBoolean(ENABLED, false) && getString(GENERATION, null) == generation &&
            getString(REJECTED, null) != generation

    private suspend fun readKey(): SubDlKey? =
        if (ownedTestVault != null) ownedTestVault.read() else SubDlCredentials.read(app)
    private suspend fun saveKey(key: SubDlKey) =
        if (ownedTestVault != null) ownedTestVault.save(key) else SubDlCredentials.save(app, key)
    private suspend fun removeKey() =
        if (ownedTestVault != null) ownedTestVault.remove() else SubDlCredentials.remove(app)

    private suspend fun <T> locked(action: suspend (SharedPreferences) -> T): T =
        withContext(Dispatchers.IO) {
            lock.withLock { action(app.getSharedPreferences(settingsName, Context.MODE_PRIVATE)) }
        }

    private fun SharedPreferences.Editor.commitChecked() {
        if (!commit()) throw IOException("Subtitle preferences could not be saved")
    }
}
