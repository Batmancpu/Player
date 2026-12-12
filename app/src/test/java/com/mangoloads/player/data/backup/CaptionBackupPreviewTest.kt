package com.mangoloads.player.data.backup

import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CaptionBackupPreviewTest {
    private val password = "test-only backup phrase".toCharArray()
    private val current = PortableCaptions(.0533f, .08f, 0, PortableCaptionStyle.SYSTEM)

    @Test fun validDocumentShowsExactlyTheChangedFields() {
        val incoming = current.copy(style = PortableCaptionStyle.OUTLINE, delayMs = -300)
        val file = PortableBackupEnvelope.encrypt(PortableCaptionCodec.encode(incoming), password)
        var reads = 0
        val preview = previewCaptionBackup(file.inputStream(), password) {
            reads++
            current
        }
        assertEquals(1, reads)
        assertEquals(current, preview.current)
        assertEquals(incoming, preview.incoming)
        assertEquals(setOf(CaptionBackupField.STYLE, CaptionBackupField.DELAY), preview.changedFields)
    }

    @Test fun wrongPasswordAndAuthenticatedButInvalidDataDoNotAccessLiveSettings() {
        val valid = PortableBackupEnvelope.encrypt(PortableCaptionCodec.encode(current), password)
        val unsupported = PortableBackupEnvelope.encrypt(byteArrayOf(1, 2, 3), password)
        assertThrows(IOException::class.java) {
            previewCaptionBackup(valid.inputStream(), "incorrect password".toCharArray()) {
                error("Wrong password must not access live settings")
            }
        }
        assertThrows(IOException::class.java) {
            previewCaptionBackup(unsupported.inputStream(), password) {
                error("Malformed plaintext must not access live settings")
            }
        }
    }
}
