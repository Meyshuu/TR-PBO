# Wiki Aplikasi Reservasi Tiket Bus

## 1. Gambaran umum

Aplikasi desktop ini mengelola jadwal bus dan pemesanan tiket dengan Java Swing dan SQLite.

- **Member:** daftar/masuk berdasarkan nomor telepon, ubah profil, pilih perjalanan dan kursi tertentu, pesan tiket, lihat riwayat, ubah jadwal, dan batalkan pesanan tanpa refund.
- **Admin:** login, kelola akun admin, CRUD perjalanan, atur harga/waktu/kapasitas, dan lihat rekap transaksi.
- Tab admin meminta login. Akun admin demo pada database baru adalah `admin` / `admin123`.

Pembayaran tidak diproses oleh layanan eksternal. Pembatalan hanya mengubah status transaksi dan tidak mengembalikan dana.

## 2. Teknologi dan menjalankan

- Java 17 atau lebih baru
- Maven
- Swing untuk GUI
- SQLite melalui JDBC

Jalankan dari folder proyek:

```powershell
mvn compile exec:java
```

Database `bus_ticket.db` berada di working directory saat aplikasi dijalankan. Database baru berisi tiga perjalanan contoh dan akun admin demo bila belum ada admin. Database lama tidak direset.

## 3. Struktur proyek

| File | Tanggung jawab |
|---|---|
| [`App.java`](../src/main/java/id/tiketbus/App.java) | Launcher aplikasi; mengatur Look and Feel dan membuat GUI di Swing Event Dispatch Thread. |
| [`TiketBusFrame.java`](../src/main/java/id/tiketbus/TiketBusFrame.java) | Form JFrame, komponen Swing, event listener, validasi, dan alur UI member/admin. |
| [`TiketBusFrame.form`](../src/main/java/id/tiketbus/TiketBusFrame.form) | Metadata komponen/layout NetBeans GUI Builder, termasuk hierarki panel dan constraint judul tab. Tetap dipasangkan dengan source Java. |
| [`Database.java`](../src/main/java/id/tiketbus/Database.java) | Skema SQLite, autentikasi admin, aturan kursi, serta operasi member/perjalanan/pemesanan. |
| [`FormMetadataContractTest.java`](../src/test/java/id/tiketbus/FormMetadataContractTest.java) | Pemeriksaan mandiri bahwa nama komponen wajib ada di metadata dan source Java. |
| [`pom.xml`](../pom.xml) | Java release 17, dependensi SQLite JDBC, dan launcher Maven `id.tiketbus.App`. |

### Form dan event UI

`TiketBusFrame` memiliki konstruktor tanpa argumen untuk preview GUI Builder. Konstruktor tersebut membuat tampilan dan model tabel tanpa membuka database. Konstruktor dengan `Database` memasang semua listener, lalu memuat perjalanan dan rekap.

Komponen hasil GUI Builder berada di bagian `initComponents()` dan deklarasi variabel pada [TiketBusFrame.java](../src/main/java/id/tiketbus/TiketBusFrame.java#L511). Tab member memakai dua baris kontrol di atas tabel pemesanan; tab admin menempatkan form dan tombol di header serta tabel di tengah. Field teks memakai jumlah kolom eksplisit di Java dan `.form`, agar lebar awalnya terlihat saat `FlowLayout` digunakan dan tetap dapat diedit lewat NetBeans. Handler dan event listener berada di luar area generated agar perilaku aplikasi terpisah dari kode yang dapat ditulis ulang oleh NetBeans.

### Database

Kelas [`Database.java`](../src/main/java/id/tiketbus/Database.java) menggunakan `PreparedStatement` dan try-with-resources. Record `Trip`, `Member`, dan `Booking` menjadi bentuk data yang digunakan GUI.

## 4. Skema database

Database memiliki tabel `members`, `trips`, `bookings`, dan `admins`.

- `members`: ID, nama, nomor telepon unik.
- `trips`: bus, asal, tujuan, waktu keberangkatan, harga positif, dan kapasitas.
- `bookings`: member, perjalanan, nomor kursi, status, snapshot harga (`price_paid`), dan waktu transaksi.
- `admins`: username unik dan hash kata sandi; password tidak disimpan sebagai teks biasa.

Skema dan index dibuat pada [`initialize()`](../src/main/java/id/tiketbus/Database.java#L60). Migrasi kolom `price_paid` untuk database lama ada pada [`migrateBookingPrice()`](../src/main/java/id/tiketbus/Database.java#L123). Index unik parsial memastikan kursi pada pemesanan aktif tidak terduplikasi; pesanan batal tetap tercatat dan kursinya bisa digunakan kembali.

## 5. Alur member

1. Isi nama dan nomor telepon, lalu pilih **Daftar / Masuk**. [`registerMember()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L203) membuat atau menemukan profil berdasarkan nomor telepon.
2. Pilih perjalanan. Aplikasi menampilkan daftar kursi yang tersedia melalui [`chooseSeat()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L190) dan [`availableSeats()`](../src/main/java/id/tiketbus/Database.java#L263).
3. [`bookTicket()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L239) memanggil [`book()`](../src/main/java/id/tiketbus/Database.java#L419). Pemesanan disimpan dalam transaksi dan harga saat pembelian dicatat.
4. Pilih baris pemesanan untuk mengubah jadwal dengan [`rescheduleTicket()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L256), atau batalkan dengan [`cancelTicket()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L274).
5. Pesanan batal tetap terlihat di riwayat, namun tidak lagi mengunci kursi dan tidak menghasilkan refund.

Nomor telepon berfungsi sebagai pencarian profil, bukan autentikasi dengan password. Jangan gunakan aplikasi ini sebagai sistem identitas produksi.

## 6. Alur admin

- Admin memilih tab **Admin - Kelola Bus**. Listener tab meminta autentikasi sebelum membuka tab.
- Akun admin dapat ditambahkan/dihapus melalui [`addAdmin()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L145) dan [`removeAdmin()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L169).
- Data perjalanan dibuat, diperbarui, dan dihapus melalui [`createTrip()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L292), [`updateTrip()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L304), dan [`deleteTrip()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L315).
- [`readTripForm()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L331) memeriksa kolom kosong, format `yyyy-MM-dd HH:mm`, tanggal kalender yang valid, harga positif, dan kapasitas.
- Perjalanan yang memiliki riwayat pesanan tidak bisa dihapus; kapasitas tidak boleh dikurangi hingga menghilangkan kursi aktif yang sudah dipesan.

Pada database baru, [`ensureDefaultAdmin()`](../src/main/java/id/tiketbus/Database.java#L143) membuat akun demo `admin` / `admin123` hanya jika tabel admin masih kosong. Password disimpan dengan PBKDF2 pada [`hashPassword()`](../src/main/java/id/tiketbus/Database.java#L162).

## 7. Validasi dan aturan penting

- Member harus masuk berdasarkan nomor telepon sebelum memesan, menjadwalkan ulang, membatalkan, atau memperbarui profil.
- Operasi pemesanan memvalidasi kursi di database, bukan hanya mengandalkan daftar yang tampil.
- Perubahan booking dilakukan dalam transaksi agar kegagalan tidak meninggalkan pembaruan parsial.
- Form admin menolak input wajib yang kosong, tanggal dengan format salah, dan harga bukan bilangan positif.
- Pesanan batal tidak dapat diubah atau dibatalkan lagi.
- Error SQL dan validasi ditampilkan sebagai dialog melalui [`run()`](../src/main/java/id/tiketbus/TiketBusFrame.java#L482).

## 8. Membuka form di NetBeans

Buka proyek Maven di Apache NetBeans 31, lalu buka `TiketBusFrame.java` di **Source Packages > id.tiketbus** dan pindah ke tab **Design**. Jangan pisahkan file `.java` dan `.form`. Metadata tab memakai `JTabbedPaneConstraints` NetBeans agar judulnya tampil, tetapi Design view tetap perlu dibuka, disimpan, dan dibuka ulang di NetBeans 31 untuk konfirmasi. Gunakan [README](../README.md) untuk checklist penerimaan dan petunjuk pengujian dengan salinan database.

## 9. Pengujian

`mvn test` mengompilasi source dan test dengan target Java 17. Dua pemeriksaan mandiri tidak memakai framework test dan perlu dijalankan secara eksplisit di PowerShell:

```powershell
java -cp "target\test-classes;target\classes" id.tiketbus.FormMetadataContractTest .
java -cp "target\test-classes;target\classes" id.tiketbus.DepartureDateValidationTest
```

Pemeriksaan ini meliputi nama komponen pada `.form`/Java dan parsing tanggal kalender. Mereka tidak menggantikan uji Design view atau uji GUI lengkap di NetBeans.
