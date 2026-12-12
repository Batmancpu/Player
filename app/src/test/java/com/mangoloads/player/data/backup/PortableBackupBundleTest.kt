package com.mangoloads.player.data.backup

import java.io.IOException
import java.nio.ByteBuffer
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PortableBackupBundleTest {
    private val password = "a synthetic backup phrase".toCharArray()
    private val captions = PortableCaptions(.0533f, .08f, 200, PortableCaptionStyle.OUTLINE)
    private val history = listOf(PortableHistoryRecord(UUID(1, 2), 1_400L, null, true, false, null))

    @Test fun encryptedBundleCarriesBothSectionsOrAnExplicitEmptyHistory() {
        for (records in listOf(history, emptyList())) {
            val expected = PortableBackupBundle(captions, records)
            val encoded = PortableBackupBundleCodec.encrypt(expected, password)
            assertEquals(expected, PortableBackupBundleCodec.read(encoded.inputStream(), password))
            assertThrows(IOException::class.java) {
                PortableBackupBundleCodec.read(encoded.inputStream(), "wrong test password".toCharArray())
            }
        }
    }

    @Test fun authenticButInvalidSectionDataNeverProducesAPartialResult() {
        val captionBytes = PortableCaptionCodec.encode(captions)
        val historyBytes = PortableHistoryRecords.encode(history)
        val valid = ByteBuffer.allocate(12 + captionBytes.size + historyBytes.size)
            .putInt(0x42524231).putInt(captionBytes.size).putInt(historyBytes.size)
            .put(captionBytes).put(historyBytes).array()
        val bad = listOf(
            valid.copyOf().apply { ByteBuffer.wrap(this).putInt(8, Int.MAX_VALUE) },
            valid.copyOf().apply { this[13] = 127 },
            valid.copyOf().apply { this[12 + captionBytes.size] = 127 },
            valid + 0.toByte(),
        )
        for (payload in bad) {
            val authenticated = PortableBackupEnvelope.encrypt(payload, password)
            assertThrows(IOException::class.java) { PortableBackupBundleCodec.read(authenticated.inputStream(), password) }
        }
    }
}
