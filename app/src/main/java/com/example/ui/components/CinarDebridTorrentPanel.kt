package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CinarStrings
import com.example.core.StreamSource
import com.example.core.TmdbImageOptimizer
import com.example.torrent.DebridProviderType
import com.example.torrent.TorrentEngine
import com.example.torrent.UnifiedPlaybackResolver
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Dedicated Matte Obsidian settings panel for optional Real-Debrid / TorBox accounts
 * (stored encrypted via Android Keystore) plus native P2P Wi-Fi/cache controls and TMDB image cache stats.
 */
@Composable
fun CinarDebridTorrentPanel(
    modifier: Modifier = Modifier,
    onPlayCachedTorrent: ((StreamSource) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val resolver = remember(context) { UnifiedPlaybackResolver(context) }
    val store = remember(resolver) { resolver.getCredentialStore() }

    var rdConnected by remember { mutableStateOf(store.hasApiKey(DebridProviderType.REAL_DEBRID)) }
    var tbConnected by remember { mutableStateOf(store.hasApiKey(DebridProviderType.TORBOX)) }
    var rdInput by remember { mutableStateOf("") }
    var tbInput by remember { mutableStateOf("") }
    var rdStatus by remember { mutableStateOf<String?>(null) }
    var tbStatus by remember { mutableStateOf<String?>(null) }
    var testingProvider by remember { mutableStateOf<DebridProviderType?>(null) }

    var wifiOnly by remember { mutableStateOf(TorrentEngine.settingsConfig.wifiOnlyP2p) }
    var preferDebrid by remember { mutableStateOf(TorrentEngine.settingsConfig.preferDebridOverP2p) }
    var torboxCachedOnly by remember { mutableStateOf(TorrentEngine.settingsConfig.torboxOnlyIfCached) }
    var keepOfflineCache by remember { mutableStateOf(TorrentEngine.settingsConfig.keepOfflineCache) }
    var cacheBytes by remember { mutableLongStateOf(TorrentEngine.currentCacheBytes()) }
    var showManagerSheet by remember { mutableStateOf(false) }
    val imageStats = remember { TmdbImageOptimizer.snapshotStats() }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF090B09),
        border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.28f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = CinarChampagneGold, modifier = Modifier.size(20.dp))
                Column {
                    Text(
                        text = CinarStrings.t("التورنت P2P وDebrid الاختياري", "Torrent P2P & Optional Debrid"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CinarPureWhite
                    )
                    Text(
                        text = CinarStrings.t(
                            "محرك libtorrent4j مدمج • مفاتيح Debrid مشفّرة محلياً ولا تُرسل لأي إضافة.",
                            "Built-in libtorrent4j • Debrid keys stay encrypted on device and never leave to add-ons."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = CinarWarmStone.copy(alpha = 0.8f)
                    )
                }
            }

    val isAr = CinarStrings.t("ar", "en") == "ar"
    val rdVerifyFailText = CinarStrings.t("تعذر التحقق من المفتاح", "Verification failed")
    val disconnectedText = CinarStrings.t("تم فصل الحساب", "Disconnected")
    // Real-Debrid Card
            DebridProviderRow(
                provider = DebridProviderType.REAL_DEBRID,
                connected = rdConnected,
                input = rdInput,
                statusText = rdStatus,
                isTesting = testingProvider == DebridProviderType.REAL_DEBRID,
                onInputChange = { rdInput = it },
                onConnect = {
                    val key = rdInput.trim()
                    if (key.isNotBlank()) {
                        testingProvider = DebridProviderType.REAL_DEBRID
                        rdStatus = null
                        scope.launch {
                            val st = resolver.validateProvider(DebridProviderType.REAL_DEBRID, key)
                            testingProvider = null
                            if (st.connected) {
                                store.saveApiKey(DebridProviderType.REAL_DEBRID, key)
                                rdConnected = true
                                rdInput = ""
                                val label = st.username ?: "Real-Debrid"
                                rdStatus = if (isAr) "متصل: $label" else "Connected: $label"
                            } else {
                                rdStatus = st.errorMessage ?: rdVerifyFailText
                            }
                        }
                    }
                },
                onDisconnect = {
                    store.clearApiKey(DebridProviderType.REAL_DEBRID)
                    rdConnected = false
                    rdStatus = disconnectedText
                }
            )

            // TorBox Card
            DebridProviderRow(
                provider = DebridProviderType.TORBOX,
                connected = tbConnected,
                input = tbInput,
                statusText = tbStatus,
                isTesting = testingProvider == DebridProviderType.TORBOX,
                onInputChange = { tbInput = it },
                onConnect = {
                    val key = tbInput.trim()
                    if (key.isNotBlank()) {
                        testingProvider = DebridProviderType.TORBOX
                        tbStatus = null
                        scope.launch {
                            val st = resolver.validateProvider(DebridProviderType.TORBOX, key)
                            testingProvider = null
                            if (st.connected) {
                                store.saveApiKey(DebridProviderType.TORBOX, key)
                                tbConnected = true
                                tbInput = ""
                                val label = st.username ?: "TorBox"
                                tbStatus = if (isAr) "متصل: $label" else "Connected: $label"
                            } else {
                                tbStatus = st.errorMessage ?: rdVerifyFailText
                            }
                        }
                    }
                },
                onDisconnect = {
                    store.clearApiKey(DebridProviderType.TORBOX)
                    tbConnected = false
                    tbStatus = disconnectedText
                }
            )

            // P2P & Data Saver Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    CinarStrings.t("تقييد P2P على Wi-Fi فقط", "Wi-Fi Only for P2P"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CinarPureWhite
                )
                Switch(
                    checked = wifiOnly,
                    onCheckedChange = {
                        wifiOnly = it
                        TorrentEngine.settingsConfig = TorrentEngine.settingsConfig.copy(wifiOnlyP2p = it)
                    }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    CinarStrings.t("تفضيل Debrid عند التوفر", "Prefer Debrid When Connected"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CinarPureWhite
                )
                Switch(
                    checked = preferDebrid,
                    onCheckedChange = {
                        preferDebrid = it
                        TorrentEngine.settingsConfig = TorrentEngine.settingsConfig.copy(preferDebridOverP2p = it)
                    }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    CinarStrings.t("TorBox للمخزّن فورياً فقط", "TorBox Instant-Cached Only"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CinarPureWhite
                )
                Switch(
                    checked = torboxCachedOnly,
                    onCheckedChange = {
                        torboxCachedOnly = it
                        TorrentEngine.settingsConfig = TorrentEngine.settingsConfig.copy(torboxOnlyIfCached = it)
                    }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    CinarStrings.t("حفظ التورنت مؤقتاً للمشاهدة دون إنترنت", "Keep Cache for Offline Playback"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CinarPureWhite,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Switch(
                    checked = keepOfflineCache,
                    onCheckedChange = {
                        keepOfflineCache = it
                        TorrentEngine.settingsConfig = TorrentEngine.settingsConfig.copy(keepOfflineCache = it)
                    }
                )
            }

            // Cache size limit selector chips
            var maxCacheMb by remember { mutableStateOf(TorrentEngine.settingsConfig.maxCacheSizeMb) }
            var cachedItems by remember { mutableStateOf(TorrentEngine.listCachedTorrents()) }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    CinarStrings.t("الحد الأقصى لكاش التورنت", "Max Torrent Cache Limit"),
                    style = MaterialTheme.typography.labelLarge,
                    color = CinarWarmStone
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1024 to "1 GB", 2048 to "2 GB", 4096 to "4 GB", 8192 to "8 GB").forEach { (capMb, label) ->
                        val selected = maxCacheMb == capMb
                        Surface(
                            onClick = {
                                maxCacheMb = capMb
                                TorrentEngine.updateCacheCapMb(capMb)
                                cacheBytes = TorrentEngine.currentCacheBytes()
                                cachedItems = TorrentEngine.listCachedTorrents()
                            },
                            shape = RoundedCornerShape(50),
                            color = if (selected) CinarOliveDeep else Color(0xFF101410),
                            border = BorderStroke(
                                1.dp,
                                if (selected) CinarOliveSoft else Color.White.copy(alpha = 0.14f)
                            ),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    label,
                                    color = if (selected) CinarPureWhite else CinarWarmStone,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Cache summary & clean button
            val cacheMb = String.format(Locale.US, "%.1f MB", cacheBytes / (1024.0 * 1024.0))
            val imgMb = String.format(Locale.US, "%.1f MB", imageStats.diskCacheBytes / (1024.0 * 1024.0))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Storage, contentDescription = null, tint = CinarOliveSoft, modifier = Modifier.size(18.dp))
                    Column {
                        Text(
                            CinarStrings.t("كاش التورنت: $cacheMb", "Torrent Cache: $cacheMb"),
                            style = MaterialTheme.typography.labelLarge,
                            color = CinarPureWhite
                        )
                        Text(
                            CinarStrings.t(
                                "كاش الصور: $imgMb • إصابة ${imageStats.hitRatePercent}%",
                                "Image Cache: $imgMb • ${imageStats.hitRatePercent}% Hit"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = CinarWarmStone.copy(alpha = 0.78f)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = { showManagerSheet = true },
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF121612),
                        border = BorderStroke(1.dp, CinarChampagneGold.copy(alpha = 0.45f)),
                        modifier = Modifier.height(48.dp).testTag("open_torrent_manager_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(Icons.Rounded.Storage, contentDescription = null, tint = CinarChampagneGold, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(CinarStrings.t("الإدارة", "Manage"), color = CinarPureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        onClick = {
                            TorrentEngine.clearCache()
                            cacheBytes = TorrentEngine.currentCacheBytes()
                            cachedItems = TorrentEngine.listCachedTorrents()
                        },
                        shape = RoundedCornerShape(50),
                        color = CinarOliveDeep.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.45f)),
                        modifier = Modifier.height(48.dp).testTag("clear_torrent_cache_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Icon(Icons.Rounded.CleaningServices, contentDescription = null, tint = CinarPureWhite, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(CinarStrings.t("تنظيف", "Clear"), color = CinarPureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (cachedItems.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        CinarStrings.t("الملفات المخزّنة مؤقتاً (${cachedItems.size})", "Cached Torrents (${cachedItems.size})"),
                        style = MaterialTheme.typography.labelSmall,
                        color = CinarChampagneGold
                    )
                    cachedItems.take(8).forEach { entry ->
                        val itemMb = String.format(Locale.US, "%.1f MB", entry.sizeBytes / (1024.0 * 1024.0))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0E120E), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    entry.displayName,
                                    color = CinarPureWhite,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                                Text(
                                    "$itemMb • ${entry.fileCount} ${CinarStrings.t("ملف", "files")}",
                                    color = CinarWarmStone.copy(alpha = 0.72f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (onPlayCachedTorrent != null) {
                                    Surface(
                                        onClick = {
                                            onPlayCachedTorrent(
                                                StreamSource(
                                                    id = "cached_${entry.infoHash}",
                                                    name = entry.displayName,
                                                    url = "cinar-torrent-cached://${entry.infoHash}",
                                                    addonName = "Offline Cache",
                                                    quality = "Local",
                                                    sizeBytes = entry.sizeBytes,
                                                    isTorrent = true,
                                                    infoHash = entry.infoHash
                                                )
                                            )
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = CinarOliveDeep,
                                        border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.72f)),
                                        modifier = Modifier.height(48.dp).testTag("play_cached_torrent_${entry.infoHash}")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 12.dp)
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = CinarStrings.t("تشغيل", "Play"), tint = CinarPureWhite, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(CinarStrings.t("تشغيل", "Play"), color = CinarPureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Surface(
                                    onClick = {
                                        TorrentEngine.deleteCachedTorrent(entry.infoHash)
                                        cacheBytes = TorrentEngine.currentCacheBytes()
                                        cachedItems = TorrentEngine.listCachedTorrents()
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFF1A1414),
                                    border = BorderStroke(1.dp, Color(0xFF7D4B4B).copy(alpha = 0.5f)),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    ) {
                                        Text(CinarStrings.t("حذف", "Delete"), color = CinarPureWhite, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showManagerSheet) {
        CinarTorrentManagerSheet(
            onDismiss = {
                showManagerSheet = false
                cacheBytes = TorrentEngine.currentCacheBytes()
            },
            onPlayCachedTorrent = onPlayCachedTorrent
        )
    }
}

@Composable
private fun DebridProviderRow(
    provider: DebridProviderType,
    connected: Boolean,
    input: String,
    statusText: String?,
    isTesting: Boolean,
    onInputChange: (String) -> Unit,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0E120E),
        border = BorderStroke(1.dp, if (connected) CinarOliveSoft.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.12f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(
                        imageVector = if (connected) Icons.Rounded.CheckCircle else Icons.Rounded.Key,
                        contentDescription = null,
                        tint = if (connected) CinarOliveSoft else CinarWarmStone,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(provider.displayName, color = CinarPureWhite, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = if (connected) CinarStrings.t("متصل ومشفّر", "Connected") else CinarStrings.t("اختياري", "Optional"),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (connected) CinarChampagneGold else CinarWarmStone.copy(alpha = 0.72f)
                )
            }
            if (connected) {
                Surface(
                    onClick = onDisconnect,
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF1A1414),
                    border = BorderStroke(1.dp, Color(0xFF7D4B4B).copy(alpha = 0.55f)),
                    modifier = Modifier.height(48.dp).testTag("disconnect_${provider.id}_btn")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    ) {
                        Icon(Icons.Rounded.LinkOff, null, tint = CinarPureWhite, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(CinarStrings.t("فصل الحساب", "Disconnect"), color = CinarPureWhite, fontSize = 12.sp)
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = onInputChange,
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        placeholder = { Text(CinarStrings.t("أدخل مفتاح API...", "Enter API key..."), fontSize = 12.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CinarOliveSoft,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                            focusedTextColor = CinarPureWhite,
                            unfocusedTextColor = CinarPureWhite
                        ),
                        modifier = Modifier.weight(1f).testTag("input_${provider.id}_key")
                    )
                    Surface(
                        onClick = onConnect,
                        enabled = input.isNotBlank() && !isTesting,
                        shape = RoundedCornerShape(50),
                        color = CinarOliveDeep,
                        border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.7f)),
                        modifier = Modifier.height(48.dp).testTag("connect_${provider.id}_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            if (isTesting) {
                                CircularProgressIndicator(color = CinarPureWhite, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                            } else {
                                Text(CinarStrings.t("ربط", "Connect"), color = CinarPureWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
            if (!statusText.isNullOrBlank()) {
                Text(statusText, style = MaterialTheme.typography.labelSmall, color = CinarChampagneGold)
            }
        }
    }
}
