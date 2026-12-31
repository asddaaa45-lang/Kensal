package com.example.data.repository

import android.util.Log
import com.example.core.MediaItem
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.IOException

private const val TAG = "CinarAiRepo"
private const val FAST_TIMEOUT_MS = 14_000L
private const val DEEP_TIMEOUT_MS = 24_000L
private const val FALLBACK_TIMEOUT_MS = 28_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class AiBlindPick(
    val title: String,
    val year: Int,
    val genre: String,
    val clueOne: String,
    val clueTwo: String,
    val clueThree: String,
    val atmosphere: String,
    val whyMatch: String
)

data class AiQuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val recommendedItems: List<MediaItem> = emptyList(),
    val suggestedTitles: List<String> = emptyList(),
    val timestamp: Long = System.currentTimeMillis(),
    val responseTimeMs: Long = 0L,
    val isDeepMode: Boolean = false,
    val isStreaming: Boolean = false
)

data class AiDetailInsights(
    val matchScore: Int,
    val matchReasons: List<String>,
    val reviewSummary: String,
    val vibeTag: String
)

class CinarAiRepository {
    private val systemPrompt = content {
        text(
            "أنت مساعد سينار (CINAR AI)، خبير سينمائي أنيق وسريع في الأفلام والمسلسلات والأنمي. " +
                "قواعدك:\n" +
                "1. أجب بنفس لغة المستخدم بأسلوب فصيح، دافئ، موجز، وذكي بدون إطالة.\n" +
                "2. لا تستخدم رموز ماركداون مثل النجوم (**) أو العناوين (###).\n" +
                "3. بدون أي حرق للأحداث.\n" +
                "4. عند اقتراح أي عمل، ضع اسمه الإنجليزي الرسمي بين أقواس مربعة مزدوجة مثل [[Inception]] أو [[Attack on Titan]] ليظهر بوستره القابل للمشاهدة الفورية."
        )
    }

    // Lightweight synchronized LRU caches for instant repeat responses
    private val insightsCache = object : LinkedHashMap<String, AiDetailInsights>(24, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, AiDetailInsights>?): Boolean = size > 36
    }
    private val recentQuizQuestions = ArrayDeque<String>(14)
    private val promptRegex = Regex("\\[\\[([^\\]]{2,70})\\]\\]")

    /**
     * Checks whether Firebase is initialized in the current runtime.
     */
    fun isFirebaseReady(): Boolean = runCatching {
        FirebaseApp.getApps(FirebaseApp.getInstance().applicationContext).isNotEmpty()
    }.getOrDefault(false)

    /**
     * Converts raw Firebase / network exceptions into clear, actionable Arabic/English messages.
     */
    fun formatAiError(error: Throwable, isArabic: Boolean): Pair<String, String> {
        val raw = error.message.orEmpty()
        val lower = raw.lowercase()
        return when {
            "firebaseapp" in lower && "not initialized" in lower ->
                if (isArabic) {
                    "خدمة الذكاء الاصطناعي غير مفعّلة بعد في هذه النسخة." to
                        "فعّل إعداد Firebase AI Logic لإطلاق الردود السريعة."
                } else {
                    "AI service is not configured in this build yet." to
                        "Enable Firebase AI Logic setup to activate live responses."
                }

            "app check" in lower || "403" in lower || "permission_denied" in lower ->
                if (isArabic) {
                    "تعذّر التحقق من صلاحية خدمة الذكاء (App Check)." to
                        "تأكد من تفعيل Firebase AI Logic وإعادة تشغيل التطبيق."
                } else {
                    "AI attestation check failed (403)." to
                        "Verify Firebase AI Logic setup and restart the app."
                }

            error is TimeoutCancellationException || error is RequestTimeoutException || "timeout" in lower ->
                if (isArabic) {
                    "استغرق الرد وقتاً أطول من المعتاد." to
                        "جرّب وضع «فائق السرعة» أو اضغط إعادة المحاولة."
                } else {
                    "The response took longer than expected." to
                        "Try Fast mode or tap Retry."
                }

            error is QuotaExceededException || "429" in lower || "quota" in lower || "rate limit" in lower ->
                if (isArabic) {
                    "تم الوصول مؤقتاً لحد الطلبات." to
                        "انتظر بضع ثوانٍ ثم أعد المحاولة."
                } else {
                    "Rate limit reached temporarily." to
                        "Wait a few seconds and try again."
                }

            error is IOException || "unable to resolve host" in lower || "network" in lower ->
                if (isArabic) {
                    "يبدو أن الاتصال بالإنترنت منقطع." to
                        "تحقق من الشبكة وحاول مجدداً."
                } else {
                    "No internet connection detected." to
                        "Check your connection and retry."
                }

            else ->
                if (isArabic) {
                    (error.localizedMessage?.take(120) ?: "حدث خطأ أثناء الاتصال بالذكاء.") to
                        "اضغط إعادة المحاولة أو بدّل إلى وضع «فائق السرعة»."
                } else {
                    (error.localizedMessage?.take(120) ?: "AI request failed.") to
                        "Tap Retry or switch to Fast mode."
                }
        }
    }

    /**
     * Extracts clean English/official media titles enclosed in [[Title]] markers
     * and strips stray markdown or incomplete trailing bracket markers during live streaming.
     */
    fun extractSuggestedTitles(raw: String): Pair<String, List<String>> {
        val titles = promptRegex.findAll(raw)
            .map { it.groupValues[1].trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(5)
            .toList()
        val cleaned = raw
            .replace(promptRegex) { it.groupValues[1].trim() }
            .replace(Regex("\\[\\[[^\\]]*$"), "")
            .replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
            .replace(Regex("__([^_]+)__"), "$1")
            .replace(Regex("(?m)^#{1,6}\\s+"), "")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
        return cleaned to titles
    }

    private fun buildTextModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    // Ultra-fast model for instant streaming chat & rapid UI cards
    private val fastTextModel by lazy {
        buildTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    // Deep cinematic reasoning model (LOW thinking level — never MINIMAL on gemini-4-hydrogen)
    private val deepTextModel by lazy {
        buildTextModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val blindPickSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Real movie, series, or anime title"),
            "year" to Schema.integer(description = "Release year"),
            "genre" to Schema.string(description = "Primary genre"),
            "clueOne" to Schema.string(description = "Spoiler-free atmosphere clue"),
            "clueTwo" to Schema.string(description = "Spoiler-free setting or premise clue"),
            "clueThree" to Schema.string(description = "Spoiler-free emotional tone clue"),
            "atmosphere" to Schema.string(description = "2-3 word vibe label"),
            "whyMatch" to Schema.string(description = "Why it fits the user's mood or taste")
        )
    )

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "question" to Schema.string(description = "Fun cinema/anime trivia question"),
            "options" to Schema.array(Schema.string(), description = "Exactly 4 answer choices"),
            "correctIndex" to Schema.integer(description = "0-based index of the correct answer"),
            "explanation" to Schema.string(description = "Short fun fact explaining the answer")
        )
    )

    private val detailInsightsSchema = Schema.obj(
        properties = mapOf(
            "matchScore" to Schema.integer(description = "Compatibility score between 60 and 99"),
            "matchReasons" to Schema.array(Schema.string(), description = "Exactly 3 short trait pills (2-3 words each)"),
            "reviewSummary" to Schema.string(description = "2-3 sentence spoiler-free review consensus & tone summary"),
            "vibeTag" to Schema.string(description = "Short 2-word mood/vibe label")
        )
    )

    private fun buildSchemaModel(modelName: String, level: ThinkingLevel, schema: Schema): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    // Prioritize gemini-3.5-flash-lite (MINIMAL) for snappy 1-3s interactive cards, failover to gemini-4-hydrogen (LOW)
    private val fastBlindModel by lazy { buildSchemaModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, blindPickSchema) }
    private val deepBlindModel by lazy { buildSchemaModel("gemini-4-hydrogen", ThinkingLevel.LOW, blindPickSchema) }

    private val fastQuizModel by lazy { buildSchemaModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, quizSchema) }
    private val deepQuizModel by lazy { buildSchemaModel("gemini-4-hydrogen", ThinkingLevel.LOW, quizSchema) }

    private val fastDetailInsightsModel by lazy { buildSchemaModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, detailInsightsSchema) }
    private val deepDetailInsightsModel by lazy { buildSchemaModel("gemini-4-hydrogen", ThinkingLevel.LOW, detailInsightsSchema) }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        primaryTimeoutMs: Long = FAST_TIMEOUT_MS,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(primaryTimeoutMs) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${primaryTimeoutMs}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    /**
     * Streams a conversational turn with real multi-turn history and automatic model failover.
     * If Firebase is not configured in this build, streams a clearly labeled local-preview suggestion
     * from the loaded catalog without pretending to be live Gemini cloud AI.
     */
    fun streamPrompt(
        prompt: String,
        historyPairs: List<Pair<Boolean, String>> = emptyList(),
        deepMode: Boolean = false,
        catalogPool: List<MediaItem> = emptyList(),
        isArabic: Boolean = true
    ): Flow<String> = flow {
        if (!isFirebaseReady()) {
            val previewText = buildLocalPreviewChatReply(prompt, catalogPool, isArabic)
            val step = 18
            var idx = step
            while (idx < previewText.length) {
                currentCoroutineContext().ensureActive()
                emit(previewText.substring(0, idx))
                kotlinx.coroutines.delay(14L)
                idx += step
            }
            emit(previewText)
            return@flow
        }

        val primary = if (deepMode) deepTextModel else fastTextModel
        val fallback = if (deepMode) fastTextModel else deepTextModel
        val timeout = if (deepMode) DEEP_TIMEOUT_MS else FAST_TIMEOUT_MS

        val sdkHistory: List<Content> = historyPairs
            .takeLast(6)
            .filter { it.second.isNotBlank() }
            .map { (isUser, text) ->
                content(if (isUser) "user" else "model") { text(text.take(900)) }
            }

        val full = StringBuilder()
        runWithFallback(primary = primary, fallback = fallback, primaryTimeoutMs = timeout) { model ->
            full.clear()
            val stream = if (sdkHistory.isNotEmpty()) {
                model.startChat(history = sdkHistory).sendMessageStream(prompt)
            } else {
                model.generateContentStream(prompt)
            }
            stream.collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    full.append(delta)
                    emit(full.toString())
                }
            }
        }
        if (full.isBlank()) {
            throw IllegalStateException("CINAR AI returned an empty response.")
        }
    }

    suspend fun generateBlindPick(
        moodOrTaste: String,
        isArabic: Boolean,
        catalogPool: List<MediaItem> = emptyList()
    ): Result<AiBlindPick> = runCatching {
        if (!isFirebaseReady()) {
            return@runCatching buildLocalPreviewBlindPick(moodOrTaste, isArabic, catalogPool)
        }
        val langHint = if (isArabic) "Write all clues, atmosphere, and whyMatch in Arabic." else "Write in English."
        val jsonStr = runWithFallback(fastBlindModel, deepBlindModel, FAST_TIMEOUT_MS) { model ->
            val buf = StringBuilder()
            model.generateContentStream(
                "Choose ONE acclaimed real movie, series, or anime matching: $moodOrTaste. " +
                    "Do NOT reveal the title inside the clues! $langHint"
            ).collect { chunk -> buf.append(chunk.text.orEmpty()) }
            buf.toString()
        }
        val json = JSONObject(jsonStr)
        AiBlindPick(
            title = json.optString("title").ifBlank { throw IllegalStateException("Empty blind pick title") },
            year = json.optInt("year", 2020),
            genre = json.optString("genre", if (isArabic) "دراما" else "Drama"),
            clueOne = json.optString("clueOne"),
            clueTwo = json.optString("clueTwo"),
            clueThree = json.optString("clueThree"),
            atmosphere = json.optString("atmosphere", if (isArabic) "سينمائي" else "Cinematic"),
            whyMatch = json.optString("whyMatch", "")
        )
    }.onFailure { if (it is CancellationException) throw it }

    suspend fun generateQuizQuestion(
        topic: String,
        isArabic: Boolean,
        catalogPool: List<MediaItem> = emptyList()
    ): Result<AiQuizQuestion> = runCatching {
        if (!isFirebaseReady()) {
            return@runCatching buildLocalPreviewQuiz(isArabic, catalogPool)
        }
        val langHint = if (isArabic) "Write the question, options, and explanation in Arabic." else "Write in English."
        val avoidBlock = synchronized(recentQuizQuestions) {
            if (recentQuizQuestions.isEmpty()) ""
            else " Avoid repeating these questions: ${recentQuizQuestions.joinToString(" | ") { it.take(45) }}."
        }
        val jsonStr = runWithFallback(fastQuizModel, deepQuizModel, FAST_TIMEOUT_MS) { model ->
            val buf = StringBuilder()
            model.generateContentStream(
                "Create one engaging, accurate trivia question about $topic with exactly 4 options.$avoidBlock $langHint"
            ).collect { chunk -> buf.append(chunk.text.orEmpty()) }
            buf.toString()
        }
        val json = JSONObject(jsonStr)
        val questionText = json.optString("question").ifBlank { throw IllegalStateException("Empty quiz question") }
        val optsArr = json.optJSONArray("options")
        val options = if (optsArr != null) {
            (0 until optsArr.length()).map { optsArr.getString(it) }.filter { it.isNotBlank() }
        } else emptyList()
        if (options.size < 2) throw IllegalStateException("Invalid quiz options")

        synchronized(recentQuizQuestions) {
            recentQuizQuestions.addLast(questionText)
            while (recentQuizQuestions.size > 12) recentQuizQuestions.removeFirst()
        }

        AiQuizQuestion(
            question = questionText,
            options = options,
            correctIndex = json.optInt("correctIndex", 0).coerceIn(0, options.lastIndex),
            explanation = json.optString("explanation", "")
        )
    }.onFailure { if (it is CancellationException) throw it }

    suspend fun generateDetailInsights(
        title: String,
        genres: List<String>,
        synopsis: String,
        rating: Double,
        tasteContext: String,
        reviewsSample: String,
        isArabic: Boolean
    ): Result<AiDetailInsights> = runCatching {
        val cacheKey = "${title.trim().lowercase()}_${if (isArabic) "ar" else "en"}"
        synchronized(insightsCache) {
            insightsCache[cacheKey]?.let { return@runCatching it }
        }
        if (!isFirebaseReady()) {
            val local = buildLocalPreviewDetailInsights(title, genres, synopsis, rating, isArabic)
            synchronized(insightsCache) { insightsCache[cacheKey] = local }
            return@runCatching local
        }
        val langHint = if (isArabic) {
            "اكتب matchReasons و reviewSummary و vibeTag بعربية بسيطة وجميلة وواضحة ومختصرة."
        } else {
            "Write matchReasons, reviewSummary, and vibeTag in crisp, simple English."
        }
        val prompt = buildString {
            appendLine("Analyze this title for a CINAR viewer:")
            appendLine("Title: $title | Genres: ${genres.joinToString(", ")} | Rating: $rating")
            appendLine("Synopsis: ${synopsis.take(360)}")
            if (tasteContext.isNotBlank()) appendLine("Viewer taste & favorite genres/titles: $tasteContext")
            if (reviewsSample.isNotBlank()) appendLine("Community reviews sample: $reviewsSample")
            appendLine("Return a realistic matchScore (60-99), exactly 3 short matchReasons pills (2 words each), a simple friendly spoiler-free reviewSummary (1-2 short sentences), and a short vibeTag. $langHint")
        }
        val jsonStr = runWithFallback(fastDetailInsightsModel, deepDetailInsightsModel, FAST_TIMEOUT_MS) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk -> buf.append(chunk.text.orEmpty()) }
            buf.toString()
        }
        val json = JSONObject(jsonStr)
        val reasonsArr = json.optJSONArray("matchReasons")
        val reasons = if (reasonsArr != null) {
            (0 until reasonsArr.length()).map { reasonsArr.getString(it) }.take(3)
        } else emptyList()
        val parsed = AiDetailInsights(
            matchScore = json.optInt("matchScore", 84).coerceIn(55, 99),
            matchReasons = reasons.ifEmpty {
                if (isArabic) listOf("سرد متماسك", "أجواء سينمائية", "شخصيات عميقة")
                else listOf("Tight Storytelling", "Rich Atmosphere", "Deep Characters")
            },
            reviewSummary = json.optString("reviewSummary", ""),
            vibeTag = json.optString("vibeTag", if (isArabic) "سينمائي مشوّق" else "Cinematic")
        )
        synchronized(insightsCache) {
            insightsCache[cacheKey] = parsed
        }
        parsed
    }.onFailure { if (it is CancellationException) throw it }

    private fun buildLocalPreviewChatReply(
        prompt: String,
        catalogPool: List<MediaItem>,
        isArabic: Boolean
    ): String {
        val lower = prompt.lowercase()
        val wantsAnime = "anime" in lower || "أنمي" in lower || "انمي" in lower
        val wantsSeries = "series" in lower || "مسلسل" in lower
        val wantsSciFi = "sci" in lower || "خيال" in lower || "space" in lower || "فضاء" in lower
        val wantsMystery = "mystery" in lower || "غموض" in lower || "dark" in lower || "ظلام" in lower
        val wantsShort = "أقصر" in lower || "under 2" in lower || "قصير" in lower

        val scored = catalogPool
            .sortedByDescending { item ->
                var s = item.rating * 10.0
                if (wantsAnime && item.type.name == "ANIME") s += 55.0
                if (wantsSeries && item.type.name == "SERIES") s += 45.0
                if (wantsSciFi && item.genres.any { it.contains("sci", true) || it.contains("خيال", true) }) s += 40.0
                if (wantsMystery && item.genres.any { it.contains("myst", true) || it.contains("thrill", true) || it.contains("غموض", true) }) s += 40.0
                if (wantsShort && item.runtimeMinutes in 1..115) s += 30.0
                s
            }
            .take(3)

        val fallbackTitles = listOf("Inception", "Interstellar", "Attack on Titan")
        val pickedNames = if (scored.isNotEmpty()) {
            scored.map { it.originalTitle.ifBlank { it.title } }
        } else {
            fallbackTitles
        }

        return if (isArabic) {
            buildString {
                appendLine("[معاينة محلية • يتطلب الذكاء السحابي الحي تفعيل Firebase]")
                appendLine("إليك ترشيحات جاهزة من كتالوج سينار المحمّل حالياً تناسب طلبك:")
                pickedNames.forEachIndexed { idx, name ->
                    val meta = scored.getOrNull(idx)
                    val desc = meta?.atmosphereTag?.takeIf { it.isNotBlank() } ?: "تقييم سينار ★ ${meta?.rating ?: 8.5}"
                    appendLine("${idx + 1}. [[$name]] — $desc")
                }
                append("اضغط أي بوستر لفتح التفاصيل أو المشاهدة الفورية.")
            }
        } else {
            buildString {
                appendLine("[Local Preview • Live cloud AI requires Firebase setup]")
                appendLine("Here are curated picks from your loaded CINAR catalog:")
                pickedNames.forEachIndexed { idx, name ->
                    val meta = scored.getOrNull(idx)
                    val desc = meta?.atmosphereTag?.takeIf { it.isNotBlank() } ?: "Rated ★ ${meta?.rating ?: 8.5}"
                    appendLine("${idx + 1}. [[$name]] — $desc")
                }
                append("Tap any poster below to open details or watch.")
            }
        }
    }

    private fun buildLocalPreviewBlindPick(
        moodOrTaste: String,
        isArabic: Boolean,
        catalogPool: List<MediaItem>
    ): AiBlindPick {
        val lower = moodOrTaste.lowercase()
        val chosen = catalogPool
            .filter { item ->
                lower.isBlank() ||
                    item.genres.any { lower.contains(it.lowercase()) } ||
                    item.atmosphereTag.lowercase().let { it.isNotBlank() && lower.contains(it) }
            }
            .ifEmpty { catalogPool }
            .sortedByDescending { it.rating }
            .take(8)
            .randomOrNull()

        val title = chosen?.originalTitle?.ifBlank { chosen.title } ?: "Interstellar"
        val year = chosen?.year ?: 2014
        val genre = chosen?.genres?.firstOrNull() ?: if (isArabic) "خيال علمي" else "Sci-Fi"
        val pace = chosen?.pacing?.takeIf { it.isNotBlank() } ?: if (isArabic) "متصاعد" else "Measured"
        val country = chosen?.country?.takeIf { it.isNotBlank() } ?: if (isArabic) "عالمي" else "International"
        return if (isArabic) {
            AiBlindPick(
                title = title,
                year = year,
                genre = genre,
                clueOne = "عمل صدر عام $year بإيقاع $pace وتصنيف $genre.",
                clueTwo = "ينتمي إلى إنتاج $country وحصد تقييماً مرتفعاً بين عشاق هذا الطابع.",
                clueThree = "رحلة بصرية هادئة تشد الانتباه بتفاصيلها دون كشف النهاية.",
                atmosphere = "معاينة محلية",
                whyMatch = "ترشيح محلي مستخرج من كتالوج سينار (فعّل Firebase لوضع الذكاء السحابي الحي)."
            )
        } else {
            AiBlindPick(
                title = title,
                year = year,
                genre = genre,
                clueOne = "Released in $year with a $pace pace and $genre tone.",
                clueTwo = "An acclaimed $country production with a strong viewer score.",
                clueThree = "Atmospheric storytelling crafted to keep you guessing until the end.",
                atmosphere = "Local Preview",
                whyMatch = "Local catalog preview (enable Firebase setup for live cloud AI)."
            )
        }
    }

    private fun buildLocalPreviewQuiz(
        isArabic: Boolean,
        catalogPool: List<MediaItem>
    ): AiQuizQuestion {
        val candidate = catalogPool
            .filter { it.year > 1950 && it.title.isNotBlank() }
            .shuffled()
            .firstOrNull { item ->
                synchronized(recentQuizQuestions) {
                    recentQuizQuestions.none { prev -> prev.contains(item.title, ignoreCase = true) }
                }
            }
        if (candidate != null) {
            val correctYear = candidate.year
            val distractors = listOf(correctYear - 3, correctYear + 2, correctYear - 6)
                .map { it.coerceIn(1950, 2026).toString() }
                .distinct()
                .filter { it != correctYear.toString() }
                .take(3)
            val options = (distractors + correctYear.toString()).shuffled()
            val correctIdx = options.indexOf(correctYear.toString()).coerceAtLeast(0)
            val qText = if (isArabic) {
                "[معاينة محلية] في أي سنة صدر عمل «${candidate.title}»؟"
            } else {
                "[Local Preview] In which year was '${candidate.title}' released?"
            }
            synchronized(recentQuizQuestions) {
                recentQuizQuestions.addLast(qText)
                while (recentQuizQuestions.size > 12) recentQuizQuestions.removeFirst()
            }
            return AiQuizQuestion(
                question = qText,
                options = options,
                correctIndex = correctIdx,
                explanation = if (isArabic) {
                    "صدر عام $correctYear بتقييم ★ ${candidate.rating}. (معاينة محلية من الكتالوج)"
                } else {
                    "Released in $correctYear with a ★ ${candidate.rating} rating. (Local catalog preview)"
                }
            )
        }
        val fallbackQ = if (isArabic) {
            "[معاينة محلية] من أخرج فيلم Interstellar الصادر عام 2014؟"
        } else {
            "[Local Preview] Who directed the 2014 sci-fi film Interstellar?"
        }
        return if (isArabic) {
            AiQuizQuestion(
                question = fallbackQ,
                options = listOf("كريستوفر نولان", "دينيس فيلنوف", "ريدلي سكوت", "ديفيد فينشر"),
                correctIndex = 0,
                explanation = "أخرجه كريستوفر نولان بموسيقى هانز زيمر. (معاينة محلية)"
            )
        } else {
            AiQuizQuestion(
                question = fallbackQ,
                options = listOf("Christopher Nolan", "Denis Villeneuve", "Ridley Scott", "David Fincher"),
                correctIndex = 0,
                explanation = "Directed by Christopher Nolan with a score by Hans Zimmer. (Local preview)"
            )
        }
    }

    private fun buildLocalPreviewDetailInsights(
        title: String,
        genres: List<String>,
        synopsis: String,
        rating: Double,
        isArabic: Boolean
    ): AiDetailInsights {
        val score = ((rating * 9.0) + 12.0).toInt().coerceIn(72, 96)
        val g1 = genres.getOrNull(0)
        val g2 = genres.getOrNull(1)
        return if (isArabic) {
            AiDetailInsights(
                matchScore = score,
                matchReasons = listOfNotNull(
                    g1,
                    g2,
                    "تقييم ${String.format("%.1f", rating)} ★"
                ).ifEmpty { listOf("سرد متماسك", "أجواء سينمائية", "تقييم مرتفع") },
                reviewSummary = if (synopsis.isNotBlank()) {
                    "معاينة محلية لـ «$title»: تجربة متوازنة في ${g1 ?: "الدراما"} بتقييم ★ ${String.format("%.1f", rating)}."
                } else {
                    "معاينة محلية مستندة إلى بيانات الكتالوج. فعّل Firebase للتحليل السحابي الحي."
                },
                vibeTag = "معاينة محلية"
            )
        } else {
            AiDetailInsights(
                matchScore = score,
                matchReasons = listOfNotNull(
                    g1,
                    g2,
                    "Rated ${String.format("%.1f", rating)} ★"
                ).ifEmpty { listOf("Rich Mood", "Strong Cast", "Acclaimed") },
                reviewSummary = "Local preview for $title: focused ${g1 ?: "cinematic"} pacing rated ★ ${String.format("%.1f", rating)}.",
                vibeTag = "Local Preview"
            )
        }
    }
}
