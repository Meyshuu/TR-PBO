# Empat Materi Presentasi Aplikasi Tiket Bus

Setiap bagian dapat dibawakan oleh satu orang. Nomor baris mengacu pada source saat ini; buka tautan lalu gunakan **Ctrl+G** untuk menuju ke baris tersebut. Jangan mengubah bagian generated form secara manual saat mengedit desain di NetBeans.

## Orang 1 — JFrame, GUI Builder, dan launcher

**Fokus:** struktur tampilan Swing dan bagaimana aplikasi dimulai.

| File dan baris | Fungsi | Penjelasan kode |
|---|---|---|
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L37), baris 37–52 | Konstruktor JFrame | Konstruktor tanpa argumen membuat preview form tanpa membuka database. Konstruktor `TiketBusFrame(Database)` memasang listener dan memuat data untuk aplikasi nyata. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L54), baris 54–66 | `initializeTableModels()` | Membuat kolom tabel member, perjalanan, dan rekap admin; semua model menolak edit langsung. Spinner kapasitas dibatasi dari 1 sampai 1000. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L68), baris 68–94 | `connectActions()` | Menghubungkan tombol ke handler. Listener perubahan tab mencegah tab admin terbuka sebelum autentikasi. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L511), baris 511–771 | `initComponents()` dan deklarasi komponen | Bagian generated membangun tab member/admin, form dan aksi terpisah, tabel pada area tengah, serta tab rekap. Field teks diberi `setColumns(...)` agar ukuran awalnya cukup untuk input; `.form` menyimpan nilai yang sama agar bisa diedit lewat NetBeans Design. |
| [`App.java`](../src/main/java/id/tiketbus/App.java#L12), baris 12–20 | `main()` | Menjalankan pembuatan UI pada Swing Event Dispatch Thread, memilih Look and Feel, membuat `Database`, lalu menampilkan `TiketBusFrame`. |

**Cara menjelaskan:** `TiketBusFrame.java` berisi layar dan event handler. `.form` adalah metadata yang dibaca NetBeans GUI Builder. `App` hanya berfungsi sebagai launcher. Java target proyek tetap 17.

**Contoh narasi:**
> “Aplikasi memakai JFrame Swing. Form memiliki tab Member dan Admin, sementara area admin memiliki tab daftar perjalanan dan rekap. Bagian visual dikelola NetBeans dari pasangan Java dan `.form`; perilaku tombol berada di luar kode generated. Launcher menjalankan semuanya pada thread khusus GUI.”

**Demo:** buka pasangan file form, tunjukkan tab Design setelah kompatibilitas diuji di NetBeans, lalu tunjukkan `connectActions()` dan `App.main()`.

## Orang 2 — Database, keamanan admin, dan bentuk data

**Fokus:** penyimpanan SQLite dan aturan akses akun admin.

| File dan baris | Fungsi | Penjelasan kode |
|---|---|---|
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L20), baris 20–43 | Record dan konstruktor | `Trip`, `Member`, dan `Booking` mewakili data. Konstruktor memuat driver SQLite dan menginisialisasi skema. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L60), baris 60–121 | `initialize()` | Membuat tabel member, perjalanan, booking, admin, index kursi, migrasi skema, akun demo bila diperlukan, dan data perjalanan awal. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L123), baris 123–141 | `migrateBookingPrice()` | Menambahkan kolom `price_paid` pada database lama dan mengisi harga transaksi lama dari harga perjalanan. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L143), baris 143–160 | `ensureDefaultAdmin()` | Membuat `admin` / `admin123` hanya jika belum ada akun admin. Password yang disimpan adalah hash, bukan plaintext. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L162), baris 162–200 | Hash dan autentikasi password | `hashPassword()` membuat salt acak dan hash PBKDF2. `verifyPassword()` membandingkan hasil hash saat login. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L203), baris 203–260 | API akun admin | `authenticateAdmin`, `getOtherAdmins`, `createAdmin`, dan `deleteAdmin` menangani login serta manajemen admin. |

**Konsep kode:** JDBC membuka koneksi; `PreparedStatement` mengisi parameter SQL; try-with-resources menutup koneksi dan query. Database lokal tidak direset saat aplikasi dijalankan kembali.

**Contoh narasi:**
> “Lapisan Database mengelola tabel dan aturan data. Akun demo hanya dibuat jika database belum memiliki admin. Password tidak disimpan sebagai teks biasa: aplikasi menyimpan hash PBKDF2 dengan salt, lalu memverifikasi password saat admin login.”

**Demo:** tunjukkan `initialize()`, tabel admin, dan proses autentikasi. Jangan menampilkan atau mengirim file database pengguna.

## Orang 3 — Fitur member dan kursi

**Fokus:** profil, pilih kursi, pesan tiket, riwayat, ubah jadwal, dan pembatalan.

| File dan baris | Fungsi | Penjelasan kode |
|---|---|---|
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L203), baris 203–236 | `registerMember()` dan `updateProfile()` | Memvalidasi nama/telepon, membuat atau menemukan profil, menyimpan perubahan, dan memperbarui tabel riwayat. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L376), baris 376–415 | `findOrCreateMember()` dan `updateMember()` | Mencari profil dengan nomor telepon, membuat profil bila belum ada, dan menyimpan perubahan data. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L190), baris 190–201 | `chooseSeat()` | Meminta daftar kursi yang tersedia kepada database, lalu menampilkan dialog pilihan kursi eksplisit. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L263), baris 263–316 | `availableSeats()` dan validasi kursi | Menghasilkan nomor kursi kosong sesuai kapasitas dan menolak kursi yang sudah terpakai. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L239), baris 239–272 | `bookTicket()` dan `rescheduleTicket()` | Memastikan member dan pilihan valid, memanggil operasi database dengan ID kursi, lalu memperbarui daftar perjalanan serta riwayat. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L419), baris 419–517 | `book()` dan `reschedule()` | Menjalankan perubahan booking di transaksi. `price_paid` menyimpan harga saat pembelian dan diperbarui bila pindah perjalanan. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L274), baris 274–289 | `cancelTicket()` | Menampilkan konfirmasi, lalu meminta database mengganti status aktif menjadi dibatalkan. Refund tidak dilakukan. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L518), baris 518–550 | `cancel()` dan `getBookings()` | Menyimpan status pembatalan dan mengambil riwayat member atau semua transaksi untuk admin. |

**Alur yang didemokan:** daftar/masuk member → pilih perjalanan → pilih kursi → pesan → periksa riwayat → batalkan. Kursi yang dibatalkan dapat digunakan lagi, tetapi catatan transaksi tetap tersimpan.

**Contoh narasi:**
> “Member memilih nomor kursi dari hasil `availableSeats()`. Database tetap memvalidasi kursi ketika booking disimpan supaya dua pesanan tidak memakai kursi yang sama. Pemesanan berada dalam transaksi. Pembatalan hanya mengubah status sehingga riwayat tidak hilang.”

## Orang 4 — Admin CRUD dan validasi

**Fokus:** pengelolaan perjalanan, rekap transaksi, dan input tidak valid.

| File dan baris | Fungsi | Penjelasan kode |
|---|---|---|
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L97), baris 97–143 | Login/logout admin | `loginAdmin()` memeriksa username/password; `logoutAdmin()` menutup sesi dan kembali ke tab member. `connectActions()` juga mengunci tab admin sebelum login. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L145), baris 145–188 | `addAdmin()` dan `removeAdmin()` | Membuat atau menghapus akun admin lain setelah konfirmasi; password input dibersihkan dari array karakter setelah digunakan. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L292), baris 292–330 | `createTrip()`, `updateTrip()`, `deleteTrip()` | Memanggil operasi CRUD perjalanan dan memperbarui tabel/daftar pilihan setelah data berubah. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L331), baris 331–352 | `readTripForm()` | Memeriksa input wajib, parsing waktu `yyyy-MM-dd HH:mm`, memastikan harga positif, dan membentuk data perjalanan. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L354), baris 354–357 | `parseDeparture()` | Memakai resolver strict supaya tanggal kalender yang mustahil, seperti 30 Februari, ditolak alih-alih dinormalisasi. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L318), baris 318–375 | `saveTrip()` dan `deleteTrip()` | Menyimpan perjalanan baru/perubahan, mencegah kapasitas memotong kursi aktif, dan menolak hapus perjalanan yang punya riwayat pesanan. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L359), baris 359–428 | Refresh tabel | Mengambil perjalanan dan booking dari database, lalu memasukkan record ke model tabel. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L433), baris 433–478 | Pemeriksaan pilihan dan `required()` | Memastikan tabel memiliki baris terpilih dan input tidak kosong sebelum dipakai. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L482), baris 482–493 | `run()` dan `message()` | Menampilkan error database/validasi maupun informasi kepada pengguna melalui dialog. |

**Aturan yang dapat didemokan:** waktu salah, harga bukan angka, harga nol/negatif, belum memilih perjalanan, atau mencoba menghapus perjalanan yang punya pesanan.

**Contoh narasi:**
> “Form admin divalidasi sebelum perubahan dikirim ke database. ID nol berarti perjalanan baru, sedangkan ID yang dipilih berarti update. Database juga menerapkan aturan penting seperti melarang kapasitas lebih kecil dari kursi aktif dan melarang penghapusan perjalanan yang sudah memiliki booking.”

**Demo:** login admin demo → tambah perjalanan valid → pilih baris untuk mengubah → coba input tanggal/harga tidak valid → buka rekap transaksi.

## Catatan penutup

Gunakan Java 17 dan Maven. Uji perubahan yang menambah atau membatalkan booking di salinan proyek/database, bukan database utama. Kompatibilitas Design view harus dikonfirmasi langsung dengan membuka `TiketBusFrame.java` di NetBeans 31.
