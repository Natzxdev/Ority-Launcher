# Karya Ority

Daftar karya Natzxdev di repo ini beserta lisensi dan aturannya, untuk pemegang handoff selanjutnya. **Baca dulu sebelum mengubah apa pun.**

## Lisensi

- Seluruh proyek berlisensi **GPL-3.0** (lihat [LICENSE](LICENSE), [NOTICE.md](NOTICE.md), [LIBRARY.md](LIBRARY.md)). Jangan ubah LICENSE.
- Ority adalah fork Zalith Launcher 2. Hak cipta bagian asli tetap milik pembuatnya.
- File baru buatan Ority: header GPL dengan `Ority Launcher` / `Copyright (C) 2026 Natzxdev`.
- File turunan yang diubah: header asli dipertahankan, tambah `Modifications Copyright (C) 2026 Natzxdev`.
- File asli yang memang tanpa header dibiarkan.

## Karya Natzxdev

| Karya | Lokasi utama |
|---|---|
| Tampilan Ority: tema gradien, liquid glass (termasuk popup dan dropdown), bentuk, tombol, animasi masuk, ring loader | `ority/theme/`, `ority/ui/` |
| Layar utama, rail samping, bar kategori, kartu versi, dialog instalasi, About dan changelog | `ority/ui/` |
| Menu game (game deck) dan HUD | `ority/ui/OrityGameDeck.kt`, `ority/ui/OrityHud.kt` |
| AI Crash Analyzer dan AI Auto Custom JVM | `ority/ai/`, `game/crash_analysis/` |
| Renderer Otomatis | `game/renderer/renderers/OrityAutoRenderer.kt` |
| Mode Fokus, Mode Eksperimental, refresh rate maksimal | `ority/`, `ui/screens/content/settings/ExperimentalSettingsScreen.kt` |
| Optimasi dan cache classpath/natives | `ority/perf/`, `ority/Ority*Cache.kt` |
| Dukungan SDL3 / LWJGL 3.4.1 (Minecraft 26.3+) | `game/launch/SdlLwjgl.kt` |
| Layout kontrol `default` (joystick) dan `WASD_default` | `OrityLauncher/src/main/assets/` |
| Unduh resource pack di dalam game (masih diuji di branch `test/ingame-resourcepack`) | `ui/screens/game/elements/GameResourcePackStore.kt` |

Path kode relatif ke `OrityLauncher/src/main/java/com/natzxdev/oritylauncher/`.
Daftar lengkap file buatan sendiri: `grep -rlE "^ \* Copyright \(C\) 2026 Natzxdev" --include=*.kt .`

## Aturan kerja

1. Balas dalam bahasa Indonesia, singkat dan santai.
2. Kerjakan yang diminta sampai tuntas. Jangan menambah atau mengubah hal lain tanpa tanya dulu.
3. Jujur: bilang kalau belum dites atau belum dikompilasi.
4. Jangan hilangkan animasi. Redesign tata letak berarti hanya tata letak.
5. Harus ringan: tanpa blur, klik dan buka menu tidak boleh nyendat, fitur dalam game tidak membebani saat ditutup.
6. Optimasi: tanpa ubah tampilan atau perilaku, tanpa dependency baru, tanpa menulis ke saves/mods/assets/version.json, tanpa reset preferensi pemain.
7. Layout kontrol default tetap yang joystick.

## Git dan rilis

- Perubahan biasa: push ke `main` setelah dicek. Jangan force-push. Fitur yang mau dites dulu: branch `test/...`.
- Author commit: `Natzxdev <itzmeraxz@gmail.com>`, tanpa baris atribusi alat AI.
- Commit dokumen saja diakhiri `[skip ci]`.
- Build dan cek kompilasi lewat GitHub Actions (Build CI).
- Versi, tag, dan rilis hanya kalau diminta. Yang merilis Natzxdev.
- Changelog hanya kalau diminta, isinya hanya hal baru sejak versi sebelumnya: `CHANGELOGS_UPDATE.md`, `CHANGELOGS_UPDATE_ID.md`, `OrityLauncher/src/main/assets/ority_changelog.md`.

## Lain-lain

- String baru diisi di semua folder bahasa (`res/values*`).
- UI, string, dan changelog tidak menyebut nama penyedia AI.
- Jangan minta atau menampilkan token, API key, atau password.
- Tambah atau ganti library, biner, font, atau gambar: perbarui `library/_Libraries.kt`, `res/raw/`, `LIBRARY.md`, dan cek lisensinya.
- Perubahan worker harus tetap cocok dengan aplikasi yang sudah rilis (v1.2.2 ke atas).
