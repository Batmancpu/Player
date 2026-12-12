package com.mangoloads.player.ui.library

import android.content.Context
import android.util.AtomicFile
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal data class ResumeFrameEdition(
    val tree: String, val documentId: String, val sizeBytes: Long, val modifiedAtMs: Long,
)

internal object ResumeFrameCache {
    private val gate = Mutex()
    private const val DIRECTORY = "brr-resume-frames"
    private const val MAX_JPEG_BYTES = 256 * 1024
    private const val HEADER_SIZE = 24L
    private const val MAX_ENTRIES = 64
    private const val VERSION_MARK = 0x42525231
    private val owned = Regex("[a-f0-9]{64}-[a-f0-9]{64}\\.frame")

    suspend fun load(context: Context, edition: ResumeFrameEdition, requestedMs: Long): ObservedResumeFrame? =
        withContext(Dispatchers.IO) {
            gate.withLock {
                val file = entry(context, edition, create = false) ?: return@withLock null
                if (!file.isFile || file.length() !in (HEADER_SIZE + 1)..(HEADER_SIZE + MAX_JPEG_BYTES)) return@withLock null
                try {
                    DataInputStream(file.inputStream().buffered()).use { input ->
                        if (input.readInt() != VERSION_MARK || input.readLong() != requestedMs) return@withLock null
                        val actual = input.readLong()
                        val size = input.readInt()
                        if (!ResumeFramePolicy.acceptsObservedTime(requestedMs, actual) ||
                            size !in 1..MAX_JPEG_BYTES || file.length() != HEADER_SIZE + size
                        ) return@withLock null
                        val jpeg = ByteArray(size).also(input::readFully)
                        file.setLastModified(System.currentTimeMillis())
                        ObservedResumeFrame(actual, jpeg)
                    }
                } catch (_: java.io.IOException) {
                    null
                }
            }
        }

    suspend fun store(context: Context, edition: ResumeFrameEdition, requestedMs: Long, frame: ObservedResumeFrame): Boolean =
        withContext(Dispatchers.IO) {
            gate.withLock {
                if (!ResumeFramePolicy.acceptsObservedTime(requestedMs, frame.presentationTimeMs) ||
                    frame.jpeg.size !in 1..MAX_JPEG_BYTES
                ) return@withLock false
                val file = entry(context, edition, create = true) ?: return@withLock false
                val atomic = AtomicFile(file)
                val output = try {
                    atomic.startWrite()
                } catch (_: java.io.IOException) {
                    return@withLock false
                }
                try {
                    val bytes = DataOutputStream(output)
                    bytes.writeInt(VERSION_MARK)
                    bytes.writeLong(requestedMs)
                    bytes.writeLong(frame.presentationTimeMs)
                    bytes.writeInt(frame.jpeg.size)
                    bytes.write(frame.jpeg)
                    bytes.flush()
                    currentCoroutineContext().ensureActive()
                    atomic.finishWrite(output)
                    trim(file.parentFile ?: return@withLock false, file)
                    true
                } catch (cancelled: CancellationException) {
                    atomic.failWrite(output)
                    throw cancelled
                } catch (_: java.io.IOException) {
                    atomic.failWrite(output)
                    false
                }
            }
        }

    private fun entry(context: Context, edition: ResumeFrameEdition, create: Boolean): File? {
        if (edition.tree.isBlank() || edition.documentId.isBlank() ||
            edition.sizeBytes <= 0L || edition.modifiedAtMs <= 0L
        ) return null
        return runCatching {
            val root = context.applicationContext.cacheDir.canonicalFile
            val directory = File(root, DIRECTORY)
            if (create && !directory.exists() && !directory.mkdir()) return null
            if (!directory.isDirectory || directory.canonicalFile != directory || Files.isSymbolicLink(directory.toPath())) return null
            val tree = LocalVideoArtworkCache.treeCachePrefix(edition.tree)
            val key = LocalVideoArtworkCache.cacheKey(edition.tree, edition.documentId, edition.sizeBytes, edition.modifiedAtMs)
            val file = File(directory, "$tree-$key.frame")
            val names = listOf(file, File(directory, "${file.name}.new"), File(directory, "${file.name}.bak"))
            if (names.any { candidate -> Files.isSymbolicLink(candidate.toPath()) }) return null
            file
        }.getOrNull()
    }

    private fun trim(directory: File, keep: File) {
        val entries = directory.listFiles()?.filter {
            it.isFile && owned.matches(it.name) && !Files.isSymbolicLink(it.toPath())
        }.orEmpty().sortedByDescending(File::lastModified)
        entries.filter { it != keep }.drop(MAX_ENTRIES - 1).forEach { file -> AtomicFile(file).delete() }
    }
}
