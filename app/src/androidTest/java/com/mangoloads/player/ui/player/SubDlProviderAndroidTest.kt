package com.mangoloads.player.ui.player

import com.mangoloads.player.ui.library.WatchPublicIdentity
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.URI
import java.security.cert.Certificate
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SubDlProviderAndroidTest {
    private val movie = checkNotNull(WatchPublicIdentity.fromMatch("tt0000001", false))
    private val episode = checkNotNull(WatchPublicIdentity.fromMatch("tt0000002", true, 2, 3))
    private val key = checkNotNull(SubDlKey.parse("owned-synthetic-subdl-token"))
    private val goodMovie = """{"n_id":"owned_100","language":"EN","url":"https://outside.invalid/ignored","fps":"23.976"}"""

    @Test fun exactMinimalSearchAndArchiveUseOnlyTheFixedAuthenticatedHost() = runBlocking {
        val response = envelope(movie, goodMovie)
        val fixtureZip = ByteArrayOutputStream().also { bytes ->
            ZipOutputStream(bytes).use { zip ->
                zip.putNextEntry(ZipEntry("owned.srt"))
                zip.write("1\n00:00:00,000 --> 00:00:02,000\nOwned caption\n\n".encodeToByteArray())
                zip.closeEntry()
            }
        }.toByteArray()
        val exchange = ArrayList<FakeConnection>()
        val adapter = SubDlProvider { uri ->
            FakeConnection(uri, 200, if (exchange.isEmpty()) response.encodeToByteArray() else fixtureZip).also(exchange::add)
        }
        val result = adapter.search(search(movie), key, 24.0) as SubDlSearchResult.Complete
        val candidate = result.candidates.single()
        assertEquals("owned_100", candidate.assetId)
        assertEquals(SubtitleReleaseAgreement.UNKNOWN, candidate.release)
        val transfer = adapter.download(candidate, key) as SubtitleTransfer.Document
        assertTrue(transfer.stream.use { SubtitleDownloadValidation.readTransfer(transfer.name, it) }.orEmpty().size == 1)
        assertEquals(listOf(
            "https://api.subdl.com/api/v2/subtitles/search?imdb_id=tt0000001&type=movie&languages=en&unpack=0",
            "https://api.subdl.com/api/v2/subtitles/owned_100/download?format=zip",
        ), exchange.map { it.url.toString() })
        exchange.forEach {
            assertEquals("Bearer owned-synthetic-subdl-token", it.getRequestProperty("Authorization"))
            assertEquals("GET", it.requestMethod)
            assertFalse(it.instanceFollowRedirects)
            assertFalse(it.useCaches)
            assertTrue(it.closed && it.inputClosed)
        }
        assertSame(SubtitleTransfer.Missing, adapter.download(candidate.copy(assetId = "../external.zip"), key))
        assertSame(SubtitleTransfer.Missing, adapter.download(candidate.copy(source = SubtitleSource.OPEN_SUBTITLES), key))
        assertEquals(2, exchange.size)
    }

    @Test fun skipsWrongLanguageEpisodeForcedPackAndKnownIncompatibleRate() = runBlocking {
        fun row(id: String, language: String = "EN", ep: Int = 3, extra: String = "") =
            """{"n_id":"$id","language":"$language","season":2,"episode":$ep$extra}"""
        val rows = listOf(
            row("english"),
            row("duplicate_english", extra = ""","fps":24.0"""),
            row("not_english", language = "FR"),
            row("ambiguous_language"),
            row("ambiguous_language", language = "FR"),
            row("wrong_episode", ep = 4),
            row("whole_pack", extra = ""","full_season":true"""),
            row("declared_range", extra = ""","episode_from":1,"episode_end":10"""),
            row("forced", extra = ""","name":"Owned.Forced.srt""""),
            row("different_fps", extra = ""","fps":"25.000""""),
            row("english"),
        ).joinToString(",")
        var requested: URI? = null
        val adapter = SubDlProvider { uri ->
            requested = uri
            FakeConnection(uri, 200, envelope(episode, rows).encodeToByteArray())
        }
        val result = adapter.search(search(episode), key, 23.976) as SubDlSearchResult.Complete
        assertEquals(listOf("english", "duplicate_english"), result.candidates.map { it.assetId })
        assertEquals("imdb_id=tt0000002&type=tv&languages=en&unpack=0&season=2&episode=3", requested?.query)
        assertEquals(
            SubDlSearchResult.Deferred,
            SubDlProvider { FakeConnection(it, 200, envelope(movie, rows).encodeToByteArray()) }.search(search(episode), key),
        )
    }

    @Test fun authRateNetworkAndMalformedResponsesCannotMasqueradeAsNoMatch() = runBlocking {
        fun adapter(code: Int, body: ByteArray = byteArrayOf(), retry: String? = null) =
            SubDlProvider { FakeConnection(it, code, body, retry) }
        assertSame(SubDlSearchResult.CredentialsRejected, adapter(401).search(search(movie), key))
        assertEquals(SubDlSearchResult.Limited("67"), adapter(429, retry = "67").search(search(movie), key))
        assertEquals(SubDlSearchResult.Limited("67"), adapter(503, retry = "67").search(search(movie), key))
        assertSame(SubDlSearchResult.Deferred, adapter(302).search(search(movie), key))
        assertSame(SubDlSearchResult.Deferred, adapter(404).search(search(movie), key))
        assertSame(SubDlSearchResult.Deferred, adapter(200, """{"status":false}""".encodeToByteArray()).search(search(movie), key))
        assertSame(SubDlSearchResult.Deferred, adapter(200, (envelope(movie, goodMovie) + "{}").encodeToByteArray()).search(search(movie), key))
        assertSame(SubDlSearchResult.Deferred, adapter(200, ByteArray(512 * 1024 + 1)).search(search(movie), key))
        val deeplyNested = """{"deep":""" + "[".repeat(64) + "0" + "]".repeat(64) + "}"
        assertSame(SubDlSearchResult.Deferred, adapter(200, deeplyNested.encodeToByteArray()).search(search(movie), key))
        assertTrue((adapter(200, envelope(movie, "").encodeToByteArray()).search(search(movie), key) as SubDlSearchResult.Complete)
            .candidates.isEmpty())
    }

    private fun search(id: WatchPublicIdentity) = checkNotNull(EnglishSubtitleSearch.forExactMatch(id))

    private fun envelope(id: WatchPublicIdentity, rows: String): String =
        """{"status":true,"results":[{"imdb_id":"${id.imdbId}","type":"${if (id.isSeries) "tv" else "movie"}"}],"subtitles":[$rows]}"""

    internal class FakeConnection(uri: URI, private val code: Int, private val body: ByteArray, private val retry: String? = null) :
        HttpsURLConnection(uri.toURL()) {
        var closed = false
        var inputClosed = false
        override fun connect() = Unit
        override fun disconnect() { closed = true }
        override fun usingProxy(): Boolean = false
        override fun getResponseCode(): Int = code
        override fun getHeaderField(field: String): String? = if (field == "Retry-After") retry else null
        override fun getContentLengthLong(): Long = -1L // exercise the actual bounded read
        override fun getInputStream(): InputStream {
            check(code == 200)
            return object : ByteArrayInputStream(body) {
                override fun close() { inputClosed = true; super.close() }
            }
        }
        override fun getCipherSuite(): String = "fixture"
        override fun getLocalCertificates(): Array<Certificate>? = null
        override fun getServerCertificates(): Array<Certificate> = emptyArray()
    }
}
