package view;

import model.Kategori;
import model.Transaksi;
import model.Tugas;
import service.PerhitunganKeuangan;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Salinan seluruh data yang sedang ditampilkan. Dimuat sekali di thread latar,
 * lalu dibagikan ke semua halaman, sehingga halaman tidak perlu menyentuh database.
 */
public class DataAplikasi {

    private final List<Transaksi> transaksi;
    private final List<Tugas> tugas;
    private final List<Kategori> kategori;
    private final Map<Long, Long> biayaPerTugas;

    public DataAplikasi(List<Transaksi> transaksi, List<Tugas> tugas, List<Kategori> kategori) {
        this.transaksi = Collections.unmodifiableList(transaksi);
        this.tugas = Collections.unmodifiableList(tugas);
        this.kategori = Collections.unmodifiableList(kategori);
        this.biayaPerTugas = PerhitunganKeuangan.biayaPerTugas(transaksi);
    }

    public List<Transaksi> getTransaksi() {
        return transaksi;
    }

    public List<Tugas> getTugas() {
        return tugas;
    }

    public List<Kategori> getKategori() {
        return kategori;
    }

    /** Total pengeluaran untuk setiap tugas, dengan id tugas sebagai kunci. */
    public Map<Long, Long> getBiayaPerTugas() {
        return biayaPerTugas;
    }

    public long biayaTugas(long tugasId) {
        return biayaPerTugas.getOrDefault(tugasId, 0L);
    }
}
