package com.mangoloads.player.ui.player

import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.audio.AudioSink

/** Output requested by the initialized Android audio sink; not source, physical route, or speaker format. */
internal data class LocalAudioOutput(
    val encoding: Int,
    val sampleRateHz: Int,
    val channelMask: Int,
    val tunneling: Boolean,
    val offload: Boolean,
)

/**
 * Non-persistent evidence owned by one local player on its application looper. A sink release
 * arrives asynchronously and identifies only a format, not a unique AudioTrack instance. Keep a
 * historical initialization rather than labeling equal-format replacements as active/inactive.
 */
@androidx.annotation.OptIn(UnstableApi::class)
internal class LocalAudioOutputEvidence : AnalyticsListener {
    private var closed = false
    var lastInitialized: LocalAudioOutput? = null
        private set

    override fun onAudioTrackInitialized(
        eventTime: AnalyticsListener.EventTime,
        audioTrackConfig: AudioSink.AudioTrackConfig,
    ) {
        if (closed) return
        lastInitialized = LocalAudioOutput(
            encoding = audioTrackConfig.encoding,
            sampleRateHz = audioTrackConfig.sampleRate,
            channelMask = audioTrackConfig.channelConfig,
            tunneling = audioTrackConfig.tunneling,
            offload = audioTrackConfig.offload,
        )
    }

    fun clear() {
        closed = true
        lastInitialized = null
    }
}
