# Panduan Instalasi

## A. Membangun dari source

Prasyarat: JDK 21, Gradle 8.14+ (atau wrapper), koneksi internet (untuk mengunduh Minecraft dan Fabric).

1. Buka <https://fabricmc.net/develop/>, pilih Minecraft **1.21.11**, lalu salin nilai **Yarn mappings**, **Loader**, **Fabric API** dan **Loom** ke `gradle.properties` (dan versi plugin `fabric-loom` di `build.gradle`). Nilai bawaan di repo adalah tebakan yang belum terverifikasi.
2. (Opsional) buat wrapper: `gradle wrapper`.
3. Build: `gradle build` (atau `./gradlew build`).
4. Hasil: `build/libs/ZOYY-NEBULA-CLIENT.jar` (jangan pakai `-sources.jar`).
5. Jika ada error kompilasi, lihat daftar "Titik risiko API" di `README.md`; perbaikannya kecil dan terpusat.

Mencoba langsung dari IDE: `gradle runClient`.

## B. Memasang di Minecraft

1. Pasang **Fabric Loader** untuk 1.21.11 (installer dari fabricmc.net).
2. Taruh **Fabric API** (jar yang cocok dengan 1.21.11) di folder `mods/`.
3. Taruh `ZOYY-NEBULA-CLIENT.jar` di folder `mods/`.
4. Jalankan game. Tekan **F12** di dalam dunia untuk membuka menu.

## C. Membuat ulang aset (opsional)

```
python3 tools/generate_sounds.py     # 11 file .ogg (butuh numpy + ffmpeg/libvorbis)
python3 tools/generate_textures.py   # logo.png, background.png (butuh numpy)
```

## D. Jika ada masalah

- Menu terlihat rusak atau game error saat membuka: tekan **SHIFT + F12** (Safe Mode), atau hapus `config/zoyynebula.json`.
- Tidak ada suara: cek halaman *Sound & Effects* (jumlah file suara yang ditemukan ditampilkan di sana) dan volume master Minecraft.
- Konfigurasi rusak: otomatis dicadangkan ke `config/zoyynebula.json.bak`.
