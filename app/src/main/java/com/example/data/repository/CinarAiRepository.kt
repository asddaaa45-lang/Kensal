package com.example.data.repository

import android.util.Log
import com.example.core.MediaItem
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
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

private const val TAG = "CinarAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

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
    val timestamp: Long = System.currentTimeMillis()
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
            "أنت مساعد سينار (CINAR AI)، صديق ذكي وودود يحب الأفلام والمسلسلات والأنمي. " +
                "قواعدك الأساسية:\n" +
                "1. أجب بنفس لغة المستخدم (عربي أو إنجليزي) بأسلوب بسيط، دافئ، ومباشر بدون تعقيد أو حشو.\n" +
                "2. اجعل ردك قصيراً ومريحاً للعين (فقرة خفيفة أو نقاط مرتبة بسيطة).\n" +
                "3. بدون أي حرق للأحداث نهائياً.\n" +
                "4. عندما تقترح أفلاماً أو مسلسلات أو أنمي، اكتب اسم كل عمل الإنجليزي الرسمي بين أقواس مربعة مزدوجة في آخر السطر مثل: [[Inception]] أو [[Breaking Bad]] أو [[Attack on Titan]] حتى يعرض التطبيق صورته وبوستره تلقائياً للمستخدم!"
        )
    }

    /**
     * Extracts clean English/official media titles enclosed in [[Title]] markers.
     */
    fun extractSuggestedTitles(raw: String): Pair<String, List<String>> {
        val regex = Regex("\\[\\[([^\\]]{2,70})\\]\\]")
        val titles = regex.findAll(raw)
            .map { it.groupValues[1].trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(5)
            .toList()
        val cleaned = raw.replace(regex) { it.groupValues[1].trim() }.trim()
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

    private val primaryModel by lazy {
        buildTextModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        buildTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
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

    private val primaryBlindModel by lazy { buildSchemaModel("gemini-4-hydrogen", ThinkingLevel.LOW, blindPickSchema) }
    private val fallbackBlindModel by lazy { buildSchemaModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, blindPickSchema) }

    private val detailInsightsSchema = Schema.obj(
        properties = mapOf(
            "matchScore" to Schema.integer(description = "Compatibility score between 60 and 99"),
            "matchReasons" to Schema.array(Schema.string(), description = "Exactly 3 short trait pills (2-3 words each)"),
            "reviewSummary" to Schema.string(description = "2-3 sentence spoiler-free review consensus & tone summary"),
            "vibeTag" to Schema.string(description = "Short 2-word mood/vibe label")
        )
    )

    private val primaryQuizModel by lazy { buildSchemaModel("gemini-4-hydrogen", ThinkingLevel.LOW, quizSchema) }
    private val fallbackQuizModel by lazy { buildSchemaModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, quizSchema) }

    private val primaryDetailInsightsModel by lazy { buildSchemaModel("gemini-4-hydrogen", ThinkingLevel.LOW, detailInsightsSchema) }
    private val fallbackDetailInsightsModel by lazy { buildSchemaModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, detailInsightsSchema) }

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
        primary: GenerativeModel = primaryModel,
        fallback: GenerativeModel = fallbackModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; failing over to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun streamPrompt(prompt: String): Flow<String> = flow {
        val full = StringBuilder()
        runWithFallback { model ->
            full.clear()
            model.generateContentStream(prompt).collect { chunk ->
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

    suspend fun generateBlindPick(moodOrTaste: String, isArabic: Boolean): Result<AiBlindPick> = runCatching {
        val langHint = if (isArabic) "Write all clues, atmosphere, and whyMatch in Arabic." else "Write in English."
        val jsonStr = runWithFallback(primaryBlindModel, fallbackBlindModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(
                "Choose ONE acclaimed real movie, series, or anime matching: $moodOrTaste. " +
                    "Do NOT reveal the title inside the clues! $langHint"
            ).collect { chunk -> buf.append(chunk.text.orEmpty()) }
            buf.toString()
        }
        val json = JSONObject(jsonStr)
        AiBlindPick(
            title = json.getString("title"),
            year = json.optInt("year", 2020),
            genre = json.optString("genre", "Drama"),
            clueOne = json.getString("clueOne"),
            clueTwo = json.getString("clueTwo"),
            clueThree = json.getString("clueThree"),
            atmosphere = json.optString("atmosphere", "Cinematic"),
            whyMatch = json.optString("whyMatch", "")
        )
    }.onFailure { if (it is CancellationException) throw it }

    suspend fun generateQuizQuestion(topic: String, isArabic: Boolean): Result<AiQuizQuestion> = runCatching {
        val langHint = if (isArabic) "Write the question, options, and explanation in Arabic." else "Write in English."
        val jsonStr = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(
                "Create one engaging, accurate trivia question about $topic with exactly 4 options. $langHint"
            ).collect { chunk -> buf.append(chunk.text.orEmpty()) }
            buf.toString()
        }
        val json = JSONObject(jsonStr)
        val optsArr = json.getJSONArray("options")
        val options = (0 until optsArr.length()).map { optsArr.getString(it) }
        AiQuizQuestion(
            question = json.getString("question"),
            options = options,
            correctIndex = json.optInt("correctIndex", 0).coerceIn(0, (options.size - 1).coerceAtLeast(0)),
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
        val langHint = if (isArabic) {
            "اكتب matchReasons و reviewSummary و vibeTag بعربية بسيطة وجميلة وواضحة ومختصرة."
        } else {
            "Write matchReasons, reviewSummary, and vibeTag in crisp, simple English."
        }
        val prompt = buildString {
            appendLine("Analyze this title for a CINAR viewer:")
            appendLine("Title: $title | Genres: ${genres.joinToString(", ")} | Rating: $rating")
            appendLine("Synopsis: ${synopsis.take(400)}")
            if (tasteContext.isNotBlank()) appendLine("Viewer taste & favorite genres/titles: $tasteContext")
            if (reviewsSample.isNotBlank()) appendLine("Community reviews sample: $reviewsSample")
            appendLine("Return a realistic matchScore (60-99), exactly 3 short matchReasons pills (2 words each), a simple friendly spoiler-free reviewSummary (1-2 short sentences), and a short vibeTag. $langHint")
        }
        val jsonStr = runWithFallback(primaryDetailInsightsModel, fallbackDetailInsightsModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk -> buf.append(chunk.text.orEmpty()) }
            buf.toString()
        }
        val json = JSONObject(jsonStr)
        val reasonsArr = json.optJSONArray("matchReasons")
        val reasons = if (reasonsArr != null) {
            (0 until reasonsArr.length()).map { reasonsArr.getString(it) }.take(3)
        } else emptyList()
        AiDetailInsights(
            matchScore = json.optInt("matchScore", 84).coerceIn(55, 99),
            matchReasons = reasons.ifEmpty {
                if (isArabic) listOf("سرد متماسك", "أجواء سينمائية", "شخصيات عميقة")
                else listOf("Tight Storytelling", "Rich Atmosphere", "Deep Characters")
            },
            reviewSummary = json.optString("reviewSummary", ""),
            vibeTag = json.optString("vibeTag", if (isArabic) "سينمائي مشوّق" else "Cinematic")
        )
    }.onFailure { if (it is CancellationException) throw it }
}
