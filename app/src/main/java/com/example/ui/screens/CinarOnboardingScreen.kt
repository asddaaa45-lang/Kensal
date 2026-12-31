package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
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
import com.example.ui.components.cinarQuietTexture
import com.example.ui.components.cinarRoyalGlowText
import com.example.ui.components.cinarShimmerSweep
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
    val titleAr: String,
    val titleEn: String,
    val tag: String,
    val rating: String,
    val drawableRes: Int,
    val remoteUrl: String? = null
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
        val localShowcase = listOf(
            OnboardingPosterEntry("أفق الصمت", "Silent Horizon", "4K • خيال علمي", "9.1", R.drawable.img_hero_cosmos_1798629629456),
            OnboardingPosterEntry("ظلال نوار", "Obsidian Noir", "غموض • إثارة", "8.8", R.drawable.img_hero_noir_1798629629473),
            OnboardingPosterEntry("سيوف النجم", "Astral Blades", "أنمي • فانتازيا", "9.0", R.drawable.img_hero_anime_1798629629679),
            OnboardingPosterEntry("قاعة السينما", "Grand Hall", "كلاسيك • دراما", "8.7", R.drawable.img_cinema_empty_1798629629943),
            OnboardingPosterEntry("حارس النخبة", "Royal Vanguard", "ملحمي • أكشن", "8.6", R.drawable.avatar_nuvio_royal_1798633156923),
            OnboardingPosterEntry("شفق القرمزي", "Crimson Dusk", "تشويق • جريمة", "8.5", R.drawable.avatar_nuvio_crimson_1798633157825),
            OnboardingPosterEntry("وميض الصحراء", "Dune Mirage", "وثائقي • فني", "8.9", R.drawable.avatar_nuvio_gold_1798633157478)
        )
        val live = featuredPosters.mapNotNull { item ->
            val url = item.posterUrl ?: item.backdropUrl ?: return@mapNotNull null
            OnboardingPosterEntry(
                titleAr = item.title,
                titleEn = item.originalTitle.ifBlank { item.title },
                tag = item.genres.firstOrNull() ?: item.type.labelEn,
                rating = if (item.rating > 0.0) String.format("%.1f", item.rating) else "4K",
                drawableRes = item.localBackdropRes ?: R.drawable.img_hero_cosmos_1798629629456,
                remoteUrl = url
            )
        }
        if (live.size >= 4) (live.take(6) + localShowcase.take(4)) else localShowcase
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                stepLabels.forEachIndexed { idx, label ->
                    val active = stage == idx
                    val completed = idx < stage
                    Surface(
                        onClick = {
                            if (idx <= stage || (idx == 2 && displayName.isNotBlank())) {
                                stage = idx
                            }
                        },
                        shape = RoundedCornerShape(50),
                        color = when {
                            active -> Color(0xFF1F261D)
                            completed -> CinarOliveMuted.copy(alpha = 0.24f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (active) CinarOliveSoft else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (active) FontWeight.Black else FontWeight.SemiBold,
                                color = if (active) CinarPureWhite else MaterialTheme.colorScheme.onBackground,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            val stageProgress by animateFloatAsState(
                targetValue = (stage + 1) / 3f,
                animationSpec = tween(340, easing = FastOutSlowInEasing),
                label = "onboarding_progress"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(stageProgress)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF6E7866), Color(0xFF9E9A8F), CinarPureWhite)))
                )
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
                                            .height(312.dp)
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
                                                    .size(104.dp)
                                                    .background(
                                                        Brush.radialGradient(
                                                            listOf(
                                                                CinarOliveSoft.copy(alpha = 0.34f),
                                                                CinarWarmStone.copy(alpha = 0.16f),
                                                                Color.Transparent
                                                            )
                                                        ),
                                                        CircleShape
                                                    )
                                            ) {
                                                CinarCrestLogo(sizeDp = 76.dp, showGlowRing = true, ringWidth = 2.dp)
                                            }
                                            Spacer(Modifier.height(10.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                CinarMetaPill(if (isArabic) "أوبسيديان فاخر" else "Quiet Obsidian", accent = CinarOliveSoft)
                                                CinarMetaPill(if (isArabic) "زيتي حجري" else "Olive & Stone", accent = CinarWarmStone)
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
                            // Live Obsidian Cinema Pass Preview Card
                            CinarLuxuryGlassCard(
                                shape = RoundedCornerShape(24.dp),
                                accentPrimary = CinarOliveSoft,
                                accentSecondary = CinarWarmStone,
                                containerColor = Color(0xFF0E120D),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .cinarAnimatedLuxuryBorder(cornerRadius = 24.dp, borderWidth = 1.5.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(CinarOliveMuted.copy(alpha = 0.22f), Color.Transparent)
                                            )
                                        )
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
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
                                    if (selectedGenres.isNotEmpty()) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            selectedGenres.take(4).forEach { key ->
                                                val match = genreOptions.firstOrNull { it.first == key }
                                                val label = match?.let { if (isArabic) it.third.first else it.third.second } ?: key
                                                CinarMetaPill(label, accent = CinarOliveSoft)
                                            }
                                            if (isKidsMode) {
                                                CinarMetaPill(if (isArabic) "وضع الأطفال" else "Kids", accent = CinarPureWhite)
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
                                    val archetypes = remember(isArabic) {
                                        listOf(
                                            Triple(
                                                "⚡ ${if (isArabic) "عاشق الأنمي" else "Anime Fan"}",
                                                setOf("Anime", "Action", "Fantasy"),
                                                18 to (if (isArabic) "أعيش مع الأنمي والعوالم الملحمية" else "Anime & epic animated worlds")
                                            ),
                                            Triple(
                                                "🕵️ ${if (isArabic) "محقق الغموض" else "Mystery Sleuth"}",
                                                setOf("Mystery", "Thriller", "Drama"),
                                                14 to (if (isArabic) "أعشق الألغاز والنهايات الصادمة" else "Mind-bending mysteries & twists")
                                            ),
                                            Triple(
                                                "🚀 ${if (isArabic) "مستكشف الخيال" else "Sci-Fi Explorer"}",
                                                setOf("Sci-Fi", "Fantasy", "Mystery"),
                                                12 to (if (isArabic) "الفضاء والخيال العلمي البصري" else "Cosmic sci-fi & visionary cinema")
                                            ),
                                            Triple(
                                                "🌙 ${if (isArabic) "سهرة هادئة" else "Cozy Night"}",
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
                                        items(archetypes) { (label, presetGenres, goalAndBio) ->
                                            val isPresetMatch = selectedGenres == presetGenres
                                            Surface(
                                                onClick = {
                                                    selectedGenres = presetGenres
                                                    monthlyGoal = goalAndBio.first
                                                    if (bio.isBlank()) bio = goalAndBio.second
                                                },
                                                shape = RoundedCornerShape(50),
                                                color = if (isPresetMatch) Color(0xFF232B20) else MaterialTheme.colorScheme.surfaceContainer,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (isPresetMatch) CinarOliveSoft else MaterialTheme.colorScheme.outlineVariant
                                                ),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                                    Text(
                                                        text = label,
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
                                            IconButton(onClick = { if (monthlyGoal > 1) monthlyGoal-- }, modifier = Modifier.testTag("onboarding_goal_minus")) {
                                                Icon(Icons.Rounded.Remove, contentDescription = CinarStrings.t("تقليل", "Decrease"), tint = MaterialTheme.colorScheme.onBackground)
                                            }
                                            Text(
                                                "$monthlyGoal",
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Black,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                            IconButton(onClick = { if (monthlyGoal < 60) monthlyGoal++ }, modifier = Modifier.testTag("onboarding_goal_plus")) {
                                                Icon(Icons.Rounded.Add, contentDescription = CinarStrings.t("زيادة", "Increase"), tint = MaterialTheme.colorScheme.onBackground)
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
                                accentSecondary = accentSecondary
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
    val topRow = posters
    val bottomRow = remember(posters) { posters.reversed() }

    Column(
        modifier = modifier
            .clipToBounds()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.graphicsLayer {
                translationX = -drift * 160f
            }
        ) {
            (topRow + topRow).take(8).forEachIndexed { idx, entry ->
                MiniWallPosterCard(entry = entry, isArabic = isArabic, tiltDeg = if (idx % 2 == 0) -1.2f else 1.2f)
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.graphicsLayer {
                translationX = -(1f - drift) * 160f
            }
        ) {
            (bottomRow + bottomRow).take(8).forEachIndexed { idx, entry ->
                MiniWallPosterCard(entry = entry, isArabic = isArabic, tiltDeg = if (idx % 2 == 0) 1.2f else -1.2f)
            }
        }
    }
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
            .border(0.9.dp, CinarOliveSoft.copy(alpha = 0.40f), RoundedCornerShape(16.dp))
    ) {
        if (!entry.remoteUrl.isNullOrBlank()) {
            AsyncImage(
                model = entry.remoteUrl,
                contentDescription = if (isArabic) entry.titleAr else entry.titleEn,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                painter = painterResource(entry.drawableRes),
                contentDescription = if (isArabic) entry.titleAr else entry.titleEn,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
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

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isArabic) "عرض حي من مكتبة سينار" else "Live CINAR Cinema Reel",
                style = cinarOliveStoneGlowText(MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), isDarkSurface = true),
                color = MaterialTheme.colorScheme.onBackground
            )
            CinarMetaPill(if (isArabic) "متجدد تلقائياً" else "Auto Reel", accent = CinarOliveSoft)
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .cinarIsolateHorizontalScroll()
        ) {
            items(posters, key = { "reel_${it.titleEn}_${it.drawableRes}" }) { entry ->
                Box(
                    modifier = Modifier
                        .width(108.dp)
                        .aspectRatio(0.68f)
                        .graphicsLayer {
                            translationX = if (reducedMotion) 0f else (glide - 0.5f) * -28f
                        }
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF0E110E))
                        .border(1.dp, CinarOliveSoft.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                ) {
                    if (!entry.remoteUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = entry.remoteUrl,
                            contentDescription = if (isArabic) entry.titleAr else entry.titleEn,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(entry.drawableRes),
                            contentDescription = if (isArabic) entry.titleAr else entry.titleEn,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))
                                )
                            )
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xDC080A08),
                        border = BorderStroke(0.6.dp, CinarWarmStone.copy(alpha = 0.4f)),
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
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = if (isArabic) entry.titleAr else entry.titleEn,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = CinarPureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = entry.tag,
                            fontSize = 9.sp,
                            color = CinarWarmStone,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
    accentSecondary: Color
) {
    val lessons = remember {
        listOf(
            InteractiveMenuLesson(
                id = "home",
                icon = Icons.Rounded.Home,
                titleAr = "الرئيسية والقوائم",
                titleEn = "Home & Rows",
                badgeAr = "القائمة ١",
                badgeEn = "Menu 1",
                summaryAr = "قلب سينار: بوسترات متجددة، تصنيفات سريعة، وقوائم قابلة للترتيب حسب ذوقك.",
                summaryEn = "Your cinema hub: rotating spotlights, category pills & customizable rows.",
                actionStepsAr = listOf(
                    "اختر من الشريط العلوي (أفلام، مسلسلات، أنمي، غموض) لتصفية الصفحة فوراً.",
                    "اضغط مطوّلاً على أي بوستر لمعاينة سريعة وإضافته لقائمة دون فتح صفحة جديدة.",
                    "رتّب أقسام الرئيسية من الإعدادات ← تخصيص الواجهة."
                ),
                actionStepsEn = listOf(
                    "Switch between Movies, Series, Anime & Mystery from the top pills.",
                    "Long-press any poster for a quick preview sheet & 1-tap watchlist save.",
                    "Reorder Home sections anytime inside Settings → Appearance."
                ),
                previewPillsAr = listOf("أفلام", "مسلسلات", "أنمي", "غموض"),
                previewPillsEn = listOf("Movies", "Series", "Anime", "Mystery"),
                interactiveTipAr = "جرّب الضغط المطوّل على أي فيلم لفتح بطاقة الحفظ والتشغيل السريع!",
                interactiveTipEn = "Tip: Long-press any card for quick save & instant playback!"
            ),
            InteractiveMenuLesson(
                id = "networks",
                icon = Icons.Rounded.LiveTv,
                titleAr = "الشبكات والاستوديوهات",
                titleEn = "Network Hubs",
                badgeAr = "القائمة ٢",
                badgeEn = "Menu 2",
                summaryAr = "كل شبكة لها صفحة مخصصة بالبوسترات، الترتيب، والفلاتر حسب النوع والتصنيف.",
                summaryEn = "Every studio opens a dedicated hub with sorting & genre/type filters.",
                actionStepsAr = listOf(
                    "اضغط على Netflix أو HBO أو Apple TV+ أو Crunchyroll لفتح بوابة الشبكة الخاصة.",
                    "بدّل بين الشبكات من الشريط العلوي داخل البوابة دون الرجوع.",
                    "فلتر النتائج بين أفلام ومسلسلات وتصنيفات (دراما، غموض، خيال علمي...)."
                ),
                actionStepsEn = listOf(
                    "Tap Netflix, HBO, Apple TV+ or Crunchyroll to enter its dedicated Hub.",
                    "Switch between all 12 networks directly from the top switcher bar.",
                    "Filter works by Movies, Series, Anime, and specific genres."
                ),
                previewPillsAr = listOf("Netflix", "HBO", "Apple TV+", "Crunchyroll"),
                previewPillsEn = listOf("Netflix", "HBO", "Apple TV+", "Crunchyroll"),
                interactiveTipAr = "سحب صف الشبكات صار معزولاً ولن يسحبك بالخطأ لقائمة أخرى!",
                interactiveTipEn = "Horizontal network swipes are isolated so tabs won't jump by mistake!"
            ),
            InteractiveMenuLesson(
                id = "library",
                icon = Icons.Rounded.Bookmark,
                titleAr = "مكتبتي وقوائمي الخاصة",
                titleEn = "Library & Custom Lists",
                badgeAr = "القائمة ٣",
                badgeEn = "Menu 3",
                summaryAr = "رتّب أفلامك ومسلسلاتك في قوائم ذكية: قائمتي، المفضلة، أو قوائم تنشئها باسمك.",
                summaryEn = "Organize saved works into Watchlist, Favorites, Watched & custom lists.",
                actionStepsAr = listOf(
                    "أنشئ قوائم مخصصة بأسماء من ذوقك مثل «تحف السهرة» أو «أفلام العائلة».",
                    "أضف تقييمك الشخصي وملاحظتك الخاصة لكل فيلم لتتذكر سبب حبك له.",
                    "صدّر نسخة احتياطية JSON من قوائمك أو نظّف التكرارات بلمسة."
                ),
                actionStepsEn = listOf(
                    "Create custom named lists like \"Weekend Gems\" or \"Mind-Benders\".",
                    "Attach your personal score and private notes to each title.",
                    "Clean duplicates or export a full JSON backup with one tap."
                ),
                previewPillsAr = listOf("قائمتي", "المفضلة", "شاهدته", "+ قائمة جديدة"),
                previewPillsEn = listOf("Watchlist", "Favorites", "Watched", "+ New List"),
                interactiveTipAr = "رتّب قوائمك الخاصة واربطها بهدفك الشهري لمتابعة إنجازك!",
                interactiveTipEn = "Track your monthly watch goal automatically as you mark titles Watched!"
            ),
            InteractiveMenuLesson(
                id = "search_ai",
                icon = Icons.Rounded.AutoAwesome,
                titleAr = "البحث بالمزاج والذكاء",
                titleEn = "Mood & Smart AI",
                badgeAr = "القائمة ٤",
                badgeEn = "Menu 4",
                summaryAr = "ابحث بالاسم أو الممثل أو صف مشهداً تتذكره، أو استخدم قرعة السهرة.",
                summaryEn = "Search by name, actor, or describe a scene, or spin Night Roulette.",
                actionStepsAr = listOf(
                    "في تبويب «مزاجك» اختر حالتك (هادي، يلعب بعقلك، ظلام ونوار) لترشيح فوري.",
                    "في «استوديو AI» اوصف مشهداً أو جواً معيناً لتظهر لك البوسترات المطابقة.",
                    "جرّب لعبة «خمّن الفيلم» واختبار السينما التفاعلي."
                ),
                actionStepsEn = listOf(
                    "Pick your vibe in the Mood tab for instant curated posters.",
                    "Describe any movie scene in AI Studio to find the matching title.",
                    "Try Blind Pick clues and the interactive Cinema Quiz."
                ),
                previewPillsAr = listOf("البحث بالمشهد", "قرعة السهرة", "خمّن الفيلم"),
                previewPillsEn = listOf("Scene Finder", "Night Roulette", "Blind Pick"),
                interactiveTipAr = "تقدر تحفظ أي ترشيح من الذكاء أو تفتح تفاصيله وإعلانه فوراً!",
                interactiveTipEn = "Open details, trailer, or play directly from AI recommendation cards!"
            ),
            InteractiveMenuLesson(
                id = "player",
                icon = Icons.Rounded.Subtitles,
                titleAr = "المشغل، الإضافات والترجمة",
                titleEn = "Player, Addons & Subs",
                badgeAr = "القائمة ٥",
                badgeEn = "Menu 5",
                summaryAr = "مشغل مدمج سريع مع دعم إضافات Stremio وترجمة OpenSubtitles v3.",
                summaryEn = "Built-in ExoPlayer with Stremio addons & OpenSubtitles v3 Arabic sync.",
                actionStepsAr = listOf(
                    "من الإعدادات ← مركز الإضافات الصق رابط manifest.json لإظهار مصادر التشغيل.",
                    "اضبط تزامن الترجمة، حجم الخط، والوضع المزدوج (عربي + إنجليزي) من استوديو الترجمة.",
                    "اختر تفضيل الجودة وفتح الحلقات المتتالية تلقائياً."
                ),
                actionStepsEn = listOf(
                    "Paste any Stremio/AIOStreams manifest.json URL in Settings → Addon Hub.",
                    "Fine-tune subtitle offset, Arabic font & dual-sub mode inside Subtitle Studio.",
                    "Enjoy auto-next episodes and seamless external player handoff."
                ),
                previewPillsAr = listOf("ExoPlayer", "OpenSubtitles", "ترجمة مزدوجة"),
                previewPillsEn = listOf("ExoPlayer", "OpenSubtitles", "Dual Subs"),
                interactiveTipAr = "الترجمة العربية تُضبط تلقائياً بمجرد بدء تشغيل أي فيلم أو حلقة!",
                interactiveTipEn = "Arabic subtitles auto-attach the moment playback starts!"
            ),
            InteractiveMenuLesson(
                id = "style",
                icon = Icons.Rounded.Palette,
                titleAr = "تجميل البوسترات والمظهر",
                titleEn = "Poster & Theme Studio",
                badgeAr = "القائمة ٦",
                badgeEn = "Menu 6",
                summaryAr = "جمّل واجهتك على ذوقك: إطارات البوسترات، التقييمات المتعددة، والخطوط.",
                summaryEn = "Customize poster frames, IMDb/LB badges, Arabic fonts & quiet themes.",
                actionStepsAr = listOf(
                    "من استوديو البوسترات اختر إطار زجاجي، غلاف سينمائي 4K، أو بولارويد كلاسيك.",
                    "فعّل تقييمات IMDb وLetterboxd وRotten Tomatoes أسفل البوستر.",
                    "بدّل الخط العربي والخلفية من استوديو المظهر في أي وقت."
                ),
                actionStepsEn = listOf(
                    "Pick Clean, Glass Frame, Cinema Box, or Polaroid inside Poster Lab.",
                    "Show IMDb, Letterboxd, or Rotten Tomatoes scores beneath posters.",
                    "Switch Arabic typography and obsidian/light tones in Appearance Studio."
                ),
                previewPillsAr = listOf("زجاجي", "سينمائي 4K", "بولارويد", "خطوط فاخرة"),
                previewPillsEn = listOf("Glass", "Cinema Box", "Polaroid", "Typography"),
                interactiveTipAr = "يمكنك تصدير كود إعداداتك ومشاركته مع أصدقائك بضغطة!",
                interactiveTipEn = "Share your entire theme & poster setup using Setup Codes!"
            )
        )
    }

    var selectedIndex by remember { mutableIntStateOf(0) }
    val exploredIds = remember { mutableStateListOf("home") }
    var activePreviewChip by remember { mutableStateOf(0) }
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
                    text = if (isArabic) "دليل القوائم التفاعلي" else "Interactive Menu & List Guide",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.onBackground,
                    glowOlive = CinarOliveSoft,
                    glowStone = CinarWarmStone
                )
                Text(
                    text = if (isArabic) "اضغط على أي قائمة لتتعلّم كيف تضبطها وتجمّلها" else "Tap any tab below to learn how to customize & organize it",
                    style = cinarOliveStoneGlowText(MaterialTheme.typography.bodySmall, isDarkSurface = isDarkBg),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFF171D15),
                border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.60f))
            ) {
                Text(
                    text = if (isArabic) "${exploredIds.size}/${lessons.size} مكتشفة" else "${exploredIds.size}/${lessons.size} Learned",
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
                        activePreviewChip = 0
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

        // Animated Showcase Lesson Card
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
                        .padding(18.dp),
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
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(lesson.icon, contentDescription = null, tint = CinarPureWhite, modifier = Modifier.size(22.dp))
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) lesson.badgeAr else lesson.badgeEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = CinarOliveSoft,
                                fontWeight = FontWeight.Bold
                            )
                            CinarObsidianGlowText(
                                text = if (isArabic) lesson.titleAr else lesson.titleEn,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                color = CinarPureWhite,
                                glowOlive = CinarOliveSoft,
                                glowStone = CinarWarmStone
                            )
                        }
                    }

                    Text(
                        text = if (isArabic) lesson.summaryAr else lesson.summaryEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CinarWarmStone,
                        lineHeight = 20.sp
                    )

                    // Interactive Mini Preview Strip inside the Guide Card
                    val chips = if (isArabic) lesson.previewPillsAr else lesson.previewPillsEn
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF141814),
                        border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = CinarChampagneGold, modifier = Modifier.size(15.dp))
                                Text(
                                    text = if (isArabic) "معاينة تفاعلية للقائمة (جرّب الضغط):" else "Interactive List Preview (tap pills):",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CinarChampagneGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                chips.forEachIndexed { cIdx, label ->
                                    val chosen = activePreviewChip == cIdx
                                    Surface(
                                        onClick = { activePreviewChip = cIdx },
                                        shape = RoundedCornerShape(50),
                                        color = if (chosen) Color(0xFF283224) else Color(0xFF1C201C),
                                        border = BorderStroke(
                                            0.9.dp,
                                            if (chosen) CinarOliveSoft else CinarPureWhite.copy(alpha = 0.16f)
                                        ),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (chosen) FontWeight.ExtraBold else FontWeight.Medium,
                                                color = if (chosen) CinarPureWhite else CinarWarmStone
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = if (isArabic) lesson.interactiveTipAr else lesson.interactiveTipEn,
                                style = cinarOliveStoneGlowText(MaterialTheme.typography.labelSmall, isDarkSurface = true),
                                color = CinarPureWhite.copy(alpha = 0.92f)
                            )
                        }
                    }

                    // Step-by-step actionable instructions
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
                                activePreviewChip = 0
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
