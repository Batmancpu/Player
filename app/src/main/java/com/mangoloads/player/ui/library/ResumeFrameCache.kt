package com.mangoloads.player.ui.library

import android.content.Context
import android.net.Uri
import android.os.PowerManager
import com.mangoloads.player.ui.glass.systemThermalBudget
import android.provider.DocumentsContract
import java.io.IOException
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

/** Resolve only an exact selected-tree revision; provider failure is an artwork fallback. */
internal object ResumeShelfFrames {
    private val extraction = Mutex()

    suspend fun load(
        context: Context, tree: String, documentId: String, positionMs: Long,
        allowFreshDecode: Boolean = true,
    ): ObservedResumeFrame? = withContext(Dispatchers.IO) {
        if (positionMs <= 0L || documentId.isBlank()) return@withContext null
        val app = context.applicationContext
        val treeUri = Uri.parse(tree)
        val power = app.getSystemService(PowerManager::class.java)
        fun freshAllowed() = allowFreshDecode && power?.isPowerSaveMode != true && !power.systemThermalBudget().deferOptionalWork
        val edition = VerifiedLocalVideoRevision.read(app, treeUri, documentId) ?: return@withContext null
        ResumeFrameCache.load(app, edition, positionMs)?.let { return@withContext it }
        if (!freshAllowed()) return@withContext null
        extraction.withLock {
            if (VerifiedLocalVideoRevision.read(app, treeUri, documentId) != edition) return@withLock null
            ResumeFrameCache.load(app, edition, positionMs)?.let { return@withLock it }
            if (!freshAllowed()) return@withLock null
            val frame = LocalResumeFrameExtractor.capture(app, treeUri, documentId, positionMs)
                ?: return@withLock null
            if (VerifiedLocalVideoRevision.read(app, treeUri, documentId) != edition || !freshAllowed()) return@withLock null
            ResumeFrameCache.store(app, edition, positionMs, frame)
            frame
        }
    }

    suspend fun usageForTree(context: Context, tree: String): GeneratedCacheUsage =
        ResumeFrameCache.usageForTree(context, tree)

    suspend fun clearTree(context: Context, tree: String) = extraction.withLock {
        ResumeFrameCache.clearForTree(context, tree)
    }
}

/** A current complete positive-size, positive-mtime SAF row under the persisted local grant. */
internal object VerifiedLocalVideoRevision {
    private val revisionProjection = arrayOf(
        DocumentsContract.Document.COLUMN_DOCUMENT_ID,
        DocumentsContract.Document.COLUMN_SIZE,
        DocumentsContract.Document.COLUMN_LAST_MODIFIED,
    )

    suspend fun read(context: Context, tree: Uri, documentId: String): ResumeFrameEdition? =
        withContext(Dispatchers.IO) {
            try {
                val source = LocalResumeFrameExtractor.grantedSource(context, tree, documentId) ?: return@withContext null
                context.contentResolver.readSafCursor(source, revisionProjection) { cursor, checkActive ->
                    requireCompleteArtworkListing(cursor)
                    checkActive()
                    val edition = if (cursor.moveToFirst()) {
                        val id = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                        val size = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_SIZE)
                        val modified = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
                        if (cursor.getString(id) != documentId || cursor.isNull(size) || cursor.isNull(modified)) null
                        else cursor.getLong(size).takeIf { it > 0L }?.let { bytes ->
                            cursor.getLong(modified).takeIf { it > 0L }?.let { time ->
                                ResumeFrameEdition(tree.toString(), documentId, bytes, time)
                            }
                        }
                    } else null
                    if (edition != null && cursor.moveToNext()) return@readSafCursor null
                    requireCompleteArtworkListing(cursor)
                    edition
                }
            } catch (_: IOException) {
                null
            } catch (_: SecurityException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: IllegalStateException) {
                null
            }
        }
}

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

    suspend fun usageForTree(context: Context, tree: String): GeneratedCacheUsage =
        withContext(Dispatchers.IO) {
            gate.withLock {
                val directory = directory(context, create = false) ?: return@withLock GeneratedCacheUsage()
                val entries = scopedEntries(directory, tree).filter { owned.matches(it.name) }
                GeneratedCacheUsage(entries.size, entries.sumOf(File::length))
            }
        }

    suspend fun clearForTree(context: Context, tree: String) = withContext(Dispatchers.IO) {
        gate.withLock {
            val directory = directory(context, create = false) ?: return@withLock
            scopedEntries(directory, tree).forEach { it.delete() }
        }
    }

    private fun scopedEntries(directory: File, tree: String): List<File> {
        val prefix = LocalVideoArtworkCache.treeCachePrefix(tree) + "-"
        return directory.listFiles()?.filter { candidate ->
            val name = candidate.name.removeSuffix(".new").removeSuffix(".bak")
            name.startsWith(prefix) && owned.matches(name) && candidate.isFile &&
                !Files.isSymbolicLink(candidate.toPath())
        }.orEmpty()
    }

    private fun directory(context: Context, create: Boolean): File? = runCatching {
        val root = context.applicationContext.cacheDir.canonicalFile
        val dir = File(root, DIRECTORY)
        if (create && !dir.exists() && !dir.mkdir()) return null
        dir.takeIf { it.isDirectory && it.canonicalFile == it && !Files.isSymbolicLink(it.toPath()) }
    }.getOrNull()

    private fun entry(context: Context, edition: ResumeFrameEdition, create: Boolean): File? {
        if (edition.tree.isBlank() || edition.documentId.isBlank() ||
            edition.sizeBytes <= 0L || edition.modifiedAtMs <= 0L
        ) return null
        val directory = directory(context, create) ?: return null
        return runCatching {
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
