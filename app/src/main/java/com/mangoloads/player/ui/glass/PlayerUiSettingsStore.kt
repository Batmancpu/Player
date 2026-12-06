package com.mangoloads.player.ui.glass

import android.content.Context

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

    fun captionDelayMs(): Int = preferences.getInt(CAPTION_DELAY_MS_KEY, DEFAULT_CAPTION_DELAY_MS)
        .coerceIn(MIN_CAPTION_DELAY_MS, MAX_CAPTION_DELAY_MS)
        .let(::normalizeCaptionDelay)

    fun setCaptionDelayMs(delayMs: Int) {
        val bounded = delayMs.coerceIn(MIN_CAPTION_DELAY_MS, MAX_CAPTION_DELAY_MS)
        preferences.edit().putInt(CAPTION_DELAY_MS_KEY, normalizeCaptionDelay(bounded)).apply()
    }

    private fun normalizeCaptionDelay(delayMs: Int): Int {
        val adjustment = if (delayMs >= 0) CAPTION_DELAY_STEP_MS / 2 else -(CAPTION_DELAY_STEP_MS / 2)
        return ((delayMs + adjustment) / CAPTION_DELAY_STEP_MS) * CAPTION_DELAY_STEP_MS
    }

    internal companion object {
        private const val PRESET_PREFIX = "appearance_preset:"
        const val PREFERENCES_NAME = "player_interface_settings"
        const val GLASS_ENABLED_KEY = "glass_enabled"
        const val CAPTION_TEXT_SIZE_KEY = "caption_text_size"
        const val CAPTION_BOTTOM_PADDING_KEY = "caption_bottom_padding"
        const val CAPTION_DELAY_MS_KEY = "caption_delay_ms"
        const val DEFAULT_CAPTION_TEXT_SIZE = 0.0533f
        const val MIN_CAPTION_TEXT_SIZE = 0.035f
        const val MAX_CAPTION_TEXT_SIZE = 0.09f
        const val DEFAULT_CAPTION_BOTTOM_PADDING = 0.08f
        const val MIN_CAPTION_BOTTOM_PADDING = 0f
        const val MAX_CAPTION_BOTTOM_PADDING = 0.28f
        const val DEFAULT_CAPTION_DELAY_MS = 0
        const val MIN_CAPTION_DELAY_MS = -10_000
        const val MAX_CAPTION_DELAY_MS = 10_000
        const val CAPTION_DELAY_STEP_MS = 100
    }
}
