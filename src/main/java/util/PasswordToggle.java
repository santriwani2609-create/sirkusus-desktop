package util;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JToggleButton;

/**
 * Menambahkan ikon mata di dalam kolom password:
 * klik untuk menampilkan password, klik lagi untuk menyembunyikannya.
 *
 * Pemakaian:
 *   form.add(PasswordToggle.bungkus(pwdPassword));
 * JPasswordField aslinya tetap dipakai seperti biasa (getPassword(), setText(), dst.).
 */
public final class PasswordToggle {
    private static final Color WARNA_IKON = new Color(90, 64, 0);

    private PasswordToggle() {}

    public static JComponent bungkus(final JPasswordField field) {
        final char karakterAsli = field.getEchoChar();

        // Border field dipindah ke panel pembungkus agar ikon terlihat di dalam kolom
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(field.getBackground());
        panel.setBorder(field.getBorder());
        field.setBorder(BorderFactory.createEmptyBorder(1, 2, 1, 2));

        final JToggleButton tombol = new JToggleButton(new IkonMata(false));
        tombol.setToolTipText("Tampilkan password");
        tombol.setFocusable(false);
        tombol.setFocusPainted(false);
        tombol.setContentAreaFilled(false);
        tombol.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
        tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tombol.addActionListener(e -> {
            boolean tampil = tombol.isSelected();
            field.setEchoChar(tampil ? (char) 0 : karakterAsli);
            tombol.setIcon(new IkonMata(tampil));
            tombol.setToolTipText(tampil ? "Sembunyikan password" : "Tampilkan password");
        });

        panel.add(field, BorderLayout.CENTER);
        panel.add(tombol, BorderLayout.EAST);
        return panel;
    }

    /** Ikon mata digambar dengan kode (tanpa file gambar). Dicoret = password sedang terlihat. */
    private static final class IkonMata implements Icon {
        private final boolean dicoret;

        IkonMata(boolean dicoret) {
            this.dicoret = dicoret;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x, y);
            g2.setColor(WARNA_IKON);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            Path2D mata = new Path2D.Float();
            mata.moveTo(1, 8);
            mata.quadTo(10, -1, 19, 8);
            mata.quadTo(10, 17, 1, 8);
            g2.draw(mata);
            g2.fillOval(7, 5, 6, 6);

            if (dicoret) {
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(3, 15, 17, 1);
                g2.setColor(WARNA_IKON);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(3, 15, 17, 1);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 20;
        }

        @Override
        public int getIconHeight() {
            return 16;
        }
    }
}