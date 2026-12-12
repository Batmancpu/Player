package com.mangoloads.player.ui.library

import com.mangoloads.player.data.backup.PortableManualMatch
import com.mangoloads.player.data.backup.PortableManualMatches
import java.io.IOException
import org.json.JSONObject

/** Pull only confirmed public IDs; scoped local keys and private serialized fields never leave this function. */
internal fun projectConfirmedManualMatches(
    rows: Map<String, *>,
    checkActive: () -> Unit = {},
): List<PortableManualMatch> {
    val unique = LinkedHashMap<String, PortableManualMatch>()
    for ((localKey, value) in rows) {
        checkActive()
        val series = when {
            localKey.startsWith("file:") && localKey.length > 5 -> false
            localKey.startsWith("series:") && localKey.length > 7 -> true
            else -> continue
        }
        if (value !is String) continue
        // The persisted title cache has additional provenance and metadata. Avoid copying those fields.
        val parsed = try { JSONObject(value) } catch (_: org.json.JSONException) { continue }
        if (parsed.opt("manual") != true) continue
        val publicId = parsed.opt("id") as? String ?: continue
        val match = WatchPublicIdentity.fromMatch(publicId, series)?.let(::PortableManualMatch) ?: continue
        val old = unique.putIfAbsent(publicId, match)
        if (old != null && old != match) throw IOException("Manual match has ambiguous public identity")
        if (unique.size > PortableManualMatches.MAX_RECORDS) throw IOException("Too many selected library manual matches")
    }
    return unique.values.sortedBy { it.identity.groupKey }
}
