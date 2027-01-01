package com.example.torrent

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URI
import java.util.concurrent.TimeUnit

/**
 * Manifest-driven Stremio Add-on validator & capability reader.
 * Always verifies supported resources before invoking endpoints and never sends Debrid API keys.
 */
object TorrentAddonManager {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    fun normalizeManifestUrl(rawInput: String): String? {
        var clean = rawInput.trim()
        if (clean.isBlank()) return null
        if (clean.startsWith("stremio://", ignoreCase = true)) {
            clean = "https://" + clean.removePrefix("stremio://").removePrefix("STREMIO://")
        }
        if (!clean.startsWith("https://", ignoreCase = true) && !clean.startsWith("http://", ignoreCase = true)) {
            return null
        }
        val uri = runCatching { URI(clean) }.getOrNull() ?: return null
        if (uri.host.isNullOrBlank()) return null
        val normalized = if (clean.endsWith("/manifest.json", ignoreCase = true)) clean else "${clean.trimEnd('/')}/manifest.json"
        return normalized
    }

    fun isSafePlaybackUrl(rawUrl: String): Boolean {
        val clean = rawUrl.trim()
        if (clean.isBlank()) return false
        return clean.startsWith("https://", ignoreCase = true) ||
            clean.startsWith("http://", ignoreCase = true) ||
            clean.startsWith("magnet:", ignoreCase = true) ||
            clean.startsWith("cinar-torrent://", ignoreCase = true) ||
            clean.startsWith("cinar-torrent-file://", ignoreCase = true) ||
            clean.startsWith("cinar-torrent-cached://", ignoreCase = true)
    }

    suspend fun fetchAndValidateManifest(rawUrl: String): Result<VerifiedAddonManifest> = withContext(Dispatchers.IO) {
        runCatching {
            val manifestUrl = normalizeManifestUrl(rawUrl)
                ?: throw IllegalArgumentException("رابط manifest.json غير صالح")
            val req = Request.Builder()
                .url(manifestUrl)
                .header("Accept", "application/json")
                .get()
                .build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) {
                    throw IllegalStateException("فشل الوصول إلى الإضافة (${res.code})")
                }
                val body = res.body?.string().orEmpty()
                parseManifest(manifestUrl, body)
            }
        }
    }

    /**
     * Parses a Stremio-compatible manifest JSON and strictly checks declared resources before use.
     */
    fun parseManifest(manifestUrl: String, jsonBody: String): VerifiedAddonManifest {
        val json = JSONObject(jsonBody)
        val id = json.optString("id").trim()
        val name = json.optString("name").trim()
        if (id.isBlank() || name.isBlank()) {
            throw IllegalArgumentException("بيانات manifest.json غير مكتملة (id/name)")
        }
        val version = json.optString("version", "1.0.0").ifBlank { "1.0.0" }
        val resources = buildSet {
            val arr = json.optJSONArray("resources")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val item = arr.opt(i)
                    when (item) {
                        is String -> add(item.lowercase())
                        is JSONObject -> item.optString("name").takeIf { it.isNotBlank() }?.let { add(it.lowercase()) }
                    }
                }
            }
        }
        val types = buildSet {
            val arr = json.optJSONArray("types")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    arr.optString(i).takeIf { it.isNotBlank() }?.let { add(it.lowercase()) }
                }
            }
        }
        val idPrefixes = buildSet {
            val arr = json.optJSONArray("idPrefixes")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    arr.optString(i).takeIf { it.isNotBlank() }?.let { add(it) }
                }
            }
        }
        val baseUrl = manifestUrl.removeSuffix("/manifest.json").removeSuffix("/MANIFEST.JSON").trimEnd('/')
        return VerifiedAddonManifest(
            id = id,
            name = name,
            version = version,
            baseUrl = baseUrl,
            resources = resources,
            types = types,
            idPrefixes = idPrefixes,
            supportsStreams = "stream" in resources,
            supportsCatalog = "catalog" in resources,
            supportsSubtitles = "subtitles" in resources,
            supportsMeta = "meta" in resources
        )
    }

    /**
     * Checks whether a given add-on can safely serve stream requests for the specified media type.
     */
    fun canQueryStream(manifest: VerifiedAddonManifest, mediaType: String): Boolean {
        if (!manifest.supportsStreams) return false
        if (manifest.types.isEmpty()) return true
        return mediaType.lowercase() in manifest.types
    }
}
