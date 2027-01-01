package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CinarStrings
import com.example.core.MediaItem
import com.example.core.formatTimeMs
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone

@Composable
fun CinarMiniPlayerBar(
    item: MediaItem,
    episodeLabel: String?,
    positionMs: Long,
    durationMs: Long,
    onExpand: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = remember(positionMs, durationMs) {
        if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
    }
    val interaction = remember { MutableInteractionSource() }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xF50B0E0A),
        shadowElevation = 18.dp,
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(
                    CinarOliveSoft.copy(alpha = 0.58f),
                    CinarChampagneGold.copy(alpha = 0.34f),
                    CinarPureWhite.copy(alpha = 0.14f)
                )
            )
        ),
        modifier = modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .cinarPressScale(interaction, 0.985f)
            .clickable(interactionSource = interaction, indication = null, onClick = onExpand)
            .testTag("floating_mini_player_bar")
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CinarArtworkImage(
                    item = item,
                    preferBackdrop = true,
                    contentDescription = item.title,
                    modifier = Modifier
                        .size(width = 58.dp, height = 38.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black,
                        color = CinarPureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val metaText = buildList {
                        episodeLabel?.takeIf { it.isNotBlank() }?.let { add(it) }
                        if (durationMs > 0L) add("${formatTimeMs(positionMs)} / ${formatTimeMs(durationMs)}")
                        else add(CinarStrings.t("مصغّر • اضغط للاستكمال", "Minimized • Tap to resume"))
                    }.joinToString(" • ")
                    Text(
                        text = metaText,
                        fontSize = 10.5.sp,
                        color = CinarWarmStone,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    onClick = onExpand,
                    shape = CircleShape,
                    color = CinarPureWhite,
                    modifier = Modifier
                        .size(48.dp)
                        .padding(6.dp)
                        .testTag("mini_player_resume_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = CinarStrings.t("استكمال المشاهدة", "Resume Playback"),
                            tint = Color(0xFF060806),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onExpand,
                    modifier = Modifier.testTag("mini_player_expand_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInFull,
                        contentDescription = CinarStrings.t("تكبير المشغل", "Expand Player"),
                        tint = CinarOliveSoft,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("mini_player_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = CinarStrings.t("إغلاق المشغل المصغّر", "Close Mini Player"),
                        tint = CinarWarmStone,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            // Hairline Progress Bar along bottom edge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(Color.White.copy(alpha = 0.08f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(2.5.dp)
                        .background(Brush.horizontalGradient(listOf(CinarOliveSoft, CinarChampagneGold)))
                )
            }
        }
    }
}
