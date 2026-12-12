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
    writeAndVerifyEncryptedBackup(encrypted, createOutput, openReadback)
}

internal fun writeAndVerifyEncryptedBackup(
    encrypted: ByteArray,
    createOutput: () -> OutputStream,
    openReadback: () -> InputStream,
) {
    createOutput().use { it.write(encrypted) }
    openReadback().use { input ->
        val buffer = ByteArray(minOf(encrypted.size.coerceAtLeast(1), 8 * 1_024))
        var offset = 0
        while (offset < encrypted.size) {
            val count = input.read(buffer, 0, minOf(buffer.size, encrypted.size - offset))
            if (count <= 0) throw IOException("Backup readback did not match")
            for (i in 0 until count) {
                if (buffer[i] != encrypted[offset + i]) throw IOException("Backup readback did not match")
            }
            offset += count
        }
        if (input.read() != -1) throw IOException("Unexpected data after backup export")
    }
}
