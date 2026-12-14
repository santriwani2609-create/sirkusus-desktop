package util;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * Menyimpan, membaca, dan menskalakan foto profil.
 * Foto disalin ke folder "foto_profil" (di folder kerja aplikasi)
 * dengan nama user_{id}.png; yang disimpan di database hanya path relatifnya.
 */
public final class FotoProfilUtil {
    public static final String FOLDER = "foto_profil";
    private static final int MAKS_SISI = 400;            // piksel
    private static final long MAKS_UKURAN = 5L * 1024 * 1024;   // 5 MB

    private FotoProfilUtil() {}

    /** @return pesan error, atau null jika file adalah gambar yang valid. */
    public static String validasi(File file) {
        if (file == null || !file.isFile()) {
            return "File foto tidak ditemukan.";
        }
        if (file.length() > MAKS_UKURAN) {
            return "Ukuran foto maksimal 5 MB.";
        }
        try {
            if (ImageIO.read(file) == null) {
                return "File yang dipilih bukan gambar (gunakan JPG atau PNG).";
            }
        } catch (IOException ex) {
            return "File foto tidak dapat dibaca: " + ex.getMessage();
        }
        return null;
    }

    /**
     * Menyalin foto ke folder foto_profil sebagai PNG (maks. 400 px).
     * @return path relatif yang disimpan ke database
     */
    public static String simpan(File sumber, int idUser) throws IOException {
        BufferedImage asli = ImageIO.read(sumber);
        if (asli == null) {
            throw new IOException("File bukan gambar yang valid.");
        }
        File folder = new File(FOLDER);
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("Tidak dapat membuat folder " + FOLDER);
        }
        BufferedImage hasil = skala(asli, MAKS_SISI, MAKS_SISI);
        String path = FOLDER + "/user_" + idUser + ".png";
        if (!ImageIO.write(hasil, "png", new File(path))) {
            throw new IOException("Gagal menyimpan foto.");
        }
        return path;
    }

    /** Membaca foto dari path database; null jika tidak ada / rusak. */
    public static BufferedImage muat(String path, int lebar, int tinggi) {
        if (path == null || path.trim().isEmpty()) {
            return null;
        }
        File f = new File(path);
        if (!f.isFile()) {
            return null;
        }
        try {
            BufferedImage img = ImageIO.read(f);
            return img == null ? null : skala(img, lebar, tinggi);
        } catch (IOException ex) {
            return null;
        }
    }

    public static BufferedImage muat(File file, int lebar, int tinggi) {
        try {
            BufferedImage img = ImageIO.read(file);
            return img == null ? null : skala(img, lebar, tinggi);
        } catch (IOException ex) {
            return null;
        }
    }

    /** Gambar pengganti (lingkaran berinisial) jika user belum punya foto. */
    public static BufferedImage placeholder(String nama, int ukuran) {
        BufferedImage img = new BufferedImage(ukuran, ukuran, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(244, 193, 62));
        g.fillOval(0, 0, ukuran, ukuran);
        g.setColor(new Color(90, 64, 0));
        g.setFont(new Font("SansSerif", Font.BOLD, ukuran / 3));
        String inisial = (nama == null || nama.trim().isEmpty())
                ? "?" : nama.trim().substring(0, 1).toUpperCase();
        FontMetrics fm = g.getFontMetrics();
        g.drawString(inisial,
                (ukuran - fm.stringWidth(inisial)) / 2,
                (ukuran - fm.getHeight()) / 2 + fm.getAscent());
        g.dispose();
        return img;
    }

    /** Skala proporsional (tidak gepeng) agar muat di kotak lebar x tinggi. */
    private static BufferedImage skala(BufferedImage src, int lebar, int tinggi) {
        double rasio = Math.min((double) lebar / src.getWidth(),
                                (double) tinggi / src.getHeight());
        if (rasio > 1.0) {
            rasio = 1.0;   // jangan diperbesar melebihi ukuran aslinya
        }
        int w = Math.max(1, (int) Math.round(src.getWidth() * rasio));
        int h = Math.max(1, (int) Math.round(src.getHeight() * rasio));
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return out;
    }
}
