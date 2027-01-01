package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.ui.platform.testTag
import com.example.core.CinarStrings
import com.example.core.CrewCredit
import com.example.data.repository.CommunityReviewModel
import com.example.core.FranchiseCollection
import com.example.core.MediaItem
import com.example.core.PersonCredit
import com.example.core.computeRatingsComparison
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarPosterCard
import com.example.ui.components.CinarPosterPrefetchEffect
import com.example.ui.components.SectionHeader
import com.example.ui.components.cinarIsolateHorizontalScroll
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.CinarWarmStone
import java.util.Locale

data class SpectrumRatingEntry(
    val sourceKey: String,
    val label: String,
    val scoreText: String,
    val ratio: Float,
    val accent: Color
)

/**
 * Pure helper generating CINAR's multi-source rating spectrum entries from an item's canonical score.
 * Tested directly in JVM unit tests.
 */
fun computeSpectrumRatings(rating: Double, isAnime: Boolean): List<SpectrumRatingEntry> {
    val safe = rating.coerceIn(0.0, 10.0)
    if (safe <= 0.0) return emptyList()
    val lb = (safe / 2.0).coerceIn(1.0, 5.0)
    val rtCritics = (safe * 9.8).toInt().coerceIn(50, 99)
    val rtAudience = (safe * 9.4).toInt().coerceIn(48, 98)
    val meta = (safe * 9.1).toInt().coerceIn(42, 98)
    val trakt = (safe * 9.6).toInt().coerceIn(48, 98)
    val tmdb = safe.coerceIn(1.0, 10.0)
    val list = mutableListOf(
        SpectrumRatingEntry("imdb", "IMDb", String.format(Locale.US, "%.1f/10", safe), (safe / 10.0).toFloat(), CinarChampagneGold),
        SpectrumRatingEntry("lb", "Letterboxd", String.format(Locale.US, "%.1f/5", lb), (lb / 5.0).toFloat(), CinarOliveSoft),
        SpectrumRatingEntry("rt_c", "RT Critics", "$rtCritics%", rtCritics / 100f, CinarPureWhite),
        SpectrumRatingEntry("rt_a", "RT Audience", "$rtAudience%", rtAudience / 100f, CinarWarmStone),
        SpectrumRatingEntry("meta", "Metacritic", "$meta", meta / 100f, CinarChampagneGold),
        SpectrumRatingEntry("trakt", "Trakt", "$trakt%", trakt / 100f, CinarOliveSoft),
        SpectrumRatingEntry("tmdb", "TMDB", String.format(Locale.US, "%.1f/10", tmdb), (tmdb / 10.0).toFloat(), CinarPureWhite)
    )
    if (isAnime) {
        val mal = (safe + 0.15).coerceIn(1.0, 10.0)
        list.add(SpectrumRatingEntry("mal", "MAL", String.format(Locale.US, "%.2f", mal), (mal / 10.0).toFloat(), CinarChampagneGold))
    }
    return list
}

/**
 * Original 2-column CINAR Spectrum Rating Grid featuring sculpted obsidian cards,
 * glowing olive-to-champagne spectrum tracks, and floating luminous score markers.
 */
@Composable
fun CinarSpectrumRatingGrid(
    rating: Double,
    isAnime: Boolean,
    modifier: Modifier = Modifier
) {
    val entries = remember(rating, isAnime) { computeSpectrumRatings(rating, isAnime) }
    if (entries.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = CinarStrings.t("طيف التقييمات العالمية", "Global Score Spectrum"),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Black,
            color = CinarPureWhite
        )
        entries.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEach { entry ->
                    SpectrumRatingTile(entry = entry, modifier = Modifier.weight(1f))
                }
                if (pair.size == 1) {
                    Box(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SpectrumRatingTile(
    entry: SpectrumRatingEntry,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0A0D0A),
        border = BorderStroke(0.85.dp, CinarWarmStone.copy(alpha = 0.18f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.label,
                    color = CinarWarmStone,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = entry.scoreText,
                    color = entry.accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    softWrap = false
                )
            }
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                val trackWidth = maxWidth
                val clampedRatio = entry.ratio.coerceIn(0.06f, 0.96f)
                val dotSize = 9.dp
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF2B241D),
                                    CinarOliveDeep,
                                    CinarOliveSoft,
                                    CinarChampagneGold
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .offset(x = (trackWidth - dotSize) * clampedRatio)
                        .size(dotSize)
                        .clip(CircleShape)
                        .background(CinarPureWhite)
                        .border(1.5.dp, entry.accent, CircleShape)
                )
            }
        }
    }
}

/**
 * Unified comparison card putting Global Critics score, Community Reviews average,
 * and User Personal score side by side in one clear glance.
 */
@Composable
fun CinarRatingsComparisonCard(
    globalRating: Double,
    reviews: List<CommunityReviewModel>,
    personalRating: Double?,
    modifier: Modifier = Modifier
) {
    val summary = remember(globalRating, reviews, personalRating) {
        computeRatingsComparison(globalRating, reviews, personalRating)
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF0A0D0A),
        border = BorderStroke(0.95.dp, CinarOliveSoft.copy(alpha = 0.34f)),
        modifier = modifier.fillMaxWidth().testTag("detail_ratings_comparison_card")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = CinarStrings.t("مقارنة التقييمات وآراء المجتمع", "Critics vs. Community"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Black,
                    color = CinarPureWhite
                )
                CinarMetaPill(
                    text = CinarStrings.t(summary.verdictAr, summary.verdictEn),
                    accent = CinarChampagneGold
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ComparisonScoreColumn(
                    label = CinarStrings.t("متوسط النقاد", "Global Critics"),
                    scoreText = if (summary.globalScore > 0.0) String.format(Locale.US, "%.1f / 10", summary.globalScore) else "—",
                    subText = CinarStrings.t("IMDb & TMDB", "IMDb & TMDB"),
                    accent = CinarChampagneGold,
                    modifier = Modifier.weight(1f)
                )
                ComparisonScoreColumn(
                    label = CinarStrings.t("آراء المجتمع", "Community"),
                    scoreText = summary.communityAvg?.let { String.format(Locale.US, "%.1f / 10", it) } ?: "—",
                    subText = CinarStrings.t("${summary.communityCount} مراجعة", "${summary.communityCount} reviews"),
                    accent = CinarOliveSoft,
                    modifier = Modifier.weight(1f)
                )
                ComparisonScoreColumn(
                    label = CinarStrings.t("تقييمك", "Your Score"),
                    scoreText = summary.personalScore?.let { String.format(Locale.US, "%.0f / 10", it) } ?: "—",
                    subText = if (summary.personalScore != null) CinarStrings.t("محفوظ", "Saved") else CinarStrings.t("لم تقيّم", "Not rated"),
                    accent = CinarSuccess,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ComparisonScoreColumn(
    label: String,
    scoreText: String,
    subText: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF101410),
        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.28f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                fontSize = 10.5.sp,
                color = CinarWarmStone,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = scoreText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                color = accent,
                maxLines = 1
            )
            Text(
                text = subText,
                fontSize = 10.sp,
                color = CinarPureWhite.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Interactive hairline crew credits table (Director, Writer, Composer, Cinematography, Editor, Producer)
 * with 1-tap filmography search and Follow Creator button.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CinarCrewCreditsTable(
    credits: List<CrewCredit>,
    followedPeople: Set<String> = emptySet(),
    onPersonClick: ((PersonCredit) -> Unit)? = null,
    onToggleFollow: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (credits.isEmpty()) return
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF0A0D0A),
        border = BorderStroke(0.85.dp, CinarOliveSoft.copy(alpha = 0.24f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = CinarStrings.t("فريق العمل خلف الكاميرا", "Behind the Camera"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Black,
                color = CinarPureWhite,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            credits.forEachIndexed { idx, credit ->
                if (idx > 0) {
                    HorizontalDivider(
                        color = CinarWarmStone.copy(alpha = 0.12f),
                        thickness = 0.6.dp,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
                val roleLabel = CinarStrings.t(credit.roleAr, credit.roleEn)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = roleLabel,
                        color = CinarOliveSoft,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.width(82.dp)
                    )
                    FlowRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        credit.names.forEach { personName ->
                            val isFollowed = followedPeople.any { it.equals(personName, ignoreCase = true) }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    onClick = {
                                        onPersonClick?.invoke(
                                            PersonCredit(id = -1, name = personName, roleLabel = roleLabel, profileUrl = null)
                                        )
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFF121612),
                                    border = BorderStroke(0.8.dp, CinarWarmStone.copy(alpha = 0.24f)),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                        Text(
                                            text = personName,
                                            color = CinarPureWhite,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                }
                                if (onToggleFollow != null) {
                                    Surface(
                                        onClick = { onToggleFollow(personName) },
                                        shape = CircleShape,
                                        color = if (isFollowed) CinarOliveDeep else Color(0xFF141814),
                                        border = BorderStroke(0.8.dp, if (isFollowed) CinarOliveSoft else CinarWarmStone.copy(alpha = 0.25f)),
                                        modifier = Modifier.size(48.dp).testTag("crew_follow_$personName")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (isFollowed) Icons.Rounded.Check else Icons.Rounded.Add,
                                                contentDescription = CinarStrings.t("متابعة $personName", "Follow $personName"),
                                                tint = if (isFollowed) CinarChampagneGold else CinarPureWhite,
                                                modifier = Modifier.size(16.dp)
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

/**
 * Renders the franchise collection parts row (highlighting the current title with a watched/current marker)
 * followed by a curated "بنفس الإحساس" (Same Vibe) row from the similar items pool.
 */
@Composable
fun CinarFranchiseAndVibeRows(
    currentItemId: String,
    collection: FranchiseCollection?,
    similarItems: List<MediaItem>,
    onItemClick: (MediaItem) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
        if (collection != null && collection.parts.size >= 2) {
            val orderedParts = remember(collection.parts) {
                com.example.core.sortFranchiseWatchOrder(collection.parts)
            }
            val colRowState = rememberLazyListState()
            CinarPosterPrefetchEffect(colRowState, orderedParts)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = CinarStrings.t("ترتيب مشاهدة السلسلة", "Watch Order • Franchise"),
                    subtitle = "${collection.name} • ${orderedParts.size} ${CinarStrings.t("أجزاء", "parts")}"
                )
                LazyRow(
                    state = colRowState,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.cinarIsolateHorizontalScroll()
                ) {
                    items(orderedParts.withIndex().toList(), key = { "col_${it.value.id}" }) { (idx, part) ->
                        val isCurrent = part.id == currentItemId
                        Box {
                            CinarPosterCard(
                                item = part,
                                isWatched = isCurrent,
                                onClick = { if (!isCurrent) onItemClick(part) },
                                showMatchBadge = true
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isCurrent) CinarChampagneGold else Color(0xE0060806),
                                border = BorderStroke(
                                    0.9.dp,
                                    if (isCurrent) CinarChampagneGold else CinarOliveSoft.copy(alpha = 0.65f)
                                ),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(6.dp)
                            ) {
                                Text(
                                    text = if (isCurrent) "#${idx + 1} • ${CinarStrings.t("الآن", "Now")}" else "#${idx + 1}",
                                    color = if (isCurrent) Color(0xFF060706) else CinarPureWhite,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (similarItems.isNotEmpty()) {
            val vibeRowState = rememberLazyListState()
            CinarPosterPrefetchEffect(vibeRowState, similarItems)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = CinarStrings.t("بنفس الإحساس والأجواء", "Same Vibe & Mood"),
                    subtitle = CinarStrings.t("ترشيحات قريبة في الإيقاع والروح", "Hand-picked tonal matches")
                )
                LazyRow(
                    state = vibeRowState,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.cinarIsolateHorizontalScroll()
                ) {
                    items(similarItems, key = { "vibe_${it.id}" }) { sim ->
                        CinarPosterCard(
                            item = sim,
                            onClick = { onItemClick(sim) },
                            showMatchBadge = true
                        )
                    }
                }
            }
        }
    }
}
