package view;

import Model.Kehadiran;
import Model.Opsi;
import dao.KehadiranDAO;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** UAS III: form kehadiran peserta (Simpan, Ubah, Hapus, Reset). */
public class FormKehadiran extends JFrame {

    private static final Color KUNING = new Color(247, 207, 95);
    private static final Color KREM = new Color(255, 251, 235);
    private static final Color TEKS = new Color(90, 64, 0);

    private final JComboBox<Opsi> cbPendaftaran = new JComboBox<>();
    private final JSpinner spPertemuan = new JSpinner(new SpinnerNumberModel(1, 1, 16, 1));
    private final JTextField txtTanggal = new JTextField();
    private final JComboBox<String> cbStatus
            = new JComboBox<>(new String[]{"HADIR", "IZIN", "SAKIT", "ALPA"});
    private final JTextField txtKeterangan = new JTextField();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Peserta", "Kelas", "Pertemuan", "Tanggal", "Status", "Keterangan"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final List<Kehadiran> data = new ArrayList<>();
    private final KehadiranDAO dao;

    public FormKehadiran() {
        this(new KehadiranDAO());
    }

    public FormKehadiran(KehadiranDAO dao) {
        this.dao = dao;
        setTitle("Kehadiran - SIKURSUS Desktop");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(KREM);

        JLabel judul = new JLabel("Kehadiran Peserta", SwingConstants.CENTER);
        judul.setFont(new Font("SansSerif", Font.BOLD, 22));
        judul.setForeground(TEKS);
        judul.setOpaque(true);
        judul.setBackground(KUNING);
        judul.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        baris(form, 0, "Peserta/Pendaftaran", cbPendaftaran);
        baris(form, 1, "Pertemuan", spPertemuan);
        baris(form, 2, "Tanggal (yyyy-MM-dd)", txtTanggal);
        baris(form, 3, "Status", cbStatus);
        baris(form, 4, "Keterangan", txtKeterangan);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
        tombol.setOpaque(false);
        tombol.add(tombol("Simpan", new Color(244, 193, 62), TEKS, this::simpan));
        tombol.add(tombol("Ubah", new Color(255, 167, 38), TEKS, this::ubah));
        tombol.add(tombol("Hapus", new Color(229, 115, 115), Color.WHITE, this::hapus));
        tombol.add(tombol("Reset", new Color(161, 136, 127), Color.WHITE, this::reset));

        JPanel atas = new JPanel(new BorderLayout(0, 8));
        atas.setOpaque(false);
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setOpaque(false);
        isi.setBorder(BorderFactory.createEmptyBorder(12, 20, 16, 20));
        isi.add(atas, BorderLayout.NORTH);
        isi.add(new JScrollPane(tabel), BorderLayout.CENTER);

        add(judul, BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(24);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiForm();
            }
        });

        reset();
        setSize(880, 600);
        setLocationRelativeTo(null);
    }

    private void baris(JPanel panel, int y, String teks, JComponent input) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = y;
        c.insets = new Insets(4, 0, 4, 20);
        c.anchor = GridBagConstraints.WEST;
        JLabel label = new JLabel(teks);
        label.setForeground(TEKS);
        panel.add(label, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 0);
        panel.add(input, c);
    }

    private JButton tombol(String teks, Color latar, Color huruf, Runnable aksi) {
        JButton b = new JButton(teks);
        b.setBackground(latar);
        b.setForeground(huruf);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(100, 32));
        b.addActionListener(e -> aksi.run());
        return b;
    }

    private void muatData() {
        try {
            List<Kehadiran> baru = dao.findAll();
            model.setRowCount(0);
            data.clear();
            data.addAll(baru);
            for (Kehadiran h : data) {
                model.addRow(new Object[]{h.getId(), h.getNamaPeserta(), h.getNamaKelas(),
                    h.getPertemuan(), h.getTanggal(), h.getStatus(), h.getKeterangan()});
            }
        } catch (SQLException ex) {
            gagal(ex);
        }
    }

    private void reset() {
        try {
            dao.siapkanTabel();
            cbPendaftaran.removeAllItems();
            for (Opsi o : dao.findPendaftaranOpsi()) {
                cbPendaftaran.addItem(o);
            }
        } catch (SQLException ex) {
            gagal(ex);
        }
        muatData();
        tabel.clearSelection();
        spPertemuan.setValue(1);
        txtTanggal.setText(LocalDate.now().toString());
        cbStatus.setSelectedIndex(0);
        txtKeterangan.setText("");
    }

    private void isiForm() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return;
        }
        Kehadiran h = data.get(baris);
        for (int i = 0; i < cbPendaftaran.getItemCount(); i++) {
            if (cbPendaftaran.getItemAt(i).getId() == h.getIdPendaftaran()) {
                cbPendaftaran.setSelectedIndex(i);
            }
        }
        spPertemuan.setValue(h.getPertemuan());
        txtTanggal.setText(h.getTanggal().toString());
        cbStatus.setSelectedItem(h.getStatus());
        txtKeterangan.setText(h.getKeterangan());
    }

    private Kehadiran bacaForm(int id) {
        Opsi o = (Opsi) cbPendaftaran.getSelectedItem();
        try {
            spPertemuan.commitEdit();
            return new Kehadiran(id, o == null ? 0 : o.getId(), (Integer) spPertemuan.getValue(),
                    Date.valueOf(LocalDate.parse(txtTanggal.getText().trim())),
                    (String) cbStatus.getSelectedItem(), txtKeterangan.getText());
        } catch (DateTimeParseException ex) {
            pesan("Tanggal harus berformat yyyy-MM-dd, contoh 2026-12-13.");
        } catch (java.text.ParseException ex) {
            pesan("Pertemuan harus berupa angka 1 sampai 16.");
        } catch (IllegalArgumentException ex) {
            pesan(ex.getMessage());
        }
        return null;
    }

    private void simpan() {
        Kehadiran h = bacaForm(0);
        if (h == null) {
            return;
        }
        try {
            dao.insert(h);
            reset();
            pesan("Data kehadiran berhasil disimpan.");
        } catch (SQLException ex) {
            gagal(ex);
        }
    }

    private void ubah() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            pesan("Pilih satu data di tabel terlebih dahulu.");
            return;
        }
        Kehadiran h = bacaForm(data.get(baris).getId());
        if (h == null) {
            return;
        }
        try {
            dao.update(h);
            reset();
            pesan("Data kehadiran berhasil diubah.");
        } catch (SQLException ex) {
            gagal(ex);
        }
    }

    private void hapus() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            pesan("Pilih satu data di tabel terlebih dahulu.");
            return;
        }
        Kehadiran h = data.get(baris);
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus kehadiran " + h.getNamaPeserta() + " pertemuan " + h.getPertemuan() + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.delete(h.getId());
            reset();
            pesan("Data kehadiran berhasil dihapus.");
        } catch (SQLException ex) {
            gagal(ex);
        }
    }

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks);
    }

    private void gagal(SQLException ex) {
        String teks = ex instanceof SQLIntegrityConstraintViolationException && ex.getErrorCode() == 1062
                ? "Kehadiran peserta ini pada pertemuan tersebut sudah dicatat."
                : "Operasi database gagal:\n" + ex.getMessage();
        JOptionPane.showMessageDialog(this, teks, "Database", JOptionPane.ERROR_MESSAGE);
    }
}
