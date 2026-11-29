package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static service.BantuTes.MAKAN;
import static service.BantuTes.UANG_SAKU;
import static service.BantuTes.tugas;

import java.util.ArrayList;
import java.util.List;

import model.Transaksi;
import repository.TransaksiRepository;

import org.junit.jupiter.api.Test;

/**
 * Menguji aturan di TransaksiService memakai repository palsu yang hanya
 * menyimpan di memori, jadi tidak butuh database.
 */
class TransaksiServiceTest {

    private static class RepositoryPalsu extends TransaksiRepository {
        final List<Transaksi> tersimpan = new ArrayList<>();

        RepositoryPalsu() {
            super(null);
        }

        @Override
        public long tambah(Transaksi transaksi) {
            tersimpan.add(transaksi);
            return tersimpan.size();
        }
    }

    @Test
    void transaksiValidDisimpanDenganTugasTerkait() {
        RepositoryPalsu repo = new RepositoryPalsu();
        TransaksiService service = new TransaksiService(repo);

        long id = service.simpan(0, "03-11-2026", "Rp 45.000", MAKAN, tugas(7, "2026-11-10T10:00", false), " cetak ");

        assertEquals(1, id);
        Transaksi t = repo.tersimpan.get(0);
        assertEquals(45000, t.getJumlah());
        assertEquals(Long.valueOf(7), t.getTugasId());
        assertEquals("Tugas 7", t.getTugasJudul());
        assertEquals("cetak", t.getCatatan());
    }

    @Test
    void tugasBolehKosong() {
        RepositoryPalsu repo = new RepositoryPalsu();
        new TransaksiService(repo).simpan(0, "03-11-2026", "20000", MAKAN, null, "");
        assertNull(repo.tersimpan.get(0).getTugasId());
    }

    @Test
    void pemasukanTidakBolehDikaitkanDenganTugas() {
        TransaksiService service = new TransaksiService(new RepositoryPalsu());
        InputTidakValidException e = assertThrows(InputTidakValidException.class,
                () -> service.simpan(0, "03-11-2026", "100000", UANG_SAKU, tugas(7, "2026-11-10T10:00", false), ""));
        assertEquals("tugas", e.getBidang());
    }

    @Test
    void kategoriWajibDipilih() {
        TransaksiService service = new TransaksiService(new RepositoryPalsu());
        InputTidakValidException e = assertThrows(InputTidakValidException.class,
                () -> service.simpan(0, "03-11-2026", "100000", null, null, ""));
        assertEquals("kategori", e.getBidang());
    }

    @Test
    void isianPertamaYangSalahDilaporkanLebihDulu() {
        TransaksiService service = new TransaksiService(new RepositoryPalsu());
        InputTidakValidException e = assertThrows(InputTidakValidException.class,
                () -> service.simpan(0, "bukan tanggal", "abc", MAKAN, null, ""));
        assertEquals("tanggal", e.getBidang());
    }
}
