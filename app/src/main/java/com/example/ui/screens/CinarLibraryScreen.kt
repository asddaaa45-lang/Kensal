package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.CinarStrings
import com.example.core.LibraryStatus
import com.example.core.MediaItem
import com.example.core.MediaType
import com.example.core.computeLibraryQuickStats
import com.example.core.computeUpNextEntries
import com.example.core.formatTimeMs
import com.example.data.local.CustomListEntity
import com.example.data.local.LibraryItemEntity
import com.example.data.local.SceneBookmarkEntity
import com.example.data.local.WatchProgressEntity
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarArtworkImage
import com.example.ui.components.CinarGlowEmoji
import com.example.ui.components.CinarGlowIcon
import com.example.ui.components.CinarGoalApertureRing
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarSmartEmptyState
import com.example.ui.components.cinarIsolateHorizontalScroll
import com.example.ui.components.cinarOutgoingSectionBlur
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveMuted
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.CinarWarmStone
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary
import com.example.ui.theme.LocalCinarReducedMotion
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun CinarLibraryScreen(
    items: List<LibraryItemEntity>,
    customLists: List<CustomListEntity>,
    bookmarks: List<SceneBookmarkEntity>,
    watchGoalMonthly: Int,
    progressItems: List<WatchProgressEntity> = emptyList(),
    onItemOpen: (MediaItem) -> Unit,
    onItemLongClick: (MediaItem) -> Unit = {},
    onRemoveItem: (String) -> Unit,
    onUpdateItemMeta: (LibraryItemEntity, String?, Double?, String, String) -> Unit,
    onCreateList: (String, String) -> Unit,
    onDeleteList: (String) -> Unit,
    onDeleteBookmark: (String) -> Unit,
    onCleanDuplicates: () -> Unit,
    onExportBackupJson: () -> String,
    onImportBackupJson: (String) -> Unit = {},
    onOpenDiscover: () -> Unit
) {
    val context = LocalContext.current
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val reducedMotion = LocalCinarReducedMotion.current
    val listState = rememberLazyListState()

    var selectedStatus by remember { mutableStateOf<LibraryStatus?>(null) }
    var selectedListId by remember { mutableStateOf<String?>(null) }
    var librarySearch by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf("recent") }
    var libraryTab by remember { mutableStateOf("library") } // library | journal | recap
    var editingItem by remember { mutableStateOf<LibraryItemEntity?>(null) }
    var posterWallMode by remember { mutableStateOf(false) }
    var showCreateListDialog by remember { mutableStateOf(false) }
    var newListName by remember { mutableStateOf("") }
    var backupBannerMsg by remember { mutableStateOf<String?>(null) }

    val recapStats = remember(items) { computeLibraryRecapStats(items) }
    val upNextEntries = remember(progressItems) { computeUpNextEntries(progressItems, limit = 10) }
    val journalItems = remember(items) {
        items.filter { it.personalRating != null || it.journalNote.isNotBlank() }
            .sortedByDescending { it.updatedAt }
    }

    val importFailedMsg = CinarStrings.t("تعذر قراءة ملف النسخة الاحتياطية", "Could not read backup file")
    val importingMsg = CinarStrings.t("جاري استيراد عناصر النسخة الاحتياطية...", "Importing backup entries...")
    val exportSavedMsg = CinarStrings.t("تم حفظ النسخة الاحتياطية في جهازك ✓", "Backup JSON saved to device ✓")
    val tabLibraryLabel = CinarStrings.t("المكتبة (${items.size})", "Library (${items.size})")
    val tabJournalLabel = CinarStrings.t("المذكرات والتقييمات (${journalItems.size})", "Journal (${journalItems.size})")
    val tabRecapLabel = CinarStrings.t("ملخص السنة", "Yearly Recap")
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            }.onSuccess { text ->
                if (!text.isNullOrBlank()) {
                    onImportBackupJson(text)
                    backupBannerMsg = importingMsg
                } else {
                    backupBannerMsg = importFailedMsg
                }
            }.onFailure {
                backupBannerMsg = importFailedMsg
            }
        }
    }

    val exportFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            runCatching {
                val json = onExportBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                backupBannerMsg = exportSavedMsg
            }.onFailure {
                backupBannerMsg = importFailedMsg
            }
        }
    }

    val filtered = remember(items, selectedStatus, selectedListId, librarySearch, sortMode) {
        val base = items
            .filter { selectedStatus == null || it.listStatus == selectedStatus!!.name }
            .filter { selectedListId == null || it.customListId == selectedListId }
            .filter {
                librarySearch.isBlank() ||
                    it.title.contains(librarySearch, ignoreCase = true) ||
                    it.journalNote.contains(librarySearch, ignoreCase = true)
            }
        sortLibraryEntities(base, sortMode)
    }

    val haptic = LocalHapticFeedback.current
    val watchedCount = items.count { it.listStatus == LibraryStatus.WATCHED.name }
    val estimatedHours = remember(items) {
        items.filter { it.listStatus == LibraryStatus.WATCHED.name }.sumOf {
            when (it.mediaType) {
                MediaType.SERIES.name -> 4.5
                MediaType.ANIME.name -> 2.4
                else -> 1.9
            }
        }.roundToInt()
    }
    val countriesCount = items.map { it.country }.filter { it.isNotBlank() }.distinct().size
    val moviesCount = remember(items) { items.count { it.mediaType == MediaType.MOVIE.name } }
    val seriesCount = remember(items) { items.count { it.mediaType == MediaType.SERIES.name } }
    val animeCount = remember(items) { items.count { it.mediaType == MediaType.ANIME.name } }
    val completionPct = remember(items.size, watchedCount) {
        if (items.isEmpty()) 0 else ((watchedCount * 100f) / items.size).toInt().coerceIn(0, 100)
    }
    val avgPersonalRating = remember(items) {
        val rated = items.mapNotNull { it.personalRating }
        if (rated.isEmpty()) null else rated.average()
    }
    val topFormatLabel = remember(moviesCount, seriesCount, animeCount) {
        when {
            moviesCount == 0 && seriesCount == 0 && animeCount == 0 -> null
            moviesCount >= seriesCount && moviesCount >= animeCount -> "MOVIE"
            seriesCount >= animeCount -> "SERIES"
            else -> "ANIME"
        }
    }
    val exportBackupTitle = CinarStrings.t("تصدير نسخة سينار الاحتياطية", "Export CINAR Backup JSON")
    val goalProgress = (watchedCount.toFloat() / watchGoalMonthly.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animatedGoalProgress by animateFloatAsState(
        targetValue = goalProgress,
        animationSpec = tween(durationMillis = if (reducedMotion) 120 else 700),
        label = "library_goal_progress"
    )

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().widthIn(max = 960.dp),
            contentPadding = PaddingValues(bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item(key = "lib_header") {
                Row(
                    modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CinarGlowEmoji(emoji = "📚", sizeSp = 22, glowSizeDp = 34.dp)
                        Text(
                            CinarStrings.t("مكتبتي الذكية", "My CINAR Library"),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Row {
                        IconButton(onClick = { posterWallMode = !posterWallMode }) {
                            CinarGlowIcon(
                                if (posterWallMode) Icons.Rounded.ViewList else Icons.Rounded.GridView,
                                contentDescription = CinarStrings.t("تبديل عرض الملصقات", "Toggle Poster Wall"),
                                tint = MaterialTheme.colorScheme.onBackground,
                                iconSize = 21.dp
                            )
                        }
                        IconButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "text/*")) },
                            modifier = Modifier.testTag("library_import_backup_button")
                        ) {
                            Icon(Icons.Rounded.FileUpload, contentDescription = CinarStrings.t("استيراد نسخة احتياطية", "Import Backup JSON"), tint = CinarOliveSoft)
                        }
                        IconButton(
                            onClick = { exportFileLauncher.launch("cinar_library_backup.json") },
                            modifier = Modifier.testTag("library_save_backup_file_button")
                        ) {
                            Icon(Icons.Rounded.FileDownload, contentDescription = CinarStrings.t("حفظ نسخة احتياطية بالجهاز", "Save Backup JSON"), tint = CinarChampagneGold)
                        }
                        IconButton(onClick = {
                            val json = onExportBackupJson()
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, json)
                            }
                            context.startActivity(Intent.createChooser(send, exportBackupTitle))
                        }) {
                            Icon(Icons.Rounded.IosShare, contentDescription = CinarStrings.t("مشاركة النسخة الاحتياطية", "Share Backup JSON"))
                        }
                    }
                }
            }

            // Library Mode Switcher (Library / Journal / Yearly Recap) + Backup Status Notice
            item(key = "lib_mode_tabs") {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.cinarIsolateHorizontalScroll()
                    ) {
                        val tabs = listOf(
                            Triple("library", tabLibraryLabel, Icons.Rounded.GridView),
                            Triple("journal", tabJournalLabel, Icons.Rounded.MenuBook),
                            Triple("recap", tabRecapLabel, Icons.Rounded.AutoGraph)
                        )
                        items(tabs, key = { it.first }) { (key, label, icon) ->
                            val active = libraryTab == key
                            val inter = remember { MutableInteractionSource() }
                            Surface(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    libraryTab = key
                                },
                                interactionSource = inter,
                                shape = RoundedCornerShape(50),
                                color = if (active) CinarPureWhite else Color(0xFF121612),
                                border = BorderStroke(
                                    1.dp,
                                    if (active) CinarOliveSoft else CinarPureWhite.copy(alpha = 0.16f)
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .cinarPressScale(inter, 0.94f)
                                    .testTag("library_mode_$key")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (active) Color(0xFF070907) else CinarChampagneGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = label,
                                        color = if (active) Color(0xFF070907) else CinarPureWhite,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                    backupBannerMsg?.let { msg ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CinarOliveDeep.copy(alpha = 0.65f),
                            border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, null, tint = CinarChampagneGold, modifier = Modifier.size(16.dp))
                                Text(msg, style = MaterialTheme.typography.labelMedium, color = CinarPureWhite, modifier = Modifier.weight(1f))
                                TextButton(onClick = { backupBannerMsg = null }) {
                                    Text(CinarStrings.t("حسناً", "OK"), color = CinarChampagneGold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }

            if (libraryTab == "library" && items.isNotEmpty()) {
                item(key = "lib_quick_stats_strip") {
                    val quickStats = remember(items, progressItems) {
                        computeLibraryQuickStats(items, progressItems)
                    }
                    CinarLuxuryGlassCard(
                        shape = RoundedCornerShape(20.dp),
                        containerColor = Color(0xFF0E120E),
                        accentPrimary = CinarOliveSoft,
                        accentSecondary = CinarChampagneGold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("library_quick_stats_strip")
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
                                Text(
                                    text = CinarStrings.t("ملخص مكتبتك", "Library Snapshot"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Black,
                                    color = CinarPureWhite
                                )
                                quickStats.topGenre?.let { genre ->
                                    CinarMetaPill(
                                        text = CinarStrings.t("المفضل: $genre", "Top: $genre"),
                                        accent = CinarChampagneGold
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val metrics = listOf(
                                    quickStats.totalSaved.toString() to CinarStrings.t("محفوظ", "Saved"),
                                    quickStats.favoritesCount.toString() to CinarStrings.t("مفضلة", "Favs"),
                                    quickStats.completedCount.toString() to CinarStrings.t("مكتمل", "Done"),
                                    (quickStats.avgPersonalRating?.let { String.format(java.util.Locale.US, "%.1f", it) } ?: "—") to CinarStrings.t("متوسطك", "Avg"),
                                    "${String.format(java.util.Locale.US, "%.1f", quickStats.watchedHours)}h" to CinarStrings.t("مشاهدة", "Hours")
                                )
                                metrics.forEach { (value, label) ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = value,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Black,
                                            color = CinarChampagneGold
                                        )
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CinarWarmStone
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (libraryTab == "library" && upNextEntries.isNotEmpty()) {
                item(key = "lib_up_next_tracker") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("library_up_next_section"),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = CinarStrings.t("تتبّع الحلقات القادمة", "Up-Next Episode Tracker"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = CinarPureWhite
                            )
                            CinarMetaPill(
                                text = "${upNextEntries.size}",
                                accent = CinarOliveSoft
                            )
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.cinarIsolateHorizontalScroll()
                        ) {
                            items(upNextEntries, key = { "upnext_${it.mediaId}" }) { ep ->
                                val interaction = remember { MutableInteractionSource() }
                                val matchedMedia = remember(ep.mediaId, items) {
                                    items.firstOrNull { it.mediaId == ep.mediaId }
                                }
                                val epMediaItem = remember(ep, matchedMedia) {
                                    MediaItem(
                                        id = ep.mediaId,
                                        title = ep.title,
                                        type = MediaType.entries.firstOrNull { it.name == ep.mediaType } ?: MediaType.SERIES,
                                        posterUrl = ep.posterUrl,
                                        rating = matchedMedia?.rating ?: 0.0,
                                        year = matchedMedia?.year ?: 2024
                                    )
                                }
                                Surface(
                                    onClick = { onItemOpen(epMediaItem) },
                                    interactionSource = interaction,
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color(0xFF0C0F0C),
                                    border = BorderStroke(
                                        0.9.dp,
                                        if (ep.isEpisodeFinished) CinarSuccess.copy(alpha = 0.45f)
                                        else CinarOliveSoft.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier
                                        .width(236.dp)
                                        .cinarPressScale(interaction, 0.96f)
                                        .testTag("library_up_next_card_${ep.mediaId}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CinarArtworkImage(
                                            item = epMediaItem,
                                            preferBackdrop = false,
                                            contentDescription = ep.title,
                                            modifier = Modifier
                                                .size(width = 50.dp, height = 72.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = ep.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = CinarPureWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (ep.isEpisodeFinished) {
                                                    CinarStrings.t(
                                                        "الحلقة التالية: م${ep.season} ح${ep.nextEpisodeSuggestion}",
                                                        "Next up: S${ep.season} E${ep.nextEpisodeSuggestion}"
                                                    )
                                                } else {
                                                    CinarStrings.t(
                                                        "متابعة: م${ep.season} ح${ep.episode} • ${ep.progressPercent}%",
                                                        "Resume: S${ep.season} E${ep.episode} • ${ep.progressPercent}%"
                                                    )
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (ep.isEpisodeFinished) CinarSuccess else CinarChampagneGold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            LinearProgressIndicator(
                                                progress = { (ep.progressPercent / 100f).coerceIn(0f, 1f) },
                                                color = if (ep.isEpisodeFinished) CinarSuccess else CinarOliveSoft,
                                                trackColor = CinarPureWhite.copy(alpha = 0.12f),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(4.dp)
                                                    .clip(RoundedCornerShape(50))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Cinema DNA / Stats / Watch Goal / Passport Summary Card
            item(key = "lib_stats_card") {
                CinarLuxuryGlassCard(
                    shape = RoundedCornerShape(26.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .cinarOutgoingSectionBlur(listState, "lib_stats_card", reducedMotion)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .cinarShimmerSweep(alpha = 0.05f, durationMillis = 4800)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val onCard = MaterialTheme.colorScheme.onSurface
                        val onCardMuted = CinarWarmStone
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            StatBlock(CinarStrings.t("المحفوظات", "Saved"), "${items.size}", onCard)
                            StatBlock(CinarStrings.t("المشاهَد", "Watched"), "$watchedCount", accentPrimary)
                            StatBlock(CinarStrings.t("الساعات", "Hours"), "~$estimatedHours", CinarPureWhite)
                            StatBlock(CinarStrings.t("الدول", "Countries"), "$countriesCount", onCard)
                            StatBlock(CinarStrings.t("اللحظات", "Moments"), "${bookmarks.size}", accentSecondary)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CinarGoalApertureRing(
                                progress = goalProgress,
                                watchedCount = watchedCount,
                                goalCount = watchGoalMonthly,
                                sizeDp = 76.dp
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(CinarStrings.t("هدف المشاهدة الشهري", "Monthly Watch Goal"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = onCard)
                                    Text("$watchedCount / $watchGoalMonthly", style = MaterialTheme.typography.labelMedium, color = onCard, fontWeight = FontWeight.Bold)
                                }
                                LinearProgressIndicator(
                                    progress = { animatedGoalProgress },
                                    color = accentPrimary,
                                    trackColor = onCard.copy(alpha = 0.12f),
                                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50))
                                )
                                Text(
                                    text = if (watchedCount >= watchGoalMonthly) CinarStrings.t("حققت هدف هذا الشهر!", "Monthly goal achieved!")
                                    else CinarStrings.t("متبقي ${(watchGoalMonthly - watchedCount).coerceAtLeast(0)} أعمال لهدفك", "${(watchGoalMonthly - watchedCount).coerceAtLeast(0)} titles to goal"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = onCardMuted
                                )
                            }
                        }
                        // Media Breakdown Strip (Movies • Series • Anime)
                        if (items.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val chipBg = MaterialTheme.colorScheme.surfaceContainer
                                val chipBorder = accentPrimary.copy(alpha = 0.34f)
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = chipBg,
                                    border = BorderStroke(0.8.dp, chipBorder)
                                ) {
                                    Text(
                                        text = CinarStrings.t("أفلام $moviesCount", "Movies $moviesCount"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = onCard,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = chipBg,
                                    border = BorderStroke(0.8.dp, chipBorder)
                                ) {
                                    Text(
                                        text = CinarStrings.t("مسلسلات $seriesCount", "Series $seriesCount"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = onCard,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = chipBg,
                                    border = BorderStroke(0.8.dp, chipBorder)
                                ) {
                                    Text(
                                        text = CinarStrings.t("أنمي $animeCount", "Anime $animeCount"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = onCard,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = accentPrimary.copy(alpha = 0.16f),
                                    border = BorderStroke(0.8.dp, accentPrimary.copy(alpha = 0.40f))
                                ) {
                                    Text(
                                        text = CinarStrings.t("إكمال $completionPct%", "Completion $completionPct%"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = onCard,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                avgPersonalRating?.let { avg ->
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = accentSecondary.copy(alpha = 0.18f),
                                        border = BorderStroke(0.8.dp, accentSecondary.copy(alpha = 0.44f))
                                    ) {
                                        Text(
                                            text = CinarStrings.t(
                                                "متوسط تقييمك ★ ${String.format("%.1f", avg)}",
                                                "Avg Rating ★ ${String.format("%.1f", avg)}"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = onCard,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                                topFormatLabel?.let { fmt ->
                                    val fmtText = when (fmt) {
                                        "MOVIE" -> CinarStrings.t("ميلك: الأفلام", "Top: Movies")
                                        "SERIES" -> CinarStrings.t("ميلك: المسلسلات", "Top: Series")
                                        else -> CinarStrings.t("ميلك: الأنمي", "Top: Anime")
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = chipBg,
                                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    ) {
                                        Text(
                                            text = fmtText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = onCardMuted,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                        // Badges / Trophies row
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            itemVerticalAlignment = Alignment.CenterVertically
                        ) {
                            CinarGlowIcon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = accentPrimary, iconSize = 18.dp)
                            if (items.size >= 5) CinarMetaPill(CinarStrings.t("جامع الروائع ★", "Collector ★"), accent = accentSecondary)
                            if (watchedCount >= 1) CinarMetaPill(CinarStrings.t("عاشق السينما", "Cinephile"), accent = onCard)
                            if (countriesCount >= 2) CinarMetaPill(CinarStrings.t("مسافر العوالم", "World Explorer"), accent = accentPrimary)
                            if (animeCount >= 2) CinarMetaPill(CinarStrings.t("أوتاكو الأنمي", "Anime Otaku"), accent = accentPrimary)
                            if (items.isEmpty()) Text(CinarStrings.t("أضف أعمالاً لفتح الشارات!", "Save titles to unlock trophies!"), style = MaterialTheme.typography.labelSmall, color = onCardMuted)
                        }
                    }
                }
            }

            if (libraryTab == "recap") {
                item(key = "lib_yearly_recap") {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        CinarLibraryRecapCard(stats = recapStats)
                    }
                }
                item(key = "lib_milestones_strip") {
                    CinarWatchMilestonesStrip(items = items)
                }
                item(key = "lib_clean_row") {
                    val isArReport = com.example.core.LocalIsArabic.current
                    val shareReportTitle = CinarStrings.t("مشاركة تقرير المشاهدة", "Share Watch Report")
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val text = formatWatchReportText(recapStats, isArReport)
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                runCatching { context.startActivity(Intent.createChooser(send, shareReportTitle)) }
                            },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, CinarChampagneGold.copy(alpha = 0.55f)),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("library_share_watch_report_btn")
                        ) {
                            Icon(Icons.Rounded.Share, null, tint = CinarChampagneGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(CinarStrings.t("مشاركة ملخصي", "Share Report"), color = CinarPureWhite, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onCleanDuplicates,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.45f)),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.CleaningServices, null, tint = CinarOliveSoft, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(CinarStrings.t("تنظيف المكررات", "Clean Duplicates"), color = CinarPureWhite, maxLines = 1)
                        }
                    }
                }
            } else if (libraryTab == "journal") {
                if (journalItems.isEmpty()) {
                    item(key = "lib_journal_empty") {
                        CinarSmartEmptyState(
                            title = CinarStrings.t("لا توجد مذكرات أو تقييمات بعد", "No journal notes or ratings yet"),
                            subtitle = CinarStrings.t(
                                "أضف تقييمك الشخصي أو ملاحظة لأي فيلم أو مسلسل لتظهر هنا في يومياتك السينمائية.",
                                "Rate a movie or write a short note to build your personal cinema journal."
                            ),
                            actionLabel = CinarStrings.t("العودة للمكتبة", "Back to Library"),
                            onAction = { libraryTab = "library" }
                        )
                    }
                } else {
                    items(journalItems, key = { "jr_${it.mediaId}" }) { entity ->
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            CinarLibraryJournalCard(
                                entity = entity,
                                onOpen = onItemOpen,
                                onEdit = { editingItem = it }
                            )
                        }
                    }
                }
            } else {
            // Status Filter Pills with live counts
            item {
                val countsByStatus = remember(items) {
                    items.groupingBy { it.listStatus }.eachCount()
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.cinarIsolateHorizontalScroll()
                ) {
                    item {
                        val active = selectedStatus == null
                        val interaction = remember { MutableInteractionSource() }
                        val bg by animateColorAsState(if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceVariant, tween(200), label = "lib_all_bg")
                        Surface(
                            onClick = { selectedStatus = null },
                            interactionSource = interaction,
                            shape = RoundedCornerShape(50),
                            color = bg,
                            border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.height(48.dp).cinarPressScale(interaction, 0.94f)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                                Text(
                                    "${CinarStrings.t("الكل", "All")} (${items.size})",
                                    color = if (active) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                    items(LibraryStatus.entries, key = { it.name }) { status ->
                        val active = selectedStatus == status
                        val count = countsByStatus[status.name] ?: 0
                        val interaction = remember { MutableInteractionSource() }
                        val bg by animateColorAsState(if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceVariant, tween(200), label = "lib_st_bg")
                        Surface(
                            onClick = { selectedStatus = status },
                            interactionSource = interaction,
                            shape = RoundedCornerShape(50),
                            color = bg,
                            border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.height(48.dp).cinarPressScale(interaction, 0.94f)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                                Text(
                                    "${CinarStrings.t(status.labelAr, status.labelEn)} ($count)",
                                    color = if (active) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Custom Lists Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(CinarStrings.t("القوائم المخصصة", "Custom Lists"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        val activeListObj = customLists.firstOrNull { it.id == selectedListId }
                        if (activeListObj != null) {
                            val listItemsNow = items.filter { it.customListId == activeListObj.id }
                            val isArShare = com.example.core.LocalIsArabic.current
                            val shareTitle = CinarStrings.t("مشاركة القائمة", "Share List")
                            OutlinedButton(
                                onClick = {
                                    val shareBody = formatCustomListShareText(activeListObj.name, listItemsNow, isArShare)
                                    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(android.content.Intent.EXTRA_TEXT, shareBody)
                                    }
                                    runCatching {
                                        context.startActivity(android.content.Intent.createChooser(intent, shareTitle))
                                    }
                                },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.55f)),
                                modifier = Modifier.height(48.dp).testTag("library_share_list_btn")
                            ) {
                                Text(CinarStrings.t("مشاركة", "Share"), color = CinarChampagneGold, fontSize = 12.sp)
                            }
                        }
                        OutlinedButton(
                            onClick = { showCreateListDialog = true },
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            modifier = Modifier.height(48.dp).testTag("create_list_button")
                        ) {
                            CinarGlowIcon(Icons.Rounded.Add, contentDescription = null, iconSize = 16.dp, tint = MaterialTheme.colorScheme.onBackground)
                            Spacer(Modifier.width(4.dp))
                            Text(CinarStrings.t("قائمة جديدة", "New List"), color = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                }
                if (customLists.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            val interaction = remember { MutableInteractionSource() }
                            Surface(
                                onClick = { selectedListId = null },
                                interactionSource = interaction,
                                shape = RoundedCornerShape(16.dp),
                                color = if (selectedListId == null) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (selectedListId == null) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                modifier = Modifier.height(48.dp).cinarPressScale(interaction, 0.95f)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                    Text(
                                        CinarStrings.t("كل القوائم", "All Lists"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selectedListId == null) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }
                        items(customLists, key = { it.id }) { list ->
                            val count = items.count { it.customListId == list.id }
                            val active = selectedListId == list.id
                            val interaction = remember { MutableInteractionSource() }
                            Surface(
                                onClick = { selectedListId = if (active) null else list.id },
                                interactionSource = interaction,
                                shape = RoundedCornerShape(16.dp),
                                color = if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                modifier = Modifier.height(48.dp).cinarPressScale(interaction, 0.95f)
                            ) {
                                Row(modifier = Modifier.padding(start = 14.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("${list.name} ($count)", style = MaterialTheme.typography.labelLarge, color = if (active) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground)
                                    IconButton(onClick = {
                                        if (selectedListId == list.id) selectedListId = null
                                        onDeleteList(list.id)
                                    }) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = CinarStrings.t("حذف القائمة", "Delete list"),
                                            modifier = Modifier.size(18.dp),
                                            tint = if (active) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // In-Library Search & Sort Controls
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = librarySearch,
                        onValueChange = { librarySearch = it },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = accentPrimary) },
                        placeholder = { Text(CinarStrings.t("ابحث داخل مكتبتك أو ملاحظاتك...", "Search library & notes...")) },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth().testTag("library_search_input")
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val sorts = listOf(
                            Triple("recent", "الأحدث", "Recent"),
                            Triple("rating", "التقييم العام", "Rating"),
                            Triple("personal", "تقييمي", "My Rating"),
                            Triple("shortest", "الأقصر", "Shortest"),
                            Triple("year", "السنة ↓", "Newest"),
                            Triple("oldest", "الأقدم", "Oldest"),
                            Triple("title", "الاسم", "Title")
                        )
                        items(sorts, key = { it.first }) { (key, ar, en) ->
                            val active = sortMode == key
                            val interaction = remember { MutableInteractionSource() }
                            Surface(
                                onClick = { sortMode = key },
                                interactionSource = interaction,
                                shape = RoundedCornerShape(50),
                                color = if (active) accentPrimary.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (active) accentPrimary else Color.White.copy(alpha = 0.10f)),
                                modifier = Modifier.height(48.dp).cinarPressScale(interaction, 0.94f)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                    Text(CinarStrings.t(ar, en), fontSize = 11.sp, color = if (active) accentPrimary else MaterialTheme.colorScheme.onBackground, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }

            // Saved Library Items (Poster Wall Grid or List)
            if (filtered.isEmpty()) {
                item {
                    CinarSmartEmptyState(
                        title = CinarStrings.t("مكتبتك فارغة حالياً", "Your library is empty"),
                        subtitle = CinarStrings.t("أضف أفلامك ومسلسلاتك وأنمياتك المفضلة لحفظها ومزامنتها.", "Save movies, series, and anime to track progress and unlock Cinema DNA."),
                        actionLabel = CinarStrings.t("اكتشف أعمالاً الآن", "Explore Titles"),
                        onAction = onOpenDiscover
                    )
                }
            } else if (posterWallMode) {
                item {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                        val columns = when {
                            maxWidth >= 820.dp -> 5
                            maxWidth >= 580.dp -> 4
                            else -> 3
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            filtered.chunked(columns).forEach { rowItems ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    rowItems.forEach { entity ->
                                        val interaction = remember { MutableInteractionSource() }
                                        val mediaItem = entity.toMediaItem()
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(0.68f)
                                                .cinarPressScale(interaction, 0.95f)
                                                .clip(RoundedCornerShape(14.dp))
                                                .border(1.dp, accentPrimary.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                                                .combinedClickable(
                                                    interactionSource = interaction,
                                                    indication = null,
                                                    onClick = { onItemOpen(mediaItem) },
                                                    onLongClick = { onItemLongClick(mediaItem) }
                                                )
                                        ) {
                                        com.example.ui.components.CinarArtworkImage(
                                            item = entity.toMediaItem(),
                                            preferBackdrop = false,
                                            contentDescription = entity.title,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        if (entity.listStatus == LibraryStatus.WATCHED.name) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(5.dp)
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xDC080A08))
                                                    .border(0.8.dp, CinarOliveSoft.copy(alpha = 0.7f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = CinarStrings.t("تمت المشاهدة", "Watched"),
                                                    tint = CinarOliveSoft,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                        }
                                        if (entity.rating > 0.0) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = Color(0xDC070907),
                                                border = BorderStroke(0.6.dp, CinarChampagneGold.copy(alpha = 0.42f)),
                                                modifier = Modifier.align(Alignment.TopEnd).padding(5.dp)
                                            ) {
                                                Text(
                                                    text = "★ ${String.format("%.1f", entity.rating)}",
                                                    color = CinarChampagneGold,
                                                    fontSize = 8.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter)
                                                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))))
                                                .padding(6.dp)
                                        ) {
                                            Text(entity.title, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    }
                                    repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }
                    }
                }
            } else {
                items(filtered, key = { it.mediaId }) { entity ->
                    val mediaItem = entity.toMediaItem()
                    CinarLuxuryGlassCard(
                        onClick = { onItemOpen(mediaItem) },
                        onLongClick = { onItemLongClick(mediaItem) },
                        shape = RoundedCornerShape(20.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .animateItem(
                                fadeInSpec = tween(220),
                                fadeOutSpec = tween(160)
                            )
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            com.example.ui.components.CinarArtworkImage(
                                item = entity.toMediaItem(),
                                preferBackdrop = false,
                                contentDescription = entity.title,
                                modifier = Modifier
                                    .size(width = 58.dp, height = 84.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, accentPrimary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(entity.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${entity.year} • ${entity.country} • ★ ${entity.rating}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                val st = LibraryStatus.entries.firstOrNull { it.name == entity.listStatus }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    st?.let { CinarMetaPill(CinarStrings.t(it.labelAr, it.labelEn), accent = accentPrimary) }
                                    entity.personalRating?.let { pr ->
                                        CinarMetaPill("★ ${String.format("%.1f", pr)}", accent = CinarChampagneGold)
                                    }
                                }
                                if (entity.journalNote.isNotBlank()) {
                                    Text(entity.journalNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            val shareChooserTitle = CinarStrings.t("مشاركة بطاقة التقييم", "Share Review Card")
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val ratingLine = entity.personalRating?.let {
                                            "★ ${String.format("%.1f", it)} / 10\n"
                                        } ?: if (entity.rating > 0.0) "★ ${entity.rating}\n" else ""
                                        val noteLine = if (entity.journalNote.isNotBlank()) {
                                            "\"${entity.journalNote.trim()}\"\n"
                                        } else ""
                                        val shareText = buildString {
                                            append("${entity.title} (${entity.year})\n")
                                            append(ratingLine)
                                            append(noteLine)
                                            append("— تم التقييم عبر تطبيق سينار • CINAR")
                                        }
                                        val send = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(send, shareChooserTitle))
                                    },
                                    modifier = Modifier.testTag("library_share_card_${entity.mediaId}")
                                ) {
                                    Icon(
                                        Icons.Rounded.Share,
                                        contentDescription = CinarStrings.t("مشاركة بطاقة التقييم", "Share review card"),
                                        tint = CinarWarmStone,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(onClick = { editingItem = entity }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = CinarStrings.t("تعديل القائمة والتقييم والملاحظة", "Edit list, rating & note"), tint = accentPrimary)
                                }
                                IconButton(onClick = { onRemoveItem(entity.mediaId) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = CinarStrings.t("إزالة", "Remove"), tint = CinarWarmStone)
                                }
                            }
                        }
                    }
                }
            }
            }

            // Saved Scene Bookmarks / Moments
            if (bookmarks.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = accentPrimary)
                            Text(CinarStrings.t("اللحظات والمشاهد المحفوظة", "Saved Moments & Bookmarks"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        bookmarks.forEach { bm ->
                            CinarLuxuryGlassCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${bm.mediaTitle} • ${formatTimeMs(bm.timestampMs)}", fontWeight = FontWeight.SemiBold, color = accentPrimary)
                                        Text(bm.label, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    IconButton(onClick = { onDeleteBookmark(bm.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = CinarStrings.t("حذف اللحظة", "Delete bookmark"))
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

    if (showCreateListDialog) {
        AlertDialog(
            onDismissRequest = { showCreateListDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(CinarStrings.t("إنشاء قائمة مخصصة", "Create Custom List")) },
            text = {
                OutlinedTextField(
                    value = newListName,
                    onValueChange = { newListName = it },
                    label = { Text(CinarStrings.t("اسم القائمة", "List name")) },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (newListName.isNotBlank()) {
                        onCreateList(newListName, "")
                        newListName = ""
                        showCreateListDialog = false
                    }
                }) { Text(CinarStrings.t("إنشاء", "Create")) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateListDialog = false }) { Text(CinarStrings.t("إلغاء", "Cancel")) }
            }
        )
    }

    editingItem?.let { entity ->
        var pickedListId by remember(entity.mediaId) { mutableStateOf(entity.customListId) }
        var pickedStatus by remember(entity.mediaId) { mutableStateOf(entity.listStatus) }
        var myRating by remember(entity.mediaId) { mutableStateOf((entity.personalRating ?: entity.rating).toFloat().coerceIn(1f, 10f)) }
        var note by remember(entity.mediaId) { mutableStateOf(entity.journalNote) }

        AlertDialog(
            onDismissRequest = { editingItem = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(entity.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(CinarStrings.t("الحالة", "Status"), style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LibraryStatus.entries.forEach { st ->
                            val active = pickedStatus == st.name
                            val chipFg = if (active) {
                                if (accentPrimary.luminance() > 0.44f) Color(0xFF140C02) else Color.White
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                            Surface(
                                onClick = { pickedStatus = st.name },
                                shape = RoundedCornerShape(50),
                                color = if (active) accentPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                    Text(CinarStrings.t(st.labelAr, st.labelEn), fontSize = 11.sp, color = chipFg, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                                }
                            }
                        }
                    }
                    if (customLists.isNotEmpty()) {
                        Text(CinarStrings.t("القائمة المخصصة", "Custom List"), style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                onClick = { pickedListId = null },
                                shape = RoundedCornerShape(50),
                                color = if (pickedListId == null) accentPrimary.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                    Text(CinarStrings.t("بدون قائمة", "None"), fontSize = 11.sp)
                                }
                            }
                            customLists.forEach { list ->
                                val active = pickedListId == list.id
                                Surface(
                                    onClick = { pickedListId = list.id },
                                    shape = RoundedCornerShape(50),
                                    color = if (active) accentPrimary.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                        Text(list.name, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                    Text("★ ${String.format("%.1f", myRating)}", color = CinarChampagneGold, fontWeight = FontWeight.Bold)
                    Slider(value = myRating, onValueChange = { myRating = it }, valueRange = 1f..10f)
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text(CinarStrings.t("ملاحظة شخصية", "Personal Note")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateItemMeta(entity, pickedListId, myRating.toDouble(), note, pickedStatus)
                    editingItem = null
                }) { Text(CinarStrings.t("حفظ", "Save")) }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) { Text(CinarStrings.t("إلغاء", "Cancel")) }
            }
        )
    }
}

@Composable
private fun StatBlock(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.ExtraBold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = CinarWarmStone)
    }
}

private fun LibraryItemEntity.toMediaItem(): MediaItem = MediaItem(
    id = mediaId,
    title = title,
    originalTitle = originalTitle,
    type = MediaType.entries.firstOrNull { it.name == mediaType } ?: MediaType.SERIES,
    posterUrl = posterUrl,
    backdropUrl = backdropUrl,
    rating = rating,
    year = year,
    country = country,
    genres = genresCsv.split(",").filter { it.isNotBlank() },
    atmosphereTag = moodTag
)

internal fun formatWatchReportText(stats: LibraryRecapStats, isArabic: Boolean): String {
    val topGenresText = stats.topGenres.take(3).joinToString(" • ") { "${it.first} (${it.second})" }
        .ifBlank { if (isArabic) "متنوع" else "Mixed" }
    val avgRatingStr = stats.avgPersonalRating?.let { String.format(java.util.Locale.US, "%.1f/10", it) } ?: "—"
    return if (isArabic) {
        buildString {
            appendLine("🎬 تقرير مشاهداتي في سينار (CINAR)")
            appendLine("• الأعمال المحفوظة: ${stats.totalCount} (تمت مشاهدة ${stats.watchedCount})")
            appendLine("• ساعات المشاهدة المقدّرة: ~${stats.estimatedHours} ساعة")
            appendLine("• التوزيع: ${stats.moviesCount} فيلم · ${stats.seriesCount} مسلسل · ${stats.animeCount} أنمي")
            appendLine("• متوسط تقييمي: $avgRatingStr")
            appendLine("• أبرز التصنيفات: $topGenresText")
        }.trim()
    } else {
        buildString {
            appendLine("🎬 My CINAR Watch Report")
            appendLine("• Saved titles: ${stats.totalCount} (${stats.watchedCount} watched)")
            appendLine("• Estimated watch time: ~${stats.estimatedHours}h")
            appendLine("• Breakdown: ${stats.moviesCount} movies · ${stats.seriesCount} series · ${stats.animeCount} anime")
            appendLine("• Avg personal rating: $avgRatingStr")
            appendLine("• Top genres: $topGenresText")
        }.trim()
    }
}

