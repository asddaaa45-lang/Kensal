package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.compose.animation.core.FastOutSlowInEasing
import com.example.core.AnimeFranchise
import com.example.core.CinarStrings
import com.example.core.LocalIsArabic
import com.example.core.RealAvatarCategory
import com.example.core.RealAvatarOption
import com.example.data.local.UserProfileEntity
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarCrestLogo
import com.example.ui.components.CinarGlowEmoji
import com.example.ui.components.CinarGlowIcon
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarProfileAvatar
import com.example.ui.components.CinarRealAvatarPicker
import com.example.ui.components.CinarStaggeredReveal
import androidx.compose.ui.graphics.luminance
import com.example.ui.components.CinarObsidianGlowText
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
import com.example.ui.theme.CinarOliveMuted
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary

private val profileGenreOptions = listOf(
    "دراما" to "Drama",
    "أكشن" to "Action",
    "خيال علمي" to "Sci-Fi",
    "غموض" to "Mystery",
    "إثارة" to "Thriller",
    "أنمي" to "Anime",
    "رعب" to "Horror",
    "كوميديا" to "Comedy",
    "وثائقي" to "Documentary",
    "فانتازيا" to "Fantasy"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CinarProfilesScreen(
    profiles: List<UserProfileEntity>,
    activeProfileId: String,
    realAvatars: List<RealAvatarOption>,
    realAvatarsLoading: Boolean,
    onLoadRealAvatars: (RealAvatarCategory, String) -> Unit,
    canDismiss: Boolean = true,
    onBack: () -> Unit,
    onSelectProfile: (UserProfileEntity) -> Unit,
    onSaveProfile: (
        existingId: String?,
        displayName: String,
        username: String,
        bio: String,
        avatarResName: String,
        pickedPhotoUri: Uri?,
        avatarRemoteUrl: String?,
        pinCode: String,
        isKidsMode: Boolean,
        genres: List<String>,
        monthlyGoal: Int
    ) -> Unit,
    onDeleteProfile: (String) -> Unit,
    franchiseAvatars: Map<String, List<RealAvatarOption>> = emptyMap(),
    loadingFranchiseId: String? = null,
    onLoadFranchise: (AnimeFranchise) -> Unit = {},
    onPreloadFranchises: () -> Unit = {}
) {
    val isArabic = LocalIsArabic.current
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val haptic = LocalHapticFeedback.current
    var manageMode by remember { mutableStateOf(false) }
    var editorTarget by remember { mutableStateOf<UserProfileEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var pinPromptProfile by remember { mutableStateOf<UserProfileEntity?>(null) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }
    var enteringProfile by remember { mutableStateOf<UserProfileEntity?>(null) }

    BackHandler(enabled = showEditor || pinPromptProfile != null || canDismiss) {
        when {
            showEditor -> showEditor = false
            pinPromptProfile != null -> pinPromptProfile = null
            canDismiss -> onBack()
        }
    }

    LaunchedEffect(enteringProfile) {
        val target = enteringProfile ?: return@LaunchedEffect
        delay(480L)
        onSelectProfile(target)
        enteringProfile = null
    }

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (canDismiss) {
                    GlassCircleIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = CinarStrings.t("رجوع", "Back"),
                        onClick = onBack,
                        tag = "profiles_back_btn"
                    )
                } else {
                    Spacer(Modifier.size(48.dp))
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CinarCrestLogo(sizeDp = 26.dp, showGlowRing = false)
                    Text(
                        text = CinarStrings.t("سينار", "CINAR"),
                        style = cinarRoyalGlowText(
                            MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.4.sp
                            ),
                            crimsonAlpha = 0.25f,
                            blurRadius = 10f
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                val manageInteraction = remember { MutableInteractionSource() }
                val manageBg by animateColorAsState(
                    if (manageMode) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                    tween(220),
                    label = "manage_bg"
                )
                val manageTextColor = if (manageMode) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground
                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        manageMode = !manageMode
                    },
                    interactionSource = manageInteraction,
                    shape = RoundedCornerShape(50),
                    color = manageBg,
                    border = BorderStroke(1.dp, if (manageMode) CinarPureWhite else Color.White.copy(alpha = 0.24f)),
                    modifier = Modifier
                        .height(48.dp)
                        .cinarPressScale(manageInteraction, 0.94f)
                        .testTag("profiles_manage_toggle")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            text = if (manageMode) CinarStrings.t("تم", "Done") else CinarStrings.t("إدارة", "Manage"),
                            color = manageTextColor,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            val isDarkBg = MaterialTheme.colorScheme.background.luminance() < 0.45f
            CinarObsidianGlowText(
                text = if (manageMode) {
                    CinarStrings.t("إدارة الحسابات والبروفايلات", "Manage Profiles")
                } else {
                    CinarStrings.t("من يشاهد الآن؟", "Who's Watching?")
                },
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                glowOlive = CinarOliveSoft,
                glowStone = CinarWarmStone,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = CinarStrings.t(
                    "صمّم ملفك بنفسك • اختر من شخصيات الأنمي أو نجوم الأفلام والمسلسلات أو ألبومك الخاص",
                    "Create your profile • Pick from dedicated anime collections, movie & TV stars, or your album"
                ),
                style = cinarOliveStoneGlowText(
                    MaterialTheme.typography.bodyMedium,
                    isDarkSurface = isDarkBg,
                    oliveAlpha = 0.42f
                ),
                color = CinarWarmStone,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF141813),
                    border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.52f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 15.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(CinarOliveSoft)
                        )
                        Text(
                            text = CinarStrings.t("${profiles.size} ملفات نشطة", "${profiles.size} Profiles"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = CinarPureWhite
                        )
                        Text("•", color = CinarOliveSoft)
                        Text(
                            text = if (manageMode) CinarStrings.t("وضع التعديل", "Editing") else CinarStrings.t("اختر للدخول", "Tap to Enter"),
                            style = MaterialTheme.typography.labelSmall,
                            color = CinarWarmStone
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(profiles, key = { _, p -> p.id }) { idx, profile ->
                    val isActive = profile.id == activeProfileId
                    CinarStaggeredReveal(index = idx) {
                        CinarLuxuryGlassCard(
                            onClick = {
                                if (manageMode) {
                                    editorTarget = profile
                                    showEditor = true
                                } else if (profile.pinCode.isNotBlank() && !isActive) {
                                    pinInput = ""
                                    pinError = false
                                    pinPromptProfile = profile
                                } else {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    enteringProfile = profile
                                }
                            },
                            shape = RoundedCornerShape(24.dp),
                            accentPrimary = if (isActive) Color(0xFF6E7866) else Color(0xFF2E312B),
                            accentSecondary = if (isActive) CinarWarmStone.copy(alpha = 0.55f) else Color(0xFF1F211D),
                            containerColor = if (isActive) {
                                Color(0xFF141714)
                            } else {
                                Color(0xFF0E100E)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isActive && !manageMode) {
                                        Modifier.cinarAnimatedLuxuryBorder(
                                            cornerRadius = 24.dp,
                                            borderWidth = 1.6.dp
                                        )
                                    } else Modifier
                                )
                                .testTag("profile_card_${profile.id}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 18.dp, horizontal = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    CinarProfileAvatar(
                                        avatarResName = profile.avatarResName,
                                        avatarFilePath = profile.avatarFilePath,
                                        avatarRemoteUrl = profile.avatarRemoteUrl,
                                        contentDescription = profile.displayName,
                                        sizeDp = 92.dp,
                                        borderWidth = if (isActive) 2.2.dp else 1.2.dp,
                                        glowRing = isActive || manageMode
                                    )
                                    if (manageMode) {
                                        Box(
                                            modifier = Modifier
                                                .size(92.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.62f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CinarGlowIcon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = CinarStrings.t("تعديل", "Edit"),
                                                tint = CinarPureWhite,
                                                iconSize = 26.dp
                                            )
                                        }
                                    } else if (profile.pinCode.isNotBlank()) {
                                        Surface(
                                            shape = CircleShape,
                                            color = CinarOliveMuted,
                                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.background),
                                            modifier = Modifier.align(Alignment.BottomEnd).size(26.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = CinarPureWhite, modifier = Modifier.size(13.dp))
                                            }
                                        }
                                    }
                                }

                                CinarObsidianGlowText(
                                    text = profile.displayName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CinarPureWhite,
                                    glowOlive = CinarOliveSoft,
                                    glowStone = CinarWarmStone,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (profile.username.isNotBlank()) {
                                        Text(
                                            text = "@${profile.username.removePrefix("@")}",
                                            style = cinarOliveStoneGlowText(MaterialTheme.typography.labelSmall, isDarkSurface = true, oliveAlpha = 0.45f),
                                            color = CinarWarmStone,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (profile.isKidsMode) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = CinarOliveMuted.copy(alpha = 0.38f),
                                            border = BorderStroke(0.75.dp, CinarWarmStone.copy(alpha = 0.48f))
                                        ) {
                                            Text(
                                                text = CinarStrings.t("أطفال", "KIDS"),
                                                color = CinarPureWhite,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                if (profile.bio.isNotBlank()) {
                                    Text(
                                        text = profile.bio,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CinarWarmStone.copy(alpha = 0.90f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                val previewGenres = profile.favoriteGenresCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.take(2)
                                if (previewGenres.isNotEmpty()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        previewGenres.forEach { g ->
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = Color(0xFF1A1E18),
                                                border = BorderStroke(0.65.dp, CinarOliveSoft.copy(alpha = 0.36f))
                                            ) {
                                                Text(
                                                    text = g,
                                                    fontSize = 9.5.sp,
                                                    color = CinarPureWhite.copy(alpha = 0.88f),
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                if (!isActive) {
                                    Text(
                                        text = CinarStrings.t(
                                            "هدف ${profile.monthlyGoal}/شهر" + if (profile.pinCode.isNotBlank()) " • محمي" else "",
                                            "Goal ${profile.monthlyGoal}/mo" + if (profile.pinCode.isNotBlank()) " • PIN" else ""
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CinarWarmStone,
                                        fontSize = 10.sp
                                    )
                                }

                                if (isActive && !manageMode) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFF283124),
                                        border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.65f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 3.5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(CinarPureWhite)
                                            )
                                            Text(
                                                text = CinarStrings.t("نشط الآن • هدف ${profile.monthlyGoal}", "Active • ${profile.monthlyGoal}/mo"),
                                                color = CinarPureWhite,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                } else {
                                    Text(
                                        text = CinarStrings.t("هدف ${profile.monthlyGoal} عمل/شهر", "${profile.monthlyGoal} titles/mo"),
                                        style = cinarOliveStoneGlowText(MaterialTheme.typography.labelSmall, isDarkSurface = true, oliveAlpha = 0.35f),
                                        color = CinarWarmStone
                                    )
                                }
                            }
                        }
                    }
                }

                // Create New Profile Card
                item(key = "add_profile") {
                    CinarStaggeredReveal(index = profiles.size) {
                        CinarLuxuryGlassCard(
                            onClick = {
                                editorTarget = null
                                showEditor = true
                            },
                            shape = RoundedCornerShape(24.dp),
                            accentPrimary = CinarOliveSoft,
                            accentSecondary = CinarWarmStone,
                            containerColor = Color(0xFF0E110D),
                            modifier = Modifier
                                .fillMaxWidth()
                                .cinarShimmerSweep(alpha = 0.04f, durationMillis = 4800)
                                .testTag("create_profile_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp, horizontal = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF171C15))
                                        .border(1.3.dp, Brush.sweepGradient(listOf(CinarPureWhite.copy(alpha = 0.55f), CinarOliveSoft, CinarWarmStone.copy(alpha = 0.60f), CinarPureWhite.copy(alpha = 0.55f))), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CinarGlowIcon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = CinarStrings.t("إضافة بروفايل", "Add Profile"),
                                        tint = CinarPureWhite,
                                        iconSize = 34.dp
                                    )
                                }
                                CinarObsidianGlowText(
                                    text = CinarStrings.t("أنشئ ملفك بنفسك", "New Profile"),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CinarPureWhite,
                                    glowOlive = CinarOliveSoft,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = CinarStrings.t("أنمي • أفلام ومسلسلات", "Anime • Movies & TV"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CinarWarmStone
                                )
                            }
                        }
                    }
                }
            }
            Text(
                text = "© CINAR — جميع الحقوق محفوظة لـ سينار",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 12.dp)
            )
        }

        // Cinematic Profile Entry Overlay
        AnimatedVisibility(
            visible = enteringProfile != null,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.92f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
            exit = fadeOut(tween(180)) + scaleOut(targetScale = 1.06f)
        ) {
            val target = enteringProfile
            if (target != null) {
                val ringScale by animateFloatAsState(
                    targetValue = 1.18f,
                    animationSpec = tween(460),
                    label = "profile_entry_ring"
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    Color(0xF51A2018),
                                    Color(0xFC080A08),
                                    Color(0xFF040504)
                                )
                            )
                        )
                        .clickable(enabled = true) {}
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(136.dp)
                                    .graphicsLayer {
                                        scaleX = ringScale
                                        scaleY = ringScale
                                    }
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(
                                                Color(0xFF7B8772).copy(alpha = 0.36f),
                                                Color(0xFF9E9A8F).copy(alpha = 0.14f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                            CinarProfileAvatar(
                                avatarResName = target.avatarResName,
                                avatarFilePath = target.avatarFilePath,
                                avatarRemoteUrl = target.avatarRemoteUrl,
                                contentDescription = target.displayName,
                                sizeDp = 112.dp,
                                borderWidth = 2.4.dp,
                                glowRing = true
                            )
                        }
                        Text(
                            text = CinarStrings.t("أهلاً بعودتك، ${target.displayName}", "Welcome back, ${target.displayName}"),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = CinarPureWhite,
                            textAlign = TextAlign.Center
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF20261D),
                            border = BorderStroke(0.9.dp, Color(0xFF7B8772).copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = CinarStrings.t("جاري تجهيز تجربتك السينمائية...", "Preparing your cinema..."),
                                style = MaterialTheme.typography.labelMedium,
                                color = CinarChampagneGold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
        }
    }

    // PIN Unlock Dialog
    pinPromptProfile?.let { target ->
        AlertDialog(
            onDismissRequest = { pinPromptProfile = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(CinarStrings.t("أدخل رمز البروفايل", "Enter Profile PIN"), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = CinarStrings.t("البروفايل «${target.displayName}» محمي برمز سري", "Profile \"${target.displayName}\" is PIN protected"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) { pinInput = it; pinError = false } },
                        label = { Text(CinarStrings.t("رمز PIN (4 أرقام)", "4-digit PIN")) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = pinError,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_pin_input")
                    )
                    if (pinError) {
                        Text(
                            text = CinarStrings.t("الرمز غير صحيح", "Incorrect PIN"),
                            color = CinarDanger,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (verifyProfilePin(target.pinCode, pinInput)) {
                            pinPromptProfile = null
                            onSelectProfile(target)
                        } else {
                            pinError = true
                        }
                    }
                ) {
                    Text(CinarStrings.t("دخول", "Unlock"), color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pinPromptProfile = null }) {
                    Text(CinarStrings.t("إلغاء", "Cancel"))
                }
            }
        )
    }

    // Create / Edit Profile Studio Modal Sheet
    if (showEditor) {
        val editing = editorTarget
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var displayName by remember(editing?.id) { mutableStateOf(editing?.displayName ?: "") }
        var username by remember(editing?.id) { mutableStateOf(editing?.username ?: "") }
        var bio by remember(editing?.id) { mutableStateOf(editing?.bio ?: "") }
        var selectedAvatar by remember(editing?.id) { mutableStateOf(editing?.avatarResName ?: "avatar_nuvio_royal") }
        var pickedPhotoUri by remember(editing?.id) { mutableStateOf<Uri?>(null) }
        var selectedRemoteUrl by remember(editing?.id) { mutableStateOf(editing?.avatarRemoteUrl) }
        var pinCode by remember(editing?.id) { mutableStateOf(editing?.pinCode ?: "") }
        var isKidsMode by remember(editing?.id) { mutableStateOf(editing?.isKidsMode ?: false) }
        var monthlyGoal by remember(editing?.id) { mutableIntStateOf(editing?.monthlyGoal ?: 12) }
        var nameError by remember(editing?.id) { mutableStateOf(false) }
        val selectedGenres = remember(editing?.id, isArabic) {
            mutableStateListOf<String>().apply {
                val existingGenres = editing?.favoriteGenresCsv?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() }
                if (!existingGenres.isNullOrEmpty()) {
                    addAll(existingGenres)
                } else {
                    addAll(if (isArabic) listOf("دراما", "خيال علمي") else listOf("Drama", "Sci-Fi"))
                }
            }
        }

        val sheetIsDark = MaterialTheme.colorScheme.background.luminance() < 0.45f
        ModalBottomSheet(
            onDismissRequest = { showEditor = false },
            sheetState = sheetState,
            containerColor = if (sheetIsDark) Color(0xFF0C0E0C) else MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .cinarQuietTexture(alpha = if (sheetIsDark) 0.045f else 0.03f, isDark = sheetIsDark)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CinarObsidianGlowText(
                        text = if (editing == null) {
                            CinarStrings.t("استوديو إنشاء البروفايل", "Profile Creation Studio")
                        } else {
                            CinarStrings.t("تعديل البروفايل", "Edit Profile Studio")
                        },
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                        glowOlive = CinarOliveSoft,
                        glowStone = CinarWarmStone
                    )
                    CinarMetaPill(
                        text = if (editing == null) CinarStrings.t("جديد", "NEW") else CinarStrings.t("تعديل", "EDIT"),
                        accent = CinarOliveSoft
                    )
                }

                // Live Gallery Pass Card reacting instantly to user edits
                val readinessScore = (
                    (if (displayName.isNotBlank()) 35 else 0) +
                        (if (pickedPhotoUri != null || selectedRemoteUrl != null || selectedAvatar != "avatar_nuvio_royal") 25 else 10) +
                        (if (selectedGenres.isNotEmpty()) 25 else 0) +
                        (if (username.isNotBlank() || bio.isNotBlank() || pinCode.length == 4) 15 else 0)
                    ).coerceIn(10, 100)
                val animatedReadiness by animateFloatAsState(
                    targetValue = readinessScore / 100f,
                    animationSpec = tween(400, easing = FastOutSlowInEasing),
                    label = "profile_sheet_readiness"
                )
                CinarLuxuryGlassCard(
                    shape = RoundedCornerShape(24.dp),
                    accentPrimary = CinarOliveSoft,
                    accentSecondary = CinarWarmStone,
                    containerColor = Color(0xFF0A0D0A),
                    modifier = Modifier
                        .fillMaxWidth()
                        .cinarAnimatedLuxuryBorder(cornerRadius = 24.dp, borderWidth = 1.4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(CinarOliveMuted.copy(alpha = 0.24f), Color.Transparent)
                                )
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = CinarStrings.t("بطاقة عضو سينار • CINAR PASS", "CINAR MEMBER PASS"),
                                style = MaterialTheme.typography.labelSmall,
                                color = CinarChampagneGold,
                                fontWeight = FontWeight.Bold
                            )
                            CinarMetaPill(
                                text = CinarStrings.t("جاهزية $readinessScore%", "$readinessScore% Ready"),
                                accent = if (readinessScore >= 85) CinarOliveSoft else CinarWarmStone,
                                onArtwork = true
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CinarProfileAvatar(
                                avatarResName = selectedAvatar,
                                avatarFilePath = if (pickedPhotoUri != null || selectedRemoteUrl != null) null else editing?.avatarFilePath,
                                avatarRemoteUrl = selectedRemoteUrl ?: pickedPhotoUri?.toString(),
                                contentDescription = displayName.ifBlank { "Preview" },
                                sizeDp = 68.dp,
                                borderWidth = 2.dp,
                                glowRing = true
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                CinarObsidianGlowText(
                                    text = displayName.ifBlank { CinarStrings.t("اسمك يظهر هنا", "Your name here") },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CinarPureWhite,
                                    glowOlive = CinarOliveSoft,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = buildString {
                                        if (username.isNotBlank()) append("@${username.removePrefix("@")} • ")
                                        append(CinarStrings.t("هدف $monthlyGoal/شهر", "$monthlyGoal/mo goal"))
                                        if (isKidsMode) append(CinarStrings.t(" • أطفال", " • KIDS"))
                                        if (pinCode.length == 4) append(CinarStrings.t(" • محمي بـ PIN", " • PIN"))
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CinarWarmStone,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (bio.isNotBlank()) {
                                    Text(
                                        text = bio,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CinarWarmStone.copy(alpha = 0.88f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            CinarGlowEmoji(emoji = if (isKidsMode) "🧸" else "🎬", sizeSp = 20)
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
                                    .background(Brush.horizontalGradient(listOf(CinarOliveMuted, CinarOliveSoft, CinarPureWhite)))
                            )
                        }
                        if (selectedGenres.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                selectedGenres.take(4).forEach { g ->
                                    CinarMetaPill(g, accent = CinarOliveSoft, onArtwork = true)
                                }
                            }
                        }
                    }
                }

                CinarRealAvatarPicker(
                    selectedAvatarResName = selectedAvatar,
                    existingFilePath = editing?.avatarFilePath,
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
                        selectedAvatar = resKey
                        selectedRemoteUrl = null
                        pickedPhotoUri = null
                    },
                    franchiseAvatars = franchiseAvatars,
                    loadingFranchiseId = loadingFranchiseId,
                    onLoadFranchise = onLoadFranchise,
                    onPreloadFranchises = onPreloadFranchises
                )

                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CinarOliveSoft,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedLabelColor = CinarOliveSoft,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    cursorColor = CinarOliveSoft,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.56f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.34f)
                )
                val fieldShape = RoundedCornerShape(16.dp)

                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it.take(30); nameError = false },
                    label = { Text(CinarStrings.t("الاسم *", "Display Name *")) },
                    placeholder = { Text(CinarStrings.t("اكتب اسمك هنا", "Type your name")) },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    isError = nameError,
                    singleLine = true,
                    shape = fieldShape,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_field")
                )
                if (nameError) {
                    Text(
                        text = CinarStrings.t("فضلاً اكتب اسماً للبروفايل", "Please enter a profile name"),
                        color = CinarDanger,
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it.filter { c -> c.isLetterOrDigit() || c == '_' }.take(20) },
                    label = { Text(CinarStrings.t("اسم المستخدم (@)", "Username (@)")) },
                    placeholder = { Text("cinar_fan") },
                    singleLine = true,
                    shape = fieldShape,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it.take(100) },
                    label = { Text(CinarStrings.t("نبذة قصيرة (اختياري)", "Short Bio (optional)")) },
                    placeholder = { Text(CinarStrings.t("عاشق الخيال العلمي والغموض", "Sci-fi & mystery lover")) },
                    maxLines = 2,
                    shape = fieldShape,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                val bioSuggestions = remember(isArabic) {
                    if (isArabic) listOf(
                        "سهرة هادئة مع روائع السينما" to "quiet_cinema",
                        "عاشق الغموض والنهايات الصادمة" to "noir_sleuth",
                        "عالم الأنمي وجودة المشاهدة" to "anime_studio"
                    ) else listOf(
                        "Quiet nights & curated films" to "quiet_cinema",
                        "Mind-bending noir & twists" to "noir_sleuth",
                        "Anime crafts & clean streams" to "anime_studio"
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val pick = bioSuggestions.random()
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
                            Icon(Icons.Rounded.Casino, contentDescription = null, tint = CinarOliveSoft, modifier = Modifier.size(16.dp))
                            Text(
                                text = CinarStrings.t("اقترح لي معرّف ونبذة", "Suggest handle & bio"),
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
                    label = { Text(CinarStrings.t("رمز قفل البروفايل (اختياري - 4 أرقام)", "Optional 4-digit PIN")) },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    shape = fieldShape,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                CinarLuxuryGlassCard(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                CinarGlowIcon(Icons.Rounded.ChildCare, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, iconSize = 20.dp)
                                Column {
                                    Text(CinarStrings.t("وضع الأطفال", "Kids Mode"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        CinarStrings.t("تخصيص التجربة للعائلة", "Family-friendly experience"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(checked = isKidsMode, onCheckedChange = { isKidsMode = it })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(CinarStrings.t("هدف المشاهدة الشهري", "Monthly Watch Goal"), fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    CinarStrings.t("عدد الأعمال التي تطمح لمشاهدتها", "Titles you aim to watch"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Surface(
                                    onClick = { if (monthlyGoal > 1) monthlyGoal-- },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.36f)),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("-", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                                Text(
                                    text = "$monthlyGoal",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                                Surface(
                                    onClick = { if (monthlyGoal < 100) monthlyGoal++ },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.36f)),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("+", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }
                    }
                }

                Text(
                    text = CinarStrings.t("قوالب ذوق جاهزة", "Quick Taste Presets"),
                    style = cinarOliveStoneGlowText(MaterialTheme.typography.labelMedium, isDarkSurface = sheetIsDark),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val profilePresets = remember(isArabic) {
                    if (isArabic) listOf(
                        Triple("⚡" to "أنمي", listOf("أنمي", "أكشن", "فانتازيا"), 18),
                        Triple("🕵️" to "غموض", listOf("غموض", "إثارة", "دراما"), 14),
                        Triple("🚀" to "خيال علمي", listOf("خيال علمي", "فانتازيا", "إثارة"), 12),
                        Triple("🌙" to "كلاسيكي هادئ", listOf("دراما", "كوميديا", "وثائقي"), 8)
                    ) else listOf(
                        Triple("⚡" to "Anime", listOf("Anime", "Action", "Fantasy"), 18),
                        Triple("🕵️" to "Mystery", listOf("Mystery", "Thriller", "Drama"), 14),
                        Triple("🚀" to "Sci-Fi", listOf("Sci-Fi", "Fantasy", "Thriller"), 12),
                        Triple("🌙" to "Quiet", listOf("Drama", "Comedy", "Documentary"), 8)
                    )
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.cinarIsolateHorizontalScroll()
                ) {
                    items(profilePresets, key = { it.first.second }) { (emojiAndTitle, listGenres, goal) ->
                        val (presetEmoji, title) = emojiAndTitle
                        val active = selectedGenres.toSet() == listGenres.toSet()
                        val chipFg = if (active) CinarPureWhite else MaterialTheme.colorScheme.onSurface
                        Surface(
                            onClick = {
                                selectedGenres.clear()
                                selectedGenres.addAll(listGenres)
                                monthlyGoal = goal
                            },
                            shape = RoundedCornerShape(50),
                            color = if (active) Color(0xFF232B20) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, if (active) CinarOliveSoft else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                CinarGlowEmoji(
                                    emoji = presetEmoji,
                                    sizeSp = 14,
                                    glowSizeDp = 22.dp,
                                    tint = chipFg
                                )
                                Text(
                                    title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = chipFg
                                )
                            }
                        }
                    }
                }

                Text(
                    text = CinarStrings.t("التصنيفات المفضلة", "Favorite Genres"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    profileGenreOptions.forEach { (arGenre, enGenre) ->
                        val label = if (isArabic) arGenre else enGenre
                        val chosen = selectedGenres.contains(label) || selectedGenres.contains(arGenre) || selectedGenres.contains(enGenre)
                        FilterChip(
                            selected = chosen,
                            onClick = {
                                if (chosen) {
                                    selectedGenres.remove(arGenre)
                                    selectedGenres.remove(enGenre)
                                } else {
                                    selectedGenres.add(label)
                                }
                            },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                                selectedLabelColor = MaterialTheme.colorScheme.background
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (editing != null && profiles.size > 1) {
                        val delInteraction = remember { MutableInteractionSource() }
                        OutlinedButton(
                            onClick = {
                                onDeleteProfile(editing.id)
                                showEditor = false
                            },
                            interactionSource = delInteraction,
                            border = BorderStroke(1.dp, CinarDanger),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .height(50.dp)
                                .cinarPressScale(delInteraction, 0.94f)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = CinarStrings.t("حذف", "Delete"), tint = CinarDanger)
                        }
                    }

                    CinarGradientButton(
                        text = if (editing == null) CinarStrings.t("حفظ وبدء المشاهدة", "Create & Enter") else CinarStrings.t("حفظ التعديلات", "Save Changes"),
                        icon = Icons.Rounded.Check,
                        enabled = true,
                        onClick = {
                            if (displayName.isBlank()) {
                                nameError = true
                                return@CinarGradientButton
                            }
                            onSaveProfile(
                                editing?.id,
                                displayName.trim(),
                                username.trim(),
                                bio.trim(),
                                selectedAvatar,
                                pickedPhotoUri,
                                selectedRemoteUrl,
                                pinCode,
                                isKidsMode,
                                selectedGenres.toList(),
                                monthlyGoal
                            )
                            showEditor = false
                        },
                        modifier = Modifier.weight(1f),
                        tag = "save_profile_btn"
                    )
                }

                Spacer(Modifier.height(22.dp))
            }
        }
    }
}
