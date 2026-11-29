package model;

import java.time.LocalDate;

/**
 * Satu catatan pemasukan atau pengeluaran.
 * Jumlah disimpan sebagai bilangan bulat dalam rupiah, bukan double,
 * supaya hasil hitungan uang tidak kena galat pembulatan.
 * Tugas terkait boleh kosong (null).
 */
public class Transaksi {

    private final long id;
    private final LocalDate tanggal;
    private final long jumlah;
    private final Kategori kategori;
    private final Long tugasId;
    private final String tugasJudul;
    private final String catatan;

    public Transaksi(long id, LocalDate tanggal, long jumlah, Kategori kategori,
                     Long tugasId, String tugasJudul, String catatan) {
        this.id = id;
        this.tanggal = tanggal;
        this.jumlah = jumlah;
        this.kategori = kategori;
        this.tugasId = tugasId;
        this.tugasJudul = tugasJudul;
        this.catatan = catatan == null ? "" : catatan;
    }

    public long getId() {
        return id;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public long getJumlah() {
        return jumlah;
    }

    public Kategori getKategori() {
        return kategori;
    }

    /** Id tugas terkait, atau null kalau tidak terkait tugas apa pun. */
    public Long getTugasId() {
        return tugasId;
    }

    /** Judul tugas terkait, atau null kalau tidak ada. */
    public String getTugasJudul() {
        return tugasJudul;
    }

    public String getCatatan() {
        return catatan;
    }

    public Jenis getJenis() {
        return kategori.getJenis();
    }

    public boolean isPengeluaran() {
        return kategori.getJenis() == Jenis.PENGELUARAN;
    }
}
