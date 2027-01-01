package com.example

import com.example.core.LibraryStatus
import com.example.core.MediaItem
import com.example.core.MediaType
import com.example.core.SkipMarkerState
import com.example.core.StreamSource
import com.example.core.buildCoWatchMatchPrompt
import com.example.core.buildTasteAnalysisPrompt
import com.example.core.computeLibraryQuickStats
import com.example.core.computeRatingsComparison
import com.example.core.computeSkipMarkerState
import com.example.core.computeSourceHealthSummary
import com.example.core.computeUpNextEntries
import com.example.core.filterAndRankSources
import com.example.core.matchesSmartSearchQuery
import com.example.core.normalizeArabicForSearch
import com.example.core.pickBestSourceIndex
import com.example.core.pickComparisonPair
import com.example.core.pickDailySurprise
import com.example.core.rankForYouMedia
import com.example.core.sortFranchiseWatchOrder
import com.example.data.local.LibraryItemEntity
import com.example.data.local.WatchProgressEntity
import com.example.data.repository.CommunityReviewModel
import com.example.core.CalendarItem
import com.example.ui.components.buildYouTubeTrailerUrls
import com.example.ui.components.extractYouTubeVideoId
import com.example.ui.screens.filterCalendarItems
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CinarDiscoveryHelpersTest {

    @Test
    fun skipMarkerDetectsIntroAndOutroForEpisodicContent() {
        assertEquals(
            SkipMarkerState.INTRO,
            computeSkipMarkerState(
                positionMs = 45_000L,
                durationMs = 1_440_000L,
                isEpisodic = true,
                hasNextEpisode = true,
                introEnabled = true,
                outroEnabled = true
            )
        )
        assertEquals(
            SkipMarkerState.OUTRO,
            computeSkipMarkerState(
                positionMs = 1_380_000L,
                durationMs = 1_440_000L,
                isEpisodic = true,
                hasNextEpisode = true,
                introEnabled = true,
                outroEnabled = true
            )
        )
        assertEquals(
            SkipMarkerState.NONE,
            computeSkipMarkerState(
                positionMs = 45_000L,
                durationMs = 1_440_000L,
                isEpisodic = false,
                hasNextEpisode = false,
                introEnabled = true,
                outroEnabled = true
            )
        )
    }

    @Test
    fun rankForYouMediaPrioritizesFollowedCreatorsAndExcludesLibrary() {
        val watched = MediaItem(id = "watched", title = "Already Watched", genres = listOf("Sci-Fi"), rating = 9.0)
        val nolanFilm = MediaItem(
            id = "nolan",
            title = "Inception",
            type = MediaType.MOVIE,
            genres = listOf("Sci-Fi"),
            director = "Christopher Nolan",
            rating = 8.8
        )
        val genericFilm = MediaItem(
            id = "other",
            title = "Other Film",
            type = MediaType.MOVIE,
            genres = listOf("Comedy"),
            director = "Someone Else",
            rating = 8.9
        )
        val library = listOf(
            LibraryItemEntity(
                mediaId = "watched",
                title = "Already Watched",
                originalTitle = "Already Watched",
                mediaType = "MOVIE",
                posterUrl = null,
                backdropUrl = null,
                year = 2020,
                rating = 9.0,
                genresCsv = "Sci-Fi",
                country = "US",
                listStatus = LibraryStatus.FAVORITE.name,
                customListId = null,
                personalRating = 9.0,
                journalNote = "",
                moodTag = "",
                addedAt = 0L,
                updatedAt = 0L
            )
        )

        val ranked = rankForYouMedia(
            pool = listOf(watched, genericFilm, nolanFilm),
            libraryItems = library,
            followedPeople = setOf("Christopher Nolan"),
            favoriteGenres = listOf("Sci-Fi"),
            limit = 5
        )
        assertFalse(ranked.any { it.id == "watched" })
        assertEquals("nolan", ranked.first().id)
    }

    @Test
    fun ratingsComparisonComputesAverageAndDelta() {
        val reviews = listOf(
            CommunityReviewModel(id = "r1", rating = 9.0, content = "Great"),
            CommunityReviewModel(id = "r2", rating = 8.0, content = "Solid")
        )
        val summary = computeRatingsComparison(globalRating = 7.5, reviews = reviews, personalRating = 9.0)
        assertEquals(8.5, summary.communityAvg ?: 0.0, 0.001)
        assertEquals(1.0, summary.delta ?: 0.0, 0.001)
        assertEquals(2, summary.communityCount)
    }

    @Test
    fun aiPromptsIncludeLibraryAndPartnerTaste() {
        val lib = listOf(
            LibraryItemEntity(
                mediaId = "m1",
                title = "Arrival",
                originalTitle = "Arrival",
                mediaType = "MOVIE",
                posterUrl = null,
                backdropUrl = null,
                year = 2016,
                rating = 8.0,
                genresCsv = "Sci-Fi,Drama",
                country = "US",
                listStatus = LibraryStatus.FAVORITE.name,
                customListId = null,
                personalRating = 8.5,
                journalNote = "",
                moodTag = "",
                addedAt = 0L,
                updatedAt = 0L
            )
        )
        val tastePrompt = buildTasteAnalysisPrompt(lib, setOf("Denis Villeneuve"), listOf("Sci-Fi"), isArabic = false)
        assertTrue(tastePrompt.contains("Arrival"))
        assertTrue(tastePrompt.contains("Denis Villeneuve"))

        val coWatchPrompt = buildCoWatchMatchPrompt(lib, "mystery thriller", isArabic = false)
        assertTrue(coWatchPrompt.contains("mystery thriller"))
        assertTrue(coWatchPrompt.contains("Sci-Fi"))
    }

    @Test
    fun upNextEntriesSuggestNextEpisodeAndSkipFinishedMovies() {
        val progress = listOf(
            WatchProgressEntity(
                mediaId = "s1",
                title = "Severance",
                posterUrl = null,
                mediaType = MediaType.SERIES.name,
                positionMs = 950L,
                durationMs = 1000L,
                season = 1,
                episode = 3,
                sourceName = "Direct",
                sourceUrl = "https://example.com/s1.m3u8",
                playbackSpeed = 1f,
                audioDelayMs = 0L,
                updatedAt = 200L
            ),
            WatchProgressEntity(
                mediaId = "m1",
                title = "Finished Movie",
                posterUrl = null,
                mediaType = MediaType.MOVIE.name,
                positionMs = 980L,
                durationMs = 1000L,
                season = 0,
                episode = 0,
                sourceName = "Direct",
                sourceUrl = "https://example.com/m1.m3u8",
                playbackSpeed = 1f,
                audioDelayMs = 0L,
                updatedAt = 300L
            )
        )
        val entries = computeUpNextEntries(progress)
        assertEquals(1, entries.size)
        assertEquals("s1", entries.first().mediaId)
        assertTrue(entries.first().isEpisodeFinished)
        assertEquals(4, entries.first().nextEpisodeSuggestion)
    }

    @Test
    fun sourceHealthSummaryAndFilterRankWorkDeterministically() {
        val sources = listOf(
            StreamSource(
                id = "a", name = "Direct 1080", addonName = "Built-in", url = "u1",
                quality = "1080p", stabilityScore = 90, latencyMs = 150,
                isTorrent = false, isDebridCached = false, hasArabicTrack = true
            ),
            StreamSource(
                id = "b", name = "Debrid 4K", addonName = "Torrentio", url = "u2",
                quality = "4K", stabilityScore = 96, latencyMs = 80,
                isTorrent = false, isDebridCached = true, hasArabicTrack = false
            ),
            StreamSource(
                id = "c", name = "P2P 1080", addonName = "Torrentio", url = "u3",
                quality = "1080p", stabilityScore = 70, latencyMs = 400,
                isTorrent = true, isDebridCached = false, seeders = 120
            )
        )
        val summary = computeSourceHealthSummary(sources)
        assertEquals(3, summary.totalCount)
        assertEquals(1, summary.directCount)
        assertEquals(1, summary.debridCount)
        assertEquals(1, summary.p2pCount)
        assertEquals(1, summary.arabicTrackCount)
        assertEquals(80, summary.fastestLatencyMs)

        val arabicOnly = filterAndRankSources(sources, tierFilter = "AR", providerFilter = "ALL", sortMode = "BEST", builtInLabel = "Built-in")
        assertEquals(1, arabicOnly.size)
        assertEquals("a", arabicOnly.first().value.id)

        val fastestFirst = filterAndRankSources(sources, tierFilter = "ALL", providerFilter = "ALL", sortMode = "FASTEST", builtInLabel = "Built-in")
        assertEquals("b", fastestFirst.first().value.id)
    }

    @Test
    fun trailerUrlBuilderHandlesYoutubeFormatsAndAnimeFallback() {
        assertEquals("dQw4w9WgXcQ", extractYouTubeVideoId("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", extractYouTubeVideoId("https://youtu.be/dQw4w9WgXcQ?t=12"))
        assertEquals("dQw4w9WgXcQ", extractYouTubeVideoId("https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", extractYouTubeVideoId("dQw4w9WgXcQ"))

        val direct = buildYouTubeTrailerUrls("https://youtu.be/AbCdEfGhIjK", "Attack on Titan")
        assertEquals("vnd.youtube:AbCdEfGhIjK", direct.appUri)
        assertEquals("https://www.youtube.com/watch?v=AbCdEfGhIjK", direct.webUrl)

        val fallback = buildYouTubeTrailerUrls(null, "Solo Leveling", "俺だけレベルアップな件")
        assertTrue(fallback.webUrl.contains("youtube.com/results?search_query="))
        assertTrue(fallback.webUrl.contains("official+trailer"))
    }

    @Test
    fun arabicNormalizationAndFranchiseWatchOrderWorkCleanly() {
        assertEquals("هجوم العمالقه", normalizeArabicForSearch("هُجُومِ الْعَمَالِقَةِ"))
        assertEquals("اكشن", normalizeArabicForSearch("أكْشن"))
        val anime = MediaItem(
            id = "aot",
            title = "هجوم العمالقة",
            originalTitle = "Attack on Titan",
            director = "Tetsurō Araki",
            genres = listOf("أكشن", "دراما"),
            year = 2013
        )
        assertTrue(matchesSmartSearchQuery(anime, "هجوم العمالقه"))
        assertTrue(matchesSmartSearchQuery(anime, "اكشن"))
        assertTrue(matchesSmartSearchQuery(anime, "attack on titan"))

        val part2 = MediaItem(id = "p2", title = "Part 2", year = 2022)
        val part1 = MediaItem(id = "p1", title = "Part 1", year = 2019)
        val unknown = MediaItem(id = "pu", title = "Special", year = 0)
        val ordered = sortFranchiseWatchOrder(listOf(part2, unknown, part1, part2))
        assertEquals(listOf("p1", "p2", "pu"), ordered.map { it.id })
    }

    @Test
    fun libraryStatsSurpriseCompareAndBestSourcePickerWork() {
        val lib = listOf(
            LibraryItemEntity(
                mediaId = "a", title = "A", originalTitle = "A", mediaType = "ANIME",
                posterUrl = null, backdropUrl = null, year = 2024, rating = 9.0,
                genresCsv = "Action,Fantasy", country = "JP", listStatus = LibraryStatus.FAVORITE.name,
                customListId = null, personalRating = 9.0, journalNote = "", moodTag = "",
                addedAt = 0L, updatedAt = 0L
            ),
            LibraryItemEntity(
                mediaId = "b", title = "B", originalTitle = "B", mediaType = "MOVIE",
                posterUrl = null, backdropUrl = null, year = 2023, rating = 8.0,
                genresCsv = "Action,Drama", country = "US", listStatus = LibraryStatus.WATCHED.name,
                customListId = null, personalRating = 8.0, journalNote = "", moodTag = "",
                addedAt = 0L, updatedAt = 0L
            )
        )
        val prog = listOf(
            WatchProgressEntity(
                mediaId = "a", title = "A", posterUrl = null, mediaType = "ANIME",
                positionMs = 3_600_000L, durationMs = 7_200_000L, season = 1, episode = 1,
                sourceName = "Direct", sourceUrl = "u", playbackSpeed = 1f, audioDelayMs = 0L, updatedAt = 1L
            )
        )
        val stats = computeLibraryQuickStats(lib, prog)
        assertEquals(2, stats.totalSaved)
        assertEquals(1, stats.favoritesCount)
        assertEquals(1, stats.completedCount)
        assertEquals(8.5, stats.avgPersonalRating ?: 0.0, 0.001)
        assertEquals(1.0, stats.watchedHours, 0.001)
        assertEquals("Action", stats.topGenre)

        val pool = listOf(
            MediaItem(id = "x", title = "X", rating = 9.2, posterUrl = "https://img/x.jpg"),
            MediaItem(id = "y", title = "Y", rating = 8.8, posterUrl = "https://img/y.jpg"),
            MediaItem(id = "z", title = "Z", rating = 8.5, posterUrl = "https://img/z.jpg")
        )
        val surprise = pickDailySurprise(pool, 42)
        assertTrue(surprise != null)
        val pair = pickComparisonPair(pool, 5)
        assertTrue(pair != null && pair.first.id != pair.second.id)

        val sources = listOf(
            StreamSource(id = "p2p", name = "P2P", addonName = "T", url = "u1", quality = "1080p", isTorrent = true, seeders = 40),
            StreamSource(id = "ar4k", name = "Direct 4K AR", addonName = "D", url = "u2", quality = "4K", isTorrent = false, stabilityScore = 95, hasArabicTrack = true)
        )
        assertEquals(1, pickBestSourceIndex(sources, preferArabic = true))
    }

    @Test
    fun calendarFilterSeparatesAnimeSeriesAndReminders() {
        val items = listOf(
            CalendarItem(id = "a1", mediaId = "m1", title = "Frieren", episodeLabel = "E12", airDate = "2027-01-02", airTime = "21:00", mediaType = MediaType.ANIME, posterUrl = null),
            CalendarItem(id = "s1", mediaId = "m2", title = "Severance", episodeLabel = "E4", airDate = "2027-01-03", airTime = "22:00", mediaType = MediaType.SERIES, posterUrl = null)
        )
        assertEquals(listOf("a1"), filterCalendarItems(items, "ANIME", emptySet(), 20819L).map { it.id })
        assertEquals(listOf("s1"), filterCalendarItems(items, "SERIES", emptySet(), 20819L).map { it.id })
        assertEquals(listOf("a1"), filterCalendarItems(items, "REMINDERS", setOf("a1"), 20819L).map { it.id })
    }
}
