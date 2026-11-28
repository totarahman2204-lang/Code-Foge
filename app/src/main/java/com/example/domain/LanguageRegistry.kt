package com.example.domain

import androidx.compose.ui.graphics.Color

enum class LanguageCategory(val label: String) {
    WEB("Web & Frontend"),
    MOBILE_JVM("Mobile & JVM"),
    SYSTEMS("Sistem & Native"),
    SCRIPTING("Scripting & Backend"),
    DATA_CONFIG("Data, Query & Config")
}

data class CodeSnippet(
    val title: String,
    val description: String,
    val code: String
)

data class CodeLanguage(
    val id: String,
    val displayName: String,
    val shortBadge: String,
    val badgeColor: Color,
    val category: LanguageCategory,
    val extensions: List<String>,
    val keywords: Set<String> = emptySet(),
    val types: Set<String> = emptySet(),
    val singleLineComment: String? = "//",
    val blockCommentStart: String? = "/*",
    val blockCommentEnd: String? = "*/",
    val isMarkupTagLanguage: Boolean = false,
    val isCssLanguage: Boolean = false,
    val supportsLiveWebPreview: Boolean = false,
    val supportsDirectJsExecution: Boolean = false,
    val starterSnippet: String = "",
    val snippets: List<CodeSnippet> = emptyList()
)

object LanguageRegistry {

    val languages: List<CodeLanguage> = listOf(
        CodeLanguage(
            id = "html",
            displayName = "HTML5",
            shortBadge = "HTML",
            badgeColor = Color(0xFFE34F26),
            category = LanguageCategory.WEB,
            extensions = listOf("html", "htm", "xhtml"),
            keywords = setOf("DOCTYPE", "html", "head", "body", "script", "style", "meta", "link"),
            singleLineComment = null,
            blockCommentStart = "<!--",
            blockCommentEnd = "-->",
            isMarkupTagLanguage = true,
            supportsLiveWebPreview = true,
            starterSnippet = """<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Halaman Baru</title>
</head>
<body>
  <h1>Halo Dunia!</h1>
</body>
</html>""",
            snippets = listOf(
                CodeSnippet(
                    "HTML5 Boilerplate",
                    "Struktur dasar dokumen HTML5 responsif",
                    """<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Dokumen</title>
  <link rel="stylesheet" href="styles.css" />
</head>
<body>
  <main class="container">
    <h1>Selamat Datang</h1>
  </main>
  <script src="app.js"></script>
</body>
</html>"""
                ),
                CodeSnippet(
                    "Card Component",
                    "Kartu UI HTML semantik",
                    """<article class="card">
  <header class="card-header">
    <h2>Judul Kartu</h2>
  </header>
  <p>Konten deskripsi singkat di dalam kartu.</p>
  <button class="btn" type="button">Aksi</button>
</article>"""
                ),
                CodeSnippet(
                    "Form Input",
                    "Formulir input dengan label aksesibel",
                    """<form id="contactForm">
  <label for="email">Email</label>
  <input id="email" type="email" placeholder="nama@domain.com" required />
  <button type="submit">Kirim</button>
</form>"""
                )
            )
        ),
        CodeLanguage(
            id = "css",
            displayName = "CSS3",
            shortBadge = "CSS",
            badgeColor = Color(0xFF264DE4),
            category = LanguageCategory.WEB,
            extensions = listOf("css"),
            keywords = setOf(
                "@media", "@keyframes", "@import", "@layer", "@supports", "!important",
                "flex", "grid", "block", "inline-block", "none", "auto", "inherit", "solid",
                "relative", "absolute", "fixed", "sticky", "center", "space-between"
            ),
            singleLineComment = null,
            blockCommentStart = "/*",
            blockCommentEnd = "*/",
            isCssLanguage = true,
            supportsLiveWebPreview = true,
            starterSnippet = """:root {
  --primary: #38bdf8;
  --bg: #0f172a;
}

body {
  margin: 0;
  font-family: system-ui, sans-serif;
  background: var(--bg);
  color: #f8fafc;
}""",
            snippets = listOf(
                CodeSnippet(
                    "Flexbox Center",
                    "Layout center vertikal & horizontal",
                    """.center-box {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 1rem;
}"""
                ),
                CodeSnippet(
                    "CSS Grid Responsive",
                    "Grid kartu otomatis responsif",
                    """.grid-auto {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 1.25rem;
}"""
                ),
                CodeSnippet(
                    "Glassmorphism Card",
                    "Efek kaca modern dengan backdrop blur",
                    """.glass-card {
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.16);
  border-radius: 16px;
  padding: 1.5rem;
}"""
                )
            )
        ),
        CodeLanguage(
            id = "scss",
            displayName = "SCSS / SASS",
            shortBadge = "SCSS",
            badgeColor = Color(0xFFCD6799),
            category = LanguageCategory.WEB,
            extensions = listOf("scss", "sass"),
            keywords = setOf("@mixin", "@include", "@use", "@forward", "@extend", "@if", "@else", "!default"),
            singleLineComment = "//",
            isCssLanguage = true,
            supportsLiveWebPreview = true,
            starterSnippet = """${'$'}accent: #38bdf8;

@mixin card-shadow {
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.25);
}

.panel {
  border-color: ${'$'}accent;
  @include card-shadow;
}"""
        ),
        CodeLanguage(
            id = "javascript",
            displayName = "JavaScript",
            shortBadge = "JS",
            badgeColor = Color(0xFFF7DF1E),
            category = LanguageCategory.WEB,
            extensions = listOf("js", "mjs", "cjs"),
            keywords = setOf(
                "const", "let", "var", "function", "return", "if", "else", "for", "while", "do",
                "switch", "case", "break", "continue", "default", "try", "catch", "finally", "throw",
                "async", "await", "import", "export", "from", "class", "extends", "new", "this",
                "super", "typeof", "instanceof", "in", "of", "true", "false", "null", "undefined"
            ),
            types = setOf(
                "Array", "Object", "String", "Number", "Boolean", "Promise", "Map", "Set",
                "Date", "Math", "JSON", "console", "document", "window", "fetch"
            ),
            supportsLiveWebPreview = true,
            supportsDirectJsExecution = true,
            starterSnippet = """// JavaScript ES6+
const salam = (nama) => `Halo, ${'$'}{nama}!`;
console.log(salam("Developer"));
""",
            snippets = listOf(
                CodeSnippet(
                    "Fetch API Async",
                    "Ambil data JSON menggunakan async/await",
                    """async function loadData(url) {
  try {
    const res = await fetch(url);
    if (!res.ok) throw new Error(`HTTP ${'$'}{res.status}`);
    const data = await res.json();
    console.log(data);
    return data;
  } catch (err) {
    console.error("Gagal memuat:", err.message);
  }
}"""
                ),
                CodeSnippet(
                    "DOM Event Listener",
                    "Menangani klik tombol dengan aman",
                    """document.querySelector("#btn")?.addEventListener("click", (e) => {
  e.preventDefault();
  console.log("Tombol diklik pada", new Date().toLocaleTimeString());
});"""
                )
            )
        ),
        CodeLanguage(
            id = "typescript",
            displayName = "TypeScript",
            shortBadge = "TS",
            badgeColor = Color(0xFF3178C6),
            category = LanguageCategory.WEB,
            extensions = listOf("ts", "mts"),
            keywords = setOf(
                "const", "let", "var", "function", "return", "if", "else", "for", "while",
                "switch", "case", "break", "try", "catch", "async", "await", "import", "export",
                "from", "interface", "type", "enum", "implements", "class", "extends", "public",
                "private", "protected", "readonly", "as", "is", "keyof", "true", "false", "null", "undefined"
            ),
            types = setOf(
                "string", "number", "boolean", "void", "any", "unknown", "never", "Record",
                "Partial", "Required", "Promise", "Array", "Map", "Set"
            ),
            supportsLiveWebPreview = true,
            starterSnippet = """interface User {
  id: number;
  name: string;
  role: "admin" | "member";
}

function greet(user: User): string {
  return `Selamat datang, ${'$'}{user.name} (${'$'}{user.role})`;
}"""
        ),
        CodeLanguage(
            id = "jsx",
            displayName = "React JSX",
            shortBadge = "JSX",
            badgeColor = Color(0xFF61DAFB),
            category = LanguageCategory.WEB,
            extensions = listOf("jsx"),
            keywords = setOf(
                "const", "let", "function", "return", "import", "export", "default", "from",
                "if", "else", "true", "false", "null"
            ),
            types = setOf("React", "useState", "useEffect", "useMemo", "useCallback"),
            isMarkupTagLanguage = true,
            supportsLiveWebPreview = true,
            starterSnippet = """import { useState } from "react";

export default function Counter() {
  const [count, setCount] = useState(0);
  return (
    <button onClick={() => setCount(c => c + 1)}>
      Klik: {count}
    </button>
  );
}"""
        ),
        CodeLanguage(
            id = "tsx",
            displayName = "React TSX",
            shortBadge = "TSX",
            badgeColor = Color(0xFF00D8FF),
            category = LanguageCategory.WEB,
            extensions = listOf("tsx"),
            keywords = setOf(
                "const", "let", "function", "return", "import", "export", "default", "from",
                "interface", "type", "if", "else", "true", "false", "null"
            ),
            types = setOf("React", "FC", "useState", "useEffect", "string", "number", "boolean"),
            isMarkupTagLanguage = true,
            supportsLiveWebPreview = true,
            starterSnippet = """interface Props {
  title: string;
}

export function Banner({ title }: Props) {
  return <header className="banner"><h1>{title}</h1></header>;
}"""
        ),
        CodeLanguage(
            id = "vue",
            displayName = "Vue SFC",
            shortBadge = "VUE",
            badgeColor = Color(0xFF42B883),
            category = LanguageCategory.WEB,
            extensions = listOf("vue"),
            keywords = setOf("template", "script", "setup", "style", "const", "ref", "computed", "import", "from"),
            isMarkupTagLanguage = true,
            supportsLiveWebPreview = true,
            starterSnippet = """<template>
  <button @click="count++">Hitung: {{ count }}</button>
</template>

<script setup>
import { ref } from 'vue'
const count = ref(0)
</script>"""
        ),
        CodeLanguage(
            id = "svelte",
            displayName = "Svelte",
            shortBadge = "SVL",
            badgeColor = Color(0xFFFF3E00),
            category = LanguageCategory.WEB,
            extensions = listOf("svelte"),
            keywords = setOf("script", "style", "let", "export", "if", "each", "await"),
            isMarkupTagLanguage = true,
            supportsLiveWebPreview = true,
            starterSnippet = """<script>
  let name = 'CodeForge';
</script>

<h1>Halo {name}!</h1>"""
        ),
        CodeLanguage(
            id = "json",
            displayName = "JSON",
            shortBadge = "JSON",
            badgeColor = Color(0xFFF59E0B),
            category = LanguageCategory.DATA_CONFIG,
            extensions = listOf("json", "jsonc"),
            keywords = setOf("true", "false", "null"),
            singleLineComment = null,
            blockCommentStart = null,
            blockCommentEnd = null,
            supportsLiveWebPreview = true,
            starterSnippet = """{
  "app": "CodeForge",
  "version": "1.0.0",
  "features": ["syntax-highlighting", "live-preview", "browser-server"],
  "active": true
}"""
        ),
        CodeLanguage(
            id = "xml",
            displayName = "XML",
            shortBadge = "XML",
            badgeColor = Color(0xFFF97316),
            category = LanguageCategory.DATA_CONFIG,
            extensions = listOf("xml", "plist", "manifest"),
            singleLineComment = null,
            blockCommentStart = "<!--",
            blockCommentEnd = "-->",
            isMarkupTagLanguage = true,
            supportsLiveWebPreview = true,
            starterSnippet = """<?xml version="1.0" encoding="utf-8"?>
<config>
  <server host="127.0.0.1" port="8080" />
</config>"""
        ),
        CodeLanguage(
            id = "svg",
            displayName = "SVG Vector",
            shortBadge = "SVG",
            badgeColor = Color(0xFFFFB13B),
            category = LanguageCategory.WEB,
            extensions = listOf("svg"),
            singleLineComment = null,
            blockCommentStart = "<!--",
            blockCommentEnd = "-->",
            isMarkupTagLanguage = true,
            supportsLiveWebPreview = true,
            starterSnippet = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 240 120" width="240" height="120">
  <defs>
    <linearGradient id="g" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0%" stop-color="#38bdf8" />
      <stop offset="100%" stop-color="#818cf8" />
    </linearGradient>
  </defs>
  <rect x="10" y="10" width="220" height="100" rx="20" fill="url(#g)" />
  <text x="120" y="68" text-anchor="middle" fill="#ffffff" font-family="sans-serif" font-size="22" font-weight="bold">CodeForge SVG</text>
</svg>"""
        ),
        CodeLanguage(
            id = "markdown",
            displayName = "Markdown",
            shortBadge = "MD",
            badgeColor = Color(0xFF94A3B8),
            category = LanguageCategory.DATA_CONFIG,
            extensions = listOf("md", "markdown", "mdx"),
            singleLineComment = null,
            blockCommentStart = null,
            blockCommentEnd = null,
            supportsLiveWebPreview = true,
            starterSnippet = """# Dokumentasi Proyek

Ditulis dengan **Markdown** dan dapat dipratinjau langsung di browser.

## Fitur Utama
- Penyorotan sintaks multi-bahasa
- Server HTTP lokal untuk pratinjau browser
- Konsol JavaScript real-time

```js
console.log("Halo CodeForge!");
```"""
        ),
        CodeLanguage(
            id = "kotlin",
            displayName = "Kotlin",
            shortBadge = "KT",
            badgeColor = Color(0xFF7F52FF),
            category = LanguageCategory.MOBILE_JVM,
            extensions = listOf("kt", "kts"),
            keywords = setOf(
                "package", "import", "fun", "val", "var", "class", "data", "sealed", "enum",
                "interface", "object", "companion", "override", "open", "abstract", "private",
                "public", "internal", "protected", "if", "else", "when", "for", "while", "do",
                "return", "throw", "try", "catch", "finally", "suspend", "inline", "in", "is",
                "as", "true", "false", "null", "by", "this", "super"
            ),
            types = setOf(
                "String", "Int", "Long", "Float", "Double", "Boolean", "Unit", "List",
                "MutableList", "Map", "Set", "Flow", "StateFlow", "Modifier", "Composable"
            ),
            starterSnippet = """package com.example.demo

data class Task(val id: Int, val title: String, val done: Boolean = false)

fun main() {
    val tasks = listOf(Task(1, "Bangun UI Compose", true))
    tasks.forEach { println("${'$'}{it.id}. ${'$'}{it.title}") }
}""",
            snippets = listOf(
                CodeSnippet(
                    "Jetpack Compose Screen",
                    "Template Composable screen Material 3",
                    """@Composable
fun GreetingCard(name: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier.padding(16.dp)) {
        Text(
            text = "Halo, ${'$'}name!",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(16.dp)
        )
    }
}"""
                ),
                CodeSnippet(
                    "ViewModel StateFlow",
                    "ViewModel MVVM dengan MutableStateFlow",
                    """class MainViewModel : ViewModel() {
    private val _uiState = MutableStateFlow("Siap")
    val uiState: StateFlow<String> = _uiState.asStateFlow()
}"""
                )
            )
        ),
        CodeLanguage(
            id = "java",
            displayName = "Java",
            shortBadge = "JAVA",
            badgeColor = Color(0xFFEA2D2E),
            category = LanguageCategory.MOBILE_JVM,
            extensions = listOf("java"),
            keywords = setOf(
                "package", "import", "public", "private", "protected", "class", "interface",
                "enum", "extends", "implements", "static", "final", "void", "return", "if",
                "else", "switch", "case", "default", "for", "while", "do", "break", "continue",
                "try", "catch", "finally", "throw", "throws", "new", "this", "super", "true", "false", "null"
            ),
            types = setOf("String", "Integer", "Boolean", "List", "ArrayList", "Map", "HashMap", "System", "int", "double", "boolean"),
            starterSnippet = """public class Main {
    public static void main(String[] args) {
        System.out.println("Halo dari Java!");
    }
}"""
        ),
        CodeLanguage(
            id = "dart",
            displayName = "Dart / Flutter",
            shortBadge = "DART",
            badgeColor = Color(0xFF0175C2),
            category = LanguageCategory.MOBILE_JVM,
            extensions = listOf("dart"),
            keywords = setOf(
                "import", "library", "part", "class", "extends", "implements", "with", "mixin",
                "abstract", "final", "const", "var", "late", "required", "void", "return",
                "if", "else", "switch", "case", "for", "while", "async", "await", "Future",
                "Stream", "true", "false", "null", "override"
            ),
            types = setOf("String", "int", "double", "bool", "List", "Map", "Widget", "BuildContext", "StatelessWidget"),
            starterSnippet = """void main() {
  final pesan = 'Halo Dart & Flutter!';
  print(pesan);
}"""
        ),
        CodeLanguage(
            id = "scala",
            displayName = "Scala",
            shortBadge = "SCALA",
            badgeColor = Color(0xFFDC322F),
            category = LanguageCategory.MOBILE_JVM,
            extensions = listOf("scala", "sc"),
            keywords = setOf("package", "import", "object", "class", "trait", "case", "def", "val", "var", "if", "else", "match", "for", "yield", "extends"),
            types = setOf("String", "Int", "Boolean", "Option", "Some", "None", "List", "Seq")
        ),
        CodeLanguage(
            id = "groovy",
            displayName = "Groovy / Gradle",
            shortBadge = "GRV",
            badgeColor = Color(0xFF4298B8),
            category = LanguageCategory.MOBILE_JVM,
            extensions = listOf("groovy", "gradle"),
            keywords = setOf("def", "class", "import", "package", "if", "else", "for", "in", "return", "plugins", "dependencies", "implementation"),
            types = setOf("String", "List", "Map")
        ),
        CodeLanguage(
            id = "python",
            displayName = "Python",
            shortBadge = "PY",
            badgeColor = Color(0xFF3776AB),
            category = LanguageCategory.SCRIPTING,
            extensions = listOf("py", "pyw"),
            keywords = setOf(
                "def", "class", "import", "from", "as", "return", "yield", "if", "elif", "else",
                "for", "while", "break", "continue", "pass", "try", "except", "finally", "raise",
                "with", "lambda", "async", "await", "in", "is", "not", "and", "or", "True", "False", "None"
            ),
            types = setOf("int", "float", "str", "bool", "list", "dict", "set", "tuple", "print", "len", "range"),
            singleLineComment = "#",
            blockCommentStart = "\"\"\"",
            blockCommentEnd = "\"\"\"",
            starterSnippet = """def sapa(nama: str) -> str:
    return f"Halo, {nama}!"

if __name__ == "__main__":
    for i in range(1, 4):
        print(f"{i}. {sapa('Pythonista')}")""",
            snippets = listOf(
                CodeSnippet(
                    "Python Class",
                    "Dataclass Python modern",
                    """from dataclasses import dataclass

@dataclass
class Produk:
    nama: str
    harga: int

item = Produk("Keyboard", 450000)
print(item)"""
                )
            )
        ),
        CodeLanguage(
            id = "php",
            displayName = "PHP",
            shortBadge = "PHP",
            badgeColor = Color(0xFF777BB4),
            category = LanguageCategory.SCRIPTING,
            extensions = listOf("php", "phtml"),
            keywords = setOf(
                "php", "echo", "print", "function", "class", "public", "private", "protected",
                "static", "namespace", "use", "return", "if", "elseif", "else", "foreach", "as",
                "for", "while", "try", "catch", "new", "true", "false", "null", "require", "include"
            ),
            types = setOf("array", "string", "int", "bool", "float", "void"),
            isMarkupTagLanguage = true,
            starterSnippet = """<?php
declare(strict_types=1);

function salam(string ${'$'}nama): string {
    return "Halo, ${'$'}nama!";
}

echo salam("PHP 8");
"""
        ),
        CodeLanguage(
            id = "ruby",
            displayName = "Ruby",
            shortBadge = "RB",
            badgeColor = Color(0xFFCC342D),
            category = LanguageCategory.SCRIPTING,
            extensions = listOf("rb", "rake"),
            keywords = setOf("def", "end", "class", "module", "if", "elsif", "else", "unless", "do", "return", "require", "true", "false", "nil"),
            types = setOf("puts", "print", "String", "Array", "Hash"),
            singleLineComment = "#",
            blockCommentStart = "=begin",
            blockCommentEnd = "=end",
            starterSnippet = """def sapa(nama)
  "Halo, #{nama}!"
end

puts sapa("Ruby")"""
        ),
        CodeLanguage(
            id = "go",
            displayName = "Go",
            shortBadge = "GO",
            badgeColor = Color(0xFF00ADD8),
            category = LanguageCategory.SYSTEMS,
            extensions = listOf("go"),
            keywords = setOf(
                "package", "import", "func", "var", "const", "type", "struct", "interface",
                "map", "chan", "go", "defer", "return", "if", "else", "for", "range", "switch",
                "case", "default", "break", "continue", "select", "true", "false", "nil"
            ),
            types = setOf("string", "int", "int64", "float64", "bool", "byte", "error", "fmt"),
            starterSnippet = """package main

import "fmt"

func main() {
    fmt.Println("Halo dari Golang!")
}"""
        ),
        CodeLanguage(
            id = "rust",
            displayName = "Rust",
            shortBadge = "RS",
            badgeColor = Color(0xFFDEA584),
            category = LanguageCategory.SYSTEMS,
            extensions = listOf("rs"),
            keywords = setOf(
                "fn", "let", "mut", "const", "static", "struct", "enum", "impl", "trait",
                "pub", "mod", "use", "crate", "match", "if", "else", "loop", "while", "for",
                "in", "return", "async", "await", "move", "true", "false", "Some", "None", "Ok", "Err"
            ),
            types = setOf("String", "str", "i32", "i64", "u32", "usize", "f64", "bool", "Vec", "Option", "Result"),
            starterSnippet = """fn main() {
    let bahasa = "Rust";
    println!("Halo, {}!", bahasa);
}"""
        ),
        CodeLanguage(
            id = "c",
            displayName = "C",
            shortBadge = "C",
            badgeColor = Color(0xFF555555),
            category = LanguageCategory.SYSTEMS,
            extensions = listOf("c", "h"),
            keywords = setOf(
                "if", "else", "for", "while", "do", "switch", "case", "default", "break",
                "continue", "return", "struct", "union", "enum", "typedef", "const", "static",
                "extern", "sizeof", "NULL"
            ),
            types = setOf("int", "long", "short", "char", "float", "double", "void", "size_t", "printf"),
            starterSnippet = """#include <stdio.h>

int main(void) {
    printf("Halo dari C!\n");
    return 0;
}"""
        ),
        CodeLanguage(
            id = "cpp",
            displayName = "C++",
            shortBadge = "C++",
            badgeColor = Color(0xFF00599C),
            category = LanguageCategory.SYSTEMS,
            extensions = listOf("cpp", "cc", "cxx", "hpp", "hh"),
            keywords = setOf(
                "class", "struct", "namespace", "using", "template", "typename", "public",
                "private", "protected", "virtual", "override", "const", "constexpr", "auto",
                "if", "else", "for", "while", "switch", "case", "return", "new", "delete",
                "try", "catch", "throw", "true", "false", "nullptr"
            ),
            types = setOf("int", "double", "bool", "void", "std", "string", "vector", "map", "cout", "endl"),
            starterSnippet = """#include <iostream>
#include <string>

int main() {
    std::string pesan = "Halo dari C++!";
    std::cout << pesan << std::endl;
    return 0;
}"""
        ),
        CodeLanguage(
            id = "csharp",
            displayName = "C#",
            shortBadge = "C#",
            badgeColor = Color(0xFF68217A),
            category = LanguageCategory.SYSTEMS,
            extensions = listOf("cs"),
            keywords = setOf(
                "using", "namespace", "class", "record", "struct", "interface", "enum", "public",
                "private", "protected", "internal", "static", "async", "await", "var", "return",
                "if", "else", "foreach", "for", "while", "switch", "case", "new", "true", "false", "null"
            ),
            types = setOf("string", "int", "bool", "double", "void", "Task", "List", "Console"),
            starterSnippet = """using System;

Console.WriteLine("Halo dari C# .NET!");"""
        ),
        CodeLanguage(
            id = "swift",
            displayName = "Swift",
            shortBadge = "SWIFT",
            badgeColor = Color(0xFFF05138),
            category = LanguageCategory.MOBILE_JVM,
            extensions = listOf("swift"),
            keywords = setOf(
                "import", "func", "let", "var", "struct", "class", "enum", "protocol", "extension",
                "if", "else", "guard", "switch", "case", "for", "in", "while", "return", "async",
                "await", "throws", "try", "catch", "true", "false", "nil"
            ),
            types = setOf("String", "Int", "Double", "Bool", "Array", "Dictionary", "View", "Text"),
            starterSnippet = """import Foundation

func sapa(nama: String) -> String {
    return "Halo, \(nama)!"
}

print(sapa(nama: "Swift"))"""
        ),
        CodeLanguage(
            id = "sql",
            displayName = "SQL",
            shortBadge = "SQL",
            badgeColor = Color(0xFF0EA5E9),
            category = LanguageCategory.DATA_CONFIG,
            extensions = listOf("sql"),
            keywords = setOf(
                "SELECT", "FROM", "WHERE", "INSERT", "INTO", "VALUES", "UPDATE", "SET", "DELETE",
                "CREATE", "TABLE", "ALTER", "DROP", "JOIN", "INNER", "LEFT", "RIGHT", "ON", "GROUP",
                "BY", "ORDER", "ASC", "DESC", "HAVING", "LIMIT", "AS", "AND", "OR", "NOT", "NULL",
                "PRIMARY", "KEY", "AUTOINCREMENT", "select", "from", "where", "insert", "update", "delete",
                "create", "table", "join", "on", "order", "by", "limit", "as", "and", "or"
            ),
            types = setOf("INTEGER", "TEXT", "VARCHAR", "BOOLEAN", "TIMESTAMP", "REAL", "COUNT", "SUM", "AVG"),
            singleLineComment = "--",
            starterSnippet = """CREATE TABLE pengguna (
  id INTEGER PRIMARY KEY,
  nama TEXT NOT NULL,
  email TEXT UNIQUE NOT NULL
);

SELECT id, nama FROM pengguna ORDER BY id DESC LIMIT 10;"""
        ),
        CodeLanguage(
            id = "bash",
            displayName = "Bash / Shell",
            shortBadge = "SH",
            badgeColor = Color(0xFF4EAA25),
            category = LanguageCategory.SCRIPTING,
            extensions = listOf("sh", "bash", "zsh"),
            keywords = setOf(
                "if", "then", "else", "elif", "fi", "for", "in", "do", "done", "while",
                "case", "esac", "function", "export", "local", "return", "exit", "echo", "cd", "ls", "grep", "curl"
            ),
            singleLineComment = "#",
            blockCommentStart = null,
            blockCommentEnd = null,
            starterSnippet = """#!/usr/bin/env bash
set -euo pipefail

NAMA="CodeForge"
echo "Menjalankan skrip di ${'$'}NAMA..."
"""
        ),
        CodeLanguage(
            id = "powershell",
            displayName = "PowerShell",
            shortBadge = "PS1",
            badgeColor = Color(0xFF2671BE),
            category = LanguageCategory.SCRIPTING,
            extensions = listOf("ps1", "psm1"),
            keywords = setOf("function", "param", "if", "else", "foreach", "return", "Write-Host", "Get-Item"),
            singleLineComment = "#",
            blockCommentStart = "<#",
            blockCommentEnd = "#>"
        ),
        CodeLanguage(
            id = "lua",
            displayName = "Lua",
            shortBadge = "LUA",
            badgeColor = Color(0xFF000080),
            category = LanguageCategory.SCRIPTING,
            extensions = listOf("lua"),
            keywords = setOf("local", "function", "end", "if", "then", "elseif", "else", "for", "in", "do", "while", "repeat", "until", "return", "true", "false", "nil"),
            singleLineComment = "--",
            blockCommentStart = "--[[",
            blockCommentEnd = "]]"
        ),
        CodeLanguage(
            id = "r",
            displayName = "R",
            shortBadge = "R",
            badgeColor = Color(0xFF276DC3),
            category = LanguageCategory.SCRIPTING,
            extensions = listOf("r", "rmd"),
            keywords = setOf("function", "if", "else", "for", "in", "while", "return", "TRUE", "FALSE", "NULL", "library"),
            singleLineComment = "#",
            blockCommentStart = null,
            blockCommentEnd = null
        ),
        CodeLanguage(
            id = "yaml",
            displayName = "YAML",
            shortBadge = "YML",
            badgeColor = Color(0xFFCB171E),
            category = LanguageCategory.DATA_CONFIG,
            extensions = listOf("yaml", "yml"),
            keywords = setOf("true", "false", "null", "yes", "no"),
            singleLineComment = "#",
            blockCommentStart = null,
            blockCommentEnd = null,
            starterSnippet = """name: codeforge-ci
on: [push]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4"""
        ),
        CodeLanguage(
            id = "toml",
            displayName = "TOML",
            shortBadge = "TOML",
            badgeColor = Color(0xFF9C4121),
            category = LanguageCategory.DATA_CONFIG,
            extensions = listOf("toml"),
            keywords = setOf("true", "false"),
            singleLineComment = "#",
            blockCommentStart = null,
            blockCommentEnd = null
        ),
        CodeLanguage(
            id = "graphql",
            displayName = "GraphQL",
            shortBadge = "GQL",
            badgeColor = Color(0xFFE10098),
            category = LanguageCategory.DATA_CONFIG,
            extensions = listOf("graphql", "gql"),
            keywords = setOf("query", "mutation", "subscription", "type", "input", "enum", "interface", "fragment", "on"),
            types = setOf("String", "Int", "Float", "Boolean", "ID"),
            singleLineComment = "#",
            blockCommentStart = null,
            blockCommentEnd = null
        ),
        CodeLanguage(
            id = "dockerfile",
            displayName = "Dockerfile",
            shortBadge = "DCK",
            badgeColor = Color(0xFF2496ED),
            category = LanguageCategory.DATA_CONFIG,
            extensions = listOf("dockerfile"),
            keywords = setOf("FROM", "WORKDIR", "COPY", "ADD", "RUN", "ENV", "EXPOSE", "CMD", "ENTRYPOINT", "ARG", "USER"),
            singleLineComment = "#",
            blockCommentStart = null,
            blockCommentEnd = null
        ),
        CodeLanguage(
            id = "ini",
            displayName = "Env / INI / Conf",
            shortBadge = "ENV",
            badgeColor = Color(0xFF64748B),
            category = LanguageCategory.DATA_CONFIG,
            extensions = listOf("env", "ini", "conf", "properties", "gitignore"),
            singleLineComment = "#",
            blockCommentStart = null,
            blockCommentEnd = null
        ),
        CodeLanguage(
            id = "plaintext",
            displayName = "Teks / Custom",
            shortBadge = "TXT",
            badgeColor = Color(0xFF94A3B8),
            category = LanguageCategory.DATA_CONFIG,
            extensions = listOf("txt", "log"),
            singleLineComment = "//"
        )
    )

    fun detectFromFileName(fileName: String): CodeLanguage {
        val lower = fileName.lowercase().trim()
        if (lower == "dockerfile" || lower.startsWith("dockerfile.")) {
            return byId("dockerfile")
        }
        if (lower == "makefile" || lower.endsWith(".mk")) {
            return byId("bash").copy(id = "makefile", displayName = "Makefile", shortBadge = "MK")
        }
        if (lower.startsWith(".env")) {
            return byId("ini")
        }
        val ext = lower.substringAfterLast('.', "")
        if (ext.isNotEmpty()) {
            languages.firstOrNull { ext in it.extensions }?.let { return it }
        }
        // Generic fallback still supports basic syntax coloring for any custom extension
        return if (ext.isNotEmpty()) {
            byId("plaintext").copy(
                id = "custom_$ext",
                displayName = ext.uppercase(),
                shortBadge = ext.take(4).uppercase(),
                keywords = defaultUniversalKeywords,
                singleLineComment = "//",
                blockCommentStart = "/*",
                blockCommentEnd = "*/"
            )
        } else {
            byId("plaintext")
        }
    }

    fun byId(id: String): CodeLanguage {
        languages.firstOrNull { it.id == id }?.let { return it }
        if (id.startsWith("custom_")) {
            val ext = id.removePrefix("custom_")
            return languages.last().copy(
                id = id,
                displayName = ext.uppercase(),
                shortBadge = ext.take(4).uppercase(),
                keywords = defaultUniversalKeywords,
                singleLineComment = "//",
                blockCommentStart = "/*",
                blockCommentEnd = "*/"
            )
        }
        return languages.last()
    }

    private val defaultUniversalKeywords = setOf(
        "if", "else", "for", "while", "return", "function", "def", "class",
        "import", "export", "const", "let", "var", "true", "false", "null"
    )
}
