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
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Bind the recovery protocol to Android's app-private durable journal. */
internal class AndroidPortableRestoreDurability(context: Context) : PortableRestoreDurability {
    private val app = context.applicationContext
    override suspend fun read() = PortableRestoreJournal.read(app)
    override suspend fun stage(plan: PendingPortableRestore) = PortableRestoreJournal.stage(app, plan)
    override suspend fun acknowledgeApplied(readback: PendingPortableRestore) =
        PortableRestoreJournal.acknowledgeApplied(app, readback)
}

/** App-private roll-forward journal. It never writes live settings or viewing history. */
internal object PortableRestoreJournal {
    private const val NAME = "portable-restore-v1.pending"
    private const val STORE = "AndroidKeyStore"
    private const val KEY = "brrPlayer.portable-restore.v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val IV_BYTES = 12
    private const val HEADER = 4 + IV_BYTES
    private const val TAG = 16
    private const val ID_BYTES = 16
    private const val LIMIT = HEADER + TAG + ID_BYTES + PortableBackupBundleCodec.MAX_PLAINTEXT_BYTES
    private const val MAGIC = 0x42524A31 // BRJ1
    private val aad = "brrPlayer/portable-restore/journal/v1".encodeToByteArray()
    private val mutex = Mutex()

    suspend fun read(context: Context): PendingPortableRestore? = withContext(Dispatchers.IO) {
        mutex.withLock { readLocked(file(context)) }
    }

    /** Stage only a fully validated and explicitly confirmed merged candidate. */
    suspend fun stage(context: Context, plan: PendingPortableRestore) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val file = file(context)
            val pending = readLocked(file)
            if (pending == plan) return@withLock
            if (pending != null) throw IOException("Another restore is pending")
            val sealed = seal(plan, existingKey() ?: createKey())
            val out = file.startWrite()
            try {
                out.write(sealed)
                out.fd.sync()
                file.finishWrite(out)
            } catch (failure: IOException) {
                file.failWrite(out)
                throw failure
            }
            if (readBytes(file)?.contentEquals(sealed) != true) throw IOException("Pending restore was not committed")
            Unit
        }
    }

    /** The caller must supply a verified full readback from the destination stores. */
    suspend fun acknowledgeApplied(context: Context, readback: PendingPortableRestore) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val file = file(context)
            val pending = readLocked(file) ?: return@withLock
            if (pending != readback) throw IOException("Restore readback does not match the pending record")
            file.delete()
            if (readBytes(file) != null) throw IOException("Restore journal could not be retired")
            Unit
        }
    }

    private fun file(context: Context): AtomicFile {
        val root = context.applicationContext.noBackupFilesDir.canonicalFile
        val file = File(root, NAME)
        for (item in listOf(file, File(root, "$NAME.bak"), File(root, "$NAME.new"))) {
            if (Files.isSymbolicLink(item.toPath()) || (item.exists() && !item.isFile)) {
                throw IOException("Invalid restore journal location")
            }
        }
        return AtomicFile(file)
    }

    private fun readBytes(file: AtomicFile): ByteArray? {
        val stream = try { file.openRead() } catch (failure: FileNotFoundException) {
            if (file.baseFile.exists() || File(file.baseFile.path + ".bak").exists()) throw failure
            return null
        }
        return stream.use {
            val bytes = ByteArray(LIMIT + 1)
            var offset = 0
            while (offset < bytes.size) {
                val count = it.read(bytes, offset, bytes.size - offset)
                if (count < 0) break
                if (count == 0) throw IOException("Restore journal read stalled")
                offset += count
            }
            if (offset !in (HEADER + ID_BYTES + TAG)..LIMIT) throw IOException("Invalid restore journal size")
            bytes.copyOf(offset)
        }
    }

    private fun readLocked(file: AtomicFile): PendingPortableRestore? {
        val bytes = readBytes(file) ?: return null
        val key = existingKey() ?: throw IOException("Restore journal key unavailable")
        val header = ByteBuffer.wrap(bytes)
        if (header.int != MAGIC) throw IOException("Unsupported restore journal")
        val iv = ByteArray(IV_BYTES).also { header.get(it) }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG * 8, iv))
        cipher.updateAAD(aad)
        val plain = cipher.doFinal(bytes, HEADER, bytes.size - HEADER)
        return try {
            if (plain.size <= ID_BYTES) throw IOException("Incomplete restore plan")
            val content = ByteBuffer.wrap(plain)
            val id = UUID(content.long, content.long)
            val target = ByteArray(content.remaining()).also { content.get(it) }
            try { PendingPortableRestore(id, PortableBackupBundleCodec.decodePlaintext(target)) }
            finally { target.fill(0) }
        } finally {
            plain.fill(0)
        }
    }

    private fun seal(plan: PendingPortableRestore, key: SecretKey): ByteArray {
        val target = PortableBackupBundleCodec.encodePlaintext(plan.target)
        try {
            if (target.size > LIMIT - HEADER - ID_BYTES - TAG) throw IOException("Restore plan is too large")
            val plain = ByteBuffer.allocate(ID_BYTES + target.size).putLong(plan.id.mostSignificantBits)
                .putLong(plan.id.leastSignificantBits).put(target).array()
            return try {
                val cipher = Cipher.getInstance(TRANSFORMATION)
                cipher.init(Cipher.ENCRYPT_MODE, key)
                cipher.updateAAD(aad)
                val iv = cipher.iv
                if (iv.size != IV_BYTES) throw IOException("Unsupported restore nonce")
                val encrypted = cipher.doFinal(plain)
                ByteBuffer.allocate(HEADER + encrypted.size).putInt(MAGIC).put(iv).put(encrypted).array()
            } finally {
                plain.fill(0)
            }
        } finally {
            target.fill(0)
        }
    }

    private fun existingKey(): SecretKey? = KeyStore.getInstance(STORE).run {
        load(null)
        val key = getKey(KEY, null) ?: return null
        key as? SecretKey ?: throw IOException("Invalid restore journal key")
    }

    private fun createKey(): SecretKey = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, STORE).apply {
        init(KeyGenParameterSpec.Builder(KEY, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true).build())
    }.generateKey()
}
