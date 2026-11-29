package view;

import model.Tugas;
import service.PenentuTugas;
import service.PerhitunganKeuangan;
import service.Rupiah;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;

/**
 * Dashboard satu layar: sisa uang bulan ini, tiga tenggat terdekat, dan
 * total biaya dari tugas yang masih aktif.
 */
public class HalamanDashboard extends JPanel implements Halaman {

    private static final long serialVersionUID = 1L;
    private static final int JUMLAH_TENGGAT = 3;
    private static final double BATAS_PERINGATAN = 0.8;

    private final Konteks konteks;
    private final JLabel tanggalHariIni = new JLabel(" ");
    private final JLabel labelSisa = penanda(" ");
    private final JLabel angkaSisa = new JLabel("Rp 0");
    private final JLabel angkaMasuk = new JLabel("Rp 0");
    private final JLabel angkaKeluar = new JLabel("Rp 0");
    private final JLabel angkaJatah = new JLabel("Rp 0");
    private final JLabel keteranganJatah = new JLabel(" ");
    private final BatangProporsi batang = new BatangProporsi();
    private final JLabel keteranganBatang = new JLabel(" ");
    private final JLabel angkaBiaya = new JLabel("Rp 0");
    private final JLabel keteranganBiaya = new JLabel(" ");
    private final JPanel daftarTenggat = new JPanel();

    public HalamanDashboard(Konteks konteks) {
        super(new BorderLayout(0, 18));
        this.konteks = konteks;
        setBackground(Tema.KERTAS);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 24, 30));
        add(buatKepala(), BorderLayout.NORTH);
        add(buatIsi(), BorderLayout.CENTER);
    }

    private static JLabel penanda(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(Tema.font(Font.BOLD, 11f));
        label.setForeground(Tema.TINTA_REDUP);
        return label;
    }

    private JComponent buatKepala() {
        JLabel judul = new JLabel("Ringkasan");
        judul.setFont(Tema.font(Font.BOLD, 24f));
        judul.setForeground(Tema.TINTA);
        tanggalHariIni.setFont(Tema.font(Font.PLAIN, 13f));
        tanggalHariIni.setForeground(Tema.TINTA_REDUP);

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        judul.setAlignmentX(0f);
        tanggalHariIni.setAlignmentX(0f);
        teks.add(judul);
        teks.add(Box.createVerticalStrut(2));
        teks.add(tanggalHariIni);

        JButton catat = Tombol.utama("Catat pengeluaran");
        JButton tambahTugas = Tombol.sekunder("Tambah tugas");
        catat.addActionListener(e -> konteks.bukaDialogTransaksi(null));
        tambahTugas.addActionListener(e -> konteks.bukaDialogTugas(null));
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(tambahTugas);
        tombol.add(catat);

        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.add(teks, BorderLayout.WEST);
        kepala.add(tombol, BorderLayout.EAST);
        return kepala;
    }

    private JComponent buatIsi() {
        JPanel isi = new JPanel(new GridBagLayout());
        isi.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;

        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 0.55;
        c.weighty = 0.6;
        c.insets = new Insets(0, 0, 18, 18);
        isi.add(buatKartuSisa(), c);

        c.gridy = 1;
        c.weighty = 0.4;
        c.insets = new Insets(0, 0, 0, 18);
        isi.add(buatKartuBiaya(), c);

        c.gridx = 1;
        c.gridy = 0;
        c.gridheight = 2;
        c.weightx = 0.45;
        c.weighty = 1;
        c.insets = new Insets(0, 0, 0, 0);
        isi.add(buatKartuTenggat(), c);
        return isi;
    }

    private JComponent buatKartuSisa() {
        angkaSisa.setFont(Tema.fontAngka(50f));
        angkaSisa.setForeground(Tema.HIJAU);
        keteranganBatang.setFont(Tema.font(Font.PLAIN, 12.5f));
        keteranganBatang.setForeground(Tema.TINTA_REDUP);

        JPanel rincian = new JPanel(new GridLayout(1, 2, 24, 0));
        rincian.setOpaque(false);
        rincian.add(blokAngka("Pemasukan", angkaMasuk, Tema.HIJAU));
        rincian.add(blokAngka("Pengeluaran", angkaKeluar, Tema.TINTA));

        JLabel judulJatah = penanda("JATAH AMAN PER HARI");
        angkaJatah.setFont(Tema.font(Font.BOLD, 18f));
        angkaJatah.setForeground(Tema.TINTA);
        keteranganJatah.setFont(Tema.font(Font.PLAIN, 12.5f));
        keteranganJatah.setForeground(Tema.TINTA_REDUP);
        JPanel jatah = new JPanel();
        jatah.setOpaque(false);
        jatah.setLayout(new BoxLayout(jatah, BoxLayout.Y_AXIS));
        for (JComponent k : new JComponent[]{judulJatah, angkaJatah, keteranganJatah}) {
            k.setAlignmentX(0f);
            jatah.add(k);
        }
        jatah.add(Box.createVerticalStrut(0));

        Kartu kartu = new Kartu(new BorderLayout());
        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        for (JComponent k : new JComponent[]{labelSisa, angkaSisa, rincian, jatah, batang, keteranganBatang}) {
            k.setAlignmentX(0f);
        }
        isi.add(labelSisa);
        isi.add(Box.createVerticalStrut(6));
        isi.add(angkaSisa);
        isi.add(Box.createVerticalStrut(18));
        isi.add(rincian);
        isi.add(Box.createVerticalStrut(16));
        isi.add(jatah);
        isi.add(Box.createVerticalGlue());
        isi.add(batang);
        isi.add(Box.createVerticalStrut(8));
        isi.add(keteranganBatang);
        kartu.add(isi, BorderLayout.CENTER);
        return kartu;
    }

    private JComponent blokAngka(String judul, JLabel angka, Color warna) {
        JLabel label = penanda(judul.toUpperCase(Locale.ROOT));
        angka.setFont(Tema.font(Font.BOLD, 18f));
        angka.setForeground(warna);
        JPanel blok = new JPanel();
        blok.setOpaque(false);
        blok.setLayout(new BoxLayout(blok, BoxLayout.Y_AXIS));
        label.setAlignmentX(0f);
        angka.setAlignmentX(0f);
        blok.add(label);
        blok.add(Box.createVerticalStrut(3));
        blok.add(angka);
        return blok;
    }

    private JComponent buatKartuBiaya() {
        JLabel judul = penanda("BIAYA TUGAS YANG MASIH AKTIF");
        angkaBiaya.setFont(Tema.fontAngka(34f));
        angkaBiaya.setForeground(Tema.TINTA);
        keteranganBiaya.setFont(Tema.font(Font.PLAIN, 12.5f));
        keteranganBiaya.setForeground(Tema.TINTA_REDUP);

        Kartu kartu = new Kartu(new BorderLayout());
        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        for (JComponent k : new JComponent[]{judul, angkaBiaya, keteranganBiaya}) {
            k.setAlignmentX(0f);
        }
        isi.add(judul);
        isi.add(Box.createVerticalStrut(6));
        isi.add(angkaBiaya);
        isi.add(Box.createVerticalGlue());
        isi.add(keteranganBiaya);
        kartu.add(isi, BorderLayout.CENTER);
        return kartu;
    }

    private JComponent buatKartuTenggat() {
        JLabel judul = penanda("TENGGAT TERDEKAT");
        daftarTenggat.setOpaque(false);
        daftarTenggat.setLayout(new BoxLayout(daftarTenggat, BoxLayout.Y_AXIS));

        JButton semua = Tombol.sekunder("Lihat semua tugas");
        semua.addActionListener(e -> konteks.tampilkanHalaman("tugas"));
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bawah.setOpaque(false);
        bawah.add(semua);

        Kartu kartu = new Kartu(new BorderLayout(0, 10));
        kartu.add(judul, BorderLayout.NORTH);
        kartu.add(daftarTenggat, BorderLayout.CENTER);
        kartu.add(bawah, BorderLayout.SOUTH);
        return kartu;
    }

    @Override
    public void tampilkan(DataAplikasi data, LocalDateTime sekarang) {
        tanggalHariIni.setText(Teks.tanggalPanjang(sekarang.toLocalDate()));
        YearMonth bulan = YearMonth.from(sekarang);

        long masuk = PerhitunganKeuangan.totalPemasukan(data.getTransaksi(), bulan);
        long keluar = PerhitunganKeuangan.totalPengeluaran(data.getTransaksi(), bulan);
        long sisa = masuk - keluar;
        labelSisa.setText("SISA UANG BULAN INI  \u00B7  " + Teks.bulan(bulan).toUpperCase(Locale.ROOT));
        angkaSisa.setText(Rupiah.format(sisa));
        angkaSisa.setForeground(sisa < 0 ? Tema.BATA : Tema.HIJAU);
        angkaMasuk.setText(Rupiah.format(masuk));
        angkaKeluar.setText(Rupiah.format(keluar));
        perbaruiBatang(masuk, keluar);
        long jatah = PerhitunganKeuangan.jatahHarian(sisa, sekarang.toLocalDate());
        angkaJatah.setText(Rupiah.format(jatah));
        keteranganJatah.setText(sisa <= 0 ? "Sisa uang bulan ini sudah habis."
                : "Untuk " + PerhitunganKeuangan.sisaHariBulan(sekarang.toLocalDate()) + " hari sampai akhir bulan.");

        List<Tugas> aktif = PenentuTugas.terdekat(data.getTugas(), Integer.MAX_VALUE);
        long biaya = PerhitunganKeuangan.totalBiayaTugasAktif(data.getTugas(), data.getBiayaPerTugas());
        angkaBiaya.setText(Rupiah.format(biaya));
        keteranganBiaya.setText(aktif.isEmpty() ? "Tidak ada tugas yang belum selesai."
                : "Dari " + aktif.size() + " tugas yang belum selesai.");

        isiTenggat(PenentuTugas.terdekat(data.getTugas(), JUMLAH_TENGGAT), sekarang);
    }

    private void perbaruiBatang(long masuk, long keluar) {
        if (masuk == 0 && keluar == 0) {
            batang.atur(0, Tema.HIJAU);
            keteranganBatang.setText("Belum ada transaksi bulan ini.");
        } else if (masuk == 0) {
            batang.atur(1, Tema.BATA);
            keteranganBatang.setText("Belum ada pemasukan yang tercatat bulan ini.");
        } else {
            double rasio = (double) keluar / masuk;
            Color warna = rasio >= 1 ? Tema.BATA : rasio >= BATAS_PERINGATAN ? Tema.KUNING : Tema.HIJAU;
            batang.atur(rasio, warna);
            keteranganBatang.setText("Sudah terpakai " + Math.round(rasio * 100) + "% dari pemasukan bulan ini.");
        }
    }

    private void isiTenggat(List<Tugas> daftar, LocalDateTime sekarang) {
        daftarTenggat.removeAll();
        if (daftar.isEmpty()) {
            JLabel kosong = new JLabel("<html><div style='width:260px'>Tidak ada tenggat yang menunggu. "
                    + "Tambahkan tugas supaya tenggatnya muncul di sini.</div></html>");
            kosong.setFont(Tema.font(Font.PLAIN, 13f));
            kosong.setForeground(Tema.TINTA_REDUP);
            daftarTenggat.add(kosong);
        }
        for (int i = 0; i < daftar.size(); i++) {
            daftarTenggat.add(new BarisTenggat(daftar.get(i), sekarang, i < daftar.size() - 1));
        }
        daftarTenggat.revalidate();
        daftarTenggat.repaint();
    }

    /** Satu baris tenggat: penanda prioritas, judul, dan sisa waktu. */
    private class BarisTenggat extends JPanel {
        private static final long serialVersionUID = 1L;

        BarisTenggat(Tugas tugas, LocalDateTime sekarang, boolean garisBawah) {
            super(new BorderLayout(14, 0));
            setOpaque(false);
            setAlignmentX(0f);
            setBorder(BorderFactory.createCompoundBorder(
                    garisBawah ? BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.GARIS) : BorderFactory.createEmptyBorder(),
                    BorderFactory.createEmptyBorder(16, 0, 16, 0)));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            JLabel judul = new JLabel(tugas.getJudul());
            judul.setFont(Tema.font(Font.BOLD, 14f));
            judul.setForeground(Tema.TINTA);
            JLabel rincian = new JLabel(tugas.getMataKuliah() + "  \u00B7  " + Teks.tenggatRingkas(tugas.getTenggat()));
            rincian.setFont(Tema.font(Font.PLAIN, 12.5f));
            rincian.setForeground(Tema.TINTA_REDUP);
            JPanel teks = new JPanel();
            teks.setOpaque(false);
            teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
            teks.add(judul);
            teks.add(Box.createVerticalStrut(3));
            teks.add(rincian);

            String sisaWaktu = PenentuTugas.keteranganSisaWaktu(tugas, sekarang);
            JLabel waktu = new JLabel(sisaWaktu.substring(0, 1).toUpperCase(Locale.ROOT) + sisaWaktu.substring(1));
            waktu.setFont(Tema.font(Font.BOLD, 13f));
            waktu.setForeground(PenentuTugas.mendesak(tugas, sekarang) ? Tema.BATA : Tema.TINTA);

            add(new PenandaPrioritas(Tema.warnaPrioritas(tugas.getPrioritas())), BorderLayout.WEST);
            add(teks, BorderLayout.CENTER);
            add(waktu, BorderLayout.EAST);

            MouseAdapter klik = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    konteks.tampilkanHalaman("tugas");
                }
            };
            addMouseListener(klik);
            judul.addMouseListener(klik);
            rincian.addMouseListener(klik);
            waktu.addMouseListener(klik);
        }
    }

    private static class PenandaPrioritas extends JComponent {
        private static final long serialVersionUID = 1L;
        private final Color warna;

        PenandaPrioritas(Color warna) {
            this.warna = warna;
            setPreferredSize(new Dimension(4, 40));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(warna);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
            g2.dispose();
        }
    }

    /** Batang tipis yang menunjukkan berapa bagian pemasukan yang sudah terpakai. */
    private static class BatangProporsi extends JComponent {
        private static final long serialVersionUID = 1L;
        private double rasio;
        private Color warna = Tema.HIJAU;

        BatangProporsi() {
            setPreferredSize(new Dimension(100, 10));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));
        }

        void atur(double rasio, Color warna) {
            this.rasio = Math.max(0, Math.min(1, rasio));
            this.warna = warna;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int tinggi = 10;
            int y = (getHeight() - tinggi) / 2;
            g2.setColor(Tema.GARIS);
            g2.fillRoundRect(0, y, getWidth(), tinggi, tinggi, tinggi);
            int lebar = (int) Math.round(getWidth() * rasio);
            if (lebar > 0) {
                g2.setColor(warna);
                g2.fillRoundRect(0, y, Math.max(lebar, tinggi), tinggi, tinggi, tinggi);
            }
            g2.dispose();
        }
    }
}
