package com.example.data.local

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.AccentSwatch
import com.example.core.ArabicFontChoice
import com.example.core.BackgroundTheme
import com.example.core.CinemaThemePreset
import com.example.core.DisplaySettings
import com.example.core.ExternalPlayerChoice
import com.example.core.FeatureFlags
import com.example.core.PlayerSettings
import com.example.core.PosterFrameStyle
import com.example.core.PosterSizePreset
import com.example.core.PosterStyleSettings
import com.example.core.SubtitleStyleSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.cinarDataStore by preferencesDataStore(name = "cinar_settings")

data class CinarAppSettings(
    val darkTheme: Boolean = true,
    val isArabic: Boolean = true,
    val themePreset: CinemaThemePreset = CinemaThemePreset.VIOLET_CYAN,
    val accessibilityMode: Boolean = false,
    val reducedMotion: Boolean = false,
    val watchGoalMonthly: Int = 12,
    val profileName: String = "سينار",
    val activeProfileId: String = "profile_default",
    val onboardingCompleted: Boolean = false,
    val spotlightCompleted: Boolean = false,
    val favoriteGenres: List<String> = emptyList(),
    val homeSectionOrder: List<String> = listOf(
        "continue", "top10_movies", "movies", "top10_series", "trending", "anime", "classics", "people", "studios", "upcoming", "collections", "cinema_picks"
    ),
    val playerSettings: PlayerSettings = PlayerSettings(),
    val subtitleSettings: SubtitleStyleSettings = SubtitleStyleSettings(),
    val posterSettings: PosterStyleSettings = PosterStyleSettings(),
    val displaySettings: DisplaySettings = DisplaySettings(),
    val featureFlags: FeatureFlags = FeatureFlags(),
    val followedPeople: Set<String> = emptySet()
)

class CinarPreferences(private val context: Context) {
    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val IS_ARABIC = booleanPreferencesKey("is_arabic")
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val ACCESSIBILITY = booleanPreferencesKey("accessibility_mode")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val WATCH_GOAL = intPreferencesKey("watch_goal_monthly")
        val PROFILE_NAME = stringPreferencesKey("profile_name")
        val ACTIVE_PROFILE_ID = stringPreferencesKey("active_profile_id")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val SPOTLIGHT_COMPLETED = booleanPreferencesKey("spotlight_completed")
        val FAVORITE_GENRES = stringPreferencesKey("favorite_genres")
        val HOME_ORDER = stringPreferencesKey("home_section_order")

        // Display & Theme Studio
        val BG_THEME = stringPreferencesKey("display_bg_theme")
        val ACCENT_SWATCH = stringPreferencesKey("display_accent_swatch")
        val FONT_CHOICE = stringPreferencesKey("display_font_choice")
        val FONT_MIGRATION_V2 = booleanPreferencesKey("display_font_migrated_alexandria_v2")
        val FONT_MIGRATION_V3 = booleanPreferencesKey("display_font_migrated_playfair_v3")
        val FONT_MIGRATION_V4 = booleanPreferencesKey("display_font_migrated_modern_v4")
        val THEME_MIGRATION_V3 = booleanPreferencesKey("display_theme_migrated_olive_v3")
        val CUSTOM_FONT_PATH = stringPreferencesKey("display_custom_font_path")
        val FONT_SCALE = floatPreferencesKey("display_font_scale")
        val FONT_WEIGHT_BIAS = intPreferencesKey("display_font_weight_bias")
        val SHOW_TITLE_LOGO = booleanPreferencesKey("display_show_title_logo")
        val HIDE_SYNOPSIS_SPOILER = booleanPreferencesKey("display_hide_synopsis_spoiler")
        val HERO_ROTATE_SEC = intPreferencesKey("display_hero_rotate_sec")
        val EFFECTS_LEVEL = stringPreferencesKey("display_effects_level")
        val OPENING_ANIM = booleanPreferencesKey("display_opening_anim")
        val EMOJI_ICON_GLOW = booleanPreferencesKey("display_emoji_icon_glow")
        val REGION_CODE = stringPreferencesKey("display_region_code")
        val CUSTOM_TMDB_KEY = stringPreferencesKey("display_custom_tmdb_key")

        // Poster Lab
        val POSTER_FRAME = stringPreferencesKey("poster_frame")
        val POSTER_SIZE = stringPreferencesKey("poster_size")
        val POSTER_RADIUS = floatPreferencesKey("poster_radius")
        val POSTER_SPACING = floatPreferencesKey("poster_spacing")
        val POSTER_LANDSCAPE = booleanPreferencesKey("poster_landscape")
        val POSTER_SHOW_TITLE = booleanPreferencesKey("poster_show_title")
        val POSTER_ARABIC = booleanPreferencesKey("poster_arabic")
        val POSTER_SHOW_RATINGS = booleanPreferencesKey("poster_show_ratings")
        val POSTER_MULTI_RATINGS = booleanPreferencesKey("poster_multi_ratings")
        val POSTER_DYNAMIC_TINT = booleanPreferencesKey("poster_dynamic_tint")
        val POSTER_RATING_PLACEMENT = stringPreferencesKey("poster_rating_placement")
        val POSTER_R_IMDB = booleanPreferencesKey("poster_r_imdb")
        val POSTER_R_LB = booleanPreferencesKey("poster_r_lb")
        val POSTER_R_RT_CRITICS = booleanPreferencesKey("poster_r_rt_critics")
        val POSTER_R_RT_AUD = booleanPreferencesKey("poster_r_rt_aud")
        val POSTER_R_MC = booleanPreferencesKey("poster_r_mc")
        val POSTER_R_TRAKT = booleanPreferencesKey("poster_r_trakt")
        val POSTER_R_TMDB = booleanPreferencesKey("poster_r_tmdb")
        val POSTER_R_MAL = booleanPreferencesKey("poster_r_mal")

        // Player
        val DEFAULT_QUALITY = stringPreferencesKey("default_quality")
        val AUTO_PLAY_BEST = booleanPreferencesKey("player_auto_best")
        val AUTO_NEXT = booleanPreferencesKey("auto_next_episode")
        val AUTO_SOURCE = booleanPreferencesKey("auto_source_switch")
        val AMBIENT_GLOW = booleanPreferencesKey("ambient_glow")
        val AUDIO_BOOST = booleanPreferencesKey("audio_boost")
        val DIALOGUE_MODE = booleanPreferencesKey("dialogue_mode")
        val AUDIO_DELAY_MS = longPreferencesKey("audio_delay_ms")
        val DEFAULT_SPEED = floatPreferencesKey("default_speed")
        val DATA_SAVER = booleanPreferencesKey("data_saver")
        val LOW_NETWORK = booleanPreferencesKey("low_network")
        val SMART_INTRO = booleanPreferencesKey("smart_intro_skip")
        val SKIP_OUTRO = booleanPreferencesKey("player_skip_outro")
        val CONTENT_ADVISORY = booleanPreferencesKey("player_content_advisory")
        val RESUME_LAST = booleanPreferencesKey("player_resume_last")
        val SHOW_TORRENT = booleanPreferencesKey("player_show_torrent")
        val SEEK_STEP_SEC = intPreferencesKey("player_seek_step_sec")
        val EXTERNAL_PLAYER = stringPreferencesKey("player_external")
        val ANIME_SPEED = floatPreferencesKey("anime_speed")
        val AUDIO_PRESET = stringPreferencesKey("player_audio_preset")
        val EQ_BANDS_CSV = stringPreferencesKey("player_eq_bands_csv")
        val P2P_PERMANENT_CONSENT = booleanPreferencesKey("player_p2p_permanent_consent")
        val HDR_CINEMA_MODE = booleanPreferencesKey("player_hdr_cinema_mode")
        val CINEMA_AUDIO_MODE = booleanPreferencesKey("player_cinema_audio_mode")

        // Subtitles
        val SUB_FONT_SP = floatPreferencesKey("sub_font_sp")
        val SUB_COLOR = longPreferencesKey("sub_color_hex")
        val SUB_BG_ALPHA = floatPreferencesKey("sub_bg_alpha")
        val SUB_MARGIN = floatPreferencesKey("sub_bottom_margin")
        val SUB_OFFSET_MS = longPreferencesKey("sub_offset_ms")
        val SUB_DUAL = booleanPreferencesKey("sub_dual")
        val SUB_SAFE_AREA = booleanPreferencesKey("sub_safe_area")
        val SUB_FONT_PRESET = stringPreferencesKey("sub_font_preset")
        val SUB_AUTO_MATCH = booleanPreferencesKey("sub_auto_match")
        val SUB_AUTO_ENABLE = booleanPreferencesKey("sub_auto_enable")
        val SUB_PREF_LANG = stringPreferencesKey("sub_pref_lang")
        val SUB_AR_VARIANT = stringPreferencesKey("sub_ar_variant")
        val SUB_FALLBACK_LANG = stringPreferencesKey("sub_fallback_lang")
        val SUB_AUDIO_LANG = stringPreferencesKey("sub_audio_lang")
        val SUB_SECONDARY_ADDON = booleanPreferencesKey("sub_secondary_addon")
        val SUB_AUTO_SYNC = booleanPreferencesKey("sub_auto_sync")
        val SUB_FIX_AR_PUNCT = booleanPreferencesKey("sub_fix_ar_punct")
        val SUB_STRIP_SDH = booleanPreferencesKey("sub_strip_sdh")
        val SUB_BOLD = booleanPreferencesKey("sub_bold")
        val SUB_OUTLINE = floatPreferencesKey("sub_outline")
        val SUB_LINE_SPACING = floatPreferencesKey("sub_line_spacing")

        // Feature flags
        val FF_AI = booleanPreferencesKey("ff_ai")
        val FF_AMBIENT = booleanPreferencesKey("ff_ambient")
        val FF_SWIPE = booleanPreferencesKey("ff_swipe")
        val FF_WATCH_PARTY = booleanPreferencesKey("ff_watch_party")
        val FF_SPOILER = booleanPreferencesKey("ff_spoiler")
        val FF_QUICK_PREVIEW = booleanPreferencesKey("ff_quick_preview")
        val FF_LOW_RAM = booleanPreferencesKey("ff_low_ram")
        val FF_ALERTS = booleanPreferencesKey("ff_alerts")
        val FF_SFX = booleanPreferencesKey("ff_sfx")

        val FOLLOWED_PEOPLE = stringPreferencesKey("followed_people_json")
    }

    private val defaultHomeOrder = listOf(
        "continue", "top10_movies", "movies", "top10_series", "trending", "anime", "classics", "people", "studios", "upcoming", "collections", "cinema_picks"
    )

    val settings: Flow<CinarAppSettings> = context.cinarDataStore.data.map { prefs ->
        val presetName = prefs[Keys.THEME_PRESET] ?: CinemaThemePreset.VIOLET_CYAN.name
        val preset = CinemaThemePreset.entries.firstOrNull { it.name == presetName }
            ?: CinemaThemePreset.VIOLET_CYAN
        val rawOrder = prefs[Keys.HOME_ORDER]
        val order = if (rawOrder.isNullOrBlank()) {
            defaultHomeOrder
        } else {
            val parsed = rawOrder.split(",").filter { it.isNotBlank() }
            (parsed + defaultHomeOrder.filterNot { it in parsed })
        }

        val migratedThemeV3 = prefs[Keys.THEME_MIGRATION_V3] ?: false
        val bgTheme = if (!migratedThemeV3) {
            BackgroundTheme.QUIET_OLIVE_NOIR
        } else {
            BackgroundTheme.entries.firstOrNull { it.name == prefs[Keys.BG_THEME] } ?: BackgroundTheme.QUIET_OLIVE_NOIR
        }
        val accent = if (!migratedThemeV3) {
            AccentSwatch.OBSIDIAN_OLIVE_STONE
        } else {
            AccentSwatch.entries.firstOrNull { it.name == prefs[Keys.ACCENT_SWATCH] } ?: AccentSwatch.OBSIDIAN_OLIVE_STONE
        }
        val migratedFontV4 = prefs[Keys.FONT_MIGRATION_V4] ?: false
        val font = if (!migratedFontV4) {
            ArabicFontChoice.EDITORIAL_PLAYFAIR
        } else {
            ArabicFontChoice.entries.firstOrNull { it.name == prefs[Keys.FONT_CHOICE] } ?: ArabicFontChoice.EDITORIAL_PLAYFAIR
        }
        val frame = PosterFrameStyle.entries.firstOrNull { it.name == prefs[Keys.POSTER_FRAME] } ?: PosterFrameStyle.GLASS
        val pSize = PosterSizePreset.entries.firstOrNull { it.name == prefs[Keys.POSTER_SIZE] } ?: PosterSizePreset.MEDIUM
        val extPlayer = ExternalPlayerChoice.entries.firstOrNull { it.name == prefs[Keys.EXTERNAL_PLAYER] } ?: ExternalPlayerChoice.BUILTIN

        CinarAppSettings(
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            isArabic = prefs[Keys.IS_ARABIC] ?: true,
            themePreset = preset,
            accessibilityMode = prefs[Keys.ACCESSIBILITY] ?: false,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            watchGoalMonthly = prefs[Keys.WATCH_GOAL] ?: 12,
            profileName = prefs[Keys.PROFILE_NAME] ?: "",
            activeProfileId = prefs[Keys.ACTIVE_PROFILE_ID] ?: "",
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            spotlightCompleted = prefs[Keys.SPOTLIGHT_COMPLETED] ?: false,
            favoriteGenres = (prefs[Keys.FAVORITE_GENRES] ?: "").split(",").filter { it.isNotBlank() },
            homeSectionOrder = order,
            displaySettings = DisplaySettings(
                backgroundTheme = bgTheme,
                accentSwatch = accent,
                fontChoice = font,
                customFontPath = prefs[Keys.CUSTOM_FONT_PATH],
                fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
                fontWeightBias = prefs[Keys.FONT_WEIGHT_BIAS] ?: 0,
                showTitleLogo = prefs[Keys.SHOW_TITLE_LOGO] ?: true,
                hideSynopsisSpoiler = prefs[Keys.HIDE_SYNOPSIS_SPOILER] ?: false,
                heroAutoRotateSeconds = prefs[Keys.HERO_ROTATE_SEC] ?: 7,
                effectsLevel = prefs[Keys.EFFECTS_LEVEL] ?: "high",
                openingAnimationEnabled = prefs[Keys.OPENING_ANIM] ?: true,
                emojiIconGlowEnabled = prefs[Keys.EMOJI_ICON_GLOW] ?: true,
                regionCode = prefs[Keys.REGION_CODE] ?: "SA",
                customTmdbKey = prefs[Keys.CUSTOM_TMDB_KEY].orEmpty()
            ),
            posterSettings = PosterStyleSettings(
                frameStyle = frame,
                sizePreset = pSize,
                cornerRadiusDp = prefs[Keys.POSTER_RADIUS] ?: 20f,
                spacingDp = prefs[Keys.POSTER_SPACING] ?: 12f,
                landscapeMode = prefs[Keys.POSTER_LANDSCAPE] ?: false,
                showTitleUnderPoster = prefs[Keys.POSTER_SHOW_TITLE] ?: true,
                preferArabicPosters = prefs[Keys.POSTER_ARABIC] ?: true,
                showRatingsOnPoster = prefs[Keys.POSTER_SHOW_RATINGS] ?: true,
                showMultiRatings = prefs[Keys.POSTER_MULTI_RATINGS] ?: true,
                dynamicBackdropTint = prefs[Keys.POSTER_DYNAMIC_TINT] ?: true,
                ratingPlacement = prefs[Keys.POSTER_RATING_PLACEMENT] ?: "bottom",
                showImdbRating = prefs[Keys.POSTER_R_IMDB] ?: true,
                showLetterboxdRating = prefs[Keys.POSTER_R_LB] ?: true,
                showRtCriticsRating = prefs[Keys.POSTER_R_RT_CRITICS] ?: true,
                showRtAudienceRating = prefs[Keys.POSTER_R_RT_AUD] ?: false,
                showMetacriticRating = prefs[Keys.POSTER_R_MC] ?: true,
                showTraktRating = prefs[Keys.POSTER_R_TRAKT] ?: false,
                showTmdbRating = prefs[Keys.POSTER_R_TMDB] ?: true,
                showMalRating = prefs[Keys.POSTER_R_MAL] ?: true
            ),
            playerSettings = PlayerSettings(
                defaultQuality = prefs[Keys.DEFAULT_QUALITY] ?: "Auto",
                autoPlayBestSource = prefs[Keys.AUTO_PLAY_BEST] ?: false,
                autoNextEpisode = prefs[Keys.AUTO_NEXT] ?: true,
                autoSourceSwitch = prefs[Keys.AUTO_SOURCE] ?: true,
                ambientGlow = prefs[Keys.AMBIENT_GLOW] ?: true,
                audioBoostEnabled = prefs[Keys.AUDIO_BOOST] ?: false,
                dialogueModeEnabled = prefs[Keys.DIALOGUE_MODE] ?: false,
                audioDelayMs = prefs[Keys.AUDIO_DELAY_MS] ?: 0L,
                defaultSpeed = prefs[Keys.DEFAULT_SPEED] ?: 1.0f,
                dataSaver = prefs[Keys.DATA_SAVER] ?: false,
                lowNetworkMode = prefs[Keys.LOW_NETWORK] ?: false,
                smartIntroSkip = prefs[Keys.SMART_INTRO] ?: true,
                skipOutroEnabled = prefs[Keys.SKIP_OUTRO] ?: false,
                contentAdvisoryWarnings = prefs[Keys.CONTENT_ADVISORY] ?: true,
                resumeLastPositionAndSource = prefs[Keys.RESUME_LAST] ?: true,
                showTorrentSources = prefs[Keys.SHOW_TORRENT] ?: true,
                seekStepSeconds = prefs[Keys.SEEK_STEP_SEC] ?: 10,
                externalPlayer = extPlayer,
                profileAnimeSpeed = prefs[Keys.ANIME_SPEED] ?: 1.1f,
                audioPreset = com.example.core.CinarAudioPreset.entries.firstOrNull { it.name == prefs[Keys.AUDIO_PRESET] }
                    ?: com.example.core.CinarAudioPreset.STANDARD,
                eqBandsCsv = prefs[Keys.EQ_BANDS_CSV] ?: "0.0,0.0,0.0,0.0,0.0",
                p2pPermanentConsent = prefs[Keys.P2P_PERMANENT_CONSENT] ?: false,
                hdrCinemaMode = prefs[Keys.HDR_CINEMA_MODE] ?: false,
                cinemaAudioMode = prefs[Keys.CINEMA_AUDIO_MODE] ?: false
            ),
            subtitleSettings = SubtitleStyleSettings(
                fontSizeSp = prefs[Keys.SUB_FONT_SP] ?: 18f,
                textColorHex = prefs[Keys.SUB_COLOR] ?: 0xFFFFFFFF,
                backgroundColorAlpha = prefs[Keys.SUB_BG_ALPHA] ?: 0.62f,
                bottomMarginDp = prefs[Keys.SUB_MARGIN] ?: 44f,
                offsetMs = prefs[Keys.SUB_OFFSET_MS] ?: 0L,
                dualSubEnabled = prefs[Keys.SUB_DUAL] ?: false,
                safeAreaEnabled = prefs[Keys.SUB_SAFE_AREA] ?: true,
                fontPreset = prefs[Keys.SUB_FONT_PRESET] ?: "Cairo",
                autoMatchEnabled = prefs[Keys.SUB_AUTO_MATCH] ?: true,
                autoEnableSubtitles = prefs[Keys.SUB_AUTO_ENABLE] ?: true,
                preferredLanguage = prefs[Keys.SUB_PREF_LANG] ?: "ar",
                arabicVariant = prefs[Keys.SUB_AR_VARIANT] ?: "fusha",
                fallbackLanguage = prefs[Keys.SUB_FALLBACK_LANG] ?: "en",
                audioLanguage = prefs[Keys.SUB_AUDIO_LANG] ?: "original",
                secondaryAddonSubsEnabled = prefs[Keys.SUB_SECONDARY_ADDON] ?: true,
                autoSyncEnabled = prefs[Keys.SUB_AUTO_SYNC] ?: true,
                fixArabicPunctuation = prefs[Keys.SUB_FIX_AR_PUNCT] ?: true,
                stripSoundDescriptions = prefs[Keys.SUB_STRIP_SDH] ?: false,
                boldWeight = prefs[Keys.SUB_BOLD] ?: false,
                outlineStrength = prefs[Keys.SUB_OUTLINE] ?: 1.0f,
                lineSpacingMultiplier = prefs[Keys.SUB_LINE_SPACING] ?: 1.25f
            ),
            featureFlags = FeatureFlags(
                enableAiFeatures = prefs[Keys.FF_AI] ?: true,
                enableAmbientColors = prefs[Keys.FF_AMBIENT] ?: true,
                enableSwipeDiscovery = prefs[Keys.FF_SWIPE] ?: true,
                enableWatchParty = prefs[Keys.FF_WATCH_PARTY] ?: true,
                enableSpoilerFilter = prefs[Keys.FF_SPOILER] ?: true,
                enableQuickPreview = prefs[Keys.FF_QUICK_PREVIEW] ?: true,
                enableLowRamMode = prefs[Keys.FF_LOW_RAM] ?: false,
                enableEpisodeAlerts = prefs[Keys.FF_ALERTS] ?: true,
                enableSoundEffects = prefs[Keys.FF_SFX] ?: false
            ),
            followedPeople = parseFollowedPeople(prefs[Keys.FOLLOWED_PEOPLE])
        )
    }

    private fun parseFollowedPeople(raw: String?): Set<String> {
        if (raw.isNullOrBlank()) return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i).trim()
                    if (v.isNotBlank()) add(v)
                }
            }
        }.getOrDefault(emptySet())
    }

    suspend fun toggleFollowPerson(name: String): Boolean {
        val clean = name.trim()
        if (clean.isBlank()) return false
        var nowFollowing = false
        context.cinarDataStore.edit { prefs ->
            val cur = parseFollowedPeople(prefs[Keys.FOLLOWED_PEOPLE]).toMutableSet()
            val existing = cur.firstOrNull { it.equals(clean, ignoreCase = true) }
            if (existing != null) {
                cur.remove(existing)
                nowFollowing = false
            } else {
                cur.add(clean)
                nowFollowing = true
            }
            prefs[Keys.FOLLOWED_PEOPLE] = JSONArray(cur.toList()).toString()
        }
        return nowFollowing
    }

    suspend fun setDarkTheme(enabled: Boolean) { context.cinarDataStore.edit { it[Keys.DARK_THEME] = enabled } }
    suspend fun setArabic(enabled: Boolean) { context.cinarDataStore.edit { it[Keys.IS_ARABIC] = enabled } }
    suspend fun setThemePreset(preset: CinemaThemePreset) {
        context.cinarDataStore.edit {
            it[Keys.THEME_PRESET] = preset.name
            it[Keys.THEME_MIGRATION_V3] = true
            when (preset) {
                CinemaThemePreset.VIOLET_CYAN -> {
                    it[Keys.BG_THEME] = BackgroundTheme.QUIET_OLIVE_NOIR.name
                    it[Keys.ACCENT_SWATCH] = AccentSwatch.OBSIDIAN_OLIVE_STONE.name
                }
                CinemaThemePreset.CRIMSON_AMBER -> {
                    it[Keys.BG_THEME] = BackgroundTheme.OBSIDIAN.name
                    it[Keys.ACCENT_SWATCH] = AccentSwatch.NOIR_CRIMSON_GOLD.name
                }
                CinemaThemePreset.EMERALD_SKY -> {
                    it[Keys.BG_THEME] = BackgroundTheme.DEEP_EMERALD.name
                    it[Keys.ACCENT_SWATCH] = AccentSwatch.MINT.name
                }
                CinemaThemePreset.AMBER_VIOLET -> {
                    it[Keys.BG_THEME] = BackgroundTheme.CHARCOAL.name
                    it[Keys.ACCENT_SWATCH] = AccentSwatch.CHAMPAGNE.name
                }
            }
        }
    }
    suspend fun setAccessibility(enabled: Boolean) { context.cinarDataStore.edit { it[Keys.ACCESSIBILITY] = enabled } }
    suspend fun setReducedMotion(enabled: Boolean) { context.cinarDataStore.edit { it[Keys.REDUCED_MOTION] = enabled } }
    suspend fun setWatchGoal(goal: Int) { context.cinarDataStore.edit { it[Keys.WATCH_GOAL] = goal.coerceIn(1, 200) } }
    suspend fun setProfileName(name: String) { context.cinarDataStore.edit { it[Keys.PROFILE_NAME] = name.take(40) } }
    suspend fun setActiveProfileId(id: String) { context.cinarDataStore.edit { it[Keys.ACTIVE_PROFILE_ID] = id } }
    suspend fun setSpotlightCompleted(completed: Boolean) { context.cinarDataStore.edit { it[Keys.SPOTLIGHT_COMPLETED] = completed } }
    suspend fun completeOnboarding(
        genres: List<String>,
        isArabic: Boolean,
        goal: Int,
        spotlightCompleted: Boolean = false
    ) {
        context.cinarDataStore.edit {
            it[Keys.ONBOARDING_COMPLETED] = true
            it[Keys.SPOTLIGHT_COMPLETED] = spotlightCompleted
            it[Keys.FAVORITE_GENRES] = genres.joinToString(",")
            it[Keys.IS_ARABIC] = isArabic
            it[Keys.WATCH_GOAL] = goal.coerceIn(1, 200)
        }
    }

    suspend fun completeOnboardingWithProfile(
        profileId: String,
        displayName: String,
        genres: List<String>,
        isArabic: Boolean,
        goal: Int,
        spotlightCompleted: Boolean = false
    ) {
        context.cinarDataStore.edit {
            it[Keys.ACTIVE_PROFILE_ID] = profileId
            it[Keys.PROFILE_NAME] = displayName.take(40)
            it[Keys.ONBOARDING_COMPLETED] = true
            it[Keys.SPOTLIGHT_COMPLETED] = spotlightCompleted
            it[Keys.FAVORITE_GENRES] = genres.joinToString(",")
            it[Keys.IS_ARABIC] = isArabic
            it[Keys.WATCH_GOAL] = goal.coerceIn(1, 200)
        }
    }
    suspend fun setHomeOrder(order: List<String>) { context.cinarDataStore.edit { it[Keys.HOME_ORDER] = order.joinToString(",") } }

    suspend fun updateDisplaySettings(block: (DisplaySettings) -> DisplaySettings) {
        context.cinarDataStore.edit { prefs ->
            val current = DisplaySettings(
                backgroundTheme = if (prefs[Keys.THEME_MIGRATION_V3] == true) {
                    BackgroundTheme.entries.firstOrNull { it.name == prefs[Keys.BG_THEME] } ?: BackgroundTheme.QUIET_OLIVE_NOIR
                } else {
                    BackgroundTheme.QUIET_OLIVE_NOIR
                },
                accentSwatch = if (prefs[Keys.THEME_MIGRATION_V3] == true) {
                    AccentSwatch.entries.firstOrNull { it.name == prefs[Keys.ACCENT_SWATCH] } ?: AccentSwatch.OBSIDIAN_OLIVE_STONE
                } else {
                    AccentSwatch.OBSIDIAN_OLIVE_STONE
                },
                fontChoice = if (prefs[Keys.FONT_MIGRATION_V4] == true) {
                    ArabicFontChoice.entries.firstOrNull { it.name == prefs[Keys.FONT_CHOICE] } ?: ArabicFontChoice.EDITORIAL_PLAYFAIR
                } else {
                    ArabicFontChoice.EDITORIAL_PLAYFAIR
                },
                customFontPath = prefs[Keys.CUSTOM_FONT_PATH],
                fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
                fontWeightBias = prefs[Keys.FONT_WEIGHT_BIAS] ?: 0,
                showTitleLogo = prefs[Keys.SHOW_TITLE_LOGO] ?: true,
                hideSynopsisSpoiler = prefs[Keys.HIDE_SYNOPSIS_SPOILER] ?: false,
                heroAutoRotateSeconds = prefs[Keys.HERO_ROTATE_SEC] ?: 7,
                effectsLevel = prefs[Keys.EFFECTS_LEVEL] ?: "high",
                openingAnimationEnabled = prefs[Keys.OPENING_ANIM] ?: true,
                emojiIconGlowEnabled = prefs[Keys.EMOJI_ICON_GLOW] ?: true,
                regionCode = prefs[Keys.REGION_CODE] ?: "SA",
                customTmdbKey = prefs[Keys.CUSTOM_TMDB_KEY].orEmpty()
            )
            val next = block(current)
            prefs[Keys.BG_THEME] = next.backgroundTheme.name
            prefs[Keys.ACCENT_SWATCH] = next.accentSwatch.name
            prefs[Keys.FONT_CHOICE] = next.fontChoice.name
            prefs[Keys.FONT_MIGRATION_V2] = true
            prefs[Keys.FONT_MIGRATION_V3] = true
            prefs[Keys.FONT_MIGRATION_V4] = true
            prefs[Keys.THEME_MIGRATION_V3] = true
            if (next.customFontPath != null) prefs[Keys.CUSTOM_FONT_PATH] = next.customFontPath else prefs.remove(Keys.CUSTOM_FONT_PATH)
            prefs[Keys.FONT_SCALE] = next.fontScale.coerceIn(0.85f, 1.25f)
            prefs[Keys.FONT_WEIGHT_BIAS] = next.fontWeightBias.coerceIn(0, 2)
            prefs[Keys.SHOW_TITLE_LOGO] = next.showTitleLogo
            prefs[Keys.HIDE_SYNOPSIS_SPOILER] = next.hideSynopsisSpoiler
            prefs[Keys.HERO_ROTATE_SEC] = next.heroAutoRotateSeconds.coerceIn(3, 20)
            prefs[Keys.EFFECTS_LEVEL] = next.effectsLevel
            prefs[Keys.OPENING_ANIM] = next.openingAnimationEnabled
            prefs[Keys.EMOJI_ICON_GLOW] = next.emojiIconGlowEnabled
            prefs[Keys.REGION_CODE] = next.regionCode
            prefs[Keys.CUSTOM_TMDB_KEY] = next.customTmdbKey.trim()
        }
    }

    suspend fun updatePosterSettings(block: (PosterStyleSettings) -> PosterStyleSettings) {
        context.cinarDataStore.edit { prefs ->
            val current = PosterStyleSettings(
                frameStyle = PosterFrameStyle.entries.firstOrNull { it.name == prefs[Keys.POSTER_FRAME] } ?: PosterFrameStyle.GLASS,
                sizePreset = PosterSizePreset.entries.firstOrNull { it.name == prefs[Keys.POSTER_SIZE] } ?: PosterSizePreset.MEDIUM,
                cornerRadiusDp = prefs[Keys.POSTER_RADIUS] ?: 20f,
                spacingDp = prefs[Keys.POSTER_SPACING] ?: 12f,
                landscapeMode = prefs[Keys.POSTER_LANDSCAPE] ?: false,
                showTitleUnderPoster = prefs[Keys.POSTER_SHOW_TITLE] ?: true,
                preferArabicPosters = prefs[Keys.POSTER_ARABIC] ?: true,
                showRatingsOnPoster = prefs[Keys.POSTER_SHOW_RATINGS] ?: true,
                showMultiRatings = prefs[Keys.POSTER_MULTI_RATINGS] ?: true,
                dynamicBackdropTint = prefs[Keys.POSTER_DYNAMIC_TINT] ?: true,
                ratingPlacement = prefs[Keys.POSTER_RATING_PLACEMENT] ?: "bottom",
                showImdbRating = prefs[Keys.POSTER_R_IMDB] ?: true,
                showLetterboxdRating = prefs[Keys.POSTER_R_LB] ?: true,
                showRtCriticsRating = prefs[Keys.POSTER_R_RT_CRITICS] ?: true,
                showRtAudienceRating = prefs[Keys.POSTER_R_RT_AUD] ?: false,
                showMetacriticRating = prefs[Keys.POSTER_R_MC] ?: true,
                showTraktRating = prefs[Keys.POSTER_R_TRAKT] ?: false,
                showTmdbRating = prefs[Keys.POSTER_R_TMDB] ?: true,
                showMalRating = prefs[Keys.POSTER_R_MAL] ?: true
            )
            val next = block(current)
            prefs[Keys.POSTER_FRAME] = next.frameStyle.name
            prefs[Keys.POSTER_SIZE] = next.sizePreset.name
            prefs[Keys.POSTER_RADIUS] = next.cornerRadiusDp.coerceIn(4f, 30f)
            prefs[Keys.POSTER_SPACING] = next.spacingDp.coerceIn(4f, 24f)
            prefs[Keys.POSTER_LANDSCAPE] = next.landscapeMode
            prefs[Keys.POSTER_SHOW_TITLE] = next.showTitleUnderPoster
            prefs[Keys.POSTER_ARABIC] = next.preferArabicPosters
            prefs[Keys.POSTER_SHOW_RATINGS] = next.showRatingsOnPoster
            prefs[Keys.POSTER_MULTI_RATINGS] = next.showMultiRatings
            prefs[Keys.POSTER_DYNAMIC_TINT] = next.dynamicBackdropTint
            prefs[Keys.POSTER_RATING_PLACEMENT] = next.ratingPlacement
            prefs[Keys.POSTER_R_IMDB] = next.showImdbRating
            prefs[Keys.POSTER_R_LB] = next.showLetterboxdRating
            prefs[Keys.POSTER_R_RT_CRITICS] = next.showRtCriticsRating
            prefs[Keys.POSTER_R_RT_AUD] = next.showRtAudienceRating
            prefs[Keys.POSTER_R_MC] = next.showMetacriticRating
            prefs[Keys.POSTER_R_TRAKT] = next.showTraktRating
            prefs[Keys.POSTER_R_TMDB] = next.showTmdbRating
            prefs[Keys.POSTER_R_MAL] = next.showMalRating
        }
    }

    suspend fun updatePlayerSettings(block: (PlayerSettings) -> PlayerSettings) {
        context.cinarDataStore.edit { prefs ->
            val current = PlayerSettings(
                defaultQuality = prefs[Keys.DEFAULT_QUALITY] ?: "Auto",
                autoPlayBestSource = prefs[Keys.AUTO_PLAY_BEST] ?: false,
                autoNextEpisode = prefs[Keys.AUTO_NEXT] ?: true,
                autoSourceSwitch = prefs[Keys.AUTO_SOURCE] ?: true,
                ambientGlow = prefs[Keys.AMBIENT_GLOW] ?: true,
                audioBoostEnabled = prefs[Keys.AUDIO_BOOST] ?: false,
                dialogueModeEnabled = prefs[Keys.DIALOGUE_MODE] ?: false,
                audioDelayMs = prefs[Keys.AUDIO_DELAY_MS] ?: 0L,
                defaultSpeed = prefs[Keys.DEFAULT_SPEED] ?: 1.0f,
                dataSaver = prefs[Keys.DATA_SAVER] ?: false,
                lowNetworkMode = prefs[Keys.LOW_NETWORK] ?: false,
                smartIntroSkip = prefs[Keys.SMART_INTRO] ?: true,
                skipOutroEnabled = prefs[Keys.SKIP_OUTRO] ?: false,
                contentAdvisoryWarnings = prefs[Keys.CONTENT_ADVISORY] ?: true,
                resumeLastPositionAndSource = prefs[Keys.RESUME_LAST] ?: true,
                showTorrentSources = prefs[Keys.SHOW_TORRENT] ?: true,
                seekStepSeconds = prefs[Keys.SEEK_STEP_SEC] ?: 10,
                externalPlayer = ExternalPlayerChoice.entries.firstOrNull { it.name == prefs[Keys.EXTERNAL_PLAYER] } ?: ExternalPlayerChoice.BUILTIN,
                profileAnimeSpeed = prefs[Keys.ANIME_SPEED] ?: 1.1f,
                audioPreset = com.example.core.CinarAudioPreset.entries.firstOrNull { it.name == prefs[Keys.AUDIO_PRESET] }
                    ?: com.example.core.CinarAudioPreset.STANDARD,
                eqBandsCsv = prefs[Keys.EQ_BANDS_CSV] ?: "0.0,0.0,0.0,0.0,0.0",
                p2pPermanentConsent = prefs[Keys.P2P_PERMANENT_CONSENT] ?: false,
                hdrCinemaMode = prefs[Keys.HDR_CINEMA_MODE] ?: false,
                cinemaAudioMode = prefs[Keys.CINEMA_AUDIO_MODE] ?: false
            )
            val next = block(current)
            prefs[Keys.DEFAULT_QUALITY] = next.defaultQuality
            prefs[Keys.AUTO_PLAY_BEST] = next.autoPlayBestSource
            prefs[Keys.AUTO_NEXT] = next.autoNextEpisode
            prefs[Keys.AUTO_SOURCE] = next.autoSourceSwitch
            prefs[Keys.AMBIENT_GLOW] = next.ambientGlow
            prefs[Keys.AUDIO_BOOST] = next.audioBoostEnabled
            prefs[Keys.DIALOGUE_MODE] = next.dialogueModeEnabled
            prefs[Keys.AUDIO_DELAY_MS] = next.audioDelayMs
            prefs[Keys.DEFAULT_SPEED] = next.defaultSpeed
            prefs[Keys.DATA_SAVER] = next.dataSaver
            prefs[Keys.LOW_NETWORK] = next.lowNetworkMode
            prefs[Keys.SMART_INTRO] = next.smartIntroSkip
            prefs[Keys.SKIP_OUTRO] = next.skipOutroEnabled
            prefs[Keys.CONTENT_ADVISORY] = next.contentAdvisoryWarnings
            prefs[Keys.RESUME_LAST] = next.resumeLastPositionAndSource
            prefs[Keys.SHOW_TORRENT] = next.showTorrentSources
            prefs[Keys.SEEK_STEP_SEC] = next.seekStepSeconds.coerceIn(5, 60)
            prefs[Keys.EXTERNAL_PLAYER] = next.externalPlayer.name
            prefs[Keys.ANIME_SPEED] = next.profileAnimeSpeed
            prefs[Keys.AUDIO_PRESET] = next.audioPreset.name
            prefs[Keys.EQ_BANDS_CSV] = next.eqBandsCsv
            prefs[Keys.P2P_PERMANENT_CONSENT] = next.p2pPermanentConsent
            prefs[Keys.HDR_CINEMA_MODE] = next.hdrCinemaMode
            prefs[Keys.CINEMA_AUDIO_MODE] = next.cinemaAudioMode
        }
    }

    suspend fun updateSubtitleSettings(block: (SubtitleStyleSettings) -> SubtitleStyleSettings) {
        context.cinarDataStore.edit { prefs ->
            val current = SubtitleStyleSettings(
                fontSizeSp = prefs[Keys.SUB_FONT_SP] ?: 18f,
                textColorHex = prefs[Keys.SUB_COLOR] ?: 0xFFFFFFFF,
                backgroundColorAlpha = prefs[Keys.SUB_BG_ALPHA] ?: 0.62f,
                bottomMarginDp = prefs[Keys.SUB_MARGIN] ?: 44f,
                offsetMs = prefs[Keys.SUB_OFFSET_MS] ?: 0L,
                dualSubEnabled = prefs[Keys.SUB_DUAL] ?: false,
                safeAreaEnabled = prefs[Keys.SUB_SAFE_AREA] ?: true,
                fontPreset = prefs[Keys.SUB_FONT_PRESET] ?: "Cairo",
                autoMatchEnabled = prefs[Keys.SUB_AUTO_MATCH] ?: true,
                autoEnableSubtitles = prefs[Keys.SUB_AUTO_ENABLE] ?: true,
                preferredLanguage = prefs[Keys.SUB_PREF_LANG] ?: "ar",
                arabicVariant = prefs[Keys.SUB_AR_VARIANT] ?: "fusha",
                fallbackLanguage = prefs[Keys.SUB_FALLBACK_LANG] ?: "en",
                audioLanguage = prefs[Keys.SUB_AUDIO_LANG] ?: "original",
                secondaryAddonSubsEnabled = prefs[Keys.SUB_SECONDARY_ADDON] ?: true,
                autoSyncEnabled = prefs[Keys.SUB_AUTO_SYNC] ?: true,
                fixArabicPunctuation = prefs[Keys.SUB_FIX_AR_PUNCT] ?: true,
                stripSoundDescriptions = prefs[Keys.SUB_STRIP_SDH] ?: false,
                boldWeight = prefs[Keys.SUB_BOLD] ?: false,
                outlineStrength = prefs[Keys.SUB_OUTLINE] ?: 1.0f,
                lineSpacingMultiplier = prefs[Keys.SUB_LINE_SPACING] ?: 1.25f
            )
            val next = block(current)
            prefs[Keys.SUB_FONT_SP] = next.fontSizeSp.coerceIn(12f, 34f)
            prefs[Keys.SUB_COLOR] = next.textColorHex
            prefs[Keys.SUB_BG_ALPHA] = next.backgroundColorAlpha.coerceIn(0f, 1f)
            prefs[Keys.SUB_MARGIN] = next.bottomMarginDp.coerceIn(16f, 140f)
            prefs[Keys.SUB_OFFSET_MS] = next.offsetMs.coerceIn(-30_000L, 30_000L)
            prefs[Keys.SUB_DUAL] = next.dualSubEnabled
            prefs[Keys.SUB_SAFE_AREA] = next.safeAreaEnabled
            prefs[Keys.SUB_FONT_PRESET] = next.fontPreset
            prefs[Keys.SUB_AUTO_MATCH] = next.autoMatchEnabled
            prefs[Keys.SUB_AUTO_ENABLE] = next.autoEnableSubtitles
            prefs[Keys.SUB_PREF_LANG] = next.preferredLanguage
            prefs[Keys.SUB_AR_VARIANT] = next.arabicVariant
            prefs[Keys.SUB_FALLBACK_LANG] = next.fallbackLanguage
            prefs[Keys.SUB_AUDIO_LANG] = next.audioLanguage
            prefs[Keys.SUB_SECONDARY_ADDON] = next.secondaryAddonSubsEnabled
            prefs[Keys.SUB_AUTO_SYNC] = next.autoSyncEnabled
            prefs[Keys.SUB_FIX_AR_PUNCT] = next.fixArabicPunctuation
            prefs[Keys.SUB_STRIP_SDH] = next.stripSoundDescriptions
            prefs[Keys.SUB_BOLD] = next.boldWeight
            prefs[Keys.SUB_OUTLINE] = next.outlineStrength.coerceIn(0f, 2f)
            prefs[Keys.SUB_LINE_SPACING] = next.lineSpacingMultiplier.coerceIn(1.0f, 2.0f)
        }
    }

    suspend fun updateFeatureFlags(block: (FeatureFlags) -> FeatureFlags) {
        context.cinarDataStore.edit { prefs ->
            val current = FeatureFlags(
                enableAiFeatures = prefs[Keys.FF_AI] ?: true,
                enableAmbientColors = prefs[Keys.FF_AMBIENT] ?: true,
                enableSwipeDiscovery = prefs[Keys.FF_SWIPE] ?: true,
                enableWatchParty = prefs[Keys.FF_WATCH_PARTY] ?: true,
                enableSpoilerFilter = prefs[Keys.FF_SPOILER] ?: true,
                enableQuickPreview = prefs[Keys.FF_QUICK_PREVIEW] ?: true,
                enableLowRamMode = prefs[Keys.FF_LOW_RAM] ?: false,
                enableEpisodeAlerts = prefs[Keys.FF_ALERTS] ?: true,
                enableSoundEffects = prefs[Keys.FF_SFX] ?: false
            )
            val next = block(current)
            prefs[Keys.FF_AI] = next.enableAiFeatures
            prefs[Keys.FF_AMBIENT] = next.enableAmbientColors
            prefs[Keys.FF_SWIPE] = next.enableSwipeDiscovery
            prefs[Keys.FF_WATCH_PARTY] = next.enableWatchParty
            prefs[Keys.FF_SPOILER] = next.enableSpoilerFilter
            prefs[Keys.FF_QUICK_PREVIEW] = next.enableQuickPreview
            prefs[Keys.FF_LOW_RAM] = next.enableLowRamMode
            prefs[Keys.FF_ALERTS] = next.enableEpisodeAlerts
            prefs[Keys.FF_SFX] = next.enableSoundEffects
        }
    }

    suspend fun resetAllPreferences() {
        context.cinarDataStore.edit { it.clear() }
    }

    suspend fun ensureAlexandriaDefaultMigration() {
        ensureQuietLuxuryV3Migration()
    }

    suspend fun ensureQuietLuxuryV3Migration() {
        context.cinarDataStore.edit { prefs ->
            if (prefs[Keys.FONT_MIGRATION_V4] != true) {
                if (prefs[Keys.FONT_CHOICE] == ArabicFontChoice.AMIRI.name ||
                    prefs[Keys.FONT_CHOICE] == ArabicFontChoice.EDITORIAL_PLAYFAIR.name ||
                    prefs[Keys.FONT_CHOICE].isNullOrBlank()
                ) {
                    prefs[Keys.FONT_CHOICE] = ArabicFontChoice.EDITORIAL_PLAYFAIR.name
                }
                prefs[Keys.FONT_MIGRATION_V2] = true
                prefs[Keys.FONT_MIGRATION_V3] = true
                prefs[Keys.FONT_MIGRATION_V4] = true
            }
            if (prefs[Keys.THEME_MIGRATION_V3] != true) {
                prefs[Keys.BG_THEME] = BackgroundTheme.QUIET_OLIVE_NOIR.name
                prefs[Keys.ACCENT_SWATCH] = AccentSwatch.OBSIDIAN_OLIVE_STONE.name
                prefs[Keys.THEME_MIGRATION_V3] = true
            }
        }
    }

    /**
     * Generates a privacy-safe shareable Setup Code containing ONLY visual, poster,
     * subtitle style, and Home layout preferences — strictly EXCLUDING private addons or API keys.
     */
    fun exportSetupCode(s: CinarAppSettings): String {
        val json = JSONObject().apply {
            put("v", 2)
            put("bg", s.displaySettings.backgroundTheme.name)
            put("ac", s.displaySettings.accentSwatch.name)
            put("fn", s.displaySettings.fontChoice.name)
            put("sp", s.displaySettings.hideSynopsisSpoiler)
            put("lg", s.displaySettings.showTitleLogo)
            put("pf", s.posterSettings.frameStyle.name)
            put("ps", s.posterSettings.sizePreset.name)
            put("pr", s.posterSettings.cornerRadiusDp.toDouble())
            put("pt", s.posterSettings.showTitleUnderPoster)
            put("pl", s.posterSettings.landscapeMode)
            put("pm", s.posterSettings.showMultiRatings)
            put("sf", s.subtitleSettings.fontSizeSp.toDouble())
            put("sc", s.subtitleSettings.textColorHex)
            put("sb", s.subtitleSettings.backgroundColorAlpha.toDouble())
            put("sa", s.subtitleSettings.fixArabicPunctuation)
            put("ho", JSONArray(s.homeSectionOrder))
        }
        val encoded = Base64.encodeToString(json.toString().toByteArray(Charsets.UTF_8), Base64.NO_WRAP or Base64.URL_SAFE)
        return "CINAR-$encoded"
    }

    suspend fun importSetupCode(codeInput: String): Result<Unit> = runCatching {
        val clean = codeInput.trim().removePrefix("CINAR-").trim()
        require(clean.isNotBlank()) { "رمز الإعداد فارغ" }
        val decoded = String(Base64.decode(clean, Base64.URL_SAFE or Base64.NO_WRAP), Charsets.UTF_8)
        val json = JSONObject(decoded)
        updateDisplaySettings { cur ->
            cur.copy(
                backgroundTheme = BackgroundTheme.entries.firstOrNull { it.name == json.optString("bg") } ?: cur.backgroundTheme,
                accentSwatch = AccentSwatch.entries.firstOrNull { it.name == json.optString("ac") } ?: cur.accentSwatch,
                fontChoice = ArabicFontChoice.entries.firstOrNull { it.name == json.optString("fn") } ?: cur.fontChoice,
                hideSynopsisSpoiler = json.optBoolean("sp", cur.hideSynopsisSpoiler),
                showTitleLogo = json.optBoolean("lg", cur.showTitleLogo)
            )
        }
        updatePosterSettings { cur ->
            cur.copy(
                frameStyle = PosterFrameStyle.entries.firstOrNull { it.name == json.optString("pf") } ?: cur.frameStyle,
                sizePreset = PosterSizePreset.entries.firstOrNull { it.name == json.optString("ps") } ?: cur.sizePreset,
                cornerRadiusDp = json.optDouble("pr", cur.cornerRadiusDp.toDouble()).toFloat(),
                showTitleUnderPoster = json.optBoolean("pt", cur.showTitleUnderPoster),
                landscapeMode = json.optBoolean("pl", cur.landscapeMode),
                showMultiRatings = json.optBoolean("pm", cur.showMultiRatings)
            )
        }
        updateSubtitleSettings { cur ->
            cur.copy(
                fontSizeSp = json.optDouble("sf", cur.fontSizeSp.toDouble()).toFloat(),
                textColorHex = json.optLong("sc", cur.textColorHex),
                backgroundColorAlpha = json.optDouble("sb", cur.backgroundColorAlpha.toDouble()).toFloat(),
                fixArabicPunctuation = json.optBoolean("sa", cur.fixArabicPunctuation)
            )
        }
        json.optJSONArray("ho")?.let { arr ->
            val order = (0 until arr.length()).map { arr.optString(it) }.filter { it.isNotBlank() }
            if (order.isNotEmpty()) setHomeOrder(order)
        }
    }
}
