package com.mangoloads.player.ui.glass

/** Budget for decorative glass only. Inputs never reach the movie renderer or codec. */
internal enum class GlassQualityBudget(val blurRadiusScale: Float, val depth: Boolean, val patchBand: Float) {
    LIGHT(0f, false, 0f),
    BALANCED(.62f, false, 1f),
    FULL(1f, true, 2f);

    companion object {
        fun from(level: Float): GlassQualityBudget = when {
            !level.isFinite() || level >= .75f -> FULL
            level >= .5f -> BALANCED
            else -> LIGHT
        }
    }
}
