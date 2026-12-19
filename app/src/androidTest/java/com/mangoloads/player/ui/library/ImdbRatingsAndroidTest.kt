package com.mangoloads.player.ui.library

import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.util.zip.GZIPOutputStream

class ImdbRatingsAndroidTest {
    @Test(timeout = 30_000)
    fun privateImportRematchesAndRetainsPreviousDataOnFailure() = runBlocking {
        val base = InstrumentationRegistry.getInstrumentation().targetContext
        val root = File.createTempFile("ratings-test-", "", base.cacheDir).apply {
            check(delete() && mkdir())
        }
        val context = object : ContextWrapper(base) {
            override fun getNoBackupFilesDir(): File = root
        }
        try {
            val data = File(root, "fixture.gz")
            GZIPOutputStream(data.outputStream()).bufferedWriter().use {
                it.write("tconst\taverageRating\tnumVotes\n")
                it.write("tt1234567\t8.4\t12345\n")
                it.write("tt7654321\t7.1\t987\n")
            }
            ImdbRatings.clear(context)
            ImdbRatings.match(context, setOf("tt1234567"))
            ImdbRatings.import(context, Uri.fromFile(data))
            val first = checkNotNull(ImdbRatings.snapshot.value)
            assertEquals(ImdbRating(84, 12345), first.ratings["tt1234567"])
            assertNull(first.ratings["tt7654321"])
            val listing = readListing(JSONObject().put("id", "tt1234567"))
            assertEquals(8.4, checkNotNull(listing.displayAudienceScore(first)).value, 0.001)
            val override = readListing(JSONObject().put("id", "tt1234567").put("localImdbScore", "9.2"))
            assertEquals(9.2, checkNotNull(override.displayAudienceScore(first)).value, 0.001)
            val corrupt = File(root, "corrupt.gz").apply { writeText("invalid gzip") }
            ImdbRatings.import(context, Uri.fromFile(corrupt))
            assertEquals(first, ImdbRatings.snapshot.value)
            assertTrue(ImdbRatings.status.value.contains("failed"))
            val reopened = object : ContextWrapper(base) {
                override fun getNoBackupFilesDir(): File = root
            }
            ImdbRatings.match(reopened, setOf("tt1234567", "tt7654321"))
            assertEquals(ImdbRating(71, 987), ImdbRatings.snapshot.value?.ratings?.get("tt7654321"))
            ImdbRatings.clear(reopened)
            assertNull(ImdbRatings.snapshot.value)
            assertFalse(File(root, "imdb-ratings/ratings.tsv.gz").exists())
            assertTrue(data.exists())
        } finally {
            ImdbRatings.clear(context)
            root.deleteRecursively()
        }
    }
}
