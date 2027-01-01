package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CinarStrings
import com.example.core.LibraryStatus
import com.example.core.MediaItem
import com.example.core.MediaType
import com.example.data.local.LibraryItemEntity
import com.example.ui.components.CinarArtworkImage
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.cinarPressScale
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone
import org.json.JSONObject
import kotlin.math.roundToInt

data class LibraryRecapStats(
    val totalCount: Int,
    val watchedCount: Int,
    val favoritesCount: Int,
    val watchlistCount: Int,
    val moviesCount: Int,
    val seriesCount: Int,
    val animeCount: Int,
    val estimatedHours: Int,
    val completionPercent: Int,
    val avgPersonalRating: Double?,
    val ratedCount: Int,
    val notesCount: Int,
    val topGenres: List<Pair<String, Int>>,
    val topCountries: List<Pair<String, Int>>,
    val topYears: List<Pair<Int, Int>>,
    val topFormat: String?
)

data class LibraryBackupItemInput(
    val mediaId: String,
    val title: String,
    val status: String,
    val rating: Double,
    val journalNote: String,
    val mediaType: String = MediaType.MOVIE.name,
    val year: Int = 0,
    val country: String = ""
)

data class LibraryBackupParseResult(
    val items: List<LibraryBackupItemInput>,
    val isValidCinarBackup: Boolean,
    val errorReason: String? = null
)

fun computeLibraryRecapStats(items: List<LibraryItemEntity>): LibraryRecapStats {
    val total = items.size
    val watchedItems = items.filter { it.listStatus == LibraryStatus.WATCHED.name }
    val watchedCount = watchedItems.size
    val favoritesCount = items.count { it.listStatus == LibraryStatus.FAVORITE.name }
    val watchlistCount = items.count { it.listStatus == LibraryStatus.WATCHLIST.name }
    val moviesCount = items.count { it.mediaType == MediaType.MOVIE.name }
    val seriesCount = items.count { it.mediaType == MediaType.SERIES.name }
    val animeCount = items.count { it.mediaType == MediaType.ANIME.name }

    val estimatedHours = watchedItems.sumOf {
        when (it.mediaType) {
            MediaType.SERIES.name -> 4.5
            MediaType.ANIME.name -> 2.4
            else -> 1.9
        }
    }.roundToInt()

    val completionPct = if (total == 0) 0 else ((watchedCount * 100f) / total).toInt().coerceIn(0, 100)
    val ratedValues = items.mapNotNull { it.personalRating }
    val avgPersonal = if (ratedValues.isEmpty()) null else ratedValues.average()
    val notesCount = items.count { it.journalNote.isNotBlank() }

    val topGenres = items
        .flatMap { it.genresCsv.split(",") }
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .take(5)
        .map { it.key to it.value }

    val topCountries = items
        .map { it.country.trim() }
        .filter { it.isNotBlank() }
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .take(4)
        .map { it.key to it.value }

    val topYears = items
        .filter { it.year in 1900..2100 }
        .groupingBy { it.year }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .take(4)
        .map { it.key to it.value }

    val topFormat = when {
        moviesCount == 0 && seriesCount == 0 && animeCount == 0 -> null
        moviesCount >= seriesCount && moviesCount >= animeCount -> MediaType.MOVIE.name
        seriesCount >= animeCount -> MediaType.SERIES.name
        else -> MediaType.ANIME.name
    }

    return LibraryRecapStats(
        totalCount = total,
        watchedCount = watchedCount,
        favoritesCount = favoritesCount,
        watchlistCount = watchlistCount,
        moviesCount = moviesCount,
        seriesCount = seriesCount,
        animeCount = animeCount,
        estimatedHours = estimatedHours,
        completionPercent = completionPct,
        avgPersonalRating = avgPersonal,
        ratedCount = ratedValues.size,
        notesCount = notesCount,
        topGenres = topGenres,
        topCountries = topCountries,
        topYears = topYears,
        topFormat = topFormat
    )
}

fun parseLibraryBackupJson(rawJson: String): LibraryBackupParseResult {
    val clean = rawJson.trim()
    if (clean.isEmpty()) {
        return LibraryBackupParseResult(emptyList(), isValidCinarBackup = false, errorReason = "Empty file")
    }
    return runCatching {
        val root = JSONObject(clean)
        val arr = root.optJSONArray("library")
            ?: return LibraryBackupParseResult(emptyList(), isValidCinarBackup = false, errorReason = "Missing library array")
        val parsed = mutableListOf<LibraryBackupItemInput>()
        val validStatuses = LibraryStatus.entries.map { it.name }.toSet()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("mediaId").trim()
            val title = obj.optString("title").trim()
            if (id.isEmpty() || title.isEmpty()) continue
            val rawStatus = obj.optString("status", LibraryStatus.WATCHLIST.name).trim()
            val safeStatus = if (rawStatus in validStatuses) rawStatus else LibraryStatus.WATCHLIST.name
            val rating = obj.optDouble("rating", 0.0).let { if (it.isNaN()) 0.0 else it.coerceIn(0.0, 10.0) }
            val journal = obj.optString("journal", "").trim().take(600)
            val mediaType = obj.optString("mediaType", MediaType.MOVIE.name).trim().ifEmpty { MediaType.MOVIE.name }
            val year = obj.optInt("year", 0).coerceIn(0, 2100)
            val country = obj.optString("country", "").trim().take(48)
            parsed += LibraryBackupItemInput(
                mediaId = id,
                title = title,
                status = safeStatus,
                rating = rating,
                journalNote = journal,
                mediaType = mediaType,
                year = year,
                country = country
            )
        }
        LibraryBackupParseResult(parsed, isValidCinarBackup = true)
    }.getOrElse { err ->
        LibraryBackupParseResult(emptyList(), isValidCinarBackup = false, errorReason = err.message ?: "Invalid JSON")
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CinarLibraryRecapCard(
    stats: LibraryRecapStats,
    modifier: Modifier = Modifier
) {
    val maxFormatCount = maxOf(stats.moviesCount, stats.seriesCount, stats.animeCount, 1)

    CinarLuxuryGlassCard(
        shape = RoundedCornerShape(26.dp),
        accentPrimary = CinarOliveSoft,
        accentSecondary = CinarChampagneGold,
        containerColor = Color(0xFF0A0D0A),
        modifier = modifier
            .fillMaxWidth()
            .testTag("library_yearly_recap_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(CinarOliveDeep.copy(alpha = 0.78f))
                            .border(1.dp, CinarOliveSoft.copy(alpha = 0.55f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoGraph,
                            contentDescription = null,
                            tint = CinarChampagneGold,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column {
                        Text(
                            text = CinarStrings.t("ملخص سينار السنوي", "CINAR Yearly Recap"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = CinarPureWhite
                        )
                        Text(
                            text = CinarStrings.t(
                                "إحصائيات حقيقية من مكتبتك المحفوظة",
                                "Real stats from your saved library"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = CinarWarmStone
                        )
                    }
                }
                CinarMetaPill(
                    text = "${stats.completionPercent}%",
                    accent = CinarChampagneGold
                )
            }

            // Key Metric Tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RecapMetricBox(
                    value = "~${stats.estimatedHours}h",
                    label = CinarStrings.t("ساعات مشاهدة", "Watch Hours"),
                    accent = CinarChampagneGold,
                    modifier = Modifier.weight(1f)
                )
                RecapMetricBox(
                    value = stats.avgPersonalRating?.let { String.format("%.1f", it) } ?: "—",
                    label = CinarStrings.t("متوسط تقييمك", "Avg Rating"),
                    accent = CinarOliveSoft,
                    modifier = Modifier.weight(1f)
                )
                RecapMetricBox(
                    value = "${stats.notesCount}",
                    label = CinarStrings.t("مذكراتك", "Journal Notes"),
                    accent = CinarPureWhite,
                    modifier = Modifier.weight(1f)
                )
            }

            // Format Proportion Bars (Movies / Series / Anime)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = CinarStrings.t("توزيع ذوقك حسب النوع", "Format Breakdown"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = CinarPureWhite
                )
                RecapBarRow(
                    label = CinarStrings.t("أفلام", "Movies"),
                    count = stats.moviesCount,
                    ratio = stats.moviesCount.toFloat() / maxFormatCount,
                    barColors = listOf(CinarOliveSoft, CinarChampagneGold)
                )
                RecapBarRow(
                    label = CinarStrings.t("مسلسلات", "Series"),
                    count = stats.seriesCount,
                    ratio = stats.seriesCount.toFloat() / maxFormatCount,
                    barColors = listOf(Color(0xFF8EA878), CinarWarmStone)
                )
                RecapBarRow(
                    label = CinarStrings.t("أنمي", "Anime"),
                    count = stats.animeCount,
                    ratio = stats.animeCount.toFloat() / maxFormatCount,
                    barColors = listOf(CinarChampagneGold, Color(0xFFA7B889))
                )
            }

            // Top Genres Bars
            if (stats.topGenres.isNotEmpty()) {
                val maxGenre = stats.topGenres.first().second.coerceAtLeast(1)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = CinarStrings.t("أبرز التصنيفات", "Top Genres"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = CinarPureWhite
                    )
                    stats.topGenres.forEach { (genre, count) ->
                        RecapBarRow(
                            label = genre,
                            count = count,
                            ratio = count.toFloat() / maxGenre,
                            barColors = listOf(CinarOliveDeep, CinarOliveSoft)
                        )
                    }
                }
            }

            // Countries & Years Chips
            if (stats.topCountries.isNotEmpty() || stats.topYears.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (stats.topCountries.isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Public, null, tint = CinarOliveSoft, modifier = Modifier.size(16.dp))
                            Text(
                                text = CinarStrings.t("أكثر الدول والأعوام حضوراً", "Top Countries & Years"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = CinarPureWhite
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            stats.topCountries.forEach { (country, count) ->
                                CinarMetaPill("$country ($count)", accent = CinarOliveSoft)
                            }
                            stats.topYears.forEach { (year, count) ->
                                CinarMetaPill("$year ($count)", accent = CinarChampagneGold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecapMetricBox(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF121612),
        border = BorderStroke(0.9.dp, accent.copy(alpha = 0.28f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = accent,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = CinarWarmStone,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecapBarRow(
    label: String,
    count: Int,
    ratio: Float,
    barColors: List<Color>
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = CinarPureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = CinarChampagneGold,
                maxLines = 1,
                softWrap = false
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.08f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio.coerceIn(if (count > 0) 0.06f else 0f, 1f))
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(barColors))
            )
        }
    }
}

@Composable
fun CinarLibraryJournalCard(
    entity: LibraryItemEntity,
    onOpen: (MediaItem) -> Unit,
    onEdit: (LibraryItemEntity) -> Unit
) {
    val item = remember(entity) {
        MediaItem(
            id = entity.mediaId,
            title = entity.title,
            originalTitle = entity.originalTitle,
            type = MediaType.entries.firstOrNull { it.name == entity.mediaType } ?: MediaType.SERIES,
            posterUrl = entity.posterUrl,
            backdropUrl = entity.backdropUrl,
            rating = entity.rating,
            year = entity.year,
            country = entity.country,
            genres = entity.genresCsv.split(",").filter { it.isNotBlank() },
            atmosphereTag = entity.moodTag
        )
    }
    val interaction = remember { MutableInteractionSource() }
    CinarLuxuryGlassCard(
        onClick = { onOpen(item) },
        shape = RoundedCornerShape(22.dp),
        containerColor = Color(0xFF0C0F0C),
        accentPrimary = CinarChampagneGold,
        accentSecondary = CinarOliveSoft,
        modifier = Modifier
            .fillMaxWidth()
            .cinarPressScale(interaction, 0.98f)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CinarArtworkImage(
                    item = item,
                    preferBackdrop = false,
                    contentDescription = entity.title,
                    modifier = Modifier
                        .size(width = 52.dp, height = 76.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(0.9.dp, CinarOliveSoft.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = entity.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = CinarPureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        entity.personalRating?.let { pr ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CinarChampagneGold.copy(alpha = 0.16f),
                                border = BorderStroke(0.8.dp, CinarChampagneGold.copy(alpha = 0.50f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(Icons.Rounded.Star, null, tint = CinarChampagneGold, modifier = Modifier.size(12.dp))
                                    Text(
                                        text = String.format("%.1f / 10", pr),
                                        color = CinarChampagneGold,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                        if (entity.year > 0) {
                            CinarMetaPill("${entity.year}", accent = CinarWarmStone)
                        }
                    }
                }
                IconButton(onClick = { onEdit(entity) }) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = CinarStrings.t("تعديل المذكرة", "Edit note"),
                        tint = CinarOliveSoft
                    )
                }
            }

            if (entity.journalNote.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF121612),
                    border = BorderStroke(0.7.dp, CinarOliveSoft.copy(alpha = 0.24f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FormatQuote,
                            contentDescription = null,
                            tint = CinarChampagneGold.copy(alpha = 0.8f),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = entity.journalNote,
                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                            color = CinarPureWhite.copy(alpha = 0.92f)
                        )
                    }
                }
            }
        }
    }
}
