package com.mangoloads.player.ui.library

import com.mangoloads.player.ui.player.WatchEditionIdentity
import java.io.IOException
import java.nio.ByteBuffer
import java.time.LocalDate

/** Versioned typed payload for an authenticated private index observation store, not a backup file. */
internal object IndexObservationCodec {
    private const val MAGIC = 0x42525831 // BRX1
    private const val HEADER_BYTES = 12
    private const val RECORD_BYTES = WatchEditionIdentity.BYTE_COUNT + Int.SIZE_BYTES * 2 + 1
    private const val UNKNOWN_DAY = Int.MIN_VALUE
    const val MAX_BYTES = HEADER_BYTES + IndexObservationHistory.MAX_EDITIONS * RECORD_BYTES

    fun encode(history: IndexObservationHistory): ByteArray {
        val count = history.editions.size
        if (count > IndexObservationHistory.MAX_EDITIONS) throw IOException("Too many index observations")
        val lastDay = dayToWire(history.lastTrustedDay)
        val bytes = ByteBuffer.allocate(HEADER_BYTES + count * RECORD_BYTES)
        bytes.putInt(MAGIC).putInt(lastDay).putInt(count)
        // Canonical output makes exact check/readback independent of map insertion order.
        for ((edition, row) in history.editions.entries.sortedBy { it.key.cacheBindingToken() }) {
            requireChronology(row.firstObservedDay, row.lastObservedDay, history.lastTrustedDay)
            bytes.put(edition.bytes())
            bytes.putInt(dayToWire(row.firstObservedDay)).putInt(dayToWire(row.lastObservedDay))
            bytes.put(if (row.presentAtLastCompleteScan) 1.toByte() else 0.toByte())
        }
        return bytes.array()
    }

    fun decode(bytes: ByteArray): IndexObservationHistory {
        if (bytes.size !in HEADER_BYTES..MAX_BYTES) throw IOException("Invalid index observation size")
        val body = ByteBuffer.wrap(bytes)
        if (body.int != MAGIC) throw IOException("Unsupported index observation version")
        val lastDay = wireToDay(body.int)
        val count = body.int
        if (count !in 0..IndexObservationHistory.MAX_EDITIONS || body.remaining() != count * RECORD_BYTES) {
            throw IOException("Invalid index observation count")
        }
        val rows = LinkedHashMap<WatchEditionIdentity, EditionIndexObservation>(count)
        repeat(count) {
            val edition = WatchEditionIdentity.fromDigest(ByteArray(WatchEditionIdentity.BYTE_COUNT).also { body.get(it) })
            val first = wireToDay(body.int)
            val last = wireToDay(body.int)
            requireChronology(first, last, lastDay)
            val present = when (body.get().toInt()) {
                0 -> false
                1 -> true
                else -> throw IOException("Invalid index observation state")
            }
            if (rows.put(edition, EditionIndexObservation(first, last, present)) != null) {
                throw IOException("Duplicate index observation identity")
            }
        }
        return IndexObservationHistory(lastDay, rows)
    }

    private fun dayToWire(date: LocalDate?): Int {
        if (date == null) return UNKNOWN_DAY
        if (date.year !in 2000..2200) throw IOException("Invalid index observation date")
        return date.toEpochDay().toInt()
    }

    private fun wireToDay(day: Int): LocalDate? {
        if (day == UNKNOWN_DAY) return null
        val date = LocalDate.ofEpochDay(day.toLong())
        if (date.year !in 2000..2200) throw IOException("Invalid index observation date")
        return date
    }

    private fun requireChronology(first: LocalDate?, last: LocalDate?, limit: LocalDate?) {
        if ((first != null && (last == null || first > last)) ||
            (last != null && (limit == null || last > limit))
        ) throw IOException("Index observation dates are inconsistent")
    }
}
