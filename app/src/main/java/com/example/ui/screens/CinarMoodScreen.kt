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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.MediaItem
import com.example.core.MoodPreset
import com.example.ui.HomeUiState
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarGlowIcon
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarPosterCard
import com.example.ui.components.CinarPosterPrefetchEffect
import com.example.ui.components.CinarStaggeredReveal
import com.example.ui.components.SectionHeader
import com.example.ui.components.cinarAnimatedLuxuryBorder
import com.example.ui.components.cinarIsolateHorizontalScroll
import com.example.ui.components.cinarOutgoingSectionBlur
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary
import com.example.ui.theme.LocalCinarReducedMotion

private data class MoodCardSpec(
    val preset: MoodPreset,
    val subtitleAr: String,
    val tintHex: Long,
    val matchGenres: List<String>
)

@Composable
fun CinarMoodScreen(
    homeState: HomeUiState,
    selectedMood: MoodPreset?,
    watchedIds: Set<String> = emptySet(),
    onSelectMood: (MoodPreset) -> Unit,
    onItemClick: (MediaItem) -> Unit,
    onItemLongClick: (MediaItem) -> Unit,
    onOpenTrailer: (MediaItem) -> Unit = {},
    onOpenAiStudio: (String) -> Unit,
    onOpenDiscoverClassic: () -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val reducedMotion = LocalCinarReducedMotion.current
    val moodListState = rememberLazyListState()
    val haptic = LocalHapticFeedback.current
    var showAllOverride by remember(selectedMood) { mutableStateOf(false) }
    var dualMoodEnabled by remember { mutableStateOf(false) }
    var secondaryMood by remember { mutableStateOf<MoodPreset?>(null) }
    var selectedDecade by remember { mutableStateOf("all") }
    var roulettePick by remember { mutableStateOf<MediaItem?>(null) }
    var rouletteSpinning by remember { mutableStateOf(false) }

    val moodSpecs = remember {
        listOf(
            MoodCardSpec(MoodPreset.MYSTERY, "حبكات ملتوية ونهايات صادمة", 0xFF121512, listOf("Mystery", "Crime", "Thriller", "غموض", "جريمة")),
            MoodCardSpec(MoodPreset.CALM, "أفلام هادية ودافئة آخر الليل", 0xFF111411, listOf("Drama", "Romance", "Family", "دراما", "رومانسي")),
            MoodCardSpec(MoodPreset.TENSE, "توتر عالٍ وإثارة ما تهدأ", 0xFF151412, listOf("Thriller", "Action", "إثارة", "أكشن")),
            MoodCardSpec(MoodPreset.EPIC, "عوالم خيال علمي ومغامرة كبرى", 0xFF121614, listOf("Sci-Fi", "Fantasy", "Adventure", "خيال علمي", "فانتازيا")),
            MoodCardSpec(MoodPreset.NOSTALGIC, "ضحك خفيف وسهرة مريحة", 0xFF151611, listOf("Comedy", "Family", "Animation", "كوميديا")),
            MoodCardSpec(MoodPreset.DARK, "أجواء ليلية قاتمة ونوار", 0xFF0C0E0C, listOf("Crime", "Mystery", "Horror", "جريمة", "غموض")),
            MoodCardSpec(MoodPreset.CRY, "دراما إنسانية تلمس القلب", 0xFF151313, listOf("Drama", "History", "Romance", "دراما", "تاريخي")),
            MoodCardSpec(MoodPreset.SCARY, "رعب نفسي وتوتر غامض", 0xFF121010, listOf("Horror", "Thriller", "رعب", "إثارة"))
        )
    }

    val allPool = remember(homeState) {
        (homeState.heroItems + homeState.popularMovies + homeState.topRatedMovies +
            homeState.trendingShows + homeState.topRatedSeries + homeState.topAnime +
            homeState.cinemaPicks + homeState.classics)
            .distinctBy { it.id }
    }

    val moodCounts = remember(allPool, moodSpecs) {
        moodSpecs.associate { spec ->
            val cnt = allPool.count { item ->
                item.genres.any { g -> spec.matchGenres.any { k -> g.contains(k, ignoreCase = true) } }
            }
            spec.preset to cnt
        }
    }

    val effectiveMood = if (showAllOverride) null else selectedMood

    val dayOfYear = remember { java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR) }
    val dailyPick = remember(allPool, watchedIds, dayOfYear) {
        pickDailyEditorialTitle(allPool, watchedIds, dayOfYear)
    }

    val filtered = remember(effectiveMood, secondaryMood, dualMoodEnabled, selectedDecade, allPool) {
        val kw1 = effectiveMood?.let { m -> moodSpecs.firstOrNull { it.preset == m }?.matchGenres }.orEmpty()
        val kw2 = if (dualMoodEnabled && secondaryMood != null && secondaryMood != effectiveMood) {
            moodSpecs.firstOrNull { it.preset == secondaryMood }?.matchGenres.orEmpty()
        } else emptyList()
        if (effectiveMood == null) {
            allPool.filter { matchesDecadeKey(it.year, selectedDecade) }.ifEmpty { allPool }.take(14)
        } else {
            scoreDuoMoodMatches(allPool, kw1, kw2, selectedDecade).ifEmpty { allPool.take(10) }
        }
    }
    val instantMatch = remember(filtered, effectiveMood, secondaryMood) {
        if (effectiveMood != null && filtered.isNotEmpty()) {
            filtered.sortedByDescending { it.rating * 10 + it.matchPercent }.firstOrNull()
        } else null
    }

    androidx.compose.runtime.LaunchedEffect(rouletteSpinning) {
        if (rouletteSpinning && filtered.isNotEmpty()) {
            repeat(5) {
                roulettePick = filtered.random()
                kotlinx.coroutines.delay(95L)
            }
            roulettePick = filtered.random()
            rouletteSpinning = false
        }
    }

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        LazyColumn(
            state = moodListState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.statusBarsPadding().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "وش مودك الليلة؟",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (dualMoodEnabled) "اختر مزاجين لدمج التوصية وإيجاد الفيلم الأنسب فوراً"
                                else "اختر الجو اللي بخاطرك، ونجهّز لك أعمالاً على مقاسك",
                                style = MaterialTheme.typography.bodySmall,
                                color = CinarWarmStone
                            )
                        }
                        val dualInter = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                dualMoodEnabled = !dualMoodEnabled
                                if (!dualMoodEnabled) secondaryMood = null
                            },
                            interactionSource = dualInter,
                            shape = RoundedCornerShape(50),
                            color = if (dualMoodEnabled) CinarOliveSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, if (dualMoodEnabled) CinarOliveSoft else CinarWarmStone.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .height(48.dp)
                                .cinarPressScale(dualInter, 0.94f)
                                .testTag("mood_dual_toggle_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                Text(
                                    if (dualMoodEnabled) "مزاج مزدوج ✓" else "دمج مزاجين",
                                    color = if (dualMoodEnabled) Color(0xFF0A0C0A) else CinarPureWhite,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.size(6.dp))
                        val moreInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = onOpenDiscoverClassic,
                            interactionSource = moreInteraction,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                            modifier = Modifier.height(48.dp).cinarPressScale(moreInteraction, 0.94f)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                                Text("تصفح الكل", color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Daily Editorial Pick Hero
            dailyPick?.let { pick ->
                item(key = "mood_daily_pick") {
                    CinarDailyPickHeroCard(
                        item = pick,
                        isWatched = pick.id in watchedIds,
                        onDetails = { onItemClick(pick) },
                        onTrailer = { onOpenTrailer(pick) },
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .cinarOutgoingSectionBlur(moodListState, "mood_daily_pick", reducedMotion)
                    )
                }
            }

            // Duo Night Presets & Era Filter Strip
            item(key = "mood_duo_era_strip") {
                CinarDuoNightPresetsRow(
                    onPickPreset = { preset ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showAllOverride = false
                        dualMoodEnabled = true
                        onSelectMood(preset.moodA)
                        secondaryMood = preset.moodB
                    },
                    selectedDecade = selectedDecade,
                    onSelectDecade = { selectedDecade = it }
                )
            }

            // Interactive Roulette Pick Card (shown when spun)
            roulettePick?.let { picked ->
                item(key = "mood_roulette_card") {
                    CinarRoulettePickCard(
                        item = picked,
                        isSpinning = rouletteSpinning,
                        onSpinAgain = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            rouletteSpinning = true
                        },
                        onOpenDetails = { onItemClick(picked) },
                        onOpenTrailer = { onOpenTrailer(picked) },
                        onDismiss = { roulettePick = null }
                    )
                }
            }

            // 2-Column Atmospheric Movie-Still Backdrop Grid
            item(key = "mood_grid") {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    moodSpecs.chunked(2).forEachIndexed { rowIdx, pair ->
                        CinarStaggeredReveal(index = rowIdx) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEachIndexed { colIdx, spec ->
                                    val isPrimarySelected = effectiveMood == spec.preset
                                    val isSecondarySelected = dualMoodEnabled && secondaryMood == spec.preset && !isPrimarySelected
                                    val isSelected = isPrimarySelected || isSecondarySelected
                                    val matchCount = moodCounts[spec.preset] ?: 0
                                    val interaction = remember { MutableInteractionSource() }
                                    val matchedArtwork = remember(allPool, spec.preset) {
                                        val hits = allPool.filter { item ->
                                            (!item.backdropUrl.isNullOrBlank() || !item.posterUrl.isNullOrBlank()) &&
                                                item.genres.any { g -> spec.matchGenres.any { k -> g.contains(k, ignoreCase = true) } }
                                        }
                                        val candidate = hits.getOrNull((rowIdx * 2 + colIdx) % hits.size.coerceAtLeast(1))
                                            ?: allPool.getOrNull((rowIdx * 2 + colIdx) % allPool.size.coerceAtLeast(1))
                                        candidate?.backdropUrl ?: candidate?.posterUrl
                                    }
                                    val borderColor by animateColorAsState(
                                        targetValue = if (isSelected) CinarOliveSoft else CinarWarmStone.copy(alpha = 0.20f),
                                        animationSpec = tween(if (reducedMotion) 80 else 220),
                                        label = "mood_border"
                                    )
                                    Surface(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            showAllOverride = false
                                            if (dualMoodEnabled && effectiveMood != null && effectiveMood != spec.preset) {
                                                secondaryMood = if (secondaryMood == spec.preset) null else spec.preset
                                            } else {
                                                onSelectMood(spec.preset)
                                                if (secondaryMood == spec.preset) secondaryMood = null
                                            }
                                        },
                                        interactionSource = interaction,
                                        shape = RoundedCornerShape(24.dp),
                                        color = Color(spec.tintHex),
                                        border = BorderStroke(if (isSelected) 1.8.dp else 0.9.dp, borderColor),
                                        shadowElevation = if (isSelected) 10.dp else 3.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(146.dp)
                                            .cinarPressScale(interaction, 0.95f)
                                            .then(
                                                if (isSelected) {
                                                    Modifier.cinarAnimatedLuxuryBorder(
                                                        cornerRadius = 24.dp,
                                                        borderWidth = 1.6.dp
                                                    )
                                                } else Modifier
                                            )
                                            .clip(RoundedCornerShape(24.dp))
                                            .testTag("mood_card_${spec.preset.id}")
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize()) {
                                            if (!matchedArtwork.isNullOrBlank()) {
                                                AsyncImage(
                                                    model = matchedArtwork,
                                                    contentDescription = spec.preset.labelAr,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.verticalGradient(
                                                            listOf(
                                                                if (isSelected) CinarOliveDeep.copy(alpha = 0.45f) else Color(0x55060706),
                                                                Color(0x98070807),
                                                                Color(0xF2060706)
                                                            )
                                                        )
                                                    )
                                            )
                                            if (matchCount > 0) {
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = Color(0xB80A0C0A),
                                                    border = BorderStroke(0.8.dp, CinarWarmStone.copy(alpha = 0.30f)),
                                                    modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                                                ) {
                                                    Text(
                                                        text = "$matchCount عمل",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = CinarPureWhite.copy(alpha = 0.92f),
                                                        fontWeight = FontWeight.SemiBold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                            if (isSelected) {
                                                CinarMetaPill(
                                                    text = if (isSecondarySelected) "ثاني" else "مختار",
                                                    accent = if (isSecondarySelected) CinarWarmStone else CinarOliveSoft,
                                                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                                                )
                                            }
                                            Column(
                                                modifier = Modifier
                                                    .align(Alignment.BottomStart)
                                                    .padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = spec.preset.labelAr,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = CinarPureWhite
                                                )
                                                Text(
                                                    text = spec.subtitleAr,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CinarPureWhite.copy(alpha = 0.78f),
                                                    maxLines = 2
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

            // Ask AI Mood Concierge Banner
            item {
                CinarLuxuryGlassCard(
                    onClick = { onOpenAiStudio("mood") },
                    shape = RoundedCornerShape(24.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .cinarShimmerSweep(alpha = 0.05f, durationMillis = 4200)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(accentSecondary.copy(alpha = 0.24f))
                                .border(1.dp, accentPrimary.copy(alpha = 0.30f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            CinarGlowIcon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = accentPrimary, iconSize = 21.dp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("اوصف شعورك للمساعد الذكي", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                            Text("تلميحات بدون حرق، اقتراح أعمى، أو وصف مشهد عالق في بالك", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForwardIos,
                            contentDescription = null,
                            tint = CinarWarmStone,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            // Instant Match Spotlight Card
            instantMatch?.let { match ->
                item(key = "mood_instant_match") {
                    CinarLuxuryGlassCard(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onItemClick(match)
                        },
                        shape = RoundedCornerShape(24.dp),
                        accentPrimary = CinarOliveSoft,
                        accentSecondary = CinarWarmStone,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .cinarAnimatedLuxuryBorder(cornerRadius = 24.dp, borderWidth = 1.2.dp)
                            .testTag("mood_instant_match_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AsyncImage(
                                model = match.posterUrl ?: match.backdropUrl,
                                contentDescription = match.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 64.dp, height = 92.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.dp, CinarOliveSoft.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                CinarMetaPill(
                                    text = if (dualMoodEnabled && secondaryMood != null)
                                        "أفضل مطابقة مزدوجة • ${match.matchPercent}%"
                                    else "أفضل ترشيح لك • ${match.matchPercent}%",
                                    accent = CinarOliveSoft
                                )
                                Text(
                                    text = match.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = CinarPureWhite,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${match.year} • ★ ${match.rating} • ${match.genres.take(2).joinToString(" • ")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CinarWarmStone,
                                    maxLines = 1
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForwardIos,
                                contentDescription = "فتح التفاصيل",
                                tint = CinarPureWhite,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Instant Results Row with smooth AnimatedContent cross-fade, Reset & Quick Shuffle
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        val headerTitle = when {
                            effectiveMood == null -> "مقترحات تليق بذوقك"
                            dualMoodEnabled && secondaryMood != null -> "مزيج: ${effectiveMood.labelAr} + ${secondaryMood!!.labelAr}"
                            else -> "اختيارات: ${effectiveMood.labelAr}"
                        }
                        SectionHeader(
                            title = headerTitle,
                            subtitle = if (effectiveMood == null) "الليلة" else "${filtered.size} عمل"
                        )
                    }
                    if (effectiveMood != null) {
                        val resetInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showAllOverride = true
                            },
                            interactionSource = resetInteraction,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .height(48.dp)
                                .cinarPressScale(resetInteraction, 0.94f)
                                .testTag("mood_reset_all_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                Text("الكل", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    if (filtered.isNotEmpty()) {
                        val shuffleInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                roulettePick = filtered.random()
                                rouletteSpinning = !reducedMotion
                            },
                            interactionSource = shuffleInteraction,
                            shape = RoundedCornerShape(50),
                            color = CinarOliveDeep.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .height(48.dp)
                                .cinarPressScale(shuffleInteraction, 0.94f)
                                .testTag("mood_random_pick_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = CinarPureWhite, modifier = Modifier.size(16.dp))
                                Text("روليت", color = CinarPureWhite, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                val resultsRowState = rememberLazyListState()
                CinarPosterPrefetchEffect(resultsRowState, filtered)
                AnimatedContent(
                    targetState = Triple(effectiveMood, secondaryMood, selectedDecade),
                    transitionSpec = {
                        fadeIn(tween(if (reducedMotion) 80 else 260)) togetherWith
                            fadeOut(tween(if (reducedMotion) 60 else 180))
                    },
                    label = "mood_results_fade"
                ) { _ ->
                    LazyRow(
                        state = resultsRowState,
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.cinarIsolateHorizontalScroll()
                    ) {
                        items(filtered.distinctBy { it.id }, key = { it.id }) { item ->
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
    }
}
