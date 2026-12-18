package com.mangoloads.player.ui.player

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** These identifiers stay in memory and never enter diagnostics. */
internal data class PreviewOwnerKey(val tree: String, val route: String, val title: String)
internal data class PreviewLease(val owner: PreviewOwnerKey, val attempt: Long)

internal enum class PreviewPosterReason { NO_SOURCE, OFFSCREEN, DENIED, OFFLINE, PROTECTED, TIMEOUT, DECODER }
internal sealed interface PreviewPresentation {
    data class Poster(val reason: PreviewPosterReason) : PreviewPresentation
    data object Preparing : PreviewPresentation
    data object VisibleMuted : PreviewPresentation
    data object VisibleAudible : PreviewPresentation
    data object Buffering : PreviewPresentation
    data object Failed : PreviewPresentation
    data object Released : PreviewPresentation
}

/** One decorative decoder at a time. Late callbacks cannot change a newer owner. */
internal class PreviewCoordinator {
    private val mutableOwner = MutableStateFlow<PreviewLease?>(null)
    val owner = mutableOwner.asStateFlow()
    private var sequence = 0L

    @Synchronized fun acquire(key: PreviewOwnerKey): PreviewLease? {
        if (mutableOwner.value != null) return null
        return PreviewLease(key, ++sequence).also { mutableOwner.value = it }
    }

    @Synchronized fun owns(lease: PreviewLease): Boolean = mutableOwner.value == lease

    @Synchronized fun release(lease: PreviewLease) {
        if (mutableOwner.value == lease) mutableOwner.value = null
    }

    companion object { val shared = PreviewCoordinator() }
}
