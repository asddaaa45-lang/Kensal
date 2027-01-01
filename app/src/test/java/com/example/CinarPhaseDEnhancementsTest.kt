package com.example

import com.example.core.MediaItem
import com.example.core.MediaType
import com.example.data.local.AddonEntity
import com.example.ui.screens.analyzeAddonsHealth
import com.example.ui.screens.isSafeForKidsProfile
import com.example.ui.screens.matchesDecadeKey
import com.example.ui.screens.pickDailyEditorialTitle
import com.example.ui.screens.scoreDuoMoodMatches
import com.example.ui.screens.verifyProfilePin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CinarPhaseDEnhancementsTest {

    private fun sampleItem(
        id: String,
        year: Int = 2023,
        rating: Double = 8.0,
        matchPercent: Int = 85,
        ageRating: String = "PG-13",
        genres: List<String> = listOf("Drama")
    ) = MediaItem(
        id = id,
        title = "Title $id",
        originalTitle = "Original $id",
        type = MediaType.MOVIE,
        year = year,
        rating = rating,
        matchPercent = matchPercent,
        ageRating = ageRating,
        genres = genres
    )

    @Test
    fun isSafeForKidsProfile_blocksAdultRatingsAndGenres() {
        assertTrue(isSafeForKidsProfile(sampleItem("1", ageRating = "PG", genres = listOf("Animation", "Family"))))
        assertTrue(isSafeForKidsProfile(sampleItem("2", ageRating = "PG-13", genres = listOf("Adventure"))))
        assertFalse(isSafeForKidsProfile(sampleItem("3", ageRating = "R", genres = listOf("Drama"))))
        assertFalse(isSafeForKidsProfile(sampleItem("4", ageRating = "TV-MA", genres = listOf("Crime"))))
        assertFalse(isSafeForKidsProfile(sampleItem("5", ageRating = "18+", genres = listOf("Thriller"))))
        assertFalse(isSafeForKidsProfile(sampleItem("6", ageRating = "PG-13", genres = listOf("Anime", "Ecchi"))))
    }

    @Test
    fun verifyProfilePin_handlesBlankAndTrimmedValues() {
        assertTrue(verifyProfilePin("", ""))
        assertTrue(verifyProfilePin("   ", "1234"))
        assertTrue(verifyProfilePin("4821", "4821"))
        assertTrue(verifyProfilePin("4821", " 4821 "))
        assertFalse(verifyProfilePin("4821", "1111"))
        assertFalse(verifyProfilePin("4821", ""))
    }

    private fun sampleAddon(
        id: String,
        name: String,
        manifestUrl: String,
        enabled: Boolean,
        latencyMs: Int
    ) = AddonEntity(
        id = id,
        manifestUrl = manifestUrl,
        name = name,
        version = "1.0.0",
        description = "Test addon",
        typesCsv = "movie,series",
        resourcesCsv = "stream",
        priority = 1,
        enabled = enabled,
        lastStatus = "Healthy",
        latencyMs = latencyMs,
        errorLog = "",
        developerInfo = "",
        permissionsCsv = "",
        versionHistoryCsv = "1.0.0",
        installedAt = 0L
    )

    @Test
    fun analyzeAddonsHealth_detectsDuplicatesAndAveragesLatency() {
        val addons = listOf(
            sampleAddon(
                id = "a1",
                name = "Torrentio",
                manifestUrl = "https://torrentio.strem.fun/manifest.json/",
                enabled = true,
                latencyMs = 120
            ),
            sampleAddon(
                id = "a2",
                name = "Torrentio Copy",
                manifestUrl = "https://TORRENTIO.STREM.FUN/manifest.json",
                enabled = false,
                latencyMs = 240
            ),
            sampleAddon(
                id = "a3",
                name = "OpenSubtitles",
                manifestUrl = "https://opensubtitles.strem.io/manifest.json",
                enabled = true,
                latencyMs = 0
            )
        )
        val report = analyzeAddonsHealth(addons)
        assertEquals(3, report.totalCount)
        assertEquals(2, report.activeCount)
        assertEquals(1, report.disabledCount)
        assertEquals(listOf("a2"), report.duplicateIds)
        assertEquals(180, report.avgLatencyMs)
    }

    @Test
    fun pickDailyEditorialTitle_prefersUnwatchedTopItemsAndHandlesEmpty() {
        assertNull(pickDailyEditorialTitle(emptyList(), emptySet(), 12))
        val pool = listOf(
            sampleItem("high_watched", rating = 9.5, matchPercent = 99),
            sampleItem("high_unwatched", rating = 9.0, matchPercent = 95)
        )
        val picked = pickDailyEditorialTitle(pool, setOf("high_watched"), 0)
        assertNotNull(picked)
        assertEquals("high_unwatched", picked?.id)

        val fallback = pickDailyEditorialTitle(listOf(sampleItem("only")), setOf("only"), 3)
        assertEquals("only", fallback?.id)
    }

    @Test
    fun matchesDecadeKey_classifiesYearsCorrectly() {
        assertTrue(matchesDecadeKey(2025, "2020s"))
        assertFalse(matchesDecadeKey(2019, "2020s"))
        assertTrue(matchesDecadeKey(2014, "2010s"))
        assertTrue(matchesDecadeKey(2005, "2000s"))
        assertTrue(matchesDecadeKey(1994, "classic"))
        assertFalse(matchesDecadeKey(2002, "classic"))
        assertTrue(matchesDecadeKey(1972, "all"))
    }

    @Test
    fun scoreDuoMoodMatches_prioritizesDualGenreOverlapAndDecade() {
        val pool = listOf(
            sampleItem("only_a", year = 2022, rating = 8.5, genres = listOf("Drama")),
            sampleItem("both", year = 2023, rating = 7.8, genres = listOf("Drama", "Mystery")),
            sampleItem("old_both", year = 1995, rating = 9.2, genres = listOf("Drama", "Mystery"))
        )
        val ranked = scoreDuoMoodMatches(
            pool = pool,
            primaryKeywords = listOf("Drama"),
            secondaryKeywords = listOf("Mystery"),
            decadeKey = "2020s"
        )
        assertEquals(listOf("both", "only_a"), ranked.map { it.id })
    }
}
