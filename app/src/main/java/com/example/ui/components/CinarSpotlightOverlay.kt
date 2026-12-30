package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.TouchApp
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CinarStrings
import com.example.ui.theme.CinarCrimson
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarRoyalYellow

private data class SpotlightTip(
    val emoji: String,
    val title: String,
    val body: String,
    val icon: ImageVector
)

/**
 * Monochrome Noir Interactive Feature Spotlight Overlay (replayable anytime from Settings).
 */
@Composable
fun CinarSpotlightOverlay(
    onOpenAddonGuide: () -> Unit,
    onDismiss: () -> Unit
) {
    val tips = remember {
        listOf(
            SpotlightTip(
                emoji = "🎬",
                title = "واجهة سينار بالأبيض والأسود",
                body = "تصفح الأفلام والمسلسلات والأنمي بتصميم مريح للعين مع إضاءة قرمزية وصفراء ملكية لطيفة على الأيقونات والنجوم فقط.",
                icon = Icons.Rounded.Home
            ),
            SpotlightTip(
                emoji = "👆",
                title = "طوّل الضغط لأوامر فورية",
                body = "اضغط مطوّلاً على أي بوستر لفتح البطاقة السريعة: تشغيل مباشر، إضافة للمفضلة، قائمة المشاهدة، أو التفاصيل الكاملة.",
                icon = Icons.Rounded.TouchApp
            ),
            SpotlightTip(
                emoji = "⭐",
                title = "تقييماتك من ١ إلى ١٠ وقوائمك",
                body = "في صفحة أي عمل قيّم الفيلم بنفسك من ١ إلى ١٠، اكتب ملاحظتك الخاصة، وصنّف أعمالك داخل قوائم المكتبة.",
                icon = Icons.Rounded.Favorite
            ),
            SpotlightTip(
                emoji = "⚙️",
                title = "لوحة إعدادات متكاملة",
                body = "من الإعدادات بدّل بين التبويبات، عدّل استدارة البوسترات، شغّل توهج الأيقونات، وغيّر الخط العربي كما تحب.",
                icon = Icons.Rounded.Palette
            ),
            SpotlightTip(
                emoji = "📸",
                title = "ملفك الشخصي بصور حقيقية",
                body = "افتح البروفايلات في أي وقت لتغيير صورتك بصور حقيقية لممثلين أو شخصيات أنمي أو ألعاب أو من ألبوم جهازك.",
                icon = Icons.Rounded.Groups
            ),
            SpotlightTip(
                emoji = "🎞️",
                title = "المشغل والترجمة المزدوجة",
                body = "إيماءات سطوع وصوت، إصلاح الترقيم العربي، مزامنة فورية للترجمة، ودعم المشغل الخارجي (VLC / Just Player).",
                icon = Icons.Rounded.PlayCircle
            ),
            SpotlightTip(
                emoji = "🔌",
                title = "باقي خطوة واحدة: مصادر المشاهدة",
                body = "يدعم سينار جميع إضافات Stremio و AIOStreams كاملة. افتح دليل المصادر لإضافة رابط manifest.json في دقيقة واحدة.",
                icon = Icons.Rounded.Extension
            )
        )
    }

    var index by remember { mutableIntStateOf(0) }
    val tip = tips[index]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEE000000))
            .clickable(enabled = true) {}
            .padding(24.dp)
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        CinarLuxuryGlassCard(
            shape = RoundedCornerShape(32.dp),
            accentPrimary = CinarPureWhite,
            accentSecondary = CinarCrimson,
            containerColor = Color(0xFF0A0A0E),
            modifier = Modifier
                .fillMaxWidth()
                .cinarShimmerSweep(alpha = 0.05f, durationMillis = 4400)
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
                    CinarMetaPill("جولة سينار • ${index + 1}/${tips.size}", accent = CinarPureWhite)
                    val skipInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = onDismiss,
                        interactionSource = skipInteraction,
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier
                            .height(48.dp)
                            .cinarPressScale(skipInteraction, 0.94f)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                            Text(
                                text = CinarStrings.t("تخطي", "Skip"),
                                color = CinarPureWhite,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                AnimatedContent(
                    targetState = tip,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "spotlight_tip"
                ) { current ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(86.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF14141A))
                                .border(
                                    1.8.dp,
                                    Brush.sweepGradient(listOf(CinarPureWhite, CinarRoyalYellow, CinarCrimson, CinarPureWhite)),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            CinarGlowEmoji(emoji = current.emoji, sizeSp = 32, glowSizeDp = 56.dp)
                        }

                        Text(
                            text = current.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = CinarPureWhite,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = current.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFB6B6C2),
                            textAlign = TextAlign.Center,
                            lineHeight = 23.sp
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    tips.indices.forEach { i ->
                        val dotWidth by animateDpAsState(
                            targetValue = if (i == index) 24.dp else 7.dp,
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                            label = "spot_dot_$i"
                        )
                        Box(
                            modifier = Modifier
                                .size(width = dotWidth, height = 7.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (i == index) CinarPureWhite else Color.White.copy(alpha = 0.22f))
                                .clickable { index = i }
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                if (index == tips.lastIndex) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        CinarGradientButton(
                            text = CinarStrings.t("تعلّم كيف أضيف مصدر مشاهدة", "Learn How to Add Sources"),
                            icon = Icons.Rounded.AutoAwesome,
                            onClick = {
                                onDismiss()
                                onOpenAddonGuide()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        val startInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = onDismiss,
                            interactionSource = startInteraction,
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF15151B),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .cinarPressScale(startInteraction, 0.96f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(CinarStrings.t("ابدأ التصفح الآن", "Start Browsing Now"), color = CinarPureWhite, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    CinarGradientButton(
                        text = CinarStrings.t("التالي", "Next"),
                        icon = null,
                        onClick = { index += 1 },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
