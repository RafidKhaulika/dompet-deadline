package service;

import model.Jenis;
import model.Kategori;
import model.Transaksi;
import model.Tugas;
import model.Prioritas;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Pembantu untuk membuat data uji dengan singkat.
 */
final class BantuTes {

    static final Kategori MAKAN = new Kategori(1, "Makan", Jenis.PENGELUARAN);
    static final Kategori CETAK = new Kategori(2, "Cetak dan Fotokopi", Jenis.PENGELUARAN);
    static final Kategori UANG_SAKU = new Kategori(3, "Uang Saku", Jenis.PEMASUKAN);

    private BantuTes() {
    }

    static Transaksi transaksi(String tanggal, long jumlah, Kategori kategori, Long tugasId) {
        return new Transaksi(0, LocalDate.parse(tanggal), jumlah, kategori, tugasId,
                tugasId == null ? null : "Tugas " + tugasId, "");
    }

    static Tugas tugas(long id, String tenggat, boolean selesai) {
        return new Tugas(id, "Tugas " + id, "PBO", LocalDateTime.parse(tenggat), Prioritas.SEDANG, selesai);
    }
}
