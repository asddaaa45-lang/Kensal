package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.CinarStrings
import com.example.core.LocalIsArabic
import com.example.core.StreamSource
import com.example.core.displaySubtitle
import com.example.core.displayTitle
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone

/**
 * Matte Obsidian & Olive disclosure dialog shown to the visitor BEFORE activating direct BitTorrent P2P streaming.
 */
@Composable
fun CinarP2pConsentDialog(
    source: StreamSource,
    mediaTitle: String,
    onConfirm: (rememberForSession: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val isArabic = LocalIsArabic.current
    var rememberChoice by remember { mutableStateOf(true) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            CinarLuxuryGlassCard(
                shape = RoundedCornerShape(28.dp),
                accentPrimary = CinarOliveSoft,
                accentSecondary = CinarChampagneGold,
                containerColor = Color(0xFF070907),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("p2p_consent_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(CinarOliveSoft.copy(alpha = 0.28f), Color(0xFF101410))
                                )
                            )
                            .border(1.2.dp, CinarOliveSoft.copy(alpha = 0.58f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Hub,
                            contentDescription = null,
                            tint = CinarChampagneGold,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CinarMetaPill(
                            text = CinarStrings.t("تنبيه التورنت المباشر • P2P", "Direct P2P Notice"),
                            accent = CinarChampagneGold
                        )
                        Text(
                            text = CinarStrings.t("سيتم تفعيل بث التورنت P2P الآن", "Enable P2P Torrent Streaming?"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = CinarPureWhite,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = CinarStrings.t(
                                "أنت على وشك تشغيل «$mediaTitle» عبر محرك التورنت المباشر (BitTorrent P2P / DHT). سيتصل جهازك بالأقران لتنزيل أجزاء الفيديو مؤقتاً في الكاش.",
                                "You are about to stream \"$mediaTitle\" via direct BitTorrent P2P (DHT/PEX). Your device will connect to peers and buffer video pieces temporarily in cache."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = CinarWarmStone,
                            textAlign = TextAlign.Center,
                            lineHeight = 19.sp
                        )
                    }

                    // Active Source Summary Box
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF0E120E),
                        border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.36f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = source.displayTitle(isArabic),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = CinarPureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val sub = source.displaySubtitle(isArabic)
                            if (sub.isNotBlank()) {
                                Text(
                                    text = sub,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CinarWarmStone,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                CinarMetaPill(source.quality, accent = CinarPureWhite, onArtwork = true)
                                if (source.seeders > 0) {
                                    CinarMetaPill("${source.seeders} متصل", accent = CinarOliveSoft, onArtwork = true, leadingEmoji = "🌱")
                                }
                                if (source.sizeLabel.isNotBlank()) {
                                    CinarMetaPill(source.sizeLabel, accent = CinarChampagneGold, onArtwork = true)
                                }
                            }
                        }
                    }

                    // Wi-Fi Advisory Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF101510))
                            .border(0.8.dp, CinarOliveSoft.copy(alpha = 0.24f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Wifi,
                            contentDescription = null,
                            tint = CinarOliveSoft,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = CinarStrings.t(
                                "يُفضّل Wi-Fi لتوفير البيانات، أو ربط Real-Debrid / TorBox من الإعدادات للبث السحابي الفوري.",
                                "Wi-Fi is recommended for P2P, or connect Real-Debrid / TorBox in Settings for instant cloud streaming."
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = CinarPureWhite.copy(alpha = 0.88f),
                            lineHeight = 16.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Remember Choice for Session Row (>= 48dp touch target)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { rememberChoice = !rememberChoice }
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (rememberChoice) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = CinarStrings.t("تفعيل P2P دائماً لجميع الأفلام والمسلسلات", "Remember permanent P2P activation"),
                            tint = if (rememberChoice) CinarOliveSoft else CinarWarmStone,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = CinarStrings.t(
                                "تفعيل P2P دائماً لجميع الأفلام والمسلسلات (مرة واحدة فقط)",
                                "Enable P2P permanently for all movies & series (one-time)"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = CinarPureWhite,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Actions
                    CinarGradientButton(
                        text = CinarStrings.t("موافق، تفعيل P2P والتشغيل", "Allow P2P & Stream"),
                        icon = Icons.Rounded.PlayArrow,
                        onClick = { onConfirm(rememberChoice) },
                        modifier = Modifier.fillMaxWidth(),
                        tag = "p2p_consent_confirm_btn"
                    )

                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("p2p_consent_cancel_btn")
                    ) {
                        Text(
                            text = CinarStrings.t("إلغاء", "Cancel"),
                            color = CinarWarmStone,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
