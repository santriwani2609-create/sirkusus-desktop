package dao;

import Model.UserProfile;
import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import util.PasswordUtil;

/**
 * Akses data untuk fitur Profil Saya (UAS I):
 *  - membaca profil berdasarkan id user dari UserSession
 *  - menyimpan perubahan profil
 *  - mengganti password (diverifikasi dan di-hash dengan PasswordUtil)
 */
public class ProfilDAO {

    /** Kolom baru pada tabel users. Ditambahkan otomatis bila belum ada. */
    private static final String[][] KOLOM_BARU = {
        {"nama_lengkap", "VARCHAR(100) NULL"},
        {"email",        "VARCHAR(100) NULL"},
        {"no_hp",        "VARCHAR(20) NULL"},
        {"foto_profil",  "VARCHAR(255) NULL"}
    };
    private static boolean kolomSiap = false;

    // ------------------------------------------------------------ Baca

    public UserProfile findById(int idUser) throws SQLException {
        String sql = "SELECT id_user, username, role, aktif, "
                   + "nama_lengkap, email, no_hp, foto_profil "
                   + "FROM users WHERE id_user=?";
        try (Connection conn = Database.getConnection()) {
            pastikanKolom(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idUser);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new UserProfile(
                                rs.getInt("id_user"),
                                rs.getString("username"),
                                rs.getString("role"),
                                rs.getBoolean("aktif"),
                                rs.getString("nama_lengkap"),
                                rs.getString("email"),
                                rs.getString("no_hp"),
                                rs.getString("foto_profil"));
                    }
                }
            }
        }
        return null;
    }

    // ------------------------------------------------------ Edit profil

    /**
     * Menyimpan nama, email, no HP, dan foto. Nilai kosong disimpan sebagai NULL.
     * Role, username, dan status akun TIDAK dapat diubah dari sini.
     */
    public void updateProfil(int idUser, String nama, String email,
                             String noHp, String fotoProfil) throws SQLException {
        String sql = "UPDATE users SET nama_lengkap=?, email=?, no_hp=?, foto_profil=? "
                   + "WHERE id_user=?";
        try (Connection conn = Database.getConnection()) {
            pastikanKolom(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, kosongJadiNull(nama));
                ps.setString(2, kosongJadiNull(email));
                ps.setString(3, kosongJadiNull(noHp));
                ps.setString(4, kosongJadiNull(fotoProfil));
                ps.setInt(5, idUser);
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("User tidak ditemukan (id " + idUser + ").");
                }
            }
        }
    }

    // ---------------------------------------------------- Ganti password

    /**
     * Alur: periksa password lama -> validasi password baru -> hash -> update.
     *
     * @throws IllegalArgumentException jika salah satu validasi gagal
     *         (pesannya siap ditampilkan ke user)
     */
    public void gantiPassword(int idUser, char[] lama, char[] baru, char[] konfirmasi)
            throws SQLException {
        if (lama == null || lama.length == 0) {
            throw new IllegalArgumentException("Password lama wajib diisi.");
        }

        try (Connection conn = Database.getConnection()) {
            // 1. periksa password lama terhadap hash di database
            String hashLama = ambilHash(conn, idUser);
            if (hashLama == null) {
                throw new IllegalArgumentException("User tidak ditemukan.");
            }
            if (!PasswordUtil.verify(lama, hashLama)) {
                throw new IllegalArgumentException("Password lama salah.");
            }

            // 2. validasi password baru
            if (baru == null || baru.length == 0) {
                throw new IllegalArgumentException("Password baru tidak boleh kosong.");
            }
            if (!Arrays.equals(baru, konfirmasi)) {
                throw new IllegalArgumentException(
                        "Konfirmasi password baru tidak sama dengan password baru.");
            }
            if (Arrays.equals(baru, lama)) {
                throw new IllegalArgumentException(
                        "Password baru tidak boleh sama dengan password lama.");
            }

            // 3. hash password baru, 4. simpan ke database
            String hashBaru = PasswordUtil.hash(baru);
            String sql = "UPDATE users SET password_hash=? WHERE id_user=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, hashBaru);
                ps.setInt(2, idUser);
                ps.executeUpdate();
            }
        }
    }

    // ----------------------------------------------------------- Helper

    private String ambilHash(Connection conn, int idUser) throws SQLException {
        String sql = "SELECT password_hash FROM users WHERE id_user=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("password_hash") : null;
            }
        }
    }

    private String kosongJadiNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    /**
     * Menambah kolom profil pada tabel users jika belum ada, sehingga
     * database lama tetap berjalan tanpa harus menjalankan skrip SQL manual.
     */
    private static synchronized void pastikanKolom(Connection conn) throws SQLException {
        if (kolomSiap) {
            return;
        }
        String cek = "SELECT COUNT(*) FROM information_schema.COLUMNS "
                   + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' "
                   + "AND COLUMN_NAME = ?";
        for (String[] kolom : KOLOM_BARU) {
            boolean ada;
            try (PreparedStatement ps = conn.prepareStatement(cek)) {
                ps.setString(1, kolom[0]);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    ada = rs.getInt(1) > 0;
                }
            }
            if (!ada) {
                try (Statement st = conn.createStatement()) {
                    st.executeUpdate("ALTER TABLE users ADD COLUMN "
                            + kolom[0] + " " + kolom[1]);
                }
            }
        }
        kolomSiap = true;
    }
}
