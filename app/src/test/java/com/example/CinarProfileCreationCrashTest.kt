package com.example

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.core.LocalIsArabic
import com.example.core.MediaItem
import com.example.core.MediaType
import com.example.data.local.CinarDatabase
import com.example.data.local.CinarPreferences
import com.example.data.local.UserProfileEntity
import com.example.system.CinarWidgetSync
import com.example.ui.HomeUiState
import com.example.ui.screens.CinarHomeScreen
import com.example.ui.screens.CinarOnboardingScreen
import com.example.ui.screens.CinarProfilesScreen
import com.example.ui.theme.CINARTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class CinarProfileCreationCrashTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun onboardingScreen_createProfileAndTransitionToHome_doesNotCrash() {
        var submittedName = ""
        var submittedGoal = 0
        var submittedGenres: List<String> = emptyList()
        var showHome by mutableStateOf(false)

        val duplicateMovie = MediaItem(
            id = "mov_dup_1",
            title = "فيلم تجريبي",
            originalTitle = "Test Film",
            synopsis = "Synopsis",
            type = MediaType.MOVIE,
            year = 2025,
            rating = 8.4,
            genres = listOf("Sci-Fi", "Mystery")
        )
        val duplicateAnime = MediaItem(
            id = "ani_dup_1",
            title = "أنمي تجريبي",
            originalTitle = "Test Anime",
            synopsis = "Synopsis",
            type = MediaType.ANIME,
            year = 2025,
            rating = 8.9,
            genres = listOf("Anime", "Action")
        )
        val testHomeState = HomeUiState(
            isLoading = false,
            heroItems = listOf(duplicateMovie),
            popularMovies = listOf(duplicateMovie, duplicateMovie),
            topRatedMovies = listOf(duplicateMovie, duplicateMovie),
            trendingShows = listOf(duplicateMovie),
            topAnime = listOf(duplicateAnime, duplicateAnime),
            seasonalAnime = listOf(duplicateAnime, duplicateAnime)
        )

        composeRule.setContent {
            CINARTheme(darkTheme = true) {
                CompositionLocalProvider(LocalIsArabic provides true) {
                    if (!showHome) {
                        CinarOnboardingScreen(
                            initialArabic = true,
                            initialGoal = 12,
                            realAvatars = emptyList(),
                            realAvatarsLoading = false,
                            onLoadRealAvatars = { _, _ -> },
                            onLanguageChange = {},
                            onFinishSelfProfile = { name, _, _, _, _, _, _, _, genres, _, goal ->
                                submittedName = name
                                submittedGenres = genres
                                submittedGoal = goal
                                showHome = true
                            }
                        )
                    } else {
                        CinarHomeScreen(
                            state = testHomeState,
                            watchProgress = emptyList(),
                            homeSectionOrder = listOf(
                                "continue", "top10_movies", "movies", "top10_series",
                                "trending", "anime", "classics", "people", "studios",
                                "upcoming", "collections", "cinema_picks"
                            ),
                            enableAi = true,
                            addonsCount = 0,
                            activeProfile = UserProfileEntity(
                                id = "p_test",
                                displayName = submittedName,
                                username = "cinar_user",
                                bio = "",
                                avatarResName = "avatar_nuvio_royal",
                                avatarFilePath = null,
                                avatarRemoteUrl = null,
                                pinCode = "",
                                isKidsMode = false,
                                favoriteGenresCsv = submittedGenres.joinToString(","),
                                monthlyGoal = submittedGoal
                            ),
                            profileName = submittedName,
                            onOpenProfiles = {},
                            onOpenAddonGuide = {},
                            onItemClick = {},
                            onItemLongClick = {},
                            onPlayNow = {},
                            onAddWatchlist = { _, _ -> },
                            onPersonClick = {},
                            onStudioClick = {},
                            onOpenAiHub = {},
                            onOpenCommandCenter = {},
                            onOpenNotifications = {},
                            onOpenSwipe = {},
                            onOpenCalendar = {},
                            onRetry = {}
                        )
                    }
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_skip_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("onboarding_name_input").performScrollTo().performTextInput("باسل")
        composeRule.onNodeWithTag("onboarding_genre_Anime").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_goal_plus").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_start_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals("باسل", submittedName)
        assertEquals(13, submittedGoal)
        assertTrue(submittedGenres.contains("Anime"))
        assertTrue(showHome)
    }

    @Test
    fun profilesScreen_createNewProfileSheet_savesWithoutCrash() {
        var savedProfileName = ""
        val existing = UserProfileEntity(
            id = "p_1",
            displayName = "سينار",
            username = "cinar",
            bio = "",
            avatarResName = "avatar_nuvio_royal",
            avatarFilePath = null,
            avatarRemoteUrl = null,
            pinCode = "",
            isKidsMode = false,
            favoriteGenresCsv = "Drama",
            monthlyGoal = 12
        )

        composeRule.setContent {
            CINARTheme(darkTheme = true) {
                CompositionLocalProvider(LocalIsArabic provides true) {
                    CinarProfilesScreen(
                        profiles = listOf(existing),
                        activeProfileId = existing.id,
                        realAvatars = emptyList(),
                        realAvatarsLoading = false,
                        onLoadRealAvatars = { _, _ -> },
                        onBack = {},
                        onSelectProfile = {},
                        onSaveProfile = { _, name, _, _, _, _, _, _, _, _, _ ->
                            savedProfileName = name
                        },
                        onDeleteProfile = {}
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("create_profile_card").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("profile_name_field").performScrollTo().performTextInput("ملف جديد")
        composeRule.onNodeWithTag("save_profile_btn").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals("ملف جديد", savedProfileName)
    }

    @Test
    fun atomicOnboardingProfilePersistence_savesRoomAndPreferencesCleanly() = runBlocking {
        withTimeout(10_000L) {
            val context = ApplicationProvider.getApplicationContext<Application>()
            val prefs = CinarPreferences(context)
            val dao = CinarDatabase.getInstance(context).dao()
            prefs.resetAllPreferences()

            val profile = UserProfileEntity(
                id = "profile_atomic_1",
                displayName = "سارة",
                username = "sara_cinar",
                bio = "عاشقة الغموض",
                avatarResName = "avatar_nuvio_gold",
                avatarFilePath = null,
                avatarRemoteUrl = null,
                pinCode = "1234",
                isKidsMode = false,
                favoriteGenresCsv = "Mystery,Sci-Fi",
                monthlyGoal = 16
            )
            dao.upsertProfile(profile)
            prefs.completeOnboardingWithProfile(
                profileId = profile.id,
                displayName = profile.displayName,
                genres = listOf("Mystery", "Sci-Fi"),
                isArabic = true,
                goal = profile.monthlyGoal,
                spotlightCompleted = false
            )

            val savedSettings = prefs.settings.first()
            val savedProfiles = dao.getAllProfilesSync()

            assertTrue(savedSettings.onboardingCompleted)
            assertFalse(savedSettings.spotlightCompleted)
            assertEquals("profile_atomic_1", savedSettings.activeProfileId)
            assertEquals("سارة", savedSettings.profileName)
            assertEquals(16, savedSettings.watchGoalMonthly)
            assertTrue(savedProfiles.any { it.id == "profile_atomic_1" && it.displayName == "سارة" })
        }
    }

    @Test
    fun widgetSync_updateContinueState_isSafeUnderRobolectric() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        CinarWidgetSync.updateContinueState(
            context = context,
            title = "CINAR",
            subtitle = "أكمل المشاهدة",
            savedCount = 3
        )
    }
}
