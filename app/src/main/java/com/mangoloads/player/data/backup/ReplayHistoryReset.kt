package com.mangoloads.player.data.backup

import android.content.Context
import android.util.AtomicFile
import com.mangoloads.player.ui.player.WatchSessionArchive
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.nio.file.Files
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Recoverable reset of recorded viewing history only. Callers use the same app transaction
 * gate as native checkpoints, Replay reads and portable restore. A marker is written only
 * after the person explicitly confirms the in-app history-clear action.
 */
internal object ReplayHistoryReset {
    private const val FILE_NAME = "replay-history-reset-v1.pending"
    private val markerBytes = "BRR-REPLAY-RESET-V1".encodeToByteArray()
    private val generation = AtomicLong(0L)

    internal fun currentGeneration(): Long = generation.get()
    internal fun acceptsGeneration(value: Long): Boolean = value == generation.get()

    suspend fun request(context: Context) {
        val app = context.applicationContext
        PortableBackupRuntime.recovery(app).withSettledStores {
            stageConfirmed(app)
            finishPending(app)
        }
    }

    /** Durable authorization written solely after confirmation; deliberately separate from mutation. */
    internal suspend fun stageConfirmed(context: Context) = withContext(Dispatchers.IO) {
        val marker = journal(context)
        val output = marker.startWrite()
        try {
            output.write(markerBytes)
            output.fd.sync()
            marker.finishWrite(output)
        } catch (failure: IOException) {
            marker.failWrite(output)
            throw failure
        }
        if (!pending(context)) throw IOException("History reset was not committed")
    }

    /** No read or writer can pass a half-finished reset while the app gate is held. */
    internal suspend fun finishPending(context: Context) = withContext(Dispatchers.IO) {
        if (!pending(context)) return@withContext
        generation.incrementAndGet()
        WatchSessionArchive.purgeConfirmedReplayHistory(context)
        ImportedPortableHistoryStore.purgeConfirmedReplayHistory(context)
        journal(context).delete()
        if (markers(context).any { it.exists() }) throw IOException("History reset acknowledgment did not persist")
    }

    /** Backup preview/export stay read-only, including during an interrupted history reset. */
    internal suspend fun requireNoPending(context: Context) = withContext(Dispatchers.IO) {
        if (pending(context)) throw IOException("A confirmed viewing history reset is pending")
    }

    private fun pending(context: Context): Boolean {
        val marker = journal(context)
        val input = try {
            marker.openRead()
        } catch (failure: FileNotFoundException) {
            // An unfinished .new was never acknowledged and cannot authorize deletion.
            if (markers(context).take(2).any { it.exists() }) throw failure
            return false
        }
        return input.use {
            val payload = ByteArray(markerBytes.size)
            java.io.DataInputStream(it).readFully(payload)
            if (!payload.contentEquals(markerBytes) || it.read() != -1) throw IOException("Invalid history reset receipt")
            true
        }
    }

    private fun markers(context: Context): List<File> {
        val root = context.applicationContext.noBackupFilesDir.canonicalFile
        return listOf(FILE_NAME, "$FILE_NAME.bak", "$FILE_NAME.new").map { name ->
            File(root, name).also {
                if (Files.isSymbolicLink(it.toPath()) || (it.exists() && !it.isFile))
                    throw IOException("Invalid history reset storage")
            }
        }
    }

    private fun journal(context: Context): AtomicFile = AtomicFile(markers(context).first())
}
