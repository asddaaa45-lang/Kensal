package com.example

import com.example.core.MediaItem
import com.example.core.MediaType
import com.example.ui.screens.buildMovieComparisonPrompt
import com.example.ui.screens.formatPlayerEndTimeLabel
import com.example.ui.screens.pickBecauseYouWatchedRecommendations
import com.example.ui.screens.playerProgressFraction
import com.example.ui.screens.timeOfDayGreeting
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CinarPhaseEEnhancementsTest {

    private fun sampleItem(
        id: String,
        title: String = "Title $id",
        type: MediaType = MediaType.MOVIE,
        rating: Double = 8.0,
        genres: List<String> = listOf("Drama")
    ) = MediaItem(
        id = id,
        title = title,
        originalTitle = title,
        type = type,
        year = 2024,
        rating = rating,
        genres = genres
    )

    @Test
    fun formatPlayerEndTimeLabel_hidesBogusOneSecondPlaceholder() {
        assertEquals("--:--", formatPlayerEndTimeLabel(0L, 0L, true))
        assertEquals("--:--", formatPlayerEndTimeLabel(1L, 0L, true))
        assertEquals("--:--", formatPlayerEndTimeLabel(900L, 0L, false))
        assertEquals("-01:30", formatPlayerEndTimeLabel(120_000L, 30_000L, true))
        assertEquals("02:00", formatPlayerEndTimeLabel(120_000L, 30_000L, false))
    }

    @Test
    fun playerProgressFraction_guardsUnknownDurationAndClamps() {
        assertEquals(0f, playerProgressFraction(500L, 1L), 0.0001f)
        assertEquals(0f, playerProgressFraction(0L, 0L), 0.0001f)
        assertEquals(0.25f, playerProgressFraction(30_000L, 120_000L), 0.0001f)
        assertEquals(1f, playerProgressFraction(200_000L, 120_000L), 0.0001f)
    }

    @Test
    fun timeOfDayGreeting_switchesAcrossDayPeriods() {
        assertTrue(timeOfDayGreeting(8, "أحمد", true).contains("صباح"))
        assertTrue(timeOfDayGreeting(14, "أحمد", true).contains("ظهيرة"))
        assertTrue(timeOfDayGreeting(19, "أحمد", true).contains("أمسية"))
        assertTrue(timeOfDayGreeting(2, "أحمد", true).contains("سهرة"))
        assertTrue(timeOfDayGreeting(9, "Sam", false).contains("morning"))
        assertTrue(timeOfDayGreeting(23, "", false).contains("Cinephile"))
    }

    @Test
    fun pickBecauseYouWatchedRecommendations_ranksMatchingGenresAndExcludesAnchor() {
        val anchor = sampleItem("m1", title = "Dune", genres = listOf("Sci-Fi", "Adventure"))
        val best = sampleItem("m2", genres = listOf("Sci-Fi", "Adventure"), rating = 8.4)
        val partial = sampleItem("m3", genres = listOf("Sci-Fi"), rating = 9.0)
        val unrelated = sampleItem("m4", genres = listOf("Comedy"), rating = 9.5)
        val (pickedAnchor, recs) = pickBecauseYouWatchedRecommendations(
            recentMediaId = "m1",
            pool = listOf(anchor, unrelated, partial, best),
            limit = 5
        )
        assertEquals("m1", pickedAnchor?.id)
        assertEquals(listOf("m2", "m3"), recs.map { it.id })

        val (missingAnchor, emptyRecs) = pickBecauseYouWatchedRecommendations("unknown", listOf(anchor))
        assertNull(missingAnchor)
        assertTrue(emptyRecs.isEmpty())
    }

    @Test
    fun buildMovieComparisonPrompt_includesBothTitles() {
        val ar = buildMovieComparisonPrompt("Interstellar", "Arrival", true)
        assertTrue(ar.contains("Interstellar"))
        assertTrue(ar.contains("Arrival"))
        val en = buildMovieComparisonPrompt("Heat", "Collateral", false)
        assertTrue(en.contains("Heat"))
        assertTrue(en.contains("Collateral"))
    }
}
