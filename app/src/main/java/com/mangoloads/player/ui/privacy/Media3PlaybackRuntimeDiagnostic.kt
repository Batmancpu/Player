package com.mangoloads.player.ui.privacy

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer

/** Sample on ExoPlayer's application thread only when the user requests the diagnostic. */
@OptIn(UnstableApi::class)
internal fun capturePlaybackMediaRuntimeFacts(
    player: ExoPlayer,
    nextLibMode: String?,
    captionOffsetSettingMs: Int,
): PlaybackMediaRuntimeFacts {
    val video = player.videoFormat
    val counters = player.videoDecoderCounters?.also { it.ensureUpdated() }
    val tracks = player.currentTracks
    return PlaybackMediaRuntimeFacts(
        video = DiagnosticMediaCodec.recognized(video?.sampleMimeType),
        colorTransfer = when (video?.colorInfo?.colorTransfer) {
            C.COLOR_TRANSFER_SDR -> DiagnosticTransfer.SDR
            C.COLOR_TRANSFER_ST2084 -> DiagnosticTransfer.PQ
            C.COLOR_TRANSFER_HLG -> DiagnosticTransfer.HLG
            C.COLOR_TRANSFER_LINEAR -> DiagnosticTransfer.LINEAR
            else -> null
        },
        declaredFrameRate = video?.frameRate,
        rendererMode = DiagnosticDecodePath.observed(nextLibMode),
        renderedOutputBuffers = counters?.renderedOutputBufferCount,
        droppedBuffers = counters?.droppedBufferCount,
        audio = DiagnosticMediaCodec.recognized(player.audioFormat?.sampleMimeType),
        supportedAudioTracks = tracks.supportedCount(C.TRACK_TYPE_AUDIO),
        supportedTextTracks = tracks.supportedCount(C.TRACK_TYPE_TEXT),
        captionOffsetSettingMs = captionOffsetSettingMs,
    )
}

private fun Tracks.supportedCount(type: Int): Int? {
    if (groups.size > 256) return null
    var count = 0
    for (group in groups) {
        if (group.type != type) continue
        if (group.length > 256) return null
        for (i in 0 until group.length) {
            if (group.isTrackSupported(i)) count++
        }
    }
    return count
}
