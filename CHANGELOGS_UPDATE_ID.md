# Ority Launcher 1.1.1

### Baru
- Perekam Layar: pilih resolusi (sama seperti game, 480p, 720p, 1080p, 1440p), FPS (24, 30, 60), dan kualitas (rendah, sedang, tinggi) di Pengaturan > Game
- Perekam Layar kini bisa merekam audio: mikrofon, atau audio game itu sendiri (Android 10+, meminta izin tangkap layar setiap kali mulai merekam)
- Layar crash kini menjelaskan penyebabnya (mod hilang, versi mod salah, error renderer, memori habis, Java salah) dalam bahasamu, dengan tombol unduh mod hilang dari Modrinth sekali tap (file lama disimpan di mods_backup) dan detail log yang bisa dibuka
- Tombol Saluran WhatsApp di halaman Tentang untuk info pembaruan dan pengumuman (https://channel.ority.site)

### Diperbaiki
- Perekam tidak lagi membocorkan handle file keluaran dan memakai ulang satu buffer frame, bukan membuat baru tiap frame
- Laju frame perekam tidak lagi melorot di bawah FPS yang dipilih

---

# Ority Launcher 1.1.0

### Baru
- Font Chakra Petch di seluruh launcher (log, catatan perubahan, lisensi, dan kode tetap memakai font sistem agar mudah dibaca)
- Tampilan FPS dan RAM di dalam game didesain ulang: titik status untuk FPS dan bar RAM gradien yang tipis
- Popup loading "game sedang berjalan" didesain ulang, tanpa memengaruhi kecepatan loading
- Menu in-game didesain ulang: Menu Game dibuka dengan tiga aksi cepat (Force Close, Log Output, Screen Recorder), sisanya dikelompokkan di Overlay dan Tampilan; menu kontrol dikelompokkan jadi Input, Tata letak, Tampilan, dan Performa
- Daftar akun, kategori unduhan, dan pengelola file mengikuti tema gradien, bukan warna polos
- Beranda: pil akun di kiri atas, Latest log dan Tentang di kanan atas, instance aktif dengan tombol Launch ringkas di kanan bawah; menyesuaikan ukuran layar apa pun dan tidak menabrak status bar maupun cutout
- Halaman Tentang dengan menu samping: Ringkasan, Yang baru, Pustaka, dan GPL-3.0
- Pemberitahuan pembaruan didesain ulang: menampilkan versi baru dan versi saat ini, ukuran unduhan, peringatan data seluler, dan catatan rilis dari GitHub
- Pengaturan dan layar opsi lain: kartu berkelompok yang lebih tenang dengan pemisah tipis dan hierarki teks yang lebih jelas
- Pengaturan kini punya panel samping yang tenang untuk kategorinya, bukan tab di atas
- Daftar akun dan daftar versi: entri aktif diberi bingkai dan semburat gradien tema
- Slider, lencana nilainya, dan tombol Run Benchmark mengikuti tema gradien
- Tombol Multiplayer pindah dari rail samping ke kanan atas, di sebelah Latest log
- Liquid glass sedikit lebih gelap, jadi teks tetap mudah dibaca di wallpaper yang terang

### Diperbaiki
- Startup tidak lagi berkedip: logo splash tetap sama ukurannya dan beranda memunculkan wallpaper dengan transisi halus
- Tab Pengaturan kini mengikuti saklar liquid glass
- Dialog editor kontrol kini solid, jadi tombol di belakangnya tidak lagi tembus ke teks dan slider
- Ganti latar launcher langsung menampilkan gambar baru, dan impor yang gagal tidak menghapus latar yang sedang dipakai
- Teks yang belum diterjemahkan: bahasa Indonesia kini lengkap, dan layar-layar milik launcher diterjemahkan ke 14 bahasa lain
- Tombol Latest log selalu merespons; kalau belum ada log, ada pemberitahuan
- Tanpa versi terinstal, beranda menampilkan kondisi kosong dan tombolnya membuka halaman pasang versi, bukan menjalankan game
- Liquid glass nonaktif sekarang tampil jelas berbeda dari saat aktif
- Startup lebih cepat: layar loading menjalankan pengecekan di luar thread utama dan secara paralel, serta memuat renderer dan plugin selagi loading berjalan
- Pencarian mod dan resource tidak lagi menunggu 30 detik pada sumber yang macet sebelum mencoba sumber berikutnya
- Pesan error CurseForge tidak lagi menampilkan "%s" mentah
- Menu samping di halaman Tentang sekarang bisa digeser
- Cache kelas game lebih ketat: dibuang dan dibuat ulang jika ada keraguan (library berubah, jar hilang, file tidak terbaca) tanpa menampilkan error
- Pengelola file: kolom pencarian tidak lagi menciut jadi huruf bertumpuk, dan ukuran tidak lagi menampilkan angka dua kali
- Tampilan RAM di dalam game kembali ringkas (sebelumnya melebar sepanjang layar)
- Font baru kini juga dipakai di beranda, tombol, dan label yang sebelumnya masih memakai font sistem
- Daftar terasa lebih mulus saat disentuh: animasi muncul per item yang berjalan di setiap baris dihapus
- Dialog kredit tidak lagi menulis Star1xr sebagai pembuat Ority Launcher: Natzxdev tertulis sebagai pembuatnya, sedangkan Star1xr dan MovTery sebagai pembuat versi Zalith Launcher yang menjadi dasarnya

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
