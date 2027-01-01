package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.CinarStrings
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveMuted
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.CinarWarmStone
import com.example.ui.theme.LocalCinarReducedMotion
import kotlinx.coroutines.delay

/**
 * Lightweight poster preview entry consumed by the interactive tutorial simulators.
 */
data class GuidePosterSample(
    val id: String,
    val title: String,
    val tag: String,
    val rating: String,
    val imageUrl: String
)

/**
 * Pulsing glowing spotlight bounding box highlighting interactive UI elements inside CINAR Academy.
 */
@Composable
fun CinarSpotlightTargetBox(
    label: String,
    completed: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val reducedMotion = LocalCinarReducedMotion.current
    val effectiveAlpha by animateFloatAsState(
        targetValue = if (completed) 0.92f else 0.76f,
        animationSpec = tween(durationMillis = if (reducedMotion) 80 else 260, easing = FastOutSlowInEasing),
        label = "spotlight_alpha"
    )
    val borderColor = if (completed) CinarSuccess else CinarOliveSoft

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (completed) CinarSuccess.copy(alpha = 0.06f) else CinarOliveSoft.copy(alpha = 0.07f)
            )
            .border(
                width = 1.6.dp,
                brush = Brush.linearGradient(
                    listOf(
                        borderColor.copy(alpha = effectiveAlpha),
                        CinarChampagneGold.copy(alpha = effectiveAlpha * 0.72f),
                        borderColor.copy(alpha = effectiveAlpha)
                    )
                ),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (completed) CinarSuccess else CinarChampagneGold)
                )
                Text(
                    text = label,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (completed) CinarSuccess else CinarChampagneGold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (completed) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CinarSuccess.copy(alpha = 0.14f),
                    border = BorderStroke(0.8.dp, CinarSuccess.copy(alpha = 0.50f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CinarSuccess, modifier = Modifier.size(13.dp))
                        Text(
                            text = CinarStrings.t("تم الإتقان", "Mastered"),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = CinarSuccess,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
        content()
    }
}

/**
 * Dispatches to the matching live animated mini-CINAR simulator for each onboarding & academy lesson.
 */
@Composable
fun CinarGuideSimulatorStage(
    lessonId: String,
    isArabic: Boolean,
    posters: List<GuidePosterSample>,
    modifier: Modifier = Modifier,
    onTaskCompleted: (String) -> Unit = {}
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF070807),
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(
                    CinarOliveSoft.copy(alpha = 0.50f),
                    CinarWarmStone.copy(alpha = 0.22f),
                    CinarOliveMuted.copy(alpha = 0.40f)
                )
            )
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF090B09))
                .padding(12.dp)
        ) {
            when (lessonId) {
                "navigate" -> GuideNavSimulator(
                    isArabic = isArabic,
                    onInteracted = { onTaskCompleted("navigate") }
                )
                "scroll_lists" -> GuideCarouselSimulator(
                    isArabic = isArabic,
                    posters = posters,
                    onInteracted = { onTaskCompleted("scroll_lists") }
                )
                "enter_movie" -> GuideMovieEntrySimulator(
                    isArabic = isArabic,
                    sample = posters.firstOrNull(),
                    onInteracted = { onTaskCompleted("enter_movie") }
                )
                "trailers" -> GuideTrailerSimulator(
                    isArabic = isArabic,
                    sample = posters.getOrNull(1) ?: posters.firstOrNull(),
                    onInteracted = { onTaskCompleted("trailers") }
                )
                "volume_ai" -> GuideVolumeAndAiSimulator(
                    isArabic = isArabic,
                    onInteracted = { onTaskCompleted("volume_ai") }
                )
                "player" -> GuideAddonsSimulator(
                    isArabic = isArabic,
                    onInteracted = { onTaskCompleted("player") }
                )
                "style" -> GuideStyleSimulator(
                    isArabic = isArabic,
                    sample = posters.firstOrNull(),
                    onInteracted = { onTaskCompleted("style") }
                )
                else -> GuideNavSimulator(isArabic = isArabic, onInteracted = { onTaskCompleted(lessonId) })
            }
        }
    }
}

/**
 * 1) Shows users how to move across screens & swipe tabs with a live sliding bottom nav bar.
 */
@Composable
private fun GuideNavSimulator(
    isArabic: Boolean,
    onInteracted: () -> Unit = {}
) {
    val reducedMotion = LocalCinarReducedMotion.current
    val tabs = remember(isArabic) {
        listOf(
            Triple(Icons.Rounded.Home, if (isArabic) "الرئيسية" else "Home", if (isArabic) "أحدث الأفلام والبانر الرئيسي والتصنيفات" else "Hero spotlight, carousels & quick filters"),
            Triple(Icons.Rounded.AutoAwesome, if (isArabic) "مزاجك" else "Mood", if (isArabic) "ترشيحات ذكية حسب حالتك + استوديو AI" else "Mood-based picks & smart AI Studio"),
            Triple(Icons.Rounded.Search, if (isArabic) "بحث" else "Search", if (isArabic) "ابحث باسم الفيلم أو الممثل أو مشهد" else "Search by title, actor, or scene clue"),
            Triple(Icons.Rounded.Bookmark, if (isArabic) "مكتبتي" else "Library", if (isArabic) "قائمتك الخاصة والمفضلة وتقدم المشاهدة" else "Saved lists, favorites & watch history"),
            Triple(Icons.Rounded.Settings, if (isArabic) "ضبط" else "Setup", if (isArabic) "الإضافات والترجمة والخطوط والألوان" else "Addons, subtitles, fonts & themes")
        )
    }
    var activeTab by remember { mutableIntStateOf(0) }
    var autoPlaying by remember { mutableStateOf(true) }
    var tapsCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(autoPlaying, reducedMotion) {
        if (autoPlaying && !reducedMotion) {
            while (true) {
                delay(1800)
                activeTab = (activeTab + 1) % tabs.size
            }
        }
    }

    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val density = LocalDensity.current

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Mini screen preview card reflecting active tab
        AnimatedContent(
            targetState = activeTab,
            transitionSpec = {
                (fadeIn(tween(200)) + scaleIn(tween(200), initialScale = 0.96f)) togetherWith fadeOut(tween(120))
            },
            label = "guide_nav_screen"
        ) { idx ->
            val (icon, title, desc) = tabs[idx]
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF141813),
                border = BorderStroke(0.8.dp, CinarOliveSoft.copy(alpha = 0.34f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = CinarOliveMuted.copy(alpha = 0.28f),
                        border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.65f)),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(icon, contentDescription = null, tint = CinarPureWhite, modifier = Modifier.size(18.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = CinarPureWhite)
                        Text(desc, style = MaterialTheme.typography.labelSmall, color = CinarWarmStone, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        CinarSpotlightTargetBox(
            label = if (isArabic) "مربع تفاعلي: اضغط أي تبويب بالأسفل للتنقل" else "Interactive Box: Tap any tab below to move",
            completed = tapsCount >= 2
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF060706))
                    .border(1.dp, CinarOliveSoft.copy(alpha = 0.38f), RoundedCornerShape(22.dp))
                    .padding(4.dp)
            ) {
                val slotW = maxWidth / tabs.size
                val slotPx = with(density) { slotW.toPx() }
                val animPos by animateFloatAsState(
                    targetValue = activeTab.toFloat(),
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                    label = "mini_nav_pos"
                )
                val dir = if (isRtl) -1f else 1f

                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(slotW)
                        .height(48.dp)
                        .graphicsLayer { translationX = dir * slotPx * animPos }
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF2B3327), Color(0xFF1A2018))))
                        .border(1.dp, CinarOliveSoft.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                )

                Row(modifier = Modifier.fillMaxWidth()) {
                    tabs.forEachIndexed { i, (icon, label, _) ->
                        val selected = i == activeTab
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    autoPlaying = false
                                    activeTab = i
                                    tapsCount += 1
                                    if (tapsCount >= 2) onInteracted()
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                icon,
                                contentDescription = label,
                                tint = if (selected) CinarPureWhite else CinarWarmStone.copy(alpha = 0.65f),
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = label,
                                fontSize = 9.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) CinarPureWhite else CinarWarmStone.copy(alpha = 0.65f),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 2) Shows users how to scroll/rotate through horizontal movie & studio carousels.
 */
@Composable
private fun GuideCarouselSimulator(
    isArabic: Boolean,
    posters: List<GuidePosterSample>,
    onInteracted: () -> Unit = {}
) {
    var focusIndex by remember { mutableIntStateOf(1) }
    var flipsCount by remember { mutableIntStateOf(0) }
    val displayCount = 5
    val slots = remember(posters) {
        if (posters.isEmpty()) List<GuidePosterSample?>(displayCount) { null }
        else List(displayCount) { idx -> posters[idx % posters.size] }
    }

    val reducedMotion = LocalCinarReducedMotion.current
    val glideOffset by animateFloatAsState(
        targetValue = (focusIndex - 2) * -36f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        label = "guide_carousel_shift"
    )

    val fingerShift = if (reducedMotion) {
        0f
    } else {
        val inf = rememberInfiniteTransition(label = "guide_swipe_hint")
        val v by inf.animateFloat(
            initialValue = -14f,
            targetValue = 14f,
            animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "finger_slide"
        )
        v
    }

    CinarSpotlightTargetBox(
        label = if (isArabic) "مربع تفاعلي: لف القائمة مرتين لفتح الخطوة التالية" else "Interactive Box: Flip twice to unlock Next",
        completed = flipsCount >= 2
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = CinarOliveSoft, modifier = Modifier.size(16.dp))
                    Text(
                        text = if (isArabic) "اضغط البوستر أو أزرار اللف:" else "Tap a poster or flip buttons:",
                        style = MaterialTheme.typography.labelSmall,
                        color = CinarPureWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${focusIndex + 1}/$displayCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = CinarWarmStone
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
                    .clipToBounds(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.graphicsLayer {
                        translationX = glideOffset
                    }
                ) {
                    slots.forEachIndexed { i, sample ->
                        val dist = kotlin.math.abs(i - focusIndex)
                        val isCenter = i == focusIndex
                        val scale by animateFloatAsState(
                            targetValue = when (dist) {
                                0 -> 1.06f
                                1 -> 0.88f
                                else -> 0.78f
                            },
                            animationSpec = spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessMediumLow),
                            label = "guide_card_scale_$i"
                        )
                        val tilt = ((i - focusIndex) * 4f).coerceIn(-8f, 8f)
                        Box(
                            modifier = Modifier
                                .width(76.dp)
                                .aspectRatio(0.68f)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    rotationZ = tilt
                                    alpha = if (dist == 0) 1f else if (dist == 1) 0.76f else 0.48f
                                }
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF141813))
                                .border(
                                    if (isCenter) 1.5.dp else 0.8.dp,
                                    if (isCenter) CinarOliveSoft else CinarWarmStone.copy(alpha = 0.25f),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    focusIndex = i
                                    flipsCount += 1
                                    if (flipsCount >= 2) onInteracted()
                                }
                        ) {
                            if (sample != null) {
                                AsyncImage(
                                    model = sample.imageUrl,
                                    contentDescription = sample.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Brush.verticalGradient(listOf(Color(0xFF181D16), Color(0xFF0B0D0B)))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Movie, contentDescription = null, tint = CinarOliveSoft.copy(alpha = 0.4f), modifier = Modifier.size(22.dp))
                                }
                            }
                            if (isCenter && sample != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))))
                                )
                                Text(
                                    text = sample.title,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CinarPureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(6.dp)
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = {
                        focusIndex = (focusIndex - 1 + displayCount) % displayCount
                        flipsCount += 1
                        if (flipsCount >= 2) onInteracted()
                    },
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF1C231A),
                    border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.55f)),
                    modifier = Modifier.height(48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = CinarPureWhite, modifier = Modifier.size(16.dp))
                        Text(if (isArabic) "السابق" else "Prev", style = MaterialTheme.typography.labelSmall, color = CinarPureWhite, fontWeight = FontWeight.Bold)
                    }
                }

                Icon(
                    imageVector = Icons.Rounded.Swipe,
                    contentDescription = null,
                    tint = CinarOliveSoft,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer {
                            if (!reducedMotion) translationX = fingerShift
                        }
                )

                Surface(
                    onClick = {
                        focusIndex = (focusIndex + 1) % displayCount
                        flipsCount += 1
                        if (flipsCount >= 2) onInteracted()
                    },
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF1C231A),
                    border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.55f)),
                    modifier = Modifier.height(48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(if (isArabic) "لف القائمة" else "Next", style = MaterialTheme.typography.labelSmall, color = CinarPureWhite, fontWeight = FontWeight.Bold)
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = CinarPureWhite, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

/**
 * 3) Interactive visual guide highlighting Movie Title + Tap (open details) vs Long-Press (quick save).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GuideMovieEntrySimulator(
    isArabic: Boolean,
    sample: GuidePosterSample?,
    onInteracted: () -> Unit = {}
) {
    val movieTitle = sample?.title?.takeIf { it.isNotBlank() } ?: if (isArabic) "أوبنهايمر" else "Oppenheimer"
    val movieRating = sample?.rating?.takeIf { it.isNotBlank() } ?: "8.8"
    var mode by remember { mutableIntStateOf(0) } // 0 = Tap Details, 1 = Long-Press Quick Save
    var triedTap by remember { mutableStateOf(false) }
    var triedHold by remember { mutableStateOf(false) }
    val reducedMotion = LocalCinarReducedMotion.current
    val pulse = if (reducedMotion) {
        1.0f
    } else {
        val inf = rememberInfiniteTransition(label = "guide_tap_pulse")
        val v by inf.animateFloat(
            initialValue = 0.88f,
            targetValue = 1.22f,
            animationSpec = infiniteRepeatable(tween(1050, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "pulse_ring"
        )
        v
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Mode switcher: Tap vs Long-Press
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                0 to (if (isArabic) "ضغطة • دخول للفيلم" else "Tap • Open Movie"),
                1 to (if (isArabic) "ضغطة مطوّلة • حفظ" else "Hold • Quick Save")
            ).forEach { (id, label) ->
                val active = mode == id
                Surface(
                    onClick = {
                        mode = id
                        if (id == 0) triedTap = true else triedHold = true
                        onInteracted()
                    },
                    shape = RoundedCornerShape(50),
                    color = if (active) Color(0xFF232B20) else Color(0xFF141714),
                    border = BorderStroke(0.9.dp, if (active) CinarOliveSoft else CinarWarmStone.copy(alpha = 0.25f)),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Text(label, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = if (active) CinarPureWhite else CinarWarmStone, maxLines = 1)
                    }
                }
            }
        }

        CinarSpotlightTargetBox(
            label = if (isArabic) "مربع مضيء: اسم الفيلم «$movieTitle» — اضغط عليه أو اثبت إصبعك!" else "Spotlight: Title \"$movieTitle\" — Tap or Hold!",
            completed = triedTap || triedHold
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Interactive Mini Poster with Explicit Highlighted Title Bar & Pulsing Touch Ring
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(80.dp)
                            .aspectRatio(0.68f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF141813))
                            .border(1.4.dp, CinarChampagneGold.copy(alpha = 0.85f), RoundedCornerShape(14.dp))
                            .combinedClickable(
                                onClick = {
                                    mode = 0
                                    triedTap = true
                                    onInteracted()
                                },
                                onLongClick = {
                                    mode = 1
                                    triedHold = true
                                    onInteracted()
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (sample != null) {
                            AsyncImage(
                                model = sample.imageUrl,
                                contentDescription = movieTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .scale(pulse)
                                .clip(CircleShape)
                                .background(CinarOliveSoft.copy(alpha = 0.30f))
                                .border(1.4.dp, CinarPureWhite, CircleShape)
                        )
                        Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = CinarPureWhite, modifier = Modifier.size(18.dp))
                    }

                    // Highlighted Movie Title + Rating Box right under poster!
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF192017),
                        border = BorderStroke(1.1.dp, CinarOliveSoft.copy(alpha = 0.85f)),
                        modifier = Modifier.width(86.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = movieTitle,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = CinarPureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "★ $movieRating",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = CinarChampagneGold
                            )
                        }
                    }
                }

                // Resulting mini screen preview
                AnimatedContent(
                    targetState = mode,
                    transitionSpec = { (fadeIn(tween(200)) + scaleIn(tween(200), initialScale = 0.96f)) togetherWith fadeOut(tween(120)) },
                    modifier = Modifier.weight(1f),
                    label = "guide_entry_result"
                ) { currentMode ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF141813),
                        border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.36f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (currentMode == 0) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Info, contentDescription = null, tint = CinarOliveSoft, modifier = Modifier.size(15.dp))
                                    Text(
                                        if (isArabic) "دخلت لصفحة «$movieTitle»!" else "Opened \"$movieTitle\" Details!",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = CinarPureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = if (isArabic) "هذا اسم الفيلم أسفل البوستر. بضغطة واحدة تقرأ القصة والتقييم وتشغّل المصادر العربية." else "The title sits below each poster. One tap opens synopsis, episodes & streams.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CinarWarmStone,
                                    lineHeight = 16.sp
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    CinarMetaPill("★ $movieRating", accent = CinarChampagneGold, onArtwork = true)
                                    CinarMetaPill(if (isArabic) "شاهد الآن" else "Watch", accent = CinarOliveSoft, onArtwork = true)
                                }
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = CinarChampagneGold, modifier = Modifier.size(15.dp))
                                    Text(if (isArabic) "قائمة الحفظ السريع" else "Quick-Action Sheet", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = CinarPureWhite)
                                }
                                Text(
                                    text = if (isArabic) "تضغط مطوّلاً على أي بوستر لتحفظه في المفضلة أو قائمتك فوراً دون دخول الصفحة!" else "Hold any poster to favorite, watchlist, or play without leaving the feed!",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CinarWarmStone,
                                    lineHeight = 16.sp
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = CinarPureWhite, modifier = Modifier.size(16.dp))
                                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = CinarOliveSoft, modifier = Modifier.size(16.dp))
                                    Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = CinarChampagneGold, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 4) Highlights BOTH Official Trailers AND Organized Arabic Torrent/Debrid Stream Cards.
 */
@Composable
private fun GuideTrailerSimulator(
    isArabic: Boolean,
    sample: GuidePosterSample?,
    onInteracted: () -> Unit = {}
) {
    var playingDemo by remember { mutableStateOf(false) }
    var selectedSourceDemo by remember { mutableIntStateOf(-1) }
    val reducedMotion = LocalCinarReducedMotion.current
    val ringScale = if (reducedMotion) {
        1.05f
    } else {
        val inf = rememberInfiniteTransition(label = "trailer_ring")
        val v by inf.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.26f,
            animationSpec = infiniteRepeatable(tween(950, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "trailer_halo"
        )
        v
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CinarSpotlightTargetBox(
            label = if (isArabic) "مربع مضيء: جرّب زر الإعلان ثم اختر سيرفر بث عربي" else "Spotlight: Try Trailer & inspect an Arabic Stream",
            completed = playingDemo || selectedSourceDemo >= 0
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(114.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF10130F))
                        .border(1.dp, CinarOliveSoft.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                ) {
                    if (sample != null) {
                        AsyncImage(
                            model = sample.imageUrl,
                            contentDescription = sample.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.25f), Color(0xEC060706))))
                    )

                    if (playingDemo) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xEB070907))
                                .clickable { playingDemo = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CinarSuccess, modifier = Modifier.size(28.dp))
                                Text(
                                    text = if (isArabic) "يعمل الإعلان الرسمي داخل سينار!" else "Official trailer plays right inside CINAR!",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = CinarPureWhite
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .scale(ringScale)
                                        .clip(CircleShape)
                                        .background(CinarOliveSoft.copy(alpha = 0.30f))
                                        .border(1.5.dp, CinarChampagneGold, CircleShape)
                                )
                                Surface(
                                    onClick = {
                                        playingDemo = true
                                        onInteracted()
                                    },
                                    shape = CircleShape,
                                    color = Color(0xE60B0D0B),
                                    border = BorderStroke(1.4.dp, CinarChampagneGold),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = CinarChampagneGold, modifier = Modifier.size(24.dp))
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isArabic) "← اضغط لمشاهدة الإعلان الرسمي" else "← Tap to preview Trailer",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CinarChampagneGold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = sample?.title ?: if (isArabic) "صفحة العمل والبانر الرئيسي" else "Hero Banner & Details",
                                    fontSize = 9.5.sp,
                                    color = CinarPureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Organized Arabic Stream & Torrent Server Preview
                val demoStreams = listOf(
                    Triple(
                        if (isArabic) "بث فوري مخزّن • 4K Dolby Vision" else "Cached Instant • 4K Dolby Vision",
                        "Real-Debrid • 14.2 ج.ب • HEVC",
                        "⚡" to "Debrid"
                    ),
                    Triple(
                        if (isArabic) "تورنت فائق السرعة • 1080p" else "High-Seed Torrent • 1080p",
                        "Torrentio • 2.4 ج.ب • 184 متصل",
                        "🌱" to "184 متصل"
                    )
                )
                demoStreams.forEachIndexed { idx, (t, sub, pillPair) ->
                    val chosen = selectedSourceDemo == idx
                    Surface(
                        onClick = {
                            selectedSourceDemo = idx
                            onInteracted()
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (chosen) Color(0xFF1B2318) else Color(0xFF121512),
                        border = BorderStroke(0.9.dp, if (chosen) CinarOliveSoft else CinarPureWhite.copy(alpha = 0.14f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CinarGlowIcon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = CinarPureWhite,
                                iconSize = 16.dp,
                                glowColor = CinarOliveSoft
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(t, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = CinarPureWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(sub, fontSize = 9.sp, color = CinarWarmStone, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            CinarMetaPill(
                                text = pillPair.second,
                                accent = CinarOliveSoft,
                                leadingEmoji = pillPair.first
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 5) Bespoke CINAR Volume HUD + Legendary Top-Header CINAR AI Placement Simulator!
 */
@Composable
private fun GuideVolumeAndAiSimulator(
    isArabic: Boolean,
    onInteracted: () -> Unit = {}
) {
    var previewVol by remember { mutableFloatStateOf(0.68f) }
    var previewMuted by remember { mutableStateOf(false) }
    var aiTapped by remember { mutableStateOf(false) }
    var volTapped by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Part A: Custom CINAR Volume Capsule Preview
        CinarSpotlightTargetBox(
            label = if (isArabic) "مربع مضيء (١/٢): كبسولة الصوت الخاصة (+ / - / كتم)" else "Spotlight (1/2): Test CINAR Volume Capsule",
            completed = volTapped
        ) {
            CinarVolumeCapsuleCard(
                fraction = previewVol,
                isMuted = previewMuted,
                showEqButton = false,
                onAdjustStep = { delta ->
                    previewMuted = false
                    previewVol = (previewVol + delta * 0.12f).coerceIn(0f, 1f)
                    volTapped = true
                    if (aiTapped) onInteracted()
                },
                onSeekFraction = { frac ->
                    previewMuted = frac <= 0.01f
                    previewVol = frac
                    volTapped = true
                    if (aiTapped) onInteracted()
                },
                onToggleMute = {
                    previewMuted = !previewMuted
                    volTapped = true
                    if (aiTapped) onInteracted()
                },
                onOpenEq = {}
            )
        }

        // Part B: Legendary Non-Intrusive Top-Header CINAR AI Placement Preview
        CinarSpotlightTargetBox(
            label = if (isArabic) "مربع مضيء (٢/٢): اضغط أيقونة «ذكاء سينار» بأعلى الهيدر" else "Spotlight (2/2): Tap CINAR AI in Header",
            completed = aiTapped
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF060806),
                    border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1F241D))
                                    .border(1.dp, CinarWarmStone.copy(alpha = 0.5f), CircleShape)
                            )
                            // Highlighted Luminous CINAR AI Crest Button!
                            Surface(
                                onClick = {
                                    aiTapped = true
                                    if (volTapped) onInteracted()
                                },
                                shape = CircleShape,
                                color = Color(0xFF161E14),
                                border = BorderStroke(1.4.dp, CinarChampagneGold),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    CinarGlowIcon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CinarPureWhite, iconSize = 18.dp)
                                }
                            }
                        }

                        Text(
                            text = if (isArabic) "سينار" else "CINAR",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = CinarPureWhite
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Notifications, contentDescription = null, tint = CinarWarmStone.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
                            Icon(Icons.Rounded.Tune, contentDescription = null, tint = CinarWarmStone.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Text(
                    text = when {
                        volTapped && aiTapped -> if (isArabic) "✓ رائع! جرّبت كبسولة الصوت وذكاء سينار بنجاح." else "✓ Awesome! Both CINAR Audio HUD & CINAR AI tested."
                        aiTapped && !volTapped -> if (isArabic) "✓ ممتاز! الآن جرّب كبسولة الصوت بالربع الأول (١/٢) للإتمام." else "✓ Great! Now test the Volume Capsule above (1/2) to continue."
                        volTapped && !aiTapped -> if (isArabic) "✓ ممتاز! الآن اضغط أيقونة ذكاء سينار بالهيدر أعلاه (٢/٢) للإتمام." else "✓ Great! Now tap the glowing CINAR AI icon above (2/2) to continue."
                        else -> if (isArabic) "مكان أسطوري في الهيدر العلوي بجانب صورتك للوصول الفوري دون إزعاج." else "Quietly anchored next to your avatar—never covers artwork or video."
                    },
                    fontSize = 10.sp,
                    color = if (volTapped && aiTapped) CinarSuccess else if (aiTapped || volTapped) CinarChampagneGold else CinarWarmStone
                )
            }
        }
    }
}

/**
 * 6) Clean animated 3-step pipeline for Stremio Addons & Arabic OpenSubtitles (used in Onboarding).
 */
@Composable
private fun GuideAddonsSimulator(
    isArabic: Boolean,
    onInteracted: () -> Unit = {}
) {
    var step by remember { mutableIntStateOf(0) }
    val steps = remember(isArabic) {
        listOf(
            Triple(Icons.Rounded.Settings, if (isArabic) "١. الإعدادات" else "1. Settings", if (isArabic) "افتح مركز الإضافات" else "Open Addon Hub"),
            Triple(Icons.Rounded.Extension, if (isArabic) "٢. رابط الإضافة" else "2. Manifest URL", if (isArabic) "الصق رابط manifest.json" else "Paste manifest.json"),
            Triple(Icons.Rounded.Subtitles, if (isArabic) "٣. ترجمة عربية" else "3. Auto Subs", if (isArabic) "OpenSubtitles جاهزة فوراً" else "Arabic syncs on play")
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            steps.forEachIndexed { i, (icon, label, _) ->
                val active = step == i
                val bg by animateColorAsState(if (active) Color(0xFF232B20) else Color(0xFF141714), tween(200), label = "addon_step_$i")
                Surface(
                    onClick = {
                        step = i
                        onInteracted()
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = bg,
                    border = BorderStroke(1.dp, if (active) CinarOliveSoft else CinarWarmStone.copy(alpha = 0.22f)),
                    modifier = Modifier.weight(1f).height(56.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Icon(icon, contentDescription = null, tint = if (active) CinarPureWhite else CinarOliveSoft, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.height(2.dp))
                        Text(label, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = if (active) CinarPureWhite else CinarWarmStone, maxLines = 1)
                    }
                }
            }
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF131712),
            border = BorderStroke(0.8.dp, CinarOliveSoft.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = CinarChampagneGold, modifier = Modifier.size(20.dp))
                Text(
                    text = steps[step].third,
                    style = MaterialTheme.typography.bodySmall,
                    color = CinarPureWhite,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/**
 * 7) Live mini Poster-Frame customizer preview (used in Onboarding).
 */
@Composable
private fun GuideStyleSimulator(
    isArabic: Boolean,
    sample: GuidePosterSample?,
    onInteracted: () -> Unit = {}
) {
    var frameIdx by remember { mutableIntStateOf(1) }
    val frames = remember(isArabic) {
        listOf(
            if (isArabic) "صافي" else "Clean",
            if (isArabic) "زجاجي" else "Glass",
            if (isArabic) "غلاف 4K" else "Cinema",
            if (isArabic) "بولارويد" else "Polaroid"
        )
    }
    val cornerDp by animateDpAsState(
        targetValue = when (frameIdx) {
            0 -> 14.dp
            1 -> 18.dp
            2 -> 8.dp
            else -> 6.dp
        },
        label = "guide_frame_corner"
    )
    val frameBg by animateColorAsState(
        targetValue = if (frameIdx == 3) Color(0xFFECEAE3) else if (frameIdx == 2) Color(0xFF111310) else Color.Transparent,
        label = "guide_frame_bg"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .width(84.dp)
                .clip(RoundedCornerShape(cornerDp))
                .background(frameBg)
                .then(
                    if (frameIdx == 1) Modifier.border(1.2.dp, CinarOliveSoft.copy(alpha = 0.72f), RoundedCornerShape(cornerDp))
                    else if (frameIdx == 2) Modifier.border(1.dp, CinarChampagneGold.copy(alpha = 0.55f), RoundedCornerShape(cornerDp))
                    else Modifier
                )
                .padding(if (frameIdx == 3) 6.dp else if (frameIdx == 2) 4.dp else 0.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (frameIdx == 2) {
                    Text("CINAR 4K", fontSize = 6.5.sp, fontWeight = FontWeight.Black, color = CinarChampagneGold, modifier = Modifier.padding(bottom = 2.dp))
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.68f)
                        .clip(RoundedCornerShape((cornerDp - 4.dp).coerceAtLeast(4.dp)))
                        .background(Color(0xFF181C17))
                ) {
                    if (sample != null) {
                        AsyncImage(
                            model = sample.imageUrl,
                            contentDescription = sample.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                if (frameIdx == 3) {
                    Text(
                        text = sample?.title ?: "CINAR",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF121311),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (isArabic) "جرّب تغيير إطار البوستر الآن:" else "Tap to preview poster frames:",
                style = MaterialTheme.typography.labelSmall,
                color = CinarChampagneGold,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                frames.take(2).forEachIndexed { idx, label ->
                    GuideFrameChip(label, frameIdx == idx, Modifier.weight(1f)) {
                        frameIdx = idx
                        onInteracted()
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                frames.drop(2).forEachIndexed { offset, label ->
                    val idx = offset + 2
                    GuideFrameChip(label, frameIdx == idx, Modifier.weight(1f)) {
                        frameIdx = idx
                        onInteracted()
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideFrameChip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) Color(0xFF232B20) else Color(0xFF141714),
        border = BorderStroke(0.9.dp, if (selected) CinarOliveSoft else CinarWarmStone.copy(alpha = 0.25f)),
        modifier = modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (selected) CinarPureWhite else CinarWarmStone,
                maxLines = 1
            )
        }
    }
}
