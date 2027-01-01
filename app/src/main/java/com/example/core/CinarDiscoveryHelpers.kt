package com.example.core

import com.example.data.local.LibraryItemEntity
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
            LibraryStatus.WATCHING.name -> 2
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
