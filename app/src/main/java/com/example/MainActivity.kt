package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.EditorViewModel
import com.example.ui.components.CodeForgeWorkspaceScreen
import com.example.ui.theme.CodeForgeTheme
import com.example.ui.theme.EditorThemes

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: EditorViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val editorPalette = EditorThemes.byId(settings.themeId)

            CodeForgeTheme(editorTheme = editorPalette) {
                CodeForgeWorkspaceScreen(viewModel = viewModel)
            }
        }
    }
}
