package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.AnimeFranchise
import com.example.core.CinarStrings
import com.example.core.MediaItem
import com.example.core.RealAvatarCategory
import com.example.core.RealAvatarOption
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarCrestLogo
import com.example.ui.components.CinarGlowEmoji
import com.example.ui.components.CinarGlowIcon
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarGuideSimulatorStage
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarObsidianGlowText
import com.example.ui.components.CinarProfileAvatar
import com.example.ui.components.CinarRealAvatarPicker
import com.example.ui.components.CinarStaggeredReveal
import com.example.ui.components.GuidePosterSample
import com.example.ui.components.cinarAnimatedLuxuryBorder
import com.example.ui.components.cinarIsolateHorizontalScroll
import com.example.ui.components.cinarOliveStoneGlowText
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarQuietTexture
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
import com.example.ui.theme.LocalCinarReducedMotion

private data class OnboardingPosterEntry(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val tag: String,
    val rating: String,
    val remoteUrl: String
)

private data class InteractiveMenuLesson(
    val id: String,
    val icon: ImageVector,
    val titleAr: String,
    val titleEn: String,
    val badgeAr: String,
    val badgeEn: String,
    val summaryAr: String,
    val summaryEn: String,
    val actionStepsAr: List<String>,
    val actionStepsEn: List<String>,
    val previewPillsAr: List<String>,
    val previewPillsEn: List<String>,
    val interactiveTipAr: String,
    val interactiveTipEn: String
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

    var stage by remember { mutableIntStateOf(0) } // 0 = Welcome, 1 = Build Your Profile, 2 = Interactive Menu & List Guide
    var isArabic by remember(initialArabic) { mutableStateOf(initialArabic) }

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
                tag = item.genres.firstOrNull() ?: item.type.labelEn,
                rating = if (item.rating > 0.0) String.format("%.1f", item.rating) else "HD",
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

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Editorial Top Header + Language Switch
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
                            text = if (isArabic) "سينما هادئة بالأوبسيديان والزيتي الحجري" else "Quiet Obsidian & Olive Stone Cinema",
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
                        CinarGlowIcon(Icons.Rounded.Language, contentDescription = CinarStrings.t("تبديل اللغة", "Language"), tint = MaterialTheme.colorScheme.onBackground, iconSize = 17.dp)
                        Text(if (isArabic) "EN" else "عربي", color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Interactive 3-Step Indicator Bar
            val stepLabels = remember(isArabic) {
                if (isArabic) listOf("١. البداية", "٢. ملفك الشخصي", "٣. دليل القوائم")
                else listOf("1. Welcome", "2. Your Profile", "3. Lists Guide")
            }
            val stepHaptic = LocalHapticFeedback.current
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
                            if (idx <= stage || (idx == 2 && displayName.isNotBlank())) {
                                stepHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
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
                            .cinarPressScale(stepInteraction, 0.95f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        ) {
                            if (completed) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = CinarOliveSoft,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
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
                targetValue = (stage + 1) / 3f,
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

            Spacer(Modifier.height(14.dp))

            val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
            AnimatedContent(
                targetState = stage,
                transitionSpec = {
                    val forward = targetState >= initialState
                    val dir = if (isRtl) (if (forward) -1 else 1) else (if (forward) 1 else -1)
                    (fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { (it * 0.10f * dir).toInt() } +
                        scaleIn(tween(260), initialScale = 0.985f)) togetherWith
                        (fadeOut(tween(170)) + slideOutHorizontally(tween(180)) { (-it * 0.06f * dir).toInt() })
                },
                label = "onboarding_stage"
            ) { currentStage ->
                when (currentStage) {
                    // STAGE 0: Animated Cinema Poster Wall Welcome
                    0 -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CinarStaggeredReveal(index = 0) {
                                CinarLuxuryGlassCard(
                                    shape = RoundedCornerShape(28.dp),
                                    accentPrimary = CinarOliveSoft,
                                    accentSecondary = CinarWarmStone,
                                    containerColor = Color(0xFF0A0C0A),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .cinarAnimatedLuxuryBorder(cornerRadius = 28.dp, borderWidth = 1.5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(318.dp)
                                            .cinarViewfinderCorners(
                                                color = CinarWarmStone.copy(alpha = 0.48f),
                                                cornerLength = 16.dp,
                                                inset = 12.dp,
                                                strokeWidth = 1.4.dp
                                            )
                                    ) {
                                        AnimatedOnboardingPosterWall(
                                            posters = posterEntries,
                                            isArabic = isArabic,
                                            modifier = Modifier.fillMaxSize()
                                        )

                                        // Quiet Velvet Scrim so Crest & Luminous Typography pop with zero distraction
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(
                                                            Color(0x99060806),
                                                            Color(0xCC070907),
                                                            Color(0xF5080A08)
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
                                                    .size(106.dp)
                                                    .background(
                                                        Brush.radialGradient(
                                                            listOf(
                                                                CinarOliveSoft.copy(alpha = 0.36f),
                                                                CinarWarmStone.copy(alpha = 0.16f),
                                                                Color.Transparent
                                                            )
                                                        ),
                                                        CircleShape
                                                    )
                                            ) {
                                                CinarCrestLogo(
                                                    sizeDp = 78.dp,
                                                    showGlowRing = true,
                                                    ringWidth = 2.dp,
                                                    modifier = Modifier.cinarShimmerSweep(alpha = 0.16f, durationMillis = 3600)
                                                )
                                            }
                                            Spacer(Modifier.height(8.dp))
                                            // Anamorphic olive-ivory signature hairline divider
                                            Box(
                                                modifier = Modifier
                                                    .width(96.dp)
                                                    .height(1.2.dp)
                                                    .background(
                                                        Brush.horizontalGradient(
                                                            listOf(
                                                                Color.Transparent,
                                                                CinarOliveSoft.copy(alpha = 0.85f),
                                                                CinarPureWhite.copy(alpha = 0.75f),
                                                                CinarWarmStone.copy(alpha = 0.6f),
                                                                Color.Transparent
                                                            )
                                                        )
                                                    )
                                            )
                                            Spacer(Modifier.height(10.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                CinarMetaPill(if (isArabic) "أوبسيديان فاخر" else "Quiet Obsidian", accent = CinarOliveSoft, onArtwork = true)
                                                CinarMetaPill(if (isArabic) "زيتي حجري" else "Olive & Stone", accent = CinarWarmStone, onArtwork = true)
                                            }
                                            Spacer(Modifier.height(10.dp))
                                            CinarObsidianGlowText(
                                                text = if (isArabic) "أهلاً بك في سينار" else "Welcome to CINAR",
                                                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
                                                color = CinarPureWhite,
                                                glowOlive = CinarOliveSoft,
                                                glowStone = CinarWarmStone,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = if (isArabic)
                                                    "بوابتك الهادئة للأفلام والمسلسلات والأنمي.\nبوسترات حية، قوائم ذكية، ومشغل بترجمة فورية."
                                                else
                                                    "Your serene gateway to Movies, Series & Anime.\nLiving posters, curated hubs & instant subtitles.",
                                                style = cinarOliveStoneGlowText(MaterialTheme.typography.bodyMedium, isDarkSurface = true, oliveAlpha = 0.40f),
                                                color = CinarWarmStone,
                                                textAlign = TextAlign.Center,
                                                lineHeight = 20.sp
                                            )
                                        }
                                    }
                                }
                            }

                            CinarStaggeredReveal(index = 1) {
                                CinarLuxuryGlassCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        OnboardingBulletRow(
                                            emoji = "👤",
                                            title = if (isArabic) "ملفك بلمستك الخاصة" else "Your Custom Profile",
                                            desc = if (isArabic) "اختر شخصيتك من الأنمي أو نجوم السينما أو ألبومك مع رمز قفل اختياري." else "Pick an anime hero, movie star, or album photo with optional PIN."
                                        )
                                        OnboardingBulletRow(
                                            emoji = "🌐",
                                            title = if (isArabic) "شبكات مخصصة بكل تصنيف" else "Dedicated Network Hubs",
                                            desc = if (isArabic) "تصفّح نتفلكس وHBO وApple TV+ وDisney+ والأنمي بقوائمها الخاصة." else "Browse Netflix, HBO, Apple TV+, Disney+ & Anime in dedicated hubs."
                                        )
                                        OnboardingBulletRow(
                                            emoji = "🎞️",
                                            title = if (isArabic) "مشغل احترافي + دليل تفاعلي" else "Pro Player + Interactive Guide",
                                            desc = if (isArabic) "ترجمة عربية تلقائية وتعلم سريع لكيفية ترتيب قوائمك وتجميلها." else "Auto Arabic subtitles plus an interactive tour of every CINAR list."
                                        )
                                    }
                                }
                            }

                            // Flowing Live Cinema Poster Strip at the bottom of Stage 0
                            FlowingBottomPosterMarquee(posters = posterEntries, isArabic = isArabic)

                            CinarGradientButton(
                                text = if (isArabic) "ابدأ: صمّم ملفك الشخصي الآن" else "Next: Create Your Profile",
                                icon = Icons.Rounded.PlayArrow,
                                onClick = { stage = 1 },
                                modifier = Modifier.fillMaxWidth().cinarShimmerSweep(alpha = 0.09f)
                            )
                        }
                    }

                    // STAGE 1: Build Your Own Profile (Fixed Light/Dark contrast + Olive-Stone Glow)
                    1 -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Live Matte Obsidian Cinema Member Pass Card
                            CinarLuxuryGlassCard(
                                shape = RoundedCornerShape(26.dp),
                                accentPrimary = CinarOliveSoft,
                                accentSecondary = CinarWarmStone,
                                containerColor = Color(0xFF070807),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .cinarAnimatedLuxuryBorder(cornerRadius = 26.dp, borderWidth = 1.2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF070807))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(CinarOliveMuted.copy(alpha = 0.22f), Color(0xFF070807), Color.Transparent)
                                                )
                                            )
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(11.dp)
                                    ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                            CinarCrestLogo(sizeDp = 22.dp, showGlowRing = false, ringWidth = 0.8.dp)
                                            Text(
                                                text = if (isArabic) "عضوية سينار • CINAR PASS" else "CINAR MEMBER PASS",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = if (isArabic) 0.2.sp else 1.4.sp,
                                                color = CinarChampagneGold
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color(0xFF111511),
                                            border = BorderStroke(0.7.dp, CinarOliveSoft.copy(alpha = 0.40f))
                                        ) {
                                            Text(
                                                text = if (isArabic) "مباشر" else "LIVE",
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = CinarOliveSoft,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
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
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                text = if (isArabic) "معاينة بطاقة ملفك" else "LIVE PROFILE CARD",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CinarOliveSoft,
                                                fontWeight = FontWeight.Bold
                                            )
                                            CinarObsidianGlowText(
                                                text = displayName.ifBlank { if (isArabic) "ملفك الشخصي الجديد" else "Your New Profile" },
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                                color = CinarPureWhite,
                                                glowOlive = CinarOliveSoft,
                                                glowStone = CinarWarmStone,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = buildString {
                                                    if (username.isNotBlank()) append("@${username.removePrefix("@")} • ")
                                                    append(if (isArabic) "هدف $monthlyGoal/شهر" else "$monthlyGoal/mo goal")
                                                    if (pinCode.length == 4) append(if (isArabic) " • محمي" else " • PIN")
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CinarWarmStone,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        CinarGlowEmoji(emoji = if (isKidsMode) "🧸" else "🎬", sizeSp = 22)
                                    }
                                    val readinessScore = (
                                        (if (displayName.isNotBlank()) 35 else 0) +
                                            (if (pickedPhotoUri != null || selectedRemoteUrl != null || selectedAvatarRes != "avatar_nuvio_royal") 25 else 10) +
                                            (if (selectedGenres.isNotEmpty()) 25 else 0) +
                                            (if (username.isNotBlank() || bio.isNotBlank() || pinCode.length == 4) 15 else 0)
                                        ).coerceIn(10, 100)
                                    val animatedReadiness by animateFloatAsState(
                                        targetValue = readinessScore / 100f,
                                        animationSpec = tween(420, easing = FastOutSlowInEasing),
                                        label = "profile_readiness"
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isArabic) "بطاقة عضو سينار • CINAR PASS" else "CINAR MEMBER PASS",
                                            style = MaterialTheme.typography.labelSmall,
                                            letterSpacing = if (isArabic) 0.2.sp else 1.4.sp,
                                            color = CinarChampagneGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                        CinarMetaPill(
                                            text = if (isArabic) "جاهزية $readinessScore%" else "$readinessScore% Ready",
                                            accent = if (readinessScore >= 85) CinarOliveSoft else CinarWarmStone,
                                            onArtwork = true
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(Color.White.copy(alpha = 0.10f))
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
                                    if (selectedGenres.isNotEmpty()) {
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
                                                    if (isArabic) "هويتك: باحث التشويق والغموض الليلي" else "DNA: Midnight Thriller Fan"
                                                else ->
                                                    if (isArabic) "هويتك: ذائقة سينمائية متفرّدة" else "DNA: Signature Cinephile"
                                            }
                                        }
                                        AnimatedContent(
                                            targetState = tasteDna,
                                            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
                                            label = "taste_dna_strip"
                                        ) { dna ->
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(Color(0xFF171E14))
                                                    .border(0.8.dp, CinarOliveSoft.copy(alpha = 0.36f), RoundedCornerShape(12.dp))
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                CinarGlowEmoji(emoji = "✨", sizeSp = 13, glowSizeDp = 20.dp, tint = CinarOliveSoft)
                                                Text(
                                                    text = dna,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = CinarPureWhite,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.animateContentSize()
                                        ) {
                                            selectedGenres.take(4).forEach { key ->
                                                val match = genreOptions.firstOrNull { it.first == key }
                                                val label = match?.let { if (isArabic) it.third.first else it.third.second } ?: key
                                                CinarMetaPill(label, accent = CinarOliveSoft, onArtwork = true)
                                            }
                                            if (isKidsMode) {
                                                CinarMetaPill(if (isArabic) "وضع الأطفال" else "Kids", accent = CinarPureWhite, onArtwork = true)
                                            }
                                        }
                                    }
                                    }
                                }
                            }

                            // Real Non-AI Avatar Picker
                            CinarLuxuryGlassCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OnboardingStepBadge("١", "1", isArabic, accentPrimary, accentSecondary)
                                        CinarObsidianGlowText(
                                            text = if (isArabic) "اختر صورتك (أنمي، نجوم السينما، أو ألبومك)" else "Pick Your Avatar (Anime, Stars, or Album)",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = MaterialTheme.colorScheme.onBackground,
                                            glowOlive = CinarOliveSoft
                                        )
                                    }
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
                            }

                            // Personal Details Form
                            CinarLuxuryGlassCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OnboardingStepBadge("٢", "2", isArabic, accentPrimary, accentSecondary)
                                        CinarObsidianGlowText(
                                            text = if (isArabic) "بياناتك الشخصية" else "Your Profile Details",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = MaterialTheme.colorScheme.onBackground,
                                            glowOlive = CinarOliveSoft
                                        )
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
                                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.54f),
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.34f)
                                    )
                                    val fieldShape = RoundedCornerShape(16.dp)
                                    OutlinedTextField(
                                        value = displayName,
                                        onValueChange = { displayName = it.take(30); nameError = false },
                                        label = { Text(if (isArabic) "اسمك المعروض *" else "Display Name *") },
                                        placeholder = { Text(if (isArabic) "اكتب اسمك هنا..." else "Type your name...") },
                                        isError = nameError,
                                        singleLine = true,
                                        shape = fieldShape,
                                        colors = fieldColors,
                                        modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input")
                                    )
                                    if (nameError) {
                                        Text(
                                            text = if (isArabic) "فضلاً اكتب اسمك لإنشاء ملفك الشخصي" else "Please enter your name to create your profile",
                                            color = CinarDanger,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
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
                                    val profileHaptic = LocalHapticFeedback.current
                                    val bioSamples = remember(isArabic) {
                                        if (isArabic) listOf(
                                            "سهرة هادئة مع روائع السينما" to "quiet_cinema",
                                            "عاشق الغموض والنهايات الصادمة" to "noir_mind",
                                            "أنمي أسطوري وجودة فاخرة" to "anime_vault",
                                            "من الخيال العلمي إلى الكلاسيكيات" to "cosmic_reel"
                                        ) else listOf(
                                            "Quiet nights & timeless films" to "quiet_cinema",
                                            "Mind-bending noir & twists" to "noir_mind",
                                            "Curated anime & visual craft" to "anime_vault",
                                            "From cosmic sci-fi to classics" to "cosmic_reel"
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Surface(
                                            onClick = {
                                                profileHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                val pick = bioSamples.random()
                                                bio = pick.first
                                                if (username.isBlank()) username = pick.second
                                            },
                                            shape = RoundedCornerShape(50),
                                            color = Color(0xFF1A2216),
                                            border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.45f)),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Casino,
                                                    contentDescription = null,
                                                    tint = CinarOliveSoft,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = if (isArabic) "اقترح لي معرّف ونبذة" else "Suggest handle & bio",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = CinarPureWhite
                                                )
                                            }
                                        }
                                    }
                                    OutlinedTextField(
                                        value = pinCode,
                                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinCode = it },
                                        label = { Text(if (isArabic) "رمز قفل PIN من 4 أرقام (اختياري)" else "Optional 4-digit PIN") },
                                        visualTransformation = PasswordVisualTransformation(),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                        singleLine = true,
                                        shape = fieldShape,
                                        colors = fieldColors,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            CinarGlowIcon(Icons.Rounded.ChildCare, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground, iconSize = 20.dp)
                                            Text(
                                                if (isArabic) "تفعيل وضع الأطفال" else "Kids Mode",
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                        }
                                        Switch(checked = isKidsMode, onCheckedChange = { isKidsMode = it })
                                    }
                                }
                            }

                            // Favorite Genres & Monthly Goal
                            CinarLuxuryGlassCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OnboardingStepBadge("٣", "3", isArabic, accentPrimary, accentSecondary)
                                        CinarObsidianGlowText(
                                            text = if (isArabic) "التصنيفات المفضلة وهدفك الشهري" else "Favorite Genres & Monthly Goal",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = MaterialTheme.colorScheme.onBackground,
                                            glowOlive = CinarOliveSoft
                                        )
                                    }
                                    val presetHaptic = LocalHapticFeedback.current
                                    val archetypes = remember(isArabic) {
                                        listOf(
                                            Triple(
                                                "⚡" to (if (isArabic) "عاشق الأنمي" else "Anime Fan"),
                                                setOf("Anime", "Action", "Fantasy"),
                                                18 to (if (isArabic) "أعيش مع الأنمي والعوالم الملحمية" else "Anime & epic animated worlds")
                                            ),
                                            Triple(
                                                "🕵️" to (if (isArabic) "محقق الغموض" else "Mystery Sleuth"),
                                                setOf("Mystery", "Thriller", "Drama"),
                                                14 to (if (isArabic) "أعشق الألغاز والنهايات الصادمة" else "Mind-bending mysteries & twists")
                                            ),
                                            Triple(
                                                "🚀" to (if (isArabic) "مستكشف الخيال" else "Sci-Fi Explorer"),
                                                setOf("Sci-Fi", "Fantasy", "Mystery"),
                                                12 to (if (isArabic) "الفضاء والخيال العلمي البصري" else "Cosmic sci-fi & visionary cinema")
                                            ),
                                            Triple(
                                                "🌙" to (if (isArabic) "سهرة هادئة" else "Cozy Night"),
                                                setOf("Drama", "Comedy", "Documentary"),
                                                8 to (if (isArabic) "سينما دافئة وهادئة آخر الليل" else "Warm, reflective evening films")
                                            )
                                        )
                                    }
                                    Text(
                                        text = if (isArabic) "قوالب ذوق سريعة (تضبط اختياراتك بلمسة):" else "Quick taste presets (tap to pre-fill):",
                                        style = cinarOliveStoneGlowText(MaterialTheme.typography.labelSmall, isDarkSurface = isDarkBg),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        contentPadding = PaddingValues(vertical = 2.dp),
                                        modifier = Modifier.cinarIsolateHorizontalScroll()
                                    ) {
                                        items(archetypes) { (emojiAndLabel, presetGenres, goalAndBio) ->
                                            val (presetEmoji, presetLabel) = emojiAndLabel
                                            val isPresetMatch = selectedGenres == presetGenres
                                            val presetInteraction = remember { MutableInteractionSource() }
                                            val presetBg by animateColorAsState(
                                                if (isPresetMatch) Color(0xFF232C1E) else MaterialTheme.colorScheme.surfaceContainer,
                                                tween(200),
                                                label = "preset_bg_$presetLabel"
                                            )
                                            Surface(
                                                onClick = {
                                                    presetHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    selectedGenres = presetGenres
                                                    monthlyGoal = goalAndBio.first
                                                    bio = goalAndBio.second
                                                },
                                                interactionSource = presetInteraction,
                                                shape = RoundedCornerShape(50),
                                                color = presetBg,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (isPresetMatch) CinarOliveSoft else MaterialTheme.colorScheme.outlineVariant
                                                ),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .cinarPressScale(presetInteraction, 0.94f)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    modifier = Modifier.padding(horizontal = 14.dp)
                                                ) {
                                                    CinarGlowEmoji(
                                                        emoji = presetEmoji,
                                                        sizeSp = 14,
                                                        glowSizeDp = 22.dp,
                                                        tint = if (isPresetMatch) CinarPureWhite else MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = presetLabel,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = if (isPresetMatch) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isPresetMatch) CinarPureWhite else MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        genreOptions.forEach { (key, emoji, labels) ->
                                            val selected = key in selectedGenres
                                            val chipInteraction = remember { MutableInteractionSource() }
                                            val chipBg by animateColorAsState(
                                                if (selected) Color(0xFF21291F) else MaterialTheme.colorScheme.surfaceContainer,
                                                tween(200),
                                                label = "onb_genre_bg_$key"
                                            )
                                            val chipFg = if (selected) CinarPureWhite else MaterialTheme.colorScheme.onSurface
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = chipBg,
                                                border = BorderStroke(1.dp, if (selected) CinarOliveSoft else MaterialTheme.colorScheme.outlineVariant),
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
                                                    CinarGlowEmoji(emoji = emoji, sizeSp = 14, glowSizeDp = 22.dp, tint = chipFg)
                                                    Text(
                                                        text = if (isArabic) labels.first else labels.second,
                                                        color = chipFg,
                                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                                        style = MaterialTheme.typography.labelLarge
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isArabic) "هدف المشاهدة الشهري" else "Monthly Watch Goal",
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = {
                                                presetHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                if (monthlyGoal > 1) monthlyGoal--
                                            }, modifier = Modifier.testTag("onboarding_goal_minus")) {
                                                Icon(Icons.Rounded.Remove, contentDescription = CinarStrings.t("تقليل", "Decrease"), tint = MaterialTheme.colorScheme.onBackground)
                                            }
                                            Text(
                                                "$monthlyGoal",
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Black,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                            IconButton(onClick = {
                                                presetHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                if (monthlyGoal < 60) monthlyGoal++
                                            }, modifier = Modifier.testTag("onboarding_goal_plus")) {
                                                Icon(Icons.Rounded.Add, contentDescription = CinarStrings.t("زيادة", "Increase"), tint = MaterialTheme.colorScheme.onBackground)
                                            }
                                        }
                                    }
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.cinarIsolateHorizontalScroll()
                                    ) {
                                        items(listOf(8, 12, 18, 25, 35)) { target ->
                                            val isSelectedGoal = monthlyGoal == target
                                            val goalInteraction = remember { MutableInteractionSource() }
                                            Surface(
                                                onClick = {
                                                    presetHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    monthlyGoal = target
                                                },
                                                interactionSource = goalInteraction,
                                                shape = RoundedCornerShape(50),
                                                color = if (isSelectedGoal) Color(0xFF232C1E) else MaterialTheme.colorScheme.surfaceContainer,
                                                border = BorderStroke(1.dp, if (isSelectedGoal) CinarOliveSoft else MaterialTheme.colorScheme.outlineVariant),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .cinarPressScale(goalInteraction, 0.94f)
                                            ) {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                                    Text(
                                                        text = if (isArabic) "$target فيلم" else "$target",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = if (isSelectedGoal) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isSelectedGoal) CinarPureWhite else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { stage = 0 },
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.height(50.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = CinarStrings.t("رجوع", "Back"), tint = MaterialTheme.colorScheme.onBackground)
                                }
                                CinarGradientButton(
                                    text = if (isArabic) "التالي: دليل القوائم التفاعلي" else "Next: Interactive List Guide",
                                    icon = Icons.Rounded.Check,
                                    onClick = {
                                        if (displayName.isBlank()) {
                                            nameError = true
                                        } else {
                                            stage = 2
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // STAGE 2: Interactive Tab & List Walkthrough + Bottom Flowing Posters
                    else -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            InteractiveMenuGuideSection(
                                isArabic = isArabic,
                                accentPrimary = accentPrimary,
                                accentSecondary = accentSecondary,
                                posters = posterEntries
                            )

                            FlowingBottomPosterMarquee(posters = posterEntries, isArabic = isArabic)

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { stage = 1 },
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.height(50.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = CinarStrings.t("رجوع", "Back"), tint = MaterialTheme.colorScheme.onBackground)
                                }
                                CinarGradientButton(
                                    text = if (isArabic) "دخول سينار بملف «${displayName.ifBlank { "مشاهد" }}»" else "Enter CINAR as ${displayName.ifBlank { "Viewer" }}",
                                    icon = Icons.Rounded.Star,
                                    onClick = {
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

            TextButton(
                onClick = {
                    if (displayName.isBlank()) {
                        stage = 1
                        nameError = true
                    } else {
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
                modifier = Modifier.padding(top = 6.dp).testTag("onboarding_skip_button")
            ) {
                Text(
                    text = if (stage == 1 && displayName.isBlank()) {
                        CinarStrings.t("أدخل اسمك أولاً للمتابعة", "Enter your name first to finish")
                    } else {
                        CinarStrings.t("تخطي الشرح والدخول مباشرة", "Skip guide & enter now")
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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

@Composable
private fun AnimatedOnboardingPosterWall(
    posters: List<OnboardingPosterEntry>,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalCinarReducedMotion.current
    val drift = if (reducedMotion) {
        0.5f
    } else {
        val infinite = rememberInfiniteTransition(label = "onboarding_poster_wall")
        val p by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "poster_wall_glide"
        )
        p
    }
    val topRow = remember(posters) {
        if (posters.isEmpty()) emptyList()
        else buildList {
            while (size < 8) addAll(posters)
        }.take(8)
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
                modifier = Modifier.graphicsLayer {
                    translationX = -drift * 140f
                }
            ) {
                topRow.forEachIndexed { idx, entry ->
                    MiniWallPosterCard(entry = entry, isArabic = isArabic, tiltDeg = if (idx % 2 == 0) -1.2f else 1.2f)
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.graphicsLayer {
                    translationX = -(1f - drift) * 140f
                }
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
private fun FlowingBottomPosterMarquee(
    posters: List<OnboardingPosterEntry>,
    isArabic: Boolean
) {
    val reducedMotion = LocalCinarReducedMotion.current
    val glide = if (reducedMotion) {
        0f
    } else {
        val infinite = rememberInfiniteTransition(label = "onboarding_bottom_marquee")
        val v by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bottom_marquee_x"
        )
        v
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isArabic) "عرض حي من الأفلام والمسلسلات" else "Live Movies & Series Reel",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            CinarMetaPill(
                text = when {
                    posters.isEmpty() && isArabic -> "جارٍ التحديث"
                    posters.isEmpty() -> "Loading"
                    isArabic -> "متجدد تلقائياً"
                    else -> "Live Reel"
                },
                accent = CinarOliveSoft,
                onArtwork = true
            )
        }
        if (posters.isEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .cinarIsolateHorizontalScroll()
            ) {
                items(5) {
                    Box(
                        modifier = Modifier
                            .width(108.dp)
                            .aspectRatio(0.68f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF131613), Color(0xFF0C0E0C))
                                )
                            )
                            .border(0.9.dp, CinarOliveSoft.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
                            .cinarShimmerSweep(alpha = 0.09f, durationMillis = 2200)
                    ) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(68.dp)
                                    .height(9.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.White.copy(alpha = 0.14f))
                            )
                            Box(
                                modifier = Modifier
                                    .width(44.dp)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.White.copy(alpha = 0.08f))
                            )
                        }
                    }
                }
            }
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .cinarIsolateHorizontalScroll()
            ) {
                items(posters, key = { "reel_${it.id}" }) { entry ->
                    Column(
                        modifier = Modifier
                            .width(122.dp)
                            .graphicsLayer {
                                translationX = if (reducedMotion) 0f else (glide - 0.5f) * -18f
                            },
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.67f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF0A0C0A))
                                .border(0.95.dp, CinarOliveSoft.copy(alpha = 0.42f), RoundedCornerShape(16.dp))
                        ) {
                            AsyncImage(
                                model = entry.remoteUrl,
                                contentDescription = if (isArabic) entry.titleAr else entry.titleEn,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp)
                                    .align(Alignment.TopCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0x99000000), Color.Transparent)
                                        )
                                    )
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xEB070807),
                                border = BorderStroke(0.75.dp, CinarChampagneGold.copy(alpha = 0.42f)),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                            ) {
                                Text(
                                    text = "★ ${entry.rating}",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CinarChampagneGold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            if (entry.tag.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xDC080A08),
                                    border = BorderStroke(0.7.dp, CinarOliveSoft.copy(alpha = 0.36f)),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(6.dp)
                                ) {
                                    Text(
                                        text = entry.tag,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CinarPureWhite,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (isArabic) entry.titleAr else entry.titleEn,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CinarPureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InteractiveMenuGuideSection(
    isArabic: Boolean,
    accentPrimary: Color,
    accentSecondary: Color,
    posters: List<OnboardingPosterEntry> = emptyList()
) {
    val guidePosters = remember(posters, isArabic) {
        posters.take(6).map {
            GuidePosterSample(
                id = it.id,
                title = if (isArabic) it.titleAr else it.titleEn,
                tag = it.tag,
                rating = it.rating,
                imageUrl = it.remoteUrl
            )
        }
    }
    val lessons = remember {
        listOf(
            InteractiveMenuLesson(
                id = "navigate",
                icon = Icons.Rounded.Home,
                titleAr = "شلون تتحرك",
                titleEn = "How to Move",
                badgeAr = "الدرس ١ • التنقّل",
                badgeEn = "Step 1 • Navigation",
                summaryAr = "اسحب يميناً أو يساراً للتنقّل بين الصفحات أو اضغط على أيقونات الشريط السفلي.",
                summaryEn = "Swipe horizontally between tabs or tap icons on the floating bottom bar.",
                actionStepsAr = listOf(
                    "من «الرئيسية» تصل لأحدث الأفلام والمسلسلات والأنمي والشبكات.",
                    "اسحب للتبويب التالي «مزاجك» لترشيحات ذكية أو «بحث» للوصول لأي عمل فوراً."
                ),
                actionStepsEn = listOf(
                    "Start on Home for live spotlights, carousels & curated networks.",
                    "Swipe to Mood for vibe-based picks or Search for instant lookup."
                ),
                previewPillsAr = listOf("الرئيسية", "مزاجك", "بحث", "مكتبتي"),
                previewPillsEn = listOf("Home", "Mood", "Search", "Library"),
                interactiveTipAr = "جرّب الضغط على الأيقونات داخل المحاكي فوق!",
                interactiveTipEn = "Try tapping the tabs in the simulator above!"
            ),
            InteractiveMenuLesson(
                id = "scroll_lists",
                icon = Icons.Rounded.Explore,
                titleAr = "لف القوائم",
                titleEn = "Scroll Lists",
                badgeAr = "الدرس ٢ • القوائم",
                badgeEn = "Step 2 • Carousels",
                summaryAr = "لف أي صف أفلام أو أنمي أفقياً بسلاسة بدون ما ينقلك بالخطأ لتبويب آخر.",
                summaryEn = "Glide through horizontal poster rows smoothly with isolated touch scrolling.",
                actionStepsAr = listOf(
                    "اسحب صف البوسترات يميناً ويساراً لتصفّح المزيد من الأعمال الحقيقية.",
                    "استخدم أزرار التصنيف أعلى الرئيسية (أفلام، مسلسلات، أنمي، غموض) لتحديث القوائم فوراً."
                ),
                actionStepsEn = listOf(
                    "Flick any poster carousel left or right to discover more live titles.",
                    "Filter the entire Home feed instantly with top category pills."
                ),
                previewPillsAr = listOf("أفلام", "مسلسلات", "أنمي", "غموض"),
                previewPillsEn = listOf("Movies", "Series", "Anime", "Mystery"),
                interactiveTipAr = "اضغط «لف القائمة» في المحاكي لتشاهد حركة التقليب!",
                interactiveTipEn = "Tap Next/Prev above to experience the flip animation!"
            ),
            InteractiveMenuLesson(
                id = "enter_movie",
                icon = Icons.Rounded.TouchApp,
                titleAr = "دخول الفيلم",
                titleEn = "Open & Save",
                badgeAr = "الدرس ٣ • التفاعل",
                badgeEn = "Step 3 • Actions",
                summaryAr = "ضغطة واحدة تفتح صفحة الفيلم كاملة، وضغطة مطوّلة تفتح بطاقة الحفظ السريع.",
                summaryEn = "Tap once to open full Details, or hold any poster for Quick Actions.",
                actionStepsAr = listOf(
                    "ضغطة واحدة: تعرض القصة، التقييمات، الحلقات، الممثلين ومصادر التشغيل.",
                    "ضغطة مطوّلة: تفتح قائمة سريعة لحفظ الفيلم في قائمتك أو المفضلة فوراً."
                ),
                actionStepsEn = listOf(
                    "Single tap: full synopsis, scores, episodes, cast & stream sources.",
                    "Long-press: instant Quick-Save menu without leaving the feed."
                ),
                previewPillsAr = listOf("ضغطة واحدة", "ضغطة مطوّلة", "المفضلة"),
                previewPillsEn = listOf("Single Tap", "Long Press", "Favorite"),
                interactiveTipAr = "بدّل بين «ضغطة واحدة» و«ضغطة مطوّلة» فوق!",
                interactiveTipEn = "Toggle Tap vs Hold above to see both menus!"
            ),
            InteractiveMenuLesson(
                id = "trailers",
                icon = Icons.Rounded.PlayCircle,
                titleAr = "الإعلانات",
                titleEn = "Trailers",
                badgeAr = "الدرس ٤ • الإعلانات",
                badgeEn = "Step 4 • Trailers",
                summaryAr = "شاهد الإعلان الرسمي لأي فيلم أو أنمي داخل سينار مباشرة بدون مغادرة التطبيق.",
                summaryEn = "Watch official YouTube trailers directly inside CINAR in one tap.",
                actionStepsAr = listOf(
                    "اضغط أيقونة التشغيل الدائرية (بجانب زر «شاهد الآن») في البانر الرئيسي.",
                    "أو افتح صفحة أي فيلم واضغط «الإعلان الرسمي» لتشغيله بملء الشاشة."
                ),
                actionStepsEn = listOf(
                    "Tap the circular Trailer button next to Watch Now on the Hero Banner.",
                    "Or open any title's Details page and tap Official Trailer."
                ),
                previewPillsAr = listOf("زر الإعلان", "البانر الرئيسي", "صفحة التفاصيل"),
                previewPillsEn = listOf("Trailer Btn", "Hero Banner", "Details"),
                interactiveTipAr = "اضغط الزر المضيء داخل المحاكي فوق لتجرّب مكان الإعلان!",
                interactiveTipEn = "Tap the glowing button above to test the Trailer spot!"
            ),
            InteractiveMenuLesson(
                id = "player",
                icon = Icons.Rounded.Subtitles,
                titleAr = "الإضافات",
                titleEn = "Addons & Subs",
                badgeAr = "الدرس ٥ • التشغيل",
                badgeEn = "Step 5 • Player",
                summaryAr = "اربط إضافات Stremio بلمسة لتشغيل الأعمال مع ترجمة عربية تلقائية ومشغل داخلي.",
                summaryEn = "Connect Stremio addons for playback with built-in Arabic OpenSubtitles.",
                actionStepsAr = listOf(
                    "ادخل الإعدادات ← مركز الإضافات ← الصق رابط manifest.json الخاص بك.",
                    "عند التشغيل تبحث الترجمة العربية تلقائياً مع دعم إيماءات السطوع والصوت."
                ),
                actionStepsEn = listOf(
                    "Go to Settings → Addon Hub → paste your manifest.json URL.",
                    "Arabic subtitles auto-match with brightness & volume swipe gestures."
                ),
                previewPillsAr = listOf("ExoPlayer", "Stremio", "OpenSubtitles"),
                previewPillsEn = listOf("ExoPlayer", "Stremio", "OpenSubtitles"),
                interactiveTipAr = "اضغط كل خطوة فوق لتتعرف على إعداد التشغيل السريع!",
                interactiveTipEn = "Tap each step above to walk through addon setup!"
            ),
            InteractiveMenuLesson(
                id = "style",
                icon = Icons.Rounded.Palette,
                titleAr = "المظهر والخط",
                titleEn = "Style & Frames",
                badgeAr = "الدرس ٦ • التجميل",
                badgeEn = "Step 6 • Customize",
                summaryAr = "عدّل شكل البوسترات، التقييمات، والخط العربي مع ألوان الأوبسيديان والزيتي الهادئ.",
                summaryEn = "Tailor poster frames, ratings & Arabic typography on calm obsidian olive.",
                actionStepsAr = listOf(
                    "من استوديو البوسترات اختر: صافي، زجاجي، غلاف 4K، أو بولارويد كلاسيك.",
                    "بدّل الخط العربي (ألكسندريا، آي بي إم، المسيري، كايرو) من استوديو المظهر."
                ),
                actionStepsEn = listOf(
                    "Switch between Clean, Glass, Cinema Box & Polaroid in Poster Lab.",
                    "Customize Arabic fonts anytime inside Appearance Studio."
                ),
                previewPillsAr = listOf("زجاجي", "غلاف 4K", "بولارويد"),
                previewPillsEn = listOf("Glass", "Cinema Box", "Polaroid"),
                interactiveTipAr = "جرّب تبديل الإطارات فوق وشاهد البوستر يتغيّر فوراً!",
                interactiveTipEn = "Tap the frame chips above to transform the poster live!"
            )
        )
    }

    var selectedIndex by remember { mutableIntStateOf(0) }
    val exploredIds = remember { mutableStateListOf("navigate") }
    val currentLesson = lessons[selectedIndex]
    val isDarkBg = MaterialTheme.colorScheme.background.luminance() < 0.45f

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Header + Explored Counter
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                CinarObsidianGlowText(
                    text = if (isArabic) "دليل سينار التفاعلي" else "Interactive CINAR Studio Guide",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (isArabic) "تعلّم بالتجربة: التحرّك، لف القوائم، الدخول للأفلام والإعلانات" else "Learn by trying: swipe, scroll lists, open movies & watch trailers",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFF171D15),
                border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.60f))
            ) {
                Text(
                    text = if (isArabic) "${exploredIds.size}/${lessons.size}" else "${exploredIds.size}/${lessons.size}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = CinarPureWhite,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // Interactive Tab Pills
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.cinarIsolateHorizontalScroll()
        ) {
            items(lessons.withIndex().toList(), key = { it.value.id }) { (idx, lesson) ->
                val active = idx == selectedIndex
                val visited = lesson.id in exploredIds
                val interaction = remember { MutableInteractionSource() }
                Surface(
                    onClick = {
                        selectedIndex = idx
                        if (lesson.id !in exploredIds) exploredIds.add(lesson.id)
                    },
                    interactionSource = interaction,
                    shape = RoundedCornerShape(18.dp),
                    color = if (active) Color(0xFF21291F) else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        if (active) 1.4.dp else 0.9.dp,
                        when {
                            active -> CinarOliveSoft
                            visited -> CinarOliveSoft.copy(alpha = 0.36f)
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .cinarPressScale(interaction, 0.95f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = lesson.icon,
                            contentDescription = null,
                            tint = if (active) CinarPureWhite else CinarOliveSoft,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = if (isArabic) lesson.titleAr else lesson.titleEn,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (active) CinarPureWhite else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Animated Showcase Lesson Card with LIVE Mini-CINAR Simulator
        AnimatedContent(
            targetState = currentLesson,
            transitionSpec = {
                (fadeIn(tween(220)) + scaleIn(tween(220), initialScale = 0.98f)) togetherWith fadeOut(tween(140))
            },
            label = "onboarding_lesson_card"
        ) { lesson ->
            CinarLuxuryGlassCard(
                shape = RoundedCornerShape(26.dp),
                accentPrimary = CinarOliveSoft,
                accentSecondary = CinarWarmStone,
                containerColor = Color(0xFF0E120E),
                modifier = Modifier
                    .fillMaxWidth()
                    .cinarAnimatedLuxuryBorder(cornerRadius = 26.dp, borderWidth = 1.4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .cinarQuietTexture(alpha = 0.05f, isDark = true)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF1E261C),
                            border = BorderStroke(1.2.dp, CinarOliveSoft.copy(alpha = 0.65f)),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(lesson.icon, contentDescription = null, tint = CinarPureWhite, modifier = Modifier.size(21.dp))
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) lesson.badgeAr else lesson.badgeEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = CinarOliveSoft,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isArabic) lesson.titleAr else lesson.titleEn,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                color = CinarPureWhite
                            )
                        }
                    }

                    Text(
                        text = if (isArabic) lesson.summaryAr else lesson.summaryEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CinarWarmStone,
                        lineHeight = 20.sp
                    )

                    // Creative Live Interactive Simulator!
                    CinarGuideSimulatorStage(
                        lessonId = lesson.id,
                        isArabic = isArabic,
                        posters = guidePosters
                    )

                    Text(
                        text = if (isArabic) lesson.interactiveTipAr else lesson.interactiveTipEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = CinarChampagneGold,
                        fontWeight = FontWeight.Bold
                    )

                    // Crisp 2-step summary
                    val steps = if (isArabic) lesson.actionStepsAr else lesson.actionStepsEn
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        steps.forEachIndexed { sIdx, stepText ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF222A1F),
                                    border = BorderStroke(0.8.dp, CinarOliveSoft.copy(alpha = 0.5f)),
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${sIdx + 1}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CinarPureWhite
                                        )
                                    }
                                }
                                Text(
                                    text = stepText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CinarPureWhite.copy(alpha = 0.92f),
                                    lineHeight = 19.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Quick Next Lesson Action
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "القائمة ${selectedIndex + 1} من ${lessons.size}" else "Tab ${selectedIndex + 1} of ${lessons.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CinarWarmStone
                        )
                        Surface(
                            onClick = {
                                val nextIdx = (selectedIndex + 1) % lessons.size
                                selectedIndex = nextIdx
                                val nextId = lessons[nextIdx].id
                                if (nextId !in exploredIds) exploredIds.add(nextId)
                            },
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF242D21),
                            border = BorderStroke(1.dp, CinarOliveSoft),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = CinarPureWhite, modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (isArabic) "القائمة التالية" else "Next Tab",
                                    style = MaterialTheme.typography.labelMedium,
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
}

@Composable
private fun OnboardingBulletRow(
    emoji: String,
    title: String,
    desc: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        CinarGlowEmoji(emoji = emoji, sizeSp = 22, glowSizeDp = 38.dp)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun OnboardingStepBadge(
    labelAr: String,
    labelEn: String,
    isArabic: Boolean,
    accentPrimary: Color,
    accentSecondary: Color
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
