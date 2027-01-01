package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.CinarStrings
import com.example.core.StreamSource
import com.example.torrent.CachedTorrentItem
import com.example.torrent.TorrentEngine
import com.example.torrent.TorrentPieceScheduler
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarDanger
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.CinarWarmStone
import java.util.Locale

/**
 * Quiet-luxury Matte Obsidian bottom sheet for managing live P2P torrent transfers,
 * disk cache quota, and offline cached video files.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CinarTorrentManagerSheet(
    onDismiss: () -> Unit,
    onPlayCachedTorrent: ((StreamSource) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val metrics by TorrentEngine.metrics.collectAsStateWithLifecycle()
    var cachedItems by remember { mutableStateOf(TorrentEngine.listCachedTorrents()) }
    var cacheBytes by remember { mutableLongStateOf(TorrentEngine.currentCacheBytes()) }
    var maxCacheMb by remember { mutableIntStateOf(TorrentEngine.settingsConfig.maxCacheSizeMb) }
    var confirmClearAll by remember { mutableStateOf(false) }

    val quotaBytes = (maxCacheMb.coerceAtLeast(256).toLong() * 1024L * 1024L)
    val quotaRatio = (cacheBytes.toFloat() / quotaBytes.toFloat()).coerceIn(0f, 1f)
    val usedMbLabel = String.format(Locale.US, "%.1f MB", cacheBytes / (1024.0 * 1024.0))
    val maxGbLabel = String.format(Locale.US, "%.0f GB", maxCacheMb / 1024.0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF070907),
        modifier = Modifier.testTag("torrent_manager_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(CinarOliveDeep.copy(alpha = 0.72f))
                            .border(1.dp, CinarOliveSoft.copy(alpha = 0.55f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Hub,
                            contentDescription = null,
                            tint = CinarChampagneGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = CinarStrings.t("مدير التحميلات والتورنت", "Torrent Downloads Manager"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = CinarPureWhite
                        )
                        Text(
                            text = if (TorrentEngine.settingsConfig.wifiOnlyP2p) {
                                CinarStrings.t("وضع Wi-Fi فقط مفعّل لحماية البيانات", "Wi-Fi-only P2P data saver active")
                            } else {
                                CinarStrings.t("التحكم بالبث النشط والكاش المحلي", "Manage active transfers & offline cache")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = CinarWarmStone,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (TorrentEngine.settingsConfig.wifiOnlyP2p) {
                    CinarMetaPill(
                        text = "Wi-Fi",
                        accent = CinarOliveSoft
                    )
                }
                Surface(
                    onClick = onDismiss,
                    shape = CircleShape,
                    color = Color(0xFF141814),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.size(48.dp).testTag("torrent_manager_close_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = CinarStrings.t("إغلاق", "Close"),
                            tint = CinarPureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Active P2P Transfer Card
            val hasActive = metrics.activeInfoHash != null
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (hasActive) Color(0xFF0D120C) else Color(0xFF0C0E0C),
                border = BorderStroke(
                    1.dp,
                    if (hasActive) CinarOliveSoft.copy(alpha = 0.52f) else CinarWarmStone.copy(alpha = 0.18f)
                ),
                modifier = Modifier.fillMaxWidth().testTag("torrent_manager_active_card")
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
                            text = if (hasActive) {
                                CinarStrings.t("التحويل النشط الآن", "Active Transfer")
                            } else {
                                CinarStrings.t("لا يوجد بث P2P نشط", "No Active P2P Transfer")
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (hasActive) CinarChampagneGold else CinarWarmStone
                        )
                        if (hasActive) {
                            CinarMetaPill(
                                text = CinarStrings.t(metrics.stateLabelAr, metrics.stateLabelEn),
                                accent = if (metrics.isPaused) CinarWarmStone else CinarSuccess
                            )
                        }
                    }

                    if (hasActive) {
                        Text(
                            text = metrics.fileName.ifBlank { metrics.activeInfoHash.orEmpty().take(16) },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = CinarPureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val dlSpeed = TorrentPieceScheduler.formatSpeed(metrics.downloadRateBytesPerSec)
                        val ulSpeed = TorrentPieceScheduler.formatSpeed(metrics.uploadRateBytesPerSec)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "↓ $dlSpeed  ·  ↑ $ulSpeed",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = CinarPureWhite
                            )
                            Text(
                                text = "${metrics.seeders} S / ${metrics.peers} P · ${metrics.progressPercent}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = CinarOliveSoft
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.12f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((metrics.progressPercent / 100f).coerceIn(0f, 1f))
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Brush.horizontalGradient(listOf(CinarOliveSoft, CinarChampagneGold)))
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = {
                                    if (metrics.isPaused) TorrentEngine.resumeCurrent()
                                    else TorrentEngine.pauseCurrent()
                                },
                                shape = RoundedCornerShape(50),
                                color = CinarOliveDeep,
                                border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.65f)),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("torrent_manager_pause_resume_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                ) {
                                    Icon(
                                        imageVector = if (metrics.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                        contentDescription = null,
                                        tint = CinarPureWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (metrics.isPaused) CinarStrings.t("استئناف", "Resume") else CinarStrings.t("إيقاف مؤقت", "Pause"),
                                        color = CinarPureWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    )
                                }
                            }
                            Surface(
                                onClick = {
                                    TorrentEngine.stopCurrentSessionAsync(deleteFiles = false)
                                    cachedItems = TorrentEngine.listCachedTorrents()
                                    cacheBytes = TorrentEngine.currentCacheBytes()
                                },
                                shape = RoundedCornerShape(50),
                                color = Color(0xFF1A1414),
                                border = BorderStroke(1.dp, CinarDanger.copy(alpha = 0.55f)),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("torrent_manager_stop_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Stop,
                                        contentDescription = null,
                                        tint = CinarDanger,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = CinarStrings.t("إيقاف البث", "Stop Stream"),
                                        color = CinarPureWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = CinarStrings.t(
                                "عند تشغيل أي مصدر تورنت P2P، ستظهر هنا السرعة الحية وعدد المتصلين والتحكم بالإيقاف والاستئناف.",
                                "When you stream a P2P source, live speed, seeders, and pause/resume controls will appear here."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = CinarWarmStone.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            // Storage Quota Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF0C0F0C),
                border = BorderStroke(0.9.dp, CinarWarmStone.copy(alpha = 0.18f)),
                modifier = Modifier.fillMaxWidth()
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Storage, contentDescription = null, tint = CinarOliveSoft, modifier = Modifier.size(18.dp))
                            Text(
                                text = CinarStrings.t("مساحة الكاش: $usedMbLabel / $maxGbLabel", "Cache: $usedMbLabel / $maxGbLabel"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = CinarPureWhite
                            )
                        }
                        if (cachedItems.isNotEmpty()) {
                            Surface(
                                onClick = {
                                    if (!confirmClearAll) {
                                        confirmClearAll = true
                                    } else {
                                        TorrentEngine.clearCache()
                                        cachedItems = TorrentEngine.listCachedTorrents()
                                        cacheBytes = TorrentEngine.currentCacheBytes()
                                        confirmClearAll = false
                                    }
                                },
                                shape = RoundedCornerShape(50),
                                color = if (confirmClearAll) CinarDanger.copy(alpha = 0.24f) else CinarOliveDeep.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, if (confirmClearAll) CinarDanger else CinarOliveSoft.copy(alpha = 0.45f)),
                                modifier = Modifier.height(48.dp).testTag("torrent_manager_clear_all_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                ) {
                                    Icon(Icons.Rounded.CleaningServices, contentDescription = null, tint = CinarPureWhite, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = if (confirmClearAll) CinarStrings.t("تأكيد المسح", "Confirm Clear") else CinarStrings.t("مسح الكل", "Clear All"),
                                        color = CinarPureWhite,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.12f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(quotaRatio)
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (quotaRatio > 0.85f) CinarDanger else CinarOliveSoft
                                )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(1024 to "1 GB", 2048 to "2 GB", 4096 to "4 GB", 8192 to "8 GB").forEach { (capMb, label) ->
                            val selected = maxCacheMb == capMb
                            Surface(
                                onClick = {
                                    maxCacheMb = capMb
                                    TorrentEngine.updateCacheCapMb(capMb)
                                    cachedItems = TorrentEngine.listCachedTorrents()
                                    cacheBytes = TorrentEngine.currentCacheBytes()
                                },
                                shape = RoundedCornerShape(50),
                                color = if (selected) CinarOliveDeep else Color(0xFF121612),
                                border = BorderStroke(1.dp, if (selected) CinarOliveSoft else Color.White.copy(alpha = 0.12f)),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        color = if (selected) CinarPureWhite else CinarWarmStone,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Offline Cached Torrents List
            Text(
                text = CinarStrings.t("الملفات المحفوظة محلياً (${cachedItems.size})", "Cached Offline Torrents (${cachedItems.size})"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Black,
                color = CinarPureWhite
            )

            if (cachedItems.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF0C0E0C),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.08f)),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DownloadDone,
                            contentDescription = null,
                            tint = CinarWarmStone.copy(alpha = 0.6f),
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = CinarStrings.t("لا توجد ملفات تورنت مخزّنة حالياً", "No cached torrents yet"),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = CinarPureWhite
                        )
                        Text(
                            text = CinarStrings.t(
                                "فعّل خيار حفظ الكاش لتشغيل ملفاتك مباشرة دون إعادة تحميل.",
                                "Keep offline cache enabled to replay files instantly."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = CinarWarmStone.copy(alpha = 0.78f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height((cachedItems.size * 78).coerceAtMost(260).dp),
                    contentPadding = PaddingValues(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(cachedItems, key = { it.infoHash }) { entry ->
                        CachedTorrentRow(
                            entry = entry,
                            onPlay = onPlayCachedTorrent?.let { play ->
                                {
                                    onDismiss()
                                    play(
                                        StreamSource(
                                            id = "cached_${entry.infoHash}",
                                            name = entry.displayName,
                                            url = "cinar-torrent-cached://${entry.infoHash}",
                                            addonName = "Offline Cache",
                                            quality = "Local",
                                            sizeBytes = entry.sizeBytes,
                                            isTorrent = true,
                                            infoHash = entry.infoHash
                                        )
                                    )
                                }
                            },
                            onDelete = {
                                TorrentEngine.deleteCachedTorrent(entry.infoHash)
                                cachedItems = TorrentEngine.listCachedTorrents()
                                cacheBytes = TorrentEngine.currentCacheBytes()
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun CachedTorrentRow(
    entry: CachedTorrentItem,
    onPlay: (() -> Unit)?,
    onDelete: () -> Unit
) {
    val itemMb = String.format(Locale.US, "%.1f MB", entry.sizeBytes / (1024.0 * 1024.0))
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0E120E),
        border = BorderStroke(0.85.dp, CinarOliveSoft.copy(alpha = 0.24f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = entry.displayName,
                    color = CinarPureWhite,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$itemMb · ${entry.fileCount} ${CinarStrings.t("ملف", "files")}",
                    color = CinarWarmStone.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.labelSmall
                )
            }
            if (onPlay != null) {
                Surface(
                    onClick = onPlay,
                    shape = CircleShape,
                    color = CinarOliveDeep,
                    border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.65f)),
                    modifier = Modifier.size(48.dp).testTag("manager_play_cached_${entry.infoHash}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = CinarStrings.t("تشغيل", "Play"),
                            tint = CinarPureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Surface(
                onClick = onDelete,
                shape = CircleShape,
                color = Color(0xFF1A1414),
                border = BorderStroke(0.9.dp, CinarDanger.copy(alpha = 0.45f)),
                modifier = Modifier.size(48.dp).testTag("manager_delete_cached_${entry.infoHash}")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = CinarStrings.t("حذف", "Delete"),
                        tint = CinarDanger,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}
