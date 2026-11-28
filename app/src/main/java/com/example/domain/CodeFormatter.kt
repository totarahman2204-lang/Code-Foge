package com.example.domain

import org.json.JSONArray
import org.json.JSONObject

data class CodeDiagnostic(
    val isError: Boolean,
    val message: String,
    val line: Int? = null
)

object CodeFormatter {

    fun format(code: String, language: CodeLanguage, tabSize: Int = 2): Pair<String, String?> {
        val indentUnit = " ".repeat(tabSize.coerceIn(2, 8))
        return when (language.id) {
            "json" -> formatJson(code, tabSize)
            "html", "xml", "svg" -> formatMarkup(code, indentUnit) to "Dokumen ${language.displayName} dirapikan"
            "css", "scss", "javascript", "typescript", "jsx", "tsx",
            "kotlin", "java", "dart", "c", "cpp", "csharp", "go", "rust", "swift", "php" ->
                formatBraceCode(code, indentUnit) to "Indentasi ${language.displayName} dirapikan"
            else -> normalizeWhitespace(code) to "Spasi & baris dirapikan"
        }
    }

    private fun formatJson(code: String, tabSize: Int): Pair<String, String?> {
        val trimmed = code.trim()
        if (trimmed.isEmpty()) return "" to null
        return try {
            val formatted = if (trimmed.startsWith("[")) {
                JSONArray(trimmed).toString(tabSize)
            } else {
                JSONObject(trimmed).toString(tabSize)
            }
            formatted to "JSON valid & berhasil diformat"
        } catch (e: Exception) {
            code to "Format JSON gagal: ${e.message ?: "Sintaks tidak valid"}"
        }
    }

    private fun formatBraceCode(code: String, indentUnit: String): String {
        val lines = code.replace("\r\n", "\n").split("\n")
        val sb = StringBuilder()
        var indentLevel = 0
        lines.forEachIndexed { index, rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) {
                if (index < lines.lastIndex) sb.append('\n')
                return@forEachIndexed
            }

            val leadingClosers = trimmed.takeWhile { it == '}' || it == ']' || it == ')' }.length
            val currentIndent = (indentLevel - leadingClosers).coerceAtLeast(0)
            sb.append(indentUnit.repeat(currentIndent)).append(trimmed)
            if (index < lines.lastIndex) sb.append('\n')

            var delta = 0
            var inString: Char? = null
            var escaped = false
            for (ch in trimmed) {
                if (escaped) {
                    escaped = false
                    continue
                }
                if (ch == '\\' && inString != null) {
                    escaped = true
                    continue
                }
                if (ch == '"' || ch == '\'' || ch == '`') {
                    inString = when (inString) {
                        null -> ch
                        ch -> null
                        else -> inString
                    }
                    continue
                }
                if (inString == null) {
                    when (ch) {
                        '{', '[' -> delta++
                        '}', ']' -> delta--
                    }
                }
            }
            indentLevel = (indentLevel + delta).coerceAtLeast(0)
        }
        return sb.toString()
    }

    private fun formatMarkup(code: String, indentUnit: String): String {
        val normalized = code.replace("\r\n", "\n")
            .replace(Regex(">\\s*<"), ">\n<")
        val lines = normalized.split("\n")
        val sb = StringBuilder()
        var indent = 0
        val voidTags = setOf("meta", "link", "img", "br", "hr", "input", "area", "base", "col", "embed", "source", "track", "wbr")

        lines.forEachIndexed { idx, raw ->
            val line = raw.trim()
            if (line.isEmpty()) return@forEachIndexed

            val isClosing = line.startsWith("</")
            val isDecl = line.startsWith("<!") || line.startsWith("<?")
            if (isClosing) indent = (indent - 1).coerceAtLeast(0)

            sb.append(indentUnit.repeat(indent)).append(line)
            if (idx < lines.lastIndex) sb.append('\n')

            if (!isClosing && !isDecl && line.startsWith("<") && !line.endsWith("/>")) {
                val tagName = line.drop(1).takeWhile { it.isLetterOrDigit() }.lowercase()
                val hasInlineClose = line.contains("</$tagName>")
                if (tagName.isNotEmpty() && tagName !in voidTags && !hasInlineClose) {
                    indent++
                }
            }
        }
        return sb.toString().trimEnd()
    }

    private fun normalizeWhitespace(code: String): String {
        return code.replace("\r\n", "\n")
            .split("\n")
            .joinToString("\n") { it.trimEnd() }
    }

    fun toggleLineComment(
        code: String,
        selectionStart: Int,
        selectionEnd: Int,
        language: CodeLanguage
    ): Pair<String, Int> {
        val prefix = language.singleLineComment ?: "//"
        val lines = code.split("\n").toMutableList()

        // Find line indices touched by selection
        var offset = 0
        val targetLines = mutableListOf<Int>()
        for (idx in lines.indices) {
            val lineStart = offset
            val lineEnd = offset + lines[idx].length
            if (selectionEnd >= lineStart && selectionStart <= lineEnd) {
                targetLines.add(idx)
            }
            offset = lineEnd + 1
        }
        if (targetLines.isEmpty()) targetLines.add(0)

        val allCommented = targetLines.all { idx ->
            lines[idx].trimStart().startsWith(prefix)
        }

        var cursorDelta = 0
        for (idx in targetLines) {
            val line = lines[idx]
            if (allCommented) {
                val trimmed = line.trimStart()
                val leading = line.length - trimmed.length
                val removeLen = if (trimmed.startsWith("$prefix ")) prefix.length + 1 else prefix.length
                lines[idx] = line.substring(0, leading) + trimmed.drop(removeLen)
                cursorDelta -= removeLen
            } else {
                lines[idx] = "$prefix $line"
                cursorDelta += prefix.length + 1
            }
        }

        val updated = lines.joinToString("\n")
        val newCursor = (selectionEnd + cursorDelta).coerceIn(0, updated.length)
        return updated to newCursor
    }

    fun diagnose(code: String, language: CodeLanguage): List<CodeDiagnostic> {
        val diagnostics = mutableListOf<CodeDiagnostic>()
        if (language.id == "json" && code.isNotBlank()) {
            val trimmed = code.trim()
            try {
                if (trimmed.startsWith("[")) JSONArray(trimmed) else JSONObject(trimmed)
                diagnostics.add(CodeDiagnostic(isError = false, message = "JSON valid"))
            } catch (e: Exception) {
                diagnostics.add(CodeDiagnostic(isError = true, message = e.message ?: "Kesalahan sintaks JSON"))
            }
        } else if (language.id in setOf("javascript", "typescript", "kotlin", "java", "css", "scss", "c", "cpp", "csharp", "go", "rust", "php", "dart")) {
            var braces = 0
            var parens = 0
            var brackets = 0
            var inString: Char? = null
            var escaped = false
            for (ch in code) {
                if (escaped) {
                    escaped = false
                    continue
                }
                if (ch == '\\' && inString != null) {
                    escaped = true
                    continue
                }
                if (ch == '"' || ch == '\'') {
                    inString = if (inString == null) ch else if (inString == ch) null else inString
                    continue
                }
                if (inString == null) {
                    when (ch) {
                        '{' -> braces++
                        '}' -> braces--
                        '(' -> parens++
                        ')' -> parens--
                        '[' -> brackets++
                        ']' -> brackets--
                    }
                }
            }
            if (braces != 0) diagnostics.add(CodeDiagnostic(true, "Kurung kurawal '{ }' tidak seimbang ($braces)"))
            if (parens != 0) diagnostics.add(CodeDiagnostic(true, "Tanda kurung '( )' tidak seimbang ($parens)"))
            if (brackets != 0) diagnostics.add(CodeDiagnostic(true, "Kurung siku '[ ]' tidak seimbang ($brackets)"))
        }
        return diagnostics
    }
}
