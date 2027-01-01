package com.example.torrent

import java.util.Locale

/**
 * Pure, testable scheduling and file-selection rules for progressive BitTorrent video streaming.
 */
object TorrentPieceScheduler {

    private val videoExtensions = setOf(
        "mp4", "mkv", "avi", "mov", "webm", "m4v", "ts", "m2ts", "flv", "wmv"
    )
    private val sampleKeywords = listOf("sample", "trailer", "extra", "bonus", "featurette", "rarbg")

    /**
     * Checks whether a filename is a playable video file rather than NFO/text/subtitle/sample.
     */
    fun isVideoFileName(name: String): Boolean {
        val lower = name.lowercase(Locale.US)
        val ext = lower.substringAfterLast('.', "")
        return ext in videoExtensions
    }

    /**
     * Picks the best video file entry from a multi-file torrent:
     * 1) Explicit preferred index if valid and is a video file.
     * 2) Matching season/episode pattern (e.g., S01E02 or 1x02) when requested.
     * 3) Largest non-sample video file.
     */
    fun selectBestVideoFile(
        files: List<TorrentFileEntry>,
        preferredIndex: Int? = null,
        season: Int? = null,
        episode: Int? = null
    ): TorrentFileEntry? {
        val videoFiles = files.filter { it.isVideoFile || isVideoFileName(it.name) }
        if (videoFiles.isEmpty()) return null

        if (preferredIndex != null) {
            videoFiles.firstOrNull { it.index == preferredIndex }?.let { return it }
        }

        if (season != null && episode != null) {
            val sPad = season.toString().padStart(2, '0')
            val ePad = episode.toString().padStart(2, '0')
            val epPatterns = listOf(
                Regex("""(?i)s0?$season[ ._-]*e0?$episode(?:\D|$)"""),
                Regex("""(?i)s${sPad}e${ePad}(?:\D|$)"""),
                Regex("""(?i)(?:\D|^)${season}x0?$episode(?:\D|$)""")
            )
            val matched = videoFiles
                .filter { entry -> epPatterns.any { it.containsMatchIn(entry.relativePath) } }
                .maxByOrNull { it.sizeBytes }
            if (matched != null) return matched
        }

        val nonSamples = videoFiles.filterNot { entry ->
            val lower = entry.name.lowercase(Locale.US)
            entry.sizeBytes < 40L * 1024 * 1024 && sampleKeywords.any { lower.contains(it) }
        }
        return (if (nonSamples.isNotEmpty()) nonSamples else videoFiles).maxByOrNull { it.sizeBytes }
    }

    /**
     * Computes which pieces should receive high/deadline priority around a seek/read byte position.
     * Always prioritizes the opening header pieces + ending tail pieces (needed for MP4 moov / MKV cues)
     * plus a sliding forward read-ahead window.
     */
    fun computePriorityWindow(
        fileFirstPiece: Int,
        fileLastPiece: Int,
        fileOffsetBytes: Long,
        pieceLengthBytes: Long,
        readBytePosition: Long,
        windowPieces: Int = 10,
        headerPieces: Int = 3,
        tailPieces: Int = 2
    ): PiecePriorityPlan {
        val safeFirst = fileFirstPiece.coerceAtLeast(0)
        val safeLast = fileLastPiece.coerceAtLeast(safeFirst)
        val safePieceLen = pieceLengthBytes.coerceAtLeast(1L)
        val safePos = readBytePosition.coerceAtLeast(0L)

        val currentPiece = ((fileOffsetBytes + safePos) / safePieceLen).toInt().coerceIn(safeFirst, safeLast)
        val headerEnd = (safeFirst + headerPieces - 1).coerceAtMost(safeLast)
        val tailStart = (safeLast - tailPieces + 1).coerceAtLeast(safeFirst)
        val windowEnd = (currentPiece + windowPieces - 1).coerceAtMost(safeLast)

        val immediatePieces = LinkedHashSet<Int>()
        for (p in currentPiece..minOf(currentPiece + 3, safeLast)) immediatePieces.add(p)

        val lookaheadPieces = LinkedHashSet<Int>()
        for (p in (currentPiece + 4)..windowEnd) lookaheadPieces.add(p)
        for (p in safeFirst..headerEnd) {
            if (p !in immediatePieces) lookaheadPieces.add(p)
        }
        for (p in tailStart..safeLast) {
            if (p !in immediatePieces) lookaheadPieces.add(p)
        }

        return PiecePriorityPlan(
            currentPiece = currentPiece,
            immediatePieces = immediatePieces.toList(),
            lookaheadPieces = lookaheadPieces.toList(),
            headerRange = safeFirst..headerEnd,
            tailRange = tailStart..safeLast
        )
    }

    /**
     * Evaluates whether enough verified sequential bytes exist before launching Media3 ExoPlayer.
     * Prevents falsely reporting a torrent as playable before actual media bytes are on disk.
     */
    fun isReadyForPlayback(
        fileSizeBytes: Long,
        havePieces: (Int) -> Boolean,
        fileFirstPiece: Int,
        fileLastPiece: Int,
        pieceLengthBytes: Long,
        minimumBytesRequired: Long = 2L * 1024 * 1024
    ): Boolean {
        if (fileSizeBytes <= 0L || fileFirstPiece < 0 || fileLastPiece < fileFirstPiece || pieceLengthBytes <= 0L) return false
        val targetBytes = minOf(minimumBytesRequired, fileSizeBytes)
        val requiredStartPieces = ((targetBytes + pieceLengthBytes - 1L) / pieceLengthBytes).toInt()
            .coerceIn(1, (fileLastPiece - fileFirstPiece + 1))

        for (i in 0 until requiredStartPieces) {
            if (!havePieces(fileFirstPiece + i)) return false
        }
        return true
    }

    /**
     * Extracts a normalized 40-char lowercase hex SHA-1 infohash (or converts 32-char Base32) from a magnet URI.
     */
    fun extractInfoHash(magnetOrHash: String): String? {
        val raw = magnetOrHash.trim()
        if (raw.matches(Regex("^[0-9a-fA-F]{40}$"))) return raw.lowercase(Locale.US)
        val hexMatch = Regex("""(?i)xt=urn:btih:([0-9a-fA-F]{40})""").find(raw)
        if (hexMatch != null) return hexMatch.groupValues[1].lowercase(Locale.US)
        val b32Match = Regex("""(?i)xt=urn:btih:([A-Z2-7]{32})""").find(raw)
        if (b32Match != null) return base32ToHex(b32Match.groupValues[1])
        return null
    }

    private fun base32ToHex(base32: String): String? {
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
        var buffer = 0
        var bitsLeft = 0
        val out = ArrayList<Byte>(20)
        for (ch in base32.uppercase(Locale.US)) {
            val valIdx = alphabet.indexOf(ch)
            if (valIdx < 0) return null
            buffer = (buffer shl 5) or valIdx
            bitsLeft += 5
            if (bitsLeft >= 8) {
                bitsLeft -= 8
                out.add(((buffer shr bitsLeft) and 0xFF).toByte())
            }
        }
        if (out.size != 20) return null
        return out.joinToString("") { "%02x".format(it) }
    }

    /**
     * Formats byte speed into crisp human-readable metric string.
     */
    fun formatSpeed(bytesPerSec: Long): String = when {
        bytesPerSec >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB/s", bytesPerSec / (1024.0 * 1024.0))
        bytesPerSec >= 1024L -> String.format(Locale.US, "%.0f KB/s", bytesPerSec / 1024.0)
        else -> "$bytesPerSec B/s"
    }

    data class PiecePriorityPlan(
        val currentPiece: Int,
        val immediatePieces: List<Int>,
        val lookaheadPieces: List<Int>,
        val headerRange: IntRange,
        val tailRange: IntRange
    )
}
