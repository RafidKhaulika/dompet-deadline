package view;

import java.time.LocalDateTime;

/**
 * Sebuah halaman pada jendela utama yang bisa menyegarkan isinya dari data terbaru.
 */
public interface Halaman {

    /** Menampilkan data terbaru. {@code sekarang} dipakai untuk menghitung sisa waktu tenggat. */
    void tampilkan(DataAplikasi data, LocalDateTime sekarang);
}
