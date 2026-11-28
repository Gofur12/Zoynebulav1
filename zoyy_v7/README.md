# ZOYY NEBULA CLIENT 1.0.0 (Fase 1: GUI + Sistem Suara)

Fabric mod untuk Minecraft Java 1.21.11. Antarmuka bertema kosmik (Cosmic Purple / Nebula Blue / Deep Space) dengan mesin suara UI orisinal.

> **Status jujur:** kode sudah ditulis lengkap, tetapi **belum pernah dikompilasi terhadap Minecraft/Fabric asli dan belum pernah dijalankan di game.** Lihat bagian [Status & pengujian](#status--pengujian) sebelum dipakai.

## Tombol penting

| Tombol | Fungsi |
|---|---|
| **F12** | Buka / tutup menu (bisa diganti di Options > Controls > ZOYY NEBULA) |
| **SHIFT + F12** | Buka menu dalam **Safe Mode** untuk sesi ini |
| **ESC** | Kembali ke halaman sebelumnya; di halaman pertama, menutup menu. Jika dropdown terbuka, menutup dropdown dulu |

## Fitur penting yang diminta

- **Autosave:** setiap perubahan langsung dijadwalkan simpan (debounce 300 ms), dan dipaksa simpan saat menu ditutup / game berhenti. File: `config/zoyynebula.json`. Penulisan atomik; file rusak dicadangkan ke `.bak` lalu default dipakai.
- **Reset:** Home > *Restore Default Settings* (semua pengaturan mod), plus tombol reset per halaman Sound dan Appearance. Memakai konfirmasi "klik lagi". Profil CUSTOM milikmu tidak ikut terhapus.
- **Sound Preview:** halaman Sound & Effects punya tombol TEST SOUND dan satu tombol preview untuk tiap dari 11 suara. Preview tetap bunyi walau UI Sounds dimatikan. Menggeser slider volume lalu melepasnya memutar contoh suaranya.
- **Reduce Motion:** transisi jadi instan, bintang berhenti bergerak.
- **Safe Mode:** tanpa tekstur, partikel, glow, dan animasi. Aktif otomatis jika (a) render menu melempar error, atau (b) pembukaan menu sebelumnya tidak sempat menggambar satu frame pun (tanda crash). Bisa juga dinyalakan manual di Appearance.
- **Missing Asset Fallback:** tekstur dicek keberadaannya sebelum digambar dan jatuh ke warna polos jika hilang atau error. File suara yang hilang dilewati diam-diam; setelah 5 kegagalan putar, mesin suara menonaktifkan diri alih-alih spam error.

## Apa yang benar-benar berfungsi (Fase 1)

| Area | Terhubung ke |
|---|---|
| Statistik FPS / RAM / GC / CPU | Data runtime asli (`getCurrentFps`, `Runtime`, JMX). Tidak ada angka palsu |
| Render Distance, Simulation Distance, FPS Limiter / Max FPS, VSync, Cloud, Particle, Smooth Lighting, Entity Render Distance, Graphics Quality | Opsi Minecraft asli (`GameOptions`), langsung ditulis ke `options.txt` |
| Profil POTATO / LOW / BALANCED / HIGH / EXTREME / ULTRA / CUSTOM | Mengatur opsi di atas. Apply pertama menyimpan pengaturan aslimu; *Restore original* mengembalikannya |
| Background Performance Mode | Membatasi FPS saat jendela tidak fokus (tidak ditulis ke `options.txt`) |
| Frame Time Monitoring | Saklar sampling statistik |
| Semua setting suara dan tampilan | `zoyynebula.json` |

## Profil SUPER PERFORMANCE (untuk HP Helio G81 atau di bawahnya)

Profil ke-8 (di Profiles, Graphics > preset, atau Home > Quick profile). Yang diubah, semuanya opsi Minecraft asli: render distance 3, simulation distance 5 (minimum vanilla), FPS cap 40, particles Minimal, clouds Off, graphics Fast, smooth lighting off, entity distance 50%, biome blend 0, mipmap 0, entity shadows off, view bobbing off. *Restore original* mengembalikan semuanya.

Yang jujur perlu diketahui:
- Ini **hanya mengubah pengaturan vanilla**. Modul culling/Dynamic FPS masih PHASE 2, jadi belum ada optimasi render sungguhan dari mod ini.
- Cap 40 FPS dipilih karena FPS yang dikunci rendah lebih **stabil** daripada mengejar 60 lalu anjlok. Ubah di slider FPS Limiter kalau HP-mu kuat.
- **Tidak ada jaminan "tidak pernah drop".** Drop saat memuat chunk atau saat GC tetap bisa terjadi di perangkat selemah itu. Angka FPS aslinya belum bisa saya ukur di HP.
- Di HP, hal lain yang ikut menentukan: RAM yang dialokasikan launcher, pilihan renderer di launcher, dan apakah launcher Android-mu mendukung Fabric. Itu di luar mod ini.

## Tekstur tanah ringan (opsional)

Resource pack bawaan **ZOYY Lite Terrain** (tekstur 16x16 datar untuk grass, dirt, stone, cobblestone, sand, red sand, gravel, deepslate, netherrack, snow). Nyalakan manual di Options > Resource Packs. Manfaat FPS-nya **kecil**; yang paling berpengaruh di HP tetap render distance dan mipmap. Nomor `pack_format` di `pack.mcmeta` (75) belum diverifikasi untuk 1.21.11; kalau game menandainya "incompatible", ubah angkanya. Dibuat ulang dengan `tools/generate_lite_pack.py`.

## Sky kustom (aset siap, render belum)

Gambar langitmu sudah diolah menjadi 6 sisi cubemap 256x256 (`textures/sky/sky_0..5.png`, dibuat ulang dengan `tools/generate_sky.py`). Sisi samping memakai potongan sekitar horizon yang di-mirror agar menyambung 360°, jadi polanya akan terlihat berulang. **Menggambarnya di dalam dunia belum diimplementasikan**, karena butuh hook render yang ditulis terhadap API 1.21.11 asli yang belum bisa saya uji. Sakelarnya di Appearance dikunci (PHASE 2). Catatan lisensi: gambar sumber adalah milikmu/pilihanmu (`tools/source/sky_source.jpg`); pastikan kamu boleh mendistribusikannya sebelum membagikan mod.

## Status fitur Premium (dipisahkan dari fitur gratis)

Sebelas entitlement Premium didefinisikan terpusat di `PremiumFeature`. Status implementasi
per source v14 harus dibaca bersama `docs/PREMIUM_FEATURES.md` dan `PREMIUM_PROGRESS_V14.md`.

- **Implementasi awal di source:** Entity Culling, Block Entity Culling, Particle Reduction,
  Animation Optimization, Chunk Rendering preset, Dynamic FPS, Ambient Sound,
  Animation Quality preset, dan Visual Effects preset. Implementasi ini belum dibuktikan
  melalui build Fabric dan pengujian dalam game.
- **Masih terkunci:** Custom Cosmic Sky dan Fog Quality. Aset sky tersedia, tetapi renderer
  frame-graph GPU belum dibuat. Fog belum memiliki pengendali parameter runtime.
- Fitur gratis di luar daftar Premium tetap gratis. Jangan menganggap status ACTIVE di source
  sebagai bukti performa atau kompatibilitas sebelum build dan uji Minecraft 1.21.11.

Pemeriksaan konsistensi statis dapat dijalankan dengan `python3 tools/verify_premium.py`.
Pemeriksaan ini tidak menggantikan kompilasi Gradle maupun pengujian dalam game.

## Aset suara (orisinal)

11 file `.ogg` Vorbis mono asli di `src/main/resources/assets/zoyynebula/sounds/`, dihasilkan dari nol (sinus, noise terfilter, envelope) oleh `tools/generate_sounds.py`. Tidak ada audio pihak ketiga. Semua durasi 24–640 ms, puncak ≤ −7 dBFS, ada high-pass 180 Hz (tanpa bass berlebih) dan fade tepi (tanpa klik).

Buat ulang: `python3 tools/generate_sounds.py` (butuh numpy dan ffmpeg dengan libvorbis). Hasilnya deterministik.

Catatan: kualitas *rasa* suara (apakah "premium") belum bisa saya dengar sendiri; yang sudah saya verifikasi hanya format, durasi, dan level. Silakan dengarkan dan sesuaikan parameter di skrip jika perlu.

Tekstur `logo.png` dan `background.png` juga dibuat prosedural (`tools/generate_textures.py`). Ikon sidebar digambar lewat kode (bitmap piksel), jadi folder `textures/icons/` sengaja kosong.

## Premium License System (baru)

Source ini sekarang memiliki halaman **PREMIUM** di sidebar dan client lisensi online:

- Aktivasi memakai license key saja (tanpa akun/password).
- Satu key terikat ke satu installation ID saat aktivasi pertama.
- Masa berlaku 7 atau 30 hari mulai dihitung pada aktivasi pertama.
- Client dapat meminta validasi ulang; server dapat mencabut lisensi.
- API server dan panel generator admin berada di `license-server/`.

### Menyiapkan server lisensi

1. Jalankan `license-server/server.js` dengan Node.js 20+ dan `ADMIN_TOKEN` acak minimal 32 karakter.
2. Pasang reverse proxy HTTPS (jangan expose listener HTTP mentah ke internet). Lihat `license-server/README.md`.
3. Buka panel `/admin`, masukkan admin token, lalu generate key 7/30 hari.
4. Pada komputer pemain, edit `config/zoyynebula-license.properties` dan isi `apiBase` dengan URL HTTPS server lisensi.
5. Build dan pasang mod, buka F12 > PREMIUM, masukkan key.

**Catatan batas keamanan:** ID perangkat saat ini adalah UUID instalasi yang disimpan di `config/zoyynebula-license.json`. Ini mencegah pemakaian ulang key secara normal di instalasi lain, tetapi menyalin file konfigurasi juga dapat menyalin ID tersebut. Ini bukan hardware attestation atau DRM yang tidak bisa ditembus. Saat server tidak dapat dihubungi, status validasi menjadi OFFLINE dan Premium tidak dianggap aktif. Jangan jual key sebelum server HTTPS dipasang dan uji end-to-end dilakukan.

**Status implementasi:** API dan panel generator sudah dibuat serta diuji dengan aktivasi, validasi, dan penolakan perangkat kedua. Integrasi Java/UI sudah ditambahkan ke source, tetapi build Gradle terhadap Fabric 1.21.11 belum dapat dijalankan di lingkungan ini karena Gradle wrapper tidak disertakan dan Gradle tidak terpasang. Daftar fitur yang benar-benar dikunci Premium juga belum ditetapkan; halaman aktivasi dan fondasi validasi sudah ada.

## Struktur

```
src/main/java/zoyynebula/
  ZoyyNebulaClient.java          entrypoint, tombol F12, tick monitor
  gui/   MainClientScreen, NavigationSidebar, DashboardScreen, PerformanceScreen, GraphicsScreen,
         MemoryScreen, CpuSystemScreen, ProfileScreen, SoundSettingsScreen, AppearanceScreen, AboutScreen,
         PerformanceDashboard, TooltipRenderer, BackgroundRenderer, Theme, Draw, Icons, TextureAssets
  gui/widget/  NebulaButton, NebulaToggle, NebulaSlider, NebulaDropdown
  audio/       UISoundManager, UISound
  animation/   UIAnimationManager
  config/      UIConfig, UIConfigManager
  optimization/ PerformanceMonitor, SystemInfo, VanillaSettings, ProfileManager, OptimizationModules
```

Penyesuaian dari blueprint: hanya `MainClientScreen` yang merupakan `Screen` Minecraft sungguhan. Kesembilan `*Screen` lainnya adalah *panel halaman* di dalamnya, supaya sidebar tetap sama di semua halaman dan semua input lewat satu tempat. Widget tombol/switch/slider/dropdown adalah komponen sendiri (bukan `ClickableWidget`) untuk meminimalkan ketergantungan pada API yang berubah antarversi.

## Status & pengujian

Dikerjakan di sandbox tanpa akses jaringan, jadi:

| Item | Status |
|---|---|
| 11 file .ogg valid (format, durasi) | Terverifikasi dengan ffprobe |
| Tekstur PNG valid | Terverifikasi |
| Kode Java tipe-benar terhadap *stub* API buatan sendiri | Terkompilasi dengan javac |
| **Kompilasi Gradle dengan Minecraft 1.21.11 + Fabric asli** | **BELUM** (dependensi tidak bisa diunduh) |
| **`ZOYY-NEBULA-CLIENT.jar`** | **BELUM ADA**: tidak bisa dibuat tanpa kompilasi di atas |
| Dijalankan di game, navigasi, semua tombol, simpan/muat config, resize | **BELUM DIUJI** |
| Kompatibilitas dengan mod Fabric lain | **BELUM DIUJI** (mod tidak memakai mixin, risikonya rendah) |

Titik risiko API yang paling mungkin perlu dikoreksi saat kompilasi pertama (semua ditulis dari ingatan tentang perubahan 1.21.9–1.21.11):

1. `MainClientScreen`: signature `mouseClicked(Click, boolean)`, `mouseReleased(Click)`, `mouseDragged(Click, double, double)`, `keyPressed(KeyInput)` dan nama kelas `Click` / `KeyInput`.
2. `MainClientScreen`: `ctx.getMatrices().pushMatrix()/scale()/popMatrix()` (matriks 2D baru).
3. `TextureAssets`: overload `DrawContext.drawTexture(RenderPipelines.GUI_TEXTURED, ...)` dengan 13 argumen.
4. `ZoyyNebulaClient`: `KeyBinding.Category.create(...)` dan konstruktor `KeyBinding`.
5. `VanillaSettings`: nama getter `GameOptions` (terutama `getGraphicsMode`, `getAo`, `getCloudRenderMode`).
6. `gradle.properties`: versi Yarn/Loader/Fabric API/Loom adalah **tebakan**; salin yang benar dari <https://fabricmc.net/develop/>.

Semua pemanggilan API Minecraft terkumpul di sedikit file (`VanillaSettings`, `TextureAssets`, `UISoundManager`, `MainClientScreen`, `ZoyyNebulaClient`), jadi perbaikan akan lokal.

Keterbatasan lain: F12 membuka menu hanya saat tidak ada layar lain terbuka (mekanisme KeyBinding Minecraft). Saat menu terbuka, F12 dan ESC ditangani langsung oleh menu.

Lihat `docs/INSTALL.md` untuk cara build dan pasang.
