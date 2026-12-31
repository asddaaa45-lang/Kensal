package com.example.ui.screens

import android.app.Activity
import android.app.PictureInPictureParams
import android.content.Context
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.media.audiofx.LoudnessEnhancer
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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.ListAlt
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem as Media3Item
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.R
import com.example.core.CinarStrings
import com.example.core.Episode
import com.example.core.LocalIsArabic
import com.example.core.MediaType
import com.example.core.PlayerSettings
import com.example.core.StreamSource
import com.example.core.SubtitleStyleSettings
import com.example.core.SubtitleTrack
import com.example.core.formatTimeMs
import com.example.data.repository.SubtitleEngine
import com.example.ui.PlayerLaunchSession
import com.example.ui.components.CinarGlowIcon
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.GlassCircleIconButton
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
import kotlinx.coroutines.delay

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
    onUpdatePlayerSettings: ((PlayerSettings) -> PlayerSettings) -> Unit = {}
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
    val seekStepSec = playerSettings.seekStepSeconds.coerceIn(5, 60)
    val seekStepMs = seekStepSec * 1000L

    val nextEpisode = remember(session.episodes, session.episode) {
        val current = session.episode ?: return@remember null
        val sorted = session.episodes.sortedWith(compareBy({ it.season }, { it.number }))
        val idx = sorted.indexOfFirst { it.season == current.season && it.number == current.number }
        if (idx >= 0 && idx < sorted.lastIndex) sorted[idx + 1] else null
    }
    var smartNextDismissed by remember(session.episode) { mutableStateOf(false) }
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
    var doubleTapSide by remember { mutableIntStateOf(0) } // -1 rewind, 1 forward
    var autoNextCountdown by remember(session.episode) { mutableIntStateOf(10) }

    var activeSourceIndex by remember { mutableIntStateOf(session.initialSourceIndex) }
    val activeSource = session.sources.getOrElse(activeSourceIndex) { session.sources.first() }

    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var currentPositionMs by remember { mutableLongStateOf(session.resumePositionMs) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var bufferedPositionMs by remember { mutableLongStateOf(0L) }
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
    var showEpisodesSheet by remember { mutableStateOf(false) }
    var showChaptersSheet by remember { mutableStateOf(false) }
    var resizeMode by remember { mutableIntStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) }
    var playbackSpeed by remember(session.item.id) {
        mutableFloatStateOf(
            if (session.item.type == MediaType.ANIME) playerSettings.profileAnimeSpeed.coerceIn(0.5f, 2.0f)
            else playerSettings.defaultSpeed.coerceIn(0.5f, 2.0f)
        )
    }
    var audioBoostOn by remember { mutableStateOf(playerSettings.audioBoostEnabled) }
    var subSizeStep by remember { mutableFloatStateOf(subtitleSettings.fontSizeSp) }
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

    // Watch Timer (minutes remaining)
    var watchTimerMinutes by remember { mutableIntStateOf(0) }

    // Chapters resolution
    val activeChapter = remember(currentPositionMs, session.item.chapters) {
        session.item.chapters.lastOrNull { currentPositionMs >= it.timestampMs }
    }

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

    DisposableEffect(Unit) {
        onDispose {
            onSaveProgress(
                exoPlayer.currentPosition.coerceAtLeast(0L),
                exoPlayer.duration.coerceAtLeast(0L),
                activeSource.name,
                activeSource.url,
                playbackSpeed
            )
            loudnessEnhancer?.release()
            exoPlayer.release()
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // Load active stream source into ExoPlayer with Stremio proxyHeaders & browser User-Agent
    LaunchedEffect(activeSource.url, activeSource.proxyHeaders) {
        errorMessage = null
        isBuffering = true
        val rawHeaders = LinkedHashMap<String, String>(activeSource.proxyHeaders)
        val userAgent = rawHeaders.entries
            .firstOrNull { it.key.equals("User-Agent", ignoreCase = true) }
            ?.value
            ?.takeIf { it.isNotBlank() }
            ?: "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
        val headers = rawHeaders.filterKeys { !it.equals("User-Agent", ignoreCase = true) }
        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent(userAgent)
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(15_000)
            .setDefaultRequestProperties(headers)
        val mediaItem = Media3Item.fromUri(activeSource.url)
        val mediaSource = DefaultMediaSourceFactory(httpFactory).createMediaSource(mediaItem)
        exoPlayer.setMediaSource(mediaSource)
        exoPlayer.prepare()
        if (session.resumePositionMs > 2000L && activeSourceIndex == session.initialSourceIndex) {
            exoPlayer.seekTo(session.resumePositionMs)
        }
        exoPlayer.setPlaybackSpeed(playbackSpeed)
        exoPlayer.playWhenReady = true
    }

    // Live Audio Boost + Dialogue Mode enhancement via Android LoudnessEnhancer
    LaunchedEffect(audioBoostOn, playerSettings.dialogueModeEnabled, exoPlayer.audioSessionId) {
        runCatching {
            val sessionId = exoPlayer.audioSessionId
            if (sessionId > 0) {
                val targetGainMb = when {
                    audioBoostOn && playerSettings.dialogueModeEnabled -> 780
                    audioBoostOn -> 620
                    playerSettings.dialogueModeEnabled -> 360
                    else -> 0
                }
                if (targetGainMb > 0) {
                    val enhancer = loudnessEnhancer ?: LoudnessEnhancer(sessionId).also { loudnessEnhancer = it }
                    enhancer.setTargetGain(targetGainMb)
                    enhancer.enabled = true
                } else {
                    loudnessEnhancer?.enabled = false
                }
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
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                videoWidth = videoSize.width
                videoHeight = videoSize.height
            }

            override fun onPlayerError(error: PlaybackException) {
                if (playerSettings.autoSourceSwitch && activeSourceIndex < session.sources.lastIndex) {
                    activeSourceIndex++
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

    // Periodic progress, A-B loop & Watch Timer tick (200ms for smooth subtitle sync)
    LaunchedEffect(exoPlayer) {
        var tick = 0
        while (true) {
            currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            bufferedPositionMs = exoPlayer.bufferedPosition.coerceAtLeast(0L)
            val a = loopPointA
            val b = loopPointB
            if (a != null && b != null && b > a && currentPositionMs >= b) {
                exoPlayer.seekTo(a)
            }
            tick++
            if (tick % 25 == 0 && durationMs > 0L) {
                onSaveProgress(currentPositionMs, durationMs, activeSource.name, activeSource.url, playbackSpeed)
            }
            if (watchTimerMinutes > 0 && tick % 300 == 0) {
                watchTimerMinutes--
                if (watchTimerMinutes == 0) {
                    exoPlayer.pause()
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
    LaunchedEffect(doubleTapSide) {
        if (doubleTapSide != 0) {
            delay(650L)
            doubleTapSide = 0
        }
    }

    val isNearEnd = durationMs > 20_000L && (durationMs - currentPositionMs) <= 15_000L && !isBuffering
    val showSmartNextBanner = nextEpisode != null && playerSettings.autoNextEpisode && isNearEnd && !smartNextDismissed
    val isInPip = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && (activity?.isInPictureInPictureMode == true)
    val showIntroSkip = playerSettings.smartIntroSkip &&
        session.episode != null &&
        currentPositionMs in 12_000L..92_000L &&
        !isInPip &&
        !isLocked
    val showOutroSkip = playerSettings.skipOutroEnabled &&
        durationMs > 90_000L &&
        currentPositionMs in (durationMs - 26_000L)..(durationMs - 3_500L) &&
        !isInPip &&
        !isLocked

    LaunchedEffect(showSmartNextBanner, nextEpisode?.id) {
        val nextEp = nextEpisode
        if (showSmartNextBanner && nextEp != null) {
            autoNextCountdown = 10
            while (autoNextCountdown > 0 && showSmartNextBanner) {
                delay(1000L)
                autoNextCountdown--
            }
            if (autoNextCountdown == 0 && !smartNextDismissed) {
                onPlayEpisode(nextEp)
            }
        }
    }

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

    // Independent Subtitle Engine Cue Resolution (compensated by audioDelayMs)
    val effectiveSubOffsetMs = subtitleSettings.offsetMs - playerSettings.audioDelayMs
    val activePrimaryCue = remember(currentPositionMs, primarySubtitle, effectiveSubOffsetMs) {
        subtitleEngine.findActiveCue(primarySubtitle, currentPositionMs, effectiveSubOffsetMs)
    }
    val activeSecondaryCue = remember(currentPositionMs, secondarySubtitle, effectiveSubOffsetMs, subtitleSettings.dualSubEnabled) {
        if (subtitleSettings.dualSubEnabled) {
            subtitleEngine.findActiveCue(secondarySubtitle, currentPositionMs, effectiveSubOffsetMs)
        } else null
    }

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
                                tapOffset.x < w * 0.34f -> {
                                    exoPlayer.seekTo((exoPlayer.currentPosition - seekStepMs).coerceAtLeast(0L))
                                    doubleTapSide = -1
                                    quickActionToast = "-${seekStepSec}${tr("ث", "s")}"
                                }
                                tapOffset.x > w * 0.66f -> {
                                    val target = (exoPlayer.currentPosition + seekStepMs).coerceAtMost(durationMs.coerceAtLeast(seekStepMs))
                                    exoPlayer.seekTo(target)
                                    doubleTapSide = 1
                                    quickActionToast = "+${seekStepSec}${tr("ث", "s")}"
                                }
                                else -> {
                                    if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                                    quickActionToast = if (exoPlayer.isPlaying) tr("تشغيل", "Playing") else tr("إيقاف مؤقت", "Paused")
                                }
                            }
                        }
                    }
                )
            }
            .pointerInput(isLocked) {
                if (!isLocked) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        if (durationMs > 0L) {
                            val deltaMs = (dragAmount * 130f).toLong()
                            val target = (exoPlayer.currentPosition + deltaMs).coerceIn(0L, durationMs)
                            exoPlayer.seekTo(target)
                            quickActionToast = "${formatTimeMs(target)} / ${formatTimeMs(durationMs)}"
                        }
                    }
                }
            }
            .pointerInput(isLocked) {
                if (!isLocked) {
                    var startX = 0f
                    detectVerticalDragGestures(
                        onDragStart = { offset -> startX = offset.x },
                        onVerticalDrag = { _, dragAmount ->
                            val delta = -dragAmount / size.height.coerceAtLeast(1)
                            if (startX < size.width / 2f) {
                                brightnessLevel = (brightnessLevel + delta * 1.3f).coerceIn(0.05f, 1.0f)
                                activity?.window?.let { win ->
                                    val lp = win.attributes
                                    lp.screenBrightness = brightnessLevel
                                    win.attributes = lp
                                }
                                gestureHudIsBrightness = true
                                gestureHudValue = brightnessLevel
                                gestureHudLabel = "${(brightnessLevel * 100).toInt()}%"
                            } else {
                                volumeLevel = (volumeLevel + delta * 1.3f).coerceIn(0f, 1.0f)
                                val targetVol = (volumeLevel * maxVolume).toInt().coerceIn(0, maxVolume)
                                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
                                gestureHudIsBrightness = false
                                gestureHudValue = volumeLevel
                                gestureHudLabel = "${(volumeLevel * 100).toInt()}%"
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

        // Independent CINAR Subtitle Overlay
        if (activePrimaryCue != null || activeSecondaryCue != null) {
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
                            color = Color.Black.copy(alpha = (subtitleSettings.backgroundColorAlpha * 0.8f).coerceIn(0f, 0.9f)),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = cleanedSecondary,
                                color = CinarChampagneGold,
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
                        Surface(
                            color = Color.Black.copy(alpha = subtitleSettings.backgroundColorAlpha),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = cleanedPrimary,
                                color = Color(subtitleSettings.textColorHex),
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

        // Netflix-style Double-Tap Seek Ripple Overlay (Left / Right)
        AnimatedVisibility(
            visible = doubleTapSide != 0 && !isLocked,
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
                        text = if (doubleTapSide < 0) "-${seekStepSec}${tr("ث", "s")}" else "+${seekStepSec}${tr("ث", "s")}",
                        color = CinarPureWhite,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Monochrome Buffering Halo with Faded Olive & Warm Stone Ring
        AnimatedVisibility(
            visible = isBuffering && errorMessage == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF0B0C0B).copy(alpha = 0.88f),
                border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.24f)),
                shadowElevation = 12.dp,
                modifier = Modifier.cinarAnimatedLuxuryBorder(
                    cornerRadius = 50.dp,
                    borderWidth = 1.4.dp
                )
            ) {
                Box(modifier = Modifier.padding(18.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        color = CinarPureWhite,
                        trackColor = Color.White.copy(alpha = 0.16f),
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(36.dp)
                    )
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

        // Animated Vertical Gesture HUD (Brightness / Volume)
        AnimatedVisibility(
            visible = gestureHudLabel != null,
            enter = fadeIn(tween(140)) + scaleIn(initialScale = 0.92f),
            exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.92f),
            modifier = Modifier.align(Alignment.Center)
        ) {
            gestureHudLabel?.let { label ->
                CinarLuxuryGlassCard(
                    shape = RoundedCornerShape(22.dp),
                    containerColor = Color(0xFF0B0C0B).copy(alpha = 0.92f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CinarGlowIcon(
                            imageVector = if (gestureHudIsBrightness) Icons.Rounded.BrightnessMedium else Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = CinarPureWhite,
                            iconSize = 26.dp
                        )
                        Text(
                            text = if (gestureHudIsBrightness) {
                                CinarStrings.t("السطوع $label", "Brightness $label")
                            } else {
                                CinarStrings.t("الصوت $label", "Volume $label")
                            },
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .width(136.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.16f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(gestureHudValue.coerceIn(0f, 1f))
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Brush.horizontalGradient(listOf(CinarOliveSoft, CinarPureWhite)))
                            )
                        }
                    }
                }
            }
        }

        // Animated Quick Feedback Pill (Double-Tap Seek, Zoom Mode, Failover)
        AnimatedVisibility(
            visible = quickActionToast != null && gestureHudLabel == null,
            enter = fadeIn(tween(140)) + slideInVertically { -it / 2 },
            exit = fadeOut(tween(200)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 74.dp)
        ) {
            quickActionToast?.let { toastText ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF0B0C0B).copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                    shadowElevation = 10.dp
                ) {
                    Text(
                        text = toastText,
                        color = CinarPureWhite,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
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

        // Netflix-style Smart Intro Skip Floating Pill (High-Contrast White Pill)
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
                    exoPlayer.seekTo(target)
                    quickActionToast = tr("تم تخطي المقدمة", "Skipped Intro")
                },
                shape = RoundedCornerShape(50),
                color = CinarPureWhite,
                border = BorderStroke(1.dp, CinarPureWhite),
                shadowElevation = 12.dp,
                modifier = Modifier.height(48.dp)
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

        // Smart Skip Outro Floating Pill (respects skipOutroEnabled)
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
                        exoPlayer.seekTo((durationMs - 1_000L).coerceAtLeast(0L))
                        quickActionToast = tr("تم تخطي شارة النهاية", "Skipped Outro")
                    }
                },
                shape = RoundedCornerShape(50),
                color = Color(0xFF141614),
                border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.65f)),
                shadowElevation = 12.dp,
                modifier = Modifier.height(48.dp)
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

        // Netflix-style Up Next Episode Live Countdown Card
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
                            AsyncImage(
                                model = nextEp.thumbnailUrl ?: session.item.posterUrl,
                                contentDescription = nextEp.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 62.dp, height = 46.dp)
                                    .clip(RoundedCornerShape(10.dp))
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
                                onClick = { smartNextDismissed = true },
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

        // Player Stats HUD (Animated Luxury Glass Card)
        AnimatedVisibility(
            visible = showStatsHud && !isInPip,
            enter = fadeIn() + slideInVertically { -it / 4 },
            exit = fadeOut() + slideOutVertically { -it / 4 },
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 16.dp, top = 74.dp)
        ) {
            val bufferAheadSec = ((bufferedPositionMs - currentPositionMs).coerceAtLeast(0L) / 1000L)
            val bufferPercent = if (durationMs > 0L) {
                ((bufferedPositionMs.toFloat() / durationMs) * 100f).toInt().coerceIn(0, 100)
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
                        Text("EXOPLAYER • $sourceTier", color = CinarPureWhite, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        CinarMetaPill(liveResolutionTag, accent = CinarChampagneGold)
                    }
                    Text("${activeSource.addonName} • ${activeSource.format} • ${activeSource.latencyMs}ms", color = CinarPureWhite, fontSize = 11.sp)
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
                        "Speed: ${playbackSpeed}x • Dialogue: ${if (playerSettings.dialogueModeEnabled) "ON" else "OFF"} • Boost: ${if (audioBoostOn) "ON" else "OFF"}",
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

        // Controls Overlay (auto-hidden in PiP)
        AnimatedVisibility(
            visible = controlsVisible && !isInPip,
            enter = fadeIn(tween(if (reducedMotion) 80 else 220)),
            exit = fadeOut(tween(if (reducedMotion) 80 else 220)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.44f))
            ) {
                // Top Frosted Control Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF050605).copy(alpha = 0.92f), Color.Transparent)
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .align(Alignment.TopCenter),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassCircleIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = CinarStrings.t("رجوع", "Back"),
                        onClick = onBack,
                        tag = "player_back_button"
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = session.item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = CinarPureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = session.episode?.let { "S${it.season}E${it.number} • ${it.title}" }
                                    ?: "${activeSource.addonName} • ${activeSource.format.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            CinarMetaPill("EXO • $liveResolutionTag", accent = CinarPureWhite)
                            if (activeSource.isDebridCached) {
                                CinarMetaPill("Debrid", accent = CinarChampagneGold)
                            }
                        }
                    }
                    if (!isLocked) {
                        val speedLabel = if (playbackSpeed == 1.0f) "1x" else "${playbackSpeed}x"
                        Surface(
                            onClick = { showSpeedSheet = true },
                            shape = RoundedCornerShape(50),
                            color = if (playbackSpeed != 1.0f) CinarPureWhite else Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, if (playbackSpeed != 1.0f) CinarPureWhite else Color.White.copy(alpha = 0.24f)),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = speedLabel,
                                    color = if (playbackSpeed != 1.0f) Color.Black else CinarPureWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                    if (session.episodes.isNotEmpty() && !isLocked) {
                        GlassCircleIconButton(
                            icon = Icons.Rounded.ListAlt,
                            contentDescription = CinarStrings.t("قائمة الحلقات", "Episodes"),
                            tint = CinarPureWhite,
                            onClick = { showEpisodesSheet = true }
                        )
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && activity != null && !isLocked) {
                        GlassCircleIconButton(
                            icon = Icons.Rounded.PictureInPictureAlt,
                            contentDescription = CinarStrings.t("صورة داخل صورة", "Picture in Picture"),
                            tint = CinarPureWhite,
                            onClick = {
                                runCatching {
                                    val ratio = if (videoWidth > 0 && videoHeight > 0) {
                                        Rational(videoWidth.coerceAtLeast(1), videoHeight.coerceAtLeast(1))
                                    } else Rational(16, 9)
                                    val params = PictureInPictureParams.Builder()
                                        .setAspectRatio(ratio)
                                        .build()
                                    activity.enterPictureInPictureMode(params)
                                }
                            },
                            tag = "player_pip_button"
                        )
                    }
                    if (!isLocked) {
                        GlassCircleIconButton(
                            icon = Icons.Rounded.Info,
                            contentDescription = CinarStrings.t("الإحصائيات", "Stats"),
                            tint = if (showStatsHud) CinarChampagneGold else CinarPureWhite,
                            onClick = { showStatsHud = !showStatsHud }
                        )
                    }
                    GlassCircleIconButton(
                        icon = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                        contentDescription = CinarStrings.t("قفل الشاشة", "Lock screen"),
                        tint = if (isLocked) CinarChampagneGold else CinarPureWhite,
                        onClick = { isLocked = !isLocked }
                    )
                }

                // Clear Unlock Pill while screen is locked
                if (isLocked) {
                    Surface(
                        onClick = { isLocked = false },
                        shape = RoundedCornerShape(50),
                        color = Color(0xEC0D100D),
                        border = BorderStroke(1.dp, Color(0xFF7B8772).copy(alpha = 0.65f)),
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
                            Icon(Icons.Rounded.LockOpen, contentDescription = null, tint = accentPrimary, modifier = Modifier.size(18.dp))
                            Text(
                                CinarStrings.t("الشاشة مقفلة • اضغط لفتح القفل", "Screen Locked • Tap to Unlock"),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // Center Transport Controls (hidden while locked)
                if (!isLocked) {
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        GlassCircleIconButton(
                            icon = Icons.Rounded.FastRewind,
                            contentDescription = CinarStrings.t("إطار للخلف", "Step frame back"),
                            tint = Color.White,
                            onClick = {
                                exoPlayer.pause()
                                exoPlayer.seekTo((exoPlayer.currentPosition - 42L).coerceAtLeast(0L))
                            }
                        )
                        GlassCircleIconButton(
                            icon = Icons.Rounded.Replay10,
                            contentDescription = CinarStrings.t("رجوع $seekStepSec ثوانٍ", "Replay ${seekStepSec}s"),
                            tint = CinarPureWhite,
                            sizeDp = 52.dp,
                            onClick = {
                                exoPlayer.seekTo((exoPlayer.currentPosition - seekStepMs).coerceAtLeast(0L))
                                doubleTapSide = -1
                                quickActionToast = "-${seekStepSec}${tr("ث", "s")}"
                            }
                        )
                        val playInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = { if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play() },
                            interactionSource = playInteraction,
                            shape = CircleShape,
                            color = CinarPureWhite,
                            border = BorderStroke(1.6.dp, Color(0xFF7B8772).copy(alpha = 0.72f)),
                            shadowElevation = 18.dp,
                            modifier = Modifier
                                .size(76.dp)
                                .cinarPressScale(playInteraction, 0.90f)
                                .clip(CircleShape)
                                .then(if (!isPlaying) Modifier.cinarShimmerSweep(alpha = 0.16f, durationMillis = 2200) else Modifier)
                                .testTag("player_play_pause")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) CinarStrings.t("إيقاف مؤقت", "Pause") else CinarStrings.t("تشغيل", "Play"),
                                    tint = Color(0xFF0A0B0A),
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        }
                        GlassCircleIconButton(
                            icon = Icons.Rounded.Forward10,
                            contentDescription = CinarStrings.t("تقديم $seekStepSec ثوانٍ", "Forward ${seekStepSec}s"),
                            tint = CinarPureWhite,
                            sizeDp = 52.dp,
                            onClick = {
                                val target = (exoPlayer.currentPosition + seekStepMs).coerceAtMost(durationMs.coerceAtLeast(seekStepMs))
                                exoPlayer.seekTo(target)
                                doubleTapSide = 1
                                quickActionToast = "+${seekStepSec}${tr("ث", "s")}"
                            }
                        )
                        GlassCircleIconButton(
                            icon = Icons.Rounded.FastForward,
                            contentDescription = CinarStrings.t("إطار للأمام", "Step frame forward"),
                            tint = Color.White,
                            onClick = {
                                exoPlayer.pause()
                                exoPlayer.seekTo((exoPlayer.currentPosition + 42L).coerceAtMost(durationMs.coerceAtLeast(1000L)))
                            }
                        )
                    }
                }

                // Bottom Frosted Cinema Control Deck (hidden while locked)
                if (!isLocked) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color(0xFF050605).copy(alpha = 0.86f),
                                        Color(0xFF050605).copy(alpha = 0.96f)
                                    )
                                )
                            )
                            .navigationBarsPadding()
                            .padding(top = 18.dp, bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Active Chapter & A-B Loop indicator row
                        if (activeChapter != null || loopPointA != null || watchTimerMinutes > 0) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                activeChapter?.let { chap ->
                                    item {
                                        Surface(
                                            onClick = { showChaptersSheet = true },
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
                                if (loopPointA != null || loopPointB != null) {
                                    item {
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
                                    item {
                                        CinarMetaPill(CinarStrings.t("إيقاف بعد ${watchTimerMinutes}د", "Sleep ${watchTimerMinutes}m"), accent = CinarChampagneGold)
                                    }
                                }
                            }
                        }

                        // Quiet-Luxury Seek Bar with Live Buffered Progress Layer
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(formatTimeMs(currentPositionMs), color = CinarPureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            val bufferedFraction = if (durationMs > 0L) (bufferedPositionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Color.White.copy(alpha = 0.16f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(bufferedFraction)
                                            .height(4.dp)
                                            .background(CinarWarmStone.copy(alpha = 0.45f))
                                    )
                                }
                                Slider(
                                    value = if (durationMs > 0L) (currentPositionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f,
                                    onValueChange = { ratio ->
                                        if (durationMs > 0L) {
                                            exoPlayer.seekTo((ratio * durationMs).toLong())
                                        }
                                    },
                                    colors = SliderDefaults.colors(
                                        thumbColor = CinarPureWhite,
                                        activeTrackColor = CinarOliveSoft,
                                        inactiveTrackColor = Color.Transparent
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Text(formatTimeMs(durationMs), color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
                        }

                        // Horizontally Scrollable Labeled Glass Control Dock (guaranteed >= 48.dp touch targets!)
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                PlayerDockPill(
                                    icon = Icons.Rounded.SwapHoriz,
                                    label = "${CinarStrings.t("المصادر", "Sources")} (${activeSource.quality})",
                                    active = true,
                                    accent = accentPrimary,
                                    onClick = { showSourcesSheet = true }
                                )
                            }
                            item {
                                val subLabel = if (subtitleSettings.offsetMs != 0L) {
                                    val sign = if (subtitleSettings.offsetMs > 0L) "+" else ""
                                    "${CinarStrings.t("الترجمة", "Subtitles")} ($sign${subtitleSettings.offsetMs}ms)"
                                } else {
                                    CinarStrings.t("الترجمة", "Subtitles")
                                }
                                PlayerDockPill(
                                    icon = Icons.Rounded.Subtitles,
                                    label = subLabel,
                                    active = primarySubtitle != null,
                                    accent = accentPrimary,
                                    onClick = { showSubSheet = true }
                                )
                            }
                            if (nextEpisode != null) {
                                item {
                                    PlayerDockPill(
                                        icon = Icons.Rounded.SkipNext,
                                        label = "${CinarStrings.t("التالية", "Next")} • E${nextEpisode.number}",
                                        active = false,
                                        accent = CinarChampagneGold,
                                        onClick = { onPlayEpisode(nextEpisode) }
                                    )
                                }
                            }
                            if (session.episodes.isNotEmpty()) {
                                item {
                                    PlayerDockPill(
                                        icon = Icons.Rounded.ListAlt,
                                        label = CinarStrings.t("الحلقات", "Episodes"),
                                        active = false,
                                        accent = accentSecondary,
                                        onClick = { showEpisodesSheet = true }
                                    )
                                }
                            }
                            if (session.item.chapters.isNotEmpty()) {
                                item {
                                    PlayerDockPill(
                                        icon = Icons.Rounded.MovieFilter,
                                        label = CinarStrings.t("الفصول", "Chapters"),
                                        active = false,
                                        accent = accentPrimary,
                                        onClick = { showChaptersSheet = true }
                                    )
                                }
                            }
                            item {
                                PlayerDockPill(
                                    icon = Icons.Rounded.Speed,
                                    label = "${playbackSpeed}x",
                                    active = playbackSpeed != 1.0f,
                                    accent = accentSecondary,
                                    onClick = { showSpeedSheet = true }
                                )
                            }
                            item {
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
                                        quickActionToast = labelNow
                                    }
                                )
                            }
                            item {
                                PlayerDockPill(
                                    icon = Icons.Rounded.GraphicEq,
                                    label = CinarStrings.t("تعزيز الصوت", "Boost"),
                                    active = audioBoostOn,
                                    accent = accentPrimary,
                                    onClick = { audioBoostOn = !audioBoostOn }
                                )
                            }
                            item {
                                PlayerDockPill(
                                    icon = Icons.Rounded.Loop,
                                    label = "A-B",
                                    active = loopPointA != null,
                                    accent = accentSecondary,
                                    onClick = {
                                        when {
                                            loopPointA == null -> loopPointA = currentPositionMs
                                            loopPointB == null -> loopPointB = currentPositionMs.coerceAtLeast(loopPointA!! + 1000L)
                                            else -> { loopPointA = null; loopPointB = null }
                                        }
                                    }
                                )
                            }
                            item {
                                PlayerDockPill(
                                    icon = Icons.Rounded.BookmarkAdd,
                                    label = CinarStrings.t("حفظ مشهد", "Bookmark"),
                                    active = false,
                                    accent = accentPrimary,
                                    onClick = {
                                        onAddBookmark(currentPositionMs, "Moment @ ${formatTimeMs(currentPositionMs)}")
                                        quickActionToast = tr("تم حفظ المشهد بالمكتبة", "Moment bookmarked")
                                    }
                                )
                            }
                            item {
                                PlayerDockPill(
                                    icon = Icons.Rounded.Timer,
                                    label = if (watchTimerMinutes > 0) "${watchTimerMinutes}m" else CinarStrings.t("مؤقت", "Timer"),
                                    active = watchTimerMinutes > 0,
                                    accent = accentPrimary,
                                    onClick = { showTimerSheet = true }
                                )
                            }
                            item {
                                PlayerDockPill(
                                    icon = Icons.Rounded.ScreenRotation,
                                    label = if (isLandscape) CinarStrings.t("طولي", "Portrait") else CinarStrings.t("عرضي", "Landscape"),
                                    active = isLandscape,
                                    accent = accentSecondary,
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
                        }
                    }
                }
            }
        }
    }

    // Sources Switcher & Quick Stream Controls Sheet
    if (showSourcesSheet) {
        var sheetFilter by remember { mutableStateOf("ALL") }
        var sheetSort by remember { mutableStateOf("BEST") }
        fun qualityRank(q: String): Int = when {
            q.contains("4K", true) || q.contains("2160", true) -> 4
            q.contains("1440", true) -> 3
            q.contains("1080", true) -> 2
            q.contains("720", true) -> 1
            else -> 0
        }
        val filteredSources = remember(session.sources, sheetFilter, sheetSort) {
            val base = session.sources.withIndex().filter { (_, src) ->
                when (sheetFilter) {
                    "4K" -> src.quality.contains("4K", true) || src.quality.contains("2160", true)
                    "DEBRID" -> src.isDebridCached
                    "DIRECT" -> !src.isTorrent && src.externalUrl == null && src.ytId == null
                    else -> true
                }
            }
            when (sheetSort) {
                "FASTEST" -> base.sortedWith(compareBy<IndexedValue<StreamSource>> { if (it.value.latencyMs > 0) it.value.latencyMs else Int.MAX_VALUE }.thenByDescending { it.value.stabilityScore })
                "QUALITY" -> base.sortedWith(compareByDescending<IndexedValue<StreamSource>> { qualityRank(it.value.quality) }.thenByDescending { it.value.isDebridCached }.thenByDescending { it.value.stabilityScore })
                else -> base.sortedWith(compareByDescending<IndexedValue<StreamSource>> { it.value.isDebridCached }.thenByDescending { !it.value.isTorrent }.thenByDescending { qualityRank(it.value.quality) }.thenByDescending { it.value.stabilityScore })
            }
        }
        val bestSourceIndex = remember(session.sources) {
            session.sources.withIndex().maxByOrNull { (_, s) ->
                (if (s.isDebridCached) 40 else 0) + (if (!s.isTorrent) 20 else 0) + qualityRank(s.quality) * 10 + s.stabilityScore / 5
            }?.index
        }
        ModalBottomSheet(onDismissRequest = { showSourcesSheet = false }, containerColor = Color(0xFF0A0B0A)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            CinarStrings.t("مصادر البث السريعة", "Fast Stream Sources"),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = CinarPureWhite
                        )
                        Text(
                            CinarStrings.t("${session.sources.size} مصادر متاحة لهذا العمل", "${session.sources.size} available sources"),
                            style = MaterialTheme.typography.labelSmall,
                            color = CinarPureWhite.copy(alpha = 0.65f)
                        )
                    }
                    CinarMetaPill(activeSource.quality, accent = CinarChampagneGold)
                }

                if (session.sources.size > 1) {
                    val chips = listOf(
                        "ALL" to CinarStrings.t("الكل", "All"),
                        "4K" to "4K",
                        "DEBRID" to "Debrid",
                        "DIRECT" to CinarStrings.t("مباشر", "Direct")
                    )
                    val sorts = listOf(
                        "BEST" to CinarStrings.t("الأفضل", "Best"),
                        "FASTEST" to CinarStrings.t("الأسرع", "Fastest"),
                        "QUALITY" to CinarStrings.t("الجودة", "Quality")
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(chips) { (key, label) ->
                            val active = sheetFilter == key
                            val interaction = remember { MutableInteractionSource() }
                            Surface(
                                onClick = { sheetFilter = key },
                                interactionSource = interaction,
                                shape = RoundedCornerShape(50),
                                color = if (active) CinarPureWhite else Color(0xFF151714),
                                border = BorderStroke(0.9.dp, if (active) CinarPureWhite else CinarPureWhite.copy(alpha = 0.14f)),
                                modifier = Modifier.height(48.dp).cinarPressScale(interaction, 0.94f)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                                    Text(label, color = if (active) Color(0xFF0A0B0A) else CinarPureWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            CinarStrings.t("ترتيب:", "Sort:"),
                            style = MaterialTheme.typography.labelSmall,
                            color = CinarPureWhite.copy(alpha = 0.62f)
                        )
                        sorts.forEach { (key, label) ->
                            val active = sheetSort == key
                            Surface(
                                onClick = { sheetSort = key },
                                shape = RoundedCornerShape(50),
                                color = if (active) CinarOliveMuted.copy(alpha = 0.42f) else Color.Transparent,
                                border = BorderStroke(0.8.dp, if (active) CinarOliveSoft else CinarPureWhite.copy(alpha = 0.14f)),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                    Text(label, color = CinarPureWhite, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                                }
                            }
                        }
                    }
                }

                // Quick Stream Controls Bar (live persisted settings)
                CinarLuxuryGlassCard(shape = RoundedCornerShape(18.dp), containerColor = Color(0xFF141613), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            CinarStrings.t("تحكم سريع في التشغيل", "Quick Playback Controls"),
                            style = MaterialTheme.typography.labelMedium,
                            color = CinarChampagneGold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                Surface(
                                    onClick = { onUpdatePlayerSettings { it.copy(autoNextEpisode = !it.autoNextEpisode) } },
                                    shape = RoundedCornerShape(50),
                                    color = if (playerSettings.autoNextEpisode) CinarOliveMuted.copy(alpha = 0.46f) else Color(0xFF1D201B),
                                    border = BorderStroke(0.8.dp, if (playerSettings.autoNextEpisode) CinarOliveSoft.copy(alpha = 0.72f) else CinarPureWhite.copy(alpha = 0.14f)),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                        Text(
                                            CinarStrings.t("تلقائي للحلقة التالية", "Auto-Next"),
                                            fontSize = 11.sp,
                                            color = CinarPureWhite,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                            item {
                                Surface(
                                    onClick = { onUpdatePlayerSettings { it.copy(dialogueModeEnabled = !it.dialogueModeEnabled) } },
                                    shape = RoundedCornerShape(50),
                                    color = if (playerSettings.dialogueModeEnabled) CinarOliveMuted.copy(alpha = 0.46f) else Color(0xFF1D201B),
                                    border = BorderStroke(0.8.dp, if (playerSettings.dialogueModeEnabled) CinarOliveSoft.copy(alpha = 0.72f) else CinarPureWhite.copy(alpha = 0.14f)),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                        Text(
                                            CinarStrings.t("وضوح الحوار", "Dialogue Boost"),
                                            fontSize = 11.sp,
                                            color = CinarPureWhite,
                                            fontWeight = FontWeight.Medium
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
                                    color = Color(0xFF1D201B),
                                    border = BorderStroke(0.8.dp, CinarPureWhite.copy(alpha = 0.16f)),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                        Text(
                                            CinarStrings.t("تقديم ${playerSettings.seekStepSeconds}ث", "Seek ${playerSettings.seekStepSeconds}s"),
                                            fontSize = 11.sp,
                                            color = CinarPureWhite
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
                                    color = if (playerSettings.audioDelayMs != 0L) CinarOliveMuted.copy(alpha = 0.44f) else Color(0xFF1D201B),
                                    border = BorderStroke(0.8.dp, CinarPureWhite.copy(alpha = 0.16f)),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                        Text(
                                            CinarStrings.t("تأخير الصوت ${playerSettings.audioDelayMs}ms", "Audio ${playerSettings.audioDelayMs}ms"),
                                            fontSize = 11.sp,
                                            color = CinarPureWhite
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
                                    color = Color(0xFF1D201B),
                                    border = BorderStroke(0.8.dp, CinarWarmStone.copy(alpha = 0.38f)),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                        Text(
                                            CinarStrings.t("مشغل خارجي", "External Player"),
                                            fontSize = 11.sp,
                                            color = CinarPureWhite
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (filteredSources.isEmpty()) {
                    CinarLuxuryGlassCard(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(CinarStrings.t("ما في مصدر مطابق حالياً", "No matching source right now"), color = CinarPureWhite, fontWeight = FontWeight.Bold)
                            Text(CinarStrings.t("جرّب عرض الكل أو أضف إضافة بث من مركز الإضافات.", "Try resetting the filter or add a streaming addon."), color = CinarWarmStone, fontSize = 12.sp)
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                        items(filteredSources, key = { it.index }) { indexed ->
                            val idx = indexed.index
                            val src = indexed.value
                            val selected = idx == activeSourceIndex
                            val isBest = idx == bestSourceIndex
                            CinarLuxuryGlassCard(
                                onClick = {
                                    activeSourceIndex = idx
                                    showSourcesSheet = false
                                },
                                shape = RoundedCornerShape(20.dp),
                                accentPrimary = if (selected || isBest) CinarOliveSoft else Color(0xFF2B2E29),
                                containerColor = if (selected) CinarOliveDeep.copy(alpha = 0.72f) else Color(0xFF141613),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(src.name, color = CinarPureWhite, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                            if (isBest && !selected) {
                                                CinarMetaPill(CinarStrings.t("موصى به", "BEST"), accent = CinarSuccess)
                                            }
                                        }
                                        Text(
                                            "${src.addonName} • ${src.format} • ${src.quality} • ${src.latencyMs}ms",
                                            color = CinarWarmStone,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    when {
                                        selected -> CinarMetaPill(CinarStrings.t("نشط", "Active"), accent = CinarPureWhite)
                                        src.isDebridCached -> CinarMetaPill("Debrid", accent = CinarChampagneGold)
                                        src.isTorrent -> CinarMetaPill("P2P", accent = CinarOliveSoft)
                                        else -> CinarMetaPill("${src.stabilityScore}%", accent = CinarSuccess)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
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
                Text(
                    CinarStrings.t("فصول المشاهد", "Scene Chapters"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = CinarPureWhite
                )
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(session.item.chapters) { chap ->
                        val isCurrent = activeChapter == chap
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
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(CinarStrings.t("محرك الترجمة سينار", "CINAR Subtitle Engine"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = Color.White)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(CinarStrings.t("الترجمة المزدوجة (Dual Subtitle)", "Dual Subtitle Mode"), color = Color.White)
                    Switch(checked = subtitleSettings.dualSubEnabled, onCheckedChange = onToggleDualSub)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(CinarStrings.t("التوقيت: ${subtitleSettings.offsetMs}ms", "Sync: ${subtitleSettings.offsetMs}ms"), color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { onOffsetChange(-500L, false) }, modifier = Modifier.height(48.dp)) { Text("-0.5s", color = CinarPureWhite) }
                        OutlinedButton(onClick = { onOffsetChange(0L, true) }, modifier = Modifier.height(48.dp)) { Text("0", color = CinarPureWhite) }
                        OutlinedButton(onClick = { onOffsetChange(500L, false) }, modifier = Modifier.height(48.dp)) { Text("+0.5s", color = CinarPureWhite) }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(CinarStrings.t("حجم الخط: ${subSizeStep.toInt()}sp", "Font Size: ${subSizeStep.toInt()}sp"), color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { subSizeStep = (subSizeStep - 2f).coerceAtLeast(13f) }, modifier = Modifier.height(48.dp)) { Text("A-", color = CinarPureWhite) }
                        OutlinedButton(onClick = { subSizeStep = (subSizeStep + 2f).coerceAtMost(30f) }, modifier = Modifier.height(48.dp)) { Text("A+", color = CinarPureWhite) }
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
                Text(CinarStrings.t("سرعة التشغيل", "Playback Speed"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = Color.White)
                LazyRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f)) { spd ->
                        val active = playbackSpeed == spd
                        val interaction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                playbackSpeed = spd
                                exoPlayer.setPlaybackSpeed(spd)
                                showSpeedSheet = false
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
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(CinarStrings.t("مؤقت النوم والتوقف التلقائي", "CINAR Watch Timer"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = Color.White)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 15, 30, 60, 90).forEach { mins ->
                        val active = watchTimerMinutes == mins
                        val interaction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                watchTimerMinutes = mins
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
        targetValue = if (active) CinarPureWhite else Color(0xFF121412).copy(alpha = 0.92f),
        animationSpec = tween(180),
        label = "dock_pill_bg"
    )
    val fg = if (active) Color.Black else CinarPureWhite
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, if (active) CinarPureWhite else Color.White.copy(alpha = 0.18f)),
        modifier = Modifier
            .height(48.dp)
            .cinarPressScale(interaction, 0.94f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = fg,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                color = fg,
                fontSize = 11.sp,
                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}
