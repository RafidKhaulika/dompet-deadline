package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

class ValidasiTest {

    @Test
    void tanggalDibacaDenganFormatHariBulanTahun() {
        assertEquals(LocalDate.of(2026, 11, 6), Validasi.parseTanggal("06-11-2026"));
        assertEquals(LocalDate.of(2026, 11, 6), Validasi.parseTanggal("06/11/2026"));
    }

    @Test
    void tanggalYangTidakAdaDitolak() {
        assertThrows(InputTidakValidException.class, () -> Validasi.parseTanggal("31-02-2026"));
        assertThrows(InputTidakValidException.class, () -> Validasi.parseTanggal("2026-11-06"));
        assertThrows(InputTidakValidException.class, () -> Validasi.parseTanggal(""));
    }

    @Test
    void jamDibacaDalamFormat24Jam() {
        assertEquals(LocalTime.of(23, 59), Validasi.parseWaktu("23:59"));
        assertEquals(LocalTime.of(8, 5), Validasi.parseWaktu("08.05"));
        assertThrows(InputTidakValidException.class, () -> Validasi.parseWaktu("24:00"));
        assertThrows(InputTidakValidException.class, () -> Validasi.parseWaktu("8 malam"));
    }

    @Test
    void teksWajibTidakBolehKosongAtauTerlaluPanjang() {
        assertEquals("PBO", Validasi.wajib("  PBO ", "mataKuliah", "Mata kuliah", 10));
        assertThrows(InputTidakValidException.class, () -> Validasi.wajib("   ", "judul", "Judul", 10));
        assertThrows(InputTidakValidException.class, () -> Validasi.wajib("terlalu panjang sekali", "judul", "Judul", 10));
    }
}
