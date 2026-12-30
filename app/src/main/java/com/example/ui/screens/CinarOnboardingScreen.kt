package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.CinarStrings
import com.example.core.RealAvatarCategory
import com.example.core.RealAvatarOption
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarGlowEmoji
import com.example.ui.components.CinarGlowIcon
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarProfileAvatar
import com.example.ui.components.CinarRealAvatarPicker
import com.example.ui.components.CinarStaggeredReveal
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.theme.CinarCrimson
import com.example.ui.theme.CinarCrimsonGlow
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarRoyalYellow
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary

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
    ) -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current

    var stage by remember { mutableIntStateOf(0) } // 0 = Welcome, 1 = Build Your Profile, 2 = End-to-End Guide
    var isArabic by remember(initialArabic) { mutableStateOf(initialArabic) }

    // User-owned profile fields (never silently pre-created)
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
            // Monochrome Header + Language Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0E0E12))
                            .border(1.5.dp, Brush.sweepGradient(listOf(CinarPureWhite, CinarRoyalYellow, CinarCrimson, CinarPureWhite)), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        CinarGlowIcon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "CINAR",
                            tint = CinarPureWhite,
                            iconSize = 20.dp
                        )
                    }
                    Column {
                        Text(
                            text = if (isArabic) "سينار" else "CINAR",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (isArabic) "سينما بالأبيض والأسود" else "Monochrome Cinema",
                            style = MaterialTheme.typography.labelSmall,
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
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.36f)),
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
                        CinarGlowIcon(Icons.Rounded.Language, contentDescription = "Language", tint = MaterialTheme.colorScheme.onBackground, iconSize = 17.dp)
                        Text(if (isArabic) "EN" else "عربي", color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Interactive 3-Step Indicator Bar
            val stepLabels = remember(isArabic) {
                if (isArabic) listOf("١. البداية", "٢. ملفك الشخصي", "٣. دليل البداية")
                else listOf("1. Welcome", "2. Your Profile", "3. Full Guide")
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
                            active -> MaterialTheme.colorScheme.onBackground
                            completed -> MaterialTheme.colorScheme.onBackground.copy(alpha = 0.16f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (active) CinarPureWhite else Color.White.copy(alpha = 0.16f)
                        ),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (active) FontWeight.Black else FontWeight.SemiBold,
                                color = if (active) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            AnimatedContent(
                targetState = stage,
                transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
                label = "onboarding_stage"
            ) { currentStage ->
                when (currentStage) {
                    // STAGE 0: Welcome & Monochrome Philosophy
                    0 -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CinarStaggeredReveal(index = 0) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CinarGlowEmoji(emoji = "🎬", sizeSp = 40, glowSizeDp = 68.dp)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = if (isArabic) "أهلاً بك في سينار" else "Welcome to CINAR",
                                        style = MaterialTheme.typography.displaySmall,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = if (isArabic)
                                            "تصميم مريح للعين بالأبيض والأسود مع توهج خفيف للأيقونات والإيموجيات.\nهنا أنت من يصنع ملفه الشخصي بنفسه وتتحكم بكل تفاصيل تجربتك من البداية للنهاية."
                                        else
                                            "Eye-friendly black & white cinema with subtle crimson and royal yellow icon glows.\nYou create your own profile and learn every feature from start to finish.",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            CinarStaggeredReveal(index = 1) {
                                CinarLuxuryGlassCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                        OnboardingBulletRow(
                                            emoji = "👤",
                                            title = if (isArabic) "ملفك الشخصي بيدك ١٠٠٪" else "100% User-Created Profile",
                                            desc = if (isArabic) "بدون حساب تلقائي — اكتب اسمك واختر صورة حقيقية لممثل أو شخصية أنمي أو ألعاب أو من ألبومك." else "No auto-generated profile — enter your name and pick a real actor, anime, game hero, or album photo."
                                        )
                                        OnboardingBulletRow(
                                            emoji = "🔌",
                                            title = if (isArabic) "تعلم إضافة المصادر بسهولة" else "Learn Streaming Addons Easily",
                                            desc = if (isArabic) "نشرح لك خطوة بخطوة كيف تضيف إضافات Stremio / AIOStreams لتفتح الأفلام والمسلسلات." else "Step-by-step guide to adding Stremio / AIOStreams manifests for movies & series."
                                        )
                                        OnboardingBulletRow(
                                            emoji = "✨",
                                            title = if (isArabic) "تصميم هادئ وإضاءة فاخرة" else "Calm Monochrome + Subtle Glow",
                                            desc = if (isArabic) "خلفية سوداء وبيضاء نقية مع إضاءة قرمزية وصفراء ملكية لطيفة على الأيقونات فقط." else "Pure black & white canvas with gentle crimson and royal yellow glow strictly on emojis and icons."
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(6.dp))

                            CinarGradientButton(
                                text = if (isArabic) "ابدأ: أنشئ ملفك الشخصي الآن" else "Next: Create Your Profile",
                                icon = Icons.Rounded.PlayArrow,
                                onClick = { stage = 1 },
                                modifier = Modifier.fillMaxWidth().cinarShimmerSweep(alpha = 0.08f)
                            )
                        }
                    }

                    // STAGE 1: Build Your Own Profile (Name, Username, Real Photo, Genres, Goal)
                    1 -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Live Preview Banner
                            CinarLuxuryGlassCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    if (pickedPhotoUri != null) {
                                        AsyncImage(
                                            model = pickedPhotoUri,
                                            contentDescription = "Preview",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(CircleShape)
                                                .border(2.dp, CinarPureWhite, CircleShape)
                                        )
                                    } else {
                                        CinarProfileAvatar(
                                            avatarResName = selectedAvatarRes,
                                            avatarFilePath = null,
                                            avatarRemoteUrl = selectedRemoteUrl,
                                            contentDescription = displayName.ifBlank { "Profile" },
                                            sizeDp = 64.dp
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = displayName.ifBlank { if (isArabic) "ملفك الشخصي الجديد" else "Your New Profile" },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Text(
                                            text = if (username.isNotBlank()) "@${username.removePrefix("@")}" else if (isArabic) "اختر اسمك وصورتك الحقيقية" else "Set your name & real photo",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    CinarGlowEmoji(emoji = if (isKidsMode) "🧸" else "🎬", sizeSp = 22)
                                }
                            }

                            // Real Non-AI Avatar Picker (Actors / Anime / Games / Album / Offline Crests)
                            CinarLuxuryGlassCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CinarGlowEmoji(emoji = "📸", sizeSp = 18)
                                        Text(
                                            text = if (isArabic) "١. اختر صورتك (ممثلين، أنمي، ألعاب، أو ألبومك)" else "1. Pick Your Real Avatar (Actors, Anime, Games, Album)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onBackground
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
                                        }
                                    )
                                }
                            }

                            // Personal Details Form
                            CinarLuxuryGlassCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CinarGlowEmoji(emoji = "✍️", sizeSp = 18)
                                        Text(
                                            text = if (isArabic) "٢. بياناتك الشخصية" else "2. Your Profile Details",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    val fieldColors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CinarPureWhite,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.20f)
                                    )
                                    OutlinedTextField(
                                        value = displayName,
                                        onValueChange = { displayName = it.take(30); nameError = false },
                                        label = { Text(if (isArabic) "اسمك المعروض *" else "Display Name *") },
                                        placeholder = { Text(if (isArabic) "اكتب اسمك هنا..." else "Type your name...") },
                                        isError = nameError,
                                        singleLine = true,
                                        colors = fieldColors,
                                        modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input")
                                    )
                                    if (nameError) {
                                        Text(
                                            text = if (isArabic) "فضلاً اكتب اسمك لإنشاء ملفك الشخصي" else "Please enter your name to create your profile",
                                            color = CinarCrimsonGlow,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                    OutlinedTextField(
                                        value = username,
                                        onValueChange = { username = it.filter { c -> c.isLetterOrDigit() || c == '_' }.take(20) },
                                        label = { Text(if (isArabic) "اسم المستخدم (@ اختياري)" else "Username (@ optional)") },
                                        placeholder = { Text("cinema_lover") },
                                        singleLine = true,
                                        colors = fieldColors,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = bio,
                                        onValueChange = { bio = it.take(100) },
                                        label = { Text(if (isArabic) "نبذة عن ذوقك (اختياري)" else "Short Bio (optional)") },
                                        placeholder = { Text(if (isArabic) "أحب أفلام الغموض والأنمي" else "Mystery & anime fan") },
                                        maxLines = 2,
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
                                            Text(if (isArabic) "تفعيل وضع الأطفال" else "Kids Mode", fontWeight = FontWeight.Bold)
                                        }
                                        Switch(checked = isKidsMode, onCheckedChange = { isKidsMode = it })
                                    }
                                }
                            }

                            // Favorite Genres & Monthly Goal
                            CinarLuxuryGlassCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CinarGlowEmoji(emoji = "🎯", sizeSp = 18)
                                        Text(
                                            text = if (isArabic) "٣. التصنيفات المفضلة وهدفك الشهري" else "3. Favorite Genres & Monthly Goal",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold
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
                                                if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                                                tween(200),
                                                label = "onb_genre_bg_$key"
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = chipBg,
                                                border = BorderStroke(1.dp, if (selected) CinarPureWhite else Color.White.copy(alpha = 0.18f)),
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
                                                    val chipFg = if (selected) MaterialTheme.colorScheme.background else CinarPureWhite
                                                    CinarGlowEmoji(emoji = emoji, sizeSp = 14, glowSizeDp = 22.dp, tint = chipFg)
                                                    Text(
                                                        text = if (isArabic) labels.first else labels.second,
                                                        color = if (selected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground,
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
                                            fontWeight = FontWeight.Bold
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = { if (monthlyGoal > 1) monthlyGoal-- }, modifier = Modifier.testTag("onboarding_goal_minus")) {
                                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = MaterialTheme.colorScheme.onBackground)
                                            }
                                            Text("$monthlyGoal", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                                            IconButton(onClick = { if (monthlyGoal < 60) monthlyGoal++ }, modifier = Modifier.testTag("onboarding_goal_plus")) {
                                                Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = MaterialTheme.colorScheme.onBackground)
                                            }
                                        }
                                    }
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { stage = 0 },
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.height(50.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                                }
                                CinarGradientButton(
                                    text = if (isArabic) "التالي: افهم كل الميزات" else "Next: Full App Guide",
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

                    // STAGE 2: End-to-End Guide (Teach Everything From Start to Finish)
                    else -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CinarStaggeredReveal(index = 0) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                    CinarGlowEmoji(emoji = "🧭", sizeSp = 34, glowSizeDp = 58.dp)
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = if (isArabic) "كيف تستخدم سينار من البداية للنهاية؟" else "How CINAR Works Start to Finish",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Black,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = if (isArabic)
                                            "٤ خطوات سريعة تفهم بها تشغيل الأفلام والترجمة والذكاء الاصطناعي والتقييمات:"
                                        else
                                            "4 quick steps covering streams, subtitles, AI discovery, and ratings:",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            val lessons = remember(isArabic) {
                                if (isArabic) listOf(
                                    Triple("🔌", "١. إضافة مصادر المشاهدة (Stremio / AIOStreams)", "من الإعدادات ← مركز الإضافات أو دليل المصادر: الصق رابط manifest.json الخاص بإضافتك (مثل Torrentio أو AIOStreams أو MediaFusion). بدون إضافة مصدر سيخبرك التطبيق بوضوح أن العمل لا يملك مصدراً بعد."),
                                    Triple("🎞️", "٢. التشغيل المباشر والترجمة المزدوجة", "عند الضغط على تشغيل، روابط Direct / Debrid تعمل فوراً وبجودة 4K. داخل المشغل يمكنك تحميل ترجمة عربية + إنجليزية معاً ومزامنة التوقيت وحفظ مشاهدك المفضلة."),
                                    Triple("✨", "٣. البحث بالمشهد والذكاء الاصطناعي", "نسيت اسم فيلم؟ افتح البحث الذكي واكتب وصف المشهد ليقترح لك سينار العمل مع الصور والتصنيفات، أو استعمل صفحة «مزاجك» لاقتراحات فورية."),
                                    Triple("⭐", "٤. تقييمك الشخصي، القوائم، وغرف المشاهدة", "قيّم كل فيلم أو مسلسل من ١ إلى ١٠، رتّب قوائمك في المكتبة، وافتح غرفة مشاهدة جماعية مع أصدقائك أو بدّل بين الحسابات في أي وقت.")
                                ) else listOf(
                                    Triple("🔌", "1. Adding Stream Sources (Stremio / AIOStreams)", "Open Settings → Addon Hub or Source Guide and paste any manifest.json URL (e.g., Torrentio, AIOStreams). If no sources exist yet, CINAR honestly tells you and walks you through adding one."),
                                    Triple("🎞️", "2. Direct Playback & Dual Subtitles", "Tap Play on any movie or episode. Direct / Debrid links stream immediately, while P2P magnet links offer one-tap external app handoff. Inside the player, enable dual subtitles & timing sync."),
                                    Triple("✨", "3. Scene Finder & Smart AI", "Forgot a title? Open AI Studio or Search → Scene Finder and describe what happens in the scene, or explore Moods for tailored picks."),
                                    Triple("⭐", "4. Ratings, Custom Lists & Watch Rooms", "Rate any title 1–10, organize custom watchlists in your Library, host synchronized Watch Rooms, or switch local profiles anytime.")
                                )
                            }

                            lessons.forEachIndexed { idx, (emoji, title, body) ->
                                CinarStaggeredReveal(index = idx + 1) {
                                    CinarLuxuryGlassCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            CinarGlowEmoji(emoji = emoji, sizeSp = 24, glowSizeDp = 40.dp)
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                                                Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 19.sp)
                                            }
                                        }
                                    }
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { stage = 1 },
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.height(50.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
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
