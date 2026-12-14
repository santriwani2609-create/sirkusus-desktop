package dao;

import Model.Pembayaran;
import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses data tabel pembayaran. Seluruh SQL ada di sini, tidak di JFrame.
 */
public class PembayaranDAO {

    /** Pasangan id + teks untuk isi JComboBox (yang tampil teksnya, yang dipakai id-nya). */
    public static class Item {
        private final int id;
        private final String label;

        public Item(int id, String label) {
            this.id = id;
            this.label = label;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static final String SELECT_DASAR
            = "SELECT pb.id_pembayaran, pb.id_pendaftaran, pb.tanggal_bayar, pb.nominal, "
            + "       pb.metode, pb.status, ps.nama AS nama_peserta, kls.nama_kelas "
            + "FROM pembayaran pb "
            + "INNER JOIN pendaftaran pd ON pb.id_pendaftaran = pd.id_pendaftaran "
            + "INNER JOIN peserta ps ON pd.id_peserta = ps.id_peserta "
            + "INNER JOIN kelas kls ON pd.id_kelas = kls.id_kelas ";

    // READ - semua data
    public List<Pembayaran> findAll() throws SQLException {
        return cari("");
    }

    // READ - pencarian: nama, NIM, kelas, metode, status, atau tanggal
    public List<Pembayaran> cari(String kata) throws SQLException {
        String kunci = kata == null ? "" : kata.trim();
        String sql = SELECT_DASAR;
        boolean pakaiFilter = !kunci.isEmpty();
        if (pakaiFilter) {
            sql += "WHERE ps.nama LIKE ? OR ps.nim LIKE ? OR kls.nama_kelas LIKE ? "
                 + "   OR pb.metode LIKE ? OR pb.status LIKE ? "
                 + "   OR CAST(pb.tanggal_bayar AS CHAR) LIKE ? ";
        }
        sql += "ORDER BY pb.id_pembayaran";

        List<Pembayaran> data = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (pakaiFilter) {
                String pola = "%" + kunci + "%";
                for (int i = 1; i <= 6; i++) {
                    ps.setString(i, pola);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pembayaran p = new Pembayaran(
                            rs.getInt("id_pembayaran"),
                            rs.getInt("id_pendaftaran"),
                            rs.getDate("tanggal_bayar"),
                            rs.getBigDecimal("nominal"),
                            rs.getString("metode"),
                            rs.getString("status"));
                    p.setTampilan(rs.getString("nama_peserta"), rs.getString("nama_kelas"));
                    data.add(p);
                }
            }
        }
        return data;
    }

    // CREATE
    public boolean insert(Pembayaran p) throws SQLException {
        String sql = "INSERT INTO pembayaran "
                   + "(id_pendaftaran, tanggal_bayar, nominal, metode, status) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getIdPendaftaran());
            ps.setDate(2, p.getTanggalBayar());
            ps.setBigDecimal(3, p.getNominal());
            ps.setString(4, p.getMetode());
            ps.setString(5, p.getStatus());
            return ps.executeUpdate() == 1;
        }
    }

    // UPDATE
    public boolean update(Pembayaran p) throws SQLException {
        String sql = "UPDATE pembayaran SET id_pendaftaran=?, tanggal_bayar=?, "
                   + "nominal=?, metode=?, status=? WHERE id_pembayaran=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getIdPendaftaran());
            ps.setDate(2, p.getTanggalBayar());
            ps.setBigDecimal(3, p.getNominal());
            ps.setString(4, p.getMetode());
            ps.setString(5, p.getStatus());
            ps.setInt(6, p.getIdPembayaran());
            return ps.executeUpdate() == 1;
        }
    }

    // DELETE
    public boolean delete(int idPembayaran) throws SQLException {
        String sql = "DELETE FROM pembayaran WHERE id_pembayaran=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPembayaran);
            return ps.executeUpdate() > 0;
        }
    }

    // Isi combo Pendaftar: "#id - Nama / Kelas"
    public List<Item> findPendaftaran() throws SQLException {
        String sql = "SELECT pd.id_pendaftaran, ps.nama, kls.nama_kelas "
                   + "FROM pendaftaran pd "
                   + "INNER JOIN peserta ps ON pd.id_peserta = ps.id_peserta "
                   + "INNER JOIN kelas kls ON pd.id_kelas = kls.id_kelas "
                   + "ORDER BY pd.id_pendaftaran";
        List<Item> data = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id_pendaftaran");
                data.add(new Item(id, "#" + id + " - " + rs.getString("nama")
                        + " / " + rs.getString("nama_kelas")));
            }
        }
        return data;
    }
}
