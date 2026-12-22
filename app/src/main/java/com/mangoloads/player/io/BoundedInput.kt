package com.mangoloads.player.io

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream

/** Reads one byte past the limit to distinguish a full document from an oversized one. */
internal fun InputStream.readSmallDocument(limit: Int): ByteArray {
    require(limit in 0 until Int.MAX_VALUE) { "Invalid document size limit" }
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
    throw IOException("Document exceeds the size limit")
}

/** Bound decoded HTTP response bytes without allocating the full limit for small replies. */
internal fun InputStream.readBoundedUtf8(limit: Int): String {
    require(limit >= 0)
    val buffer = ByteArray(8 * 1024)
    val output = ByteArrayOutputStream(minOf(limit, buffer.size))
    var remaining = limit
    while (true) {
        val requested = minOf(buffer.size.toLong(), remaining.toLong() + 1L).toInt()
        val count = read(buffer, 0, requested)
        when {
            count < 0 -> return output.toString(Charsets.UTF_8.name())
            count == 0 -> {
                val byte = read()
                if (byte < 0) return output.toString(Charsets.UTF_8.name())
                if (remaining == 0) throw IOException("Metadata response exceeds the size limit")
                output.write(byte)
                remaining--
            }
            count > remaining -> throw IOException("Metadata response exceeds the size limit")
            else -> {
                output.write(buffer, 0, count)
                remaining -= count
            }
        }
    }
}
