package com.example.ui.components

import android.content.Context
import android.media.AudioManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.CinarStrings
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveMuted
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import kotlin.math.log10
import kotlin.math.roundToInt

data class CinarVolumeHudState(
    val fraction: Float = 0.6f,
    val step: Int = 8,
    val maxStep: Int = 15,
    val isMuted: Boolean = false,
    val isVisible: Boolean = false,
    val inPlayer: Boolean = false,
    val pulseSeq: Int = 0
)

@Stable
class CinarVolumeController(context: Context) {
    private val audioManager = context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    private var lastNonZeroStep = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).coerceAtLeast((maxVol * 0.45f).roundToInt().coerceAtLeast(1))

    private val _state = MutableStateFlow(readSystemState(visible = false, inPlayer = false))
    val state: StateFlow<CinarVolumeHudState> = _state.asStateFlow()

    private val _openEqTrigger = MutableStateFlow(0)
    val openEqTrigger: StateFlow<Int> = _openEqTrigger.asStateFlow()

    private fun readSystemState(visible: Boolean, inPlayer: Boolean, pulse: Int = 0): CinarVolumeHudState {
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, maxVol)
        if (current > 0) lastNonZeroStep = current
        val muted = current == 0 || audioManager.isStreamMute(AudioManager.STREAM_MUSIC)
        return CinarVolumeHudState(
            fraction = current.toFloat() / maxVol.toFloat(),
            step = current,
            maxStep = maxVol,
            isMuted = muted,
            isVisible = visible,
            inPlayer = inPlayer,
            pulseSeq = pulse
        )
    }

    fun setPlayerActive(active: Boolean) {
        _state.update { it.copy(inPlayer = active) }
    }

    fun syncFromSystem() {
        _state.update { prev -> readSystemState(visible = prev.isVisible, inPlayer = prev.inPlayer, pulse = prev.pulseSeq) }
    }

    fun adjustByStep(delta: Int) {
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, maxVol)
        val next = (current + delta).coerceIn(0, maxVol)
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, next, 0)
        if (next > 0) lastNonZeroStep = next
        _state.update { prev ->
            CinarVolumeHudState(
                fraction = next.toFloat() / maxVol.toFloat(),
                step = next,
                maxStep = maxVol,
                isMuted = next == 0,
                isVisible = true,
                inPlayer = prev.inPlayer,
                pulseSeq = prev.pulseSeq + 1
            )
        }
    }

    fun setFraction(targetFraction: Float, showHud: Boolean = true) {
        val clamped = targetFraction.coerceIn(0f, 1f)
        val targetStep = (clamped * maxVol).roundToInt().coerceIn(0, maxVol)
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        if (targetStep != current) {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetStep, 0)
        }
        if (targetStep > 0) lastNonZeroStep = targetStep
        _state.update { prev ->
            CinarVolumeHudState(
                fraction = clamped,
                step = targetStep,
                maxStep = maxVol,
                isMuted = clamped <= 0.01f || targetStep == 0,
                isVisible = showHud,
                inPlayer = prev.inPlayer,
                pulseSeq = prev.pulseSeq + 1
            )
        }
    }

    fun toggleMute() {
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, maxVol)
        val target = if (current > 0) {
            lastNonZeroStep = current
            0
        } else {
            lastNonZeroStep.coerceIn(1, maxVol)
        }
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        _state.update { prev ->
            CinarVolumeHudState(
                fraction = target.toFloat() / maxVol.toFloat(),
                step = target,
                maxStep = maxVol,
                isMuted = target == 0,
                isVisible = true,
                inPlayer = prev.inPlayer,
                pulseSeq = prev.pulseSeq + 1
            )
        }
    }

    fun requestOpenEqualizer() {
        _openEqTrigger.update { it + 1 }
        dismissHud()
    }

    fun dismissHud() {
        _state.update { it.copy(isVisible = false) }
    }
}

val LocalCinarVolumeController = staticCompositionLocalOf<CinarVolumeController?> { null }

/**
 * Bespoke Quiet-Luxury Obsidian & Velvet Olive floating Volume Capsule that replaces Android's system volume HUD.
 */
@Composable
fun CinarVolumeHudOverlay(
    controller: CinarVolumeController,
    modifier: Modifier = Modifier
) {
    val state by controller.state.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(state.isVisible, state.pulseSeq) {
        if (state.isVisible) {
            delay(2500)
            controller.dismissHud()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(top = 12.dp, start = 16.dp, end = 16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = state.isVisible,
            enter = fadeIn(tween(170, easing = FastOutSlowInEasing)) +
                slideInVertically(tween(220, easing = FastOutSlowInEasing)) { -it / 2 } +
                scaleIn(tween(200), initialScale = 0.94f),
            exit = fadeOut(tween(190)) +
                slideOutVertically(tween(180)) { -it / 2 } +
                scaleOut(tween(180), targetScale = 0.95f)
        ) {
            CinarVolumeCapsuleCard(
                fraction = state.fraction,
                isMuted = state.isMuted,
                showEqButton = state.inPlayer,
                onAdjustStep = { delta ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    controller.adjustByStep(delta)
                },
                onSeekFraction = { frac ->
                    controller.setFraction(frac, showHud = true)
                },
                onToggleMute = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    controller.toggleMute()
                },
                onOpenEq = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    controller.requestOpenEqualizer()
                }
            )
        }
    }
}

/**
 * Reusable bespoke CINAR Volume Capsule (used both as live overlay & interactive preview inside Academy).
 */
@Composable
fun CinarVolumeCapsuleCard(
    fraction: Float,
    isMuted: Boolean,
    showEqButton: Boolean,
    onAdjustStep: (Int) -> Unit,
    onSeekFraction: (Float) -> Unit,
    onToggleMute: () -> Unit,
    onOpenEq: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clamped = if (isMuted) 0f else fraction.coerceIn(0f, 1f)
    val animFill by animateFloatAsState(
        targetValue = clamped,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
        label = "cinar_vol_fill"
    )
    val percent = (clamped * 100f).roundToInt()
    val mutedLabel = CinarStrings.t("مكتوم", "MUTE")
    val dbText = remember(clamped, isMuted, mutedLabel) {
        if (isMuted || clamped <= 0.01f) {
            mutedLabel
        } else {
            val db = (20.0 * log10(clamped.toDouble())).coerceIn(-36.0, 0.0)
            if (db > -0.2) "0.0 dB" else String.format(Locale.US, "%.1f dB", db)
        }
    }

    val volumeIcon = when {
        isMuted || clamped <= 0.01f -> Icons.AutoMirrored.Rounded.VolumeOff
        clamped < 0.45f -> Icons.AutoMirrored.Rounded.VolumeDown
        else -> Icons.AutoMirrored.Rounded.VolumeUp
    }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color(0xF0080A08),
        border = BorderStroke(
            1.1.dp,
            Brush.linearGradient(
                listOf(
                    CinarOliveSoft.copy(alpha = 0.72f),
                    CinarWarmStone.copy(alpha = 0.34f),
                    CinarOliveMuted.copy(alpha = 0.65f)
                )
            )
        ),
        shadowElevation = 22.dp,
        modifier = modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .testTag("cinar_volume_hud_capsule")
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            CinarOliveSoft.copy(alpha = 0.16f),
                            Color.Transparent
                        )
                    )
                )
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 48dp accessible Mute Toggle Button
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier.testTag("cinar_volume_mute_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isMuted) Color(0xFF281A1A) else Color(0xFF1A2118)
                                )
                                .border(
                                    1.dp,
                                    if (isMuted) Color(0xFFC86D6D).copy(alpha = 0.65f) else CinarOliveSoft.copy(alpha = 0.72f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = volumeIcon,
                                contentDescription = CinarStrings.t("كتم أو تفعيل الصوت", "Mute or unmute"),
                                tint = if (isMuted) Color(0xFFE9A0A0) else CinarPureWhite,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    // Center Brand & Spectrum Readout
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = CinarStrings.t("صوت سينار", "CINAR AUDIO"),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.9.sp,
                                    color = CinarOliveSoft
                                )
                                Text(
                                    text = "• $dbText",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CinarWarmStone
                                )
                            }
                            Text(
                                text = "$percent%",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Black,
                                color = CinarPureWhite
                            )
                        }

                        // Harmonic Audio Spectrum Bars + Interactive Scrubbing Track
                        val barHeights = remember {
                            listOf(0.42f, 0.72f, 0.56f, 0.94f, 0.68f, 1.0f, 0.80f, 0.62f, 0.92f, 0.74f, 0.54f, 0.86f, 0.64f, 0.48f)
                        }
                        val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(26.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF101310))
                                    .border(0.7.dp, CinarPureWhite.copy(alpha = 0.10f), RoundedCornerShape(10.dp))
                                    .pointerInput(isRtl) {
                                        detectTapGestures { offset ->
                                            val raw = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                            onSeekFraction(if (isRtl) 1f - raw else raw)
                                        }
                                    }
                                    .pointerInput(isRtl) {
                                        detectHorizontalDragGestures { change, _ ->
                                            change.consume()
                                            val raw = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                            onSeekFraction(if (isRtl) 1f - raw else raw)
                                        }
                                    }
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                // Track glow fill
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animFill)
                                        .fillMaxHeight()
                                        .align(if (isRtl) Alignment.CenterEnd else Alignment.CenterStart)
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(
                                                    CinarOliveMuted.copy(alpha = 0.24f),
                                                    CinarOliveSoft.copy(alpha = 0.30f)
                                                )
                                            )
                                        )
                                )
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val totalBars = barHeights.size
                                    barHeights.forEachIndexed { i, relH ->
                                        val normIdx = if (isRtl) (totalBars - 1 - i).toFloat() / (totalBars - 1) else i.toFloat() / (totalBars - 1)
                                        val lit = !isMuted && animFill > 0.01f && normIdx <= animFill + 0.03f
                                        val hFrac = if (lit) relH else relH * 0.42f
                                        Box(
                                            modifier = Modifier
                                                .width(3.2.dp)
                                                .fillMaxHeight(hFrac * 0.72f)
                                                .clip(RoundedCornerShape(50))
                                                .background(
                                                    if (lit) {
                                                        Brush.verticalGradient(listOf(CinarPureWhite, CinarOliveSoft))
                                                    } else {
                                                        Brush.verticalGradient(listOf(CinarWarmStone.copy(alpha = 0.26f), CinarWarmStone.copy(alpha = 0.14f)))
                                                    }
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Fine -/+ Step Buttons (48dp touch targets)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onAdjustStep(-1) },
                            modifier = Modifier.testTag("cinar_volume_down_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF161A15))
                                    .border(0.8.dp, CinarPureWhite.copy(alpha = 0.16f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = CinarStrings.t("خفض الصوت", "Volume Down"), tint = CinarPureWhite, modifier = Modifier.size(16.dp))
                            }
                        }
                        IconButton(
                            onClick = { onAdjustStep(1) },
                            modifier = Modifier.testTag("cinar_volume_up_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1C231A))
                                    .border(0.8.dp, CinarOliveSoft.copy(alpha = 0.55f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = CinarStrings.t("رفع الصوت", "Volume Up"), tint = CinarPureWhite, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                // Quick Jump to Graphic Equalizer when inside ExoPlayer
                if (showEqButton) {
                    Surface(
                        onClick = onOpenEq,
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF171D15),
                        border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.52f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("cinar_volume_eq_shortcut")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = CinarChampagneGold, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = CinarStrings.t("ضبط مُعادل الصوت الفاخر (EQ)", "Open Graphic Equalizer (EQ)"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = CinarPureWhite
                            )
                        }
                    }
                }
            }
        }
    }
}
