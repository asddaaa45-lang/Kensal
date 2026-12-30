package com.example.core

import androidx.annotation.DrawableRes

enum class MediaType(val labelAr: String, val labelEn: String) {
    MOVIE("فيلم", "Movie"),
    SERIES("مسلسل", "Series"),
    ANIME("أنمي", "Anime"),
    DOCUMENTARY("وثائقي", "Documentary"),
    CARTOON("كرتون", "Cartoon");

    fun label(isArabic: Boolean): String = if (isArabic) labelAr else labelEn
}

enum class LibraryStatus(val labelAr: String, val labelEn: String) {
    WATCHLIST("قائمتي", "Watchlist"),
    FAVORITE("المفضلة", "Favorites"),
    WATCHED("شاهدته", "Watched"),
    WANT_TO_WATCH("أريد مشاهدته", "Plan to Watch"),
    REWATCH("إعادة مشاهدة", "Rewatch");

    fun label(isArabic: Boolean): String = if (isArabic) labelAr else labelEn
}

enum class CinemaThemePreset(val labelAr: String, val labelEn: String) {
    VIOLET_CYAN("أحادي ملكي (أبيض وأسود)", "Monochrome Noir"),
    CRIMSON_AMBER("قرمزي متوهج", "Crimson Glow"),
    EMERALD_SKY("زمردي داكن", "Velvet Emerald"),
    AMBER_VIOLET("أوبسيديان ذهبي", "Obsidian Gold")
}

enum class BackgroundTheme(val labelAr: String, val labelEn: String, val bgHex: Long, val surfaceHex: Long, val cardHex: Long) {
    MONOCHROME_NOIR("أسود وأبيض نقي", "Monochrome Noir", 0xFF000000, 0xFF0A0A0D, 0xFF141418),
    OBSIDIAN("أوبسيديان مخملي ملكي", "Royal Velvet Obsidian", 0xFF0A0610, 0xFF140D1E, 0xFF1F142D),
    CHARCOAL("كهرمان ليلي دافئ", "Smoked Nocturne", 0xFF0E0B14, 0xFF181322, 0xFF251D33),
    MIDNIGHT_NAVY("ياقوت ليلي ملكي", "Midnight Sapphire", 0xFF070B1E, 0xFF0F1736, 0xFF182552),
    ROYAL_WINE("عنّابي إمبراطوري", "Imperial Burgundy", 0xFF14050C, 0xFF240915, 0xFF340E21),
    DEEP_EMERALD("زمرد ملكي", "Velvet Emerald", 0xFF05130E, 0xFF0A221A, 0xFF123428)
}

enum class AccentSwatch(val labelAr: String, val labelEn: String, val primaryHex: Long, val secondaryHex: Long) {
    NOIR_CRIMSON_GOLD("أبيض وأسود (إضاءة قرمزية وذهبية)", "Noir Crimson & Gold", 0xFFFFFFFF, 0xFFFFD426),
    ROYAL_GOLD("ذهب ملكي وياقوت", "Royal Gold & Ruby", 0xFFF2C94C, 0xFFD91C47),
    CRIMSON("قرمزي وذهب إمبراطوري", "Imperial Crimson", 0xFFE4234E, 0xFFF5CF6B),
    CHAMPAGNE("شامبين وروز غولد", "Champagne Silk", 0xFFF7E4AC, 0xFFD86C8C),
    ICE_BLUE("ياقوت أزرق وذهب", "Royal Sapphire", 0xFF5A92FF, 0xFFF2C94C),
    AMETHYST("جمشت ملكي وذهب", "Imperial Amethyst", 0xFFAA68F5, 0xFFF2C94C),
    MINT("زمرد ملكي وذهب", "Velvet Emerald", 0xFF24C993, 0xFFF2C94C),
    TUNGSTEN("برونز عتيق وعنّابي", "Antique Bronze", 0xFFE89843, 0xFFB8183D),
    MONOCHROME("لؤلؤ عاجي وذهب", "Ivory Pearl", 0xFFF5EDE4, 0xFFF2C94C)
}

enum class PosterFrameStyle(val labelAr: String, val labelEn: String) {
    CLEAN("صافي", "Clean"),
    GLASS("إطار زجاجي", "Glass Frame"),
    MOVIE_BOX("غلاف سينمائي", "Cinema Box"),
    POLAROID("مطبوع كلاسيك", "Polaroid")
}

enum class PosterSizePreset(val labelAr: String, val labelEn: String, val widthDp: Int) {
    SMALL("صغير", "Small", 118),
    MEDIUM("متوسط", "Medium", 142),
    LARGE("كبير", "Large", 166)
}

enum class ArabicFontChoice(val labelAr: String, val labelEn: String, val sampleAr: String) {
    CAIRO("كايرو", "Cairo", "سينما تلمس الروح"),
    TAJAWAL("تجوال", "Tajawal", "ليلة فيلم لا تُنسى"),
    IBM_PLEX("آي بي إم بلكس", "IBM Plex Arabic", "وضوح وهندسة أنيقة"),
    ALMARAI("المراعي", "Almarai", "قراءة مريحة وسلسة"),
    AMIRI("أميري كلاسيكي", "Amiri", "فخامة الحرف العربي"),
    CUSTOM("خط مخصص", "Custom Font", "ملف الخط من جهازك")
}

enum class ExternalPlayerChoice(val labelAr: String, val labelEn: String, val packageName: String?) {
    BUILTIN("مشغل سينار المدمج", "CINAR Player", null),
    VLC("VLC", "VLC", "org.videolan.vlc"),
    JUST_PLAYER("Just Player", "Just Player", "com.brouken.player"),
    MX_PLAYER("MX Player", "MX Player", "com.mxtech.videoplayer.ad"),
    CHOOSER("اسألني كل مرة", "Ask every time", null)
}

enum class MoodPreset(val id: String, val labelAr: String, val labelEn: String, val promptHint: String) {
    MYSTERY("mystery", "يلعب بعقلك", "Mind-Bending", "atmospheric mystery, suspense, unexpected plot twists"),
    CALM("calm", "هادي آخر الليل", "Late Night Calm", "serene, reflective, comforting, emotional"),
    TENSE("tense", "يشدّ أعصابك", "Edge of Seat", "high-tension thriller, adrenaline, gripping pacing"),
    EPIC("epic", "يودّيك بعيد", "Epic Worlds", "grand worldbuilding, sci-fi adventure, wonder"),
    NOSTALGIC("nostalgic", "يضحّكك ويريّحك", "Warm & Witty", "warm comedy, nostalgia, feel-good classic"),
    DARK("dark", "ظلام ونوار", "Dark Noir", "neo-noir, moral ambiguity, moody cinematography")
}

enum class SubtitleFormat { SRT, VTT, ASS, SSA }

data class MediaItem(
    val id: String,
    val title: String,
    val originalTitle: String = title,
    val synopsis: String = "",
    val type: MediaType = MediaType.SERIES,
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    @DrawableRes val localBackdropRes: Int? = null,
    val rating: Double = 0.0,
    val year: Int = 2024,
    val runtimeMinutes: Int = 45,
    val seasonsCount: Int = 1,
    val ageRating: String = "PG-13",
    val genres: List<String> = emptyList(),
    val country: String = "International",
    val language: String = "en",
    val cast: List<String> = emptyList(),
    val director: String = "",
    val writer: String = "",
    val trailerUrl: String? = null,
    val imdbId: String? = null,
    val tmdbId: Int? = null,
    val malId: Int? = null,
    val tvMazeId: Int? = null,
    val status: String = "Released",
    val nextEpisodeDate: String? = null,
    val atmosphereTag: String = "Cinematic",
    val endingStyle: String = "Thought-provoking",
    val pacing: String = "Balanced",
    val matchPercent: Int = 0,
    val matchReason: String = "",
    val isPlayableBuiltIn: Boolean = false,
    val directSources: List<StreamSource> = emptyList(),
    val chapters: List<SceneChapter> = emptyList(),
    val soundtrackNote: String = ""
) {
    val decadeLabel: String get() = "${(year / 10) * 10}s"
}

data class PersonCredit(
    val id: Int,
    val name: String,
    val roleLabel: String,
    val profileUrl: String?,
    val knownFor: String = ""
)

data class StudioTile(
    val id: String,
    val name: String,
    val tmdbNetworkId: Int? = null,
    val accentHex: Long,
    val taglineAr: String,
    val taglineEn: String
)

data class Episode(
    val id: String,
    val mediaId: String,
    val season: Int,
    val number: Int,
    val title: String,
    val summary: String = "",
    val durationMinutes: Int = 42,
    val airDate: String? = null,
    val thumbnailUrl: String? = null,
    val rating: Double = 0.0,
    val isFiller: Boolean = false,
    val storyArc: String = ""
)

data class SceneChapter(
    val title: String,
    val timestampMs: Long
)

data class StreamSource(
    val id: String,
    val name: String,
    val addonName: String,
    val url: String,
    val quality: String = "1080p",
    val format: String = "HLS",
    val language: String = "en",
    val stabilityScore: Int = 95,
    val latencyMs: Int = 120,
    val isDirect: Boolean = true,
    val notes: String = "",
    val isTorrent: Boolean = false,
    val infoHash: String? = null,
    val fileIdx: Int? = null,
    val externalUrl: String? = null,
    val ytId: String? = null,
    val bingeGroup: String? = null,
    val filename: String? = null,
    val proxyHeaders: Map<String, String> = emptyMap(),
    val isDebridCached: Boolean = false
)

data class AddonCatalogDescriptor(
    val addonId: String,
    val addonName: String,
    val manifestUrl: String,
    val type: String,
    val id: String,
    val name: String
)

data class SubtitleCue(
    val index: Int,
    val startMs: Long,
    val endMs: Long,
    val text: String
)

data class SubtitleTrack(
    val id: String,
    val label: String,
    val language: String,
    val format: SubtitleFormat,
    val cues: List<SubtitleCue>,
    val sourceUrl: String? = null,
    val fingerprint: String = "",
    val qualityScore: Int = 90,
    val encodingFixed: Boolean = false
)

data class SubtitleStyleSettings(
    val fontSizeSp: Float = 18f,
    val textColorHex: Long = 0xFFFFFFFF,
    val backgroundColorAlpha: Float = 0.62f,
    val bottomMarginDp: Float = 44f,
    val offsetMs: Long = 0L,
    val dualSubEnabled: Boolean = false,
    val safeAreaEnabled: Boolean = true,
    val fontPreset: String = "Cairo",
    val autoMatchEnabled: Boolean = true,
    val autoEnableSubtitles: Boolean = true,
    val preferredLanguage: String = "ar",
    val arabicVariant: String = "fusha",
    val fallbackLanguage: String = "en",
    val audioLanguage: String = "original",
    val secondaryAddonSubsEnabled: Boolean = true,
    val autoSyncEnabled: Boolean = true,
    val fixArabicPunctuation: Boolean = true,
    val stripSoundDescriptions: Boolean = false,
    val boldWeight: Boolean = false,
    val outlineStrength: Float = 1.0f,
    val lineSpacingMultiplier: Float = 1.25f
)

data class PlayerSettings(
    val defaultQuality: String = "Auto",
    val autoPlayBestSource: Boolean = false,
    val autoNextEpisode: Boolean = true,
    val autoSourceSwitch: Boolean = true,
    val ambientGlow: Boolean = true,
    val cinemaModeDefault: Boolean = false,
    val audioBoostEnabled: Boolean = false,
    val dialogueModeEnabled: Boolean = false,
    val audioDelayMs: Long = 0L,
    val defaultSpeed: Float = 1.0f,
    val dataSaver: Boolean = false,
    val lowNetworkMode: Boolean = false,
    val smartIntroSkip: Boolean = true,
    val skipOutroEnabled: Boolean = false,
    val contentAdvisoryWarnings: Boolean = true,
    val resumeLastPositionAndSource: Boolean = true,
    val showTorrentSources: Boolean = true,
    val seekStepSeconds: Int = 10,
    val externalPlayer: ExternalPlayerChoice = ExternalPlayerChoice.BUILTIN,
    val profileMoviesSpeed: Float = 1.0f,
    val profileSeriesSpeed: Float = 1.0f,
    val profileAnimeSpeed: Float = 1.1f
)

data class PosterStyleSettings(
    val frameStyle: PosterFrameStyle = PosterFrameStyle.GLASS,
    val sizePreset: PosterSizePreset = PosterSizePreset.MEDIUM,
    val cornerRadiusDp: Float = 20f,
    val spacingDp: Float = 12f,
    val landscapeMode: Boolean = false,
    val showTitleUnderPoster: Boolean = true,
    val preferArabicPosters: Boolean = true,
    val showRatingsOnPoster: Boolean = true,
    val showMultiRatings: Boolean = true,
    val dynamicBackdropTint: Boolean = true
)

data class DisplaySettings(
    val backgroundTheme: BackgroundTheme = BackgroundTheme.MONOCHROME_NOIR,
    val accentSwatch: AccentSwatch = AccentSwatch.NOIR_CRIMSON_GOLD,
    val fontChoice: ArabicFontChoice = ArabicFontChoice.CAIRO,
    val customFontPath: String? = null,
    val showTitleLogo: Boolean = true,
    val hideSynopsisSpoiler: Boolean = false,
    val heroAutoRotateSeconds: Int = 7,
    val effectsLevel: String = "high",
    val openingAnimationEnabled: Boolean = true,
    val emojiIconGlowEnabled: Boolean = true,
    val regionCode: String = "SA",
    val customTmdbKey: String = ""
)

enum class RealAvatarCategory(val labelAr: String, val labelEn: String, val emoji: String) {
    ALL("الكل", "All", "✨"),
    ACTOR("ممثلين", "Actors", "🎬"),
    ANIME("أنمي", "Anime", "⚡"),
    GAME("ألعاب", "Games", "🎮")
}

data class RealAvatarOption(
    val id: String,
    val name: String,
    val category: RealAvatarCategory,
    val imageUrl: String,
    val subtitle: String = ""
)

data class FeatureFlags(
    val enableAiFeatures: Boolean = true,
    val enableAmbientColors: Boolean = true,
    val enableSwipeDiscovery: Boolean = true,
    val enableWatchParty: Boolean = true,
    val enableSpoilerFilter: Boolean = true,
    val enableQuickPreview: Boolean = true,
    val enableMiniPlayer: Boolean = false,
    val enableSoundEffects: Boolean = false,
    val enableLowRamMode: Boolean = false,
    val enableEpisodeAlerts: Boolean = true
)

data class CinarCollection(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val accentHex: Long,
    val items: List<MediaItem>
)

data class CalendarItem(
    val id: String,
    val mediaId: String,
    val title: String,
    val episodeLabel: String,
    val airDate: String,
    val airTime: String,
    val mediaType: MediaType,
    val posterUrl: String?
)

data class AddonInspectionResult(
    val url: String,
    val id: String,
    val name: String,
    val version: String,
    val description: String,
    val types: List<String>,
    val resources: List<String>,
    val securityScore: Int,
    val securityWarnings: List<String>,
    val latencyMs: Int,
    val developerNote: String,
    val logoUrl: String? = null,
    val backgroundUrl: String? = null,
    val idPrefixes: List<String> = emptyList(),
    val catalogsCount: Int = 0,
    val catalogsJson: String = "[]"
)

sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String, val suggestion: String = "") : UiState<Nothing>
}
