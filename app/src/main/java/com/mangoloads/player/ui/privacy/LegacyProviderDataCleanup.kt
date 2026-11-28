package com.mangoloads.player.ui.privacy

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.security.KeyStore
import java.security.KeyStoreException

/** Removes only private files and a key left by the now-removed online metadata prototype. */
internal object LegacyProviderDataCleanup {
    internal const val PREFERENCES_NAME = "offline_privacy_cleanup"
    internal const val COMPLETED_KEY = "legacy_provider_residue_removed_v1"

    private const val SETTINGS_FILE = "metadata-settings.bin"
    private const val ARTWORK_DIRECTORY = "tmdb-artwork"
    private const val KEY_ALIAS = "com.mangoloads.player.metadata"

    /** Failure leaves the completion marker unset so the next launch retries. */
    suspend fun run(context: Context): Boolean = withContext(Dispatchers.IO) {
        val app = context.applicationContext
        val preferences = app.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
        if (preferences.getBoolean(COMPLETED_KEY, false)) return@withContext true
        try {
            deleteSettingsResidue(app.noBackupFilesDir)
            deleteArtworkResidue(File(app.noBackupFilesDir, ARTWORK_DIRECTORY))
            deleteLegacyKey()
            if (!preferences.edit().putBoolean(COMPLETED_KEY, true).commit()) {
                throw IOException("Could not record private cleanup completion")
            }
            true
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            false
        }
    }

    private fun deleteSettingsResidue(directory: File) {
        val base = File(directory, SETTINGS_FILE)
        listOf(base, File(base.path + ".bak"), File(base.path + ".new")).forEach { file ->
            if (file.exists() && !file.delete() && file.exists()) {
                throw IOException("Could not remove private metadata settings residue")
            }
        }
    }

    private fun deleteArtworkResidue(root: File) {
        if (!root.exists()) return
        val canonicalRoot = root.canonicalFile
        deletePrivateTree(root, canonicalRoot)
        if (root.exists()) throw IOException("Could not remove private artwork residue")
    }

    private fun deletePrivateTree(file: File, canonicalRoot: File) {
        if (Files.isSymbolicLink(file.toPath())) {
            throw IOException("Unexpected link in private artwork residue")
        }
        val canonical = file.canonicalFile
        val allowedRoot = canonicalRoot.path
        if (canonical.path != allowedRoot && !canonical.path.startsWith(allowedRoot + File.separator)) {
            throw IOException("Private artwork path escaped its cache directory")
        }
        if (file.isDirectory) {
            val children = file.listFiles() ?: throw IOException("Could not list private artwork residue")
            children.forEach { deletePrivateTree(it, canonicalRoot) }
        }
        if (!file.delete() && file.exists()) throw IOException("Could not delete private artwork residue")
    }

    private fun deleteLegacyKey() {
        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)
        if (keyStore.containsAlias(KEY_ALIAS)) keyStore.deleteEntry(KEY_ALIAS)
        if (keyStore.containsAlias(KEY_ALIAS)) throw KeyStoreException("Could not remove legacy provider key")
    }
}
