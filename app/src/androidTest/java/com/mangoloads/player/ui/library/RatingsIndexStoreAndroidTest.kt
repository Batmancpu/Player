package com.mangoloads.player.ui.library

import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import android.content.Intent
import java.io.File
import java.io.IOException
import java.util.zip.GZIPOutputStream

class RatingsIndexStoreAndroidTest {
    private fun fixture(root: File, name: String, rows: String): File =
        File(root, name).also { file ->
            GZIPOutputStream(file.outputStream()).bufferedWriter().use {
                it.write("tconst\taverageRating\tnumVotes\n")
                it.write(rows)
            }
        }

    @Test(timeout = 120_000)
    fun migrationReopenReplacementAndClearKeepGenerationsConsistent() = runBlocking {
        val cache = InstrumentationRegistry.getInstrumentation().targetContext.cacheDir
        val root = File.createTempFile("index-test-", "", cache).apply { check(delete() && mkdir()) }
        try {
            val legacy = fixture(root, "ratings.tsv.gz", "tt0123456\t8.4\t123\ntt7654321\t7.1\t9\n")
            legacy.setLastModified(1_700_000_000_000L)
            val legacyDate = legacy.lastModified()
            val store = RatingsIndexStore(root, clock = { 1_800_000_000_000L })
            assertEquals(legacyDate, store.recover())
            val events = mutableListOf<RatingsProbeEvent>()
            val reopened = RatingsIndexStore(root, probe = { events.add(it) })
            assertEquals(legacyDate, reopened.recover())
            val ids = (0..10000).map { "tt" + it.toString().padStart(7, '0') }.toSet()
            val initial = checkNotNull(reopened.read(ids + setOf("tt0123456", "tt7654321")))
            assertEquals(ImdbRating(84, 123), initial.second["tt0123456"])
            assertEquals(ImdbRating(71, 9), initial.second["tt7654321"])
            assertTrue(checkNotNull(reopened.read(emptySet())).second.isEmpty())
            repeat(100) { reopened.read(setOf("tt0123456")) }
            assertEquals(102, events.count { it.stage == RatingsProbeStage.INDEX_QUERY })
            assertEquals(0, events.count { it.stage == RatingsProbeStage.GZIP_PARSE })
            repeat(100) { assertTrue(reopened.read(setOf("tt9999999"))!!.second.isEmpty()) }
            val conflict = fixture(root, "conflict.gz", "tt0123456\t8.4\t123\ntt0123456\t8.5\t123\n")
            try {
                reopened.install(conflict)
                fail("Conflicting duplicates must fail")
            } catch (_: IOException) { }
            assertEquals(initial, reopened.read(ids + setOf("tt0123456", "tt7654321")))
            val replacement = fixture(root, "replacement.gz", "tt0123456\t9.1\t5\ntt9999999\t9.3\t7\n")
            reopened.install(replacement)
            assertEquals(ImdbRating(91, 5), reopened.read(setOf("tt0123456"))?.second?.get("tt0123456"))
            assertEquals(ImdbRating(93, 7), reopened.read(setOf("tt9999999"))?.second?.get("tt9999999"))
            reopened.clear()
            val afterClear = RatingsIndexStore(root)
            assertNull(afterClear.recover())
            assertNull(afterClear.read(setOf("tt0123456")))
            assertTrue(replacement.isFile)
            assertFalse(legacy.exists())
        } finally { root.deleteRecursively() }
    }

    @Test(timeout = 60_000)
    fun activeIndexRecoversAfterIsolatedTargetProcessIsForceStopped() = runBlocking {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val target = instrumentation.targetContext
        val testPackage = instrumentation.context.packageName
        assertNotEquals("Instrumentation must control a separate target process", testPackage, target.packageName)
        val root = File.createTempFile("index-process-death-", "", target.cacheDir)
            .apply { check(delete() && mkdir()) }
        try {
            val source = fixture(root, "synthetic-ratings.gz", "tt0123456\t8.4\t123\ntt7654321\t7.1\t9\n")
            val result = File(root, "controller-result.txt")
            target.startService(Intent(target, RatingsIndexProcessControllerService::class.java)
                .putExtra(RatingsIndexProcessControllerService.ROOT, root.absolutePath)
                .putExtra(RatingsIndexProcessControllerService.SOURCE, source.absolutePath)
                .putExtra(RatingsIndexProcessControllerService.RESULT, result.absolutePath))
            val deadline = android.os.SystemClock.elapsedRealtime() + 20_000
            while (!result.isFile && android.os.SystemClock.elapsedRealtime() < deadline) Thread.sleep(25)
            assertTrue("Separate ratings controller did not finish", result.isFile)
            val outcome = result.readText().split(':')
            assertEquals("ok", outcome.first())
            val pidText = outcome.getOrNull(1)
            assertNotNull("Controller process did not report a pid", pidText)
            val controllerPid = pidText!!.toInt()
            assertNotEquals("Controller must have its own process", android.os.Process.myPid(), controllerPid)

            // Kill only the debug-only ratings controller process. The test process and app data remain intact.
            android.os.Process.killProcess(controllerPid)
            val processDeadline = android.os.SystemClock.elapsedRealtime() + 5_000
            while (File("/proc/$controllerPid").exists() && android.os.SystemClock.elapsedRealtime() < processDeadline)
                Thread.sleep(25)
            assertFalse("Ratings controller process remained alive", File("/proc/$controllerPid").exists())

            val afterRestart = RatingsIndexStore(root)
            assertNotNull(afterRestart.recover())
            assertEquals(ImdbRating(84, 123), afterRestart.read(setOf("tt0123456"))?.second?.get("tt0123456"))
            assertEquals(ImdbRating(71, 9), afterRestart.read(setOf("tt7654321"))?.second?.get("tt7654321"))
        } finally {
            root.deleteRecursively()
        }
    }
}
