package com.mangoloads.player.ui.player

import android.content.Context
import android.net.Uri
import android.os.Handler
import androidx.media3.datasource.TransferListener
import android.provider.DocumentsContract
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Tracks
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.ContentDataSource
import androidx.media3.datasource.DataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.upstream.BandwidthMeter
import android.os.Looper
import com.mangoloads.player.ui.library.LocalMediaFileTypes
import com.mangoloads.player.ui.library.LocalSubtitleMatcher
import android.view.accessibility.CaptioningManager
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.DecoderManager
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.FfmpegSubtitleExtractorsFactory
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.FfmpegMediaSourceFactory
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.NextRenderersFactory
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.withFfmpegSubtitles
import io.github.anilbeesetti.nextlib.media3ext.renderer.subtitleDelayMilliseconds
import java.security.MessageDigest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class LocalPlaybackTarget(
    val tree: String,
    val documentId: String,
    val uri: String,
    val label: String,
    val positionMs: Long = 0,
    val playWhenReady: Boolean = true,
    val sidecarSubtitles: List<LocalPlaybackSubtitle> = emptyList(),
    val previousEpisodeDocumentId: String? = null,
    val nextEpisodeDocumentId: String? = null,
    val displayTitle: String = label,
    val sessionId: Long = 0L,
    val preferenceEdition: WatchEditionIdentity? = null,
    val preferenceTitle: PlaybackTitleScope? = null,
    // Immutable ready private cache options, checked before this media item is first constructed.
    val startupGeneratedCaptions: List<LocalPlaybackSubtitle> = emptyList(),
)
internal data class LocalPlaybackSubtitle(
    val documentId: String,
    val parentDocumentId: String,
    val displayName: String,
    val mimeType: String,
    val uri: String,
    val stableTrackId: String? = null,
    val language: String? = null,
)
internal data class LocalPlaybackState(
    val target: LocalPlaybackTarget? = null,
    val loading: Boolean = false,
    val failed: Boolean = false,
)
internal data class PlaybackResumePoint(
    val positionMs: Long,
    val durationMs: Long = 0L,
    val updatedAtEpochMs: Long = 0L,
)

internal object LocalPlaybackAccess {
    suspend fun resolve(
        context: Context,
        tree: String,
        documentId: String,
        label: String,
        parentDocumentId: String = "",
        sidecarCandidates: List<LocalPlaybackSubtitle> = emptyList(),
    ): LocalPlaybackTarget =
        withContext(Dispatchers.IO) {
            val root = Uri.parse(tree)
            require(root.scheme == "content" && root.authority == "com.android.externalstorage.documents" && DocumentsContract.isTreeUri(root))
            require(documentId.isNotBlank() && documentId != DocumentsContract.getTreeDocumentId(root))
            if (context.contentResolver.persistedUriPermissions.none { it.uri == root && it.isReadPermission }) {
                throw SecurityException("Selected folder access is unavailable")
            }
            val parent = DocumentsContract.buildDocumentUriUsingTree(root, DocumentsContract.getTreeDocumentId(root))
            val document = DocumentsContract.buildDocumentUriUsingTree(root, documentId)
            if (!DocumentsContract.isChildDocument(context.contentResolver, parent, document)) {
                throw SecurityException("Document is outside the selected folder")
            }
            val safeSidecars = if (parentDocumentId.isBlank()) emptyList() else try {
                resolveSidecars(context, root, parentDocumentId, documentId, label, sidecarCandidates)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                emptyList()
            }
            LocalPlaybackTarget(
                tree, documentId, document.toString(), label,
                ResumePositions.load(context, tree, documentId),
                sidecarSubtitles = safeSidecars,
            )
        }

    /** Revalidate candidates against a fresh immediate-child listing; stale items never block video playback. */
    private fun resolveSidecars(
        context: Context,
        tree: Uri,
        parentDocumentId: String,
        videoDocumentId: String,
        videoDocumentName: String,
        candidates: List<LocalPlaybackSubtitle>,
    ): List<LocalPlaybackSubtitle> {
        if (candidates.isEmpty() || candidates.size > MAX_SIDECARS) return emptyList()
        val resolver = context.contentResolver
        val rootId = DocumentsContract.getTreeDocumentId(tree)
        val parentUri = DocumentsContract.buildDocumentUriUsingTree(tree, parentDocumentId)
        val rootUri = DocumentsContract.buildDocumentUriUsingTree(tree, rootId)
        if (parentDocumentId != rootId && !DocumentsContract.isChildDocument(resolver, rootUri, parentUri)) return emptyList()
        val expected = candidates
            .filter { it.parentDocumentId == parentDocumentId }
            .mapNotNull { candidate ->
                LocalMediaFileTypes.subtitleMimeType(candidate.displayName)?.let { mime -> candidate.documentId to (candidate to mime) }
            }.toMap()
        if (expected.isEmpty()) return emptyList()
        val found = LinkedHashMap<String, LocalPlaybackSubtitle>()
        var videoIsImmediateChild = false
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, parentDocumentId)
        resolver.query(
            children,
            arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE),
            null, null, null,
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameColumn = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val mimeColumn = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
            if (idColumn < 0 || nameColumn < 0 || mimeColumn < 0) return emptyList()
            var visited = 0
            while (cursor.moveToNext() && visited++ < MAX_PARENT_CHILDREN &&
                (found.size < expected.size || !videoIsImmediateChild)) {
                val id = cursor.getString(idColumn) ?: continue
                if (id == videoDocumentId) videoIsImmediateChild = true
                val (candidate, expectedMime) = expected[id] ?: continue
                val name = cursor.getString(nameColumn) ?: continue
                val actualType = cursor.getString(mimeColumn) ?: continue
                if (actualType == DocumentsContract.Document.MIME_TYPE_DIR ||
                    name != candidate.displayName || LocalMediaFileTypes.subtitleMimeType(name) != expectedMime) continue
                val uri = DocumentsContract.buildDocumentUriUsingTree(tree, id)
                if (!DocumentsContract.isChildDocument(resolver, parentUri, uri)) continue
                found[id] = candidate.copy(mimeType = expectedMime, uri = uri.toString())
            }
            if (visited >= MAX_PARENT_CHILDREN && (found.size < expected.size || !videoIsImmediateChild)) return emptyList()
        } ?: return emptyList()
        if (!videoIsImmediateChild) return emptyList()
        return candidates.mapNotNull { found[it.documentId] }.distinctBy { it.documentId }.take(MAX_SIDECARS)
    }

    private const val MAX_SIDECARS = 8
    private const val MAX_PARENT_CHILDREN = 10_000
}

@androidx.annotation.OptIn(UnstableApi::class)
internal fun createLocalMediaItem(target: LocalPlaybackTarget): MediaItem =
    MediaItem.Builder()
        .setUri(target.uri)
        .setSubtitleConfigurations(target.sidecarSubtitles.map { subtitle ->
            MediaItem.SubtitleConfiguration.Builder(Uri.parse(subtitle.uri))
                .setMimeType(subtitle.mimeType)
                .setLabel(subtitle.displayName)
                .setId(subtitle.stableTrackId)
                .setLanguage(subtitle.language)
                .build()
        })
        .apply {
            legacyContainerMimeType(target.label)?.let { mimeType -> setMimeType(mimeType) }
        }
        .build()

/** Legacy self-contained containers that Media3's default extractor does not consistently parse. */
internal fun legacyContainerMimeType(displayName: String): String? =
    LocalMediaFileTypes.legacyContainerMimeType(displayName)

internal fun usesFfmpegContainerExtractor(mimeType: String?): Boolean =
    mimeType in LocalMediaFileTypes.legacyContainerMimeTypes.values

/** Keeps NextLib's renderer policy attached for the full local-player lifetime. */
@androidx.annotation.OptIn(UnstableApi::class)
internal class LocalPlaybackEngine(
    val player: ExoPlayer,
    internal val decoderManager: DecoderManager,
    private val audioOutputEvidence: LocalAudioOutputEvidence,
) {
    /** The last observed sink initialization for this engine, not a live route or capability claim. */
    fun lastObservedAudioOutput(): LocalAudioOutput? {
        check(Looper.myLooper() == player.applicationLooper)
        return audioOutputEvidence.lastInitialized
    }

    fun release() {
        check(Looper.myLooper() == player.applicationLooper) {
            "Release the local playback engine on the player's application thread"
        }
        player.removeAnalyticsListener(audioOutputEvidence)
        audioOutputEvidence.clear()
        decoderManager.detach()
        player.release()
    }
}

internal object ResumePositions {
    private val writes = Mutex()

    private fun key(tree: String, id: String): String = MessageDigest.getInstance("SHA-256")
        .digest((tree + "\u0000" + id).toByteArray()).joinToString("") { "%02x".format(it) }

    suspend fun load(context: Context, tree: String, id: String): Long = withContext(Dispatchers.IO) {
        context.getSharedPreferences("player_resume_positions", Context.MODE_PRIVATE).getLong(key(tree, id), 0).coerceAtLeast(0)
    }

    suspend fun loadForDocuments(
        context: Context,
        tree: String,
        documentIds: List<String>,
    ): Map<String, PlaybackResumePoint> = withContext(Dispatchers.IO) {
        val preferences = context.getSharedPreferences("player_resume_positions", Context.MODE_PRIVATE)
        documentIds.distinct().mapNotNull { documentId ->
            val entryKey = key(tree, documentId)
            val position = preferences.getLong(entryKey, 0L).coerceAtLeast(0L)
            if (position <= 0L) null else documentId to PlaybackResumePoint(
                positionMs = position,
                durationMs = preferences.getLong("$entryKey:duration", 0L).coerceAtLeast(0L),
                updatedAtEpochMs = preferences.getLong("$entryKey:updated", 0L).coerceAtLeast(0L),
            )
        }.toMap()
    }

    suspend fun save(
        context: Context,
        target: LocalPlaybackTarget,
        position: Long,
        duration: Long = 0L,
    ) = withContext(Dispatchers.IO) {
        writes.withLock {
            val entryKey = key(target.tree, target.documentId)
            val safePosition = position.coerceAtLeast(0L)
            val editor = context.getSharedPreferences("player_resume_positions", Context.MODE_PRIVATE).edit()
            if (safePosition > 0L) {
                editor.putLong(entryKey, safePosition)
                    .putLong("$entryKey:duration", duration.coerceAtLeast(0L))
                    .putLong("$entryKey:updated", System.currentTimeMillis().coerceAtLeast(0L))
            } else {
                editor.remove(entryKey).remove("$entryKey:duration").remove("$entryKey:updated")
            }
            editor.apply()
        }
    }

    /** The selected tree is the app's only library, so forgetting it clears all old checkpoints too. */
    suspend fun clearAll(context: Context) = withContext(Dispatchers.IO) {
        writes.withLock {
            check(context.getSharedPreferences("player_resume_positions", Context.MODE_PRIVATE).edit().clear().commit()) {
                "Playback resume state could not be cleared"
            }
        }
    }
}

/** All primary and sidecar reads stay on content URIs through the same SAF-only data source. */
@androidx.annotation.OptIn(UnstableApi::class)
internal fun createLocalPlaybackEngine(
    context: Context,
    initialSubtitleDelayMs: Int = 0,
    localSidecars: List<LocalPlaybackSubtitle> = emptyList(),
): LocalPlaybackEngine {
    val localDataSourceFactory = DataSource.Factory { ContentDataSource(context.applicationContext) }
    val extractorsFactory = FfmpegSubtitleExtractorsFactory(DefaultExtractorsFactory(), matroskaFlags = 0)
    val defaultMediaSourceFactory = DefaultMediaSourceFactory(context.applicationContext, extractorsFactory)
        .setDataSourceFactory(localDataSourceFactory)
    val media3LocalSourceFactory = defaultMediaSourceFactory.withFfmpegSubtitles(localDataSourceFactory)
    val legacyContainerSourceFactory = FfmpegMediaSourceFactory(localDataSourceFactory)
    val sourceFactory = object : MediaSource.Factory by media3LocalSourceFactory {
        override fun createMediaSource(mediaItem: MediaItem): MediaSource =
            if (usesFfmpegContainerExtractor(mediaItem.localConfiguration?.mimeType)) {
                legacyContainerSourceFactory.createMediaSource(mediaItem)
            } else {
                media3LocalSourceFactory.createMediaSource(mediaItem)
            }
    }
    val decoderManager = DecoderManager()
    val player = ExoPlayer.Builder(context)
        .setRenderersFactory(NextRenderersFactory(context.applicationContext).setDecoderManager(decoderManager))
        .setMediaSourceFactory(sourceFactory)
        // Media3 manages the actual decoder-display Surface on the normal direct path.
        .setVideoChangeFrameRateStrategy(C.VIDEO_CHANGE_FRAME_RATE_STRATEGY_ONLY_IF_SEAMLESS)
        .setBandwidthMeter(LocalBandwidthEstimate)
        .setUsePlatformDiagnostics(false)
        .setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(), true)
        .setHandleAudioBecomingNoisy(true)
        .build()
    return try {
        // NextLib requires attachment after construction but before the first item is prepared.
        decoderManager.attach(player)
        val selection = player.trackSelectionParameters
        player.trackSelectionParameters = selection.buildUpon()
            .setPreferredAudioLanguage("en")
            .apply {
                val systemCaptions = context.getSystemService(CaptioningManager::class.java)
                if (systemCaptions?.isEnabled != true && selection.preferredTextLanguages.isEmpty()) {
                    setPreferredTextLanguage("en")
                    if (selection.preferredTextLabels.isEmpty()) {
                        val labels = localSidecars.asSequence().filter { it.language == "en" && it.stableTrackId == null }
                            .map { it.displayName }.distinct().take(8).toList()
                        if (labels.isNotEmpty()) setPreferredTextLabels(*labels.toTypedArray())
                    }
                }
            }
            .build()
        player.subtitleDelayMilliseconds = SubtitleDelayPolicy.normalizeDelayMs(initialSubtitleDelayMs).toLong()
        val audioOutputEvidence = LocalAudioOutputEvidence()
        player.addAnalyticsListener(audioOutputEvidence)
        LocalPlaybackEngine(player, decoderManager, audioOutputEvidence)
    } catch (failure: Throwable) {
        decoderManager.detach()
        player.release()
        throw failure
    }
}

/** A fixed positive estimate for local tracks; never observes connectivity or transfers. */
@androidx.annotation.OptIn(UnstableApi::class)
private object LocalBandwidthEstimate : BandwidthMeter {
    override fun getBitrateEstimate(): Long = 10_000_000L
    override fun getTransferListener(): TransferListener? = null
    override fun addEventListener(handler: Handler, listener: BandwidthMeter.EventListener) = Unit
    override fun removeEventListener(listener: BandwidthMeter.EventListener) = Unit
}


/** True only when Media3 found at least one decoder-supported track of this type. */
internal fun hasSupportedTrackType(tracks: Tracks, trackType: Int): Boolean =
    tracks.groups.any { it.type == trackType && it.isSupported }
