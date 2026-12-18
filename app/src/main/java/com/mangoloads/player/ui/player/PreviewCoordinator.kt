package com.mangoloads.player.ui.player

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** These identifiers stay in memory and never enter diagnostics. */
internal data class PreviewOwnerKey(val tree: String, val route: String, val title: String)
internal data class PreviewLease(val owner: PreviewOwnerKey, val attempt: Long)

internal enum class PreviewPosterReason { NO_SOURCE, OFFSCREEN, DENIED, OFFLINE, PROTECTED, TIMEOUT, DECODER, FINISHED }
internal sealed interface PreviewPresentation {
    data class Poster(val reason: PreviewPosterReason) : PreviewPresentation
    data object Resolving : PreviewPresentation
    data object Preparing : PreviewPresentation
    data object VisibleMuted : PreviewPresentation
    data object VisibleAudible : PreviewPresentation
    data object Buffering : PreviewPresentation
    data object Failed : PreviewPresentation
    data object Released : PreviewPresentation
}

internal data class PreviewSession(val lease: PreviewLease?, val presentation: PreviewPresentation)

/** One decorative decoder at a time. Late callbacks cannot change a newer owner. */
internal class PreviewCoordinator {
    private val mutableOwner = MutableStateFlow<PreviewLease?>(null)
    val owner = mutableOwner.asStateFlow()
    private val mutableSession = MutableStateFlow(PreviewSession(null, PreviewPresentation.Released))
    val session = mutableSession.asStateFlow()
    private var sequence = 0L

    @Synchronized fun acquire(key: PreviewOwnerKey): PreviewLease? {
        if (mutableOwner.value != null) return null
        val lease = PreviewLease(key, ++sequence)
        mutableSession.value = PreviewSession(lease, PreviewPresentation.Resolving)
        mutableOwner.value = lease
        return lease
    }

    @Synchronized fun owns(lease: PreviewLease): Boolean = mutableOwner.value == lease

    @Synchronized fun present(lease: PreviewLease, next: PreviewPresentation): Boolean {
        if (mutableOwner.value != lease) return false
        val current = mutableSession.value.presentation
        if (current == next) return true
        val permitted = when (current) {
            PreviewPresentation.Resolving -> next == PreviewPresentation.Preparing ||
                next is PreviewPresentation.Poster || next == PreviewPresentation.Failed
            PreviewPresentation.Preparing -> next == PreviewPresentation.VisibleMuted ||
                next == PreviewPresentation.Failed || next is PreviewPresentation.Poster
            PreviewPresentation.VisibleMuted, PreviewPresentation.VisibleAudible ->
                next == PreviewPresentation.VisibleMuted || next == PreviewPresentation.VisibleAudible ||
                    next == PreviewPresentation.Buffering || next == PreviewPresentation.Failed || next is PreviewPresentation.Poster
            PreviewPresentation.Buffering -> next == PreviewPresentation.VisibleMuted ||
                next == PreviewPresentation.Failed || next is PreviewPresentation.Poster
            is PreviewPresentation.Poster, PreviewPresentation.Failed, PreviewPresentation.Released -> false
        }
        if (!permitted) return false
        mutableSession.value = PreviewSession(lease, next)
        return true
    }

    @Synchronized fun release(lease: PreviewLease) {
        if (mutableOwner.value != lease) return
        mutableSession.value = PreviewSession(null, PreviewPresentation.Released)
        mutableOwner.value = null
    }

    companion object { val shared = PreviewCoordinator() }
}
