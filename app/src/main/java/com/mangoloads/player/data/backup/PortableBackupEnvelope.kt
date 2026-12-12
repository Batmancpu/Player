package com.mangoloads.player.data.backup

import java.io.EOFException
import java.io.IOException
import java.io.InputStream
import java.nio.ByteBuffer
import java.security.GeneralSecurityException
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * File framing only. Run on an IO dispatcher, and encode/decode only a typed portable payload.
 * This class neither reads live settings/history nor applies a restore.
 */
internal object PortableBackupEnvelope {
    const val MAX_PAYLOAD_BYTES = 8 * 1024 * 1024
    private const val MAX_PASSWORD_CHARS = 1024
    private const val MAGIC = 0x42525042 // BRPB
    private const val VERSION: Byte = 1
    private const val ITERATIONS = 600_000 // Fixed by framing version, never read from the document.
    private const val KEY_BITS = 256
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val TAG_BYTES = 16
    private const val HEADER_BYTES = 4 + 1 + 4 + SALT_BYTES + IV_BYTES
    private val random = SecureRandom()

    /** Password and payload buffers belong to the caller; clear them after use. */
    @Throws(IOException::class)
    fun encrypt(payload: ByteArray, password: CharArray): ByteArray {
        validatePassword(password)
        if (payload.size !in 1..MAX_PAYLOAD_BYTES) throw IOException("Unsupported backup size")
        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        val iv = ByteArray(IV_BYTES).also(random::nextBytes)
        val header = ByteBuffer.allocate(HEADER_BYTES)
            .putInt(MAGIC).put(VERSION).putInt(payload.size).put(salt).put(iv).array()
        return header + crypt(Cipher.ENCRYPT_MODE, password, salt, iv, header, payload)
    }

    /** Returns no plaintext before the complete document and its header authenticate. */
    @Throws(IOException::class)
    fun decrypt(input: InputStream, password: CharArray): ByteArray {
        validatePassword(password)
        val header = input.readExact(HEADER_BYTES)
        val data = ByteBuffer.wrap(header)
        if (data.int != MAGIC || data.get() != VERSION) throw IOException("Unsupported backup format")
        val length = data.int
        if (length !in 1..MAX_PAYLOAD_BYTES) throw IOException("Unsupported backup size")
        val salt = ByteArray(SALT_BYTES).also { data.get(it) }
        val iv = ByteArray(IV_BYTES).also { data.get(it) }
        val ciphertext = input.readExact(length + TAG_BYTES)
        if (input.read() != -1) throw IOException("Unexpected data after backup")
        return crypt(Cipher.DECRYPT_MODE, password, salt, iv, header, ciphertext)
    }

    private fun InputStream.readExact(length: Int): ByteArray {
        val buffer = ByteArray(length)
        var offset = 0
        while (offset != length) {
            val count = read(buffer, offset, length - offset)
            if (count <= 0) throw EOFException("Incomplete backup")
            offset += count
        }
        return buffer
    }

    private fun validatePassword(password: CharArray) {
        if (password.size !in 1..MAX_PASSWORD_CHARS) throw IOException("Unsupported password length")
        var i = 0
        while (i < password.size) {
            val char = password[i++]
            if (Character.isHighSurrogate(char)) {
                if (i == password.size || !Character.isLowSurrogate(password[i++])) {
                    throw IOException("Invalid backup password text")
                }
            } else if (Character.isLowSurrogate(char)) {
                throw IOException("Invalid backup password text")
            }
        }
    }

    private fun crypt(
        mode: Int,
        password: CharArray,
        salt: ByteArray,
        iv: ByteArray,
        header: ByteArray,
        bytes: ByteArray,
    ): ByteArray {
        try {
            val spec = PBEKeySpec(password, salt, ITERATIONS, KEY_BITS)
            val material = try {
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            } finally {
                spec.clearPassword()
            }
            try {
                return Cipher.getInstance("AES/GCM/NoPadding").run {
                    init(mode, SecretKeySpec(material, "AES"), GCMParameterSpec(TAG_BYTES * 8, iv))
                    updateAAD(header)
                    doFinal(bytes)
                }
            } finally {
                material.fill(0)
            }
        } catch (_: GeneralSecurityException) {
            if (mode == Cipher.DECRYPT_MODE) throw IOException("Cannot authenticate backup")
            throw IOException("Cannot encrypt backup")
        }
    }
}
