package com.mangoloads.player.ui.player

import kotlin.math.abs
import kotlin.math.roundToInt

/** Physical sides, independent of layout direction. A direct control owns its own side. */
internal enum class PlaybackAdjustmentKind(val sliderOnLeft: Boolean) {
    MEDIA_VOLUME(true),
    WINDOW_BRIGHTNESS(false);

    companion object {
        fun forSurfaceStart(xFraction: Float): PlaybackAdjustmentKind? = when {
            !xFraction.isFinite() || xFraction !in 0f..1f -> null
            xFraction < .25f -> MEDIA_VOLUME
            xFraction > .75f -> WINDOW_BRIGHTNESS
            else -> null
        }
    }
}

/** Track-relative unbounded motion and a value that never leaves its valid range. */
@ConsistentCopyVisibility
internal data class PlaybackSidePosition private constructor(val raw: Float) {
    val fraction: Float get() = raw.coerceIn(0f, 1f)

    /** Separate signed material displacement. Less additional stretch per unit of further drag. */
    val stretch: Float
        get() {
            val outside = raw - fraction
            return outside / (abs(outside) + .28f)
        }

    companion object {
        fun fromFraction(fraction: Float): PlaybackSidePosition =
            PlaybackSidePosition(if (fraction.isFinite()) fraction.coerceIn(-2f, 3f) else 0f)

        /** The visible slider rises from a bottom minimum to a top maximum. */
        fun fromY(y: Float, trackTop: Float, trackBottom: Float): PlaybackSidePosition? {
            if (!y.isFinite() || !trackTop.isFinite() || !trackBottom.isFinite() || trackBottom <= trackTop) return null
            return fromFraction((trackBottom - y) / (trackBottom - trackTop))
        }
    }
}

internal fun mediaSliderFraction(level: MediaVolumeLevel): Float =
    if (level.max <= level.min) 0f
    else (level.index.coerceIn(level.min, level.max) - level.min).toFloat() / (level.max - level.min)

internal fun mediaSliderIndex(level: MediaVolumeLevel, fraction: Float): Int? {
    if (level.fixed || level.max <= level.min || !fraction.isFinite()) return null
    return (level.min + fraction.coerceIn(0f, 1f) * (level.max - level.min)).roundToInt()
}

internal data class PlaybackSideReading(
    val kind: PlaybackAdjustmentKind,
    val fraction: Float,
    val percent: Int,
    val adjustable: Boolean = true,
    val steps: Int = 0,
    val automatic: Boolean = false,
)

internal fun MediaVolumeLevel.asSideReading(): PlaybackSideReading = PlaybackSideReading(
    PlaybackAdjustmentKind.MEDIA_VOLUME,
    mediaSliderFraction(this), percent, !fixed && max > min, (max - min - 1).coerceAtLeast(0),
)
