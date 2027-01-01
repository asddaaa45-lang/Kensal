package com.example.torrent

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Provider-agnostic Debrid abstraction. Kept completely separate from Direct P2P streaming so
 * users can use P2P without any Debrid account or connect Real-Debrid / TorBox independently.
 */
interface DebridProviderAdapter {
    val providerType: DebridProviderType
    suspend fun validateAccount(apiKey: String): DebridAccountStatus
    suspend fun checkInstantCached(apiKey: String, infoHash: String): Boolean
    suspend fun resolveMagnet(
        apiKey: String,
        magnetUri: String,
        preferredFileHint: String? = null,
        onlyIfCached: Boolean = false
    ): Result<DebridResolvedLink>
}

class DebridException(val userMessageAr: String, val userMessageEn: String, val expired: Boolean = false) :
    IOException(userMessageEn)

private fun buildDebridHttpClient(): OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(25, TimeUnit.SECONDS)
    .writeTimeout(20, TimeUnit.SECONDS)
    .retryOnConnectionFailure(true)
    .build()

/**
 * Official Real-Debrid REST API adapter (https://api.real-debrid.com/rest/1.0).
 * Never logs or leaks the Authorization Bearer token.
 */
class RealDebridAdapter(
    private val client: OkHttpClient = buildDebridHttpClient(),
    private val baseUrl: String = "https://api.real-debrid.com/rest/1.0"
) : DebridProviderAdapter {

    override val providerType: DebridProviderType = DebridProviderType.REAL_DEBRID

    override suspend fun validateAccount(apiKey: String): DebridAccountStatus = withContext(Dispatchers.IO) {
        val token = apiKey.trim()
        if (token.isBlank()) {
            return@withContext DebridAccountStatus(providerType, connected = false, errorMessage = "API key required")
        }
        runCatching {
            val req = Request.Builder()
                .url("$baseUrl/user")
                .header("Authorization", "Bearer $token")
                .get()
                .build()
            client.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) {
                    val msg = if (res.code == 401 || res.code == 403) "مفتاح Real-Debrid غير صالح أو منتهي" else "خطأ اتصال (${res.code})"
                    return@withContext DebridAccountStatus(providerType, connected = false, errorMessage = msg)
                }
                val json = JSONObject(body)
                DebridAccountStatus(
                    provider = providerType,
                    connected = true,
                    username = json.optString("username").takeIf { it.isNotBlank() },
                    isPremium = json.optString("type").equals("premium", ignoreCase = true) || json.optLong("premium", 0L) > 0L,
                    expiresAtIso = json.optString("expiration").takeIf { it.isNotBlank() }
                )
            }
        }.getOrElse {
            DebridAccountStatus(providerType, connected = false, errorMessage = it.localizedMessage ?: "Network error")
        }
    }

    override suspend fun checkInstantCached(apiKey: String, infoHash: String): Boolean {
        // Real-Debrid removed public instantAvailability on newer plans; resolveMagnet handles actual status cleanly.
        return false
    }

    override suspend fun resolveMagnet(
        apiKey: String,
        magnetUri: String,
        preferredFileHint: String?,
        onlyIfCached: Boolean
    ): Result<DebridResolvedLink> = withContext(Dispatchers.IO) {
        runCatching {
            val token = apiKey.trim()
            if (token.isBlank()) throw DebridException("أضف مفتاح Real-Debrid أولًا", "Real-Debrid API key missing")
            if (!magnetUri.startsWith("magnet:", ignoreCase = true)) {
                throw DebridException("رابط Magnet غير صالح", "Invalid magnet link")
            }

            // 1. Add magnet
            val addReq = Request.Builder()
                .url("$baseUrl/torrents/addMagnet")
                .header("Authorization", "Bearer $token")
                .post(FormBody.Builder().add("magnet", magnetUri).build())
                .build()
            val torrentId = client.newCall(addReq).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (res.code == 401 || res.code == 403) {
                    throw DebridException("انتهت صلاحية مفتاح Real-Debrid", "Real-Debrid token unauthorized", expired = true)
                }
                if (!res.isSuccessful) {
                    throw DebridException("تعذرت إضافة التورنت إلى Real-Debrid (${res.code})", "Real-Debrid addMagnet failed (${res.code})")
                }
                JSONObject(body).optString("id").takeIf { it.isNotBlank() }
                    ?: throw DebridException("استجابة غير مكتملة من Real-Debrid", "Missing torrent id from Real-Debrid")
            }

            // 2. Fetch info & select video file(s)
            val infoJson = fetchTorrentInfo(token, torrentId)
            val filesArr = infoJson.optJSONArray("files")
            var chosenId = "all"
            if (filesArr != null && filesArr.length() > 0) {
                val entries = buildList {
                    for (i in 0 until filesArr.length()) {
                        val f = filesArr.optJSONObject(i) ?: continue
                        val path = f.optString("path")
                        add(
                            TorrentFileEntry(
                                index = f.optInt("id", i + 1),
                                name = path.substringAfterLast('/'),
                                relativePath = path,
                                sizeBytes = f.optLong("bytes", 0L),
                                firstPiece = 0,
                                lastPiece = 0,
                                isVideoFile = TorrentPieceScheduler.isVideoFileName(path)
                            )
                        )
                    }
                }
                val best = preferredFileHint?.takeIf { it.isNotBlank() }?.let { hint ->
                    entries.firstOrNull { it.name.contains(hint, ignoreCase = true) && it.isVideoFile }
                } ?: TorrentPieceScheduler.selectBestVideoFile(entries)
                if (best != null) chosenId = best.index.toString()
            }

            val selectReq = Request.Builder()
                .url("$baseUrl/torrents/selectFiles/$torrentId")
                .header("Authorization", "Bearer $token")
                .post(FormBody.Builder().add("files", chosenId).build())
                .build()
            client.newCall(selectReq).execute().use { res ->
                if (!res.isSuccessful && res.code != 204) {
                    throw DebridException("تعذر تحديد ملف الفيديو في Real-Debrid", "Failed to select files on Real-Debrid")
                }
            }

            // 3. Poll briefly for cached link availability
            var readyLink: String? = null
            var lastStatus = ""
            repeat(6) { attempt ->
                val cur = fetchTorrentInfo(token, torrentId)
                lastStatus = cur.optString("status")
                val links = cur.optJSONArray("links")
                if (lastStatus.equals("downloaded", true) && links != null && links.length() > 0) {
                    readyLink = links.optString(0).takeIf { it.isNotBlank() }
                    return@repeat
                }
                if (onlyIfCached && lastStatus.equals("downloading", true)) {
                    throw DebridException("هذا التورنت غير مخزّن فورياً في Real-Debrid", "Torrent not instantly cached on Real-Debrid")
                }
                if (lastStatus.equals("error", true) || lastStatus.equals("dead", true) || lastStatus.equals("magnet_error", true)) {
                    throw DebridException("التورنت غير متاح أو ميت على Real-Debrid", "Torrent unavailable on Real-Debrid ($lastStatus)")
                }
                if (attempt < 5) delay(1_200L)
            }

            val hostLink = readyLink ?: throw DebridException(
                "التورنت قيد التجهيز في سحابة Real-Debrid ($lastStatus) — أعد المحاولة بعد لحظات أو شغّل P2P مباشرة",
                "Torrent is still caching on Real-Debrid ($lastStatus)"
            )

            // 4. Unrestrict link to direct HTTPS stream URL
            unrestrictLink(token, hostLink)
        }
    }

    private fun fetchTorrentInfo(token: String, torrentId: String): JSONObject {
        val req = Request.Builder()
            .url("$baseUrl/torrents/info/$torrentId")
            .header("Authorization", "Bearer $token")
            .get()
            .build()
        return client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (!res.isSuccessful) {
                throw DebridException("تعذر قراءة حالة التورنت (${res.code})", "Real-Debrid info failed (${res.code})")
            }
            JSONObject(body)
        }
    }

    private fun unrestrictLink(token: String, link: String): DebridResolvedLink {
        val req = Request.Builder()
            .url("$baseUrl/unrestrict/link")
            .header("Authorization", "Bearer $token")
            .post(FormBody.Builder().add("link", link).build())
            .build()
        return client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (res.code == 401 || res.code == 403) {
                throw DebridException("انتهت صلاحية جلسة Real-Debrid", "Real-Debrid link expired", expired = true)
            }
            if (!res.isSuccessful) {
                throw DebridException("تعذر فك تقييد الرابط (${res.code})", "Real-Debrid unrestrict failed (${res.code})")
            }
            parseUnrestrictResponse(body)
        }
    }

    companion object {
        fun parseUnrestrictResponse(jsonBody: String): DebridResolvedLink {
            val json = JSONObject(jsonBody)
            val download = json.optString("download").takeIf { it.startsWith("http", true) }
                ?: throw DebridException("لم يُعد Real-Debrid رابط بث صالح", "Invalid direct download URL from Real-Debrid")
            return DebridResolvedLink(
                provider = DebridProviderType.REAL_DEBRID,
                directUrl = download,
                fileName = json.optString("filename").takeIf { it.isNotBlank() },
                fileSizeBytes = json.optLong("filesize", 0L).takeIf { it > 0L },
                expiresAtEpochMs = System.currentTimeMillis() + 6L * 60 * 60 * 1000L,
                isCached = true
            )
        }
    }
}

/**
 * Official TorBox API adapter (https://api.torbox.app/v1/api).
 * Uses `add_only_if_cached` guard and handles the 3-hour CDN link expiration cleanly.
 */
class TorBoxAdapter(
    private val client: OkHttpClient = buildDebridHttpClient(),
    private val baseUrl: String = "https://api.torbox.app/v1/api"
) : DebridProviderAdapter {

    override val providerType: DebridProviderType = DebridProviderType.TORBOX

    override suspend fun validateAccount(apiKey: String): DebridAccountStatus = withContext(Dispatchers.IO) {
        val token = apiKey.trim()
        if (token.isBlank()) {
            return@withContext DebridAccountStatus(providerType, connected = false, errorMessage = "API key required")
        }
        runCatching {
            val req = Request.Builder()
                .url("$baseUrl/user/me")
                .header("Authorization", "Bearer $token")
                .get()
                .build()
            client.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) {
                    val msg = if (res.code == 401 || res.code == 403) "مفتاح TorBox غير صالح" else "خطأ اتصال (${res.code})"
                    return@withContext DebridAccountStatus(providerType, connected = false, errorMessage = msg)
                }
                val json = JSONObject(body)
                val data = json.optJSONObject("data") ?: json
                DebridAccountStatus(
                    provider = providerType,
                    connected = json.optBoolean("success", true),
                    username = data.optString("email").takeIf { it.isNotBlank() },
                    isPremium = data.optInt("plan", 0) > 0,
                    expiresAtIso = data.optString("premium_expires_at").takeIf { it.isNotBlank() && it != "null" }
                )
            }
        }.getOrElse {
            DebridAccountStatus(providerType, connected = false, errorMessage = it.localizedMessage ?: "Network error")
        }
    }

    override suspend fun checkInstantCached(apiKey: String, infoHash: String): Boolean = withContext(Dispatchers.IO) {
        val token = apiKey.trim()
        val cleanHash = TorrentPieceScheduler.extractInfoHash(infoHash) ?: return@withContext false
        if (token.isBlank()) return@withContext false
        runCatching {
            val url = "$baseUrl/torrents/checkcached".toHttpUrlOrNull()
                ?.newBuilder()
                ?.addQueryParameter("hash", cleanHash)
                ?.addQueryParameter("format", "list")
                ?.build() ?: return@withContext false
            val req = Request.Builder()
                .url(url)
                .header("Authorization", "Bearer $token")
                .get()
                .build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return@withContext false
                parseCheckCachedResponse(res.body?.string().orEmpty(), cleanHash)
            }
        }.getOrDefault(false)
    }

    override suspend fun resolveMagnet(
        apiKey: String,
        magnetUri: String,
        preferredFileHint: String?,
        onlyIfCached: Boolean
    ): Result<DebridResolvedLink> = withContext(Dispatchers.IO) {
        runCatching {
            val token = apiKey.trim()
            if (token.isBlank()) throw DebridException("أضف مفتاح TorBox أولًا", "TorBox API key missing")
            if (!magnetUri.startsWith("magnet:", ignoreCase = true)) {
                throw DebridException("رابط Magnet غير صالح", "Invalid magnet link")
            }

            // 1. Create / attach torrent on TorBox
            val form = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("magnet", magnetUri)
                .addFormDataPart("seed", "3")
                .addFormDataPart("add_only_if_cached", if (onlyIfCached) "true" else "false")
                .build()
            val createReq = Request.Builder()
                .url("$baseUrl/torrents/createtorrent")
                .header("Authorization", "Bearer $token")
                .post(form)
                .build()
            val torrentId = client.newCall(createReq).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (res.code == 401 || res.code == 403) {
                    throw DebridException("مفتاح TorBox غير صالح أو منتهي", "TorBox token unauthorized", expired = true)
                }
                if (res.code == 404 && body.contains("DOWNLOAD_NOT_CACHED", true)) {
                    throw DebridException("هذا التورنت غير مخزّن فورياً في TorBox", "Torrent is not cached on TorBox")
                }
                if (!res.isSuccessful) {
                    throw DebridException("تعذرت إضافة التورنت إلى TorBox (${res.code})", "TorBox createtorrent failed (${res.code})")
                }
                val data = JSONObject(body).optJSONObject("data")
                data?.optInt("torrent_id", -1)?.takeIf { it > 0 }
                    ?: throw DebridException("لم يُعد TorBox رقم التورنت", "Missing torrent_id from TorBox")
            }

            // 2. Locate best video file inside TorBox mylist
            val fileSelection = findBestTorBoxFile(token, torrentId, preferredFileHint)

            // 3. Request direct CDN download link (3h expiry; never logged)
            val dlUrl = "$baseUrl/torrents/requestdl".toHttpUrlOrNull()
                ?.newBuilder()
                ?.addQueryParameter("token", token)
                ?.addQueryParameter("torrent_id", torrentId.toString())
                ?.apply {
                    if (fileSelection != null) addQueryParameter("file_id", fileSelection.index.toString())
                    else addQueryParameter("zip_link", "false")
                }
                ?.addQueryParameter("append_name", "true")
                ?.build() ?: throw DebridException("تعذر بناء رابط TorBox", "Invalid TorBox URL")

            val dlReq = Request.Builder().url(dlUrl).get().build()
            client.newCall(dlReq).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) {
                    throw DebridException("تعذر الحصول على رابط البث من TorBox (${res.code})", "TorBox requestdl failed (${res.code})")
                }
                parseRequestDlResponse(body, fileSelection)
            }
        }
    }

    private fun findBestTorBoxFile(token: String, torrentId: Int, hint: String?): TorrentFileEntry? {
        val url = "$baseUrl/torrents/mylist".toHttpUrlOrNull()
            ?.newBuilder()
            ?.addQueryParameter("id", torrentId.toString())
            ?.build() ?: return null
        val req = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $token")
            .get()
            .build()
        return runCatching {
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return@use null
                val json = JSONObject(res.body?.string().orEmpty())
                val data = json.optJSONObject("data") ?: return@use null
                val files = data.optJSONArray("files") ?: return@use null
                val list = buildList {
                    for (i in 0 until files.length()) {
                        val f = files.optJSONObject(i) ?: continue
                        val name = f.optString("short_name").ifBlank { f.optString("name") }
                        add(
                            TorrentFileEntry(
                                index = f.optInt("id", i),
                                name = name,
                                relativePath = f.optString("name").ifBlank { name },
                                sizeBytes = f.optLong("size", 0L),
                                firstPiece = 0,
                                lastPiece = 0,
                                isVideoFile = TorrentPieceScheduler.isVideoFileName(name)
                            )
                        )
                    }
                }
                hint?.takeIf { it.isNotBlank() }?.let { h ->
                    list.firstOrNull { it.name.contains(h, true) && it.isVideoFile }
                } ?: TorrentPieceScheduler.selectBestVideoFile(list)
            }
        }.getOrNull()
    }

    companion object {
        fun parseCheckCachedResponse(jsonBody: String, expectedHash: String): Boolean {
            if (jsonBody.isBlank()) return false
            val root = JSONObject(jsonBody)
            if (!root.optBoolean("success", false)) return false
            val dataArr = root.optJSONArray("data") ?: return false
            for (i in 0 until dataArr.length()) {
                val entry = dataArr.optJSONObject(i) ?: continue
                if (entry.optString("hash").equals(expectedHash, ignoreCase = true)) return true
            }
            return false
        }

        fun parseRequestDlResponse(jsonBody: String, selectedFile: TorrentFileEntry?): DebridResolvedLink {
            val root = JSONObject(jsonBody)
            if (!root.optBoolean("success", false)) {
                val msg = root.optString("detail").ifBlank { "TorBox failed to generate link" }
                throw DebridException(msg, msg)
            }
            val direct = root.optString("data").takeIf { it.startsWith("http", true) }
                ?: throw DebridException("رابط TorBox المباشر غير متوفر", "TorBox returned invalid direct URL")
            return DebridResolvedLink(
                provider = DebridProviderType.TORBOX,
                directUrl = direct,
                fileName = selectedFile?.name,
                fileSizeBytes = selectedFile?.sizeBytes?.takeIf { it > 0L },
                expiresAtEpochMs = System.currentTimeMillis() + 3L * 60 * 60 * 1000L, // Official 3-hour TTL
                isCached = true
            )
        }
    }
}
