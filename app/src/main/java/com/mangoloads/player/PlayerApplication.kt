package com.mangoloads.player

import android.app.Application
import android.content.Context
import coil3.ImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.SingletonImageLoader
import com.mangoloads.player.network.rejectCatalogueRedirect
import okhttp3.OkHttpClient
import java.io.IOException

/** Keeps approved catalogue image requests on their validated origin. */
class PlayerApplication : Application(), SingletonImageLoader.Factory {
    override fun newImageLoader(context: Context): ImageLoader {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val initial = chain.request().url
            val response = chain.proceed(chain.request())
            if (rejectCatalogueRedirect(initial.host, response.request.url.host,
                    if (response.priorResponse == null) 0 else 1)) {
                response.close()
                throw IOException("Catalogue artwork redirect rejected")
            }
            response
        }.build()
        return ImageLoader.Builder(context).components {
            add(OkHttpNetworkFetcherFactory(callFactory = { client }))
        }.build()
    }
}
