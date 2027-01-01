package com.example.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalIsArabic = staticCompositionLocalOf { true }
val LocalIsInPipMode = staticCompositionLocalOf { false }

object CinarStrings {
    @Composable
    fun t(ar: String, en: String): String = if (LocalIsArabic.current) ar else en
}

fun formatTimeMs(ms: Long): String {
    val safe = ms.coerceAtLeast(0L)
    val totalSeconds = safe / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}
