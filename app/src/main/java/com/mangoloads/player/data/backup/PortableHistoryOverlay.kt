package com.mangoloads.player.data.backup

import java.io.IOException
import java.util.UUID

/** Combine native-projected and previously imported records without manufacturing local edition IDs. */
internal fun combinePortableHistory(
    native: List<PortableHistoryRecord>,
    imported: List<PortableHistoryRecord>,
): List<PortableHistoryRecord> {
    val combined = uniquePortableHistory(native)
    uniquePortableHistory(imported).forEach { (key, external) ->
        when (comparePortableHistory(combined[key], external)) {
            PortableHistoryChange.NEW, PortableHistoryChange.ADVANCES -> combined[key] = external
            PortableHistoryChange.UNCHANGED, PortableHistoryChange.LOCAL_NEWER -> Unit
            PortableHistoryChange.CONFLICT -> throw IOException("Imported history conflicts with native history")
        }
        if (combined.size > PortableHistoryRecords.MAX_RECORDS) throw IOException("Combined history exceeds the portable limit")
    }
    return combined.values.sortedBy { it.transferKey }
}

/** Only facts absent or more advanced than native history belong in the imported store. */
internal fun calculateImportedHistory(
    native: List<PortableHistoryRecord>,
    existingImported: List<PortableHistoryRecord>,
    confirmedTarget: List<PortableHistoryRecord>,
): List<PortableHistoryRecord> {
    val current = combinePortableHistory(native, existingImported)
    val target = uniquePortableHistory(confirmedTarget)
    for (record in current) {
        val next = target[record.transferKey] ?: throw IOException("Confirmed history omits an existing record")
        if (comparePortableHistory(record, next).let { it != PortableHistoryChange.UNCHANGED && it != PortableHistoryChange.ADVANCES }) {
            throw IOException("Confirmed history conflicts with an existing record")
        }
    }
    val nativeByKey = uniquePortableHistory(native)
    return target.values.filter { record ->
        nativeByKey[record.transferKey] != record
    }.sortedBy { it.transferKey }
}

private fun uniquePortableHistory(records: List<PortableHistoryRecord>): LinkedHashMap<UUID, PortableHistoryRecord> {
    if (records.size > PortableHistoryRecords.MAX_RECORDS) throw IOException("History exceeds the portable limit")
    val indexed = records.associateByTo(LinkedHashMap()) { it.transferKey }
    if (indexed.size != records.size) throw IOException("Duplicate history transfer identity")
    return indexed
}
