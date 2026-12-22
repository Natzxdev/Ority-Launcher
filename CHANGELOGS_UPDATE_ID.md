# Ority Launcher 1.2.2

### Diubah
- Launcher kini selalu dalam mode gelap. Pengaturan Mode Gelap dihapus, jadi tidak ada lagi mode terang maupun "ikuti sistem"
- Mode Liquid Glass kini aktif secara default untuk instalasi baru (tetap bisa dimatikan di Pengaturan > Launcher)
- Manajer Akun didesain ulang: panggung setinggi layar dengan doll skin 3D di kiri, serta tombol tambah / ekspor / impor di atas daftar akun di kanan
- Version Manager didesain ulang: chip folder game dengan menu, pil kategori, dan grid kartu versi dengan lencana aktif
- Menu Tugas didesain ulang menjadi dock melayang dengan cincin progres gradient; layar loading game baru dengan titik mengorbit dan garis meluncur
- AI Crash Analyzer: saat game crash, AI (Gemini, lalu Groq, lalu FreeModel sebagai cadangan) mencari penyebab sebenarnya dan memberi perbaikan satu ketukan: pasang mod yang tepat, nonaktifkan mod bermasalah, buka pengaturan Renderer, Game, atau Java. Detail crash mentah diganti dengan ini. API key sendiri bisa diatur di Pengaturan > Launcher
- Renderer otomatis: opsi "Otomatis" baru di Pengaturan > Renderer, kini jadi default. Memilih renderer terbaik untuk HP dan versi game kamu serta mengatur profil MobileGlues yang aman
- Menu dalam game didesain ulang jadi dua kartu (navigasi dan konten), ringan untuk FPS
- Dialog instalasi didesain ulang sebagai linimasa langkah dengan bar progres keseluruhan
- Game lebih mulus: log game dikirim per batch, baris log memakai ring buffer, UI launcher istirahat dan memori gambar dilepas saat game berjalan
- Warna gradien kustom kini bisa dipilih dengan pemilih warna (ketuk titik warna), selain mengetik hex
- Mode Vulkan: saklar di atas Perender Global menjalankan game dengan Vulkan (Zink) agar lebih lancar di versi Minecraft apa pun, otomatis kembali normal jika HP tidak mendukung Vulkan
- AI Crash Analyzer kini jadi satu-satunya detail crash: pesan umum dan analisis lokal dihapus, tombol Salin log tetap ada jika AI salah. Alasan asli provider gagal kini ditampilkan, bukan error server umum
- Area sentuh hotbar (Adaptif) kini mengikuti hotbar Minecraft asli: 182x22 piksel GUI, opsi Skala GUI, Force Unicode Font, dan skala resolusi, jadi tetap pas saat salah satunya berubah
- Menu dalam game: tombol X baru di samping Paksa Keluar (ketuk di luar menu tetap menutup menu)
- Rekaman layar kini disimpan sebagai Ority Recordings (rekaman lama di Zeryth Recordings tetap terdaftar)
- Tentang > Pustaka kini mencantumkan font Chakra Petch (SIL Open Font License 1.1)
- Percepatan zero-risk, semuanya gagal-diam: pre-warm endpoint Mojang untuk akun online, arsip CDS opsional (hanya -Xshare:auto), prioritas thread sentuh dan prioritas latar untuk pengirim log, perapian properti JVM yang aman, pembersihan argumen JVM ganda, dan cache ukuran dan waktu ubah agar file game yang tidak berubah tidak di-hash lagi
- Build rilis melewati output logcat debug dan menjaga StrictMode tetap mati
