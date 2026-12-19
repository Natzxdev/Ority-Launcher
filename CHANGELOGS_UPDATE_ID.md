# Ority Launcher 1.2.1

### Baru
- Skin kamu kini berdiri di layar home sebagai doll 3D beranimasi, tepat di atas instance aktif, dengan latar transparan (tanpa kartu)

### Diperbaiki
- Experimental Mode membuat game crash di banyak perangkat. Kini tidak lagi memaksa compiler C1 saja, mematikan verifikasi bytecode, tuning G1, pre-touch heap, versi OpenGL tetap, atau present mode tetap. Bagian yang aman tetap ada: cache pengecekan file game, cache folder mods, pre-warm di latar belakang, prioritas thread, dan afinitas big core
- Ikon Pengaturan di rail samping mirip matahari, kini roda gigi
- Tab Pengaturan menampilkan namanya lagi (1.2.0 menyembunyikan nama sampai tab ditekan), dan ikon tab Game kini roket, bukan bintang
- Label menu samping di home terpotong ("Pengat..."), menu kini lebih lebar dan nama panjang diakhiri "..."
- Pindah halaman terasa lag atau tersendat sebentar. Kini halaman lama memudar dulu lalu halaman baru muncul (fade yang sama, total waktu sama), animasi ukuran dihapus, dan doll skin di home dimuat setelah halaman tampil
