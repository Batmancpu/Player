package com.mangoloads.player.ui.privacy

import java.io.ByteArrayInputStream
import org.junit.Assert.*
import org.junit.Test

class NativeExitSummaryTest {
    private fun varint(value: Long): ByteArray {
        var n = value
        val out = ArrayList<Byte>()
        while (n >= 128) {
            out.add(((n and 127) or 128).toByte())
            n = n ushr 7
        }
        out.add(n.toByte())
        return out.toByteArray()
    }
    private fun number(field: Int, value: Long) = varint(field.toLong() shl 3) + varint(value)
    private fun bytes(field: Int, value: ByteArray) =
        varint((field.toLong() shl 3) or 2) + varint(value.size.toLong()) + value
    private fun string(field: Int, value: String) = bytes(field, value.toByteArray())
    private fun parse(data: ByteArray) = parseNativeExitSummary(ByteArrayInputStream(data))
    private fun frame(module: String, build: String, pc: Long) =
        number(1, pc) + number(2, 0x123456) + string(6, module) + string(8, build)
    private fun thread(id: Long, frames: ByteArray) = bytes(16, number(1, id) + bytes(2, number(1, id) + frames))

    @Test fun selectsOnlyCrashThreadAndAllowlistedRelativeFrames() {
        val trace = number(5, 10) + number(6, 11) + bytes(10, number(1, 11)) +
            thread(10, bytes(4, frame("libavcodec.so", "abcdef12", 1))) +
            thread(11, bytes(4, frame("/private/path/libavformat.so", "ABCDEF1234", 42)) +
                bytes(4, frame("/private/secret.so", "abcdef12", 33)) +
                bytes(4, frame("libc.so", "token:secret", 44)))
        assertEquals(NativeExitSummary(11, listOf(NativeExitFrame("libavformat.so", "abcdef1234", 42))), parse(trace))
    }

    @Test fun rejectsIncompleteOversizedAndMalformedTraces() {
        assertNull(parse(byteArrayOf(0x52, 0x05, 0x08)))
        assertNull(parse(ByteArray(2 * 1024 * 1024 + 1)))
        assertNull(parse(byteArrayOf(0x0f)))
        assertNull(parse(byteArrayOf(0x80.toByte())))
        assertNull(parse(number(5, 1) + number(6, 2) + thread(1, bytes(4, frame("libc.so", "abcdef12", 1)))))
    }

    @Test fun allowsWaterLiquidMenuSdfNativeLibrary() {
        val trace = number(5, 10) + number(6, 11) + bytes(10, number(1, 11)) +
            thread(11, bytes(4, frame("/data/app/lib/arm64/libglasmio_liquid_menu_sdf.so", "0123abcd", 77)))
        assertEquals(
            NativeExitSummary(11, listOf(NativeExitFrame("libglasmio_liquid_menu_sdf.so", "0123abcd", 77))),
            parse(trace),
        )
    }
}
