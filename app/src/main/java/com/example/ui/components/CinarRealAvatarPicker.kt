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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.example.core.CinarStrings
import com.example.core.RealAvatarCategory
import com.example.core.RealAvatarOption
import com.example.ui.theme.CinarCrimson
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarRoyalYellow
import com.example.ui.theme.LocalCinarIconGlowCrimson
import com.example.ui.theme.LocalCinarIconGlowYellow
import kotlinx.coroutines.delay

private val builtInMonochromeEmblems = listOf(
    "avatar_nuvio_royal" to ("شعار ملكي" to "Royal Crest"),
    "avatar_nuvio_crimson" to ("شعار قرمزي" to "Crimson Crest"),
    "avatar_nuvio_gold" to ("شعار نجمي" to "Star Crest")
)

/**
 * Interactive real-photo avatar picker (Actors, Anime Characters, Game Heroes, Gallery Album,
 * and offline Monochrome crests). Zero AI-generated portraits.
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
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(RealAvatarCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var showAllItems by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val yellowGlow = LocalCinarIconGlowYellow.current
    val crimsonGlow = LocalCinarIconGlowCrimson.current

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickPhotoUri(uri)
        }
    }

    LaunchedEffect(selectedCategory, searchQuery) {
        if (searchQuery.isNotBlank()) delay(350)
        onLoadAvatars(selectedCategory, searchQuery)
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
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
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
                        "صور حقيقية للممثلين وشخصيات الأنمي والألعاب (بدون صور ذكاء اصطناعي)",
                        "Real actor, anime & game photos — zero AI-generated faces"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Category Filter Pills
        val categories = remember {
            listOf(
                Triple(RealAvatarCategory.ALL, "✨", "الكل" to "All"),
                Triple(RealAvatarCategory.ACTOR, "🎬", "ممثلين" to "Actors"),
                Triple(RealAvatarCategory.ANIME, "⚡", "أنمي" to "Anime"),
                Triple(RealAvatarCategory.GAME, "🎮", "ألعاب" to "Games")
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { (cat, emoji, labels) ->
                val isSelected = selectedCategory == cat
                val bg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                    animationSpec = tween(200),
                    label = "avatar_cat_bg_${cat.name}"
                )
                val fg = if (isSelected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground
                val interaction = remember { MutableInteractionSource() }
                Surface(
                    onClick = {
                        selectedCategory = cat
                        showAllItems = false
                    },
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
                        .testTag("avatar_category_${cat.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CinarGlowEmoji(emoji = emoji, sizeSp = 15, glowSizeDp = 24.dp, tint = fg)
                        Text(
                            text = CinarStrings.t(labels.first, labels.second),
                            color = fg,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Instant Search Field for Actors / Anime / Game Heroes
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it.take(40) },
            placeholder = {
                Text(
                    CinarStrings.t(
                        "ابحث عن ممثل، شخصية أنمي، أو بطل ألعاب...",
                        "Search actor, anime character, or game hero..."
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
                focusedBorderColor = CinarPureWhite,
                unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("avatar_search_input")
        )

        // Quick Popular Character Chips per Category
        val quickPicks = remember(selectedCategory) {
            when (selectedCategory) {
                RealAvatarCategory.ANIME -> listOf("Gojo", "Luffy", "Levi", "Killua", "Naruto", "Zoro", "Eren", "Tanjiro", "Goku")
                RealAvatarCategory.GAME -> listOf("Link", "Mario", "Cloud", "Snake", "Sonic", "Ryu", "Arcane", "Witcher")
                RealAvatarCategory.ACTOR -> listOf("Keanu", "Cillian", "Ana de Armas", "Zendaya", "Tom Hardy")
                RealAvatarCategory.ALL -> listOf("Gojo", "Luffy", "Link", "Levi", "Arcane", "Keanu")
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
                    color = if (isPresetActive) CinarPureWhite else Color(0xFF141419),
                    border = BorderStroke(1.dp, if (isPresetActive) CinarPureWhite else Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier.height(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text(
                            text = preset,
                            color = if (isPresetActive) Color.Black else CinarPureWhite,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        val categoryFilteredAvatars = remember(realAvatars, selectedCategory) {
            if (selectedCategory == RealAvatarCategory.ALL) realAvatars
            else realAvatars.filter { it.category == selectedCategory }
        }

        // Real Avatars 3-Column Non-Nested Grid
        if (isLoading && categoryFilteredAvatars.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator(color = CinarPureWhite, strokeWidth = 2.dp, modifier = Modifier.size(28.dp))
                    Text(
                        text = CinarStrings.t("جاري جلب الصور الحقيقية...", "Fetching real photos..."),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else if (categoryFilteredAvatars.isEmpty()) {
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
                    IconButton(onClick = { onLoadAvatars(selectedCategory, searchQuery) }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = CinarStrings.t("تحديث", "Retry"), tint = CinarPureWhite)
                    }
                }
            }
        } else {
            val visibleList = remember(categoryFilteredAvatars, showAllItems) {
                if (showAllItems) categoryFilteredAvatars.take(27) else categoryFilteredAvatars.take(9)
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                visibleList.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { option ->
                            val isChosen = pickedPhotoUri == null && selectedRemoteUrl == option.imageUrl
                            val itemInteraction = remember { MutableInteractionSource() }
                            val badgeEmoji = when (option.category) {
                                RealAvatarCategory.ACTOR -> "🎬"
                                RealAvatarCategory.ANIME -> "⚡"
                                RealAvatarCategory.GAME -> "🎮"
                                RealAvatarCategory.ALL -> "✨"
                            }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (isChosen) Color.White.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.56f),
                                border = BorderStroke(
                                    if (isChosen) 1.8.dp else 1.dp,
                                    if (isChosen) CinarPureWhite else Color.White.copy(alpha = 0.12f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .cinarPressScale(itemInteraction, 0.95f)
                                    .clickable(
                                        interactionSource = itemInteraction,
                                        indication = LocalIndication.current
                                    ) {
                                        onPickPhotoUri(null)
                                        onSelectRemoteAvatar(option)
                                    }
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
                                                .background(Color(0xFF1A1A22))
                                                .border(
                                                    if (isChosen) 2.dp else 1.dp,
                                                    if (isChosen) Brush.sweepGradient(listOf(CinarPureWhite, CinarRoyalYellow, CinarCrimson, CinarPureWhite))
                                                    else Brush.linearGradient(listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.12f))),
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
                                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(13.dp))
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
                        repeat(3 - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }

                if (categoryFilteredAvatars.size > 9) {
                    OutlinedButton(
                        onClick = { showAllItems = !showAllItems },
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(
                            text = if (showAllItems) {
                                CinarStrings.t("عرض أقل", "Show Fewer")
                            } else {
                                CinarStrings.t("عرض المزيد (${categoryFilteredAvatars.size})", "Show More (${categoryFilteredAvatars.size})")
                            },
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold
                        )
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
                    border = BorderStroke(if (isChosen) 1.5.dp else 1.dp, if (isChosen) CinarPureWhite else Color.White.copy(alpha = 0.12f)),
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
