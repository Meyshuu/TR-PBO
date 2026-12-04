# Materi Presentasi Aplikasi Tiket Bus

Materi ini menggantikan versi sebelumnya dan dibagi untuk empat presenter: dua membahas frontend Swing dan dua membahas backend SQLite. Nomor baris mengacu pada source saat ini; buka tautan lalu gunakan **Ctrl+G** untuk menuju ke baris tersebut. Kode GUI Builder di `TiketBusFrame.java` sebaiknya diedit melalui NetBeans Design, bukan diubah manual.

## Orang 1 — Frontend: jendela dan komponen GUI

**Fokus:** bagaimana aplikasi dimulai dan bagaimana layar disusun.

| File dan baris | Fungsi | Penjelasan kode |
|---|---|---|
| [`App.java`](../src/main/java/id/tiketbus/App.java#L12), baris 12-19 | `main()` | Menjalankan pembuatan GUI pada Swing Event Dispatch Thread, memilih Look and Feel sistem, membuat `Database`, lalu menampilkan `TiketBusFrame`. Jika inisialisasi gagal, aplikasi menampilkan dialog error. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L37), baris 37-52 | Konstruktor JFrame | Konstruktor tanpa argumen menyiapkan tampilan untuk preview NetBeans tanpa membuka database. Konstruktor berparameter menghubungkan database, memasang event, lalu memuat data awal. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L54), baris 54-66 | `initializeTableModels()` | Membuat kolom tabel member, perjalanan, dan rekap admin. Model tabel dibuat tidak dapat diedit langsung; spinner kapasitas dibatasi dari 1 sampai 1000. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L511), baris 511-771 | `initComponents()` dan deklarasi komponen | Membentuk tab Member dan Admin, panel form, tombol, tabel, dan susunan layout. Nilai `setColumns(...)` menentukan lebar awal field teks. |
| [`TiketBusFrame.form`](../src/main/java/id/tiketbus/TiketBusFrame.form) | Metadata NetBeans | Menyimpan informasi komponen dan layout agar pasangan form dapat dibuka dan diedit melalui NetBeans GUI Builder. |

**Alur tampil:** `App.main()` -> `Database` -> `TiketBusFrame` -> `setVisible(true)`.

**Contoh narasi:**
> "Bagian frontend dibangun dengan Java Swing. `App` hanya menjadi titik awal, sedangkan `TiketBusFrame` menampilkan tab member dan admin. NetBeans menyimpan rancangan visual pada pasangan file `.java` dan `.form`; model tabel mengatur kolom, sedangkan `initComponents()` membentuk komponen dan layout."

**Demo:** tunjukkan `App.main()`, tab Member/Admin, tabel, lalu jelaskan pasangan `TiketBusFrame.java` dan `.form` di NetBeans.

## Orang 2 — Frontend: event, alur pengguna, dan validasi

**Fokus:** bagaimana klik tombol mengaktifkan fungsi dan bagaimana aplikasi memberi respons.

| File dan baris | Fungsi | Penjelasan kode |
|---|---|---|
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L68), baris 68-94 | `connectActions()` | Menghubungkan tombol ke handler, misalnya tombol pesan ke `bookTicket()`. Listener tab meminta login sebelum tab admin dibuka; pemilihan baris perjalanan mengisi form admin. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L97), baris 97-130 | `loginAdmin()` | Membuka dialog username/password, meminta verifikasi ke backend, menyimpan status login jika valid, dan membersihkan array password setelah digunakan. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L203), baris 203-237 | `registerMember()` dan `updateProfile()` | Memeriksa input wajib, menyiapkan profil member, lalu meminta backend menyimpan atau memperbarui profil. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L239), baris 239-289 | `bookTicket()`, `rescheduleTicket()`, `cancelTicket()` | Mengambil pilihan dari komponen UI, meminta kursi yang tersedia, memanggil fungsi database, lalu memuat ulang daftar dan riwayat. Pembatalan meminta konfirmasi dan tanpa refund. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L331), baris 331-357 | `readTripForm()` dan `parseDeparture()` | Memeriksa data perjalanan, mem-parsing harga dan waktu, menolak nilai wajib kosong, harga tidak positif, dan tanggal/waktu yang tidak valid. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L359), baris 359-407 | Fungsi `refresh...()` | Meminta data terbaru ke database dan mengisi ulang pilihan perjalanan serta tabel member/admin setelah perubahan. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java#L482), baris 482-493 | `run()` dan `message()` | Menangani error SQL/validasi dengan dialog error dan menampilkan pesan berhasil/informasi kepada pengguna. |

**Contoh narasi:**
> "Frontend tidak menjalankan SQL secara langsung. `connectActions()` menghubungkan tombol dengan handler. Handler membaca pilihan dan input, memanggil `Database`, lalu memperbarui tabel. Jika input salah atau database menolak perubahan, `run()` menampilkan alasan melalui dialog."

**Demo:** daftar member dengan nomor telepon, pilih perjalanan dan pesan kursi, kemudian tunjukkan riwayat. Coba pula berpindah ke tab Admin sebelum login.

## Orang 3 — Backend: koneksi, skema, autentikasi, dan perjalanan

**Fokus:** bagaimana data disimpan serta bagaimana admin mengelola perjalanan.

| File dan baris | Fungsi | Penjelasan kode |
|---|---|---|
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L20), baris 20-49 | Record data dan konstruktor | `Trip`, `Member`, dan `Booking` menjadi bentuk data yang dipakai UI. Konstruktor memuat driver SQLite dan menyiapkan database. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L52), baris 52-58 | `connect()` | Membuka koneksi JDBC ke `bus_ticket.db` dan mengaktifkan foreign key SQLite pada koneksi tersebut. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L60), baris 60-121 | `initialize()` | Membuat tabel member, perjalanan, booking, admin, dan index. Jika belum ada, fungsi ini juga membuat admin demo dan data perjalanan awal. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L143), baris 143-200 | Admin dan password | Membuat akun default hanya saat belum ada admin. Password disimpan sebagai hash PBKDF2 dengan salt, lalu diverifikasi saat login; bukan disimpan sebagai teks biasa. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L203), baris 203-260 | Autentikasi dan pengelolaan admin | `authenticateAdmin()`, `createAdmin()`, dan `deleteAdmin()` menjalankan pemeriksaan dan perubahan akun dengan parameter SQL. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L303), baris 303-359 | Perjalanan | `getTrips()` membaca jadwal. `saveTrip()` membuat atau memperbarui perjalanan dan mencegah kapasitas memotong kursi aktif. `deleteTrip()` menolak penghapusan jika masih ada riwayat booking terkait. |

**Contoh narasi:**
> "Backend pada proyek ini bukan server terpisah. Kelas `Database` berjalan di aplikasi yang sama dan menjadi lapisan penyimpanan SQLite. SQL berparameter mencegah input form disambungkan langsung ke query. Aturan penting juga diperiksa di backend, bukan hanya dipercayakan kepada tampilan."

**Demo:** tunjukkan tabel pada `initialize()`, record `Trip`, dan proses simpan perjalanan. Akun demo pada database baru adalah `admin` / `admin123`.

## Orang 4 — Backend: member, kursi, transaksi, dan riwayat

**Fokus:** aturan bisnis saat member memilih kursi, memesan, mengubah jadwal, dan membatalkan.

| File dan baris | Fungsi | Penjelasan kode |
|---|---|---|
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L263), baris 263-281 | `availableSeats()` dan `validateSeat()` | Membuat daftar kursi kosong sesuai kapasitas dan memvalidasi ulang kursi saat perubahan disimpan. Index unik juga mencegah kursi aktif yang sama dipesan dua kali. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L376), baris 376-417 | Profil member | `findOrCreateMember()` mencari profil berdasarkan nomor telepon, membuat profil jika belum ada, dan `updateMember()` menyimpan perubahan profil. Nomor telepon bukan autentikasi dengan password. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L419), baris 419-449 | `book()` | Memvalidasi perjalanan dan kursi, menyimpan booking beserta snapshot harga dan waktu, lalu melakukan commit. Jika proses gagal, perubahan di-rollback. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L451), baris 451-479 | `reschedule()` | Memvalidasi kursi tujuan dan memperbarui perjalanan/kursi dalam transaksi. Snapshot harga berubah bila booking pindah ke perjalanan dengan harga berbeda. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L498), baris 498-516 | `occupiedSeats()` | Membaca kursi yang sudah terpakai untuk perjalanan; status selain `AKTIF` tidak mengunci kursi. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java#L518), baris 518-550 | `cancel()` dan `getBookings()` | Pembatalan mengubah status menjadi `DIBATALKAN`, bukan menghapus baris transaksi. Riwayat dapat dibaca untuk satu member atau seluruh member. |

**Contoh narasi:**
> "Daftar kursi yang terlihat di layar hanya membantu pemilihan. Backend tetap memvalidasi ulang kursi supaya data tetap benar. Booking disimpan dalam transaksi; jika gagal, perubahan dibatalkan. Pesanan yang dibatalkan tetap muncul di riwayat, tetapi kursinya dapat dipakai kembali dan tidak ada refund."

**Demo:** pesan satu kursi, periksa riwayat, ubah jadwal, lalu batalkan dan tunjukkan bahwa status berubah sementara catatan booking tetap ada.

## Ringkasan alur sistem

```text
Pengguna -> TiketBusFrame (frontend Swing) -> Database (backend aplikasi)
                                      -> JDBC -> SQLite: bus_ticket.db
```

Jalankan proyek dengan `mvn compile exec:java`. Untuk melihat penjelasan arsitektur dan pengujian lebih lengkap, lanjutkan ke [Wiki aplikasi](wiki.md).
