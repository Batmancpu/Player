package com.mangoloads.player.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.SystemClock
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

/**
 * Shared pooled HTTP client, bounded response reader, offline check, and privacy-safe
 * per-provider integer counters for all `data/metadata/*` clients.
 *
 * Privacy: stores ONLY fixed enum provider names and integer counters — zero URLs,
 * titles, query strings, API keys, or raw exception messages.
 */
internal object SharedMetadataHttp {
    const val DEFAULT_MAX_JSON_BYTES: Int = 2 * 1024 * 1024
    const val DEFAULT_MAX_SUBTITLE_BYTES: Int = 4 * 1024 * 1024
    private const val READ_CHUNK_BYTES = 8 * 1024
    private const val USER_AGENT = "brrPlayer/1.0 (https://github.com/Batmancpu/Player) Android"
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .writeTimeout(6, TimeUnit.SECONDS)
            .followRedirects(false)
            .followSslRedirects(false)
            .retryOnConnectionFailure(true)
            .build()
    }

    internal class ProviderNetStats {
        val requests = AtomicInteger(0)
        val memHits = AtomicInteger(0)
        val diskHits = AtomicInteger(0)
        val coalesced = AtomicInteger(0)
        val http2xx = AtomicInteger(0)
        val http4xx = AtomicInteger(0)
        val http5xx = AtomicInteger(0)
        val timeouts = AtomicInteger(0)
        val ioErrors = AtomicInteger(0)
        val parseErrors = AtomicInteger(0)
        val lastStatus = AtomicInteger(0)
        val bytesRead = AtomicLong(0L)
        val totalLatencyMs = AtomicLong(0L)
    }

    private val allowedProviders = setOf(
        "cinemeta", "tvmaze", "wiki", "tmdb", "fanart", "mdblist", "trakt", "omdb", "subdl",
        "itunes", "imdb", "introdb",
    )
    private val providerStats = ConcurrentHashMap<String, ProviderNetStats>()

    fun statsFor(provider: String): ProviderNetStats {
        val key = provider.takeIf { it in allowedProviders } ?: "other"
        return providerStats.getOrPut(key) { ProviderNetStats() }
    }

    fun snapshotStats(): Map<String, ProviderNetStats> = providerStats.toMap()

    fun isOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return true
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun readBoundedBytes(stream: InputStream, maxBytes: Int): ByteArray {
        val buffer = ByteArray(READ_CHUNK_BYTES)
        val out = ByteArrayOutputStream(minOf(maxBytes, 16 * 1024))
        var total = 0
        while (true) {
            val read = stream.read(buffer)
            if (read <= 0) break
            total += read
            if (total > maxBytes) throw IOException("Response exceeded cap")
            out.write(buffer, 0, read)
        }
        return out.toByteArray()
    }

    fun readBoundedUtf8(stream: InputStream, maxBytes: Int = DEFAULT_MAX_JSON_BYTES): String =
        readBoundedBytes(stream, maxBytes).toString(Charsets.UTF_8)

    data class BoundedResponse(val code: Int, val body: String)

    fun getBounded(
        url: String,
        provider: String,
        headers: Map<String, String> = emptyMap(),
        maxBytes: Int = DEFAULT_MAX_JSON_BYTES,
    ): BoundedResponse {
        val reqBuilder = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .get()
        headers.forEach { (k, v) -> reqBuilder.header(k, v) }
        return executeBounded(reqBuilder.build(), provider, maxBytes)
    }

    fun getBytesBounded(
        url: String,
        provider: String,
        headers: Map<String, String> = emptyMap(),
        maxBytes: Int = DEFAULT_MAX_SUBTITLE_BYTES,
    ): Pair<Int, ByteArray> {
        val reqBuilder = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .get()
        headers.forEach { (k, v) -> reqBuilder.header(k, v) }
        val stats = statsFor(provider)
        stats.requests.incrementAndGet()
        val startMs = SystemClock.elapsedRealtime()
        return try {
            client.newCall(reqBuilder.build()).execute().use { response ->
                val code = response.code
                stats.lastStatus.set(code)
                when (code) {
                    in 200..299 -> stats.http2xx.incrementAndGet()
                    in 400..499 -> stats.http4xx.incrementAndGet()
                    in 500..599 -> stats.http5xx.incrementAndGet()
                }
                val bytes = response.body?.byteStream()?.let { readBoundedBytes(it, maxBytes) } ?: ByteArray(0)
                stats.bytesRead.addAndGet(bytes.size.toLong())
                stats.totalLatencyMs.addAndGet((SystemClock.elapsedRealtime() - startMs).coerceAtLeast(0L))
                code to bytes
            }
        } catch (e: java.net.SocketTimeoutException) {
            stats.timeouts.incrementAndGet()
            stats.totalLatencyMs.addAndGet((SystemClock.elapsedRealtime() - startMs).coerceAtLeast(0L))
            throw e
        } catch (e: IOException) {
            stats.ioErrors.incrementAndGet()
            stats.totalLatencyMs.addAndGet((SystemClock.elapsedRealtime() - startMs).coerceAtLeast(0L))
            throw e
        }
    }

    fun postJsonBounded(
        url: String,
        provider: String,
        jsonBody: String,
        headers: Map<String, String> = emptyMap(),
        maxBytes: Int = DEFAULT_MAX_JSON_BYTES,
    ): BoundedResponse {
        val reqBuilder = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .post(jsonBody.toRequestBody(JSON_MEDIA_TYPE))
        headers.forEach { (k, v) -> reqBuilder.header(k, v) }
        return executeBounded(reqBuilder.build(), provider, maxBytes)
    }

    private fun executeBounded(request: Request, provider: String, maxBytes: Int): BoundedResponse {
        val stats = statsFor(provider)
        stats.requests.incrementAndGet()
        val startMs = SystemClock.elapsedRealtime()
        return try {
            client.newCall(request).execute().use { response ->
                val code = response.code
                stats.lastStatus.set(code)
                when (code) {
                    in 200..299 -> stats.http2xx.incrementAndGet()
                    in 400..499 -> stats.http4xx.incrementAndGet()
                    in 500..599 -> stats.http5xx.incrementAndGet()
                }
                val bytes = response.body?.byteStream()?.let { readBoundedBytes(it, maxBytes) } ?: ByteArray(0)
                stats.bytesRead.addAndGet(bytes.size.toLong())
                stats.totalLatencyMs.addAndGet((SystemClock.elapsedRealtime() - startMs).coerceAtLeast(0L))
                BoundedResponse(code, bytes.toString(Charsets.UTF_8))
            }
        } catch (e: java.net.SocketTimeoutException) {
            stats.timeouts.incrementAndGet()
            stats.totalLatencyMs.addAndGet((SystemClock.elapsedRealtime() - startMs).coerceAtLeast(0L))
            throw e
        } catch (e: IOException) {
            stats.ioErrors.incrementAndGet()
            stats.totalLatencyMs.addAndGet((SystemClock.elapsedRealtime() - startMs).coerceAtLeast(0L))
            throw e
        }
    }
}
