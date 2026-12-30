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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CinarStrings
import com.example.core.Episode
import com.example.core.ExternalPlayerChoice
import com.example.core.LibraryStatus
import com.example.core.MediaItem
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
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarMultiRatingBar
import com.example.ui.components.CinarPosterCard
import com.example.ui.components.CinarRatingPill
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.SectionHeader
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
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
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.theme.CinarBrightGold
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarCrimson
import com.example.ui.theme.CinarDanger
import com.example.ui.theme.CinarGold
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarRoyalGold
import com.example.ui.theme.CinarRoyalYellow
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary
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
    onOpenExternalUrl: (String, String) -> Unit = { _, _ -> }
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
                            contentDescription = "Back",
                            onClick = onBack,
                            tag = "detail_back_button"
                        )
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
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
                                Brush.linearGradient(listOf(accentPrimary.copy(alpha = 0.50f), accentSecondary.copy(alpha = 0.25f))),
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
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
                                    )
                                )
                        )
                        // Floating vertical glass stack on right (Like, Share, Bookmark)
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GlassCircleIconButton(
                                icon = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFav) CinarDanger else Color.White,
                                onClick = {
                                    if (isFav) onRemoveFromLibrary(item.id)
                                    else onSaveStatus(item, LibraryStatus.FAVORITE)
                                },
                                tag = "detail_favorite_button"
                            )
                            GlassCircleIconButton(
                                icon = Icons.Rounded.Share,
                                contentDescription = "Share",
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "Check out ${item.title} (${item.year}) on CINAR! ★ ${item.rating}")
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share ${item.title}"))
                                }
                            )
                            GlassCircleIconButton(
                                icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = "Watchlist",
                                tint = if (isSaved) CinarBrightGold else Color.White,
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
                        CinarMetaPill("${item.runtimeMinutes}m")
                        CinarMetaPill(item.ageRating)
                        if (displayMatch > 0) {
                            CinarMetaPill("$displayMatch% Match", accent = CinarBrightGold)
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
                        CinarMultiRatingBar(rating = item.rating)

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
                                        color = Color.White.copy(alpha = 0.08f),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.padding(horizontal = 12.dp)
                                        ) {
                                            CinarGlowIcon(Icons.Rounded.Edit, contentDescription = null, tint = CinarPureWhite, iconSize = 15.dp)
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
                                            color = if (isPicked) MaterialTheme.colorScheme.onBackground else Color.White.copy(alpha = 0.06f),
                                            border = BorderStroke(1.dp, if (isPicked) CinarPureWhite else Color.White.copy(alpha = 0.14f)),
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
                                border = BorderStroke(1.dp, CinarRoyalGold.copy(alpha = 0.28f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.VisibilityOff, contentDescription = null, tint = CinarBrightGold, modifier = Modifier.size(18.dp))
                                    Text(
                                        CinarStrings.t("تم إخفاء القصة لمنع الحرق — اضغط لإظهارها", "Synopsis hidden — tap to reveal"),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CinarBrightGold
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = item.synopsis,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.88f)
                            )
                        }
                        if (item.director.isNotBlank() || item.soundtrackNote.isNotBlank()) {
                            Text(
                                text = listOfNotNull(
                                    item.director.takeIf { it.isNotBlank() }?.let { "Director: $it" },
                                    item.country.takeIf { it.isNotBlank() }?.let { "Country: $it" },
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
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = CinarBrightGold, strokeWidth = 2.dp)
                                } else {
                                    Icon(
                                        imageVector = if (insightsData == null) Icons.Rounded.AutoAwesome else Icons.Rounded.Refresh,
                                        contentDescription = "Analyze with AI",
                                        tint = CinarBrightGold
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
                                    Text(
                                        if (insightsData != null) CinarStrings.t("تحليل الذكاء السينمائي", "Smart Cinema DNA")
                                        else CinarStrings.t("تحليل سينار", "Cinema DNA"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = accentPrimary
                                    )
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
                                border = BorderStroke(1.dp, CinarRoyalGold.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("detail_generate_ai_insights_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp), tint = CinarBrightGold)
                                Spacer(Modifier.width(6.dp))
                                Text(CinarStrings.t("تحليل التوافق وملخص المراجعات بالذكاء الاصطناعي", "Generate AI Match & Review Summary"), color = CinarChampagneGold)
                            }
                        }
                    }
                }

                // Quick Smart Actions Row: AI Recap (No Spoiler) + Watch Party
                item {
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
                                    fontWeight = FontWeight.Bold
                                )
                                if (state.sources.isNotEmpty()) {
                                    CinarMetaPill("${state.sources.size}", accent = CinarBrightGold)
                                }
                            }
                            TextButton(onClick = onOpenAddonGuide) {
                                Text(
                                    CinarStrings.t("كيف أضيف مصدر؟", "How to add?"),
                                    color = CinarBrightGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        if (state.isLoadingSources) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = CinarBrightGold, strokeWidth = 2.dp)
                                Text(
                                    CinarStrings.t("جاري البحث عن مصادر البث من الإضافات...", "Searching addons for stream sources..."),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CinarChampagneGold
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
                                                accentPrimary = if (src.isDebridCached) CinarBrightGold else accentPrimary,
                                                accentSecondary = if (src.isDebridCached) accentPrimary else accentSecondary,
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
                                                                if (src.isDebridCached) CinarBrightGold.copy(alpha = 0.16f)
                                                                else accentSecondary.copy(alpha = 0.16f)
                                                            )
                                                            .border(
                                                                1.dp,
                                                                if (src.isDebridCached) CinarBrightGold.copy(alpha = 0.42f) else accentSecondary.copy(alpha = 0.35f),
                                                                RoundedCornerShape(13.dp)
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            Icons.Rounded.PlayArrow,
                                                            contentDescription = null,
                                                            tint = if (src.isDebridCached) CinarBrightGold else accentPrimary,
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
                                                        src.isDebridCached -> CinarMetaPill("Debrid ⚡", accent = CinarBrightGold)
                                                        src.isTorrent -> CinarMetaPill("P2P", accent = CinarCrimson)
                                                        src.ytId != null -> CinarMetaPill("YT", accent = CinarCrimson)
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
                                    color = CinarRoyalGold.copy(alpha = 0.08f),
                                    border = BorderStroke(1.dp, CinarRoyalGold.copy(alpha = 0.25f)),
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
                                            color = CinarBrightGold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        CinarMetaPill(CinarStrings.t("تعلّم", "Learn"), accent = CinarBrightGold)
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
                                    CinarMetaPill("${formatTimeMs(chap.timestampMs)} • ${chap.title}", accent = CinarBrightGold)
                                }
                            }
                        }
                    }
                }

                // Cast Circular Avatars (Image 2 style!)
                if (state.cast.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(CinarStrings.t("طاقم التمثيل", "Cast"))
                            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(state.cast) { actor ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(72.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(58.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.linearGradient(listOf(CinarCrimson.copy(alpha = 0.5f), CinarRoyalGold.copy(alpha = 0.35f)))
                                                )
                                                .border(1.dp, CinarRoyalGold.copy(alpha = 0.3f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(actor.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(actor, style = MaterialTheme.typography.labelSmall, maxLines = 2, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }

                // Seasons & Episodes Guide (Image 4 horizontal episodes vibe!)
                if (state.episodes.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(CinarStrings.t("المواسم والحلقات", "Seasons & Episodes"))
                            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(seasons) { s ->
                                    val active = s == selectedSeason
                                    val interaction = remember { MutableInteractionSource() }
                                    val pillFg = if (active && accentPrimary.luminance() > 0.44f) Color(0xFF140C02) else Color.White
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
                                    CinarLuxuryGlassCard(
                                        onClick = { onPlay(item, ep, null) },
                                        shape = RoundedCornerShape(18.dp),
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.86f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("${ep.number}", fontWeight = FontWeight.Bold, color = CinarBrightGold)
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text(ep.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                                    if (ep.isFiller) CinarMetaPill(CinarStrings.t("حشوة", "Filler"), accent = CinarGold)
                                                }
                                                Text("${ep.durationMinutes}m ${ep.airDate?.let { "• $it" }.orEmpty()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Surface(
                                                onClick = { onToggleEpisodeWatched(item.id, ep.season, ep.number, watched) },
                                                color = Color.Transparent,
                                                shape = CircleShape,
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = if (watched) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                                        contentDescription = "Mark watched",
                                                        tint = if (watched) CinarSuccess else MaterialTheme.colorScheme.onSurfaceVariant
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
                                    Icon(if (revealSpoilers) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp), tint = CinarBrightGold)
                                    Text(if (revealSpoilers) CinarStrings.t("الحرق ظاهر", "Spoilers Shown") else CinarStrings.t("الحرق مخفي", "Spoilers Hidden"), fontSize = 11.sp, color = CinarBrightGold)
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
                                    Text(if (reviewSpoiler) "⚠ Contains Spoilers" else "✓ Spoiler-Free")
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
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = if (isMine) BorderStroke(1.dp, CinarRoyalGold.copy(alpha = 0.4f)) else null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("${rev.authorName} • ★ ${rev.rating}", style = MaterialTheme.typography.labelLarge, color = CinarGold)
                                        if (isMine) {
                                            Row {
                                                IconButton(
                                                    onClick = { editingReview = rev },
                                                    modifier = Modifier.testTag("edit_review_${rev.id}")
                                                ) {
                                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit review", tint = CinarBrightGold, modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(
                                                    onClick = { onDeleteReview(rev.id) },
                                                    modifier = Modifier.testTag("delete_review_${rev.id}")
                                                ) {
                                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete review", tint = CinarDanger, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                    if (rev.containsSpoilers && !revealSpoilers) {
                                        Text(CinarStrings.t("🔒 يحتوي على حرق — اضغط زر إظهار الحرق بالأعلى", "🔒 Spoiler hidden — toggle above to reveal"), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                                    } else {
                                        Text(rev.content, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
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

            // Sticky Bottom Frosted Obsidian Dock
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(listOf(accentPrimary.copy(alpha = 0.42f), Color.White.copy(alpha = 0.08f), accentSecondary.copy(alpha = 0.35f)))
                ),
                shadowElevation = 16.dp,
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
                        contentDescription = "Lists, rating & notes",
                        tint = if (libraryEntry?.customListId != null || libraryEntry?.journalNote?.isNotBlank() == true) CinarGold else Color.White,
                        onClick = { showMetaDialog = true },
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        tag = "detail_meta_editor_button"
                    )
                    GlassCircleIconButton(
                        icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Save to library",
                        tint = if (isSaved) CinarBrightGold else Color.White,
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
                    Text("★ ${String.format("%.1f", editedRating)}", color = CinarGold, fontWeight = FontWeight.Bold)
                    Slider(value = editedRating, onValueChange = { editedRating = it }, valueRange = 1f..10f)
                    OutlinedTextField(
                        value = editedText,
                        onValueChange = { editedText = it },
                        label = { Text(CinarStrings.t("المراجعة", "Review")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(onClick = { editedSpoiler = !editedSpoiler }) {
                        Text(if (editedSpoiler) "⚠ Contains Spoilers" else "✓ Spoiler-Free")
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
