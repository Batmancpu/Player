package com.mangoloads.player.ui.library

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.os.PowerManager
import com.mangoloads.player.ui.glass.systemThermalBudget
import android.provider.DocumentsContract
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.datasource.ContentDataSource
import androidx.media3.datasource.DataSource
import androidx.media3.effect.Presentation
import androidx.media3.exoplayer.SeekParameters
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.inspector.MetadataRetriever
import androidx.media3.inspector.frame.FrameExtractor
import com.mangoloads.player.ui.player.LetterboxEvidence
import com.mangoloads.player.ui.player.LetterboxInsets
import com.mangoloads.player.ui.player.LetterboxSample
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeoutException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex

internal data class ObservedResumeFrame(val presentationTimeMs: Long, val jpeg: ByteArray)

internal data class ObservedLetterbox(val revision: ResumeFrameEdition, val insets: LetterboxInsets)

/** A bounded, non-identifying explanation; never contains a URI or raw exception. */
internal enum class ResumeFrameRejection {
    INVALID_OR_BUSY, PROBE_READ, PROTECTED, TRACK_LAYOUT, UNSUPPORTED_VIDEO_CODEC,
    HDR_TRANSFER, UNCONFIRMED_SDR, METADATA_TIMEOUT, METADATA_RESULT, DIMENSIONS,
    DECODER_SETUP, DECODER_RESULT, DECODER_TIMEOUT, TIMESTAMP, OUTPUT_SIZE, ENCODE,
}

internal object ResumeFramePolicy {
    fun safeShape(width: Int, height: Int): Boolean =
        width in 1..1920 && height in 1..1920 && width.toLong() * height <= 1920L * 1080L &&
            maxOf(width, height) <= 3 * minOf(width, height)

    fun acceptsObservedTime(requestedMs: Long, observedMs: Long): Boolean {
        if (requestedMs <= 0L || observedMs < 0L) return false
        return maxOf(requestedMs, observedMs) - minOf(requestedMs, observedMs) <= 2_500L
    }
}

/** Single-shot fallback. Never read from the live player's surface or request a playback seek. */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
internal object LocalResumeFrameExtractor {
    private val gate = Mutex()
    private val letterboxEvidence = LetterboxRevisionCache()
    private const val HEIGHT = 224

    suspend fun capture(context: Context, tree: Uri, documentId: String, positionMs: Long): ObservedResumeFrame? {
        if (positionMs <= 0L || documentId.isBlank()) return null
        val app = context.applicationContext
        val source = withContext(Dispatchers.IO) {
            try {
                grantedSource(app, tree, documentId)
            } catch (_: IllegalArgumentException) {
                null
            } catch (_: SecurityException) {
                null
            }
        } ?: return null
        return decodeGrantedContent(app, source, positionMs)
    }

    /** Decoder boundary for a content URI already authorized by the caller and Android. */
    internal suspend fun decodeGrantedContent(
        context: Context, source: Uri, positionMs: Long, onRejected: (ResumeFrameRejection) -> Unit = {},
    ): ObservedResumeFrame? {
        fun reject(reason: ResumeFrameRejection): ObservedResumeFrame? {
            onRejected(reason)
            return null
        }
        if (positionMs <= 0L || source.scheme != "content" || !gate.tryLock()) {
            return reject(ResumeFrameRejection.INVALID_OR_BUSY)
        }
        try {
            val app = context.applicationContext
            return runInterruptible(Dispatchers.IO) {
                val input = DataSource.Factory { ContentDataSource(app) }
                val factory = DefaultMediaSourceFactory(app).setDataSourceFactory(input)
                val item = MediaItem.fromUri(source)
                val invalid = try {
                    probeRejection(app, source, item, factory)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: TimeoutException) {
                    ResumeFrameRejection.METADATA_TIMEOUT
                } catch (_: ExecutionException) {
                    ResumeFrameRejection.METADATA_RESULT
                } catch (_: IOException) {
                    ResumeFrameRejection.PROBE_READ
                } catch (_: RuntimeException) {
                    ResumeFrameRejection.PROBE_READ
                }
                if (invalid != null) return@runInterruptible reject(invalid)
                FrameExtractor.Builder(app, item)
                    .setMediaSourceFactory(factory)
                    .setSeekParameters(SeekParameters.CLOSEST_SYNC)
                    .setMediaCodecSelector(MediaCodecSelector.DEFAULT)
                    .setEffects(listOf(Presentation.createForHeight(HEIGHT)))
                    .build().use { extractor ->
                        val future = extractor.getFrame(positionMs)
                        try {
                            encode(future.get(3500L, TimeUnit.MILLISECONDS), positionMs, onRejected)
                        } catch (_: TimeoutException) {
                            reject(ResumeFrameRejection.DECODER_TIMEOUT)
                        } catch (_: ExecutionException) {
                            reject(ResumeFrameRejection.DECODER_RESULT)
                        } finally {
                            if (!future.isDone) future.cancel(true)
                        }
                    }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            return reject(ResumeFrameRejection.DECODER_SETUP)
        } finally {
            gate.unlock()
        }
    }

    /**
     * Offline evidence only: one exclusive SDR inspection with no effect on the live player.
     * Schedule only while idle. Callers must still recheck the returned revision before reuse.
     */
    suspend fun inspectLetterbox(
        context: Context, tree: Uri, documentId: String, runtimeMs: Long,
    ): ObservedLetterbox? {
        if (runtimeMs !in 10_000L..21_600_000L || documentId.isBlank()) return null
        val app = context.applicationContext
        val power = app.getSystemService(PowerManager::class.java)
        fun permitted() = power?.isPowerSaveMode != true && !power.systemThermalBudget().deferOptionalWork
        if (!permitted()) return null
        val revision = VerifiedLocalVideoRevision.read(app, tree, documentId) ?: return null
        if (!gate.tryLock()) return null
        try {
            letterboxEvidence.get(revision, runtimeMs)?.let { cached ->
                if (!permitted() || VerifiedLocalVideoRevision.read(app, tree, documentId) != revision) return null
                return ObservedLetterbox(revision, cached)
            }
            val insets = runInterruptible(Dispatchers.IO) {
                if (!permitted()) return@runInterruptible null
                val source = grantedSource(app, tree, documentId) ?: return@runInterruptible null
                val item = MediaItem.fromUri(source)
                val factory = DefaultMediaSourceFactory(app).setDataSourceFactory { ContentDataSource(app) }
                if (probeRejection(app, source, item, factory) != null) return@runInterruptible null
                val width = 96
                val height = 54
                val samples = ArrayList<LetterboxSample>(5)
                FrameExtractor.Builder(app, item)
                    .setMediaSourceFactory(factory)
                    .setSeekParameters(SeekParameters.CLOSEST_SYNC)
                    .setMediaCodecSelector(MediaCodecSelector.DEFAULT)
                    .setEffects(listOf(Presentation.createForHeight(108)))
                    .build().use { extractor ->
                        for (percent in intArrayOf(9, 27, 49, 72, 91)) {
                            if (!permitted()) return@runInterruptible null
                            val requested = runtimeMs * percent / 100
                            val pending = extractor.getFrame(requested)
                            try {
                                val frame = pending.get(1_800L, TimeUnit.MILLISECONDS)
                                val bitmap = frame.bitmap
                                try {
                                    if (!ResumeFramePolicy.acceptsObservedTime(requested, frame.presentationTimeMs) ||
                                        bitmap.width !in 2..324 || bitmap.height !in 2..108)
                                        return@runInterruptible null
                                    samples += LetterboxSample(frame.presentationTimeMs, sampleLuma(bitmap, width, height))
                                } finally {
                                    bitmap.recycle()
                                }
                            } finally {
                                if (!pending.isDone) pending.cancel(true)
                            }
                        }
                    }
                LetterboxEvidence.detect(width, height, runtimeMs, samples)
            } ?: return null
            if (!permitted() || VerifiedLocalVideoRevision.read(app, tree, documentId) != revision) return null
            letterboxEvidence.put(revision, runtimeMs, insets)
            return ObservedLetterbox(revision, insets)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            return null
        } finally {
            gate.unlock()
        }
    }

    /** Max bounded occupancy per normalized cell keeps bright captions and saturated ink. */
    private fun sampleLuma(bitmap: Bitmap, width: Int, height: Int): ByteArray {
        val source = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(source, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        return ByteArray(width * height) { i ->
            val col = i % width
            val row = i / width
            val x0 = col * bitmap.width / width
            val y0 = row * bitmap.height / height
            val x1 = maxOf(x0 + 1, (col + 1) * bitmap.width / width)
            val y1 = maxOf(y0 + 1, (row + 1) * bitmap.height / height)
            var peak = 0
            for (y in y0 until y1) for (x in x0 until x1) {
                val color = source[y * bitmap.width + x]
                val red = color shr 16 and 255
                val green = color shr 8 and 255
                val blue = color and 255
                val luma = (54 * red + 183 * green + 19 * blue) / 256
                peak = maxOf(peak, luma, maxOf(red, green, blue) / 2)
            }
            peak.toByte()
        }
    }

    internal fun grantedSource(app: Context, tree: Uri, documentId: String): Uri? {
        if (tree.scheme != "content" || tree.authority != "com.android.externalstorage.documents" ||
            !DocumentsContract.isTreeUri(tree)
        ) return null
        val resolver = app.contentResolver
        if (resolver.persistedUriPermissions.none { it.isReadPermission && it.uri == tree }) return null
        val root = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        val source = DocumentsContract.buildDocumentUriUsingTree(tree, documentId)
        return source.takeIf { DocumentsContract.isChildDocument(resolver, root, it) }
    }

    private fun probeRejection(
        app: Context, source: Uri, item: MediaItem, factory: DefaultMediaSourceFactory,
    ): ResumeFrameRejection? {
        val extractor = MediaExtractor()
        try {
            // Do not let the platform overload fall back to resolving a URI
            // after provider failure. Open this exact local FD in read mode.
            val descriptor = app.contentResolver.openAssetFileDescriptor(source, "r")
                ?: return ResumeFrameRejection.PROBE_READ
            descriptor.use {
                val length = it.length.takeIf { length -> length > 0L }
                    ?: it.parcelFileDescriptor.statSize.takeIf { size -> size > it.startOffset }?.minus(it.startOffset)
                if (length != null) extractor.setDataSource(it.fileDescriptor, it.startOffset, length)
                else if (it.startOffset == 0L) extractor.setDataSource(it.fileDescriptor)
                else return ResumeFrameRejection.PROBE_READ
            }
            if (extractor.drmInitData != null || !extractor.psshInfo.isNullOrEmpty()) return ResumeFrameRejection.PROTECTED
            val video = (0 until extractor.trackCount).map { extractor.getTrackFormat(it) }
                .filter { it.getString(MediaFormat.KEY_MIME)?.startsWith("video/") == true }.singleOrNull()
                ?: return ResumeFrameRejection.TRACK_LAYOUT
            if (video.getString(MediaFormat.KEY_MIME) != MediaFormat.MIMETYPE_VIDEO_AVC) {
                return ResumeFrameRejection.UNSUPPORTED_VIDEO_CODEC
            }
            if (!ResumeFramePolicy.safeShape(video.getInteger(MediaFormat.KEY_WIDTH, 0), video.getInteger(MediaFormat.KEY_HEIGHT, 0))) {
                return ResumeFrameRejection.DIMENSIONS
            }
            when (video.getInteger(MediaFormat.KEY_COLOR_TRANSFER, 0)) {
                MediaFormat.COLOR_TRANSFER_SDR_VIDEO -> return null
                MediaFormat.COLOR_TRANSFER_HLG, MediaFormat.COLOR_TRANSFER_ST2084 -> return ResumeFrameRejection.HDR_TRANSFER
            }
        } finally {
            extractor.release()
        }
        // The platform extractor may omit the transfer for valid tagged files.
        // Use the same Media3 source configuration as the frame decoder to
        // positively confirm SDR; absent metadata is never treated as SDR.
        return MetadataRetriever.Builder(app, item).setMediaSourceFactory(factory).build().use { retriever ->
            val future = retriever.retrieveTrackGroups()
            try {
                val groups = future.get(2000L, TimeUnit.MILLISECONDS)
                val tracks = (0 until groups.length).flatMap { index ->
                    val group = groups[index]
                    (0 until group.length).map { group.getFormat(it) }
                }.filter { it.sampleMimeType?.startsWith("video/") == true }
                val video = tracks.singleOrNull() ?: return@use ResumeFrameRejection.TRACK_LAYOUT
                when {
                    video.drmInitData != null -> ResumeFrameRejection.PROTECTED
                    video.sampleMimeType != MediaFormat.MIMETYPE_VIDEO_AVC -> ResumeFrameRejection.UNSUPPORTED_VIDEO_CODEC
                    !ResumeFramePolicy.safeShape(video.width, video.height) -> ResumeFrameRejection.DIMENSIONS
                    video.colorInfo?.colorTransfer != C.COLOR_TRANSFER_SDR -> ResumeFrameRejection.UNCONFIRMED_SDR
                    else -> null
                }
            } finally {
                if (!future.isDone) future.cancel(true)
            }
        }
    }

    private fun encode(
        frame: FrameExtractor.Frame, requestedMs: Long, onRejected: (ResumeFrameRejection) -> Unit,
    ): ObservedResumeFrame? {
        val bitmap = frame.bitmap
        try {
            if (!ResumeFramePolicy.acceptsObservedTime(requestedMs, frame.presentationTimeMs)) {
                onRejected(ResumeFrameRejection.TIMESTAMP)
                return null
            }
            if (bitmap.height > HEIGHT || bitmap.width > 3 * HEIGHT) {
                onRejected(ResumeFrameRejection.OUTPUT_SIZE)
                return null
            }
            val output = ByteArrayOutputStream()
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 83, output) || output.size() !in 1..256 * 1024) {
                onRejected(ResumeFrameRejection.ENCODE)
                return null
            }
            return ObservedResumeFrame(frame.presentationTimeMs, output.toByteArray())
        } finally {
            bitmap.recycle()
        }
    }
}
