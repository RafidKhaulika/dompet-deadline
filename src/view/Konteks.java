package view;

import model.Transaksi;
import model.Tugas;

import java.awt.Window;

/**
 * Hal-hal yang bisa diminta sebuah halaman kepada jendela utama.
 * Dengan antarmuka ini, halaman tidak perlu tahu cara kerja jendela utama.
 */
public interface Konteks {

    Layanan layanan();

    /** Jendela induk untuk kotak dialog. */
    Window jendela();

    /** Memuat ulang data dari database lalu menyegarkan semua halaman. */
    void muatUlang();

    /** Menampilkan pesan singkat di bilah status sebagai umpan balik. */
    void beriTahu(String pesan);

    /** Membuka dialog transaksi. Isi null untuk transaksi baru. */
    void bukaDialogTransaksi(Transaksi lama);

    /** Membuka dialog tugas. Isi null untuk tugas baru. */
    void bukaDialogTugas(Tugas lama);

    /** Pindah ke halaman lain, misalnya {@code "transaksi"}. */
    void tampilkanHalaman(String nama);
}
