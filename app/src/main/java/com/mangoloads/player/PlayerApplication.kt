package com.mangoloads.player

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import coil3.EventListener
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.decode.DecodeResult
import coil3.decode.Decoder
import coil3.fetch.FetchResult
import coil3.fetch.Fetcher
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.ImageRequest
import coil3.request.Options
import coil3.request.SuccessResult
import coil3.size.Dimension
import com.mangoloads.player.data.addons.ApiKeyStore
import com.mangoloads.player.network.rejectAddonRedirect
import com.mangoloads.player.network.rejectCatalogueRedirect
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okio.Path.Companion.toOkioPath
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

/** Keeps approved catalogue image requests on their validated origin with an identifying User-Agent. */
class PlayerApplication : Application(), SingletonImageLoader.Factory {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        StartupMilestones.appOnCreateMs = SystemClock.elapsedRealtime()
        com.mangoloads.player.ui.privacy.AppCrashRecorder.install(this)
        // Load encrypted user-configured addon keys once on startup so Fanart/MDBList/OMDb work immediately.
        appScope.launch {
            runCatching { ApiKeyStore.load(this@PlayerApplication) }
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        CoilRuntimeMetrics.trimCount.incrementAndGet()
        CoilRuntimeMetrics.lastTrimLevel.set(level)
    }

    override fun newImageLoader(context: Context): ImageLoader {
        val client = OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                // Wikimedia Commons blocks OkHttp's default User-Agent on cast portrait images.
                var request = chain.request().newBuilder()
                    .header("User-Agent", IMAGE_USER_AGENT)
                    .build()
                val initialHost = request.url.host
                var redirects = 0
                fun followSafely(): okhttp3.Response {
                    while (true) {
                        val response = chain.proceed(request)
                        if (response.code !in REDIRECT_CODES) return response
                        val target = response.header("Location")?.let(request.url::resolve)
                        if (target == null || target.scheme != "https" || target.username.isNotEmpty() ||
                            target.password.isNotEmpty() || redirects >= MAX_REDIRECTS ||
                            rejectCatalogueRedirect(initialHost, target.host, redirects + 1) ||
                            rejectAddonRedirect(initialHost, target.host)) {
                            response.close()
                            throw IOException("Unsafe catalogue artwork redirect rejected")
                        }
                        response.close()
                        request = request.newBuilder().url(target).header("User-Agent", IMAGE_USER_AGENT).build()
                        redirects++
                    }
                }
                followSafely()
            }.followRedirects(false).build()
        return ImageLoader.Builder(context)
            .memoryCache {
                coil3.memory.MemoryCache.Builder()
                    .maxSizePercent(context, 0.15)
                    .build()
            }
            .diskCache {
                coil3.disk.DiskCache.Builder()
                    .directory(context.cacheDir.resolve("image_cache").toOkioPath())
                    .maxSizeBytes(64L * 1024L * 1024L)
                    .build()
            }
            .eventListener(CoilRuntimeMetrics.listener)
            .components {
                add(OkHttpNetworkFetcherFactory(callFactory = { client }))
            }
            .build()
    }

    internal object StartupMilestones {
        @Volatile var appOnCreateMs: Long = 0L
        @Volatile var activityOnCreateMs: Long = 0L
        @Volatile var firstFrameMs: Long = 0L
        @Volatile var indexLoadedMs: Long = 0L
        @Volatile var heroReadyMs: Long = 0L
        @Volatile var firstPlayerOpenMs: Long = 0L
        @Volatile var firstVideoFrameMs: Long = 0L
    }

    internal object CoilRuntimeMetrics {
        val hits = AtomicInteger(0)
        val misses = AtomicInteger(0)
        val decodeCount = AtomicInteger(0)
        val totalDecodeMs = AtomicLong(0L)
        val maxDecodeMs = AtomicLong(0L)
        val trimCount = AtomicInteger(0)
        val lastTrimLevel = AtomicInteger(0)
        private val decodeStarts = java.util.concurrent.ConcurrentHashMap<ImageRequest, Long>()

        val listener = object : EventListener() {
            override fun onSuccess(request: ImageRequest, result: SuccessResult) {
                if (result.dataSource == coil3.decode.DataSource.MEMORY_CACHE) {
                    hits.incrementAndGet()
                } else {
                    misses.incrementAndGet()
                }
            }

            override fun decodeStart(request: ImageRequest, decoder: Decoder, options: Options) {
                decodeStarts[request] = SystemClock.elapsedRealtime()
            }

            override fun decodeEnd(request: ImageRequest, decoder: Decoder, options: Options, result: DecodeResult?) {
                val start = decodeStarts.remove(request) ?: return
                val elapsed = (SystemClock.elapsedRealtime() - start).coerceAtLeast(0L)
                decodeCount.incrementAndGet()
                totalDecodeMs.addAndGet(elapsed)
                var prev = maxDecodeMs.get()
                while (elapsed > prev && !maxDecodeMs.compareAndSet(prev, elapsed)) {
                    prev = maxDecodeMs.get()
                }
            }

            override fun onCancel(request: ImageRequest) {
                decodeStarts.remove(request)
            }
        }
    }

    private companion object {
        const val IMAGE_USER_AGENT = "brrPlayer/1.0 (https://github.com/Batmancpu/Player) Android"
        val REDIRECT_CODES = setOf(300, 301, 302, 303, 307, 308)
        const val MAX_REDIRECTS = 10
    }
}
