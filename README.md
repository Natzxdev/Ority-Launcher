<p align="center">
  <img src="OrityLauncher/src/main/res/drawable/img_launcher.png" width="140" alt="Ority Launcher logo">
</p>

<h1 align="center">Ority Launcher</h1>

<p align="center">
  <img alt="Bahasa Indonesia" src="https://img.shields.io/badge/Bahasa-Indonesia-blue">
  <a href="README_EN.md"><img alt="English" src="https://img.shields.io/badge/Language-English-lightgrey"></a>
</p>

<p align="center">
  Launcher Minecraft: Java Edition untuk Android yang ringan dan cantik: tanpa blur, tanpa efek berat, dengan tema gradien, liquid glass yang bersih, dan layar utama yang bisa kamu atur sendiri.
</p>

<p align="center">
  <a href="LICENSE"><img alt="Lisensi: GPL-3.0" src="https://img.shields.io/badge/lisensi-GPL--3.0-blue"></a>
  <img alt="Platform: Android 8.0+" src="https://img.shields.io/badge/platform-Android%208.0%2B-3DDC84">
  <img alt="Language: Kotlin" src="https://img.shields.io/badge/built%20with-Kotlin%20%2B%20Compose-7F52FF">
</p>

<p align="center">
  <a href="https://ority.site">Website</a> ·
  <a href="#fitur">Fitur</a> ·
  <a href="#instalasi">Instalasi</a> ·
  <a href="#dokumentasi">Wiki</a> ·
  <a href="#build-dari-source">Build</a> ·
  <a href="#-ucapan-terima-kasih--kredit">Kredit</a>
</p>

> Ority Launcher adalah proyek komunitas tidak resmi. Proyek ini tidak berafiliasi dengan dan tidak didukung oleh Mojang atau Microsoft.
> Minecraft adalah merek dagang Mojang AB. Untuk bermain online, kamu harus punya salinan Minecraft: Java Edition sendiri.

## Sorotan

- **Ringan**: tidak ada blur sama sekali, animasi singkat dan murah, daftar lazy, gambar yang diperkecil, classpath game yang di-cache, dan build rilis yang di-minify
- **Cantik**: tema gradien, tampilan liquid glass yang bersih, dan layar utama yang bisa kamu atur sendiri
- **Gratis dan open source**: GPL-3.0, tanpa iklan

## Fitur

Ority mempertahankan semua fitur launcher dasarnya, lalu mengubah tampilan, rasa, dan tata letaknya.

### Tampilan dan tata letak

| | |
|---|---|
| **Rail ikon di samping** | Rail ramping di kiri (Home, Download, Files, Recordings, Multiplayer, Settings). Menu yang aktif ditandai dengan gradienmu. |
| **Tema gradien** | Biru (bawaan), Pink, Ungu, Hijau, Kuning, atau tiga warna pilihanmu. Tombol utama dan menu aktif mengikuti gradien. |
| **Kontrol bergradien** | Saklar, radio button, checkbox, dan chip pilihan terisi gradien saat aktif, dan mengikuti mode liquid glass saat nonaktif. Dialog sebelum merekam memakai tampilan yang sama. |
| **Mode liquid glass** | Kartu hampir bening dengan tepi putih tipis dan **tanpa blur**, jadi wallpaper tetap tajam. |
| **Layar utama bersih** | Pil akun, tombol log terbaru, dan panel Launch besar di atas wallpaper. Changelog ada di About. |
| **Settings dengan tab atas** | Renderer, Game, Control, Launcher, dan kategori lain ada di baris tab yang bisa digeser di atas konten. |
| **Sentuhan Ority** | Animasi loading cincin sesuai warna tema, splash screen hitam, cincin Ority sebagai tombol menu dalam game, dan wallpaper bawaan. |
| **Dua bahasa** | Indonesia dan Inggris. |

### Fitur launcher

- Pasang dan kelola versi game, mod loader, mod, dan modpack
- Banyak pilihan renderer dan runtime Java
- Kontrol di layar lengkap dengan editor, serta dukungan gamepad
- Rekam layar
- Unduh resource pack dari Modrinth langsung dari menu game, tanpa keluar dari game atau kembali ke launcher, lengkap dengan pencarian, filter, dan halaman
- File manager bawaan
- Pembantu multiplayer
- Dukungan akun (Microsoft, offline, dan lainnya seperti di launcher dasar)

### Fitur pintar

#### Renderer otomatis

**Settings > Renderer > Auto** adalah pilihan bawaan. Mode ini memilih renderer terbaik untuk HP dan versi gamemu dengan
pengaturan yang aman dan minim bug. Kamu tetap bisa memilih renderer lain sendiri.

#### AI Crash Analyzer

Saat game crash, penganalisis menampilkan kemungkinan penyebab, cara memperbaikinya, dan skor keyakinan, lengkap dengan aksi sekali ketuk:

- Pasang mod yang kurang atau versi mod yang benar
- Nonaktifkan mod bermasalah (dipindahkan ke `mods_backup`, tidak pernah dihapus)
- Buka pengaturan Renderer, Game, atau Java
- Matikan Experimental Mode, atau mulai ulang game

Kalau satu layanan AI sibuk atau kehabisan kuota, cadangannya dicoba otomatis. Kamu bisa mematikan penganalisis atau memakai
API key sendiri di **Settings > Launcher**.

**Privasi:** untuk menganalisis crash, ringkasan singkatnya (lingkungan, baris error, bagian akhir log, dan daftar mod) dikirim
ke penyedia AI melalui proxy Ority, kecuali kamu memakai key sendiri. Jawaban AI bisa saja salah.

#### AI Auto Custom JVM

**Settings > Game > AI Auto Custom JVM** membuat AI menyusun argumen JVM dan ukuran RAM untuk HP-mu.

- Pilih **Power saver**, **Balanced**, atau **Performance**, lalu cek pratinjaunya sebelum diterapkan
- Berlaku untuk semua versi yang tidak punya argumen JVM sendiri
- Hasilnya dikunci agar tidak teredit tak sengaja; kamu tetap bisa menghapusnya, mengedit manual, lalu memulihkannya
- Satu hasil setiap 90 jam; permintaan yang gagal atau ditolak tidak mengurangi kuota
- Hanya opsi dari daftar aman yang diterima

**Privasi:** hanya spesifikasi perangkat dan game yang dikirim (seperti RAM, CPU, GPU, Android, Java, versi Minecraft, loader, dan
renderer) beserta kode instalasi anonim. Tanpa akun atau path file.

### Dirancang agar tetap ringan

- Tidak ada efek blur di mana pun
- Animasi singkat dan murah
- Daftar lazy dan gambar yang diperkecil
- Classpath game tiap versi di-cache antar peluncuran dan dibangun ulang otomatis saat ada perubahan

## Tema gradien

Pilih di **Settings > Launcher**. Setiap tema memakai tiga warna, dari yang pekat ke lembut.

| Tema | Warna |
|---|---|
| Biru (bawaan) | `#00AEFF` `#4DDDEE` `#D8FFFF` |
| Pink | `#FF0044` `#EE5C8C` `#FFD0F0` |
| Ungu | `#B000FF` `#DC5AE8` `#F6D8FF` |
| Hijau | `#00FF66` `#88F59A` `#D2FFE4` |
| Kuning | `#FFFC00` `#EFF788` `#FFFCD1` |
| Custom | 3 warna bebas dalam format `#RRGGBB` |

## Layar utama

- **Pil akun** (kiri atas): ketuk untuk ganti atau tambah akun.
- **Log terbaru** dan **About (i)** (kanan atas): log versi yang dipilih, serta About berisi Overview, What's new, Libraries, dan GPL-3.0.
- **Instance aktif** (kanan bawah): versi game dan loader, ikon gear pengaturan versi, dan tombol **Launch** lebar.
- Wallpaper Ority terpasang saat pertama kali dibuka. Bisa diganti kapan saja di **Settings > Launcher**.

## Instalasi

1. Buka halaman [Releases](https://github.com/Natzxdev/Ority-Launcher/releases).
2. Unduh APK yang cocok dengan HP-mu (kebanyakan HP modern memakai `arm64-v8a`).
3. Izinkan "Instal aplikasi tidak dikenal" untuk browser atau file manager, lalu buka APK-nya.
4. Berikan izin penyimpanan saat diminta, tambahkan akun, lalu pasang versi game dari menu **Download**.

Syarat: Android 8.0 (API 26) atau lebih baru. Modpack besar butuh RAM dan ruang kosong lebih banyak.
Unduh Ority hanya dari halaman Releases repositori ini.

## Dukung proyek ini

Ority Launcher gratis. Kalau kamu suka, kamu bisa mendukung pengembangannya:

- https://sociabuzz.com/natzxdev/tribe (bisa untuk siapa saja, termasuk pendukung dari luar negeri)

## Dokumentasi

- Website: https://ority.site
- Saluran WhatsApp: https://channel.ority.site
- Panduan dan FAQ: https://github.com/Natzxdev/Ority-Launcher/wiki

Menemukan bug? Buka [issue](https://github.com/Natzxdev/Ority-Launcher/issues).
Launcher ini tidak menerima kontributor atau pull request, hanya laporan bug lewat Issues. Lihat [CONTRIBUTING.md](CONTRIBUTING.md).

## Peta proyek

Susunan folder utama:

```
Ority-Launcher/
├── OrityLauncher/          Aplikasi utama
│   ├── libs/               Pustaka native siap pakai (.aar)
│   └── src/main/
│       ├── java/com/natzxdev/oritylauncher/
│       │   ├── ui/         Layar, dialog, dan menu di dalam game
│       │   ├── ority/      Fitur dan tampilan khas Ority
│       │   ├── game/       Versi, mod, akun, unduhan, dan proses menjalankan game
│       │   ├── bridge/     Penghubung Java/Kotlin dengan kode native
│       │   ├── setting/    Pengaturan launcher
│       │   ├── components/ Pemasangan komponen dan Java runtime
│       │   └── utils/      Alat bantu umum
│       ├── jni/            Kode native C/C++ (JVM, input, grafis)
│       ├── assets/         Runtime, layout bawaan, dan changelog
│       └── res/            Teks terjemahan, ikon, dan tema
├── LayerController/        Tombol kontrol layar dan editornya
├── ColorPicker/            Pemilih warna
├── LWJGL/                  LWJGL yang disesuaikan untuk Android
├── Terracotta/             Multiplayer lewat Terracotta
└── .github/workflows/      Build otomatis
```

## Build dari source

Syarat: Android Studio (terbaru), JDK 17, Android SDK 37, NDK 25.2.9519653.

```bash
git clone https://github.com/Natzxdev/Ority-Launcher.git
cd Ority-Launcher
./gradlew OrityLauncher:assembleDebug
```

APK hasil build ada di `OrityLauncher/build/outputs/apk/`.

### Struktur proyek

| Path | Isi |
|---|---|
| `OrityLauncher/` | Aplikasi Android utama |
| `OrityLauncher/src/main/java/com/natzxdev/oritylauncher/ority/` | Kode khas Ority: tema, rail samping, glass, panel layar utama, tombol gradien, ring loader |
| `LWJGL/`, `LayerController/`, `ColorPicker/`, `Terracotta/` | Modul pendukung |

Namespace dan application id: `com.natzxdev.oritylauncher`.

### Login Microsoft

Login Microsoft didukung dan berfungsi di rilis resmi. Kalau kamu build launcher sendiri, kamu butuh OAuth client ID
sendiri (jenis akun lain tetap jalan tanpa itu).

1. Di Microsoft Entra admin center, daftarkan aplikasi untuk **personal Microsoft accounts** dan aktifkan
   **Allow public client flows**.
2. Minta persetujuan aplikasi ke Mojang (formulir "Minecraft app ID review"). Tanpa itu, login akan gagal di
   tahap Minecraft.
3. Isi client ID sebagai secret GitHub Actions `OAUTH_CLIENT_ID`, atau simpan di file lokal `.oauth_client_id.txt`
   (diabaikan git) untuk build lokal.

### Menandatangani rilis

Tanpa secret signing, build rilis ditandatangani dengan debug key bawaan Android. Cukup untuk tes, tapi bukan untuk
distribusi. Untuk rilis sungguhan, isi environment variable berikut (atau secret GitHub Actions yang sesuai) dan
jangan masukkan keystore ke git:

```
ORITY_KEYSTORE_FILE=/path/to/ority-release.jks
STORE_PASSWORD=...
KEY_ALIAS=...
KEY_PASSWORD=...
```

Di GitHub Actions, keystore disimpan di secret `KEYSTORE_BASE64`. Opsional: `oauth_client_id` dan `curseforge_api_key`
disimpan di `~/.gradle/gradle.properties` lokal, jangan pernah di repositori.

## Keamanan

- Tidak ada keystore, password, atau API key yang disimpan di repositori ini
- Backup data aplikasi dinonaktifkan agar token akun tersimpan tidak ikut ke cadangan cloud
- Pengecekan update dalam aplikasi hanya membaca rilis dari repositori ini

Laporkan celah keamanan secara privat, lihat [SECURITY.md](SECURITY.md).

## Lisensi

Ority Launcher adalah perangkat lunak bebas berlisensi **GNU General Public License v3.0 atau yang lebih baru**.
Lihat [LICENSE](LICENSE). Kalau kamu mendistribusikan build yang dimodifikasi, kamu wajib mempublikasikan source-nya
dengan lisensi yang sama dan mempertahankan notice copyright asli.

Library pihak ketiga dan komponen berlisensi lainnya terdaftar di [LIBRARY.md](LIBRARY.md).

## 💖 Ucapan Terima Kasih & Kredit

Terima kasih sebesar-besarnya kepada para pengembang open source yang membuat Ority Launcher bisa ada:

- [**ZalithLauncher2Plus**](https://github.com/Star1xr/ZalithLauncher2Plus) — Dibuat oleh **Star1xr** dan para kontributor. Basis langsung Ority Launcher. Berlisensi **GNU GPL-3.0**.
- [**ZalithLauncher2**](https://github.com/ZalithLauncher/ZalithLauncher2) — Dibuat oleh **MovTery** dan para kontributor. Basis arsitektur dan sistem runtime. Berlisensi **GNU GPL-3.0**.
- [**PojavLauncher**](https://github.com/PojavLauncherTeam/PojavLauncher) — Dibuat oleh **PojavLauncher Team**. Proyek pionir untuk menjalankan Minecraft: Java Edition di Android. Berlisensi **GNU LGPL-3.0**.
- [**Fold Craft Launcher**](https://github.com/FCL-Team/FoldCraftLauncher) — Dibuat oleh **FCL Team**. Berlisensi **GNU GPL-3.0**.
- [**Hello Minecraft! Launcher**](https://github.com/HMCL-dev/HMCL) — Dibuat oleh tim **HMCL**. Berlisensi **GNU GPL-3.0**.
- [**Plain Craft Launcher 2**](https://github.com/Meloong-Git/PCL) — Lisensinya sendiri, lihat halaman proyeknya.
- [**MobileGlues**](https://github.com/MobileGL-Dev/MobileGlues-release) — Dibuat oleh **MobileGL-Dev**. Penerjemah OpenGL ke OpenGL ES untuk Minecraft versi modern. Berlisensi **GNU LGPL-2.1**.
- [**gl4es_extra_extra**](https://github.com/PojavLauncherTeam/gl4es_extra_extra) dan [**NG-GL4ES**](https://github.com/BZLZHH/NG-GL4ES) — Turunan GL4ES karya **Sebastien Chevalier (ptitSeb)**, **Ryan Hileman**, dan **BZLZHH**. Berlisensi **MIT**.
- [**Mesa**](https://mesa3d.org/) — Dibuat oleh **The Mesa Authors**. Pustaka grafis untuk renderer. Berlisensi **MIT**.
- [**LWJGL**](https://github.com/LWJGL/lwjgl3) — Pustaka game Java yang dipakai Minecraft. Berlisensi **BSD 3-Clause**.
- [**authlib-injector**](https://github.com/yushijinhun/authlib-injector) — Dibuat oleh **yushijinhun** dan para kontributor. Untuk login server autentikasi alternatif. Berlisensi **AGPL-3.0**.
- [**Terracotta**](https://github.com/burningtnt/Terracotta) — Dibuat oleh **Burning_TNT**. Pembantu multiplayer. Berlisensi **AGPL-3.0**.
- [**Ely.by**](https://ely.by) — Layanan skin dan autentikasi alternatif.
- [**Modrinth**](https://modrinth.com) — API publik untuk mencari dan mengunduh mod serta konten komunitas.

Ority Launcher adalah proyek tidak resmi dan tidak berafiliasi dengan Zalith maupun PojavLauncher.

Atribusi lengkap dan lisensi pihak ketiga ada di [NOTICE.md](NOTICE.md) dan di **Settings > About** dalam aplikasi.

<h2 align="center">Dikembangkan dan Dipelihara oleh Natzxdev</h2>
