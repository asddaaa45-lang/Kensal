package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem as Media3Item
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.core.CinarStrings
import com.example.core.MediaItem
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveMuted
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.net.URLEncoder

/**
 * Extracts a clean 11-character YouTube video ID from standard watch, short, embed, or nocookie URLs.
 */
fun extractYouTubeVideoId(url: String?): String? {
    val clean = url?.trim().orEmpty()
    if (clean.isBlank()) return null
    if (Regex("^[A-Za-z0-9_-]{11}$").matches(clean)) return clean
    val patterns = listOf(
        Regex("[?&]v=([A-Za-z0-9_-]{11})"),
        Regex("youtu\\.be/([A-Za-z0-9_-]{11})"),
        Regex("youtube(?:-nocookie)?\\.com/embed/([A-Za-z0-9_-]{11})"),
        Regex("youtube\\.com/shorts/([A-Za-z0-9_-]{11})")
    )
    for (pattern in patterns) {
        val id = pattern.find(clean)?.groupValues?.getOrNull(1)
        if (!id.isNullOrBlank()) return id
    }
    return null
}

data class YouTubeTrailerTargets(
    val appUri: String?,
    val webUrl: String,
    val videoId: String?
)

fun buildYouTubeTrailerUrls(
    resolvedUrl: String?,
    title: String,
    originalTitle: String = ""
): YouTubeTrailerTargets {
    val cleanUrl = resolvedUrl?.trim().orEmpty()
    val videoId = extractYouTubeVideoId(cleanUrl)
    if (!videoId.isNullOrBlank()) {
        return YouTubeTrailerTargets(
            appUri = "vnd.youtube:$videoId",
            webUrl = "https://www.youtube.com/watch?v=$videoId",
            videoId = videoId
        )
    }
    if (cleanUrl.startsWith("http://", ignoreCase = true) || cleanUrl.startsWith("https://", ignoreCase = true)) {
        return YouTubeTrailerTargets(
            appUri = null,
            webUrl = cleanUrl,
            videoId = null
        )
    }
    val queryTitle = originalTitle.trim().ifBlank { title.trim() }.ifBlank { "CINAR" }
    val encoded = URLEncoder.encode("$queryTitle official trailer", "UTF-8")
    return YouTubeTrailerTargets(
        appUri = null,
        webUrl = "https://www.youtube.com/results?search_query=$encoded",
        videoId = null
    )
}

fun launchYouTubeTrailer(
    context: Context,
    resolvedUrl: String?,
    title: String,
    originalTitle: String = ""
) {
    val targets = buildYouTubeTrailerUrls(resolvedUrl, title, originalTitle)
    if (!targets.appUri.isNullOrBlank()) {
        val launchedYtApp = runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(targets.appUri)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    setPackage("com.google.android.youtube")
                }
            )
            true
        }.getOrElse {
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(targets.appUri)).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
                true
            }.getOrDefault(false)
        }
        if (launchedYtApp) return
    }
    val webUri = Uri.parse(targets.webUrl)
    val launchedWebInYt = runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, webUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                setPackage("com.google.android.youtube")
            }
        )
        true
    }.getOrDefault(false)
    if (!launchedWebInYt) {
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, webUri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }
    }
}

/**
 * Direct-Stream Trailer Card inside CinarDetailScreen:
 * Resolves a direct MP4/HLS trailer stream (via Piped/direct feeds) and plays inline with ExoPlayer
 * completely bypassing YouTube WebView bot verification, with an instant YouTube app launcher fallback.
 */
@OptIn(UnstableApi::class)
@Composable
fun CinarInlineTrailerCard(
    item: MediaItem,
    onResolveTrailer: suspend (MediaItem) -> String?,
    onOpenExternal: (String) -> Unit,
    modifier: Modifier = Modifier,
    onResolveTrailerCandidates: (suspend (MediaItem) -> List<String>)? = null,
    onResolveDirectStream: (suspend (MediaItem) -> String?)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var candidateList by remember(item.id) {
        mutableStateOf(listOfNotNull(item.trailerUrl?.takeIf { it.isNotBlank() }))
    }
    var resolvingMeta by remember(item.id) { mutableStateOf(candidateList.isEmpty()) }
    var directStreamUrl by remember(item.id) { mutableStateOf<String?>(null) }
    var isFetchingStream by remember(item.id) { mutableStateOf(false) }
    var inlineActive by remember(item.id) { mutableStateOf(false) }
    var inlinePlaying by remember(item.id) { mutableStateOf(false) }
    var inlineBuffering by remember(item.id) { mutableStateOf(false) }
    var inlineMuted by remember(item.id) { mutableStateOf(false) }
    var streamUnavailableFallback by remember(item.id) { mutableStateOf(false) }
    var pressedLaunch by remember(item.id) { mutableStateOf(false) }

    LaunchedEffect(item.id) {
        resolvingMeta = candidateList.isEmpty()
        val fetched = runCatching {
            if (onResolveTrailerCandidates != null) {
                onResolveTrailerCandidates(item)
            } else {
                listOfNotNull(onResolveTrailer(item))
            }
        }.getOrDefault(emptyList())
        val merged = (candidateList + fetched).map { it.trim() }.filter { it.isNotBlank() }.distinct()
        if (merged.isNotEmpty()) {
            candidateList = merged
        }
        resolvingMeta = false
    }

    val resolvedTrailerUrl = candidateList.firstOrNull()
    val targets = remember(resolvedTrailerUrl, item.title, item.originalTitle) {
        buildYouTubeTrailerUrls(resolvedTrailerUrl, item.title, item.originalTitle)
    }

    val launchYouTubeNow: () -> Unit = {
        pressedLaunch = true
        launchYouTubeTrailer(
            context = context,
            resolvedUrl = resolvedTrailerUrl,
            title = item.title,
            originalTitle = item.originalTitle
        )
    }

    val startInlineOrFallback: () -> Unit = {
        pressedLaunch = true
        val existingDirect = directStreamUrl
        if (!existingDirect.isNullOrBlank()) {
            inlineActive = !inlineActive
        } else if (onResolveDirectStream != null && !streamUnavailableFallback) {
            isFetchingStream = true
            scope.launch {
                val stream = runCatching { onResolveDirectStream(item) }.getOrNull()
                isFetchingStream = false
                if (!stream.isNullOrBlank()) {
                    directStreamUrl = stream
                    inlineActive = true
                } else {
                    streamUnavailableFallback = true
                    launchYouTubeNow()
                }
            }
        } else {
            launchYouTubeNow()
        }
    }

    var inlinePlayer by remember(item.id) { mutableStateOf<ExoPlayer?>(null) }

    LaunchedEffect(inlineActive, directStreamUrl) {
        val url = directStreamUrl
        if (inlineActive && !url.isNullOrBlank()) {
            val player = inlinePlayer ?: ExoPlayer.Builder(context)
                .setLoadControl(
                    DefaultLoadControl.Builder()
                        .setBufferDurationsMs(4_000, 18_000, 800, 1_500)
                        .build()
                )
                .build().also { inlinePlayer = it }

            player.volume = if (inlineMuted) 0f else 1f
            player.setMediaItem(Media3Item.fromUri(url))
            player.prepare()
            player.playWhenReady = true
        } else {
            inlinePlayer?.pause()
        }
    }

    DisposableEffect(inlinePlayer) {
        val p = inlinePlayer
        if (p == null) {
            onDispose { }
        } else {
            val listener = object : Player.Listener {
                override fun onIsPlayingChanged(playing: Boolean) {
                    inlinePlaying = playing
                }
                override fun onPlaybackStateChanged(playbackState: Int) {
                    inlineBuffering = playbackState == Player.STATE_BUFFERING
                }
                override fun onPlayerError(error: PlaybackException) {
                    inlineActive = false
                    streamUnavailableFallback = true
                    launchYouTubeNow()
                }
            }
            p.addListener(listener)
            onDispose {
                p.removeListener(listener)
                runCatching { p.release() }
                if (inlinePlayer === p) inlinePlayer = null
            }
        }
    }

    LaunchedEffect(pressedLaunch) {
        if (pressedLaunch) {
            delay(220)
            pressedLaunch = false
        }
    }

    val playButtonScale by animateFloatAsState(
        targetValue = if (pressedLaunch) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "inline_trailer_play_scale"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(CinarOliveSoft)
                )
                Text(
                    text = CinarStrings.t("الإعلان الرسمي", "Official Trailer"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = CinarPureWhite
                )
                CinarMetaPill(
                    text = if (inlineActive) CinarStrings.t("مباشر", "Inline HD") else CinarStrings.t("بث سريع", "Fast Stream"),
                    accent = if (inlineActive) CinarChampagneGold else CinarOliveSoft
                )
            }
            Surface(
                onClick = launchYouTubeNow,
                shape = RoundedCornerShape(50),
                color = Color(0xFF0E110E),
                border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.44f)),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("inline_trailer_open_external")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 13.dp)
                ) {
                    CinarGlowIcon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = CinarPureWhite,
                        iconSize = 15.dp,
                        glowColor = CinarOliveSoft
                    )
                    Text(
                        text = CinarStrings.t("YouTube", "YouTube"),
                        style = MaterialTheme.typography.labelSmall,
                        color = CinarPureWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF070907))
                .border(
                    1.1.dp,
                    Brush.linearGradient(
                        listOf(
                            CinarOliveSoft.copy(alpha = 0.56f),
                            Color.White.copy(alpha = 0.16f),
                            CinarOliveMuted.copy(alpha = 0.42f)
                        )
                    ),
                    RoundedCornerShape(22.dp)
                )
                .clickable(onClick = {
                    val p = inlinePlayer
                    if (inlineActive && p != null) {
                        if (p.isPlaying) p.pause() else p.play()
                    } else {
                        startInlineOrFallback()
                    }
                })
                .testTag("inline_trailer_stage"),
            contentAlignment = Alignment.Center
        ) {
            if (inlineActive && inlinePlayer != null) {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            useController = false
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                            player = inlinePlayer
                            layoutParams = FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        }
                    },
                    update = { view ->
                        if (view.player !== inlinePlayer) view.player = inlinePlayer
                    },
                    modifier = Modifier.fillMaxSize()
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = {
                            inlineMuted = !inlineMuted
                            inlinePlayer?.volume = if (inlineMuted) 0f else 1f
                        },
                        shape = CircleShape,
                        color = Color(0xCC060806),
                        border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.6f)),
                        modifier = Modifier.size(48.dp).testTag("inline_trailer_mute_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (inlineMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = CinarStrings.t("صوت الإعلان", "Trailer volume"),
                                tint = CinarPureWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Surface(
                        onClick = {
                            val p = inlinePlayer ?: return@Surface
                            if (p.isPlaying) p.pause() else p.play()
                        },
                        shape = CircleShape,
                        color = Color(0xCC060806),
                        border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.6f)),
                        modifier = Modifier.size(48.dp).testTag("inline_trailer_play_pause_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (inlinePlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = CinarStrings.t("تشغيل/إيقاف", "Play/Pause"),
                                tint = CinarPureWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                if (inlineBuffering) {
                    CircularProgressIndicator(
                        color = CinarChampagneGold,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(34.dp)
                    )
                }
            } else {
                val hasDistinctBackdrop = !item.backdropUrl.isNullOrBlank() && item.backdropUrl != item.posterUrl
                val ytThumbUrl = targets.videoId?.let { "https://img.youtube.com/vi/$it/hqdefault.jpg" }
                var ytThumbFailed by remember(ytThumbUrl) { mutableStateOf(false) }
                if (!hasDistinctBackdrop && !ytThumbUrl.isNullOrBlank() && !ytThumbFailed) {
                    val thumbReq = remember(ytThumbUrl, context) {
                        ImageRequest.Builder(context)
                            .data(ytThumbUrl)
                            .crossfade(120)
                            .memoryCachePolicy(CachePolicy.ENABLED)
                            .diskCachePolicy(CachePolicy.ENABLED)
                            .build()
                    }
                    AsyncImage(
                        model = thumbReq,
                        contentDescription = CinarStrings.t("تشغيل الإعلان مباشرة", "Watch trailer"),
                        contentScale = ContentScale.Crop,
                        onError = { ytThumbFailed = true },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    CinarArtworkImage(
                        item = item,
                        preferBackdrop = true,
                        contentDescription = CinarStrings.t("تشغيل الإعلان مباشرة", "Watch trailer"),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color(0x45050605),
                                    0.48f to Color(0x6E050605),
                                    1.0f to Color(0xE2040504)
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .scale(playButtonScale)
                        .size(66.dp)
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(
                                        CinarOliveSoft.copy(alpha = 0.46f),
                                        Color.Transparent
                                    )
                                ),
                                radius = size.minDimension * 0.78f
                            )
                        }
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xEB101410),
                                    Color(0xF5070907)
                                )
                            )
                        )
                        .border(1.4.dp, CinarOliveSoft.copy(alpha = 0.78f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (resolvingMeta || isFetchingStream) {
                        CircularProgressIndicator(
                            color = CinarPureWhite,
                            trackColor = CinarOliveDeep.copy(alpha = 0.55f),
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        CinarGlowIcon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = CinarStrings.t("تشغيل الإعلان", "Watch Trailer"),
                            tint = CinarPureWhite,
                            iconSize = 34.dp,
                            glowColor = CinarOliveSoft
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                resolvingMeta -> CinarStrings.t("جارٍ تجهيز الإعلان الرسمي...", "Preparing official trailer...")
                                isFetchingStream -> CinarStrings.t("جارٍ فتح مشغل سينار السريع...", "Loading fast inline trailer...")
                                streamUnavailableFallback -> CinarStrings.t("اضغط لفتح الإعلان بجودة كاملة في يوتيوب", "Tap to open full HD trailer on YouTube")
                                !targets.videoId.isNullOrBlank() -> CinarStrings.t("تشغيل فوري بدون حظر يوتيوب", "Instant inline trailer (no bot check)")
                                else -> CinarStrings.t("اضغط لمشاهدة الإعلان الآن", "Tap to watch official trailer")
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = CinarPureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = CinarStrings.t("تشغيل مباشر داخل التطبيق أو عبر يوتيوب", "Direct inline playback with instant YouTube fallback"),
                            style = MaterialTheme.typography.labelSmall,
                            color = CinarWarmStone.copy(alpha = 0.90f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xCC060806),
                        border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.58f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            CinarGlowIcon(
                                imageVector = Icons.Rounded.PlayCircle,
                                contentDescription = null,
                                tint = CinarPureWhite,
                                iconSize = 13.dp,
                                glowColor = CinarOliveSoft
                            )
                            Text(
                                text = "HD",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = CinarPureWhite
                            )
                        }
                    }
                }
            }
        }
    }
}
