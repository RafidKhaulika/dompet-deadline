package view;

import model.Jenis;
import model.Kategori;
import model.Transaksi;
import model.Tugas;
import service.Validasi;

import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.time.LocalDate;
import java.util.List;

/**
 * Form untuk mencatat atau mengubah satu transaksi.
 * Pilihan tugas hanya aktif untuk pengeluaran.
 */
public class FormTransaksi extends FormDasar {

    private static final long serialVersionUID = 1L;
    private static final String TANPA_TUGAS = "Tidak terkait tugas";

    private final Layanan layanan;
    private final Transaksi lama;
    private final Runnable setelahSimpan;
    private List<Kategori> daftarKategori;

    private final JRadioButton pilihPengeluaran = new JRadioButton("Pengeluaran");
    private final JRadioButton pilihPemasukan = new JRadioButton("Pemasukan");
    private final KolomTeks kolomTanggal = new KolomTeks("hari-bulan-tahun, contoh 06-11-2026", 24);
    private final KolomTeks kolomJumlah = new KolomTeks("angka bulat dalam rupiah, contoh 25000", 24);
    private final JComboBox<Kategori> pilihKategori = new JComboBox<>();
    private final JComboBox<Object> pilihTugas = new JComboBox<>();
    private final KolomTeks kolomCatatan = new KolomTeks("opsional, misalnya cetak laporan", 24);

    /**
     * @param lama transaksi yang diubah, atau null untuk transaksi baru
     * @param setelahSimpan dijalankan setelah data tersimpan, biasanya untuk memuat ulang tampilan
     */
    public FormTransaksi(Layanan layanan, List<Kategori> kategori, List<Tugas> tugas,
                         Transaksi lama, Runnable setelahSimpan) {
        super("Simpan");
        this.layanan = layanan;
        this.lama = lama;
        this.setelahSimpan = setelahSimpan;
        this.daftarKategori = kategori;

        Tema.gayaCombo(pilihKategori);
        Tema.gayaCombo(pilihTugas);
        pilihTugas.setRenderer(new RendererTugas());
        pilihTugas.addItem(TANPA_TUGAS);
        for (Tugas t : tugas) {
            pilihTugas.addItem(t);
        }

        ButtonGroup kelompok = new ButtonGroup();
        for (JRadioButton r : new JRadioButton[]{pilihPengeluaran, pilihPemasukan}) {
            r.setOpaque(false);
            r.setFocusPainted(false);
            r.setFont(Tema.font(Font.PLAIN, 13f));
            kelompok.add(r);
        }
        pilihPengeluaran.addActionListener(e -> jenisBerubah());
        pilihPemasukan.addActionListener(e -> jenisBerubah());

        JPanel barisJenis = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barisJenis.setOpaque(false);
        barisJenis.add(pilihPengeluaran);
        barisJenis.add(Box.createHorizontalStrut(18));
        barisJenis.add(pilihPemasukan);

        JButton hariIni = Tombol.sekunder("Hari ini");
        hariIni.addActionListener(e -> kolomTanggal.setText(Validasi.FORMAT_TANGGAL.format(LocalDate.now())));
        JPanel barisTanggal = new JPanel(new BorderLayout(8, 0));
        barisTanggal.setOpaque(false);
        barisTanggal.add(kolomTanggal, BorderLayout.CENTER);
        barisTanggal.add(hariIni, BorderLayout.EAST);

        JButton kategoriBaru = Tombol.sekunder("Kategori baru");
        kategoriBaru.addActionListener(e -> bukaFormKategori());
        JPanel barisKategori = new JPanel(new BorderLayout(8, 0));
        barisKategori.setOpaque(false);
        barisKategori.add(pilihKategori, BorderLayout.CENTER);
        barisKategori.add(kategoriBaru, BorderLayout.EAST);

        tambahBaris("Jenis", barisJenis, "jenis");
        tambahBaris("Tanggal", barisTanggal, null);
        daftarkanBidang("tanggal", kolomTanggal);
        tambahBaris("Jumlah (Rp)", kolomJumlah, "jumlah");
        tambahBaris("Kategori", barisKategori, null);
        daftarkanBidang("kategori", pilihKategori);
        tambahBaris("Tugas terkait", pilihTugas, "tugas");
        tambahBaris("Catatan", kolomCatatan, "catatan");

        isiAwal();
        susun();
    }

    /** Menampilkan dialog transaksi. Isi {@code lama} dengan null untuk transaksi baru. */
    public static void tampilkan(Window pemilik, Layanan layanan, List<Kategori> kategori, List<Tugas> tugas,
                                 Transaksi lama, Runnable setelahSimpan) {
        FormTransaksi form = new FormTransaksi(layanan, kategori, tugas, lama, setelahSimpan);
        JendelaDialog.buka(pemilik, lama == null ? "Catat transaksi" : "Ubah transaksi", form);
    }

    @Override
    void setelahTampil() {
        (lama == null ? kolomJumlah : kolomTanggal).requestFocusInWindow();
    }

    private void isiAwal() {
        if (lama == null) {
            pilihPengeluaran.setSelected(true);
            kolomTanggal.setText(Validasi.FORMAT_TANGGAL.format(LocalDate.now()));
            isiKategori(null);
        } else {
            (lama.isPengeluaran() ? pilihPengeluaran : pilihPemasukan).setSelected(true);
            kolomTanggal.setText(Validasi.FORMAT_TANGGAL.format(lama.getTanggal()));
            kolomJumlah.setText(Long.toString(lama.getJumlah()));
            kolomCatatan.setText(lama.getCatatan());
            isiKategori(lama.getKategori());
            if (lama.getTugasId() != null) {
                for (int i = 1; i < pilihTugas.getItemCount(); i++) {
                    Object item = pilihTugas.getItemAt(i);
                    if (item instanceof Tugas && ((Tugas) item).getId() == lama.getTugasId()) {
                        pilihTugas.setSelectedIndex(i);
                    }
                }
            }
        }
        aturPilihanTugas();
    }

    private Jenis jenisTerpilih() {
        return pilihPemasukan.isSelected() ? Jenis.PEMASUKAN : Jenis.PENGELUARAN;
    }

    private void jenisBerubah() {
        isiKategori(null);
        aturPilihanTugas();
    }

    /** Mengisi pilihan kategori sesuai jenis yang dipilih, lalu memilih {@code pilih} kalau ada. */
    private void isiKategori(Kategori pilih) {
        pilihKategori.removeAllItems();
        for (Kategori k : daftarKategori) {
            if (k.getJenis() == jenisTerpilih()) {
                pilihKategori.addItem(k);
            }
        }
        if (pilih != null) {
            pilihKategori.setSelectedItem(pilih);
        }
    }

    private void aturPilihanTugas() {
        boolean aktif = jenisTerpilih() == Jenis.PENGELUARAN;
        pilihTugas.setEnabled(aktif);
        if (!aktif) {
            pilihTugas.setSelectedIndex(0);
        }
    }

    private void bukaFormKategori() {
        long idBaru = FormKategori.tampilkan(SwingUtilities.getWindowAncestor(this), layanan, jenisTerpilih());
        Kerja.jalankan(() -> layanan.kategori().semua(), hasil -> {
            daftarKategori = hasil;
            Kategori dipilihLagi = (Kategori) pilihKategori.getSelectedItem();
            for (Kategori k : hasil) {
                if (k.getId() == idBaru) {
                    (k.getJenis() == Jenis.PEMASUKAN ? pilihPemasukan : pilihPengeluaran).setSelected(true);
                    dipilihLagi = k;
                }
            }
            isiKategori(dipilihLagi);
            aturPilihanTugas();
        }, this::tampilkanKesalahan);
    }

    @Override
    protected void simpan() {
        kunci(true);
        final long id = lama == null ? 0 : lama.getId();
        final String tanggal = kolomTanggal.getText();
        final String jumlah = kolomJumlah.getText();
        final String catatan = kolomCatatan.getText();
        final Kategori kategori = (Kategori) pilihKategori.getSelectedItem();
        Object terpilih = pilihTugas.getSelectedItem();
        final Tugas tugas = terpilih instanceof Tugas ? (Tugas) terpilih : null;

        Kerja.jalankan(() -> layanan.transaksi().simpan(id, tanggal, jumlah, kategori, tugas, catatan),
                hasil -> {
                    tutup();
                    setelahSimpan.run();
                },
                this::tampilkanKesalahan);
    }

    /** Menampilkan tugas sebagai "judul (mata kuliah)" pada daftar pilihan. */
    private static class RendererTugas extends Tema.SelCombo {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> daftar, Object nilai, int indeks,
                                                      boolean terpilih, boolean fokus) {
            Object tampil = nilai;
            if (nilai instanceof Tugas) {
                Tugas t = (Tugas) nilai;
                tampil = t.getJudul() + "  (" + t.getMataKuliah() + ")" + (t.isSelesai() ? "  - selesai" : "");
            }
            return super.getListCellRendererComponent(daftar, tampil, indeks, terpilih, fokus);
        }
    }
}
