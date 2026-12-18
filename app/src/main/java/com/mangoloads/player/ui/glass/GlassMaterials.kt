package com.mangoloads.player.ui.glass

internal enum class GlassFinish(val label: String) { CLEAR("Clear"), REGULAR("Regular"), TINTED("Tinted") }
internal enum class GlassRole { DOCK, LENS, ROUND_CONTROL, MENU, SCROLL_EDGE, READING_SHEET }

internal data class GlassMaterial(val blurDp: Float, val veil: Float)

/** Resolve a surface independently without changing the saved preference under load. */
internal fun PlayerAppearance.material(role: GlassRole): GlassMaterial {
    val finish = when (role) {
        GlassRole.DOCK, GlassRole.LENS -> dockFinish
        else -> panelFinish
    }
    val base = when (role) {
        GlassRole.DOCK, GlassRole.LENS -> when (finish) {
            GlassFinish.CLEAR -> GlassMaterial(3f, .12f)
            GlassFinish.REGULAR -> GlassMaterial(9f, .26f)
            GlassFinish.TINTED -> GlassMaterial(14f, .48f)
        }
        GlassRole.MENU -> when (finish) {
            GlassFinish.CLEAR -> GlassMaterial(12f, .42f)
            GlassFinish.REGULAR -> GlassMaterial(17f, .52f)
            GlassFinish.TINTED -> GlassMaterial(20f, .72f)
        }
        GlassRole.ROUND_CONTROL -> GlassMaterial(8f, .32f)
        GlassRole.SCROLL_EDGE -> GlassMaterial(12f, .42f)
        GlassRole.READING_SHEET -> GlassMaterial(0f, .96f)
    }
    val blur = if (reduceBlur) 0f else base.blurDp * this[GlassAdjustment.BLUR] * qualityBudget.blurRadiusScale
    return GlassMaterial(blur, if (reduceBlur) 1f else base.veil)
}
