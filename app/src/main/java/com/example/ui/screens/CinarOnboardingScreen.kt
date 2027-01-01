package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.AnimeFranchise
import com.example.core.CinarStrings
import com.example.core.LocalIsArabic
import com.example.core.MediaItem
import com.example.core.RealAvatarCategory
import com.example.core.RealAvatarOption
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarCrestLogo
import com.example.ui.components.CinarGlowEmoji
import com.example.ui.components.CinarGlowIcon
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarObsidianGlowText
import com.example.ui.components.CinarProfileAvatar
import com.example.ui.components.CinarRealAvatarPicker
import com.example.ui.components.CinarStaggeredReveal
import com.example.ui.components.cinarAnimatedLuxuryBorder
import com.example.ui.components.cinarIsolateHorizontalScroll
import com.example.ui.components.cinarOliveStoneGlowText
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarRoyalGlowText
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.components.cinarViewfinderCorners
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarDanger
import com.example.ui.theme.CinarOliveMuted
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary

private data class OnboardingPosterEntry(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val remoteUrl: String
)

private data class WelcomeBentoItem(
    val emoji: String,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CinarOnboardingScreen(
    initialArabic: Boolean,
    initialGoal: Int,
    realAvatars: List<RealAvatarOption>,
    realAvatarsLoading: Boolean,
    onLoadRealAvatars: (RealAvatarCategory, String) -> Unit,
    onLanguageChange: (Boolean) -> Unit,
    onFinishSelfProfile: (
        displayName: String,
        username: String,
        bio: String,
        avatarResName: String,
        pickedPhotoUri: Uri?,
        avatarRemoteUrl: String?,
        pinCode: String,
        isKidsMode: Boolean,
        selectedGenres: List<String>,
        isArabic: Boolean,
        monthlyGoal: Int
    ) -> Unit,
    franchiseAvatars: Map<String, List<RealAvatarOption>> = emptyMap(),
    loadingFranchiseId: String? = null,
    onLoadFranchise: (AnimeFranchise) -> Unit = {},
    onPreloadFranchises: () -> Unit = {},
    featuredPosters: List<MediaItem> = emptyList()
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val isDarkBg = MaterialTheme.colorScheme.background.luminance() < 0.45f
    val haptic = LocalHapticFeedback.current

    var stage by remember { mutableIntStateOf(0) } // 0 = Welcome Studio, 1 = Profile Studio
    var isArabic by remember(initialArabic) { mutableStateOf(initialArabic) }
    var isSubmitting by remember { mutableStateOf(false) }

    var displayName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var pinCode by remember { mutableStateOf("") }
    var isKidsMode by remember { mutableStateOf(false) }
    var selectedAvatarRes by remember { mutableStateOf("avatar_nuvio_royal") }
    var pickedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var selectedRemoteUrl by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf(false) }

    var selectedGenres by remember { mutableStateOf(setOf("Sci-Fi", "Mystery")) }
    var monthlyGoal by remember(initialGoal) { mutableIntStateOf(initialGoal.coerceIn(1, 60)) }

    BackHandler(enabled = stage > 0) {
        stage--
    }

    val posterEntries = remember(featuredPosters) {
        featuredPosters.mapNotNull { item ->
            val url = (item.posterUrl ?: item.backdropUrl)?.takeIf { it.startsWith("http") } ?: return@mapNotNull null
            OnboardingPosterEntry(
                id = item.id,
                titleAr = item.title,
                titleEn = item.originalTitle.ifBlank { item.title },
                remoteUrl = url
            )
        }.distinctBy { it.id }
    }

    val genreOptions = remember {
        listOf(
            Triple("Sci-Fi", "🚀", "خيال علمي" to "Sci-Fi"),
            Triple("Mystery", "🕵️", "غموض" to "Mystery"),
            Triple("Anime", "⚡", "أنمي" to "Anime"),
            Triple("Action", "🔥", "أكشن" to "Action"),
            Triple("Drama", "🎭", "دراما" to "Drama"),
            Triple("Thriller", "🖤", "إثارة" to "Thriller"),
            Triple("Documentary", "🌍", "وثائقي" to "Documentary"),
            Triple("Comedy", "😄", "كوميديا" to "Comedy"),
            Triple("Fantasy", "🐉", "فانتازيا" to "Fantasy"),
            Triple("Horror", "🕯️", "رعب" to "Horror")
        )
    }

    val welcomeHighlights = remember {
        listOf(
            WelcomeBentoItem(
                emoji = "👤",
                titleAr = "ملف شخصي وهوية خاصة",
                titleEn = "Custom Member Pass",
                descAr = "صور أنمي حقيقية ونجوم السينما وألبومك مع رمز قفل PIN.",
                descEn = "Real anime & star portraits or album photo with optional PIN."
            ),
            WelcomeBentoItem(
                emoji = "🌐",
                titleAr = "شبكات ومنصات مرتّبة",
                titleEn = "Dedicated Studio Hubs",
                descAr = "نتفلكس وHBO وApple TV+ وDisney+ والأنمي في قوائم مستقلة.",
                descEn = "Netflix, HBO, Apple TV+, Disney+ & Anime in curated hubs."
            ),
            WelcomeBentoItem(
                emoji = "🎞️",
                titleAr = "مشغل وترجمة عربية",
                titleEn = "Pro Player & Subtitles",
                descAr = "مزامنة فورية للترجمة وتخصيص كامل للخط واللون والمصادر.",
                descEn = "Instant Arabic subtitle matching with full style customization."
            ),
            WelcomeBentoItem(
                emoji = "✨",
                titleAr = "مزاجك ومكتبتك الذكية",
                titleEn = "Mood Picker & Lists",
                descAr = "اختر فيلم الليلة حسب مزاجك وتابع هدفك الشهري بسهولة.",
                descEn = "Night Roulette picks by mood plus custom watchlists & goals."
            )
        )
    }

    val layoutDir = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalIsArabic provides isArabic,
        LocalLayoutDirection provides layoutDir
    ) {
        CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Minimal Studio Header + Language Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CinarCrestLogo(sizeDp = 44.dp, showGlowRing = true, ringWidth = 1.6.dp)
                        Column {
                            CinarObsidianGlowText(
                                text = if (isArabic) "سينار" else "CINAR",
                                style = cinarRoyalGlowText(
                                    MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = if (isArabic) MaterialTheme.typography.headlineSmall.fontFamily else MaterialTheme.typography.displayLarge.fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = if (isArabic) 0.sp else 2.6.sp
                                    ),
                                    crimsonAlpha = 0.42f,
                                    blurRadius = 12f
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                glowOlive = CinarOliveSoft,
                                glowStone = CinarWarmStone
                            )
                            Text(
                                text = if (isArabic) "استوديو السينما الهادئة" else "Quiet Cinema Studio",
                                style = cinarOliveStoneGlowText(MaterialTheme.typography.labelSmall, isDarkSurface = isDarkBg, oliveAlpha = 0.42f),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    val langInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = {
                            val next = !isArabic
                            isArabic = next
                            onLanguageChange(next)
                        },
                        interactionSource = langInteraction,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .height(48.dp)
                            .cinarPressScale(langInteraction, 0.94f)
                            .testTag("onboarding_language_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CinarGlowIcon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = CinarStrings.t("تبديل اللغة", "Language"),
                                tint = MaterialTheme.colorScheme.onBackground,
                                iconSize = 17.dp
                            )
                            Text(
                                text = if (isArabic) "EN" else "عربي",
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // 2-Step Segmented Studio Bar
                val stepLabels = remember(isArabic) {
                    if (isArabic) listOf("١. البداية", "٢. تصميم ملفك")
                    else listOf("1. Welcome", "2. Profile Studio")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    stepLabels.forEachIndexed { idx, label ->
                        val active = stage == idx
                        val completed = idx < stage
                        val stepInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                if (idx != stage) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    stage = idx
                                }
                            },
                            interactionSource = stepInteraction,
                            shape = RoundedCornerShape(50),
                            color = when {
                                active -> Color(0xFF212B1E)
                                completed -> CinarOliveMuted.copy(alpha = 0.28f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f)
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    active -> CinarOliveSoft
                                    completed -> CinarOliveSoft.copy(alpha = 0.45f)
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .cinarPressScale(stepInteraction, 0.96f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                if (completed) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = CinarOliveSoft,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                }
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (active) FontWeight.Black else FontWeight.SemiBold,
                                    color = if (active || completed) CinarPureWhite else MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                val stageProgress by animateFloatAsState(
                    targetValue = (stage + 1) / 2f,
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMediumLow),
                    label = "onboarding_progress"
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(stageProgress)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(CinarOliveMuted, CinarOliveSoft, CinarPureWhite))),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(CinarPureWhite)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
                AnimatedContent(
                    targetState = stage,
                    transitionSpec = {
                        val forward = targetState >= initialState
                        val dir = if (isRtl) (if (forward) -1 else 1) else (if (forward) 1 else -1)
                        (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                            slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { (it * 0.08f * dir).toInt() } +
                            scaleIn(tween(240), initialScale = 0.985f)) togetherWith
                            (fadeOut(tween(150)) + slideOutHorizontally(tween(160)) { (-it * 0.05f * dir).toInt() })
                    },
                    label = "onboarding_stage"
                ) { currentStage ->
                    when (currentStage) {
                        // STAGE 0: Redesigned Quiet-Luxury Welcome Hero + Bento Showcase
                        0 -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                CinarStaggeredReveal(index = 0) {
                                    CinarLuxuryGlassCard(
                                        shape = RoundedCornerShape(30.dp),
                                        accentPrimary = CinarOliveSoft,
                                        accentSecondary = CinarWarmStone,
                                        containerColor = Color(0xFF0A0C0A),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .cinarAnimatedLuxuryBorder(cornerRadius = 30.dp, borderWidth = 1.5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(332.dp)
                                                .cinarViewfinderCorners(
                                                    color = CinarWarmStone.copy(alpha = 0.45f),
                                                    cornerLength = 16.dp,
                                                    inset = 14.dp,
                                                    strokeWidth = 1.4.dp
                                                )
                                        ) {
                                            AnimatedOnboardingPosterWall(
                                                posters = posterEntries,
                                                isArabic = isArabic,
                                                modifier = Modifier.fillMaxSize()
                                            )

                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.verticalGradient(
                                                            colors = listOf(
                                                                Color(0x96060806),
                                                                Color(0xCF070907),
                                                                Color(0xFA080A08)
                                                            )
                                                        )
                                                    )
                                            )

                                            Column(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 18.dp, vertical = 20.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .size(102.dp)
                                                        .background(
                                                            Brush.radialGradient(
                                                                listOf(
                                                                    CinarOliveSoft.copy(alpha = 0.38f),
                                                                    CinarWarmStone.copy(alpha = 0.16f),
                                                                    Color.Transparent
                                                                )
                                                            ),
                                                            CircleShape
                                                        )
                                                ) {
                                                    CinarCrestLogo(
                                                        sizeDp = 76.dp,
                                                        showGlowRing = true,
                                                        ringWidth = 2.dp,
                                                        modifier = Modifier.cinarShimmerSweep(alpha = 0.16f, durationMillis = 3600)
                                                    )
                                                }
                                                Spacer(Modifier.height(10.dp))
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    CinarMetaPill(
                                                        text = if (isArabic) "أوبسيديان زيتي" else "Quiet Olive Noir",
                                                        accent = CinarOliveSoft,
                                                        onArtwork = true
                                                    )
                                                    CinarMetaPill(
                                                        text = if (isArabic) "تجربة مخصصة" else "Curated Studio",
                                                        accent = CinarChampagneGold,
                                                        onArtwork = true
                                                    )
                                                }
                                                Spacer(Modifier.height(12.dp))
                                                CinarObsidianGlowText(
                                                    text = if (isArabic) "سينما مصمّمة لذوقك" else "Cinema Crafted Around You",
                                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                                                    color = CinarPureWhite,
                                                    glowOlive = CinarOliveSoft,
                                                    glowStone = CinarWarmStone,
                                                    textAlign = TextAlign.Center
                                                )
                                                Spacer(Modifier.height(6.dp))
                                                Text(
                                                    text = if (isArabic)
                                                        "صمّم بطاقة عضويتك واكتشف الأفلام والمسلسلات والأنمي بواجهة هادئة ومشغل احترافي."
                                                    else
                                                        "Design your member pass and explore films, series & anime with serene craft and instant Arabic subs.",
                                                    style = cinarOliveStoneGlowText(MaterialTheme.typography.bodyMedium, isDarkSurface = true, oliveAlpha = 0.36f),
                                                    color = CinarWarmStone,
                                                    textAlign = TextAlign.Center,
                                                    lineHeight = 20.sp
                                                )
                                            }
                                        }
                                    }
                                }

                                // 2x2 Bento Feature Showcase Grid
                                CinarStaggeredReveal(index = 1) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        welcomeHighlights.chunked(2).forEach { pair ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                pair.forEach { card ->
                                                    WelcomeBentoTile(
                                                        item = card,
                                                        isArabic = isArabic,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                CinarGradientButton(
                                    text = if (isArabic) "ابدأ الآن: صمّم ملفك الشخصي" else "Get Started: Build Your Profile",
                                    icon = Icons.Rounded.PlayArrow,
                                    onClick = { stage = 1 },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .cinarShimmerSweep(alpha = 0.09f)
                                )
                            }
                        }

                        // STAGE 1: Fast, Modern Profile Creation Studio
                        1 -> {
                            var showFullAvatarStudio by remember { mutableStateOf(false) }
                            var showExtraIdentity by remember { mutableStateOf(false) }
                            val quickPhotoPicker = rememberLauncherForActivityResult(
                                contract = ActivityResultContracts.PickVisualMedia()
                            ) { uri ->
                                if (uri != null) {
                                    pickedPhotoUri = uri
                                    selectedRemoteUrl = null
                                }
                            }
                            LaunchedEffect(Unit) {
                                onPreloadFranchises()
                                if (realAvatars.isEmpty() && !realAvatarsLoading) {
                                    onLoadRealAvatars(RealAvatarCategory.ALL, "")
                                }
                            }

                            val quickPersonas = remember(isArabic) {
                                listOf(
                                    Triple(Icons.Rounded.Movie, if (isArabic) "عاشق السينما" else "Cinephile", setOf("Drama", "Mystery", "Thriller")),
                                    Triple(Icons.Rounded.Bolt, if (isArabic) "عاشق الأنمي" else "Anime Ace", setOf("Anime", "Action", "Fantasy")),
                                    Triple(Icons.Rounded.RocketLaunch, if (isArabic) "مستكشف الخيال" else "Voyager", setOf("Sci-Fi", "Mystery", "Fantasy"))
                                )
                            }
                            val builtInCrestRes = remember {
                                listOf("avatar_nuvio_royal", "avatar_nuvio_crimson", "avatar_nuvio_gold")
                            }

                            val readinessScore = (
                                (if (displayName.isNotBlank()) 40 else 0) +
                                    (if (pickedPhotoUri != null || selectedRemoteUrl != null || selectedAvatarRes != "avatar_nuvio_royal") 25 else 15) +
                                    (if (selectedGenres.isNotEmpty()) 25 else 0) +
                                    (if (username.isNotBlank() || bio.isNotBlank() || pinCode.length == 4) 10 else 0)
                                ).coerceIn(15, 100)
                            val animatedReadiness by animateFloatAsState(
                                targetValue = readinessScore / 100f,
                                animationSpec = tween(360, easing = FastOutSlowInEasing),
                                label = "profile_readiness"
                            )

                            val tasteDna = remember(selectedGenres, isArabic) {
                                when {
                                    "Anime" in selectedGenres && "Action" in selectedGenres ->
                                        if (isArabic) "هويتك: عاشق العوالم الملحمية" else "DNA: Epic Anime Explorer"
                                    "Mystery" in selectedGenres && "Thriller" in selectedGenres ->
                                        if (isArabic) "هويتك: صياد الألغاز والنهايات الذكية" else "DNA: Mind-Bending Sleuth"
                                    "Sci-Fi" in selectedGenres ->
                                        if (isArabic) "هويتك: مستكشف الفضاء والخيال" else "DNA: Cosmic Visionary"
                                    "Drama" in selectedGenres && "Comedy" in selectedGenres ->
                                        if (isArabic) "هويتك: راعي السهرات الدافئة" else "DNA: Cozy Cinema Curator"
                                    "Horror" in selectedGenres ->
                                        if (isArabic) "هويتك: باحث التشويق الليلي" else "DNA: Midnight Thriller Fan"
                                    else ->
                                        if (isArabic) "هويتك: ذائقة سينمائية متفرّدة" else "DNA: Signature Cinephile"
                                }
                            }

                            val fieldColors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CinarOliveSoft,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedLabelColor = CinarOliveSoft,
                                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                cursorColor = CinarOliveSoft,
                                focusedContainerColor = Color(0xFF0C100C),
                                unfocusedContainerColor = Color(0xFF090B09)
                            )
                            val fieldShape = RoundedCornerShape(16.dp)

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // 1. Live Sculpted Cinema Pass + Integrated 1-Tap Express Personas
                                CinarLuxuryGlassCard(
                                    shape = RoundedCornerShape(26.dp),
                                    accentPrimary = CinarOliveSoft,
                                    accentSecondary = CinarWarmStone,
                                    containerColor = Color(0xFF060806),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .cinarAnimatedLuxuryBorder(cornerRadius = 26.dp, borderWidth = 1.4.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .cinarViewfinderCorners(
                                                color = CinarOliveSoft.copy(alpha = 0.34f),
                                                cornerLength = 12.dp,
                                                inset = 10.dp,
                                                strokeWidth = 1.1.dp
                                            )
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(
                                                        CinarOliveMuted.copy(alpha = 0.22f),
                                                        Color(0xFF060806),
                                                        Color(0xFF0B0E0A)
                                                    )
                                                )
                                            )
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                                            ) {
                                                CinarCrestLogo(sizeDp = 20.dp, showGlowRing = false, ringWidth = 0.8.dp)
                                                Text(
                                                    text = if (isArabic) "بطاقة سينار الفورية" else "CINAR INSTANT PASS",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Black,
                                                    letterSpacing = if (isArabic) 0.2.sp else 1.2.sp,
                                                    color = CinarPureWhite
                                                )
                                            }
                                            CinarMetaPill(
                                                text = if (isArabic) "جاهزية $readinessScore%" else "$readinessScore% Ready",
                                                accent = CinarOliveSoft,
                                                onArtwork = true
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            if (pickedPhotoUri != null) {
                                                AsyncImage(
                                                    model = pickedPhotoUri,
                                                    contentDescription = CinarStrings.t("معاينة الصورة", "Preview"),
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .size(68.dp)
                                                        .clip(CircleShape)
                                                        .border(2.dp, CinarOliveSoft, CircleShape)
                                                )
                                            } else {
                                                CinarProfileAvatar(
                                                    avatarResName = selectedAvatarRes,
                                                    avatarFilePath = null,
                                                    avatarRemoteUrl = selectedRemoteUrl,
                                                    contentDescription = displayName.ifBlank { "Profile" },
                                                    sizeDp = 68.dp,
                                                    borderWidth = 2.dp,
                                                    glowRing = true
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                CinarObsidianGlowText(
                                                    text = displayName.ifBlank { if (isArabic) "اسمك السينمائي" else "Your Cinema Name" },
                                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                                    color = CinarPureWhite,
                                                    glowOlive = CinarOliveSoft,
                                                    glowStone = CinarWarmStone,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                val handlePreview = username.removePrefix("@").ifBlank {
                                                    if (displayName.isNotBlank()) {
                                                        displayName.trim().lowercase().replace(Regex("[^a-z0-9_]"), "_").ifBlank { "cinar_member" }
                                                    } else "cinar_member"
                                                }
                                                Text(
                                                    text = "@$handlePreview • ${if (isArabic) "هدف $monthlyGoal/شهر" else "$monthlyGoal/mo"}" +
                                                        if (pinCode.length == 4) " • PIN" else "",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CinarWarmStone,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    CinarGlowIcon(
                                                        imageVector = Icons.Rounded.AutoAwesome,
                                                        contentDescription = null,
                                                        tint = CinarPureWhite,
                                                        iconSize = 13.dp,
                                                        glowColor = CinarOliveSoft
                                                    )
                                                    Text(
                                                        text = tasteDna,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = CinarOliveSoft,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(Color.White.copy(alpha = 0.08f))
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(animatedReadiness)
                                                    .height(4.dp)
                                                    .clip(RoundedCornerShape(50))
                                                    .background(
                                                        Brush.horizontalGradient(
                                                            listOf(CinarOliveMuted, CinarOliveSoft, CinarPureWhite)
                                                        )
                                                    )
                                            )
                                        }

                                        // 1-Tap Quick Persona Presets tucked directly into the pass
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.cinarIsolateHorizontalScroll()
                                        ) {
                                            items(quickPersonas, key = { it.second }) { (iconVec, label, personaGenres) ->
                                                val isActivePersona = selectedGenres == personaGenres
                                                val presetInteraction = remember { MutableInteractionSource() }
                                                Surface(
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        if (displayName.isBlank()) displayName = label
                                                        if (username.isBlank()) {
                                                            username = when (iconVec) {
                                                                Icons.Rounded.Bolt -> "anime_studio"
                                                                Icons.Rounded.RocketLaunch -> "cosmic_reel"
                                                                else -> "quiet_cinema"
                                                            }
                                                        }
                                                        bio = if (isArabic) "سهرة يومية مع مختارات سينار" else "Curated nights in CINAR"
                                                        selectedGenres = personaGenres
                                                        monthlyGoal = if (iconVec == Icons.Rounded.Bolt) 18 else 12
                                                        nameError = false
                                                    },
                                                    interactionSource = presetInteraction,
                                                    shape = RoundedCornerShape(50),
                                                    color = if (isActivePersona) Color(0xFF1D271A) else Color(0xFF101310),
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (isActivePersona) CinarOliveSoft else CinarOliveSoft.copy(alpha = 0.30f)
                                                    ),
                                                    modifier = Modifier
                                                        .height(48.dp)
                                                        .cinarPressScale(presetInteraction, 0.95f)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 13.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        CinarGlowIcon(
                                                            imageVector = iconVec,
                                                            contentDescription = null,
                                                            tint = CinarPureWhite,
                                                            iconSize = 15.dp,
                                                            glowColor = CinarOliveSoft
                                                        )
                                                        Text(
                                                            text = label,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            color = CinarPureWhite,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // 2. Rapid Identity + Quick Avatar Strip Card
                                CinarLuxuryGlassCard(
                                    shape = RoundedCornerShape(24.dp),
                                    accentPrimary = CinarOliveSoft,
                                    accentSecondary = CinarWarmStone,
                                    containerColor = Color(0xFF070907),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                OnboardingStepBadge("١", "1", isArabic)
                                                Text(
                                                    text = if (isArabic) "الاسم والصورة" else "Name & Avatar",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Black,
                                                    color = CinarPureWhite
                                                )
                                            }
                                            Surface(
                                                onClick = { showExtraIdentity = !showExtraIdentity },
                                                shape = RoundedCornerShape(50),
                                                color = Color(0xFF101410),
                                                border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.36f)),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                    modifier = Modifier.padding(horizontal = 12.dp)
                                                ) {
                                                    CinarGlowIcon(
                                                        imageVector = Icons.Rounded.Tune,
                                                        contentDescription = null,
                                                        tint = CinarPureWhite,
                                                        iconSize = 14.dp,
                                                        glowColor = CinarOliveSoft
                                                    )
                                                    Text(
                                                        text = if (isArabic) "خيارات إضافية" else "More options",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = CinarPureWhite
                                                    )
                                                    Icon(
                                                        imageVector = if (showExtraIdentity) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                                        contentDescription = null,
                                                        tint = CinarOliveSoft,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }

                                        OutlinedTextField(
                                            value = displayName,
                                            onValueChange = { displayName = it.take(30); nameError = false },
                                            label = { Text(if (isArabic) "اسمك المعروض *" else "Display Name *") },
                                            placeholder = { Text(if (isArabic) "اكتب اسمك هنا..." else "Type your name...") },
                                            leadingIcon = {
                                                CinarGlowIcon(
                                                    imageVector = Icons.Rounded.Person,
                                                    contentDescription = null,
                                                    tint = CinarPureWhite,
                                                    iconSize = 19.dp,
                                                    glowColor = CinarOliveSoft
                                                )
                                            },
                                            trailingIcon = {
                                                IconButton(
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        val suggestions = if (isArabic) {
                                                            listOf("باسل", "لينا", "طارق", "زين", "سما", "عمر")
                                                        } else {
                                                            listOf("Noir", "Sora", "Kaito", "Nova", "Zayn", "Mila")
                                                        }
                                                        displayName = suggestions.random()
                                                        nameError = false
                                                    }
                                                ) {
                                                    CinarGlowIcon(
                                                        imageVector = Icons.Rounded.Casino,
                                                        contentDescription = CinarStrings.t("اقتراح اسم", "Suggest name"),
                                                        tint = CinarPureWhite,
                                                        iconSize = 18.dp,
                                                        glowColor = CinarOliveSoft
                                                    )
                                                }
                                            },
                                            isError = nameError,
                                            singleLine = true,
                                            shape = fieldShape,
                                            colors = fieldColors,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("onboarding_name_input")
                                        )

                                        if (nameError) {
                                            Text(
                                                text = if (isArabic) "فضلاً اكتب اسمك لإنشاء ملفك الشخصي" else "Please enter your name to create your profile",
                                                color = CinarDanger,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }

                                        // Horizontal Quick-Avatar Carousel (Instant 1-Tap Pick)
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.cinarIsolateHorizontalScroll()
                                        ) {
                                            item(key = "quick_album") {
                                                Surface(
                                                    onClick = {
                                                        runCatching {
                                                            quickPhotoPicker.launch(
                                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                            )
                                                        }
                                                    },
                                                    shape = CircleShape,
                                                    color = Color(0xFF121712),
                                                    border = BorderStroke(
                                                        1.2.dp,
                                                        if (pickedPhotoUri != null) CinarPureWhite else CinarOliveSoft.copy(alpha = 0.55f)
                                                    ),
                                                    modifier = Modifier
                                                        .size(56.dp)
                                                        .testTag("pick_avatar_album_btn")
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        CinarGlowIcon(
                                                            imageVector = Icons.Rounded.PhotoLibrary,
                                                            contentDescription = CinarStrings.t("اختيار من الألبوم", "Album photo"),
                                                            tint = CinarPureWhite,
                                                            iconSize = 22.dp,
                                                            glowColor = CinarOliveSoft
                                                        )
                                                    }
                                                }
                                            }
                                            items(builtInCrestRes, key = { it }) { crest ->
                                                val chosen = pickedPhotoUri == null && selectedRemoteUrl == null && selectedAvatarRes == crest
                                                Box(
                                                    modifier = Modifier
                                                        .size(56.dp)
                                                        .clip(CircleShape)
                                                        .border(
                                                            width = if (chosen) 2.2.dp else 1.dp,
                                                            color = if (chosen) CinarPureWhite else CinarOliveSoft.copy(alpha = 0.35f),
                                                            shape = CircleShape
                                                        )
                                                        .clickable {
                                                            selectedAvatarRes = crest
                                                            selectedRemoteUrl = null
                                                            pickedPhotoUri = null
                                                        }
                                                        .padding(3.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    CinarProfileAvatar(
                                                        avatarResName = crest,
                                                        avatarFilePath = null,
                                                        avatarRemoteUrl = null,
                                                        contentDescription = crest,
                                                        sizeDp = 50.dp,
                                                        borderWidth = 0.dp,
                                                        glowRing = false
                                                    )
                                                }
                                            }
                                            items(realAvatars.take(10), key = { "q_av_${it.id}" }) { option ->
                                                val chosen = pickedPhotoUri == null && selectedRemoteUrl == option.imageUrl
                                                Box(
                                                    modifier = Modifier
                                                        .size(56.dp)
                                                        .clip(CircleShape)
                                                        .border(
                                                            width = if (chosen) 2.2.dp else 1.dp,
                                                            color = if (chosen) CinarPureWhite else CinarOliveSoft.copy(alpha = 0.38f),
                                                            shape = CircleShape
                                                        )
                                                        .clickable {
                                                            selectedRemoteUrl = option.imageUrl
                                                            pickedPhotoUri = null
                                                        }
                                                        .padding(3.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    AsyncImage(
                                                        model = option.imageUrl,
                                                        contentDescription = option.name,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                                                    )
                                                }
                                            }
                                        }

                                        Surface(
                                            onClick = { showFullAvatarStudio = !showFullAvatarStudio },
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color(0xFF0E130E),
                                            border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.40f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = if (showFullAvatarStudio) {
                                                        CinarStrings.t("إخفاء معرض الشخصيات والأنمي", "Hide Full Avatar Studio")
                                                    } else {
                                                        CinarStrings.t("تصفح جميع الشخصيات والأنمي والبحث", "Browse All Anime & Star Avatars")
                                                    },
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = CinarPureWhite
                                                )
                                                Icon(
                                                    imageVector = if (showFullAvatarStudio) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                                    contentDescription = null,
                                                    tint = CinarOliveSoft,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }

                                        AnimatedVisibility(
                                            visible = showFullAvatarStudio,
                                            enter = expandVertically(tween(220)) + fadeIn(),
                                            exit = shrinkVertically(tween(180)) + fadeOut()
                                        ) {
                                            CinarRealAvatarPicker(
                                                selectedAvatarResName = selectedAvatarRes,
                                                existingFilePath = null,
                                                pickedPhotoUri = pickedPhotoUri,
                                                selectedRemoteUrl = selectedRemoteUrl,
                                                realAvatars = realAvatars,
                                                isLoading = realAvatarsLoading,
                                                displayNamePreview = displayName,
                                                onLoadAvatars = onLoadRealAvatars,
                                                onPickPhotoUri = { uri ->
                                                    pickedPhotoUri = uri
                                                    if (uri != null) selectedRemoteUrl = null
                                                },
                                                onSelectRemoteAvatar = { option ->
                                                    selectedRemoteUrl = option.imageUrl
                                                    pickedPhotoUri = null
                                                },
                                                onSelectBuiltInEmblem = { resKey ->
                                                    selectedAvatarRes = resKey
                                                    selectedRemoteUrl = null
                                                    pickedPhotoUri = null
                                                },
                                                franchiseAvatars = franchiseAvatars,
                                                loadingFranchiseId = loadingFranchiseId,
                                                onLoadFranchise = onLoadFranchise,
                                                onPreloadFranchises = onPreloadFranchises
                                            )
                                        }

                                        // Collapsible Optional Handle, Bio, PIN & Kids Mode
                                        AnimatedVisibility(
                                            visible = showExtraIdentity,
                                            enter = expandVertically(tween(220)) + fadeIn(),
                                            exit = shrinkVertically(tween(180)) + fadeOut()
                                        ) {
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.padding(top = 4.dp)
                                            ) {
                                                OutlinedTextField(
                                                    value = username,
                                                    onValueChange = { username = it.filter { c -> c.isLetterOrDigit() || c == '_' }.take(20) },
                                                    label = { Text(if (isArabic) "اسم المستخدم (@ اختياري)" else "Username (@ optional)") },
                                                    placeholder = { Text("cinema_lover") },
                                                    singleLine = true,
                                                    shape = fieldShape,
                                                    colors = fieldColors,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                OutlinedTextField(
                                                    value = bio,
                                                    onValueChange = { bio = it.take(100) },
                                                    label = { Text(if (isArabic) "نبذة عن ذوقك (اختياري)" else "Short Bio (optional)") },
                                                    placeholder = { Text(if (isArabic) "أحب أفلام الغموض والأنمي" else "Mystery & anime fan") },
                                                    maxLines = 2,
                                                    shape = fieldShape,
                                                    colors = fieldColors,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                OutlinedTextField(
                                                    value = pinCode,
                                                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinCode = it },
                                                    label = { Text(if (isArabic) "رمز قفل PIN من 4 أرقام (اختياري)" else "Optional 4-digit PIN") },
                                                    leadingIcon = {
                                                        CinarGlowIcon(
                                                            imageVector = Icons.Rounded.Lock,
                                                            contentDescription = null,
                                                            tint = CinarPureWhite,
                                                            iconSize = 18.dp,
                                                            glowColor = CinarOliveSoft
                                                        )
                                                    },
                                                    visualTransformation = PasswordVisualTransformation(),
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                                    singleLine = true,
                                                    shape = fieldShape,
                                                    colors = fieldColors,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(48.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        CinarGlowIcon(
                                                            imageVector = Icons.Rounded.ChildCare,
                                                            contentDescription = null,
                                                            tint = CinarPureWhite,
                                                            iconSize = 20.dp,
                                                            glowColor = CinarOliveSoft
                                                        )
                                                        Text(
                                                            text = if (isArabic) "تفعيل وضع الأطفال" else "Kids Mode",
                                                            fontWeight = FontWeight.Bold,
                                                            color = CinarPureWhite
                                                        )
                                                    }
                                                    Switch(checked = isKidsMode, onCheckedChange = { isKidsMode = it })
                                                }
                                            }
                                        }
                                    }
                                }

                                // 3. Favorite Genres & Monthly Goal (Clean & Fast)
                                CinarLuxuryGlassCard(
                                    shape = RoundedCornerShape(24.dp),
                                    accentPrimary = CinarOliveSoft,
                                    accentSecondary = CinarWarmStone,
                                    containerColor = Color(0xFF070907),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                OnboardingStepBadge("٢", "2", isArabic)
                                                Text(
                                                    text = if (isArabic) "ذوقك وهدفك الشهري" else "Taste & Monthly Goal",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Black,
                                                    color = CinarPureWhite
                                                )
                                            }
                                            CinarMetaPill(
                                                text = "${selectedGenres.size} " + if (isArabic) "مختار" else "picked",
                                                accent = CinarOliveSoft
                                            )
                                        }

                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            genreOptions.forEach { (key, emoji, labels) ->
                                                val selected = key in selectedGenres
                                                val chipInteraction = remember { MutableInteractionSource() }
                                                val chipBg by animateColorAsState(
                                                    if (selected) Color(0xFF1F2A1C) else Color(0xFF0E110E),
                                                    tween(180),
                                                    label = "onb_genre_bg_$key"
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = chipBg,
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (selected) CinarOliveSoft else Color.White.copy(alpha = 0.14f)
                                                    ),
                                                    modifier = Modifier
                                                        .height(48.dp)
                                                        .cinarPressScale(chipInteraction, 0.94f)
                                                        .clickable(
                                                            interactionSource = chipInteraction,
                                                            indication = LocalIndication.current
                                                        ) {
                                                            selectedGenres = if (selected && selectedGenres.size > 1) selectedGenres - key else selectedGenres + key
                                                        }
                                                        .testTag("onboarding_genre_$key")
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 12.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        CinarGlowEmoji(
                                                            emoji = emoji,
                                                            sizeSp = 14,
                                                            glowSizeDp = 22.dp,
                                                            tint = CinarPureWhite
                                                        )
                                                        Text(
                                                            text = if (isArabic) labels.first else labels.second,
                                                            color = if (selected) CinarPureWhite else CinarWarmStone,
                                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                                            style = MaterialTheme.typography.labelLarge
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // Sleek Compact Monthly Goal Bar
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = Color(0xFF0C100C),
                                            border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.30f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = if (isArabic) "الهدف الشهري" else "Monthly Goal",
                                                    fontWeight = FontWeight.Bold,
                                                    color = CinarPureWhite,
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    IconButton(
                                                        onClick = {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            if (monthlyGoal > 1) monthlyGoal--
                                                        },
                                                        modifier = Modifier.testTag("onboarding_goal_minus")
                                                    ) {
                                                        Icon(Icons.Rounded.Remove, contentDescription = CinarStrings.t("تقليل", "Decrease"), tint = CinarPureWhite)
                                                    }
                                                    Text(
                                                        text = "$monthlyGoal",
                                                        style = MaterialTheme.typography.titleLarge,
                                                        fontWeight = FontWeight.Black,
                                                        color = CinarPureWhite
                                                    )
                                                    IconButton(
                                                        onClick = {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            if (monthlyGoal < 60) monthlyGoal++
                                                        },
                                                        modifier = Modifier.testTag("onboarding_goal_plus")
                                                    ) {
                                                        Icon(Icons.Rounded.Add, contentDescription = CinarStrings.t("زيادة", "Increase"), tint = CinarPureWhite)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                if (nameError) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = CinarDanger.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, CinarDanger.copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (isArabic) "أدخل اسمك المعروض في الحقل أعلاه للبدء" else "Enter your display name above to continue",
                                            color = CinarDanger,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = { stage = 0 },
                                        border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.40f)),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.height(52.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = CinarStrings.t("رجوع", "Back"),
                                            tint = CinarPureWhite
                                        )
                                    }
                                    CinarGradientButton(
                                        text = if (isArabic) "ابدأ الآن بملف «${displayName.ifBlank { "مشاهد" }}»" else "Start as ${displayName.ifBlank { "Viewer" }}",
                                        icon = Icons.Rounded.Star,
                                        enabled = !isSubmitting,
                                        onClick = {
                                            if (isSubmitting) return@CinarGradientButton
                                            if (displayName.isBlank()) {
                                                nameError = true
                                            } else {
                                                isSubmitting = true
                                                onFinishSelfProfile(
                                                    displayName,
                                                    username,
                                                    bio,
                                                    selectedAvatarRes,
                                                    pickedPhotoUri,
                                                    selectedRemoteUrl,
                                                    pinCode,
                                                    isKidsMode,
                                                    selectedGenres.toList(),
                                                    isArabic,
                                                    monthlyGoal
                                                )
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .cinarShimmerSweep(alpha = 0.08f)
                                            .testTag("onboarding_start_button")
                                    )
                                }
                            }
                        }
                    }
                }

                if (stage == 0) {
                    TextButton(
                        onClick = { stage = 1 },
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .height(48.dp)
                            .testTag("onboarding_skip_button")
                    ) {
                        Text(
                            text = CinarStrings.t("تخطي المقدمة لإنشاء ملفك", "Skip intro to build profile"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "© CINAR — جميع الحقوق محفوظة لـ سينار",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun WelcomeBentoTile(
    item: WelcomeBentoItem,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    CinarLuxuryGlassCard(
        shape = RoundedCornerShape(22.dp),
        accentPrimary = CinarOliveSoft,
        accentSecondary = CinarWarmStone,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CinarGlowEmoji(emoji = item.emoji, sizeSp = 22, glowSizeDp = 38.dp)
            Text(
                text = if (isArabic) item.titleAr else item.titleEn,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isArabic) item.descAr else item.descEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 17.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AnimatedOnboardingPosterWall(
    posters: List<OnboardingPosterEntry>,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val drift = 0.5f
    val topRow = remember(posters) {
        if (posters.isEmpty()) emptyList()
        else buildList { while (size < 8) addAll(posters) }.take(8)
    }
    val bottomRow = remember(posters) {
        if (posters.isEmpty()) emptyList()
        else buildList {
            val rev = posters.reversed()
            while (size < 8) addAll(rev)
        }.take(8)
    }

    Column(
        modifier = modifier
            .clipToBounds()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (posters.isEmpty()) {
            repeat(2) { rowIdx ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.graphicsLayer {
                        translationX = if (rowIdx == 0) -drift * 100f else -(1f - drift) * 100f
                    }
                ) {
                    repeat(6) { idx ->
                        MiniWallSkeletonCard(tiltDeg = if ((idx + rowIdx) % 2 == 0) -1.0f else 1.0f)
                    }
                }
            }
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.graphicsLayer { translationX = -drift * 140f }
            ) {
                topRow.forEachIndexed { idx, entry ->
                    MiniWallPosterCard(entry = entry, isArabic = isArabic, tiltDeg = if (idx % 2 == 0) -1.2f else 1.2f)
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.graphicsLayer { translationX = -(1f - drift) * 140f }
            ) {
                bottomRow.forEachIndexed { idx, entry ->
                    MiniWallPosterCard(entry = entry, isArabic = isArabic, tiltDeg = if (idx % 2 == 0) 1.2f else -1.2f)
                }
            }
        }
    }
}

@Composable
private fun MiniWallSkeletonCard(tiltDeg: Float) {
    Box(
        modifier = Modifier
            .width(96.dp)
            .height(142.dp)
            .graphicsLayer { rotationZ = tiltDeg }
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF111411), Color(0xFF181C17), Color(0xFF0E110E))
                )
            )
            .border(0.8.dp, CinarOliveSoft.copy(alpha = 0.24f), RoundedCornerShape(16.dp))
            .cinarShimmerSweep(alpha = 0.08f, durationMillis = 2400)
    )
}

@Composable
private fun MiniWallPosterCard(
    entry: OnboardingPosterEntry,
    isArabic: Boolean,
    tiltDeg: Float
) {
    Box(
        modifier = Modifier
            .width(96.dp)
            .height(142.dp)
            .graphicsLayer { rotationZ = tiltDeg }
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF10130F))
            .border(0.9.dp, CinarOliveSoft.copy(alpha = 0.36f), RoundedCornerShape(16.dp))
    ) {
        AsyncImage(
            model = entry.remoteUrl,
            contentDescription = if (isArabic) entry.titleAr else entry.titleEn,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun OnboardingStepBadge(
    labelAr: String,
    labelEn: String,
    isArabic: Boolean
) {
    Surface(
        shape = CircleShape,
        color = Color(0xFF21281E),
        border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.65f)),
        modifier = Modifier.size(26.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = if (isArabic) labelAr else labelEn,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Black,
                color = CinarPureWhite
            )
        }
    }
}
