package com.example

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.os.Build
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import com.example.core.TmdbImageOptimizer
import okhttp3.Cache
import okhttp3.ConnectionPool
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Application entry point configuring a high-speed, persistent Coil ImageLoader backed by
 * high-concurrency OkHttp connection pooling, HTTP + disk caching, and parallel decoding.
 */
class CinarApplication : Application(), ImageLoaderFactory {

    lateinit var imageOkHttpClient: OkHttpClient
        private set

    override fun onCreate() {
        super.onCreate()
        TmdbImageOptimizer.init(this)
        com.example.torrent.TorrentEngine.init(this)
    }

    override fun newImageLoader(): ImageLoader {
        val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val isLowRam = activityManager?.isLowRamDevice == true
        val memFraction = if (isLowRam) 0.16 else 0.28

        val httpCacheDir = File(cacheDir, "cinar_http_image_cache").apply { mkdirs() }
        val httpCacheSizeBytes = if (isLowRam) 48L * 1024 * 1024 else 128L * 1024 * 1024

        val imageDispatcher = Dispatcher().apply {
            maxRequests = if (isLowRam) 48 else 96
            maxRequestsPerHost = if (isLowRam) 14 else 28
        }

        imageOkHttpClient = OkHttpClient.Builder()
            .dispatcher(imageDispatcher)
            .cache(Cache(httpCacheDir, httpCacheSizeBytes))
            .connectionPool(ConnectionPool(20, 5, TimeUnit.MINUTES))
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .callTimeout(12, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()

        val diskCacheDir = File(cacheDir, "cinar_coil_disk_cache").apply { mkdirs() }
        val diskCacheSizeBytes = if (isLowRam) 128L * 1024 * 1024 else 280L * 1024 * 1024

        return ImageLoader.Builder(this)
            .okHttpClient(imageOkHttpClient)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(memFraction)
                    .strongReferencesEnabled(true)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(diskCacheDir)
                    .maxSizeBytes(diskCacheSizeBytes)
                    .build()
            }
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .networkCachePolicy(CachePolicy.ENABLED)
            .respectCacheHeaders(false)
            .bitmapFactoryMaxParallelism(if (isLowRam) 4 else 8)
            .allowHardware(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            .allowRgb565(isLowRam)
            .crossfade(90)
            .build()
    }
}
