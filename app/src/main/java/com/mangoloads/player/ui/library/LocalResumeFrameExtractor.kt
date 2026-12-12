package com.mangoloads.player.ui.library

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.provider.DocumentsContract
import androidx.media3.common.MediaItem
import androidx.media3.datasource.ContentDataSource
import androidx.media3.datasource.DataSource
import androidx.media3.effect.Presentation
import androidx.media3.exoplayer.SeekParameters
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.inspector.frame.FrameExtractor
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex

internal data class ObservedResumeFrame(val presentationTimeMs: Long, val jpeg: ByteArray)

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
    internal suspend fun decodeGrantedContent(context: Context, source: Uri, positionMs: Long): ObservedResumeFrame? {
        if (positionMs <= 0L || source.scheme != "content" || !gate.tryLock()) return null
        try {
            val app = context.applicationContext
            return runInterruptible(Dispatchers.IO) {
                if (!eligible(app, source)) return@runInterruptible null
                val input = DataSource.Factory { ContentDataSource(app) }
                val factory = DefaultMediaSourceFactory(app).setDataSourceFactory(input)
                FrameExtractor.Builder(app, MediaItem.fromUri(source))
                    .setMediaSourceFactory(factory)
                    .setSeekParameters(SeekParameters.CLOSEST_SYNC)
                    .setMediaCodecSelector(MediaCodecSelector.DEFAULT)
                    .setEffects(listOf(Presentation.createForHeight(HEIGHT)))
                    .build().use { extractor ->
                        val future = extractor.getFrame(positionMs)
                        try {
                            encode(future.get(3500L, TimeUnit.MILLISECONDS), positionMs)
                        } finally {
                            if (!future.isDone) future.cancel(true)
                        }
                    }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            return null // Retain existing artwork on unsupported or inaccessible sources.
        } finally {
            gate.unlock()
        }
    }

    private fun grantedSource(app: Context, tree: Uri, documentId: String): Uri? {
        if (tree.scheme != "content" || tree.authority != "com.android.externalstorage.documents" ||
            !DocumentsContract.isTreeUri(tree)
        ) return null
        val resolver = app.contentResolver
        if (resolver.persistedUriPermissions.none { it.isReadPermission && it.uri == tree }) return null
        val root = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        val source = DocumentsContract.buildDocumentUriUsingTree(tree, documentId)
        return source.takeIf { DocumentsContract.isChildDocument(resolver, root, it) }
    }

    private fun eligible(app: Context, source: Uri): Boolean {
        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(app, source, emptyMap())
            if (extractor.drmInitData != null || !extractor.psshInfo.isNullOrEmpty()) return false
            val video = (0 until extractor.trackCount).map { extractor.getTrackFormat(it) }
                .filter { it.getString(MediaFormat.KEY_MIME)?.startsWith("video/") == true }.singleOrNull() ?: return false
            return video.getString(MediaFormat.KEY_MIME) == MediaFormat.MIMETYPE_VIDEO_AVC &&
                video.getInteger(MediaFormat.KEY_COLOR_TRANSFER, 0) == MediaFormat.COLOR_TRANSFER_SDR_VIDEO &&
                ResumeFramePolicy.safeShape(video.getInteger(MediaFormat.KEY_WIDTH, 0), video.getInteger(MediaFormat.KEY_HEIGHT, 0))
        } finally {
            extractor.release()
        }
    }

    private fun encode(frame: FrameExtractor.Frame, requestedMs: Long): ObservedResumeFrame? {
        val bitmap = frame.bitmap
        try {
            if (!ResumeFramePolicy.acceptsObservedTime(requestedMs, frame.presentationTimeMs) ||
                bitmap.height > HEIGHT || bitmap.width > 3 * HEIGHT
            ) return null
            val output = ByteArrayOutputStream()
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 83, output) || output.size() !in 1..256 * 1024) return null
            return ObservedResumeFrame(frame.presentationTimeMs, output.toByteArray())
        } finally {
            bitmap.recycle()
        }
    }
}
