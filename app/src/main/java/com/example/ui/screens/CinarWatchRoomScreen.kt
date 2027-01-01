package com.example.ui.screens

import android.content.Intent
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem as Media3Item
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.core.CinarStrings
import com.example.core.formatTimeMs
import com.example.data.repository.RoomMessageModel
import com.example.data.repository.WatchRoomModel
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarGlowEmoji
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.cinarPressScale
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarDanger
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.CinarWarmStone
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary
import kotlinx.coroutines.delay
import kotlin.math.abs

@Composable
fun CinarWatchRoomScreen(
    room: WatchRoomModel?,
    roomId: String,
    messages: List<RoomMessageModel>,
    currentUserId: String?,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onUpdatePlayback: (Boolean, Long) -> Unit,
    onEndRoom: () -> Unit
) {
    BackHandler { onBack() }

    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val gradientTextCol = if (accentPrimary.luminance() > 0.46f && accentSecondary.luminance() > 0.46f) {
        Color(0xFF140B02)
    } else {
        Color.White
    }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    val isHost = room != null && currentUserId != null && room.hostId == currentUserId
    val isActive = room?.status == "active"
    val roomState = rememberUpdatedState(room)
    val messagesState = rememberUpdatedState(messages)
    val isHostState = rememberUpdatedState(isHost)
    val isActiveState = rememberUpdatedState(isActive)
    val currentUserIdState = rememberUpdatedState(currentUserId)
    val accentPrimaryState = rememberUpdatedState(accentPrimary)
    val accentSecondaryState = rememberUpdatedState(accentSecondary)
    val quickReactions = remember { listOf("🔥", "👏", "😂", "😮", "❤️", "🎬") }

    var chatInput by remember { mutableStateOf("") }
    var localPosMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(1L) }
    var copiedCodeBanner by remember { mutableStateOf(false) }
    var floatingReaction by remember { mutableStateOf<String?>(null) }
    var floatingReactionSeq by remember { mutableIntStateOf(0) }
    val floatProgress = remember { Animatable(0f) }
    val chatListState = rememberLazyListState()

    LaunchedEffect(copiedCodeBanner) {
        if (copiedCodeBanner) {
            delay(2000L)
            copiedCodeBanner = false
        }
    }

    LaunchedEffect(floatingReactionSeq) {
        if (floatingReactionSeq > 0 && floatingReaction != null) {
            floatProgress.snapTo(0f)
            floatProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1150, easing = FastOutSlowInEasing)
            )
            floatingReaction = null
        }
    }

    val streamUrl = room?.streamUrl?.takeIf { it.isNotBlank() }
        ?: "https://d2zihajmogu5jn.cloudfront.net/sintel/master.m3u8"

    val exoPlayer = remember(streamUrl) {
        val httpFactory = androidx.media3.datasource.DefaultHttpDataSource.Factory()
            .setUserAgent("Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(15_000)
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(androidx.media3.exoplayer.source.DefaultMediaSourceFactory(httpFactory))
            .build().apply {
                setMediaItem(Media3Item.fromUri(streamUrl))
                prepare()
                playWhenReady = false
            }
    }

    DisposableEffect(exoPlayer) {
        onDispose { exoPlayer.release() }
    }

    LaunchedEffect(exoPlayer) {
        while (true) {
            localPosMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            durationMs = exoPlayer.duration.coerceAtLeast(1L)
            delay(500)
        }
    }

    LaunchedEffect(room?.playbackActive, room?.positionMs, isHost, isActive) {
        if (room == null || !isActive) {
            exoPlayer.playWhenReady = false
            return@LaunchedEffect
        }
        if (!isHost) {
            val drift = abs(exoPlayer.currentPosition - room.positionMs)
            if (drift > 2500L) {
                exoPlayer.seekTo(room.positionMs)
            }
            exoPlayer.playWhenReady = room.playbackActive
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            chatListState.animateScrollToItem(messages.lastIndex)
        }
    }

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1200.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassCircleIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = CinarStrings.t("رجوع", "Back"),
                    onClick = onBack,
                    modifier = Modifier.testTag("watch_room_back_button")
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = room?.roomName ?: roomId,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isActive) CinarSuccess else CinarDanger)
                        )
                        Text(
                            text = if (isActive)
                                CinarStrings.t("غرفة نشطة • ${room?.memberUids?.size ?: 1} مشاهد", "Live • ${room?.memberUids?.size ?: 1} watching")
                            else
                                CinarStrings.t("انتهت الغرفة", "Ended"),
                            style = MaterialTheme.typography.labelSmall,
                            color = CinarChampagneGold
                        )
                    }
                }
                val shareRoomText = CinarStrings.t(
                    "انضم لغرفة المشاهدة في سينار! رمز الغرفة: $roomId",
                    "Join my CINAR Watch Party! Room code: $roomId"
                )
                val shareChooserTitle = CinarStrings.t("مشاركة غرفة المشاهدة", "Share Watch Party")
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (copiedCodeBanner) {
                        CinarMetaPill(
                            text = CinarStrings.t("تم النسخ ✓", "Copied ✓"),
                            accent = CinarSuccess
                        )
                    }
                    GlassCircleIconButton(
                        icon = Icons.Rounded.ContentCopy,
                        contentDescription = CinarStrings.t("نسخ رمز الغرفة", "Copy room code"),
                        onClick = {
                            clipboard.setText(AnnotatedString(roomId))
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            copiedCodeBanner = true
                        },
                        modifier = Modifier.testTag("watch_room_copy_code_button")
                    )
                    GlassCircleIconButton(
                        icon = Icons.Rounded.Share,
                        contentDescription = CinarStrings.t("مشاركة رمز الغرفة", "Share room code"),
                        onClick = {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareRoomText)
                            }
                            context.startActivity(Intent.createChooser(send, shareChooserTitle))
                        },
                        modifier = Modifier.testTag("watch_room_share_button")
                    )
                }
            }

            if (room == null) {
                CinarLuxuryGlassCard(
                    shape = RoundedCornerShape(16.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    accentPrimary = accentPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("watch_room_preview_banner")
                ) {
                    Text(
                        text = CinarStrings.t(
                            "في انتظار بيانات الغرفة — تتطلب المزامنة السحابية الحية تفعيل السحابة وتسجيل الدخول.",
                            "Waiting for room state — live Watch Party sync requires cloud sync & sign-in."
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            val videoPane = remember {
                movableContentOf {
                    @Suppress("NAME_SHADOWING")
                    val room = roomState.value
                    @Suppress("NAME_SHADOWING")
                    val isHost = isHostState.value
                    @Suppress("NAME_SHADOWING")
                    val isActive = isActiveState.value
                    // Video Player Surface with quiet-luxury olive rim
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(22.dp))
                            .border(1.2.dp, Brush.linearGradient(listOf(CinarOliveSoft.copy(alpha = 0.65f), CinarWarmStone.copy(alpha = 0.35f))), RoundedCornerShape(22.dp))
                            .background(Color.Black)
                    ) {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = exoPlayer
                            useController = false
                            layoutParams = FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        }
                    },
                    update = { it.player = exoPlayer },
                    modifier = Modifier.fillMaxSize()
                )
                val syncDriftMs = if (room != null && !isHost && isActive) abs(localPosMs - room.positionMs) else 0L
                val needsSync = room != null && !isHost && isActive && syncDriftMs > 3000L
                Surface(
                    onClick = {
                        if (needsSync && room != null) {
                            exoPlayer.seekTo(room.positionMs.coerceAtLeast(0L))
                            exoPlayer.playWhenReady = room.playbackActive
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
                    enabled = needsSync,
                    shape = RoundedCornerShape(50),
                    color = Color(0xC8090B09),
                    border = BorderStroke(
                        1.dp,
                        if (needsSync) CinarChampagneGold.copy(alpha = 0.72f) else CinarOliveSoft.copy(alpha = 0.50f)
                    ),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .testTag("watch_room_sync_hud_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Sync,
                            contentDescription = null,
                            tint = if (needsSync) CinarChampagneGold else CinarOliveSoft,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = when {
                                isHost -> CinarStrings.t("مضيف", "HOST")
                                needsSync -> CinarStrings.t(
                                    "فرق ${(syncDriftMs / 1000)}ث • مزامنة",
                                    "${(syncDriftMs / 1000)}s drift • Sync"
                                )
                                else -> CinarStrings.t("متزامن", "SYNCED")
                            },
                            color = if (needsSync) CinarChampagneGold else CinarPureWhite,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                floatingReaction?.let { activeEmoji ->
                    val p = floatProgress.value
                    val yOffset = (-12f - 108f * p).dp
                    val popScale = if (p < 0.18f) 0.65f + (p / 0.18f) * 0.55f else 1.2f - (p * 0.25f)
                    val fadeAlpha = if (p < 0.7f) 1f else (1f - (p - 0.7f) / 0.3f).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 18.dp, bottom = 10.dp)
                            .offset(y = yOffset)
                            .scale(popScale)
                            .alpha(fadeAlpha)
                    ) {
                        CinarGlowEmoji(
                            emoji = activeEmoji,
                            sizeSp = 28,
                            glowSizeDp = 46.dp,
                            tint = CinarPureWhite
                        )
                    }
                }
            }

            // Synced Playback Controls
            CinarLuxuryGlassCard(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = room?.mediaTitle ?: CinarStrings.t("بث سينار", "CINAR Stream"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatTimeMs(localPosMs)} / ${formatPlayerEndTimeLabel(durationMs, localPosMs, false)} • $roomId",
                                style = MaterialTheme.typography.labelSmall,
                                color = CinarChampagneGold
                            )
                        }
                        if (isHost && isActive) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                val playInteraction = remember { MutableInteractionSource() }
                                IconButton(
                                    onClick = {
                                        val nextActive = !(room?.playbackActive ?: false)
                                        exoPlayer.playWhenReady = nextActive
                                        onUpdatePlayback(nextActive, exoPlayer.currentPosition)
                                    },
                                    interactionSource = playInteraction,
                                    modifier = Modifier
                                        .cinarPressScale(playInteraction, 0.90f)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(CinarOliveSoft, CinarOliveDeep)))
                                        .testTag("watch_room_play_pause_button")
                                ) {
                                    Icon(
                                        imageVector = if (room?.playbackActive == true) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = CinarStrings.t("تشغيل أو إيقاف مؤقت", "Play or Pause"),
                                        tint = CinarPureWhite
                                    )
                                }
                                IconButton(
                                    onClick = onEndRoom,
                                    modifier = Modifier.testTag("watch_room_end_button")
                                ) {
                                    Icon(
                                        Icons.Rounded.StopCircle,
                                        contentDescription = CinarStrings.t("إنهاء الغرفة", "End Room"),
                                        tint = CinarDanger
                                    )
                                }
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (room != null && isActive) {
                                    IconButton(
                                        onClick = {
                                            exoPlayer.seekTo(room.positionMs.coerceAtLeast(0L))
                                            exoPlayer.playWhenReady = room.playbackActive
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        },
                                        modifier = Modifier.testTag("watch_room_sync_now_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Sync,
                                            contentDescription = CinarStrings.t("مزامنة فورية", "Sync now"),
                                            tint = CinarChampagneGold
                                        )
                                    }
                                }
                                CinarMetaPill(
                                    if (room?.playbackActive == true) CinarStrings.t("يعمل الآن", "Playing")
                                    else CinarStrings.t("متوقف مؤقتاً", "Paused"),
                                    accent = CinarOliveSoft
                                )
                            }
                        }
                    }

                    Slider(
                        value = playerProgressFraction(localPosMs, durationMs),
                        onValueChange = { frac ->
                            if (isHost && isActive) {
                                val target = (frac * durationMs).toLong()
                                localPosMs = target
                                exoPlayer.seekTo(target)
                            }
                        },
                        onValueChangeFinished = {
                            if (isHost && isActive) {
                                onUpdatePlayback(room?.playbackActive ?: false, exoPlayer.currentPosition)
                            }
                        },
                        enabled = isHost && isActive,
                        colors = SliderDefaults.colors(
                            thumbColor = CinarPureWhite,
                            activeTrackColor = CinarOliveSoft,
                            inactiveTrackColor = CinarWarmStone.copy(alpha = 0.22f)
                        )
                    )
                }
            }
                }
            }

            val chatPane = remember {
                movableContentOf { chatModifier: Modifier ->
                    @Suppress("NAME_SHADOWING")
                    val messages = messagesState.value
                    @Suppress("NAME_SHADOWING")
                    val isActive = isActiveState.value
                    @Suppress("NAME_SHADOWING")
                    val currentUserId = currentUserIdState.value
                    @Suppress("NAME_SHADOWING")
                    val accentPrimary = accentPrimaryState.value
                    @Suppress("NAME_SHADOWING")
                    val accentSecondary = accentSecondaryState.value
                    Column(modifier = chatModifier) {
            // Chat Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Groups, contentDescription = null, tint = accentPrimary, modifier = Modifier.size(18.dp))
                Text(
                    text = CinarStrings.t("دردشة الغرفة المباشرة", "Live Room Chat"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            // Messages List
            LazyColumn(
                state = chatListState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = CinarStrings.t("ابدأ المحادثة مع أصدقائك!", "Start chatting with your watch party!"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                } else {
                    items(messages, key = { it.id.ifBlank { "${it.senderId}_${it.createdAt?.seconds}" } }) { msg ->
                        val isMine = msg.senderId == currentUserId
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                        ) {
                            val bubbleShape = if (isMine) {
                                RoundedCornerShape(topStart = 18.dp, topEnd = 6.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
                            } else {
                                RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
                            }
                            Surface(
                                shape = bubbleShape,
                                color = if (isMine) accentPrimary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, if (isMine) accentPrimary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)) {
                                    Text(
                                        text = msg.senderName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isMine) accentPrimary else accentSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = msg.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Cinema Reaction Bar
            if (isActive) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(quickReactions) { emoji ->
                        val reactInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                floatingReaction = emoji
                                floatingReactionSeq++
                                onSendMessage(emoji)
                            },
                            interactionSource = reactInteraction,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .size(48.dp)
                                .cinarPressScale(reactInteraction, 0.88f)
                                .testTag("watch_room_reaction_$emoji")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                CinarGlowEmoji(
                                    emoji = emoji,
                                    sizeSp = 18,
                                    glowSizeDp = 30.dp,
                                    tint = CinarWarmStone
                                )
                            }
                        }
                    }
                }
            }

            // Chat Composer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = chatInput,
                    onValueChange = { chatInput = it },
                    placeholder = { Text(CinarStrings.t("اكتب رسالة...", "Write a message...")) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("watch_room_chat_input")
                )
                val sendInteraction = remember { MutableInteractionSource() }
                val canSend = isActive && chatInput.isNotBlank()
                Button(
                    onClick = {
                        val trimmed = chatInput.trim()
                        if (trimmed.isNotBlank()) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSendMessage(trimmed)
                            chatInput = ""
                        }
                    },
                    interactionSource = sendInteraction,
                    enabled = canSend,
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CinarOliveSoft,
                        contentColor = CinarPureWhite,
                        disabledContainerColor = Color(0xFF1A1D19),
                        disabledContentColor = CinarWarmStone.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .cinarPressScale(sendInteraction, 0.90f)
                        .testTag("watch_room_send_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Send,
                        contentDescription = CinarStrings.t("إرسال الرسالة", "Send message"),
                        tint = if (canSend) CinarPureWhite else CinarWarmStone.copy(alpha = 0.45f)
                    )
                }
            }
                    }
                }
            }

            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (maxWidth >= 720.dp) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1.15f).fillMaxSize(),
                            verticalArrangement = Arrangement.Top
                        ) {
                            videoPane()
                        }
                        chatPane(Modifier.weight(0.85f).fillMaxSize())
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        videoPane()
                        chatPane(Modifier.weight(1f).fillMaxWidth())
                    }
                }
            }
        }
        }
    }
}
