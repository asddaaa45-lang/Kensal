package com.example.core

import com.example.data.local.LibraryItemEntity
import com.example.data.local.WatchProgressEntity
import com.example.data.repository.CommunityReviewModel
import kotlin.math.abs

/**
 * Pure recommendation, ratings comparison, and playback skip helpers
 * designed for deterministic UI rendering and unit testing.
 */

enum class SkipMarkerState {
    NONE,
    INTRO,
    OUTRO
}

data class RatingsComparisonSummary(
    val globalScore: Double,
    val communityAvg: Double?,
    val communityCount: Int,
    val personalScore: Double?,
    val delta: Double?,
    val verdictAr: String,
    val verdictEn: String
)

fun computeRatingsComparison(
    globalRating: Double,
    reviews: List<CommunityReviewModel>,
    personalRating: Double?
): RatingsComparisonSummary {
    val validReviews = reviews.filter { it.rating > 0.0 }
    val communityAvg = if (validReviews.isNotEmpty()) {
        validReviews.map { it.rating }.average()
    } else null
    val delta = if (communityAvg != null && globalRating > 0.0) {
        communityAvg - globalRating
    } else null

    val (verdictAr, verdictEn) = when {
        communityAvg == null && personalRating == null ->
            "بانتظار مراجعات المجتمع" to "Awaiting community scores"
        communityAvg == null && personalRating != null -> {
            val d = personalRating - globalRating
            when {
                abs(d) <= 0.6 -> "ذوقك يطابق النقاد" to "Matches critics"
                d > 0.6 -> "تفضّله أكثر من التقييم العام" to "You rate higher than global"
                else -> "أعلى نقدياً من تقييمك" to "Critics rate higher"
            }
        }
        delta != null -> when {
            abs(delta) <= 0.4 -> "إجماع بين النقاد والمجتمع" to "Critics & community agree"
            delta > 0.4 -> "الجمهور أحبّه أكثر (+${String.format(java.util.Locale.US, "%.1f", delta)})" to
                "Community favors (+${String.format(java.util.Locale.US, "%.1f", delta)})"
            else -> "تقييم النقاد أعلى (${String.format(java.util.Locale.US, "%.1f", delta)})" to
                "Critics rate higher (${String.format(java.util.Locale.US, "%.1f", delta)})"
        }
        else -> "تقييم متوازن" to "Balanced reception"
    }

    return RatingsComparisonSummary(
        globalScore = globalRating,
        communityAvg = communityAvg,
        communityCount = validReviews.size,
        personalScore = personalRating,
        delta = delta,
        verdictAr = verdictAr,
        verdictEn = verdictEn
    )
}

fun computeSkipMarkerState(
    positionMs: Long,
    durationMs: Long,
    isEpisodic: Boolean,
    hasNextEpisode: Boolean,
    introEnabled: Boolean,
    outroEnabled: Boolean
): SkipMarkerState {
    if (positionMs < 0L || !isEpisodic) return SkipMarkerState.NONE
    if (introEnabled && positionMs in 12_000L..115_000L && (durationMs <= 0L || durationMs > 180_000L)) {
        return SkipMarkerState.INTRO
    }
    if (outroEnabled && durationMs > 120_000L) {
        val outroWindowMs = if (hasNextEpisode) 90_000L else 45_000L
        val outroStart = (durationMs - outroWindowMs).coerceAtLeast(120_000L)
        if (positionMs in outroStart until (durationMs - 2_000L)) {
            return SkipMarkerState.OUTRO
        }
    }
    return SkipMarkerState.NONE
}

fun rankForYouMedia(
    pool: List<MediaItem>,
    libraryItems: List<LibraryItemEntity>,
    followedPeople: Set<String>,
    favoriteGenres: List<String>,
    limit: Int = 14
): List<MediaItem> {
    if (pool.isEmpty()) return emptyList()
    val libraryIds = libraryItems.map { it.mediaId }.toSet()
    val genreWeights = mutableMapOf<String, Int>()
    favoriteGenres.forEach { g ->
        val clean = g.trim().lowercase()
        if (clean.isNotBlank()) genreWeights[clean] = (genreWeights[clean] ?: 0) + 3
    }
    libraryItems.forEach { entry ->
        val weight = when (entry.listStatus) {
            LibraryStatus.FAVORITE.name -> 4
            LibraryStatus.WATCHED.name -> 3
            LibraryStatus.WANT_TO_WATCH.name -> 2
            else -> 1
        }
        entry.genresCsv.split(",").forEach { raw ->
            val g = raw.trim().lowercase()
            if (g.isNotBlank()) genreWeights[g] = (genreWeights[g] ?: 0) + weight
        }
    }
    val followedLower = followedPeople.map { it.trim().lowercase() }.filter { it.isNotBlank() }.toSet()

    return pool
        .distinctBy { it.id }
        .filterNot { it.id in libraryIds }
        .map { item ->
            var score = item.rating * 1.4
            item.genres.forEach { g ->
                val clean = g.trim().lowercase()
                score += (genreWeights[clean] ?: 0) * 1.8
            }
            if (followedLower.isNotEmpty()) {
                val dirMatch = item.director.trim().lowercase().takeIf { it.isNotBlank() }?.let { d ->
                    followedLower.any { f -> d.contains(f) || f.contains(d) }
                } == true
                val castMatches = item.cast.count { c ->
                    val cl = c.trim().lowercase()
                    followedLower.any { f -> cl.contains(f) || f.contains(cl) }
                }
                if (dirMatch) score += 10.0
                score += castMatches * 6.5
            }
            if (item.isPlayableBuiltIn) score += 0.8
            item to score
        }
        .sortedByDescending { it.second }
        .take(limit)
        .map { it.first }
}

fun buildTasteAnalysisPrompt(
    libraryItems: List<LibraryItemEntity>,
    followedPeople: Set<String>,
    favoriteGenres: List<String>,
    isArabic: Boolean
): String {
    val topGenres = libraryItems
        .flatMap { it.genresCsv.split(",") }
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .take(4)
        .map { it.key }
        .ifEmpty { favoriteGenres.take(4) }
    val favTitles = libraryItems
        .sortedByDescending { (it.personalRating ?: 0.0) + if (it.listStatus == LibraryStatus.FAVORITE.name) 10.0 else 0.0 }
        .take(6)
        .map { it.title }
    val creators = followedPeople.take(4)
    return if (isArabic) {
        buildString {
            append("حلّل ذوقي السينمائي بدقة بناءً على مكتبتي")
            if (favTitles.isNotEmpty()) append(" (أبرز أعمالي: ${favTitles.joinToString("، ")})")
            if (topGenres.isNotEmpty()) append(" والتصنيفات المفضلة: ${topGenres.joinToString("، ")}")
            if (creators.isNotEmpty()) append(" والأسماء التي أتابعها: ${creators.joinToString("، ")}")
            append(". اعطني 3 نقاط تلخّص هويتي السينمائية مع 3 ترشيحات مفاجئة تناسب ذوقي بالبوسترات.")
        }
    } else {
        buildString {
            append("Analyze my cinema taste profile from my library")
            if (favTitles.isNotEmpty()) append(" (top titles: ${favTitles.joinToString(", ")})")
            if (topGenres.isNotEmpty()) append(" and top genres: ${topGenres.joinToString(", ")}")
            if (creators.isNotEmpty()) append(" and followed creators: ${creators.joinToString(", ")}")
            append(". Give me 3 sharp taste takeaways plus 3 surprising recommendations with posters.")
        }
    }
}

fun buildCoWatchMatchPrompt(
    libraryItems: List<LibraryItemEntity>,
    secondPersonTaste: String,
    isArabic: Boolean
): String {
    val myGenres = libraryItems
        .flatMap { it.genresCsv.split(",") }
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .take(3)
        .map { it.key }
    val secondClean = secondPersonTaste.trim().ifBlank {
        if (isArabic) "أكشن خفيف وكوميديا مشوّقة" else "light action and engaging comedy"
    }
    return if (isArabic) {
        val mine = if (myGenres.isNotEmpty()) myGenres.joinToString(" و ") else "الدراما والغموض"
        "اختيار مشترك لاثنين: ذوقي يميل إلى ($mine)، والشخص الثاني يفضّل ($secondClean). رشّح لنا 3 أفلام أو مسلسلات تجمعنا مع سبب التوافق بالبوسترات."
    } else {
        val mine = if (myGenres.isNotEmpty()) myGenres.joinToString(" & ") else "drama and mystery"
        "Shared Watch Match for two: my taste leans toward ($mine) while my partner prefers ($secondClean). Recommend 3 titles we'll both enjoy with posters."
    }
}

data class UpNextEpisodeEntry(
    val mediaId: String,
    val title: String,
    val posterUrl: String?,
    val mediaType: String,
    val season: Int,
    val episode: Int,
    val nextEpisodeSuggestion: Int,
    val progressPercent: Int,
    val isEpisodeFinished: Boolean,
    val updatedAt: Long
)

fun computeUpNextEntries(
    progressItems: List<WatchProgressEntity>,
    limit: Int = 10
): List<UpNextEpisodeEntry> {
    if (progressItems.isEmpty()) return emptyList()
    return progressItems
        .sortedByDescending { it.updatedAt }
        .distinctBy { it.mediaId }
        .mapNotNull { entry ->
            val pct = if (entry.durationMs > 0L) {
                ((entry.positionMs * 100f) / entry.durationMs).toInt().coerceIn(0, 100)
            } else 0
            val isEpisodic = entry.mediaType == MediaType.SERIES.name ||
                entry.mediaType == MediaType.ANIME.name ||
                entry.mediaType == MediaType.CARTOON.name ||
                entry.season > 0 || entry.episode > 0
            if (!isEpisodic && pct >= 95) return@mapNotNull null
            val finishedEp = isEpisodic && pct >= 90
            val safeSeason = entry.season.coerceAtLeast(1)
            val safeEpisode = entry.episode.coerceAtLeast(1)
            UpNextEpisodeEntry(
                mediaId = entry.mediaId,
                title = entry.title,
                posterUrl = entry.posterUrl,
                mediaType = entry.mediaType,
                season = safeSeason,
                episode = safeEpisode,
                nextEpisodeSuggestion = if (finishedEp) safeEpisode + 1 else safeEpisode,
                progressPercent = pct,
                isEpisodeFinished = finishedEp,
                updatedAt = entry.updatedAt
            )
        }
        .take(limit)
}

data class SourceHealthSummary(
    val totalCount: Int,
    val directCount: Int,
    val debridCount: Int,
    val p2pCount: Int,
    val arabicTrackCount: Int,
    val fastestLatencyMs: Int?,
    val avgStability: Int
)

fun computeSourceHealthSummary(sources: List<StreamSource>): SourceHealthSummary {
    if (sources.isEmpty()) {
        return SourceHealthSummary(0, 0, 0, 0, 0, null, 0)
    }
    val direct = sources.count { !it.isTorrent && !it.isDebridCached && it.externalUrl == null && it.ytId == null }
    val debrid = sources.count { it.isDebridCached }
    val p2p = sources.count { it.isTorrent }
    val arabic = sources.count { it.hasArabicTrack }
    val fastest = sources.mapNotNull { s -> s.latencyMs.takeIf { it > 0 } }.minOrNull()
    val avgStab = sources.map { it.stabilityScore.coerceIn(0, 100) }.average().toInt()
    return SourceHealthSummary(
        totalCount = sources.size,
        directCount = direct,
        debridCount = debrid,
        p2pCount = p2p,
        arabicTrackCount = arabic,
        fastestLatencyMs = fastest,
        avgStability = avgStab
    )
}

fun sourceQualityRankValue(quality: String): Int = when {
    quality.contains("4K", true) || quality.contains("2160", true) -> 4
    quality.contains("1440", true) -> 3
    quality.contains("1080", true) -> 2
    quality.contains("720", true) -> 1
    else -> 0
}

fun filterAndRankSources(
    sources: List<StreamSource>,
    tierFilter: String,
    providerFilter: String,
    sortMode: String,
    builtInLabel: String
): List<IndexedValue<StreamSource>> {
    val base = sources.withIndex().filter { (_, src) ->
        val passTier = when (tierFilter) {
            "DIRECT" -> !src.isTorrent && !src.isDebridCached && src.externalUrl == null && src.ytId == null
            "P2P" -> src.isTorrent
            "DEBRID" -> src.isDebridCached
            "4K" -> src.quality.contains("4K", true) || src.quality.contains("2160", true)
            "1080" -> src.quality.contains("1080", true)
            "AR" -> src.hasArabicTrack
            else -> true
        }
        val srcProv = src.addonName.ifBlank { builtInLabel }
        val passProvider = providerFilter == "ALL" || srcProv == providerFilter
        passTier && passProvider
    }
    return when (sortMode) {
        "SEEDERS" -> base.sortedWith(
            compareByDescending<IndexedValue<StreamSource>> { it.value.seeders }
                .thenByDescending { it.value.isDebridCached }
                .thenByDescending { it.value.stabilityScore }
        )
        "FASTEST" -> base.sortedWith(
            compareBy<IndexedValue<StreamSource>> { if (it.value.latencyMs > 0) it.value.latencyMs else Int.MAX_VALUE }
                .thenByDescending { it.value.stabilityScore }
        )
        "QUALITY" -> base.sortedWith(
            compareByDescending<IndexedValue<StreamSource>> { sourceQualityRankValue(it.value.quality) }
                .thenByDescending { it.value.isDebridCached }
                .thenByDescending { it.value.stabilityScore }
        )
        else -> base.sortedWith(
            compareByDescending<IndexedValue<StreamSource>> { it.value.isDebridCached }
                .thenByDescending { !it.value.isTorrent }
                .thenByDescending { if (it.value.isTorrent) it.value.seeders else Int.MAX_VALUE }
                .thenByDescending { sourceQualityRankValue(it.value.quality) }
                .thenByDescending { it.value.stabilityScore }
        )
    }
}

private val arabicDiacriticsRegex = Regex("[\u064B-\u065F\u0670\u0640]")
private val multiSpaceRegex = Regex("\\s+")

fun normalizeArabicForSearch(input: String): String {
    if (input.isBlank()) return ""
    return input
        .lowercase(java.util.Locale.ROOT)
        .replace(arabicDiacriticsRegex, "")
        .replace('\u0623', '\u0627') // أ -> ا
        .replace('\u0625', '\u0627') // إ -> ا
        .replace('\u0622', '\u0627') // آ -> ا
        .replace('\u0671', '\u0627') // ٱ -> ا
        .replace('\u0649', '\u064A') // ى -> ي
        .replace('\u0629', '\u0647') // ة -> ه
        .replace('\u0624', '\u0648') // ؤ -> و
        .replace('\u0626', '\u064A') // ئ -> ي
        .replace(multiSpaceRegex, " ")
        .trim()
}

fun matchesSmartSearchQuery(item: MediaItem, rawQuery: String): Boolean {
    val needle = normalizeArabicForSearch(rawQuery)
    if (needle.isBlank()) return false
    if (normalizeArabicForSearch(item.title).contains(needle)) return true
    if (normalizeArabicForSearch(item.originalTitle).contains(needle)) return true
    if (normalizeArabicForSearch(item.director).contains(needle)) return true
    if (normalizeArabicForSearch(item.synopsis).contains(needle)) return true
    if (item.genres.any { normalizeArabicForSearch(it).contains(needle) }) return true
    if (item.cast.any { normalizeArabicForSearch(it).contains(needle) }) return true
    return false
}

fun sortFranchiseWatchOrder(parts: List<MediaItem>): List<MediaItem> =
    parts.distinctBy { it.id }.sortedWith(
        compareBy<MediaItem> { if (it.year > 1900) it.year else Int.MAX_VALUE }
            .thenBy { it.title.lowercase(java.util.Locale.ROOT) }
    )

data class LibraryQuickStats(
    val totalSaved: Int,
    val favoritesCount: Int,
    val completedCount: Int,
    val watchingCount: Int,
    val avgPersonalRating: Double?,
    val watchedHours: Double,
    val topGenre: String?
)

fun computeLibraryQuickStats(
    items: List<LibraryItemEntity>,
    progressItems: List<WatchProgressEntity>
): LibraryQuickStats {
    val favorites = items.count { it.listStatus == LibraryStatus.FAVORITE.name }
    val completed = items.count { it.listStatus == LibraryStatus.WATCHED.name }
    val watching = items.count { it.listStatus == LibraryStatus.WATCHLIST.name }
    val rated = items.mapNotNull { it.personalRating?.takeIf { r -> r > 0.0 } }
    val avgRating = if (rated.isNotEmpty()) rated.average() else null
    val watchedMs = progressItems.sumOf { it.positionMs.coerceAtLeast(0L) }
    val watchedHours = watchedMs / 3_600_000.0
    val topGenre = items
        .flatMap { it.genresCsv.split(",") }
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .groupingBy { it }
        .eachCount()
        .maxByOrNull { it.value }
        ?.key
    return LibraryQuickStats(
        totalSaved = items.size,
        favoritesCount = favorites,
        completedCount = completed,
        watchingCount = watching,
        avgPersonalRating = avgRating,
        watchedHours = watchedHours,
        topGenre = topGenre
    )
}

fun pickDailySurprise(pool: List<MediaItem>, dayOfYear: Int): MediaItem? {
    val eligible = pool.distinctBy { it.id }.filter { !it.posterUrl.isNullOrBlank() }
        .ifEmpty { pool.distinctBy { it.id } }
    if (eligible.isEmpty()) return null
    val sorted = eligible.sortedByDescending { it.rating }
    val window = sorted.take(minOf(sorted.size, 30))
    val idx = ((dayOfYear % window.size) + window.size) % window.size
    return window[idx]
}

fun pickComparisonPair(pool: List<MediaItem>, seed: Int): Pair<MediaItem, MediaItem>? {
    val eligible = pool.distinctBy { it.id }.filter { !it.posterUrl.isNullOrBlank() }
        .ifEmpty { pool.distinctBy { it.id } }
    if (eligible.size < 2) return null
    val sorted = eligible.sortedByDescending { it.rating }.take(minOf(eligible.size, 40))
    val firstIdx = ((seed * 7) % sorted.size + sorted.size) % sorted.size
    var secondIdx = ((seed * 13 + 5) % sorted.size + sorted.size) % sorted.size
    if (secondIdx == firstIdx) secondIdx = (firstIdx + 1) % sorted.size
    return sorted[firstIdx] to sorted[secondIdx]
}

fun pickBestSourceIndex(sources: List<StreamSource>, preferArabic: Boolean = true): Int? {
    if (sources.isEmpty()) return null
    return sources.withIndex().maxByOrNull { (_, s) ->
        (if (s.isDebridCached) 55 else 0) +
            (if (!s.isTorrent && s.externalUrl == null && s.ytId == null) 30 else 0) +
            (if (s.isTorrent) s.seeders.coerceAtMost(180) / 5 else 0) +
            sourceQualityRankValue(s.quality) * 12 +
            s.stabilityScore / 5 +
            (if (preferArabic && s.hasArabicTrack) 14 else if (s.hasArabicTrack) 6 else 0)
    }?.index
}

