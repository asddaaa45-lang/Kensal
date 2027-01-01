package com.example

import com.example.core.TmdbImageOptimizer
import com.example.torrent.DebridProviderType
import com.example.torrent.RealDebridAdapter
import com.example.torrent.TorBoxAdapter
import com.example.torrent.TorrentAddonManager
import com.example.torrent.TorrentFileEntry
import com.example.torrent.TorrentPieceScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import android.app.Application
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class CinarTorrentAndImageTest {

    @Test
    fun tmdbImageOptimizer_selectsDynamicWidthBuckets() {
        assertEquals("w185", TmdbImageOptimizer.selectTmdbWidthBucket(160, isBackdrop = false))
        assertEquals("w342", TmdbImageOptimizer.selectTmdbWidthBucket(340, isBackdrop = false))
        assertEquals("w500", TmdbImageOptimizer.selectTmdbWidthBucket(600, isBackdrop = false))
        assertEquals("w780", TmdbImageOptimizer.selectTmdbWidthBucket(900, isBackdrop = true))
        val rewritten = TmdbImageOptimizer.optimizeUrl("https://image.tmdb.org/t/p/original/abc.jpg", 320, false)
        assertEquals("https://image.tmdb.org/t/p/w342/abc.jpg", rewritten)
        val nonTmdb = TmdbImageOptimizer.optimizeUrl("https://example.com/poster.jpg", 320, false)
        assertEquals("https://example.com/poster.jpg", nonTmdb)
    }

    @Test
    fun tmdbImageOptimizer_generatesStableCacheKeys() {
        val k1 = TmdbImageOptimizer.stableCacheKey("https://image.tmdb.org/t/p/original/x.jpg", 342, false)
        val k2 = TmdbImageOptimizer.stableCacheKey("https://image.tmdb.org/t/p/w500/x.jpg", 342, false)
        val k3 = TmdbImageOptimizer.stableCacheKey("https://image.tmdb.org/t/p/w500/x.jpg", 500, false)
        assertEquals(k1, k2)
        assertFalse(k1 == k3)
    }

    @Test
    fun torrentScheduler_selectsEpisodeAndSkipsSamples() {
        val files = listOf(
            TorrentFileEntry(0, "Sample.mkv", "Show/Sample.mkv", 15_000_000L, 0, 5, true),
            TorrentFileEntry(1, "Show.S01E01.1080p.mkv", "Show/Show.S01E01.1080p.mkv", 1_200_000_000L, 6, 400, true),
            TorrentFileEntry(2, "Show.S01E02.1080p.mkv", "Show/Show.S01E02.1080p.mkv", 1_100_000_000L, 401, 800, true),
            TorrentFileEntry(3, "readme.txt", "Show/readme.txt", 1200L, 801, 801, false)
        )
        val ep2 = TorrentPieceScheduler.selectBestVideoFile(files, season = 1, episode = 2)
        assertEquals(2, ep2?.index)
        val largest = TorrentPieceScheduler.selectBestVideoFile(files)
        assertEquals(1, largest?.index)
    }

    @Test
    fun torrentScheduler_computesPriorityWindowAndReadiness() {
        val plan = TorrentPieceScheduler.computePriorityWindow(
            fileFirstPiece = 10,
            fileLastPiece = 110,
            fileOffsetBytes = 10L * 1024 * 1024,
            pieceLengthBytes = 1024 * 1024,
            readBytePosition = 40L * 1024 * 1024,
            windowPieces = 8
        )
        assertEquals(50, plan.currentPiece)
        assertTrue(plan.immediatePieces.contains(50))
        assertTrue(plan.lookaheadPieces.contains(10)) // header
        assertTrue(plan.lookaheadPieces.contains(110)) // tail

        val notReady = TorrentPieceScheduler.isReadyForPlayback(
            fileSizeBytes = 100L * 1024 * 1024,
            havePieces = { it == 10 }, // only 1 MB available, needs 2 MB
            fileFirstPiece = 10,
            fileLastPiece = 110,
            pieceLengthBytes = 1024 * 1024,
            minimumBytesRequired = 2L * 1024 * 1024
        )
        assertFalse(notReady)

        val ready = TorrentPieceScheduler.isReadyForPlayback(
            fileSizeBytes = 100L * 1024 * 1024,
            havePieces = { it in 10..12 },
            fileFirstPiece = 10,
            fileLastPiece = 110,
            pieceLengthBytes = 1024 * 1024,
            minimumBytesRequired = 2L * 1024 * 1024
        )
        assertTrue(ready)
    }

    @Test
    fun torrentScheduler_extractsHexAndBase32InfoHash() {
        val hex = "0123456789abcdef0123456789abcdef01234567"
        assertEquals(hex, TorrentPieceScheduler.extractInfoHash("magnet:?xt=urn:btih:${hex.uppercase()}&dn=Test"))
        assertNull(TorrentPieceScheduler.extractInfoHash("https://example.com/movie.mp4"))
        assertNotNull(TorrentPieceScheduler.extractInfoHash("magnet:?xt=urn:btih:AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"))
    }

    @Test
    fun addonManager_validatesManifestCapabilitiesAndUrls() {
        val json = """
            {
              "id": "org.example.cinar",
              "name": "Example Streams",
              "version": "1.2.0",
              "resources": ["stream", {"name": "subtitles"}],
              "types": ["movie", "series"]
            }
        """.trimIndent()
        val manifest = TorrentAddonManager.parseManifest("https://addon.example.com/manifest.json", json)
        assertTrue(manifest.supportsStreams)
        assertTrue(manifest.supportsSubtitles)
        assertFalse(manifest.supportsCatalog)
        assertTrue(TorrentAddonManager.canQueryStream(manifest, "movie"))
        assertFalse(TorrentAddonManager.canQueryStream(manifest, "podcast"))

        assertEquals("https://addon.example.com/manifest.json", TorrentAddonManager.normalizeManifestUrl("stremio://addon.example.com"))
        assertTrue(TorrentAddonManager.isSafePlaybackUrl("magnet:?xt=urn:btih:0123456789abcdef0123456789abcdef01234567"))
        assertFalse(TorrentAddonManager.isSafePlaybackUrl("javascript:alert(1)"))
    }

    @Test
    fun debridAdapters_parseResponsesAccurately() {
        val rdLink = RealDebridAdapter.parseUnrestrictResponse(
            """{"download":"https://cdn.real-debrid.com/d/movie.mkv","filename":"movie.mkv","filesize":4294967296}"""
        )
        assertEquals(DebridProviderType.REAL_DEBRID, rdLink.provider)
        assertEquals("movie.mkv", rdLink.fileName)
        assertEquals(4294967296L, rdLink.fileSizeBytes)

        val hash = "abcdef0123456789abcdef0123456789abcdef01"
        assertTrue(
            TorBoxAdapter.parseCheckCachedResponse(
                """{"success":true,"data":[{"hash":"$hash"}]}""",
                hash
            )
        )
        val tbLink = TorBoxAdapter.parseRequestDlResponse(
            """{"success":true,"data":"https://cdn.torbox.app/dl/abc"}""",
            TorrentFileEntry(0, "clip.mp4", "clip.mp4", 1024L, 0, 0, true)
        )
        assertEquals(DebridProviderType.TORBOX, tbLink.provider)
        assertNotNull(tbLink.expiresAtEpochMs)
    }

    @Test
    fun torrentEngine_parsesFileIndexAndRejectsTraversalHashes() {
        assertEquals(3, com.example.torrent.TorrentEngine.parsePreferredFileIndex("cinar-torrent-file://abcdef#file=3"))
        assertNull(com.example.torrent.TorrentEngine.parsePreferredFileIndex("magnet:?xt=urn:btih:0123456789abcdef0123456789abcdef01234567"))
        assertFalse(com.example.torrent.TorrentEngine.deleteCachedTorrent("../outside"))
        assertFalse(com.example.torrent.TorrentEngine.deleteCachedTorrent("dir/sub"))
        assertFalse(com.example.torrent.TorrentEngine.deleteCachedTorrent(""))
    }
}
