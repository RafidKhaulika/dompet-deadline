package view;

import model.Prioritas;
import model.Tugas;
import service.Validasi;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Window;
import java.time.LocalDate;

/**
 * Form untuk menambah atau mengubah satu tugas.
 */
public class FormTugas extends FormDasar {

    private static final long serialVersionUID = 1L;
    private static final String JAM_BAWAAN = "23:59";
    private static final int HARI_TENGGAT_BAWAAN = 7;

    private final Layanan layanan;
    private final Tugas lama;
    private final Runnable setelahSimpan;

    private final KolomTeks kolomJudul = new KolomTeks("contoh: Laporan praktikum PBO", 26);
    private final KolomTeks kolomMataKuliah = new KolomTeks("contoh: Praktikum PBO", 26);
    private final KolomTeks kolomTanggal = new KolomTeks("hari-bulan-tahun", 14);
    private final KolomTeks kolomJam = new KolomTeks("jj:mm", 5);
    private final JComboBox<Prioritas> pilihPrioritas = new JComboBox<>(Prioritas.values());
    private final JCheckBox kotakSelesai = new JCheckBox("Tugas ini sudah selesai");

    /**
     * @param lama tugas yang diubah, atau null untuk tugas baru
     * @param setelahSimpan dijalankan setelah data tersimpan
     */
    public FormTugas(Layanan layanan, Tugas lama, Runnable setelahSimpan) {
        super("Simpan");
        this.layanan = layanan;
        this.lama = lama;
        this.setelahSimpan = setelahSimpan;

        Tema.gayaCombo(pilihPrioritas);
        kolomJam.setPreferredSize(new Dimension(96, kolomJam.getPreferredSize().height));

        JPanel barisTenggat = new JPanel(new BorderLayout(8, 0));
        barisTenggat.setOpaque(false);
        barisTenggat.add(kolomTanggal, BorderLayout.CENTER);
        barisTenggat.add(kolomJam, BorderLayout.EAST);

        tambahBaris("Judul tugas", kolomJudul, "judul");
        tambahBaris("Mata kuliah", kolomMataKuliah, "mataKuliah");
        tambahBaris("Tenggat (tanggal dan jam)", barisTenggat, null);
        daftarkanBidang("tanggal", kolomTanggal);
        daftarkanBidang("waktu", kolomJam);
        tambahBaris("Prioritas", pilihPrioritas, "prioritas");
        if (lama != null) {
            kotakSelesai.setOpaque(false);
            kotakSelesai.setFocusPainted(false);
            kotakSelesai.setFont(Tema.font(Font.PLAIN, 13f));
            tambahBaris("Status", kotakSelesai, null);
        }

        isiAwal();
        susun();
    }

    /** Menampilkan dialog tugas. Isi {@code lama} dengan null untuk tugas baru. */
    public static void tampilkan(Window pemilik, Layanan layanan, Tugas lama, Runnable setelahSimpan) {
        FormTugas form = new FormTugas(layanan, lama, setelahSimpan);
        JendelaDialog.buka(pemilik, lama == null ? "Tambah tugas" : "Ubah tugas", form);
    }

    @Override
    void setelahTampil() {
        kolomJudul.requestFocusInWindow();
    }

    private void isiAwal() {
        if (lama == null) {
            kolomTanggal.setText(Validasi.FORMAT_TANGGAL.format(LocalDate.now().plusDays(HARI_TENGGAT_BAWAAN)));
            kolomJam.setText(JAM_BAWAAN);
            pilihPrioritas.setSelectedItem(Prioritas.SEDANG);
        } else {
            kolomJudul.setText(lama.getJudul());
            kolomMataKuliah.setText(lama.getMataKuliah());
            kolomTanggal.setText(Validasi.FORMAT_TANGGAL.format(lama.getTenggat().toLocalDate()));
            kolomJam.setText(Validasi.FORMAT_WAKTU.format(lama.getTenggat().toLocalTime()));
            pilihPrioritas.setSelectedItem(lama.getPrioritas());
            kotakSelesai.setSelected(lama.isSelesai());
        }
    }

    @Override
    protected void simpan() {
        kunci(true);
        final long id = lama == null ? 0 : lama.getId();
        final String judul = kolomJudul.getText();
        final String mataKuliah = kolomMataKuliah.getText();
        final String tanggal = kolomTanggal.getText();
        final String jam = kolomJam.getText();
        final Prioritas prioritas = (Prioritas) pilihPrioritas.getSelectedItem();
        final boolean selesai = lama != null && kotakSelesai.isSelected();

        Kerja.jalankan(() -> layanan.tugas().simpan(id, judul, mataKuliah, tanggal, jam, prioritas, selesai),
                hasil -> {
                    tutup();
                    setelahSimpan.run();
                },
                this::tampilkanKesalahan);
    }
}
