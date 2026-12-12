package com.mangoloads.player.ui.glass

import android.content.Context
import com.mangoloads.player.data.CaptionPreferenceBounds
import com.mangoloads.player.data.backup.PortableCaptions
import com.mangoloads.player.data.backup.PortableCaptionStyle
import java.io.IOException

/** Local visual preferences only; these are not metadata or media-library settings. */
internal class PlayerUiSettingsStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun glassEnabled(): Boolean = preferences.getBoolean(GLASS_ENABLED_KEY, true)

    fun setGlassEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(GLASS_ENABLED_KEY, enabled).apply()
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

    fun captionStyle(): String = preferences.getString("caption_style", "System") ?: "System"

    fun setCaptionStyle(style: String) {
        preferences.edit().putString("caption_style", style).apply()
    }

    fun captionDelayMs(): Int =
        CaptionPreferenceBounds.normalizeDelayMs(preferences.getInt(CAPTION_DELAY_MS_KEY, DEFAULT_CAPTION_DELAY_MS))

    fun setCaptionDelayMs(delayMs: Int) {
        preferences.edit().putInt(CAPTION_DELAY_MS_KEY, CaptionPreferenceBounds.normalizeDelayMs(delayMs)).apply()
    }

    /** Read a coherent snapshot without exporting any raw preference keys or unrelated values. */
    fun portableCaptionSnapshot(): PortableCaptions? {
        val snapshot = preferences.all
        val styleValue = snapshot["caption_style"] ?: "System"
        val style = (styleValue as? String)?.let(PortableCaptionStyle::fromSetting) ?: return null
        val size = (snapshot[CAPTION_TEXT_SIZE_KEY] ?: DEFAULT_CAPTION_TEXT_SIZE) as? Float ?: return null
        val padding = (snapshot[CAPTION_BOTTOM_PADDING_KEY] ?: DEFAULT_CAPTION_BOTTOM_PADDING) as? Float ?: return null
        val delay = (snapshot[CAPTION_DELAY_MS_KEY] ?: DEFAULT_CAPTION_DELAY_MS) as? Int ?: return null
        return runCatching { PortableCaptions(size, padding, delay, style) }.getOrNull()
    }

    /** Must run off the main thread under the app-owned restore gate. */
    internal fun commitPortableCaptions(captions: PortableCaptions) {
        val committed = preferences.edit()
            .putString("caption_style", captions.style.setting)
            .putFloat(CAPTION_TEXT_SIZE_KEY, captions.textSize)
            .putFloat(CAPTION_BOTTOM_PADDING_KEY, captions.bottomPadding)
            .putInt(CAPTION_DELAY_MS_KEY, captions.delayMs)
            .commit()
        if (!committed || portableCaptionSnapshot() != captions) {
            throw IOException("Restored caption settings were not committed")
        }
    }

    internal companion object {
        private const val PRESET_PREFIX = "appearance_preset:"
        const val PREFERENCES_NAME = "player_interface_settings"
        const val GLASS_ENABLED_KEY = "glass_enabled"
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
