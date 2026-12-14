package Model;

import java.sql.Date;

/** UAS III: data kehadiran peserta per pertemuan (tabel kehadiran). */
public class Kehadiran {
    private final int id;
    private final int idPendaftaran;
    private final int pertemuan;
    private final Date tanggal;
    private final String status;
    private final String keterangan;

    // hanya untuk tampilan tabel (hasil JOIN)
    private String namaPeserta = "";
    private String namaKelas = "";

    public Kehadiran(int id, int idPendaftaran, int pertemuan, Date tanggal,
                     String status, String keterangan) {
        if (idPendaftaran <= 0) {
            throw new IllegalArgumentException("Peserta/Pendaftaran wajib dipilih");
        }
        if (pertemuan < 1 || pertemuan > 16) {
            throw new IllegalArgumentException("Pertemuan harus 1 sampai 16");
        }
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal wajib diisi");
        }
        if (!"HADIR".equals(status) && !"IZIN".equals(status)
                && !"SAKIT".equals(status) && !"ALPA".equals(status)) {
            throw new IllegalArgumentException("Status harus HADIR, IZIN, SAKIT, atau ALPA");
        }
        String ket = keterangan == null ? "" : keterangan.trim();
        if (ket.length() > 255) {
            throw new IllegalArgumentException("Keterangan maksimal 255 karakter");
        }
        this.id = id;
        this.idPendaftaran = idPendaftaran;
        this.pertemuan = pertemuan;
        this.tanggal = tanggal;
        this.status = status;
        this.keterangan = ket;
    }

    public int getId() { return id; }
    public int getIdPendaftaran() { return idPendaftaran; }
    public int getPertemuan() { return pertemuan; }
    public Date getTanggal() { return tanggal; }
    public String getStatus() { return status; }
    public String getKeterangan() { return keterangan; }
    public String getNamaPeserta() { return namaPeserta; }
    public String getNamaKelas() { return namaKelas; }

    public void setTampilan(String namaPeserta, String namaKelas) {
        this.namaPeserta = namaPeserta;
        this.namaKelas = namaKelas;
    }
}
