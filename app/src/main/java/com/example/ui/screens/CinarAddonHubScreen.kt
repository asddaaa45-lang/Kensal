package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.AddonInspectionResult
import com.example.core.CinarStrings
import com.example.core.UiState
import com.example.data.local.AddonEntity
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarSmartErrorCard
import com.example.ui.components.CinarStaggeredReveal
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.theme.CinarBrightGold
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarDanger
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary

@Composable
fun CinarAddonHubScreen(
    addons: List<AddonEntity>,
    inspectionState: UiState<AddonInspectionResult>,
    onBack: () -> Unit,
    onOpenGuide: () -> Unit,
    onInspectUrl: (String) -> Unit,
    onInstallInspected: (AddonInspectionResult) -> Unit,
    onToggleEnabled: (AddonEntity) -> Unit,
    onDelete: (AddonEntity) -> Unit,
    onMovePriority: (AddonEntity, Boolean) -> Unit,
    onTestHealth: (AddonEntity) -> Unit,
    onRefreshAll: () -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    var manifestUrl by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current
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
                    GlassCircleIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "رجوع", onBack)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            CinarStrings.t("مركز إضافات سينار", "CINAR Addon Hub"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            CinarStrings.t(
                                "يدعم Stremio v3 و Nuvio و AIOStreams بالكامل",
                                "Full Stremio v3 / Nuvio / AIOStreams support"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = CinarChampagneGold
                        )
                    }
                    if (addons.isNotEmpty()) {
                        GlassCircleIconButton(
                            icon = Icons.Rounded.Refresh,
                            contentDescription = "تحديث كل الإضافات",
                            onClick = onRefreshAll,
                            tag = "addon_refresh_all"
                        )
                    }
                }
            }

            // Prominent Interactive Guide Banner
            item {
                CinarStaggeredReveal(index = 0) {
                    CinarLuxuryGlassCard(
                        onClick = onOpenGuide,
                        shape = RoundedCornerShape(24.dp),
                        accentPrimary = accentPrimary,
                        accentSecondary = accentSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .cinarShimmerSweep(alpha = 0.08f, durationMillis = 3800)
                            .testTag("open_addon_guide_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                com.example.ui.components.CinarGlowIcon(
                                    imageVector = Icons.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = Color.White,
                                    iconSize = 22.dp
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    "كيف أضيف وأسوّي الإضافات؟",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    "دليل تفاعلي من 5 خطوات يشرح manifest و AIOStreams و Debrid والأمان",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            CinarMetaPill("ابدأ", accent = Color.White)
                        }
                    }
                }
            }

            // Install & Security Scanner Card
            item {
                CinarStaggeredReveal(index = 1) {
                    CinarLuxuryGlassCard(
                        shape = RoundedCornerShape(24.dp),
                        accentPrimary = accentPrimary,
                        accentSecondary = accentSecondary,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Security, contentDescription = null, tint = Color.White)
                                Text(
                                    CinarStrings.t("تثبيت وفحص إضافة جديدة", "Install & Security Scan Addon"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedTextField(
                                value = manifestUrl,
                                onValueChange = { manifestUrl = it },
                                label = { Text("https://.../manifest.json أو stremio://") },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.White,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.22f)
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("addon_url_input")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                val pasteInteraction = remember { MutableInteractionSource() }
                                OutlinedButton(
                                    onClick = {
                                        val clip = clipboard.getText()?.text.orEmpty().trim()
                                        if (clip.isNotBlank()) manifestUrl = clip
                                    },
                                    interactionSource = pasteInteraction,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .cinarPressScale(pasteInteraction, 0.95f)
                                ) {
                                    Icon(Icons.Rounded.ContentPaste, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("لصق", color = Color.White)
                                }
                                val inspectInteraction = remember { MutableInteractionSource() }
                                Button(
                                    onClick = { if (manifestUrl.isNotBlank()) onInspectUrl(manifestUrl) },
                                    interactionSource = inspectInteraction,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .cinarPressScale(inspectInteraction, 0.96f)
                                        .testTag("addon_inspect_button")
                                ) {
                                    Text(CinarStrings.t("فحص الأمان وجلب المعلومات", "Inspect Manifest"), fontWeight = FontWeight.Black, color = Color.Black)
                                }
                            }

                            when (inspectionState) {
                                is UiState.Loading -> CircularProgressIndicator(color = accentPrimary, modifier = Modifier.align(Alignment.CenterHorizontally))
                                is UiState.Error -> CinarSmartErrorCard(inspectionState.message, inspectionState.suggestion)
                                is UiState.Success -> {
                                    val res = inspectionState.data
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                                        border = BorderStroke(1.dp, if (res.securityScore >= 80) CinarSuccess else CinarBrightGold)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Text("${res.name} v${res.version}", fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground)
                                                CinarMetaPill("أمان ${res.securityScore}%", accent = if (res.securityScore >= 80) CinarSuccess else CinarBrightGold)
                                            }
                                            if (res.description.isNotBlank()) Text(res.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(
                                                "الأنواع: ${res.types.joinToString(", ")} • الموارد: ${res.resources.joinToString(", ")} • الكتالوجات: ${res.catalogsCount}",
                                                fontSize = 11.sp,
                                                color = CinarChampagneGold
                                            )
                                            Text("الاستجابة: ${res.latencyMs}ms • ${res.developerNote}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            res.securityWarnings.forEach { w ->
                                                Text("⚠ $w", color = CinarBrightGold, fontSize = 11.sp)
                                            }
                                            CinarGradientButton(
                                                text = CinarStrings.t("تثبيت الإضافة", "Install Addon"),
                                                icon = Icons.Rounded.Extension,
                                                onClick = { onInstallInspected(res); manifestUrl = "" },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                                else -> {}
                            }
                        }
                    }
                }
            }

            // Built-in Core Info
            item {
                CinarStaggeredReveal(index = 2) {
                    CinarLuxuryGlassCard(
                        shape = RoundedCornerShape(18.dp),
                        accentPrimary = CinarSuccess,
                        accentSecondary = accentPrimary,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, tint = CinarSuccess)
                            Column {
                                Text("نواة سينار الأساسية (مفعّلة)", fontWeight = FontWeight.Bold)
                                Text("بوسترات TMDB + TVMaze + Jikan + بث Open Cinema قانوني فوري 1080p", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    CinarStrings.t("الإضافات المثبتة (${addons.size})", "Installed Addons (${addons.size})"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            if (addons.isEmpty()) {
                item {
                    CinarLuxuryGlassCard(
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Extension, contentDescription = null, tint = accentPrimary, modifier = Modifier.size(34.dp))
                            Text("لم يتم تثبيت إضافات خارجية بعد", fontWeight = FontWeight.Bold)
                            Text(
                                "أدخل رابط أي Manifest متوافق مع Stremio أو اضغط على (كيف أضيف وأسوّي الإضافات؟) للتعلم خطوة بخطوة.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(addons, key = { _, a -> a.id }) { idx, addon ->
                    CinarStaggeredReveal(index = idx + 3) {
                        CinarLuxuryGlassCard(
                            shape = RoundedCornerShape(22.dp),
                            accentPrimary = if (addon.enabled) accentPrimary else Color.White.copy(alpha = 0.25f),
                            accentSecondary = accentSecondary,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (!addon.logoUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = addon.logoUrl,
                                            contentDescription = addon.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp))
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(accentPrimary.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Extension, contentDescription = null, tint = accentPrimary, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${addon.name} v${addon.version}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            "أولوية #${addon.priority + 1} • ${if (addon.lastStatus == "Healthy") "سليمة" else addon.lastStatus} • ${addon.latencyMs}ms",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (addon.lastStatus == "Healthy") CinarSuccess else CinarDanger
                                        )
                                    }
                                    Switch(checked = addon.enabled, onCheckedChange = { onToggleEnabled(addon) })
                                }
                                if (addon.description.isNotBlank()) {
                                    Text(addon.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    addon.resourcesCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.take(4).forEach { r ->
                                        CinarMetaPill(r, accent = CinarChampagneGold)
                                    }
                                }
                                if (addon.errorLog.isNotBlank()) {
                                    Text("سجل الخطأ: ${addon.errorLog}", fontSize = 11.sp, color = CinarDanger)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Row {
                                        IconButton(onClick = { onMovePriority(addon, true) }) { Icon(Icons.Rounded.ArrowUpward, contentDescription = "رفع الأولوية") }
                                        IconButton(onClick = { onMovePriority(addon, false) }) { Icon(Icons.Rounded.ArrowDownward, contentDescription = "خفض الأولوية") }
                                    }
                                    val testInteraction = remember { MutableInteractionSource() }
                                    OutlinedButton(
                                        onClick = { onTestHealth(addon) },
                                        interactionSource = testInteraction,
                                        border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .cinarPressScale(testInteraction, 0.95f)
                                    ) {
                                        Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(16.dp), tint = CinarChampagneGold)
                                        Spacer(Modifier.width(4.dp))
                                        Text("فحص", color = CinarChampagneGold)
                                    }
                                    IconButton(onClick = { onDelete(addon) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف الإضافة", tint = CinarDanger)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
