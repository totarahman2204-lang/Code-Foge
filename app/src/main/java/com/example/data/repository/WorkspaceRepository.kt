package com.example.data.repository

import android.content.Context
import com.example.data.local.CodeFileDao
import com.example.data.local.CodeFileEntity
import com.example.data.local.ProjectDao
import com.example.data.local.ProjectEntity
import com.example.domain.LanguageRegistry
import com.example.domain.ProjectTemplate
import com.example.domain.ProjectTemplates
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File

class WorkspaceRepository(
    private val context: Context,
    private val projectDao: ProjectDao,
    private val codeFileDao: CodeFileDao
) {
    val projectsFlow: Flow<List<ProjectEntity>> = projectDao.observeAllProjects()

    fun observeProjectFiles(projectId: Long): Flow<List<CodeFileEntity>> =
        codeFileDao.observeFilesForProject(projectId)

    fun getProjectDiskDirectory(projectId: Long): File {
        val dir = File(context.filesDir, "workspaces/project_$projectId")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    suspend fun ensureDefaultProjectSeeded(): Long = withContext(Dispatchers.IO) {
        val existing = projectDao.getAllProjectsOnce()
        if (existing.isNotEmpty()) {
            val first = existing.first()
            syncProjectToDisk(first.id)
            return@withContext first.id
        }
        val starter = ProjectTemplates.allTemplates.first()
        createProjectFromTemplate("CodeForge Studio", starter)
    }

    suspend fun createProjectFromTemplate(
        projectName: String,
        template: ProjectTemplate
    ): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val projectId = projectDao.insertProject(
            ProjectEntity(
                name = projectName.trim().ifEmpty { template.name },
                description = template.subtitle,
                templateId = template.id,
                createdAt = now,
                updatedAt = now
            )
        )
        val entities = template.files.map { spec ->
            val lang = LanguageRegistry.detectFromFileName(spec.name)
            CodeFileEntity(
                projectId = projectId,
                name = spec.name,
                relativePath = spec.name,
                content = spec.content,
                languageId = lang.id,
                isOpen = true,
                updatedAt = now
            )
        }
        codeFileDao.insertFiles(entities)
        syncProjectToDisk(projectId)
        projectId
    }

    suspend fun createFile(
        projectId: Long,
        fileName: String,
        initialContent: String? = null
    ): Long = withContext(Dispatchers.IO) {
        val cleanName = fileName.trim().replace("\\", "/").trimStart('/')
        val lang = LanguageRegistry.detectFromFileName(cleanName)
        val body = initialContent ?: lang.starterSnippet
        val now = System.currentTimeMillis()
        val fileId = codeFileDao.insertFile(
            CodeFileEntity(
                projectId = projectId,
                name = cleanName.substringAfterLast('/'),
                relativePath = cleanName,
                content = body,
                languageId = lang.id,
                isOpen = true,
                updatedAt = now
            )
        )
        touchProject(projectId, now)
        writeSingleFileToDisk(projectId, cleanName, body)
        fileId
    }

    suspend fun saveFileContent(
        projectId: Long,
        fileId: Long,
        relativePath: String,
        content: String
    ) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        codeFileDao.updateFileContent(fileId, content, now)
        touchProject(projectId, now)
        writeSingleFileToDisk(projectId, relativePath, content)
    }

    suspend fun renameFile(file: CodeFileEntity, newName: String) = withContext(Dispatchers.IO) {
        val clean = newName.trim().replace("\\", "/").trimStart('/')
        if (clean.isEmpty()) return@withContext
        val oldDiskFile = File(getProjectDiskDirectory(file.projectId), file.relativePath)
        if (oldDiskFile.exists()) oldDiskFile.delete()

        val parent = file.relativePath.substringBeforeLast('/', "")
        val newRel = if (parent.isNotEmpty() && !clean.contains('/')) "$parent/$clean" else clean
        val lang = LanguageRegistry.detectFromFileName(clean)
        val updated = file.copy(
            name = clean.substringAfterLast('/'),
            relativePath = newRel,
            languageId = lang.id,
            updatedAt = System.currentTimeMillis()
        )
        codeFileDao.updateFile(updated)
        writeSingleFileToDisk(file.projectId, newRel, updated.content)
    }

    suspend fun duplicateFile(file: CodeFileEntity): Long = withContext(Dispatchers.IO) {
        val base = file.name.substringBeforeLast('.', file.name)
        val ext = file.name.substringAfterLast('.', "")
        val copyName = if (ext.isNotEmpty() && file.name.contains('.')) {
            "${base}_copy.$ext"
        } else {
            "${base}_copy"
        }
        createFile(file.projectId, copyName, file.content)
    }

    suspend fun setFileOpen(fileId: Long, isOpen: Boolean) {
        codeFileDao.setFileOpen(fileId, isOpen)
    }

    suspend fun deleteFile(file: CodeFileEntity) = withContext(Dispatchers.IO) {
        codeFileDao.deleteFileById(file.id)
        val diskFile = File(getProjectDiskDirectory(file.projectId), file.relativePath)
        if (diskFile.exists()) diskFile.delete()
    }

    suspend fun deleteProject(projectId: Long) = withContext(Dispatchers.IO) {
        projectDao.deleteProjectById(projectId)
        val dir = getProjectDiskDirectory(projectId)
        if (dir.exists()) dir.deleteRecursively()
    }

    suspend fun syncProjectToDisk(projectId: Long) = withContext(Dispatchers.IO) {
        val dir = getProjectDiskDirectory(projectId)
        val files = codeFileDao.getFilesForProjectOnce(projectId)
        files.forEach { file ->
            val target = File(dir, file.relativePath)
            target.parentFile?.mkdirs()
            target.writeText(file.content, Charsets.UTF_8)
        }
    }

    private fun writeSingleFileToDisk(projectId: Long, relativePath: String, content: String) {
        val dir = getProjectDiskDirectory(projectId)
        val target = File(dir, relativePath)
        target.parentFile?.mkdirs()
        target.writeText(content, Charsets.UTF_8)
    }

    private suspend fun touchProject(projectId: Long, timestamp: Long) {
        projectDao.getProjectById(projectId)?.let { project ->
            projectDao.updateProject(project.copy(updatedAt = timestamp))
        }
    }
}
