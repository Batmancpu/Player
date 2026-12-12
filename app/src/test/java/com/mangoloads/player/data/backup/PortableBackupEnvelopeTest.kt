package com.mangoloads.player.data.backup

import java.io.ByteArrayInputStream
import java.io.IOException
import java.io.InputStream
import java.nio.ByteBuffer
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test

class PortableBackupEnvelopeTest {
    private val password = "A long test passphrase".toCharArray()
    private val payload = "synthetic portable history payload".encodeToByteArray()

    @Test
    fun decryptsIndependentUtf8Fixture() {
        // Python hashlib PBKDF2 and cryptography AESGCM, with fixed fixture-only salt/IV.
        val hex = "42525042010000001d000102030405060708090a0b0c0d0e0f101112131415161718191a1b" +
            "965ededafc698917b0589adbf4452655df2d42f0aced3223b7a496cdae286800537b612b0bcdaf0f93710748ff"
        val document = hex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val clear = PortableBackupEnvelope.decrypt(document.inputStream(), "cinéma 🎬".toCharArray())
        assertArrayEquals("BRPB interoperability payload".encodeToByteArray(), clear)
    }

    @Test
    fun nonAdvancingProviderAndMalformedPasswordDoNotHangOrDerive() {
        val stalled = object : InputStream() {
            override fun read() = error("Should not read past the incomplete header")
            override fun read(buffer: ByteArray, offset: Int, length: Int) = 0
        }
        assertThrows(IOException::class.java) { PortableBackupEnvelope.decrypt(stalled, password) }
        assertThrows(IOException::class.java) {
            PortableBackupEnvelope.encrypt(payload, charArrayOf(0xD800.toChar()))
        }
    }

    @Test
    fun roundTripUsesFreshRandomnessAndNoClearPayload() {
        val first = PortableBackupEnvelope.encrypt(payload, password)
        val second = PortableBackupEnvelope.encrypt(payload, password)
        assertFalse(first.contentEquals(second))
        assertFalse(first.decodeToString().contains(payload.decodeToString()))
        assertArrayEquals(payload, PortableBackupEnvelope.decrypt(first.inputStream(), password))
        assertArrayEquals(payload, PortableBackupEnvelope.decrypt(second.inputStream(), password))
    }

    @Test
    fun rejectsWrongPasswordAndAuthenticatedHeaderOrPayloadChanges() {
        val envelope = PortableBackupEnvelope.encrypt(payload, password)
        assertThrows(IOException::class.java) {
            PortableBackupEnvelope.decrypt(envelope.inputStream(), "a different password".toCharArray())
        }
        for (offset in listOf(9, 25, 37, envelope.lastIndex)) {
            val modified = envelope.copyOf()
            modified[offset] = (modified[offset].toInt() xor 1).toByte()
            assertThrows(IOException::class.java) {
                PortableBackupEnvelope.decrypt(modified.inputStream(), password)
            }
        }
    }

    @Test
    fun rejectsUnknownVersionSizeBoundsTruncationAndTrailingData() {
        val envelope = PortableBackupEnvelope.encrypt(payload, password)
        val futureVersion = envelope.copyOf().apply { this[4] = 2 }
        val invalidLengths = listOf(Int.MIN_VALUE, 0, PortableBackupEnvelope.MAX_PAYLOAD_BYTES + 1)
            .map { length -> envelope.copyOf().apply { ByteBuffer.wrap(this).putInt(5, length) } }
        for (invalid in invalidLengths + listOf(futureVersion, envelope.copyOf(13), envelope.dropLast(1).toByteArray(), envelope + 0.toByte())) {
            assertThrows(IOException::class.java) {
                PortableBackupEnvelope.decrypt(ByteArrayInputStream(invalid), password)
            }
        }
    }
}
