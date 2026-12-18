package com.mangoloads.player.ui.library

import org.junit.Assert.assertEquals
import org.junit.Test

class LibraryLaunchPresentationTest {
    private val folder = FolderUiState(LocalFolder("tree", "Library"), busy = false)
    private val session = LibrarySessionState(tree = "tree")

    @Test fun restoreNeverShowsSetupOrEmptyBeforeAuthoritativeResults() {
        assertEquals(LibraryLaunchSurface.RESTORING, libraryLaunchSurface(FolderUiState(), session, null, false, false))
        assertEquals(LibraryLaunchSurface.RESTORING, libraryLaunchSurface(folder, session, "tree", true, false))
        assertEquals(LibraryLaunchSurface.RESTORING, libraryLaunchSurface(folder, session, "old", true, true))
        assertEquals(LibraryLaunchSurface.CATALOGUE, libraryLaunchSurface(folder, session, "tree", true, true))
        assertEquals(LibraryLaunchSurface.CATALOGUE, libraryLaunchSurface(folder, session.copy(hasCompletedScan = true), "tree", true, false))
    }

    @Test fun errorsAndDeadlineRemainDistinct() {
        assertEquals(LibraryLaunchSurface.SETUP, libraryLaunchSurface(FolderUiState(busy = false), session, null, false, false))
        assertEquals(LibraryLaunchSurface.RECONNECT, libraryLaunchSurface(FolderUiState(busy = false, error = true, reconnectRequired = true), session, null, false, false))
        assertEquals(LibraryLaunchSurface.RETRY, libraryLaunchSurface(folder, session.copy(hasError = true), "tree", true, false))
        assertEquals(1L, launchDiagnosticDelayMs(100, 5_099))
        assertEquals(0L, launchDiagnosticDelayMs(100, 5_100))
    }
}
