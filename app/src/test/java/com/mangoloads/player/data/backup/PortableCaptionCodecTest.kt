package com.mangoloads.player.data.backup

import java.io.IOException
import java.nio.ByteBuffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PortableCaptionCodecTest {
    private val value = PortableCaptions(.0533f, .08f, -1_300, PortableCaptionStyle.OUTLINE)

    @Test fun supportedValuesRoundTripExactly() {
        for (style in PortableCaptionStyle.entries) {
            val candidate = value.copy(style = style)
            assertEquals(candidate, PortableCaptionCodec.decode(PortableCaptionCodec.encode(candidate)))
        }
        for (boundary in listOf(
            PortableCaptions(.035f, 0f, -10_000, PortableCaptionStyle.SYSTEM),
            PortableCaptions(.09f, .28f, 10_000, PortableCaptionStyle.BOXED),
        )) assertEquals(boundary, PortableCaptionCodec.decode(PortableCaptionCodec.encode(boundary)))
    }

    @Test fun readsAuthenticatedCaptionSettingsWithoutAnyStore() {
        val password = "A long test passphrase".toCharArray()
        val document = PortableBackupEnvelope.encrypt(PortableCaptionCodec.encode(value), password)
        val payload = PortableBackupEnvelope.decrypt(document.inputStream(), password)
        try {
            assertEquals(value, PortableCaptionCodec.decode(payload))
        } finally {
            payload.fill(0)
            password.fill(0.toChar())
        }
    }

    @Test fun rejectsMalformedOrUnknownSections() {
        val bytes = PortableCaptionCodec.encode(value)
        for (document in listOf(
            bytes.copyOf(1),
            bytes + 0.toByte(),
            bytes.copyOf().also { it[0] = 2 },
            bytes.copyOf().also { it[1] = 4 },
            bytes.copyOf().also { ByteBuffer.wrap(it).putFloat(2, Float.NaN) },
            bytes.copyOf().also { ByteBuffer.wrap(it).putFloat(2, Float.POSITIVE_INFINITY) },
            bytes.copyOf().also { ByteBuffer.wrap(it).putFloat(6, -.01f) },
            bytes.copyOf().also { ByteBuffer.wrap(it).putInt(10, 20_000) },
            bytes.copyOf().also { ByteBuffer.wrap(it).putInt(10, 101) },
        )) {
            assertThrows(IOException::class.java) { PortableCaptionCodec.decode(document) }
        }
    }
}
