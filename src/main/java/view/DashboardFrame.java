package view;

import Model.User;
import Model.UserProfile;
import dao.ProfilDAO;
import util.FotoProfilUtil;
import java.awt.Cursor;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.sql.SQLException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.net.URL;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import util.UserSession;
import util.WindowManager;

/**
 * Lobby aplikasi: menu Master, Transaksi, Laporan, Keluar.
 * Menu disesuaikan dengan role user yang tersimpan di UserSession.
 */
public class DashboardFrame extends JFrame {

    private static final Color KUNING_HEADER = new Color(247, 207, 95);
    private static final Color KREM_LATAR = new Color(255, 251, 235);
    private static final Color KREM_PANEL = new Color(255, 253, 244);
    private static final Color GARIS = new Color(230, 200, 110);
    private static final Color KUNING_TOMBOL = new Color(244, 193, 62);
    private static final Color TEKS_GELAP = new Color(90, 64, 0);
    private static final Color ABU = new Color(161, 136, 127);

    // ===== Status =====
    private final JLabel lblUser = new JLabel("-");
    private final JLabel lblRole = new JLabel("-");

    private final JLabel lblSapaan = new JLabel();
    private final JLabel lblMode = new JLabel();
    private final JLabel lblAkses = new JLabel();
    private final JLabel lblStatus = new JLabel();
    private final JLabel lblAvatar = new JLabel();

    // ===== Menu =====
    private final JMenuBar menuBar = new JMenuBar();
    private final JMenu menuMaster = new JMenu("Master");
    private final JMenuItem miPeserta = new JMenuItem("Peserta");
    private final JMenuItem miInstruktur = new JMenuItem("Instruktur");
    private final JMenuItem miKursus = new JMenuItem("Kursus");
    private final JMenuItem miKelas = new JMenuItem("Kelas");

    private final JMenu menuTransaksi = new JMenu("Transaksi");
    private final JMenuItem miPendaftaran = new JMenuItem("Pendaftaran");
    private final JMenuItem miPembayaran = new JMenuItem("Pembayaran");
    private final JMenuItem miKehadiran = new JMenuItem("Kehadiran");

    private final JMenu menuLaporan = new JMenu("Laporan");
    private final JMenuItem miLaporanPeserta = new JMenuItem("Laporan Peserta");
    private final JMenuItem miLaporanPendaftaran = new JMenuItem("Laporan Pendaftaran");
    private final JMenuItem miLaporanPembayaran = new JMenuItem("Laporan Pembayaran");

    private final JMenu menuAkun = new JMenu("Akun");
    private final JMenuItem miProfil = new JMenuItem("Profil Saya");

    private final JMenu menuKeluar = new JMenu("Keluar");
    private final JMenuItem miLogout = new JMenuItem("Logout");
    private final JMenuItem miTutup = new JMenuItem("Tutup Aplikasi");

    // ===== Popup menu =====
    private final JPopupMenu popupDashboard = new JPopupMenu();
    private final JMenuItem miTentang = new JMenuItem("Tentang Aplikasi");
    private final JMenuItem miRefresh = new JMenuItem("Refresh");

    public DashboardFrame() {
        setTitle("Dashboard - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(KREM_LATAR);
        setLayout(new BorderLayout());

        initMenu();
        initKonten();
        initEvent();

        setSize(1100, 660);
        setMinimumSize(new java.awt.Dimension(980, 600));
        setLocationRelativeTo(null);
        applySession();
    }

    // ------------------------------------------------------------------ UI

    private void initMenu() {
        menuMaster.add(miPeserta);
        menuMaster.add(miInstruktur);
        menuMaster.add(miKursus);
        menuMaster.add(miKelas);

        menuTransaksi.add(miPendaftaran);
        menuTransaksi.add(miPembayaran);
        menuTransaksi.add(miKehadiran);

        menuLaporan.add(miLaporanPeserta);
        menuLaporan.add(miLaporanPendaftaran);
        menuLaporan.add(miLaporanPembayaran);

        menuAkun.add(miProfil);

        menuKeluar.add(miLogout);
        menuKeluar.addSeparator();
        menuKeluar.add(miTutup);

        menuBar.add(menuMaster);
        menuBar.add(menuTransaksi);
        menuBar.add(menuLaporan);
        menuBar.add(menuAkun);
        menuBar.add(menuKeluar);

        // Icon dari resource project (portable), bukan path komputer pribadi
        miPeserta.setIcon(loadIcon("/icons/peserta.png"));
        miInstruktur.setIcon(loadIcon("/icons/instruktur.png"));
        miKursus.setIcon(loadIcon("/icons/kursus.png"));
        miKelas.setIcon(loadIcon("/icons/kelas.png"));

        popupDashboard.add(miTentang);
        popupDashboard.add(miRefresh);
    }

    private void initKonten() {
        // ---- Header: judul, menu di tengah, info user di kanan ----
        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setBackground(KUNING_HEADER);
        header.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        JPanel judul = new JPanel(new GridLayout(2, 1));
        judul.setOpaque(false);
        judul.add(teks("SIKURSUS", Font.BOLD, 18, TEKS_GELAP));
        judul.add(teks("Aplikasi Desktop Kursus", Font.PLAIN, 11, TEKS_GELAP));

        menuBar.setOpaque(false);
        menuBar.setBorderPainted(false);
        for (JMenu menu : new JMenu[]{menuMaster, menuTransaksi, menuLaporan, menuAkun, menuKeluar}) {
            menu.setOpaque(false);
            menu.setFont(new Font("SansSerif", Font.BOLD, 13));
            menu.setForeground(TEKS_GELAP);
            menu.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        }
        JPanel tengah = new JPanel(new GridBagLayout());
        tengah.setOpaque(false);
        tengah.add(menuBar);

        JPanel info = new JPanel(new GridLayout(2, 1));
        info.setOpaque(false);
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblRole.setFont(new Font("SansSerif", Font.PLAIN, 11));
        for (JLabel l : new JLabel[]{lblUser, lblRole}) {
            l.setForeground(TEKS_GELAP);
            l.setHorizontalAlignment(SwingConstants.RIGHT);
            info.add(l);
        }
        JPanel kotakUser = new JPanel(new BorderLayout(10, 0));
        kotakUser.setBackground(KREM_PANEL);
        kotakUser.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS),
                BorderFactory.createEmptyBorder(4, 14, 4, 8)));
        lblAvatar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblAvatar.setToolTipText("Profil Saya");
        kotakUser.add(info, BorderLayout.CENTER);
        kotakUser.add(lblAvatar, BorderLayout.EAST);

        header.add(judul, BorderLayout.WEST);
        header.add(tengah, BorderLayout.CENTER);
        header.add(kotakUser, BorderLayout.EAST);

        // ---- Banner sapaan ----
        JPanel banner = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, KUNING_TOMBOL, getWidth(), 0, KUNING_HEADER));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        banner.setOpaque(false);
        banner.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JPanel sapaan = new JPanel(new GridLayout(2, 1, 0, 4));
        sapaan.setOpaque(false);
        lblSapaan.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblSapaan.setForeground(TEKS_GELAP);
        sapaan.add(lblSapaan);
        sapaan.add(teks("Atur data kursus, transaksi, kehadiran, dan laporan dari halaman ini.",
                Font.PLAIN, 12, TEKS_GELAP));
        lblMode.setOpaque(true);
        lblMode.setBackground(KREM_PANEL);
        lblMode.setForeground(TEKS_GELAP);
        lblMode.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblMode.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.setOpaque(false);
        kanan.add(lblMode);
        banner.add(sapaan, BorderLayout.CENTER);
        banner.add(kanan, BorderLayout.EAST);

        // ---- Tiga kartu ringkasan ----
        JPanel kartu = new JPanel(new GridLayout(1, 3, 14, 0));
        kartu.setOpaque(false);
        kartu.add(kartu("HAK AKSES", lblAkses, "Menu mengikuti role akun"));
        kartu.add(kartu("PENGGUNA AKTIF", lblStatus, "Sedang login di aplikasi"));
        kartu.add(kartu("LAPORAN", new JLabel("3 Laporan"), "Peserta, Pendaftaran, Pembayaran"));

        // ---- Dua panel informasi ----
        JPanel bawah = new JPanel(new GridLayout(1, 2, 14, 0));
        bawah.setOpaque(false);
        bawah.add(panelInfo("Daftar Menu", Color.WHITE,
                "Master: data Peserta, Instruktur, Kursus, Kelas",
                "Transaksi: Pendaftaran, Pembayaran, Kehadiran",
                "Laporan: cetak data peserta dan transaksi"));
        bawah.add(panelInfo("Alur Pemakaian", KREM_PANEL,
                "1. Siapkan data master terlebih dahulu",
                "2. Daftarkan peserta, lalu catat pembayaran dan kehadiran",
                "3. Klik foto di kanan atas untuk membuka profil"));

        // ---- Area dashboard (klik kanan = popup menu) ----
        JPanel area = new JPanel(new GridBagLayout());
        area.setBackground(KREM_LATAR);
        area.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        area.setComponentPopupMenu(popupDashboard);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(0, 0, 14, 0);
        area.add(banner, c);
        area.add(kartu, c);
        c.weighty = 1;
        c.insets = new Insets(0, 0, 0, 0);
        area.add(bawah, c);
        for (JPanel p : new JPanel[]{banner, kartu, bawah}) {
            p.setInheritsPopupMenu(true);
        }

        add(header, BorderLayout.NORTH);
        add(area, BorderLayout.CENTER);
    }

    private static JLabel teks(String isi, int gaya, int ukuran, Color warna) {
        JLabel l = new JLabel(isi);
        l.setFont(new Font("SansSerif", gaya, ukuran));
        l.setForeground(warna);
        return l;
    }

    private JPanel kartu(String judul, JLabel nilai, String catatan) {
        JPanel p = new JPanel(new GridLayout(3, 1, 0, 4));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(3, 0, 0, 0, KUNING_TOMBOL),
                        BorderFactory.createLineBorder(GARIS)),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        nilai.setFont(new Font("SansSerif", Font.BOLD, 17));
        nilai.setForeground(TEKS_GELAP);
        p.add(teks(judul, Font.BOLD, 11, ABU));
        p.add(nilai);
        p.add(teks(catatan, Font.PLAIN, 11, ABU));
        return p;
    }

    private JPanel panelInfo(String judul, Color latar, String... baris) {
        JPanel isi = new JPanel(new GridLayout(0, 1, 0, 8));
        isi.setOpaque(false);
        isi.add(teks(judul, Font.BOLD, 14, TEKS_GELAP));
        for (String b : baris) {
            isi.add(teks(b, Font.PLAIN, 12, TEKS_GELAP));
        }
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(latar);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        p.add(isi, BorderLayout.NORTH);
        return p;
    }

    /** Foto profil bulat; memakai inisial jika belum ada foto. */
    private void muatAvatar() {
        User user = UserSession.getCurrentUser();
        if (user == null) {
            return;
        }
        BufferedImage foto = null;
        try {
            UserProfile profil = new ProfilDAO().findById(user.getIdUser());
            if (profil != null) {
                foto = FotoProfilUtil.muat(profil.getFotoProfil(), 200, 200);
            }
        } catch (SQLException ex) {
            // foto tidak wajib: pakai inisial
        }
        if (foto == null) {
            foto = FotoProfilUtil.placeholder(user.getUsername(), 80);
        }
        int n = 40;
        BufferedImage bulat = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = bulat.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setClip(new Ellipse2D.Float(0, 0, n, n));
        int sisi = Math.min(foto.getWidth(), foto.getHeight());
        int x = (foto.getWidth() - sisi) / 2;
        int y = (foto.getHeight() - sisi) / 2;
        g.drawImage(foto, 0, 0, n, n, x, y, x + sisi, y + sisi, null);
        g.dispose();
        lblAvatar.setIcon(new ImageIcon(bulat));
    }

    private void initEvent() {
        miPeserta.addActionListener(e -> WindowManager.open(FormPeserta.class, FormPeserta::new));
        miInstruktur.addActionListener(e -> WindowManager.open(InstrukturFrame.class, InstrukturFrame::new));
        miKursus.addActionListener(e -> WindowManager.open(KursusFrame.class, KursusFrame::new));
        miKelas.addActionListener(e -> WindowManager.open(KelasFrame.class, KelasFrame::new));

        miPendaftaran.addActionListener(e -> WindowManager.open(FormPendaftaran.class, FormPendaftaran::new));
        miPembayaran.addActionListener(e -> WindowManager.open(FormPembayaran.class, FormPembayaran::new));
        // UAS III: Modul Kehadiran
        miKehadiran.addActionListener(e -> WindowManager.open(FormKehadiran.class, FormKehadiran::new));
        miLaporanPeserta.addActionListener(e -> report.ReportService.tampilkanLaporanPeserta());
        miLaporanPendaftaran.addActionListener(e -> WindowManager.open(FormPendaftaran.class, FormPendaftaran::new));
        miLaporanPembayaran.addActionListener(e -> WindowManager.open(FormLaporanPembayaran.class, FormLaporanPembayaran::new));

        // UAS I: Profil Saya (data diambil dari UserSession)
        miProfil.addActionListener(e -> WindowManager.open(ProfilSayaFrame.class, ProfilSayaFrame::new));

        lblAvatar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                miProfil.doClick();
            }
        });
        // foto diperbarui saat kembali dari Profil Saya
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                muatAvatar();
            }
        });

        miLogout.addActionListener(e -> miLogoutActionPerformed());
        miTutup.addActionListener(e -> miTutupActionPerformed());

        miTentang.addActionListener(e -> info(
                "SIKURSUS Desktop\nProject PBO - Program Studi Informatika"));
        miRefresh.addActionListener(e -> {
            applySession();
            repaint();
        });
    }

    // ------------------------------------------------------------- Session

    /** Membaca UserSession lalu mengatur label dan hak akses menu sesuai role. */
    private void applySession() {
        User user = UserSession.getCurrentUser();

        if (user == null) {
            JOptionPane.showMessageDialog(this,
                    "Session tidak ditemukan. Silakan login ulang.");
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
            return;
        }

        lblUser.setText(user.getUsername());
        lblRole.setText("Role: " + user.getRole());
        lblSapaan.setText("Halo, " + user.getUsername() + "! Selamat bekerja");
        lblMode.setText("MODE " + user.getRole().toUpperCase());
        lblAkses.setText(user.isAdmin() ? "Lengkap (Admin)" : "Terbatas (Operator)");
        lblStatus.setText(user.getUsername());
        muatAvatar();

        boolean admin = user.isAdmin();
        miInstruktur.setEnabled(admin);
        miKursus.setEnabled(admin);
        miKelas.setEnabled(admin);

        miPeserta.setEnabled(true);
        menuTransaksi.setEnabled(true);
        menuLaporan.setEnabled(true);
        menuAkun.setEnabled(true);   // semua role boleh membuka profilnya sendiri
    }

    // --------------------------------------------------------------- Event

    private void miLogoutActionPerformed() {
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Logout dari aplikasi?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION);

        if (pilihan == JOptionPane.YES_OPTION) {
            WindowManager.closeAll();   // 1. tutup semua form child
            UserSession.clear();        // 2. hapus session
            dispose();                  // 3. tutup dashboard
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true)); // 4. kembali ke login
        }
    }

    private void miTutupActionPerformed() {
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Tutup aplikasi SIKURSUS?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);

        if (pilihan == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    // ------------------------------------------------------------- Helper

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan);
    }

    /** Memuat icon dari classpath (src/main/resources/icons). Null jika tidak ada. */
    private ImageIcon loadIcon(String path) {
        URL url = getClass().getResource(path);
        return url == null ? null : new ImageIcon(url);
    }
}