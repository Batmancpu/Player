package com.mangoloads.player.ui.library

import android.media.MediaExtractor
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OpeningAudioDecodeAndroidTest {
    @Test(timeout = 30_000)
    fun ownedAacProducesBoundedMarksWithoutStartingPlayback() {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val clip = File.createTempFile("owned-opening-fixture-", ".mp4", instrument.targetContext.cacheDir)
        try {
            instrument.context.assets.open("synthetic-video.mp4").use { source ->
                clip.outputStream().use(source::copyTo)
            }
            var diagnostic = "no reason"
            val found = runBlocking { withContext(Dispatchers.IO) {
                withOwnedExtractor(clip) { extractor ->
                    decodeOpeningMarks(extractor, 30_000L, diagnostic = { diagnostic = it }) { true }
                }
            } }
            assertNotNull("Own-fixture AAC must decode to real local spectral marks: $diagnostic", found)
            assertTrue("The owned decoder must expose actual packet and timestamp evidence", diagnostic.startsWith("decoded marks:"))
            android.util.Log.i("OwnedOpeningFixture", diagnostic)
            val marks = checkNotNull(found)
            assertTrue("The grid has at most 60 half-second marks for a 30-second source", marks.size in 26..60)
            assertTrue("The expected tone yields at least 24 usable local marks", marks.count { it != null } >= 24)
            assertNull(withOwnedExtractor(clip) { decodeOpeningMarks(it, 35_000L) { true } })
            assertNull(withOwnedExtractor(clip) { decodeOpeningMarks(it, 30_000L) { false } })
        } finally { clip.delete() }
    }

    private fun <T> withOwnedExtractor(clip: File, action: (MediaExtractor) -> T): T {
        val extractor = MediaExtractor()
        return try {
            extractor.setDataSource(clip.absolutePath)
            action(extractor)
        } finally { extractor.release() }
    }
}
