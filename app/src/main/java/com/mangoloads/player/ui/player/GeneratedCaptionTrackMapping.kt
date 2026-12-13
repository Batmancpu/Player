package com.mangoloads.player.ui.player

import android.net.Uri
import com.mangoloads.player.ui.library.LocalMediaFileTypes
import java.util.Locale

/** Map only verified private generated media; the caller owns read-grant and binding validation. */
internal fun generatedCaptionPlaybackOptions(
    packageName: String,
    key: SubtitleQueueKey,
    downloadedLabel: String,
    alternateLabel: String,
    tracks: List<GeneratedCaptionTrack>,
): List<LocalPlaybackSubtitle> {
    if (tracks.size !in 1..2) return emptyList()
    val binding = SubtitleLedgerToken.derive(key).binding
    val authority = "$packageName.imported-subtitles"
    val ids = HashSet<String>()
    return tracks.mapIndexedNotNull { index, track ->
        if (!DIGEST.matches(track.contentDigest) || !ids.add(track.contentDigest)) return@mapIndexedNotNull null
        val suffix = track.format.name.lowercase(Locale.ROOT)
        val name = "${track.contentDigest}.$suffix"
        val uri = Uri.parse(track.uri)
        if (uri.scheme != "content" || uri.authority != authority ||
            uri.pathSegments != listOf("generated", binding, name) || uri.query != null || uri.fragment != null
        ) return@mapIndexedNotNull null
        val mime = LocalMediaFileTypes.subtitleMimeType(name) ?: return@mapIndexedNotNull null
        LocalPlaybackSubtitle(
            documentId = track.contentDigest,
            parentDocumentId = "",
            displayName = if (index == 0) downloadedLabel else alternateLabel,
            mimeType = mime,
            uri = uri.toString(),
            stableTrackId = "brr-caption-${track.contentDigest}",
            language = "en",
        )
    }
}

/** Media3 merging prefixes child IDs with a colon-delimited source index. */
internal fun recognizesGeneratedCaptionId(mediaId: String?, expected: String): Boolean =
    mediaId == expected || mediaId?.endsWith(":$expected") == true

private val DIGEST = Regex("[0-9a-f]{64}")
