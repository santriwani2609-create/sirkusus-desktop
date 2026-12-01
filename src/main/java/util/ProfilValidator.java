package util;

import java.util.regex.Pattern;

/**
 * Validasi input form Profil Saya. Setiap method mengembalikan
 * pesan kesalahan, atau null jika input sudah benar.
 */
public final class ProfilValidator {
    private static final Pattern EMAIL
            = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern NO_HP
            = Pattern.compile("^(\\+?62|0)[0-9]{8,13}$");

    private ProfilValidator() {}

    /** Hapus spasi dan tanda hubung agar "0812-3456 789" tersimpan rapi. */
    public static String normalisasiNoHp(String noHp) {
        return noHp == null ? "" : noHp.replaceAll("[\\s-]", "");
    }

    public static String validasiProfil(String nama, String email, String noHp) {
        if (nama == null || nama.trim().isEmpty()) {
            return "Nama lengkap wajib diisi.";
        }
        if (nama.trim().length() > 100) {
            return "Nama lengkap maksimal 100 karakter.";
        }
        String em = email == null ? "" : email.trim();
        if (!em.isEmpty() && (em.length() > 100 || !EMAIL.matcher(em).matches())) {
            return "Format email tidak valid. Contoh: operator@gmail.com";
        }
        String hp = normalisasiNoHp(noHp);
        if (!hp.isEmpty() && !NO_HP.matcher(hp).matches()) {
            return "Nomor HP tidak valid. Gunakan angka, contoh: 08123456789";
        }
        return null;
    }
}
