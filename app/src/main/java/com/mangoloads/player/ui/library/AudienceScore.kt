package com.mangoloads.player.ui.library

/** A local, explicitly labeled score bound to the same public identity as the listing. */
internal data class AudienceScore(val imdbId: String, val value: Double, val source: String = "Local IMDb rating")

private val scoreDecimal = Regex("(?:[1-9](?:\\.[0-9]{1,3})?|10(?:\\.0{1,3})?)")
private val scoreIdentity = Regex("tt[0-9]{5,12}")

internal fun localAudienceScore(id: String?, raw: String?): AudienceScore? {
    if (id == null || !scoreIdentity.matches(id) || raw == null || !scoreDecimal.matches(raw.trim())) return null
    val value = raw.trim().toDoubleOrNull()?.takeIf { it.isFinite() && it in 1.0..10.0 } ?: return null
    return AudienceScore(id, value)
}
