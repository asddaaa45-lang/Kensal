package com.example.ui.screens

import android.app.Activity
import android.app.PictureInPictureParams
import android.content.Context
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.util.Rational
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HdrOn
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.ListAlt
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.SurroundSound
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.C
import androidx.media3.common.MediaItem as Media3Item
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.R
import com.example.core.CinarAudioPreset
import com.example.core.CinarStrings
import com.example.core.Episode
import com.example.core.LocalIsArabic
import com.example.core.LocalIsInPipMode
import com.example.core.MediaType
import com.example.core.PlayerSettings
import com.example.core.SkipMarkerState
import com.example.core.StreamSource
import com.example.core.SubtitleStyleSettings
import com.example.core.SubtitleTrack
import com.example.core.computeSkipMarkerState
import com.example.core.displaySubtitle
import com.example.core.displayTitle
import com.example.core.formatTimeMs
import com.example.data.repository.SubtitleEngine
import com.example.ui.PlayerLaunchSession
import com.example.ui.components.CinarCrestLogo
import com.example.ui.components.CinarGlowEmoji
import com.example.ui.components.CinarGlowIcon
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarP2pConsentDialog
import com.example.ui.components.CinarTorrentManagerSheet
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.LocalCinarVolumeController
import com.example.ui.components.cinarAnimatedLuxuryBorder
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarDanger
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveMuted
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.CinarWarmStone
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary
import com.example.ui.theme.LocalCinarReducedMotion
import com.example.ui.theme.resolveSubtitleFontFamily
import java.util.Locale
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, androidx.media3.common.util.UnstableApi::class)
@Composable
fun CinarPlayerScreen(
    session: PlayerLaunchSession,
    playerSettings: PlayerSettings,
    subtitleSettings: SubtitleStyleSettings,
    availableSubtitles: List<SubtitleTrack>,
    primarySubtitle: SubtitleTrack?,
    secondarySubtitle: SubtitleTrack?,
    subtitleEngine: SubtitleEngine,
    onBack: () -> Unit,
    onSaveProgress: (posMs: Long, durMs: Long, sourceName: String, sourceUrl: String, speed: Float) -> Unit,
    onAddBookmark: (timestampMs: Long, label: String) -> Unit,
    onSelectPrimarySub: (SubtitleTrack?) -> Unit,
    onSelectSecondarySub: (SubtitleTrack?) -> Unit,
    onOffsetChange: (deltaMs: Long, isAbsolute: Boolean) -> Unit,
    onToggleDualSub: (Boolean) -> Unit,
    onOpenSubtitleStudio: () -> Unit,
    onPlayEpisode: (Episode) -> Unit = {},
    onOpenExternalPlayer: (String, String) -> Unit = { _, _ -> },
    onUpdatePlayerSettings: ((PlayerSettings) -> PlayerSettings) -> Unit = {},
    onUpdateSubtitleSettings: ((SubtitleStyleSettings) -> SubtitleStyleSettings) -> Unit = {},
    onSearchArabicSubtitles: ((Int, String) -> Unit) -> Unit = {},
    p2pConsentApproved: Boolean = false,
    onApproveP2pSession: (Boolean) -> Unit = {},
    onMinimize: ((Long, Long) -> Unit)? = null
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val isArabic = LocalIsArabic.current
    fun tr(ar: String, en: String): String = if (isArabic) ar else en
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val reducedMotion = LocalCinarReducedMotion.current

    val audioManager = remember(context) { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVolume = remember(audioManager) { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }
    val volumeController = LocalCinarVolumeController.current
    val seekStepSec = playerSettings.seekStepSeconds.coerceIn(5, 60)
    val seekStepMs = seekStepSec * 1000L

    DisposableEffect(volumeController) {
        volumeController?.setPlayerActive(true)
        volumeController?.syncFromSystem()
        onDispose {
            volumeController?.setPlayerActive(false)
        }
    }

    val nextEpisode = remember(session.episodes, session.episode) {
        val current = session.episode ?: return@remember null
        val sorted = session.episodes.sortedWith(compareBy({ it.season }, { it.number }))
        val idx = sorted.indexOfFirst { it.season == current.season && it.number == current.number }
        if (idx >= 0 && idx < sorted.lastIndex) sorted[idx + 1] else null
    }
    var smartNextDismissed by remember(session.episode) { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val initialWindowBrightness = remember(activity) {
        activity?.window?.attributes?.screenBrightness ?: -1f
    }
    DisposableEffect(activity) {
        onDispose {
            activity?.window?.let { win ->
                val lp = win.attributes
                lp.screenBrightness = initialWindowBrightness
                win.attributes = lp
            }
        }
    }
    var brightnessLevel by remember {
        mutableFloatStateOf(
            activity?.window?.attributes?.screenBrightness?.takeIf { it > 0f } ?: 0.5f
        )
    }
    var volumeLevel by remember(audioManager, maxVolume) {
        mutableFloatStateOf(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVolume)
    }
    var gestureHudLabel by remember { mutableStateOf<String?>(null) }
    var gestureHudIsBrightness by remember { mutableStateOf(false) }
    var gestureHudValue by remember { mutableFloatStateOf(0f) }
    var quickActionToast by remember { mutableStateOf<String?>(null) }
    var quickActionEmoji by remember { mutableStateOf("✨") }
    var doubleTapSide by remember { mutableIntStateOf(0) } // -1 rewind, 1 forward
    var doubleTapAccumSec by remember { mutableIntStateOf(0) }

    var activeSourceIndex by remember { mutableIntStateOf(session.initialSourceIndex) }
    val activeSource = session.sources.getOrElse(activeSourceIndex) { session.sources.first() }

    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    val ticker = remember(session.item.id, session.episode?.id) { PlayerTickerState(session.resumePositionMs) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubTargetMs by remember { mutableLongStateOf(0L) }
    var videoWidth by remember { mutableIntStateOf(0) }
    var videoHeight by remember { mutableIntStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var controlsVisible by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var isLandscape by remember { mutableStateOf(false) }
    var showStatsHud by remember { mutableStateOf(false) }
    var showSourcesSheet by remember { mutableStateOf(false) }
    var showSubSheet by remember { mutableStateOf(false) }
    var showSpeedSheet by remember { mutableStateOf(false) }
    var showTimerSheet by remember { mutableStateOf(false) }
    var showAudioSheet by remember { mutableStateOf(false) }
    LaunchedEffect(volumeController) {
        val vc = volumeController ?: return@LaunchedEffect
        var lastSeq = vc.openEqTrigger.value
        vc.openEqTrigger.collect { seq ->
            if (seq > lastSeq) {
                lastSeq = seq
                showAudioSheet = true
            }
        }
    }
    var showEpisodesSheet by remember { mutableStateOf(false) }
    var showChaptersSheet by remember { mutableStateOf(false) }
    var showMoreToolsSheet by remember { mutableStateOf(false) }
    var showTorrentManagerSheet by remember { mutableStateOf(false) }
    var showRemainingTime by remember { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }
    var autoSyncPillText by remember { mutableStateOf<String?>(null) }
    var lastAutoSyncedSubId by remember(session.item.id) { mutableStateOf<String?>(null) }
    LaunchedEffect(primarySubtitle?.id, secondarySubtitle?.id) {
        val sub = primarySubtitle ?: run {
            lastAutoSyncedSubId = null
            return@LaunchedEffect
        }
        val sig = "${sub.id}|${secondarySubtitle?.id.orEmpty()}"
        if (sig != lastAutoSyncedSubId) {
            lastAutoSyncedSubId = sig
            val offSec = subtitleSettings.offsetMs / 1000.0
            autoSyncPillText = if (subtitleSettings.offsetMs != 0L) {
                tr(
                    "تمت مزامنة الترجمة (${String.format(Locale.US, "%+.1fs", offSec)})",
                    "Subtitle synced (${String.format(Locale.US, "%+.1fs", offSec)})"
                )
            } else {
                tr("تمت مزامنة الترجمة مع العمل", "Subtitle auto-synced to title")
            }
        }
    }
    LaunchedEffect(autoSyncPillText) {
        if (autoSyncPillText != null) {
            delay(2800L)
            autoSyncPillText = null
        }
    }
    var hdrCinemaMode by remember { mutableStateOf(playerSettings.hdrCinemaMode) }
    var cinemaAudioMode by remember { mutableStateOf(playerSettings.cinemaAudioMode) }
    val spatialAudioAvailable = remember(context) { checkSpatialAudioAvailable(context) }
    var resizeMode by remember { mutableIntStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) }
    var playbackSpeed by remember(session.item.id) {
        mutableFloatStateOf(
            if (session.item.type == MediaType.ANIME) playerSettings.profileAnimeSpeed.coerceIn(0.5f, 2.0f)
            else playerSettings.defaultSpeed.coerceIn(0.5f, 2.0f)
        )
    }
    var audioBoostOn by remember { mutableStateOf(playerSettings.audioBoostEnabled || playerSettings.cinemaAudioMode) }
    var selectedAudioPreset by remember {
        mutableStateOf(
            if (playerSettings.cinemaAudioMode && playerSettings.audioPreset == CinarAudioPreset.STANDARD) {
                CinarAudioPreset.CINEMA
            } else {
                playerSettings.audioPreset
            }
        )
    }
    var eqBandsDb by remember {
        mutableStateOf(
            if (playerSettings.cinemaAudioMode && playerSettings.audioPreset == CinarAudioPreset.STANDARD) {
                CinarAudioPreset.CINEMA.bandsDb
            } else {
                playerSettings.parsedEqBands()
            }
        )
    }
    var bassBoostStrength by remember {
        mutableIntStateOf(
            if (playerSettings.cinemaAudioMode && playerSettings.audioPreset == CinarAudioPreset.STANDARD) {
                CinarAudioPreset.CINEMA.bassStrength
            } else {
                playerSettings.audioPreset.bassStrength
            }
        )
    }
    var eqBandFreqLabels by remember { mutableStateOf(listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz")) }
    var eqHardwareActive by remember { mutableStateOf(false) }
    var subSizeStep by remember { mutableFloatStateOf(subtitleSettings.fontSizeSp) }
    LaunchedEffect(subtitleSettings.fontSizeSp) {
        subSizeStep = subtitleSettings.fontSizeSp
    }
    LaunchedEffect(hdrCinemaMode, activity) {
        val win = activity?.window ?: return@LaunchedEffect
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching {
                win.colorMode = if (hdrCinemaMode) {
                    ActivityInfo.COLOR_MODE_HDR
                } else {
                    ActivityInfo.COLOR_MODE_DEFAULT
                }
            }
        }
        if (hdrCinemaMode && brightnessLevel < 0.58f) {
            brightnessLevel = 0.62f
            runCatching {
                val lp = win.attributes
                lp.screenBrightness = 0.62f
                win.attributes = lp
            }
        }
    }
    fun toggleHdrCinema() {
        val next = !hdrCinemaMode
        hdrCinemaMode = next
        onUpdatePlayerSettings { it.copy(hdrCinemaMode = next) }
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        quickActionEmoji = "✨"
        quickActionToast = if (next) {
            tr("تم تفعيل وضع HDR السينمائي", "HDR Cinema Mode enabled")
        } else {
            tr("تم إيقاف وضع HDR السينمائي", "HDR Cinema Mode off")
        }
    }
    fun toggleCinemaAudio() {
        val next = !cinemaAudioMode
        cinemaAudioMode = next
        if (next) {
            selectedAudioPreset = CinarAudioPreset.CINEMA
            eqBandsDb = CinarAudioPreset.CINEMA.bandsDb
            bassBoostStrength = CinarAudioPreset.CINEMA.bassStrength.coerceAtLeast(450)
            audioBoostOn = true
            onUpdatePlayerSettings {
                it.copy(
                    cinemaAudioMode = true,
                    audioPreset = CinarAudioPreset.CINEMA,
                    eqBandsCsv = CinarAudioPreset.CINEMA.bandsDb.joinToString(","),
                    audioBoostEnabled = true
                )
            }
        } else {
            selectedAudioPreset = CinarAudioPreset.STANDARD
            eqBandsDb = CinarAudioPreset.STANDARD.bandsDb
            bassBoostStrength = 0
            audioBoostOn = false
            onUpdatePlayerSettings {
                it.copy(
                    cinemaAudioMode = false,
                    audioPreset = CinarAudioPreset.STANDARD,
                    eqBandsCsv = CinarAudioPreset.STANDARD.bandsDb.joinToString(","),
                    audioBoostEnabled = false
                )
            }
        }
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        quickActionEmoji = "🔊"
        quickActionToast = if (next) {
            if (spatialAudioAvailable) {
                tr("صوت سينمائي + Spatial 3D نشط", "Cinema + Spatial Audio active")
            } else {
                tr("تم تفعيل وضع الصوت السينمائي", "Cinema Audio Mode enabled")
            }
        } else {
            tr("الصوت القياسي", "Standard Audio")
        }
    }
    var subSearchLoading by remember { mutableStateOf(false) }
    var subSearchMessage by remember { mutableStateOf<String?>(null) }
    var autoArabicAudioApplied by remember(session.item.id, session.episode?.id, activeSourceIndex) {
        mutableStateOf(false)
    }
    val showAdvisoryBanner = remember(session.item.id, playerSettings.contentAdvisoryWarnings) {
        val rating = session.item.ageRating.uppercase()
        playerSettings.contentAdvisoryWarnings &&
            (rating.contains("18") || rating.contains("R") || rating.contains("MA") || rating.contains("16"))
    }
    var advisoryVisible by remember(session.item.id) { mutableStateOf(showAdvisoryBanner) }
    LaunchedEffect(advisoryVisible) {
        if (advisoryVisible) {
            delay(3600L)
            advisoryVisible = false
        }
    }

    // A-B Loop
    var loopPointA by remember { mutableStateOf<Long?>(null) }
    var loopPointB by remember { mutableStateOf<Long?>(null) }

    // Watch Timer (minutes remaining + seconds for gentle 20s fade-out)
    var watchTimerMinutes by remember { mutableIntStateOf(0) }
    var sleepTimerSecondsLeft by remember { mutableIntStateOf(0) }

    val exoPlayer = remember {
        val lowNet = playerSettings.dataSaver || playerSettings.lowNetworkMode
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                if (lowNet) 10_000 else 15_000,
                if (lowNet) 26_000 else 48_000,
                2_000,
                4_000
            )
            .build()
        ExoPlayer.Builder(context)
            .setLoadControl(loadControl)
            .build()
            .apply {
                playWhenReady = true
            }
    }

    var loudnessEnhancer by remember { mutableStateOf<LoudnessEnhancer?>(null) }
    var audioEqualizer by remember { mutableStateOf<Equalizer?>(null) }
    var audioBassBoost by remember { mutableStateOf<BassBoost?>(null) }

    val playbackResolver = remember(context) { com.example.torrent.UnifiedPlaybackResolver(context) }
    val torrentMetrics by com.example.torrent.TorrentEngine.metrics.collectAsStateWithLifecycle()
    var activePlaybackKind by remember { mutableStateOf(com.example.torrent.PlaybackKind.HTTP_DIRECT) }
    var torrentPrepText by remember { mutableStateOf<String?>(null) }
    var localP2pApproved by remember(p2pConsentApproved) { mutableStateOf(p2pConsentApproved) }
    var approvedOnceSourceUrl by remember { mutableStateOf<String?>(null) }
    var pendingPlayerP2pSource by remember { mutableStateOf<StreamSource?>(null) }
    var sourceLoadNonce by remember { mutableIntStateOf(0) }
    val trConnectingTorrent = CinarStrings.t("جارٍ الاتصال بمصادر البث / التورنت...", "Connecting to torrent / Debrid...")
    val trStreamStartFailed = CinarStrings.t("تعذر تشغيل مصدر البث", "Failed to start stream")

    DisposableEffect(Unit) {
        onDispose {
            onSaveProgress(
                exoPlayer.currentPosition.coerceAtLeast(0L),
                exoPlayer.duration.coerceAtLeast(0L),
                activeSource.name,
                activeSource.url,
                playbackSpeed
            )
            runCatching { loudnessEnhancer?.release() }
            runCatching { audioEqualizer?.release() }
            runCatching { audioBassBoost?.release() }
            exoPlayer.volume = 1f
            exoPlayer.release()
            com.example.torrent.TorrentEngine.stopCurrentSessionAsync(
                deleteFiles = !com.example.torrent.TorrentEngine.settingsConfig.keepOfflineCache
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                runCatching { activity?.window?.colorMode = ActivityInfo.COLOR_MODE_DEFAULT }
            }
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // Load active stream source into the single ExoPlayer instance (HTTP / Debrid / Native libtorrent4j P2P)
    LaunchedEffect(activeSource.url, activeSource.proxyHeaders, activeSource.isTorrent, sourceLoadNonce) {
        errorMessage = null
        isBuffering = true
        torrentPrepText = null
        val isTorrentCandidate = activeSource.isTorrent ||
            activeSource.url.startsWith("magnet:", ignoreCase = true) ||
            activeSource.url.endsWith(".torrent", ignoreCase = true) ||
            activeSource.url.startsWith("cinar-torrent://", ignoreCase = true) ||
            activeSource.url.startsWith("cinar-torrent-file://", ignoreCase = true) ||
            activeSource.url.startsWith("cinar-torrent-cached://", ignoreCase = true)

        if (isTorrentCandidate &&
            playbackResolver.willLikelyUseDirectP2p(activeSource) &&
            !localP2pApproved &&
            !p2pConsentApproved &&
            approvedOnceSourceUrl != activeSource.url
        ) {
            exoPlayer.pause()
            isBuffering = false
            pendingPlayerP2pSource = activeSource
            return@LaunchedEffect
        }

        val resolvedResult = if (isTorrentCandidate) {
            torrentPrepText = trConnectingTorrent
            playbackResolver.resolveForPlayback(
                source = activeSource,
                forceP2p = false,
                season = session.episode?.season,
                episode = session.episode?.number
            )
        } else {
            Result.success(
                com.example.torrent.UnifiedResolvedPlayback(
                    kind = when {
                        activeSource.debridProvider.contains("TorBox", true) -> com.example.torrent.PlaybackKind.DEBRID_TORBOX
                        activeSource.isDebridCached -> com.example.torrent.PlaybackKind.DEBRID_REAL_DEBRID
                        else -> com.example.torrent.PlaybackKind.HTTP_DIRECT
                    },
                    source = activeSource,
                    resolvedUrl = activeSource.url
                )
            )
        }
        torrentPrepText = null

        val resolved = resolvedResult.getOrElse { err ->
            isBuffering = false
            errorMessage = err.localizedMessage ?: trStreamStartFailed
            return@LaunchedEffect
        }
        activePlaybackKind = resolved.kind

        val dataSourceFactory: androidx.media3.datasource.DataSource.Factory =
            if (resolved.kind == com.example.torrent.PlaybackKind.TORRENT_P2P) {
                com.example.torrent.TorrentDataSource.Factory()
            } else {
                val rawHeaders = LinkedHashMap<String, String>(resolved.source.proxyHeaders)
                val userAgent = rawHeaders.entries
                    .firstOrNull { it.key.equals("User-Agent", ignoreCase = true) }
                    ?.value
                    ?.takeIf { it.isNotBlank() }
                    ?: "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                val headers = rawHeaders.filterKeys { !it.equals("User-Agent", ignoreCase = true) }
                DefaultHttpDataSource.Factory()
                    .setUserAgent(userAgent)
                    .setAllowCrossProtocolRedirects(true)
                    .setConnectTimeoutMs(15_000)
                    .setReadTimeoutMs(15_000)
                    .setDefaultRequestProperties(headers)
            }

        val mediaItem = Media3Item.fromUri(resolved.resolvedUrl)
        val mediaSource = DefaultMediaSourceFactory(dataSourceFactory).createMediaSource(mediaItem)
        exoPlayer.setMediaSource(mediaSource)
        exoPlayer.prepare()
        if (session.resumePositionMs > 2000L && activeSourceIndex == session.initialSourceIndex) {
            exoPlayer.seekTo(session.resumePositionMs)
        }
        exoPlayer.setPlaybackSpeed(playbackSpeed)
        exoPlayer.playWhenReady = true
    }

    // Live ExoPlayer Hardware Audio DSP: 5-Band Equalizer + BassBoost + LoudnessEnhancer
    LaunchedEffect(
        exoPlayer.audioSessionId,
        eqBandsDb,
        selectedAudioPreset,
        bassBoostStrength,
        audioBoostOn,
        playerSettings.dialogueModeEnabled
    ) {
        val sessionId = exoPlayer.audioSessionId
        if (sessionId <= 0) return@LaunchedEffect

        // 1. Hardware Multi-Band Graphic Equalizer
        runCatching {
            val eq = audioEqualizer ?: Equalizer(0, sessionId).also { audioEqualizer = it }
            val bandCount = eq.numberOfBands.toInt().coerceAtLeast(1)
            val range = eq.bandLevelRange
            val minMb = range.getOrElse(0) { (-1200).toShort() }.toInt()
            val maxMb = range.getOrElse(1) { 1200.toShort() }.toInt()

            if (bandCount == 5) {
                eqBandFreqLabels = (0 until 5).map { b ->
                    val hz = eq.getCenterFreq(b.toShort()) / 1000
                    if (hz >= 1000) "${String.format(Locale.US, "%.1f", hz / 1000f).removeSuffix(".0")}kHz"
                    else "${hz}Hz"
                }
            }

            for (b in 0 until bandCount) {
                val pos = if (bandCount == 1) 0f else (b.toFloat() / (bandCount - 1)) * 4f
                val lo = pos.toInt().coerceIn(0, 4)
                val hi = (lo + 1).coerceIn(0, 4)
                val frac = pos - lo
                val gainDb = eqBandsDb[lo] * (1f - frac) + eqBandsDb[hi] * frac
                val levelMb = (gainDb * 100f).roundToInt().coerceIn(minMb, maxMb).toShort()
                eq.setBandLevel(b.toShort(), levelMb)
            }
            val eqNeeded = eqBandsDb.any { kotlin.math.abs(it) > 0.05f } || selectedAudioPreset != CinarAudioPreset.STANDARD
            eq.enabled = eqNeeded
            eqHardwareActive = true
        }.onFailure {
            eqHardwareActive = false
        }

        // 2. Sub-Bass Surge DSP
        runCatching {
            val bass = audioBassBoost ?: BassBoost(0, sessionId).also { audioBassBoost = it }
            if (bass.strengthSupported && bassBoostStrength > 0) {
                bass.setStrength(bassBoostStrength.coerceIn(0, 1000).toShort())
                bass.enabled = true
            } else {
                bass.enabled = false
            }
        }

        // 3. Loudness & Dialogue Presence Enhancer
        runCatching {
            val presetBoost = selectedAudioPreset.boostDb
            val targetGainMb = maxOf(
                if (audioBoostOn && playerSettings.dialogueModeEnabled) 760
                else if (audioBoostOn) 600
                else if (playerSettings.dialogueModeEnabled) 380
                else 0,
                presetBoost
            ).coerceIn(0, 820)
            if (targetGainMb > 0) {
                val enhancer = loudnessEnhancer ?: LoudnessEnhancer(sessionId).also { loudnessEnhancer = it }
                enhancer.setTargetGain(targetGainMb)
                enhancer.enabled = true
            } else {
                loudnessEnhancer?.enabled = false
            }
        }
    }

    // Player listener with Auto Source Switch failover
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                    errorMessage = null
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (!playing && durationMs > 0L) {
                    onSaveProgress(
                        exoPlayer.currentPosition.coerceAtLeast(0L),
                        durationMs,
                        activeSource.name,
                        activeSource.url,
                        playbackSpeed
                    )
                }
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                videoWidth = videoSize.width
                videoHeight = videoSize.height
            }

            override fun onTracksChanged(tracks: Tracks) {
                val wantsArabicAudio = subtitleSettings.audioLanguage.equals("ar", ignoreCase = true) ||
                    (isArabic && subtitleSettings.audioLanguage.equals("original", ignoreCase = true))
                if (wantsArabicAudio && !autoArabicAudioApplied) {
                    val arabicGroup = tracks.groups.firstOrNull { group ->
                        group.type == C.TRACK_TYPE_AUDIO && group.isSupported && (0 until group.length).any { idx ->
                            val fmt = group.getTrackFormat(idx)
                            val lang = fmt.language.orEmpty().lowercase(Locale.ROOT)
                            val label = fmt.label.orEmpty().lowercase(Locale.ROOT)
                            lang == "ar" || lang == "ara" || lang == "arab" ||
                                label.contains("arabic") || label.contains("عربي")
                        }
                    }
                    if (arabicGroup != null) {
                        val trackIdx = (0 until arabicGroup.length).firstOrNull { idx ->
                            val fmt = arabicGroup.getTrackFormat(idx)
                            val lang = fmt.language.orEmpty().lowercase(Locale.ROOT)
                            val label = fmt.label.orEmpty().lowercase(Locale.ROOT)
                            lang == "ar" || lang == "ara" || lang == "arab" ||
                                label.contains("arabic") || label.contains("عربي")
                        } ?: 0
                        autoArabicAudioApplied = true
                        runCatching {
                            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                .buildUpon()
                                .setOverrideForType(TrackSelectionOverride(arabicGroup.mediaTrackGroup, trackIdx))
                                .build()
                            quickActionEmoji = "🎧"
                            quickActionToast = tr("تم اختيار الصوت العربي تلقائياً", "Arabic audio selected")
                        }
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                if (playerSettings.autoSourceSwitch && activeSourceIndex < session.sources.lastIndex) {
                    activeSourceIndex++
                    quickActionEmoji = "🔄"
                    quickActionToast = tr("جاري التبديل تلقائياً لمصدر بديل...", "Auto-switching to backup stream...")
                } else {
                    val raw = error.localizedMessage.orEmpty()
                    errorMessage = when {
                        raw.contains("403") -> tr(
                            "المصدر رفض الطلب (HTTP 403). جرّب تبديل المصدر أو افتحه بمشغل خارجي.",
                            "Stream rejected request (HTTP 403). Try another source or an external player."
                        )
                        raw.contains("404") -> tr(
                            "رابط البث لم يعد متاحاً (404). اختر مصدراً آخر.",
                            "Stream link unavailable (404). Pick another source."
                        )
                        else -> raw.ifBlank { tr("تعذر تشغيل ${activeSource.name}", "Playback failed for ${activeSource.name}") }
                    }
                    isBuffering = false
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose { exoPlayer.removeListener(listener) }
    }

    // Periodic progress, A-B loop & Watch Timer tick (200ms for smooth subtitle sync without root recomposition)
    LaunchedEffect(exoPlayer) {
        var tick = 0
        while (true) {
            val posNow = exoPlayer.currentPosition.coerceAtLeast(0L)
            ticker.positionMs = posNow
            ticker.bufferedMs = exoPlayer.bufferedPosition.coerceAtLeast(0L)
            val a = loopPointA
            val b = loopPointB
            if (a != null && b != null && b > a && posNow >= b) {
                exoPlayer.seekTo(a)
            }
            tick++
            if (tick % 25 == 0 && durationMs > 0L) {
                onSaveProgress(posNow, durationMs, activeSource.name, activeSource.url, playbackSpeed)
            }
            if (sleepTimerSecondsLeft > 0 && tick % 5 == 0) {
                sleepTimerSecondsLeft--
                watchTimerMinutes = ((sleepTimerSecondsLeft + 59) / 60).coerceAtLeast(0)
                if (sleepTimerSecondsLeft in 1..20) {
                    val fade = (sleepTimerSecondsLeft / 20f).coerceIn(0f, 1f)
                    exoPlayer.volume = fade.coerceIn(0.05f, 1f)
                    activity?.window?.let { win ->
                        val lp = win.attributes
                        lp.screenBrightness = (brightnessLevel * (0.25f + 0.75f * fade)).coerceIn(0.02f, 1f)
                        win.attributes = lp
                    }
                }
                if (sleepTimerSecondsLeft == 0) {
                    exoPlayer.pause()
                    exoPlayer.volume = 1f
                    activity?.window?.let { win ->
                        val lp = win.attributes
                        lp.screenBrightness = brightnessLevel
                        win.attributes = lp
                    }
                    watchTimerMinutes = 0
                    quickActionEmoji = "🌙"
                    quickActionToast = tr("توقف تلقائي بعد خفوت هادئ", "Paused gently by Sleep Timer")
                }
            }
            delay(200L)
        }
    }

    // Auto-hide controls after 4.5s while playing
    LaunchedEffect(controlsVisible, isPlaying) {
        if (controlsVisible && isPlaying && !isLocked) {
            delay(4500L)
            controlsVisible = false
        }
    }

    // Auto-hide vertical gesture HUD
    LaunchedEffect(gestureHudLabel) {
        if (gestureHudLabel != null) {
            delay(1100L)
            gestureHudLabel = null
        }
    }

    // Auto-hide quick action pill & double-tap visual ring
    LaunchedEffect(quickActionToast) {
        if (quickActionToast != null) {
            delay(1500L)
            quickActionToast = null
        }
    }
    LaunchedEffect(doubleTapSide, doubleTapAccumSec) {
        if (doubleTapSide != 0) {
            delay(750L)
            doubleTapSide = 0
            doubleTapAccumSec = 0
        }
    }

    // Smart network-aware auto-switch on prolonged buffering stall
    LaunchedEffect(
        isBuffering,
        isPlaying,
        activeSourceIndex,
        playerSettings.autoSourceSwitch,
        errorMessage,
        torrentPrepText
    ) {
        if (!playerSettings.autoSourceSwitch ||
            !isBuffering ||
            errorMessage != null ||
            torrentPrepText != null ||
            session.sources.size <= 1 ||
            activeSourceIndex >= session.sources.lastIndex
        ) {
            return@LaunchedEffect
        }
        val waitMs = if (activePlaybackKind == com.example.torrent.PlaybackKind.TORRENT_P2P &&
            torrentMetrics.seeders > 0
        ) {
            22_000L
        } else {
            13_000L
        }
        delay(waitMs)
        val bufferAheadMs = (exoPlayer.bufferedPosition - exoPlayer.currentPosition).coerceAtLeast(0L)
        if (isBuffering && !exoPlayer.isPlaying && bufferAheadMs < 1_500L && activeSourceIndex < session.sources.lastIndex) {
            val net = inspectPlayerNetworkQuality(context)
            val remaining = (activeSourceIndex + 1..session.sources.lastIndex).toList()
            val smartNextIdx = if (net.downstreamKbps in 1..4_500) {
                remaining.firstOrNull { idx ->
                    val candidate = session.sources[idx]
                    candidate.isDebridCached || (!candidate.quality.contains("4K", true) && !candidate.quality.contains("2160", true))
                } ?: remaining.first()
            } else {
                remaining.firstOrNull { session.sources[it].isDebridCached } ?: remaining.first()
            }
            activeSourceIndex = smartNextIdx
            quickActionEmoji = "⚡"
            quickActionToast = tr(
                "تبديل ذكي لمصدر أسرع (${net.label})...",
                "Smart switch to faster stream (${net.label})..."
            )
        }
    }

    val isInPip = LocalIsInPipMode.current ||
        (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && (activity?.isInPictureInPictureMode == true))

    val resizeLabel = when (resizeMode) {
        AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> CinarStrings.t("تكبير", "Zoom")
        AspectRatioFrameLayout.RESIZE_MODE_FILL -> CinarStrings.t("تمديد", "Fill")
        AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH -> CinarStrings.t("عرض كامل", "Wide")
        else -> CinarStrings.t("ملائم", "Fit")
    }
    val liveResolutionTag = remember(videoWidth, videoHeight, activeSource.quality) {
        when {
            videoHeight >= 2000 -> "4K"
            videoHeight >= 1000 -> "1080p"
            videoHeight >= 680 -> "720p"
            videoHeight > 0 -> "${videoHeight}p"
            else -> activeSource.quality
        }
    }

    BackHandler {
        if (isLandscape) {
            isLandscape = false
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
            onBack()
        }
    }

    val effectiveSubOffsetMs = subtitleSettings.offsetMs - playerSettings.audioDelayMs

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(isLocked, seekStepMs, durationMs) {
                detectTapGestures(
                    onTap = { controlsVisible = !controlsVisible },
                    onDoubleTap = { tapOffset ->
                        if (!isLocked) {
                            val w = size.width.coerceAtLeast(1)
                            when {
                                tapOffset.x < w * 0.36f -> {
                                    exoPlayer.seekTo((exoPlayer.currentPosition - seekStepMs).coerceAtLeast(0L))
                                    val nextAccum = if (doubleTapSide == -1) doubleTapAccumSec + seekStepSec else seekStepSec
                                    doubleTapAccumSec = nextAccum
                                    doubleTapSide = -1
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    quickActionEmoji = "⚡"
                                    quickActionToast = "-${nextAccum}${tr("ث", "s")}"
                                }
                                tapOffset.x > w * 0.64f -> {
                                    val safeMax = if (durationMs > 0L) durationMs else exoPlayer.currentPosition + seekStepMs
                                    val target = (exoPlayer.currentPosition + seekStepMs).coerceAtMost(safeMax)
                                    exoPlayer.seekTo(target)
                                    val nextAccum = if (doubleTapSide == 1) doubleTapAccumSec + seekStepSec else seekStepSec
                                    doubleTapAccumSec = nextAccum
                                    doubleTapSide = 1
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    quickActionEmoji = "⚡"
                                    quickActionToast = "+${nextAccum}${tr("ث", "s")}"
                                }
                                else -> {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                                    quickActionEmoji = "🎬"
                                    quickActionToast = if (exoPlayer.isPlaying) tr("تشغيل", "Playing") else tr("إيقاف مؤقت", "Paused")
                                }
                            }
                        }
                    }
                )
            }
            .pointerInput(isLocked, durationMs) {
                if (!isLocked) {
                    var scrubStartMs = 0L
                    var scrubTargetMs = 0L
                    var scrubAccumPx = 0f
                    detectHorizontalDragGestures(
                        onDragStart = {
                            scrubStartMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                            scrubTargetMs = scrubStartMs
                            scrubAccumPx = 0f
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            if (durationMs > 0L) {
                                scrubAccumPx += dragAmount
                                val deltaMs = (scrubAccumPx * 135f).toLong()
                                scrubTargetMs = (scrubStartMs + deltaMs).coerceIn(0L, durationMs)
                                val actualDeltaSec = ((scrubTargetMs - scrubStartMs) / 1000L)
                                val sign = if (actualDeltaSec >= 0) "+" else ""
                                quickActionEmoji = "🎞️"
                                quickActionToast = "${sign}${actualDeltaSec}s  •  ${formatTimeMs(scrubTargetMs)} / ${formatTimeMs(durationMs)}"
                            }
                        },
                        onDragEnd = {
                            if (durationMs > 0L && scrubTargetMs != scrubStartMs) {
                                exoPlayer.seekTo(scrubTargetMs)
                                ticker.positionMs = scrubTargetMs
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSaveProgress(scrubTargetMs, durationMs, activeSource.name, activeSource.url, playbackSpeed)
                            }
                        }
                    )
                }
            }
            .pointerInput(isLocked) {
                if (!isLocked) {
                    var startX = 0f
                    var lastEdgeTicked = false
                    detectVerticalDragGestures(
                        onDragStart = { offset ->
                            startX = offset.x
                            lastEdgeTicked = false
                        },
                        onVerticalDrag = { _, dragAmount ->
                            val delta = -dragAmount / size.height.coerceAtLeast(1)
                            if (startX < size.width / 2f) {
                                val nextB = (brightnessLevel + delta * 1.35f).coerceIn(0.05f, 1.0f)
                                val atEdge = nextB == 0.05f || nextB == 1.0f
                                if (atEdge && !lastEdgeTicked) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    lastEdgeTicked = true
                                } else if (!atEdge) {
                                    lastEdgeTicked = false
                                }
                                brightnessLevel = nextB
                                activity?.window?.let { win ->
                                    val lp = win.attributes
                                    lp.screenBrightness = brightnessLevel
                                    win.attributes = lp
                                }
                                gestureHudIsBrightness = true
                                gestureHudValue = brightnessLevel
                                gestureHudLabel = "${(brightnessLevel * 100).toInt()}%"
                            } else {
                                val startBase = volumeController?.state?.value?.fraction ?: volumeLevel
                                val nextV = (startBase + delta * 1.35f).coerceIn(0f, 1.0f)
                                val atEdge = nextV == 0f || nextV == 1.0f
                                if (atEdge && !lastEdgeTicked) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    lastEdgeTicked = true
                                } else if (!atEdge) {
                                    lastEdgeTicked = false
                                }
                                volumeLevel = nextV
                                if (volumeController != null) {
                                    volumeController.setFraction(nextV, showHud = true)
                                    gestureHudLabel = null
                                } else {
                                    val targetVol = (volumeLevel * maxVolume).toInt().coerceIn(0, maxVolume)
                                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
                                    gestureHudIsBrightness = false
                                    gestureHudValue = volumeLevel
                                    gestureHudLabel = "${(volumeLevel * 100).toInt()}%"
                                }
                            }
                        }
                    )
                }
            }
    ) {
        // Theater Ambient Glow behind video
        if (playerSettings.ambientGlow) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                accentPrimary.copy(alpha = 0.24f),
                                accentSecondary.copy(alpha = 0.14f),
                                Color.Black
                            ),
                            radius = 1280f
                        )
                    )
            )
        }

        // Media3 Video Surface
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    player = exoPlayer
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            update = { view ->
                view.resizeMode = resizeMode
                if (view.player !== exoPlayer) view.player = exoPlayer
            },
            modifier = Modifier.fillMaxSize()
        )

        HdrCinemaVignetteOverlay(enabled = hdrCinemaMode)

        // Independent CINAR Subtitle Overlay (scoped to avoid root recompositions on 200ms ticks)
        PlayerSubtitlesOverlay(
            ticker = ticker,
            primarySubtitle = primarySubtitle,
            secondarySubtitle = secondarySubtitle,
            subtitleSettings = subtitleSettings,
            subtitleEngine = subtitleEngine,
            effectiveSubOffsetMs = effectiveSubOffsetMs,
            subSizeStep = subSizeStep,
            controlsVisible = controlsVisible
        )

        // Netflix-style Double-Tap Seek Ripple Overlay (Left / Right)
        AnimatedVisibility(
            visible = doubleTapSide != 0 && !isLocked && !isInPip,
            enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.85f),
            exit = fadeOut(tween(240)) + scaleOut(targetScale = 1.08f),
            modifier = Modifier
                .align(if (doubleTapSide < 0) Alignment.CenterStart else Alignment.CenterEnd)
                .padding(horizontal = 36.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.72f),
                border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.35f)),
                modifier = Modifier.size(92.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CinarGlowIcon(
                        imageVector = if (doubleTapSide < 0) Icons.Rounded.Replay10 else Icons.Rounded.Forward10,
                        contentDescription = null,
                        tint = CinarPureWhite,
                        iconSize = 30.dp
                    )
                    Text(
                        text = if (doubleTapSide < 0) "-${doubleTapAccumSec.coerceAtLeast(seekStepSec)}${tr("ث", "s")}"
                        else "+${doubleTapAccumSec.coerceAtLeast(seekStepSec)}${tr("ث", "s")}",
                        color = CinarPureWhite,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Matte Obsidian Buffering Halo (non-overlapping, with instant Switch Source escape on stall)
        AnimatedVisibility(
            visible = (isBuffering || torrentPrepText != null) && errorMessage == null,
            enter = fadeIn(tween(160)) + scaleIn(initialScale = 0.94f),
            exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.94f),
            modifier = Modifier.align(Alignment.Center)
        ) {
            val showTorrentHud = torrentPrepText != null ||
                activePlaybackKind == com.example.torrent.PlaybackKind.TORRENT_P2P
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color(0xEE070907),
                border = BorderStroke(
                    1.1.dp,
                    Brush.linearGradient(
                        listOf(
                            CinarOliveSoft.copy(alpha = 0.62f),
                            Color.White.copy(alpha = 0.16f),
                            CinarOliveMuted.copy(alpha = 0.45f)
                        )
                    )
                ),
                shadowElevation = 22.dp,
                modifier = Modifier.drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(CinarOliveSoft.copy(alpha = 0.24f), Color.Transparent)
                        ),
                        radius = size.maxDimension * 0.72f
                    )
                }
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            color = CinarOliveSoft,
                            trackColor = CinarOliveDeep.copy(alpha = 0.55f),
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(44.dp)
                        )
                        CinarGlowIcon(
                            imageVector = if (showTorrentHud) Icons.Rounded.Hub else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = CinarPureWhite,
                            iconSize = 18.dp,
                            glowColor = CinarOliveSoft
                        )
                    }
                    Text(
                        text = if (showTorrentHud) {
                            torrentPrepText ?: if (isArabic) torrentMetrics.stateLabelAr else torrentMetrics.stateLabelEn
                        } else {
                            tr("جارٍ تجهيز البث...", "Buffering stream...")
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = CinarPureWhite,
                        fontWeight = FontWeight.Black
                    )
                    if (showTorrentHud && torrentMetrics.activeInfoHash != null) {
                        Text(
                            text = "${com.example.torrent.TorrentPieceScheduler.formatSpeed(torrentMetrics.downloadRateBytesPerSec)} · ${torrentMetrics.seeders} S / ${torrentMetrics.peers} P · ${torrentMetrics.bufferedAheadPercent}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = CinarWarmStone,
                            maxLines = 1,
                            softWrap = false
                        )
                        Box(
                            modifier = Modifier
                                .width(170.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.14f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((torrentMetrics.bufferedAheadPercent / 100f).coerceIn(0.05f, 1f))
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Brush.horizontalGradient(listOf(CinarOliveSoft, CinarPureWhite)))
                            )
                        }
                    }
                    if (session.sources.size > 1) {
                        Surface(
                            onClick = { showSourcesSheet = true },
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF131713),
                            border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.48f)),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CinarGlowIcon(
                                    imageVector = Icons.Rounded.SwapHoriz,
                                    contentDescription = null,
                                    tint = CinarPureWhite,
                                    iconSize = 16.dp,
                                    glowColor = CinarOliveSoft
                                )
                                Text(
                                    text = tr("تبديل المصدر", "Switch Source"),
                                    color = CinarPureWhite,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live P2P Torrent Telemetry Strip (cleanly positioned below header while controls are open)
        AnimatedVisibility(
            visible = controlsVisible && !isInPip && !isLocked && torrentMetrics.activeInfoHash != null && errorMessage == null,
            enter = fadeIn() + slideInVertically { -it / 3 },
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 74.dp, start = 16.dp, end = 16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xEA080A08),
                border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.48f)),
                shadowElevation = 12.dp,
                modifier = Modifier.testTag("player_p2p_telemetry_bar")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CinarGlowIcon(
                            imageVector = Icons.Rounded.Hub,
                            contentDescription = null,
                            tint = CinarPureWhite,
                            iconSize = 15.dp,
                            glowColor = if (torrentMetrics.isPaused) CinarWarmStone else CinarOliveSoft
                        )
                        CinarMetaPill(
                            text = if (torrentMetrics.isPaused) tr("P2P متوقف", "P2P Paused") else tr("P2P نشط", "P2P LIVE"),
                            accent = if (torrentMetrics.isPaused) CinarWarmStone else CinarOliveSoft
                        )
                        val dl = com.example.torrent.TorrentPieceScheduler.formatSpeed(torrentMetrics.downloadRateBytesPerSec)
                        val ul = com.example.torrent.TorrentPieceScheduler.formatSpeed(torrentMetrics.uploadRateBytesPerSec)
                        Text(
                            text = "↓ $dl · ↑ $ul",
                            color = CinarPureWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "${torrentMetrics.seeders} S / ${torrentMetrics.peers} P",
                            color = CinarOliveSoft,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "${torrentMetrics.bufferedAheadPercent}%",
                            color = CinarPureWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            softWrap = false
                        )
                        Surface(
                            onClick = {
                                if (torrentMetrics.isPaused) {
                                    com.example.torrent.TorrentEngine.resumeCurrent()
                                } else {
                                    com.example.torrent.TorrentEngine.pauseCurrent()
                                }
                            },
                            shape = RoundedCornerShape(50),
                            color = CinarOliveDeep.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.56f)),
                            modifier = Modifier.height(48.dp).testTag("player_p2p_pause_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                Text(
                                    text = if (torrentMetrics.isPaused) tr("استئناف", "Resume") else tr("إيقاف", "Pause"),
                                    color = CinarPureWhite,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                        Surface(
                            onClick = { showTorrentManagerSheet = true },
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF131713),
                            border = BorderStroke(1.dp, CinarChampagneGold.copy(alpha = 0.45f)),
                            modifier = Modifier.height(48.dp).testTag("player_p2p_manager_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                Text(
                                    text = tr("إدارة", "Manage"),
                                    color = CinarChampagneGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((torrentMetrics.progressPercent / 100f).coerceIn(0f, 1f))
                                .height(3.5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Brush.horizontalGradient(listOf(CinarOliveSoft, CinarPureWhite)))
                        )
                    }
                }
            }
        }

        // Luxury Error Recovery Overlay (Switch Source, Retry, or External Player Fallback)
        AnimatedVisibility(
            visible = errorMessage != null,
            enter = fadeIn() + scaleIn(initialScale = 0.94f),
            exit = fadeOut() + scaleOut(targetScale = 0.94f),
            modifier = Modifier.align(Alignment.Center)
        ) {
            errorMessage?.let { err ->
                CinarLuxuryGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    shape = RoundedCornerShape(28.dp),
                    accentPrimary = accentSecondary,
                    accentSecondary = accentPrimary,
                    containerColor = Color(0xFF0D0F0D).copy(alpha = 0.96f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(CinarDanger.copy(alpha = 0.24f))
                                .border(1.dp, CinarDanger.copy(alpha = 0.65f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = CinarDanger, modifier = Modifier.size(26.dp))
                        }
                        Text(
                            CinarStrings.t("تعذر تشغيل هذا المصدر", "Source Playback Error"),
                            style = MaterialTheme.typography.titleMedium,
                            color = CinarPureWhite,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            err,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CinarWarmStone,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showSourcesSheet = true },
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text(CinarStrings.t("تغيير المصدر", "Switch Source"), color = CinarPureWhite, maxLines = 1)
                            }
                            CinarGradientButton(
                                text = CinarStrings.t("إعادة المحاولة", "Retry"),
                                onClick = {
                                    errorMessage = null
                                    exoPlayer.prepare()
                                    exoPlayer.play()
                                },
                                icon = Icons.Rounded.Refresh,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                onOpenExternalPlayer(activeSource.url, session.item.title)
                            },
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            CinarGlowIcon(Icons.Rounded.OpenInNew, contentDescription = null, tint = CinarPureWhite, iconSize = 18.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(CinarStrings.t("فتح في مشغل خارجي (VLC / Just Player)", "Open in External Player"), color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Bespoke Matte Obsidian 10-Segment Harmonic Gesture HUD (Left = Brightness, Right = Volume)
        AnimatedVisibility(
            visible = gestureHudLabel != null,
            enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.92f),
            exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.92f),
            modifier = Modifier
                .align(if (gestureHudIsBrightness) Alignment.CenterStart else Alignment.CenterEnd)
                .padding(horizontal = 24.dp)
        ) {
            gestureHudLabel?.let { label ->
                val activeSegments = (gestureHudValue.coerceIn(0f, 1f) * 10f).roundToInt()
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color(0xF2060706),
                    border = BorderStroke(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(
                                CinarPureWhite.copy(alpha = 0.24f),
                                CinarOliveSoft.copy(alpha = 0.48f),
                                CinarWarmStone.copy(alpha = 0.18f)
                            )
                        )
                    ),
                    shadowElevation = 16.dp
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0E110E))
                                .border(0.8.dp, CinarOliveSoft.copy(alpha = 0.38f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (gestureHudIsBrightness) Icons.Rounded.BrightnessMedium else Icons.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = CinarPureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            for (barIdx in 10 downTo 1) {
                                val lit = barIdx <= activeSegments
                                val barColor = when {
                                    !lit -> CinarPureWhite.copy(alpha = 0.12f)
                                    barIdx >= 9 -> CinarChampagneGold
                                    barIdx >= 5 -> CinarOliveSoft
                                    else -> CinarPureWhite
                                }
                                Box(
                                    modifier = Modifier
                                        .width(18.dp)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(barColor)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF0E110E),
                            border = BorderStroke(0.7.dp, CinarWarmStone.copy(alpha = 0.26f))
                        ) {
                            Text(
                                text = label,
                                color = CinarPureWhite,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = if (gestureHudIsBrightness) tr("السطوع", "Bright") else tr("الصوت", "Volume"),
                            color = CinarWarmStone,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Subtle Gesture Zone Discovery Pills when controls are visible (Zero clutter)
        AnimatedVisibility(
            visible = controlsVisible && !isLocked && !isInPip && gestureHudLabel == null && doubleTapSide == 0,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(160)),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0x990A0D09),
                border = BorderStroke(0.6.dp, CinarPureWhite.copy(alpha = 0.18f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.BrightnessMedium, contentDescription = null, tint = CinarPureWhite.copy(alpha = 0.85f), modifier = Modifier.size(12.dp))
                    Text(tr("اسحب", "Swipe"), color = CinarPureWhite.copy(alpha = 0.85f), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        AnimatedVisibility(
            visible = controlsVisible && !isLocked && !isInPip && gestureHudLabel == null && doubleTapSide == 0,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(160)),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0x990A0D09),
                border = BorderStroke(0.6.dp, CinarPureWhite.copy(alpha = 0.18f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = CinarPureWhite.copy(alpha = 0.85f), modifier = Modifier.size(12.dp))
                    Text(tr("اسحب", "Swipe"), color = CinarPureWhite.copy(alpha = 0.85f), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Signature Floating Ivory Auto-Sync Subtitle Confirmation Pill
        AnimatedVisibility(
            visible = autoSyncPillText != null && !isInPip && errorMessage == null,
            enter = fadeIn(tween(180)) + slideInVertically { -it / 2 },
            exit = fadeOut(tween(260)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 62.dp)
        ) {
            autoSyncPillText?.let { text ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFF6F3EB),
                    shadowElevation = 14.dp,
                    modifier = Modifier.testTag("player_sub_autosync_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color(0xFF0A0D09),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = text,
                            color = Color(0xFF0A0D09),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // Animated Quick Feedback Pill (Double-Tap Seek, Zoom Mode, Audio Preset, Bookmark)
        AnimatedVisibility(
            visible = quickActionToast != null && !isInPip && gestureHudLabel == null && autoSyncPillText == null,
            enter = fadeIn(tween(140)) + slideInVertically { -it / 2 },
            exit = fadeOut(tween(200)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 66.dp)
        ) {
            quickActionToast?.let { toastText ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF0B0C0B).copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.55f)),
                    shadowElevation = 12.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CinarGlowEmoji(
                            emoji = quickActionEmoji,
                            sizeSp = 15,
                            glowSizeDp = 24.dp,
                            tint = CinarPureWhite
                        )
                        Text(
                            text = toastText,
                            color = CinarPureWhite,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // Content Advisory Notice at playback start (respects contentAdvisoryWarnings)
        AnimatedVisibility(
            visible = advisoryVisible && !isInPip && errorMessage == null,
            enter = fadeIn(tween(240)) + slideInVertically { -it / 3 },
            exit = fadeOut(tween(360)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 16.dp, top = 76.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xEC0B0C0B),
                border = BorderStroke(1.dp, CinarWarmStone.copy(alpha = 0.45f)),
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(CinarChampagneGold))
                    Text(
                        text = tr(
                            "تنبيه تصنيف: ${session.item.ageRating} • مناسب للكبار",
                            "Rated ${session.item.ageRating} • Viewer discretion"
                        ),
                        color = CinarPureWhite,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Scoped Intro Skip, Outro Skip, Up-Next Countdown, Mini Episode Progress & Stats HUD (no 200ms root recomposition)
        PlayerSmartSkipsAndNextOverlay(
            ticker = ticker,
            durationMs = durationMs,
            controlsVisible = controlsVisible,
            isBuffering = isBuffering,
            isInPip = isInPip,
            isLocked = isLocked,
            errorMessage = errorMessage,
            playerSettings = playerSettings,
            session = session,
            nextEpisode = nextEpisode,
            smartNextDismissed = smartNextDismissed,
            hasTorrentTelemetry = torrentMetrics.activeInfoHash != null,
            reducedMotion = reducedMotion,
            onDismissSmartNext = { smartNextDismissed = true },
            onPlayEpisode = onPlayEpisode,
            onSeekTo = { target -> exoPlayer.seekTo(target) },
            onToast = { emoji, msg ->
                quickActionEmoji = emoji
                quickActionToast = msg
            }
        )

        PlayerStatsHudOverlay(
            visible = showStatsHud && !isInPip,
            ticker = ticker,
            durationMs = durationMs,
            exoPlayer = exoPlayer,
            activeSource = activeSource,
            liveResolutionTag = liveResolutionTag,
            videoWidth = videoWidth,
            videoHeight = videoHeight,
            playbackSpeed = playbackSpeed,
            selectedAudioPreset = selectedAudioPreset,
            bassBoostStrength = bassBoostStrength,
            subtitleSettings = subtitleSettings,
            playerSettings = playerSettings
        )

        // Sleek Minimalist Quiet-Obsidian Cinema Controls Overlay (auto-hidden in PiP)
        AnimatedVisibility(
            visible = controlsVisible && !isInPip,
            enter = fadeIn(tween(if (reducedMotion) 80 else 200)),
            exit = fadeOut(tween(if (reducedMotion) 80 else 180)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.34f))
            ) {
                // Elevated Quiet Obsidian Top HUD Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xEB040504), Color(0x6E040504), Color.Transparent)
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .align(Alignment.TopCenter)
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xB8080A08),
                        border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.30f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GlassCircleIconButton(
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = CinarStrings.t("رجوع", "Back"),
                                onClick = onBack,
                                tag = "player_back_button"
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = session.item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = CinarPureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val tier = activeSource.sourceTier()
                                val techMetaLine = buildList {
                                    session.episode?.let { add("S${it.season}E${it.number}") }
                                    if (activeSource.audioTag.isNotBlank()) add(activeSource.audioTag)
                                    if (activeSource.codecTag.isNotBlank()) add(activeSource.codecTag)
                                    add(liveResolutionTag)
                                    if (session.item.year > 0) add("${session.item.year}")
                                    if (activeSource.isTorrent && activeSource.seeders > 0) add("${activeSource.seeders} S")
                                    else add(tr(tier.labelAr, tier.labelEn))
                                }.joinToString(" · ")
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(CinarOliveSoft)
                                    )
                                    Text(
                                        text = techMetaLine,
                                        color = CinarWarmStone.copy(alpha = 0.90f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (isLandscape) {
                                PlayerHdrCinemaIndicatorPill(
                                    hdrActive = hdrCinemaMode,
                                    cinemaAudioActive = cinemaAudioMode,
                                    spatialReady = spatialAudioAvailable
                                )
                            }
                            if (!isLocked && isLandscape) {
                                val eqChanged = cinemaAudioMode || selectedAudioPreset != CinarAudioPreset.STANDARD || audioBoostOn || eqBandsDb.any { kotlin.math.abs(it) > 0.1f }
                                GlassCircleIconButton(
                                    icon = Icons.Rounded.GraphicEq,
                                    contentDescription = CinarStrings.t("معادل الصوت", "Audio Equalizer"),
                                    tint = if (eqChanged) CinarOliveSoft else CinarPureWhite,
                                    onClick = { showAudioSheet = true },
                                    tag = "player_audio_eq_top_btn"
                                )
                            }
                            if (!isLocked && onMinimize != null) {
                                GlassCircleIconButton(
                                    icon = Icons.Rounded.PictureInPictureAlt,
                                    contentDescription = CinarStrings.t("تصغير المشغل للتصفح", "Minimize Player"),
                                    tint = CinarPureWhite,
                                    onClick = {
                                        onSaveProgress(
                                            exoPlayer.currentPosition.coerceAtLeast(0L),
                                            durationMs,
                                            activeSource.name,
                                            activeSource.url,
                                            playbackSpeed
                                        )
                                        onMinimize(exoPlayer.currentPosition.coerceAtLeast(0L), durationMs)
                                    },
                                    tag = "player_minimize_button"
                                )
                            }
                            GlassCircleIconButton(
                                icon = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                contentDescription = CinarStrings.t("قفل الشاشة", "Lock screen"),
                                tint = if (isLocked) CinarOliveSoft else CinarPureWhite,
                                onClick = { isLocked = !isLocked }
                            )
                        }
                    }
                }

                // Clear Unlock Pill while screen is locked
                if (isLocked) {
                    Surface(
                        onClick = { isLocked = false },
                        shape = RoundedCornerShape(50),
                        color = Color(0xF0070807),
                        border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.65f)),
                        shadowElevation = 12.dp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 32.dp)
                            .height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CinarGlowIcon(
                                imageVector = Icons.Rounded.LockOpen,
                                contentDescription = null,
                                tint = CinarPureWhite,
                                iconSize = 18.dp,
                                glowColor = CinarOliveSoft
                            )
                            Text(
                                CinarStrings.t("الشاشة مقفلة • اضغط لفتح القفل", "Screen Locked • Tap to Unlock"),
                                color = CinarPureWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // Sculpted Translucent Center Theater Controls (Play/Pause + ±10s)
                if (!isLocked && !isBuffering && torrentPrepText == null && errorMessage == null) {
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(26.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val centerRewInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                exoPlayer.seekTo((exoPlayer.currentPosition - seekStepMs).coerceAtLeast(0L))
                                doubleTapSide = -1
                                quickActionEmoji = "⚡"
                                quickActionToast = "-${seekStepSec}${tr("ث", "s")}"
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            },
                            interactionSource = centerRewInteraction,
                            shape = CircleShape,
                            color = Color(0xB8080A08),
                            border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.34f)),
                            modifier = Modifier
                                .size(52.dp)
                                .cinarPressScale(centerRewInteraction, 0.90f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                CinarGlowIcon(
                                    imageVector = Icons.Rounded.Replay10,
                                    contentDescription = CinarStrings.t("رجوع $seekStepSec ثوانٍ", "Replay ${seekStepSec}s"),
                                    tint = CinarPureWhite,
                                    iconSize = 24.dp,
                                    glowColor = CinarOliveSoft
                                )
                            }
                        }

                        val centerPlayInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            },
                            interactionSource = centerPlayInteraction,
                            shape = CircleShape,
                            color = Color(0xD80A0D0A),
                            border = BorderStroke(1.4.dp, CinarOliveSoft.copy(alpha = 0.72f)),
                            shadowElevation = 18.dp,
                            modifier = Modifier
                                .size(70.dp)
                                .drawBehind {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            listOf(CinarOliveSoft.copy(alpha = 0.38f), Color.Transparent)
                                        ),
                                        radius = size.minDimension * 0.76f
                                    )
                                }
                                .cinarPressScale(centerPlayInteraction, 0.90f)
                                .testTag("player_center_play_pause")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                CinarGlowIcon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) CinarStrings.t("إيقاف مؤقت", "Pause") else CinarStrings.t("تشغيل", "Play"),
                                    tint = CinarPureWhite,
                                    iconSize = 36.dp,
                                    glowColor = CinarOliveSoft
                                )
                            }
                        }

                        val centerFwdInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                val target = (exoPlayer.currentPosition + seekStepMs).coerceAtMost(durationMs.coerceAtLeast(seekStepMs))
                                exoPlayer.seekTo(target)
                                doubleTapSide = 1
                                quickActionEmoji = "⚡"
                                quickActionToast = "+${seekStepSec}${tr("ث", "s")}"
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            },
                            interactionSource = centerFwdInteraction,
                            shape = CircleShape,
                            color = Color(0xB8080A08),
                            border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.34f)),
                            modifier = Modifier
                                .size(52.dp)
                                .cinarPressScale(centerFwdInteraction, 0.90f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                CinarGlowIcon(
                                    imageVector = Icons.Rounded.Forward10,
                                    contentDescription = CinarStrings.t("تقديم $seekStepSec ثوانٍ", "Forward ${seekStepSec}s"),
                                    tint = CinarPureWhite,
                                    iconSize = 24.dp,
                                    glowColor = CinarOliveSoft
                                )
                            }
                        }
                    }
                }

                // Bottom Sleek Cinema Control Deck (hidden while locked)
                if (!isLocked) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color(0xD8050605),
                                        Color(0xFA040504)
                                    )
                                )
                            )
                            .navigationBarsPadding()
                            .padding(top = 18.dp, bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        var resumePromptDismissed by remember(session.item.id, session.episode?.id) {
                            mutableStateOf(false)
                        }
                        LaunchedEffect(session.item.id, session.episode?.id) {
                            if (session.resumePositionMs >= 120_000L) {
                                delay(7500)
                                resumePromptDismissed = true
                            }
                        }
                        val showSmartResume = shouldShowSmartResumePrompt(session.resumePositionMs, resumePromptDismissed, ticker.positionMs)
                        if (showSmartResume) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = {
                                        exoPlayer.seekTo(0L)
                                        ticker.positionMs = 0L
                                        resumePromptDismissed = true
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xE8101410),
                                    border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.55f)),
                                    modifier = Modifier.height(48.dp).testTag("player_restart_from_zero_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = CinarWarmStone, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = CinarStrings.t("من البداية", "Restart"),
                                            color = CinarPureWhite,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            softWrap = false
                                        )
                                    }
                                }
                                Surface(
                                    onClick = {
                                        resumePromptDismissed = true
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xF0F6F3EB),
                                    modifier = Modifier.height(48.dp).testTag("player_keep_resume_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                        Text(
                                            text = CinarStrings.t(
                                                "أكمل ${formatTimeMs(session.resumePositionMs)}",
                                                "Resume ${formatTimeMs(session.resumePositionMs)}"
                                            ),
                                            color = Color(0xFF060806),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                        PlayerBottomChapterAndLoopBar(
                            ticker = ticker,
                            chapters = session.item.chapters,
                            loopPointA = loopPointA,
                            loopPointB = loopPointB,
                            watchTimerMinutes = watchTimerMinutes,
                            onOpenChapters = { showChaptersSheet = true },
                            onSeekToChapter = { targetMs ->
                                exoPlayer.seekTo(targetMs)
                                ticker.positionMs = targetMs
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        )

                        // Precision Whisper-Thin Seek Bar + Clickable Remaining-Time Toggle
                        PlayerSeekBarSection(
                            ticker = ticker,
                            durationMs = durationMs,
                            isScrubbing = isScrubbing,
                            scrubTargetMs = scrubTargetMs,
                            showRemainingTime = showRemainingTime,
                            onToggleRemainingTime = { showRemainingTime = !showRemainingTime },
                            chapters = session.item.chapters,
                            onScrubChange = { ratio ->
                                if (durationMs > 0L) {
                                    if (!isScrubbing) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    isScrubbing = true
                                    scrubTargetMs = (ratio * durationMs).toLong().coerceIn(0L, durationMs)
                                }
                            },
                            onScrubFinished = {
                                if (isScrubbing && durationMs > 0L) {
                                    exoPlayer.seekTo(scrubTargetMs)
                                    ticker.positionMs = scrubTargetMs
                                    onSaveProgress(scrubTargetMs, durationMs, activeSource.name, activeSource.url, playbackSpeed)
                                }
                                isScrubbing = false
                            }
                        )

                        // Sculpted Single-Row Minimalist Control Pill Dock
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            item(key = "dock_play_pause") {
                                val playInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = { if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play() },
                                    interactionSource = playInteraction,
                                    shape = CircleShape,
                                    color = Color(0xFFF6F3EB),
                                    shadowElevation = 6.dp,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .cinarPressScale(playInteraction, 0.90f)
                                        .testTag("player_play_pause")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = if (isPlaying) CinarStrings.t("إيقاف مؤقت", "Pause") else CinarStrings.t("تشغيل", "Play"),
                                            tint = Color(0xFF060806),
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                            item(key = "dock_rew") {
                                PlayerDockCircleButton(
                                    icon = Icons.Rounded.Replay10,
                                    contentDescription = CinarStrings.t("رجوع $seekStepSec ثوانٍ", "Replay ${seekStepSec}s"),
                                    onClick = {
                                        exoPlayer.seekTo((exoPlayer.currentPosition - seekStepMs).coerceAtLeast(0L))
                                        doubleTapSide = -1
                                        quickActionEmoji = "⚡"
                                        quickActionToast = "-${seekStepSec}${tr("ث", "s")}"
                                    }
                                )
                            }
                            item(key = "dock_fwd") {
                                PlayerDockCircleButton(
                                    icon = Icons.Rounded.Forward10,
                                    contentDescription = CinarStrings.t("تقديم $seekStepSec ثوانٍ", "Forward ${seekStepSec}s"),
                                    onClick = {
                                        val target = (exoPlayer.currentPosition + seekStepMs).coerceAtMost(durationMs.coerceAtLeast(seekStepMs))
                                        exoPlayer.seekTo(target)
                                        doubleTapSide = 1
                                        quickActionEmoji = "⚡"
                                        quickActionToast = "+${seekStepSec}${tr("ث", "s")}"
                                    }
                                )
                            }
                            item(key = "dock_mute") {
                                PlayerDockCircleButton(
                                    icon = if (isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                    contentDescription = if (isMuted) tr("إلغاء الكتم", "Unmute") else tr("كتم", "Mute"),
                                    active = isMuted,
                                    onClick = {
                                        isMuted = !isMuted
                                        exoPlayer.volume = if (isMuted) 0f else 1f
                                        quickActionEmoji = if (isMuted) "🔇" else "🔊"
                                        quickActionToast = if (isMuted) tr("تم كتم الصوت", "Muted") else tr("تم تشغيل الصوت", "Sound On")
                                    }
                                )
                            }
                            item(key = "dock_subs") {
                                PlayerDockPill(
                                    icon = Icons.Rounded.Subtitles,
                                    label = CinarStrings.t("الترجمة", "Subtitles"),
                                    active = primarySubtitle != null,
                                    accent = accentPrimary,
                                    onClick = { showSubSheet = true }
                                )
                            }
                            item(key = "dock_sub_sync") {
                                PlayerDockPill(
                                    icon = Icons.Rounded.AutoFixHigh,
                                    label = CinarStrings.t("زامن الترجمة", "Auto-Sync"),
                                    active = autoSyncPillText != null,
                                    accent = CinarChampagneGold,
                                    onClick = {
                                        if (primarySubtitle != null) {
                                            onOffsetChange(0L, true)
                                            autoSyncPillText = tr("تمت مزامنة الترجمة مع العمل", "Subtitle auto-synced to title")
                                        } else {
                                            onSearchArabicSubtitles { _, msg ->
                                                autoSyncPillText = msg
                                            }
                                            autoSyncPillText = tr("جاري ضبط ومزامنة الترجمة العربية...", "Finding & syncing Arabic subtitles...")
                                        }
                                    }
                                )
                            }
                            item(key = "dock_audio") {
                                PlayerDockPill(
                                    icon = Icons.Rounded.GraphicEq,
                                    label = tr("الصوت", "Audio"),
                                    active = cinemaAudioMode || audioBoostOn,
                                    accent = CinarOliveSoft,
                                    onClick = { showAudioSheet = true }
                                )
                            }
                            item(key = "dock_source") {
                                PlayerDockPill(
                                    icon = Icons.Rounded.Layers,
                                    label = "${CinarStrings.t("المصدر", "Source")} · ${activeSource.quality}",
                                    active = false,
                                    accent = CinarChampagneGold,
                                    onClick = { showSourcesSheet = true }
                                )
                            }
                            item(key = "dock_hdr") {
                                PlayerDockPill(
                                    icon = Icons.Rounded.HdrOn,
                                    label = "HDR",
                                    active = hdrCinemaMode,
                                    accent = CinarChampagneGold,
                                    onClick = { toggleHdrCinema() }
                                )
                            }
                            item(key = "dock_speed") {
                                PlayerDockPill(
                                    icon = Icons.Rounded.Speed,
                                    label = "${playbackSpeed}x",
                                    active = playbackSpeed != 1.0f,
                                    accent = accentSecondary,
                                    onClick = { showSpeedSheet = true }
                                )
                            }
                            item(key = "dock_aspect") {
                                PlayerDockPill(
                                    icon = Icons.Rounded.AspectRatio,
                                    label = resizeLabel,
                                    active = resizeMode != AspectRatioFrameLayout.RESIZE_MODE_FIT,
                                    accent = accentPrimary,
                                    onClick = {
                                        resizeMode = when (resizeMode) {
                                            AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                            AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                                            AspectRatioFrameLayout.RESIZE_MODE_FILL -> AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
                                            else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                                        }
                                        val labelNow = when (resizeMode) {
                                            AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> tr("نسبة العرض: تكبير", "Aspect: Zoom")
                                            AspectRatioFrameLayout.RESIZE_MODE_FILL -> tr("نسبة العرض: تمديد", "Aspect: Fill")
                                            AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH -> tr("نسبة العرض: عرض كامل", "Aspect: Wide")
                                            else -> tr("نسبة العرض: ملائم", "Aspect: Fit")
                                        }
                                        quickActionEmoji = "🎬"
                                        quickActionToast = labelNow
                                    }
                                )
                            }
                            if (nextEpisode != null) {
                                item(key = "dock_next") {
                                    PlayerDockPill(
                                        icon = Icons.Rounded.SkipNext,
                                        label = "${CinarStrings.t("التالية", "Next")} · E${nextEpisode.number}",
                                        active = false,
                                        accent = CinarChampagneGold,
                                        onClick = { onPlayEpisode(nextEpisode) }
                                    )
                                }
                            }
                            if (session.episodes.isNotEmpty()) {
                                item(key = "dock_episodes") {
                                    PlayerDockPill(
                                        icon = Icons.Rounded.ListAlt,
                                        label = CinarStrings.t("الحلقات", "Episodes"),
                                        active = false,
                                        accent = accentSecondary,
                                        onClick = { showEpisodesSheet = true }
                                    )
                                }
                            }
                            item(key = "dock_rotate") {
                                PlayerDockCircleButton(
                                    icon = Icons.Rounded.ScreenRotation,
                                    contentDescription = if (isLandscape) CinarStrings.t("طولي", "Portrait") else CinarStrings.t("عرضي", "Landscape"),
                                    active = isLandscape,
                                    onClick = {
                                        isLandscape = !isLandscape
                                        activity?.requestedOrientation = if (isLandscape) {
                                            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                        } else {
                                            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                        }
                                    }
                                )
                            }
                            item(key = "dock_sleep") {
                                val sleepLabel = if (watchTimerMinutes > 0) "${watchTimerMinutes}m" else tr("نوم", "Sleep")
                                PlayerDockPill(
                                    icon = Icons.Rounded.Timer,
                                    label = sleepLabel,
                                    active = watchTimerMinutes > 0,
                                    accent = CinarChampagneGold,
                                    onClick = { showTimerSheet = true }
                                )
                            }
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && activity != null) {
                                item(key = "dock_pip") {
                                    PlayerDockCircleButton(
                                        icon = Icons.Rounded.PictureInPictureAlt,
                                        contentDescription = tr("صورة داخل صورة", "Picture in Picture"),
                                        active = false,
                                        onClick = {
                                            runCatching {
                                                val ratio = if (videoWidth > 0 && videoHeight > 0) {
                                                    val aspect = (videoWidth.toFloat() / videoHeight.toFloat()).coerceIn(0.5f, 2.35f)
                                                    Rational((aspect * 100).roundToInt(), 100)
                                                } else Rational(16, 9)
                                                val params = PictureInPictureParams.Builder()
                                                    .setAspectRatio(ratio)
                                                    .build()
                                                activity.enterPictureInPictureMode(params)
                                            }
                                        }
                                    )
                                }
                            }
                            item(key = "dock_more") {
                                PlayerDockCircleButton(
                                    icon = Icons.Rounded.Tune,
                                    contentDescription = tr("المزيد", "More"),
                                    active = loopPointA != null || watchTimerMinutes > 0 || showStatsHud,
                                    onClick = { showMoreToolsSheet = true }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Upgraded Smart Live Sources Sheet (shared with Detail)
    if (showSourcesSheet) {
        CinarSmartSourcesSheet(
            sources = session.sources,
            activeSourceIndex = activeSourceIndex,
            activeQualityLabel = activeSource.quality,
            onSelectSource = { idx, _ ->
                activeSourceIndex = idx
                showSourcesSheet = false
            },
            onDismiss = { showSourcesSheet = false },
            headerExtraContent = {
                CinarLuxuryGlassCard(shape = RoundedCornerShape(18.dp), containerColor = Color(0xFF0E110E), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            CinarStrings.t("تحكم سريع في التشغيل", "Quick Playback Controls"),
                            style = MaterialTheme.typography.labelMedium,
                            color = CinarChampagneGold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            item {
                                Surface(
                                    onClick = { onUpdatePlayerSettings { it.copy(autoNextEpisode = !it.autoNextEpisode) } },
                                    shape = RoundedCornerShape(50),
                                    color = if (playerSettings.autoNextEpisode) CinarOliveMuted.copy(alpha = 0.46f) else Color(0xFF171A16),
                                    border = BorderStroke(0.8.dp, if (playerSettings.autoNextEpisode) CinarOliveSoft.copy(alpha = 0.72f) else CinarPureWhite.copy(alpha = 0.14f)),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                        Text(
                                            CinarStrings.t("تلقائي للتالية", "Auto-Next"),
                                            fontSize = 11.sp,
                                            color = CinarPureWhite,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                            item {
                                Surface(
                                    onClick = { onUpdatePlayerSettings { it.copy(dialogueModeEnabled = !it.dialogueModeEnabled) } },
                                    shape = RoundedCornerShape(50),
                                    color = if (playerSettings.dialogueModeEnabled) CinarOliveMuted.copy(alpha = 0.46f) else Color(0xFF171A16),
                                    border = BorderStroke(0.8.dp, if (playerSettings.dialogueModeEnabled) CinarOliveSoft.copy(alpha = 0.72f) else CinarPureWhite.copy(alpha = 0.14f)),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                        Text(
                                            CinarStrings.t("وضوح الحوار", "Dialogue Boost"),
                                            fontSize = 11.sp,
                                            color = CinarPureWhite,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                            item {
                                val nextStep = when (playerSettings.seekStepSeconds) {
                                    5 -> 10
                                    10 -> 15
                                    else -> 5
                                }
                                Surface(
                                    onClick = { onUpdatePlayerSettings { it.copy(seekStepSeconds = nextStep) } },
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFF171A16),
                                    border = BorderStroke(0.8.dp, CinarPureWhite.copy(alpha = 0.16f)),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                        Text(
                                            CinarStrings.t("تقديم ${playerSettings.seekStepSeconds}ث", "Seek ${playerSettings.seekStepSeconds}s"),
                                            fontSize = 11.sp,
                                            color = CinarPureWhite,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                            item {
                                val nextDelay = when (playerSettings.audioDelayMs) {
                                    0L -> 250L
                                    250L -> -250L
                                    else -> 0L
                                }
                                Surface(
                                    onClick = { onUpdatePlayerSettings { it.copy(audioDelayMs = nextDelay) } },
                                    shape = RoundedCornerShape(50),
                                    color = if (playerSettings.audioDelayMs != 0L) CinarOliveMuted.copy(alpha = 0.44f) else Color(0xFF171A16),
                                    border = BorderStroke(0.8.dp, CinarPureWhite.copy(alpha = 0.16f)),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                        Text(
                                            CinarStrings.t("تأخير الصوت ${playerSettings.audioDelayMs}ms", "Audio ${playerSettings.audioDelayMs}ms"),
                                            fontSize = 11.sp,
                                            color = CinarPureWhite,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                            item {
                                Surface(
                                    onClick = {
                                        showSourcesSheet = false
                                        onOpenExternalPlayer(activeSource.url, session.item.title)
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFF171A16),
                                    border = BorderStroke(0.8.dp, CinarWarmStone.copy(alpha = 0.38f)),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                        Text(
                                            CinarStrings.t("مشغل خارجي", "External Player"),
                                            fontSize = 11.sp,
                                            color = CinarPureWhite,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        )
    }

    // Episodes Quick Switcher Sheet (for Series / Anime)
    if (showEpisodesSheet) {
        val sortedEps = remember(session.episodes) {
            session.episodes.sortedWith(compareBy({ it.season }, { it.number }))
        }
        ModalBottomSheet(onDismissRequest = { showEpisodesSheet = false }, containerColor = Color(0xFF0B0C0B)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    CinarStrings.t("الحلقات (${sortedEps.size})", "Episodes (${sortedEps.size})"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = CinarPureWhite
                )
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(sortedEps, key = { it.id }) { ep ->
                        val isCurrent = session.episode?.season == ep.season && session.episode.number == ep.number
                        val epThumb = ep.thumbnailUrl?.takeIf { it.isNotBlank() }
                            ?: session.item.backdropUrl?.takeIf { it.isNotBlank() }
                            ?: session.item.posterUrl?.takeIf { it.isNotBlank() }
                        CinarLuxuryGlassCard(
                            onClick = {
                                showEpisodesSheet = false
                                if (!isCurrent) onPlayEpisode(ep)
                            },
                            shape = RoundedCornerShape(18.dp),
                            containerColor = if (isCurrent) CinarOliveDeep.copy(alpha = 0.72f) else Color(0xFF141614),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(102.dp)
                                        .height(58.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isCurrent) CinarPureWhite.copy(alpha = 0.14f) else Color(0xFF1E201D))
                                        .border(0.8.dp, if (isCurrent) CinarPureWhite.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (epThumb != null) {
                                        coil.compose.AsyncImage(
                                            model = epThumb,
                                            contentDescription = ep.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color(0x55050605))
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isCurrent) CinarPureWhite else Color(0xD6050605),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(4.dp)
                                    ) {
                                        Text(
                                            "E${ep.number}",
                                            fontWeight = FontWeight.Black,
                                            color = if (isCurrent) Color.Black else CinarPureWhite,
                                            fontSize = 9.5.sp,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "S${ep.season}E${ep.number} • ${ep.title}",
                                        fontWeight = FontWeight.Bold,
                                        color = CinarPureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text("${ep.durationMinutes}m", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                                }
                                if (isCurrent) CinarMetaPill(CinarStrings.t("يُعرض الآن", "Playing"), accent = CinarSuccess)
                            }
                        }
                    }
                }
            }
        }
    }

    // Scene Chapters Sheet
    if (showChaptersSheet) {
        ModalBottomSheet(onDismissRequest = { showChaptersSheet = false }, containerColor = Color(0xFF0B0C0B)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CinarGlowEmoji(emoji = "🎞️", sizeSp = 20, glowSizeDp = 32.dp, tint = CinarPureWhite)
                    Text(
                        CinarStrings.t("فصول المشاهد", "Scene Chapters"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = CinarPureWhite
                    )
                }
                val activeSheetChapter = session.item.chapters.lastOrNull { ticker.positionMs >= it.timestampMs }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(session.item.chapters, key = { "${it.timestampMs}_${it.title}" }) { chap ->
                        val isCurrent = activeSheetChapter == chap
                        CinarLuxuryGlassCard(
                            onClick = {
                                exoPlayer.seekTo(chap.timestampMs)
                                showChaptersSheet = false
                            },
                            shape = RoundedCornerShape(18.dp),
                            containerColor = if (isCurrent) CinarOliveDeep.copy(alpha = 0.72f) else Color(0xFF141614),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(chap.title, fontWeight = FontWeight.Bold, color = CinarPureWhite, modifier = Modifier.weight(1f))
                                CinarMetaPill(formatTimeMs(chap.timestampMs), accent = if (isCurrent) CinarChampagneGold else CinarPureWhite)
                            }
                        }
                    }
                }
            }
        }
    }

    // Subtitles Quick Sheet
    if (showSubSheet) {
        ModalBottomSheet(onDismissRequest = { showSubSheet = false }, containerColor = Color(0xFF0B0C0B)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CinarGlowEmoji(emoji = "📚", sizeSp = 20, glowSizeDp = 32.dp, tint = CinarPureWhite)
                    Text(CinarStrings.t("محرك الترجمة سينار", "CINAR Subtitle Engine"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = Color.White)
                }
                // Direct live Arabic subtitle search from enabled addons
                Surface(
                    onClick = {
                        if (!subSearchLoading) {
                            subSearchLoading = true
                            subSearchMessage = null
                            onSearchArabicSubtitles { count, message ->
                                subSearchLoading = false
                                subSearchMessage = message
                                if (count > 0) {
                                    quickActionEmoji = "📚"
                                    quickActionToast = message
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = CinarOliveDeep.copy(alpha = 0.56f),
                    border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.48f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("player_search_arabic_subs_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (subSearchLoading) {
                            CircularProgressIndicator(
                                color = CinarChampagneGold,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                Icons.Rounded.Search,
                                contentDescription = null,
                                tint = CinarChampagneGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = CinarStrings.t("بحث مباشر عن ترجمة عربية", "Search Arabic Subtitles Live"),
                                color = CinarPureWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = subSearchMessage ?: CinarStrings.t(
                                    "جلب الترجمات من الإضافات المفعلة فوراً",
                                    "Fetch from enabled subtitle addons"
                                ),
                                color = if (subSearchMessage != null) CinarChampagneGold else CinarWarmStone,
                                fontSize = 11.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(CinarStrings.t("الترجمة المزدوجة (Dual Subtitle)", "Dual Subtitle Mode"), color = Color.White)
                    Switch(checked = subtitleSettings.dualSubEnabled, onCheckedChange = onToggleDualSub)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(CinarStrings.t("التوقيت: ${subtitleSettings.offsetMs}ms", "Sync: ${subtitleSettings.offsetMs}ms"), color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(onClick = { onOffsetChange(-500L, false) }, modifier = Modifier.height(48.dp)) { Text("-0.5", color = CinarPureWhite, fontSize = 11.sp) }
                        OutlinedButton(onClick = { onOffsetChange(-250L, false) }, modifier = Modifier.height(48.dp)) { Text("-0.25", color = CinarPureWhite, fontSize = 11.sp) }
                        OutlinedButton(onClick = { onOffsetChange(0L, true) }, modifier = Modifier.height(48.dp)) { Text("0", color = CinarChampagneGold, fontSize = 11.sp) }
                        OutlinedButton(onClick = { onOffsetChange(250L, false) }, modifier = Modifier.height(48.dp)) { Text("+0.25", color = CinarPureWhite, fontSize = 11.sp) }
                        OutlinedButton(onClick = { onOffsetChange(500L, false) }, modifier = Modifier.height(48.dp)) { Text("+0.5", color = CinarPureWhite, fontSize = 11.sp) }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(CinarStrings.t("حجم الخط: ${subSizeStep.toInt()}sp", "Font Size: ${subSizeStep.toInt()}sp"), color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = {
                                val next = (subSizeStep - 2f).coerceAtLeast(13f)
                                subSizeStep = next
                                onUpdateSubtitleSettings { it.copy(fontSizeSp = next) }
                            },
                            modifier = Modifier.height(48.dp).testTag("player_sub_size_minus")
                        ) { Text("A-", color = CinarPureWhite) }
                        OutlinedButton(
                            onClick = {
                                val next = (subSizeStep + 2f).coerceAtMost(30f)
                                subSizeStep = next
                                onUpdateSubtitleSettings { it.copy(fontSizeSp = next) }
                            },
                            modifier = Modifier.height(48.dp).testTag("player_sub_size_plus")
                        ) { Text("A+", color = CinarPureWhite) }
                    }
                }
                // Live Font Preset Picker
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(CinarStrings.t("خط الترجمة", "Subtitle Font"), color = CinarWarmStone, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val presets = listOf("Cairo", "Readex", "Tajawal", "IBM Plex", "Almarai", "Amiri")
                        items(presets, key = { it }) { preset ->
                            val active = subtitleSettings.fontPreset.contains(preset.substringBefore(" "), ignoreCase = true)
                            Surface(
                                onClick = { onUpdateSubtitleSettings { it.copy(fontPreset = preset) } },
                                shape = RoundedCornerShape(50),
                                color = if (active) CinarOliveSoft else Color(0xFF141814),
                                border = BorderStroke(1.dp, if (active) CinarOliveSoft else Color.White.copy(alpha = 0.14f)),
                                modifier = Modifier.height(48.dp).testTag("player_sub_font_${preset.lowercase().replace(" ", "_")}")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                    Text(
                                        text = preset,
                                        fontFamily = resolveSubtitleFontFamily(preset),
                                        color = if (active) Color.Black else CinarPureWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
                // Live Background Opacity Pills
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(CinarStrings.t("خلفية الترجمة", "Subtitle Backdrop"), color = CinarWarmStone, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        val opacities = listOf(0f to "0%", 0.40f to "40%", 0.65f to "65%", 0.88f to "88%")
                        opacities.forEach { (alpha, label) ->
                            val active = kotlin.math.abs(subtitleSettings.backgroundColorAlpha - alpha) < 0.08f
                            Surface(
                                onClick = { onUpdateSubtitleSettings { it.copy(backgroundColorAlpha = alpha) } },
                                shape = RoundedCornerShape(50),
                                color = if (active) CinarChampagneGold else Color(0xFF141814),
                                border = BorderStroke(1.dp, if (active) CinarChampagneGold else Color.White.copy(alpha = 0.14f)),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("player_sub_bg_${label.removeSuffix("%")}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        color = if (active) Color.Black else CinarPureWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(CinarStrings.t("السرعة السريعة والصوت", "Quick Speed & Audio"), color = CinarWarmStone, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf(0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f), key = { it }) { spd ->
                            val isAct = playbackSpeed == spd
                            Surface(
                                onClick = {
                                    playbackSpeed = spd
                                    exoPlayer.setPlaybackSpeed(spd)
                                    quickActionEmoji = "⏱️"
                                    quickActionToast = "${spd}x"
                                },
                                shape = RoundedCornerShape(50),
                                color = if (isAct) CinarOliveSoft else Color(0xFF141814),
                                border = BorderStroke(1.dp, if (isAct) CinarOliveSoft else Color.White.copy(alpha = 0.14f)),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                    Text("${spd}x", color = if (isAct) Color.Black else CinarPureWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                        item {
                            Surface(
                                onClick = {
                                    showSubSheet = false
                                    showAudioSheet = true
                                },
                                shape = RoundedCornerShape(50),
                                color = Color(0xFF141814),
                                border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.48f)),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                ) {
                                    CinarGlowIcon(
                                        imageVector = Icons.Rounded.VolumeUp,
                                        contentDescription = null,
                                        tint = CinarPureWhite,
                                        iconSize = 15.dp,
                                        glowColor = CinarOliveSoft
                                    )
                                    Text(
                                        CinarStrings.t("المسارات الصوتية", "Audio Tracks"),
                                        color = CinarPureWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
                availableSubtitles.forEach { track ->
                    val isPrimary = primarySubtitle?.id == track.id
                    CinarLuxuryGlassCard(
                        onClick = { onSelectPrimarySub(track) },
                        shape = RoundedCornerShape(16.dp),
                        containerColor = if (isPrimary) CinarOliveDeep.copy(alpha = 0.72f) else Color(0xFF141614),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.ClosedCaption, contentDescription = null, tint = if (isPrimary) CinarPureWhite else Color.Gray)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(track.label, color = Color.White, fontWeight = FontWeight.Medium)
                                Text("${track.format} • ${track.cues.size} lines • Quality ${track.qualityScore}%", color = CinarWarmStone, fontSize = 11.sp)
                            }
                        }
                    }
                }
                CinarGradientButton(
                    text = CinarStrings.t("فتح استوديو الترجمة الكامل", "Open Full Subtitle Studio"),
                    onClick = {
                        showSubSheet = false
                        onOpenSubtitleStudio()
                    },
                    icon = Icons.Rounded.Subtitles,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Speed Sheet (expanded with 1.75x)
    if (showSpeedSheet) {
        ModalBottomSheet(onDismissRequest = { showSpeedSheet = false }, containerColor = Color(0xFF0B0C0B)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CinarGlowEmoji(emoji = "⏱️", sizeSp = 20, glowSizeDp = 32.dp, tint = CinarPureWhite)
                    Text(CinarStrings.t("سرعة التشغيل", "Playback Speed"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = Color.White)
                }
                LazyRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f), key = { it }) { spd ->
                        val active = playbackSpeed == spd
                        val interaction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                playbackSpeed = spd
                                exoPlayer.setPlaybackSpeed(spd)
                                showSpeedSheet = false
                                quickActionEmoji = "⏱️"
                                quickActionToast = "${spd}x"
                            },
                            interactionSource = interaction,
                            shape = RoundedCornerShape(50),
                            color = if (active) CinarPureWhite else Color(0xFF151715),
                            border = BorderStroke(1.dp, if (active) CinarPureWhite else Color.White.copy(alpha = 0.14f)),
                            modifier = Modifier.height(48.dp).cinarPressScale(interaction, 0.94f)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                                Text("${spd}x", color = if (active) Color.Black else CinarPureWhite, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Watch Timer Sheet
    if (showTimerSheet) {
        ModalBottomSheet(onDismissRequest = { showTimerSheet = false }, containerColor = Color(0xFF0B0C0B)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CinarGlowEmoji(emoji = "🌙", sizeSp = 22, glowSizeDp = 34.dp, tint = CinarPureWhite)
                    Text(CinarStrings.t("مؤقت النوم والتوقف التلقائي", "CINAR Watch Timer"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = Color.White)
                }
                Text(
                    text = CinarStrings.t(
                        "يشمل خفوتاً تدريجياً للصوت والسطوع آخر ٢٠ ثانية قبل التوقف",
                        "Includes a gentle 20s audio & brightness fade-out before pausing"
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = CinarWarmStone
                )
                if (sleepTimerSecondsLeft > 0) {
                    val remMin = sleepTimerSecondsLeft / 60
                    val remSec = sleepTimerSecondsLeft % 60
                    Text(
                        text = CinarStrings.t(
                            "المتبقي: ${remMin}:${remSec.toString().padStart(2, '0')}",
                            "Time left: ${remMin}:${remSec.toString().padStart(2, '0')}"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = accentPrimary
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 15, 30, 60, 90).forEach { mins ->
                        val active = watchTimerMinutes == mins
                        val interaction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                watchTimerMinutes = mins
                                sleepTimerSecondsLeft = mins * 60
                                quickActionEmoji = "🌙"
                                if (mins == 0) {
                                    exoPlayer.volume = 1f
                                    activity?.window?.let { win ->
                                        val lp = win.attributes
                                        lp.screenBrightness = brightnessLevel
                                        win.attributes = lp
                                    }
                                    quickActionToast = tr("تم إيقاف مؤقت النوم", "Sleep timer off")
                                } else {
                                    quickActionToast = tr("سيتوقف خلال $mins دقيقة بخفوت هادئ", "Gentle fade-out in ${mins}m")
                                }
                                showTimerSheet = false
                            },
                            interactionSource = interaction,
                            shape = RoundedCornerShape(50),
                            color = if (active) CinarPureWhite else Color(0xFF151715),
                            border = BorderStroke(1.dp, if (active) CinarPureWhite else Color.White.copy(alpha = 0.14f)),
                            modifier = Modifier.weight(1f).height(48.dp).cinarPressScale(interaction, 0.94f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    if (mins == 0) CinarStrings.t("إيقاف", "Off") else "${mins}m",
                                    color = if (active) Color.Black else CinarPureWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    PlayerMoreToolsSheet(
        visible = showMoreToolsSheet,
        loopPointA = loopPointA,
        loopPointB = loopPointB,
        watchTimerMinutes = watchTimerMinutes,
        showStatsHud = showStatsHud,
        hdrCinemaMode = hdrCinemaMode,
        cinemaAudioMode = cinemaAudioMode,
        spatialAudioAvailable = spatialAudioAvailable,
        canEnterPip = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && activity != null,
        onDismiss = { showMoreToolsSheet = false },
        onToggleLoopAB = {
            val nowPos = exoPlayer.currentPosition.coerceAtLeast(0L)
            when {
                loopPointA == null -> loopPointA = nowPos
                loopPointB == null -> loopPointB = nowPos.coerceAtLeast(loopPointA!! + 1000L)
                else -> { loopPointA = null; loopPointB = null }
            }
        },
        onAddBookmark = {
            val nowPos = exoPlayer.currentPosition.coerceAtLeast(0L)
            onAddBookmark(nowPos, "Moment @ ${formatTimeMs(nowPos)}")
            quickActionEmoji = "🔖"
            quickActionToast = tr("تم حفظ المشهد بالمكتبة", "Moment bookmarked")
        },
        onOpenTimer = { showTimerSheet = true },
        onToggleStats = { showStatsHud = !showStatsHud },
        onEnterPip = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && activity != null) {
                runCatching {
                    val ratio = if (videoWidth > 0 && videoHeight > 0) {
                        Rational(videoWidth.coerceAtLeast(1), videoHeight.coerceAtLeast(1))
                    } else Rational(16, 9)
                    val params = PictureInPictureParams.Builder()
                        .setAspectRatio(ratio)
                        .build()
                    activity.enterPictureInPictureMode(params)
                }
            }
        },
        onToggleHdrCinema = { toggleHdrCinema() },
        onToggleCinemaAudio = { toggleCinemaAudio() },
        onOpenEqStudio = { showAudioSheet = true }
    )

    // Interactive Graphic Equalizer & Preset Audio Studio Sheet
    if (showAudioSheet) {
        val currentBandsRef by rememberUpdatedState(eqBandsDb)
        ModalBottomSheet(
            onDismissRequest = { showAudioSheet = false },
            containerColor = Color(0xFF070807)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CinarGlowEmoji(
                            emoji = "🎧",
                            sizeSp = 22,
                            glowSizeDp = 36.dp,
                            tint = CinarPureWhite
                        )
                        Column {
                            Text(
                                text = CinarStrings.t("استوديو الصوت والمعادل", "Audio Equalizer Studio"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = CinarPureWhite
                            )
                            Text(
                                text = if (eqHardwareActive) {
                                    CinarStrings.t("معادل DSP 5 نطاقات نشط • ${selectedAudioPreset.subtitleAr}", "5-Band Hardware DSP • ${selectedAudioPreset.labelEn}")
                                } else {
                                    CinarStrings.t(selectedAudioPreset.subtitleAr, "Interactive Audio Profiles")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = CinarWarmStone
                            )
                        }
                    }
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedAudioPreset = CinarAudioPreset.STANDARD
                            eqBandsDb = CinarAudioPreset.STANDARD.bandsDb
                            bassBoostStrength = 0
                            audioBoostOn = false
                            onUpdatePlayerSettings {
                                it.copy(
                                    audioPreset = CinarAudioPreset.STANDARD,
                                    eqBandsCsv = CinarAudioPreset.STANDARD.bandsDb.joinToString(","),
                                    audioBoostEnabled = false,
                                    dialogueModeEnabled = false
                                )
                            }
                            quickActionEmoji = "🎧"
                            quickActionToast = tr("تمت إعادة الصوت للوضع القياسي", "Audio reset to Standard")
                        },
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF151815),
                        border = BorderStroke(1.dp, CinarWarmStone.copy(alpha = 0.32f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("eq_reset_flat_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                            Text(
                                text = CinarStrings.t("تصفير 0dB", "Reset"),
                                color = CinarPureWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Preset Audio Profiles Row (Cinema, Dialogue Boost, Bass Surge, Standard, Custom)
                val orderedPresets = remember {
                    listOf(
                        CinarAudioPreset.CINEMA,
                        CinarAudioPreset.DIALOGUE_BOOST,
                        CinarAudioPreset.BASS_SURGE,
                        CinarAudioPreset.STANDARD,
                        CinarAudioPreset.CUSTOM
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(orderedPresets, key = { it.name }) { preset ->
                        val active = selectedAudioPreset == preset
                        val inter = remember { MutableInteractionSource() }
                        val presetEmoji = when (preset) {
                            CinarAudioPreset.CINEMA -> "🎬"
                            CinarAudioPreset.DIALOGUE_BOOST -> "🎙️"
                            CinarAudioPreset.BASS_SURGE -> "🔊"
                            CinarAudioPreset.STANDARD -> "🎛️"
                            CinarAudioPreset.CUSTOM -> "🎼"
                        }
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedAudioPreset = preset
                                if (preset != CinarAudioPreset.CUSTOM) {
                                    eqBandsDb = preset.bandsDb
                                    bassBoostStrength = preset.bassStrength
                                    val nextBoost = preset == CinarAudioPreset.CINEMA || preset == CinarAudioPreset.BASS_SURGE
                                    val nextDialogue = preset == CinarAudioPreset.DIALOGUE_BOOST
                                    audioBoostOn = nextBoost
                                    onUpdatePlayerSettings {
                                        it.copy(
                                            audioPreset = preset,
                                            eqBandsCsv = preset.bandsDb.joinToString(","),
                                            audioBoostEnabled = nextBoost,
                                            dialogueModeEnabled = nextDialogue
                                        )
                                    }
                                    quickActionEmoji = presetEmoji
                                    quickActionToast = tr(preset.labelAr, preset.labelEn)
                                } else {
                                    onUpdatePlayerSettings { it.copy(audioPreset = CinarAudioPreset.CUSTOM) }
                                }
                            },
                            interactionSource = inter,
                            shape = RoundedCornerShape(50),
                            color = if (active) CinarOliveSoft else Color(0xFF151814),
                            border = BorderStroke(
                                1.dp,
                                if (active) CinarOliveSoft else CinarWarmStone.copy(alpha = 0.28f)
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .cinarPressScale(inter, 0.94f)
                                .testTag("audio_preset_${preset.name}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CinarGlowEmoji(
                                    emoji = presetEmoji,
                                    sizeSp = 15,
                                    glowSizeDp = 24.dp,
                                    tint = if (active) Color(0xFF0A0C0A) else CinarPureWhite
                                )
                                Text(
                                    text = CinarStrings.t(preset.labelAr, preset.labelEn),
                                    color = if (active) Color(0xFF0A0C0A) else CinarPureWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Live Bezier Frequency Response Curve Canvas + Interactive 5-Band Faders
                CinarLuxuryGlassCard(
                    shape = RoundedCornerShape(22.dp),
                    containerColor = Color(0xFF0D100D),
                    accentPrimary = CinarOliveSoft,
                    accentSecondary = CinarWarmStone,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Frequency Response Curve Visualizer
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF050605))
                        ) {
                            val w = size.width
                            val h = size.height
                            val midY = h / 2f
                            val topGridY = h * 0.24f
                            val botGridY = h * 0.76f
                            drawLine(
                                color = CinarWarmStone.copy(alpha = 0.12f),
                                start = Offset(0f, topGridY),
                                end = Offset(w, topGridY),
                                strokeWidth = 1f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f), 0f)
                            )
                            drawLine(
                                color = CinarWarmStone.copy(alpha = 0.12f),
                                start = Offset(0f, botGridY),
                                end = Offset(w, botGridY),
                                strokeWidth = 1f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f), 0f)
                            )
                            drawLine(
                                color = CinarWarmStone.copy(alpha = 0.26f),
                                start = Offset(0f, midY),
                                end = Offset(w, midY),
                                strokeWidth = 1.2f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                            )
                            val pts = eqBandsDb.mapIndexed { i, db ->
                                val x = w * (0.08f + (i / 4f) * 0.84f)
                                val norm = ((db + 12f) / 24f).coerceIn(0f, 1f)
                                val y = h * (0.86f - norm * 0.72f)
                                Offset(x, y)
                            }
                            if (pts.size == 5) {
                                val curvePath = Path().apply {
                                    moveTo(pts.first().x, pts.first().y)
                                    for (i in 0 until pts.lastIndex) {
                                        val p0 = pts[i]
                                        val p1 = pts[i + 1]
                                        val cx = (p0.x + p1.x) / 2f
                                        cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                                    }
                                }
                                val fillPath = Path().apply {
                                    addPath(curvePath)
                                    lineTo(pts.last().x, h)
                                    lineTo(pts.first().x, h)
                                    close()
                                }
                                drawPath(
                                    path = fillPath,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            CinarOliveSoft.copy(alpha = 0.38f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                drawPath(
                                    path = curvePath,
                                    color = CinarOliveSoft,
                                    style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                                pts.forEach { pt ->
                                    drawCircle(color = CinarOliveSoft.copy(alpha = 0.45f), radius = 8.5f, center = pt)
                                    drawCircle(color = CinarPureWhite, radius = 4.5f, center = pt)
                                }
                            }
                        }

                        // 5 Interactive Vertical Band Faders
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            eqBandsDb.forEachIndexed { idx, db ->
                                var faderHeightPx by remember { mutableIntStateOf(1) }
                                val updateBandAtY: (Float) -> Unit = { y ->
                                    val h = faderHeightPx.coerceAtLeast(1).toFloat()
                                    val norm = 1f - (y / h).coerceIn(0f, 1f)
                                    val snapped = (((norm * 24f - 12f) * 2f).roundToInt() / 2f).coerceIn(-12f, 12f)
                                    val prev = currentBandsRef[idx]
                                    if (snapped != prev) {
                                        if (prev * snapped <= 0f && snapped == 0f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        val nextBands = currentBandsRef.toMutableList().apply { this[idx] = snapped }
                                        eqBandsDb = nextBands
                                        selectedAudioPreset = CinarAudioPreset.CUSTOM
                                        onUpdatePlayerSettings {
                                            it.copy(
                                                audioPreset = CinarAudioPreset.CUSTOM,
                                                eqBandsCsv = nextBands.joinToString(",")
                                            )
                                        }
                                    }
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val formattedDb = if (db == 0f) "0" else {
                                        val absVal = if (db % 1f == 0f) "${db.toInt()}" else String.format(Locale.US, "%.1f", db)
                                        if (db > 0f && !absVal.startsWith("+")) "+$absVal" else absVal
                                    }
                                    Text(
                                        text = formattedDb,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (kotlin.math.abs(db) > 0.1f) CinarPureWhite else CinarWarmStone,
                                        fontSize = 11.sp
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(138.dp)
                                            .onSizeChanged { faderHeightPx = it.height }
                                            .pointerInput(idx) {
                                                detectTapGestures { offset ->
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    updateBandAtY(offset.y)
                                                }
                                            }
                                            .pointerInput(idx) {
                                                detectVerticalDragGestures(
                                                    onDragStart = { offset -> updateBandAtY(offset.y) },
                                                    onVerticalDrag = { change, _ ->
                                                        change.consume()
                                                        updateBandAtY(change.position.y)
                                                    }
                                                )
                                            }
                                            .testTag("eq_fader_band_$idx"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            val cx = size.width / 2f
                                            val topPad = 10.dp.toPx()
                                            val trackH = (size.height - topPad * 2f).coerceAtLeast(10f)
                                            val zeroY = topPad + trackH / 2f
                                            val norm = ((db + 12f) / 24f).coerceIn(0f, 1f)
                                            val thumbY = topPad + trackH * (1f - norm)

                                            // Track background
                                            drawLine(
                                                color = Color(0xFF232722),
                                                start = Offset(cx, topPad),
                                                end = Offset(cx, topPad + trackH),
                                                strokeWidth = 6.dp.toPx(),
                                                cap = StrokeCap.Round
                                            )
                                            // Center 0dB tick
                                            drawLine(
                                                color = CinarWarmStone.copy(alpha = 0.45f),
                                                start = Offset(cx - 8.dp.toPx(), zeroY),
                                                end = Offset(cx + 8.dp.toPx(), zeroY),
                                                strokeWidth = 1.5.dp.toPx()
                                            )
                                            // Active olive fill from 0dB to thumb
                                            drawLine(
                                                color = CinarOliveSoft,
                                                start = Offset(cx, zeroY),
                                                end = Offset(cx, thumbY),
                                                strokeWidth = 6.dp.toPx(),
                                                cap = StrokeCap.Round
                                            )
                                            // Tactile thumb
                                            drawCircle(
                                                color = CinarOliveDeep,
                                                radius = 10.dp.toPx(),
                                                center = Offset(cx, thumbY)
                                            )
                                            drawCircle(
                                                color = CinarPureWhite,
                                                radius = 6.5.dp.toPx(),
                                                center = Offset(cx, thumbY)
                                            )
                                        }
                                    }
                                    Text(
                                        text = eqBandFreqLabels.getOrElse(idx) { "" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CinarWarmStone,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Bass Surge Depth Slider + Audio Boost / Dialogue Mode Switches
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CinarGlowEmoji(emoji = "🔊", sizeSp = 15, glowSizeDp = 24.dp, tint = CinarPureWhite)
                            Text(
                                text = CinarStrings.t("عمق الترددات المنخفضة (Bass)", "Sub-Bass Surge Depth"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = CinarPureWhite
                            )
                        }
                        Text(
                            text = "${bassBoostStrength / 10}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = CinarOliveSoft
                        )
                    }
                    Slider(
                        value = bassBoostStrength.toFloat(),
                        onValueChange = { v ->
                            bassBoostStrength = v.roundToInt().coerceIn(0, 1000)
                        },
                        valueRange = 0f..1000f,
                        colors = SliderDefaults.colors(
                            thumbColor = CinarPureWhite,
                            activeTrackColor = CinarOliveSoft,
                            inactiveTrackColor = Color(0xFF232722)
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = CinarStrings.t("تعزيز الصوت السينمائي", "Cinema Loudness Boost"),
                        color = CinarPureWhite,
                        fontWeight = FontWeight.SemiBold
                    )
                    Switch(
                        checked = audioBoostOn,
                        onCheckedChange = { enabled ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            audioBoostOn = enabled
                            onUpdatePlayerSettings { it.copy(audioBoostEnabled = enabled) }
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = CinarStrings.t("وضع وضوح الحوارات", "Dialogue Clarity Mode"),
                        color = CinarPureWhite,
                        fontWeight = FontWeight.SemiBold
                    )
                    Switch(
                        checked = playerSettings.dialogueModeEnabled,
                        onCheckedChange = { enabled ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUpdatePlayerSettings { it.copy(dialogueModeEnabled = enabled) }
                        }
                    )
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    pendingPlayerP2pSource?.let { p2pSrc ->
        CinarP2pConsentDialog(
            source = p2pSrc,
            mediaTitle = session.item.title,
            onConfirm = { rememberForSession ->
                if (rememberForSession) {
                    localP2pApproved = true
                    onApproveP2pSession(true)
                } else {
                    approvedOnceSourceUrl = p2pSrc.url
                }
                pendingPlayerP2pSource = null
                sourceLoadNonce++
            },
            onDismiss = {
                pendingPlayerP2pSource = null
                errorMessage = tr(
                    "يلزم تأكيد تفعيل P2P لتشغيل مصدر التورنت هذا، أو اختر مصدراً آخر.",
                    "P2P consent is required to stream this torrent, or switch to another source."
                )
            }
        )
    }

    if (showTorrentManagerSheet) {
        CinarTorrentManagerSheet(
            onDismiss = { showTorrentManagerSheet = false },
            onPlayCachedTorrent = { cachedSource ->
                val idx = session.sources.indexOfFirst { it.url == cachedSource.url }
                if (idx >= 0) {
                    activeSourceIndex = idx
                    sourceLoadNonce++
                }
            }
        )
    }
}

@Stable
private class PlayerTickerState(initialPositionMs: Long) {
    var positionMs by mutableLongStateOf(initialPositionMs)
    var bufferedMs by mutableLongStateOf(0L)
}

@Composable
private fun BoxScope.PlayerSubtitlesOverlay(
    ticker: PlayerTickerState,
    primarySubtitle: SubtitleTrack?,
    secondarySubtitle: SubtitleTrack?,
    subtitleSettings: SubtitleStyleSettings,
    subtitleEngine: SubtitleEngine,
    effectiveSubOffsetMs: Long,
    subSizeStep: Float,
    controlsVisible: Boolean
) {
    val posMs = ticker.positionMs
    val activePrimaryCue = remember(posMs, primarySubtitle, effectiveSubOffsetMs) {
        subtitleEngine.findActiveCue(primarySubtitle, posMs, effectiveSubOffsetMs)
    }
    val activeSecondaryCue = remember(posMs, secondarySubtitle, effectiveSubOffsetMs, subtitleSettings.dualSubEnabled) {
        if (subtitleSettings.dualSubEnabled) {
            subtitleEngine.findActiveCue(secondarySubtitle, posMs, effectiveSubOffsetMs)
        } else null
    }
    if (activePrimaryCue == null && activeSecondaryCue == null) return

    val subFontFamily = remember(subtitleSettings.fontPreset) {
        resolveSubtitleFontFamily(subtitleSettings.fontPreset)
    }
    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(
                horizontal = if (subtitleSettings.safeAreaEnabled) 24.dp else 8.dp,
                vertical = (subtitleSettings.bottomMarginDp + if (controlsVisible) 108f else 14f).dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        activeSecondaryCue?.let { cue ->
            val cleanedSecondary = subtitleEngine.formatCueText(
                cue.text,
                subtitleSettings.fixArabicPunctuation,
                subtitleSettings.stripSoundDescriptions
            )
            if (cleanedSecondary.isNotBlank()) {
                Surface(
                    color = Color(0xFF060706).copy(alpha = (subtitleSettings.backgroundColorAlpha * 0.85f).coerceIn(0f, 0.92f)),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.7.dp, CinarWarmStone.copy(alpha = 0.26f))
                ) {
                    Text(
                        text = cleanedSecondary,
                        color = CinarChampagneGold,
                        style = androidx.compose.ui.text.TextStyle(
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = Color.Black.copy(alpha = 0.92f),
                                offset = Offset(0f, 1.5f),
                                blurRadius = 4f
                            )
                        ),
                        fontFamily = subFontFamily,
                        fontSize = (subSizeStep * 0.85f).sp,
                        lineHeight = (subSizeStep * 0.85f * subtitleSettings.lineSpacingMultiplier).sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }
        activePrimaryCue?.let { cue ->
            val cleanedPrimary = subtitleEngine.formatCueText(
                cue.text,
                subtitleSettings.fixArabicPunctuation,
                subtitleSettings.stripSoundDescriptions
            )
            if (cleanedPrimary.isNotBlank()) {
                val subBgAlpha = subtitleSettings.backgroundColorAlpha.coerceIn(0f, 0.96f)
                Surface(
                    color = Color(0xFF060706).copy(alpha = subBgAlpha),
                    shape = RoundedCornerShape(14.dp),
                    border = if (subBgAlpha > 0.08f) {
                        BorderStroke(0.75.dp, CinarOliveSoft.copy(alpha = 0.30f))
                    } else null
                ) {
                    Text(
                        text = cleanedPrimary,
                        color = Color(subtitleSettings.textColorHex),
                        style = androidx.compose.ui.text.TextStyle(
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = Color.Black.copy(alpha = 0.95f),
                                offset = Offset(0f, 1.8f),
                                blurRadius = 5f
                            )
                        ),
                        fontFamily = subFontFamily,
                        fontSize = subSizeStep.sp,
                        lineHeight = (subSizeStep * subtitleSettings.lineSpacingMultiplier).sp,
                        fontWeight = if (subtitleSettings.boldWeight) FontWeight.ExtraBold else FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BoxScope.PlayerSmartSkipsAndNextOverlay(
    ticker: PlayerTickerState,
    durationMs: Long,
    controlsVisible: Boolean,
    isBuffering: Boolean,
    isInPip: Boolean,
    isLocked: Boolean,
    errorMessage: String?,
    playerSettings: PlayerSettings,
    session: PlayerLaunchSession,
    nextEpisode: Episode?,
    smartNextDismissed: Boolean,
    hasTorrentTelemetry: Boolean,
    reducedMotion: Boolean,
    onDismissSmartNext: () -> Unit,
    onPlayEpisode: (Episode) -> Unit,
    onSeekTo: (Long) -> Unit,
    onToast: (String, String) -> Unit
) {
    val isArabic = LocalIsArabic.current
    val posMs = ticker.positionMs
    val isNearEnd = durationMs > 20_000L && (durationMs - posMs) <= 15_000L && !isBuffering
    val showSmartNextBanner = nextEpisode != null && playerSettings.autoNextEpisode && isNearEnd && !smartNextDismissed
    val isEpisodic = session.episode != null ||
        session.item.type == MediaType.SERIES ||
        session.item.type == MediaType.ANIME
    val skipMarkerState = computeSkipMarkerState(
        positionMs = posMs,
        durationMs = durationMs,
        isEpisodic = isEpisodic,
        hasNextEpisode = nextEpisode != null,
        introEnabled = playerSettings.smartIntroSkip,
        outroEnabled = playerSettings.skipOutroEnabled
    )
    val showIntroSkip = skipMarkerState == SkipMarkerState.INTRO && !isInPip && !isLocked
    val showOutroSkip = skipMarkerState == SkipMarkerState.OUTRO && !isInPip && !isLocked

    var autoNextCountdown by remember(session.episode?.id) { mutableIntStateOf(10) }
    LaunchedEffect(showSmartNextBanner, nextEpisode?.id) {
        val nextEp = nextEpisode
        if (showSmartNextBanner && nextEp != null) {
            autoNextCountdown = 10
            while (autoNextCountdown > 0 && showSmartNextBanner) {
                delay(1000L)
                if (!isBuffering) autoNextCountdown--
            }
            if (autoNextCountdown == 0 && !smartNextDismissed && !isBuffering) {
                onPlayEpisode(nextEp)
            }
        }
    }

    AnimatedVisibility(
        visible = showIntroSkip && errorMessage == null,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = Modifier
            .align(Alignment.BottomStart)
            .navigationBarsPadding()
            .padding(start = 16.dp, bottom = if (controlsVisible) 150.dp else 30.dp)
    ) {
        Surface(
            onClick = {
                val target = 95_000L.coerceAtMost(durationMs.coerceAtLeast(95_000L))
                onSeekTo(target)
                onToast("🎞️", if (isArabic) "تم تخطي المقدمة" else "Skipped Intro")
            },
            shape = RoundedCornerShape(50),
            color = CinarPureWhite,
            border = BorderStroke(1.dp, CinarPureWhite),
            shadowElevation = 12.dp,
            modifier = Modifier.height(48.dp).testTag("player_skip_intro_pill")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
                Text(CinarStrings.t("تخطي المقدمة", "Skip Intro"), color = Color.Black, fontWeight = FontWeight.Black, fontSize = 13.sp)
            }
        }
    }

    AnimatedVisibility(
        visible = showOutroSkip && !showSmartNextBanner && errorMessage == null,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .navigationBarsPadding()
            .padding(end = 16.dp, bottom = if (controlsVisible) 150.dp else 30.dp)
    ) {
        Surface(
            onClick = {
                val nextEp = nextEpisode
                if (nextEp != null) {
                    onPlayEpisode(nextEp)
                } else {
                    onSeekTo((durationMs - 1_000L).coerceAtLeast(0L))
                    onToast("🎞️", if (isArabic) "تم تخطي شارة النهاية" else "Skipped Outro")
                }
            },
            shape = RoundedCornerShape(50),
            color = Color(0xFF141614),
            border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.65f)),
            shadowElevation = 12.dp,
            modifier = Modifier.height(48.dp).testTag("player_skip_outro_pill")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = CinarPureWhite, modifier = Modifier.size(20.dp))
                Text(
                    text = if (nextEpisode != null) CinarStrings.t("تخطي للحلقة التالية", "Skip Outro • Next")
                    else CinarStrings.t("تخطي النهاية", "Skip Outro"),
                    color = CinarPureWhite,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
            }
        }
    }

    AnimatedVisibility(
        visible = showSmartNextBanner && !isInPip,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .navigationBarsPadding()
            .padding(end = 16.dp, bottom = if (controlsVisible) 150.dp else 28.dp)
    ) {
        nextEpisode?.let { nextEp ->
            CinarLuxuryGlassCard(
                shape = RoundedCornerShape(22.dp),
                containerColor = Color(0xFF0B0C0B).copy(alpha = 0.96f),
                modifier = Modifier.fillMaxWidth(0.88f)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val nextThumb = nextEp.thumbnailUrl ?: session.item.posterUrl
                        val isNextPortrait = nextThumb == session.item.posterUrl &&
                            (session.item.backdropUrl.isNullOrBlank() || session.item.backdropUrl == session.item.posterUrl)
                        AsyncImage(
                            model = nextThumb,
                            contentDescription = nextEp.title,
                            contentScale = if (isNextPortrait) ContentScale.Fit else ContentScale.Crop,
                            alignment = if (isNextPortrait) Alignment.Center else Alignment.TopCenter,
                            modifier = Modifier
                                .size(width = 62.dp, height = 46.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF101310))
                                .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                CinarStrings.t("الحلقة التالية خلال ${autoNextCountdown}ث", "Next Episode in ${autoNextCountdown}s"),
                                color = CinarChampagneGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                "S${nextEp.season}E${nextEp.number} • ${nextEp.title}",
                                color = CinarPureWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = onDismissSmartNext,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.26f)),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(CinarStrings.t("إلغاء", "Cancel"), color = CinarPureWhite, fontSize = 11.sp)
                        }
                        CinarGradientButton(
                            text = CinarStrings.t("تشغيل", "Play"),
                            onClick = { onPlayEpisode(nextEp) },
                            icon = Icons.Rounded.SkipNext,
                            tag = "player_smart_next_button"
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (autoNextCountdown / 10f).coerceIn(0f, 1f) },
                        color = CinarOliveSoft,
                        trackColor = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(50))
                    )
                }
            }
        }
    }

    AnimatedVisibility(
        visible = nextEpisode != null && !showSmartNextBanner && !isInPip && controlsVisible && !isLocked && errorMessage == null && durationMs > 0L,
        enter = fadeIn(tween(if (reducedMotion) 80 else 180)) + slideInVertically { -it / 3 },
        exit = fadeOut(tween(if (reducedMotion) 80 else 160)),
        modifier = Modifier
            .align(Alignment.TopEnd)
            .statusBarsPadding()
            .padding(top = if (hasTorrentTelemetry) 132.dp else 72.dp, end = 16.dp)
    ) {
        nextEpisode?.let { nextEp ->
            val curEp = session.episode
            val progressFrac = (posMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
            val pct = (progressFrac * 100f).toInt().coerceIn(0, 100)
            val labelText = if (curEp != null) {
                "S${curEp.season}E${curEp.number} → E${nextEp.number} • $pct%"
            } else {
                "${CinarStrings.t("التالية", "Next")} E${nextEp.number} • $pct%"
            }
            Surface(
                onClick = { onPlayEpisode(nextEp) },
                shape = RoundedCornerShape(50),
                color = Color(0xE60B0D0B),
                border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.42f)),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("player_mini_next_episode_bar")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.SkipNext,
                            contentDescription = CinarStrings.t("تشغيل الحلقة التالية", "Play next episode"),
                            tint = CinarChampagneGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = labelText,
                            color = CinarPureWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(126.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFrac)
                                .height(3.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Brush.horizontalGradient(listOf(CinarOliveSoft, CinarChampagneGold)))
                        )
                    }
                }
            }
        }
    }
}

@androidx.media3.common.util.UnstableApi
@Composable
private fun BoxScope.PlayerStatsHudOverlay(
    visible: Boolean,
    ticker: PlayerTickerState,
    durationMs: Long,
    exoPlayer: ExoPlayer,
    activeSource: StreamSource,
    liveResolutionTag: String,
    videoWidth: Int,
    videoHeight: Int,
    playbackSpeed: Float,
    selectedAudioPreset: CinarAudioPreset,
    bassBoostStrength: Int,
    subtitleSettings: SubtitleStyleSettings,
    playerSettings: PlayerSettings
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { -it / 4 },
        exit = fadeOut() + slideOutVertically { -it / 4 },
        modifier = Modifier
            .align(Alignment.TopStart)
            .statusBarsPadding()
            .padding(start = 16.dp, top = 74.dp)
    ) {
        val posMs = ticker.positionMs
        val bufMs = ticker.bufferedMs
        val bufferAheadSec = ((bufMs - posMs).coerceAtLeast(0L) / 1000L)
        val bufferPercent = if (durationMs > 0L) {
            ((bufMs.toFloat() / durationMs) * 100f).toInt().coerceIn(0, 100)
        } else 0
        val bufferHealthColor = when {
            bufferAheadSec >= 10L -> CinarSuccess
            bufferAheadSec >= 4L -> CinarChampagneGold
            else -> CinarDanger
        }
        val bufferRatio = (bufferAheadSec / 20f).coerceIn(0f, 1f)
        val dropped = exoPlayer.videoDecoderCounters?.droppedBufferCount ?: 0
        val sourceTier = when {
            activeSource.isDebridCached -> "Debrid"
            activeSource.isTorrent -> "P2P"
            else -> "Direct"
        }
        CinarLuxuryGlassCard(
            shape = RoundedCornerShape(18.dp),
            containerColor = Color(0xFF0B0C0B).copy(alpha = 0.94f),
            modifier = Modifier.width(284.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CinarGlowEmoji(emoji = "📊", sizeSp = 13, glowSizeDp = 20.dp, tint = CinarPureWhite)
                        Text("EXOPLAYER • $sourceTier", color = CinarPureWhite, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                    CinarMetaPill(liveResolutionTag, accent = CinarChampagneGold)
                }
                val netContext = LocalContext.current
                val netQuality = remember(netContext, ticker.positionMs / 5000L) {
                    inspectPlayerNetworkQuality(netContext)
                }
                Text("${activeSource.addonName} • ${activeSource.format} • ${activeSource.latencyMs}ms", color = CinarPureWhite, fontSize = 11.sp)
                Text("Network: ${netQuality.label}${if (netQuality.isMetered) " (Metered)" else ""}", color = CinarOliveSoft, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Text("Video: ${videoWidth}x${videoHeight} • Dropped: $dropped", color = Color.White.copy(alpha = 0.80f), fontSize = 11.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Buffer: ${bufferAheadSec}s ($bufferPercent%)", color = bufferHealthColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Stability: ${activeSource.stabilityScore}%", color = CinarSuccess, fontSize = 11.sp)
                }
                LinearProgressIndicator(
                    progress = { bufferRatio },
                    color = bufferHealthColor,
                    trackColor = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(50))
                )
                Text(
                    "Speed: ${playbackSpeed}x • Preset: ${selectedAudioPreset.name} • Bass: ${bassBoostStrength / 10}%",
                    color = CinarWarmStone,
                    fontSize = 10.sp
                )
                Text(
                    "Sub: ${subtitleSettings.offsetMs}ms • AudioSync: ${playerSettings.audioDelayMs}ms",
                    color = CinarWarmStone,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun PlayerBottomChapterAndLoopBar(
    ticker: PlayerTickerState,
    chapters: List<com.example.core.SceneChapter>,
    loopPointA: Long?,
    loopPointB: Long?,
    watchTimerMinutes: Int,
    onOpenChapters: () -> Unit,
    onSeekToChapter: (Long) -> Unit = {}
) {
    val activeChapter = chapters.lastOrNull { ticker.positionMs >= it.timestampMs }
    if (chapters.isEmpty() && loopPointA == null && watchTimerMinutes <= 0) return

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (chapters.size > 1) {
            items(chapters.take(10), key = { "chap_jump_${it.timestampMs}_${it.title}" }) { chap ->
                val isCurrent = activeChapter?.timestampMs == chap.timestampMs
                Surface(
                    onClick = { onSeekToChapter(chap.timestampMs) },
                    shape = RoundedCornerShape(50),
                    color = if (isCurrent) CinarOliveDeep.copy(alpha = 0.85f) else Color(0xBB0B0D0B),
                    border = BorderStroke(
                        0.9.dp,
                        if (isCurrent) CinarChampagneGold.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.22f)
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = formatTimeMs(chap.timestampMs),
                            color = if (isCurrent) CinarChampagneGold else CinarOliveSoft,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = chap.title,
                            color = CinarPureWhite,
                            fontSize = 11.sp,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        } else {
            activeChapter?.let { chap ->
                item(key = "active_chap") {
                    Surface(
                        onClick = onOpenChapters,
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.12f),
                        border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.35f)),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CinarGlowIcon(Icons.Rounded.MovieFilter, contentDescription = null, tint = CinarPureWhite, iconSize = 16.dp)
                            Text(chap.title, color = CinarPureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        if (loopPointA != null || loopPointB != null) {
            item(key = "ab_loop") {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CinarOliveDeep.copy(alpha = 0.65f),
                    border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = "A-B: ${loopPointA?.let(::formatTimeMs) ?: "--"} → ${loopPointB?.let(::formatTimeMs) ?: "--"}",
                        color = CinarPureWhite,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
        if (watchTimerMinutes > 0) {
            item(key = "sleep_timer") {
                CinarMetaPill(
                    text = CinarStrings.t("إيقاف بعد ${watchTimerMinutes}د", "Sleep ${watchTimerMinutes}m"),
                    accent = CinarChampagneGold,
                    leadingEmoji = "🌙"
                )
            }
        }
    }
}

@Composable
private fun PlayerSeekBarSection(
    ticker: PlayerTickerState,
    durationMs: Long,
    isScrubbing: Boolean,
    scrubTargetMs: Long,
    showRemainingTime: Boolean,
    onToggleRemainingTime: () -> Unit,
    chapters: List<com.example.core.SceneChapter>,
    onScrubChange: (Float) -> Unit,
    onScrubFinished: () -> Unit
) {
    val posMs = ticker.positionMs
    val bufMs = ticker.bufferedMs

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        AnimatedVisibility(
            visible = isScrubbing && durationMs > 0L,
            enter = fadeIn(tween(110)) + scaleIn(initialScale = 0.92f),
            exit = fadeOut(tween(150))
        ) {
            val scrubChapter = remember(scrubTargetMs, chapters) {
                chapters.lastOrNull { scrubTargetMs >= it.timestampMs }
            }
            val deltaSec = ((scrubTargetMs - posMs) / 1000L)
            val deltaStr = when {
                deltaSec > 0 -> "+${deltaSec}s"
                deltaSec < 0 -> "${deltaSec}s"
                else -> "0s"
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xEE0B0E0A),
                border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.65f)),
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${formatTimeMs(scrubTargetMs)}  ($deltaStr)",
                        color = CinarPureWhite,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        softWrap = false
                    )
                    scrubChapter?.let { ch ->
                        Text(
                            text = "• ${ch.title}",
                            color = CinarChampagneGold,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        val displayedPositionMs = if (isScrubbing) scrubTargetMs else posMs
        val endLabel = formatPlayerEndTimeLabel(durationMs, displayedPositionMs, showRemainingTime)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                // Non-truncating whisper-clean timestamps above the ultra-thin timeline
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatTimeMs(displayedPositionMs),
                        color = CinarPureWhite,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.defaultMinSize(minWidth = 52.dp)
                    )
                    Box(
                        contentAlignment = Alignment.CenterEnd,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 56.dp, minHeight = 28.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onToggleRemainingTime)
                            .padding(horizontal = 6.dp)
                            .testTag("player_remaining_time_toggle")
                    ) {
                        Text(
                            text = endLabel,
                            color = CinarWarmStone,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                val bufferedFraction = playerProgressFraction(bufMs, durationMs)
                val playedFraction = playerProgressFraction(displayedPositionMs, durationMs)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.22f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(bufferedFraction)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(CinarWarmStone.copy(alpha = 0.48f))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(playedFraction)
                                .height(4.dp)
                                .drawBehind {
                                    drawRect(
                                        brush = Brush.verticalGradient(
                                            listOf(
                                                CinarOliveSoft.copy(alpha = 0.36f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                                }
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(CinarOliveSoft, CinarPureWhite)
                                    )
                                )
                        )
                    }
                    if (durationMs > 0L && chapters.isNotEmpty()) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                        ) {
                            chapters.forEach { chap ->
                                val frac = (chap.timestampMs.toFloat() / durationMs.toFloat()).coerceIn(0.02f, 0.98f)
                                val x = size.width * frac
                                drawLine(
                                    color = CinarPureWhite.copy(alpha = 0.85f),
                                    start = Offset(x, 0f),
                                    end = Offset(x, size.height),
                                    strokeWidth = 1.6.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                    Slider(
                        value = playedFraction,
                        onValueChange = onScrubChange,
                        onValueChangeFinished = onScrubFinished,
                        colors = SliderDefaults.colors(
                            thumbColor = CinarPureWhite,
                            activeTrackColor = Color.Transparent,
                            inactiveTrackColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayerDockCircleButton(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean = false,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = CircleShape,
        color = if (active) Color(0xFF1A2218) else Color(0xDD0B0D0B),
        border = BorderStroke(
            0.95.dp,
            if (active) CinarOliveSoft.copy(alpha = 0.78f) else CinarOliveSoft.copy(alpha = 0.22f)
        ),
        modifier = Modifier
            .size(48.dp)
            .cinarPressScale(interaction, 0.92f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            CinarGlowIcon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = CinarPureWhite,
                iconSize = 20.dp,
                glowColor = if (active) CinarOliveSoft else CinarOliveSoft.copy(alpha = 0.35f)
            )
        }
    }
}

@Composable
private fun PlayerDockPill(
    icon: ImageVector,
    label: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        targetValue = if (active) Color(0xFF1A2218) else Color(0xDD0B0D0B),
        animationSpec = tween(180),
        label = "dock_pill_bg"
    )
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(
            0.95.dp,
            if (active) CinarOliveSoft.copy(alpha = 0.78f) else CinarOliveSoft.copy(alpha = 0.24f)
        ),
        modifier = Modifier
            .height(48.dp)
            .cinarPressScale(interaction, 0.94f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            CinarGlowIcon(
                imageVector = icon,
                contentDescription = label,
                tint = CinarPureWhite,
                iconSize = 18.dp,
                glowColor = if (active) CinarOliveSoft else accent.copy(alpha = 0.45f)
            )
            Text(
                text = label,
                color = CinarPureWhite,
                fontSize = 11.5.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

internal data class PlayerNetworkQuality(
    val label: String,
    val downstreamKbps: Int,
    val isMetered: Boolean
)

internal fun inspectPlayerNetworkQuality(context: Context): PlayerNetworkQuality {
    return runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return PlayerNetworkQuality("Online", 10_000, false)
        val network = cm.activeNetwork ?: return PlayerNetworkQuality("Offline", 0, false)
        val caps = cm.getNetworkCapabilities(network) ?: return PlayerNetworkQuality("Offline", 0, false)
        val downKbps = caps.linkDownstreamBandwidthKbps.coerceAtLeast(0)
        val downMbps = downKbps / 1000
        val transport = when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "LAN"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
            else -> "Net"
        }
        val metered = cm.isActiveNetworkMetered
        val label = if (downMbps > 0) "$transport · ${downMbps}Mbps" else transport
        PlayerNetworkQuality(label = label, downstreamKbps = downKbps, isMetered = metered)
    }.getOrElse {
        PlayerNetworkQuality("Online", 10_000, false)
    }
}

