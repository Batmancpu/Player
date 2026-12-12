package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.player.WatchEditionIdentity
import java.io.IOException
import java.time.LocalDate

/** Days on which this app actually observed an edition in a successfully committed scan. */
internal data class EditionIndexObservation(
    val firstObservedDay: LocalDate?,
    val lastObservedDay: LocalDate?,
    val presentAtLastCompleteScan: Boolean,
) {
    init {
        require(firstObservedDay == null || lastObservedDay != null && firstObservedDay <= lastObservedDay)
    }
}

/** One private library scope, separate from the active SAF/index rows. Never write raw IDs here. */
internal data class IndexObservationHistory(
    val lastTrustedDay: LocalDate? = null,
    val editions: Map<WatchEditionIdentity, EditionIndexObservation> = emptyMap(),
) {
    /**
     * Caller owns the existing completed-scan/generation fence; never call for cached, failed,
     * partial, abandoned, or obsolete scans. An invalid/backward civil clock contributes presence
     * only. The first observation of an edition remains unknown if no trustworthy day was available.
     */
    fun afterCommittedScan(
        editionsSeen: Iterable<WatchEditionIdentity>,
        dayFromClock: LocalDate?,
        cap: Int = MAX_EDITIONS,
    ): IndexObservationHistory {
        require(cap in 1..MAX_EDITIONS)
        if (editions.size > cap) throw IOException("Index observation history exceeds its bound")
        val observedDay = dayFromClock?.takeIf { day ->
            day.year in 2000..2200 && (lastTrustedDay == null || day >= lastTrustedDay)
        }
        val present = LinkedHashSet<WatchEditionIdentity>()
        var total = editions.size
        for (edition in editionsSeen) {
            if (!present.add(edition)) throw IOException("Duplicate index observation identity")
            if (edition !in editions && ++total > cap) throw IOException("Index observation history is full")
        }
        if ((observedDay == null || observedDay == lastTrustedDay) && total == editions.size &&
            editions.all { (edition, old) ->
                val now = edition in present
                now == old.presentAtLastCompleteScan && (!now || observedDay == null || old.lastObservedDay == observedDay)
            }
        ) return this
        val result = LinkedHashMap<WatchEditionIdentity, EditionIndexObservation>(total)
        for ((edition, old) in editions) {
            val now = edition in present
            val last = if (now && observedDay != null) observedDay else old.lastObservedDay
            val next = old.copy(lastObservedDay = last, presentAtLastCompleteScan = now)
            result[edition] = if (next == old) old else next
        }
        for (edition in present) if (edition !in result) {
            result[edition] = EditionIndexObservation(observedDay, observedDay, true)
        }
        return IndexObservationHistory(observedDay ?: lastTrustedDay, result)
    }

    companion object {
        const val MAX_EDITIONS = 16_384
    }
}
