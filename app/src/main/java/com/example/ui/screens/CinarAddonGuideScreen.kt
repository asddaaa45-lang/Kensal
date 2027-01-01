package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AddonInspectionResult
import com.example.core.CinarStrings
import com.example.core.UiState
import com.example.ui.components.CinarAmbientBackground
import com.example.ui.components.CinarGlowEmoji
import com.example.ui.components.CinarGradientButton
import com.example.ui.components.CinarLuxuryGlassCard
import com.example.ui.components.CinarMetaPill
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.cinarPressScale
import com.example.ui.components.cinarRoyalGlowText
import com.example.ui.components.cinarShimmerSweep
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarDanger
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarSuccess
import com.example.ui.theme.CinarWarmStone
import com.example.ui.theme.LocalCinarAccentPrimary
import com.example.ui.theme.LocalCinarAccentSecondary

/**
 * Original CINAR Addon Academy — interactive 5-step guide teaching users how Stremio/Nuvio
 * manifest.json addons, AIOStreams aggregators, and Debrid services work with live paste & inspect.
 */
@Composable
fun CinarAddonGuideScreen(
    inspectionState: UiState<AddonInspectionResult>,
    onInspectUrl: (String) -> Unit,
    onInstallInspected: (AddonInspectionResult) -> Unit,
    onBack: () -> Unit,
    onFinish: () -> Unit
) {
    BackHandler(onBack = onBack)
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val clipboard = LocalClipboardManager.current
    var step by remember { mutableIntStateOf(0) }
    var manifestUrl by remember { mutableStateOf("") }
    var lastInstalledAddon by remember { mutableStateOf<AddonInspectionResult?>(null) }
    var expandedFaqIndex by remember { mutableIntStateOf(-1) }
    val totalSteps = 5

    CinarAmbientBackground(accentPrimary = accentPrimary, accentSecondary = accentSecondary) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar with Golden Aperture Stepper
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    GlassCircleIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = CinarStrings.t("رجوع", "Back"),
                        onClick = onBack,
                        tag = "addon_guide_back"
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = CinarStrings.t("تعليم إضافات سينار", "CINAR Addon Guide"),
                            style = cinarRoyalGlowText(
                                MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                crimsonAlpha = 0.45f,
                                blurRadius = 14f
                            ),
                            color = CinarPureWhite
                        )
                        Text(
                            text = CinarStrings.t("الخطوة ${step + 1} من $totalSteps", "Step ${step + 1} of $totalSteps"),
                            style = MaterialTheme.typography.labelSmall,
                            color = CinarChampagneGold
                        )
                    }
                    val skipInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = onFinish,
                        interactionSource = skipInteraction,
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF141614),
                        border = BorderStroke(1.dp, CinarWarmStone.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .height(48.dp)
                            .cinarPressScale(skipInteraction, 0.94f)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                            Text(
                                text = CinarStrings.t("تخطي", "Skip"),
                                style = MaterialTheme.typography.labelMedium,
                                color = CinarPureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Obsidian-Olive-Ivory Jewel Segment Progress Indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(totalSteps) { idx ->
                        val active = idx <= step
                        val segWeight by animateFloatAsState(
                            targetValue = if (idx == step) 1.8f else 1f,
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                            label = "guide_seg_$idx"
                        )
                        Box(
                            modifier = Modifier
                                .weight(segWeight)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (active) Brush.horizontalGradient(listOf(CinarOliveSoft, CinarWarmStone, CinarPureWhite))
                                    else Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.14f)))
                                )
                                .clickable { step = idx }
                        )
                    }
                }
            }

            // Animated Step Content
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    (fadeIn() + slideInHorizontally { if (targetState > initialState) -it / 4 else it / 4 }) togetherWith
                        (fadeOut() + slideOutHorizontally { if (targetState > initialState) it / 4 else -it / 4 })
                },
                modifier = Modifier.weight(1f),
                label = "addon_guide_step"
            ) { currentStep ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (currentStep) {
                        0 -> item {
                            GuideHeroCard(
                                badge = "01 • الأساسيات",
                                icon = Icons.Rounded.Extension,
                                title = "كيف تجيب التورنت والإضافات لسينار؟",
                                subtitle = "سينار يوفّر الكتالوجات والصور والتقييمات تلقائياً. ولجلب روابط التورنت والمشاهدة بدقة 4K، ما عليك سوى لصق رابط إضافة متوافقة مثل Torrentio أو MediaFusion أو AIOStreams."
                            )
                            Spacer(Modifier.height(12.dp))
                            GuideChecklistRow(
                                icon = Icons.Rounded.CheckCircle,
                                iconTint = CinarSuccess,
                                title = "الأفلام والمسلسلات والصور — جاهزة ✓",
                                desc = "تصفّح وابحث واكتشف حسب المزاج مباشرة دون أي إعداد."
                            )
                            Spacer(Modifier.height(10.dp))
                            GuideChecklistRow(
                                icon = Icons.Rounded.PlayArrow,
                                iconTint = CinarWarmStone,
                                title = "مصادر التورنت والبث — عبر manifest.json",
                                desc = "يدعم سينار مزوّدات Stremio v3 و Nuvio مثل Torrentio و MediaFusion لجلب روابط التورنت والترجمات مرتّبة."
                            )
                            Spacer(Modifier.height(10.dp))
                            GuideChecklistRow(
                                icon = Icons.Rounded.VerifiedUser,
                                iconTint = CinarOliveSoft,
                                title = "عزل وأمان كامل لكل إضافة",
                                desc = "إذا تعطلت إضافة خارجية، تبقى بقية الإضافات والتطبيق يعملان بسرعة وثبات."
                            )
                        }

                        1 -> item {
                            GuideHeroCard(
                                badge = "02 • جلب التورنت والمجمّعات",
                                icon = Icons.Rounded.Layers,
                                title = "رابط واحد يجيب كل التورنت مرتّباً",
                                subtitle = "افتح صفحة إعداد أي مزوّد مثل Torrentio أو MediaFusion أو AIOStreams، اختر الجودات التي تريدها، ثم انسخ رابط manifest.json النهائي والصقه داخل سينار."
                            )
                            Spacer(Modifier.height(12.dp))
                            GuideStepTimelineCard(
                                number = "1",
                                title = "احصل على رابط (manifest.json) من المزوّد",
                                detail = "من صفحة الإعداد في Torrentio أو AIOStreams اضغط Install أو Copy Manifest لتحصل على رابط ينتهي بـ manifest.json."
                            )
                            Spacer(Modifier.height(8.dp))
                            GuideStepTimelineCard(
                                number = "2",
                                title = "الصق الرابط مباشرة في مركز الإضافات",
                                detail = "الروابط التي تحتوي على إعدادات طويلة أو مفاتيح Debrid أو ?query=token مدعومة بالكامل دون اقتطاع."
                            )
                            Spacer(Modifier.height(8.dp))
                            GuideStepTimelineCard(
                                number = "3",
                                title = "فرز تلقائي للتورنت والترجمة",
                                detail = "يرتّب سينار مصادر التورنت تلقائياً حسب عدد المتصلين (Seeders) والدقة ويضيف الترجمات العربية تلقائياً."
                            )
                        }

                        2 -> item {
                            GuideHeroCard(
                                badge = "03 • الجودة والسرعة",
                                icon = Icons.Rounded.Bolt,
                                title = "الفرق بين البث المباشر و Debrid و P2P",
                                subtitle = "افهم نوع كل رابط يظهر لك في قائمة المصادر حتى تختار دائماً الأسرع والأكثر أماناً."
                            )
                            Spacer(Modifier.height(12.dp))
                            GuideCompareCard(
                                title = "روابط HTTPS / Debrid المخزّنة (الأسرع)",
                                tag = "موصى به",
                                tagColor = CinarSuccess,
                                points = listOf(
                                    "تعمل فوراً بدقة 4K و 1080p داخل مشغل سينار المدمج",
                                    "تدعم خدمات Real-Debrid و TorBox و AllDebrid",
                                    "لا تكشف عنوان IP الخاص بك ولا تتطلب انتظار تحميل"
                                )
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GuideCompareCard(
                                    title = "Real-Debrid",
                                    tag = "أكبر كاش",
                                    tagColor = CinarChampagneGold,
                                    points = listOf(
                                        "مكتبة مخزّنة ضخمة للأفلام والمسلسلات والأنمي",
                                        "أولوية تشغيل فوري عبر HTTPS"
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                GuideCompareCard(
                                    title = "TorBox",
                                    tag = "مرونة عالية",
                                    tagColor = CinarOliveSoft,
                                    points = listOf(
                                        "يدعم عدة أجهزة بنفس الوقت بمرونة",
                                        "تخزين سحابي سريع للملفات الجديدة"
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            GuideCompareCard(
                                title = "روابط P2P / التورنت (infoHash)",
                                tag = "اختياري",
                                tagColor = CinarWarmStone,
                                points = listOf(
                                    "لا يبثها Android Media3 مباشرة بدون وسيط Debrid",
                                    "يوفر لك سينار فتحها في تطبيق تورنت خارجي أو إخفاءها من الإعدادات",
                                    "يمكنك التحكم بظهورها عبر خيار (إظهار مصادر التورنت)"
                                )
                            )
                        }

                        3 -> item {
                            GuideHeroCard(
                                badge = "04 • الأمان والخصوصية",
                                icon = Icons.Rounded.Lock,
                                title = "قاعدة ذهبية قبل إضافة أي رابط",
                                subtitle = "أمانك وخصوصيتك أولوية مطلقة في سينار."
                            )
                            Spacer(Modifier.height(12.dp))
                            CinarLuxuryGlassCard(
                                shape = RoundedCornerShape(22.dp),
                                accentPrimary = CinarOliveSoft,
                                accentSecondary = CinarWarmStone,
                                containerColor = CinarOliveDeep.copy(alpha = 0.28f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Rounded.Security, contentDescription = null, tint = CinarOliveSoft)
                                        Text("لا تشارك رابط إضافتك الخاص أبداً", fontWeight = FontWeight.Black)
                                    }
                                    Text(
                                        "بعض روابط الإضافات (مثل AIOStreams المربوطة بحساب Debrid) تحتوي على مفتاح وصول خاص بك. عند مشاركة (رمز الإعداد) في سينار، يتم استبعاد جميع روابط الإضافات والمفاتيح الخاصة تلقائياً.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            GuideChecklistRow(
                                icon = Icons.Rounded.Public,
                                iconTint = accentPrimary,
                                title = "تحقق من تشفير HTTPS",
                                desc = "يفحص سينار كل رابط تلقائياً ويمنحه تقييم أمان وسرعة استجابة (ms) قبل التثبيت."
                            )
                            Spacer(Modifier.height(10.dp))
                            GuideChecklistRow(
                                icon = Icons.Rounded.Speed,
                                iconTint = CinarSuccess,
                                title = "اختبر الإضافات في أي وقت",
                                desc = "من مركز الإضافات يمكنك عمل Ping وتحديث البيانات وإعادة ترتيب الأولوية بضغطة واحدة."
                            )
                        }

                        else -> item {
                            GuideHeroCard(
                                badge = "05 • التثبيت الفوري",
                                icon = Icons.Rounded.AutoAwesome,
                                title = "الصق رابط إضافتك الآن",
                                subtitle = "أدخل أي رابط Stremio أو Nuvio ينتهي بـ manifest.json أو يبدأ بـ stremio:// وسيقوم سينار بفحصه والتأكد من دعمه فوراً."
                            )
                            Spacer(Modifier.height(12.dp))

                            CinarLuxuryGlassCard(
                                shape = RoundedCornerShape(24.dp),
                                accentPrimary = accentPrimary,
                                accentSecondary = accentSecondary,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = manifestUrl,
                                        onValueChange = { manifestUrl = it },
                                        label = { Text("https://.../manifest.json أو stremio://") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = accentPrimary,
                                            unfocusedBorderColor = accentPrimary.copy(alpha = 0.24f),
                                            focusedLabelColor = CinarChampagneGold
                                        ),
                                        modifier = Modifier.fillMaxWidth().testTag("guide_manifest_input")
                                    )
                                    CinarManifestUrlStatusBadge(manifestUrl = manifestUrl)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        val pasteInteraction = remember { MutableInteractionSource() }
                                        OutlinedButton(
                                            onClick = {
                                                val clip = clipboard.getText()?.text.orEmpty().trim()
                                                if (clip.isNotBlank()) manifestUrl = clip
                                            },
                                            interactionSource = pasteInteraction,
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.45f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .cinarPressScale(pasteInteraction, 0.95f)
                                        ) {
                                            Icon(Icons.Rounded.ContentPaste, contentDescription = null, tint = CinarChampagneGold, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("لصق من الحافظة", color = CinarChampagneGold, fontSize = 12.sp)
                                        }
                                        val inspectInteraction = remember { MutableInteractionSource() }
                                        val inspectTextCol = if (accentSecondary.luminance() > 0.48f) Color(0xFF140B02) else Color.White
                                        Button(
                                            onClick = { if (manifestUrl.isNotBlank()) onInspectUrl(manifestUrl) },
                                            interactionSource = inspectInteraction,
                                            shape = RoundedCornerShape(50),
                                            colors = ButtonDefaults.buttonColors(containerColor = accentSecondary),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .cinarPressScale(inspectInteraction, 0.95f)
                                                .testTag("guide_inspect_btn")
                                        ) {
                                            Text("فحص الرابط", fontWeight = FontWeight.Bold, color = inspectTextCol)
                                        }
                                    }

                                    when (inspectionState) {
                                        is UiState.Loading -> Box(
                                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(color = accentPrimary)
                                        }
                                        is UiState.Error -> Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = CinarDanger.copy(alpha = 0.14f),
                                            border = BorderStroke(1.dp, CinarDanger.copy(alpha = 0.4f))
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text("تعذر قراءة الملف", fontWeight = FontWeight.Bold, color = CinarDanger)
                                                Text(inspectionState.message, style = MaterialTheme.typography.bodySmall)
                                                if (inspectionState.suggestion.isNotBlank()) {
                                                    Text(inspectionState.suggestion, style = MaterialTheme.typography.labelSmall, color = CinarChampagneGold)
                                                }
                                            }
                                        }
                                        is UiState.Success -> {
                                            val res = inspectionState.data
                                            Surface(
                                                shape = RoundedCornerShape(18.dp),
                                                color = MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                                                border = BorderStroke(1.2.dp, CinarSuccess.copy(alpha = 0.65f))
                                            ) {
                                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text("${res.name} v${res.version}", fontWeight = FontWeight.Black)
                                                        CinarMetaPill("أمان ${res.securityScore}%", accent = if (res.securityScore >= 80) CinarSuccess else CinarWarmStone)
                                                    }
                                                    if (res.description.isNotBlank()) {
                                                        Text(res.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                    Text(
                                                        "الموارد: ${res.resources.joinToString(" • ")} | الكتالوجات: ${res.catalogsCount} | الاستجابة: ${res.latencyMs}ms",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = CinarChampagneGold
                                                    )
                                                    res.securityWarnings.forEach { w ->
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                        ) {
                                                            CinarGlowEmoji(emoji = "⚠", sizeSp = 12, glowSizeDp = 18.dp, tint = CinarWarmStone)
                                                            Text(w, style = MaterialTheme.typography.labelSmall, color = CinarWarmStone)
                                                        }
                                                    }
                                                    CinarGradientButton(
                                                        text = "تثبيت هذه الإضافة الآن",
                                                        icon = Icons.Rounded.CheckCircle,
                                                        onClick = {
                                                            onInstallInspected(res)
                                                            lastInstalledAddon = res
                                                            manifestUrl = ""
                                                        },
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                            }
                                        }
                                        else -> {}
                                    }
                                }
                            }

                            // Post-install activation confirmation card
                            AnimatedVisibility(
                                visible = lastInstalledAddon != null,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                lastInstalledAddon?.let { installed ->
                                    Spacer(Modifier.height(12.dp))
                                    CinarLuxuryGlassCard(
                                        shape = RoundedCornerShape(24.dp),
                                        accentPrimary = CinarSuccess,
                                        accentSecondary = CinarWarmStone,
                                        containerColor = CinarSuccess.copy(alpha = 0.12f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("addon_installed_confirmation")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CinarSuccess)
                                                Text(
                                                    "تم تفعيل الإضافة بنجاح ✓",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Black,
                                                    color = CinarSuccess
                                                )
                                            }
                                            Text(
                                                "${installed.name} v${installed.version}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                installed.resources.take(4).forEach { r ->
                                                    CinarMetaPill(r, accent = CinarSuccess)
                                                }
                                            }
                                            CinarGradientButton(
                                                text = "ابدأ التصفح الآن",
                                                icon = Icons.Rounded.PlayArrow,
                                                onClick = onFinish,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(14.dp))

                            // Interactive Troubleshooting & FAQ Accordion
                            val faqItems = remember {
                                listOf(
                                    "الرابط لا يعمل أو يظهر خطأ في القراءة" to "تأكد أن الرابط يبدأ بـ https:// أو stremio:// وينتهي بـ manifest.json بدون مسافات أو اقتباسات إضافية.",
                                    "ثبّت الإضافة لكن لا تظهر مصادر لبعض الأفلام" to "بعض الإضافات متخصصة في الأنمي أو المحتوى الأحدث فقط، وتأكد من تفعيل الإضافة وعدم حجب مصادر P2P إذا لم يكن لديك حساب Debrid.",
                                    "البث بطيء أو يتقطع في جودة 4K" to "جرّب استخدام مصادر 1080p أو Direct / Debrid من زر «أفضل مصدر متاح» أو بدّل المصدر من داخل المشغل بضغطة واحدة.",
                                    "كيف أفعّل الترجمة العربية داخل المشغل؟" to "افتح أي فيديو ثم اضغط زر «الترجمة» في شريط التحكم السفلي لاختيار ترجمة عربية أو مزدوجة مع إمكانية تقديم/تأخير التوقيت."
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                ) {
                                    Icon(Icons.Rounded.HelpOutline, contentDescription = null, tint = CinarChampagneGold, modifier = Modifier.size(18.dp))
                                    Text(
                                        "أسئلة شائعة وحلول سريعة",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Black,
                                        color = CinarChampagneGold
                                    )
                                }
                                faqItems.forEachIndexed { idx, (question, answer) ->
                                    val expanded = expandedFaqIndex == idx
                                    CinarLuxuryGlassCard(
                                        onClick = { expandedFaqIndex = if (expanded) -1 else idx },
                                        shape = RoundedCornerShape(18.dp),
                                        accentPrimary = if (expanded) CinarOliveSoft else accentPrimary,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = question,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Icon(
                                                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                                    contentDescription = null,
                                                    tint = CinarChampagneGold
                                                )
                                            }
                                            AnimatedVisibility(
                                                visible = expanded,
                                                enter = fadeIn() + expandVertically(),
                                                exit = fadeOut() + shrinkVertically()
                                            ) {
                                                Text(
                                                    text = answer,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    lineHeight = 19.sp,
                                                    modifier = Modifier.padding(top = 8.dp)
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

            // Bottom Navigation Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 0) {
                    val prevInteraction = remember { MutableInteractionSource() }
                    OutlinedButton(
                        onClick = { step -= 1 },
                        interactionSource = prevInteraction,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .height(50.dp)
                            .cinarPressScale(prevInteraction, 0.95f)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp), tint = CinarChampagneGold)
                        Spacer(Modifier.width(4.dp))
                        Text("السابق", color = CinarChampagneGold)
                    }
                }
                CinarGradientButton(
                    text = if (step < totalSteps - 1) "التالي" else "العودة للتطبيق",
                    icon = if (step < totalSteps - 1) Icons.AutoMirrored.Rounded.ArrowForward else Icons.Rounded.CheckCircle,
                    onClick = {
                        if (step < totalSteps - 1) step += 1 else onFinish()
                    },
                    modifier = Modifier.weight(1f),
                    tag = "addon_guide_next"
                )
            }
        }
    }
}

@Composable
private fun GuideHeroCard(
    badge: String,
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val iconTint = if (accentPrimary.luminance() > 0.48f && accentSecondary.luminance() > 0.48f) {
        Color(0xFF140B02)
    } else {
        Color.White
    }
    CinarLuxuryGlassCard(
        shape = RoundedCornerShape(28.dp),
        accentPrimary = accentPrimary,
        accentSecondary = accentSecondary,
        modifier = Modifier
            .fillMaxWidth()
            .cinarShimmerSweep(alpha = 0.06f, durationMillis = 4200)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CinarMetaPill(badge, accent = CinarOliveSoft)
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(CinarOliveDeep, CinarOliveSoft)))
                    .border(1.2.dp, CinarWarmStone.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = CinarPureWhite, modifier = Modifier.size(32.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
private fun GuideChecklistRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    desc: String
) {
    CinarLuxuryGlassCard(
        shape = RoundedCornerShape(20.dp),
        accentPrimary = iconTint,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.16f))
                    .border(1.dp, iconTint.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 19.sp)
            }
        }
    }
}

@Composable
private fun GuideStepTimelineCard(number: String, title: String, detail: String) {
    val accentPrimary = LocalCinarAccentPrimary.current
    val accentSecondary = LocalCinarAccentSecondary.current
    val badgeTextCol = if (accentPrimary.luminance() > 0.48f && accentSecondary.luminance() > 0.48f) {
        Color(0xFF140B02)
    } else {
        Color.White
    }
    CinarLuxuryGlassCard(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(accentPrimary, accentSecondary))),
                contentAlignment = Alignment.Center
            ) {
                Text(number, fontWeight = FontWeight.Black, color = badgeTextCol, fontSize = 15.sp)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun GuideCompareCard(
    title: String,
    tag: String,
    tagColor: Color,
    points: List<String>,
    modifier: Modifier = Modifier
) {
    CinarLuxuryGlassCard(
        shape = RoundedCornerShape(22.dp),
        accentPrimary = tagColor,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                CinarMetaPill(tag, accent = tagColor)
            }
            points.forEach { p ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                    Text("•", color = tagColor, fontWeight = FontWeight.Black)
                    Text(p, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
