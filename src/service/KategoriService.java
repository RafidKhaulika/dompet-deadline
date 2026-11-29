package service;

import model.Jenis;
import model.Kategori;
import repository.KategoriRepository;

import java.util.List;

/**
 * Aturan untuk kategori: nama harus unik per jenis, dan kategori yang
 * masih dipakai transaksi tidak boleh dihapus.
 */
public class KategoriService {

    public static final int MAKS_NAMA = 40;

    private final KategoriRepository repository;

    public KategoriService(KategoriRepository repository) {
        this.repository = repository;
    }

    public List<Kategori> semua() {
        return repository.semua();
    }

    /** Menambah kategori baru. Mengembalikan id kategori yang tersimpan. */
    public long tambah(String namaTeks, Jenis jenis) {
        String nama = Validasi.wajib(namaTeks, "nama", "Nama kategori", MAKS_NAMA);
        if (jenis == null) {
            throw new InputTidakValidException("jenis", "Pilih jenis kategori: pemasukan atau pengeluaran.");
        }
        for (Kategori ada : repository.semua()) {
            if (ada.getJenis() == jenis && ada.getNama().equalsIgnoreCase(nama)) {
                throw new InputTidakValidException("nama", "Kategori \"" + ada.getNama() + "\" sudah ada untuk "
                        + jenis.getLabel().toLowerCase() + ". Pakai nama lain.");
            }
        }
        return repository.tambah(nama, jenis);
    }

    /** Menghapus kategori yang belum dipakai transaksi mana pun. */
    public void hapus(Kategori kategori) {
        int dipakai = repository.jumlahTransaksi(kategori.getId());
        if (dipakai > 0) {
            throw new InputTidakValidException("nama", "Kategori \"" + kategori.getNama() + "\" masih dipakai "
                    + dipakai + " transaksi, jadi belum bisa dihapus. Ganti dulu kategori pada transaksi tersebut.");
        }
        repository.hapus(kategori.getId());
    }
}
