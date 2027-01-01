package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CalendarItem
import com.example.core.CinarStrings
import com.example.core.LibraryStatus
import com.example.core.MediaItem
import com.example.core.MediaType
import com.example.core.MoodPreset
import com.example.data.local.ReminderEntity
import com.example.data.repository.WatchRoomModel
import com.example.ui.HomeUiState
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarArtworkImage
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import androidx.compose.foundation.lazy.rememberLazyListState
import com.example.ui.components.CinarPosterCard
import com.example.ui.components.CinarPosterPrefetchEffect
import com.example.ui.components.CinarRatingPill
import com.example.ui.components.CinarStaggeredReveal
import com.example.ui.components.CinarTop10PosterCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.cinarIsolateHorizontalScroll
import com.example.ui.components.cinarOutgoingSectionBlur
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarDanger
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.CinarWarmStone
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary
import com.example.ui.theme.LocalCinarReducedMotion
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun CinarDiscoverScreen(
    homeState: HomeUiState,
    selectedMood: MoodPreset?,
    reminders: List<ReminderEntity>,
    watchRooms: List<WatchRoomModel>,
    isSignedIn: Boolean,
    initialSubTab: String = "explore",
    watchedIds: Set<String> = emptySet(),
    onSelectMood: (MoodPreset?) -> Unit,
    onItemClick: (MediaItem) -> Unit,
    onItemLongClick: (MediaItem) -> Unit = {},
    onSwipeLike: (MediaItem, LibraryStatus) -> Unit,
    onToggleReminder: (CalendarItem) -> Unit,
    onJoinRoom: (String) -> Unit,
    onOpenRoom: (String) -> Unit,
    onOpenAiStudio: (String) -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val reducedMotion = LocalCinarReducedMotion.current
    val discoverListState = rememberLazyListState()
    val haptic = LocalHapticFeedback.current

    var activeSubTab by remember(initialSubTab) { mutableStateOf(initialSubTab) }
    val subTabs = listOf(
        "explore" to CinarStrings.t("الاستكشاف", "Explore"),
        "swipe" to CinarStrings.t("السحب", "Swipe"),
        "calendar" to CinarStrings.t("التقويم", "Calendar"),
        "social" to CinarStrings.t("غرف المشاهدة", "Watch Party")
    )

    val allMedia = remember(homeState) {
        (homeState.heroItems + homeState.popularMovies + homeState.topRatedMovies +
            homeState.topRatedSeries + homeState.cinemaPicks + homeState.trendingShows +
            homeState.topAnime + homeState.animeMovies + homeState.seasonalAnime + homeState.classics).distinctBy { it.id }
    }
    var swipeIndex by remember { mutableIntStateOf(0) }
    var lastSwipeDirection by remember { mutableIntStateOf(1) } // 1=next, -1=undo
    var lastSwipeLabel by remember { mutableStateOf<String?>(null) }
    var swipeFilterKey by remember { mutableStateOf("ALL") }
    val dragOffsetX = remember { Animatable(0f) }
    val dragScope = rememberCoroutineScope()
    var selectedDecade by remember { mutableStateOf("All") }
    var calendarFilterKey by remember { mutableStateOf("ALL") }
    var roomCodeInput by remember { mutableStateOf("") }

    val moodFiltered = remember(allMedia, selectedMood) {
        if (selectedMood == null) allMedia else {
            val kw = when (selectedMood) {
                MoodPreset.MYSTERY -> listOf("Mystery", "Crime", "Thriller")
                MoodPreset.CALM -> listOf("Drama", "Family", "Romance", "Slice")
                MoodPreset.TENSE -> listOf("Action", "Thriller", "Horror")
                MoodPreset.EPIC -> listOf("Sci-Fi", "Science-Fiction", "Fantasy", "Adventure")
                MoodPreset.NOSTALGIC -> listOf("Comedy", "Family", "Adventure")
                MoodPreset.DARK -> listOf("Crime", "Horror", "Mystery", "Psychological")
                MoodPreset.CRY -> listOf("Drama", "Romance", "War", "Biography")
                MoodPreset.SCARY -> listOf("Horror", "Thriller", "Mystery")
            }
            allMedia.filter { m -> m.genres.any { g -> kw.any { k -> g.contains(k, true) } } }.ifEmpty { allMedia.take(10) }
        }
    }

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        LazyColumn(
            state = discoverListState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 122.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = CinarStrings.t("اكتشف عوالم CINAR", "Discover CINAR"),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = CinarStrings.t("تجربة سينمائية مصممة لذوقك ومزاجك", "Curated cinema crafted around your mood"),
                            style = MaterialTheme.typography.labelSmall,
                            color = CinarWarmStone
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(subTabs, key = { it.first }) { (id, label) ->
                            val active = activeSubTab == id
                            val interaction = remember { MutableInteractionSource() }
                            val bg by animateColorAsState(
                                if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceContainer,
                                tween(220),
                                label = "disc_tab_bg"
                            )
                            val borderCol by animateColorAsState(
                                if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                tween(220),
                                label = "disc_tab_border"
                            )
                            Surface(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    activeSubTab = id
                                },
                                interactionSource = interaction,
                                shape = RoundedCornerShape(50),
                                color = bg,
                                border = BorderStroke(1.dp, borderCol),
                                modifier = Modifier
                                    .height(48.dp)
                                    .cinarPressScale(interaction, 0.95f)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 18.dp)) {
                                    Text(
                                        text = label,
                                        color = if (active) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (active) FontWeight.Black else FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            when (activeSubTab) {
                "explore" -> {
                    item {
                        CinarStaggeredReveal(index = 0) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    AiToolMiniCard(
                                        title = CinarStrings.t("الاختيار الأعمى", "Blind Pick"),
                                        subtitle = CinarStrings.t("اكتشف فيلماً عبر التلميحات", "Guess from clues"),
                                        icon = Icons.Rounded.VisibilityOff,
                                        accent = accentPrimary,
                                        onClick = { onOpenAiStudio("blind") }
                                    )
                                }
                                item {
                                    AiToolMiniCard(
                                        title = CinarStrings.t("اختبار السينما", "Movie Quiz"),
                                        subtitle = CinarStrings.t("تحديات ذكية مباشرة", "Live AI trivia"),
                                        icon = Icons.Rounded.Quiz,
                                        accent = accentSecondary,
                                        onClick = { onOpenAiStudio("quiz") }
                                    )
                                }
                                item {
                                    AiToolMiniCard(
                                        title = CinarStrings.t("ثنائي ذكي", "Smart Duo"),
                                        subtitle = CinarStrings.t("فيلم يرضي ذوقين", "Match two tastes"),
                                        icon = Icons.Rounded.AutoAwesome,
                                        accent = accentPrimary,
                                        onClick = { onOpenAiStudio("duo") }
                                    )
                                }
                            }
                        }
                    }

                    // Daily Surprise Pick & Side-by-Side Quick Compare
                    if (allMedia.size >= 2) {
                        item(key = "discover_surprise_and_compare") {
                            val daySeed = remember {
                                java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
                            }
                            var compareSeed by remember { mutableIntStateOf(daySeed) }
                            val surpriseItem = remember(allMedia, daySeed) {
                                com.example.core.pickDailySurprise(allMedia, daySeed)
                            }
                            val comparePair = remember(allMedia, compareSeed) {
                                com.example.core.pickComparisonPair(allMedia, compareSeed)
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                surpriseItem?.let { pick ->
                                    CinarLuxuryGlassCard(
                                        onClick = { onItemClick(pick) },
                                        shape = RoundedCornerShape(22.dp),
                                        containerColor = Color(0xFF0E130E),
                                        accentPrimary = CinarChampagneGold,
                                        accentSecondary = CinarOliveSoft,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("discover_daily_surprise_card")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(width = 64.dp, height = 92.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                            ) {
                                                CinarArtworkImage(
                                                    item = pick,
                                                    preferBackdrop = false,
                                                    contentDescription = pick.title,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                CinarMetaPill(
                                                    text = CinarStrings.t("اختيار اليوم المفاجئ", "Daily Surprise Pick"),
                                                    accent = CinarChampagneGold
                                                )
                                                Text(
                                                    text = pick.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Black,
                                                    color = CinarPureWhite,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${pick.year} • ★ ${String.format(java.util.Locale.US, "%.1f", pick.rating)} • ${pick.genres.take(2).joinToString(" / ")}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CinarWarmStone,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                                comparePair?.let { (first, second) ->
                                    CinarLuxuryGlassCard(
                                        shape = RoundedCornerShape(22.dp),
                                        containerColor = Color(0xFF0C100C),
                                        accentPrimary = CinarOliveSoft,
                                        accentSecondary = CinarWarmStone,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("discover_quick_compare_card")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = CinarStrings.t("محتار؟ قارن بين عملين", "Can't Decide? Compare 2"),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Black,
                                                    color = CinarPureWhite
                                                )
                                                Surface(
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        compareSeed++
                                                    },
                                                    shape = RoundedCornerShape(50),
                                                    color = CinarOliveDeep.copy(alpha = 0.72f),
                                                    border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.55f)),
                                                    modifier = Modifier.height(48.dp).testTag("discover_compare_shuffle_btn")
                                                ) {
                                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                                        Text(
                                                            text = CinarStrings.t("تبديل", "Shuffle"),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = CinarPureWhite,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                listOf(first, second).forEach { candidate ->
                                                    val isWinner = candidate.rating >= (if (candidate.id == first.id) second.rating else first.rating)
                                                    Surface(
                                                        onClick = { onItemClick(candidate) },
                                                        shape = RoundedCornerShape(16.dp),
                                                        color = Color(0xFF131813),
                                                        border = BorderStroke(
                                                            1.dp,
                                                            if (isWinner) CinarChampagneGold.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.12f)
                                                        ),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.padding(8.dp),
                                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .aspectRatio(2f / 3f)
                                                                    .clip(RoundedCornerShape(12.dp))
                                                            ) {
                                                                CinarArtworkImage(
                                                                    item = candidate,
                                                                    preferBackdrop = false,
                                                                    contentDescription = candidate.title,
                                                                    modifier = Modifier.fillMaxSize()
                                                                )
                                                                if (isWinner) {
                                                                    Surface(
                                                                        shape = RoundedCornerShape(50),
                                                                        color = CinarChampagneGold,
                                                                        modifier = Modifier
                                                                            .align(Alignment.TopStart)
                                                                            .padding(6.dp)
                                                                    ) {
                                                                        Text(
                                                                            text = CinarStrings.t("الأعلى", "Top"),
                                                                            color = Color(0xFF060706),
                                                                            fontSize = 9.sp,
                                                                            fontWeight = FontWeight.Black,
                                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                            Text(
                                                                text = candidate.title,
                                                                style = MaterialTheme.typography.labelMedium,
                                                                fontWeight = FontWeight.Bold,
                                                                color = CinarPureWhite,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                text = "★ ${String.format(java.util.Locale.US, "%.1f", candidate.rating)} • ${candidate.year}",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = CinarWarmStone,
                                                                maxLines = 1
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

                    // CINAR MOOD & VIBE selector
                    item {
                        CinarStaggeredReveal(index = 1) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SectionHeader(
                                    title = CinarStrings.t("اختر مزاجك الآن", "CINAR MOOD & VIBE"),
                                    subtitle = if (selectedMood == null) CinarStrings.t("${moodFiltered.size} عمل", "${moodFiltered.size} titles") else CinarStrings.t(selectedMood.labelAr, selectedMood.labelEn)
                                )
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(MoodPreset.entries, key = { it.name }) { mood ->
                                        val active = selectedMood == mood
                                        val interaction = remember { MutableInteractionSource() }
                                        val chipBg by animateColorAsState(
                                            if (active) accentPrimary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.80f),
                                            tween(220),
                                            label = "mood_chip_bg"
                                        )
                                        val chipBorder by animateColorAsState(
                                            if (active) accentPrimary else Color.White.copy(alpha = 0.10f),
                                            tween(220),
                                            label = "mood_chip_border"
                                        )
                                        Surface(
                                            onClick = { onSelectMood(if (active) null else mood) },
                                            interactionSource = interaction,
                                            shape = RoundedCornerShape(50),
                                            color = chipBg,
                                            border = BorderStroke(1.dp, chipBorder),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .cinarPressScale(interaction, 0.95f)
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                                                Text(
                                                    text = CinarStrings.t(mood.labelAr, mood.labelEn),
                                                    color = if (active) accentPrimary else MaterialTheme.colorScheme.onSurface,
                                                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                                                    style = MaterialTheme.typography.labelLarge
                                                )
                                            }
                                        }
                                    }
                                }
                                val moodRowState = rememberLazyListState()
                                CinarPosterPrefetchEffect(moodRowState, moodFiltered)
                                LazyRow(
                                    state = moodRowState,
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.cinarIsolateHorizontalScroll()
                                ) {
                                    items(moodFiltered.take(12), key = { "mood_${it.id}" }) { item ->
                                        CinarPosterCard(
                                            item = item,
                                            isWatched = item.id in watchedIds,
                                            onClick = { onItemClick(item) },
                                            onLongClick = { onItemLongClick(item) },
                                            showMatchBadge = true
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // CINAR TOP 10
                    item {
                        CinarStaggeredReveal(index = 2) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SectionHeader(CinarStrings.t("أفضل 10 أعمال (TOP 10)", "CINAR Top 10"))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(allMedia.sortedByDescending { it.rating }.take(10).mapIndexed { idx, m -> idx + 1 to m }, key = { "top_${it.second.id}" }) { (rank, item) ->
                                        CinarTop10PosterCard(
                                            rank = rank,
                                            item = item,
                                            onClick = { onItemClick(item) },
                                            onLongClick = { onItemLongClick(item) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // CINAR TIME MACHINE (Decades)
                    item {
                        CinarStaggeredReveal(index = 3) {
                            val decades = listOf("All", "2020s", "2010s", "2000s", "1990s")
                            val decItems = if (selectedDecade == "All") allMedia else allMedia.filter { it.decadeLabel == selectedDecade }.ifEmpty { allMedia.take(8) }
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SectionHeader(CinarStrings.t("آلة الزمن السينمائية", "Time Machine"))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(decades, key = { it }) { dec ->
                                        val active = dec == selectedDecade
                                        val interaction = remember { MutableInteractionSource() }
                                        val bg by animateColorAsState(
                                            if (active) accentSecondary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.80f),
                                            tween(220),
                                            label = "dec_bg"
                                        )
                                        val textCol = if (active) {
                                            if (accentSecondary.luminance() > 0.48f) Color(0xFF0B0C0B) else Color.White
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                        Surface(
                                            onClick = { selectedDecade = dec },
                                            interactionSource = interaction,
                                            shape = RoundedCornerShape(50),
                                            color = bg,
                                            border = BorderStroke(1.dp, if (active) CinarChampagneGold.copy(alpha = 0.55f) else accentPrimary.copy(alpha = 0.16f)),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .cinarPressScale(interaction, 0.95f)
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                                                Text(dec, color = textCol, style = MaterialTheme.typography.labelLarge, fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium)
                                            }
                                        }
                                    }
                                }
                                val decRowState = rememberLazyListState()
                                CinarPosterPrefetchEffect(decRowState, decItems)
                                LazyRow(
                                    state = decRowState,
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.cinarIsolateHorizontalScroll()
                                ) {
                                    items(decItems.take(12), key = { "dec_${it.id}" }) { item ->
                                        CinarPosterCard(
                                            item = item,
                                            isWatched = item.id in watchedIds,
                                            onClick = { onItemClick(item) },
                                            onLongClick = { onItemLongClick(item) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Hidden Gems
                    if (homeState.hiddenGems.isNotEmpty()) {
                        item(key = "discover_hidden_gems") {
                            val gemsRowState = rememberLazyListState()
                            CinarPosterPrefetchEffect(gemsRowState, homeState.hiddenGems)
                            CinarStaggeredReveal(index = 4) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.cinarOutgoingSectionBlur(discoverListState, "discover_hidden_gems", reducedMotion)
                                ) {
                                    SectionHeader(CinarStrings.t("جواهر مخفية", "Hidden Gems"))
                                    LazyRow(
                                        state = gemsRowState,
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.cinarIsolateHorizontalScroll()
                                    ) {
                                        items(homeState.hiddenGems, key = { "gem_${it.id}" }) { item ->
                                            CinarPosterCard(
                                                item = item,
                                                isWatched = item.id in watchedIds,
                                                onClick = { onItemClick(item) },
                                                onLongClick = { onItemLongClick(item) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "swipe" -> {
                    item {
                        val baseDeck = allMedia.ifEmpty { homeState.cinemaPicks }
                        val deck = remember(baseDeck, swipeFilterKey) {
                            when (swipeFilterKey) {
                                "TOP" -> baseDeck.filter { it.rating >= 8.0 }
                                "NEW" -> baseDeck.filter { it.year >= 2020 }
                                "CLASSIC" -> baseDeck.filter { it.year in 1900..2009 }
                                "JP" -> baseDeck.filter {
                                    it.type == com.example.core.MediaType.ANIME ||
                                        it.country.contains("JP", true) ||
                                        it.country.contains("Japan", true) ||
                                        it.country.contains("اليابان")
                                }
                                else -> baseDeck
                            }.ifEmpty { baseDeck }
                        }
                        if (deck.isNotEmpty()) {
                            val activePos = swipeIndex % deck.size
                            val current = deck[activePos]
                            val cardInteraction = remember { MutableInteractionSource() }
                            val undoInteraction = remember { MutableInteractionSource() }
                            val skipInteraction = remember { MutableInteractionSource() }
                            val detailInteraction = remember { MutableInteractionSource() }
                            val likeInteraction = remember { MutableInteractionSource() }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        CinarStrings.t("بطاقات السهرة — اسحب لاختيار ليلتك", "CINAR SWIPE — Flick to Pick"),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CinarChampagneGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    CinarMetaPill("${activePos + 1} / ${deck.size}", accent = CinarOliveSoft)
                                }
                                val swipeFilters = listOf(
                                    "ALL" to CinarStrings.t("الكل", "All"),
                                    "TOP" to CinarStrings.t("تقييم +٨", "8.0+"),
                                    "NEW" to CinarStrings.t("حديث ٢٠٢٠+", "2020+"),
                                    "CLASSIC" to CinarStrings.t("كلاسيك", "Classic"),
                                    "JP" to CinarStrings.t("ياباني", "Japanese")
                                )
                                LazyRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(swipeFilters, key = { it.first }) { (key, lbl) ->
                                        val isActive = swipeFilterKey == key
                                        val chipInter = remember { MutableInteractionSource() }
                                        Surface(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                swipeFilterKey = key
                                                swipeIndex = 0
                                            },
                                            interactionSource = chipInter,
                                            shape = RoundedCornerShape(50),
                                            color = if (isActive) CinarOliveSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                                            border = BorderStroke(1.dp, if (isActive) CinarOliveSoft else CinarWarmStone.copy(alpha = 0.35f)),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .cinarPressScale(chipInter, 0.94f)
                                                .testTag("swipe_filter_$key")
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                                Text(
                                                    text = lbl,
                                                    color = if (isActive) Color(0xFF0A0C0A) else CinarPureWhite,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (isActive) FontWeight.Black else FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                }
                                if (lastSwipeLabel != null && swipeIndex > 0) {
                                    val prevItem = deck[(swipeIndex - 1) % deck.size]
                                    Surface(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            lastSwipeDirection = -1
                                            swipeIndex--
                                            lastSwipeLabel = null
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = CinarOliveDeep.copy(alpha = 0.65f),
                                        border = BorderStroke(1.dp, CinarWarmStone.copy(alpha = 0.35f)),
                                        modifier = Modifier.height(48.dp).testTag("swipe_undo_banner")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Rounded.Replay, contentDescription = null, tint = CinarPureWhite, modifier = Modifier.size(16.dp))
                                            Text(
                                                text = CinarStrings.t(
                                                    "تراجع ($lastSwipeLabel: ${prevItem.title})",
                                                    "Undo ($lastSwipeLabel: ${prevItem.title})"
                                                ),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = CinarPureWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                AnimatedContent(
                                    targetState = current,
                                    transitionSpec = {
                                        val dir = if (lastSwipeDirection >= 0) 1 else -1
                                        (fadeIn(tween(260)) + slideInHorizontally(tween(260)) { it / 5 * dir } + scaleIn(initialScale = 0.94f, animationSpec = tween(260))) togetherWith
                                            (fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { -it / 5 * dir })
                                    },
                                    label = "swipe_card_anim"
                                ) { cardItem ->
                                    val swipeSkippedLabel = CinarStrings.t("تخطي", "Skipped")
                                    val swipeSavedLabel = CinarStrings.t("حُفظ", "Saved")
                                    val dragFraction = (dragOffsetX.value / 240f).coerceIn(-1f, 1f)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(0.76f)
                                            .graphicsLayer {
                                                translationX = dragOffsetX.value
                                                rotationZ = dragFraction * 9.5f
                                                val sc = 1f - abs(dragFraction) * 0.03f
                                                scaleX = sc
                                                scaleY = sc
                                            }
                                            .pointerInput(current.id) {
                                                detectHorizontalDragGestures(
                                                    onDragEnd = {
                                                        dragScope.launch {
                                                            when {
                                                                dragOffsetX.value > 190f -> {
                                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                    lastSwipeDirection = 1
                                                                    lastSwipeLabel = swipeSavedLabel
                                                                    onSwipeLike(current, LibraryStatus.WATCHLIST)
                                                                    dragOffsetX.snapTo(0f)
                                                                    swipeIndex++
                                                                }
                                                                dragOffsetX.value < -190f -> {
                                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                    lastSwipeDirection = 1
                                                                    lastSwipeLabel = swipeSkippedLabel
                                                                    dragOffsetX.snapTo(0f)
                                                                    swipeIndex++
                                                                }
                                                                else -> {
                                                                    dragOffsetX.animateTo(
                                                                        0f,
                                                                        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    },
                                                    onDragCancel = {
                                                        dragScope.launch { dragOffsetX.animateTo(0f, tween(200)) }
                                                    },
                                                    onHorizontalDrag = { _, dragAmount ->
                                                        dragScope.launch {
                                                            dragOffsetX.snapTo((dragOffsetX.value + dragAmount).coerceIn(-360f, 360f))
                                                        }
                                                    }
                                                )
                                            }
                                            .cinarPressScale(cardInteraction, 0.985f)
                                            .clip(RoundedCornerShape(30.dp))
                                            .border(
                                                1.5.dp,
                                                when {
                                                    dragFraction > 0.25f -> Brush.linearGradient(listOf(CinarSuccess, CinarOliveSoft))
                                                    dragFraction < -0.25f -> Brush.linearGradient(listOf(CinarDanger, CinarWarmStone))
                                                    else -> Brush.linearGradient(listOf(accentPrimary.copy(alpha = 0.65f), accentSecondary.copy(alpha = 0.55f)))
                                                },
                                                RoundedCornerShape(30.dp)
                                            )
                                            .clickable(
                                                interactionSource = cardInteraction,
                                                indication = androidx.compose.foundation.LocalIndication.current,
                                                onClick = { onItemClick(cardItem) }
                                            )
                                    ) {
                                        CinarArtworkImage(item = cardItem, preferBackdrop = true, contentDescription = cardItem.title, modifier = Modifier.fillMaxSize())
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x99050605), Color(0xF0050605))))
                                        )
                                        if (abs(dragFraction) > 0.14f) {
                                            val isLikeDrag = dragFraction > 0f
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = (if (isLikeDrag) CinarOliveDeep else CinarDanger).copy(alpha = 0.88f),
                                                border = BorderStroke(1.5.dp, CinarPureWhite.copy(alpha = 0.85f)),
                                                modifier = Modifier
                                                    .align(if (isLikeDrag) Alignment.TopStart else Alignment.TopEnd)
                                                    .padding(top = 64.dp, start = 20.dp, end = 20.dp)
                                                    .alpha(abs(dragFraction).coerceIn(0f, 1f))
                                            ) {
                                                Text(
                                                    text = if (isLikeDrag) CinarStrings.t("حفظ ✓", "SAVE") else CinarStrings.t("تخطي ✕", "SKIP"),
                                                    color = CinarPureWhite,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 15.sp,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                        Row(
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            CinarRatingPill(cardItem.rating)
                                            CinarMetaPill(CinarStrings.t("${cardItem.matchPercent}% توافق", "${cardItem.matchPercent}% Match"), accent = accentPrimary)
                                        }
                                        Column(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(20.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(cardItem.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = Color.White)
                                            Text("${cardItem.year} • ${cardItem.genres.take(3).joinToString(" • ")}", color = CinarChampagneGold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                            Text(cardItem.synopsis, color = Color.White.copy(alpha = 0.85f), maxLines = 3, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                                val skippedLabel = CinarStrings.t("تخطي", "Skipped")
                                val savedLabel = CinarStrings.t("حُفظ", "Saved")
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (swipeIndex > 0) {
                                        Surface(
                                            onClick = {
                                                if (swipeIndex > 0) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    lastSwipeDirection = -1
                                                    swipeIndex--
                                                    lastSwipeLabel = null
                                                }
                                            },
                                            interactionSource = undoInteraction,
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            border = BorderStroke(1.dp, CinarWarmStone.copy(alpha = 0.30f)),
                                            modifier = Modifier
                                                .size(50.dp)
                                                .cinarPressScale(undoInteraction, 0.92f)
                                                .testTag("swipe_undo_button")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Rounded.Replay, contentDescription = CinarStrings.t("تراجع عن البطاقة السابقة", "Undo last card"), tint = MaterialTheme.colorScheme.onSurface)
                                            }
                                        }
                                    }
                                    Surface(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            lastSwipeDirection = 1
                                            lastSwipeLabel = skippedLabel
                                            swipeIndex++
                                        },
                                        interactionSource = skipInteraction,
                                        shape = CircleShape,
                                        color = CinarDanger.copy(alpha = 0.22f),
                                        border = BorderStroke(1.2.dp, CinarDanger),
                                        modifier = Modifier
                                            .size(64.dp)
                                            .cinarPressScale(skipInteraction, 0.90f)
                                            .testTag("swipe_skip_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.Close, contentDescription = CinarStrings.t("تخطي", "Skip"), tint = CinarDanger, modifier = Modifier.size(30.dp))
                                        }
                                    }
                                    Surface(
                                        onClick = { onItemClick(current) },
                                        interactionSource = detailInteraction,
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .size(54.dp)
                                            .cinarPressScale(detailInteraction, 0.92f)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.Style, contentDescription = CinarStrings.t("التفاصيل", "Details"), tint = MaterialTheme.colorScheme.onSurface)
                                        }
                                    }
                                    Surface(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            lastSwipeDirection = 1
                                            lastSwipeLabel = savedLabel
                                            onSwipeLike(current, LibraryStatus.WATCHLIST)
                                            swipeIndex++
                                        },
                                        interactionSource = likeInteraction,
                                        shape = CircleShape,
                                        color = CinarSuccess.copy(alpha = 0.24f),
                                        border = BorderStroke(1.2.dp, CinarSuccess),
                                        modifier = Modifier
                                            .size(64.dp)
                                            .cinarPressScale(likeInteraction, 0.90f)
                                            .testTag("swipe_like_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.Favorite, contentDescription = CinarStrings.t("حفظ في قائمتي", "Save to Watchlist"), tint = CinarSuccess, modifier = Modifier.size(30.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "calendar" -> {
                    item {
                        val reminderIds = remember(reminders) { reminders.map { it.id }.toSet() }
                        val todayEpoch = remember { currentLocalEpochDay() }
                        val filteredCalendar = remember(homeState.upcomingCalendar, calendarFilterKey, reminderIds, todayEpoch) {
                            filterCalendarItems(
                                items = homeState.upcomingCalendar,
                                filterKey = calendarFilterKey,
                                reminderIds = reminderIds,
                                todayEpochDay = todayEpoch
                            )
                        }
                        val calFilters = listOf(
                            "ALL" to CinarStrings.t("الكل", "All"),
                            "ANIME" to CinarStrings.t("أنمي", "Anime"),
                            "SERIES" to CinarStrings.t("مسلسلات", "Series"),
                            "TODAY" to CinarStrings.t("اليوم", "Today"),
                            "WEEK" to CinarStrings.t("هذا الأسبوع", "This Week"),
                            "REMINDERS" to CinarStrings.t("تذكيراتي (${reminders.size})", "Reminders (${reminders.size})")
                        )
                        val isArCalendar = com.example.core.LocalIsArabic.current
                        Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = accentPrimary)
                                    Text(
                                        CinarStrings.t("تقويم الحلقات والتذكيرات", "Release Calendar & Alerts"),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                                CinarMetaPill("${filteredCalendar.size}", accent = CinarChampagneGold)
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(calFilters, key = { "cal_f_${it.first}" }) { (key, lbl) ->
                                    val active = calendarFilterKey == key
                                    val chipInter = remember { MutableInteractionSource() }
                                    Surface(
                                        onClick = { calendarFilterKey = key },
                                        interactionSource = chipInter,
                                        shape = RoundedCornerShape(50),
                                        color = if (active) CinarOliveSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                                        border = BorderStroke(1.dp, if (active) CinarOliveSoft else CinarWarmStone.copy(alpha = 0.30f)),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .cinarPressScale(chipInter, 0.94f)
                                            .testTag("calendar_filter_$key")
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                            Text(
                                                text = lbl,
                                                color = if (active) Color(0xFF0A0C0A) else CinarPureWhite,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (active) FontWeight.Black else FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                            if (homeState.upcomingCalendar.isEmpty()) {
                                CinarLuxuryGlassCard(shape = RoundedCornerShape(20.dp)) {
                                    Text(
                                        CinarStrings.t("جاري تحديث الجدول المباشر من TVMaze...", "Syncing live broadcast schedule from TVMaze..."),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            } else if (filteredCalendar.isEmpty()) {
                                CinarLuxuryGlassCard(shape = RoundedCornerShape(20.dp)) {
                                    Text(
                                        CinarStrings.t("لا توجد حلقات مجدولة ضمن هذا الفلتر حالياً.", "No episodes match this calendar filter."),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                            filteredCalendar.forEachIndexed { idx, cal ->
                                val hasReminder = reminders.any { it.id == cal.id }
                                val countdown = computeCalendarCountdownTag(cal.airDate, todayEpoch, isArCalendar)
                                val bellInteraction = remember { MutableInteractionSource() }
                                val bellBg by animateColorAsState(
                                    if (hasReminder) accentPrimary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainer,
                                    tween(220),
                                    label = "cal_bell_bg"
                                )
                                CinarStaggeredReveal(index = idx) {
                                    CinarLuxuryGlassCard(
                                        shape = RoundedCornerShape(20.dp),
                                        accentPrimary = if (hasReminder) accentPrimary else MaterialTheme.colorScheme.outlineVariant,
                                        accentSecondary = accentSecondary
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        cal.title,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    CinarMetaPill(countdown, accent = CinarChampagneGold)
                                                }
                                                Text(cal.episodeLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(
                                                    "${cal.mediaType.label(isArCalendar)} • ${cal.airDate} • ${cal.airTime}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = accentPrimary
                                                )
                                            }
                                            Surface(
                                                onClick = { onToggleReminder(cal) },
                                                interactionSource = bellInteraction,
                                                shape = CircleShape,
                                                color = bellBg,
                                                border = BorderStroke(1.dp, if (hasReminder) accentPrimary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .cinarPressScale(bellInteraction, 0.90f)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        if (hasReminder) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                                                        contentDescription = CinarStrings.t("تذكير بالحلقة", "Episode reminder"),
                                                        tint = if (hasReminder) accentPrimary else MaterialTheme.colorScheme.onSurfaceVariant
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

                "social" -> {
                    item {
                        Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Groups, contentDescription = null, tint = accentPrimary)
                                Text(CinarStrings.t("غرف المشاهدة الجماعية", "CINAR Watch Party Rooms"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                            }
                            if (!isSignedIn) {
                                CinarLuxuryGlassCard(
                                    shape = RoundedCornerShape(22.dp),
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    accentPrimary = accentPrimary,
                                    accentSecondary = accentSecondary
                                ) {
                                    Row(
                                        modifier = Modifier.padding(18.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(accentPrimary.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Groups, contentDescription = null, tint = accentPrimary)
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                CinarStrings.t("الوضع المحلي نشط", "Local Mode Active"),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                CinarStrings.t(
                                                    "بروفايلاتك ومكتبتك وإضافاتك تعمل محلياً بالكامل. غرف المشاهدة السحابية اختيارية وتتطلب تفعيل المزامنة السحابية وتسجيل الدخول.",
                                                    "Your profiles, library, and addons work 100% locally. Cloud Watch Parties are optional and require cloud sync & sign-in."
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            } else {
                                OutlinedTextField(
                                    value = roomCodeInput,
                                    onValueChange = { roomCodeInput = it },
                                    label = { Text(CinarStrings.t("رمز الغرفة (Room Code)", "Enter Room Code")) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = accentPrimary,
                                        unfocusedBorderColor = accentPrimary.copy(alpha = 0.28f)
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp)
                                )
                                CinarGradientButton(
                                    text = CinarStrings.t("انضمام إلى الغرفة", "Join Room"),
                                    icon = Icons.Rounded.Groups,
                                    onClick = {
                                        if (roomCodeInput.isNotBlank()) {
                                            onJoinRoom(roomCodeInput.trim())
                                            roomCodeInput = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                watchRooms.forEachIndexed { idx, room ->
                                    CinarStaggeredReveal(index = idx) {
                                        CinarLuxuryGlassCard(
                                            onClick = { onOpenRoom(room.id) },
                                            shape = RoundedCornerShape(20.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("watch_room_card_${room.id}")
                                        ) {
                                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(room.roomName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                Text(
                                                    CinarStrings.t(
                                                        "العمل: ${room.mediaTitle} • الرمز: ${room.id}",
                                                        "Movie: ${room.mediaTitle} • Code: ${room.id}"
                                                    ),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = CinarChampagneGold
                                                )
                                                Text(
                                                    CinarStrings.t(
                                                        "${room.memberUids.size} أعضاء • الحالة: ${room.status} • اضغط للدخول",
                                                        "${room.memberUids.size} members • Status: ${room.status} • Tap to enter"
                                                    ),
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
                }
            }
        }
    }
}

@Composable
private fun AiToolMiniCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    CinarLuxuryGlassCard(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        accentPrimary = accent,
        accentSecondary = CinarOliveSoft,
        modifier = Modifier
            .width(180.dp)
            .cinarShimmerSweep(alpha = 0.06f, durationMillis = 4200)
    ) {
        Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.20f))
                    .border(1.dp, accent.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

internal fun parseIsoDateToEpochDay(isoDate: String): Long? {
    val parts = isoDate.trim().split("-")
    if (parts.size < 3) return null
    val y = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    val d = parts[2].take(2).toIntOrNull() ?: return null
    if (m !in 1..12 || d !in 1..31) return null
    val adjY = y - if (m <= 2) 1 else 0
    val era = if (adjY >= 0) adjY / 400 else (adjY - 399) / 400
    val yoe = adjY - era * 400
    val doy = (153 * (m + if (m > 2) -3 else 9) + 2) / 5 + d - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era * 146097L + doe - 719468L
}

private fun currentLocalEpochDay(): Long {
    val cal = java.util.Calendar.getInstance()
    val y = cal.get(java.util.Calendar.YEAR)
    val m = cal.get(java.util.Calendar.MONTH) + 1
    val d = cal.get(java.util.Calendar.DAY_OF_MONTH)
    return parseIsoDateToEpochDay(String.format(java.util.Locale.US, "%04d-%02d-%02d", y, m, d)) ?: 0L
}

internal fun computeCalendarCountdownTag(airDate: String, todayEpochDay: Long, isArabic: Boolean): String {
    val parsedDay = parseIsoDateToEpochDay(airDate)
        ?: return airDate.ifBlank { if (isArabic) "قريباً" else "Soon" }
    val diff = parsedDay - todayEpochDay
    return when {
        diff <= 0L -> if (isArabic) "اليوم" else "Today"
        diff == 1L -> if (isArabic) "غداً" else "Tomorrow"
        diff <= 7L -> if (isArabic) "خلال $diff أيام" else "In ${diff}d"
        else -> airDate
    }
}

internal fun filterCalendarItems(
    items: List<CalendarItem>,
    filterKey: String,
    reminderIds: Set<String>,
    todayEpochDay: Long
): List<CalendarItem> = when (filterKey) {
    "TODAY" -> items.filter { cal ->
        val d = parseIsoDateToEpochDay(cal.airDate)
        d != null && (d - todayEpochDay) <= 0L
    }
    "WEEK" -> items.filter { cal ->
        val d = parseIsoDateToEpochDay(cal.airDate)
        d != null && (d - todayEpochDay) in 0L..7L
    }
    "ANIME" -> items.filter { it.mediaType == MediaType.ANIME }
    "SERIES" -> items.filter { it.mediaType == MediaType.SERIES }
    "REMINDERS" -> items.filter { it.id in reminderIds }
    else -> items
}

