package com.mangoloads.player.ui.library

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.provider.DocumentsContract.Document
import android.util.LruCache
import com.mangoloads.player.io.readSmallDocument
import com.mangoloads.player.ui.player.LocalPlaybackAccess
import com.mangoloads.player.ui.player.LocalPlaybackSubtitle
import com.mangoloads.player.ui.player.savedPlayerSubtitle
import com.mangoloads.player.ui.player.SubtitleDownloadValidation
import java.io.IOException
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class LocalVideoRaster(val width: Int, val height: Int)

internal data class LocalTrackFacts(
    val runtimeMinutes: Long?,
    val audio: List<String>,
    val subtitles: List<String>,
    val complete: Boolean,
    val videoRaster: LocalVideoRaster? = null,
    val videoDurationMs: Long? = null,
    val declaredFrameRate: Double? = null,
    val knownEnglishDigests: List<String> = emptyList(),
)

private data class TrackRevision(val uri: String, val bytes: Long, val modified: Long, val sidecars: List<String>)
private val trackCache = LruCache<TrackRevision, LocalTrackFacts>(96)

private fun trackRevision(context: Context, uri: Uri, sidecars: List<String>): TrackRevision? =
    runCatching {
        context.contentResolver.query(uri, arrayOf(Document.COLUMN_SIZE, Document.COLUMN_LAST_MODIFIED), null, null, null)?.use {
            if (it.moveToFirst() && !it.isNull(0) && !it.isNull(1) && it.getLong(1) > 0L) {
                TrackRevision(uri.toString(), it.getLong(0), it.getLong(1), sidecars)
            } else null
        }
    }.getOrNull()

internal suspend fun readLocalTrackFacts(
    context: Context,
    tree: String,
    video: DiscoveredLocalMedia,
    library: List<DiscoveredLocalMedia>,
    includeImported: Boolean = false,
): LocalTrackFacts = withContext(Dispatchers.IO) {
    val extractor = MediaExtractor()
    val sidecars = LocalSubtitleMatcher.forVideo(video, library).map {
        LocalPlaybackSubtitle(it.documentId, it.parentDocumentId, it.displayName, "", "")
    }
    try {
        val target = LocalPlaybackAccess.resolve(context, tree, video.documentId, video.displayName, video.parentDocumentId, sidecars)
        val resolver = context.contentResolver
        val uri = Uri.parse(target.uri)
        val imported = if (includeImported) savedPlayerSubtitle(context, target) else null
        val allLocal = target.sidecarSubtitles + listOfNotNull(imported)
        val revision = trackRevision(context, uri, allLocal.map { it.uri + it.displayName })
        if (!includeImported) revision?.let { trackCache.get(it) }?.let { return@withContext it }
        val audio = mutableListOf<String>()
        val localChoices = target.sidecarSubtitles.map { it to sidecarLanguage(video.displayName, it.displayName) } +
            listOfNotNull(imported?.let { it to importedLanguage(video.displayName, it.displayName) })
        val subtitles = localChoices.map { it.second }.toMutableList()
        val knownDigests = if (includeImported) localChoices.asSequence()
            .filter { (_, label) -> label.startsWith("English") && " · Forced" !in label }
            .take(2)
            .mapNotNull { (subtitle, _) ->
                try {
                    val bytes = resolver.openInputStream(Uri.parse(subtitle.uri))?.use { it.readSmallDocument(512 * 1024) }
                    bytes?.let { SubtitleDownloadValidation.read(subtitle.displayName, it.inputStream())?.singleOrNull()?.digest }
                } catch (_: IOException) { null } catch (_: SecurityException) { null }
            }.distinct().toList() else emptyList()
        try {
            val descriptor = resolver.openAssetFileDescriptor(uri, "r")
                ?: return@withContext LocalTrackFacts(null, audio, subtitles, false)
            descriptor.use {
                if (it.declaredLength >= 0L) extractor.setDataSource(it.fileDescriptor, it.startOffset, it.declaredLength)
                else extractor.setDataSource(it.fileDescriptor)
                var duration = 0L
                var raster: LocalVideoRaster? = null
                var videoDurationMs: Long? = null
                var declaredFrameRate: Double? = null
                var firstVideoSeen = false
                for (index in 0 until extractor.trackCount) {
                    val format = extractor.getTrackFormat(index)
                    val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                    val language = trackLanguage(format.getString(MediaFormat.KEY_LANGUAGE))
                    if (format.containsKey(MediaFormat.KEY_DURATION)) duration = maxOf(duration, format.getLong(MediaFormat.KEY_DURATION))
                    when {
                        mime.startsWith("video/") -> {
                            if (!firstVideoSeen) {
                                firstVideoSeen = true
                                videoDurationMs = if (format.containsKey(MediaFormat.KEY_DURATION)) {
                                    (format.getLong(MediaFormat.KEY_DURATION) / 1000L).takeIf { it in 1..86_400_000L }
                                } else null
                                declaredFrameRate = trackFrameRate(format)
                            }
                            if (raster == null) {
                                val width = format.getInteger(MediaFormat.KEY_WIDTH, 0)
                                val height = format.getInteger(MediaFormat.KEY_HEIGHT, 0)
                                if (width in 1..16_384 && height in 1..16_384) raster = LocalVideoRaster(width, height)
                            }
                        }
                        mime.startsWith("audio/") -> {
                            val codec = when (mime) {
                                "audio/mp4a-latm" -> "AAC"
                                "audio/ac3" -> "Dolby Digital"
                                "audio/eac3" -> "Dolby Digital Plus"
                                "audio/opus" -> "Opus"
                                "audio/flac" -> "FLAC"
                                else -> mime.substringAfter('/').uppercase(Locale.ROOT)
                            }
                            val channels = if (format.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) format.getInteger(MediaFormat.KEY_CHANNEL_COUNT) else 0
                            val layout = when (channels) {
                                1 -> "mono"
                                2 -> "stereo"
                                in 3..32 -> "$channels channels"
                                else -> ""
                            }
                            audio += "$language (${listOf(codec, layout).filter(String::isNotBlank).joinToString(" ")})"
                        }
                        mime.startsWith("text/") || mime.contains("subtitle") || mime.contains("cea-") ||
                            mime in setOf("application/ttml+xml", "application/x-quicktime-tx3g", "application/x-mp4-vtt") -> {
                            val forced = format.getInteger(MediaFormat.KEY_IS_FORCED_SUBTITLE, 0) != 0
                            subtitles += if (forced) "$language · Forced" else language
                        }
                    }
                }
                val facts = LocalTrackFacts(
                    (duration / 60_000_000L).takeIf { it > 0 }, audio.distinct(), subtitles,
                    extractor.trackCount > 0, raster, videoDurationMs, declaredFrameRate, knownDigests,
                )
                if (!includeImported && revision != null && facts.complete) trackCache.put(revision, facts)
                facts
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            LocalTrackFacts(null, emptyList(), subtitles, false)
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        LocalTrackFacts(null, emptyList(), emptyList(), false)
    } finally {
        extractor.release()
    }
}

private fun trackFrameRate(format: MediaFormat): Double? {
    if (!format.containsKey(MediaFormat.KEY_FRAME_RATE)) return null
    val fractional = runCatching { format.getFloat(MediaFormat.KEY_FRAME_RATE).toDouble() }.getOrNull()
    val integer = if (fractional == null) runCatching { format.getInteger(MediaFormat.KEY_FRAME_RATE) }.getOrNull() else null
    val rate = fractional ?: integer?.toDouble() ?: return null
    // Truncated labels 23/29/59 don't prove the actual NTSC cadence.
    return rate.takeIf { it.isFinite() && it in 10.0..120.0 && it != 23.0 && it != 29.0 && it != 59.0 }
}

private fun sidecarLanguage(video: String, subtitle: String): String {
    val videoStem = video.substringBeforeLast('.')
    val subtitleStem = subtitle.substringBeforeLast('.')
    if (!subtitleStem.startsWith("$videoStem.", ignoreCase = true)) return "Unknown language"
    val parts = subtitleStem.drop(videoStem.length + 1).lowercase(Locale.ROOT).split('.')
    val flags = setOf("sdh", "cc", "forced", "default")
    val language = trackLanguage(parts.firstOrNull { it !in flags })
    return listOfNotNull(
        language,
        "SDH".takeIf { "sdh" in parts },
        "CC".takeIf { "cc" in parts },
        "Forced".takeIf { "forced" in parts },
    ).joinToString(" · ")
}

private fun importedLanguage(video: String, title: String): String {
    val known = sidecarLanguage(video, title)
    if (known != "Unknown language") return known
    // An arbitrary English subtitle import is not assumed. Count only an explicit language marker.
    val suffixes = title.substringBeforeLast('.').lowercase(Locale.ROOT).split('.')
    val markers = setOf("sdh", "cc", "forced", "default")
    val language = suffixes.drop(1).lastOrNull { it !in markers } ?: return known
    if (language !in setOf("en", "eng", "english", "en-us", "en-gb", "en_us", "en_gb")) return known
    return if ("forced" in suffixes) "English · Forced" else "English"
}

internal fun trackLanguage(tag: String?): String {
    val locale = Locale.forLanguageTag(tag.orEmpty().replace('_', '-'))
    return locale.getDisplayName(Locale.ENGLISH).takeIf { locale.language.isNotBlank() && locale.language != "und" }
        ?: "Unknown language"
}

internal fun summarizeSubtitles(tracks: List<String>): String {
    val languages = tracks.map { it.substringBefore(" · ") }.distinct().sortedWith(compareBy<String> { !it.startsWith("English") }
        .thenBy { it == "Unknown language" }.thenBy { it })
    return if (languages.size > 2) "${languages.first()} (${languages.size - 1} more)" else languages.joinToString()
}
