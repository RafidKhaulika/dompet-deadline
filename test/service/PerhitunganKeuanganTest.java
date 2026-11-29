package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static service.BantuTes.CETAK;
import static service.BantuTes.MAKAN;
import static service.BantuTes.UANG_SAKU;
import static service.BantuTes.transaksi;
import static service.BantuTes.tugas;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import model.Transaksi;
import model.Tugas;

import org.junit.jupiter.api.Test;

class PerhitunganKeuanganTest {

    private static final YearMonth NOVEMBER = YearMonth.of(2026, 11);

    private List<Transaksi> contoh() {
        return Arrays.asList(
                transaksi("2026-11-01", 1_500_000, UANG_SAKU, null),
                transaksi("2026-11-02", 25_000, MAKAN, null),
                transaksi("2026-11-03", 45_000, CETAK, 7L),
                transaksi("2026-11-04", 15_000, CETAK, 7L),
                transaksi("2026-11-05", 40_000, MAKAN, null),
                transaksi("2026-10-31", 999_000, MAKAN, null));
    }

    @Test
    void sisaUangAdalahPemasukanDikurangiPengeluaranBulanItu() {
        assertEquals(1_500_000, PerhitunganKeuangan.totalPemasukan(contoh(), NOVEMBER));
        assertEquals(125_000, PerhitunganKeuangan.totalPengeluaran(contoh(), NOVEMBER));
        assertEquals(1_375_000, PerhitunganKeuangan.sisaUang(contoh(), NOVEMBER));
    }

    @Test
    void transaksiBulanLainTidakIkutDihitung() {
        assertEquals(999_000, PerhitunganKeuangan.totalPengeluaran(contoh(), YearMonth.of(2026, 10)));
    }

    @Test
    void sisaUangBisaNegatifKalauPengeluaranLebihBesar() {
        List<Transaksi> boros = Arrays.asList(
                transaksi("2026-11-01", 100_000, UANG_SAKU, null),
                transaksi("2026-11-02", 150_000, MAKAN, null));
        assertEquals(-50_000, PerhitunganKeuangan.sisaUang(boros, NOVEMBER));
    }

    @Test
    void bulanKosongMenghasilkanNol() {
        assertEquals(0, PerhitunganKeuangan.sisaUang(new ArrayList<Transaksi>(), NOVEMBER));
    }

    @Test
    void pengeluaranPerKategoriUrutDariYangTerbesar() {
        Map<String, Long> hasil = PerhitunganKeuangan.pengeluaranPerKategori(contoh(), NOVEMBER);
        assertEquals(2, hasil.size());
        assertEquals("Makan", hasil.keySet().iterator().next());
        assertEquals(65_000L, hasil.get("Makan"));
        assertEquals(60_000L, hasil.get("Cetak dan Fotokopi"));
    }

    @Test
    void biayaPerTugasHanyaMenghitungPengeluaranYangTerkait() {
        Map<Long, Long> biaya = PerhitunganKeuangan.biayaPerTugas(contoh());
        assertEquals(1, biaya.size());
        assertEquals(60_000L, biaya.get(7L));
    }

    @Test
    void totalBiayaHanyaDariTugasYangMasihAktif() {
        Map<Long, Long> biaya = PerhitunganKeuangan.biayaPerTugas(contoh());
        List<Tugas> aktif = Arrays.asList(tugas(7, "2026-11-10T10:00", false));
        List<Tugas> selesai = Arrays.asList(tugas(7, "2026-11-10T10:00", true));
        assertEquals(60_000, PerhitunganKeuangan.totalBiayaTugasAktif(aktif, biaya));
        assertEquals(0, PerhitunganKeuangan.totalBiayaTugasAktif(selesai, biaya));
    }

    @Test
    void jatahHarianMembagiSisaUangDenganSisaHariTermasukHariIni() {
        LocalDate lima = LocalDate.of(2026, 11, 5);
        assertEquals(26, PerhitunganKeuangan.sisaHariBulan(lima));
        assertEquals(100_000, PerhitunganKeuangan.jatahHarian(2_600_000, lima));
        assertEquals(50_000, PerhitunganKeuangan.jatahHarian(50_000, LocalDate.of(2026, 11, 30)));
    }

    @Test
    void jatahHarianNolKalauUangSudahHabis() {
        LocalDate lima = LocalDate.of(2026, 11, 5);
        assertEquals(0, PerhitunganKeuangan.jatahHarian(0, lima));
        assertEquals(0, PerhitunganKeuangan.jatahHarian(-30_000, lima));
    }
}
