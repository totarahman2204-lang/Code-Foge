package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerticalSplit
import androidx.compose.material.icons.filled.Web
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.CodeFileEntity
import com.example.domain.CodeLanguage
import com.example.domain.LanguageRegistry
import com.example.ui.EditorViewModel
import com.example.ui.WorkspaceMode
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalEditorPalette
import kotlinx.coroutines.launch

@Composable
fun CodeForgeWorkspaceScreen(viewModel: EditorViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = LocalEditorPalette.current
    val snackbarHostState = remember { SnackbarHostState() }

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val activeProject by viewModel.activeProject.collectAsStateWithLifecycle()
    val projectFiles by viewModel.projectFiles.collectAsStateWithLifecycle()
    val activeFile by viewModel.activeFile.collectAsStateWithLifecycle()
    val activeLanguage by viewModel.activeLanguage.collectAsStateWithLifecycle()
    val editorValue by viewModel.editorValue.collectAsStateWithLifecycle()
    val dirtyFileIds by viewModel.dirtyFileIds.collectAsStateWithLifecycle()
    val diagnostics by viewModel.diagnostics.collectAsStateWithLifecycle()
    val canUndo by viewModel.canUndo.collectAsStateWithLifecycle()
    val canRedo by viewModel.canRedo.collectAsStateWithLifecycle()
    val findReplace by viewModel.findReplace.collectAsStateWithLifecycle()
    val workspaceMode by viewModel.workspaceMode.collectAsStateWithLifecycle()
    val isSplitEnabled by viewModel.isSplitPreviewEnabled.collectAsStateWithLifecycle()
    val previewViewport by viewModel.previewViewport.collectAsStateWithLifecycle()
    val previewUrl by viewModel.previewUrl.collectAsStateWithLifecycle()
    val previewReloadTrigger by viewModel.previewReloadTrigger.collectAsStateWithLifecycle()
    val consoleLogs by viewModel.consoleLogs.collectAsStateWithLifecycle()

    var showNewProjectSheet by remember { mutableStateOf(false) }
    var showNewFileSheet by remember { mutableStateOf(false) }
    var preselectedLangForNewFile by remember { mutableStateOf<CodeLanguage?>(null) }
    var showAllLanguagesSheet by remember { mutableStateOf(false) }
    var showSnippetsSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showGoToLineDialog by remember { mutableStateOf(false) }
    var fileToRename by remember { mutableStateOf<CodeFileEntity?>(null) }
    var filePendingExport by remember { mutableStateOf<CodeFileEntity?>(null) }
    var showMoreMenu by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    // SAF OpenDocument (Zero storage permissions)
    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val fileName = resolveFileName(context, uri) ?: "imported.txt"
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                viewModel.importExternalFile(fileName, content)
            } catch (e: Exception) {
                viewModel.notifyMessage("Gagal mengimpor file: ${e.message}")
            }
        }
    }

    // SAF CreateDocument for exporting files
    val exportFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/*")
    ) { uri: Uri? ->
        val target = filePendingExport ?: activeFile
        if (uri != null && target != null) {
            try {
                val content = if (target.id == activeFile?.id) editorValue.text else target.content
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(content) }
                viewModel.notifyMessage("Berhasil mengekspor ${target.name}")
            } catch (e: Exception) {
                viewModel.notifyMessage("Gagal mengekspor file: ${e.message}")
            }
        }
        filePendingExport = null
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val openInExternalBrowser: () -> Unit = {
        scope.launch {
            val url = viewModel.prepareExternalBrowserUrl()
            if (url != null) {
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                } catch (_: Exception) {
                    copyTextToClipboard(context, url)
                    viewModel.notifyMessage("Browser tidak ditemukan; URL disalin: $url")
                }
            } else {
                viewModel.notifyMessage("Server pratinjau sedang disiapkan...")
            }
        }
    }

    // Handle Back cleanly for Drawer -> FindReplace -> Preview/Console
    BackHandler(enabled = drawerState.isOpen || findReplace.isVisible || workspaceMode != WorkspaceMode.EDITOR) {
        when {
            drawerState.isOpen -> scope.launch { drawerState.close() }
            findReplace.isVisible -> viewModel.toggleFindReplace(false)
            workspaceMode != WorkspaceMode.EDITOR -> viewModel.setWorkspaceMode(WorkspaceMode.EDITOR)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedScreen = maxWidth >= 840.dp

        val mainWorkspaceContent: @Composable () -> Unit = {
            Scaffold(
                containerColor = palette.background,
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
                    // Top IDE Toolbar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.surface)
                            .border(1.dp, palette.borderColor)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isExpandedScreen) {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("open_explorer_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "Buka Penjelajah File",
                                    tint = palette.textPrimary
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 6.dp)
                        ) {
                            Text(
                                text = activeFile?.name ?: "CodeForge",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = activeProject?.name ?: "Ruang Kerja",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Primary Play / Preview button
                        IconButton(
                            onClick = { viewModel.openPreview() },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("run_preview_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Jalankan Pratinjau",
                                tint = palette.accent
                            )
                        }

                        // Open Directly in External Browser button
                        IconButton(
                            onClick = openInExternalBrowser,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("top_open_browser_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = "Buka di Browser Eksternal",
                                tint = palette.textPrimary
                            )
                        }

                        if (isExpandedScreen) {
                            IconButton(
                                onClick = { viewModel.toggleSplitPreview() },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("toggle_split_preview_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerticalSplit,
                                    contentDescription = "Mode Layar Terbagi",
                                    tint = if (isSplitEnabled) palette.accent else palette.textSecondary
                                )
                            }
                        }

                        IconButton(
                            onClick = { viewModel.toggleFindReplace() },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("top_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Cari & Ganti",
                                tint = if (findReplace.isVisible) palette.accent else palette.textSecondary
                            )
                        }

                        Box {
                            IconButton(
                                onClick = { showMoreMenu = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("top_more_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Menu Lainnya",
                                    tint = palette.textSecondary
                                )
                            }
                            DropdownMenu(
                                expanded = showMoreMenu,
                                onDismissRequest = { showMoreMenu = false }
                            ) {
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Default.Save, null) },
                                    text = { Text("Simpan File") },
                                    onClick = {
                                        showMoreMenu = false
                                        viewModel.saveCurrentFileNow()
                                    }
                                )
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Default.ContentCopy, null) },
                                    text = { Text("Duplikasi Baris") },
                                    onClick = {
                                        showMoreMenu = false
                                        viewModel.duplicateCurrentLine()
                                    }
                                )
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Default.Code, null) },
                                    text = { Text("Lompat ke Baris...") },
                                    onClick = {
                                        showMoreMenu = false
                                        showGoToLineDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Default.Download, null) },
                                    text = { Text("Ekspor File...") },
                                    onClick = {
                                        showMoreMenu = false
                                        activeFile?.let {
                                            filePendingExport = it
                                            exportFileLauncher.launch(it.name)
                                        }
                                    }
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Default.Settings, null) },
                                    text = { Text("Pengaturan Editor") },
                                    onClick = {
                                        showMoreMenu = false
                                        showSettingsSheet = true
                                    }
                                )
                            }
                        }
                    }

                    // Open File Tabs Strip
                    val openTabs = remember(projectFiles, activeFile?.id) {
                        projectFiles.filter { it.isOpen || it.id == activeFile?.id }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.surface)
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        openTabs.forEach { file ->
                            val isSelected = file.id == activeFile?.id
                            val isDirty = file.id in dirtyFileIds
                            val lang = LanguageRegistry.byId(file.languageId)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) palette.background else palette.surfaceElevated)
                                    .border(
                                        1.dp,
                                        if (isSelected) palette.accent else palette.borderColor,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.selectFile(file) }
                                    .padding(start = 10.dp, end = 6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(lang.badgeColor)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isDirty) "${file.name} •" else file.name,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isSelected) palette.textPrimary else palette.textSecondary
                                )
                                if (openTabs.size > 1) {
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Tutup tab ${file.name}",
                                        tint = palette.textSecondary,
                                        modifier = Modifier
                                            .size(15.dp)
                                            .clickable { viewModel.closeTab(file) }
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = {
                                preselectedLangForNewFile = null
                                showNewFileSheet = true
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("tab_strip_add_file_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "File Baru",
                                tint = palette.accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Mode Switcher Bar (Editor | Pratinjau | Konsol)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.surface)
                            .border(1.dp, palette.borderColor)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WorkspaceMode.entries.forEach { mode ->
                            val selected = workspaceMode == mode
                            val icon = when (mode) {
                                WorkspaceMode.EDITOR -> Icons.Default.Code
                                WorkspaceMode.PREVIEW -> Icons.Default.Web
                                WorkspaceMode.CONSOLE -> Icons.Default.Terminal
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) palette.accent.copy(alpha = 0.18f) else palette.surfaceElevated)
                                    .border(
                                        1.dp,
                                        if (selected) palette.accent else palette.borderColor,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { viewModel.setWorkspaceMode(mode) }
                                    .testTag("mode_tab_${mode.name.lowercase()}")
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) palette.accent else palette.textSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (mode == WorkspaceMode.CONSOLE && consoleLogs.isNotEmpty()) {
                                        "${mode.label} (${consoleLogs.size})"
                                    } else {
                                        mode.label
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) palette.accent else palette.textSecondary
                                )
                            }
                        }
                    }

                    // Optional Find & Replace Bar
                    AnimatedVisibility(visible = findReplace.isVisible && workspaceMode == WorkspaceMode.EDITOR) {
                        FindReplaceBar(
                            state = findReplace,
                            onQueryChange = viewModel::updateSearchQuery,
                            onReplaceChange = viewModel::updateReplaceWith,
                            onToggleCase = viewModel::toggleCaseSensitive,
                            onToggleRegex = viewModel::toggleRegexSearch,
                            onFindPrev = viewModel::findPrevMatch,
                            onFindNext = viewModel::findNextMatch,
                            onReplaceOne = viewModel::replaceCurrentMatch,
                            onReplaceAll = viewModel::replaceAllMatches,
                            onClose = { viewModel.toggleFindReplace(false) }
                        )
                    }

                    // Main Content Body (Adaptive Split or Tabbed)
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        if (isExpandedScreen && isSplitEnabled && workspaceMode == WorkspaceMode.EDITOR) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                CodeEditorSurface(
                                    value = editorValue,
                                    onValueChange = viewModel::onEditorTextChange,
                                    language = activeLanguage,
                                    settings = settings,
                                    findReplace = findReplace,
                                    diagnostics = diagnostics,
                                    onCursorJumpClick = { showGoToLineDialog = true },
                                    onLanguageBadgeClick = { showAllLanguagesSheet = true },
                                    modifier = Modifier.weight(1f).fillMaxHeight()
                                )
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .fillMaxHeight()
                                        .background(palette.borderColor)
                                )
                                BrowserPreviewPane(
                                    previewUrl = previewUrl,
                                    reloadTrigger = previewReloadTrigger,
                                    viewport = previewViewport,
                                    onViewportChange = viewModel::setPreviewViewport,
                                    onReload = viewModel::reloadPreview,
                                    onOpenInExternalBrowser = openInExternalBrowser,
                                    onCopyUrl = { url ->
                                        copyTextToClipboard(context, url)
                                        viewModel.notifyMessage("URL disalin: $url")
                                    },
                                    onConsoleMessage = viewModel::appendConsoleLog,
                                    jsEvalEvents = viewModel.jsEvalEvents,
                                    modifier = Modifier.weight(1f).fillMaxHeight()
                                )
                            }
                        } else {
                            when (workspaceMode) {
                                WorkspaceMode.EDITOR -> {
                                    CodeEditorSurface(
                                        value = editorValue,
                                        onValueChange = viewModel::onEditorTextChange,
                                        language = activeLanguage,
                                        settings = settings,
                                        findReplace = findReplace,
                                        diagnostics = diagnostics,
                                        onCursorJumpClick = { showGoToLineDialog = true },
                                        onLanguageBadgeClick = { showAllLanguagesSheet = true }
                                    )
                                }
                                WorkspaceMode.PREVIEW -> {
                                    BrowserPreviewPane(
                                        previewUrl = previewUrl,
                                        reloadTrigger = previewReloadTrigger,
                                        viewport = previewViewport,
                                        onViewportChange = viewModel::setPreviewViewport,
                                        onReload = viewModel::reloadPreview,
                                        onOpenInExternalBrowser = openInExternalBrowser,
                                        onCopyUrl = { url ->
                                            copyTextToClipboard(context, url)
                                            viewModel.notifyMessage("URL disalin: $url")
                                        },
                                        onConsoleMessage = viewModel::appendConsoleLog,
                                        jsEvalEvents = viewModel.jsEvalEvents
                                    )
                                }
                                WorkspaceMode.CONSOLE -> {
                                    ConsoleDevToolsPane(
                                        logs = consoleLogs,
                                        onClear = viewModel::clearConsole,
                                        onEvaluateJs = viewModel::evaluateConsoleJs
                                    )
                                }
                            }
                        }
                    }

                    // Bottom Quick Symbol Accessory Bar in Editor mode
                    if (workspaceMode == WorkspaceMode.EDITOR) {
                        QuickSymbolBar(
                            canUndo = canUndo,
                            canRedo = canRedo,
                            onUndo = viewModel::undo,
                            onRedo = viewModel::redo,
                            onInsertSymbol = viewModel::insertSymbol,
                            onToggleComment = viewModel::toggleComment,
                            onFormatCode = viewModel::formatActiveFile,
                            onOpenSnippets = { showSnippetsSheet = true }
                        )
                    }
                }
            }
        }

        if (isExpandedScreen) {
            Row(modifier = Modifier.fillMaxSize()) {
                FileExplorerDrawer(
                    projects = projects,
                    activeProject = activeProject,
                    files = projectFiles,
                    activeFileId = activeFile?.id ?: -1L,
                    dirtyFileIds = dirtyFileIds,
                    onSelectProject = { viewModel.selectProject(it.id) },
                    onCreateProjectClick = { showNewProjectSheet = true },
                    onDeleteProjectClick = viewModel::deleteProject,
                    onSelectFile = { viewModel.selectFile(it) },
                    onCreateFileClick = {
                        preselectedLangForNewFile = null
                        showNewFileSheet = true
                    },
                    onImportFileClick = { importFileLauncher.launch(arrayOf("*/*")) },
                    onExportFileClick = { file ->
                        filePendingExport = file
                        exportFileLauncher.launch(file.name)
                    },
                    onRenameFileClick = { fileToRename = it },
                    onDuplicateFileClick = viewModel::duplicateFile,
                    onDeleteFileClick = viewModel::deleteFile,
                    onOpenLanguagesClick = { showAllLanguagesSheet = true },
                    onOpenSettingsClick = { showSettingsSheet = true },
                    modifier = Modifier.width(275.dp)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(palette.borderColor)
                )
                Box(modifier = Modifier.weight(1f)) {
                    mainWorkspaceContent()
                }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = palette.surface,
                        modifier = Modifier.width(300.dp)
                    ) {
                        FileExplorerDrawer(
                            projects = projects,
                            activeProject = activeProject,
                            files = projectFiles,
                            activeFileId = activeFile?.id ?: -1L,
                            dirtyFileIds = dirtyFileIds,
                            onSelectProject = {
                                viewModel.selectProject(it.id)
                            },
                            onCreateProjectClick = {
                                scope.launch { drawerState.close() }
                                showNewProjectSheet = true
                            },
                            onDeleteProjectClick = viewModel::deleteProject,
                            onSelectFile = {
                                viewModel.selectFile(it)
                                scope.launch { drawerState.close() }
                            },
                            onCreateFileClick = {
                                scope.launch { drawerState.close() }
                                preselectedLangForNewFile = null
                                showNewFileSheet = true
                            },
                            onImportFileClick = {
                                scope.launch { drawerState.close() }
                                importFileLauncher.launch(arrayOf("*/*"))
                            },
                            onExportFileClick = { file ->
                                scope.launch { drawerState.close() }
                                filePendingExport = file
                                exportFileLauncher.launch(file.name)
                            },
                            onRenameFileClick = { file ->
                                scope.launch { drawerState.close() }
                                fileToRename = file
                            },
                            onDuplicateFileClick = viewModel::duplicateFile,
                            onDeleteFileClick = viewModel::deleteFile,
                            onOpenLanguagesClick = {
                                scope.launch { drawerState.close() }
                                showAllLanguagesSheet = true
                            },
                            onOpenSettingsClick = {
                                scope.launch { drawerState.close() }
                                showSettingsSheet = true
                            }
                        )
                    }
                },
                content = mainWorkspaceContent
            )
        }
    }

    // Modal Sheets & Dialogs
    if (showNewProjectSheet) {
        NewProjectSheet(
            onDismiss = { showNewProjectSheet = false },
            onCreateProject = viewModel::createProject
        )
    }

    if (showNewFileSheet) {
        NewFileSheet(
            initialLanguage = preselectedLangForNewFile,
            onDismiss = { showNewFileSheet = false },
            onCreateFile = viewModel::createFile
        )
    }

    if (showAllLanguagesSheet) {
        AllLanguagesSheet(
            onDismiss = { showAllLanguagesSheet = false },
            onCreateFileWithLanguage = { lang ->
                preselectedLangForNewFile = lang
                showNewFileSheet = true
            }
        )
    }

    if (showSnippetsSheet) {
        SnippetsSheet(
            language = activeLanguage,
            onDismiss = { showSnippetsSheet = false },
            onInsertSnippet = viewModel::insertSnippet
        )
    }

    if (showSettingsSheet) {
        EditorSettingsSheet(
            settings = settings,
            onThemeChange = viewModel::updateTheme,
            onFontSizeChange = viewModel::updateFontSize,
            onTabSizeChange = viewModel::updateTabSize,
            onWordWrapChange = viewModel::updateWordWrap,
            onLineNumbersChange = viewModel::updateShowLineNumbers,
            onAutoCloseChange = viewModel::updateAutoCloseBrackets,
            onAutoSaveChange = viewModel::updateAutoSave,
            onDismiss = { showSettingsSheet = false }
        )
    }

    fileToRename?.let { target ->
        RenameFileDialog(
            file = target,
            onDismiss = { fileToRename = null },
            onConfirm = { newName -> viewModel.renameFile(target, newName) }
        )
    }

    if (showGoToLineDialog) {
        GoToLineDialog(
            onDismiss = { showGoToLineDialog = false },
            onJump = viewModel::jumpToLine
        )
    }
}

private fun resolveFileName(context: Context, uri: Uri): String? {
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (nameIdx != -1 && cursor.moveToFirst()) {
            return cursor.getString(nameIdx)
        }
    }
    return uri.lastPathSegment?.substringAfterLast('/')
}

private fun copyTextToClipboard(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("CodeForge URL", text))
}
