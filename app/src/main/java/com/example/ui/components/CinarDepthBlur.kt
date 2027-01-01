package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import com.example.core.MediaItem
import com.example.core.TmdbImageOptimizer
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlin.math.abs

/**
 * Pure math helper: computes a smooth [0f..1f] exit blur factor for a vertically scrolling list item
 * that is leaving the top viewport edge, so the previous list softly blurs while scrolling into the next.
 */
fun computeSectionExitFactor(itemOffsetPx: Int, itemSizePx: Int): Float {
    if (itemOffsetPx >= 0 || itemSizePx <= 0) return 0f
    return (abs(itemOffsetPx).toFloat() / itemSizePx.toFloat()).coerceIn(0f, 1f)
}

/**
 * Dynamic GPU depth blur & parallax fade for `HorizontalPager` tab transitions.
 * Uses native Android 12+ (`API 31+`) `RenderEffect` blur with zero-allocation fallback on older devices.
 */
fun Modifier.cinarTabDepthBlur(
    absOffsetProvider: () -> Float,
    reducedMotion: Boolean,
    maxBlurPx: Float = 18f
): Modifier = this.graphicsLayer {
    if (reducedMotion) return@graphicsLayer
    val offset = absOffsetProvider().coerceIn(0f, 1f)
    val curved = offset * offset * (3f - 2f * offset) // smoothstep
    val depthScale = 1f - 0.032f * curved
    scaleX = depthScale
    scaleY = depthScale
    alpha = (1f - 0.24f * curved).coerceIn(0.76f, 1f)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && curved > 0.025f) {
        val radius = (maxBlurPx * curved).coerceAtLeast(0.5f)
        renderEffect = BlurEffect(radius, radius, TileMode.Decal)
    } else {
        renderEffect = null
    }
}

/**
 * Softly blurs and recedes a `LazyColumn` list section as it scrolls upward behind the next list.
 * Runs inside `graphicsLayer` so layout/recomposition stays silky at 60–120fps.
 */
fun Modifier.cinarOutgoingSectionBlur(
    listState: LazyListState,
    itemKey: Any,
    reducedMotion: Boolean,
    maxBlurPx: Float = 12f
): Modifier = this.graphicsLayer {
    if (reducedMotion) return@graphicsLayer
    val info = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == itemKey }
    val exit = if (info != null) computeSectionExitFactor(info.offset, info.size) else 0f
    // Delay blur slightly so the top 15% of a section stays crisp as you begin scrolling past it
    val eased = ((exit - 0.14f) / 0.86f).coerceIn(0f, 1f)
    val smooth = eased * eased
    val depthScale = 1f - 0.035f * smooth
    scaleX = depthScale
    scaleY = depthScale
    alpha = (1f - 0.34f * smooth).coerceIn(0.66f, 1f)
    translationY = smooth * 18f
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && smooth > 0.04f) {
        val radius = (maxBlurPx * smooth).coerceAtLeast(0.5f)
        renderEffect = BlurEffect(radius, radius, TileMode.Decal)
    } else {
        renderEffect = null
    }
}

/**
 * Automatically prefetches upcoming poster images into Coil's memory/disk cache as the user scrolls a `LazyRow`,
 * eliminating visible loading blanks during rapid horizontal flings.
 */
@Composable
fun CinarPosterPrefetchEffect(
    listState: LazyListState,
    items: List<MediaItem>,
    lookAheadCount: Int = 6,
    isBackdrop: Boolean = false
) {
    LaunchedEffect(listState, items) {
        if (items.isEmpty()) return@LaunchedEffect
        snapshotFlow {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible
        }
            .map { lastIdx ->
                val start = (lastIdx + 1).coerceAtLeast(0)
                val end = (start + lookAheadCount).coerceAtMost(items.size)
                start to end
            }
            .distinctUntilChanged()
            .collect { (start, end) ->
                if (start < end) {
                    val urls = items.subList(start, end).mapNotNull {
                        if (isBackdrop) it.backdropUrl ?: it.posterUrl else it.posterUrl
                    }
                    if (urls.isNotEmpty()) {
                        TmdbImageOptimizer.preloadPosters(
                            urls = urls,
                            targetWidthPx = if (isBackdrop) 720 else 342,
                            isBackdrop = isBackdrop
                        )
                    }
                }
            }
    }
}
