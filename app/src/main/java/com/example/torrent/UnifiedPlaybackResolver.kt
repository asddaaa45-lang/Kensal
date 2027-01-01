package com.example.torrent

import android.content.Context
import com.example.core.StreamSource

/**
 * Unifies playback across:
 *   A. Direct HTTP / HTTPS streams
 *   B. Direct Native P2P Torrent streaming (`libtorrent4j` + `TorrentDataSource`)
 *   C. Optional Debrid resolved streams (`Real-Debrid` or `TorBox`)
 *
 * Debrid and P2P remain strictly independent; missing or expired Debrid credentials never block P2P.
 */
class UnifiedPlaybackResolver(context: Context) {

    private val credentialStore = SecureCredentialStore(context)
    private val realDebrid = RealDebridAdapter()
    private val torBox = TorBoxAdapter()

    fun connectedProviders(): List<DebridProviderType> =
        DebridProviderType.entries.filter { credentialStore.hasApiKey(it) }

    fun getCredentialStore(): SecureCredentialStore = credentialStore

    fun willLikelyUseDirectP2p(source: StreamSource, forceP2p: Boolean = false): Boolean {
        val rawUrl = source.url.trim()
        if (rawUrl.startsWith("cinar-torrent-cached://", ignoreCase = true)) return false
        if (rawUrl.startsWith("cinar-torrent-file://", ignoreCase = true)) return true
        val isTorrentCandidate = source.isTorrent ||
            rawUrl.startsWith("magnet:", ignoreCase = true) ||
            rawUrl.endsWith(".torrent", ignoreCase = true) ||
            rawUrl.startsWith("cinar-torrent://", ignoreCase = true)
        if (!isTorrentCandidate) return false
        if (source.isDebridCached && !forceP2p) return false
        val canTryDebrid = !forceP2p &&
            TorrentEngine.settingsConfig.preferDebridOverP2p &&
            rawUrl.startsWith("magnet:", ignoreCase = true) &&
            connectedProviders().isNotEmpty()
        return !canTryDebrid
    }

    suspend fun validateProvider(provider: DebridProviderType, apiKey: String): DebridAccountStatus {
        return when (provider) {
            DebridProviderType.REAL_DEBRID -> realDebrid.validateAccount(apiKey)
            DebridProviderType.TORBOX -> torBox.validateAccount(apiKey)
        }
    }

    /**
     * Resolves a [StreamSource] according to explicit mode choice (`forceP2p = true` bypasses Debrid completely).
     */
    suspend fun resolveForPlayback(
        source: StreamSource,
        forceP2p: Boolean = false,
        preferredProvider: DebridProviderType? = null,
        season: Int? = null,
        episode: Int? = null
    ): Result<UnifiedResolvedPlayback> {
        val rawUrl = source.url.trim()
        if (rawUrl.startsWith("cinar-torrent-cached://", ignoreCase = true)) {
            val infoHash = rawUrl.removePrefix("cinar-torrent-cached://").substringBefore("/").substringBefore("#").trim()
            val cachedFile = TorrentEngine.resolveCachedVideoFile(infoHash)
                ?: return Result.failure(IllegalStateException("ملف التورنت المحفوظ غير مكتمل أو غير موجود على الجهاز."))
            val localUri = android.net.Uri.fromFile(cachedFile).toString()
            return Result.success(
                UnifiedResolvedPlayback(
                    kind = PlaybackKind.HTTP_DIRECT,
                    source = source.copy(
                        url = localUri,
                        isTorrent = false,
                        sizeLabel = source.sizeLabel.ifBlank { formatFileSize(cachedFile.length()) },
                        sizeBytes = cachedFile.length()
                    ),
                    resolvedUrl = localUri
                )
            )
        }
        val isLocalTorrentFile = rawUrl.startsWith("cinar-torrent-file://", ignoreCase = true)
        if (!isLocalTorrentFile && !TorrentAddonManager.isSafePlaybackUrl(rawUrl)) {
            return Result.failure(IllegalArgumentException("رابط المصدر غير صالح أو غير مدعوم"))
        }

        // Case 0: User-picked local `.torrent` file registered in TorrentEngine
        if (isLocalTorrentFile) {
            val bytes = TorrentEngine.getPendingTorrentBytes(rawUrl)
                ?: return Result.failure(IllegalStateException("انتهت صلاحية ملف التورنت المحدد، اختره مجدداً."))
            val fileIdx = source.fileIdx ?: TorrentEngine.parsePreferredFileIndex(rawUrl)
            val ready = TorrentEngine.startTorrentFileStream(
                torrentBytes = bytes,
                displayName = source.name.ifBlank { source.addonName },
                preferredFileIndex = fileIdx,
                season = season,
                episode = episode
            )
            return ready.map { r ->
                UnifiedResolvedPlayback(
                    kind = PlaybackKind.TORRENT_P2P,
                    source = source.copy(
                        url = r.streamUri,
                        isTorrent = true,
                        sizeLabel = source.sizeLabel.ifBlank { formatFileSize(r.fileSizeBytes) },
                        sizeBytes = source.sizeBytes.takeIf { it > 0L } ?: r.fileSizeBytes
                    ),
                    resolvedUrl = r.streamUri,
                    torrentInfoHash = r.infoHash,
                    torrentFileIndex = r.fileIndex
                )
            }
        }

        // Case 1: Already a direct HTTP/HTTPS stream (including add-on Debrid streams)
        if (!source.isTorrent && !rawUrl.startsWith("magnet:", ignoreCase = true) && !rawUrl.endsWith(".torrent", ignoreCase = true)) {
            val kind = when {
                source.debridProvider.contains("TorBox", true) -> PlaybackKind.DEBRID_TORBOX
                source.isDebridCached || source.debridProvider.contains("RD", true) || source.debridProvider.contains("Real", true) ->
                    PlaybackKind.DEBRID_REAL_DEBRID
                else -> PlaybackKind.HTTP_DIRECT
            }
            return Result.success(UnifiedResolvedPlayback(kind = kind, source = source, resolvedUrl = rawUrl))
        }

        // Case 2: Magnet / Torrent source — try optional Debrid ONLY if allowed and configured
        val shouldTryDebrid = !forceP2p && TorrentEngine.settingsConfig.preferDebridOverP2p && rawUrl.startsWith("magnet:", ignoreCase = true)
        if (shouldTryDebrid) {
            val order = buildList {
                if (preferredProvider != null && credentialStore.hasApiKey(preferredProvider)) add(preferredProvider)
                connectedProviders().filterNot { it in this }.forEach(::add)
            }
            for (provider in order) {
                val key = credentialStore.getApiKey(provider) ?: continue
                val adapter = if (provider == DebridProviderType.REAL_DEBRID) realDebrid else torBox
                val resolved = adapter.resolveMagnet(
                    apiKey = key,
                    magnetUri = rawUrl,
                    onlyIfCached = (provider == DebridProviderType.TORBOX && TorrentEngine.settingsConfig.torboxOnlyIfCached)
                )
                val link = resolved.getOrNull()
                if (link != null) {
                    val kind = if (provider == DebridProviderType.REAL_DEBRID) PlaybackKind.DEBRID_REAL_DEBRID else PlaybackKind.DEBRID_TORBOX
                    return Result.success(
                        UnifiedResolvedPlayback(
                            kind = kind,
                            source = source.copy(
                                url = link.directUrl,
                                isTorrent = false,
                                isDebridCached = true,
                                debridProvider = provider.displayName
                            ),
                            resolvedUrl = link.directUrl,
                            debridExpiresAtEpochMs = link.expiresAtEpochMs
                        )
                    )
                }
            }
        }

        // Case 3: Direct P2P Streaming via embedded libtorrent4j engine
        val ready = TorrentEngine.startMagnetStream(
            magnetUri = rawUrl,
            displayName = source.name.ifBlank { source.addonName },
            preferredFileIndex = source.fileIdx ?: TorrentEngine.parsePreferredFileIndex(rawUrl),
            season = season,
            episode = episode
        )
        return ready.map { r ->
            UnifiedResolvedPlayback(
                kind = PlaybackKind.TORRENT_P2P,
                source = source.copy(
                    url = r.streamUri,
                    isTorrent = true,
                    sizeLabel = source.sizeLabel.ifBlank { formatFileSize(r.fileSizeBytes) },
                    sizeBytes = source.sizeBytes.takeIf { it > 0L } ?: r.fileSizeBytes
                ),
                resolvedUrl = r.streamUri,
                torrentInfoHash = r.infoHash,
                torrentFileIndex = r.fileIndex
            )
        }
    }

    private fun formatFileSize(bytes: Long): String {
        val gb = bytes / (1024.0 * 1024.0 * 1024.0)
        return if (gb >= 1.0) String.format(java.util.Locale.US, "%.2f GB", gb)
        else String.format(java.util.Locale.US, "%.0f MB", bytes / (1024.0 * 1024.0))
    }
}
