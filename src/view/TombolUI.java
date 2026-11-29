package view;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JComponent;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Tampilan tombol datar dengan sudut membulat. Semua tombol di aplikasi,
 * termasuk tombol pada kotak dialog bawaan Swing, memakai tampilan ini.
 * Gaya dipilih lewat {@link Tombol}: utama, sekunder, atau bahaya.
 */
public class TombolUI extends BasicButtonUI {

    private static final int RADIUS = 8;

    public static ComponentUI createUI(JComponent c) {
        return new TombolUI();
    }

    @Override
    protected void installDefaults(AbstractButton b) {
        super.installDefaults(b);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        AbstractButton b = (AbstractButton) c;
        FontMetrics fm = c.getFontMetrics(c.getFont());
        int lebar = fm.stringWidth(b.getText()) + 36;
        int tinggi = Math.max(36, fm.getHeight() + 16);
        return new Dimension(lebar, tinggi);
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        AbstractButton b = (AbstractButton) c;
        ButtonModel model = b.getModel();
        Object gayaProperti = c.getClientProperty(Tombol.GAYA);
        String gaya = gayaProperti == null ? Tombol.SEKUNDER : gayaProperti.toString();
        boolean aktif = b.isEnabled();
        boolean tekan = aktif && model.isPressed();
        boolean sorot = aktif && model.isRollover();

        Color isi;
        Color garis;
        Color teks;
        if (Tombol.UTAMA.equals(gaya)) {
            isi = !aktif ? Tema.GARIS : tekan ? Tema.HIJAU_GELAP : sorot ? new Color(0x23795F) : Tema.HIJAU;
            garis = isi;
            teks = aktif ? Tema.PERMUKAAN : Tema.TINTA_REDUP;
        } else if (Tombol.BAHAYA.equals(gaya)) {
            isi = !aktif ? Tema.KERTAS : tekan ? new Color(0xF4D4CB) : sorot ? Tema.BATA_MUDA : Tema.PERMUKAAN;
            garis = aktif ? new Color(0xE0A99D) : Tema.GARIS;
            teks = aktif ? Tema.BATA : Tema.TINTA_REDUP;
        } else {
            isi = !aktif ? Tema.KERTAS : tekan ? Tema.KERTAS_GELAP : sorot ? Tema.KERTAS : Tema.PERMUKAAN;
            garis = aktif ? Tema.GARIS_KUAT : Tema.GARIS;
            teks = aktif ? Tema.TINTA : Tema.TINTA_REDUP;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = c.getWidth();
        int h = c.getHeight();

        g2.setColor(isi);
        g2.fillRoundRect(0, 0, w - 1, h - 1, RADIUS, RADIUS);
        g2.setColor(garis);
        g2.drawRoundRect(0, 0, w - 1, h - 1, RADIUS, RADIUS);

        if (b.hasFocus() && aktif) {
            g2.setColor(new Color(Tema.HIJAU.getRed(), Tema.HIJAU.getGreen(), Tema.HIJAU.getBlue(), 170));
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(2, 2, w - 5, h - 5, RADIUS - 2, RADIUS - 2);
        }

        g2.setFont(c.getFont());
        FontMetrics fm = g2.getFontMetrics();
        String label = b.getText();
        int x = (w - fm.stringWidth(label)) / 2;
        int y = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.setColor(teks);
        g2.drawString(label, x, y);
        g2.dispose();
    }
}
