package com.example.core

import java.util.Locale

data class FormattedStreamMetadata(
    val arabicTitle: String,
    val arabicSubtitle: String,
    val debridProvider: String,
    val isDebridCached: Boolean,
    val seeders: Int,
    val sizeLabel: String,
    val sizeBytes: Long,
    val codecTag: String,
    val hdrTag: String,
    val audioTag: String,
    val releaseTag: String,
    val hasArabicTrack: Boolean
)

/**
 * Normalizes raw Stremio / Torrentio / MediaFusion / AIOStreams / Comet / Direct stream metadata
 * into clean, structured Arabic titles and rich technical badges.
 */
object CinarStreamFormatter {
    private val seederRegexes = listOf(
        Regex("""(?:👤|👥|🌱)\s*(\d{1,6})"""),
        Regex("""(?:seeders?|seeds?)\s*[:=]?\s*(\d{1,6})""", RegexOption.IGNORE_CASE),
        Regex("""\bS\s*[:=]\s*(\d{1,6})\b""", RegexOption.IGNORE_CASE)
    )

    private val sizeRegex = Regex("""(\d+(?:[.,]\d+)?)\s*(TB|TiB|GB|GiB|MB|MiB)""", RegexOption.IGNORE_CASE)

    fun parseAndFormat(
        rawName: String,
        rawDesc: String,
        filename: String?,
        addonName: String,
        quality: String,
        format: String,
        isDirect: Boolean,
        isTorrent: Boolean,
        ytId: String?,
        externalUrl: String?
    ): FormattedStreamMetadata {
        val text = listOf(rawName, rawDesc, filename.orEmpty()).filter { it.isNotBlank() }.joinToString("\n")
        val lower = text.lowercase(Locale.ROOT)

        val debridProvider = when {
            lower.contains("rd+") || lower.contains("[rd") || lower.contains("real-debrid") || lower.contains("realdebrid") -> "Real-Debrid"
            lower.contains("tb+") || lower.contains("[tb") || lower.contains("torbox") -> "TorBox"
            lower.contains("ad+") || lower.contains("[ad") || lower.contains("alldebrid") -> "AllDebrid"
            lower.contains("pm+") || lower.contains("[pm") || lower.contains("premiumize") -> "Premiumize"
            lower.contains("dl+") || lower.contains("[dl") || lower.contains("debrid-link") -> "Debrid-Link"
            lower.contains("ed+") || lower.contains("[ed") || lower.contains("easydebrid") -> "EasyDebrid"
            text.contains("⚡") || lower.contains("cached") -> "Debrid"
            else -> ""
        }
        val isDebridCached = debridProvider.isNotEmpty()

        val seeders = seederRegexes.firstNotNullOfOrNull { regex ->
            regex.find(text)?.groupValues?.getOrNull(1)?.toIntOrNull()
        } ?: 0

        val sizeMatch = sizeRegex.find(text)
        val sizeNum = sizeMatch?.groupValues?.getOrNull(1)?.replace(",", ".")?.toDoubleOrNull() ?: 0.0
        val sizeUnit = sizeMatch?.groupValues?.getOrNull(2)?.uppercase(Locale.ROOT).orEmpty()
        val sizeBytes = when (sizeUnit) {
            "TB", "TIB" -> (sizeNum * 1024.0 * 1024.0 * 1024.0 * 1024.0).toLong()
            "GB", "GIB" -> (sizeNum * 1024.0 * 1024.0 * 1024.0).toLong()
            "MB", "MIB" -> (sizeNum * 1024.0 * 1024.0).toLong()
            else -> 0L
        }
        val sizeLabel = if (sizeNum > 0.0) {
            val formatted = if (sizeNum >= 10.0) String.format(Locale.US, "%.1f", sizeNum) else String.format(Locale.US, "%.2f", sizeNum)
            when (sizeUnit) {
                "TB", "TIB" -> "$formatted ت.ب"
                "GB", "GIB" -> "$formatted ج.ب"
                "MB", "MIB" -> "${sizeNum.toInt()} م.ب"
                else -> ""
            }
        } else ""

        val hdrTag = when {
            lower.contains("dolby vision") || lower.contains("dovi") || Regex("""\bdv\b""").containsMatchIn(lower) -> "Dolby Vision"
            lower.contains("hdr10+") -> "HDR10+"
            lower.contains("hdr10") || Regex("""\bhdr\b""").containsMatchIn(lower) -> "HDR"
            else -> ""
        }

        val codecTag = when {
            lower.contains("av1") -> "AV1"
            lower.contains("hevc") || lower.contains("x265") || lower.contains("h265") || lower.contains("h.265") -> "HEVC"
            lower.contains("x264") || lower.contains("h264") || lower.contains("h.264") || lower.contains("avc") -> "H.264"
            else -> ""
        }

        val audioTag = when {
            lower.contains("atmos") -> "Atmos"
            lower.contains("truehd") -> "TrueHD"
            lower.contains("dts-hd") || lower.contains("dts:x") || lower.contains("dts") -> "DTS"
            lower.contains("ddp") || lower.contains("dd+") || lower.contains("eac3") -> "DD+ 5.1"
            lower.contains("5.1") -> "5.1"
            lower.contains("7.1") -> "7.1"
            else -> ""
        }

        val releaseTag = when {
            lower.contains("remux") -> "Remux خام"
            lower.contains("bluray") || lower.contains("blu-ray") || lower.contains("bdrip") -> "BluRay"
            lower.contains("web-dl") || lower.contains("webdl") -> "WEB-DL"
            lower.contains("webrip") -> "WEBRip"
            lower.contains("hdrip") -> "HDRip"
            else -> ""
        }

        val hasArabicTrack = lower.contains("arabic") ||
            lower.contains("عربي") ||
            lower.contains("عربية") ||
            lower.contains("مدبلج") ||
            lower.contains("مترجم") ||
            Regex("""\b(ara|ar)\b""").containsMatchIn(lower) ||
            text.contains("🇸🇦") || text.contains("🇦🇪") || text.contains("🇪🇬")

        val qualityAr = when {
            quality.contains("4K", true) || quality.contains("2160", true) -> "4K فائق الدقة"
            quality.contains("1440", true) -> "2K عالي الدقة"
            quality.contains("1080", true) -> "Full HD 1080p"
            quality.contains("720", true) -> "HD 720p"
            else -> quality
        }

        val arabicTitle = when {
            ytId != null && !isDirect -> "عرض يوتيوب • $quality"
            externalUrl != null && !isDirect -> "رابط بث خارجي • $qualityAr"
            isDebridCached -> buildString {
                append("بث فوري مخزّن • ")
                append(if (quality.contains("4K", true)) "4K" else quality)
                if (hdrTag.isNotEmpty()) append(" $hdrTag")
            }
            isTorrent -> buildString {
                when {
                    seeders >= 60 -> append("تورنت فائق السرعة • ")
                    seeders >= 15 -> append("سيرفر تورنت نشط • ")
                    else -> append("سيرفر تورنت • ")
                }
                append(if (quality.contains("4K", true)) "4K" else quality)
                if (hdrTag.isNotEmpty()) append(" $hdrTag")
            }
            isDirect -> "بث مباشر فائق • $qualityAr"
            else -> "$addonName • $qualityAr"
        }

        val arabicSubtitle = buildList {
            if (debridProvider.isNotEmpty()) add(debridProvider) else add(addonName)
            if (sizeLabel.isNotEmpty()) add(sizeLabel)
            if (isTorrent && seeders > 0) add("$seeders متصل")
            if (releaseTag.isNotEmpty()) add(releaseTag)
            if (codecTag.isNotEmpty()) add(codecTag)
            if (audioTag.isNotEmpty()) add(audioTag)
            if (hasArabicTrack) add("يدعم العربية")
            if (isEmpty()) add(format)
        }.joinToString(" • ")

        return FormattedStreamMetadata(
            arabicTitle = arabicTitle,
            arabicSubtitle = arabicSubtitle,
            debridProvider = debridProvider,
            isDebridCached = isDebridCached,
            seeders = seeders,
            sizeLabel = sizeLabel,
            sizeBytes = sizeBytes,
            codecTag = codecTag,
            hdrTag = hdrTag,
            audioTag = audioTag,
            releaseTag = releaseTag,
            hasArabicTrack = hasArabicTrack
        )
    }
}

fun StreamSource.displayTitle(isArabic: Boolean): String {
    return if (isArabic && arabicTitle.isNotBlank()) arabicTitle else name
}

fun StreamSource.displaySubtitle(isArabic: Boolean): String {
    if (isArabic && arabicSubtitle.isNotBlank()) return arabicSubtitle
    return buildList {
        add(addonName)
        add(quality)
        add(format)
        if (seeders > 0) add("$seeders seeds")
        if (latencyMs > 0) add("${latencyMs}ms")
    }.joinToString(" • ")
}
