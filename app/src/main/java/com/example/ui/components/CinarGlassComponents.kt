package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalMovies
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.Theaters
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.StrokeCap
import com.example.R
import com.example.core.BackgroundTheme
import com.example.core.CinarStrings
import com.example.core.LocalIsArabic
import com.example.core.MediaItem
import com.example.core.PersonCredit
import com.example.core.PosterFrameStyle
import com.example.core.PosterStyleSettings
import com.example.core.StudioTile
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarDanger
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveMuted
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPitchBlack
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary
import com.example.ui.theme.LocalCinarDisplaySettings
import com.example.ui.theme.LocalCinarEmojiGlowEnabled
import com.example.ui.theme.LocalCinarIconGlowCrimson
import com.example.ui.theme.LocalCinarIconGlowYellow
import com.example.ui.theme.LocalCinarPosterStyle
import com.example.ui.theme.LocalCinarReducedMotion
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.ReadexProFontFamily
import androidx.compose.ui.draw.drawBehind
import kotlinx.coroutines.delay
import java.io.File

/**
 * Crisp cinema drop shadow for display headlines — keeps Arabic glyphs razor-sharp over posters.
 */
fun cinarRoyalGlowText(
    base: TextStyle,
    crimsonAlpha: Float = 0.45f,
    blurRadius: Float = 6f
): TextStyle = base.copy(
    shadow = Shadow(
        color = Color.Black.copy(alpha = (crimsonAlpha * 0.95f).coerceIn(0.32f, 0.72f)),
        offset = Offset(0f, 1.5f),
        blurRadius = blurRadius.coerceIn(2f, 6f)
    )
)

/**
 * Clean high-contrast subtle depth shadow so Arabic labels & synopses never appear hazy or doubled.
 */
fun cinarOliveStoneGlowText(
    base: TextStyle,
    isDarkSurface: Boolean = true,
    oliveAlpha: Float = 0.40f,
    blurRadius: Float = 3.5f
): TextStyle = base.copy(
    shadow = if (isDarkSurface) {
        Shadow(
            color = Color.Black.copy(alpha = (oliveAlpha * 0.85f).coerceIn(0.24f, 0.52f)),
            offset = Offset(0f, 1f),
            blurRadius = blurRadius.coerceIn(1.5f, 4f)
        )
    } else {
        Shadow.None
    }
)

/**
 * Single-pass crisp display text with subtle cinema depth shadow (zero ghosted double-render blur).
 */
@Composable
fun CinarObsidianGlowText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = CinarPureWhite,
    glowOlive: Color = Color(0xFF8E9C82),
    glowStone: Color = CinarWarmStone,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    val isDarkSurface = color.luminance() > 0.42f
    Text(
        text = text,
        style = style.copy(
            shadow = if (isDarkSurface) {
                Shadow(
                    color = Color.Black.copy(alpha = 0.52f),
                    offset = Offset(0f, 1.5f),
                    blurRadius = 4f
                )
            } else {
                Shadow.None
            }
        ),
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow,
        modifier = modifier
    )
}

/**
 * Quiet, calming editorial micro-weave & obsidian cinema texture drawn procedurally at zero bitmap cost.
 */
fun Modifier.cinarQuietTexture(
    alpha: Float = 0.048f,
    isDark: Boolean = true
): Modifier = this.drawBehind {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return@drawBehind
    val lineColor = if (isDark) Color(0xFFB8B3A6).copy(alpha = alpha * 0.56f) else Color(0xFF596352).copy(alpha = alpha * 0.50f)
    val oliveDotColor = if (isDark) Color(0xFF8FA37D).copy(alpha = alpha * 0.78f) else Color(0xFF6F7E62).copy(alpha = alpha * 0.45f)
    val stoneDotColor = if (isDark) Color(0xFFECEAE3).copy(alpha = alpha * 0.28f) else Color(0xFF424A3C).copy(alpha = alpha * 0.22f)
    val step = 40.dp.toPx().coerceAtLeast(56f)

    // Ultra-lightweight silk-linen diagonal micro-weave (half the draw calls for silky 120fps)
    var x = -h
    while (x < w + h) {
        drawLine(
            color = lineColor,
            start = Offset(x, 0f),
            end = Offset(x + h * 0.42f, h),
            strokeWidth = 0.75f
        )
        x += step
    }

    // Staggered dual-tone film-grain pinpoints (olive + alabaster) for velvet tactile depth
    val grainStep = 64.dp.toPx().coerceAtLeast(88f)
    var gy = grainStep * 0.35f
    var row = 0
    while (gy < h) {
        var gx = if (row % 2 == 0) grainStep * 0.25f else grainStep * 0.75f
        var col = 0
        while (gx < w) {
            drawCircle(
                color = if ((row + col) % 2 == 0) oliveDotColor else stoneDotColor,
                radius = 1.05f,
                center = Offset(gx, gy)
            )
            gx += grainStep
            col++
        }
        gy += grainStep
        row++
    }
}

/**
 * Editorial cinema-viewfinder corner bracket accents for flagship hero & membership pass cards.
 */
fun Modifier.cinarViewfinderCorners(
    color: Color = Color(0xFF8FA37D),
    cornerLength: Dp = 14.dp,
    inset: Dp = 10.dp,
    strokeWidth: Dp = 1.4.dp
): Modifier = this.drawWithContent {
    drawContent()
    val len = cornerLength.toPx()
    val pad = inset.toPx()
    val sw = strokeWidth.toPx()
    val w = size.width
    val h = size.height
    if (w < len * 2.5f || h < len * 2.5f) return@drawWithContent
    // Top-left
    drawLine(color, Offset(pad, pad), Offset(pad + len, pad), sw, StrokeCap.Round)
    drawLine(color, Offset(pad, pad), Offset(pad, pad + len), sw, StrokeCap.Round)
    // Top-right
    drawLine(color, Offset(w - pad - len, pad), Offset(w - pad, pad), sw, StrokeCap.Round)
    drawLine(color, Offset(w - pad, pad), Offset(w - pad, pad + len), sw, StrokeCap.Round)
    // Bottom-left
    drawLine(color, Offset(pad, h - pad), Offset(pad + len, h - pad), sw, StrokeCap.Round)
    drawLine(color, Offset(pad, h - pad - len), Offset(pad, h - pad), sw, StrokeCap.Round)
    // Bottom-right
    drawLine(color, Offset(w - pad - len, h - pad), Offset(w - pad, h - pad), sw, StrokeCap.Round)
    drawLine(color, Offset(w - pad, h - pad - len), Offset(w - pad, h - pad), sw, StrokeCap.Round)
}

/**
 * Isolates horizontal LazyRow / carousel gestures so dragging near row edges or diagonally
 * never accidentally hijacks an outer HorizontalPager tab switch.
 */
fun Modifier.cinarIsolateHorizontalScroll(): Modifier = composed {
    val connection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset = Offset(available.x, 0f)

            override suspend fun onPostFling(
                consumed: Velocity,
                available: Velocity
            ): Velocity = Velocity(available.x, 0f)
        }
    }
    this.nestedScroll(connection)
}

/**
 * Helper to resolve a profile avatar (custom album photo on disk OR bundled Nuvio drawable).
 */
fun resolveAvatarDrawableRes(avatarResName: String): Int = when (avatarResName) {
    "avatar_nuvio_crimson" -> R.drawable.avatar_nuvio_crimson_1798633157825
    "avatar_nuvio_gold" -> R.drawable.avatar_nuvio_gold_1798633157478
    else -> R.drawable.avatar_nuvio_royal_1798633156923
}

@Composable
fun CinarProfileAvatar(
    avatarResName: String,
    avatarFilePath: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    avatarRemoteUrl: String? = null,
    sizeDp: Dp = 44.dp,
    borderWidth: Dp = 2.dp,
    glowRing: Boolean = true
) {
    val yellowGlow = LocalCinarIconGlowYellow.current
    val crimsonGlow = LocalCinarIconGlowCrimson.current
    val fileModel = avatarFilePath?.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
    val remoteModel = avatarRemoteUrl?.takeIf { it.startsWith("http") }
    val model: Any = fileModel ?: remoteModel ?: resolveAvatarDrawableRes(avatarResName)
    val ringBrush = Brush.sweepGradient(
        colors = listOf(CinarPureWhite, yellowGlow, crimsonGlow, CinarPureWhite)
    )
    val context = LocalContext.current
    val fallbackRes = resolveAvatarDrawableRes(avatarResName)
    val avatarRequest = remember(model, fallbackRes, context) {
        ImageRequest.Builder(context)
            .data(model)
            .error(fallbackRes)
            .size(256)
            .allowRgb565(true)
            .crossfade(120)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .build()
    }
    val previewAvatar = if (LocalInspectionMode.current) painterResource(fallbackRes) else null
    Box(
        modifier = modifier
            .size(sizeDp)
            .clip(CircleShape)
            .then(
                if (glowRing) Modifier.border(borderWidth, ringBrush, CircleShape)
                else Modifier.border(borderWidth, Color.White.copy(alpha = 0.34f), CircleShape)
            )
            .padding(borderWidth),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = avatarRequest,
            contentDescription = contentDescription,
            placeholder = previewAvatar,
            error = previewAvatar,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().clip(CircleShape)
        )
    }
}

/**
 * Maps symbolic emoji keys to crisp Pure White monochrome Material glyphs framed by a
 * subtle dual-aura glow (Crimson Red + Royal Yellow) so iconography remains pure white & ultra-legible.
 */
private fun resolveMonochromeGlyph(emoji: String): ImageVector = when (emoji.trim()) {
    "✨" -> Icons.Rounded.AutoAwesome
    "🎬" -> Icons.Rounded.Movie
    "⚡" -> Icons.Rounded.Bolt
    "⭐" -> Icons.Rounded.Star
    "🍅" -> Icons.Rounded.ThumbUp
    "🎞️", "🎞" -> Icons.Rounded.Theaters
    "🏆" -> Icons.Rounded.EmojiEvents
    "📺" -> Icons.Rounded.Tv
    "🕵️", "🕵" -> Icons.Rounded.Visibility
    "🌙", "🌑" -> Icons.Rounded.NightsStay
    "🚀" -> Icons.Rounded.RocketLaunch
    "😄" -> Icons.Rounded.SentimentVerySatisfied
    "🖤" -> Icons.Rounded.DarkMode
    "🎭" -> Icons.Rounded.TheaterComedy
    "🔍" -> Icons.Rounded.Search
    "📚" -> Icons.Rounded.Bookmarks
    "⚙️", "⚙" -> Icons.Rounded.Settings
    "🧸" -> Icons.Rounded.ChildCare
    "📸" -> Icons.Rounded.PhotoCamera
    "✍️", "✍" -> Icons.Rounded.Edit
    "🎯" -> Icons.Rounded.TrackChanges
    "🧭" -> Icons.Rounded.Explore
    "👤" -> Icons.Rounded.Person
    "🔥" -> Icons.Rounded.LocalFireDepartment
    "🔌" -> Icons.Rounded.Extension
    "👆" -> Icons.Rounded.TouchApp
    "🌐", "🌍" -> Icons.Rounded.Public
    "🎨" -> Icons.Rounded.Palette
    "🐉" -> Icons.Rounded.Whatshot
    "🕯️", "🕯" -> Icons.Rounded.Psychology
    "❤️", "❤" -> Icons.Rounded.Favorite
    "🎲" -> Icons.Rounded.Casino
    "📅" -> Icons.Rounded.CalendarMonth
    "⏱️", "⏱" -> Icons.Rounded.Timer
    "🆕" -> Icons.Rounded.NewReleases
    "🔒", "🔐" -> Icons.Rounded.Lock
    "⚠", "⚠️" -> Icons.Rounded.Warning
    "💡" -> Icons.Rounded.Lightbulb
    "🛡️", "🛡" -> Icons.Rounded.Shield
    "✓", "✔" -> Icons.Rounded.CheckCircle
    "👏" -> Icons.Rounded.ThumbUp
    "😂" -> Icons.Rounded.SentimentVerySatisfied
    "😮" -> Icons.Rounded.AutoAwesome
    "👑" -> Icons.Rounded.EmojiEvents
    "🎙️", "🎙" -> Icons.Rounded.Mic
    "🎛️", "🎛" -> Icons.Rounded.Tune
    "🎧" -> Icons.Rounded.Headphones
    "🔊" -> Icons.Rounded.VolumeUp
    "🎼" -> Icons.Rounded.GraphicEq
    "🔖" -> Icons.Rounded.Bookmark
    "📌" -> Icons.Rounded.PushPin
    "📊" -> Icons.Rounded.BarChart
    "🍿" -> Icons.Rounded.LocalMovies
    "👥" -> Icons.Rounded.Groups
    "💬" -> Icons.Rounded.ChatBubbleOutline
    "🔄" -> Icons.Rounded.Sync
    "🎥" -> Icons.Rounded.Videocam
    "🧲" -> Icons.Rounded.Link
    "🌱" -> Icons.Rounded.Hub
    "🔇" -> Icons.Rounded.VolumeOff
    "⏭", "⏭️" -> Icons.Rounded.SkipNext
    "☀️", "☀", "🌞" -> Icons.Rounded.WbSunny
    else -> Icons.Rounded.AutoAwesome
}

@Composable
fun CinarGlowEmoji(
    emoji: String,
    modifier: Modifier = Modifier,
    sizeSp: Int = 18,
    glowSizeDp: Dp = 32.dp,
    crimsonRatio: Float = 0.5f,
    tint: Color = CinarPureWhite
) {
    val glowEnabled = LocalCinarEmojiGlowEnabled.current
    val oliveGlow = LocalCinarIconGlowCrimson.current
    val stoneGlow = LocalCinarIconGlowYellow.current
    val iconVector = remember(emoji) { resolveMonochromeGlyph(emoji) }
    val iconDp = remember(sizeSp) { (sizeSp + 2).coerceIn(12, 42).dp }
    val showHalo = glowEnabled && tint.luminance() > 0.35f
    Box(
        modifier = modifier
            .size(glowSizeDp)
            .drawBehind {
                if (showHalo) {
                    val r = size.minDimension * 0.68f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(oliveGlow.copy(alpha = 0.34f * crimsonRatio + 0.14f), Color.Transparent),
                            center = Offset(center.x - r * 0.16f, center.y + r * 0.10f),
                            radius = r
                        ),
                        radius = r
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(stoneGlow.copy(alpha = 0.28f * (1f - crimsonRatio) + 0.10f), Color.Transparent),
                            center = Offset(center.x + r * 0.18f, center.y - r * 0.12f),
                            radius = r
                        ),
                        radius = r
                    )
                    drawCircle(
                        color = CinarPureWhite.copy(alpha = 0.10f),
                        radius = size.minDimension * 0.44f,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 0.8.dp.toPx())
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = iconVector,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconDp)
        )
    }
}

@Composable
fun CinarGlowIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    iconSize: Dp = 20.dp,
    glowColor: Color? = null,
    secondaryGlowColor: Color? = null
) {
    val glowEnabled = LocalCinarEmojiGlowEnabled.current
    val crimson = glowColor ?: LocalCinarIconGlowCrimson.current
    val yellow = secondaryGlowColor ?: LocalCinarIconGlowYellow.current
    Box(
        modifier = modifier.drawBehind {
            if (glowEnabled) {
                val r = size.maxDimension * 0.85f
                drawCircle(
                    brush = Brush.radialGradient(listOf(crimson.copy(alpha = 0.28f), Color.Transparent)),
                    center = Offset(center.x - r * 0.14f, center.y + r * 0.12f),
                    radius = r
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(yellow.copy(alpha = 0.25f), Color.Transparent)),
                    center = Offset(center.x + r * 0.14f, center.y - r * 0.12f),
                    radius = r
                )
            }
        },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Renders either a remote TMDB/TVMaze/Jikan poster/backdrop or a bundled generated drawable artwork,
 * with a luxury velvet shimmer skeleton while loading.
 */
@Composable
fun CinarArtworkImage(
    item: MediaItem,
    preferBackdrop: Boolean,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center
) {
    val hasDistinctLandscapeBackdrop = !item.backdropUrl.isNullOrBlank() && item.backdropUrl != item.posterUrl
    val usePortraitSafeFit = preferBackdrop && !hasDistinctLandscapeBackdrop && !item.posterUrl.isNullOrBlank()
    val remoteModel: String? = when {
        preferBackdrop && hasDistinctLandscapeBackdrop -> item.backdropUrl
        !item.posterUrl.isNullOrBlank() -> item.posterUrl
        !item.backdropUrl.isNullOrBlank() -> item.backdropUrl
        else -> null
    }
    val model: Any? = when {
        remoteModel != null -> remoteModel
        item.localBackdropRes != null -> item.localBackdropRes
        else -> null
    }
    val previewPainter = if (LocalInspectionMode.current && item.localBackdropRes != null) {
        painterResource(item.localBackdropRes)
    } else null

    val context = LocalContext.current
    val targetWidthPx = if (preferBackdrop) 720 else 342
    val request = remember(model, context, preferBackdrop, usePortraitSafeFit) {
        when (model) {
            is String -> com.example.core.TmdbImageOptimizer.buildRequest(
                context = context,
                rawUrl = model,
                targetWidthPx = targetWidthPx,
                isBackdrop = preferBackdrop && !usePortraitSafeFit,
                crossfadeMs = 90
            )
            null -> null
            else -> ImageRequest.Builder(context)
                .data(model)
                .crossfade(90)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .build()
        }
    }
    var isLoading by remember(model) { mutableStateOf(model is String) }
    var failed by remember(model) { mutableStateOf(false) }

    Box(
        modifier = modifier.background(Color(0xFF0C0E0B)),
        contentAlignment = Alignment.Center
    ) {
        if (request != null && !failed) {
            if (usePortraitSafeFit) {
                // Ambient dimmed backdrop fill avoids ugly bars and zero GPU blur cost for 60fps
                AsyncImage(
                    model = request,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.Center,
                    alpha = 0.24f,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0x33080A08), Color(0xCC060806))
                            )
                        )
                )
                // Crisp full-frame portrait poster with ZERO zoom or cutoff!
                AsyncImage(
                    model = request,
                    contentDescription = contentDescription,
                    placeholder = previewPainter,
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.Center,
                    onSuccess = { isLoading = false; failed = false },
                    onError = { isLoading = false; failed = true },
                    modifier = Modifier.fillMaxSize().padding(vertical = 4.dp)
                )
            } else {
                AsyncImage(
                    model = request,
                    contentDescription = contentDescription,
                    placeholder = previewPainter,
                    contentScale = contentScale,
                    alignment = if (preferBackdrop && alignment == Alignment.Center) Alignment.TopCenter else alignment,
                    onSuccess = { isLoading = false; failed = false },
                    onError = { isLoading = false; failed = true },
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (isLoading && !LocalInspectionMode.current) {
                // Static lightweight obsidian gradient avoids 20+ simultaneous shimmer loops killing scroll FPS
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF131612), Color(0xFF0B0D0A), Color(0xFF161A14))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Movie,
                        contentDescription = null,
                        tint = CinarOliveSoft.copy(alpha = 0.20f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF141513), Color(0xFF0A0B0A))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Movie,
                    contentDescription = contentDescription,
                    tint = Color.White.copy(alpha = 0.24f),
                    modifier = Modifier.size(34.dp)
                )
            }
        }
    }
}

/**
 * Ambient radial atmospheric glow — Deep Obsidian Velvet bathed in living dual jewel halos.
 */
@Composable
fun CinarAmbientBackground(
    modifier: Modifier = Modifier,
    accentPrimary: Color = LocalCinarAccentPrimary.current,
    accentSecondary: Color = LocalCinarAccentSecondary.current,
    content: @Composable () -> Unit
) {
    val displaySettings = LocalCinarDisplaySettings.current
    val isQuietNoir = displaySettings.backgroundTheme == BackgroundTheme.QUIET_OLIVE_NOIR ||
        displaySettings.backgroundTheme == BackgroundTheme.MONOCHROME_NOIR ||
        displaySettings.backgroundTheme == BackgroundTheme.OBSIDIAN
    val animPrimary by animateColorAsState(accentPrimary, tween(320), label = "amb_primary")
    val animSecondary by animateColorAsState(accentSecondary, tween(320), label = "amb_secondary")
    val isDarkBg = MaterialTheme.colorScheme.background.luminance() < 0.45f
    val baseBg = if (isDarkBg && isQuietNoir) CinarPitchBlack else MaterialTheme.colorScheme.background

    val grainBrush = remember(isDarkBg) {
        if (!isDarkBg) null
        else {
            val sizePx = 96
            val pixels = IntArray(sizePx * sizePx)
            var seed = 0x51F2A91L
            for (y in 0 until sizePx) {
                for (x in 0 until sizePx) {
                    seed = (seed * 6364136223846793005L + 1442695040888963407L)
                    val v = ((seed ushr 33) and 0xFFL).toInt()
                    val grainAlpha = if (v > 180) 11 else if (v < 65) 5 else 0
                    val weaveAlpha = if ((x + y) % 16 == 0) 4 else 0
                    val a = (grainAlpha + weaveAlpha).coerceAtMost(15)
                    // Subtle warm-olive monochrome speckle
                    pixels[y * sizePx + x] = (a shl 24) or (215 shl 16) or (220 shl 8) or 206
                }
            }
            val bmp = android.graphics.Bitmap.createBitmap(pixels, sizePx, sizePx, android.graphics.Bitmap.Config.ARGB_8888)
            val shader = android.graphics.BitmapShader(
                bmp,
                android.graphics.Shader.TileMode.REPEAT,
                android.graphics.Shader.TileMode.REPEAT
            )
            androidx.compose.ui.graphics.ShaderBrush(shader)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBg)
            .drawBehind {
                if (isDarkBg) {
                    val topWashColor = if (isQuietNoir) CinarOliveMuted.copy(alpha = 0.12f) else animPrimary.copy(alpha = 0.14f)
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(topWashColor, Color.Transparent),
                            center = Offset(size.width * 0.22f, size.height * 0.06f),
                            radius = size.maxDimension * 0.72f
                        )
                    )
                    val secondaryWash = if (isQuietNoir) CinarWarmStone.copy(alpha = 0.05f) else animSecondary.copy(alpha = 0.11f)
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(secondaryWash, Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.28f),
                            radius = size.maxDimension * 0.58f
                        )
                    )
                    if (grainBrush != null) {
                        drawRect(brush = grainBrush)
                    }
                }
            }
    ) {
        content()
    }
}

/**
 * Tactile spring press scale for luxury physical responsiveness on cards & controls.
 */
fun Modifier.cinarPressScale(
    interactionSource: MutableInteractionSource,
    targetScale: Float = 0.96f
): Modifier = composed {
    val reducedMotion = LocalCinarReducedMotion.current
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reducedMotion) targetScale else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "press_scale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Calm static metallic champagne sheen across premium surfaces & CTAs.
 * Replaces continuous GPU-heavy infinite shimmer loops for silky scrolling and low battery/heat.
 */
fun Modifier.cinarShimmerSweep(
    enabled: Boolean = true,
    alpha: Float = 0.08f,
    durationMillis: Int = 3400
): Modifier = composed {
    val reducedMotion = LocalCinarReducedMotion.current
    if (!enabled || reducedMotion) return@composed this
    val clampedAlpha = alpha.coerceIn(0f, 0.09f)
    this.drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height
        if (w > 0f && h > 0f) {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        CinarChampagneGold.copy(alpha = clampedAlpha * 0.55f),
                        Color.Transparent,
                        Color.White.copy(alpha = clampedAlpha * 0.35f),
                        Color.Transparent
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )
        }
    }
}

/**
 * Smooth staggered entrance animation for vertical lists & featured sections.
 */
@Composable
fun CinarStaggeredReveal(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val reducedMotion = LocalCinarReducedMotion.current
    var visible by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(Unit) {
        if (!reducedMotion) {
            delay((index.coerceAtMost(8) * 38L))
            visible = true
        }
    }
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = if (reducedMotion) fadeIn(tween(80))
        else fadeIn(tween(280)) + slideInVertically(spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)) { it / 10 }
    ) {
        content()
    }
}

/**
 * Signature frosted obsidian glass card with subtle jewel-gold specular rim highlight.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CinarLuxuryGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    accentPrimary: Color = LocalCinarAccentPrimary.current,
    accentSecondary: Color = LocalCinarAccentSecondary.current,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.90f),
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.45f
    val isMono = LocalCinarDisplaySettings.current.backgroundTheme == BackgroundTheme.QUIET_OLIVE_NOIR ||
        LocalCinarDisplaySettings.current.backgroundTheme == BackgroundTheme.MONOCHROME_NOIR
    val borderBrush = when {
        !isDark -> Brush.linearGradient(
            listOf(
                Color(0x28121311),
                CinarOliveMuted.copy(alpha = 0.24f),
                Color(0x16121311)
            )
        )
        isMono -> Brush.linearGradient(
            listOf(
                CinarPureWhite.copy(alpha = 0.18f),
                CinarOliveMuted.copy(alpha = 0.26f),
                CinarWarmStone.copy(alpha = 0.16f),
                CinarPureWhite.copy(alpha = 0.08f)
            )
        )
        else -> Brush.linearGradient(
            listOf(
                accentPrimary.copy(alpha = 0.26f),
                CinarChampagneGold.copy(alpha = 0.14f),
                accentSecondary.copy(alpha = 0.22f)
            )
        )
    }
    val innerSheenBrush = Brush.verticalGradient(
        listOf(
            if (isDark) CinarPureWhite.copy(alpha = 0.045f) else Color.White.copy(alpha = 0.28f),
            CinarOliveMuted.copy(alpha = if (isDark) 0.025f else 0.035f),
            Color.Transparent
        )
    )
    if (onClick != null && onLongClick != null) {
        val interaction = remember { MutableInteractionSource() }
        Surface(
            shape = shape,
            color = containerColor,
            border = BorderStroke(0.9.dp, borderBrush),
            shadowElevation = 10.dp,
            modifier = modifier
                .clip(shape)
                .cinarPressScale(interaction, 0.985f)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = LocalIndication.current,
                    onClick = onClick,
                    onLongClick = onLongClick
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(innerSheenBrush)
                    .cinarQuietTexture(alpha = if (isDark) 0.04f else 0.03f, isDark = isDark),
                content = content
            )
        }
    } else if (onClick != null) {
        val interaction = remember { MutableInteractionSource() }
        Surface(
            onClick = onClick,
            interactionSource = interaction,
            shape = shape,
            color = containerColor,
            border = BorderStroke(0.9.dp, borderBrush),
            shadowElevation = 10.dp,
            modifier = modifier.cinarPressScale(interaction, 0.985f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(innerSheenBrush)
                    .cinarQuietTexture(alpha = if (isDark) 0.04f else 0.03f, isDark = isDark),
                content = content
            )
        }
    } else {
        Surface(
            shape = shape,
            color = containerColor,
            border = BorderStroke(0.9.dp, borderBrush),
            shadowElevation = 8.dp,
            modifier = modifier
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(innerSheenBrush)
                    .cinarQuietTexture(alpha = if (isDark) 0.04f else 0.03f, isDark = isDark),
                content = content
            )
        }
    }
}

/**
 * Luxury frosted obsidian circular icon button with dual-tone jewel rim and spring press physics.
 */
@Composable
fun GlassCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    containerColor: Color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
    sizeDp: Dp = 48.dp,
    tag: String = ""
) {
    val yellowGlow = LocalCinarIconGlowYellow.current
    val crimsonGlow = LocalCinarIconGlowCrimson.current
    val glowEnabled = LocalCinarEmojiGlowEnabled.current
    val interaction = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .size(sizeDp.coerceAtLeast(48.dp))
            .cinarPressScale(interaction, 0.91f)
            .then(if (tag.isNotBlank()) Modifier.testTag(tag) else Modifier),
        shape = CircleShape,
        color = containerColor,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
    ) {
        IconButton(onClick = onClick, interactionSource = interaction) {
            Box(
                modifier = Modifier.drawBehind {
                    if (glowEnabled) {
                        val r = size.maxDimension * 0.72f
                        drawCircle(
                            brush = Brush.radialGradient(listOf(crimsonGlow.copy(alpha = 0.24f), Color.Transparent)),
                            center = Offset(center.x - r * 0.14f, center.y + r * 0.10f),
                            radius = r
                        )
                        drawCircle(
                            brush = Brush.radialGradient(listOf(yellowGlow.copy(alpha = 0.22f), Color.Transparent)),
                            center = Offset(center.x + r * 0.14f, center.y - r * 0.10f),
                            radius = r
                        )
                    }
                },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Signature Monochrome Black & Royal Yellow star rating pill.
 */
@Composable
fun CinarRatingPill(rating: Double, modifier: Modifier = Modifier) {
    val glowEnabled = LocalCinarEmojiGlowEnabled.current
    val yellow = LocalCinarIconGlowYellow.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = Color(0xEB050605),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.34f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier.drawBehind {
                    if (glowEnabled) {
                        drawCircle(
                            brush = Brush.radialGradient(listOf(yellow.copy(alpha = 0.42f), Color.Transparent)),
                            radius = size.maxDimension * 0.9f
                        )
                    }
                },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = yellow,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = String.format("%.1f", rating),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun CinarMetaPill(
    text: String,
    modifier: Modifier = Modifier,
    accent: Color? = null,
    onArtwork: Boolean = false,
    leadingEmoji: String? = null
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.45f
    val isMono = LocalCinarDisplaySettings.current.backgroundTheme == BackgroundTheme.MONOCHROME_NOIR
    val highContrastDark = onArtwork || (isDark && accent == CinarPureWhite)
    val pillColor = when {
        highContrastDark -> Color(0xDF0A0C0B)
        accent != null -> accent.copy(alpha = if (isDark) 0.22f else 0.14f)
        isDark && isMono -> Color(0xFF141614)
        isDark -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val borderColor = when {
        highContrastDark && accent != null -> accent.copy(alpha = 0.56f)
        highContrastDark -> Color.White.copy(alpha = 0.28f)
        accent != null -> accent.copy(alpha = if (isDark) 0.50f else 0.52f)
        isDark && isMono -> Color.White.copy(alpha = 0.22f)
        isDark -> LocalCinarAccentPrimary.current.copy(alpha = 0.24f)
        else -> MaterialTheme.colorScheme.outline
    }
    val labelColor = when {
        highContrastDark && accent != null && accent != CinarPureWhite -> lerp(accent, CinarPureWhite, 0.25f)
        highContrastDark -> CinarPureWhite
        accent != null && isDark && accent.luminance() < 0.36f -> lerp(accent, CinarPureWhite, 0.50f)
        accent != null && !isDark && accent.luminance() > 0.60f -> Color(0xFF282B26)
        accent != null -> accent
        isDark -> CinarPureWhite
        else -> MaterialTheme.colorScheme.onSurface
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = pillColor,
        border = BorderStroke(0.9.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (leadingEmoji != null) {
                CinarGlowEmoji(
                    emoji = leadingEmoji,
                    sizeSp = 10,
                    glowSizeDp = 16.dp,
                    tint = labelColor
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = labelColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * High-contrast Monochrome White/Black CTA (or harmonized preset) with icon aura & sheen.
 */
@Composable
fun CinarGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = Icons.Rounded.PlayArrow,
    enabled: Boolean = true,
    tag: String = ""
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val primaryLum = accentPrimary.luminance()
    val useIvorySurface = primaryLum > 0.58f
    val gradient = if (useIvorySurface) {
        Brush.horizontalGradient(
            listOf(
                CinarPureWhite,
                lerp(accentPrimary, CinarChampagneGold, 0.35f)
            )
        )
    } else {
        Brush.horizontalGradient(
            listOf(
                lerp(accentSecondary, Color(0xFF171A16), 0.28f),
                accentPrimary
            )
        )
    }
    val contentColor = if (useIvorySurface) Color(0xFF0A0B0A) else CinarPureWhite
    val interaction = remember { MutableInteractionSource() }

    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        shadowElevation = if (enabled) 8.dp else 0.dp,
        border = if (enabled) {
            BorderStroke(
                0.9.dp,
                if (useIvorySurface) CinarPureWhite.copy(alpha = 0.72f) else CinarPureWhite.copy(alpha = 0.26f)
            )
        } else null,
        modifier = modifier
            .height(50.dp)
            .cinarPressScale(interaction, 0.96f)
            .clip(RoundedCornerShape(50))
            .background(if (enabled) gradient else Brush.horizontalGradient(listOf(Color(0xFF222420), Color(0xFF171916))))
            .then(if (tag.isNotBlank()) Modifier.testTag(tag) else Modifier)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) contentColor else CinarPureWhite.copy(alpha = 0.45f),
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) contentColor else CinarPureWhite.copy(alpha = 0.45f),
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CinarPosterCard(
    item: MediaItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    widthDp: Dp? = null,
    showMatchBadge: Boolean = false,
    isWatched: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    overrideStyle: PosterStyleSettings? = null
) {
    val isArabic = LocalIsArabic.current
    val style = overrideStyle ?: LocalCinarPosterStyle.current
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val resolvedWidth = widthDp ?: if (style.landscapeMode) (style.sizePreset.widthDp * 1.45f).dp else style.sizePreset.widthDp.dp
    val corner = style.cornerRadiusDp.dp
    val aspect = if (style.landscapeMode) 1.55f else 0.67f
    val isPolaroid = style.frameStyle == PosterFrameStyle.POLAROID
    val isMovieBox = style.frameStyle == PosterFrameStyle.MOVIE_BOX
    val isGlass = style.frameStyle == PosterFrameStyle.GLASS

    val interaction = remember { MutableInteractionSource() }
    val indication = LocalIndication.current

    val outerShape = RoundedCornerShape(if (isPolaroid) 10.dp else corner)
    val clickModifier = if (onLongClick != null) {
        Modifier.combinedClickable(
            interactionSource = interaction,
            indication = indication,
            onClick = onClick,
            onLongClick = onLongClick
        )
    } else {
        Modifier.clickable(
            interactionSource = interaction,
            indication = indication,
            onClick = onClick
        )
    }

    val isMono = LocalCinarDisplaySettings.current.backgroundTheme == BackgroundTheme.MONOCHROME_NOIR
    val containerBg = when {
        isPolaroid -> Color(0xFFF3F0E8)
        isMovieBox -> Color(0xFF0E100E)
        else -> Color.Transparent
    }
    val outerBorder = when {
        isWatched -> BorderStroke(
            1.15.dp,
            Brush.verticalGradient(
                listOf(
                    CinarOliveSoft.copy(alpha = 0.78f),
                    CinarChampagneGold.copy(alpha = 0.34f),
                    CinarOliveSoft.copy(alpha = 0.16f)
                )
            )
        )
        isGlass && isMono -> BorderStroke(
            1.1.dp,
            Brush.verticalGradient(
                listOf(
                    CinarPureWhite.copy(alpha = 0.28f),
                    accentSecondary.copy(alpha = 0.22f),
                    CinarPureWhite.copy(alpha = 0.06f)
                )
            )
        )
        isGlass -> BorderStroke(
            1.1.dp,
            Brush.verticalGradient(
                listOf(
                    accentPrimary.copy(alpha = 0.36f),
                    accentSecondary.copy(alpha = 0.24f),
                    CinarPureWhite.copy(alpha = 0.06f)
                )
            )
        )
        isMovieBox -> BorderStroke(1.1.dp, if (isMono) CinarPureWhite.copy(alpha = 0.26f) else accentPrimary.copy(alpha = 0.32f))
        isPolaroid -> BorderStroke(1.dp, CinarPureWhite.copy(alpha = 0.35f))
        else -> BorderStroke(
            0.75.dp,
            Brush.verticalGradient(
                listOf(
                    CinarPureWhite.copy(alpha = 0.18f),
                    CinarOliveSoft.copy(alpha = 0.16f),
                    Color.Transparent
                )
            )
        )
    }

    val useLowerEdgeStrip = style.showRatingsOnPoster && item.rating > 0.0 &&
        !style.landscapeMode && style.ratingPlacement != "top"

    Column(
        modifier = modifier
            .width(resolvedWidth)
            .cinarPressScale(interaction, 0.955f)
            .clip(outerShape)
            .background(if (isGlass && containerBg == Color.Transparent) Color(0xFF0A0B0A).copy(alpha = 0.78f) else containerBg)
            .then(if (outerBorder != null) Modifier.border(outerBorder, outerShape) else Modifier)
            .then(clickModifier)
            .then(
                when {
                    isPolaroid -> Modifier.padding(start = 7.dp, end = 7.dp, top = 7.dp, bottom = 12.dp)
                    isMovieBox -> Modifier.padding(bottom = 10.dp)
                    isGlass -> Modifier.padding(bottom = 10.dp)
                    else -> Modifier.padding(bottom = 4.dp)
                }
            )
    ) {
        if (isMovieBox) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(15.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFF171D13),
                                Color(0xFF283222),
                                Color(0xFF171D13)
                            )
                        )
                    )
                    .border(0.5.dp, CinarOliveSoft.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (item.type == com.example.core.MediaType.MOVIE) "CINAR 4K UHD" else "SERIES EDITION",
                    fontSize = 7.sp,
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.Black,
                    color = CinarPureWhite
                )
            }
        }
        val imageInnerShape = RoundedCornerShape(
            when {
                isPolaroid || isMovieBox -> 4.dp
                isGlass -> (corner - 1.dp).coerceAtLeast(10.dp)
                else -> corner
            }
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspect)
                .clip(imageInnerShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            CinarArtworkImage(
                item = item,
                preferBackdrop = style.landscapeMode,
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize()
            )
            // Soft bottom vignette for lower-edge hairline strip legibility without darkening faces
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xC8050705))))
            )
            if (isGlass) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .align(Alignment.TopCenter)
                        .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.12f), Color.Transparent)))
                )
            }
            // Minimalist top corners — zero face-blocking clutter!
            val showTopStatusPill = item.isPlayableBuiltIn || item.year >= 2025
            val showTopRating = style.showRatingsOnPoster && item.rating > 0.0 && !useLowerEdgeStrip
            if (showTopStatusPill || isWatched || showTopRating) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isWatched) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(0xEA0C120B))
                                .border(1.dp, CinarOliveSoft.copy(alpha = 0.85f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "✓",
                                color = CinarOliveSoft,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1
                            )
                        }
                    } else if (showTopStatusPill) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (item.isPlayableBuiltIn) accentPrimary.copy(alpha = 0.92f) else Color(0xCC070907),
                            border = BorderStroke(
                                0.7.dp,
                                if (item.isPlayableBuiltIn) Color.Transparent else CinarOliveSoft.copy(alpha = 0.56f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                if (!item.isPlayableBuiltIn) {
                                    Box(
                                        modifier = Modifier
                                            .size(3.5.dp)
                                            .clip(CircleShape)
                                            .background(CinarChampagneGold)
                                    )
                                }
                                Text(
                                    text = if (item.isPlayableBuiltIn) {
                                        if (isArabic) "فوري" else "PLAY"
                                    } else {
                                        if (isArabic) "جديد" else "NEW"
                                    },
                                    color = if (item.isPlayableBuiltIn && accentPrimary.luminance() > 0.44f) Color(0xFF070807) else CinarPureWhite,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    } else {
                        Spacer(Modifier.size(1.dp))
                    }

                    if (showTopRating) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xE0070807),
                            border = BorderStroke(0.7.dp, CinarChampagneGold.copy(alpha = 0.42f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = CinarChampagneGold,
                                    modifier = Modifier.size(9.dp)
                                )
                                Text(
                                    text = String.format(java.util.Locale.US, "%.1f", item.rating),
                                    color = CinarPureWhite,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            // Signature CINAR matte-obsidian lower-edge dual-rating hairline strip (cleanly anchors bottom without blocking art)
            if (useLowerEdgeStrip) {
                val lbScore = String.format(java.util.Locale.US, "%.1f", (item.rating / 2.0).coerceIn(1.0, 5.0))
                val imdbScore = String.format(java.util.Locale.US, "%.1f", item.rating)
                val stripPairs = buildList<Triple<String, String, Color>> {
                    if (style.showLetterboxdRating) add(Triple("LB", lbScore, CinarOliveSoft))
                    if (style.showImdbRating) add(Triple("IMDb", imdbScore, CinarChampagneGold))
                    if (showMatchBadge && item.matchPercent > 0 && size < 2) {
                        add(Triple(if (isArabic) "توافق" else "FIT", "${item.matchPercent}%", CinarPureWhite))
                    }
                    if (isEmpty()) add(Triple("★", imdbScore, CinarChampagneGold))
                }.take(2)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.8.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        CinarOliveSoft.copy(alpha = 0.62f),
                                        CinarChampagneGold.copy(alpha = 0.56f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xDC060806))
                            .padding(horizontal = 7.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        stripPairs.forEachIndexed { idx, (label, score, accent) ->
                            if (idx > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(2.5.dp)
                                        .clip(CircleShape)
                                        .background(CinarWarmStone.copy(alpha = 0.42f))
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = label,
                                    color = accent,
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.3.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = score,
                                    color = CinarPureWhite,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            } else if (!style.showTitleUnderPoster) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xDE070807),
                    border = BorderStroke(0.7.dp, CinarWarmStone.copy(alpha = 0.24f)),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = "${item.year}",
                        color = CinarWarmStone,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
        // Clean editorial footer OUTSIDE the artwork: Title + crisp Type • Year metadata
        if (style.showTitleUnderPoster) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isGlass || isMovieBox) 8.dp else 3.dp)
                    .padding(top = 7.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                val cardDisplaySettings = LocalCinarDisplaySettings.current
                val cardLogoUrl = item.titleLogoUrl
                val cardContext = LocalContext.current
                var cardLogoFailed by remember(cardLogoUrl) { mutableStateOf(false) }
                if (cardDisplaySettings.showTitleLogo && !cardLogoUrl.isNullOrBlank() && !cardLogoFailed && !isPolaroid) {
                    val logoRequest = remember(cardLogoUrl, cardContext) {
                        ImageRequest.Builder(cardContext)
                            .data(cardLogoUrl)
                            .crossfade(90)
                            .memoryCachePolicy(CachePolicy.ENABLED)
                            .diskCachePolicy(CachePolicy.ENABLED)
                            .build()
                    }
                    AsyncImage(
                        model = logoRequest,
                        contentDescription = item.title,
                        contentScale = ContentScale.Fit,
                        alignment = Alignment.CenterStart,
                        onError = { cardLogoFailed = true },
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .height(22.dp)
                    )
                } else {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isPolaroid) Color(0xFF161311) else if (isGlass || isMovieBox) CinarPureWhite else MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = item.type.label(isArabic),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isPolaroid) Color(0xFF282E24) else CinarOliveSoft,
                        maxLines = 1,
                        softWrap = false
                    )
                    if (item.year > 0) {
                        Box(
                            modifier = Modifier
                                .size(2.5.dp)
                                .clip(CircleShape)
                                .background((if (isPolaroid) Color(0xFF5D534B) else CinarWarmStone).copy(alpha = 0.5f))
                        )
                        Text(
                            text = "${item.year}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = if (isPolaroid) Color(0xFF5D534B) else CinarWarmStone,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

/**
 * Signature CINAR Top-10 Ranked Poster with soft Faded Olive + Warm Stone glow halo
 * behind sleek architectural rank numerals and unclipped title layout.
 */
@Composable
fun CinarTop10PosterCard(
    rank: Int,
    item: MediaItem,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val oliveGlow = Color(0xFF7B8772)
    val stoneGlow = Color(0xFFB0ACA0)

    Box(
        modifier = Modifier
            .width(196.dp),
        contentAlignment = Alignment.BottomEnd
    ) {
        // Multi-layered soft Faded Olive + Warm Stone aura behind rank numeral
        Box(
            modifier = Modifier
                .size(124.dp)
                .align(Alignment.BottomStart)
                .padding(bottom = 30.dp)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                oliveGlow.copy(alpha = 0.30f),
                                stoneGlow.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            center = Offset(center.x - size.width * 0.04f, center.y + size.height * 0.02f),
                            radius = size.maxDimension * 0.58f
                        )
                    )
                }
        )
        // Soft inner olive-stone tinted fill
        Text(
            text = rank.toString(),
            style = TextStyle(
                fontFamily = ReadexProFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 104.sp,
                color = oliveGlow.copy(alpha = 0.34f)
            ),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 40.dp)
                .offset(x = (-2).dp)
        )
        // Crisp Warm Ivory + Warm Stone + Faded Olive hairline contour
        Text(
            text = rank.toString(),
            style = TextStyle(
                fontFamily = ReadexProFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 104.sp,
                brush = Brush.verticalGradient(
                    listOf(
                        CinarPureWhite.copy(alpha = 0.96f),
                        stoneGlow.copy(alpha = 0.92f),
                        oliveGlow.copy(alpha = 0.90f)
                    )
                ),
                drawStyle = Stroke(width = 3.4f, join = StrokeJoin.Round)
            ),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 40.dp)
                .offset(x = (-2).dp)
        )
        CinarPosterCard(
            item = item,
            onClick = onClick,
            onLongClick = onLongClick,
            widthDp = 132.dp,
            modifier = Modifier.align(Alignment.TopEnd)
        )
    }
}

@Composable
fun CinarPersonCard(
    person: PersonCredit,
    onClick: () -> Unit,
    isFollowed: Boolean = false,
    onToggleFollow: (() -> Unit)? = null
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val interaction = remember { MutableInteractionSource() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .width(102.dp)
            .cinarPressScale(interaction, 0.94f)
            .clip(RoundedCornerShape(18.dp))
            .clickable(interactionSource = interaction, indication = LocalIndication.current, onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .border(
                    1.6.dp,
                    Brush.sweepGradient(listOf(accentPrimary, accentSecondary, CinarChampagneGold, accentPrimary)),
                    CircleShape
                )
                .padding(3.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (!person.profileUrl.isNullOrBlank()) {
                AsyncImage(
                    model = person.profileUrl,
                    contentDescription = person.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                )
            } else {
                Icon(Icons.Rounded.Person, contentDescription = null, tint = CinarChampagneGold)
            }
        }
        Text(
            text = person.name,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = person.roleLabel,
            fontSize = 9.sp,
            color = CinarChampagneGold.copy(alpha = 0.80f),
            maxLines = 1
        )
        if (onToggleFollow != null) {
            Surface(
                onClick = onToggleFollow,
                shape = RoundedCornerShape(50),
                color = if (isFollowed) CinarOliveDeep else Color(0xFF131713),
                border = BorderStroke(0.8.dp, if (isFollowed) CinarOliveSoft else Color.White.copy(alpha = 0.14f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(top = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 6.dp)
                ) {
                    Text(
                        text = if (isFollowed) CinarStrings.t("✓ متابَع", "✓ Following")
                        else CinarStrings.t("+ متابعة", "+ Follow"),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isFollowed) CinarChampagneGold else CinarPureWhite,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun CinarStudioTileCard(
    studio: StudioTile,
    onClick: () -> Unit,
    previewPosters: List<String> = emptyList()
) {
    val accent = Color(studio.accentHex)
    val interaction = remember { MutableInteractionSource() }
    val hasPosters = previewPosters.isNotEmpty()
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF0C0E0C),
        shadowElevation = 10.dp,
        border = BorderStroke(
            1.1.dp,
            Brush.linearGradient(
                listOf(
                    accent.copy(alpha = 0.56f),
                    Color(0xFF6E7866).copy(alpha = 0.36f),
                    CinarPureWhite.copy(alpha = 0.14f)
                )
            )
        ),
        modifier = Modifier
            .width(if (hasPosters) 244.dp else 188.dp)
            .height(if (hasPosters) 114.dp else 96.dp)
            .cinarPressScale(interaction, 0.95f)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Layered real poster thumbnails on the trailing side of the card (RTL-safe!)
            if (hasPosters) {
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy((-14).dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    previewPosters.take(3).forEachIndexed { idx, url ->
                        AsyncImage(
                            model = url,
                            contentDescription = "${studio.name} poster ${idx + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(52.dp)
                                .height(78.dp)
                                .graphicsLayer {
                                    rotationZ = when (idx) {
                                        0 -> if (isRtl) 6f else -6f
                                        1 -> 0f
                                        else -> if (isRtl) -6f else 6f
                                    }
                                    alpha = if (idx == 1) 0.98f else 0.84f
                                }
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    0.9.dp,
                                    Brush.verticalGradient(
                                        listOf(
                                            CinarPureWhite.copy(alpha = 0.34f),
                                            accent.copy(alpha = 0.28f)
                                        )
                                    ),
                                    RoundedCornerShape(10.dp)
                                )
                        )
                    }
                }
                // Scrim fades FROM the logo/start side TOWARD transparent over the poster fan
                val scrimColors = if (isRtl) {
                    listOf(
                        Color(0x180C0E0C),
                        Color(0x880C0E0C),
                        Color(0xEE0C0E0C)
                    )
                } else {
                    listOf(
                        Color(0xEE0C0E0C),
                        Color(0x880C0E0C),
                        Color(0x180C0E0C)
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.horizontalGradient(scrimColors))
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                listOf(accent.copy(alpha = 0.22f), Color.Transparent),
                                center = Offset(28f, 24f),
                                radius = 240f
                            )
                        )
                )
            }

            // Soft olive-stone aura behind the studio mark
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                accent.copy(alpha = 0.12f),
                                Color.Transparent,
                                Color(0xFF050605).copy(alpha = 0.28f)
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 13.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CinarStudioLogoMark(studio = studio, sizeDp = 44.dp)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = studio.name,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp,
                        color = CinarPureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = CinarStrings.t(studio.taglineAr, studio.taglineEn),
                        style = MaterialTheme.typography.labelSmall,
                        color = CinarPureWhite.copy(alpha = 0.84f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (hasPosters) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xAA171B16),
                            border = BorderStroke(0.6.dp, accent.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = if (studio.isAnimeStudio) {
                                    CinarStrings.t("أنمي مختار", "Curated Anime")
                                } else {
                                    CinarStrings.t("استكشف الأعمال", "Explore Hub")
                                },
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = CinarPureWhite,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CinarMultiRatingBar(
    rating: Double,
    modifier: Modifier = Modifier,
    style: PosterStyleSettings = LocalCinarPosterStyle.current,
    isAnime: Boolean = false
) {
    val yellowGlow = LocalCinarIconGlowYellow.current
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val imdbScore = String.format("%.1f", rating)
    val tmdbScore = "${(rating * 10).toInt().coerceIn(50, 99)}%"
    val rtScore = "${(rating * 9.8).toInt().coerceIn(55, 99)}%"
    val rtAudScore = "${(rating * 9.4).toInt().coerceIn(52, 98)}%"
    val lbScore = String.format("%.1f", (rating / 2.0).coerceIn(1.0, 5.0))
    val metaScore = "${(rating * 9.1).toInt().coerceIn(48, 97)}"
    val traktScore = "${(rating * 9.5).toInt().coerceIn(55, 99)}%"
    val malScore = String.format("%.2f", (rating * 0.99).coerceIn(5.0, 9.6))

    val activeTiles = buildList<Triple<String, String, Color>> {
        if (style.showImdbRating) add(Triple("IMDb", imdbScore, CinarPureWhite))
        if (style.showLetterboxdRating) add(Triple("LB", lbScore, accentPrimary))
        if (style.showRtCriticsRating) add(Triple("RT", rtScore, yellowGlow))
        if (style.showRtAudienceRating) add(Triple("RT Pop", rtAudScore, CinarChampagneGold))
        if (style.showMetacriticRating) add(Triple("MC", metaScore, CinarPureWhite))
        if (style.showTmdbRating) add(Triple("TMDB", tmdbScore, accentSecondary))
        if (style.showTraktRating) add(Triple("Trakt", traktScore, accentPrimary))
        if (isAnime && style.showMalRating) add(Triple("MAL", malScore, yellowGlow))
        if (isEmpty()) add(Triple("IMDb", imdbScore, CinarPureWhite))
    }

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        activeTiles.forEach { (source, value, accent) ->
            RatingMiniTile(
                source = source,
                value = value,
                glowAccent = accent,
                modifier = if (activeTiles.size <= 5) Modifier.weight(1f) else Modifier.width(84.dp)
            )
        }
    }
}

@Composable
private fun RatingMiniTile(
    source: String,
    value: String,
    glowAccent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0C0F0C),
        border = BorderStroke(1.dp, glowAccent.copy(alpha = 0.24f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, glowAccent.copy(alpha = 0.72f), Color.Transparent)
                        )
                    )
            )
            Column(
                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(source, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = glowAccent.copy(alpha = 0.92f), letterSpacing = 0.6.sp)
                Text(value, fontSize = 14.sp, fontWeight = FontWeight.Black, color = CinarPureWhite)
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    subtitle: String? = null
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(if (subtitle != null) 26.dp else 20.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.verticalGradient(listOf(accentPrimary, accentSecondary)))
        )
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (actionText != null && onActionClick != null) {
            val interaction = remember { MutableInteractionSource() }
            Surface(
                onClick = onActionClick,
                interactionSource = interaction,
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(0.85.dp, CinarPureWhite.copy(alpha = 0.16f)),
                modifier = Modifier
                    .height(48.dp)
                    .cinarPressScale(interaction, 0.95f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = actionText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    CinarGlowIcon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = accentPrimary,
                        iconSize = 16.dp
                    )
                }
            }
        }
    }
}

@Composable
fun CinarSmartEmptyState(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    icon: ImageVector = Icons.Rounded.BookmarkBorder,
    modifier: Modifier = Modifier
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    CinarLuxuryGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(28.dp),
        accentPrimary = accentPrimary,
        accentSecondary = accentSecondary
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                accentSecondary.copy(alpha = 0.24f),
                                accentPrimary.copy(alpha = 0.10f),
                                Color(0xFF101210)
                            )
                        )
                    )
                    .border(1.1.dp, CinarPureWhite.copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = CinarPureWhite, modifier = Modifier.size(32.dp))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(4.dp))
                CinarGradientButton(text = actionLabel, onClick = onAction, icon = Icons.Rounded.AutoAwesome)
            }
        }
    }
}

@Composable
fun CinarSmartErrorCard(
    message: String,
    suggestion: String = "",
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        color = CinarDanger.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, CinarDanger.copy(alpha = 0.48f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = CinarDanger)
                Text(
                    text = CinarStrings.t("تعذر إتمام الطلب", "Something went wrong"),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (suggestion.isNotBlank()) {
                Text(suggestion, style = MaterialTheme.typography.labelMedium, color = CinarChampagneGold)
            }
            if (onRetry != null) {
                Button(
                    onClick = onRetry,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CinarPureWhite, contentColor = Color(0xFF050605)),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(CinarStrings.t("إعادة المحاولة", "Retry"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
