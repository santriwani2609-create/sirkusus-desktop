package dao;

import Model.Kehadiran;
import Model.Opsi;
import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** UAS III: seluruh SQL modul Kehadiran ada di sini. */
public class KehadiranDAO {

    /** Membuat tabel otomatis jika belum ada, data lama tidak disentuh. */
    public void siapkanTabel() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS kehadiran ("
                + "id_kehadiran INT AUTO_INCREMENT PRIMARY KEY, "
                + "id_pendaftaran INT NOT NULL, "
                + "pertemuan INT NOT NULL, "
                + "tanggal DATE NOT NULL, "
                + "status ENUM('HADIR','IZIN','SAKIT','ALPA') NOT NULL DEFAULT 'HADIR', "
                + "keterangan VARCHAR(255) NOT NULL DEFAULT '', "
                + "CONSTRAINT uq_kehadiran UNIQUE (id_pendaftaran, pertemuan), "
                + "CONSTRAINT fk_kehadiran_pendaftaran FOREIGN KEY (id_pendaftaran) "
                + "REFERENCES pendaftaran (id_pendaftaran) "
                + "ON UPDATE CASCADE ON DELETE CASCADE"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement()) {
            st.execute(sql);
        }
    }

    public List<Kehadiran> findAll() throws SQLException {
        String sql = "SELECT h.*, ps.nama, k.nama_kelas FROM kehadiran h "
                + "INNER JOIN pendaftaran pd ON h.id_pendaftaran = pd.id_pendaftaran "
                + "INNER JOIN peserta ps ON pd.id_peserta = ps.id_peserta "
                + "INNER JOIN kelas k ON pd.id_kelas = k.id_kelas "
                + "ORDER BY k.nama_kelas, ps.nama, h.pertemuan";
        List<Kehadiran> data = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Kehadiran h = new Kehadiran(rs.getInt("id_kehadiran"),
                        rs.getInt("id_pendaftaran"), rs.getInt("pertemuan"),
                        rs.getDate("tanggal"), rs.getString("status"),
                        rs.getString("keterangan"));
                h.setTampilan(rs.getString("nama"), rs.getString("nama_kelas"));
                data.add(h);
            }
        }
        return data;
    }

    public boolean insert(Kehadiran h) throws SQLException {
        String sql = "INSERT INTO kehadiran "
                + "(id_pendaftaran, pertemuan, tanggal, status, keterangan) VALUES (?,?,?,?,?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isi(ps, h);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean update(Kehadiran h) throws SQLException {
        String sql = "UPDATE kehadiran SET id_pendaftaran=?, pertemuan=?, tanggal=?, "
                + "status=?, keterangan=? WHERE id_kehadiran=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isi(ps, h);
            ps.setInt(6, h.getId());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "DELETE FROM kehadiran WHERE id_kehadiran=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Isi combo: "#id - Nama / Kelas". */
    public List<Opsi> findPendaftaranOpsi() throws SQLException {
        String sql = "SELECT pd.id_pendaftaran, ps.nama, k.nama_kelas FROM pendaftaran pd "
                + "INNER JOIN peserta ps ON pd.id_peserta = ps.id_peserta "
                + "INNER JOIN kelas k ON pd.id_kelas = k.id_kelas "
                + "ORDER BY pd.id_pendaftaran";
        List<Opsi> data = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt(1);
                data.add(new Opsi(id, "#" + id + " - " + rs.getString(2) + " / " + rs.getString(3)));
            }
        }
        return data;
    }

    private void isi(PreparedStatement ps, Kehadiran h) throws SQLException {
        ps.setInt(1, h.getIdPendaftaran());
        ps.setInt(2, h.getPertemuan());
        ps.setDate(3, h.getTanggal());
        ps.setString(4, h.getStatus());
        ps.setString(5, h.getKeterangan());
    }
}
