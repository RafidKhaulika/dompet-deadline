package view;

import javax.swing.JButton;
import java.awt.Font;

/**
 * Pabrik tombol dengan tiga gaya. Nama tombol memakai kata kerja
 * ("Simpan", "Hapus") agar jelas apa yang terjadi saat diklik.
 */
public final class Tombol {

    static final String GAYA = "gaya";
    static final String UTAMA = "utama";
    static final String SEKUNDER = "sekunder";
    static final String BAHAYA = "bahaya";

    private Tombol() {
    }

    /** Aksi utama pada sebuah layar, diisi warna hijau. */
    public static JButton utama(String teks) {
        return buat(teks, UTAMA, Font.BOLD);
    }

    /** Aksi biasa, hanya berbingkai. */
    public static JButton sekunder(String teks) {
        return buat(teks, SEKUNDER, Font.PLAIN);
    }

    /** Aksi yang menghapus data, teksnya berwarna jingga bata. */
    public static JButton bahaya(String teks) {
        return buat(teks, BAHAYA, Font.PLAIN);
    }

    private static JButton buat(String teks, String gaya, int gayaHuruf) {
        JButton tombol = new JButton(teks);
        tombol.putClientProperty(GAYA, gaya);
        tombol.setFont(Tema.font(gayaHuruf, 13f));
        return tombol;
    }
}
