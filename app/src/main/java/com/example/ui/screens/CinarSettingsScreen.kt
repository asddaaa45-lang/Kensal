package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Reorder
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.core.AccentSwatch
import com.example.core.ArabicFontChoice
import com.example.core.BackgroundTheme
import com.example.core.CinemaThemePreset
import com.example.core.CinarAudioPreset
import com.example.core.CinarStrings
import com.example.core.DisplaySettings
import com.example.core.ExternalPlayerChoice
import com.example.core.FeatureFlags
import com.example.core.PlayerSettings
import com.example.core.PosterFrameStyle
import com.example.core.PosterStyleSettings
import com.example.data.local.CinarAppSettings
import com.example.data.local.UserProfileEntity
import com.example.data.remote.NetworkHealthResult
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarCrestLogo
import com.example.ui.components.CinarGlowEmoji
import com.example.ui.components.CinarGlowIcon
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarProfileAvatar
import com.example.ui.components.CinarStaggeredReveal
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.cinarAnimatedLuxuryBorder
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarDanger
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveMuted
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.CinarWarmStone
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary
import com.example.ui.theme.LocalCinarReducedMotion
import com.example.ui.theme.resolveArabicFontFamily
import com.example.ui.theme.resolveDisplayFontFamily

private enum class SettingsSubPage { INDEX, HOME_ORDER, PLAYBACK, TORRENT_DEBRID, DATA }

private enum class SettingsFilterTab(val emoji: String, val labelAr: String, val labelEn: String) {
    ALL("✨", "الكل", "All"),
    APPEARANCE("🎨", "المظهر", "Appearance"),
    PLAYBACK("🎬", "التشغيل", "Playback"),
    SYSTEM("🔌", "الإضافات والبيانات", "Addons & Data")
}

@Composable
fun CinarSettingsScreen(
    settings: CinarAppSettings,
    activeProfile: UserProfileEntity?,
    profilesCount: Int,
    addonsCount: Int,
    libraryCount: Int,
    networkHealth: NetworkHealthResult?,
    onSetDarkTheme: (Boolean) -> Unit,
    onSetArabic: (Boolean) -> Unit,
    onSetThemePreset: (CinemaThemePreset) -> Unit,
    onSetAccessibility: (Boolean) -> Unit,
    onSetReducedMotion: (Boolean) -> Unit,
    onSetWatchGoal: (Int) -> Unit,
    onSetHomeOrder: (List<String>) -> Unit,
    onUpdatePlayer: ((PlayerSettings) -> PlayerSettings) -> Unit,
    onUpdateFlags: ((FeatureFlags) -> FeatureFlags) -> Unit,
    onUpdateDisplay: ((DisplaySettings) -> DisplaySettings) -> Unit = {},
    onUpdatePoster: ((PosterStyleSettings) -> PosterStyleSettings) -> Unit = {},
    onOpenProfiles: () -> Unit,
    onOpenAddonHub: () -> Unit,
    onOpenAddonGuide: () -> Unit,
    onOpenSubtitleStudio: () -> Unit,
    onOpenAiStudio: () -> Unit,
    onOpenPosterLab: () -> Unit,
    onOpenAppearanceStudio: () -> Unit,
    onOpenSetupCode: () -> Unit,
    onOpenImportCenter: () -> Unit,
    onOpenLanguageInfo: () -> Unit,
    onReplaySpotlight: () -> Unit,
    onRunNetworkTest: () -> Unit,
    onClearCache: () -> Unit,
    onClearSearchHistory: () -> Unit,
    onFactoryReset: () -> Unit,
    openTorrentSectionNonce: Int = 0,
    onPlayCustomTorrent: (com.example.core.StreamSource) -> Unit = {}
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val haptic = LocalHapticFeedback.current
    var page by remember { mutableStateOf(SettingsSubPage.INDEX) }
    androidx.compose.runtime.LaunchedEffect(openTorrentSectionNonce) {
        if (openTorrentSectionNonce > 0) {
            page = SettingsSubPage.TORRENT_DEBRID
        }
    }
    var activeFilter by remember { mutableStateOf(SettingsFilterTab.ALL) }
    var settingsSearchQuery by remember { mutableStateOf("") }
    var showResetConfirm by remember { mutableStateOf(false) }

    // Inline Accordion Expansion States
    var expandAppearance by remember { mutableStateOf(true) }
    var expandPlayback by remember { mutableStateOf(true) }
    var expandSystem by remember { mutableStateOf(true) }

    val activePerfMode = remember(settings.reducedMotion, settings.playerSettings.dataSaver, settings.displaySettings.effectsLevel) {
        when {
            settings.playerSettings.dataSaver || settings.reducedMotion -> CinarPerformanceMode.SAVER
            settings.displaySettings.effectsLevel.equals("high", true) && settings.playerSettings.ambientGlow -> CinarPerformanceMode.CINEMA
            else -> CinarPerformanceMode.BALANCED
        }
    }
    val qNorm = settingsSearchQuery.trim().lowercase()
    val showAppearanceByQuery = qNorm.isEmpty() || listOf("مظهر", "خط", "بوستر", "أوبسيديان", "زيتي", "ترتيب", "حرق", "ذكاء", "theme", "font", "poster", "spoiler", "ai", "layout").any { it.contains(qNorm) || qNorm.contains(it) }
    val showPlaybackByQuery = qNorm.isEmpty() || listOf("تشغيل", "مشغل", "تورنت", "صوت", "ترجمة", "تخطي", "vlc", "debrid", "كاش", "player", "torrent", "audio", "subtitle", "cache", "skip").any { it.contains(qNorm) || qNorm.contains(it) }
    val showSystemByQuery = qNorm.isEmpty() || listOf("إضافة", "إضافات", "حساب", "ملف", "مكتبة", "لغة", "tmdb", "رمز", "بيانات", "فحص", "addon", "profile", "import", "language", "backup", "data", "guide").any { it.contains(qNorm) || qNorm.contains(it) }

    BackHandler(enabled = page != SettingsSubPage.INDEX) {
        page = SettingsSubPage.INDEX
    }

    AnimatedContent(
        targetState = page,
        transitionSpec = {
            if (targetState == SettingsSubPage.INDEX) {
                (slideInHorizontally(tween(260)) { -it / 4 } + fadeIn(tween(240))) togetherWith
                    (slideOutHorizontally(tween(220)) { it / 4 } + fadeOut(tween(180)))
            } else {
                (slideInHorizontally(tween(260)) { it / 4 } + fadeIn(tween(240))) togetherWith
                    (slideOutHorizontally(tween(220)) { -it / 4 } + fadeOut(tween(180)))
            }
        },
        label = "settings_subpage"
    ) { activePage ->
        when (activePage) {
            SettingsSubPage.HOME_ORDER -> HomeOrderSubPage(
                order = settings.homeSectionOrder,
                onSetHomeOrder = onSetHomeOrder,
                onBack = { page = SettingsSubPage.INDEX }
            )
            SettingsSubPage.PLAYBACK -> PlaybackSubPage(
                player = settings.playerSettings,
                onUpdate = onUpdatePlayer,
                onBack = { page = SettingsSubPage.INDEX }
            )
            SettingsSubPage.TORRENT_DEBRID -> TorrentDebridSubPage(
                onPlayCustomTorrent = onPlayCustomTorrent,
                onBack = { page = SettingsSubPage.INDEX }
            )
            SettingsSubPage.DATA -> DataPrivacySubPage(
                networkHealth = networkHealth,
                onRunNetworkTest = onRunNetworkTest,
                onClearCache = onClearCache,
                onClearSearchHistory = onClearSearchHistory,
                onRequestReset = { showResetConfirm = true },
                onOpenTorrentDebrid = { page = SettingsSubPage.TORRENT_DEBRID },
                onBack = { page = SettingsSubPage.INDEX }
            )
            SettingsSubPage.INDEX -> {
                CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().widthIn(max = 920.dp),
                        contentPadding = PaddingValues(bottom = 128.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Top Editorial Header
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                                    .padding(horizontal = 18.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    CinarGlowEmoji(emoji = "⚙️", sizeSp = 24, glowSizeDp = 38.dp)
                                    Column {
                                        Text(
                                            text = CinarStrings.t("الإعدادات", "Settings"),
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Text(
                                            text = CinarStrings.t("لوحة تحكم سينار — أوبسيديان وزيتي باهت", "Obsidian & Faded Olive Studio"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CinarWarmStone
                                        )
                                    }
                                }
                                CinarMetaPill(
                                    text = if (settings.isArabic) settings.displaySettings.backgroundTheme.labelAr
                                    else settings.displaySettings.backgroundTheme.labelEn,
                                    accent = accentPrimary
                                )
                            }
                        }

                        // 1. Live Monochrome Profile & Visual Studio Preview Card
                        item {
                            CinarStaggeredReveal(index = 0) {
                                CinarLuxuryGlassCard(
                                    onClick = onOpenProfiles,
                                    shape = RoundedCornerShape(26.dp),
                                    accentPrimary = accentPrimary,
                                    accentSecondary = accentSecondary,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.94f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .cinarAnimatedLuxuryBorder(cornerRadius = 26.dp, borderWidth = 1.4.dp)
                                        .testTag("settings_manage_profiles_btn")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .cinarShimmerSweep(alpha = 0.05f, durationMillis = 4800)
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            CinarProfileAvatar(
                                                avatarResName = activeProfile?.avatarResName ?: "avatar_nuvio_royal",
                                                avatarFilePath = activeProfile?.avatarFilePath,
                                                avatarRemoteUrl = activeProfile?.avatarRemoteUrl,
                                                contentDescription = activeProfile?.displayName ?: settings.profileName,
                                                sizeDp = 62.dp,
                                                borderWidth = 2.dp
                                            )
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Text(
                                                    text = activeProfile?.displayName?.ifBlank { CinarStrings.t("أنشئ ملفك", "Create Profile") }
                                                        ?: settings.profileName.ifBlank { CinarStrings.t("ملفك الشخصي", "Your Profile") },
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.Black,
                                                    color = MaterialTheme.colorScheme.onBackground,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "$profilesCount ${CinarStrings.t("ملفات", "profiles")} • $libraryCount ${CinarStrings.t("بالمكتبة", "library")} • $addonsCount ${CinarStrings.t("إضافات", "addons")}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Icon(
                                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onBackground
                                            )
                                        }

                                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                                        // Live Studio Preview Strip inside header
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                CinarGlowEmoji(emoji = "✨", sizeSp = 15, glowSizeDp = 26.dp)
                                                Text(
                                                    text = "${settings.displaySettings.fontChoice.labelAr} • ${settings.posterSettings.frameStyle.labelAr} • ${settings.displaySettings.accentSwatch.labelAr}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onBackground,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text(
                                                    text = CinarStrings.t("توهج الأيقونات", "Icon Glow"),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Switch(
                                                    checked = settings.displaySettings.emojiIconGlowEnabled,
                                                    onCheckedChange = { enabled ->
                                                        onUpdateDisplay { it.copy(emojiIconGlowEnabled = enabled) }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 1b. Live Theme & Arabic Font Preview + One-Tap Quiet Luxury Preset
                        item {
                            val disp = settings.displaySettings
                            val previewHeadFf = resolveDisplayFontFamily(disp.fontChoice, disp.customFontPath)
                            val previewBodyFf = resolveArabicFontFamily(disp.fontChoice, disp.customFontPath)
                            val swatchPrimary = Color(disp.accentSwatch.primaryHex)
                            val swatchSecondary = Color(disp.accentSwatch.secondaryHex)
                            val isAlreadyLuxuryDefault = settings.darkTheme &&
                                disp.backgroundTheme == BackgroundTheme.QUIET_OLIVE_NOIR &&
                                disp.accentSwatch == AccentSwatch.OBSIDIAN_OLIVE_STONE &&
                                disp.fontChoice == ArabicFontChoice.EDITORIAL_PLAYFAIR

                            CinarStaggeredReveal(index = 0) {
                                CinarLuxuryGlassCard(
                                    onClick = onOpenAppearanceStudio,
                                    shape = RoundedCornerShape(24.dp),
                                    containerColor = Color(disp.backgroundTheme.cardHex),
                                    accentPrimary = swatchPrimary,
                                    accentSecondary = swatchSecondary,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .testTag("settings_live_theme_preview")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(
                                                        swatchSecondary.copy(alpha = 0.24f),
                                                        Color.Transparent,
                                                        swatchPrimary.copy(alpha = 0.12f)
                                                    )
                                                )
                                            )
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = CinarStrings.t("معاينة حية للمظهر والخط", "Live Theme & Font Preview"),
                                                fontFamily = previewBodyFf,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = swatchPrimary
                                            )
                                            CinarMetaPill(
                                                text = "${(disp.fontScale * 100).toInt()}%",
                                                accent = swatchSecondary
                                            )
                                        }
                                        Text(
                                            text = CinarStrings.t("سينار — ليلة سينمائية فاخرة وهادئة", "CINAR — Quiet Luxury Cinema"),
                                            fontFamily = previewHeadFf,
                                            fontSize = (19f * disp.fontScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CinarPureWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${disp.fontChoice.labelAr} • ${disp.accentSwatch.labelAr}",
                                            fontFamily = previewBodyFf,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CinarChampagneGold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(3.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(swatchSecondary, swatchPrimary.copy(alpha = 0.65f))
                                                    )
                                                )
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = CinarStrings.t("اضغط لتعديل الألوان والخطوط", "Tap to customize studio"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Surface(
                                                onClick = {
                                                    onSetDarkTheme(true)
                                                    onUpdateDisplay {
                                                        it.copy(
                                                            backgroundTheme = BackgroundTheme.QUIET_OLIVE_NOIR,
                                                            accentSwatch = AccentSwatch.OBSIDIAN_OLIVE_STONE,
                                                            fontChoice = ArabicFontChoice.EDITORIAL_PLAYFAIR,
                                                            fontScale = 1.0f,
                                                            fontWeightBias = 0,
                                                            emojiIconGlowEnabled = true
                                                        )
                                                    }
                                                    onUpdatePoster {
                                                        it.copy(
                                                            frameStyle = PosterFrameStyle.GLASS,
                                                            cornerRadiusDp = 18f
                                                        )
                                                    }
                                                },
                                                shape = RoundedCornerShape(50),
                                                color = if (isAlreadyLuxuryDefault) CinarOliveDeep.copy(alpha = 0.55f) else CinarOliveSoft.copy(alpha = 0.30f),
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (isAlreadyLuxuryDefault) CinarOliveSoft.copy(alpha = 0.45f) else CinarWarmStone.copy(alpha = 0.45f)
                                                ),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("settings_luxury_preset_btn")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.AutoAwesome,
                                                        contentDescription = null,
                                                        tint = CinarPureWhite,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = if (isAlreadyLuxuryDefault)
                                                            CinarStrings.t("الستايل الفاخر مفعّل", "Luxury Active")
                                                        else
                                                            CinarStrings.t("استعادة الستايل الفاخر", "Quiet Luxury Preset"),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = CinarPureWhite
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 1.5 Instant Settings Search Bar & One-Tap Performance Mode
                        item(key = "settings_search_and_perf") {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CinarSettingsSearchBar(
                                    query = settingsSearchQuery,
                                    onQueryChange = { settingsSearchQuery = it }
                                )
                                CinarPerformanceProfilesCard(
                                    activeMode = activePerfMode,
                                    onSelectMode = { mode ->
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        when (mode) {
                                            CinarPerformanceMode.CINEMA -> {
                                                onSetReducedMotion(false)
                                                onUpdateDisplay { it.copy(effectsLevel = "high", emojiIconGlowEnabled = true) }
                                                onUpdatePlayer { it.copy(ambientGlow = true, dataSaver = false, lowNetworkMode = false, hdrCinemaMode = true) }
                                            }
                                            CinarPerformanceMode.BALANCED -> {
                                                onSetReducedMotion(false)
                                                onUpdateDisplay { it.copy(effectsLevel = "medium") }
                                                onUpdatePlayer { it.copy(ambientGlow = true, dataSaver = false, lowNetworkMode = false) }
                                            }
                                            CinarPerformanceMode.SAVER -> {
                                                onSetReducedMotion(true)
                                                onUpdateDisplay { it.copy(effectsLevel = "low") }
                                                onUpdatePlayer { it.copy(ambientGlow = false, dataSaver = true, lowNetworkMode = true) }
                                            }
                                        }
                                    }
                                )
                                CinarStorageCacheCleanerCard(
                                    onCleared = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onClearCache()
                                    }
                                )
                            }
                        }

                        // 2. Category Filter Tabs
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SettingsFilterTab.entries.forEach { tab ->
                                    val selected = activeFilter == tab
                                    val interaction = remember { MutableInteractionSource() }
                                    val bg by animateColorAsState(
                                        if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                                        tween(200),
                                        label = "settings_tab_${tab.name}"
                                    )
                                    Surface(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            activeFilter = tab
                                        },
                                        interactionSource = interaction,
                                        shape = RoundedCornerShape(50),
                                        color = bg,
                                        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .cinarPressScale(interaction, 0.95f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            val tabFg = if (selected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground
                                            CinarGlowEmoji(emoji = tab.emoji, sizeSp = 14, glowSizeDp = 24.dp, tint = tabFg)
                                            Text(
                                                text = CinarStrings.t(tab.labelAr, tab.labelEn),
                                                color = tabFg,
                                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 3. Quick-Adjust Visual Dials & Sliders Strip
                        item {
                            CinarStaggeredReveal(index = 1) {
                                SettingsGroupCard {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            QuickTogglePill(
                                                emoji = "🌑",
                                                label = CinarStrings.t("الداكن", "Dark"),
                                                active = settings.darkTheme,
                                                modifier = Modifier.weight(1f),
                                                onClick = { onSetDarkTheme(!settings.darkTheme) }
                                            )
                                            QuickTogglePill(
                                                emoji = "🌐",
                                                label = if (settings.isArabic) "العربية" else "English",
                                                active = settings.isArabic,
                                                modifier = Modifier.weight(1f),
                                                onClick = { onSetArabic(!settings.isArabic) }
                                            )
                                            QuickTogglePill(
                                                emoji = "⚡",
                                                label = if (settings.reducedMotion) CinarStrings.t("هادئ", "Calm") else CinarStrings.t("سلس", "Smooth"),
                                                active = !settings.reducedMotion,
                                                modifier = Modifier.weight(1f),
                                                onClick = { onSetReducedMotion(!settings.reducedMotion) }
                                            )
                                        }

                                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                                        // Quick Dial 1: Poster Corner Radius Slider
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    CinarStrings.t("استدارة البوسترات", "Poster Corner Radius"),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    "${settings.posterSettings.cornerRadiusDp.toInt()} dp",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Black,
                                                    color = MaterialTheme.colorScheme.onBackground
                                                )
                                            }
                                            Slider(
                                                value = settings.posterSettings.cornerRadiusDp,
                                                onValueChange = { v -> onUpdatePoster { it.copy(cornerRadiusDp = v) } },
                                                valueRange = 4f..28f,
                                                colors = SliderDefaults.colors(
                                                    thumbColor = MaterialTheme.colorScheme.onBackground,
                                                    activeTrackColor = accentPrimary,
                                                    inactiveTrackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.16f)
                                                )
                                            )
                                        }

                                        // Quick Dial 2: Seek Step Chips + Monthly Goal Stepper
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                CinarStrings.t("تقديم المشغل", "Seek Step"),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                listOf(5, 10, 15, 30).forEach { sec ->
                                                    val isSel = settings.playerSettings.seekStepSeconds == sec
                                                    Surface(
                                                        onClick = { onUpdatePlayer { it.copy(seekStepSeconds = sec) } },
                                                        shape = RoundedCornerShape(50),
                                                        color = if (isSel) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                                        border = BorderStroke(1.dp, if (isSel) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                                        modifier = Modifier.height(48.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                                            Text(
                                                                "${sec}s",
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                color = if (isSel) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                CinarStrings.t("هدف المشاهدة الشهري", "Monthly Goal"),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(onClick = { if (settings.watchGoalMonthly > 1) onSetWatchGoal(settings.watchGoalMonthly - 1) }) {
                                                    Icon(Icons.Rounded.Remove, contentDescription = CinarStrings.t("تقليل الهدف", "Decrease"))
                                                }
                                                Text(
                                                    "${settings.watchGoalMonthly}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Black
                                                )
                                                IconButton(onClick = { if (settings.watchGoalMonthly < 100) onSetWatchGoal(settings.watchGoalMonthly + 1) }) {
                                                    Icon(Icons.Rounded.Add, contentDescription = CinarStrings.t("زيادة الهدف", "Increase"))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 4. Accordion Group A: المظهر والبوسترات والترتيب
                        if ((activeFilter == SettingsFilterTab.ALL || activeFilter == SettingsFilterTab.APPEARANCE) && showAppearanceByQuery) {
                            item {
                                CinarStaggeredReveal(index = 2) {
                                    SettingsAccordionCard(
                                        emoji = "🎨",
                                        title = CinarStrings.t("المظهر، الخطوط، والبوسترات", "Appearance, Fonts & Posters"),
                                        subtitle = CinarStrings.t("أوبسيديان وزيتي • خطوط تحريرية • ترتيب الرئيسية", "Obsidian & Olive • Editorial Fonts • Layout"),
                                        expanded = expandAppearance,
                                        onToggle = { expandAppearance = !expandAppearance }
                                    ) {
                                        SettingsRowItem(Icons.Rounded.Palette, CinarStrings.t("استوديو المظهر والخطوط", "Appearance & Fonts Studio"), CinarStrings.t("خلفيات، توهج الأيقونات، والخطوط العربية", "Themes, icon glow & Arabic fonts"), onClick = onOpenAppearanceStudio, tag = "settings_appearance_btn")
                                        SettingsDivider()
                                        SettingsRowItem(Icons.Rounded.Style, CinarStrings.t("مختبر البوسترات", "Poster Lab"), CinarStrings.t("صافي • زجاجي • سينمائي • كلاسيك", "Clean, Glass, Cinema & Classic frames"), onClick = onOpenPosterLab, tag = "settings_poster_lab_btn")
                                        SettingsDivider()
                                        SettingsRowItem(Icons.Rounded.Reorder, CinarStrings.t("ترتيب أقسام الرئيسية", "Home Section Order"), CinarStrings.t("قدّم وأخّر أقسام الشاشة الرئيسية", "Reorder Home feed carousels"), onClick = { page = SettingsSubPage.HOME_ORDER })
                                        SettingsDivider()
                                        InlineSwitch(CinarStrings.t("إخفاء القصة لمنع الحرق", "Spoiler-Shield Synopsis"), settings.displaySettings.hideSynopsisSpoiler) { v ->
                                            onUpdateDisplay { it.copy(hideSynopsisSpoiler = v) }
                                        }
                                        InlineSwitch(CinarStrings.t("تفعيل الذكاء الاصطناعي في التفاصيل", "Enable Smart AI Insights"), settings.featureFlags.enableAiFeatures) { v ->
                                            onUpdateFlags { it.copy(enableAiFeatures = v) }
                                        }
                                    }
                                }
                            }
                        }

                        // 5. Accordion Group B: التشغيل والترجمة
                        if ((activeFilter == SettingsFilterTab.ALL || activeFilter == SettingsFilterTab.PLAYBACK) && showPlaybackByQuery) {
                            item {
                                CinarStaggeredReveal(index = 3) {
                                    SettingsAccordionCard(
                                        emoji = "🎬",
                                        title = CinarStrings.t("التشغيل والترجمة والمشغل الخارجي", "Playback, Subtitles & External"),
                                        subtitle = CinarStrings.t("تخطي المقدمة، التورنت، VLC والترجمة المزدوجة", "Intro skip, P2P, VLC & dual subtitles"),
                                        expanded = expandPlayback,
                                        onToggle = { expandPlayback = !expandPlayback }
                                    ) {
                                        SettingsRowItem(Icons.Rounded.PlayCircle, CinarStrings.t("إعدادات المشغل المتقدمة", "Advanced Player Settings"), CinarStrings.t("المشغل الخارجي وسلوك الاستئناف", "External players & resume controls"), onClick = { page = SettingsSubPage.PLAYBACK })
                                        SettingsDivider()
                                        val contextForDebrid = androidx.compose.ui.platform.LocalContext.current
                                        val liveDebridCount = remember(page) {
                                            runCatching {
                                                val st = com.example.torrent.SecureCredentialStore(contextForDebrid)
                                                com.example.torrent.DebridProviderType.entries.count { st.hasApiKey(it) }
                                            }.getOrDefault(0)
                                        }
                                        val cacheMbLabel = remember(page) {
                                            val mb = com.example.torrent.TorrentEngine.currentCacheBytes() / (1024.0 * 1024.0)
                                            String.format(java.util.Locale.US, "%.1f MB", mb)
                                        }
                                        val torrentSub = if (liveDebridCount > 0) {
                                            CinarStrings.t(
                                                "Debrid متصل ($liveDebridCount) • كاش $cacheMbLabel • Magnet / .torrent",
                                                "Debrid active ($liveDebridCount) • Cache $cacheMbLabel • Magnet / .torrent"
                                            )
                                        } else {
                                            CinarStrings.t(
                                                "محرك P2P جاهز • كاش $cacheMbLabel • Real-Debrid و TorBox",
                                                "P2P ready • Cache $cacheMbLabel • Real-Debrid & TorBox"
                                            )
                                        }
                                        SettingsRowItem(
                                            Icons.Rounded.Storage,
                                            CinarStrings.t("التورنت و Debrid والكاش", "Torrent, Debrid & Cache"),
                                            torrentSub,
                                            onClick = { page = SettingsSubPage.TORRENT_DEBRID }
                                        )
                                        SettingsDivider()
                                        SettingsRowItem(Icons.Rounded.ClosedCaption, CinarStrings.t("استوديو الترجمة والصوت", "Subtitle Studio"), CinarStrings.t("مزامنة التوقيت والترجمة المزدوجة", "Sync, RTL fix & dual-language"), onClick = onOpenSubtitleStudio)
                                        SettingsDivider()
                                        InlineSwitch(CinarStrings.t("تشغيل أفضل مصدر تلقائياً", "Auto-Play Best Source"), settings.playerSettings.autoPlayBestSource) { v ->
                                            onUpdatePlayer { it.copy(autoPlayBestSource = v) }
                                        }
                                        InlineSwitch(CinarStrings.t("تخطي المقدمة تلقائياً", "Smart Intro Skip"), settings.playerSettings.smartIntroSkip) { v ->
                                            onUpdatePlayer { it.copy(smartIntroSkip = v) }
                                        }
                                        InlineSwitch(CinarStrings.t("إظهار مصادر التورنت / P2P", "Show Torrent / P2P Sources"), settings.playerSettings.showTorrentSources) { v ->
                                            onUpdatePlayer { it.copy(showTorrentSources = v) }
                                        }
                                    }
                                }
                            }
                        }

                        // 6. Accordion Group C: الإضافات والحساب والبيانات
                        if ((activeFilter == SettingsFilterTab.ALL || activeFilter == SettingsFilterTab.SYSTEM) && showSystemByQuery) {
                            item {
                                CinarStaggeredReveal(index = 4) {
                                    SettingsAccordionCard(
                                        emoji = "🔌",
                                        title = CinarStrings.t("الإضافات، الحسابات، والبيانات", "Addons, Profiles & System"),
                                        subtitle = if (addonsCount == 0) CinarStrings.t("أضف أول مصدر مشاهدة بسهولة", "Add your first streaming addon") else "$addonsCount ${CinarStrings.t("إضافات مثبّتة", "installed addons")}",
                                        expanded = expandSystem,
                                        onToggle = { expandSystem = !expandSystem }
                                    ) {
                                        SettingsRowItem(Icons.Rounded.Extension, CinarStrings.t("مركز الإضافات", "Addon Hub"), if (addonsCount == 0) CinarStrings.t("لم تُضف إضافات بعد", "No addons added yet") else "$addonsCount ${CinarStrings.t("إضافات نشطة", "active addons")}", onClick = onOpenAddonHub)
                                        SettingsDivider()
                                        SettingsRowItem(Icons.Rounded.AutoAwesome, CinarStrings.t("دليل إضافة المصادر خطوة بخطوة", "Source Setup Guide"), CinarStrings.t("شرح Stremio و AIOStreams و Debrid", "Stremio, AIOStreams & Debrid guide"), onClick = onOpenAddonGuide)
                                        SettingsDivider()
                                        SettingsRowItem(Icons.Rounded.Groups, CinarStrings.t("الملفات الشخصية", "Profiles"), CinarStrings.t("تعديل صورتك، الألبوم، أو تبديل الحساب", "Anime, Movies & TV stars & album photos"), onClick = onOpenProfiles)
                                        SettingsDivider()
                                        SettingsRowItem(Icons.Rounded.UploadFile, CinarStrings.t("نقل المكتبة (IMDb / Letterboxd)", "Import Library"), CinarStrings.t("استيراد CSV وتصدير نسخة JSON", "CSV import & JSON backup"), onClick = onOpenImportCenter)
                                        SettingsDivider()
                                        SettingsRowItem(Icons.Rounded.Language, CinarStrings.t("اللغة والمنطقة ومفتاح TMDB", "Language, Region & TMDB"), CinarStrings.t("تفضيل العربية وحالة TMDB", "Arabic priority & optional key"), onClick = onOpenLanguageInfo)
                                        SettingsDivider()
                                        SettingsRowItem(Icons.Rounded.QrCode2, CinarStrings.t("رمز مشاركة الإعداد", "Setup Share Code"), CinarStrings.t("شارك مظهرك دون خصوصياتك", "Share theme layout safely"), onClick = onOpenSetupCode)
                                        SettingsDivider()
                                        SettingsRowItem(Icons.Rounded.Storage, CinarStrings.t("البيانات وفحص الاتصال", "Data & Diagnostics"), CinarStrings.t("فحص الخوادم، الكاش، وإعادة الضبط", "Server latency, cache & reset"), onClick = { page = SettingsSubPage.DATA })
                                    }
                                }
                            }

                            item {
                                CinarStaggeredReveal(index = 5) {
                                    SettingsGroupCard {
                                        SettingsRowItem(Icons.Rounded.RestartAlt, CinarStrings.t("إعادة تعليم سينار", "Replay CINAR Guide"), CinarStrings.t("شاهد شرح مزايا التطبيق خطوة بخطوة", "Walk through CINAR features again"), onClick = onReplaySpotlight)
                                        SettingsDivider()
                                        SettingsRowItem(Icons.Rounded.Info, CinarStrings.t("استوديو سينار الذكي", "CINAR AI Studio"), CinarStrings.t("اسأل بالمشهد أو اطلب اقتراحاً مع الصور", "Scene finder & curated picks"), onClick = onOpenAiStudio)
                                    }
                                }
                            }
                        }

                        // 7. Always-visible About CINAR & Copyright Card
                        item {
                            CinarLuxuryGlassCard(
                                shape = RoundedCornerShape(24.dp),
                                accentPrimary = CinarOliveMuted,
                                accentSecondary = CinarWarmStone,
                                containerColor = Color(0xFF0B0C0B).copy(alpha = 0.94f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .testTag("settings_about_cinar_card")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CinarCrestLogo(sizeDp = 62.dp, showGlowRing = true, ringWidth = 1.8.dp)
                                    Text(
                                        text = CinarStrings.t("عن سينار — CINAR", "About CINAR"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = CinarPureWhite
                                    )
                                    Text(
                                        text = CinarStrings.t(
                                            "منصة مشاهدة ذكية تدعم إضافات Stremio والترجمة المزدوجة ومساعداً سريعاً لترشيح الأفلام والمسلسلات والأنمي.",
                                            "A smart streaming companion with Stremio addons, dual subtitles, and instant AI discovery."
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    CinarMetaPill(
                                        text = "${CinarStrings.t("الإصدار", "Version")} ${BuildConfig.VERSION_NAME}",
                                        accent = CinarChampagneGold
                                    )
                                    HorizontalDivider(
                                        color = Color.White.copy(alpha = 0.10f),
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                    Text(
                                        text = "جميع الحقوق محفوظة لـ سينار — All Rights Reserved © CINAR",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = CinarPureWhite,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(CinarStrings.t("إعادة ضبط التطبيق؟", "Reset App Settings?"), fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground) },
            text = { Text(CinarStrings.t("سيؤدي هذا إلى إعادة إعدادات المظهر والخطوط وترتيب الرئيسية للوضع الافتراضي دون حذف مكتبتك.", "Resets display theme, fonts, and layout without deleting your library."), color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                Button(
                    onClick = { showResetConfirm = false; onFactoryReset() },
                    colors = ButtonDefaults.buttonColors(containerColor = CinarDanger)
                ) { Text(CinarStrings.t("تأكيد", "Confirm"), color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text(CinarStrings.t("إلغاء", "Cancel")) } }
        )
    }
}

@Composable
private fun SettingsAccordionCard(
    emoji: String,
    title: String,
    subtitle: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    CinarLuxuryGlassCard(
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CinarGlowEmoji(emoji = emoji, sizeSp = 22, glowSizeDp = 36.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground)
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                CinarGlowIcon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) CinarStrings.t("طي القسم", "Collapse") else CinarStrings.t("توسيع القسم", "Expand"),
                    tint = MaterialTheme.colorScheme.onBackground,
                    iconSize = 22.dp
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(240)) + fadeIn(tween(200)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(horizontal = 16.dp))
                    content()
                }
            }
        }
    }
}

@Composable
private fun QuickTogglePill(
    emoji: String,
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val reducedMotion = LocalCinarReducedMotion.current
    val interaction = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        targetValue = if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surface.copy(alpha = 0.68f),
        animationSpec = tween(if (reducedMotion) 80 else 220),
        label = "qt_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (active) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(if (reducedMotion) 80 else 220),
        label = "qt_fg"
    )

    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier
            .height(48.dp)
            .cinarPressScale(interaction, 0.94f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            CinarGlowEmoji(emoji = emoji, sizeSp = 13, glowSizeDp = 22.dp)
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SettingsGroupCard(content: @Composable () -> Unit) {
    CinarLuxuryGlassCard(
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        content()
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(color = Color.White.copy(alpha = 0.07f), modifier = Modifier.padding(horizontal = 16.dp))
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tag: String = ""
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .cinarPressScale(interaction, 0.985f)
            .clickable(interactionSource = interaction, indication = LocalIndication.current, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .then(if (tag.isNotBlank()) Modifier.testTag(tag) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center
        ) {
            CinarGlowIcon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground,
                iconSize = 20.dp
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun HomeOrderSubPage(
    order: List<String>,
    onSetHomeOrder: (List<String>) -> Unit,
    onBack: () -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val labels = mapOf(
        "continue" to CinarStrings.t("أكمل المشاهدة", "Continue Watching"),
        "top10_movies" to CinarStrings.t("أفضل 10 أفلام", "Top 10 Movies"),
        "movies" to CinarStrings.t("أفلام رائجة", "Popular Movies"),
        "top10_series" to CinarStrings.t("أفضل 10 مسلسلات", "Top 10 Series"),
        "trending" to CinarStrings.t("الأكثر مشاهدة", "Trending Now"),
        "anime" to CinarStrings.t("قمة الأنمي", "Top Anime"),
        "classics" to CinarStrings.t("كلاسيكيات لا تُنسى", "Timeless Classics"),
        "people" to CinarStrings.t("نجوم ومخرجون", "Directors & Stars"),
        "studios" to CinarStrings.t("الشبكات والاستوديوهات", "Networks & Studios"),
        "upcoming" to CinarStrings.t("قريباً على الشاشة", "Coming Soon"),
        "collections" to CinarStrings.t("المجموعات المختارة", "Curated Collections"),
        "cinema_picks" to CinarStrings.t("عروض سينار المختارة", "CINAR Showcase"),
        "genres" to CinarStrings.t("استكشف حسب الأجواء", "Explore by Mood")
    )
    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 110.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { SubPageHeader(CinarStrings.t("ترتيب الرئيسية", "Home Order"), CinarStrings.t("تحكّم بتسلسل الأقسام في صفحتك", "Reorder your home carousels"), onBack) }
            items(order.size, key = { order[it] }) { index ->
                val key = order[index]
                CinarLuxuryGlassCard(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        CinarMetaPill("${index + 1}", accent = accentPrimary)
                        Spacer(Modifier.width(12.dp))
                        Text(labels[key] ?: key, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
                        IconButton(enabled = index > 0, onClick = {
                            val m = order.toMutableList()
                            val t = m[index]; m[index] = m[index - 1]; m[index - 1] = t
                            onSetHomeOrder(m)
                        }) { Icon(Icons.Rounded.ArrowUpward, contentDescription = CinarStrings.t("رفع", "Move up")) }
                        IconButton(enabled = index < order.lastIndex, onClick = {
                            val m = order.toMutableList()
                            val t = m[index]; m[index] = m[index + 1]; m[index + 1] = t
                            onSetHomeOrder(m)
                        }) { Icon(Icons.Rounded.ArrowDownward, contentDescription = CinarStrings.t("خفض", "Move down")) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaybackSubPage(
    player: PlayerSettings,
    onUpdate: ((PlayerSettings) -> PlayerSettings) -> Unit,
    onBack: () -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 110.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { SubPageHeader(CinarStrings.t("التشغيل ومشغل ExoPlayer", "Playback & ExoPlayer"), CinarStrings.t("اضبط تجربة المشاهدة والصوت والمصادر", "Configure internal ExoPlayer, audio & sources"), onBack) }
            item {
                CinarLuxuryGlassCard(
                    shape = RoundedCornerShape(22.dp),
                    accentPrimary = accentPrimary,
                    accentSecondary = accentSecondary,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.90f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .cinarAnimatedLuxuryBorder(cornerRadius = 22.dp, borderWidth = 1.2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = accentPrimary.copy(alpha = 0.28f),
                            border = BorderStroke(1.dp, accentSecondary.copy(alpha = 0.55f)),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                CinarGlowIcon(
                                    imageVector = Icons.Rounded.PlayCircle,
                                    contentDescription = null,
                                    tint = accentPrimary,
                                    iconSize = 24.dp
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = CinarStrings.t("مشغل سينار الداخلي (Media3 ExoPlayer)", "Built-in Media3 ExoPlayer"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = CinarStrings.t(
                                    "يدعم HLS / MKV / MP4 • تقديم ${player.seekStepSeconds}ث • سرعة الأنمي ${player.profileAnimeSpeed}x",
                                    "HLS / MKV / MP4 • ${player.seekStepSeconds}s seek • Anime ${player.profileAnimeSpeed}x"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        CinarMetaPill(CinarStrings.t("نشط", "Active"), accent = CinarSuccess)
                    }
                }
            }
            item {
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(CinarStrings.t("المشغل المفضل", "Preferred Player"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ExternalPlayerChoice.entries, key = { it.name }) { choice ->
                                FilterChip(
                                    selected = player.externalPlayer == choice,
                                    onClick = { onUpdate { it.copy(externalPlayer = choice) } },
                                    label = { Text(choice.labelAr) },
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                                        selectedLabelColor = MaterialTheme.colorScheme.background
                                    )
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(CinarStrings.t("مقدار التقديم والترجيع", "Seek Step"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(5, 10, 15, 30).forEach { sec ->
                                FilterChip(
                                    selected = player.seekStepSeconds == sec,
                                    onClick = { onUpdate { it.copy(seekStepSeconds = sec) } },
                                    label = { Text(CinarStrings.t("${sec}ث", "${sec}s")) },
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                                        selectedLabelColor = MaterialTheme.colorScheme.background
                                    )
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            CinarStrings.t(
                                "السرعة الافتراضية للأنمي: ${player.profileAnimeSpeed}x",
                                "Default Anime Speed: ${player.profileAnimeSpeed}x"
                            ),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1.0f, 1.1f, 1.25f, 1.5f).forEach { spd ->
                                FilterChip(
                                    selected = player.profileAnimeSpeed == spd,
                                    onClick = { onUpdate { it.copy(profileAnimeSpeed = spd) } },
                                    label = { Text("${spd}x") },
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                                        selectedLabelColor = MaterialTheme.colorScheme.background
                                    )
                                )
                            }
                        }
                    }
                }
            }
            item {
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(8.dp)) {
                        InlineSwitch(CinarStrings.t("تشغيل أفضل مصدر تلقائياً", "Auto-Play Best Source"), player.autoPlayBestSource) { v -> onUpdate { it.copy(autoPlayBestSource = v) } }
                        InlineSwitch(CinarStrings.t("التبديل التلقائي لمصدر بديل عند التعطل", "Auto Failover Backup Source"), player.autoSourceSwitch) { v -> onUpdate { it.copy(autoSourceSwitch = v) } }
                        InlineSwitch(CinarStrings.t("الانتقال التلقائي للحلقة التالية", "Auto Next Episode"), player.autoNextEpisode) { v -> onUpdate { it.copy(autoNextEpisode = v) } }
                        InlineSwitch(CinarStrings.t("تخطي المقدمة (Intro)", "Skip Intro"), player.smartIntroSkip) { v -> onUpdate { it.copy(smartIntroSkip = v) } }
                        InlineSwitch(CinarStrings.t("تخطي النهاية والشارة (Outro)", "Skip Outro"), player.skipOutroEnabled) { v -> onUpdate { it.copy(skipOutroEnabled = v) } }
                        InlineSwitch(CinarStrings.t("وضع وضوح الحوارات (Dialogue Boost)", "Dialogue Clarity Mode"), player.dialogueModeEnabled) { v -> onUpdate { it.copy(dialogueModeEnabled = v) } }
                        InlineSwitch(CinarStrings.t("تعزيز الصوت السينمائي افتراضياً", "Default Cinema Audio Boost"), player.audioBoostEnabled) { v -> onUpdate { it.copy(audioBoostEnabled = v) } }
                        InlineSwitch(CinarStrings.t("إظهار مصادر التورنت / P2P", "Show Torrent / P2P Sources"), player.showTorrentSources) { v -> onUpdate { it.copy(showTorrentSources = v) } }
                        InlineSwitch(CinarStrings.t("توفير البيانات وجودة متوازنة", "Data Saver (Balanced Quality)"), player.dataSaver) { v -> onUpdate { it.copy(dataSaver = v, lowNetworkMode = v) } }
                        InlineSwitch(CinarStrings.t("الاستكمال من آخر موضع ومصدر", "Resume Last Position & Source"), player.resumeLastPositionAndSource) { v -> onUpdate { it.copy(resumeLastPositionAndSource = v) } }
                        InlineSwitch(CinarStrings.t("تنبيهات المحتوى قبل التشغيل", "Content Advisory Warnings"), player.contentAdvisoryWarnings) { v -> onUpdate { it.copy(contentAdvisoryWarnings = v) } }
                        InlineSwitch(CinarStrings.t("إضاءة سينمائية محيطة (Ambient)", "Ambient Player Glow"), player.ambientGlow) { v -> onUpdate { it.copy(ambientGlow = v) } }
                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 8.dp))
                        Text(
                            CinarStrings.t("نمط الصوت الافتراضي", "Default Audio Profile"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                CinarAudioPreset.STANDARD,
                                CinarAudioPreset.CINEMA,
                                CinarAudioPreset.DIALOGUE_BOOST,
                                CinarAudioPreset.BASS_SURGE
                            ).forEach { preset ->
                                val selected = player.audioPreset == preset
                                val presetEmoji = when (preset) {
                                    CinarAudioPreset.CINEMA -> "🎬"
                                    CinarAudioPreset.DIALOGUE_BOOST -> "🎙️"
                                    CinarAudioPreset.BASS_SURGE -> "🔊"
                                    CinarAudioPreset.STANDARD -> "🎛️"
                                    CinarAudioPreset.CUSTOM -> "🎼"
                                }
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        onUpdate {
                                            it.copy(
                                                audioPreset = preset,
                                                eqBandsCsv = preset.bandsDb.joinToString(","),
                                                audioBoostEnabled = preset == CinarAudioPreset.CINEMA || preset == CinarAudioPreset.BASS_SURGE,
                                                dialogueModeEnabled = preset == CinarAudioPreset.DIALOGUE_BOOST
                                            )
                                        }
                                    },
                                    leadingIcon = {
                                        CinarGlowEmoji(
                                            emoji = presetEmoji,
                                            sizeSp = 13,
                                            glowSizeDp = 20.dp,
                                            tint = if (selected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground
                                        )
                                    },
                                    label = { Text(CinarStrings.t(preset.labelAr, preset.labelEn)) },
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                                        selectedLabelColor = MaterialTheme.colorScheme.background
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TorrentDebridSubPage(
    onPlayCustomTorrent: (com.example.core.StreamSource) -> Unit,
    onBack: () -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SubPageHeader(
                    CinarStrings.t("التورنت و Debrid", "Torrent & Debrid"),
                    CinarStrings.t(
                        "فتح Magnet و .torrent، إدارة الكاش، وحسابات Real-Debrid و TorBox",
                        "Open Magnet & .torrent, manage cache, and Real-Debrid / TorBox accounts"
                    ),
                    onBack
                )
            }
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    com.example.ui.components.CinarMagnetTorrentCard(onPlaySource = onPlayCustomTorrent)
                }
            }
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    com.example.ui.components.CinarDebridTorrentPanel(onPlayCachedTorrent = onPlayCustomTorrent)
                }
            }
        }
    }
}

@Composable
private fun DataPrivacySubPage(
    networkHealth: NetworkHealthResult?,
    onRunNetworkTest: () -> Unit,
    onClearCache: () -> Unit,
    onClearSearchHistory: () -> Unit,
    onRequestReset: () -> Unit,
    onOpenTorrentDebrid: () -> Unit,
    onBack: () -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 110.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { SubPageHeader(CinarStrings.t("البيانات والاتصال", "Data & Connection"), CinarStrings.t("فحص الخوادم وإدارة الذاكرة المؤقتة", "Test endpoints & manage app cache"), onBack) }
            item {
                SettingsGroupCard {
                    SettingsRowItem(
                        Icons.Rounded.Storage,
                        CinarStrings.t("إدارة التورنت و Debrid والكاش", "Manage Torrent, Debrid & Cache"),
                        CinarStrings.t("افتح روابط Magnet أو .torrent واربط Real-Debrid / TorBox", "Open Magnet/.torrent & configure Debrid"),
                        onClick = onOpenTorrentDebrid
                    )
                }
            }
            item {
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = onRunNetworkTest, shape = RoundedCornerShape(50), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                            CinarGlowIcon(Icons.Rounded.NetworkCheck, contentDescription = null, tint = accentPrimary, iconSize = 18.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(CinarStrings.t("فحص حالة الخوادم (TMDB / TVMaze / Jikan)", "Test Servers (TMDB / TVMaze / Jikan)"), color = MaterialTheme.colorScheme.onBackground)
                        }
                        networkHealth?.let { h ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                CinarMetaPill("TMDB: ${if (h.tmdbReachable) "${h.tmdbLatencyMs}ms" else "احتياطي"}", accent = if (h.tmdbReachable) CinarSuccess else CinarChampagneGold)
                                CinarMetaPill("TVMaze: ${if (h.tvMazeReachable) "${h.tvMazeLatencyMs}ms" else "غير متصل"}", accent = if (h.tvMazeReachable) CinarSuccess else CinarDanger)
                                CinarMetaPill("Jikan: ${if (h.jikanReachable) "${h.jikanLatencyMs}ms" else "غير متصل"}", accent = if (h.jikanReachable) CinarSuccess else CinarDanger)
                            }
                        }
                        OutlinedButton(onClick = onClearCache, shape = RoundedCornerShape(50), border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                            Icon(Icons.Rounded.CleaningServices, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(CinarStrings.t("مسح الذاكرة المؤقتة (Cache)", "Clear Cache"))
                        }
                        OutlinedButton(onClick = onClearSearchHistory, shape = RoundedCornerShape(50), border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                            Icon(Icons.Rounded.DeleteForever, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(CinarStrings.t("مسح سجل البحث", "Clear Search History"))
                        }
                        Button(
                            onClick = onRequestReset,
                            colors = ButtonDefaults.buttonColors(containerColor = CinarDanger),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(CinarStrings.t("إعادة ضبط إعدادات التطبيق", "Reset App Settings"), color = CinarPureWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubPageHeader(title: String, subtitle: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlassCircleIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "رجوع", onBack)
        Column {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun InlineSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
