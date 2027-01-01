package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import coil.Coil
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.core.AccentSwatch
import com.example.core.AddonInspectionResult
import com.example.core.AnimeFranchise
import com.example.core.ArabicFontChoice
import com.example.core.BackgroundTheme
import com.example.core.CalendarItem
import com.example.core.CinemaThemePreset
import com.example.core.CinarCollection
import com.example.core.DisplaySettings
import com.example.core.Episode
import com.example.core.ExternalPlayerChoice
import com.example.core.FeatureFlags
import com.example.core.LibraryStatus
import com.example.core.MediaItem
import com.example.core.MediaType
import com.example.core.MoodPreset
import com.example.core.PersonCredit
import com.example.core.PlayerSettings
import com.example.core.PosterStyleSettings
import com.example.core.RealAvatarCategory
import com.example.core.RealAvatarOption
import com.example.core.StreamSource
import com.example.core.StudioTile
import com.example.core.SubtitleStyleSettings
import com.example.core.SubtitleTrack
import com.example.core.UiState
import com.example.data.local.AddonEntity
import com.example.data.local.CinarAppSettings
import com.example.data.local.CinarDatabase
import com.example.data.local.CinarPreferences
import com.example.data.local.CustomListEntity
import com.example.data.local.EpisodeProgressEntity
import com.example.data.local.LibraryItemEntity
import com.example.data.local.MoodHistoryEntity
import com.example.data.local.ReminderEntity
import com.example.data.local.SceneBookmarkEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.SourceHistoryEntity
import com.example.data.local.SubtitleSyncEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WatchProgressEntity
import com.example.data.remote.AddonCatalogRef
import com.example.data.remote.BulkAddonImportResult
import com.example.data.remote.MediaApiServices
import java.io.File
import com.example.data.remote.NetworkHealthResult
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import com.example.data.repository.AiBlindPick
import com.example.data.repository.AiChatMessage
import com.example.data.repository.AiDetailInsights
import com.example.data.repository.AiQuizQuestion
import com.example.data.repository.CinarAiRepository
import com.example.data.repository.CommunityReviewModel
import com.example.data.repository.FirebaseSyncRepository
import com.example.data.repository.MediaCatalogRepository
import com.example.data.repository.RoomMessageModel
import com.example.data.repository.SubtitleDiagnosticReport
import com.example.data.repository.SubtitleEngine
import com.example.data.repository.WatchRoomModel
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject

data class HomeUiState(
    val isLoading: Boolean = true,
    val isLiveLoaded: Boolean = false,
    val isTmdbActive: Boolean = false,
    val error: String? = null,
    val heroItems: List<MediaItem> = emptyList(),
    val trendingShows: List<MediaItem> = emptyList(),
    val popularMovies: List<MediaItem> = emptyList(),
    val topRatedMovies: List<MediaItem> = emptyList(),
    val topRatedSeries: List<MediaItem> = emptyList(),
    val upcomingMovies: List<MediaItem> = emptyList(),
    val classics: List<MediaItem> = emptyList(),
    val people: List<PersonCredit> = emptyList(),
    val studios: List<StudioTile> = emptyList(),
    val topAnime: List<MediaItem> = emptyList(),
    val seasonalAnime: List<MediaItem> = emptyList(),
    val animeMovies: List<MediaItem> = emptyList(),
    val cinemaPicks: List<MediaItem> = emptyList(),
    val hiddenGems: List<MediaItem> = emptyList(),
    val upcomingCalendar: List<CalendarItem> = emptyList(),
    val collections: List<CinarCollection> = emptyList(),
    val studioPreviewPosters: Map<String, List<String>> = emptyMap()
)

data class DetailUiState(
    val item: MediaItem? = null,
    val episodes: List<Episode> = emptyList(),
    val cast: List<String> = emptyList(),
    val castCredits: List<PersonCredit> = emptyList(),
    val crewCredits: List<com.example.core.CrewCredit> = emptyList(),
    val collection: com.example.core.FranchiseCollection? = null,
    val sources: List<StreamSource> = emptyList(),
    val similarItems: List<MediaItem> = emptyList(),
    val isLoadingExtras: Boolean = false,
    val isLoadingSources: Boolean = false
)

data class PlayerLaunchSession(
    val item: MediaItem,
    val episode: Episode? = null,
    val episodes: List<Episode> = emptyList(),
    val sources: List<StreamSource>,
    val initialSourceIndex: Int = 0,
    val resumePositionMs: Long = 0L
)

data class NoSourceAlert(
    val item: MediaItem,
    val externalSources: List<StreamSource> = emptyList()
)

data class PendingP2pConsent(
    val item: MediaItem,
    val episode: Episode? = null,
    val source: StreamSource,
    val sources: List<StreamSource>,
    val initialSourceIndex: Int = 0,
    val resumePositionMs: Long = 0L,
    val episodes: List<Episode> = emptyList()
)

data class NetworkHubUiState(
    val activeStudio: StudioTile? = null,
    val worksState: UiState<List<MediaItem>> = UiState.Idle
)

class CinarViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val dao = CinarDatabase.getInstance(application).dao()
    val preferences = CinarPreferences(application)
    val api = MediaApiServices()
    val catalogRepo = MediaCatalogRepository(api)
    val subtitleEngine = SubtitleEngine()
    val playbackResolver = com.example.torrent.UnifiedPlaybackResolver(application)
    private val aiRepo = CinarAiRepository()
    private val firebaseSync = FirebaseSyncRepository(application)

    // Persistent Flows
    private val _settingsLoaded = MutableStateFlow(false)
    val settingsLoaded: StateFlow<Boolean> = _settingsLoaded.asStateFlow()

    val settings: StateFlow<CinarAppSettings> = preferences.settings
        .onEach { _settingsLoaded.value = true }
        .stateIn(viewModelScope, SharingStarted.Eagerly, CinarAppSettings())

    val profiles: StateFlow<List<UserProfileEntity>> = dao.observeProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val libraryItems: StateFlow<List<LibraryItemEntity>> = dao.observeLibrary()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customLists: StateFlow<List<CustomListEntity>> = dao.observeCustomLists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val watchProgress: StateFlow<List<WatchProgressEntity>> = dao.observeWatchProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBookmarks: StateFlow<List<SceneBookmarkEntity>> = dao.observeAllBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val addons: StateFlow<List<AddonEntity>> = dao.observeAddons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reminders: StateFlow<List<ReminderEntity>> = dao.observeReminders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchHistory: StateFlow<List<SearchHistoryEntity>> = dao.observeSearchHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val subtitleSyncProfiles: StateFlow<List<SubtitleSyncEntity>> = dao.observeSubtitleSyncProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sourceHistory: StateFlow<List<SourceHistoryEntity>> = dao.observeSourceHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val moodHistory: StateFlow<List<MoodHistoryEntity>> = dao.observeMoodHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Home & Catalog State
    private val _homeState = MutableStateFlow(HomeUiState())
    val homeState: StateFlow<HomeUiState> = _homeState.asStateFlow()

    // Detail State + Navigation Back Stack
    private val detailStack = mutableListOf<DetailUiState>()
    private val _detailState = MutableStateFlow(DetailUiState())
    val detailState: StateFlow<DetailUiState> = _detailState.asStateFlow()
    private val _canPopDetail = MutableStateFlow(false)
    val canPopDetail: StateFlow<Boolean> = _canPopDetail.asStateFlow()

    // Cached real Gemini AI insights per mediaId
    private val insightsCache = mutableMapOf<String, AiDetailInsights>()
    private val _detailInsightsState = MutableStateFlow<UiState<AiDetailInsights>>(UiState.Idle)
    val detailInsightsState: StateFlow<UiState<AiDetailInsights>> = _detailInsightsState.asStateFlow()

    private val _episodeProgress = MutableStateFlow<List<EpisodeProgressEntity>>(emptyList())
    val episodeProgress: StateFlow<List<EpisodeProgressEntity>> = _episodeProgress.asStateFlow()
    private var episodeObserverJob: Job? = null

    // Quick Preview Sheet State
    private val _quickPreviewItem = MutableStateFlow<MediaItem?>(null)
    val quickPreviewItem: StateFlow<MediaItem?> = _quickPreviewItem.asStateFlow()

    // Active Player Session & Honest No-Source Alert
    private val _playerSession = MutableStateFlow<PlayerLaunchSession?>(null)
    val playerSession: StateFlow<PlayerLaunchSession?> = _playerSession.asStateFlow()

    private val _isPlayerMinimized = MutableStateFlow(false)
    val isPlayerMinimized: StateFlow<Boolean> = _isPlayerMinimized.asStateFlow()

    private val _minimizedPosMs = MutableStateFlow(0L)
    val minimizedPosMs: StateFlow<Long> = _minimizedPosMs.asStateFlow()

    private val _minimizedDurMs = MutableStateFlow(0L)
    val minimizedDurMs: StateFlow<Long> = _minimizedDurMs.asStateFlow()

    private val _noSourceAlert = MutableStateFlow<NoSourceAlert?>(null)
    val noSourceAlert: StateFlow<NoSourceAlert?> = _noSourceAlert.asStateFlow()

    fun dismissNoSourceAlert() { _noSourceAlert.value = null }

    private val _pendingP2pConsent = MutableStateFlow<PendingP2pConsent?>(null)
    val pendingP2pConsent: StateFlow<PendingP2pConsent?> = _pendingP2pConsent.asStateFlow()

    private val _p2pConsentApprovedForSession = MutableStateFlow(false)
    val p2pConsentApprovedForSession: StateFlow<Boolean> = _p2pConsentApprovedForSession.asStateFlow()

    fun approveP2pForSession(rememberForSession: Boolean) {
        _p2pConsentApprovedForSession.value = true
        if (rememberForSession) {
            viewModelScope.launch {
                preferences.updatePlayerSettings { it.copy(p2pPermanentConsent = true) }
            }
        }
    }

    fun dismissPendingP2pConsent() {
        _pendingP2pConsent.value = null
    }

    fun confirmPendingP2pConsent(rememberForSession: Boolean) {
        val pending = _pendingP2pConsent.value ?: return
        _pendingP2pConsent.value = null
        _p2pConsentApprovedForSession.value = true
        viewModelScope.launch {
            if (rememberForSession) {
                preferences.updatePlayerSettings { it.copy(p2pPermanentConsent = true) }
            }
            val enabledAddons = dao.getEnabledAddons()
            launchPreparedPlayerSession(
                item = pending.item,
                episode = pending.episode,
                episodes = pending.episodes,
                finalSources = pending.sources,
                startIndex = pending.initialSourceIndex,
                resumePos = pending.resumePositionMs,
                enabledAddons = enabledAddons
            )
        }
    }

    // Direct YouTube Trailer Launch Events
    private val _youtubeTrailerEvents = MutableSharedFlow<Triple<String?, String, String>>(extraBufferCapacity = 4)
    val youtubeTrailerEvents: SharedFlow<Triple<String?, String, String>> = _youtubeTrailerEvents.asSharedFlow()

    private val _showTrailerSheet = MutableStateFlow(false)
    val showTrailerSheet: StateFlow<Boolean> = _showTrailerSheet.asStateFlow()

    private val _trailerTitle = MutableStateFlow("")
    val trailerTitle: StateFlow<String> = _trailerTitle.asStateFlow()

    private val _trailerState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val trailerState: StateFlow<UiState<String>> = _trailerState.asStateFlow()

    private val _trailerCandidates = MutableStateFlow<List<String>>(emptyList())
    val trailerCandidates: StateFlow<List<String>> = _trailerCandidates.asStateFlow()
    private var trailerJob: Job? = null

    // Subtitle Engine Active Tracks
    private val _availableSubtitles = MutableStateFlow<List<SubtitleTrack>>(emptyList())
    val availableSubtitles: StateFlow<List<SubtitleTrack>> = _availableSubtitles.asStateFlow()

    private val _primarySubtitle = MutableStateFlow<SubtitleTrack?>(null)
    val primarySubtitle: StateFlow<SubtitleTrack?> = _primarySubtitle.asStateFlow()

    private val _secondarySubtitle = MutableStateFlow<SubtitleTrack?>(null)
    val secondarySubtitle: StateFlow<SubtitleTrack?> = _secondarySubtitle.asStateFlow()

    private val _lastSubtitleReport = MutableStateFlow<SubtitleDiagnosticReport?>(null)
    val lastSubtitleReport: StateFlow<SubtitleDiagnosticReport?> = _lastSubtitleReport.asStateFlow()

    // Search State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<UiState<List<MediaItem>>>(UiState.Idle)
    val searchResults: StateFlow<UiState<List<MediaItem>>> = _searchResults.asStateFlow()

    // Dedicated Network & Studio Hub State
    private val studioWorksCache = mutableMapOf<String, List<MediaItem>>()
    private var networkHubJob: Job? = null
    private val _networkHubState = MutableStateFlow(NetworkHubUiState())
    val networkHubState: StateFlow<NetworkHubUiState> = _networkHubState.asStateFlow()

    // Discover Mood State
    private val _selectedMood = MutableStateFlow<MoodPreset?>(null)
    val selectedMood: StateFlow<MoodPreset?> = _selectedMood.asStateFlow()

    // AI State
    private val _aiChatMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val aiChatMessages: StateFlow<List<AiChatMessage>> = _aiChatMessages.asStateFlow()

    private val _aiStreamingState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val aiStreamingState: StateFlow<UiState<String>> = _aiStreamingState.asStateFlow()

    private val _blindPickState = MutableStateFlow<UiState<AiBlindPick>>(UiState.Idle)
    val blindPickState: StateFlow<UiState<AiBlindPick>> = _blindPickState.asStateFlow()

    private val _blindPickMedia = MutableStateFlow<MediaItem?>(null)
    val blindPickMedia: StateFlow<MediaItem?> = _blindPickMedia.asStateFlow()

    private val _quizState = MutableStateFlow<UiState<AiQuizQuestion>>(UiState.Idle)
    val quizState: StateFlow<UiState<AiQuizQuestion>> = _quizState.asStateFlow()

    private val _aiDeepMode = MutableStateFlow(false)
    val aiDeepMode: StateFlow<Boolean> = _aiDeepMode.asStateFlow()

    private val _isAiStreaming = MutableStateFlow(false)
    val isAiStreaming: StateFlow<Boolean> = _isAiStreaming.asStateFlow()

    private var activeAiJob: Job? = null
    private var lastAiPromptPair: Pair<String, String>? = null

    // Addon Hub State
    private val _addonInspectionState = MutableStateFlow<UiState<AddonInspectionResult>>(UiState.Idle)
    val addonInspectionState: StateFlow<UiState<AddonInspectionResult>> = _addonInspectionState.asStateFlow()

    private val _bulkImportState = MutableStateFlow<UiState<BulkAddonImportResult>>(UiState.Idle)
    val bulkImportState: StateFlow<UiState<BulkAddonImportResult>> = _bulkImportState.asStateFlow()

    private val _addonCatalogPreviewTitle = MutableStateFlow("")
    val addonCatalogPreviewTitle: StateFlow<String> = _addonCatalogPreviewTitle.asStateFlow()

    private val _addonCatalogPreviewState = MutableStateFlow<UiState<List<MediaItem>>>(UiState.Idle)
    val addonCatalogPreviewState: StateFlow<UiState<List<MediaItem>>> = _addonCatalogPreviewState.asStateFlow()

    // Network Test & Toast Message
    private val _networkHealth = MutableStateFlow<NetworkHealthResult?>(null)
    val networkHealth: StateFlow<NetworkHealthResult?> = _networkHealth.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Real Non-AI Profile Avatars (Movies & TV Stars + Per-Anime Franchises)
    private val realAvatarCache = object : LinkedHashMap<String, List<RealAvatarOption>>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<RealAvatarOption>>?): Boolean = size > 32
    }
    private val _realAvatars = MutableStateFlow<List<RealAvatarOption>>(emptyList())
    val realAvatars: StateFlow<List<RealAvatarOption>> = _realAvatars.asStateFlow()
    private val _realAvatarsLoading = MutableStateFlow(false)
    val realAvatarsLoading: StateFlow<Boolean> = _realAvatarsLoading.asStateFlow()

    private val _franchiseAvatars = MutableStateFlow<Map<String, List<RealAvatarOption>>>(emptyMap())
    val franchiseAvatars: StateFlow<Map<String, List<RealAvatarOption>>> = _franchiseAvatars.asStateFlow()
    private val _loadingFranchiseId = MutableStateFlow<String?>(null)
    val loadingFranchiseId: StateFlow<String?> = _loadingFranchiseId.asStateFlow()

    private val aiPosterCache = object : LinkedHashMap<String, MediaItem>(40, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, MediaItem>?): Boolean = size > 40
    }
    private var avatarLoadJob: Job? = null
    private var franchisePreloadJob: Job? = null

    // Optional Firebase Auth & Cloud Features
    private val _firebaseUser = MutableStateFlow<FirebaseUser?>(null)
    val firebaseUser: StateFlow<FirebaseUser?> = _firebaseUser.asStateFlow()

    private val _watchRooms = MutableStateFlow<List<WatchRoomModel>>(emptyList())
    val watchRooms: StateFlow<List<WatchRoomModel>> = _watchRooms.asStateFlow()

    private val _publicReviews = MutableStateFlow<List<CommunityReviewModel>>(emptyList())
    val publicReviews: StateFlow<List<CommunityReviewModel>> = _publicReviews.asStateFlow()

    // Live Watch Room State
    private val _activeRoomId = MutableStateFlow<String?>(null)
    val activeRoomId: StateFlow<String?> = _activeRoomId.asStateFlow()

    private val _activeRoom = MutableStateFlow<WatchRoomModel?>(null)
    val activeRoom: StateFlow<WatchRoomModel?> = _activeRoom.asStateFlow()

    private val _roomMessages = MutableStateFlow<List<RoomMessageModel>>(emptyList())
    val roomMessages: StateFlow<List<RoomMessageModel>> = _roomMessages.asStateFlow()

    private var roomsJob: Job? = null
    private var reviewsJob: Job? = null
    private var activeRoomJob: Job? = null
    private var roomMessagesJob: Job? = null

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val saved = preferences.settings.first()
            preferences.ensureQuietLuxuryV3Migration()
            ensureOfficialOpenSubtitlesV3Seeded()
            _firebaseUser.value = firebaseSync.currentUser
            if (saved.displaySettings.customTmdbKey.isNotBlank()) {
                api.setCustomTmdbKey(saved.displaySettings.customTmdbKey)
            }
            loadCatalog()
        }
    }

    private suspend fun ensureOfficialOpenSubtitlesV3Seeded() {
        runCatching {
            val current = dao.observeAddons().first()
            val hasCore = current.any { isCoreAddon(it) }
            if (!hasCore) {
                dao.upsertAddon(
                    AddonEntity(
                        id = OPENSUBTITLES_V3_ID,
                        manifestUrl = OPENSUBTITLES_V3_URL,
                        name = "OpenSubtitles v3",
                        version = "1.0.0",
                        description = if (settings.value.isArabic) {
                            "إضافة الترجمة الرسمية الأساسية عبر OpenSubtitles.com — متوفرة افتراضياً ويمكنك تفعيلها أو إيقافها فقط."
                        } else {
                            "Official built-in subtitle addon powered by OpenSubtitles.com. Toggle on or off anytime."
                        },
                        typesCsv = "movie,series",
                        resourcesCsv = "subtitles",
                        priority = 0,
                        enabled = true,
                        lastStatus = "Healthy",
                        latencyMs = 0,
                        errorLog = "",
                        developerInfo = "Official Stremio Core Addon",
                        permissionsCsv = "subtitles",
                        versionHistoryCsv = "1.0.0",
                        installedAt = System.currentTimeMillis(),
                        logoUrl = null,
                        idPrefixesCsv = "tt",
                        catalogsJson = "[]"
                    )
                )
            }
        }
    }

    fun isCoreAddon(addon: AddonEntity): Boolean =
        addon.id.equals(OPENSUBTITLES_V3_ID, ignoreCase = true) ||
            addon.manifestUrl.contains("opensubtitles-v3.strem.io", ignoreCase = true)

    fun loadRealAvatars(category: RealAvatarCategory, query: String = "") {
        val cleanQuery = query.trim()
        val cacheKey = "${category.name}:${cleanQuery.lowercase()}"
        avatarLoadJob?.cancel()
        avatarLoadJob = viewModelScope.launch {
            realAvatarCache[cacheKey]?.takeIf { it.isNotEmpty() }?.let { cached ->
                _realAvatars.value = cached
                _realAvatarsLoading.value = false
                return@launch
            }
            if (category != RealAvatarCategory.ALL) {
                _realAvatars.value = _realAvatars.value.filter { it.category == category }
            }
            _realAvatarsLoading.value = true
            val results = withContext(Dispatchers.IO) {
                when (category) {
                    RealAvatarCategory.ACTOR -> api.fetchRealActorAvatars(cleanQuery)
                    RealAvatarCategory.ANIME -> api.fetchRealAnimeAvatars(cleanQuery)
                    RealAvatarCategory.ALL -> coroutineScope {
                        val a = async { api.fetchRealActorAvatars(cleanQuery) }
                        val b = async { api.fetchRealAnimeAvatars(cleanQuery) }
                        val actors = a.await().take(14)
                        val anime = b.await().take(14)
                        buildList {
                            val max = maxOf(actors.size, anime.size)
                            for (i in 0 until max) {
                                if (i < anime.size) add(anime[i])
                                if (i < actors.size) add(actors[i])
                            }
                        }
                    }
                }
            }
            if (results.isNotEmpty()) {
                realAvatarCache[cacheKey] = results
            }
            _realAvatars.value = results
            _realAvatarsLoading.value = false
        }
    }

    fun loadFranchiseAvatars(franchise: AnimeFranchise) {
        if (_franchiseAvatars.value[franchise.id]?.isNotEmpty() == true) return
        viewModelScope.launch {
            _loadingFranchiseId.value = franchise.id
            val fetched = withContext(Dispatchers.IO) {
                api.fetchAnimeFranchiseCharacters(franchise, limit = 12)
            }
            if (fetched.isNotEmpty()) {
                _franchiseAvatars.value = _franchiseAvatars.value + (franchise.id to fetched)
            }
            if (_loadingFranchiseId.value == franchise.id) {
                _loadingFranchiseId.value = null
            }
        }
    }

    fun preloadTopFranchises() {
        if (franchisePreloadJob?.isActive == true) return
        val toLoad = AnimeFranchise.entries.filter { _franchiseAvatars.value[it.id].isNullOrEmpty() }
        if (toLoad.isEmpty()) return
        franchisePreloadJob = viewModelScope.launch {
            // Load top 6 immediately in parallel, then remaining franchises
            val firstBatch = toLoad.take(6)
            val secondBatch = toLoad.drop(6)
            val loadedFirst = withContext(Dispatchers.IO) {
                coroutineScope {
                    firstBatch.map { fr ->
                        async { fr.id to api.fetchAnimeFranchiseCharacters(fr, limit = 10) }
                    }.awaitAll()
                }
            }.filter { it.second.isNotEmpty() }.toMap()
            if (loadedFirst.isNotEmpty()) {
                _franchiseAvatars.value = _franchiseAvatars.value + loadedFirst
            }
            if (secondBatch.isNotEmpty()) {
                val loadedSecond = withContext(Dispatchers.IO) {
                    coroutineScope {
                        secondBatch.map { fr ->
                            async { fr.id to api.fetchAnimeFranchiseCharacters(fr, limit = 10) }
                        }.awaitAll()
                    }
                }.filter { it.second.isNotEmpty() }.toMap()
                if (loadedSecond.isNotEmpty()) {
                    _franchiseAvatars.value = _franchiseAvatars.value + loadedSecond
                }
            }
        }
    }

    fun switchProfile(profile: UserProfileEntity) {
        viewModelScope.launch {
            val prefsStore = getApplication<Application>().getSharedPreferences("cinar_profile_presets", android.content.Context.MODE_PRIVATE)
            val prevId = settings.value.activeProfileId
            // Persist current profile's playback preset before switching
            val curPlayer = settings.value.playerSettings
            val curSub = settings.value.subtitleSettings
            prefsStore.edit()
                .putFloat("speed_$prevId", curPlayer.defaultSpeed)
                .putBoolean("hdr_$prevId", curPlayer.hdrCinemaMode)
                .putBoolean("audio_$prevId", curPlayer.cinemaAudioMode)
                .putFloat("sub_size_$prevId", curSub.fontSizeSp)
                .apply()

            preferences.setActiveProfileId(profile.id)
            preferences.setProfileName(profile.displayName)
            preferences.setWatchGoal(profile.monthlyGoal)

            // Restore target profile's playback preset if saved
            if (prefsStore.contains("speed_${profile.id}")) {
                val spd = prefsStore.getFloat("speed_${profile.id}", 1.0f)
                val hdr = prefsStore.getBoolean("hdr_${profile.id}", curPlayer.hdrCinemaMode)
                val aud = prefsStore.getBoolean("audio_${profile.id}", curPlayer.cinemaAudioMode)
                val subSz = prefsStore.getFloat("sub_size_${profile.id}", curSub.fontSizeSp)
                preferences.updatePlayerSettings { it.copy(defaultSpeed = spd, hdrCinemaMode = hdr, cinemaAudioMode = aud) }
                preferences.updateSubtitleSettings { it.copy(fontSizeSp = subSz) }
            }
            showToast(
                if (settings.value.isArabic) "تم التبديل إلى حساب ${profile.displayName}"
                else "Switched to ${profile.displayName}"
            )
        }
    }

    fun saveProfile(
        existingId: String?,
        displayName: String,
        username: String,
        bio: String,
        avatarResName: String,
        pickedPhotoUri: Uri?,
        avatarRemoteUrl: String? = null,
        pinCode: String,
        isKidsMode: Boolean,
        genres: List<String>,
        monthlyGoal: Int,
        onSaved: ((UserProfileEntity) -> Unit)? = null
    ) {
        viewModelScope.launch {
            try {
                val safeName = displayName.trim().ifBlank {
                    if (settings.value.isArabic) "مشاهد سينار" else "CINAR Viewer"
                }.take(30)
                val safeHandle = username.trim().removePrefix("@").ifBlank {
                    safeName.lowercase().replace(Regex("[^a-z0-9_]"), "_").ifBlank { "cinar_user" }
                }.take(20)
                val profileId = existingId ?: "profile_${System.currentTimeMillis()}"
                val prev = dao.getAllProfilesSync().firstOrNull { it.id == profileId }
                var finalPhotoPath = prev?.avatarFilePath
                var finalRemoteUrl = avatarRemoteUrl?.takeIf { it.startsWith("http") } ?: prev?.avatarRemoteUrl

                if (pickedPhotoUri != null) {
                    val copied = copyAvatarToInternalStorage(getApplication(), profileId, pickedPhotoUri)
                    if (copied != null) {
                        finalPhotoPath = copied
                        finalRemoteUrl = null
                    }
                } else if (avatarRemoteUrl != null && avatarRemoteUrl.startsWith("http")) {
                    finalRemoteUrl = avatarRemoteUrl
                    finalPhotoPath = null
                } else if (prev != null && avatarResName != prev.avatarResName) {
                    finalPhotoPath = null
                    finalRemoteUrl = null
                }

                val entity = UserProfileEntity(
                    id = profileId,
                    displayName = safeName,
                    username = safeHandle,
                    bio = bio.trim().take(100),
                    avatarResName = avatarResName,
                    avatarFilePath = finalPhotoPath,
                    avatarRemoteUrl = finalRemoteUrl,
                    pinCode = pinCode,
                    isKidsMode = isKidsMode,
                    favoriteGenresCsv = genres.joinToString(","),
                    monthlyGoal = monthlyGoal.coerceIn(1, 200),
                    createdAt = prev?.createdAt ?: System.currentTimeMillis()
                )
                dao.upsertProfile(entity)
                preferences.setActiveProfileId(entity.id)
                preferences.setProfileName(entity.displayName)
                preferences.setWatchGoal(entity.monthlyGoal)
                onSaved?.invoke(entity)
                showToast(
                    if (existingId == null) {
                        if (settings.value.isArabic) "تم إنشاء بروفايل ${entity.displayName}" else "Profile ${entity.displayName} created"
                    } else {
                        if (settings.value.isArabic) "تم تحديث بروفايل ${entity.displayName}" else "Profile ${entity.displayName} updated"
                    }
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                Log.e("CinarViewModel", "Failed saving profile", e)
                showToast(
                    if (settings.value.isArabic) "تعذّر حفظ البروفايل، حاول مجدداً"
                    else "Could not save profile, please try again"
                )
            }
        }
    }

    fun completeSelfProfileAndOnboarding(
        displayName: String,
        username: String,
        bio: String,
        avatarResName: String,
        pickedPhotoUri: Uri?,
        avatarRemoteUrl: String?,
        pinCode: String,
        isKidsMode: Boolean,
        genres: List<String>,
        isArabic: Boolean,
        monthlyGoal: Int
    ) {
        viewModelScope.launch {
            val cleanName = displayName.trim().ifBlank { if (isArabic) "مشاهد سينار" else "CINAR Viewer" }.take(30)
            val cleanHandle = username.trim().removePrefix("@").ifBlank {
                cleanName.lowercase().replace(Regex("[^a-z0-9_]"), "_").ifBlank { "cinar_user" }
            }.take(20)
            val profileId = "profile_${System.currentTimeMillis()}"
            try {
                val localPhoto = if (pickedPhotoUri != null) {
                    copyAvatarToInternalStorage(getApplication(), profileId, pickedPhotoUri)
                } else null
                val remote = if (localPhoto == null) avatarRemoteUrl?.takeIf { it.startsWith("http") } else null

                val entity = UserProfileEntity(
                    id = profileId,
                    displayName = cleanName,
                    username = cleanHandle,
                    bio = bio.trim().take(100),
                    avatarResName = avatarResName,
                    avatarFilePath = localPhoto,
                    avatarRemoteUrl = remote,
                    pinCode = pinCode,
                    isKidsMode = isKidsMode,
                    favoriteGenresCsv = genres.joinToString(","),
                    monthlyGoal = monthlyGoal.coerceIn(1, 200)
                )
                dao.upsertProfile(entity)
                preferences.completeOnboardingWithProfile(
                    profileId = entity.id,
                    displayName = entity.displayName,
                    genres = genres,
                    isArabic = isArabic,
                    goal = monthlyGoal,
                    spotlightCompleted = false
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                Log.e("CinarViewModel", "Failed completing onboarding profile", e)
                runCatching {
                    preferences.completeOnboardingWithProfile(
                        profileId = profileId,
                        displayName = cleanName,
                        genres = genres,
                        isArabic = isArabic,
                        goal = monthlyGoal,
                        spotlightCompleted = false
                    )
                }
            }
        }
    }

    fun deleteProfile(id: String) {
        viewModelScope.launch {
            try {
                val all = dao.getAllProfilesSync()
                if (all.size <= 1) return@launch
                dao.deleteProfile(id)
                val remaining = all.filterNot { it.id == id }
                if (settings.value.activeProfileId == id && remaining.isNotEmpty()) {
                    val next = remaining.first()
                    preferences.setActiveProfileId(next.id)
                    preferences.setProfileName(next.displayName)
                }
                showToast(if (settings.value.isArabic) "تم حذف البروفايل" else "Profile deleted")
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                Log.e("CinarViewModel", "Failed deleting profile", e)
            }
        }
    }

    private suspend fun copyAvatarToInternalStorage(context: Context, profileId: String, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.filesDir, "avatars").apply { mkdirs() }
                val dest = File(dir, "${profileId}_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                } ?: return@withContext null
                dest.absolutePath
            }.getOrNull()
        }

    override fun onCleared() {
        super.onCleared()
    }

    private fun startCloudObservers() {
        roomsJob?.cancel()
        roomsJob = viewModelScope.launch {
            firebaseSync.observeMyWatchRooms()
                .catch { e -> Log.w("CinarVM", "WatchRooms stream ended: ${e.message}") }
                .collect { _watchRooms.value = it }
        }
        reviewsJob?.cancel()
        reviewsJob = viewModelScope.launch {
            firebaseSync.observePublicReviews()
                .catch { e -> Log.w("CinarVM", "Reviews stream ended: ${e.message}") }
                .collect { _publicReviews.value = it }
        }
    }

    fun syncAllFromCloud() {
        if (firebaseSync.currentUser == null) return
        viewModelScope.launch {
            firebaseSync.pullLibrary().onSuccess { remoteItems ->
                val localList = dao.getAllLibrarySync()
                val localById = localList.associateBy { it.mediaId }
                val remoteById = remoteItems.associateBy { it.mediaId }
                var merged = 0
                remoteItems.forEach { cloud ->
                    val existing = localById[cloud.mediaId]
                    val remoteTs = (cloud.updatedAt?.seconds ?: 0L) * 1000L
                    if (existing == null || remoteTs > existing.updatedAt) {
                        dao.upsertLibraryItem(
                            LibraryItemEntity(
                                mediaId = cloud.mediaId,
                                title = cloud.title,
                                originalTitle = existing?.originalTitle ?: cloud.title,
                                mediaType = cloud.mediaType,
                                posterUrl = cloud.posterUrl ?: existing?.posterUrl,
                                backdropUrl = existing?.backdropUrl?.takeIf { it.isNotBlank() && it != existing.posterUrl },
                                rating = cloud.rating,
                                year = existing?.year ?: 2024,
                                country = existing?.country ?: "",
                                genresCsv = existing?.genresCsv ?: "",
                                listStatus = cloud.listStatus,
                                customListId = existing?.customListId,
                                personalRating = cloud.personalRating,
                                journalNote = cloud.journalNote,
                                moodTag = existing?.moodTag ?: "",
                                addedAt = (cloud.createdAt?.seconds ?: 0L) * 1000L,
                                updatedAt = remoteTs.coerceAtLeast(System.currentTimeMillis())
                            )
                        )
                        merged++
                    }
                }
                // Two-way upload: push local items missing or newer on device to Firestore
                var pushed = 0
                localList.forEach { local ->
                    val remote = remoteById[local.mediaId]
                    val remoteTs = (remote?.updatedAt?.seconds ?: 0L) * 1000L
                    if (remote == null || local.updatedAt > remoteTs + 2_000L) {
                        firebaseSync.syncLibraryItem(
                            mediaId = local.mediaId,
                            title = local.title,
                            mediaType = local.mediaType,
                            posterUrl = local.posterUrl,
                            rating = local.rating,
                            listStatus = local.listStatus,
                            personalRating = local.personalRating,
                            journalNote = local.journalNote
                        ).onSuccess { pushed++ }
                    }
                }
                if (merged > 0 || pushed > 0) {
                    showToast(
                        if (settings.value.isArabic) "تمت المزامنة السحابية (↓$merged / ↑$pushed)"
                        else "Cloud sync complete (↓$merged / ↑$pushed)"
                    )
                }
            }
            firebaseSync.pullProgress().onSuccess { remoteProg ->
                remoteProg.forEach { cloud ->
                    val existing = dao.getProgress(cloud.mediaId)
                    val remoteTs = (cloud.updatedAt?.seconds ?: 0L) * 1000L
                    if (existing == null || remoteTs > existing.updatedAt) {
                        dao.upsertProgress(
                            WatchProgressEntity(
                                mediaId = cloud.mediaId,
                                title = cloud.title,
                                posterUrl = existing?.posterUrl,
                                mediaType = existing?.mediaType ?: "MOVIE",
                                positionMs = cloud.positionMs,
                                durationMs = cloud.durationMs,
                                season = cloud.season,
                                episode = cloud.episode,
                                sourceName = existing?.sourceName ?: "Cloud Sync",
                                sourceUrl = existing?.sourceUrl ?: "",
                                playbackSpeed = existing?.playbackSpeed ?: 1.0f,
                                audioDelayMs = existing?.audioDelayMs ?: 0L,
                                updatedAt = remoteTs.coerceAtLeast(System.currentTimeMillis())
                            )
                        )
                    }
                }
            }
            firebaseSync.pullThemePreference().onSuccess { remoteToken ->
                val decoded = decodeCompactCloudThemeToken(remoteToken)
                if (decoded != null) {
                    preferences.setThemePreset(decoded.preset)
                    preferences.setArabic(decoded.isArabic)
                    preferences.updateDisplaySettings { cur ->
                        cur.copy(
                            backgroundTheme = decoded.backgroundTheme,
                            accentSwatch = decoded.accentSwatch
                        )
                    }
                } else if (remoteToken.isNullOrBlank() || remoteToken == "VIOLET_CYAN") {
                    firebaseSync.syncThemePreference(encodeCompactCloudThemeToken(settings.value))
                }
            }
        }
    }

    fun clearToast() { _toastMessage.value = null }
    fun showToast(msg: String) { _toastMessage.value = msg }

    fun loadCatalog() {
        viewModelScope.launch {
            _homeState.value = _homeState.value.copy(isLoading = true, error = null)
            try {
                val localLib = dao.getAllLibrarySync()
                val snapshot = catalogRepo.loadHomeCatalog(localLib)
                _homeState.value = HomeUiState(
                    isLoading = false,
                    isLiveLoaded = snapshot.isLiveLoaded,
                    isTmdbActive = snapshot.isTmdbActive,
                    heroItems = snapshot.heroItems,
                    trendingShows = snapshot.trendingShows,
                    popularMovies = snapshot.popularMovies,
                    topRatedMovies = snapshot.topRatedMovies,
                    topRatedSeries = snapshot.topRatedSeries,
                    upcomingMovies = snapshot.upcomingMovies,
                    classics = snapshot.classics,
                    people = snapshot.people,
                    studios = snapshot.studios,
                    topAnime = snapshot.topAnime,
                    seasonalAnime = snapshot.seasonalAnime,
                    animeMovies = snapshot.animeMovies,
                    cinemaPicks = snapshot.cinemaPicks,
                    hiddenGems = snapshot.hiddenGems,
                    upcomingCalendar = snapshot.upcomingCalendar,
                    collections = snapshot.collections,
                    studioPreviewPosters = snapshot.studioPreviewPosters
                )
                // Adaptive network/RAM-aware preloading with exact cache keys matching CinarArtworkImage
                com.example.core.TmdbImageOptimizer.preloadPosters(
                    urls = snapshot.heroItems.take(4).mapNotNull { it.backdropUrl },
                    targetWidthPx = 720,
                    isBackdrop = true
                )
                com.example.core.TmdbImageOptimizer.preloadPosters(
                    urls = snapshot.heroItems.take(4).mapNotNull { it.titleLogoUrl },
                    targetWidthPx = 500,
                    isBackdrop = false
                )
                com.example.core.TmdbImageOptimizer.preloadPosters(
                    urls = (
                        snapshot.heroItems.take(4).mapNotNull { it.posterUrl } +
                            snapshot.popularMovies.take(10).mapNotNull { it.posterUrl } +
                            snapshot.trendingShows.take(10).mapNotNull { it.posterUrl } +
                            snapshot.topAnime.take(8).mapNotNull { it.posterUrl }
                        ),
                    targetWidthPx = 342,
                    isBackdrop = false
                )
                // Non-blocking background hydration for Arabic TMDB posters, hero logos & live studio collages
                launch(Dispatchers.IO) {
                    val preferAr = settings.value.posterSettings.preferArabicPosters
                    val hydrated = runCatching { catalogRepo.hydrateHomeExtras(snapshot, preferAr) }.getOrNull()
                        ?: return@launch
                    _homeState.value = _homeState.value.copy(
                        heroItems = hydrated.heroItems,
                        trendingShows = hydrated.trendingShows,
                        popularMovies = hydrated.popularMovies,
                        topRatedMovies = hydrated.topRatedMovies,
                        topRatedSeries = hydrated.topRatedSeries,
                        studioPreviewPosters = hydrated.studioPreviewPosters
                    )
                    com.example.core.TmdbImageOptimizer.preloadPosters(
                        urls = hydrated.heroItems.take(4).mapNotNull { it.titleLogoUrl },
                        targetWidthPx = 500,
                        isBackdrop = false
                    )
                    com.example.core.TmdbImageOptimizer.preloadPosters(
                        urls = (
                            hydrated.popularMovies.take(8).mapNotNull { it.posterUrl } +
                                hydrated.trendingShows.take(8).mapNotNull { it.posterUrl }
                            ),
                        targetWidthPx = 342,
                        isBackdrop = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _homeState.value = _homeState.value.copy(
                    isLoading = false,
                    error = e.localizedMessage ?: "Failed to load catalog",
                    heroItems = catalogRepo.openCinemaCatalog,
                    cinemaPicks = catalogRepo.openCinemaCatalog
                )
            }
        }
    }

    fun allLoadedMedia(): List<MediaItem> {
        val h = _homeState.value
        return (h.popularMovies + h.trendingShows + h.topRatedMovies + h.topRatedSeries + h.classics + h.cinemaPicks + h.topAnime + h.seasonalAnime + h.animeMovies + h.upcomingMovies)
            .distinctBy { it.id }
    }

    fun openQuickPreview(item: MediaItem) {
        if (settings.value.featureFlags.enableQuickPreview) {
            _quickPreviewItem.value = item
        } else {
            openDetails(item)
        }
    }

    fun dismissQuickPreview() { _quickPreviewItem.value = null }

    fun openTrailer(item: MediaItem) {
        trailerJob?.cancel()
        _showTrailerSheet.value = false
        val presetUrl = item.trailerUrl?.trim()?.takeIf { it.isNotBlank() }
        if (presetUrl != null) {
            _youtubeTrailerEvents.tryEmit(Triple(presetUrl, item.title, item.originalTitle))
            return
        }
        showToast(if (settings.value.isArabic) "جارٍ فتح الإعلان في يوتيوب..." else "Opening trailer on YouTube...")
        trailerJob = viewModelScope.launch {
            val candidates = withTimeoutOrNull(2200L) {
                withContext(Dispatchers.IO) {
                    runCatching { catalogRepo.resolveTrailerCandidates(item) }.getOrDefault(emptyList())
                }
            }.orEmpty()
            _youtubeTrailerEvents.tryEmit(Triple(candidates.firstOrNull(), item.title, item.originalTitle))
        }
    }

    fun dismissTrailer() {
        trailerJob?.cancel()
        _showTrailerSheet.value = false
        _trailerState.value = UiState.Idle
        _trailerCandidates.value = emptyList()
    }

    suspend fun resolveTrailerUrlDirect(item: MediaItem): String? = withContext(Dispatchers.IO) {
        item.trailerUrl?.takeIf { it.isNotBlank() } ?: catalogRepo.resolveTrailerUrl(item)
    }

    suspend fun resolveTrailerCandidatesDirect(item: MediaItem): List<String> = withContext(Dispatchers.IO) {
        catalogRepo.resolveTrailerCandidates(item)
    }

    suspend fun resolveDirectTrailerStreamDirect(item: MediaItem): String? = withContext(Dispatchers.IO) {
        catalogRepo.resolvePlayableTrailerVideoUrl(item)
    }

    fun toggleFollowPerson(personName: String) {
        val clean = personName.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            val followed = preferences.toggleFollowPerson(clean)
            showToast(
                if (settings.value.isArabic) {
                    if (followed) "تمت متابعة $clean — ستظهر أعماله في ترشيحاتك" else "تم إلغاء متابعة $clean"
                } else {
                    if (followed) "Following $clean — works prioritized in For You" else "Unfollowed $clean"
                }
            )
        }
    }

    fun openDetails(item: MediaItem, pushToStack: Boolean = false) {
        _quickPreviewItem.value = null
        if (pushToStack && _detailState.value.item != null && _detailState.value.item?.id != item.id) {
            detailStack.add(_detailState.value)
            _canPopDetail.value = detailStack.isNotEmpty()
        } else if (!pushToStack) {
            detailStack.clear()
            _canPopDetail.value = false
        }
        val all = allLoadedMedia()
        val similar = all.filter { it.id != item.id && it.genres.any { g -> item.genres.contains(g) } }
            .take(10)
            .ifEmpty { all.filter { it.id != item.id }.take(8) }

        _detailState.value = DetailUiState(
            item = item,
            similarItems = similar,
            isLoadingExtras = true,
            isLoadingSources = true
        )

        val cachedInsights = insightsCache[item.id]
        _detailInsightsState.value = if (cachedInsights != null) {
            UiState.Success(cachedInsights)
        } else {
            UiState.Idle
        }

        episodeObserverJob?.cancel()
        episodeObserverJob = viewModelScope.launch {
            dao.observeEpisodes(item.id).collect { _episodeProgress.value = it }
        }

        viewModelScope.launch {
            coroutineScope {
                val enrichDef = async {
                    runCatching { catalogRepo.enrichItemArtwork(item, preferArabic = settings.value.isArabic) }
                        .getOrDefault(item)
                }
                val epsDef = async {
                    runCatching { catalogRepo.loadEpisodesFor(item) }.getOrDefault(emptyList())
                }
                val castDef = async {
                    runCatching { catalogRepo.loadCastCreditsFor(item) }.getOrDefault(emptyList())
                }
                val crewDef = async {
                    runCatching { catalogRepo.loadCrewCreditsFor(item) }.getOrDefault(emptyList())
                }
                val collectionDef = async {
                    runCatching { catalogRepo.loadCollectionPartsFor(item) }.getOrNull()
                }

                // Publish enriched Arabic poster/logo/landscape backdrop as soon as it resolves
                val enriched = enrichDef.await()
                if (_detailState.value.item?.id == item.id && enriched != item) {
                    _detailState.value = _detailState.value.copy(item = enriched)
                }

                var eps = epsDef.await()
                if (eps.isEmpty() && enriched.tmdbId != null && item.tmdbId == null) {
                    eps = runCatching { catalogRepo.loadEpisodesFor(enriched) }.getOrDefault(emptyList())
                }
                val castCredits = castDef.await().ifEmpty {
                    if (enriched.tmdbId != null && item.tmdbId == null) {
                        runCatching { catalogRepo.loadCastCreditsFor(enriched) }.getOrDefault(emptyList())
                    } else emptyList()
                }
                val crewCredits = crewDef.await().ifEmpty {
                    if (enriched.tmdbId != null && item.tmdbId == null) {
                        runCatching { catalogRepo.loadCrewCreditsFor(enriched) }.getOrDefault(emptyList())
                    } else emptyList()
                }
                val collection = collectionDef.await() ?: if (enriched.tmdbId != null && item.tmdbId == null) {
                    runCatching { catalogRepo.loadCollectionPartsFor(enriched) }.getOrNull()
                } else null

                if (_detailState.value.item?.id == item.id) {
                    _detailState.value = _detailState.value.copy(
                        item = if (enriched != item) enriched else _detailState.value.item,
                        episodes = eps,
                        cast = castCredits.map { it.name },
                        castCredits = castCredits,
                        crewCredits = crewCredits,
                        collection = collection,
                        isLoadingExtras = false
                    )
                }
            }
        }

        viewModelScope.launch {
            val enabledAddons = dao.getEnabledAddons()
            val sources = catalogRepo.resolveSources(item, enabledAddons)
            if (_detailState.value.item?.id == item.id) {
                _detailState.value = _detailState.value.copy(
                    sources = sources,
                    isLoadingSources = false
                )
            }
        }
    }

    fun popDetail(): Boolean {
        val prev = detailStack.removeLastOrNull() ?: return false
        _detailState.value = prev
        _canPopDetail.value = detailStack.isNotEmpty()
        val prevItem = prev.item
        if (prevItem != null) {
            episodeObserverJob?.cancel()
            episodeObserverJob = viewModelScope.launch {
                dao.observeEpisodes(prevItem.id).collect { _episodeProgress.value = it }
            }
            val cached = insightsCache[prevItem.id]
            _detailInsightsState.value = if (cached != null) UiState.Success(cached) else UiState.Idle
        }
        return true
    }

    fun generateAiDetailInsights(item: MediaItem, forceRefresh: Boolean = false) {
        if (!forceRefresh) {
            insightsCache[item.id]?.let {
                _detailInsightsState.value = UiState.Success(it)
                return
            }
        }
        viewModelScope.launch {
            _detailInsightsState.value = UiState.Loading
            val tasteGenres = settings.value.favoriteGenres.joinToString(", ")
            val recentLib = libraryItems.value.take(6).joinToString(", ") { it.title }
            val tasteCtx = listOf(tasteGenres, recentLib).filter { it.isNotBlank() }.joinToString(" | ")
            val revs = _publicReviews.value
                .filter { it.mediaId == item.id }
                .take(4)
                .joinToString(" || ") { "${it.rating}/10: ${it.content.take(120)}" }
            aiRepo.generateDetailInsights(
                title = item.title,
                genres = item.genres,
                synopsis = item.synopsis,
                rating = item.rating,
                tasteContext = tasteCtx,
                reviewsSample = revs,
                isArabic = settings.value.isArabic
            ).onSuccess { insights ->
                insightsCache[item.id] = insights
                if (_detailState.value.item?.id == item.id) {
                    _detailInsightsState.value = UiState.Success(insights)
                }
            }.onFailure { err ->
                if (_detailState.value.item?.id == item.id) {
                    _detailInsightsState.value = UiState.Error(err.localizedMessage ?: "AI analysis failed")
                }
            }
        }
    }

    fun refreshSourcesForDetail(season: Int = 1, episode: Int = 1) {
        val item = _detailState.value.item ?: return
        viewModelScope.launch {
            _detailState.value = _detailState.value.copy(isLoadingSources = true)
            val enabledAddons = dao.getEnabledAddons()
            val sources = catalogRepo.resolveSources(item, enabledAddons, season, episode)
            _detailState.value = _detailState.value.copy(sources = sources, isLoadingSources = false)
        }
    }

    fun preparePlayer(
        item: MediaItem,
        episode: Episode? = null,
        selectedSource: StreamSource? = null
    ) {
        viewModelScope.launch {
            val enabledAddons = dao.getEnabledAddons()
            val resolvedSources = catalogRepo.resolveSources(
                item,
                enabledAddons,
                episode?.season ?: 1,
                episode?.number ?: 1
            )
            val showTorrents = settings.value.playerSettings.showTorrentSources
            val filteredResolved = if (showTorrents) {
                resolvedSources
            } else {
                resolvedSources.filterNot { it.isTorrent }.ifEmpty { resolvedSources }
            }
            val inAppPlayable = filteredResolved.filter { it.externalUrl == null && it.ytId == null }
            val externalOnly = resolvedSources.filter { it.externalUrl != null || it.ytId != null }
            val lowBandwidthMode = settings.value.playerSettings.dataSaver || settings.value.playerSettings.lowNetworkMode
            val rankedInApp = if (lowBandwidthMode) {
                inAppPlayable.sortedWith(
                    compareByDescending<StreamSource> { it.isDebridCached }
                        .thenByDescending { !it.isTorrent }
                        .thenBy { src ->
                            when {
                                src.quality.contains("720") -> 0
                                src.quality.contains("1080") -> 1
                                src.quality.contains("4K", true) || src.quality.contains("2160") -> 3
                                else -> 2
                            }
                        }
                        .thenByDescending { it.seeders }
                )
            } else {
                inAppPlayable.sortedWith(
                    compareByDescending<StreamSource> { it.isDebridCached }
                        .thenByDescending { !it.isTorrent }
                        .thenByDescending { if (it.isTorrent) it.seeders else Int.MAX_VALUE }
                        .thenByDescending { it.stabilityScore }
                )
            }
            val finalSources = when {
                selectedSource != null && selectedSource.externalUrl == null && selectedSource.ytId == null -> {
                    (listOf(selectedSource) + rankedInApp).distinctBy { it.url }
                }
                rankedInApp.isNotEmpty() -> rankedInApp
                item.isPlayableBuiltIn && item.directSources.isNotEmpty() -> item.directSources
                else -> {
                    _noSourceAlert.value = NoSourceAlert(
                        item = item,
                        externalSources = externalOnly
                    )
                    return@launch
                }
            }
            val startIndex = if (selectedSource != null) {
                finalSources.indexOfFirst { it.id == selectedSource.id || it.url == selectedSource.url }.coerceAtLeast(0)
            } else 0
            val saved = dao.getProgress(item.id)
            val resumePos = if (settings.value.playerSettings.resumeLastPositionAndSource &&
                saved != null &&
                (episode == null || (saved.season == episode.season && saved.episode == episode.number))
            ) {
                saved.positionMs
            } else 0L
            val epsList = if (_detailState.value.item?.id == item.id) _detailState.value.episodes else emptyList()
            val activeSource = finalSources[startIndex]

            val hasP2pApproval = settings.value.playerSettings.p2pPermanentConsent || _p2pConsentApprovedForSession.value
            if (!hasP2pApproval && playbackResolver.willLikelyUseDirectP2p(activeSource)) {
                _pendingP2pConsent.value = PendingP2pConsent(
                    item = item,
                    episode = episode,
                    source = activeSource,
                    sources = finalSources,
                    initialSourceIndex = startIndex,
                    resumePositionMs = resumePos,
                    episodes = epsList
                )
                return@launch
            }

            launchPreparedPlayerSession(
                item = item,
                episode = episode,
                episodes = epsList,
                finalSources = finalSources,
                startIndex = startIndex,
                resumePos = resumePos,
                enabledAddons = enabledAddons
            )
        }
    }

    private suspend fun launchPreparedPlayerSession(
        item: MediaItem,
        episode: Episode?,
        episodes: List<Episode>,
        finalSources: List<StreamSource>,
        startIndex: Int,
        resumePos: Long,
        enabledAddons: List<AddonEntity>
    ) {
        // Prepare independent subtitle engine tracks
        val tracks = subtitleEngine.builtInDemoTracks(episode?.title ?: item.title)
        _availableSubtitles.value = tracks
        val preferredAr = tracks.firstOrNull { it.language == "ar" } ?: tracks.firstOrNull()
        val preferredEn = tracks.firstOrNull { it.language == "en" }
        _primarySubtitle.value = if (settings.value.isArabic) preferredAr else (preferredEn ?: preferredAr)
        _secondarySubtitle.value = if (settings.value.isArabic) preferredEn else preferredAr
        preferredAr?.let {
            _lastSubtitleReport.value = subtitleEngine.diagnose(it.cues, it.format, it.language)
            val profile = dao.getSubtitleSyncProfile(it.fingerprint)
            if (profile != null) {
                preferences.updateSubtitleSettings { s -> s.copy(offsetMs = profile.offsetMs) }
            }
        }

        // Record source history
        val activeSource = finalSources[startIndex]
        dao.upsertSourceHistory(
            SourceHistoryEntity(
                id = "${item.id}_${System.currentTimeMillis()}",
                mediaId = item.id,
                mediaTitle = item.title,
                sourceName = activeSource.name,
                addonName = activeSource.addonName,
                quality = activeSource.quality,
                latencyMs = activeSource.latencyMs,
                success = true,
                timestamp = System.currentTimeMillis()
            )
        )

        _isPlayerMinimized.value = false
        _playerSession.value = PlayerLaunchSession(
            item = item,
            episode = episode,
            episodes = episodes,
            sources = finalSources,
            initialSourceIndex = startIndex,
            resumePositionMs = resumePos
        )

        // Fetch and attach remote Stremio subtitle tracks (Arabic + English) in parallel in background
        if (settings.value.subtitleSettings.secondaryAddonSubsEnabled && enabledAddons.isNotEmpty()) {
            viewModelScope.launch {
                val remoteSubs = runCatching {
                    catalogRepo.resolveAddonSubtitles(
                        item = item,
                        enabledAddons = enabledAddons,
                        season = episode?.season ?: 1,
                        episode = episode?.number ?: 1
                    )
                }.getOrDefault(emptyList())
                val firstArabic = remoteSubs.firstOrNull {
                    it.lang.equals("ar", true) || it.lang.equals("ara", true) || it.lang.contains("arab", true)
                }
                val firstEnglish = remoteSubs.firstOrNull {
                    it.lang.equals("en", true) || it.lang.equals("eng", true) || it.lang.contains("english", true)
                }
                val toDownload = listOfNotNull(firstArabic, firstEnglish)
                    .distinctBy { it.url }
                    .ifEmpty { remoteSubs.take(1) }

                val downloadedTracks = withContext(Dispatchers.IO) {
                    coroutineScope {
                        toDownload.map { sub ->
                            async {
                                val rawText = api.downloadSubtitleText(sub.url) ?: return@async null
                                if (rawText.isBlank()) return@async null
                                val parsed = subtitleEngine.parse(
                                    rawContent = rawText,
                                    label = "${sub.addonName} (${sub.lang.uppercase()})",
                                    fileName = "${sub.id}.srt"
                                )
                                if (parsed.cues.isNotEmpty()) parsed else null
                            }
                        }.awaitAll().filterNotNull()
                    }
                }
                if (downloadedTracks.isNotEmpty()) {
                    val existing = _availableSubtitles.value.filterNot { ex -> downloadedTracks.any { it.id == ex.id } }
                    _availableSubtitles.value = downloadedTracks + existing
                    val primaryCandidate = if (settings.value.isArabic) {
                        downloadedTracks.firstOrNull { it.language == "ar" } ?: downloadedTracks.first()
                    } else {
                        downloadedTracks.firstOrNull { it.language == "en" } ?: downloadedTracks.first()
                    }
                    if (settings.value.subtitleSettings.autoEnableSubtitles &&
                        (_primarySubtitle.value == null || _primarySubtitle.value?.label?.contains("Demo", true) == true)
                    ) {
                        _primarySubtitle.value = primaryCandidate
                        _lastSubtitleReport.value = subtitleEngine.diagnose(
                            primaryCandidate.cues,
                            primaryCandidate.format,
                            primaryCandidate.language
                        )
                    }
                    downloadedTracks.firstOrNull { it.id != primaryCandidate.id }?.let { sec ->
                        _secondarySubtitle.value = sec
                    }
                }
            }
        }
    }

    fun minimizePlayer(positionMs: Long, durationMs: Long) {
        _minimizedPosMs.value = positionMs.coerceAtLeast(0L)
        _minimizedDurMs.value = durationMs.coerceAtLeast(0L)
        _isPlayerMinimized.value = true
    }

    fun restorePlayer() {
        _playerSession.value?.let { cur ->
            val resumed = if (_minimizedPosMs.value > 0L) _minimizedPosMs.value else cur.resumePositionMs
            _playerSession.value = cur.copy(resumePositionMs = resumed)
        }
        _isPlayerMinimized.value = false
    }

    fun closePlayer() {
        _isPlayerMinimized.value = false
        _minimizedPosMs.value = 0L
        _minimizedDurMs.value = 0L
        _playerSession.value = null
    }

    fun saveWatchProgress(
        item: MediaItem,
        positionMs: Long,
        durationMs: Long,
        season: Int,
        episode: Int,
        sourceName: String,
        sourceUrl: String,
        speed: Float
    ) {
        if (durationMs <= 0L) return
        viewModelScope.launch {
            dao.upsertProgress(
                WatchProgressEntity(
                    mediaId = item.id,
                    title = item.title,
                    posterUrl = item.posterUrl,
                    mediaType = item.type.name,
                    positionMs = positionMs,
                    durationMs = durationMs,
                    season = season,
                    episode = episode,
                    sourceName = sourceName,
                    sourceUrl = sourceUrl,
                    playbackSpeed = speed,
                    audioDelayMs = settings.value.playerSettings.audioDelayMs,
                    updatedAt = System.currentTimeMillis()
                )
            )
            if (firebaseSync.currentUser != null) {
                firebaseSync.syncProgress(item.id, item.title, positionMs, durationMs, season, episode)
            }
        }
    }

    fun removeProgress(mediaId: String) {
        viewModelScope.launch { dao.deleteProgress(mediaId) }
    }

    fun addSceneBookmark(item: MediaItem, timestampMs: Long, label: String, note: String = "") {
        viewModelScope.launch {
            dao.upsertBookmark(
                SceneBookmarkEntity(
                    id = "bm_${item.id}_$timestampMs",
                    mediaId = item.id,
                    mediaTitle = item.title,
                    timestampMs = timestampMs,
                    label = label.ifBlank { "Favorite Moment" },
                    note = note,
                    createdAt = System.currentTimeMillis()
                )
            )
            showToast(if (settings.value.isArabic) "تم حفظ اللحظة" else "Moment bookmarked")
        }
    }

    fun deleteBookmark(id: String) {
        viewModelScope.launch { dao.deleteBookmark(id) }
    }

    fun toggleEpisodeWatched(mediaId: String, season: Int, episode: Int, currentlyWatched: Boolean, rating: Double? = null, note: String = "") {
        viewModelScope.launch {
            dao.upsertEpisodeProgress(
                EpisodeProgressEntity(
                    mediaId = mediaId,
                    season = season,
                    episode = episode,
                    watched = !currentlyWatched,
                    rating = rating,
                    note = note,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    // Library Management
    fun saveToLibrary(
        item: MediaItem,
        status: LibraryStatus,
        customListId: String? = null,
        personalRating: Double? = null,
        journalNote: String = ""
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            dao.upsertLibraryItem(
                LibraryItemEntity(
                    mediaId = item.id,
                    title = item.title,
                    originalTitle = item.originalTitle,
                    mediaType = item.type.name,
                    posterUrl = item.posterUrl,
                    backdropUrl = item.backdropUrl,
                    rating = item.rating,
                    year = item.year,
                    country = item.country,
                    genresCsv = item.genres.joinToString(","),
                    listStatus = status.name,
                    customListId = customListId,
                    personalRating = personalRating,
                    journalNote = journalNote,
                    moodTag = item.atmosphereTag,
                    addedAt = now,
                    updatedAt = now
                )
            )
            if (firebaseSync.currentUser != null) {
                firebaseSync.syncLibraryItem(
                    mediaId = item.id,
                    title = item.title,
                    mediaType = item.type.name,
                    posterUrl = item.posterUrl,
                    rating = item.rating,
                    listStatus = status.name,
                    personalRating = personalRating,
                    journalNote = journalNote
                )
            }
            showToast(
                if (settings.value.isArabic) "تم الحفظ في ${status.labelAr}" else "Saved to ${status.labelEn}"
            )
        }
    }

    fun removeFromLibrary(mediaId: String) {
        viewModelScope.launch {
            dao.deleteLibraryItem(mediaId)
            if (firebaseSync.currentUser != null) {
                firebaseSync.deleteLibraryItem(mediaId)
            }
            showToast(if (settings.value.isArabic) "تمت الإزالة من المكتبة" else "Removed from library")
        }
    }

    fun updateLibraryItemMeta(
        item: LibraryItemEntity,
        customListId: String? = item.customListId,
        personalRating: Double? = item.personalRating,
        journalNote: String = item.journalNote,
        listStatus: String = item.listStatus
    ) {
        viewModelScope.launch {
            val updated = item.copy(
                customListId = customListId,
                personalRating = personalRating,
                journalNote = journalNote,
                listStatus = listStatus,
                updatedAt = System.currentTimeMillis()
            )
            dao.upsertLibraryItem(updated)
            if (firebaseSync.currentUser != null) {
                firebaseSync.syncLibraryItem(
                    mediaId = updated.mediaId,
                    title = updated.title,
                    mediaType = updated.mediaType,
                    posterUrl = updated.posterUrl,
                    rating = updated.rating,
                    listStatus = updated.listStatus,
                    personalRating = updated.personalRating,
                    journalNote = updated.journalNote
                )
            }
            showToast(if (settings.value.isArabic) "تم حفظ التعديلات" else "Saved changes")
        }
    }

    fun createCustomList(name: String, description: String = "") {
        if (name.isBlank()) return
        viewModelScope.launch {
            dao.upsertCustomList(
                CustomListEntity(
                    id = "list_${System.currentTimeMillis()}",
                    name = name.trim().take(60),
                    description = description.trim().take(200),
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteCustomList(id: String) {
        viewModelScope.launch { dao.deleteCustomList(id) }
    }

    fun cleanLibraryDuplicates() {
        viewModelScope.launch {
            val all = dao.getAllLibrarySync()
            val seen = mutableSetOf<String>()
            var removed = 0
            all.sortedByDescending { it.updatedAt }.forEach { item ->
                val key = "${item.title.lowercase().trim()}_${item.year}"
                if (!seen.add(key)) {
                    dao.deleteLibraryItem(item.mediaId)
                    removed++
                }
            }
            showToast(
                if (settings.value.isArabic) "تم تنظيف $removed عناصر مكررة"
                else "Removed $removed duplicate entries"
            )
        }
    }

    fun exportLibraryBackupJson(): String {
        val root = JSONObject()
        root.put("app", "CINAR")
        root.put("exportedAt", System.currentTimeMillis())
        val libArr = JSONArray()
        libraryItems.value.forEach {
            libArr.put(JSONObject().apply {
                put("mediaId", it.mediaId)
                put("title", it.title)
                put("status", it.listStatus)
                put("rating", it.personalRating ?: it.rating)
                put("journal", it.journalNote)
            })
        }
        val addonsArr = JSONArray()
        addons.value.forEach {
            addonsArr.put(JSONObject().apply {
                put("id", it.id)
                put("name", it.name)
                put("manifestUrl", it.manifestUrl)
                put("enabled", it.enabled)
                put("priority", it.priority)
            })
        }
        root.put("library", libArr)
        root.put("addons", addonsArr)
        return root.toString(2)
    }

    fun importLibraryBackupJson(rawJson: String) {
        viewModelScope.launch {
            val parsed = com.example.ui.screens.parseLibraryBackupJson(rawJson)
            if (!parsed.isValidCinarBackup) {
                showToast(
                    if (settings.value.isArabic) "ملف النسخة الاحتياطية غير صالح"
                    else "Invalid CINAR backup JSON file"
                )
                return@launch
            }
            var importedCount = 0
            parsed.items.forEach { entry ->
                val entity = LibraryItemEntity(
                    mediaId = entry.mediaId,
                    title = entry.title,
                    originalTitle = entry.title,
                    mediaType = entry.mediaType,
                    posterUrl = null,
                    backdropUrl = null,
                    rating = entry.rating,
                    year = entry.year,
                    country = entry.country,
                    genresCsv = "",
                    listStatus = entry.status,
                    customListId = null,
                    personalRating = entry.rating.takeIf { it > 0.0 },
                    journalNote = entry.journalNote,
                    moodTag = "",
                    addedAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                dao.upsertLibraryItem(entity)
                importedCount++
            }
            showToast(
                if (settings.value.isArabic) "تم استيراد $importedCount عنصر إلى مكتبتك ✓"
                else "Imported $importedCount items into your library ✓"
            )
        }
    }

    private var searchDebounceJob: Job? = null

    // Search
    fun updateSearchQuery(q: String) {
        _searchQuery.value = q
        searchDebounceJob?.cancel()
        val clean = q.trim()
        if (clean.isBlank()) {
            _searchResults.value = UiState.Idle
            return
        }
        if (clean.length >= 3) {
            searchDebounceJob = viewModelScope.launch {
                delay(420L)
                performSearch(clean, saveToHistory = false)
            }
        }
    }

    fun performSearch(query: String = _searchQuery.value, saveToHistory: Boolean = true) {
        searchDebounceJob?.cancel()
        val clean = query.trim()
        _searchQuery.value = clean
        if (clean.isBlank()) {
            _searchResults.value = UiState.Idle
            return
        }
        viewModelScope.launch {
            _searchResults.value = UiState.Loading
            if (saveToHistory) {
                dao.upsertSearchQuery(SearchHistoryEntity(clean, System.currentTimeMillis()))
            }
            try {
                val results = catalogRepo.searchAll(clean, dao.getAllLibrarySync())
                _searchResults.value = UiState.Success(results)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _searchResults.value = UiState.Error(e.localizedMessage ?: "Search failed")
            }
        }
    }

    fun searchAndLoadArabicSubtitlesForActivePlayer(onDone: (Int, String) -> Unit = { _, _ -> }) {
        val session = _playerSession.value ?: run {
            onDone(0, if (settings.value.isArabic) "لا يوجد فيديو نشط" else "No active video")
            return
        }
        viewModelScope.launch {
            val enabledAddons = dao.getEnabledAddons()
            if (enabledAddons.none { it.resourcesCsv.contains("subtitles", ignoreCase = true) }) {
                onDone(0, if (settings.value.isArabic) "أضف إضافة ترجمة مثل OpenSubtitles من مركز الإضافات" else "Add a subtitle addon like OpenSubtitles in Addon Hub")
                return@launch
            }
            val remoteSubs = runCatching {
                catalogRepo.resolveAddonSubtitles(
                    item = session.item,
                    enabledAddons = enabledAddons,
                    season = session.episode?.season ?: 1,
                    episode = session.episode?.number ?: 1
                )
            }.getOrDefault(emptyList())
            val preferred = remoteSubs.filter {
                it.lang.equals("ar", true) || it.lang.equals("ara", true) || it.lang.contains("arab", true)
            }.take(4).ifEmpty { remoteSubs.take(3) }
            if (preferred.isEmpty()) {
                onDone(0, if (settings.value.isArabic) "لم يتم العثور على ترجمات عربية مطابقة حالياً" else "No matching Arabic subtitles found")
                return@launch
            }
            val downloaded = withContext(Dispatchers.IO) {
                coroutineScope {
                    preferred.map { sub ->
                        async {
                            val rawText = api.downloadSubtitleText(sub.url) ?: return@async null
                            if (rawText.isBlank()) return@async null
                            val parsed = subtitleEngine.parse(
                                rawContent = rawText,
                                label = "${sub.addonName} (${sub.lang.uppercase()})",
                                fileName = "${sub.id}.srt"
                            )
                            if (parsed.cues.isNotEmpty()) parsed else null
                        }
                    }.awaitAll().filterNotNull()
                }
            }
            if (downloaded.isNotEmpty()) {
                val existing = _availableSubtitles.value.filterNot { ex -> downloaded.any { it.id == ex.id } }
                _availableSubtitles.value = downloaded + existing
                val arPick = downloaded.firstOrNull { it.language == "ar" } ?: downloaded.first()
                _primarySubtitle.value = arPick
                _lastSubtitleReport.value = subtitleEngine.diagnose(arPick.cues, arPick.format, arPick.language)
                onDone(
                    downloaded.size,
                    if (settings.value.isArabic) "تم تحميل وتفعيل ${downloaded.size} ترجمة" else "Loaded ${downloaded.size} subtitle track(s)"
                )
            } else {
                onDone(0, if (settings.value.isArabic) "تعذر تحميل ملفات الترجمة حالياً" else "Failed to download subtitle files")
            }
        }
    }

    fun searchAlternativeSubtitlesForActivePlayer(
        langFilter: String = "all",
        onDone: (List<SubtitleTrack>, String) -> Unit = { _, _ -> }
    ) {
        val session = _playerSession.value ?: run {
            onDone(emptyList(), if (settings.value.isArabic) "لا يوجد فيديو نشط" else "No active video")
            return
        }
        viewModelScope.launch {
            val enabledAddons = dao.getEnabledAddons()
            val remoteSubs = runCatching {
                catalogRepo.resolveAddonSubtitles(
                    item = session.item,
                    enabledAddons = enabledAddons,
                    season = session.episode?.season ?: 1,
                    episode = session.episode?.number ?: 1
                )
            }.getOrDefault(emptyList())

            val normFilter = langFilter.trim().lowercase()
            val candidates = when {
                normFilter == "ar" -> remoteSubs.filter {
                    it.lang.equals("ar", true) || it.lang.equals("ara", true) || it.lang.contains("arab", true)
                }
                normFilter == "en" -> remoteSubs.filter {
                    it.lang.equals("en", true) || it.lang.equals("eng", true) || it.lang.contains("english", true)
                }
                normFilter.isNotBlank() && normFilter != "all" -> remoteSubs.filter {
                    it.lang.contains(normFilter, true) || it.addonName.contains(normFilter, true)
                }
                else -> remoteSubs
            }.ifEmpty { remoteSubs }.take(6)

            if (candidates.isEmpty()) {
                val msg = if (settings.value.isArabic) {
                    "لم يتم العثور على ترجمات بديلة. تأكد من تفعيل إضافات الترجمة."
                } else {
                    "No alternative subtitles found. Check enabled subtitle addons."
                }
                onDone(emptyList(), msg)
                return@launch
            }

            val downloaded = withContext(Dispatchers.IO) {
                coroutineScope {
                    candidates.map { sub ->
                        async {
                            val rawText = api.downloadSubtitleText(sub.url) ?: return@async null
                            if (rawText.isBlank()) return@async null
                            val parsed = subtitleEngine.parse(
                                rawContent = rawText,
                                label = "${sub.addonName} • ${sub.lang.uppercase()}",
                                fileName = "${sub.id}.srt"
                            )
                            if (parsed.cues.isNotEmpty()) parsed else null
                        }
                    }.awaitAll().filterNotNull()
                }
            }
            if (downloaded.isNotEmpty()) {
                val existing = _availableSubtitles.value.filterNot { ex -> downloaded.any { it.id == ex.id } }
                _availableSubtitles.value = downloaded + existing
                val msg = if (settings.value.isArabic) {
                    "تم العثور على ${downloaded.size} ترجمة بديلة جاهزة للاختيار"
                } else {
                    "Found ${downloaded.size} alternative subtitle track(s)"
                }
                onDone(downloaded, msg)
            } else {
                val msg = if (settings.value.isArabic) "تعذر تنزيل الترجمات البديلة" else "Could not download alternative subtitles"
                onDone(emptyList(), msg)
            }
        }
    }

    fun clearSearchHistory() { viewModelScope.launch { dao.clearSearchHistory() } }

    // Mood Selection
    fun selectMood(mood: MoodPreset?) {
        _selectedMood.value = mood
        if (mood != null) {
            viewModelScope.launch {
                dao.upsertMoodHistory(
                    MoodHistoryEntity(
                        id = "mood_${System.currentTimeMillis()}",
                        moodId = mood.id,
                        label = if (settings.value.isArabic) mood.labelAr else mood.labelEn,
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    // Reminders
    fun toggleReminder(item: CalendarItem) {
        viewModelScope.launch {
            val exists = reminders.value.any { it.id == item.id }
            if (exists) {
                dao.deleteReminder(item.id)
                com.example.system.CinarReminderScheduler.cancelReminder(getApplication(), item.id)
                showToast(if (settings.value.isArabic) "تم إلغاء التذكير" else "Reminder removed")
            } else {
                dao.upsertReminder(
                    ReminderEntity(
                        id = item.id,
                        mediaId = item.mediaId,
                        title = item.title,
                        episodeLabel = item.episodeLabel,
                        releaseDate = item.airDate,
                        enabled = true,
                        createdAt = System.currentTimeMillis()
                    )
                )
                val triggerAtMs = System.currentTimeMillis() + 3_600_000L
                com.example.system.CinarReminderScheduler.scheduleReminder(
                    context = getApplication(),
                    reminderId = item.id,
                    title = "${item.title} ${item.episodeLabel}".trim(),
                    triggerAtMs = triggerAtMs
                )
                showToast(if (settings.value.isArabic) "تم تفعيل التذكير للحلقة" else "Episode reminder saved")
            }
        }
    }

    // Subtitle Engine Operations
    fun loadExternalSubtitleUri(context: Context, uri: Uri, displayName: String) {
        viewModelScope.launch {
            try {
                val bytes = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        ?: throw IllegalStateException("Cannot read subtitle file")
                }
                val (decoded, wasFixed) = subtitleEngine.decodeBytesSmart(bytes)
                val track = subtitleEngine.parse(
                    rawContent = decoded,
                    label = displayName.ifBlank { "External Subtitle" },
                    fileName = displayName,
                    encodingFixed = wasFixed
                )
                val currentList = _availableSubtitles.value.filterNot { it.id == track.id }
                _availableSubtitles.value = listOf(track) + currentList
                _primarySubtitle.value = track
                _lastSubtitleReport.value = subtitleEngine.diagnose(track.cues, track.format, track.language)
                val saved = dao.getSubtitleSyncProfile(track.fingerprint)
                if (saved != null) {
                    preferences.updateSubtitleSettings { it.copy(offsetMs = saved.offsetMs) }
                }
                showToast(
                    if (wasFixed) "Loaded & fixed Arabic encoding (${track.cues.size} lines)"
                    else "Loaded ${track.format} (${track.cues.size} lines)"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showToast(e.localizedMessage ?: "Failed to parse subtitle file")
            }
        }
    }

    fun selectPrimarySubtitle(track: SubtitleTrack?) {
        _primarySubtitle.value = track
        track?.let {
            _lastSubtitleReport.value = subtitleEngine.diagnose(it.cues, it.format, it.language)
        }
    }

    fun selectSecondarySubtitle(track: SubtitleTrack?) {
        _secondarySubtitle.value = track
    }

    fun updateSubtitleOffsetAndRemember(deltaOrAbsoluteMs: Long, isAbsolute: Boolean = false) {
        viewModelScope.launch {
            var finalOffset = 0L
            preferences.updateSubtitleSettings { current ->
                finalOffset = if (isAbsolute) deltaOrAbsoluteMs else (current.offsetMs + deltaOrAbsoluteMs)
                current.copy(offsetMs = finalOffset.coerceIn(-30_000L, 30_000L))
            }
            val active = _primarySubtitle.value
            if (active != null) {
                dao.upsertSubtitleSyncProfile(
                    SubtitleSyncEntity(
                        fingerprint = active.fingerprint,
                        mediaId = _playerSession.value?.item?.id ?: "global",
                        label = active.label,
                        language = active.language,
                        offsetMs = finalOffset,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun updateSubtitleLine(cueIndex: Int, newText: String) {
        val active = _primarySubtitle.value ?: return
        val updatedCues = active.cues.map {
            if (it.index == cueIndex) it.copy(text = newText) else it
        }
        val updated = active.copy(cues = updatedCues)
        _primarySubtitle.value = updated
        _availableSubtitles.value = _availableSubtitles.value.map { if (it.id == updated.id) updated else it }
    }

    fun convertActiveSubtitleTo(targetFormat: String): String {
        val cues = _primarySubtitle.value?.cues ?: return ""
        return if (targetFormat.equals("VTT", true)) {
            subtitleEngine.convertToVtt(cues)
        } else {
            subtitleEngine.convertToSrt(cues)
        }
    }

    // Addon Hub Operations
    fun inspectAddonUrl(url: String) {
        viewModelScope.launch {
            _addonInspectionState.value = UiState.Loading
            api.inspectAddonManifest(url)
                .onSuccess { _addonInspectionState.value = UiState.Success(it) }
                .onFailure { _addonInspectionState.value = UiState.Error(it.localizedMessage ?: "Invalid manifest URL", "Ensure the URL serves valid Stremio/Nuvio manifest.json") }
        }
    }

    fun installInspectedAddon(info: AddonInspectionResult) {
        viewModelScope.launch {
            val priority = addons.value.size
            dao.upsertAddon(
                AddonEntity(
                    id = info.id,
                    manifestUrl = info.url,
                    name = info.name,
                    version = info.version,
                    description = info.description,
                    typesCsv = info.types.joinToString(","),
                    resourcesCsv = info.resources.joinToString(","),
                    priority = priority,
                    enabled = true,
                    lastStatus = "Healthy",
                    latencyMs = info.latencyMs,
                    errorLog = "",
                    developerInfo = info.developerNote,
                    permissionsCsv = info.resources.joinToString(", "),
                    versionHistoryCsv = info.version,
                    installedAt = System.currentTimeMillis(),
                    logoUrl = info.logoUrl,
                    idPrefixesCsv = info.idPrefixes.joinToString(","),
                    catalogsJson = info.catalogsJson
                )
            )
            _addonInspectionState.value = UiState.Idle
            showToast(if (settings.value.isArabic) "تم تثبيت الإضافة: ${info.name}" else "Installed: ${info.name}")
        }
    }

    fun toggleAddonEnabled(addon: AddonEntity) {
        viewModelScope.launch { dao.upsertAddon(addon.copy(enabled = !addon.enabled)) }
    }

    fun deleteAddon(addon: AddonEntity) {
        if (isCoreAddon(addon)) {
            showToast(
                if (settings.value.isArabic) {
                    "إضافة OpenSubtitles v3 أساسية — يمكنك إيقافها مؤقتاً من المفتاح فقط"
                } else {
                    "OpenSubtitles v3 is a core addon and can only be toggled on/off"
                }
            )
            return
        }
        viewModelScope.launch { dao.deleteAddon(addon) }
    }

    fun moveAddonPriority(addon: AddonEntity, up: Boolean) {
        viewModelScope.launch {
            val list = addons.value.toMutableList()
            val idx = list.indexOfFirst { it.id == addon.id }
            if (idx == -1) return@launch
            val targetIdx = if (up) idx - 1 else idx + 1
            if (targetIdx !in list.indices) return@launch
            val swapped = list[targetIdx]
            dao.upsertAddon(addon.copy(priority = targetIdx))
            dao.upsertAddon(swapped.copy(priority = idx))
        }
    }

    fun testAddonHealth(addon: AddonEntity) {
        viewModelScope.launch {
            api.inspectAddonManifest(addon.manifestUrl)
                .onSuccess { res ->
                    dao.upsertAddon(
                        addon.copy(
                            lastStatus = "Healthy",
                            latencyMs = res.latencyMs,
                            version = res.version,
                            errorLog = "",
                            logoUrl = res.logoUrl ?: addon.logoUrl,
                            idPrefixesCsv = res.idPrefixes.joinToString(","),
                            catalogsJson = res.catalogsJson
                        )
                    )
                    showToast("${addon.name}: OK (${res.latencyMs}ms)")
                }
                .onFailure { err ->
                    dao.upsertAddon(
                        addon.copy(
                            lastStatus = "Unreachable",
                            errorLog = err.localizedMessage ?: "Connection failed"
                        )
                    )
                    showToast("${addon.name}: ${err.localizedMessage}")
                }
        }
    }

    fun parseAddonCatalogs(catalogsJson: String): List<AddonCatalogRef> =
        api.parseAddonCatalogs(catalogsJson)

    fun resetBulkImportState() {
        _bulkImportState.value = UiState.Idle
    }

    fun clearAddonCatalogPreview() {
        _addonCatalogPreviewTitle.value = ""
        _addonCatalogPreviewState.value = UiState.Idle
    }

    fun loadAddonCatalogPreview(addon: AddonEntity, catalog: AddonCatalogRef) {
        viewModelScope.launch {
            _addonCatalogPreviewTitle.value = "${addon.name} • ${catalog.name}"
            _addonCatalogPreviewState.value = UiState.Loading
            val items = api.fetchAddonCatalog(addon.manifestUrl, catalog.type, catalog.id)
            if (items.isEmpty()) {
                _addonCatalogPreviewState.value = UiState.Error(
                    if (settings.value.isArabic) "هذا الكتالوج فارغ أو غير متاح حالياً" else "Catalog is empty or unreachable",
                    if (settings.value.isArabic) "جرّب تحديث الإضافة أو فتح كتالوج آخر" else "Try refreshing the addon or pick another catalog"
                )
            } else {
                _addonCatalogPreviewState.value = UiState.Success(items)
            }
        }
    }

    private suspend fun upsertInspectedAddonsBatch(
        items: List<AddonInspectionResult>,
        failedUrls: List<String> = emptyList()
    ): BulkAddonImportResult {
        val existingById = addons.value.associateBy { it.id }
        var installed = 0
        var updated = 0
        var totalCatalogs = 0
        var nextPriority = addons.value.maxOfOrNull { it.priority }?.plus(1) ?: 0
        val now = System.currentTimeMillis()
        items.forEach { info ->
            val prev = existingById[info.id]
            val priority = prev?.priority ?: nextPriority++
            if (prev == null) installed++ else updated++
            totalCatalogs += info.catalogsCount
            dao.upsertAddon(
                AddonEntity(
                    id = info.id,
                    manifestUrl = info.url,
                    name = info.name,
                    version = info.version,
                    description = info.description,
                    typesCsv = info.types.joinToString(","),
                    resourcesCsv = info.resources.joinToString(","),
                    priority = priority,
                    enabled = prev?.enabled ?: true,
                    lastStatus = "Healthy",
                    latencyMs = info.latencyMs,
                    errorLog = "",
                    developerInfo = info.developerNote,
                    permissionsCsv = info.resources.joinToString(", "),
                    versionHistoryCsv = info.version,
                    installedAt = prev?.installedAt ?: now,
                    logoUrl = info.logoUrl ?: prev?.logoUrl,
                    idPrefixesCsv = info.idPrefixes.joinToString(","),
                    catalogsJson = info.catalogsJson
                )
            )
        }
        return BulkAddonImportResult(
            totalFound = items.size + failedUrls.size,
            installed = installed,
            updated = updated,
            failed = failedUrls.size,
            totalCatalogs = totalCatalogs,
            failedUrls = failedUrls
        )
    }

    fun importAddonsBulk(rawCodeOrJson: String) {
        viewModelScope.launch {
            if (rawCodeOrJson.isBlank()) {
                _bulkImportState.value = UiState.Error(
                    if (settings.value.isArabic) "أدخل كود المزامنة أو JSON أو روابط الإضافات" else "Paste a sync code, JSON, or addon URLs",
                    if (settings.value.isArabic) "يدعم نسخ Stremio و Nuvio وروابط stremio:// و manifest.json" else "Supports Stremio, Nuvio JSON, stremio:// and manifest URLs"
                )
                return@launch
            }
            _bulkImportState.value = UiState.Loading
            val parsed = api.parseBulkAddonInput(rawCodeOrJson)
            if (parsed.inlineManifests.isEmpty() && parsed.urlsToInspect.isEmpty()) {
                _bulkImportState.value = UiState.Error(
                    if (settings.value.isArabic) "لم يتم العثور على أي إضافة أو رابط صالح داخل النص" else "No valid addons or URLs found",
                    if (settings.value.isArabic) "تأكد من نسخ كود Nuvio / Stremio JSON كاملاً أو الروابط بصيغة https://" else "Ensure you pasted valid JSON or https:///stremio:// URLs"
                )
                return@launch
            }
            val semaphore = Semaphore(5)
            val inspectedPairs = coroutineScope {
                parsed.urlsToInspect.map { url ->
                    async {
                        semaphore.withPermit {
                            url to api.inspectAddonManifest(url).getOrNull()
                        }
                    }
                }.awaitAll()
            }
            val fetchedOk = inspectedPairs.mapNotNull { it.second }
            val failedUrls = inspectedPairs.filter { it.second == null }.map { it.first }
            val allOk = (parsed.inlineManifests + fetchedOk).distinctBy { it.id }
            if (allOk.isEmpty()) {
                _bulkImportState.value = UiState.Error(
                    if (settings.value.isArabic) "تعذر جلب الإضافات من الروابط المدخلة" else "Could not reach any provided addon URL",
                    if (settings.value.isArabic) "تحقق من اتصال الإنترنت وصحة الروابط" else "Check your internet connection and URLs"
                )
                return@launch
            }
            val summary = upsertInspectedAddonsBatch(allOk, failedUrls)
            _bulkImportState.value = UiState.Success(summary)
            showToast(
                if (settings.value.isArabic) "تم تثبيت ${summary.installed} وتحديث ${summary.updated} إضافة (${summary.totalCatalogs} كتالوج)"
                else "Installed ${summary.installed}, updated ${summary.updated} (${summary.totalCatalogs} catalogs)"
            )
        }
    }

    fun syncStremioByAuthKey(authKey: String) {
        viewModelScope.launch {
            if (authKey.isBlank()) {
                _bulkImportState.value = UiState.Error(
                    if (settings.value.isArabic) "أدخل رمز AuthKey الخاص بـ Stremio" else "Enter your Stremio AuthKey",
                    if (settings.value.isArabic) "تستطيع استخراجه من متصفح Stremio Web أو تسجيل الدخول بالأسفل" else "Copy from Stremio Web or sign in below"
                )
                return@launch
            }
            _bulkImportState.value = UiState.Loading
            api.fetchStremioAddonCollection(authKey)
                .onSuccess { list ->
                    val summary = upsertInspectedAddonsBatch(list)
                    _bulkImportState.value = UiState.Success(summary)
                    showToast(
                        if (settings.value.isArabic) "تمت مزامنة ${summary.installed + summary.updated} إضافة و ${summary.totalCatalogs} كتالوج من Stremio"
                        else "Synced ${summary.installed + summary.updated} addons & ${summary.totalCatalogs} catalogs"
                    )
                }
                .onFailure { err ->
                    _bulkImportState.value = UiState.Error(
                        err.localizedMessage ?: if (settings.value.isArabic) "تعذرت المزامنة مع Stremio" else "Stremio sync failed",
                        if (settings.value.isArabic) "تحقق من صحة AuthKey وحاول مرة أخرى" else "Verify your AuthKey and try again"
                    )
                }
        }
    }

    fun syncStremioByLogin(email: String, password: String) {
        viewModelScope.launch {
            _bulkImportState.value = UiState.Loading
            api.loginStremio(email, password)
                .onSuccess { authKey ->
                    api.fetchStremioAddonCollection(authKey)
                        .onSuccess { list ->
                            val summary = upsertInspectedAddonsBatch(list)
                            _bulkImportState.value = UiState.Success(summary)
                            showToast(
                                if (settings.value.isArabic) "تمت مزامنة حساب Stremio: ${summary.installed + summary.updated} إضافة و ${summary.totalCatalogs} كتالوج"
                                else "Synced Stremio account: ${summary.installed + summary.updated} addons"
                            )
                        }
                        .onFailure { err ->
                            _bulkImportState.value = UiState.Error(
                                err.localizedMessage ?: if (settings.value.isArabic) "فشل جلب الإضافات بعد الدخول" else "Failed to fetch addons",
                                if (settings.value.isArabic) "حاول مرة أخرى بعد لحظة" else "Please try again shortly"
                            )
                        }
                }
                .onFailure { err ->
                    _bulkImportState.value = UiState.Error(
                        err.localizedMessage ?: if (settings.value.isArabic) "فشل تسجيل الدخول إلى Stremio" else "Stremio login failed",
                        if (settings.value.isArabic) "تحقق من البريد وكلمة المرور (لا يتم حفظهما في الجهاز)" else "Check email and password (never stored)"
                    )
                }
        }
    }

    fun refreshAllAddons() {
        viewModelScope.launch {
            val list = addons.value
            if (list.isEmpty()) {
                showToast(if (settings.value.isArabic) "لا توجد إضافات مثبتة للتحديث" else "No addons installed")
                return@launch
            }
            val semaphore = Semaphore(5)
            val okFlags = coroutineScope {
                list.map { addon ->
                    async {
                        semaphore.withPermit {
                            api.inspectAddonManifest(addon.manifestUrl)
                                .onSuccess { res ->
                                    dao.upsertAddon(
                                        addon.copy(
                                            name = res.name,
                                            version = res.version,
                                            description = res.description,
                                            typesCsv = res.types.joinToString(","),
                                            resourcesCsv = res.resources.joinToString(","),
                                            lastStatus = "Healthy",
                                            latencyMs = res.latencyMs,
                                            errorLog = "",
                                            logoUrl = res.logoUrl ?: addon.logoUrl,
                                            idPrefixesCsv = res.idPrefixes.joinToString(","),
                                            catalogsJson = res.catalogsJson
                                        )
                                    )
                                }
                                .onFailure { err ->
                                    dao.upsertAddon(
                                        addon.copy(
                                            lastStatus = "Unreachable",
                                            errorLog = err.localizedMessage ?: "Connection failed"
                                        )
                                    )
                                }
                                .isSuccess
                        }
                    }
                }.awaitAll()
            }
            val okCount = okFlags.count { it }
            showToast(
                if (settings.value.isArabic) "تم تحديث $okCount من ${list.size} إضافات"
                else "Refreshed $okCount/${list.size} addons"
            )
        }
    }

    val isFirebaseAiActive: Boolean get() = aiRepo.isFirebaseReady()

    fun setAiDeepMode(enabled: Boolean) {
        _aiDeepMode.value = enabled
    }

    fun cancelAiStream() {
        activeAiJob?.cancel()
        activeAiJob = null
        _isAiStreaming.value = false
        _aiChatMessages.value = _aiChatMessages.value.map { msg ->
            if (msg.isStreaming) msg.copy(isStreaming = false) else msg
        }
        if (_aiStreamingState.value is UiState.Loading) {
            _aiStreamingState.value = UiState.Idle
        }
    }

    fun retryLastAiPrompt() {
        val last = lastAiPromptPair ?: return
        sendAiPrompt(last.first, last.second)
    }

    // CINAR AI Operations (Real Firebase AI Logic — fast-first, multi-turn, cancellable)
    fun sendAiPrompt(prompt: String, modeLabel: String = "CINAR ASK") {
        val trimmed = prompt.trim()
        if (trimmed.isBlank()) return
        lastAiPromptPair = trimmed to modeLabel

        // Cancel any in-flight generation so rapid taps never collide or duplicate replies
        activeAiJob?.cancel()
        _aiChatMessages.value = _aiChatMessages.value.map { msg ->
            if (msg.isStreaming) msg.copy(isStreaming = false) else msg
        }

        val useDeep = _aiDeepMode.value
        val startedAt = System.currentTimeMillis()
        val historyPairs = _aiChatMessages.value
            .takeLast(6)
            .map { it.isUser to it.text }

        val userMsg = AiChatMessage("u_$startedAt", true, trimmed)
        val replyId = "a_${startedAt + 1}"
        _aiChatMessages.value = _aiChatMessages.value + userMsg
        _aiStreamingState.value = UiState.Loading
        _isAiStreaming.value = true

        val tasteContext = libraryItems.value.take(8).joinToString(", ") { "${it.title} (${it.listStatus})" }
        val fullPrompt = buildString {
            appendLine("Mode: $modeLabel")
            if (tasteContext.isNotBlank()) appendLine("User's CINAR library: $tasteContext")
            appendLine("User request: $trimmed")
        }

        activeAiJob = viewModelScope.launch {
            try {
                var lastText = ""
                var lastUiPushAt = 0L
                var lastResolvedTitles: List<String> = emptyList()
                var posterJob: Job? = null
                aiRepo.streamPrompt(
                    prompt = fullPrompt,
                    historyPairs = historyPairs,
                    deepMode = useDeep,
                    catalogPool = allLoadedMedia(),
                    isArabic = settings.value.isArabic
                ).collect { accumulated ->
                    lastText = accumulated
                    val now = System.currentTimeMillis()
                    val (cleanLive, liveTitles) = aiRepo.extractSuggestedTitles(accumulated)
                    // Throttle UI updates (~45ms) for silky-smooth rendering while tokens stream rapidly
                    if (now - lastUiPushAt >= 45L || lastUiPushAt == 0L) {
                        lastUiPushAt = now
                        _aiStreamingState.value = UiState.Success(cleanLive)
                        val existingRecs = _aiChatMessages.value.firstOrNull { it.id == replyId }?.recommendedItems.orEmpty()
                        val others = _aiChatMessages.value.filterNot { it.id == replyId }
                        _aiChatMessages.value = others + AiChatMessage(
                            id = replyId,
                            isUser = false,
                            text = cleanLive,
                            recommendedItems = existingRecs,
                            suggestedTitles = liveTitles,
                            responseTimeMs = now - startedAt,
                            isDeepMode = useDeep,
                            isStreaming = true
                        )
                    }
                    // Resolve official TMDB posters in parallel as soon as [[Title]] tags complete
                    if (liveTitles.isNotEmpty() && liveTitles != lastResolvedTitles) {
                        lastResolvedTitles = liveTitles
                        posterJob?.cancel()
                        posterJob = launch {
                            val matchedMedia = resolveAiMediaPosters(liveTitles)
                            if (matchedMedia.isNotEmpty()) {
                                _aiChatMessages.value = _aiChatMessages.value.map { msg ->
                                    if (msg.id == replyId) {
                                        msg.copy(recommendedItems = matchedMedia, suggestedTitles = liveTitles)
                                    } else msg
                                }
                            }
                        }
                    }
                }
                val totalMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(1L)
                if (lastText.isBlank()) {
                    val (msg, hint) = aiRepo.formatAiError(IllegalStateException("Empty AI response"), settings.value.isArabic)
                    _aiStreamingState.value = UiState.Error(msg, hint)
                } else {
                    val (finalClean, titles) = aiRepo.extractSuggestedTitles(lastText)
                    val existingRecs = _aiChatMessages.value.firstOrNull { it.id == replyId }?.recommendedItems.orEmpty()
                    val others = _aiChatMessages.value.filterNot { it.id == replyId }
                    _aiChatMessages.value = others + AiChatMessage(
                        id = replyId,
                        isUser = false,
                        text = finalClean,
                        recommendedItems = existingRecs,
                        suggestedTitles = titles,
                        responseTimeMs = totalMs,
                        isDeepMode = useDeep,
                        isStreaming = false
                    )
                    _aiStreamingState.value = UiState.Success(finalClean)
                    if (titles.isNotEmpty()) {
                        posterJob?.cancel()
                        val matchedMedia = resolveAiMediaPosters(titles)
                        _aiChatMessages.value = _aiChatMessages.value.map { msg ->
                            if (msg.id == replyId) {
                                msg.copy(
                                    text = finalClean,
                                    recommendedItems = if (matchedMedia.isNotEmpty()) matchedMedia else msg.recommendedItems,
                                    suggestedTitles = titles,
                                    responseTimeMs = totalMs,
                                    isStreaming = false
                                )
                            } else msg
                        }
                    }
                }
            } catch (e: CancellationException) {
                _aiChatMessages.value = _aiChatMessages.value.map { msg ->
                    if (msg.id == replyId) msg.copy(isStreaming = false) else msg
                }
                throw e
            } catch (e: Exception) {
                Log.e("CinarVM", "CINAR AI request failed", e)
                val (msg, hint) = aiRepo.formatAiError(e, settings.value.isArabic)
                _aiStreamingState.value = UiState.Error(msg, hint)
            } finally {
                _isAiStreaming.value = false
            }
        }
    }

    private suspend fun resolveAiMediaPosters(titles: List<String>): List<MediaItem> = withContext(Dispatchers.IO) {
        val localPool = allLoadedMedia()
        coroutineScope {
            titles.take(5).map { title ->
                async {
                    val cacheKey = title.trim().lowercase()
                    aiPosterCache[cacheKey]?.let { return@async it }
                    val localHit = localPool.firstOrNull {
                        it.title.equals(title, true) ||
                            it.originalTitle.equals(title, true) ||
                            it.title.contains(title, true)
                    }
                    if (localHit != null) {
                        aiPosterCache[cacheKey] = localHit
                        return@async localHit
                    }
                    val remote = runCatching { catalogRepo.searchAll(title, emptyList()) }.getOrNull()
                    val best = remote?.firstOrNull()
                    if (best != null) {
                        aiPosterCache[cacheKey] = best
                    }
                    best
                }
            }.awaitAll()
                .filterNotNull()
                .distinctBy { it.id }
        }
    }

    fun requestBlindPick(moodText: String) {
        viewModelScope.launch {
            _blindPickState.value = UiState.Loading
            _blindPickMedia.value = null
            aiRepo.generateBlindPick(moodText, settings.value.isArabic, allLoadedMedia())
                .onSuccess { pick ->
                    _blindPickState.value = UiState.Success(pick)
                    launch {
                        val matched = resolveAiMediaPosters(listOf(pick.title)).firstOrNull()
                        _blindPickMedia.value = matched
                    }
                }
                .onFailure {
                    val (msg, hint) = aiRepo.formatAiError(it, settings.value.isArabic)
                    _blindPickState.value = UiState.Error(msg, hint)
                }
        }
    }

    fun requestQuizQuestion(topic: String) {
        viewModelScope.launch {
            _quizState.value = UiState.Loading
            aiRepo.generateQuizQuestion(topic, settings.value.isArabic, allLoadedMedia())
                .onSuccess { _quizState.value = UiState.Success(it) }
                .onFailure {
                    val (msg, hint) = aiRepo.formatAiError(it, settings.value.isArabic)
                    _quizState.value = UiState.Error(msg, hint)
                }
        }
    }

    fun clearAiChat() {
        cancelAiStream()
        _aiChatMessages.value = emptyList()
        _aiStreamingState.value = UiState.Idle
    }

    // Settings Helpers
    fun setDarkTheme(enabled: Boolean) { viewModelScope.launch { preferences.setDarkTheme(enabled) } }
    fun setArabic(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setArabic(enabled)
            if (firebaseSync.currentUser != null) {
                firebaseSync.syncThemePreference(encodeCompactCloudThemeToken(settings.value.copy(isArabic = enabled)))
            }
        }
    }
    fun setThemePreset(preset: CinemaThemePreset) {
        viewModelScope.launch {
            preferences.setThemePreset(preset)
            if (firebaseSync.currentUser != null) {
                firebaseSync.syncThemePreference(encodeCompactCloudThemeToken(settings.value.copy(themePreset = preset)))
            }
        }
    }
    fun setAccessibility(enabled: Boolean) { viewModelScope.launch { preferences.setAccessibility(enabled) } }
    fun setReducedMotion(enabled: Boolean) { viewModelScope.launch { preferences.setReducedMotion(enabled) } }
    fun setWatchGoal(goal: Int) { viewModelScope.launch { preferences.setWatchGoal(goal) } }
    fun setProfileName(name: String) { viewModelScope.launch { preferences.setProfileName(name) } }
    fun completeOnboarding(genres: List<String>, isArabic: Boolean, goal: Int) {
        viewModelScope.launch { preferences.completeOnboarding(genres, isArabic, goal) }
    }
    fun setHomeOrder(order: List<String>) { viewModelScope.launch { preferences.setHomeOrder(order) } }
    fun updatePlayerSettings(block: (PlayerSettings) -> PlayerSettings) { viewModelScope.launch { preferences.updatePlayerSettings(block) } }
    fun updateSubtitleSettings(block: (SubtitleStyleSettings) -> SubtitleStyleSettings) { viewModelScope.launch { preferences.updateSubtitleSettings(block) } }
    fun updateFeatureFlags(block: (FeatureFlags) -> FeatureFlags) { viewModelScope.launch { preferences.updateFeatureFlags(block) } }
    fun updateDisplaySettings(block: (DisplaySettings) -> DisplaySettings) {
        viewModelScope.launch {
            preferences.updateDisplaySettings(block)
            if (firebaseSync.currentUser != null) {
                val updatedDisplay = block(settings.value.displaySettings)
                firebaseSync.syncThemePreference(encodeCompactCloudThemeToken(settings.value.copy(displaySettings = updatedDisplay)))
            }
        }
    }
    fun updatePosterSettings(block: (PosterStyleSettings) -> PosterStyleSettings) { viewModelScope.launch { preferences.updatePosterSettings(block) } }
    fun setSpotlightCompleted(completed: Boolean) { viewModelScope.launch { preferences.setSpotlightCompleted(completed) } }

    fun saveCustomTmdbKey(key: String) {
        val clean = key.trim()
        viewModelScope.launch {
            preferences.updateDisplaySettings { it.copy(customTmdbKey = clean) }
            api.setCustomTmdbKey(clean)
            loadCatalog()
            showToast(
                if (clean.isBlank()) "تمت العودة للمفتاح الافتراضي"
                else "تم حفظ مفتاح TMDB وتحديث الكتالوج"
            )
        }
    }

    fun importCustomFontUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                runCatching {
                    val dir = File(context.filesDir, "fonts").apply { mkdirs() }
                    val dest = File(dir, "custom_${System.currentTimeMillis()}.ttf")
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        dest.outputStream().use { output -> input.copyTo(output) }
                    } ?: return@withContext null
                    dest.absolutePath
                }.getOrNull()
            }
            if (savedPath != null) {
                preferences.updateDisplaySettings {
                    it.copy(fontChoice = ArabicFontChoice.CUSTOM, customFontPath = savedPath)
                }
                showToast("تم تطبيق الخط المخصص بنجاح")
            } else {
                showToast("تعذر قراءة ملف الخط (اختر TTF أو OTF)")
            }
        }
    }

    fun exportSetupCode(): String = preferences.exportSetupCode(settings.value)

    fun importSetupCode(code: String) {
        viewModelScope.launch {
            preferences.importSetupCode(code)
                .onSuccess { showToast("تم استيراد المظهر والإعدادات بنجاح") }
                .onFailure { err -> showToast(err.localizedMessage ?: "رمز الإعداد غير صالح") }
        }
    }

    fun factoryReset() {
        viewModelScope.launch {
            preferences.resetAllPreferences()
            api.setCustomTmdbKey("")
            loadCatalog()
            showToast("تمت إعادة ضبط إعدادات المظهر والمشغل")
        }
    }

    fun importCsvWatchlist(context: Context, uri: Uri, source: String) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: return@withContext 0
                    val lines = text.lines().filter { it.isNotBlank() }
                    if (lines.size <= 1) return@withContext 0
                    val header = parseCsvLine(lines.first()).map { it.lowercase().trim() }
                    val titleIdx = header.indexOfFirst { it == "title" || it == "name" }.coerceAtLeast(if (source == "letterboxd") 1 else 5)
                    val yearIdx = header.indexOfFirst { it.contains("year") }
                    val ratingIdx = header.indexOfFirst { it.contains("rating") || it.contains("your rating") }
                    val idIdx = header.indexOfFirst { it == "const" || it.contains("imdb") }
                    var imported = 0
                    val now = System.currentTimeMillis()
                    lines.drop(1).forEachIndexed { idx, raw ->
                        val cols = parseCsvLine(raw)
                        val title = cols.getOrNull(titleIdx)?.trim().orEmpty()
                        if (title.isBlank()) return@forEachIndexed
                        val year = cols.getOrNull(yearIdx)?.trim()?.toIntOrNull() ?: 2024
                        val rating = cols.getOrNull(ratingIdx)?.trim()?.toDoubleOrNull() ?: 0.0
                        val imdb = cols.getOrNull(idIdx)?.trim()?.takeIf { it.startsWith("tt") }
                        val mediaId = imdb ?: "csv_${source}_${title.hashCode()}_$idx"
                        dao.upsertLibraryItem(
                            LibraryItemEntity(
                                mediaId = mediaId,
                                title = title,
                                originalTitle = title,
                                mediaType = MediaType.MOVIE.name,
                                posterUrl = null,
                                backdropUrl = null,
                                rating = rating,
                                year = year,
                                country = "",
                                genresCsv = source.uppercase(),
                                listStatus = LibraryStatus.WATCHLIST.name,
                                customListId = null,
                                personalRating = rating.takeIf { it > 0.0 },
                                journalNote = "Imported from ${source.uppercase()}",
                                moodTag = "",
                                addedAt = now,
                                updatedAt = now
                            )
                        )
                        imported++
                    }
                    imported
                }.getOrDefault(-1)
            }
            if (result > 0) {
                showToast("تم استيراد $result عمل من ${source.uppercase()} إلى مكتبتك")
            } else if (result == 0) {
                showToast("لم يتم العثور على أعمال صالحة في الملف")
            } else {
                showToast("تعذر قراءة ملف CSV — تأكد من تنسيقه")
            }
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        val out = mutableListOf<String>()
        val cur = StringBuilder()
        var inQuotes = false
        for (ch in line) {
            when {
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    out.add(cur.toString())
                    cur.setLength(0)
                }
                else -> cur.append(ch)
            }
        }
        out.add(cur.toString())
        return out
    }

    fun openPersonWorks(person: PersonCredit) {
        viewModelScope.launch {
            _searchQuery.value = person.name
            _searchResults.value = UiState.Loading
            runCatching { catalogRepo.loadPersonWorks(person.id) }
                .onSuccess { list -> _searchResults.value = UiState.Success(list) }
                .onFailure { err -> _searchResults.value = UiState.Error(err.localizedMessage ?: "تعذر تحميل الأعمال") }
        }
    }

    fun openStudioWorks(studio: StudioTile) {
        viewModelScope.launch {
            _searchQuery.value = studio.name
            _searchResults.value = UiState.Loading
            runCatching {
                val loaded = catalogRepo.loadStudioWorks(studio, libraryItems.value)
                if (loaded.isNotEmpty()) loaded
                else if (studio.isAnimeStudio) _homeState.value.topAnime
                else _homeState.value.trendingShows + _homeState.value.popularMovies
            }
                .onSuccess { list -> _searchResults.value = UiState.Success(list.distinctBy { it.id }) }
                .onFailure { err -> _searchResults.value = UiState.Error(err.localizedMessage ?: "تعذر تحميل أعمال الشبكة") }
        }
    }

    fun openNetworkHub(studio: StudioTile, forceRefresh: Boolean = false) {
        val cached = if (!forceRefresh) studioWorksCache[studio.id] else null
        if (!cached.isNullOrEmpty()) {
            _networkHubState.value = NetworkHubUiState(
                activeStudio = studio,
                worksState = UiState.Success(cached)
            )
            return
        }
        networkHubJob?.cancel()
        _networkHubState.value = NetworkHubUiState(
            activeStudio = studio,
            worksState = UiState.Loading
        )
        networkHubJob = viewModelScope.launch {
            runCatching {
                val remote = catalogRepo.loadStudioWorks(studio, libraryItems.value)
                val home = _homeState.value
                val homeFallback = if (studio.isAnimeStudio) {
                    (home.topAnime + home.seasonalAnime + home.animeMovies)
                } else {
                    (home.trendingShows + home.popularMovies + home.topRatedMovies + home.topRatedSeries + home.classics)
                }
                val combined = (remote + if (remote.size < 8) homeFallback.take(18) else emptyList())
                    .filter { !it.posterUrl.isNullOrBlank() || it.localBackdropRes != null }
                    .distinctBy { it.id }
                combined
            }.onSuccess { list ->
                if (list.isNotEmpty()) {
                    studioWorksCache[studio.id] = list
                    _networkHubState.value = NetworkHubUiState(
                        activeStudio = studio,
                        worksState = UiState.Success(list)
                    )
                } else {
                    _networkHubState.value = NetworkHubUiState(
                        activeStudio = studio,
                        worksState = UiState.Error(
                            if (settings.value.isArabic) "لم يتم العثور على أعمال لهذه الشبكة حالياً"
                            else "No titles found for this network right now"
                        )
                    )
                }
            }.onFailure { err ->
                if (err is CancellationException) throw err
                _networkHubState.value = NetworkHubUiState(
                    activeStudio = studio,
                    worksState = UiState.Error(
                        err.localizedMessage ?: if (settings.value.isArabic) "تعذر تحميل أعمال الشبكة" else "Failed to load network catalog"
                    )
                )
            }
        }
    }

    fun openExternalPlayer(context: Context, url: String, title: String, choice: ExternalPlayerChoice) {
        runCatching {
            val isMagnet = url.startsWith("magnet:", ignoreCase = true)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                if (isMagnet) {
                    data = Uri.parse(url)
                } else {
                    setDataAndType(Uri.parse(url), "video/*")
                }
                putExtra("title", title)
                val pkg = when (choice) {
                    ExternalPlayerChoice.VLC -> "org.videolan.vlc"
                    ExternalPlayerChoice.JUST_PLAYER -> "com.brouken.player"
                    ExternalPlayerChoice.MX_PLAYER -> "com.mxtech.videoplayer.ad"
                    ExternalPlayerChoice.BUILTIN,
                    ExternalPlayerChoice.CHOOSER -> null
                }
                if (pkg != null) setPackage(pkg)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
            } else {
                val fallback = Intent(Intent.ACTION_VIEW).apply {
                    if (isMagnet) data = Uri.parse(url) else setDataAndType(Uri.parse(url), "video/*")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(Intent.createChooser(fallback, title))
            }
        }.onFailure {
            showToast("لا يوجد تطبيق متاح لفتح هذا الرابط")
        }
    }

    fun runNetworkDiagnostics() {
        viewModelScope.launch {
            _networkHealth.value = api.runNetworkTest()
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            dao.clearSourceHistory()
            showToast(if (settings.value.isArabic) "تم تنظيف ذاكرة التخزين المؤقت" else "Cache cleared successfully")
        }
    }

    // Local profiles replace Google Sign-In — Watch Rooms & Reviews remain optional cloud hooks

    fun createWatchRoom(roomName: String, item: MediaItem, onCreated: (String) -> Unit = {}) {
        val streamUrl = item.directSources.firstOrNull()?.url
            ?: "https://d2zihajmogu5jn.cloudfront.net/sintel/master.m3u8"
        viewModelScope.launch {
            firebaseSync.createWatchRoom(roomName, item.id, item.title, streamUrl)
                .onSuccess { code ->
                    openWatchRoom(code)
                    onCreated(code)
                    showToast(if (settings.value.isArabic) "تم إنشاء الغرفة: $code" else "Watch Room created: $code")
                }
                .onFailure { err -> showToast(err.localizedMessage ?: "Sign in with Google first") }
        }
    }

    fun joinWatchRoom(roomCode: String, onJoined: (String) -> Unit = {}) {
        val clean = roomCode.trim()
        viewModelScope.launch {
            firebaseSync.joinWatchRoom(clean)
                .onSuccess {
                    openWatchRoom(clean)
                    onJoined(clean)
                    showToast(if (settings.value.isArabic) "تم الانضمام للغرفة: $clean" else "Joined Watch Room: $clean")
                }
                .onFailure { err -> showToast(err.localizedMessage ?: "Unable to join room") }
        }
    }

    fun openWatchRoom(roomId: String) {
        _activeRoomId.value = roomId
        activeRoomJob?.cancel()
        activeRoomJob = viewModelScope.launch {
            firebaseSync.observeWatchRoom(roomId)
                .catch { e -> Log.w("CinarVM", "Room observer ended: ${e.message}") }
                .collect { _activeRoom.value = it }
        }
        roomMessagesJob?.cancel()
        roomMessagesJob = viewModelScope.launch {
            firebaseSync.observeRoomMessages(roomId)
                .catch { e -> Log.w("CinarVM", "Room messages ended: ${e.message}") }
                .collect { _roomMessages.value = it }
        }
    }

    fun closeWatchRoom() {
        activeRoomJob?.cancel()
        roomMessagesJob?.cancel()
        _activeRoomId.value = null
        _activeRoom.value = null
        _roomMessages.value = emptyList()
    }

    fun sendRoomChatMessage(text: String) {
        val room = _activeRoom.value ?: return
        val roomId = _activeRoomId.value ?: return
        viewModelScope.launch {
            firebaseSync.sendRoomMessage(roomId, room.memberUids, text)
                .onFailure { err -> showToast(err.localizedMessage ?: "Failed to send message") }
        }
    }

    fun updateActiveRoomPlayback(playing: Boolean, positionMs: Long) {
        val roomId = _activeRoomId.value ?: return
        viewModelScope.launch {
            firebaseSync.updateRoomPlayback(roomId, playing, positionMs)
        }
    }

    fun endActiveWatchRoom() {
        val roomId = _activeRoomId.value ?: return
        viewModelScope.launch {
            firebaseSync.endWatchRoom(roomId)
                .onSuccess { showToast(if (settings.value.isArabic) "تم إنهاء الغرفة" else "Watch Room ended") }
        }
    }

    fun postCommunityReview(item: MediaItem, rating: Double, content: String, hasSpoilers: Boolean) {
        viewModelScope.launch {
            firebaseSync.postReview(item.id, item.title, rating, content, hasSpoilers)
                .onSuccess { showToast(if (settings.value.isArabic) "تم نشر المراجعة" else "Review published") }
                .onFailure { err -> showToast(err.localizedMessage ?: "Sign in with Google to post reviews") }
        }
    }

    fun updateCommunityReview(reviewId: String, rating: Double, content: String, hasSpoilers: Boolean) {
        viewModelScope.launch {
            firebaseSync.updateReview(reviewId, rating, content, hasSpoilers)
                .onSuccess { showToast(if (settings.value.isArabic) "تم تحديث المراجعة" else "Review updated") }
                .onFailure { err -> showToast(err.localizedMessage ?: "Failed to update review") }
        }
    }

    fun deleteCommunityReview(reviewId: String) {
        viewModelScope.launch {
            firebaseSync.deleteReview(reviewId)
                .onSuccess { showToast(if (settings.value.isArabic) "تم حذف المراجعة" else "Review deleted") }
                .onFailure { err -> showToast(err.localizedMessage ?: "Failed to delete review") }
        }
    }

    companion object {
        const val OPENSUBTITLES_V3_ID = "org.stremio.opensubtitlesv3"
        const val OPENSUBTITLES_V3_URL = "https://opensubtitles-v3.strem.io/manifest.json"
    }
}

internal data class CloudThemePreference(
    val preset: CinemaThemePreset,
    val backgroundTheme: BackgroundTheme,
    val accentSwatch: AccentSwatch,
    val isArabic: Boolean
)

internal fun encodeCompactCloudThemeToken(settings: CinarAppSettings): String {
    val arFlag = if (settings.isArabic) 1 else 0
    return "V2:${settings.themePreset.ordinal}:${settings.displaySettings.backgroundTheme.ordinal}:${settings.displaySettings.accentSwatch.ordinal}:$arFlag"
        .take(40)
}

internal fun decodeCompactCloudThemeToken(token: String?): CloudThemePreference? {
    val raw = token?.trim() ?: return null
    if (!raw.startsWith("V2:")) return null
    val parts = raw.split(":")
    if (parts.size != 5) return null
    val presetIdx = parts[1].toIntOrNull() ?: return null
    val bgIdx = parts[2].toIntOrNull() ?: return null
    val accentIdx = parts[3].toIntOrNull() ?: return null
    val arFlag = parts[4].toIntOrNull() ?: return null
    val preset = CinemaThemePreset.entries.getOrNull(presetIdx) ?: return null
    val bg = BackgroundTheme.entries.getOrNull(bgIdx) ?: return null
    val accent = AccentSwatch.entries.getOrNull(accentIdx) ?: return null
    return CloudThemePreference(
        preset = preset,
        backgroundTheme = bg,
        accentSwatch = accent,
        isArabic = arFlag == 1
    )
}

