package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalEditorPalette

private data class QuickKey(
    val label: String,
    val insertValue: String
)

private val quickKeys = listOf(
    QuickKey("TAB", "TAB"),
    QuickKey("{ }", "{}"),
    QuickKey("( )", "()"),
    QuickKey("[ ]", "[]"),
    QuickKey("< >", "<>"),
    QuickKey("\"", "\"\""),
    QuickKey("'", "''"),
    QuickKey(";", ";"),
    QuickKey(":", ":"),
    QuickKey("=", "="),
    QuickKey("=>", "=>"),
    QuickKey("/", "/"),
    QuickKey("$", "$"),
    QuickKey("#", "#"),
    QuickKey("@", "@"),
    QuickKey("&&", "&&"),
    QuickKey("||", "||")
)

@Composable
fun QuickSymbolBar(
    canUndo: Boolean,
    canRedo: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onInsertSymbol: (String) -> Unit,
    onToggleComment: () -> Unit,
    onFormatCode: () -> Unit,
    onOpenSnippets: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalEditorPalette.current
    val scrollState = rememberScrollState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.surface)
            .border(width = 1.dp, color = palette.borderColor)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onUndo,
            enabled = canUndo,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("undo_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Undo,
                contentDescription = "Urungkan",
                tint = if (canUndo) palette.textPrimary else palette.gutterText,
                modifier = Modifier.size(19.dp)
            )
        }

        IconButton(
            onClick = onRedo,
            enabled = canRedo,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("redo_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Redo,
                contentDescription = "Ulangi",
                tint = if (canRedo) palette.textPrimary else palette.gutterText,
                modifier = Modifier.size(19.dp)
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(scrollState)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            quickKeys.forEach { key ->
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.surfaceElevated)
                        .border(1.dp, palette.borderColor, RoundedCornerShape(8.dp))
                        .clickable { onInsertSymbol(key.insertValue) }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = key.label,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary
                    )
                }
            }
        }

        IconButton(
            onClick = onToggleComment,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("toggle_comment_button")
        ) {
            Icon(
                imageVector = Icons.Default.Comment,
                contentDescription = "Komentar Baris",
                tint = palette.textSecondary,
                modifier = Modifier.size(18.dp)
            )
        }

        IconButton(
            onClick = onFormatCode,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("format_code_button")
        ) {
            Icon(
                imageVector = Icons.Default.AutoFixHigh,
                contentDescription = "Rapikan Kode",
                tint = palette.accent,
                modifier = Modifier.size(19.dp)
            )
        }

        IconButton(
            onClick = onOpenSnippets,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("snippets_button")
        ) {
            Icon(
                imageVector = Icons.Default.Code,
                contentDescription = "Sisipkan Snippet",
                tint = palette.textPrimary,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}
