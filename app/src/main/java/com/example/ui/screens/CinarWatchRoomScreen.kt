package com.example.ui.screens

import android.content.Intent
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.cinarPressScale
import com.example.ui.theme.CinarBrightGold
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarDanger
import com.example.ui.theme.CinarSuccess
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
    val isHost = room != null && currentUserId != null && room.hostId == currentUserId
    val isActive = room?.status == "active"

    var chatInput by remember { mutableStateOf("") }
    var localPosMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(1L) }
    val chatListState = rememberLazyListState()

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
        Column(
            modifier = Modifier
                .fillMaxSize()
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
                    contentDescription = "Back",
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
                GlassCircleIconButton(
                    icon = Icons.Rounded.Share,
                    contentDescription = "Share room code",
                    onClick = {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Join my CINAR Watch Party! Room code: $roomId")
                        }
                        context.startActivity(Intent.createChooser(send, "Share Watch Party"))
                    },
                    modifier = Modifier.testTag("watch_room_share_button")
                )
            }

            // Video Player Surface with jewel rim
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.2.dp, Brush.linearGradient(listOf(accentPrimary.copy(alpha = 0.55f), accentSecondary.copy(alpha = 0.35f))), RoundedCornerShape(22.dp))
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
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.68f),
                    border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Sync,
                            contentDescription = null,
                            tint = CinarBrightGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isHost) CinarStrings.t("مضيف", "HOST") else CinarStrings.t("متزامن", "SYNCED"),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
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
                                text = room?.mediaTitle ?: "CINAR Stream",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatTimeMs(localPosMs)} / ${formatTimeMs(durationMs)} • $roomId",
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
                                        .background(Brush.linearGradient(listOf(accentPrimary, accentSecondary)))
                                        .testTag("watch_room_play_pause_button")
                                ) {
                                    Icon(
                                        imageVector = if (room?.playbackActive == true) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Play/Pause",
                                        tint = gradientTextCol
                                    )
                                }
                                IconButton(
                                    onClick = onEndRoom,
                                    modifier = Modifier.testTag("watch_room_end_button")
                                ) {
                                    Icon(Icons.Rounded.StopCircle, contentDescription = "End Room", tint = CinarDanger)
                                }
                            }
                        } else {
                            CinarMetaPill(
                                if (room?.playbackActive == true) CinarStrings.t("يعمل الآن", "Playing")
                                else CinarStrings.t("متوقف مؤقتاً", "Paused"),
                                accent = accentPrimary
                            )
                        }
                    }

                    Slider(
                        value = (localPosMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f),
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
                            thumbColor = CinarBrightGold,
                            activeTrackColor = accentSecondary
                        )
                    )
                }
            }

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
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isMine) accentSecondary.copy(alpha = 0.28f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, if (isMine) accentPrimary.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.08f))
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    Text(
                                        text = msg.senderName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CinarChampagneGold,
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
                        unfocusedBorderColor = accentPrimary.copy(alpha = 0.22f)
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("watch_room_chat_input")
                )
                val sendInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = {
                        val trimmed = chatInput.trim()
                        if (trimmed.isNotBlank()) {
                            onSendMessage(trimmed)
                            chatInput = ""
                        }
                    },
                    interactionSource = sendInteraction,
                    enabled = isActive && chatInput.isNotBlank(),
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accentPrimary),
                    modifier = Modifier
                        .size(48.dp)
                        .cinarPressScale(sendInteraction, 0.90f)
                        .testTag("watch_room_send_button")
                ) {
                    val sendTint = if (accentPrimary.luminance() > 0.48f) Color(0xFF140B02) else Color.White
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send message", tint = sendTint)
                }
            }
        }
    }
}
