package com.mangoloads.player.data.backup

import org.junit.Assert.assertArrayEquals
import org.junit.Test

class PortableBackupEnvelopeAndroidTest {
    // Three 600k-round derivations share the hosted Android CPU during a full shard.
    // This is interoperability, not a test of the emulator's CPU speed.
    @Test(timeout = 60_000)
    fun androidProviderReadsIndependentUtf8Document() {
        // Produced with Python hashlib and cryptography, not Android's JCA provider.
        val hex = "42525042010000001d000102030405060708090a0b0c0d0e0f101112131415161718191a1b" +
            "965ededafc698917b0589adbf4452655df2d42f0aced3223b7a496cdae286800537b612b0bcdaf0f93710748ff"
        val document = hex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val password = "cinéma 🎬".toCharArray()
        val payload = "BRPB interoperability payload".encodeToByteArray()
        try {
            assertArrayEquals(payload, PortableBackupEnvelope.decrypt(document.inputStream(), password))
            val fresh = PortableBackupEnvelope.encrypt(payload, password)
            assertArrayEquals(payload, PortableBackupEnvelope.decrypt(fresh.inputStream(), password))
        } finally {
            password.fill(0.toChar())
            payload.fill(0)
        }
    }
}
