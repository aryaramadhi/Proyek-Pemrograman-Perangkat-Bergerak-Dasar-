package com.example.tplaboratoryandroid

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.example.tplaboratoryandroid.core.di.AppContainer
import com.example.tplaboratoryandroid.core.di.DefaultAppContainer
import okhttp3.ConnectionPool
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class TpLaboratoryApplication : Application(), SingletonImageLoader.Factory {
    val appContainer: AppContainer by lazy {
        DefaultAppContainer(applicationContext)
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        // Limit per-host image concurrency in debug so single-threaded local PHP dev servers do not drop sockets.
        val imageHttpClient = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .apply {
                if (BuildConfig.DEBUG) {
                    dispatcher(Dispatcher().apply { maxRequestsPerHost = 1 })
                    connectionPool(ConnectionPool(0, 1, TimeUnit.MILLISECONDS))
                }
            }
            .build()

        return ImageLoader.Builder(context)
            .components {
                add(OkHttpNetworkFetcherFactory(callFactory = { imageHttpClient }))
            }
            .build()
    }
}
