package com.mangoloads.player.ui.library

import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.zip.GZIPOutputStream

class ImdbRatingsTest {
    private fun gzip(text: String): ByteArray {
        val out = ByteArrayOutputStream()
        GZIPOutputStream(out).use { it.write(text.toByteArray()) }
        return out.toByteArray()
    }
    private val header = "tconst\taverageRating\tnumVotes\n"
    private fun parse(bytes: ByteArray) = parseImdbRatings(ByteArrayInputStream(bytes), setOf("tt1234567"))
    private fun rejects(bytes: ByteArray) {
        try { parse(bytes); fail("Expected invalid ratings") } catch (_: IOException) { }
    }
    @Test fun matchesExactIdentityAndRetainsVotes() {
        val map = parse(gzip(header + "tt1234567\t8.4\t12345\ntt7654321\t9.1\t4\n"))
        assertEquals(mapOf("tt1234567" to ImdbRating(84, 12345)), map)
    }
    @Test fun rejectsCorruptionAndConflicts() {
        val good = gzip(header + "tt1234567\t8.4\t12345\n")
        rejects(good.copyOf(good.size - 4))
        val corrupt = good.copyOf().also { it[it.lastIndex - 7] = (it[it.lastIndex - 7].toInt() xor 1).toByte() }
        rejects(corrupt)
        for (row in listOf("tt1234567\t8.4\t1\ntt1234567\t8.5\t1", "tt1234567\t8.44\t1",
            "tt1234567\t8.4\t99999999999999999999", "<html>error</html>", "tt1234567\t8.4\t1" + "0".repeat(300))) {
            rejects(gzip(header + row + "\n"))
        }
        rejects(gzip("<html>error</html>"))
    }
    @Test fun streamingPreservesLeadingZerosAndRejectsEmptyUsableRows() {
        val seen = mutableListOf<Pair<String, ImdbRating>>()
        val count = streamImdbRatings(ByteArrayInputStream(gzip(header + "tt0001234\t1.0\t0\n"))) { id, rating ->
            seen.add(id to rating)
        }
        assertEquals(1L, count)
        assertEquals(listOf("tt0001234" to ImdbRating(10, 0)), seen)
        rejects(gzip(header + "tt1234567\t\\N\t12\n"))
    }
    @Test fun missingFieldsAreUnavailable() {
        assertTrue(parse(gzip(header + "tt1234567\t\\N\t12\ntt7654321\t7.1\t3\n")).isEmpty())
    }
}
