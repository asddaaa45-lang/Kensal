package com.example

import android.app.Application
import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSpec
import androidx.test.core.app.ApplicationProvider
import com.example.core.StreamSource
import com.example.torrent.TorrentAddonManager
import com.example.torrent.TorrentAddonManager
import com.example.torrent.TorrentDataSource
import com.example.torrent.TorrentEngine
import com.example.torrent.TorrentFileEntry
import com.example.torrent.TorrentPieceScheduler
import com.example.torrent.UnifiedPlaybackResolver
import com.example.ui.components.buildYouTubeTrailerUrls
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class CinarP2pCrashAndSourcesTest {

    @Test
    @UnstableApi
    fun torrentDataSource_closeWithoutOpenAndFailedOpen_doesNotThrow() {
        val dataSource = TorrentDataSource()
        // Calling close() before open() previously called transferEnded() unconditionally
        dataSource.close()

        var threwIo = false
        try {
            dataSource.open(DataSpec(Uri.parse("cinar-torrent://deadbeef0123456789abcdef0123456789abcdef")))
        } catch (_: IOException) {
            threwIo = true
        } finally {
            dataSource.close()
        }
        assertTrue(threwIo)
        assertEquals(C.RESULT_END_OF_INPUT, dataSource.read(ByteArray(16), 0, 16))
    }

    @Test
    fun torrentEngine_inspectTorrentFile_rejectsCorruptEmptyAndOversized_andBlocksPathTraversal() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        TorrentEngine.init(ctx)

        assertTrue(TorrentEngine.inspectTorrentFile(ByteArray(0)).isFailure)
        assertTrue(TorrentEngine.inspectTorrentFile(ByteArray(5 * 1024 * 1024 + 10)).isFailure)
        assertTrue(TorrentEngine.inspectTorrentFile("not-a-bencoded-torrent".toByteArray()).isFailure)

        assertFalse(TorrentEngine.deleteCachedTorrent("../secret"))
        assertFalse(TorrentEngine.deleteCachedTorrent("/etc/passwd"))
        assertFalse(TorrentEngine.deleteCachedTorrent(""))
    }

    @Test
    fun torrentPieceScheduler_handlesInvertedAndZeroRangesSafely() {
        assertFalse(
            TorrentPieceScheduler.isReadyForPlayback(
                fileFirstPiece = 10,
                fileLastPiece = 5,
                fileSizeBytes = 1024L * 1024L,
                pieceLengthBytes = 256L * 1024L,
                havePieces = { true }
            )
        )
        assertFalse(
            TorrentPieceScheduler.isReadyForPlayback(
                fileFirstPiece = -1,
                fileLastPiece = 4,
                fileSizeBytes = 1024L * 1024L,
                pieceLengthBytes = 256L * 1024L,
                havePieces = { true }
            )
        )
        val window = TorrentPieceScheduler.computePriorityWindow(
            fileFirstPiece = 2,
            fileLastPiece = 12,
            fileOffsetBytes = 512L * 1024L,
            pieceLengthBytes = 256L * 1024L,
            readBytePosition = 999_999_999L
        )
        assertTrue(window.immediatePieces.all { it in 2..12 })
        assertTrue(window.lookaheadPieces.all { it in 2..12 })
    }

    @Test
    fun torrentPieceScheduler_selectsCorrectEpisodeAndExtractsHashes() {
        val files = listOf(
            TorrentFileEntry(0, "sample-trailer.mkv", "sample/sample-trailer.mkv", 25_000_000L, 0, 5, true),
            TorrentFileEntry(1, "Show.S02E03.1080p.WEB-DL.mkv", "Show/Show.S02E03.1080p.WEB-DL.mkv", 1_400_000_000L, 6, 400, true),
            TorrentFileEntry(2, "Show.S02E04.1080p.WEB-DL.mkv", "Show/Show.S02E04.1080p.WEB-DL.mkv", 1_450_000_000L, 401, 820, true)
        )
        val picked = TorrentPieceScheduler.selectBestVideoFile(files, season = 2, episode = 4)
        assertEquals(2, picked?.index)

        val hexMagnet = "magnet:?xt=urn:btih:0123456789ABCDEF0123456789ABCDEF01234567&dn=Movie"
        assertEquals("0123456789abcdef0123456789abcdef01234567", TorrentPieceScheduler.extractInfoHash(hexMagnet))

        val base32Magnet = "magnet:?xt=urn:btih:ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
        assertEquals("00443214c74254b635cf84653a56d7c675be77df", TorrentPieceScheduler.extractInfoHash(base32Magnet))
        assertNull(TorrentPieceScheduler.extractInfoHash("https://example.com/stream.mp4"))
    }

    @Test
    fun unifiedPlaybackResolver_identifiesP2pAndRejectsUnsafeSchemes() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        val resolver = UnifiedPlaybackResolver(ctx)
        val p2pSource = StreamSource(
            id = "p2p-1",
            name = "TorrentIO 1080p",
            addonName = "Torrentio",
            url = "magnet:?xt=urn:btih:0123456789abcdef0123456789abcdef01234567",
            quality = "1080p",
            isTorrent = true
        )
        assertTrue(resolver.willLikelyUseDirectP2p(p2pSource, forceP2p = true))
        val cachedDebrid = p2pSource.copy(isDebridCached = true)
        assertFalse(resolver.willLikelyUseDirectP2p(cachedDebrid, forceP2p = false))

        assertFalse(TorrentAddonManager.isSafePlaybackUrl("file:///data/local/tmp/video.mp4"))
        assertTrue(TorrentAddonManager.isSafePlaybackUrl("magnet:?xt=urn:btih:0123456789abcdef0123456789abcdef01234567"))
    }

    @Test
    fun youtubeTrailerUrls_routeDirectVideoOrSearchFallback() {
        val fromWatch = buildYouTubeTrailerUrls(
            resolvedUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            title = "عرض",
            originalTitle = "Inception"
        )
        assertEquals("vnd.youtube:dQw4w9WgXcQ", fromWatch.appUri)
        assertEquals("https://www.youtube.com/watch?v=dQw4w9WgXcQ", fromWatch.webUrl)

        val fromShort = buildYouTubeTrailerUrls(
            resolvedUrl = "https://youtu.be/abcDEF12345",
            title = "Test",
            originalTitle = ""
        )
        assertEquals("vnd.youtube:abcDEF12345", fromShort.appUri)
        assertEquals("abcDEF12345", fromShort.videoId)

        val searchFallback = buildYouTubeTrailerUrls(
            resolvedUrl = null,
            title = "أفلام",
            originalTitle = "Interstellar"
        )
        assertNull(searchFallback.appUri)
        assertTrue(searchFallback.webUrl.startsWith("https://www.youtube.com/results?search_query="))
        assertTrue(searchFallback.webUrl.contains("Interstellar"))
    }
}
