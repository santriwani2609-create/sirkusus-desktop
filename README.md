# SIKURSUS Desktop

Project Java Swing + MySQL + JasperReports (Maven), siap dibuka di NetBeans.

## Cara menjalankan
1. Nyalakan **MySQL** di XAMPP (Apache tidak perlu).
2. Buka phpMyAdmin > tab **Import** > pilih `database/db_sikursus.sql` > Go.
   (Skrip ini membuat database `db_sikursus` lengkap beserta datanya.
   **Perhatian:** semua tabel dihapus dan dibuat ulang. Jika database Anda sudah berisi data
   yang ingin dipertahankan, import `database/pembayaran_saja.sql` saja.)
3. NetBeans: **File > Open Project** > pilih folder `sirkusus-desktop-master` (ikon cangkir kopi/Maven).
4. Klik kanan project > **Clean and Build**. Pertama kali butuh internet untuk mengunduh
   library (mysql-connector-j dan jasperreports).
5. Klik kanan project > **Run** (main class: `app.Main`).
6. Login: `admin` / `Admin@123` atau `operator` / `Operator@123`.
7. Menu **Transaksi > Pembayaran** untuk membuka form Transaksi Pembayaran.

Koneksi database ada di `src/main/java/config/Database.java`
(`localhost:3306`, user `root`, password kosong).

## Transaksi Pembayaran
- File: `view/FormPembayaran.java`, `dao/PembayaranDAO.java`, `Model/Pembayaran.java`
- Cetak: `report/LaporanPembayaran.java` + `resources/report/rpt_kuitansi_pembayaran.jrxml`
  dan `rpt_laporan_pembayaran.jrxml`
- Data contoh: pembayaran #1 Ahmad Fauzan / Java-A (500000.00, TRANSFER, LUNAS)
  dan #2 Siti Rahmah / DS-A (650000.00, QRIS, LUNAS).

## UAS III - Modul Kehadiran
Menu **Transaksi > Kehadiran**. Import `database/uas_kehadiran.sql` (opsional, tabel juga dibuat otomatis).
