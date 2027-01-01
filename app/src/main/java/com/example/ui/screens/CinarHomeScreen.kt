package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import java.util.Calendar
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
import com.example.core.CalendarItem
import com.example.core.CinarStrings
import com.example.core.LibraryStatus
import com.example.core.LocalIsArabic
import com.example.core.MediaItem
import com.example.core.MediaType
import com.example.core.PersonCredit
import com.example.core.StudioTile
import com.example.core.formatTimeMs
import com.example.core.rankForYouMedia
import com.example.data.local.LibraryItemEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WatchProgressEntity
import com.example.ui.HomeUiState
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarArtworkImage
import com.example.ui.components.CinarCrestLogo
import com.example.ui.components.CinarGlowEmoji
import com.example.ui.components.CinarGlowIcon
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarHomeSkeleton
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarNightRouletteDialog
import com.example.ui.components.CinarPersonCard
import com.example.ui.components.CinarPosterCard
import com.example.ui.components.CinarProfileAvatar
import com.example.ui.components.CinarRatingPill
import com.example.ui.components.CinarStaggeredReveal
import com.example.ui.components.CinarStudioTileCard
import com.example.ui.components.CinarTop10PosterCard
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.CinarPosterPrefetchEffect
import com.example.ui.components.cinarAnimatedLuxuryBorder
import com.example.ui.components.cinarIsolateHorizontalScroll
import com.example.ui.components.cinarOliveStoneGlowText
import com.example.ui.components.cinarOutgoingSectionBlur
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarRoyalGlowText
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.components.cinarViewfinderCorners
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveMuted
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone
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

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CinarHomeScreen(
    state: HomeUiState,
    watchProgress: List<WatchProgressEntity>,
    libraryItems: List<LibraryItemEntity> = emptyList(),
    followedPeople: Set<String> = emptySet(),
    favoriteGenres: List<String> = emptyList(),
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
    onOpenTrailer: (MediaItem) -> Unit = {},
    onOpenVibe: (String) -> Unit = { onOpenAiHub() },
    onOpenTour: () -> Unit = {},
    onRetry: () -> Unit
) {
    val isArabic = LocalIsArabic.current
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val reducedMotion = LocalCinarReducedMotion.current
    val displaySettings = LocalCinarDisplaySettings.current
    val posterStyle = LocalCinarPosterStyle.current
    val scope = rememberCoroutineScope()
    var showNightRoulette by remember { mutableStateOf(false) }

    val allLoadedPool = remember(
        state.heroItems, state.popularMovies, state.topRatedMovies,
        state.trendingShows, state.topRatedSeries, state.classics,
        state.cinemaPicks, state.topAnime, state.seasonalAnime,
        state.animeMovies, state.hiddenGems, state.upcomingMovies
    ) {
        (state.heroItems + state.popularMovies + state.topRatedMovies +
            state.trendingShows + state.topRatedSeries + state.classics +
            state.cinemaPicks + state.topAnime + state.seasonalAnime +
            state.animeMovies + state.hiddenGems + state.upcomingMovies).distinctBy { it.id }
    }

    val categories = listOf(
        "all" to CinarStrings.t("الكل", "All"),
        "movies" to CinarStrings.t("أفلام", "Movies"),
        "series" to CinarStrings.t("مسلسلات", "Series"),
        "anime" to CinarStrings.t("أنمي", "Anime"),
        "mystery" to CinarStrings.t("غموض وتشويق", "Mystery")
    )
    var activeCategory by remember { mutableStateOf("all") }
    var compassFilter by remember { mutableStateOf("short_ep") } // Smart free-time & mood default row

    val animePool = remember(state.topAnime, state.seasonalAnime, state.animeMovies, allLoadedPool) {
        (state.topAnime + state.seasonalAnime + state.animeMovies + allLoadedPool.filter { it.isAnimeEntry() })
            .distinctBy { it.id }
    }
    val animeMoviesList = remember(state.animeMovies, animePool) {
        (state.animeMovies + animePool.filter { it.seasonsCount == 0 || it.atmosphereTag.contains("فيلم") })
            .distinctBy { it.id }
    }
    val animeSeriesList = remember(state.topAnime, state.seasonalAnime, animePool) {
        (state.topAnime + state.seasonalAnime + animePool)
            .filter { it.seasonsCount > 0 && !it.atmosphereTag.contains("فيلم") }
            .distinctBy { it.id }
    }
    val activeWatchProgress = remember(watchProgress, activeCategory, allLoadedPool) {
        when (activeCategory) {
            "movies" -> watchProgress.filter { it.mediaType == MediaType.MOVIE.name }
            "series" -> watchProgress.filter { it.mediaType == MediaType.SERIES.name }
            "anime" -> watchProgress.filter { prog ->
                prog.mediaType == MediaType.ANIME.name ||
                    allLoadedPool.firstOrNull { it.id == prog.mediaId }?.isAnimeEntry() == true
            }
            "mystery" -> watchProgress.filter { prog ->
                allLoadedPool.firstOrNull { it.id == prog.mediaId }?.isMysteryEntry() == true
            }
            else -> watchProgress
        }
    }

    val filteredHero = remember(
        state.heroItems, state.popularMovies, state.topRatedMovies,
        state.topAnime, state.seasonalAnime, state.animeMovies,
        state.trendingShows, state.topRatedSeries, allLoadedPool, activeCategory
    ) {
        when (activeCategory) {
            "movies" -> (state.heroItems.filter { it.type == MediaType.MOVIE } + state.popularMovies + state.topRatedMovies)
                .filter { it.type == MediaType.MOVIE }
                .distinctBy { it.id }.take(6).ifEmpty { state.heroItems }
            "series" -> (state.heroItems.filter { it.type == MediaType.SERIES } + state.trendingShows + state.topRatedSeries)
                .filter { it.type == MediaType.SERIES }
                .distinctBy { it.id }.take(6).ifEmpty { state.heroItems }
            "anime" -> (state.topAnime + state.seasonalAnime + state.animeMovies)
                .filter { !it.backdropUrl.isNullOrBlank() || !it.posterUrl.isNullOrBlank() }
                .distinctBy { it.id }.take(6).ifEmpty { state.heroItems }
            "mystery" -> allLoadedPool.filter { it.isMysteryEntry() }
                .sortedByDescending { it.rating }.take(6).ifEmpty { state.heroItems }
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

    val homeListState = rememberLazyListState()
    var isRefreshing by remember { mutableStateOf(false) }
    LaunchedEffect(isRefreshing, state.isLoading) {
        if (isRefreshing && !state.isLoading) {
            delay(350)
            isRefreshing = false
        }
    }
    val greetingHour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greetingText = remember(greetingHour, activeProfile?.displayName, profileName, isArabic) {
        timeOfDayGreeting(
            hourOfDay = greetingHour,
            profileName = activeProfile?.displayName ?: profileName,
            isArabic = isArabic
        )
    }
    val becauseYouWatched = remember(watchProgress, allLoadedPool) {
        val latestId = watchProgress.maxByOrNull { it.updatedAt }?.mediaId
        pickBecauseYouWatchedRecommendations(latestId, allLoadedPool, limit = 10)
    }

    val forYouRanked = remember(allLoadedPool, libraryItems, followedPeople, favoriteGenres) {
        rankForYouMedia(
            pool = allLoadedPool,
            libraryItems = libraryItems,
            followedPeople = followedPeople,
            favoriteGenres = favoriteGenres,
            limit = 14
        )
    }

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = {
                    isRefreshing = true
                    onRetry()
                },
                modifier = Modifier.fillMaxSize().widthIn(max = 1280.dp)
            ) {
            LazyColumn(
                state = homeListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
            // Quiet-Luxury Editorial Header: Profile + Luminous CINAR AI Crest • Centered Monogram • Glass Actions
            item {
                val isDarkHeader = MaterialTheme.colorScheme.background.luminance() < 0.5f
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val profileInteraction = remember { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .cinarPressScale(profileInteraction, 0.94f)
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = profileInteraction,
                                    indication = androidx.compose.foundation.LocalIndication.current,
                                    onClick = onOpenProfiles
                                )
                                .testTag("home_profile_switcher"),
                            contentAlignment = Alignment.Center
                        ) {
                            CinarProfileAvatar(
                                avatarResName = activeProfile?.avatarResName ?: "avatar_nuvio_royal",
                                avatarFilePath = activeProfile?.avatarFilePath,
                                avatarRemoteUrl = activeProfile?.avatarRemoteUrl,
                                contentDescription = activeProfile?.displayName ?: profileName,
                                sizeDp = 40.dp,
                                borderWidth = 1.6.dp
                            )
                        }

                        if (enableAi) {
                            val aiTopInteraction = remember { MutableInteractionSource() }
                            Surface(
                                onClick = onOpenAiHub,
                                interactionSource = aiTopInteraction,
                                shape = CircleShape,
                                color = Color(0xFF141A13),
                                border = BorderStroke(
                                    1.2.dp,
                                    Brush.sweepGradient(
                                        listOf(
                                            CinarOliveSoft,
                                            CinarChampagneGold.copy(alpha = 0.78f),
                                            CinarPureWhite.copy(alpha = 0.65f),
                                            CinarOliveSoft
                                        )
                                    )
                                ),
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .size(48.dp)
                                    .cinarPressScale(aiTopInteraction, 0.92f)
                                    .testTag("home_top_ai_crest_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.radialGradient(
                                                listOf(
                                                    CinarOliveSoft.copy(alpha = 0.30f),
                                                    Color.Transparent
                                                )
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CinarGlowIcon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = CinarStrings.t("ذكاء سينار", "CINAR AI"),
                                        tint = CinarPureWhite,
                                        iconSize = 20.dp
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CinarCrestLogo(sizeDp = 32.dp, showGlowRing = true, ringWidth = 1.1.dp)
                        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                            Text(
                                text = CinarStrings.t("سينار", "CINAR"),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = if (isArabic) 0.5.sp else 3.2.sp,
                                    lineHeight = 20.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = if (isArabic) "السينما الهادئة" else "QUIET CINEMA",
                                fontSize = 8.5.sp,
                                letterSpacing = if (isArabic) 0.3.sp else 1.6.sp,
                                fontWeight = FontWeight.Medium,
                                color = CinarOliveSoft
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GlassCircleIconButton(
                            icon = Icons.Rounded.Notifications,
                            contentDescription = CinarStrings.t("التقويم والتنبيهات", "Calendar"),
                            tint = if (isDarkHeader) CinarPureWhite else MaterialTheme.colorScheme.onBackground,
                            onClick = onOpenNotifications,
                            tag = "home_notifications_button"
                        )
                        GlassCircleIconButton(
                            icon = Icons.Rounded.Tune,
                            contentDescription = CinarStrings.t("الإعدادات", "Settings"),
                            tint = if (isDarkHeader) CinarPureWhite else MaterialTheme.colorScheme.onBackground,
                            onClick = onOpenCommandCenter,
                            tag = "home_command_center_button"
                        )
                    }
                }
            }

            // Dynamic Time-of-Day Greeting + Surprise Pick
            item(key = "home_greeting_strip") {
                CinarHomeGreetingStrip(
                    greeting = greetingText,
                    onPickSurprise = { showNightRoulette = true }
                )
            }

            // Modern Monochrome Category Pills
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.cinarIsolateHorizontalScroll()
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
                                .testTag("home_category_$id")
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

            // Sleek Quick-Jump Ribbon (Lead with ذكاء سينار, then Roulette, Swipe, Calendar, Addons & Academy)
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.cinarIsolateHorizontalScroll()
                ) {
                    if (enableAi) {
                        item {
                            QuickShortcutPill(
                                emoji = "✨",
                                label = CinarStrings.t("ذكاء سينار", "CINAR AI"),
                                onClick = onOpenAiHub,
                                tag = "home_quick_ai"
                            )
                        }
                    }
                    item {
                        QuickShortcutPill(
                            emoji = "🎯",
                            label = CinarStrings.t("قرعة السهرة", "Night Roulette"),
                            onClick = { if (allLoadedPool.isNotEmpty()) showNightRoulette = true },
                            tag = "home_quick_roulette"
                        )
                    }
                    item {
                        QuickShortcutPill(
                            emoji = "🎲",
                            label = CinarStrings.t("اسحب واكتشف", "Swipe Picks"),
                            onClick = onOpenSwipe,
                            tag = "home_quick_swipe"
                        )
                    }
                    item {
                        QuickShortcutPill(
                            emoji = "📅",
                            label = CinarStrings.t("التقويم", "Calendar"),
                            onClick = onOpenCalendar,
                            tag = "home_quick_calendar"
                        )
                    }
                    item {
                        QuickShortcutPill(
                            emoji = "🔌",
                            label = if (addonsCount > 0) CinarStrings.t("الإضافات ($addonsCount)", "Addons ($addonsCount)")
                            else CinarStrings.t("إضافة مصادر", "Setup Addons"),
                            onClick = onOpenAddonGuide,
                            tag = "home_quick_addons"
                        )
                    }
                    item {
                        QuickShortcutPill(
                            emoji = "🧭",
                            label = CinarStrings.t("تعليم سينار", "CINAR Guide"),
                            onClick = onOpenTour,
                            tag = "home_quick_tour"
                        )
                    }
                }
            }

            // Active Category Indicator Strip when filtering (Movies, Series, Anime, Mystery)
            if (activeCategory != "all") {
                item(key = "active_cat_banner_$activeCategory") {
                    val (catTitle, catCount) = when (activeCategory) {
                        "movies" -> CinarStrings.t("عالم الأفلام", "Movies Collection") to
                            allLoadedPool.count { it.type == MediaType.MOVIE }
                        "series" -> CinarStrings.t("عالم المسلسلات", "TV Series Collection") to
                            allLoadedPool.count { it.type == MediaType.SERIES }
                        "anime" -> CinarStrings.t("بوابة الأنمي الكاملة", "Full Anime Universe") to animePool.size
                        "mystery" -> CinarStrings.t("أعمال الغموض والتشويق", "Mystery & Suspense") to
                            allLoadedPool.count { it.isMysteryEntry() }
                        else -> "" to 0
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = accentPrimary.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, accentSecondary.copy(alpha = 0.42f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CinarGlowEmoji(
                                    emoji = when (activeCategory) {
                                        "anime" -> "⚡"
                                        "movies" -> "🎬"
                                        "series" -> "📺"
                                        else -> "🕵️"
                                    },
                                    sizeSp = 16,
                                    glowSizeDp = 24.dp
                                )
                                Column {
                                    Text(
                                        text = catTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CinarPureWhite
                                    )
                                    Text(
                                        text = if (activeCategory == "anime") {
                                            CinarStrings.t(
                                                "${animeSeriesList.size} مسلسل • ${animeMoviesList.size} فيلم • موسمي وتوب 10",
                                                "${animeSeriesList.size} series • ${animeMoviesList.size} movies • Seasonal & Top 10"
                                            )
                                        } else {
                                            CinarStrings.t("$catCount عمل مطابق جاهز للاستكشاف", "$catCount matching titles ready")
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                onClick = { activeCategory = "all" },
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
                                border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.18f)),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = CinarStrings.t("الكل", "Show All"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CinarPureWhite,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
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

                    LaunchedEffect(activeCategory) {
                        if (pagerState.currentPage != 0) {
                            pagerState.scrollToPage(0)
                        }
                    }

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

                    // Calm static hero framing to prevent continuous GPU scaling and keep scrolling silky smooth
                    val heroMotion = 0f

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val isWideViewport = maxWidth >= 600.dp
                            val heroCardHeight = if (isWideViewport) 416.dp else 432.dp
                            val miniPosterWidth = if (isWideViewport) 82.dp else 68.dp

                            HorizontalPager(
                                state = pagerState,
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                pageSpacing = 14.dp,
                                modifier = Modifier.cinarIsolateHorizontalScroll()
                            ) { page ->
                                val item = filteredHero[page]
                                val rawOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                                val pageOffset = rawOffset.absoluteValue
                                val isActiveSlide = page == pagerState.currentPage && pageOffset < 0.35f
                                val heroInteraction = remember { MutableInteractionSource() }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = heroCardHeight, max = 468.dp)
                                        .graphicsLayer {
                                            val scale = 1f - (pageOffset * 0.055f).coerceIn(0f, 0.09f)
                                            scaleX = scale
                                            scaleY = scale
                                            alpha = 1f - (pageOffset * 0.25f).coerceIn(0f, 0.35f)
                                        }
                                        .cinarPressScale(heroInteraction, 0.985f)
                                        .clip(RoundedCornerShape(30.dp))
                                        .then(
                                            if (isActiveSlide) {
                                                Modifier
                                                    .cinarAnimatedLuxuryBorder(cornerRadius = 30.dp, borderWidth = 1.4.dp)
                                                    .cinarViewfinderCorners(
                                                        color = CinarPureWhite.copy(alpha = 0.42f),
                                                        cornerLength = 15.dp,
                                                        inset = 12.dp,
                                                        strokeWidth = 1.3.dp
                                                    )
                                            } else {
                                                Modifier.border(
                                                    1.dp,
                                                    Brush.linearGradient(
                                                        listOf(
                                                            CinarOliveSoft.copy(alpha = 0.44f),
                                                            Color.White.copy(alpha = 0.16f),
                                                            CinarWarmStone.copy(alpha = 0.36f)
                                                        )
                                                    ),
                                                    RoundedCornerShape(30.dp)
                                                )
                                            }
                                        )
                                        .clickable(interactionSource = heroInteraction, indication = null) { onItemClick(item) }
                                ) {
                                    // Gentle Ken Burns Animated Backdrop (minimal motion for portrait-safe anime frames)
                                    val heroHasLandscape = !item.backdropUrl.isNullOrBlank() && item.backdropUrl != item.posterUrl
                                    CinarArtworkImage(
                                        item = item,
                                        preferBackdrop = true,
                                        contentDescription = item.title,
                                        modifier = Modifier
                                            .matchParentSize()
                                            .graphicsLayer {
                                                val maxKb = if (heroHasLandscape) 0.06f else 0.02f
                                                val kbScale = if (isActiveSlide && !reducedMotion) 1f + maxKb * heroMotion else 1f
                                                scaleX = kbScale
                                                scaleY = kbScale
                                                val shift = if (heroHasLandscape) 14f else 0f
                                                translationX = (rawOffset * -24f) + if (isActiveSlide && !reducedMotion) (heroMotion - 0.5f) * shift else 0f
                                            }
                                    )
                                    // High-contrast top & bottom cinema scrim so bright posters never wash out text or pills
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .background(
                                                Brush.radialGradient(
                                                    colors = listOf(
                                                        if (posterStyle.dynamicBackdropTint) accentPrimary.copy(alpha = 0.14f) else Color.Transparent,
                                                        Color.Transparent
                                                    ),
                                                    center = Offset(140f, 100f),
                                                    radius = 650f
                                                )
                                            )
                                            .background(
                                                Brush.verticalGradient(
                                                    colorStops = arrayOf(
                                                        0.0f to Color.Black.copy(alpha = 0.48f),
                                                        0.24f to Color.Black.copy(alpha = 0.16f),
                                                        0.50f to Color.Black.copy(alpha = 0.46f),
                                                        0.76f to Color(0xD9070807),
                                                        1.0f to Color(0xFA050605)
                                                    )
                                                )
                                            )
                                    )

                                    // Collision-free vertical structure: Top row (status + rating vs mini poster) + guaranteed gap + Bottom metadata
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = heroCardHeight)
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            FlowRow(
                                                modifier = Modifier.weight(1f),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = Color(0xE00A0C0B),
                                                    border = BorderStroke(
                                                        0.9.dp,
                                                        if (item.isPlayableBuiltIn) CinarOliveSoft.copy(alpha = 0.68f) else CinarWarmStone.copy(alpha = 0.50f)
                                                    )
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(6.dp)
                                                                .clip(CircleShape)
                                                                .background(if (item.isPlayableBuiltIn) CinarOliveSoft else CinarChampagneGold)
                                                        )
                                                        Text(
                                                            text = if (item.isPlayableBuiltIn) {
                                                                CinarStrings.t("تشغيل فوري", "Instant Play")
                                                            } else {
                                                                CinarStrings.t("مختار", "Featured")
                                                            },
                                                            color = CinarPureWhite,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                                CinarRatingPill(item.rating)
                                            }

                                            // Floating 3D Miniature Portrait Poster safely anchored in Top Row
                                            Surface(
                                                shape = RoundedCornerShape(16.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                border = BorderStroke(
                                                    1.2.dp,
                                                    Brush.verticalGradient(listOf(CinarChampagneGold.copy(alpha = 0.78f), accentSecondary.copy(alpha = 0.45f)))
                                                ),
                                                shadowElevation = 16.dp,
                                                modifier = Modifier
                                                    .width(miniPosterWidth)
                                                    .aspectRatio(0.68f)
                                                    .graphicsLayer {
                                                        translationX = rawOffset * 20f
                                                        translationY = if (isActiveSlide && !reducedMotion) (heroMotion - 0.5f) * -6f else 0f
                                                    }
                                            ) {
                                                CinarArtworkImage(
                                                    item = item,
                                                    preferBackdrop = false,
                                                    contentDescription = item.title,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }

                                        Spacer(Modifier.height(14.dp))

                                        // Bottom Luxury Title, High-Contrast Pills & Action Bar
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                item { CinarMetaPill(item.year.toString(), accent = CinarPureWhite, onArtwork = true) }
                                                item { CinarMetaPill(item.type.label(isArabic), accent = CinarPureWhite, onArtwork = true) }
                                                item {
                                                    val durationBadge = if (item.type == MediaType.SERIES && item.seasonsCount > 1) {
                                                        CinarStrings.t("${item.seasonsCount} مواسم", "${item.seasonsCount} Seasons")
                                                    } else {
                                                        CinarStrings.t("${item.runtimeMinutes} د", "${item.runtimeMinutes}m")
                                                    }
                                                    CinarMetaPill(durationBadge, onArtwork = true)
                                                }
                                                if (item.atmosphereTag.isNotBlank()) {
                                                    item { CinarMetaPill(item.atmosphereTag, accent = CinarChampagneGold, onArtwork = true) }
                                                }
                                                items(item.genres.take(2)) { g -> CinarMetaPill(g, onArtwork = true) }
                                            }
                                            val heroLogoUrl = item.titleLogoUrl
                                            var heroLogoFailed by remember(heroLogoUrl) { mutableStateOf(false) }
                                            if (displaySettings.showTitleLogo && !heroLogoUrl.isNullOrBlank() && !heroLogoFailed) {
                                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Text(
                                                        text = CinarStrings.t("عرض سينار الحصري", "CINAR PREMIERE"),
                                                        style = cinarOliveStoneGlowText(
                                                            MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                            isDarkSurface = true
                                                        ),
                                                        letterSpacing = if (isArabic) 0.4.sp else 2.2.sp,
                                                        color = CinarChampagneGold
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth(0.76f)
                                                            .heightIn(min = 46.dp, max = 76.dp),
                                                        contentAlignment = Alignment.CenterStart
                                                    ) {
                                                        AsyncImage(
                                                            model = heroLogoUrl,
                                                            contentDescription = item.title,
                                                            contentScale = ContentScale.Fit,
                                                            alignment = Alignment.CenterStart,
                                                            onError = { heroLogoFailed = true },
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .heightIn(max = 72.dp)
                                                        )
                                                    }
                                                }
                                            } else {
                                                if (displaySettings.showTitleLogo) {
                                                    Text(
                                                        text = CinarStrings.t("عرض سينار الحصري", "CINAR PREMIERE"),
                                                        style = cinarOliveStoneGlowText(
                                                            MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                            isDarkSurface = true
                                                        ),
                                                        letterSpacing = if (isArabic) 0.4.sp else 2.2.sp,
                                                        color = CinarChampagneGold
                                                    )
                                                }
                                                Text(
                                                    text = item.title,
                                                    style = if (displaySettings.showTitleLogo) {
                                                        cinarRoyalGlowText(
                                                            MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                                                            crimsonAlpha = 0.62f,
                                                            blurRadius = 5f
                                                        )
                                                    } else {
                                                        MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                                                    },
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = item.synopsis,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Color.White.copy(alpha = 0.88f),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                CinarGradientButton(
                                                    text = CinarStrings.t("شاهد الآن", "Watch Now"),
                                                    onClick = { onPlayNow(item) },
                                                    tag = "hero_watch_button",
                                                    modifier = Modifier.weight(1f)
                                                )
                                                GlassCircleIconButton(
                                                    icon = Icons.Rounded.PlayCircle,
                                                    contentDescription = CinarStrings.t("الإعلان الرسمي", "Official Trailer"),
                                                    tint = CinarChampagneGold,
                                                    onClick = { onOpenTrailer(item) },
                                                    tag = "hero_trailer_button"
                                                )
                                                GlassCircleIconButton(
                                                    icon = Icons.Rounded.BookmarkAdd,
                                                    contentDescription = CinarStrings.t("إضافة للقائمة", "Add to watchlist"),
                                                    onClick = { onAddWatchlist(item, LibraryStatus.WATCHLIST) },
                                                    tag = "hero_watchlist_button"
                                                )
                                                GlassCircleIconButton(
                                                    icon = Icons.Rounded.Info,
                                                    contentDescription = CinarStrings.t("التفاصيل", "Details"),
                                                    onClick = { onItemClick(item) },
                                                    tag = "hero_info_button"
                                                )
                                            }
                                        }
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
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${(pagerState.currentPage + 1).toString().padStart(2, '0')} / ${filteredHero.size.toString().padStart(2, '0')}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CinarWarmStone,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 1.sp
                                )
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    repeat(filteredHero.size) { index ->
                                        val active = pagerState.currentPage == index
                                        val dotWidth by animateDpAsState(
                                            targetValue = if (active) 26.dp else 7.dp,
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
                                                .padding(horizontal = 3.dp, vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .height(5.dp)
                                                    .width(dotWidth)
                                                    .clip(RoundedCornerShape(50))
                                                    .background(
                                                        if (active) Brush.horizontalGradient(listOf(CinarPureWhite, CinarOliveSoft))
                                                        else Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.22f)))
                                                    )
                                            )
                                        }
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
                    CinarHomeSkeleton()
                }
            } else if (state.popularMovies.isEmpty() && state.trendingShows.isEmpty()) {
                item {
                    CinarLuxuryGlassCard(
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CinarCrestLogo(sizeDp = 52.dp, showGlowRing = true)
                            Text(
                                text = CinarStrings.t("تعذّر تحميل العروض حالياً", "Unable to load titles right now"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = CinarPureWhite
                            )
                            Text(
                                text = CinarStrings.t(
                                    "تحقق من الاتصال بالإنترنت أو إعداد مفتاح TMDB ثم أعد المحاولة.",
                                    "Check your connection or TMDB key and try again."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            CinarGradientButton(
                                text = CinarStrings.t("إعادة المحاولة", "Retry"),
                                onClick = onRetry
                            )
                        }
                    }
                }
            }

            // Netflix-Speed 1-Tap Resume Card for most recent watch in active category
            val latestProgress = activeWatchProgress.firstOrNull()
            val latestMedia = latestProgress?.let { prog ->
                allLoadedPool.firstOrNull { it.id == prog.mediaId } ?: MediaItem(
                    id = prog.mediaId,
                    title = prog.title,
                    posterUrl = prog.posterUrl,
                    backdropUrl = null,
                    type = MediaType.entries.firstOrNull { it.name == prog.mediaType } ?: MediaType.MOVIE
                )
            }
            if (latestProgress != null && latestMedia != null) {
                item {
                    val pct = if (latestProgress.durationMs > 0L) {
                        (latestProgress.positionMs.toFloat() / latestProgress.durationMs).coerceIn(0.04f, 1f)
                    } else 0.1f
                    CinarLuxuryGlassCard(
                        onClick = { onPlayNow(latestMedia) },
                        shape = RoundedCornerShape(24.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.96f),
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
                                        CinarMetaPill(CinarStrings.t("استئناف سريع", "Quick Resume"), accent = CinarChampagneGold)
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
                                        .background(CinarOliveSoft)
                                )
                            }
                        }
                    }
                }
            }

            // Interactive CINAR Tonight's Cinema Compass (Real Catalog Quick Filters + Instant Curator)
            if (allLoadedPool.isNotEmpty()) {
                item(key = "home_cinema_compass") {
                    val compassPool = remember(allLoadedPool, animePool, activeCategory) {
                        when (activeCategory) {
                            "movies" -> allLoadedPool.filter { it.type == MediaType.MOVIE }
                            "series" -> allLoadedPool.filter { it.type == MediaType.SERIES }
                            "anime" -> animePool
                            "mystery" -> allLoadedPool.filter { it.isMysteryEntry() }
                            else -> allLoadedPool
                        }
                    }
                    val compassMatches = remember(compassPool, compassFilter) {
                        when (compassFilter) {
                            "short_ep" -> compassPool.filter { it.runtimeMinutes in 1..48 || it.isAnimeEntry() }.sortedByDescending { it.rating }.take(12)
                            "quick" -> compassPool.filter { it.runtimeMinutes in 1..95 }.sortedByDescending { it.rating }.take(12)
                            "classic" -> compassPool.filter { it.runtimeMinutes in 96..130 }.sortedByDescending { it.rating }.take(12)
                            "epic" -> compassPool.filter { it.runtimeMinutes > 130 }.sortedByDescending { it.rating }.take(12)
                            "mood_chill" -> compassPool.filter {
                                it.genres.any { g -> g.contains("دراما") || g.contains("Drama") || g.contains("خيال") || g.contains("Sci-Fi") }
                            }.sortedByDescending { it.rating }.take(12)
                            "mood_thrill" -> compassPool.filter {
                                it.isMysteryEntry() || it.genres.any { g -> g.contains("أكشن") || g.contains("Action") || g.contains("إثارة") || g.contains("Thriller") }
                            }.sortedByDescending { it.rating }.take(12)
                            "top_rated" -> compassPool.filter { it.rating >= 8.0 }.sortedByDescending { it.rating }.take(12)
                            "fresh" -> compassPool.filter { it.year >= 2024 }.sortedByDescending { it.year }.take(12)
                            "instant" -> compassPool.filter { it.isPlayableBuiltIn }.ifEmpty { compassPool.sortedByDescending { it.rating } }.take(12)
                            else -> emptyList()
                        }
                    }
                    val currentHour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
                    val timeGreeting = when (currentHour) {
                        in 5..11 -> CinarStrings.t("صباح سينمائي رايق", "Morning Cinema")
                        in 12..16 -> CinarStrings.t("استراحة الظهيرة", "Afternoon Reel")
                        in 17..21 -> CinarStrings.t("سهرة المساء الفاخرة", "Evening Premiere")
                        else -> CinarStrings.t("سينما منتصف الليل", "Late Night Reel")
                    }
                    val compassChips = listOf(
                        Triple("short_ep", "⚡", CinarStrings.t("أقل من ٤٥ د", "< 45m")),
                        Triple("quick", "⏱️", CinarStrings.t("ساعة ونصف", "~90m")),
                        Triple("epic", "🎞️", CinarStrings.t("سهرة كاملة +130 د", "Epic 130m+")),
                        Triple("mood_chill", "🌙", CinarStrings.t("هادي وعميق", "Calm & Deep")),
                        Triple("mood_thrill", "🔥", CinarStrings.t("حماس وتشويق", "Thrill & Action")),
                        Triple("top_rated", "⭐", CinarStrings.t("روائع +٨.٠", "8.0+ Gems")),
                        Triple("fresh", "🆕", CinarStrings.t("إصدارات ٢٠٢٤+", "2024+ Fresh"))
                    )

                    CinarLuxuryGlassCard(
                        shape = RoundedCornerShape(24.dp),
                        accentPrimary = Color(0xFF7B8772),
                        accentSecondary = Color(0xFF9E9A8F),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.90f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("home_cinema_compass_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFF6E7866).copy(alpha = 0.16f),
                                            Color.Transparent,
                                            Color(0xFF9E9A8F).copy(alpha = 0.08f)
                                        )
                                    )
                                )
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    CinarGlowEmoji(emoji = "🧭", sizeSp = 18, glowSizeDp = 28.dp)
                                    Column {
                                        Text(
                                            text = timeGreeting,
                                            style = cinarOliveStoneGlowText(
                                                MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                isDarkSurface = MaterialTheme.colorScheme.background.luminance() < 0.45f
                                            ),
                                            color = CinarPureWhite
                                        )
                                        Text(
                                            text = CinarStrings.t(
                                                "${compassPool.size} عمل متاح • اختر حسب وقت فراغك ومزاجك",
                                                "${compassPool.size} titles ready • pick by time & mood"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CinarPureWhite.copy(alpha = 0.78f)
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { showNightRoulette = true },
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFF283024),
                                    border = BorderStroke(0.9.dp, Color(0xFF8C9782).copy(alpha = 0.65f)),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = CinarPureWhite, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = CinarStrings.t("اختَر لي", "Pick"),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = CinarPureWhite
                                        )
                                    }
                                }
                            }

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.cinarIsolateHorizontalScroll()
                            ) {
                                items(compassChips, key = { it.first }, contentType = { "compass_chip" }) { (key, emoji, label) ->
                                    val selected = compassFilter == key
                                    val chipInteraction = remember { MutableInteractionSource() }
                                    Surface(
                                        onClick = { compassFilter = if (selected) "none" else key },
                                        interactionSource = chipInteraction,
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) Color(0xFF2B3327) else MaterialTheme.colorScheme.background.copy(alpha = 0.56f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) Color(0xFF8C9782) else Color.White.copy(alpha = 0.14f)
                                        ),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .cinarPressScale(chipInteraction, 0.94f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            CinarGlowEmoji(emoji = emoji, sizeSp = 13, glowSizeDp = 20.dp)
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                                color = if (selected) CinarPureWhite else CinarPureWhite.copy(alpha = 0.84f)
                                            )
                                        }
                                    }
                                }
                            }

                            AnimatedVisibility(
                                visible = compassMatches.isNotEmpty(),
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = CinarStrings.t("نتائج البوصلة (${compassMatches.size})", "Compass Matches (${compassMatches.size})"),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFB8B4A8)
                                        )
                                        Text(
                                            text = CinarStrings.t("إغلاق", "Hide"),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color(0xFF8C9782),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clickable { compassFilter = "none" }
                                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                        )
                                    }
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(posterSpacing),
                                        modifier = Modifier.cinarIsolateHorizontalScroll()
                                    ) {
                                        items(compassMatches, key = { "cmp_${it.id}" }) { match ->
                                            CinarPosterCard(
                                                item = match,
                                                onClick = { onItemClick(match) },
                                                onLongClick = { onItemLongClick(match) },
                                                widthDp = 122.dp,
                                                showMatchBadge = true
                                            )
                                        }
                                    }
                                    if (enableAi) {
                                        val vibeDesc = when (compassFilter) {
                                            "quick" -> CinarStrings.t("فيلم قصير وممتع أقل من 95 دقيقة مناسب لـ $timeGreeting", "great movie under 95 minutes for $timeGreeting")
                                            "classic" -> CinarStrings.t("فيلم متوازن بين 95 و130 دقيقة بجودة عالية", "balanced 95-130 minute acclaimed movie")
                                            "epic" -> CinarStrings.t("عمل سينمائي ملحمي أكثر من 130 دقيقة يشد الانتباه", "epic 130m+ masterpiece")
                                            "top_rated" -> CinarStrings.t("تحف سينمائية بتقييم أعلى من 8.0", "masterpiece rated above 8.0")
                                            "fresh" -> CinarStrings.t("أفضل الإصدارات الحديثة من 2024 وأحدث", "best fresh 2024+ releases")
                                            else -> CinarStrings.t("أفضل سهرة تناسب $timeGreeting", "best pick for $timeGreeting")
                                        }
                                        Surface(
                                            onClick = { onOpenVibe(vibeDesc) },
                                            shape = RoundedCornerShape(16.dp),
                                            color = Color(0xFF1D231A),
                                            border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.52f)),
                                            modifier = Modifier.fillMaxWidth().height(48.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CinarOliveSoft, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    text = CinarStrings.t("اسأل سينار AI عن هذا المزاج", "Ask CINAR AI for this mood"),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = CinarPureWhite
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

            // CINAR AI now lives elegantly in the Top Header Crest & Mood Hub so poster feeds stay pure & uninterrupted.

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
                            CinarMetaPill(CinarStrings.t("تعلّم", "Learn"), accent = CinarChampagneGold)
                        }
                    }
                }
            }

            // Category-Aware Dynamic Sections
            if (activeCategory == "anime") {
                if (activeWatchProgress.isNotEmpty()) {
                    item(key = "anime_continue") {
                        ContinueWatchingRowSection(
                            progressList = activeWatchProgress,
                            allLoadedPool = allLoadedPool,
                            accentPrimary = accentPrimary,
                            onPlayNow = onPlayNow
                        )
                    }
                }
                if (state.topAnime.isNotEmpty()) {
                    item(key = "anime_top10") {
                        val rowState = rememberLazyListState()
                        CinarPosterPrefetchEffect(rowState, state.topAnime)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.cinarOutgoingSectionBlur(homeListState, "anime_top10", reducedMotion)
                        ) {
                            SectionHeader(
                                title = CinarStrings.t("توب 10 أنمي", "Top 10 Anime"),
                                subtitle = CinarStrings.t("الأعلى تقييماً", "Highest Rated")
                            )
                            LazyRow(
                                state = rowState,
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.cinarIsolateHorizontalScroll()
                            ) {
                                items(state.topAnime.distinctBy { it.id }.take(10).withIndex().toList(), key = { it.value.id }) { (idx, item) ->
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
                if (state.seasonalAnime.isNotEmpty()) {
                    item(key = "anime_seasonal") {
                        val rowState = rememberLazyListState()
                        CinarPosterPrefetchEffect(rowState, state.seasonalAnime)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.cinarOutgoingSectionBlur(homeListState, "anime_seasonal", reducedMotion)
                        ) {
                            SectionHeader(
                                title = CinarStrings.t("أنمي الموسم الحالي", "Seasonal Anime"),
                                subtitle = CinarStrings.t("يعرض الآن", "Airing Now")
                            )
                            LazyRow(
                                state = rowState,
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(posterSpacing),
                                modifier = Modifier.cinarIsolateHorizontalScroll()
                            ) {
                                items(state.seasonalAnime.distinctBy { it.id }, key = { "sea_${it.id}" }) { item ->
                                    CinarPosterCard(item = item, onClick = { onItemClick(item) }, onLongClick = { onItemLongClick(item) }, showMatchBadge = true)
                                }
                            }
                        }
                    }
                }
                if (animeMoviesList.isNotEmpty()) {
                    item(key = "anime_movies") {
                        val rowState = rememberLazyListState()
                        CinarPosterPrefetchEffect(rowState, animeMoviesList)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.cinarOutgoingSectionBlur(homeListState, "anime_movies", reducedMotion)
                        ) {
                            SectionHeader(
                                title = CinarStrings.t("أفلام الأنمي", "Anime Movies"),
                                subtitle = CinarStrings.t("روائع سينمائية", "Cinema Features")
                            )
                            LazyRow(
                                state = rowState,
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(posterSpacing),
                                modifier = Modifier.cinarIsolateHorizontalScroll()
                            ) {
                                items(animeMoviesList.distinctBy { it.id }, key = { "amov_${it.id}" }) { item ->
                                    CinarPosterCard(item = item, onClick = { onItemClick(item) }, onLongClick = { onItemLongClick(item) }, showMatchBadge = true)
                                }
                            }
                        }
                    }
                }
                if (animeSeriesList.isNotEmpty()) {
                    item(key = "anime_series") {
                        val rowState = rememberLazyListState()
                        CinarPosterPrefetchEffect(rowState, animeSeriesList)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.cinarOutgoingSectionBlur(homeListState, "anime_series", reducedMotion)
                        ) {
                            SectionHeader(
                                title = CinarStrings.t("مسلسلات الأنمي", "Anime Series"),
                                subtitle = CinarStrings.t("مواسم وحلقات", "Full Series"),
                                actionText = CinarStrings.t("اكتشف المزيد", "Explore"),
                                onActionClick = onOpenSwipe
                            )
                            LazyRow(
                                state = rowState,
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(posterSpacing),
                                modifier = Modifier.cinarIsolateHorizontalScroll()
                            ) {
                                items(animeSeriesList.distinctBy { it.id }, key = { "aser_${it.id}" }) { item ->
                                    CinarPosterCard(item = item, onClick = { onItemClick(item) }, onLongClick = { onItemLongClick(item) }, showMatchBadge = true)
                                }
                            }
                        }
                    }
                }
                val animeStudios = state.studios.filter { it.isAnimeStudio }
                if (animeStudios.isNotEmpty()) {
                    item(key = "anime_studios") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(
                                title = CinarStrings.t("استوديوهات ومنصات الأنمي", "Anime Studios & Hubs"),
                                subtitle = CinarStrings.t("Crunchyroll، MAPPA وجيبلي", "Crunchyroll, MAPPA & Ghibli"),
                                actionText = CinarStrings.t("عرض الكل", "Open Hub"),
                                onActionClick = { animeStudios.firstOrNull()?.let(onStudioClick) }
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.cinarIsolateHorizontalScroll()
                            ) {
                                items(animeStudios.distinctBy { it.id }, key = { it.id }) { studio ->
                                    CinarStudioTileCard(
                                        studio = studio,
                                        onClick = { onStudioClick(studio) },
                                        previewPosters = state.studioPreviewPosters[studio.id].orEmpty()
                                    )
                                }
                            }
                        }
                    }
                }
                val animeShowcase = animePool.sortedByDescending { it.rating }.take(10)
                if (animeShowcase.isNotEmpty()) {
                    item(key = "anime_showcase") {
                        ShowcaseCarouselSection(
                            title = CinarStrings.t("عروض الأنمي المختارة", "Anime Showcase"),
                            items = animeShowcase,
                            isArabic = isArabic,
                            accentPrimary = accentPrimary,
                            accentSecondary = accentSecondary,
                            onItemClick = onItemClick
                        )
                    }
                }
                val animeCal = state.upcomingCalendar.filter { it.mediaType == MediaType.ANIME }
                if (animeCal.isNotEmpty()) {
                    item(key = "anime_calendar") {
                        UpcomingCalendarSection(
                            title = CinarStrings.t("مواعيد الأنمي الموسمية", "Anime Airing Schedule"),
                            subtitle = CinarStrings.t("يعرض حالياً", "This Season"),
                            items = animeCal,
                            accentPrimary = accentPrimary,
                            accentSecondary = accentSecondary,
                            onOpenCalendar = onOpenCalendar
                        )
                    }
                }
            } else {
                effectiveOrder.forEach { sectionKey ->
                    when (sectionKey) {
                        "continue" -> {
                            if (activeWatchProgress.isNotEmpty()) {
                                item(key = "sec_continue_$activeCategory") {
                                    ContinueWatchingRowSection(
                                        progressList = activeWatchProgress,
                                        allLoadedPool = allLoadedPool,
                                        accentPrimary = accentPrimary,
                                        onPlayNow = onPlayNow
                                    )
                                }
                            }
                            val (bywAnchor, bywItems) = becauseYouWatched
                            if (activeCategory == "all" && bywAnchor != null && bywItems.isNotEmpty()) {
                                item(key = "sec_because_you_watched_${bywAnchor.id}") {
                                    CinarBecauseYouWatchedRow(
                                        anchor = bywAnchor,
                                        items = bywItems,
                                        onItemClick = onItemClick,
                                        onItemLongClick = onItemLongClick
                                    )
                                }
                            }
                            if (activeCategory == "all" && forYouRanked.isNotEmpty()) {
                                item(key = "sec_for_you_ranked") {
                                    val forYouRowState = rememberLazyListState()
                                    CinarPosterPrefetchEffect(forYouRowState, forYouRanked)
                                    Column(
                                        modifier = Modifier.testTag("home_for_you_section"),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        SectionHeader(
                                            title = CinarStrings.t("مختارات لك", "Picked For You"),
                                            subtitle = if (followedPeople.isNotEmpty()) {
                                                CinarStrings.t(
                                                    "بناءً على مكتبتك ومبدعيك المتابَعين",
                                                    "Based on your library & followed creators"
                                                )
                                            } else {
                                                CinarStrings.t(
                                                    "مرتبة حسب ذوقك وتقييمك",
                                                    "Ranked for your taste"
                                                )
                                            }
                                        )
                                        LazyRow(
                                            state = forYouRowState,
                                            contentPadding = PaddingValues(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(posterSpacing),
                                            modifier = Modifier.cinarIsolateHorizontalScroll()
                                        ) {
                                            items(forYouRanked, key = { "fy_${it.id}" }) { media ->
                                                CinarPosterCard(
                                                    item = media,
                                                    onClick = { onItemClick(media) },
                                                    onLongClick = { onItemLongClick(media) },
                                                    showMatchBadge = true
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        "top10_movies" -> if (activeCategory == "all" || activeCategory == "movies" || activeCategory == "mystery") {
                            val list = when (activeCategory) {
                                "mystery" -> (state.topRatedMovies + state.popularMovies).filter { it.isMysteryEntry() }.distinctBy { it.id }
                                else -> state.topRatedMovies.filter { it.type == MediaType.MOVIE }
                            }
                            if (list.isNotEmpty()) {
                                val secKey = "sec_top10_movies_$activeCategory"
                                item(key = secKey) {
                                    val rowState = rememberLazyListState()
                                    CinarPosterPrefetchEffect(rowState, list)
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.cinarOutgoingSectionBlur(homeListState, secKey, reducedMotion)
                                    ) {
                                        SectionHeader(
                                            title = if (activeCategory == "mystery") CinarStrings.t("توب الغموض والتشويق", "Top Mystery & Suspense") else CinarStrings.t("توب الأفلام", "Top 10 Movies"),
                                            subtitle = CinarStrings.t("على مرّ السنين", "All Time")
                                        )
                                        LazyRow(
                                            state = rowState,
                                            contentPadding = PaddingValues(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.cinarIsolateHorizontalScroll()
                                        ) {
                                            items(list.distinctBy { it.id }.take(10).withIndex().toList(), key = { it.value.id }) { (idx, item) ->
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
                        }

                        "top10_series" -> if (activeCategory == "all" || activeCategory == "series" || activeCategory == "mystery") {
                            val list = when (activeCategory) {
                                "mystery" -> (state.topRatedSeries + state.trendingShows).filter { it.type == MediaType.SERIES && it.isMysteryEntry() }.distinctBy { it.id }
                                else -> state.topRatedSeries.filter { it.type == MediaType.SERIES }
                            }
                            if (list.isNotEmpty()) {
                                val secKey = "sec_top10_series_$activeCategory"
                                item(key = secKey) {
                                    val rowState = rememberLazyListState()
                                    CinarPosterPrefetchEffect(rowState, list)
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.cinarOutgoingSectionBlur(homeListState, secKey, reducedMotion)
                                    ) {
                                        SectionHeader(
                                            title = if (activeCategory == "mystery") CinarStrings.t("مسلسلات غموض لا تُفوّت", "Top Mystery Series") else CinarStrings.t("توب المسلسلات", "Top 10 Series"),
                                            subtitle = CinarStrings.t("على مرّ السنين", "All Time")
                                        )
                                        LazyRow(
                                            state = rowState,
                                            contentPadding = PaddingValues(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.cinarIsolateHorizontalScroll()
                                        ) {
                                            items(list.distinctBy { it.id }.take(10).withIndex().toList(), key = { it.value.id }) { (idx, item) ->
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
                        }

                        "classics" -> if (activeCategory != "anime") {
                            val list = when (activeCategory) {
                                "movies" -> state.classics.filter { it.type == MediaType.MOVIE }
                                "series" -> state.classics.filter { it.type == MediaType.SERIES }
                                "mystery" -> state.classics.filter { it.isMysteryEntry() }
                                else -> state.classics
                            }
                            if (list.isNotEmpty()) {
                                val secKey = "sec_classics_$activeCategory"
                                item(key = secKey) {
                                    val rowState = rememberLazyListState()
                                    CinarPosterPrefetchEffect(rowState, list)
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.cinarOutgoingSectionBlur(homeListState, secKey, reducedMotion)
                                    ) {
                                        SectionHeader(
                                            title = CinarStrings.t("كلاسيكيات لا تُنسى", "Timeless Classics"),
                                            subtitle = CinarStrings.t("من روائع السينما", "Cinema Heritage")
                                        )
                                        LazyRow(
                                            state = rowState,
                                            contentPadding = PaddingValues(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(posterSpacing),
                                            modifier = Modifier.cinarIsolateHorizontalScroll()
                                        ) {
                                            items(list.distinctBy { it.id }, key = { it.id }) { item ->
                                                CinarPosterCard(item = item, onClick = { onItemClick(item) }, onLongClick = { onItemLongClick(item) })
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        "people" -> if (activeCategory == "all" && state.people.isNotEmpty()) {
                            item(key = "sec_people") {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.cinarOutgoingSectionBlur(homeListState, "sec_people", reducedMotion)
                                ) {
                                    SectionHeader(
                                        title = CinarStrings.t("نجوم ومخرجون", "Directors & Actors"),
                                        subtitle = CinarStrings.t("أبرز الأسماء", "Featured Talent")
                                    )
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.cinarIsolateHorizontalScroll()
                                    ) {
                                        items(state.people.distinctBy { it.id }, key = { it.id }) { person ->
                                            CinarPersonCard(person = person, onClick = { onPersonClick(person) })
                                        }
                                    }
                                }
                            }
                        }

                        "studios" -> {
                            val studiosList = when (activeCategory) {
                                "movies" -> state.studios.filter { it.id in setOf("warner", "a24", "netflix", "disney", "prime", "paramount", "appletv") }
                                "series" -> state.studios.filter { !it.isAnimeStudio && it.id != "a24" }
                                else -> state.studios
                            }
                            if (studiosList.isNotEmpty()) {
                                val secKey = "sec_studios_$activeCategory"
                                item(key = secKey) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.cinarOutgoingSectionBlur(homeListState, secKey, reducedMotion)
                                    ) {
                                        SectionHeader(
                                            title = CinarStrings.t("الشبكات والاستوديوهات العالمية", "Networks & Studios"),
                                            subtitle = CinarStrings.t("نتفلكس، HBO، Apple TV+، Disney+ والأنمي", "Netflix, HBO, Apple TV+, Disney+ & Anime"),
                                            actionText = CinarStrings.t("تصفّح الكل", "All Hubs"),
                                            onActionClick = { studiosList.firstOrNull()?.let(onStudioClick) }
                                        )
                                        LazyRow(
                                            contentPadding = PaddingValues(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.cinarIsolateHorizontalScroll()
                                        ) {
                                            items(studiosList.distinctBy { it.id }, key = { it.id }) { studio ->
                                                CinarStudioTileCard(
                                                    studio = studio,
                                                    onClick = { onStudioClick(studio) },
                                                    previewPosters = state.studioPreviewPosters[studio.id].orEmpty()
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        "movies" -> if (activeCategory == "all" || activeCategory == "movies" || activeCategory == "mystery") {
                            val list = when (activeCategory) {
                                "mystery" -> state.popularMovies.filter { it.isMysteryEntry() }
                                else -> state.popularMovies.filter { it.type == MediaType.MOVIE }
                            }
                            if (list.isNotEmpty()) {
                                val secKey = "sec_movies_$activeCategory"
                                item(key = secKey) {
                                    val rowState = rememberLazyListState()
                                    CinarPosterPrefetchEffect(rowState, list)
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.cinarOutgoingSectionBlur(homeListState, secKey, reducedMotion)
                                    ) {
                                        SectionHeader(
                                            title = if (activeCategory == "mystery") CinarStrings.t("أفلام غموض وتشويق", "Mystery Movies") else CinarStrings.t("أفلام رائجة الآن", "Popular Movies"),
                                            actionText = CinarStrings.t("اسحب للاكتشاف", "Swipe"),
                                            onActionClick = onOpenSwipe
                                        )
                                        LazyRow(
                                            state = rowState,
                                            contentPadding = PaddingValues(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(posterSpacing),
                                            modifier = Modifier.cinarIsolateHorizontalScroll()
                                        ) {
                                            items(list.distinctBy { it.id }, key = { it.id }) { item ->
                                                CinarPosterCard(item = item, onClick = { onItemClick(item) }, onLongClick = { onItemLongClick(item) }, showMatchBadge = true)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        "trending" -> if (activeCategory == "all" || activeCategory == "series" || activeCategory == "mystery") {
                            val list = when (activeCategory) {
                                "series" -> state.trendingShows.filter { it.type == MediaType.SERIES }
                                "mystery" -> state.trendingShows.filter { it.isMysteryEntry() }
                                else -> state.trendingShows
                            }
                            if (list.isNotEmpty()) {
                                val secKey = "sec_trending_$activeCategory"
                                item(key = secKey) {
                                    val rowState = rememberLazyListState()
                                    CinarPosterPrefetchEffect(rowState, list)
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.cinarOutgoingSectionBlur(homeListState, secKey, reducedMotion)
                                    ) {
                                        SectionHeader(
                                            title = when (activeCategory) {
                                                "series" -> CinarStrings.t("مسلسلات رائجة حالياً", "Trending Series")
                                                "mystery" -> CinarStrings.t("أعمال إثارة رائجة", "Trending Suspense")
                                                else -> CinarStrings.t("الأكثر مشاهدة حالياً", "Trending Now")
                                            },
                                            actionText = CinarStrings.t("اكتشف المزيد", "Explore"),
                                            onActionClick = onOpenSwipe
                                        )
                                        LazyRow(
                                            state = rowState,
                                            contentPadding = PaddingValues(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(posterSpacing),
                                            modifier = Modifier.cinarIsolateHorizontalScroll()
                                        ) {
                                            items(list.distinctBy { it.id }, key = { it.id }) { item ->
                                                CinarPosterCard(item = item, onClick = { onItemClick(item) }, onLongClick = { onItemLongClick(item) }, showMatchBadge = true)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        "anime" -> if (activeCategory == "all" && state.topAnime.isNotEmpty()) {
                            item(key = "sec_anime_all") {
                                val rowState = rememberLazyListState()
                                CinarPosterPrefetchEffect(rowState, state.topAnime)
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.cinarOutgoingSectionBlur(homeListState, "sec_anime_all", reducedMotion)
                                ) {
                                    SectionHeader(CinarStrings.t("قمة الأنمي", "Top Anime"))
                                    LazyRow(
                                        state = rowState,
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(posterSpacing),
                                        modifier = Modifier.cinarIsolateHorizontalScroll()
                                    ) {
                                        items(state.topAnime.distinctBy { it.id }, key = { it.id }) { item ->
                                            CinarPosterCard(item = item, onClick = { onItemClick(item) }, onLongClick = { onItemLongClick(item) }, showMatchBadge = true)
                                        }
                                    }
                                }
                            }
                        }

                        "cinema_picks" -> {
                            val list = when (activeCategory) {
                                "movies" -> (state.cinemaPicks + state.topRatedMovies).filter { it.type == MediaType.MOVIE }.distinctBy { it.id }.take(10)
                                "series" -> (state.cinemaPicks + state.topRatedSeries + state.trendingShows).filter { it.type == MediaType.SERIES }.distinctBy { it.id }.take(10)
                                "mystery" -> allLoadedPool.filter { it.isMysteryEntry() }.sortedByDescending { it.rating }.take(10)
                                else -> state.cinemaPicks
                            }
                            if (list.isNotEmpty()) {
                                val secKey = "sec_showcase_$activeCategory"
                                item(key = secKey) {
                                    Box(modifier = Modifier.cinarOutgoingSectionBlur(homeListState, secKey, reducedMotion)) {
                                        ShowcaseCarouselSection(
                                            title = CinarStrings.t("عروض سينار المختارة", "CINAR Showcase"),
                                            items = list,
                                            isArabic = isArabic,
                                            accentPrimary = accentPrimary,
                                            accentSecondary = accentSecondary,
                                            onItemClick = onItemClick
                                        )
                                    }
                                }
                            }
                        }

                        "collections" -> {
                            val filteredCols = when (activeCategory) {
                                "movies" -> state.collections.mapNotNull { col ->
                                    val m = col.items.filter { it.type == MediaType.MOVIE }
                                    if (m.isNotEmpty()) col.copy(items = m) else null
                                }
                                "series" -> state.collections.mapNotNull { col ->
                                    val s = col.items.filter { it.type == MediaType.SERIES }
                                    if (s.isNotEmpty()) col.copy(items = s) else null
                                }
                                "mystery" -> state.collections.mapNotNull { col ->
                                    val my = col.items.filter { it.isMysteryEntry() }
                                    if (my.isNotEmpty()) col.copy(items = my) else null
                                }
                                else -> state.collections
                            }
                            if (filteredCols.isNotEmpty()) {
                                val secKey = "sec_collections_$activeCategory"
                                item(key = secKey) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.cinarOutgoingSectionBlur(homeListState, secKey, reducedMotion)
                                    ) {
                                        SectionHeader(CinarStrings.t("مجموعات مختارة لك", "Curated Collections"))
                                        LazyRow(
                                            contentPadding = PaddingValues(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.cinarIsolateHorizontalScroll()
                                        ) {
                                            items(filteredCols, key = { "${it.titleEn}_${it.accentHex}" }, contentType = { "collection_card" }) { col ->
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
                        }

                        "upcoming" -> {
                            val calList = when (activeCategory) {
                                "movies" -> state.upcomingCalendar.filter { it.mediaType == MediaType.MOVIE }
                                "series" -> state.upcomingCalendar.filter { it.mediaType == MediaType.SERIES }
                                else -> state.upcomingCalendar
                            }
                            if (calList.isNotEmpty()) {
                                item(key = "sec_upcoming_$activeCategory") {
                                    UpcomingCalendarSection(
                                        title = CinarStrings.t("قريباً في السينما", "Coming Soon"),
                                        subtitle = CinarStrings.t("تنزل قريب", "Releasing Soon"),
                                        items = calList,
                                        accentPrimary = accentPrimary,
                                        accentSecondary = accentSecondary,
                                        onOpenCalendar = onOpenCalendar
                                    )
                                }
                            }
                        }

                        "genres" -> item(key = "sec_genres_$activeCategory") {
                            val vibes = if (isArabic) {
                                listOf("خيال علمي", "إثارة", "غموض", "دراما", "أنمي", "رعب", "كوميديا", "فانتازيا", "أكشن", "وثائقي")
                            } else {
                                listOf("Sci-Fi", "Thriller", "Mystery", "Drama", "Anime", "Horror", "Comedy", "Fantasy", "Action", "Documentary")
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SectionHeader(CinarStrings.t("استكشف حسب الأجواء", "Explore by Vibe"))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.cinarIsolateHorizontalScroll()
                                ) {
                                    items(vibes, key = { it }, contentType = { "vibe_chip" }) { vibe ->
                                        val interaction = remember { MutableInteractionSource() }
                                        Surface(
                                            onClick = { onOpenVibe(vibe) },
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

            if (showNightRoulette && allLoadedPool.isNotEmpty()) {
                CinarNightRouletteDialog(
                    catalogPool = allLoadedPool,
                    onDismiss = { showNightRoulette = false },
                    onWatchNow = onPlayNow,
                    onOpenDetails = onItemClick,
                    onSaveWatchlist = { picked -> onAddWatchlist(picked, LibraryStatus.WATCHLIST) }
                )
            }

            // Pinned Translucent Status-Bar Gradient Scrim so scrolling cards never clash with system clock/icons
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
                                MaterialTheme.colorScheme.background.copy(alpha = 0.78f),
                                Color.Transparent
                            )
                        )
                    )
                    .statusBarsPadding()
                    .height(26.dp)
            )
        }
    }
}

@Composable
private fun QuickShortcutPill(
    emoji: String,
    label: String,
    onClick: () -> Unit,
    tag: String
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.14f)),
        modifier = Modifier
            .height(48.dp)
            .cinarPressScale(interaction, 0.95f)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CinarGlowEmoji(emoji = emoji, sizeSp = 14, glowSizeDp = 22.dp)
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

private fun MediaItem.isAnimeEntry(): Boolean {
    if (type == MediaType.ANIME || malId != null || id.startsWith("jikan_")) return true
    if (atmosphereTag.contains("أنمي", ignoreCase = true) || atmosphereTag.contains("anime", ignoreCase = true)) return true
    return genres.any { it.contains("Anime", ignoreCase = true) || it.contains("أنمي", ignoreCase = true) }
}

private fun MediaItem.isMysteryEntry(): Boolean {
    val keywords = listOf("Mystery", "Thriller", "Crime", "Suspense", "غموض", "إثارة", "تشويق", "جريمة")
    if (keywords.any { k -> atmosphereTag.contains(k, ignoreCase = true) }) return true
    return genres.any { g -> keywords.any { k -> g.contains(k, ignoreCase = true) } }
}

@Composable
private fun ContinueWatchingRowSection(
    progressList: List<WatchProgressEntity>,
    allLoadedPool: List<MediaItem>,
    accentPrimary: Color,
    onPlayNow: (MediaItem) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
            title = CinarStrings.t("أكمل المشاهدة", "Continue Watching"),
            subtitle = CinarStrings.t("من آخر نقطة توقفت عندها", "Pick up where you left off")
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.cinarIsolateHorizontalScroll()
        ) {
            items(progressList, key = { "cw_${it.mediaId}" }) { prog ->
                val resolved = allLoadedPool.firstOrNull { it.id == prog.mediaId } ?: MediaItem(
                    id = prog.mediaId,
                    title = prog.title,
                    posterUrl = prog.posterUrl,
                    backdropUrl = null,
                    type = MediaType.entries.firstOrNull { it.name == prog.mediaType } ?: MediaType.MOVIE
                )
                val progressFraction = if (prog.durationMs > 0L) {
                    (prog.positionMs.toFloat() / prog.durationMs.toFloat()).coerceIn(0.05f, 1f)
                } else 0.12f

                CinarLuxuryGlassCard(
                    onClick = { onPlayNow(resolved) },
                    shape = RoundedCornerShape(20.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f),
                    accentPrimary = accentPrimary,
                    modifier = Modifier
                        .width(224.dp)
                        .animateItem(
                            fadeInSpec = tween(220),
                            fadeOutSpec = tween(160)
                        )
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9.2f)
                        ) {
                            CinarArtworkImage(
                                item = resolved,
                                preferBackdrop = true,
                                contentDescription = prog.title,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                                        )
                                    )
                            )
                            Surface(
                                shape = CircleShape,
                                color = CinarPureWhite.copy(alpha = 0.94f),
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.PlayArrow,
                                        contentDescription = CinarStrings.t("استئناف", "Resume"),
                                        tint = Color.Black,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            if (prog.season > 0 && prog.episode > 0) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.Black.copy(alpha = 0.72f),
                                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = "S${prog.season} • E${prog.episode}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = CinarPureWhite,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            // Progress Track
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .background(Color.White.copy(alpha = 0.18f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progressFraction)
                                        .height(4.dp)
                                        .background(Brush.horizontalGradient(listOf(accentPrimary, CinarOliveSoft)))
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = prog.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CinarPureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatTimeMs(prog.positionMs)} / ${formatTimeMs(prog.durationMs)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShowcaseCarouselSection(
    title: String,
    items: List<MediaItem>,
    isArabic: Boolean,
    accentPrimary: Color,
    accentSecondary: Color,
    onItemClick: (MediaItem) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            title = title,
            subtitle = CinarStrings.t("مختارات سينار الراقية", "CINAR Curated Showcase")
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.cinarIsolateHorizontalScroll()
        ) {
            items(items.distinctBy { it.id }, key = { "sc_${it.id}" }) { item ->
                CinarLuxuryGlassCard(
                    onClick = { onItemClick(item) },
                    shape = RoundedCornerShape(22.dp),
                    accentPrimary = accentPrimary,
                    accentSecondary = accentSecondary,
                    modifier = Modifier
                        .width(278.dp)
                        .aspectRatio(16f / 9.4f)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        CinarArtworkImage(
                            item = item,
                            preferBackdrop = true,
                            contentDescription = item.title,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.42f),
                                            Color.Black.copy(alpha = 0.92f)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CinarRatingPill(item.rating)
                            CinarMetaPill(item.type.label(isArabic), accent = accentSecondary)
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = CinarPureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = listOfNotNull(
                                    item.year.takeIf { it > 0 }?.toString(),
                                    item.genres.firstOrNull()
                                ).joinToString(" • "),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UpcomingCalendarSection(
    title: String,
    subtitle: String,
    items: List<CalendarItem>,
    accentPrimary: Color,
    accentSecondary: Color,
    onOpenCalendar: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            title = title,
            subtitle = subtitle,
            actionText = CinarStrings.t("التقويم", "Calendar"),
            onActionClick = onOpenCalendar
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.cinarIsolateHorizontalScroll()
        ) {
            items(items.distinctBy { it.id }.take(12), key = { "cal_${it.id}" }) { entry ->
                CinarLuxuryGlassCard(
                    onClick = onOpenCalendar,
                    shape = RoundedCornerShape(20.dp),
                    accentPrimary = accentPrimary,
                    accentSecondary = accentSecondary,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.84f),
                    modifier = Modifier
                        .width(244.dp)
                        .animateItem(
                            fadeInSpec = tween(220),
                            fadeOutSpec = tween(160)
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val calContext = androidx.compose.ui.platform.LocalContext.current
                        val calPosterReq = remember(entry.posterUrl, calContext) {
                            entry.posterUrl?.takeIf { it.isNotBlank() }?.let { url ->
                                com.example.core.TmdbImageOptimizer.buildRequest(
                                    context = calContext,
                                    rawUrl = url,
                                    targetWidthPx = 180,
                                    isBackdrop = false,
                                    crossfadeMs = 120
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(width = 54.dp, height = 74.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                        ) {
                            AsyncImage(
                                model = calPosterReq,
                                contentDescription = entry.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = accentPrimary.copy(alpha = 0.24f),
                                border = BorderStroke(0.8.dp, accentSecondary.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = listOf(entry.airDate, entry.airTime).filter { it.isNotBlank() }.joinToString(" • "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CinarPureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = entry.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CinarPureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (entry.episodeLabel.isNotBlank()) {
                                Text(
                                    text = entry.episodeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
