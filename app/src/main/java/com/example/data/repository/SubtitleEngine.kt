package com.example.data.repository

import com.example.core.SubtitleCue
import com.example.core.SubtitleFormat
import com.example.core.SubtitleTrack
import java.nio.charset.Charset
import java.security.MessageDigest
import java.util.Locale

data class SubtitleDiagnosticReport(
    val formatDetected: SubtitleFormat,
    val languageDetected: String,
    val totalCues: Int,
    val overlappingCount: Int,
    val tooShortCount: Int,
    val tooLongCount: Int,
    val qualityScore: Int,
    val summary: String,
    val suggestedOffsetMs: Long
)

/**
 * Independent CINAR Subtitle Engine supporting SRT, VTT, ASS, and SSA.
 * Implements playback-rate-aware lookup with single-stage manual offset (never double-compensated).
 */
class SubtitleEngine {

    fun decodeBytesSmart(bytes: ByteArray): Pair<String, Boolean> {
        val utf8Text = String(bytes, Charsets.UTF_8)
        // Detect BOM or mojibake replacement chars indicating Windows-1256 Arabic / ISO-8859-1
        val replacementCount = utf8Text.count { it == '\uFFFD' }
        return if (replacementCount > 2) {
            val win1256 = try {
                String(bytes, Charset.forName("windows-1256"))
            } catch (_: Exception) {
                utf8Text
            }
            win1256.removePrefix("\uFEFF") to true
        } else {
            utf8Text.removePrefix("\uFEFF") to false
        }
    }

    fun detectFormat(rawContent: String, fileName: String = ""): SubtitleFormat {
        val lower = fileName.lowercase(Locale.ROOT)
        if (lower.endsWith(".vtt") || rawContent.trimStart().startsWith("WEBVTT")) return SubtitleFormat.VTT
        if (lower.endsWith(".ass") || rawContent.contains("[V4+ Styles]", ignoreCase = true)) return SubtitleFormat.ASS
        if (lower.endsWith(".ssa") || rawContent.contains("[V4 Styles]", ignoreCase = true)) return SubtitleFormat.SSA
        return SubtitleFormat.SRT
    }

    fun detectLanguage(cues: List<SubtitleCue>): String {
        val sample = cues.take(40).joinToString(" ") { it.text }
        val arabicChars = sample.count { it in '\u0600'..'\u06FF' }
        val latinChars = sample.count { it in 'a'..'z' || it in 'A'..'Z' }
        val japaneseChars = sample.count { it in '\u3040'..'\u30FF' || it in '\u4E00'..'\u9FFF' }
        return when {
            arabicChars > 10 && arabicChars >= latinChars / 2 -> "ar"
            japaneseChars > 8 -> "ja"
            else -> "en"
        }
    }

    fun fingerprint(rawContent: String): String {
        val normalized = rawContent.trim().take(4096)
        val digest = MessageDigest.getInstance("SHA-256").digest(normalized.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(24)
    }

    fun parse(
        rawContent: String,
        label: String,
        fileName: String = "",
        sourceUrl: String? = null,
        encodingFixed: Boolean = false
    ): SubtitleTrack {
        val clean = rawContent.replace("\r\n", "\n").replace("\r", "\n").removePrefix("\uFEFF")
        val format = detectFormat(clean, fileName)
        val cues = when (format) {
            SubtitleFormat.SRT -> parseSrt(clean)
            SubtitleFormat.VTT -> parseVtt(clean)
            SubtitleFormat.ASS, SubtitleFormat.SSA -> parseAss(clean)
        }.sortedBy { it.startMs }
            .mapIndexed { idx, cue -> cue.copy(index = idx + 1) }

        val report = diagnose(cues, format, detectLanguage(cues))
        return SubtitleTrack(
            id = "sub_${fingerprint(clean).take(10)}",
            label = label,
            language = report.languageDetected,
            format = format,
            cues = cues,
            sourceUrl = sourceUrl,
            fingerprint = fingerprint(clean),
            qualityScore = report.qualityScore,
            encodingFixed = encodingFixed
        )
    }

    private fun parseSrt(content: String): List<SubtitleCue> {
        val cues = mutableListOf<SubtitleCue>()
        val blocks = content.trim().split(Regex("\n{2,}"))
        var counter = 1
        for (block in blocks) {
            val lines = block.lines().map { it.trimEnd() }.filter { it.isNotBlank() }
            if (lines.isEmpty()) continue
            val timeLineIndex = lines.indexOfFirst { it.contains("-->") }
            if (timeLineIndex == -1) continue
            val times = lines[timeLineIndex].split("-->")
            if (times.size != 2) continue
            val start = parseTimestampMs(times[0].trim()) ?: continue
            val end = parseTimestampMs(times[1].trim().split(" ").first()) ?: continue
            val text = lines.drop(timeLineIndex + 1)
                .joinToString("\n")
                .replace(Regex("<[^>]+>"), "")
                .trim()
            if (text.isNotEmpty() && end > start) {
                cues.add(SubtitleCue(counter++, start, end, text))
            }
        }
        return cues
    }

    private fun parseVtt(content: String): List<SubtitleCue> {
        val withoutHeader = content.lines()
            .dropWhile { it.isBlank() || it.startsWith("WEBVTT") || it.startsWith("NOTE") || it.startsWith("Kind:") || it.startsWith("Language:") }
            .joinToString("\n")
        return parseSrt(withoutHeader)
    }

    private fun parseAss(content: String): List<SubtitleCue> {
        val cues = mutableListOf<SubtitleCue>()
        var counter = 1
        var formatColumns = listOf("Layer", "Start", "End", "Style", "Name", "MarginL", "MarginR", "MarginV", "Effect", "Text")
        for (line in content.lines()) {
            val trimmed = line.trim()
            if (trimmed.startsWith("Format:", ignoreCase = true) && trimmed.contains("Start", ignoreCase = true)) {
                formatColumns = trimmed.substringAfter(":").split(",").map { it.trim() }
            } else if (trimmed.startsWith("Dialogue:", ignoreCase = true)) {
                val payload = trimmed.substringAfter(":").trimStart()
                val parts = payload.split(",", limit = formatColumns.size)
                if (parts.size < 3) continue
                val startIdx = formatColumns.indexOfFirst { it.equals("Start", ignoreCase = true) }.coerceAtLeast(1)
                val endIdx = formatColumns.indexOfFirst { it.equals("End", ignoreCase = true) }.coerceAtLeast(2)
                val textIdx = formatColumns.indexOfFirst { it.equals("Text", ignoreCase = true) }.let { if (it >= 0) it else parts.lastIndex }
                val start = parseAssTimeMs(parts.getOrNull(startIdx)?.trim().orEmpty()) ?: continue
                val end = parseAssTimeMs(parts.getOrNull(endIdx)?.trim().orEmpty()) ?: continue
                val rawText = parts.getOrNull(textIdx).orEmpty()
                val cleanText = rawText
                    .replace(Regex("\\{[^}]*\\}"), "")
                    .replace("\\N", "\n")
                    .replace("\\n", "\n")
                    .replace("\\h", " ")
                    .trim()
                if (cleanText.isNotEmpty() && end > start) {
                    cues.add(SubtitleCue(counter++, start, end, cleanText))
                }
            }
        }
        return cues
    }

    private fun parseTimestampMs(raw: String): Long? {
        val normalized = raw.replace(",", ".")
        val parts = normalized.split(":")
        return try {
            when (parts.size) {
                3 -> {
                    val h = parts[0].toLong()
                    val m = parts[1].toLong()
                    val sParts = parts[2].split(".")
                    val s = sParts[0].toLong()
                    val ms = sParts.getOrNull(1)?.padEnd(3, '0')?.take(3)?.toLong() ?: 0L
                    h * 3_600_000L + m * 60_000L + s * 1_000L + ms
                }
                2 -> {
                    val m = parts[0].toLong()
                    val sParts = parts[1].split(".")
                    val s = sParts[0].toLong()
                    val ms = sParts.getOrNull(1)?.padEnd(3, '0')?.take(3)?.toLong() ?: 0L
                    m * 60_000L + s * 1_000L + ms
                }
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseAssTimeMs(raw: String): Long? {
        val parts = raw.split(":")
        if (parts.size != 3) return null
        return try {
            val h = parts[0].toLong()
            val m = parts[1].toLong()
            val sParts = parts[2].split(".")
            val s = sParts[0].toLong()
            val cs = sParts.getOrNull(1)?.padEnd(2, '0')?.take(2)?.toLong() ?: 0L
            h * 3_600_000L + m * 60_000L + s * 1_000L + cs * 10L
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Single-stage timing lookup: ExoPlayer already scales playerPositionMs by playbackSpeed,
     * so we ONLY apply the user's explicit media-time offsetMs (no double compensation!).
     */
    fun findActiveCue(track: SubtitleTrack?, playerPositionMs: Long, offsetMs: Long): SubtitleCue? {
        if (track == null || track.cues.isEmpty()) return null
        val effectiveMediaTimeMs = (playerPositionMs - offsetMs).coerceAtLeast(0L)
        return track.cues.firstOrNull { effectiveMediaTimeMs in it.startMs..it.endMs }
    }

    /**
     * Cleans subtitle display text according to user preferences:
     * - Strips SDH sound descriptions like [موسيقى], (صراخ), ♪...♪
     * - Fixes Arabic RTL trailing punctuation jumping to the wrong side by appending Unicode RLM (\u200F).
     */
    fun formatCueText(
        rawText: String,
        fixArabicPunctuation: Boolean = true,
        stripSoundDescriptions: Boolean = false
    ): String {
        var text = rawText
        if (stripSoundDescriptions) {
            text = text
                .replace(Regex("\\[[^\\]]{1,40}\\]"), "")
                .replace(Regex("\\([^)]{1,40}\\)"), "")
                .replace(Regex("♪[^♪]*♪"), "")
                .lines()
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .joinToString("\n")
        }
        if (fixArabicPunctuation && text.any { it in '\u0600'..'\u06FF' }) {
            text = text.lines().joinToString("\n") { line ->
                val trimmed = line.trim()
                if (trimmed.isNotEmpty() && trimmed.last() in listOf('.', '!', '?', '؟', '،', ':', '…')) {
                    "\u200F$trimmed\u200F"
                } else {
                    "\u200F$trimmed"
                }
            }
        }
        return text.trim()
    }

    fun convertToSrt(cues: List<SubtitleCue>): String = buildString {
        cues.forEachIndexed { idx, cue ->
            appendLine(idx + 1)
            append(formatSrtTime(cue.startMs))
            append(" --> ")
            appendLine(formatSrtTime(cue.endMs))
            appendLine(cue.text)
            appendLine()
        }
    }

    fun convertToVtt(cues: List<SubtitleCue>): String = buildString {
        appendLine("WEBVTT")
        appendLine()
        cues.forEach { cue ->
            append(formatVttTime(cue.startMs))
            append(" --> ")
            appendLine(formatVttTime(cue.endMs))
            appendLine(cue.text)
            appendLine()
        }
    }

    private fun formatSrtTime(ms: Long): String {
        val safe = ms.coerceAtLeast(0L)
        val h = safe / 3_600_000L
        val m = (safe % 3_600_000L) / 60_000L
        val s = (safe % 60_000L) / 1_000L
        val millis = safe % 1_000L
        return String.format(Locale.US, "%02d:%02d:%02d,%03d", h, m, s, millis)
    }

    private fun formatVttTime(ms: Long): String = formatSrtTime(ms).replace(",", ".")

    fun diagnose(cues: List<SubtitleCue>, format: SubtitleFormat, language: String): SubtitleDiagnosticReport {
        var overlaps = 0
        var tooShort = 0
        var tooLong = 0
        for (i in cues.indices) {
            val cue = cues[i]
            val dur = cue.endMs - cue.startMs
            if (dur < 600L) tooShort++
            if (dur > 9_000L) tooLong++
            if (i > 0 && cue.startMs < cues[i - 1].endMs) overlaps++
        }
        val penalty = (overlaps * 4 + tooShort * 2 + tooLong * 2).coerceAtMost(60)
        val score = (100 - penalty).coerceIn(25, 100)
        val suggestedOffset = when {
            cues.isEmpty() -> 0L
            cues.first().startMs > 180_000L -> -5000L
            else -> 0L
        }
        val summary = if (overlaps == 0 && tooShort == 0) {
            "Clean timing & structure ($format, ${cues.size} lines)"
        } else {
            "Detected $overlaps overlaps, $tooShort short cues, $tooLong long cues"
        }
        return SubtitleDiagnosticReport(
            formatDetected = format,
            languageDetected = language,
            totalCues = cues.size,
            overlappingCount = overlaps,
            tooShortCount = tooShort,
            tooLongCount = tooLong,
            qualityScore = score,
            summary = summary,
            suggestedOffsetMs = suggestedOffset
        )
    }

    fun builtInDemoTracks(mediaTitle: String): List<SubtitleTrack> {
        val arabicSrt = """
            1
            00:00:01,000 --> 00:00:06,500
            مرحباً بك في مشغل CINAR السينمائي
            تجربة عرض فائقة الدقة مع مزامنة ذكية للترجمة

            2
            00:00:07,000 --> 00:00:13,500
            تشاهد الآن: $mediaTitle
            يمكنك تعديل حجم الخط والموضع والتوقيت من استوديو الترجمة

            3
            00:00:14,500 --> 00:00:21,000
            جرّب وضع الترجمة المزدوجة أو ميزة تكرار المقطع A-B
            واستمتع بإضاءة Ambient السينمائية التفاعلية

            4
            00:00:22,500 --> 00:00:30,000
            يمكنك أيضاً تحميل ملفات SRT و VTT و ASS و SSA الخارجية
            مع إصلاح تلقائي للترميز العربي وحفظ ملفات المزامنة
        """.trimIndent()

        val englishVtt = """
            WEBVTT

            00:00:01.000 --> 00:00:06.500
            Welcome to CINAR Cinematic Player
            Ultra-crisp playback with intelligent subtitle sync

            00:00:07.000 --> 00:00:13.500
            Now Playing: $mediaTitle
            Customize font size, safe area, and offset in Subtitle Studio

            00:00:14.500 --> 00:00:21.000
            Try Dual Subtitles or A-B Loop controls anytime
            Enjoy dynamic cinema ambient lighting around the viewport

            00:00:22.500 --> 00:00:30.000
            Load external SRT, VTT, ASS, or SSA subtitle files
            Automatic encoding repair and per-file sync memory enabled
        """.trimIndent()

        return listOf(
            parse(arabicSrt, label = "العربية — CINAR Studio (SRT)", fileName = "cinar_ar.srt"),
            parse(englishVtt, label = "English — CINAR Studio (VTT)", fileName = "cinar_en.vtt")
        )
    }
}
