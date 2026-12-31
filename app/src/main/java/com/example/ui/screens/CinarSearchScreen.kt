package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.luminance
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
import com.example.core.UiState
import com.example.data.local.SearchHistoryEntity
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarArtworkImage
import com.example.ui.components.CinarGlowEmoji
import com.example.ui.components.CinarGlowIcon
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarPosterCard
import com.example.ui.components.CinarRatingPill
import com.example.ui.components.CinarSearchSkeleton
import com.example.ui.components.CinarSmartEmptyState
import com.example.ui.components.CinarSmartErrorCard
import com.example.ui.components.CinarStaggeredReveal
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveMuted
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CinarSearchScreen(
    query: String,
    resultsState: UiState<List<MediaItem>>,
    history: List<SearchHistoryEntity>,
    trendingSuggestions: List<MediaItem> = emptyList(),
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    onClearHistory: () -> Unit,
    onItemClick: (MediaItem) -> Unit,
    onOpenSceneFinder: () -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val haptic = LocalHapticFeedback.current
    var filterType by remember { mutableStateOf<MediaType?>(null) }
    var searchRefineMode by remember { mutableStateOf("ALL") }

    val quickLocalHits = remember(query, trendingSuggestions) {
        if (query.trim().length < 2) emptyList()
        else trendingSuggestions.filter {
            it.title.contains(query.trim(), true) ||
                it.originalTitle.contains(query.trim(), true) ||
                it.genres.any { g -> g.contains(query.trim(), true) }
        }.take(6)
    }

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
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
                                text = CinarStrings.t("البحث الذكي", "CINAR Search"),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = CinarStrings.t("أفلام • مسلسلات • أنمي • مخرجين • استوديوهات", "Movies • Series • Anime • People"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            CinarStrings.t("ابحث باسم العمل أو المخرج...", "Search titles, people, studios..."),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    leadingIcon = {
                        CinarGlowIcon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground, iconSize = 20.dp)
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange(""); onSearch("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = CinarStrings.t("مسح البحث", "Clear search"), tint = MaterialTheme.colorScheme.onBackground)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth().testTag("search_input")
                )

                // Type Filter Pills
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        SearchFilterPill(CinarStrings.t("الكل", "All"), filterType == null) { filterType = null }
                    }
                    items(MediaType.entries) { type ->
                        SearchFilterPill(CinarStrings.t(type.labelAr, type.labelEn), filterType == type) { filterType = type }
                    }
                }

                // AI Scene Finder Spotlight Shortcut
                CinarLuxuryGlassCard(
                    onClick = onOpenSceneFinder,
                    shape = RoundedCornerShape(20.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    accentPrimary = accentPrimary,
                    accentSecondary = accentSecondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .cinarShimmerSweep(alpha = 0.06f, durationMillis = 3800)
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
                                .background(accentPrimary.copy(alpha = 0.18f))
                                .border(1.dp, accentPrimary.copy(alpha = 0.45f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            CinarGlowIcon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = accentPrimary, iconSize = 18.dp)
                        }
                        Text(
                            CinarStrings.t("نسيت اسم الفيلم؟ اوصف مشهداً لـ CINAR AI ويطلّعلك صورته!", "Forgot the title? Describe a scene to CINAR AI!"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = resultsState,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "search_results_anim"
            ) { state ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 126.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (state) {
                        is UiState.Loading -> item {
                            CinarSearchSkeleton(modifier = Modifier.padding(top = 6.dp))
                        }

                        is UiState.Error -> item {
                            CinarSmartErrorCard(state.message, onRetry = { onSearch(query) })
                        }

                        is UiState.Success -> {
                            val typeFiltered = if (filterType == null) state.data else state.data.filter { it.type == filterType }
                            val filtered = when (searchRefineMode) {
                                "TOP_RATED" -> typeFiltered.filter { it.rating >= 8.0 }
                                "RECENT" -> typeFiltered.filter { it.year >= 2024 }
                                "CLASSIC" -> typeFiltered.filter { it.year in 1900..2009 }
                                "MYSTERY" -> typeFiltered.filter { item ->
                                    item.genres.any {
                                        it.contains("Mystery", true) || it.contains("Thriller", true) ||
                                            it.contains("غموض") || it.contains("إثارة")
                                    } || item.atmosphereTag.contains("غموض") || item.atmosphereTag.contains("Mystery", true)
                                }
                                "SCIFI" -> typeFiltered.filter { item ->
                                    item.genres.any {
                                        it.contains("Sci-Fi", true) || it.contains("Science", true) ||
                                            it.contains("خيال علمي") || it.contains("Fantasy", true) || it.contains("خيال")
                                    } || item.atmosphereTag.contains("خيال")
                                }
                                "ANIME_JP" -> typeFiltered.filter { item ->
                                    item.type == MediaType.ANIME ||
                                        item.country.contains("JP", true) ||
                                        item.country.contains("Japan", true) ||
                                        item.country.contains("اليابان")
                                }
                                else -> typeFiltered
                            }
                            if (typeFiltered.isNotEmpty()) {
                                item(key = "search_refine_row") {
                                    val refineOptions = listOf(
                                        Triple("ALL", "الكل", "All"),
                                        Triple("TOP_RATED", "تقييم +٨.٠", "8.0+ Rated"),
                                        Triple("RECENT", "حديث ٢٠٢٤+", "2024+ New"),
                                        Triple("CLASSIC", "كلاسيك < ٢٠١٠", "Classic <2010"),
                                        Triple("MYSTERY", "غموض", "Mystery"),
                                        Triple("SCIFI", "خيال علمي", "Sci-Fi"),
                                        Triple("ANIME_JP", "ياباني", "Japanese")
                                    )
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        items(refineOptions, key = { it.first }) { (key, ar, en) ->
                                            val active = searchRefineMode == key
                                            val interaction = remember { MutableInteractionSource() }
                                            Surface(
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    searchRefineMode = key
                                                },
                                                interactionSource = interaction,
                                                shape = RoundedCornerShape(50),
                                                color = if (active) accentPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (active) accentPrimary else CinarWarmStone.copy(alpha = 0.35f)
                                                ),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .cinarPressScale(interaction, 0.95f)
                                                    .testTag("search_refine_$key")
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier.padding(horizontal = 14.dp)
                                                ) {
                                                    Text(
                                                        text = CinarStrings.t(ar, en),
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                                                        color = if (active) MaterialTheme.colorScheme.onPrimary else CinarPureWhite
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if (filtered.isEmpty()) {
                                item {
                                    CinarSmartEmptyState(
                                        title = CinarStrings.t("لا توجد نتائج مطابقة", "No matching titles"),
                                        subtitle = if (typeFiltered.isNotEmpty() && searchRefineMode != "ALL") {
                                            CinarStrings.t("جرّب إزالة فلتر التصفية لعرض كل النتائج.", "Clear the quality/era filter to view all results.")
                                        } else {
                                            CinarStrings.t("جرّب كلمة أخرى أو اوصف المشهد للذكاء الاصطناعي.", "Try another keyword or ask AI Scene Finder.")
                                        },
                                        actionLabel = if (typeFiltered.isNotEmpty() && searchRefineMode != "ALL") {
                                            CinarStrings.t("عرض كل النتائج", "Show All Results")
                                        } else {
                                            CinarStrings.t("ابحث بوصف المشهد", "Open Scene Finder")
                                        },
                                        onAction = {
                                            if (typeFiltered.isNotEmpty() && searchRefineMode != "ALL") {
                                                searchRefineMode = "ALL"
                                            } else {
                                                onOpenSceneFinder()
                                            }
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
                                        if (searchRefineMode != "ALL") {
                                            CinarMetaPill(
                                                text = CinarStrings.t("فلتر مفعّل", "Filtered"),
                                                accent = CinarOliveSoft
                                            )
                                        }
                                    }
                                }
                                itemsIndexed(filtered, key = { _, it -> it.id }) { idx, item ->
                                    CinarStaggeredReveal(index = idx) {
                                        CinarLuxuryGlassCard(
                                            onClick = { onItemClick(item) },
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
                            if (quickLocalHits.isNotEmpty()) {
                                item {
                                    Text(
                                        CinarStrings.t("نتائج سريعة فورية", "Instant Matches"),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CinarChampagneGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        items(quickLocalHits, key = { "quick_${it.id}" }) { hit ->
                                            CinarPosterCard(item = hit, onClick = { onItemClick(hit) })
                                        }
                                    }
                                }
                            }

                            if (history.isNotEmpty()) {
                                item {
                                    val clearInteraction = remember { MutableInteractionSource() }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            CinarStrings.t("بحثك الأخير", "Recent Searches"),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Surface(
                                            onClick = onClearHistory,
                                            interactionSource = clearInteraction,
                                            color = Color.Transparent,
                                            modifier = Modifier
                                                .height(48.dp)
                                                .cinarPressScale(clearInteraction, 0.94f)
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                                Text(CinarStrings.t("مسح", "Clear"), color = CinarChampagneGold, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                                itemsIndexed(history) { idx, entry ->
                                    CinarStaggeredReveal(index = idx) {
                                        CinarLuxuryGlassCard(
                                            onClick = { onSearch(entry.query) },
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Rounded.History, contentDescription = null, tint = accentPrimary, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(10.dp))
                                                Text(entry.query, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = CinarOliveSoft, modifier = Modifier.size(18.dp))
                                        Text(
                                            CinarStrings.t("عمليات بحث شائعة", "Trending Searches"),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("Breaking Bad", "Interstellar", "Attack on Titan", "Dark", "Frieren", "Oppenheimer", "Dune").forEach { sug ->
                                            val chipInteraction = remember { MutableInteractionSource() }
                                            Surface(
                                                onClick = { onSearch(sug) },
                                                interactionSource = chipInteraction,
                                                shape = RoundedCornerShape(50),
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                                                border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.28f)),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .cinarPressScale(chipInteraction, 0.95f)
                                            ) {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                                                    Text(sug, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (trendingSuggestions.isNotEmpty()) {
                                item {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 6.dp)) {
                                        Text(
                                            CinarStrings.t("الأكثر طلباً الآن", "Popular Now"),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            fontWeight = FontWeight.Bold
                                        )
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            items(trendingSuggestions.take(10), key = { "pop_${it.id}" }) { item ->
                                                CinarPosterCard(item = item, onClick = { onItemClick(item) })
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
        if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        tween(220),
        label = "search_pill_border"
    )

    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(50),
        color = if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.80f),
        border = BorderStroke(1.dp, borderCol),
        modifier = Modifier
            .height(48.dp)
            .cinarPressScale(interaction, 0.95f)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = text,
                color = if (active) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                fontSize = 13.sp
            )
        }
    }
}
