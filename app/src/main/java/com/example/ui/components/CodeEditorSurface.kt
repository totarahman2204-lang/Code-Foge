package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.preferences.EditorSettings
import com.example.domain.CodeDiagnostic
import com.example.domain.CodeLanguage
import com.example.domain.SyntaxHighlighter
import com.example.ui.FindReplaceState
import com.example.ui.theme.ForgeEmerald
import com.example.ui.theme.ForgeRose
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalEditorPalette

@Composable
fun CodeEditorSurface(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    language: CodeLanguage,
    settings: EditorSettings,
    findReplace: FindReplaceState,
    diagnostics: List<CodeDiagnostic>,
    onCursorJumpClick: () -> Unit,
    onLanguageBadgeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalEditorPalette.current
    val verticalScroll = rememberScrollState()
    val horizontalScroll = rememberScrollState()
    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

    val lineHeightSp = (settings.fontSizeSp * 1.55f).sp
    val codeTextStyle = TextStyle(
        fontFamily = JetBrainsMonoFamily,
        fontSize = settings.fontSizeSp.sp,
        lineHeight = lineHeightSp,
        color = palette.textPrimary
    )

    val cursorPos = value.selection.start.coerceIn(0, value.text.length)
    val (currentLine, currentCol) = remember(value.text, cursorPos) {
        val prefix = value.text.substring(0, cursorPos)
        val line = prefix.count { it == '\n' } + 1
        val lastNl = prefix.lastIndexOf('\n')
        val col = if (lastNl == -1) cursorPos + 1 else cursorPos - lastNl
        line to col
    }

    val lineStartOffsets = remember(value.text) {
        val offsets = mutableListOf(0)
        value.text.forEachIndexed { idx, ch ->
            if (ch == '\n') offsets.add(idx + 1)
        }
        offsets
    }
    val totalLines = lineStartOffsets.size

    val visualTransformation = remember(
        language.id,
        palette.id,
        findReplace.matches,
        findReplace.activeMatchIndex,
        value.text
    ) {
        VisualTransformation { text ->
            val highlighted = SyntaxHighlighter.highlight(
                code = text.text,
                language = language,
                palette = palette,
                searchMatches = findReplace.matches,
                activeMatchIndex = findReplace.activeMatchIndex
            )
            TransformedText(highlighted, OffsetMapping.Identity)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        // Editor body
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(verticalScroll)
        ) {
            if (settings.showLineNumbers) {
                val density = LocalDensity.current
                val gutterWidthDp = remember(totalLines) {
                    val digits = totalLines.toString().length.coerceAtLeast(2)
                    (digits * 10 + 18).dp
                }
                Box(
                    modifier = Modifier
                        .width(gutterWidthDp)
                        .background(palette.gutterBackground)
                        .padding(vertical = 12.dp, horizontal = 6.dp)
                ) {
                    val layout = textLayoutResult
                    if (settings.wordWrap && layout != null) {
                        // Position each line number at the exact visual Y of its first character
                        lineStartOffsets.forEachIndexed { idx, offset ->
                            val lineNum = idx + 1
                            val safeOffset = offset.coerceIn(0, value.text.length)
                            val visualLine = if (safeOffset <= layout.layoutInput.text.length) {
                                layout.getLineForOffset(safeOffset)
                            } else 0
                            val topPx = layout.getLineTop(visualLine)
                            val topDp = with(density) { topPx.toDp() }
                            val isActive = lineNum == currentLine
                            Text(
                                text = lineNum.toString(),
                                style = codeTextStyle.copy(
                                    color = if (isActive) palette.activeLineNumber else palette.gutterText,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                    textAlign = TextAlign.End
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = topDp)
                            )
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            for (lineNum in 1..totalLines) {
                                val isActive = lineNum == currentLine
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (isActive) palette.activeLineBackground else palette.gutterBackground,
                                            RoundedCornerShape(4.dp)
                                        )
                                        .padding(end = 2.dp),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Text(
                                        text = lineNum.toString(),
                                        style = codeTextStyle.copy(
                                            color = if (isActive) palette.activeLineNumber else palette.gutterText,
                                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // Vertical divider between gutter and code
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(palette.borderColor)
                )
            }

            // Code input field
            val editorModifier = if (settings.wordWrap) {
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(12.dp)
            } else {
                Modifier
                    .weight(1f)
                    .horizontalScroll(horizontalScroll)
                    .widthIn(min = 600.dp)
                    .padding(12.dp)
            }

            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = codeTextStyle,
                cursorBrush = SolidColor(palette.accent),
                visualTransformation = visualTransformation,
                onTextLayout = { textLayoutResult = it },
                modifier = editorModifier.testTag("code_editor_input"),
                decorationBox = { innerTextField ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (value.text.isEmpty()) {
                            Text(
                                text = "// Mulai menulis kode ${language.displayName} di sini...",
                                style = codeTextStyle.copy(color = palette.gutterText)
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }

        // Compact Status Footer Bar
        val firstError = diagnostics.firstOrNull { it.isError }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surface)
                .border(width = 1.dp, color = palette.borderColor)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onCursorJumpClick)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "Ln $currentLine, Col $currentCol",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textPrimary
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "${value.text.length} kar • $totalLines baris",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (firstError != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ForgeRose.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = "Kesalahan sintaks",
                            tint = ForgeRose,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = firstError.message,
                            style = MaterialTheme.typography.labelSmall,
                            color = ForgeRose,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 150.dp)
                        )
                    }
                } else if (diagnostics.any { !it.isError }) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Sintaks valid",
                        tint = ForgeEmerald,
                        modifier = Modifier.size(14.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(language.badgeColor.copy(alpha = 0.18f))
                        .clickable(onClick = onLanguageBadgeClick)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                        .testTag("status_language_badge")
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(language.badgeColor)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = language.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textPrimary
                    )
                }
            }
        }
    }
}
