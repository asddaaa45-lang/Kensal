package com.example.ui.components

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CinarStrings
import com.example.core.StreamSource
import com.example.torrent.TorrentEngine
import com.example.torrent.TorrentInspectResult
import com.example.torrent.TorrentPieceScheduler
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarDanger
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private const val MAX_TORRENT_BYTES = 5 * 1024 * 1024

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CinarMagnetTorrentSheet(
    titleHint: String = "",
    onDismiss: () -> Unit,
    onPlaySource: (StreamSource) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF070907)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CinarMagnetTorrentCard(
                titleHint = titleHint,
                onPlaySource = { src ->
                    onDismiss()
                    onPlaySource(src)
                }
            )
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
fun CinarMagnetTorrentCard(
    titleHint: String = "",
    modifier: Modifier = Modifier,
    onPlaySource: (StreamSource) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var magnetInput by remember { mutableStateOf("") }
    var statusError by remember { mutableStateOf<String?>(null) }
    var isInspecting by remember { mutableStateOf(false) }
    var inspected by remember { mutableStateOf<TorrentInspectResult?>(null) }

    val invalidMagnetMsg = CinarStrings.t(
        "أدخل رابط Magnet صالح يبدأ بـ magnet:?xt=urn:btih:",
        "Enter a valid magnet link starting with magnet:?xt=urn:btih:"
    )
    val badFileMsg = CinarStrings.t(
        "تعذر قراءة الملف — اختر ملف .torrent صالح (أقل من 5MB)",
        "Could not read file — pick a valid .torrent file under 5MB"
    )
    val noVideoMsg = CinarStrings.t(
        "لم يُعثر على ملفات فيديو داخل ملف التورنت.",
        "No playable video files found inside this torrent."
    )
    val pastedInvalidMsg = CinarStrings.t(
        "الحافظة لا تحتوي على رابط Magnet صالح",
        "Clipboard does not contain a valid magnet link"
    )

    val torrentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        statusError = null
        inspected = null
        isInspecting = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val fileName = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                        if (c.moveToFirst()) c.getString(0) else null
                    } ?: "local.torrent"
                    val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
                        val buffer = stream.readBytes()
                        if (buffer.size > MAX_TORRENT_BYTES) error("File too large")
                        buffer
                    } ?: error("Empty stream")
                    // Basic bencoded dictionary check (`d` prefix) or .torrent extension
                    if (bytes.isEmpty() || (bytes[0].toInt().toChar() != 'd' && !fileName.endsWith(".torrent", true))) {
                        error("Invalid torrent format")
                    }
                    bytes
                }.mapCatching { bytes ->
                    TorrentEngine.inspectTorrentFile(bytes).getOrThrow()
                }
            }
            isInspecting = false
            result.onSuccess { res ->
                if (res.files.isEmpty()) {
                    statusError = noVideoMsg
                } else {
                    inspected = res
                }
            }.onFailure { err ->
                statusError = err.localizedMessage?.takeIf { it.isNotBlank() } ?: badFileMsg
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF090B09),
        border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.28f)),
        modifier = modifier.fillMaxWidth().testTag("magnet_torrent_opener_card")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Link, contentDescription = null, tint = CinarChampagneGold, modifier = Modifier.size(20.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = CinarStrings.t("فتح رابط Magnet أو ملف .torrent", "Open Magnet or .torrent File"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CinarPureWhite
                    )
                    Text(
                        text = CinarStrings.t(
                            "شغّل أي رابط تورنت أو ملف محلي مباشرة في مشغل سينار مع اختيار الحلقة أو الفيلم.",
                            "Stream any magnet URI or local .torrent directly in CINAR with video file selection."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = CinarWarmStone.copy(alpha = 0.8f)
                    )
                }
            }

            OutlinedTextField(
                value = magnetInput,
                onValueChange = {
                    magnetInput = it
                    statusError = null
                },
                singleLine = true,
                placeholder = {
                    Text("magnet:?xt=urn:btih:...", fontSize = 12.sp, color = CinarWarmStone.copy(alpha = 0.55f))
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CinarOliveSoft,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                    focusedTextColor = CinarPureWhite,
                    unfocusedTextColor = CinarPureWhite,
                    focusedContainerColor = Color(0xFF0D100D),
                    unfocusedContainerColor = Color(0xFF0D100D)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("magnet_link_input")
            )
            com.example.ui.screens.CinarStreamLinkTypeBadge(rawUrl = magnetInput)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = {
                        val pasted = clipboard.getText()?.text?.trim().orEmpty()
                        if (pasted.startsWith("magnet:", ignoreCase = true) && TorrentPieceScheduler.extractInfoHash(pasted) != null) {
                            magnetInput = pasted
                            statusError = null
                        } else {
                            statusError = pastedInvalidMsg
                        }
                    },
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF121612),
                    border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.34f)),
                    modifier = Modifier.height(48.dp).testTag("magnet_paste_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(Icons.Rounded.ContentPaste, contentDescription = null, tint = CinarOliveSoft, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(CinarStrings.t("لصق", "Paste"), color = CinarPureWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Surface(
                    onClick = {
                        torrentPickerLauncher.launch(arrayOf("application/x-bittorrent", "application/octet-stream", "*/*"))
                    },
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF121612),
                    border = BorderStroke(1.dp, CinarChampagneGold.copy(alpha = 0.38f)),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("pick_torrent_file_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        if (isInspecting) {
                            CircularProgressIndicator(color = CinarChampagneGold, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        } else {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = CinarChampagneGold, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            CinarStrings.t("ملف .torrent", "Pick .torrent"),
                            color = CinarPureWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    onClick = {
                        val trimmed = magnetInput.trim()
                        val hash = TorrentPieceScheduler.extractInfoHash(trimmed)
                        if (trimmed.startsWith("magnet:", ignoreCase = true) && hash != null) {
                            statusError = null
                            onPlaySource(
                                StreamSource(
                                    id = "magnet_$hash",
                                    name = titleHint.ifBlank { "Magnet • ${hash.take(8).uppercase(Locale.US)}" },
                                    url = trimmed,
                                    addonName = "Magnet P2P",
                                    quality = "P2P",
                                    isTorrent = true,
                                    infoHash = hash
                                )
                            )
                        } else {
                            statusError = invalidMagnetMsg
                        }
                    },
                    shape = RoundedCornerShape(50),
                    color = CinarOliveDeep,
                    border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.72f)),
                    modifier = Modifier.height(48.dp).testTag("play_magnet_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = CinarPureWhite, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(CinarStrings.t("تشغيل", "Play"), color = CinarPureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            statusError?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = CinarDanger
                )
            }

            inspected?.let { info ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${info.torrentName} • ${info.files.size} ${CinarStrings.t("ملفات فيديو", "video files")}",
                        style = MaterialTheme.typography.labelLarge,
                        color = CinarChampagneGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    info.files.take(12).forEach { file ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF101410))
                                .clickable {
                                    onPlaySource(
                                        StreamSource(
                                            id = "torrent_file_${info.infoHash}_${file.index}",
                                            name = file.name,
                                            url = "${info.tokenUri}#file=${file.index}",
                                            addonName = "Local .torrent",
                                            quality = "P2P",
                                            sizeBytes = file.sizeBytes,
                                            sizeLabel = formatBytesCompact(file.sizeBytes),
                                            isTorrent = true,
                                            infoHash = info.infoHash,
                                            fileIdx = file.index
                                        )
                                    )
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Movie, contentDescription = null, tint = CinarOliveSoft, modifier = Modifier.size(18.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = file.name,
                                    color = CinarPureWhite,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formatBytesCompact(file.sizeBytes),
                                    color = CinarWarmStone.copy(alpha = 0.78f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Icon(Icons.Rounded.PlayArrow, contentDescription = CinarStrings.t("تشغيل الملف", "Play file"), tint = CinarChampagneGold, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}

private fun formatBytesCompact(bytes: Long): String {
    val gb = bytes / (1024.0 * 1024.0 * 1024.0)
    return if (gb >= 1.0) String.format(Locale.US, "%.2f GB", gb)
    else String.format(Locale.US, "%.0f MB", bytes / (1024.0 * 1024.0))
}
