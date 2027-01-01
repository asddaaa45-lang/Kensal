package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.ui.components.CinarGlowIcon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CinarStrings
import com.example.core.LocalIsArabic
import com.example.core.StreamSource
import com.example.core.computeSourceHealthSummary
import com.example.core.displaySubtitle
import com.example.core.displayTitle
import com.example.core.filterAndRankSources
import com.example.core.sourceQualityRankValue
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.cinarPressScale
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.CinarWarmStone

internal fun streamQualityRank(q: String): Int = sourceQualityRankValue(q)

private fun streamQualityShortBadge(q: String): String = when {
    q.contains("4K", true) || q.contains("2160", true) -> "4K"
    q.contains("1440", true) -> "2K"
    q.contains("1080", true) -> "1080"
    q.contains("720", true) -> "720"
    else -> "HD"
}

/**
 * Reusable CINAR Smart Live Sources Bottom Sheet used by both Player and Detail screens.
 * Features live count header, dual count-badged filter pill rows (Tier/Res + Addon/Provider),
 * highlighted "اختيار سينار لك" pick card, and flat scannable technical spec rows.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CinarSmartSourcesSheet(
    sources: List<StreamSource>,
    activeSourceIndex: Int = -1,
    activeQualityLabel: String = "",
    title: String = CinarStrings.t("مصادر البث المباشر والتورنت", "Live Stream & Torrent Sources"),
    onSelectSource: (index: Int, source: StreamSource) -> Unit,
    onDismiss: () -> Unit,
    headerExtraContent: (@Composable () -> Unit)? = null
) {
    val isArabic = LocalIsArabic.current
    val builtInLabel = CinarStrings.t("مدمج", "Built-in")
    var tierFilter by remember { mutableStateOf("ALL") }
    var providerFilter by remember { mutableStateOf("ALL") }
    var sortMode by remember { mutableStateOf("BEST") }

    val healthSummary = remember(sources) { computeSourceHealthSummary(sources) }

    val tierCounts = remember(sources, healthSummary) {
        mapOf(
            "ALL" to healthSummary.totalCount,
            "DIRECT" to healthSummary.directCount,
            "P2P" to healthSummary.p2pCount,
            "DEBRID" to healthSummary.debridCount,
            "AR" to healthSummary.arabicTrackCount,
            "4K" to sources.count { it.quality.contains("4K", true) || it.quality.contains("2160", true) },
            "1080" to sources.count { it.quality.contains("1080", true) }
        )
    }

    val providerCounts = remember(sources, builtInLabel) {
        sources.groupingBy { it.addonName.ifBlank { builtInLabel } }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }
    }

    val bestSourceIndexed = remember(sources) {
        val idx = com.example.core.pickBestSourceIndex(sources, preferArabic = true)
        idx?.let { IndexedValue(it, sources[it]) }
    }

    val filteredSources = remember(sources, tierFilter, providerFilter, sortMode, builtInLabel) {
        filterAndRankSources(
            sources = sources,
            tierFilter = tierFilter,
            providerFilter = providerFilter,
            sortMode = sortMode,
            builtInLabel = builtInLabel
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF060806),
        modifier = Modifier.testTag("smart_sources_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            // Live Discovery Count Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(CinarOliveSoft)
                            .border(2.dp, CinarOliveSoft.copy(alpha = 0.28f), CircleShape)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = CinarPureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = CinarStrings.t(
                                "عرض ${filteredSources.size} من ${sources.size} مصادر • مرتّبة حسب الثبات",
                                "Showing ${filteredSources.size} of ${sources.size} sources • ranked by stability"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = CinarWarmStone,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (activeQualityLabel.isNotBlank()) {
                    CinarMetaPill(activeQualityLabel, accent = CinarChampagneGold)
                }
            }

            if (sources.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.testTag("sources_health_summary_strip")
                ) {
                    item(key = "health_stab") {
                        CinarMetaPill(
                            text = CinarStrings.t("ثبات ${healthSummary.avgStability}%", "Stability ${healthSummary.avgStability}%"),
                            accent = if (healthSummary.avgStability >= 75) CinarSuccess else CinarChampagneGold
                        )
                    }
                    if (healthSummary.fastestLatencyMs != null) {
                        item(key = "health_lat") {
                            CinarMetaPill(
                                text = CinarStrings.t("أسرع ${healthSummary.fastestLatencyMs}ms", "Fastest ${healthSummary.fastestLatencyMs}ms"),
                                accent = CinarOliveSoft
                            )
                        }
                    }
                    if (healthSummary.debridCount > 0) {
                        item(key = "health_debrid") {
                            CinarMetaPill(
                                text = "Debrid: ${healthSummary.debridCount}",
                                accent = CinarChampagneGold
                            )
                        }
                    }
                    if (healthSummary.arabicTrackCount > 0) {
                        item(key = "health_ar") {
                            CinarMetaPill(
                                text = CinarStrings.t("عربي: ${healthSummary.arabicTrackCount}", "Arabic: ${healthSummary.arabicTrackCount}"),
                                accent = CinarSuccess
                            )
                        }
                    }
                }
            }

            // Dual Count-Badged Filter Pill Rows
            if (sources.size > 1) {
                val tierChips = listOf(
                    "ALL" to CinarStrings.t("الكل", "All"),
                    "DIRECT" to CinarStrings.t("مباشر", "Direct"),
                    "DEBRID" to "Debrid",
                    "AR" to CinarStrings.t("عربي", "Arabic"),
                    "P2P" to "P2P",
                    "4K" to "4K",
                    "1080" to "1080p"
                ).filter { (k, _) -> k == "ALL" || (tierCounts[k] ?: 0) > 0 }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    items(tierChips, key = { "tier_${it.first}" }) { (key, label) ->
                        CountBadgedFilterChip(
                            label = label,
                            count = tierCounts[key] ?: 0,
                            active = tierFilter == key,
                            accent = if (key == "DEBRID") CinarChampagneGold else CinarOliveSoft,
                            onClick = { tierFilter = key }
                        )
                    }
                }

                if (providerCounts.size > 1) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        item(key = "prov_all") {
                            CountBadgedFilterChip(
                                label = CinarStrings.t("كل الإضافات", "All Addons"),
                                count = sources.size,
                                active = providerFilter == "ALL",
                                accent = CinarPureWhite,
                                onClick = { providerFilter = "ALL" }
                            )
                        }
                        items(providerCounts, key = { "prov_${it.first}" }) { (provName, count) ->
                            CountBadgedFilterChip(
                                label = provName,
                                count = count,
                                active = providerFilter == provName,
                                accent = CinarOliveSoft,
                                onClick = { providerFilter = if (providerFilter == provName) "ALL" else provName }
                            )
                        }
                    }
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
                modifier = Modifier.heightIn(max = 460.dp)
            ) {
                // Sort row
                if (sources.size > 2) {
                    item(key = "sort_row") {
                        val sorts = listOf(
                            "BEST" to CinarStrings.t("الأفضل", "Best"),
                            "SEEDERS" to CinarStrings.t("الاتصال", "Seeds"),
                            "FASTEST" to CinarStrings.t("الأسرع", "Fastest"),
                            "QUALITY" to CinarStrings.t("الجودة", "Quality")
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            item {
                                Text(
                                    text = CinarStrings.t("ترتيب:", "Sort:"),
                                    color = CinarWarmStone,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            items(sorts, key = { "s_${it.first}" }) { (key, label) ->
                                val active = sortMode == key
                                Surface(
                                    onClick = { sortMode = key },
                                    shape = RoundedCornerShape(50),
                                    color = if (active) CinarOliveDeep.copy(alpha = 0.72f) else Color.Transparent,
                                    border = BorderStroke(0.8.dp, if (active) CinarOliveSoft else CinarWarmStone.copy(alpha = 0.22f)),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 13.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            color = if (active) CinarPureWhite else CinarWarmStone,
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

                // Highlighted "اختيار سينار لك" Pick Card
                if (bestSourceIndexed != null && tierFilter == "ALL" && providerFilter == "ALL") {
                    item(key = "cinar_pick_card") {
                        val pickIdx = bestSourceIndexed.index
                        val pickSrc = bestSourceIndexed.value
                        val isPickSelected = pickIdx == activeSourceIndex
                        val interaction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                onSelectSource(pickIdx, pickSrc)
                                onDismiss()
                            },
                            interactionSource = interaction,
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFF0E130D),
                            border = BorderStroke(
                                1.1.dp,
                                Brush.horizontalGradient(
                                    listOf(
                                        CinarOliveSoft.copy(alpha = 0.78f),
                                        CinarChampagneGold.copy(alpha = 0.72f)
                                    )
                                )
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .cinarPressScale(interaction, 0.98f)
                                .testTag("sources_cinar_pick_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                CinarOliveSoft.copy(alpha = 0.14f),
                                                Color.Transparent,
                                                CinarChampagneGold.copy(alpha = 0.08f)
                                            )
                                        )
                                    )
                                    .padding(horizontal = 13.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        CinarGlowIcon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = CinarPureWhite,
                                            iconSize = 15.dp,
                                            glowColor = CinarOliveSoft
                                        )
                                        Text(
                                            text = CinarStrings.t("اختيار سينار لك", "CINAR Top Pick"),
                                            color = CinarPureWhite,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Black,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                    val pickTier = pickSrc.sourceTier()
                                    CinarMetaPill(
                                        text = if (isPickSelected) CinarStrings.t("نشط الآن", "Playing")
                                        else CinarStrings.t(pickTier.labelAr, pickTier.labelEn),
                                        accent = if (isPickSelected) CinarPureWhite else CinarOliveSoft,
                                        leadingEmoji = if (pickSrc.isDebridCached) "⚡" else if (pickSrc.isTorrent) "🌱" else null
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(13.dp))
                                            .background(if (isPickSelected) CinarPureWhite else Color(0xFF131912))
                                            .border(1.dp, CinarOliveSoft.copy(alpha = 0.65f), RoundedCornerShape(13.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isPickSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = Color(0xFF060806),
                                                modifier = Modifier.size(22.dp)
                                            )
                                        } else {
                                            CinarGlowIcon(
                                                imageVector = if (pickSrc.isDebridCached) Icons.Rounded.Bolt else if (pickSrc.isTorrent) Icons.Rounded.Hub else Icons.Rounded.PlayArrow,
                                                contentDescription = null,
                                                tint = CinarPureWhite,
                                                iconSize = 22.dp,
                                                glowColor = CinarOliveSoft
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = pickSrc.displayTitle(isArabic),
                                            color = CinarPureWhite,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 13.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val pickSpecs = buildList {
                                            add(streamQualityShortBadge(pickSrc.quality))
                                            if (pickSrc.sizeLabel.isNotBlank()) add(pickSrc.sizeLabel)
                                            if (pickSrc.hdrTag.isNotBlank()) add(pickSrc.hdrTag)
                                            if (pickSrc.codecTag.isNotBlank()) add(pickSrc.codecTag)
                                            if (pickSrc.isTorrent && pickSrc.seeders > 0) add("${pickSrc.seeders} seeds")
                                        }.joinToString(" · ")
                                        Text(
                                            text = pickSpecs,
                                            color = CinarWarmStone,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Optional extra controls (used inside Player)
                if (headerExtraContent != null) {
                    item(key = "extra_controls") {
                        headerExtraContent()
                    }
                }

                // Empty state or Flat Technical Source Spec Rows
                if (filteredSources.isEmpty()) {
                    item(key = "empty_filtered") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFF0E110E),
                            border = BorderStroke(0.8.dp, CinarWarmStone.copy(alpha = 0.22f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = CinarStrings.t("ما في مصدر مطابق لهذا الفلتر", "No matching source for this filter"),
                                    color = CinarPureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = CinarStrings.t("اضغط \"الكل\" أو جرّب إضافة أخرى.", "Tap All or pick a different addon."),
                                    color = CinarWarmStone,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                } else {
                    items(filteredSources, key = { "src_${it.index}" }) { indexed ->
                        val idx = indexed.index
                        val src = indexed.value
                        val selected = idx == activeSourceIndex
                        val tier = src.sourceTier()
                        FlatTechnicalSourceRow(
                            src = src,
                            isArabic = isArabic,
                            selected = selected,
                            tierLabel = CinarStrings.t(tier.labelAr, tier.labelEn),
                            tierAccent = tier.accent,
                            onClick = {
                                onSelectSource(idx, src)
                                onDismiss()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CountBadgedFilterChip(
    label: String,
    count: Int,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(50),
        color = if (active) CinarPureWhite else Color(0xFF101310),
        border = BorderStroke(0.85.dp, if (active) CinarPureWhite else accent.copy(alpha = 0.28f)),
        modifier = Modifier
            .height(48.dp)
            .cinarPressScale(interaction, 0.94f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                color = if (active) Color(0xFF060806) else CinarPureWhite,
                fontSize = 11.5.sp,
                fontWeight = if (active) FontWeight.Black else FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = if (active) Color(0x22060806) else accent.copy(alpha = 0.16f)
            ) {
                Text(
                    text = "$count",
                    color = if (active) Color(0xFF060806) else accent,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                )
            }
        }
    }
}

@Composable
private fun FlatTechnicalSourceRow(
    src: StreamSource,
    isArabic: Boolean,
    selected: Boolean,
    tierLabel: String,
    tierAccent: Color,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val tierIcon = when {
        src.isDebridCached -> Icons.Rounded.Bolt
        src.isTorrent -> Icons.Rounded.Hub
        else -> Icons.Rounded.PlayArrow
    }
    val signalBars = when {
        src.isDebridCached -> 3
        src.isTorrent && src.seeders >= 80 -> 3
        src.isTorrent && src.seeders >= 20 -> 2
        !src.isTorrent && src.stabilityScore >= 80 -> 3
        !src.isTorrent && src.stabilityScore >= 55 -> 2
        else -> 1
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        Surface(
            onClick = onClick,
            interactionSource = interaction,
            shape = RoundedCornerShape(18.dp),
            color = if (selected) Color(0xFF131A12) else Color(0xFF0A0C0A),
            border = BorderStroke(
                width = if (selected) 1.1.dp else 0.75.dp,
                color = if (selected) CinarOliveSoft else CinarWarmStone.copy(alpha = 0.16f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .cinarPressScale(interaction, 0.985f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (selected) CinarPureWhite else Color(0xFF121612))
                        .border(
                            0.9.dp,
                            if (selected) CinarPureWhite else CinarOliveSoft.copy(alpha = 0.45f),
                            RoundedCornerShape(13.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CinarGlowIcon(
                            imageVector = if (selected) Icons.Rounded.Check else tierIcon,
                            contentDescription = null,
                            tint = if (selected) Color(0xFF060806) else CinarPureWhite,
                            iconSize = 15.dp,
                            glowColor = if (selected) Color.Transparent else CinarOliveSoft
                        )
                        Text(
                            text = streamQualityShortBadge(src.quality),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black,
                            color = if (selected) Color(0xFF060806) else CinarOliveSoft,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = src.displayTitle(isArabic),
                        color = CinarPureWhite,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val specLine = buildList {
                        if (src.addonName.isNotBlank()) add(src.addonName)
                        if (src.sizeLabel.isNotBlank()) add(src.sizeLabel)
                        if (src.hdrTag.isNotBlank()) add(src.hdrTag)
                        if (src.codecTag.isNotBlank()) add(src.codecTag)
                        if (src.audioTag.isNotBlank()) add(src.audioTag)
                        if (src.hasArabicTrack) add(CinarStrings.t("عربي", "AR"))
                    }.joinToString(" · ")
                    Text(
                        text = specLine.ifBlank { src.displaySubtitle(isArabic) },
                        color = CinarWarmStone,
                        fontSize = 10.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        for (bar in 1..3) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height((5 + bar * 3).dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        if (bar <= signalBars) CinarOliveSoft
                                        else Color.White.copy(alpha = 0.16f)
                                    )
                            )
                        }
                    }
                    val rightLabel = when {
                        selected -> CinarStrings.t("نشط", "Active")
                        src.isDebridCached -> src.debridProvider.ifBlank { "Debrid" }
                        src.isTorrent && src.seeders > 0 -> "${src.seeders} S"
                        src.isTorrent -> "P2P"
                        else -> "${src.stabilityScore}%"
                    }
                    val rightEmoji = when {
                        selected -> null
                        src.isDebridCached -> "⚡"
                        src.isTorrent -> "🌱"
                        else -> null
                    }
                    CinarMetaPill(
                        text = if (rightLabel.isNotBlank()) rightLabel else tierLabel,
                        accent = if (selected) CinarPureWhite else CinarOliveSoft,
                        leadingEmoji = rightEmoji
                    )
                }
            }
        }
        HorizontalDivider(
            color = CinarWarmStone.copy(alpha = 0.06f),
            thickness = 0.5.dp,
            modifier = Modifier.padding(horizontal = 6.dp)
        )
    }
}
