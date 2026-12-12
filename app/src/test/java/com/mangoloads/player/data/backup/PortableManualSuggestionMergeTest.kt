package com.mangoloads.player.data.backup

import com.mangoloads.player.ui.library.WatchPublicIdentity
import java.io.IOException
import org.junit.Assert.*
import org.junit.Test

class PortableManualSuggestionMergeTest {
    private fun choice(index: Int, series: Boolean = false) =
        PortableManualMatch(checkNotNull(WatchPublicIdentity.fromMatch("tt" + index.toString().padStart(7, '0'), series)))

    @Test fun matchingChoiceIsIdempotentAndUnionStaysCanonical() {
        assertEquals(listOf(choice(1), choice(2, true)), mergePortableManualSuggestions(
            listOf(choice(2, true)), listOf(choice(1), choice(2, true)),
        ))
        assertEquals(listOf(choice(2, true)), mergePortableManualSuggestions(listOf(choice(2, true)), emptyList()))
    }

    @Test fun conflictingKindsAndDuplicatesDoNotReplaceAnyChoice() {
        assertThrows(IOException::class.java) { mergePortableManualSuggestions(listOf(choice(1)), listOf(choice(1, true))) }
        assertThrows(IOException::class.java) { mergePortableManualSuggestions(emptyList(), listOf(choice(1), choice(1))) }
    }

    @Test fun boundedUnionDoesNotTruncateExistingChoices() {
        val full = List(PortableManualMatches.MAX_RECORDS) { choice(it) }
        assertEquals(full, mergePortableManualSuggestions(full, listOf(choice(0))))
        assertThrows(IOException::class.java) { mergePortableManualSuggestions(full, listOf(choice(full.size))) }
    }
}
