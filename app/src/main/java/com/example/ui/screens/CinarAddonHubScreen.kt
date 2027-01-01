package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.AddonInspectionResult
import com.example.core.CinarStrings
import com.example.core.MediaItem
import com.example.core.UiState
import com.example.data.local.AddonEntity
import com.example.data.remote.AddonCatalogRef
import com.example.data.remote.BulkAddonImportResult
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarGlowEmoji
import com.example.ui.components.CinarGlowIcon
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.CinarPosterCard
import com.example.ui.components.CinarSmartErrorCard
import com.example.ui.components.CinarStaggeredReveal
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarDanger
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.CinarWarmStone
import com.example.ui.theme.CinarWarning
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary
import com.example.ui.theme.cinarOnColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CinarAddonHubScreen(
    addons: List<AddonEntity>,
    inspectionState: UiState<AddonInspectionResult>,
    bulkImportState: UiState<BulkAddonImportResult> = UiState.Idle,
    catalogPreviewTitle: String = "",
    catalogPreviewState: UiState<List<MediaItem>> = UiState.Idle,
    parseCatalogs: (String) -> List<AddonCatalogRef> = { emptyList() },
    onBack: () -> Unit,
    onOpenGuide: () -> Unit,
    onInspectUrl: (String) -> Unit,
    onInstallInspected: (AddonInspectionResult) -> Unit,
    onBulkImport: (String) -> Unit = {},
    onSyncStremioAuthKey: (String) -> Unit = {},
    onSyncStremioLogin: (String, String) -> Unit = { _, _ -> },
    onResetBulkImport: () -> Unit = {},
    onPreviewCatalog: (AddonEntity, AddonCatalogRef) -> Unit = { _, _ -> },
    onDismissCatalogPreview: () -> Unit = {},
    onOpenCatalogItem: (MediaItem) -> Unit = {},
    onToggleEnabled: (AddonEntity) -> Unit,
    onDelete: (AddonEntity) -> Unit,
    onMovePriority: (AddonEntity, Boolean) -> Unit,
    onTestHealth: (AddonEntity) -> Unit,
    onRefreshAll: () -> Unit
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    var manifestUrl by remember { mutableStateOf("") }
    var bulkMode by remember { mutableIntStateOf(0) } // 0 = Code/JSON/URLs, 1 = Stremio Account
    var bulkInputText by remember { mutableStateOf("") }
    var stremioAuthKey by remember { mutableStateOf("") }
    var stremioEmail by remember { mutableStateOf("") }
    var stremioPassword by remember { mutableStateOf("") }
    var showLoginForm by remember { mutableStateOf(false) }
    var sortBySpeed by remember { mutableStateOf(false) }

    val haptic = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current
    val sortedAddons = remember(addons, sortBySpeed) {
        if (sortBySpeed) {
            addons.sortedWith(
                compareByDescending<AddonEntity> {
                    it.id.equals("org.stremio.opensubtitlesv3", ignoreCase = true) ||
                        it.manifestUrl.contains("opensubtitles-v3.strem.io", ignoreCase = true)
                }.thenBy { if (it.latencyMs > 0) it.latencyMs else Int.MAX_VALUE }
                    .thenBy { it.priority }
            )
        } else {
            addons.sortedWith(
                compareByDescending<AddonEntity> {
                    it.id.equals("org.stremio.opensubtitlesv3", ignoreCase = true) ||
                        it.manifestUrl.contains("opensubtitles-v3.strem.io", ignoreCase = true)
                }.thenBy { it.priority }
            )
        }
    }
    val healthyCount = remember(addons) {
        addons.count { it.lastStatus.equals("Healthy", ignoreCase = true) && it.latencyMs < 900 }
    }
    val slowCount = remember(addons) {
        addons.count { it.latencyMs >= 900 }
    }
    val issueCount = remember(addons) {
        addons.count { !it.lastStatus.equals("Healthy", ignoreCase = true) && it.lastStatus.isNotBlank() }
    }
    val avgLatencyMs = remember(addons) {
        val pings = addons.map { it.latencyMs }.filter { it > 0 }
        if (pings.isEmpty()) 0 else pings.average().toInt()
    }
    val catalogsByAddonId = remember(addons) {
        addons.associate { it.id to parseCatalogs(it.catalogsJson) }
    }
    val totalCatalogsCount = remember(catalogsByAddonId) {
        catalogsByAddonId.values.sumOf { it.size }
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
                    GlassCircleIconButton(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        CinarStrings.t("رجوع", "Back"),
                        onBack
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            CinarStrings.t("مركز إضافات سينار", "CINAR Addon Hub"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            CinarStrings.t(
                                "يدعم جميع إضافات Stremio و Nuvio مع مزامنة الكتالوج",
                                "Supports all Stremio & Nuvio addons with catalog sync"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = CinarWarmStone
                        )
                    }
                    if (addons.isNotEmpty()) {
                        GlassCircleIconButton(
                            icon = Icons.Rounded.Refresh,
                            contentDescription = CinarStrings.t("تحديث كل الإضافات", "Refresh all addons"),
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
                            .cinarShimmerSweep(alpha = 0.06f, durationMillis = 4200)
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
                                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                    .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                CinarGlowIcon(
                                    imageVector = Icons.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    iconSize = 22.dp
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    CinarStrings.t("كيف أضيف وأسوّي الإضافات؟", "How to set up addons?"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    CinarStrings.t(
                                        "دليل مبسّط يشرح روابط Stremio و Nuvio و AIOStreams",
                                        "Simple guide covering Stremio, Nuvio & AIOStreams"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            CinarMetaPill(CinarStrings.t("ابدأ", "Start"), accent = CinarOliveSoft)
                        }
                    }
                }
            }

            // Live Addon Health & Catalog Summary Strip
            if (addons.isNotEmpty()) {
                val healthReport = analyzeAddonsHealth(addons)
                if (healthReport.duplicateIds.isNotEmpty()) {
                    item(key = "addon_duplicates_warning") {
                        CinarAddonDuplicatesBanner(
                            duplicateCount = healthReport.duplicateIds.size,
                            onRemoveDuplicates = {
                                healthReport.duplicateIds.forEach { dupId ->
                                    addons.firstOrNull { it.id == dupId }?.let(onDelete)
                                }
                            },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
                val activeCount = healthReport.activeCount
                val healthyCount = addons.count {
                    it.lastStatus.equals("Healthy", ignoreCase = true) ||
                        it.id.equals("org.stremio.opensubtitlesv3", ignoreCase = true)
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AddonStatPill(
                            label = CinarStrings.t("الإجمالي", "Total"),
                            value = "${addons.size}",
                            accent = CinarWarmStone,
                            modifier = Modifier.weight(1f)
                        )
                        AddonStatPill(
                            label = CinarStrings.t("النشطة", "Active"),
                            value = "$activeCount",
                            accent = CinarOliveSoft,
                            modifier = Modifier.weight(1f)
                        )
                        AddonStatPill(
                            label = CinarStrings.t("السليمة", "Healthy"),
                            value = "$healthyCount",
                            accent = CinarSuccess,
                            modifier = Modifier.weight(1f)
                        )
                        AddonStatPill(
                            label = CinarStrings.t("الكتالوج", "Catalogs"),
                            value = "$totalCatalogsCount",
                            accent = CinarChampagneGold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Bulk Import & Sync Card (Stremio AuthKey / Login / Nuvio JSON / Sync Code / Multi-URL)
            item {
                CinarStaggeredReveal(index = 1) {
                    CinarLuxuryGlassCard(
                        shape = RoundedCornerShape(24.dp),
                        accentPrimary = CinarOliveSoft,
                        accentSecondary = accentSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .animateContentSize(spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow))
                            .testTag("addon_bulk_import_card")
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
                                    Icons.Rounded.CloudSync,
                                    contentDescription = null,
                                    tint = CinarOliveSoft
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        CinarStrings.t("استيراد كل إضافات Stremio / Nuvio", "Bulk Import Stremio / Nuvio"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        CinarStrings.t(
                                            "أدخل كود مزامنة أو نسخة JSON أو حساب Stremio لجلب الإضافات والكتالوج دفعة واحدة",
                                            "Import all addons & catalogs via sync code, JSON backup, or Stremio account"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Mode Switcher Pills
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val modes = listOf(
                                    0 to CinarStrings.t("كود / JSON / روابط", "Code / JSON / URLs"),
                                    1 to CinarStrings.t("مزامنة Stremio", "Stremio Sync")
                                )
                                modes.forEach { (idx, label) ->
                                    val active = bulkMode == idx
                                    val interaction = remember { MutableInteractionSource() }
                                    Surface(
                                        onClick = { bulkMode = idx; onResetBulkImport() },
                                        interactionSource = interaction,
                                        shape = RoundedCornerShape(50),
                                        color = if (active) CinarPureWhite else MaterialTheme.colorScheme.background.copy(alpha = 0.55f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (active) CinarPureWhite else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .cinarPressScale(interaction, 0.96f)
                                            .testTag("addon_bulk_tab_$idx")
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                            Text(
                                                text = label,
                                                color = if (active) Color(0xFF0A0B0A) else MaterialTheme.colorScheme.onSurface,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            if (bulkMode == 0) {
                                OutlinedTextField(
                                    value = bulkInputText,
                                    onValueChange = { bulkInputText = it },
                                    label = {
                                        Text(
                                            CinarStrings.t(
                                                "كود Nuvio / JSON أو قائمة روابط stremio://",
                                                "Nuvio/Stremio JSON, sync code, or URLs"
                                            )
                                        )
                                    },
                                    minLines = 2,
                                    maxLines = 5,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CinarOliveSoft,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("addon_bulk_input")
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = {
                                            val clip = clipboard.getText()?.text.orEmpty().trim()
                                            if (clip.isNotBlank()) bulkInputText = clip
                                        },
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text(CinarStrings.t("لصق", "Paste"))
                                    }
                                    Button(
                                        onClick = { onBulkImport(bulkInputText) },
                                        enabled = bulkInputText.isNotBlank() && bulkImportState !is UiState.Loading,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CinarPureWhite,
                                            contentColor = Color(0xFF0A0B0A)
                                        ),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("addon_bulk_import_button")
                                    ) {
                                        Text(
                                            CinarStrings.t("استيراد الكل ومزامنة الكتالوج", "Import All & Sync"),
                                            fontWeight = FontWeight.Black,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            } else {
                                // Stremio Sync Mode: AuthKey or Email/Password login (in-memory only!)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        onClick = { showLoginForm = false },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (!showLoginForm) CinarOliveSoft.copy(alpha = 0.22f) else Color.Transparent,
                                        border = BorderStroke(1.dp, if (!showLoginForm) CinarOliveSoft else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                CinarStrings.t("رمز AuthKey", "AuthKey Code"),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = { showLoginForm = true },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (showLoginForm) CinarOliveSoft.copy(alpha = 0.22f) else Color.Transparent,
                                        border = BorderStroke(1.dp, if (showLoginForm) CinarOliveSoft else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                CinarStrings.t("تسجيل الدخول", "Sign In"),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }

                                if (!showLoginForm) {
                                    OutlinedTextField(
                                        value = stremioAuthKey,
                                        onValueChange = { stremioAuthKey = it },
                                        label = { Text(CinarStrings.t("أدخل Stremio AuthKey", "Enter Stremio AuthKey")) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = CinarOliveSoft,
                                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)
                                        ),
                                        modifier = Modifier.fillMaxWidth().testTag("stremio_authkey_input")
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        OutlinedButton(
                                            onClick = {
                                                val clip = clipboard.getText()?.text.orEmpty().trim()
                                                if (clip.isNotBlank()) stremioAuthKey = clip
                                            },
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text(CinarStrings.t("لصق", "Paste"))
                                        }
                                        Button(
                                            onClick = { onSyncStremioAuthKey(stremioAuthKey) },
                                            enabled = stremioAuthKey.isNotBlank() && bulkImportState !is UiState.Loading,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = CinarPureWhite,
                                                contentColor = Color(0xFF0A0B0A)
                                            ),
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier.weight(1f).height(48.dp).testTag("stremio_sync_authkey_button")
                                        ) {
                                            Text(
                                                CinarStrings.t("سحب جميع الإضافات", "Pull All Addons"),
                                                fontWeight = FontWeight.Black,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                } else {
                                    OutlinedTextField(
                                        value = stremioEmail,
                                        onValueChange = { stremioEmail = it },
                                        label = { Text(CinarStrings.t("البريد الإلكتروني", "Email")) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("stremio_email_input")
                                    )
                                    OutlinedTextField(
                                        value = stremioPassword,
                                        onValueChange = { stremioPassword = it },
                                        label = { Text(CinarStrings.t("كلمة المرور", "Password")) },
                                        singleLine = true,
                                        visualTransformation = PasswordVisualTransformation(),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("stremio_password_input")
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = CinarOliveSoft, modifier = Modifier.size(14.dp))
                                        Text(
                                            CinarStrings.t(
                                                "تُستخدم كلمة المرور لحظياً لجلب إضافاتك ولا يتم حفظها في الجهاز",
                                                "Password is used only in memory to sync addons and is never stored"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    CinarGradientButton(
                                        text = CinarStrings.t("مزامنة إضافات الحساب الآن", "Sync Account Addons"),
                                        icon = Icons.Rounded.CloudSync,
                                        enabled = stremioEmail.isNotBlank() && stremioPassword.isNotBlank() && bulkImportState !is UiState.Loading,
                                        onClick = {
                                            val em = stremioEmail
                                            val pw = stremioPassword
                                            stremioPassword = ""
                                            onSyncStremioLogin(em, pw)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        tag = "stremio_login_sync_button"
                                    )
                                }
                            }

                            when (bulkImportState) {
                                is UiState.Loading -> Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                                    border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = CinarOliveSoft
                                        )
                                        Text(
                                            CinarStrings.t(
                                                "جاري استيراد الإضافات ومزامنة الكتالوج...",
                                                "Importing addons & syncing catalogs..."
                                            ),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                is UiState.Error -> CinarSmartErrorCard(bulkImportState.message, bulkImportState.suggestion)
                                is UiState.Success -> {
                                    val sum = bulkImportState.data
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = CinarSuccess.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, CinarSuccess.copy(alpha = 0.55f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CinarSuccess)
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    CinarStrings.t(
                                                        "اكتمل الاستيراد بنجاح",
                                                        "Bulk Import Complete"
                                                    ),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Black,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    CinarStrings.t(
                                                        "تثبيت ${sum.installed} • تحديث ${sum.updated} • كتالوجات ${sum.totalCatalogs}" +
                                                            if (sum.failed > 0) " • تعذّر ${sum.failed}" else "",
                                                        "Installed ${sum.installed} • Updated ${sum.updated} • Catalogs ${sum.totalCatalogs}" +
                                                            if (sum.failed > 0) " • Failed ${sum.failed}" else ""
                                                    ),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                                else -> {}
                            }
                        }
                    }
                }
            }

            // Single Install & Security Scanner Card
            item {
                CinarStaggeredReveal(index = 2) {
                    CinarLuxuryGlassCard(
                        shape = RoundedCornerShape(24.dp),
                        accentPrimary = accentPrimary,
                        accentSecondary = accentSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .animateContentSize()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    CinarStrings.t("تثبيت إضافة منفردة وفحص الأمان", "Install & Security Scan Single Addon"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            OutlinedTextField(
                                value = manifestUrl,
                                onValueChange = { manifestUrl = it },
                                label = { Text("https://.../manifest.json أو stremio://") },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CinarOliveSoft,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)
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
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .cinarPressScale(pasteInteraction, 0.95f)
                                ) {
                                    Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(CinarStrings.t("لصق", "Paste"))
                                }
                                val inspectInteraction = remember { MutableInteractionSource() }
                                Button(
                                    onClick = { if (manifestUrl.isNotBlank()) onInspectUrl(manifestUrl) },
                                    interactionSource = inspectInteraction,
                                    colors = ButtonDefaults.buttonColors(containerColor = CinarPureWhite, contentColor = Color(0xFF0A0B0A)),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .cinarPressScale(inspectInteraction, 0.96f)
                                        .testTag("addon_inspect_button")
                                ) {
                                    Text(
                                        CinarStrings.t("فحص الأمان وجلب المعلومات", "Inspect Manifest"),
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF0A0B0A),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            when (inspectionState) {
                                is UiState.Loading -> Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                                    border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .cinarShimmerSweep(alpha = 0.10f, durationMillis = 1200)
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = CinarOliveSoft
                                        )
                                        Text(
                                            CinarStrings.t("جاري فحص Manifest والأمان...", "Scanning manifest & security..."),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                is UiState.Error -> CinarSmartErrorCard(inspectionState.message, inspectionState.suggestion)
                                is UiState.Success -> {
                                    val res = inspectionState.data
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                                        border = BorderStroke(1.dp, if (res.securityScore >= 80) CinarSuccess else CinarWarning)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    "${res.name} v${res.version}",
                                                    fontWeight = FontWeight.Black,
                                                    color = MaterialTheme.colorScheme.onBackground,
                                                    modifier = Modifier.weight(1f, fill = false),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                CinarMetaPill(
                                                    CinarStrings.t("أمان ${res.securityScore}%", "Safety ${res.securityScore}%"),
                                                    accent = if (res.securityScore >= 80) CinarSuccess else CinarWarning
                                                )
                                            }
                                            if (res.description.isNotBlank()) {
                                                Text(res.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Text(
                                                CinarStrings.t(
                                                    "الأنواع: ${res.types.joinToString(", ")} • الموارد: ${res.resources.joinToString(", ")} • الكتالوجات: ${res.catalogsCount}",
                                                    "Types: ${res.types.joinToString(", ")} • Resources: ${res.resources.joinToString(", ")} • Catalogs: ${res.catalogsCount}"
                                                ),
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                CinarStrings.t(
                                                    "الاستجابة: ${res.latencyMs}ms • ${res.developerNote}",
                                                    "Latency: ${res.latencyMs}ms • ${res.developerNote}"
                                                ),
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            res.securityWarnings.forEach { w ->
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    CinarGlowEmoji(emoji = "⚠", sizeSp = 12, glowSizeDp = 18.dp, tint = CinarWarning)
                                                    Text(w, color = CinarWarning, fontSize = 11.sp)
                                                }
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
                CinarStaggeredReveal(index = 3) {
                    CinarLuxuryGlassCard(
                        shape = RoundedCornerShape(18.dp),
                        accentPrimary = CinarSuccess,
                        accentSecondary = accentSecondary,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, tint = CinarSuccess)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    CinarStrings.t("نواة سينار الأساسية (مفعّلة)", "CINAR Core Engine (Active)"),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    CinarStrings.t(
                                        "ترجمة OpenSubtitles v3 الرسمية المدمجة + بيانات TMDB و TVMaze و Jikan + بروتوكول Stremio v3 الكامل",
                                        "Built-in OpenSubtitles v3 + TMDB, TVMaze, Jikan & full Stremio v3 protocol"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (addons.isNotEmpty()) {
                item(key = "addon_diagnostics_strip") {
                    CinarLuxuryGlassCard(
                        shape = RoundedCornerShape(20.dp),
                        accentPrimary = CinarOliveSoft,
                        accentSecondary = CinarWarmStone,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("addon_diagnostics_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    CinarStrings.t("تشخيص السرعة والصحة", "Speed & Health Pulse"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = CinarPureWhite
                                )
                                if (avgLatencyMs > 0) {
                                    CinarMetaPill(
                                        CinarStrings.t("متوسط ${avgLatencyMs}ms", "Avg ${avgLatencyMs}ms"),
                                        accent = if (avgLatencyMs < 400) CinarSuccess else if (avgLatencyMs < 900) CinarWarmStone else CinarWarning
                                    )
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item { CinarMetaPill(CinarStrings.t("سليمة $healthyCount", "Healthy $healthyCount"), accent = CinarSuccess) }
                                if (slowCount > 0) {
                                    item { CinarMetaPill(CinarStrings.t("بطيئة $slowCount", "Slow $slowCount"), accent = CinarWarning) }
                                }
                                if (issueCount > 0) {
                                    item { CinarMetaPill(CinarStrings.t("فحص $issueCount", "Check $issueCount"), accent = CinarDanger) }
                                }
                                item { CinarMetaPill(CinarStrings.t("كتالوجات $totalCatalogsCount", "Catalogs $totalCatalogsCount"), accent = CinarOliveSoft) }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        CinarStrings.t("الإضافات المثبتة (${addons.size})", "Installed Addons (${addons.size})"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (addons.size > 1) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                false to CinarStrings.t("الأولوية", "Priority"),
                                true to CinarStrings.t("الأسرع", "Fastest")
                            ).forEach { (isSpeed, lbl) ->
                                val active = sortBySpeed == isSpeed
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        sortBySpeed = isSpeed
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = if (active) CinarOliveSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, if (active) CinarOliveSoft else CinarWarmStone.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag(if (isSpeed) "addon_sort_speed" else "addon_sort_priority")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                        Text(
                                            text = lbl,
                                            color = if (active) Color(0xFF0A0C0A) else CinarPureWhite,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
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
                            Icon(Icons.Rounded.Extension, contentDescription = null, tint = CinarOliveSoft, modifier = Modifier.size(34.dp))
                            Text(
                                CinarStrings.t("لم يتم تثبيت إضافات خارجية بعد", "No external addons installed yet"),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                CinarStrings.t(
                                    "استورد كل إضافاتك من Stremio أو Nuvio بالأعلى أو الصق رابط Manifest مباشرة.",
                                    "Import all your addons from Stremio / Nuvio above or paste a manifest URL."
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(sortedAddons, key = { _, a -> a.id }) { idx, addon ->
                    val isCore = addon.id.equals("org.stremio.opensubtitlesv3", ignoreCase = true) ||
                        addon.manifestUrl.contains("opensubtitles-v3.strem.io", ignoreCase = true)
                    val addonCatalogs = catalogsByAddonId[addon.id].orEmpty()
                    CinarStaggeredReveal(index = idx + 4) {
                        CinarLuxuryGlassCard(
                            shape = RoundedCornerShape(22.dp),
                            accentPrimary = if (isCore) CinarSuccess else if (addon.enabled) accentPrimary else MaterialTheme.colorScheme.outline,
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
                                                .background((if (isCore) CinarSuccess else CinarOliveSoft).copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                if (isCore) Icons.Rounded.HealthAndSafety else Icons.Rounded.Extension,
                                                contentDescription = null,
                                                tint = if (isCore) CinarSuccess else CinarOliveSoft,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                "${addon.name} v${addon.version}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (isCore) {
                                                CinarMetaPill(CinarStrings.t("أساسي", "CORE"), accent = CinarSuccess)
                                            }
                                        }
                                        val isHealthy = isCore || addon.lastStatus.equals("Healthy", ignoreCase = true)
                                        val isSlow = addon.latencyMs >= 900
                                        val healthColor = when {
                                            !isHealthy -> CinarDanger
                                            isSlow -> CinarWarning
                                            else -> CinarSuccess
                                        }
                                        val healthText = when {
                                            isCore -> CinarStrings.t("جاهزة ومحمية", "Core Ready")
                                            !isHealthy -> CinarStrings.t("تحتاج فحص", "Check")
                                            isSlow -> CinarStrings.t("بطيئة", "Slow")
                                            else -> CinarStrings.t("سليمة", "Healthy")
                                        }
                                        val speedTier = when {
                                            addon.latencyMs <= 0 -> null
                                            addon.latencyMs < 350 -> CinarStrings.t("سريع ${addon.latencyMs}ms", "Fast ${addon.latencyMs}ms")
                                            addon.latencyMs < 900 -> CinarStrings.t("متوسط ${addon.latencyMs}ms", "${addon.latencyMs}ms")
                                            else -> CinarStrings.t("بطيء ${addon.latencyMs}ms", "Slow ${addon.latencyMs}ms")
                                        }
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            item { CinarMetaPill(healthText, accent = healthColor) }
                                            if (speedTier != null) {
                                                item {
                                                    CinarMetaPill(
                                                        speedTier,
                                                        accent = if (addon.latencyMs < 350) CinarOliveSoft else if (addon.latencyMs < 900) CinarWarmStone else CinarWarning
                                                    )
                                                }
                                            }
                                            if (!isCore) {
                                                item {
                                                    Text(
                                                        text = "#${addon.priority + 1}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Switch(checked = addon.enabled, onCheckedChange = { onToggleEnabled(addon) })
                                }
                                if (addon.description.isNotBlank()) {
                                    Text(
                                        addon.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    val resources = addon.resourcesCsv.split(",")
                                        .map { it.trim().lowercase() }
                                        .filter { it.isNotBlank() }
                                        .distinct()
                                        .take(6)
                                    items(resources, key = { "${addon.id}_res_$it" }) { r ->
                                        val (label, badgeAccent) = when (r) {
                                            "stream" -> CinarStrings.t("بث / مصادر", "Stream") to CinarOliveSoft
                                            "catalog" -> CinarStrings.t("كتالوج", "Catalog") to CinarChampagneGold
                                            "subtitles" -> CinarStrings.t("ترجمة", "Subtitles") to CinarSuccess
                                            "meta" -> CinarStrings.t("بيانات", "Meta") to CinarWarmStone
                                            else -> r.replaceFirstChar { it.uppercase() } to CinarChampagneGold
                                        }
                                        CinarMetaPill(label, accent = badgeAccent)
                                    }
                                    if (addonCatalogs.isNotEmpty() && "catalog" !in resources) {
                                        item(key = "${addon.id}_cap_cat_extra") {
                                            CinarMetaPill(CinarStrings.t("كتالوج", "Catalog"), accent = CinarChampagneGold)
                                        }
                                    }
                                }
                                // Interactive Synced Catalogs Row
                                if (addonCatalogs.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.ViewList,
                                                contentDescription = null,
                                                tint = CinarOliveSoft,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                CinarStrings.t(
                                                    "كتالوجات الإضافة (${addonCatalogs.size}) — اضغط للتصفح",
                                                    "Synced Catalogs (${addonCatalogs.size}) — tap to browse"
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(addonCatalogs.take(10), key = { "${addon.id}_${it.type}_${it.id}" }) { cat ->
                                                val activeBg = MaterialTheme.colorScheme.background.copy(alpha = 0.65f)
                                                Surface(
                                                    onClick = { onPreviewCatalog(addon, cat) },
                                                    shape = RoundedCornerShape(50),
                                                    color = activeBg,
                                                    border = BorderStroke(0.9.dp, CinarOliveSoft.copy(alpha = 0.45f)),
                                                    modifier = Modifier
                                                        .height(48.dp)
                                                        .testTag("addon_catalog_chip_${cat.id}")
                                                ) {
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier.padding(horizontal = 14.dp)
                                                    ) {
                                                        Text(
                                                            text = "${cat.name} (${cat.type})",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                if (addon.errorLog.isNotBlank()) {
                                    Text(
                                        CinarStrings.t("سجل الخطأ: ${addon.errorLog}", "Error log: ${addon.errorLog}"),
                                        fontSize = 11.sp,
                                        color = CinarDanger
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (!isCore) {
                                        Row {
                                            IconButton(onClick = { onMovePriority(addon, true) }) {
                                                Icon(Icons.Rounded.ArrowUpward, contentDescription = CinarStrings.t("رفع الأولوية", "Move up"))
                                            }
                                            IconButton(onClick = { onMovePriority(addon, false) }) {
                                                Icon(Icons.Rounded.ArrowDownward, contentDescription = CinarStrings.t("خفض الأولوية", "Move down"))
                                            }
                                        }
                                    } else {
                                        Text(
                                            CinarStrings.t("محمية من الحذف", "Protected core"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    val testInteraction = remember { MutableInteractionSource() }
                                    OutlinedButton(
                                        onClick = { onTestHealth(addon) },
                                        interactionSource = testInteraction,
                                        border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .cinarPressScale(testInteraction, 0.95f)
                                    ) {
                                        Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(CinarStrings.t("فحص", "Ping"))
                                    }
                                    if (!isCore) {
                                        IconButton(onClick = { onDelete(addon) }) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = CinarStrings.t("حذف الإضافة", "Delete addon"),
                                                tint = CinarDanger
                                            )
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

    // Live Addon Catalog Preview Modal Sheet
    if (catalogPreviewTitle.isNotBlank() && catalogPreviewState !is UiState.Idle) {
        ModalBottomSheet(
            onDismissRequest = onDismissCatalogPreview,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = catalogPreviewTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                when (catalogPreviewState) {
                    is UiState.Loading -> Box(
                        modifier = Modifier.fillMaxWidth().height(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = CinarOliveSoft)
                    }
                    is UiState.Error -> CinarSmartErrorCard(
                        catalogPreviewState.message,
                        catalogPreviewState.suggestion
                    )
                    is UiState.Success -> {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(catalogPreviewState.data, key = { "cat_prev_${it.id}" }) { media ->
                                CinarPosterCard(
                                    item = media,
                                    onClick = {
                                        onDismissCatalogPreview()
                                        onOpenCatalogItem(media)
                                    },
                                    widthDp = 128.dp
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

@Composable
private fun AddonStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.34f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
