package view;

import Model.User;
import Model.UserProfile;
import dao.ProfilDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import util.FotoProfilUtil;
import util.PasswordToggle;
import util.ProfilValidator;
import util.UserSession;

/**
 * UAS I - Profil Saya.
 * Data diambil dari user yang sedang login (UserSession), bukan dipilih dari tabel.
 * Bagian A: edit profil (nama, email, no HP, foto).
 * Bagian B: ganti password.
 */
public class ProfilSayaFrame extends JFrame {

    private static final Color KUNING_HEADER = new Color(247, 207, 95);
    private static final Color KUNING_TOMBOL = new Color(244, 193, 62);
    private static final Color KREM_LATAR = new Color(255, 251, 235);
    private static final Color KREM_PANEL = new Color(255, 253, 244);
    private static final Color GARIS = new Color(230, 200, 110);
    private static final Color TEKS_GELAP = new Color(90, 64, 0);
    private static final Color ABU = new Color(161, 136, 127);
    private static final int UKURAN_FOTO = 160;

    private final ProfilDAO profilDAO = new ProfilDAO();
    private UserProfile profil;       // hasil baca database
    private File fotoBaru;            // foto yang dipilih tetapi belum disimpan

    // ===== Informasi akun (hanya baca) =====
    private final JLabel lblUsername = new JLabel("-");
    private final JLabel lblRole = new JLabel("-");
    private final JLabel lblStatus = new JLabel("-");

    // ===== Foto =====
    private final JLabel lblFoto = new JLabel("", SwingConstants.CENTER);
    private final JLabel lblCatatanFoto = new JLabel(" ", SwingConstants.CENTER);
    private final JButton btnPilihFoto = new JButton("Pilih Foto...");

    // ===== Edit profil =====
    private final JTextField txtNama = new JTextField(22);
    private final JTextField txtEmail = new JTextField(22);
    private final JTextField txtNoHp = new JTextField(22);
    private final JButton btnSimpan = new JButton("Simpan Perubahan");

    // ===== Ganti password =====
    private final JPasswordField pwdLama = new JPasswordField(22);
    private final JPasswordField pwdBaru = new JPasswordField(22);
    private final JPasswordField pwdKonfirmasi = new JPasswordField(22);
    private final JButton btnGantiPassword = new JButton("Ganti Password");

    public ProfilSayaFrame() {
        setTitle("Profil Saya - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(KREM_LATAR);
        setLayout(new BorderLayout());

        initUI();
        initEvent();

        setSize(800, 660);
        setMinimumSize(new Dimension(700, 480));
        setLocationRelativeTo(null);

        muatProfil();
    }

    // ------------------------------------------------------------------ UI

    private void initUI() {
        // ---- Header ----
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(KUNING_HEADER);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel judul = new JLabel("Profil Saya");
        judul.setFont(new Font("SansSerif", Font.BOLD, 24));
        judul.setForeground(TEKS_GELAP);
        JLabel sub = new JLabel("Kelola data akun yang sedang login");
        sub.setForeground(TEKS_GELAP);
        header.add(judul, BorderLayout.WEST);
        header.add(sub, BorderLayout.EAST);

        // ---- Kolom kanan: 3 seksi ----
        JPanel kanan = new JPanel();
        kanan.setLayout(new BoxLayout(kanan, BoxLayout.Y_AXIS));
        kanan.setOpaque(false);
        kanan.add(buatSeksiAkun());
        kanan.add(Box.createVerticalStrut(10));
        kanan.add(buatSeksiProfil());
        kanan.add(Box.createVerticalStrut(10));
        kanan.add(buatSeksiPassword());

        JPanel kananWrap = new JPanel(new BorderLayout());
        kananWrap.setOpaque(false);
        kananWrap.add(kanan, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setBackground(KREM_LATAR);
        body.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        body.add(buatPanelFoto(), BorderLayout.WEST);
        body.add(kananWrap, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buatPanelFoto() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(KREM_PANEL);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));

        lblFoto.setPreferredSize(new Dimension(UKURAN_FOTO, UKURAN_FOTO));
        lblFoto.setBorder(BorderFactory.createLineBorder(GARIS));
        lblCatatanFoto.setForeground(ABU);
        lblCatatanFoto.setFont(new Font("SansSerif", Font.ITALIC, 11));
        styleTombol(btnPilihFoto, KUNING_TOMBOL, TEKS_GELAP, 140);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(4, 4, 4, 4);
        c.gridy = 0;
        p.add(lblFoto, c);
        c.gridy = 1;
        p.add(btnPilihFoto, c);
        c.gridy = 2;
        c.anchor = GridBagConstraints.NORTH;
        c.weighty = 1;
        p.add(lblCatatanFoto, c);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(p, BorderLayout.NORTH);
        return wrap;
    }

    private JPanel buatSeksiAkun() {
        JPanel p = buatSeksi("Informasi Akun");
        tambahBaris(p, 0, "Username", gayaNilai(lblUsername));
        tambahBaris(p, 1, "Role", gayaNilai(lblRole));
        tambahBaris(p, 2, "Status Akun", gayaNilai(lblStatus));
        return p;
    }

    private JPanel buatSeksiProfil() {
        JPanel p = buatSeksi("Edit Profil");
        tambahBaris(p, 0, "Nama Lengkap", txtNama);
        tambahBaris(p, 1, "Email", txtEmail);
        tambahBaris(p, 2, "No. HP", txtNoHp);
        styleTombol(btnSimpan, KUNING_TOMBOL, TEKS_GELAP, 160);
        tambahTombol(p, 3, btnSimpan);
        return p;
    }

    private JPanel buatSeksiPassword() {
        JPanel p = buatSeksi("Ganti Password");
        tambahBaris(p, 0, "Password Lama", PasswordToggle.bungkus(pwdLama));
        tambahBaris(p, 1, "Password Baru", PasswordToggle.bungkus(pwdBaru));
        tambahBaris(p, 2, "Konfirmasi Password Baru", PasswordToggle.bungkus(pwdKonfirmasi));
        styleTombol(btnGantiPassword, new Color(161, 136, 127), Color.WHITE, 160);
        tambahTombol(p, 3, btnGantiPassword);
        return p;
    }

    private JPanel buatSeksi(String judul) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(KREM_PANEL);
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(GARIS), judul);
        tb.setTitleColor(TEKS_GELAP);
        tb.setTitleFont(new Font("SansSerif", Font.BOLD, 13));
        p.setBorder(BorderFactory.createCompoundBorder(
                tb, BorderFactory.createEmptyBorder(4, 10, 10, 10)));
        return p;
    }

    private void tambahBaris(JPanel p, int baris, String label, JComponent isi) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 4, 5, 4);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridy = baris;
        c.gridx = 0;
        c.weightx = 0;
        c.anchor = GridBagConstraints.WEST;
        JLabel l = new JLabel(label);
        l.setForeground(TEKS_GELAP);
        p.add(l, c);
        c.gridx = 1;
        c.weightx = 1;
        p.add(isi, c);
    }

    private void tambahTombol(JPanel p, int baris, JButton tombol) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 4, 0, 4);
        c.gridy = baris;
        c.gridx = 0;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.EAST;
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        kanan.setOpaque(false);
        kanan.add(tombol);
        c.fill = GridBagConstraints.HORIZONTAL;
        p.add(kanan, c);
    }

    private JLabel gayaNilai(JLabel l) {
        l.setFont(new Font("SansSerif", Font.BOLD, 13));
        l.setForeground(TEKS_GELAP);
        return l;
    }

    private void styleTombol(JButton b, Color bg, Color fg, int lebar) {
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setPreferredSize(new Dimension(lebar, 32));
    }

    private void initEvent() {
        btnPilihFoto.addActionListener(e -> btnPilihFotoActionPerformed());
        btnSimpan.addActionListener(e -> btnSimpanActionPerformed());
        btnGantiPassword.addActionListener(e -> btnGantiPasswordActionPerformed());
    }

    // ---------------------------------------------------------------- Data

    /** Membaca profil user yang sedang login dari database, lalu menampilkannya. */
    private void muatProfil() {
        User sesi = UserSession.getCurrentUser();
        if (sesi == null) {
            JOptionPane.showMessageDialog(this,
                    "Session tidak ditemukan. Silakan login ulang.",
                    "Profil Saya", JOptionPane.WARNING_MESSAGE);
            aktifkanForm(false);
            return;
        }

        try {
            profil = profilDAO.findById(sesi.getIdUser());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Tidak dapat membaca profil: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            aktifkanForm(false);
            return;
        }
        if (profil == null) {
            JOptionPane.showMessageDialog(this,
                    "Data user tidak ditemukan di database.",
                    "Profil Saya", JOptionPane.WARNING_MESSAGE);
            aktifkanForm(false);
            return;
        }

        lblUsername.setText(profil.getUsername());
        lblRole.setText(profil.getRole());
        lblStatus.setText(profil.getStatusAkun());
        lblStatus.setForeground(profil.isAktif()
                ? new Color(34, 120, 60) : new Color(176, 0, 32));

        txtNama.setText(nilai(profil.getNamaLengkap()));
        txtEmail.setText(nilai(profil.getEmail()));
        txtNoHp.setText(nilai(profil.getNoHp()));

        fotoBaru = null;
        lblCatatanFoto.setText(" ");
        BufferedImage foto = FotoProfilUtil.muat(
                profil.getFotoProfil(), UKURAN_FOTO, UKURAN_FOTO);
        if (foto == null) {
            String nama = profil.getNamaLengkap() != null
                    ? profil.getNamaLengkap() : profil.getUsername();
            foto = FotoProfilUtil.placeholder(nama, UKURAN_FOTO);
        }
        lblFoto.setIcon(new ImageIcon(foto));
        aktifkanForm(true);
    }

    private void aktifkanForm(boolean aktif) {
        txtNama.setEnabled(aktif);
        txtEmail.setEnabled(aktif);
        txtNoHp.setEnabled(aktif);
        btnSimpan.setEnabled(aktif);
        btnPilihFoto.setEnabled(aktif);
        pwdLama.setEnabled(aktif);
        pwdBaru.setEnabled(aktif);
        pwdKonfirmasi.setEnabled(aktif);
        btnGantiPassword.setEnabled(aktif);
    }

    private String nilai(String s) {
        return s == null ? "" : s;
    }

    // --------------------------------------------------------------- Event

    private void btnPilihFotoActionPerformed() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Pilih Foto Profil");
        fc.setFileFilter(new FileNameExtensionFilter(
                "Gambar (JPG, PNG)", "jpg", "jpeg", "png"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = fc.getSelectedFile();
        String error = FotoProfilUtil.validasi(file);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error,
                    "Foto Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BufferedImage preview = FotoProfilUtil.muat(file, UKURAN_FOTO, UKURAN_FOTO);
        if (preview == null) {
            JOptionPane.showMessageDialog(this, "Foto tidak dapat ditampilkan.",
                    "Foto Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }
        fotoBaru = file;
        lblFoto.setIcon(new ImageIcon(preview));
        lblCatatanFoto.setText("<html><center>Klik <b>Simpan Perubahan</b><br>"
                + "untuk menyimpan foto</center></html>");
    }

    private void btnSimpanActionPerformed() {
        if (profil == null) {
            return;
        }
        String nama = txtNama.getText().trim();
        String email = txtEmail.getText().trim();
        String noHp = ProfilValidator.normalisasiNoHp(txtNoHp.getText());

        String error = ProfilValidator.validasiProfil(nama, email, noHp);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error,
                    "Data Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            String foto = profil.getFotoProfil();
            if (fotoBaru != null) {
                foto = FotoProfilUtil.simpan(fotoBaru, profil.getIdUser());
            }
            profilDAO.updateProfil(profil.getIdUser(), nama, email, noHp, foto);
            muatProfil();   // tampilkan ulang data hasil simpan (dari database)
            JOptionPane.showMessageDialog(this, "Profil berhasil disimpan.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan profil: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan foto: " + ex.getMessage(),
                    "Foto Gagal", JOptionPane.ERROR_MESSAGE);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void btnGantiPasswordActionPerformed() {
        if (profil == null) {
            return;
        }
        char[] lama = pwdLama.getPassword();
        char[] baru = pwdBaru.getPassword();
        char[] konfirmasi = pwdKonfirmasi.getPassword();

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            profilDAO.gantiPassword(profil.getIdUser(), lama, baru, konfirmasi);
            pwdLama.setText("");
            pwdBaru.setText("");
            pwdKonfirmasi.setText("");
            JOptionPane.showMessageDialog(this,
                    "Password berhasil diubah.\n"
                    + "Silakan Logout, lalu login kembali dengan password baru.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            // pesan validasi (password lama salah, kosong, tidak sama, dst.)
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Ganti Password Gagal", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mengganti password: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(lama, '\0');
            Arrays.fill(baru, '\0');
            Arrays.fill(konfirmasi, '\0');
            setCursor(Cursor.getDefaultCursor());
        }
    }
}