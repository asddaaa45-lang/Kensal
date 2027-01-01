package com.example.data.remote

import com.example.BuildConfig
import com.example.core.AddonInspectionResult
import com.example.core.AnimeFranchise
import com.example.core.CalendarItem
import com.example.core.Episode
import com.example.core.MediaItem
import com.example.core.MediaType
import com.example.core.PersonCredit
import com.example.core.RealAvatarCategory
import com.example.core.RealAvatarOption
import com.example.core.StreamSource
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.ConnectionPool
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class NetworkHealthResult(
    val tmdbConfigured: Boolean = false,
    val tmdbReachable: Boolean = false,
    val tmdbLatencyMs: Int = 0,
    val tvMazeReachable: Boolean,
    val tvMazeLatencyMs: Int,
    val jikanReachable: Boolean,
    val jikanLatencyMs: Int,
    val statusLabel: String
)

data class RemoteSubtitleResult(
    val id: String,
    val url: String,
    val lang: String,
    val addonName: String
)

data class AddonCatalogRef(
    val type: String,
    val id: String,
    val name: String
)

data class BulkAddonImportResult(
    val totalFound: Int,
    val installed: Int,
    val updated: Int,
    val failed: Int,
    val totalCatalogs: Int,
    val failedUrls: List<String> = emptyList()
)

data class ParsedBulkAddonInput(
    val inlineManifests: List<AddonInspectionResult> = emptyList(),
    val urlsToInspect: List<String> = emptyList()
)

class MediaApiServices {
    val httpClient: OkHttpClient by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        val dispatcher = okhttp3.Dispatcher().apply {
            maxRequests = 64
            maxRequestsPerHost = 18
        }
        OkHttpClient.Builder()
            .dispatcher(dispatcher)
            .connectionPool(ConnectionPool(16, 5, TimeUnit.MINUTES))
            .connectTimeout(7, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    @Volatile
    private var customTmdbKeyOverride: String = ""

    fun setCustomTmdbKey(key: String) {
        customTmdbKeyOverride = key.trim()
    }

    private val tmdbApiKey: String
        get() = customTmdbKeyOverride.ifBlank { BuildConfig.TMDB_API_KEY.trim() }

    fun hasTmdbKey(): Boolean =
        tmdbApiKey.isNotBlank() && !tmdbApiKey.equals("MY_TMDB_API_KEY", ignoreCase = true)

    fun isUsingCustomTmdbKey(): Boolean = customTmdbKeyOverride.isNotBlank()

    private val tmdbGenreMap = mapOf(
        28 to "أكشن",
        12 to "مغامرة",
        16 to "رسوم متحركة",
        35 to "كوميديا",
        80 to "جريمة",
        99 to "وثائقي",
        18 to "دراما",
        10751 to "عائلي",
        14 to "فانتازيا",
        36 to "تاريخي",
        27 to "رعب",
        10402 to "موسيقى",
        9648 to "غموض",
        10749 to "رومانسي",
        878 to "خيال علمي",
        10770 to "فيلم تلفزيوني",
        53 to "إثارة",
        10752 to "حرب",
        37 to "غربي",
        10759 to "أكشن ومغامرة",
        10762 to "أطفال",
        10765 to "خيال علمي وفانتازيا",
        10768 to "حرب وسياسة"
    )

    private suspend fun getJsonString(url: String): String = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "CINAR-Android/2.0 (Stremio-Protocol-v3)")
            .header("Accept", "application/json")
            .build()
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("HTTP ${response.code}: ${response.message}")
            }
            response.body?.string().orEmpty()
        }
    }

    private suspend fun postJsonString(url: String, jsonBody: String): String = withContext(Dispatchers.IO) {
        val body = jsonBody.toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url(url)
            .post(body)
            .header("User-Agent", "CINAR-Android/2.0")
            .header("Accept", "application/json")
            .build()
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("HTTP ${response.code}: ${response.message}")
            }
            response.body?.string().orEmpty()
        }
    }

    // ---- TMDB v3 API (High-res Arabic posters, backdrops, Top 10, Classics, People, Networks) ----
    suspend fun fetchTmdbTrending(): List<MediaItem> = runCatching {
        if (!hasTmdbKey()) return@runCatching emptyList()
        val raw = getJsonString("https://api.themoviedb.org/3/trending/all/week?api_key=$tmdbApiKey&language=ar-SA")
        parseTmdbList(raw)
    }.getOrDefault(emptyList())

    suspend fun fetchTmdbPopularMovies(): List<MediaItem> = runCatching {
        if (!hasTmdbKey()) return@runCatching emptyList()
        val raw = getJsonString("https://api.themoviedb.org/3/movie/popular?api_key=$tmdbApiKey&language=ar-SA")
        parseTmdbList(raw, forcedType = MediaType.MOVIE)
    }.getOrDefault(emptyList())

    suspend fun fetchTmdbTopRatedMovies(): List<MediaItem> = runCatching {
        if (!hasTmdbKey()) return@runCatching emptyList()
        val raw = getJsonString("https://api.themoviedb.org/3/movie/top_rated?api_key=$tmdbApiKey&language=ar-SA")
        parseTmdbList(raw, forcedType = MediaType.MOVIE)
    }.getOrDefault(emptyList())

    suspend fun fetchTmdbPopularTv(): List<MediaItem> = runCatching {
        if (!hasTmdbKey()) return@runCatching emptyList()
        val raw = getJsonString("https://api.themoviedb.org/3/tv/popular?api_key=$tmdbApiKey&language=ar-SA")
        parseTmdbList(raw, forcedType = MediaType.SERIES)
    }.getOrDefault(emptyList())

    suspend fun fetchTmdbTopRatedTv(): List<MediaItem> = runCatching {
        if (!hasTmdbKey()) return@runCatching emptyList()
        val raw = getJsonString("https://api.themoviedb.org/3/tv/top_rated?api_key=$tmdbApiKey&language=ar-SA")
        parseTmdbList(raw, forcedType = MediaType.SERIES)
    }.getOrDefault(emptyList())

    suspend fun fetchTmdbUpcomingMovies(): List<MediaItem> = runCatching {
        if (!hasTmdbKey()) return@runCatching emptyList()
        val raw = getJsonString("https://api.themoviedb.org/3/movie/upcoming?api_key=$tmdbApiKey&language=ar-SA")
        parseTmdbList(raw, forcedType = MediaType.MOVIE)
    }.getOrDefault(emptyList())

    suspend fun fetchTmdbClassics(): List<MediaItem> = runCatching {
        if (!hasTmdbKey()) return@runCatching emptyList()
        val raw = getJsonString(
            "https://api.themoviedb.org/3/discover/movie?api_key=$tmdbApiKey&language=ar-SA" +
                "&primary_release_date.lte=1985-12-31&vote_count.gte=1200&sort_by=vote_average.desc"
        )
        parseTmdbList(raw, forcedType = MediaType.MOVIE)
    }.getOrDefault(emptyList())

    suspend fun fetchTmdbTrendingPeople(): List<PersonCredit> = runCatching {
        if (!hasTmdbKey()) return@runCatching emptyList()
        val raw = getJsonString("https://api.themoviedb.org/3/person/popular?api_key=$tmdbApiKey&language=ar-SA")
        val arr = JSONObject(raw).optJSONArray("results") ?: return@runCatching emptyList()
        val list = mutableListOf<PersonCredit>()
        for (i in 0 until minOf(arr.length(), 18)) {
            val obj = arr.getJSONObject(i)
            val id = obj.optInt("id", -1)
            val profile = obj.optString("profile_path").takeIf { it.isNotBlank() && it != "null" } ?: continue
            val dept = obj.optString("known_for_department")
            val role = when (dept) {
                "Directing" -> "مخرج"
                "Writing" -> "كاتب"
                else -> "ممثل"
            }
            val knownFor = obj.optJSONArray("known_for")?.optJSONObject(0)?.let {
                it.optString("title").ifBlank { it.optString("name") }
            }.orEmpty()
            list.add(
                PersonCredit(
                    id = id,
                    name = obj.optString("name"),
                    roleLabel = role,
                    profileUrl = "https://image.tmdb.org/t/p/w342$profile",
                    knownFor = knownFor
                )
            )
        }
        list
    }.getOrDefault(emptyList())

    // ---- Real Non-AI Profile Avatars (Movies & TV Stars via TMDB • Independent Anime Franchises via AniList GraphQL) ----
    suspend fun fetchRealActorAvatars(query: String? = null): List<RealAvatarOption> = runCatching {
        if (!hasTmdbKey()) return@runCatching emptyList()
        val url = if (query.isNullOrBlank()) {
            "https://api.themoviedb.org/3/person/popular?api_key=$tmdbApiKey&language=ar-SA"
        } else {
            val encoded = URLEncoder.encode(query.trim(), "UTF-8")
            "https://api.themoviedb.org/3/search/person?api_key=$tmdbApiKey&language=ar-SA&include_adult=false&query=$encoded"
        }
        val arr = JSONObject(getJsonString(url)).optJSONArray("results") ?: return@runCatching emptyList()
        val list = mutableListOf<RealAvatarOption>()
        for (i in 0 until minOf(arr.length(), 24)) {
            val obj = arr.getJSONObject(i)
            val id = obj.optInt("id", -1)
            val profile = obj.optString("profile_path").takeIf { it.isNotBlank() && it != "null" } ?: continue
            val name = obj.optString("name").takeIf { it.isNotBlank() } ?: continue
            val knownFor = obj.optJSONArray("known_for")?.optJSONObject(0)?.let {
                it.optString("title").ifBlank { it.optString("name") }
            }.orEmpty()
            list.add(
                RealAvatarOption(
                    id = "actor_$id",
                    name = name,
                    category = RealAvatarCategory.ACTOR,
                    imageUrl = "https://image.tmdb.org/t/p/w342$profile",
                    subtitle = knownFor.ifBlank { "سينما وهوليوود" }
                )
            )
        }
        list
    }.getOrDefault(emptyList())

    suspend fun fetchRealAnimeAvatars(query: String? = null): List<RealAvatarOption> = runCatching {
        val clean = query?.trim().orEmpty()
        // 1. Primary: Ultra-fast AniList GraphQL API (high-resolution portraits sorted by popularity/favorites)
        val aniListResults = runCatching {
            val gql = if (clean.isBlank()) {
                """
                query {
                  Page(page: 1, perPage: 28) {
                    characters(sort: [FAVOURITES_DESC]) {
                      id
                      name { full }
                      image { large }
                      media(perPage: 1, sort: [POPULARITY_DESC]) {
                        nodes { title { english romaji } }
                      }
                    }
                  }
                }
                """.trimIndent()
            } else {
                """
                query (${"$"}search: String) {
                  Page(page: 1, perPage: 28) {
                    characters(search: ${"$"}search, sort: [FAVOURITES_DESC]) {
                      id
                      name { full }
                      image { large }
                      media(perPage: 1, sort: [POPULARITY_DESC]) {
                        nodes { title { english romaji } }
                      }
                    }
                  }
                }
                """.trimIndent()
            }
            val payload = JSONObject().put("query", gql)
            if (clean.isNotBlank()) {
                payload.put("variables", JSONObject().put("search", clean))
            }
            val raw = postJsonString("https://graphql.anilist.co", payload.toString())
            val chars = JSONObject(raw)
                .optJSONObject("data")
                ?.optJSONObject("Page")
                ?.optJSONArray("characters")
                ?: JSONArray()
            val out = mutableListOf<RealAvatarOption>()
            for (i in 0 until chars.length()) {
                val c = chars.getJSONObject(i)
                val id = c.optInt("id", -1)
                val fullName = c.optJSONObject("name")?.optString("full")?.takeIf { it.isNotBlank() } ?: continue
                val img = c.optJSONObject("image")?.optString("large")
                    ?.takeIf { it.startsWith("http") && !it.contains("default.jpg") } ?: continue
                val animeTitle = c.optJSONObject("media")
                    ?.optJSONArray("nodes")
                    ?.optJSONObject(0)
                    ?.optJSONObject("title")
                    ?.let { t -> t.optString("english").ifBlank { t.optString("romaji") } }
                    .orEmpty()
                out.add(
                    RealAvatarOption(
                        id = "anilist_char_$id",
                        name = fullName,
                        category = RealAvatarCategory.ANIME,
                        imageUrl = img,
                        subtitle = animeTitle.ifBlank { "شخصية أنمي شهيرة" }
                    )
                )
            }
            out
        }.getOrDefault(emptyList())

        if (aniListResults.isNotEmpty()) {
            return@runCatching aniListResults
        }

        // 2. Backup: Jikan v4 (MyAnimeList) if AniList is unavailable
        val jikanUrl = if (clean.isBlank()) {
            "https://api.jikan.moe/v4/top/characters?limit=24"
        } else {
            val encoded = URLEncoder.encode(clean, "UTF-8")
            "https://api.jikan.moe/v4/characters?q=$encoded&order_by=favorites&sort=desc&limit=24"
        }
        val arr = JSONObject(getJsonString(jikanUrl)).optJSONArray("data") ?: return@runCatching emptyList()
        val list = mutableListOf<RealAvatarOption>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val malId = obj.optInt("mal_id", -1)
            val name = obj.optString("name").takeIf { it.isNotBlank() } ?: continue
            val img = obj.optJSONObject("images")?.optJSONObject("jpg")?.optString("image_url")
                ?.takeIf { it.startsWith("http") && !it.contains("questionmark") } ?: continue
            val kanji = obj.optString("name_kanji").takeIf { it.isNotBlank() && it != "null" }.orEmpty()
            list.add(
                RealAvatarOption(
                    id = "anime_char_$malId",
                    name = name,
                    category = RealAvatarCategory.ANIME,
                    imageUrl = img,
                    subtitle = kanji.ifBlank { "شخصية أنمي شهيرة" }
                )
            )
        }
        list
    }.getOrDefault(emptyList())

    suspend fun fetchAnimeFranchiseCharacters(
        franchise: AnimeFranchise,
        limit: Int = 12
    ): List<RealAvatarOption> = runCatching {
        val byIdGql = """
            query (${"$"}id: Int, ${"$"}perPage: Int) {
              Media(id: ${"$"}id, type: ANIME) {
                title { english romaji }
                characters(sort: [FAVOURITES_DESC, ROLE], perPage: ${"$"}perPage) {
                  nodes {
                    id
                    name { full }
                    image { large }
                  }
                }
              }
            }
        """.trimIndent()
        val payload = JSONObject()
            .put("query", byIdGql)
            .put("variables", JSONObject().put("id", franchise.anilistMediaId).put("perPage", limit))
        val raw = postJsonString("https://graphql.anilist.co", payload.toString())
        val nodes = JSONObject(raw)
            .optJSONObject("data")
            ?.optJSONObject("Media")
            ?.optJSONObject("characters")
            ?.optJSONArray("nodes")
            ?: JSONArray()
        val out = mutableListOf<RealAvatarOption>()
        for (i in 0 until nodes.length()) {
            val c = nodes.getJSONObject(i)
            val id = c.optInt("id", -1)
            val fullName = c.optJSONObject("name")?.optString("full")?.takeIf { it.isNotBlank() } ?: continue
            val img = c.optJSONObject("image")?.optString("large")
                ?.takeIf { it.startsWith("http") && !it.contains("default.jpg") } ?: continue
            out.add(
                RealAvatarOption(
                    id = "fr_${franchise.id}_$id",
                    name = fullName,
                    category = RealAvatarCategory.ANIME,
                    imageUrl = img,
                    subtitle = franchise.labelEn,
                    franchiseId = franchise.id
                )
            )
        }
        if (out.isNotEmpty()) return@runCatching out

        // Fallback to AniList search if media ID lookup returns empty
        fetchRealAnimeAvatars(franchise.searchTerm).map {
            it.copy(franchiseId = franchise.id, subtitle = franchise.labelEn)
        }.take(limit)
    }.getOrDefault(emptyList())

    suspend fun fetchTmdbPersonWorks(personId: Int): List<MediaItem> = runCatching {
        if (!hasTmdbKey()) return@runCatching emptyList()
        val raw = getJsonString("https://api.themoviedb.org/3/person/$personId/combined_credits?api_key=$tmdbApiKey&language=ar-SA")
        val root = JSONObject(raw)
        val cast = root.optJSONArray("cast") ?: JSONArray()
        val crew = root.optJSONArray("crew") ?: JSONArray()
        val combined = JSONArray()
        for (i in 0 until minOf(cast.length(), 14)) combined.put(cast.get(i))
        for (i in 0 until minOf(crew.length(), 8)) combined.put(crew.get(i))
        parseTmdbList(JSONObject().put("results", combined).toString())
            .distinctBy { it.id }
            .sortedByDescending { it.rating }
    }.getOrDefault(emptyList())

    suspend fun fetchTmdbByNetwork(networkId: Int): List<MediaItem> = runCatching {
        if (!hasTmdbKey()) return@runCatching emptyList()
        val raw = getJsonString(
            "https://api.themoviedb.org/3/discover/tv?api_key=$tmdbApiKey&language=ar-SA" +
                "&with_networks=$networkId&sort_by=popularity.desc"
        )
        parseTmdbList(raw, forcedType = MediaType.SERIES)
    }.getOrDefault(emptyList())

    suspend fun fetchTmdbByCompany(companyId: Int): List<MediaItem> = coroutineScope {
        if (!hasTmdbKey()) return@coroutineScope emptyList()
        val moviesDef = async {
            runCatching {
                val raw = getJsonString(
                    "https://api.themoviedb.org/3/discover/movie?api_key=$tmdbApiKey&language=ar-SA" +
                        "&with_companies=$companyId&sort_by=popularity.desc"
                )
                parseTmdbList(raw, forcedType = MediaType.MOVIE)
            }.getOrDefault(emptyList())
        }
        val tvDef = async {
            runCatching {
                val raw = getJsonString(
                    "https://api.themoviedb.org/3/discover/tv?api_key=$tmdbApiKey&language=ar-SA" +
                        "&with_companies=$companyId&sort_by=popularity.desc"
                )
                parseTmdbList(raw, forcedType = MediaType.SERIES)
            }.getOrDefault(emptyList())
        }
        (moviesDef.await() + tvDef.await())
            .distinctBy { it.id }
            .sortedByDescending { it.rating }
    }

    suspend fun searchTmdbMulti(query: String): List<MediaItem> = runCatching {
        if (!hasTmdbKey()) return@runCatching emptyList()
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        val raw = getJsonString("https://api.themoviedb.org/3/search/multi?api_key=$tmdbApiKey&language=ar-SA&include_adult=false&query=$encoded")
        parseTmdbList(raw)
    }.getOrDefault(emptyList())

    suspend fun fetchTmdbCredits(tmdbId: Int, isMovie: Boolean): List<String> =
        fetchTmdbCreditsDetailed(tmdbId, isMovie).map { it.name }

    suspend fun fetchTmdbCreditsDetailed(tmdbId: Int, isMovie: Boolean): List<PersonCredit> = runCatching {
        if (!hasTmdbKey()) return@runCatching emptyList()
        val kind = if (isMovie) "movie" else "tv"
        val raw = getJsonString("https://api.themoviedb.org/3/$kind/$tmdbId/credits?api_key=$tmdbApiKey&language=ar-SA")
        val cast = JSONObject(raw).optJSONArray("cast") ?: return@runCatching emptyList()
        val list = mutableListOf<PersonCredit>()
        for (i in 0 until minOf(cast.length(), 14)) {
            val obj = cast.getJSONObject(i)
            val name = obj.optString("name")
            if (name.isBlank()) continue
            val id = obj.optInt("id", -1)
            val profile = obj.optString("profile_path").takeIf { it.isNotBlank() && it != "null" }
            val role = obj.optString("character").ifBlank { "ممثل" }
            list.add(
                PersonCredit(
                    id = id,
                    name = name,
                    roleLabel = role,
                    profileUrl = profile?.let { "https://image.tmdb.org/t/p/w342$it" }
                )
            )
        }
        list
    }.getOrDefault(emptyList())

    suspend fun fetchTmdbCrewCredits(tmdbId: Int, isMovie: Boolean): List<com.example.core.CrewCredit> = runCatching {
        if (!hasTmdbKey() || tmdbId <= 0) return@runCatching emptyList()
        val kind = if (isMovie) "movie" else "tv"
        val raw = getJsonString("https://api.themoviedb.org/3/$kind/$tmdbId/credits?api_key=$tmdbApiKey&language=en-US")
        val crew = JSONObject(raw).optJSONArray("crew") ?: return@runCatching emptyList()

        val buckets = linkedMapOf<String, MutableSet<String>>(
            "director" to linkedSetOf(),
            "writer" to linkedSetOf(),
            "music" to linkedSetOf(),
            "camera" to linkedSetOf(),
            "editor" to linkedSetOf(),
            "producer" to linkedSetOf()
        )
        for (i in 0 until minOf(crew.length(), 80)) {
            val obj = crew.optJSONObject(i) ?: continue
            val name = obj.optString("name").trim()
            if (name.isBlank()) continue
            val job = obj.optString("job").trim().lowercase(Locale.ROOT)
            when {
                job == "director" -> buckets["director"]?.add(name)
                job in setOf("screenplay", "writer", "story", "teleplay") -> buckets["writer"]?.add(name)
                job in setOf("original music composer", "music", "composer") -> buckets["music"]?.add(name)
                job in setOf("director of photography", "cinematography") -> buckets["camera"]?.add(name)
                job == "editor" -> buckets["editor"]?.add(name)
                job == "producer" -> buckets["producer"]?.add(name)
            }
        }
        val labels = mapOf(
            "director" to ("إخراج" to "Director"),
            "writer" to ("سيناريو" to "Writer"),
            "music" to ("موسيقى" to "Music"),
            "camera" to ("تصوير" to "Cinematography"),
            "editor" to ("مونتاج" to "Editor"),
            "producer" to ("إنتاج" to "Producer")
        )
        buckets.entries.mapNotNull { (key, names) ->
            if (names.isEmpty()) null
            else {
                val pair = labels[key] ?: (key to key)
                com.example.core.CrewCredit(
                    key = key,
                    roleAr = pair.first,
                    roleEn = pair.second,
                    names = names.take(3)
                )
            }
        }
    }.getOrDefault(emptyList())

    suspend fun fetchTmdbCollectionParts(tmdbId: Int, isMovie: Boolean): com.example.core.FranchiseCollection? = runCatching {
        if (!hasTmdbKey() || !isMovie || tmdbId <= 0) return@runCatching null
        val detailsRaw = getJsonString("https://api.themoviedb.org/3/movie/$tmdbId?api_key=$tmdbApiKey&language=ar-SA")
        val belongs = JSONObject(detailsRaw).optJSONObject("belongs_to_collection") ?: return@runCatching null
        val colId = belongs.optInt("id", -1)
        if (colId <= 0) return@runCatching null
        val colRaw = getJsonString("https://api.themoviedb.org/3/collection/$colId?api_key=$tmdbApiKey&language=ar-SA")
        val colObj = JSONObject(colRaw)
        val colName = colObj.optString("name").ifBlank { belongs.optString("name") }.trim()
        val partsArr = colObj.optJSONArray("parts") ?: return@runCatching null
        val parts = mutableListOf<MediaItem>()
        for (i in 0 until partsArr.length()) {
            val p = partsArr.optJSONObject(i) ?: continue
            val pid = p.optInt("id", -1)
            if (pid <= 0) continue
            val title = p.optString("title").ifBlank { p.optString("original_title") }.trim()
            if (title.isBlank()) continue
            val poster = p.optString("poster_path").takeIf { it.isNotBlank() && it != "null" }
            val backdrop = p.optString("backdrop_path").takeIf { it.isNotBlank() && it != "null" }
            val date = p.optString("release_date")
            val yr = date.take(4).toIntOrNull() ?: 0
            val rating = p.optDouble("vote_average", 0.0).takeIf { !it.isNaN() && it > 0.0 } ?: 0.0
            parts.add(
                MediaItem(
                    id = "tmdb_movie_$pid",
                    title = title,
                    originalTitle = p.optString("original_title", title),
                    synopsis = p.optString("overview").trim(),
                    type = MediaType.MOVIE,
                    posterUrl = poster?.let { "https://image.tmdb.org/t/p/w342$it" },
                    backdropUrl = backdrop?.let { "https://image.tmdb.org/t/p/w780$it" },
                    rating = rating,
                    year = yr,
                    tmdbId = pid,
                    genres = listOf(colName.ifBlank { "سلسلة" })
                )
            )
        }
        val sorted = parts.filter { !it.posterUrl.isNullOrBlank() || it.year > 0 }
            .sortedWith(compareBy<MediaItem> { if (it.year > 0) it.year else 9999 }.thenBy { it.title })
        if (sorted.size < 2) null
        else com.example.core.FranchiseCollection(name = colName.ifBlank { "السلسلة" }, parts = sorted)
    }.getOrNull()

    suspend fun fetchTmdbExternalImdbId(tmdbId: Int, isMovie: Boolean): String? = runCatching {
        if (!hasTmdbKey()) return@runCatching null
        val kind = if (isMovie) "movie" else "tv"
        val raw = getJsonString("https://api.themoviedb.org/3/$kind/$tmdbId/external_ids?api_key=$tmdbApiKey")
        JSONObject(raw).optString("imdb_id").takeIf { it.startsWith("tt") }
    }.getOrNull()

    private val tmdbLogoCache = java.util.concurrent.ConcurrentHashMap<String, String>()

    suspend fun fetchTmdbTitleLogo(tmdbId: Int, isMovie: Boolean, preferArabic: Boolean = true): String? {
        if (!hasTmdbKey() || tmdbId <= 0) return null
        val kind = if (isMovie) "movie" else "tv"
        val cacheKey = "${kind}_${tmdbId}_${if (preferArabic) "ar" else "en"}"
        val cached = tmdbLogoCache[cacheKey]
        if (cached != null) return cached.ifEmpty { null }

        return runCatching {
            val raw = getJsonString(
                "https://api.themoviedb.org/3/$kind/$tmdbId/images?api_key=$tmdbApiKey&include_image_language=ar,en,null"
            )
            val logos = JSONObject(raw).optJSONArray("logos") ?: return@runCatching null
            data class Candidate(val path: String, val lang: String?, val votes: Double, val width: Int)
            val candidates = buildList {
                for (i in 0 until logos.length()) {
                    val obj = logos.optJSONObject(i) ?: continue
                    val path = obj.optString("file_path").takeIf { it.isNotBlank() && it != "null" } ?: continue
                    if (path.endsWith(".svg", ignoreCase = true)) continue
                    val lang = obj.optString("iso_639_1").takeIf { it.isNotBlank() && it != "null" }
                    add(Candidate(path, lang, obj.optDouble("vote_average", 0.0), obj.optInt("width", 0)))
                }
            }
            val best = if (preferArabic) {
                candidates.filter { it.lang == "ar" }.maxByOrNull { it.votes * 100 + it.width / 100.0 }
                    ?: candidates.filter { it.lang == "en" }.maxByOrNull { it.votes * 100 + it.width / 100.0 }
                    ?: candidates.filter { it.lang == null }.maxByOrNull { it.votes * 100 + it.width / 100.0 }
                    ?: candidates.maxByOrNull { it.votes * 100 + it.width / 100.0 }
            } else {
                candidates.filter { it.lang == "en" }.maxByOrNull { it.votes * 100 + it.width / 100.0 }
                    ?: candidates.filter { it.lang == null }.maxByOrNull { it.votes * 100 + it.width / 100.0 }
                    ?: candidates.filter { it.lang == "ar" }.maxByOrNull { it.votes * 100 + it.width / 100.0 }
                    ?: candidates.maxByOrNull { it.votes * 100 + it.width / 100.0 }
            }
            val resolved = best?.let { "https://image.tmdb.org/t/p/w500${it.path}" }
            tmdbLogoCache[cacheKey] = resolved.orEmpty()
            resolved
        }.getOrNull()
    }

    private val tmdbArabicPosterCache = java.util.concurrent.ConcurrentHashMap<String, String>()

    suspend fun fetchTmdbArabicPosterUrl(tmdbId: Int, isMovie: Boolean): String? {
        if (!hasTmdbKey() || tmdbId <= 0) return null
        val kind = if (isMovie) "movie" else "tv"
        val cacheKey = "${kind}_ar_poster_v2_$tmdbId"
        tmdbArabicPosterCache[cacheKey]?.let { return it.ifEmpty { null } }

        return runCatching {
            val raw = getJsonString(
                "https://api.themoviedb.org/3/$kind/$tmdbId/images?api_key=$tmdbApiKey&include_image_language=ar,ar-SA,ar-AE,ar-EG,null"
            )
            val posters = JSONObject(raw).optJSONArray("posters") ?: run {
                tmdbArabicPosterCache[cacheKey] = ""
                return@runCatching null
            }
            var bestArPath: String? = null
            var bestArScore = Double.NEGATIVE_INFINITY
            var bestNeutralPath: String? = null
            var bestNeutralScore = Double.NEGATIVE_INFINITY
            for (i in 0 until posters.length()) {
                val obj = posters.optJSONObject(i) ?: continue
                val lang = obj.optString("iso_639_1").trim().lowercase(Locale.ROOT)
                val path = obj.optString("file_path").takeIf { it.isNotBlank() && it != "null" } ?: continue
                val aspect = obj.optDouble("aspect_ratio", 0.67)
                val portraitBonus = if (aspect in 0.60..0.75) 40.0 else 0.0
                val score = obj.optDouble("vote_average", 0.0) * 100.0 + obj.optInt("vote_count", 0) * 4.0 + portraitBonus
                if (lang == "ar" || lang.startsWith("ar-")) {
                    if (score > bestArScore) {
                        bestArScore = score
                        bestArPath = path
                    }
                } else if (lang.isBlank() || lang == "null") {
                    if (score > bestNeutralScore) {
                        bestNeutralScore = score
                        bestNeutralPath = path
                    }
                }
            }
            // Strongly prefer official Arabic theatrical posters; leave neutral/textless as backup if none exist
            val chosenPath = bestArPath ?: bestNeutralPath
            val resolved = chosenPath?.let { "https://image.tmdb.org/t/p/w500$it" }
            tmdbArabicPosterCache[cacheKey] = resolved.orEmpty()
            resolved
        }.getOrNull()
    }

    data class TmdbArtworkEnrichment(
        val tmdbId: Int,
        val isMovie: Boolean,
        val arabicPosterUrl: String? = null,
        val backdropUrl: String? = null,
        val titleLogoUrl: String? = null,
        val arabicTitle: String? = null,
        val arabicSynopsis: String? = null,
        val trailerUrls: List<String> = emptyList()
    )

    private val tmdbEnrichCache = java.util.concurrent.ConcurrentHashMap<String, TmdbArtworkEnrichment>()

    suspend fun enrichFromTmdbByTitle(
        query: String,
        preferMovie: Boolean,
        year: Int = 0,
        preferArabic: Boolean = true,
        existingTmdbId: Int? = null
    ): TmdbArtworkEnrichment? {
        if (!hasTmdbKey()) return null
        val cleanQuery = query.trim()
        val cacheKey = "${existingTmdbId ?: cleanQuery.lowercase(Locale.ROOT)}_${preferMovie}_${year}_$preferArabic"
        tmdbEnrichCache[cacheKey]?.let { return it }

        return runCatching {
            val matchObj: JSONObject?
            val resolvedId: Int
            val resolvedIsMovie: Boolean
            var arTitle: String? = null
            var arOverview: String? = null
            var backdropPath: String? = null
            var posterPath: String? = null

            if (existingTmdbId != null && existingTmdbId > 0) {
                resolvedId = existingTmdbId
                resolvedIsMovie = preferMovie
                val kind = if (resolvedIsMovie) "movie" else "tv"
                matchObj = runCatching {
                    JSONObject(getJsonString("https://api.themoviedb.org/3/$kind/$resolvedId?api_key=$tmdbApiKey&language=ar-SA"))
                }.getOrNull()
                if (matchObj != null) {
                    arTitle = matchObj.optString(if (resolvedIsMovie) "title" else "name").takeIf { it.isNotBlank() && it != "null" }
                    arOverview = matchObj.optString("overview").takeIf { it.isNotBlank() && it != "null" }
                    backdropPath = matchObj.optString("backdrop_path").takeIf { it.isNotBlank() && it != "null" }
                    posterPath = matchObj.optString("poster_path").takeIf { it.isNotBlank() && it != "null" }
                }
            } else {
                if (cleanQuery.isBlank()) return@runCatching null
                val encoded = URLEncoder.encode(cleanQuery, "UTF-8")
                val raw = getJsonString("https://api.themoviedb.org/3/search/multi?api_key=$tmdbApiKey&language=ar-SA&include_adult=false&query=$encoded")
                val results = JSONObject(raw).optJSONArray("results") ?: return@runCatching null
                var bestScore = Int.MIN_VALUE
                var best: JSONObject? = null
                var bestMovie = preferMovie
                for (i in 0 until minOf(results.length(), 10)) {
                    val obj = results.optJSONObject(i) ?: continue
                    val mt = obj.optString("media_type")
                    if (mt != "movie" && mt != "tv") continue
                    val isM = mt == "movie"
                    val dateStr = if (isM) obj.optString("release_date") else obj.optString("first_air_date")
                    val y = dateStr.take(4).toIntOrNull() ?: 0
                    val pop = obj.optDouble("popularity", 0.0).toInt().coerceAtMost(50)
                    val score = (if (isM == preferMovie) 40 else 0) +
                        (if (year > 1950 && y > 1950 && kotlin.math.abs(y - year) <= 1) 45 else 0) +
                        (if (!obj.optString("backdrop_path").isNullOrBlank() && obj.optString("backdrop_path") != "null") 12 else 0) +
                        pop
                    if (score > bestScore) {
                        bestScore = score
                        best = obj
                        bestMovie = isM
                    }
                }
                matchObj = best ?: return@runCatching null
                resolvedId = matchObj.optInt("id", -1)
                if (resolvedId <= 0) return@runCatching null
                resolvedIsMovie = bestMovie
                arTitle = matchObj.optString(if (resolvedIsMovie) "title" else "name").takeIf { it.isNotBlank() && it != "null" }
                arOverview = matchObj.optString("overview").takeIf { it.isNotBlank() && it != "null" }
                backdropPath = matchObj.optString("backdrop_path").takeIf { it.isNotBlank() && it != "null" }
                posterPath = matchObj.optString("poster_path").takeIf { it.isNotBlank() && it != "null" }
            }

            coroutineScope {
                val logoDef = async { fetchTmdbTitleLogo(resolvedId, resolvedIsMovie, preferArabic = preferArabic) }
                val arPosterDef = async { if (preferArabic) fetchTmdbArabicPosterUrl(resolvedId, resolvedIsMovie) else null }
                val trailersDef = async { fetchTmdbTrailerUrls(resolvedId, resolvedIsMovie) }

                val enriched = TmdbArtworkEnrichment(
                    tmdbId = resolvedId,
                    isMovie = resolvedIsMovie,
                    arabicPosterUrl = arPosterDef.await() ?: posterPath?.let { "https://image.tmdb.org/t/p/w500$it" },
                    backdropUrl = backdropPath?.let { "https://image.tmdb.org/t/p/w780$it" },
                    titleLogoUrl = logoDef.await(),
                    arabicTitle = arTitle,
                    arabicSynopsis = arOverview,
                    trailerUrls = trailersDef.await()
                )
                tmdbEnrichCache[cacheKey] = enriched
                enriched
            }
        }.getOrNull()
    }

    suspend fun fetchTmdbTrailerUrls(tmdbId: Int, isMovie: Boolean): List<String> = runCatching {
        if (!hasTmdbKey() || tmdbId <= 0) return@runCatching emptyList()
        val kind = if (isMovie) "movie" else "tv"

        data class VideoCand(val url: String, val priority: Int)

        fun collectYouTubeUrls(json: String, isArabicFeed: Boolean): List<VideoCand> {
            val results = JSONObject(json).optJSONArray("results") ?: return emptyList()
            val out = mutableListOf<VideoCand>()
            for (i in 0 until results.length()) {
                val obj = results.optJSONObject(i) ?: continue
                if (!obj.optString("site").equals("YouTube", ignoreCase = true)) continue
                val key = obj.optString("key").takeIf { it.isNotBlank() && it != "null" } ?: continue
                val type = obj.optString("type")
                val official = obj.optBoolean("official", false)
                val basePrio = when {
                    type.equals("Trailer", true) && official -> 100
                    type.equals("Trailer", true) -> 75
                    type.equals("Teaser", true) && official -> 55
                    type.equals("Teaser", true) -> 35
                    else -> 15
                }
                val langBonus = if (isArabicFeed) 10 else 0
                out.add(VideoCand("https://www.youtube.com/watch?v=$key", basePrio + langBonus))
            }
            return out
        }

        coroutineScope {
            val arDef = async {
                runCatching {
                    getJsonString("https://api.themoviedb.org/3/$kind/$tmdbId/videos?api_key=$tmdbApiKey&language=ar-SA")
                }.getOrNull()?.let { collectYouTubeUrls(it, true) }.orEmpty()
            }
            val enDef = async {
                runCatching {
                    getJsonString("https://api.themoviedb.org/3/$kind/$tmdbId/videos?api_key=$tmdbApiKey&language=en-US")
                }.getOrNull()?.let { collectYouTubeUrls(it, false) }.orEmpty()
            }
            (arDef.await() + enDef.await())
                .sortedByDescending { it.priority }
                .map { it.url }
                .distinct()
        }
    }.getOrDefault(emptyList())

    suspend fun fetchTmdbTrailerUrl(tmdbId: Int, isMovie: Boolean): String? =
        fetchTmdbTrailerUrls(tmdbId, isMovie).firstOrNull()

    private val directTrailerCache = java.util.concurrent.ConcurrentHashMap<String, String>()

    suspend fun resolveDirectTrailerStream(candidateUrl: String): String? = withContext(Dispatchers.IO) {
        val clean = candidateUrl.trim()
        if (clean.isBlank()) return@withContext null
        if (clean.contains(".mp4", ignoreCase = true) || clean.contains(".m3u8", ignoreCase = true)) {
            return@withContext clean
        }
        val videoId = Regex("(?:youtube\\.com/watch\\?v=|youtu\\.be/|youtube\\.com/embed/|youtube\\.com/shorts/)([A-Za-z0-9_-]{6,15})")
            .find(clean)?.groupValues?.getOrNull(1)
            ?: return@withContext null
        directTrailerCache[videoId]?.takeIf { it.isNotBlank() }?.let { return@withContext it }

        val fastClient = httpClient.newBuilder()
            .connectTimeout(2800, TimeUnit.MILLISECONDS)
            .readTimeout(3500, TimeUnit.MILLISECONDS)
            .build()
        val pipedHosts = listOf(
            "https://api.piped.private.coffee",
            "https://pipedapi.kavin.rocks",
            "https://pipedapi.tokhmi.xyz",
            "https://pipedapi.r4fo.com"
        )
        for (host in pipedHosts) {
            val resolved = runCatching {
                val req = Request.Builder()
                    .url("$host/streams/$videoId")
                    .header("User-Agent", "CINAR-Android/2.0")
                    .header("Accept", "application/json")
                    .build()
                fastClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    val body = resp.body?.string().orEmpty()
                    if (body.isBlank() || !body.trimStart().startsWith("{")) return@use null
                    val json = JSONObject(body)
                    val videoStreams = json.optJSONArray("videoStreams")
                    var bestMuxedUrl: String? = null
                    var bestScore = -1
                    if (videoStreams != null) {
                        for (i in 0 until videoStreams.length()) {
                            val s = videoStreams.optJSONObject(i) ?: continue
                            val url = s.optString("url").takeIf { it.startsWith("http") } ?: continue
                            val videoOnly = s.optBoolean("videoOnly", true)
                            if (videoOnly) continue
                            val qualityStr = s.optString("quality")
                            val mime = s.optString("mimeType")
                            val score = when {
                                qualityStr.contains("720") -> 100
                                qualityStr.contains("1080") -> 95
                                qualityStr.contains("480") -> 75
                                qualityStr.contains("360") -> 45
                                else -> 30
                            } + if (mime.contains("mp4", true)) 20 else 0
                            if (score > bestScore) {
                                bestScore = score
                                bestMuxedUrl = url
                            }
                        }
                    }
                    val hlsUrl = json.optString("hls").takeIf { it.startsWith("http") }
                    // Prefer crisp HLS if muxed stream is only low-res 360p
                    if (bestScore >= 80) bestMuxedUrl else (hlsUrl ?: bestMuxedUrl)
                }
            }.getOrNull()
            if (!resolved.isNullOrBlank()) {
                directTrailerCache[videoId] = resolved
                return@withContext resolved
            }
        }
        null
    }

    suspend fun fetchTmdbTvEpisodes(tmdbId: Int, season: Int = 1): List<Episode> = runCatching {
        if (!hasTmdbKey()) return@runCatching emptyList()
        val arRaw = runCatching {
            getJsonString("https://api.themoviedb.org/3/tv/$tmdbId/season/$season?api_key=$tmdbApiKey&language=ar-SA")
        }.getOrNull()
        val arEps = arRaw?.let { JSONObject(it).optJSONArray("episodes") }

        val needsEnFallback = arEps == null || arEps.length() == 0 || (0 until minOf(arEps.length(), 15)).any { idx ->
            val obj = arEps.getJSONObject(idx)
            val s = obj.optString("still_path")
            val ov = obj.optString("overview")
            s.isBlank() || s == "null" || ov.isBlank()
        }
        val enMap = if (needsEnFallback) {
            runCatching {
                val enRaw = getJsonString("https://api.themoviedb.org/3/tv/$tmdbId/season/$season?api_key=$tmdbApiKey&language=en-US")
                val enArr = JSONObject(enRaw).optJSONArray("episodes") ?: return@runCatching emptyMap()
                buildMap<Int, JSONObject> {
                    for (i in 0 until enArr.length()) {
                        val obj = enArr.getJSONObject(i)
                        put(obj.optInt("episode_number", i + 1), obj)
                    }
                }
            }.getOrDefault(emptyMap())
        } else {
            emptyMap()
        }

        val sourceArr = if (arEps != null && arEps.length() > 0) arEps else {
            if (enMap.isEmpty()) return@runCatching emptyList()
            val sorted = org.json.JSONArray()
            enMap.keys.sorted().forEach { sorted.put(enMap[it]) }
            sorted
        }

        val list = mutableListOf<Episode>()
        for (i in 0 until sourceArr.length()) {
            val ep = sourceArr.getJSONObject(i)
            val epNum = ep.optInt("episode_number", i + 1)
            val enFallback = enMap[epNum]
            val still = ep.optString("still_path").takeIf { it.isNotBlank() && it != "null" }
                ?: enFallback?.optString("still_path")?.takeIf { it.isNotBlank() && it != "null" }
            val title = ep.optString("name").takeIf { it.isNotBlank() && it != "null" }
                ?: enFallback?.optString("name")?.takeIf { it.isNotBlank() && it != "null" }
                ?: "الحلقة $epNum"
            val summary = ep.optString("overview").takeIf { it.isNotBlank() && it != "null" }
                ?: enFallback?.optString("overview")?.takeIf { it.isNotBlank() && it != "null" }
                ?: ""
            val runtime = ep.optInt("runtime", 0).takeIf { it > 0 }
                ?: enFallback?.optInt("runtime", 0)?.takeIf { it > 0 }
                ?: 42
            val airDate = ep.optString("air_date").takeIf { it.isNotBlank() && it != "null" }
                ?: enFallback?.optString("air_date")?.takeIf { it.isNotBlank() && it != "null" }
            val rating = ep.optDouble("vote_average", 0.0).takeIf { !it.isNaN() && it > 0.0 }
                ?: enFallback?.optDouble("vote_average", 0.0)?.takeIf { !it.isNaN() }
                ?: 0.0

            list.add(
                Episode(
                    id = "tmdb_ep_${tmdbId}_${season}_$epNum",
                    mediaId = "tmdb_tv_$tmdbId",
                    season = season,
                    number = epNum,
                    title = title,
                    summary = summary,
                    durationMinutes = runtime,
                    airDate = airDate,
                    thumbnailUrl = still?.let { "https://image.tmdb.org/t/p/w342$it" },
                    rating = rating
                )
            )
        }
        list
    }.getOrDefault(emptyList())

    private fun parseTmdbList(raw: String, forcedType: MediaType? = null): List<MediaItem> {
        val arr = JSONObject(raw).optJSONArray("results") ?: return emptyList()
        val list = mutableListOf<MediaItem>()
        for (i in 0 until minOf(arr.length(), 24)) {
            val obj = arr.getJSONObject(i)
            val mediaKind = obj.optString("media_type")
            if (forcedType == null && mediaKind == "person") continue
            val tmdbId = obj.optInt("id", -1)
            if (tmdbId <= 0) continue
            val isMovie = when (forcedType) {
                MediaType.MOVIE -> true
                MediaType.SERIES -> false
                else -> mediaKind == "movie" || obj.has("title")
            }
            val posterPath = obj.optString("poster_path").takeIf { it.isNotBlank() && it != "null" }
            val backdropPath = obj.optString("backdrop_path").takeIf { it.isNotBlank() && it != "null" }
            if (posterPath == null && backdropPath == null) continue

            val title = if (isMovie) {
                obj.optString("title").ifBlank { obj.optString("original_title") }
            } else {
                obj.optString("name").ifBlank { obj.optString("original_name") }
            }
            val origTitle = if (isMovie) obj.optString("original_title", title) else obj.optString("original_name", title)
            val dateStr = if (isMovie) obj.optString("release_date") else obj.optString("first_air_date")
            val year = dateStr.take(4).toIntOrNull() ?: 2025
            val rating = obj.optDouble("vote_average", 7.8).let { if (it.isNaN() || it <= 0.0) 7.8 else it }
            val genreIds = mutableListOf<Int>()
            obj.optJSONArray("genre_ids")?.let { g ->
                for (j in 0 until g.length()) genreIds.add(g.optInt(j))
            }
            val genres = genreIds.mapNotNull { tmdbGenreMap[it] }.ifEmpty {
                if (isMovie) listOf("سينما", "دراما") else listOf("دراما", "مسلسل")
            }
            val type = when {
                forcedType != null -> forcedType
                genreIds.contains(16) && obj.optString("original_language") == "ja" -> MediaType.ANIME
                genreIds.contains(99) -> MediaType.DOCUMENTARY
                genreIds.contains(16) -> MediaType.CARTOON
                isMovie -> MediaType.MOVIE
                else -> MediaType.SERIES
            }
            val synopsis = obj.optString("overview").ifBlank {
                "عمل سينمائي مميز متوفر بملصقات وخلفيات عالية الدقة عبر TMDB."
            }
            list.add(
                MediaItem(
                    id = if (isMovie) "tmdb_movie_$tmdbId" else "tmdb_tv_$tmdbId",
                    title = title,
                    originalTitle = origTitle,
                    synopsis = synopsis,
                    type = type,
                    posterUrl = posterPath?.let { "https://image.tmdb.org/t/p/w342$it" },
                    backdropUrl = backdropPath?.let { "https://image.tmdb.org/t/p/w780$it" }
                        ?: posterPath?.let { "https://image.tmdb.org/t/p/w500$it" },
                    rating = rating,
                    year = year,
                    runtimeMinutes = if (isMovie) 118 else 46,
                    seasonsCount = if (isMovie) 1 else 2,
                    ageRating = if (obj.optBoolean("adult", false)) "18+" else "PG-13",
                    genres = genres,
                    country = obj.optString("original_language", "EN").uppercase(),
                    language = obj.optString("original_language", "ar"),
                    tmdbId = tmdbId,
                    status = if (dateStr.isNotBlank()) dateStr else "متاح الآن",
                    nextEpisodeDate = dateStr.takeIf { it.isNotBlank() && it != "null" },
                    atmosphereTag = if (genreIds.contains(53) || genreIds.contains(9648)) "غموض وتشويق" else "سينمائي فاخر",
                    endingStyle = "حبكة متكاملة",
                    pacing = "متوازن"
                )
            )
        }
        return list
    }

    suspend fun fetchPopularShows(): List<MediaItem> = runCatching {
        val raw = getJsonString("https://api.tvmaze.com/shows?page=0")
        val arr = JSONArray(raw)
        val list = mutableListOf<MediaItem>()
        for (i in 0 until minOf(arr.length(), 40)) {
            parseTvMazeShow(arr.getJSONObject(i))?.let { list.add(it) }
        }
        list.sortedByDescending { it.rating }
    }.getOrDefault(emptyList())

    suspend fun searchTvMaze(query: String): List<MediaItem> = runCatching {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        val raw = getJsonString("https://api.tvmaze.com/search/shows?q=$encoded")
        val arr = JSONArray(raw)
        val list = mutableListOf<MediaItem>()
        for (i in 0 until minOf(arr.length(), 20)) {
            val obj = arr.getJSONObject(i).optJSONObject("show") ?: continue
            parseTvMazeShow(obj)?.let { list.add(it) }
        }
        list
    }.getOrDefault(emptyList())

    suspend fun fetchTvMazeEpisodes(showId: Int): List<Episode> = runCatching {
        val raw = getJsonString("https://api.tvmaze.com/shows/$showId/episodes")
        val arr = JSONArray(raw)
        val list = mutableListOf<Episode>()
        for (i in 0 until minOf(arr.length(), 100)) {
            val ep = arr.getJSONObject(i)
            val img = ep.optJSONObject("image")?.optString("medium")?.takeIf { it.isNotBlank() }
            val rating = ep.optJSONObject("rating")?.optDouble("average", 0.0) ?: 0.0
            list.add(
                Episode(
                    id = "tvmaze_ep_${ep.optInt("id")}",
                    mediaId = "tvmaze_$showId",
                    season = ep.optInt("season", 1),
                    number = ep.optInt("number", i + 1),
                    title = ep.optString("name", "Episode ${i + 1}"),
                    summary = stripHtml(ep.optString("summary", "")),
                    durationMinutes = ep.optInt("runtime", 42).takeIf { it > 0 } ?: 42,
                    airDate = ep.optString("airdate").takeIf { it.isNotBlank() },
                    thumbnailUrl = img,
                    rating = if (rating.isNaN()) 0.0 else rating
                )
            )
        }
        list
    }.getOrDefault(emptyList())

    suspend fun fetchTvMazeCast(showId: Int): List<String> =
        fetchTvMazeCastDetailed(showId).map { it.name }

    suspend fun fetchTvMazeCastDetailed(showId: Int): List<PersonCredit> = runCatching {
        val raw = getJsonString("https://api.tvmaze.com/shows/$showId/cast")
        val arr = JSONArray(raw)
        val list = mutableListOf<PersonCredit>()
        for (i in 0 until minOf(arr.length(), 12)) {
            val row = arr.getJSONObject(i)
            val person = row.optJSONObject("person") ?: continue
            val name = person.optString("name")
            if (name.isBlank()) continue
            val role = row.optJSONObject("character")?.optString("name").orEmpty().ifBlank { "Cast" }
            val img = person.optJSONObject("image")?.optString("medium")?.takeIf { it.startsWith("http") }
            list.add(
                PersonCredit(
                    id = person.optInt("id", -1),
                    name = name,
                    roleLabel = role,
                    profileUrl = img
                )
            )
        }
        list
    }.getOrDefault(emptyList())

    suspend fun fetchScheduleCalendar(): List<CalendarItem> = runCatching {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val raw = getJsonString("https://api.tvmaze.com/schedule?country=US&date=$today")
        val arr = JSONArray(raw)
        val blockedTypes = setOf("news", "talk show", "variety", "sports", "reality", "game show", "panel show", "award show")
        val blockedTitleKeywords = listOf(
            "world news", "morning", "way too early", "tonight show", "late night",
            "live with", "today", "abc news", "cbs news", "nbc news", "fox news",
            "cnn", "msnbc", "sports", "football", "basketball", "baseball", "hockey", "news"
        )
        val list = mutableListOf<CalendarItem>()
        for (i in 0 until arr.length()) {
            if (list.size >= 16) break
            val entry = arr.getJSONObject(i)
            val show = entry.optJSONObject("show") ?: continue
            val showType = show.optString("type", "").lowercase(Locale.US)
            if (showType in blockedTypes) continue
            val name = show.optString("name", "").trim()
            if (name.isBlank()) continue
            val nameLower = name.lowercase(Locale.US)
            if (blockedTitleKeywords.any { nameLower.contains(it) }) continue
            val genresArr = show.optJSONArray("genres")
            val genres = buildList {
                if (genresArr != null) {
                    for (g in 0 until genresArr.length()) {
                        add(genresArr.optString(g).lowercase(Locale.US))
                    }
                }
            }
            if (genres.any { it in blockedTypes }) continue
            val rating = show.optJSONObject("rating")?.optDouble("average", 0.0) ?: 0.0
            if (rating > 0.0 && rating < 6.0) continue
            val poster = show.optJSONObject("image")?.optString("medium")
                ?.takeIf { it.isNotBlank() && it != "null" }
                ?: show.optJSONObject("image")?.optString("original")
                    ?.takeIf { it.isNotBlank() && it != "null" }
                ?: continue
            val showId = show.optInt("id")
            val season = entry.optInt("season", 1)
            val number = entry.optInt("number", 1)
            val epTitle = entry.optString("name", "").takeIf { it.isNotBlank() && !it.startsWith("Episode ", true) }.orEmpty()
            val epLabel = if (epTitle.isNotBlank()) "S${season}E${number} • $epTitle" else "الموسم $season • الحلقة $number"
            list.add(
                CalendarItem(
                    id = "cal_${entry.optInt("id")}",
                    mediaId = "tvmaze_$showId",
                    title = name,
                    episodeLabel = epLabel,
                    airDate = entry.optString("airdate", today),
                    airTime = entry.optString("airtime", "20:00").ifBlank { "20:00" },
                    mediaType = if ("anime" in genres) MediaType.ANIME else MediaType.SERIES,
                    posterUrl = poster
                )
            )
        }
        list
    }.getOrDefault(emptyList())

    suspend fun fetchTopAnime(): List<MediaItem> = coroutineScope {
        val aniDef = async { fetchAniListQuery(sort = "[SCORE_DESC, POPULARITY_DESC]", formatIn = "[TV, OVA, ONA]", limit = 20) }
        val kitsuDef = async { fetchKitsuAnimeFeed("https://kitsu.io/api/edge/trending/anime?limit=18") }
        val merged = (aniDef.await() + kitsuDef.await())
            .filter { !it.posterUrl.isNullOrBlank() }
            .distinctBy { it.title.lowercase(Locale.ROOT).trim() }
        if (merged.isNotEmpty()) return@coroutineScope merged
        runCatching {
            val raw = getJsonString("https://api.jikan.moe/v4/top/anime?limit=20")
            parseJikanList(raw)
        }.getOrDefault(emptyList())
    }

    suspend fun fetchTopAnimeMovies(): List<MediaItem> = coroutineScope {
        val aniDef = async { fetchAniListQuery(sort = "[SCORE_DESC, POPULARITY_DESC]", formatIn = "[MOVIE]", limit = 18) }
        val kitsuDef = async { fetchKitsuAnimeFeed("https://kitsu.io/api/edge/anime?filter%5Bsubtype%5D=movie&sort=-userCount&page%5Blimit%5D=16") }
        val merged = (aniDef.await() + kitsuDef.await())
            .filter { !it.posterUrl.isNullOrBlank() }
            .distinctBy { it.title.lowercase(Locale.ROOT).trim() }
        if (merged.isNotEmpty()) return@coroutineScope merged
        runCatching {
            val raw = getJsonString("https://api.jikan.moe/v4/top/anime?type=movie&limit=18")
            parseJikanList(raw)
        }.getOrDefault(emptyList())
    }

    suspend fun fetchSeasonalAnime(): List<MediaItem> = coroutineScope {
        val aniDef = async { fetchAniListQuery(sort = "[TRENDING_DESC, POPULARITY_DESC]", formatIn = "[TV, ONA]", status = "RELEASING", limit = 16) }
        val kitsuDef = async { fetchKitsuAnimeFeed("https://kitsu.io/api/edge/anime?filter%5Bstatus%5D=current&sort=-userCount&page%5Blimit%5D=16") }
        val merged = (aniDef.await() + kitsuDef.await())
            .filter { !it.posterUrl.isNullOrBlank() }
            .distinctBy { it.title.lowercase(Locale.ROOT).trim() }
        if (merged.isNotEmpty()) return@coroutineScope merged
        runCatching {
            val raw = getJsonString("https://api.jikan.moe/v4/seasons/now?limit=15")
            parseJikanList(raw)
        }.getOrDefault(emptyList())
    }

    suspend fun searchAnime(query: String): List<MediaItem> = coroutineScope {
        val clean = query.trim()
        if (clean.isBlank()) return@coroutineScope emptyList()
        val encoded = URLEncoder.encode(clean, "UTF-8")
        val aniDef = async { fetchAniListSearch(clean, limit = 16) }
        val kitsuDef = async { fetchKitsuAnimeFeed("https://kitsu.io/api/edge/anime?filter%5Btext%5D=$encoded&page%5Blimit%5D=14") }
        val merged = (aniDef.await() + kitsuDef.await())
            .filter { !it.posterUrl.isNullOrBlank() }
            .distinctBy { it.title.lowercase(Locale.ROOT).trim() }
        if (merged.isNotEmpty()) return@coroutineScope merged
        runCatching {
            val raw = getJsonString("https://api.jikan.moe/v4/anime?q=$encoded&limit=15")
            parseJikanList(raw)
        }.getOrDefault(emptyList())
    }

    suspend fun fetchAnimeByProducer(producerId: Int): List<MediaItem> = runCatching {
        val raw = getJsonString("https://api.jikan.moe/v4/anime?producers=$producerId&order_by=favorites&sort=desc&limit=18")
        parseJikanList(raw)
    }.getOrDefault(emptyList())

    private suspend fun fetchAniListQuery(
        sort: String,
        formatIn: String,
        status: String? = null,
        limit: Int = 18
    ): List<MediaItem> = runCatching {
        val statusClause = if (status != null) ", status: $status" else ""
        val gql = """
            query (${'$'}perPage: Int) {
              Page(page: 1, perPage: ${'$'}perPage) {
                media(type: ANIME, sort: $sort, format_in: $formatIn$statusClause) {
                  id
                  idMal
                  title { english romaji native }
                  description(asHtml: false)
                  averageScore
                  seasonYear
                  episodes
                  duration
                  format
                  genres
                  status
                  coverImage { extraLarge large }
                  bannerImage
                  trailer { id site }
                  studios(isMain: true) { nodes { name } }
                }
              }
            }
        """.trimIndent()
        val payload = JSONObject()
            .put("query", gql)
            .put("variables", JSONObject().put("perPage", limit))
        val raw = postJsonString("https://graphql.anilist.co", payload.toString())
        val nodes = JSONObject(raw).optJSONObject("data")?.optJSONObject("Page")?.optJSONArray("media")
            ?: return@runCatching emptyList()
        parseAniListMediaNodes(nodes, defaultStudio = "AniList")
    }.getOrDefault(emptyList())

    private suspend fun fetchAniListSearch(query: String, limit: Int = 16): List<MediaItem> = runCatching {
        val gql = """
            query (${'$'}search: String, ${'$'}perPage: Int) {
              Page(page: 1, perPage: ${'$'}perPage) {
                media(type: ANIME, search: ${'$'}search, sort: [POPULARITY_DESC]) {
                  id
                  idMal
                  title { english romaji native }
                  description(asHtml: false)
                  averageScore
                  seasonYear
                  episodes
                  duration
                  format
                  genres
                  status
                  coverImage { extraLarge large }
                  bannerImage
                  trailer { id site }
                  studios(isMain: true) { nodes { name } }
                }
              }
            }
        """.trimIndent()
        val payload = JSONObject()
            .put("query", gql)
            .put("variables", JSONObject().put("search", query).put("perPage", limit))
        val raw = postJsonString("https://graphql.anilist.co", payload.toString())
        val nodes = JSONObject(raw).optJSONObject("data")?.optJSONObject("Page")?.optJSONArray("media")
            ?: return@runCatching emptyList()
        parseAniListMediaNodes(nodes, defaultStudio = "AniList")
    }.getOrDefault(emptyList())

    suspend fun fetchKitsuAnimeFeed(url: String): List<MediaItem> = runCatching {
        val req = Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.api+json")
            .header("User-Agent", "CINAR-Android/2.0")
            .build()
        val raw = withContext(Dispatchers.IO) {
            httpClient.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return@use ""
                res.body?.string().orEmpty()
            }
        }
        if (raw.isBlank()) return@runCatching emptyList()
        parseKitsuAnimeList(raw)
    }.getOrDefault(emptyList())

    fun parseKitsuAnimeList(raw: String): List<MediaItem> {
        val data = runCatching { JSONObject(raw).optJSONArray("data") }.getOrNull() ?: return emptyList()
        val list = mutableListOf<MediaItem>()
        for (i in 0 until data.length()) {
            val row = data.optJSONObject(i) ?: continue
            val kitsuId = row.optString("id").trim().takeIf { it.isNotBlank() } ?: continue
            val attrs = row.optJSONObject("attributes") ?: continue
            val titles = attrs.optJSONObject("titles")
            val title = titles?.optString("en")?.takeIf { it.isNotBlank() && it != "null" }
                ?: attrs.optString("canonicalTitle").takeIf { it.isNotBlank() && it != "null" }
                ?: titles?.optString("en_jp")?.takeIf { it.isNotBlank() && it != "null" }
                ?: continue
            val origTitle = titles?.optString("ja_jp")?.takeIf { it.isNotBlank() && it != "null" }
                ?: attrs.optString("canonicalTitle").ifBlank { title }

            val posterObj = attrs.optJSONObject("posterImage")
            val poster = posterObj?.optString("large")?.takeIf { it.startsWith("http") }
                ?: posterObj?.optString("medium")?.takeIf { it.startsWith("http") }
                ?: posterObj?.optString("original")?.takeIf { it.startsWith("http") }
                ?: continue
            val coverObj = attrs.optJSONObject("coverImage")
            val backdrop = coverObj?.optString("large")?.takeIf { it.startsWith("http") }
                ?: coverObj?.optString("original")?.takeIf { it.startsWith("http") }

            val scoreRaw = attrs.optString("averageRating").toDoubleOrNull() ?: 78.0
            val rating = (scoreRaw / 10.0).coerceIn(1.0, 9.9)
            val year = attrs.optString("startDate").take(4).toIntOrNull() ?: 2024
            val subtype = attrs.optString("subtype", "TV")
            val isMovie = subtype.equals("movie", ignoreCase = true)
            val epLen = attrs.optInt("episodeLength", if (isMovie) 105 else 24).takeIf { it > 0 } ?: 24
            val ytId = attrs.optString("youtubeVideoId").takeIf { it.isNotBlank() && it != "null" }
            val synopsis = stripHtml(attrs.optString("synopsis", "")).ifBlank {
                if (isMovie) "فيلم أنمي فاخر عبر Kitsu." else "مسلسل أنمي مميز عبر Kitsu."
            }
            list.add(
                MediaItem(
                    id = "kitsu_$kitsuId",
                    title = title,
                    originalTitle = origTitle,
                    synopsis = synopsis,
                    type = MediaType.ANIME,
                    posterUrl = poster,
                    backdropUrl = backdrop,
                    rating = rating,
                    year = year,
                    runtimeMinutes = epLen,
                    seasonsCount = if (isMovie) 0 else 1,
                    ageRating = attrs.optString("ageRating", "PG-13").ifBlank { "PG-13" },
                    genres = listOf("أنمي", if (isMovie) "فيلم أنمي" else "مغامرة"),
                    country = "Japan",
                    language = "Japanese",
                    status = attrs.optString("status", if (isMovie) "فيلم أنمي" else "Airing"),
                    atmosphereTag = if (isMovie) "فيلم أنمي" else "مسلسل أنمي",
                    endingStyle = "ذروة درامية",
                    pacing = "حيوي",
                    trailerUrl = ytId?.let { "https://www.youtube.com/watch?v=$it" }
                )
            )
        }
        return list
    }

    /**
     * Ultra-fast AniList GraphQL query for specific anime studios (e.g. "Studio Ghibli", "MAPPA").
     * Avoids Jikan's 3-req/sec 429 rate-limit and delivers HD posters, banners, and trailers.
     */
    suspend fun fetchAniListByStudio(studioSearch: String, limit: Int = 18): List<MediaItem> = runCatching {
        val gql = """
            query (${'$'}search: String, ${'$'}perPage: Int) {
              Studio(search: ${'$'}search) {
                name
                media(sort: POPULARITY_DESC, isMain: true, perPage: ${'$'}perPage) {
                  nodes {
                    id
                    idMal
                    title { english romaji native }
                    description(asHtml: false)
                    averageScore
                    seasonYear
                    episodes
                    duration
                    format
                    genres
                    status
                    coverImage { extraLarge large }
                    bannerImage
                    trailer { id site }
                  }
                }
              }
            }
        """.trimIndent()
        val payload = JSONObject()
            .put("query", gql)
            .put("variables", JSONObject().put("search", studioSearch).put("perPage", limit))
        val raw = postJsonString("https://graphql.anilist.co", payload.toString())
        val studioObj = JSONObject(raw).optJSONObject("data")?.optJSONObject("Studio") ?: return@runCatching emptyList()
        val studioName = studioObj.optString("name", studioSearch)
        val nodes = studioObj.optJSONObject("media")?.optJSONArray("nodes") ?: return@runCatching emptyList()
        parseAniListMediaNodes(nodes, defaultStudio = studioName)
    }.getOrDefault(emptyList())

    /**
     * Ultra-fast AniList GraphQL feed for Crunchyroll / Global Simulcast hits.
     */
    suspend fun fetchAniListPopularSimulcast(limit: Int = 18): List<MediaItem> = runCatching {
        val gql = """
            query (${'$'}perPage: Int) {
              Page(page: 1, perPage: ${'$'}perPage) {
                media(type: ANIME, sort: [TRENDING_DESC, POPULARITY_DESC], format_in: [TV, MOVIE]) {
                  id
                  idMal
                  title { english romaji native }
                  description(asHtml: false)
                  averageScore
                  seasonYear
                  episodes
                  duration
                  format
                  genres
                  status
                  coverImage { extraLarge large }
                  bannerImage
                  trailer { id site }
                  studios(isMain: true) { nodes { name } }
                }
              }
            }
        """.trimIndent()
        val payload = JSONObject()
            .put("query", gql)
            .put("variables", JSONObject().put("perPage", limit))
        val raw = postJsonString("https://graphql.anilist.co", payload.toString())
        val nodes = JSONObject(raw).optJSONObject("data")?.optJSONObject("Page")?.optJSONArray("media") ?: return@runCatching emptyList()
        parseAniListMediaNodes(nodes, defaultStudio = "Crunchyroll")
    }.getOrDefault(emptyList())

    private fun parseAniListMediaNodes(nodes: JSONArray, defaultStudio: String): List<MediaItem> {
        val list = mutableListOf<MediaItem>()
        for (i in 0 until nodes.length()) {
            val obj = nodes.optJSONObject(i) ?: continue
            val anilistId = obj.optInt("id", -1)
            val malId = obj.optInt("idMal", -1).takeIf { it > 0 }
            if (anilistId <= 0) continue
            val titleObj = obj.optJSONObject("title")
            val titleEn = titleObj?.optString("english")?.takeIf { it.isNotBlank() && it != "null" }
            val titleRomaji = titleObj?.optString("romaji")?.takeIf { it.isNotBlank() && it != "null" }
            val titleNative = titleObj?.optString("native")?.takeIf { it.isNotBlank() && it != "null" }
            val title = titleEn ?: titleRomaji ?: continue

            val coverObj = obj.optJSONObject("coverImage")
            val poster = coverObj?.optString("extraLarge")?.takeIf { it.isNotBlank() && it != "null" }
                ?: coverObj?.optString("large")?.takeIf { it.isNotBlank() && it != "null" }
                ?: continue
            val banner = obj.optString("bannerImage").takeIf { it.isNotBlank() && it != "null" }

            val avgScore = obj.optInt("averageScore", 0)
            val rating = if (avgScore > 0) (avgScore / 10.0).coerceIn(1.0, 9.9) else 8.0
            val format = obj.optString("format", "TV")
            val isMovie = format.equals("MOVIE", ignoreCase = true)
            val year = obj.optInt("seasonYear", 0).takeIf { it > 1950 } ?: 2023
            val duration = obj.optInt("duration", if (isMovie) 110 else 24).coerceAtLeast(12)
            val episodes = obj.optInt("episodes", if (isMovie) 1 else 12).coerceAtLeast(1)

            val genres = mutableListOf<String>()
            obj.optJSONArray("genres")?.let { gArr ->
                for (j in 0 until gArr.length()) {
                    gArr.optString(j).takeIf { it.isNotBlank() }?.let { genres.add(it) }
                }
            }
            if (genres.none { it.contains("anime", true) }) genres.add(0, "Anime")

            val studioName = obj.optJSONObject("studios")?.optJSONArray("nodes")?.optJSONObject(0)?.optString("name")
                ?.takeIf { it.isNotBlank() } ?: defaultStudio
            val trailerObj = obj.optJSONObject("trailer")
            val trailerUrl = if (trailerObj != null && trailerObj.optString("site").equals("youtube", ignoreCase = true)) {
                trailerObj.optString("id").takeIf { it.isNotBlank() && it != "null" }?.let { "https://www.youtube.com/watch?v=$it" }
            } else null

            val cleanDesc = stripHtml(obj.optString("description", "").replace("\\n", "\n"))
                .ifBlank { if (isMovie) "فيلم أنمي فاخر من إنتاج $studioName." else "مسلسل أنمي مميز من $studioName." }

            list.add(
                MediaItem(
                    id = if (malId != null) "jikan_$malId" else "anilist_$anilistId",
                    title = title,
                    originalTitle = titleNative ?: titleRomaji ?: title,
                    synopsis = cleanDesc,
                    type = MediaType.ANIME,
                    posterUrl = poster,
                    backdropUrl = banner,
                    rating = rating,
                    year = year,
                    runtimeMinutes = duration,
                    seasonsCount = if (isMovie) 0 else 1,
                    ageRating = "PG-13",
                    genres = genres,
                    country = "Japan",
                    language = "Japanese",
                    director = studioName,
                    malId = malId,
                    status = obj.optString("status", if (isMovie) "فيلم أنمي" else "Released"),
                    atmosphereTag = if (isMovie) "فيلم أنمي" else "$episodes حلقة",
                    endingStyle = "ذروة درامية",
                    pacing = "حيوي",
                    trailerUrl = trailerUrl
                )
            )
        }
        return list
    }

    suspend fun fetchAnimeEpisodes(malId: Int): List<Episode> = runCatching {
        val videoThumbs = runCatching {
            val vRaw = getJsonString("https://api.jikan.moe/v4/anime/$malId/videos/episodes")
            val vArr = JSONObject(vRaw).optJSONArray("data") ?: return@runCatching emptyMap()
            buildMap<Int, String> {
                for (i in 0 until vArr.length()) {
                    val v = vArr.getJSONObject(i)
                    val epNum = v.optInt("mal_id", -1)
                    val jpgObj = v.optJSONObject("images")?.optJSONObject("jpg")
                    val thumb = jpgObj?.optString("large_image_url")?.takeIf { it.isNotBlank() && it != "null" }
                        ?: jpgObj?.optString("image_url")?.takeIf { it.isNotBlank() && it != "null" }
                    if (epNum > 0 && thumb != null) put(epNum, thumb)
                }
            }
        }.getOrDefault(emptyMap())

        val list = mutableListOf<Episode>()
        var page = 1
        var hasNext = true
        val maxPages = 12 // Supports up to ~1200 episodes (One Piece, Naruto, Bleach, etc.)
        while (hasNext && page <= maxPages) {
            val raw = runCatching {
                getJsonString("https://api.jikan.moe/v4/anime/$malId/episodes?page=$page")
            }.getOrNull() ?: break
            val root = JSONObject(raw)
            val arr = root.optJSONArray("data") ?: break
            if (arr.length() == 0) break
            for (i in 0 until arr.length()) {
                val ep = arr.getJSONObject(i)
                val epNum = ep.optInt("mal_id", list.size + 1)
                val titleRaw = ep.optString("title").takeIf { it.isNotBlank() && it != "null" }
                    ?: ep.optString("title_romanji").takeIf { it.isNotBlank() && it != "null" }
                    ?: "Episode $epNum"
                list.add(
                    Episode(
                        id = "mal_ep_${malId}_$epNum",
                        mediaId = "jikan_$malId",
                        season = 1,
                        number = epNum,
                        title = titleRaw,
                        durationMinutes = 24,
                        airDate = ep.optString("aired").take(10).takeIf { it.isNotBlank() && it != "null" },
                        thumbnailUrl = videoThumbs[epNum],
                        rating = ep.optDouble("score", 0.0).takeIf { !it.isNaN() } ?: 0.0,
                        isFiller = ep.optBoolean("filler", false)
                    )
                )
            }
            hasNext = root.optJSONObject("pagination")?.optBoolean("has_next_page", false) == true
            if (hasNext) {
                page += 1
                kotlinx.coroutines.delay(220L) // Respect Jikan rate limits cleanly
            }
        }
        list.distinctBy { it.number }.sortedBy { it.number }
    }.getOrDefault(emptyList())

    suspend fun fetchAnimeTrailerUrl(malId: Int): String? = runCatching {
        val raw = getJsonString("https://api.jikan.moe/v4/anime/$malId")
        val trailerObj = JSONObject(raw).optJSONObject("data")?.optJSONObject("trailer") ?: return@runCatching null
        val ytId = trailerObj.optString("youtube_id").takeIf { it.isNotBlank() && it != "null" }
        if (ytId != null) return@runCatching "https://www.youtube.com/watch?v=$ytId"
        trailerObj.optString("url").takeIf { it.isNotBlank() && it != "null" }
    }.getOrNull()

    // =========================================================================
    // FULL STREMIO / NUVIO ADDON PROTOCOL v3 ENGINE
    // Crash-proof URL parsing • Stremio AuthKey/Login sync • Nuvio/JSON bulk import
    // manifest • catalog • meta • stream • subtitles
    // =========================================================================

    private data class SplitAddonUrl(
        val origin: String,
        val path: String,
        val query: String
    )

    private fun stripBom(raw: String): String =
        raw.trimStart('\uFEFF', '\u200B', '\u200E', '\u200F').trim()

    private fun splitAddonUrlSafe(rawInput: String): SplitAddonUrl {
        val cleaned = stripBom(rawInput)
            .trim('"', '\'', '`', ' ', '\t', '\r', '\n', ',', ';')
            .replaceFirst(Regex("^stremio://+", RegexOption.IGNORE_CASE), "https://")
            .substringBefore('#')
            .trim()
        val match = Regex("^(https?)://([^/?#]+)(/[^?#]*)?(?:\\?([^#]*))?$", RegexOption.IGNORE_CASE)
            .matchEntire(cleaned)
            ?: throw IllegalArgumentException("الرابط يجب أن يبدأ بـ https:// أو stremio://")
        val scheme = match.groupValues[1].lowercase(Locale.ROOT)
        val authority = match.groupValues[2].trim()
        if (authority.isBlank() || authority.contains(' ')) {
            throw IllegalArgumentException("عنوان الإضافة غير صالح")
        }
        val rawPath = match.groupValues[3].trimEnd('/')
        val query = match.groupValues[4].trim()
        return SplitAddonUrl(
            origin = "$scheme://$authority",
            path = rawPath,
            query = query
        )
    }

    fun normalizeManifestUrl(rawInput: String): String {
        val parts = splitAddonUrlSafe(rawInput)
        val pathWithoutConfigure = parts.path
            .replace(Regex("/configure$", RegexOption.IGNORE_CASE), "")
            .trimEnd('/')
        val finalPath = when {
            pathWithoutConfigure.endsWith("/manifest.json", ignoreCase = true) -> pathWithoutConfigure
            pathWithoutConfigure.endsWith(".json", ignoreCase = true) -> pathWithoutConfigure
            else -> "$pathWithoutConfigure/manifest.json"
        }
        val queryPart = if (parts.query.isNotBlank()) "?${parts.query}" else ""
        return "${parts.origin}$finalPath$queryPart"
    }

    private fun buildAddonEndpointUrl(manifestUrl: String, endpointPath: String): String {
        val parts = splitAddonUrlSafe(normalizeManifestUrl(manifestUrl))
        val basePath = parts.path
            .replace(Regex("/manifest\\.json$", RegexOption.IGNORE_CASE), "")
            .replace(Regex("/configure$", RegexOption.IGNORE_CASE), "")
            .trimEnd('/')
        val queryPart = if (parts.query.isNotBlank()) "?${parts.query}" else ""
        return "${parts.origin}$basePath/${endpointPath.trimStart('/')}$queryPart"
    }

    private fun resolveRelativeAssetUrl(baseManifestUrl: String, rawAsset: String): String? {
        val trimmed = rawAsset.trim()
        if (trimmed.isBlank() || trimmed.equals("null", ignoreCase = true)) return null
        if (trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true)) return trimmed
        if (trimmed.startsWith("//")) return "https:$trimmed"
        return runCatching {
            val parts = splitAddonUrlSafe(baseManifestUrl)
            if (trimmed.startsWith("/")) "${parts.origin}$trimmed"
            else "${parts.origin}${parts.path.substringBeforeLast('/', "")}/$trimmed"
        }.getOrNull()
    }

    private fun parseManifestJsonToResult(
        manifestUrl: String,
        json: JSONObject,
        latencyMs: Int
    ): AddonInspectionResult {
        val normalizedUrl = normalizeManifestUrl(manifestUrl)
        val warnings = mutableListOf<String>()
        var securityScore = 100
        if (!normalizedUrl.startsWith("https://", ignoreCase = true)) {
            warnings.add("الرابط يستخدم HTTP غير مشفر — يُفضّل HTTPS لحماية خصوصيتك")
            securityScore -= 25
        }

        val fallbackId = runCatching {
            val parts = splitAddonUrlSafe(normalizedUrl)
            "${parts.origin.substringAfter("://")}_${parts.path.hashCode().toUInt()}"
        }.getOrDefault("addon_${normalizedUrl.hashCode().toUInt()}")

        val nameRaw = json.optString("name").trim()
        val id = json.optString("id").trim().ifBlank { nameRaw.ifBlank { fallbackId } }
        val name = nameRaw.ifBlank { id }
        val version = json.optString("version", "1.0.0").trim().ifBlank { "1.0.0" }
        val description = json.optString("description", "").trim()
        val logoUrl = resolveRelativeAssetUrl(normalizedUrl, json.optString("logo"))
            ?: resolveRelativeAssetUrl(normalizedUrl, json.optString("icon"))
        val bgUrl = resolveRelativeAssetUrl(normalizedUrl, json.optString("background"))

        val types = linkedSetOf<String>()
        json.optJSONArray("types")?.let { arr ->
            for (i in 0 until arr.length()) {
                arr.optString(i).trim().takeIf { it.isNotBlank() }?.let { types.add(it) }
            }
        }

        val resources = linkedSetOf<String>()
        val prefixSet = linkedSetOf<String>()
        json.optJSONArray("idPrefixes")?.let { arr ->
            for (i in 0 until arr.length()) {
                arr.optString(i).trim().takeIf { it.isNotBlank() }?.let { prefixSet.add(it) }
            }
        }
        json.optJSONArray("resources")?.let { arr ->
            for (i in 0 until arr.length()) {
                val item = arr.opt(i)
                when (item) {
                    is String -> item.trim().takeIf { it.isNotBlank() }?.let { resources.add(it) }
                    is JSONObject -> {
                        val rName = item.optString("name", "").trim()
                        if (rName.isNotBlank()) resources.add(rName)
                        item.optJSONArray("types")?.let { tArr ->
                            for (j in 0 until tArr.length()) {
                                tArr.optString(j).trim().takeIf { it.isNotBlank() }?.let { types.add(it) }
                            }
                        }
                        item.optJSONArray("idPrefixes")?.let { pArr ->
                            for (j in 0 until pArr.length()) {
                                pArr.optString(j).trim().takeIf { it.isNotBlank() }?.let { prefixSet.add(it) }
                            }
                        }
                    }
                }
            }
        }

        val rawCatalogsArr = json.optJSONArray("catalogs") ?: JSONArray()
        val cleanCatalogsArr = JSONArray()
        for (i in 0 until rawCatalogsArr.length()) {
            val c = rawCatalogsArr.optJSONObject(i) ?: continue
            val cType = c.optString("type").trim().ifBlank { "movie" }
            val cId = c.optString("id").trim().ifBlank { "catalog_$i" }
            val cName = c.optString("name").trim().ifBlank { cId }
            types.add(cType)
            cleanCatalogsArr.put(
                JSONObject()
                    .put("type", cType)
                    .put("id", cId)
                    .put("name", cName)
            )
        }
        if (cleanCatalogsArr.length() > 0 && !resources.contains("catalog")) {
            resources.add("catalog")
        }

        if (resources.contains("stream") && !normalizedUrl.startsWith("https://", ignoreCase = true)) {
            warnings.add("مصادر البث تمر عبر اتصال غير مشفّر")
            securityScore -= 15
        }
        val contact = json.optString("contactEmail", "").trim()
        val devNote = contact.ifBlank { "مزوّد إضافة متوافق مع Stremio v3 / Nuvio" }

        return AddonInspectionResult(
            url = normalizedUrl,
            id = id,
            name = name,
            version = version,
            description = description,
            types = if (types.isEmpty()) listOf("movie", "series") else types.toList(),
            resources = if (resources.isEmpty()) listOf("catalog", "stream") else resources.toList(),
            securityScore = securityScore.coerceIn(20, 100),
            securityWarnings = warnings,
            latencyMs = latencyMs.coerceAtLeast(1),
            developerNote = devNote,
            logoUrl = logoUrl,
            backgroundUrl = bgUrl,
            idPrefixes = prefixSet.toList(),
            catalogsCount = cleanCatalogsArr.length(),
            catalogsJson = cleanCatalogsArr.toString()
        )
    }

    fun parseAddonCatalogs(catalogsJson: String): List<AddonCatalogRef> = runCatching {
        val arr = JSONArray(stripBom(catalogsJson).ifBlank { "[]" })
        buildList {
            for (i in 0 until arr.length()) {
                val c = arr.optJSONObject(i) ?: continue
                val type = c.optString("type").trim().ifBlank { "movie" }
                val id = c.optString("id").trim().ifBlank { continue }
                val name = c.optString("name").trim().ifBlank { id }
                add(AddonCatalogRef(type = type, id = id, name = name))
            }
        }
    }.getOrDefault(emptyList())

    suspend fun inspectAddonManifest(manifestUrlInput: String): Result<AddonInspectionResult> = withContext(Dispatchers.IO) {
        runCatching {
            val normalizedUrl = normalizeManifestUrl(manifestUrlInput)
            val start = System.currentTimeMillis()
            val raw = stripBom(getJsonString(normalizedUrl))
            val latency = (System.currentTimeMillis() - start).toInt().coerceAtLeast(1)
            val json = JSONObject(raw)
            parseManifestJsonToResult(normalizedUrl, json, latency)
        }
    }

    /** Logs in to Stremio API strictly in-memory to retrieve an authKey (password is never stored). */
    suspend fun loginStremio(email: String, password: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanEmail = email.trim()
            if (cleanEmail.isBlank() || password.isBlank()) {
                throw IllegalArgumentException("أدخل البريد الإلكتروني وكلمة المرور")
            }
            val payload = JSONObject()
                .put("type", "Login")
                .put("email", cleanEmail)
                .put("password", password)
                .put("facebook", false)
                .toString()
            val raw = stripBom(postJsonString("https://api.strem.io/api/login", payload))
            val root = JSONObject(raw)
            root.optJSONObject("error")?.let { err ->
                throw IllegalArgumentException(err.optString("message", "بيانات الدخول غير صحيحة"))
            }
            val authKey = root.optJSONObject("result")?.optString("authKey").orEmpty().trim()
            if (authKey.isBlank()) {
                throw IllegalArgumentException("تعذر الحصول على رمز المزامنة من Stremio")
            }
            authKey
        }
    }

    /** Fetches the user's entire Stremio addon collection + catalogs using an authKey. */
    suspend fun fetchStremioAddonCollection(authKey: String): Result<List<AddonInspectionResult>> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanKey = stripBom(authKey).trim('"', '\'', ' ')
            if (cleanKey.length < 8) {
                throw IllegalArgumentException("رمز AuthKey غير صالح")
            }
            val payload = JSONObject()
                .put("type", "AddonCollectionGet")
                .put("authKey", cleanKey)
                .put("update", true)
                .toString()
            val raw = stripBom(postJsonString("https://api.strem.io/api/addonCollectionGet", payload))
            val root = JSONObject(raw)
            root.optJSONObject("error")?.let { err ->
                throw IllegalArgumentException(err.optString("message", "انتهت صلاحية رمز المزامنة أو أنه غير صحيح"))
            }
            val addonsArr = root.optJSONObject("result")?.optJSONArray("addons")
                ?: throw IllegalArgumentException("لم يتم العثور على قائمة إضافات في هذا الحساب")
            val results = mutableListOf<AddonInspectionResult>()
            val seen = mutableSetOf<String>()
            for (i in 0 until addonsArr.length()) {
                val item = addonsArr.optJSONObject(i) ?: continue
                val tUrl = item.optString("transportUrl").ifBlank { item.optString("manifestUrl") }.trim()
                if (tUrl.isBlank()) continue
                val normUrl = runCatching { normalizeManifestUrl(tUrl) }.getOrNull() ?: continue
                if (!seen.add(normUrl)) continue
                val manifest = item.optJSONObject("manifest")
                if (manifest != null) {
                    runCatching { parseManifestJsonToResult(normUrl, manifest, 1) }
                        .onSuccess { results.add(it) }
                } else {
                    runCatching { inspectAddonManifest(normUrl).getOrNull() }.getOrNull()?.let {
                        results.add(it)
                    }
                }
            }
            if (results.isEmpty()) {
                throw IllegalArgumentException("هذا الحساب لا يحتوي على إضافات صالحة")
            }
            results
        }
    }

    /**
     * Parses bulk import input from Nuvio backup JSON, Stremio addonCollection JSON,
     * Base64 sync codes (nuvio:// / stremio-sync:// / cinar:// / raw base64), or multi-line URLs.
     */
    fun parseBulkAddonInput(rawInput: String): ParsedBulkAddonInput {
        val cleaned = stripBom(rawInput)
        if (cleaned.isBlank()) return ParsedBulkAddonInput()

        val inlineManifests = mutableListOf<AddonInspectionResult>()
        val urlsToInspect = linkedSetOf<String>()
        val seenManifestUrls = mutableSetOf<String>()

        fun addAddonObject(obj: JSONObject) {
            val tUrl = obj.optString("transportUrl")
                .ifBlank { obj.optString("manifestUrl") }
                .ifBlank { obj.optString("url") }
                .trim()
            val manifest = obj.optJSONObject("manifest")
                ?: obj.takeIf { it.has("resources") || it.has("catalogs") }
            if (manifest != null && tUrl.isNotBlank()) {
                val norm = runCatching { normalizeManifestUrl(tUrl) }.getOrNull()
                if (norm != null && seenManifestUrls.add(norm)) {
                    runCatching { parseManifestJsonToResult(norm, manifest, 1) }
                        .onSuccess { inlineManifests.add(it) }
                        .onFailure { urlsToInspect.add(norm) }
                    return
                }
            }
            if (tUrl.isNotBlank()) {
                runCatching { normalizeManifestUrl(tUrl) }.getOrNull()?.let { norm ->
                    if (!seenManifestUrls.contains(norm)) urlsToInspect.add(norm)
                }
            }
        }

        fun tryParseJson(candidate: String): Boolean {
            val t = stripBom(candidate)
            if (t.startsWith("{")) {
                val root = runCatching { JSONObject(t) }.getOrNull() ?: return false
                val arrays = listOfNotNull(
                    root.optJSONObject("result")?.optJSONArray("addons"),
                    root.optJSONArray("addons"),
                    root.optJSONArray("installedAddons"),
                    root.optJSONArray("extensions"),
                    root.optJSONArray("plugins"),
                    root.optJSONArray("sources")
                )
                if (arrays.isNotEmpty()) {
                    arrays.forEach { arr ->
                        for (i in 0 until arr.length()) {
                            val elem = arr.opt(i)
                            when (elem) {
                                is JSONObject -> addAddonObject(elem)
                                is String -> runCatching { normalizeManifestUrl(elem) }.getOrNull()?.let { urlsToInspect.add(it) }
                            }
                        }
                    }
                    return inlineManifests.isNotEmpty() || urlsToInspect.isNotEmpty()
                }
                if (root.has("transportUrl") || root.has("manifestUrl") || root.has("manifest") || root.has("resources")) {
                    addAddonObject(root)
                    return inlineManifests.isNotEmpty() || urlsToInspect.isNotEmpty()
                }
            } else if (t.startsWith("[")) {
                val arr = runCatching { JSONArray(t) }.getOrNull() ?: return false
                for (i in 0 until arr.length()) {
                    val elem = arr.opt(i)
                    when (elem) {
                        is JSONObject -> addAddonObject(elem)
                        is String -> runCatching { normalizeManifestUrl(elem) }.getOrNull()?.let { urlsToInspect.add(it) }
                    }
                }
                return inlineManifests.isNotEmpty() || urlsToInspect.isNotEmpty()
            }
            return false
        }

        // 1. Direct JSON check (Stremio / Nuvio backup)
        if (!tryParseJson(cleaned)) {
            // 2. Base64-encoded sync code check (nuvio://..., stremio-sync://..., cinar://..., or raw base64)
            val strippedPrefix = cleaned
                .replaceFirst(Regex("^(nuvio|stremio-sync|cinar)://+", RegexOption.IGNORE_CASE), "")
                .replace(Regex("\\s+"), "")
            val decoded = if (strippedPrefix.length >= 16 && !strippedPrefix.startsWith("http", true) && !strippedPrefix.startsWith("stremio://", true)) {
                runCatching {
                    val flags = if (strippedPrefix.contains('-') || strippedPrefix.contains('_')) {
                        Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
                    } else {
                        Base64.DEFAULT
                    }
                    String(Base64.decode(strippedPrefix, flags), Charsets.UTF_8)
                }.getOrNull()
            } else null
            if (decoded != null) {
                if (!tryParseJson(decoded)) {
                    val urlRegex = Regex("""(?:https?|stremio)://[^\s"'<>]+""", RegexOption.IGNORE_CASE)
                    urlRegex.findAll(decoded).forEach { m ->
                        val rawUrl = m.value.trimEnd('.', ',', ';', ')', ']')
                        runCatching { normalizeManifestUrl(rawUrl) }.getOrNull()?.let { urlsToInspect.add(it) }
                    }
                }
            }
            // 3. Extract any http(s):// or stremio:// URLs from plain text / multi-line list
            val urlRegex = Regex("""(?:https?|stremio)://[^\s"'<>]+""", RegexOption.IGNORE_CASE)
            urlRegex.findAll(cleaned).forEach { m ->
                val rawUrl = m.value.trimEnd('.', ',', ';', ')', ']')
                runCatching { normalizeManifestUrl(rawUrl) }.getOrNull()?.let { norm ->
                    if (!seenManifestUrls.contains(norm)) urlsToInspect.add(norm)
                }
            }
        }

        return ParsedBulkAddonInput(
            inlineManifests = inlineManifests,
            urlsToInspect = urlsToInspect.toList()
        )
    }

    suspend fun fetchAddonStreams(
        manifestUrl: String,
        addonName: String,
        type: String,
        imdbOrMediaId: String
    ): List<StreamSource> = runCatching {
        val encodedId = URLEncoder.encode(imdbOrMediaId.trim(), "UTF-8").replace("%3A", ":")
        val url = buildAddonEndpointUrl(manifestUrl, "stream/$type/$encodedId.json")
        val start = System.currentTimeMillis()
        val raw = stripBom(getJsonString(url))
        val latency = (System.currentTimeMillis() - start).toInt().coerceAtLeast(1)
        val streams = JSONObject(raw).optJSONArray("streams") ?: return@runCatching emptyList()
        val result = mutableListOf<StreamSource>()

        for (i in 0 until minOf(streams.length(), 30)) {
            val s = streams.optJSONObject(i) ?: continue
            val directUrl = s.optString("url").trim().takeIf { it.startsWith("http", true) }
            val externalUrl = s.optString("externalUrl").trim().takeIf { it.startsWith("http", true) }
            val infoHash = s.optString("infoHash").trim().takeIf { it.length >= 20 }
            val ytId = s.optString("ytId").trim().takeIf { it.isNotBlank() }
            val fileIdx = if (s.has("fileIdx") && !s.isNull("fileIdx")) s.optInt("fileIdx") else null

            val effectiveUrl = when {
                directUrl != null -> directUrl
                infoHash != null -> buildMagnetLink(infoHash, s.optJSONArray("sources"), s.optString("title", s.optString("description")))
                externalUrl != null -> externalUrl
                ytId != null -> "https://www.youtube.com/watch?v=$ytId"
                else -> continue
            }

            val rawName = s.optString("name", addonName).trim()
            val rawDesc = s.optString("title").ifBlank { s.optString("description", "") }.trim()
            val combinedText = "$rawName\n$rawDesc".trim()
            val hints = s.optJSONObject("behaviorHints")
            val filename = hints?.optString("filename")?.trim()?.takeIf { it.isNotBlank() }
            val bingeGroup = hints?.optString("bingeGroup")?.trim()?.takeIf { it.isNotBlank() }

            val proxyHeaders = mutableMapOf<String, String>()
            hints?.optJSONObject("proxyHeaders")?.optJSONObject("request")?.let { reqObj ->
                val keys = reqObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    proxyHeaders[k] = reqObj.optString(k)
                }
            }

            val quality = when {
                combinedText.contains("4k", true) || combinedText.contains("2160", true) -> "4K"
                combinedText.contains("1440", true) -> "1440p"
                combinedText.contains("1080", true) -> "1080p"
                combinedText.contains("720", true) -> "720p"
                combinedText.contains("480", true) -> "480p"
                else -> "HD"
            }

            val isTorrentStream = infoHash != null && directUrl == null
            val format = when {
                isTorrentStream -> "P2P"
                externalUrl != null && directUrl == null -> "WEB"
                ytId != null && directUrl == null -> "YT"
                effectiveUrl.contains(".m3u8", ignoreCase = true) -> "HLS"
                effectiveUrl.contains(".mpd", ignoreCase = true) -> "DASH"
                effectiveUrl.contains(".mkv", ignoreCase = true) -> "MKV"
                else -> "MP4"
            }

            val meta = com.example.core.CinarStreamFormatter.parseAndFormat(
                rawName = rawName,
                rawDesc = rawDesc,
                filename = filename,
                addonName = addonName,
                quality = quality,
                format = format,
                isDirect = directUrl != null,
                isTorrent = isTorrentStream,
                ytId = ytId,
                externalUrl = externalUrl
            )
            val isDebrid = meta.isDebridCached

            val displayTitle = (rawName.replace("\n", " • ") + if (rawDesc.isNotBlank()) " — ${rawDesc.lines().firstOrNull().orEmpty()}" else "")
                .take(72)
                .ifBlank { "$addonName #$i" }

            val notes = buildString {
                if (rawDesc.lines().size > 1) append(rawDesc.lines().drop(1).joinToString(" • ").take(110))
                if (isDebrid) {
                    if (isNotEmpty()) append(" • ")
                    append("${meta.debridProvider.ifBlank { "Debrid" }} • مخزّن فوري")
                }
                if (isTorrentStream) {
                    if (isNotEmpty()) append(" • ")
                    append(if (meta.seeders > 0) "تورنت (${meta.seeders} متصل)" else "تورنت P2P")
                }
            }

            val seederBonus = when {
                meta.seeders >= 100 -> 26
                meta.seeders >= 40 -> 18
                meta.seeders >= 10 -> 10
                meta.seeders > 0 -> 4
                else -> 0
            }
            val baseScore = when {
                directUrl != null && isDebrid -> 99
                directUrl != null -> 94
                isTorrentStream -> 64 + seederBonus
                else -> 58
            }

            result.add(
                StreamSource(
                    id = "${addonName}_${i}_${effectiveUrl.hashCode()}",
                    name = displayTitle,
                    addonName = addonName,
                    url = effectiveUrl,
                    quality = quality,
                    format = format,
                    language = if (meta.hasArabicTrack) "AR" else "Multi",
                    stabilityScore = (baseScore - latency / 120).coerceIn(40, 99),
                    latencyMs = latency,
                    isDirect = directUrl != null,
                    notes = notes,
                    isTorrent = isTorrentStream,
                    infoHash = infoHash,
                    fileIdx = fileIdx,
                    externalUrl = externalUrl,
                    ytId = ytId,
                    bingeGroup = bingeGroup,
                    filename = filename,
                    proxyHeaders = proxyHeaders,
                    isDebridCached = isDebrid,
                    arabicTitle = meta.arabicTitle,
                    arabicSubtitle = meta.arabicSubtitle,
                    seeders = meta.seeders,
                    sizeLabel = meta.sizeLabel,
                    sizeBytes = meta.sizeBytes,
                    debridProvider = meta.debridProvider,
                    codecTag = meta.codecTag,
                    hdrTag = meta.hdrTag,
                    audioTag = meta.audioTag,
                    hasArabicTrack = meta.hasArabicTrack
                )
            )
        }
        result
    }.getOrDefault(emptyList())

    suspend fun fetchAddonCatalog(
        manifestUrl: String,
        type: String,
        catalogId: String,
        searchQuery: String? = null
    ): List<MediaItem> = runCatching {
        val safeCatalogId = URLEncoder.encode(catalogId.trim(), "UTF-8")
        val path = if (!searchQuery.isNullOrBlank()) {
            val enc = URLEncoder.encode(searchQuery.trim(), "UTF-8")
            "catalog/$type/$safeCatalogId/search=$enc.json"
        } else {
            "catalog/$type/$safeCatalogId.json"
        }
        val url = buildAddonEndpointUrl(manifestUrl, path)
        val raw = stripBom(getJsonString(url))
        val metas = JSONObject(raw).optJSONArray("metas") ?: return@runCatching emptyList()
        val list = mutableListOf<MediaItem>()
        for (i in 0 until minOf(metas.length(), 24)) {
            val m = metas.optJSONObject(i) ?: continue
            val id = m.optString("id").trim().takeIf { it.isNotBlank() } ?: continue
            val name = m.optString("name").trim().takeIf { it.isNotBlank() } ?: continue
            val poster = resolveRelativeAssetUrl(manifestUrl, m.optString("poster"))
            val bg = resolveRelativeAssetUrl(manifestUrl, m.optString("background"))
            val ratingAny = m.opt("imdbRating")
            val rating = when (ratingAny) {
                is Number -> ratingAny.toDouble()
                is String -> ratingAny.toDoubleOrNull() ?: 7.5
                null -> 7.5
                else -> 7.5
            }.takeIf { !it.isNaN() && it > 0.0 } ?: 7.5
            val year = m.optString("releaseInfo").take(4).toIntOrNull()
                ?: m.optInt("year", 2024).takeIf { it > 1900 }
                ?: 2024
            val genres = mutableListOf<String>()
            m.optJSONArray("genres")?.let { g ->
                for (j in 0 until g.length()) g.optString(j).trim().takeIf { it.isNotBlank() }?.let { genres.add(it) }
            }
            val mType = when (m.optString("type", type).lowercase(Locale.ROOT)) {
                "movie" -> MediaType.MOVIE
                "anime" -> MediaType.ANIME
                else -> MediaType.SERIES
            }
            list.add(
                MediaItem(
                    id = id,
                    title = name,
                    originalTitle = name,
                    synopsis = m.optString("description", "").trim(),
                    type = mType,
                    posterUrl = poster,
                    backdropUrl = bg?.takeIf { it.isNotBlank() && it != poster },
                    rating = rating,
                    year = year,
                    genres = genres.ifEmpty { listOf("كتالوج إضافة") },
                    imdbId = id.takeIf { it.startsWith("tt") }
                )
            )
        }
        list
    }.getOrDefault(emptyList())

    suspend fun fetchAddonSubtitles(
        manifestUrl: String,
        addonName: String,
        type: String,
        imdbOrMediaId: String
    ): List<RemoteSubtitleResult> = runCatching {
        val encodedId = URLEncoder.encode(imdbOrMediaId.trim(), "UTF-8").replace("%3A", ":")
        val url = buildAddonEndpointUrl(manifestUrl, "subtitles/$type/$encodedId.json")
        val raw = stripBom(getJsonString(url))
        val subs = JSONObject(raw).optJSONArray("subtitles") ?: return@runCatching emptyList()
        val list = mutableListOf<RemoteSubtitleResult>()
        for (i in 0 until minOf(subs.length(), 15)) {
            val s = subs.optJSONObject(i) ?: continue
            val subUrl = s.optString("url").trim().takeIf { it.startsWith("http", true) } ?: continue
            val lang = s.optString("lang", "en").trim()
            val id = s.optString("id", "${addonName}_sub_$i").trim()
            list.add(RemoteSubtitleResult(id = id, url = subUrl, lang = lang, addonName = addonName))
        }
        list
    }.getOrDefault(emptyList())

    suspend fun fetchAddonMeta(
        manifestUrl: String,
        type: String,
        imdbOrMediaId: String
    ): JSONObject? = runCatching {
        val encodedId = URLEncoder.encode(imdbOrMediaId.trim(), "UTF-8").replace("%3A", ":")
        val url = buildAddonEndpointUrl(manifestUrl, "meta/$type/$encodedId.json")
        val raw = stripBom(getJsonString(url))
        JSONObject(raw).optJSONObject("meta")
    }.getOrNull()

    suspend fun downloadSubtitleText(url: String): String? = withContext(Dispatchers.IO) {
        runCatching { stripBom(getJsonString(url)) }.getOrNull()
    }

    private fun buildMagnetLink(hash: String, sources: JSONArray?, name: String): String {
        val dn = URLEncoder.encode(name.take(40).ifBlank { "CINAR" }, "UTF-8")
        val sb = StringBuilder("magnet:?xt=urn:btih:$hash&dn=$dn")
        sources?.let { arr ->
            for (i in 0 until minOf(arr.length(), 5)) {
                val src = arr.optString(i)
                if (src.startsWith("tracker:")) {
                    sb.append("&tr=").append(URLEncoder.encode(src.removePrefix("tracker:"), "UTF-8"))
                }
            }
        }
        return sb.toString()
    }

    suspend fun runNetworkTest(): NetworkHealthResult = withContext(Dispatchers.IO) {
        val tmdbConfigured = hasTmdbKey()
        var tmdbOk = false
        var tmdbLatency = 0
        if (tmdbConfigured) {
            val tmStart = System.currentTimeMillis()
            tmdbOk = runCatching {
                getJsonString("https://api.themoviedb.org/3/configuration?api_key=$tmdbApiKey")
            }.isSuccess
            tmdbLatency = (System.currentTimeMillis() - tmStart).toInt()
        }

        val tvStart = System.currentTimeMillis()
        val tvOk = runCatching { getJsonString("https://api.tvmaze.com/shows/1") }.isSuccess
        val tvLatency = (System.currentTimeMillis() - tvStart).toInt()

        val jkStart = System.currentTimeMillis()
        val jkOk = runCatching { getJsonString("https://api.jikan.moe/v4/top/anime?limit=1") }.isSuccess
        val jkLatency = (System.currentTimeMillis() - jkStart).toInt()

        val status = when {
            (tmdbOk || !tmdbConfigured) && tvOk && jkOk -> "ممتاز"
            tmdbOk || tvOk || jkOk -> "جزئي"
            else -> "غير متصل"
        }
        NetworkHealthResult(tmdbConfigured, tmdbOk, tmdbLatency, tvOk, tvLatency, jkOk, jkLatency, status)
    }

    private fun parseTvMazeShow(obj: JSONObject): MediaItem? {
        val id = obj.optInt("id", -1)
        if (id <= 0) return null
        val name = obj.optString("name", "").takeIf { it.isNotBlank() } ?: return null
        val imgObj = obj.optJSONObject("image")
        val poster = imgObj?.optString("medium")?.takeIf { it.isNotBlank() && it != "null" }
        val backdrop = imgObj?.optString("original")?.takeIf { it.isNotBlank() && it != "null" }
        val rating = obj.optJSONObject("rating")?.optDouble("average", 7.4) ?: 7.4
        val premiered = obj.optString("premiered", "2022-01-01")
        val year = premiered.take(4).toIntOrNull() ?: 2022
        val genres = mutableListOf<String>()
        obj.optJSONArray("genres")?.let { g ->
            for (j in 0 until g.length()) genres.add(g.optString(j))
        }
        val mediaType = when {
            genres.any { it.equals("Anime", true) } -> MediaType.ANIME
            genres.any { it.equals("Documentary", true) } -> MediaType.DOCUMENTARY
            genres.any { it.equals("Animation", true) } -> MediaType.CARTOON
            else -> MediaType.SERIES
        }
        val network = obj.optJSONObject("network") ?: obj.optJSONObject("webChannel")
        val country = network?.optJSONObject("country")?.optString("name") ?: "United States"
        val imdbId = obj.optJSONObject("externals")?.optString("imdb")?.takeIf { it.isNotBlank() && it != "null" }
        val atmosphere = when {
            genres.any { it.equals("Mystery", true) || it.equals("Thriller", true) } -> "غموض وتشويق"
            genres.any { it.equals("Science-Fiction", true) } -> "خيال علمي ومستقبل"
            genres.any { it.equals("Drama", true) } -> "دراما عميقة"
            genres.any { it.equals("Comedy", true) } -> "خفيف وممتع"
            else -> "سينمائي"
        }
        return MediaItem(
            id = "tvmaze_$id",
            title = name,
            originalTitle = name,
            synopsis = stripHtml(obj.optString("summary", "")).ifBlank { "مسلسل مميز متوفر عبر TVMaze." },
            type = mediaType,
            posterUrl = poster,
            backdropUrl = backdrop?.takeIf { it.isNotBlank() && it != poster },
            rating = if (rating.isNaN() || rating <= 0.0) 7.5 else rating,
            year = year,
            runtimeMinutes = obj.optInt("averageRuntime", 45).takeIf { it > 0 } ?: 45,
            seasonsCount = 1,
            ageRating = if (genres.contains("Horror") || genres.contains("Crime")) "TV-MA" else "TV-14",
            genres = genres.ifEmpty { listOf("دراما") },
            country = country,
            language = obj.optString("language", "English"),
            imdbId = imdbId,
            tvMazeId = id,
            status = obj.optString("status", "Running"),
            atmosphereTag = atmosphere,
            endingStyle = if (obj.optString("status") == "Ended") "قصة مكتملة" else "تشويق مستمر",
            pacing = if (genres.contains("Action") || genres.contains("Thriller")) "سريع" else "متوازن",
            trailerUrl = obj.optString("officialSite").takeIf { it.isNotBlank() && it != "null" }
        )
    }

    private fun parseJikanList(raw: String): List<MediaItem> {
        val data = JSONObject(raw).optJSONArray("data") ?: return emptyList()
        val list = mutableListOf<MediaItem>()
        for (i in 0 until data.length()) {
            val obj = data.getJSONObject(i)
            val malId = obj.optInt("mal_id", -1)
            if (malId <= 0) continue
            val titleEn = obj.optString("title_english").takeIf { it.isNotBlank() && it != "null" }
            val title = titleEn ?: obj.optString("title", "Anime")
            val images = obj.optJSONObject("images")?.optJSONObject("jpg")
            val poster = images?.optString("large_image_url")?.takeIf { it.isNotBlank() && it != "null" }
                ?: images?.optString("image_url")?.takeIf { it.isNotBlank() && it != "null" }
            val score = obj.optDouble("score", 8.0)
            val year = obj.optInt("year", 2023).takeIf { it > 1900 } ?: 2023
            val genres = mutableListOf<String>()
            obj.optJSONArray("genres")?.let { g ->
                for (j in 0 until g.length()) genres.add(g.getJSONObject(j).optString("name"))
            }
            val studio = obj.optJSONArray("studios")?.optJSONObject(0)?.optString("name").orEmpty()
            val trailerObj = obj.optJSONObject("trailer")
            val trailerYt = trailerObj?.optString("youtube_id")?.takeIf { it.isNotBlank() && it != "null" }
            val trailer = trailerYt?.let { "https://www.youtube.com/watch?v=$it" }
                ?: trailerObj?.optString("url")?.takeIf { it.isNotBlank() && it != "null" }
            val jikanKind = obj.optString("type", "TV")
            val isAnimeMovie = jikanKind.equals("Movie", ignoreCase = true)
            val durationMin = if (isAnimeMovie) 108 else 24
            list.add(
                MediaItem(
                    id = "jikan_$malId",
                    title = title,
                    originalTitle = obj.optString("title_japanese").ifBlank { obj.optString("title", title) },
                    synopsis = obj.optString("synopsis", "").ifBlank { "أنمي مميز عبر MyAnimeList." },
                    type = MediaType.ANIME,
                    posterUrl = poster,
                    backdropUrl = null, // Jikan returns portrait posters only; hero renders zero-zoom atmospheric frame unless enriched by TMDB
                    rating = if (score.isNaN() || score <= 0.0) 8.0 else score,
                    year = year,
                    runtimeMinutes = durationMin,
                    seasonsCount = if (isAnimeMovie) 0 else 1,
                    ageRating = obj.optString("rating", "PG-13").take(10),
                    genres = genres.ifEmpty { listOf("أنمي", if (isAnimeMovie) "فيلم أنمي" else "مغامرة") },
                    country = "Japan",
                    language = "Japanese",
                    director = studio,
                    malId = malId,
                    status = obj.optString("status", if (isAnimeMovie) "فيلم أنمي" else "Airing"),
                    atmosphereTag = if (isAnimeMovie) "فيلم أنمي" else "مسلسل أنمي",
                    endingStyle = "ذروة درامية",
                    pacing = "حيوي",
                    trailerUrl = trailer
                )
            )
        }
        return list
    }

    private fun stripHtml(input: String): String =
        input.replace(Regex("<[^>]*>"), "")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#039;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .trim()
}
