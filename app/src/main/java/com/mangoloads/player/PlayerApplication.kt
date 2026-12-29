package com.mangoloads.player

import android.app.Application
import android.content.Context
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.mangoloads.player.data.addons.ApiKeyStore
import com.mangoloads.player.network.rejectCatalogueRedirect
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okio.Path.Companion.toOkioPath
import java.io.IOException

/** Keeps approved catalogue image requests on their validated origin with an identifying User-Agent. */
class PlayerApplication : Application(), SingletonImageLoader.Factory {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        com.mangoloads.player.ui.privacy.AppCrashRecorder.install(this)
        // Load encrypted user-configured addon keys once on startup so Fanart/MDBList/OMDb work immediately.
        appScope.launch {
            runCatching { ApiKeyStore.load(this@PlayerApplication) }
        }
    }

    override fun newImageLoader(context: Context): ImageLoader {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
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
                        rejectCatalogueRedirect(initialHost, target.host, redirects + 1)) {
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
            .components {
                add(OkHttpNetworkFetcherFactory(callFactory = { client }))
            }
            .build()
    }

    private companion object {
        const val IMAGE_USER_AGENT = "brrPlayer/1.0 (https://github.com/Batmancpu/Player) Android"
        val REDIRECT_CODES = setOf(300, 301, 302, 303, 307, 308)
        const val MAX_REDIRECTS = 10
    }
}
