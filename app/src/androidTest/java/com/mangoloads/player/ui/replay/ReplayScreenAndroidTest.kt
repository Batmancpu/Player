package com.mangoloads.player.ui.replay

import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.data.backup.PortableBackupRuntime
import com.mangoloads.player.ui.cinema.CinemaLibrary
import com.mangoloads.player.ui.library.PreviewTestActivity
import com.mangoloads.player.ui.library.ReplayCatalogueFacts
import com.mangoloads.player.ui.library.RevisionBoundMovieWatchMetadata
import com.mangoloads.player.ui.library.WatchMatchEvidence
import com.mangoloads.player.ui.library.WatchPublicIdentity
import com.mangoloads.player.ui.library.WatchPublicMatch
import com.mangoloads.player.ui.player.WatchArchiveCheckpoint
import com.mangoloads.player.ui.player.WatchEditionIdentity
import com.mangoloads.player.ui.player.WatchSessionArchive
import com.mangoloads.player.ui.theme.PlayerTheme
import java.io.File
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ReplayScreenAndroidTest {
    @get:Rule val rule = createAndroidComposeRule<PreviewTestActivity>()

    @Test(timeout = 60_000)
    fun opensReplayFromTheRealLibraryProfileAndCanChangePeriodAndTurnAStoryPage() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val app = instrumentation.targetContext
        val session = UUID.randomUUID()
        val owned = File(app.noBackupFilesDir, "watch-history-v1/$session.checkpoint")
        val public = checkNotNull(WatchPublicIdentity.fromMatch("tt78787870", false))
        val edition = WatchEditionIdentity.fromDigest(ByteArray(WatchEditionIdentity.BYTE_COUNT) { 12 })
        val movie = RevisionBoundMovieWatchMetadata(WatchPublicMatch(public, WatchMatchEvidence.USER_CONFIRMED), null, null, null)
        val facts = checkNotNull(ReplayCatalogueFacts.fromVerifiedCatalogue(title = "Owned Midnight Film",
            releaseYear = 2021, genres = listOf("Mystery"), actors = listOf("Owned Actor")))

        fun waitFor(text: String) {
            rule.waitUntil(10_000) { rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
        }

        fun capture(phase: String) {
            val dir = "/sdcard/Download/player-preview-screens"
            for (command in listOf("mkdir -p $dir", "screencap -p $dir/i03-replay-$phase.png")) {
                ParcelFileDescriptor.AutoCloseInputStream(instrumentation.uiAutomation.executeShellCommand(command)).use {
                    it.readBytes()
                }
            }
        }

        try {
            runBlocking {
                PortableBackupRuntime.recovery(app).withSettledStores {
                    WatchSessionArchive.checkpoint(app, session,
                        WatchArchiveCheckpoint(720_000L, true, edition, true, movie, Instant.now().toEpochMilli(),
                            catalogue = facts))
                }
            }
            val summary = runBlocking { readLocalReplay(app, ReplayPeriod.ALL_TIME) }
            assertTrue(summary.history.any { it.title == public && it.playedMs == 720_000L && it.completed })
            rule.setContent {
                PlayerTheme {
                    CinemaLibrary(tree = "owned-test-catalogue", folderName = "Owned fixture library",
                        titles = emptyList(), onPlay = {})
                }
            }
            rule.onAllNodesWithContentDescription("Open settings").onFirst().performClick()
            waitFor("Open Replay")
            rule.onNodeWithText("Open Replay").assertIsDisplayed().performClick()
            waitFor("Replay")
            rule.onNodeWithText("Replay").assertIsDisplayed()
            rule.onNodeWithText("This year").performClick()
            waitFor("All time")
            rule.onNodeWithText("All time").performClick()
            waitFor("Actual time watched")
            capture("summary")
            val scroll = rule.onNodeWithTag("replay-summary-list")
            scroll.performScrollToNode(hasText("Owned Midnight Film"))
            rule.onNodeWithText("Owned Midnight Film").assertIsDisplayed()
            scroll.performScrollToIndex(0)
            rule.onNodeWithText("Open your story").assertIsDisplayed().performClick()
            waitFor("Close story")
            rule.onNodeWithText("Next").performClick()
            val finish = "${summary.completedSessions} finished"
            waitFor(finish)
            rule.onNodeWithText(finish).assertIsDisplayed()
            capture("story")
            rule.onNodeWithText("Close story").performClick()
            waitFor("Actual time watched")
            rule.onNodeWithText("Back").performClick()
            waitFor("Library Settings")
            rule.onNodeWithText("Library Settings").assertIsDisplayed()
        } finally {
            owned.delete()
        }
    }
}
