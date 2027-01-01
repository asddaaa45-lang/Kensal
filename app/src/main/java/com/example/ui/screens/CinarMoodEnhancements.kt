package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CinarStrings
import com.example.core.MediaItem
import com.example.core.MoodPreset
import com.example.ui.components.CinarArtworkImage
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarRatingPill
import com.example.ui.components.cinarAnimatedLuxuryBorder
import com.example.ui.components.cinarIsolateHorizontalScroll
import com.example.ui.components.cinarPressScale
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone
import kotlin.math.abs

data class DuoNightPreset(
    val id: String,
    val labelAr: String,
    val labelEn: String,
    val moodA: MoodPreset,
    val moodB: MoodPreset
)

val cinarDuoNightPresets = listOf(
    DuoNightPreset("date", "سهرة لشخصين", "Date Night", MoodPreset.CALM, MoodPreset.MYSTERY),
    DuoNightPreset("thrill", "حماس وغموض", "Adrenaline Twist", MoodPreset.TENSE, MoodPreset.MYSTERY),
    DuoNightPreset("scifi", "رحلة خيال", "Epic Escape", MoodPreset.EPIC, MoodPreset.DARK),
    DuoNightPreset("cozy", "أمسية مريحة", "Cozy Laughs", MoodPreset.NOSTALGIC, MoodPreset.CALM)
)

fun pickDailyEditorialTitle(
    pool: List<MediaItem>,
    watchedIds: Set<String>,
    dayOfYear: Int
): MediaItem? {
    if (pool.isEmpty()) return null
    val unwatchedTop = pool
        .filter { it.id !in watchedIds }
        .sortedByDescending { it.rating * 10.0 + it.matchPercent }
    val candidates = unwatchedTop.ifEmpty {
        pool.sortedByDescending { it.rating * 10.0 + it.matchPercent }
    }
    val topSlice = candidates.take(12)
    return topSlice[abs(dayOfYear) % topSlice.size]
}

fun matchesDecadeKey(year: Int, decadeKey: String): Boolean = when (decadeKey) {
    "2020s" -> year >= 2020
    "2010s" -> year in 2010..2019
    "2000s" -> year in 2000..2009
    "classic" -> year in 1900..1999
    else -> true
}

fun scoreDuoMoodMatches(
    pool: List<MediaItem>,
    primaryKeywords: List<String>,
    secondaryKeywords: List<String>,
    decadeKey: String = "all"
): List<MediaItem> {
    val decadeFiltered = pool.filter { matchesDecadeKey(it.year, decadeKey) }.ifEmpty { pool }
    return decadeFiltered.mapNotNull { item ->
        val hitA = primaryKeywords.isNotEmpty() && item.genres.any { g ->
            primaryKeywords.any { k -> g.contains(k, ignoreCase = true) }
        }
        val hitB = secondaryKeywords.isNotEmpty() && item.genres.any { g ->
            secondaryKeywords.any { k -> g.contains(k, ignoreCase = true) }
        }
        val score = when {
            hitA && hitB -> 300.0 + item.rating * 10.0
            hitA -> 150.0 + item.rating * 10.0
            hitB -> 140.0 + item.rating * 10.0
            primaryKeywords.isEmpty() && secondaryKeywords.isEmpty() -> item.rating * 10.0
            else -> -1.0
        }
        if (score >= 0.0) item to score else null
    }.sortedByDescending { it.second }.map { it.first }
}

@Composable
fun CinarDailyPickHeroCard(
    item: MediaItem,
    isWatched: Boolean,
    onDetails: () -> Unit,
    onTrailer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    CinarLuxuryGlassCard(
        onClick = onDetails,
        shape = RoundedCornerShape(26.dp),
        accentPrimary = CinarChampagneGold,
        accentSecondary = CinarOliveSoft,
        containerColor = Color(0xFF0A0D0A),
        modifier = modifier
            .fillMaxWidth()
            .cinarPressScale(interaction, 0.985f)
            .cinarAnimatedLuxuryBorder(cornerRadius = 26.dp, borderWidth = 1.2.dp)
            .testTag("mood_daily_editorial_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
        ) {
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
                            listOf(
                                Color(0x44050705),
                                Color(0xAE070907),
                                Color(0xF5060806)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xD80A0C0A),
                    border = BorderStroke(0.9.dp, CinarChampagneGold.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.WbSunny, null, tint = CinarChampagneGold, modifier = Modifier.size(13.dp))
                        Text(
                            text = CinarStrings.t("اختيار سينار اليوم", "Today's Editorial Pick"),
                            color = CinarPureWhite,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                CinarRatingPill(item.rating)
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = CinarPureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (item.year > 0) CinarMetaPill("${item.year}", accent = CinarOliveSoft, onArtwork = true)
                    if (isWatched) CinarMetaPill(CinarStrings.t("مشاهَد", "Watched"), accent = CinarChampagneGold, onArtwork = true)
                    Spacer(Modifier.weight(1f))
                    Surface(
                        onClick = onTrailer,
                        shape = RoundedCornerShape(50),
                        color = Color(0xCC161B15),
                        border = BorderStroke(0.9.dp, CinarPureWhite.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("mood_daily_trailer_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.SmartDisplay, null, tint = CinarChampagneGold, modifier = Modifier.size(16.dp))
                            Text(
                                text = CinarStrings.t("إعلان", "Trailer"),
                                color = CinarPureWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CinarDuoNightPresetsRow(
    onPickPreset: (DuoNightPreset) -> Unit,
    selectedDecade: String,
    onSelectDecade: (String) -> Unit
) {
    val allErasLabel = CinarStrings.t("كل الحقب", "All Eras")
    val classicLabel = CinarStrings.t("كلاسيك", "Classic")
    val decades = remember(allErasLabel, classicLabel) {
        listOf(
            "all" to allErasLabel,
            "2020s" to "2020+",
            "2010s" to "2010–19",
            "2000s" to "2000–09",
            "classic" to classicLabel
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.cinarIsolateHorizontalScroll()
        ) {
            items(cinarDuoNightPresets, key = { "duo_${it.id}" }) { preset ->
                val inter = remember { MutableInteractionSource() }
                Surface(
                    onClick = { onPickPreset(preset) },
                    interactionSource = inter,
                    shape = RoundedCornerShape(50),
                    color = CinarOliveDeep.copy(alpha = 0.56f),
                    border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .height(48.dp)
                        .cinarPressScale(inter, 0.94f)
                        .testTag("mood_duo_preset_${preset.id}")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                        Text(
                            text = CinarStrings.t(preset.labelAr, preset.labelEn),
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
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.cinarIsolateHorizontalScroll()
        ) {
            items(decades, key = { "era_${it.first}" }) { (key, label) ->
                val active = selectedDecade == key
                Surface(
                    onClick = { onSelectDecade(key) },
                    shape = RoundedCornerShape(50),
                    color = if (active) CinarPureWhite else Color(0xFF101310),
                    border = BorderStroke(0.8.dp, if (active) CinarOliveSoft else Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.height(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text(
                            text = label,
                            color = if (active) Color(0xFF070907) else CinarWarmStone,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CinarRoulettePickCard(
    item: MediaItem,
    isSpinning: Boolean,
    onSpinAgain: () -> Unit,
    onOpenDetails: () -> Unit,
    onOpenTrailer: () -> Unit,
    onDismiss: () -> Unit
) {
    CinarLuxuryGlassCard(
        shape = RoundedCornerShape(26.dp),
        accentPrimary = CinarChampagneGold,
        accentSecondary = CinarOliveSoft,
        containerColor = Color(0xF60A0D0A),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .cinarAnimatedLuxuryBorder(cornerRadius = 26.dp, borderWidth = 1.4.dp)
            .testTag("mood_roulette_result_card")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Casino, null, tint = CinarChampagneGold, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (isSpinning) CinarStrings.t("جاري اختيار العمل...", "Spinning roulette...")
                        else CinarStrings.t("روليت سينار اختارت لك", "CINAR Roulette Pick"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black,
                        color = CinarChampagneGold
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = CinarStrings.t("إغلاق", "Close"), tint = CinarWarmStone)
                }
            }
            AnimatedContent(
                targetState = item,
                transitionSpec = {
                    (fadeIn(tween(150)) + scaleIn(tween(160), initialScale = 0.94f)) togetherWith fadeOut(tween(110))
                },
                label = "roulette_item_anim"
            ) { picked ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CinarArtworkImage(
                        item = picked,
                        preferBackdrop = false,
                        contentDescription = picked.title,
                        modifier = Modifier
                            .size(width = 72.dp, height = 104.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, CinarOliveSoft.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = picked.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = CinarPureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            CinarRatingPill(picked.rating)
                            if (picked.year > 0) CinarMetaPill("${picked.year}", accent = CinarChampagneGold)
                        }
                        if (picked.synopsis.isNotBlank()) {
                            Text(
                                text = picked.synopsis,
                                style = MaterialTheme.typography.bodySmall,
                                color = CinarWarmStone,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenDetails,
                    colors = ButtonDefaults.buttonColors(containerColor = CinarPureWhite, contentColor = Color(0xFF070907)),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(CinarStrings.t("شاهد", "Open"), fontWeight = FontWeight.Bold, softWrap = false)
                }
                OutlinedButton(
                    onClick = onOpenTrailer,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, CinarChampagneGold.copy(alpha = 0.55f)),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.SmartDisplay, null, tint = CinarChampagneGold, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(CinarStrings.t("إعلان", "Trailer"), color = CinarPureWhite, softWrap = false)
                }
                Surface(
                    onClick = onSpinAgain,
                    shape = CircleShape,
                    color = CinarOliveDeep.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.55f)),
                    modifier = Modifier.size(48.dp).testTag("mood_roulette_respin_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Casino, contentDescription = CinarStrings.t("لفة جديدة", "Spin Again"), tint = CinarPureWhite, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}
