package com.mangoloads.player.ui.glass

import android.content.Context
import com.mangoloads.player.data.CaptionPreferenceBounds
import com.mangoloads.player.data.PlaybackSpeedDefaults
import com.mangoloads.player.ui.player.PlaybackFraming
import com.mangoloads.player.ui.player.DoubleTapSeekDirection
import com.mangoloads.player.ui.player.DoubleTapSeekSteps
import com.mangoloads.player.ui.player.PlaybackDecoderRecovery
import com.mangoloads.player.ui.player.PlaybackTitleScope
import com.mangoloads.player.ui.player.PreferredTrackLanguage
import com.mangoloads.player.ui.player.StoredTrackType
import com.mangoloads.player.ui.player.ScopedCaptionAppearance
import com.mangoloads.player.ui.player.resolveCaptionAppearance
import com.mangoloads.player.ui.player.VerifiedTrackPreference
import com.mangoloads.player.ui.player.WatchEditionIdentity
import com.mangoloads.player.data.backup.PortableCaptions
import com.mangoloads.player.data.backup.PortableCaptionStyle
import com.mangoloads.player.data.backup.PortableGeneralSettings
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Local visual preferences only; these are not metadata or media-library settings. */
internal class PlayerUiSettingsStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun glassEnabled(): Boolean = try {
        preferences.getBoolean(GLASS_ENABLED_KEY, true)
    } catch (_: ClassCastException) {
        // Render safely without altering an unreadable stored value. Backups reject it.
        true
    }

    /** Called off main inside the same transaction gate as restore. */
    internal fun commitPortableGeneral(general: PortableGeneralSettings) {
        val committed = preferences.edit().putBoolean(GLASS_ENABLED_KEY, general.glassEnabled).commit()
        if (!committed || readPortableGeneral() != general) {
            throw IOException("Restored interface setting was not committed")
        }
    }

    internal fun readPortableGeneral(): PortableGeneralSettings =
        readPortableGeneral(preferences.all)

    private fun readPortableGeneral(snapshot: Map<String, *>): PortableGeneralSettings =
        PortableGeneralSettings(
            (snapshot[GLASS_ENABLED_KEY] ?: true) as? Boolean
                ?: throw IOException("Unsupported current interface setting"),
        )

    // An explicit online privacy choice, not a portable appearance preference.
    fun onlineTrailerPreviewsEnabled(): Boolean = preferences.all["online_trailer_previews_v1"] == true

    fun saveOnlineTrailerPreviews(enabled: Boolean) {
        preferences.edit().putBoolean("online_trailer_previews_v1", enabled).apply()
    }

    fun appearance(): PlayerAppearance = preferences.getString("appearance_v1", null)
        ?.let(PlayerAppearance::decode) ?: PlayerAppearance()

    fun setAppearance(appearance: PlayerAppearance) {
        preferences.edit().putString("appearance_v1", appearance.encode()).apply()
    }

    fun namedAppearances(): Map<String, PlayerAppearance> =
        preferences.all.mapNotNull { (key, value) ->
            if (!key.startsWith(PRESET_PREFIX) || value !is String) return@mapNotNull null
            PlayerAppearance.decode(value)?.let { key.removePrefix(PRESET_PREFIX) to it }
        }.toMap().toSortedMap(String.CASE_INSENSITIVE_ORDER)

    fun saveAppearance(name: String, appearance: PlayerAppearance, previousName: String? = null) {
        val edit = preferences.edit()
        previousName?.let { edit.remove(PRESET_PREFIX + it) }
        edit.putString(PRESET_PREFIX + name, appearance.encode()).apply()
    }

    fun removeAppearance(name: String) {
        preferences.edit().remove(PRESET_PREFIX + name).apply()
    }

    fun doubleTapSeekSteps(): DoubleTapSeekSteps {
        fun read(field: String): Int? = try {
            preferences.getInt(field, DoubleTapSeekSteps.FACTORY_SECONDS)
        } catch (_: ClassCastException) {
            null
        }
        return DoubleTapSeekSteps(read("double_tap_seek_back_v1"), read("double_tap_seek_forward_v1"))
    }

    suspend fun saveDoubleTapSeekStep(direction: DoubleTapSeekDirection, seconds: Int): Boolean =
        withContext(Dispatchers.IO) {
            if (!DoubleTapSeekSteps.isSupported(seconds)) return@withContext false
            val key = if (direction == DoubleTapSeekDirection.BACK) "double_tap_seek_back_v1" else "double_tap_seek_forward_v1"
            val edit = preferences.edit()
            if (seconds == DoubleTapSeekSteps.FACTORY_SECONDS) edit.remove(key) else edit.putInt(key, seconds)
            edit.commit()
        }

    fun autoplayVerifiedEpisodes(): Boolean = try {
        preferences.getBoolean(AUTOPLAY_VERIFIED_EPISODES_KEY, false)
    } catch (_: ClassCastException) {
        false
    }

    suspend fun saveAutoplayVerifiedEpisodes(enabled: Boolean): Boolean = withContext(Dispatchers.IO) {
        val edit = preferences.edit()
        if (enabled) edit.putBoolean(AUTOPLAY_VERIFIED_EPISODES_KEY, true)
        else edit.remove(AUTOPLAY_VERIFIED_EPISODES_KEY)
        edit.commit()
    }

    fun defaultPlaybackSpeed(): Float = try {
        PlaybackSpeedDefaults.read(preferences.getFloat(PLAYBACK_SPEED_DEFAULT_KEY, PlaybackSpeedDefaults.FACTORY))
    } catch (_: ClassCastException) {
        PlaybackSpeedDefaults.FACTORY
    }

    /** Only the explicit default action calls this. Removing it does not touch other settings. */
    suspend fun saveDefaultPlaybackSpeed(speed: Float): Boolean = withContext(Dispatchers.IO) {
        if (!PlaybackSpeedDefaults.isSupported(speed)) return@withContext false
        val editor = preferences.edit()
        if (speed == PlaybackSpeedDefaults.FACTORY) editor.remove(PLAYBACK_SPEED_DEFAULT_KEY)
        else editor.putFloat(PLAYBACK_SPEED_DEFAULT_KEY, speed)
        editor.commit()
    }

    fun editionPlaybackSpeed(edition: WatchEditionIdentity): Float? = readScopedSpeed(editionSpeedKey(edition))
    fun titlePlaybackSpeed(title: PlaybackTitleScope): Float? = readScopedSpeed(TITLE_SPEED_PREFIX + title.key)

    private fun readScopedSpeed(key: String): Float? = try {
        preferences.getFloat(key, Float.NaN).takeIf(PlaybackSpeedDefaults::isSupported)
    } catch (_: ClassCastException) {
        null
    }

    /** A scoped 1× is a real override. Only an explicit reset inherits the broader setting. */
    suspend fun saveEditionPlaybackSpeed(edition: WatchEditionIdentity, speed: Float?): Boolean =
        saveScopedSpeed(editionSpeedKey(edition), EDITION_SPEED_PREFIX, MAX_EDITION_SETTING_ENTRIES, speed)

    suspend fun saveTitlePlaybackSpeed(title: PlaybackTitleScope, speed: Float?): Boolean =
        saveScopedSpeed(TITLE_SPEED_PREFIX + title.key, TITLE_SPEED_PREFIX, MAX_TITLE_SETTING_ENTRIES, speed)

    private suspend fun saveScopedSpeed(key: String, prefix: String, cap: Int, speed: Float?): Boolean =
        withContext(Dispatchers.IO) {
            if (speed != null && !PlaybackSpeedDefaults.isSupported(speed)) return@withContext false
            scopedPreferenceWrites.withLock {
                if (speed != null && !preferences.contains(key) &&
                    preferences.all.keys.count { it.startsWith(prefix) } >= cap
                ) return@withLock false
                val editor = preferences.edit()
                if (speed == null) editor.remove(key) else editor.putFloat(key, speed)
                editor.commit()
            }
        }

    private fun editionSpeedKey(edition: WatchEditionIdentity) =
        EDITION_SPEED_PREFIX + edition.cacheBindingToken()

    fun editionTrackPreference(edition: WatchEditionIdentity, type: StoredTrackType): VerifiedTrackPreference? =
        try { VerifiedTrackPreference.read(preferences.getString(trackPreferenceKey(edition, type), null), type) }
        catch (_: ClassCastException) { null }

    suspend fun saveEditionTrackPreference(
        edition: WatchEditionIdentity, type: StoredTrackType, choice: VerifiedTrackPreference?,
    ): Boolean = withContext(Dispatchers.IO) {
        if (choice == VerifiedTrackPreference.Off && type != StoredTrackType.SUBTITLES) return@withContext false
        scopedPreferenceWrites.withLock {
            val key = trackPreferenceKey(edition, type)
            if (choice != null && !preferences.contains(key) &&
                preferences.all.keys.count { it.startsWith(EDITION_TRACK_PREFIX) } >= MAX_EDITION_TRACKS
            ) return@withLock false
            val editor = preferences.edit()
            if (choice == null) editor.remove(key) else editor.putString(key, choice.encode())
            editor.commit()
        }
    }

    /** Explicit choices survive closing the player. Capture only typed and opaque values. */
    fun queueEditionTrackPreference(
        edition: WatchEditionIdentity, type: StoredTrackType, choice: VerifiedTrackPreference?,
    ): Deferred<Boolean> = editionChoiceWriter.async(start = CoroutineStart.UNDISPATCHED) {
        editionChoiceWrites.withLock { saveEditionTrackPreference(edition, type, choice) }
    }

    fun queueEditionCaptionDelay(edition: WatchEditionIdentity, delayMs: Int): Deferred<Boolean> =
        editionChoiceWriter.async(start = CoroutineStart.UNDISPATCHED) {
            editionChoiceWrites.withLock {
                saveEditionCaptionAppearance(edition, ScopedCaptionAppearance(delayMs = delayMs))
            }
        }

    /** A freshly opened edition should not race the preceding tap or drag's accepted write. */
    suspend fun settleExplicitEditionPreferences() { editionChoiceWrites.withLock { } }

    private fun trackPreferenceKey(edition: WatchEditionIdentity, type: StoredTrackType): String =
        "$EDITION_TRACK_PREFIX${type.name}:${edition.cacheBindingToken()}"

    fun defaultAudioLanguage(): PreferredTrackLanguage? = defaultTrackLanguage(StoredTrackType.AUDIO)

    fun titleAudioLanguage(title: PlaybackTitleScope): PreferredTrackLanguage? =
        titleTrackLanguage(title, StoredTrackType.AUDIO)

    fun defaultTrackLanguage(type: StoredTrackType): PreferredTrackLanguage? =
        readTrackLanguage(if (type == StoredTrackType.AUDIO) AUDIO_LANGUAGE_DEFAULT_KEY else SUBTITLE_LANGUAGE_DEFAULT_KEY)

    fun titleTrackLanguage(title: PlaybackTitleScope, type: StoredTrackType): PreferredTrackLanguage? =
        readTrackLanguage(titleLanguagePrefix(type) + title.key)

    private fun titleLanguagePrefix(type: StoredTrackType): String =
        if (type == StoredTrackType.AUDIO) TITLE_AUDIO_LANGUAGE_PREFIX else TITLE_SUBTITLE_LANGUAGE_PREFIX

    private fun readTrackLanguage(key: String): PreferredTrackLanguage? = try {
        PreferredTrackLanguage.read(preferences.getString(key, null))
    } catch (_: ClassCastException) {
        null
    }

    suspend fun saveDefaultAudioLanguage(language: PreferredTrackLanguage?): Boolean =
        saveDefaultTrackLanguage(StoredTrackType.AUDIO, language)

    suspend fun saveTitleAudioLanguage(title: PlaybackTitleScope, language: PreferredTrackLanguage?): Boolean =
        saveTitleTrackLanguage(title, StoredTrackType.AUDIO, language)

    suspend fun saveDefaultTrackLanguage(type: StoredTrackType, language: PreferredTrackLanguage?): Boolean =
        saveTrackLanguage(
            if (type == StoredTrackType.AUDIO) AUDIO_LANGUAGE_DEFAULT_KEY else SUBTITLE_LANGUAGE_DEFAULT_KEY,
            null, language,
        )

    suspend fun saveTitleTrackLanguage(title: PlaybackTitleScope, type: StoredTrackType, language: PreferredTrackLanguage?): Boolean =
        saveTrackLanguage(titleLanguagePrefix(type) + title.key, titleLanguagePrefix(type), language)

    private suspend fun saveTrackLanguage(key: String, prefix: String?, language: PreferredTrackLanguage?): Boolean =
        withContext(Dispatchers.IO) {
            scopedPreferenceWrites.withLock {
                if (prefix != null && language != null && !preferences.contains(key) &&
                    preferences.all.keys.count { it.startsWith(prefix) } >= MAX_TITLE_SETTING_ENTRIES
                ) return@withLock false
                val editor = preferences.edit()
                if (language == null) editor.remove(key) else editor.putString(key, language.tag)
                editor.commit()
            }
        }

    fun defaultDecoderRecovery(): PlaybackDecoderRecovery? = readDecoderRecovery(DECODER_RECOVERY_DEFAULT_KEY)

    fun titleDecoderRecovery(title: PlaybackTitleScope): PlaybackDecoderRecovery? =
        readDecoderRecovery(TITLE_DECODER_RECOVERY_PREFIX + title.key)

    fun editionDecoderRecovery(edition: WatchEditionIdentity): PlaybackDecoderRecovery? =
        readDecoderRecovery(EDITION_DECODER_RECOVERY_PREFIX + edition.cacheBindingToken())

    private fun readDecoderRecovery(key: String): PlaybackDecoderRecovery? = try {
        PlaybackDecoderRecovery.read(preferences.getString(key, null))
    } catch (_: ClassCastException) {
        null
    }

    suspend fun saveDefaultDecoderRecovery(value: PlaybackDecoderRecovery?): Boolean =
        saveDecoderRecovery(DECODER_RECOVERY_DEFAULT_KEY, null, 1, value)

    suspend fun saveTitleDecoderRecovery(title: PlaybackTitleScope, value: PlaybackDecoderRecovery?): Boolean =
        saveDecoderRecovery(TITLE_DECODER_RECOVERY_PREFIX + title.key, TITLE_DECODER_RECOVERY_PREFIX, MAX_TITLE_SETTING_ENTRIES, value)

    suspend fun saveEditionDecoderRecovery(edition: WatchEditionIdentity, value: PlaybackDecoderRecovery?): Boolean =
        saveDecoderRecovery(
            EDITION_DECODER_RECOVERY_PREFIX + edition.cacheBindingToken(), EDITION_DECODER_RECOVERY_PREFIX,
            MAX_EDITION_SETTING_ENTRIES, value,
        )

    private suspend fun saveDecoderRecovery(
        key: String, prefix: String?, cap: Int, value: PlaybackDecoderRecovery?,
    ): Boolean = withContext(Dispatchers.IO) {
        scopedPreferenceWrites.withLock {
            if (prefix != null && value != null && !preferences.contains(key) &&
                preferences.all.keys.count { it.startsWith(prefix) } >= cap
            ) return@withLock false
            val editor = preferences.edit()
            if (value == null) editor.remove(key) else editor.putString(key, value.key)
            editor.commit()
        }
    }

    fun defaultPlaybackFraming(): PlaybackFraming =
        readPlaybackFraming(FRAMING_DEFAULT_KEY) ?: PlaybackFraming.FIT

    fun editionPlaybackFraming(edition: WatchEditionIdentity): PlaybackFraming? =
        readPlaybackFraming(EDITION_FRAMING_PREFIX + edition.cacheBindingToken())

    fun titlePlaybackFraming(title: PlaybackTitleScope): PlaybackFraming? =
        readPlaybackFraming(TITLE_FRAMING_PREFIX + title.key)

    private fun readPlaybackFraming(key: String): PlaybackFraming? = try {
        PlaybackFraming.read(preferences.getString(key, null))
    } catch (_: ClassCastException) {
        null
    }

    suspend fun saveDefaultPlaybackFraming(choice: PlaybackFraming?): Boolean =
        savePlaybackFraming(FRAMING_DEFAULT_KEY, null, 1, choice)

    suspend fun saveEditionPlaybackFraming(edition: WatchEditionIdentity, choice: PlaybackFraming?): Boolean =
        savePlaybackFraming(EDITION_FRAMING_PREFIX + edition.cacheBindingToken(), EDITION_FRAMING_PREFIX, MAX_EDITION_SETTING_ENTRIES, choice)

    suspend fun saveTitlePlaybackFraming(title: PlaybackTitleScope, choice: PlaybackFraming?): Boolean =
        savePlaybackFraming(TITLE_FRAMING_PREFIX + title.key, TITLE_FRAMING_PREFIX, MAX_TITLE_SETTING_ENTRIES, choice)

    private suspend fun savePlaybackFraming(key: String, prefix: String?, cap: Int, choice: PlaybackFraming?): Boolean =
        withContext(Dispatchers.IO) {
            scopedPreferenceWrites.withLock {
                if (prefix != null && choice != null && !preferences.contains(key) &&
                    preferences.all.keys.count { it.startsWith(prefix) } >= cap
                ) return@withLock false
                val editor = preferences.edit()
                if (choice == null) editor.remove(key) else editor.putString(key, choice.storageKey)
                editor.commit()
            }
        }

    fun playbackCaptionDefaults(): PortableCaptions {
        val data = preferences.all
        val fallback = PortableCaptions(
            DEFAULT_CAPTION_TEXT_SIZE, DEFAULT_CAPTION_BOTTOM_PADDING, DEFAULT_CAPTION_DELAY_MS, PortableCaptionStyle.SYSTEM,
        )
        return resolveCaptionAppearance(fallback, session = ScopedCaptionAppearance(
            style = (data[CAPTION_STYLE_KEY] as? String)?.let(PortableCaptionStyle::fromSetting),
            textSize = data[CAPTION_TEXT_SIZE_KEY] as? Float,
            bottomPadding = data[CAPTION_BOTTOM_PADDING_KEY] as? Float,
            delayMs = data[CAPTION_DELAY_MS_KEY] as? Int,
        ))
    }

    fun titleCaptionAppearance(title: PlaybackTitleScope): ScopedCaptionAppearance =
        readScopedCaptionAppearance(TITLE_CAPTION_APPEARANCE_PREFIX + title.key)

    fun editionCaptionAppearance(edition: WatchEditionIdentity): ScopedCaptionAppearance =
        readScopedCaptionAppearance(EDITION_CAPTION_APPEARANCE_PREFIX + edition.cacheBindingToken())

    private fun readScopedCaptionAppearance(key: String): ScopedCaptionAppearance = try {
        ScopedCaptionAppearance.decode(preferences.getString(key, null))
    } catch (_: ClassCastException) {
        ScopedCaptionAppearance()
    }

    suspend fun saveTitleCaptionAppearance(title: PlaybackTitleScope, edits: ScopedCaptionAppearance?): Boolean =
        saveScopedCaptionAppearance(TITLE_CAPTION_APPEARANCE_PREFIX + title.key, TITLE_CAPTION_APPEARANCE_PREFIX, MAX_TITLE_SETTING_ENTRIES, edits)

    suspend fun saveEditionCaptionAppearance(edition: WatchEditionIdentity, edits: ScopedCaptionAppearance?): Boolean =
        saveScopedCaptionAppearance(
            EDITION_CAPTION_APPEARANCE_PREFIX + edition.cacheBindingToken(),
            EDITION_CAPTION_APPEARANCE_PREFIX, MAX_EDITION_SETTING_ENTRIES, edits,
        )

    private suspend fun saveScopedCaptionAppearance(key: String, prefix: String, cap: Int, edits: ScopedCaptionAppearance?): Boolean =
        withContext(Dispatchers.IO) {
            scopedPreferenceWrites.withLock {
                if (edits != null && !preferences.contains(key) &&
                    preferences.all.keys.count { it.startsWith(prefix) } >= cap
                ) return@withLock false
                val editor = preferences.edit()
                if (edits == null) editor.remove(key)
                else editor.putString(key, readScopedCaptionAppearance(key).mergeEdited(edits).encode())
                editor.commit()
            }
        }

    fun captionTextSize(): Float = preferences.getFloat(CAPTION_TEXT_SIZE_KEY, DEFAULT_CAPTION_TEXT_SIZE)
        .coerceIn(MIN_CAPTION_TEXT_SIZE, MAX_CAPTION_TEXT_SIZE)

    fun setCaptionTextSize(size: Float) {
        preferences.edit().putFloat(CAPTION_TEXT_SIZE_KEY, size.coerceIn(MIN_CAPTION_TEXT_SIZE, MAX_CAPTION_TEXT_SIZE)).apply()
    }

    fun captionBottomPadding(): Float = preferences.getFloat(CAPTION_BOTTOM_PADDING_KEY, DEFAULT_CAPTION_BOTTOM_PADDING)
        .coerceIn(MIN_CAPTION_BOTTOM_PADDING, MAX_CAPTION_BOTTOM_PADDING)

    fun setCaptionBottomPadding(padding: Float) {
        preferences.edit().putFloat(CAPTION_BOTTOM_PADDING_KEY, padding.coerceIn(MIN_CAPTION_BOTTOM_PADDING, MAX_CAPTION_BOTTOM_PADDING)).apply()
    }

    fun captionStyle(): String = preferences.getString(CAPTION_STYLE_KEY, "System") ?: "System"

    fun setCaptionStyle(style: String) {
        preferences.edit().putString(CAPTION_STYLE_KEY, style).apply()
    }

    fun captionDelayMs(): Int =
        CaptionPreferenceBounds.normalizeDelayMs(preferences.getInt(CAPTION_DELAY_MS_KEY, DEFAULT_CAPTION_DELAY_MS))

    fun setCaptionDelayMs(delayMs: Int) {
        preferences.edit().putInt(CAPTION_DELAY_MS_KEY, CaptionPreferenceBounds.normalizeDelayMs(delayMs)).apply()
    }

    /** Read a coherent snapshot without exporting any raw preference keys or unrelated values. */
    fun portableCaptionSnapshot(): PortableCaptions? = portableCaptionSnapshot(preferences.all)

    internal fun portableSettingsSnapshot(): Pair<PortableCaptions, PortableGeneralSettings> {
        val snapshot = preferences.all
        val captions = portableCaptionSnapshot(snapshot) ?: throw IOException("Unsupported current caption settings")
        return captions to readPortableGeneral(snapshot)
    }

    private fun portableCaptionSnapshot(snapshot: Map<String, *>): PortableCaptions? {
        val styleValue = snapshot[CAPTION_STYLE_KEY] ?: "System"
        val style = (styleValue as? String)?.let(PortableCaptionStyle::fromSetting) ?: return null
        val size = (snapshot[CAPTION_TEXT_SIZE_KEY] ?: DEFAULT_CAPTION_TEXT_SIZE) as? Float ?: return null
        val padding = (snapshot[CAPTION_BOTTOM_PADDING_KEY] ?: DEFAULT_CAPTION_BOTTOM_PADDING) as? Float ?: return null
        val delay = (snapshot[CAPTION_DELAY_MS_KEY] ?: DEFAULT_CAPTION_DELAY_MS) as? Int ?: return null
        return runCatching { PortableCaptions(size, padding, delay, style) }.getOrNull()
    }

    /** Must run off the main thread under the app-owned restore gate. */
    internal fun commitPortableCaptions(captions: PortableCaptions) = commitPortableSettings(captions, null)

    internal fun commitPortableSettings(captions: PortableCaptions, general: PortableGeneralSettings?) {
        val editor = preferences.edit()
            .putString(CAPTION_STYLE_KEY, captions.style.setting)
            .putFloat(CAPTION_TEXT_SIZE_KEY, captions.textSize)
            .putFloat(CAPTION_BOTTOM_PADDING_KEY, captions.bottomPadding)
            .putInt(CAPTION_DELAY_MS_KEY, captions.delayMs)
        if (general != null) editor.putBoolean(GLASS_ENABLED_KEY, general.glassEnabled)
        if (!editor.commit()) throw IOException("Restored settings were not committed")
        val snapshot = preferences.all
        if (portableCaptionSnapshot(snapshot) != captions ||
            (general != null && readPortableGeneral(snapshot) != general)
        ) throw IOException("Restored settings did not match committed values")
    }

    internal companion object {
        private const val PRESET_PREFIX = "appearance_preset:"
        const val PREFERENCES_NAME = "player_interface_settings"
        const val PLAYBACK_SPEED_DEFAULT_KEY = "playback_speed_default_v1"
        private const val AUTOPLAY_VERIFIED_EPISODES_KEY = "autoplay_verified_episodes_v1"
        private const val EDITION_SPEED_PREFIX = "edition_speed_v1:"
        private const val MAX_EDITION_SETTING_ENTRIES = 512
        private const val TITLE_SPEED_PREFIX = "title_speed_v1:"
        private const val MAX_TITLE_SETTING_ENTRIES = 256
        private const val FRAMING_DEFAULT_KEY = "playback_framing_default_v1"
        private const val EDITION_FRAMING_PREFIX = "edition_framing_v1:"
        private const val TITLE_FRAMING_PREFIX = "title_framing_v1:"
        private const val AUDIO_LANGUAGE_DEFAULT_KEY = "audio_language_default_v1"
        private const val TITLE_AUDIO_LANGUAGE_PREFIX = "title_audio_language_v1:"
        private const val SUBTITLE_LANGUAGE_DEFAULT_KEY = "subtitle_language_default_v1"
        private const val TITLE_SUBTITLE_LANGUAGE_PREFIX = "title_subtitle_language_v1:"
        private const val EDITION_CAPTION_APPEARANCE_PREFIX = "edition_caption_appearance_v1:"
        private const val TITLE_CAPTION_APPEARANCE_PREFIX = "title_caption_appearance_v1:"
        private const val DECODER_RECOVERY_DEFAULT_KEY = "decoder_recovery_default_v1"
        private const val TITLE_DECODER_RECOVERY_PREFIX = "title_decoder_recovery_v1:"
        private const val EDITION_DECODER_RECOVERY_PREFIX = "edition_decoder_recovery_v1:"
        private const val EDITION_TRACK_PREFIX = "edition_track_v1:"
        private const val MAX_EDITION_TRACKS = 1_024
        private val scopedPreferenceWrites = Mutex()
        private val editionChoiceWrites = Mutex()
        private val editionChoiceWriter = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        const val GLASS_ENABLED_KEY = "glass_enabled"
        private const val CAPTION_STYLE_KEY = "caption_style"
        const val CAPTION_TEXT_SIZE_KEY = "caption_text_size"
        const val CAPTION_BOTTOM_PADDING_KEY = "caption_bottom_padding"
        const val CAPTION_DELAY_MS_KEY = "caption_delay_ms"
        const val DEFAULT_CAPTION_TEXT_SIZE = 0.0533f
        const val MIN_CAPTION_TEXT_SIZE = CaptionPreferenceBounds.MIN_CAPTION_TEXT_SIZE
        const val MAX_CAPTION_TEXT_SIZE = CaptionPreferenceBounds.MAX_CAPTION_TEXT_SIZE
        const val DEFAULT_CAPTION_BOTTOM_PADDING = 0.08f
        const val MIN_CAPTION_BOTTOM_PADDING = CaptionPreferenceBounds.MIN_CAPTION_BOTTOM_PADDING
        const val MAX_CAPTION_BOTTOM_PADDING = CaptionPreferenceBounds.MAX_CAPTION_BOTTOM_PADDING
        const val DEFAULT_CAPTION_DELAY_MS = 0
        const val MIN_CAPTION_DELAY_MS = CaptionPreferenceBounds.MIN_CAPTION_DELAY_MS
        const val MAX_CAPTION_DELAY_MS = CaptionPreferenceBounds.MAX_CAPTION_DELAY_MS
        const val CAPTION_DELAY_STEP_MS = CaptionPreferenceBounds.CAPTION_DELAY_STEP_MS
    }
}
