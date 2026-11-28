const LANGUAGES = [
  { id: "html", name: "HTML5", badge: "HTML", exts: ["html", "htm"], comment: null },
  { id: "css", name: "CSS3", badge: "CSS", exts: ["css"], comment: null },
  { id: "scss", name: "SCSS", badge: "SCSS", exts: ["scss", "sass"], comment: "//" },
  { id: "javascript", name: "JavaScript", badge: "JS", exts: ["js", "mjs"], comment: "//" },
  { id: "typescript", name: "TypeScript", badge: "TS", exts: ["ts", "mts"], comment: "//" },
  { id: "jsx", name: "React JSX", badge: "JSX", exts: ["jsx"], comment: "//" },
  { id: "tsx", name: "React TSX", badge: "TSX", exts: ["tsx"], comment: "//" },
  { id: "vue", name: "Vue SFC", badge: "VUE", exts: ["vue"], comment: "//" },
  { id: "svelte", name: "Svelte", badge: "SVL", exts: ["svelte"], comment: "//" },
  { id: "json", name: "JSON", badge: "JSON", exts: ["json"], comment: null },
  { id: "xml", name: "XML", badge: "XML", exts: ["xml"], comment: null },
  { id: "svg", name: "SVG", badge: "SVG", exts: ["svg"], comment: null },
  { id: "markdown", name: "Markdown", badge: "MD", exts: ["md"], comment: null },
  { id: "kotlin", name: "Kotlin", badge: "KT", exts: ["kt", "kts"], comment: "//" },
  { id: "java", name: "Java", badge: "JAVA", exts: ["java"], comment: "//" },
  { id: "dart", name: "Dart / Flutter", badge: "DART", exts: ["dart"], comment: "//" },
  { id: "python", name: "Python", badge: "PY", exts: ["py"], comment: "#" },
  { id: "php", name: "PHP", badge: "PHP", exts: ["php"], comment: "//" },
  { id: "ruby", name: "Ruby", badge: "RB", exts: ["rb"], comment: "#" },
  { id: "go", name: "Go", badge: "GO", exts: ["go"], comment: "//" },
  { id: "rust", name: "Rust", badge: "RS", exts: ["rs"], comment: "//" },
  { id: "c", name: "C", badge: "C", exts: ["c", "h"], comment: "//" },
  { id: "cpp", name: "C++", badge: "C++", exts: ["cpp", "hpp"], comment: "//" },
  { id: "csharp", name: "C#", badge: "C#", exts: ["cs"], comment: "//" },
  { id: "swift", name: "Swift", badge: "SWF", exts: ["swift"], comment: "//" },
  { id: "sql", name: "SQL", badge: "SQL", exts: ["sql"], comment: "--" },
  { id: "bash", name: "Bash / Shell", badge: "SH", exts: ["sh", "bash"], comment: "#" },
  { id: "powershell", name: "PowerShell", badge: "PS1", exts: ["ps1"], comment: "#" },
  { id: "lua", name: "Lua", badge: "LUA", exts: ["lua"], comment: "--" },
  { id: "r", name: "R", badge: "R", exts: ["r"], comment: "#" },
  { id: "yaml", name: "YAML", badge: "YML", exts: ["yaml", "yml"], comment: "#" },
  { id: "toml", name: "TOML", badge: "TOML", exts: ["toml"], comment: "#" },
  { id: "graphql", name: "GraphQL", badge: "GQL", exts: ["graphql", "gql"], comment: "#" },
  { id: "scala", name: "Scala", badge: "SCL", exts: ["scala"], comment: "//" },
  { id: "groovy", name: "Groovy", badge: "GRV", exts: ["groovy", "gradle"], comment: "//" },
  { id: "dockerfile", name: "Dockerfile", badge: "DCK", exts: ["dockerfile"], comment: "#" }
];

const DEFAULT_PROJECTS = [
  {
    id: "proj_web",
    name: "CodeForge Studio",
    files: [
      {
        name: "index.html",
        content: `<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>CodeForge Web Preview</title>
  <link rel="stylesheet" href="styles.css" />
</head>
<body>
  <main class="card">
    <h1>Halo CodeForge!</h1>
    <p>Edit kode HTML, CSS, atau JavaScript lalu lihat hasilnya langsung.</p>
    <button id="btn">Klik: 0</button>
  </main>
  <script src="app.js"></script>
</body>
</html>`
      },
      {
        name: "styles.css",
        content: `body {
  margin: 0; min-height: 100vh; display: grid; place-items: center;
  background: #0b1120; color: #f8fafc; font-family: system-ui, sans-serif;
}
.card {
  background: #111827; border: 1px solid #1e293b; border-radius: 18px;
  padding: 28px; max-width: 420px; text-align: center;
}
button {
  margin-top: 12px; border: none; border-radius: 10px; padding: 10px 18px;
  background: #38bdf8; color: #082f49; font-weight: 700; cursor: pointer;
}`
      },
      {
        name: "app.js",
        content: `let n = 0;
const btn = document.getElementById("btn");
btn?.addEventListener("click", () => {
  n++;
  btn.textContent = "Klik: " + n;
  console.log("Tombol diklik:", n);
});`
      }
    ]
  }
];

const STORAGE_KEY = "codeforge_web_workspace_v1";
let state = loadState();
let undoStack = [];
let redoStack = [];
let consoleLogs = [];

function loadState() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) return JSON.parse(raw);
  } catch {}
  return {
    theme: "tokyo_night",
    projects: structuredClone(DEFAULT_PROJECTS),
    activeProjectId: DEFAULT_PROJECTS[0].id,
    activeFileName: "index.html"
  };
}

function saveState() {
  try { localStorage.setItem(STORAGE_KEY, JSON.stringify(state)); } catch {}
}

function detectLang(fileName) {
  const lower = fileName.toLowerCase();
  if (lower === "dockerfile") return LANGUAGES.find(l => l.id === "dockerfile");
  const ext = lower.split(".").pop();
  return LANGUAGES.find(l => l.exts.includes(ext)) || { id: "txt", name: ext.toUpperCase(), badge: ext.slice(0,4).toUpperCase(), comment: "//" };
}

function activeProject() {
  return state.projects.find(p => p.id === state.activeProjectId) || state.projects[0];
}

function activeFile() {
  const proj = activeProject();
  return proj.files.find(f => f.name === state.activeFileName) || proj.files[0];
}

const codeInput = document.getElementById("codeInput");
const highlightLayer = document.getElementById("highlightLayer");
const lineGutter = document.getElementById("lineGutter");
const previewFrame = document.getElementById("previewFrame");

function escapeHtml(s) {
  return s.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
}

function highlightCode(text, lang) {
  let out = escapeHtml(text);
  out = out.replace(/(\/\/.*?$|#.*?$|--.*?$)/gm, '<span class="tok-cmt">$1</span>');
  out = out.replace(/("(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*')/g, '<span class="tok-str">$1</span>');
  out = out.replace(/\b(\d+(?:\.\d+)?)\b/g, '<span class="tok-num">$1</span>');
  out = out.replace(/\b(const|let|var|function|return|if|else|for|while|import|export|from|class|def|fun|val|var|public|private|async|await|try|catch|SELECT|FROM|WHERE)\b/g, '<span class="tok-kw">$1</span>');
  if (lang.id === "html" || lang.id === "xml" || lang.id === "svg") {
    out = out.replace(/(&lt;\/?)([a-zA-Z0-9-]+)/g, '$1<span class="tok-tag">$2</span>');
  }
  return out + "\n";
}

function renderAll() {
  document.body.setAttribute("data-theme", state.theme || "tokyo_night");
  const proj = activeProject();
  const file = activeFile();
  const lang = detectLang(file.name);

  document.getElementById("activeProjectName").textContent = proj.name;
  document.getElementById("activeFileName").textContent = file.name;
  document.getElementById("langBadge").textContent = lang.name;

  // Project select
  const projSel = document.getElementById("projectSelect");
  projSel.innerHTML = state.projects.map(p => `<option value="${p.id}" ${p.id === proj.id ? "selected" : ""}>${escapeHtml(p.name)}</option>`).join("");

  // File list & tabs
  const fileList = document.getElementById("fileList");
  const tabStrip = document.getElementById("tabStrip");
  fileList.innerHTML = "";
  tabStrip.innerHTML = "";

  proj.files.forEach(f => {
    const fLang = detectLang(f.name);
    const li = document.createElement("li");
    li.className = "file-item" + (f.name === file.name ? " active" : "");
    li.innerHTML = `<span class="file-badge">${fLang.badge}</span><span>${escapeHtml(f.name)}</span>`;
    if (proj.files.length > 1) {
      const del = document.createElement("button");
      del.className = "del-file";
      del.textContent = "✕";
      del.onclick = (e) => {
        e.stopPropagation();
        proj.files = proj.files.filter(x => x.name !== f.name);
        if (state.activeFileName === f.name) state.activeFileName = proj.files[0].name;
        saveState();
        renderAll();
      };
      li.appendChild(del);
    }
    li.onclick = () => {
      state.activeFileName = f.name;
      saveState();
      renderAll();
      document.getElementById("explorerDrawer").classList.remove("open");
    };
    fileList.appendChild(li);

    const tab = document.createElement("button");
    tab.className = "code-tab" + (f.name === file.name ? " active" : "");
    tab.textContent = f.name;
    tab.onclick = () => {
      state.activeFileName = f.name;
      saveState();
      renderAll();
    };
    tabStrip.appendChild(tab);
  });

  codeInput.value = file.content;
  updateEditorVisuals();
}

function updateEditorVisuals() {
  const file = activeFile();
  const lang = detectLang(file.name);
  const text = codeInput.value;
  highlightLayer.innerHTML = highlightCode(text, lang);
  const lines = text.split("\n").length;
  lineGutter.textContent = Array.from({ length: lines }, (_, i) => i + 1).join("\n");
  const pos = codeInput.selectionStart || 0;
  const before = text.slice(0, pos).split("\n");
  document.getElementById("cursorStatus").textContent = `Ln ${before.length}, Col ${before[before.length - 1].length + 1} • ${text.length} kar`;
}

codeInput.addEventListener("input", () => {
  const file = activeFile();
  undoStack.push(file.content);
  if (undoStack.length > 50) undoStack.shift();
  redoStack = [];
  file.content = codeInput.value;
  saveState();
  updateEditorVisuals();
});

codeInput.addEventListener("scroll", () => {
  highlightLayer.scrollTop = codeInput.scrollTop;
  highlightLayer.scrollLeft = codeInput.scrollLeft;
  lineGutter.scrollTop = codeInput.scrollTop;
});

codeInput.addEventListener("click", updateEditorVisuals);
codeInput.addEventListener("keyup", updateEditorVisuals);

function buildPreviewDocument() {
  const proj = activeProject();
  const file = activeFile();
  const ext = file.name.split(".").pop().toLowerCase();
  const consoleBridge = `<script>
    (function(){
      const send = (lvl, args) => parent.postMessage({ type: 'cf-console', level: lvl, msg: Array.from(args).map(a => typeof a === 'object' ? JSON.stringify(a) : String(a)).join(' ') }, '*');
      const oLog = console.log, oErr = console.error, oWarn = console.warn;
      console.log = function(){ send('log', arguments); oLog.apply(console, arguments); };
      console.error = function(){ send('err', arguments); oErr.apply(console, arguments); };
      console.warn = function(){ send('warn', arguments); oWarn.apply(console, arguments); };
      window.onerror = function(m, s, l){ send('err', [m + ' (baris ' + l + ')']); };
    })();
  <\/script>`;

  if (ext === "html" || ext === "htm") {
    let html = file.content;
    proj.files.forEach(f => {
      if (f.name.endsWith(".css")) {
        html = html.replace(new RegExp(`<link[^>]*href=["']${f.name}["'][^>]*>`, "gi"), `<style>${f.content}</style>`);
      }
      if (f.name.endsWith(".js")) {
        html = html.replace(new RegExp(`<script[^>]*src=["']${f.name}["'][^>]*><\\/script>`, "gi"), `<script>${f.content}<\/script>`);
      }
    });
    return html.replace("<head>", "<head>" + consoleBridge);
  }
  if (ext === "js" || ext === "mjs") {
    return `<!DOCTYPE html><html><body style="background:#0b1120;color:#e2e8f0;font-family:monospace;padding:16px"><h3>JS Runner: ${escapeHtml(file.name)}</h3><div id="app"></div>${consoleBridge}<script>${file.content}<\/script></body></html>`;
  }
  if (ext === "css") {
    return `<!DOCTYPE html><html><head><style>${file.content}</style></head><body><div class="card"><h1>CSS Preview</h1><p>Contoh paragraf</p><button>Tombol</button></div></body></html>`;
  }
  if (ext === "svg") {
    return `<!DOCTYPE html><html><body style="margin:0;min-height:100vh;display:grid;place-items:center;background:#0f172a">${file.content}</body></html>`;
  }
  return `<!DOCTYPE html><html><body style="background:#0b1120;color:#e2e8f0;font-family:monospace;padding:16px"><pre>${escapeHtml(file.content)}</pre></body></html>`;
}

function loadPreview() {
  previewFrame.srcdoc = buildPreviewDocument();
}

function openInExternalBrowser() {
  const html = buildPreviewDocument();
  const blob = new Blob([html], { type: "text/html" });
  const url = URL.createObjectURL(blob);
  window.open(url, "_blank", "noopener");
}

function addConsoleLine(level, msg) {
  consoleLogs.push({ level, msg, time: new Date().toLocaleTimeString() });
  const out = document.getElementById("consoleOutput");
  const div = document.createElement("div");
  div.className = "console-line " + (level === "err" ? "err" : level === "res" ? "res" : "");
  div.textContent = `[${new Date().toLocaleTimeString()}] ${msg}`;
  out.appendChild(div);
  document.getElementById("consoleCount").textContent = `(${consoleLogs.length})`;
}

window.addEventListener("message", (e) => {
  if (e.data?.type === "cf-console") {
    addConsoleLine(e.data.level, e.data.msg);
  }
});

// Mode tabs
function switchMode(mode) {
  document.querySelectorAll(".mode-tab").forEach(b => b.classList.toggle("active", b.dataset.mode === mode));
  document.getElementById("editorPane").classList.toggle("active", mode === "editor");
  document.getElementById("previewPane").classList.toggle("active", mode === "preview");
  document.getElementById("consolePane").classList.toggle("active", mode === "console");
  if (mode === "preview") loadPreview();
}

document.querySelectorAll(".mode-tab").forEach(b => b.onclick = () => switchMode(b.dataset.mode));
document.getElementById("runPreviewBtn").onclick = () => switchMode("preview");
document.getElementById("reloadPreviewBtn").onclick = loadPreview;
document.getElementById("openBrowserTopBtn").onclick = openInExternalBrowser;
document.getElementById("openBrowserPreviewBtn").onclick = openInExternalBrowser;

document.querySelectorAll(".vp-btn").forEach(btn => {
  btn.onclick = () => {
    document.querySelectorAll(".vp-btn").forEach(b => b.classList.remove("active"));
    btn.classList.add("active");
    previewFrame.style.maxWidth = btn.dataset.vp === "100%" ? "100%" : btn.dataset.vp + "px";
  };
});

// Symbol bar
document.querySelectorAll("#symbolBar [data-sym]").forEach(btn => {
  btn.onclick = () => {
    const sym = btn.dataset.sym;
    const start = codeInput.selectionStart;
    const end = codeInput.selectionEnd;
    codeInput.setRangeText(sym, start, end, "end");
    codeInput.dispatchEvent(new Event("input"));
    codeInput.focus();
  };
});

document.getElementById("undoBtn").onclick = () => {
  if (!undoStack.length) return;
  const file = activeFile();
  redoStack.push(file.content);
  file.content = undoStack.pop();
  saveState();
  renderAll();
};

document.getElementById("redoBtn").onclick = () => {
  if (!redoStack.length) return;
  const file = activeFile();
  undoStack.push(file.content);
  file.content = redoStack.pop();
  saveState();
  renderAll();
};

document.getElementById("commentBtn").onclick = () => {
  const file = activeFile();
  const prefix = detectLang(file.name).comment || "//";
  file.content = file.content.split("\n").map(l => l.startsWith(prefix + " ") ? l.slice(prefix.length + 1) : prefix + " " + l).join("\n");
  saveState();
  renderAll();
};

document.getElementById("formatBtn").onclick = () => {
  const file = activeFile();
  if (file.name.endsWith(".json")) {
    try {
      file.content = JSON.stringify(JSON.parse(file.content), null, 2);
      saveState();
      renderAll();
    } catch {}
  }
};

// Find & Replace
document.getElementById("findToggleBtn").onclick = () => document.getElementById("findBar").classList.toggle("hidden");
document.getElementById("closeFindBtn").onclick = () => document.getElementById("findBar").classList.add("hidden");
document.getElementById("replaceAllBtn").onclick = () => {
  const q = document.getElementById("findInput").value;
  const r = document.getElementById("replaceInput").value;
  if (!q) return;
  const file = activeFile();
  file.content = file.content.split(q).join(r);
  saveState();
  renderAll();
};

// Console eval
document.getElementById("clearConsoleBtn").onclick = () => {
  consoleLogs = [];
  document.getElementById("consoleOutput").innerHTML = "";
  document.getElementById("consoleCount").textContent = "";
};

document.getElementById("consoleForm").onsubmit = (e) => {
  e.preventDefault();
  const input = document.getElementById("consoleEvalInput");
  const expr = input.value.trim();
  if (!expr) return;
  addConsoleLine("log", "> " + expr);
  try {
    const res = eval(expr);
    addConsoleLine("res", String(res));
  } catch (err) {
    addConsoleLine("err", err.message);
  }
  input.value = "";
};

// Drawer & Modals
document.getElementById("openDrawerBtn").onclick = () => document.getElementById("explorerDrawer").classList.add("open");
document.getElementById("closeDrawerBtn").onclick = () => document.getElementById("explorerDrawer").classList.remove("open");

document.getElementById("projectSelect").onchange = (e) => {
  state.activeProjectId = e.target.value;
  state.activeFileName = activeProject().files[0].name;
  saveState();
  renderAll();
};

document.getElementById("newProjectBtn").onclick = () => {
  const name = prompt("Nama proyek baru:", "Proyek Baru");
  if (!name) return;
  const id = "proj_" + Date.now();
  state.projects.unshift({
    id,
    name,
    files: [{ name: "index.html", content: "<!DOCTYPE html>\n<html>\n<body>\n  <h1>" + name + "</h1>\n</body>\n</html>" }]
  });
  state.activeProjectId = id;
  state.activeFileName = "index.html";
  saveState();
  renderAll();
};

document.getElementById("newFileBtn").onclick = () => {
  const name = prompt("Nama file baru (mis. app.py, Main.kt, style.css):", "script.js");
  if (!name) return;
  const proj = activeProject();
  if (!proj.files.some(f => f.name === name)) {
    proj.files.push({ name, content: "// " + name + "\n" });
  }
  state.activeFileName = name;
  saveState();
  renderAll();
};

document.getElementById("importFileInput").onchange = (e) => {
  const f = e.target.files[0];
  if (!f) return;
  const reader = new FileReader();
  reader.onload = () => {
    const proj = activeProject();
    proj.files.push({ name: f.name, content: String(reader.result || "") });
    state.activeFileName = f.name;
    saveState();
    renderAll();
  };
  reader.readAsText(f);
};

document.getElementById("exportFileBtn").onclick = () => {
  const file = activeFile();
  const blob = new Blob([file.content], { type: "text/plain" });
  const a = document.createElement("a");
  a.href = URL.createObjectURL(blob);
  a.download = file.name;
  a.click();
};

function openModal(title, htmlOrNode) {
  document.getElementById("modalTitle").textContent = title;
  const body = document.getElementById("modalBody");
  body.innerHTML = "";
  if (typeof htmlOrNode === "string") body.innerHTML = htmlOrNode;
  else body.appendChild(htmlOrNode);
  document.getElementById("modalOverlay").classList.remove("hidden");
}
document.getElementById("modalCloseBtn").onclick = () => document.getElementById("modalOverlay").classList.add("hidden");

document.getElementById("allLangsBtn").onclick = () => {
  const wrap = document.createElement("div");
  wrap.className = "lang-grid";
  LANGUAGES.forEach(l => {
    const chip = document.createElement("button");
    chip.className = "lang-chip";
    chip.textContent = `${l.name} (.${l.exts[0]})`;
    chip.onclick = () => {
      const name = l.id === "dockerfile" ? "Dockerfile" : `kode.${l.exts[0]}`;
      activeProject().files.push({ name, content: "" });
      state.activeFileName = name;
      saveState();
      renderAll();
      document.getElementById("modalOverlay").classList.add("hidden");
    };
    wrap.appendChild(chip);
  });
  openModal("Semua Bahasa Coding (35+)", wrap);
};

document.getElementById("settingsBtn").onclick = () => {
  const wrap = document.createElement("div");
  wrap.innerHTML = `<label>Tema Editor:</label>
    <select id="themeSel" style="padding:8px;border-radius:8px;background:var(--surface-elevated);color:var(--text);border:1px solid var(--border)">
      <option value="tokyo_night">Tokyo Night</option>
      <option value="dracula">Dracula</option>
      <option value="github_light">GitHub Light</option>
    </select>`;
  const sel = wrap.querySelector("#themeSel");
  sel.value = state.theme || "tokyo_night";
  sel.onchange = () => {
    state.theme = sel.value;
    saveState();
    renderAll();
  };
  openModal("Pengaturan Editor", wrap);
};

renderAll();
