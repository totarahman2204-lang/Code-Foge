package com.example

import com.example.domain.CodeFormatter
import com.example.domain.LanguageRegistry
import com.example.domain.SyntaxHighlighter
import com.example.preview.LocalPreviewServer
import com.example.ui.theme.EditorThemes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlin.io.path.createTempDirectory

class CodeForgeEngineTest {

    @Test
    fun languageRegistry_detectsMultipleLanguagesAndCustomExtensions() {
        assertEquals("html", LanguageRegistry.detectFromFileName("index.html").id)
        assertEquals("kotlin", LanguageRegistry.detectFromFileName("MainActivity.kt").id)
        assertEquals("python", LanguageRegistry.detectFromFileName("train.py").id)
        assertEquals("rust", LanguageRegistry.detectFromFileName("lib.rs").id)
        assertEquals("go", LanguageRegistry.detectFromFileName("server.go").id)
        assertEquals("dockerfile", LanguageRegistry.detectFromFileName("Dockerfile").id)
        assertEquals("makefile", LanguageRegistry.detectFromFileName("Makefile").id)
        assertEquals("custom_zig", LanguageRegistry.detectFromFileName("main.zig").id)
    }

    @Test
    fun syntaxHighlighter_appliesStylesAndSearchMatches() {
        val code = """fun greet() { return "Halo" }"""
        val styled = SyntaxHighlighter.highlight(
            code = code,
            language = LanguageRegistry.byId("kotlin"),
            palette = EditorThemes.TokyoNight,
            searchMatches = listOf(4..8),
            activeMatchIndex = 0
        )
        assertEquals(code, styled.text)
        assertTrue(styled.spanStyles.isNotEmpty())
    }

    @Test
    fun codeFormatter_formatsBraceCodeAndTogglesComments() {
        val messy = "function test() {\nconsole.log('hi');\n}"
        val (formatted, _) = CodeFormatter.format(messy, LanguageRegistry.byId("javascript"), tabSize = 2)
        assertTrue(formatted.contains("  console.log('hi');"))

        val (commented, _) = CodeFormatter.toggleLineComment(
            code = "const x = 1;",
            selectionStart = 0,
            selectionEnd = 5,
            language = LanguageRegistry.byId("javascript")
        )
        assertEquals("// const x = 1;", commented)

        val (uncommented, _) = CodeFormatter.toggleLineComment(
            code = commented,
            selectionStart = 0,
            selectionEnd = 5,
            language = LanguageRegistry.byId("javascript")
        )
        assertEquals("const x = 1;", uncommented)
    }

    @Test
    fun localPreviewServer_servesHtmlAndSmartPreviewOverHttp() {
        val tempDir: File = createTempDirectory("codeforge_srv_test").toFile()
        try {
            File(tempDir, "index.html").writeText("<h1>Halo CodeForge</h1>")
            File(tempDir, "app.js").writeText("console.log('ok');")

            val server = LocalPreviewServer()
            server.updateTarget(tempDir, "index.html")
            server.start()

            // Wait briefly for server socket bind
            var baseUrl: String? = null
            val deadline = System.currentTimeMillis() + 3000
            while (baseUrl == null && System.currentTimeMillis() < deadline) {
                baseUrl = server.baseUrl.value
                if (baseUrl == null) Thread.sleep(25)
            }
            assertNotNull(baseUrl)

            val htmlConn = URL("$baseUrl/index.html").openConnection() as HttpURLConnection
            assertEquals(200, htmlConn.responseCode)
            val htmlBody = htmlConn.inputStream.bufferedReader().readText()
            assertTrue(htmlBody.contains("<h1>Halo CodeForge</h1>"))
            htmlConn.disconnect()

            val jsPreviewUrl = server.buildPreviewUrl("app.js")
            assertNotNull(jsPreviewUrl)
            val jsConn = URL(jsPreviewUrl).openConnection() as HttpURLConnection
            assertEquals(200, jsConn.responseCode)
            val jsBody = jsConn.inputStream.bufferedReader().readText()
            assertTrue(jsBody.contains("Browser JS Runner"))
            assertFalse(jsBody.isBlank())
            jsConn.disconnect()

            server.stop()
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
