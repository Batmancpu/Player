package com.mangoloads.player.io

import java.io.ByteArrayInputStream
import java.io.IOException
import java.io.InputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BoundedMetadataInputTest {
    @Test fun utf8UsesActualBytesRatherThanCharacterCount() {
        val text = "Titles · 日本語 🎬"
        val bytes = text.toByteArray(Charsets.UTF_8)
        assertEquals(text, bytes.inputStream().readBoundedUtf8(bytes.size))
        assertThrows(IOException::class.java) { bytes.inputStream().readBoundedUtf8(bytes.size - 1) }
    }

    @Test fun oversizedBodyReadsOnlyOneByteBeyondTheLimit() {
        val stream = ByteArrayInputStream(ByteArray(20_000))
        assertThrows(IOException::class.java) { stream.readBoundedUtf8(9_000) }
        assertEquals(10_999, stream.available())
    }

    @Test fun retriesZeroByteBulkReadsAndDistinguishesEmptyFromOversized() {
        val stream = object : InputStream() {
            private val source = "abc".byteInputStream()
            override fun read(): Int = source.read()
            override fun read(bytes: ByteArray, offset: Int, length: Int): Int = 0
        }
        assertEquals("abc", stream.readBoundedUtf8(3))
        assertEquals("", ByteArray(0).inputStream().readBoundedUtf8(0))
        assertThrows(IOException::class.java) { "x".byteInputStream().readBoundedUtf8(0) }
    }
}
