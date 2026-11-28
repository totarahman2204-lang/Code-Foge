package com.example.ui

import android.app.Application
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CodeFileEntity
import com.example.data.local.CodeForgeDatabase
import com.example.data.local.ProjectEntity
import com.example.data.preferences.EditorPreferencesRepository
import com.example.data.preferences.EditorSettings
import com.example.data.repository.WorkspaceRepository
import com.example.domain.CodeDiagnostic
import com.example.domain.CodeFormatter
import com.example.domain.CodeLanguage
import com.example.domain.LanguageRegistry
import com.example.domain.ProjectTemplate
import com.example.preview.LocalPreviewServer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class WorkspaceMode(val label: String) {
    EDITOR("Editor"),
    PREVIEW("Pratinjau"),
    CONSOLE("Konsol")
}

enum class PreviewViewport(val label: String, val maxWidthDp: Int?) {
    MOBILE("HP 375", 375),
    TABLET("Tablet 768", 768),
    DESKTOP("Penuh", null)
}

enum class ConsoleLevel { LOG, INFO, WARN, ERROR, RESULT }

data class ConsoleEntry(
    val id: Long,
    val level: ConsoleLevel,
    val message: String,
    val timestamp: String
)

data class FindReplaceState(
    val isVisible: Boolean = false,
    val query: String = "",
    val replaceWith: String = "",
    val caseSensitive: Boolean = false,
    val useRegex: Boolean = false,
    val matches: List<IntRange> = emptyList(),
    val activeMatchIndex: Int = -1
)

private data class TextSnapshot(
    val text: String,
    val selection: TextRange
)

@OptIn(ExperimentalCoroutinesApi::class)
class EditorViewModel(application: Application) : AndroidViewModel(application) {

    private val database = CodeForgeDatabase.getInstance(application)
    private val workspaceRepo = WorkspaceRepository(
        context = application,
        projectDao = database.projectDao(),
        codeFileDao = database.codeFileDao()
    )
    private val prefsRepo = EditorPreferencesRepository(application)
    val previewServer = LocalPreviewServer()

    val settings: StateFlow<EditorSettings> = prefsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, EditorSettings())

    val projects: StateFlow<List<ProjectEntity>> = workspaceRepo.projectsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _activeProjectId = MutableStateFlow(-1L)
    val activeProjectId: StateFlow<Long> = _activeProjectId.asStateFlow()

    val projectFiles: StateFlow<List<CodeFileEntity>> = _activeProjectId
        .flatMapLatest { pid ->
            if (pid > 0L) workspaceRepo.observeProjectFiles(pid) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeProject: StateFlow<ProjectEntity?> = combine(projects, _activeProjectId) { list, id ->
        list.firstOrNull { it.id == id } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _activeFileId = MutableStateFlow(-1L)
    val activeFileId: StateFlow<Long> = _activeFileId.asStateFlow()

    val activeFile: StateFlow<CodeFileEntity?> = combine(projectFiles, _activeFileId) { files, id ->
        files.firstOrNull { it.id == id } ?: files.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val activeLanguage: StateFlow<CodeLanguage> = combine(activeFile) { arr ->
        val file = arr[0]
        if (file == null) LanguageRegistry.byId("plaintext")
        else LanguageRegistry.byId(file.languageId)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, LanguageRegistry.byId("html"))

    private val _editorValue = MutableStateFlow(TextFieldValue(""))
    val editorValue: StateFlow<TextFieldValue> = _editorValue.asStateFlow()

    private val _dirtyFileIds = MutableStateFlow<Set<Long>>(emptySet())
    val dirtyFileIds: StateFlow<Set<Long>> = _dirtyFileIds.asStateFlow()

    private val _diagnostics = MutableStateFlow<List<CodeDiagnostic>>(emptyList())
    val diagnostics: StateFlow<List<CodeDiagnostic>> = _diagnostics.asStateFlow()

    private val _workspaceMode = MutableStateFlow(WorkspaceMode.EDITOR)
    val workspaceMode: StateFlow<WorkspaceMode> = _workspaceMode.asStateFlow()

    private val _isSplitPreviewEnabled = MutableStateFlow(false)
    val isSplitPreviewEnabled: StateFlow<Boolean> = _isSplitPreviewEnabled.asStateFlow()

    private val _previewViewport = MutableStateFlow(PreviewViewport.DESKTOP)
    val previewViewport: StateFlow<PreviewViewport> = _previewViewport.asStateFlow()

    private val _previewUrl = MutableStateFlow<String?>(null)
    val previewUrl: StateFlow<String?> = _previewUrl.asStateFlow()

    private val _previewReloadTrigger = MutableStateFlow(0)
    val previewReloadTrigger: StateFlow<Int> = _previewReloadTrigger.asStateFlow()

    private val _consoleLogs = MutableStateFlow<List<ConsoleEntry>>(emptyList())
    val consoleLogs: StateFlow<List<ConsoleEntry>> = _consoleLogs.asStateFlow()

    private val _findReplace = MutableStateFlow(FindReplaceState())
    val findReplace: StateFlow<FindReplaceState> = _findReplace.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _jsEvalEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val jsEvalEvents: SharedFlow<String> = _jsEvalEvents.asSharedFlow()

    private val undoStacks = mutableMapOf<Long, ArrayDeque<TextSnapshot>>()
    private val redoStacks = mutableMapOf<Long, ArrayDeque<TextSnapshot>>()
    private val inMemoryBuffers = mutableMapOf<Long, TextFieldValue>()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    private var autoSaveJob: Job? = null
    private var loadedFileId: Long = -1L
    private var logCounter = 0L

    init {
        previewServer.start()
        viewModelScope.launch {
            val seededProjectId = workspaceRepo.ensureDefaultProjectSeeded()
            val savedProjectId = settings.value.activeProjectId
            val all = projects.value
            val initialProjectId = if (savedProjectId > 0L && all.any { it.id == savedProjectId }) {
                savedProjectId
            } else {
                seededProjectId
            }
            _activeProjectId.value = initialProjectId
        }

        viewModelScope.launch {
            projectFiles.collect { files ->
                if (files.isEmpty()) return@collect
                val currentId = _activeFileId.value
                val target = files.firstOrNull { it.id == currentId }
                    ?: files.firstOrNull { it.id == settings.value.activeFileId }
                    ?: files.firstOrNull { it.name.equals("index.html", ignoreCase = true) }
                    ?: files.firstOrNull { it.isOpen }
                    ?: files.first()

                if (target.id != loadedFileId) {
                    loadFileIntoEditor(target)
                }
                refreshPreviewServerTarget(target)
            }
        }

        viewModelScope.launch {
            previewServer.baseUrl.collect { url ->
                if (url != null) {
                    val current = activeFile.value
                    _previewUrl.value = previewServer.buildPreviewUrl(current?.relativePath)
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        previewServer.stop()
    }

    private fun loadFileIntoEditor(file: CodeFileEntity) {
        // Persist previous dirty buffer in memory
        if (loadedFileId > 0L) {
            inMemoryBuffers[loadedFileId] = _editorValue.value
        }
        loadedFileId = file.id
        _activeFileId.value = file.id
        val buffered = inMemoryBuffers[file.id]
        val tfv = buffered ?: TextFieldValue(
            text = file.content,
            selection = TextRange(file.cursorIndex.coerceIn(0, file.content.length))
        )
        _editorValue.value = tfv
        updateUndoRedoFlags(file.id)
        recomputeDiagnostics(tfv.text, LanguageRegistry.byId(file.languageId))
        recomputeSearchMatches(tfv.text)
        viewModelScope.launch {
            prefsRepo.setActiveSelection(file.projectId, file.id)
        }
    }

    fun selectFile(file: CodeFileEntity) {
        viewModelScope.launch {
            if (!file.isOpen) {
                workspaceRepo.setFileOpen(file.id, true)
            }
            saveCurrentFileNow()
            loadFileIntoEditor(file)
            refreshPreviewServerTarget(file)
            _previewReloadTrigger.update { it + 1 }
        }
    }

    fun closeTab(file: CodeFileEntity) {
        viewModelScope.launch {
            saveFileIfDirty(file.id)
            workspaceRepo.setFileOpen(file.id, false)
            val remaining = projectFiles.value.filter { it.id != file.id && it.isOpen }
            if (file.id == _activeFileId.value && remaining.isNotEmpty()) {
                loadFileIntoEditor(remaining.first())
            }
        }
    }

    fun selectProject(projectId: Long) {
        viewModelScope.launch {
            saveCurrentFileNow()
            inMemoryBuffers.clear()
            loadedFileId = -1L
            _activeFileId.value = -1L
            _activeProjectId.value = projectId
            workspaceRepo.syncProjectToDisk(projectId)
            prefsRepo.setActiveSelection(projectId, -1L)
        }
    }

    fun createProject(name: String, template: ProjectTemplate) {
        viewModelScope.launch {
            saveCurrentFileNow()
            val newId = workspaceRepo.createProjectFromTemplate(name, template)
            inMemoryBuffers.clear()
            loadedFileId = -1L
            _activeFileId.value = -1L
            _activeProjectId.value = newId
            _snackbarEvents.emit("Proyek \"$name\" dibuat")
        }
    }

    fun deleteProject(project: ProjectEntity) {
        viewModelScope.launch {
            if (projects.value.size <= 1) {
                _snackbarEvents.emit("Minimal satu proyek harus tersisa")
                return@launch
            }
            workspaceRepo.deleteProject(project.id)
            val next = projects.value.firstOrNull { it.id != project.id }
            if (next != null && project.id == _activeProjectId.value) {
                selectProject(next.id)
            }
            _snackbarEvents.emit("Proyek \"${project.name}\" dihapus")
        }
    }

    fun createFile(fileName: String, customLanguageId: String? = null) {
        val pid = _activeProjectId.value
        if (pid <= 0L) return
        viewModelScope.launch {
            val cleanName = fileName.trim()
            if (cleanName.isEmpty()) return@launch
            val lang = if (customLanguageId != null) {
                LanguageRegistry.byId(customLanguageId)
            } else {
                LanguageRegistry.detectFromFileName(cleanName)
            }
            val fileId = workspaceRepo.createFile(pid, cleanName, lang.starterSnippet)
            _activeFileId.value = fileId
            _snackbarEvents.emit("File \"$cleanName\" dibuat")
        }
    }

    fun importExternalFile(fileName: String, content: String) {
        val pid = _activeProjectId.value
        if (pid <= 0L) return
        viewModelScope.launch {
            val fileId = workspaceRepo.createFile(pid, fileName, content)
            _activeFileId.value = fileId
            _snackbarEvents.emit("Berhasil mengimpor \"$fileName\"")
        }
    }

    fun renameFile(file: CodeFileEntity, newName: String) {
        viewModelScope.launch {
            workspaceRepo.renameFile(file, newName)
            _snackbarEvents.emit("File diubah menjadi \"$newName\"")
        }
    }

    fun duplicateFile(file: CodeFileEntity) {
        viewModelScope.launch {
            val newId = workspaceRepo.duplicateFile(file)
            _activeFileId.value = newId
            _snackbarEvents.emit("Salinan file dibuat")
        }
    }

    fun deleteFile(file: CodeFileEntity) {
        viewModelScope.launch {
            if (projectFiles.value.size <= 1) {
                _snackbarEvents.emit("Minimal satu file harus ada di proyek")
                return@launch
            }
            workspaceRepo.deleteFile(file)
            inMemoryBuffers.remove(file.id)
            undoStacks.remove(file.id)
            redoStacks.remove(file.id)
            _dirtyFileIds.update { it - file.id }
            _snackbarEvents.emit("\"${file.name}\" dihapus")
        }
    }

    fun onEditorTextChange(incoming: TextFieldValue) {
        val file = activeFile.value ?: return
        val previous = _editorValue.value

        if (incoming.text == previous.text) {
            _editorValue.value = incoming
            return
        }

        // Push undo snapshot
        val undoStack = undoStacks.getOrPut(file.id) { ArrayDeque() }
        if (undoStack.lastOrNull()?.text != previous.text) {
            if (undoStack.size >= 80) undoStack.removeFirst()
            undoStack.addLast(TextSnapshot(previous.text, previous.selection))
        }
        redoStacks[file.id]?.clear()

        val processed = applySmartEditing(previous, incoming)

        _editorValue.value = processed
        inMemoryBuffers[file.id] = processed
        _dirtyFileIds.update { it + file.id }
        updateUndoRedoFlags(file.id)

        val lang = LanguageRegistry.byId(file.languageId)
        recomputeDiagnostics(processed.text, lang)
        recomputeSearchMatches(processed.text)

        if (settings.value.autoSave) {
            autoSaveJob?.cancel()
            autoSaveJob = viewModelScope.launch {
                delay(350)
                saveFileBuffer(file, processed.text)
            }
        }
    }

    private fun applySmartEditing(prev: TextFieldValue, next: TextFieldValue): TextFieldValue {
        val diff = next.text.length - prev.text.length
        if (diff != 1 || next.selection.start != next.selection.end) return next

        val insertPos = next.selection.start - 1
        if (insertPos !in next.text.indices) return next
        val insertedChar = next.text[insertPos]

        // Auto-indent on newline
        if (insertedChar == '\n') {
            val lineStart = prev.text.lastIndexOf('\n', (insertPos - 1).coerceAtLeast(0)).let {
                if (it == -1) 0 else it + 1
            }
            val currentLine = prev.text.substring(lineStart, insertPos.coerceAtMost(prev.text.length))
            val baseIndent = currentLine.takeWhile { it == ' ' || it == '\t' }
            val trimmed = currentLine.trimEnd()
            val extraIndent = if (trimmed.endsWith("{") || trimmed.endsWith("(") || trimmed.endsWith("[") || trimmed.endsWith(":")) {
                " ".repeat(settings.value.tabSize)
            } else ""
            val indentInsert = baseIndent + extraIndent
            if (indentInsert.isNotEmpty()) {
                val updated = StringBuilder(next.text).insert(next.selection.start, indentInsert).toString()
                val newCursor = next.selection.start + indentInsert.length
                return TextFieldValue(updated, TextRange(newCursor))
            }
            return next
        }

        // Auto-close brackets and quotes
        if (settings.value.autoCloseBrackets) {
            val closing = when (insertedChar) {
                '(' -> ')'
                '{' -> '}'
                '[' -> ']'
                '"' -> '"'
                '\'' -> '\''
                else -> null
            }
            if (closing != null) {
                val updated = StringBuilder(next.text).insert(next.selection.start, closing).toString()
                return TextFieldValue(updated, TextRange(next.selection.start))
            }
        }
        return next
    }

    fun insertSymbol(symbol: String) {
        val current = _editorValue.value
        val start = current.selection.min
        val end = current.selection.max
        val actualInsert = if (symbol == "TAB") " ".repeat(settings.value.tabSize) else symbol

        val pairedCursorOffset = when (actualInsert) {
            "{}", "()", "[]", "\"\"", "''", "<>" -> 1
            else -> actualInsert.length
        }

        val newText = StringBuilder(current.text)
            .replace(start, end, actualInsert)
            .toString()
        val newCursor = (start + pairedCursorOffset).coerceIn(0, newText.length)
        onEditorTextChange(TextFieldValue(newText, TextRange(newCursor)))
    }

    fun insertSnippet(code: String) {
        val current = _editorValue.value
        val start = current.selection.min
        val end = current.selection.max
        val newText = StringBuilder(current.text)
            .replace(start, end, code)
            .toString()
        val newCursor = (start + code.length).coerceIn(0, newText.length)
        onEditorTextChange(TextFieldValue(newText, TextRange(newCursor)))
        viewModelScope.launch {
            _snackbarEvents.emit("Snippet disisipkan")
        }
    }

    fun undo() {
        val file = activeFile.value ?: return
        val undoStack = undoStacks[file.id] ?: return
        if (undoStack.isEmpty()) return
        val current = _editorValue.value
        val redoStack = redoStacks.getOrPut(file.id) { ArrayDeque() }
        redoStack.addLast(TextSnapshot(current.text, current.selection))

        val snap = undoStack.removeLast()
        val restored = TextFieldValue(snap.text, snap.selection)
        _editorValue.value = restored
        inMemoryBuffers[file.id] = restored
        _dirtyFileIds.update { it + file.id }
        updateUndoRedoFlags(file.id)
        recomputeDiagnostics(restored.text, LanguageRegistry.byId(file.languageId))
        scheduleAutoSaveIfEnabled(file, restored.text)
    }

    fun redo() {
        val file = activeFile.value ?: return
        val redoStack = redoStacks[file.id] ?: return
        if (redoStack.isEmpty()) return
        val current = _editorValue.value
        val undoStack = undoStacks.getOrPut(file.id) { ArrayDeque() }
        undoStack.addLast(TextSnapshot(current.text, current.selection))

        val snap = redoStack.removeLast()
        val restored = TextFieldValue(snap.text, snap.selection)
        _editorValue.value = restored
        inMemoryBuffers[file.id] = restored
        _dirtyFileIds.update { it + file.id }
        updateUndoRedoFlags(file.id)
        recomputeDiagnostics(restored.text, LanguageRegistry.byId(file.languageId))
        scheduleAutoSaveIfEnabled(file, restored.text)
    }

    fun formatActiveFile() {
        val file = activeFile.value ?: return
        val lang = LanguageRegistry.byId(file.languageId)
        val currentText = _editorValue.value.text
        val (formatted, msg) = CodeFormatter.format(currentText, lang, settings.value.tabSize)
        if (formatted != currentText) {
            onEditorTextChange(TextFieldValue(formatted, TextRange(formatted.length)))
        }
        if (msg != null) {
            viewModelScope.launch { _snackbarEvents.emit(msg) }
        }
    }

    fun toggleComment() {
        val file = activeFile.value ?: return
        val lang = LanguageRegistry.byId(file.languageId)
        val current = _editorValue.value
        val (updated, newCursor) = CodeFormatter.toggleLineComment(
            current.text,
            current.selection.min,
            current.selection.max,
            lang
        )
        onEditorTextChange(TextFieldValue(updated, TextRange(newCursor)))
    }

    fun duplicateCurrentLine() {
        val current = _editorValue.value
        val text = current.text
        val cursor = current.selection.start.coerceIn(0, text.length)
        val lineStart = text.lastIndexOf('\n', (cursor - 1).coerceAtLeast(0)).let { if (it == -1) 0 else it + 1 }
        val lineEnd = text.indexOf('\n', cursor).let { if (it == -1) text.length else it }
        val lineContent = text.substring(lineStart, lineEnd)
        val updated = StringBuilder(text).insert(lineEnd, "\n$lineContent").toString()
        val newCursor = (lineEnd + 1 + lineContent.length).coerceIn(0, updated.length)
        onEditorTextChange(TextFieldValue(updated, TextRange(newCursor)))
    }

    fun jumpToLine(lineNumber: Int) {
        val text = _editorValue.value.text
        val lines = text.split('\n')
        val targetIdx = (lineNumber - 1).coerceIn(0, (lines.size - 1).coerceAtLeast(0))
        var offset = 0
        for (i in 0 until targetIdx) {
            offset += lines[i].length + 1
        }
        _editorValue.update { it.copy(selection = TextRange(offset.coerceIn(0, text.length))) }
    }

    fun saveCurrentFileNow() {
        val file = activeFile.value ?: return
        viewModelScope.launch {
            saveFileBuffer(file, _editorValue.value.text)
            _snackbarEvents.emit("Disimpan: ${file.name}")
        }
    }

    private suspend fun saveFileIfDirty(fileId: Long) {
        if (fileId !in _dirtyFileIds.value) return
        val file = projectFiles.value.firstOrNull { it.id == fileId } ?: return
        val content = if (fileId == loadedFileId) _editorValue.value.text else inMemoryBuffers[fileId]?.text ?: return
        saveFileBuffer(file, content)
    }

    private suspend fun saveFileBuffer(file: CodeFileEntity, content: String) {
        workspaceRepo.saveFileContent(file.projectId, file.id, file.relativePath, content)
        _dirtyFileIds.update { it - file.id }
        refreshPreviewServerTarget(file)
    }

    private fun scheduleAutoSaveIfEnabled(file: CodeFileEntity, content: String) {
        if (!settings.value.autoSave) return
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(350)
            saveFileBuffer(file, content)
        }
    }

    private fun refreshPreviewServerTarget(file: CodeFileEntity) {
        val dir = workspaceRepo.getProjectDiskDirectory(file.projectId)
        previewServer.updateTarget(dir, file.relativePath)
        _previewUrl.value = previewServer.buildPreviewUrl(file.relativePath)
    }

    fun setWorkspaceMode(mode: WorkspaceMode) {
        if (mode == WorkspaceMode.PREVIEW) {
            openPreview()
        } else {
            _workspaceMode.value = mode
        }
    }

    fun toggleSplitPreview() {
        val next = !_isSplitPreviewEnabled.value
        _isSplitPreviewEnabled.value = next
        if (next) reloadPreview()
    }

    fun setPreviewViewport(viewport: PreviewViewport) {
        _previewViewport.value = viewport
    }

    fun openPreview() {
        viewModelScope.launch {
            val file = activeFile.value
            if (file != null) {
                saveFileBuffer(file, _editorValue.value.text)
            }
            _workspaceMode.value = WorkspaceMode.PREVIEW
            _previewReloadTrigger.update { it + 1 }
        }
    }

    fun reloadPreview() {
        viewModelScope.launch {
            val file = activeFile.value
            if (file != null) {
                saveFileBuffer(file, _editorValue.value.text)
            }
            _previewReloadTrigger.update { it + 1 }
        }
    }

    suspend fun prepareExternalBrowserUrl(): String? {
        val pid = _activeProjectId.value
        val file = activeFile.value
        if (file != null) {
            saveFileBuffer(file, _editorValue.value.text)
        }
        if (pid > 0L) {
            workspaceRepo.syncProjectToDisk(pid)
        }
        return previewServer.buildPreviewUrl(file?.relativePath)
    }

    fun appendConsoleLog(level: ConsoleLevel, message: String) {
        val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val entry = ConsoleEntry(
            id = ++logCounter,
            level = level,
            message = message,
            timestamp = time
        )
        _consoleLogs.update { (it + entry).takeLast(200) }
    }

    fun clearConsole() {
        _consoleLogs.value = emptyList()
    }

    fun evaluateConsoleJs(expression: String) {
        val clean = expression.trim()
        if (clean.isEmpty()) return
        appendConsoleLog(ConsoleLevel.INFO, "> $clean")
        viewModelScope.launch {
            _jsEvalEvents.emit(clean)
        }
    }

    // Find & Replace
    fun toggleFindReplace(visible: Boolean? = null) {
        _findReplace.update {
            val nextVis = visible ?: !it.isVisible
            it.copy(isVisible = nextVis)
        }
        recomputeSearchMatches(_editorValue.value.text)
    }

    fun updateSearchQuery(query: String) {
        _findReplace.update { it.copy(query = query) }
        recomputeSearchMatches(_editorValue.value.text)
    }

    fun updateReplaceWith(replaceWith: String) {
        _findReplace.update { it.copy(replaceWith = replaceWith) }
    }

    fun toggleCaseSensitive() {
        _findReplace.update { it.copy(caseSensitive = !it.caseSensitive) }
        recomputeSearchMatches(_editorValue.value.text)
    }

    fun toggleRegexSearch() {
        _findReplace.update { it.copy(useRegex = !it.useRegex) }
        recomputeSearchMatches(_editorValue.value.text)
    }

    fun findNextMatch() {
        val st = _findReplace.value
        if (st.matches.isEmpty()) return
        val nextIdx = (st.activeMatchIndex + 1) % st.matches.size
        val range = st.matches[nextIdx]
        _findReplace.update { it.copy(activeMatchIndex = nextIdx) }
        _editorValue.update { it.copy(selection = TextRange(range.first, range.last + 1)) }
    }

    fun findPrevMatch() {
        val st = _findReplace.value
        if (st.matches.isEmpty()) return
        val prevIdx = if (st.activeMatchIndex <= 0) st.matches.lastIndex else st.activeMatchIndex - 1
        val range = st.matches[prevIdx]
        _findReplace.update { it.copy(activeMatchIndex = prevIdx) }
        _editorValue.update { it.copy(selection = TextRange(range.first, range.last + 1)) }
    }

    fun replaceCurrentMatch() {
        val st = _findReplace.value
        if (st.matches.isEmpty() || st.activeMatchIndex !in st.matches.indices) return
        val range = st.matches[st.activeMatchIndex]
        val current = _editorValue.value.text
        val updated = StringBuilder(current).replace(range.first, range.last + 1, st.replaceWith).toString()
        val cursor = (range.first + st.replaceWith.length).coerceIn(0, updated.length)
        onEditorTextChange(TextFieldValue(updated, TextRange(cursor)))
    }

    fun replaceAllMatches() {
        val st = _findReplace.value
        if (st.query.isEmpty()) return
        val current = _editorValue.value.text
        val updated = if (st.useRegex) {
            try {
                val opts = if (st.caseSensitive) emptySet() else setOf(RegexOption.IGNORE_CASE)
                Regex(st.query, opts).replace(current, st.replaceWith)
            } catch (_: Exception) {
                return
            }
        } else {
            current.replace(st.query, st.replaceWith, ignoreCase = !st.caseSensitive)
        }
        val count = st.matches.size
        onEditorTextChange(TextFieldValue(updated, TextRange(0)))
        viewModelScope.launch { _snackbarEvents.emit("$count kecocokan diganti") }
    }

    private fun recomputeSearchMatches(text: String) {
        val st = _findReplace.value
        if (!st.isVisible || st.query.isEmpty()) {
            if (st.matches.isNotEmpty() || st.activeMatchIndex != -1) {
                _findReplace.update { it.copy(matches = emptyList(), activeMatchIndex = -1) }
            }
            return
        }
        val found = mutableListOf<IntRange>()
        if (st.useRegex) {
            try {
                val opts = if (st.caseSensitive) emptySet() else setOf(RegexOption.IGNORE_CASE)
                Regex(st.query, opts).findAll(text).forEach { m ->
                    if (!m.range.isEmpty()) found.add(m.range)
                }
            } catch (_: Exception) {
            }
        } else {
            var idx = text.indexOf(st.query, 0, ignoreCase = !st.caseSensitive)
            while (idx >= 0) {
                found.add(idx until (idx + st.query.length))
                idx = text.indexOf(st.query, idx + st.query.length.coerceAtLeast(1), ignoreCase = !st.caseSensitive)
            }
        }
        val nextActive = if (found.isEmpty()) -1 else st.activeMatchIndex.coerceIn(0, found.lastIndex)
        _findReplace.update { it.copy(matches = found, activeMatchIndex = nextActive) }
    }

    private fun recomputeDiagnostics(text: String, language: CodeLanguage) {
        _diagnostics.value = CodeFormatter.diagnose(text, language)
    }

    private fun updateUndoRedoFlags(fileId: Long) {
        _canUndo.value = undoStacks[fileId]?.isNotEmpty() == true
        _canRedo.value = redoStacks[fileId]?.isNotEmpty() == true
    }

    // Settings updates
    fun updateTheme(themeId: String) = viewModelScope.launch { prefsRepo.updateTheme(themeId) }
    fun updateFontSize(sizeSp: Int) = viewModelScope.launch { prefsRepo.updateFontSize(sizeSp) }
    fun updateTabSize(tabSize: Int) = viewModelScope.launch { prefsRepo.updateTabSize(tabSize) }
    fun updateWordWrap(enabled: Boolean) = viewModelScope.launch { prefsRepo.updateWordWrap(enabled) }
    fun updateShowLineNumbers(enabled: Boolean) = viewModelScope.launch { prefsRepo.updateShowLineNumbers(enabled) }
    fun updateAutoCloseBrackets(enabled: Boolean) = viewModelScope.launch { prefsRepo.updateAutoCloseBrackets(enabled) }
    fun updateAutoSave(enabled: Boolean) = viewModelScope.launch { prefsRepo.updateAutoSave(enabled) }

    fun notifyMessage(message: String) {
        viewModelScope.launch { _snackbarEvents.emit(message) }
    }
}
