package com.mangoloads.player.ui.player

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import com.mangoloads.player.io.readSmallDocument
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.file.Files
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.MessageDigest
import java.security.ProviderException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Accept a bounded Bearer token, never a header fragment or URL. */
internal class SubDlKey private constructor(private val token: String) {
    fun authorizationHeader(): String = "Bearer $token"
    internal fun bytes(): ByteArray = token.encodeToByteArray()
    override fun toString(): String = "SubDL API key (redacted)"

    companion object {
        const val MAX_BYTES = 256
        private val tokenSyntax = Regex("[A-Za-z0-9._~+/-]+={0,2}")
        fun parse(value: String): SubDlKey? =
            value.takeIf { it.length in 1..MAX_BYTES && tokenSyntax.matches(it) }?.let(::SubDlKey)
    }
}

internal object SubDlCredentials {
    private fun vault(context: Context) = SubDlKeyVault(context.applicationContext.noBackupFilesDir, ALIAS)
    suspend fun read(context: Context): SubDlKey? = vault(context).read()
    suspend fun save(context: Context, key: SubDlKey) = vault(context).save(key)
    suspend fun remove(context: Context) = vault(context).remove()

    private const val ALIAS = "brrPlayer.subdl-credential.v1"
}

/** No defaults, backup, logging or network. All callers serialize credential changes off the UI thread. */
internal class SubDlKeyVault(private val directory: File, private val alias: String) {
    suspend fun read(): SubDlKey? = access { readRecord(location()) }

    suspend fun save(key: SubDlKey): Unit = access {
        val file = location()
        val plaintext = key.bytes()
        try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, existingKey() ?: generateKey())
            cipher.updateAAD(aad())
            val nonce = cipher.iv
            if (nonce.size != NONCE_BYTES) throw IOException("Unexpected subtitle credential nonce")
            val ciphertext = cipher.doFinal(plaintext)
            val record = ByteBuffer.allocate(HEADER_BYTES + ciphertext.size)
                .putInt(MAGIC).put(nonce).put(ciphertext).array()
            val output = file.startWrite()
            try {
                output.write(record)
                output.fd.sync()
                file.finishWrite(output)
            } catch (failure: IOException) {
                file.failWrite(output)
                throw failure
            }
            // AtomicFile can log a failed rename instead of throwing it.
            val committed = readRecord(file)?.bytes() ?: throw IOException("Subtitle credential was not saved")
            try {
                if (!MessageDigest.isEqual(plaintext, committed)) throw IOException("Subtitle credential did not commit")
            } finally {
                committed.fill(0)
            }
        } finally {
            plaintext.fill(0)
        }
    }

    suspend fun remove(): Unit = access {
        val file = location()
        // Revoke the encryption key first, so a failed file deletion cannot leave a usable credential.
        keyStore().deleteEntry(alias)
        file.delete()
        if (recordPaths(file.baseFile.parentFile!!).any { it.exists() }) {
            throw IOException("Subtitle credential could not be removed")
        }
    }

    private suspend fun <T> access(action: () -> T): T = withContext(Dispatchers.IO) {
        lock.withLock {
            try {
                action()
            } catch (_: GeneralSecurityException) {
                throw IOException("Private subtitle credentials are unavailable")
            } catch (_: ProviderException) {
                throw IOException("Private subtitle credentials are unavailable")
            }
        }
    }

    private fun readRecord(file: AtomicFile): SubDlKey? {
        val input = try { file.openRead() } catch (failure: FileNotFoundException) {
            if (file.baseFile.exists() || File(file.baseFile.path + ".bak").exists()) throw failure
            return null
        }
        val record = input.use { it.readSmallDocument(HEADER_BYTES + TAG_BYTES + SubDlKey.MAX_BYTES) }
        if (record.size < HEADER_BYTES + TAG_BYTES + 1) throw IOException("Invalid subtitle credential record")
        val header = ByteBuffer.wrap(record)
        if (header.int != MAGIC) throw IOException("Unrecognized subtitle credential record")
        val nonce = ByteArray(NONCE_BYTES).also { header.get(it) }
        val key = existingKey() ?: throw IOException("Private subtitle credential key is unavailable")
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BYTES * 8, nonce))
        cipher.updateAAD(aad())
        val plaintext = cipher.doFinal(record, HEADER_BYTES, record.size - HEADER_BYTES)
        return try {
            SubDlKey.parse(plaintext.decodeToString()) ?: throw IOException("Invalid subtitle credential record")
        } finally {
            plaintext.fill(0)
        }
    }

    private fun recordPaths(root: File) = listOf(FILE, "$FILE.bak", "$FILE.new").map { File(root, it) }

    private fun location(): AtomicFile {
        val root = directory.canonicalFile
        if (!root.isDirectory || recordPaths(root).any { Files.isSymbolicLink(it.toPath()) || (it.exists() && !it.isFile) }) {
            throw IOException("Private subtitle credential location is unavailable")
        }
        return AtomicFile(File(root, FILE))
    }

    private fun aad() = "brrPlayer/subtitle-credential/v1/$alias".encodeToByteArray()
    private fun keyStore(): KeyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
    private fun existingKey(): SecretKey? = keyStore().getKey(alias, null)?.let {
        it as? SecretKey ?: throw IOException("Invalid private subtitle credential key")
    }
    private fun generateKey(): SecretKey = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE).apply {
        init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true).build())
    }.generateKey()

    companion object {
        internal const val FILE = "subdl-key-v1.sealed"
        private const val KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val MAGIC = 0x42534431
        private const val NONCE_BYTES = 12
        private const val HEADER_BYTES = 4 + NONCE_BYTES
        private const val TAG_BYTES = 16
        private val lock = Mutex()
    }
}
