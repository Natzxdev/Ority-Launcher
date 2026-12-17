# Ority Launcher 1.1.1

### Baru
- Perekam Layar: menekannya di Menu Game kini membuka menu pilihan dulu - resolusi (sama seperti game, 480p, 720p, 1080p, 1440p), FPS (24, 30, 60), kualitas (rendah, sedang, tinggi), dan audio (tanpa audio, mikrofon, atau audio game). Pilihan yang sama ada di Pengaturan > Game
- Perekam Layar bisa merekam audio di dalam game saja (Android 10+, meminta izin tangkap layar setiap kali mulai merekam)
- Layar crash menjelaskan penyebabnya (mod hilang, versi mod salah, error renderer, memori habis, Java salah) sesuai bahasa launcher, dengan tombol unduh mod hilang dari Modrinth sekali tap (file lama disimpan di mods_backup) dan detail log yang bisa dibuka
- Tombol Saluran WhatsApp di halaman Tentang untuk info pembaruan dan pengumuman
- Tombol on/off, radio button, checkbox, dan chip pilihan di Pengaturan dan seluruh launcher kini berwarna gradien saat aktif, mengikuti warna gradien dan warna kustom pilihanmu
- Saat nonaktif, kontrol ini mengikuti mode Liquid Glass (kaca bening dengan garis tepi tipis), atau permukaan solid jika Liquid Glass mati
- Pengaturan MobileGlues kini sesuai MobileGlues 2.0: opsi multi-draw memakai pengaturan baru "multidrawOrder"

### Diubah
- Promosi server Ority (IP, port, tombol Salin IP dan Website) dihapus dari halaman Tentang

### Diperbaiki
- Merekam tidak lagi menurunkan FPS game sebanyak sebelumnya: frame langsung diskalakan ke ukuran rekaman, thread perekam berprioritas rendah, dan laju frame stabil
- Pengaturan MobileGlues yang ditulis MobileGlues sendiri (nilai teks) tidak lagi hilang saat disimpan dari launcher
