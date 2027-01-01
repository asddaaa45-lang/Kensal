package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.core.StreamSource
import com.example.data.local.CinarPreferences
import com.example.torrent.TorrentAddonManager
import com.example.torrent.TorrentEngine
import com.example.torrent.UnifiedPlaybackResolver
import com.example.ui.screens.sourceTier
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class CinarP2pAndOnboardingTest {

    @Test
    fun onboardingAndSpotlight_persistSingleRunAtomically() = runBlocking {
        withTimeout(8_000L) {
            val context = ApplicationProvider.getApplicationContext<Application>()
            val prefs = CinarPreferences(context)
            prefs.resetAllPreferences()

            prefs.completeOnboarding(
                genres = listOf("Drama", "Sci-Fi"),
                isArabic = true,
                goal = 15,
                spotlightCompleted = false
            )
            val afterOnboarding = prefs.settings.first()
            assertTrue(afterOnboarding.onboardingCompleted)
            assertFalse(afterOnboarding.spotlightCompleted)
            assertEquals(15, afterOnboarding.watchGoalMonthly)

            prefs.setSpotlightCompleted(true)
            val afterSpotlight = prefs.settings.first()
            assertTrue(afterSpotlight.onboardingCompleted)
            assertTrue(afterSpotlight.spotlightCompleted)
        }
    }

    @Test
    fun unifiedPlaybackResolver_accuratelyDetectsDirectP2pAndAllowsTorrentUrls() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val previousConfig = TorrentEngine.settingsConfig
        try {
            TorrentEngine.settingsConfig = previousConfig.copy(preferDebridOverP2p = true)
            val resolver = UnifiedPlaybackResolver(context)
            val magnet = "magnet:?xt=urn:btih:0123456789abcdef0123456789abcdef01234567&dn=Sample"

            assertTrue(TorrentAddonManager.isSafePlaybackUrl(magnet))
            assertTrue(TorrentAddonManager.isSafePlaybackUrl("cinar-torrent://0123456789abcdef0123456789abcdef01234567"))
            assertTrue(TorrentAddonManager.isSafePlaybackUrl("cinar-torrent-file://0123456789abcdef0123456789abcdef01234567#file=0"))
            assertFalse(TorrentAddonManager.isSafePlaybackUrl("file:///etc/passwd"))

            val rawTorrent = StreamSource(
                id = "src_p2p",
                name = "1080p P2P",
                url = magnet,
                quality = "1080p",
                addonName = "Torrentio",
                isTorrent = true,
                seeders = 48
            )
            val cachedDebrid = rawTorrent.copy(
                id = "src_rd",
                isDebridCached = true,
                debridProvider = "Real-Debrid"
            )
            val httpDirect = StreamSource(
                id = "src_http",
                name = "1080p Direct",
                url = "https://cdn.example.com/video.mp4",
                quality = "1080p",
                addonName = "Direct",
                isTorrent = false
            )
            val localTorrentFile = rawTorrent.copy(
                id = "src_file",
                url = "cinar-torrent-file://0123456789abcdef0123456789abcdef01234567#file=0"
            )

            assertTrue(resolver.willLikelyUseDirectP2p(rawTorrent))
            assertTrue(resolver.willLikelyUseDirectP2p(localTorrentFile))
            assertFalse(resolver.willLikelyUseDirectP2p(cachedDebrid))
            assertTrue(resolver.willLikelyUseDirectP2p(cachedDebrid, forceP2p = true))
            assertFalse(resolver.willLikelyUseDirectP2p(httpDirect))
        } finally {
            TorrentEngine.settingsConfig = previousConfig
        }
    }

    @Test
    fun playerSettings_persistPermanentP2pConsentHdrAndCinemaAudio() = runBlocking {
        withTimeout(8_000L) {
            val context = ApplicationProvider.getApplicationContext<Application>()
            val prefs = CinarPreferences(context)
            prefs.resetAllPreferences()

            val initial = prefs.settings.first().playerSettings
            assertFalse(initial.p2pPermanentConsent)
            assertFalse(initial.hdrCinemaMode)
            assertFalse(initial.cinemaAudioMode)

            prefs.updatePlayerSettings {
                it.copy(
                    p2pPermanentConsent = true,
                    hdrCinemaMode = true,
                    cinemaAudioMode = true
                )
            }
            val updated = prefs.settings.first().playerSettings
            assertTrue(updated.p2pPermanentConsent)
            assertTrue(updated.hdrCinemaMode)
            assertTrue(updated.cinemaAudioMode)
        }
    }

    @Test
    fun sourceTier_and_trailerIdExtractor_workAccurately() {
        val direct = StreamSource("1", "Direct 1080p", "https://cdn.example.com/v.mp4", "1080p", "Direct", isTorrent = false)
        val p2p = StreamSource("2", "P2P 1080p", "magnet:?xt=urn:btih:0123456789abcdef0123456789abcdef01234567", "1080p", "Torrentio", isTorrent = true, seeders = 42)
        val debrid = p2p.copy(id = "3", isDebridCached = true, debridProvider = "Real-Debrid")

        assertEquals(com.example.ui.screens.StreamSourceTier.DIRECT_FREE, direct.sourceTier())
        assertEquals(com.example.ui.screens.StreamSourceTier.TORRENT_P2P_FREE, p2p.sourceTier())
        assertEquals(com.example.ui.screens.StreamSourceTier.DEBRID_CLOUD, debrid.sourceTier())

        assertEquals("dQw4w9WgXcQ", com.example.ui.components.extractYouTubeVideoId("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", com.example.ui.components.extractYouTubeVideoId("https://youtu.be/dQw4w9WgXcQ?si=abc"))
        assertEquals("dQw4w9WgXcQ", com.example.ui.components.extractYouTubeVideoId("https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", com.example.ui.components.extractYouTubeVideoId("dQw4w9WgXcQ"))
    }
}

