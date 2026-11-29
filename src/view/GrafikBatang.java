package view;

import service.Rupiah;

import javax.swing.JComponent;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Grafik batang horizontal yang digambar sendiri lewat paintComponent,
 * tanpa pustaka grafik. Batang dibuat mendatar supaya nama kategori yang
 * panjang tetap terbaca dan angka tidak pernah bertumpuk.
 */
public class GrafikBatang extends JComponent {

    private static final long serialVersionUID = 1L;
    private static final int TINGGI_BARIS_MIN = 24;
    private static final int TINGGI_BARIS_MAKS = 58;
    private static final int TINGGI_SUMBU = 32;
    private static final int JUMLAH_GARIS_MAKS = 5;

    private Map<String, Long> data = new LinkedHashMap<>();
    private final List<Area> area = new ArrayList<>();

    public GrafikBatang() {
        setToolTipText("");
        setOpaque(false);
    }

    /** Mengganti data grafik. Urutan peta menentukan urutan batang dari atas. */
    public void setData(Map<String, Long> dataBaru) {
        this.data = new LinkedHashMap<>(dataBaru);
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(640, Math.max(300, TINGGI_SUMBU + 24 + data.size() * 38));
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        for (Area a : area) {
            if (a.batas.contains(e.getPoint())) {
                return a.keterangan;
            }
        }
        return null;
    }

    /** Langkah antar garis bantu: 1, 2, atau 5 dikali pangkat sepuluh, supaya garisnya paling banyak lima. */
    static long langkahMenarik(long nilaiMaks) {
        long skala = 1;
        while (true) {
            for (int pengali : new int[]{1, 2, 5}) {
                long langkah = skala * pengali;
                if ((nilaiMaks + langkah - 1) / langkah <= JUMLAH_GARIS_MAKS) {
                    return langkah;
                }
            }
            skala *= 10;
        }
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        area.clear();

        if (data.isEmpty()) {
            gambarKosong(g);
            g.dispose();
            return;
        }

        int lebar = getWidth();
        int tinggi = getHeight();
        int n = data.size();
        long total = 0;
        long maks = 0;
        for (long nilai : data.values()) {
            total += nilai;
            maks = Math.max(maks, nilai);
        }

        Font fontLabel = Tema.font(Font.PLAIN, 12.5f);
        Font fontNilai = Tema.font(Font.BOLD, 12.5f);
        Font fontSumbu = Tema.font(Font.PLAIN, 11f);
        FontMetrics fmLabel = g.getFontMetrics(fontLabel);
        FontMetrics fmNilai = g.getFontMetrics(fontNilai);
        FontMetrics fmSumbu = g.getFontMetrics(fontSumbu);

        int lebarLabel = 0;
        int lebarNilai = 0;
        for (Map.Entry<String, Long> e : data.entrySet()) {
            lebarLabel = Math.max(lebarLabel, fmLabel.stringWidth(e.getKey()));
            lebarNilai = Math.max(lebarNilai, fmNilai.stringWidth(Rupiah.format(e.getValue())) + 8
                    + fmLabel.stringWidth(teksPersen(e.getValue(), total)));
        }
        lebarLabel = Math.min(lebarLabel, (int) (lebar * 0.28));

        int atas = 6;
        int tinggiBaris = Math.max(TINGGI_BARIS_MIN, Math.min(TINGGI_BARIS_MAKS, (tinggi - atas - TINGGI_SUMBU) / n));
        int plotX = lebarLabel + 22;
        int plotLebar = Math.max(80, lebar - plotX - lebarNilai - 24);
        int plotBawah = atas + n * tinggiBaris;

        long langkah = langkahMenarik(maks);
        long puncak = ((maks + langkah - 1) / langkah) * langkah;
        int jumlahGaris = (int) (puncak / langkah);

        int lebarLabelSumbuMaks = 0;
        for (int i = 0; i <= jumlahGaris; i++) {
            lebarLabelSumbuMaks = Math.max(lebarLabelSumbuMaks, fmSumbu.stringWidth(Rupiah.ringkas(i * langkah)));
        }
        int lompat = (plotLebar / Math.max(1, jumlahGaris)) < lebarLabelSumbuMaks + 14 ? 2 : 1;

        g.setFont(fontSumbu);
        for (int i = 0; i <= jumlahGaris; i++) {
            int x = plotX + (int) ((long) plotLebar * i / jumlahGaris);
            g.setColor(i == 0 ? Tema.GARIS_KUAT : Tema.GARIS);
            g.drawLine(x, atas, x, plotBawah);
            if (i % lompat == 0) {
                String teks = i == 0 ? "0" : Rupiah.ringkas(i * langkah);
                g.setColor(Tema.TINTA_REDUP);
                g.drawString(teks, x - fmSumbu.stringWidth(teks) / 2, plotBawah + 6 + fmSumbu.getAscent());
            }
        }

        int indeks = 0;
        for (Map.Entry<String, Long> e : data.entrySet()) {
            int y = atas + indeks * tinggiBaris;
            int tinggiBatang = Math.min(32, tinggiBaris - 12);
            int yBatang = y + (tinggiBaris - tinggiBatang) / 2;
            int lebarBatang = Math.max(3, (int) Math.round((double) plotLebar * e.getValue() / puncak));

            g.setColor(indeks == 0 ? Tema.HIJAU : Tema.HIJAU_SEDANG);
            g.fillRoundRect(plotX, yBatang, lebarBatang, tinggiBatang, 6, 6);
            g.fillRect(plotX, yBatang, Math.min(6, lebarBatang), tinggiBatang);

            g.setFont(fontLabel);
            g.setColor(Tema.TINTA);
            String label = potong(e.getKey(), fmLabel, lebarLabel);
            int yTeks = y + (tinggiBaris - fmLabel.getHeight()) / 2 + fmLabel.getAscent();
            g.drawString(label, plotX - 12 - fmLabel.stringWidth(label), yTeks);

            String uang = Rupiah.format(e.getValue());
            int xNilai = plotX + lebarBatang + 10;
            g.setFont(fontNilai);
            g.setColor(Tema.TINTA);
            g.drawString(uang, xNilai, yTeks);
            g.setFont(fontLabel);
            g.setColor(Tema.TINTA_REDUP);
            g.drawString(teksPersen(e.getValue(), total), xNilai + fmNilai.stringWidth(uang) + 8, yTeks);

            area.add(new Area(new Rectangle(0, y, lebar, tinggiBaris), e.getKey() + ": " + uang
                    + " (" + teksPersen(e.getValue(), total) + " dari total pengeluaran)"));
            indeks++;
        }
        g.dispose();
    }

    private static String teksPersen(long nilai, long total) {
        long persen = Math.round(100.0 * nilai / total);
        return nilai > 0 && persen == 0 ? "<1%" : persen + "%";
    }

    private static String potong(String teks, FontMetrics fm, int lebarMaks) {
        if (fm.stringWidth(teks) <= lebarMaks) {
            return teks;
        }
        String titik = "...";
        int akhir = teks.length();
        while (akhir > 1 && fm.stringWidth(teks.substring(0, akhir) + titik) > lebarMaks) {
            akhir--;
        }
        return teks.substring(0, akhir) + titik;
    }

    private void gambarKosong(Graphics2D g) {
        g.setFont(Tema.font(Font.BOLD, 14f));
        g.setColor(Tema.TINTA);
        String judul = "Belum ada pengeluaran pada bulan ini";
        FontMetrics fm = g.getFontMetrics();
        int y = getHeight() / 2 - 6;
        g.drawString(judul, (getWidth() - fm.stringWidth(judul)) / 2, y);
        g.setFont(Tema.font(Font.PLAIN, 12.5f));
        g.setColor(Tema.TINTA_REDUP);
        String petunjuk = "Catat pengeluaran lewat halaman Transaksi, lalu grafiknya muncul di sini.";
        fm = g.getFontMetrics();
        g.drawString(petunjuk, (getWidth() - fm.stringWidth(petunjuk)) / 2, y + 24);
    }

    private static class Area {
        final Rectangle batas;
        final String keterangan;

        Area(Rectangle batas, String keterangan) {
            this.batas = batas;
            this.keterangan = keterangan;
        }
    }
}
