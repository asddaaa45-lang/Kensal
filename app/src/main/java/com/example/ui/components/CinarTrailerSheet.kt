package com.example.ui.components

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem as Media3Item
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.core.CinarStrings
import com.example.core.MediaItem
import com.example.core.UiState
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveMuted
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private val trailerHttpClient = OkHttpClient.Builder()
    .connectTimeout(3, TimeUnit.SECONDS)
    .readTimeout(4, TimeUnit.SECONDS)
    .retryOnConnectionFailure(false)
    .build()

private enum class TrailerEngine(val labelAr: String, val labelEn: String) {
    AUTO("تلقائي", "Auto"),
    EXO_DIRECT("مباشر HD", "Direct HD"),
    INVIDIOUS_EMBED("خادم بديل", "Mirror"),
    YOUTUBE_NOCOOKIE("مدمج", "Embed")
}

private data class ResolvedTrailerPlayback(
    val directStreamUrl: String? = null,
    val invidiousEmbedUrl: String? = null,
    val sourceTag: String = ""
)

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

private fun pickBestDirectStreamFromPiped(rawJson: String): String? = runCatching {
    val json = JSONObject(rawJson)
    val hls = json.optString("hls").takeIf { it.startsWith("http", true) }
    if (hls != null) return@runCatching hls
    val streams = json.optJSONArray("videoStreams") ?: return@runCatching null
    var bestUrl: String? = null
    var bestHeight = 0
    for (i in 0 until streams.length()) {
        val s = streams.optJSONObject(i) ?: continue
        val videoOnly = s.optBoolean("videoOnly", true)
        val url = s.optString("url")
        val height = s.optInt("height", 0)
        if (!videoOnly && url.startsWith("http", true) && height in 360..1080 && height >= bestHeight) {
            bestHeight = height
            bestUrl = url
        }
    }
    bestUrl
}.getOrNull()

private fun pickBestDirectStreamFromInvidious(rawJson: String): String? = runCatching {
    val json = JSONObject(rawJson)
    val hls = json.optString("hlsUrl").takeIf { it.startsWith("http", true) }
    if (hls != null) return@runCatching hls
    val streams = json.optJSONArray("formatStreams") ?: return@runCatching null
    var bestUrl: String? = null
    var bestScore = 0
    for (i in 0 until streams.length()) {
        val s = streams.optJSONObject(i) ?: continue
        val url = s.optString("url")
        if (!url.startsWith("http", true)) continue
        val type = s.optString("type")
        val quality = s.optString("qualityLabel")
        val height = Regex("(\\d{3,4})p").find(quality)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
        val mp4Bonus = if (type.contains("mp4", true)) 10 else 0
        val score = height + mp4Bonus
        if (score >= bestScore) {
            bestScore = score
            bestUrl = url
        }
    }
    bestUrl
}.getOrNull()

/**
 * Multi-engine resolver that tries BOTH Piped and Invidious APIs in parallel so trailers play
 * natively in ExoPlayer without hitting YouTube's WebView bot-verification screen.
 */
private suspend fun resolveMultiEngineTrailer(videoId: String): ResolvedTrailerPlayback = withContext(Dispatchers.IO) {
    val pipedHosts = listOf(
        "https://pipedapi.kavin.rocks",
        "https://api.piped.private.coffee",
        "https://pipedapi.adminforge.de",
        "https://pipedapi.moomoo.me"
    )
    val invidiousHosts = listOf(
        "https://inv.nadeko.net",
        "https://invidious.nerdvpn.de",
        "https://yewtu.be",
        "https://invidious.f5.si"
    )

    val (pipedDirect, invidiousDirect) = coroutineScope {
        val pipedJob = async {
            for (host in pipedHosts) {
                val url = runCatching {
                    val req = Request.Builder()
                        .url("$host/streams/$videoId")
                        .header("Accept", "application/json")
                        .header("User-Agent", "CINAR-Android/2.0")
                        .get()
                        .build()
                    trailerHttpClient.newCall(req).execute().use { res ->
                        if (!res.isSuccessful) return@use null
                        pickBestDirectStreamFromPiped(res.body?.string().orEmpty())
                    }
                }.getOrNull()
                if (!url.isNullOrBlank()) return@async url
            }
            null
        }
        val invJob = async {
            for (host in invidiousHosts) {
                val url = runCatching {
                    val req = Request.Builder()
                        .url("$host/api/v1/videos/$videoId?local=true")
                        .header("Accept", "application/json")
                        .header("User-Agent", "CINAR-Android/2.0")
                        .get()
                        .build()
                    trailerHttpClient.newCall(req).execute().use { res ->
                        if (!res.isSuccessful) return@use null
                        pickBestDirectStreamFromInvidious(res.body?.string().orEmpty())
                    }
                }.getOrNull()
                if (!url.isNullOrBlank()) return@async url
            }
            null
        }
        pipedJob.await() to invJob.await()
    }

    when {
        !pipedDirect.isNullOrBlank() -> ResolvedTrailerPlayback(
            directStreamUrl = pipedDirect,
            invidiousEmbedUrl = "${invidiousHosts.first()}/embed/$videoId?autoplay=1&local=true",
            sourceTag = "ExoPlayer • HD"
        )
        !invidiousDirect.isNullOrBlank() -> ResolvedTrailerPlayback(
            directStreamUrl = invidiousDirect,
            invidiousEmbedUrl = "${invidiousHosts.first()}/embed/$videoId?autoplay=1&local=true",
            sourceTag = "ExoPlayer • Direct"
        )
        else -> ResolvedTrailerPlayback(
            directStreamUrl = null,
            invidiousEmbedUrl = "${invidiousHosts.first()}/embed/$videoId?autoplay=1&local=true",
            sourceTag = "Mirror"
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun openTrailerExternally(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

/**
 * Inline Cinematic Trailer Card designed to live directly below the hero artwork / metadata
 * inside CinarDetailScreen — no popup modal needed unless the user taps Fullscreen.
 */
@Composable
fun CinarInlineTrailerCard(
    item: MediaItem,
    onResolveTrailer: suspend (MediaItem) -> String?,
    onOpenExternal: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var resolvedTrailerUrl by remember(item.id) { mutableStateOf(item.trailerUrl?.takeIf { it.isNotBlank() }) }
    var resolvingMeta by remember(item.id) { mutableStateOf(resolvedTrailerUrl.isNullOrBlank()) }
    var isStarted by remember(item.id) { mutableStateOf(false) }
    var isFullscreen by remember(item.id) { mutableStateOf(false) }
    var retryNonce by remember(item.id) { mutableIntStateOf(0) }
    var activeEngine by remember(item.id) { mutableStateOf(TrailerEngine.AUTO) }
    var botBlocked by remember(item.id, retryNonce, activeEngine) { mutableStateOf(false) }
    var exoFailed by remember(item.id, retryNonce, activeEngine) { mutableStateOf(false) }
    var playbackInfo by remember(item.id, retryNonce) { mutableStateOf<ResolvedTrailerPlayback?>(null) }
    var resolvingStream by remember(item.id, retryNonce) { mutableStateOf(false) }

    LaunchedEffect(item.id) {
        if (resolvedTrailerUrl.isNullOrBlank()) {
            resolvingMeta = true
            resolvedTrailerUrl = runCatching { onResolveTrailer(item) }.getOrNull()?.takeIf { it.isNotBlank() }
            resolvingMeta = false
        }
    }

    val videoId = remember(resolvedTrailerUrl) { extractYouTubeVideoId(resolvedTrailerUrl) }
    val isDirectHttpVideo = remember(resolvedTrailerUrl) {
        resolvedTrailerUrl != null &&
            (resolvedTrailerUrl!!.contains(".mp4", true) ||
                resolvedTrailerUrl!!.contains(".m3u8", true) ||
                resolvedTrailerUrl!!.contains(".webm", true))
    }
    val externalFallbackUrl = remember(resolvedTrailerUrl, videoId, item.title) {
        when {
            !videoId.isNullOrBlank() -> "https://www.youtube.com/watch?v=$videoId"
            !resolvedTrailerUrl.isNullOrBlank() -> resolvedTrailerUrl!!
            else -> "https://www.youtube.com/results?search_query=${Uri.encode("${item.originalTitle.ifBlank { item.title }} official trailer")}"
        }
    }

    LaunchedEffect(isStarted, videoId, isDirectHttpVideo, retryNonce) {
        if (!isStarted) return@LaunchedEffect
        botBlocked = false
        exoFailed = false
        if (isDirectHttpVideo) {
            playbackInfo = ResolvedTrailerPlayback(
                directStreamUrl = resolvedTrailerUrl,
                sourceTag = "ExoPlayer • MP4"
            )
            resolvingStream = false
            return@LaunchedEffect
        }
        if (videoId == null) {
            resolvingStream = false
            return@LaunchedEffect
        }
        resolvingStream = true
        playbackInfo = resolveMultiEngineTrailer(videoId)
        resolvingStream = false
    }

    val playButtonScale by animateFloatAsState(
        targetValue = if (isStarted) 0.9f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "inline_trailer_play_scale"
    )

    val directStream = playbackInfo?.directStreamUrl?.takeIf { it.isNotBlank() && !exoFailed }
    val useExo = directStream != null && (activeEngine == TrailerEngine.AUTO || activeEngine == TrailerEngine.EXO_DIRECT)
    val useInvidiousEmbed = !useExo && !playbackInfo?.invidiousEmbedUrl.isNullOrBlank() &&
        (activeEngine == TrailerEngine.INVIDIOUS_EMBED || (activeEngine == TrailerEngine.AUTO && exoFailed))

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section header with sleek source indicator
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
                        .background(
                            if (isStarted && !botBlocked) CinarOliveSoft else CinarChampagneGold
                        )
                )
                Text(
                    text = CinarStrings.t("الإعلان الرسمي", "Official Trailer"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = CinarPureWhite
                )
                if (isStarted && !resolvingStream) {
                    CinarMetaPill(
                        text = if (useExo) playbackInfo?.sourceTag?.ifBlank { "ExoPlayer" } ?: "ExoPlayer"
                        else if (useInvidiousEmbed) CinarStrings.t("خادم بديل", "Mirror")
                        else CinarStrings.t("مشغل مدمج", "Embed"),
                        accent = if (useExo) CinarOliveSoft else CinarChampagneGold
                    )
                }
            }
            if (!resolvedTrailerUrl.isNullOrBlank() || isStarted) {
                Surface(
                    onClick = { onOpenExternal(externalFallbackUrl) },
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF101310),
                    border = BorderStroke(0.9.dp, CinarWarmStone.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("inline_trailer_open_external")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = CinarWarmStone,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = CinarStrings.t("خارجياً", "External"),
                            style = MaterialTheme.typography.labelSmall,
                            color = CinarPureWhite,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Main Inline Widescreen Video Stage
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
                            CinarOliveSoft.copy(alpha = 0.50f),
                            Color.White.copy(alpha = 0.14f),
                            CinarChampagneGold.copy(alpha = 0.36f)
                        )
                    ),
                    RoundedCornerShape(22.dp)
                )
                .testTag("inline_trailer_stage"),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = Triple(isStarted, botBlocked, resolvingStream),
                transitionSpec = {
                    (fadeIn(tween(240)) + scaleIn(initialScale = 0.97f)) togetherWith
                        (fadeOut(tween(180)) + scaleOut(targetScale = 1.02f))
                },
                label = "inline_trailer_stage_transition"
            ) { (started, blocked, loadingStream) ->
                when {
                    !started -> {
                        // Crisp widescreen poster preview — tap anywhere to start inline playback!
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable { isStarted = true }
                        ) {
                            CinarArtworkImage(
                                item = item,
                                preferBackdrop = true,
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colorStops = arrayOf(
                                                0.0f to Color(0x45050605),
                                                0.5f to Color(0x66050605),
                                                1.0f to Color(0xDA050605)
                                            )
                                        )
                                    )
                            )
                            // Center sculpted play button
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .scale(playButtonScale)
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                CinarOliveSoft.copy(alpha = 0.92f),
                                                CinarOliveDeep.copy(alpha = 0.96f)
                                            )
                                        )
                                    )
                                    .border(1.4.dp, CinarPureWhite.copy(alpha = 0.72f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (resolvingMeta) {
                                    CircularProgressIndicator(
                                        color = CinarPureWhite,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(24.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = CinarStrings.t("تشغيل الإعلان", "Play trailer"),
                                        tint = CinarPureWhite,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                            // Bottom editorial caption strip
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
                                            resolvingMeta -> CinarStrings.t("جارٍ البحث عن الإعلان الرسمي...", "Finding official trailer...")
                                            !resolvedTrailerUrl.isNullOrBlank() -> CinarStrings.t("اضغط للتشغيل المباشر داخل الصفحة", "Tap to play inline here")
                                            else -> CinarStrings.t("عرض الإعلان أو البحث المباشر", "Play or search trailer")
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = CinarPureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = CinarStrings.t("تشغيل ذكي بدون حظر • ExoPlayer / خادم بديل", "Smart no-block playback • ExoPlayer / Mirror"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CinarChampagneGold.copy(alpha = 0.90f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xCC060806),
                                    border = BorderStroke(0.8.dp, CinarOliveSoft.copy(alpha = 0.55f))
                                ) {
                                    Text(
                                        text = "HD",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = CinarPureWhite,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    loadingStream -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CinarArtworkImage(
                                item = item,
                                preferBackdrop = true,
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(modifier = Modifier.fillMaxSize().background(Color(0xC8050605)))
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = CinarChampagneGold,
                                    trackColor = CinarOliveDeep.copy(alpha = 0.7f),
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = CinarStrings.t("جارٍ فتح أسرع خادم للإعلان...", "Connecting to fastest trailer engine..."),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CinarPureWhite
                                )
                            }
                        }
                    }

                    blocked || videoId == null && !isDirectHttpVideo -> {
                        // Clean branded fallback instead of ugly YouTube bot-verification wall!
                        Box(modifier = Modifier.fillMaxSize()) {
                            CinarArtworkImage(
                                item = item,
                                preferBackdrop = true,
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(modifier = Modifier.fillMaxSize().background(Color(0xDB050705)))
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VideoLibrary,
                                    contentDescription = null,
                                    tint = CinarChampagneGold,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = if (blocked) {
                                        CinarStrings.t(
                                            "تم حظر التضمين مؤقتاً من المصدر، بدّل المحرك أو افتح الإعلان مباشرة",
                                            "Embed blocked temporarily — switch engine or open externally"
                                        )
                                    } else {
                                        CinarStrings.t(
                                            "لا يتوفر بث مباشر مضمّن حالياً لهذا الإعلان",
                                            "No embedded trailer stream available right now"
                                        )
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CinarPureWhite,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                                Spacer(Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (videoId != null) {
                                        Surface(
                                            onClick = {
                                                activeEngine = when (activeEngine) {
                                                    TrailerEngine.AUTO -> TrailerEngine.INVIDIOUS_EMBED
                                                    TrailerEngine.INVIDIOUS_EMBED -> TrailerEngine.YOUTUBE_NOCOOKIE
                                                    TrailerEngine.YOUTUBE_NOCOOKIE -> TrailerEngine.EXO_DIRECT
                                                    TrailerEngine.EXO_DIRECT -> TrailerEngine.INVIDIOUS_EMBED
                                                }
                                                botBlocked = false
                                                exoFailed = false
                                                retryNonce++
                                            },
                                            shape = RoundedCornerShape(50),
                                            color = CinarOliveDeep.copy(alpha = 0.88f),
                                            border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.72f)),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 14.dp)
                                            ) {
                                                Icon(Icons.Rounded.SwapHoriz, null, tint = CinarPureWhite, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(5.dp))
                                                Text(
                                                    CinarStrings.t("تبديل المحرك", "Switch Engine"),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = CinarPureWhite,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                    Surface(
                                        onClick = { onOpenExternal(externalFallbackUrl) },
                                        shape = RoundedCornerShape(50),
                                        color = CinarChampagneGold.copy(alpha = 0.92f),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 14.dp)
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, tint = Color(0xFF060706), modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text(
                                                CinarStrings.t("فتح الآن", "Open Now"),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color(0xFF060706),
                                                fontWeight = FontWeight.Black
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    useExo -> {
                        TrailerExoPlayerView(
                            streamUrl = directStream!!,
                            modifier = Modifier.fillMaxSize(),
                            onError = {
                                exoFailed = true
                            }
                        )
                    }

                    useInvidiousEmbed -> {
                        EnhancedTrailerWebView(
                            videoId = videoId.orEmpty(),
                            customUrl = playbackInfo?.invidiousEmbedUrl,
                            retryNonce = retryNonce,
                            modifier = Modifier.fillMaxSize(),
                            onBotBlocked = { botBlocked = true },
                            onRetry = { retryNonce++ }
                        )
                    }

                    else -> {
                        EnhancedTrailerWebView(
                            videoId = videoId.orEmpty(),
                            customUrl = null,
                            retryNonce = retryNonce,
                            modifier = Modifier.fillMaxSize(),
                            onBotBlocked = { botBlocked = true },
                            onRetry = { retryNonce++ }
                        )
                    }
                }
            }
        }

        // Sleek inline action bar shown when playing
        AnimatedVisibility(
            visible = isStarted && !resolvingStream,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(150))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { isFullscreen = true },
                    shape = RoundedCornerShape(50),
                    color = CinarOliveDeep.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.62f)),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        Icon(Icons.Rounded.Fullscreen, null, tint = CinarPureWhite, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            CinarStrings.t("ملء الشاشة", "Fullscreen"),
                            style = MaterialTheme.typography.labelMedium,
                            color = CinarPureWhite,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
                if (videoId != null) {
                    Surface(
                        onClick = {
                            activeEngine = when (activeEngine) {
                                TrailerEngine.AUTO -> TrailerEngine.INVIDIOUS_EMBED
                                TrailerEngine.INVIDIOUS_EMBED -> TrailerEngine.YOUTUBE_NOCOOKIE
                                TrailerEngine.YOUTUBE_NOCOOKIE -> TrailerEngine.EXO_DIRECT
                                TrailerEngine.EXO_DIRECT -> TrailerEngine.AUTO
                            }
                            botBlocked = false
                            exoFailed = false
                            retryNonce++
                        },
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF101310),
                        border = BorderStroke(1.dp, CinarChampagneGold.copy(alpha = 0.34f)),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            Icon(Icons.Rounded.SwapHoriz, null, tint = CinarChampagneGold, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                CinarStrings.t(activeEngine.labelAr, activeEngine.labelEn),
                                style = MaterialTheme.typography.labelMedium,
                                color = CinarPureWhite,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
                Surface(
                    onClick = {
                        botBlocked = false
                        exoFailed = false
                        retryNonce++
                    },
                    shape = CircleShape,
                    color = Color(0xFF101310),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = CinarStrings.t("إعادة التحميل", "Reload"),
                            tint = CinarWarmStone,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }

    // Fullscreen modal when requested from the inline card
    if (isFullscreen) {
        val activity = remember(context) { context.findActivity() }
        DisposableEffect(Unit) {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            onDispose {
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
        Dialog(
            onDismissRequest = { isFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
        ) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                when {
                    useExo -> TrailerExoPlayerView(
                        streamUrl = directStream!!,
                        modifier = Modifier.fillMaxSize(),
                        onError = { exoFailed = true }
                    )
                    useInvidiousEmbed -> EnhancedTrailerWebView(
                        videoId = videoId.orEmpty(),
                        customUrl = playbackInfo?.invidiousEmbedUrl,
                        retryNonce = retryNonce,
                        modifier = Modifier.fillMaxSize(),
                        onBotBlocked = { botBlocked = true; isFullscreen = false },
                        onRetry = { retryNonce++ }
                    )
                    else -> EnhancedTrailerWebView(
                        videoId = videoId.orEmpty(),
                        customUrl = null,
                        retryNonce = retryNonce,
                        modifier = Modifier.fillMaxSize(),
                        onBotBlocked = { botBlocked = true; isFullscreen = false },
                        onRetry = { retryNonce++ }
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = Color(0xCC060706),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(16.dp)
                ) {
                    IconButton(onClick = { isFullscreen = false }) {
                        Icon(
                            Icons.Rounded.FullscreenExit,
                            contentDescription = CinarStrings.t("إنهاء ملء الشاشة", "Exit Fullscreen"),
                            tint = CinarPureWhite
                        )
                    }
                }
            }
        }
    }
}

/**
 * Dedicated in-app CINAR Trailer Player Modal (used from Home Quick Preview / AI cards).
 * Shares the same multi-engine ExoPlayer + Invidious Mirror + bot-wall-protected NoCookie stack.
 */
@Composable
fun CinarTrailerSheet(
    visible: Boolean,
    title: String,
    trailerState: UiState<String>,
    onDismiss: () -> Unit,
    onOpenExternal: (String) -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.95f),
        exit = fadeOut() + scaleOut(targetScale = 0.95f)
    ) {
        val context = LocalContext.current
        val activity = remember(context) { context.findActivity() }
        var isFullscreen by remember { mutableStateOf(false) }
        var retryNonce by remember { mutableIntStateOf(0) }
        var activeEngine by remember { mutableStateOf(TrailerEngine.AUTO) }
        var botBlocked by remember(retryNonce, activeEngine) { mutableStateOf(false) }

        DisposableEffect(isFullscreen) {
            activity?.requestedOrientation = if (isFullscreen) {
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            } else {
                ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
            onDispose {
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }

        BackHandler(enabled = visible) {
            if (isFullscreen) isFullscreen = false else onDismiss()
        }

        val resolvedUrl = (trailerState as? UiState.Success)?.data
        val videoId = remember(resolvedUrl) { extractYouTubeVideoId(resolvedUrl) }
        val isDirectHttpVideo = remember(resolvedUrl) {
            resolvedUrl != null &&
                (resolvedUrl.contains(".mp4", true) || resolvedUrl.contains(".m3u8", true) || resolvedUrl.contains(".webm", true))
        }
        val externalUrl = remember(resolvedUrl, videoId, title) {
            when {
                !videoId.isNullOrBlank() -> "https://www.youtube.com/watch?v=$videoId"
                !resolvedUrl.isNullOrBlank() -> resolvedUrl
                else -> "https://www.youtube.com/results?search_query=${Uri.encode("$title official trailer")}"
            }
        }

        var playbackInfo by remember(resolvedUrl, retryNonce) { mutableStateOf<ResolvedTrailerPlayback?>(null) }
        var resolvingDirect by remember(resolvedUrl, retryNonce) { mutableStateOf(!isDirectHttpVideo && videoId != null) }
        var exoFailed by remember(resolvedUrl, retryNonce) { mutableStateOf(false) }

        LaunchedEffect(videoId, isDirectHttpVideo, retryNonce) {
            botBlocked = false
            exoFailed = false
            if (isDirectHttpVideo) {
                playbackInfo = ResolvedTrailerPlayback(directStreamUrl = resolvedUrl, sourceTag = "ExoPlayer")
                resolvingDirect = false
                return@LaunchedEffect
            }
            if (videoId == null) {
                resolvingDirect = false
                return@LaunchedEffect
            }
            resolvingDirect = true
            playbackInfo = resolveMultiEngineTrailer(videoId)
            resolvingDirect = false
        }

        val directStream = playbackInfo?.directStreamUrl?.takeIf { it.isNotBlank() && !exoFailed }
        val useExoPlayer = directStream != null && (activeEngine == TrailerEngine.AUTO || activeEngine == TrailerEngine.EXO_DIRECT)
        val useInvidious = !useExoPlayer && !playbackInfo?.invidiousEmbedUrl.isNullOrBlank() &&
            (activeEngine == TrailerEngine.INVIDIOUS_EMBED || (activeEngine == TrailerEngine.AUTO && exoFailed))

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xEB040504))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { if (!isFullscreen) onDismiss() }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isFullscreen && (useExoPlayer || videoId != null)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                ) {
                    when {
                        useExoPlayer -> TrailerExoPlayerView(
                            streamUrl = directStream!!,
                            modifier = Modifier.fillMaxSize(),
                            onError = { exoFailed = true }
                        )
                        useInvidious -> EnhancedTrailerWebView(
                            videoId = videoId.orEmpty(),
                            customUrl = playbackInfo?.invidiousEmbedUrl,
                            retryNonce = retryNonce,
                            modifier = Modifier.fillMaxSize(),
                            onBotBlocked = { botBlocked = true; isFullscreen = false },
                            onRetry = { retryNonce++ }
                        )
                        else -> EnhancedTrailerWebView(
                            videoId = videoId.orEmpty(),
                            customUrl = null,
                            retryNonce = retryNonce,
                            modifier = Modifier.fillMaxSize(),
                            onBotBlocked = { botBlocked = true; isFullscreen = false },
                            onRetry = { retryNonce++ }
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .align(Alignment.TopCenter),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xCC060706),
                            border = BorderStroke(1.dp, CinarWarmStone.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge,
                                color = CinarPureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xCC060706),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                            ) {
                                IconButton(
                                    onClick = { isFullscreen = false },
                                    modifier = Modifier.testTag("trailer_exit_fullscreen_btn")
                                ) {
                                    Icon(Icons.Rounded.FullscreenExit, CinarStrings.t("إنهاء ملء الشاشة", "Exit Fullscreen"), tint = CinarPureWhite)
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color(0xCC060706),
                                border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.6f))
                            ) {
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.testTag("trailer_close_btn")
                                ) {
                                    Icon(Icons.Rounded.Close, CinarStrings.t("إغلاق", "Close"), tint = CinarPureWhite)
                                }
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .navigationBarsPadding()
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(CinarOliveMuted.copy(alpha = 0.24f), Color.Transparent),
                                    center = Offset(size.width * 0.22f, size.height * 0.12f),
                                    radius = size.maxDimension * 0.7f
                                )
                            )
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                ) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = Color(0xFA090B09),
                        shadowElevation = 24.dp,
                        border = BorderStroke(
                            1.1.dp,
                            Brush.linearGradient(
                                listOf(
                                    CinarWarmStone.copy(alpha = 0.36f),
                                    Color.White.copy(alpha = 0.14f),
                                    CinarOliveSoft.copy(alpha = 0.52f)
                                )
                            )
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(CinarOliveDeep, CinarOliveSoft.copy(alpha = 0.85f)))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.PlayCircle, null, tint = CinarPureWhite, modifier = Modifier.size(22.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = CinarStrings.t("مشغل سينار للإعلانات", "CINAR TRAILER PLAYER"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CinarChampagneGold
                                    )
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = CinarPureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.testTag("trailer_close_btn")
                                ) {
                                    Icon(Icons.Rounded.Close, CinarStrings.t("إغلاق", "Close"), tint = CinarPureWhite)
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color(0xFF040504))
                                    .border(1.dp, CinarOliveSoft.copy(alpha = 0.28f), RoundedCornerShape(20.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    trailerState is UiState.Loading || trailerState is UiState.Idle || resolvingDirect -> {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                color = CinarChampagneGold,
                                                trackColor = CinarOliveDeep.copy(alpha = 0.65f),
                                                modifier = Modifier.size(34.dp)
                                            )
                                            Text(
                                                text = CinarStrings.t("جارٍ فتح أسرع خادم للإعلان...", "Connecting to fastest trailer engine..."),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White.copy(alpha = 0.80f)
                                            )
                                        }
                                    }

                                    trailerState is UiState.Error || botBlocked -> {
                                        Column(
                                            modifier = Modifier.padding(20.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(Icons.Rounded.VideoLibrary, null, tint = CinarChampagneGold, modifier = Modifier.size(30.dp))
                                            Text(
                                                text = if (botBlocked) {
                                                    CinarStrings.t(
                                                        "تم حظر التضمين مؤقتاً من المصدر — بدّل المحرك أو افتحه مباشرة",
                                                        "Source blocked embedding — switch engine or open externally"
                                                    )
                                                } else {
                                                    (trailerState as UiState.Error).message
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = CinarPureWhite,
                                                textAlign = TextAlign.Center
                                            )
                                            Surface(
                                                onClick = { onOpenExternal(externalUrl) },
                                                shape = RoundedCornerShape(50),
                                                color = CinarChampagneGold,
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(horizontal = 16.dp)
                                                ) {
                                                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, tint = Color(0xFF060706), modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(
                                                        CinarStrings.t("فتح الإعلان", "Open Trailer"),
                                                        color = Color(0xFF060706),
                                                        fontWeight = FontWeight.Black
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    useExoPlayer -> TrailerExoPlayerView(
                                        streamUrl = directStream!!,
                                        modifier = Modifier.fillMaxSize(),
                                        onError = { exoFailed = true }
                                    )

                                    useInvidious -> EnhancedTrailerWebView(
                                        videoId = videoId.orEmpty(),
                                        customUrl = playbackInfo?.invidiousEmbedUrl,
                                        retryNonce = retryNonce,
                                        modifier = Modifier.fillMaxSize(),
                                        onBotBlocked = { botBlocked = true },
                                        onRetry = { retryNonce++ }
                                    )

                                    videoId != null -> EnhancedTrailerWebView(
                                        videoId = videoId,
                                        customUrl = null,
                                        retryNonce = retryNonce,
                                        modifier = Modifier.fillMaxSize(),
                                        onBotBlocked = { botBlocked = true },
                                        onRetry = { retryNonce++ }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (useExoPlayer || videoId != null) {
                                    Surface(
                                        onClick = { isFullscreen = true },
                                        shape = RoundedCornerShape(50),
                                        color = CinarOliveDeep.copy(alpha = 0.80f),
                                        border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.65f)),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("trailer_fullscreen_btn")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                            modifier = Modifier.padding(horizontal = 10.dp)
                                        ) {
                                            Icon(Icons.Rounded.Fullscreen, null, tint = CinarPureWhite, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text(CinarStrings.t("ملء الشاشة", "Fullscreen"), style = MaterialTheme.typography.labelLarge, color = CinarPureWhite, maxLines = 1)
                                        }
                                    }
                                }
                                if (videoId != null) {
                                    Surface(
                                        onClick = {
                                            activeEngine = when (activeEngine) {
                                                TrailerEngine.AUTO -> TrailerEngine.INVIDIOUS_EMBED
                                                TrailerEngine.INVIDIOUS_EMBED -> TrailerEngine.YOUTUBE_NOCOOKIE
                                                TrailerEngine.YOUTUBE_NOCOOKIE -> TrailerEngine.EXO_DIRECT
                                                TrailerEngine.EXO_DIRECT -> TrailerEngine.AUTO
                                            }
                                            botBlocked = false
                                            exoFailed = false
                                            retryNonce++
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFF141814),
                                        border = BorderStroke(1.dp, CinarChampagneGold.copy(alpha = 0.35f)),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                            modifier = Modifier.padding(horizontal = 10.dp)
                                        ) {
                                            Icon(Icons.Rounded.SwapHoriz, null, tint = CinarChampagneGold, modifier = Modifier.size(17.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(CinarStrings.t("المحرك", "Engine"), style = MaterialTheme.typography.labelLarge, color = CinarPureWhite, maxLines = 1)
                                        }
                                    }
                                }
                                Surface(
                                    onClick = { onOpenExternal(externalUrl) },
                                    shape = CircleShape,
                                    color = Color(0xFF141814),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                                    modifier = Modifier.size(48.dp).testTag("trailer_external_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.OpenInNew,
                                            contentDescription = CinarStrings.t("فتح خارجياً", "Open externally"),
                                            tint = CinarWarmStone,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun TrailerExoPlayerView(
    streamUrl: String,
    modifier: Modifier = Modifier,
    onError: () -> Unit
) {
    val context = LocalContext.current
    val player = remember(streamUrl) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(Media3Item.fromUri(streamUrl))
            playWhenReady = true
            prepare()
        }
    }
    var isPlaying by remember { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }
    var posMs by remember { mutableLongStateOf(0L) }
    var durMs by remember { mutableLongStateOf(0L) }
    var buffering by remember { mutableStateOf(true) }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                buffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    durMs = player.duration.coerceAtLeast(0L)
                }
            }
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }
            override fun onPlayerError(error: PlaybackException) {
                onError()
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    LaunchedEffect(player) {
        while (true) {
            posMs = player.currentPosition.coerceAtLeast(0L)
            durMs = player.duration.coerceAtLeast(0L)
            delay(300L)
        }
    }

    Box(modifier = modifier.background(Color.Black)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                PlayerView(ctx).apply {
                    this.player = player
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    setBackgroundColor(AndroidColor.BLACK)
                }
            }
        )
        if (buffering) {
            CircularProgressIndicator(
                color = CinarChampagneGold,
                trackColor = CinarOliveDeep,
                modifier = Modifier.align(Alignment.Center).size(30.dp)
            )
        }
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xD8040504))))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = { if (player.isPlaying) player.pause() else player.play() },
                modifier = Modifier.testTag("trailer_exo_play_pause")
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = CinarStrings.t("تشغيل/إيقاف", "Play/Pause"),
                    tint = CinarPureWhite
                )
            }
            Slider(
                value = if (durMs > 0L) (posMs.toFloat() / durMs.toFloat()).coerceIn(0f, 1f) else 0f,
                onValueChange = { frac -> if (durMs > 0L) player.seekTo((frac * durMs).toLong()) },
                colors = SliderDefaults.colors(
                    thumbColor = CinarChampagneGold,
                    activeTrackColor = CinarOliveSoft,
                    inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                ),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    isMuted = !isMuted
                    player.volume = if (isMuted) 0f else 1f
                },
                modifier = Modifier.testTag("trailer_exo_mute")
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = CinarStrings.t("كتم الصوت", "Mute"),
                    tint = CinarPureWhite
                )
            }
        }
    }
}

private class TrailerJsBridge(private val onBlocked: () -> Unit) {
    @JavascriptInterface
    fun reportBlocked() {
        onBlocked()
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun EnhancedTrailerWebView(
    videoId: String,
    customUrl: String?,
    retryNonce: Int,
    modifier: Modifier = Modifier,
    onBotBlocked: () -> Unit,
    onRetry: () -> Unit
) {
    var pageLoading by remember(videoId, customUrl, retryNonce) { mutableStateOf(true) }
    var loadError by remember(videoId, customUrl, retryNonce) { mutableStateOf(false) }

    val noCookieHtml = remember(videoId) {
        """
        <!DOCTYPE html>
        <html>
        <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
        <style>
        html,body{margin:0;padding:0;width:100%;height:100%;background:#000;overflow:hidden;}
        iframe{border:0;width:100%;height:100%;}
        </style>
        </head>
        <body>
        <iframe src="https://www.youtube-nocookie.com/embed/$videoId?autoplay=1&playsinline=1&rel=0&modestbranding=1&iv_load_policy=3"
                allow="autoplay; encrypted-media; picture-in-picture; fullscreen"
                referrerpolicy="strict-origin-when-cross-origin"
                allowfullscreen></iframe>
        </body>
        </html>
        """.trimIndent()
    }

    Box(modifier = modifier.background(Color.Black)) {
        if (loadError) {
            Column(
                modifier = Modifier.fillMaxSize().padding(18.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Rounded.VideoLibrary, contentDescription = null, tint = CinarOliveSoft, modifier = Modifier.size(30.dp))
                Spacer(Modifier.height(8.dp))
                Text(
                    text = CinarStrings.t("تعذر تشغيل الإعلان في هذا المحرك", "Unable to load trailer on this engine"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CinarPureWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Surface(
                    onClick = onRetry,
                    shape = RoundedCornerShape(50),
                    color = CinarOliveDeep,
                    border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.65f)),
                    modifier = Modifier.height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, null, tint = CinarPureWhite, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(CinarStrings.t("إعادة المحاولة", "Retry"), color = CinarPureWhite, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        setBackgroundColor(AndroidColor.BLACK)
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        settings.userAgentString =
                            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
                        addJavascriptInterface(TrailerJsBridge { post { onBotBlocked() } }, "CinarTrailer")
                        webChromeClient = WebChromeClient()
                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                pageLoading = false
                                // Detect YouTube's bot-verification / sign-in wall and hide it cleanly
                                view?.evaluateJavascript(
                                    """
                                    (function(){
                                        try{
                                            var txt = (document.body && document.body.innerText || '').toLowerCase();
                                            if (txt.indexOf("confirm you're not a bot") !== -1 ||
                                                txt.indexOf("confirm you’re not a bot") !== -1 ||
                                                txt.indexOf("sign in to confirm") !== -1 ||
                                                txt.indexOf("playback on other websites has been disabled") !== -1) {
                                                window.CinarTrailer && window.CinarTrailer.reportBlocked();
                                            }
                                        }catch(e){}
                                    })();
                                    """.trimIndent(),
                                    null
                                )
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                if (request?.isForMainFrame == true) {
                                    pageLoading = false
                                    loadError = true
                                }
                            }
                        }
                        if (!customUrl.isNullOrBlank()) {
                            loadUrl(customUrl)
                        } else {
                            loadDataWithBaseURL("https://www.youtube-nocookie.com", noCookieHtml, "text/html", "UTF-8", null)
                        }
                    }
                },
                update = { webView ->
                    val tagVal = "$videoId#$customUrl#$retryNonce"
                    if (webView.tag != tagVal) {
                        webView.tag = tagVal
                        pageLoading = true
                        loadError = false
                        if (!customUrl.isNullOrBlank()) {
                            webView.loadUrl(customUrl)
                        } else {
                            webView.loadDataWithBaseURL("https://www.youtube-nocookie.com", noCookieHtml, "text/html", "UTF-8", null)
                        }
                    }
                },
                onRelease = { webView ->
                    webView.stopLoading()
                    webView.loadUrl("about:blank")
                    webView.destroy()
                }
            )
            if (pageLoading) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color(0x99040504)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = CinarChampagneGold,
                        trackColor = CinarOliveDeep.copy(alpha = 0.65f),
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
    }
}
