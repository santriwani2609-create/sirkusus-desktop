package view;

import Model.Pembayaran;
import dao.PembayaranDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import report.LaporanPembayaran;

/**
 * Transaksi Pembayaran: simpan, ubah, hapus, cari, dan cetak
 * (kuitansi, semua data, atau per periode tanggal).
 *
 * ID pembayaran selalu dibaca dari baris tabel yang dipilih (kolom 0),
 * tidak ditulis langsung di kode.
 */
public class FormPembayaran extends JFrame {

    // ===== Warna =====
    private static final Color KUNING_HEADER = new Color(247, 207, 95);
    private static final Color KUNING_TOMBOL = new Color(244, 193, 62);   // Simpan
    private static final Color JINGGA = new Color(255, 167, 38);          // Ubah
    private static final Color KUNING_TABEL = new Color(255, 232, 150);
    private static final Color KUNING_PILIH = new Color(255, 236, 170);
    private static final Color KREM_LATAR = new Color(255, 251, 235);
    private static final Color KREM_PANEL = new Color(255, 253, 244);
    private static final Color GARIS = new Color(230, 200, 110);
    private static final Color TEKS_GELAP = new Color(90, 64, 0);
    private static final Color MERAH = new Color(229, 115, 115);          // Hapus
    private static final Color ABU = new Color(161, 136, 127);            // Reset
    private static final Color HIJAU = new Color(102, 187, 106);          // Cetak / Cari

    // ===== Kolom tabel =====
    private static final int KOL_ID = 0;
    private static final int KOL_PENDAFTARAN = 1;
    private static final int KOL_PESERTA = 2;
    private static final int KOL_KELAS = 3;
    private static final int KOL_TANGGAL = 4;
    private static final int KOL_NOMINAL = 5;
    private static final int KOL_METODE = 6;
    private static final int KOL_STATUS = 7;

    // ===== Input form =====
    private final JComboBox<PembayaranDAO.Item> cbPendaftar = new JComboBox<>();
    private final JTextField txtTanggal = new JTextField();
    private final JTextField txtNominal = new JTextField();
    private final JComboBox<String> cbMetode
            = new JComboBox<>(new String[]{"TUNAI", "TRANSFER", "QRIS"});
    private final JComboBox<String> cbStatus
            = new JComboBox<>(new String[]{"LUNAS", "PENDING"});

    // ===== Tombol =====
    private final JButton btnSimpan = new JButton("Simpan");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnReset = new JButton("Reset");
    private final JButton btnCetakSemua = new JButton("Cetak Semua");
    private final JButton btnCetakKuitansi = new JButton("Cetak Kuitansi");

    // ===== Pencarian & periode =====
    private final JTextField txtCari = new JTextField();
    private final JButton btnCari = new JButton("Cari");
    private final JTextField txtAwal = new JTextField();
    private final JTextField txtAkhir = new JTextField();
    private final JButton btnCetakPeriode = new JButton("Cetak Periode");

    private final JTable tblPembayaran = new JTable();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Pendaftaran", "Peserta", "Kelas",
                "Tanggal", "Nominal", "Metode", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final PembayaranDAO dao;
    private boolean sedangMemuat = false;   // cegah listener tabel jalan saat tabel diisi ulang

    public FormPembayaran() {
        this(new PembayaranDAO());
    }

    public FormPembayaran(PembayaranDAO dao) {
        this.dao = dao;
        setTitle("Transaksi Pembayaran - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(KREM_LATAR);
        setLayout(new BorderLayout());

        add(buatHeader(), BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setBackground(KREM_LATAR);
        isi.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        isi.add(buatPanelForm(), BorderLayout.NORTH);
        isi.add(buatPanelData(), BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);

        aturTabel();
        gayaInput();
        pasangEvent();

        muatPendaftar();
        muatTabel();
        kosongkanForm();

        setSize(1150, 760);
        setLocationRelativeTo(null);

        // kursor langsung di kolom Nominal saat form dibuka
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                txtNominal.requestFocusInWindow();
            }
        });
    }

    // =====================================================
    // TAMPILAN
    // =====================================================
    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(KUNING_HEADER);
        header.setPreferredSize(new Dimension(100, 60));

        JLabel judul = new JLabel("Transaksi Pembayaran", SwingConstants.CENTER);
        Font dasar = UIManager.getFont("Label.font");
        judul.setFont(dasar.deriveFont(Font.BOLD, 18f));
        judul.setForeground(TEKS_GELAP);
        header.add(judul, BorderLayout.CENTER);
        return header;
    }

    private JPanel buatPanelForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(KREM_PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                borderJudul("Form Pembayaran"),
                BorderFactory.createEmptyBorder(2, 10, 8, 10)));

        tambahBaris(panel, 0, "Pendaftar", cbPendaftar);
        tambahBaris(panel, 1, "Tanggal Bayar (yyyy-MM-dd)", txtTanggal);
        tambahBaris(panel, 2, "Nominal", txtNominal);
        tambahBaris(panel, 3, "Metode", cbMetode);
        tambahBaris(panel, 4, "Status", cbStatus);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
        tombol.setOpaque(false);
        gayaTombol(btnSimpan, KUNING_TOMBOL, TEKS_GELAP);
        gayaTombol(btnUbah, JINGGA, TEKS_GELAP);
        gayaTombol(btnHapus, MERAH, Color.WHITE);
        gayaTombol(btnReset, ABU, Color.WHITE);
        gayaTombol(btnCetakSemua, HIJAU, Color.WHITE);
        gayaTombol(btnCetakKuitansi, HIJAU, Color.WHITE);
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnReset);
        tombol.add(btnCetakSemua);
        tombol.add(btnCetakKuitansi);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 5;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(8, 0, 0, 0);
        panel.add(tombol, c);
        return panel;
    }

    private JPanel buatPanelData() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBackground(KREM_PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                borderJudul("Data Pembayaran"),
                BorderFactory.createEmptyBorder(0, 6, 6, 6)));

        JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        baris.setOpaque(false);
        baris.add(label("Cari"));
        lebarkan(txtCari, 175);
        baris.add(txtCari);
        gayaTombol(btnCari, HIJAU, Color.WHITE);
        baris.add(btnCari);

        JLabel lblAwal = label("Awal");
        lblAwal.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        baris.add(lblAwal);
        lebarkan(txtAwal, 90);
        baris.add(txtAwal);
        baris.add(label("Akhir"));
        lebarkan(txtAkhir, 90);
        baris.add(txtAkhir);
        gayaTombol(btnCetakPeriode, HIJAU, Color.WHITE);
        baris.add(btnCetakPeriode);

        JScrollPane scroll = new JScrollPane(tblPembayaran);
        scroll.setBorder(BorderFactory.createLineBorder(GARIS));
        scroll.getViewport().setBackground(Color.WHITE);

        panel.add(baris, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void tambahBaris(JPanel panel, int baris, String label, Component isi) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = baris;
        c.insets = new Insets(6, 5, 6, 5);

        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(6, 5, 6, 36);
        panel.add(label(label), c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 0, 6, 0);
        Dimension d = isi.getPreferredSize();
        isi.setPreferredSize(new Dimension(d.width, 27));
        panel.add(isi, c);
    }

    private void gayaTombol(JButton b, Color warna, Color teks) {
        b.setBackground(warna);
        b.setForeground(teks);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(warna.darker()),
                BorderFactory.createEmptyBorder(8, 27, 8, 27)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private JLabel label(String teks) {
        JLabel l = new JLabel(teks);
        l.setForeground(TEKS_GELAP);
        return l;
    }

    private TitledBorder borderJudul(String judul) {
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(GARIS), judul);
        tb.setTitleColor(TEKS_GELAP);
        return tb;
    }

    /** Warna kolom isian dan combo. */
    private void gayaInput() {
        JTextField[] kolom = {txtTanggal, txtNominal, txtCari, txtAwal, txtAkhir};
        for (JTextField tf : kolom) {
            tf.setForeground(TEKS_GELAP);
            tf.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(GARIS),
                    BorderFactory.createEmptyBorder(2, 6, 2, 6)));
        }
        JComboBox<?>[] combo = {cbPendaftar, cbMetode, cbStatus};
        for (JComboBox<?> cb : combo) {
            cb.setBackground(Color.WHITE);
            cb.setForeground(TEKS_GELAP);
        }
    }

    private void lebarkan(JTextField tf, int lebar) {
        Dimension d = tf.getPreferredSize();
        tf.setPreferredSize(new Dimension(lebar, Math.max(d.height, 26)));
    }

    // =====================================================
    // TABEL - ID pembayaran ada di kolom 0
    // =====================================================
    private void aturTabel() {
        tblPembayaran.setModel(model);
        tblPembayaran.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPembayaran.setRowHeight(27);
        tblPembayaran.setGridColor(new Color(240, 225, 170));
        tblPembayaran.setSelectionBackground(KUNING_PILIH);
        tblPembayaran.setSelectionForeground(TEKS_GELAP);
        tblPembayaran.setForeground(TEKS_GELAP);
        tblPembayaran.setFillsViewportHeight(true);
        tblPembayaran.getTableHeader().setBackground(KUNING_TABEL);
        tblPembayaran.getTableHeader().setForeground(TEKS_GELAP);
        tblPembayaran.getTableHeader().setReorderingAllowed(false);

        // ID sedikit lebih sempit dari kolom lain
        tblPembayaran.getColumnModel().getColumn(KOL_ID).setPreferredWidth(50);
        for (int i = 1; i < model.getColumnCount(); i++) {
            tblPembayaran.getColumnModel().getColumn(i).setPreferredWidth(75);
        }

        // Urut default: Kelas A-Z. Angka diurutkan sebagai angka, bukan teks.
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        sorter.setComparator(KOL_ID, (a, b) -> Integer.compare((Integer) a, (Integer) b));
        sorter.setComparator(KOL_PENDAFTARAN, (a, b) -> Integer.compare((Integer) a, (Integer) b));
        sorter.setComparator(KOL_NOMINAL, (a, b) -> ((BigDecimal) a).compareTo((BigDecimal) b));
        sorter.setSortKeys(Collections.singletonList(
                new RowSorter.SortKey(KOL_KELAS, SortOrder.ASCENDING)));
        tblPembayaran.setRowSorter(sorter);
    }

    private void muatTabel() {
        muatTabel(txtCari.getText());
    }

    private void muatTabel(String kataKunci) {
        sedangMemuat = true;
        try {
            model.setRowCount(0);   // kosongkan dulu supaya data tidak dobel
            List<Pembayaran> data = dao.cari(kataKunci);
            for (Pembayaran p : data) {
                model.addRow(new Object[]{
                    p.getIdPembayaran(),
                    p.getIdPendaftaran(),
                    p.getNamaPeserta(),
                    p.getNamaKelas(),
                    p.getTanggalBayar().toString(),   // yyyy-MM-dd
                    p.getNominal(),
                    p.getMetode(),
                    p.getStatus()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data pembayaran:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            sedangMemuat = false;
        }
    }

    private void muatPendaftar() {
        try {
            cbPendaftar.removeAllItems();
            for (PembayaranDAO.Item item : dao.findPendaftaran()) {
                cbPendaftar.addItem(item);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat daftar pendaftar:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =====================================================
    // EVENT
    // =====================================================
    private void pasangEvent() {
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> reset());
        btnCetakSemua.addActionListener(e -> LaporanPembayaran.cetakSemua());
        btnCetakKuitansi.addActionListener(e -> cetakKuitansi());
        btnCari.addActionListener(e -> cari());
        txtCari.addActionListener(e -> cari());   // tekan Enter di kolom cari
        btnCetakPeriode.addActionListener(e -> cetakPeriode());

        // Klik baris -> data tampil di form
        tblPembayaran.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !sedangMemuat) {
                isiFormDariBaris();
            }
        });
    }

    private void isiFormDariBaris() {
        int baris = tblPembayaran.getSelectedRow();
        if (baris == -1) {
            return;
        }
        int idPendaftaran = (Integer) tblPembayaran.getValueAt(baris, KOL_PENDAFTARAN);
        for (int i = 0; i < cbPendaftar.getItemCount(); i++) {
            if (cbPendaftar.getItemAt(i).getId() == idPendaftaran) {
                cbPendaftar.setSelectedIndex(i);
                break;
            }
        }
        txtTanggal.setText(String.valueOf(tblPembayaran.getValueAt(baris, KOL_TANGGAL)));
        txtNominal.setText(String.valueOf(tblPembayaran.getValueAt(baris, KOL_NOMINAL)));
        cbMetode.setSelectedItem(tblPembayaran.getValueAt(baris, KOL_METODE));
        cbStatus.setSelectedItem(tblPembayaran.getValueAt(baris, KOL_STATUS));
    }

    private void kosongkanForm() {
        if (cbPendaftar.getItemCount() > 0) {
            cbPendaftar.setSelectedIndex(0);
        }
        txtTanggal.setText(LocalDate.now().toString());
        txtNominal.setText("");
        cbMetode.setSelectedIndex(0);
        cbStatus.setSelectedIndex(0);
        txtAwal.setText(LocalDate.now().toString());
        txtAkhir.setText(LocalDate.now().toString());
        tblPembayaran.clearSelection();
    }

    private void simpan() {
        Pembayaran p = bacaForm(0);
        if (p == null) {
            return;
        }
        try {
            if (dao.insert(p)) {
                info("Data pembayaran berhasil disimpan.");
                muatTabel();
                kosongkanForm();
            }
        } catch (SQLException ex) {
            gagalDatabase("menyimpan", ex);
        }
    }

    private void ubah() {
        int baris = tblPembayaran.getSelectedRow();
        if (baris == -1) {
            info("Pilih satu data pembayaran di tabel terlebih dahulu.");
            return;
        }
        int id = (Integer) tblPembayaran.getValueAt(baris, KOL_ID);
        Pembayaran p = bacaForm(id);
        if (p == null) {
            return;
        }
        try {
            if (dao.update(p)) {
                info("Data pembayaran berhasil diubah.");
                muatTabel();
                kosongkanForm();
            }
        } catch (SQLException ex) {
            gagalDatabase("mengubah", ex);
        }
    }

    private void hapus() {
        int baris = tblPembayaran.getSelectedRow();
        if (baris == -1) {
            info("Pilih satu data pembayaran di tabel terlebih dahulu.");
            return;
        }
        int id = (Integer) tblPembayaran.getValueAt(baris, KOL_ID);
        String nama = String.valueOf(tblPembayaran.getValueAt(baris, KOL_PESERTA));

        int jawab = JOptionPane.showConfirmDialog(this,
                "Yakin menghapus pembayaran " + nama + " (ID " + id + ")?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (dao.delete(id)) {
                info("Data pembayaran berhasil dihapus.");
                muatTabel();
                kosongkanForm();
            }
        } catch (SQLException ex) {
            gagalDatabase("menghapus", ex);
        }
    }

    private void reset() {
        txtCari.setText("");
        muatPendaftar();
        muatTabel();
        kosongkanForm();
    }

    private void cari() {
        String kunci = txtCari.getText().trim();
        muatTabel(kunci);
        if (!kunci.isEmpty() && model.getRowCount() == 0) {
            info("Data dengan kata kunci \"" + kunci + "\" tidak ditemukan.");
        }
    }

    private void cetakKuitansi() {
        int baris = tblPembayaran.getSelectedRow();
        if (baris == -1) {
            info("Pilih satu data pembayaran di tabel terlebih dahulu.");
            return;
        }
        int idPembayaran = (Integer) tblPembayaran.getValueAt(baris, KOL_ID);
        LaporanPembayaran.cetakKuitansi(idPembayaran);
    }

    private void cetakPeriode() {
        try {
            LocalDate awal = LocalDate.parse(txtAwal.getText().trim());
            LocalDate akhir = LocalDate.parse(txtAkhir.getText().trim());
            if (awal.isAfter(akhir)) {
                peringatan("Tanggal awal tidak boleh setelah tanggal akhir.");
                return;
            }
            LaporanPembayaran.cetakPeriode(Date.valueOf(awal), Date.valueOf(akhir));
        } catch (DateTimeParseException ex) {
            peringatan("Format tanggal harus yyyy-MM-dd, contoh 2026-12-08.");
        }
    }

    // =====================================================
    // BANTUAN
    // =====================================================
    /** Membaca dan memvalidasi isi form. Mengembalikan null jika ada yang tidak valid. */
    private Pembayaran bacaForm(int idPembayaran) {
        PembayaranDAO.Item pendaftar = (PembayaranDAO.Item) cbPendaftar.getSelectedItem();
        if (pendaftar == null) {
            peringatan("Pendaftar wajib dipilih.");
            return null;
        }
        Date tanggal;
        try {
            tanggal = Date.valueOf(LocalDate.parse(txtTanggal.getText().trim()));
        } catch (DateTimeParseException ex) {
            peringatan("Tanggal bayar harus berformat yyyy-MM-dd, contoh 2026-12-08.");
            return null;
        }
        BigDecimal nominal;
        try {
            nominal = bacaNominal(txtNominal.getText());
        } catch (IllegalArgumentException ex) {
            peringatan(ex.getMessage());
            return null;
        }
        try {
            return new Pembayaran(idPembayaran, pendaftar.getId(), tanggal, nominal,
                    (String) cbMetode.getSelectedItem(), (String) cbStatus.getSelectedItem());
        } catch (IllegalArgumentException ex) {
            peringatan(ex.getMessage());
            return null;
        }
    }

    /** Menerima "650000", "650000.00", "650.000", atau "Rp650.000". */
    static BigDecimal bacaNominal(String teks) {
        String t = teks == null ? "" : teks.replace("Rp", "").replace("rp", "").trim();
        if (t.matches("\\d{1,3}(\\.\\d{3})+(,\\d{1,2})?")) {
            t = t.replace(".", "").replace(',', '.');   // format Indonesia
        } else {
            t = t.replace(',', '.');
        }
        if (!t.matches("\\d+(\\.\\d{1,2})?")) {
            throw new IllegalArgumentException("Nominal harus berupa angka, contoh 650000");
        }
        return new BigDecimal(t).setScale(2, RoundingMode.HALF_UP);
    }

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi", JOptionPane.WARNING_MESSAGE);
    }

    private void gagalDatabase(String aksi, SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Gagal " + aksi + " data:\n" + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}
