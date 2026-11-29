package service;

import model.Jenis;
import model.Kategori;
import model.Prioritas;
import model.Tugas;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Mengisi beberapa tugas dan transaksi contoh. Dipakai untuk mencoba
 * aplikasi atau mengambil tangkapan layar, bukan untuk pemakaian sehari-hari.
 * Tanggal contoh dibuat relatif terhadap hari ini supaya dashboard selalu terisi.
 */
public class DataContoh {

    private final KategoriService kategoriService;
    private final TugasService tugasService;
    private final TransaksiService transaksiService;

    public DataContoh(KategoriService kategoriService, TugasService tugasService,
                      TransaksiService transaksiService) {
        this.kategoriService = kategoriService;
        this.tugasService = tugasService;
        this.transaksiService = transaksiService;
    }

    public void isi(LocalDateTime sekarang) {
        Tugas laporan = buatTugas("Laporan Praktikum PBO", "Praktikum PBO", sekarang.plusHours(20),
                Prioritas.TINGGI, false);
        Tugas makalah = buatTugas("Makalah Basis Data", "Basis Data", sekarang.plusDays(3),
                Prioritas.SEDANG, false);
        Tugas poster = buatTugas("Poster Sistem Digital", "Sistem Digital", sekarang.plusDays(6),
                Prioritas.RENDAH, false);
        buatTugas("Tugas Besar Dompet Deadline", "Praktikum PBO", sekarang.plusDays(11),
                Prioritas.TINGGI, false);
        buatTugas("Resume Bab 3 Statistika", "Statistika", sekarang.minusDays(2),
                Prioritas.SEDANG, true);

        LocalDate hariIni = sekarang.toLocalDate();
        transaksi(hariIni, 1, 1_500_000, "Uang Saku", null, "Kiriman bulanan");
        transaksi(hariIni, 2, 350_000, "Kerja Paruh Waktu", null, "Asisten dosen");
        transaksi(hariIni, 1, 25_000, "Makan", null, "Sarapan");
        transaksi(hariIni, 2, 38_000, "Makan", null, "Makan siang");
        transaksi(hariIni, 3, 45_000, "Cetak dan Fotokopi", laporan, "Cetak laporan 40 halaman");
        transaksi(hariIni, 3, 15_000, "Cetak dan Fotokopi", laporan, "Jilid spiral");
        transaksi(hariIni, 4, 28_000, "Cetak dan Fotokopi", makalah, "Fotokopi jurnal");
        transaksi(hariIni, 4, 60_000, "Transport", null, "Ojek ke kampus");
        transaksi(hariIni, 5, 100_000, "Kuota Internet", null, "Paket bulanan");
        transaksi(hariIni, 5, 32_000, "Alat Tulis", poster, "Kertas karton dan spidol");
        transaksi(hariIni, 6, 41_000, "Makan", null, "Makan malam");
    }

    private Tugas buatTugas(String judul, String mataKuliah, LocalDateTime tenggat,
                            Prioritas prioritas, boolean selesai) {
        long id = tugasService.simpan(0, judul, mataKuliah,
                Validasi.FORMAT_TANGGAL.format(tenggat), Validasi.FORMAT_WAKTU.format(tenggat), prioritas, selesai);
        return new Tugas(id, judul, mataKuliah, tenggat, prioritas, selesai);
    }

    /** Menyimpan satu transaksi. {@code hari} dibatasi agar tidak melewati hari ini dan tidak keluar dari bulan ini. */
    private void transaksi(LocalDate hariIni, int hari, long jumlah, String namaKategori,
                           Tugas tugas, String catatan) {
        int hariDipakai = Math.min(hari, hariIni.getDayOfMonth());
        LocalDate tanggal = hariIni.withDayOfMonth(hariDipakai);
        Kategori kategori = cariKategori(namaKategori);
        transaksiService.simpan(0, Validasi.FORMAT_TANGGAL.format(tanggal), Long.toString(jumlah),
                kategori, tugas, catatan);
    }

    private Kategori cariKategori(String nama) {
        List<Kategori> semua = kategoriService.semua();
        for (Kategori k : semua) {
            if (k.getNama().equalsIgnoreCase(nama)) {
                return k;
            }
        }
        long id = kategoriService.tambah(nama, Jenis.PENGELUARAN);
        return new Kategori(id, nama, Jenis.PENGELUARAN);
    }
}
