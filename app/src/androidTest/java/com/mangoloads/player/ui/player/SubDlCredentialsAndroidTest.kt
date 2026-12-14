package com.mangoloads.player.ui.player

import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.io.IOException
import java.security.KeyStore
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SubDlCredentialsAndroidTest {
    @Test fun sealedKeySurvivesReopenAndReplacementButNotTamperingOrRevocation() = runBlocking {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val alias = "brrPlayer.test.subdl.${UUID.randomUUID()}"
        val directory = File(app.noBackupFilesDir, alias)
        assertTrue(directory.mkdir())
        val vault = SubDlKeyVault(directory, alias)
        val record = File(directory, SubDlKeyVault.FILE)
        val first = "owned-fixture-token-1"
        val second = "owned-fixture-token-2"
        fun keyStore() = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        try {
            assertNull(vault.read())
            assertFalse(keyStore().containsAlias(alias))
            val token = checkNotNull(SubDlKey.parse(first))
            vault.save(token)
            val firstCiphertext = record.readBytes()
            assertFalse(firstCiphertext.decodeToString().contains(first))
            assertFalse(token.toString().contains(first))
            assertEquals("Bearer $first", SubDlKeyVault(directory, alias).read()?.authorizationHeader())
            vault.save(token)
            assertFalse(firstCiphertext.contentEquals(record.readBytes()))
            vault.save(checkNotNull(SubDlKey.parse(second)))
            assertEquals("Bearer $second", SubDlKeyVault(directory, alias).read()?.authorizationHeader())
            val valid = record.readBytes()
            record.writeBytes(valid.copyOf().apply { this[lastIndex] = (last().toInt() xor 1).toByte() })
            assertTrue(runCatching { SubDlKeyVault(directory, alias).read() }.exceptionOrNull() is IOException)
            vault.remove()
            assertFalse(record.exists())
            assertFalse(keyStore().containsAlias(alias))
            assertNull(SubDlKeyVault(directory, alias).read())
            record.writeBytes(valid)
            assertTrue(runCatching { vault.read() }.exceptionOrNull() is IOException)
            assertFalse(keyStore().containsAlias(alias))
        } finally {
            vault.remove()
            directory.deleteRecursively()
        }
    }

    @Test fun rejectsWhitespaceHeaderInjectionAndOversize() {
        for (invalid in listOf("", "with space", "a\r\nb", "https://x", "bad?secret", "a".repeat(257))) {
            assertNull(SubDlKey.parse(invalid))
        }
        assertEquals("Bearer aZ-09._~+/=", SubDlKey.parse("aZ-09._~+/=")?.authorizationHeader())
    }
}
