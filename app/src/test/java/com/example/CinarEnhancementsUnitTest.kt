package com.example

import android.app.Application
import com.example.core.AccentSwatch
import com.example.core.BackgroundTheme
import com.example.core.CalendarItem
import com.example.core.CinemaThemePreset
import com.example.core.DisplaySettings
import com.example.core.MediaItem
import com.example.core.MediaType
import com.example.data.local.CinarAppSettings
import com.example.torrent.TorrentAddonManager
import com.example.ui.decodeCompactCloudThemeToken
import com.example.ui.encodeCompactCloudThemeToken
import com.example.ui.screens.LibraryRecapStats
import com.example.ui.screens.computeCalendarCountdownTag
import com.example.ui.screens.filterAndSortSearchItems
import com.example.ui.screens.filterCalendarItems
import com.example.ui.screens.formatWatchReportText
import com.example.ui.screens.matchesSearchLanguage
import com.example.ui.screens.parseIsoDateToEpochDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class CinarEnhancementsUnitTest {

    @Test
    fun addonManager_allowsCachedTorrentSchemeAndRejectsUnsafeSchemes() {
        assertTrue(TorrentAddonManager.isSafePlaybackUrl("cinar-torrent-cached://0123456789abcdef0123456789abcdef01234567"))
        assertTrue(TorrentAddonManager.isSafePlaybackUrl("cinar-torrent://magnet:?xt=urn:btih:0123456789abcdef0123456789abcdef01234567"))
        assertFalse(TorrentAddonManager.isSafePlaybackUrl("javascript:alert(1)"))
    }

    @Test
    fun searchLanguageAndSortFilters_filterAndOrderAccurately() {
        val arabicMovie = MediaItem(
            id = "ar_1",
            title = "الفيل الأزرق",
            originalTitle = "الفيل الأزرق",
            type = MediaType.MOVIE,
            rating = 8.4,
            year = 2019,
            country = "EG",
            genres = listOf("Mystery", "Thriller")
        )
        val japaneseAnime = MediaItem(
            id = "ja_1",
            title = "Dandadan",
            originalTitle = "ダンダダン",
            type = MediaType.ANIME,
            rating = 8.9,
            year = 2024,
            country = "JP",
            genres = listOf("Action", "Anime")
        )
        val englishSeries = MediaItem(
            id = "en_1",
            title = "Severance",
            originalTitle = "Severance",
            type = MediaType.SERIES,
            rating = 9.1,
            year = 2025,
            country = "US",
            genres = listOf("Sci-Fi", "Thriller")
        )
        val pool = listOf(arabicMovie, japaneseAnime, englishSeries)

        assertTrue(matchesSearchLanguage(arabicMovie, "AR"))
        assertFalse(matchesSearchLanguage(englishSeries, "AR"))
        assertTrue(matchesSearchLanguage(japaneseAnime, "JA"))
        assertTrue(matchesSearchLanguage(englishSeries, "EN"))

        val newestAll = filterAndSortSearchItems(
            list = pool,
            filterType = null,
            genreKeywords = emptyList(),
            isMystery = false,
            yearMatch = { true },
            minRating = 8.0,
            languageKey = "ALL",
            sortKey = "NEWEST",
            unwatchedOnly = false,
            watchedIds = emptySet()
        )
        assertEquals(listOf("en_1", "ja_1", "ar_1"), newestAll.map { it.id })

        val topUnwatchedAr = filterAndSortSearchItems(
            list = pool,
            filterType = MediaType.MOVIE,
            genreKeywords = listOf("Mystery"),
            isMystery = true,
            yearMatch = { it >= 2015 },
            minRating = 8.0,
            languageKey = "AR",
            sortKey = "RATING",
            unwatchedOnly = true,
            watchedIds = setOf("en_1")
        )
        assertEquals(listOf("ar_1"), topUnwatchedAr.map { it.id })
    }

    @Test
    fun calendarCountdownAndFilters_computeAccurateBuckets() {
        val baseDay = parseIsoDateToEpochDay("2027-01-10")!!
        assertEquals("اليوم", computeCalendarCountdownTag("2027-01-10", baseDay, isArabic = true))
        assertEquals("Today", computeCalendarCountdownTag("2027-01-10", baseDay, isArabic = false))
        assertEquals("غداً", computeCalendarCountdownTag("2027-01-11", baseDay, isArabic = true))
        assertEquals("Tomorrow", computeCalendarCountdownTag("2027-01-11", baseDay, isArabic = false))
        assertEquals("خلال 4 أيام", computeCalendarCountdownTag("2027-01-14", baseDay, isArabic = true))
        assertEquals("In 4d", computeCalendarCountdownTag("2027-01-14", baseDay, isArabic = false))
        assertEquals("2027-02-01", computeCalendarCountdownTag("2027-02-01", baseDay, isArabic = false))

        val items = listOf(
            CalendarItem("c1", "m1", "Show A", "S01E01", "2027-01-10", "20:00", MediaType.SERIES, null),
            CalendarItem("c2", "m2", "Show B", "S02E03", "2027-01-15", "21:00", MediaType.SERIES, null),
            CalendarItem("c3", "m3", "Show C", "S01E09", "2027-01-25", "22:00", MediaType.ANIME, null)
        )
        assertEquals(listOf("c1"), filterCalendarItems(items, "TODAY", emptySet(), baseDay).map { it.id })
        assertEquals(listOf("c1", "c2"), filterCalendarItems(items, "WEEK", emptySet(), baseDay).map { it.id })
        assertEquals(listOf("c2"), filterCalendarItems(items, "REMINDERS", setOf("c2"), baseDay).map { it.id })
    }

    @Test
    fun watchReportFormatter_rendersBilingualSummaryCleanly() {
        val stats = LibraryRecapStats(
            totalCount = 12,
            watchedCount = 7,
            favoritesCount = 3,
            watchlistCount = 2,
            moviesCount = 6,
            seriesCount = 4,
            animeCount = 2,
            estimatedHours = 28,
            completionPercent = 58,
            avgPersonalRating = 8.75,
            ratedCount = 5,
            notesCount = 3,
            topGenres = listOf("Sci-Fi" to 5, "Drama" to 4),
            topCountries = listOf("US" to 6),
            topYears = listOf(2024 to 4),
            topFormat = "MOVIE"
        )
        val ar = formatWatchReportText(stats, isArabic = true)
        assertTrue(ar.contains("سينار"))
        assertTrue(ar.contains("12"))
        assertTrue(ar.contains("28"))
        assertTrue(ar.contains("8.8/10"))

        val en = formatWatchReportText(stats, isArabic = false)
        assertTrue(en.contains("CINAR Watch Report"))
        assertTrue(en.contains("7 watched"))
        assertTrue(en.contains("Sci-Fi (5)"))
    }

    @Test
    fun cloudThemeToken_roundTripsWithinFirestoreRuleLengthLimit() {
        val settings = CinarAppSettings(
            isArabic = false,
            themePreset = CinemaThemePreset.entries.last(),
            displaySettings = DisplaySettings(
                backgroundTheme = BackgroundTheme.entries.last(),
                accentSwatch = AccentSwatch.entries.last()
            )
        )
        val token = encodeCompactCloudThemeToken(settings)
        assertTrue(token.startsWith("V2:"))
        assertTrue(token.length <= 40)

        val decoded = decodeCompactCloudThemeToken(token)
        assertNotNull(decoded)
        assertEquals(settings.themePreset, decoded!!.preset)
        assertEquals(settings.displaySettings.backgroundTheme, decoded.backgroundTheme)
        assertEquals(settings.displaySettings.accentSwatch, decoded.accentSwatch)
        assertEquals(settings.isArabic, decoded.isArabic)

        assertNull(decodeCompactCloudThemeToken("VIOLET_CYAN"))
        assertNull(decodeCompactCloudThemeToken("V2:999:0:0:1"))
        assertNull(decodeCompactCloudThemeToken(null))
    }
}
