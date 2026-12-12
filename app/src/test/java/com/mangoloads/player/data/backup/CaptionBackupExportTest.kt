package com.mangoloads.player.data.backup

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CaptionBackupExportTest {
    private val password = "synthetic caption test phrase".toCharArray()
    private val value = PortableCaptions(.0533f, .08f, 200, PortableCaptionStyle.SYSTEM)

    @Test fun exportedDocumentReopensThroughTheImporter() {
        val out = ByteArrayOutputStream()
        exportCaptionBackup(value, password, { out }, { out.toByteArray().inputStream() })
        val preview = previewCaptionBackup(out.toByteArray().inputStream(), password) { value.copy(delayMs = 0) }
        assertEquals(value, preview.incoming)
        assertEquals(setOf(CaptionBackupField.DELAY), preview.changedFields)
    }

    @Test fun truncationMutationAndLeftoverBytesDoNotReportSuccess() {
        val mutations: List<(ByteArray) -> ByteArray> = listOf(
            { it.copyOf(it.size - 1) },
            { it.copyOf().apply { this[lastIndex] = (this[lastIndex].toInt() xor 1).toByte() } },
            { it + 0.toByte() },
        )
        for (mutate in mutations) {
            val out = ByteArrayOutputStream()
            assertThrows(IOException::class.java) {
                exportCaptionBackup(value, password, { out }, { mutate(out.toByteArray()).inputStream() })
            }
        }
    }

    @Test fun boundedReadbackSupportsPartialReadsWithoutSingleByteScanning() {
        val bytes = ByteArray(22_000) { (it % 251).toByte() }
        val out = ByteArrayOutputStream()
        var singleReads = 0
        val input = object : ByteArrayInputStream(bytes) {
            override fun read(buffer: ByteArray, offset: Int, length: Int): Int =
                super.read(buffer, offset, minOf(length, 701))
            override fun read(): Int {
                singleReads++
                return super.read()
            }
        }
        writeAndVerifyEncryptedBackup(bytes, { out }, { input })
        org.junit.Assert.assertArrayEquals(bytes, out.toByteArray())
        assertEquals(1, singleReads) // Only the trailing-byte check is scalar.
    }

    @Test fun invalidPasswordNeverCreatesOrOpensAnOutput() {
        assertThrows(IOException::class.java) {
            exportCaptionBackup(value, charArrayOf(), { error("Unexpected write") }, { error("Unexpected readback") })
        }
    }
}
