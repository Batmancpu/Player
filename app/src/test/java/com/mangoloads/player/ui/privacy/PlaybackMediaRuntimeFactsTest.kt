package com.mangoloads.player.ui.privacy

import org.junit.Assert.*
import org.junit.Test

class PlaybackMediaRuntimeFactsTest {
    private val example = PlaybackMediaRuntimeFacts(
        DiagnosticMediaCodec.AVC, DiagnosticTransfer.PQ, 23.976f, DiagnosticDecodePath.HARDWARE,
        400, 2, DiagnosticMediaCodec.AAC, 2, 1, -250,
    )

    @Test fun labelsSourceRateAndDecoderCountsAsDistinctFacts() {
        val result = buildString { example.appendTo(this) }
        assertTrue(result.contains("Current video codec: H.264 / AVC"))
        assertTrue(result.contains("Source color transfer: PQ"))
        assertTrue(result.contains("Declared format frame rate: 23.98 fps"))
        assertTrue(result.contains("Current decoder buffers rendered / dropped: 400 / 2"))
        assertTrue(result.contains("Supported audio / text tracks: 2 / 1"))
        assertTrue(result.contains("Current caption offset setting: -250 ms"))
    }

    @Test fun refusesUnknownPrivateLabelsAndImpossibleNumbers() {
        assertNull(DiagnosticMediaCodec.recognized("video/private-name"))
        assertNull(DiagnosticDecodePath.observed("decoder-instance-user-id"))
        val result = buildString {
            example.copy(
                video = DiagnosticMediaCodec.AAC, rendererMode = null, declaredFrameRate = Float.NaN,
                renderedOutputBuffers = -1, droppedBuffers = null, captionOffsetSettingMs = Int.MAX_VALUE,
            ).appendTo(this)
        }
        assertTrue(result.contains("Current video codec: unknown"))
        assertTrue(result.contains("Declared format frame rate: unknown"))
        assertTrue(result.contains("Current decoder buffers rendered / dropped: unknown / unknown"))
        assertTrue(result.contains("Current caption offset setting: unknown"))
        assertFalse(result.contains("private-name"))
        assertFalse(result.contains("NaN"))
    }
}
