package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static service.BantuTes.tugas;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import model.Tugas;

import org.junit.jupiter.api.Test;

class PenentuTugasTest {

    private static final LocalDateTime SEKARANG = LocalDateTime.of(2026, 11, 5, 10, 0);

    @Test
    void tugasDalam24JamAdalahMendesak() {
        assertTrue(PenentuTugas.mendesak(tugas(1, "2026-11-05T15:00", false), SEKARANG));
        assertTrue(PenentuTugas.mendesak(tugas(2, "2026-11-06T10:00", false), SEKARANG));
    }

    @Test
    void tugasLebihDari24JamBelumMendesak() {
        assertFalse(PenentuTugas.mendesak(tugas(1, "2026-11-06T10:01", false), SEKARANG));
    }

    @Test
    void tugasSelesaiTidakPernahMendesak() {
        assertFalse(PenentuTugas.mendesak(tugas(1, "2026-11-05T11:00", true), SEKARANG));
    }

    @Test
    void tugasYangSudahLewatTenggatTetapMendesakDanTerlambat() {
        Tugas lewat = tugas(1, "2026-11-04T10:00", false);
        assertTrue(PenentuTugas.mendesak(lewat, SEKARANG));
        assertTrue(PenentuTugas.terlambat(lewat, SEKARANG));
    }

    @Test
    void terdekatMengambilYangBelumSelesaiMenurutTenggat() {
        List<Tugas> semua = Arrays.asList(
                tugas(1, "2026-11-20T10:00", false),
                tugas(2, "2026-11-06T10:00", true),
                tugas(3, "2026-11-08T10:00", false),
                tugas(4, "2026-11-07T10:00", false),
                tugas(5, "2026-11-30T10:00", false));
        List<Tugas> tiga = PenentuTugas.terdekat(semua, 3);
        assertEquals(3, tiga.size());
        assertEquals(4, tiga.get(0).getId());
        assertEquals(3, tiga.get(1).getId());
        assertEquals(1, tiga.get(2).getId());
    }

    @Test
    void keteranganSisaWaktuMemakaiSatuanYangPas() {
        assertEquals("30 menit lagi", PenentuTugas.keteranganSisaWaktu(tugas(1, "2026-11-05T10:30", false), SEKARANG));
        assertEquals("5 jam lagi", PenentuTugas.keteranganSisaWaktu(tugas(1, "2026-11-05T15:00", false), SEKARANG));
        assertEquals("3 hari lagi", PenentuTugas.keteranganSisaWaktu(tugas(1, "2026-11-08T10:00", false), SEKARANG));
        assertEquals("terlambat 2 jam", PenentuTugas.keteranganSisaWaktu(tugas(1, "2026-11-05T08:00", false), SEKARANG));
        assertEquals("selesai", PenentuTugas.keteranganSisaWaktu(tugas(1, "2026-11-05T08:00", true), SEKARANG));
    }
}
