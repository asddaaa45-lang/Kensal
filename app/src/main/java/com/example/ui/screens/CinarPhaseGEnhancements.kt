package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CinarStrings
import com.example.core.LibraryStatus
import com.example.core.MediaType
import com.example.data.local.LibraryItemEntity
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarDanger
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.CinarWarmStone

// ---- Pure testable helpers ----

const val SKIP_INTRO_JUMP_MS = 85_000L
private const val DAY_MS = 86_400_000L

fun shouldShowSkipIntroPill(mediaType: MediaType, posMs: Long, durationMs: Long): Boolean {
    if (mediaType != MediaType.SERIES && mediaType != MediaType.ANIME) return false
    if (durationMs in 1..180_000L) return false
    return posMs in 5_000L..115_000L
}

fun shouldShowSmartResumePrompt(
    resumePosMs: Long,
    dismissed: Boolean,
    currentPosMs: Long
): Boolean {
    if (dismissed) return false
    if (resumePosMs < 120_000L) return false
    return kotlin.math.abs(currentPosMs - resumePosMs) < 30_000L
}

fun detectStreamLinkKind(rawUrl: String): String {
    val clean = rawUrl.trim().lowercase()
    if (clean.isEmpty()) return "EMPTY"
    return when {
        clean.startsWith("magnet:?xt=urn:btih:") -> "MAGNET"
        clean.contains(".m3u8") -> "HLS"
        clean.contains(".mp4") -> "MP4"
        clean.contains(".mkv") -> "MKV"
        clean.endsWith(".torrent") -> "TORRENT"
        else -> "INVALID"
    }
}

fun computeWeeklyWatchStreak(watchedUpdatedAts: List<Long>, nowMs: Long): Int {
    if (watchedUpdatedAts.isEmpty()) return 0
    val days = watchedUpdatedAts.filter { it > 0L }.map { it / DAY_MS }.toSet()
    val today = nowMs / DAY_MS
    var anchor = when {
        today in days -> today
        (today - 1) in days -> today - 1
        else -> return 0
    }
    var streak = 0
    while (anchor in days) {
        streak++
        anchor--
    }
    return streak
}

data class CinarMilestoneBadge(
    val id: String,
    val labelAr: String,
    val labelEn: String,
    val unlocked: Boolean
)

fun computeLibraryMilestones(
    watchedCount: Int,
    notesCount: Int,
    favoritesCount: Int
): List<CinarMilestoneBadge> = listOf(
    CinarMilestoneBadge("first", "أول مشاهدة", "First Watch", watchedCount >= 1),
    CinarMilestoneBadge("cinephile", "١٠ أعمال", "10 Watched", watchedCount >= 10),
    CinarMilestoneBadge("critic", "كاتب ملاحظات", "Film Critic", notesCount >= 3),
    CinarMilestoneBadge("curator", "جامع مفضلات", "Curator", favoritesCount >= 5),
    CinarMilestoneBadge("legend", "٢٥ عملاً", "25 Watched", watchedCount >= 25)
)

fun formatCustomListShareText(
    listName: String,
    items: List<LibraryItemEntity>,
    isArabic: Boolean
): String = buildString {
    append(if (isArabic) "🎬 قائمتي في سينار: $listName\n" else "🎬 My CINAR List: $listName\n")
    items.take(30).forEachIndexed { idx, entity ->
        append("${idx + 1}. ${entity.title}")
        if (entity.year > 0) append(" (${entity.year})")
        if (entity.rating > 0.0) append(" ★${entity.rating}")
        append("\n")
    }
    if (items.size > 30) {
        append(if (isArabic) "... و${items.size - 30} أعمال أخرى" else "... and ${items.size - 30} more")
    }
}

// ---- Reusable Phase G Composables ----

@Composable
fun CinarStreamLinkTypeBadge(rawUrl: String) {
    val kind = detectStreamLinkKind(rawUrl)
    if (kind == "EMPTY") return
    val (label, tint, icon) = when (kind) {
        "MAGNET" -> Triple(CinarStrings.t("رابط Magnet تورنت صالح", "Valid Magnet Torrent"), CinarSuccess, Icons.Rounded.CheckCircle)
        "TORRENT" -> Triple(CinarStrings.t("ملف .torrent", "Torrent File"), CinarSuccess, Icons.Rounded.Link)
        "HLS" -> Triple(CinarStrings.t("بث مباشر HLS (m3u8)", "Direct HLS Stream (m3u8)"), CinarChampagneGold, Icons.Rounded.CheckCircle)
        "MP4" -> Triple(CinarStrings.t("ملف فيديو MP4 مباشر", "Direct MP4 Video"), CinarChampagneGold, Icons.Rounded.CheckCircle)
        "MKV" -> Triple(CinarStrings.t("ملف فيديو MKV مباشر", "Direct MKV Video"), CinarChampagneGold, Icons.Rounded.CheckCircle)
        else -> Triple(CinarStrings.t("صيغة رابط غير معروفة", "Unrecognized link format"), CinarDanger, Icons.Rounded.ErrorOutline)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.testTag("stream_link_kind_badge")
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun CinarWatchMilestonesStrip(
    items: List<LibraryItemEntity>,
    modifier: Modifier = Modifier
) {
    val watchedTimes = remember(items) {
        items.filter { it.listStatus == LibraryStatus.WATCHED.name }.map { it.updatedAt }
    }
    val streak = remember(watchedTimes) {
        computeWeeklyWatchStreak(watchedTimes, System.currentTimeMillis())
    }
    val watchedCount = watchedTimes.size
    val notesCount = remember(items) { items.count { it.journalNote.isNotBlank() } }
    val favCount = remember(items) { items.count { it.listStatus == LibraryStatus.FAVORITE.name } }
    val badges = remember(watchedCount, notesCount, favCount) {
        computeLibraryMilestones(watchedCount, notesCount, favCount)
    }

    CinarLuxuryGlassCard(
        shape = RoundedCornerShape(22.dp),
        containerColor = Color(0xFF0E120E),
        accentPrimary = CinarChampagneGold,
        accentSecondary = CinarOliveSoft,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("library_milestones_card")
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
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = CinarChampagneGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = CinarStrings.t("شارات الإنجاز", "Milestones & Streak"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        color = CinarPureWhite
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (streak > 0) CinarOliveDeep.copy(alpha = 0.85f) else Color(0xFF1A1D1A),
                    border = BorderStroke(0.8.dp, if (streak > 0) CinarChampagneGold.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.14f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = if (streak > 0) CinarChampagneGold else CinarWarmStone,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = CinarStrings.t("$streak يوم", "${streak}d streak"),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CinarPureWhite,
                            softWrap = false
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                badges.forEach { badge ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (badge.unlocked) CinarOliveDeep.copy(alpha = 0.72f) else Color(0xFF141714),
                        border = BorderStroke(
                            0.8.dp,
                            if (badge.unlocked) CinarChampagneGold.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.12f)
                        ),
                        modifier = Modifier.testTag("milestone_badge_${badge.id}")
                    ) {
                        Text(
                            text = if (badge.unlocked) "✓ ${CinarStrings.t(badge.labelAr, badge.labelEn)}"
                            else CinarStrings.t(badge.labelAr, badge.labelEn),
                            fontSize = 11.sp,
                            fontWeight = if (badge.unlocked) FontWeight.Bold else FontWeight.Medium,
                            color = if (badge.unlocked) CinarPureWhite else CinarWarmStone.copy(alpha = 0.65f),
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
}
