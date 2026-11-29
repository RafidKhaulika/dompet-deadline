package service;

import model.Tugas;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Logika tentang tenggat tugas: mana yang terdekat dan mana yang mendesak.
 * Waktu "sekarang" selalu diberikan dari luar supaya mudah diuji.
 */
public final class PenentuTugas {

    /** Tugas dianggap mendesak kalau tenggatnya tinggal sekian jam lagi (atau sudah lewat). */
    public static final int JAM_MENDESAK = 24;

    private PenentuTugas() {
    }

    /** Tugas yang belum selesai dengan tenggat paling dekat, paling banyak {@code jumlah}. */
    public static List<Tugas> terdekat(List<Tugas> semua, int jumlah) {
        List<Tugas> aktif = new ArrayList<>();
        for (Tugas t : semua) {
            if (!t.isSelesai()) {
                aktif.add(t);
            }
        }
        aktif.sort((a, b) -> {
            int banding = a.getTenggat().compareTo(b.getTenggat());
            return banding != 0 ? banding : Integer.compare(b.getPrioritas().getBobot(), a.getPrioritas().getBobot());
        });
        return aktif.size() > jumlah ? new ArrayList<>(aktif.subList(0, jumlah)) : aktif;
    }

    /** Mendesak: belum selesai dan tenggatnya paling lama 24 jam dari sekarang (termasuk yang sudah lewat). */
    public static boolean mendesak(Tugas tugas, LocalDateTime sekarang) {
        return !tugas.isSelesai() && !tugas.getTenggat().isAfter(sekarang.plusHours(JAM_MENDESAK));
    }

    /** Terlambat: belum selesai dan tenggatnya sudah lewat. */
    public static boolean terlambat(Tugas tugas, LocalDateTime sekarang) {
        return !tugas.isSelesai() && tugas.getTenggat().isBefore(sekarang);
    }

    public static List<Tugas> daftarMendesak(List<Tugas> semua, LocalDateTime sekarang) {
        List<Tugas> hasil = new ArrayList<>();
        for (Tugas t : semua) {
            if (mendesak(t, sekarang)) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    /** Teks pendek tentang sisa waktu, contoh "5 jam lagi" atau "terlambat 2 hari". */
    public static String keteranganSisaWaktu(Tugas tugas, LocalDateTime sekarang) {
        if (tugas.isSelesai()) {
            return "selesai";
        }
        if (terlambat(tugas, sekarang)) {
            return "terlambat " + formatDurasi(Duration.between(tugas.getTenggat(), sekarang));
        }
        return formatDurasi(Duration.between(sekarang, tugas.getTenggat())) + " lagi";
    }

    /** Menit jika kurang dari 1 jam, jam jika kurang dari 1 hari, selain itu hari. */
    public static String formatDurasi(Duration durasi) {
        long menit = Math.max(0, durasi.toMinutes());
        if (menit < 60) {
            return menit + " menit";
        }
        long jam = menit / 60;
        if (jam < 24) {
            return jam + " jam";
        }
        return (jam / 24) + " hari";
    }
}
