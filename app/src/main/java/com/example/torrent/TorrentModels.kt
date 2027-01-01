package com.example.torrent

import com.example.core.StreamSource

enum class PlaybackKind(val labelAr: String, val labelEn: String) {
    HTTP_DIRECT("بث مباشر", "Direct HTTP"),
    TORRENT_P2P("تورنت P2P", "Torrent P2P"),
    DEBRID_REAL_DEBRID("Real-Debrid", "Real-Debrid"),
    DEBRID_TORBOX("TorBox", "TorBox")
}

enum class DebridProviderType(val id: String, val displayName: String) {
    REAL_DEBRID("real_debrid", "Real-Debrid"),
    TORBOX("torbox", "TorBox")
}

data class DebridAccountStatus(
    val provider: DebridProviderType,
    val connected: Boolean,
    val username: String? = null,
    val isPremium: Boolean = false,
    val expiresAtIso: String? = null,
    val errorMessage: String? = null
)

data class DebridResolvedLink(
    val provider: DebridProviderType,
    val directUrl: String,
    val fileName: String? = null,
    val fileSizeBytes: Long? = null,
    val expiresAtEpochMs: Long? = null,
    val isCached: Boolean = true
)

sealed class TorrentEngineState {
    data object Idle : TorrentEngineState()
    data class FetchingMetadata(val infoHash: String, val displayName: String) : TorrentEngineState()
    data class Buffering(
        val infoHash: String,
        val fileName: String,
        val readinessPercent: Int,
        val seeders: Int,
        val peers: Int,
        val downloadRateBytesPerSec: Long
    ) : TorrentEngineState()
    data class Ready(
        val infoHash: String,
        val fileIndex: Int,
        val fileName: String,
        val fileSizeBytes: Long,
        val localFilePath: String,
        val streamUri: String
    ) : TorrentEngineState()
    data class Paused(val infoHash: String, val fileName: String) : TorrentEngineState()
    data class Error(val messageAr: String, val messageEn: String, val isRecoverable: Boolean = true) : TorrentEngineState()
}

data class TorrentFileEntry(
    val index: Int,
    val name: String,
    val relativePath: String,
    val sizeBytes: Long,
    val firstPiece: Int,
    val lastPiece: Int,
    val isVideoFile: Boolean
)

data class TorrentSessionMetrics(
    val activeInfoHash: String? = null,
    val fileName: String = "",
    val stateLabelAr: String = "خامل",
    val stateLabelEn: String = "Idle",
    val downloadRateBytesPerSec: Long = 0L,
    val uploadRateBytesPerSec: Long = 0L,
    val seeders: Int = 0,
    val peers: Int = 0,
    val totalSizeBytes: Long = 0L,
    val downloadedBytes: Long = 0L,
    val progressPercent: Int = 0,
    val bufferedAheadPercent: Int = 0,
    val isPaused: Boolean = false,
    val isNativeAvailable: Boolean = true,
    val errorText: String? = null
)

data class TorrentSettingsConfig(
    val wifiOnlyP2p: Boolean = false,
    val maxDownloadRateKb: Int = 0, // 0 = unlimited
    val maxCacheSizeMb: Int = 2048,
    val torboxOnlyIfCached: Boolean = true,
    val preferDebridOverP2p: Boolean = true,
    val keepOfflineCache: Boolean = true
)

data class VerifiedAddonManifest(
    val id: String,
    val name: String,
    val version: String,
    val baseUrl: String,
    val resources: Set<String>,
    val types: Set<String>,
    val idPrefixes: Set<String>,
    val supportsStreams: Boolean,
    val supportsCatalog: Boolean,
    val supportsSubtitles: Boolean,
    val supportsMeta: Boolean
)

data class UnifiedResolvedPlayback(
    val kind: PlaybackKind,
    val source: StreamSource,
    val resolvedUrl: String,
    val torrentInfoHash: String? = null,
    val torrentFileIndex: Int? = null,
    val debridExpiresAtEpochMs: Long? = null
)

data class CachedTorrentItem(
    val infoHash: String,
    val displayName: String,
    val sizeBytes: Long,
    val fileCount: Int,
    val lastModifiedMs: Long
)

data class TorrentInspectResult(
    val infoHash: String,
    val torrentName: String,
    val files: List<TorrentFileEntry>,
    val tokenUri: String
)

