package com.example.core

import android.app.ActivityManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import coil.Coil
import coil.imageLoader
import coil.request.CachePolicy
import coil.request.Disposable
import coil.request.ImageRequest
import coil.size.Precision
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

/**
 * Dynamic TMDB image sizing, stable cache-key generation, lightweight runtime hit/miss metrics,
 * and network/memory-aware adaptive preloading.
 */
object TmdbImageOptimizer {

    private val tmdbSizeRegex = Regex("""(https?://image\.tmdb\.org/t/p/)(?:original|w\d+)(/.*)""", RegexOption.IGNORE_CASE)
    private val preloadScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activePreloads = ConcurrentHashMap<String, Disposable>()
    private val recentPreloaded = Collections.synchronizedSet(object : LinkedHashMap<String, Boolean>(256, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Boolean>?): Boolean = size > 360
    }.keys)

    private val cacheHits = AtomicLong(0)
    private val cacheMisses = AtomicLong(0)
    private val preloadEnqueued = AtomicInteger(0)

    @Volatile
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    /**
     * Pure helper: chooses the ideal TMDB image width bucket based on actual rendered pixel width.
     * Supports w185, w342, w500, and w780 (never blindly requesting `original`).
     */
    fun selectTmdbWidthBucket(targetWidthPx: Int, isBackdrop: Boolean = false): String {
        val safePx = targetWidthPx.coerceAtLeast(1)
        return if (isBackdrop) {
            when {
                safePx <= 380 -> "w342"
                safePx <= 620 -> "w500"
                else -> "w780"
            }
        } else {
            when {
                safePx <= 220 -> "w185"
                safePx <= 420 -> "w342"
                else -> "w500"
            }
        }
    }

    /**
     * Rewrites TMDB URLs to the ideal width bucket without breaking non-TMDB URLs.
     */
    fun optimizeUrl(rawUrl: String?, targetWidthPx: Int, isBackdrop: Boolean = false): String? {
        val url = rawUrl?.trim().orEmpty()
        if (url.isBlank() || url == "null") return null
        val match = tmdbSizeRegex.matchEntire(url) ?: return url
        val bucket = selectTmdbWidthBucket(targetWidthPx, isBackdrop)
        return "${match.groupValues[1]}$bucket${match.groupValues[2]}"
    }

    /**
     * Builds a stable cache key tied strictly to the resolved URL, target bucket, and transform tag.
     */
    fun stableCacheKey(url: String?, targetWidthPx: Int, isBackdrop: Boolean = false, transformTag: String = "none"): String {
        val optimized = optimizeUrl(url, targetWidthPx, isBackdrop) ?: return ""
        val bucket = selectTmdbWidthBucket(targetWidthPx, isBackdrop)
        return "$optimized#b=$bucket#t=$transformTag"
    }

    fun isNetworkMetered(context: Context? = appContext): Boolean {
        val ctx = context ?: return false
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return true
        val caps = cm.getNetworkCapabilities(network) ?: return true
        return !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
    }

    fun isLowMemoryDevice(context: Context? = appContext): Boolean {
        val ctx = context ?: return false
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return false
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        return am.isLowRamDevice || memInfo.lowMemory
    }

    /**
     * Computes how many upcoming posters should be preloaded based on device memory and network type.
     */
    fun adaptivePreloadLimit(context: Context? = appContext): Int {
        if (isLowMemoryDevice(context)) return 4
        return if (isNetworkMetered(context)) 6 else 18
    }

    /**
     * Builds an optimized Coil [ImageRequest] with stable memory & disk keys and off-main decoding.
     */
    fun buildRequest(
        context: Context,
        rawUrl: String?,
        targetWidthPx: Int,
        isBackdrop: Boolean = false,
        crossfadeMs: Int = 140
    ): ImageRequest? {
        val resolved = optimizeUrl(rawUrl, targetWidthPx, isBackdrop) ?: return null
        val key = stableCacheKey(rawUrl, targetWidthPx, isBackdrop)
        return ImageRequest.Builder(context)
            .data(resolved)
            .memoryCacheKey(key)
            .diskCacheKey(key)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .networkCachePolicy(CachePolicy.ENABLED)
            .precision(Precision.INEXACT)
            .crossfade(crossfadeMs)
            .listener(
                onSuccess = { _, result ->
                    if (result.dataSource == coil.decode.DataSource.MEMORY_CACHE ||
                        result.dataSource == coil.decode.DataSource.DISK
                    ) {
                        cacheHits.incrementAndGet()
                    } else {
                        cacheMisses.incrementAndGet()
                    }
                }
            )
            .build()
    }

    /**
     * Smartly preloads upcoming TMDB poster URLs with deduplication and bounded concurrency.
     */
    fun preloadPosters(
        urls: List<String>,
        targetWidthPx: Int = 342,
        isBackdrop: Boolean = false
    ) {
        val ctx = appContext ?: return
        val limit = adaptivePreloadLimit(ctx)
        if (limit <= 0) return

        val distinct = urls.asSequence()
            .mapNotNull { optimizeUrl(it, targetWidthPx, isBackdrop) }
            .distinct()
            .filter { !recentPreloaded.contains(it) && !activePreloads.containsKey(it) }
            .take(limit)
            .toList()
        if (distinct.isEmpty()) return

        val loader = ctx.imageLoader
        preloadScope.launch {
            for (url in distinct) {
                val key = stableCacheKey(url, targetWidthPx, isBackdrop)
                val request = ImageRequest.Builder(ctx)
                    .data(url)
                    .memoryCacheKey(key)
                    .diskCacheKey(key)
                    .precision(Precision.INEXACT)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .listener(
                        onSuccess = { _, _ ->
                            recentPreloaded.add(url)
                            activePreloads.remove(url)
                        },
                        onCancel = { activePreloads.remove(url) },
                        onError = { _, _ -> activePreloads.remove(url) }
                    )
                    .build()
                preloadEnqueued.incrementAndGet()
                val disposable = loader.enqueue(request)
                activePreloads[url] = disposable
            }
        }
    }

    fun cancelAllPreloads() {
        val iter = activePreloads.entries.iterator()
        while (iter.hasNext()) {
            val entry = iter.next()
            entry.value.dispose()
            iter.remove()
        }
    }

    fun snapshotStats(): ImageCacheStats {
        val hits = cacheHits.get()
        val misses = cacheMisses.get()
        val total = hits + misses
        val ratio = if (total == 0L) 0 else ((hits * 100L) / total).toInt()
        val diskBytes = runCatching { Coil.imageLoader(appContext ?: return@runCatching 0L).diskCache?.size ?: 0L }.getOrDefault(0L)
        return ImageCacheStats(hits = hits, misses = misses, hitRatePercent = ratio, diskCacheBytes = diskBytes)
    }
}

data class ImageCacheStats(
    val hits: Long,
    val misses: Long,
    val hitRatePercent: Int,
    val diskCacheBytes: Long
)
