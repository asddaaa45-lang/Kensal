package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.Coil
import com.example.core.AccentSwatch
import com.example.core.BackgroundTheme
import com.example.core.CinarStrings
import com.example.core.DisplaySettings
import com.example.core.MediaType
import com.example.data.local.LibraryItemEntity
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.cinarIsolateHorizontalScroll
import com.example.ui.components.cinarPressScale
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarDanger
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.CinarWarmStone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

// ---- Pure testable helpers ----

fun isValidCinarSetupCode(raw: String): Boolean {
    val clean = raw.trim()
    return clean.startsWith("CINAR-", ignoreCase = true) && clean.length >= 16
}

fun isValidAddonManifestUrl(raw: String): Boolean {
    val clean = raw.trim().lowercase()
    if (clean.isEmpty()) return false
    val validScheme = clean.startsWith("https://") || clean.startsWith("http://") || clean.startsWith("stremio://")
    return validScheme && (clean.contains("manifest.json") || clean.contains("/"))
}

fun formatBytesReadable(bytes: Long): String {
    val safe = bytes.coerceAtLeast(0L)
    return when {
        safe < 1024L -> "$safe B"
        safe < 1024L * 1024L -> String.format(Locale.US, "%.1f KB", safe / 1024.0)
        safe < 1024L * 1024L * 1024L -> String.format(Locale.US, "%.1f MB", safe / (1024.0 * 1024.0))
        else -> String.format(Locale.US, "%.2f GB", safe / (1024.0 * 1024.0 * 1024.0))
    }
}

fun computeDirectorySizeBytes(dir: File?): Long {
    if (dir == null || !dir.exists()) return 0L
    if (dir.isFile) return dir.length()
    var total = 0L
    val stack = ArrayDeque<File>()
    stack.add(dir)
    while (stack.isNotEmpty()) {
        val current = stack.removeLast()
        val children = runCatching { current.listFiles() }.getOrNull() ?: continue
        for (child in children) {
            if (child.isFile) total += child.length()
            else if (child.isDirectory) stack.add(child)
        }
    }
    return total
}

fun sortLibraryEntities(items: List<LibraryItemEntity>, sortMode: String): List<LibraryItemEntity> {
    return when (sortMode) {
        "title" -> items.sortedBy { it.title.lowercase() }
        "rating" -> items.sortedByDescending { it.rating }
        "personal" -> items.sortedByDescending { it.personalRating ?: 0.0 }
        "year" -> items.sortedByDescending { it.year }
        "oldest" -> items.sortedBy { it.year }
        "shortest" -> items.sortedBy {
            when (it.mediaType) {
                MediaType.MOVIE.name -> 0
                MediaType.ANIME.name -> 1
                else -> 2
            }
        }
        else -> items.sortedByDescending { it.updatedAt }
    }
}

// ---- Reusable Phase F Composables ----

data class CinarPalettePreset(
    val id: String,
    val labelAr: String,
    val labelEn: String,
    val bg: BackgroundTheme,
    val accent: AccentSwatch
)

val cinarQuickPalettePresets = listOf(
    CinarPalettePreset("olive", "زيتي هادئ", "Quiet Olive", BackgroundTheme.QUIET_OLIVE_NOIR, AccentSwatch.OBSIDIAN_OLIVE_STONE),
    CinarPalettePreset("oled", "أسود أوليد", "Pure OLED", BackgroundTheme.MONOCHROME_NOIR, AccentSwatch.MONOCHROME),
    CinarPalettePreset("espresso", "إسبريسو دافئ", "Warm Espresso", BackgroundTheme.CHARCOAL, AccentSwatch.TUNGSTEN),
    CinarPalettePreset("slate", "أردوازي ليلي", "Night Slate", BackgroundTheme.MIDNIGHT_NAVY, AccentSwatch.ICE_BLUE),
    CinarPalettePreset("moss", "غابة داكنة", "Forest Moss", BackgroundTheme.DEEP_EMERALD, AccentSwatch.MINT)
)

@Composable
fun CinarQuickThemePalettesRow(
    displaySettings: DisplaySettings,
    onUpdate: ((DisplaySettings) -> DisplaySettings) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = CinarStrings.t("قوالب ألوان جاهزة بضغطة واحدة", "One-Tap Curated Palettes"),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = CinarPureWhite,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.cinarIsolateHorizontalScroll()
        ) {
            items(cinarQuickPalettePresets, key = { "pal_${it.id}" }) { preset ->
                val active = displaySettings.backgroundTheme == preset.bg &&
                    displaySettings.accentSwatch == preset.accent
                val inter = remember { MutableInteractionSource() }
                Surface(
                    onClick = {
                        onUpdate {
                            it.copy(
                                backgroundTheme = preset.bg,
                                accentSwatch = preset.accent
                            )
                        }
                    },
                    interactionSource = inter,
                    shape = RoundedCornerShape(18.dp),
                    color = Color(preset.bg.cardHex),
                    border = BorderStroke(
                        if (active) 1.6.dp else 1.dp,
                        if (active) CinarChampagneGold else Color.White.copy(alpha = 0.16f)
                    ),
                    modifier = Modifier
                        .height(54.dp)
                        .cinarPressScale(inter, 0.94f)
                        .testTag("appearance_palette_${preset.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(preset.accent.secondaryHex), Color(preset.accent.primaryHex))
                                    )
                                )
                        )
                        Text(
                            text = CinarStrings.t(preset.labelAr, preset.labelEn),
                            color = CinarPureWhite,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (active) FontWeight.Black else FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@OptIn(coil.annotation.ExperimentalCoilApi::class)
@Composable
fun CinarStorageCacheCleanerCard(
    onCleared: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var cacheBytes by remember { mutableLongStateOf(0L) }
    var isCleaning by remember { mutableStateOf(false) }
    var justCleaned by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        cacheBytes = withContext(Dispatchers.IO) {
            val loader = Coil.imageLoader(context)
            val diskCacheSize = loader.diskCache?.size ?: 0L
            val appCacheSize = computeDirectorySizeBytes(context.cacheDir)
            maxOf(diskCacheSize, appCacheSize)
        }
    }

    CinarLuxuryGlassCard(
        shape = RoundedCornerShape(22.dp),
        containerColor = Color(0xFF0E110E),
        accentPrimary = CinarOliveSoft,
        accentSecondary = CinarWarmStone,
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_storage_cache_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Storage,
                    contentDescription = null,
                    tint = CinarChampagneGold,
                    modifier = Modifier.size(22.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = CinarStrings.t("ذاكرة البوسترات والكاش", "Poster & Image Cache"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = CinarPureWhite
                    )
                    Text(
                        text = if (justCleaned) {
                            CinarStrings.t("تم التنظيف بنجاح • ${formatBytesReadable(cacheBytes)}", "Cleaned • ${formatBytesReadable(cacheBytes)}")
                        } else {
                            CinarStrings.t("المستخدم حالياً: ${formatBytesReadable(cacheBytes)}", "Using ${formatBytesReadable(cacheBytes)}")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (justCleaned) CinarSuccess else CinarWarmStone,
                        softWrap = false
                    )
                }
            }
            OutlinedButton(
                onClick = {
                    if (isCleaning) return@OutlinedButton
                    isCleaning = true
                    scope.launch {
                        val remaining = withContext(Dispatchers.IO) {
                            runCatching {
                                val loader = Coil.imageLoader(context)
                                loader.memoryCache?.clear()
                                loader.diskCache?.clear()
                            }
                            runCatching {
                                File(context.cacheDir, "image_cache").deleteRecursively()
                            }
                            computeDirectorySizeBytes(context.cacheDir)
                        }
                        cacheBytes = remaining
                        isCleaning = false
                        justCleaned = true
                        onCleared()
                    }
                },
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.55f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CinarPureWhite),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("settings_clear_cache_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CleaningServices,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isCleaning) CinarStrings.t("جاري...", "Cleaning") else CinarStrings.t("تنظيف", "Clean"),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
fun CinarSetupCodeStatusBadge(inputCode: String) {
    if (inputCode.isBlank()) return
    val valid = isValidCinarSetupCode(inputCode)
    val tint = if (valid) CinarSuccess else CinarDanger
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .padding(top = 2.dp)
            .testTag("setup_code_validation_badge")
    ) {
        Icon(
            imageVector = if (valid) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = if (valid) {
                CinarStrings.t("صيغة الرمز صحيحة وجاهزة للتطبيق", "Valid setup code format — ready to apply")
            } else {
                CinarStrings.t("يجب أن يبدأ الرمز بـ CINAR- وأن يكون مكتملاً", "Code must start with CINAR- and be complete")
            },
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun CinarManifestUrlStatusBadge(manifestUrl: String) {
    if (manifestUrl.isBlank()) return
    val valid = isValidAddonManifestUrl(manifestUrl)
    val tint = if (valid) CinarSuccess else CinarChampagneGold
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.testTag("guide_manifest_status_badge")
    ) {
        Icon(
            imageVector = if (valid) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = if (valid) {
                CinarStrings.t("الرابط يبدو صحيحاً — اضغط فحص الرابط", "Link looks valid — tap Inspect")
            } else {
                CinarStrings.t("تأكد أن الرابط يبدأ بـ https:// أو stremio://", "Ensure the URL starts with https:// or stremio://")
            },
            style = MaterialTheme.typography.labelSmall,
            color = tint
        )
    }
}
