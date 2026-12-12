package com.mangoloads.player.data.backup

import com.mangoloads.player.ui.library.WatchPublicIdentity
import java.io.IOException
import java.nio.ByteBuffer
import org.junit.Assert.*
import org.junit.Test

class PortableBackupBundleV2Test {
    private val captions = PortableCaptions(.0533f, .08f, 0, PortableCaptionStyle.SYSTEM)
    private val baseline = PortableBackupBundle(captions, emptyList())
    private val expected = baseline.copy(
        general = PortableGeneralSettings(glassEnabled = false),
        manualMatches = listOf(PortableManualMatch(checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", true)))),
    )

    @Test fun v1RemainsReadableAndDoesNotInventSettings() {
        val bytes = PortableBackupBundleCodec.encodePlaintext(baseline)
        assertEquals(0x42524231, ByteBuffer.wrap(bytes).int)
        assertEquals(baseline, PortableBackupBundleCodec.decodePlaintext(bytes))
    }

    @Test fun v2RoundTripAndRejectsInvalidOptionalFlagsOrLengths() {
        val encoded = PortableBackupBundleCodec.encodePlaintext(expected)
        assertEquals(0x42524232, ByteBuffer.wrap(encoded).int)
        assertEquals(expected, PortableBackupBundleCodec.decodePlaintext(encoded))
        val badFlag = encoded.copyOf()
        val fields = ByteBuffer.wrap(encoded)
        badFlag[20 + fields.getInt(4) + fields.getInt(8)] = 2
        assertThrows(IOException::class.java) { PortableBackupBundleCodec.decodePlaintext(badFlag) }
        assertThrows(IOException::class.java) {
            val badLength = encoded.copyOf().also { ByteBuffer.wrap(it).putInt(16, Int.MAX_VALUE) }
            PortableBackupBundleCodec.decodePlaintext(badLength)
        }
        assertThrows(IOException::class.java) { PortableBackupBundleCodec.decodePlaintext(encoded + byteArrayOf(0)) }
    }
    @Test fun absentDocumentCapabilitiesRefuseTheWholeExtendedBackup() {
        assertEquals(baseline, baseline.requireAvailableDocumentSections())
        assertThrows(IOException::class.java) { expected.requireAvailableDocumentSections() }
        assertThrows(IOException::class.java) { expected.requireAvailableDocumentSections(generalSupported = true) }
        assertThrows(IOException::class.java) { expected.requireAvailableDocumentSections(manualMatchesSupported = true) }
        assertEquals(expected, expected.requireAvailableDocumentSections(true, true))
    }

}
