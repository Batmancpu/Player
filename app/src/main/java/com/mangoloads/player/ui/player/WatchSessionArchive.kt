package com.mangoloads.player.ui.player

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
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal data class WatchArchiveCheckpoint(val playedMs: Long, val closed: Boolean) {
    init { require(playedMs >= 0L) }
}

/** Local history is independent of the selected tree, resume position and regenerable caches. */
internal object WatchSessionArchive {
    private const val DIRECTORY = "watch-history-v1"
    private const val KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "brrPlayer.watch-history.aes.v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val VERSION_MAGIC = 0x42525731 // BRW1
    private const val IV_BYTES = 12
    private const val BODY_BYTES = 9
    private const val TAG_BITS = 128
    private const val RECORD_BYTES = 4 + IV_BYTES + BODY_BYTES + TAG_BITS / 8
    private val gate = Mutex()
    private val recordName = Regex("[0-9a-f-]{36}\\.checkpoint(?:\\.bak|\\.new)?")

    /** Never replace unreadable history or reopen a finalized session. */
    suspend fun checkpoint(
        context: Context, id: UUID, update: WatchArchiveCheckpoint,
    ): WatchArchiveCheckpoint = withContext(Dispatchers.IO) {
        gate.withLock {
            val dir = archiveDirectory(context, create = true) ?: throw IOException("History storage unavailable")
            val target = recordFile(dir, id)
            val keyStore = openKeyStore()
            val previousBytes = readRecord(target)
            val key = findKey(keyStore) ?: run {
                val existing = dir.list() ?: throw IOException("History storage unavailable")
                if (previousBytes != null || existing.any(recordName::matches)) {
                    throw IOException("History key unavailable")
                }
                newKey()
            }
            val previous = previousBytes?.let { decode(it, key, id) }
            if (previous?.closed == true) return@withLock previous
            val merged = update.copy(playedMs = maxOf(update.playedMs, previous?.playedMs ?: 0L))
            if (previous == merged) return@withLock merged
            val encoded = encode(merged, key, id)
            val output = target.startWrite()
            try {
                output.write(encoded)
                // AtomicFile reports some fsync/rename failures through Android logs.
                output.fd.sync()
                target.finishWrite(output)
            } catch (failure: IOException) {
                target.failWrite(output)
                throw failure
            }
            if (readRecord(target)?.contentEquals(encoded) != true) throw IOException("History write not committed")
            merged
        }
    }

    /** Missing and corrupt are distinct; caller must surface inability to read, not reset history. */
    suspend fun load(context: Context, id: UUID): WatchArchiveCheckpoint? = withContext(Dispatchers.IO) {
        gate.withLock {
            val dir = archiveDirectory(context, create = false) ?: return@withLock null
            val contents = readRecord(recordFile(dir, id)) ?: return@withLock null
            val key = findKey(openKeyStore()) ?: throw IOException("History key unavailable")
            decode(contents, key, id)
        }
    }

    private fun archiveDirectory(context: Context, create: Boolean): File? {
        val root = context.applicationContext.noBackupFilesDir.canonicalFile
        val dir = File(root, DIRECTORY)
        if (Files.isSymbolicLink(dir.toPath()) || dir.canonicalFile != dir) throw IOException("Invalid history storage")
        if (!dir.exists() && !create) return null
        if (!dir.exists() && !dir.mkdir()) throw IOException("History storage unavailable")
        if (!dir.isDirectory) throw IOException("Invalid history storage")
        return dir
    }

    private fun recordFile(dir: File, id: UUID): AtomicFile {
        val file = File(dir, "$id.checkpoint")
        if (listOf(file, File(dir, "${file.name}.new"), File(dir, "${file.name}.bak")).any {
                Files.isSymbolicLink(it.toPath()) || (it.exists() && !it.isFile)
            }
        ) throw IOException("Invalid history record")
        return AtomicFile(file)
    }

    private fun readRecord(file: AtomicFile): ByteArray? {
        val input = try {
            file.openRead()
        } catch (failure: FileNotFoundException) {
            if (file.baseFile.exists() || File(file.baseFile.path + ".bak").exists()) throw failure
            return null
        }
        return input.use {
            val bytes = ByteArray(RECORD_BYTES)
            var offset = 0
            while (offset < bytes.size) {
                val count = it.read(bytes, offset, bytes.size - offset)
                if (count <= 0) throw IOException("Truncated history record")
                offset += count
            }
            if (it.read() != -1) throw IOException("Oversized history record")
            bytes
        }
    }

    private fun openKeyStore(): KeyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }

    private fun findKey(store: KeyStore): SecretKey? {
        val key = store.getKey(KEY_ALIAS, null) ?: return null
        return key as? SecretKey ?: throw IOException("Invalid history key")
    }

    private fun newKey(): SecretKey = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE).apply {
        init(
            KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build(),
        )
    }.generateKey()

    private fun aad(id: UUID): ByteArray = ByteBuffer.allocate(20).putInt(VERSION_MAGIC)
        .putLong(id.mostSignificantBits).putLong(id.leastSignificantBits).array()

    private fun encode(value: WatchArchiveCheckpoint, key: SecretKey, id: UUID): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key) // Let Android Keystore generate each random nonce.
        cipher.updateAAD(aad(id))
        val iv = cipher.iv
        if (iv.size != IV_BYTES) throw IOException("Unsupported history nonce")
        val plain = ByteBuffer.allocate(BODY_BYTES).putLong(value.playedMs)
            .put((if (value.closed) 1 else 0).toByte()).array()
        return try {
            ByteBuffer.allocate(RECORD_BYTES).putInt(VERSION_MAGIC).put(iv).put(cipher.doFinal(plain)).array()
        } finally {
            plain.fill(0)
        }
    }

    private fun decode(value: ByteArray, key: SecretKey, id: UUID): WatchArchiveCheckpoint {
        val envelope = ByteBuffer.wrap(value)
        if (envelope.int != VERSION_MAGIC) throw IOException("Unsupported history record version")
        val iv = ByteArray(IV_BYTES).also { envelope.get(it) }
        val encrypted = ByteArray(envelope.remaining()).also { envelope.get(it) }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
        cipher.updateAAD(aad(id))
        val plain = cipher.doFinal(encrypted)
        return try {
            if (plain.size != BODY_BYTES) throw IOException("Invalid history data")
            val body = ByteBuffer.wrap(plain)
            val played = body.long
            val flag = body.get().toInt()
            if (played < 0 || flag !in 0..1) throw IOException("Invalid history checkpoint")
            WatchArchiveCheckpoint(played, flag == 1)
        } finally {
            plain.fill(0)
        }
    }
}
