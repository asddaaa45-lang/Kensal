package com.example

import com.example.core.CrewCredit
import com.example.core.FranchiseCollection
import com.example.core.MediaItem
import com.example.core.MediaType
import com.example.ui.components.computeSectionExitFactor
import com.example.ui.screens.computeSpectrumRatings
import com.example.ui.screens.streamQualityRank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CinarPhaseBEnhancementsTest {

    @Test
    fun sectionExitFactor_handlesBoundsAndMidScroll() {
        assertEquals(0f, computeSectionExitFactor(itemOffsetPx = 0, itemSizePx = 400), 0.0001f)
        assertEquals(0f, computeSectionExitFactor(itemOffsetPx = 120, itemSizePx = 400), 0.0001f)
        assertEquals(0f, computeSectionExitFactor(itemOffsetPx = -100, itemSizePx = 0), 0.0001f)
        assertEquals(0.25f, computeSectionExitFactor(itemOffsetPx = -100, itemSizePx = 400), 0.0001f)
        assertEquals(0.5f, computeSectionExitFactor(itemOffsetPx = -200, itemSizePx = 400), 0.0001f)
        assertEquals(1f, computeSectionExitFactor(itemOffsetPx = -900, itemSizePx = 400), 0.0001f)
    }

    @Test
    fun spectrumRatings_includesMalOnlyForAnimeAndStaysNormalized() {
        assertTrue(computeSpectrumRatings(rating = 0.0, isAnime = false).isEmpty())

        val movieEntries = computeSpectrumRatings(rating = 8.6, isAnime = false)
        assertEquals(7, movieEntries.size)
        assertFalse(movieEntries.any { it.sourceKey == "mal" })
        assertTrue(movieEntries.all { it.ratio in 0f..1f })
        assertEquals("IMDb", movieEntries.first().label)
        assertEquals("8.6/10", movieEntries.first().scoreText)

        val animeEntries = computeSpectrumRatings(rating = 9.0, isAnime = true)
        assertEquals(8, animeEntries.size)
        assertTrue(animeEntries.any { it.sourceKey == "mal" })
        assertTrue(animeEntries.all { it.ratio in 0f..1f })
    }

    @Test
    fun streamQualityRank_ordersResolutionsProperly() {
        assertTrue(streamQualityRank("4K HDR") > streamQualityRank("1440p"))
        assertTrue(streamQualityRank("2160p Remux") > streamQualityRank("1080p BluRay"))
        assertTrue(streamQualityRank("1080p") > streamQualityRank("720p WEB-DL"))
        assertTrue(streamQualityRank("720p") > streamQualityRank("SD"))
    }

    @Test
    fun crewAndFranchiseModels_preserveFields() {
        val credit = CrewCredit(key = "director", roleAr = "إخراج", roleEn = "Director", names = listOf("Denis Villeneuve"))
        assertEquals("إخراج", credit.roleAr)
        assertEquals("Denis Villeneuve", credit.names.single())

        val part1 = MediaItem(id = "tmdb_1", title = "Part 1", type = MediaType.MOVIE, year = 2021)
        val part2 = MediaItem(id = "tmdb_2", title = "Part 2", type = MediaType.MOVIE, year = 2024)
        val collection = FranchiseCollection(name = "Dune Collection", parts = listOf(part1, part2))
        assertEquals(2, collection.parts.size)
        assertEquals("Dune Collection", collection.name)
    }
}
