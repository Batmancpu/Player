package com.mangoloads.player.data.backup

import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

/**
 * Explicit export to a newly created document only. Authenticate on later import and
 * require bounded readback of the exact encrypted bytes before reporting export success.
 */
internal fun exportCaptionBackup(
    settings: PortableCaptions,
    password: CharArray,
    createOutput: () -> OutputStream,
    openReadback: () -> InputStream,
) {
    val payload = PortableCaptionCodec.encode(settings)
    val encrypted = try {
        PortableBackupEnvelope.encrypt(payload, password)
    } finally {
        payload.fill(0)
    }
    createOutput().use { it.write(encrypted) }
    openReadback().use { input ->
        // Caption payload is fixed-width; never read more than written bytes plus one.
        for (expected in encrypted) {
            if (input.read() != (expected.toInt() and 0xff)) throw IOException("Backup readback did not match")
        }
        if (input.read() != -1) throw IOException("Unexpected data after backup export")
    }
}
