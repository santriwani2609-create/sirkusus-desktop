package util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Format angka ke rupiah, contoh: 500000 -> Rp500.000 */
public final class RupiahUtil {
    private RupiahUtil() {}

    public static String format(BigDecimal nilai) {
        if (nilai == null) {
            return "-";
        }
        DecimalFormatSymbols simbol = new DecimalFormatSymbols(new Locale("id", "ID"));
        simbol.setGroupingSeparator('.');
        simbol.setDecimalSeparator(',');
        return "Rp" + new DecimalFormat("#,##0", simbol).format(nilai);
    }

    /**
     * Membaca input nominal dari teks. Menerima "500000", "500.000", atau "Rp500.000".
     * @throws IllegalArgumentException jika bukan angka
     */
    public static BigDecimal parse(String teks) {
        String angka = teks == null ? "" : teks.replaceAll("[^0-9]", "");
        if (angka.isEmpty()) {
            throw new IllegalArgumentException("Nominal harus berupa angka, contoh 500000");
        }
        return new BigDecimal(angka);
    }
}
