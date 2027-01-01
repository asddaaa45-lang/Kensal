package com.example

import com.example.core.MediaType
import com.example.data.local.LibraryItemEntity
import com.example.ui.screens.formatBytesReadable
import com.example.ui.screens.isValidAddonManifestUrl
import com.example.ui.screens.isValidCinarSetupCode
import com.example.ui.screens.sortLibraryEntities
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CinarPhaseFEnhancementsTest {

    private fun sampleLib(
        id: String,
        title: String = "Title $id",
        mediaType: String = MediaType.MOVIE.name,
        rating: Double = 8.0,
        year: Int = 2022,
        personalRating: Double? = null,
        updatedAt: Long = 100L
    ) = LibraryItemEntity(
        mediaId = id,
        title = title,
        originalTitle = title,
        mediaType = mediaType,
        posterUrl = null,
        backdropUrl = null,
        rating = rating,
        year = year,
        country = "US",
        genresCsv = "Drama",
        listStatus = "WATCHLIST",
        customListId = null,
        personalRating = personalRating,
        journalNote = "",
        moodTag = "",
        addedAt = updatedAt,
        updatedAt = updatedAt
    )

    @Test
    fun isValidCinarSetupCode_checksPrefixAndLength() {
        assertFalse(isValidCinarSetupCode(""))
        assertFalse(isValidCinarSetupCode("HELLO-123456789012345"))
        assertFalse(isValidCinarSetupCode("CINAR-123"))
        assertTrue(isValidCinarSetupCode("CINAR-ABCDEF1234567890"))
        assertTrue(isValidCinarSetupCode("  cinar-abcdef1234567890  "))
    }

    @Test
    fun isValidAddonManifestUrl_validatesSchemesAndPath() {
        assertFalse(isValidAddonManifestUrl(""))
        assertFalse(isValidAddonManifestUrl("not-a-url"))
        assertTrue(isValidAddonManifestUrl("https://torrentio.strem.fun/manifest.json"))
        assertTrue(isValidAddonManifestUrl("stremio://opensubtitles.strem.io/manifest.json"))
    }

    @Test
    fun formatBytesReadable_formatsAcrossUnits() {
        assertEquals("0 B", formatBytesReadable(-10L))
        assertEquals("512 B", formatBytesReadable(512L))
        assertEquals("2.0 KB", formatBytesReadable(2048L))
        assertEquals("1.5 MB", formatBytesReadable(1_572_864L))
        assertEquals("1.00 GB", formatBytesReadable(1_073_741_824L))
    }

    @Test
    fun sortLibraryEntities_supportsShortestOldestAndRating() {
        val items = listOf(
            sampleLib("series", mediaType = MediaType.SERIES.name, year = 2024, rating = 9.1),
            sampleLib("movie", mediaType = MediaType.MOVIE.name, year = 1999, rating = 7.5),
            sampleLib("anime", mediaType = MediaType.ANIME.name, year = 2018, rating = 8.8)
        )
        assertEquals(listOf("movie", "anime", "series"), sortLibraryEntities(items, "shortest").map { it.mediaId })
        assertEquals(listOf("movie", "anime", "series"), sortLibraryEntities(items, "oldest").map { it.mediaId })
        assertEquals(listOf("series", "anime", "movie"), sortLibraryEntities(items, "rating").map { it.mediaId })
    }
}
