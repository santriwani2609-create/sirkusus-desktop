-- ============================================================
-- AMAN: hanya membuat tabel pembayaran jika belum ada.
-- TIDAK menghapus / mengubah tabel dan data lain.
-- Pakai ini jika database db_sikursus Anda sudah berisi data
-- yang tidak ingin ditimpa (db_sikursus.sql akan MENGHAPUS dan
-- membuat ulang semua tabel).
-- Syarat: tabel peserta, kelas, kursus, pendaftaran sudah ada.
-- ============================================================
USE db_sikursus;

CREATE TABLE IF NOT EXISTS pembayaran (
    id_pembayaran  INT AUTO_INCREMENT PRIMARY KEY,
    id_pendaftaran INT NOT NULL,
    tanggal_bayar  DATE NOT NULL,
    nominal        DECIMAL(12,2) NOT NULL,
    metode         ENUM('TUNAI','TRANSFER','QRIS') NOT NULL DEFAULT 'TUNAI',
    status         ENUM('LUNAS','PENDING') NOT NULL DEFAULT 'LUNAS',
    CONSTRAINT fk_pembayaran_pendaftaran
        FOREIGN KEY (id_pendaftaran) REFERENCES pendaftaran (id_pendaftaran)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
