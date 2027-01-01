package com.example.ui.screens

import com.example.core.CinarStrings

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AccentSwatch
import com.example.core.ArabicFontChoice
import com.example.core.BackgroundTheme
import com.example.core.DisplaySettings
import com.example.core.MediaItem
import com.example.core.PosterFrameStyle
import com.example.core.PosterSizePreset
import com.example.core.PosterStyleSettings
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarPosterCard
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.cinarPressScale
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary
import com.example.ui.theme.LocalCinarReducedMotion
import com.example.ui.theme.resolveArabicFontFamily

// =========================================================================
// 1. POSTER LAB SCREEN ("مختبر البوسترات" with live preview)
// =========================================================================
@Composable
fun CinarPosterLabScreen(
    settings: PosterStyleSettings,
    previewItems: List<MediaItem>,
    onUpdate: ((PosterStyleSettings) -> PosterStyleSettings) -> Unit,
    onBack: () -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val reducedMotion = LocalCinarReducedMotion.current
    BackHandler(onBack = onBack)

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { StudioTopBar("مختبر البوسترات", "عدّل شكل البوسترات وشاهد النتيجة فوراً", onBack) }

            // Live Preview Strip
            item {
                CinarLuxuryGlassCard(
                    shape = RoundedCornerShape(26.dp),
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "معاينة مباشرة",
                            style = MaterialTheme.typography.labelLarge,
                            color = CinarChampagneGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        var selectedPreviewId by remember { mutableStateOf<String?>(null) }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(settings.spacingDp.dp)
                        ) {
                            items(previewItems.take(5), key = { it.id }) { item ->
                                val isSelected = selectedPreviewId == item.id
                                CinarPosterCard(
                                    item = item,
                                    onClick = { selectedPreviewId = if (isSelected) null else item.id },
                                    overrideStyle = if (isSelected) settings.copy(showRatingsOnPoster = true, showMultiRatings = true) else settings
                                )
                            }
                        }
                    }
                }
            }

            // Frame style selector
            item {
                StudioSectionCard("شكل الإطار") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        PosterFrameStyle.entries.forEach { frame ->
                            val selected = settings.frameStyle == frame
                            val interaction = remember { MutableInteractionSource() }
                            val bg by animateColorAsState(
                                targetValue = if (selected) accentPrimary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                                animationSpec = tween(if (reducedMotion) 80 else 200),
                                label = "frame_bg"
                            )
                            Surface(
                                onClick = { onUpdate { it.copy(frameStyle = frame) } },
                                interactionSource = interaction,
                                shape = RoundedCornerShape(16.dp),
                                color = bg,
                                border = BorderStroke(1.dp, if (selected) accentPrimary else Color.White.copy(alpha = 0.12f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .cinarPressScale(interaction, 0.94f)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                    Text(
                                        frame.labelAr,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Black else FontWeight.Medium,
                                        color = if (selected) accentPrimary else MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Size & sliders
            item {
                StudioSectionCard("الحجم والانحناء والتباعد") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        PosterSizePreset.entries.forEach { sz ->
                            val sel = settings.sizePreset == sz
                            FilterChip(
                                selected = sel,
                                onClick = { onUpdate { it.copy(sizePreset = sz) } },
                                label = { Text(sz.labelAr, maxLines = 1, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                                    selectedLabelColor = MaterialTheme.colorScheme.background,
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                                    labelColor = MaterialTheme.colorScheme.onBackground
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = sel,
                                    borderColor = Color.White.copy(alpha = 0.14f),
                                    selectedBorderColor = accentPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Text("استدارة الزوايا: ${settings.cornerRadiusDp.toInt()}dp", style = MaterialTheme.typography.labelMedium, color = CinarChampagneGold)
                    Slider(
                        value = settings.cornerRadiusDp,
                        onValueChange = { v -> onUpdate { it.copy(cornerRadiusDp = v) } },
                        valueRange = 4f..30f,
                        colors = SliderDefaults.colors(thumbColor = accentPrimary, activeTrackColor = accentSecondary)
                    )
                    Text("المسافة بين البوسترات: ${settings.spacingDp.toInt()}dp", style = MaterialTheme.typography.labelMedium, color = CinarChampagneGold)
                    Slider(
                        value = settings.spacingDp,
                        onValueChange = { v -> onUpdate { it.copy(spacingDp = v) } },
                        valueRange = 4f..24f,
                        colors = SliderDefaults.colors(thumbColor = accentPrimary, activeTrackColor = accentPrimary)
                    )
                }
            }

            // Rating Placement + Per-Source Toggles
            item {
                StudioSectionCard("موضع التقييمات والمصادر المعروضة") {
                    Text("موضع التقييم على البوستر", style = MaterialTheme.typography.labelMedium, color = CinarChampagneGold)
                    val placements = listOf("bottom" to "أسفل البوستر", "top" to "الأعلى", "both" to "الأعلى والأسفل")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        placements.forEach { (key, label) ->
                            val selected = settings.ratingPlacement == key
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdate { it.copy(ratingPlacement = key) } },
                                label = { Text(label, maxLines = 1, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                                    selectedLabelColor = MaterialTheme.colorScheme.background,
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                                    labelColor = MaterialTheme.colorScheme.onBackground
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = Color.White.copy(alpha = 0.14f),
                                    selectedBorderColor = accentPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Text("اختر مصادر التقييم الظاهرة", style = MaterialTheme.typography.labelMedium, color = CinarChampagneGold)
                    val sources = listOf(
                        Triple("IMDb", settings.showImdbRating) { c: PosterStyleSettings, v: Boolean -> c.copy(showImdbRating = v) },
                        Triple("Letterboxd", settings.showLetterboxdRating) { c: PosterStyleSettings, v: Boolean -> c.copy(showLetterboxdRating = v) },
                        Triple("RT النقاد", settings.showRtCriticsRating) { c: PosterStyleSettings, v: Boolean -> c.copy(showRtCriticsRating = v) },
                        Triple("RT الجمهور", settings.showRtAudienceRating) { c: PosterStyleSettings, v: Boolean -> c.copy(showRtAudienceRating = v) },
                        Triple("Metacritic", settings.showMetacriticRating) { c: PosterStyleSettings, v: Boolean -> c.copy(showMetacriticRating = v) },
                        Triple("TMDB", settings.showTmdbRating) { c: PosterStyleSettings, v: Boolean -> c.copy(showTmdbRating = v) },
                        Triple("Trakt", settings.showTraktRating) { c: PosterStyleSettings, v: Boolean -> c.copy(showTraktRating = v) },
                        Triple("MAL (أنمي)", settings.showMalRating) { c: PosterStyleSettings, v: Boolean -> c.copy(showMalRating = v) }
                    )
                    sources.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            pair.forEach { (label, checked, updater) ->
                                Surface(
                                    onClick = { onUpdate { updater(it, !checked) } },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (checked) accentPrimary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                                    border = BorderStroke(1.dp, if (checked) accentPrimary.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.12f)),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            label,
                                            fontSize = 11.5.sp,
                                            fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium,
                                            color = if (checked) accentPrimary else MaterialTheme.colorScheme.onBackground,
                                            maxLines = 1
                                        )
                                        if (checked) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = accentPrimary, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Toggles
            item {
                StudioSectionCard("خيارات العرض والتقييمات") {
                    StudioSwitchRow("عرض أفقي عريض (Landscape)", settings.landscapeMode) { v -> onUpdate { it.copy(landscapeMode = v) } }
                    StudioSwitchRow("إظهار العنوان أسفل البوستر", settings.showTitleUnderPoster) { v -> onUpdate { it.copy(showTitleUnderPoster = v) } }
                    StudioSwitchRow("تفضيل البوسترات العربية من TMDB", settings.preferArabicPosters) { v -> onUpdate { it.copy(preferArabicPosters = v) } }
                    StudioSwitchRow("إظهار التقييم على البوستر", settings.showRatingsOnPoster) { v -> onUpdate { it.copy(showRatingsOnPoster = v) } }
                    StudioSwitchRow("شريط التقييمات المتعددة أسفل البوستر", settings.showMultiRatings) { v -> onUpdate { it.copy(showMultiRatings = v) } }
                    StudioSwitchRow("تلوين الخلفية تلقائياً حسب العمل", settings.dynamicBackdropTint) { v -> onUpdate { it.copy(dynamicBackdropTint = v) } }
                }
            }
        }
    }
}

// =========================================================================
// 2. APPEARANCE & ARABIC FONT STUDIO ("المظهر والخطوط")
// =========================================================================
@Composable
fun CinarAppearanceStudioScreen(
    displaySettings: DisplaySettings,
    onUpdate: ((DisplaySettings) -> DisplaySettings) -> Unit,
    onImportCustomFont: (Uri) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val fontPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImportCustomFont(uri)
    }
    val accentPrimary = Color(displaySettings.accentSwatch.primaryHex)
    val accentSecondary = Color(displaySettings.accentSwatch.secondaryHex)
    val previewHeadingFf = com.example.ui.theme.resolveDisplayFontFamily(displaySettings.fontChoice, displaySettings.customFontPath)
    val previewBodyFf = resolveArabicFontFamily(displaySettings.fontChoice, displaySettings.customFontPath)

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { StudioTopBar("المظهر والخطوط", "باليتات هادئة فاخرة، خلفيات أوبسيديان، وخطوط عربية أصلية", onBack) }

            item(key = "quick_theme_palettes") {
                CinarQuickThemePalettesRow(
                    displaySettings = displaySettings,
                    onUpdate = onUpdate
                )
            }

            // Live Typography & Luxury Palette Preview Stage
            item {
                CinarLuxuryGlassCard(
                    shape = RoundedCornerShape(26.dp),
                    containerColor = Color(displaySettings.backgroundTheme.cardHex),
                    accentPrimary = accentPrimary,
                    accentSecondary = accentSecondary,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(accentSecondary.copy(alpha = 0.22f), Color.Transparent, accentPrimary.copy(alpha = 0.14f))
                                )
                            )
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "معاينة حية للخط والمظهر",
                                fontFamily = previewBodyFf,
                                style = MaterialTheme.typography.labelMedium,
                                color = accentPrimary
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Brush.horizontalGradient(listOf(accentSecondary, accentPrimary)))
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    "CINAR",
                                    color = if (accentPrimary.luminance() > 0.50f) Color(0xFF0A0B0A) else Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp
                                )
                            }
                        }
                        Text(
                            text = "ليلة سينمائية هادئة بذوقك",
                            fontFamily = previewHeadingFf,
                            fontSize = (23f * displaySettings.fontScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = CinarPureWhite
                        )
                        Text(
                            text = "هذا مثال لنص الوصف والترجمة داخل البطاقات لمراجعة وضوح القراءة.",
                            fontFamily = previewBodyFf,
                            fontSize = (12.5f * displaySettings.fontScale).sp,
                            color = CinarPureWhite.copy(alpha = 0.78f),
                            lineHeight = (19f * displaySettings.fontScale).sp
                        )
                        Text(
                            text = "${displaySettings.fontChoice.labelAr} • ${displaySettings.backgroundTheme.labelAr} • ${displaySettings.accentSwatch.labelAr}",
                            fontFamily = previewBodyFf,
                            fontSize = (11.5f * displaySettings.fontScale).sp,
                            color = CinarChampagneGold
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Brush.horizontalGradient(listOf(accentSecondary, accentPrimary.copy(alpha = 0.65f))))
                        )
                        val isDefaultLuxury = displaySettings.backgroundTheme == BackgroundTheme.QUIET_OLIVE_NOIR &&
                            displaySettings.accentSwatch == AccentSwatch.OBSIDIAN_OLIVE_STONE &&
                            displaySettings.fontChoice == ArabicFontChoice.EDITORIAL_PLAYFAIR &&
                            displaySettings.fontScale == 1.0f &&
                            displaySettings.fontWeightBias == 0
                        OutlinedButton(
                            onClick = {
                                onUpdate {
                                    it.copy(
                                        backgroundTheme = BackgroundTheme.QUIET_OLIVE_NOIR,
                                        accentSwatch = AccentSwatch.OBSIDIAN_OLIVE_STONE,
                                        fontChoice = ArabicFontChoice.EDITORIAL_PLAYFAIR,
                                        fontScale = 1.0f,
                                        fontWeightBias = 0,
                                        emojiIconGlowEnabled = true
                                    )
                                }
                            },
                            enabled = !isDefaultLuxury,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, if (isDefaultLuxury) Color.White.copy(alpha = 0.14f) else accentPrimary.copy(alpha = 0.40f)),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Palette, contentDescription = null, tint = if (isDefaultLuxury) CinarChampagneGold.copy(alpha = 0.5f) else CinarPureWhite, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isDefaultLuxury) "الستايل الفاخر الافتراضي مفعّل" else "استعادة الستايل الفاخر (أوبسيديان وزيتي)",
                                color = if (isDefaultLuxury) CinarChampagneGold.copy(alpha = 0.65f) else CinarPureWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Background Theme Cards
            item {
                StudioSectionCard("درجات الأوبسيديان والخلفيات الداكنة") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(BackgroundTheme.entries) { theme ->
                            val selected = displaySettings.backgroundTheme == theme
                            val interaction = remember { MutableInteractionSource() }
                            Surface(
                                onClick = { onUpdate { it.copy(backgroundTheme = theme) } },
                                interactionSource = interaction,
                                shape = RoundedCornerShape(18.dp),
                                color = Color(theme.bgHex),
                                border = BorderStroke(
                                    if (selected) 2.dp else 1.dp,
                                    if (selected) accentPrimary else Color.White.copy(alpha = 0.16f)
                                ),
                                shadowElevation = if (selected) 10.dp else 2.dp,
                                modifier = Modifier
                                    .width(132.dp)
                                    .height(88.dp)
                                    .cinarPressScale(interaction, 0.94f)
                            ) {
                                Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(Color(theme.cardHex))
                                            .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                            .align(Alignment.TopEnd)
                                    )
                                    Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                        Text(theme.labelAr, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        if (selected) Text("مفعّل", fontSize = 10.sp, color = accentPrimary, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Luxury Muted Accent Swatches (layered dual-tone palette cards)
            item {
                StudioSectionCard("باليت التمييز الزيتي والحجر الباهت") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(AccentSwatch.entries) { swatch ->
                            val selected = displaySettings.accentSwatch == swatch
                            val swatchPrimary = Color(swatch.primaryHex)
                            val swatchSecondary = Color(swatch.secondaryHex)
                            val checkTint = if (swatchPrimary.luminance() > 0.45f) Color(0xFF0A0B0A) else Color.White
                            val interaction = remember { MutableInteractionSource() }
                            Surface(
                                onClick = { onUpdate { it.copy(accentSwatch = swatch) } },
                                interactionSource = interaction,
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) swatchPrimary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                                border = BorderStroke(if (selected) 1.6.dp else 1.dp, if (selected) swatchPrimary else Color.White.copy(alpha = 0.12f)),
                                modifier = Modifier
                                    .width(106.dp)
                                    .cinarPressScale(interaction, 0.94f)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(7.dp),
                                    modifier = Modifier.padding(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Brush.linearGradient(listOf(swatchSecondary, swatchPrimary)))
                                            .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = checkTint, modifier = Modifier.size(20.dp))
                                    }
                                    Text(
                                        swatch.labelAr,
                                        fontSize = 10.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) swatchPrimary else Color.White.copy(alpha = 0.80f),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2-Column Interactive Arabic Font Grid + Size/Weight Fine Tuning
            item {
                StudioSectionCard("الخط العربي للتطبيق (معاينة فورية حقيقية)") {
                    val fonts = ArabicFontChoice.entries.filter { it != ArabicFontChoice.CUSTOM }
                    fonts.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            pair.forEach { font ->
                                val selected = displaySettings.fontChoice == font
                                val bodyFf = resolveArabicFontFamily(font)
                                val headFf = com.example.ui.theme.resolveDisplayFontFamily(font)
                                val interaction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = { onUpdate { it.copy(fontChoice = font) } },
                                    interactionSource = interaction,
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (selected) accentPrimary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) accentPrimary else Color.White.copy(alpha = 0.10f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(106.dp)
                                        .cinarPressScale(interaction, 0.96f)
                                ) {
                                    Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                                        if (selected) {
                                            Icon(
                                                Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = accentPrimary,
                                                modifier = Modifier.size(16.dp).align(Alignment.TopEnd)
                                            )
                                        }
                                        Column(
                                            modifier = Modifier.align(Alignment.CenterStart),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                font.sampleAr,
                                                fontFamily = headFf,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onBackground,
                                                maxLines = 2
                                            )
                                            Text(
                                                font.labelAr,
                                                fontFamily = bodyFf,
                                                fontSize = 10.5.sp,
                                                color = if (selected) accentPrimary else CinarChampagneGold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    Text(
                        "حجم الخط العام: ${(displaySettings.fontScale * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = CinarChampagneGold
                    )
                    Slider(
                        value = displaySettings.fontScale,
                        onValueChange = { v -> onUpdate { it.copy(fontScale = v) } },
                        valueRange = 0.85f..1.25f,
                        colors = SliderDefaults.colors(thumbColor = accentPrimary, activeTrackColor = accentSecondary)
                    )

                    Text("وزن وسماكة الخط", style = MaterialTheme.typography.labelMedium, color = CinarChampagneGold)
                    val weights = listOf(0 to "عادي متوازن", 1 to "متوسط واضح", 2 to "ثقيل بارز")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        weights.forEach { (bias, label) ->
                            val selected = displaySettings.fontWeightBias == bias
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdate { it.copy(fontWeightBias = bias) } },
                                label = { Text(label, fontSize = 11.sp, maxLines = 1, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                                    selectedLabelColor = MaterialTheme.colorScheme.background,
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                                    labelColor = MaterialTheme.colorScheme.onBackground
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = Color.White.copy(alpha = 0.14f),
                                    selectedBorderColor = accentPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { fontPicker.launch(arrayOf("font/ttf", "font/otf", "application/octet-stream", "*/*")) },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Icon(Icons.Rounded.FontDownload, contentDescription = null, tint = CinarChampagneGold)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (displaySettings.customFontPath != null) "تغيير ملف الخط المخصص (.ttf / .otf)"
                            else "استيراد خط مخصص من جهازك (.ttf / .otf)",
                            color = CinarChampagneGold
                        )
                    }
                }
            }

            // Display & Motion Toggles
            item {
                StudioSectionCard("تجربة العرض والافتتاحية") {
                    StudioSwitchRow("توهج الإيموجيات والأيقونات (حجري وزيتي باهت)", displaySettings.emojiIconGlowEnabled) { v -> onUpdate { it.copy(emojiIconGlowEnabled = v) } }
                    StudioSwitchRow("إخفاء القصة لحماية الحرق (اضغط للقراءة)", displaySettings.hideSynopsisSpoiler) { v -> onUpdate { it.copy(hideSynopsisSpoiler = v) } }
                    StudioSwitchRow("إظهار الشعار الرسمي فوق البوستر", displaySettings.showTitleLogo) { v -> onUpdate { it.copy(showTitleLogo = v) } }
                    StudioSwitchRow("تشغيل الحركة الافتتاحية لسينار", displaySettings.openingAnimationEnabled) { v -> onUpdate { it.copy(openingAnimationEnabled = v) } }
                }
            }
        }
    }
}

// =========================================================================
// 3. SETUP CODE SCREEN ("رمز الإعداد" - privacy-safe theme & layout sharing)
// =========================================================================
@Composable
fun CinarSetupCodeScreen(
    generatedCode: String,
    onImportCode: (String) -> Unit,
    onBack: () -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    BackHandler(onBack = onBack)
    val clipboard = LocalClipboardManager.current
    var inputCode by remember { mutableStateOf("") }
    var copied by remember { mutableStateOf(false) }

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { StudioTopBar("رمز الإعداد", "شارك مظهرك وترتيب الرئيسية بدون خصوصياتك", onBack) }

            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CinarSuccess.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, CinarSuccess.copy(alpha = 0.42f)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = CinarSuccess)
                        Text(
                            "الرمز يحفظ الألوان، الخط، شكل البوسترات، وترتيب الرئيسية فقط — ولا يتضمن روابط إضافاتك أو مفاتيحك الخاصة أبداً.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            item {
                StudioSectionCard("رمز إعدادك الحالي") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.36f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = generatedCode.take(120) + if (generatedCode.length > 120) "…" else "",
                            fontSize = 11.sp,
                            color = CinarChampagneGold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    CinarGradientButton(
                        text = if (copied) "تم نسخ الرمز ✓" else "نسخ رمز الإعداد",
                        icon = Icons.Rounded.ContentCopy,
                        onClick = {
                            clipboard.setText(AnnotatedString(generatedCode))
                            copied = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                StudioSectionCard("تطبيق رمز إعداد من صديق") {
                    OutlinedTextField(
                        value = inputCode,
                        onValueChange = { inputCode = it },
                        label = { Text("الصق الرمز هنا (CINAR-...)") },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentPrimary,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.22f)
                        ),
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    CinarSetupCodeStatusBadge(inputCode = inputCode)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                val clip = clipboard.getText()?.text.orEmpty().trim()
                                if (clip.isNotBlank()) inputCode = clip
                            },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("لصق")
                        }
                        val validCode = isValidCinarSetupCode(inputCode)
                        Button(
                            onClick = { if (validCode) onImportCode(inputCode.trim()) },
                            enabled = validCode,
                            colors = ButtonDefaults.buttonColors(containerColor = accentSecondary, contentColor = CinarPureWhite),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("setup_code_apply_btn")
                        ) {
                            Text("تطبيق الرمز", color = CinarPureWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// 4. IMPORT & MIGRATION CENTER ("نقل مكتبتك من IMDb / Letterboxd / Stremio")
// =========================================================================
@Composable
fun CinarImportCenterScreen(
    onImportCsvUri: (Uri, String) -> Unit,
    onExportJsonBackup: () -> Unit,
    onImportJsonBackup: (String) -> Unit = {},
    onOpenAddonGuide: () -> Unit,
    onBack: () -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val context = LocalContext.current
    BackHandler(onBack = onBack)
    var activeSource by remember { mutableStateOf("imdb") }
    var importFeedback by remember { mutableStateOf<String?>(null) }
    val csvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImportCsvUri(uri, activeSource)
    }
    val jsonBackupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            }.onSuccess { jsonText ->
                if (!jsonText.isNullOrBlank()) {
                    onImportJsonBackup(jsonText)
                    importFeedback = "جاري استيراد النسخة الاحتياطية..."
                } else {
                    importFeedback = "تعذر قراءة ملف JSON"
                }
            }.onFailure {
                importFeedback = "تعذر فتح ملف النسخة الاحتياطية"
            }
        }
    }

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { StudioTopBar("انقل مكتبتك إلى سينار", "استورد قوائمك من IMDb أو Letterboxd أو نسخة سينار", onBack) }

            item {
                StudioSectionCard("استيراد ملف CSV من IMDb") {
                    Text("صدّر قائمة Watchlist من موقع IMDb كملف CSV، ثم اختره ليُضاف مباشرة إلى مكتبتك.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    CinarGradientButton(
                        text = "اختيار ملف IMDb CSV",
                        icon = Icons.Rounded.UploadFile,
                        onClick = { activeSource = "imdb"; csvLauncher.launch(arrayOf("text/*", "application/octet-stream", "*/*")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                StudioSectionCard("استيراد ملف CSV من Letterboxd") {
                    Text("يدعم ملفات watchlist.csv أو diary.csv المصدّرة من حسابك في Letterboxd.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedButton(
                        onClick = { activeSource = "letterboxd"; csvLauncher.launch(arrayOf("text/*", "application/octet-stream", "*/*")) },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = CinarChampagneGold)
                        Spacer(Modifier.width(8.dp))
                        Text("اختيار ملف Letterboxd CSV", color = CinarChampagneGold, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                StudioSectionCard("نسخ احتياطي واستعادة / ستريميو") {
                    OutlinedButton(
                        onClick = onExportJsonBackup,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("export_json_backup_btn")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("تصدير مكتبة سينار (JSON)")
                    }
                    OutlinedButton(
                        onClick = { jsonBackupLauncher.launch(arrayOf("application/json", "text/*", "*/*")) },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("import_json_backup_btn")
                    ) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = CinarChampagneGold)
                        Spacer(Modifier.width(8.dp))
                        Text("استيراد نسخة احتياطية (JSON)", color = CinarChampagneGold, fontWeight = FontWeight.Bold)
                    }
                    importFeedback?.let { fb ->
                        Text(fb, style = MaterialTheme.typography.labelMedium, color = CinarSuccess)
                    }
                    OutlinedButton(
                        onClick = onOpenAddonGuide,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, accentSecondary.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("تعلم نقل إضافاتك من ستريميو أو نيفيو", color = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }
        }
    }
}

// =========================================================================
// 5. LANGUAGE, REGION & OPTIONAL CUSTOM TMDB KEY
// =========================================================================
@Composable
fun CinarLanguageInfoScreen(
    isArabic: Boolean,
    displaySettings: DisplaySettings,
    hasActiveTmdb: Boolean,
    onSetArabic: (Boolean) -> Unit,
    onUpdateDisplay: ((DisplaySettings) -> DisplaySettings) -> Unit,
    onSaveCustomTmdbKey: (String) -> Unit,
    onBack: () -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    BackHandler(onBack = onBack)
    var keyDraft by remember { mutableStateOf(displaySettings.customTmdbKey) }
    val regions = listOf(
        "SA" to CinarStrings.t("السعودية", "Saudi Arabia"),
        "AE" to CinarStrings.t("الإمارات", "UAE"),
        "EG" to CinarStrings.t("مصر", "Egypt"),
        "KW" to CinarStrings.t("الكويت", "Kuwait"),
        "US" to CinarStrings.t("عالمي", "Global")
    )

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 880.dp),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                StudioTopBar(
                    CinarStrings.t("اللغة والمنطقة و TMDB", "Language, Region & TMDB"),
                    CinarStrings.t("إعدادات المحتوى العربي ومفتاح TMDB الاختياري", "Language preference and optional TMDB key"),
                    onBack
                )
            }

            item {
                StudioSectionCard(CinarStrings.t("لغة الواجهة", "Interface Language")) {
                    StudioSwitchRow(CinarStrings.t("الواجهة العربية (RTL)", "Arabic Interface (RTL)"), isArabic) { onSetArabic(it) }
                }
            }

            item {
                StudioSectionCard(CinarStrings.t("الدولة / المنطقة", "Country / Region")) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(regions) { (code, label) ->
                            val selected = displaySettings.regionCode == code
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdateDisplay { it.copy(regionCode = code) } },
                                label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                                    selectedLabelColor = MaterialTheme.colorScheme.background,
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                                    labelColor = MaterialTheme.colorScheme.onBackground
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = Color.White.copy(alpha = 0.14f),
                                    selectedBorderColor = accentPrimary
                                ),
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }
                }
            }

            item {
                StudioSectionCard(CinarStrings.t("مفتاح TMDB (اختياري للمستخدمين المتقدمين)", "TMDB API Key (Optional)")) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Key, contentDescription = null, tint = if (hasActiveTmdb) CinarSuccess else CinarChampagneGold)
                        CinarMetaPill(
                            if (hasActiveTmdb) CinarStrings.t("متصل بـ TMDB ✓", "TMDB Connected ✓")
                            else CinarStrings.t("يعمل بالوضع الاحتياطي (TVMaze + Jikan)", "Fallback mode (TVMaze + Jikan)"),
                            accent = if (hasActiveTmdb) CinarSuccess else CinarChampagneGold
                        )
                    }
                    Text(
                        text = CinarStrings.t(
                            "عند تركه فارغًا يعمل التطبيق تلقائيًا بمصادر TVMaze و Jikan مع التخزين المؤقت المحلي.",
                            "When empty, the app automatically uses TVMaze & Jikan catalogs with local caching."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = keyDraft,
                        onValueChange = { keyDraft = it },
                        label = { Text(CinarStrings.t("مفتاح TMDB v3 الخاص بك (اختياري)", "Your TMDB v3 key (optional)")) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentPrimary,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.22f)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("tmdb_key_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CinarGradientButton(
                            text = CinarStrings.t("حفظ وتحديث الكتالوج", "Save & Refresh"),
                            icon = Icons.Rounded.CheckCircle,
                            onClick = { onSaveCustomTmdbKey(keyDraft.trim()) },
                            modifier = Modifier.weight(1f).testTag("tmdb_key_save_button")
                        )
                        if (keyDraft.isNotBlank() || displaySettings.customTmdbKey.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    keyDraft = ""
                                    onSaveCustomTmdbKey("")
                                },
                                modifier = Modifier.height(48.dp).testTag("tmdb_key_clear_button")
                            ) {
                                Text(CinarStrings.t("مسح", "Clear"))
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun StudioTopBar(title: String, subtitle: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlassCircleIconButton(Icons.AutoMirrored.Rounded.ArrowBack, CinarStrings.t("رجوع", "Back"), onBack)
        Column {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = CinarChampagneGold)
        }
    }
}

@Composable
private fun StudioSectionCard(title: String, content: @Composable () -> Unit) {
    val accentPrimary = LocalCinarAccentPrimary.current
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        CinarLuxuryGlassCard(
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f),
            modifier = Modifier.fillMaxWidth().widthIn(max = 860.dp).padding(horizontal = 16.dp)
        ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(accentPrimary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = accentPrimary, modifier = Modifier.size(16.dp))
                }
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground)
            }
            content()
        }
    }
    }
}

@Composable
private fun StudioSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
