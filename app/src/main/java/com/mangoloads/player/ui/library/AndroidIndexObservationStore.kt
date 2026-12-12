package com.mangoloads.player.ui.library

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import com.mangoloads.player.ui.player.WatchEditionIdentity
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.file.Files
import java.security.KeyStore
import java.time.LocalDate
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Private per-library archive, intentionally independent of active Room rows and folder forget. */
internal object AndroidIndexObservationStore {
    private const val DIR = "index-observations-v1"
    private const val STORE = "AndroidKeyStore"
    private const val SCOPE_KEY = "brrPlayer.index-observations.scope.v1"
    private const val DATA_KEY = "brrPlayer.index-observations.data.v1"
    private const val MAC_ALGORITHM = "HmacSHA256"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val MAGIC = 0x42525845 // BRXE encrypted frame; payload is BRX1.
    private const val NONCE_BYTES = 12
    private const val TAG_BYTES = 16
    private const val HEADER_BYTES = 4 + NONCE_BYTES
    private const val LIMIT = HEADER_BYTES + IndexObservationCodec.MAX_BYTES + TAG_BYTES
    private val fileName = Regex("[a-f0-9]{64}\\.brx(?:\\.bak|\\.new)?")
    private val scopeAad = "brrPlayer/index-observations/scope/v1".encodeToByteArray()
    private val dataAad = "brrPlayer/index-observations/data/v1".encodeToByteArray()
    private val lock = Mutex()

    /** Persist only an accepted current completed scan; no folder grant or media is written. */
    suspend fun recordCommittedScan(
        context: Context,
        activeTree: String,
        observedRevisions: List<WatchEditionIdentity>,
        observedDay: LocalDate?,
        stillCurrent: () -> Boolean,
    ): Boolean = withContext(Dispatchers.IO) {
        lock.withLock {
            if (!stillCurrent()) return@withLock false
            val dir = directory(context, create = true) ?: throw IOException("Index observation storage unavailable")
            val store = openKeyStore()
            val scopeKey = key(store, SCOPE_KEY) ?: createIfEmpty(dir, ::createScopeKey)
            val scope = scopeToken(scopeKey, activeTree)
            val file = observationFile(dir, scope)
            val previousBytes = readBytes(file)
            val dataKey = key(store, DATA_KEY) ?: createIfEmpty(dir, ::createDataKey)
            val previous = previousBytes?.let { verify(it, dataKey, scope) } ?: IndexObservationHistory()
            val result = previous.afterCommittedScan(observedRevisions, observedDay)
            if (result === previous) return@withLock stillCurrent()
            val sealed = seal(result, dataKey, scope)
            val coroutine = currentCoroutineContext()
            coroutine.ensureActive()
            if (!stillCurrent()) return@withLock false
            val stream = file.startWrite()
            try {
                stream.write(sealed)
                stream.fd.sync()
                coroutine.ensureActive()
                if (!stillCurrent()) {
                    file.failWrite(stream)
                    return@withLock false
                }
                file.finishWrite(stream)
            } catch (failure: Throwable) {
                file.failWrite(stream)
                throw failure
            }
            if (readBytes(file)?.contentEquals(sealed) != true) throw IOException("Index observations were not committed")
            true
        }
    }

    suspend fun load(context: Context, activeTree: String): IndexObservationHistory = withContext(Dispatchers.IO) {
        lock.withLock {
            val dir = directory(context, create = false) ?: return@withLock IndexObservationHistory()
            val store = openKeyStore()
            val scopeKey = key(store, SCOPE_KEY)
            if (scopeKey == null) {
                if (hasRecords(dir)) throw IOException("Index observation scope key unavailable")
                return@withLock IndexObservationHistory()
            }
            val scope = scopeToken(scopeKey, activeTree)
            val bytes = readBytes(observationFile(dir, scope)) ?: return@withLock IndexObservationHistory()
            val dataKey = key(store, DATA_KEY) ?: throw IOException("Index observation data key unavailable")
            verify(bytes, dataKey, scope)
        }
    }

    private fun openKeyStore() = KeyStore.getInstance(STORE).apply { load(null) }

    private fun key(store: KeyStore, alias: String): SecretKey? {
        val found = store.getKey(alias, null) ?: return null
        return found as? SecretKey ?: throw IOException("Invalid index observation key")
    }

    private fun createIfEmpty(dir: File, create: () -> SecretKey): SecretKey {
        if (hasRecords(dir)) throw IOException("Index observation key unavailable")
        return create()
    }

    private fun hasRecords(dir: File): Boolean = Files.newDirectoryStream(dir.toPath()).use { entries ->
        entries.any { fileName.matches(it.fileName.toString()) }
    }

    private fun directory(context: Context, create: Boolean): File? {
        val root = context.applicationContext.noBackupFilesDir.canonicalFile
        val dir = File(root, DIR)
        if (Files.isSymbolicLink(dir.toPath()) || dir.canonicalFile != dir) throw IOException("Invalid index observation location")
        if (!dir.exists() && !create) return null
        if (!dir.exists() && !dir.mkdir()) throw IOException("Index observation storage unavailable")
        if (!dir.isDirectory) throw IOException("Invalid index observation location")
        return dir
    }

    private fun scopeToken(key: SecretKey, activeTree: String): ByteArray {
        if (activeTree.length !in 1..16_384) throw IOException("Invalid index observation scope")
        val mac = Mac.getInstance(MAC_ALGORITHM)
        mac.init(key)
        mac.update(scopeAad)
        val bytes = activeTree.encodeToByteArray()
        return try { mac.doFinal(bytes) } finally { bytes.fill(0) }
    }

    private fun observationFile(dir: File, scope: ByteArray): AtomicFile {
        val name = scope.joinToString("") { (it.toInt() and 255).toString(16).padStart(2, '0') } + ".brx"
        val file = File(dir, name)
        if (listOf(file, File(dir, "$name.bak"), File(dir, "$name.new")).any {
                Files.isSymbolicLink(it.toPath()) || (it.exists() && !it.isFile)
            }) throw IOException("Invalid index observation file")
        return AtomicFile(file)
    }

    private fun readBytes(file: AtomicFile): ByteArray? {
        val input = try { file.openRead() } catch (failure: FileNotFoundException) {
            if (file.baseFile.exists() || File(file.baseFile.path + ".bak").exists()) throw failure
            return null
        }
        return input.use {
            val data = ByteArray(LIMIT + 1)
            var offset = 0
            while (offset < data.size) {
                val count = it.read(data, offset, data.size - offset)
                if (count < 0) break
                if (count == 0) throw IOException("Index observation read stalled")
                offset += count
            }
            if (offset !in (HEADER_BYTES + TAG_BYTES)..LIMIT) throw IOException("Invalid index observation frame size")
            data.copyOf(offset)
        }
    }

    private fun seal(history: IndexObservationHistory, key: SecretKey, scope: ByteArray): ByteArray {
        val bytes = IndexObservationCodec.encode(history)
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key)
            cipher.updateAAD(dataAad)
            cipher.updateAAD(scope)
            val nonce = cipher.iv
            if (nonce.size != NONCE_BYTES) throw IOException("Unsupported index observation nonce")
            val sealed = cipher.doFinal(bytes)
            ByteBuffer.allocate(HEADER_BYTES + sealed.size).putInt(MAGIC).put(nonce).put(sealed).array()
        } finally { bytes.fill(0) }
    }

    private fun verify(frame: ByteArray, key: SecretKey, scope: ByteArray): IndexObservationHistory {
        val head = ByteBuffer.wrap(frame)
        if (head.int != MAGIC) throw IOException("Unsupported index observation frame")
        val iv = ByteArray(NONCE_BYTES).also { head.get(it) }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BYTES * 8, iv))
        cipher.updateAAD(dataAad)
        cipher.updateAAD(scope)
        val plain = cipher.doFinal(frame, HEADER_BYTES, frame.size - HEADER_BYTES)
        return try { IndexObservationCodec.decode(plain) } finally { plain.fill(0) }
    }

    private fun createScopeKey(): SecretKey = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_HMAC_SHA256, STORE).run {
        init(KeyGenParameterSpec.Builder(SCOPE_KEY, KeyProperties.PURPOSE_SIGN)
            .setDigests(KeyProperties.DIGEST_SHA256).setKeySize(256).build())
        generateKey()
    }

    private fun createDataKey(): SecretKey = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, STORE).run {
        init(KeyGenParameterSpec.Builder(DATA_KEY, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true).build())
        generateKey()
    }
}
