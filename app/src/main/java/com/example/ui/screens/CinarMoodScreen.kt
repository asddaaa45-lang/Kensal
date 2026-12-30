package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.MediaItem
import com.example.core.MoodPreset
import com.example.ui.HomeUiState
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarGlowEmoji
import com.example.ui.components.CinarGlowIcon
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarPosterCard
import com.example.ui.components.CinarStaggeredReveal
import com.example.ui.components.SectionHeader
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarCrimson
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarRoyalYellow
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary
import com.example.ui.theme.LocalCinarReducedMotion

private data class MoodCardSpec(
    val preset: MoodPreset,
    val emoji: String,
    val subtitleAr: String,
    val icon: ImageVector,
    val colors: List<Color>,
    val jewelTint: Color
)

@Composable
fun CinarMoodScreen(
    homeState: HomeUiState,
    selectedMood: MoodPreset?,
    onSelectMood: (MoodPreset) -> Unit,
    onItemClick: (MediaItem) -> Unit,
    onItemLongClick: (MediaItem) -> Unit,
    onOpenAiStudio: (String) -> Unit,
    onOpenDiscoverClassic: () -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val reducedMotion = LocalCinarReducedMotion.current

    val moodSpecs = listOf(
        MoodCardSpec(MoodPreset.MYSTERY, "🕵️", "حبكات ملتوية ونهايات صادمة", Icons.Rounded.Psychology, listOf(Color(0xFF15151B), Color(0xFF08080B)), CinarPureWhite),
        MoodCardSpec(MoodPreset.CALM, "🌙", "أفلام دافئة وهادئة قبل النوم", Icons.Rounded.NightsStay, listOf(Color(0xFF121217), Color(0xFF07070A)), CinarPureWhite),
        MoodCardSpec(MoodPreset.TENSE, "⚡", "إثارة وتشويق لا يتوقف", Icons.Rounded.Bolt, listOf(Color(0xFF16161C), Color(0xFF09090D)), CinarCrimson),
        MoodCardSpec(MoodPreset.EPIC, "🚀", "عوالم خيال علمي ومغامرة كبرى", Icons.Rounded.Explore, listOf(Color(0xFF15151A), Color(0xFF08080B)), CinarRoyalYellow),
        MoodCardSpec(MoodPreset.NOSTALGIC, "😄", "ضحك خفيف وحنين جميل", Icons.Rounded.SentimentVerySatisfied, listOf(Color(0xFF131318), Color(0xFF07070A)), CinarPureWhite),
        MoodCardSpec(MoodPreset.DARK, "🖤", "أجواء ليلية قاتمة ونوار", Icons.Rounded.DarkMode, listOf(Color(0xFF111116), Color(0xFF050507)), CinarCrimson)
    )

    val allPool = (homeState.popularMovies + homeState.trendingShows + homeState.topAnime + homeState.cinemaPicks).distinctBy { it.id }
    val filtered = if (selectedMood == null) {
        allPool.take(12)
    } else {
        val keywords = when (selectedMood) {
            MoodPreset.MYSTERY -> listOf("Mystery", "Crime", "Thriller", "غموض", "جريمة", "إثارة")
            MoodPreset.CALM -> listOf("Drama", "Romance", "Family", "دراما", "رومانسي", "عائلي")
            MoodPreset.TENSE -> listOf("Thriller", "Action", "Horror", "أكشن", "رعب", "إثارة")
            MoodPreset.EPIC -> listOf("Sci-Fi", "Fantasy", "Adventure", "خيال", "مغامرة", "فانتازيا")
            MoodPreset.NOSTALGIC -> listOf("Comedy", "Family", "Animation", "كوميديا", "رسوم")
            MoodPreset.DARK -> listOf("Crime", "Mystery", "Horror", "جريمة", "غموض", "رعب")
        }
        allPool.filter { item -> item.genres.any { g -> keywords.any { k -> g.contains(k, ignoreCase = true) } } }
            .ifEmpty { allPool.take(10) }
    }

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        LazyColumn(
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
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CinarGlowEmoji(emoji = "🎭", sizeSp = 22, glowSizeDp = 34.dp)
                            Column {
                                Text(
                                    text = "وش تبي تحس الليلة؟",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = "اختر المزاج والجو، وسينار يرتب لك السهرة المثالية",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        val moreInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = onOpenDiscoverClassic,
                            interactionSource = moreInteraction,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.86f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                            modifier = Modifier.height(48.dp).cinarPressScale(moreInteraction, 0.94f)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                                Text("المزيد", color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 2-Column Monochrome Noir Mood Cards
            item {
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
                                pair.forEach { spec ->
                                    val isSelected = selectedMood == spec.preset
                                    val interaction = remember { MutableInteractionSource() }
                                    val borderColor by animateColorAsState(
                                        targetValue = if (isSelected) CinarPureWhite else Color.White.copy(alpha = 0.16f),
                                        animationSpec = tween(if (reducedMotion) 80 else 220),
                                        label = "mood_border"
                                    )
                                    Surface(
                                        onClick = { onSelectMood(spec.preset) },
                                        interactionSource = interaction,
                                        shape = RoundedCornerShape(26.dp),
                                        color = Color.Transparent,
                                        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
                                        shadowElevation = if (isSelected) 12.dp else 4.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(146.dp)
                                            .cinarPressScale(interaction, 0.95f)
                                            .clip(RoundedCornerShape(26.dp))
                                            .background(Brush.linearGradient(spec.colors))
                                            .testTag("mood_card_${spec.preset.id}")
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White.copy(alpha = 0.08f))
                                                    .border(1.dp, Color.White.copy(alpha = 0.20f), CircleShape)
                                                    .align(Alignment.TopStart),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                CinarGlowEmoji(emoji = spec.emoji, sizeSp = 19, glowSizeDp = 32.dp)
                                            }
                                            if (isSelected) {
                                                CinarMetaPill("مختار", accent = CinarPureWhite, modifier = Modifier.align(Alignment.TopEnd))
                                            }
                                            Column(
                                                modifier = Modifier.align(Alignment.BottomStart),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = spec.preset.labelAr,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Black,
                                                    color = Color.White
                                                )
                                                Text(
                                                    text = spec.subtitleAr,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White.copy(alpha = 0.72f),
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
                            .cinarShimmerSweep(alpha = 0.06f, durationMillis = 4000)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            CinarGlowIcon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CinarPureWhite, iconSize = 22.dp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("اوصف شعورك بالذكاء الاصطناعي", fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground)
                            Text("اسأل سينار، اختيار أعمى، أو ابحث من مشهد تتذكره", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Instant Results Row
            item {
                SectionHeader(
                    title = if (selectedMood == null) "مقترحات سريعة لك" else "اختيارات تناسب مزاج: ${selectedMood.labelAr}"
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        CinarPosterCard(
                            item = item,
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
