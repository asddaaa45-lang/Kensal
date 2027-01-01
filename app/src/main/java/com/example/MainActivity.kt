package com.example

import android.app.PictureInPictureParams
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Rational
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import kotlin.math.cos
import com.example.core.BackgroundTheme
import com.example.core.CinarStrings
import com.example.core.LibraryStatus
import com.example.core.LocalIsArabic
import com.example.core.LocalIsInPipMode
import com.example.core.configureAppCheck
import com.example.data.local.UserProfileEntity
import com.example.ui.CinarViewModel
import com.example.ui.components.CinarArtworkImage
import com.example.ui.components.CinarCrestLogo
import com.example.ui.components.CinarGlowIcon
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarNoSourceSheet
import com.example.ui.components.CinarP2pConsentDialog
import com.example.ui.components.CinarProfileAvatar
import com.example.ui.components.CinarRatingPill
import com.example.ui.components.CinarSpotlightOverlay
import com.example.ui.components.launchYouTubeTrailer
import com.example.ui.components.CinarVolumeController
import com.example.ui.components.CinarMiniPlayerBar
import com.example.ui.components.CinarVolumeHudOverlay
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.GuidePosterSample
import com.example.ui.components.LocalCinarVolumeController
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarRoyalGlowText
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.components.cinarTabDepthBlur
import androidx.compose.ui.zIndex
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
import com.example.ui.screens.CinarNetworkHubScreen
import com.example.ui.screens.CinarOnboardingScreen
import com.example.ui.screens.CinarPlayerScreen
import com.example.ui.screens.CinarPosterLabScreen
import com.example.ui.screens.CinarProfilesScreen
import com.example.ui.screens.CinarSearchScreen
import com.example.ui.screens.CinarSettingsScreen
import com.example.ui.screens.CinarSetupCodeScreen
import com.example.ui.screens.CinarSubtitleStudioScreen
import com.example.system.CINAR_EXTRA_TARGET_TAB
import com.example.system.CinarWidgetSync
import com.example.ui.screens.CinarWatchRoomScreen
import com.example.ui.screens.isSafeForKidsProfile
import com.example.ui.theme.CINARTheme
import com.example.ui.theme.CinarBrightGold
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarCrimson
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarRoyalGold
import com.example.ui.theme.CinarRoyalYellow
import com.example.ui.theme.CinarWarmStone
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary
import com.example.ui.theme.LocalCinarDisplaySettings
import com.example.ui.theme.LocalCinarIconGlowCrimson
import com.example.ui.theme.LocalCinarIconGlowYellow
import com.example.ui.theme.LocalCinarReducedMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.absoluteValue
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    private lateinit var volumeController: CinarVolumeController
    private var isInPipModeState by mutableStateOf(false)
    private var isPlayerPipEligible: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Mandatory App Check init with launch intent BEFORE Compose UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)
        volumeController = CinarVolumeController(applicationContext)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            isInPipModeState = isInPictureInPictureMode
            addOnPictureInPictureModeChangedListener { info ->
                isInPipModeState = info.isInPictureInPictureMode
            }
        }

        // STEP 3: Full-bleed edge-to-edge display
        enableEdgeToEdge()

        setContent {
            val vm: CinarViewModel = viewModel()
            val settings by vm.settings.collectAsStateWithLifecycle()

            CompositionLocalProvider(
                LocalIsArabic provides settings.isArabic,
                LocalIsInPipMode provides isInPipModeState,
                LocalLayoutDirection provides if (settings.isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr,
                LocalCinarVolumeController provides volumeController
            ) {
                CINARTheme(
                    darkTheme = settings.darkTheme,
                    themePreset = settings.themePreset,
                    accessibilityMode = settings.accessibilityMode,
                    reducedMotion = settings.reducedMotion,
                    displaySettings = settings.displaySettings,
                    posterStyleSettings = settings.posterSettings
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        CinarAppRoot(
                            vm = vm,
                            onPlayerPipStateChanged = { eligible ->
                                isPlayerPipEligible = eligible
                            }
                        )
                        if (!isInPipModeState) {
                            CinarVolumeHudOverlay(
                                controller = volumeController,
                                modifier = Modifier.zIndex(999f)
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && isPlayerPipEligible && !isInPictureInPictureMode) {
            runCatching {
                val params = PictureInPictureParams.Builder()
                    .setAspectRatio(Rational(16, 9))
                    .build()
                enterPictureInPictureMode(params)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            isInPipModeState = isInPictureInPictureMode
        }
        if (::volumeController.isInitialized) {
            volumeController.syncFromSystem()
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (::volumeController.isInitialized) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_VOLUME_UP -> {
                    if (event.action == KeyEvent.ACTION_DOWN) volumeController.adjustByStep(1)
                    return true
                }
                KeyEvent.KEYCODE_VOLUME_DOWN -> {
                    if (event.action == KeyEvent.ACTION_DOWN) volumeController.adjustByStep(-1)
                    return true
                }
                KeyEvent.KEYCODE_VOLUME_MUTE -> {
                    if (event.action == KeyEvent.ACTION_DOWN) volumeController.toggleMute()
                    return true
                }
            }
        }
        return super.dispatchKeyEvent(event)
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
    data class NetworkHub(val studioId: String) : OverlayRoute
    data class DiscoverFull(val initialSubTab: String = "explore") : OverlayRoute
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CinarAppRoot(
    vm: CinarViewModel,
    onPlayerPipStateChanged: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val settingsLoaded by vm.settingsLoaded.collectAsStateWithLifecycle()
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
    val networkHubState by vm.networkHubState.collectAsStateWithLifecycle()
    val selectedMood by vm.selectedMood.collectAsStateWithLifecycle()
    val quickPreviewItem by vm.quickPreviewItem.collectAsStateWithLifecycle()
    val playerSession by vm.playerSession.collectAsStateWithLifecycle()
    val isPlayerMinimized by vm.isPlayerMinimized.collectAsStateWithLifecycle()
    val minimizedPosMs by vm.minimizedPosMs.collectAsStateWithLifecycle()
    val minimizedDurMs by vm.minimizedDurMs.collectAsStateWithLifecycle()
    LaunchedEffect(playerSession, isPlayerMinimized) {
        onPlayerPipStateChanged(playerSession != null && !isPlayerMinimized)
    }
    val watchedIds = remember(libraryItems) {
        libraryItems.filter { it.listStatus == com.example.core.LibraryStatus.WATCHED.name }
            .map { it.mediaId }
            .toSet()
    }
    val effectiveHomeState = remember(homeState, activeProfile?.isKidsMode) {
        if (activeProfile?.isKidsMode == true) {
            homeState.copy(
                heroItems = homeState.heroItems.filter(::isSafeForKidsProfile),
                trendingShows = homeState.trendingShows.filter(::isSafeForKidsProfile),
                popularMovies = homeState.popularMovies.filter(::isSafeForKidsProfile),
                topRatedMovies = homeState.topRatedMovies.filter(::isSafeForKidsProfile),
                topRatedSeries = homeState.topRatedSeries.filter(::isSafeForKidsProfile),
                upcomingMovies = homeState.upcomingMovies.filter(::isSafeForKidsProfile),
                classics = homeState.classics.filter(::isSafeForKidsProfile),
                topAnime = homeState.topAnime.filter(::isSafeForKidsProfile),
                seasonalAnime = homeState.seasonalAnime.filter(::isSafeForKidsProfile),
                animeMovies = homeState.animeMovies.filter(::isSafeForKidsProfile),
                cinemaPicks = homeState.cinemaPicks.filter(::isSafeForKidsProfile),
                hiddenGems = homeState.hiddenGems.filter(::isSafeForKidsProfile)
            )
        } else {
            homeState
        }
    }
    val availableSubtitles by vm.availableSubtitles.collectAsStateWithLifecycle()
    val primarySubtitle by vm.primarySubtitle.collectAsStateWithLifecycle()
    val secondarySubtitle by vm.secondarySubtitle.collectAsStateWithLifecycle()
    val subtitleReport by vm.lastSubtitleReport.collectAsStateWithLifecycle()
    val syncProfiles by vm.subtitleSyncProfiles.collectAsStateWithLifecycle()
    val aiMessages by vm.aiChatMessages.collectAsStateWithLifecycle()
    val aiStreamState by vm.aiStreamingState.collectAsStateWithLifecycle()
    val blindPickState by vm.blindPickState.collectAsStateWithLifecycle()
    val quizState by vm.quizState.collectAsStateWithLifecycle()
    val aiDeepMode by vm.aiDeepMode.collectAsStateWithLifecycle()
    val isAiStreaming by vm.isAiStreaming.collectAsStateWithLifecycle()
    val addonInspectionState by vm.addonInspectionState.collectAsStateWithLifecycle()
    val bulkImportState by vm.bulkImportState.collectAsStateWithLifecycle()
    val addonCatalogPreviewTitle by vm.addonCatalogPreviewTitle.collectAsStateWithLifecycle()
    val addonCatalogPreviewState by vm.addonCatalogPreviewState.collectAsStateWithLifecycle()
    val networkHealth by vm.networkHealth.collectAsStateWithLifecycle()
    val firebaseUser by vm.firebaseUser.collectAsStateWithLifecycle()
    val watchRooms by vm.watchRooms.collectAsStateWithLifecycle()
    val publicReviews by vm.publicReviews.collectAsStateWithLifecycle()
    val activeRoom by vm.activeRoom.collectAsStateWithLifecycle()
    val roomMessages by vm.roomMessages.collectAsStateWithLifecycle()
    val detailInsightsState by vm.detailInsightsState.collectAsStateWithLifecycle()
    val noSourceAlert by vm.noSourceAlert.collectAsStateWithLifecycle()
    val pendingP2pConsent by vm.pendingP2pConsent.collectAsStateWithLifecycle()
    val p2pConsentApproved by vm.p2pConsentApprovedForSession.collectAsStateWithLifecycle()
    val blindPickMedia by vm.blindPickMedia.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()
    val realAvatars by vm.realAvatars.collectAsStateWithLifecycle()
    val realAvatarsLoading by vm.realAvatarsLoading.collectAsStateWithLifecycle()
    val franchiseAvatars by vm.franchiseAvatars.collectAsStateWithLifecycle()
    val loadingFranchiseId by vm.loadingFranchiseId.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    val tabPagerState = rememberPagerState(
        initialPage = MainTab.HOME.ordinal,
        pageCount = { MainTab.entries.size }
    )
    val tabScope = rememberCoroutineScope()
    val navigateToTab: (MainTab) -> Unit = { target ->
        currentTab = target
        tabScope.launch {
            if (tabPagerState.currentPage != target.ordinal) {
                if (settings.reducedMotion) {
                    tabPagerState.scrollToPage(target.ordinal)
                } else {
                    tabPagerState.animateScrollToPage(
                        page = target.ordinal,
                        animationSpec = spring(
                            dampingRatio = 0.86f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
            }
        }
    }
    var overlay by remember { mutableStateOf<OverlayRoute>(OverlayRoute.None) }
    var openTorrentSettingsNonce by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    var onboardingDismissedThisSession by remember { mutableStateOf(false) }
    var profilesLoaded by remember { mutableStateOf(false) }
    var showSpotlight by remember { mutableStateOf(false) }
    var spotlightDismissedThisSession by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var showSplash by remember { mutableStateOf(settings.displaySettings.openingAnimationEnabled && !settings.reducedMotion) }
    var enteringProfile by remember { mutableStateOf<UserProfileEntity?>(null) }

    val rootHaptic = LocalHapticFeedback.current
    LaunchedEffect(tabPagerState.settledPage) {
        val settledTab = MainTab.entries[tabPagerState.settledPage]
        if (currentTab != settledTab) {
            currentTab = settledTab
            rootHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    BackHandler(enabled = overlay is OverlayRoute.None && currentTab != MainTab.HOME) {
        navigateToTab(MainTab.HOME)
    }

    LaunchedEffect(Unit) {
        val launchIntent = (context as? android.app.Activity)?.intent
        val targetRoute = launchIntent?.getStringExtra(CINAR_EXTRA_TARGET_TAB)
        if (!targetRoute.isNullOrBlank()) {
            launchIntent.removeExtra(CINAR_EXTRA_TARGET_TAB)
            val targetTab = when (targetRoute) {
                "search" -> MainTab.SEARCH
                "mood" -> MainTab.MOOD
                "library" -> MainTab.LIBRARY
                "settings" -> MainTab.SETTINGS
                else -> MainTab.HOME
            }
            navigateToTab(targetTab)
        }
        if (showSplash) {
            delay(1380)
            showSplash = false
        }
    }

    LaunchedEffect(Unit) {
        vm.youtubeTrailerEvents.collect { (url, title, originalTitle) ->
            launchYouTubeTrailer(
                context = context,
                resolvedUrl = url,
                title = title,
                originalTitle = originalTitle
            )
        }
    }

    LaunchedEffect(watchProgress, libraryItems, settings.isArabic) {
        val latest = watchProgress.maxByOrNull { it.updatedAt }
        val widgetTitle = latest?.title?.ifBlank { "CINAR" } ?: "CINAR"
        val widgetSubtitle = if (latest != null && latest.durationMs > 0L) {
            val pct = ((latest.positionMs.toFloat() / latest.durationMs.toFloat()) * 100f).toInt().coerceIn(0, 100)
            if (settings.isArabic) "أكمل المشاهدة • $pct%" else "Continue watching • $pct%"
        } else if (libraryItems.isNotEmpty()) {
            if (settings.isArabic) "${libraryItems.size} عمل محفوظ في مكتبتك" else "${libraryItems.size} saved titles in your library"
        } else {
            if (settings.isArabic) "اضغط لمتابعة المشاهدة واكتشاف الأعمال" else "Tap to continue watching & discover"
        }
        CinarWidgetSync.updateContinueState(
            context = context,
            title = widgetTitle,
            subtitle = widgetSubtitle,
            savedCount = libraryItems.size
        )
    }

    LaunchedEffect(enteringProfile) {
        if (enteringProfile != null) {
            delay(if (settings.reducedMotion) 250 else 860)
            enteringProfile = null
        }
    }

    LaunchedEffect(profiles) {
        delay(220)
        profilesLoaded = true
    }

    LaunchedEffect(settingsLoaded) {
        if (settingsLoaded && (!settings.displaySettings.openingAnimationEnabled || settings.reducedMotion)) {
            showSplash = false
        }
    }

    LaunchedEffect(settings.onboardingCompleted, settings.spotlightCompleted, showSplash, settingsLoaded, spotlightDismissedThisSession) {
        if (settingsLoaded && settings.onboardingCompleted && !settings.spotlightCompleted && !spotlightDismissedThisSession && !showSplash) {
            showSpotlight = true
        }
    }

    if (!settingsLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF040504))
        ) {
            CinarOpeningRevealOverlay(
                visible = showSplash,
                onDismiss = { showSplash = false }
            )
        }
        return
    }

    if ((!settings.onboardingCompleted || (profilesLoaded && profiles.isEmpty())) && !onboardingDismissedThisSession) {
        Box(modifier = Modifier.fillMaxSize()) {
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
                },
                franchiseAvatars = franchiseAvatars,
                loadingFranchiseId = loadingFranchiseId,
                onLoadFranchise = { fr -> vm.loadFranchiseAvatars(fr) },
                onPreloadFranchises = { vm.preloadTopFranchises() },
                featuredPosters = (homeState.heroItems + homeState.topRatedMovies + homeState.popularMovies + homeState.trendingShows + homeState.topAnime)
                    .filter { (it.posterUrl?.startsWith("http") == true) || (it.backdropUrl?.startsWith("http") == true) }
                    .distinctBy { it.id }
                    .take(12)
            )
            CinarOpeningRevealOverlay(
                visible = showSplash,
                onDismiss = { showSplash = false }
            )
        }
        return
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearToast()
        }
    }

    if (playerSession != null && !isPlayerMinimized) {
        val activeSession = playerSession!!
        CinarPlayerScreen(
            session = activeSession,
            playerSettings = settings.playerSettings,
            subtitleSettings = settings.subtitleSettings,
            availableSubtitles = availableSubtitles,
            primarySubtitle = primarySubtitle,
            secondarySubtitle = secondarySubtitle,
            subtitleEngine = vm.subtitleEngine,
            onBack = { vm.closePlayer() },
            onMinimize = { pos, dur -> vm.minimizePlayer(pos, dur) },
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
            },
            onUpdatePlayerSettings = { vm.updatePlayerSettings(it) },
            onUpdateSubtitleSettings = { vm.updateSubtitleSettings(it) },
            onSearchArabicSubtitles = { onDone -> vm.searchAndLoadArabicSubtitlesForActivePlayer(onDone) },
            p2pConsentApproved = p2pConsentApproved || settings.playerSettings.p2pPermanentConsent,
            onApproveP2pSession = { remember -> vm.approveP2pForSession(remember) }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnimatedVisibility(
                        visible = playerSession != null && isPlayerMinimized,
                        enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 2 },
                        exit = fadeOut(tween(140)) + slideOutVertically(tween(180)) { it / 2 }
                    ) {
                        playerSession?.let { mini ->
                            CinarMiniPlayerBar(
                                item = mini.item,
                                episodeLabel = mini.episode?.let { "S${it.season}E${it.number}" },
                                positionMs = minimizedPosMs,
                                durationMs = minimizedDurMs,
                                onExpand = { vm.restorePlayer() },
                                onClose = { vm.closePlayer() },
                                modifier = Modifier.padding(bottom = if (useRail || overlay !is OverlayRoute.None) 14.dp else 0.dp)
                            )
                        }
                    }
                    if (!useRail && overlay is OverlayRoute.None) {
                        FloatingCinarBottomBar(
                            currentTab = MainTab.entries[tabPagerState.targetPage],
                            pagerPositionProvider = {
                                (tabPagerState.currentPage + tabPagerState.currentPageOffsetFraction)
                                    .coerceIn(0f, (MainTab.entries.size - 1).toFloat())
                            },
                            onSelectTab = navigateToTab
                        )
                    }
                }
            }
        ) { _ ->
            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail && overlay is OverlayRoute.None) {
                    NavigationRail(
                        containerColor = Color(0xFF0A0D09),
                        header = {
                            Spacer(Modifier.height(10.dp))
                            CinarCrestLogo(sizeDp = 42.dp, showGlowRing = true)
                            Spacer(Modifier.height(8.dp))
                        }
                    ) {
                        Spacer(Modifier.height(8.dp))
                        val railTab = MainTab.entries[tabPagerState.targetPage]
                        MainTab.entries.forEach { tab ->
                            NavigationRailItem(
                                selected = railTab == tab,
                                onClick = { navigateToTab(tab) },
                                icon = { Icon(tab.icon, contentDescription = tab.labelEn) },
                                label = { Text(CinarStrings.t(tab.labelAr, tab.labelEn), maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = CinarPureWhite,
                                    selectedTextColor = CinarPureWhite,
                                    indicatorColor = Color(0xFF283222),
                                    unselectedIconColor = CinarPureWhite.copy(alpha = 0.56f),
                                    unselectedTextColor = CinarPureWhite.copy(alpha = 0.56f)
                                )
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
                                val enteringOverlay = initialState is OverlayRoute.None && targetState !is OverlayRoute.None
                                val returningHome = initialState !is OverlayRoute.None && targetState is OverlayRoute.None
                                when {
                                    enteringOverlay -> {
                                        (fadeIn(tween(210, easing = FastOutSlowInEasing)) +
                                            slideInVertically(tween(240, easing = FastOutSlowInEasing)) { it / 22 } +
                                            scaleIn(tween(240, easing = FastOutSlowInEasing), initialScale = 0.972f)) togetherWith
                                            (fadeOut(tween(150, easing = FastOutSlowInEasing)) +
                                                scaleOut(tween(180, easing = FastOutSlowInEasing), targetScale = 0.975f))
                                    }
                                    returningHome -> {
                                        (fadeIn(tween(200, easing = FastOutSlowInEasing)) +
                                            scaleIn(tween(210, easing = FastOutSlowInEasing), initialScale = 0.985f)) togetherWith
                                            (fadeOut(tween(160, easing = FastOutSlowInEasing)) +
                                                slideOutVertically(tween(190, easing = FastOutSlowInEasing)) { it / 24 })
                                    }
                                    else -> {
                                        (fadeIn(tween(210, easing = FastOutSlowInEasing)) +
                                            scaleIn(tween(220, easing = FastOutSlowInEasing), initialScale = 0.982f)) togetherWith
                                            fadeOut(tween(145, easing = FastOutSlowInEasing))
                                    }
                                }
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
                                    enteringProfile = profile
                                    overlay = OverlayRoute.None
                                    navigateToTab(MainTab.HOME)
                                },
                                onSaveProfile = { existingId, name, user, bio, res, uri, remoteUrl, pin, kids, genres, goal ->
                                    vm.saveProfile(existingId, name, user, bio, res, uri, remoteUrl, pin, kids, genres, goal) { saved ->
                                        if (existingId == null) {
                                            enteringProfile = saved
                                            overlay = OverlayRoute.None
                                            navigateToTab(MainTab.HOME)
                                        }
                                    }
                                },
                                onDeleteProfile = { vm.deleteProfile(it) },
                                franchiseAvatars = franchiseAvatars,
                                loadingFranchiseId = loadingFranchiseId,
                                onLoadFranchise = { fr -> vm.loadFranchiseAvatars(fr) },
                                onPreloadFranchises = { vm.preloadTopFranchises() }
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
                                isFirebaseAiActive = vm.isFirebaseAiActive,
                                addonsCount = addons.size,
                                hideSynopsisSpoiler = settings.displaySettings.hideSynopsisSpoiler,
                                externalPlayerChoice = settings.playerSettings.externalPlayer,
                                onOpenAddonGuide = { overlay = OverlayRoute.AddonGuide },
                                onOpenTorrentSettings = {
                                    overlay = OverlayRoute.None
                                    navigateToTab(MainTab.SETTINGS)
                                    openTorrentSettingsNonce++
                                },
                                onOpenTrailer = { item -> vm.openTrailer(item) },
                                onResolveTrailer = { item -> vm.resolveTrailerUrlDirect(item) },
                                onResolveTrailerCandidates = { item -> vm.resolveTrailerCandidatesDirect(item) },
                                onOpenExternalUrl = { url, title ->
                                    vm.openExternalPlayer(context, url, title, settings.playerSettings.externalPlayer)
                                },
                                onRefreshSources = { s, e -> vm.refreshSourcesForDetail(s, e) },
                                onPersonClick = { person ->
                                    overlay = OverlayRoute.None
                                    currentTab = MainTab.SEARCH
                                    if (person.id > 0) vm.openPersonWorks(person) else vm.performSearch(person.name)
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
                                reminders = reminders,
                                onToggleReminder = { vm.toggleReminder(it) },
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
                                isDeepMode = aiDeepMode,
                                isStreaming = isAiStreaming,
                                isFirebaseAiActive = vm.isFirebaseAiActive,
                                onToggleDeepMode = { vm.setAiDeepMode(it) },
                                onStopStream = { vm.cancelAiStream() },
                                onRetryLast = { vm.retryLastAiPrompt() },
                                onItemClick = { item -> vm.openDetails(item); overlay = OverlayRoute.Detail },
                                onWatchNow = { item -> vm.preparePlayer(item) },
                                onOpenTrailer = { item -> vm.openTrailer(item) },
                                savedIds = libraryItems.map { it.mediaId }.toSet(),
                                libraryItems = libraryItems,
                                followedPeople = settings.followedPeople,
                                favoriteGenres = settings.favoriteGenres,
                                onSaveItem = { item ->
                                    vm.saveToLibrary(item, com.example.core.LibraryStatus.WATCHLIST)
                                },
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
                                bulkImportState = bulkImportState,
                                catalogPreviewTitle = addonCatalogPreviewTitle,
                                catalogPreviewState = addonCatalogPreviewState,
                                parseCatalogs = { vm.parseAddonCatalogs(it) },
                                onBack = { overlay = OverlayRoute.None },
                                onOpenGuide = { overlay = OverlayRoute.AddonGuide },
                                onInspectUrl = { vm.inspectAddonUrl(it) },
                                onInstallInspected = { vm.installInspectedAddon(it) },
                                onBulkImport = { vm.importAddonsBulk(it) },
                                onSyncStremioAuthKey = { vm.syncStremioByAuthKey(it) },
                                onSyncStremioLogin = { email, pass -> vm.syncStremioByLogin(email, pass) },
                                onResetBulkImport = { vm.resetBulkImportState() },
                                onPreviewCatalog = { addon, cat -> vm.loadAddonCatalogPreview(addon, cat) },
                                onDismissCatalogPreview = { vm.clearAddonCatalogPreview() },
                                onOpenCatalogItem = { media ->
                                    vm.openDetails(media)
                                    overlay = OverlayRoute.Detail
                                },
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
                                onImportJsonBackup = { json -> vm.importLibraryBackupJson(json) },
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

                        is OverlayRoute.NetworkHub -> {
                            CinarNetworkHubScreen(
                                hubState = networkHubState,
                                allStudios = homeState.studios,
                                studioPreviewPosters = homeState.studioPreviewPosters,
                                watchedIds = watchedIds,
                                onSelectStudio = { studio -> vm.openNetworkHub(studio) },
                                onRetryStudio = { studio -> vm.openNetworkHub(studio, forceRefresh = true) },
                                onItemClick = { item -> vm.openDetails(item); overlay = OverlayRoute.Detail },
                                onItemLongClick = { item -> vm.openQuickPreview(item) },
                                onPlayNow = { item -> vm.preparePlayer(item) },
                                onBack = { overlay = OverlayRoute.None }
                            )
                        }

                        is OverlayRoute.DiscoverFull -> {
                            BackHandler { overlay = OverlayRoute.None }
                            Box(modifier = Modifier.fillMaxSize()) {
                                CinarDiscoverScreen(
                                    homeState = effectiveHomeState,
                                    selectedMood = selectedMood,
                                    reminders = reminders,
                                    watchRooms = watchRooms,
                                    isSignedIn = firebaseUser != null,
                                    initialSubTab = activeOverlay.initialSubTab,
                                    watchedIds = watchedIds,
                                    onSelectMood = { vm.selectMood(it) },
                                    onItemClick = { item -> vm.openDetails(item); overlay = OverlayRoute.Detail },
                                    onItemLongClick = { item -> vm.openQuickPreview(item) },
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

                        is OverlayRoute.None -> {
                            val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
                            val pagerFling = PagerDefaults.flingBehavior(
                                state = tabPagerState,
                                pagerSnapDistance = PagerSnapDistance.atMost(1),
                                snapPositionalThreshold = 0.44f,
                                snapAnimationSpec = spring(
                                    dampingRatio = 0.86f,
                                    stiffness = 360f
                                )
                            )
                            HorizontalPager(
                                state = tabPagerState,
                                beyondViewportPageCount = 1,
                                flingBehavior = pagerFling,
                                key = { MainTab.entries[it].route },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clipToBounds()
                            ) { page ->
                            val activeTab = MainTab.entries[page]
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clipToBounds()
                                    .cinarTabDepthBlur(
                                        absOffsetProvider = {
                                            ((tabPagerState.currentPage - page) + tabPagerState.currentPageOffsetFraction)
                                                .absoluteValue
                                        },
                                        reducedMotion = settings.reducedMotion,
                                        maxBlurPx = 18f
                                    )
                            ) {
                            when (activeTab) {
                                MainTab.HOME -> CinarHomeScreen(
                                state = effectiveHomeState,
                                watchProgress = watchProgress,
                                libraryItems = libraryItems,
                                followedPeople = settings.followedPeople,
                                favoriteGenres = settings.favoriteGenres,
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
                                    navigateToTab(MainTab.SEARCH)
                                },
                                onStudioClick = { studio ->
                                    vm.openNetworkHub(studio)
                                    overlay = OverlayRoute.NetworkHub(studio.id)
                                },
                                onOpenAiHub = { overlay = OverlayRoute.AiStudio("ask") },
                                onOpenCommandCenter = { navigateToTab(MainTab.SETTINGS) },
                                onOpenNotifications = { overlay = OverlayRoute.DiscoverFull("calendar") },
                                onOpenSwipe = { overlay = OverlayRoute.DiscoverFull("swipe") },
                                onOpenCalendar = { overlay = OverlayRoute.DiscoverFull("calendar") },
                                onOpenTrailer = { item -> vm.openTrailer(item) },
                                onOpenVibe = { vibe ->
                                    overlay = OverlayRoute.AiStudio("ask")
                                    vm.sendAiPrompt(
                                        if (settings.isArabic) "رشّح لي ٥ أفلام أو مسلسلات بأجواء «$vibe» مع نبذة سريعة وسبب الاختيار."
                                        else "Recommend 5 standout movies or series matching this vibe: $vibe, with concise reasons.",
                                        "CINAR VIBE"
                                    )
                                },
                                onOpenTour = {
                                    spotlightDismissedThisSession = false
                                    showSpotlight = true
                                },
                                onRetry = { vm.loadCatalog() }
                            )

                            MainTab.MOOD -> CinarMoodScreen(
                                homeState = effectiveHomeState,
                                selectedMood = selectedMood,
                                watchedIds = watchedIds,
                                onSelectMood = { vm.selectMood(it) },
                                onItemClick = { item -> vm.openDetails(item); overlay = OverlayRoute.Detail },
                                onItemLongClick = { item -> vm.openQuickPreview(item) },
                                onOpenTrailer = { item -> vm.openTrailer(item) },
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
                                    studios = homeState.studios,
                                    watchedIds = watchedIds,
                                    onQueryChange = { vm.updateSearchQuery(it) },
                                    onSearch = { vm.performSearch(it) },
                                    onClearHistory = { vm.clearSearchHistory() },
                                    onItemClick = { item -> vm.openDetails(item); overlay = OverlayRoute.Detail },
                                    onItemLongClick = { item -> vm.openQuickPreview(item) },
                                    onStudioClick = { studio ->
                                        vm.openNetworkHub(studio)
                                        overlay = OverlayRoute.NetworkHub(studio.id)
                                    },
                                    onOpenSceneFinder = { overlay = OverlayRoute.AiStudio("scene") }
                                )
                            }

                            MainTab.LIBRARY -> CinarLibraryScreen(
                                items = libraryItems,
                                customLists = customLists,
                                bookmarks = bookmarks,
                                watchGoalMonthly = settings.watchGoalMonthly,
                                progressItems = watchProgress,
                                onItemOpen = { item -> vm.openDetails(item); overlay = OverlayRoute.Detail },
                                onItemLongClick = { item -> vm.openQuickPreview(item) },
                                onRemoveItem = { vm.removeFromLibrary(it) },
                                onUpdateItemMeta = { entity, listId, myRating, note, status ->
                                    vm.updateLibraryItemMeta(entity, listId, myRating, note, status)
                                },
                                onCreateList = { name, desc -> vm.createCustomList(name, desc) },
                                onDeleteList = { vm.deleteCustomList(it) },
                                onDeleteBookmark = { vm.deleteBookmark(it) },
                                onCleanDuplicates = { vm.cleanLibraryDuplicates() },
                                onExportBackupJson = { vm.exportLibraryBackupJson() },
                                onImportBackupJson = { vm.importLibraryBackupJson(it) },
                                onOpenDiscover = { navigateToTab(MainTab.MOOD) }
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
                                onReplaySpotlight = {
                                    spotlightDismissedThisSession = false
                                    showSpotlight = true
                                },
                                onRunNetworkTest = { vm.runNetworkDiagnostics() },
                                onClearCache = { vm.clearCache() },
                                onClearSearchHistory = { vm.clearSearchHistory() },
                                onFactoryReset = { vm.factoryReset() },
                                openTorrentSectionNonce = openTorrentSettingsNonce,
                                onPlayCustomTorrent = { src ->
                                    val placeholder = com.example.core.MediaItem(
                                        id = "custom_torrent_${src.url.hashCode()}",
                                        title = src.name.ifBlank { "CINAR Torrent" },
                                        synopsis = "Custom Magnet / .torrent P2P stream",
                                        type = com.example.core.MediaType.MOVIE
                                    )
                                    vm.preparePlayer(placeholder, null, src)
                                }
                            )
                            }
                            if (!settings.reducedMotion) {
                                // Dreamy frosted haze veil during swipe (enhances Android 12+ blur & provides fallback on older APIs)
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            val absOffset = ((tabPagerState.currentPage - page) + tabPagerState.currentPageOffsetFraction)
                                                .absoluteValue
                                                .coerceIn(0f, 1f)
                                            val swipeArc = sin(absOffset * PI).toFloat()
                                            alpha = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                                0.16f * swipeArc
                                            } else {
                                                0.28f * swipeArc
                                            }
                                        }
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color(0xFF0B0D0B),
                                                    Color(0xFF141813),
                                                    Color(0xFF080908)
                                                )
                                            )
                                        )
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

        quickPreviewItem?.let { preview ->
            val accentPrimary = LocalCinarAccentPrimary.current
            ModalBottomSheet(
                onDismissRequest = { vm.dismissQuickPreview() },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                        GlassCircleIconButton(
                            icon = Icons.Rounded.PlayCircle,
                            contentDescription = CinarStrings.t("الإعلان الرسمي", "Official Trailer"),
                            tint = CinarChampagneGold,
                            containerColor = Color(0xFF1A2116),
                            onClick = {
                                vm.dismissQuickPreview()
                                vm.openTrailer(preview)
                            },
                            tag = "quick_preview_trailer_button"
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
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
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
                    val isInAppTorrent = src.isTorrent ||
                        src.url.startsWith("magnet:", ignoreCase = true) ||
                        src.url.startsWith("cinar-torrent", ignoreCase = true)
                    if (isInAppTorrent && src.externalUrl == null && src.ytId == null) {
                        vm.preparePlayer(alert.item, null, src)
                    } else {
                        val url = src.externalUrl ?: src.ytId?.let { "https://www.youtube.com/watch?v=$it" } ?: src.url
                        vm.openExternalPlayer(context, url, alert.item.title, settings.playerSettings.externalPlayer)
                    }
                }
            )
        }

        // Direct P2P Torrent Visitor Consent Disclosure Dialog (runs BEFORE libtorrent4j activation)
        pendingP2pConsent?.let { consent ->
            CinarP2pConsentDialog(
                source = consent.source,
                mediaTitle = consent.item.title,
                onConfirm = { rememberForSession ->
                    vm.confirmPendingP2pConsent(rememberForSession)
                },
                onDismiss = {
                    vm.dismissPendingP2pConsent()
                }
            )
        }

        // Interactive Mandatory CINAR Academy Walkthrough Overlay (no skip until graduated on first run)
        if (showSpotlight && !showSplash) {
            val academyPosters = remember(homeState.heroItems, homeState.popularMovies, homeState.topAnime) {
                (homeState.heroItems + homeState.popularMovies + homeState.topAnime)
                    .filter { !it.posterUrl.isNullOrBlank() || !it.backdropUrl.isNullOrBlank() }
                    .distinctBy { it.id }
                    .take(8)
                    .map {
                        GuidePosterSample(
                            id = it.id,
                            title = it.title,
                            tag = it.type.label(settings.isArabic),
                            rating = String.format(java.util.Locale.US, "%.1f", it.rating),
                            imageUrl = it.posterUrl ?: it.backdropUrl.orEmpty()
                        )
                    }
            }
            CinarSpotlightOverlay(
                isMandatoryFirstRun = !settings.spotlightCompleted,
                featuredPosters = academyPosters,
                onOpenAddonGuide = {
                    spotlightDismissedThisSession = true
                    showSpotlight = false
                    vm.setSpotlightCompleted(true)
                    overlay = OverlayRoute.AddonGuide
                },
                onDismiss = {
                    spotlightDismissedThisSession = true
                    showSpotlight = false
                    vm.setSpotlightCompleted(true)
                }
            )
        }

        // Luxury Obsidian Opening Reveal (skippable on tap)
        CinarOpeningRevealOverlay(
            visible = showSplash,
            onDismiss = { showSplash = false }
        )

        // Cinematic Profile Entry Transition Overlay
        CinarProfileEntryOverlay(
            profile = enteringProfile,
            onDismiss = { enteringProfile = null }
        )
    }
}

@Composable
private fun CinarProfileEntryOverlay(
    profile: UserProfileEntity?,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = profile != null,
        enter = fadeIn(tween(180)) + scaleIn(tween(340, easing = FastOutSlowInEasing), initialScale = 0.90f),
        exit = fadeOut(tween(320))
    ) {
        profile?.let { active ->
            var animateIn by remember(active.id) { mutableStateOf(false) }
            LaunchedEffect(active.id) { animateIn = true }

            val avatarScale by animateFloatAsState(
                targetValue = if (animateIn) 1.0f else 0.72f,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                label = "profile_entry_scale"
            )
            val orbitSweep by animateFloatAsState(
                targetValue = if (animateIn) 1f else 0f,
                animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing),
                label = "profile_entry_orbit"
            )
            val textAlpha by animateFloatAsState(
                targetValue = if (animateIn) 1f else 0f,
                animationSpec = tween(durationMillis = 420, delayMillis = 120),
                label = "profile_entry_text"
            )
            val oliveGlow = Color(0xFF6E7866)
            val stoneGlow = Color(0xFF9E9A8F)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xF6050605))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                oliveGlow.copy(alpha = 0.24f * orbitSweep),
                                stoneGlow.copy(alpha = 0.09f * orbitSweep),
                                Color.Transparent
                            ),
                            radius = 780f
                        )
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(210.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val rOuter = (size.minDimension / 2f) * (0.68f + 0.22f * orbitSweep)
                    val rInner = (size.minDimension / 2f) * 0.58f
                    drawCircle(
                        color = stoneGlow.copy(alpha = 0.16f * (1f - orbitSweep * 0.3f)),
                        radius = rOuter,
                        style = Stroke(width = 1.dp.toPx())
                    )
                    drawArc(
                        color = oliveGlow.copy(alpha = 0.78f),
                        startAngle = -85f + orbitSweep * 150f,
                        sweepAngle = 92f,
                        useCenter = false,
                        topLeft = Offset(cx - rInner, cy - rInner),
                        size = Size(rInner * 2f, rInner * 2f),
                        style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = stoneGlow.copy(alpha = 0.65f),
                        startAngle = 95f + orbitSweep * 130f,
                        sweepAngle = 76f,
                        useCenter = false,
                        topLeft = Offset(cx - rInner, cy - rInner),
                        size = Size(rInner * 2f, rInner * 2f),
                        style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Column(
                    modifier = Modifier.scale(avatarScale),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CinarProfileAvatar(
                        avatarResName = active.avatarResName,
                        avatarFilePath = active.avatarFilePath,
                        avatarRemoteUrl = active.avatarRemoteUrl,
                        contentDescription = active.displayName,
                        sizeDp = 104.dp,
                        borderWidth = 2.2.dp,
                        glowRing = true
                    )
                    Text(
                        text = CinarStrings.t("أهلاً، ${active.displayName}", "Welcome, ${active.displayName}"),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = CinarPureWhite,
                        modifier = Modifier.alpha(textAlpha)
                    )
                    Text(
                        text = CinarStrings.t("جاري تجهيز تجربتك السينمائية...", "Preparing your cinema space..."),
                        style = MaterialTheme.typography.labelMedium,
                        color = stoneGlow,
                        modifier = Modifier.alpha(textAlpha)
                    )
                }
            }
        }
    }
}

@Composable
private fun CinarOpeningRevealOverlay(
    visible: Boolean,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(80)),
        exit = fadeOut(tween(260, easing = FastOutSlowInEasing)) + scaleOut(
            targetScale = 1.06f,
            animationSpec = tween(260, easing = FastOutSlowInEasing)
        )
    ) {
        val splashOlive = CinarOliveSoft
        val splashGold = CinarChampagneGold
        val splashStone = CinarWarmStone

        var phase by remember { mutableIntStateOf(0) }
        LaunchedEffect(Unit) {
            phase = 1
            delay(160)
            phase = 2
            delay(220)
            phase = 3
        }

        val irisProgress by animateFloatAsState(
            targetValue = if (phase >= 1) 1f else 0f,
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            label = "splash_iris"
        )
        val ringSweep by animateFloatAsState(
            targetValue = if (phase >= 1) 1f else 0f,
            animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
            label = "splash_ring_sweep"
        )
        val emblemScale by animateFloatAsState(
            targetValue = when {
                phase >= 2 -> 1f
                phase >= 1 -> 0.88f
                else -> 0.56f
            },
            animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
            label = "splash_emblem_scale"
        )
        val emblemAlpha by animateFloatAsState(
            targetValue = if (phase >= 1) 1f else 0f,
            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
            label = "splash_emblem_alpha"
        )
        val shockwaveProgress by animateFloatAsState(
            targetValue = if (phase >= 2) 1f else 0f,
            animationSpec = tween(durationMillis = 580, easing = FastOutSlowInEasing),
            label = "splash_shockwave"
        )
        val sheenProgress by animateFloatAsState(
            targetValue = if (phase >= 2) 1f else 0f,
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
            label = "splash_sheen"
        )
        val textAlpha by animateFloatAsState(
            targetValue = if (phase >= 2) 1f else 0f,
            animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
            label = "splash_text_alpha"
        )
        val textLift by animateFloatAsState(
            targetValue = if (phase >= 2) 0f else 22f,
            animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
            label = "splash_text_lift"
        )
        val wordSpacing by animateFloatAsState(
            targetValue = if (phase >= 3) 11f else 22f,
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            label = "splash_letter_spacing"
        )
        val dividerProgress by animateFloatAsState(
            targetValue = if (phase >= 2) 1f else 0f,
            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
            label = "splash_divider"
        )
        val bottomLine by animateFloatAsState(
            targetValue = if (phase >= 1) 1f else 0f,
            animationSpec = tween(durationMillis = 1080, easing = FastOutSlowInEasing),
            label = "splash_bottom_line"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF040504))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.Center
        ) {
            // 1. Animated Cinema Atmosphere, Iris Aperture & Twin Orbital Arcs
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height * 0.48f
                val maxR = size.maxDimension * 0.56f

                // Ambient velvet spotlight wash
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            splashOlive.copy(alpha = 0.24f * irisProgress),
                            splashGold.copy(alpha = 0.08f * irisProgress),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = maxR * (0.45f + 0.55f * irisProgress)
                    ),
                    center = Offset(cx, cy),
                    radius = maxR
                )

                // Subtle expanding shockwave pulse ring
                if (shockwaveProgress > 0f && shockwaveProgress < 1f) {
                    val pulseR = 64.dp.toPx() + shockwaveProgress * 155.dp.toPx()
                    drawCircle(
                        color = splashGold.copy(alpha = (1f - shockwaveProgress) * 0.42f),
                        radius = pulseR,
                        center = Offset(cx, cy),
                        style = Stroke(width = (2.2f * (1f - shockwaveProgress)).coerceAtLeast(0.6f).dp.toPx())
                    )
                }

                // Twin precision orbital arcs sweeping counter-direction around the crest
                val outerR = 92.dp.toPx() * (0.86f + 0.14f * irisProgress)
                val innerR = 76.dp.toPx() * (0.90f + 0.10f * irisProgress)
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(Color.Transparent, splashOlive.copy(alpha = 0.85f), CinarPureWhite.copy(alpha = 0.90f), Color.Transparent)
                    ),
                    startAngle = -140f + ringSweep * 230f,
                    sweepAngle = 128f * ringSweep,
                    useCenter = false,
                    topLeft = Offset(cx - outerR, cy - outerR),
                    size = Size(outerR * 2f, outerR * 2f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = splashGold.copy(alpha = 0.65f * ringSweep),
                    startAngle = 60f - ringSweep * 200f,
                    sweepAngle = 92f * ringSweep,
                    useCenter = false,
                    topLeft = Offset(cx - innerR, cy - innerR),
                    size = Size(innerR * 2f, innerR * 2f),
                    style = Stroke(width = 1.25.dp.toPx(), cap = StrokeCap.Round)
                )

                // Hairline diagonal cinema projector flare
                val flareHalf = size.width * 0.46f * irisProgress
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, splashOlive.copy(alpha = 0.28f), CinarPureWhite.copy(alpha = 0.55f), splashGold.copy(alpha = 0.28f), Color.Transparent),
                        startX = cx - flareHalf,
                        endX = cx + flareHalf
                    ),
                    start = Offset(cx - flareHalf, cy),
                    end = Offset(cx + flareHalf, cy),
                    strokeWidth = 1.1.dp.toPx(),
                    alpha = (1f - shockwaveProgress * 0.65f).coerceIn(0f, 1f)
                )

                // Crisp minimalist cinema shutter ticks around the aperture
                val tickOuter = outerR + 12.dp.toPx()
                val tickInner = outerR + 5.dp.toPx()
                for (i in 0 until 12) {
                    val deg = i * 30.0 + ringSweep * 18.0
                    val rad = Math.toRadians(deg)
                    val cosA = kotlin.math.cos(rad).toFloat()
                    val sinA = kotlin.math.sin(rad).toFloat()
                    drawLine(
                        color = (if (i % 3 == 0) splashGold else splashStone).copy(alpha = 0.34f * irisProgress),
                        start = Offset(cx + cosA * tickInner, cy + sinA * tickInner),
                        end = Offset(cx + cosA * tickOuter, cy + sinA * tickOuter),
                        strokeWidth = if (i % 3 == 0) 1.8.dp.toPx() else 1.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            // 2. Center Faceted Hex-C Emblem + Sheen Sweep + Crisp Wordmark
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.graphicsLayer { translationY = -12.dp.toPx() }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(124.dp)
                        .graphicsLayer {
                            scaleX = emblemScale
                            scaleY = emblemScale
                            alpha = emblemAlpha
                        }
                        .clip(CircleShape)
                ) {
                    CinarCrestLogo(
                        sizeDp = 122.dp,
                        showGlowRing = true,
                        ringWidth = 1.6.dp
                    )
                    // Specular diagonal light sheen sweeping once across the logo
                    if (sheenProgress > 0f && sheenProgress < 1f) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val sx = -size.width * 0.6f + sheenProgress * size.width * 2.2f
                            drawLine(
                                brush = Brush.linearGradient(
                                    listOf(Color.Transparent, Color.White.copy(alpha = 0.42f), Color.Transparent),
                                    start = Offset(sx - 28f, 0f),
                                    end = Offset(sx + 28f, size.height)
                                ),
                                start = Offset(sx - 24f, 0f),
                                end = Offset(sx + 24f, size.height),
                                strokeWidth = 34.dp.toPx()
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .alpha(textAlpha)
                        .graphicsLayer { translationY = textLift }
                ) {
                    Text(
                        text = "CINAR",
                        style = cinarRoyalGlowText(
                            MaterialTheme.typography.displayLarge.copy(
                                fontSize = 42.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = wordSpacing.sp
                            ),
                            crimsonAlpha = 0.48f,
                            blurRadius = 6f
                        ),
                        color = CinarPureWhite
                    )
                    // Expanding champagne-olive editorial divider
                    Box(
                        modifier = Modifier
                            .width((108.dp * dividerProgress))
                            .height(1.4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, splashOlive, CinarPureWhite, splashGold, Color.Transparent)
                                )
                            )
                    )
                    Text(
                        text = CinarStrings.t("صالة السينما الهادئة", "Quiet Cinema Sanctuary"),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = splashGold.copy(alpha = 0.92f)
                    )
                }
            }

            // 3. Sleek minimal capsule progress bar at bottom
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 42.dp)
                    .width(136.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(CinarPureWhite.copy(alpha = 0.12f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(bottomLine)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(splashOlive, CinarPureWhite, splashGold)
                            )
                        )
                )
            }
        }
    }
}

/**
 * Obsidian-Olive Floating Pill Navigation Bar with continuous liquid-glass sliding indicator
 * that glides in lockstep with HorizontalPager finger drags (full RTL support).
 */
@Composable
private fun FloatingCinarBottomBar(
    currentTab: MainTab,
    pagerPositionProvider: () -> Float = { currentTab.ordinal.toFloat() },
    onSelectTab: (MainTab) -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val reducedMotion = LocalCinarReducedMotion.current
    val display = LocalCinarDisplaySettings.current
    val haptic = LocalHapticFeedback.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val density = LocalDensity.current
    val isNoir = display.backgroundTheme == BackgroundTheme.QUIET_OLIVE_NOIR ||
        display.backgroundTheme == BackgroundTheme.MONOCHROME_NOIR
    val oliveGlow = Color(0xFF8FA37D)
    val stoneGlow = Color(0xFFB8B3A6)
    val tabCount = MainTab.entries.size

    val pillBgBrush = if (isNoir) {
        Brush.horizontalGradient(listOf(Color(0xFF2D3826), Color(0xFF1A2216)))
    } else {
        Brush.horizontalGradient(
            listOf(
                accentSecondary.copy(alpha = 0.50f),
                accentPrimary.copy(alpha = 0.24f)
            )
        )
    }
    val pillBorderBrush = if (isNoir) {
        Brush.horizontalGradient(listOf(oliveGlow.copy(alpha = 0.85f), CinarPureWhite.copy(alpha = 0.45f)))
    } else {
        Brush.horizontalGradient(listOf(accentPrimary.copy(alpha = 0.72f), accentSecondary.copy(alpha = 0.55f)))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = Color(0xF60B0D0B),
            border = BorderStroke(
                1.dp,
                Brush.horizontalGradient(
                    listOf(
                        oliveGlow.copy(alpha = 0.36f),
                        CinarPureWhite.copy(alpha = 0.16f),
                        stoneGlow.copy(alpha = 0.30f)
                    )
                )
            ),
            shadowElevation = 22.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                oliveGlow.copy(alpha = 0.08f),
                                Color.White.copy(alpha = 0.02f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                val slotWidth = maxWidth / tabCount
                val slotWidthPx = with(density) { slotWidth.toPx() }
                val dirSign = if (isRtl) -1f else 1f

                // Continuous finger-tracked liquid-glass pill indicator behind the active tab
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(slotWidth)
                        .height(52.dp)
                        .graphicsLayer {
                            val pos = pagerPositionProvider()
                            val frac = (pos - pos.toInt()).absoluteValue
                            val wave = sin(frac * PI).toFloat()
                            val elasticStretch = if (reducedMotion) 1f else 1f + 0.12f * wave
                            translationX = dirSign * slotWidthPx * pos
                            scaleX = elasticStretch
                            scaleY = if (reducedMotion) 1f else 1f - 0.03f * wave
                        }
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(23.dp))
                        .background(pillBgBrush)
                        .border(1.dp, pillBorderBrush, RoundedCornerShape(23.dp))
                ) {
                    // Subtle luminous bottom accent bar riding directly on the sliding pill
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 4.dp)
                            .width(18.dp)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (isNoir) oliveGlow else accentPrimary)
                    )
                }

                // Foreground tab items responding continuously to pill proximity
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MainTab.entries.forEachIndexed { index, tab ->
                        val selected = currentTab == tab
                        val interaction = remember { MutableInteractionSource() }
                        val itemScale by animateFloatAsState(
                            targetValue = if (selected && !reducedMotion) 1.04f else 0.96f,
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                            label = "nav_item_scale"
                        )
                        val iconTint by animateColorAsState(
                            targetValue = if (selected) CinarPureWhite else CinarPureWhite.copy(alpha = 0.62f),
                            animationSpec = tween(if (reducedMotion) 80 else 200),
                            label = "nav_tint"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .cinarPressScale(interaction, 0.92f)
                                .clip(RoundedCornerShape(23.dp))
                                .clickable(interactionSource = interaction, indication = null) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectTab(tab)
                                }
                                .graphicsLayer {
                                    if (!reducedMotion) {
                                        val dist = (pagerPositionProvider() - index).absoluteValue.coerceIn(0f, 1f)
                                        val proximity = 1f - dist
                                        scaleX = 0.94f + 0.08f * proximity
                                        scaleY = 0.94f + 0.08f * proximity
                                        translationY = -2.2f * proximity * density.density
                                        alpha = 0.68f + 0.32f * proximity
                                    } else {
                                        scaleX = itemScale
                                        scaleY = itemScale
                                    }
                                }
                                .testTag("nav_tab_${tab.route}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.padding(bottom = 3.dp)
                            ) {
                                if (selected) {
                                    CinarGlowIcon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.labelEn,
                                        tint = iconTint,
                                        iconSize = 20.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.labelEn,
                                        tint = iconTint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = CinarStrings.t(tab.labelAr, tab.labelEn),
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = iconTint,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
