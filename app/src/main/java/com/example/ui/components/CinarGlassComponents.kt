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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.Theaters
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Visibility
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.BackgroundTheme
import com.example.core.CinarStrings
import com.example.core.LocalIsArabic
import com.example.core.MediaItem
import com.example.core.PersonCredit
import com.example.core.PosterFrameStyle
import com.example.core.PosterStyleSettings
import com.example.core.StudioTile
import com.example.ui.theme.CinarBrightGold
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarCrimson
import com.example.ui.theme.CinarCrimsonGlow
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarRoyalGold
import com.example.ui.theme.CinarRoyalYellow
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary
import com.example.ui.theme.LocalCinarDisplaySettings
import com.example.ui.theme.LocalCinarEmojiGlowEnabled
import com.example.ui.theme.LocalCinarIconGlowCrimson
import com.example.ui.theme.LocalCinarIconGlowYellow
import com.example.ui.theme.LocalCinarPosterStyle
import com.example.ui.theme.LocalCinarReducedMotion
import com.example.ui.theme.SpaceGroteskFontFamily
import androidx.compose.ui.draw.drawBehind
import kotlinx.coroutines.delay
import java.io.File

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
            model = model,
            contentDescription = contentDescription,
            placeholder = if (LocalInspectionMode.current) painterResource(resolveAvatarDrawableRes(avatarResName)) else null,
            error = painterResource(resolveAvatarDrawableRes(avatarResName)),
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
    "🎮" -> Icons.Rounded.SportsEsports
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
    val crimson = LocalCinarIconGlowCrimson.current
    val yellow = LocalCinarIconGlowYellow.current
    val iconVector = remember(emoji) { resolveMonochromeGlyph(emoji) }
    val iconDp = remember(sizeSp) { (sizeSp + 2).coerceIn(12, 42).dp }
    val showHalo = glowEnabled && tint.luminance() > 0.45f
    Box(
        modifier = modifier
            .size(glowSizeDp)
            .drawBehind {
                if (showHalo) {
                    val r = size.minDimension * 0.64f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(crimson.copy(alpha = 0.25f * crimsonRatio + 0.10f), Color.Transparent),
                            center = Offset(center.x - r * 0.18f, center.y + r * 0.10f),
                            radius = r
                        ),
                        radius = r
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(yellow.copy(alpha = 0.23f * (1f - crimsonRatio) + 0.10f), Color.Transparent),
                            center = Offset(center.x + r * 0.18f, center.y - r * 0.12f),
                            radius = r
                        ),
                        radius = r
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
    contentScale: ContentScale = ContentScale.Crop
) {
    val model: Any = when {
        preferBackdrop && !item.backdropUrl.isNullOrBlank() -> item.backdropUrl
        preferBackdrop && item.localBackdropRes != null -> item.localBackdropRes
        !item.posterUrl.isNullOrBlank() -> item.posterUrl
        item.localBackdropRes != null -> item.localBackdropRes
        else -> R.drawable.img_hero_cosmos_1798629629456
    }
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(item.localBackdropRes ?: R.drawable.img_hero_cosmos_1798629629456)
    } else null

    var isLoading by remember(model) { mutableStateOf(model is String) }

    Box(modifier = modifier) {
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = painterResource(item.localBackdropRes ?: R.drawable.img_cinema_empty_1798629629943),
            contentScale = contentScale,
            onSuccess = { isLoading = false },
            onError = { isLoading = false },
            modifier = Modifier.fillMaxSize()
        )
        AnimatedVisibility(
            visible = isLoading && !LocalInspectionMode.current,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(320))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .cinarShimmerSweep(alpha = 0.14f)
            )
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
    val reducedMotion = LocalCinarReducedMotion.current
    val displaySettings = LocalCinarDisplaySettings.current
    val isMonochromeNoir = displaySettings.backgroundTheme == BackgroundTheme.MONOCHROME_NOIR
    val animPrimary by animateColorAsState(accentPrimary, tween(450), label = "amb_primary")
    val animSecondary by animateColorAsState(accentSecondary, tween(450), label = "amb_secondary")

    val drift = if (reducedMotion) {
        0.5f
    } else {
        val infinite = rememberInfiniteTransition(label = "ambient_breathe")
        val value by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "halo_drift"
        )
        value
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (isMonochromeNoir) {
            // Pure Black & White Editorial Depth — soft silver mist + microscopic dual corner aura
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.06f + 0.02f * drift), Color.Transparent),
                            center = Offset(140f + 120f * drift, 80f + 70f * drift),
                            radius = 780f
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.04f), Color.Transparent),
                            center = Offset(920f - 100f * drift, 620f),
                            radius = 680f
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                animPrimary.copy(alpha = 0.28f + 0.08f * drift),
                                animPrimary.copy(alpha = 0.09f),
                                Color.Transparent
                            ),
                            center = Offset(120f + 160f * drift, 70f + 90f * drift),
                            radius = 960f + 110f * drift
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                animSecondary.copy(alpha = 0.26f + 0.07f * (1f - drift)),
                                animSecondary.copy(alpha = 0.08f),
                                Color.Transparent
                            ),
                            center = Offset(980f - 160f * drift, 480f - 90f * drift),
                            radius = 860f + 90f * (1f - drift)
                        )
                    )
            )
        }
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
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 460f),
        label = "press_scale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Delicate metallic champagne sheen sweep across premium surfaces & CTAs.
 */
fun Modifier.cinarShimmerSweep(
    enabled: Boolean = true,
    alpha: Float = 0.11f,
    durationMillis: Int = 3400
): Modifier = composed {
    val reducedMotion = LocalCinarReducedMotion.current
    if (!enabled || reducedMotion) return@composed this

    val infinite = rememberInfiniteTransition(label = "luxury_sheen")
    val progress by infinite.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sheen_progress"
    )
    this.drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height
        if (w > 0f && h > 0f) {
            val startX = w * progress - w * 0.35f
            val endX = startX + w * 0.55f
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        CinarChampagneGold.copy(alpha = alpha),
                        Color.White.copy(alpha = alpha * 0.8f),
                        Color.Transparent
                    ),
                    start = Offset(startX, 0f),
                    end = Offset(endX, h)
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
@Composable
fun CinarLuxuryGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    onClick: (() -> Unit)? = null,
    accentPrimary: Color = LocalCinarAccentPrimary.current,
    accentSecondary: Color = LocalCinarAccentSecondary.current,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.90f),
    content: @Composable ColumnScope.() -> Unit
) {
    val isMono = LocalCinarDisplaySettings.current.backgroundTheme == BackgroundTheme.MONOCHROME_NOIR
    val borderBrush = if (isMono) {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.32f),
                Color.White.copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.22f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                accentPrimary.copy(alpha = 0.54f),
                CinarChampagneGold.copy(alpha = 0.22f),
                accentSecondary.copy(alpha = 0.40f)
            )
        )
    }
    if (onClick != null) {
        val interaction = remember { MutableInteractionSource() }
        Surface(
            onClick = onClick,
            interactionSource = interaction,
            shape = shape,
            color = containerColor,
            border = BorderStroke(1.1.dp, borderBrush),
            shadowElevation = 12.dp,
            modifier = modifier.cinarPressScale(interaction, 0.985f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.06f),
                                accentPrimary.copy(alpha = 0.02f),
                                Color.Transparent
                            )
                        )
                    ),
                content = content
            )
        }
    } else {
        Surface(
            shape = shape,
            color = containerColor,
            border = BorderStroke(1.1.dp, borderBrush),
            shadowElevation = 10.dp,
            modifier = modifier
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.06f),
                                accentPrimary.copy(alpha = 0.02f),
                                Color.Transparent
                            )
                        )
                    ),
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
        color = Color(0xEB050507),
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
    accent: Color? = null
) {
    val isMono = LocalCinarDisplaySettings.current.backgroundTheme == BackgroundTheme.MONOCHROME_NOIR
    val pillColor = when {
        accent != null -> accent.copy(alpha = 0.16f)
        isMono -> Color(0xFF141418)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
    }
    val borderColor = when {
        accent != null -> accent.copy(alpha = 0.50f)
        isMono -> Color.White.copy(alpha = 0.24f)
        else -> LocalCinarAccentPrimary.current.copy(alpha = 0.22f)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = pillColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = accent ?: Color.White,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
        )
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
    val isMono = LocalCinarDisplaySettings.current.backgroundTheme == BackgroundTheme.MONOCHROME_NOIR &&
        accentPrimary.luminance() > 0.90f
    val gradient = if (isMono) {
        Brush.horizontalGradient(listOf(Color.White, Color(0xFFEEEEF2)))
    } else {
        val midTone = lerp(accentSecondary, accentPrimary, 0.45f)
        Brush.horizontalGradient(listOf(accentSecondary, midTone, accentPrimary))
    }
    val contentColor = if (isMono || (accentPrimary.luminance() > 0.55f && accentSecondary.luminance() > 0.55f)) {
        Color(0xFF050507)
    } else {
        Color.White
    }
    val interaction = remember { MutableInteractionSource() }

    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        shadowElevation = if (enabled) 10.dp else 0.dp,
        border = if (enabled) BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)) else null,
        modifier = modifier
            .height(50.dp)
            .cinarPressScale(interaction, 0.96f)
            .clip(RoundedCornerShape(50))
            .background(if (enabled) gradient else Brush.horizontalGradient(listOf(Color(0xFF222228), Color(0xFF17171B))))
            .then(if (enabled) Modifier.cinarShimmerSweep(alpha = 0.14f, durationMillis = 3600) else Modifier)
            .then(if (tag.isNotBlank()) Modifier.testTag(tag) else Modifier)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                CinarGlowIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isMono) Color(0xFF050507) else contentColor,
                    iconSize = 20.dp
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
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
        isPolaroid -> Color(0xFFF6F6F9)
        isMovieBox -> Color(0xFF0E0E12)
        else -> Color.Transparent
    }
    val outerBorder = when {
        isGlass && isMono -> BorderStroke(
            1.1.dp,
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.36f),
                    Color.White.copy(alpha = 0.14f),
                    Color.White.copy(alpha = 0.08f)
                )
            )
        )
        isGlass -> BorderStroke(
            1.15.dp,
            Brush.verticalGradient(
                listOf(
                    accentPrimary.copy(alpha = 0.52f),
                    accentSecondary.copy(alpha = 0.25f),
                    Color.White.copy(alpha = 0.08f)
                )
            )
        )
        isMovieBox -> BorderStroke(1.2.dp, if (isMono) Color.White.copy(alpha = 0.32f) else accentPrimary.copy(alpha = 0.35f))
        isPolaroid -> BorderStroke(1.dp, Color.White.copy(alpha = 0.38f))
        else -> null
    }

    Column(
        modifier = modifier
            .width(resolvedWidth)
            .cinarPressScale(interaction, 0.955f)
            .clip(outerShape)
            .background(containerBg)
            .then(if (outerBorder != null) Modifier.border(outerBorder, outerShape) else Modifier)
            .then(clickModifier)
            .then(
                when {
                    isPolaroid -> Modifier.padding(start = 7.dp, end = 7.dp, top = 7.dp, bottom = 10.dp)
                    isMovieBox -> Modifier.padding(bottom = 8.dp)
                    else -> Modifier
                }
            )
    ) {
        if (isMovieBox) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .background(Brush.horizontalGradient(listOf(accentSecondary.copy(alpha = 0.92f), accentPrimary.copy(alpha = 0.95f)))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (item.type == com.example.core.MediaType.MOVIE) "CINAR 4K UHD" else "SERIES EDITION",
                    fontSize = 7.sp,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspect)
                .clip(RoundedCornerShape(if (isPolaroid || isMovieBox) 4.dp else corner))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            CinarArtworkImage(
                item = item,
                preferBackdrop = style.landscapeMode,
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle top specular highlight for glass feel
            if (isGlass) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(26.dp)
                        .align(Alignment.TopCenter)
                        .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.14f), Color.Transparent)))
                )
            }
            if (style.frameStyle != PosterFrameStyle.CLEAN) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .align(Alignment.BottomCenter)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xD8040306))))
                )
            }
            if (style.showRatingsOnPoster) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(7.dp)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xD9070508),
                        border = BorderStroke(0.8.dp, accentPrimary.copy(alpha = 0.62f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = CinarBrightGold,
                                modifier = Modifier.size(10.dp)
                            )
                            Text(
                                text = String.format("%.1f", item.rating),
                                color = CinarChampagneGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    if (showMatchBadge && item.matchPercent > 0) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = accentSecondary.copy(alpha = 0.92f),
                            border = BorderStroke(0.6.dp, CinarChampagneGold.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "${item.matchPercent}%",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
            if (item.isPlayableBuiltIn) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accentPrimary.copy(alpha = 0.96f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(7.dp)
                ) {
                    Text(
                        text = if (isArabic) "فوري" else "PLAY",
                        color = if (accentPrimary.luminance() > 0.42f) Color(0xFF140C00) else Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }
        if (style.showTitleUnderPoster) {
            Spacer(Modifier.height(if (isPolaroid) 6.dp else 7.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = if (isPolaroid) Color(0xFF161311) else MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = if (isMovieBox) 8.dp else 2.dp)
            )
            Text(
                text = "${item.year} • ${item.type.label(isArabic)}",
                style = MaterialTheme.typography.labelSmall,
                color = if (isPolaroid) Color(0xFF5D534B) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = if (isMovieBox) 8.dp else 2.dp)
            )
        }
    }
}

/**
 * Signature CINAR Top-10 Ranked Poster with sculpted metallic gold/jewel numeral & soft ambient halo.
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
    Box(
        modifier = Modifier
            .width(176.dp)
            .height(220.dp),
        contentAlignment = Alignment.BottomEnd
    ) {
        // Subtle glow behind rank number
        Box(
            modifier = Modifier
                .size(86.dp)
                .align(Alignment.BottomStart)
                .offset(x = 0.dp, y = (-4).dp)
                .background(
                    Brush.radialGradient(
                        listOf(accentPrimary.copy(alpha = 0.20f), Color.Transparent)
                    )
                )
        )
        // Soft inner translucent fill
        Text(
            text = rank.toString(),
            style = TextStyle(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 112.sp,
                color = Color.White.copy(alpha = 0.12f)
            ),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-2).dp, y = 10.dp)
        )
        // Crisp metallic monochrome outline
        Text(
            text = rank.toString(),
            style = TextStyle(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 112.sp,
                brush = Brush.verticalGradient(listOf(Color.White, Color(0xFF9C9CA8))),
                drawStyle = Stroke(width = 5.5f, join = StrokeJoin.Round)
            ),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-2).dp, y = 10.dp)
        )
        CinarPosterCard(
            item = item,
            onClick = onClick,
            onLongClick = onLongClick,
            widthDp = 128.dp,
            modifier = Modifier.align(Alignment.TopEnd)
        )
    }
}

@Composable
fun CinarPersonCard(
    person: PersonCredit,
    onClick: () -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val interaction = remember { MutableInteractionSource() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .width(96.dp)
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
    }
}

@Composable
fun CinarStudioTileCard(
    studio: StudioTile,
    onClick: () -> Unit
) {
    val accent = Color(studio.accentHex)
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.90f),
        shadowElevation = 8.dp,
        border = BorderStroke(
            1.1.dp,
            Brush.linearGradient(listOf(accent.copy(alpha = 0.68f), Color.White.copy(alpha = 0.10f)))
        ),
        modifier = Modifier
            .width(158.dp)
            .height(94.dp)
            .cinarPressScale(interaction, 0.955f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(accent.copy(alpha = 0.25f), Color.Transparent),
                        center = Offset(40f, 30f),
                        radius = 220f
                    )
                )
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.align(Alignment.CenterStart),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = studio.name,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = CinarStrings.t(studio.taglineAr, studio.taglineEn),
                    style = MaterialTheme.typography.labelSmall,
                    color = accent.copy(alpha = 0.95f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun CinarMultiRatingBar(rating: Double, modifier: Modifier = Modifier) {
    val yellowGlow = LocalCinarIconGlowYellow.current
    val crimsonGlow = LocalCinarIconGlowCrimson.current
    val imdbScore = String.format("%.1f", rating)
    val rtScore = "${(rating * 9.8).toInt().coerceIn(55, 99)}%"
    val lbScore = String.format("%.1f", (rating / 2.0).coerceIn(1.0, 5.0))
    val metaScore = "${(rating * 9.1).toInt().coerceIn(48, 97)}"
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RatingMiniTile("IMDb", "⭐", imdbScore, yellowGlow, Modifier.weight(1f))
        RatingMiniTile("TMDB", "✨", "${(rating * 10).toInt()}%", CinarPureWhite, Modifier.weight(1f))
        RatingMiniTile("RT", "🍅", rtScore, crimsonGlow, Modifier.weight(1f))
        RatingMiniTile("LB", "🎞️", lbScore, yellowGlow, Modifier.weight(1f))
        RatingMiniTile("MC", "🏆", metaScore, CinarPureWhite, Modifier.weight(1f))
    }
}

@Composable
private fun RatingMiniTile(
    source: String,
    emoji: String,
    value: String,
    glowAccent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                CinarGlowEmoji(emoji = emoji, sizeSp = 10, glowSizeDp = 16.dp)
                Text(source, fontSize = 9.sp, fontWeight = FontWeight.Black, color = glowAccent)
            }
            Text(value, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val yellow = LocalCinarIconGlowYellow.current
    val crimson = LocalCinarIconGlowCrimson.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .width(3.5.dp)
                .height(20.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.verticalGradient(listOf(Color.White, crimson, yellow)))
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (actionText != null && onActionClick != null) {
            val interaction = remember { MutableInteractionSource() }
            Surface(
                onClick = onActionClick,
                interactionSource = interaction,
                shape = RoundedCornerShape(50),
                color = Color(0xFF141418),
                border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.28f)),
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
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    CinarGlowIcon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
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
            AsyncImage(
                model = R.drawable.img_cinema_empty_1798629629943,
                contentDescription = title,
                placeholder = if (LocalInspectionMode.current) painterResource(R.drawable.img_cinema_empty_1798629629943) else null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
            Icon(icon, contentDescription = null, tint = accentPrimary, modifier = Modifier.size(32.dp))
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
        color = CinarCrimson.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, CinarCrimson.copy(alpha = 0.48f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = CinarCrimsonGlow)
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
                    colors = ButtonDefaults.buttonColors(containerColor = CinarCrimson),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(CinarStrings.t("إعادة المحاولة", "Retry"))
                }
            }
        }
    }
}
