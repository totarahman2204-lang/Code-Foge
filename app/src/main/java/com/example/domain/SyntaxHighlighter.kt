package com.example.domain

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.example.ui.theme.EditorThemePalette

object SyntaxHighlighter {

    fun highlight(
        code: String,
        language: CodeLanguage,
        palette: EditorThemePalette,
        searchMatches: List<IntRange> = emptyList(),
        activeMatchIndex: Int = -1
    ): AnnotatedString {
        if (code.isEmpty()) return AnnotatedString("")

        return buildAnnotatedString {
            append(code)

            val length = code.length
            var i = 0

            val keywordStyle = SpanStyle(color = palette.keyword, fontWeight = FontWeight.SemiBold)
            val typeStyle = SpanStyle(color = palette.type)
            val stringStyle = SpanStyle(color = palette.string)
            val numberStyle = SpanStyle(color = palette.number)
            val commentStyle = SpanStyle(color = palette.comment, fontStyle = FontStyle.Italic)
            val functionStyle = SpanStyle(color = palette.function)
            val tagStyle = SpanStyle(color = palette.tag, fontWeight = FontWeight.Medium)
            val attrStyle = SpanStyle(color = palette.attribute)
            val operatorStyle = SpanStyle(color = palette.operator)
            val annotationStyle = SpanStyle(color = palette.annotation)

            val singleComment = language.singleLineComment
            val blockStart = language.blockCommentStart
            val blockEnd = language.blockCommentEnd

            while (i < length) {
                val c = code[i]

                // 1. Block comments
                if (blockStart != null && blockEnd != null && code.startsWith(blockStart, i)) {
                    val endIdx = code.indexOf(blockEnd, i + blockStart.length)
                    val end = if (endIdx == -1) length else endIdx + blockEnd.length
                    addStyle(commentStyle, i, end)
                    i = end
                    continue
                }

                // 2. Single-line comments
                if (singleComment != null && code.startsWith(singleComment, i)) {
                    // Avoid treating https:// or http:// inside non-comment context if singleComment is "//"
                    val isUrlProtocol = singleComment == "//" && i > 0 && code[i - 1] == ':'
                    if (!isUrlProtocol) {
                        val endIdx = code.indexOf('\n', i)
                        val end = if (endIdx == -1) length else endIdx
                        addStyle(commentStyle, i, end)
                        i = end
                        continue
                    }
                }

                // 3. Markdown headings & inline formatting
                if (language.id == "markdown" && (i == 0 || code[i - 1] == '\n')) {
                    if (c == '#') {
                        val endIdx = code.indexOf('\n', i).let { if (it == -1) length else it }
                        addStyle(SpanStyle(color = palette.keyword, fontWeight = FontWeight.Bold), i, endIdx)
                        i = endIdx
                        continue
                    }
                    if (code.startsWith("```", i)) {
                        val endIdx = code.indexOf('\n', i).let { if (it == -1) length else it }
                        addStyle(annotationStyle, i, endIdx)
                        i = endIdx
                        continue
                    }
                }

                // 4. Strings ("...", '...', `...`)
                if (c == '"' || c == '\'' || c == '`') {
                    val quote = c
                    var end = i + 1
                    while (end < length) {
                        if (code[end] == '\\' && end + 1 < length) {
                            end += 2
                            continue
                        }
                        if (code[end] == quote) {
                            end++
                            break
                        }
                        if (code[end] == '\n' && quote != '`') {
                            break
                        }
                        end++
                    }
                    addStyle(stringStyle, i, end)
                    i = end
                    continue
                }

                // 5. HTML/XML/JSX Tags (<tag attr="val">)
                if (language.isMarkupTagLanguage && c == '<') {
                    val nextChar = if (i + 1 < length) code[i + 1] else ' '
                    if (nextChar.isLetter() || nextChar == '/' || nextChar == '!' || nextChar == '?') {
                        addStyle(operatorStyle, i, i + 1)
                        i++
                        if (i < length && (code[i] == '/' || code[i] == '!' || code[i] == '?')) {
                            addStyle(operatorStyle, i, i + 1)
                            i++
                        }
                        val tagStart = i
                        while (i < length && (code[i].isLetterOrDigit() || code[i] == '-' || code[i] == '_' || code[i] == ':')) {
                            i++
                        }
                        if (i > tagStart) {
                            addStyle(tagStyle, tagStart, i)
                        }
                        // Highlight attributes inside tag until '>'
                        while (i < length && code[i] != '>') {
                            val ch = code[i]
                            if (ch == '"' || ch == '\'') {
                                val q = ch
                                val sStart = i
                                i++
                                while (i < length && code[i] != q) {
                                    if (code[i] == '\\' && i + 1 < length) i++
                                    i++
                                }
                                if (i < length) i++
                                addStyle(stringStyle, sStart, i)
                            } else if (ch == '/' && i + 1 < length && code[i + 1] == '>') {
                                addStyle(operatorStyle, i, i + 2)
                                i += 2
                                break
                            } else if (ch.isLetter() || ch == '-' || ch == ':' || ch == '@') {
                                val attrStart = i
                                while (i < length && (code[i].isLetterOrDigit() || code[i] == '-' || code[i] == '_' || code[i] == ':' || code[i] == '.')) {
                                    i++
                                }
                                addStyle(attrStyle, attrStart, i)
                            } else {
                                i++
                            }
                        }
                        if (i < length && code[i] == '>') {
                            addStyle(operatorStyle, i, i + 1)
                            i++
                        }
                        continue
                    }
                }

                // 6. Annotations / Decorators / Preprocessor (#include, @Composable)
                if (c == '@' || (c == '#' && !language.isCssLanguage && language.singleLineComment != "#")) {
                    val start = i
                    i++
                    while (i < length && (code[i].isLetterOrDigit() || code[i] == '_' || code[i] == '-')) {
                        i++
                    }
                    if (i > start + 1) {
                        addStyle(annotationStyle, start, i)
                        continue
                    }
                }

                // 7. CSS hex colors (#38bdf8) or CSS at-rules
                if (language.isCssLanguage && c == '#') {
                    val start = i
                    i++
                    while (i < length && code[i].isLetterOrDigit()) i++
                    addStyle(numberStyle, start, i)
                    continue
                }

                // 8. Numbers
                if (c.isDigit() && (i == 0 || !code[i - 1].isLetterOrDigit())) {
                    val start = i
                    if (c == '0' && i + 1 < length && (code[i + 1] == 'x' || code[i + 1] == 'X' || code[i + 1] == 'b')) {
                        i += 2
                        while (i < length && (code[i].isLetterOrDigit() || code[i] == '_')) i++
                    } else {
                        while (i < length && (code[i].isDigit() || code[i] == '.' || code[i] == '_')) i++
                        // CSS units or numeric suffixes
                        while (i < length && (code[i].isLetter() || code[i] == '%')) i++
                    }
                    addStyle(numberStyle, start, i)
                    continue
                }

                // 9. Identifiers, Keywords, Types, Function calls, CSS properties
                if (c.isLetter() || c == '_' || c == '$') {
                    val start = i
                    i++
                    while (i < length && (code[i].isLetterOrDigit() || code[i] == '_' || code[i] == '-' && language.isCssLanguage || code[i] == '$')) {
                        i++
                    }
                    val word = code.substring(start, i)

                    // Look ahead past whitespace for '(' or ':'
                    var lookAhead = i
                    while (lookAhead < length && code[lookAhead] == ' ') lookAhead++
                    val nextCh = if (lookAhead < length) code[lookAhead] else '\u0000'

                    when {
                        word in language.keywords -> addStyle(keywordStyle, start, i)
                        word in language.types -> addStyle(typeStyle, start, i)
                        language.isCssLanguage && nextCh == ':' -> addStyle(attrStyle, start, i)
                        nextCh == '(' -> addStyle(functionStyle, start, i)
                        word[0].isUpperCase() && word.any { it.isLowerCase() } -> addStyle(typeStyle, start, i)
                    }
                    continue
                }

                // 10. Operators & Brackets
                if (c in "{}()[]+-*/%=!<>&|?:;") {
                    addStyle(operatorStyle, i, i + 1)
                }

                i++
            }

            // Overlay search match highlights
            searchMatches.forEachIndexed { idx, range ->
                val safeStart = range.first.coerceIn(0, length)
                val safeEnd = (range.last + 1).coerceIn(safeStart, length)
                if (safeStart < safeEnd) {
                    val bg = if (idx == activeMatchIndex) {
                        palette.accent.copy(alpha = 0.45f)
                    } else {
                        palette.searchMatchBackground
                    }
                    addStyle(SpanStyle(background = bg), safeStart, safeEnd)
                }
            }
        }
    }
}
