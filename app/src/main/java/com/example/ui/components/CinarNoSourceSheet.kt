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
import com.example.core.MediaItem
import com.example.core.StreamSource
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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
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
            // Luxury Icon Halo
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(accentSecondary.copy(alpha = 0.28f), accentPrimary.copy(alpha = 0.14f), Color.Transparent)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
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
                    text = CinarStrings.t("ما في مصدر متاح حالياً", "No Stream Source Available"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = CinarStrings.t(
                        "لم نجد رابط تشغيل مباشر لـ «${item.title}»" +
                            if (addonsCount == 0) " لأنك لم تُضف أي إضافة بث بعد." else " في الإضافات المفعّلة حالياً.",
                        "No playable stream was found for \"${item.title}\"."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CinarChampagneGold.copy(alpha = 0.86f),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 3 Simple Steps Guide Card
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically { it / 4 }
            ) {
                CinarLuxuryGlassCard(
                    shape = RoundedCornerShape(22.dp),
                    accentPrimary = accentPrimary,
                    accentSecondary = accentSecondary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = CinarStrings.t("كيف تضيف مصادر مشاهدة في دقيقة؟", "How to add streaming sources in 1 minute"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CinarChampagneGold
                        )
                        NoSourceStepRow(
                            number = "1",
                            title = CinarStrings.t("افتح أكاديمية الإضافات", "Open Addon Guide"),
                            subtitle = CinarStrings.t("تعلّم فكرة manifest.json و AIOStreams و Debrid بسهولة.", "Learn manifest.json, AIOStreams & Debrid simply.")
                        )
                        NoSourceStepRow(
                            number = "2",
                            title = CinarStrings.t("انسخ رابط إضافة Stremio أو Nuvio", "Copy a Stremio or Nuvio addon link"),
                            subtitle = CinarStrings.t("الصق الرابط الذي ينتهي بـ manifest.json في مركز الإضافات.", "Paste any manifest.json URL into Addon Hub.")
                        )
                        NoSourceStepRow(
                            number = "3",
                            title = CinarStrings.t("ارجع واضغط تشغيل", "Come back & press Watch"),
                            subtitle = CinarStrings.t("ستظهر لك كل الجودات المتاحة (4K / 1080p) تلقائياً.", "All available streams (4K / 1080p) appear automatically.")
                        )
                    }
                }
            }

            // Optional External / Torrent Sources Shortcut
            if (externalSources.isNotEmpty()) {
                val extInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = { onOpenExternalSource(externalSources.first()) },
                    interactionSource = extInteraction,
                    shape = RoundedCornerShape(16.dp),
                    color = CinarOliveDeep.copy(alpha = 0.62f),
                    border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .cinarPressScale(extInteraction, 0.97f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = CinarOliveSoft, modifier = Modifier.size(18.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                CinarStrings.t("تتوفر ${externalSources.size} مصادر خارجية / تورنت", "${externalSources.size} external/torrent source(s) found"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                externalSources.first().name,
                                style = MaterialTheme.typography.labelSmall,
                                color = CinarChampagneGold.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Primary Actions
            CinarGradientButton(
                text = CinarStrings.t("علّمني كيف أضيف إضافة", "Teach Me How to Add"),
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
                val hubInteraction = remember { MutableInteractionSource() }
                val closeInteraction = remember { MutableInteractionSource() }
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
                OutlinedButton(
                    onClick = onDismiss,
                    interactionSource = closeInteraction,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier
                        .weight(0.75f)
                        .height(48.dp)
                        .cinarPressScale(closeInteraction, 0.95f)
                ) {
                    Text(CinarStrings.t("إغلاق", "Close"), color = MaterialTheme.colorScheme.onBackground, fontSize = 13.sp)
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
