package com.mangoloads.player.ui.library

import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MimeTypes
import androidx.media3.common.text.Cue
import androidx.media3.common.util.Consumer
import androidx.media3.common.util.UnstableApi
import androidx.media3.extractor.text.CuesWithTiming
import androidx.media3.extractor.text.SubtitleParser
import com.mangoloads.player.ui.player.LocalSubtitleDelay
import com.mangoloads.player.ui.player.LocalSubtitleParserFactory
import com.mangoloads.player.ui.player.SubtitleDelayPolicy
import com.mangoloads.player.ui.player.formatSubtitleDelay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(UnstableApi::class)
class LocalSubtitleTimingTest {
    @Test fun delayIsBoundedToHundredMillisecondSteps() {
        assertEquals(-10_000, SubtitleDelayPolicy.normalizeDelayMs(Int.MIN_VALUE))
        assertEquals(-1_200, SubtitleDelayPolicy.normalizeDelayMs(-1_249))
        assertEquals(-1_300, SubtitleDelayPolicy.normalizeDelayMs(-1_250))
        assertEquals(-1_300, SubtitleDelayPolicy.normalizeDelayMs(-1_251))
        assertEquals(0, SubtitleDelayPolicy.normalizeDelayMs(49))
        assertEquals(100, SubtitleDelayPolicy.normalizeDelayMs(51))
        assertEquals(1_300, SubtitleDelayPolicy.normalizeDelayMs(1_250))
        assertEquals(10_000, SubtitleDelayPolicy.normalizeDelayMs(Int.MAX_VALUE))
        assertEquals(199, SubtitleDelayPolicy.SLIDER_STEPS)
    }

    @Test fun delayValueUsesLocalizedOneDecimalAndUnambiguousDirection() {
        val positive = formatSubtitleDelay(1_250)
        val negative = formatSubtitleDelay(-1_250)
        assertTrue(positive.startsWith("+"))
        assertTrue(negative.startsWith("−"))
        assertEquals(positive.substring(1), negative.substring(1))
        assertTrue(formatSubtitleDelay(0).endsWith("s"))
        assertTrue(formatSubtitleDelay(0).none { it == '+' || it == '−' })
    }

    @Test fun shiftingPreservesUnknownTimesAndNegativePreRollTimes() {
        assertEquals(C.TIME_UNSET, SubtitleDelayPolicy.shiftStartTimeUs(C.TIME_UNSET, 2_000_000L))
        assertEquals(C.TIME_END_OF_SOURCE, SubtitleDelayPolicy.shiftStartTimeUs(C.TIME_END_OF_SOURCE, 2_000_000L))
        assertEquals(1_500_000L, SubtitleDelayPolicy.adjustParserStartTimeUs(2_000_000L, 500_000L))
        assertEquals(2_500_000L, SubtitleDelayPolicy.adjustParserStartTimeUs(2_000_000L, -500_000L))
        assertEquals(3_500_000L, SubtitleDelayPolicy.shiftStartTimeUs(2_000_000L, 1_500_000L))
        assertEquals(500_000L, SubtitleDelayPolicy.shiftStartTimeUs(1_500_000L, -1_000_000L))
        assertEquals(-500_000L, SubtitleDelayPolicy.shiftStartTimeUs(500_000L, -1_000_000L))
        assertEquals(Long.MAX_VALUE, SubtitleDelayPolicy.shiftStartTimeUs(Long.MAX_VALUE - 1L, 2L))
    }

    @Test fun parserReadsLiveDelayAndLeavesCuePayloadAndDurationUntouched() {
        val delay = LocalSubtitleDelay()
        val format = Format.Builder().setSampleMimeType(MimeTypes.APPLICATION_SUBRIP).build()
        val parser = LocalSubtitleParserFactory(delay::delayUs, FixedCueParserFactory()).create(format)
        val results = mutableListOf<CuesWithTiming>()

        parser.parse(byteArrayOf(), 0, 0, SubtitleParser.OutputOptions.allCues(), Consumer { cues -> results += cues })
        delay.setDelayMs(750)
        parser.reset()
        parser.parse(byteArrayOf(), 0, 0, SubtitleParser.OutputOptions.allCues(), Consumer { cues -> results += cues })

        assertEquals(2, results.size)
        assertEquals(2_000_000L, results[0].startTimeUs)
        assertEquals(2_750_000L, results[1].startTimeUs)
        assertEquals(1_000_000L, results[1].durationUs)
        assertTrue(results[0].cues.single().text!!.contains("fixture cue"))
        assertSame("Cue objects are preserved; only their timing changes", results[0].cues.single(), results[1].cues.single())
    }

    @Test fun maintainedSubripParserReceivesTheSameLocalDelayPath() {
        val delay = LocalSubtitleDelay(1_250)
        val format = Format.Builder().setSampleMimeType(MimeTypes.APPLICATION_SUBRIP).build()
        val factory = LocalSubtitleParserFactory(delay::delayUs)
        assertTrue(factory.supportsFormat(format))
        val parser = factory.create(format)
        val bytes = "1\n00:00:02,000 --> 00:00:03,250\nLocal fixture cue\n".toByteArray(Charsets.UTF_8)
        val results = mutableListOf<CuesWithTiming>()

        parser.parse(bytes, SubtitleParser.OutputOptions.allCues()) { cues -> results += cues }

        assertEquals(1, results.size)
        assertEquals(3_250_000L, results.single().startTimeUs)
        assertEquals(1_250_000L, results.single().durationUs)
    }

    @Test fun seekParserWindowIsMovedBackByDelaySoCuesDoNotDisappearAtSeekBoundaries() {
        val delay = LocalSubtitleDelay(500)
        val delegate = FixedCueParserFactory()
        val parser = LocalSubtitleParserFactory(delay::delayUs, delegate)
            .create(Format.Builder().setSampleMimeType(MimeTypes.APPLICATION_SUBRIP).build())

        parser.parse(
            byteArrayOf(), 0, 0, SubtitleParser.OutputOptions.onlyCuesAfter(2_000_000L), Consumer { },
        )

        assertEquals(1_500_000L, delegate.lastParserStartUs)
        assertEquals(false, delegate.lastOutputAllCues)
    }

    @Test fun negativeDelayRetainsPreSeekCuesThatMayStillBeVisibleAtTheSeekPosition() {
        val delay = LocalSubtitleDelay(-500)
        val delegate = FixedCueParserFactory()
        val parser = LocalSubtitleParserFactory(delay::delayUs, delegate)
            .create(Format.Builder().setSampleMimeType(MimeTypes.APPLICATION_SUBRIP).build())

        parser.parse(
            byteArrayOf(), 0, 0, SubtitleParser.OutputOptions.onlyCuesAfter(2_000_000L), Consumer { },
        )

        assertEquals(2_500_000L, delegate.lastParserStartUs)
        assertEquals("Earlier cues are retained so a cue that spans the seek point can render", true, delegate.lastOutputAllCues)
    }

    private class FixedCueParserFactory : SubtitleParser.Factory {
        var lastParserStartUs: Long? = null
        var lastOutputAllCues: Boolean? = null

        override fun supportsFormat(format: Format): Boolean = true

        override fun getCueReplacementBehavior(format: Format): Int = Format.CUE_REPLACEMENT_BEHAVIOR_REPLACE

        override fun create(format: Format): SubtitleParser = object : SubtitleParser {
            override fun parse(
                data: ByteArray,
                offset: Int,
                length: Int,
                outputOptions: SubtitleParser.OutputOptions,
                output: Consumer<CuesWithTiming>,
            ) {
                lastParserStartUs = outputOptions.startTimeUs
                lastOutputAllCues = outputOptions.outputAllCues
                output.accept(
                    CuesWithTiming(
                        listOf(Cue.Builder().setText("fixture cue").build()),
                        2_000_000L,
                        1_000_000L,
                    ),
                )
            }

            override fun getCueReplacementBehavior(): Int = Format.CUE_REPLACEMENT_BEHAVIOR_REPLACE
        }
    }
}
