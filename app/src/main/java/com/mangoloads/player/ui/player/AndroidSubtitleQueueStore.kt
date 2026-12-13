package com.mangoloads.player.ui.player

import android.content.Context
import android.util.AtomicFile
import com.mangoloads.player.io.readSmallDocument
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.nio.file.Files
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** One app-process ledger; the queue is not restored from Android cloud or device backup. */
internal object AndroidSubtitleQueueStore {
    private val lock = Mutex()
    private var store: SubtitleLedgerDisk? = null

    /** Invoke only for pure changes. The caller may start I/O after the exact claim commits. */
    suspend fun <T> transact(
        context: Context,
        nowMs: Long,
        change: (SubtitleDurableLedger) -> Pair<SubtitleDurableLedger, T>,
    ): T = lock.withLock {
        val disk = store ?: SubtitleLedgerDisk(context.applicationContext.noBackupFilesDir).also { store = it }
        disk.transact(nowMs, change)
    }
}

/** A separate instance is allowed for a test-owned directory and simulated cold startup. */
internal class SubtitleLedgerDisk(private val root: File) {
    private val lock = Mutex()
    private var opened = false

    suspend fun <T> transact(
        nowMs: Long,
        change: (SubtitleDurableLedger) -> Pair<SubtitleDurableLedger, T>,
    ): T = withContext(Dispatchers.IO) {
        lock.withLock {
            require(nowMs >= 0L)
            val file = checkedFile()
            val before = read(file)
            val recovered = if (opened) before else before.recoverInterrupted(nowMs)
            val (after, answer) = change(recovered)
            if (after != before) {
                val bytes = SubtitleDurableLedgerCodec.encode(after)
                val stream = file.startWrite()
                try {
                    stream.write(bytes)
                    stream.fd.sync()
                    file.finishWrite(stream)
                } catch (failure: IOException) {
                    file.failWrite(stream)
                    throw failure
                }
                // AtomicFile may report platform rename errors only in its log.
                if (read(file) != after) throw IOException("Subtitle queue commit could not be verified")
            }
            opened = true
            answer
        }
    }

    private fun read(file: AtomicFile): SubtitleDurableLedger {
        val input = try {
            file.openRead()
        } catch (failure: FileNotFoundException) {
            if (file.baseFile.exists() || File(file.baseFile.path + ".bak").exists()) throw failure
            // A first write interrupted before rename committed no queue or playback action.
            val staged = File(file.baseFile.path + ".new")
            if (staged.exists() && !staged.delete()) throw failure
            return SubtitleDurableLedger()
        }
        return input.use { SubtitleDurableLedgerCodec.decode(it.readSmallDocument(SubtitleDurableLedgerCodec.MAX_BYTES)) }
    }

    private fun checkedFile(): AtomicFile {
        val dir = root.canonicalFile
        if (!dir.isDirectory) throw IOException("Subtitle queue directory is unavailable")
        for (name in listOf(FILENAME, "$FILENAME.bak", "$FILENAME.new")) {
            val file = File(dir, name)
            if (Files.isSymbolicLink(file.toPath()) || (file.exists() && !file.isFile)) {
                throw IOException("Invalid private subtitle queue location")
            }
        }
        return AtomicFile(File(dir, FILENAME))
    }

    companion object {
        internal const val FILENAME = "generated-caption-queue-v1"
    }
}
