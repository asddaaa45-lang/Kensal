package com.example.torrent

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import org.libtorrent4j.AddTorrentParams
import org.libtorrent4j.AlertListener
import org.libtorrent4j.Priority
import org.libtorrent4j.SessionManager
import org.libtorrent4j.SessionParams
import org.libtorrent4j.SettingsPack
import org.libtorrent4j.TorrentFlags
import org.libtorrent4j.TorrentHandle
import org.libtorrent4j.TorrentInfo
import org.libtorrent4j.alerts.AddTorrentAlert
import org.libtorrent4j.alerts.Alert
import org.libtorrent4j.alerts.AlertType
import org.libtorrent4j.alerts.MetadataReceivedAlert
import org.libtorrent4j.alerts.PieceFinishedAlert
import org.libtorrent4j.swig.settings_pack
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Independent native BitTorrent P2P streaming engine powered by libtorrent4j 2.1.x.
 * Supports magnet URIs, .torrent files, DHT/PEX/trackers, sequential piece prioritization,
 * random-access seeking, strict cache confinement, and graceful ARM-native guard for x86 emulators.
 */
object TorrentEngine {

    private val defaultTrackers = listOf(
        "udp://tracker.opentrackr.org:1337/announce",
        "udp://open.stealth.si:80/announce",
        "udp://tracker.torrent.eu.org:451/announce",
        "udp://tracker.openbittorrent.com:6969/announce",
        "udp://exodus.desync.com:6969/announce",
        "udp://open.demonii.com:1337/announce"
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var appContext: Context? = null
    private var session: SessionManager? = null
    private var monitorJob: Job? = null
    private var activeHandle: TorrentHandle? = null
    private var activeFileEntry: TorrentFileEntry? = null
    private var activeFileOffsetBytes: Long = 0L
    private var activePieceLengthBytes: Long = 0L
    private var activeLocalFile: File? = null
    private val cancelledFlag = AtomicBoolean(false)

    private val _engineState = MutableStateFlow<TorrentEngineState>(TorrentEngineState.Idle)
    val engineState: StateFlow<TorrentEngineState> = _engineState.asStateFlow()

    private val _metrics = MutableStateFlow(TorrentSessionMetrics())
    val metrics: StateFlow<TorrentSessionMetrics> = _metrics.asStateFlow()

    @Volatile
    var settingsConfig: TorrentSettingsConfig = TorrentSettingsConfig()

    @Volatile
    private var nativeLibLoaded: Boolean? = null

    fun init(context: Context) {
        if (appContext == null) {
            appContext = context.applicationContext
        }
    }

    fun isNativeLibrarySupported(): Boolean {
        nativeLibLoaded?.let { return it }
        val ok = try {
            // Triggers JNI probe without crashing x86/x86_64 emulators
            org.libtorrent4j.LibTorrent.version()
            true
        } catch (_: Throwable) {
            false
        }
        nativeLibLoaded = ok
        _metrics.value = _metrics.value.copy(isNativeAvailable = ok)
        return ok
    }

    private fun cacheRootDir(): File {
        val ctx = checkNotNull(appContext) { "TorrentEngine not initialized" }
        return File(ctx.cacheDir, "cinar_torrents").apply { mkdirs() }
    }

    private fun isSafeChildFile(root: File, candidate: File): Boolean {
        val rootPath = root.canonicalPath.trimEnd(File.separatorChar) + File.separator
        return candidate.canonicalPath.startsWith(rootPath)
    }

    private fun isOnWifi(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }

    @Synchronized
    private fun ensureSession(): SessionManager {
        session?.let {
            if (it.isRunning) return it
        }
        val settingsPack = SettingsPack().apply {
            setBoolean(settings_pack.bool_types.enable_dht.swigValue(), true)
            setBoolean(settings_pack.bool_types.enable_lsd.swigValue(), true)
            setBoolean(settings_pack.bool_types.enable_upnp.swigValue(), true)
            setBoolean(settings_pack.bool_types.enable_natpmp.swigValue(), true)
            setInteger(settings_pack.int_types.connections_limit.swigValue(), 120)
            setInteger(settings_pack.int_types.active_downloads.swigValue(), 1)
            setInteger(settings_pack.int_types.active_seeds.swigValue(), 1)
            setString(
                settings_pack.string_types.dht_bootstrap_nodes.swigValue(),
                "router.bittorrent.com:6881,router.utorrent.com:6881,dht.transmissionbt.com:6881"
            )
            if (settingsConfig.maxDownloadRateKb > 0) {
                downloadRateLimit(settingsConfig.maxDownloadRateKb * 1024)
            }
        }
        val manager = SessionManager()
        manager.addListener(object : AlertListener {
            override fun types(): IntArray = intArrayOf(
                AlertType.ADD_TORRENT.swig(),
                AlertType.METADATA_RECEIVED.swig(),
                AlertType.PIECE_FINISHED.swig()
            )

            override fun alert(alert: Alert<*>?) {
                when (alert) {
                    is AddTorrentAlert -> {
                        val h = alert.handle()
                        if (h != null && h.isValid) {
                            activeHandle = h
                            if (h.torrentFile() != null) {
                                onMetadataAvailable(h)
                            }
                        }
                    }
                    is MetadataReceivedAlert -> {
                        val h = alert.handle()
                        if (h != null && h.isValid) {
                            onMetadataAvailable(h)
                        }
                    }
                    is PieceFinishedAlert -> {
                        // Piece updates are sampled cleanly on the monitor loop to avoid lock contention.
                    }
                }
            }
        })
        manager.start(SessionParams(settingsPack))
        session = manager
        return manager
    }

    /**
     * Starts progressive streaming from a magnet URI or infohash.
     * Enforces Wi-Fi-only guard, cache quota eviction, and real metadata/piece readiness checks.
     */
    suspend fun startMagnetStream(
        magnetUri: String,
        displayName: String = "",
        preferredFileIndex: Int? = null,
        season: Int? = null,
        episode: Int? = null
    ): Result<TorrentEngineState.Ready> = withContext(Dispatchers.IO) {
        val ctx = appContext ?: return@withContext Result.failure(IllegalStateException("TorrentEngine not initialized"))
        if (!isNativeLibrarySupported()) {
            val err = TorrentEngineState.Error(
                messageAr = "محرك التورنت P2P الأصلي يتطلب معالج ARM/ARM64 على هاتف أندرويد حقيقي (أو اربط Real-Debrid/TorBox).",
                messageEn = "Native libtorrent4j P2P requires an ARM/ARM64 Android device (or connect Real-Debrid/TorBox).",
                isRecoverable = false
            )
            _engineState.value = err
            return@withContext Result.failure(IllegalStateException(err.messageEn))
        }
        if (settingsConfig.wifiOnlyP2p && !isOnWifi(ctx)) {
            val err = TorrentEngineState.Error(
                messageAr = "تم تفعيل وضع «التورنت عبر Wi-Fi فقط» — اتصل بشبكة Wi-Fi أو عدّل الخيار في الإعدادات.",
                messageEn = "Wi-Fi-only P2P mode is enabled. Connect to Wi-Fi or adjust it in Settings."
            )
            _engineState.value = err
            return@withContext Result.failure(IllegalStateException(err.messageEn))
        }

        val infoHash = TorrentPieceScheduler.extractInfoHash(magnetUri)
            ?: return@withContext Result.failure(IllegalArgumentException("رابط Magnet غير صالح"))

        stopCurrentSession(deleteFiles = false)
        cancelledFlag.set(false)
        enforceCacheQuota()

        _engineState.value = TorrentEngineState.FetchingMetadata(infoHash, displayName.ifBlank { infoHash.take(10) })
        _metrics.value = TorrentSessionMetrics(
            activeInfoHash = infoHash,
            fileName = displayName.ifBlank { infoHash.take(10) },
            stateLabelAr = "جارٍ جلب بيانات التورنت...",
            stateLabelEn = "Fetching torrent metadata...",
            isNativeAvailable = true
        )
        runCatching { TorrentForegroundService.startOrUpdate(ctx, displayName.ifBlank { "CINAR P2P" }, "جارٍ الاتصال بالمتصلين...", 0) }

        return@withContext try {
            val fullMagnet = enrichMagnetWithTrackers(magnetUri)
            val saveDir = File(cacheRootDir(), infoHash).apply { mkdirs() }
            if (!isSafeChildFile(cacheRootDir(), saveDir)) {
                throw SecurityException("Invalid torrent cache path")
            }

            val mgr = ensureSession()
            val params = AddTorrentParams.parseMagnetUri(fullMagnet)
            params.setSavePath(saveDir.absolutePath)
            params.setFlags(params.getFlags().and_(TorrentFlags.AUTO_MANAGED.inv()))
            val ec = org.libtorrent4j.swig.error_code()
            val added = mgr.swig().add_torrent(params.swig(), ec)
            if (ec.value() != 0) {
                throw IllegalStateException("Failed to add magnet torrent: ${ec.message()}")
            }
            val handle = TorrentHandle(added)
            activeHandle = handle
            handle.resume()

            awaitMetadataAndPrepare(
                handle = handle,
                infoHash = infoHash,
                saveDir = saveDir,
                preferredFileIndex = preferredFileIndex,
                season = season,
                episode = episode
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            val err = TorrentEngineState.Error(
                messageAr = t.localizedMessage ?: "تعذر بدء بث التورنت P2P",
                messageEn = t.localizedMessage ?: "Failed to start P2P stream"
            )
            _engineState.value = err
            _metrics.value = _metrics.value.copy(errorText = err.messageAr, stateLabelAr = "خطأ", stateLabelEn = "Error")
            runCatching { TorrentForegroundService.stop(ctx) }
            Result.failure(t)
        }
    }

    /**
     * Starts progressive streaming directly from raw `.torrent` file bytes.
     */
    suspend fun startTorrentFileStream(
        torrentBytes: ByteArray,
        displayName: String = "",
        preferredFileIndex: Int? = null,
        season: Int? = null,
        episode: Int? = null
    ): Result<TorrentEngineState.Ready> = withContext(Dispatchers.IO) {
        val ctx = appContext ?: return@withContext Result.failure(IllegalStateException("TorrentEngine not initialized"))
        if (!isNativeLibrarySupported()) {
            return@withContext Result.failure(IllegalStateException("Native libtorrent4j requires ARM/ARM64 device"))
        }
        if (settingsConfig.wifiOnlyP2p && !isOnWifi(ctx)) {
            return@withContext Result.failure(IllegalStateException("Wi-Fi-only P2P mode is enabled"))
        }
        return@withContext try {
            val info = TorrentInfo(torrentBytes)
            val infoHash = info.infoHash().toHex().lowercase()
            stopCurrentSession(deleteFiles = false)
            cancelledFlag.set(false)
            enforceCacheQuota()

            val saveDir = File(cacheRootDir(), infoHash).apply { mkdirs() }
            val mgr = ensureSession()
            val params = AddTorrentParams()
            params.setTorrentInfo(info)
            params.setSavePath(saveDir.absolutePath)
            val ec = org.libtorrent4j.swig.error_code()
            val added = mgr.swig().add_torrent(params.swig(), ec)
            if (ec.value() != 0) {
                throw IllegalStateException("Failed to add torrent file: ${ec.message()}")
            }
            val handle = TorrentHandle(added)
            activeHandle = handle
            handle.resume()
            _engineState.value = TorrentEngineState.FetchingMetadata(infoHash, displayName.ifBlank { info.name() })
            awaitMetadataAndPrepare(handle, infoHash, saveDir, preferredFileIndex, season, episode)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    private suspend fun awaitMetadataAndPrepare(
        handle: TorrentHandle,
        infoHash: String,
        saveDir: File,
        preferredFileIndex: Int?,
        season: Int?,
        episode: Int?
    ): Result<TorrentEngineState.Ready> {
        val ctx = appContext ?: return Result.failure(IllegalStateException("No context"))
        // 1. Wait for metadata (up to 45s)
        var waitedMs = 0L
        while (handle.isValid && handle.torrentFile() == null && waitedMs < 45_000L && !cancelledFlag.get()) {
            delay(300L)
            waitedMs += 300L
            val st = handle.status()
            _metrics.value = _metrics.value.copy(
                seeders = st.numSeeds(),
                peers = st.numPeers(),
                downloadRateBytesPerSec = st.downloadPayloadRate().toLong()
            )
        }
        if (cancelledFlag.get()) return Result.failure(CancellationException("Cancelled"))
        val info = handle.torrentFile()
            ?: return Result.failure(IllegalStateException("لم تتوفر بيانات التورنت (تأكد من وجود Seeders واتصال الشبكة)"))

        // 2. Select best video file and ignore non-video / sample files
        val entries = buildFileEntries(info)
        val chosen = TorrentPieceScheduler.selectBestVideoFile(entries, preferredFileIndex, season, episode)
            ?: return Result.failure(IllegalStateException("لم يُعثر على ملف فيديو قابل للتشغيل داخل هذا التورنت"))

        applySingleFileSelection(handle, info.numFiles(), chosen.index)
        activeFileEntry = chosen
        activePieceLengthBytes = info.pieceLength().toLong().coerceAtLeast(1L)
        activeFileOffsetBytes = computeFileOffsetInTorrent(info, chosen.index)

        val localFile = File(saveDir, chosen.relativePath)
        if (!isSafeChildFile(cacheRootDir(), localFile)) {
            return Result.failure(SecurityException("Unsafe file path inside torrent"))
        }
        activeLocalFile = localFile

        // Prioritize header + tail + initial sequential window for instant progressive startup
        prioritizeForReadPosition(0L)

        // 3. Wait until minimum verified initial bytes are actually downloaded (never fake Ready!)
        var bufWaitMs = 0L
        val minBytes = 2L * 1024 * 1024
        while (handle.isValid && !cancelledFlag.get() && bufWaitMs < 60_000L) {
            val st = handle.status()
            val ready = TorrentPieceScheduler.isReadyForPlayback(
                fileSizeBytes = chosen.sizeBytes,
                havePieces = { idx -> handle.havePiece(idx) },
                fileFirstPiece = chosen.firstPiece,
                fileLastPiece = chosen.lastPiece,
                pieceLengthBytes = activePieceLengthBytes,
                minimumBytesRequired = minBytes
            )
            val pct = computeInitialBufferPercent(handle, chosen, activePieceLengthBytes, minBytes)
            _engineState.value = TorrentEngineState.Buffering(
                infoHash = infoHash,
                fileName = chosen.name,
                readinessPercent = pct,
                seeders = st.numSeeds(),
                peers = st.numPeers(),
                downloadRateBytesPerSec = st.downloadPayloadRate().toLong()
            )
            _metrics.value = _metrics.value.copy(
                fileName = chosen.name,
                totalSizeBytes = chosen.sizeBytes,
                downloadedBytes = st.totalDone(),
                seeders = st.numSeeds(),
                peers = st.numPeers(),
                downloadRateBytesPerSec = st.downloadPayloadRate().toLong(),
                uploadRateBytesPerSec = st.uploadPayloadRate().toLong(),
                progressPercent = (st.progress() * 100f).toInt().coerceIn(0, 100),
                bufferedAheadPercent = pct,
                stateLabelAr = if (st.numSeeds() == 0 && st.numPeers() == 0) "جارٍ البحث عن مصادر (Seeders)..." else "تحضير البث $pct%",
                stateLabelEn = if (st.numSeeds() == 0 && st.numPeers() == 0) "Searching for seeders..." else "Buffering $pct%"
            )
            TorrentForegroundService.startOrUpdate(
                ctx,
                chosen.name,
                "${TorrentPieceScheduler.formatSpeed(st.downloadPayloadRate().toLong())} • ${st.numSeeds()} متصل",
                pct
            )
            if (ready && localFile.exists()) {
                startMetricsLoop(infoHash, chosen)
                val readyState = TorrentEngineState.Ready(
                    infoHash = infoHash,
                    fileIndex = chosen.index,
                    fileName = chosen.name,
                    fileSizeBytes = chosen.sizeBytes,
                    localFilePath = localFile.absolutePath,
                    streamUri = "cinar-torrent://$infoHash/${chosen.index}"
                )
                _engineState.value = readyState
                return Result.success(readyState)
            }
            delay(350L)
            bufWaitMs += 350L
        }
        return if (cancelledFlag.get()) {
            Result.failure(CancellationException("Cancelled"))
        } else {
            Result.failure(IllegalStateException("لا توجد مصادر (Seeders) كافية لبدء التشغيل حالياً"))
        }
    }

    private fun onMetadataAvailable(handle: TorrentHandle) {
        // Triggered on libtorrent alert thread; kept lightweight.
        if (handle.isValid && activeHandle == null) activeHandle = handle
    }

    private fun applySingleFileSelection(handle: TorrentHandle, numFiles: Int, chosenIndex: Int) {
        val priorities = Array(numFiles) { idx ->
            if (idx == chosenIndex) Priority.TOP_PRIORITY else Priority.IGNORE
        }
        handle.prioritizeFiles(priorities)
    }

    private fun buildFileEntries(info: TorrentInfo): List<TorrentFileEntry> {
        val fs = info.files()
        val pieceLen = info.pieceLength().toLong().coerceAtLeast(1L)
        val totalPieces = info.numPieces().coerceAtLeast(1)
        val out = ArrayList<TorrentFileEntry>(fs.numFiles())
        var runningOffset = 0L
        for (i in 0 until fs.numFiles()) {
            val path = fs.filePath(i)
            val name = fs.fileName(i)
            val size = fs.fileSize(i)
            val firstPiece = (runningOffset / pieceLen).toInt().coerceIn(0, totalPieces - 1)
            val endByte = (runningOffset + size - 1L).coerceAtLeast(runningOffset)
            val lastPiece = (endByte / pieceLen).toInt().coerceIn(firstPiece, totalPieces - 1)
            out.add(
                TorrentFileEntry(
                    index = i,
                    name = name,
                    relativePath = path,
                    sizeBytes = size,
                    firstPiece = firstPiece,
                    lastPiece = lastPiece,
                    isVideoFile = TorrentPieceScheduler.isVideoFileName(name)
                )
            )
            runningOffset += size
        }
        return out
    }

    private fun computeFileOffsetInTorrent(info: TorrentInfo, targetIndex: Int): Long {
        val fs = info.files()
        var offset = 0L
        for (i in 0 until targetIndex.coerceAtMost(fs.numFiles())) {
            offset += fs.fileSize(i)
        }
        return offset
    }

    private fun computeInitialBufferPercent(
        handle: TorrentHandle,
        entry: TorrentFileEntry,
        pieceLen: Long,
        minBytes: Long
    ): Int {
        val targetBytes = minOf(minBytes, entry.sizeBytes.coerceAtLeast(1L))
        val required = ((targetBytes + pieceLen - 1L) / pieceLen).toInt().coerceAtLeast(1)
        var have = 0
        for (i in 0 until required) {
            val p = (entry.firstPiece + i).coerceAtMost(entry.lastPiece)
            if (handle.havePiece(p)) have++
        }
        return ((have * 100) / required).coerceIn(0, 100)
    }

    /**
     * Adjusts libtorrent piece priorities dynamically around any seek/read byte position.
     */
    fun prioritizeForReadPosition(bytePosition: Long) {
        val handle = activeHandle ?: return
        val entry = activeFileEntry ?: return
        if (!handle.isValid || activePieceLengthBytes <= 0L) return
        val plan = TorrentPieceScheduler.computePriorityWindow(
            fileFirstPiece = entry.firstPiece,
            fileLastPiece = entry.lastPiece,
            fileOffsetBytes = activeFileOffsetBytes,
            pieceLengthBytes = activePieceLengthBytes,
            readBytePosition = bytePosition
        )
        runCatching {
            plan.immediatePieces.forEachIndexed { idx, piece ->
                handle.piecePriority(piece, Priority.TOP_PRIORITY)
                handle.setPieceDeadline(piece, 150 + idx * 120)
            }
            plan.lookaheadPieces.forEachIndexed { idx, piece ->
                handle.piecePriority(piece, Priority.SIX)
                handle.setPieceDeadline(piece, 1500 + idx * 250)
            }
        }
    }

    /**
     * Blocks safely on an IO reader thread until the requested byte position's piece is actually on disk.
     * Supports clean interruption when Media3 seeks or closes the DataSource.
     */
    fun awaitByteAvailable(bytePosition: Long, isCancelled: () -> Boolean, timeoutMs: Long = 30_000L): Boolean {
        val handle = activeHandle ?: return false
        val entry = activeFileEntry ?: return false
        if (!handle.isValid || activePieceLengthBytes <= 0L) return false
        val targetPiece = ((activeFileOffsetBytes + bytePosition.coerceAtLeast(0L)) / activePieceLengthBytes)
            .toInt()
            .coerceIn(entry.firstPiece, entry.lastPiece)

        if (handle.havePiece(targetPiece)) return true
        prioritizeForReadPosition(bytePosition)
        val startMs = System.currentTimeMillis()
        while (!isCancelled() && !cancelledFlag.get() && handle.isValid) {
            if (handle.havePiece(targetPiece)) return true
            if (System.currentTimeMillis() - startMs >= timeoutMs) return false
            try {
                Thread.sleep(100L)
            } catch (_: InterruptedException) {
                return false
            }
        }
        return false
    }

    fun getActiveLocalFile(): File? = activeLocalFile
    fun getActiveFileSize(): Long = activeFileEntry?.sizeBytes ?: 0L

    private fun startMetricsLoop(infoHash: String, entry: TorrentFileEntry) {
        monitorJob?.cancel()
        monitorJob = scope.launch {
            while (isActive && !cancelledFlag.get()) {
                val h = activeHandle
                if (h == null || !h.isValid) break
                val st = h.status()
                val paused = st.flags().and_(TorrentFlags.PAUSED).non_zero()
                val pct = (st.progress() * 100f).toInt().coerceIn(0, 100)
                _metrics.value = _metrics.value.copy(
                    activeInfoHash = infoHash,
                    fileName = entry.name,
                    downloadRateBytesPerSec = st.downloadPayloadRate().toLong(),
                    uploadRateBytesPerSec = st.uploadPayloadRate().toLong(),
                    seeders = st.numSeeds(),
                    peers = st.numPeers(),
                    totalSizeBytes = entry.sizeBytes,
                    downloadedBytes = st.totalDone(),
                    progressPercent = pct,
                    bufferedAheadPercent = pct,
                    isPaused = paused,
                    stateLabelAr = if (paused) "متوقف مؤقتاً" else "بث P2P نشط",
                    stateLabelEn = if (paused) "Paused" else "P2P Active"
                )
                appContext?.let { ctx ->
                    TorrentForegroundService.startOrUpdate(
                        ctx,
                        entry.name,
                        "${TorrentPieceScheduler.formatSpeed(st.downloadPayloadRate().toLong())} • ${st.numSeeds()} متصل",
                        pct
                    )
                }
                delay(1_000L)
            }
        }
    }

    fun pauseCurrent() {
        activeHandle?.takeIf { it.isValid }?.pause()
        val hash = _metrics.value.activeInfoHash ?: return
        _metrics.value = _metrics.value.copy(isPaused = true, stateLabelAr = "متوقف مؤقتاً", stateLabelEn = "Paused")
        _engineState.value = TorrentEngineState.Paused(hash, _metrics.value.fileName)
    }

    fun resumeCurrent() {
        activeHandle?.takeIf { it.isValid }?.resume()
        _metrics.value = _metrics.value.copy(isPaused = false, stateLabelAr = "بث P2P نشط", stateLabelEn = "P2P Active")
    }

    fun stopCurrentSession(deleteFiles: Boolean = false) {
        cancelledFlag.set(true)
        monitorJob?.cancel()
        monitorJob = null
        val handle = activeHandle
        activeHandle = null
        activeFileEntry = null
        activeLocalFile = null
        if (handle != null && handle.isValid) {
            runCatching {
                session?.remove(handle)
            }
        }
        if (deleteFiles) {
            clearCache()
        }
        _engineState.value = TorrentEngineState.Idle
        _metrics.value = TorrentSessionMetrics(isNativeAvailable = nativeLibLoaded ?: true)
        appContext?.let { TorrentForegroundService.stop(it) }
    }

    private val pendingTorrentBytes = java.util.concurrent.ConcurrentHashMap<String, ByteArray>()

    fun registerPendingTorrentBytes(infoHash: String, bytes: ByteArray): String {
        // Keep registry bounded so memory stays small
        if (pendingTorrentBytes.size >= 5) {
            pendingTorrentBytes.keys.firstOrNull()?.let { pendingTorrentBytes.remove(it) }
        }
        pendingTorrentBytes[infoHash.lowercase()] = bytes
        return "cinar-torrent-file://${infoHash.lowercase()}"
    }

    fun getPendingTorrentBytes(tokenUri: String): ByteArray? {
        val hash = tokenUri
            .removePrefix("cinar-torrent-file://")
            .substringBefore("#")
            .trim()
            .lowercase()
        return pendingTorrentBytes[hash]
    }

    fun parsePreferredFileIndex(uri: String): Int? {
        val idx = uri.indexOf("#file=")
        if (idx < 0) return null
        return uri.substring(idx + 6).trim().toIntOrNull()
    }

    /**
     * Parses raw `.torrent` file bytes to show available video files before playback begins.
     */
    fun inspectTorrentFile(torrentBytes: ByteArray): Result<TorrentInspectResult> {
        if (torrentBytes.isEmpty() || torrentBytes.size > 5 * 1024 * 1024) {
            return Result.failure(IllegalArgumentException("حجم ملف التورنت غير صالح (الحد الأقصى 5MB)"))
        }
        if (!isNativeLibrarySupported()) {
            return Result.failure(
                IllegalStateException("معاينة ملفات .torrent تتطلب جهاز Android بمعالج ARM/ARM64.")
            )
        }
        return runCatching {
            val info = TorrentInfo(torrentBytes)
            val hash = info.infoHash().toHex().lowercase()
            val files = buildFileEntries(info).filter { it.isVideoFile }.sortedByDescending { it.sizeBytes }
            val token = registerPendingTorrentBytes(hash, torrentBytes)
            TorrentInspectResult(
                infoHash = hash,
                torrentName = info.name().ifBlank { hash.take(12) },
                files = files,
                tokenUri = token
            )
        }
    }

    fun clearCache(): Long {
        val dir = runCatching { cacheRootDir() }.getOrNull() ?: return 0L
        var removed = 0L
        dir.listFiles()?.forEach { child ->
            removed += child.walkBottomUp().filter { it.isFile }.sumOf { it.length() }
            runCatching { child.deleteRecursively() }
        }
        return removed
    }

    fun currentCacheBytes(): Long {
        val dir = runCatching { cacheRootDir() }.getOrNull() ?: return 0L
        return dir.walkBottomUp().filter { it.isFile }.sumOf { it.length() }
    }

    fun listCachedTorrents(): List<CachedTorrentItem> {
        val root = runCatching { cacheRootDir() }.getOrNull() ?: return emptyList()
        return root.listFiles()
            ?.filter { it.isDirectory && isSafeChildFile(root, it) }
            ?.map { dir ->
                val files = dir.walkBottomUp().filter { it.isFile }.toList()
                val size = files.sumOf { it.length() }
                val mainName = files.maxByOrNull { it.length() }?.name ?: dir.name.take(12)
                CachedTorrentItem(
                    infoHash = dir.name,
                    displayName = mainName,
                    sizeBytes = size,
                    fileCount = files.size,
                    lastModifiedMs = dir.lastModified()
                )
            }
            ?.sortedByDescending { it.lastModifiedMs }
            .orEmpty()
    }

    fun deleteCachedTorrent(infoHash: String): Boolean {
        val clean = infoHash.trim().lowercase()
        if (clean.isBlank() || clean.contains('/') || clean.contains('\\') || clean.contains("..")) return false
        val root = runCatching { cacheRootDir() }.getOrNull() ?: return false
        val target = File(root, clean)
        if (!target.exists() || !isSafeChildFile(root, target)) return false
        if (_metrics.value.activeInfoHash.equals(clean, ignoreCase = true)) {
            stopCurrentSession(deleteFiles = false)
        }
        return runCatching { target.deleteRecursively() }.getOrDefault(false)
    }

    fun updateCacheCapMb(capMb: Int) {
        settingsConfig = settingsConfig.copy(maxCacheSizeMb = capMb.coerceIn(256, 16384))
        scope.launch { enforceCacheQuota() }
    }

    private fun enforceCacheQuota() {
        val root = runCatching { cacheRootDir() }.getOrNull() ?: return
        val maxBytes = settingsConfig.maxCacheSizeMb.coerceAtLeast(256).toLong() * 1024L * 1024L
        var total = currentCacheBytes()
        if (total <= maxBytes) return
        val dirs = root.listFiles()?.filter { it.isDirectory }?.sortedBy { it.lastModified() }.orEmpty()
        for (dir in dirs) {
            if (total <= maxBytes) break
            val dirSize = dir.walkBottomUp().filter { it.isFile }.sumOf { it.length() }
            if (runCatching { dir.deleteRecursively() }.getOrDefault(false)) {
                total -= dirSize
            }
        }
    }

    private fun enrichMagnetWithTrackers(magnetUri: String): String {
        if (magnetUri.contains("tr=", ignoreCase = true)) return magnetUri
        val encoded = defaultTrackers.joinToString("&") {
            "tr=" + java.net.URLEncoder.encode(it, "UTF-8")
        }
        return if (magnetUri.contains("?")) "$magnetUri&$encoded" else "$magnetUri?$encoded"
    }
}
