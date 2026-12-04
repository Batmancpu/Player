package com.mangoloads.player.io

import java.io.InputStream

/** Reads one byte past the limit to distinguish a full document from an oversized one. */
internal fun InputStream.readSmallDocument(limit: Int): ByteArray {
    val buffer = ByteArray(limit + 1)
    var offset = 0
    while (offset < buffer.size) {
        val count = read(buffer, offset, buffer.size - offset)
        if (count < 0) return buffer.copyOf(offset)
        if (count == 0) {
            val byte = read()
            if (byte < 0) return buffer.copyOf(offset)
            buffer[offset++] = byte.toByte()
        } else {
            offset += count
        }
    }
    throw java.io.IOException("Document exceeds the size limit")
}
