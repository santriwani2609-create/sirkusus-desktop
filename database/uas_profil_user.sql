-- ============================================================
-- UAS I - Fitur User Profile
-- Menambah kolom profil pada tabel users (data lama tidak hilang).
--
-- CATATAN: skrip ini OPSIONAL. Aplikasi (ProfilDAO) otomatis
-- menambahkan kolom yang belum ada saat halaman Profil Saya dibuka.
-- "IF NOT EXISTS" didukung MariaDB (XAMPP). Di MySQL 8, hapus
-- kata "IF NOT EXISTS" atau biarkan aplikasi yang menambahkannya.
-- ============================================================
USE db_sikursus;

ALTER TABLE users
    ADD COLUMN IF NOT EXISTS nama_lengkap VARCHAR(100) NULL,
    ADD COLUMN IF NOT EXISTS email        VARCHAR(100) NULL,
    ADD COLUMN IF NOT EXISTS no_hp        VARCHAR(20)  NULL,
    ADD COLUMN IF NOT EXISTS foto_profil  VARCHAR(255) NULL;

-- Data contoh (hanya mengisi yang masih kosong)
UPDATE users SET nama_lengkap='Administrator', email='admin@gmail.com',    no_hp='08111111111'
 WHERE username='admin'    AND nama_lengkap IS NULL;
UPDATE users SET nama_lengkap='Operator',      email='operator@gmail.com', no_hp='08123456789'
 WHERE username='operator' AND nama_lengkap IS NULL;
