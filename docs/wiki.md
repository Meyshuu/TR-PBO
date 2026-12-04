# Wiki Aplikasi Reservasi Tiket Bus

## 1. Gambaran umum

Aplikasi desktop ini mengelola jadwal perjalanan bus dan pemesanan tiket dengan Java Swing dan SQLite.

- **Member:** membuat atau menemukan profil dari nomor telepon, mengubah profil, memilih perjalanan/kursi, memesan tiket, melihat riwayat, mengubah jadwal, dan membatalkan pesanan tanpa refund.
- **Admin:** login, menambah atau menghapus akun admin lain, mengelola data perjalanan, dan melihat rekap transaksi.
- Tab Admin meminta login. Database baru menyediakan akun demo `admin` / `admin123`.

Pembayaran tidak diproses oleh layanan eksternal. Pembatalan mengubah status transaksi, tidak menghapus riwayat dan tidak mengembalikan dana.

## 2. Arsitektur frontend dan backend

Frontend dan backend berada dalam satu aplikasi Java desktop; tidak ada server REST terpisah. Frontend menampilkan Swing GUI serta menangani input dan event. Backend adalah kelas `Database`, yang menyimpan data dan menegakkan aturan bisnis melalui JDBC dan SQLite.

```text
App.main()
    -> TiketBusFrame (frontend Swing)
        -> event handler membaca input dan pilihan
            -> Database (backend / aturan bisnis)
                -> JDBC -> SQLite: bus_ticket.db
            <- hasil data / status
        <- tabel dan pesan UI diperbarui
```

### Struktur berkas utama

| File | Tanggung jawab |
|---|---|
| [`App.java`](../src/main/java/id/tiketbus/App.java) | Launcher: memilih Look and Feel, membuat database dan JFrame pada Swing Event Dispatch Thread. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java) | Frontend: komponen Swing, event listener, validasi input, handler member/admin, dan pembaruan model tabel. |
| [`TiketBusFrame.form`](../src/main/java/id/tiketbus/TiketBusFrame.form) | Metadata komponen dan layout NetBeans GUI Builder; harus tetap dipasangkan dengan file `.java`. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java) | Backend: skema SQLite, akses data, autentikasi admin, aturan kursi, transaksi booking, dan riwayat. |
| [`FormMetadataContractTest.java`](../src/test/java/id/tiketbus/FormMetadataContractTest.java) | Pemeriksaan mandiri kontrak komponen antara metadata `.form` dan source Java. |
| [`DepartureDateValidationTest.java`](../src/test/java/id/tiketbus/DepartureDateValidationTest.java) | Pemeriksaan mandiri parsing tanggal/waktu keberangkatan. |
| [`pom.xml`](../pom.xml) | Konfigurasi Maven, target Java 17, dependensi SQLite JDBC, dan launcher `id.tiketbus.App`. |

Materi penjelasan per presenter tersedia di [Materi presentasi](materi-presentasi.md).

## 3. Frontend: tampilan dan interaksi

### Launcher dan lifecycle JFrame

[`App.main()`](../src/main/java/id/tiketbus/App.java#L12) membuat komponen pada Swing Event Dispatch Thread, memilih Look and Feel sistem, membuat `Database`, lalu menampilkan `TiketBusFrame`. Jika startup gagal, error ditampilkan melalui dialog Swing.

[`TiketBusFrame`](../src/main/java/id/tiketbus/TiketBusFrame.java#L37) memiliki konstruktor tanpa argumen untuk preview GUI Builder yang tidak membuka database. Konstruktor berparameter menghubungkan database, memasang event, dan memuat data awal.

### Komponen dan event

[`initComponents()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L511) membangun tab Member dan Admin. Tab member menyediakan profil, perjalanan tersedia, tindakan pemesanan, dan riwayat; tab admin menyediakan form perjalanan, tombol CRUD, daftar perjalanan, dan rekap pemesanan. Field teks memiliki nilai `setColumns(...)` agar ukuran awalnya memadai.

[`initializeTableModels()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L54) menyiapkan kolom tabel. Tabel tidak dapat diedit langsung; pengguna mengubah data melalui form dan tombol.

[`connectActions()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L68) menghubungkan tombol dan seleksi tabel dengan handler. Listener tab mencegah tab admin terbuka sebelum autentikasi admin berhasil. Setelah operasi berhasil, metode `refresh...()` mengambil data terbaru dan memperbarui pilihan atau tabel.

Handler menampilkan validasi dan kegagalan operasi melalui [`run()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L482). Metode ini menangkap error SQL dan input yang tidak valid, lalu menampilkannya sebagai dialog.

## 4. Backend: koneksi dan penyimpanan

[`Database`](../src/main/java/id/tiketbus/Database.java#L19) menggunakan URL `jdbc:sqlite:bus_ticket.db`, sehingga file database berada di working directory saat aplikasi dijalankan. [`connect()`](../src/main/java/id/tiketbus/Database.java#L52) membuka koneksi JDBC dan mengaktifkan foreign key SQLite.

Kelas ini mendefinisikan record `Trip`, `Member`, dan `Booking` sebagai bentuk data yang digunakan frontend. [`initialize()`](../src/main/java/id/tiketbus/Database.java#L60) membuat tabel dan index yang belum tersedia, menyiapkan admin demo bila belum ada admin, serta memasukkan perjalanan awal jika tabel perjalanan kosong.

Query yang menerima input menggunakan `PreparedStatement`; resource JDBC dikelola dengan try-with-resources. Kegagalan koneksi atau operasi disampaikan sebagai `SQLException` ke handler UI.

## 5. Skema dan aturan database

Skema utama dibuat di [`initialize()`](../src/main/java/id/tiketbus/Database.java#L60).

| Tabel | Data penting | Aturan |
|---|---|---|
| `members` | ID, nama, nomor telepon | Nomor telepon wajib dan unik. |
| `trips` | Bus, asal, tujuan, waktu, harga, kapasitas | Harga dan kapasitas harus lebih dari nol. |
| `bookings` | Member, perjalanan, kursi, status, snapshot harga, waktu transaksi | Status `AKTIF` atau `DIBATALKAN`; foreign key menghubungkan member dan perjalanan. |
| `admins` | Username dan hash password | Username unik; password tersimpan sebagai hash, bukan plaintext. |

Index unik parsial pada perjalanan dan kursi berlaku hanya untuk booking aktif, sehingga kursi dari pesanan yang dibatalkan dapat dipakai kembali. Migrasi kolom `price_paid` untuk database lama dijalankan oleh [`migrateBookingPrice()`](../src/main/java/id/tiketbus/Database.java#L123).

### Autentikasi admin

[`ensureDefaultAdmin()`](../src/main/java/id/tiketbus/Database.java#L143) membuat akun demo `admin` / `admin123` hanya ketika belum ada admin. [`hashPassword()`](../src/main/java/id/tiketbus/Database.java#L162) memakai salt acak dan PBKDF2; [`authenticateAdmin()`](../src/main/java/id/tiketbus/Database.java#L203) memverifikasi password saat login.

## 6. Alur member dan pemesanan

1. Member mengisi nama dan nomor telepon. [`registerMember()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L203) meminta backend mencari atau membuat profil melalui [`findOrCreateMember()`](../src/main/java/id/tiketbus/Database.java#L376). Nomor telepon berfungsi sebagai pencarian profil, bukan login berbasis password.
2. Frontend meminta pilihan kursi melalui [`chooseSeat()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L190), yang menggunakan [`availableSeats()`](../src/main/java/id/tiketbus/Database.java#L263).
3. [`bookTicket()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L239) memanggil [`book()`](../src/main/java/id/tiketbus/Database.java#L419). Backend memvalidasi kursi, menyimpan snapshot harga dan waktu, lalu melakukan commit transaksi. Jika terjadi error, transaksi di-rollback.
4. Member dapat mengubah jadwal melalui [`rescheduleTicket()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L256), yang memanggil [`reschedule()`](../src/main/java/id/tiketbus/Database.java#L451). Pemindahan ke perjalanan lain menyesuaikan snapshot harga dengan harga perjalanan tujuan.
5. Pembatalan melalui [`cancelTicket()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L274) mengubah status menjadi `DIBATALKAN`. Riwayat tidak dihapus, kursi dapat dipesan kembali, dan refund tidak dilakukan.

Validasi kursi dijalankan lagi di backend saat menyimpan booking; frontend tidak menjadi satu-satunya penjaga ketersediaan.

## 7. Alur admin dan pengelolaan perjalanan

- Login admin dilakukan dari frontend melalui [`loginAdmin()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L97) dan diverifikasi oleh backend. Operasi admin memerlukan status sesi admin yang aktif.
- Form perjalanan divalidasi oleh [`readTripForm()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L331): input wajib, format `yyyy-MM-dd HH:mm`, tanggal kalender yang valid, harga positif, dan kapasitas.
- [`createTrip()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L292), [`updateTrip()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L304), dan [`deleteTrip()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L315) meneruskan perubahan ke backend.
- [`saveTrip()`](../src/main/java/id/tiketbus/Database.java#L318) membuat atau memperbarui perjalanan. Kapasitas tidak boleh lebih kecil dari nomor kursi aktif yang sudah dipesan.
- [`deleteTrip()`](../src/main/java/id/tiketbus/Database.java#L347) menolak menghapus perjalanan yang memiliki riwayat terkait.
- [`getBookings()`](../src/main/java/id/tiketbus/Database.java#L532) menerima ID member opsional: ID tertentu menghasilkan riwayat member, sedangkan `null` menghasilkan rekap admin.
- Akun admin lain dikelola melalui `createAdmin()` dan `deleteAdmin()` pada [`Database.java`](../src/main/java/id/tiketbus/Database.java#L236). Admin tidak dapat menghapus akunnya sendiri.

## 8. Batasan dan catatan keamanan

- Member tidak memakai password; nomor telepon hanya mencari profil. Ini bukan autentikasi identitas yang layak untuk produksi.
- Akun `admin` / `admin123` adalah kredensial demo untuk database baru. Ganti atau hapus sebelum penggunaan nyata.
- Database lokal tidak direset saat aplikasi dijalankan kembali. Operasi pemesanan/pembatalan untuk demonstrasi sebaiknya dilakukan pada salinan proyek atau database.
- Tidak ada pemrosesan pembayaran atau refund.
- Aplikasi desktop ini tidak menyediakan API atau server untuk klien jarak jauh.

## 9. Menjalankan dan menguji

Persyaratan: Java 17 atau lebih baru dan Maven. Dari folder proyek:

```powershell
mvn compile exec:java
```

Untuk memeriksa kompilasi source dan kelas test melalui Maven:

```powershell
mvn test
```

`FormMetadataContractTest` dan `DepartureDateValidationTest` adalah pemeriksaan mandiri berbasis `main`, sehingga jalankan secara eksplisit di PowerShell:

```powershell
java -cp "target\test-classes;target\classes" id.tiketbus.FormMetadataContractTest .
java -cp "target\test-classes;target\classes" id.tiketbus.DepartureDateValidationTest
```

Untuk membuka desain GUI, buka proyek Maven di Apache NetBeans, lalu buka `TiketBusFrame.java` dari Source Packages dan pilih tab **Design**. Jangan pisahkan file `.java` dan `.form`. Uji simpan-buka ulang pada versi NetBeans yang digunakan; panduan tambahan ada di [README](../README.md).
