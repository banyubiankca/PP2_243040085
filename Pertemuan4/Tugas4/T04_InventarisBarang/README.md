# Tugas 4 - Persistensi Basis Data melalui JDBC
## Aplikasi Inventaris Barang

Project ini melanjutkan aplikasi Inventaris Barang Tugas 3. Tampilan form dan JTable dipertahankan; sumber data utama dipindahkan dari ArrayList ke MySQL melalui JDBC.

### Teknologi
- JDK 25 (LTS)
- Visual Studio Code
- Apache Maven
- MySQL melalui Laragon
- MySQL Connector/J 9.5.0

### Struktur tabel
`barang` memiliki kode (primary key), nama, kategori, jumlah, dan harga. Kode memakai VARCHAR(20) karena kode pada aplikasi Tugas 3 berbentuk alfanumerik seperti B001. Jumlah menggunakan INT dan harga DECIMAL(15,2). CHECK membatasi jumlah dan harga agar tidak negatif.

### Persiapan database
1. Jalankan Laragon dan klik Start All.
2. Pastikan MySQL aktif.
3. Buka phpMyAdmin atau MySQL client.
4. Import `database/db_inventaris.sql`.
5. SQL tersebut memasukkan 10 data awal Tugas 3. Jalankan sekali pada database kosong.

### Konfigurasi koneksi
1. Salin `config/db.properties.example`.
2. Ubah nama salinannya menjadi `db.properties`.
3. Sesuaikan URL, username, dan password MySQL.
4. Jangan sertakan `db.properties` berisi kata sandi pribadi ketika mengumpulkan project.

Contoh konfigurasi Laragon standar:
```properties
db.url=jdbc:mysql://localhost:3306/db_inventaris?useSSL=false&serverTimezone=Asia/Jakarta
db.username=root
db.password=
```

### Build dan menjalankan
Buka terminal VS Code pada folder yang berisi `pom.xml`, lalu jalankan:
```bash
mvn clean compile
mvn exec:java
```
Maven mengunduh MySQL Connector/J ketika pertama kali build dan internet tersedia.

### Fitur
- Memuat data dari database saat aplikasi dibuka.
- INSERT, UPDATE, DELETE dengan PreparedStatement.
- Pencarian berdasarkan kode atau nama dengan PreparedStatement.
- Refresh JTable setelah operasi database berhasil.
- Connection, PreparedStatement, dan ResultSet menggunakan try-with-resources.
- Menampilkan kesalahan jika koneksi/database gagal.

### Catatan perubahan dari Tugas 3
1. Mempertahankan form, kategori, kolom inventaris, dan tampilan JTable.
2. Menghapus data awal yang sebelumnya dimasukkan ke ArrayList sebagai penyimpanan utama; data awal disediakan melalui SQL.
3. Mengganti tambah, ubah, dan hapus di memori menjadi operasi database melalui BarangDAO.
4. Memuat ulang JTable melalui SELECT dari MySQL.
5. Menambahkan pencarian kode/nama dan konfigurasi koneksi di luar source code.

### Pengujian wajib
Uji tambah, ubah, hapus, cari kode/nama, kode duplikat, nama `Barang's`, tutup-buka aplikasi, dan kegagalan koneksi. Catat hasil aktual dan lampirkan screenshot di laporan.
