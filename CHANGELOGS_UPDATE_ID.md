# Ority Launcher 1.2.2

### Diubah
- Launcher kini selalu dalam mode gelap. Pengaturan Mode Gelap dihapus, jadi tidak ada lagi mode terang maupun "ikuti sistem"
- Mode Liquid Glass kini aktif secara default untuk instalasi baru (tetap bisa dimatikan di Pengaturan > Launcher)
- Manajer Akun didesain ulang: daftar akun di kiri, panggung profil di kanan berisi doll skin dan aksi berlabel untuk akun yang dipilih
- Version Manager didesain ulang: chip folder game dengan menu, pil kategori, dan grid kartu versi dengan lencana aktif
- Menu Tugas didesain ulang menjadi dock melayang dengan cincin progres gradient; layar loading game baru dengan titik mengorbit dan garis meluncur
- AI Crash Analyzer: saat game crash, AI (Gemini, lalu Groq, lalu FreeModel sebagai cadangan) mencari penyebab sebenarnya dan memberi perbaikan satu ketukan: pasang mod yang tepat, nonaktifkan mod bermasalah, buka pengaturan Renderer, Game, atau Java. Detail crash mentah diganti dengan ini. API key sendiri bisa diatur di Pengaturan > Launcher
- Renderer otomatis: opsi "Otomatis" baru di Pengaturan > Renderer, kini jadi default. Memilih renderer terbaik untuk HP dan versi game kamu serta mengatur profil MobileGlues yang aman
- Menu dalam game didesain ulang jadi dua kartu (navigasi dan konten), ringan untuk FPS
- Dialog instalasi didesain ulang sebagai linimasa langkah dengan bar progres keseluruhan
- Game lebih mulus: log game dikirim per batch, baris log memakai ring buffer, UI launcher istirahat dan memori gambar dilepas saat game berjalan
- Warna gradien kustom kini bisa dipilih dengan pemilih warna (ketuk titik warna), selain mengetik hex
- Mode Vulkan: saklar di atas Perender Global menjalankan game dengan Vulkan (Zink) agar lebih lancar di versi Minecraft apa pun, otomatis kembali normal jika HP tidak mendukung Vulkan
