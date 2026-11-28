package com.example.preview

import com.example.domain.LanguageRegistry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

class LocalPreviewServer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var serverSocket: ServerSocket? = null

    @Volatile
    private var workspaceDir: File? = null

    @Volatile
    private var activeFilePath: String = "index.html"

    private val _port = MutableStateFlow(0)
    val port: StateFlow<Int> = _port.asStateFlow()

    private val _baseUrl = MutableStateFlow<String?>(null)
    val baseUrl: StateFlow<String?> = _baseUrl.asStateFlow()

    fun updateTarget(projectDir: File, activeRelativePath: String) {
        workspaceDir = projectDir
        activeFilePath = activeRelativePath
    }

    fun start() {
        if (serverSocket != null && serverSocket?.isClosed == false) return
        scope.launch {
            val socket = bindAvailableSocket() ?: return@launch
            serverSocket = socket
            _port.value = socket.localPort
            _baseUrl.value = "http://127.0.0.1:${socket.localPort}"

            while (!socket.isClosed) {
                try {
                    val client = socket.accept()
                    launch { handleClient(client) }
                } catch (_: Exception) {
                    if (socket.isClosed) break
                }
            }
        }
    }

    fun stop() {
        try {
            serverSocket?.close()
        } catch (_: Exception) {
        } finally {
            serverSocket = null
            _port.value = 0
            _baseUrl.value = null
        }
    }

    fun buildPreviewUrl(fileRelativePath: String? = null): String? {
        val base = _baseUrl.value ?: return null
        val target = (fileRelativePath ?: activeFilePath).trimStart('/')
        if (target.isEmpty()) return "$base/"
        val ext = target.substringAfterLast('.', "").lowercase()
        return if (ext == "html" || ext == "htm") {
            "$base/$target"
        } else {
            val encoded = java.net.URLEncoder.encode(target, "UTF-8")
            "$base/__preview__?file=$encoded"
        }
    }

    private fun bindAvailableSocket(): ServerSocket? {
        val localhost = InetAddress.getByName("127.0.0.1")
        for (candidate in 8080..8099) {
            try {
                return ServerSocket(candidate, 50, localhost)
            } catch (_: Exception) {
            }
        }
        return try {
            ServerSocket(0, 50, localhost)
        } catch (_: Exception) {
            null
        }
    }

    private fun handleClient(client: Socket) {
        client.use { socket ->
            socket.soTimeout = 5000
            val reader = BufferedInputStream(socket.getInputStream()).bufferedReader(StandardCharsets.UTF_8)
            val requestLine = reader.readLine() ?: return
            // Consume headers
            while (true) {
                val line = reader.readLine() ?: break
                if (line.isEmpty()) break
            }

            val parts = requestLine.split(" ")
            val rawTarget = parts.getOrNull(1) ?: "/"
            val pathPart = rawTarget.substringBefore('?')
            val queryPart = rawTarget.substringAfter('?', "")

            val dir = workspaceDir
            if (dir == null || !dir.exists()) {
                writeResponse(socket, 404, "text/html; charset=utf-8", "<h2>Workspace belum siap</h2>".toByteArray())
                return
            }

            if (pathPart == "/__preview__") {
                val fileParam = parseQueryParam(queryPart, "file") ?: activeFilePath
                serveSmartPreview(socket, dir, fileParam)
                return
            }

            val cleanRel = URLDecoder.decode(pathPart.trimStart('/'), "UTF-8")
            val requestedFile = if (cleanRel.isEmpty()) {
                val indexFile = File(dir, "index.html")
                if (indexFile.exists()) indexFile else null
            } else {
                val candidate = File(dir, cleanRel).canonicalFile
                if (candidate.path.startsWith(dir.canonicalPath) && candidate.isFile) candidate else null
            }

            if (requestedFile != null) {
                val mime = mimeTypeFor(requestedFile.name)
                writeResponse(socket, 200, mime, requestedFile.readBytes())
            } else if (cleanRel.isEmpty()) {
                serveSmartPreview(socket, dir, activeFilePath)
            } else {
                val notFound = "<h1>404 - File tidak ditemukan</h1><p>$cleanRel</p>".toByteArray()
                writeResponse(socket, 404, "text/html; charset=utf-8", notFound)
            }
        }
    }

    private fun serveSmartPreview(socket: Socket, dir: File, relativePath: String) {
        val safeFile = File(dir, relativePath).canonicalFile
        if (!safeFile.path.startsWith(dir.canonicalPath) || !safeFile.isFile) {
            val html = wrapHtmlPage("Pratinjau", "<p>Pilih file di editor untuk melihat pratinjau.</p>")
            writeResponse(socket, 200, "text/html; charset=utf-8", html.toByteArray())
            return
        }

        val content = safeFile.readText(StandardCharsets.UTF_8)
        val ext = safeFile.name.substringAfterLast('.', "").lowercase()
        val html = when (ext) {
            "html", "htm" -> content
            "css" -> buildCssPlaygroundHtml(safeFile.name, content)
            "js", "mjs", "cjs" -> buildJsRunnerHtml(safeFile.name, content)
            "ts", "mts" -> buildJsRunnerHtml(safeFile.name, stripBasicTypeScript(content))
            "svg" -> buildSvgViewerHtml(safeFile.name, content)
            "md", "markdown" -> buildMarkdownViewerHtml(safeFile.name, content)
            "json" -> buildJsonViewerHtml(safeFile.name, content)
            else -> buildSourceCodeBrowserView(safeFile.name, content)
        }
        writeResponse(socket, 200, "text/html; charset=utf-8", html.toByteArray(StandardCharsets.UTF_8))
    }

    private fun buildCssPlaygroundHtml(fileName: String, css: String): String {
        return """<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>CSS Preview — $fileName</title>
  <style>$css</style>
</head>
<body>
  <main class="container shell" style="max-width:720px;margin:24px auto;padding:16px;">
    <header class="hero">
      <span class="pill">CSS Playground</span>
      <h1>Pratinjau Stylesheet: $fileName</h1>
      <p>Elemen di bawah ini menggunakan aturan CSS langsung dari file Anda.</p>
    </header>
    <section class="grid" style="margin-top:16px;">
      <article class="card glass-card">
        <h2>Komponen Kartu</h2>
        <p>Teks paragraf untuk menguji tipografi, warna, dan jarak antar elemen.</p>
        <div class="actions">
          <button class="btn primary" type="button">Tombol Utama</button>
          <button class="btn secondary" type="button">Sekunder</button>
        </div>
      </article>
    </section>
  </main>
</body>
</html>"""
    }

    private fun buildJsRunnerHtml(fileName: String, jsCode: String): String {
        val escaped = jsCode.replace("</script>", "<\\/script>")
        return """<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>JS Browser Runner — $fileName</title>
  <style>
    body { margin:0; font-family: system-ui, sans-serif; background:#0b1120; color:#e2e8f0; padding:20px; }
    .box { max-width:760px; margin:0 auto; background:#111827; border:1px solid #1e293b; border-radius:16px; padding:20px; }
    h2 { margin:0 0 8px; font-size:18px; color:#38bdf8; }
    .meta { font-size:13px; color:#94a3b8; margin-bottom:14px; }
    #app { padding:12px; background:#0f172a; border-radius:10px; border:1px dashed #334155; margin-bottom:14px; min-height:42px; }
    #logs { font-family: monospace; font-size:13px; background:#020617; padding:12px; border-radius:10px; max-height:360px; overflow:auto; white-space:pre-wrap; }
    .log-err { color:#fb7185; }
    .log-warn { color:#fbbf24; }
    .log-info { color:#38bdf8; }
  </style>
</head>
<body>
  <div class="box">
    <h2>Browser JS Runner — ${escapeHtml(fileName)}</h2>
    <div class="meta">Output DOM (#app) & Konsol Eksekusi Langsung</div>
    <div id="app"></div>
    <div id="logs"></div>
  </div>
  <script>
    (function(){
      const logsEl = document.getElementById('logs');
      function appendLog(type, args) {
        const line = document.createElement('div');
        line.className = 'log-' + type;
        const msg = Array.from(args).map(a => typeof a === 'object' ? JSON.stringify(a, null, 2) : String(a)).join(' ');
        line.textContent = '[' + type.toUpperCase() + '] ' + msg;
        logsEl.appendChild(line);
      }
      const origLog = console.log, origWarn = console.warn, origErr = console.error, origInfo = console.info;
      console.log = function(){ appendLog('log', arguments); origLog.apply(console, arguments); };
      console.warn = function(){ appendLog('warn', arguments); origWarn.apply(console, arguments); };
      console.error = function(){ appendLog('err', arguments); origErr.apply(console, arguments); };
      console.info = function(){ appendLog('info', arguments); origInfo.apply(console, arguments); };
      window.onerror = function(msg, src, line) { appendLog('err', [msg + ' (baris ' + line + ')']); };
    })();
  </script>
  <script>
    try {
$escaped
    } catch (e) {
      console.error(e.stack || e.message);
    }
  </script>
</body>
</html>"""
    }

    private fun buildSvgViewerHtml(fileName: String, svgContent: String): String {
        return """<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>SVG Preview — ${escapeHtml(fileName)}</title>
  <style>
    body { margin:0; min-height:100vh; display:flex; flex-direction:column; align-items:center; justify-content:center;
           background-color:#0f172a; background-image:radial-gradient(#334155 1px, transparent 1px); background-size:20px 20px; color:#f8fafc; font-family:sans-serif; padding:24px; }
    .frame { background:rgba(15,23,42,.85); border:1px solid #334155; border-radius:16px; padding:24px; max-width:95vw; overflow:auto; }
    .cap { margin-top:12px; font-size:13px; color:#94a3b8; }
  </style>
</head>
<body>
  <div class="frame">$svgContent</div>
  <div class="cap">${escapeHtml(fileName)}</div>
</body>
</html>"""
    }

    private fun buildMarkdownViewerHtml(fileName: String, markdown: String): String {
        val escapedMd = markdown
            .replace("\\", "\\\\")
            .replace("`", "\\`")
            .replace("$", "\\$")
        return """<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>${escapeHtml(fileName)}</title>
  <style>
    body { margin:0; font-family:system-ui,-apple-system,sans-serif; background:#0f172a; color:#e2e8f0; padding:24px 16px; line-height:1.65; }
    main { max-width:740px; margin:0 auto; background:#111827; border:1px solid #1e293b; border-radius:16px; padding:24px; }
    h1,h2,h3 { color:#f8fafc; margin-top:1.2em; }
    h1 { border-bottom:1px solid #1e293b; padding-bottom:8px; }
    code { background:#1e293b; color:#38bdf8; padding:2px 6px; border-radius:6px; font-family:monospace; }
    pre { background:#020617; padding:14px; border-radius:12px; overflow:auto; border:1px solid #1e293b; }
    pre code { background:none; padding:0; color:#a5f3fc; }
    blockquote { border-left:3px solid #38bdf8; margin:12px 0; padding:4px 14px; color:#94a3b8; }
    ul { padding-left:20px; }
  </style>
</head>
<body>
  <main id="mdOut"></main>
  <script>
    const raw = `$escapedMd`;
    function renderMd(src) {
      let html = src
        .replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;')
        .replace(/```(\w*)\n([\s\S]*?)```/g, (_, lang, code) => '<pre><code>' + code + '</code></pre>')
        .replace(/^### (.*${'$'})/gm, '<h3>${'$'}1</h3>')
        .replace(/^## (.*${'$'})/gm, '<h2>${'$'}1</h2>')
        .replace(/^# (.*${'$'})/gm, '<h1>${'$'}1</h1>')
        .replace(/^> (.*${'$'})/gm, '<blockquote>${'$'}1</blockquote>')
        .replace(/\*\*(.*?)\*\*/g, '<strong>${'$'}1</strong>')
        .replace(/\*(.*?)\*/g, '<em>${'$'}1</em>')
        .replace(/`([^`]+)`/g, '<code>${'$'}1</code>')
        .replace(/^- (.*${'$'})/gm, '<li>${'$'}1</li>')
        .replace(/(<li>.*<\/li>)/gs, '<ul>${'$'}1</ul>')
        .replace(/\n\n/g, '<br/><br/>');
      return html;
    }
    document.getElementById('mdOut').innerHTML = renderMd(raw);
  </script>
</body>
</html>"""
    }

    private fun buildJsonViewerHtml(fileName: String, jsonText: String): String {
        return """<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>JSON Inspector — ${escapeHtml(fileName)}</title>
  <style>
    body { margin:0; font-family:monospace; background:#0b1120; color:#e2e8f0; padding:20px; }
    .card { max-width:820px; margin:0 auto; background:#111827; border:1px solid #1e293b; border-radius:16px; padding:20px; }
    .status { font-family:sans-serif; font-size:13px; margin-bottom:12px; padding:8px 12px; border-radius:8px; }
    .ok { background:#064e3b; color:#6ee7b7; }
    .err { background:#4c0519; color:#fda4af; }
    pre { margin:0; white-space:pre-wrap; word-break:break-word; font-size:13px; line-height:1.55; }
  </style>
</head>
<body>
  <div class="card">
    <div id="status" class="status">Memeriksa JSON...</div>
    <pre id="out">${escapeHtml(jsonText)}</pre>
  </div>
  <script>
    try {
      const parsed = JSON.parse(document.getElementById('out').textContent);
      document.getElementById('out').textContent = JSON.stringify(parsed, null, 2);
      const st = document.getElementById('status');
      st.textContent = 'JSON Valid — ${escapeHtml(fileName)}';
      st.className = 'status ok';
    } catch (e) {
      const st = document.getElementById('status');
      st.textContent = 'Error JSON: ' + e.message;
      st.className = 'status err';
    }
  </script>
</body>
</html>"""
    }

    private fun buildSourceCodeBrowserView(fileName: String, content: String): String {
        val lang = LanguageRegistry.detectFromFileName(fileName)
        return """<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>${escapeHtml(fileName)} — CodeForge</title>
  <style>
    body { margin:0; font-family:system-ui,sans-serif; background:#0b1120; color:#e2e8f0; padding:20px; }
    .card { max-width:860px; margin:0 auto; background:#111827; border:1px solid #1e293b; border-radius:16px; overflow:hidden; }
    .hdr { display:flex; justify-content:space-between; align-items:center; padding:14px 18px; background:#1e293b; }
    .badge { background:#38bdf8; color:#082f49; font-weight:700; font-size:12px; padding:3px 10px; border-radius:999px; }
    pre { margin:0; padding:18px; overflow:auto; font-family:monospace; font-size:13px; line-height:1.6; color:#cbd5e1; }
  </style>
</head>
<body>
  <div class="card">
    <div class="hdr">
      <strong>${escapeHtml(fileName)}</strong>
      <span class="badge">${escapeHtml(lang.displayName)}</span>
    </div>
    <pre>${escapeHtml(content)}</pre>
  </div>
</body>
</html>"""
    }

    private fun stripBasicTypeScript(ts: String): String {
        return ts
            .replace(Regex("interface\\s+\\w+\\s*\\{[^}]*\\}"), "")
            .replace(Regex(":\\s*(string|number|boolean|void|any|unknown)\\b"), "")
    }

    private fun wrapHtmlPage(title: String, bodyHtml: String): String =
        "<!DOCTYPE html><html><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'><title>$title</title></head><body>$bodyHtml</body></html>"

    private fun escapeHtml(text: String): String =
        text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    private fun parseQueryParam(query: String, key: String): String? {
        return query.split('&').firstOrNull { it.startsWith("$key=") }
            ?.substringAfter('=')
            ?.let { URLDecoder.decode(it, "UTF-8") }
    }

    private fun mimeTypeFor(name: String): String {
        return when (name.substringAfterLast('.', "").lowercase()) {
            "html", "htm" -> "text/html; charset=utf-8"
            "css" -> "text/css; charset=utf-8"
            "js", "mjs", "cjs" -> "application/javascript; charset=utf-8"
            "json" -> "application/json; charset=utf-8"
            "svg" -> "image/svg+xml"
            "png" -> "image/png"
            "jpg", "jpeg" -> "image/jpeg"
            "webp" -> "image/webp"
            "xml" -> "application/xml; charset=utf-8"
            "md", "txt" -> "text/plain; charset=utf-8"
            else -> "text/plain; charset=utf-8"
        }
    }

    private fun writeResponse(socket: Socket, code: Int, contentType: String, body: ByteArray) {
        val statusText = if (code == 200) "OK" else "Not Found"
        val headers = buildString {
            append("HTTP/1.1 $code $statusText\r\n")
            append("Content-Type: $contentType\r\n")
            append("Content-Length: ${body.size}\r\n")
            append("Cache-Control: no-store, no-cache, must-revalidate\r\n")
            append("Access-Control-Allow-Origin: *\r\n")
            append("Connection: close\r\n\r\n")
        }
        val out = BufferedOutputStream(socket.getOutputStream())
        out.write(headers.toByteArray(StandardCharsets.US_ASCII))
        out.write(body)
        out.flush()
    }
}
