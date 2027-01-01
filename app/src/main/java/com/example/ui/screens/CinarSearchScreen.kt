package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Person
import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CinarStrings
import com.example.core.MediaItem
import com.example.core.MediaType
import com.example.core.StudioTile
import com.example.core.UiState
import com.example.data.local.SearchHistoryEntity
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarArtworkImage
import com.example.ui.components.CinarGlowEmoji
import com.example.ui.components.CinarGlowIcon
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarPosterCard
import com.example.ui.components.CinarPosterPrefetchEffect
import com.example.ui.components.CinarRatingPill
import com.example.ui.components.CinarSearchSkeleton
import com.example.ui.components.CinarSmartEmptyState
import com.example.ui.components.CinarSmartErrorCard
import com.example.ui.components.CinarStaggeredReveal
import com.example.ui.components.CinarStudioLogoMark
import com.example.ui.components.cinarIsolateHorizontalScroll
import com.example.ui.components.cinarOutgoingSectionBlur
import com.example.ui.components.cinarPressScale
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary
import com.example.ui.theme.LocalCinarReducedMotion

private data class GenreFilterChip(val key: String, val ar: String, val en: String, val keywords: List<String>)
private data class YearFilterChip(val key: String, val ar: String, val en: String, val match: (Int) -> Boolean)
private data class RatingFilterChip(val key: String, val label: String, val minRating: Double)
private data class LanguageFilterChip(val key: String, val ar: String, val en: String)
private data class SortFilterChip(val key: String, val ar: String, val en: String)

private val genreFilterOptions = listOf(
    GenreFilterChip("ALL", "الكل", "All", emptyList()),
    GenreFilterChip("ACTION", "أكشن", "Action", listOf("Action", "أكشن", "حركة")),
    GenreFilterChip("DRAMA", "دراما", "Drama", listOf("Drama", "دراما")),
    GenreFilterChip("SCIFI", "خيال علمي", "Sci-Fi", listOf("Sci-Fi", "Science", "خيال علمي")),
    GenreFilterChip("MYSTERY", "غموض وإثارة", "Mystery", listOf("Mystery", "Thriller", "غموض", "إثارة")),
    GenreFilterChip("COMEDY", "كوميديا", "Comedy", listOf("Comedy", "كوميديا")),
    GenreFilterChip("FANTASY", "فانتازيا", "Fantasy", listOf("Fantasy", "فانتازيا", "خيال")),
    GenreFilterChip("HORROR", "رعب", "Horror", listOf("Horror", "رعب")),
    GenreFilterChip("CRIME", "جريمة", "Crime", listOf("Crime", "جريمة")),
    GenreFilterChip("ROMANCE", "رومانسي", "Romance", listOf("Romance", "رومانسي"))
)

private val yearFilterOptions = listOf(
    YearFilterChip("ALL", "كل السنوات", "Any Year") { true },
    YearFilterChip("2025", "2025+", "2025+") { it >= 2025 },
    YearFilterChip("2020", "2020–2024", "2020–2024") { it in 2020..2024 },
    YearFilterChip("2010", "2010–2019", "2010–2019") { it in 2010..2019 },
    YearFilterChip("CLASSIC", "كلاسيك <2010", "Classic <2010") { it in 1900..2009 }
)

private val ratingFilterOptions = listOf(
    RatingFilterChip("ALL", "الكل", 0.0),
    RatingFilterChip("6", "+6.0", 6.0),
    RatingFilterChip("7", "+7.0", 7.0),
    RatingFilterChip("8", "+8.0", 8.0),
    RatingFilterChip("8.5", "+8.5", 8.5)
)

private val languageFilterOptions = listOf(
    LanguageFilterChip("ALL", "كل اللغات", "All Languages"),
    LanguageFilterChip("AR", "العربية", "Arabic"),
    LanguageFilterChip("EN", "الإنجليزية", "English"),
    LanguageFilterChip("JA", "اليابانية", "Japanese"),
    LanguageFilterChip("KO", "الكورية", "Korean")
)

private val sortFilterOptions = listOf(
    SortFilterChip("RELEVANCE", "الأكثر صلة", "Relevance"),
    SortFilterChip("RATING", "الأعلى تقييماً", "Top Rated"),
    SortFilterChip("NEWEST", "الأحدث", "Newest")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CinarSearchScreen(
    query: String,
    resultsState: UiState<List<MediaItem>>,
    history: List<SearchHistoryEntity>,
    trendingSuggestions: List<MediaItem> = emptyList(),
    studios: List<StudioTile> = emptyList(),
    watchedIds: Set<String> = emptySet(),
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    onClearHistory: () -> Unit,
    onItemClick: (MediaItem) -> Unit,
    onItemLongClick: (MediaItem) -> Unit = {},
    onStudioClick: (StudioTile) -> Unit = {},
    onOpenSceneFinder: () -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val reducedMotion = LocalCinarReducedMotion.current
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()

    var showAdvancedFilters by remember { mutableStateOf(false) }
    var filterType by remember { mutableStateOf<MediaType?>(null) }
    var selectedGenreKey by remember { mutableStateOf("ALL") }
    var selectedYearKey by remember { mutableStateOf("ALL") }
    var selectedRatingKey by remember { mutableStateOf("ALL") }
    var selectedLanguageKey by remember { mutableStateOf("ALL") }
    var selectedSortKey by remember { mutableStateOf("RELEVANCE") }
    var unwatchedOnly by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrBlank()) {
                onQueryChange(spoken)
                onSearch(spoken)
            }
        }
    }
    val voicePromptText = CinarStrings.t("تحدث باسم الفيلم أو المسلسل", "Say a movie or series title")

    val activeFilterCount = listOf(
        filterType != null,
        selectedGenreKey != "ALL",
        selectedYearKey != "ALL",
        selectedRatingKey != "ALL",
        selectedLanguageKey != "ALL",
        selectedSortKey != "RELEVANCE",
        unwatchedOnly
    ).count { it }

    val selectedGenre = remember(selectedGenreKey) { genreFilterOptions.firstOrNull { it.key == selectedGenreKey } ?: genreFilterOptions.first() }
    val selectedYear = remember(selectedYearKey) { yearFilterOptions.firstOrNull { it.key == selectedYearKey } ?: yearFilterOptions.first() }
    val selectedRating = remember(selectedRatingKey) { ratingFilterOptions.firstOrNull { it.key == selectedRatingKey } ?: ratingFilterOptions.first() }

    fun resetFilters() {
        filterType = null
        selectedGenreKey = "ALL"
        selectedYearKey = "ALL"
        selectedRatingKey = "ALL"
        selectedLanguageKey = "ALL"
        selectedSortKey = "RELEVANCE"
        unwatchedOnly = false
    }

    fun applyFilters(list: List<MediaItem>): List<MediaItem> = filterAndSortSearchItems(
        list = list,
        filterType = filterType,
        genreKeywords = selectedGenre.keywords,
        isMystery = selectedGenre.key == "MYSTERY",
        yearMatch = selectedYear.match,
        minRating = selectedRating.minRating,
        languageKey = selectedLanguageKey,
        sortKey = selectedSortKey,
        unwatchedOnly = unwatchedOnly,
        watchedIds = watchedIds
    )

    val quickLocalHits = remember(query, trendingSuggestions) {
        val clean = query.trim()
        if (clean.length < 2) emptyList()
        else trendingSuggestions.filter { com.example.core.matchesSmartSearchQuery(it, clean) }.take(8)
    }

    // Group matching directors / creators from real loaded catalog & search results
    val groupedPeople = remember(query, resultsState, trendingSuggestions) {
        val pool = ((resultsState as? UiState.Success)?.data.orEmpty() + trendingSuggestions).distinctBy { it.id }
        val clean = com.example.core.normalizeArabicForSearch(query)
        pool.filter { it.director.isNotBlank() }
            .groupBy { it.director.trim() }
            .filter { (director, works) ->
                director.length >= 3 && (
                    clean.isBlank() ||
                        com.example.core.normalizeArabicForSearch(director).contains(clean) ||
                        works.any { com.example.core.matchesSmartSearchQuery(it, query) }
                    )
            }
            .entries
            .sortedByDescending { it.value.size }
            .take(8)
            .map { it.key to it.value.size }
    }

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 880.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CinarGlowEmoji(emoji = "🔍", sizeSp = 22, glowSizeDp = 34.dp)
                        Column {
                            Text(
                                text = CinarStrings.t("البحث والاكتشاف", "Search & Discover"),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = CinarStrings.t("بحث فوري • فلاتر ذكية • استوديوهات • مخرجون", "Live search • Filters • Studios • Creators"),
                                style = MaterialTheme.typography.labelSmall,
                                color = CinarChampagneGold.copy(alpha = 0.85f)
                            )
                        }
                    }
                    // Advanced Filters Toggle Button with active count badge
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showAdvancedFilters = !showAdvancedFilters
                        },
                        shape = RoundedCornerShape(50),
                        color = if (showAdvancedFilters || activeFilterCount > 0) CinarOliveDeep.copy(alpha = 0.85f) else Color(0xFF101310),
                        border = BorderStroke(
                            1.dp,
                            if (showAdvancedFilters || activeFilterCount > 0) CinarChampagneGold.copy(alpha = 0.65f) else CinarOliveSoft.copy(alpha = 0.30f)
                        ),
                        modifier = Modifier.height(48.dp).testTag("search_filters_toggle")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FilterList,
                                contentDescription = CinarStrings.t("فلاتر البحث", "Filters"),
                                tint = if (activeFilterCount > 0) CinarChampagneGold else CinarPureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (activeFilterCount > 0) "${CinarStrings.t("فلاتر", "Filters")} ($activeFilterCount)"
                                else CinarStrings.t("فلاتر", "Filters"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = CinarPureWhite
                            )
                        }
                    }
                }

                // Search Bar
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            CinarStrings.t("ابحث باسم الفيلم، الممثل، المخرج أو التصنيف...", "Search titles, actors, directors, genres..."),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        CinarGlowIcon(Icons.Rounded.Search, contentDescription = null, tint = CinarOliveSoft, iconSize = 20.dp)
                    },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    val voiceIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        putExtra(RecognizerIntent.EXTRA_PROMPT, voicePromptText)
                                    }
                                    runCatching { voiceLauncher.launch(voiceIntent) }
                                },
                                modifier = Modifier.testTag("search_voice_btn")
                            ) {
                                Icon(
                                    Icons.Rounded.Mic,
                                    contentDescription = CinarStrings.t("بحث صوتي", "Voice search"),
                                    tint = CinarChampagneGold
                                )
                            }
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange(""); onSearch("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = CinarStrings.t("مسح البحث", "Clear search"), tint = MaterialTheme.colorScheme.onBackground)
                                }
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CinarOliveSoft,
                        unfocusedBorderColor = CinarWarmStone.copy(alpha = 0.25f),
                        focusedContainerColor = Color(0xFF0E110E),
                        unfocusedContainerColor = Color(0xFF0A0D0A),
                        focusedTextColor = CinarPureWhite,
                        unfocusedTextColor = CinarPureWhite
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth().testTag("search_input")
                )

                // Type Quick Pills
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        SearchFilterPill(CinarStrings.t("الكل", "All"), filterType == null) { filterType = null }
                    }
                    items(MediaType.entries, key = { it.name }) { type ->
                        SearchFilterPill(CinarStrings.t(type.labelAr, type.labelEn), filterType == type) { filterType = type }
                    }
                    item(key = "unwatched_only_pill") {
                        SearchFilterPill(
                            text = CinarStrings.t("غير مشاهَد", "Unwatched"),
                            active = unwatchedOnly,
                            onClick = { unwatchedOnly = !unwatchedOnly }
                        )
                    }
                }

                // Expandable Advanced Filters Drawer (Genre + Year + Rating)
                AnimatedVisibility(
                    visible = showAdvancedFilters,
                    enter = fadeIn(tween(200)) + expandVertically(spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)),
                    exit = fadeOut(tween(150)) + shrinkVertically(tween(180))
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFA0C0F0C),
                        border = BorderStroke(
                            1.dp,
                            Brush.linearGradient(listOf(CinarOliveSoft.copy(alpha = 0.40f), CinarChampagneGold.copy(alpha = 0.22f)))
                        ),
                        modifier = Modifier.fillMaxWidth()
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
                                    CinarStrings.t("تصفية متقدمة", "Advanced Filters"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Black,
                                    color = CinarChampagneGold
                                )
                                if (activeFilterCount > 0) {
                                    Surface(
                                        onClick = { resetFilters() },
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFF161A16),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Rounded.Refresh, null, tint = CinarWarmStone, modifier = Modifier.size(14.dp))
                                            Text(CinarStrings.t("إعادة ضبط", "Reset"), fontSize = 11.sp, color = CinarPureWhite)
                                        }
                                    }
                                }
                            }

                            // Genre Row
                            Text(CinarStrings.t("التصنيف", "Genre"), style = MaterialTheme.typography.labelSmall, color = CinarWarmStone)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(genreFilterOptions, key = { it.key }) { g ->
                                    val active = selectedGenreKey == g.key
                                    SearchCompactChip(CinarStrings.t(g.ar, g.en), active) { selectedGenreKey = g.key }
                                }
                            }

                            // Year Row
                            Text(CinarStrings.t("سنة الإصدار", "Release Year"), style = MaterialTheme.typography.labelSmall, color = CinarWarmStone)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(yearFilterOptions, key = { it.key }) { y ->
                                    val active = selectedYearKey == y.key
                                    SearchCompactChip(CinarStrings.t(y.ar, y.en), active) { selectedYearKey = y.key }
                                }
                            }

                            // Min Rating Row
                            Text(CinarStrings.t("الحد الأدنى للتقييم", "Minimum Rating"), style = MaterialTheme.typography.labelSmall, color = CinarWarmStone)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(ratingFilterOptions, key = { it.key }) { r ->
                                    val active = selectedRatingKey == r.key
                                    SearchCompactChip(
                                        text = if (r.key == "ALL") CinarStrings.t("الكل", "Any") else "★ ${r.label}",
                                        active = active
                                    ) { selectedRatingKey = r.key }
                                }
                            }

                            // Language Row
                            Text(CinarStrings.t("اللغة والمنشأ", "Language & Origin"), style = MaterialTheme.typography.labelSmall, color = CinarWarmStone)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(languageFilterOptions, key = { "lang_${it.key}" }) { lang ->
                                    val active = selectedLanguageKey == lang.key
                                    SearchCompactChip(CinarStrings.t(lang.ar, lang.en), active) {
                                        selectedLanguageKey = lang.key
                                    }
                                }
                            }

                            // Sort Order Row
                            Text(CinarStrings.t("ترتيب النتائج", "Sort Order"), style = MaterialTheme.typography.labelSmall, color = CinarWarmStone)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(sortFilterOptions, key = { "sort_${it.key}" }) { srt ->
                                    val active = selectedSortKey == srt.key
                                    SearchCompactChip(CinarStrings.t(srt.ar, srt.en), active) {
                                        selectedSortKey = srt.key
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = resultsState,
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(140)) },
                modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth().weight(1f),
                label = "search_results_anim"
            ) { state ->
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 126.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Instant local matches while typing
                    if (quickLocalHits.isNotEmpty() && state is UiState.Idle) {
                        item(key = "instant_matches") {
                            val quickRowState = rememberLazyListState()
                            CinarPosterPrefetchEffect(quickRowState, quickLocalHits)
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.cinarOutgoingSectionBlur(listState, "instant_matches", reducedMotion)
                            ) {
                                Text(
                                    CinarStrings.t("اقتراحات فورية أثناء الكتابة", "Instant Suggestions"),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CinarChampagneGold,
                                    fontWeight = FontWeight.Bold
                                )
                                LazyRow(
                                    state = quickRowState,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.cinarIsolateHorizontalScroll()
                                ) {
                                    items(quickLocalHits, key = { "quick_${it.id}" }) { hit ->
                                        CinarPosterCard(
                                            item = hit,
                                            isWatched = hit.id in watchedIds,
                                            onClick = { onItemClick(hit) },
                                            onLongClick = { onItemLongClick(hit) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    when (state) {
                        is UiState.Loading -> item {
                            CinarSearchSkeleton(modifier = Modifier.padding(top = 4.dp))
                        }

                        is UiState.Error -> item {
                            CinarSmartErrorCard(state.message, onRetry = { onSearch(query) })
                        }

                        is UiState.Success -> {
                            val filtered = applyFilters(state.data)

                            // Grouped People / Directors matching query or results
                            if (groupedPeople.isNotEmpty()) {
                                item(key = "search_people_group") {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Rounded.Person, null, tint = CinarChampagneGold, modifier = Modifier.size(17.dp))
                                            Text(
                                                CinarStrings.t("المخرجون والمبدعون", "Directors & Creators"),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = CinarPureWhite
                                            )
                                        }
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(groupedPeople, key = { "dir_${it.first}" }) { (name, count) ->
                                                Surface(
                                                    onClick = { onSearch(name) },
                                                    shape = RoundedCornerShape(16.dp),
                                                    color = Color(0xFF0F130F),
                                                    border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.36f)),
                                                    modifier = Modifier.height(48.dp)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                                        modifier = Modifier.padding(horizontal = 12.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(26.dp)
                                                                .clip(CircleShape)
                                                                .background(CinarOliveDeep.copy(alpha = 0.75f)),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                name.take(1).uppercase(),
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.Black,
                                                                color = CinarPureWhite
                                                            )
                                                        }
                                                        Text(name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CinarPureWhite, maxLines = 1)
                                                        CinarMetaPill("$count", accent = CinarChampagneGold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (filtered.isEmpty()) {
                                item {
                                    CinarSmartEmptyState(
                                        title = CinarStrings.t("لا توجد نتائج مطابقة للفلاتر", "No matching titles"),
                                        subtitle = if (activeFilterCount > 0) {
                                            CinarStrings.t("جرّب إعادة ضبط الفلاتر لعرض كل النتائج.", "Reset active filters to view all matching titles.")
                                        } else {
                                            CinarStrings.t("جرّب كلمة أخرى أو اوصف المشهد للذكاء الاصطناعي.", "Try another keyword or ask AI Scene Finder.")
                                        },
                                        actionLabel = if (activeFilterCount > 0) {
                                            CinarStrings.t("إعادة ضبط الفلاتر", "Reset Filters")
                                        } else {
                                            CinarStrings.t("ابحث بوصف المشهد", "Open Scene Finder")
                                        },
                                        onAction = {
                                            if (activeFilterCount > 0) resetFilters() else onOpenSceneFinder()
                                        }
                                    )
                                }
                            } else {
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            CinarStrings.t("${filtered.size} نتيجة مطابقة", "${filtered.size} matching results"),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = CinarChampagneGold
                                        )
                                        if (activeFilterCount > 0) {
                                            CinarMetaPill(
                                                text = CinarStrings.t("$activeFilterCount فلتر مفعّل", "$activeFilterCount filters active"),
                                                accent = CinarOliveSoft
                                            )
                                        }
                                    }
                                }
                                itemsIndexed(filtered, key = { _, it -> it.id }) { idx, item ->
                                    CinarStaggeredReveal(index = idx) {
                                        CinarLuxuryGlassCard(
                                            onClick = { onItemClick(item) },
                                            onLongClick = { onItemLongClick(item) },
                                            shape = RoundedCornerShape(20.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                CinarArtworkImage(
                                                    item = item,
                                                    preferBackdrop = false,
                                                    contentDescription = item.title,
                                                    modifier = Modifier
                                                        .size(width = 66.dp, height = 96.dp)
                                                        .clip(RoundedCornerShape(14.dp))
                                                )
                                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                                    Text(
                                                        item.title,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onBackground,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        CinarRatingPill(item.rating)
                                                        CinarMetaPill(item.year.toString(), accent = CinarChampagneGold)
                                                        CinarMetaPill(CinarStrings.t(item.type.labelAr, item.type.labelEn))
                                                        if (item.id in watchedIds) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.CheckCircle,
                                                                contentDescription = CinarStrings.t("تمت المشاهدة", "Watched"),
                                                                tint = CinarOliveSoft,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                    }
                                                    if (item.director.isNotBlank()) {
                                                        Text(
                                                            "${CinarStrings.t("إخراج", "Director")}: ${item.director}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = CinarOliveSoft,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Text(
                                                        item.synopsis,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        is UiState.Idle -> {
                            // AI Scene Finder Shortcut
                            item(key = "scene_finder_card") {
                                CinarLuxuryGlassCard(
                                    onClick = onOpenSceneFinder,
                                    shape = RoundedCornerShape(20.dp),
                                    containerColor = Color(0xFF0E120E),
                                    accentPrimary = CinarOliveSoft,
                                    accentSecondary = CinarChampagneGold,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(CinarOliveDeep.copy(alpha = 0.72f))
                                                .border(1.dp, CinarOliveSoft.copy(alpha = 0.55f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CinarChampagneGold, modifier = Modifier.size(18.dp))
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                CinarStrings.t("نسيت اسم الفيلم؟", "Forgot the title?"),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Black,
                                                color = CinarPureWhite
                                            )
                                            Text(
                                                CinarStrings.t("اوصف أي مشهد لـ CINAR AI ويطلعه لك فورًا", "Describe any scene and AI finds it"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CinarWarmStone
                                            )
                                        }
                                    }
                                }
                            }

                            // Studios & Networks Quick Browse Cards
                            if (studios.isNotEmpty()) {
                                item(key = "studios_browse_row") {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Rounded.MovieCreation, null, tint = CinarOliveSoft, modifier = Modifier.size(18.dp))
                                            Text(
                                                CinarStrings.t("تصفح الاستوديوهات والشبكات", "Browse Studios & Networks"),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = CinarPureWhite
                                            )
                                        }
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            items(studios, key = { "srch_studio_${it.id}" }) { studio ->
                                                val inter = remember { MutableInteractionSource() }
                                                Surface(
                                                    onClick = { onStudioClick(studio) },
                                                    interactionSource = inter,
                                                    shape = RoundedCornerShape(18.dp),
                                                    color = Color(0xFF0D100D),
                                                    border = BorderStroke(0.9.dp, Color(studio.accentHex).copy(alpha = 0.35f)),
                                                    modifier = Modifier.cinarPressScale(inter, 0.94f)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                                    ) {
                                                        CinarStudioLogoMark(studio = studio, sizeDp = 36.dp)
                                                        Text(
                                                            text = studio.name,
                                                            style = MaterialTheme.typography.labelLarge,
                                                            fontWeight = FontWeight.Bold,
                                                            color = CinarPureWhite,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Recent Search History
                            if (history.isNotEmpty()) {
                                item(key = "history_header") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            CinarStrings.t("بحثك الأخير", "Recent Searches"),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CinarPureWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Surface(
                                            onClick = onClearHistory,
                                            color = Color.Transparent,
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                                Text(CinarStrings.t("مسح", "Clear"), color = CinarChampagneGold, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                                item(key = "history_chips") {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        history.take(10).forEach { entry ->
                                            Surface(
                                                onClick = { onSearch(entry.query) },
                                                shape = RoundedCornerShape(50),
                                                color = Color(0xFF101310),
                                                border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.28f)),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    modifier = Modifier.padding(horizontal = 14.dp)
                                                ) {
                                                    Icon(Icons.Rounded.History, null, tint = CinarOliveSoft, modifier = Modifier.size(16.dp))
                                                    Text(entry.query, style = MaterialTheme.typography.labelLarge, color = CinarPureWhite)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Trending Searches
                            item(key = "trending_searches") {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = CinarOliveSoft, modifier = Modifier.size(18.dp))
                                        Text(
                                            CinarStrings.t("عمليات بحث شائعة", "Trending Searches"),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CinarPureWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("Breaking Bad", "Interstellar", "Attack on Titan", "Dark", "Frieren", "Oppenheimer", "Dune", "Christopher Nolan").forEach { sug ->
                                            val chipInteraction = remember { MutableInteractionSource() }
                                            Surface(
                                                onClick = { onSearch(sug) },
                                                interactionSource = chipInteraction,
                                                shape = RoundedCornerShape(50),
                                                color = Color(0xFF101310),
                                                border = BorderStroke(1.dp, CinarWarmStone.copy(alpha = 0.26f)),
                                                modifier = Modifier.height(48.dp).cinarPressScale(chipInteraction, 0.95f)
                                            ) {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                                                    Text(sug, style = MaterialTheme.typography.labelLarge, color = CinarPureWhite)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Instant Mood / Vibe Quick Discovery Chips
                            item(key = "mood_tag_strip") {
                                val moodTags = listOf(
                                    Triple("Psychological Thriller", "غموض نفسي", "Thriller"),
                                    Triple("Sci-Fi", "خيال علمي ملحمي", "Sci-Fi"),
                                    Triple("Crime", "جريمة ونوير", "Crime Noir"),
                                    Triple("Drama", "سهرة درامية هادئة", "Quiet Drama"),
                                    Triple("Mystery", "نهاية صادمة", "Twist Ending"),
                                    Triple("Fantasy", "عوالم فانتازيا", "Fantasy")
                                )
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.cinarOutgoingSectionBlur(listState, "mood_tag_strip", reducedMotion)
                                ) {
                                    Text(
                                        CinarStrings.t("اكتشف حسب المزاج والوسم", "Quick Mood & Tag Picks"),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CinarPureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.cinarIsolateHorizontalScroll()
                                    ) {
                                        items(moodTags, key = { "mood_${it.first}" }) { (q, ar, en) ->
                                            val inter = remember { MutableInteractionSource() }
                                            Surface(
                                                onClick = { onSearch(q) },
                                                interactionSource = inter,
                                                shape = RoundedCornerShape(50),
                                                color = CinarOliveDeep.copy(alpha = 0.55f),
                                                border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.42f)),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .cinarPressScale(inter, 0.94f)
                                                    .testTag("search_mood_chip_${q.lowercase().replace(" ", "_")}")
                                            ) {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                                    Text(
                                                        text = CinarStrings.t(ar, en),
                                                        color = CinarPureWhite,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Creator / Director Quick Strip in Idle Mode
                            if (groupedPeople.isNotEmpty()) {
                                item(key = "idle_creators_strip") {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.cinarOutgoingSectionBlur(listState, "idle_creators_strip", reducedMotion)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Rounded.Person, null, tint = CinarChampagneGold, modifier = Modifier.size(17.dp))
                                            Text(
                                                CinarStrings.t("مخرجون وصنّاع سينما", "Featured Creators & Directors"),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = CinarPureWhite
                                            )
                                        }
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.cinarIsolateHorizontalScroll()
                                        ) {
                                            items(groupedPeople, key = { "idle_dir_${it.first}" }) { (name, count) ->
                                                Surface(
                                                    onClick = { onSearch(name) },
                                                    shape = RoundedCornerShape(16.dp),
                                                    color = Color(0xFF0F130F),
                                                    border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.34f)),
                                                    modifier = Modifier.height(48.dp)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                                        modifier = Modifier.padding(horizontal = 12.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(26.dp)
                                                                .clip(CircleShape)
                                                                .background(CinarOliveDeep.copy(alpha = 0.78f)),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                name.take(1).uppercase(),
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.Black,
                                                                color = CinarPureWhite
                                                            )
                                                        }
                                                        Text(name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CinarPureWhite, maxLines = 1)
                                                        CinarMetaPill("$count", accent = CinarChampagneGold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Filtered Popular Catalog Strip (responds live to Genre / Year / Rating filters!)
                            val filteredCatalog = applyFilters(trendingSuggestions)
                            if (filteredCatalog.isNotEmpty()) {
                                item(key = "popular_now_strip") {
                                    val popRowState = rememberLazyListState()
                                    CinarPosterPrefetchEffect(popRowState, filteredCatalog)
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier
                                            .padding(top = 4.dp)
                                            .cinarOutgoingSectionBlur(listState, "popular_now_strip", reducedMotion)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                if (activeFilterCount > 0) CinarStrings.t("نتائج مطابقة من الكتالوج", "Filtered Discover")
                                                else CinarStrings.t("الأكثر طلباً الآن", "Popular Now"),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = CinarPureWhite,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (activeFilterCount > 0) {
                                                CinarMetaPill("${filteredCatalog.size}", accent = CinarChampagneGold)
                                            }
                                        }
                                        LazyRow(
                                            state = popRowState,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.cinarIsolateHorizontalScroll()
                                        ) {
                                            items(filteredCatalog.take(12), key = { "pop_${it.id}" }) { item ->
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
                }
            }
        }
    }
}

@Composable
private fun SearchFilterPill(text: String, active: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val borderCol by animateColorAsState(
        if (active) CinarPureWhite else CinarWarmStone.copy(alpha = 0.28f),
        tween(200),
        label = "search_pill_border"
    )
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(50),
        color = if (active) CinarPureWhite else Color(0xFF101310),
        border = BorderStroke(1.dp, borderCol),
        modifier = Modifier.height(48.dp).cinarPressScale(interaction, 0.95f)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = text,
                color = if (active) Color(0xFF060706) else CinarPureWhite,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun SearchCompactChip(text: String, active: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(50),
        color = if (active) CinarOliveSoft else Color(0xFF141814),
        border = BorderStroke(0.9.dp, if (active) CinarOliveSoft else Color.White.copy(alpha = 0.14f)),
        modifier = Modifier.height(48.dp).cinarPressScale(interaction, 0.94f)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(
                text = text,
                color = if (active) Color(0xFF060706) else CinarPureWhite,
                fontSize = 11.5.sp,
                fontWeight = if (active) FontWeight.Black else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

internal fun matchesSearchLanguage(item: MediaItem, languageKey: String): Boolean {
    if (languageKey == "ALL") return true
    val country = item.country.uppercase()
    val orig = item.originalTitle
    return when (languageKey) {
        "AR" -> country.contains("EG") || country.contains("SA") || country.contains("AE") ||
            country.contains("LB") || country.contains("SY") || country.contains("MA") ||
            country.contains("AR") || country.contains("مصر") || country.contains("سعود") ||
            orig.any { it in '\u0600'..'\u06FF' }
        "JA" -> item.type == MediaType.ANIME || country.contains("JP") ||
            country.contains("JAPAN") || country.contains("اليابان") ||
            orig.any { it in '\u3040'..'\u30FF' }
        "KO" -> country.contains("KR") || country.contains("KOREA") ||
            country.contains("كوريا") || orig.any { it in '\uAC00'..'\uD7AF' }
        "EN" -> country.contains("US") || country.contains("GB") || country.contains("UK") ||
            country.contains("CA") || country.contains("AU") || country.contains("AMERICA") ||
            country.contains("BRIT") || (item.type != MediaType.ANIME && country.isBlank())
        else -> true
    }
}

internal fun filterAndSortSearchItems(
    list: List<MediaItem>,
    filterType: MediaType?,
    genreKeywords: List<String>,
    isMystery: Boolean,
    yearMatch: (Int) -> Boolean,
    minRating: Double,
    languageKey: String,
    sortKey: String,
    unwatchedOnly: Boolean,
    watchedIds: Set<String>
): List<MediaItem> {
    val filtered = list.filter { item ->
        val typeOk = filterType == null || item.type == filterType
        val genreOk = genreKeywords.isEmpty() || item.genres.any { g ->
            genreKeywords.any { k -> g.contains(k, ignoreCase = true) }
        } || (isMystery && item.atmosphereTag.contains("غموض", true))
        val yearOk = yearMatch(item.year)
        val ratingOk = minRating <= 0.0 || item.rating >= minRating
        val langOk = matchesSearchLanguage(item, languageKey)
        val watchedOk = !unwatchedOnly || item.id !in watchedIds
        typeOk && genreOk && yearOk && ratingOk && langOk && watchedOk
    }
    return when (sortKey) {
        "RATING" -> filtered.sortedByDescending { it.rating }
        "NEWEST" -> filtered.sortedByDescending { it.year }
        else -> filtered
    }
}

