package com.mangoloads.player.ui.library

import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.util.zip.GZIPOutputStream

/** Synthetic, isolated workload. Reports aggregates only and never touches the installed library. */
class RatingsIndexStressAndroidTest {
    @Test(timeout = 180_000)
    fun repeatedOfflineReadsAndRestartsUseTheIndex() = runBlocking {
        val instrument = InstrumentationRegistry.getInstrumentation()
        val root = File.createTempFile("ratings-stress-", "", instrument.targetContext.cacheDir)
            .apply { check(delete() && mkdir()) }
        fun id(i: Int) = "tt" + (1000000 + i)
        try {
            val source = File(root, "synthetic.gz")
            GZIPOutputStream(source.outputStream()).bufferedWriter().use { out ->
                out.write("tconst\taverageRating\tnumVotes\n")
                repeat(10_000) { out.write("${id(it)}\t8.4\t123\n") }
            }
            val events = mutableListOf<RatingsProbeEvent>()
            val store = RatingsIndexStore(root, probe = { events.add(it) })
            store.install(source)
            assertEquals(1, events.count { it.stage == RatingsProbeStage.GZIP_PARSE })
            events.clear()
            for (size in listOf(0, 1, 400, 401, 10_000)) {
                val selected = (0 until size).map(::id).toSet()
                assertEquals(size, checkNotNull(store.read(selected)).second.size)
            }
            val samples = ArrayList<Long>()
            repeat(100) {
                val start = System.nanoTime()
                assertEquals(ImdbRating(84, 123), store.read(setOf(id(0)))?.second?.get(id(0)))
                samples.add(System.nanoTime() - start)
            }
            repeat(10) {
                val reopened = RatingsIndexStore(root, probe = { events.add(it) })
                assertNotNull(reopened.recover())
                assertEquals(ImdbRating(84, 123), reopened.read(setOf(id(it)))?.second?.get(id(it)))
            }
            assertEquals(0, events.count { it.stage == RatingsProbeStage.GZIP_PARSE })
            val dbFile = root.listFiles()!!.single { it.name.startsWith("generation-") }.resolve("scores.db")
            SQLiteDatabase.openDatabase(dbFile.path, null, SQLiteDatabase.OPEN_READONLY).use { db ->
                db.rawQuery("EXPLAIN QUERY PLAN SELECT tconst,tenths,votes FROM score WHERE tconst IN (?)",
                    arrayOf(id(0))).use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertTrue(cursor.getString(3).contains("PRIMARY KEY", ignoreCase = true))
                }
            }
            val sorted = samples.sorted()
            instrument.sendStatus(0, Bundle().apply {
                putString("player_ratings_stress", "samples=${sorted.size};p50_ns=${sorted[49]};p95_ns=${sorted[94]};index_bytes=${dbFile.length()};gzip_reopens=0")
            })
        } finally { root.deleteRecursively() }
    }
}
