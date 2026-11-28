package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.editorDataStore: DataStore<Preferences> by preferencesDataStore(name = "codeforge_prefs")

data class EditorSettings(
    val themeId: String = "tokyo_night",
    val fontSizeSp: Int = 14,
    val tabSize: Int = 2,
    val wordWrap: Boolean = false,
    val showLineNumbers: Boolean = true,
    val autoCloseBrackets: Boolean = true,
    val autoSave: Boolean = true,
    val activeProjectId: Long = -1L,
    val activeFileId: Long = -1L
)

class EditorPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_ID = stringPreferencesKey("theme_id")
        val FONT_SIZE_SP = intPreferencesKey("font_size_sp")
        val TAB_SIZE = intPreferencesKey("tab_size")
        val WORD_WRAP = booleanPreferencesKey("word_wrap")
        val SHOW_LINE_NUMBERS = booleanPreferencesKey("show_line_numbers")
        val AUTO_CLOSE_BRACKETS = booleanPreferencesKey("auto_close_brackets")
        val AUTO_SAVE = booleanPreferencesKey("auto_save")
        val ACTIVE_PROJECT_ID = longPreferencesKey("active_project_id")
        val ACTIVE_FILE_ID = longPreferencesKey("active_file_id")
    }

    val settingsFlow: Flow<EditorSettings> = context.editorDataStore.data.map { prefs ->
        EditorSettings(
            themeId = prefs[Keys.THEME_ID] ?: "tokyo_night",
            fontSizeSp = prefs[Keys.FONT_SIZE_SP] ?: 14,
            tabSize = prefs[Keys.TAB_SIZE] ?: 2,
            wordWrap = prefs[Keys.WORD_WRAP] ?: false,
            showLineNumbers = prefs[Keys.SHOW_LINE_NUMBERS] ?: true,
            autoCloseBrackets = prefs[Keys.AUTO_CLOSE_BRACKETS] ?: true,
            autoSave = prefs[Keys.AUTO_SAVE] ?: true,
            activeProjectId = prefs[Keys.ACTIVE_PROJECT_ID] ?: -1L,
            activeFileId = prefs[Keys.ACTIVE_FILE_ID] ?: -1L
        )
    }

    suspend fun updateTheme(themeId: String) {
        context.editorDataStore.edit { it[Keys.THEME_ID] = themeId }
    }

    suspend fun updateFontSize(sizeSp: Int) {
        context.editorDataStore.edit { it[Keys.FONT_SIZE_SP] = sizeSp.coerceIn(11, 24) }
    }

    suspend fun updateTabSize(tabSize: Int) {
        context.editorDataStore.edit { it[Keys.TAB_SIZE] = if (tabSize == 4) 4 else 2 }
    }

    suspend fun updateWordWrap(enabled: Boolean) {
        context.editorDataStore.edit { it[Keys.WORD_WRAP] = enabled }
    }

    suspend fun updateShowLineNumbers(enabled: Boolean) {
        context.editorDataStore.edit { it[Keys.SHOW_LINE_NUMBERS] = enabled }
    }

    suspend fun updateAutoCloseBrackets(enabled: Boolean) {
        context.editorDataStore.edit { it[Keys.AUTO_CLOSE_BRACKETS] = enabled }
    }

    suspend fun updateAutoSave(enabled: Boolean) {
        context.editorDataStore.edit { it[Keys.AUTO_SAVE] = enabled }
    }

    suspend fun setActiveSelection(projectId: Long, fileId: Long) {
        context.editorDataStore.edit {
            it[Keys.ACTIVE_PROJECT_ID] = projectId
            it[Keys.ACTIVE_FILE_ID] = fileId
        }
    }
}
