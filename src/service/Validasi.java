package service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Pembacaan dan pemeriksaan isian teks dari pengguna. Setiap pelanggaran
 * dilaporkan lewat {@link InputTidakValidException} dengan pesan yang
 * menjelaskan cara memperbaikinya.
 */
public final class Validasi {

    /** Format tanggal yang dipakai di seluruh aplikasi: hari-bulan-tahun. */
    public static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    /** Format jam 24 jam. */
    public static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);

    private Validasi() {
    }

    /** Membaca tanggal berformat hh-bb-tttt, contoh 06-11-2026. Garis miring juga diterima. */
    public static LocalDate parseTanggal(String teks) {
        String bersih = teks == null ? "" : teks.trim().replace('/', '-');
        if (bersih.isEmpty()) {
            throw new InputTidakValidException("tanggal",
                    "Tanggal wajib diisi. Tulis dengan format hari-bulan-tahun, contoh 06-11-2026.");
        }
        try {
            return LocalDate.parse(bersih, FORMAT_TANGGAL);
        } catch (DateTimeParseException e) {
            throw new InputTidakValidException("tanggal", "Tanggal \"" + teks.trim()
                    + "\" tidak dikenali. Tulis dengan format hari-bulan-tahun, contoh 06-11-2026.");
        }
    }

    /** Membaca jam berformat jj:mm (24 jam), contoh 23:59. Titik juga diterima sebagai pemisah. */
    public static LocalTime parseWaktu(String teks) {
        String bersih = teks == null ? "" : teks.trim().replace('.', ':');
        if (bersih.isEmpty()) {
            throw new InputTidakValidException("waktu", "Jam wajib diisi. Tulis dengan format jam:menit, contoh 23:59.");
        }
        try {
            return LocalTime.parse(bersih, FORMAT_WAKTU);
        } catch (DateTimeParseException e) {
            throw new InputTidakValidException("waktu", "Jam \"" + teks.trim()
                    + "\" tidak dikenali. Pakai format 24 jam jam:menit, contoh 08:30 atau 23:59.");
        }
    }

    /** Teks wajib diisi (tidak boleh kosong) dan tidak melebihi panjang maksimal. */
    public static String wajib(String teks, String bidang, String namaTampil, int maksimal) {
        String bersih = teks == null ? "" : teks.trim();
        if (bersih.isEmpty()) {
            throw new InputTidakValidException(bidang, namaTampil + " wajib diisi.");
        }
        return batasi(bersih, bidang, namaTampil, maksimal);
    }

    /** Teks boleh kosong, tetapi tidak boleh melebihi panjang maksimal. */
    public static String opsional(String teks, String bidang, String namaTampil, int maksimal) {
        String bersih = teks == null ? "" : teks.trim();
        return batasi(bersih, bidang, namaTampil, maksimal);
    }

    private static String batasi(String bersih, String bidang, String namaTampil, int maksimal) {
        if (bersih.length() > maksimal) {
            throw new InputTidakValidException(bidang, namaTampil + " terlalu panjang. Maksimal " + maksimal
                    + " karakter, sekarang " + bersih.length() + ".");
        }
        return bersih;
    }
}
