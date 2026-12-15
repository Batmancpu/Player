package com.mangoloads.player.ui.replay

import com.mangoloads.player.data.backup.PortableHistoryRecord
import com.mangoloads.player.data.backup.combinePortableHistory
import com.mangoloads.player.data.backup.portableHistorySessionKey
import com.mangoloads.player.data.backup.projectPortableHistory
import com.mangoloads.player.ui.library.ReplayCatalogueFacts
import com.mangoloads.player.ui.library.WatchPublicIdentity
import com.mangoloads.player.ui.player.WatchArchiveEntry
import com.mangoloads.player.ui.player.WatchEditionIdentity
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import java.util.UUID

internal enum class ReplayPeriod { WEEK, MONTH, YEAR, ALL_TIME }

internal data class ReplayDay(val date: LocalDate, val playedMs: Long, val sessions: Int)

internal data class ReplayChronologyRow(
    val date: LocalDate?,
    val title: WatchPublicIdentity?,
    val playedMs: Long,
    val completed: Boolean,
    val catalogueTitle: String? = null,
)

internal data class ReplayRank(val label: String, val moviesOrSeries: Int, val playedMs: Long)
internal enum class ReplayRuntimeBand { UNDER_45_MINUTES, FROM_45_TO_119_MINUTES, AT_LEAST_120_MINUTES }
internal data class ReplayCatalogueRanks(
    val genres: List<ReplayRank>,
    val actors: List<ReplayRank>,
    val directors: List<ReplayRank>,
    val originalLanguages: List<ReplayRank>,
    val decades: List<ReplayRank>,
    val runtime: Map<ReplayRuntimeBand, Int>,
    val sessionsWithFacts: Int,
)

internal data class ReplayViewingSummary(
    val playedMs: Long,
    val playedSessions: Int,
    val completedSessions: Int,
    val filmsPlayed: Int,
    val seriesPlayed: Int,
    val episodesPlayed: Int,
    val unclassifiedEditions: Int,
    val withoutVerifiedDate: Int,
    val repeatCompletions: Int,
    val longestDatedStreak: Int,
    val days: List<ReplayDay>,
    val history: List<ReplayChronologyRow>,
    val catalogue: ReplayCatalogueRanks,
)

/** Watch time belongs to the start day of a session; historical records cannot recover day splits. */
internal fun replayViewingSummary(
    entries: List<WatchArchiveEntry>,
    period: ReplayPeriod,
    asOf: Instant,
    zone: ZoneId,
    weekStarts: DayOfWeek,
    imported: List<PortableHistoryRecord> = emptyList(),
): ReplayViewingSummary {
    val today = asOf.atZone(zone).toLocalDate()
    val first = when (period) {
        ReplayPeriod.WEEK -> today.with(TemporalAdjusters.previousOrSame(weekStarts))
        ReplayPeriod.MONTH -> today.withDayOfMonth(1)
        ReplayPeriod.YEAR -> today.withDayOfYear(1)
        ReplayPeriod.ALL_TIME -> null
    }
    val exactRows = entries.distinctBy(WatchArchiveEntry::sessionId).filter { it.checkpoint.playedMs > 0L }
    val association = HashMap<WatchEditionIdentity, MutableSet<WatchPublicIdentity>>()
    for ((_, checkpoint) in exactRows) {
        val edition = checkpoint.edition ?: continue
        val title = checkpoint.movie?.match?.identity ?: checkpoint.episode?.identity ?: continue
        association.getOrPut(edition) { HashSet() }.add(title)
    }
    data class Row(
        val id: UUID,
        val edition: WatchEditionIdentity?,
        val date: LocalDate?,
        val stamp: Instant?,
        val title: WatchPublicIdentity?,
        val playedMs: Long,
        val completed: Boolean,
        val facts: ReplayCatalogueFacts?,
    )
    // Reuse canonical authenticated restore reconciliation; never assign an imported movie a local edition.
    val localByTransfer = exactRows.associateBy({ portableHistorySessionKey(it.sessionId) }, { it.checkpoint })
    val candidates = combinePortableHistory(projectPortableHistory(exactRows), imported).map { record ->
        val native = localByTransfer[record.transferKey]
        val localEdition = native?.edition
        val stamp = record.recordedAtEpochMs?.let(Instant::ofEpochMilli)?.takeIf { it <= asOf }
        val identity = record.title ?: localEdition?.let { association[it]?.singleOrNull() }
        Row(record.transferKey, localEdition, stamp?.atZone(zone)?.toLocalDate(), stamp, identity,
            record.playedMs, record.naturallyCompleted, record.catalogue ?: native?.catalogue)
    }
    // Distinct editions without a verified public identity must not be called the same title.
    // A reread of the same archive row or a simultaneous, indistinguishable timestamp is not a rewatch.
    val firstCompletion = HashMap<WatchPublicIdentity, Instant>()
    for (row in candidates) if (row.completed && row.title != null && row.stamp != null) {
        val old = firstCompletion[row.title]
        if (old == null || row.stamp < old) firstCompletion[row.title] = row.stamp
    }
    val chosen = candidates.filter { row -> first == null || row.date?.let { it >= first } == true }
        .sortedWith(compareByDescending<Row> { it.stamp }.thenBy { it.id })
    val films = HashSet<WatchPublicIdentity>()
    val series = HashSet<String>()
    val episodes = HashSet<WatchPublicIdentity>()
    val unknown = HashSet<WatchEditionIdentity>()
    val buckets = sortedMapOf<LocalDate, ReplayDay>()
    val genres = ReplayRankBuilder()
    val actors = ReplayRankBuilder()
    val directors = ReplayRankBuilder()
    val originalLanguages = ReplayRankBuilder()
    val decades = ReplayRankBuilder()
    val runtimes = mutableMapOf<ReplayRuntimeBand, MutableSet<String>>()
    val runtimeClassified = HashSet<String>()
    var factsSessions = 0
    var total = 0L
    var completed = 0
    var repeat = 0
    var dateUnavailable = 0
    for (row in chosen) {
        total = addReplayMillis(total, row.playedMs)
        if (row.completed) {
            completed++
            val earliest = row.title?.let(firstCompletion::get)
            if (earliest != null && row.stamp != null && earliest < row.stamp) repeat++
        }
        when {
            row.title == null -> row.edition?.let(unknown::add)
            row.title.isSeries -> {
                series.add(row.title.groupKey)
                if (row.title.season != null) episodes.add(row.title)
            }
            else -> films.add(row.title)
        }
        val details = row.facts
        val groupedIdentity = row.title?.groupKey
        if (details != null && groupedIdentity != null) {
            factsSessions++
            for (field in details.genres) genres.add(field, groupedIdentity, row.playedMs)
            for (field in details.actors) actors.add(field, groupedIdentity, row.playedMs)
            for (field in details.directors) directors.add(field, groupedIdentity, row.playedMs)
            details.originalLanguage?.let { originalLanguages.add(it, groupedIdentity, row.playedMs) }
            details.releaseYear?.let { decades.add("${it / 10 * 10}s", groupedIdentity, row.playedMs) }
            details.runtimeMs?.takeIf { runtimeClassified.add(groupedIdentity) }?.let { runtime ->
                val key = when {
                    runtime < 45 * 60_000L -> ReplayRuntimeBand.UNDER_45_MINUTES
                    runtime < 120 * 60_000L -> ReplayRuntimeBand.FROM_45_TO_119_MINUTES
                    else -> ReplayRuntimeBand.AT_LEAST_120_MINUTES
                }
                runtimes.getOrPut(key) { HashSet() }.add(groupedIdentity)
            }
        }
        val date = row.date
        if (date == null) dateUnavailable++
        else {
            val old = buckets[date]
            buckets[date] = ReplayDay(date, addReplayMillis(old?.playedMs ?: 0L, row.playedMs),
                (old?.sessions ?: 0) + 1)
        }
    }
    var prior: LocalDate? = null
    var streak = 0
    var longest = 0
    for (date in buckets.keys) {
        streak = if (prior?.plusDays(1) == date) streak + 1 else 1
        longest = maxOf(longest, streak)
        prior = date
    }
    return ReplayViewingSummary(
        total, chosen.size, completed, films.size, series.size, episodes.size, unknown.size,
        dateUnavailable, repeat, longest, buckets.values.toList(),
        chosen.map { ReplayChronologyRow(it.date, it.title, it.playedMs, it.completed, it.facts?.title) },
        ReplayCatalogueRanks(genres.top(), actors.top(), directors.top(), originalLanguages.top(), decades.top(),
            runtimes.mapValues { it.value.size }, factsSessions),
    )
}

private class ReplayRankBuilder {
    private class MutableFact(val label: String, var playedMs: Long = 0L, val titles: MutableSet<String> = HashSet())
    private val values = HashMap<String, MutableFact>()

    fun add(label: String, identity: String, playedMs: Long) {
        val fact = values.getOrPut(label.lowercase(Locale.ROOT)) { MutableFact(label) }
        fact.titles.add(identity)
        fact.playedMs = addReplayMillis(fact.playedMs, playedMs)
    }

    fun top(): List<ReplayRank> = values.values.asSequence()
        .map { ReplayRank(it.label, it.titles.size, it.playedMs) }
        .sortedWith(compareByDescending<ReplayRank> { it.moviesOrSeries }.thenByDescending { it.playedMs }
            .thenBy { it.label.lowercase(Locale.ROOT) }).take(10).toList()
}

private fun addReplayMillis(total: Long, delta: Long): Long =
    if (Long.MAX_VALUE - total < delta) Long.MAX_VALUE else total + delta
