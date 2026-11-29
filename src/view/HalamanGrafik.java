package view;

import model.Transaksi;
import service.PerhitunganKeuangan;
import service.Rupiah;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Halaman grafik: pengeluaran per kategori pada bulan yang dipilih.
 */
public class HalamanGrafik extends JPanel implements Halaman {

    private static final long serialVersionUID = 1L;

    private final JComboBox<YearMonth> pilihBulan = new JComboBox<>();
    private final GrafikBatang grafik = new GrafikBatang();
    private final JLabel total = new JLabel(" ");
    private DataAplikasi data;
    private boolean sedangMengisi = false;

    public HalamanGrafik() {
        super(new BorderLayout(0, 14));
        setBackground(Tema.KERTAS);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 22, 30));

        JLabel judul = new JLabel("Grafik pengeluaran");
        judul.setFont(Tema.font(Font.BOLD, 24f));
        judul.setForeground(Tema.TINTA);
        JLabel penjelasan = new JLabel("Pengeluaran per kategori pada bulan yang dipilih");
        penjelasan.setFont(Tema.font(Font.PLAIN, 13f));
        penjelasan.setForeground(Tema.TINTA_REDUP);

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        judul.setAlignmentX(0f);
        penjelasan.setAlignmentX(0f);
        teks.add(judul);
        teks.add(Box.createVerticalStrut(2));
        teks.add(penjelasan);

        Tema.gayaCombo(pilihBulan);
        pilihBulan.setRenderer(new RendererBulan());
        pilihBulan.addActionListener(e -> {
            if (!sedangMengisi) {
                gambarUlang();
            }
        });
        JLabel labelBulan = new JLabel("Bulan");
        labelBulan.setFont(Tema.font(Font.BOLD, 12f));
        labelBulan.setForeground(Tema.TINTA_REDUP);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        kanan.add(labelBulan);
        kanan.add(pilihBulan);

        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.add(teks, BorderLayout.WEST);
        kepala.add(kanan, BorderLayout.EAST);

        JScrollPane gulir = new JScrollPane(grafik, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        gulir.setBorder(BorderFactory.createEmptyBorder());
        gulir.setOpaque(false);
        gulir.getViewport().setOpaque(false);
        Kartu kartu = new Kartu(new BorderLayout());
        kartu.setBorder(BorderFactory.createEmptyBorder(18, 22, 14, 22));
        kartu.add(gulir, BorderLayout.CENTER);

        total.setFont(Tema.font(Font.PLAIN, 12.5f));
        total.setForeground(Tema.TINTA_REDUP);

        add(kepala, BorderLayout.NORTH);
        add(kartu, BorderLayout.CENTER);
        add(total, BorderLayout.SOUTH);
    }

    @Override
    public void tampilkan(DataAplikasi dataBaru, LocalDateTime sekarang) {
        this.data = dataBaru;
        YearMonth sebelumnya = (YearMonth) pilihBulan.getSelectedItem();

        TreeSet<YearMonth> bulan = new TreeSet<>(Collections.reverseOrder());
        bulan.add(YearMonth.from(sekarang));
        for (Transaksi t : dataBaru.getTransaksi()) {
            bulan.add(YearMonth.from(t.getTanggal()));
        }

        sedangMengisi = true;
        pilihBulan.removeAllItems();
        for (YearMonth b : bulan) {
            pilihBulan.addItem(b);
        }
        pilihBulan.setSelectedItem(sebelumnya != null && bulan.contains(sebelumnya) ? sebelumnya : YearMonth.from(sekarang));
        sedangMengisi = false;
        gambarUlang();
    }

    private void gambarUlang() {
        YearMonth bulan = (YearMonth) pilihBulan.getSelectedItem();
        if (data == null || bulan == null) {
            return;
        }
        Map<String, Long> perKategori = PerhitunganKeuangan.pengeluaranPerKategori(data.getTransaksi(), bulan);
        grafik.setData(perKategori);
        long jumlah = PerhitunganKeuangan.totalPengeluaran(data.getTransaksi(), bulan);
        total.setText(perKategori.isEmpty() ? " "
                : "Total pengeluaran " + Teks.bulan(bulan) + ": " + Rupiah.format(jumlah)
                + "   |   " + perKategori.size() + " kategori");
    }

    private static class RendererBulan extends Tema.SelCombo {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> daftar, Object nilai, int indeks,
                                                      boolean terpilih, boolean fokus) {
            Object tampil = nilai instanceof YearMonth ? Teks.bulan((YearMonth) nilai) : nilai;
            return super.getListCellRendererComponent(daftar, tampil, indeks, terpilih, fokus);
        }
    }
}
