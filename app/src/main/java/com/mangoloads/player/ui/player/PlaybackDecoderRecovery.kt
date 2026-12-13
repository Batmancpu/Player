package com.mangoloads.player.ui.player

/** Does not change native automatic decoder selection for a healthy source. */
internal enum class PlaybackDecoderRecovery(val key: String) {
    MANUAL("manual"),
    SOFTWARE_ONCE("software-once");

    companion object {
        fun read(key: String?): PlaybackDecoderRecovery? = entries.firstOrNull { it.key == key }
    }
}

internal fun resolveDecoderRecovery(
    app: PlaybackDecoderRecovery?,
    title: PlaybackDecoderRecovery?,
    edition: PlaybackDecoderRecovery?,
): PlaybackDecoderRecovery = edition ?: title ?: app ?: PlaybackDecoderRecovery.MANUAL

internal fun canTrySoftwareDecoderRecovery(
    preference: PlaybackDecoderRecovery,
    attempted: Boolean,
    previouslyUsingFfmpeg: Boolean,
    foreground: Boolean,
    knownVideoCodecFailure: Boolean,
    unprotectedSdrAvc: Boolean,
    width: Int,
    height: Int,
    frameRate: Float,
): Boolean = preference == PlaybackDecoderRecovery.SOFTWARE_ONCE && !attempted &&
    !previouslyUsingFfmpeg && foreground && knownVideoCodecFailure && unprotectedSdrAvc &&
    maxOf(width, height) in 1..1920 && minOf(width, height) in 1..1080 &&
    frameRate > 0f && frameRate <= 60f
