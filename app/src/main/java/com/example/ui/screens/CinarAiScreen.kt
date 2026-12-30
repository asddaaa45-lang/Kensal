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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.core.MediaItem
import com.example.core.UiState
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
import com.example.ui.components.CinarRatingPill
import com.example.ui.components.CinarSmartErrorCard
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.theme.CinarCrimson
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarRoyalYellow
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary

@Composable
fun CinarAiScreen(
    initialMode: String = "ask",
    chatMessages: List<AiChatMessage>,
    streamingState: UiState<String>,
    blindPickState: UiState<AiBlindPick>,
    quizState: UiState<AiQuizQuestion>,
    blindPickMedia: MediaItem? = null,
    onItemClick: (MediaItem) -> Unit = {},
    onBack: () -> Unit,
    onSendPrompt: (String, String) -> Unit,
    onRequestBlindPick: (String) -> Unit,
    onRequestQuiz: (String) -> Unit,
    onClearChat: () -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current

    var mode by remember(initialMode) { mutableStateOf(initialMode) }
    var inputText by remember { mutableStateOf("") }
    var blindRevealed by remember { mutableStateOf(false) }
    var selectedQuizOpt by remember(quizState) { mutableStateOf<Int?>(null) }
    val listState = rememberLazyListState()

    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty() && mode != "blind" && mode != "quiz") {
            listState.animateScrollToItem(chatMessages.lastIndex)
        }
    }

    val modes = listOf(
        Triple("ask", "✨", CinarStrings.t("اسأل سينار", "Ask CINAR")),
        Triple("scene", "🎬", CinarStrings.t("ابحث بمشهد", "Scene Finder")),
        Triple("blind", "🎭", CinarStrings.t("الاختيار الأعمى", "Blind Pick")),
        Triple("duo", "👥", CinarStrings.t("ذوق شخصين", "Smart Duo")),
        Triple("double", "🎞️", CinarStrings.t("سهرتين", "Double Feature")),
        Triple("quiz", "🏆", CinarStrings.t("اختبار", "Quiz")),
        Triple("subtitle", "📚", CinarStrings.t("الترجمة", "Subtitle Help"))
    )

    BackHandler(onBack = onBack)

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Sleek Monochrome Top Bar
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
                    tint = CinarPureWhite,
                    onClick = onBack
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CinarGlowIcon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CinarPureWhite, iconSize = 18.dp)
                        Text(
                            CinarStrings.t("مساعد سينار الذكي", "CINAR AI"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Text(
                        CinarStrings.t("ردود بسيطة وسريعة مع صور وبوسترات حقيقية", "Simple picks with real posters"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                GlassCircleIconButton(
                    icon = Icons.Rounded.DeleteSweep,
                    contentDescription = CinarStrings.t("مسح المحادثة", "Clear"),
                    tint = CinarPureWhite,
                    onClick = onClearChat
                )
            }

            // Monochrome Mode Pills with Crisp White Icons + Subtle Glow
            LazyRow(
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
                        color = if (active) CinarPureWhite else Color(0xFF101015).copy(alpha = 0.90f),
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
                            CinarGlowEmoji(
                                emoji = emoji,
                                sizeSp = 13,
                                glowSizeDp = 22.dp,
                                tint = if (active) Color.Black else CinarPureWhite
                            )
                            Text(
                                text = label,
                                color = if (active) Color.Black else CinarPureWhite,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (active) FontWeight.Black else FontWeight.SemiBold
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
                    "blind" -> {
                        item {
                            CinarLuxuryGlassCard(
                                shape = RoundedCornerShape(26.dp),
                                containerColor = Color(0xFF0A0A0E).copy(alpha = 0.95f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CinarGlowEmoji("🎭", sizeSp = 18, glowSizeDp = 26.dp)
                                        Text(
                                            CinarStrings.t("خمّن الفيلم من التلميحات", "CINAR Blind Pick"),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Black,
                                            color = CinarPureWhite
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
                                        is UiState.Loading -> Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                            CircularProgressIndicator(color = CinarPureWhite)
                                        }
                                        is UiState.Error -> CinarSmartErrorCard(blindPickState.message)
                                        is UiState.Success -> {
                                            val pick = blindPickState.data
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                CinarMetaPill(pick.atmosphere, accent = CinarPureWhite)
                                                CinarMetaPill(pick.genre, accent = CinarRoyalYellow)
                                                CinarMetaPill(pick.year.toString())
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(18.dp),
                                                color = Color(0xFF060608),
                                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                                            ) {
                                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Text("• ${pick.clueOne}", style = MaterialTheme.typography.bodyMedium, color = CinarPureWhite)
                                                    Text("• ${pick.clueTwo}", style = MaterialTheme.typography.bodyMedium, color = CinarPureWhite)
                                                    Text("• ${pick.clueThree}", style = MaterialTheme.typography.bodyMedium, color = CinarPureWhite)
                                                }
                                            }
                                            AnimatedVisibility(
                                                visible = blindRevealed,
                                                enter = fadeIn() + scaleIn(spring(dampingRatio = 0.7f))
                                            ) {
                                                val revealInteraction = remember { MutableInteractionSource() }
                                                Surface(
                                                    shape = RoundedCornerShape(20.dp),
                                                    color = CinarSuccess.copy(alpha = 0.12f),
                                                    border = BorderStroke(1.dp, CinarSuccess.copy(alpha = 0.65f)),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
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
                                                            Text(pick.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = CinarSuccess)
                                                            Text(pick.whyMatch, style = MaterialTheme.typography.bodyMedium, color = CinarPureWhite)
                                                            if (blindPickMedia != null) {
                                                                Text(CinarStrings.t("اضغط لفتح التفاصيل ←", "Tap to open details →"), style = MaterialTheme.typography.labelSmall, color = CinarRoyalYellow)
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
                                containerColor = Color(0xFF0A0A0E).copy(alpha = 0.95f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CinarGlowEmoji("🏆", sizeSp = 18, glowSizeDp = 26.dp)
                                        Text(
                                            CinarStrings.t("اختبار السينما والأنمي", "CINAR Movie Quiz"),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Black,
                                            color = CinarPureWhite
                                        )
                                    }
                                    CinarGradientButton(
                                        text = CinarStrings.t("سؤال جديد", "New Trivia Question"),
                                        onClick = { onRequestQuiz(inputText.ifBlank { "famous movies, sci-fi classics, and top anime" }) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    when (quizState) {
                                        is UiState.Loading -> Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                            CircularProgressIndicator(color = CinarPureWhite)
                                        }
                                        is UiState.Error -> CinarSmartErrorCard(quizState.message)
                                        is UiState.Success -> {
                                            val q = quizState.data
                                            Text(q.question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = CinarPureWhite)
                                            q.options.forEachIndexed { idx, opt ->
                                                val chosen = selectedQuizOpt == idx
                                                val isCorrect = idx == q.correctIndex
                                                val targetBg = when {
                                                    selectedQuizOpt == null -> Color(0xFF0D0D12)
                                                    isCorrect -> CinarSuccess.copy(alpha = 0.24f)
                                                    chosen && !isCorrect -> CinarCrimson.copy(alpha = 0.28f)
                                                    else -> Color(0xFF0D0D12)
                                                }
                                                val animBg by animateColorAsState(targetBg, tween(220), label = "quiz_opt_bg")
                                                val optInteraction = remember { MutableInteractionSource() }
                                                Surface(
                                                    onClick = { if (selectedQuizOpt == null) selectedQuizOpt = idx },
                                                    interactionSource = optInteraction,
                                                    shape = RoundedCornerShape(16.dp),
                                                    color = animBg,
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (selectedQuizOpt != null && isCorrect) CinarSuccess
                                                        else if (chosen && !isCorrect) CinarCrimson
                                                        else Color.White.copy(alpha = 0.16f)
                                                    ),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .cinarPressScale(optInteraction, 0.98f)
                                                ) {
                                                    Text(opt, color = CinarPureWhite, modifier = Modifier.padding(14.dp))
                                                }
                                            }
                                            if (selectedQuizOpt != null) {
                                                Text(q.explanation, color = CinarRoyalYellow, style = MaterialTheme.typography.bodyMedium)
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
                                    containerColor = Color(0xFF0A0A0E).copy(alpha = 0.95f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .cinarShimmerSweep(alpha = 0.05f, durationMillis = 4400)
                                ) {
                                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            CinarGlowIcon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CinarPureWhite, iconSize = 20.dp)
                                            Text(
                                                when (mode) {
                                                    "scene" -> CinarStrings.t("اوصف أي مشهد تتذكره وسأجيب لك الفيلم وصورته!", "Describe a scene and I'll find the title + poster!")
                                                    "duo" -> CinarStrings.t("اكتب ذوقك وذوق خويك، وبأقترح عمل يرضيكم الاثنين.", "Share two tastes for the perfect shared watch.")
                                                    "double" -> CinarStrings.t("عطني مزاج سهرتك وبأرشح فيلمين ورا بعض.", "Pick a vibe for a curated Double Feature.")
                                                    "subtitle" -> CinarStrings.t("عندك مشكلة توقيت أو خط بالترجمة؟ قل لي وأساعدك.", "Tell me your subtitle issue for a quick fix.")
                                                    else -> CinarStrings.t("هلا! قل لي وش ودك تشوف الليلة وبأرشح لك مع الصور والبوسترات.", "Hi! Tell me what you feel like watching tonight.")
                                                },
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = CinarPureWhite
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
                                                color = Color(0xFF121218),
                                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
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
                                                    Text(s, style = MaterialTheme.typography.bodyMedium, color = CinarPureWhite)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        items(chatMessages, key = { it.id }) { msg ->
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
                                        color = if (msg.isUser) CinarPureWhite else Color(0xFF0D0D12),
                                        border = if (!msg.isUser) BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)) else null,
                                        shadowElevation = if (msg.isUser) 8.dp else 4.dp,
                                        modifier = Modifier.fillMaxWidth(if (msg.isUser) 0.82f else 0.94f)
                                    ) {
                                        Text(
                                            text = msg.text,
                                            color = if (msg.isUser) Color.Black else CinarPureWhite,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (msg.isUser) FontWeight.SemiBold else FontWeight.Normal,
                                            lineHeight = 24.sp,
                                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 12.dp)
                                        )
                                    }

                                    // Real TMDB Poster Carousel inside AI reply
                                    if (!msg.isUser && msg.recommendedItems.isNotEmpty()) {
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            contentPadding = PaddingValues(end = 12.dp)
                                        ) {
                                            items(msg.recommendedItems, key = { "${msg.id}_${it.id}" }) { rec ->
                                                AiPosterSuggestionCard(
                                                    item = rec,
                                                    onClick = { onItemClick(rec) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (streamingState is UiState.Loading) {
                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = CinarPureWhite, strokeWidth = 2.dp)
                                    Text(CinarStrings.t("يفكّر ويجهّز لك البوسترات...", "Picking titles & posters..."), color = CinarRoyalYellow)
                                }
                            }
                        }
                        if (streamingState is UiState.Error) {
                            item {
                                CinarSmartErrorCard(streamingState.message, streamingState.suggestion)
                            }
                        }
                    }
                }
            }

            // Sleek Pure Monochrome Input Bar
            Surface(
                color = Color(0xFF07070A).copy(alpha = 0.96f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
                            focusedBorderColor = CinarPureWhite,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.20f),
                            focusedContainerColor = Color(0xFF101015),
                            unfocusedContainerColor = Color(0xFF0C0C10),
                            focusedTextColor = CinarPureWhite,
                            unfocusedTextColor = CinarPureWhite
                        ),
                        modifier = Modifier.weight(1f).testTag("ai_prompt_input"),
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 3
                    )
                    val sendInteraction = remember { MutableInteractionSource() }
                    Surface(
                        shape = CircleShape,
                        color = CinarPureWhite,
                        border = BorderStroke(1.dp, CinarPureWhite),
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .size(50.dp)
                            .cinarPressScale(sendInteraction, 0.90f)
                    ) {
                        IconButton(
                            onClick = {
                                val text = inputText.trim()
                                if (text.isNotBlank()) {
                                    when (mode) {
                                        "blind" -> onRequestBlindPick(text)
                                        "quiz" -> onRequestQuiz(text)
                                        else -> onSendPrompt(text, mode)
                                    }
                                    inputText = ""
                                }
                            },
                            interactionSource = sendInteraction,
                            modifier = Modifier.testTag("ai_send_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = Color.Black)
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
    onClick: () -> Unit
) {
    CinarLuxuryGlassCard(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        containerColor = Color(0xFF0C0C10),
        modifier = Modifier.width(136.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(176.dp)) {
            CinarArtworkImage(
                item = item,
                preferBackdrop = false,
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))))
            )
            Box(modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)) {
                CinarRatingPill(item.rating)
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(CinarPureWhite)
                    .border(1.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
            }
        }
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                item.title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Black,
                color = CinarPureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${item.year} • ${CinarStrings.t(item.type.labelAr, item.type.labelEn)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
