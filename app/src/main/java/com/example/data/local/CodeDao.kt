package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun observeAllProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    suspend fun getAllProjectsOnce(): List<ProjectEntity>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getProjectById(id: Long): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteProjectById(id: Long)
}

@Dao
interface CodeFileDao {
    @Query("SELECT * FROM code_files WHERE projectId = :projectId ORDER BY name ASC")
    fun observeFilesForProject(projectId: Long): Flow<List<CodeFileEntity>>

    @Query("SELECT * FROM code_files WHERE projectId = :projectId ORDER BY name ASC")
    suspend fun getFilesForProjectOnce(projectId: Long): List<CodeFileEntity>

    @Query("SELECT * FROM code_files WHERE id = :fileId")
    suspend fun getFileById(fileId: Long): CodeFileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFile(file: CodeFileEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFiles(files: List<CodeFileEntity>)

    @Update
    suspend fun updateFile(file: CodeFileEntity)

    @Query("UPDATE code_files SET content = :content, updatedAt = :updatedAt WHERE id = :fileId")
    suspend fun updateFileContent(fileId: Long, content: String, updatedAt: Long)

    @Query("UPDATE code_files SET isOpen = :isOpen WHERE id = :fileId")
    suspend fun setFileOpen(fileId: Long, isOpen: Boolean)

    @Query("DELETE FROM code_files WHERE id = :fileId")
    suspend fun deleteFileById(fileId: Long)
}
