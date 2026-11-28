package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CodeFileEntity
import com.example.data.preferences.EditorSettings
import com.example.domain.CodeLanguage
import com.example.domain.LanguageCategory
import com.example.domain.LanguageRegistry
import com.example.domain.ProjectTemplate
import com.example.domain.ProjectTemplates
import com.example.ui.FindReplaceState
import com.example.ui.theme.EditorThemes
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalEditorPalette

@Composable
fun FindReplaceBar(
    state: FindReplaceState,
    onQueryChange: (String) -> Unit,
    onReplaceChange: (String) -> Unit,
    onToggleCase: () -> Unit,
    onToggleRegex: () -> Unit,
    onFindPrev: () -> Unit,
    onFindNext: () -> Unit,
    onReplaceOne: () -> Unit,
    onReplaceAll: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalEditorPalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.surface)
            .border(1.dp, palette.borderColor)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                placeholder = { Text("Cari kode...") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("find_query_input")
            )
            Text(
                text = if (state.matches.isEmpty()) "0/0" else "${state.activeMatchIndex + 1}/${state.matches.size}",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary
            )
            IconButton(
                onClick = onFindPrev,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Sebelumnya")
            }
            IconButton(
                onClick = onFindNext,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Berikutnya")
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Default.Close, contentDescription = "Tutup Pencarian")
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = state.replaceWith,
                onValueChange = onReplaceChange,
                placeholder = { Text("Ganti dengan...") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("replace_query_input")
            )
            FilterChip(
                selected = state.caseSensitive,
                onClick = onToggleCase,
                label = { Text("Aa") }
            )
            FilterChip(
                selected = state.useRegex,
                onClick = onToggleRegex,
                label = { Text(".*") }
            )
            TextButton(onClick = onReplaceOne) { Text("Ganti") }
            TextButton(onClick = onReplaceAll) { Text("Semua") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewProjectSheet(
    onDismiss: () -> Unit,
    onCreateProject: (String, ProjectTemplate) -> Unit
) {
    val palette = LocalEditorPalette.current
    var name by remember { mutableStateOf("") }
    var selectedTemplate by remember { mutableStateOf(ProjectTemplates.allTemplates.first()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Buat Proyek Baru",
                style = MaterialTheme.typography.headlineSmall,
                color = palette.textPrimary
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama Proyek") },
                placeholder = { Text("Mis. Portofolio Web") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("new_project_name_input")
            )
            Text(
                text = "Pilih Template Awal",
                style = MaterialTheme.typography.labelLarge,
                color = palette.textSecondary
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ProjectTemplates.allTemplates, key = { it.id }) { tpl ->
                    val selected = tpl.id == selectedTemplate.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) palette.accent.copy(alpha = 0.14f) else palette.surfaceElevated)
                            .border(
                                1.dp,
                                if (selected) palette.accent else palette.borderColor,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedTemplate = tpl }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.accent.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = tpl.badge,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tpl.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary
                            )
                            Text(
                                text = tpl.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) { Text("Batal") }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        onCreateProject(name.ifBlank { selectedTemplate.name }, selectedTemplate)
                        onDismiss()
                    },
                    modifier = Modifier.testTag("confirm_create_project_button")
                ) {
                    Text("Buat Proyek")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewFileSheet(
    initialLanguage: CodeLanguage? = null,
    onDismiss: () -> Unit,
    onCreateFile: (String, String?) -> Unit
) {
    val palette = LocalEditorPalette.current
    var selectedLang by remember { mutableStateOf(initialLanguage) }
    var fileName by remember {
        mutableStateOf(
            if (initialLanguage != null) {
                val ext = initialLanguage.extensions.firstOrNull() ?: "txt"
                "main.$ext"
            } else ""
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Buat File Kode Baru",
                style = MaterialTheme.typography.headlineSmall,
                color = palette.textPrimary
            )
            OutlinedTextField(
                value = fileName,
                onValueChange = {
                    fileName = it
                    selectedLang = null
                },
                label = { Text("Nama File & Ekstensi") },
                placeholder = { Text("Contoh: script.py, Home.kt, server.go, style.css") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("new_file_name_input")
            )
            Text(
                text = "Atau pilih cepat bahasa pemrograman:",
                style = MaterialTheme.typography.labelLarge,
                color = palette.textSecondary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LanguageRegistry.languages.filter { it.id != "plaintext" }.forEach { lang ->
                    val ext = lang.extensions.firstOrNull() ?: "txt"
                    val isChosen = selectedLang?.id == lang.id
                    FilterChip(
                        selected = isChosen,
                        onClick = {
                            selectedLang = lang
                            fileName = when (lang.id) {
                                "dockerfile" -> "Dockerfile"
                                "html" -> "page.html"
                                else -> "untitled.$ext"
                            }
                        },
                        label = { Text("${lang.shortBadge} (.$ext)") }
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) { Text("Batal") }
                Spacer(Modifier.width(8.dp))
                Button(
                    enabled = fileName.isNotBlank(),
                    onClick = {
                        onCreateFile(fileName.trim(), selectedLang?.id)
                        onDismiss()
                    },
                    modifier = Modifier.testTag("confirm_create_file_button")
                ) {
                    Text("Buat File")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AllLanguagesSheet(
    onDismiss: () -> Unit,
    onCreateFileWithLanguage: (CodeLanguage) -> Unit
) {
    val palette = LocalEditorPalette.current
    var search by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Semua Bahasa Pemrograman (${LanguageRegistry.languages.size - 1}+)",
                style = MaterialTheme.typography.headlineSmall,
                color = palette.textPrimary
            )
            Text(
                text = "Mendukung penyorotan sintaks, format kode, serta ekstensi kustom apa pun. Ketuk bahasa untuk langsung membuat file baru.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Cari bahasa (Python, Rust, HTML, Kotlin...)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LanguageCategory.entries.forEach { category ->
                    val langs = LanguageRegistry.languages.filter {
                        it.category == category && (search.isBlank() ||
                            it.displayName.contains(search, ignoreCase = true) ||
                            it.extensions.any { ext -> ext.contains(search, ignoreCase = true) })
                    }
                    if (langs.isNotEmpty()) {
                        item {
                            Text(
                                text = category.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.accent,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                langs.forEach { lang ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(palette.surfaceElevated)
                                            .border(1.dp, palette.borderColor, RoundedCornerShape(10.dp))
                                            .clickable {
                                                onCreateFileWithLanguage(lang)
                                                onDismiss()
                                            }
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(lang.badgeColor)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = lang.displayName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = palette.textPrimary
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SnippetsSheet(
    language: CodeLanguage,
    onDismiss: () -> Unit,
    onInsertSnippet: (String) -> Unit
) {
    val palette = LocalEditorPalette.current
    val snippets = remember(language.id) {
        if (language.snippets.isNotEmpty()) language.snippets
        else if (language.starterSnippet.isNotBlank()) {
            listOf(
                com.example.domain.CodeSnippet(
                    title = "Template Dasar ${language.displayName}",
                    description = "Struktur awal standar untuk ${language.displayName}",
                    code = language.starterSnippet
                )
            )
        } else {
            LanguageRegistry.languages.flatMap { it.snippets }.take(6)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Snippet Kode — ${language.displayName}",
                style = MaterialTheme.typography.headlineSmall,
                color = palette.textPrimary
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(snippets) { snip ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.surfaceElevated)
                            .border(1.dp, palette.borderColor, RoundedCornerShape(12.dp))
                            .clickable {
                                onInsertSnippet(snip.code)
                                onDismiss()
                            }
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = snip.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.accent
                        )
                        Text(
                            text = snip.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                        Text(
                            text = snip.code,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            color = palette.textPrimary,
                            maxLines = 4
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorSettingsSheet(
    settings: EditorSettings,
    onThemeChange: (String) -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onTabSizeChange: (Int) -> Unit,
    onWordWrapChange: (Boolean) -> Unit,
    onLineNumbersChange: (Boolean) -> Unit,
    onAutoCloseChange: (Boolean) -> Unit,
    onAutoSaveChange: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalEditorPalette.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.surface
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Pengaturan Editor",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.textPrimary
                )
            }

            item {
                Text(
                    text = "Tema Warna Sintaks",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textSecondary
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EditorThemes.allThemes.forEach { theme ->
                        val selected = theme.id == settings.themeId
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(theme.background)
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) theme.accent else theme.borderColor,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onThemeChange(theme.id) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf(theme.keyword, theme.function, theme.string, theme.type).forEach { dot ->
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(dot)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = theme.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = theme.textPrimary
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ukuran Font (${settings.fontSizeSp} sp)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary
                    )
                }
                Slider(
                    value = settings.fontSizeSp.toFloat(),
                    onValueChange = { onFontSizeChange(it.toInt()) },
                    valueRange = 11f..22f,
                    steps = 10
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lebar Tab Indentasi",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(2, 4).forEach { sz ->
                            FilterChip(
                                selected = settings.tabSize == sz,
                                onClick = { onTabSizeChange(sz) },
                                label = { Text("$sz Spasi") }
                            )
                        }
                    }
                }
            }

            item { HorizontalDivider(color = palette.borderColor) }

            item {
                SettingSwitchRow("Tampilkan Nomor Baris", settings.showLineNumbers, onLineNumbersChange)
                SettingSwitchRow("Bungkus Teks (Word Wrap)", settings.wordWrap, onWordWrapChange)
                SettingSwitchRow("Tutup Kurung & Kutip Otomatis", settings.autoCloseBrackets, onAutoCloseChange)
                SettingSwitchRow("Simpan Otomatis (Auto-Save)", settings.autoSave, onAutoSaveChange)
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalEditorPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textPrimary
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun RenameFileDialog(
    file: CodeFileEntity,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf(file.name) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ganti Nama File") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                label = { Text("Nama File Baru") }
            )
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank(),
                onClick = {
                    onConfirm(name.trim())
                    onDismiss()
                }
            ) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun GoToLineDialog(
    onDismiss: () -> Unit,
    onJump: (Int) -> Unit
) {
    var lineInput by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Lompat ke Baris") },
        text = {
            OutlinedTextField(
                value = lineInput,
                onValueChange = { lineInput = it.filter { ch -> ch.isDigit() } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                label = { Text("Nomor Baris") }
            )
        },
        confirmButton = {
            Button(
                enabled = lineInput.isNotBlank(),
                onClick = {
                    lineInput.toIntOrNull()?.let(onJump)
                    onDismiss()
                }
            ) { Text("Lompat") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
