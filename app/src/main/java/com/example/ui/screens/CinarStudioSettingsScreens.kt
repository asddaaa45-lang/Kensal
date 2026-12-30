package com.example.ui.screens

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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalClipboardManager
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
import com.example.ui.theme.CinarBrightGold
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarCrimson
import com.example.ui.theme.CinarRoyalGold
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
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(settings.spacingDp.dp)
                        ) {
                            items(previewItems.take(5), key = { it.id }) { item ->
                                CinarPosterCard(
                                    item = item,
                                    onClick = {},
                                    overrideStyle = settings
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
                                label = { Text(sz.labelAr) },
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

            // Toggles
            item {
                StudioSectionCard("خيارات العرض والتقييمات") {
                    StudioSwitchRow("عرض أفقي عريض (Landscape)", settings.landscapeMode) { v -> onUpdate { it.copy(landscapeMode = v) } }
                    StudioSwitchRow("إظهار العنوان أسفل البوستر", settings.showTitleUnderPoster) { v -> onUpdate { it.copy(showTitleUnderPoster = v) } }
                    StudioSwitchRow("تفضيل البوسترات العربية من TMDB", settings.preferArabicPosters) { v -> onUpdate { it.copy(preferArabicPosters = v) } }
                    StudioSwitchRow("إظهار التقييم على البوستر", settings.showRatingsOnPoster) { v -> onUpdate { it.copy(showRatingsOnPoster = v) } }
                    StudioSwitchRow("تقييمات متعددة (IMDb / RT / LB / MC)", settings.showMultiRatings) { v -> onUpdate { it.copy(showMultiRatings = v) } }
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

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { StudioTopBar("المظهر والخطوط", "باليتات فاخرة حصرية، خلفيات مخملية، والخط العربي", onBack) }

            item {
                CinarLuxuryGlassCard(
                    shape = RoundedCornerShape(24.dp),
                    containerColor = Color(displaySettings.backgroundTheme.cardHex),
                    accentPrimary = accentPrimary,
                    accentSecondary = accentSecondary,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(accentSecondary.copy(alpha = 0.24f), Color.Transparent, accentPrimary.copy(alpha = 0.20f))
                                )
                            )
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "معاينة الباليت الفاخر",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Text(
                                "${displaySettings.backgroundTheme.labelAr} • ${displaySettings.accentSwatch.labelAr}",
                                style = MaterialTheme.typography.labelSmall,
                                color = accentPrimary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Brush.horizontalGradient(listOf(accentSecondary, accentPrimary)))
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                "CINAR",
                                color = if (accentPrimary.luminance() > 0.50f) Color(0xFF140C02) else Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // Background Theme Cards
            item {
                StudioSectionCard("لون الخلفية الفاخرة") {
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
                                    if (selected) accentPrimary else Color.White.copy(alpha = 0.18f)
                                ),
                                shadowElevation = if (selected) 10.dp else 2.dp,
                                modifier = Modifier
                                    .width(126.dp)
                                    .height(88.dp)
                                    .cinarPressScale(interaction, 0.94f)
                            ) {
                                Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(Color(theme.cardHex))
                                            .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                                            .align(Alignment.TopEnd)
                                    )
                                    Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                        Text(theme.labelAr, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        if (selected) Text("مفعّل", fontSize = 10.sp, color = accentPrimary, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Luxury Jewel Accent Swatches
            item {
                StudioSectionCard("باليت التمييز والإضاءة الفاخرة") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(AccentSwatch.entries) { swatch ->
                            val selected = displaySettings.accentSwatch == swatch
                            val swatchPrimary = Color(swatch.primaryHex)
                            val swatchSecondary = Color(swatch.secondaryHex)
                            val checkTint = if (swatchPrimary.luminance() > 0.45f) Color(0xFF140C00) else Color.White
                            val interaction = remember { MutableInteractionSource() }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .cinarPressScale(interaction, 0.92f)
                                    .clickable(interactionSource = interaction, indication = LocalIndication.current) {
                                        onUpdate { it.copy(accentSwatch = swatch) }
                                    }
                                    .padding(horizontal = 2.dp, vertical = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(swatchPrimary, swatchSecondary)))
                                        .border(if (selected) 3.dp else 1.dp, if (selected) Color.White else Color.White.copy(alpha = 0.24f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = checkTint, modifier = Modifier.size(22.dp))
                                }
                                Text(
                                    swatch.labelAr,
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) swatchPrimary else Color.White.copy(alpha = 0.74f)
                                )
                            }
                        }
                    }
                }
            }

            // Arabic Font Cards + Custom Font Picker
            item {
                StudioSectionCard("الخط العربي للتطبيق") {
                    ArabicFontChoice.entries.filter { it != ArabicFontChoice.CUSTOM }.forEach { font ->
                        val selected = displaySettings.fontChoice == font
                        val ff = resolveArabicFontFamily(font)
                        val interaction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = { onUpdate { it.copy(fontChoice = font) } },
                            interactionSource = interaction,
                            shape = RoundedCornerShape(18.dp),
                            color = if (selected) accentPrimary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, if (selected) accentPrimary else Color.White.copy(alpha = 0.10f)),
                            modifier = Modifier.fillMaxWidth().cinarPressScale(interaction, 0.98f)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(font.sampleAr, fontFamily = ff, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                                    Text(font.labelAr, style = MaterialTheme.typography.labelSmall, color = CinarChampagneGold)
                                }
                                if (selected) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = accentPrimary)
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { fontPicker.launch(arrayOf("font/ttf", "font/otf", "application/octet-stream", "*/*")) },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.48f)),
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
                    StudioSwitchRow("إضاءة الإيموجيات والأيقونات (قرمزي وأصفر ملكي)", displaySettings.emojiIconGlowEnabled) { v -> onUpdate { it.copy(emojiIconGlowEnabled = v) } }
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
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                val clip = clipboard.getText()?.text.orEmpty().trim()
                                if (clip.isNotBlank()) inputCode = clip
                            },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("لصق")
                        }
                        Button(
                            onClick = { if (inputCode.isNotBlank()) onImportCode(inputCode) },
                            colors = ButtonDefaults.buttonColors(containerColor = accentSecondary),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("تطبيق الرمز", color = Color.White, fontWeight = FontWeight.Bold)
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
    onOpenAddonGuide: () -> Unit,
    onBack: () -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    BackHandler(onBack = onBack)
    var activeSource by remember { mutableStateOf("imdb") }
    val csvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImportCsvUri(uri, activeSource)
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
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("تصدير مكتبة سينار (JSON)")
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
    val regions = listOf("SA" to "السعودية", "AE" to "الإمارات", "EG" to "مصر", "KW" to "الكويت", "US" to "عالمي")

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { StudioTopBar("اللغة والمنطقة و TMDB", "إعدادات المحتوى العربي ومفتاح TMDB الاختياري", onBack) }

            item {
                StudioSectionCard("لغة الواجهة") {
                    StudioSwitchRow("الواجهة العربية (RTL)", isArabic) { onSetArabic(it) }
                }
            }

            item {
                StudioSectionCard("الدولة / المنطقة") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(regions) { (code, label) ->
                            val selected = displaySettings.regionCode == code
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdateDisplay { it.copy(regionCode = code) } },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }

            item {
                StudioSectionCard("مفتاح TMDB (اختياري للمستخدمين المتقدمين)") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Key, contentDescription = null, tint = if (hasActiveTmdb) CinarSuccess else CinarBrightGold)
                        CinarMetaPill(
                            if (hasActiveTmdb) "متصل بـ TMDB ✓" else "يعمل بالوضع الاحتياطي (TVMaze + Jikan)",
                            accent = if (hasActiveTmdb) CinarSuccess else CinarBrightGold
                        )
                    }
                    OutlinedTextField(
                        value = keyDraft,
                        onValueChange = { keyDraft = it },
                        label = { Text("مفتاح TMDB v3 الخاص بك (اختياري)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    CinarGradientButton(
                        text = "حفظ وتحديث الكتالوج",
                        icon = Icons.Rounded.CheckCircle,
                        onClick = { onSaveCustomTmdbKey(keyDraft.trim()) },
                        modifier = Modifier.fillMaxWidth()
                    )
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
        GlassCircleIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "رجوع", onBack)
        Column {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = CinarChampagneGold)
        }
    }
}

@Composable
private fun StudioSectionCard(title: String, content: @Composable () -> Unit) {
    val accentPrimary = LocalCinarAccentPrimary.current
    CinarLuxuryGlassCard(
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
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
