package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.FileCopy
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CodeFileEntity
import com.example.data.local.ProjectEntity
import com.example.domain.LanguageRegistry
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalEditorPalette

@Composable
fun FileExplorerDrawer(
    projects: List<ProjectEntity>,
    activeProject: ProjectEntity?,
    files: List<CodeFileEntity>,
    activeFileId: Long,
    dirtyFileIds: Set<Long>,
    onSelectProject: (ProjectEntity) -> Unit,
    onCreateProjectClick: () -> Unit,
    onDeleteProjectClick: (ProjectEntity) -> Unit,
    onSelectFile: (CodeFileEntity) -> Unit,
    onCreateFileClick: () -> Unit,
    onImportFileClick: () -> Unit,
    onExportFileClick: (CodeFileEntity) -> Unit,
    onRenameFileClick: (CodeFileEntity) -> Unit,
    onDuplicateFileClick: (CodeFileEntity) -> Unit,
    onDeleteFileClick: (CodeFileEntity) -> Unit,
    onOpenLanguagesClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalEditorPalette.current
    var showProjectDropdown by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(palette.surface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Brand Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Code,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "CodeForge",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "${LanguageRegistry.languages.size - 1}+ Bahasa Pemrograman",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
            }

            IconButton(
                onClick = onOpenSettingsClick,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("drawer_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Pengaturan Editor",
                    tint = palette.textSecondary
                )
            }
        }

        // Active Project Selector Card
        Box {
            Surface(
                color = palette.surfaceElevated,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, palette.borderColor, RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showProjectDropdown = true }
                    .testTag("project_selector_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeProject?.name ?: "Memuat proyek...",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${files.size} file • Ketuk untuk ganti proyek",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            DropdownMenu(
                expanded = showProjectDropdown,
                onDismissRequest = { showProjectDropdown = false }
            ) {
                projects.forEach { proj ->
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = proj.name,
                                    fontWeight = if (proj.id == activeProject?.id) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.weight(1f)
                                )
                                if (projects.size > 1) {
                                    IconButton(
                                        onClick = {
                                            showProjectDropdown = false
                                            onDeleteProjectClick(proj)
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Hapus Proyek",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        },
                        onClick = {
                            showProjectDropdown = false
                            onSelectProject(proj)
                        }
                    )
                }
                HorizontalDivider()
                DropdownMenuItem(
                    leadingIcon = { Icon(Icons.Default.CreateNewFolder, contentDescription = null) },
                    text = { Text("Buat Proyek Baru") },
                    onClick = {
                        showProjectDropdown = false
                        onCreateProjectClick()
                    }
                )
            }
        }

        // Action row: + File Baru & Impor
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.accent.copy(alpha = 0.16f))
                    .border(1.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onCreateFileClick)
                    .testTag("drawer_new_file_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "File Baru",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.accent
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.surfaceElevated)
                    .border(1.dp, palette.borderColor, RoundedCornerShape(10.dp))
                    .clickable(onClick = onImportFileClick)
                    .testTag("drawer_import_file_button")
            ) {
                Icon(
                    imageVector = Icons.Default.UploadFile,
                    contentDescription = null,
                    tint = palette.textPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Impor File",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textPrimary
                )
            }
        }

        Text(
            text = "BERKAS PROYEK",
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary,
            modifier = Modifier.padding(top = 4.dp)
        )

        // File List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(files, key = { it.id }) { file ->
                val isSelected = file.id == activeFileId
                val isDirty = file.id in dirtyFileIds
                val lang = LanguageRegistry.byId(file.languageId)
                var menuOpen by remember { mutableStateOf(false) }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) palette.accent.copy(alpha = 0.14f) else palette.surface)
                        .border(
                            width = if (isSelected) 1.dp else 0.dp,
                            color = if (isSelected) palette.accent.copy(alpha = 0.5f) else palette.surface,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelectFile(file) }
                        .padding(start = 10.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(lang.badgeColor.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = lang.shortBadge,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = lang.badgeColor
                        )
                    }

                    Spacer(Modifier.width(10.dp))

                    Text(
                        text = file.relativePath,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isSelected) palette.textPrimary else palette.textSecondary,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    if (isDirty) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(palette.accent)
                        )
                        Spacer(Modifier.width(4.dp))
                    }

                    Box {
                        IconButton(
                            onClick = { menuOpen = true },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Opsi File ${file.name}",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false }
                        ) {
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.DriveFileRenameOutline, null) },
                                text = { Text("Ganti Nama") },
                                onClick = {
                                    menuOpen = false
                                    onRenameFileClick(file)
                                }
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.FileCopy, null) },
                                text = { Text("Duplikasi") },
                                onClick = {
                                    menuOpen = false
                                    onDuplicateFileClick(file)
                                }
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.Download, null) },
                                text = { Text("Ekspor ke Perangkat") },
                                onClick = {
                                    menuOpen = false
                                    onExportFileClick(file)
                                }
                            )
                            if (files.size > 1) {
                                HorizontalDivider()
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Default.Delete, null) },
                                    text = { Text("Hapus") },
                                    onClick = {
                                        menuOpen = false
                                        onDeleteFileClick(file)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Footer button: Browse all 35+ supported languages
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.surfaceElevated)
                .border(1.dp, palette.borderColor, RoundedCornerShape(12.dp))
                .clickable(onClick = onOpenLanguagesClick)
                .padding(horizontal = 12.dp)
                .testTag("drawer_all_languages_button"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Language,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Jelajahi Semua Bahasa Coding",
                style = MaterialTheme.typography.labelLarge,
                color = palette.textPrimary
            )
        }
    }
}
