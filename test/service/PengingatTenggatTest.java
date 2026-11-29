package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static service.BantuTes.tugas;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import model.Tugas;

import org.junit.jupiter.api.Test;

class PengingatTenggatTest {

    private static final LocalDateTime SEKARANG = LocalDateTime.of(2026, 11, 5, 10, 0);

    @Test
    void tugasMendesakDiingatkanSekaliSaja() {
        PengingatTenggat pengingat = new PengingatTenggat();
        List<Tugas> daftar = Arrays.asList(tugas(1, "2026-11-05T20:00", false));

        assertEquals(1, pengingat.periksa(daftar, SEKARANG).size());
        assertEquals(0, pengingat.periksa(daftar, SEKARANG.plusMinutes(1)).size());
        assertEquals(0, pengingat.periksa(daftar, SEKARANG.plusMinutes(2)).size());
    }

    @Test
    void tugasBaruYangMenjadiMendesakIkutDiingatkan() {
        PengingatTenggat pengingat = new PengingatTenggat();
        Tugas pertama = tugas(1, "2026-11-05T20:00", false);
        Tugas kedua = tugas(2, "2026-11-06T09:00", false);

        assertEquals(1, pengingat.periksa(Arrays.asList(pertama), SEKARANG).size());
        List<Tugas> baru = pengingat.periksa(Arrays.asList(pertama, kedua), SEKARANG);
        assertEquals(1, baru.size());
        assertEquals(2, baru.get(0).getId());
    }

    @Test
    void tugasYangDibukaKembaliBolehDiingatkanLagi() {
        PengingatTenggat pengingat = new PengingatTenggat();
        Tugas belum = tugas(1, "2026-11-05T20:00", false);
        Tugas selesai = tugas(1, "2026-11-05T20:00", true);

        assertEquals(1, pengingat.periksa(Arrays.asList(belum), SEKARANG).size());
        assertEquals(0, pengingat.periksa(Arrays.asList(selesai), SEKARANG).size());
        assertEquals(1, pengingat.periksa(Arrays.asList(belum), SEKARANG).size());
    }

    @Test
    void tugasJauhDanTugasSelesaiTidakDiingatkan() {
        PengingatTenggat pengingat = new PengingatTenggat();
        List<Tugas> daftar = Arrays.asList(
                tugas(1, "2026-11-20T20:00", false),
                tugas(2, "2026-11-05T12:00", true));
        assertEquals(0, pengingat.periksa(daftar, SEKARANG).size());
    }
}
