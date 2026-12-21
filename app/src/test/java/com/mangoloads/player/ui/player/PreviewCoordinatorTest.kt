package com.mangoloads.player.ui.player

import org.junit.Assert.*
import org.junit.Test

class PreviewCoordinatorTest {
    @Test fun onlyCurrentLeaseCanReleaseAndLateCallbacksCannotAffectNextOwner() {
        val coordinator = PreviewCoordinator()
        val key = PreviewOwnerKey("tree", "home", "title")
        val first = coordinator.acquire(key)!!
        assertNull(coordinator.acquire(key.copy(route = "details")))
        coordinator.release(first)
        val next = coordinator.acquire(key.copy(route = "details"))!!
        coordinator.release(first)
        assertFalse(coordinator.owns(first))
        assertTrue(coordinator.owns(next))
        coordinator.release(next)
        assertNull(coordinator.owner.value)
    }
    @Test fun onlineReservationPreventsLocalReacquisitionUntilReleased() {
        val coordinator = PreviewCoordinator()
        val local = PreviewOwnerKey("tree", "home", "title")
        val first = coordinator.acquire(local)!!
        val reservation = coordinator.reserveOnline()!!
        assertNull(coordinator.reserveOnline())
        coordinator.release(first)
        assertNull(coordinator.acquire(local))
        val online = coordinator.acquire(PreviewOwnerKey("", "online", "public"))!!
        coordinator.releaseOnline(reservation + 1)
        assertNull(coordinator.acquire(local))
        coordinator.release(online)
        coordinator.releaseOnline(reservation)
        assertNotNull(coordinator.acquire(local))
    }

    @Test fun eligibilityRequiresForegroundSourceAndFreshConsent() {
        val input = PreviewInput(visible = true, foreground = true, focused = true, modal = false, settled = true, powerAllowed = true, sourceEligible = true)
        assertNull(previewPosterReason(input))
        assertEquals(PreviewPosterReason.OFFSCREEN, previewPosterReason(input.copy(focused = false)))
        assertEquals(PreviewPosterReason.OFFSCREEN, previewPosterReason(input.copy(modal = true)))
        assertEquals(PreviewPosterReason.NO_SOURCE, previewPosterReason(input.copy(sourceEligible = false)))
        assertEquals(PreviewPosterReason.DENIED, previewPosterReason(input.copy(consentRequired = true)))
        assertNull(previewPosterReason(input.copy(consentRequired = true, consent = true)))
        assertEquals(PreviewPosterReason.PROTECTED, previewPosterReason(input.copy(protected = true)))
    }

    @Test fun presentationRequiresCurrentLeaseAndValidPlaybackOrder() {
        val coordinator = PreviewCoordinator()
        val key = PreviewOwnerKey("tree", "home", "title")
        val first = coordinator.acquire(key)!!
        assertEquals(PreviewPresentation.Resolving, coordinator.session.value.presentation)
        assertFalse(coordinator.present(first, PreviewPresentation.VisibleAudible))
        assertTrue(coordinator.present(first, PreviewPresentation.Preparing))
        assertTrue(coordinator.present(first, PreviewPresentation.VisibleMuted))
        assertTrue(coordinator.present(first, PreviewPresentation.VisibleAudible))
        assertTrue(coordinator.present(first, PreviewPresentation.Buffering))
        assertFalse(coordinator.present(first, PreviewPresentation.VisibleAudible))
        assertTrue(coordinator.present(first, PreviewPresentation.VisibleMuted))
        assertTrue(coordinator.present(first, PreviewPresentation.Failed))
        assertFalse(coordinator.present(first, PreviewPresentation.VisibleMuted))
        coordinator.release(first)
        val second = coordinator.acquire(key.copy(route = "details"))!!
        assertFalse(coordinator.present(first, PreviewPresentation.Failed))
        assertEquals(second, coordinator.session.value.lease)
        coordinator.release(second)
        assertEquals(PreviewPresentation.Released, coordinator.session.value.presentation)
    }
}
