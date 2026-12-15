package com.mangoloads.player.ui.glass

/** Budget for decorative glass only. Inputs never reach the movie renderer or codec. */
internal enum class GlassQualityBudget(val blurRadiusScale: Float, val depth: Boolean, val patchBand: Float, val patchBlurTaps: Int) {
    LIGHT(0f, false, 0f, 1),
    BALANCED(.62f, false, 1f, 5),
    FULL(1f, true, 2f, 9);

    companion object {
        fun from(level: Float): GlassQualityBudget = when {
            !level.isFinite() || level >= .75f -> FULL
            level >= .5f -> BALANCED
            else -> LIGHT
        }
    }
}
