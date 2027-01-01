package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CinarStrings
import com.example.core.LocalIsArabic
import com.example.core.MediaItem
import com.example.core.MediaType
import com.example.core.StudioTile
import com.example.core.UiState
import com.example.ui.NetworkHubUiState
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarArtworkImage
import com.example.ui.components.CinarGlowEmoji
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarObsidianGlowText
import com.example.ui.components.CinarPosterCard
import com.example.ui.components.CinarPosterPrefetchEffect
import com.example.ui.components.CinarRatingPill
import com.example.ui.components.CinarSmartEmptyState
import com.example.ui.components.CinarSmartErrorCard
import com.example.ui.components.CinarStudioLogoMark
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.cinarAnimatedLuxuryBorder
import com.example.ui.components.cinarIsolateHorizontalScroll
import com.example.ui.components.cinarOliveStoneGlowText
import com.example.ui.components.cinarOutgoingSectionBlur
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveMuted
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary
import com.example.ui.theme.LocalCinarReducedMotion
import com.example.ui.theme.OutfitFontFamily

enum class NetworkSortMode(val labelAr: String, val labelEn: String) {
    FEATURED("الأبرز", "Featured"),
    TOP_RATED("الأعلى تقييماً", "Top Rated"),
    NEWEST("الأحدث", "Newest"),
    UNWATCHED_FIRST("غير المشاهَد أولاً", "Unwatched First"),
    TITLE("الاسم (أ-ي)", "Title A-Z")
}

fun sortNetworkWorks(
    items: List<MediaItem>,
    mode: NetworkSortMode,
    watchedIds: Set<String>
): List<MediaItem> = when (mode) {
    NetworkSortMode.FEATURED -> items
    NetworkSortMode.TOP_RATED -> items.sortedByDescending { it.rating }
    NetworkSortMode.NEWEST -> items.sortedByDescending { it.year }
    NetworkSortMode.UNWATCHED_FIRST -> items.sortedWith(
        compareBy<MediaItem> { it.id in watchedIds }.thenByDescending { it.rating }
    )
    NetworkSortMode.TITLE -> items.sortedBy { it.title.lowercase() }
}

private enum class NetworkTypeFilter(val key: String, val emoji: String, val labelAr: String, val labelEn: String) {
    ALL("all", "✨", "الكل", "All"),
    MOVIES("movies", "🎬", "أفلام", "Movies"),
    SERIES("series", "📺", "مسلسلات", "Series"),
    ANIME("anime", "⚡", "أنمي", "Anime")
}

@Composable
fun CinarNetworkHubScreen(
    hubState: NetworkHubUiState,
    allStudios: List<StudioTile>,
    studioPreviewPosters: Map<String, List<String>>,
    watchedIds: Set<String> = emptySet(),
    onSelectStudio: (StudioTile) -> Unit,
    onRetryStudio: (StudioTile) -> Unit,
    onItemClick: (MediaItem) -> Unit,
    onItemLongClick: (MediaItem) -> Unit,
    onPlayNow: (MediaItem) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val isArabic = LocalIsArabic.current
    val baseAccentPrimary = LocalCinarAccentPrimary.current
    val baseAccentSecondary = LocalCinarAccentSecondary.current
    val reducedMotion = LocalCinarReducedMotion.current
    val hubListState = rememberLazyListState()
    val activeStudio = hubState.activeStudio ?: allStudios.firstOrNull()
    val studioAccent = activeStudio?.let { Color(it.accentHex) } ?: baseAccentPrimary
    val blendedAccent = remember(studioAccent, baseAccentPrimary) {
        lerp(studioAccent, CinarOliveSoft, 0.35f)
    }

    var selectedType by remember(activeStudio?.id) {
        mutableStateOf(
            if (activeStudio?.isAnimeStudio == true) NetworkTypeFilter.ANIME else NetworkTypeFilter.ALL
        )
    }
    var selectedGenre by remember(activeStudio?.id) { mutableStateOf("ALL") }
    var sortMode by remember(activeStudio?.id) { mutableStateOf(NetworkSortMode.FEATURED) }

    LaunchedEffect(activeStudio?.id) {
        selectedGenre = "ALL"
    }

    val allWorks = (hubState.worksState as? UiState.Success)?.data.orEmpty()

    val movieCount = remember(allWorks) { allWorks.count { it.type == MediaType.MOVIE } }
    val seriesCount = remember(allWorks) { allWorks.count { it.type == MediaType.SERIES } }
    val animeCount = remember(allWorks) {
        allWorks.count { it.type == MediaType.ANIME || it.malId != null || it.id.startsWith("jikan_") }
    }

    val typeFiltered = remember(allWorks, selectedType) {
        when (selectedType) {
            NetworkTypeFilter.ALL -> allWorks
            NetworkTypeFilter.MOVIES -> allWorks.filter { it.type == MediaType.MOVIE }
            NetworkTypeFilter.SERIES -> allWorks.filter { it.type == MediaType.SERIES }
            NetworkTypeFilter.ANIME -> allWorks.filter {
                it.type == MediaType.ANIME || it.malId != null || it.id.startsWith("jikan_")
            }.ifEmpty { allWorks }
        }
    }

    val availableGenres = remember(typeFiltered) {
        typeFiltered
            .flatMap { it.genres }
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key }
            .take(12)
    }

    val filteredWorks = remember(typeFiltered, selectedGenre, sortMode, watchedIds) {
        val byGenre = if (selectedGenre == "ALL") {
            typeFiltered
        } else {
            typeFiltered.filter { item ->
                item.genres.any { it.equals(selectedGenre, ignoreCase = true) }
            }
        }
        sortNetworkWorks(byGenre, sortMode, watchedIds)
    }

    CinarPosterPrefetchEffect(hubListState, filteredWorks)

    val spotlightItem = remember(filteredWorks, allWorks) {
        filteredWorks.firstOrNull { !it.backdropUrl.isNullOrBlank() || !it.posterUrl.isNullOrBlank() }
            ?: allWorks.firstOrNull()
    }

    CinarAmbientBackground(
        accentPrimary = blendedAccent,
        accentSecondary = baseAccentSecondary
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
        val gridColumns = when {
            maxWidth >= 820.dp -> 5
            maxWidth >= 580.dp -> 4
            else -> 3
        }
        LazyColumn(
            state = hubListState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1040.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("network_hub_screen"),
            contentPadding = PaddingValues(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Bar: Back + Network Identity + Sort Switch
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassCircleIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = CinarStrings.t("رجوع", "Back"),
                        onClick = onBack,
                        tag = "network_hub_back"
                    )
                    if (activeStudio != null) {
                        CinarStudioLogoMark(studio = activeStudio, sizeDp = 42.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            CinarObsidianGlowText(
                                text = activeStudio.name,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                glowOlive = blendedAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = CinarStrings.t(activeStudio.taglineAr, activeStudio.taglineEn),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Spacer(Modifier.weight(1f))
                    }

                    val sortInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = {
                            val entries = NetworkSortMode.entries
                            sortMode = entries[(sortMode.ordinal + 1) % entries.size]
                        },
                        interactionSource = sortInteraction,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.42f)),
                        modifier = Modifier
                            .height(48.dp)
                            .cinarPressScale(sortInteraction, 0.95f)
                            .testTag("network_hub_sort")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sort,
                                contentDescription = CinarStrings.t("ترتيب", "Sort"),
                                tint = CinarChampagneGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = CinarStrings.t(sortMode.labelAr, sortMode.labelEn),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }

            // Quick-Switch Network Strip across all 12 curated Networks & Studios
            if (allStudios.isNotEmpty()) {
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.cinarIsolateHorizontalScroll()
                    ) {
                        items(allStudios, key = { "hub_tab_${it.id}" }) { studio ->
                            val isSelected = studio.id == activeStudio?.id
                            val stAccent = Color(studio.accentHex)
                            val interaction = remember { MutableInteractionSource() }
                            val bgColor by animateColorAsState(
                                targetValue = if (isSelected) Color(0xFF141813) else Color(0xFF0C0E0C),
                                animationSpec = tween(220),
                                label = "hub_studio_bg_${studio.id}"
                            )
                            Surface(
                                onClick = { onSelectStudio(studio) },
                                interactionSource = interaction,
                                shape = RoundedCornerShape(18.dp),
                                color = bgColor,
                                border = BorderStroke(
                                    if (isSelected) 1.5.dp else 0.9.dp,
                                    if (isSelected) {
                                        Brush.linearGradient(listOf(stAccent, CinarOliveSoft, CinarPureWhite.copy(alpha = 0.7f)))
                                    } else {
                                        Brush.linearGradient(listOf(CinarPureWhite.copy(alpha = 0.14f), CinarOliveMuted.copy(alpha = 0.2f)))
                                    }
                                ),
                                shadowElevation = if (isSelected) 8.dp else 2.dp,
                                modifier = Modifier
                                    .height(52.dp)
                                    .cinarPressScale(interaction, 0.94f)
                                    .testTag("network_switch_${studio.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CinarStudioLogoMark(studio = studio, sizeDp = 30.dp)
                                    Text(
                                        text = studio.name,
                                        style = cinarOliveStoneGlowText(
                                            MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                            ),
                                            isDarkSurface = true,
                                            oliveAlpha = if (isSelected) 0.65f else 0.25f
                                        ),
                                        color = if (isSelected) CinarPureWhite else CinarWarmStone,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Hero Spotlight Card for the Selected Network
            if (activeStudio != null) {
                item(key = "hub_spotlight") {
                    AnimatedContent(
                        targetState = activeStudio.id to spotlightItem?.id,
                        modifier = Modifier.cinarOutgoingSectionBlur(hubListState, "hub_spotlight", reducedMotion),
                        transitionSpec = {
                            (fadeIn(tween(260, easing = FastOutSlowInEasing)) + scaleIn(tween(260), initialScale = 0.97f)) togetherWith
                                fadeOut(tween(180))
                        },
                        label = "network_hero_anim"
                    ) { _ ->
                        CinarLuxuryGlassCard(
                            shape = RoundedCornerShape(26.dp),
                            accentPrimary = studioAccent,
                            accentSecondary = CinarOliveSoft,
                            containerColor = Color(0xFF0C0E0C),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .cinarAnimatedLuxuryBorder(cornerRadius = 26.dp, borderWidth = 1.4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(214.dp)
                            ) {
                                if (spotlightItem != null) {
                                    CinarArtworkImage(
                                        item = spotlightItem,
                                        preferBackdrop = true,
                                        contentDescription = spotlightItem.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color(0x66060706),
                                                    Color(0xAA080A08),
                                                    Color(0xF5080908)
                                                )
                                            )
                                        )
                                )

                                // Top Studio Badge + Count Breakdown
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xCC0A0C0A),
                                        border = BorderStroke(0.9.dp, studioAccent.copy(alpha = 0.65f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(studioAccent)
                                            )
                                            Text(
                                                text = CinarStrings.t("قناة ${activeStudio.name} الخاصة", "${activeStudio.name} Dedicated Hub"),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = CinarPureWhite
                                            )
                                        }
                                    }

                                    if (allWorks.isNotEmpty()) {
                                        CinarMetaPill(
                                            text = CinarStrings.t("${filteredWorks.size} من ${allWorks.size} عمل", "${filteredWorks.size}/${allWorks.size} titles"),
                                            accent = CinarWarmStone,
                                            onArtwork = true
                                        )
                                    }
                                }

                                // Bottom Spotlight Info & Actions
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (spotlightItem != null) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            CinarRatingPill(spotlightItem.rating)
                                            CinarMetaPill(spotlightItem.type.label(isArabic), accent = CinarOliveSoft, onArtwork = true)
                                            if (spotlightItem.year > 0) {
                                                CinarMetaPill(spotlightItem.year.toString(), accent = CinarChampagneGold, onArtwork = true)
                                            }
                                        }
                                        CinarObsidianGlowText(
                                            text = spotlightItem.title,
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                            color = CinarPureWhite,
                                            glowOlive = CinarOliveSoft,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            CinarGradientButton(
                                                text = CinarStrings.t("شاهد الآن", "Watch Spotlight"),
                                                icon = Icons.Rounded.PlayArrow,
                                                onClick = { onPlayNow(spotlightItem) },
                                                modifier = Modifier.weight(1f)
                                            )
                                            val detInteraction = remember { MutableInteractionSource() }
                                            Surface(
                                                onClick = { onItemClick(spotlightItem) },
                                                interactionSource = detInteraction,
                                                shape = RoundedCornerShape(50),
                                                color = Color(0xCC161A15),
                                                border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.55f)),
                                                modifier = Modifier
                                                    .height(50.dp)
                                                    .cinarPressScale(detInteraction, 0.96f)
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier.padding(horizontal = 18.dp)
                                                ) {
                                                    Text(
                                                        text = CinarStrings.t("التفاصيل", "Details"),
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = CinarPureWhite
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        CinarObsidianGlowText(
                                            text = activeStudio.name,
                                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                                            color = CinarPureWhite
                                        )
                                        Text(
                                            text = CinarStrings.t(activeStudio.taglineAr, activeStudio.taglineEn),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CinarWarmStone
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Media Type Filter Row (All / Movies / Series / Anime)
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.cinarIsolateHorizontalScroll()
                ) {
                    val tabs = buildList {
                        add(NetworkTypeFilter.ALL to allWorks.size)
                        if (movieCount > 0) add(NetworkTypeFilter.MOVIES to movieCount)
                        if (seriesCount > 0) add(NetworkTypeFilter.SERIES to seriesCount)
                        if (animeCount > 0 || activeStudio?.isAnimeStudio == true) add(NetworkTypeFilter.ANIME to animeCount)
                    }
                    items(tabs, key = { "type_${it.first.key}" }) { (filter, count) ->
                        val active = selectedType == filter
                        val interaction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = { selectedType = filter },
                            interactionSource = interaction,
                            shape = RoundedCornerShape(50),
                            color = if (active) CinarPureWhite else Color(0xFF141714),
                            border = BorderStroke(
                                1.dp,
                                if (active) CinarOliveSoft else CinarPureWhite.copy(alpha = 0.16f)
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .cinarPressScale(interaction, 0.95f)
                                .testTag("network_type_${filter.key}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CinarGlowEmoji(
                                    emoji = filter.emoji,
                                    sizeSp = 13,
                                    glowSizeDp = 20.dp,
                                    tint = if (active) Color(0xFF0A0B0A) else CinarPureWhite
                                )
                                Text(
                                    text = if (count > 0) "${CinarStrings.t(filter.labelAr, filter.labelEn)} ($count)"
                                    else CinarStrings.t(filter.labelAr, filter.labelEn),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (active) Color(0xFF0A0B0A) else CinarPureWhite,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Dynamic Genre Chips Row (التصنيفات)
            if (availableGenres.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = CinarStrings.t("تصفية حسب التصنيف", "Filter by Genre"),
                            style = cinarOliveStoneGlowText(
                                MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                isDarkSurface = MaterialTheme.colorScheme.background.luminance() < 0.45f
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.cinarIsolateHorizontalScroll()
                        ) {
                            item(key = "genre_all") {
                                GenreHubChip(
                                    label = CinarStrings.t("جميع التصنيفات", "All Genres"),
                                    selected = selectedGenre == "ALL",
                                    accent = blendedAccent,
                                    onClick = { selectedGenre = "ALL" }
                                )
                            }
                            items(availableGenres, key = { "genre_$it" }) { genre ->
                                GenreHubChip(
                                    label = genre,
                                    selected = selectedGenre.equals(genre, ignoreCase = true),
                                    accent = blendedAccent,
                                    onClick = {
                                        selectedGenre = if (selectedGenre.equals(genre, ignoreCase = true)) "ALL" else genre
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Main Catalog Grid States
            when (val worksState = hubState.worksState) {
                is UiState.Loading, UiState.Idle -> {
                    items(3) { rowIdx ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            repeat(3) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(0.67f)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Color(0xFF131613))
                                        .border(0.8.dp, CinarPureWhite.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
                                        .cinarShimmerSweep(alpha = 0.10f, durationMillis = 1200 + rowIdx * 180)
                                )
                            }
                        }
                    }
                }

                is UiState.Error -> {
                    item {
                        CinarSmartErrorCard(
                            message = worksState.message,
                            suggestion = CinarStrings.t(
                                "تحقق من الاتصال أو جرّب التبديل لشبكة أخرى بالأعلى.",
                                "Check connection or switch to another network above."
                            ),
                            onRetry = { activeStudio?.let(onRetryStudio) }
                        )
                    }
                }

                is UiState.Success -> {
                    if (filteredWorks.isEmpty()) {
                        item {
                            CinarSmartEmptyState(
                                title = CinarStrings.t("لا توجد أعمال بهذا الفلتر", "No matching titles"),
                                subtitle = CinarStrings.t(
                                    "جرّب إعادة ضبط التصنيف أو عرض جميع الأنواع داخل هذه الشبكة.",
                                    "Try clearing the genre filter or viewing all media types in this hub."
                                ),
                                actionLabel = CinarStrings.t("عرض الكل", "Reset Filters"),
                                onAction = {
                                    selectedType = NetworkTypeFilter.ALL
                                    selectedGenre = "ALL"
                                },
                                icon = if (selectedType == NetworkTypeFilter.SERIES) Icons.Rounded.Tv else Icons.Rounded.Movie
                            )
                        }
                    } else {
                        val chunked = filteredWorks.chunked(gridColumns)
                        items(chunked.size, key = { idx -> "hub_row_${activeStudio?.id}_${selectedType.key}_${selectedGenre}_${gridColumns}_$idx" }) { rowIdx ->
                            val rowItems = chunked[rowIdx]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowItems.forEach { item ->
                                    CinarPosterCard(
                                        item = item,
                                        isWatched = item.id in watchedIds,
                                        onClick = { onItemClick(item) },
                                        onLongClick = { onItemLongClick(item) },
                                        showMatchBadge = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(gridColumns - rowItems.size) {
                                    Spacer(Modifier.weight(1f))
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

@Composable
private fun GenreHubChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(50),
        color = if (selected) Color(0xFF232B20) else Color(0xFF101310),
        border = BorderStroke(
            1.dp,
            if (selected) accent else CinarPureWhite.copy(alpha = 0.16f)
        ),
        modifier = Modifier
            .height(48.dp)
            .cinarPressScale(interaction, 0.95f)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 15.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (selected) CinarPureWhite else CinarWarmStone,
                maxLines = 1
            )
        }
    }
}
