package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AddonInspectionResult
import com.example.core.ArabicFontChoice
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
import com.example.data.remote.MediaApiServices
import java.io.File
import com.example.data.remote.NetworkHealthResult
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
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
    val cinemaPicks: List<MediaItem> = emptyList(),
    val hiddenGems: List<MediaItem> = emptyList(),
    val upcomingCalendar: List<CalendarItem> = emptyList(),
    val collections: List<CinarCollection> = emptyList()
)

data class DetailUiState(
    val item: MediaItem? = null,
    val episodes: List<Episode> = emptyList(),
    val cast: List<String> = emptyList(),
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

class CinarViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val dao = CinarDatabase.getInstance(application).dao()
    val preferences = CinarPreferences(application)
    val api = MediaApiServices()
    val catalogRepo = MediaCatalogRepository(api)
    val subtitleEngine = SubtitleEngine()
    private val aiRepo = CinarAiRepository()
    private val firebaseSync = FirebaseSyncRepository(application)

    // Persistent Flows
    val settings: StateFlow<CinarAppSettings> = preferences.settings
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

    private val _noSourceAlert = MutableStateFlow<NoSourceAlert?>(null)
    val noSourceAlert: StateFlow<NoSourceAlert?> = _noSourceAlert.asStateFlow()

    fun dismissNoSourceAlert() { _noSourceAlert.value = null }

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

    // Addon Hub State
    private val _addonInspectionState = MutableStateFlow<UiState<AddonInspectionResult>>(UiState.Idle)
    val addonInspectionState: StateFlow<UiState<AddonInspectionResult>> = _addonInspectionState.asStateFlow()

    // Network Test & Toast Message
    private val _networkHealth = MutableStateFlow<NetworkHealthResult?>(null)
    val networkHealth: StateFlow<NetworkHealthResult?> = _networkHealth.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Real Non-AI Profile Avatars (Actors / Anime / Games)
    private val realAvatarCache = object : LinkedHashMap<String, List<RealAvatarOption>>(24, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<RealAvatarOption>>?): Boolean = size > 24
    }
    private val _realAvatars = MutableStateFlow<List<RealAvatarOption>>(emptyList())
    val realAvatars: StateFlow<List<RealAvatarOption>> = _realAvatars.asStateFlow()
    private val _realAvatarsLoading = MutableStateFlow(false)
    val realAvatarsLoading: StateFlow<Boolean> = _realAvatarsLoading.asStateFlow()
    private var avatarLoadJob: Job? = null

    // Optional Firebase Auth & Cloud Features
    private val _firebaseUser = MutableStateFlow<FirebaseUser?>(firebaseSync.currentUser)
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
        viewModelScope.launch {
            val saved = preferences.settings.first()
            if (saved.displaySettings.customTmdbKey.isNotBlank()) {
                api.setCustomTmdbKey(saved.displaySettings.customTmdbKey)
            }
            loadCatalog()
        }
    }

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
                    RealAvatarCategory.GAME -> api.fetchRealGameAvatars(cleanQuery)
                    RealAvatarCategory.ALL -> coroutineScope {
                        val a = async { api.fetchRealActorAvatars(cleanQuery) }
                        val b = async { api.fetchRealAnimeAvatars(cleanQuery) }
                        val c = async { api.fetchRealGameAvatars(cleanQuery) }
                        val actors = a.await().take(10)
                        val anime = b.await().take(10)
                        val games = c.await().take(10)
                        buildList {
                            val max = maxOf(actors.size, anime.size, games.size)
                            for (i in 0 until max) {
                                if (i < anime.size) add(anime[i])
                                if (i < games.size) add(games[i])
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

    fun switchProfile(profile: UserProfileEntity) {
        viewModelScope.launch {
            preferences.setActiveProfileId(profile.id)
            preferences.setProfileName(profile.displayName)
            preferences.setWatchGoal(profile.monthlyGoal)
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
        monthlyGoal: Int
    ) {
        viewModelScope.launch {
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
                displayName = displayName.trim().take(30),
                username = username.trim().removePrefix("@").take(20),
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
            showToast(
                if (existingId == null) {
                    if (settings.value.isArabic) "تم إنشاء بروفايل ${entity.displayName}" else "Profile ${entity.displayName} created"
                } else {
                    if (settings.value.isArabic) "تم تحديث بروفايل ${entity.displayName}" else "Profile ${entity.displayName} updated"
                }
            )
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
            preferences.setActiveProfileId(entity.id)
            preferences.setProfileName(entity.displayName)
            preferences.completeOnboarding(genres, isArabic, monthlyGoal)
        }
    }

    fun deleteProfile(id: String) {
        viewModelScope.launch {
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
                var merged = 0
                remoteItems.forEach { cloud ->
                    val existing = dao.getAllLibrarySync().firstOrNull { it.mediaId == cloud.mediaId }
                    val remoteTs = (cloud.updatedAt?.seconds ?: 0L) * 1000L
                    if (existing == null || remoteTs > existing.updatedAt) {
                        dao.upsertLibraryItem(
                            LibraryItemEntity(
                                mediaId = cloud.mediaId,
                                title = cloud.title,
                                originalTitle = existing?.originalTitle ?: cloud.title,
                                mediaType = cloud.mediaType,
                                posterUrl = cloud.posterUrl ?: existing?.posterUrl,
                                backdropUrl = existing?.backdropUrl ?: cloud.posterUrl,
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
                if (merged > 0) {
                    showToast(
                        if (settings.value.isArabic) "تمت مزامنة $merged أعمال من السحابة"
                        else "Synced $merged items from cloud"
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
                    cinemaPicks = snapshot.cinemaPicks,
                    hiddenGems = snapshot.hiddenGems,
                    upcomingCalendar = snapshot.upcomingCalendar,
                    collections = snapshot.collections
                )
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
        return (h.popularMovies + h.trendingShows + h.topRatedMovies + h.topRatedSeries + h.classics + h.cinemaPicks + h.topAnime + h.seasonalAnime + h.upcomingMovies)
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
            val eps = catalogRepo.loadEpisodesFor(item)
            val cast = catalogRepo.loadCastFor(item)
            _detailState.value = _detailState.value.copy(
                episodes = eps,
                cast = cast,
                isLoadingExtras = false
            )
        }

        viewModelScope.launch {
            val enabledAddons = dao.getEnabledAddons()
            val sources = catalogRepo.resolveSources(item, enabledAddons)
            _detailState.value = _detailState.value.copy(
                sources = sources,
                isLoadingSources = false
            )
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
            val directPlayable = filteredResolved.filter { !it.isTorrent && it.externalUrl == null && it.ytId == null }
            val externalOnly = resolvedSources.filter { it.isTorrent || it.externalUrl != null || it.ytId != null }
            val finalSources = when {
                selectedSource != null && !selectedSource.isTorrent && selectedSource.externalUrl == null && selectedSource.ytId == null -> {
                    (listOf(selectedSource) + directPlayable).distinctBy { it.url }
                }
                directPlayable.isNotEmpty() -> directPlayable
                item.isPlayableBuiltIn && item.directSources.isNotEmpty() -> item.directSources
                else -> {
                    // Honestly inform user there is no source instead of playing an unrelated demo video!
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

            val epsList = if (_detailState.value.item?.id == item.id) _detailState.value.episodes else emptyList()
            _playerSession.value = PlayerLaunchSession(
                item = item,
                episode = episode,
                episodes = epsList,
                sources = finalSources,
                initialSourceIndex = startIndex,
                resumePositionMs = resumePos
            )

            // Optionally fetch and attach remote Stremio subtitle tracks in background
            if (settings.value.subtitleSettings.secondaryAddonSubsEnabled && enabledAddons.isNotEmpty()) {
                launch {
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
                    } ?: remoteSubs.firstOrNull()
                    if (firstArabic != null) {
                        val rawText = api.downloadSubtitleText(firstArabic.url)
                        if (!rawText.isNullOrBlank()) {
                            val parsed = subtitleEngine.parse(
                                rawContent = rawText,
                                label = "${firstArabic.addonName} (${firstArabic.lang.uppercase()})",
                                fileName = "${firstArabic.id}.srt"
                            )
                            if (parsed.cues.isNotEmpty()) {
                                _availableSubtitles.value = listOf(parsed) + _availableSubtitles.value.filterNot { it.id == parsed.id }
                                if (settings.value.subtitleSettings.autoEnableSubtitles && _primarySubtitle.value?.label?.contains("Demo", true) == true) {
                                    _primarySubtitle.value = parsed
                                    _lastSubtitleReport.value = subtitleEngine.diagnose(parsed.cues, parsed.format, parsed.language)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    fun closePlayer() { _playerSession.value = null }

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

    // Search
    fun updateSearchQuery(q: String) { _searchQuery.value = q }

    fun performSearch(query: String = _searchQuery.value) {
        val clean = query.trim()
        _searchQuery.value = clean
        if (clean.isBlank()) {
            _searchResults.value = UiState.Idle
            return
        }
        viewModelScope.launch {
            _searchResults.value = UiState.Loading
            dao.upsertSearchQuery(SearchHistoryEntity(clean, System.currentTimeMillis()))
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

    fun refreshAllAddons() {
        viewModelScope.launch {
            val list = addons.value
            if (list.isEmpty()) {
                showToast(if (settings.value.isArabic) "لا توجد إضافات مثبتة للتحديث" else "No addons installed")
                return@launch
            }
            var okCount = 0
            list.forEach { addon ->
                api.inspectAddonManifest(addon.manifestUrl)
                    .onSuccess { res ->
                        okCount++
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
            }
            showToast(
                if (settings.value.isArabic) "تم تحديث $okCount من ${list.size} إضافات"
                else "Refreshed $okCount/${list.size} addons"
            )
        }
    }

    // CINAR AI Operations (Real Firebase AI Logic)
    fun sendAiPrompt(prompt: String, modeLabel: String = "CINAR ASK") {
        val trimmed = prompt.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            val userMsg = AiChatMessage("u_${System.currentTimeMillis()}", true, trimmed)
            val replyId = "a_${System.currentTimeMillis() + 1}"
            _aiChatMessages.value = _aiChatMessages.value + userMsg
            _aiStreamingState.value = UiState.Loading

            val tasteContext = libraryItems.value.take(8).joinToString(", ") { "${it.title} (${it.listStatus})" }
            val fullPrompt = buildString {
                appendLine("Mode: $modeLabel")
                if (tasteContext.isNotBlank()) appendLine("User's CINAR library: $tasteContext")
                appendLine("User request: $trimmed")
            }

            try {
                var lastText = ""
                aiRepo.streamPrompt(fullPrompt).collect { accumulated ->
                    lastText = accumulated
                    val (cleanLive, liveTitles) = aiRepo.extractSuggestedTitles(accumulated)
                    _aiStreamingState.value = UiState.Success(cleanLive)
                    val others = _aiChatMessages.value.filterNot { it.id == replyId }
                    _aiChatMessages.value = others + AiChatMessage(
                        id = replyId,
                        isUser = false,
                        text = cleanLive,
                        suggestedTitles = liveTitles
                    )
                }
                if (lastText.isBlank()) {
                    _aiStreamingState.value = UiState.Error("Empty AI response")
                } else {
                    val (finalClean, titles) = aiRepo.extractSuggestedTitles(lastText)
                    if (titles.isNotEmpty()) {
                        val matchedMedia = resolveAiMediaPosters(titles)
                        if (matchedMedia.isNotEmpty()) {
                            _aiChatMessages.value = _aiChatMessages.value.map { msg ->
                                if (msg.id == replyId) {
                                    msg.copy(text = finalClean, recommendedItems = matchedMedia, suggestedTitles = titles)
                                } else msg
                            }
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("CinarVM", "CINAR AI request failed", e)
                _aiStreamingState.value = UiState.Error(
                    e.localizedMessage ?: "AI request failed",
                    "تحقق من الاتصال وحاول مجدداً."
                )
            }
        }
    }

    private suspend fun resolveAiMediaPosters(titles: List<String>): List<MediaItem> = withContext(Dispatchers.IO) {
        val localPool = allLoadedMedia()
        val found = mutableListOf<MediaItem>()
        for (title in titles.take(5)) {
            val localHit = localPool.firstOrNull {
                it.title.equals(title, true) ||
                    it.originalTitle.equals(title, true) ||
                    it.title.contains(title, true)
            }
            if (localHit != null && found.none { it.id == localHit.id }) {
                found.add(localHit)
                continue
            }
            val remote = runCatching { catalogRepo.searchAll(title, emptyList()) }.getOrNull()
            val best = remote?.firstOrNull()
            if (best != null && found.none { it.id == best.id }) {
                found.add(best)
            }
        }
        found
    }

    fun requestBlindPick(moodText: String) {
        viewModelScope.launch {
            _blindPickState.value = UiState.Loading
            _blindPickMedia.value = null
            aiRepo.generateBlindPick(moodText, settings.value.isArabic)
                .onSuccess { pick ->
                    _blindPickState.value = UiState.Success(pick)
                    launch {
                        val matched = resolveAiMediaPosters(listOf(pick.title)).firstOrNull()
                        _blindPickMedia.value = matched
                    }
                }
                .onFailure { _blindPickState.value = UiState.Error(it.localizedMessage ?: "Failed to pick movie") }
        }
    }

    fun requestQuizQuestion(topic: String) {
        viewModelScope.launch {
            _quizState.value = UiState.Loading
            aiRepo.generateQuizQuestion(topic, settings.value.isArabic)
                .onSuccess { _quizState.value = UiState.Success(it) }
                .onFailure { _quizState.value = UiState.Error(it.localizedMessage ?: "Failed to load quiz") }
        }
    }

    fun clearAiChat() {
        _aiChatMessages.value = emptyList()
        _aiStreamingState.value = UiState.Idle
    }

    // Settings Helpers
    fun setDarkTheme(enabled: Boolean) { viewModelScope.launch { preferences.setDarkTheme(enabled) } }
    fun setArabic(enabled: Boolean) { viewModelScope.launch { preferences.setArabic(enabled) } }
    fun setThemePreset(preset: CinemaThemePreset) { viewModelScope.launch { preferences.setThemePreset(preset) } }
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
    fun updateDisplaySettings(block: (DisplaySettings) -> DisplaySettings) { viewModelScope.launch { preferences.updateDisplaySettings(block) } }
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
        val networkId = studio.tmdbNetworkId
        if (networkId == null) {
            performSearch(studio.name)
            return
        }
        viewModelScope.launch {
            _searchQuery.value = studio.name
            _searchResults.value = UiState.Loading
            runCatching { catalogRepo.loadNetworkWorks(networkId) }
                .onSuccess { list -> _searchResults.value = UiState.Success(list) }
                .onFailure { err -> _searchResults.value = UiState.Error(err.localizedMessage ?: "تعذر تحميل أعمال الشبكة") }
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
}
