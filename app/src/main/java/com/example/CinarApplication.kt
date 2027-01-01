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
import okhttp3.OkHttpClient
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Application entry point configuring a high-speed, persistent Coil ImageLoader backed by
 * OkHttp connection pooling, HTTP Cache-Control/ETag storage, and RAM-aware memory caching.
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
        val memFraction = if (isLowRam) 0.14 else 0.25

        val httpCacheDir = File(cacheDir, "cinar_http_image_cache").apply { mkdirs() }
        val httpCacheSizeBytes = if (isLowRam) 32L * 1024 * 1024 else 96L * 1024 * 1024

        imageOkHttpClient = OkHttpClient.Builder()
            .cache(Cache(httpCacheDir, httpCacheSizeBytes))
            .connectionPool(ConnectionPool(12, 5, TimeUnit.MINUTES))
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()

        val diskCacheDir = File(cacheDir, "cinar_coil_disk_cache").apply { mkdirs() }
        val diskCacheSizeBytes = if (isLowRam) 96L * 1024 * 1024 else 256L * 1024 * 1024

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
            .respectCacheHeaders(true)
            .allowHardware(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            .allowRgb565(isLowRam)
            .crossfade(140)
            .build()
    }
}
