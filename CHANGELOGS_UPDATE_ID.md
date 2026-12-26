# Ority Launcher 1.2.3

### Ditambahkan
- Tab Eksperimental baru di Pengaturan: Mode Experimental dipindah ke sana, plus opsi meminta refresh rate tertinggi ke HP kamu
- AI Crash Analyzer kini punya penyedia cadangan tambahan: kalau satu sibuk atau kuotanya habis, otomatis lanjut ke berikutnya, dan model murah yang cepat dipilihkan otomatis
- Wallpaper default baru (sakura malam) untuk instalasi baru. Wallpaper kamu yang sekarang tidak berubah
- Editor Kontrol: tombol menu melayang kini berupa Ority ring
- Editor Kontrol: joystick kini bisa langsung diaktifkan dari editor (dialog "Tidak bisa membuat joystick?" punya tombol untuk mengaktifkannya)
- AI Auto Custom JVM: tombol di Pengaturan Game yang membuat argumen JVM sesuai HP kamu, bisa dipakai sekali tiap 90 jam. Ada pilihan Hemat, Sedang, atau Performa. Hasilnya dikunci supaya tidak terubah tanpa sengaja

### Diubah
- Tampilan dan sentuhan lebih ringan: scroll, tekan tombol, dan animasi berulang kini jauh lebih hemat kerja per frame, dengan animasi yang sama seperti sebelumnya. Tampilan RAM di dalam game tidak lagi membaca memori di thread utama
- Tentang > Pustaka kini mencantumkan jauh lebih banyak komponen yang dipakai launcher
- Mode Experimental: penalaan kelancaran lebih kuat, dan peluncuran berikutnya lebih aman kalau game dimatikan paksa
- Menu Editor Kontrol didesain ulang dengan tampilan kaca Ority dan aksen gradien, tetap enak dipakai
- Dialog daftar tampilan kontrol kini bergaya liquid glass dengan animasi yang ringan dan halus
- Pengelola File dan Rekaman kini punya animasi masuk yang halus seperti halaman lain
- Pengaturan > Launcher: kartu analisis AI dan API key sendiri kini tepat di bawah Bagikan Log Launcher, dan tulisan urutan penyedia menjadi "Gemini → Groq dan cadangan lainnya"
- Tentang: Zalith Launcher 2 Plus dan Zalith Launcher 2 dipindah ke Ucapan Terima Kasih, dan dialog "Tentang Launcher" kini cukup menyebut Ority Launcher dibuat oleh Natzxdev, berbasis Zalith Launcher 2 Plus yang berbasis Zalith Launcher 2
- Pengaturan "Tema Warna" yang tidak berguna dihapus
- Lebih cepat dan mulus, semuanya gagal-diam: ukuran heap awal disamakan dengan heap maksimum, classpath versi yang sudah di-resolve disimpan di RAM selama sesi, dashboard memanaskan file game ke cache sistem saat diam (langsung dibatalkan saat Play ditekan atau pindah halaman), thread game berjalan di prioritas display, dan tampilan log diperbarui paling cepat sekali per detik

### Diperbaiki
- Runtime Java bawaan yang sudah terpasang tapi tidak terbaca lagi (crash: "arch is null") kini diekstrak ulang saat launcher dibuka berikutnya
- Perbaikan crash AI (pasang mod yang tepat / nonaktifkan mod bermasalah) kini memakai folder mods dari versi yang crash, bukan folder .minecraft bersama
