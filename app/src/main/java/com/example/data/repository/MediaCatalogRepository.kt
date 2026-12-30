package com.example.data.repository

import com.example.R
import com.example.core.CalendarItem
import com.example.core.CinarCollection
import com.example.core.Episode
import com.example.core.MediaItem
import com.example.core.MediaType
import com.example.core.MoodPreset
import com.example.core.SceneChapter
import com.example.core.StreamSource
import com.example.data.local.AddonEntity
import com.example.data.local.LibraryItemEntity
import com.example.data.remote.MediaApiServices
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

import com.example.core.PersonCredit
import com.example.core.StudioTile

data class CatalogSnapshot(
    val heroItems: List<MediaItem>,
    val trendingShows: List<MediaItem>,
    val popularMovies: List<MediaItem> = emptyList(),
    val topRatedMovies: List<MediaItem> = emptyList(),
    val topRatedSeries: List<MediaItem> = emptyList(),
    val upcomingMovies: List<MediaItem> = emptyList(),
    val classics: List<MediaItem> = emptyList(),
    val people: List<PersonCredit> = emptyList(),
    val studios: List<StudioTile> = emptyList(),
    val topAnime: List<MediaItem>,
    val seasonalAnime: List<MediaItem>,
    val cinemaPicks: List<MediaItem>,
    val hiddenGems: List<MediaItem>,
    val upcomingCalendar: List<CalendarItem>,
    val collections: List<CinarCollection>,
    val isLiveLoaded: Boolean,
    val isTmdbActive: Boolean = false
)

class MediaCatalogRepository(
    private val api: MediaApiServices
) {
    /**
     * Curated Open Cinema (Creative Commons / Blender Foundation) entries with verified,
     * public, legal HLS & MP4 streams so CINAR Player works immediately out of the box.
     */
    val openCinemaCatalog: List<MediaItem> = listOf(
        MediaItem(
            id = "open_sintel",
            title = "Sintel",
            originalTitle = "Sintel — Open Cinema",
            synopsis = "A lonely young woman travels across unforgiving peaks and obsidian valleys searching for the lost dragon she raised, uncovering a heartbreaking truth along the horizon.",
            type = MediaType.MOVIE,
            posterUrl = null,
            backdropUrl = null,
            localBackdropRes = R.drawable.img_hero_cosmos_1798629629456,
            rating = 8.4,
            year = 2024,
            runtimeMinutes = 15,
            seasonsCount = 1,
            ageRating = "PG-13",
            genres = listOf("Fantasy", "Adventure", "Animation", "Sci-Fi"),
            country = "Netherlands",
            language = "English",
            cast = listOf("Halina Reijn", "Thom Hoffman"),
            director = "Colin Levy",
            writer = "Esther Wouda",
            status = "Released",
            atmosphereTag = "Epic & Emotional",
            endingStyle = "Bittersweet",
            pacing = "Cinematic",
            isPlayableBuiltIn = true,
            soundtrackNote = "Orchestral score by Jan Morgenstern",
            chapters = listOf(
                SceneChapter("Prologue: The Peak", 0L),
                SceneChapter("The Hatchling", 150_000L),
                SceneChapter("Desert Crossing", 360_000L),
                SceneChapter("Obsidian Cavern", 620_000L)
            ),
            directSources = listOf(
                StreamSource(
                    id = "sintel_hls",
                    name = "Open Cinema Adaptive HLS",
                    addonName = "CINAR Built-in (CC)",
                    url = "https://d2zihajmogu5jn.cloudfront.net/sintel/master.m3u8",
                    quality = "1080p",
                    format = "HLS",
                    language = "en",
                    stabilityScore = 99,
                    latencyMs = 85,
                    notes = "Adaptive HLS • CloudFront CDN"
                ),
                StreamSource(
                    id = "sintel_backup",
                    name = "Open Cinema Backup HLS",
                    addonName = "CINAR Built-in (CC)",
                    url = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
                    quality = "1080p",
                    format = "HLS",
                    language = "en",
                    stabilityScore = 98,
                    latencyMs = 95,
                    notes = "Mux adaptive backup stream"
                )
            )
        ),
        MediaItem(
            id = "open_tears_of_steel",
            title = "Tears of Steel",
            originalTitle = "Tears of Steel — Sci-Fi Noir",
            synopsis = "In a rain-drenched future Amsterdam, a squad of warriors and scientists attempt to rewrite a pivotal memory inside a neon-lit observatory before mechanical forces breach the perimeter.",
            type = MediaType.MOVIE,
            posterUrl = null,
            backdropUrl = null,
            localBackdropRes = R.drawable.img_hero_noir_1798629629473,
            rating = 8.1,
            year = 2025,
            runtimeMinutes = 12,
            seasonsCount = 1,
            ageRating = "PG-13",
            genres = listOf("Sci-Fi", "Action", "Thriller", "Mystery"),
            country = "Netherlands",
            language = "English",
            cast = listOf("Derek de Lint", "Sergio Hasselbaink", "Vanja Rukavina"),
            director = "Ian Hubert",
            writer = "Ian Hubert",
            status = "Released",
            atmosphereTag = "Dark Noir & Tense",
            endingStyle = "Bittersweet Twist",
            pacing = "Fast-paced",
            isPlayableBuiltIn = true,
            soundtrackNote = "Synth-orchestral theme by Joram Letwory",
            chapters = listOf(
                SceneChapter("Rooftop Breach", 0L),
                SceneChapter("Memory Bridge", 210_000L),
                SceneChapter("The Final Signal", 480_000L)
            ),
            directSources = listOf(
                StreamSource(
                    id = "tos_hls",
                    name = "Open Cinema Adaptive HLS",
                    addonName = "CINAR Built-in (CC)",
                    url = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8",
                    quality = "1080p",
                    format = "HLS",
                    language = "en",
                    stabilityScore = 98,
                    latencyMs = 95,
                    notes = "Primary Sci-Fi adaptive HLS stream"
                ),
                StreamSource(
                    id = "tos_backup",
                    name = "Open Cinema Backup HLS",
                    addonName = "CINAR Built-in (CC)",
                    url = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
                    quality = "720p",
                    format = "HLS",
                    language = "en",
                    stabilityScore = 97,
                    latencyMs = 110,
                    notes = "Adaptive HLS fallback"
                )
            )
        ),
        MediaItem(
            id = "open_big_buck_bunny",
            title = "Big Buck Bunny",
            originalTitle = "Big Buck Bunny — Animated Short",
            synopsis = "A gentle forest giant decides to turn the tables with clever, slapstick engineering when three mischievous woodland bullies ruin a peaceful spring morning.",
            type = MediaType.CARTOON,
            posterUrl = null,
            backdropUrl = null,
            localBackdropRes = R.drawable.img_hero_anime_1798629629679,
            rating = 7.9,
            year = 2024,
            runtimeMinutes = 10,
            seasonsCount = 1,
            ageRating = "G",
            genres = listOf("Animation", "Comedy", "Family"),
            country = "Netherlands",
            language = "Universal",
            director = "Sacha Goedegebure",
            writer = "Sacha Goedegebure",
            status = "Released",
            atmosphereTag = "Warm & Playful",
            endingStyle = "Feel-good",
            pacing = "Brisk",
            isPlayableBuiltIn = true,
            chapters = listOf(
                SceneChapter("Morning Meadow", 0L),
                SceneChapter("The Pranksters", 160_000L),
                SceneChapter("Forest Revenge", 340_000L)
            ),
            directSources = listOf(
                StreamSource(
                    id = "bbb_hls",
                    name = "Open Cinema Adaptive HLS",
                    addonName = "CINAR Built-in (CC)",
                    url = "https://cdn.theoplayer.com/video/big_buck_bunny/big_buck_bunny.m3u8",
                    quality = "1080p",
                    format = "HLS",
                    language = "Universal",
                    stabilityScore = 99,
                    latencyMs = 80,
                    notes = "Ultra-stable adaptive HLS stream"
                ),
                StreamSource(
                    id = "bbb_mux_backup",
                    name = "Open Cinema Mux Backup HLS",
                    addonName = "CINAR Built-in (CC)",
                    url = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
                    quality = "720p",
                    format = "HLS",
                    language = "Universal",
                    stabilityScore = 98,
                    latencyMs = 90,
                    notes = "Mux backup adaptive stream"
                )
            )
        ),
        MediaItem(
            id = "open_elephants_dream",
            title = "Elephants Dream",
            originalTitle = "Elephants Dream — Surreal Anthology",
            synopsis = "Two travelers wander inside a vast mechanical labyrinth whose shifting steel architecture reflects their contrasting memories, doubts, and hidden fears.",
            type = MediaType.DOCUMENTARY,
            posterUrl = null,
            backdropUrl = null,
            localBackdropRes = R.drawable.img_cinema_empty_1798629629943,
            rating = 7.7,
            year = 2023,
            runtimeMinutes = 11,
            seasonsCount = 1,
            ageRating = "PG",
            genres = listOf("Mystery", "Sci-Fi", "Animation"),
            country = "Netherlands",
            language = "English",
            director = "Bassam Kurdali",
            status = "Released",
            atmosphereTag = "Surreal & Atmospheric",
            endingStyle = "Open Ending",
            pacing = "Contemplative",
            isPlayableBuiltIn = true,
            directSources = listOf(
                StreamSource(
                    id = "ed_hls",
                    name = "Open Cinema Adaptive HLS",
                    addonName = "CINAR Built-in (CC)",
                    url = "https://d2zihajmogu5jn.cloudfront.net/elephantsdream/hls/ed_hd.m3u8",
                    quality = "1080p",
                    format = "HLS",
                    language = "en",
                    stabilityScore = 98,
                    latencyMs = 95,
                    notes = "CloudFront adaptive HLS with captions"
                ),
                StreamSource(
                    id = "ed_backup",
                    name = "Open Cinema Backup HLS",
                    addonName = "CINAR Built-in (CC)",
                    url = "https://cdn.theoplayer.com/video/elephants-dream/playlist.m3u8",
                    quality = "720p",
                    format = "HLS",
                    language = "en",
                    stabilityScore = 96,
                    latencyMs = 115,
                    notes = "Backup HLS stream"
                )
            )
        )
    )

    val curatedStudios: List<StudioTile> = listOf(
        StudioTile("netflix", "Netflix", 213, 0xFFE50914, "أعمال أصلية عالمية", "Global Originals"),
        StudioTile("hbo", "HBO", 49, 0xFFD4AF37, "دراما تلفزيونية فاخرة", "Prestige Drama"),
        StudioTile("appletv", "Apple TV+", 2552, 0xFFE5E7EB, "إنتاجات سينمائية متقنة", "Cinema-grade TV"),
        StudioTile("disney", "Disney+", 2739, 0xFF38BDF8, "عوالم خيالية وعائلية", "Worlds of Wonder"),
        StudioTile("prime", "Prime Video", 1024, 0xFF00A8E1, "إثارة وخيال علمي", "Sci-Fi & Action"),
        StudioTile("fx", "FX", 88, 0xFFDC143C, "مسلسلات جريئة ونوار", "Bold Noir Drama")
    )

    suspend fun loadHomeCatalog(userLibrary: List<LibraryItemEntity>): CatalogSnapshot = coroutineScope {
        val tmdbTrendingDef = async { api.fetchTmdbTrending() }
        val tmdbMoviesDef = async { api.fetchTmdbPopularMovies() }
        val tmdbTopMoviesDef = async { api.fetchTmdbTopRatedMovies() }
        val tmdbTvDef = async { api.fetchTmdbPopularTv() }
        val tmdbTopTvDef = async { api.fetchTmdbTopRatedTv() }
        val tmdbUpcomingDef = async { api.fetchTmdbUpcomingMovies() }
        val tmdbClassicsDef = async { api.fetchTmdbClassics() }
        val tmdbPeopleDef = async { api.fetchTmdbTrendingPeople() }
        val showsDef = async { api.fetchPopularShows() }
        val topAnimeDef = async { api.fetchTopAnime() }
        val seasonalAnimeDef = async { api.fetchSeasonalAnime() }
        val calendarDef = async { api.fetchScheduleCalendar() }

        val tmdbTrending = tmdbTrendingDef.await()
        val tmdbMovies = tmdbMoviesDef.await()
        val tmdbTopMovies = tmdbTopMoviesDef.await()
        val tmdbTv = tmdbTvDef.await()
        val tmdbTopTv = tmdbTopTvDef.await()
        val tmdbUpcoming = tmdbUpcomingDef.await()
        val tmdbClassics = tmdbClassicsDef.await()
        val tmdbPeople = tmdbPeopleDef.await()
        val rawShows = showsDef.await()
        val rawTopAnime = topAnimeDef.await()
        val rawSeasonalAnime = seasonalAnimeDef.await()
        val calendar = calendarDef.await()

        val genrePrefs = buildGenrePreferenceWeights(userLibrary)
        val isTmdbActive = tmdbTrending.isNotEmpty() || tmdbMovies.isNotEmpty() || tmdbTv.isNotEmpty()

        val enrichedMovies = tmdbMovies.map { attachSmartMatch(it, genrePrefs) }
        val enrichedTopMovies = (tmdbTopMovies.ifEmpty { tmdbMovies.sortedByDescending { it.rating } })
            .map { attachSmartMatch(it, genrePrefs) }
        val enrichedTopSeries = (tmdbTopTv.ifEmpty { (tmdbTv + rawShows).sortedByDescending { it.rating } })
            .map { attachSmartMatch(it, genrePrefs) }
        val enrichedUpcoming = tmdbUpcoming.map { attachSmartMatch(it, genrePrefs) }
        val enrichedClassics = tmdbClassics.map { attachSmartMatch(it, genrePrefs) }
        val enrichedTrending = (tmdbTrending + tmdbTv + rawShows)
            .distinctBy { it.id }
            .map { attachSmartMatch(it, genrePrefs) }
        val enrichedAnime = rawTopAnime.map { attachSmartMatch(it, genrePrefs) }
        val enrichedSeasonal = rawSeasonalAnime.map { attachSmartMatch(it, genrePrefs) }
        val enrichedOpen = openCinemaCatalog.map { attachSmartMatch(it, genrePrefs) }

        val heroItems = buildList {
            if (tmdbTrending.isNotEmpty()) {
                addAll(tmdbTrending.filter { !it.backdropUrl.isNullOrBlank() }.take(5).map { attachSmartMatch(it, genrePrefs) })
            }
            addAll(enrichedOpen.take(2))
            if (size < 6) addAll(enrichedTrending.take(6 - size))
        }.distinctBy { it.id }

        val hiddenGems = (enrichedMovies + enrichedTrending + enrichedAnime)
            .filter { it.rating in 7.6..8.9 && it.year <= 2023 }
            .distinctBy { it.id }
            .take(12)

        val collections = listOf(
            CinarCollection(
                id = "col_scifi",
                titleAr = "روائع الخيال العلمي",
                titleEn = "Best Sci-Fi Worlds",
                subtitleAr = "عوالم مستقبلية ومغامرات فضائية مذهلة",
                subtitleEn = "Mind-bending cosmic futures",
                accentHex = 0xFFD4AF37,
                items = (enrichedMovies + enrichedOpen + enrichedTrending).filter {
                    it.genres.any { g -> g.contains("Sci", true) || g.contains("خيال", true) }
                }.distinctBy { it.id }.take(12)
            ),
            CinarCollection(
                id = "col_mystery",
                titleAr = "الغموض والتشويق",
                titleEn = "Top Mystery & Suspense",
                subtitleAr = "حبكات ذكية ونهايات غير متوقعة",
                subtitleEn = "Twisty investigations & late-night tension",
                accentHex = 0xFFDC143C,
                items = (enrichedMovies + enrichedTrending).filter {
                    it.genres.any { g ->
                        g.contains("Mystery", true) || g.contains("Thriller", true) ||
                            g.contains("Crime", true) || g.contains("غموض", true) ||
                            g.contains("إثارة", true) || g.contains("جريمة", true)
                    }
                }.distinctBy { it.id }.take(12)
            ),
            CinarCollection(
                id = "col_anime",
                titleAr = "أعظم الأنميات تقييماً",
                titleEn = "Masterpiece Anime",
                subtitleAr = "أعلى الأعمال تقييماً وحماساً",
                subtitleEn = "Highest-rated series & arcs",
                accentHex = 0xFFE11D48,
                items = enrichedAnime.take(12)
            ),
            CinarCollection(
                id = "col_weekend",
                titleAr = "سهرة سينمائية فاخرة",
                titleEn = "Royal Weekend Picks",
                subtitleAr = "أعمال مختارة للمشاهدة الفورية وجودة عالية",
                subtitleEn = "Instant-play showcases & top picks",
                accentHex = 0xFFF5C518,
                items = (enrichedOpen + enrichedMovies.take(4) + enrichedTrending.take(4)).distinctBy { it.id }
            )
        ).filter { it.items.isNotEmpty() }

        val mergedCalendar = buildList {
            addAll(calendar)
            if (isEmpty() && enrichedUpcoming.isNotEmpty()) {
                enrichedUpcoming.take(10).forEachIndexed { idx, movie ->
                    add(
                        CalendarItem(
                            id = "up_${movie.id}",
                            mediaId = movie.id,
                            title = movie.title,
                            episodeLabel = "عرض قادم • ${movie.year}",
                            airDate = movie.year.toString(),
                            airTime = "قريباً",
                            mediaType = MediaType.MOVIE,
                            posterUrl = movie.posterUrl
                        )
                    )
                }
            }
        }

        CatalogSnapshot(
            heroItems = heroItems,
            trendingShows = enrichedTrending.take(20),
            popularMovies = enrichedMovies.take(18),
            topRatedMovies = enrichedTopMovies.take(10),
            topRatedSeries = enrichedTopSeries.take(10),
            upcomingMovies = enrichedUpcoming.take(15),
            classics = enrichedClassics.take(15),
            people = tmdbPeople,
            studios = curatedStudios,
            topAnime = enrichedAnime.take(18),
            seasonalAnime = enrichedSeasonal.take(15),
            cinemaPicks = enrichedOpen,
            hiddenGems = hiddenGems,
            upcomingCalendar = mergedCalendar,
            collections = collections,
            isLiveLoaded = isTmdbActive || rawShows.isNotEmpty() || rawTopAnime.isNotEmpty(),
            isTmdbActive = isTmdbActive
        )
    }

    suspend fun searchAll(query: String, userLibrary: List<LibraryItemEntity>): List<MediaItem> = coroutineScope {
        if (query.isBlank()) return@coroutineScope openCinemaCatalog
        val tmdbDef = async { api.searchTmdbMulti(query) }
        val tvDef = async { api.searchTvMaze(query) }
        val animeDef = async { api.searchAnime(query) }
        val localMatches = openCinemaCatalog.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.synopsis.contains(query, ignoreCase = true) ||
                it.genres.any { g -> g.contains(query, ignoreCase = true) }
        }
        val genrePrefs = buildGenrePreferenceWeights(userLibrary)
        (tmdbDef.await() + localMatches + tvDef.await() + animeDef.await())
            .distinctBy { it.id }
            .map { attachSmartMatch(it, genrePrefs) }
            .sortedByDescending { it.rating }
    }

    suspend fun loadEpisodesFor(item: MediaItem): List<Episode> {
        return when {
            item.tmdbId != null && item.type != MediaType.MOVIE -> api.fetchTmdbTvEpisodes(item.tmdbId, 1)
            item.tvMazeId != null -> api.fetchTvMazeEpisodes(item.tvMazeId)
            item.malId != null -> api.fetchAnimeEpisodes(item.malId)
            else -> emptyList()
        }
    }

    suspend fun loadCastFor(item: MediaItem): List<String> {
        return when {
            item.cast.isNotEmpty() -> item.cast
            item.tmdbId != null -> api.fetchTmdbCredits(item.tmdbId, item.type == MediaType.MOVIE)
            item.tvMazeId != null -> api.fetchTvMazeCast(item.tvMazeId)
            else -> emptyList()
        }
    }

    suspend fun loadPersonWorks(personId: Int): List<MediaItem> = api.fetchTmdbPersonWorks(personId)

    suspend fun loadNetworkWorks(networkId: Int): List<MediaItem> = api.fetchTmdbByNetwork(networkId)

    suspend fun resolveImdbId(item: MediaItem): String? {
        if (!item.imdbId.isNullOrBlank()) return item.imdbId
        val tId = item.tmdbId ?: return null
        return api.fetchTmdbExternalImdbId(tId, item.type == MediaType.MOVIE)
    }

    suspend fun resolveSources(
        item: MediaItem,
        enabledAddons: List<AddonEntity>,
        season: Int = 1,
        episode: Int = 1
    ): List<StreamSource> = coroutineScope {
        val sources = mutableListOf<StreamSource>()
        // Built-in verified public streams (always available on Open Cinema titles)
        sources.addAll(item.directSources)

        val resolvedImdbId = resolveImdbId(item)
        val isSeriesLike = item.type == MediaType.SERIES || item.type == MediaType.ANIME || item.type == MediaType.CARTOON
        val lookupId = when {
            !resolvedImdbId.isNullOrBlank() && isSeriesLike -> "$resolvedImdbId:$season:$episode"
            !resolvedImdbId.isNullOrBlank() -> resolvedImdbId
            item.tmdbId != null && isSeriesLike -> "tmdb:${item.tmdbId}:$season:$episode"
            item.tmdbId != null -> "tmdb:${item.tmdbId}"
            else -> item.id
        }
        val addonType = if (item.type == MediaType.MOVIE) "movie" else "series"

        // Query every enabled stream addon in complete isolation so one failure never breaks others
        val deferreds = enabledAddons
            .filter { it.resourcesCsv.contains("stream", ignoreCase = true) || it.resourcesCsv.isBlank() }
            .map { addon ->
                async {
                    runCatching {
                        api.fetchAddonStreams(addon.manifestUrl, addon.name, addonType, lookupId)
                    }.getOrDefault(emptyList())
                }
            }
        deferreds.forEach { sources.addAll(it.await()) }

        // Smart Source ranking: Debrid/direct HTTPS first, then quality/stability/latency
        sources.distinctBy { it.url }
            .sortedWith(
                compareByDescending<StreamSource> { it.isDirect }
                    .thenByDescending { it.isDebridCached }
                    .thenByDescending { it.stabilityScore }
                    .thenBy { it.latencyMs }
            )
    }

    suspend fun resolveAddonSubtitles(
        item: MediaItem,
        enabledAddons: List<AddonEntity>,
        season: Int = 1,
        episode: Int = 1
    ): List<com.example.data.remote.RemoteSubtitleResult> = coroutineScope {
        val resolvedImdbId = resolveImdbId(item) ?: return@coroutineScope emptyList()
        val isSeriesLike = item.type == MediaType.SERIES || item.type == MediaType.ANIME || item.type == MediaType.CARTOON
        val lookupId = if (isSeriesLike) "$resolvedImdbId:$season:$episode" else resolvedImdbId
        val addonType = if (item.type == MediaType.MOVIE) "movie" else "series"

        enabledAddons
            .filter { it.resourcesCsv.contains("subtitles", ignoreCase = true) }
            .map { addon ->
                async {
                    runCatching {
                        api.fetchAddonSubtitles(addon.manifestUrl, addon.name, addonType, lookupId)
                    }.getOrDefault(emptyList())
                }
            }
            .flatMap { it.await() }
    }

    fun filterByMood(items: List<MediaItem>, mood: MoodPreset): List<MediaItem> {
        val keywords = when (mood) {
            MoodPreset.MYSTERY -> listOf("Mystery", "Crime", "Detective", "Thriller")
            MoodPreset.CALM -> listOf("Drama", "Slice of Life", "Romance", "Family", "Music")
            MoodPreset.TENSE -> listOf("Thriller", "Action", "Horror", "Suspense")
            MoodPreset.EPIC -> listOf("Sci-Fi", "Science-Fiction", "Fantasy", "Adventure")
            MoodPreset.NOSTALGIC -> listOf("Comedy", "Family", "Adventure", "Classic")
            MoodPreset.DARK -> listOf("Crime", "Mystery", "Horror", "Psychological", "Thriller")
        }
        val matched = items.filter { item ->
            item.genres.any { g -> keywords.any { k -> g.contains(k, ignoreCase = true) } }
        }
        return if (matched.isNotEmpty()) matched else items.take(10)
    }

    private fun buildGenrePreferenceWeights(library: List<LibraryItemEntity>): Map<String, Int> {
        val weights = mutableMapOf<String, Int>()
        library.forEach { item ->
            val bonus = if (item.listStatus == "FAVORITE") 3 else 1
            item.genresCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.forEach { genre ->
                weights[genre] = (weights[genre] ?: 0) + bonus
            }
        }
        return weights
    }

    private fun attachSmartMatch(item: MediaItem, weights: Map<String, Int>): MediaItem {
        val baseScore = (item.rating * 8.5).toInt().coerceIn(58, 86)
        val matchedGenres = item.genres.filter { (weights[it] ?: 0) > 0 }
        val genreBoost = (matchedGenres.sumOf { weights[it] ?: 0 } * 3).coerceAtMost(13)
        val finalMatch = (baseScore + genreBoost).coerceIn(62, 99)
        val reason = when {
            matchedGenres.isNotEmpty() -> "Matches your taste in ${matchedGenres.take(2).joinToString(" & ")}"
            item.isPlayableBuiltIn -> "Instant HD Open Cinema showcase"
            item.rating >= 8.5 -> "Critically acclaimed ${item.type.labelEn.lowercase()}"
            else -> "Trending ${item.atmosphereTag.lowercase()} pick"
        }
        return item.copy(matchPercent = finalMatch, matchReason = reason)
    }
}
