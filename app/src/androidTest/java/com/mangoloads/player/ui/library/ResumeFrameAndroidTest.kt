package com.mangoloads.player.ui.library

import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ResumeFrameAndroidTest {
    private val instrument get() = InstrumentationRegistry.getInstrumentation()

    @Test(timeout = 25_000)
    fun extractsObservedTimestampAndCorrectColorsFromSyntheticSdr() = runBlocking {
        val app = instrument.targetContext
        val file = File.createTempFile("resume-proof", ".mp4", app.cacheDir)
        SyntheticSafProvider.reset()
        try {
            instrument.context.assets.open("resume-sdr-proof.mp4").use { input ->
                file.outputStream().use { input.copyTo(it) }
            }
            SyntheticSafProvider.playbackFile = file
            val local = Uri.parse("content://com.mangoloads.player.synthetic/video")
            var rejection: ResumeFrameRejection? = null
            val frame = checkNotNull(LocalResumeFrameExtractor.decodeGrantedContent(app, local, 2_725L) { rejection = it }) {
                "Synthetic SDR frame unavailable: $rejection"
            }
            assertTrue("Timestamp must describe a decoded frame", frame.presentationTimeMs in 2_000L..3_500L)
            assertNotEquals(2_725L, frame.presentationTimeMs)
            val bitmap = checkNotNull(BitmapFactory.decodeByteArray(frame.jpeg, 0, frame.jpeg.size))
            try {
                assertTrue(bitmap.height in 1..224)
                val center = bitmap.getPixel(bitmap.width / 2, bitmap.height / 2)
                assertTrue("Blue section rather than generic first/red frame", Color.blue(center) > Color.red(center) + 60)
            } finally {
                bitmap.recycle()
            }
        } finally {
            SyntheticSafProvider.reset()
            file.delete()
        }
        Unit
    }

    @Test(timeout = 10_000)
    fun cachedFrameRequiresExactCheckpointAndEditionAfterIndependentRead() = runBlocking {
        val app = instrument.targetContext
        val edition = ResumeFrameEdition("synthetic-tree", "synthetic-edition", 3711L, 100L)
        val frame = ObservedResumeFrame(3_000L, byteArrayOf(1, 2, 3, 4))
        assertTrue(ResumeFrameCache.store(app, edition, 2_725L, frame))
        val reopened = checkNotNull(ResumeFrameCache.load(app, edition, 2_725L))
        assertEquals(frame.presentationTimeMs, reopened.presentationTimeMs)
        assertArrayEquals(frame.jpeg, reopened.jpeg)
        assertNull(ResumeFrameCache.load(app, edition, 2_726L))
        assertNull(ResumeFrameCache.load(app, edition.copy(modifiedAtMs = 101L), 2_725L))
        assertNull(ResumeFrameCache.load(app, edition.copy(tree = "different-tree"), 2_725L))
        assertFalse(ResumeFrameCache.store(app, edition, 20_000L, frame))
        val other = edition.copy(tree = "different-tree")
        assertTrue(ResumeFrameCache.store(app, other, 2_725L, frame))
        try {
            assertEquals(GeneratedCacheUsage(1, 28L), ResumeShelfFrames.usageForTree(app, edition.tree))
            ResumeShelfFrames.clearTree(app, edition.tree)
            assertEquals(GeneratedCacheUsage(), ResumeShelfFrames.usageForTree(app, edition.tree))
            assertEquals(GeneratedCacheUsage(1, 28L), ResumeShelfFrames.usageForTree(app, other.tree))
            assertNull(ResumeFrameCache.load(app, edition, 2_725L))
            assertArrayEquals(frame.jpeg, ResumeFrameCache.load(app, other, 2_725L)?.jpeg)
        } finally {
            ResumeShelfFrames.clearTree(app, other.tree)
        }
    }

    @Test(timeout = 10_000)
    fun refusesAnUnselectedTreeAndARemoteUriBeforeExtraction() = runBlocking {
        val app = instrument.targetContext
        val unselected = "content://com.android.externalstorage.documents/tree/primary%3Aunselected-proof"
        val documentId = "primary:unselected-proof/synthetic.mp4"
        assertNull(LocalResumeFrameExtractor.capture(app, Uri.parse(unselected), documentId, 1_000L))
        assertNull(ResumeShelfFrames.load(app, unselected, documentId, 1_000L))
        assertNull(LocalResumeFrameExtractor.decodeGrantedContent(app,
            Uri.parse("https://example.invalid/fake.mp4"), 1_000L))
    }
}
