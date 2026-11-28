package com.mangoloads.player.ui.privacy

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.nio.file.Files
import java.security.KeyStore
import javax.crypto.KeyGenerator
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LegacyProviderDataCleanupAndroidTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val settings get() = File(context.noBackupFilesDir, "metadata-settings.bin")
    private val artwork get() = File(context.noBackupFilesDir, "tmdb-artwork")
    private val preferences get() = context.getSharedPreferences(
        LegacyProviderDataCleanup.PREFERENCES_NAME,
        Context.MODE_PRIVATE,
    )

    @After
    fun removeSyntheticResidue() {
        settings.delete()
        File(settings.path + ".bak").delete()
        File(settings.path + ".new").delete()
        Files.deleteIfExists(File(artwork, "escape-link").toPath())
        artwork.deleteRecursively()
        File(context.noBackupFilesDir, "unrelated-private-sentinel").delete()
        keyStore().deleteEntry(KEY_ALIAS)
        preferences.edit().remove(LegacyProviderDataCleanup.COMPLETED_KEY).commit()
    }

    @Test
    fun removesOnlyKnownPrivateProviderResidueAndPreservesUnrelatedFiles() = runBlocking {
        preferences.edit().remove(LegacyProviderDataCleanup.COMPLETED_KEY).commit()
        settings.writeText("synthetic encrypted settings")
        File(settings.path + ".bak").writeText("synthetic backup")
        File(settings.path + ".new").writeText("synthetic temporary")
        File(artwork, "nested/poster.jpg").apply {
            parentFile?.mkdirs()
            writeBytes(byteArrayOf(1, 2, 3))
        }
        val unrelated = File(context.noBackupFilesDir, "unrelated-private-sentinel").apply {
            writeText("keep")
        }
        createLegacyKey()

        assertTrue(LegacyProviderDataCleanup.run(context))
        assertFalse(settings.exists())
        assertFalse(File(settings.path + ".bak").exists())
        assertFalse(File(settings.path + ".new").exists())
        assertFalse(artwork.exists())
        assertFalse(keyStore().containsAlias(KEY_ALIAS))
        assertTrue("The cleaner must not delete other app-private files", unrelated.exists())
        assertTrue(preferences.getBoolean(LegacyProviderDataCleanup.COMPLETED_KEY, false))
    }

    @Test
    fun refusesArtworkSymlinkAndLeavesCleanupRetryable() = runBlocking {
        preferences.edit().remove(LegacyProviderDataCleanup.COMPLETED_KEY).commit()
        val outsideSentinel = File(context.noBackupFilesDir, "unrelated-private-sentinel").apply {
            writeText("keep")
        }
        val link = File(artwork, "escape-link").apply { parentFile?.mkdirs() }
        Files.createSymbolicLink(link.toPath(), outsideSentinel.toPath())

        assertFalse(LegacyProviderDataCleanup.run(context))
        assertTrue("The cleanup must not follow a link out of its exact cache root", outsideSentinel.exists())
        assertTrue(Files.isSymbolicLink(link.toPath()))
        assertFalse("Incomplete cleanup must retry on the next launch", preferences.getBoolean(
            LegacyProviderDataCleanup.COMPLETED_KEY,
            false,
        ))
    }

    private fun createLegacyKey() {
        keyStore().deleteEntry(KEY_ALIAS)
        KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
            init(
                KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setRandomizedEncryptionRequired(true)
                    .build(),
            )
        }.generateKey()
    }

    private fun keyStore() = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    companion object {
        private const val KEY_ALIAS = "com.mangoloads.player.metadata"
    }
}
