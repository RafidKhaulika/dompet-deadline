package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

/**
 * Tampilan kotak pilihan yang datar dan bersudut bulat, serasi dengan {@link KolomTeks}.
 */
public class ComboFlatUI extends BasicComboBoxUI {

    private static final int RADIUS = 8;

    @Override
    public void installUI(JComponent c) {
        super.installUI(c);
        comboBox.setOpaque(false);
        comboBox.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 2));
        comboBox.setFont(Tema.font(java.awt.Font.PLAIN, 13f));
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        Dimension asli = super.getPreferredSize(c);
        return new Dimension(asli.width + 8, Math.max(38, asli.height + 8));
    }

    @Override
    protected JButton createArrowButton() {
        JButton panah = new JButton() {
            private static final long serialVersionUID = 1L;

            @Override
            public void paint(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Tema.TINTA_REDUP);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                g2.dispose();
            }
        };
        panah.setBorder(BorderFactory.createEmptyBorder());
        panah.setOpaque(false);
        panah.setContentAreaFilled(false);
        panah.setFocusable(false);
        return panah;
    }

    @Override
    protected ComboPopup createPopup() {
        return new BasicComboPopup(comboBox) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void configurePopup() {
                super.configurePopup();
                setBorder(new LineBorder(Tema.GARIS_KUAT));
            }
        };
    }

    @Override
    public void paintCurrentValueBackground(Graphics g, Rectangle batas, boolean fokus) {
        // Latar digambar di paint() supaya sudutnya bulat.
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = c.getWidth();
        int h = c.getHeight();
        g2.setColor(c.isEnabled() ? Tema.PERMUKAAN : Tema.KERTAS_GELAP);
        g2.fillRoundRect(0, 0, w - 1, h - 1, RADIUS, RADIUS);
        boolean fokus = comboBox.hasFocus() || comboBox.isPopupVisible();
        g2.setColor(fokus ? Tema.HIJAU : Tema.GARIS_KUAT);
        g2.setStroke(new BasicStroke(fokus ? 2f : 1f));
        int geser = fokus ? 1 : 0;
        g2.drawRoundRect(geser, geser, w - 1 - 2 * geser, h - 1 - 2 * geser, RADIUS, RADIUS);
        g2.dispose();
        super.paint(g, c);
    }
}
