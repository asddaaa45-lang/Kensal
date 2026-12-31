package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CinarStrings
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveMuted
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone

private data class SpotlightTip(
    val emoji: String,
    val title: String,
    val body: String,
    val hintPill: String,
    val icon: ImageVector
)

/**
 * Quiet-Luxury Obsidian Interactive Feature Spotlight Overlay (replayable anytime from Settings).
 * Features a precision cinema ruler tick bar and warm-ivory pill actions.
 */
@Composable
fun CinarSpotlightOverlay(
    onOpenAddonGuide: () -> Unit,
    onDismiss: () -> Unit
) {
    val tips = listOf(
        SpotlightTip(
            emoji = "🎬",
            title = CinarStrings.t("تصفّح فائق السرعة", "Effortless Discovery"),
            body = CinarStrings.t("ترشيح جديد في كل فتحة. اضغط شوفه للتشغيل أو احفظه لقائمتك بلمسة.", "Fresh picks every launch. Tap Watch to play or save to your library in one touch."),
            hintPill = CinarStrings.t("شوفه • عشوائي • حفظ", "Watch • Roulette • Save"),
            icon = Icons.Rounded.Home
        ),
        SpotlightTip(
            emoji = "👆",
            title = CinarStrings.t("ضغطة مطوّلة للأوامر", "Long-Press Quick Actions"),
            body = CinarStrings.t("طوّل الضغط على أي بوستر للتشغيل الفوري أو الإضافة للمفضلة بسرعة.", "Press and hold any poster for instant playback or quick watchlist actions."),
            hintPill = CinarStrings.t("بطاقة سريعة", "Quick Menu"),
            icon = Icons.Rounded.TouchApp
        ),
        SpotlightTip(
            emoji = "🎨",
            title = CinarStrings.t("ذوقك في الخط والبوستر", "Your Typography & Style"),
            body = CinarStrings.t("اختر خطك العربي وشكل البوستر والتقييمات الظاهرة من الإعدادات.", "Customize Arabic fonts, poster frames, and visible ratings from Settings."),
            hintPill = CinarStrings.t("استوديو المظهر", "Appearance Studio"),
            icon = Icons.Rounded.Palette
        ),
        SpotlightTip(
            emoji = "🎞️",
            title = CinarStrings.t("مشغل مدمج وترجمة فورية", "Pro Player & Live Subtitles"),
            body = CinarStrings.t("ExoPlayer بإيماءات السطوع والصوت + OpenSubtitles v3 مفعّلة جاهزة.", "ExoPlayer with brightness & volume gestures plus built-in OpenSubtitles v3."),
            hintPill = "ExoPlayer • OpenSubtitles",
            icon = Icons.Rounded.PlayCircle
        ),
        SpotlightTip(
            emoji = "🔌",
            title = CinarStrings.t("باقي إضافتك", "Connect Your Addon"),
            body = CinarStrings.t("أضف رابط إضافتك في نصف دقيقة لتعمل الأفلام والمسلسلات مباشرة.", "Paste your addon URL in 30 seconds to unlock streams directly."),
            hintPill = "Stremio • AIOStreams",
            icon = Icons.Rounded.Extension
        )
    )

    var index by remember { mutableIntStateOf(0) }
    val tip = tips[index]
    val isLast = index == tips.lastIndex

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF0040504))
            .clickable(enabled = true) {}
            .padding(horizontal = 22.dp, vertical = 20.dp)
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        CinarLuxuryGlassCard(
            shape = RoundedCornerShape(30.dp),
            accentPrimary = CinarPureWhite,
            accentSecondary = CinarOliveSoft,
            containerColor = Color(0xFF0B0C0B),
            modifier = Modifier
                .fillMaxWidth()
                .cinarShimmerSweep(alpha = 0.04f, durationMillis = 4600)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CinarMetaPill(CinarStrings.t("دليل سينار • ${index + 1}/${tips.size}", "CINAR Guide • ${index + 1}/${tips.size}"), accent = CinarPureWhite)
                    Text(
                        text = tip.hintPill,
                        style = MaterialTheme.typography.labelSmall,
                        color = CinarChampagneGold,
                        maxLines = 1
                    )
                }

                val isRtlSpotlight = LocalLayoutDirection.current == LayoutDirection.Rtl
                AnimatedContent(
                    targetState = index,
                    transitionSpec = {
                        val forward = targetState >= initialState
                        val dir = if (isRtlSpotlight) (if (forward) -1 else 1) else (if (forward) 1 else -1)
                        (fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                            slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { (it * 0.14f * dir).toInt() } +
                            scaleIn(tween(240), initialScale = 0.96f)) togetherWith
                            (fadeOut(tween(150)) + slideOutHorizontally(tween(170)) { (-it * 0.10f * dir).toInt() })
                    },
                    label = "spotlight_tip"
                ) { stepIndex ->
                    val current = tips[stepIndex]
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            Color(0xFF6E7866).copy(alpha = 0.28f),
                                            Color(0xFF141614)
                                        )
                                    )
                                )
                                .border(
                                    1.4.dp,
                                    Brush.sweepGradient(listOf(CinarPureWhite.copy(alpha = 0.72f), Color(0xFF9E9A8F), Color(0xFF6E7866), CinarPureWhite.copy(alpha = 0.72f))),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            CinarGlowEmoji(emoji = current.emoji, sizeSp = 28, glowSizeDp = 50.dp)
                        }

                        Text(
                            text = current.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = CinarPureWhite,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = current.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFB8B4AA),
                            textAlign = TextAlign.Center,
                            lineHeight = 23.sp
                        )
                    }
                }

                // Precision Cinema Ruler Progress Tick Bar
                CinemaRulerProgressBar(
                    currentStep = index,
                    totalSteps = tips.size,
                    onSelectStep = { index = it }
                )

                Spacer(Modifier.height(2.dp))

                // Twin Luxury Pill Action Row ("خلاص" / "اللي بعده" or "بعدين" / "علّمني")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val dismissInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = onDismiss,
                        interactionSource = dismissInteraction,
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF161816),
                        border = BorderStroke(1.dp, CinarPureWhite.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .weight(0.95f)
                            .height(50.dp)
                            .cinarPressScale(dismissInteraction, 0.95f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isLast) CinarStrings.t("بعدين", "Later") else CinarStrings.t("خلاص", "Skip"),
                                color = CinarPureWhite,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    val primaryInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = {
                            if (isLast) {
                                onDismiss()
                                onOpenAddonGuide()
                            } else {
                                index += 1
                            }
                        },
                        interactionSource = primaryInteraction,
                        shape = RoundedCornerShape(50),
                        color = CinarPureWhite,
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .weight(1.25f)
                            .height(50.dp)
                            .cinarPressScale(primaryInteraction, 0.95f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Icon(
                                imageVector = if (isLast) Icons.Rounded.PlayArrow else Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = Color(0xFF050605),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isLast) CinarStrings.t("علّمني", "Teach me") else CinarStrings.t("اللي بعده", "Next"),
                                color = Color(0xFF050605),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CinemaRulerProgressBar(
    currentStep: Int,
    totalSteps: Int,
    onSelectStep: (Int) -> Unit
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val targetFraction = if (totalSteps <= 1) 0f else currentStep.toFloat() / (totalSteps - 1).toFloat()
    val animatedFraction by animateFloatAsState(
        targetValue = if (isRtl) 1f - targetFraction else targetFraction,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        label = "ruler_knob"
    )
    val knobAccent = Color(0xFF6E7866) // Faded olive indicator paired with Warm Ivory ring

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val trackY = 14.dp.toPx()
                val left = 8.dp.toPx()
                val right = size.width - 8.dp.toPx()
                val span = (right - left).coerceAtLeast(1f)

                // Hairline ruler rail
                drawLine(
                    color = CinarPureWhite.copy(alpha = 0.24f),
                    start = Offset(left, trackY),
                    end = Offset(right, trackY),
                    strokeWidth = 1.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Ruler ticks (2 ticks per step segment)
                val tickCount = ((totalSteps - 1) * 2).coerceAtLeast(6)
                for (i in 0..tickCount) {
                    val x = left + span * (i.toFloat() / tickCount.toFloat())
                    val isMajor = i % 2 == 0
                    val tickBottom = trackY + if (isMajor) 14.dp.toPx() else 8.dp.toPx()
                    drawLine(
                        color = CinarPureWhite.copy(alpha = if (isMajor) 0.34f else 0.16f),
                        start = Offset(x, trackY),
                        end = Offset(x, tickBottom),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Active dot indicator
                val knobX = left + span * animatedFraction
                drawCircle(
                    color = Color(0xFF0B0C0B),
                    radius = 9.dp.toPx(),
                    center = Offset(knobX, trackY)
                )
                drawCircle(
                    color = CinarPureWhite,
                    radius = 7.5.dp.toPx(),
                    center = Offset(knobX, trackY)
                )
                drawCircle(
                    color = knobAccent,
                    radius = 5.5.dp.toPx(),
                    center = Offset(knobX, trackY)
                )
            }
            // Accessible tap targets along the ruler
            Row(modifier = Modifier.fillMaxSize()) {
                repeat(totalSteps) { stepIdx ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelectStep(stepIdx) }
                    )
                }
            }
        }
    }
}
