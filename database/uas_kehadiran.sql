-- UAS III: Modul Kehadiran. Aman diimport: tidak menghapus data lama.
USE db_sikursus;

CREATE TABLE IF NOT EXISTS kehadiran (
    id_kehadiran   INT AUTO_INCREMENT PRIMARY KEY,
    id_pendaftaran INT NOT NULL,
    pertemuan      INT NOT NULL,
    tanggal        DATE NOT NULL,
    status         ENUM('HADIR','IZIN','SAKIT','ALPA') NOT NULL DEFAULT 'HADIR',
    keterangan     VARCHAR(255) NOT NULL DEFAULT '',
    CONSTRAINT uq_kehadiran UNIQUE (id_pendaftaran, pertemuan),
    CONSTRAINT fk_kehadiran_pendaftaran
        FOREIGN KEY (id_pendaftaran) REFERENCES pendaftaran (id_pendaftaran)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
