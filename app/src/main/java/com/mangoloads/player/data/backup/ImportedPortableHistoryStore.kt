package com.mangoloads.player.data.backup

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.file.Files
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Persist imported portable facts, not a copy of the native watch archive. */
internal object ImportedPortableHistoryStore {
    private const val NAME = "imported-watch-history-v1.sealed"
    private const val KEYSTORE = "AndroidKeyStore"
    private const val KEY = "brrPlayer.imported-watch-history.v1"
    private const val MAGIC = 0x42524931 // BRI1
    private const val NONCE_BYTES = 12
    private const val HEADER_BYTES = 4 + NONCE_BYTES
    private const val TAG_BYTES = 16
    private const val LIMIT = HEADER_BYTES + PortableHistoryRecords.MAX_BYTES + TAG_BYTES
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private val aad = "brrPlayer/imported-watch-history/v1".encodeToByteArray()
    private val mutex = Mutex()

    suspend fun read(context: Context): List<PortableHistoryRecord> = withContext(Dispatchers.IO) {
        mutex.withLock { readRecords(file(context)) }
    }

    /**
     * Caller must hold the app's gate across the native snapshot and merge. This store
     * never mutates the native archive, and will not discard an unrelated imported fact.
     */
    suspend fun merge(
        context: Context,
        native: List<PortableHistoryRecord>,
        confirmedTarget: List<PortableHistoryRecord>,
    ) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val file = file(context)
            val before = readRecords(file)
            val next = calculateImportedHistory(native, before, confirmedTarget)
            if (before == next) return@withLock
            val sealed = seal(next, existingKey() ?: newKey())
            val stream = file.startWrite()
            try {
                stream.write(sealed)
                stream.fd.sync()
                file.finishWrite(stream)
            } catch (failure: IOException) {
                file.failWrite(stream)
                throw failure
            }
            if (readBytes(file)?.contentEquals(sealed) != true) throw IOException("Imported history was not committed")
        }
    }

    /** Complete only a previously confirmed Replay-history reset under the app gate. */
    internal suspend fun purgeConfirmedReplayHistory(context: Context) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val target = file(context)
            target.delete()
            if (listOf(target.baseFile, File(target.baseFile.path + ".bak"), File(target.baseFile.path + ".new"))
                    .any { it.exists() }) throw IOException("Imported viewing history reset did not persist")
        }
    }

    private fun file(context: Context): AtomicFile {
        val root = context.applicationContext.noBackupFilesDir.canonicalFile
        val target = File(root, NAME)
        for (path in listOf(target, File(root, "$NAME.bak"), File(root, "$NAME.new"))) {
            if (Files.isSymbolicLink(path.toPath()) || (path.exists() && !path.isFile)) {
                throw IOException("Invalid imported history location")
            }
        }
        return AtomicFile(target)
    }

    private fun readBytes(file: AtomicFile): ByteArray? {
        val stream = try { file.openRead() } catch (failure: FileNotFoundException) {
            if (file.baseFile.exists() || File(file.baseFile.path + ".bak").exists()) throw failure
            return null
        }
        return stream.use {
            val length = it.channel.size()
            if (length !in (HEADER_BYTES + TAG_BYTES).toLong()..LIMIT.toLong())
                throw IOException("Invalid imported history size")
            val buffer = ByteArray(length.toInt())
            var used = 0
            while (used < buffer.size) {
                val count = it.read(buffer, used, buffer.size - used)
                if (count <= 0) throw IOException("Imported history truncated")
                used += count
            }
            if (it.read() != -1) throw IOException("Imported history grew")
            buffer
        }
    }

    private fun readRecords(file: AtomicFile): List<PortableHistoryRecord> {
        val bytes = readBytes(file) ?: return emptyList()
        val key = existingKey() ?: throw IOException("Imported history key unavailable")
        val input = ByteBuffer.wrap(bytes)
        if (input.int != MAGIC) throw IOException("Unsupported imported history")
        val nonce = ByteArray(NONCE_BYTES).also { input.get(it) }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BYTES * 8, nonce))
        cipher.updateAAD(aad)
        val plaintext = cipher.doFinal(bytes, HEADER_BYTES, bytes.size - HEADER_BYTES)
        return try { PortableHistoryRecords.decode(plaintext) }
        finally { plaintext.fill(0) }
    }

    private fun seal(records: List<PortableHistoryRecord>, key: SecretKey): ByteArray {
        val plaintext = PortableHistoryRecords.encode(records)
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key)
            cipher.updateAAD(aad)
            val nonce = cipher.iv
            if (nonce.size != NONCE_BYTES) throw IOException("Unsupported imported history nonce")
            val encrypted = cipher.doFinal(plaintext)
            ByteBuffer.allocate(HEADER_BYTES + encrypted.size).putInt(MAGIC).put(nonce).put(encrypted).array()
        } finally {
            plaintext.fill(0)
        }
    }

    private fun existingKey(): SecretKey? = KeyStore.getInstance(KEYSTORE).run {
        load(null)
        val key = getKey(KEY, null) ?: return null
        key as? SecretKey ?: throw IOException("Invalid imported history key")
    }

    private fun newKey(): SecretKey = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE).apply {
        init(KeyGenParameterSpec.Builder(KEY, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true).build())
    }.generateKey()
}
