package com.example

import com.example.core.LibraryStatus
import com.example.core.MediaItem
import com.example.core.MediaType
import com.example.data.local.LibraryItemEntity
import com.example.ui.screens.NetworkSortMode
import com.example.ui.screens.computeLibraryRecapStats
import com.example.ui.screens.formatSrtTimestamp
import com.example.ui.screens.parseLibraryBackupJson
import com.example.ui.screens.shiftCueTimestampPreview
import com.example.ui.screens.sortNetworkWorks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CinarPhaseCEnhancementsTest {

    private fun entity(
        id: String,
        type: MediaType,
        status: LibraryStatus,
        year: Int = 2024,
        country: String = "USA",
        genres: String = "Drama,Sci-Fi",
        personalRating: Double? = null,
        note: String = ""
    ) = LibraryItemEntity(
        mediaId = id,
        title = "Title $id",
        originalTitle = "Title $id",
        mediaType = type.name,
        posterUrl = null,
        backdropUrl = null,
        rating = 8.0,
        year = year,
        country = country,
        genresCsv = genres,
        listStatus = status.name,
        customListId = null,
        personalRating = personalRating,
        journalNote = note,
        moodTag = "",
        addedAt = 100L,
        updatedAt = 200L
    )

    @Test
    fun computeLibraryRecapStats_calculatesAccurateCountsHoursAndAverages() {
        val sample = listOf(
            entity("1", MediaType.MOVIE, LibraryStatus.WATCHED, 2023, "USA", "Sci-Fi,Drama", 9.0, "Great cinematography"),
            entity("2", MediaType.SERIES, LibraryStatus.WATCHED, 2024, "Japan", "Drama,Mystery", 8.0, ""),
            entity("3", MediaType.ANIME, LibraryStatus.FAVORITE, 2024, "Japan", "Action,Drama", null, "Watching weekly"),
            entity("4", MediaType.MOVIE, LibraryStatus.WATCHLIST, 2020, "UK", "Crime", null, "")
        )

        val stats = computeLibraryRecapStats(sample)
        assertEquals(4, stats.totalCount)
        assertEquals(2, stats.watchedCount)
        assertEquals(1, stats.favoritesCount)
        assertEquals(1, stats.watchlistCount)
        assertEquals(2, stats.moviesCount)
        assertEquals(1, stats.seriesCount)
        assertEquals(1, stats.animeCount)
        assertEquals(50, stats.completionPercent)
        assertEquals(6, stats.estimatedHours) // round(1.9 + 4.5) = 6
        assertNotNull(stats.avgPersonalRating)
        assertEquals(8.5, stats.avgPersonalRating!!, 0.001)
        assertEquals(2, stats.ratedCount)
        assertEquals(2, stats.notesCount)
        assertEquals(MediaType.MOVIE.name, stats.topFormat)
        assertEquals("Drama", stats.topGenres.first().first)
        assertEquals(3, stats.topGenres.first().second)
        assertEquals("Japan", stats.topCountries.first().first)
    }

    @Test
    fun parseLibraryBackupJson_parsesValidBackupAndSanitizesBadValues() {
        val validJson = """
            {
              "app": "CINAR",
              "library": [
                {"mediaId": "m1", "title": "Interstellar", "status": "WATCHED", "rating": 9.5, "journal": "Iconic score", "year": 2014},
                {"mediaId": "m2", "title": "Dark", "status": "INVALID_STATUS", "rating": 15.0, "journal": ""}
              ]
            }
        """.trimIndent()

        val result = parseLibraryBackupJson(validJson)
        assertTrue(result.isValidCinarBackup)
        assertEquals(2, result.items.size)
        assertEquals("WATCHED", result.items[0].status)
        assertEquals(9.5, result.items[0].rating, 0.001)
        assertEquals("WATCHLIST", result.items[1].status)
        assertEquals(10.0, result.items[1].rating, 0.001)

        val emptyResult = parseLibraryBackupJson("   ")
        assertFalse(emptyResult.isValidCinarBackup)

        val invalidResult = parseLibraryBackupJson("{not-json}")
        assertFalse(invalidResult.isValidCinarBackup)
    }

    @Test
    fun sortNetworkWorks_supportsUnwatchedFirstAndTitleSorting() {
        val items = listOf(
            MediaItem(id = "a", title = "Zodiac", synopsis = "", rating = 9.0, year = 2007),
            MediaItem(id = "b", title = "Arrival", synopsis = "", rating = 8.2, year = 2016),
            MediaItem(id = "c", title = "Dune", synopsis = "", rating = 8.8, year = 2024)
        )
        val unwatched = sortNetworkWorks(items, NetworkSortMode.UNWATCHED_FIRST, watchedIds = setOf("a"))
        assertEquals(listOf("c", "b", "a"), unwatched.map { it.id })

        val byTitle = sortNetworkWorks(items, NetworkSortMode.TITLE, watchedIds = emptySet())
        assertEquals(listOf("Arrival", "Dune", "Zodiac"), byTitle.map { it.title })
    }

    @Test
    fun subtitleTimestampHelpers_formatAndClampCorrectly() {
        assertEquals("00:01:12,400", formatSrtTimestamp(72_400L))
        val (from, to) = shiftCueTimestampPreview(72_400L, 500L)
        assertEquals("00:01:12,400", from)
        assertEquals("00:01:12,900", to)

        val (_, clamped) = shiftCueTimestampPreview(300L, -1000L)
        assertEquals("00:00:00,000", clamped)
    }
}
