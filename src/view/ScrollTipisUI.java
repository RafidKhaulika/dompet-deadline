package view;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

/**
 * Scrollbar tipis tanpa tombol panah, supaya tabel dan daftar terlihat bersih.
 */
public class ScrollTipisUI extends BasicScrollBarUI {

    private static final int LEBAR = 10;

    public static ComponentUI createUI(JComponent c) {
        return new ScrollTipisUI();
    }

    @Override
    protected void installDefaults() {
        super.installDefaults();
        scrollbar.setOpaque(false);
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        JScrollBar bar = (JScrollBar) c;
        return bar.getOrientation() == JScrollBar.VERTICAL ? new Dimension(LEBAR, 48) : new Dimension(48, LEBAR);
    }

    @Override
    protected JButton createDecreaseButton(int orientasi) {
        return tombolKosong();
    }

    @Override
    protected JButton createIncreaseButton(int orientasi) {
        return tombolKosong();
    }

    private JButton tombolKosong() {
        JButton tombol = new JButton();
        Dimension nol = new Dimension(0, 0);
        tombol.setPreferredSize(nol);
        tombol.setMinimumSize(nol);
        tombol.setMaximumSize(nol);
        return tombol;
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle batas) {
        // Jalur dibiarkan transparan.
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle batas) {
        if (batas.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isThumbRollover() || isDragging ? Tema.TINTA_REDUP : Tema.GARIS_KUAT);
        g2.fillRoundRect(batas.x + 2, batas.y + 2, batas.width - 4, batas.height - 4, 6, 6);
        g2.dispose();
    }
}
