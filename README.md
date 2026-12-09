# Sistem Minimarket - PBO Pertemuan 14

Project Java sederhana untuk latihan Interface, Polymorphism, dan integrasi MySQL.

## Isi project

- `Transaksi.java` - interface transaksi.
- `Barang.java` - class data barang dan pengelolaan stok.
- `PenjualanReguler.java` - implementasi transaksi reguler.
- `PenjualanMember.java` - implementasi transaksi member.
- `KoneksiDB.java` - koneksi Java ke MySQL.
- `MainMinimarket.java` - program utama.
- `database/db_minimarket.sql` - pembuatan database dan tabel.

## Persiapan

1. Jalankan Apache dan MySQL melalui XAMPP.
2. Buka `http://localhost/phpmyadmin`.
3. Import file `database/db_minimarket.sql`.
4. Buka project di NetBeans.
5. Tambahkan MySQL Connector/J ke Libraries project.
6. Pastikan pengaturan database di `KoneksiDB.java` sesuai:
   - Host: `localhost`
   - Port: `3306`
   - Database: `db_minimarket`
   - Username: `root`
   - Password: kosong (default XAMPP). Sesuaikan jika berbeda.
7. Jalankan `minimarket.MainMinimarket`.

## Catatan

Kode driver pada `KoneksiDB.java` menggunakan nama driver Connector/J versi lama
(`com.mysql.jdbc.Driver`), yang umum digunakan pada project Java lama. Jika memakai
Connector/J 8, ganti menjadi `com.mysql.cj.jdbc.Driver`.

Diskon member pada contoh ini diasumsikan 10%. Paket bundling dicontohkan dengan
harga Rp8.000. Pencatatan detail paket masih berupa satu baris detail; untuk sistem
bundling produksi, setiap barang dalam paket sebaiknya dicatat sebagai detail terpisah.

## Upload ke GitHub

Upload isi folder project ini ke repository GitHub. Jangan upload folder data MySQL
XAMPP atau password database pribadi.
