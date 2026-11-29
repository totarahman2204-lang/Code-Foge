package com.example.ui

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.provider.Settings
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.preview.LocalPreviewServer
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File

private class TotaAndroidBridge(
    private val onRequestOpen: () -> Unit,
    private val onRequestSave: (String, String) -> Unit,
    private val onAutoSave: (String, String) -> Unit,
    private val onOpenBrowser: (String, String) -> Unit
) {
    @JavascriptInterface
    fun requestOpenFile() {
        onRequestOpen()
    }

    @JavascriptInterface
    fun requestSaveFile(fileName: String, content: String) {
        onRequestSave(fileName, content)
    }

    @JavascriptInterface
    fun autoSaveBackup(fileName: String, content: String) {
        onAutoSave(fileName, content)
    }

    @JavascriptInterface
    fun openInExternalBrowser(htmlContent: String, fileName: String) {
        onOpenBrowser(htmlContent, fileName)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun TotaStudioIdeScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val previewServer = remember { LocalPreviewServer() }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var pendingSaveContent by remember { mutableStateOf<String?>(null) }
    var pendingSaveFileName by remember { mutableStateOf("untitled.txt") }
    var fileChooserCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }

    // Runtime permissions state (Notifications on API 33+, Legacy Write Storage on API <= 28)
    val requiredPermissions = remember {
        buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
                add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }
    }

    var missingPermissions by remember {
        mutableStateOf(
            requiredPermissions.filter { perm ->
                ContextCompat.checkSelfPermission(context, perm) != PackageManager.PERMISSION_GRANTED
            }
        )
    }
    var showPermissionBanner by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val stillMissing = result.filterValues { granted -> !granted }.keys.toList()
        missingPermissions = stillMissing
        showPermissionBanner = stillMissing.isNotEmpty()
    }

    // Start local HTTP server and request required runtime permissions on launch
    DisposableEffect(Unit) {
        previewServer.start()
        onDispose { previewServer.stop() }
    }

    LaunchedEffect(Unit) {
        if (missingPermissions.isNotEmpty()) {
            permissionLauncher.launch(missingPermissions.toTypedArray())
        }
    }

    // SAF OpenDocument (for AndroidBridge.requestOpenFile)
    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val name = resolveDisplayName(context, uri) ?: "file.txt"
                val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                val jsName = JSONObject.quote(name)
                val jsContent = JSONObject.quote(text)
                webViewRef?.evaluateJavascript("window.__onAndroidFileOpened($jsName, $jsContent);", null)
            } catch (e: Exception) {
                scope.launch { snackbarHostState.showSnackbar("Gagal membaca file: ${e.message}") }
            }
        }
    }

    // SAF CreateDocument (for AndroidBridge.requestSaveFile)
    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/*")
    ) { uri ->
        val content = pendingSaveContent
        val fileName = pendingSaveFileName
        pendingSaveContent = null
        if (uri != null && content != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(content) }
                val jsName = JSONObject.quote(resolveDisplayName(context, uri) ?: fileName)
                webViewRef?.evaluateJavascript("window.__onAndroidFileSaved($jsName);", null)
            } catch (e: Exception) {
                scope.launch { snackbarHostState.showSnackbar("Gagal menyimpan file: ${e.message}") }
            }
        }
    }

    // Standard WebView <input type="file"> chooser
    val webFileChooserLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        fileChooserCallback?.onReceiveValue(uris.toTypedArray())
        fileChooserCallback = null
    }

    BackHandler {
        val wv = webViewRef
        if (wv != null) {
            wv.evaluateJavascript("window.__handleAndroidBack ? window.__handleAndroidBack() : false") { result ->
                if (result != "true") {
                    (context as? Activity)?.finish()
                }
            }
        } else {
            (context as? Activity)?.finish()
        }
    }

    Scaffold(
        containerColor = Color(0xFF0F1117),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Optional Permission Prompt Banner if user declined runtime permissions
            AnimatedVisibility(visible = showPermissionBanner && missingPermissions.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1A1E29))
                        .border(1.dp, Color(0xFF262B38))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                Icons.Default.NotificationsActive
                            } else {
                                Icons.Default.Security
                            },
                            contentDescription = "Izin Aplikasi",
                            tint = Color(0xFF3B82F6),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Izinkan notifikasi & penyimpanan untuk Auto-Save optimal.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE2E8F0)
                        )
                    }
                    Row {
                        TextButton(
                            onClick = {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                                context.startActivity(intent)
                            }
                        ) {
                            Text("Pengaturan", color = Color(0xFF94A3B8))
                        }
                        Button(
                            onClick = { permissionLauncher.launch(missingPermissions.toTypedArray()) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("grant_permissions_button")
                        ) {
                            Text("Izinkan")
                        }
                    }
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                AndroidView(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("tota_studio_webview"),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            setBackgroundColor(android.graphics.Color.parseColor("#0F1117"))
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                allowFileAccess = true
                                allowContentAccess = true
                                databaseEnabled = true
                                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                useWideViewPort = true
                                loadWithOverviewMode = true
                            }

                            addJavascriptInterface(
                                TotaAndroidBridge(
                                    onRequestOpen = {
                                        post { openDocumentLauncher.launch(arrayOf("*/*")) }
                                    },
                                    onRequestSave = { name, content ->
                                        post {
                                            pendingSaveFileName = name
                                            pendingSaveContent = content
                                            createDocumentLauncher.launch(name)
                                        }
                                    },
                                    onAutoSave = { name, content ->
                                        try {
                                            val dir = File(ctx.filesDir, "autosave").apply { mkdirs() }
                                            File(dir, name.replace("/", "_")).writeText(content, Charsets.UTF_8)
                                        } catch (_: Exception) {
                                        }
                                    },
                                    onOpenBrowser = { htmlContent, _ ->
                                        post {
                                            try {
                                                val previewDir = File(ctx.filesDir, "browser_preview").apply { mkdirs() }
                                                File(previewDir, "index.html").writeText(htmlContent, Charsets.UTF_8)
                                                previewServer.updateTarget(previewDir, "index.html")
                                                val url = previewServer.buildPreviewUrl("index.html")
                                                if (url != null) {
                                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    }
                                                    ctx.startActivity(intent)
                                                } else {
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar("Server pratinjau lokal belum siap.")
                                                    }
                                                }
                                            } catch (e: Exception) {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Gagal membuka browser: ${e.message}")
                                                }
                                            }
                                        }
                                    }
                                ),
                                "AndroidBridge"
                            )

                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean = false
                            }

                            webChromeClient = object : WebChromeClient() {
                                override fun onShowFileChooser(
                                    webView: WebView?,
                                    callback: ValueCallback<Array<Uri>>?,
                                    fileChooserParams: FileChooserParams?
                                ): Boolean {
                                    fileChooserCallback?.onReceiveValue(null)
                                    fileChooserCallback = callback
                                    val mimeTypes = fileChooserParams?.acceptTypes
                                        ?.filter { it.isNotBlank() }
                                        ?.toTypedArray()
                                        ?.ifEmpty { arrayOf("*/*") }
                                        ?: arrayOf("*/*")
                                    webFileChooserLauncher.launch(mimeTypes)
                                    return true
                                }
                            }

                            webViewRef = this
                            loadUrl("file:///android_asset/tota_studio_code.html")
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

private fun resolveDisplayName(context: Context, uri: Uri): String? {
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (idx != -1 && cursor.moveToFirst()) {
            return cursor.getString(idx)
        }
    }
    return uri.lastPathSegment?.substringAfterLast('/')
}
