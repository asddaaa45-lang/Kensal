package com.example.ui.components

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.CinarStrings
import com.example.core.MediaItem
import com.example.core.MediaType
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveMuted
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone
import com.example.ui.theme.LocalCinarReducedMotion
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * Subtle breathing quiet-luxury specular border for featured cinema hero cards.
 */
fun Modifier.cinarAnimatedLuxuryBorder(
    cornerRadius: Dp = 30.dp,
    borderWidth: Dp = 1.4.dp
): Modifier = composed {
    val reducedMotion = LocalCinarReducedMotion.current
    val phase = if (reducedMotion) {
        0.5f
    } else {
        val inf = rememberInfiniteTransition(label = "luxury_border_breath")
        val v by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "border_phase"
        )
        v
    }
    this.drawBehind {
        val strokePx = borderWidth.toPx()
        val r = cornerRadius.toPx()
        val shift = size.width * (0.2f + 0.6f * phase)
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    CinarOliveSoft.copy(alpha = 0.72f),
                    CinarPureWhite.copy(alpha = 0.28f + 0.14f * phase),
                    CinarWarmStone.copy(alpha = 0.65f),
                    CinarOliveMuted.copy(alpha = 0.35f)
                ),
                start = Offset(shift - size.width * 0.6f, 0f),
                end = Offset(shift + size.width * 0.6f, size.height)
            ),
            cornerRadius = CornerRadius(r, r),
            style = Stroke(width = strokePx)
        )
    }
}

/**
 * Quiet-luxury Obsidian + Olive shimmer skeleton for the Home screen while live catalogs load.
 */
@Composable
fun CinarHomeSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Hero card skeleton
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 12.2f)
                .clip(RoundedCornerShape(30.dp))
                .background(Color(0xFF101210))
                .border(1.dp, CinarPureWhite.copy(alpha = 0.10f), RoundedCornerShape(30.dp))
                .cinarShimmerSweep(alpha = 0.10f, durationMillis = 2400)
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(14.dp)
                        .clip(RoundedCornerShape(50))
                        .background(CinarOliveMuted.copy(alpha = 0.24f))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .height(26.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CinarPureWhite.copy(alpha = 0.10f))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CinarWarmStone.copy(alpha = 0.10f))
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .width(128.dp)
                            .height(44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(CinarPureWhite.copy(alpha = 0.14f))
                    )
                    repeat(2) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.07f))
                        )
                    }
                }
            }
        }

        // Poster row skeleton
        Box(
            modifier = Modifier
                .width(160.dp)
                .height(20.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(CinarPureWhite.copy(alpha = 0.09f))
                .cinarShimmerSweep(alpha = 0.09f, durationMillis = 2200)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            repeat(3) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(0.67f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF111311))
                        .border(0.8.dp, CinarPureWhite.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
                        .cinarShimmerSweep(alpha = 0.10f, durationMillis = 2300)
                )
            }
        }
    }
}

/**
 * Quiet-luxury Obsidian shimmer list skeleton for Search results.
 */
@Composable
fun CinarSearchSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        repeat(4) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF101210))
                    .border(0.8.dp, CinarPureWhite.copy(alpha = 0.09f), RoundedCornerShape(20.dp))
                    .cinarShimmerSweep(alpha = 0.09f, durationMillis = 2200)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 66.dp, height = 96.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF171A17))
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.65f)
                            .height(18.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(CinarPureWhite.copy(alpha = 0.10f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.42f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(CinarOliveMuted.copy(alpha = 0.20f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.88f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(CinarPureWhite.copy(alpha = 0.06f))
                    )
                }
            }
        }
    }
}

/**
 * Circular quiet-luxury cinema aperture ring for Monthly Watch Goal progress.
 */
@Composable
fun CinarGoalApertureRing(
    progress: Float,
    watchedCount: Int,
    goalCount: Int,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 74.dp
) {
    val reducedMotion = LocalCinarReducedMotion.current
    val animProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = if (reducedMotion) 120 else 850, easing = FastOutSlowInEasing),
        label = "goal_aperture_sweep"
    )
    Box(
        modifier = modifier.size(sizeDp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeW = 6.dp.toPx()
            val inset = strokeW / 2f + 2.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            // Track ring
            drawArc(
                color = CinarPureWhite.copy(alpha = 0.10f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
            // Active Olive -> Warm Stone -> Warm Ivory sweep
            val sweep = (animProgress * 360f).coerceAtLeast(if (watchedCount > 0) 14f else 0f)
            if (sweep > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(
                            CinarOliveMuted,
                            CinarWarmStone,
                            CinarPureWhite,
                            CinarOliveMuted
                        )
                    ),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
                // Luminous tip marker
                val endRad = Math.toRadians((-90f + sweep).toDouble())
                val radius = arcSize.width / 2f
                val tipX = center.x + (cos(endRad) * radius).toFloat()
                val tipY = center.y + (sin(endRad) * radius).toFloat()
                drawCircle(
                    color = CinarPureWhite,
                    radius = strokeW * 0.48f,
                    center = Offset(tipX, tipY)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$watchedCount/$goalCount",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Black,
                color = CinarPureWhite
            )
            Text(
                text = "${(animProgress * 100).toInt()}%",
                fontSize = 10.sp,
                color = CinarChampagneGold,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private enum class RouletteFilter(val labelAr: String, val labelEn: String) {
    ALL("الكل", "All"),
    MOVIES("أفلام", "Movies"),
    SERIES("مسلسلات", "Series"),
    ANIME("أنمي", "Anime"),
    SHORT("سهرة قصيرة", "Short (<105m)"),
    TOP_RATED("تقييم +7.8", "7.8+")
}

/**
 * Interactive "قرعة السهرة السينمائية" (Night Cinema Roulette):
 * Spins a mechanical olive-and-stone cinema dial over the user's real loaded catalog
 * and locks onto an instant pick with Watch / Details / Save actions.
 */
@Composable
fun CinarNightRouletteDialog(
    catalogPool: List<MediaItem>,
    onDismiss: () -> Unit,
    onWatchNow: (MediaItem) -> Unit,
    onOpenDetails: (MediaItem) -> Unit,
    onSaveWatchlist: (MediaItem) -> Unit
) {
    val reducedMotion = LocalCinarReducedMotion.current
    var filter by remember { mutableStateOf(RouletteFilter.ALL) }
    val filteredPool = remember(catalogPool, filter) {
        val base = when (filter) {
            RouletteFilter.MOVIES -> catalogPool.filter { it.type == MediaType.MOVIE }
            RouletteFilter.SERIES -> catalogPool.filter { it.type == MediaType.SERIES }
            RouletteFilter.ANIME -> catalogPool.filter { it.type == MediaType.ANIME }
            RouletteFilter.SHORT -> catalogPool.filter { it.runtimeMinutes in 1..105 }
            RouletteFilter.TOP_RATED -> catalogPool.filter { it.rating >= 7.8 }
            RouletteFilter.ALL -> catalogPool
        }
        base.ifEmpty { catalogPool }.distinctBy { it.id }
    }

    var spinTrigger by remember { mutableIntStateOf(1) }
    var isSpinning by remember { mutableStateOf(false) }
    var currentPick by remember(filteredPool) { mutableStateOf(filteredPool.firstOrNull()) }

    val wheelRotation by animateFloatAsState(
        targetValue = if (reducedMotion) 0f else spinTrigger * 720f,
        animationSpec = tween(durationMillis = if (reducedMotion) 120 else 1350, easing = FastOutSlowInEasing),
        label = "roulette_wheel_spin"
    )

    LaunchedEffect(spinTrigger, filteredPool) {
        if (filteredPool.isEmpty()) return@LaunchedEffect
        isSpinning = true
        if (!reducedMotion) {
            val steps = minOf(10, filteredPool.size.coerceAtLeast(3) * 2)
            for (i in 0 until steps) {
                currentPick = filteredPool.random()
                delay(70L + i * 16L)
            }
        }
        currentPick = filteredPool.random()
        isSpinning = false
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CinarLuxuryGlassCard(
            shape = RoundedCornerShape(30.dp),
            containerColor = Color(0xF8090B09),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .testTag("night_roulette_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(CinarOliveMuted.copy(alpha = 0.28f))
                                .border(1.dp, CinarWarmStone.copy(alpha = 0.45f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Casino, contentDescription = null, tint = CinarPureWhite, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = CinarStrings.t("قرعة السهرة", "Tonight's Roulette"),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Black,
                                    color = CinarPureWhite
                                )
                                CinarMetaPill("${filteredPool.size}", accent = CinarChampagneGold)
                            }
                            Text(
                                text = CinarStrings.t("اختيار ذكي عشوائي من مكتبة سينار الحية", "Mechanical reel pick from live catalog"),
                                style = MaterialTheme.typography.labelSmall,
                                color = CinarChampagneGold
                            )
                        }
                    }
                    GlassCircleIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = CinarStrings.t("إغلاق", "Close"),
                        onClick = onDismiss
                    )
                }

                // Filter Strip
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(RouletteFilter.entries) { opt ->
                        val active = filter == opt
                        val inter = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                filter = opt
                                spinTrigger++
                            },
                            interactionSource = inter,
                            shape = RoundedCornerShape(50),
                            color = if (active) CinarPureWhite else Color.White.copy(alpha = 0.06f),
                            border = BorderStroke(1.dp, if (active) CinarPureWhite else Color.White.copy(alpha = 0.14f)),
                            modifier = Modifier
                                .height(48.dp)
                                .cinarPressScale(inter, 0.94f)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                Text(
                                    text = CinarStrings.t(opt.labelAr, opt.labelEn),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = if (active) Color(0xFF050605) else CinarPureWhite
                                )
                            }
                        }
                    }
                }

                // Mechanical Film-Reel Dial + Winning Poster Reveal
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(214.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(210.dp)) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(
                                    CinarOliveSoft.copy(alpha = if (isSpinning) 0.34f else 0.22f),
                                    CinarWarmStone.copy(alpha = 0.12f),
                                    Color.Transparent
                                )
                            ),
                            radius = size.minDimension * 0.54f
                        )
                        rotate(degrees = wheelRotation) {
                            val outerR = size.minDimension * 0.46f
                            val innerR = outerR - 10.dp.toPx()
                            for (i in 0 until 24) {
                                val angle = Math.toRadians((i * 15.0))
                                val cosA = cos(angle).toFloat()
                                val sinA = sin(angle).toFloat()
                                drawLine(
                                    color = if (i % 3 == 0) CinarPureWhite.copy(alpha = 0.65f) else CinarWarmStone.copy(alpha = 0.35f),
                                    start = Offset(center.x + cosA * innerR, center.y + sinA * innerR),
                                    end = Offset(center.x + cosA * outerR, center.y + sinA * outerR),
                                    strokeWidth = if (i % 3 == 0) 2.4f else 1.2f,
                                    cap = StrokeCap.Round
                                )
                            }
                            drawCircle(
                                color = CinarOliveMuted.copy(alpha = 0.48f),
                                radius = innerR - 6.dp.toPx(),
                                style = Stroke(width = 1.2.dp.toPx())
                            )
                        }
                    }

                    currentPick?.let { pick ->
                        AnimatedContent(
                            targetState = pick.id,
                            transitionSpec = {
                                (fadeIn(tween(180)) + scaleIn(spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium), initialScale = 0.88f)) togetherWith
                                    fadeOut(tween(120))
                            },
                            label = "roulette_poster_reveal"
                        ) { _ ->
                            Surface(
                                onClick = {
                                    onDismiss()
                                    onOpenDetails(pick)
                                },
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFF101210),
                                shadowElevation = 14.dp,
                                border = BorderStroke(
                                    1.3.dp,
                                    Brush.verticalGradient(listOf(CinarPureWhite.copy(alpha = 0.65f), CinarOliveSoft.copy(alpha = 0.58f)))
                                ),
                                modifier = Modifier
                                    .width(120.dp)
                                    .aspectRatio(0.67f)
                            ) {
                                CinarArtworkImage(
                                    item = pick,
                                    preferBackdrop = false,
                                    contentDescription = pick.title,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }

                currentPick?.let { pick ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = pick.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = CinarPureWhite,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CinarRatingPill(pick.rating)
                            CinarMetaPill(pick.year.toString(), accent = CinarPureWhite)
                            if (pick.genres.isNotEmpty()) {
                                CinarMetaPill(pick.genres.first(), accent = CinarChampagneGold)
                            }
                        }
                        if (pick.synopsis.isNotBlank()) {
                            Text(
                                text = pick.synopsis,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CinarGradientButton(
                            text = CinarStrings.t("شاهد", "Watch"),
                            icon = Icons.Rounded.PlayArrow,
                            onClick = {
                                onDismiss()
                                onWatchNow(pick)
                            },
                            modifier = Modifier.weight(1f),
                            tag = "roulette_watch_btn"
                        )
                        GlassCircleIconButton(
                            icon = Icons.Rounded.Info,
                            contentDescription = CinarStrings.t("التفاصيل", "Details"),
                            onClick = {
                                onDismiss()
                                onOpenDetails(pick)
                            }
                        )
                        GlassCircleIconButton(
                            icon = Icons.Rounded.BookmarkAdd,
                            contentDescription = CinarStrings.t("حفظ", "Save"),
                            onClick = { onSaveWatchlist(pick) }
                        )
                        GlassCircleIconButton(
                            icon = Icons.Rounded.Refresh,
                            contentDescription = CinarStrings.t("تدوير", "Spin again"),
                            tint = CinarChampagneGold,
                            onClick = { spinTrigger++ },
                            tag = "roulette_spin_btn"
                        )
                    }
                }
            }
        }
    }
}
