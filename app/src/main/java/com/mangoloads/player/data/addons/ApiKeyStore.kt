package com.mangoloads.player.data.addons

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import java.io.File
import java.io.FileNotFoundException
import java.nio.ByteBuffer
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * On-device encrypted storage for user-supplied metadata provider API keys and preferences.
 * Keys are encrypted with an Android Keystore AES-256-GCM key and stored in noBackupFilesDir.
 * Never logs or exposes keys in toString().
 */
internal data class AddonConfig(
    val cinemetaEnabled: Boolean = true,
    val tvmazeEnabled: Boolean = true,
    val tmdbKey: String = "",
    val tmdbEnabled: Boolean = false,
    val fanartPersonalKey: String = "",
    val fanartProjectKey: String = "",
    val fanartEnabled: Boolean = true,
    val mdblistKey: String = "",
    val mdblistEnabled: Boolean = true,
    val traktKey: String = "",
    val traktEnabled: Boolean = false,
    val omdbKey: String = "",
    val omdbEnabled: Boolean = true,
    val subdlKey: String = "",
    val subdlEnabled: Boolean = true,
    val wikipediaEnabled: Boolean = true,
    val trailersAutoplayEnabled: Boolean = true,
    val trailersWifiOnly: Boolean = false,
    val offlineLocalPreviewEnabled: Boolean = false,
) {
    val isTmdbJwt: Boolean
        get() = tmdbKey.trim().let { it.startsWith("eyJ") && it.length > 60 }

    val hasTmdb: Boolean
        get() = tmdbEnabled && tmdbKey.isNotBlank()

    val hasFanart: Boolean
        get() = fanartEnabled && fanartPersonalKey.isNotBlank()

    val hasMdblist: Boolean
        get() = mdblistEnabled && mdblistKey.isNotBlank()

    val hasTrakt: Boolean
        get() = traktEnabled && traktKey.isNotBlank()

    val hasOmdb: Boolean
        get() = omdbEnabled && omdbKey.isNotBlank()

    val hasSubdl: Boolean
        get() = subdlEnabled && subdlKey.isNotBlank()

    fun toJson(includeKeys: Boolean): JSONObject = JSONObject().apply {
        put("cinemetaEnabled", cinemetaEnabled)
        put("tvmazeEnabled", tvmazeEnabled)
        put("tmdbEnabled", tmdbEnabled)
        put("fanartEnabled", fanartEnabled)
        put("mdblistEnabled", mdblistEnabled)
        put("traktEnabled", traktEnabled)
        put("omdbEnabled", omdbEnabled)
        put("subdlEnabled", subdlEnabled)
        put("wikipediaEnabled", wikipediaEnabled)
        put("trailersAutoplayEnabled", trailersAutoplayEnabled)
        put("trailersWifiOnly", trailersWifiOnly)
        put("offlineLocalPreviewEnabled", offlineLocalPreviewEnabled)
        if (includeKeys) {
            put("tmdbKey", tmdbKey)
            put("fanartPersonalKey", fanartPersonalKey)
            put("fanartProjectKey", fanartProjectKey)
            put("mdblistKey", mdblistKey)
            put("traktKey", traktKey)
            put("omdbKey", omdbKey)
            put("subdlKey", subdlKey)
        }
    }

    override fun toString(): String = "AddonConfig(keys=redacted, wiki=$wikipediaEnabled)"

    companion object {
        fun fromJson(json: JSONObject, existing: AddonConfig = AddonConfig()): AddonConfig = AddonConfig(
            cinemetaEnabled = json.optBoolean("cinemetaEnabled", existing.cinemetaEnabled),
            tvmazeEnabled = json.optBoolean("tvmazeEnabled", existing.tvmazeEnabled),
            tmdbKey = json.optString("tmdbKey", existing.tmdbKey).trim(),
            tmdbEnabled = json.optBoolean("tmdbEnabled", existing.tmdbEnabled),
            fanartPersonalKey = json.optString("fanartPersonalKey", existing.fanartPersonalKey).trim(),
            fanartProjectKey = json.optString("fanartProjectKey", existing.fanartProjectKey).trim(),
            fanartEnabled = json.optBoolean("fanartEnabled", existing.fanartEnabled),
            mdblistKey = json.optString("mdblistKey", existing.mdblistKey).trim(),
            mdblistEnabled = json.optBoolean("mdblistEnabled", existing.mdblistEnabled),
            traktKey = json.optString("traktKey", existing.traktKey).trim(),
            traktEnabled = json.optBoolean("traktEnabled", existing.traktEnabled),
            omdbKey = json.optString("omdbKey", existing.omdbKey).trim(),
            omdbEnabled = json.optBoolean("omdbEnabled", existing.omdbEnabled),
            subdlKey = json.optString("subdlKey", existing.subdlKey).trim(),
            subdlEnabled = json.optBoolean("subdlEnabled", existing.subdlEnabled),
            wikipediaEnabled = json.optBoolean("wikipediaEnabled", existing.wikipediaEnabled),
            trailersAutoplayEnabled = json.optBoolean("trailersAutoplayEnabled", existing.trailersAutoplayEnabled),
            trailersWifiOnly = json.optBoolean("trailersWifiOnly", existing.trailersWifiOnly),
            offlineLocalPreviewEnabled = json.optBoolean("offlineLocalPreviewEnabled", existing.offlineLocalPreviewEnabled),
        )
    }
}

internal enum class AddonConnectionState {
    NOT_CONFIGURED,
    CONNECTED,
    INVALID_KEY,
    TESTING,
}

internal object ApiKeyStore {
    private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    private const val KEY_ALIAS = "brrPlayer.addons.vault.v1"
    private const val FILE_NAME = "addons_vault.bin"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val MAGIC = 0x41444E31 // "ADN1"
    private const val NONCE_BYTES = 12
    private const val TAG_BITS = 128

    private val mutex = Mutex()
    private val _config = MutableStateFlow(AddonConfig())
    val config: StateFlow<AddonConfig> = _config.asStateFlow()

    @Volatile
    private var loaded = false

    suspend fun load(context: Context): AddonConfig = withContext(Dispatchers.IO) {
        mutex.withLock {
            val loadedConfig = readInternal(context.applicationContext)
            _config.value = loadedConfig
            loaded = true
            loadedConfig
        }
    }

    suspend fun update(context: Context, transform: (AddonConfig) -> AddonConfig): AddonConfig =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val base = if (loaded) _config.value else readInternal(context.applicationContext)
                val updated = transform(base)
                writeInternal(context.applicationContext, updated)
                _config.value = updated
                loaded = true
                updated
            }
        }

    suspend fun save(context: Context, newConfig: AddonConfig) = update(context) { newConfig }

    fun snapshot(): AddonConfig = _config.value

    private fun vaultFile(context: Context): AtomicFile =
        AtomicFile(File(context.noBackupFilesDir, FILE_NAME))

    private fun readInternal(context: Context): AddonConfig {
        val file = vaultFile(context)
        val raw = try {
            file.openRead().use { it.readBytes() }
        } catch (_: FileNotFoundException) {
            return AddonConfig()
        } catch (_: Throwable) {
            return AddonConfig()
        }
        return try {
            if (raw.size < 4 + NONCE_BYTES + 16) return AddonConfig()
            val buf = ByteBuffer.wrap(raw)
            if (buf.int != MAGIC) return AddonConfig()
            val nonce = ByteArray(NONCE_BYTES).also { buf.get(it) }
            val ciphertext = ByteArray(buf.remaining()).also { buf.get(it) }
            val key = getOrCreateKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, nonce))
            val plaintext = cipher.doFinal(ciphertext)
            val json = JSONObject(String(plaintext, Charsets.UTF_8))
            plaintext.fill(0)
            AddonConfig.fromJson(json)
        } catch (_: Throwable) {
            AddonConfig()
        }
    }

    private fun writeInternal(context: Context, config: AddonConfig) {
        val plaintext = config.toJson(includeKeys = true).toString().toByteArray(Charsets.UTF_8)
        try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
            val nonce = cipher.iv
            val ciphertext = cipher.doFinal(plaintext)
            val payload = ByteBuffer.allocate(4 + nonce.size + ciphertext.size)
                .putInt(MAGIC)
                .put(nonce)
                .put(ciphertext)
                .array()
            val file = vaultFile(context)
            val out = file.startWrite()
            try {
                out.write(payload)
                out.fd.sync()
                file.finishWrite(out)
            } catch (e: Throwable) {
                file.failWrite(out)
                throw e
            }
        } finally {
            plaintext.fill(0)
        }
    }

    private fun getOrCreateKey(): SecretKey {
        val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existing = ks.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        return generator.generateKey()
    }
}
