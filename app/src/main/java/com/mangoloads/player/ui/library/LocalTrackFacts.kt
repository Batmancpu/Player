package com.mangoloads.player.ui.library

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import com.mangoloads.player.ui.player.LocalPlaybackAccess
import com.mangoloads.player.ui.player.LocalPlaybackSubtitle
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class LocalTrackFacts(val runtimeMinutes: Long?, val audio: List<String>, val subtitles: List<String>, val complete: Boolean)

internal suspend fun readLocalTrackFacts(
    context: Context,
    tree: String,
    video: DiscoveredLocalMedia,
    library: List<DiscoveredLocalMedia>,
): LocalTrackFacts = withContext(Dispatchers.IO) {
    val extractor = MediaExtractor()
    val sidecars = LocalSubtitleMatcher.forVideo(video, library).map {
        LocalPlaybackSubtitle(it.documentId, it.parentDocumentId, it.displayName, it.mimeType, "")
    }
    try {
        val target = LocalPlaybackAccess.resolve(context, tree, video.documentId, video.displayName, video.parentDocumentId, sidecars)
        val resolver = context.contentResolver
        val audio = mutableListOf<String>()
        val subtitles = target.sidecarSubtitles.map { subtitle -> sidecarLanguage(video.displayName, subtitle.displayName) }.toMutableList()
        try {
            val descriptor = resolver.openAssetFileDescriptor(Uri.parse(target.uri), "r")
                ?: return@withContext LocalTrackFacts(null, audio, subtitles, false)
            descriptor.use {
                if (it.declaredLength >= 0L) extractor.setDataSource(it.fileDescriptor, it.startOffset, it.declaredLength)
                else extractor.setDataSource(it.fileDescriptor)
                var duration = 0L
                for (index in 0 until extractor.trackCount) {
                    val format = extractor.getTrackFormat(index)
                    val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                    val language = trackLanguage(format.getString(MediaFormat.KEY_LANGUAGE))
                    if (format.containsKey(MediaFormat.KEY_DURATION)) duration = maxOf(duration, format.getLong(MediaFormat.KEY_DURATION))
                    when {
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
                            mime in setOf("application/ttml+xml", "application/x-quicktime-tx3g", "application/x-mp4-vtt") -> subtitles += language
                    }
                }
                LocalTrackFacts((duration / 60_000_000L).takeIf { it > 0 }, audio.distinct(), subtitles, extractor.trackCount > 0)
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

private fun sidecarLanguage(video: String, subtitle: String): String {
    val videoStem = video.substringBeforeLast('.')
    val subtitleStem = subtitle.substringBeforeLast('.')
    if (!subtitleStem.startsWith("$videoStem.", ignoreCase = true)) return "Unknown language"
    val language = subtitleStem.drop(videoStem.length + 1).substringBefore('.')
    return trackLanguage(language.takeUnless { it.lowercase() in setOf("sdh", "cc", "forced", "default") })
}

internal fun trackLanguage(tag: String?): String {
    val locale = Locale.forLanguageTag(tag.orEmpty().replace('_', '-'))
    return locale.getDisplayName(Locale.getDefault()).takeIf { locale.language.isNotBlank() && locale.language != "und" }
        ?: "Unknown language"
}

internal fun summarizeSubtitles(tracks: List<String>): String {
    val languages = tracks.distinct().sortedWith(compareBy<String> { !it.startsWith("English") }
        .thenBy { it == "Unknown language" }.thenBy { it })
    return if (languages.size > 2) "${languages.first()} (${languages.size - 1} more)" else languages.joinToString()
}
