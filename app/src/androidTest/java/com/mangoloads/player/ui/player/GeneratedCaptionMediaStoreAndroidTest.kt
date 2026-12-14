package com.mangoloads.player.ui.player

import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.ContentDataSource
import androidx.media3.datasource.DataSpec
import androidx.test.platform.app.InstrumentationRegistry
import com.mangoloads.player.ui.library.WatchPublicIdentity
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

@OptIn(UnstableApi::class)
class GeneratedCaptionMediaStoreAndroidTest {
    @Test fun commitsTwoDistinctCaptionChoicesForOneVerifiedBindingAndServesThemOffline() = runBlocking {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val key = SubtitleQueueKey(WatchEditionIdentity.fromVerifiedDocument(
            "test-owned-tree", "test-owned-edition-${UUID.randomUUID()}", 100, 200)!!,
            WatchPublicIdentity.fromMatch("tt1234567", false)!!)
        val revised = key.copy(edition = WatchEditionIdentity.fromVerifiedDocument(
            "test-owned-tree", "test-owned-edition-revised-${UUID.randomUUID()}", 100, 201)!!)
        val corrected = key.copy(identity = WatchPublicIdentity.fromMatch("tt1234568", false)!!)
        val folder = File(app.filesDir, "generated-subtitles-v1/${SubtitleLedgerToken.derive(key).binding}")
        assertFalse(folder.exists())
        val provider = app.packageManager.resolveContentProvider("${app.packageName}.imported-subtitles", 0)
        assertNotNull(provider)
        assertFalse("The content provider must not be exported", provider!!.exported)
        fun subtitle(name: String, line: String): ValidatedSubtitleDownload =
            SubtitleDownloadValidation.read(name, line.byteInputStream())!!.single()
        fun readByActualMediaSource(uri: String): String {
            val source = ContentDataSource(app)
            return try {
                source.open(DataSpec(Uri.parse(uri)))
                val buffer = ByteArray(128)
                val output = ByteArrayOutputStream()
                while (true) {
                    val available = source.read(buffer, 0, buffer.size)
                    if (available < 0) break
                    assertTrue(available > 0)
                    output.write(buffer, 0, available)
                }
                output.toString(Charsets.UTF_8.name())
            } finally {
                source.close()
            }
        }
        try {
            val firstText = "1\n00:00:00,250 --> 00:00:01,100\nOwned first caption.\n"
            val secondText = "WEBVTT\n\n00:00.250 --> 00:01.100\nOwned alternate caption.\n"
            val first = subtitle("filename not stored.srt", firstText)
            val repetition = subtitle("duplicate.srt", firstText.replace("\n", "\r\n"))
            val second = subtitle("another provider name.vtt", secondText)
            val third = subtitle("an ignored third caption.srt", firstText.replace("first", "third"))
            val saved = GeneratedCaptionMediaStore.save(app, key, listOf(first, repetition, second, third)) { true }
            assertEquals(listOf(first.digest, second.digest), saved.map { it.contentDigest })
            assertEquals(listOf(firstText, secondText), saved.map { readByActualMediaSource(it.uri) })
            assertTrue(saved.all { Uri.parse(it.uri).scheme == "content" })
            assertEquals(saved, GeneratedCaptionMediaStore.tracks(app, key))
            assertTrue(GeneratedCaptionMediaStore.tracks(app, revised).isEmpty())
            assertTrue(GeneratedCaptionMediaStore.tracks(app, corrected).isEmpty())
            assertFalse(folder.list()!!.any { "provider" in it || "filename" in it || "tt1234567" in it })
            val firstFile = File(folder, "${first.digest}.srt")
            firstFile.writeText("owned fixture deliberately changed after commit")
            val refused = runCatching { GeneratedCaptionMediaStore.tracks(app, key) }
            assertTrue(refused.exceptionOrNull() is IOException)
        } finally {
            folder.deleteRecursively()
        }
    }
    @Test fun failedReplacementKeepsThePreviouslyPublishedCaption() = runBlocking {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val key = SubtitleQueueKey(WatchEditionIdentity.fromVerifiedDocument(
            "test-owned-tree", "test-owned-replacement-${UUID.randomUUID()}", 110, 210)!!,
            WatchPublicIdentity.fromMatch("tt1234567", false)!!)
        val folder = File(app.filesDir, "generated-subtitles-v1/${SubtitleLedgerToken.derive(key).binding}")
        assertFalse(folder.exists())
        try {
            val sample = "1\n00:00:00,250 --> 00:00:01,100\nOwned caption one.\n"
            val first = SubtitleDownloadValidation.read("first.srt", sample.byteInputStream())!!.single()
            val second = SubtitleDownloadValidation.read("second.srt", sample.replace("one", "two").byteInputStream())!!.single()
            val current = GeneratedCaptionMediaStore.save(app, key, listOf(first)) { true }
            assertEquals(listOf(first.digest), current.map { it.contentDigest })
            File(folder, "${second.digest}.srt").writeText("owned damaged unpublished caption")
            assertTrue(runCatching { GeneratedCaptionMediaStore.save(app, key, listOf(first, second)) { true } }
                .exceptionOrNull() is IOException)
            assertEquals(current, GeneratedCaptionMediaStore.tracks(app, key))
        } finally {
            folder.deleteRecursively()
        }
    }


    @Test fun toppingUpKeepsTheOriginalChoiceAndDoesNotPublishAfterScopeLoss() = runBlocking {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val key = SubtitleQueueKey(WatchEditionIdentity.fromVerifiedDocument(
            "test-owned-tree", "test-owned-top-up-${UUID.randomUUID()}", 111, 211)!!,
            WatchPublicIdentity.fromMatch("tt1234567", false)!!)
        val folder = File(app.filesDir, "generated-subtitles-v1/${SubtitleLedgerToken.derive(key).binding}")
        try {
            fun caption(text: String) = checkNotNull(SubtitleDownloadValidation.read("owned.srt",
                "1\n00:00:00,250 --> 00:00:01,100\nOwned $text caption.\n".byteInputStream())).single()
            val first = caption("first")
            val second = caption("alternate")
            val third = caption("third")
            val saved = GeneratedCaptionMediaStore.save(app, key, listOf(first)) { true }.single()
            val original = File(folder, "${first.digest}.srt")
            val originalBytes = original.readBytes()
            val originalModified = original.lastModified()
            var checks = 0
            assertTrue(GeneratedCaptionMediaStore.save(app, key, listOf(second), retainReady = true) {
                ++checks == 1
            }.isEmpty())
            assertEquals(listOf(saved), GeneratedCaptionMediaStore.tracks(app, key))

            val topped = GeneratedCaptionMediaStore.save(app, key, listOf(first, second, third), retainReady = true) { true }
            assertEquals(saved, topped.first())
            assertEquals(listOf(first.digest, second.digest), topped.map(GeneratedCaptionTrack::contentDigest))
            assertArrayEquals(originalBytes, original.readBytes())
            assertEquals(originalModified, original.lastModified())
            assertEquals(topped, GeneratedCaptionMediaStore.save(app, key, listOf(third), retainReady = true) { true })
            assertFalse(File(folder, "${third.digest}.srt").exists())
            assertEquals(topped, GeneratedCaptionMediaStore.tracks(app, key))
        } finally {
            folder.deleteRecursively()
        }
    }

}
