# Ority Launcher 1.2.0

### Baru
- Experimental Mode (Pengaturan > Game): "Turbo Performance & Fast Loading (Beta)". Saat aktif, launcher memakai cache classpath tanpa verifikasi ulang, melewati pengecekan file game setelah versi pernah terverifikasi, menyimpan cache pemindaian folder mods, memanaskan versi terpilih di latar belakang, menerapkan flag JVM turbo (G1GC, jeda GC singkat, compressed oops, pre-touch hanya jika RAM perangkat cukup), tweak Mesa (glthread, mode present mailbox) dan afinitas big core, menaikkan prioritas thread game, serta menghapus cache shader dan log lama secara senyap (tidak pernah menyentuh save atau mod). Default mati; mati = perilaku standar
- Jika game keluar dengan error saat Experimental Mode aktif, layar crash menampilkan opsi "Matikan Experimental Mode dan coba lagi"
- Paket ikon garis tipis baru dan bar Pengaturan yang lebih ringkas (hanya kategori yang terbuka menampilkan namanya)
- Urutan Pengaturan disusun menurut frekuensi pakai: Game, Renderer, Kontrol, Gamepad, Manajer Kontrol, Manajer Java, Launcher, Tentang. Pengaturan kini dibuka di Game
- Ikon baru di rail samping, kategori Download, tab dan aksi Menu Game

### Diperbaiki
- Tips crash menampilkan teks "${ctx.javaVersion}" alih-alih versi Java
- "Download Server Error" palsu pada log yang hanya memuat angka "502" atau "504"
- Tips "Multiple Recipe Mods" dan Create/Flywheel palsu karena id mod cocok dengan sebagian id lain
- Layar crash bisa membeku saat log besar dianalisis (kini dikerjakan di latar belakang)
- Proxy TouchController tetap aktif setelah mod dihapus
- Kemungkinan crash saat perangkat tidak melaporkan ekstensi EGL

### Diubah
- "-Xshare:auto" kini hanya diterapkan oleh Experimental Mode (memang default JVM)
