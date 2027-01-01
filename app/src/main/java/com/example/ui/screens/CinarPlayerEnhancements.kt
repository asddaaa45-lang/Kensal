package com.example.ui.screens

import android.content.Context
import android.media.AudioManager
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HdrOn
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.SurroundSound
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CinarStrings
import com.example.core.StreamSource
import com.example.ui.components.CinarGlowEmoji
import com.example.ui.components.CinarMetaPill
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.CinarWarmStone

enum class StreamSourceTier(
    val labelAr: String,
    val labelEn: String,
    val accent: Color
) {
    DIRECT_FREE("مباشر مجاني", "Direct Free", CinarSuccess),
    TORRENT_P2P_FREE("تورنت P2P مجاني", "Free P2P", CinarOliveSoft),
    DEBRID_CLOUD("سحابي Debrid", "Debrid Cloud", CinarChampagneGold)
}

fun StreamSource.sourceTier(): StreamSourceTier = when {
    isDebridCached -> StreamSourceTier.DEBRID_CLOUD
    isTorrent -> StreamSourceTier.TORRENT_P2P_FREE
    else -> StreamSourceTier.DIRECT_FREE
}

fun checkSpatialAudioAvailable(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
    return runCatching {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val sp = am?.spatializer ?: return@runCatching false
        sp.isAvailable && sp.isEnabled
    }.getOrDefault(false)
}

@Composable
fun HdrCinemaVignetteOverlay(
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to Color.Transparent,
                        0.78f to Color.Transparent,
                        1.0f to Color(0x360C0904)
                    )
                )
            )
    )
}

@Composable
fun PlayerHdrCinemaIndicatorPill(
    hdrActive: Boolean,
    cinemaAudioActive: Boolean,
    spatialReady: Boolean
) {
    if (!hdrActive && !cinemaAudioActive) return
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (hdrActive) {
            Surface(
                shape = RoundedCornerShape(50),
                color = CinarChampagneGold.copy(alpha = 0.16f),
                border = BorderStroke(0.8.dp, CinarChampagneGold.copy(alpha = 0.58f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.HdrOn, null, tint = CinarChampagneGold, modifier = Modifier.size(13.dp))
                    Text(
                        text = "HDR",
                        color = CinarChampagneGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
        if (cinemaAudioActive) {
            Surface(
                shape = RoundedCornerShape(50),
                color = CinarOliveSoft.copy(alpha = 0.16f),
                border = BorderStroke(0.8.dp, CinarOliveSoft.copy(alpha = 0.56f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.SurroundSound, null, tint = CinarOliveSoft, modifier = Modifier.size(12.dp))
                    Text(
                        text = if (spatialReady) "Spatial" else CinarStrings.t("سينمائي", "Cinema"),
                        color = CinarPureWhite,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerMoreToolsSheet(
    visible: Boolean,
    loopPointA: Long?,
    loopPointB: Long?,
    watchTimerMinutes: Int,
    showStatsHud: Boolean,
    hdrCinemaMode: Boolean,
    cinemaAudioMode: Boolean,
    spatialAudioAvailable: Boolean,
    canEnterPip: Boolean,
    onDismiss: () -> Unit,
    onToggleLoopAB: () -> Unit,
    onAddBookmark: () -> Unit,
    onOpenTimer: () -> Unit,
    onToggleStats: () -> Unit,
    onEnterPip: () -> Unit,
    onToggleHdrCinema: () -> Unit,
    onToggleCinemaAudio: () -> Unit,
    onOpenEqStudio: () -> Unit
) {
    if (!visible) return
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF070807)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CinarGlowEmoji(emoji = "🎬", sizeSp = 20, glowSizeDp = 32.dp, tint = CinarPureWhite)
                    Column {
                        Text(
                            text = CinarStrings.t("أدوات السينما المتقدمة", "Cinema Pro Tools"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = CinarPureWhite
                        )
                        Text(
                            text = CinarStrings.t("تحكم بالصورة HDR، الصوت المكاني، التكرار، والمؤقت", "HDR tone, Spatial audio, A-B loop & utilities"),
                            style = MaterialTheme.typography.labelSmall,
                            color = CinarWarmStone,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (spatialAudioAvailable) {
                    CinarMetaPill("3D Spatial", accent = CinarOliveSoft)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlayerToolTile(
                    icon = Icons.Rounded.HdrOn,
                    title = CinarStrings.t("سينما HDR", "HDR Cinema"),
                    subtitle = if (hdrCinemaMode) CinarStrings.t("مفعّل", "Active") else CinarStrings.t("عادي", "Standard"),
                    active = hdrCinemaMode,
                    accent = CinarChampagneGold,
                    onClick = onToggleHdrCinema,
                    modifier = Modifier.weight(1f).testTag("player_tool_hdr")
                )
                PlayerToolTile(
                    icon = Icons.Rounded.SurroundSound,
                    title = CinarStrings.t("صوت سينمائي", "Cinema Audio"),
                    subtitle = if (cinemaAudioMode) {
                        if (spatialAudioAvailable) "Spatial + Bass" else "DSP + Bass"
                    } else {
                        CinarStrings.t("افتراضي", "Default")
                    },
                    active = cinemaAudioMode,
                    accent = CinarOliveSoft,
                    onClick = onToggleCinemaAudio,
                    modifier = Modifier.weight(1f).testTag("player_tool_cinema_audio")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlayerToolTile(
                    icon = Icons.Rounded.Loop,
                    title = "A-B",
                    subtitle = when {
                        loopPointA != null && loopPointB != null -> CinarStrings.t("نشط", "Looping")
                        loopPointA != null -> CinarStrings.t("نقطة A", "Point A")
                        else -> CinarStrings.t("إعادة مقطع", "Loop")
                    },
                    active = loopPointA != null,
                    accent = CinarOliveSoft,
                    onClick = {
                        onToggleLoopAB()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                PlayerToolTile(
                    icon = Icons.Rounded.BookmarkAdd,
                    title = CinarStrings.t("حفظ مشهد", "Bookmark"),
                    subtitle = CinarStrings.t("إضافة علامة", "Save moment"),
                    active = false,
                    accent = CinarChampagneGold,
                    onClick = {
                        onAddBookmark()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                PlayerToolTile(
                    icon = Icons.Rounded.Timer,
                    title = CinarStrings.t("مؤقت النوم", "Sleep Timer"),
                    subtitle = if (watchTimerMinutes > 0) "${watchTimerMinutes}m" else CinarStrings.t("إيقاف", "Off"),
                    active = watchTimerMinutes > 0,
                    accent = CinarOliveSoft,
                    onClick = {
                        onDismiss()
                        onOpenTimer()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlayerToolTile(
                    icon = Icons.Rounded.GraphicEq,
                    title = CinarStrings.t("المعادل اليدوي", "Equalizer"),
                    subtitle = CinarStrings.t("5 نطاقات DSP", "5-Band DSP"),
                    active = false,
                    accent = CinarOliveSoft,
                    onClick = {
                        onDismiss()
                        onOpenEqStudio()
                    },
                    modifier = Modifier.weight(1f)
                )
                PlayerToolTile(
                    icon = Icons.Rounded.Info,
                    title = CinarStrings.t("إحصائيات البث", "Stream Stats"),
                    subtitle = if (showStatsHud) CinarStrings.t("ظاهر", "Shown") else CinarStrings.t("مخفي", "Hidden"),
                    active = showStatsHud,
                    accent = CinarChampagneGold,
                    onClick = {
                        onToggleStats()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                if (canEnterPip) {
                    PlayerToolTile(
                        icon = Icons.Rounded.PictureInPictureAlt,
                        title = CinarStrings.t("صورة بصورة", "PiP Mode"),
                        subtitle = CinarStrings.t("نافذة عائمة", "Floating"),
                        active = false,
                        accent = CinarPureWhite,
                        onClick = {
                            onDismiss()
                            onEnterPip()
                        },
                        modifier = Modifier.weight(1f).testTag("player_pip_button")
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun PlayerToolTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (active) accent.copy(alpha = 0.16f) else Color(0xFF121512),
        border = BorderStroke(1.dp, if (active) accent.copy(alpha = 0.72f) else CinarWarmStone.copy(alpha = 0.22f)),
        modifier = modifier.height(78.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (active) accent.copy(alpha = 0.24f) else CinarOliveDeep.copy(alpha = 0.45f))
                    .border(0.75.dp, if (active) accent else Color.White.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = if (active) accent else CinarPureWhite, modifier = Modifier.size(16.dp))
            }
            Column {
                Text(
                    text = title,
                    color = CinarPureWhite,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = if (active) accent else CinarWarmStone,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
