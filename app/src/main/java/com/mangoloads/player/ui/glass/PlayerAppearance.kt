package com.mangoloads.player.ui.glass

import android.os.Build
import androidx.compose.runtime.staticCompositionLocalOf
import io.github.neoruaa.glasmio.core.GlassAppearance
import org.json.JSONObject

/** Saved glass surface style presets; mapped onto Water's glass appearance at the theme root. */
internal enum class GlassFinish(val label: String) {
    CLEAR("Clear"),
    REGULAR("Regular"),
    TINTED("Tinted"),
}

/** These settings affect the renderer, never the media library or provider configuration. */
internal data class PlayerAppearance(
    val optics: Map<GlassAdjustment, Float> = emptyMap(),
    val artworkMotion: Boolean = true,
    val reduceMotion: Boolean = false,
    val reduceBlur: Boolean = false,
    val depth: Boolean = false,
    val restingLens: Boolean = false,
    val indicatorDepth: Boolean = true,
    val fullBleed: Boolean = true,
    val glassMotion: Boolean = true,
    val progressiveBlur: Boolean = true,
    val settingsTheme: SettingsTheme = SettingsTheme.SYSTEM,
    val accent: AppearanceAccent = AppearanceAccent.BLUE,
    val amoledBackgrounds: Boolean = false,
    val dockFinish: GlassFinish = GlassFinish.CLEAR,
    val panelFinish: GlassFinish = GlassFinish.REGULAR,
    val mergeSearchIntoDock: Boolean = false,
) {
    operator fun get(field: GlassAdjustment): Float = optics[field] ?: field.default
    fun with(field: GlassAdjustment, value: Float) =
        copy(optics = optics + (field to value.coerceIn(field.range)))

    val clarity get() = this[GlassAdjustment.CLARITY]
    val blurScale get() = curve(.1f, 1f, 2.1f, easeClear = true)
    val lensScale get() = curve(.6f, 1f, .6f)
    val saturation get() = curve(1.4f, 1f, .85f)
    val qualityBudget get() = GlassQualityBudget.from(this[GlassAdjustment.GRAPHICS_QUALITY])
    val tintScale get() = curve(.12f, .24f, .58f) / .24f

    private fun curve(clear: Float, balanced: Float, frosted: Float, easeClear: Boolean = false): Float {
        if (clarity > 1f) return balanced + (frosted - balanced) * (clarity - 1f)
        val progress = if (easeClear) clarity * clarity else clarity
        return clear + (balanced - clear) * progress
    }

    fun toGlasmioAppearance(
        glassEnabled: Boolean = true,
        reduceBlurOverride: Boolean = false,
    ): GlassAppearance = GlassAppearance(
        liquidGlassEnabled = glassEnabled && isGlassSupported(),
        reduceTransparency = reduceBlur || reduceBlurOverride || !glassEnabled,
        glassDiffusion = (this[GlassAdjustment.BLUR] * 0.5f).coerceIn(0f, 1f),
    )

    fun encode(): String = JSONObject().apply {
        put("format", FORMAT)
        put("version", 1)
        put("artworkMotion", artworkMotion)
        put("reduceMotion", reduceMotion)
        put("reduceBlur", reduceBlur)
        put("depth", depth)
        put("restingLens", restingLens)
        put("indicatorDepth", indicatorDepth)
        put("fullBleed", fullBleed)
        put("glassMotion", glassMotion)
        put("progressiveBlur", progressiveBlur)
        put("settingsTheme", settingsTheme.name)
        put("accent", accent.name)
        put("amoledBackgrounds", amoledBackgrounds)
        put("dockFinish", dockFinish.name)
        put("panelFinish", panelFinish.name)
        put("mergeSearchIntoDock", mergeSearchIntoDock)
        GlassAdjustment.entries.forEach { put(it.name, this@PlayerAppearance[it].toDouble()) }
    }.toString()

    companion object {
        private const val FORMAT = "brrplayer-appearance"
        const val MAX_DOCUMENT_BYTES = 8192

        fun decode(document: String): PlayerAppearance? = runCatching {
            require(document.toByteArray(Charsets.UTF_8).size <= MAX_DOCUMENT_BYTES)
            val json = JSONObject(document)
            require(json.opt("format") == FORMAT && json.opt("version") == 1)
            val optics = GlassAdjustment.entries.mapNotNull { field ->
                val value = (json.opt(field.name) as? Number)?.toFloat()
                if (value != null && value.isFinite() && value in field.range) field to value else null
            }.toMap()
            PlayerAppearance(
                optics,
                artworkMotion = json.opt("artworkMotion") as? Boolean ?: true,
                reduceMotion = json.opt("reduceMotion") as? Boolean ?: false,
                reduceBlur = json.opt("reduceBlur") as? Boolean ?: false,
                depth = json.opt("depth") as? Boolean ?: false,
                restingLens = json.opt("restingLens") as? Boolean ?: false,
                indicatorDepth = json.opt("indicatorDepth") as? Boolean ?: true,
                fullBleed = json.opt("fullBleed") as? Boolean ?: true,
                glassMotion = json.opt("glassMotion") as? Boolean ?: true,
                // Older appearance documents predate this opt-out. Enable the reference
                // top-edge treatment by default while preserving an explicit saved choice.
                progressiveBlur = json.opt("progressiveBlur") as? Boolean ?: true,
                settingsTheme = SettingsTheme.entries.firstOrNull { it.name == json.opt("settingsTheme") } ?: SettingsTheme.SYSTEM,
                accent = AppearanceAccent.entries.firstOrNull { it.name == json.opt("accent") } ?: AppearanceAccent.CYAN,
                amoledBackgrounds = json.opt("amoledBackgrounds") as? Boolean ?: false,
                dockFinish = GlassFinish.entries.firstOrNull { it.name == json.opt("dockFinish") }
                    ?: when ((optics[GlassAdjustment.CLARITY] ?: 0f).toInt()) {
                        1 -> GlassFinish.REGULAR
                        2 -> GlassFinish.TINTED
                        else -> GlassFinish.CLEAR
                    },
                panelFinish = GlassFinish.entries.firstOrNull { it.name == json.opt("panelFinish") } ?: GlassFinish.REGULAR,
                mergeSearchIntoDock = json.opt("mergeSearchIntoDock") as? Boolean ?: false,
            )
        }.getOrNull()
    }
}

internal enum class SettingsTheme(val label: String) { SYSTEM("System"), LIGHT("Light"), DARK("Dark") }

internal enum class AppearanceAccent(val label: String, val argb: Long) {
    CYAN("Cyan", 0xFF33BBF7),
    RED("Red", 0xFFFA243C), BLUE("Blue", 0xFF4C9EFF), GREEN("Green", 0xFF69BC85),
}

internal enum class GlassAdjustment(val label: String, val range: ClosedFloatingPointRange<Float>, val default: Float) {
    CLARITY("Clarity", 0f..2f, 0f),
    BLUR("Blur", 0f..2f, 1f),
    TINT("Tint", 0f..2f, 1f),
    SATURATION("Saturation", 0f..2f, 1f),
    REFRACTION("Refraction", 0f..2f, 1f),
    WIDTH("Refraction width", 0f..2f, .7986395f),
    RIM("Rim", 0f..2f, .96626776f),
    SHADOW("Shadow", 0f..2f, 1f),
    INDICATOR_BLUR("Indicator blur", 0f..3f, 1.0042725f),
    INDICATOR_BRIGHTNESS("Indicator brightness", 0f..3f, 1.0189096f),
    INDICATOR_SATURATION("Indicator saturation", 0f..3f, 1.005046f),
    INDICATOR_FILL("Indicator fill", 0f..3f, 1.0014648f),
    INDICATOR_RIM("Indicator rim", 0f..2f, 0f),
    INDICATOR_SHADOW("Indicator shadow", 0f..2f, 1f),
    REST_WIDTH("Resting lens width", 0f..2f, .2f),
    REST_LENS("Resting refraction", 0f..2f, 0f),
    LIFT_LENS("Lifted refraction", 0f..2f, .93f),
    LIFT_WIDTH("Lifted lens width", 0f..2f, .46f),
    ICON_LIFT("Icon lift", 0f..2f, .7f),
    LIFT("Indicator lift", 0f..2f, .75f),
    SQUASH("Indicator squash", 0f..3f, 2.0007324f),
    INNER_RADIUS("Indicator inner radius", 0f..2f, 0f),
    INNER_SHADOW("Indicator inner shadow", 0f..2f, 0f),
    GRAPHICS_QUALITY("Graphics quality", .25f..1f, 1f),
}

internal val LocalPlayerAppearance = staticCompositionLocalOf { PlayerAppearance() }
internal val LocalLiquidGlassEnabled = staticCompositionLocalOf { true }
internal val LocalReduceMotion = staticCompositionLocalOf { false }
internal val LocalReduceDynamicBlur = staticCompositionLocalOf { false }

internal fun isGlassSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
