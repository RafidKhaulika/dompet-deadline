package view;

import repository.Database;
import repository.KategoriRepository;
import repository.TransaksiRepository;
import repository.TugasRepository;
import service.KategoriService;
import service.PengingatTenggat;
import service.TransaksiService;
import service.TugasService;

/**
 * Kumpulan service yang dipakai tampilan. Dibuat sekali di Main lalu
 * diteruskan ke jendela dan dialog.
 */
public class Layanan {

    private final KategoriService kategori;
    private final TugasService tugas;
    private final TransaksiService transaksi;
    private final PengingatTenggat pengingat = new PengingatTenggat();

    public Layanan(KategoriService kategori, TugasService tugas, TransaksiService transaksi) {
        this.kategori = kategori;
        this.tugas = tugas;
        this.transaksi = transaksi;
    }

    /** Menyusun semua repository dan service di atas satu database. */
    public static Layanan dari(Database database) {
        return new Layanan(
                new KategoriService(new KategoriRepository(database)),
                new TugasService(new TugasRepository(database)),
                new TransaksiService(new TransaksiRepository(database)));
    }

    public KategoriService kategori() {
        return kategori;
    }

    public TugasService tugas() {
        return tugas;
    }

    public TransaksiService transaksi() {
        return transaksi;
    }

    public PengingatTenggat pengingat() {
        return pengingat;
    }

    /** Membaca seluruh data dari database. Jalankan di thread latar, bukan di thread tampilan. */
    public DataAplikasi muat() {
        return new DataAplikasi(transaksi.semua(), tugas.semua(), kategori.semua());
    }
}
