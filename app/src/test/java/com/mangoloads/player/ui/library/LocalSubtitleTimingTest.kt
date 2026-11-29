package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.player.SubtitleDelayPolicy
import com.mangoloads.player.ui.player.formatSubtitleDelay
import com.mangoloads.player.ui.player.isDecoderFallbackError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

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

    @Test fun decoderRetryIsOfferedOnlyForCodecFailures() {
        assertTrue(isDecoderFallbackError("ERROR_CODE_DECODER_INIT_FAILED"))
        assertTrue(isDecoderFallbackError("ERROR_CODE_DECODING_FORMAT_UNSUPPORTED"))
        assertFalse(isDecoderFallbackError("ERROR_CODE_IO_FILE_NOT_FOUND"))
        assertFalse(isDecoderFallbackError("ERROR_CODE_TIMEOUT"))
    }
}
