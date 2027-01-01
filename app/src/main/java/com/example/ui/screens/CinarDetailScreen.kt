package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import com.example.ui.components.CinarGlowIcon
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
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
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.core.CalendarItem
import com.example.core.CinarStrings
import com.example.core.Episode
import com.example.core.ExternalPlayerChoice
import com.example.core.LibraryStatus
import com.example.core.LocalIsArabic
import com.example.core.MediaItem
import com.example.core.MediaType
import com.example.core.StreamSource
import com.example.core.UiState
import com.example.core.displaySubtitle
import com.example.core.displayTitle
import com.example.core.formatTimeMs
import com.example.data.local.CustomListEntity
import com.example.data.local.EpisodeProgressEntity
import com.example.data.local.LibraryItemEntity
import com.example.data.local.ReminderEntity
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
import com.example.ui.components.CinarInlineTrailerCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarMultiRatingBar
import com.example.ui.components.CinarPersonCard
import com.example.ui.components.CinarPosterCard
import com.example.ui.components.CinarRatingPill
import com.example.ui.components.CinarStaggeredReveal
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
    onResolveTrailer: suspend (MediaItem) -> String? = { it.trailerUrl },
    onResolveTrailerCandidates: (suspend (MediaItem) -> List<String>)? = null,
    onOpenExternalUrl: (String, String) -> Unit = { _, _ -> },
    onRefreshSources: (Int, Int) -> Unit = { _, _ -> },
    onPersonClick: (PersonCredit) -> Unit = {},
    reminders: List<ReminderEntity> = emptyList(),
    onToggleReminder: (CalendarItem) -> Unit = {},
    onOpenTorrentSettings: () -> Unit = {},
    followedPeople: Set<String> = emptySet(),
    onToggleFollowPerson: (String) -> Unit = {},
    onResolveDirectTrailer: (suspend (MediaItem) -> String?)? = null
) {
    val item = state.item ?: return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val detailListState = rememberLazyListState()
    var highlightedEpisodeKey by remember(item.id) { mutableStateOf<String?>(null) }
    LaunchedEffect(highlightedEpisodeKey) {
        if (highlightedEpisodeKey != null) {
            delay(3200)
            highlightedEpisodeKey = null
        }
    }

    var showMagnetSheet by remember { mutableStateOf(false) }
    val isFav = libraryEntry?.listStatus == LibraryStatus.FAVORITE.name
    val isSaved = libraryEntry != null
    val watchedPct = if (progress != null && progress.durationMs > 0L) {
        ((progress.positionMs * 100L) / progress.durationMs).toInt().coerceIn(0, 100)
    } else 0

    var selectedSeason by remember(item.id) { mutableIntStateOf(1) }
    val seasons = remember(state.episodes) {
        state.episodes.map { it.season }.distinct().sorted().ifEmpty { listOf(1) }
    }
    val rawSeasonEpisodes = remember(state.episodes, selectedSeason) {
        state.episodes.filter { it.season == selectedSeason }
    }
    val fillerCountInSeason = remember(rawSeasonEpisodes) {
        rawSeasonEpisodes.count { it.isFiller }
    }
    var hideFillerEpisodes by remember(item.id, selectedSeason) { mutableStateOf(false) }
    val seasonEpisodes = remember(rawSeasonEpisodes, hideFillerEpisodes) {
        if (hideFillerEpisodes) rawSeasonEpisodes.filterNot { it.isFiller } else rawSeasonEpisodes
    }
    val episodeChunkSize = 50
    val useEpisodeChunks = seasonEpisodes.size > 60
    val episodeChunkCount = if (useEpisodeChunks) ((seasonEpisodes.size + episodeChunkSize - 1) / episodeChunkSize) else 1
    var selectedEpisodeChunk by remember(item.id, selectedSeason) { mutableIntStateOf(0) }
    var showAllEpisodes by remember(item.id, selectedSeason) { mutableStateOf(false) }
    val displayedEpisodes = remember(seasonEpisodes, useEpisodeChunks, showAllEpisodes, selectedEpisodeChunk) {
        if (!useEpisodeChunks || showAllEpisodes) {
            seasonEpisodes
        } else {
            val safeChunk = selectedEpisodeChunk.coerceIn(0, (episodeChunkCount - 1).coerceAtLeast(0))
            val start = (safeChunk * episodeChunkSize).coerceAtMost(seasonEpisodes.size)
            val end = (start + episodeChunkSize).coerceAtMost(seasonEpisodes.size)
            seasonEpisodes.subList(start, end)
        }
    }
    val mediaReviews = remember(reviews, item.id) {
        val cleanId = item.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        reviews.filter { it.mediaId == cleanId }
    }

    var revealSpoilers by remember { mutableStateOf(!spoilerFilterEnabled) }
    var synopsisRevealed by remember(item.id, hideSynopsisSpoiler) { mutableStateOf(!hideSynopsisSpoiler) }
    var hideEpisodeSpoilers by remember(item.id, hideSynopsisSpoiler) { mutableStateOf(hideSynopsisSpoiler) }
    var synopsisExpanded by remember(item.id) { mutableStateOf(false) }
    var reviewText by remember { mutableStateOf("") }
    var reviewSpoiler by remember { mutableStateOf(false) }
    var editingReview by remember { mutableStateOf<CommunityReviewModel?>(null) }
    var showMetaDialog by remember { mutableStateOf(false) }
    var showSmartSourcesSheet by remember(item.id) { mutableStateOf(false) }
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
        val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isTablet = maxWidth >= 780.dp

            val heroSection: LazyListScope.() -> Unit = {
                // Cinematic Widescreen Hero Artwork (16:9.5 — no harsh square zoom/crop!)
                item(key = "detail_hero") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9.5f)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFF070907))
                                .border(
                                    1.dp,
                                    Brush.linearGradient(
                                        listOf(
                                            CinarOliveSoft.copy(alpha = 0.44f),
                                            Color.White.copy(alpha = 0.14f),
                                            CinarChampagneGold.copy(alpha = 0.30f)
                                        )
                                    ),
                                    RoundedCornerShape(24.dp)
                                )
                        ) {
                            CinarArtworkImage(
                                item = item,
                                preferBackdrop = true,
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            // Clean bottom gradient scrim keeps title logo & progress bar razor-sharp
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colorStops = arrayOf(
                                                0.0f to Color.Black.copy(alpha = 0.10f),
                                                0.48f to Color.Transparent,
                                                0.82f to Color(0xAA050605),
                                                1.0f to Color(0xE0050605)
                                            )
                                        )
                                    )
                            )
                            // Official Title Logo (or crisp fallback title) + optional progress bar
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth(0.86f)
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val heroLogoUrl = item.titleLogoUrl
                                var heroLogoFailed by remember(heroLogoUrl) { mutableStateOf(false) }
                                if (displaySettings.showTitleLogo && !heroLogoUrl.isNullOrBlank() && !heroLogoFailed) {
                                    val logoReq = remember(heroLogoUrl, context) {
                                        ImageRequest.Builder(context)
                                            .data(heroLogoUrl)
                                            .crossfade(120)
                                            .memoryCachePolicy(CachePolicy.ENABLED)
                                            .diskCachePolicy(CachePolicy.ENABLED)
                                            .build()
                                    }
                                    AsyncImage(
                                        model = logoReq,
                                        contentDescription = item.title,
                                        contentScale = ContentScale.Fit,
                                        alignment = Alignment.CenterStart,
                                        onError = { heroLogoFailed = true },
                                        modifier = Modifier
                                            .fillMaxWidth(0.78f)
                                            .heightIn(min = 34.dp, max = 64.dp)
                                            .testTag("detail_hero_title_logo")
                                    )
                                } else {
                                    Text(
                                        text = item.title,
                                        style = cinarRoyalGlowText(
                                            MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                            crimsonAlpha = 0.58f,
                                            blurRadius = 6f
                                        ),
                                        color = CinarPureWhite,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("detail_hero_title_text")
                                    )
                                }
                                if (watchedPct > 0) {
                                    val animatedWatchFraction by animateFloatAsState(
                                        targetValue = (watchedPct / 100f).coerceIn(0f, 1f),
                                        animationSpec = tween(durationMillis = if (reducedMotion) 120 else 720),
                                        label = "detail_hero_watch_progress"
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color(0xDF080A08),
                                        border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.55f))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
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
                                            Box(
                                                modifier = Modifier
                                                    .width(120.dp)
                                                    .height(4.dp)
                                                    .clip(RoundedCornerShape(50))
                                                    .background(CinarPureWhite.copy(alpha = 0.18f))
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(animatedWatchFraction)
                                                        .height(4.dp)
                                                        .clip(RoundedCornerShape(50))
                                                        .background(
                                                            Brush.horizontalGradient(listOf(CinarOliveSoft, CinarChampagneGold))
                                                        )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Clean Horizontal Obsidian Action Strip (off the artwork so faces are never blocked!)
                        val shareChooserLabel = CinarStrings.t("مشاركة ${item.title}", "Share ${item.title}")
                        val shareText = CinarStrings.t(
                            "شاهد ${item.title} (${item.year}) على سينار! ★ ${item.rating}",
                            "Check out ${item.title} (${item.year}) on CINAR! ★ ${item.rating}"
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = {
                                    if (isFav) onRemoveFromLibrary(item.id)
                                    else onSaveStatus(item, LibraryStatus.FAVORITE)
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = if (isFav) CinarDanger.copy(alpha = 0.18f) else Color(0xFF0E110E),
                                border = BorderStroke(1.dp, if (isFav) CinarDanger.copy(alpha = 0.6f) else CinarOliveSoft.copy(alpha = 0.28f)),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("detail_favorite_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                ) {
                                    Icon(
                                        if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = CinarStrings.t("المفضلة", "Favorite"),
                                        tint = if (isFav) CinarDanger else CinarPureWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        CinarStrings.t(if (isFav) "مفضل" else "إعجاب", if (isFav) "Liked" else "Like"),
                                        color = CinarPureWhite,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                            Surface(
                                onClick = {
                                    if (isSaved) onRemoveFromLibrary(item.id)
                                    else onSaveStatus(item, LibraryStatus.WATCHLIST)
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSaved) CinarOliveDeep.copy(alpha = 0.7f) else Color(0xFF0E110E),
                                border = BorderStroke(1.dp, if (isSaved) CinarChampagneGold.copy(alpha = 0.62f) else CinarOliveSoft.copy(alpha = 0.28f)),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("detail_watchlist_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                ) {
                                    Icon(
                                        if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = CinarStrings.t("قائمتي", "Watchlist"),
                                        tint = if (isSaved) CinarChampagneGold else CinarPureWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        CinarStrings.t(if (isSaved) "محفوظ" else "حفظ", if (isSaved) "Saved" else "Save"),
                                        color = CinarPureWhite,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                            val shareIsArabic = com.example.core.LocalIsArabic.current
                            Surface(
                                onClick = { shareStyledMovieCard(context, item, shareIsArabic) },
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF0E110E),
                                border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.28f)),
                                modifier = Modifier.height(48.dp).testTag("detail_share_card_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Share,
                                        contentDescription = CinarStrings.t("مشاركة", "Share"),
                                        tint = CinarWarmStone,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val metaSection: LazyListScope.() -> Unit = {
                // Meta Pills Row (Gold IMDb + Year + Genres + Runtime)
                item(key = "detail_meta") {
                    CinarStaggeredReveal(index = 1) {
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
                }
            }

            val trailerSection: LazyListScope.() -> Unit = {
                // Inline Official Trailer — appears right below the poster when scrolling!
                item(key = "detail_trailer") {
                    CinarStaggeredReveal(index = 2) {
                        CinarInlineTrailerCard(
                            item = item,
                            onResolveTrailer = onResolveTrailer,
                            onResolveTrailerCandidates = onResolveTrailerCandidates,
                            onResolveDirectStream = onResolveDirectTrailer,
                            onOpenExternal = { url -> onOpenExternalUrl(url, item.title) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            val ratingsSection: LazyListScope.() -> Unit = {
                // Multi-Rating Bar (Monochrome Noir + Glowing Stars + Critics vs Community Comparison)
                item(key = "detail_ratings") {
                    CinarStaggeredReveal(index = 3) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                        CinarRatingsComparisonCard(
                            globalRating = item.rating,
                            reviews = mediaReviews,
                            personalRating = libraryEntry?.personalRating
                        )
                        CinarSpectrumRatingGrid(rating = item.rating, isAnime = item.type == MediaType.ANIME)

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
                                    items((1..10).toList(), key = { it }) { score ->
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
                }
            }

            val synopsisSection: LazyListScope.() -> Unit = {
                // Synopsis (respects hideSynopsisSpoiler setting)
                item(key = "detail_synopsis") {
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
                            val primaryDirector = item.director.split(",").firstOrNull()?.trim().orEmpty()
                            if (primaryDirector.isNotBlank()) {
                                val isDirFollowed = followedPeople.any { it.equals(primaryDirector, ignoreCase = true) }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        onClick = { onToggleFollowPerson(primaryDirector) },
                                        shape = RoundedCornerShape(50),
                                        color = if (isDirFollowed) CinarOliveDeep else Color(0xFF121612),
                                        border = BorderStroke(0.9.dp, if (isDirFollowed) CinarOliveSoft else CinarWarmStone.copy(alpha = 0.25f)),
                                        modifier = Modifier.height(48.dp).testTag("detail_follow_director_btn")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(horizontal = 14.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isDirFollowed) Icons.Rounded.Check else Icons.Rounded.Add,
                                                contentDescription = null,
                                                tint = if (isDirFollowed) CinarChampagneGold else CinarPureWhite,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = if (isDirFollowed) {
                                                    CinarStrings.t("متابَع: $primaryDirector", "Following: $primaryDirector")
                                                } else {
                                                    CinarStrings.t("متابعة المخرج $primaryDirector", "Follow $primaryDirector")
                                                },
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDirFollowed) CinarChampagneGold else CinarPureWhite
                                            )
                                        }
                                    }
                                    val directorRoleLabel = CinarStrings.t("مخرج", "Director")
                                    Surface(
                                        onClick = {
                                            onPersonClick(
                                                PersonCredit(
                                                    id = -1,
                                                    name = primaryDirector,
                                                    roleLabel = directorRoleLabel,
                                                    profileUrl = null
                                                )
                                            )
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFF121612),
                                        border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.30f)),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                            Text(
                                                text = CinarStrings.t("أعمال المخرج", "Filmography"),
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = CinarWarmStone
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            val aiMatchSection: LazyListScope.() -> Unit = {
                // Signature "AI's Reason You'll Enjoy This" + "AI Review Summary" Bento Glass Card (Image 1!)
                item(key = "detail_ai_match") {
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
            }

            val quickActionsSection: LazyListScope.() -> Unit = {
                // Quick Smart Actions Row: AI Recap (No Spoiler) + Watch Party + Popout Trailer
                item(key = "detail_quick_actions") {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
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

            val sourcesSection: LazyListScope.() -> Unit = {
                // Available Stream Sources (Built-in + Full Stremio/Nuvio Addons with Arabic Formatting & Torrent Seeders)
                item(key = "detail_sources") {
                    val isArStream = LocalIsArabic.current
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
                            "SEEDERS" -> base.sortedWith(compareByDescending<StreamSource> { it.seeders }.thenByDescending { it.isDebridCached }.thenByDescending { it.stabilityScore })
                            "SPEED" -> base.sortedWith(compareBy<StreamSource> { it.latencyMs }.thenByDescending { it.seeders })
                            "STABILITY" -> base.sortedWith(compareByDescending<StreamSource> { it.stabilityScore }.thenByDescending { it.seeders })
                            else -> base.sortedWith(
                                compareByDescending<StreamSource> { it.isDebridCached && it.isDirect }
                                    .thenByDescending { it.isDirect }
                                    .thenByDescending { it.isDebridCached }
                                    .thenByDescending { if (it.isTorrent) it.seeders else Int.MAX_VALUE }
                                    .thenByDescending {
                                        when {
                                            it.quality.contains("4K", true) || it.quality.contains("2160", true) -> 4
                                            it.quality.contains("1440", true) -> 3
                                            it.quality.contains("1080", true) -> 2
                                            it.quality.contains("720", true) -> 1
                                            else -> 0
                                        }
                                    }
                                    .thenByDescending { it.stabilityScore }
                            )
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

                        // Quick Torrent / Debrid Shortcut Strip (monochrome Pure White + Quiet Olive glow)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = { showMagnetSheet = true },
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF0A0D0A),
                                border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.44f)),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("detail_open_magnet_shortcut")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp)
                                ) {
                                    CinarGlowIcon(
                                        imageVector = Icons.Rounded.Link,
                                        contentDescription = null,
                                        tint = CinarPureWhite,
                                        iconSize = 17.dp,
                                        glowColor = CinarOliveSoft
                                    )
                                    Spacer(Modifier.width(7.dp))
                                    Text(
                                        CinarStrings.t("فتح Magnet / .torrent", "Open Magnet / .torrent"),
                                        color = CinarPureWhite,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Surface(
                                onClick = onOpenTorrentSettings,
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF0A0D0A),
                                border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.44f)),
                                modifier = Modifier.height(48.dp).testTag("detail_open_debrid_settings_shortcut")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 13.dp)
                                ) {
                                    CinarGlowIcon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = CinarPureWhite,
                                        iconSize = 17.dp,
                                        glowColor = CinarOliveSoft
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        CinarStrings.t("Debrid / كاش", "Debrid / Cache"),
                                        color = CinarPureWhite,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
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
                                accentPrimary = CinarOliveSoft,
                                accentSecondary = accentPrimary,
                                containerColor = Color(0xFF080A08),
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
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(CinarOliveDeep.copy(alpha = 0.50f))
                                                .border(1.dp, CinarOliveSoft.copy(alpha = 0.42f), RoundedCornerShape(14.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CinarGlowIcon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = CinarPureWhite,
                                                iconSize = 20.dp,
                                                glowColor = CinarOliveSoft
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                CinarStrings.t("لا يتوفر تورنت أو مصدر تشغيل حالياً", "No torrent or stream source available"),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Black,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                            Text(
                                                CinarStrings.t(
                                                    "يمكنك فتح رابط Magnet أو ملف .torrent مباشرة بالأعلى، أو تعلّم إضافة Torrentio / AIOStreams.",
                                                    "Open a Magnet link or .torrent file above, or learn how to add Torrentio / AIOStreams."
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    CinarGradientButton(
                                        text = CinarStrings.t("علّمني كيف أجيب التورنت", "Learn how to get torrents"),
                                        onClick = onOpenAddonGuide,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        } else {
                            // Smart Source Health Summary Pills
                            val debridCount = remember(state.sources) { state.sources.count { it.isDebridCached } }
                            val torrentCount = remember(state.sources) { state.sources.count { it.isTorrent } }
                            val uhdCount = remember(state.sources) { state.sources.count { it.quality.contains("4K", true) || it.quality.contains("2160", true) } }
                            val directCount = remember(state.sources) { state.sources.count { !it.isTorrent && it.externalUrl == null && it.ytId == null } }
                            val topSeeders = remember(state.sources) { state.sources.maxOfOrNull { it.seeders } ?: 0 }
                            val fastestMs = remember(state.sources) { state.sources.map { it.latencyMs }.filter { it > 0 }.minOrNull() }
                            val torrentSummary = if (topSeeders > 0) {
                                CinarStrings.t("تورنت ×$torrentCount • أعلى $topSeeders متصل", "Torrents ×$torrentCount • Top $topSeeders seeds")
                            } else {
                                CinarStrings.t("تورنت ×$torrentCount", "Torrents ×$torrentCount")
                            }
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (debridCount > 0) {
                                    item { CinarMetaPill("Debrid ×$debridCount", accent = CinarOliveSoft, leadingEmoji = "⚡") }
                                }
                                if (torrentCount > 0) {
                                    item { CinarMetaPill(torrentSummary, accent = CinarOliveSoft) }
                                }
                                if (uhdCount > 0) {
                                    item { CinarMetaPill("4K ×$uhdCount", accent = accentPrimary) }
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
                                    qScore + (if (src.isDebridCached) 160 else 0) + (if (!src.isTorrent) 90 else (src.seeders.coerceAtMost(200) / 3 - 40)) + (src.stabilityScore / 2)
                                }
                            }
                            if (bestSource != null) {
                                val bestExternal = bestSource.externalUrl != null || bestSource.ytId != null ||
                                    externalPlayerChoice != ExternalPlayerChoice.BUILTIN
                                CinarLuxuryGlassCard(
                                    onClick = {
                                        when {
                                            bestSource.externalUrl != null -> onOpenExternalUrl(bestSource.externalUrl, item.title)
                                            bestSource.ytId != null -> onOpenExternalUrl("https://www.youtube.com/watch?v=${bestSource.ytId}", item.title)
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
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                CinarMetaPill(
                                                    CinarStrings.t("أفضل مصدر موصى به", "Recommended Source"),
                                                    accent = CinarOliveSoft
                                                )
                                                if (bestSource.isDebridCached) {
                                                    CinarMetaPill(bestSource.debridProvider.ifBlank { "Debrid" }, accent = CinarSuccess, leadingEmoji = "⚡")
                                                } else if (bestSource.isTorrent && bestSource.seeders > 0) {
                                                    CinarMetaPill("${bestSource.seeders} متصل", accent = CinarOliveSoft, leadingEmoji = "🌱")
                                                }
                                            }
                                            Text(
                                                text = bestSource.displayTitle(isArStream),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Black,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = bestSource.displaySubtitle(isArStream) +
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
                                Surface(
                                    onClick = { showSmartSourcesSheet = true },
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFF0E130D),
                                    border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.50f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("detail_open_smart_sources")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = CinarStrings.t("فتح قائمة المصادر الذكية مع التصفية", "Open Smart Sources Sheet"),
                                            color = CinarPureWhite,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        CinarMetaPill("${state.sources.size}", accent = CinarChampagneGold)
                                    }
                                }
                                val filters = listOf(
                                    "ALL" to "${CinarStrings.t("الكل", "All")} (${state.sources.size})",
                                    "DIRECT" to "${CinarStrings.t("مباشر مجاني", "Direct Free")} ($directCount)",
                                    "P2P" to "${CinarStrings.t("تورنت P2P مجاني", "Free P2P")} ($torrentCount)",
                                    "DEBRID" to "${CinarStrings.t("سحابي Debrid", "Debrid Cloud")} ($debridCount)",
                                    "4K" to "4K ($uhdCount)"
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(filters, key = { it.first }) { (key, label) ->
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
                                val sorts = listOf(
                                    "QUALITY" to CinarStrings.t("الأذكى", "Smart"),
                                    "SEEDERS" to CinarStrings.t("الأكثر اتصالاً", "Most Seeds"),
                                    "SPEED" to CinarStrings.t("الأسرع", "Fastest"),
                                    "STABILITY" to CinarStrings.t("الاستقرار", "Stability")
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    item {
                                        Text(
                                            CinarStrings.t("ترتيب:", "Sort:"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CinarChampagneGold.copy(alpha = 0.8f)
                                        )
                                    }
                                    items(sorts, key = { it.first }) { (key, label) ->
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
                                            val launchExternal = src.externalUrl != null || src.ytId != null ||
                                                externalPlayerChoice != ExternalPlayerChoice.BUILTIN
                                            val cardAccent = when {
                                                src.isDebridCached -> CinarOliveSoft
                                                src.isTorrent && src.seeders >= 40 -> CinarOliveSoft
                                                else -> CinarWarmStone
                                            }
                                            val tierGlyph = when {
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
                                            CinarLuxuryGlassCard(
                                                onClick = {
                                                    when {
                                                        src.externalUrl != null -> onOpenExternalUrl(src.externalUrl, item.title)
                                                        src.ytId != null -> onOpenExternalUrl("https://www.youtube.com/watch?v=${src.ytId}", item.title)
                                                        externalPlayerChoice != ExternalPlayerChoice.BUILTIN -> onOpenExternalUrl(src.url, item.title)
                                                        else -> onPlay(item, null, src)
                                                    }
                                                },
                                                shape = RoundedCornerShape(20.dp),
                                                accentPrimary = cardAccent,
                                                accentSecondary = CinarOliveSoft,
                                                containerColor = Color(0xFF070907),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Box(modifier = Modifier.fillMaxWidth()) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(2.dp)
                                                            .align(Alignment.TopCenter)
                                                            .background(
                                                                Brush.horizontalGradient(
                                                                    listOf(
                                                                        Color.Transparent,
                                                                        CinarOliveSoft.copy(alpha = if (src.isDebridCached) 0.78f else 0.44f),
                                                                        Color.Transparent
                                                                    )
                                                                )
                                                            )
                                                    )
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 13.dp, vertical = 12.dp),
                                                        verticalArrangement = Arrangement.spacedBy(9.dp)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(46.dp)
                                                                    .clip(RoundedCornerShape(14.dp))
                                                                    .background(
                                                                        if (src.isDebridCached) CinarOliveDeep.copy(alpha = 0.65f)
                                                                        else Color(0xFF101410)
                                                                    )
                                                                    .border(
                                                                        1.dp,
                                                                        CinarOliveSoft.copy(alpha = if (src.isDebridCached) 0.68f else 0.36f),
                                                                        RoundedCornerShape(14.dp)
                                                                    ),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                CinarGlowIcon(
                                                                    imageVector = tierGlyph,
                                                                    contentDescription = null,
                                                                    tint = CinarPureWhite,
                                                                    iconSize = 21.dp,
                                                                    glowColor = CinarOliveSoft
                                                                )
                                                            }
                                                            Spacer(Modifier.width(10.dp))
                                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                                Text(
                                                                    src.displayTitle(isArStream),
                                                                    style = MaterialTheme.typography.bodyMedium,
                                                                    fontWeight = FontWeight.Black,
                                                                    color = CinarPureWhite,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                                Text(
                                                                    src.displaySubtitle(isArStream) + if (launchExternal) CinarStrings.t(" • خارجي", " • External") else "",
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = CinarWarmStone,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                            }
                                                            Spacer(Modifier.width(8.dp))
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
                                                                when {
                                                                    src.isDebridCached -> CinarMetaPill(src.debridProvider.ifBlank { "Debrid" }, accent = CinarOliveSoft, leadingEmoji = "⚡")
                                                                    src.isTorrent && src.seeders > 0 -> CinarMetaPill("${src.seeders} متصل", accent = CinarOliveSoft, leadingEmoji = "🌱")
                                                                    src.isTorrent -> CinarMetaPill(CinarStrings.t("تورنت", "P2P"), accent = CinarOliveSoft)
                                                                    src.ytId != null -> CinarMetaPill("YT", accent = CinarWarmStone)
                                                                    src.externalUrl != null -> CinarMetaPill(CinarStrings.t("ويب", "WEB"), accent = accentPrimary)
                                                                    else -> CinarMetaPill("${src.stabilityScore}%", accent = CinarSuccess)
                                                                }
                                                            }
                                                        }

                                                        // Clean flat metadata row for quality, size, HDR, codec, audio & Arabic track
                                                        val badges = buildList {
                                                            if (src.quality.isNotBlank()) add(src.quality to CinarPureWhite)
                                                            if (src.sizeLabel.isNotEmpty()) add(src.sizeLabel to CinarWarmStone)
                                                            if (src.hdrTag.isNotEmpty()) add(src.hdrTag to CinarChampagneGold)
                                                            if (src.codecTag.isNotEmpty()) add(src.codecTag to CinarOliveSoft)
                                                            if (src.audioTag.isNotEmpty()) add(src.audioTag to accentPrimary)
                                                            if (src.hasArabicTrack) add(CinarStrings.t("عربي", "AR") to CinarSuccess)
                                                        }.take(5)
                                                        if (badges.isNotEmpty()) {
                                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                                items(badges) { (badgeText, badgeAccent) ->
                                                                    CinarMetaPill(badgeText, accent = badgeAccent)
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
            }

            val chaptersSection: LazyListScope.() -> Unit = {
                // Scene Chapters (when available)
                if (item.chapters.isNotEmpty()) {
                    item(key = "detail_chapters") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SectionHeader(CinarStrings.t("فصول المشاهد", "Scene Chapters"))
                            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(item.chapters, key = { "${it.timestampMs}_${it.title}" }) { chap ->
                                    CinarMetaPill("${formatTimeMs(chap.timestampMs)} • ${chap.title}", accent = CinarChampagneGold)
                                }
                            }
                        }
                    }
                }
            }

            val crewSection: LazyListScope.() -> Unit = {
                // Behind the Camera Crew Credits Table
                if (state.crewCredits.isNotEmpty()) {
                    item(key = "detail_crew_credits") {
                        CinarCrewCreditsTable(
                            credits = state.crewCredits,
                            followedPeople = followedPeople,
                            onPersonClick = onPersonClick,
                            onToggleFollow = onToggleFollowPerson,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            val castSection: LazyListScope.() -> Unit = {
                // Cast Circular Portraits
                if (state.castCredits.isNotEmpty() || state.cast.isNotEmpty()) {
                    item(key = "detail_cast") {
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
                                items(castList, key = { "${it.id}_${it.name}" }) { actor ->
                                    val actorFollowed = followedPeople.any { it.equals(actor.name, ignoreCase = true) }
                                    CinarPersonCard(
                                        person = actor,
                                        onClick = { onPersonClick(actor) },
                                        isFollowed = actorFollowed,
                                        onToggleFollow = { onToggleFollowPerson(actor.name) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val episodesSection: LazyListScope.() -> Unit = {
                // Seasons & Episodes Guide
                if (state.episodes.isNotEmpty()) {
                    val optionalAboveCount =
                        (if (item.chapters.isNotEmpty()) 1 else 0) +
                        (if (state.crewCredits.isNotEmpty()) 1 else 0) +
                        (if (state.castCredits.isNotEmpty() || state.cast.isNotEmpty()) 1 else 0)
                    val episodesHeaderIndex = (if (isTablet) 3 else 8) + optionalAboveCount

                    item(key = "detail_episodes_header") {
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
                            if (fillerCountInSeason > 0) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = CinarStrings.t(
                                            "يحتوي على $fillerCountInSeason حلقة فلر",
                                            "Contains $fillerCountInSeason filler episodes"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CinarWarmStone
                                    )
                                    Surface(
                                        onClick = { hideFillerEpisodes = !hideFillerEpisodes },
                                        shape = RoundedCornerShape(50),
                                        color = if (hideFillerEpisodes) CinarOliveDeep else MaterialTheme.colorScheme.surfaceContainer,
                                        border = BorderStroke(
                                            1.dp,
                                            if (hideFillerEpisodes) CinarChampagneGold.copy(alpha = 0.72f) else CinarOliveSoft.copy(alpha = 0.36f)
                                        ),
                                        modifier = Modifier.height(48.dp).testTag("detail_episode_filler_toggle")
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 14.dp)
                                        ) {
                                            Text(
                                                text = if (hideFillerEpisodes) {
                                                    CinarStrings.t("إظهار الفلر ($fillerCountInSeason)", "Show Filler ($fillerCountInSeason)")
                                                } else {
                                                    CinarStrings.t("إخفاء الفلر ($fillerCountInSeason)", "Hide Filler ($fillerCountInSeason)")
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (hideFillerEpisodes) CinarChampagneGold else CinarPureWhite,
                                                fontWeight = FontWeight.Bold,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                            val detailHaptic = LocalHapticFeedback.current
                            val totalInSeason = seasonEpisodes.size.coerceAtLeast(1)
                            val seasonRatio = (watchedInSeason.toFloat() / totalInSeason).coerceIn(0f, 1f)
                            val animatedSeasonRatio by animateFloatAsState(
                                targetValue = seasonRatio,
                                animationSpec = tween(320),
                                label = "season_progress_ratio"
                            )
                            val seasonPct = (seasonRatio * 100f).toInt()
                            val reminderDate = nextUnwatchedEp?.airDate?.takeIf { it.isNotBlank() && it != "null" }
                                ?: item.nextEpisodeDate?.takeIf { it.isNotBlank() && it != "null" }
                            val reminderId = "ep_${item.id}_s${selectedSeason}_e${nextUnwatchedEp?.number ?: 0}"
                            val isReminderSet = reminders.any { it.id == reminderId || it.mediaId == item.id }

                            // Quiet-Luxury Episode Progress & One-Tap Next Episode Tracker Card
                            CinarLuxuryGlassCard(
                                shape = RoundedCornerShape(20.dp),
                                accentPrimary = CinarOliveSoft,
                                accentSecondary = CinarWarmStone,
                                containerColor = Color(0xFF10140E),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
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
                                            text = CinarStrings.t(
                                                "تقدمك: $watchedInSeason من ${seasonEpisodes.size} حلقة",
                                                "Progress: $watchedInSeason / ${seasonEpisodes.size} episodes"
                                            ),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = CinarPureWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                onClick = {
                                                    detailHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    val allDone = watchedInSeason == seasonEpisodes.size && seasonEpisodes.isNotEmpty()
                                                    seasonEpisodes.forEach { ep ->
                                                        val isEpWatched = episodeProgress.any {
                                                            it.season == ep.season && it.episode == ep.number && it.watched
                                                        }
                                                        if (allDone && isEpWatched) {
                                                            onToggleEpisodeWatched(item.id, ep.season, ep.number, true)
                                                        } else if (!allDone && !isEpWatched) {
                                                            onToggleEpisodeWatched(item.id, ep.season, ep.number, false)
                                                        }
                                                    }
                                                },
                                                shape = RoundedCornerShape(50),
                                                color = Color(0xFF1A2217),
                                                border = BorderStroke(0.8.dp, CinarOliveSoft.copy(alpha = 0.50f)),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("detail_mark_season_all_btn")
                                            ) {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                                    Text(
                                                        text = if (watchedInSeason == seasonEpisodes.size && seasonEpisodes.isNotEmpty()) {
                                                            CinarStrings.t("إعادة تعيين", "Reset")
                                                        } else {
                                                            CinarStrings.t("تحديد الكل", "Mark All")
                                                        },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = CinarPureWhite,
                                                        fontWeight = FontWeight.Bold,
                                                        softWrap = false
                                                    )
                                                }
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = if (seasonPct == 100) CinarSuccess.copy(alpha = 0.25f) else CinarOliveDeep.copy(alpha = 0.72f),
                                                border = BorderStroke(0.8.dp, if (seasonPct == 100) CinarSuccess.copy(alpha = 0.65f) else CinarOliveSoft.copy(alpha = 0.55f))
                                            ) {
                                                Text(
                                                    text = "$seasonPct%",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CinarPureWhite,
                                                    fontWeight = FontWeight.Black,
                                                    softWrap = false,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(CinarPureWhite.copy(alpha = 0.14f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(animatedSeasonRatio.coerceAtLeast(if (watchedInSeason > 0) 0.04f else 0f))
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(CinarOliveMuted, CinarOliveSoft, CinarPureWhite)
                                                    )
                                                )
                                        )
                                    }
                                    if (nextUnwatchedEp != null) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                onClick = { onPlay(item, nextUnwatchedEp, null) },
                                                shape = RoundedCornerShape(14.dp),
                                                color = CinarOliveDeep.copy(alpha = 0.85f),
                                                border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.65f)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("detail_next_unwatched_ep")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = CinarPureWhite, modifier = Modifier.size(18.dp))
                                                    Text(
                                                        text = CinarStrings.t(
                                                            "الحلقة ${nextUnwatchedEp.number}: ${nextUnwatchedEp.title}",
                                                            "E${nextUnwatchedEp.number}: ${nextUnwatchedEp.title}"
                                                        ),
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = CinarPureWhite,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            Surface(
                                                onClick = {
                                                    detailHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onToggleEpisodeWatched(item.id, nextUnwatchedEp.season, nextUnwatchedEp.number, false)
                                                },
                                                shape = RoundedCornerShape(14.dp),
                                                color = Color(0xFF1A2217),
                                                border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.50f)),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("detail_mark_next_watched")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(Icons.Rounded.CheckCircle, contentDescription = CinarStrings.t("تعليم كمُشاهدة", "Mark watched"), tint = CinarOliveSoft, modifier = Modifier.size(17.dp))
                                                    Text(
                                                        text = CinarStrings.t("تمت", "Done"),
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = CinarPureWhite,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                            Surface(
                                                onClick = {
                                                    detailHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    val key = "s${nextUnwatchedEp.season}_e${nextUnwatchedEp.number}"
                                                    highlightedEpisodeKey = key
                                                    val fullIdx = seasonEpisodes.indexOfFirst {
                                                        it.season == nextUnwatchedEp.season && it.number == nextUnwatchedEp.number
                                                    }.coerceAtLeast(0)
                                                    if (useEpisodeChunks && !showAllEpisodes) {
                                                        selectedEpisodeChunk = fullIdx / episodeChunkSize
                                                    }
                                                    val epOffset = if (useEpisodeChunks && !showAllEpisodes) {
                                                        fullIdx % episodeChunkSize
                                                    } else fullIdx
                                                    scope.launch {
                                                        runCatching {
                                                            delay(60)
                                                            detailListState.animateScrollToItem(episodesHeaderIndex + 1 + epOffset)
                                                        }
                                                    }
                                                },
                                                shape = RoundedCornerShape(14.dp),
                                                color = Color(0xFF141814),
                                                border = BorderStroke(1.dp, CinarChampagneGold.copy(alpha = 0.55f)),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("detail_jump_next_episode")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.ArrowDownward,
                                                        contentDescription = CinarStrings.t("الانتقال للحلقة", "Jump to episode"),
                                                        tint = CinarChampagneGold,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = CinarStrings.t("انتقال", "Jump"),
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = CinarChampagneGold,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (reminderDate != null) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(Color(0xFF161A14))
                                                .border(0.8.dp, CinarWarmStone.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                                                .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = CinarWarmStone, modifier = Modifier.size(16.dp))
                                                Text(
                                                    text = CinarStrings.t(
                                                        "الموعد القادم: $reminderDate",
                                                        "Next air date: $reminderDate"
                                                    ),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = CinarPureWhite,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            val reminderEpisodeLabel = nextUnwatchedEp?.let { "S${it.season} • E${it.number}" }
                                                ?: CinarStrings.t("الإصدار القادم", "Next Release")
                                            Surface(
                                                onClick = {
                                                    detailHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onToggleReminder(
                                                        CalendarItem(
                                                            id = reminderId,
                                                            mediaId = item.id,
                                                            title = item.title,
                                                            episodeLabel = reminderEpisodeLabel,
                                                            airDate = reminderDate,
                                                            airTime = "21:00",
                                                            mediaType = item.type,
                                                            posterUrl = item.posterUrl
                                                        )
                                                    )
                                                },
                                                shape = RoundedCornerShape(50),
                                                color = if (isReminderSet) CinarOliveSoft.copy(alpha = 0.28f) else Color(0xFF232B1E),
                                                border = BorderStroke(0.9.dp, if (isReminderSet) CinarOliveSoft else CinarWarmStone.copy(alpha = 0.45f)),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("detail_reminder_toggle")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (isReminderSet) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                                                        contentDescription = null,
                                                        tint = if (isReminderSet) CinarOliveSoft else CinarPureWhite,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = if (isReminderSet) CinarStrings.t("التذكير مفعّل", "Reminded")
                                                        else CinarStrings.t("ذكّرني", "Remind"),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = CinarPureWhite,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(seasons, key = { it }) { s ->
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
                            if (useEpisodeChunks) {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.testTag("detail_episode_ranges_row")
                                ) {
                                    items(episodeChunkCount, key = { "range_$it" }) { chunkIdx ->
                                        val startEp = chunkIdx * episodeChunkSize + 1
                                        val endEp = ((chunkIdx + 1) * episodeChunkSize).coerceAtMost(seasonEpisodes.size)
                                        val active = !showAllEpisodes && selectedEpisodeChunk == chunkIdx
                                        Surface(
                                            onClick = {
                                                showAllEpisodes = false
                                                selectedEpisodeChunk = chunkIdx
                                            },
                                            shape = RoundedCornerShape(50),
                                            color = if (active) CinarOliveDeep else MaterialTheme.colorScheme.surfaceContainer,
                                            border = BorderStroke(
                                                1.dp,
                                                if (active) CinarChampagneGold.copy(alpha = 0.72f) else CinarOliveSoft.copy(alpha = 0.28f)
                                            ),
                                            modifier = Modifier.height(48.dp).testTag("detail_ep_range_$chunkIdx")
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                                Text(
                                                    text = "$startEp–$endEp",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (active) CinarChampagneGold else MaterialTheme.colorScheme.onSurface,
                                                    fontWeight = if (active) FontWeight.Black else FontWeight.SemiBold,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                    }
                                    item(key = "range_all") {
                                        Surface(
                                            onClick = { showAllEpisodes = !showAllEpisodes },
                                            shape = RoundedCornerShape(50),
                                            color = if (showAllEpisodes) CinarOliveDeep else MaterialTheme.colorScheme.surfaceContainer,
                                            border = BorderStroke(
                                                1.dp,
                                                if (showAllEpisodes) CinarChampagneGold.copy(alpha = 0.72f) else CinarOliveSoft.copy(alpha = 0.36f)
                                            ),
                                            modifier = Modifier.height(48.dp).testTag("detail_ep_range_all")
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                                Text(
                                                    text = CinarStrings.t("عرض الكل (${seasonEpisodes.size})", "All (${seasonEpisodes.size})"),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (showAllEpisodes) CinarChampagneGold else MaterialTheme.colorScheme.onSurface,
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
                    items(displayedEpisodes, key = { "ep_${it.season}_${it.number}" }) { ep ->
                        val watched = episodeProgress.any { it.season == ep.season && it.episode == ep.number && it.watched }
                        val epKey = "s${ep.season}_e${ep.number}"
                        val isHighlighted = highlightedEpisodeKey == epKey
                        val epPoster = ep.thumbnailUrl?.takeIf { it.isNotBlank() }
                            ?: item.backdropUrl?.takeIf { it.isNotBlank() }
                            ?: item.posterUrl?.takeIf { it.isNotBlank() }
                        CinarLuxuryGlassCard(
                            onClick = { onPlay(item, ep, null) },
                            shape = RoundedCornerShape(20.dp),
                            accentPrimary = when {
                                isHighlighted -> CinarChampagneGold
                                watched -> CinarSuccess
                                else -> CinarOliveSoft
                            },
                            accentSecondary = CinarWarmStone,
                            containerColor = when {
                                isHighlighted -> Color(0xFF1A1F16)
                                watched -> MaterialTheme.colorScheme.surfaceContainerHigh
                                else -> MaterialTheme.colorScheme.surfaceContainer
                            },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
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
                                                    .border(
                                                        0.9.dp,
                                                        if (watched) CinarSuccess.copy(alpha = 0.55f) else CinarOliveSoft.copy(alpha = 0.36f),
                                                        RoundedCornerShape(14.dp)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (epPoster != null) {
                                                    val isPortraitFallback = epPoster == item.posterUrl &&
                                                        (item.backdropUrl.isNullOrBlank() || item.backdropUrl == item.posterUrl)
                                                    val epReq = remember(epPoster, context, isPortraitFallback) {
                                                        com.example.core.TmdbImageOptimizer.buildRequest(
                                                            context = context,
                                                            rawUrl = epPoster,
                                                            targetWidthPx = 320,
                                                            isBackdrop = !isPortraitFallback,
                                                            crossfadeMs = 90
                                                        )
                                                    }
                                                    if (isPortraitFallback) {
                                                        AsyncImage(
                                                            model = epReq,
                                                            contentDescription = null,
                                                            contentScale = ContentScale.Crop,
                                                            alpha = 0.25f,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                        AsyncImage(
                                                            model = epReq,
                                                            contentDescription = ep.title,
                                                            contentScale = ContentScale.Fit,
                                                            alignment = Alignment.Center,
                                                            modifier = Modifier.fillMaxSize().padding(vertical = 2.dp)
                                                        )
                                                    } else {
                                                        AsyncImage(
                                                            model = epReq,
                                                            contentDescription = ep.title,
                                                            contentScale = ContentScale.Crop,
                                                            alignment = Alignment.TopCenter,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                    }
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
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                        ) {
                                                            CinarGlowEmoji(emoji = "🔒", sizeSp = 12, glowSizeDp = 18.dp, tint = CinarWarmStone)
                                                            Text(
                                                                text = CinarStrings.t("ملخص الحلقة مخفي منعاً للحرق", "Summary hidden to avoid spoilers"),
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = CinarWarmStone.copy(alpha = 0.85f)
                                                            )
                                                        }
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

            val reviewsSection: LazyListScope.() -> Unit = {
                // Spoiler-Safe Community Reviews
                item(key = "detail_reviews") {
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
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            CinarGlowEmoji(emoji = "🔒", sizeSp = 13, glowSizeDp = 20.dp, tint = CinarWarmStone)
                                            Text(
                                                CinarStrings.t("يحتوي على حرق — اضغط زر إظهار الحرق بالأعلى", "Spoiler hidden — toggle above to reveal"),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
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
            }

            val franchiseSection: LazyListScope.() -> Unit = {
                // Franchise Parts + Same Vibe Curated Carousels
                if (state.collection != null || state.similarItems.isNotEmpty()) {
                    item(key = "detail_franchise_and_vibe") {
                        CinarFranchiseAndVibeRows(
                            currentItemId = item.id,
                            collection = state.collection,
                            similarItems = state.similarItems,
                            onItemClick = onSimilarClick
                        )
                    }
                }
            }

            if (isTablet) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 1360.dp)
                        .align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier.weight(0.43f).fillMaxHeight(),
                        contentPadding = PaddingValues(top = statusBarTop + 72.dp, bottom = 116.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        heroSection()
                        metaSection()
                        ratingsSection()
                        synopsisSection()
                        quickActionsSection()
                    }
                    LazyColumn(
                        state = detailListState,
                        modifier = Modifier.weight(0.57f).fillMaxHeight(),
                        contentPadding = PaddingValues(top = statusBarTop + 72.dp, bottom = 116.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        trailerSection()
                        aiMatchSection()
                        sourcesSection()
                        chaptersSection()
                        crewSection()
                        castSection()
                        episodesSection()
                        reviewsSection()
                        franchiseSection()
                    }
                }
            } else {
                LazyColumn(
                    state = detailListState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = statusBarTop + 72.dp, bottom = 116.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    heroSection()
                    metaSection()
                    trailerSection()
                    ratingsSection()
                    synopsisSection()
                    aiMatchSection()
                    quickActionsSection()
                    sourcesSection()
                    chaptersSection()
                    crewSection()
                    castSection()
                    episodesSection()
                    reviewsSection()
                    franchiseSection()
                }
            }

            if (showSmartSourcesSheet && state.sources.isNotEmpty()) {
                CinarSmartSourcesSheet(
                    sources = state.sources,
                    onSelectSource = { _, src ->
                        when {
                            src.externalUrl != null -> onOpenExternalUrl(src.externalUrl, item.title)
                            src.ytId != null -> onOpenExternalUrl("https://www.youtube.com/watch?v=${src.ytId}", item.title)
                            externalPlayerChoice != ExternalPlayerChoice.BUILTIN -> onOpenExternalUrl(src.url, item.title)
                            else -> onPlay(item, null, src)
                        }
                    },
                    onDismiss = { showSmartSourcesSheet = false }
                )
            }

            // Pinned Obsidian Top Bar Scrim + Circular Glass Back Button & Title (prevents status-bar collision on scroll)
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0xF6060706),
                                0.72f to Color(0xD4060706),
                                1.0f to Color.Transparent
                            )
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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

            // Solid Matte Obsidian Bottom Dock with Soft Top Scrim (no bleed-through over synopsis/scores)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xEC050605))
                            )
                        )
                )
                Surface(
                    color = Color(0xFA080A08),
                    border = BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(
                            listOf(
                                CinarOliveSoft.copy(alpha = 0.45f),
                                CinarChampagneGold.copy(alpha = 0.24f),
                                CinarOliveMuted.copy(alpha = 0.35f)
                            )
                        )
                    ),
                    shadowElevation = 20.dp,
                    modifier = Modifier.fillMaxWidth()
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

    if (showMagnetSheet) {
        com.example.ui.components.CinarMagnetTorrentSheet(
            titleHint = item.title,
            onDismiss = { showMagnetSheet = false },
            onPlaySource = { customSrc -> onPlay(item, null, customSrc) }
        )
    }
}
