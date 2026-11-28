package com.example.domain

data class TemplateFileSpec(
    val name: String,
    val content: String
)

data class ProjectTemplate(
    val id: String,
    val name: String,
    val subtitle: String,
    val badge: String,
    val files: List<TemplateFileSpec>
)

object ProjectTemplates {

    val allTemplates: List<ProjectTemplate> = listOf(
        ProjectTemplate(
            id = "web_interactive",
            name = "Web App Interaktif",
            subtitle = "HTML5 + CSS3 + JavaScript ES6 + JSON + Markdown",
            badge = "HTML/JS",
            files = listOf(
                TemplateFileSpec(
                    name = "index.html",
                    content = """<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>CodeForge Live Studio</title>
  <link rel="stylesheet" href="styles.css" />
</head>
<body>
  <main class="shell">
    <header class="hero">
      <span class="pill">Live Localhost Preview</span>
      <h1>CodeForge Web Studio</h1>
      <p>Edit kode HTML, CSS, atau JS di editor lalu lihat hasilnya seketika atau buka di browser Chrome.</p>
    </header>

    <section class="grid">
      <article class="card">
        <h2>Counter Interaktif</h2>
        <p class="counter-value" id="counterValue">0</p>
        <div class="actions">
          <button id="decBtn" class="btn secondary" type="button">- Kurang</button>
          <button id="incBtn" class="btn primary" type="button">+ Tambah</button>
        </div>
      </article>

      <article class="card">
        <h2>Tema & Konsol</h2>
        <p>Setiap aksi tercatat di tab Konsol IDE maupun DevTools browser.</p>
        <div class="actions">
          <button id="themeBtn" class="btn secondary" type="button">Ubah Aksen</button>
          <button id="logBtn" class="btn primary" type="button">Kirim Log</button>
        </div>
      </article>
    </section>

    <section class="card output-card">
      <h3>Daftar Tugas (dari data.json)</h3>
      <ul id="taskList" class="task-list"></ul>
    </section>
  </main>

  <script src="app.js"></script>
</body>
</html>"""
                ),
                TemplateFileSpec(
                    name = "styles.css",
                    content = """:root {
  --bg: #0b1120;
  --card: #111827;
  --border: #1e293b;
  --accent: #38bdf8;
  --text: #f1f5f9;
  --muted: #94a3b8;
}

* {
  box-sizing: border-box;
}

body {
  margin: 0;
  font-family: system-ui, -apple-system, sans-serif;
  background: radial-gradient(circle at top right, #172554, var(--bg) 55%);
  color: var(--text);
  min-height: 100vh;
  padding: 24px 16px;
}

.shell {
  max-width: 780px;
  margin: 0 auto;
  display: grid;
  gap: 18px;
}

.hero {
  background: rgba(17, 24, 39, 0.85);
  border: 1px solid var(--border);
  border-radius: 20px;
  padding: 24px;
}

.pill {
  display: inline-block;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.04em;
  text-transform: uppercase;
  color: #082f49;
  background: var(--accent);
  padding: 4px 10px;
  border-radius: 999px;
}

h1 {
  margin: 12px 0 8px;
  font-size: 28px;
}

p {
  margin: 0;
  color: var(--muted);
  line-height: 1.55;
}

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: 16px;
}

.card {
  background: var(--card);
  border: 1px solid var(--border);
  border-radius: 18px;
  padding: 20px;
}

.counter-value {
  font-size: 42px;
  font-weight: 800;
  color: var(--accent);
  margin: 10px 0 14px;
}

.actions {
  display: flex;
  gap: 10px;
  margin-top: 14px;
  flex-wrap: wrap;
}

.btn {
  border: none;
  border-radius: 12px;
  padding: 10px 16px;
  font-weight: 600;
  cursor: pointer;
  transition: transform 0.12s ease;
}

.btn:active {
  transform: scale(0.97);
}

.btn.primary {
  background: var(--accent);
  color: #082f49;
}

.btn.secondary {
  background: #1e293b;
  color: var(--text);
}

.task-list {
  margin: 12px 0 0;
  padding-left: 18px;
  color: var(--text);
  line-height: 1.8;
}"""
                ),
                TemplateFileSpec(
                    name = "app.js",
                    content = """let count = 0;
const accents = ["#38bdf8", "#34d399", "#a78bfa", "#fbbf24"];
let accentIdx = 0;

const counterEl = document.getElementById("counterValue");
const taskListEl = document.getElementById("taskList");

document.getElementById("incBtn")?.addEventListener("click", () => {
  count++;
  counterEl.textContent = count;
  console.log("Counter naik:", count);
});

document.getElementById("decBtn")?.addEventListener("click", () => {
  count--;
  counterEl.textContent = count;
  console.log("Counter turun:", count);
});

document.getElementById("themeBtn")?.addEventListener("click", () => {
  accentIdx = (accentIdx + 1) % accents.length;
  const nextColor = accents[accentIdx];
  document.documentElement.style.setProperty("--accent", nextColor);
  console.info("Aksen diubah ke:", nextColor);
});

document.getElementById("logBtn")?.addEventListener("click", () => {
  console.log("Halo dari JavaScript pada", new Date().toLocaleTimeString());
});

fetch("data.json")
  .then((res) => res.json())
  .then((items) => {
    taskListEl.innerHTML = items
      .map((item) => `<li><strong>${'$'}{item.title}</strong> — ${'$'}{item.status}</li>`)
      .join("");
    console.log("Berhasil memuat", items.length, "item dari data.json");
  })
  .catch((err) => console.error("Gagal memuat data.json:", err));"""
                ),
                TemplateFileSpec(
                    name = "data.json",
                    content = """[
  { "id": 1, "title": "Desain antarmuka HTML5", "status": "Selesai" },
  { "id": 2, "title": "Styling responsif dengan CSS3", "status": "Aktif" },
  { "id": 3, "title": "Pratinjau langsung via server localhost", "status": "Siap" }
]"""
                ),
                TemplateFileSpec(
                    name = "README.md",
                    content = """# CodeForge Web Studio

Proyek pemula ini menggabungkan **HTML5**, **CSS3**, **JavaScript**, dan **JSON** dalam satu ruang kerja.

## Cara Menggunakan
1. Edit `index.html`, `styles.css`, atau `app.js` di tab **Editor**.
2. Buka tab **Pratinjau** untuk melihat hasil render dan log **Konsol**.
3. Tekan **Buka di Browser** untuk membuka server lokal `http://127.0.0.1` langsung di Chrome!"""
                )
            )
        ),
        ProjectTemplate(
            id = "js_canvas",
            name = "Canvas & Animasi JS",
            subtitle = "Eksperimen grafis HTML5 Canvas & JavaScript",
            badge = "CANVAS",
            files = listOf(
                TemplateFileSpec(
                    name = "index.html",
                    content = """<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Partikel Canvas</title>
  <style>
    body { margin: 0; background: #090d16; overflow: hidden; font-family: sans-serif; color: #fff; }
    canvas { display: block; width: 100vw; height: 100vh; }
    .hud { position: fixed; top: 16px; left: 16px; background: rgba(15,23,42,.7); padding: 10px 14px; border-radius: 12px; border: 1px solid #1e293b; }
  </style>
</head>
<body>
  <div class="hud">Partikel Orbit HTML5 Canvas — Sentuh layar!</div>
  <canvas id="stage"></canvas>
  <script src="sketch.js"></script>
</body>
</html>"""
                ),
                TemplateFileSpec(
                    name = "sketch.js",
                    content = """const canvas = document.getElementById("stage");
const ctx = canvas.getContext("2d");

function resize() {
  canvas.width = window.innerWidth;
  canvas.height = window.innerHeight;
}
window.addEventListener("resize", resize);
resize();

const dots = Array.from({ length: 40 }, (_, i) => ({
  angle: (i / 40) * Math.PI * 2,
  radius: 40 + (i % 6) * 26,
  speed: 0.01 + (i % 5) * 0.004,
  hue: 185 + i * 3
}));

function loop() {
  ctx.fillStyle = "rgba(9, 13, 22, 0.18)";
  ctx.fillRect(0, 0, canvas.width, canvas.height);

  const cx = canvas.width / 2;
  const cy = canvas.height / 2;

  for (const d of dots) {
    d.angle += d.speed;
    const x = cx + Math.cos(d.angle) * d.radius;
    const y = cy + Math.sin(d.angle) * d.radius;
    ctx.beginPath();
    ctx.arc(x, y, 4.5, 0, Math.PI * 2);
    ctx.fillStyle = `hsl(${'$'}{d.hue}, 90%, 65%)`;
    ctx.fill();
  }
  requestAnimationFrame(loop);
}

loop();
console.log("Animasi Canvas berjalan!");"""
                )
            )
        ),
        ProjectTemplate(
            id = "kotlin_compose",
            name = "Kotlin & Compose",
            subtitle = "Struktur aplikasi Kotlin & Jetpack Compose",
            badge = "KT",
            files = listOf(
                TemplateFileSpec(
                    name = "MainActivity.kt",
                    content = """package com.example.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen() {
    var count by remember { mutableIntStateOf(0) }
    Column(modifier = Modifier.padding(24.dp)) {
        Text("Halo Kotlin!", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        Button(onClick = { count++ }) {
            Text("Diklik ${'$'}count kali")
        }
    }
}"""
                ),
                TemplateFileSpec(
                    name = "Repository.kt",
                    content = """package com.example.app

data class Note(val id: Long, val title: String)

class NoteRepository {
    private val items = mutableListOf<Note>()
    fun getAll(): List<Note> = items.toList()
    fun add(title: String) {
        items.add(Note(System.currentTimeMillis(), title))
    }
}"""
                )
            )
        ),
        ProjectTemplate(
            id = "python_data",
            name = "Python & SQL",
            subtitle = "Skrip analisis Python + skema SQLite/SQL",
            badge = "PY/SQL",
            files = listOf(
                TemplateFileSpec(
                    name = "main.py",
                    content = """from dataclasses import dataclass
from typing import List

@dataclass
class Transaksi:
    kategori: str
    nominal: int

def hitung_total(data: List[Transaksi]) -> int:
    return sum(item.nominal for item in data)

if __name__ == "__main__":
    catatan = [
        Transaksi("Server", 150000),
        Transaksi("Domain", 180000),
    ]
    print(f"Total biaya: Rp {hitung_total(catatan):,}")"""
                ),
                TemplateFileSpec(
                    name = "schema.sql",
                    content = """CREATE TABLE transaksi (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  kategori TEXT NOT NULL,
  nominal INTEGER NOT NULL,
  dibuat_pada DATETIME DEFAULT CURRENT_TIMESTAMP
);

SELECT kategori, SUM(nominal) AS total
FROM transaksi
GROUP BY kategori;"""
                )
            )
        ),
        ProjectTemplate(
            id = "blank",
            name = "Proyek Kosong",
            subtitle = "Mulai dari nol dengan satu file HTML atau bahasa pilihanmu",
            badge = "EMPTY",
            files = listOf(
                TemplateFileSpec(
                    name = "index.html",
                    content = """<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Proyek Baru</title>
</head>
<body>
  <h1>Mulai Coding!</h1>
</body>
</html>"""
                )
            )
        )
    )
}
