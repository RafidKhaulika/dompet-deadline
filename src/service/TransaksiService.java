package service;

import model.Jenis;
import model.Kategori;
import model.Transaksi;
import model.Tugas;
import repository.TransaksiRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Validasi dan penyimpanan transaksi.
 */
public class TransaksiService {

    public static final int MAKS_CATATAN = 200;

    private final TransaksiRepository repository;

    public TransaksiService(TransaksiRepository repository) {
        this.repository = repository;
    }

    public List<Transaksi> semua() {
        return repository.semua();
    }

    /**
     * Menyimpan transaksi. Kalau {@code id} sama dengan 0, transaksi ditambahkan
     * sebagai data baru, selain itu data lama diubah.
     *
     * @param tugas tugas terkait, boleh null. Hanya pengeluaran yang boleh punya tugas terkait.
     * @return id transaksi yang tersimpan
     * @throws InputTidakValidException jika ada isian yang tidak valid
     */
    public long simpan(long id, String tanggalTeks, String jumlahTeks, Kategori kategori,
                       Tugas tugas, String catatanTeks) {
        LocalDate tanggal = Validasi.parseTanggal(tanggalTeks);
        long jumlah = Rupiah.parse(jumlahTeks);
        if (kategori == null) {
            throw new InputTidakValidException("kategori",
                    "Pilih kategori dulu. Kalau belum ada yang cocok, tambahkan lewat tombol Kategori baru.");
        }
        if (tugas != null && kategori.getJenis() == Jenis.PEMASUKAN) {
            throw new InputTidakValidException("tugas",
                    "Pemasukan tidak bisa dikaitkan dengan tugas. Kosongkan pilihan tugas.");
        }
        String catatan = Validasi.opsional(catatanTeks, "catatan", "Catatan", MAKS_CATATAN);

        Long tugasId = tugas == null ? null : Long.valueOf(tugas.getId());
        String tugasJudul = tugas == null ? null : tugas.getJudul();
        Transaksi transaksi = new Transaksi(id, tanggal, jumlah, kategori, tugasId, tugasJudul, catatan);

        if (id == 0) {
            return repository.tambah(transaksi);
        }
        repository.ubah(transaksi);
        return id;
    }

    public void hapus(long id) {
        repository.hapus(id);
    }
}
