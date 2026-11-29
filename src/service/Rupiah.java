package service;

import java.util.Locale;

/**
 * Pemformatan dan pembacaan nilai rupiah. Semua nilai uang berupa long
 * (rupiah utuh), tidak pernah double.
 */
public final class Rupiah {

    private Rupiah() {
    }

    /** Contoh: 1250000 menjadi "Rp 1.250.000". */
    public static String format(long jumlah) {
        String digit = Long.toString(Math.abs(jumlah));
        StringBuilder hasil = new StringBuilder();
        int hitung = 0;
        for (int i = digit.length() - 1; i >= 0; i--) {
            hasil.append(digit.charAt(i));
            hitung++;
            if (hitung % 3 == 0 && i > 0) {
                hasil.append('.');
            }
        }
        return (jumlah < 0 ? "-" : "") + "Rp " + hasil.reverse();
    }

    /** Bentuk singkat untuk label sempit. Contoh: 125000 menjadi "125rb", 1500000 menjadi "1,5jt". */
    public static String ringkas(long jumlah) {
        long mutlak = Math.abs(jumlah);
        String tanda = jumlah < 0 ? "-" : "";
        if (mutlak >= 1_000_000) {
            return tanda + desimal(mutlak / 1_000_000.0) + "jt";
        }
        if (mutlak >= 1_000) {
            return tanda + desimal(mutlak / 1_000.0) + "rb";
        }
        return tanda + mutlak;
    }

    private static String desimal(double nilai) {
        double bulat = Math.round(nilai * 10) / 10.0;
        if (bulat == Math.rint(bulat)) {
            return Long.toString((long) bulat);
        }
        return String.format(Locale.US, "%.1f", bulat).replace('.', ',');
    }

    /**
     * Membaca jumlah yang diketik pengguna. Awalan "Rp", spasi, dan titik
     * pemisah ribuan boleh dipakai, jadi "Rp 25.000" sama dengan "25000".
     *
     * @throws InputTidakValidException jika kosong, bukan angka bulat, atau tidak positif
     */
    public static long parse(String teks) {
        String bersih = teks == null ? "" : teks.trim();
        if (bersih.toLowerCase(Locale.ROOT).startsWith("rp")) {
            bersih = bersih.substring(2);
        }
        bersih = bersih.replace(" ", "").replace(".", "");

        if (bersih.isEmpty()) {
            throw new InputTidakValidException("jumlah",
                    "Jumlah wajib diisi. Tulis angka bulat dalam rupiah, contoh 25000.");
        }
        if (bersih.contains(",")) {
            throw new InputTidakValidException("jumlah",
                    "Jumlah tidak boleh memakai koma. Tulis angka bulat dalam rupiah, contoh 25000.");
        }
        for (int i = 0; i < bersih.length(); i++) {
            if (!Character.isDigit(bersih.charAt(i))) {
                throw new InputTidakValidException("jumlah",
                        "Jumlah hanya boleh berisi angka, contoh 25000 atau 25.000.");
            }
        }
        if (bersih.length() > 15) {
            throw new InputTidakValidException("jumlah", "Jumlah terlalu besar. Periksa lagi jumlah nolnya.");
        }
        long nilai = Long.parseLong(bersih);
        if (nilai <= 0) {
            throw new InputTidakValidException("jumlah", "Jumlah harus lebih dari 0.");
        }
        return nilai;
    }
}
