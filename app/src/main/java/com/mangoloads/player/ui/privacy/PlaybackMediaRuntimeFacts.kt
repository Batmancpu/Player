package com.mangoloads.player.ui.privacy

import java.util.Locale

internal enum class DiagnosticMediaCodec(val mime: String, val label: String) {
    AVC("video/avc", "H.264 / AVC"),
    HEVC("video/hevc", "H.265 / HEVC"),
    AV1("video/av01", "AV1"),
    VP8("video/x-vnd.on2.vp8", "VP8"),
    VP9("video/x-vnd.on2.vp9", "VP9"),
    DOLBY_VISION("video/dolby-vision", "Dolby Vision"),
    MPEG2("video/mpeg2", "MPEG-2"),
    MPEG4("video/mp4v-es", "MPEG-4"),
    AAC("audio/mp4a-latm", "AAC"),
    AC3("audio/ac3", "AC-3"),
    EAC3("audio/eac3", "E-AC-3"),
    EAC3_JOC("audio/eac3-joc", "E-AC-3 JOC"),
    TRUE_HD("audio/true-hd", "TrueHD"),
    DTS("audio/vnd.dts", "DTS"),
    OPUS("audio/opus", "Opus"),
    VORBIS("audio/vorbis", "Vorbis"),
    MP3("audio/mpeg", "MP3"),
    FLAC("audio/flac", "FLAC"),
    PCM("audio/raw", "PCM");

    companion object {
        fun recognized(mime: String?): DiagnosticMediaCodec? = entries.firstOrNull { it.mime == mime }
    }
}

internal enum class DiagnosticTransfer { SDR, PQ, HLG, LINEAR }
internal enum class DiagnosticDecodePath { HARDWARE, SOFTWARE, SYSTEM, FFMPEG;
    companion object {
        fun observed(mode: String?): DiagnosticDecodePath? = entries.firstOrNull { it.name == mode }
    }
}

internal data class PlaybackMediaRuntimeFacts(
    val video: DiagnosticMediaCodec?,
    val colorTransfer: DiagnosticTransfer?,
    val declaredFrameRate: Float?,
    val rendererMode: DiagnosticDecodePath?,
    val renderedOutputBuffers: Int?,
    val droppedBuffers: Int?,
    val audio: DiagnosticMediaCodec?,
    val supportedAudioTracks: Int?,
    val supportedTextTracks: Int?,
    val captionOffsetSettingMs: Int?,
) {
    fun appendTo(output: StringBuilder) = with(output) {
        appendLine("  Current video codec: ${video?.takeIf { it.mime.startsWith("video/") }?.label ?: UNKNOWN}")
        appendLine("  Source color transfer: ${colorTransfer?.name ?: UNKNOWN}")
        val frameRate = declaredFrameRate?.takeIf { it.isFinite() && it in 1f..1_000f }
        appendLine("  Declared format frame rate: ${frameRate?.let { String.format(Locale.ROOT, "%.2f fps", it) } ?: UNKNOWN}")
        appendLine("  NextLib decoder mode: ${rendererMode?.name ?: UNKNOWN}")
        appendLine("  Current decoder buffers rendered / dropped: ${count(renderedOutputBuffers)} / ${count(droppedBuffers)}")
        appendLine("  Current audio codec: ${audio?.takeIf { it.mime.startsWith("audio/") }?.label ?: UNKNOWN}")
        appendLine("  Supported audio / text tracks: ${count(supportedAudioTracks)} / ${count(supportedTextTracks)}")
        appendLine("  Current caption offset setting: ${captionOffsetSettingMs?.takeIf { it in -10_000..10_000 }?.let { "$it ms" } ?: UNKNOWN}")
    }

    private companion object {
        const val UNKNOWN = "unknown"
        fun count(n: Int?): String = n?.takeIf { it >= 0 }?.toString() ?: UNKNOWN
    }
}
