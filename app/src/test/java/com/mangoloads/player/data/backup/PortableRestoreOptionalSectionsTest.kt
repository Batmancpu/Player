package com.mangoloads.player.data.backup

import com.mangoloads.player.ui.library.WatchPublicIdentity
import java.io.IOException
import org.junit.Assert.*
import org.junit.Test

class PortableRestoreOptionalSectionsTest {
    private val c = PortableCaptions(.0533f, .08f, 0, PortableCaptionStyle.SYSTEM)
    private val local = PortableManualMatch(checkNotNull(WatchPublicIdentity.fromMatch("tt1234567", false)))
    private val foreign = PortableManualMatch(checkNotNull(WatchPublicIdentity.fromMatch("tt7654321", true)))

    @Test fun newSectionsRemainOptInAndOlderInputsDoNotResetLiveValues() {
        val current = PortableBackupBundle(c, emptyList(), PortableGeneralSettings(false), listOf(local))
        val incoming = PortableBackupBundle(c.copy(delayMs = 200), emptyList(), PortableGeneralSettings(true), listOf(foreign))
        val preview = previewPortableRestore(current, incoming)
        assertTrue(preview.hasGeneralChanges)
        assertEquals(current, preview.capturedCurrent())
        assertEquals(incoming, preview.capturedIncoming())
        assertEquals(current, preview.mergeCandidate(false))
        assertEquals(current.copy(general = incoming.general), preview.mergeCandidate(false, includeIncomingGeneral = true))
        assertEquals(current.copy(manualMatches = listOf(local, foreign)), preview.mergeCandidate(false, includeIncomingManualMatches = true))
        val older = previewPortableRestore(current, PortableBackupBundle(c, emptyList()))
        assertFalse(older.hasGeneralChanges)
        assertEquals(current, older.mergeCandidate(false, includeIncomingGeneral = true, includeIncomingManualMatches = true))
    }

    @Test fun unresolvedPublicSuggestionConflictsNeverReplaceAnExistingChoice() {
        val conflict = PortableManualMatch(checkNotNull(WatchPublicIdentity.fromMatch(local.identity.imdbId, true)))
        val current = PortableBackupBundle(c, emptyList(), manualMatches = listOf(local))
        val incoming = PortableBackupBundle(c, emptyList(), manualMatches = listOf(conflict))
        val preview = previewPortableRestore(current, incoming)
        assertTrue(preview.hasManualMatchConflicts)
        assertEquals(current, preview.mergeCandidate(false))
        assertThrows(IOException::class.java) { preview.mergeCandidate(false, includeIncomingManualMatches = true) }
        assertThrows(IOException::class.java) { previewPortableRestore(current, incoming.copy(manualMatches = listOf(conflict, local))) }
    }
}
