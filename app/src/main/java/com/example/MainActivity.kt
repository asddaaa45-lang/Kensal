package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.BackgroundTheme
import com.example.core.CinarStrings
import com.example.core.LibraryStatus
import com.example.core.LocalIsArabic
import com.example.core.configureAppCheck
import com.example.ui.CinarViewModel
import com.example.ui.components.CinarArtworkImage
import com.example.ui.components.CinarGlowIcon
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarNoSourceSheet
import com.example.ui.components.CinarRatingPill
import com.example.ui.components.CinarSpotlightOverlay
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.screens.CinarAddonGuideScreen
import com.example.ui.screens.CinarAddonHubScreen
import com.example.ui.screens.CinarAiScreen
import com.example.ui.screens.CinarAppearanceStudioScreen
import com.example.ui.screens.CinarDetailScreen
import com.example.ui.screens.CinarDiscoverScreen
import com.example.ui.screens.CinarHomeScreen
import com.example.ui.screens.CinarImportCenterScreen
import com.example.ui.screens.CinarLanguageInfoScreen
import com.example.ui.screens.CinarLibraryScreen
import com.example.ui.screens.CinarMoodScreen
import com.example.ui.screens.CinarOnboardingScreen
import com.example.ui.screens.CinarPlayerScreen
import com.example.ui.screens.CinarPosterLabScreen
import com.example.ui.screens.CinarProfilesScreen
import com.example.ui.screens.CinarSearchScreen
import com.example.ui.screens.CinarSettingsScreen
import com.example.ui.screens.CinarSetupCodeScreen
import com.example.ui.screens.CinarSubtitleStudioScreen
import com.example.ui.screens.CinarWatchRoomScreen
import com.example.ui.theme.CINARTheme
import com.example.ui.theme.CinarBrightGold
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarCrimson
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarRoyalGold
import com.example.ui.theme.CinarRoyalYellow
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary
import com.example.ui.theme.LocalCinarDisplaySettings
import com.example.ui.theme.LocalCinarIconGlowCrimson
import com.example.ui.theme.LocalCinarIconGlowYellow
import com.example.ui.theme.LocalCinarReducedMotion
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Mandatory App Check init with launch intent BEFORE Compose UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        // STEP 2: Full-bleed edge-to-edge display
        enableEdgeToEdge()

        setContent {
            val vm: CinarViewModel = viewModel()
            val settings by vm.settings.collectAsStateWithLifecycle()

            CompositionLocalProvider(
                LocalIsArabic provides settings.isArabic,
                LocalLayoutDirection provides if (settings.isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
            ) {
                CINARTheme(
                    darkTheme = settings.darkTheme,
                    themePreset = settings.themePreset,
                    accessibilityMode = settings.accessibilityMode,
                    reducedMotion = settings.reducedMotion,
                    displaySettings = settings.displaySettings,
                    posterStyleSettings = settings.posterSettings
                ) {
                    CinarAppRoot(vm = vm)
                }
            }
        }
    }
}

private enum class MainTab(val route: String, val labelAr: String, val labelEn: String, val icon: ImageVector) {
    HOME("home", "الرئيسية", "Home", Icons.Rounded.Home),
    MOOD("mood", "مزاجك", "Mood", Icons.Rounded.AutoAwesome),
    SEARCH("search", "بحث", "Search", Icons.Rounded.Search),
    LIBRARY("library", "مكتبتي", "Library", Icons.Rounded.Bookmark),
    SETTINGS("settings", "الإعدادات", "Settings", Icons.Rounded.Settings)
}

private sealed interface OverlayRoute {
    data object None : OverlayRoute
    data object Detail : OverlayRoute
    data object Profiles : OverlayRoute
    data class AiStudio(val mode: String = "ask") : OverlayRoute
    data object AddonHub : OverlayRoute
    data object AddonGuide : OverlayRoute
    data object SubtitleStudio : OverlayRoute
    data class WatchRoom(val roomId: String) : OverlayRoute
    data object PosterLab : OverlayRoute
    data object AppearanceStudio : OverlayRoute
    data object SetupCode : OverlayRoute
    data object ImportCenter : OverlayRoute
    data object LanguageInfo : OverlayRoute
    data class DiscoverFull(val initialSubTab: String = "explore") : OverlayRoute
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CinarAppRoot(vm: CinarViewModel) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    val profiles by vm.profiles.collectAsStateWithLifecycle()
    val activeProfile = remember(profiles, settings.activeProfileId) {
        profiles.firstOrNull { it.id == settings.activeProfileId } ?: profiles.firstOrNull()
    }
    val homeState by vm.homeState.collectAsStateWithLifecycle()
    val detailState by vm.detailState.collectAsStateWithLifecycle()
    val libraryItems by vm.libraryItems.collectAsStateWithLifecycle()
    val customLists by vm.customLists.collectAsStateWithLifecycle()
    val watchProgress by vm.watchProgress.collectAsStateWithLifecycle()
    val episodeProgress by vm.episodeProgress.collectAsStateWithLifecycle()
    val bookmarks by vm.allBookmarks.collectAsStateWithLifecycle()
    val addons by vm.addons.collectAsStateWithLifecycle()
    val reminders by vm.reminders.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val searchResults by vm.searchResults.collectAsStateWithLifecycle()
    val searchHistory by vm.searchHistory.collectAsStateWithLifecycle()
    val selectedMood by vm.selectedMood.collectAsStateWithLifecycle()
    val quickPreviewItem by vm.quickPreviewItem.collectAsStateWithLifecycle()
    val playerSession by vm.playerSession.collectAsStateWithLifecycle()
    val availableSubtitles by vm.availableSubtitles.collectAsStateWithLifecycle()
    val primarySubtitle by vm.primarySubtitle.collectAsStateWithLifecycle()
    val secondarySubtitle by vm.secondarySubtitle.collectAsStateWithLifecycle()
    val subtitleReport by vm.lastSubtitleReport.collectAsStateWithLifecycle()
    val syncProfiles by vm.subtitleSyncProfiles.collectAsStateWithLifecycle()
    val aiMessages by vm.aiChatMessages.collectAsStateWithLifecycle()
    val aiStreamState by vm.aiStreamingState.collectAsStateWithLifecycle()
    val blindPickState by vm.blindPickState.collectAsStateWithLifecycle()
    val quizState by vm.quizState.collectAsStateWithLifecycle()
    val addonInspectionState by vm.addonInspectionState.collectAsStateWithLifecycle()
    val networkHealth by vm.networkHealth.collectAsStateWithLifecycle()
    val firebaseUser by vm.firebaseUser.collectAsStateWithLifecycle()
    val watchRooms by vm.watchRooms.collectAsStateWithLifecycle()
    val publicReviews by vm.publicReviews.collectAsStateWithLifecycle()
    val activeRoom by vm.activeRoom.collectAsStateWithLifecycle()
    val roomMessages by vm.roomMessages.collectAsStateWithLifecycle()
    val detailInsightsState by vm.detailInsightsState.collectAsStateWithLifecycle()
    val noSourceAlert by vm.noSourceAlert.collectAsStateWithLifecycle()
    val blindPickMedia by vm.blindPickMedia.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()
    val realAvatars by vm.realAvatars.collectAsStateWithLifecycle()
    val realAvatarsLoading by vm.realAvatarsLoading.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var overlay by remember { mutableStateOf<OverlayRoute>(OverlayRoute.None) }
    var onboardingDismissedThisSession by remember { mutableStateOf(false) }
    var profilesLoaded by remember { mutableStateOf(false) }
    var showSpotlight by remember { mutableStateOf(false) }
    var showSplash by remember { mutableStateOf(settings.displaySettings.openingAnimationEnabled && !settings.reducedMotion) }

    LaunchedEffect(Unit) {
        if (showSplash) {
            delay(1050)
            showSplash = false
        }
    }

    LaunchedEffect(profiles) {
        delay(220)
        profilesLoaded = true
    }

    LaunchedEffect(settings.onboardingCompleted, settings.spotlightCompleted, showSplash) {
        if (settings.onboardingCompleted && !settings.spotlightCompleted && !showSplash) {
            showSpotlight = true
        }
    }

    if ((!settings.onboardingCompleted || (profilesLoaded && profiles.isEmpty())) && !onboardingDismissedThisSession) {
        CinarOnboardingScreen(
            initialArabic = settings.isArabic,
            initialGoal = settings.watchGoalMonthly,
            realAvatars = realAvatars,
            realAvatarsLoading = realAvatarsLoading,
            onLoadRealAvatars = { cat, q -> vm.loadRealAvatars(cat, q) },
            onLanguageChange = { vm.setArabic(it) },
            onFinishSelfProfile = { name, user, bio, avatarRes, photoUri, remoteUrl, pin, kids, genres, isAr, goal ->
                onboardingDismissedThisSession = true
                vm.completeSelfProfileAndOnboarding(
                    displayName = name,
                    username = user,
                    bio = bio,
                    avatarResName = avatarRes,
                    pickedPhotoUri = photoUri,
                    avatarRemoteUrl = remoteUrl,
                    pinCode = pin,
                    isKidsMode = kids,
                    genres = genres,
                    isArabic = isAr,
                    monthlyGoal = goal
                )
                showSpotlight = true
            }
        )
        return
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearToast()
        }
    }

    playerSession?.let { activeSession ->
        CinarPlayerScreen(
            session = activeSession,
            playerSettings = settings.playerSettings,
            subtitleSettings = settings.subtitleSettings,
            availableSubtitles = availableSubtitles,
            primarySubtitle = primarySubtitle,
            secondarySubtitle = secondarySubtitle,
            subtitleEngine = vm.subtitleEngine,
            onBack = { vm.closePlayer() },
            onSaveProgress = { pos, dur, srcName, srcUrl, spd ->
                vm.saveWatchProgress(
                    activeSession.item,
                    pos,
                    dur,
                    activeSession.episode?.season ?: 1,
                    activeSession.episode?.number ?: 1,
                    srcName,
                    srcUrl,
                    spd
                )
            },
            onAddBookmark = { ts, label -> vm.addSceneBookmark(activeSession.item, ts, label) },
            onSelectPrimarySub = { vm.selectPrimarySubtitle(it) },
            onSelectSecondarySub = { vm.selectSecondarySubtitle(it) },
            onOffsetChange = { delta, abs -> vm.updateSubtitleOffsetAndRemember(delta, abs) },
            onToggleDualSub = { enabled -> vm.updateSubtitleSettings { it.copy(dualSubEnabled = enabled) } },
            onOpenSubtitleStudio = {
                vm.closePlayer()
                overlay = OverlayRoute.SubtitleStudio
            },
            onPlayEpisode = { nextEp ->
                vm.preparePlayer(activeSession.item, nextEp, null)
            },
            onOpenExternalPlayer = { url, title ->
                vm.openExternalPlayer(context, url, title, settings.playerSettings.externalPlayer)
            }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail && overlay is OverlayRoute.None) {
                    FloatingCinarBottomBar(
                        currentTab = currentTab,
                        onSelectTab = { currentTab = it }
                    )
                }
            }
        ) { _ ->
            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail && overlay is OverlayRoute.None) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                    ) {
                        Spacer(Modifier.height(24.dp))
                        MainTab.entries.forEach { tab ->
                            NavigationRailItem(
                                selected = currentTab == tab,
                                onClick = { currentTab = tab },
                                icon = { Icon(tab.icon, contentDescription = tab.labelEn) },
                                label = { Text(CinarStrings.t(tab.labelAr, tab.labelEn)) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    AnimatedContent(
                        targetState = overlay,
                        transitionSpec = {
                            if (settings.reducedMotion) {
                                fadeIn(tween(120)) togetherWith fadeOut(tween(100))
                            } else {
                                (fadeIn(tween(240)) + slideInVertically(tween(260)) { it / 28 } + scaleIn(tween(260), initialScale = 0.985f)) togetherWith
                                    fadeOut(tween(180))
                            }
                        },
                        label = "overlay_transition"
                    ) { activeOverlay ->
                        when (activeOverlay) {
                        is OverlayRoute.Profiles -> {
                            CinarProfilesScreen(
                                profiles = profiles,
                                activeProfileId = activeProfile?.id ?: settings.activeProfileId,
                                realAvatars = realAvatars,
                                realAvatarsLoading = realAvatarsLoading,
                                onLoadRealAvatars = { cat, q -> vm.loadRealAvatars(cat, q) },
                                canDismiss = true,
                                onBack = { overlay = OverlayRoute.None },
                                onSelectProfile = { profile ->
                                    vm.switchProfile(profile)
                                    overlay = OverlayRoute.None
                                },
                                onSaveProfile = { existingId, name, user, bio, res, uri, remoteUrl, pin, kids, genres, goal ->
                                    vm.saveProfile(existingId, name, user, bio, res, uri, remoteUrl, pin, kids, genres, goal)
                                },
                                onDeleteProfile = { vm.deleteProfile(it) }
                            )
                        }

                        is OverlayRoute.Detail -> {
                            val currentItem = detailState.item
                            CinarDetailScreen(
                                state = detailState,
                                libraryEntry = libraryItems.firstOrNull { it.mediaId == currentItem?.id },
                                customLists = customLists,
                                progress = watchProgress.firstOrNull { it.mediaId == currentItem?.id },
                                episodeProgress = episodeProgress,
                                reviews = publicReviews,
                                aiInsightsState = detailInsightsState,
                                currentUserId = firebaseUser?.uid,
                                spoilerFilterEnabled = settings.featureFlags.enableSpoilerFilter,
                                isSignedIn = firebaseUser != null,
                                addonsCount = addons.size,
                                hideSynopsisSpoiler = settings.displaySettings.hideSynopsisSpoiler,
                                externalPlayerChoice = settings.playerSettings.externalPlayer,
                                onOpenAddonGuide = { overlay = OverlayRoute.AddonGuide },
                                onOpenExternalUrl = { url, title ->
                                    vm.openExternalPlayer(context, url, title, settings.playerSettings.externalPlayer)
                                },
                                onBack = {
                                    if (!vm.popDetail()) {
                                        overlay = OverlayRoute.None
                                    }
                                },
                                onPlay = { item, ep, src -> vm.preparePlayer(item, ep, src) },
                                onSaveStatus = { item, status -> vm.saveToLibrary(item, status) },
                                onSaveLibraryMeta = { item, status, listId, myRating, note ->
                                    vm.saveToLibrary(item, status, listId, myRating, note)
                                },
                                onRemoveFromLibrary = { vm.removeFromLibrary(it) },
                                onToggleEpisodeWatched = { id, s, e, w -> vm.toggleEpisodeWatched(id, s, e, w) },
                                onSimilarClick = { sim -> vm.openDetails(sim, pushToStack = true) },
                                onLoadAiInsights = { item, force -> vm.generateAiDetailInsights(item, force) },
                                onAskAiRecap = { item ->
                                    overlay = OverlayRoute.AiStudio("ask")
                                    vm.sendAiPrompt("Give me a smart, spoiler-free recap and viewing tips for: ${item.title} (${item.year})", "CINAR RECAP")
                                },
                                onCreateWatchRoom = { name, item ->
                                    vm.createWatchRoom(name, item) { code ->
                                        overlay = OverlayRoute.WatchRoom(code)
                                    }
                                },
                                onPostReview = { item, rating, content, spoiler -> vm.postCommunityReview(item, rating, content, spoiler) },
                                onUpdateReview = { revId, rating, content, spoiler -> vm.updateCommunityReview(revId, rating, content, spoiler) },
                                onDeleteReview = { revId -> vm.deleteCommunityReview(revId) }
                            )
                        }

                        is OverlayRoute.WatchRoom -> {
                            CinarWatchRoomScreen(
                                room = activeRoom,
                                roomId = activeOverlay.roomId,
                                messages = roomMessages,
                                currentUserId = firebaseUser?.uid,
                                onBack = {
                                    vm.closeWatchRoom()
                                    overlay = OverlayRoute.None
                                },
                                onSendMessage = { vm.sendRoomChatMessage(it) },
                                onUpdatePlayback = { playing, pos -> vm.updateActiveRoomPlayback(playing, pos) },
                                onEndRoom = { vm.endActiveWatchRoom() }
                            )
                        }

                        is OverlayRoute.AiStudio -> {
                            CinarAiScreen(
                                initialMode = activeOverlay.mode,
                                chatMessages = aiMessages,
                                streamingState = aiStreamState,
                                blindPickState = blindPickState,
                                quizState = quizState,
                                blindPickMedia = blindPickMedia,
                                onItemClick = { item -> vm.openDetails(item); overlay = OverlayRoute.Detail },
                                onBack = { overlay = OverlayRoute.None },
                                onSendPrompt = { p, m -> vm.sendAiPrompt(p, m) },
                                onRequestBlindPick = { vm.requestBlindPick(it) },
                                onRequestQuiz = { vm.requestQuizQuestion(it) },
                                onClearChat = { vm.clearAiChat() }
                            )
                        }

                        is OverlayRoute.AddonHub -> {
                            CinarAddonHubScreen(
                                addons = addons,
                                inspectionState = addonInspectionState,
                                onBack = { overlay = OverlayRoute.None },
                                onOpenGuide = { overlay = OverlayRoute.AddonGuide },
                                onInspectUrl = { vm.inspectAddonUrl(it) },
                                onInstallInspected = { vm.installInspectedAddon(it) },
                                onToggleEnabled = { vm.toggleAddonEnabled(it) },
                                onDelete = { vm.deleteAddon(it) },
                                onMovePriority = { a, up -> vm.moveAddonPriority(a, up) },
                                onTestHealth = { vm.testAddonHealth(it) },
                                onRefreshAll = { vm.refreshAllAddons() }
                            )
                        }

                        is OverlayRoute.AddonGuide -> {
                            CinarAddonGuideScreen(
                                inspectionState = addonInspectionState,
                                onInspectUrl = { vm.inspectAddonUrl(it) },
                                onInstallInspected = { vm.installInspectedAddon(it) },
                                onBack = { overlay = OverlayRoute.AddonHub },
                                onFinish = { overlay = OverlayRoute.AddonHub }
                            )
                        }

                        is OverlayRoute.SubtitleStudio -> {
                            CinarSubtitleStudioScreen(
                                settings = settings.subtitleSettings,
                                activeTrack = primarySubtitle,
                                report = subtitleReport,
                                syncProfiles = syncProfiles,
                                onBack = { overlay = OverlayRoute.None },
                                onLoadFileUri = { uri, name -> vm.loadExternalSubtitleUri(context, uri, name) },
                                onUpdateSettings = { vm.updateSubtitleSettings(it) },
                                onOffsetChange = { delta, abs -> vm.updateSubtitleOffsetAndRemember(delta, abs) },
                                onEditCueLine = { idx, text -> vm.updateSubtitleLine(idx, text) },
                                onConvertFormat = { fmt -> vm.convertActiveSubtitleTo(fmt) },
                                onAskSubtitleAi = { msg ->
                                    overlay = OverlayRoute.AiStudio("subtitle")
                                    vm.sendAiPrompt(msg, "SUBTITLE AI")
                                }
                            )
                        }

                        is OverlayRoute.PosterLab -> {
                            val previewSample = remember(homeState.popularMovies, homeState.trendingShows, homeState.heroItems) {
                                (homeState.popularMovies + homeState.trendingShows + homeState.heroItems)
                                    .distinctBy { it.id }
                                    .take(6)
                            }
                            CinarPosterLabScreen(
                                settings = settings.posterSettings,
                                previewItems = previewSample,
                                onUpdate = { vm.updatePosterSettings(it) },
                                onBack = { overlay = OverlayRoute.None }
                            )
                        }

                        is OverlayRoute.AppearanceStudio -> {
                            CinarAppearanceStudioScreen(
                                displaySettings = settings.displaySettings,
                                onUpdate = { vm.updateDisplaySettings(it) },
                                onImportCustomFont = { uri -> vm.importCustomFontUri(context, uri) },
                                onBack = { overlay = OverlayRoute.None }
                            )
                        }

                        is OverlayRoute.SetupCode -> {
                            val generated = remember(settings) { vm.exportSetupCode() }
                            CinarSetupCodeScreen(
                                generatedCode = generated,
                                onImportCode = { vm.importSetupCode(it) },
                                onBack = { overlay = OverlayRoute.None }
                            )
                        }

                        is OverlayRoute.ImportCenter -> {
                            CinarImportCenterScreen(
                                onImportCsvUri = { uri, source -> vm.importCsvWatchlist(context, uri, source) },
                                onExportJsonBackup = {
                                    val json = vm.exportLibraryBackupJson()
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/json"
                                        putExtra(Intent.EXTRA_TEXT, json)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "CINAR Backup JSON"))
                                },
                                onOpenAddonGuide = { overlay = OverlayRoute.AddonGuide },
                                onBack = { overlay = OverlayRoute.None }
                            )
                        }

                        is OverlayRoute.LanguageInfo -> {
                            CinarLanguageInfoScreen(
                                isArabic = settings.isArabic,
                                displaySettings = settings.displaySettings,
                                hasActiveTmdb = homeState.isTmdbActive,
                                onSetArabic = { vm.setArabic(it) },
                                onUpdateDisplay = { vm.updateDisplaySettings(it) },
                                onSaveCustomTmdbKey = { vm.saveCustomTmdbKey(it) },
                                onBack = { overlay = OverlayRoute.None }
                            )
                        }

                        is OverlayRoute.DiscoverFull -> {
                            BackHandler { overlay = OverlayRoute.None }
                            Box(modifier = Modifier.fillMaxSize()) {
                                CinarDiscoverScreen(
                                    homeState = homeState,
                                    selectedMood = selectedMood,
                                    reminders = reminders,
                                    watchRooms = watchRooms,
                                    isSignedIn = firebaseUser != null,
                                    initialSubTab = activeOverlay.initialSubTab,
                                    onSelectMood = { vm.selectMood(it) },
                                    onItemClick = { item -> vm.openDetails(item); overlay = OverlayRoute.Detail },
                                    onSwipeLike = { item, st -> vm.saveToLibrary(item, st) },
                                    onToggleReminder = { vm.toggleReminder(it) },
                                    onJoinRoom = { code ->
                                        vm.joinWatchRoom(code) { joinedCode ->
                                            overlay = OverlayRoute.WatchRoom(joinedCode)
                                        }
                                    },
                                    onOpenRoom = { roomId ->
                                        vm.openWatchRoom(roomId)
                                        overlay = OverlayRoute.WatchRoom(roomId)
                                    },
                                    onOpenAiStudio = { mode -> overlay = OverlayRoute.AiStudio(mode) }
                                )
                                Box(
                                    modifier = Modifier
                                        .statusBarsPadding()
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                        .align(Alignment.TopStart)
                                ) {
                                    GlassCircleIconButton(
                                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back",
                                        onClick = { overlay = OverlayRoute.None }
                                    )
                                }
                            }
                        }

                        is OverlayRoute.None -> AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                if (settings.reducedMotion) {
                                    fadeIn(tween(100)) togetherWith fadeOut(tween(90))
                                } else {
                                    (fadeIn(tween(220)) + scaleIn(tween(220), initialScale = 0.99f)) togetherWith fadeOut(tween(160))
                                }
                            },
                            label = "tab_transition"
                        ) { activeTab ->
                            when (activeTab) {
                                MainTab.HOME -> CinarHomeScreen(
                                state = homeState,
                                watchProgress = watchProgress,
                                homeSectionOrder = settings.homeSectionOrder,
                                enableAi = settings.featureFlags.enableAiFeatures,
                                addonsCount = addons.size,
                                activeProfile = activeProfile,
                                profileName = activeProfile?.displayName ?: settings.profileName,
                                onOpenProfiles = { overlay = OverlayRoute.Profiles },
                                onOpenAddonGuide = { overlay = OverlayRoute.AddonGuide },
                                onItemClick = { item -> vm.openDetails(item); overlay = OverlayRoute.Detail },
                                onItemLongClick = { item -> vm.openQuickPreview(item) },
                                onPlayNow = { item -> vm.preparePlayer(item) },
                                onAddWatchlist = { item, status -> vm.saveToLibrary(item, status) },
                                onPersonClick = { person ->
                                    vm.openPersonWorks(person)
                                    currentTab = MainTab.SEARCH
                                },
                                onStudioClick = { studio ->
                                    vm.openStudioWorks(studio)
                                    currentTab = MainTab.SEARCH
                                },
                                onOpenAiHub = { overlay = OverlayRoute.AiStudio("ask") },
                                onOpenCommandCenter = { currentTab = MainTab.SETTINGS },
                                onOpenNotifications = { overlay = OverlayRoute.DiscoverFull("calendar") },
                                onOpenSwipe = { overlay = OverlayRoute.DiscoverFull("swipe") },
                                onOpenCalendar = { overlay = OverlayRoute.DiscoverFull("calendar") },
                                onRetry = { vm.loadCatalog() }
                            )

                            MainTab.MOOD -> CinarMoodScreen(
                                homeState = homeState,
                                selectedMood = selectedMood,
                                onSelectMood = { vm.selectMood(it) },
                                onItemClick = { item -> vm.openDetails(item); overlay = OverlayRoute.Detail },
                                onItemLongClick = { item -> vm.openQuickPreview(item) },
                                onOpenAiStudio = { mode -> overlay = OverlayRoute.AiStudio(mode) },
                                onOpenDiscoverClassic = { overlay = OverlayRoute.DiscoverFull("explore") }
                            )

                            MainTab.SEARCH -> {
                                val trendingSuggestions = remember(homeState.popularMovies, homeState.trendingShows, homeState.topAnime) {
                                    (homeState.popularMovies + homeState.trendingShows + homeState.topAnime)
                                        .distinctBy { it.id }
                                        .take(12)
                                }
                                CinarSearchScreen(
                                    query = searchQuery,
                                    resultsState = searchResults,
                                    history = searchHistory,
                                    trendingSuggestions = trendingSuggestions,
                                    onQueryChange = { vm.updateSearchQuery(it) },
                                    onSearch = { vm.performSearch(it) },
                                    onClearHistory = { vm.clearSearchHistory() },
                                    onItemClick = { item -> vm.openDetails(item); overlay = OverlayRoute.Detail },
                                    onOpenSceneFinder = { overlay = OverlayRoute.AiStudio("scene") }
                                )
                            }

                            MainTab.LIBRARY -> CinarLibraryScreen(
                                items = libraryItems,
                                customLists = customLists,
                                bookmarks = bookmarks,
                                watchGoalMonthly = settings.watchGoalMonthly,
                                onItemOpen = { item -> vm.openDetails(item); overlay = OverlayRoute.Detail },
                                onRemoveItem = { vm.removeFromLibrary(it) },
                                onUpdateItemMeta = { entity, listId, myRating, note, status ->
                                    vm.updateLibraryItemMeta(entity, listId, myRating, note, status)
                                },
                                onCreateList = { name, desc -> vm.createCustomList(name, desc) },
                                onDeleteList = { vm.deleteCustomList(it) },
                                onDeleteBookmark = { vm.deleteBookmark(it) },
                                onCleanDuplicates = { vm.cleanLibraryDuplicates() },
                                onExportBackupJson = { vm.exportLibraryBackupJson() },
                                onOpenDiscover = { currentTab = MainTab.MOOD }
                            )

                            MainTab.SETTINGS -> CinarSettingsScreen(
                                settings = settings,
                                activeProfile = activeProfile,
                                profilesCount = profiles.size,
                                addonsCount = addons.size,
                                libraryCount = libraryItems.size,
                                networkHealth = networkHealth,
                                onSetDarkTheme = { vm.setDarkTheme(it) },
                                onSetArabic = { vm.setArabic(it) },
                                onSetThemePreset = { vm.setThemePreset(it) },
                                onSetAccessibility = { vm.setAccessibility(it) },
                                onSetReducedMotion = { vm.setReducedMotion(it) },
                                onSetWatchGoal = { vm.setWatchGoal(it) },
                                onSetHomeOrder = { vm.setHomeOrder(it) },
                                onUpdatePlayer = { vm.updatePlayerSettings(it) },
                                onUpdateFlags = { vm.updateFeatureFlags(it) },
                                onUpdateDisplay = { vm.updateDisplaySettings(it) },
                                onUpdatePoster = { vm.updatePosterSettings(it) },
                                onOpenProfiles = { overlay = OverlayRoute.Profiles },
                                onOpenAddonHub = { overlay = OverlayRoute.AddonHub },
                                onOpenAddonGuide = { overlay = OverlayRoute.AddonGuide },
                                onOpenSubtitleStudio = { overlay = OverlayRoute.SubtitleStudio },
                                onOpenAiStudio = { overlay = OverlayRoute.AiStudio("ask") },
                                onOpenPosterLab = { overlay = OverlayRoute.PosterLab },
                                onOpenAppearanceStudio = { overlay = OverlayRoute.AppearanceStudio },
                                onOpenSetupCode = { overlay = OverlayRoute.SetupCode },
                                onOpenImportCenter = { overlay = OverlayRoute.ImportCenter },
                                onOpenLanguageInfo = { overlay = OverlayRoute.LanguageInfo },
                                onReplaySpotlight = { showSpotlight = true },
                                onRunNetworkTest = { vm.runNetworkDiagnostics() },
                                onClearCache = { vm.clearCache() },
                                onClearSearchHistory = { vm.clearSearchHistory() },
                                onFactoryReset = { vm.factoryReset() }
                            )
                            }
                        }
                        }
                    }
                }
            }
        }

        quickPreviewItem?.let { preview ->
            val accentPrimary = LocalCinarAccentPrimary.current
            ModalBottomSheet(
                onDismissRequest = { vm.dismissQuickPreview() },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        CinarArtworkImage(
                            item = preview,
                            preferBackdrop = false,
                            contentDescription = preview.title,
                            modifier = Modifier
                                .size(width = 80.dp, height = 116.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, accentPrimary.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(preview.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                CinarRatingPill(preview.rating)
                                CinarMetaPill(preview.year.toString(), accent = CinarChampagneGold)
                            }
                            Text(preview.synopsis, maxLines = 3, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        CinarGradientButton(
                            text = CinarStrings.t("شاهد الآن", "Watch Now"),
                            onClick = { vm.dismissQuickPreview(); vm.preparePlayer(preview) },
                            modifier = Modifier.weight(1f)
                        )
                        val detailInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                vm.dismissQuickPreview()
                                vm.openDetails(preview)
                                overlay = OverlayRoute.Detail
                            },
                            interactionSource = detailInteraction,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.42f)),
                            modifier = Modifier.height(50.dp).cinarPressScale(detailInteraction, 0.96f)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 18.dp)) {
                                Text(CinarStrings.t("التفاصيل", "Details"), fontWeight = FontWeight.Bold, color = CinarChampagneGold)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                vm.saveToLibrary(preview, LibraryStatus.WATCHLIST)
                                vm.dismissQuickPreview()
                            },
                            border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.30f)),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp), tint = CinarBrightGold)
                            Spacer(Modifier.size(6.dp))
                            Text(CinarStrings.t("للمشاهدة لاحقاً", "Watchlist"), fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                vm.saveToLibrary(preview, LibraryStatus.FAVORITE)
                                vm.dismissQuickPreview()
                            },
                            border = BorderStroke(1.dp, CinarCrimson.copy(alpha = 0.38f)),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(16.dp), tint = CinarCrimson)
                            Spacer(Modifier.size(6.dp))
                            Text(CinarStrings.t("المفضلة", "Favorite"), fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }

        // Honest No-Source Guide Sheet (teaches user how to add Stremio / Nuvio addons)
        noSourceAlert?.let { alert ->
            CinarNoSourceSheet(
                item = alert.item,
                addonsCount = addons.size,
                externalSources = alert.externalSources,
                onDismiss = { vm.dismissNoSourceAlert() },
                onOpenAddonGuide = {
                    vm.dismissNoSourceAlert()
                    overlay = OverlayRoute.AddonGuide
                },
                onOpenAddonHub = {
                    vm.dismissNoSourceAlert()
                    overlay = OverlayRoute.AddonHub
                },
                onOpenExternalSource = { src ->
                    vm.dismissNoSourceAlert()
                    val url = src.externalUrl ?: src.ytId?.let { "https://www.youtube.com/watch?v=$it" } ?: src.url
                    vm.openExternalPlayer(context, url, alert.item.title, settings.playerSettings.externalPlayer)
                }
            )
        }

        // Interactive Replayable Spotlight Walkthrough Overlay
        if (showSpotlight && !showSplash) {
            CinarSpotlightOverlay(
                onOpenAddonGuide = {
                    showSpotlight = false
                    vm.setSpotlightCompleted(true)
                    overlay = OverlayRoute.AddonGuide
                },
                onDismiss = {
                    showSpotlight = false
                    vm.setSpotlightCompleted(true)
                }
            )
        }

        // Luxury Obsidian Opening Reveal (skippable on tap)
        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(420))
        ) {
            val splashCrimson = LocalCinarIconGlowCrimson.current
            val splashYellow = LocalCinarIconGlowYellow.current
            var emblemEntered by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) { emblemEntered = true }
            val emblemScale by animateFloatAsState(
                targetValue = if (emblemEntered) 1f else 0.84f,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
                label = "splash_scale"
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                splashCrimson.copy(alpha = 0.16f),
                                splashYellow.copy(alpha = 0.08f),
                                Color.Transparent
                            ),
                            radius = 760f
                        )
                    )
                    .clickable { showSplash = false },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.scale(emblemScale),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(86.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0B0B0F))
                            .border(
                                2.dp,
                                Brush.sweepGradient(listOf(CinarPureWhite, splashYellow, splashCrimson, CinarPureWhite)),
                                CircleShape
                            )
                            .cinarShimmerSweep(alpha = 0.18f, durationMillis = 1600),
                        contentAlignment = Alignment.Center
                    ) {
                        CinarGlowIcon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = CinarPureWhite,
                            iconSize = 38.dp
                        )
                    }
                    Text(
                        text = "CINAR",
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 8.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "سينار • السينما بالأبيض والأسود",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Monochrome Noir Floating Pill Navigation Bar with subtle Crimson & Royal Yellow icon glow.
 */
@Composable
private fun FloatingCinarBottomBar(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val reducedMotion = LocalCinarReducedMotion.current
    val display = LocalCinarDisplaySettings.current
    val isNoir = display.backgroundTheme == BackgroundTheme.MONOCHROME_NOIR
    val activeMidLuminance = lerp(accentSecondary, accentPrimary, 0.5f).luminance()
    val activeForeground = if (isNoir) MaterialTheme.colorScheme.background else if (activeMidLuminance > 0.44f) Color(0xFF0A0A0D) else Color.White

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = if (isNoir) MaterialTheme.colorScheme.surface.copy(alpha = 0.96f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            border = BorderStroke(
                1.dp,
                if (isNoir) Color.White.copy(alpha = 0.16f) else accentPrimary.copy(alpha = 0.36f)
            ),
            shadowElevation = 20.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.04f), Color.Transparent)))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    val activeBrush = if (isNoir) {
                        Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.onBackground, MaterialTheme.colorScheme.onBackground))
                    } else {
                        Brush.horizontalGradient(listOf(accentSecondary, accentPrimary))
                    }
                    val interaction = remember { MutableInteractionSource() }
                    val pillScale by animateFloatAsState(
                        targetValue = if (selected && !reducedMotion) 1.03f else 0.97f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                        label = "nav_pill_scale"
                    )
                    val horizontalPad by animateDpAsState(
                        targetValue = if (selected) 14.dp else 10.dp,
                        animationSpec = tween(if (reducedMotion) 80 else 220),
                        label = "nav_pad"
                    )
                    val itemTint by animateColorAsState(
                        targetValue = if (selected) activeForeground else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(if (reducedMotion) 80 else 220),
                        label = "nav_tint"
                    )

                    Box(
                        modifier = Modifier
                            .scale(pillScale)
                            .cinarPressScale(interaction, 0.93f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .then(
                                if (selected) Modifier
                                    .background(activeBrush)
                                    .border(0.8.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                                else Modifier
                            )
                            .clickable(interactionSource = interaction, indication = null) { onSelectTab(tab) }
                            .padding(horizontal = horizontalPad)
                            .testTag("nav_tab_${tab.route}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (selected) {
                                CinarGlowIcon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.labelEn,
                                    tint = itemTint,
                                    iconSize = 21.dp
                                )
                            } else {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.labelEn,
                                    tint = itemTint,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Text(
                                text = CinarStrings.t(tab.labelAr, tab.labelEn),
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                color = itemTint,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
