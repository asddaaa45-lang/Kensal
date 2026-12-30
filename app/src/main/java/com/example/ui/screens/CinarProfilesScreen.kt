package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CinarStrings
import com.example.core.RealAvatarCategory
import com.example.core.RealAvatarOption
import com.example.data.local.UserProfileEntity
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarGlowEmoji
import com.example.ui.components.CinarGlowIcon
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarProfileAvatar
import com.example.ui.components.CinarRealAvatarPicker
import com.example.ui.components.CinarStaggeredReveal
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.theme.CinarCrimson
import com.example.ui.theme.CinarCrimsonGlow
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarRoyalYellow
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary

private val profileGenreChoices = listOf(
    "دراما", "أكشن", "خيال علمي", "غموض", "إثارة", "أنمي", "رعب", "كوميديا", "وثائقي", "فانتازيا"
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
    onDeleteProfile: (String) -> Unit
) {
    if (canDismiss) BackHandler { onBack() }

    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    var manageMode by remember { mutableStateOf(false) }
    var editorTarget by remember { mutableStateOf<UserProfileEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var pinPromptProfile by remember { mutableStateOf<UserProfileEntity?>(null) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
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
                    CinarGlowEmoji(emoji = "👤", sizeSp = 20, glowSizeDp = 30.dp)
                    Text(
                        text = CinarStrings.t("سينار", "CINAR"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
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
                    onClick = { manageMode = !manageMode },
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

            Text(
                text = if (manageMode) {
                    CinarStrings.t("إدارة الحسابات والبروفايلات", "Manage Profiles")
                } else {
                    CinarStrings.t("من يشاهد الآن؟", "Who's Watching?")
                },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = CinarStrings.t(
                    "صمّم ملفك بنفسك • اختر من صور الممثلين وشخصيات الأنمي والألعاب أو ألبومك الخاص",
                    "Create your own profile • Pick real actor, anime, game photos or your own album"
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(22.dp))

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
                                    onSelectProfile(profile)
                                }
                            },
                            shape = RoundedCornerShape(26.dp),
                            accentPrimary = if (isActive) CinarPureWhite else Color.White.copy(alpha = 0.25f),
                            accentSecondary = if (isActive) CinarRoyalYellow else Color.White.copy(alpha = 0.14f),
                            containerColor = if (isActive) {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.96f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.70f)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_card_${profile.id}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp, horizontal = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    CinarProfileAvatar(
                                        avatarResName = profile.avatarResName,
                                        avatarFilePath = profile.avatarFilePath,
                                        avatarRemoteUrl = profile.avatarRemoteUrl,
                                        contentDescription = profile.displayName,
                                        sizeDp = 96.dp,
                                        borderWidth = if (isActive) 3.dp else 2.dp,
                                        glowRing = isActive || manageMode
                                    )
                                    if (manageMode) {
                                        Box(
                                            modifier = Modifier
                                                .size(96.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.62f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CinarGlowIcon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = CinarStrings.t("تعديل", "Edit"),
                                                tint = CinarPureWhite,
                                                iconSize = 28.dp
                                            )
                                        }
                                    } else if (profile.pinCode.isNotBlank()) {
                                        Surface(
                                            shape = CircleShape,
                                            color = CinarCrimson,
                                            border = BorderStroke(1.5.dp, Color.Black),
                                            modifier = Modifier.align(Alignment.BottomEnd).size(26.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = profile.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onBackground,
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
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (profile.isKidsMode) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color.White.copy(alpha = 0.14f),
                                            border = BorderStroke(0.8.dp, CinarRoyalYellow.copy(alpha = 0.55f))
                                        ) {
                                            Text(
                                                text = CinarStrings.t("أطفال", "KIDS"),
                                                color = CinarPureWhite,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                if (isActive && !manageMode) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.onBackground,
                                        border = BorderStroke(0.8.dp, CinarPureWhite)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = CinarCrimson, modifier = Modifier.size(12.dp))
                                            Text(
                                                text = CinarStrings.t("نشط الآن", "Active"),
                                                color = MaterialTheme.colorScheme.background,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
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
                            shape = RoundedCornerShape(26.dp),
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .cinarShimmerSweep(alpha = 0.06f, durationMillis = 4200)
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
                                        .background(Color.White.copy(alpha = 0.07f))
                                        .border(1.5.dp, Brush.sweepGradient(listOf(CinarPureWhite, CinarRoyalYellow, CinarCrimson, CinarPureWhite)), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CinarGlowIcon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = CinarStrings.t("إضافة بروفايل", "Add Profile"),
                                        tint = CinarPureWhite,
                                        iconSize = 36.dp
                                    )
                                }
                                Text(
                                    text = CinarStrings.t("أنشئ ملفك بنفسك", "New Profile"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = CinarStrings.t("ممثلين • أنمي • ألعاب", "Actors • Anime • Games"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                            color = CinarCrimsonGlow,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (pinInput == target.pinCode) {
                            pinPromptProfile = null
                            onSelectProfile(target)
                        } else {
                            pinError = true
                        }
                    }
                ) {
                    Text(CinarStrings.t("دخول", "Unlock"), color = CinarPureWhite, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pinPromptProfile = null }) {
                    Text(CinarStrings.t("إلغاء", "Cancel"))
                }
            }
        )
    }

    // Create / Edit Profile Modal Sheet
    if (showEditor) {
        val editing = editorTarget
        var displayName by remember(editing?.id) { mutableStateOf(editing?.displayName ?: "") }
        var username by remember(editing?.id) { mutableStateOf(editing?.username ?: "") }
        var bio by remember(editing?.id) { mutableStateOf(editing?.bio ?: "") }
        var selectedAvatar by remember(editing?.id) { mutableStateOf(editing?.avatarResName ?: "avatar_nuvio_royal") }
        var pickedPhotoUri by remember(editing?.id) { mutableStateOf<Uri?>(null) }
        var selectedRemoteUrl by remember(editing?.id) { mutableStateOf(editing?.avatarRemoteUrl) }
        var pinCode by remember(editing?.id) { mutableStateOf(editing?.pinCode ?: "") }
        var isKidsMode by remember(editing?.id) { mutableStateOf(editing?.isKidsMode ?: false) }
        var monthlyGoal by remember(editing?.id) { mutableIntStateOf(editing?.monthlyGoal ?: 12) }
        val selectedGenres = remember(editing?.id) {
            mutableStateListOf<String>().apply {
                addAll(editing?.favoriteGenresCsv?.split(",")?.filter { it.isNotBlank() } ?: listOf("دراما", "خيال علمي"))
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showEditor = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CinarGlowEmoji(emoji = "✨", sizeSp = 20)
                    Text(
                        text = if (editing == null) {
                            CinarStrings.t("أنشئ بروفايلك الخاص", "Create Your Profile")
                        } else {
                            CinarStrings.t("تعديل البروفايل", "Edit Profile")
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground
                    )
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
                    }
                )

                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CinarPureWhite,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.20f)
                )

                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it.take(30) },
                    label = { Text(CinarStrings.t("الاسم", "Display Name")) },
                    placeholder = { Text(CinarStrings.t("اكتب اسمك هنا", "Type your name")) },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_field")
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it.filter { c -> c.isLetterOrDigit() || c == '_' }.take(20) },
                    label = { Text(CinarStrings.t("اسم المستخدم (@)", "Username (@)")) },
                    placeholder = { Text("cinar_fan") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it.take(100) },
                    label = { Text(CinarStrings.t("نبذة قصيرة (اختياري)", "Short Bio (optional)")) },
                    placeholder = { Text(CinarStrings.t("عاشق الخيال العلمي والغموض", "Sci-fi & mystery lover")) },
                    maxLines = 2,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = pinCode,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinCode = it },
                    label = { Text(CinarStrings.t("رمز قفل البروفايل (اختياري - 4 أرقام)", "Optional 4-digit PIN")) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                CinarLuxuryGlassCard(shape = RoundedCornerShape(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CinarGlowIcon(Icons.Rounded.ChildCare, contentDescription = null, tint = CinarPureWhite, iconSize = 20.dp)
                            Column {
                                Text(CinarStrings.t("وضع الأطفال", "Kids Mode"), fontWeight = FontWeight.Bold)
                                Text(
                                    CinarStrings.t("تخصيص التجربة للعائلة", "Family-friendly experience"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(checked = isKidsMode, onCheckedChange = { isKidsMode = it })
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
                    profileGenreChoices.forEach { genre ->
                        val chosen = selectedGenres.contains(genre)
                        FilterChip(
                            selected = chosen,
                            onClick = {
                                if (chosen) selectedGenres.remove(genre) else selectedGenres.add(genre)
                            },
                            label = { Text(genre) },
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
                            border = BorderStroke(1.dp, CinarCrimsonGlow),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .height(50.dp)
                                .cinarPressScale(delInteraction, 0.94f)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = CinarStrings.t("حذف", "Delete"), tint = CinarCrimsonGlow)
                        }
                    }

                    CinarGradientButton(
                        text = if (editing == null) CinarStrings.t("حفظ وإنشاء", "Create Profile") else CinarStrings.t("حفظ التعديلات", "Save Changes"),
                        icon = Icons.Rounded.Check,
                        enabled = displayName.isNotBlank(),
                        onClick = {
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
