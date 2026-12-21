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

internal data class PreviewInput(
    val visible: Boolean, val foreground: Boolean, val focused: Boolean,
    val modal: Boolean, val settled: Boolean, val powerAllowed: Boolean,
    val sourceEligible: Boolean, val consentRequired: Boolean = false,
    val consent: Boolean = false, val protected: Boolean = false,
)

internal fun previewPosterReason(input: PreviewInput): PreviewPosterReason? = when {
    input.protected -> PreviewPosterReason.PROTECTED
    !input.foreground || !input.focused || !input.visible || input.modal || !input.settled || !input.powerAllowed -> PreviewPosterReason.OFFSCREEN
    !input.sourceEligible -> PreviewPosterReason.NO_SOURCE
    input.consentRequired && !input.consent -> PreviewPosterReason.DENIED
    else -> null
}

/** One decorative decoder at a time. Late callbacks cannot change a newer owner. */
internal class PreviewCoordinator {
    private val mutableOwner = MutableStateFlow<PreviewLease?>(null)
    val owner = mutableOwner.asStateFlow()
    private val mutableSession = MutableStateFlow(PreviewSession(null, PreviewPresentation.Released))
    val session = mutableSession.asStateFlow()
    private var sequence = 0L
    private val mutableOnlineReservation = MutableStateFlow<Long?>(null)
    val onlineReservation = mutableOnlineReservation.asStateFlow()

    @Synchronized fun reserveOnline(): Long? {
        if (mutableOnlineReservation.value != null) return null
        val token = ++sequence
        mutableOnlineReservation.value = token
        return token
    }

    @Synchronized fun releaseOnline(token: Long) {
        if (mutableOnlineReservation.value == token) mutableOnlineReservation.value = null
    }


    @Synchronized fun acquire(key: PreviewOwnerKey): PreviewLease? {
        if (mutableOwner.value != null || (mutableOnlineReservation.value != null && key.route != "online")) return null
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
