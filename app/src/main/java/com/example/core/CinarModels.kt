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
    VIOLET_CYAN("أوبسيديان وزيتي باهت (الفاخر)", "Obsidian Olive"),
    CRIMSON_AMBER("رمادي دافئ وحجر", "Warm Stone"),
    EMERALD_SKY("طحلبي ليلي هادئ", "Deep Moss"),
    AMBER_VIOLET("فحم وإسبريسو", "Smoked Espresso")
}

enum class BackgroundTheme(val labelAr: String, val labelEn: String, val bgHex: Long, val surfaceHex: Long, val cardHex: Long) {
    OLED_TRUE_BLACK("أوليد أسود نقي (توفير البطارية)", "True OLED Black", 0xFF000000, 0xFF060606, 0xFF0C0C0C),
    QUIET_OLIVE_NOIR("أوبسيديان أسود مطفي وزيتي", "Matte Obsidian Olive", 0xFF050605, 0xFF0B0D0B, 0xFF121412),
    MONOCHROME_NOIR("أوبسيديان أسود مطفي نقي", "Pure Matte Obsidian", 0xFF040404, 0xFF0A0A0A, 0xFF111211),
    OBSIDIAN("أوبسيديان حجري مطفي", "Stone Matte Obsidian", 0xFF060706, 0xFF0D0E0D, 0xFF151714),
    CHARCOAL("إسبريسو مطفي", "Matte Espresso", 0xFF090807, 0xFF12100E, 0xFF1A1714),
    MIDNIGHT_NAVY("أردوازي ليلي مطفي", "Matte Night Slate", 0xFF06080A, 0xFF0D1014, 0xFF14181E),
    ROYAL_WINE("برغندي داكن مطفي", "Matte Smoked Umber", 0xFF0A0707, 0xFF140D0D, 0xFF1D1414),
    DEEP_EMERALD("طحلبي داكن مطفي", "Matte Forest Moss", 0xFF050906, 0xFF0B120D, 0xFF121B14)
}

enum class AccentSwatch(val labelAr: String, val labelEn: String, val primaryHex: Long, val secondaryHex: Long) {
    OBSIDIAN_OLIVE_STONE("عاجي وزيتي مخملي", "Ivory & Velvet Olive", 0xFFECEAE3, 0xFF6F7E62),
    NOIR_CRIMSON_GOLD("حجر دافئ ورمادي", "Warm Stone & Slate", 0xFFECEAE3, 0xFF9E9A8F),
    ROYAL_GOLD("شامبين باهت وزيتي", "Muted Sand & Olive", 0xFFDCD8CE, 0xFF6F7E62),
    CRIMSON("عنبر مدخّن وحجر", "Smoked Umber & Stone", 0xFFCFCAC0, 0xFF6E4E4E),
    CHAMPAGNE("كتان دافئ وباهت", "Warm Linen", 0xFFE2DDD3, 0xFF8C8A82),
    ICE_BLUE("أردوازي ضبابي", "Fog Slate", 0xFFD3D8DC, 0xFF5B6670),
    AMETHYST("رمادي خزامي باهت", "Muted Ash", 0xFFD6D2D8, 0xFF6A646D),
    MINT("طحلبي وغابات باهتة", "Faded Moss", 0xFFDDE3DC, 0xFF4E6856),
    TUNGSTEN("برونز رمادي مطفأ", "Muted Pewter", 0xFFD9D1C5, 0xFF7B7364),
    MONOCHROME("أبيض عاجي مطفأ", "Soft Alabaster", 0xFFECEAE3, 0xFF6B6A62)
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
    EDITORIAL_PLAYFAIR("ألكسندريا + آي بي إم (فاخر هادئ)", "Alexandria + IBM Plex", "فخامة عصرية هادئة"),
    EL_MESSIRI("المسيري + آي بي إم (فاخر ناعم)", "El Messiri Luxury", "أناقة سينمائية راقية"),
    IBM_PLEX("آي بي إم بلكس", "IBM Plex Arabic", "هندسة حديثة صافية"),
    READEX_PRO("ريدكس برو معاصر", "Readex Pro", "وضوح معاصر مريح"),
    ALEXANDRIA("ألكسندريا هندسي", "Alexandria", "تصميم معماري أنيق"),
    CAIRO("كايرو متوازن", "Cairo", "سينما تلمس الروح"),
    RUBIK("روبيك ناعم", "Rubik", "بساطة وأناقة ناعمة"),
    TAJAWAL("تجوال خفيف", "Tajawal", "ليلة فيلم لا تُنسى"),
    ALMARAI("المراعي صافي", "Almarai", "قراءة مريحة وسلسة"),
    AMIRI("أميري كلاسيكي (اختياري)", "Amiri Classic", "طابع كلاسيكي تقليدي"),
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
    DARK("dark", "ظلام ونوار", "Dark Noir", "neo-noir, moral ambiguity, moody cinematography"),
    CRY("cry", "يبكّيك", "Heartfelt", "moving emotional drama, touching character depth"),
    SCARY("scary", "يخوّفك", "Eerie & Chilling", "psychological horror, haunted atmosphere, slow dread")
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
    val titleLogoUrl: String? = null,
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

data class CrewCredit(
    val key: String,
    val roleAr: String,
    val roleEn: String,
    val names: List<String>
)

data class FranchiseCollection(
    val name: String,
    val parts: List<MediaItem>
)

data class StudioTile(
    val id: String,
    val name: String,
    val tmdbNetworkId: Int? = null,
    val accentHex: Long,
    val taglineAr: String,
    val taglineEn: String,
    val isAnimeStudio: Boolean = false,
    val searchQuery: String = name,
    val tmdbCompanyId: Int? = null,
    val jikanProducerId: Int? = null,
    val fallbackQueries: List<String> = emptyList()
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
    val isDebridCached: Boolean = false,
    val arabicTitle: String = "",
    val arabicSubtitle: String = "",
    val seeders: Int = 0,
    val sizeLabel: String = "",
    val sizeBytes: Long = 0L,
    val debridProvider: String = "",
    val codecTag: String = "",
    val hdrTag: String = "",
    val audioTag: String = "",
    val hasArabicTrack: Boolean = false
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

enum class CinarAudioPreset(
    val labelAr: String,
    val labelEn: String,
    val subtitleAr: String,
    val bandsDb: List<Float>,
    val bassStrength: Int,
    val boostDb: Int
) {
    STANDARD("قياسي", "Standard", "توازن صوتي طبيعي", listOf(0f, 0f, 0f, 0f, 0f), 0, 0),
    CINEMA("سينما", "Cinema", "عمق مسرحي واتساع سينمائي", listOf(3.5f, 1.5f, -0.5f, 2.5f, 4.0f), 420, 480),
    DIALOGUE_BOOST("وضوح الحوار", "Dialogue Boost", "إبراز الأصوات والكلام بوضوح", listOf(-2.0f, 1.5f, 5.5f, 4.5f, 1.5f), 0, 540),
    BASS_SURGE("تضخيم الباس", "Bass Surge", "نبض عميق للترددات المنخفضة", listOf(7.0f, 4.5f, 0.0f, 1.0f, 2.5f), 780, 620),
    CUSTOM("مخصص", "Custom", "ضبطك اليدوي للمعادل", listOf(0f, 0f, 0f, 0f, 0f), 250, 300)
}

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
    val profileAnimeSpeed: Float = 1.1f,
    val audioPreset: CinarAudioPreset = CinarAudioPreset.STANDARD,
    val eqBandsCsv: String = "0.0,0.0,0.0,0.0,0.0",
    val p2pPermanentConsent: Boolean = false,
    val hdrCinemaMode: Boolean = false,
    val cinemaAudioMode: Boolean = false
) {
    fun parsedEqBands(): List<Float> {
        val raw = eqBandsCsv.split(",").mapNotNull { it.trim().toFloatOrNull()?.coerceIn(-12f, 12f) }
        return if (raw.size == 5) raw else audioPreset.bandsDb
    }
}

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
    val dynamicBackdropTint: Boolean = true,
    val ratingPlacement: String = "bottom",
    val showImdbRating: Boolean = true,
    val showLetterboxdRating: Boolean = true,
    val showRtCriticsRating: Boolean = true,
    val showRtAudienceRating: Boolean = false,
    val showMetacriticRating: Boolean = true,
    val showTraktRating: Boolean = false,
    val showTmdbRating: Boolean = true,
    val showMalRating: Boolean = true
)

data class DisplaySettings(
    val backgroundTheme: BackgroundTheme = BackgroundTheme.QUIET_OLIVE_NOIR,
    val accentSwatch: AccentSwatch = AccentSwatch.OBSIDIAN_OLIVE_STONE,
    val fontChoice: ArabicFontChoice = ArabicFontChoice.EDITORIAL_PLAYFAIR,
    val customFontPath: String? = null,
    val fontScale: Float = 1.0f,
    val fontWeightBias: Int = 0,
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
    ACTOR("الأفلام والمسلسلات", "Movies & TV", "🎬"),
    ANIME("الأنمي", "Anime", "⚡")
}

enum class AnimeFranchise(
    val id: String,
    val labelAr: String,
    val labelEn: String,
    val searchTerm: String,
    val anilistMediaId: Int
) {
    DEMON_SLAYER("demon_slayer", "قاتل الشياطين", "Demon Slayer", "Kimetsu no Yaiba", 101922),
    ATTACK_ON_TITAN("aot", "هجوم العمالقة", "Attack on Titan", "Shingeki no Kyojin", 16498),
    JUJUTSU_KAISEN("jjk", "جوجوتسو كايسن", "Jujutsu Kaisen", "Jujutsu Kaisen", 113415),
    ONE_PIECE("one_piece", "ون بيس", "One Piece", "One Piece", 21),
    NARUTO("naruto", "ناروتو", "Naruto", "Naruto", 20),
    HUNTER_X_HUNTER("hxh", "القناص", "Hunter x Hunter", "Hunter x Hunter", 11061),
    DEATH_NOTE("death_note", "مذكرة الموت", "Death Note", "Death Note", 1535),
    SOLO_LEVELING("solo_leveling", "سولو ليفلينج", "Solo Leveling", "Solo Leveling", 151807),
    CHAINSAW_MAN("csm", "رجل المنشار", "Chainsaw Man", "Chainsaw Man", 127230),
    DRAGON_BALL("dragon_ball", "دراغون بول", "Dragon Ball", "Dragon Ball Z", 813),
    BLEACH("bleach", "بليتش", "Bleach", "Bleach", 269)
}

data class RealAvatarOption(
    val id: String,
    val name: String,
    val category: RealAvatarCategory,
    val imageUrl: String,
    val subtitle: String = "",
    val franchiseId: String = ""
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
