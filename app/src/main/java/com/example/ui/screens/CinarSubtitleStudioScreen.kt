package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CinarStrings
import com.example.core.SubtitleStyleSettings
import com.example.core.SubtitleTrack
import com.example.data.local.SubtitleSyncEntity
import com.example.data.repository.SubtitleDiagnosticReport
import com.example.data.repository.SubtitleEngine
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.cinarPressScale
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.CinarWarmStone
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.ui.theme.resolveSubtitleFontFamily

fun formatSrtTimestamp(ms: Long): String {
    val safe = ms.coerceAtLeast(0L)
    val hours = safe / 3_600_000L
    val mins = (safe % 3_600_000L) / 60_000L
    val secs = (safe % 60_000L) / 1000L
    val millis = safe % 1000L
    return String.format(java.util.Locale.US, "%02d:%02d:%02d,%03d", hours, mins, secs, millis)
}

fun shiftCueTimestampPreview(baseMs: Long, offsetMs: Long): Pair<String, String> {
    return formatSrtTimestamp(baseMs) to formatSrtTimestamp((baseMs + offsetMs).coerceAtLeast(0L))
}

@Composable
fun CinarSubtitleStudioScreen(
    settings: SubtitleStyleSettings,
    activeTrack: SubtitleTrack?,
    report: SubtitleDiagnosticReport?,
    syncProfiles: List<SubtitleSyncEntity>,
    onBack: () -> Unit,
    onLoadFileUri: (Uri, String) -> Unit,
    onUpdateSettings: ((SubtitleStyleSettings) -> SubtitleStyleSettings) -> Unit,
    onOffsetChange: (Long, Boolean) -> Unit,
    onEditCueLine: (Int, String) -> Unit,
    onConvertFormat: (String) -> String,
    onAskSubtitleAi: (String) -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val previewEngine = remember { SubtitleEngine() }
    var convertedPreview by remember { mutableStateOf("") }
    var editingCueIndex by remember { mutableStateOf<Int?>(null) }
    var editingCueText by remember { mutableStateOf("") }
    var pendingSaveContent by remember { mutableStateOf("") }
    var exportStatus by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            var displayName = "external.srt"
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) displayName = cursor.getString(idx)
            }
            onLoadFileUri(uri, displayName)
        }
    }

    val savedSubtitleMsg = CinarStrings.t("تم حفظ ملف الترجمة بنجاح!", "Subtitle file saved!")
    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri ->
        if (uri != null && pendingSaveContent.isNotBlank()) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(pendingSaveContent.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                exportStatus = savedSubtitleMsg
            }.onFailure { err ->
                exportStatus = err.localizedMessage ?: "Save failed"
            }
        }
    }

    BackHandler(onBack = onBack)

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassCircleIconButton(Icons.AutoMirrored.Rounded.ArrowBack, CinarStrings.t("رجوع", "Back"), onBack)
                    Column {
                        Text(
                            CinarStrings.t("استوديو الترجمة سينار", "CINAR Subtitle Studio"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = CinarPureWhite
                        )
                        Text(
                            CinarStrings.t("SRT / VTT / ASS / SSA • مزامنة ذكية دون تعويض مزدوج", "Independent engine • Single-stage timing sync"),
                            style = MaterialTheme.typography.labelSmall,
                            color = CinarWarmStone
                        )
                    }
                }
            }

            // Live Cinema Frame Preview (Primary + Dual Secondary Subtitle)
            item {
                val sampleRaw = activeTrack?.cues?.firstOrNull()?.text
                    ?: CinarStrings.t("[موسيقى] هل أنت مستعد لهذه الليلة؟", "Live CINAR Subtitle Preview.")
                val formattedPreview = previewEngine.formatCueText(
                    rawText = sampleRaw,
                    fixArabicPunctuation = settings.fixArabicPunctuation,
                    stripSoundDescriptions = settings.stripSoundDescriptions
                )
                val secondaryPreview = CinarStrings.t(
                    "Ready for tonight's premiere?",
                    "هل أنت مستعد لعرض الليلة؟"
                )
                val subFont = resolveSubtitleFontFamily(settings.fontPreset)
                CinarLuxuryGlassCard(
                    shape = RoundedCornerShape(24.dp),
                    accentPrimary = CinarOliveSoft,
                    accentSecondary = CinarWarmStone,
                    containerColor = Color(0xFF070907),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .padding(horizontal = 16.dp)
                        .testTag("subtitle_live_preview")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        CinarOliveDeep.copy(alpha = 0.48f),
                                        Color(0xFF090B09),
                                        Color(0xFF040504)
                                    )
                                )
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CinarMetaPill(
                                CinarStrings.t("معاينة حية 16:9", "LIVE 16:9"),
                                accent = CinarChampagneGold
                            )
                            CinarMetaPill(
                                settings.fontPreset,
                                accent = CinarOliveSoft
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(
                                    bottom = (10f + (settings.bottomMarginDp.coerceIn(12f, 88f) - 12f) * 0.55f).dp,
                                    start = if (settings.safeAreaEnabled) 22.dp else 8.dp,
                                    end = if (settings.safeAreaEnabled) 22.dp else 8.dp
                                )
                        ) {
                            if (settings.dualSubEnabled) {
                                Surface(
                                    color = Color.Black.copy(alpha = (settings.backgroundColorAlpha * 0.78f).coerceIn(0f, 0.9f)),
                                    shape = RoundedCornerShape(9.dp),
                                    border = BorderStroke(0.6.dp, CinarWarmStone.copy(alpha = 0.28f))
                                ) {
                                    Text(
                                        text = secondaryPreview,
                                        color = CinarChampagneGold,
                                        fontFamily = subFont,
                                        fontSize = (settings.fontSizeSp * 0.76f).coerceIn(10f, 20f).sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Surface(
                                color = Color.Black.copy(alpha = settings.backgroundColorAlpha),
                                shape = RoundedCornerShape(10.dp),
                                border = if (settings.outlineStrength > 0.2f) {
                                    BorderStroke(0.8.dp, Color.White.copy(alpha = settings.outlineStrength * 0.35f))
                                } else null
                            ) {
                                Text(
                                    text = formattedPreview,
                                    color = Color(settings.textColorHex),
                                    fontFamily = subFont,
                                    fontSize = settings.fontSizeSp.sp,
                                    lineHeight = (settings.fontSizeSp * settings.lineSpacingMultiplier).sp,
                                    textAlign = TextAlign.Center,
                                    fontWeight = if (settings.boldWeight) FontWeight.ExtraBold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // One-Tap Cinema Subtitle Presets
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = CinarStrings.t("قوالب سينما جاهزة", "One-Tap Cinema Presets"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = CinarChampagneGold
                    )
                    val presetOptions = listOf(
                        Triple("calm", CinarStrings.t("سينما هادئة", "Quiet Cinema"), { s: SubtitleStyleSettings ->
                            s.copy(fontPreset = "ElMessiri", fontSizeSp = 19f, backgroundColorAlpha = 0.45f, textColorHex = 0xFFECEAE3, boldWeight = false, dualSubEnabled = false, outlineStrength = 0.45f, safeAreaEnabled = true)
                        }),
                        Triple("night", CinarStrings.t("تباين ليلي", "Night Contrast"), { s: SubtitleStyleSettings ->
                            s.copy(fontPreset = "Cairo", fontSizeSp = 21f, backgroundColorAlpha = 0.80f, textColorHex = 0xFFFFFFFF, boldWeight = true, dualSubEnabled = false, outlineStrength = 0.70f, safeAreaEnabled = true)
                        }),
                        Triple("classic", CinarStrings.t("عربي كلاسيكي", "Classic Arabic"), { s: SubtitleStyleSettings ->
                            s.copy(fontPreset = "Amiri", fontSizeSp = 22f, backgroundColorAlpha = 0.35f, textColorHex = 0xFFF3CA52, boldWeight = false, dualSubEnabled = false, outlineStrength = 0.55f, fixArabicPunctuation = true)
                        }),
                        Triple("dual", CinarStrings.t("مزدوجة دراسية", "Dual Study"), { s: SubtitleStyleSettings ->
                            s.copy(fontPreset = "Tajawal", fontSizeSp = 18f, backgroundColorAlpha = 0.62f, textColorHex = 0xFFECEAE3, boldWeight = true, dualSubEnabled = true, outlineStrength = 0.40f, safeAreaEnabled = true)
                        })
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(presetOptions, key = { it.first }) { (id, label, transform) ->
                            val inter = remember { MutableInteractionSource() }
                            Surface(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onUpdateSettings(transform)
                                },
                                interactionSource = inter,
                                shape = RoundedCornerShape(50),
                                color = CinarOliveDeep.copy(alpha = 0.62f),
                                border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.48f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .cinarPressScale(inter, 0.94f)
                                    .testTag("subtitle_preset_$id")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                    Text(
                                        text = label,
                                        color = CinarPureWhite,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Load External File & Quality Report
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        CinarGradientButton(
                            text = CinarStrings.t("تحميل ملف ترجمة", "Load Subtitle File"),
                            icon = Icons.Rounded.FileOpen,
                            onClick = { picker.launch(arrayOf("*/*")) },
                            modifier = Modifier.weight(1f)
                        )
                        val aiInteraction = remember { MutableInteractionSource() }
                        OutlinedButton(
                            onClick = {
                                onAskSubtitleAi("Analyze subtitle sync report: ${report?.summary ?: "No file loaded"}, current offset=${settings.offsetMs}ms")
                            },
                            interactionSource = aiInteraction,
                            border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .height(50.dp)
                                .cinarPressScale(aiInteraction, 0.95f)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CinarPureWhite)
                            Spacer(Modifier.width(4.dp))
                            Text(CinarStrings.t("إصلاح ذكي", "AI Fix"), color = CinarPureWhite)
                        }
                    }
                    report?.let { r ->
                        CinarLuxuryGlassCard(shape = RoundedCornerShape(18.dp), accentPrimary = CinarOliveSoft, accentSecondary = CinarWarmStone, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CinarMetaPill(CinarStrings.t("الصيغة: ${r.formatDetected}", "Format: ${r.formatDetected}"), accent = CinarOliveSoft)
                                    CinarMetaPill(CinarStrings.t("اللغة: ${r.languageDetected}", "Lang: ${r.languageDetected}"), accent = CinarWarmStone)
                                    CinarMetaPill(CinarStrings.t("الجودة: ${r.qualityScore}%", "Quality: ${r.qualityScore}%"), accent = CinarSuccess)
                                }
                                Text(r.summary, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    CinarStrings.t(
                                        "البصمة: ${activeTrack?.fingerprint ?: "مدمج"}",
                                        "Fingerprint: ${activeTrack?.fingerprint ?: "builtin"}"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Styling & Timing Controls
            item {
                CinarLuxuryGlassCard(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(CinarStrings.t("التخصيص والمزامنة", "Style & Timing Controls"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${CinarStrings.t("حجم الخط", "Font Size")}: ${settings.fontSizeSp.toInt()}sp")
                        Slider(
                            value = settings.fontSizeSp,
                            onValueChange = { sz -> onUpdateSettings { it.copy(fontSizeSp = sz) } },
                            valueRange = 12f..32f
                        )
                        Text("${CinarStrings.t("شفافية الخلفية", "Background Opacity")}: ${(settings.backgroundColorAlpha * 100).toInt()}%")
                        Slider(
                            value = settings.backgroundColorAlpha,
                            onValueChange = { a -> onUpdateSettings { it.copy(backgroundColorAlpha = a) } },
                            valueRange = 0f..0.95f
                        )
                        Text(
                            "${CinarStrings.t("الموقع العمودي", "Vertical Position")}: ${settings.bottomMarginDp.toInt()}dp",
                            color = CinarWarmStone
                        )
                        Slider(
                            value = settings.bottomMarginDp.coerceIn(12f, 88f),
                            onValueChange = { m -> onUpdateSettings { it.copy(bottomMarginDp = m) } },
                            valueRange = 12f..88f
                        )
                        Text(
                            "${CinarStrings.t("تباعد الأسطر", "Line Spacing")}: ${String.format("%.2f", settings.lineSpacingMultiplier)}×",
                            color = CinarWarmStone
                        )
                        Slider(
                            value = settings.lineSpacingMultiplier.coerceIn(1.0f, 1.8f),
                            onValueChange = { sp -> onUpdateSettings { it.copy(lineSpacingMultiplier = sp) } },
                            valueRange = 1.0f..1.8f
                        )
                        Text(
                            "${CinarStrings.t("قوة الإطار والوضوح", "Outline Contrast")}: ${(settings.outlineStrength * 100).toInt()}%",
                            color = CinarWarmStone
                        )
                        Slider(
                            value = settings.outlineStrength.coerceIn(0f, 1f),
                            onValueChange = { o -> onUpdateSettings { it.copy(outlineStrength = o) } },
                            valueRange = 0f..1f
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                0xFFECEAE3 to CinarStrings.t("عاجي دافئ", "Warm Ivory"),
                                0xFFFFFFFF to CinarStrings.t("أبيض نقي", "Pure White"),
                                0xFFF3CA52 to CinarStrings.t("ذهبي", "Royal Gold"),
                                0xFFDAD6CC to CinarStrings.t("حجر ناعم", "Stone")
                            ).forEach { (hex, name) ->
                                val chosen = settings.textColorHex == hex
                                val interaction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = { onUpdateSettings { it.copy(textColorHex = hex) } },
                                    interactionSource = interaction,
                                    shape = RoundedCornerShape(50),
                                    color = Color(hex),
                                    border = if (chosen) BorderStroke(2.2.dp, CinarOliveSoft) else BorderStroke(0.6.dp, Color.White.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .weight(1f)
                                        .cinarPressScale(interaction, 0.94f)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                        Text(name, color = Color(0xFF0A0B0A), fontWeight = FontWeight.ExtraBold, fontSize = 10.sp, maxLines = 1)
                                    }
                                }
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val baseCueMs = activeTrack?.cues?.firstOrNull()?.startMs ?: 72_400L
                            val (fromTs, toTs) = shiftCueTimestampPreview(baseCueMs, settings.offsetMs)
                            val sign = if (settings.offsetMs > 0L) "+" else ""
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    CinarStrings.t("مزامنة التوقيت الحية", "Live Sync Timing"),
                                    fontWeight = FontWeight.Bold,
                                    color = CinarChampagneGold
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = CinarOliveDeep.copy(alpha = 0.65f),
                                    border = BorderStroke(0.8.dp, CinarOliveSoft.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = "${sign}${settings.offsetMs} ms",
                                        color = CinarPureWhite,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF101410),
                                border = BorderStroke(0.8.dp, CinarChampagneGold.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                androidx.compose.runtime.CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(fromTs, color = CinarWarmStone, fontSize = 11.5.sp, softWrap = false, maxLines = 1)
                                        Text("→", color = CinarOliveSoft, fontWeight = FontWeight.Bold)
                                        Text(toTs, color = CinarChampagneGold, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, softWrap = false, maxLines = 1)
                                    }
                                }
                            }
                            Slider(
                                value = settings.offsetMs.toFloat().coerceIn(-5000f, 5000f),
                                onValueChange = { raw ->
                                    val snapped = ((raw / 50f).toInt() * 50).toLong()
                                    onOffsetChange(snapped, true)
                                },
                                valueRange = -5000f..5000f,
                                modifier = Modifier.testTag("subtitle_live_sync_slider")
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item { OutlinedButton(onClick = { onOffsetChange(-1000L, false) }, modifier = Modifier.height(48.dp)) { Text("-1s", color = CinarPureWhite, softWrap = false) } }
                                item { OutlinedButton(onClick = { onOffsetChange(-500L, false) }, modifier = Modifier.height(48.dp)) { Text("-0.5s", color = CinarPureWhite, softWrap = false) } }
                                item { OutlinedButton(onClick = { onOffsetChange(-100L, false) }, modifier = Modifier.height(48.dp)) { Text("-0.1s", color = CinarPureWhite, softWrap = false) } }
                                item { OutlinedButton(onClick = { onOffsetChange(0L, true) }, modifier = Modifier.height(48.dp)) { Text(CinarStrings.t("تصفير", "0"), color = CinarChampagneGold, softWrap = false) } }
                                item { OutlinedButton(onClick = { onOffsetChange(100L, false) }, modifier = Modifier.height(48.dp)) { Text("+0.1s", color = CinarPureWhite, softWrap = false) } }
                                item { OutlinedButton(onClick = { onOffsetChange(500L, false) }, modifier = Modifier.height(48.dp)) { Text("+0.5s", color = CinarPureWhite, softWrap = false) } }
                                item { OutlinedButton(onClick = { onOffsetChange(1000L, false) }, modifier = Modifier.height(48.dp)) { Text("+1s", color = CinarPureWhite, softWrap = false) } }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(CinarStrings.t("المنطقة الآمنة للشاشة (Safe Area)", "Subtitle Safe Area"))
                            Switch(checked = settings.safeAreaEnabled, onCheckedChange = { v -> onUpdateSettings { it.copy(safeAreaEnabled = v) } })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(CinarStrings.t("ترجمة مزدوجة (Dual Subtitle)", "Dual Subtitle Mode"))
                            Switch(checked = settings.dualSubEnabled, onCheckedChange = { v -> onUpdateSettings { it.copy(dualSubEnabled = v) } })
                        }
                        Text(CinarStrings.t("خط الترجمة العربي", "Arabic Subtitle Font"), style = MaterialTheme.typography.labelLarge)
                        val fontPresets = listOf(
                            "Alexandria" to CinarStrings.t("ألكسندريا", "Alexandria"),
                            "ElMessiri" to CinarStrings.t("المسيري", "El Messiri"),
                            "IBMPlex" to CinarStrings.t("آي بي إم", "IBM Plex"),
                            "Cairo" to CinarStrings.t("كايرو", "Cairo"),
                            "Tajawal" to CinarStrings.t("تجوال", "Tajawal"),
                            "Almarai" to CinarStrings.t("المراعي", "Almarai"),
                            "Amiri" to CinarStrings.t("أميري", "Amiri")
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            items(fontPresets, key = { it.first }) { (preset, label) ->
                                val selected = settings.fontPreset.equals(preset, true)
                                val fontInteraction = remember { MutableInteractionSource() }
                                val bg by animateColorAsState(
                                    if (selected) CinarOliveDeep else Color.White.copy(alpha = 0.06f),
                                    tween(220),
                                    label = "sub_font_bg"
                                )
                                Surface(
                                    onClick = { onUpdateSettings { it.copy(fontPreset = preset) } },
                                    interactionSource = fontInteraction,
                                    shape = RoundedCornerShape(50),
                                    color = bg,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) CinarOliveSoft else Color.White.copy(alpha = 0.14f)
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .cinarPressScale(fontInteraction, 0.94f)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                        Text(
                                            label,
                                            color = if (selected) CinarPureWhite else CinarWarmStone,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 11.5.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                        Text("${CinarStrings.t("تباعد الأسطر", "Line Spacing")}: ${String.format("%.2f", settings.lineSpacingMultiplier)}x")
                        Slider(
                            value = settings.lineSpacingMultiplier,
                            onValueChange = { spVal -> onUpdateSettings { it.copy(lineSpacingMultiplier = spVal) } },
                            valueRange = 1.0f..1.8f
                        )
                        Text("${CinarStrings.t("قوة الحد الخارجي", "Outline Strength")}: ${(settings.outlineStrength * 100).toInt()}%")
                        Slider(
                            value = settings.outlineStrength,
                            onValueChange = { o -> onUpdateSettings { it.copy(outlineStrength = o) } },
                            valueRange = 0f..1f
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(CinarStrings.t("إصلاح علامات الترقيم العربية RTL", "Fix Arabic RTL Punctuation"))
                            Switch(checked = settings.fixArabicPunctuation, onCheckedChange = { v -> onUpdateSettings { it.copy(fixArabicPunctuation = v) } })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(CinarStrings.t("إزالة وصف الأصوات [موسيقى]", "Strip SDH Audio Tags"))
                            Switch(checked = settings.stripSoundDescriptions, onCheckedChange = { v -> onUpdateSettings { it.copy(stripSoundDescriptions = v) } })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(CinarStrings.t("تفعيل الترجمة تلقائياً", "Auto-enable Subtitles"))
                            Switch(checked = settings.autoEnableSubtitles, onCheckedChange = { v -> onUpdateSettings { it.copy(autoEnableSubtitles = v) } })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(CinarStrings.t("خط عريض (Bold)", "Bold Weight"))
                            Switch(checked = settings.boldWeight, onCheckedChange = { v -> onUpdateSettings { it.copy(boldWeight = v) } })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(CinarStrings.t("دمج ترجمات الإضافات الخارجية", "Include Addon Subtitles"))
                            Switch(checked = settings.secondaryAddonSubsEnabled, onCheckedChange = { v -> onUpdateSettings { it.copy(secondaryAddonSubsEnabled = v) } })
                        }
                    }
                }
            }

            // Format Converter & Direct Export/Share (SRT <-> VTT)
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(CinarStrings.t("محول الصيغ والحفظ (SRT ↔ VTT)", "Convert, Save & Share"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { convertedPreview = onConvertFormat("SRT") }, modifier = Modifier.weight(1f).height(48.dp)) {
                            Text(CinarStrings.t("معاينة SRT", "Preview SRT"))
                        }
                        OutlinedButton(onClick = { convertedPreview = onConvertFormat("VTT") }, modifier = Modifier.weight(1f).height(48.dp)) {
                            Text(CinarStrings.t("معاينة VTT", "Preview VTT"))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        CinarGradientButton(
                            text = CinarStrings.t("حفظ بالجهاز", "Save File"),
                            icon = Icons.Rounded.Save,
                            onClick = {
                                val data = convertedPreview.ifBlank { onConvertFormat("SRT") }
                                if (data.isNotBlank()) {
                                    pendingSaveContent = data
                                    val ext = if (data.trimStart().startsWith("WEBVTT")) "vtt" else "srt"
                                    saver.launch("cinar_subtitles.$ext")
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        val shareChooserTitle = CinarStrings.t("مشاركة ملف الترجمة", "Share Subtitles")
                        OutlinedButton(
                            onClick = {
                                val data = convertedPreview.ifBlank { onConvertFormat("SRT") }
                                if (data.isNotBlank()) {
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, data)
                                    }
                                    context.startActivity(Intent.createChooser(send, shareChooserTitle))
                                }
                            },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.45f)),
                            modifier = Modifier.weight(1f).height(50.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, tint = CinarChampagneGold)
                            Spacer(Modifier.width(6.dp))
                            Text(CinarStrings.t("مشاركة", "Share"), color = CinarChampagneGold)
                        }
                    }
                    exportStatus?.let {
                        Text(it, color = CinarSuccess, style = MaterialTheme.typography.labelMedium)
                    }
                    if (convertedPreview.isNotBlank()) {
                        CinarLuxuryGlassCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(convertedPreview.take(400), modifier = Modifier.padding(12.dp), fontSize = 11.sp, color = CinarChampagneGold)
                        }
                    }
                }
            }

            // Local Line Editor
            if (activeTrack != null && activeTrack.cues.isNotEmpty()) {
                item {
                    Text(CinarStrings.t("محرر الأسطر المحلي", "Local Line Editor"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
                }
                items(activeTrack.cues.take(8), key = { it.index }) { cue ->
                    CinarLuxuryGlassCard(
                        onClick = {
                            editingCueIndex = cue.index
                            editingCueText = cue.text
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("#${cue.index} (${cue.startMs / 1000}s → ${cue.endMs / 1000}s)", fontSize = 11.sp, color = CinarChampagneGold)
                            if (editingCueIndex == cue.index) {
                                OutlinedTextField(value = editingCueText, onValueChange = { editingCueText = it }, modifier = Modifier.fillMaxWidth())
                                Button(onClick = {
                                    onEditCueLine(cue.index, editingCueText)
                                    editingCueIndex = null
                                }) { Text(CinarStrings.t("حفظ السطر", "Save Line")) }
                            } else {
                                Text(cue.text, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            if (syncProfiles.isNotEmpty()) {
                item {
                    Text(CinarStrings.t("ملفات المزامنة المحفوظة (${syncProfiles.size})", "Saved Sync Profiles"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
                }
                items(syncProfiles.take(6)) { p ->
                    CinarLuxuryGlassCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(p.label, maxLines = 1, modifier = Modifier.weight(1f))
                            Text("${p.offsetMs}ms", color = CinarChampagneGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
