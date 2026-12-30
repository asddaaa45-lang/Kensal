package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CalendarItem
import com.example.core.CinarStrings
import com.example.core.LibraryStatus
import com.example.core.MediaItem
import com.example.core.MoodPreset
import com.example.data.local.ReminderEntity
import com.example.data.repository.WatchRoomModel
import com.example.ui.HomeUiState
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarArtworkImage
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarPosterCard
import com.example.ui.components.CinarRatingPill
import com.example.ui.components.CinarStaggeredReveal
import com.example.ui.components.CinarTop10PosterCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.theme.CinarBrightGold
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarCrimson
import com.example.ui.theme.CinarCrimsonGlow
import com.example.ui.theme.CinarDanger
import com.example.ui.theme.CinarRoyalGold
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarRoyalYellow
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary

@Composable
fun CinarDiscoverScreen(
    homeState: HomeUiState,
    selectedMood: MoodPreset?,
    reminders: List<ReminderEntity>,
    watchRooms: List<WatchRoomModel>,
    isSignedIn: Boolean,
    initialSubTab: String = "explore",
    onSelectMood: (MoodPreset?) -> Unit,
    onItemClick: (MediaItem) -> Unit,
    onSwipeLike: (MediaItem, LibraryStatus) -> Unit,
    onToggleReminder: (CalendarItem) -> Unit,
    onJoinRoom: (String) -> Unit,
    onOpenRoom: (String) -> Unit,
    onOpenAiStudio: (String) -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current

    var activeSubTab by remember(initialSubTab) { mutableStateOf(initialSubTab) }
    val subTabs = listOf(
        "explore" to CinarStrings.t("الاستكشاف", "Explore"),
        "swipe" to CinarStrings.t("السحب", "Swipe"),
        "calendar" to CinarStrings.t("التقويم", "Calendar"),
        "social" to CinarStrings.t("غرف المشاهدة", "Watch Party")
    )

    val allMedia = remember(homeState) {
        (homeState.cinemaPicks + homeState.trendingShows + homeState.topAnime + homeState.seasonalAnime).distinctBy { it.id }
    }
    var swipeIndex by remember { mutableIntStateOf(0) }
    var selectedDecade by remember { mutableStateOf("All") }
    var roomCodeInput by remember { mutableStateOf("") }

    val moodFiltered = remember(allMedia, selectedMood) {
        if (selectedMood == null) allMedia else {
            val kw = when (selectedMood) {
                MoodPreset.MYSTERY -> listOf("Mystery", "Crime", "Thriller")
                MoodPreset.CALM -> listOf("Drama", "Family", "Romance", "Slice")
                MoodPreset.TENSE -> listOf("Action", "Thriller", "Horror")
                MoodPreset.EPIC -> listOf("Sci-Fi", "Science-Fiction", "Fantasy", "Adventure")
                MoodPreset.NOSTALGIC -> listOf("Comedy", "Family", "Adventure")
                MoodPreset.DARK -> listOf("Crime", "Horror", "Mystery", "Psychological")
            }
            allMedia.filter { m -> m.genres.any { g -> kw.any { k -> g.contains(k, true) } } }.ifEmpty { allMedia.take(10) }
        }
    }

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 122.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = CinarStrings.t("اكتشف عوالم CINAR", "Discover CINAR"),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = CinarStrings.t("تجربة سينمائية مصممة لذوقك ومزاجك", "Curated cinema crafted around your mood"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(subTabs) { (id, label) ->
                            val active = activeSubTab == id
                            val interaction = remember { MutableInteractionSource() }
                            val bg by animateColorAsState(
                                if (active) CinarPureWhite else Color(0xFF111116).copy(alpha = 0.88f),
                                tween(220),
                                label = "disc_tab_bg"
                            )
                            val borderCol by animateColorAsState(
                                if (active) CinarPureWhite else Color.White.copy(alpha = 0.16f),
                                tween(220),
                                label = "disc_tab_border"
                            )
                            Surface(
                                onClick = { activeSubTab = id },
                                interactionSource = interaction,
                                shape = RoundedCornerShape(50),
                                color = bg,
                                border = BorderStroke(1.dp, borderCol),
                                modifier = Modifier
                                    .height(48.dp)
                                    .cinarPressScale(interaction, 0.95f)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 18.dp)) {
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
                }
            }

            when (activeSubTab) {
                "explore" -> {
                    item {
                        CinarStaggeredReveal(index = 0) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    AiToolMiniCard(
                                        title = CinarStrings.t("الاختيار الأعمى", "Blind Pick"),
                                        subtitle = CinarStrings.t("اكتشف فيلماً عبر التلميحات", "Guess from clues"),
                                        icon = Icons.Rounded.VisibilityOff,
                                        accent = CinarPureWhite,
                                        onClick = { onOpenAiStudio("blind") }
                                    )
                                }
                                item {
                                    AiToolMiniCard(
                                        title = CinarStrings.t("اختبار السينما", "Movie Quiz"),
                                        subtitle = CinarStrings.t("تحديات ذكية مباشرة", "Live AI trivia"),
                                        icon = Icons.Rounded.Quiz,
                                        accent = CinarRoyalYellow,
                                        onClick = { onOpenAiStudio("quiz") }
                                    )
                                }
                                item {
                                    AiToolMiniCard(
                                        title = CinarStrings.t("ثنائي ذكي", "Smart Duo"),
                                        subtitle = CinarStrings.t("فيلم يرضي ذوقين", "Match two tastes"),
                                        icon = Icons.Rounded.AutoAwesome,
                                        accent = CinarCrimson,
                                        onClick = { onOpenAiStudio("duo") }
                                    )
                                }
                            }
                        }
                    }

                    // CINAR MOOD & VIBE selector
                    item {
                        CinarStaggeredReveal(index = 1) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SectionHeader(CinarStrings.t("اختر مزاجك الآن (CINAR MOOD)", "CINAR MOOD & VIBE"))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(MoodPreset.entries) { mood ->
                                        val active = selectedMood == mood
                                        val interaction = remember { MutableInteractionSource() }
                                        val chipBg by animateColorAsState(
                                            if (active) accentPrimary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.80f),
                                            tween(220),
                                            label = "mood_chip_bg"
                                        )
                                        val chipBorder by animateColorAsState(
                                            if (active) accentPrimary else Color.White.copy(alpha = 0.10f),
                                            tween(220),
                                            label = "mood_chip_border"
                                        )
                                        Surface(
                                            onClick = { onSelectMood(if (active) null else mood) },
                                            interactionSource = interaction,
                                            shape = RoundedCornerShape(50),
                                            color = chipBg,
                                            border = BorderStroke(1.dp, chipBorder),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .cinarPressScale(interaction, 0.95f)
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                                                Text(
                                                    text = CinarStrings.t(mood.labelAr, mood.labelEn),
                                                    color = if (active) CinarChampagneGold else MaterialTheme.colorScheme.onSurface,
                                                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                                                    style = MaterialTheme.typography.labelLarge
                                                )
                                            }
                                        }
                                    }
                                }
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(moodFiltered.take(12)) { item ->
                                        CinarPosterCard(item = item, onClick = { onItemClick(item) }, showMatchBadge = true)
                                    }
                                }
                            }
                        }
                    }

                    // CINAR TOP 10
                    item {
                        CinarStaggeredReveal(index = 2) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SectionHeader(CinarStrings.t("أفضل 10 أعمال (TOP 10)", "CINAR Top 10"))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(allMedia.sortedByDescending { it.rating }.take(10).mapIndexed { idx, m -> idx + 1 to m }) { (rank, item) ->
                                        CinarTop10PosterCard(
                                            rank = rank,
                                            item = item,
                                            onClick = { onItemClick(item) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // CINAR TIME MACHINE (Decades)
                    item {
                        CinarStaggeredReveal(index = 3) {
                            val decades = listOf("All", "2020s", "2010s", "2000s", "1990s")
                            val decItems = if (selectedDecade == "All") allMedia else allMedia.filter { it.decadeLabel == selectedDecade }.ifEmpty { allMedia.take(8) }
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SectionHeader(CinarStrings.t("آلة الزمن السينمائية", "Time Machine"))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(decades) { dec ->
                                        val active = dec == selectedDecade
                                        val interaction = remember { MutableInteractionSource() }
                                        val bg by animateColorAsState(
                                            if (active) accentSecondary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.80f),
                                            tween(220),
                                            label = "dec_bg"
                                        )
                                        val textCol = if (active) {
                                            if (accentSecondary.luminance() > 0.48f) Color(0xFF140B02) else Color.White
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                        Surface(
                                            onClick = { selectedDecade = dec },
                                            interactionSource = interaction,
                                            shape = RoundedCornerShape(50),
                                            color = bg,
                                            border = BorderStroke(1.dp, if (active) CinarChampagneGold.copy(alpha = 0.55f) else accentPrimary.copy(alpha = 0.16f)),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .cinarPressScale(interaction, 0.95f)
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                                                Text(dec, color = textCol, style = MaterialTheme.typography.labelLarge, fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium)
                                            }
                                        }
                                    }
                                }
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(decItems.take(12)) { item ->
                                        CinarPosterCard(item = item, onClick = { onItemClick(item) })
                                    }
                                }
                            }
                        }
                    }

                    // Hidden Gems
                    if (homeState.hiddenGems.isNotEmpty()) {
                        item {
                            CinarStaggeredReveal(index = 4) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    SectionHeader(CinarStrings.t("جواهر مخفية", "Hidden Gems"))
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        items(homeState.hiddenGems) { item ->
                                            CinarPosterCard(item = item, onClick = { onItemClick(item) })
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "swipe" -> {
                    item {
                        val deck = allMedia.ifEmpty { homeState.cinemaPicks }
                        if (deck.isNotEmpty()) {
                            val current = deck[swipeIndex % deck.size]
                            val cardInteraction = remember { MutableInteractionSource() }
                            val skipInteraction = remember { MutableInteractionSource() }
                            val detailInteraction = remember { MutableInteractionSource() }
                            val likeInteraction = remember { MutableInteractionSource() }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    CinarStrings.t("CINAR SWIPE — اختر فيلم ليلتك", "CINAR SWIPE — Pick Tonight's Watch"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CinarChampagneGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(0.76f)
                                        .cinarPressScale(cardInteraction, 0.985f)
                                        .clip(RoundedCornerShape(30.dp))
                                        .border(
                                            1.5.dp,
                                            Brush.linearGradient(listOf(accentPrimary.copy(alpha = 0.65f), accentSecondary.copy(alpha = 0.45f))),
                                            RoundedCornerShape(30.dp)
                                        )
                                        .clickable(
                                            interactionSource = cardInteraction,
                                            indication = androidx.compose.foundation.LocalIndication.current,
                                            onClick = { onItemClick(current) }
                                        )
                                ) {
                                    CinarArtworkImage(item = current, preferBackdrop = true, contentDescription = current.title, modifier = Modifier.fillMaxSize())
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xEC050306))))
                                    )
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CinarRatingPill(current.rating)
                                        CinarMetaPill("${current.matchPercent}% Match", accent = accentPrimary)
                                    }
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(current.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = Color.White)
                                        Text("${current.year} • ${current.genres.take(3).joinToString(" • ")}", color = CinarChampagneGold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        Text(current.synopsis, color = Color.White.copy(alpha = 0.85f), maxLines = 3, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        onClick = { swipeIndex++ },
                                        interactionSource = skipInteraction,
                                        shape = CircleShape,
                                        color = CinarDanger.copy(alpha = 0.20f),
                                        border = BorderStroke(1.2.dp, CinarDanger),
                                        modifier = Modifier
                                            .size(64.dp)
                                            .cinarPressScale(skipInteraction, 0.90f)
                                            .testTag("swipe_skip_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Skip", tint = CinarDanger, modifier = Modifier.size(30.dp))
                                        }
                                    }
                                    Surface(
                                        onClick = { onItemClick(current) },
                                        interactionSource = detailInteraction,
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.40f)),
                                        modifier = Modifier
                                            .size(54.dp)
                                            .cinarPressScale(detailInteraction, 0.92f)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.Style, contentDescription = "Details", tint = CinarChampagneGold)
                                        }
                                    }
                                    Surface(
                                        onClick = {
                                            onSwipeLike(current, LibraryStatus.WATCHLIST)
                                            swipeIndex++
                                        },
                                        interactionSource = likeInteraction,
                                        shape = CircleShape,
                                        color = CinarSuccess.copy(alpha = 0.22f),
                                        border = BorderStroke(1.2.dp, CinarSuccess),
                                        modifier = Modifier
                                            .size(64.dp)
                                            .cinarPressScale(likeInteraction, 0.90f)
                                            .testTag("swipe_like_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.Favorite, contentDescription = "Save to Watchlist", tint = CinarSuccess, modifier = Modifier.size(30.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "calendar" -> {
                    item {
                        Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = accentPrimary)
                                Text(CinarStrings.t("تقويم الحلقات والتذكيرات", "Release Calendar & Alerts"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                            }
                            if (homeState.upcomingCalendar.isEmpty()) {
                                CinarLuxuryGlassCard(shape = RoundedCornerShape(20.dp)) {
                                    Text(
                                        CinarStrings.t("جاري تحديث الجدول المباشر من TVMaze...", "Syncing live broadcast schedule from TVMaze..."),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                            homeState.upcomingCalendar.forEachIndexed { idx, cal ->
                                val hasReminder = reminders.any { it.id == cal.id }
                                val bellInteraction = remember { MutableInteractionSource() }
                                val bellBg by animateColorAsState(
                                    if (hasReminder) accentPrimary.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f),
                                    tween(220),
                                    label = "cal_bell_bg"
                                )
                                CinarStaggeredReveal(index = idx) {
                                    CinarLuxuryGlassCard(
                                        shape = RoundedCornerShape(20.dp),
                                        accentPrimary = if (hasReminder) accentPrimary else CinarRoyalGold.copy(alpha = 0.55f),
                                        accentSecondary = accentSecondary
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(cal.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(cal.episodeLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text("${cal.airDate} • ${cal.airTime}", style = MaterialTheme.typography.labelSmall, color = CinarChampagneGold)
                                            }
                                            Surface(
                                                onClick = { onToggleReminder(cal) },
                                                interactionSource = bellInteraction,
                                                shape = CircleShape,
                                                color = bellBg,
                                                border = BorderStroke(1.dp, if (hasReminder) accentPrimary.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.08f)),
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .cinarPressScale(bellInteraction, 0.90f)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        if (hasReminder) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                                                        contentDescription = "Reminder",
                                                        tint = if (hasReminder) CinarBrightGold else MaterialTheme.colorScheme.onSurfaceVariant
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

                "social" -> {
                    item {
                        Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Groups, contentDescription = null, tint = accentPrimary)
                                Text(CinarStrings.t("غرف المشاهدة الجماعية", "CINAR Watch Party Rooms"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                            }
                            if (!isSignedIn) {
                                CinarLuxuryGlassCard(shape = RoundedCornerShape(22.dp)) {
                                    Text(
                                        CinarStrings.t(
                                            "بروفايلاتك المحلية ومكتبتك تعمل بالكامل بدون حساب غوغل. ميزة غرف المشاهدة السحابية الجماعية اختيارية.",
                                            "Your local profiles and library work completely without Google Sign-In. Cloud Watch Party sync is optional."
                                        ),
                                        modifier = Modifier.padding(18.dp),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                OutlinedTextField(
                                    value = roomCodeInput,
                                    onValueChange = { roomCodeInput = it },
                                    label = { Text(CinarStrings.t("رمز الغرفة (Room Code)", "Enter Room Code")) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = accentPrimary,
                                        unfocusedBorderColor = accentPrimary.copy(alpha = 0.28f)
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp)
                                )
                                CinarGradientButton(
                                    text = CinarStrings.t("انضمام إلى الغرفة", "Join Room"),
                                    icon = Icons.Rounded.Groups,
                                    onClick = {
                                        if (roomCodeInput.isNotBlank()) {
                                            onJoinRoom(roomCodeInput.trim())
                                            roomCodeInput = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                watchRooms.forEachIndexed { idx, room ->
                                    CinarStaggeredReveal(index = idx) {
                                        CinarLuxuryGlassCard(
                                            onClick = { onOpenRoom(room.id) },
                                            shape = RoundedCornerShape(20.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("watch_room_card_${room.id}")
                                        ) {
                                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(room.roomName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                Text("Movie: ${room.mediaTitle} • Code: ${room.id}", style = MaterialTheme.typography.bodyMedium, color = CinarChampagneGold)
                                                Text("${room.memberUids.size} members • Status: ${room.status} • Tap to enter", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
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
private fun AiToolMiniCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    CinarLuxuryGlassCard(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        accentPrimary = accent,
        accentSecondary = CinarCrimsonGlow,
        modifier = Modifier
            .width(180.dp)
            .cinarShimmerSweep(alpha = 0.06f, durationMillis = 4200)
    ) {
        Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.20f))
                    .border(1.dp, accent.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
