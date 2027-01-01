package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CinarStrings
import com.example.core.MediaItem
import com.example.data.local.AddonEntity
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.cinarPressScale
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone

private val adultAgeRatings = setOf("R", "NC-17", "TV-MA", "18+", "18", "X", "AO", "ADULT", "MA")

fun isSafeForKidsProfile(item: MediaItem): Boolean {
    val normRating = item.ageRating.trim().uppercase()
    if (normRating in adultAgeRatings) return false
    if (normRating.contains("18") || normRating.contains("TV-MA")) return false
    val blockedGenres = setOf("adult", "erotic", "ecchi", "hentai")
    if (item.genres.any { g -> blockedGenres.any { b -> g.contains(b, ignoreCase = true) } }) return false
    return true
}

fun verifyProfilePin(expectedPin: String, enteredPin: String): Boolean {
    val cleanExpected = expectedPin.trim()
    if (cleanExpected.isEmpty()) return true
    return cleanExpected == enteredPin.trim()
}

data class AddonHealthReport(
    val totalCount: Int,
    val activeCount: Int,
    val disabledCount: Int,
    val duplicateIds: List<String>,
    val avgLatencyMs: Int
)

fun analyzeAddonsHealth(addons: List<AddonEntity>): AddonHealthReport {
    val seenUrls = mutableSetOf<String>()
    val duplicates = mutableListOf<String>()
    addons.forEach { addon ->
        val norm = addon.manifestUrl.trim().lowercase().trimEnd('/')
        if (norm.isNotEmpty() && !seenUrls.add(norm)) {
            duplicates += addon.id
        }
    }
    val pings = addons.map { it.latencyMs }.filter { it > 0 }
    return AddonHealthReport(
        totalCount = addons.size,
        activeCount = addons.count { it.enabled },
        disabledCount = addons.count { !it.enabled },
        duplicateIds = duplicates,
        avgLatencyMs = if (pings.isEmpty()) 0 else pings.average().toInt()
    )
}

@Composable
fun CinarSettingsSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                CinarStrings.t("ابحث في الإعدادات (ترجمة، تورنت، مظهر، حسابات...)", "Search settings (subtitles, torrent, theme...)"),
                color = CinarWarmStone,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = { Icon(Icons.Rounded.Search, null, tint = CinarOliveSoft) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Rounded.Close, contentDescription = CinarStrings.t("مسح", "Clear"), tint = CinarPureWhite)
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(22.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CinarOliveSoft,
            unfocusedBorderColor = CinarWarmStone.copy(alpha = 0.25f),
            focusedContainerColor = Color(0xFF0E120E),
            unfocusedContainerColor = Color(0xFF0A0D0A),
            focusedTextColor = CinarPureWhite,
            unfocusedTextColor = CinarPureWhite
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_search_input")
    )
}

enum class CinarPerformanceMode(val labelAr: String, val labelEn: String) {
    CINEMA("سينمائي فائق", "Cinema Ultra"),
    BALANCED("متوازن وسلس", "Balanced"),
    SAVER("توفير البيانات", "Data Saver")
}

@Composable
fun CinarPerformanceProfilesCard(
    activeMode: CinarPerformanceMode,
    onSelectMode: (CinarPerformanceMode) -> Unit,
    modifier: Modifier = Modifier
) {
    CinarLuxuryGlassCard(
        shape = RoundedCornerShape(22.dp),
        containerColor = Color(0xFF0B0E0B),
        accentPrimary = CinarOliveSoft,
        accentSecondary = CinarChampagneGold,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = CinarStrings.t("وضع الأداء والبث السريع", "One-Tap Performance Mode"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Black,
                color = CinarPureWhite
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    CinarPerformanceMode.CINEMA to Icons.Rounded.MovieFilter,
                    CinarPerformanceMode.BALANCED to Icons.Rounded.Speed,
                    CinarPerformanceMode.SAVER to Icons.Rounded.BatterySaver
                ).forEach { (mode, icon) ->
                    val selected = activeMode == mode
                    val inter = remember { MutableInteractionSource() }
                    Surface(
                        onClick = { onSelectMode(mode) },
                        interactionSource = inter,
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) CinarOliveDeep.copy(alpha = 0.85f) else Color(0xFF121612),
                        border = BorderStroke(
                            if (selected) 1.2.dp else 0.8.dp,
                            if (selected) CinarChampagneGold.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.14f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .cinarPressScale(inter, 0.95f)
                            .testTag("settings_perf_${mode.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) CinarChampagneGold else CinarWarmStone,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = CinarStrings.t(mode.labelAr, mode.labelEn),
                                fontSize = 10.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) CinarPureWhite else CinarWarmStone,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CinarAddonDuplicatesBanner(
    duplicateCount: Int,
    onRemoveDuplicates: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (duplicateCount <= 0) return
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF1D170E),
        border = BorderStroke(1.dp, CinarChampagneGold.copy(alpha = 0.52f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("addon_duplicates_banner")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.WarningAmber, null, tint = CinarChampagneGold, modifier = Modifier.size(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = CinarStrings.t("تم اكتشاف $duplicateCount إضافة مكررة", "$duplicateCount duplicate addon(s) found"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = CinarPureWhite
                )
                Text(
                    text = CinarStrings.t("إزالتها تسرّع جلب المصادر وتقلل التكرار", "Removing them speeds up source discovery"),
                    style = MaterialTheme.typography.labelSmall,
                    color = CinarWarmStone
                )
            }
            Surface(
                onClick = onRemoveDuplicates,
                shape = RoundedCornerShape(50),
                color = CinarChampagneGold,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("addon_clean_duplicates_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.DeleteSweep, null, tint = Color(0xFF0A0B0A), modifier = Modifier.size(16.dp))
                    Text(
                        text = CinarStrings.t("تنظيف", "Clean"),
                        color = Color(0xFF0A0B0A),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        softWrap = false
                    )
                }
            }
        }
    }
}
