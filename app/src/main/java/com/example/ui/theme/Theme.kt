package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalEditorPalette = staticCompositionLocalOf { EditorThemes.TokyoNight }

@Composable
fun CodeForgeTheme(
    editorTheme: EditorThemePalette = EditorThemes.TokyoNight,
    content: @Composable () -> Unit
) {
    val colorScheme = if (editorTheme.isDark) {
        darkColorScheme(
            primary = editorTheme.accent,
            onPrimary = Color(0xFF0A0E17),
            primaryContainer = editorTheme.surfaceElevated,
            onPrimaryContainer = editorTheme.textPrimary,
            secondary = ForgeEmerald,
            onSecondary = Color(0xFF052E16),
            secondaryContainer = editorTheme.surfaceElevated,
            onSecondaryContainer = editorTheme.textPrimary,
            tertiary = ForgeViolet,
            background = editorTheme.background,
            onBackground = editorTheme.textPrimary,
            surface = editorTheme.surface,
            onSurface = editorTheme.textPrimary,
            surfaceVariant = editorTheme.surfaceElevated,
            onSurfaceVariant = editorTheme.textSecondary,
            outline = editorTheme.borderColor,
            error = ForgeRose,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = editorTheme.accent,
            onPrimary = Color.White,
            primaryContainer = editorTheme.surfaceElevated,
            onPrimaryContainer = editorTheme.textPrimary,
            secondary = Color(0xFF059669),
            onSecondary = Color.White,
            secondaryContainer = editorTheme.surfaceElevated,
            onSecondaryContainer = editorTheme.textPrimary,
            tertiary = Color(0xFF7C3AED),
            background = editorTheme.background,
            onBackground = editorTheme.textPrimary,
            surface = editorTheme.surface,
            onSurface = editorTheme.textPrimary,
            surfaceVariant = editorTheme.surfaceElevated,
            onSurfaceVariant = editorTheme.textSecondary,
            outline = editorTheme.borderColor,
            error = Color(0xFFDC2626),
            onError = Color.White
        )
    }

    CompositionLocalProvider(LocalEditorPalette provides editorTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CodeForgeTypography,
            content = content
        )
    }
}
