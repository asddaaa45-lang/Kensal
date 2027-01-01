package com.example

import com.example.core.MediaType
import com.example.data.local.LibraryItemEntity
import com.example.ui.screens.computeLibraryMilestones
import com.example.ui.screens.computeWeeklyWatchStreak
import com.example.ui.screens.detectStreamLinkKind
import com.example.ui.screens.formatCustomListShareText
import com.example.ui.screens.shouldShowSkipIntroPill
import com.example.ui.screens.shouldShowSmartResumePrompt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CinarPhaseGEnhancementsTest {

    @Test
    fun shouldShowSkipIntroPill_onlyForSeriesOrAnimeInIntroWindow() {
        assertFalse(shouldShowSkipIntroPill(MediaType.MOVIE, 30_000L, 6_000_000L))
        assertTrue(shouldShowSkipIntroPill(MediaType.SERIES, 20_000L, 2_700_000L))
        assertTrue(shouldShowSkipIntroPill(MediaType.ANIME, 60_000L, 1_400_000L))
        assertFalse(shouldShowSkipIntroPill(MediaType.SERIES, 2_000L, 2_700_000L))
        assertFalse(shouldShowSkipIntroPill(MediaType.SERIES, 200_000L, 2_700_000L))
        assertFalse(shouldShowSkipIntroPill(MediaType.ANIME, 20_000L, 90_000L))
    }

    @Test
    fun shouldShowSmartResumePrompt_checksThresholdAndDismissal() {
        assertFalse(shouldShowSmartResumePrompt(30_000L, false, 30_000L))
        assertTrue(shouldShowSmartResumePrompt(300_000L, false, 305_000L))
        assertFalse(shouldShowSmartResumePrompt(300_000L, true, 305_000L))
        assertFalse(shouldShowSmartResumePrompt(300_000L, false, 600_000L))
    }

    @Test
    fun detectStreamLinkKind_identifiesSupportedProtocols() {
        assertEquals("EMPTY", detectStreamLinkKind("   "))
        assertEquals("MAGNET", detectStreamLinkKind("magnet:?xt=urn:btih:abcdef123456"))
        assertEquals("HLS", detectStreamLinkKind("https://cdn.example.com/live/master.m3u8"))
        assertEquals("MP4", detectStreamLinkKind("https://cdn.example.com/movie.mp4"))
        assertEquals("MKV", detectStreamLinkKind("https://cdn.example.com/movie.mkv"))
        assertEquals("TORRENT", detectStreamLinkKind("file:///tmp/movie.torrent"))
        assertEquals("INVALID", detectStreamLinkKind("hello world"))
    }

    @Test
    fun computeWeeklyWatchStreak_countsConsecutiveDays() {
        val day = 86_400_000L
        val now = 100L * day
        assertEquals(0, computeWeeklyWatchStreak(emptyList(), now))
        assertEquals(3, computeWeeklyWatchStreak(listOf(now, now - day, now - 2 * day), now))
        assertEquals(2, computeWeeklyWatchStreak(listOf(now - day, now - 2 * day), now))
        assertEquals(0, computeWeeklyWatchStreak(listOf(now - 5 * day), now))
    }

    @Test
    fun computeLibraryMilestones_unlocksExpectedBadges() {
        val badges = computeLibraryMilestones(watchedCount = 12, notesCount = 4, favoritesCount = 2)
        assertTrue(badges.first { it.id == "first" }.unlocked)
        assertTrue(badges.first { it.id == "cinephile" }.unlocked)
        assertTrue(badges.first { it.id == "critic" }.unlocked)
        assertFalse(badges.first { it.id == "curator" }.unlocked)
        assertFalse(badges.first { it.id == "legend" }.unlocked)
    }

    @Test
    fun formatCustomListShareText_formatsTitlesCleanly() {
        val items = listOf(
            LibraryItemEntity(
                mediaId = "1",
                title = "Arrival",
                originalTitle = "Arrival",
                mediaType = MediaType.MOVIE.name,
                posterUrl = null,
                backdropUrl = null,
                rating = 7.9,
                year = 2016,
                country = "US",
                genresCsv = "Sci-Fi",
                listStatus = "WATCHLIST",
                customListId = "l1",
                personalRating = null,
                journalNote = "",
                moodTag = "",
                addedAt = 0L,
                updatedAt = 0L
            )
        )
        val text = formatCustomListShareText("Sci-Fi Night", items, isArabic = true)
        assertTrue(text.contains("Sci-Fi Night"))
        assertTrue(text.contains("1. Arrival (2016) ★7.9"))
    }
}
