package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.core.CinarStrings
import com.example.core.MediaItem
import com.example.core.formatTimeMs
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarPosterCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.cinarIsolateHorizontalScroll
import com.example.ui.components.cinarPressScale
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

// ---- Pure testable helpers ----

fun formatPlayerEndTimeLabel(
    durationMs: Long,
    displayedPositionMs: Long,
    showRemaining: Boolean
): String {
    if (durationMs <= 1000L) return "--:--"
    return if (showRemaining) {
        val rem = (durationMs - displayedPositionMs).coerceAtLeast(0L)
        "-${formatTimeMs(rem)}"
    } else {
        formatTimeMs(durationMs)
    }
}

fun playerProgressFraction(partMs: Long, durationMs: Long): Float {
    if (durationMs <= 1000L) return 0f
    return (partMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
}

fun timeOfDayGreeting(hourOfDay: Int, profileName: String, isArabic: Boolean): String {
    val cleanName = profileName.trim().ifBlank { if (isArabic) "عاشق السينما" else "Cinephile" }
    val h = hourOfDay.coerceIn(0, 23)
    return if (isArabic) {
        when (h) {
            in 5..11 -> "صباح السينما يا $cleanName"
            in 12..16 -> "ظهيرة ممتعة يا $cleanName"
            in 17..21 -> "أمسية هادئة يا $cleanName"
            else -> "سهرة ليلية يا $cleanName"
        }
    } else {
        when (h) {
            in 5..11 -> "Cinema morning, $cleanName"
            in 12..16 -> "Good afternoon, $cleanName"
            in 17..21 -> "Calm evening, $cleanName"
            else -> "Late night session, $cleanName"
        }
    }
}

fun pickBecauseYouWatchedRecommendations(
    recentMediaId: String?,
    pool: List<MediaItem>,
    limit: Int = 10
): Pair<MediaItem?, List<MediaItem>> {
    if (recentMediaId.isNullOrBlank() || pool.isEmpty()) return null to emptyList()
    val anchor = pool.firstOrNull { it.id == recentMediaId } ?: return null to emptyList()
    val anchorGenres = anchor.genres.map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()
    if (anchorGenres.isEmpty()) return anchor to emptyList()

    val recs = pool
        .asSequence()
        .filter { it.id != anchor.id }
        .map { candidate ->
            val overlap = candidate.genres.count { it.trim().lowercase() in anchorGenres }
            val sameTypeBonus = if (candidate.type == anchor.type) 1 else 0
            Triple(candidate, overlap, overlap * 10 + sameTypeBonus * 3 + candidate.rating)
        }
        .filter { (_, overlap, _) -> overlap > 0 }
        .sortedByDescending { (_, _, score) -> score }
        .take(limit)
        .map { it.first }
        .toList()
    return anchor to recs
}

fun buildMovieComparisonPrompt(titleA: String, titleB: String, isArabic: Boolean): String {
    val a = titleA.trim()
    val b = titleB.trim()
    return if (isArabic) {
        "قارن بين «$a» و«$b» مقارنة سريعة وذكية من ناحية القصة، الإيقاع، الأجواء البصرية، لمن يناسب كل عمل، وأيهما أبدأ به الليلة؟"
    } else {
        "Compare \"$a\" vs \"$b\" concisely: story strength, pacing, visual atmosphere, who each fits best, and which one should I watch tonight?"
    }
}

// ---- Shareable Styled Movie Card (Canvas PNG + FileProvider) ----

fun shareStyledMovieCard(context: Context, item: MediaItem, isArabic: Boolean) {
    val chooserLabel = if (isArabic) "مشاركة بطاقة ${item.title}" else "Share ${item.title} card"
    val fallbackText = buildString {
        append(item.title)
        if (item.year > 0) append(" (${item.year})")
        if (item.rating > 0.0) append(" • ★ ${String.format(Locale.US, "%.1f", item.rating)}")
        if (item.genres.isNotEmpty()) append("\n${item.genres.take(3).joinToString(" · ")}")
        if (item.synopsis.isNotBlank()) append("\n\n${item.synopsis.take(220)}")
        append("\n\nCINAR")
    }
    try {
        val width = 1080
        val height = 1350
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(0xFF0A0D0A.toInt(), 0xFF131912.toInt(), 0xFF050605.toInt()),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = 0x88B8C0AA.toInt()
        }
        canvas.drawRoundRect(RectF(48f, 48f, width - 48f, height - 48f), 42f, 42f, framePaint)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFE5C98B.toInt()
            textSize = 40f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.25f
        }
        canvas.drawText("CINAR", 96f, 148f, brandPaint)

        val ratingText = buildString {
            if (item.rating > 0.0) append("★ ${String.format(Locale.US, "%.1f", item.rating)}")
            if (item.year > 0) {
                if (isNotEmpty()) append("   •   ")
                append(item.year)
            }
        }
        if (ratingText.isNotBlank()) {
            val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x33D4AF37 }
            canvas.drawRoundRect(RectF(96f, 220f, 440f, 294f), 37f, 37f, pillPaint)
            val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFF6F3EB.toInt()
                textSize = 34f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(ratingText, 128f, 268f, metaPaint)
        }

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 78f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val titleLayout = StaticLayout.Builder.obtain(
            item.title, 0, item.title.length, titlePaint, width - 192
        ).setAlignment(Layout.Alignment.ALIGN_NORMAL).setMaxLines(3).build()
        canvas.save()
        canvas.translate(96f, 360f)
        titleLayout.draw(canvas)
        canvas.restore()

        val afterTitleY = 390f + titleLayout.height
        val genreText = item.genres.take(4).joinToString("  •  ")
        if (genreText.isNotBlank()) {
            val gPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFB8C0AA.toInt()
                textSize = 36f
            }
            canvas.drawText(genreText, 96f, afterTitleY + 46f, gPaint)
        }

        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x44FFFFFF
            strokeWidth = 2f
        }
        canvas.drawLine(96f, afterTitleY + 96f, width - 96f, afterTitleY + 96f, dividerPaint)

        val overview = item.synopsis.ifBlank {
            if (isArabic) "اكتشف هذا العمل المميز على سينار." else "Discover this standout title on CINAR."
        }
        val ovPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xDDDAD6CE.toInt()
            textSize = 40f
        }
        val ovLayout = StaticLayout.Builder.obtain(
            overview, 0, overview.length, ovPaint, width - 192
        ).setAlignment(Layout.Alignment.ALIGN_NORMAL).setMaxLines(8).setLineSpacing(12f, 1f).build()
        canvas.save()
        canvas.translate(96f, afterTitleY + 148f)
        ovLayout.draw(canvas)
        canvas.restore()

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x99B8C0AA.toInt()
            textSize = 30f
        }
        canvas.drawText(
            if (isArabic) "سينار • السينما الهادئة" else "CINAR • QUIET CINEMA",
            96f,
            height - 104f,
            footerPaint
        )

        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val safeName = item.id.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(32).ifBlank { "movie" }
        val outFile = File(dir, "cinar_${safeName}.png")
        FileOutputStream(outFile).use { stream ->
            bmp.compress(Bitmap.CompressFormat.PNG, 92, stream)
        }
        bmp.recycle()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, fallbackText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, chooserLabel))
    } catch (_: Exception) {
        val textIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, fallbackText)
        }
        runCatching { context.startActivity(Intent.createChooser(textIntent, chooserLabel)) }
    }
}

// ---- Reusable Phase E Composables ----

@Composable
fun CinarHomeGreetingStrip(
    greeting: String,
    onPickSurprise: () -> Unit,
    modifier: Modifier = Modifier
) {
    val inter = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = CinarChampagneGold,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = greeting,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = CinarPureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Surface(
            onClick = onPickSurprise,
            interactionSource = inter,
            shape = RoundedCornerShape(50),
            color = CinarOliveDeep.copy(alpha = 0.52f),
            border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.45f)),
            modifier = Modifier
                .height(48.dp)
                .cinarPressScale(inter, 0.94f)
                .testTag("home_surprise_me_pill")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 14.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = null,
                    tint = CinarPureWhite,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = CinarStrings.t("فاجئني", "Surprise"),
                    color = CinarPureWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
fun CinarBecauseYouWatchedRow(
    anchor: MediaItem,
    items: List<MediaItem>,
    onItemClick: (MediaItem) -> Unit,
    onItemLongClick: (MediaItem) -> Unit
) {
    if (items.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
            title = CinarStrings.t("لأنك شاهدت ${anchor.title}", "Because you watched ${anchor.title}")
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.cinarIsolateHorizontalScroll()
        ) {
            items(items, key = { "byw_${it.id}" }) { item ->
                CinarPosterCard(
                    item = item,
                    onClick = { onItemClick(item) },
                    onLongClick = { onItemLongClick(item) }
                )
            }
        }
    }
}

@Composable
fun CinarAiCompareCard(
    onCompare: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var firstTitle by remember { mutableStateOf("") }
    var secondTitle by remember { mutableStateOf("") }
    val canSubmit = firstTitle.trim().isNotEmpty() && secondTitle.trim().isNotEmpty()

    CinarLuxuryGlassCard(
        shape = RoundedCornerShape(22.dp),
        containerColor = Color(0xFF0E120E),
        accentPrimary = CinarOliveSoft,
        accentSecondary = CinarChampagneGold,
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai_compare_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CompareArrows,
                    contentDescription = null,
                    tint = CinarChampagneGold,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = CinarStrings.t("مقارنة فورية بين عملين", "Instant Title Comparison"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = CinarPureWhite
                )
            }
            Text(
                text = CinarStrings.t(
                    "أدخل اسم فيلمين أو مسلسلين وسأقارن بينهما من حيث القصة والأجواء وأيهما أنسب لسهرتك.",
                    "Enter two movies or shows to compare story, vibe, and which fits tonight best."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = CinarWarmStone
            )
            OutlinedTextField(
                value = firstTitle,
                onValueChange = { firstTitle = it },
                label = { Text(CinarStrings.t("العمل الأول", "First title")) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CinarOliveSoft,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                    focusedTextColor = CinarPureWhite,
                    unfocusedTextColor = CinarPureWhite
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_compare_input_a")
            )
            OutlinedTextField(
                value = secondTitle,
                onValueChange = { secondTitle = it },
                label = { Text(CinarStrings.t("العمل الثاني", "Second title")) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CinarOliveSoft,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                    focusedTextColor = CinarPureWhite,
                    unfocusedTextColor = CinarPureWhite
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_compare_input_b")
            )
            Button(
                onClick = { onCompare(firstTitle.trim(), secondTitle.trim()) },
                enabled = canSubmit,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CinarPureWhite,
                    contentColor = Color(0xFF070907),
                    disabledContainerColor = Color(0xFF232723),
                    disabledContentColor = CinarWarmStone
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("ai_compare_submit_btn")
            ) {
                Text(
                    text = CinarStrings.t("قارن الآن", "Compare Now"),
                    fontWeight = FontWeight.Black
                )
            }
            Spacer(Modifier.height(2.dp))
        }
    }
}
