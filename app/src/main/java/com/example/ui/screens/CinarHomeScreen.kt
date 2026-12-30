package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.BackgroundTheme
import com.example.core.CinarStrings
import com.example.core.LibraryStatus
import com.example.core.LocalIsArabic
import com.example.core.MediaItem
import com.example.core.MediaType
import com.example.core.PersonCredit
import com.example.core.StudioTile
import com.example.core.formatTimeMs
import com.example.data.local.UserProfileEntity
import com.example.data.local.WatchProgressEntity
import com.example.ui.HomeUiState
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarArtworkImage
import com.example.ui.components.CinarGlowEmoji
import com.example.ui.components.CinarGlowIcon
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarPersonCard
import com.example.ui.components.CinarPosterCard
import com.example.ui.components.CinarProfileAvatar
import com.example.ui.components.CinarRatingPill
import com.example.ui.components.CinarStaggeredReveal
import com.example.ui.components.CinarStudioTileCard
import com.example.ui.components.CinarTop10PosterCard
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.theme.CinarBrightGold
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarCrimson
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarRoyalYellow
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary
import com.example.ui.theme.LocalCinarDisplaySettings
import com.example.ui.theme.LocalCinarIconGlowCrimson
import com.example.ui.theme.LocalCinarIconGlowYellow
import com.example.ui.theme.LocalCinarPosterStyle
import com.example.ui.theme.LocalCinarReducedMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@Composable
fun CinarHomeScreen(
    state: HomeUiState,
    watchProgress: List<WatchProgressEntity>,
    homeSectionOrder: List<String>,
    enableAi: Boolean,
    addonsCount: Int,
    activeProfile: UserProfileEntity?,
    profileName: String,
    onOpenProfiles: () -> Unit,
    onOpenAddonGuide: () -> Unit,
    onItemClick: (MediaItem) -> Unit,
    onItemLongClick: (MediaItem) -> Unit,
    onPlayNow: (MediaItem) -> Unit,
    onAddWatchlist: (MediaItem, LibraryStatus) -> Unit,
    onPersonClick: (PersonCredit) -> Unit,
    onStudioClick: (StudioTile) -> Unit,
    onOpenAiHub: () -> Unit,
    onOpenCommandCenter: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSwipe: () -> Unit,
    onOpenCalendar: () -> Unit,
    onRetry: () -> Unit
) {
    val isArabic = LocalIsArabic.current
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val reducedMotion = LocalCinarReducedMotion.current
    val displaySettings = LocalCinarDisplaySettings.current
    val scope = rememberCoroutineScope()

    val categories = listOf(
        "all" to CinarStrings.t("الكل", "All"),
        "movies" to CinarStrings.t("أفلام", "Movies"),
        "series" to CinarStrings.t("مسلسلات", "Series"),
        "anime" to CinarStrings.t("أنمي", "Anime"),
        "mystery" to CinarStrings.t("غموض وتشويق", "Mystery")
    )
    var activeCategory by remember { mutableStateOf("all") }

    val filteredHero = remember(state.heroItems, state.popularMovies, state.topAnime, state.trendingShows, activeCategory) {
        when (activeCategory) {
            "movies" -> (state.popularMovies + state.heroItems.filter { it.type == MediaType.MOVIE }).distinctBy { it.id }.take(6).ifEmpty { state.heroItems }
            "series" -> (state.heroItems.filter { it.type == MediaType.SERIES } + state.trendingShows.filter { it.type == MediaType.SERIES }).distinctBy { it.id }.take(6).ifEmpty { state.heroItems }
            "anime" -> state.topAnime.take(6).ifEmpty { state.heroItems }
            "mystery" -> (state.popularMovies + state.trendingShows).filter {
                it.genres.any { g -> g.contains("Mystery", true) || g.contains("Thriller", true) || g.contains("غموض", true) || g.contains("إثارة", true) }
            }.take(6).ifEmpty { state.heroItems }
            else -> state.heroItems
        }
    }

    val posterSpacing = LocalCinarPosterStyle.current.spacingDp.dp
    val effectiveOrder = remember(homeSectionOrder) {
        val extras = listOf("top10_movies", "movies", "top10_series", "classics", "people", "studios")
        buildList {
            addAll(homeSectionOrder)
            extras.forEach { if (!contains(it)) add(it) }
        }
    }

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            // Luxury Frosted Header Capsule: Nuvio Profile Switcher + Royal Wordmark + Glass Actions
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val profileInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = onOpenProfiles,
                        interactionSource = profileInteraction,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .cinarPressScale(profileInteraction, 0.96f)
                            .testTag("home_profile_switcher")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(start = 5.dp, end = 16.dp, top = 4.dp, bottom = 4.dp)
                        ) {
                            CinarProfileAvatar(
                                avatarResName = activeProfile?.avatarResName ?: "avatar_nuvio_royal",
                                avatarFilePath = activeProfile?.avatarFilePath,
                                avatarRemoteUrl = activeProfile?.avatarRemoteUrl,
                                contentDescription = activeProfile?.displayName ?: profileName,
                                sizeDp = 42.dp,
                                borderWidth = 2.dp
                            )
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    CinarGlowEmoji(emoji = "🎬", sizeSp = 13, glowSizeDp = 20.dp)
                                    Text(
                                        text = CinarStrings.t("سينار", "CINAR"),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        fontWeight = FontWeight.Black,
                                        lineHeight = 19.sp
                                    )
                                }
                                Text(
                                    text = CinarStrings.t(
                                        "مرحباً، ${activeProfile?.displayName ?: profileName}",
                                        activeProfile?.displayName ?: profileName
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassCircleIconButton(
                            icon = Icons.Rounded.Notifications,
                            contentDescription = CinarStrings.t("التقويم والتنبيهات", "Calendar"),
                            onClick = onOpenNotifications,
                            tag = "home_notifications_button"
                        )
                        GlassCircleIconButton(
                            icon = Icons.Rounded.Tune,
                            contentDescription = CinarStrings.t("الإعدادات", "Settings"),
                            onClick = onOpenCommandCenter,
                            tag = "home_command_center_button"
                        )
                    }
                }
            }

            // Modern Monochrome Category Pills
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { (id, label) ->
                        val active = activeCategory == id
                        val interaction = remember { MutableInteractionSource() }
                        val catEmoji = when (id) {
                            "movies" -> "🎬"
                            "series" -> "📺"
                            "anime" -> "⚡"
                            "mystery" -> "🕵️"
                            else -> "✨"
                        }
                        val textColor by animateColorAsState(
                            targetValue = if (active) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = tween(if (reducedMotion) 80 else 220),
                            label = "cat_text"
                        )
                        val borderColor by animateColorAsState(
                            targetValue = if (active) CinarPureWhite else Color.White.copy(alpha = 0.16f),
                            animationSpec = tween(if (reducedMotion) 80 else 220),
                            label = "cat_border"
                        )

                        Surface(
                            onClick = { activeCategory = id },
                            interactionSource = interaction,
                            shape = RoundedCornerShape(50),
                            color = if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.84f),
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier
                                .height(48.dp)
                                .cinarPressScale(interaction, 0.94f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                CinarGlowEmoji(emoji = catEmoji, sizeSp = 13, glowSizeDp = 22.dp, tint = textColor)
                                Text(
                                    text = label,
                                    color = textColor,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Animated Hero Carousel Banner (Auto-Rotate + Ken Burns + 3D Floating Poster + Parallax + Luxury Indicator)
            if (filteredHero.isNotEmpty()) {
                item {
                    val pagerState = rememberPagerState(pageCount = { filteredHero.size })
                    val autoRotateSec = displaySettings.heroAutoRotateSeconds.coerceIn(3, 20)

                    LaunchedEffect(pagerState, filteredHero.size, autoRotateSec, reducedMotion) {
                        if (filteredHero.size > 1 && !reducedMotion) {
                            while (true) {
                                delay(autoRotateSec * 1000L)
                                if (!pagerState.isScrollInProgress) {
                                    val next = (pagerState.currentPage + 1) % filteredHero.size
                                    pagerState.animateScrollToPage(next, animationSpec = tween(720, easing = FastOutSlowInEasing))
                                }
                            }
                        }
                    }

                    val heroMotion = if (reducedMotion) {
                        0f
                    } else {
                        val inf = rememberInfiniteTransition(label = "hero_ken_burns")
                        val p by inf.animateFloat(
                            initialValue = 0f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(9500, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "kb_progress"
                        )
                        p
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        HorizontalPager(
                            state = pagerState,
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            pageSpacing = 14.dp
                        ) { page ->
                            val item = filteredHero[page]
                            val rawOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                            val pageOffset = rawOffset.absoluteValue
                            val isActiveSlide = page == pagerState.currentPage && pageOffset < 0.35f
                            val heroInteraction = remember { MutableInteractionSource() }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 12.6f)
                                    .graphicsLayer {
                                        val scale = 1f - (pageOffset * 0.055f).coerceIn(0f, 0.09f)
                                        scaleX = scale
                                        scaleY = scale
                                        alpha = 1f - (pageOffset * 0.25f).coerceIn(0f, 0.35f)
                                    }
                                    .cinarPressScale(heroInteraction, 0.985f)
                                    .clip(RoundedCornerShape(30.dp))
                                    .border(
                                        1.4.dp,
                                        Brush.linearGradient(
                                            listOf(
                                                accentPrimary.copy(alpha = 0.72f),
                                                CinarChampagneGold.copy(alpha = 0.38f),
                                                accentSecondary.copy(alpha = 0.45f)
                                            )
                                        ),
                                        RoundedCornerShape(30.dp)
                                    )
                                    .clickable(interactionSource = heroInteraction, indication = null) { onItemClick(item) }
                            ) {
                                // Ken Burns Animated Backdrop
                                CinarArtworkImage(
                                    item = item,
                                    preferBackdrop = true,
                                    contentDescription = item.title,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            val kbScale = if (isActiveSlide && !reducedMotion) 1f + 0.09f * heroMotion else 1.02f
                                            scaleX = kbScale
                                            scaleY = kbScale
                                            translationX = (rawOffset * -32f) + if (isActiveSlide && !reducedMotion) (heroMotion - 0.5f) * 18f else 0f
                                        }
                                )
                                // Velvet atmospheric tint & spotlight vignette
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.radialGradient(
                                                colors = listOf(
                                                    accentPrimary.copy(alpha = 0.14f),
                                                    Color.Transparent
                                                ),
                                                center = Offset(140f, 100f),
                                                radius = 650f
                                            )
                                        )
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Black.copy(alpha = 0.10f),
                                                    Color.Black.copy(alpha = 0.28f),
                                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                                    MaterialTheme.colorScheme.background.copy(alpha = 0.98f)
                                                )
                                            )
                                        )
                                )

                                // Top-Start Live Badges & Rating
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (item.isPlayableBuiltIn) accentPrimary.copy(alpha = 0.78f) else accentSecondary.copy(alpha = 0.68f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(if (item.isPlayableBuiltIn) CinarCrimson else CinarRoyalYellow)
                                            )
                                            Text(
                                                text = if (item.isPlayableBuiltIn) {
                                                    CinarStrings.t("تشغيل فوري", "Instant Play")
                                                } else {
                                                    CinarStrings.t("الرائج", "Featured")
                                                },
                                                color = CinarPureWhite,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                    CinarRatingPill(item.rating)
                                    if (item.matchPercent > 0) {
                                        CinarMetaPill("${item.matchPercent}%", accent = CinarPureWhite)
                                    }
                                }

                                // Floating 3D Miniature Portrait Poster with Parallax Offset
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        1.2.dp,
                                        Brush.verticalGradient(listOf(CinarChampagneGold.copy(alpha = 0.78f), accentSecondary.copy(alpha = 0.45f)))
                                    ),
                                    shadowElevation = 16.dp,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 14.dp, end = 14.dp)
                                        .width(74.dp)
                                        .aspectRatio(0.68f)
                                        .graphicsLayer {
                                            translationX = rawOffset * 28f
                                            translationY = if (isActiveSlide && !reducedMotion) (heroMotion - 0.5f) * -8f else 0f
                                        }
                                ) {
                                    CinarArtworkImage(
                                        item = item,
                                        preferBackdrop = false,
                                        contentDescription = item.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                // Bottom Luxury Title, Metadata & Action Bar
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        item { CinarMetaPill(item.year.toString(), accent = CinarPureWhite) }
                                        item { CinarMetaPill(item.type.label(isArabic), accent = CinarPureWhite) }
                                        item {
                                            val durationBadge = if (item.type == MediaType.SERIES && item.seasonsCount > 1) {
                                                CinarStrings.t("${item.seasonsCount} مواسم", "${item.seasonsCount} Seasons")
                                            } else {
                                                CinarStrings.t("${item.runtimeMinutes} د", "${item.runtimeMinutes}m")
                                            }
                                            CinarMetaPill(durationBadge)
                                        }
                                        if (item.atmosphereTag.isNotBlank()) {
                                            item { CinarMetaPill(item.atmosphereTag, accent = CinarRoyalYellow) }
                                        }
                                        items(item.genres.take(1)) { g -> CinarMetaPill(g) }
                                    }
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item.synopsis,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.84f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            CinarGradientButton(
                                                text = CinarStrings.t("شاهد الآن", "Watch Now"),
                                                onClick = { onPlayNow(item) },
                                                tag = "hero_watch_button"
                                            )
                                            GlassCircleIconButton(
                                                icon = Icons.Rounded.BookmarkAdd,
                                                contentDescription = CinarStrings.t("إضافة للقائمة", "Add to watchlist"),
                                                onClick = { onAddWatchlist(item, LibraryStatus.WATCHLIST) },
                                                tag = "hero_watchlist_button"
                                            )
                                            GlassCircleIconButton(
                                                icon = Icons.Rounded.Shuffle,
                                                contentDescription = CinarStrings.t("اختيار عشوائي", "Random pick"),
                                                onClick = {
                                                    val pool = (state.popularMovies + state.trendingShows + state.cinemaPicks).distinctBy { it.id }
                                                    if (pool.isNotEmpty()) onItemClick(pool.random())
                                                },
                                                tag = "hero_shuffle_button"
                                            )
                                        }
                                        GlassCircleIconButton(
                                            icon = Icons.Rounded.Info,
                                            contentDescription = CinarStrings.t("التفاصيل", "Details"),
                                            onClick = { onItemClick(item) }
                                        )
                                    }
                                }
                            }
                        }

                        // Tappable Animated Monochrome Indicator Bar with Prev / Next Arrows
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlassCircleIconButton(
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = CinarStrings.t("السابق", "Previous"),
                                onClick = {
                                    scope.launch {
                                        val prev = if (pagerState.currentPage > 0) pagerState.currentPage - 1 else filteredHero.lastIndex
                                        pagerState.animateScrollToPage(prev)
                                    }
                                }
                            )
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(filteredHero.size) { index ->
                                    val active = pagerState.currentPage == index
                                    val dotWidth by animateDpAsState(
                                        targetValue = if (active) 30.dp else 8.dp,
                                        animationSpec = tween(if (reducedMotion) 80 else 280),
                                        label = "hero_dot_w"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) {
                                                scope.launch { pagerState.animateScrollToPage(index) }
                                            }
                                            .padding(horizontal = 4.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .height(6.dp)
                                                .width(dotWidth)
                                                .clip(RoundedCornerShape(50))
                                                .background(
                                                    if (active) Brush.horizontalGradient(listOf(CinarPureWhite, CinarRoyalYellow))
                                                    else Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.24f)))
                                                )
                                        )
                                    }
                                }
                            }
                            GlassCircleIconButton(
                                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = CinarStrings.t("التالي", "Next"),
                                onClick = {
                                    scope.launch {
                                        val next = (pagerState.currentPage + 1) % filteredHero.size
                                        pagerState.animateScrollToPage(next)
                                    }
                                }
                            )
                        }
                    }
                }
            } else if (state.isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(240.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = CinarPureWhite)
                    }
                }
            }

            // Netflix-Speed 1-Tap Resume Card for most recent watch
            val latestProgress = watchProgress.firstOrNull()
            val latestMedia = latestProgress?.let { prog ->
                (state.popularMovies + state.cinemaPicks + state.trendingShows + state.topAnime + state.heroItems)
                    .firstOrNull { it.id == prog.mediaId }
            }
            if (latestProgress != null && latestMedia != null) {
                item {
                    val pct = if (latestProgress.durationMs > 0L) {
                        (latestProgress.positionMs.toFloat() / latestProgress.durationMs).coerceIn(0.04f, 1f)
                    } else 0.1f
                    CinarLuxuryGlassCard(
                        onClick = { onPlayNow(latestMedia) },
                        shape = RoundedCornerShape(24.dp),
                        containerColor = Color(0xFF0A0A0E).copy(alpha = 0.96f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("home_quick_resume_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 60.dp, height = 78.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(14.dp))
                                ) {
                                    CinarArtworkImage(
                                        item = latestMedia,
                                        preferBackdrop = false,
                                        contentDescription = latestProgress.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        CinarMetaPill(CinarStrings.t("استئناف سريع", "Quick Resume"), accent = CinarRoyalYellow)
                                        Text(
                                            text = "${formatTimeMs(latestProgress.positionMs)} / ${formatTimeMs(latestProgress.durationMs)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = latestProgress.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = CinarPureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    onClick = { onPlayNow(latestMedia) },
                                    shape = CircleShape,
                                    color = CinarPureWhite,
                                    shadowElevation = 6.dp,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = CinarStrings.t("استئناف", "Resume"), tint = Color.Black, modifier = Modifier.size(26.dp))
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.14f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(pct)
                                        .height(4.dp)
                                        .background(CinarCrimson)
                                )
                            }
                        }
                    }
                }
            }

            // "Ask CINAR AI" Monochrome Noir Card with Glowing Icon
            if (enableAi) {
                item {
                    CinarStaggeredReveal(index = 0) {
                        CinarLuxuryGlassCard(
                            onClick = onOpenAiHub,
                            shape = RoundedCornerShape(26.dp),
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .testTag("home_ask_ai_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .cinarShimmerSweep(alpha = 0.06f, durationMillis = 4200)
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        CinarGlowEmoji(emoji = "✨", sizeSp = 17, glowSizeDp = 26.dp)
                                        Text(
                                            text = CinarStrings.t("مساعد سينار الذكي", "Ask CINAR AI"),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                    Text(
                                        text = CinarStrings.t(
                                            "محتار ماذا تشاهد الليلة؟ صف مزاجك أو مشهداً وسيقترح لك الأنسب.",
                                            "Describe your mood or a movie scene and get smart picks."
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF14141A))
                                        .border(1.4.dp, Brush.sweepGradient(listOf(CinarPureWhite, CinarRoyalYellow, CinarCrimson, CinarPureWhite)), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CinarGlowIcon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = CinarStrings.t("فتح المساعد الذكي", "Open AI"),
                                        tint = CinarPureWhite,
                                        iconSize = 24.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Subtle Addon Onboarding Prompt when user has 0 external addons
            if (addonsCount == 0) {
                item {
                    CinarLuxuryGlassCard(
                        onClick = onOpenAddonGuide,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("home_addon_prompt")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                CinarGlowIcon(Icons.Rounded.Extension, contentDescription = null, tint = CinarPureWhite, iconSize = 20.dp)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    CinarStrings.t("أضف مصادر المشاهدة (Stremio / AIOStreams)", "Add Stream Sources (Stremio / AIOStreams)"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    CinarStrings.t("دليل تفاعلي سريع يعلّمك خطوة بخطوة", "Step-by-step interactive streaming setup guide"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            CinarMetaPill(CinarStrings.t("تعلّم", "Learn"), accent = CinarRoyalYellow)
                        }
                    }
                }
            }

            // Reorderable Home Sections
            effectiveOrder.forEach { sectionKey ->
                when (sectionKey) {
                    "continue" -> if (watchProgress.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SectionHeader(CinarStrings.t("أكمل المشاهدة", "Continue Watching"))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(watchProgress) { prog ->
                                        val pct = if (prog.durationMs > 0L) (prog.positionMs.toFloat() / prog.durationMs).coerceIn(0f, 1f) else 0f
                                        val matchItem = (state.popularMovies + state.cinemaPicks + state.trendingShows + state.topAnime).firstOrNull { it.id == prog.mediaId }
                                        CinarLuxuryGlassCard(
                                            onClick = { matchItem?.let(onPlayNow) },
                                            shape = RoundedCornerShape(22.dp),
                                            modifier = Modifier.width(256.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(54.dp)
                                                            .clip(RoundedCornerShape(14.dp))
                                                            .background(MaterialTheme.colorScheme.surface)
                                                            .border(1.dp, accentPrimary.copy(alpha = 0.32f), RoundedCornerShape(14.dp)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (matchItem != null) {
                                                            CinarArtworkImage(
                                                                item = matchItem,
                                                                preferBackdrop = false,
                                                                contentDescription = prog.title,
                                                                modifier = Modifier.fillMaxSize()
                                                            )
                                                            Box(
                                                                modifier = Modifier
                                                                    .fillMaxSize()
                                                                    .background(Color.Black.copy(alpha = 0.35f)),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = CinarPureWhite, modifier = Modifier.size(22.dp))
                                                            }
                                                        } else {
                                                            Box(
                                                                modifier = Modifier
                                                                    .fillMaxSize()
                                                                    .background(Color(0xFF1A1A22)),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = CinarPureWhite)
                                                            }
                                                        }
                                                    }
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(prog.title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = CinarPureWhite)
                                                        Text(
                                                            "${formatTimeMs(prog.positionMs)} / ${formatTimeMs(prog.durationMs)}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(4.dp)
                                                        .clip(RoundedCornerShape(50))
                                                        .background(Color.White.copy(alpha = 0.14f))
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth(pct)
                                                            .height(4.dp)
                                                            .background(CinarCrimson)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "top10_movies" -> if (state.topRatedMovies.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SectionHeader(CinarStrings.t("أفضل 10 أفلام", "Top 10 Movies"))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(state.topRatedMovies.take(10).withIndex().toList(), key = { it.value.id }) { (idx, item) ->
                                        CinarTop10PosterCard(
                                            rank = idx + 1,
                                            item = item,
                                            onClick = { onItemClick(item) },
                                            onLongClick = { onItemLongClick(item) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    "top10_series" -> if (state.topRatedSeries.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SectionHeader(CinarStrings.t("أفضل 10 مسلسلات", "Top 10 Series"))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(state.topRatedSeries.take(10).withIndex().toList(), key = { it.value.id }) { (idx, item) ->
                                        CinarTop10PosterCard(
                                            rank = idx + 1,
                                            item = item,
                                            onClick = { onItemClick(item) },
                                            onLongClick = { onItemLongClick(item) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    "classics" -> if (state.classics.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SectionHeader(CinarStrings.t("كلاسيكيات لا تُنسى", "Timeless Classics"))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(posterSpacing)
                                ) {
                                    items(state.classics, key = { it.id }) { item ->
                                        CinarPosterCard(item = item, onClick = { onItemClick(item) }, onLongClick = { onItemLongClick(item) })
                                    }
                                }
                            }
                        }
                    }

                    "people" -> if (state.people.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SectionHeader(CinarStrings.t("نجوم ومخرجون", "Directors & Actors"))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(state.people, key = { it.id }) { person ->
                                        CinarPersonCard(person = person, onClick = { onPersonClick(person) })
                                    }
                                }
                            }
                        }
                    }

                    "studios" -> if (state.studios.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SectionHeader(CinarStrings.t("الشبكات والاستوديوهات", "Networks & Studios"))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(state.studios, key = { it.id }) { studio ->
                                        CinarStudioTileCard(studio = studio, onClick = { onStudioClick(studio) })
                                    }
                                }
                            }
                        }
                    }

                    "movies" -> if (state.popularMovies.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SectionHeader(
                                    title = CinarStrings.t("أفلام رائجة الآن", "Popular Movies"),
                                    actionText = CinarStrings.t("اسحب للاكتشاف", "Swipe"),
                                    onActionClick = onOpenSwipe
                                )
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(posterSpacing)
                                ) {
                                    items(state.popularMovies, key = { it.id }) { item ->
                                        CinarPosterCard(item = item, onClick = { onItemClick(item) }, onLongClick = { onItemLongClick(item) }, showMatchBadge = true)
                                    }
                                }
                            }
                        }
                    }

                    "trending" -> if (state.trendingShows.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SectionHeader(
                                    title = CinarStrings.t("الأكثر مشاهدة حالياً", "Trending Now"),
                                    actionText = CinarStrings.t("اكتشف المزيد", "Explore"),
                                    onActionClick = onOpenSwipe
                                )
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(posterSpacing)
                                ) {
                                    items(state.trendingShows, key = { it.id }) { item ->
                                        CinarPosterCard(item = item, onClick = { onItemClick(item) }, onLongClick = { onItemLongClick(item) }, showMatchBadge = true)
                                    }
                                }
                            }
                        }
                    }

                    "anime" -> if (state.topAnime.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SectionHeader(CinarStrings.t("قمة الأنمي", "Top Anime"))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(posterSpacing)
                                ) {
                                    items(state.topAnime, key = { it.id }) { item ->
                                        CinarPosterCard(item = item, onClick = { onItemClick(item) }, onLongClick = { onItemLongClick(item) }, showMatchBadge = true)
                                    }
                                }
                            }
                        }
                    }

                    "cinema_picks" -> if (state.cinemaPicks.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SectionHeader(CinarStrings.t("عروض سينار الفورية", "CINAR Instant Showcase"))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(state.cinemaPicks) { item ->
                                        val interaction = remember { MutableInteractionSource() }
                                        val playFg = if (accentPrimary.luminance() > 0.44f) Color(0xFF140C00) else Color.White
                                        Surface(
                                            onClick = { onItemClick(item) },
                                            interactionSource = interaction,
                                            shape = RoundedCornerShape(24.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            border = BorderStroke(
                                                1.dp,
                                                Brush.linearGradient(listOf(accentPrimary.copy(alpha = 0.45f), accentSecondary.copy(alpha = 0.25f)))
                                            ),
                                            shadowElevation = 8.dp,
                                            modifier = Modifier
                                                .width(254.dp)
                                                .cinarPressScale(interaction, 0.96f)
                                        ) {
                                            Box(modifier = Modifier.height(152.dp)) {
                                                CinarArtworkImage(item = item, preferBackdrop = true, contentDescription = item.title, modifier = Modifier.fillMaxSize())
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.90f))))
                                                )
                                                Row(
                                                    modifier = Modifier.align(Alignment.BottomStart).padding(12.dp).fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(item.title, color = CinarPureWhite, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                                                        Text(
                                                            "${item.runtimeMinutes} ${CinarStrings.t("دقيقة", "min")} • ${item.type.label(isArabic)}",
                                                            color = Color.White.copy(alpha = 0.78f),
                                                            fontSize = 11.sp,
                                                            maxLines = 1
                                                        )
                                                    }
                                                    Surface(shape = CircleShape, color = CinarPureWhite, modifier = Modifier.size(40.dp)) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(Icons.Rounded.PlayArrow, contentDescription = CinarStrings.t("تشغيل", "Play"), tint = Color.Black, modifier = Modifier.size(22.dp))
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

                    "collections" -> if (state.collections.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SectionHeader(CinarStrings.t("مجموعات مختارة لك", "Curated Collections"))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(state.collections) { col ->
                                        val accent = Color(col.accentHex)
                                        CinarLuxuryGlassCard(
                                            onClick = { col.items.firstOrNull()?.let(onItemClick) },
                                            shape = RoundedCornerShape(24.dp),
                                            accentPrimary = accent,
                                            accentSecondary = accentPrimary,
                                            modifier = Modifier.width(268.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.22f), Color.Transparent)))
                                                    .padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(CinarStrings.t(col.titleAr, col.titleEn), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(CinarStrings.t(col.subtitleAr, col.subtitleEn), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                                Text(
                                                    CinarStrings.t("${col.items.size} أعمال", "${col.items.size} titles"),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = accent,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "upcoming" -> if (state.upcomingCalendar.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SectionHeader(
                                    title = CinarStrings.t("قريباً على الشاشة", "Coming Soon"),
                                    actionText = CinarStrings.t("التقويم", "Calendar"),
                                    onActionClick = onOpenCalendar
                                )
                                Column(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    state.upcomingCalendar.take(4).forEach { cal ->
                                        CinarLuxuryGlassCard(
                                            onClick = onOpenCalendar,
                                            shape = RoundedCornerShape(22.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(54.dp)
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .background(Brush.linearGradient(listOf(accentSecondary.copy(alpha = 0.35f), accentPrimary.copy(alpha = 0.25f))))
                                                        .border(1.dp, accentPrimary.copy(alpha = 0.28f), RoundedCornerShape(16.dp)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (!cal.posterUrl.isNullOrBlank()) {
                                                        AsyncImage(
                                                            model = cal.posterUrl,
                                                            contentDescription = cal.title,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                    } else {
                                                        CinarGlowIcon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = CinarPureWhite, iconSize = 22.dp)
                                                    }
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(cal.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(cal.episodeLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                                }
                                                CinarMetaPill(cal.airTime, accent = CinarPureWhite)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "genres" -> item {
                        val vibes = if (isArabic) {
                            listOf("خيال علمي", "إثارة", "غموض", "دراما", "أنمي", "رعب", "كوميديا", "فانتازيا", "أكشن", "وثائقي")
                        } else {
                            listOf("Sci-Fi", "Thriller", "Mystery", "Drama", "Anime", "Horror", "Comedy", "Fantasy", "Action", "Documentary")
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(CinarStrings.t("استكشف حسب الأجواء", "Explore by Vibe"))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(vibes) { vibe ->
                                    val interaction = remember { MutableInteractionSource() }
                                    Surface(
                                        onClick = onOpenAiHub,
                                        interactionSource = interaction,
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .cinarPressScale(interaction, 0.94f)
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 18.dp)) {
                                            Text(vibe, style = MaterialTheme.typography.labelLarge, color = CinarPureWhite, fontWeight = FontWeight.SemiBold)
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
}
