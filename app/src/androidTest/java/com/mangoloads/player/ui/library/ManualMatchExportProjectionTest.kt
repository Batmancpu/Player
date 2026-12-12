package com.mangoloads.player.ui.library

import java.io.IOException
import org.junit.Assert.*
import org.junit.Test

class ManualMatchExportProjectionTest {
    @Test fun confirmedPublicIdsOnlyAndDifferentLocalEditionsDeduplicate() {
        val projected = projectConfirmedManualMatches(linkedMapOf(
            "file:/private/local/movie-a" to """{"manual":true,"id":"tt1234567","poster":"file:///private/poster","name":"not portable"}""",
            "file:/private/local/movie-b" to """{"manual":true,"id":"tt1234567"}""",
            "series:private-folder" to """{"manual":true,"id":"tt7654321","data":"not portable"}""",
            "series:generated" to """{"manual":false,"id":"tt1111111"}""",
            "file:wrong-type" to """{"manual":"true","id":"tt3333333"}""",
            "file:legacy" to """{"id":"tt4444444"}""",
            "local-sidecar:file:private" to """{"manual":true,"id":"tt5555555"}""",
            "file:invalid" to """{"manual":true,"id":"content://not-a-public-id"}""",
        ))
        assertEquals(listOf("imdb:movie:tt1234567","imdb:series:tt7654321"), projected.map { it.identity.key })
    }

    @Test fun samePublicIdInConflictingKindsRefusesTheSnapshot() {
        assertThrows(IOException::class.java) {
            projectConfirmedManualMatches(mapOf(
                "file:movie" to """{"manual":true,"id":"tt1234567"}""",
                "series:series" to """{"manual":true,"id":"tt1234567"}""",
            ))
        }
    }
}
