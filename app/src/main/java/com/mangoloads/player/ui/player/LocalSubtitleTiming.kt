package com.mangoloads.player.ui.player

import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.util.Consumer
import androidx.media3.common.util.UnstableApi
import androidx.media3.extractor.text.CuesWithTiming
import androidx.media3.extractor.text.DefaultSubtitleParserFactory
import androidx.media3.extractor.text.SubtitleParser
import com.mangoloads.player.ui.glass.PlayerUiSettingsStore
import java.util.concurrent.atomic.AtomicLong

/** Thread-safe local timing preference shared by a player and its Media3 parser instances. */
internal class LocalSubtitleDelay(initialDelayMs: Int = 0) {
    private val delayUs = AtomicLong(SubtitleDelayPolicy.delayMsToUs(initialDelayMs))

    fun setDelayMs(delayMs: Int) {
        delayUs.set(SubtitleDelayPolicy.delayMsToUs(delayMs))
    }

    fun delayUs(): Long = delayUs.get()
}

/** Wraps Media3's maintained parsers and changes cue timestamps without touching subtitle data. */
@UnstableApi
internal class LocalSubtitleParserFactory(
    private val delayUs: () -> Long,
    private val delegate: SubtitleParser.Factory = DefaultSubtitleParserFactory(),
) : SubtitleParser.Factory {
    override fun supportsFormat(format: Format): Boolean = delegate.supportsFormat(format)

    override fun getCueReplacementBehavior(format: Format): Int = delegate.getCueReplacementBehavior(format)

    override fun create(format: Format): SubtitleParser = OffsetSubtitleParser(delegate.create(format), delayUs)
}

@UnstableApi
private class OffsetSubtitleParser(
    private val delegate: SubtitleParser,
    private val delayUs: () -> Long,
) : SubtitleParser {
    override fun parse(
        data: ByteArray,
        offset: Int,
        length: Int,
        outputOptions: SubtitleParser.OutputOptions,
        output: Consumer<CuesWithTiming>,
    ) {
        val offsetUs = delayUs()
        val adjustedStartUs = SubtitleDelayPolicy.adjustParserStartTimeUs(outputOptions.startTimeUs, offsetUs)
        val parserOptions = when {
            outputOptions.startTimeUs == C.TIME_UNSET ||
                outputOptions.startTimeUs == C.TIME_END_OF_SOURCE ||
                offsetUs == 0L -> outputOptions
            outputOptions.outputAllCues || offsetUs < 0L ->
                SubtitleParser.OutputOptions.cuesAfterThenRemainingCuesBefore(adjustedStartUs)
            else -> SubtitleParser.OutputOptions.onlyCuesAfter(adjustedStartUs)
        }
        delegate.parse(data, offset, length, parserOptions) { cues ->
            output.accept(
                CuesWithTiming(
                    cues.cues,
                    SubtitleDelayPolicy.shiftStartTimeUs(cues.startTimeUs, offsetUs),
                    cues.durationUs,
                ),
            )
        }
    }

    override fun reset() = delegate.reset()

    override fun getCueReplacementBehavior(): Int = delegate.getCueReplacementBehavior()
}

internal object SubtitleDelayPolicy {
    const val MIN_DELAY_MS = PlayerUiSettingsStore.MIN_CAPTION_DELAY_MS
    const val MAX_DELAY_MS = PlayerUiSettingsStore.MAX_CAPTION_DELAY_MS
    const val STEP_DELAY_MS = PlayerUiSettingsStore.CAPTION_DELAY_STEP_MS
    const val SLIDER_STEPS = (MAX_DELAY_MS - MIN_DELAY_MS) / STEP_DELAY_MS - 1

    fun normalizeDelayMs(delayMs: Int): Int =
        delayMs.coerceIn(MIN_DELAY_MS, MAX_DELAY_MS).let { bounded ->
            val adjustment = if (bounded >= 0) STEP_DELAY_MS / 2 else -(STEP_DELAY_MS / 2)
            ((bounded + adjustment) / STEP_DELAY_MS) * STEP_DELAY_MS
        }

    fun delayMsToUs(delayMs: Int): Long = normalizeDelayMs(delayMs) * 1_000L

    fun adjustParserStartTimeUs(startTimeUs: Long, delayUs: Long): Long =
        if (startTimeUs == C.TIME_UNSET || startTimeUs == C.TIME_END_OF_SOURCE) startTimeUs
        else shiftStartTimeUs(startTimeUs, -delayUs)

    /** Do not clamp negative pre-roll: some embedded parsers emit sample-relative cue times. */
    fun shiftStartTimeUs(startTimeUs: Long, delayUs: Long): Long {
        if (startTimeUs == C.TIME_UNSET || startTimeUs == C.TIME_END_OF_SOURCE || delayUs == 0L) return startTimeUs
        val shifted = when {
            delayUs > 0L && startTimeUs > Long.MAX_VALUE - delayUs -> Long.MAX_VALUE
            delayUs < 0L && startTimeUs < Long.MIN_VALUE - delayUs -> Long.MIN_VALUE + 2L
            else -> startTimeUs + delayUs
        }
        return shifted
    }

}
