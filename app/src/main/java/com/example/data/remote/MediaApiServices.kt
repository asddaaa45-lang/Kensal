package com.example.data.remote

import com.example.BuildConfig
import com.example.core.AddonInspectionResult
import com.example.core.CalendarItem
import com.example.core.Episode
import com.example.core.MediaItem
import com.example.core.MediaType
import com.example.core.PersonCredit
import com.example.core.RealAvatarCategory
import com.example.core.RealAvatarOption
import com.example.core.StreamSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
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

class MediaApiServices {
    val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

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

    // ---- Real Non-AI Profile Avatars (Actors via TMDB • Anime via AniList GraphQL • Game Heroes) ----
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

    suspend fun fetchRealGameAvatars(query: String? = null): List<RealAvatarOption> = runCatching {
        val q = query?.trim().orEmpty()
        val list = coroutineScope {
            // Fast targeted queries rather than downloading the full 2MB Amiibo catalog
            val amiiboJobs = if (q.isBlank()) {
                listOf("The Legend of Zelda", "Final Fantasy", "Street Fighter", "Metal Gear Solid", "Sonic the Hedgehog", "Super Mario", "Metroid", "Kingdom Hearts")
                    .map { series ->
                        async {
                            runCatching {
                                val raw = getJsonString("https://www.amiiboapi.com/api/amiibo/?gameseries=${URLEncoder.encode(series, "UTF-8")}")
                                val arr = JSONObject(raw).optJSONArray("amiibo") ?: return@runCatching emptyList<RealAvatarOption>()
                                val sub = mutableListOf<RealAvatarOption>()
                                val seen = HashSet<String>()
                                for (i in 0 until arr.length()) {
                                    if (sub.size >= 4) break
                                    val obj = arr.getJSONObject(i)
                                    val charName = obj.optString("character").takeIf { it.isNotBlank() } ?: continue
                                    if (!seen.add(charName.lowercase(Locale.ROOT))) continue
                                    val image = obj.optString("image").takeIf { it.startsWith("http") } ?: continue
                                    sub.add(
                                        RealAvatarOption(
                                            id = "game_${obj.optString("head")}_${obj.optString("tail")}",
                                            name = charName,
                                            category = RealAvatarCategory.GAME,
                                            imageUrl = image,
                                            subtitle = obj.optString("gameSeries").ifBlank { "عالم الألعاب" }
                                        )
                                    )
                                }
                                sub
                            }.getOrDefault(emptyList())
                        }
                    }
            } else {
                listOf(
                    async {
                        runCatching {
                            val encoded = URLEncoder.encode(q, "UTF-8")
                            val raw = getJsonString("https://www.amiiboapi.com/api/amiibo/?name=$encoded")
                            val arr = JSONObject(raw).optJSONArray("amiibo") ?: return@runCatching emptyList<RealAvatarOption>()
                            val sub = mutableListOf<RealAvatarOption>()
                            val seen = HashSet<String>()
                            for (i in 0 until minOf(arr.length(), 16)) {
                                val obj = arr.getJSONObject(i)
                                val charName = obj.optString("character").takeIf { it.isNotBlank() } ?: continue
                                if (!seen.add(charName.lowercase(Locale.ROOT))) continue
                                val image = obj.optString("image").takeIf { it.startsWith("http") } ?: continue
                                sub.add(
                                    RealAvatarOption(
                                        id = "game_${obj.optString("head")}_${obj.optString("tail")}",
                                        name = charName,
                                        category = RealAvatarCategory.GAME,
                                        imageUrl = image,
                                        subtitle = obj.optString("gameSeries").ifBlank { "عالم الألعاب" }
                                    )
                                )
                            }
                            sub
                        }.getOrDefault(emptyList())
                    }
                )
            }

            // Plus TMDB iconic game franchises & adaptations (Arcane, The Last of Us, Fallout, Witcher, Sonic, Mario, Resident Evil)
            val tmdbJob = async {
                if (!hasTmdbKey()) return@async emptyList<RealAvatarOption>()
                val queries = if (q.isBlank()) listOf("Arcane", "The Last of Us", "Fallout", "The Witcher", "Resident Evil", "Sonic") else listOf(q)
                queries.flatMap { tq ->
                    runCatching {
                        val encoded = URLEncoder.encode(tq, "UTF-8")
                        val raw = getJsonString("https://api.themoviedb.org/3/search/multi?api_key=$tmdbApiKey&language=ar-SA&include_adult=false&query=$encoded")
                        val results = JSONObject(raw).optJSONArray("results") ?: return@runCatching emptyList<RealAvatarOption>()
                        val sub = mutableListOf<RealAvatarOption>()
                        for (i in 0 until minOf(results.length(), 3)) {
                            val obj = results.getJSONObject(i)
                            val imgPath = obj.optString("poster_path").takeIf { it.isNotBlank() && it != "null" }
                                ?: obj.optString("profile_path").takeIf { it.isNotBlank() && it != "null" }
                                ?: continue
                            val name = obj.optString("title").ifBlank { obj.optString("name") }.takeIf { it.isNotBlank() } ?: continue
                            sub.add(
                                RealAvatarOption(
                                    id = "game_tmdb_${obj.optInt("id")}",
                                    name = name,
                                    category = RealAvatarCategory.GAME,
                                    imageUrl = "https://image.tmdb.org/t/p/w342$imgPath",
                                    subtitle = "ألعاب ومقتبسات"
                                )
                            )
                        }
                        sub
                    }.getOrDefault(emptyList())
                }
            }

            // Plus AniList iconic game-anime characters (Cyberpunk Edgerunners, Castlevania, Persona, NieR, Fate, Pokemon)
            val aniGameJob = async {
                runCatching {
                    val searchTerm = if (q.isBlank()) "Persona" else q
                    val gql = """
                        query (${"$"}s: String) {
                          Page(page: 1, perPage: 10) {
                            characters(search: ${"$"}s, sort: [FAVOURITES_DESC]) {
                              id
                              name { full }
                              image { large }
                              media(perPage: 1) { nodes { title { english romaji } } }
                            }
                          }
                        }
                    """.trimIndent()
                    val body = JSONObject().put("query", gql).put("variables", JSONObject().put("s", searchTerm)).toString()
                    val chars = JSONObject(postJsonString("https://graphql.anilist.co", body))
                        .optJSONObject("data")?.optJSONObject("Page")?.optJSONArray("characters")
                        ?: return@runCatching emptyList<RealAvatarOption>()
                    val sub = mutableListOf<RealAvatarOption>()
                    for (i in 0 until chars.length()) {
                        val c = chars.getJSONObject(i)
                        val id = c.optInt("id", -1)
                        val name = c.optJSONObject("name")?.optString("full")?.takeIf { it.isNotBlank() } ?: continue
                        val img = c.optJSONObject("image")?.optString("large")?.takeIf { it.startsWith("http") && !it.contains("default.jpg") } ?: continue
                        val title = c.optJSONObject("media")?.optJSONArray("nodes")?.optJSONObject(0)
                            ?.optJSONObject("title")?.let { it.optString("english").ifBlank { it.optString("romaji") } }
                            .orEmpty()
                        sub.add(
                            RealAvatarOption(
                                id = "game_ani_$id",
                                name = name,
                                category = RealAvatarCategory.GAME,
                                imageUrl = img,
                                subtitle = title.ifBlank { "عالم الألعاب" }
                            )
                        )
                    }
                    sub
                }.getOrDefault(emptyList())
            }

            (amiiboJobs.flatMap { it.await() } + tmdbJob.await() + aniGameJob.await())
        }
        list.distinctBy { it.name.lowercase(Locale.ROOT) }.take(28)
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

    suspend fun searchTmdbMulti(query: String): List<MediaItem> = runCatching {
        if (!hasTmdbKey()) return@runCatching emptyList()
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        val raw = getJsonString("https://api.themoviedb.org/3/search/multi?api_key=$tmdbApiKey&language=ar-SA&include_adult=false&query=$encoded")
        parseTmdbList(raw)
    }.getOrDefault(emptyList())

    suspend fun fetchTmdbCredits(tmdbId: Int, isMovie: Boolean): List<String> = runCatching {
        if (!hasTmdbKey()) return@runCatching emptyList()
        val kind = if (isMovie) "movie" else "tv"
        val raw = getJsonString("https://api.themoviedb.org/3/$kind/$tmdbId/credits?api_key=$tmdbApiKey&language=ar-SA")
        val cast = JSONObject(raw).optJSONArray("cast") ?: return@runCatching emptyList()
        val names = mutableListOf<String>()
        for (i in 0 until minOf(cast.length(), 12)) {
            val n = cast.getJSONObject(i).optString("name")
            if (n.isNotBlank()) names.add(n)
        }
        names
    }.getOrDefault(emptyList())

    suspend fun fetchTmdbExternalImdbId(tmdbId: Int, isMovie: Boolean): String? = runCatching {
        if (!hasTmdbKey()) return@runCatching null
        val kind = if (isMovie) "movie" else "tv"
        val raw = getJsonString("https://api.themoviedb.org/3/$kind/$tmdbId/external_ids?api_key=$tmdbApiKey")
        JSONObject(raw).optString("imdb_id").takeIf { it.startsWith("tt") }
    }.getOrNull()

    suspend fun fetchTmdbTvEpisodes(tmdbId: Int, season: Int = 1): List<Episode> = runCatching {
        if (!hasTmdbKey()) return@runCatching emptyList()
        val raw = getJsonString("https://api.themoviedb.org/3/tv/$tmdbId/season/$season?api_key=$tmdbApiKey&language=ar-SA")
        val eps = JSONObject(raw).optJSONArray("episodes") ?: return@runCatching emptyList()
        val list = mutableListOf<Episode>()
        for (i in 0 until minOf(eps.length(), 50)) {
            val ep = eps.getJSONObject(i)
            val still = ep.optString("still_path").takeIf { it.isNotBlank() && it != "null" }
            list.add(
                Episode(
                    id = "tmdb_ep_${tmdbId}_${season}_${ep.optInt("episode_number", i + 1)}",
                    mediaId = "tmdb_tv_$tmdbId",
                    season = season,
                    number = ep.optInt("episode_number", i + 1),
                    title = ep.optString("name", "الحلقة ${i + 1}"),
                    summary = ep.optString("overview", ""),
                    durationMinutes = ep.optInt("runtime", 42).takeIf { it > 0 } ?: 42,
                    airDate = ep.optString("air_date").takeIf { it.isNotBlank() && it != "null" },
                    thumbnailUrl = still?.let { "https://image.tmdb.org/t/p/w500$it" },
                    rating = ep.optDouble("vote_average", 0.0).takeIf { !it.isNaN() } ?: 0.0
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
                    posterUrl = posterPath?.let { "https://image.tmdb.org/t/p/w500$it" },
                    backdropUrl = backdropPath?.let { "https://image.tmdb.org/t/p/w1280$it" }
                        ?: posterPath?.let { "https://image.tmdb.org/t/p/w780$it" },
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

    suspend fun fetchTvMazeCast(showId: Int): List<String> = runCatching {
        val raw = getJsonString("https://api.tvmaze.com/shows/$showId/cast")
        val arr = JSONArray(raw)
        val names = mutableListOf<String>()
        for (i in 0 until minOf(arr.length(), 10)) {
            val person = arr.getJSONObject(i).optJSONObject("person") ?: continue
            val name = person.optString("name")
            if (name.isNotBlank()) names.add(name)
        }
        names
    }.getOrDefault(emptyList())

    suspend fun fetchScheduleCalendar(): List<CalendarItem> = runCatching {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val raw = getJsonString("https://api.tvmaze.com/schedule?country=US&date=$today")
        val arr = JSONArray(raw)
        val list = mutableListOf<CalendarItem>()
        for (i in 0 until minOf(arr.length(), 20)) {
            val entry = arr.getJSONObject(i)
            val show = entry.optJSONObject("show") ?: continue
            val showId = show.optInt("id")
            val season = entry.optInt("season", 1)
            val number = entry.optInt("number", 1)
            val poster = show.optJSONObject("image")?.optString("medium")?.takeIf { it.isNotBlank() }
            list.add(
                CalendarItem(
                    id = "cal_${entry.optInt("id")}",
                    mediaId = "tvmaze_$showId",
                    title = show.optString("name", "Show"),
                    episodeLabel = "S${season}E${number} • ${entry.optString("name", "")}",
                    airDate = entry.optString("airdate", today),
                    airTime = entry.optString("airtime", "20:00"),
                    mediaType = MediaType.SERIES,
                    posterUrl = poster
                )
            )
        }
        list
    }.getOrDefault(emptyList())

    suspend fun fetchTopAnime(): List<MediaItem> = runCatching {
        val raw = getJsonString("https://api.jikan.moe/v4/top/anime?limit=20")
        parseJikanList(raw)
    }.getOrDefault(emptyList())

    suspend fun fetchSeasonalAnime(): List<MediaItem> = runCatching {
        val raw = getJsonString("https://api.jikan.moe/v4/seasons/now?limit=15")
        parseJikanList(raw)
    }.getOrDefault(emptyList())

    suspend fun searchAnime(query: String): List<MediaItem> = runCatching {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        val raw = getJsonString("https://api.jikan.moe/v4/anime?q=$encoded&limit=15")
        parseJikanList(raw)
    }.getOrDefault(emptyList())

    suspend fun fetchAnimeEpisodes(malId: Int): List<Episode> = runCatching {
        val raw = getJsonString("https://api.jikan.moe/v4/anime/$malId/episodes")
        val root = JSONObject(raw)
        val arr = root.optJSONArray("data") ?: return@runCatching emptyList()
        val list = mutableListOf<Episode>()
        for (i in 0 until minOf(arr.length(), 40)) {
            val ep = arr.getJSONObject(i)
            list.add(
                Episode(
                    id = "mal_ep_${malId}_${ep.optInt("mal_id", i + 1)}",
                    mediaId = "jikan_$malId",
                    season = 1,
                    number = ep.optInt("mal_id", i + 1),
                    title = ep.optString("title", "Episode ${i + 1}"),
                    durationMinutes = 24,
                    airDate = ep.optString("aired").take(10).takeIf { it.isNotBlank() && it != "null" },
                    rating = ep.optDouble("score", 0.0).takeIf { !it.isNaN() } ?: 0.0,
                    isFiller = ep.optBoolean("filler", false)
                )
            )
        }
        list
    }.getOrDefault(emptyList())

    // =========================================================================
    // FULL STREMIO / NUVIO ADDON PROTOCOL v3 ENGINE
    // Query-safe URL parsing • manifest • catalog • meta • stream • subtitles
    // =========================================================================

    fun normalizeManifestUrl(rawInput: String): String {
        val cleaned = rawInput.trim()
            .replaceFirst(Regex("^stremio://", RegexOption.IGNORE_CASE), "https://")
        val uri = URI(cleaned)
        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: throw IllegalArgumentException("الرابط يجب أن يبدأ بـ https:// أو stremio://")
        if (scheme != "http" && scheme != "https") {
            throw IllegalArgumentException("الرابط يجب أن يستخدم HTTP أو HTTPS أو stremio://")
        }
        val rawPath = (uri.rawPath ?: "").trimEnd('/')
        val finalPath = if (rawPath.endsWith("/manifest.json", ignoreCase = true)) {
            rawPath
        } else {
            "$rawPath/manifest.json"
        }
        val query = uri.rawQuery?.takeIf { it.isNotBlank() }?.let { "?$it" }.orEmpty()
        val port = if (uri.port != -1) ":${uri.port}" else ""
        return "$scheme://${uri.host}$port$finalPath$query"
    }

    private fun buildAddonEndpointUrl(manifestUrl: String, endpointPath: String): String {
        val uri = URI(normalizeManifestUrl(manifestUrl))
        val basePath = (uri.rawPath ?: "")
            .replace(Regex("/manifest\\.json$", RegexOption.IGNORE_CASE), "")
            .trimEnd('/')
        val query = uri.rawQuery?.takeIf { it.isNotBlank() }?.let { "?$it" }.orEmpty()
        val port = if (uri.port != -1) ":${uri.port}" else ""
        return "${uri.scheme}://${uri.host}$port$basePath/$endpointPath$query"
    }

    suspend fun inspectAddonManifest(manifestUrlInput: String): Result<AddonInspectionResult> = withContext(Dispatchers.IO) {
        runCatching {
            val normalizedUrl = normalizeManifestUrl(manifestUrlInput)
            val warnings = mutableListOf<String>()
            var securityScore = 100
            if (!normalizedUrl.startsWith("https://")) {
                warnings.add("الرابط يستخدم HTTP غير مشفر — يُفضّل HTTPS لحماية خصوصيتك")
                securityScore -= 25
            }

            val start = System.currentTimeMillis()
            val raw = getJsonString(normalizedUrl)
            val latency = (System.currentTimeMillis() - start).toInt().coerceAtLeast(1)

            val json = JSONObject(raw)
            val id = json.optString("id").takeIf { it.isNotBlank() }
                ?: throw IllegalArgumentException("ملف manifest.json يفتقد للحقل الأساسي 'id'")
            val name = json.optString("name", id)
            val version = json.optString("version", "1.0.0")
            val description = json.optString("description", "")
            val logoUrl = json.optString("logo").takeIf { it.startsWith("http") }
            val bgUrl = json.optString("background").takeIf { it.startsWith("http") }

            val types = mutableListOf<String>()
            json.optJSONArray("types")?.let { arr ->
                for (i in 0 until arr.length()) types.add(arr.optString(i))
            }

            val resources = mutableListOf<String>()
            val prefixSet = linkedSetOf<String>()
            json.optJSONArray("idPrefixes")?.let { arr ->
                for (i in 0 until arr.length()) prefixSet.add(arr.optString(i))
            }
            json.optJSONArray("resources")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val item = arr.opt(i)
                    when (item) {
                        is String -> resources.add(item)
                        is JSONObject -> {
                            val rName = item.optString("name", "")
                            if (rName.isNotBlank()) resources.add(rName)
                            item.optJSONArray("idPrefixes")?.let { pArr ->
                                for (j in 0 until pArr.length()) prefixSet.add(pArr.optString(j))
                            }
                        }
                    }
                }
            }
            val catalogsArr = json.optJSONArray("catalogs") ?: JSONArray()
            if (catalogsArr.length() > 0 && !resources.contains("catalog")) {
                resources.add("catalog")
            }

            if (resources.contains("stream") && !normalizedUrl.startsWith("https://")) {
                warnings.add("مصادر البث تمر عبر اتصال غير مشفّر")
                securityScore -= 15
            }
            val contact = json.optString("contactEmail", "")
            val devNote = contact.ifBlank { "مزوّد إضافة خارجي متوافق مع Stremio v3" }

            AddonInspectionResult(
                url = normalizedUrl,
                id = id,
                name = name,
                version = version,
                description = description,
                types = if (types.isEmpty()) listOf("movie", "series") else types.distinct(),
                resources = if (resources.isEmpty()) listOf("catalog", "stream") else resources.distinct(),
                securityScore = securityScore.coerceIn(20, 100),
                securityWarnings = warnings,
                latencyMs = latency,
                developerNote = devNote,
                logoUrl = logoUrl,
                backgroundUrl = bgUrl,
                idPrefixes = prefixSet.toList(),
                catalogsCount = catalogsArr.length(),
                catalogsJson = catalogsArr.toString()
            )
        }
    }

    suspend fun fetchAddonStreams(
        manifestUrl: String,
        addonName: String,
        type: String,
        imdbOrMediaId: String
    ): List<StreamSource> = runCatching {
        val encodedId = URLEncoder.encode(imdbOrMediaId, "UTF-8").replace("%3A", ":")
        val url = buildAddonEndpointUrl(manifestUrl, "stream/$type/$encodedId.json")
        val start = System.currentTimeMillis()
        val raw = getJsonString(url)
        val latency = (System.currentTimeMillis() - start).toInt().coerceAtLeast(1)
        val streams = JSONObject(raw).optJSONArray("streams") ?: return@runCatching emptyList()
        val result = mutableListOf<StreamSource>()

        for (i in 0 until minOf(streams.length(), 25)) {
            val s = streams.getJSONObject(i)
            val directUrl = s.optString("url").takeIf { it.startsWith("http") }
            val externalUrl = s.optString("externalUrl").takeIf { it.startsWith("http") }
            val infoHash = s.optString("infoHash").takeIf { it.length >= 20 }
            val ytId = s.optString("ytId").takeIf { it.isNotBlank() }
            val fileIdx = if (s.has("fileIdx")) s.optInt("fileIdx") else null

            val effectiveUrl = when {
                directUrl != null -> directUrl
                infoHash != null -> buildMagnetLink(infoHash, s.optJSONArray("sources"), s.optString("title"))
                externalUrl != null -> externalUrl
                ytId != null -> "https://www.youtube.com/watch?v=$ytId"
                else -> continue
            }

            val rawName = s.optString("name", addonName)
            val rawDesc = s.optString("title", s.optString("description", ""))
            val combinedText = "$rawName\n$rawDesc".trim()
            val hints = s.optJSONObject("behaviorHints")
            val filename = hints?.optString("filename")?.takeIf { it.isNotBlank() }
            val bingeGroup = hints?.optString("bingeGroup")?.takeIf { it.isNotBlank() }

            val proxyHeaders = mutableMapOf<String, String>()
            hints?.optJSONObject("proxyHeaders")?.optJSONObject("request")?.let { reqObj ->
                val keys = reqObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    proxyHeaders[k] = reqObj.optString(k)
                }
            }

            val isDebrid = combinedText.contains("RD+", true) ||
                combinedText.contains("TB+", true) ||
                combinedText.contains("AD+", true) ||
                combinedText.contains("PM+", true) ||
                combinedText.contains("DL+", true) ||
                combinedText.contains("⚡")

            val quality = when {
                combinedText.contains("4k", true) || combinedText.contains("2160", true) -> "4K"
                combinedText.contains("1080", true) -> "1080p"
                combinedText.contains("720", true) -> "720p"
                combinedText.contains("480", true) -> "480p"
                else -> "HD"
            }

            val format = when {
                infoHash != null && directUrl == null -> "P2P"
                externalUrl != null && directUrl == null -> "WEB"
                ytId != null && directUrl == null -> "YT"
                effectiveUrl.contains(".m3u8", ignoreCase = true) -> "HLS"
                effectiveUrl.contains(".mpd", ignoreCase = true) -> "DASH"
                effectiveUrl.contains(".mkv", ignoreCase = true) -> "MKV"
                else -> "MP4"
            }

            val displayTitle = (rawName.replace("\n", " • ") + if (rawDesc.isNotBlank()) " — ${rawDesc.lines().firstOrNull().orEmpty()}" else "")
                .take(72)
                .ifBlank { "$addonName #$i" }

            val notes = buildString {
                if (rawDesc.lines().size > 1) append(rawDesc.lines().drop(1).joinToString(" • ").take(110))
                if (isDebrid) {
                    if (isNotEmpty()) append(" • ")
                    append("مخزّن فوري (Debrid)")
                }
                if (infoHash != null && directUrl == null) {
                    if (isNotEmpty()) append(" • ")
                    append("يتطلب عميل تورنت أو خدمة Debrid")
                }
            }

            val baseScore = when {
                directUrl != null && isDebrid -> 99
                directUrl != null -> 94
                infoHash != null -> 62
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
                    language = if (combinedText.contains("ar", true) || combinedText.contains("عرب")) "AR" else "Multi",
                    stabilityScore = (baseScore - latency / 100).coerceIn(40, 99),
                    latencyMs = latency,
                    isDirect = directUrl != null,
                    notes = notes,
                    isTorrent = infoHash != null && directUrl == null,
                    infoHash = infoHash,
                    fileIdx = fileIdx,
                    externalUrl = externalUrl,
                    ytId = ytId,
                    bingeGroup = bingeGroup,
                    filename = filename,
                    proxyHeaders = proxyHeaders,
                    isDebridCached = isDebrid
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
        val path = if (!searchQuery.isNullOrBlank()) {
            val enc = URLEncoder.encode(searchQuery.trim(), "UTF-8")
            "catalog/$type/$catalogId/search=$enc.json"
        } else {
            "catalog/$type/$catalogId.json"
        }
        val url = buildAddonEndpointUrl(manifestUrl, path)
        val raw = getJsonString(url)
        val metas = JSONObject(raw).optJSONArray("metas") ?: return@runCatching emptyList()
        val list = mutableListOf<MediaItem>()
        for (i in 0 until minOf(metas.length(), 20)) {
            val m = metas.getJSONObject(i)
            val id = m.optString("id").takeIf { it.isNotBlank() } ?: continue
            val name = m.optString("name").takeIf { it.isNotBlank() } ?: continue
            val poster = m.optString("poster").takeIf { it.startsWith("http") }
            val bg = m.optString("background").takeIf { it.startsWith("http") }
            val rating = m.optString("imdbRating").toDoubleOrNull() ?: 7.5
            val year = m.optString("releaseInfo").take(4).toIntOrNull() ?: m.optInt("year", 2024)
            val genres = mutableListOf<String>()
            m.optJSONArray("genres")?.let { g -> for (j in 0 until g.length()) genres.add(g.optString(j)) }
            list.add(
                MediaItem(
                    id = id,
                    title = name,
                    originalTitle = name,
                    synopsis = m.optString("description", ""),
                    type = if (m.optString("type") == "movie") MediaType.MOVIE else MediaType.SERIES,
                    posterUrl = poster,
                    backdropUrl = bg ?: poster,
                    rating = rating,
                    year = year,
                    genres = genres.ifEmpty { listOf("إضافة خارجية") },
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
        val encodedId = URLEncoder.encode(imdbOrMediaId, "UTF-8").replace("%3A", ":")
        val url = buildAddonEndpointUrl(manifestUrl, "subtitles/$type/$encodedId.json")
        val raw = getJsonString(url)
        val subs = JSONObject(raw).optJSONArray("subtitles") ?: return@runCatching emptyList()
        val list = mutableListOf<RemoteSubtitleResult>()
        for (i in 0 until minOf(subs.length(), 15)) {
            val s = subs.getJSONObject(i)
            val subUrl = s.optString("url").takeIf { it.startsWith("http") } ?: continue
            val lang = s.optString("lang", "en")
            val id = s.optString("id", "${addonName}_sub_$i")
            list.add(RemoteSubtitleResult(id = id, url = subUrl, lang = lang, addonName = addonName))
        }
        list
    }.getOrDefault(emptyList())

    suspend fun fetchAddonMeta(
        manifestUrl: String,
        type: String,
        imdbOrMediaId: String
    ): JSONObject? = runCatching {
        val encodedId = URLEncoder.encode(imdbOrMediaId, "UTF-8").replace("%3A", ":")
        val url = buildAddonEndpointUrl(manifestUrl, "meta/$type/$encodedId.json")
        val raw = getJsonString(url)
        JSONObject(raw).optJSONObject("meta")
    }.getOrNull()

    suspend fun downloadSubtitleText(url: String): String? = withContext(Dispatchers.IO) {
        runCatching { getJsonString(url) }.getOrNull()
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
            backdropUrl = backdrop ?: poster,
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
            val poster = images?.optString("image_url")?.takeIf { it.isNotBlank() }
            val backdrop = images?.optString("large_image_url")?.takeIf { it.isNotBlank() }
            val score = obj.optDouble("score", 8.0)
            val year = obj.optInt("year", 2023).takeIf { it > 1900 } ?: 2023
            val genres = mutableListOf<String>()
            obj.optJSONArray("genres")?.let { g ->
                for (j in 0 until g.length()) genres.add(g.getJSONObject(j).optString("name"))
            }
            val studio = obj.optJSONArray("studios")?.optJSONObject(0)?.optString("name").orEmpty()
            val trailer = obj.optJSONObject("trailer")?.optString("url")?.takeIf { it.isNotBlank() && it != "null" }
            list.add(
                MediaItem(
                    id = "jikan_$malId",
                    title = title,
                    originalTitle = obj.optString("title_japanese").ifBlank { obj.optString("title", title) },
                    synopsis = obj.optString("synopsis", "").ifBlank { "أنمي مميز عبر MyAnimeList." },
                    type = MediaType.ANIME,
                    posterUrl = poster,
                    backdropUrl = backdrop ?: poster,
                    rating = if (score.isNaN() || score <= 0.0) 8.0 else score,
                    year = year,
                    runtimeMinutes = 24,
                    seasonsCount = 1,
                    ageRating = obj.optString("rating", "PG-13").take(10),
                    genres = genres.ifEmpty { listOf("أنمي", "مغامرة") },
                    country = "Japan",
                    language = "Japanese",
                    director = studio,
                    malId = malId,
                    status = obj.optString("status", "Airing"),
                    atmosphereTag = "ملحمي ومتقن",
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
