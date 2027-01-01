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
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/**
 * Independent native BitTorrent P2P streaming engine powered by libtorrent4j 2.1.x.
 * Thread-safe JNI access with generation guards, sequential piece prioritization,
 * random-access seeking, strict cache confinement, and graceful ARM-native guard.
 */
object TorrentEngine {

    private val defaultTrackers = listOf(
        "udp://tracker.opentrackr.org:1337/announce",
        "udp://open.stealth.si:80/announce",
        "udp://tracker.torrent.eu.org:451/announce",
        "udp://tracker.openbittorrent.com:6969/announce",
        "udp://exodus.desync.com:6969/announce",
        "udp://open.demonii.com:1337/announce",
        "udp://tracker.bitsearch.to:1337/announce",
        "udp://open.tracker.cl:1337/announce",
        "wss://tracker.openwebtorrent.com",
        "https://tracker.tamersunion.org:443/announce"
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sessionLock = ReentrantLock()
    private val activeSessionGen = AtomicLong(0L)
    private var appContext: Context? = null
    @Volatile private var session: SessionManager? = null
    @Volatile private var monitorJob: Job? = null
    @Volatile private var activeHandle: TorrentHandle? = null
    @Volatile private var activeFileEntry: TorrentFileEntry? = null
    @Volatile private var activeFileOffsetBytes: Long = 0L
    @Volatile private var activePieceLengthBytes: Long = 0L
    @Volatile private var activeLocalFile: File? = null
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

    private fun isOnWifi(context: Context): Boolean = runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return@runCatching true
        val net = cm.activeNetwork ?: return@runCatching false
        val caps = cm.getNetworkCapabilities(net) ?: return@runCatching false
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }.getOrDefault(true)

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
                runCatching {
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
            }
        })
        try {
            manager.start(SessionParams(settingsPack))
            session = manager
        } catch (t: Throwable) {
            session = null
            throw t
        }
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

        val sessionGen = activeSessionGen.incrementAndGet()
        stopCurrentSessionInternal(deleteFiles = false)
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

            val handle = sessionLock.withLock {
                if (cancelledFlag.get() || activeSessionGen.get() != sessionGen) {
                    throw CancellationException("Session replaced")
                }
                val mgr = ensureSession()
                val params = AddTorrentParams.parseMagnetUri(fullMagnet)
                params.setSavePath(saveDir.absolutePath)
                params.setFlags(params.getFlags().and_(TorrentFlags.AUTO_MANAGED.inv()))
                val ec = org.libtorrent4j.swig.error_code()
                val added = mgr.swig().add_torrent(params.swig(), ec)
                if (ec.value() != 0 || !added.is_valid) {
                    throw IllegalStateException("Failed to add magnet torrent: ${ec.message()}")
                }
                TorrentHandle(added).also { h ->
                    activeHandle = h
                    if (h.isValid) h.resume()
                }
            }

            awaitMetadataAndPrepare(
                handle = handle,
                sessionGen = sessionGen,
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
            val sessionGen = activeSessionGen.incrementAndGet()
            stopCurrentSessionInternal(deleteFiles = false)
            cancelledFlag.set(false)
            enforceCacheQuota()

            val saveDir = File(cacheRootDir(), infoHash).apply { mkdirs() }
            val handle = sessionLock.withLock {
                if (cancelledFlag.get() || activeSessionGen.get() != sessionGen) {
                    throw CancellationException("Session replaced")
                }
                val mgr = ensureSession()
                val params = AddTorrentParams()
                params.setTorrentInfo(info)
                params.setSavePath(saveDir.absolutePath)
                val ec = org.libtorrent4j.swig.error_code()
                val added = mgr.swig().add_torrent(params.swig(), ec)
                if (ec.value() != 0 || !added.is_valid) {
                    throw IllegalStateException("Failed to add torrent file: ${ec.message()}")
                }
                TorrentHandle(added).also { h ->
                    activeHandle = h
                    if (h.isValid) h.resume()
                }
            }
            _engineState.value = TorrentEngineState.FetchingMetadata(infoHash, displayName.ifBlank { info.name() })
            _metrics.value = TorrentSessionMetrics(
                activeInfoHash = infoHash,
                fileName = displayName.ifBlank { info.name() },
                stateLabelAr = "جارٍ تجهيز ملف التورنت...",
                stateLabelEn = "Preparing torrent file...",
                isNativeAvailable = true
            )
            runCatching { TorrentForegroundService.startOrUpdate(ctx, displayName.ifBlank { info.name() }, "جارٍ تجهيز البث...", 0) }
            awaitMetadataAndPrepare(handle, sessionGen, infoHash, saveDir, preferredFileIndex, season, episode)
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            val err = TorrentEngineState.Error(
                messageAr = t.localizedMessage ?: "تعذر بدء بث ملف التورنت P2P",
                messageEn = t.localizedMessage ?: "Failed to start .torrent stream"
            )
            _engineState.value = err
            _metrics.value = _metrics.value.copy(errorText = err.messageAr, stateLabelAr = "خطأ", stateLabelEn = "Error")
            runCatching { TorrentForegroundService.stop(ctx) }
            Result.failure(t)
        }
    }

    private suspend fun awaitMetadataAndPrepare(
        handle: TorrentHandle,
        sessionGen: Long,
        infoHash: String,
        saveDir: File,
        preferredFileIndex: Int?,
        season: Int?,
        episode: Int?
    ): Result<TorrentEngineState.Ready> {
        val ctx = appContext ?: return Result.failure(IllegalStateException("No context"))
        fun isGenAlive(): Boolean = !cancelledFlag.get() && activeSessionGen.get() == sessionGen

        // 1. Wait for metadata (up to 45s) with thread-safe JNI locking
        var waitedMs = 0L
        var metaInfo: TorrentInfo? = null
        while (isGenAlive() && waitedMs < 45_000L) {
            var stillValid = false
            var seeds = 0
            var peers = 0
            var rate = 0L
            sessionLock.withLock {
                if (isGenAlive() && runCatching { handle.isValid }.getOrDefault(false)) {
                    stillValid = true
                    metaInfo = runCatching { handle.torrentFile() }.getOrNull()
                    val st = runCatching { handle.status() }.getOrNull()
                    if (st != null) {
                        seeds = st.numSeeds()
                        peers = st.numPeers()
                        rate = st.downloadPayloadRate().toLong()
                    }
                }
            }
            if (!stillValid || metaInfo != null) break
            _metrics.value = _metrics.value.copy(
                seeders = seeds,
                peers = peers,
                downloadRateBytesPerSec = rate
            )
            delay(280L)
            waitedMs += 280L
        }
        if (!isGenAlive()) return Result.failure(CancellationException("Cancelled"))
        val info = metaInfo
            ?: return Result.failure(IllegalStateException("لم تتوفر بيانات التورنت (تأكد من وجود Seeders واتصال الشبكة)"))

        // 2. Select best video file and ignore non-video / sample files
        val entries = buildFileEntries(info)
        val chosen = TorrentPieceScheduler.selectBestVideoFile(entries, preferredFileIndex, season, episode)
            ?: return Result.failure(IllegalStateException("لم يُعثر على ملف فيديو قابل للتشغيل داخل هذا التورنت"))

        sessionLock.withLock {
            if (!isGenAlive() || !runCatching { handle.isValid }.getOrDefault(false)) {
                return Result.failure(CancellationException("Cancelled"))
            }
            runCatching { applySingleFileSelection(handle, info.numFiles(), chosen.index) }
            activeFileEntry = chosen
            activePieceLengthBytes = info.pieceLength().toLong().coerceAtLeast(1L)
            activeFileOffsetBytes = computeFileOffsetInTorrent(info, chosen.index)
        }

        val localFile = File(saveDir, chosen.relativePath)
        if (!isSafeChildFile(cacheRootDir(), localFile)) {
            return Result.failure(SecurityException("Unsafe file path inside torrent"))
        }
        activeLocalFile = localFile

        // Prioritize header + tail + initial sequential window for instant progressive startup
        prioritizeForReadPosition(0L)

        // 3. Wait until minimum verified initial bytes are actually downloaded
        var bufWaitMs = 0L
        val minBytes = 2L * 1024 * 1024
        while (isGenAlive() && bufWaitMs < 60_000L) {
            var valid = false
            var ready = false
            var pct = 0
            var seeds = 0
            var peers = 0
            var dlRate = 0L
            var ulRate = 0L
            var totalDone = 0L
            var overallPct = 0

            sessionLock.withLock {
                if (isGenAlive() && runCatching { handle.isValid }.getOrDefault(false)) {
                    valid = true
                    val st = runCatching { handle.status() }.getOrNull()
                    ready = runCatching {
                        TorrentPieceScheduler.isReadyForPlayback(
                            fileSizeBytes = chosen.sizeBytes,
                            havePieces = { idx -> runCatching { handle.havePiece(idx) }.getOrDefault(false) },
                            fileFirstPiece = chosen.firstPiece,
                            fileLastPiece = chosen.lastPiece,
                            pieceLengthBytes = activePieceLengthBytes,
                            minimumBytesRequired = minBytes
                        )
                    }.getOrDefault(false)
                    pct = runCatching {
                        computeInitialBufferPercent(handle, chosen, activePieceLengthBytes, minBytes)
                    }.getOrDefault(0)
                    if (st != null) {
                        seeds = st.numSeeds()
                        peers = st.numPeers()
                        dlRate = st.downloadPayloadRate().toLong()
                        ulRate = st.uploadPayloadRate().toLong()
                        totalDone = st.totalDone()
                        overallPct = (st.progress() * 100f).toInt().coerceIn(0, 100)
                    }
                }
            }
            if (!valid || !isGenAlive()) break

            _engineState.value = TorrentEngineState.Buffering(
                infoHash = infoHash,
                fileName = chosen.name,
                readinessPercent = pct,
                seeders = seeds,
                peers = peers,
                downloadRateBytesPerSec = dlRate
            )
            _metrics.value = _metrics.value.copy(
                fileName = chosen.name,
                totalSizeBytes = chosen.sizeBytes,
                downloadedBytes = totalDone,
                seeders = seeds,
                peers = peers,
                downloadRateBytesPerSec = dlRate,
                uploadRateBytesPerSec = ulRate,
                progressPercent = overallPct,
                bufferedAheadPercent = pct,
                stateLabelAr = if (seeds == 0 && peers == 0) "جارٍ البحث عن مصادر (Seeders)..." else "تحضير البث $pct%",
                stateLabelEn = if (seeds == 0 && peers == 0) "Searching for seeders..." else "Buffering $pct%"
            )
            runCatching {
                TorrentForegroundService.startOrUpdate(
                    ctx,
                    chosen.name,
                    "${TorrentPieceScheduler.formatSpeed(dlRate)} • $seeds متصل",
                    pct
                )
            }
            if (ready && localFile.exists()) {
                startMetricsLoop(sessionGen, infoHash, chosen)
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
            delay(320L)
            bufWaitMs += 320L
        }
        return if (!isGenAlive()) {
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
        if (numFiles <= 0 || chosenIndex !in 0 until numFiles) return
        val priorities = Array(numFiles) { idx ->
            if (idx == chosenIndex) Priority.TOP_PRIORITY else Priority.IGNORE
        }
        runCatching { handle.prioritizeFiles(priorities) }
    }

    private fun buildFileEntries(info: TorrentInfo): List<TorrentFileEntry> {
        val fs = info.files()
        val count = fs.numFiles()
        if (count <= 0) return emptyList()
        val pieceLen = info.pieceLength().toLong().coerceAtLeast(1L)
        val totalPieces = info.numPieces().coerceAtLeast(1)
        val out = ArrayList<TorrentFileEntry>(count)
        var runningOffset = 0L
        for (i in 0 until count) {
            val path = fs.filePath(i)
            val name = fs.fileName(i)
            val safeSize = fs.fileSize(i).coerceAtLeast(0L)
            val firstPiece = (runningOffset / pieceLen).toInt().coerceIn(0, totalPieces - 1)
            val endByte = if (safeSize == 0L) runningOffset else (runningOffset + safeSize - 1L).coerceAtLeast(runningOffset)
            val lastPiece = (endByte / pieceLen).toInt().coerceIn(firstPiece, totalPieces - 1)
            out.add(
                TorrentFileEntry(
                    index = i,
                    name = name,
                    relativePath = path,
                    sizeBytes = safeSize,
                    firstPiece = firstPiece,
                    lastPiece = lastPiece,
                    isVideoFile = TorrentPieceScheduler.isVideoFileName(name)
                )
            )
            runningOffset += safeSize
        }
        return out
    }

    private fun computeFileOffsetInTorrent(info: TorrentInfo, targetIndex: Int): Long {
        val fs = info.files()
        var offset = 0L
        for (i in 0 until targetIndex.coerceIn(0, fs.numFiles())) {
            offset += fs.fileSize(i).coerceAtLeast(0L)
        }
        return offset
    }

    private fun computeInitialBufferPercent(
        handle: TorrentHandle,
        entry: TorrentFileEntry,
        pieceLen: Long,
        minBytes: Long
    ): Int {
        if (entry.firstPiece < 0 || entry.lastPiece < entry.firstPiece) return 0
        val targetBytes = minOf(minBytes, entry.sizeBytes.coerceAtLeast(1L))
        val required = ((targetBytes + pieceLen - 1L) / pieceLen).toInt().coerceAtLeast(1)
        var have = 0
        for (i in 0 until required) {
            val p = (entry.firstPiece + i).coerceAtMost(entry.lastPiece)
            if (runCatching { handle.havePiece(p) }.getOrDefault(false)) have++
        }
        return ((have * 100) / required).coerceIn(0, 100)
    }

    /**
     * Adjusts libtorrent piece priorities dynamically around any seek/read byte position.
     */
    fun prioritizeForReadPosition(bytePosition: Long) {
        sessionLock.withLock {
            if (cancelledFlag.get()) return
            val handle = activeHandle ?: return
            val entry = activeFileEntry ?: return
            if (!runCatching { handle.isValid }.getOrDefault(false) || activePieceLengthBytes <= 0L) return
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
                    handle.setPieceDeadline(piece, 120 + idx * 100)
                }
                plan.lookaheadPieces.forEachIndexed { idx, piece ->
                    handle.piecePriority(piece, Priority.SIX)
                    handle.setPieceDeadline(piece, 1200 + idx * 200)
                }
            }
        }
    }

    /**
     * Blocks safely on an IO reader thread until the requested byte position's piece is actually on disk.
     * Guards every JNI call with [sessionLock] so native handles cannot be freed mid-read.
     */
    fun awaitByteAvailable(bytePosition: Long, isCancelled: () -> Boolean, timeoutMs: Long = 30_000L): Boolean {
        val gen = activeSessionGen.get()
        val (targetPiece, initiallyReady) = sessionLock.withLock {
            if (cancelledFlag.get() || activeSessionGen.get() != gen) return false
            val handle = activeHandle ?: return false
            val entry = activeFileEntry ?: return false
            if (!runCatching { handle.isValid }.getOrDefault(false) || activePieceLengthBytes <= 0L) return false
            val piece = ((activeFileOffsetBytes + bytePosition.coerceAtLeast(0L)) / activePieceLengthBytes)
                .toInt()
                .coerceIn(entry.firstPiece, entry.lastPiece)
            piece to runCatching { handle.havePiece(piece) }.getOrDefault(false)
        }

        if (initiallyReady) return true
        prioritizeForReadPosition(bytePosition)

        val startMs = System.currentTimeMillis()
        while (!isCancelled() && !cancelledFlag.get() && activeSessionGen.get() == gen) {
            val status = sessionLock.withLock {
                if (cancelledFlag.get() || activeSessionGen.get() != gen) return@withLock -1
                val h = activeHandle ?: return@withLock -1
                if (!runCatching { h.isValid }.getOrDefault(false)) return@withLock -1
                if (runCatching { h.havePiece(targetPiece) }.getOrDefault(false)) 1 else 0
            }
            if (status == 1) return true
            if (status == -1) return false
            if (System.currentTimeMillis() - startMs >= timeoutMs) return false
            try {
                Thread.sleep(45L)
            } catch (_: InterruptedException) {
                return false
            }
        }
        return false
    }

    fun getActiveLocalFile(): File? = activeLocalFile
    fun getActiveFileSize(): Long = activeFileEntry?.sizeBytes ?: 0L
    fun isCancelledOrInactive(): Boolean = cancelledFlag.get() || activeHandle == null

    private fun startMetricsLoop(sessionGen: Long, infoHash: String, entry: TorrentFileEntry) {
        monitorJob?.cancel()
        monitorJob = scope.launch {
            while (isActive && !cancelledFlag.get() && activeSessionGen.get() == sessionGen) {
                var valid = false
                var paused = false
                var pct = 0
                var dlRate = 0L
                var ulRate = 0L
                var seeds = 0
                var peers = 0
                var totalDone = 0L

                sessionLock.withLock {
                    val h = activeHandle
                    if (h != null && !cancelledFlag.get() && activeSessionGen.get() == sessionGen && runCatching { h.isValid }.getOrDefault(false)) {
                        val st = runCatching { h.status() }.getOrNull()
                        if (st != null) {
                            valid = true
                            paused = st.flags().and_(TorrentFlags.PAUSED).non_zero()
                            pct = (st.progress() * 100f).toInt().coerceIn(0, 100)
                            dlRate = st.downloadPayloadRate().toLong()
                            ulRate = st.uploadPayloadRate().toLong()
                            seeds = st.numSeeds()
                            peers = st.numPeers()
                            totalDone = st.totalDone()
                        }
                    }
                }
                if (!valid) break

                _metrics.value = _metrics.value.copy(
                    activeInfoHash = infoHash,
                    fileName = entry.name,
                    downloadRateBytesPerSec = dlRate,
                    uploadRateBytesPerSec = ulRate,
                    seeders = seeds,
                    peers = peers,
                    totalSizeBytes = entry.sizeBytes,
                    downloadedBytes = totalDone,
                    progressPercent = pct,
                    bufferedAheadPercent = pct,
                    isPaused = paused,
                    stateLabelAr = if (paused) "متوقف مؤقتاً" else "بث P2P نشط",
                    stateLabelEn = if (paused) "Paused" else "P2P Active"
                )
                appContext?.let { ctx ->
                    runCatching {
                        val sub = if (paused) {
                            "متوقف مؤقتاً • $pct%"
                        } else {
                            "${TorrentPieceScheduler.formatSpeed(dlRate)} • $seeds متصل • $pct%"
                        }
                        TorrentForegroundService.startOrUpdate(
                            ctx,
                            entry.name,
                            sub,
                            pct,
                            isPaused = paused
                        )
                    }
                }
                delay(1_100L)
            }
        }
    }

    fun pauseCurrent() {
        sessionLock.withLock {
            runCatching { activeHandle?.takeIf { it.isValid }?.pause() }
        }
        val hash = _metrics.value.activeInfoHash ?: return
        val pct = _metrics.value.progressPercent
        _metrics.value = _metrics.value.copy(isPaused = true, stateLabelAr = "متوقف مؤقتاً", stateLabelEn = "Paused")
        _engineState.value = TorrentEngineState.Paused(hash, _metrics.value.fileName)
        appContext?.let { ctx ->
            runCatching {
                TorrentForegroundService.startOrUpdate(ctx, _metrics.value.fileName, "متوقف مؤقتاً • $pct%", pct, isPaused = true)
            }
        }
    }

    fun resumeCurrent() {
        sessionLock.withLock {
            runCatching { activeHandle?.takeIf { it.isValid }?.resume() }
        }
        val pct = _metrics.value.progressPercent
        _metrics.value = _metrics.value.copy(isPaused = false, stateLabelAr = "بث P2P نشط", stateLabelEn = "P2P Active")
        appContext?.let { ctx ->
            runCatching {
                TorrentForegroundService.startOrUpdate(ctx, _metrics.value.fileName, "جاري الاستئناف • $pct%", pct, isPaused = false)
            }
        }
    }

    /**
     * Safe asynchronous session shutdown for Compose `onDispose` so Main thread never blocks on native locks.
     */
    fun stopCurrentSessionAsync(deleteFiles: Boolean = false) {
        cancelledFlag.set(true)
        activeSessionGen.incrementAndGet()
        monitorJob?.cancel()
        monitorJob = null
        _engineState.value = TorrentEngineState.Idle
        _metrics.value = TorrentSessionMetrics(isNativeAvailable = nativeLibLoaded ?: true)
        appContext?.let { TorrentForegroundService.stop(it) }
        scope.launch {
            stopCurrentSessionInternal(deleteFiles = deleteFiles)
        }
    }

    fun stopCurrentSession(deleteFiles: Boolean = false) {
        cancelledFlag.set(true)
        activeSessionGen.incrementAndGet()
        monitorJob?.cancel()
        monitorJob = null
        _engineState.value = TorrentEngineState.Idle
        _metrics.value = TorrentSessionMetrics(isNativeAvailable = nativeLibLoaded ?: true)
        appContext?.let { TorrentForegroundService.stop(it) }
        stopCurrentSessionInternal(deleteFiles = deleteFiles)
    }

    private fun stopCurrentSessionInternal(deleteFiles: Boolean) {
        sessionLock.withLock {
            val handle = activeHandle
            activeHandle = null
            activeFileEntry = null
            activeLocalFile = null
            activeFileOffsetBytes = 0L
            activePieceLengthBytes = 0L
            if (handle != null && runCatching { handle.isValid }.getOrDefault(false)) {
                runCatching { session?.remove(handle) }
            }
        }
        if (deleteFiles) {
            clearCache()
        }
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

    fun resolveCachedVideoFile(infoHash: String): File? {
        val clean = infoHash.trim().lowercase()
        if (clean.isBlank() || clean.contains('/') || clean.contains('\\') || clean.contains("..")) return null
        val root = runCatching { cacheRootDir() }.getOrNull() ?: return null
        val targetDir = File(root, clean)
        if (!targetDir.exists() || !isSafeChildFile(root, targetDir)) return null
        return targetDir.walkBottomUp()
            .filter { it.isFile && TorrentPieceScheduler.isVideoFileName(it.name) && it.length() > 512_000L }
            .maxByOrNull { it.length() }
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
        val missing = defaultTrackers.filterNot { tracker ->
            val encodedTracker = java.net.URLEncoder.encode(tracker, "UTF-8")
            magnetUri.contains(tracker, ignoreCase = true) ||
                magnetUri.contains(encodedTracker, ignoreCase = true)
        }
        if (missing.isEmpty()) return magnetUri
        val encoded = missing.joinToString("&") {
            "tr=" + java.net.URLEncoder.encode(it, "UTF-8")
        }
        return if (magnetUri.contains("?")) "$magnetUri&$encoded" else "$magnetUri?$encoded"
    }
}
