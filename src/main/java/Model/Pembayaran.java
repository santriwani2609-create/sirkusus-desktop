package Model;

import java.math.BigDecimal;
import java.sql.Date;

/**
 * Data satu transaksi pembayaran (tabel pembayaran).
 * Field namaPeserta dan namaKelas hanya untuk tampilan tabel (hasil JOIN).
 */
public class Pembayaran {

    private static final BigDecimal BATAS_NOMINAL = new BigDecimal("9999999999.99"); // DECIMAL(12,2)

    private int idPembayaran;
    private int idPendaftaran;
    private Date tanggalBayar;
    private BigDecimal nominal;
    private String metode;
    private String status;

    // hanya untuk tampilan
    private String namaPeserta = "";
    private String namaKelas = "";

    public Pembayaran(int idPembayaran, int idPendaftaran, Date tanggalBayar,
                      BigDecimal nominal, String metode, String status) {
        this.idPembayaran = idPembayaran;
        setIdPendaftaran(idPendaftaran);
        setTanggalBayar(tanggalBayar);
        setNominal(nominal);
        setMetode(metode);
        setStatus(status);
    }

    public int getIdPembayaran() {
        return idPembayaran;
    }

    public int getIdPendaftaran() {
        return idPendaftaran;
    }

    public final void setIdPendaftaran(int idPendaftaran) {
        if (idPendaftaran <= 0) {
            throw new IllegalArgumentException("Pendaftar wajib dipilih");
        }
        this.idPendaftaran = idPendaftaran;
    }

    public Date getTanggalBayar() {
        return tanggalBayar;
    }

    public final void setTanggalBayar(Date tanggalBayar) {
        if (tanggalBayar == null) {
            throw new IllegalArgumentException("Tanggal bayar wajib diisi");
        }
        this.tanggalBayar = tanggalBayar;
    }

    public BigDecimal getNominal() {
        return nominal;
    }

    public final void setNominal(BigDecimal nominal) {
        if (nominal == null || nominal.signum() <= 0) {
            throw new IllegalArgumentException("Nominal harus lebih dari 0");
        }
        if (nominal.compareTo(BATAS_NOMINAL) > 0) {
            throw new IllegalArgumentException("Nominal terlalu besar");
        }
        this.nominal = nominal;
    }

    public String getMetode() {
        return metode;
    }

    public final void setMetode(String metode) {
        if (!"TUNAI".equals(metode) && !"TRANSFER".equals(metode) && !"QRIS".equals(metode)) {
            throw new IllegalArgumentException("Metode harus TUNAI, TRANSFER, atau QRIS");
        }
        this.metode = metode;
    }

    public String getStatus() {
        return status;
    }

    public final void setStatus(String status) {
        if (!"LUNAS".equals(status) && !"PENDING".equals(status)) {
            throw new IllegalArgumentException("Status harus LUNAS atau PENDING");
        }
        this.status = status;
    }

    public String getNamaPeserta() {
        return namaPeserta;
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public void setTampilan(String namaPeserta, String namaKelas) {
        this.namaPeserta = namaPeserta == null ? "" : namaPeserta;
        this.namaKelas = namaKelas == null ? "" : namaKelas;
    }
}
