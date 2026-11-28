package com.example.ui.components

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TabletAndroid
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.ConsoleEntry
import com.example.ui.ConsoleLevel
import com.example.ui.PreviewViewport
import com.example.ui.theme.ForgeAmber
import com.example.ui.theme.ForgeCyan
import com.example.ui.theme.ForgeEmerald
import com.example.ui.theme.ForgeRose
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalEditorPalette
import kotlinx.coroutines.flow.SharedFlow

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserPreviewPane(
    previewUrl: String?,
    reloadTrigger: Int,
    viewport: PreviewViewport,
    onViewportChange: (PreviewViewport) -> Unit,
    onReload: () -> Unit,
    onOpenInExternalBrowser: () -> Unit,
    onCopyUrl: (String) -> Unit,
    onConsoleMessage: (ConsoleLevel, String) -> Unit,
    jsEvalEvents: SharedFlow<String>,
    modifier: Modifier = Modifier
) {
    val palette = LocalEditorPalette.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var currentLoadedUrl by remember(previewUrl) { mutableStateOf(previewUrl ?: "") }

    LaunchedEffect(reloadTrigger, previewUrl) {
        val target = previewUrl
        if (target != null && webViewRef != null) {
            webViewRef?.loadUrl(target)
            currentLoadedUrl = target
        }
    }

    LaunchedEffect(jsEvalEvents) {
        jsEvalEvents.collect { expr ->
            webViewRef?.evaluateJavascript(expr) { result ->
                if (!result.isNullOrEmpty() && result != "null") {
                    onConsoleMessage(ConsoleLevel.RESULT, result)
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        // Browser Address & Action Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surface)
                .border(1.dp, palette.borderColor)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.background)
                        .border(1.dp, palette.borderColor, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = previewUrl ?: "Menyiapkan server lokal...",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (previewUrl != null) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Salin URL Server",
                            tint = palette.textSecondary,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { onCopyUrl(previewUrl) }
                        )
                    }
                }

                IconButton(
                    onClick = onReload,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("preview_reload_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Muat Ulang Pratinjau",
                        tint = palette.textPrimary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Responsive viewport switcher
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    PreviewViewport.entries.forEach { vp ->
                        val selected = vp == viewport
                        val icon = when (vp) {
                            PreviewViewport.MOBILE -> Icons.Default.PhoneAndroid
                            PreviewViewport.TABLET -> Icons.Default.TabletAndroid
                            PreviewViewport.DESKTOP -> Icons.Default.DesktopWindows
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) palette.accent.copy(alpha = 0.2f) else palette.surfaceElevated)
                                .border(
                                    1.dp,
                                    if (selected) palette.accent else palette.borderColor,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { onViewportChange(vp) }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = vp.label,
                                tint = if (selected) palette.accent else palette.textSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = vp.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) palette.accent else palette.textSecondary
                            )
                        }
                    }
                }

                // External Browser Launch Button
                Button(
                    onClick = onOpenInExternalBrowser,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = if (palette.isDark) Color(0xFF0A0E17) else Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("open_in_browser_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Buka di Browser",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Viewport container
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF060911)),
            contentAlignment = Alignment.TopCenter
        ) {
            val frameModifier = if (viewport.maxWidthDp != null) {
                Modifier
                    .widthIn(max = viewport.maxWidthDp.dp)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, palette.borderColor, RoundedCornerShape(12.dp))
            } else {
                Modifier.fillMaxSize()
            }

            Box(modifier = frameModifier) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                allowFileAccess = true
                                builtInZoomControls = true
                                displayZoomControls = false
                                useWideViewPort = true
                                loadWithOverviewMode = true
                                cacheMode = WebSettings.LOAD_NO_CACHE
                            }
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean = false
                            }
                            webChromeClient = object : WebChromeClient() {
                                override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                                    if (consoleMessage != null) {
                                        val level = when (consoleMessage.messageLevel()) {
                                            ConsoleMessage.MessageLevel.ERROR -> ConsoleLevel.ERROR
                                            ConsoleMessage.MessageLevel.WARNING -> ConsoleLevel.WARN
                                            ConsoleMessage.MessageLevel.TIP -> ConsoleLevel.INFO
                                            else -> ConsoleLevel.LOG
                                        }
                                        val msg = "${consoleMessage.message()} (baris ${consoleMessage.lineNumber()})"
                                        onConsoleMessage(level, msg)
                                    }
                                    return true
                                }
                            }
                            webViewRef = this
                            previewUrl?.let { loadUrl(it) }
                        }
                    },
                    update = { view ->
                        webViewRef = view
                    }
                )
            }
        }
    }
}

@Composable
fun ConsoleDevToolsPane(
    logs: List<ConsoleEntry>,
    onClear: () -> Unit,
    onEvaluateJs: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalEditorPalette.current
    var jsCommand by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surface)
                .border(1.dp, palette.borderColor)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Terminal,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Konsol JavaScript & Log (${logs.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary
                )
            }

            IconButton(
                onClick = onClear,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("clear_console_button")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteSweep,
                    contentDescription = "Bersihkan Konsol",
                    tint = palette.textSecondary
                )
            }
        }

        if (logs.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Terminal,
                        contentDescription = null,
                        tint = palette.gutterText,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Belum ada log konsol.\nJalankan pratinjau HTML/JS atau ketik perintah JS di bawah.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(logs, key = { it.id }) { entry ->
                    val color = when (entry.level) {
                        ConsoleLevel.ERROR -> ForgeRose
                        ConsoleLevel.WARN -> ForgeAmber
                        ConsoleLevel.INFO -> ForgeCyan
                        ConsoleLevel.RESULT -> ForgeEmerald
                        ConsoleLevel.LOG -> palette.textPrimary
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(palette.surface)
                            .border(1.dp, palette.borderColor, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = entry.timestamp,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            color = palette.gutterText,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = entry.message,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            color = color,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Interactive JS Eval Input
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surface)
                .border(1.dp, palette.borderColor)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = ">",
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                color = palette.accent,
                modifier = Modifier.padding(end = 8.dp)
            )
            BasicTextField(
                value = jsCommand,
                onValueChange = { jsCommand = it },
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 13.sp,
                    color = palette.textPrimary
                ),
                cursorBrush = SolidColor(palette.accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (jsCommand.isNotBlank()) {
                            onEvaluateJs(jsCommand)
                            jsCommand = ""
                        }
                    }
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("console_js_input"),
                decorationBox = { inner ->
                    if (jsCommand.isEmpty()) {
                        Text(
                            text = "Evaluasi JavaScript (mis. 2 + 2 atau document.title)...",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            color = palette.gutterText
                        )
                    }
                    inner()
                }
            )
            IconButton(
                onClick = {
                    if (jsCommand.isNotBlank()) {
                        onEvaluateJs(jsCommand)
                        jsCommand = ""
                    }
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("console_eval_send")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Jalankan JS",
                    tint = palette.accent
                )
            }
        }
    }
}
