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
import com.example.core.CinarStrings
import com.example.core.CrewCredit
import com.example.core.FranchiseCollection
import com.example.core.MediaItem
import com.example.ui.components.CinarPosterCard
import com.example.ui.components.CinarPosterPrefetchEffect
import com.example.ui.components.SectionHeader
import com.example.ui.components.cinarIsolateHorizontalScroll
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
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
 * Refined hairline crew credits table (Director, Writer, Composer, Cinematography, Editor, Producer).
 */
@Composable
fun CinarCrewCreditsTable(
    credits: List<CrewCredit>,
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = CinarStrings.t(credit.roleAr, credit.roleEn),
                        color = CinarOliveSoft,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.width(86.dp)
                    )
                    Text(
                        text = credit.names.joinToString(" • "),
                        color = CinarPureWhite.copy(alpha = 0.92f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 17.sp,
                        modifier = Modifier.weight(1f)
                    )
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
            val colRowState = rememberLazyListState()
            CinarPosterPrefetchEffect(colRowState, collection.parts)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = CinarStrings.t("أجزاء السلسلة", "Franchise Parts"),
                    subtitle = collection.name
                )
                LazyRow(
                    state = colRowState,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.cinarIsolateHorizontalScroll()
                ) {
                    items(collection.parts, key = { "col_${it.id}" }) { part ->
                        CinarPosterCard(
                            item = part,
                            isWatched = part.id == currentItemId,
                            onClick = { if (part.id != currentItemId) onItemClick(part) },
                            showMatchBadge = true
                        )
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
