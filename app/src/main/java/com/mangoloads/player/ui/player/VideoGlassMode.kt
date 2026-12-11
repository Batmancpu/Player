package com.mangoloads.player.ui.player

/** Reasons describe the intended render path, not proof that a GPU frame arrived. */
internal enum class VideoGlassFormat { UNKNOWN, SDR, HDR, DOLBY_VISION }
internal enum class VideoGlassMode {
    LIVE, GLASS_DISABLED, REDUCED_BLUR, GPU_UNAVAILABLE,
    SOFTWARE_DECODER, RENDERER_FAILED, UNKNOWN_FORMAT, HDR_DIRECT, DOLBY_VISION_DIRECT
}

internal fun videoGlassMode(
    enabled: Boolean,
    reducedBlur: Boolean,
    gpuAvailable: Boolean,
    format: VideoGlassFormat,
    rendererFailed: Boolean,
    softwareDecoderForced: Boolean,
): VideoGlassMode = when {
    !enabled -> VideoGlassMode.GLASS_DISABLED
    reducedBlur -> VideoGlassMode.REDUCED_BLUR
    !gpuAvailable -> VideoGlassMode.GPU_UNAVAILABLE
    softwareDecoderForced -> VideoGlassMode.SOFTWARE_DECODER
    rendererFailed -> VideoGlassMode.RENDERER_FAILED
    format == VideoGlassFormat.UNKNOWN -> VideoGlassMode.UNKNOWN_FORMAT
    format == VideoGlassFormat.HDR -> VideoGlassMode.HDR_DIRECT
    format == VideoGlassFormat.DOLBY_VISION -> VideoGlassMode.DOLBY_VISION_DIRECT
    else -> VideoGlassMode.LIVE
}
