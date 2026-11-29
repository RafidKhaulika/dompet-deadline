package view;

import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Kolom teks bersudut bulat dengan teks petunjuk dan penanda isian salah.
 * Penanda salah hilang sendiri begitu pengguna mulai mengetik ulang.
 */
public class KolomTeks extends JTextField {

    private static final long serialVersionUID = 1L;
    private static final int RADIUS = 8;

    private final String petunjuk;
    private boolean salah;

    public KolomTeks(int lebarKolom) {
        this(null, lebarKolom);
    }

    public KolomTeks(String petunjuk, int lebarKolom) {
        super(lebarKolom);
        this.petunjuk = petunjuk;
        setOpaque(false);
        setFont(Tema.font(java.awt.Font.PLAIN, 13f));
        setForeground(Tema.TINTA);
        setCaretColor(Tema.TINTA);
        setBorder(BorderFactory.createEmptyBorder(9, 11, 9, 11));
        getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                hapusTandaSalah();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                hapusTandaSalah();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                hapusTandaSalah();
            }
        });
    }

    /** Memberi bingkai merah pada kolom ini sampai pengguna mengubah isinya. */
    public void tandaiSalah() {
        salah = true;
        repaint();
    }

    private void hapusTandaSalah() {
        if (salah) {
            salah = false;
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g2.setColor(isEnabled() ? Tema.PERMUKAAN : Tema.KERTAS_GELAP);
        g2.fillRoundRect(0, 0, w - 1, h - 1, RADIUS, RADIUS);

        Color garis = salah ? Tema.BATA : hasFocus() ? Tema.HIJAU : Tema.GARIS_KUAT;
        g2.setColor(garis);
        g2.setStroke(new BasicStroke(hasFocus() || salah ? 2f : 1f));
        int geser = hasFocus() || salah ? 1 : 0;
        g2.drawRoundRect(geser, geser, w - 1 - 2 * geser, h - 1 - 2 * geser, RADIUS, RADIUS);
        g2.dispose();

        super.paintComponent(g);

        if (petunjuk != null && getText().isEmpty()) {
            Graphics2D g3 = (Graphics2D) g.create();
            g3.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g3.setColor(new Color(Tema.TINTA_REDUP.getRed(), Tema.TINTA_REDUP.getGreen(),
                    Tema.TINTA_REDUP.getBlue(), 190));
            g3.setFont(getFont());
            FontMetrics fm = g3.getFontMetrics();
            int y = (h - fm.getHeight()) / 2 + fm.getAscent();
            g3.drawString(petunjuk, getInsets().left, y);
            g3.dispose();
        }
    }
}
