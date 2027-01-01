package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.core.AnimeFranchise
import com.example.core.CinarStrings
import com.example.core.RealAvatarCategory
import com.example.core.RealAvatarOption
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveMuted
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone
import com.example.ui.theme.LocalCinarIconGlowCrimson
import com.example.ui.theme.LocalCinarIconGlowYellow
import kotlinx.coroutines.delay

private val builtInMonochromeEmblems = listOf(
    "avatar_nuvio_royal" to ("شعار أوبسيديان" to "Obsidian Crest"),
    "avatar_nuvio_crimson" to ("شعار زيتي" to "Olive Crest"),
    "avatar_nuvio_gold" to ("شعار حجر دافئ" to "Warm Stone Crest")
)

/**
 * Interactive real-photo avatar picker organized independently per Anime franchise
 * plus Movies & TV stars, zero-permission Photo Picker, and offline CINAR crests.
 */
@Composable
fun CinarRealAvatarPicker(
    selectedAvatarResName: String,
    existingFilePath: String?,
    pickedPhotoUri: Uri?,
    selectedRemoteUrl: String?,
    realAvatars: List<RealAvatarOption>,
    isLoading: Boolean,
    displayNamePreview: String,
    onLoadAvatars: (RealAvatarCategory, String) -> Unit,
    onPickPhotoUri: (Uri?) -> Unit,
    onSelectRemoteAvatar: (RealAvatarOption) -> Unit,
    onSelectBuiltInEmblem: (String) -> Unit,
    modifier: Modifier = Modifier,
    franchiseAvatars: Map<String, List<RealAvatarOption>> = emptyMap(),
    loadingFranchiseId: String? = null,
    onLoadFranchise: (AnimeFranchise) -> Unit = {},
    onPreloadFranchises: () -> Unit = {}
) {
    var selectedCategory by remember { mutableStateOf(RealAvatarCategory.ALL) }
    var selectedFranchise by remember { mutableStateOf<AnimeFranchise?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showAllItems by remember { mutableStateOf(false) }

    val yellowGlow = LocalCinarIconGlowYellow.current
    val crimsonGlow = LocalCinarIconGlowCrimson.current

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickPhotoUri(uri)
        }
    }

    LaunchedEffect(Unit) {
        onPreloadFranchises()
    }

    LaunchedEffect(selectedCategory, selectedFranchise, searchQuery) {
        if (searchQuery.isNotBlank()) {
            delay(350)
            val searchCat = if (selectedFranchise != null) RealAvatarCategory.ANIME else selectedCategory
            onLoadAvatars(searchCat, searchQuery)
        } else if (selectedFranchise != null) {
            onLoadFranchise(selectedFranchise!!)
        } else {
            onLoadAvatars(selectedCategory, "")
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Preview Header + Album Upload
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val ringBrush = Brush.sweepGradient(listOf(CinarPureWhite, yellowGlow, crimsonGlow, CinarPureWhite))
            Box(
                modifier = Modifier
                    .size(82.dp)
                    .clip(CircleShape)
                    .border(2.5.dp, ringBrush, CircleShape)
                    .padding(3.dp)
            ) {
                if (pickedPhotoUri != null) {
                    AsyncImage(
                        model = pickedPhotoUri,
                        contentDescription = CinarStrings.t("صورة الألبوم", "Album photo"),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                } else {
                    CinarProfileAvatar(
                        avatarResName = selectedAvatarResName,
                        avatarFilePath = if (selectedRemoteUrl != null) null else existingFilePath,
                        avatarRemoteUrl = selectedRemoteUrl,
                        contentDescription = displayNamePreview.ifBlank { "Avatar" },
                        sizeDp = 76.dp,
                        borderWidth = 0.dp,
                        glowRing = false
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val albumInteraction = remember { MutableInteractionSource() }
                OutlinedButton(
                    onClick = {
                        runCatching {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    },
                    interactionSource = albumInteraction,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .cinarPressScale(albumInteraction, 0.96f)
                        .testTag("pick_avatar_album_btn")
                ) {
                    CinarGlowIcon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onBackground,
                        iconSize = 18.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = CinarStrings.t("اختيار من ألبوم الجهاز", "Choose from Album"),
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = CinarStrings.t(
                        "شخصيات كل أنمي مستقلة + نجوم الأفلام والمسلسلات (بدون ذكاء اصطناعي)",
                        "Dedicated anime collections + Movies & TV stars — zero AI faces"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Independent Tab Strip: All, Movies & TV, then each Anime Franchise separately
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AvatarFilterTabPill(
                emoji = "✨",
                label = CinarStrings.t("الكل", "All"),
                isSelected = selectedFranchise == null && selectedCategory == RealAvatarCategory.ALL,
                tag = "avatar_category_all",
                onClick = {
                    selectedFranchise = null
                    selectedCategory = RealAvatarCategory.ALL
                    searchQuery = ""
                    showAllItems = false
                }
            )
            AvatarFilterTabPill(
                emoji = "🎬",
                label = CinarStrings.t("الأفلام والمسلسلات", "Movies & TV"),
                isSelected = selectedFranchise == null && selectedCategory == RealAvatarCategory.ACTOR,
                tag = "avatar_category_actor",
                onClick = {
                    selectedFranchise = null
                    selectedCategory = RealAvatarCategory.ACTOR
                    searchQuery = ""
                    showAllItems = false
                }
            )
            AnimeFranchise.entries.forEach { franchise ->
                AvatarFilterTabPill(
                    emoji = "⚡",
                    label = CinarStrings.t(franchise.labelAr, franchise.labelEn),
                    isSelected = selectedFranchise == franchise,
                    tag = "avatar_franchise_${franchise.id}",
                    onClick = {
                        selectedFranchise = franchise
                        selectedCategory = RealAvatarCategory.ANIME
                        searchQuery = ""
                        showAllItems = false
                    }
                )
            }
        }

        // Instant Search Field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it.take(40) },
            placeholder = {
                Text(
                    CinarStrings.t(
                        "ابحث عن شخصية أنمي أو نجم فيلم أو مسلسل...",
                        "Search anime character or movie/TV star..."
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                CinarGlowIcon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onBackground,
                    iconSize = 19.dp
                )
            },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = CinarStrings.t("مسح", "Clear"))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CinarOliveSoft,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                cursorColor = CinarOliveSoft,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("avatar_search_input")
        )

        // Quick Popular Search Chips (Anime + Movies & TV only)
        val quickPicks = remember(selectedCategory, selectedFranchise) {
            when {
                selectedFranchise != null -> listOf("Gojo", "Tanjiro", "Levi", "Luffy", "Naruto", "Killua", "Light")
                selectedCategory == RealAvatarCategory.ACTOR -> listOf("Keanu", "Cillian", "Ana de Armas", "Zendaya", "Tom Hardy", "Bryan Cranston")
                else -> listOf("Gojo", "Tanjiro", "Levi", "Luffy", "Naruto", "Killua", "Light", "Keanu", "Cillian", "Zendaya")
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            quickPicks.forEach { preset ->
                val isPresetActive = searchQuery.equals(preset, ignoreCase = true)
                Surface(
                    onClick = { searchQuery = if (isPresetActive) "" else preset },
                    shape = RoundedCornerShape(50),
                    color = if (isPresetActive) Color(0xFF232B20) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.86f),
                    border = BorderStroke(
                        1.dp,
                        if (isPresetActive) CinarOliveSoft else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text(
                            text = preset,
                            color = if (isPresetActive) CinarPureWhite else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Main Content Area
        when {
            // 1. Instant Search Grid
            searchQuery.isNotBlank() -> {
                val results = remember(realAvatars, selectedCategory, selectedFranchise) {
                    when {
                        selectedFranchise != null -> realAvatars.filter { it.category == RealAvatarCategory.ANIME }
                        selectedCategory == RealAvatarCategory.ACTOR -> realAvatars.filter { it.category == RealAvatarCategory.ACTOR }
                        else -> realAvatars
                    }
                }
                AvatarGridSection(
                    items = results,
                    isLoading = isLoading,
                    showAllItems = showAllItems,
                    pickedPhotoUri = pickedPhotoUri,
                    selectedRemoteUrl = selectedRemoteUrl,
                    onToggleShowAll = { showAllItems = !showAllItems },
                    onRetry = {
                        val searchCat = if (selectedFranchise != null) RealAvatarCategory.ANIME else selectedCategory
                        onLoadAvatars(searchCat, searchQuery)
                    },
                    onSelectOption = { opt ->
                        onPickPhotoUri(null)
                        onSelectRemoteAvatar(opt)
                    }
                )
            }

            // 2. Specific Independent Anime Franchise Grid
            selectedFranchise != null -> {
                val franchise = selectedFranchise!!
                val itemsForFranchise = franchiseAvatars[franchise.id].orEmpty()
                val isFranchiseLoading = loadingFranchiseId == franchise.id
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CinarGlowEmoji(emoji = "⚡", sizeSp = 15, glowSizeDp = 24.dp)
                        Text(
                            text = CinarStrings.t(franchise.labelAr, franchise.labelEn),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    if (itemsForFranchise.isNotEmpty()) {
                        Text(
                            text = "${itemsForFranchise.size} ${CinarStrings.t("شخصية", "characters")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                AvatarGridSection(
                    items = itemsForFranchise,
                    isLoading = isFranchiseLoading,
                    showAllItems = showAllItems,
                    pickedPhotoUri = pickedPhotoUri,
                    selectedRemoteUrl = selectedRemoteUrl,
                    onToggleShowAll = { showAllItems = !showAllItems },
                    onRetry = { onLoadFranchise(franchise) },
                    onSelectOption = { opt ->
                        onPickPhotoUri(null)
                        onSelectRemoteAvatar(opt)
                    }
                )
            }

            // 3. Movies & TV Stars Dedicated Grid
            selectedCategory == RealAvatarCategory.ACTOR -> {
                val actors = remember(realAvatars) {
                    realAvatars.filter { it.category == RealAvatarCategory.ACTOR }
                }
                AvatarGridSection(
                    items = actors,
                    isLoading = isLoading,
                    showAllItems = showAllItems,
                    pickedPhotoUri = pickedPhotoUri,
                    selectedRemoteUrl = selectedRemoteUrl,
                    onToggleShowAll = { showAllItems = !showAllItems },
                    onRetry = { onLoadAvatars(RealAvatarCategory.ACTOR, "") },
                    onSelectOption = { opt ->
                        onPickPhotoUri(null)
                        onSelectRemoteAvatar(opt)
                    }
                )
            }

            // 4. ALL Tab: Grouped Horizontal Rows — Movies & TV + Independent Row per Anime Franchise
            else -> {
                val actors = remember(realAvatars) {
                    realAvatars.filter { it.category == RealAvatarCategory.ACTOR }
                }
                val loadedFranchises = remember(franchiseAvatars) {
                    AnimeFranchise.entries.filter { !franchiseAvatars[it.id].isNullOrEmpty() }
                }
                val isInitialEmpty = actors.isEmpty() && loadedFranchises.isEmpty()

                if (isInitialEmpty && (isLoading || loadingFranchiseId != null)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                color = CinarPureWhite,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = CinarStrings.t("جاري تحميل المجموعات...", "Loading collections..."),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else if (isInitialEmpty) {
                    AvatarEmptyRetryCard(
                        onRetry = {
                            onLoadAvatars(RealAvatarCategory.ALL, "")
                            onPreloadFranchises()
                        }
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        if (actors.isNotEmpty()) {
                            AvatarHorizontalCollectionRow(
                                emoji = "🎬",
                                title = CinarStrings.t("نجوم الأفلام والمسلسلات", "Movies & TV Stars"),
                                items = actors,
                                pickedPhotoUri = pickedPhotoUri,
                                selectedRemoteUrl = selectedRemoteUrl,
                                onSeeAll = {
                                    selectedFranchise = null
                                    selectedCategory = RealAvatarCategory.ACTOR
                                    showAllItems = false
                                },
                                onSelectOption = { opt ->
                                    onPickPhotoUri(null)
                                    onSelectRemoteAvatar(opt)
                                }
                            )
                        }

                        loadedFranchises.forEach { franchise ->
                            val list = franchiseAvatars[franchise.id].orEmpty()
                            if (list.isNotEmpty()) {
                                AvatarHorizontalCollectionRow(
                                    emoji = "⚡",
                                    title = CinarStrings.t(franchise.labelAr, franchise.labelEn),
                                    items = list,
                                    pickedPhotoUri = pickedPhotoUri,
                                    selectedRemoteUrl = selectedRemoteUrl,
                                    onSeeAll = {
                                        selectedFranchise = franchise
                                        selectedCategory = RealAvatarCategory.ANIME
                                        showAllItems = false
                                    },
                                    onSelectOption = { opt ->
                                        onPickPhotoUri(null)
                                        onSelectRemoteAvatar(opt)
                                    }
                                )
                            }
                        }

                        if (loadedFranchises.size < AnimeFranchise.entries.size && loadingFranchiseId != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = CinarChampagneGold,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = CinarStrings.t("جاري تحميل بقية الأنميات...", "Loading more anime..."),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Offline Built-In Noir Crests
        Text(
            text = CinarStrings.t("أو شعارات سينار بدون إنترنت:", "Or offline CINAR crests:"),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            builtInMonochromeEmblems.forEach { (resKey, labels) ->
                val isChosen = pickedPhotoUri == null && selectedRemoteUrl == null && selectedAvatarResName == resKey
                val interaction = remember { MutableInteractionSource() }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isChosen) Color.White.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f),
                    border = BorderStroke(
                        if (isChosen) 1.5.dp else 1.dp,
                        if (isChosen) CinarPureWhite else Color.White.copy(alpha = 0.12f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .cinarPressScale(interaction, 0.95f)
                        .clickable(
                            interactionSource = interaction,
                            indication = LocalIndication.current
                        ) {
                            onPickPhotoUri(null)
                            onSelectBuiltInEmblem(resKey)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AsyncImage(
                            model = resolveAvatarDrawableRes(resKey),
                            contentDescription = CinarStrings.t(labels.first, labels.second),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(34.dp).clip(CircleShape)
                        )
                        Text(
                            text = CinarStrings.t(labels.first, labels.second),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AvatarFilterTabPill(
    emoji: String,
    label: String,
    isSelected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        animationSpec = tween(200),
        label = "avatar_tab_bg_$tag"
    )
    val fg = if (isSelected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(
            1.dp,
            if (isSelected) CinarPureWhite else Color.White.copy(alpha = 0.16f)
        ),
        modifier = Modifier
            .height(48.dp)
            .cinarPressScale(interaction, 0.95f)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CinarGlowEmoji(emoji = emoji, sizeSp = 14, glowSizeDp = 22.dp, tint = fg)
            Text(
                text = label,
                color = fg,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AvatarHorizontalCollectionRow(
    emoji: String,
    title: String,
    items: List<RealAvatarOption>,
    pickedPhotoUri: Uri?,
    selectedRemoteUrl: String?,
    onSeeAll: () -> Unit,
    onSelectOption: (RealAvatarOption) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                CinarGlowEmoji(emoji = emoji, sizeSp = 15, glowSizeDp = 24.dp)
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = CinarStrings.t("عرض الكل", "See All"),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = CinarChampagneGold,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onSeeAll)
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            )
        }
        val uniqueItems = remember(items) { items.distinctBy { it.id }.take(12) }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(end = 6.dp),
            modifier = Modifier.cinarIsolateHorizontalScroll()
        ) {
            items(uniqueItems, key = { it.id }) { option ->
                RealAvatarOptionCard(
                    option = option,
                    isChosen = pickedPhotoUri == null && selectedRemoteUrl == option.imageUrl,
                    onClick = { onSelectOption(option) },
                    modifier = Modifier.width(106.dp)
                )
            }
        }
    }
}

@Composable
private fun AvatarGridSection(
    items: List<RealAvatarOption>,
    isLoading: Boolean,
    showAllItems: Boolean,
    pickedPhotoUri: Uri?,
    selectedRemoteUrl: String?,
    onToggleShowAll: () -> Unit,
    onRetry: () -> Unit,
    onSelectOption: (RealAvatarOption) -> Unit
) {
    if (isLoading && items.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CircularProgressIndicator(
                    color = CinarPureWhite,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = CinarStrings.t("جاري جلب الصور الحقيقية...", "Fetching real photos..."),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else if (items.isEmpty()) {
        AvatarEmptyRetryCard(onRetry = onRetry)
    } else {
        val visibleList = remember(items, showAllItems) {
            val unique = items.distinctBy { it.id }
            if (showAllItems) unique.take(27) else unique.take(9)
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            visibleList.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { option ->
                        RealAvatarOptionCard(
                            option = option,
                            isChosen = pickedPhotoUri == null && selectedRemoteUrl == option.imageUrl,
                            onClick = { onSelectOption(option) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }

            if (items.size > 9) {
                OutlinedButton(
                    onClick = onToggleShowAll,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(
                        text = if (showAllItems) {
                            CinarStrings.t("عرض أقل", "Show Fewer")
                        } else {
                            CinarStrings.t("عرض المزيد (${items.size})", "Show More (${items.size})")
                        },
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun AvatarEmptyRetryCard(onRetry: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = CinarStrings.t(
                    "لم نعثر على صور مطابقة. جرّب اسماً آخر أو اختر من الشعارات بالأسفل.",
                    "No matches found. Try another name or pick a crest below."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onRetry) {
                Icon(
                    Icons.Rounded.Refresh,
                    contentDescription = CinarStrings.t("تحديث", "Retry"),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

@Composable
private fun RealAvatarOptionCard(
    option: RealAvatarOption,
    isChosen: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val itemInteraction = remember { MutableInteractionSource() }
    val badgeEmoji = when (option.category) {
        RealAvatarCategory.ACTOR -> "🎬"
        RealAvatarCategory.ANIME -> "⚡"
        RealAvatarCategory.ALL -> "✨"
    }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isChosen) Color.White.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.56f),
        border = BorderStroke(
            if (isChosen) 1.8.dp else 1.dp,
            if (isChosen) CinarPureWhite else Color.White.copy(alpha = 0.12f)
        ),
        modifier = modifier
            .cinarPressScale(itemInteraction, 0.95f)
            .clickable(
                interactionSource = itemInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag("real_avatar_${option.id}")
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                val imgReq = remember(option.imageUrl) {
                    ImageRequest.Builder(context)
                        .data(option.imageUrl)
                        .crossfade(true)
                        .build()
                }
                AsyncImage(
                    model = imgReq,
                    contentDescription = option.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(
                            if (isChosen) 2.dp else 1.dp,
                            if (isChosen) Brush.sweepGradient(
                                listOf(CinarPureWhite, CinarWarmStone, CinarOliveSoft, CinarPureWhite)
                            )
                            else Brush.linearGradient(
                                listOf(Color.White.copy(alpha = 0.24f), CinarOliveMuted.copy(alpha = 0.20f))
                            ),
                            CircleShape
                        )
                )
                Box(modifier = Modifier.align(Alignment.BottomStart)) {
                    CinarGlowEmoji(emoji = badgeEmoji, sizeSp = 11, glowSizeDp = 20.dp)
                }
                if (isChosen) {
                    Surface(
                        shape = CircleShape,
                        color = CinarPureWhite,
                        modifier = Modifier.align(Alignment.BottomEnd).size(20.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
            Text(
                text = option.name,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isChosen) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            if (option.subtitle.isNotBlank()) {
                Text(
                    text = option.subtitle,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
