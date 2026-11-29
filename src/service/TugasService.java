package service;

import model.Prioritas;
import model.Tugas;
import repository.TugasRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Validasi dan penyimpanan tugas.
 */
public class TugasService {

    public static final int MAKS_JUDUL = 100;
    public static final int MAKS_MATA_KULIAH = 60;

    private final TugasRepository repository;

    public TugasService(TugasRepository repository) {
        this.repository = repository;
    }

    public List<Tugas> semua() {
        return repository.semua();
    }

    /**
     * Menyimpan tugas. Kalau {@code id} sama dengan 0, tugas ditambahkan sebagai
     * data baru, selain itu data lama diubah.
     *
     * @return id tugas yang tersimpan
     * @throws InputTidakValidException jika ada isian yang tidak valid
     */
    public long simpan(long id, String judulTeks, String mataKuliahTeks, String tanggalTeks,
                       String waktuTeks, Prioritas prioritas, boolean selesai) {
        String judul = Validasi.wajib(judulTeks, "judul", "Judul tugas", MAKS_JUDUL);
        String mataKuliah = Validasi.wajib(mataKuliahTeks, "mataKuliah", "Mata kuliah", MAKS_MATA_KULIAH);
        LocalDateTime tenggat = LocalDateTime.of(Validasi.parseTanggal(tanggalTeks), Validasi.parseWaktu(waktuTeks));
        if (prioritas == null) {
            throw new InputTidakValidException("prioritas", "Pilih prioritas tugas: tinggi, sedang, atau rendah.");
        }
        Tugas tugas = new Tugas(id, judul, mataKuliah, tenggat, prioritas, selesai);
        if (id == 0) {
            return repository.tambah(tugas);
        }
        repository.ubah(tugas);
        return id;
    }

    public void ubahSelesai(long id, boolean selesai) {
        repository.ubahSelesai(id, selesai);
    }

    public void hapus(long id) {
        repository.hapus(id);
    }
}
