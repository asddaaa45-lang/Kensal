package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.CinarStrings
import com.example.core.Episode
import com.example.core.ExternalPlayerChoice
import com.example.core.LibraryStatus
import com.example.core.MediaItem
import com.example.core.MediaType
import com.example.core.StreamSource
import com.example.core.UiState
import com.example.core.formatTimeMs
import com.example.data.local.CustomListEntity
import com.example.data.local.EpisodeProgressEntity
import com.example.data.local.LibraryItemEntity
import com.example.data.local.WatchProgressEntity
import com.example.data.repository.AiDetailInsights
import com.example.data.repository.CommunityReviewModel
import com.example.ui.DetailUiState
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarArtworkImage
import androidx.compose.animation.animateContentSize
import androidx.compose.material.icons.rounded.Person
import com.example.core.PersonCredit
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarMultiRatingBar
import com.example.ui.components.CinarPersonCard
import com.example.ui.components.CinarPosterCard
import com.example.ui.components.CinarRatingPill
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.SectionHeader
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.graphics.luminance
import com.example.ui.components.CinarGlowEmoji
import com.example.ui.components.CinarGlowIcon
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarRoyalGlowText
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarDanger
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveMuted
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.CinarWarmStone
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary
import com.example.ui.theme.LocalCinarDisplaySettings
import com.example.ui.theme.LocalCinarPosterStyle
import com.example.ui.theme.LocalCinarReducedMotion

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CinarDetailScreen(
    state: DetailUiState,
    libraryEntry: LibraryItemEntity?,
    customLists: List<CustomListEntity>,
    progress: WatchProgressEntity?,
    episodeProgress: List<EpisodeProgressEntity>,
    reviews: List<CommunityReviewModel>,
    aiInsightsState: UiState<AiDetailInsights>,
    currentUserId: String?,
    spoilerFilterEnabled: Boolean,
    isSignedIn: Boolean,
    isFirebaseAiActive: Boolean = false,
    onBack: () -> Unit,
    onPlay: (MediaItem, Episode?, StreamSource?) -> Unit,
    onSaveStatus: (MediaItem, LibraryStatus) -> Unit,
    onSaveLibraryMeta: (MediaItem, LibraryStatus, String?, Double?, String) -> Unit,
    onRemoveFromLibrary: (String) -> Unit,
    onToggleEpisodeWatched: (String, Int, Int, Boolean) -> Unit,
    onSimilarClick: (MediaItem) -> Unit,
    onLoadAiInsights: (MediaItem, Boolean) -> Unit,
    onAskAiRecap: (MediaItem) -> Unit,
    onCreateWatchRoom: (String, MediaItem) -> Unit,
    onPostReview: (MediaItem, Double, String, Boolean) -> Unit,
    onUpdateReview: (String, Double, String, Boolean) -> Unit,
    onDeleteReview: (String) -> Unit,
    addonsCount: Int = 0,
    hideSynopsisSpoiler: Boolean = false,
    externalPlayerChoice: ExternalPlayerChoice = ExternalPlayerChoice.BUILTIN,
    onOpenAddonGuide: () -> Unit = {},
    onOpenTrailer: (MediaItem) -> Unit = {},
    onOpenExternalUrl: (String, String) -> Unit = { _, _ -> },
    onRefreshSources: (Int, Int) -> Unit = { _, _ -> },
    onPersonClick: (PersonCredit) -> Unit = {}
) {
    val item = state.item ?: return
    val context = LocalContext.current
    val isFav = libraryEntry?.listStatus == LibraryStatus.FAVORITE.name
    val isSaved = libraryEntry != null
    val watchedPct = if (progress != null && progress.durationMs > 0L) {
        ((progress.positionMs * 100L) / progress.durationMs).toInt().coerceIn(0, 100)
    } else 0

    var selectedSeason by remember(item.id) { mutableIntStateOf(1) }
    val seasons = remember(state.episodes) {
        state.episodes.map { it.season }.distinct().sorted().ifEmpty { listOf(1) }
    }
    val seasonEpisodes = remember(state.episodes, selectedSeason) {
        state.episodes.filter { it.season == selectedSeason }
    }

    var revealSpoilers by remember { mutableStateOf(!spoilerFilterEnabled) }
    var synopsisRevealed by remember(item.id, hideSynopsisSpoiler) { mutableStateOf(!hideSynopsisSpoiler) }
    var hideEpisodeSpoilers by remember(item.id, hideSynopsisSpoiler) { mutableStateOf(hideSynopsisSpoiler) }
    var synopsisExpanded by remember(item.id) { mutableStateOf(false) }
    var reviewText by remember { mutableStateOf("") }
    var reviewSpoiler by remember { mutableStateOf(false) }
    var editingReview by remember { mutableStateOf<CommunityReviewModel?>(null) }
    var showMetaDialog by remember { mutableStateOf(false) }
    var sourceFilter by remember(item.id) { mutableStateOf("ALL") }
    var sourceSort by remember(item.id) { mutableStateOf("QUALITY") }

    val insightsData = (aiInsightsState as? UiState.Success)?.data
    val displayMatch = insightsData?.matchScore ?: item.matchPercent
    val displayTraits = insightsData?.matchReasons?.take(3)?.ifEmpty { null }
        ?: listOf(item.atmosphereTag, item.pacing, item.endingStyle)

    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val reducedMotion = LocalCinarReducedMotion.current
    val posterStyle = LocalCinarPosterStyle.current
    val displaySettings = LocalCinarDisplaySettings.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    BackHandler(onBack = onBack)

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 116.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Top Bar with Circular Glass Back Button & Title
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassCircleIconButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = CinarStrings.t("رجوع", "Back"),
                            onClick = onBack,
                            tag = "detail_back_button"
                        )
                        Text(
                            text = item.title,
                            style = cinarRoyalGlowText(
                                MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                crimsonAlpha = 0.55f,
                                blurRadius = 16f
                            ),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(horizontal = 12.dp)
                        )
                        Spacer(Modifier.size(48.dp))
                    }
                }

                // Signature Framed Hero Artwork with Floating Vertical Glass Action Stack
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .aspectRatio(1.1f)
                            .clip(RoundedCornerShape(28.dp))
                            .border(
                                1.2.dp,
                                Brush.linearGradient(
                                    listOf(
                                        accentPrimary.copy(alpha = 0.42f),
                                        Color.White.copy(alpha = 0.22f),
                                        accentSecondary.copy(alpha = 0.36f)
                                    )
                                ),
                                RoundedCornerShape(28.dp)
                            )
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
                                            if (posterStyle.dynamicBackdropTint) accentPrimary.copy(alpha = 0.14f) else Color.Transparent,
                                            Color.Black.copy(alpha = 0.58f)
                                        )
                                    )
                                )
                        )
                        if (displaySettings.showTitleLogo) {
                            CinarMetaPill(
                                text = "CINAR ARCHIVE",
                                accent = CinarPureWhite,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp)
                            )
                        }
                        if (watchedPct > 0) {
                            val animatedWatchFraction by animateFloatAsState(
                                targetValue = (watchedPct / 100f).coerceIn(0f, 1f),
                                animationSpec = tween(durationMillis = if (reducedMotion) 120 else 720),
                                label = "detail_hero_watch_progress"
                            )
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xD90A0C0A),
                                border = BorderStroke(
                                    0.9.dp,
                                    Brush.horizontalGradient(
                                        listOf(CinarOliveSoft.copy(alpha = 0.65f), CinarWarmStone.copy(alpha = 0.35f))
                                    )
                                ),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(start = 12.dp, bottom = 12.dp, end = 76.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(if (watchedPct >= 95) CinarSuccess else CinarOliveSoft)
                                        )
                                        Text(
                                            text = if (watchedPct >= 95) {
                                                CinarStrings.t("مكتمل ($watchedPct%)", "Completed ($watchedPct%)")
                                            } else {
                                                CinarStrings.t("شاهدت $watchedPct%", "$watchedPct% watched")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = CinarPureWhite
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(124.dp)
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(CinarPureWhite.copy(alpha = 0.16f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(animatedWatchFraction)
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(CinarOliveSoft, CinarPureWhite)
                                                    )
                                                )
                                        )
                                    }
                                }
                            }
                        }
                        // Floating vertical glass stack on right (Like, Share, Bookmark)
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val shareChooserLabel = CinarStrings.t("مشاركة ${item.title}", "Share ${item.title}")
                            val shareText = CinarStrings.t(
                                "شاهد ${item.title} (${item.year}) على سينار! ★ ${item.rating}",
                                "Check out ${item.title} (${item.year}) on CINAR! ★ ${item.rating}"
                            )
                            GlassCircleIconButton(
                                icon = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = CinarStrings.t("المفضلة", "Favorite"),
                                tint = if (isFav) CinarDanger else Color.White,
                                onClick = {
                                    if (isFav) onRemoveFromLibrary(item.id)
                                    else onSaveStatus(item, LibraryStatus.FAVORITE)
                                },
                                tag = "detail_favorite_button"
                            )
                            GlassCircleIconButton(
                                icon = Icons.Rounded.Share,
                                contentDescription = CinarStrings.t("مشاركة", "Share"),
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, shareChooserLabel))
                                }
                            )
                            GlassCircleIconButton(
                                icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = CinarStrings.t("قائمتي", "Watchlist"),
                                tint = if (isSaved) CinarChampagneGold else CinarPureWhite,
                                onClick = {
                                    if (isSaved) onRemoveFromLibrary(item.id)
                                    else onSaveStatus(item, LibraryStatus.WATCHLIST)
                                },
                                tag = "detail_watchlist_button"
                            )
                        }
                    }
                }

                // Meta Pills Row (Gold IMDb + Year + Genres + Runtime) — Image 1 style!
                item {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CinarRatingPill(item.rating)
                        CinarMetaPill(item.year.toString())
                        item.genres.take(3).forEach { CinarMetaPill(it) }
                        CinarMetaPill(CinarStrings.t("${item.runtimeMinutes} د", "${item.runtimeMinutes}m"))
                        CinarMetaPill(item.ageRating)
                        if (displayMatch > 0) {
                            CinarMetaPill(CinarStrings.t("تطابق $displayMatch%", "$displayMatch% Match"), accent = CinarChampagneGold)
                        }
                        if (insightsData?.vibeTag?.isNotBlank() == true) {
                            CinarMetaPill(insightsData.vibeTag, accent = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                // Multi-Rating Bar (Monochrome Noir + Glowing Stars)
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CinarMultiRatingBar(rating = item.rating, isAnime = item.type == MediaType.ANIME)

                        // Interactive Personal Rating & Quick-Score Card
                        val myScore = libraryEntry?.personalRating
                        val currentStatus = LibraryStatus.entries.firstOrNull { it.name == libraryEntry?.listStatus } ?: LibraryStatus.WATCHLIST
                        CinarLuxuryGlassCard(
                            shape = RoundedCornerShape(22.dp),
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f),
                            modifier = Modifier.fillMaxWidth()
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
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CinarGlowEmoji(emoji = "⭐", sizeSp = 18, glowSizeDp = 28.dp)
                                        Column {
                                            Text(
                                                text = if (myScore != null) {
                                                    CinarStrings.t("تقييمك الشخصي: ${String.format("%.0f", myScore)} / 10", "Your Rating: ${String.format("%.0f", myScore)} / 10")
                                                } else {
                                                    CinarStrings.t("قيّم هذا العمل من ١ إلى ١٠", "Rate this title 1–10")
                                                },
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Black,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                            Text(
                                                text = if (libraryEntry?.journalNote?.isNotBlank() == true) libraryEntry.journalNote
                                                else CinarStrings.t("اضغط رقم التقييم للحفظ فوراً أو افتح الملاحظات", "Tap a score to save instantly or add a note"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = { showMetaDialog = true },
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.surfaceContainer,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.padding(horizontal = 12.dp)
                                        ) {
                                            CinarGlowIcon(Icons.Rounded.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground, iconSize = 15.dp)
                                            Text(CinarStrings.t("قوائم", "Lists"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                                        }
                                    }
                                }

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items((1..10).toList()) { score ->
                                        val isPicked = myScore != null && myScore.toInt() == score
                                        Surface(
                                            onClick = {
                                                onSaveLibraryMeta(
                                                    item,
                                                    currentStatus,
                                                    libraryEntry?.customListId,
                                                    score.toDouble(),
                                                    libraryEntry?.journalNote.orEmpty()
                                                )
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isPicked) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceContainer,
                                            border = BorderStroke(1.dp, if (isPicked) accentPrimary else MaterialTheme.colorScheme.outlineVariant),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 11.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                if (isPicked) {
                                                    CinarGlowEmoji(emoji = "⭐", sizeSp = 11, glowSizeDp = 16.dp)
                                                }
                                                Text(
                                                    text = "$score",
                                                    fontSize = 13.sp,
                                                    fontWeight = if (isPicked) FontWeight.Black else FontWeight.SemiBold,
                                                    color = if (isPicked) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Synopsis (respects hideSynopsisSpoiler setting)
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!synopsisRevealed) {
                            Surface(
                                onClick = { synopsisRevealed = true },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                border = BorderStroke(1.dp, CinarWarmStone.copy(alpha = 0.28f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.VisibilityOff, contentDescription = null, tint = CinarChampagneGold, modifier = Modifier.size(18.dp))
                                    Text(
                                        CinarStrings.t("تم إخفاء القصة لمنع الحرق — اضغط لإظهارها", "Synopsis hidden — tap to reveal"),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CinarChampagneGold
                                    )
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateContentSize(tween(240)),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = item.synopsis,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.90f),
                                    maxLines = if (synopsisExpanded) Int.MAX_VALUE else 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (item.synopsis.length > 160) {
                                    Text(
                                        text = if (synopsisExpanded) CinarStrings.t("عرض أقل", "Show less")
                                        else CinarStrings.t("اقرأ القصة كاملة", "Read full synopsis"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = CinarWarmStone,
                                        modifier = Modifier
                                            .clickable { synopsisExpanded = !synopsisExpanded }
                                            .padding(vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        if (item.director.isNotBlank() || item.soundtrackNote.isNotBlank()) {
                            val dirLabel = CinarStrings.t("إخراج:", "Director:")
                            val countryLabel = CinarStrings.t("البلد:", "Country:")
                            Text(
                                text = listOfNotNull(
                                    item.director.takeIf { it.isNotBlank() }?.let { "$dirLabel $it" },
                                    item.country.takeIf { it.isNotBlank() }?.let { "$countryLabel $it" },
                                    item.soundtrackNote.takeIf { it.isNotBlank() }
                                ).joinToString(" • "),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Signature "AI's Reason You'll Enjoy This" + "AI Review Summary" Bento Glass Card (Image 1!)
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = CinarStrings.t("لماذا ستستمتع بهذا العمل (AI Match)", "AI's Reason You'll Enjoy This"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onLoadAiInsights(item, insightsData != null) },
                                modifier = Modifier.testTag("detail_ai_analyze_button")
                            ) {
                                if (aiInsightsState is UiState.Loading) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = CinarOliveSoft, strokeWidth = 2.dp)
                                } else {
                                    Icon(
                                        imageVector = if (insightsData == null) Icons.Rounded.AutoAwesome else Icons.Rounded.Refresh,
                                        contentDescription = CinarStrings.t("تحليل بالذكاء الاصطناعي", "Analyze with AI"),
                                        tint = CinarOliveSoft
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CinarLuxuryGlassCard(
                                shape = RoundedCornerShape(22.dp),
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f),
                                modifier = Modifier.weight(0.95f)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .cinarShimmerSweep(alpha = 0.06f, durationMillis = 4200)
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            if (insightsData != null) CinarStrings.t("تحليل الذكاء السينمائي", "Smart Cinema DNA")
                                            else CinarStrings.t("تحليل سينار", "Cinema DNA"),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = accentPrimary
                                        )
                                        if (!isFirebaseAiActive) {
                                            CinarMetaPill(
                                                CinarStrings.t("معاينة محلية", "Local"),
                                                accent = CinarWarmStone
                                            )
                                        }
                                    }
                                    Text(
                                        text = insightsData?.reviewSummary?.ifBlank { null }
                                            ?: item.matchReason.ifBlank { CinarStrings.t("اضغط أيقونة النجمة لتحليل ذكي سريع وبسيط.", "Tap the sparkle icon for a quick AI match analysis.") },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1.05f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                displayTraits.forEach { trait ->
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f),
                                        border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.24f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, tint = accentPrimary, modifier = Modifier.size(16.dp))
                                            Text(trait, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                        if (aiInsightsState is UiState.Error) {
                            Text(
                                text = aiInsightsState.message,
                                style = MaterialTheme.typography.labelSmall,
                                color = CinarDanger
                            )
                        }
                        if (insightsData == null && aiInsightsState !is UiState.Loading) {
                            OutlinedButton(
                                onClick = { onLoadAiInsights(item, false) },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, CinarWarmStone.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("detail_generate_ai_insights_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp), tint = CinarOliveSoft)
                                Spacer(Modifier.width(6.dp))
                                Text(CinarStrings.t("تحليل التوافق وملخص المراجعات بالذكاء الاصطناعي", "Generate AI Match & Review Summary"), color = CinarChampagneGold)
                            }
                        }
                    }
                }

                // Quick Smart Actions Row: Official Trailer + AI Recap (No Spoiler) + Watch Party
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = { onOpenTrailer(item) },
                            shape = RoundedCornerShape(50),
                            color = CinarOliveDeep.copy(alpha = 0.70f),
                            border = BorderStroke(
                                1.2.dp,
                                Brush.horizontalGradient(
                                    listOf(CinarOliveSoft.copy(alpha = 0.85f), CinarWarmStone.copy(alpha = 0.75f))
                                )
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("detail_trailer_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .cinarShimmerSweep(alpha = 0.08f, durationMillis = 3600)
                                    .padding(horizontal = 18.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayCircle,
                                    contentDescription = null,
                                    tint = CinarPureWhite,
                                    modifier = Modifier.size(21.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = CinarStrings.t("مشاهدة الإعلان الرسمي (Trailer)", "Watch Official Trailer"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CinarPureWhite,
                                    maxLines = 1
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onAskAiRecap(item) },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(50)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(CinarStrings.t("ملخص بدون حرق", "AI Recap"), maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { onCreateWatchRoom("${item.title} Party", item) },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(50)
                            ) {
                                Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(CinarStrings.t("غرفة مشاهدة", "Watch Party"), maxLines = 1)
                            }
                        }
                    }
                }

                // Available Stream Sources (Built-in + Full Stremio/Nuvio Addons with Filters & Sorting)
                item {
                    val filteredSources = remember(state.sources, sourceFilter, sourceSort) {
                        val base = state.sources.filter { src ->
                            when (sourceFilter) {
                                "4K" -> src.quality.contains("4K", true) || src.quality.contains("2160", true)
                                "DEBRID" -> src.isDebridCached
                                "DIRECT" -> !src.isTorrent && src.externalUrl == null && src.ytId == null
                                "P2P" -> src.isTorrent
                                else -> true
                            }
                        }
                        when (sourceSort) {
                            "SPEED" -> base.sortedBy { it.latencyMs }
                            "STABILITY" -> base.sortedByDescending { it.stabilityScore }
                            else -> base.sortedByDescending { src ->
                                val qScore = when {
                                    src.quality.contains("4K", true) || src.quality.contains("2160", true) -> 400
                                    src.quality.contains("1080", true) -> 300
                                    src.quality.contains("720", true) -> 200
                                    else -> 100
                                }
                                qScore + (if (src.isDebridCached) 50 else 0) + (src.stabilityScore / 4)
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    CinarStrings.t("مصادر البث المتاحة", "Stream Sources"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                if (state.sources.isNotEmpty()) {
                                    CinarMetaPill("${state.sources.size}", accent = if (isDark) CinarChampagneGold else accentPrimary)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val targetEp = seasonEpisodes.firstOrNull()
                                IconButton(
                                    onClick = { onRefreshSources(targetEp?.season ?: selectedSeason, targetEp?.number ?: 1) },
                                    modifier = Modifier.testTag("detail_refresh_sources_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = CinarStrings.t("تحديث المصادر", "Refresh sources"),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                TextButton(onClick = onOpenAddonGuide) {
                                    Text(
                                        CinarStrings.t("كيف أضيف مصدر؟", "How to add?"),
                                        color = if (isDark) CinarChampagneGold else accentPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        if (state.isLoadingSources) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = accentPrimary, strokeWidth = 2.dp)
                                Text(
                                    CinarStrings.t("جاري البحث عن مصادر البث من الإضافات...", "Searching addons for stream sources..."),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else if (state.sources.isEmpty()) {
                            CinarLuxuryGlassCard(
                                shape = RoundedCornerShape(24.dp),
                                accentPrimary = accentSecondary,
                                accentSecondary = accentPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.90f),
                                modifier = Modifier.fillMaxWidth().testTag("detail_addon_guide_prompt")
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(accentSecondary.copy(alpha = 0.18f))
                                                .border(1.dp, accentSecondary.copy(alpha = 0.36f), RoundedCornerShape(14.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = accentPrimary, modifier = Modifier.size(20.dp))
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                CinarStrings.t("ما في مصدر متاح حالياً", "No stream source available"),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Black,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                            Text(
                                                CinarStrings.t(
                                                    "سينار لا يشغّل فيديو بديل. أضف إضافة Stremio أو Nuvio لتظهر مصادر هذا العمل.",
                                                    "CINAR won't play a fake video. Install a Stremio or Nuvio addon to load streams."
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    CinarGradientButton(
                                        text = CinarStrings.t("علّمني كيف أضيف مصادر المشاهدة", "Learn how to add sources"),
                                        onClick = onOpenAddonGuide,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        } else {
                            // Smart Source Health Summary Pills
                            val debridCount = remember(state.sources) { state.sources.count { it.isDebridCached } }
                            val uhdCount = remember(state.sources) { state.sources.count { it.quality.contains("4K", true) || it.quality.contains("2160", true) } }
                            val directCount = remember(state.sources) { state.sources.count { !it.isTorrent && it.externalUrl == null && it.ytId == null } }
                            val fastestMs = remember(state.sources) { state.sources.map { it.latencyMs }.filter { it > 0 }.minOrNull() }
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (uhdCount > 0) {
                                    item { CinarMetaPill("4K ×$uhdCount", accent = accentPrimary) }
                                }
                                if (debridCount > 0) {
                                    item { CinarMetaPill("Debrid ×$debridCount", accent = CinarSuccess) }
                                }
                                if (directCount > 0) {
                                    item { CinarMetaPill(CinarStrings.t("مباشر ×$directCount", "Direct ×$directCount"), accent = CinarOliveSoft) }
                                }
                                fastestMs?.let { ms ->
                                    val speedColor = when {
                                        ms < 140 -> CinarSuccess
                                        ms < 320 -> CinarChampagneGold
                                        else -> CinarWarmStone
                                    }
                                    item { CinarMetaPill(CinarStrings.t("أسرع استجابة ${ms}ms", "Fastest ${ms}ms"), accent = speedColor) }
                                }
                            }

                            // 1-Tap Best Source Instant-Play Card for faster watching
                            val bestSource = remember(state.sources) {
                                state.sources.maxByOrNull { src ->
                                    val qScore = when {
                                        src.quality.contains("4K", true) || src.quality.contains("2160", true) -> 400
                                        src.quality.contains("1080", true) -> 300
                                        src.quality.contains("720", true) -> 200
                                        else -> 100
                                    }
                                    qScore + (if (src.isDebridCached) 120 else 0) + (if (!src.isTorrent) 80 else -120) + (src.stabilityScore / 2)
                                }
                            }
                            if (bestSource != null) {
                                val bestExternal = bestSource.isTorrent || bestSource.externalUrl != null || bestSource.ytId != null ||
                                    externalPlayerChoice != ExternalPlayerChoice.BUILTIN
                                CinarLuxuryGlassCard(
                                    onClick = {
                                        when {
                                            bestSource.externalUrl != null -> onOpenExternalUrl(bestSource.externalUrl, item.title)
                                            bestSource.ytId != null -> onOpenExternalUrl("https://www.youtube.com/watch?v=${bestSource.ytId}", item.title)
                                            bestSource.isTorrent -> onOpenExternalUrl(bestSource.url, item.title)
                                            externalPlayerChoice != ExternalPlayerChoice.BUILTIN -> onOpenExternalUrl(bestSource.url, item.title)
                                            else -> onPlay(item, null, bestSource)
                                        }
                                    },
                                    shape = RoundedCornerShape(22.dp),
                                    accentPrimary = CinarWarmStone,
                                    accentSecondary = CinarOliveSoft,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("detail_best_source_card")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .cinarShimmerSweep(alpha = 0.06f, durationMillis = 4000)
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = accentPrimary,
                                            shadowElevation = 6.dp,
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Rounded.PlayArrow,
                                                    contentDescription = CinarStrings.t("تشغيل أفضل مصدر", "Play best source"),
                                                    tint = com.example.ui.theme.cinarOnColor(accentPrimary),
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                CinarMetaPill(
                                                    CinarStrings.t("أفضل مصدر متاح", "Best Source"),
                                                    accent = CinarOliveSoft
                                                )
                                                if (bestSource.isDebridCached) {
                                                    CinarMetaPill("Debrid ⚡", accent = CinarSuccess)
                                                }
                                            }
                                            Text(
                                                text = bestSource.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Black,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${bestSource.addonName} • ${bestSource.quality} • ${bestSource.format} • ${bestSource.latencyMs}ms" +
                                                    if (bestExternal) CinarStrings.t(" • مشغل خارجي", " • External") else "",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            if (state.sources.size > 1) {
                                val filters = listOf(
                                    "ALL" to CinarStrings.t("الكل", "All"),
                                    "4K" to "4K",
                                    "DEBRID" to "Debrid ⚡",
                                    "DIRECT" to CinarStrings.t("مباشر", "Direct"),
                                    "P2P" to "P2P"
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(filters) { (key, label) ->
                                        val active = sourceFilter == key
                                        val interaction = remember { MutableInteractionSource() }
                                        val bg by animateColorAsState(
                                            targetValue = if (active) accentPrimary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f),
                                            animationSpec = tween(if (reducedMotion) 80 else 200),
                                            label = "src_flt_bg"
                                        )
                                        Surface(
                                            onClick = { sourceFilter = key },
                                            interactionSource = interaction,
                                            shape = RoundedCornerShape(50),
                                            color = bg,
                                            border = BorderStroke(1.dp, if (active) accentPrimary else Color.White.copy(alpha = 0.10f)),
                                            modifier = Modifier.height(48.dp).cinarPressScale(interaction, 0.94f)
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                                Text(
                                                    label,
                                                    fontSize = 12.sp,
                                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (active) accentPrimary else MaterialTheme.colorScheme.onBackground
                                                )
                                            }
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        CinarStrings.t("ترتيب:", "Sort:"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CinarChampagneGold.copy(alpha = 0.8f)
                                    )
                                    val sorts = listOf(
                                        "QUALITY" to CinarStrings.t("الجودة", "Quality"),
                                        "SPEED" to CinarStrings.t("الأسرع", "Fastest"),
                                        "STABILITY" to CinarStrings.t("الاستقرار", "Stability")
                                    )
                                    sorts.forEach { (key, label) ->
                                        val active = sourceSort == key
                                        val interaction = remember { MutableInteractionSource() }
                                        Surface(
                                            onClick = { sourceSort = key },
                                            interactionSource = interaction,
                                            shape = RoundedCornerShape(50),
                                            color = if (active) accentSecondary.copy(alpha = 0.24f) else Color.Transparent,
                                            border = BorderStroke(1.dp, if (active) accentSecondary else Color.White.copy(alpha = 0.12f)),
                                            modifier = Modifier.height(48.dp).cinarPressScale(interaction, 0.94f)
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                                Text(
                                                    label,
                                                    fontSize = 11.sp,
                                                    color = if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            AnimatedContent(
                                targetState = filteredSources,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "filtered_sources"
                            ) { sourcesToShow ->
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (sourcesToShow.isEmpty()) {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                            border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.25f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    CinarStrings.t("لا توجد مصادر مطابقة لهذا الفلتر", "No sources match this filter"),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = CinarChampagneGold
                                                )
                                                TextButton(onClick = { sourceFilter = "ALL" }) {
                                                    Text(CinarStrings.t("عرض الكل", "Reset"), color = accentPrimary)
                                                }
                                            }
                                        }
                                    } else {
                                        sourcesToShow.forEach { src ->
                                            val launchExternal = src.isTorrent || src.externalUrl != null || src.ytId != null ||
                                                externalPlayerChoice != ExternalPlayerChoice.BUILTIN
                                            CinarLuxuryGlassCard(
                                                onClick = {
                                                    when {
                                                        src.externalUrl != null -> onOpenExternalUrl(src.externalUrl, item.title)
                                                        src.ytId != null -> onOpenExternalUrl("https://www.youtube.com/watch?v=${src.ytId}", item.title)
                                                        src.isTorrent -> onOpenExternalUrl(src.url, item.title)
                                                        externalPlayerChoice != ExternalPlayerChoice.BUILTIN -> onOpenExternalUrl(src.url, item.title)
                                                        else -> onPlay(item, null, src)
                                                    }
                                                },
                                                shape = RoundedCornerShape(20.dp),
                                                accentPrimary = if (src.isDebridCached) CinarChampagneGold else accentPrimary,
                                                accentSecondary = if (src.isDebridCached) CinarOliveSoft else accentSecondary,
                                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .then(if (src.isDebridCached) Modifier.cinarShimmerSweep(alpha = 0.06f, durationMillis = 4600) else Modifier)
                                                        .padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(40.dp)
                                                            .clip(RoundedCornerShape(13.dp))
                                                            .background(
                                                                if (src.isDebridCached) CinarChampagneGold.copy(alpha = 0.14f)
                                                                else CinarOliveDeep.copy(alpha = 0.55f)
                                                            )
                                                            .border(
                                                                1.dp,
                                                                if (src.isDebridCached) CinarChampagneGold.copy(alpha = 0.42f) else CinarOliveSoft.copy(alpha = 0.38f),
                                                                RoundedCornerShape(13.dp)
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            Icons.Rounded.PlayArrow,
                                                            contentDescription = null,
                                                            tint = if (src.isDebridCached) CinarChampagneGold else CinarPureWhite,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    }
                                                    Spacer(Modifier.width(10.dp))
                                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        Text(src.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                        Text(
                                                            "${src.addonName} • ${src.format} • ${src.quality} • ${src.latencyMs}ms" + if (launchExternal) " • خارجي" else "",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Spacer(Modifier.width(6.dp))
                                                    when {
                                                        src.isDebridCached -> CinarMetaPill("Debrid ⚡", accent = CinarChampagneGold)
                                                        src.isTorrent -> CinarMetaPill("P2P", accent = CinarOliveSoft)
                                                        src.ytId != null -> CinarMetaPill("YT", accent = CinarWarmStone)
                                                        src.externalUrl != null -> CinarMetaPill("WEB", accent = accentPrimary)
                                                        else -> CinarMetaPill("${src.stabilityScore}%", accent = CinarSuccess)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (addonsCount == 0) {
                                Surface(
                                    onClick = onOpenAddonGuide,
                                    shape = RoundedCornerShape(14.dp),
                                    color = CinarOliveDeep.copy(alpha = 0.55f),
                                    border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            CinarStrings.t("تريد مصادر 4K أكثر؟ تعلّم إضافة إضافات Stremio", "Want more 4K streams? Open Addon Guide"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CinarChampagneGold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        CinarMetaPill(CinarStrings.t("تعلّم", "Learn"), accent = CinarChampagneGold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Scene Chapters (when available)
                if (item.chapters.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SectionHeader(CinarStrings.t("فصول المشاهد", "Scene Chapters"))
                            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(item.chapters) { chap ->
                                    CinarMetaPill("${formatTimeMs(chap.timestampMs)} • ${chap.title}", accent = CinarChampagneGold)
                                }
                            }
                        }
                    }
                }

                // Cast Circular Portraits
                if (state.castCredits.isNotEmpty() || state.cast.isNotEmpty()) {
                    item {
                        val fallbackCastRole = CinarStrings.t("ممثل", "Cast")
                        val castList = remember(state.castCredits, state.cast, fallbackCastRole) {
                            if (state.castCredits.isNotEmpty()) state.castCredits
                            else state.cast.mapIndexed { idx, name ->
                                PersonCredit(id = -(idx + 1), name = name, roleLabel = fallbackCastRole, profileUrl = null)
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(
                                title = CinarStrings.t("طاقم التمثيل", "Cast"),
                                subtitle = CinarStrings.t("${castList.size} نجوم", "${castList.size} credits")
                            )
                            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(castList) { actor ->
                                    CinarPersonCard(
                                        person = actor,
                                        onClick = { onPersonClick(actor) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Seasons & Episodes Guide (Image 4 horizontal episodes vibe!)
                if (state.episodes.isNotEmpty()) {
                    item {
                        val nextUnwatchedEp = seasonEpisodes.firstOrNull { ep ->
                            episodeProgress.none { it.season == ep.season && it.episode == ep.number && it.watched }
                        }
                        val watchedInSeason = seasonEpisodes.count { ep ->
                            episodeProgress.any { it.season == ep.season && it.episode == ep.number && it.watched }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(end = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    SectionHeader(
                                        title = CinarStrings.t("المواسم والحلقات", "Seasons & Episodes"),
                                        subtitle = if (watchedInSeason > 0) "$watchedInSeason/${seasonEpisodes.size}" else "${seasonEpisodes.size}"
                                    )
                                }
                                Surface(
                                    onClick = { hideEpisodeSpoilers = !hideEpisodeSpoilers },
                                    shape = RoundedCornerShape(50),
                                    color = if (hideEpisodeSpoilers) CinarOliveDeep.copy(alpha = 0.72f) else MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(1.dp, if (hideEpisodeSpoilers) CinarOliveSoft.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.height(48.dp).testTag("detail_episode_spoiler_toggle")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        val toggleFg = if (hideEpisodeSpoilers) CinarPureWhite else MaterialTheme.colorScheme.onSurface
                                        Icon(
                                            imageVector = if (hideEpisodeSpoilers) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = null,
                                            tint = toggleFg,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = if (hideEpisodeSpoilers) CinarStrings.t("حرق مخفي", "No Spoilers")
                                            else CinarStrings.t("إظهار الملخص", "Show Info"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = toggleFg,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            if (seasonEpisodes.isNotEmpty() && watchedInSeason > 0) {
                                val seasonRatio = (watchedInSeason.toFloat() / seasonEpisodes.size.coerceAtLeast(1)).coerceIn(0f, 1f)
                                androidx.compose.material3.LinearProgressIndicator(
                                    progress = { seasonRatio },
                                    color = CinarSuccess,
                                    trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }
                            if (nextUnwatchedEp != null && watchedInSeason > 0) {
                                Surface(
                                    onClick = { onPlay(item, nextUnwatchedEp, null) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = CinarOliveDeep.copy(alpha = 0.68f),
                                    border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .height(48.dp)
                                        .testTag("detail_next_unwatched_ep")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = CinarPureWhite, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = CinarStrings.t(
                                                "أكمل من الحلقة ${nextUnwatchedEp.number}: ${nextUnwatchedEp.title}",
                                                "Resume E${nextUnwatchedEp.number}: ${nextUnwatchedEp.title}"
                                            ),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = CinarPureWhite,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(seasons) { s ->
                                    val active = s == selectedSeason
                                    val interaction = remember { MutableInteractionSource() }
                                    val pillFg = if (active) com.example.ui.theme.cinarOnColor(accentPrimary) else MaterialTheme.colorScheme.onSurface
                                    val bg by animateColorAsState(
                                        targetValue = if (active) accentPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                        animationSpec = tween(if (reducedMotion) 80 else 200),
                                        label = "season_bg"
                                    )
                                    Surface(
                                        onClick = { selectedSeason = s },
                                        interactionSource = interaction,
                                        shape = RoundedCornerShape(50),
                                        color = bg,
                                        border = BorderStroke(1.dp, if (active) CinarChampagneGold.copy(alpha = 0.55f) else accentPrimary.copy(alpha = 0.20f)),
                                        modifier = Modifier.height(48.dp).cinarPressScale(interaction, 0.94f)
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 18.dp)) {
                                            Text(CinarStrings.t("الموسم $s", "Season $s"), color = pillFg, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                seasonEpisodes.take(25).forEach { ep ->
                                    val watched = episodeProgress.any { it.season == ep.season && it.episode == ep.number && it.watched }
                                    val epPoster = ep.thumbnailUrl?.takeIf { it.isNotBlank() }
                                        ?: item.backdropUrl?.takeIf { it.isNotBlank() }
                                        ?: item.posterUrl?.takeIf { it.isNotBlank() }
                                    CinarLuxuryGlassCard(
                                        onClick = { onPlay(item, ep, null) },
                                        shape = RoundedCornerShape(20.dp),
                                        accentPrimary = if (watched) CinarSuccess else CinarOliveSoft,
                                        accentSecondary = CinarWarmStone,
                                        containerColor = if (watched) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(128.dp)
                                                    .height(74.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(Color(0xFF161915))
                                                    .cinarShimmerSweep(alpha = 0.08f, durationMillis = 2800)
                                                    .border(
                                                        0.9.dp,
                                                        if (watched) CinarSuccess.copy(alpha = 0.55f) else CinarOliveSoft.copy(alpha = 0.36f),
                                                        RoundedCornerShape(14.dp)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (epPoster != null) {
                                                    AsyncImage(
                                                        model = epPoster,
                                                        contentDescription = ep.title,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .background(
                                                                Brush.verticalGradient(
                                                                    listOf(Color(0x1A000000), Color(0xAA050605))
                                                                )
                                                            )
                                                    )
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .size(30.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(0xCC060806))
                                                        .border(0.9.dp, CinarPureWhite.copy(alpha = 0.55f), CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.PlayArrow,
                                                        contentDescription = CinarStrings.t("تشغيل الحلقة", "Play episode"),
                                                        tint = CinarPureWhite,
                                                        modifier = Modifier.size(17.dp)
                                                    )
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = Color(0xE0070907),
                                                    border = BorderStroke(0.6.dp, CinarOliveSoft.copy(alpha = 0.55f)),
                                                    modifier = Modifier
                                                        .align(Alignment.TopStart)
                                                        .padding(6.dp)
                                                ) {
                                                    Text(
                                                        text = CinarStrings.t("ح ${ep.number}", "E${ep.number}"),
                                                        fontSize = 9.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = CinarPureWhite,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                                    )
                                                }
                                                if (ep.rating > 0.0) {
                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = Color(0xDC080A08),
                                                        border = BorderStroke(0.5.dp, CinarWarmStone.copy(alpha = 0.40f)),
                                                        modifier = Modifier
                                                            .align(Alignment.BottomEnd)
                                                            .padding(6.dp)
                                                    ) {
                                                        Text(
                                                            text = "★ ${String.format("%.1f", ep.rating)}",
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = CinarChampagneGold,
                                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text(
                                                        ep.title,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    if (ep.isFiller) CinarMetaPill(CinarStrings.t("حشوة", "Filler"), accent = CinarWarmStone)
                                                }
                                                Text(
                                                    buildString {
                                                        append(CinarStrings.t("${ep.durationMinutes} د", "${ep.durationMinutes}m"))
                                                        ep.airDate?.let { append(" • $it") }
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                if (ep.summary.isNotBlank()) {
                                                    if (hideEpisodeSpoilers && !watched) {
                                                        Text(
                                                            text = CinarStrings.t("🔒 ملخص الحلقة مخفي منعاً للحرق", "🔒 Summary hidden to avoid spoilers"),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = CinarWarmStone.copy(alpha = 0.85f)
                                                        )
                                                    } else {
                                                        Text(
                                                            ep.summary,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f),
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                            Surface(
                                                onClick = { onToggleEpisodeWatched(item.id, ep.season, ep.number, watched) },
                                                color = if (watched) CinarSuccess.copy(alpha = 0.16f) else Color.Transparent,
                                                shape = CircleShape,
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = if (watched) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                                        contentDescription = CinarStrings.t("تحديد كمشاهد", "Mark watched"),
                                                        tint = if (watched) CinarSuccess else CinarWarmStone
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

                // Spoiler-Safe Community Reviews
                item {
                    val mediaReviews = reviews.filter { it.mediaId == item.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_") }
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(CinarStrings.t("مراجعات المجتمع الآمنة", "Spoiler-Safe Reviews"), style = MaterialTheme.typography.titleMedium)
                            Surface(
                                onClick = { revealSpoilers = !revealSpoilers },
                                color = Color.Transparent,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(if (revealSpoilers) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp), tint = CinarChampagneGold)
                                    Text(if (revealSpoilers) CinarStrings.t("الحرق ظاهر", "Spoilers Shown") else CinarStrings.t("الحرق مخفي", "Spoilers Hidden"), fontSize = 11.sp, color = CinarChampagneGold)
                                }
                            }
                        }
                        if (isSignedIn) {
                            OutlinedTextField(
                                value = reviewText,
                                onValueChange = { reviewText = it },
                                label = { Text(CinarStrings.t("اكتب مراجعتك...", "Write a review...")) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(onClick = { reviewSpoiler = !reviewSpoiler }) {
                                    Text(
                                        if (reviewSpoiler) CinarStrings.t("يحتوي على حرق", "Contains Spoilers")
                                        else CinarStrings.t("بدون حرق", "Spoiler-Free")
                                    )
                                }
                                Button(
                                    onClick = {
                                        if (reviewText.isNotBlank()) {
                                            onPostReview(item, item.rating, reviewText, reviewSpoiler)
                                            reviewText = ""
                                        }
                                    }
                                ) { Text(CinarStrings.t("نشر", "Post")) }
                            }
                        }
                        mediaReviews.take(10).forEach { rev ->
                            val isMine = currentUserId != null && rev.userId == currentUserId
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, if (isMine) CinarOliveSoft.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("${rev.authorName} • ★ ${rev.rating}", style = MaterialTheme.typography.labelLarge, color = if (isDark) CinarChampagneGold else accentPrimary)
                                        if (isMine) {
                                            Row {
                                                IconButton(
                                                    onClick = { editingReview = rev },
                                                    modifier = Modifier.testTag("edit_review_${rev.id}")
                                                ) {
                                                    Icon(Icons.Rounded.Edit, contentDescription = CinarStrings.t("تعديل المراجعة", "Edit review"), tint = accentPrimary, modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(
                                                    onClick = { onDeleteReview(rev.id) },
                                                    modifier = Modifier.testTag("delete_review_${rev.id}")
                                                ) {
                                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = CinarStrings.t("حذف المراجعة", "Delete review"), tint = CinarDanger, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                    if (rev.containsSpoilers && !revealSpoilers) {
                                        Text(CinarStrings.t("🔒 يحتوي على حرق — اضغط زر إظهار الحرق بالأعلى", "🔒 Spoiler hidden — toggle above to reveal"), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                                    } else {
                                        Text(rev.content, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }
                        if (!isSignedIn && mediaReviews.isEmpty()) {
                            Text(
                                text = CinarStrings.t(
                                    "تقييماتك وملاحظاتك الشخصية تُحفظ محلياً في جهازك؛ نشر مراجعات عامة يتطلب تفعيل المزامنة السحابية.",
                                    "Your personal ratings & journal notes are saved locally; public community reviews require cloud sign-in."
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Similar Titles
                if (state.similarItems.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            SectionHeader(CinarStrings.t("أعمال مشابهة", "Similar Worlds"))
                            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(state.similarItems) { sim ->
                                    CinarPosterCard(item = sim, onClick = { onSimilarClick(sim) }, showMatchBadge = true)
                                }
                            }
                        }
                    }
                }
            }

            // Sticky Bottom Adaptive Frosted Dock
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.96f),
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(
                            CinarOliveSoft.copy(alpha = 0.48f),
                            CinarWarmStone.copy(alpha = 0.28f),
                            CinarOliveMuted.copy(alpha = 0.40f)
                        )
                    )
                ),
                shadowElevation = 18.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassCircleIconButton(
                        icon = Icons.Rounded.Edit,
                        contentDescription = CinarStrings.t("القوائم والتقييم والملاحظات", "Lists, rating & notes"),
                        tint = if (libraryEntry?.customListId != null || libraryEntry?.journalNote?.isNotBlank() == true) accentPrimary else MaterialTheme.colorScheme.onSurface,
                        onClick = { showMetaDialog = true },
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        tag = "detail_meta_editor_button"
                    )
                    GlassCircleIconButton(
                        icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = CinarStrings.t("حفظ في المكتبة", "Save to library"),
                        tint = if (isSaved) accentPrimary else MaterialTheme.colorScheme.onSurface,
                        onClick = { onSaveStatus(item, LibraryStatus.WATCHLIST) },
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    CinarGradientButton(
                        text = if (watchedPct > 0) CinarStrings.t("استكمال ($watchedPct%)", "$watchedPct% watched (Continue)")
                        else CinarStrings.t("تشغيل الآن", "Watch Now"),
                        onClick = { onPlay(item, seasonEpisodes.firstOrNull(), null) },
                        modifier = Modifier.weight(1f),
                        tag = "detail_watch_button"
                    )
                }
            }
        }
    }

    // Personal Library Status, Custom List, Rating & Journal Note Dialog
    if (showMetaDialog) {
        var pickedStatus by remember(libraryEntry) {
            mutableStateOf(
                LibraryStatus.entries.firstOrNull { it.name == libraryEntry?.listStatus } ?: LibraryStatus.WATCHLIST
            )
        }
        var pickedListId by remember(libraryEntry) { mutableStateOf(libraryEntry?.customListId) }
        var personalRating by remember(libraryEntry) {
            mutableStateOf((libraryEntry?.personalRating ?: item.rating).toFloat().coerceIn(1f, 10f))
        }
        var note by remember(libraryEntry) { mutableStateOf(libraryEntry?.journalNote.orEmpty()) }

        AlertDialog(
            onDismissRequest = { showMetaDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CinarGlowEmoji(emoji = "⭐", sizeSp = 18)
                    Text(CinarStrings.t("القوائم والتقييم الشخصي", "Lists, Rating & Note"), fontWeight = FontWeight.Black)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(CinarStrings.t("الحالة", "Status"), style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LibraryStatus.entries.forEach { st ->
                            val active = st == pickedStatus
                            Surface(
                                onClick = { pickedStatus = st },
                                shape = RoundedCornerShape(50),
                                color = if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (active) CinarPureWhite else Color.White.copy(alpha = 0.16f)),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                    Text(
                                        CinarStrings.t(st.labelAr, st.labelEn),
                                        color = if (active) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground,
                                        fontSize = 11.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                    if (customLists.isNotEmpty()) {
                        Text(CinarStrings.t("قائمة مخصصة", "Custom List"), style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                onClick = { pickedListId = null },
                                shape = RoundedCornerShape(50),
                                color = if (pickedListId == null) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                    Text(
                                        CinarStrings.t("بدون قائمة", "None"),
                                        fontSize = 11.sp,
                                        color = if (pickedListId == null) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                            customLists.forEach { list ->
                                val active = pickedListId == list.id
                                Surface(
                                    onClick = { pickedListId = list.id },
                                    shape = RoundedCornerShape(50),
                                    color = if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                        Text(
                                            list.name,
                                            fontSize = 11.sp,
                                            color = if (active) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CinarGlowEmoji(emoji = "⭐", sizeSp = 15, glowSizeDp = 24.dp)
                        Text(
                            "${CinarStrings.t("تقييمك", "Your Rating")}: ${String.format("%.1f", personalRating)} / 10",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Slider(value = personalRating, onValueChange = { personalRating = it }, valueRange = 1f..10f)
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text(CinarStrings.t("ملاحظاتك الخاصة", "Personal Journal Note")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveLibraryMeta(item, pickedStatus, pickedListId, personalRating.toDouble(), note)
                    showMetaDialog = false
                }) { Text(CinarStrings.t("حفظ", "Save")) }
            },
            dismissButton = {
                TextButton(onClick = { showMetaDialog = false }) { Text(CinarStrings.t("إلغاء", "Cancel")) }
            }
        )
    }

    // Edit Own Review Dialog
    editingReview?.let { rev ->
        var editedText by remember(rev.id) { mutableStateOf(rev.content) }
        var editedRating by remember(rev.id) { mutableStateOf(rev.rating.toFloat().coerceIn(1f, 10f)) }
        var editedSpoiler by remember(rev.id) { mutableStateOf(rev.containsSpoilers) }

        AlertDialog(
            onDismissRequest = { editingReview = null },
            title = { Text(CinarStrings.t("تعديل المراجعة", "Edit Review")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("★ ${String.format("%.1f", editedRating)}", color = CinarChampagneGold, fontWeight = FontWeight.Bold)
                    Slider(value = editedRating, onValueChange = { editedRating = it }, valueRange = 1f..10f)
                    OutlinedTextField(
                        value = editedText,
                        onValueChange = { editedText = it },
                        label = { Text(CinarStrings.t("المراجعة", "Review")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(onClick = { editedSpoiler = !editedSpoiler }) {
                        Text(
                            if (editedSpoiler) CinarStrings.t("يحتوي على حرق", "Contains Spoilers")
                            else CinarStrings.t("بدون حرق", "Spoiler-Free")
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (editedText.isNotBlank()) {
                        onUpdateReview(rev.id, editedRating.toDouble(), editedText, editedSpoiler)
                    }
                    editingReview = null
                }) { Text(CinarStrings.t("تحديث", "Update")) }
            },
            dismissButton = {
                TextButton(onClick = { editingReview = null }) { Text(CinarStrings.t("إلغاء", "Cancel")) }
            }
        )
    }
}
