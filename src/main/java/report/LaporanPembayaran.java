package report;

import config.Database;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

/**
 * Semua cetakan untuk form Pembayaran lewat satu pintu.
 * Alur: Connection -> muat file report -> isi dengan Map parameter -> JasperViewer.
 * Nama key pada Map HARUS sama dengan nama parameter di file .jrxml.
 */
public final class LaporanPembayaran {

    private static final String KUITANSI = "rpt_kuitansi_pembayaran";
    private static final String LAPORAN = "rpt_laporan_pembayaran";

    private LaporanPembayaran() {}

    /** Kuitansi SATU pembayaran. */
    public static void cetakKuitansi(int idPembayaran) {
        Map<String, Object> params = new HashMap<>();
        params.put("P_ID_PEMBAYARAN", idPembayaran);   // int -> Integer (autoboxing)
        tampilkan(KUITANSI, params, "Data pembayaran tidak ditemukan.");
    }

    /** Laporan seluruh pembayaran. */
    public static void cetakSemua() {
        Map<String, Object> params = new HashMap<>();
        params.put("P_TANGGAL_AWAL", Date.valueOf("1970-01-01"));
        params.put("P_TANGGAL_AKHIR", Date.valueOf("2999-12-31"));
        params.put("P_PERIODE", "Semua data pembayaran");
        tampilkan(LAPORAN, params, "Belum ada data pembayaran.");
    }

    /** Laporan pembayaran pada rentang tanggal (keduanya java.sql.Date). */
    public static void cetakPeriode(Date awal, Date akhir) {
        SimpleDateFormat f = new SimpleDateFormat("dd-MM-yyyy");
        Map<String, Object> params = new HashMap<>();
        params.put("P_TANGGAL_AWAL", awal);
        params.put("P_TANGGAL_AKHIR", akhir);
        params.put("P_PERIODE", "Periode " + f.format(awal) + " s/d " + f.format(akhir));
        tampilkan(LAPORAN, params, "Tidak ada pembayaran pada periode tersebut.");
    }

    // ----------------------------------------------------------------- inti
    private static void tampilkan(String namaReport, Map<String, Object> params, String pesanKosong) {
        try (Connection conn = Database.getConnection()) {
            JasperPrint print = isi(namaReport, params, conn);
            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null, pesanKosong,
                        "Laporan", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            // false = menutup viewer TIDAK menutup seluruh aplikasi
            JasperViewer.viewReport(print, false);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Gagal membuka laporan:\n" + ex.getMessage(),
                    "Laporan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static JasperPrint isi(String namaReport, Map<String, Object> params,
                                   Connection conn) throws Exception {
        // Jalur utama: .jasper hasil compile Jaspersoft Studio (jika ada)
        InputStream jasper = LaporanPembayaran.class
                .getResourceAsStream("/report/" + namaReport + ".jasper");
        if (jasper != null) {
            try (InputStream in = jasper) {
                return JasperFillManager.fillReport(in, params, conn);
            }
        }
        // Cadangan: compile .jrxml langsung saat dijalankan
        InputStream jrxml = LaporanPembayaran.class
                .getResourceAsStream("/report/" + namaReport + ".jrxml");
        if (jrxml == null) {
            throw new IllegalStateException("File " + namaReport
                    + ".jrxml tidak ditemukan di src/main/resources/report/");
        }
        try (InputStream in = jrxml) {
            JasperReport report = JasperCompileManager.compileReport(in);
            return JasperFillManager.fillReport(report, params, conn);
        }
    }
}
