package com.example.ui.components

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.graphics.Color as AndroidColor
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.core.CinarStrings
import com.example.core.UiState
import com.example.ui.theme.CinarChampagneGold
import com.example.ui.theme.CinarOliveDeep
import com.example.ui.theme.CinarOliveMuted
import com.example.ui.theme.CinarOliveSoft
import com.example.ui.theme.CinarPureWhite
import com.example.ui.theme.CinarWarmStone

/**
 * Extracts a clean 11-character YouTube video ID from standard watch, short, embed, or nocookie URLs.
 */
fun extractYouTubeVideoId(url: String?): String? {
    val clean = url?.trim().orEmpty()
    if (clean.isBlank()) return null
    if (Regex("^[A-Za-z0-9_-]{11}$").matches(clean)) return clean
    val patterns = listOf(
        Regex("[?&]v=([A-Za-z0-9_-]{11})"),
        Regex("youtu\\.be/([A-Za-z0-9_-]{11})"),
        Regex("youtube(?:-nocookie)?\\.com/embed/([A-Za-z0-9_-]{11})"),
        Regex("youtube\\.com/shorts/([A-Za-z0-9_-]{11})")
    )
    for (pattern in patterns) {
        val id = pattern.find(clean)?.groupValues?.getOrNull(1)
        if (!id.isNullOrBlank()) return id
    }
    return null
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Official in-app Trailer viewer framed in Glossy Obsidian with Royal Crimson & Gold halo,
 * embedded privacy-enhanced YouTube player, landscape fullscreen toggle, and external YouTube fallback.
 */
@Composable
fun CinarTrailerSheet(
    visible: Boolean,
    title: String,
    trailerState: UiState<String>,
    onDismiss: () -> Unit,
    onOpenExternal: (String) -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.94f),
        exit = fadeOut() + scaleOut(targetScale = 0.94f)
    ) {
        val context = LocalContext.current
        val activity = remember(context) { context.findActivity() }
        var isFullscreen by remember { mutableStateOf(false) }

        DisposableEffect(isFullscreen) {
            if (isFullscreen) {
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            } else {
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
            onDispose {
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }

        BackHandler(enabled = visible) {
            if (isFullscreen) {
                isFullscreen = false
            } else {
                onDismiss()
            }
        }

        val resolvedUrl = (trailerState as? UiState.Success)?.data
        val videoId = remember(resolvedUrl) { extractYouTubeVideoId(resolvedUrl) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xEB020204))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { if (!isFullscreen) onDismiss() }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isFullscreen && videoId != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                ) {
                    YouTubeEmbedPlayer(
                        videoId = videoId,
                        modifier = Modifier.fillMaxSize(),
                        onOpenExternal = { resolvedUrl?.let(onOpenExternal) }
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .align(Alignment.TopCenter),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xCC06060A),
                            border = BorderStroke(1.dp, CinarWarmStone.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge,
                                color = CinarPureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xCC06060A),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                            ) {
                                IconButton(
                                    onClick = { isFullscreen = false },
                                    modifier = Modifier.testTag("trailer_exit_fullscreen_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FullscreenExit,
                                        contentDescription = CinarStrings.t("إنهاء ملء الشاشة", "Exit Fullscreen"),
                                        tint = CinarPureWhite
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color(0xCC06060A),
                                border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.6f))
                            ) {
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.testTag("trailer_close_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = CinarStrings.t("إغلاق", "Close"),
                                        tint = CinarPureWhite
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Matte Obsidian Sheet Card with Faded Olive & Warm Stone Halo
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .navigationBarsPadding()
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(CinarOliveMuted.copy(alpha = 0.28f), Color.Transparent),
                                    center = Offset(size.width * 0.22f, size.height * 0.12f),
                                    radius = size.maxDimension * 0.7f
                                )
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(CinarWarmStone.copy(alpha = 0.16f), Color.Transparent),
                                    center = Offset(size.width * 0.82f, size.height * 0.85f),
                                    radius = size.maxDimension * 0.65f
                                )
                            )
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                ) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = Color(0xF50B0C0B),
                        shadowElevation = 24.dp,
                        border = BorderStroke(
                            1.15.dp,
                            Brush.linearGradient(
                                listOf(
                                    CinarWarmStone.copy(alpha = 0.42f),
                                    Color.White.copy(alpha = 0.20f),
                                    CinarOliveSoft.copy(alpha = 0.55f)
                                )
                            )
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            CinarOliveMuted.copy(alpha = 0.12f),
                                            Color.Transparent,
                                            CinarWarmStone.copy(alpha = 0.04f)
                                        )
                                    )
                                )
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(CinarOliveMuted, CinarWarmStone.copy(alpha = 0.85f))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayCircle,
                                        contentDescription = null,
                                        tint = CinarPureWhite,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = CinarStrings.t("الإعلان الرسمي", "OFFICIAL TRAILER"),
                                        style = MaterialTheme.typography.labelMedium,
                                        letterSpacing = 1.6.sp,
                                        color = CinarChampagneGold
                                    )
                                    Text(
                                        text = title,
                                        style = cinarRoyalGlowText(
                                            MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            crimsonAlpha = 0.55f
                                        ),
                                        color = CinarPureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.testTag("trailer_close_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = CinarStrings.t("إغلاق", "Close"),
                                        tint = CinarPureWhite
                                    )
                                }
                            }

                            // Video Stage
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color(0xFF040406))
                                    .border(
                                        1.dp,
                                        Brush.linearGradient(
                                            listOf(
                                                Color.White.copy(alpha = 0.24f),
                                                CinarOliveSoft.copy(alpha = 0.35f)
                                            )
                                        ),
                                        RoundedCornerShape(20.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                when (trailerState) {
                                    is UiState.Loading, UiState.Idle -> {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                color = CinarChampagneGold,
                                                trackColor = CinarOliveDeep.copy(alpha = 0.65f),
                                                modifier = Modifier.size(34.dp)
                                            )
                                            Text(
                                                text = CinarStrings.t(
                                                    "جارٍ البحث عن الإعلان الرسمي...",
                                                    "Loading official trailer..."
                                                ),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White.copy(alpha = 0.78f)
                                            )
                                        }
                                    }

                                    is UiState.Error -> {
                                        Column(
                                            modifier = Modifier.padding(20.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.VideoLibrary,
                                                contentDescription = null,
                                                tint = CinarOliveSoft,
                                                modifier = Modifier.size(32.dp)
                                            )
                                            Text(
                                                text = trailerState.message,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = CinarPureWhite,
                                                textAlign = TextAlign.Center
                                            )
                                            if (trailerState.suggestion.isNotBlank()) {
                                                Text(
                                                    text = trailerState.suggestion,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CinarChampagneGold.copy(alpha = 0.85f),
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }

                                    is UiState.Success -> {
                                        if (videoId != null) {
                                            YouTubeEmbedPlayer(
                                                videoId = videoId,
                                                modifier = Modifier.fillMaxSize(),
                                                onOpenExternal = { onOpenExternal(trailerState.data) }
                                            )
                                        } else {
                                            Column(
                                                modifier = Modifier.padding(18.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.OpenInNew,
                                                    contentDescription = null,
                                                    tint = CinarChampagneGold,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                                Text(
                                                    text = CinarStrings.t(
                                                        "الإعلان متاح عبر الرابط الخارجي",
                                                        "Trailer opens externally"
                                                    ),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = CinarPureWhite,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Action Controls
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (videoId != null) {
                                    Surface(
                                        onClick = { isFullscreen = true },
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFF14141B),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("trailer_fullscreen_btn")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                            modifier = Modifier.padding(horizontal = 14.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Fullscreen,
                                                contentDescription = null,
                                                tint = CinarPureWhite,
                                                modifier = Modifier.size(19.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = CinarStrings.t("ملء الشاشة", "Fullscreen"),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = CinarPureWhite,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                                if (!resolvedUrl.isNullOrBlank()) {
                                    Surface(
                                        onClick = { onOpenExternal(resolvedUrl) },
                                        shape = RoundedCornerShape(50),
                                        color = CinarOliveDeep.copy(alpha = 0.72f),
                                        border = BorderStroke(1.dp, CinarOliveSoft.copy(alpha = 0.72f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("trailer_open_youtube_btn")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                            modifier = Modifier.padding(horizontal = 14.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.OpenInNew,
                                                contentDescription = null,
                                                tint = CinarChampagneGold,
                                                modifier = Modifier.size(17.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = CinarStrings.t("فتح في YouTube", "Open in YouTube"),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = CinarPureWhite,
                                                maxLines = 1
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
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YouTubeEmbedPlayer(
    videoId: String,
    modifier: Modifier = Modifier,
    onOpenExternal: () -> Unit
) {
    var pageLoading by remember(videoId) { mutableStateOf(true) }
    var loadError by remember(videoId) { mutableStateOf(false) }

    val embedHtml = remember(videoId) {
        """
        <!DOCTYPE html>
        <html>
          <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0"/>
            <style>
              html, body { margin:0; padding:0; background:#000000; width:100%; height:100%; overflow:hidden; }
              iframe { position:absolute; top:0; left:0; width:100%; height:100%; border:0; }
            </style>
          </head>
          <body>
            <iframe
              src="https://www.youtube-nocookie.com/embed/$videoId?autoplay=1&rel=0&playsinline=1&modestbranding=1&iv_load_policy=3"
              allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; fullscreen"
              allowfullscreen>
            </iframe>
          </body>
        </html>
        """.trimIndent()
    }

    Box(modifier = modifier.background(Color.Black)) {
        if (loadError) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = CinarStrings.t(
                        "تعذر تضمين الفيديو داخل التطبيق",
                        "Video embedding is restricted"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CinarPureWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Surface(
                    onClick = onOpenExternal,
                    shape = RoundedCornerShape(50),
                    color = CinarOliveMuted,
                    modifier = Modifier.height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    ) {
                        Icon(Icons.Rounded.OpenInNew, null, tint = CinarPureWhite, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            CinarStrings.t("فتح في YouTube", "Open in YouTube"),
                            color = CinarPureWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        setBackgroundColor(AndroidColor.BLACK)
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        webChromeClient = WebChromeClient()
                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                pageLoading = false
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                if (request?.isForMainFrame == true) {
                                    pageLoading = false
                                    loadError = true
                                }
                            }
                        }
                        loadDataWithBaseURL(
                            "https://www.youtube-nocookie.com",
                            embedHtml,
                            "text/html",
                            "utf-8",
                            null
                        )
                    }
                },
                update = { webView ->
                    if (webView.tag != videoId) {
                        webView.tag = videoId
                        pageLoading = true
                        loadError = false
                        webView.loadDataWithBaseURL(
                            "https://www.youtube-nocookie.com",
                            embedHtml,
                            "text/html",
                            "utf-8",
                            null
                        )
                    }
                },
                onRelease = { webView ->
                    webView.stopLoading()
                    webView.loadUrl("about:blank")
                    webView.destroy()
                }
            )
            if (pageLoading) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color(0x99040406)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = CinarChampagneGold,
                        trackColor = CinarOliveDeep.copy(alpha = 0.65f),
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
    }
}
