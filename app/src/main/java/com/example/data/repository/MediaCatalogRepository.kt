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
    val animeMovies: List<MediaItem> = emptyList(),
    val cinemaPicks: List<MediaItem>,
    val hiddenGems: List<MediaItem>,
    val upcomingCalendar: List<CalendarItem>,
    val collections: List<CinarCollection>,
    val studioPreviewPosters: Map<String, List<String>> = emptyMap(),
    val isLiveLoaded: Boolean,
    val isTmdbActive: Boolean = false
)

class MediaCatalogRepository(
    private val api: MediaApiServices
) {
    /**
     * Strictly real catalog mode: zero invented/demo titles or AI-generated poster fallbacks.
     * All movies, series, and anime come exclusively from live metadata providers.
     */
    val openCinemaCatalog: List<MediaItem> = emptyList()
    private val studioWorksCache = mutableMapOf<String, List<MediaItem>>()

    val curatedStudios: List<StudioTile> = listOf(
        StudioTile(
            id = "netflix",
            name = "Netflix",
            tmdbNetworkId = 213,
            accentHex = 0xFF7A5656,
            taglineAr = "أعمال أصلية عالمية",
            taglineEn = "Global Originals",
            fallbackQueries = listOf("Stranger Things", "Squid Game", "Dark", "Wednesday")
        ),
        StudioTile(
            id = "hbo",
            name = "HBO",
            tmdbNetworkId = 49,
            accentHex = 0xFF9E9A8F,
            taglineAr = "دراما تلفزيونية فاخرة",
            taglineEn = "Prestige Drama",
            fallbackQueries = listOf("The Last of Us", "Succession", "Chernobyl", "House of the Dragon")
        ),
        StudioTile(
            id = "appletv",
            name = "Apple TV+",
            tmdbNetworkId = 2552,
            accentHex = 0xFFD8D5CC,
            taglineAr = "إنتاجات سينمائية متقنة",
            taglineEn = "Cinema-grade TV",
            fallbackQueries = listOf("Severance", "Silo", "Ted Lasso", "Foundation")
        ),
        StudioTile(
            id = "disney",
            name = "Disney+",
            tmdbNetworkId = 2739,
            accentHex = 0xFF6B7C88,
            taglineAr = "عوالم خيالية وعائلية",
            taglineEn = "Worlds of Wonder",
            fallbackQueries = listOf("The Mandalorian", "Andor", "Loki", "Inside Out")
        ),
        StudioTile(
            id = "prime",
            name = "Prime Video",
            tmdbNetworkId = 1024,
            accentHex = 0xFF5D727C,
            taglineAr = "إثارة وخيال علمي",
            taglineEn = "Sci-Fi & Action",
            fallbackQueries = listOf("The Boys", "Fallout", "Invincible", "Reacher")
        ),
        StudioTile(
            id = "fx",
            name = "FX",
            tmdbNetworkId = 88,
            accentHex = 0xFF6E5757,
            taglineAr = "مسلسلات جريئة ونوار",
            taglineEn = "Bold Noir Drama",
            fallbackQueries = listOf("Shogun", "The Bear", "Fargo", "Atlanta")
        ),
        StudioTile(
            id = "a24",
            name = "A24",
            tmdbNetworkId = null,
            accentHex = 0xFFECEAE3,
            taglineAr = "سينما فنية مستقلة",
            taglineEn = "Indie Cinema",
            searchQuery = "A24",
            tmdbCompanyId = 41077,
            fallbackQueries = listOf("Everything Everywhere All at Once", "Past Lives", "Hereditary", "Ex Machina")
        ),
        StudioTile(
            id = "warner",
            name = "Warner Bros",
            tmdbNetworkId = null,
            accentHex = 0xFF9E9A8F,
            taglineAr = "روائع وأضخم الإنتاجات",
            taglineEn = "Blockbuster Icons",
            searchQuery = "Warner Bros",
            tmdbCompanyId = 174,
            fallbackQueries = listOf("The Batman", "Dune", "Inception", "Interstellar")
        ),
        StudioTile(
            id = "paramount",
            name = "Paramount+",
            tmdbNetworkId = 4330,
            accentHex = 0xFF616E7C,
            taglineAr = "مغامرات وسلاسل عالمية",
            taglineEn = "Epic Franchises",
            searchQuery = "Paramount",
            tmdbCompanyId = 4,
            fallbackQueries = listOf("Yellowstone", "Tulsa King", "1883", "Mission Impossible")
        ),
        StudioTile(
            id = "crunchyroll",
            name = "Crunchyroll",
            tmdbNetworkId = null,
            accentHex = 0xFF8C735B,
            taglineAr = "بوابة الأنمي العالمية",
            taglineEn = "Global Anime Hub",
            isAnimeStudio = true,
            searchQuery = "Solo Leveling",
            jikanProducerId = 1468,
            fallbackQueries = listOf("Solo Leveling", "Demon Slayer", "One Piece", "Jujutsu Kaisen")
        ),
        StudioTile(
            id = "mappa",
            name = "MAPPA",
            tmdbNetworkId = null,
            accentHex = 0xFF596352,
            taglineAr = "تحريك أنمي ملحمي",
            taglineEn = "Peak Anime Craft",
            isAnimeStudio = true,
            searchQuery = "Jujutsu Kaisen",
            jikanProducerId = 569,
            fallbackQueries = listOf("Jujutsu Kaisen", "Chainsaw Man", "Attack on Titan", "Vinland Saga")
        ),
        StudioTile(
            id = "ghibli",
            name = "Studio Ghibli",
            tmdbNetworkId = null,
            accentHex = 0xFF4E6856,
            taglineAr = "روائع خالدة وساحرة",
            taglineEn = "Timeless Classics",
            isAnimeStudio = true,
            searchQuery = "Spirited Away",
            jikanProducerId = 21,
            fallbackQueries = listOf("Spirited Away", "Princess Mononoke", "Howl's Moving Castle", "My Neighbor Totoro")
        )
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
        val topAnimeMoviesDef = async { api.fetchTopAnimeMovies() }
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
        val rawTopAnimeMovies = topAnimeMoviesDef.await()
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
        val enrichedAnime = rawTopAnime.filter { !it.posterUrl.isNullOrBlank() }.map { attachSmartMatch(it, genrePrefs) }
        val enrichedAnimeMovies = rawTopAnimeMovies.filter { !it.posterUrl.isNullOrBlank() }.map { attachSmartMatch(it, genrePrefs) }
        val enrichedSeasonal = rawSeasonalAnime.filter { !it.posterUrl.isNullOrBlank() }.map { attachSmartMatch(it, genrePrefs) }

        val realArtworkPool = (enrichedMovies + enrichedTopMovies + enrichedTrending + enrichedAnime + enrichedAnimeMovies)
            .filter { !it.posterUrl.isNullOrBlank() || !it.backdropUrl.isNullOrBlank() }
            .distinctBy { it.id }

        val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        val heroEligible = (tmdbTrending + enrichedTopMovies + enrichedMovies + enrichedTrending + enrichedAnime)
            .distinctBy { it.id }
            .filter { !it.backdropUrl.isNullOrBlank() && it.synopsis.isNotBlank() }
        val releasedFirst = heroEligible.filter { it.year in 1990..currentYear && it.rating >= 6.0 }
        val heroItems = buildList {
            addAll(releasedFirst.take(6).map { attachSmartMatch(it, genrePrefs) })
            if (size < 6) {
                addAll(
                    heroEligible
                        .filter { cand -> none { it.id == cand.id } }
                        .take(6 - size)
                        .map { attachSmartMatch(it, genrePrefs) }
                )
            }
            if (size < 6) {
                addAll(realArtworkPool.filter { cand -> none { it.id == cand.id } }.take(6 - size))
            }
        }.distinctBy { it.id }.take(6)

        val realInstantShowcase = buildList {
            addAll(enrichedTopMovies.filter { !it.backdropUrl.isNullOrBlank() || !it.posterUrl.isNullOrBlank() }.take(6))
            addAll(enrichedMovies.filter { !it.backdropUrl.isNullOrBlank() || !it.posterUrl.isNullOrBlank() }.take(4))
            addAll(enrichedAnime.filter { !it.backdropUrl.isNullOrBlank() || !it.posterUrl.isNullOrBlank() }.take(4))
            addAll(enrichedTrending.filter { !it.backdropUrl.isNullOrBlank() || !it.posterUrl.isNullOrBlank() }.take(4))
        }.distinctBy { it.id }.take(12)

        val hiddenGems = (enrichedMovies + enrichedTrending + enrichedAnime)
            .filter { it.rating in 7.6..8.9 && it.year <= 2023 && !it.posterUrl.isNullOrBlank() }
            .distinctBy { it.id }
            .take(12)

        val collections = listOf(
            CinarCollection(
                id = "col_scifi",
                titleAr = "روائع الخيال العلمي",
                titleEn = "Best Sci-Fi Worlds",
                subtitleAr = "عوالم مستقبلية ومغامرات فضائية مذهلة",
                subtitleEn = "Mind-bending cosmic futures",
                accentHex = 0xFF9E9A8F,
                items = (enrichedMovies + enrichedTrending + enrichedAnime).filter {
                    it.genres.any { g -> g.contains("Sci", true) || g.contains("خيال", true) }
                }.distinctBy { it.id }.take(12)
            ),
            CinarCollection(
                id = "col_mystery",
                titleAr = "الغموض والتشويق",
                titleEn = "Top Mystery & Suspense",
                subtitleAr = "حبكات ذكية ونهايات غير متوقعة",
                subtitleEn = "Twisty investigations & late-night tension",
                accentHex = 0xFF596352,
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
                accentHex = 0xFF6E7866,
                items = enrichedAnime.take(12)
            ),
            CinarCollection(
                id = "col_weekend",
                titleAr = "سهرة سينمائية فاخرة",
                titleEn = "Quiet Luxury Picks",
                subtitleAr = "أعمال حقيقية عالية التقييم لسهرتك",
                subtitleEn = "Top-rated real picks for tonight",
                accentHex = 0xFFDAD6CC,
                items = (enrichedTopMovies.take(6) + enrichedTopSeries.take(6)).distinctBy { it.id }
            )
        ).filter { it.items.isNotEmpty() }

        // Prioritize real upcoming movies & seasonal anime first, then filtered scripted TV episodes (ZERO news/talk shows)
        val mergedCalendar = buildList {
            enrichedUpcoming.filter { !it.posterUrl.isNullOrBlank() }.take(8).forEach { movie ->
                add(
                    CalendarItem(
                        id = "up_mov_${movie.id}",
                        mediaId = movie.id,
                        title = movie.title,
                        episodeLabel = "فيلم قادم • ${movie.year} • ${movie.genres.firstOrNull() ?: "سينما"}",
                        airDate = movie.year.toString(),
                        airTime = "قريباً",
                        mediaType = MediaType.MOVIE,
                        posterUrl = movie.posterUrl
                    )
                )
            }
            enrichedSeasonal.take(6).forEach { anime ->
                add(
                    CalendarItem(
                        id = "up_ani_${anime.id}",
                        mediaId = anime.id,
                        title = anime.title,
                        episodeLabel = "أنمي موسمي • ${anime.year} • ★ ${String.format("%.1f", anime.rating)}",
                        airDate = anime.year.toString(),
                        airTime = "يعرض الآن",
                        mediaType = MediaType.ANIME,
                        posterUrl = anime.posterUrl
                    )
                )
            }
            addAll(calendar.take(6))
        }.distinctBy { it.title.lowercase() }

        // Build instant 0ms studio previews from already-loaded realArtworkPool so Home renders immediately
        val instantStudioPreviews = curatedStudios.associate { studio ->
            val safetyPool = if (studio.isAnimeStudio) enrichedAnime else (enrichedTrending + enrichedMovies)
            val matched = studio.fallbackQueries.flatMap { q ->
                realArtworkPool.filter { it.title.contains(q, true) || it.originalTitle.contains(q, true) }
            }
            val posters = (matched + safetyPool)
                .mapNotNull { it.posterUrl?.takeIf { u -> u.isNotBlank() } }
                .distinct()
                .take(3)
            studio.id to posters
        }

        CatalogSnapshot(
            heroItems = heroItems,
            trendingShows = enrichedTrending.filter { !it.posterUrl.isNullOrBlank() }.take(20),
            popularMovies = enrichedMovies.filter { !it.posterUrl.isNullOrBlank() }.take(18),
            topRatedMovies = enrichedTopMovies.filter { !it.posterUrl.isNullOrBlank() }.take(10),
            topRatedSeries = enrichedTopSeries.filter { !it.posterUrl.isNullOrBlank() }.take(10),
            upcomingMovies = enrichedUpcoming.filter { !it.posterUrl.isNullOrBlank() }.take(15),
            classics = enrichedClassics.filter { !it.posterUrl.isNullOrBlank() }.take(15),
            people = tmdbPeople,
            studios = curatedStudios,
            topAnime = enrichedAnime.take(18),
            seasonalAnime = enrichedSeasonal.take(15),
            animeMovies = enrichedAnimeMovies.take(18),
            cinemaPicks = realInstantShowcase,
            hiddenGems = hiddenGems,
            upcomingCalendar = mergedCalendar,
            collections = collections,
            studioPreviewPosters = instantStudioPreviews,
            isLiveLoaded = isTmdbActive || rawShows.isNotEmpty() || rawTopAnime.isNotEmpty(),
            isTmdbActive = isTmdbActive
        )
    }

    /**
     * Non-blocking background hydration executed AFTER Home already displays posters:
     * 1. Upgrades TMDB posters to Arabic artwork when preferArabicPosters = true.
     * 2. Fetches high-res hero title logos (Arabic first).
     * 3. Hydrates live 3-poster studio collages without blocking initial Home load.
     */
    suspend fun hydrateHomeExtras(
        snapshot: CatalogSnapshot,
        preferArabicPosters: Boolean = true
    ): CatalogSnapshot = coroutineScope {
        suspend fun upgradeArabicList(items: List<MediaItem>, maxCount: Int): List<MediaItem> {
            if (!api.hasTmdbKey() || items.isEmpty()) return items
            val head = items.take(maxCount).map { item ->
                async {
                    val tid = item.tmdbId
                    if (tid != null) {
                        val isMov = item.type == MediaType.MOVIE ||
                            (item.type == MediaType.ANIME && item.seasonsCount == 0)
                        val arPosterDef = async {
                            if (preferArabicPosters) api.fetchTmdbArabicPosterUrl(tid, isMovie = isMov) else null
                        }
                        val logoDef = async { api.fetchTmdbTitleLogo(tid, isMovie = isMov, preferArabic = preferArabicPosters) }
                        val arPoster = arPosterDef.await()
                        val logo = logoDef.await()
                        item.copy(
                            posterUrl = arPoster ?: item.posterUrl,
                            titleLogoUrl = logo ?: item.titleLogoUrl
                        )
                    } else if (item.type == MediaType.ANIME) {
                        val enriched = api.enrichFromTmdbByTitle(
                            query = item.title.ifBlank { item.originalTitle },
                            preferMovie = item.seasonsCount == 0,
                            year = item.year,
                            preferArabic = preferArabicPosters
                        ) ?: return@async item
                        item.copy(
                            tmdbId = item.tmdbId ?: enriched.tmdbId,
                            posterUrl = if (preferArabicPosters) (enriched.arabicPosterUrl ?: item.posterUrl) else item.posterUrl,
                            backdropUrl = item.backdropUrl?.takeIf { it.isNotBlank() && it != item.posterUrl } ?: enriched.backdropUrl,
                            titleLogoUrl = enriched.titleLogoUrl ?: item.titleLogoUrl,
                            trailerUrl = item.trailerUrl ?: enriched.trailerUrls.firstOrNull()
                        )
                    } else {
                        item
                    }
                }
            }.map { it.await() }
            return head + items.drop(maxCount)
        }

        val heroDef = async {
            snapshot.heroItems.map { hero ->
                async {
                    val tid = hero.tmdbId
                    val isMov = hero.type == MediaType.MOVIE ||
                        (hero.type == MediaType.ANIME && hero.seasonsCount == 0)
                    if (tid != null) {
                        val logoDef = async { api.fetchTmdbTitleLogo(tid, isMovie = isMov, preferArabic = preferArabicPosters) }
                        val arPosterDef = async {
                            if (preferArabicPosters) api.fetchTmdbArabicPosterUrl(tid, isMovie = isMov) else null
                        }
                        val logo = logoDef.await()
                        val arPoster = arPosterDef.await()
                        hero.copy(
                            titleLogoUrl = logo ?: hero.titleLogoUrl,
                            posterUrl = arPoster ?: hero.posterUrl
                        )
                    } else {
                        val enriched = api.enrichFromTmdbByTitle(
                            query = hero.title.ifBlank { hero.originalTitle },
                            preferMovie = isMov,
                            year = hero.year,
                            preferArabic = preferArabicPosters
                        ) ?: return@async hero
                        hero.copy(
                            tmdbId = enriched.tmdbId,
                            titleLogoUrl = enriched.titleLogoUrl ?: hero.titleLogoUrl,
                            posterUrl = if (preferArabicPosters) (enriched.arabicPosterUrl ?: hero.posterUrl) else hero.posterUrl,
                            backdropUrl = hero.backdropUrl?.takeIf { it.isNotBlank() && it != hero.posterUrl } ?: enriched.backdropUrl,
                            trailerUrl = hero.trailerUrl ?: enriched.trailerUrls.firstOrNull()
                        )
                    }
                }
            }.map { it.await() }
        }
        val trendingDef = async { upgradeArabicList(snapshot.trendingShows, 20) }
        val popularDef = async { upgradeArabicList(snapshot.popularMovies, 18) }
        val topMovDef = async { upgradeArabicList(snapshot.topRatedMovies, 10) }
        val topSeriesDef = async { upgradeArabicList(snapshot.topRatedSeries, 10) }
        val topAnimeDef = async { upgradeArabicList(snapshot.topAnime, 14) }
        val animeMoviesDef = async { upgradeArabicList(snapshot.animeMovies, 14) }
        val classicsDef = async { upgradeArabicList(snapshot.classics, 15) }
        val upcomingDef = async { upgradeArabicList(snapshot.upcomingMovies, 15) }

        val realArtworkPool = (snapshot.popularMovies + snapshot.trendingShows + snapshot.topAnime + snapshot.animeMovies)
            .filter { !it.posterUrl.isNullOrBlank() || !it.backdropUrl.isNullOrBlank() }
            .distinctBy { it.id }

        val studiosDef = async {
            curatedStudios.map { studio ->
                async {
                    val live = runCatching {
                        when {
                            studio.id == "crunchyroll" ->
                                api.fetchAniListPopularSimulcast(limit = 12)
                            studio.isAnimeStudio ->
                                api.fetchAniListByStudio(studio.name, limit = 12)
                                    .ifEmpty { studio.jikanProducerId?.let { api.fetchAnimeByProducer(it) }.orEmpty() }
                            studio.tmdbNetworkId != null ->
                                api.fetchTmdbByNetwork(studio.tmdbNetworkId)
                            studio.tmdbCompanyId != null ->
                                api.fetchTmdbByCompany(studio.tmdbCompanyId)
                            else -> emptyList()
                        }
                    }.getOrDefault(emptyList())
                    if (live.size >= 4) {
                        studioWorksCache[studio.id] = live.filter { !it.posterUrl.isNullOrBlank() }.distinctBy { it.id }
                    }
                    val livePosters = live.mapNotNull { it.posterUrl }.distinct().take(3)
                    if (livePosters.size >= 3) {
                        studio.id to livePosters
                    } else {
                        val existing = snapshot.studioPreviewPosters[studio.id].orEmpty()
                        val safetyPool = if (studio.isAnimeStudio) snapshot.topAnime else realArtworkPool
                        val merged = (livePosters + existing + safetyPool.mapNotNull { it.posterUrl })
                            .distinct()
                            .take(3)
                        studio.id to merged
                    }
                }
            }.associate { it.await() }
        }

        val hydrated = snapshot.copy(
            heroItems = heroDef.await(),
            trendingShows = trendingDef.await(),
            popularMovies = popularDef.await(),
            topRatedMovies = topMovDef.await(),
            topRatedSeries = topSeriesDef.await(),
            topAnime = topAnimeDef.await(),
            animeMovies = animeMoviesDef.await(),
            classics = classicsDef.await(),
            upcomingMovies = upcomingDef.await(),
            studioPreviewPosters = studiosDef.await()
        )
        // Warm Coil memory/disk cache for rapid zero-jank scrolling on Home
        val warmUrls = buildList {
            hydrated.heroItems.forEach { it.backdropUrl?.let(::add); it.posterUrl?.let(::add); it.titleLogoUrl?.let(::add) }
            hydrated.trendingShows.take(12).forEach { it.posterUrl?.let(::add) }
            hydrated.popularMovies.take(12).forEach { it.posterUrl?.let(::add) }
            hydrated.topAnime.take(10).forEach { it.posterUrl?.let(::add) }
            hydrated.animeMovies.take(10).forEach { it.posterUrl?.let(::add) }
        }
        com.example.core.TmdbImageOptimizer.preloadPosters(warmUrls, targetWidthPx = 342, isBackdrop = false)
        hydrated
    }

    suspend fun enrichItemArtwork(item: MediaItem, preferArabic: Boolean = true): MediaItem {
        if (!api.hasTmdbKey()) return item
        val isMov = item.type == MediaType.MOVIE || (item.type == MediaType.ANIME && item.seasonsCount == 0)
        val enriched = api.enrichFromTmdbByTitle(
            query = item.title.ifBlank { item.originalTitle },
            preferMovie = isMov,
            year = item.year,
            preferArabic = preferArabic,
            existingTmdbId = item.tmdbId
        ) ?: return item
        val safeExistingBackdrop = item.backdropUrl?.takeIf { it.isNotBlank() && it != item.posterUrl }
        return item.copy(
            tmdbId = item.tmdbId ?: enriched.tmdbId,
            titleLogoUrl = enriched.titleLogoUrl ?: item.titleLogoUrl,
            posterUrl = if (preferArabic) (enriched.arabicPosterUrl ?: item.posterUrl) else (item.posterUrl ?: enriched.arabicPosterUrl),
            backdropUrl = enriched.backdropUrl ?: safeExistingBackdrop,
            synopsis = if (preferArabic && item.synopsis.length < 30 && !enriched.arabicSynopsis.isNullOrBlank()) enriched.arabicSynopsis else item.synopsis,
            trailerUrl = item.trailerUrl?.takeIf { it.contains("youtube", true) || it.contains("youtu.be", true) }
                ?: enriched.trailerUrls.firstOrNull()
                ?: item.trailerUrl
        )
    }

    suspend fun fetchTitleLogo(item: MediaItem, preferArabic: Boolean = true): String? {
        val isMov = item.type == MediaType.MOVIE || (item.type == MediaType.ANIME && item.seasonsCount == 0)
        val tid = item.tmdbId
        if (tid != null) {
            return api.fetchTmdbTitleLogo(tid, isMovie = isMov, preferArabic = preferArabic)
        }
        return api.enrichFromTmdbByTitle(
            query = item.title.ifBlank { item.originalTitle },
            preferMovie = isMov,
            year = item.year,
            preferArabic = preferArabic
        )?.titleLogoUrl
    }

    suspend fun searchAll(query: String, userLibrary: List<LibraryItemEntity>): List<MediaItem> = coroutineScope {
        if (query.isBlank()) return@coroutineScope openCinemaCatalog
        val tmdbDef = async { api.searchTmdbMulti(query) }
        val tvDef = async { api.searchTvMaze(query) }
        val animeDef = async { api.searchAnime(query) }
        val localMatches = openCinemaCatalog.filter {
            com.example.core.matchesSmartSearchQuery(it, query)
        }
        val genrePrefs = buildGenrePreferenceWeights(userLibrary)
        (tmdbDef.await() + localMatches + tvDef.await() + animeDef.await())
            .distinctBy { it.id }
            .map { attachSmartMatch(it, genrePrefs) }
            .sortedByDescending { it.rating }
    }

    suspend fun loadEpisodesFor(item: MediaItem): List<Episode> {
        val raw = when {
            item.tmdbId != null && item.type != MediaType.MOVIE -> api.fetchTmdbTvEpisodes(item.tmdbId, 1)
            item.tvMazeId != null -> api.fetchTvMazeEpisodes(item.tvMazeId)
            item.malId != null -> api.fetchAnimeEpisodes(item.malId)
            else -> emptyList()
        }
        val fallbackArt = item.backdropUrl?.takeIf { it.isNotBlank() } ?: item.posterUrl?.takeIf { it.isNotBlank() }
        return raw.map { ep ->
            if (!ep.thumbnailUrl.isNullOrBlank()) ep else ep.copy(thumbnailUrl = fallbackArt)
        }
    }

    suspend fun loadCastFor(item: MediaItem): List<String> {
        return loadCastCreditsFor(item).map { it.name }
    }

    suspend fun loadCastCreditsFor(item: MediaItem): List<PersonCredit> {
        return when {
            item.tmdbId != null -> api.fetchTmdbCreditsDetailed(item.tmdbId, item.type == MediaType.MOVIE)
            item.tvMazeId != null -> api.fetchTvMazeCastDetailed(item.tvMazeId)
            item.cast.isNotEmpty() -> item.cast.mapIndexed { idx, name ->
                PersonCredit(id = -(idx + 1), name = name, roleLabel = "Cast", profileUrl = null)
            }
            else -> emptyList()
        }
    }

    suspend fun loadCrewCreditsFor(item: MediaItem): List<com.example.core.CrewCredit> {
        val live = item.tmdbId?.let { api.fetchTmdbCrewCredits(it, item.type == MediaType.MOVIE) }.orEmpty()
        if (live.isNotEmpty()) return live
        return buildList {
            if (item.director.isNotBlank()) {
                add(com.example.core.CrewCredit("director", "إخراج", "Director", listOf(item.director)))
            }
            if (item.writer.isNotBlank()) {
                add(com.example.core.CrewCredit("writer", "سيناريو", "Writer", listOf(item.writer)))
            }
        }
    }

    suspend fun loadCollectionPartsFor(item: MediaItem): com.example.core.FranchiseCollection? {
        val tid = item.tmdbId ?: return null
        return api.fetchTmdbCollectionParts(tid, item.type == MediaType.MOVIE)
    }

    suspend fun loadPersonWorks(personId: Int): List<MediaItem> = api.fetchTmdbPersonWorks(personId)

    suspend fun loadNetworkWorks(networkId: Int): List<MediaItem> = api.fetchTmdbByNetwork(networkId)

    suspend fun loadStudioWorks(
        studio: StudioTile,
        userLibrary: List<LibraryItemEntity>
    ): List<MediaItem> = coroutineScope {
        val genrePrefs = buildGenrePreferenceWeights(userLibrary)
        studioWorksCache[studio.id]?.takeIf { it.size >= 6 }?.let { cached ->
            return@coroutineScope cached.map { attachSmartMatch(it, genrePrefs) }
        }
        val primary = when {
            studio.id == "crunchyroll" ->
                api.fetchAniListPopularSimulcast(limit = 20)
                    .ifEmpty { studio.jikanProducerId?.let { api.fetchAnimeByProducer(it) }.orEmpty() }
            studio.isAnimeStudio ->
                api.fetchAniListByStudio(studio.name, limit = 20)
                    .ifEmpty { studio.jikanProducerId?.let { api.fetchAnimeByProducer(it) }.orEmpty() }
            studio.tmdbNetworkId != null ->
                api.fetchTmdbByNetwork(studio.tmdbNetworkId)
            studio.tmdbCompanyId != null ->
                api.fetchTmdbByCompany(studio.tmdbCompanyId)
            else -> emptyList()
        }
        if (primary.size >= 6) {
            val cleaned = primary
                .filter { !it.posterUrl.isNullOrBlank() }
                .distinctBy { it.id }
            studioWorksCache[studio.id] = cleaned
            return@coroutineScope cleaned.map { attachSmartMatch(it, genrePrefs) }
        }

        val fallbackItems = mutableListOf<MediaItem>()
        if (studio.isAnimeStudio) {
            // Sequential fallback prevents triggering Jikan HTTP 429 rate limits
            for (q in studio.fallbackQueries) {
                val hits = api.searchAnime(q).take(4)
                fallbackItems.addAll(hits)
                if (fallbackItems.size >= 14) break
            }
        } else {
            val fallbackDefs = studio.fallbackQueries.map { q ->
                async { (api.searchTmdbMulti(q).ifEmpty { api.searchTvMaze(q) }).take(4) }
            }
            fallbackItems.addAll(fallbackDefs.flatMap { it.await() })
        }
        val combined = (primary + fallbackItems)
            .filter { !it.posterUrl.isNullOrBlank() }
            .distinctBy { it.id }
        if (combined.isNotEmpty()) {
            studioWorksCache[studio.id] = combined
            return@coroutineScope combined.map { attachSmartMatch(it, genrePrefs) }
        }

        val safety = if (studio.isAnimeStudio) api.fetchTopAnime() else api.fetchPopularShows().take(16)
        safety.map { attachSmartMatch(it, genrePrefs) }
    }

    suspend fun resolveImdbId(item: MediaItem): String? {
        if (!item.imdbId.isNullOrBlank()) return item.imdbId
        val tId = item.tmdbId
        if (tId != null) {
            return api.fetchTmdbExternalImdbId(tId, item.type == MediaType.MOVIE)
        }
        // Cross-lookup for Jikan anime / TVMaze titles missing direct TMDB IDs so Stremio addons resolve streams
        if (api.hasTmdbKey()) {
            val query = item.originalTitle.ifBlank { item.title }
            val hits = runCatching { api.searchTmdbMulti(query) }.getOrDefault(emptyList())
            val best = hits.firstOrNull { it.tmdbId != null }
            if (best?.tmdbId != null) {
                val resolved = api.fetchTmdbExternalImdbId(best.tmdbId, best.type == MediaType.MOVIE)
                if (!resolved.isNullOrBlank()) return resolved
            }
        }
        return null
    }

    suspend fun resolveTrailerCandidates(item: MediaItem): List<String> = coroutineScope {
        val candidates = linkedSetOf<String>()
        item.trailerUrl?.trim()?.takeIf {
            it.isNotBlank() && (it.contains("youtube", true) || it.contains("youtu.be", true) || it.contains(".mp4", true) || it.contains(".m3u8", true))
        }?.let { candidates.add(it) }

        val tmdbId = item.tmdbId
        if (tmdbId != null) {
            val isMov = item.type == MediaType.MOVIE || (item.type == MediaType.ANIME && item.seasonsCount == 0)
            api.fetchTmdbTrailerUrls(tmdbId, isMov).forEach { candidates.add(it) }
        }
        if (candidates.size < 2 && item.malId != null) {
            runCatching { api.fetchAnimeTrailerUrl(item.malId) }.getOrNull()
                ?.takeIf { it.contains("youtube", true) || it.contains("youtu.be", true) }
                ?.let { candidates.add(it) }
        }
        if (candidates.size < 2 && (item.type == MediaType.ANIME || item.malId != null)) {
            val animeHits = runCatching { api.searchAnime(item.originalTitle.ifBlank { item.title }) }.getOrDefault(emptyList())
            animeHits.mapNotNull { it.trailerUrl?.takeIf { u -> u.contains("youtube", true) || u.contains("youtu.be", true) } }
                .forEach { candidates.add(it) }
        }
        if (candidates.size < 2 && tmdbId == null && api.hasTmdbKey()) {
            val isMov = item.type == MediaType.MOVIE || (item.type == MediaType.ANIME && item.seasonsCount == 0)
            val enriched = runCatching {
                api.enrichFromTmdbByTitle(
                    query = item.title.ifBlank { item.originalTitle },
                    preferMovie = isMov,
                    year = item.year,
                    preferArabic = true
                )
            }.getOrNull()
            enriched?.trailerUrls?.forEach { candidates.add(it) }
        }
        if (candidates.isEmpty()) {
            item.trailerUrl?.trim()?.takeIf { it.startsWith("http") }?.let { candidates.add(it) }
        }
        candidates.toList()
    }

    suspend fun resolveTrailerUrl(item: MediaItem): String? =
        resolveTrailerCandidates(item).firstOrNull()

    suspend fun resolvePlayableTrailerVideoUrl(item: MediaItem): String? {
        val candidates = resolveTrailerCandidates(item)
        for (candidate in candidates.take(3)) {
            val stream = runCatching { api.resolveDirectTrailerStream(candidate) }.getOrNull()
            if (!stream.isNullOrBlank()) return stream
        }
        return null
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

        fun qualityScore(q: String): Int = when {
            q.contains("4K", true) || q.contains("2160", true) -> 4
            q.contains("1440", true) -> 3
            q.contains("1080", true) -> 2
            q.contains("720", true) -> 1
            else -> 0
        }

        // Smart Source ranking: Debrid cached -> Direct HTTPS -> Highest-seeder P2P torrents -> Quality -> Arabic support
        sources.distinctBy { it.url }
            .sortedWith(
                compareByDescending<StreamSource> { it.isDebridCached && it.isDirect }
                    .thenByDescending { it.isDirect }
                    .thenByDescending { it.isDebridCached }
                    .thenByDescending { if (it.isTorrent) it.seeders else Int.MAX_VALUE }
                    .thenByDescending { qualityScore(it.quality) }
                    .thenByDescending { it.hasArabicTrack }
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
            MoodPreset.MYSTERY -> listOf("Mystery", "Crime", "Detective", "Thriller", "غموض", "جريمة")
            MoodPreset.CALM -> listOf("Drama", "Slice of Life", "Romance", "Family", "Music", "دراما", "عائلي", "رومانسي")
            MoodPreset.TENSE -> listOf("Thriller", "Action", "Horror", "Suspense", "إثارة", "أكشن")
            MoodPreset.EPIC -> listOf("Sci-Fi", "Science-Fiction", "Fantasy", "Adventure", "خيال علمي", "فانتازيا", "مغامرة")
            MoodPreset.NOSTALGIC -> listOf("Comedy", "Family", "Adventure", "Classic", "كوميديا", "مغامرة")
            MoodPreset.DARK -> listOf("Crime", "Mystery", "Horror", "Psychological", "Thriller", "جريمة", "غموض", "نوار")
            MoodPreset.CRY -> listOf("Drama", "Romance", "Family", "History", "دراما", "تاريخي", "رومانسي")
            MoodPreset.SCARY -> listOf("Horror", "Thriller", "Mystery", "رعب", "إثارة", "غموض")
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
