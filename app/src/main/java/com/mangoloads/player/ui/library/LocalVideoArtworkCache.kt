package com.mangoloads.player.ui.library

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Creates small, private thumbnails from the already-authorized local video source. */
internal object LocalVideoArtworkCache {
    private val decodeGate = Mutex()

    suspend fun getOrCreate(
        context: Context,
        source: Uri,
        treeIdentity: String,
        documentId: String,
        sizeBytes: Long?,
        modifiedAtEpochMs: Long?,
    ): Uri? = withContext(Dispatchers.IO) {
        currentCoroutineContext().ensureActive()
        val directory = File(context.applicationContext.cacheDir, CACHE_DIRECTORY)
        if (directory.isDirectory) {
            val expectedParentFast = runCatching { directory.canonicalFile }.getOrNull()
            val cacheRootFast = runCatching { context.applicationContext.cacheDir.canonicalFile }.getOrNull()
            if (expectedParentFast != null && cacheRootFast != null &&
                expectedParentFast.parentFile == cacheRootFast && expectedParentFast.name == CACHE_DIRECTORY) {
                val fastKey = cacheKey(treeIdentity, documentId, sizeBytes, modifiedAtEpochMs)
                val fastTarget = File(directory, "${treeCachePrefix(treeIdentity)}-$fastKey.jpg")
                if (isCacheMember(fastTarget, expectedParentFast) && fastTarget.isFile && fastTarget.length() > 0L) {
                    fastTarget.setLastModified(System.currentTimeMillis())
                    return@withContext Uri.fromFile(fastTarget)
                }
            }
        }
        decodeGate.withLock {
            currentCoroutineContext().ensureActive()
            if (!directory.exists() && !directory.mkdirs()) return@withLock null
            val expectedParent = runCatching { directory.canonicalFile }.getOrNull() ?: return@withLock null
            val cacheRoot = runCatching { context.applicationContext.cacheDir.canonicalFile }.getOrNull()
                ?: return@withLock null
            if (expectedParent.parentFile != cacheRoot || expectedParent.name != CACHE_DIRECTORY) return@withLock null
            val key = cacheKey(treeIdentity, documentId, sizeBytes, modifiedAtEpochMs)
            val target = File(directory, "${treeCachePrefix(treeIdentity)}-$key.jpg")
            if (!isCacheMember(target, expectedParent)) return@withLock null
            if (target.isFile && target.length() > 0L) {
                target.setLastModified(System.currentTimeMillis())
                return@withLock Uri.fromFile(target)
            }

            val bitmap = try {
                decodeFrame(context, source)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            } ?: return@withLock null
            val temporary = File(directory, "${target.nameWithoutExtension}.tmp")
            try {
                currentCoroutineContext().ensureActive()
                if (temporary.exists()) temporary.delete()
                val wroteImage = FileOutputStream(temporary).use { output ->
                    val compressed = bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
                    output.flush()
                    compressed
                }
                if (!wroteImage || temporary.length() <= 0L || !isCacheTemporary(temporary, expectedParent)) {
                    temporary.delete()
                    return@withLock null
                }
                if (!temporary.renameTo(target)) {
                    val backup = File(directory, "${target.name}.bak")
                    if (backup.exists()) backup.delete()
                    val backedUp = !target.exists() || target.renameTo(backup)
                    val replaced = backedUp && temporary.renameTo(target)
                    if (!replaced) {
                        if (backedUp && backup.exists()) backup.renameTo(target)
                        temporary.delete()
                        return@withLock null
                    }
                    backup.delete()
                }
                target.setLastModified(System.currentTimeMillis())
                trimCache(directory, expectedParent, protectedFile = target)
                Uri.fromFile(target)
            } catch (cancelled: CancellationException) {
                temporary.delete()
                throw cancelled
            } catch (_: Exception) {
                temporary.delete()
                null
            } finally {
                bitmap.recycle()
            }
        }
    }

    suspend fun usageForTree(context: Context, treeIdentity: String): GeneratedCacheUsage =
        withContext(Dispatchers.IO) {
            decodeGate.withLock {
                val directory = cacheDirectory(context) ?: return@withLock GeneratedCacheUsage()
                usageForTree(directory, treeIdentity)
            }
        }

    /** Forget only Player-generated thumbnails associated with one previously selected SAF tree. */
    suspend fun clearForTree(context: Context, treeIdentity: String) = withContext(Dispatchers.IO) {
        decodeGate.withLock {
            val directory = cacheDirectory(context) ?: return@withLock
            clearCacheEntriesForTree(directory, treeIdentity)
        }
    }

    private fun cacheDirectory(context: Context): File? = runCatching {
        val root = context.applicationContext.cacheDir.canonicalFile
        val directory = File(root, CACHE_DIRECTORY)
        directory.takeIf { it.isDirectory && it.canonicalFile == it }
    }.getOrNull()

    internal fun usageForTree(directory: File, treeIdentity: String): GeneratedCacheUsage {
        val entries = scopedCacheEntries(directory, treeIdentity).filter { CACHE_FILE_NAME.matches(it.name) }
        return GeneratedCacheUsage(entries.size, entries.sumOf(File::length))
    }

    internal fun clearCacheEntriesForTree(directory: File, treeIdentity: String) {
        scopedCacheEntries(directory, treeIdentity).forEach { it.delete() }
    }

    private fun scopedCacheEntries(directory: File, treeIdentity: String): List<File> {
        val parent = runCatching { directory.canonicalFile }.getOrNull() ?: return emptyList()
        val prefix = treeCachePrefix(treeIdentity) + "-"
        return parent.listFiles()?.filter { file ->
            file.name.startsWith(prefix) &&
                (CACHE_FILE_NAME.matches(file.name) || CACHE_TEMP_NAME.matches(file.name)) &&
                runCatching { file.isFile && file.canonicalFile == file }.getOrDefault(false)
        }.orEmpty()
    }

    private fun decodeFrame(context: Context, source: Uri): Bitmap? {
        val retriever = MediaMetadataRetriever()
        try {
            context.applicationContext.contentResolver.openAssetFileDescriptor(source, "r")?.use { descriptor ->
                // Honor SAF providers that expose a byte range instead of a whole-file descriptor.
                val length = descriptor.length.takeIf { it >= 0L }
                    ?: descriptor.parcelFileDescriptor.statSize.takeIf { it >= descriptor.startOffset }
                        ?.minus(descriptor.startOffset)
                if (descriptor.startOffset == 0L && length == null) {
                    retriever.setDataSource(descriptor.fileDescriptor)
                } else {
                    val boundedLength = length?.takeIf { it > 0L } ?: return null
                    retriever.setDataSource(descriptor.fileDescriptor, descriptor.startOffset, boundedLength)
                }
            } ?: return null
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()?.takeIf { it > 0L }
            val frameTimeUs = LocalVideoArtworkPolicy.frameTimeUs(durationMs)
            return retriever.getScaledFrameAtTime(
                frameTimeUs,
                MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                MAX_FRAME_WIDTH_PX,
                MAX_FRAME_HEIGHT_PX,
            )
        } finally {
            retriever.release()
        }
    }

    private fun isCacheMember(file: File, expectedParent: File): Boolean =
        runCatching { file.canonicalFile.parentFile == expectedParent && CACHE_FILE_NAME.matches(file.name) }
            .getOrDefault(false)

    private fun isCacheTemporary(file: File, expectedParent: File): Boolean =
        runCatching { file.canonicalFile.parentFile == expectedParent && CACHE_TEMP_NAME.matches(file.name) }
            .getOrDefault(false)

    /** Removes only this cache's hash-named JPEG entries, oldest-first, with a hard size/count cap. */
    internal fun trimCache(
        directory: File,
        expectedParent: File,
        maxBytes: Long = MAX_CACHE_BYTES,
        maxEntries: Int = MAX_CACHE_ENTRIES,
        protectedFile: File? = null,
    ) {
        val members = directory.listFiles()?.filter { file ->
            runCatching {
                file.isFile && file.canonicalFile.parentFile == expectedParent && CACHE_FILE_NAME.matches(file.name)
            }.getOrDefault(false)
        }?.sortedBy(File::lastModified)?.toMutableList() ?: return
        var totalBytes = members.sumOf { it.length() }
        while ((totalBytes > maxBytes || members.size > maxEntries) && members.isNotEmpty()) {
            val victim = members.firstOrNull { it != protectedFile } ?: break
            val size = victim.length()
            if (victim.delete()) {
                totalBytes = (totalBytes - size).coerceAtLeast(0L)
                members.remove(victim)
            } else {
                members.remove(victim)
            }
        }
        directory.listFiles()?.filter { CACHE_TEMP_NAME.matches(it.name) || it.name.endsWith(".bak") }?.forEach { temporary ->
            runCatching {
                if (temporary.canonicalFile.parentFile == expectedParent && temporary.isFile) temporary.delete()
            }
        }
    }

    internal fun cacheKey(
        treeIdentity: String,
        documentId: String,
        sizeBytes: Long?,
        modifiedAtEpochMs: Long?,
    ): String {
        val identity = buildString {
            append(treeIdentity).append('\u0000').append(documentId)
            append('\u0000').append(sizeBytes?.takeIf { it >= 0L } ?: -1L)
            append('\u0000').append(modifiedAtEpochMs?.takeIf { it >= 0L } ?: -1L)
        }
        return MessageDigest.getInstance("SHA-256").digest(identity.toByteArray(Charsets.UTF_8))
            .joinToString("") { byte -> "%02x".format(byte) }
    }

    internal fun treeCachePrefix(treeIdentity: String): String = MessageDigest.getInstance("SHA-256")
        .digest(treeIdentity.toByteArray(Charsets.UTF_8))
        .joinToString("") { byte -> "%02x".format(byte) }

    private const val CACHE_DIRECTORY = "brr-local-video-art"
    private const val MAX_FRAME_WIDTH_PX = 480
    private const val MAX_FRAME_HEIGHT_PX = 720
    private const val JPEG_QUALITY = 82
    private const val MAX_CACHE_BYTES = 48L * 1024L * 1024L
    private const val MAX_CACHE_ENTRIES = 512
    private val CACHE_FILE_NAME = Regex("[a-f0-9]{64}-[a-f0-9]{64}\\.jpg")
    private val CACHE_TEMP_NAME = Regex("[a-f0-9]{64}-[a-f0-9]{64}\\.tmp")
}

/** Deterministic cache identity/timestamp policy kept pure for JVM regression coverage. */
internal object LocalVideoArtworkPolicy {
    fun frameTimeUs(durationMs: Long?): Long {
        val duration = durationMs?.takeIf { it > 0L } ?: return 0L
        val safeDurationMs = duration.coerceAtMost(MAX_DURATION_FOR_THUMBNAIL_MS)
        return safeDurationMs * 1_000L * SAMPLE_POSITION_PERCENT / 100L
    }

    private const val MAX_DURATION_FOR_THUMBNAIL_MS = 24L * 60L * 60L * 1_000L
    private const val SAMPLE_POSITION_PERCENT = 18L
}
