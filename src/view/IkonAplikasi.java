package view;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * Ikon aplikasi yang digambar lewat kode: huruf D di atas kotak tinta,
 * dengan titik kuning sebagai penanda tenggat.
 */
public final class IkonAplikasi {

    private IkonAplikasi() {
    }

    public static BufferedImage buat(int ukuran) {
        BufferedImage gambar = new BufferedImage(ukuran, ukuran, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = gambar.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setColor(Tema.SIDEBAR);
        g.fillRoundRect(0, 0, ukuran, ukuran, ukuran / 4, ukuran / 4);

        g.setColor(Tema.KERTAS);
        g.setFont(Tema.font(Font.BOLD, ukuran * 0.62f));
        FontMetrics fm = g.getFontMetrics();
        int x = (ukuran - fm.stringWidth("D")) / 2;
        int y = (ukuran - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString("D", x, y);

        int titik = Math.max(4, ukuran / 5);
        g.setColor(new Color(0xE3B55B));
        g.fillOval(ukuran - titik - ukuran / 8, ukuran / 8, titik, titik);
        g.dispose();
        return gambar;
    }
}
