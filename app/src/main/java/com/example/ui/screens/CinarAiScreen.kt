package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CinarStrings
import com.example.core.LocalIsArabic
import com.example.core.MediaItem
import com.example.core.UiState
import com.example.core.buildCoWatchMatchPrompt
import com.example.core.buildTasteAnalysisPrompt
import com.example.data.local.LibraryItemEntity
import com.example.data.repository.AiBlindPick
import com.example.data.repository.AiChatMessage
import com.example.data.repository.AiQuizQuestion
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarArtworkImage
import com.example.ui.components.CinarGlowEmoji
import com.example.ui.components.CinarGlowIcon
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarObsidianGlowText
import com.example.ui.components.CinarRatingPill
import com.example.ui.components.CinarSmartErrorCard
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.cinarAnimatedLuxuryBorder
import com.example.ui.components.cinarIsolateHorizontalScroll
import com.example.ui.components.cinarOliveStoneGlowText
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarQuietTexture
import com.example.ui.components.cinarRoyalGlowText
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

import android.content.Intent
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import com.example.ui.components.CinarCrestLogo
import com.example.ui.theme.cinarOnColor
import java.util.Locale

@Composable
fun CinarAiScreen(
    initialMode: String = "ask",
    chatMessages: List<AiChatMessage>,
    streamingState: UiState<String>,
    blindPickState: UiState<AiBlindPick>,
    quizState: UiState<AiQuizQuestion>,
    blindPickMedia: MediaItem? = null,
    isDeepMode: Boolean = false,
    isStreaming: Boolean = false,
    isFirebaseAiActive: Boolean = false,
    onToggleDeepMode: (Boolean) -> Unit = {},
    onStopStream: () -> Unit = {},
    onRetryLast: () -> Unit = {},
    onItemClick: (MediaItem) -> Unit = {},
    onWatchNow: (MediaItem) -> Unit = {},
    onOpenTrailer: (MediaItem) -> Unit = {},
    savedIds: Set<String> = emptySet(),
    libraryItems: List<LibraryItemEntity> = emptyList(),
    followedPeople: Set<String> = emptySet(),
    favoriteGenres: List<String> = emptyList(),
    onSaveItem: (MediaItem) -> Unit = {},
    onBack: () -> Unit,
    onSendPrompt: (String, String) -> Unit,
    onRequestBlindPick: (String) -> Unit,
    onRequestQuiz: (String) -> Unit,
    onClearChat: () -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    var copiedMsgId by remember { mutableStateOf<String?>(null) }

    var mode by remember(initialMode) { mutableStateOf(initialMode) }
    var inputText by remember { mutableStateOf("") }
    var blindRevealed by remember { mutableStateOf(false) }
    var selectedQuizOpt by remember(quizState) { mutableStateOf<Int?>(null) }
    var quizScore by remember { mutableStateOf(0) }
    var quizTotal by remember { mutableStateOf(0) }
    val listState = rememberLazyListState()
    val recentUserPrompts = remember(chatMessages) {
        chatMessages
            .asReversed()
            .filter { it.isUser && it.text.isNotBlank() }
            .map { it.text.trim() }
            .distinct()
            .take(4)
    }

    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty() && mode != "blind" && mode != "quiz") {
            listState.animateScrollToItem(chatMessages.lastIndex)
        }
    }

    val modes = listOf(
        Triple("ask", "✨", CinarStrings.t("اسأل سينار", "Ask CINAR")),
        Triple("compare", "⚖️", CinarStrings.t("مقارنة عملين", "Compare")),
        Triple("scene", "🎬", CinarStrings.t("ابحث بمشهد", "Scene Finder")),
        Triple("blind", "🎭", CinarStrings.t("الاختيار الأعمى", "Blind Pick")),
        Triple("duo", "👥", CinarStrings.t("ذوق شخصين", "Smart Duo")),
        Triple("double", "🎞️", CinarStrings.t("سهرتين", "Double Feature")),
        Triple("quiz", "🏆", CinarStrings.t("اختبار", "Quiz")),
        Triple("subtitle", "📚", CinarStrings.t("الترجمة", "Subtitle Help"))
    )

    BackHandler(onBack = onBack)

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 880.dp)) {
            // Quiet-Luxury Minimal Top Bar with CINAR Monogram & Speed Tier Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                GlassCircleIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = CinarStrings.t("رجوع", "Back"),
                    tint = MaterialTheme.colorScheme.onBackground,
                    onClick = onBack
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CinarCrestLogo(sizeDp = 24.dp, showGlowRing = false)
                        CinarObsidianGlowText(
                            text = CinarStrings.t("ذكاء سينار", "CINAR AI"),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = if (LocalIsArabic.current) 0.sp else 1.8.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            glowOlive = CinarOliveSoft,
                            glowStone = CinarWarmStone
                        )
                    }
                    Text(
                        when {
                            !isFirebaseAiActive -> CinarStrings.t("معاينة محلية • فعّل Firebase للذكاء السحابي", "Local preview • Enable Firebase for live AI")
                            isDeepMode -> CinarStrings.t("وضع التحليل العميق • gemini-4-hydrogen", "Deep mode • gemini-4-hydrogen")
                            else -> CinarStrings.t("وضع الاستجابة الفورية • أسرع وأسلس", "Instant mode • fastest replies")
                        },
                        style = cinarOliveStoneGlowText(
                            MaterialTheme.typography.labelSmall,
                            isDarkSurface = isDark,
                            oliveAlpha = 0.45f,
                            blurRadius = 10f
                        ),
                        color = if (isDark) CinarChampagneGold.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                GlassCircleIconButton(
                    icon = Icons.Rounded.DeleteSweep,
                    contentDescription = CinarStrings.t("مسح المحادثة", "Clear"),
                    tint = MaterialTheme.colorScheme.onBackground,
                    onClick = onClearChat
                )
            }

            if (!isFirebaseAiActive) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isDark) Color(0xFF0A0C0A) else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("ai_local_preview_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(CinarChampagneGold)
                        )
                        Text(
                            text = CinarStrings.t(
                                "أنت الآن في وضع المعاينة المحلية من الكتالوج • الذكاء السحابي الحي يتطلب تفعيل Firebase.",
                                "Local catalog preview active • Enable Firebase setup for live cloud Gemini AI."
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Innovative Fast / Deep AI Engine Toggle Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.12f) else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val fastSelected = !isDeepMode
                        Surface(
                            onClick = { onToggleDeepMode(false) },
                            shape = RoundedCornerShape(50),
                            color = if (fastSelected) accentPrimary else Color.Transparent,
                            modifier = Modifier.height(48.dp).testTag("ai_mode_fast")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = if (fastSelected) cinarOnColor(accentPrimary) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    CinarStrings.t("فائق السرعة", "Fast"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (fastSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (fastSelected) cinarOnColor(accentPrimary) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Surface(
                            onClick = { onToggleDeepMode(true) },
                            shape = RoundedCornerShape(50),
                            color = if (isDeepMode) accentPrimary else Color.Transparent,
                            modifier = Modifier.height(48.dp).testTag("ai_mode_deep")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (isDeepMode) cinarOnColor(accentPrimary) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    CinarStrings.t("تفكير عميق", "Deep"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (isDeepMode) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isDeepMode) cinarOnColor(accentPrimary) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Monochrome Mode Pills with Crisp White Icons + Subtle Glow
            LazyRow(
                modifier = Modifier.cinarIsolateHorizontalScroll(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(modes) { (id, emoji, label) ->
                    val active = mode == id
                    val interaction = remember { MutableInteractionSource() }
                    val borderCol by animateColorAsState(
                        if (active) CinarPureWhite else Color.White.copy(alpha = 0.16f),
                        tween(200),
                        label = "ai_mode_border"
                    )
                    Surface(
                        onClick = { mode = id },
                        interactionSource = interaction,
                        shape = RoundedCornerShape(50),
                        color = if (active) accentPrimary else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, borderCol),
                        modifier = Modifier
                            .height(48.dp)
                            .cinarPressScale(interaction, 0.95f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            val activeInk = com.example.ui.theme.cinarOnColor(accentPrimary)
                            CinarGlowEmoji(
                                emoji = emoji,
                                sizeSp = 13,
                                glowSizeDp = 22.dp,
                                tint = if (active) activeInk else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = label,
                                color = if (active) activeInk else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Instant One-Tap Mood Chips Row
            val isArabicUi = LocalIsArabic.current
            val tasteAnalysisPrompt = remember(libraryItems, followedPeople, favoriteGenres, isArabicUi) {
                buildTasteAnalysisPrompt(libraryItems, followedPeople, favoriteGenres, isArabicUi)
            }
            val quickMoodChips = remember(isArabicUi, tasteAnalysisPrompt) {
                listOf(
                    "🎯" to ((if (isArabicUi) "تحليل ذوقي" else "Taste Profile") to tasteAnalysisPrompt),
                    "🌙" to ((if (isArabicUi) "غموض ليلي" else "Late Mystery") to "رشّح لي 3 أفلام غموض هادية آخر الليل بنهاية ذكية مع البوسترات"),
                    "🚀" to ((if (isArabicUi) "خيال علمي" else "Mind Sci-Fi") to "رشّح لي 3 أفلام خيال علمي فاخرة تلعب بالعقل"),
                    "⚡" to ((if (isArabicUi) "أنمي داكن" else "Dark Anime") to "رشّح لي 3 أنميات داكنة وأسطورية تشدني من أول حلقة"),
                    "🔥" to ((if (isArabicUi) "إثارة عالية" else "Thriller") to "رشّح لي 3 أفلام تشويق وإثارة عالية التقييم"),
                    "😄" to ((if (isArabicUi) "سهرة خفيفة" else "Cozy Night") to "رشّح لي 3 أفلام كوميديا دافئة ومريحة للسهرة")
                )
            }
            LazyRow(
                modifier = Modifier.cinarIsolateHorizontalScroll(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickMoodChips) { (emoji, pair) ->
                    val (label, prompt) = pair
                    val chipInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = {
                            mode = "ask"
                            onSendPrompt(prompt, "ask")
                        },
                        interactionSource = chipInteraction,
                        shape = RoundedCornerShape(50),
                        color = accentSecondary.copy(alpha = 0.22f),
                        border = BorderStroke(
                            0.9.dp,
                            Brush.horizontalGradient(listOf(accentSecondary.copy(alpha = 0.65f), accentPrimary.copy(alpha = 0.42f)))
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .cinarPressScale(chipInteraction, 0.94f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 13.dp)
                        ) {
                            CinarGlowEmoji(emoji = emoji, sizeSp = 12, glowSizeDp = 20.dp)
                            Text(
                                text = label,
                                color = MaterialTheme.colorScheme.onBackground,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Content Area
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (mode) {
                    "compare" -> {
                        item(key = "ai_compare_form") {
                            CinarAiCompareCard(
                                onCompare = { a, b ->
                                    val prompt = buildMovieComparisonPrompt(a, b, isArabicUi)
                                    mode = "ask"
                                    onSendPrompt(prompt, "ask")
                                }
                            )
                        }
                    }
                    "duo" -> {
                        item(key = "ai_cowatch_form") {
                            var partnerTaste by remember { mutableStateOf("") }
                            CinarLuxuryGlassCard(
                                shape = RoundedCornerShape(24.dp),
                                containerColor = if (isDark) Color(0xFF0A0D0A) else MaterialTheme.colorScheme.surfaceContainer,
                                accentPrimary = CinarOliveSoft,
                                accentSecondary = CinarChampagneGold,
                                modifier = Modifier.fillMaxWidth().testTag("ai_cowatch_card")
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = CinarStrings.t("توافق سهرة لاثنين", "Shared Watch Match"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = CinarStrings.t(
                                            "سأدمج ذوقك من مكتبتك مع ذوق الشخص الثاني لأقترح 3 أعمال تجمعكما.",
                                            "Combines your library taste with a partner's preference for 3 shared picks."
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    OutlinedTextField(
                                        value = partnerTaste,
                                        onValueChange = { partnerTaste = it },
                                        placeholder = {
                                            Text(
                                                CinarStrings.t("مثال: كوميديا خفيفة، أكشن سريع...", "e.g., light comedy, fast thriller...")
                                            )
                                        },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = CinarOliveSoft,
                                            unfocusedBorderColor = Color.White.copy(alpha = 0.16f)
                                        ),
                                        modifier = Modifier.fillMaxWidth().testTag("ai_cowatch_input")
                                    )
                                    CinarGradientButton(
                                        text = CinarStrings.t("اعثر على خياراتنا المشتركة", "Find Shared Picks"),
                                        onClick = {
                                            val prompt = buildCoWatchMatchPrompt(libraryItems, partnerTaste, isArabicUi)
                                            mode = "ask"
                                            onSendPrompt(prompt, "ask")
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        tag = "ai_cowatch_submit_btn"
                                    )
                                }
                            }
                        }
                    }
                    "blind" -> {
                        item {
                            CinarLuxuryGlassCard(
                                shape = RoundedCornerShape(26.dp),
                                containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.95f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CinarGlowEmoji("🎭", sizeSp = 18, glowSizeDp = 26.dp)
                                        Text(
                                            CinarStrings.t("خمّن الفيلم من التلميحات", "CINAR Blind Pick"),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        CinarStrings.t("نعطيك 3 تلميحات بدون حرق، وجرّب تخمّن قبل ما تكشف الاسم والبوستر.", "3 spoiler-free clues. Guess before revealing the poster!"),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    CinarGradientButton(
                                        text = CinarStrings.t("اقترح عملاً غامضاً", "Pick a Mystery Movie"),
                                        onClick = {
                                            blindRevealed = false
                                            onRequestBlindPick(inputText.ifBlank { "atmospheric sci-fi mystery thriller" })
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        tag = "blind_pick_button"
                                    )
                                    when (blindPickState) {
                                        is UiState.Loading -> Column(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            repeat(3) { wIdx ->
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(if (wIdx == 2) 0.72f else 1f)
                                                        .height(16.dp)
                                                        .clip(RoundedCornerShape(50))
                                                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                                        .cinarShimmerSweep(alpha = 0.14f, durationMillis = 1200)
                                                )
                                            }
                                        }
                                        is UiState.Error -> CinarSmartErrorCard(blindPickState.message)
                                        is UiState.Success -> {
                                            val pick = blindPickState.data
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                CinarMetaPill(pick.atmosphere, accent = CinarOliveSoft)
                                                CinarMetaPill(pick.genre, accent = CinarChampagneGold)
                                                CinarMetaPill(pick.year.toString())
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(18.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                            ) {
                                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Text("• ${pick.clueOne}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                                    Text("• ${pick.clueTwo}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                                    Text("• ${pick.clueThree}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                                }
                                            }
                                            AnimatedVisibility(
                                                visible = blindRevealed,
                                                enter = fadeIn() + scaleIn(spring(dampingRatio = 0.7f))
                                            ) {
                                                val revealInteraction = remember { MutableInteractionSource() }
                                                Surface(
                                                    shape = RoundedCornerShape(20.dp),
                                                    color = Color(0xFF0E1610),
                                                    border = BorderStroke(1.1.dp, CinarSuccess.copy(alpha = 0.65f)),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .cinarQuietTexture(alpha = 0.055f, isDark = true)
                                                        .cinarAnimatedLuxuryBorder(
                                                            cornerRadius = 20.dp,
                                                            borderWidth = 1.4.dp
                                                        )
                                                        .cinarPressScale(revealInteraction, 0.98f)
                                                        .clickable(
                                                            enabled = blindPickMedia != null,
                                                            interactionSource = revealInteraction,
                                                            indication = androidx.compose.foundation.LocalIndication.current
                                                        ) {
                                                            blindPickMedia?.let(onItemClick)
                                                        }
                                                ) {
                                                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        if (blindPickMedia != null) {
                                                            CinarArtworkImage(
                                                                item = blindPickMedia,
                                                                preferBackdrop = false,
                                                                contentDescription = pick.title,
                                                                modifier = Modifier.size(width = 72.dp, height = 104.dp).clip(RoundedCornerShape(14.dp))
                                                            )
                                                        }
                                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                            CinarObsidianGlowText(
                                                                text = pick.title,
                                                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                                                color = CinarPureWhite,
                                                                glowOlive = CinarOliveSoft,
                                                                glowStone = CinarWarmStone
                                                            )
                                                            Text(pick.whyMatch, style = MaterialTheme.typography.bodyMedium, color = CinarPureWhite.copy(alpha = 0.90f))
                                                            if (blindPickMedia != null) {
                                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                                    Text(CinarStrings.t("افتح التفاصيل", "Open details"), style = MaterialTheme.typography.labelSmall, color = CinarChampagneGold, fontWeight = FontWeight.Bold)
                                                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = CinarChampagneGold, modifier = Modifier.size(16.dp))
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            if (!blindRevealed) {
                                                val btnInteraction = remember { MutableInteractionSource() }
                                                Button(
                                                    onClick = { blindRevealed = true },
                                                    interactionSource = btnInteraction,
                                                    colors = ButtonDefaults.buttonColors(containerColor = CinarPureWhite, contentColor = Color.Black),
                                                    shape = RoundedCornerShape(50),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(48.dp)
                                                        .cinarPressScale(btnInteraction, 0.96f)
                                                ) {
                                                    Icon(Icons.Rounded.Visibility, contentDescription = null, tint = Color.Black)
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(CinarStrings.t("اكشف الاسم والبوستر", "Reveal Title & Poster"), fontWeight = FontWeight.Black, color = Color.Black)
                                                }
                                            }
                                        }
                                        else -> {}
                                    }
                                }
                            }
                        }
                    }

                    "quiz" -> {
                        item {
                            CinarLuxuryGlassCard(
                                shape = RoundedCornerShape(26.dp),
                                containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.95f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CinarGlowEmoji("🏆", sizeSp = 18, glowSizeDp = 26.dp)
                                        Text(
                                            CinarStrings.t("اختبار السينما والأنمي", "CINAR Movie Quiz"),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (quizTotal > 0) {
                                            CinarMetaPill(
                                                CinarStrings.t("النتيجة $quizScore/$quizTotal", "Score $quizScore/$quizTotal"),
                                                accent = accentPrimary
                                            )
                                        }
                                    }
                                    CinarGradientButton(
                                        text = CinarStrings.t("سؤال جديد", "New Trivia Question"),
                                        onClick = { onRequestQuiz(inputText.ifBlank { "famous movies, sci-fi classics, and top anime" }) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    when (quizState) {
                                        is UiState.Loading -> Column(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            repeat(4) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(44.dp)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                                        .cinarShimmerSweep(alpha = 0.14f, durationMillis = 1200)
                                                )
                                            }
                                        }
                                        is UiState.Error -> CinarSmartErrorCard(quizState.message)
                                        is UiState.Success -> {
                                            val q = quizState.data
                                            Text(q.question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                            q.options.forEachIndexed { idx, opt ->
                                                val chosen = selectedQuizOpt == idx
                                                val isCorrect = idx == q.correctIndex
                                                val targetBg = when {
                                                    selectedQuizOpt == null -> MaterialTheme.colorScheme.surfaceVariant
                                                    isCorrect -> CinarSuccess.copy(alpha = 0.24f)
                                                    chosen && !isCorrect -> CinarDanger.copy(alpha = 0.28f)
                                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                                }
                                                val animBg by animateColorAsState(targetBg, tween(220), label = "quiz_opt_bg")
                                                val optInteraction = remember { MutableInteractionSource() }
                                                Surface(
                                                    onClick = {
                                                        if (selectedQuizOpt == null) {
                                                            selectedQuizOpt = idx
                                                            quizTotal++
                                                            if (isCorrect) quizScore++
                                                        }
                                                    },
                                                    interactionSource = optInteraction,
                                                    shape = RoundedCornerShape(16.dp),
                                                    color = animBg,
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (selectedQuizOpt != null && isCorrect) CinarSuccess
                                                        else if (chosen && !isCorrect) CinarDanger
                                                        else MaterialTheme.colorScheme.outlineVariant
                                                    ),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .cinarPressScale(optInteraction, 0.98f)
                                                ) {
                                                    Text(opt, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(14.dp))
                                                }
                                            }
                                            if (selectedQuizOpt != null) {
                                                val wasCorrect = selectedQuizOpt == q.correctIndex
                                                Surface(
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = (if (wasCorrect) CinarSuccess else CinarDanger).copy(alpha = 0.16f),
                                                    border = BorderStroke(0.9.dp, (if (wasCorrect) CinarSuccess else CinarDanger).copy(alpha = 0.55f)),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(12.dp),
                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Text(
                                                            text = if (wasCorrect) CinarStrings.t("إجابة صحيحة! أحسنت", "Correct Answer!")
                                                            else CinarStrings.t("إجابة غير صحيحة", "Not Quite"),
                                                            color = if (wasCorrect) CinarSuccess else CinarDanger,
                                                            style = MaterialTheme.typography.labelLarge,
                                                            fontWeight = FontWeight.ExtraBold
                                                        )
                                                        Text(q.explanation, color = CinarChampagneGold, style = MaterialTheme.typography.bodyMedium)
                                                    }
                                                }
                                            }
                                        }
                                        else -> {}
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        if (chatMessages.isEmpty()) {
                            item {
                                CinarLuxuryGlassCard(
                                    shape = RoundedCornerShape(26.dp),
                                    containerColor = if (isDark) Color(0xFF090B09) else MaterialTheme.colorScheme.surfaceContainer,
                                    accentPrimary = CinarOliveSoft,
                                    accentSecondary = CinarWarmStone,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            CinarGlowIcon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, iconSize = 20.dp)
                                            Text(
                                                when (mode) {
                                                    "scene" -> CinarStrings.t("اوصف أي مشهد تتذكره وسأجيب لك العمل ببوستره!", "Describe a scene and I'll find the title + poster!")
                                                    "duo" -> CinarStrings.t("اكتب ذوقك وذوق خويك، وبأقترح عملاً يرضيكم الاثنين.", "Share two tastes for the perfect shared watch.")
                                                    "double" -> CinarStrings.t("عطني مود سهرتك وبأرشح لك فيلمين ورا بعض.", "Pick a vibe for a curated Double Feature.")
                                                    "subtitle" -> CinarStrings.t("عندك مشكلة توقيت أو خط بالترجمة؟ قل لي وأضبطها معك.", "Tell me your subtitle issue for a quick fix.")
                                                    else -> CinarStrings.t("حياك! قل لي وش بخاطرك تشوف الليلة وبأرشح لك بالبوسترات.", "Hi! Tell me what you feel like watching tonight.")
                                                },
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        val suggestions = when (mode) {
                                            "scene" -> listOf(
                                                "🎬" to CinarStrings.t("فيلم فيه سفينة فضاء تمر بثقب أسود والزمن يتغير", "Spaceship goes near a black hole and time slows down"),
                                                "⚡" to CinarStrings.t("أنمي ولد يلقى دفتر إذا كتب فيه اسم أحد يموت", "Anime boy finds a notebook that kills anyone written inside")
                                            )
                                            "duo" -> listOf(
                                                "🎭" to CinarStrings.t("أنا أحب الغموض والجريمة، وصديقي يحب الكوميديا", "I love dark mystery and my friend loves light comedy"),
                                                "🚀" to CinarStrings.t("سهرة عائلية حماسية تناسب الكل بدون تعقيد", "Exciting family-friendly night everyone will enjoy")
                                            )
                                            "double" -> listOf(
                                                "🎞️" to CinarStrings.t("فيلمين خيال علمي مترابطين بنفس الجو الليلي الهادئ", "Two sci-fi movies with the same nocturnal calm atmosphere"),
                                                "🕵️" to CinarStrings.t("فيلم تحقيق كلاسيكي يتبعه فيلم غموض حديث", "Classic detective movie followed by a modern mystery")
                                            )
                                            "subtitle" -> listOf(
                                                "⏱️" to CinarStrings.t("الترجمة تسبق الصوت بثانيتين، كيف أضبطها؟", "Subtitles are 2 seconds ahead, how do I sync them?"),
                                                "🎨" to CinarStrings.t("ما أفضل خط وحجم للترجمة العربية داخل المشغل؟", "Best Arabic font and size for subtitles in the player?")
                                            )
                                            else -> listOf(
                                                "🕵️" to CinarStrings.t("أبي فيلم غموض هادي بنهاية ذكية", "Calm mystery movie with a clever ending"),
                                                "⚡" to CinarStrings.t("أنمي قصير أسطوري يشدّك من أول حلقة", "Short legendary anime that hooks from episode 1"),
                                                "🔥" to CinarStrings.t("رشّح لي 3 أفلام مظلومة إعلامياً مع صورها", "3 underrated hidden gem movies with posters"),
                                                "📺" to CinarStrings.t("مسلسل تشويق يخليك تكمّل كل الحلقات", "Binge-worthy thriller series")
                                            )
                                        }
                                        suggestions.forEach { (emoji, s) ->
                                            val sugInteraction = remember { MutableInteractionSource() }
                                            Surface(
                                                onClick = { onSendPrompt(s, mode) },
                                                interactionSource = sugInteraction,
                                                shape = RoundedCornerShape(16.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .cinarPressScale(sugInteraction, 0.98f)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    CinarGlowEmoji(emoji = emoji, sizeSp = 16, glowSizeDp = 24.dp)
                                                    Text(s, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        items(chatMessages, key = { it.id }) { msg ->
                            val isLastAssistant = !msg.isUser && msg.id == chatMessages.lastOrNull { !it.isUser }?.id
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn() + slideInVertically { it / 5 }
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(
                                            topStart = 22.dp,
                                            topEnd = 22.dp,
                                            bottomStart = if (msg.isUser) 22.dp else 6.dp,
                                            bottomEnd = if (msg.isUser) 6.dp else 22.dp
                                        ),
                                        color = if (msg.isUser) accentPrimary else if (isDark) Color(0xFF090B09) else MaterialTheme.colorScheme.surfaceContainer,
                                        border = BorderStroke(
                                            1.dp,
                                            if (!msg.isUser) {
                                                Brush.linearGradient(
                                                    listOf(
                                                        CinarOliveSoft.copy(alpha = 0.50f),
                                                        CinarWarmStone.copy(alpha = 0.24f)
                                                    )
                                                )
                                            } else {
                                                Brush.linearGradient(
                                                    listOf(
                                                        CinarPureWhite.copy(alpha = 0.45f),
                                                        CinarOliveSoft.copy(alpha = 0.35f)
                                                    )
                                                )
                                            }
                                        ),
                                        shadowElevation = if (msg.isUser) 6.dp else 4.dp,
                                        modifier = Modifier.fillMaxWidth(if (msg.isUser) 0.82f else 0.94f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (!msg.isUser) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                                    ) {
                                                        CinarCrestLogo(sizeDp = 19.dp, showGlowRing = false, ringWidth = 0.7.dp)
                                                        Box(
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .clip(CircleShape)
                                                                .background(if (msg.isDeepMode) CinarChampagneGold else CinarOliveSoft)
                                                        )
                                                        Text(
                                                            text = if (msg.isDeepMode) CinarStrings.t("سينار عميق", "CINAR DEEP")
                                                            else CinarStrings.t("سينار سريع", "CINAR FAST"),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isDark) CinarWarmStone else MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                        if (msg.responseTimeMs > 0L && !msg.isStreaming) {
                                                            val secLabel = String.format(Locale.US, "%.1f", msg.responseTimeMs / 1000.0)
                                                            Text(
                                                                text = CinarStrings.t("• $secLabel ث", "• ${secLabel}s"),
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = CinarOliveSoft
                                                            )
                                                        }
                                                    }
                                                    if (!msg.isStreaming && msg.text.isNotBlank()) {
                                                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                            IconButton(
                                                                onClick = {
                                                                    clipboardManager.setText(AnnotatedString(msg.text))
                                                                    copiedMsgId = msg.id
                                                                }
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Rounded.ContentCopy,
                                                                    contentDescription = CinarStrings.t("نسخ الرد", "Copy reply"),
                                                                    tint = if (copiedMsgId == msg.id) CinarOliveSoft else MaterialTheme.colorScheme.onSurfaceVariant,
                                                                    modifier = Modifier.size(16.dp)
                                                                )
                                                            }
                                                            val shareTitle = CinarStrings.t("مشاركة ترشيح سينار", "Share CINAR pick")
                                                            IconButton(
                                                                onClick = {
                                                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                                        type = "text/plain"
                                                                        putExtra(Intent.EXTRA_TEXT, msg.text)
                                                                    }
                                                                    runCatching {
                                                                        context.startActivity(Intent.createChooser(shareIntent, shareTitle))
                                                                    }
                                                                }
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Rounded.Share,
                                                                    contentDescription = CinarStrings.t("مشاركة", "Share"),
                                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                    modifier = Modifier.size(16.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            Text(
                                                text = msg.text,
                                                color = if (msg.isUser) cinarOnColor(accentPrimary) else MaterialTheme.colorScheme.onSurface,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = if (msg.isUser) FontWeight.SemiBold else FontWeight.Normal,
                                                lineHeight = 24.sp
                                            )
                                        }
                                    }

                                    // Real TMDB Poster Carousel inside AI reply
                                    if (!msg.isUser && msg.recommendedItems.isNotEmpty()) {
                                        LazyRow(
                                            modifier = Modifier.cinarIsolateHorizontalScroll(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            contentPadding = PaddingValues(end = 12.dp)
                                        ) {
                                            items(msg.recommendedItems, key = { "${msg.id}_${it.id}" }) { rec ->
                                                AiPosterSuggestionCard(
                                                    item = rec,
                                                    onClick = { onItemClick(rec) },
                                                    onWatchNow = { onWatchNow(rec) },
                                                    onOpenTrailer = { onOpenTrailer(rec) },
                                                    isSaved = rec.id in savedIds,
                                                    onSave = { onSaveItem(rec) }
                                                )
                                            }
                                        }
                                    }

                                    // Smart multi-turn follow-up chips under the latest completed AI reply
                                    if (isLastAssistant && !msg.isStreaming && !isStreaming && mode != "blind" && mode != "quiz") {
                                        val followUps = listOf(
                                            CinarStrings.t("أقصر من ساعتين", "Under 2h") to CinarStrings.t("اقترح بدائل مشابهة لكن أقصر من ساعتين", "Suggest similar ones under 2 hours"),
                                            CinarStrings.t("أغمق وأعمق", "Darker") to CinarStrings.t("أريد خيارات أغمق وأكثر عمقاً نفسياً", "Give me darker, deeper options"),
                                            CinarStrings.t("نسخة أنمي", "Anime pick") to CinarStrings.t("عطني أنمي بنفس هذا الأسلوب والأجواء", "Give me an anime with the same vibe"),
                                            CinarStrings.t("إصدارات أحدث", "Newer") to CinarStrings.t("اقترح أعمالاً أحدث بنفس الجودة", "Suggest newer titles with the same quality")
                                        )
                                        LazyRow(
                                            modifier = Modifier.cinarIsolateHorizontalScroll(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            items(followUps, key = { "fu_${it.first}" }) { (label, prompt) ->
                                                Surface(
                                                    onClick = { onSendPrompt(prompt, mode) },
                                                    shape = RoundedCornerShape(50),
                                                    color = CinarOliveDeep.copy(alpha = if (isDark) 0.50f else 0.14f),
                                                    border = BorderStroke(0.8.dp, CinarOliveSoft.copy(alpha = 0.45f)),
                                                    modifier = Modifier.height(48.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                                        Text(
                                                            text = label,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = if (isDark) CinarChampagneGold else MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (streamingState is UiState.Loading) {
                            item {
                                CinarLuxuryGlassCard(
                                    shape = RoundedCornerShape(22.dp),
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier.fillMaxWidth(0.92f)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .cinarShimmerSweep(alpha = 0.08f, durationMillis = 1500)
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(accentSecondary)
                                            )
                                            Text(
                                                if (isDeepMode) CinarStrings.t("يحلّل بعمق ويجهّز البوسترات...", "Reasoning deeply & loading posters...")
                                                else CinarStrings.t("يفكّر بسرعة فائقة ويجهّز البوسترات...", "Responding instantly & loading posters..."),
                                                color = accentPrimary,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            repeat(2) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(104.dp)
                                                        .height(112.dp)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(if (isDark) CinarPureWhite.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.06f))
                                                        .cinarShimmerSweep(alpha = 0.14f, durationMillis = 1300)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (streamingState is UiState.Error) {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CinarSmartErrorCard(streamingState.message, streamingState.suggestion)
                                    Button(
                                        onClick = onRetryLast,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = accentPrimary,
                                            contentColor = cinarOnColor(accentPrimary)
                                        ),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.height(48.dp).testTag("ai_retry_button")
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(CinarStrings.t("إعادة المحاولة", "Retry"), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Mood & Recent Prompt Chips Strip
            if (mode != "quiz" && mode != "blind") {
                val quickBarPrompts = listOf(
                    CinarStrings.t("غموض هادئ", "Calm Mystery") to CinarStrings.t("رشّح لي فيلم غموض هادئ بنهاية ذكية", "Recommend a calm mystery movie with a clever ending"),
                    CinarStrings.t("خيال علمي ليلي", "Night Sci-Fi") to CinarStrings.t("فيلم خيال علمي بأجواء ليلية فخمة", "Nocturnal quiet-luxury sci-fi film"),
                    CinarStrings.t("أنمي قصير", "Short Anime") to CinarStrings.t("أنمي قصير يشدّك من أول حلقة", "Short anime that hooks from episode 1"),
                    CinarStrings.t("تحفة مظلومة", "Hidden Gem") to CinarStrings.t("أفلام مظلومة إعلامياً بتقييم عالٍ", "Underrated high-rated hidden gem movies")
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .cinarIsolateHorizontalScroll()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                ) {
                    if (recentUserPrompts.isNotEmpty()) {
                        items(recentUserPrompts, key = { "recent_$it" }) { prev ->
                            Surface(
                                onClick = { onSendPrompt(prev, mode) },
                                shape = RoundedCornerShape(50),
                                color = CinarOliveDeep.copy(alpha = if (isDark) 0.60f else 0.16f),
                                border = BorderStroke(0.8.dp, CinarOliveSoft.copy(alpha = 0.45f)),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                    Text(
                                        text = prev,
                                        color = if (isDark) CinarChampagneGold else MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.width(120.dp)
                                    )
                                }
                            }
                        }
                    }
                    items(quickBarPrompts, key = { it.first }) { (label, prompt) ->
                        Surface(
                            onClick = { onSendPrompt(prompt, mode) },
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(0.8.dp, CinarWarmStone.copy(alpha = 0.30f)),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                Text(
                                    text = label,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Sleek Quiet-Luxury Adaptive Input Bar
            Surface(
                color = if (isDark) Color(0xFF070807) else MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(
                            CinarOliveSoft.copy(alpha = 0.42f),
                            CinarWarmStone.copy(alpha = 0.22f),
                            CinarOliveMuted.copy(alpha = 0.34f)
                        )
                    )
                ),
                shadowElevation = 12.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val canSend = inputText.isNotBlank()
                    val sendContainerColor by animateColorAsState(
                        targetValue = if (canSend) accentPrimary else MaterialTheme.colorScheme.surfaceVariant,
                        animationSpec = tween(220),
                        label = "ai_send_bg"
                    )
                    val sendIconTint by animateColorAsState(
                        targetValue = if (canSend) cinarOnColor(accentPrimary) else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(220),
                        label = "ai_send_fg"
                    )
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                CinarStrings.t("اكتب سؤالك أو مزاجك ببساطة...", "Ask simply or describe a scene..."),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CinarOliveSoft,
                            unfocusedBorderColor = CinarWarmStone.copy(alpha = 0.30f),
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.weight(1f).testTag("ai_prompt_input"),
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 3
                    )
                    val sendInteraction = remember { MutableInteractionSource() }
                    Surface(
                        shape = CircleShape,
                        color = if (isStreaming) CinarDanger.copy(alpha = 0.90f) else sendContainerColor,
                        border = BorderStroke(
                            1.dp,
                            if (isStreaming) CinarDanger
                            else if (canSend) CinarOliveSoft
                            else CinarWarmStone.copy(alpha = 0.28f)
                        ),
                        shadowElevation = if (canSend || isStreaming) 8.dp else 0.dp,
                        modifier = Modifier
                            .size(50.dp)
                            .cinarPressScale(sendInteraction, 0.90f)
                    ) {
                        IconButton(
                            onClick = {
                                if (isStreaming) {
                                    onStopStream()
                                } else {
                                    val text = inputText.trim()
                                    if (text.isNotBlank()) {
                                        when (mode) {
                                            "blind" -> onRequestBlindPick(text)
                                            "quiz" -> onRequestQuiz(text)
                                            else -> onSendPrompt(text, mode)
                                        }
                                        inputText = ""
                                    }
                                }
                            },
                            enabled = isStreaming || canSend,
                            interactionSource = sendInteraction,
                            modifier = Modifier.testTag(if (isStreaming) "ai_stop_button" else "ai_send_button")
                        ) {
                            if (isStreaming) {
                                Icon(
                                    Icons.Rounded.Stop,
                                    contentDescription = CinarStrings.t("إيقاف", "Stop"),
                                    tint = CinarPureWhite
                                )
                            } else {
                                Icon(
                                    Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = CinarStrings.t("إرسال", "Send"),
                                    tint = sendIconTint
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

@Composable
private fun AiPosterSuggestionCard(
    item: MediaItem,
    onClick: () -> Unit,
    onWatchNow: () -> Unit,
    onOpenTrailer: () -> Unit,
    isSaved: Boolean = false,
    onSave: () -> Unit = {}
) {
    CinarLuxuryGlassCard(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        containerColor = Color(0xFF070807),
        accentPrimary = CinarOliveSoft,
        accentSecondary = CinarWarmStone,
        modifier = Modifier.width(212.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(194.dp)) {
            CinarArtworkImage(
                item = item,
                preferBackdrop = false,
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))))
            )
            Box(modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)) {
                CinarRatingPill(item.rating)
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xC20E110E),
                border = BorderStroke(0.75.dp, CinarOliveSoft.copy(alpha = 0.45f)),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 8.dp, vertical = 7.dp)
            ) {
                Text(
                    text = CinarStrings.t("التفاصيل", "Details"),
                    style = MaterialTheme.typography.labelSmall,
                    color = CinarPureWhite,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CinarObsidianGlowText(
                text = item.title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                color = CinarPureWhite,
                glowOlive = CinarOliveSoft,
                glowStone = CinarWarmStone,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${item.year} • ${CinarStrings.t(item.type.labelAr, item.type.labelEn)}",
                style = MaterialTheme.typography.labelSmall,
                color = CinarWarmStone,
                maxLines = 1
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val watchInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = onWatchNow,
                    interactionSource = watchInteraction,
                    shape = RoundedCornerShape(50),
                    color = CinarPureWhite,
                    border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.72f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .cinarPressScale(watchInteraction, 0.95f)
                        .testTag("ai_watch_now_${item.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = Color(0xFF0A0B0A),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = CinarStrings.t("شاهد", "Watch"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0A0B0A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                GlassCircleIconButton(
                    icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = CinarStrings.t(
                        if (isSaved) "محفوظ في المكتبة" else "حفظ للمشاهدة",
                        if (isSaved) "Saved" else "Save"
                    ),
                    tint = if (isSaved) CinarChampagneGold else CinarWarmStone,
                    onClick = onSave,
                    tag = "ai_save_${item.id}"
                )
                GlassCircleIconButton(
                    icon = Icons.Rounded.PlayCircle,
                    contentDescription = CinarStrings.t("الإعلان", "Trailer"),
                    tint = CinarWarmStone,
                    onClick = onOpenTrailer,
                    tag = "ai_trailer_${item.id}"
                )
            }
        }
    }
}
