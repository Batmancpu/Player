package com.mangoloads.player.ui.cinema

internal data class PlayerUpdate(val versionCode: Int, val date: String?, val changes: List<String>)

// Published tags verified against consecutive release source comparisons.
// Keep previous entries; only add confirmed published tags to this list.
internal val publishedPlayerUpdates = listOf(
    PlayerUpdate(528, "2026-12-11", listOf(
            "Prioritized portrait artwork for Home spotlight and movie/series details.",
            "Added a shared source-backed hero runout and restrained lower contrast fade.",
            "Smoothed top-edge blur falloff and reduced overlapping hero shading."
    )),
    PlayerUpdate(526, "2026-12-11", listOf(
        "Moved local artwork provider access and cached listing parsing away from the UI thread.",
        "Made catalogue and file searches cancellable, filtered file-manager rows before composition, and added accurate filter-empty states.",
        "Improved hidden-title loading/retry, reversible file-manager hide, and cancellation of superseded library loads.",
        "Completed final integration checks while retaining local media privacy, permanent signing and existing Glass behavior."
    )),
    PlayerUpdate(523, "2026-12-11", listOf(
        "Refined detail Play/Resume controls, local preview and episode entry transitions, and scrollable synopsis sheets.",
        "Separated measured local track facts from listing metadata and made external trailer destinations explicit.",
        "Improved cast navigation, hidden-title restoration and Settings row symbols; kept appearance choices reachable on narrow screens.",
        "Added labelled playback menu navigation, explicit close, compact layouts and live caption value labels."
    )),
    PlayerUpdate(522, "2026-12-11", listOf(
        "Completed the shared cinematic type scale and refined Home header, spotlight artwork and Play/Resume controls.",
        "Added responsive catalogue grids, shelf spacing and meaningful Movies/TV Shows browse actions.",
        "Improved Continue Watching accuracy, episode labels and artwork-linked playback entry.",
        "Refined Search history, genre tiles, filter clearing and empty results; added consistent close and chevron symbols."
    )),
    PlayerUpdate(520, "2026-12-11", listOf(
        "Kept opening artwork visible until video renders, including with reduced motion.",
        "Refined player-control animations and scrub interruption handling.",
        "Added offline release-specific update history in Settings.",
        "Added source-linked Play/Resume reveal and return, with saved catalogue navigation edges.",
        "Checkpointed before Back or episode changes and validated live audio/subtitle choices.",
        "Protected restored Search scroll and active-title artwork; added centered, dismissible sheet headers."
    )),
    PlayerUpdate(517, "2026-12-11", listOf(
        "Preserved exact poster navigation edges when returning from related titles.",
        "Made emulator and device checks optional; retained JVM verification and permanent signing."
    )),
    PlayerUpdate(512, "2026-12-11", listOf(
        "Restored the expanded dock only at the actual top of a catalogue page.",
        "Removed artwork pull reversal dead travel and preserved Search results on navigation.",
        "Refined localized glass materials."
    )),
    PlayerUpdate(500, "2026-12-10", listOf(
        "Introduced continuous dock geometry for compact and expanded navigation.",
        "Used consumed catalogue scroll and preserved the selected compact destination."
    )),
    PlayerUpdate(492, "2026-12-10", listOf(
        "Refined lower dock sampling, refractive material and local contrast.",
        "Unified dock pointer ownership and elastic recovery; respected reduced motion."
    )),
    PlayerUpdate(478, "2026-12-09", listOf(
        "Added two-axis dock contact feedback and progressive top-edge blur.",
        "Pinned the floating Search field to the safe viewport and followed catalogue scrolling.",
        "Kept artwork fallback visible during loading and animated spotlight pagination."
    )),
    PlayerUpdate(432, "2026-12-07", listOf(
        "Added person details from cast and crew and improved verified portrait recovery.",
        "Carried local previews into playback and shared poster bounds with the title hero.",
        "Unified appearance and playback action sheets."
    ))
)

// The CI-assigned version is not known when source is committed.
// Describe the installed source changes without guessing a published tag or date.
internal fun playerUpdates(installedCode: Int): List<PlayerUpdate> {
    val previous = publishedPlayerUpdates.filter { it.versionCode <= installedCode }
    return if (installedCode > publishedPlayerUpdates.first().versionCode) {
        listOf(PlayerUpdate(installedCode, null, listOf(
            "Unified local movie and episode transport behind a capability-aware playback controller.",
            "Refined live video glass with shape-aware refraction and symmetric local blur; reduced opaque compatibility tint.",
            "Added local video render-path diagnostics and retained direct HDR, Dolby Vision and forced-software paths."
        ))) + previous
    } else previous
}
