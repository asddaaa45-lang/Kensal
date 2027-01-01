package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CinarStrings
import com.example.core.LocalIsArabic
import com.example.core.MediaItem
import com.example.core.StreamSource
import com.example.core.displaySubtitle
import com.example.core.displayTitle
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary

/**
 * Shown whenever a user taps Watch on a title that has NO playable direct stream source.
 * Honestly tells the user there is no source instead of playing a wrong/placeholder video,
 * and teaches them step-by-step how to add Stremio / Nuvio addons.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CinarNoSourceSheet(
    item: MediaItem,
    addonsCount: Int,
    externalSources: List<StreamSource> = emptyList(),
    onDismiss: () -> Unit,
    onOpenAddonGuide: () -> Unit,
    onOpenAddonHub: () -> Unit,
    onOpenExternalSource: (StreamSource) -> Unit = {}
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val hasExternal = externalSources.isNotEmpty()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF070807),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Luxury Matte Obsidian Icon Halo
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(accentSecondary.copy(alpha = 0.24f), accentPrimary.copy(alpha = 0.12f), Color.Transparent)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0D100D))
                        .border(1.dp, accentPrimary.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LinkOff,
                        contentDescription = null,
                        tint = CinarChampagneGold,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (hasExternal) {
                        CinarStrings.t("ما في بث مباشر جاهز", "No Direct Stream Available")
                    } else {
                        CinarStrings.t("لا يتوفر تورنت أو مصدر بث حالياً", "No Torrents Found Yet")
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = CinarPureWhite,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (hasExternal) {
                        CinarStrings.t(
                            "تتوفر روابط تورنت مرتّبة بالأسفل لـ «${item.title}» أو يمكنك تعلّم إضافة مصادر أسرع.",
                            "Sorted torrent links are ready below for \"${item.title}\"."
                        )
                    } else {
                        CinarStrings.t(
                            "تعلّم خطوة بخطوة كيف تجلب روابط التورنت (Torrentio / AIOStreams / MediaFusion) لـ «${item.title}».",
                            "Learn step-by-step how to get torrent sources (Torrentio / AIOStreams / MediaFusion) for \"${item.title}\"."
                        )
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = CinarChampagneGold.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 3 Simple Torrent Acquisition Steps Card
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically { it / 4 }
            ) {
                CinarLuxuryGlassCard(
                    shape = RoundedCornerShape(22.dp),
                    accentPrimary = accentPrimary,
                    accentSecondary = accentSecondary,
                    containerColor = Color(0xFF0C0E0C),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = CinarStrings.t("كيف تجيب التورنت في دقيقة واحدة؟", "How to get torrent sources in 1 minute"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CinarChampagneGold
                        )
                        NoSourceStepRow(
                            number = "1",
                            title = CinarStrings.t("اختر مزوّد تورنت موثوق", "Pick a trusted torrent provider"),
                            subtitle = CinarStrings.t("مثل Torrentio أو MediaFusion أو مُجمِّع AIOStreams.", "Such as Torrentio, MediaFusion, or AIOStreams.")
                        )
                        NoSourceStepRow(
                            number = "2",
                            title = CinarStrings.t("انسخ رابط الـ manifest.json", "Copy its manifest.json link"),
                            subtitle = CinarStrings.t("أي رابط إضافة ينتهي بـ manifest.json أو يبدأ بـ stremio://.", "Copy any addon URL ending in manifest.json or stremio://.")
                        )
                        NoSourceStepRow(
                            number = "3",
                            title = CinarStrings.t("فعّله وارجع اضغط تشغيل", "Enable it & press Watch"),
                            subtitle = CinarStrings.t("ستظهر لك ملفات التورنت والجودات (4K / 1080p) مرتّبة تلقائياً.", "Torrents & 4K/1080p streams appear sorted automatically.")
                        )
                    }
                }
            }

            // Optional External / Torrent Sources Shortcut
            if (hasExternal) {
                val firstExt = externalSources.first()
                val isAr = LocalIsArabic.current
                val extInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = { onOpenExternalSource(firstExt) },
                    interactionSource = extInteraction,
                    shape = RoundedCornerShape(18.dp),
                    color = CinarOliveDeep.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.62f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .cinarPressScale(extInteraction, 0.97f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CinarGlowIcon(
                            imageVector = if (firstExt.isTorrent) Icons.Rounded.Hub else Icons.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = CinarPureWhite,
                            iconSize = 19.dp,
                            glowColor = CinarOliveSoft
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                if (firstExt.isTorrent) {
                                    CinarStrings.t("تشغيل P2P مباشر داخل سينار (${externalSources.size})", "In-app P2P Torrent (${externalSources.size})")
                                } else {
                                    CinarStrings.t("تتوفر ${externalSources.size} مصادر تورنت / خارجية مرتّبة", "${externalSources.size} sorted torrent / external source(s)")
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = CinarPureWhite
                            )
                            Text(
                                firstExt.displayTitle(isAr),
                                style = MaterialTheme.typography.labelSmall,
                                color = CinarChampagneGold,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subInfo = firstExt.displaySubtitle(isAr)
                            if (subInfo.isNotBlank()) {
                                Text(
                                    subInfo,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CinarPureWhite.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (firstExt.seeders > 0) {
                            CinarMetaPill("${firstExt.seeders}", accent = CinarOliveSoft, leadingEmoji = "🌱")
                        } else {
                            CinarMetaPill(firstExt.quality, accent = CinarChampagneGold)
                        }
                    }
                }
            }

            // Focused Primary CTA: when no torrents are present, ONLY teach how to get torrents + clean Close
            CinarGradientButton(
                text = CinarStrings.t("علّمني كيف أجيب التورنت", "Teach Me How to Get Torrents"),
                onClick = {
                    onDismiss()
                    onOpenAddonGuide()
                },
                icon = Icons.Rounded.MenuBook,
                modifier = Modifier.fillMaxWidth(),
                tag = "no_source_open_guide_btn"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val closeInteraction = remember { MutableInteractionSource() }
                if (hasExternal) {
                    val hubInteraction = remember { MutableInteractionSource() }
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenAddonHub()
                        },
                        interactionSource = hubInteraction,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .cinarPressScale(hubInteraction, 0.95f)
                            .testTag("no_source_open_hub_btn")
                    ) {
                        Icon(Icons.Rounded.Extension, contentDescription = null, modifier = Modifier.size(18.dp), tint = CinarChampagneGold)
                        Spacer(Modifier.width(6.dp))
                        Text(CinarStrings.t("مركز الإضافات", "Addon Hub"), color = CinarChampagneGold, fontSize = 13.sp, maxLines = 1)
                    }
                }
                OutlinedButton(
                    onClick = onDismiss,
                    interactionSource = closeInteraction,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier
                        .weight(if (hasExternal) 0.75f else 1f)
                        .height(48.dp)
                        .cinarPressScale(closeInteraction, 0.95f)
                ) {
                    Text(CinarStrings.t("إغلاق", "Close"), color = CinarPureWhite, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun NoSourceStepRow(
    number: String,
    title: String,
    subtitle: String
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val numCol = if (accentPrimary.luminance() > 0.48f && accentSecondary.luminance() > 0.48f) {
        Color(0xFF140B02)
    } else {
        Color.White
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(accentSecondary, accentPrimary))),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                color = numCol,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
