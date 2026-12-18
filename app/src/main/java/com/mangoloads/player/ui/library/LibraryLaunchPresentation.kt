package com.mangoloads.player.ui.library

/** The first usable surface for the currently selected tree. */
internal enum class LibraryLaunchSurface { RESTORING, SETUP, RECONNECT, RETRY, CATALOGUE }

internal fun libraryLaunchSurface(
    folder: FolderUiState,
    session: LibrarySessionState,
    snapshotTree: String?,
    snapshotMatchesMedia: Boolean,
    snapshotHasTitles: Boolean,
): LibraryLaunchSurface {
    if (folder.busy) return LibraryLaunchSurface.RESTORING
    if (folder.reconnectRequired || folder.unsupported || folder.forgetFailed) return LibraryLaunchSurface.RECONNECT
    if (folder.error) return LibraryLaunchSurface.RETRY
    val tree = folder.folder?.tree ?: return LibraryLaunchSurface.SETUP
    if (session.tree != tree) return LibraryLaunchSurface.RESTORING
    if (snapshotTree == tree && snapshotMatchesMedia && snapshotHasTitles) return LibraryLaunchSurface.CATALOGUE
    if (session.hasError) return LibraryLaunchSurface.RETRY
    if (snapshotTree != tree || !snapshotMatchesMedia || !session.hasCompletedScan) {
        return LibraryLaunchSurface.RESTORING
    }
    return LibraryLaunchSurface.CATALOGUE
}

/** Rotation and changes of stage do not restart the launch deadline. */
internal fun launchDiagnosticDelayMs(startMs: Long, nowMs: Long): Long =
    (5_000L - (nowMs - startMs).coerceAtLeast(0L)).coerceIn(0L, 5_000L)
