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

/** App-private unbound public suggestions: never writes active catalogue choices or media. */
internal object ImportedPortableManualMatches {
    private const val NAME = "imported-manual-matches-v1.sealed"
    private const val KEYSTORE = "AndroidKeyStore"
    private const val ALIAS = "brrPlayer.imported-manual-matches.v1"
    private const val MAGIC = 0x42524D49 // BRMI
    private const val NONCE_BYTES = 12
    private const val HEADER = 4 + NONCE_BYTES
    private const val TAG = 16
    private const val LIMIT = HEADER + PortableManualMatches.MAX_BYTES + TAG
    private val aad = "brrPlayer/imported-manual-matches/v1".encodeToByteArray()
    private val lock = Mutex()

    suspend fun read(context: Context): List<PortableManualMatch> = withContext(Dispatchers.IO) {
        lock.withLock { readMatches(location(context)) }
    }

    /** Caller owns the production restore gate; any lost or conflicting old suggestion is refused. */
    suspend fun merge(context: Context, target: List<PortableManualMatch>) = withContext(Dispatchers.IO) {
        lock.withLock {
            val file = location(context)
            val previous = readMatches(file)
            val canonical = target.sortedBy { it.identity.groupKey }
            val exactlyAdditive = mergePortableManualSuggestions(previous, canonical)
            if (exactlyAdditive != canonical) throw IOException("Restore would remove an existing manual suggestion")
            if (canonical == previous) return@withLock
            val payload = PortableManualMatches.encode(canonical)
            val frame = try {
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(Cipher.ENCRYPT_MODE, existingKey() ?: generateKey())
                cipher.updateAAD(aad)
                val iv = cipher.iv
                if (iv.size != NONCE_BYTES) throw IOException("Invalid manual suggestion nonce")
                val encrypted = cipher.doFinal(payload)
                ByteBuffer.allocate(HEADER + encrypted.size).putInt(MAGIC).put(iv).put(encrypted).array()
            } finally {
                payload.fill(0)
            }
            val writer = file.startWrite()
            try {
                writer.write(frame)
                writer.fd.sync()
                file.finishWrite(writer)
            } catch (failure: IOException) {
                file.failWrite(writer)
                throw failure
            }
            if (readMatches(file) != canonical) throw IOException("Manual suggestions did not match committed values")
        }
    }

    private fun readMatches(file: AtomicFile): List<PortableManualMatch> {
        val input = try { file.openRead() } catch (failure: FileNotFoundException) {
            if (file.baseFile.exists() || File(file.baseFile.path + ".bak").exists()) throw failure
            return emptyList()
        }
        val frame = input.use {
            val bytes = ByteArray(LIMIT + 1)
            var size = 0
            while (size < bytes.size) {
                val count = it.read(bytes, size, bytes.size - size)
                if (count < 0) break
                if (count == 0) throw IOException("Manual suggestion read stalled")
                size += count
            }
            bytes.copyOf(size)
        }
        if (frame.size !in (HEADER + TAG)..LIMIT) throw IOException("Invalid manual suggestion record size")
        val header = ByteBuffer.wrap(frame)
        if (header.int != MAGIC) throw IOException("Unsupported manual suggestion record")
        val iv = ByteArray(NONCE_BYTES).also { header.get(it) }
        val key = existingKey() ?: throw IOException("Manual suggestion key unavailable")
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG * 8, iv))
        cipher.updateAAD(aad)
        val plaintext = cipher.doFinal(frame, HEADER, frame.size - HEADER)
        return try { PortableManualMatches.decode(plaintext) }
        finally { plaintext.fill(0) }
    }

    private fun location(context: Context): AtomicFile {
        val root = context.applicationContext.noBackupFilesDir.canonicalFile
        for (name in listOf(NAME, "$NAME.bak", "$NAME.new")) {
            val target = File(root, name)
            if (Files.isSymbolicLink(target.toPath()) || (target.exists() && !target.isFile)) {
                throw IOException("Invalid manual suggestion location")
            }
        }
        return AtomicFile(File(root, NAME))
    }

    private fun existingKey(): SecretKey? = KeyStore.getInstance(KEYSTORE).run {
        load(null)
        val stored = getKey(ALIAS, null) ?: return null
        stored as? SecretKey ?: throw IOException("Invalid manual suggestion key")
    }

    private fun generateKey(): SecretKey = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE).apply {
        init(KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true).build())
    }.generateKey()
}

internal fun mergePortableManualSuggestions(
    existing: List<PortableManualMatch>,
    additions: List<PortableManualMatch>,
): List<PortableManualMatch> {
    val rows = LinkedHashMap<String, PortableManualMatch>()
    for (section in listOf(existing, additions)) {
        if (section.size > PortableManualMatches.MAX_RECORDS) throw IOException("Too many manual suggestions")
        val seen = HashSet<String>()
        for (choice in section) {
            val id = choice.identity.imdbId
            if (!seen.add(id)) throw IOException("Duplicate manual suggestion")
            val old = rows.putIfAbsent(id, choice)
            if (old != null && old != choice) throw IOException("Conflicting manual suggestions")
            if (rows.size > PortableManualMatches.MAX_RECORDS) throw IOException("Too many manual suggestions")
        }
    }
    return rows.values.sortedBy { it.identity.groupKey }
}
