package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CinarStrings
import com.example.core.LocalIsArabic
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.CinarWarmStone
import kotlin.math.cos
import kotlin.math.sin

private data class AcademyLessonStep(
    val id: String,
    val emoji: String,
    val title: String,
    val body: String,
    val hintPill: String,
    val skillTagAr: String,
    val skillTagEn: String,
    val icon: ImageVector
)

/**
 * Mandatory Hands-On Interactive CINAR Guide Overlay ("تعليم سينار").
 * - On first-time launch (`isMandatoryFirstRun = true`), skipping & Back button are locked until every interactive lesson is tried and completed!
 * - Replaying later from Settings/Home lets users freely exit if desired while preserving every interactive simulator & completion screen.
 */
@Composable
fun CinarSpotlightOverlay(
    onOpenAddonGuide: () -> Unit,
    onDismiss: () -> Unit,
    isMandatoryFirstRun: Boolean = true,
    featuredPosters: List<GuidePosterSample> = emptyList()
) {
    val isArabic = LocalIsArabic.current
    val haptic = LocalHapticFeedback.current

    val lessons = remember(isArabic) {
        listOf(
            AcademyLessonStep(
                id = "navigate",
                emoji = "🧭",
                title = if (isArabic) "١. كيف تتحرك داخل سينار" else "1. How to Move in CINAR",
                body = if (isArabic) {
                    "اسحب الشاشة يميناً ويساراً أو اضغط التبويبات داخل المربع المضيء للتنقّل بين الرئيسية ومزاجك والبحث ومكتبتك."
                } else {
                    "Swipe horizontally or tap tabs inside the highlighted bar to switch Home, Mood, Search, Library & Settings."
                },
                hintPill = if (isArabic) "التنقّل والسحب" else "Navigation",
                skillTagAr = "التنقّل بين الشاشات",
                skillTagEn = "Smooth Navigation",
                icon = Icons.Rounded.Home
            ),
            AcademyLessonStep(
                id = "scroll_lists",
                emoji = "🎞️",
                title = if (isArabic) "٢. كيف تلف القوائم والصفوف" else "2. How to Flip Movie Lists",
                body = if (isArabic) {
                    "كل صف بوسترات يدور بانسيابية؛ جرّب الآن لف القائمة داخل المربع المضيء يميناً ويساراً بيدك."
                } else {
                    "Every poster carousel scrolls independently. Try flipping through the highlighted row below!"
                },
                hintPill = if (isArabic) "لف البوسترات" else "Carousels",
                skillTagAr = "تصفح القوائم بانسيابية",
                skillTagEn = "Carousel Flipping",
                icon = Icons.Rounded.AutoAwesome
            ),
            AcademyLessonStep(
                id = "enter_movie",
                emoji = "👆",
                title = if (isArabic) "٣. اسم الفيلم وكيف تدخل له" else "3. Movie Title & Entering",
                body = if (isArabic) {
                    "تجد اسم الفيلم وتقييمه داخل المربع المضيء أسفل البوستر. ضغطة واحدة تفتحه كاملاً، وضغطة مطوّلة تحفظه فوراً!"
                } else {
                    "Find the movie title & score right under the poster. Single tap opens full details; hold for instant Quick-Save."
                },
                hintPill = if (isArabic) "دخول • حفظ سريع" else "Tap • Hold",
                skillTagAr = "الدخول والحفظ السريع",
                skillTagEn = "Enter & Quick-Save",
                icon = Icons.Rounded.TouchApp
            ),
            AcademyLessonStep(
                id = "trailers",
                emoji = "🎬",
                title = if (isArabic) "٤. الإعلانات والبث العربي والتورنت" else "4. Trailers & Arabic Torrents",
                body = if (isArabic) {
                    "اضغط زر الإعلان الدائري المضيء للمعاينة، واختر بين بثوث Debrid الفورية أو سيرفرات التورنت المرتبة بأسماء عربية."
                } else {
                    "Tap the pulsing Trailer ring and explore sorted Arabic-named Debrid & high-seeder Torrent streams."
                },
                hintPill = if (isArabic) "إعلان • تورنت مرتب" else "Trailers • Streams",
                skillTagAr = "الإعلانات والبث المرتّب",
                skillTagEn = "Trailers & Streams",
                icon = Icons.Rounded.PlayCircle
            ),
            AcademyLessonStep(
                id = "volume_ai",
                emoji = "✨",
                title = if (isArabic) "٥. صوت سينار الفاخر وذكاء سينار" else "5. Custom Volume & CINAR AI",
                body = if (isArabic) {
                    "جرّب كبسولة الصوت الخاصة بسينار ثم اضغط أيقونة «ذكاء سينار» بأعلى الهيدر — يفتح فوراً بدون حجب المشاهدة."
                } else {
                    "Try CINAR's custom volume capsule, then tap the CINAR AI crest in the top header—always ready without covering playback."
                },
                hintPill = if (isArabic) "الصوت • ذكاء سينار" else "Audio • CINAR AI",
                skillTagAr = "الصوت الخاص وذكاء سينار",
                skillTagEn = "Audio HUD & CINAR AI",
                icon = Icons.Rounded.AutoAwesome
            )
        )
    }

    var index by remember { mutableIntStateOf(0) }
    var showGraduation by remember { mutableStateOf(false) }
    var showUnlockReminder by remember { mutableStateOf(false) }
    val completedLessons = remember { mutableStateListOf<String>() }

    // Block system back press while mandatory first-run academy is active!
    BackHandler(enabled = isMandatoryFirstRun) {
        if (!showGraduation) {
            showUnlockReminder = true
        }
    }

    val currentLesson = lessons[index]
    val isCurrentDone = currentLesson.id in completedLessons
    val canAdvance = !isMandatoryFirstRun || isCurrentDone
    val isLast = index == lessons.lastIndex
    val maxUnlockedIndex = remember(completedLessons.size, lessons) {
        var highest = 0
        for (i in lessons.indices) {
            if (lessons[i].id in completedLessons) highest = (i + 1).coerceAtMost(lessons.lastIndex)
            else break
        }
        highest
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF5040504))
            .clickable(enabled = true, interactionSource = remember { MutableInteractionSource() }, indication = null) {}
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = showGraduation,
            transitionSpec = { (fadeIn(tween(320)) + scaleIn(tween(340), initialScale = 0.94f)) togetherWith fadeOut(tween(180)) },
            label = "academy_stage"
        ) { graduated ->
            if (graduated) {
                AcademyGraduationCard(
                    isArabic = isArabic,
                    lessons = lessons,
                    onSetupAddons = {
                        onDismiss()
                        onOpenAddonGuide()
                    },
                    onFinish = onDismiss
                )
            } else {
                val lessonScrollState = rememberScrollState()
                LaunchedEffect(index) {
                    lessonScrollState.animateScrollTo(0)
                }
                CinarLuxuryGlassCard(
                    shape = RoundedCornerShape(30.dp),
                    accentPrimary = CinarPureWhite,
                    accentSecondary = CinarOliveSoft,
                    containerColor = Color(0xFF080908),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(lessonScrollState)
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Top Guide Header Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CinarMetaPill(
                                text = CinarStrings.t("تعليم سينار • ${index + 1}/${lessons.size}", "CINAR Guide • ${index + 1}/${lessons.size}"),
                                accent = CinarPureWhite
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = currentLesson.hintPill,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CinarChampagneGold,
                                    maxLines = 1
                                )
                                if (!isMandatoryFirstRun) {
                                    IconButton(
                                        onClick = onDismiss,
                                        modifier = Modifier.testTag("academy_replay_close_btn")
                                    ) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = CinarStrings.t("إغلاق", "Close"),
                                            tint = CinarWarmStone,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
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
                            label = "spotlight_lesson"
                        ) { stepIndex ->
                            val lesson = lessons[stepIndex]
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.radialGradient(
                                                    listOf(
                                                        Color(0xFF6E7866).copy(alpha = 0.30f),
                                                        Color(0xFF141614)
                                                    )
                                                )
                                            )
                                            .border(
                                                1.3.dp,
                                                Brush.sweepGradient(listOf(CinarPureWhite.copy(alpha = 0.72f), CinarWarmStone, CinarOliveSoft, CinarPureWhite.copy(alpha = 0.72f))),
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CinarGlowEmoji(emoji = lesson.emoji, sizeSp = 22, glowSizeDp = 38.dp)
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = lesson.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Black,
                                            color = CinarPureWhite
                                        )
                                        Text(
                                            text = lesson.body,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CinarWarmStone,
                                            lineHeight = 18.sp
                                        )
                                    }
                                }

                                // Live Interactive Simulator with Glowing Spotlight Bounding Boxes
                                CinarGuideSimulatorStage(
                                    lessonId = lesson.id,
                                    isArabic = isArabic,
                                    posters = featuredPosters,
                                    onTaskCompleted = { completedId ->
                                        if (completedId !in completedLessons) {
                                            completedLessons.add(completedId)
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                        showUnlockReminder = false
                                    }
                                )
                            }
                        }

                        AnimatedVisibility(visible = showUnlockReminder && !canAdvance) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF141713),
                                border = BorderStroke(0.9.dp, CinarChampagneGold.copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = CinarStrings.t(
                                        "أكمل التجربة التفاعلية داخل المربع المضيء أعلاه لفتح الخطوة التالية.",
                                        "Complete the hands-on action inside the highlighted box above to unlock Next."
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CinarChampagneGold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }

                        // Precision Cinema Ruler Progress Tick Bar
                        CinemaRulerProgressBar(
                            currentStep = index,
                            totalSteps = lessons.size,
                            onSelectStep = { targetStep ->
                                if (!isMandatoryFirstRun || targetStep <= maxUnlockedIndex) {
                                    index = targetStep
                                    showUnlockReminder = false
                                } else {
                                    showUnlockReminder = true
                                }
                            }
                        )

                        // Single Locked-until-Practiced Primary Action (ZERO Skip button during mandatory run!)
                        val primaryInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                if (!canAdvance) {
                                    showUnlockReminder = true
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                } else if (isLast) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    showGraduation = true
                                } else {
                                    index += 1
                                    showUnlockReminder = false
                                }
                            },
                            interactionSource = primaryInteraction,
                            shape = RoundedCornerShape(50),
                            color = if (canAdvance) CinarPureWhite else Color(0xFF191D18),
                            border = BorderStroke(
                                1.dp,
                                if (canAdvance) CinarPureWhite else CinarOliveSoft.copy(alpha = 0.35f)
                            ),
                            shadowElevation = if (canAdvance) 10.dp else 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .cinarPressScale(primaryInteraction, 0.96f)
                                .testTag("academy_primary_next_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Icon(
                                    imageVector = when {
                                        !canAdvance -> Icons.Rounded.Lock
                                        isLast -> Icons.Rounded.EmojiEvents
                                        else -> Icons.AutoMirrored.Rounded.ArrowForward
                                    },
                                    contentDescription = null,
                                    tint = if (canAdvance) Color(0xFF050605) else CinarWarmStone,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = when {
                                        !canAdvance -> CinarStrings.t("جرّب المربع المضيء للمتابعة", "Try the Highlighted Box First")
                                        isLast -> CinarStrings.t("إتمام التعليم والدخول", "Complete Guide & Enter CINAR")
                                        else -> CinarStrings.t("الدرس التالي (${index + 2}/${lessons.size})", "Next Lesson (${index + 2}/${lessons.size})")
                                    },
                                    color = if (canAdvance) Color(0xFF050605) else CinarWarmStone,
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
}

/**
 * Celebratory Quiet-Luxury Graduation Congratulation Screen after completing every interactive Academy lesson.
 */
@Composable
private fun AcademyGraduationCard(
    isArabic: Boolean,
    lessons: List<AcademyLessonStep>,
    onSetupAddons: () -> Unit,
    onFinish: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        // Static Ambient Obsidian + Olive/Gold Celebration Constellation (zero continuous redraw overhead)
        Canvas(modifier = Modifier.matchParentSize()) {
            val count = 14
            for (i in 0 until count) {
                val angle = (i.toFloat() / count) * (Math.PI * 2.0)
                val radiusX = size.width * (0.30f + (i % 3) * 0.10f)
                val radiusY = size.height * (0.28f + (i % 4) * 0.07f)
                val x = size.width / 2f + (cos(angle) * radiusX).toFloat()
                val y = size.height / 2f + (sin(angle) * radiusY).toFloat()
                val c = when (i % 3) {
                    0 -> CinarOliveSoft
                    1 -> CinarChampagneGold
                    else -> CinarPureWhite
                }
                drawCircle(
                    color = c.copy(alpha = 0.28f),
                    radius = (2.4f + (i % 3) * 1.1f).dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }

        CinarLuxuryGlassCard(
            shape = RoundedCornerShape(30.dp),
            accentPrimary = CinarChampagneGold,
            accentSecondary = CinarOliveSoft,
            containerColor = Color(0xFF080A08),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("academy_graduation_card")
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    CinarOliveSoft.copy(alpha = 0.38f),
                                    Color(0xFF141813)
                                )
                            )
                        )
                        .border(
                            1.8.dp,
                            Brush.sweepGradient(listOf(CinarChampagneGold, CinarOliveSoft, CinarPureWhite, CinarChampagneGold)),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = CinarChampagneGold,
                        modifier = Modifier.size(44.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CinarMetaPill(CinarStrings.t("أتممت تعليم سينار", "CINAR Guide Completed"), accent = CinarSuccess)
                    Text(
                        text = CinarStrings.t("تهانينا! أتممت التعليم بنجاح", "Congratulations! Guide Completed"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = CinarPureWhite,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = CinarStrings.t(
                            "أصبحت الآن خبيراً في التنقّل، لف القوائم، الدخول للأفلام، تشغيل الإعلانات والبثوث العربية، والتحكم بصوت سينار وذكائه.",
                            "You've mastered navigating, carousels, opening movies, Arabic streams, CINAR's custom audio HUD, and CINAR AI."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CinarWarmStone,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )
                }

                // Mastered Skills Checklist Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF131712),
                    border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.38f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        lessons.forEach { step ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CinarSuccess, modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (isArabic) step.skillTagAr else step.skillTagEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CinarPureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                CinarGradientButton(
                    text = CinarStrings.t("ابدأ رحلتك في سينار الآن", "Enter CINAR Now"),
                    icon = Icons.Rounded.PlayArrow,
                    onClick = onFinish,
                    modifier = Modifier.fillMaxWidth(),
                    tag = "academy_graduate_enter_btn"
                )

                Surface(
                    onClick = onSetupAddons,
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF151914),
                    border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("academy_graduate_addons_btn")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Icon(Icons.Rounded.Extension, contentDescription = null, tint = CinarChampagneGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = CinarStrings.t("إعداد إضافات البث والترجمة الآن", "Setup Streaming Addons Now"),
                            style = MaterialTheme.typography.labelLarge,
                            color = CinarChampagneGold,
                            fontWeight = FontWeight.Bold
                        )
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
    val targetFraction = if (totalSteps <= 1) 1f else (currentStep + 1).toFloat() / totalSteps.toFloat()
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction.coerceIn(0.08f, 1f),
        animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMediumLow),
        label = "luxury_capsule_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Sleek Matte Obsidian Segmented Capsule Track + Glowing Pill Indicator
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF141814))
                    .border(
                        width = 0.8.dp,
                        color = CinarOliveSoft.copy(alpha = 0.28f),
                        shape = RoundedCornerShape(50)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFraction)
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                colors = if (isRtl) {
                                    listOf(CinarChampagneGold, CinarOliveSoft, CinarOliveDeep)
                                } else {
                                    listOf(CinarOliveDeep, CinarOliveSoft, CinarChampagneGold)
                                }
                            )
                        )
                )
            }

            // Tap-accessible discrete luxury pill step dots overlaid evenly
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(totalSteps) { stepIdx ->
                    val isActive = stepIdx == currentStep
                    val isPassed = stepIdx < currentStep
                    val pillW by animateDpAsState(
                        targetValue = if (isActive) 22.dp else 7.dp,
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium),
                        label = "step_dot_w"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelectStep(stepIdx) },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(pillW)
                                .height(if (isActive) 7.dp else 5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    when {
                                        isActive -> CinarPureWhite
                                        isPassed -> CinarChampagneGold.copy(alpha = 0.78f)
                                        else -> Color.White.copy(alpha = 0.24f)
                                    }
                                )
                                .then(
                                    if (isActive) {
                                        Modifier.border(
                                            1.dp,
                                            CinarOliveSoft.copy(alpha = 0.85f),
                                            RoundedCornerShape(50)
                                        )
                                    } else Modifier
                                )
                        )
                    }
                }
            }
        }
    }
}
