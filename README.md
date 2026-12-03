# Aplikasi Reservasi Tiket Bus

Aplikasi desktop Java Swing untuk pengelolaan perjalanan bus dan pemesanan tiket. Data disimpan secara lokal pada database SQLite (`bus_ticket.db`) di folder tempat aplikasi dijalankan.

## Fitur

- **Member:** daftar/masuk dengan nomor telepon, ubah profil, lihat perjalanan, pilih kursi tertentu, pesan tiket, melihat riwayat, mengubah jadwal, dan membatalkan pemesanan tanpa refund.
- **Admin:** login, tambah/hapus akun admin lain, mengelola perjalanan (rute, waktu, harga, kapasitas), dan melihat rekap transaksi member.
- Kursi aktif tidak dapat dipesan ganda untuk perjalanan yang sama. Kursi pesanan yang dibatalkan dapat dipilih kembali.
- Database baru diisi beberapa perjalanan contoh. Jika belum ada akun admin, aplikasi membuat akun demo `admin` dengan kata sandi `admin123`.

## Menjalankan aplikasi

Gunakan Java 17 atau lebih baru dan Maven dari folder proyek:

```powershell
mvn compile exec:java
```

Jalankan dari folder salinan proyek jika ingin menguji, karena database SQLite dibuat di folder kerja saat aplikasi dijalankan.

## Mengedit desain di Apache NetBeans

Pasangan form GUI Builder berada di:

- `src/main/java/id/tiketbus/TiketBusFrame.java`
- `src/main/java/id/tiketbus/TiketBusFrame.form`

Langkah membuka dan mengedit:

1. Buka folder proyek melalui **File > Open Project** di Apache NetBeans 31.
2. Pada Projects, buka **Source Packages > id.tiketbus**, lalu klik kanan `TiketBusFrame.java` dan pilih **Open**.
3. Pilih tab **Design** di editor. Jangan memisahkan atau mengganti nama file `.java` dan `.form`.
4. Ubah komponen melalui Design, lalu simpan. Perilaku aplikasi berada di luar bagian **Generated Code**; jangan mengedit bagian itu secara manual.
5. Jalankan aplikasi dari Maven dengan `mvn compile exec:java`.

Form dibuat bersama metadata `.form` secara manual di luar NetBeans dan belum diverifikasi langsung dengan GUI Builder. Jika Design view menampilkan error atau komponen tidak lengkap, jangan menyimpan perubahan; laporkan pesan error agar metadata dapat disesuaikan.

### Checklist uji aman

Lakukan uji pada **salinan folder proyek**, bukan database asli. Pastikan folder salinan menjalankan `mvn` dari lokasinya sendiri sehingga `bus_ticket.db` yang dipakai juga salinan.

- Design view membuka semua kontrol member, admin, dan tab tabel; form dapat disimpan, ditutup, lalu dibuka kembali.
- Member dapat daftar/masuk dengan nomor telepon, memperbarui profil, dan logout.
- Member dapat memilih perjalanan dan kursi, memesan, melihat riwayat, mengubah jadwal, dan membatalkan pesanan. Pembatalan tidak mengembalikan dana.
- Admin dapat login, menambah atau menghapus akun admin lain, logout, dan akses tab admin ditolak sebelum login.
- Admin dapat menambah, mengubah, dan menghapus perjalanan serta melihat rekap pemesanan.
- Coba input kosong/tidak valid, perjalanan/kursi tidak tersedia, serta batal/tolak dialog konfirmasi.

Untuk database baru, login demo admin adalah `admin` / `admin123`. Database lama mungkin sudah memiliki akun atau kata sandi yang berbeda.

## Dokumentasi

- [Wiki aplikasi](docs/wiki.md)
- [Empat materi presentasi](docs/materi-presentasi.md)
- [Rancangan migrasi NetBeans](docs/superpowers/specs/2026-12-03-netbeans-gui-builder-migration-design.md)
- [Rencana implementasi](docs/superpowers/plans/2026-12-03-netbeans-gui-builder-migration.md)
