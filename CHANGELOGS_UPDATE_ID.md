# Ority Launcher 1.0.1

### Baru
- Menu in-game didesain ulang: Menu Game dibuka dengan tiga aksi cepat (Force Close, Log Output, Screen Recorder), sisanya dikelompokkan di Overlay dan Tampilan
- Menu kontrol dikelompokkan ulang jadi Input, Tata letak, Tampilan, dan Performa, dengan teks rata kiri dan kartu yang lebih bulat
- Beranda: pil akun satu baris di kiri atas (ketuk untuk ganti atau tambah akun)
- Beranda: tombol Latest log di samping tombol Tentang (i)
- Beranda: instance aktif tampil besar di kanan bawah dengan tombol Launch yang ringkas
- Halaman Tentang dengan menu samping: Ringkasan, Yang baru, Pustaka, dan GPL-3.0
- Pengaturan dan layar opsi lain didesain ulang: kartu berkelompok yang lebih tenang dengan pemisah tipis, sudut luar lebih bulat, hierarki ukuran dan ketebalan font yang lebih jelas, serta jarak antar kelompok yang lebih lega
- Pemberitahuan pembaruan didesain ulang: menampilkan versi baru dan versi saat ini, ukuran unduhan, peringatan data seluler, dan catatan rilis dari GitHub

### Diperbaiki
- Ganti latar launcher langsung menampilkan gambar baru, dan impor yang gagal tidak menghapus latar yang sedang dipakai
- Pesan error CurseForge tidak lagi menampilkan "%s" mentah
- Menu samping di halaman Tentang sekarang bisa digeser
- Beranda ditata sesuai desain dan kini menyesuaikan ukuran layar apa pun, tidak menabrak status bar dan cutout, dengan area sentuh minimum lebih besar dan teks versi yang lebih jelas
- Tombol Latest log selalu merespons; kalau belum ada log, ada pemberitahuan
- Tanpa versi terinstal, beranda menampilkan kondisi kosong dan tombolnya membuka halaman pasang versi, bukan menjalankan game
- Liquid glass nonaktif sekarang tampil jelas berbeda dari saat aktif
- Pencarian mod dan resource tidak lagi menunggu 30 detik pada sumber yang macet sebelum mencoba sumber berikutnya, dan keluar dari halaman langsung menghentikan pencarian
- APK sedikit lebih kecil: metadata alat build yang tidak pernah dipakai saat berjalan tidak lagi disertakan
- Startup lebih cepat: layar loading kini menjalankan pengecekannya di luar thread utama dan secara paralel, serta memuat renderer dan plugin selagi loading berjalan, bukan sesudahnya

### Unggulan
- Ringan: tanpa blur, animasi singkat, dan classpath game yang di-cache
- Tema gradien: Biru (bawaan), Pink, Ungu, Hijau, Kuning, dan gradien 3 warna kustom
- Tombol gradien dan mode liquid glass yang bersih
- Rail samping ramping hanya ikon dan kategori pengaturan sebagai tab di atas
- Splash screen hitam, animasi loading cincin, dan cincin Ority sebagai tombol menu in-game
- Login Microsoft berfungsi di rilis resmi

### Dihapus
- Pelacakan waktu bermain dan statistik
- Kartu panel gambar, log game langsung, dan changelog di beranda (changelog pindah ke Tentang)
