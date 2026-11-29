package service;

import model.Transaksi;
import model.Tugas;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Perhitungan keuangan dari daftar transaksi. Semua method murni (tidak
 * menyentuh database), jadi mudah diuji.
 */
public final class PerhitunganKeuangan {

    private PerhitunganKeuangan() {
    }

    /** Total pemasukan pada bulan tertentu. */
    public static long totalPemasukan(List<Transaksi> daftar, YearMonth bulan) {
        long total = 0;
        for (Transaksi t : daftar) {
            if (!t.isPengeluaran() && diBulan(t, bulan)) {
                total += t.getJumlah();
            }
        }
        return total;
    }

    /** Total pengeluaran pada bulan tertentu. */
    public static long totalPengeluaran(List<Transaksi> daftar, YearMonth bulan) {
        long total = 0;
        for (Transaksi t : daftar) {
            if (t.isPengeluaran() && diBulan(t, bulan)) {
                total += t.getJumlah();
            }
        }
        return total;
    }

    /** Sisa uang = total pemasukan dikurangi total pengeluaran pada bulan itu. Bisa negatif. */
    public static long sisaUang(List<Transaksi> daftar, YearMonth bulan) {
        return totalPemasukan(daftar, bulan) - totalPengeluaran(daftar, bulan);
    }

    /**
     * Pengeluaran per kategori pada satu bulan, diurutkan dari yang terbesar.
     * Kalau jumlahnya sama, diurutkan menurut nama.
     */
    public static Map<String, Long> pengeluaranPerKategori(List<Transaksi> daftar, YearMonth bulan) {
        Map<String, Long> jumlah = new HashMap<>();
        for (Transaksi t : daftar) {
            if (t.isPengeluaran() && diBulan(t, bulan)) {
                jumlah.merge(t.getKategori().getNama(), t.getJumlah(), Long::sum);
            }
        }
        List<Map.Entry<String, Long>> urut = new ArrayList<>(jumlah.entrySet());
        urut.sort((a, b) -> {
            int banding = Long.compare(b.getValue(), a.getValue());
            return banding != 0 ? banding : a.getKey().compareToIgnoreCase(b.getKey());
        });
        Map<String, Long> hasil = new LinkedHashMap<>();
        for (Map.Entry<String, Long> e : urut) {
            hasil.put(e.getKey(), e.getValue());
        }
        return hasil;
    }

    /** Total pengeluaran untuk setiap tugas (kunci: id tugas). Pengeluaran tanpa tugas tidak dihitung. */
    public static Map<Long, Long> biayaPerTugas(List<Transaksi> daftar) {
        Map<Long, Long> biaya = new HashMap<>();
        for (Transaksi t : daftar) {
            if (t.isPengeluaran() && t.getTugasId() != null) {
                biaya.merge(t.getTugasId(), t.getJumlah(), Long::sum);
            }
        }
        return biaya;
    }

    /** Jumlah biaya dari semua tugas yang belum selesai. */
    public static long totalBiayaTugasAktif(List<Tugas> tugas, Map<Long, Long> biayaPerTugas) {
        long total = 0;
        for (Tugas t : tugas) {
            if (!t.isSelesai()) {
                total += biayaPerTugas.getOrDefault(t.getId(), 0L);
            }
        }
        return total;
    }

    /** Jumlah hari yang tersisa di bulan berjalan, termasuk hari ini. */
    public static int sisaHariBulan(LocalDate hariIni) {
        return hariIni.lengthOfMonth() - hariIni.getDayOfMonth() + 1;
    }

    /**
     * Jatah aman per hari: sisa uang dibagi sisa hari di bulan ini.
     * Hasilnya 0 kalau sisa uang sudah habis atau minus.
     */
    public static long jatahHarian(long sisaUang, LocalDate hariIni) {
        if (sisaUang <= 0) {
            return 0;
        }
        return sisaUang / sisaHariBulan(hariIni);
    }

    private static boolean diBulan(Transaksi t, YearMonth bulan) {
        return YearMonth.from(t.getTanggal()).equals(bulan);
    }
}
